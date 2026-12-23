---
artifact_type: implementation-log
story_id: "U-071"
verdict: "PASS"                    # set at the story's last increment, I14b (Amendment A9); sessions A to I
agent: "Developer"
timestamp: "2026-12-23T15:20:48Z"
files_changed: 16                  # against the start commit, without this story's own records
files_created: 1                   # the test helper OldVersionTestTlsProvider.java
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

## Session B: S2-I3, S2-I4

### Resume check (plan 4.R, 2026-12-23T02:23:05Z)

- HEAD `9a455b6b`; the newest story commit is `7e4c3e8c` (I2). One commit since, `9a455b6b`, documents only; nothing before `foreign-on-paths-end` or
  `porcelain-end`; `vm-clean-exit=0`; two `LOCAL ADDITION` lines; no probe; no mutation log; no Gradle process at all; index clean.
- All ten tool blobs equal plan 4.0's list.
- VER(`resume-version`) 02:23:10Z, 1 s, `exit=0`: Gradle 9.9.2, the Daemon JVM line citing `gradle/gradle-daemon-jvm.properties`.

I2 commit: `7e4c3e8c`.

### S2-I3: Android Gradle Plugin 9.5.2 — STOPPED after CMP(3) by rows D42, D41, D43 and D44; no commit

| Step | Started | Duration | Result | Evidence |
|------|---------|----------|--------|----------|
| 1 E3 | | | `build.gradle` `1 1` | `I3-checks.txt` |
| VMP 1 | 02:23Z | | `rs-ok 1`, `vm-pristine-exit=0` | |
| VMP 2, WP(3) | 02:23:31Z | 281 s | `exit=1` with exactly one failed task, `:app:lintDebug` (pre-existing); no network error (backgrounded, row D53; notice awaited) | `I3-writer.txt` |
| VMP 3, proof | | | `configuration block unchanged: True`; `removed-or-altered entries: 0`; `added entries: 121` in 61 components; `proof-exit=0`; `trust=3 also-trust=0`; numstat `485 0`; now 877 components, 1,603 artifacts | `I3-vm-proof.txt`, `I3-vm-added.txt` |
| VMP 5, ENF(3) | 02:29:12Z | 12 s | `exit=0` | `I3-enforced.txt` |
| G(3) | 02:29:31Z | 175 s | `exit=0`; 881 tests, 0 failures, 0 errors, 2 skipped; 18 floors hold | `I3-gates.txt`, `I3-warnings.txt`, EV-T, EV-B |
| CMP(3), CK(3) | 02:33Z | | stop rows, below | `I3-compare.txt`, `I3-checks.txt` |

I3 step 3 (L(3)) was not run and I4 was not started. Step 2's extra lines were read but not appended to `I3-checks.txt`.

**What fired.** The items marked "diagnosis" were read from existing outputs in the work folder, some with scratch copies. They are not a passed check.

1. **Row D42, `seeds-core` (at I3 outside ruling 58; the orchestrator decides).** Nine lines added, none removed, all `NO MATCH`, `seeds-diff-exit=1`:
   - `androidx.work.CoroutineWorker: java.lang.Object doWork(kotlin.coroutines.Continuation)`
   - `androidx.work.Worker: androidx.work.ListenableWorker$Result doWork()`
   - `androidx.work.impl.WorkDatabase:` `DependencyDao dependencyDao()`, `PreferenceDao preferenceDao()`, `SystemIdInfoDao systemIdInfoDao()`,
     `WorkNameDao workNameDao()`, `WorkProgressDao workProgressDao()`, `WorkSpecDao workSpecDao()`, `WorkTagDao workTagDao()` (types in `androidx.work.impl.model`)

   No Tink line and no worker-constructor line is among them. Diagnosis: the whole `seeds.txt` gains 18 lines and loses none (1,634 to 1,652); the other nine are in
   `androidx.preference`, `androidx.room.RoomDatabase` and `kotlinx.coroutines`. The nine `androidx.work` methods are declared abstract in the work-runtime 2.9.1 jar, and so are
   the four coroutines methods that could be looked up; `AtomicOp` was not in the jar read, and the preference and room ones were not looked up. None of the 18 is listed as removed in
   `usage.txt`, at I2 or at I3; the control `rawWorkInfoDao()`, abstract too but unused, is listed as removed in both. So both builds appear to keep these methods and only R8
   9.5.29's seeds list (9.0.32 before) names them. That is an inference: I2's dex was gone and was not compared.
2. **Row D41, merged manifests (raw comparison).** `merged-debug.xml` and `merged-release.xml` differ in 382 of 383 and 381 of 382 lines. Diagnosis: AGP 9.5.2 writes them with LF, 9.0.1 wrote CRLF; with CR
   removed, both files are equal to I2's. The packaged manifests are equal (`exit=0`) and the invariant line is as expected for both APKs.
3. **Row D43, `configuration-norm`.** `DIFFERENT 52`: `r8_check.py normalize` does not know the new section header. AGP 9.5.2 writes
   `<group:artifact:version> (extracted file: <path>)` where 9.0.1 wrote the path, so keys end in `)` and all libraries become `other:proguard.txt)` (28 sections, 11 keys). The tool was not
   changed. Diagnosis, on a scratch copy with the headers put back into the old form: 28 sections and 28 keys, 24 `EQUAL`, `agp-default` among them; the other four (`lib:appcompat`,
   `lib:hilt-android`, `lib:hilt-work`, `lib:lifecycle-runtime`) differ by one blank line at their end. No rule was added, removed or changed.
4. **Rows D39 and D44, coverage.** `compat` 18/71 to 19/71 and `receiver` 39/58 to 40/58 (one line each up; class inventory and every `t` equal). The newly covered lines are the constructors of
   `compat/MmsReceiver` and `receiver/PackageReplacedReceiver`. The unit-test manifest of this build declares the app's six receivers, and U-060 recorded that AGP 9 dropped the app's own components
   there, so a changed unit-test manifest is the likely cause; I2's file was gone and was not compared. No entry of Q-13 to Q-17 names unit tests, so by D44's words this difference is unexplained.

**What holds against I2 and I0.** `kept-names` and `kept-names-all` `exit=0` (48 names, nine self-mapped); closure 27 classes, `not-identity=0`; all ten `rules` lines `OK`; `min_api: 24`;
KSP list, cases, totals, javap (61, 61, 52) and the debug APK entry list equal; `so=0`; backup descriptor `4 4 2 2`; `must-not-change-end` and `test-porcelain-end` preceded by nothing.

**Accepted differences (rows D44, D101, Q-13).** The release APK's service entries, paired by original name: `v4.t` is now `p20` (`MainDispatcherFactory`), `q4.b0` is now `rh`
(`CoroutineExceptionHandler`); `services-pairs` equal against both. `usage-core` loses 27 lines, all R8-synthetic `…$$InternalSyntheticThrowCCEIfNotNull…` classes; none is in I2's `seeds-core`.
Record only: R8 9.0.32 to 9.5.29; class definitions 3,498 to 3,499, method ids 23,027 to 23,008; mapping lines 92,216 to 92,457; both baseline-profile hashes changed; debug APK 6,420,947 to 6,449,147
bytes, release 1,942,272 to 1,962,840; the mapping folder also holds `configanalyzer.html` and `.pb` (Q-15's analyzer).

**AC-8 items read.** (b) class files under the three class roots after `clean`: 335, 291, 120 (row D55 not used). (d) `receiver` 0.6897. (e) A13 settled: `compileSdkVersion 35`, `minSdkVersion 24`,
`targetSdkVersion 35` accepted (row D56 not used). (g) not done; the writer pass's `lintDebug` reported 33 errors and 18 filtered, the totals of I0; rule ids were not compared.

**Warnings (debt; no error-class item).** New from AGP: the "Add android.sync.suppressAgpWarnings=JAVA_COMPILE_DEPRECATED_SOURCE_TARGET" hint; two manifest-merger lines, for the `InitializationProvider` removal
marker and, in the unit-test manifest, the `foregroundServiceType` replace marker ("no other declaration present"). Gone: the two deprecations that came with Gradle 9.9.2 (`Configuration.setVisible`, `Project` as
dependency notation).

**Group review (VMP 4).** Every added component belongs to AGP 9.5.2's closure; no metadata-only addition from outside.

| Group | Added | Belongs to |
|-------|-------|-----------|
| `com.android*` (44), `androidx.databinding` (2) | versions 9.5.2, 32.5.2, `aapt2` 9.5.2-16666295 and `com.android.tools.androidtest` 1.0.8 | AGP 9.5.2 itself; the 1.0.8 test engine is named by `gradle-work-action-32.5.2.pom` |
| `com.google.guava` (2), `org.bouncycastle` (4) | 33.4.0-jre; 1.80.2 | expected groups; named by AGP POMs (for example `sdk-common-32.5.2.pom`) |
| `org.ow2.asm` (2) | `asm-util`, `asm-analysis` 9.9 | **flagged, row D30**: named by `gradle-9.5.2.pom` |
| `org.apache.groovy` (2) | `groovy`, `groovy-bom` 4.0.29 | **flagged, row D30**: named by `lint-gradle-32.5.2.pom` |
| `org.junit` (1), `org.junit.platform` (3), `org.opentest4j` (1) | 5.13.3; 1.13.3; 1.3.0 | **flagged, row D30**: named by `gradle-work-action-32.5.2.pom` and the platform's own POMs; build tooling, `:app`'s JUnit line is unchanged |

### Hand-over state of session B (stopped)

- Commits: none. Index clean. Neither row orders a restore, so the I3 change is left uncommitted in the tree: `build.gradle` (blob `faec6db7…`), `gradle/verification-metadata.xml` (blob
  `3406c829…`), this log and 32 `I3-` evidence files. **The verification file is therefore not equal to HEAD.** To discard: `rs build.gradle gradle/verification-metadata.xml`.
- No probe, no build in progress. In effect in the tree: Gradle 9.9.2, KSP 2.3.14, AGP 9.5.2, Kotlin 2.3.21, Hilt 2.59.2. At HEAD: AGP 9.0.1.
- Rows fired: D53, D30, D39, D42, D41, D43, D44 (stops from D42 on). Fallbacks: none; no AGP error occurred. The lock-file rule (ruling 118) was not needed.
- Substitutions: the plan's blocks are run from scripts generated from the plan's text, with `<k>`, `<p>` and the filters filled in; `WORK` is written in its drive-letter form.
- Needed: the orchestrator's decision on item 1, and a plan amendment for items 2 and 3 (line endings of the merged manifests; the new header form and trailing blank lines in `r8_check.py`) and item 4.

Next: I3 step 1, CMP(3), after the orchestrator's decision and the plan amendment; then I3 step 2

## Session B, resumed under Amendment A5 (part B2; rulings 128, 130, 131, 133)

### Resume check (plan 4.R "Resuming session B", 2026-12-23T02:58:53Z)

- Nine state checks, nine `OK`: `build.gradle`, `verification`, `porcelain`, `index`, `committed-evidence`, `evidence`, both APKs, the mapping (row D108 not used). HEAD
  `52fbf53d`; the commits since I2 are documents only; no probe; no build in progress. Same work folder as before (ruling 133).
- VER(`resume-version`) 02:58:56Z, 1 s, `exit=0`: Gradle 9.9.2, the Daemon JVM line citing `gradle/gradle-daemon-jvm.properties`.
- `r8_check.py` now has blob `e51fd0a2…`; all ten tool blobs equal plan 4.0's list.
- The stopped comparison is kept as `I3-compare-attempt1.txt`; `normalize` on `I3-configuration.txt` gives `sections=28 keys=28`.

### S2-I3, second part: CMP(3) decided as ruled; STOPPED at step 5 by row D44 on the lint rule ids; no commit

WP(3), ENF(3) and G(3) were not repeated; their figures and the group review are in the first part above.

| Step | Started | Duration | Result | Evidence |
|------|---------|----------|--------|----------|
| 1 CMP(3), CK(3) | 02:59Z | | the four earlier rows decided, below | `I3-compare.txt`, `I3-checks.txt` |
| 1a records | 02:59Z | | nine `LISTED`, `refused=0`, `seeds-listed-exit=0`; the six receivers `=1`; `sends-exit=1` | `I3-seeds-listed.txt`, `I3-unit-test-manifest.txt` |
| 2 checks | | | class roots 335, 291, 120; `receiver` 0.6897; the three `*SdkVersion` lines with 35, 24, 35 (rows D55 to D57 not used) | `I3-checks.txt` |
| 3 L(3) | 03:00:17Z | 50 s | `exit=1` (pre-existing): 33 errors, 18 filtered, 8 baseline entries not found, as at I0; **rule ids differ from I0** | `I3-lint.txt`, `I3-lint-ids.txt` |

**D41:** the four `merged-*(text)` lines `exit=0` (`bytes=different text=equal`, CR 382 to 0 and 381 to 0); packaged manifests and invariants equal. Accepted.

**D43:** `configuration-norm` `ALL EQUAL` against I2 and I0: 24 `EQUAL`, 4 `TRAILING-BLANKS` 0 to 1 (`lib:` appcompat, hilt-android, hilt-work, lifecycle-runtime). The ten `rules` lines are `OK` on the new
normalised file too. Accepted; ruling SC-P1 not needed.

**D42, I3 condition (ruling 130):** (a) `seeds-listed-exit=0`; the four hashes are the plan's; (b) `ALL EQUAL`; (c) R8-1 (both lists), R8-2 (27, `not-identity=0`) and R8-4 hold; (d) the lines, each with flags `0x401`,
abstract, no code, in both builds. Accepted. `seeds-diff` prints them as `NO MATCH`, as it must at I3.

| Added line | Short name | Rule that keeps its class (word for word that of I2) |
|------------|------------|------------------------------------------------------|
| `androidx.work.CoroutineWorker: java.lang.Object doWork(kotlin.coroutines.Continuation)` | `u` | `-keep public class * extends androidx.work.ListenableWorker` |
| `androidx.work.Worker: androidx.work.ListenableWorker$Result doWork()` | `t` | the same |
| `androidx.work.impl.WorkDatabase: … DependencyDao dependencyDao()` | `B` | `-keep class * extends androidx.room.RoomDatabase` |
| `androidx.work.impl.WorkDatabase: … PreferenceDao preferenceDao()` | `C` | the same |
| `androidx.work.impl.WorkDatabase: … SystemIdInfoDao systemIdInfoDao()` | `D` | the same |
| `androidx.work.impl.WorkDatabase: … WorkNameDao workNameDao()` | `E` | the same |
| `androidx.work.impl.WorkDatabase: … WorkProgressDao workProgressDao()` | `F` | the same |
| `androidx.work.impl.WorkDatabase: … WorkSpecDao workSpecDao()` | `G` | the same |
| `androidx.work.impl.WorkDatabase: … WorkTagDao workTagDao()` | `H` | the same |

**D39 (ruling 131):** `cov-diff-exit=0`: `ROSE compat/MmsReceiver 0/2 -> 1/2` and `ROSE receiver/PackageReplacedReceiver 0/11 -> 1/11`; `LINE-GAINED` `compat/MmsReceiver.java:7` and
`receiver/PackageReplacedReceiver.java:15`. Accepted. Established: the lines, and that this build's unit-test manifest holds the six receivers. **Inferred:** the cause, that Robolectric creates the
receivers from that manifest again (I2's own file is gone).

**D44, lint rule ids (I3 step 5): stop.** Step 5 lists "lint rule IDs" among the differences that Q-13 to Q-17 must explain, with exceptions for D39, D41, D42 and D43 only. The supplement says that
none of the five pages has an item on lint. Two ids differ from I0:

1. **New: `ObsoleteLintCustomCheck` (1, Error).** On `lint.jar` of `lifecycle-runtime-ktx-2.6.2`: its issue registry `androidx.lifecycle.lint.LifecycleRuntimeIssueRegistry` refers to
   `KtLightModifierList#getKotlinOrigin()`, "no longer valid in this version of lint", so lint skips that library's checks `UnsafeLifecycleWhenUsage` and `RepeatOnLifecycleWrongUsage`. The severity
   is Error because the build sets `warningsAsErrors true`. The library is S4's; no version of it changed here.
2. **`UseKtx` 2 to 1.** `service/RestoreWorker.kt:634` is still reported. The other one was in `di/MailModule.kt` by U-068's record (`I6-baseline-diff.txt`; the code is `Uri.parse(uri)` at `:83`); no source has changed since
   `<start>`. Why AGP 9.5.2's lint no longer reports it is not known.

The equal total of 33 therefore hides one error gained and one lost. The other side: AC-8 (g), AC-18 (e) and design D17 say that lint is recorded and not gated, and that a new rule id is named, and step 3 asks for no
more. The two texts disagree, so the decision is not the developer's. Nothing was fixed or re-baselined; `app/lint.xml` and `app/lint-baseline.xml` are untouched.

### Hand-over state of session B, part B2 (stopped)

- Commits: none; index clean. In the tree, uncommitted: `build.gradle` (`faec6db7…`), `gradle/verification-metadata.xml` (`3406c829…`; not equal to HEAD), `evidence/tools/r8_check.py` (`e51fd0a2…`), this log and 37
  `I3-` evidence files: the 41 files of the I3 commit list. All pass `scan.py`. CM(3) was not started, and I4 was not started.
- If the lint difference is accepted, nothing of I3 has to run again: only this log's entry and CM(3) are left.
- Rows fired in this part: D39, D41, D42, D43 (all accepted as ruled), D44 (stop). Fallbacks: none. The lock-file rule was not needed. Gradle runs in this part: 2.
- Substitution: `r8_check.py` was brought to the plan's text with the Edit tool, passage by passage, instead of one Write; the blob proves the result.
- `app/build` still holds G(3)'s outputs plus L(3)'s lint reports. I3's R8 output folder is copied to the work folder.

Next: I3 step 6, CM(3), after the orchestrator's decision on the lint rule ids (row D44); then I4 step 1

### S2-I3, lint: accepted by ruling 134 (orchestrator)

**The two differences** (`I0-lint-ids.txt`, `I3-lint-ids.txt`; totals equal: `exit=1`, 33 errors, 18 filtered, 8 baseline entries not found):

1. `ObsoleteLintCustomCheck` 0 to 1 (evidence line "`1 ObsoleteLintCustomCheck Error`"). Lint's own message, on the `lint.jar` of `lifecycle-runtime-ktx-2.6.2`: "Library lint checks out of date; these checks
   **will be skipped**! Lint found an issue registry (`androidx.lifecycle.lint.LifecycleRuntimeIssueRegistry`) which was compiled against an older version of lint than this one. This is usually fine, but not in this
   case; some basic verification shows that the lint check jar references (for example) the following API which is no longer valid in this version of lint:
   org.jetbrains.kotlin.asJava.elements.KtLightModifierList#getKotlinOrigin() […] Therefore, this lint check library is **not** included in analysis. This affects the following lint checks:
   `UnsafeLifecycleWhenUsage`,`RepeatOnLifecycleWrongUsage`".
2. `UseKtx` 2 to 1 (evidence lines "`2 UseKtx Error`", "`1 UseKtx Error`"). `service/RestoreWorker.kt:634` is still reported; the finding in `di/MailModule.kt` is gone with unchanged source. Cause not established.

**Accepted by ruling 134** under AC-8 (g), AC-18 (e) and design D17: lint is recorded and every new rule id is named, not gated; where a plan step and the story's criteria disagree, the story and the design prevail. The
plan's step 5 is read accordingly for lint rule ids at every later increment: a changed set of lint rule ids, or a changed count per id, is recorded with the ids, the counts and what is known of the cause, and is not a
stop. A stop is: a lint exit code other than the expected one, a higher error total than I0's, or a new id of severity error or fatal. It is then reported, not re-baselined, suppressed or fixed.

**Notes for the orchestrator (debt for later stories):**
- U-073 (runtime libraries): the two skipped Lifecycle lint checks run again only when the Lifecycle library is raised; after that raise `ObsoleteLintCustomCheck` must be gone.
- U-072 (compileSdk 37, lint baseline refreshed): it lists the lint state it starts from.

**Must hold (AC-8):** gates green: yes. Class roots non-empty after `clean`: yes. Manifests equal I2 (as text; packaged ones normalised): yes. R8-1, R8-2 and R8-4 hold, R8-3 accepted by ruling 130, and no R8 section changed: yes.
`receiver` above 0.50: yes. Every package at or above its floor: yes. Fallback F1: not triggered.

Commit: `U-071 S2-I3: Android Gradle Plugin 9.5.2`, 41 files listed; its id is recorded in the next entry.

Next: I4 step 1

### S2-I4: Hilt 2.60.1, all five coordinates (AC-9; G4)

I3 commit: `077f03d56d15248bcdd02c13d7379761fc0c2ab3` (41 files staged).

- Before the first edit (ruling 133), 2026-12-23T03:03:31Z: I3's coverage report is in the work folder, and the class-lines tool run on it reproduces `I3-jacoco-classes.txt` (`exit=0`). The build files equalled HEAD.
- E4.1 to E4.5 applied: `build.gradle` `1 1`, `app/build.gradle` `4 4`.
- **Row D102 fired (network), WP(4) first pass,** 03:03:54Z, 141 s, `exit=1`. Three tasks failed (`:app:generateDebugUnitTestLintModel`, `:app:lintAnalyzeDebugUnitTest`,
  `:app:hiltAggregateDepsDebugUnitTest`), all with one cause: "Could not HEAD 'https://repo.maven.apache.org/maven2/org/robolectric/nativeruntime-dist-compat/1.0.17/nativeruntime-dist-compat-1.0.17.jar'. > Received
  status code 429 from server: Too Many Requests". The artifact is Robolectric's and unchanged by this increment, so rows D27 and D35 to D59 (Hilt) are not met. The pass is incomplete and its verification file is discarded; by the row, VMP
  runs once more from step 1, and a second failure stops.
- **WP(4) second pass: the same failure; row D102, stop.** VMP 1 `rs-ok 1`, `vm-pristine-exit=0`; 2026-12-23T03:06:39Z, 116 s, `exit=1`; the same three tasks, the same artifact, status code 429 again. No third pass was made and
  nothing was fetched by hand.
- **Restored:** `rs build.gradle app/build.gradle gradle/verification-metadata.xml` gave `rs-ok 3`; the row names no state for the build files, so they were put back to the I3 commit, the increment boundary. No `I4-` evidence
  file was written.

**What the two passes showed (diagnosis only; no check of I4 is passed by it).**
- `nativeruntime-dist-compat` 1.0.17 is a dependency of Robolectric 4.15.1 and has an entry in the verification file at HEAD. It is asked for again only because of `--refresh-dependencies` (ruling 84). It was the only
  artifact refused, in both passes. WP(2) and WP(3) fetched it within the hour before; whether these repeated refreshes caused the limit is not known.
- In both passes `kspDebugKotlin`, `kspReleaseKotlin`, `hiltJavaCompileDebug`, `hiltJavaCompileRelease`, `transformDebugClassesWithAsm`, `assembleDebug` and `assembleRelease` ran without an error on Hilt 2.60.1. The unit tests, lint and
  coverage did not run.
- The second pass's partial file held 31 added entries in 17 components (`com.google.dagger` 2.60.1; `symbol-processing-api` 2.3.7; `error_prone` 2.47.0; `guava` 33.6.0-jre; `j2objc-annotations` 3.1; `kotlin-bom` and
  `kotlin-metadata-jvm` 2.3.21), 0 removed or altered, `also-trust=0`. It is incomplete, was discarded and is not to be used.

### Hand-over state of session B, part B2 (stopped in I4 by row D102)

- Commits: I3, `077f03d5`. I4 has none. `build.gradle`, `app/build.gradle` and `gradle/verification-metadata.xml` equal HEAD; index clean; no probe; no build in progress. This log is the only changed file of the story (it goes into the I4 commit).
- In effect: Gradle 9.9.2, KSP 2.3.14, AGP 9.5.2, Kotlin 2.3.21, Hilt 2.59.2.
- Work folder: it holds I3's coverage report, mapping and release dex. `app/build` holds outputs of the failed pass and is no evidence.
- Rows fired since the last hand-over: D44 (accepted, ruling 134), D102 (twice; stop). Fallbacks: none. The lock-file rule was not needed. Gradle runs since then: 2.

Next: I4 step 1 (E4.1 to E4.5, then VMP(4) from step 1), when the orchestrator allows another writer pass (row D102)

## Session B, resumed under Amendment A6 (part B3; rulings 136, 138)

**The orchestrator's decision (rows D110 and 4.R), quoted:** "Orchestrator, 2026-12-22: the two writer passes of I4 that were refused with HTTP 429 are not repeated. I4 is done again from step 1 on the I3 commit with the
amended writer pass, which carries no forced refresh. This decision allows the first Gradle runs of session B3 although the newest earlier log shows a refusal; it allows no run with `--refresh-dependencies`."

last-contact 2026-12-23T03:08:35Z

(The end of the second refused pass; host `repo.maven.apache.org`, file `nativeruntime-dist-compat-1.0.17.jar`, status 429.)

### Resume check (plan 4.R "Resuming in I4", 2026-12-23T03:38:51Z)

- `work-exit=0`; HEAD `df94dd41`; `LAST` = `077f03d5`; the commits since are documents only; porcelain empty, `vm-clean-exit=0`, no probe, no build in progress, index clean.
- `net "$(lastrun)"` on `I4-writer.log`: `net=REFUSED exit=1`, `net-file repo.maven.apache.org nativeruntime-dist-compat-1.0.17.jar`, `last-run-net-exit=1`: the refusal decided on above. `again` on it: `again=no REFUSED (D110, D111)`.
- VER(`resume-version`) 03:38:56Z, 1 s, `exit=0`, `net=ok`: Gradle 9.9.2, the Daemon JVM line. `base I3`: `base-ok I3`.
- `cold_meta.py` written; all eleven tool blobs equal plan 4.0. The raw logs of the refused passes are `I4-writer-attempt1.log` and `-attempt2.log` in the work folder.

### S2-I4, done again from step 1: Hilt 2.60.1 (AC-9; G4)

No run of this session carried `--refresh-dependencies`. `net=ok` after every run.

| Step | Started | Duration | Result | Evidence |
|------|---------|----------|--------|----------|
| 1 E4.1 to E4.5 | | | `build.gradle` `1 1`, `app/build.gradle` `4 4` | `I4-checks.txt` |
| VMP 1 | 03:39Z | | `rs-ok 1`, `vm-pristine-exit=0` | |
| VMP 2, WP(4) | 03:39:29Z | 248 s | `exit=1`, only `:app:lintDebug` failed (33 errors, 18 filtered, as before); backgrounded (row D53), notice awaited | `I4-writer.txt` |
| VMP 3, proof | | | configuration block unchanged; 0 removed or altered; 30 added in 16 components; `proof-exit=0`; `trust=3 also-trust=0`; numstat `122 0`; now 893 components, 1,633 artifacts | `I4-vm-proof.txt`, `I4-vm-added.txt` |
| VMP 4a | | | `cold-meta-exit=0`; `missing=1`, `unread-new=0` (row D112, below) | `I4-cold-meta.txt` |
| VMP 5, ENF(4) | 03:44:07Z | 17 s | `exit=0` | `I4-enforced.txt` |
| G(4) | 03:44:36Z | 207 s | `exit=0`; 881 tests, 0 failures, 0 errors, 2 skipped; 18 floors hold; backgrounded (row D53) | `I4-gates.txt`, `I4-warnings.txt`, EV-T, EV-B |
| 2 KC(4) | 03:49:35Z | 20 s | `exit=0`; `task-line=1 task-skipped=0 warnings=6 worker-coroutineContext=0` | `I4-kotlinc.txt`, `I4-kotlinc-summary.txt` |
| 3 DEP(4) release | 03:50:06Z | 16 s | `exit=0`; `TOTAL 84 MULTI 0` | `I4-deps-releaseRuntime.txt`, `…-tree.txt` |
| 3 DEP(4) test | 03:50:27Z | 13 s | `exit=0`; `TOTAL 135 MULTI 0` | (work folder; not in the commit list) |

**For the final pass (row D112):** `MISSING guava-parent-33.6.0-jre.pom of com.google.guava:guava-parent:33.6.0-jre (named by com.google.guava:guava:33.6.0-jre)`, brought by I4. The second refused pass had added this very file, which shows
the tool finding a gap that a warm pass leaves.

**Group review (VMP 4).**

| Group | Added | Belongs to |
|-------|-------|-----------|
| `com.google.dagger` (9) | `dagger`, `-compiler`, `-lint-aar`, `-spi`, `hilt-android`, `-gradle-plugin`, `-testing`, `hilt-compiler`, `hilt-core`, all 2.60.1 | the raised component |
| `org.jetbrains.kotlin` (2) | `kotlin-metadata-jvm` 2.3.21; `kotlin-bom` 2.3.21 (`.pom` only) | expected closure; named by the POMs of `dagger-compiler` and `hilt-compiler`; the BOM by that of `hilt-android-gradle-plugin` |
| `com.google.devtools.ksp` (1) | `symbol-processing-api` 2.3.7 | **flagged, row D30**: named by the POMs of `dagger-spi`, `dagger-compiler`, `hilt-compiler` 2.60.1. The KSP plugin stays 2.3.14 |
| `com.google.guava` (1) | `guava` 33.6.0-jre | **flagged, row D30**: named by the same three POMs |
| `com.google.errorprone` (2), `com.google.j2objc` (1) | 2.47.0 (`_annotations`; `_parent`, `.pom` only); 3.1 | **flagged, row D30**: named by guava 33.6.0-jre |

**Comparison with I3 (decides; `I4-compare.txt`).**
- Equal: kept names (both lists), `seeds-core` (`changed=0`, so ruling 58 was not needed), R8 sections (`ALL EQUAL`, no exception used), merged manifests (bytes too) and packaged ones, KSP list (116 files; also equal to I0), cases, totals, javap, debug entry list,
  `services-pairs`, 27 manifest classes, `min_api: 24`; all `rules` lines `OK`; invariants, `so=0`, nine self-mapped classes and the backup descriptor `4 4 2 2` as expected.
- **Coverage (D39, ruling 131):** `cov-diff-exit=0`, every total equal.
  - `ROSE` 0/1 to 1/1, three generated classes: `contacts/ContactAccessor_Factory$InstanceHolder` (`:40`), `di/CheckpointModule_Companion_ProvideRestoreInsertInterceptorFactory$InstanceHolder` (`:42`),
    `service/state/FlowSyncStateRepository_Factory$InstanceHolder` (`:40`). Cause, inferred: the component now calls these factories' `create()` (next paragraph), which was read in the release component, not in the one the tests run.
  - `NOISE` (`activity`, 10 lines together, the limit of the known alternation; the package goes from 198 to 188 of 1,008): `MainViewModel` 52 to 48, `MainViewModel$observeBackupWork$1$1` 6 to 0; `LINE-NOISE` `MainViewModel.kt` `:203`-`:206`, `:209`, `:213`,
    `:246`, `:255`, `:256`, `:266`.
  - `worker` stays 10/10 (row D60 not used).
- **APK entries (D44):** in the release APK the two obfuscated service names changed again, paired by original name: `p20` to `x20` (`MainDispatcherFactory`), `rh` to `wh` (`CoroutineExceptionHandler`); the pairs are equal. Explained by Hilt: R8, its rules and every other
  component are the same, and the mapping gains 18 and loses 7 classes, all generated factories, component classes or `dagger.*`, so the short names shift. CMP's text says that `ENTRY` names "may change at I3 only"; the cell of 2.9 for I4 allows what Hilt
  explains, and D44 decides by 2.9.
- **`usage-core` (classified):** 12 lines added, 45 removed, all generated factories (`…_Factory`, `…_AssistedFactory_Impl`, `…$InstanceHolder`): members that R8 dropped before and keeps now, or the reverse. `seeds-core` is equal, so no kept seed was removed.
- Record only: class definitions 3,499 to 3,510, method ids 23,008 to 23,076; mapping lines 92,457 to 92,656; both baseline-profile hashes changed; debug APK 6,449,147 to 6,447,475 bytes, release 1,962,840 to 1,965,524.

**Finding for the orchestrator: the generated component is no longer in `fastInit` form.** In the release `DaggerApp_HiltComponents_SingletonC.java`, `SwitchingProvider` occurs 18 times at I3 and not at all at I4 (722 to 614 lines); the component now creates each factory in
`initialize`. The number of `DoubleCheck.provider` calls is the same (8), and all tests pass. `fastInit` is a start-up optimisation, so the likely effect is slightly more work when the app starts; that was not measured. The repository does not set the
option. By the supplement (Q-7) 2.60 had a regression with such options (issue 5203) that 2.60.1 fixes; why the form still changed is not established. The KSP list compares names only, so the plan's checks do not see this, and no row stops on it. Suggested: decide with
IC-4 or in a later story whether the option should be set.

**DEP against I0 (AC-17 (e)).** Release: only `com.google.dagger:{dagger, dagger-lint-aar, hilt-android, hilt-core}` 2.59.2 to 2.60.1; the 19 S4-owned lines are equal (row D31 not used). `project :k9mail-vendored` is now printed with quotes: Gradle's notation. Test: the same,
`hilt-android-testing` 2.60.1, and `androidx.multidex:multidex` 2.0.1 is gone (the POM of `hilt-android-testing` named it at 2.59.2 and does not at 2.60.1).

**Warnings:** no error-class item; none new and none gone against I3. The six Kotlin `w:` lines are I5's baseline.

**Must hold (AC-9):** G4 green (`hiltJavaCompileDebug`, `transformDebugClassesWithAsm`, the Hilt tests): yes. R8-1 to R8-4 hold, no section changed: yes. Five identical versions (`1` and `4` lines with 2.60.1), `androidx.hilt` unchanged: yes. KSP list equal to I0, no
difference to explain: yes. No fallback; no forced change.

Commit: `U-071 S2-I4: Hilt 2.60.1 (plugin, runtime, compiler, testing)`, 42 files listed; its id is recorded in the next entry.

### Hand-over state of session B

- I3 and I4 are complete. In effect: Gradle 9.9.2, KSP 2.3.14, AGP 9.5.2, Hilt 2.60.1, Kotlin 2.3.21.
- Rows fired in part B3: D110 (the earlier refusal, decided), D53 (twice), D30, D39, D44, D112. Fallbacks: none (AC-5 "not triggered" so far). The lock-file rule (ruling 118) was not needed. Substitutions: none new.
- Gradle runs in this part: 7. The work folder holds I4's coverage report (`I4-jacoco.xml`), R8 outputs and generated sources.

Next: I5 step 1 (a new session starts with 4.R; first `net "$(lastrun)"` and `base I4`)

## Session C: S2-I5

### Resume check (plan 4.R, 2026-12-23T03:55:15Z)

- `work-exit=0`; HEAD `eddb0982`; the newest story commit is `98611c40` (I4), equal to `LAST`. One commit since, `eddb0982`, the story file only; nothing before `foreign-on-paths-end` or `porcelain-end`;
  `vm-clean-exit=0`; two `LOCAL ADDITION` lines; no probe; no mutation log; no Gradle process at all; index clean. All eleven tool blobs equal plan 4.0's list.
- `net "$(lastrun)"` on `I4-deps-test.log`: `net=ok exit=0`, `last-run-net-exit=0`; `again` on it: `again=yes`. `base I4`: `base-ok I4`.
- VER(`resume-version`) 03:55:37Z, 2 s, `exit=0`, `net=ok`: Gradle 9.9.2, the Daemon JVM line citing `gradle/gradle-daemon-jvm.properties`.

I4 commit: `98611c40`.

### S2-I5: Kotlin 2.4.21, plugin and stdlib (AC-10) — STOPPED at CMP(5) by row D39; no commit

No run carried `--refresh-dependencies`. `net=ok` after every run.

| Step | Started | Duration | Result | Evidence |
|------|---------|----------|--------|----------|
| 1 E5.1, E5.2 | | | `build.gradle` `1 1`, `app/build.gradle` `1 1` | `I5-checks.txt` |
| VMP 1 | 03:56Z | | `rs-ok 1`, `vm-pristine-exit=0` | |
| VMP 2, WP(5) | 03:56:02Z | 304 s | `exit=1`, only `:app:lintDebug` failed (33 errors, 18 filtered, as before); backgrounded (row D53), notice awaited | `I5-writer.txt` |
| VMP 3, proof | | | configuration block unchanged; 0 removed or altered; 65 added in 33 components; `proof-exit=0`; `trust=3 also-trust=0`; numstat `261 0`; now 926 components, 1,698 artifacts | `I5-vm-proof.txt`, `I5-vm-added.txt` |
| VMP 4a | | | `cold-meta-exit=0`; `missing=1`, `unread-new=0`: only `guava-parent-33.6.0-jre.pom`, known from I4; I5 adds no gap (row D112) | `I5-cold-meta.txt` |
| VMP 5, ENF(5) | 04:01:36Z | 22 s | `exit=0` | `I5-enforced.txt` |
| G(5) | 04:02:07Z | 193 s | `exit=0`; 881 tests, 0 failures, 0 errors, 2 skipped; 18 floors hold; backgrounded (row D53) | `I5-gates.txt`, `I5-warnings.txt`, EV-T, EV-B |
| UTD(5) | 04:06:00Z | 17 s | `exit=0`; the four tasks `UP-TO-DATE` | `I5-uptodate.txt` |
| CMP(5), CK(5) | 04:06Z | | **`cov-diff-exit=1`: stop**, below | `I5-compare.txt`, `I5-checks.txt` |

Not run: KC(5), DEP(5), the F-1 rule's own step 3, the six mutations, CM(5). No mutation was applied and `mutation-log.md` does not exist.

**What fired (row D39, D40).** `cov-diff` prints five classes as `NEW` (`coverage-not-accepted=5`); nothing `GONE`, no `TOTAL`, `FELL`, `LINE-LOST` or `LINE-GONE`:

| New class (`com/zegoggles/smssync/…`), each `NOCOUNTER` | Package's class count |
|---------------------------------------------------------|-----------------------|
| `FlowCollectHelper$collectAutoBackupSettings$1$invokeSuspend$$inlined$filterIsInstance$1$1` | root 14 to 15 |
| `activity/DialogsFlowHelper$collectOAuth2Callback$1$invokeSuspend$$inlined$filterIsInstance$1$1` | `activity` 74 to 76 |
| `activity/StatusPreferenceFlowHelper$startCollection$2$invokeSuspend$$inlined$filterIsInstance$1$1` | `activity`, the same |
| `activity/auth/OAuth2WebAuthFlowHelper$collectBrowserAuthResult$1$1$invokeSuspend$$inlined$filterIsInstance$1$1` | `activity.auth` 15 to 16 |
| `service/WorkManagerCancelCollector$collect$1$invokeSuspend$$inlined$filterIsInstance$1$1` | `service` 95 to 96 |

Why it stops: D39 says "a class gone or new: stop (D40)", and its exceptions name only `TOTAL` and `LINE-GONE` entries. The texts on the other side: 2.9 allows at I5 a changed "class inventory" that is "explained by Kotlin only", D40 stops only on
a change "outside what 2.9 allows", and AC-20 (d) excepts "classes the toolchain itself explains". The two readings disagree, so the decision is not the developer's.

Diagnosis (from the class files of I4 and I5 and `javap`; not a passed check):
- The compiled Kotlin class set goes from 120 to 125 files: exactly these five are new, none is gone.
- All five have the same form of name, at the five places where the app calls `filterIsInstance` on a flow. The one that was read (`FlowCollectHelper…$1$1`) is a `ContinuationImpl` subclass that belongs to the inlined flow's own `collect` method. With 2.3.21
  that `collect` passed the caller's continuation straight on; with 2.4.21 it is compiled as a full suspend method with its own state class. The other four were not opened.
- They have no line counter, so every package's line total is equal and no floor moves.
- **Established:** the five files, that the source is unchanged, and that the compiler wrote them. **Not established:** why Kotlin 2.4 no longer makes this call a tail call.

**Everything else in CMP(5) holds against I4 (decides).**
- Equal: kept names (both lists), `seeds-core` (`changed=0`: ruling 58 not needed), `usage-core`, R8 sections (`ALL EQUAL`: no exception and no jar proof needed), merged manifests (bytes too) and packaged ones, KSP list (also equal to I0), cases, totals, javap 61, 61, 52,
  both APK entry lists, `services-pairs`; 27 manifest classes, `not-identity=0`, all ten `rules` lines `OK`, `min_api: 24`; invariants, `so=0`, nine self-mapped classes, backup descriptor `4 4 2 2`.
- Coverage, accepted entries: `ROSE` `activity/MainViewModel` 48 to 52 of 110 and `activity/MainViewModel$observeBackupWork$1$1` 0 to 6 of 9; `LINE-GAINED` `MainViewModel.kt` `:203`-`:206`, `:209`, `:213`, `:246`, `:255`, `:256`, `:266`: the same ten lines that I4 lost, the
  known alternation of `activity` (188 to 198 lines). `worker` 10/10 (row D60 not used).
- Record only: class definitions 3,510 to 3,515, method ids 23,076 to 23,086; mapping lines 92,656 to 92,715; debug APK 6,447,475 to 6,483,126 bytes, release 1,965,524 to 1,966,532.
- CK: the two edits only; nothing before `must-not-change-end` and `test-porcelain-end`; `probe-present-exit=1`.

**Group review (VMP 4).** All 33 components are `org.jetbrains.kotlin`: the plugin, compiler, build tools, daemon and stdlib at 2.4.21, and seven at **2.4.0** (`kotlin-build-tools-api`, `-build-tools-cri-impl`, `-build-tools-impl`, `-compiler-embeddable`, `-compiler-runner`,
`-daemon-client`, `-daemon-embeddable`) with `kotlin-script-runtime` 2.4.0. Origin of the 2.4.0 ones: the plugin's published source (`KotlinPluginWrapper.kt`) declares a separate configuration for its ABI validation with `strictly("2.4.0")`. The compile tasks' own
configuration in the same file is tied to the plugin's version, so the app is compiled by 2.4.21. Inside the expected group; row D30 not used.

**Finding for the plan: Kotlin 2.4.21 reports warnings differently in the gate log.** With `--warning-mode all` (G only) the raw log has **no `w: ` line at all**; each warning is a block "Problem found: Kotlin compiler: … / Location: <file>:<line>". Consequences:
- In G(5)'s evidence a search for `^w: ` finds nothing whatever the compiler says, and `^e: ` is probably blind in the same way (not seen: there was no error). `I5-warnings.txt` keeps the first line and part of the text of each warning, but not its file.
- The gate log also leaves warnings out: 15 "Cast is redundant" blocks, where the writer pass shows 20. It is no complete record.
- WP(5), which has no `--warning-mode all`, prints `w: ` lines as before (31). KC(5) has no such flag either, so its greps, the F-1 one included, will probably work; that is an inference, KC(5) was not run. Before `worker-coroutineContext=0` is believed, `warnings` should be above 0.

**Warnings, as far as they can be read now (WP(5)'s raw log; AC-10 (b) itself needs KC(5)).** In `app/src/main` only the two known `SmsDefaultRoleHelper.kt` deprecations (`:111`, `:116`), once per build type; no new one. **The four Risk 9 lines are gone**, and no Hilt or KSP error came (row D58 not used):
2.4 no longer prints the notice about applying the annotation to more than the parameter. In the tests "No cast needed" now reads "Cast is redundant" (20 before in the I4 gate log, 20 now). No line names `coroutineContext`.

**F-1 rule, partial view (its own step was not reached).** `git diff --stat` on `app/src/test` is empty; all 41 cases of the three NEW3 classes are `PASS` in `I5-cases.txt`; no `coroutineContext` in WP(5)'s warnings. The formal check needs KC(5).

### Hand-over state of session C (stopped)

- Commits: none; index clean. Rows D39 and D40 order no restore, so I5 is left in the tree, uncommitted: `build.gradle` (blob `d8500964…`), `app/build.gradle` (`071dda1c…`), `gradle/verification-metadata.xml` (`2bf410f9…`; **not equal to HEAD**), this log and 34 `I5-` evidence files (all pass
  `scan.py`). To discard: `rs build.gradle app/build.gradle gradle/verification-metadata.xml`.
- For a state check at the resumption: SHA-256 over the `sha256sum` list of the 34 `I5-` files (as in 4.R's `evidence` line) `e676e84f…`; the release `mapping.txt` `9319d699…`; both APKs under `app/build` equal `I5-apk.txt`. UTD(5) ran after G(5) and changed neither.
- No mutation, no probe, no build in progress. In the tree: Gradle 9.9.2, KSP 2.3.14, AGP 9.5.2, Hilt 2.60.1, Kotlin 2.4.21. At HEAD: Kotlin 2.3.21.
- Rows fired: D53 (twice), D112, D39/D40 (stop). Fallbacks: none (F2, F4 not triggered: no KGP, KSP or Hilt error). The lock-file rule (ruling 118) was not needed. Gradle runs in this session: 5.
- Substitutions: the plan's blocks run from scripts generated from the committed plan (`HEAD`), because `plan.md` was being edited by the planner; the Kotlin class files, R8 outputs and generated sources of I4 and I5 are kept in the story's work folder.
- If the five classes are accepted, WP(5), ENF(5), G(5) and UTD(5) need not run again.

Next: I5 step 1, CMP(5), after the orchestrator's decision on the five new classes (rows D39, D40); then I5 step 2 (KC(5))

## Session C, resumed (rulings 140 and 141; decision appendix, Record 41)

### Resume check

- HEAD `f4af1f12` (one commit since `eddb0982`, documents of other stories; nothing on this story's paths). The three build files have the blobs named above, index clean, no committed evidence file changed, the 34 `I5-` files still hash to `e676e84f…`, the release
  `mapping.txt` is `9319d699…`, no build in progress. `net "$(lastrun)"` on `I5-uptodate.log`: `net=ok exit=0`. No VER run was made: the wrapper was shown in the first part, and the tree is the same.
- CMP(5) was not executed again: its inputs are unchanged, so `I5-compare.txt` stands (it keeps `cov-diff-exit=1`); the five lines are decided here.

### S2-I5, second part: CMP(5) decided by ruling 140; steps 2 to 7

| Step | Started | Duration | Result | Evidence |
|------|---------|----------|--------|----------|
| 1 CMP(5) | | | five `NEW` classes accepted (ruling 140), below | `I5-compare.txt` |
| 2 KC(5) | 04:10:55Z | 39 s | `exit=0`, `net=ok`; `task-line=1 task-skipped=0 warnings=2 worker-coroutineContext=0` | `I5-kotlinc.txt`, `I5-kotlinc-summary.txt` |
| 3 F-1 rule | | | holds, below | `I5-checks.txt` |
| 4 DEP(5) release | 04:11:54Z | 14 s | `exit=0`, `net=ok`; `TOTAL 84 MULTI 0` | `I5-deps-releaseRuntime.txt`, `…-tree.txt` |
| 4 DEP(5) test | 04:12:11Z | 13 s | `exit=0`, `net=ok`; `TOTAL 135 MULTI 0` | (work folder; not in the commit list) |
| 5 mutations | 04:12:52Z to 04:23:57Z | seven runs | six of six detected, below | `mutation-log.md`, `mutations/` |

**Ruling 140, point by point.** The five classes are listed in the first part.

| Point | Shown by |
|-------|----------|
| 1 compiler-generated, outer class existed | all five names end in `$invokeSuspend$$inlined$filterIsInstance$1$1`; the top-level class of each has a line in `I4-jacoco-classes.txt`, and so has the class directly around it (`NOCOUNTER …$inlined$filterIsInstance$1`) |
| 2 no line counter | `I5-compare.txt`: `NEW NOCOUNTER <class> - -> -` five times; the same five `NOCOUNTER` lines in `I5-jacoco-classes.txt`; no `TOTAL` line |
| 3 no source changed | `git diff --stat HEAD -- app/src/main` prints nothing |
| 4 the compiled set | 120 class files at I4, 125 at I5; added: exactly these five; gone: 0 |
| 5 nothing else that ruling 131 stops on | no `GONE`, `TOTAL`, `FELL`, `LINE-LOST` or `LINE-GONE` line; only the `activity` rise of the ten known lines |

What they are: all five were now opened with `javap`. Each extends `kotlin.coroutines.jvm.internal.ContinuationImpl`, has a `label` field, no line-number table, and belongs to the `collect` method of the inlined flow around it: the state class of a `collect` that 2.4.21
compiles as a full suspend method. **Why the compiler does so now is not established.**

**Compiler warnings, KC(5) against KC(4) (AC-10 (b), ruling 141).** KC(5)'s raw log holds 2 `w:` lines (and no "Problem found" block), so its search is not blind. Both are known: `SmsDefaultRoleHelper.kt:111:26` and `:116:22`, deprecated `startActivityForResult`. **New: none** (no new
debt). Gone: the four Risk 9 lines (`MainViewModel.kt:55`, `WorkManagerScheduler.kt:80`, `SharedPreferencesCheckpointStore.kt:49`, `WorkerEngineFactory.kt:61`, "currently applied to the value parameter only"). No Hilt or KSP error, so no `@param:` edit (row D58 not used).

**F-1 rule (AC-10 (c), row D61 not used).** (1) `git diff --stat HEAD -- app/src/test` prints nothing. (2) KC(5) has 2 `w:` lines; `coroutineContext` count 0 for the two workers and 0 for the five files. (3) All 41 cases of the NEW3 classes `PASS` in `I5-cases.txt`.

**DEP(5) against I4.** Release and test classpath: only `org.jetbrains.kotlin:kotlin-stdlib` and `:kotlin-stdlib-common` 2.3.21 to 2.4.21. The 19 S4-owned lines equal I4's and I0's (row D31 not used). Against I0 also the Hilt lines accepted at I4.

**Mutations (AC-10 (d); `mutation-log.md`).**

| Id | Must fail (originals) | Observed, originals | Later cases failing (expected) | Restored |
|----|-----------------------|---------------------|--------------------------------|----------|
| M-1a | `backupCursors_cancelledAfterSecondAppend_stopsAtNextPass` | that one (expected 2, was 4) | none (none) | 04:14:36Z, three proofs ok |
| M-1b, first run | the same | not conclusive: infrastructure (ruling 118) | | 04:15:55Z, three proofs ok |
| M-1b, repeat | the same | that one (2, 4) | none (none) | 04:17:08Z, three proofs ok |
| M-2a | `doWork_imapRestore_cancelledDuringSecondImport_stopsAtNextPass` | that one (2, 4) | R1 (R1) | 04:18:47Z, three proofs ok |
| M-2b | the same | that one (2, 4) | R1 (R1) | 04:20:20Z, three proofs ok |
| M-3a | `executeRestoreWithValues_cancelledAfterThirdInsert_stopsAtNextPass`, `executeRestoreWithValues_cancelledBeforeFirstPass_insertsNothing` | those two (3, 5; 0, 5) | C1 (C1) | 04:22:05Z, three proofs ok |
| M-3b | the same two | those two (3, 5; 0, 5) | C1 (C1) | 04:23:55Z, three proofs ok |

Every other case passed in every conclusive run; rows D62 to D64 not used. **Ruling 118 was used once:** in the first M-1b run the class `RestoreWorkerCheckpointTest` failed as a class before any case ran, "Couldn't create lock file <home>/.robolectric-download-lock" (Access is denied). `net=ok`,
`again=yes`; the repeat was judged alone and every class ran. No setting was changed.

**Notes for the planner (ruling 141; no command and no evidence set was changed here).**
- Of the standard set only `I<k>-warnings.txt` is built from the gate log's warning lines (filter WR). `I<k>-gates.txt` has no warning line, before or now. The error-class search for `^e: ` reads the gate log too.
- `I4-warnings.txt`: 117 lines, 39 of them `w: ` lines with file and line number. `I5-warnings.txt`: 140 lines, no `w: ` line, 26 "Problem found: Kotlin compiler" lines without the file (the `Location:` line does not match the filter).
- The gate log is no complete list: "Cast is redundant" appears 15 times, in the writer pass 20 times.
- CMP does not read `warnings.txt`; the increments compared it separately and wrote the result into the log. From I5 on such a comparison is no check of compiler warnings. KC and the writer pass still print `w: ` lines. KC is planned at I4 and I5 only and covers main code only.

**Must hold (AC-10):** gates green: yes. Both Kotlin lines 2.4.21: yes. F-1 rule: yes. Six mutations detected by the same named tests: yes. KSP list as I4 and I0: yes. No forced change in `app/src/main`; F2 and F4 not triggered (AC-5 "not triggered" so far).

Commit: `U-071 S2-I5: Kotlin 2.4.21 (plugin and stdlib)`, 61 files listed; its id is recorded in the next entry.

### Hand-over state of session C

- I5 is complete. In effect: Gradle 9.9.2, KSP 2.3.14, AGP 9.5.2, Hilt 2.60.1, Kotlin 2.4.21.
- Rows fired in this part: D39/D40 (accepted by ruling 140). Fallbacks: none. Gradle runs of session C: 15 (5 and 10; the plan's 14 and one repeat).
- Substitutions: the scripts were generated from the committed `plan.md` of `df94dd41` (blob `7c6beb7f…`, the same at `eddb0982` and `f4af1f12`), not from the working copy the planner is editing.
- `app/build` holds the outputs of the last mutation run (compiled from a mutated `RestoreWorker.kt`) and is no evidence; the next gate starts with `clean`. The work folder holds I5's coverage report (`I5-jacoco.xml`), R8 outputs, generated sources and Kotlin class files.
- For the final pass (row D112): still only `guava-parent-33.6.0-jre.pom`, brought by I4.

Next: I6 step 1 (a new session starts with 4.R; first `net "$(lastrun)"` and `base I5`)

## Session D: S2-I6, S2-I7 (rulings 138, 144: no run with `--refresh-dependencies`; I7's first downloads may start)

### Resume check (plan 4.R, 2026-12-23T04:32:54Z)

- `work-exit=0`; HEAD `6f878903`; the newest story commit is `b825ef9f` (I5), equal to `LAST`. The two commits since are documents only; nothing before `foreign-on-paths-end` or `porcelain-end`;
  `vm-clean-exit=0`; two `LOCAL ADDITION` lines; no probe; seven `APPLYING` headings and seven `restored` lines; no Gradle process at all; index clean. The three build files have HEAD's blobs. All eleven tool blobs equal plan 4.0's list.
- `net "$(lastrun)"` on `M-3b.log`: `net=ok exit=1` (a mutation run, expected to fail), `last-run-net-exit=0`; `again` on it: `again=yes`. `base I5`: `base-ok I5`.
- VER(`resume-version-d`) 04:33:13Z, 2 s, `exit=0`, `net=ok`: Gradle 9.9.2, the Daemon JVM line citing `gradle/gradle-daemon-jvm.properties`.

I5 commit: `b825ef9f`.

### S2-I6: androidx.hilt 1.4.0 (AC-11)

- Before the edit: `inv_check.py` written with the Write tool, blob `522ea48bfc0a0d8cdf9f4b6edbbc95ce39345cc4` as in plan 4.0; `I5-kclasses.txt` has 125 lines.
- E6.1 and E6.2 applied.

`net=ok` after every run.

| Step | Started | Duration | Result | Evidence |
|------|---------|----------|--------|----------|
| 1 E6.1, E6.2 | | | `app/build.gradle` `2 2` | `I6-checks.txt` |
| VMP 1 | 04:33Z | | `rs-ok 1`, `vm-pristine-exit=0` | |
| VMP 2, WP(6) | 04:33:59Z | 242 s | `exit=1`, only `:app:lintDebug` failed (33 errors, 18 filtered, as before); backgrounded (row D53), notice awaited | `I6-writer.txt` |
| VMP 3, proof | | | configuration block unchanged; 0 removed or altered; 15 added in 8 components; `proof-exit=0`; `trust=3 also-trust=0`; numstat `61 0`; now 934 components, 1,713 artifacts | `I6-vm-proof.txt`, `I6-vm-added.txt` |
| VMP 4a | | | `cold-meta-exit=0`; `missing=1`, `unread-new=0`: only `guava-parent-33.6.0-jre.pom`, known from I4; I6 adds no gap (row D112) | `I6-cold-meta.txt` |
| VMP 5, ENF(6) | 04:38:23Z | 15 s | `exit=0` | `I6-enforced.txt` |
| G(6) | 04:38:46Z | 212 s | `exit=0`; 881 tests, 0 failures, 0 errors, 2 skipped; 18 floors hold; backgrounded (row D53) | `I6-gates.txt`, `I6-warnings.txt`, EV-T, EV-B |
| CMP(6), CMX(6), CK(6) | 04:42Z | | decided below | `I6-compare.txt`, `I6-kotlin-warnings.txt`, `I6-checks.txt` |
| 2 DEP(6) release | 04:43:09Z | 15 s | `exit=0`; `TOTAL 84 MULTI 0` | `I6-deps-releaseRuntime.txt`, `…-tree.txt` |
| 2 DEP(6) test | 04:43:26Z | 15 s | `exit=0`; `TOTAL 135 MULTI 0` | (work folder; not in the commit list) |

**Group review (VMP 4).** Every group is an expected one (row D30 not used); origins read from the module files Gradle resolved.

| Group | Added | Belongs to |
|-------|-------|-----------|
| `androidx.hilt` (3) | `hilt-work`, `hilt-common`, `hilt-compiler` 1.4.0 | the raised component |
| `androidx.room` (1) | `room-compiler-processing` 2.8.4 | named by `hilt-compiler` 1.4.0 |
| `com.squareup` (3) | `kotlinpoet`, `kotlinpoet-jvm`, `kotlinpoet-javapoet` 2.0.0 | named by `room-compiler-processing` 2.8.4 (`-jvm` is the variant of `kotlinpoet`) |
| `org.jetbrains.kotlin` (1) | `kotlin-reflect` 2.0.10 | named by `kotlinpoet-jvm` 2.0.0; on the annotation processor's classpath only |

**Comparison with I5 (decides).**
- Equal: kept names (both lists), `seeds-core` (`changed=0`: ruling 58 not needed), `usage-core`, R8 sections (`ALL EQUAL`: ruling SC-P1 and the jar proof not needed), merged and packaged manifests, KSP list (also equal to I0 and I4), cases, totals, javap 61, 61, 52,
  `services-pairs` and the `ENTRY` names; 27 manifest classes, `not-identity=0`, all ten `rules` lines `OK`, `min_api: 24`; invariants, `so=0`, nine self-mapped classes, backup descriptor `4 4 2 2`.
- **APK entries (row D44):** one entry added in each APK, `META-INF/androidx/hilt/hilt-common/LICENSE.txt` (debug 537, release 517 entries). It is in the resolved `hilt-common-1.4.0.jar` (`zip-list`). Explained by androidx.hilt.
- **Coverage (D39, ruling 131):** `cov-diff-exit=0`, every total equal. `NOISE activity/MainViewModel` 52 to 50 of 110; `LINE-NOISE` `MainViewModel.kt` `:255`, `:256`, two of the ten lines of the known alternation. `activity` 196 of 1,008 (I0 198, lowest allowed 188; `bound-exit=0`). `worker` 10/10 (row D60 not used).
- **Class inventory (ruling 140):** 437 classes and 125 compiled Kotlin classes, `new 0, gone 0`, `inventory-exit=0`; the exception was not needed.
- **Compiler warnings (ruling 141):** 31 in WP(6), 31 in WP(5) (main debug 2, main release 2, unit tests 27); no `NEW-WARNING`, no `GONE-WARNING`; `kwarn-exit=0`. No line of `I6-kotlin-warnings.txt` names `coroutineContext` (searched separately, count 0; F-1 rule).
- `I6-warnings.txt` (Gradle, plugins, javac): the same lines as I5's apart from a temporary file's number in the known manifest-merger warning. No error-class item.
- Record only: mapping lines, class definitions, method ids and the release dex size equal I5's; the hash of `baseline.prof` changed; debug APK 6,483,126 to 6,486,865 bytes, release 1,966,532 to 1,970,264.

**DEP(6) (AC-17 (e)).** Release and test classpath against I5: only `androidx.hilt:hilt-work` and `:hilt-common`, 1.2.0 to 1.4.0. The 19 S4-owned lines equal I5's and I0's (row D31 not used; N13 settled).

**Step 3 (AC-11).** Both lines read 1.4.0. `WorkManagerSchedulerTest` 25 of 25, `BackupTriggerWorkerTest` 15 of 15 (`ic1_hiltWiring_assistedFactoryIsBoundUnderThePersistedClassName` among them) and all 101 cases of the `BackupWorker…` and `RestoreWorker…` classes `PASS`, with no test file changed. Rows D66, D67 not used.

**Must hold (AC-11):** gates green: yes. The factory path tests pass unmodified: yes. KSP list as I4: yes. No fallback, no forced change.

Commit: `U-071 S2-I6: androidx.hilt 1.4.0`, 40 files listed; its id is recorded in the next entry.

### S2-I7: Robolectric 4.18.1 (AC-12; D7)

I6 commit: `80b55ec567d34979819122bb3412145839c6d373` (40 files staged).

- Before the edit, 04:44Z: `base-ok I6`; `I6-kclasses.txt` has 125 lines. E7.1 applied (`1 1`); E7.2 waits for the D7 result. VMP 1: `rs-ok 1`, `vm-pristine-exit=0`.
- The `android-all-instrumented` folder listing equals `I0-android-all.txt` (15 folders); only Robolectric 4.15.1 is in the Gradle cache.
- **first-downloads-begin 2026-12-23T04:44:55Z**: I7's first downloads (the Robolectric 4.18.1 libraries through Gradle, the `android-all` jars through Robolectric's own resolver) begin now, with WP(7), as allowed by ruling 144.
- **WP(7), 04:45:11Z, 236 s, `exit=1`, `net=ok`, D73 search no hit: 36 TLS cases failed; rows D27, D37, D72: stop** (below). G(7) is not run. Row D72 asks for the probe's "after" list, so the probe runs once:
- PROBE APPLYING 2026-12-23T04:50:10Z (copy of `evidence/tools/U071ProviderProbeTest.java.txt` to `app/src/test/java/com/zegoggles/smssync/mail/ssl/U071ProviderProbeTest.java`)
- PROBE removed 2026-12-23T04:50:56Z absent-ok test-porcelain-ok

#### I7 STOPPED at VMP step 2 by row D72 (through D27 and D37); no commit

| Step | Started | Duration | Result | Evidence |
|------|---------|----------|--------|----------|
| 1 E7.1 | | | `app/build.gradle` `1 1` | |
| VMP 2, WP(7) | 04:45:11Z | 236 s | `exit=1`, `net=ok`; **two** failed tasks: `:app:lintDebug` (33 errors, 18 filtered, as before) and `:app:testDebugUnitTest`: 881 tests, **36 failures**, 0 errors, 2 skipped; backgrounded (row D53), notice awaited | `I7-writer.txt` |
| VMP 3, proof (read for the report) | | | configuration block unchanged; 0 removed or altered; 60 added in 32 components; `proof-exit=0`; `trust=3 also-trust=0`; numstat `244 0`; 966 components, 1,773 artifacts | `I7-vm-proof.txt`, `I7-vm-added.txt` |
| VMP 4a (the same) | | | `missing=1` (I4's `guava-parent-33.6.0-jre.pom`), `unread-new=0` | `I7-cold-meta.txt` |
| 8 probe, for row D72 | 04:50:24Z | 30 s | `exit=0`, `net=ok`; eight lines | `I7-probe.txt` |

Not run: ENF(7), G(7), EV-T, EV-B, CMP, CMX, CK, DEP(7), the `monitor` check, E7.2. The coverage tasks of WP(7) did not run, because they depend on the failed test task. **The pass is not a passed one:** the file must be written again from VMP step 1.

**Why this row.** Not D73: its search found no hit, and the one new Android image arrived. Not D69: all six D7 strings count 0 in the log and in the XML, so no `--add-opens` flag is named, E7.3 has nothing to add, and F5, which the plan reaches through D69, is not triggered as
written. Not ruling 118: no lock-file message. The scan was made on WP(7), not on G(7).

**The two causes (raw XML kept in the work folder, `i7-wp-xml`).**

1. **33 cases: `java.lang.ExceptionInInitializerError`,** caused by "java.lang.SecurityException: Framework jar verification can not be initialized", caused by "java.security.NoSuchAlgorithmException: error:0c00006f:ASN.1 encoding routines:OPENSSL_internal:DIGEST_AND_KEY_TYPE_NOT_SUPPORTED".
   All 19 cases of `DefaultTrustedSocketFactoryHandshakeTest`, 13 of the 15 of `PinnedCertificateSocketFactoryCreateSocketTest`, the one of `PinnedCertificateSocketFactoryExpiryTest`. In every one the first project frame is the test fixture `TlsTestFixtures.serverContext` (`:358`,
   `KeyStore.setKeyEntry`); no class of the app is on the stack. The JDK's `javax.crypto.JarVerifier` checks a certificate signature when it is first used, through `org.conscrypt.OpenSSLX509Certificate.verify`, and Conscrypt refuses the certificate's digest and key type.
2. **3 cases: a stated precondition of the test does not hold any more.** "the provider's default socket must enable TLSv1, so that its absence is the factory's doing; default enabled=[TLSv1.2, TLSv1.3]; expected to contain: TLSv1; but was: [TLSv1.2, TLSv1.3]":
   `DefaultTrustedSocketFactoryHardeningTest#createSocket_legacyProtocols_notEnabled_althoughProviderEnablesThemByDefault` (AC-1 (c)), `PinnedCertificateSocketFactoryCreateSocketTest#createSocket_implicit_…` and `#createSocket_layered_appliesDefaultFactoryProtocolAndCipherHandling` (AC-2 (b)).

**What still passes.** U-066's exact-list cipher tests (four `…areExactlyTheAllowedList…` cases), the other cases of `DefaultTrustedSocketFactoryHardeningTest` (13 of 14 pass), all 11 of `DefaultTrustedSocketFactoryJdkProviderTest` (guards and both modes: A14 holds in this run), all 14 of `…SniTest`, all 8 of
`PinnedCertificateSocketFactoryTest`, and every test outside these TLS classes. No test source was changed.

**Both lists (row D72; `I0-probe.txt` against `I7-probe.txt`).**

| Probe line | I0 | I7 |
|------------|----|----|
| `sdk_int`, `tls_provider`, `socket_enabled_cipher_suites` (18 suites) | 29; `Conscrypt version 1.0` | equal |
| providers | …, `BC version 1.8` | …, `BC version 1.86`; the other 14 equal, same order |
| `default_protocols`, `supported_protocols`, `socket_enabled_protocols` | TLSv1, TLSv1.1, TLSv1.2, TLSv1.3 | TLSv1.2, TLSv1.3 |
| `supported_cipher_suites_count` | 25 | 24 |

**Cause.** *Established:* the POM of `robolectric` 4.18.1 names `conscrypt-openjdk-uber` 2.8.0; until now only 2.5.2 was in the verification file; the failing call is inside Conscrypt; the provider no longer offers TLSv1 and TLSv1.1 at all. *Inferred:* that Conscrypt 2.8.0 itself, and not Robolectric's
code around it, brings both changes (the library was not exchanged alone, and DEP(7) was not run). *Not known:* which certificate the JDK checks, and which Conscrypt version Robolectric 4.17 (F5) brings; so whether F5 would help is not known. The failures arise in the provider the unit tests use; they show no defect of the app,
and they also leave the handshake behaviour unproven on this version.

**Android image (step 7, partial).** One new folder: `15-robolectric-14663667-2-i7` (beside `15-robolectric-12650502-i7`): jar 206,814,880 bytes, SHA-512 `e2eaa7eb7ddc939e…`; POM 1,393 bytes, `4e037cbec660473b…`; both equal their `.sha512` files. No other new image file.

**For the group review of the next attempt (row D30, not judged):** outside the plan's expected groups for I7 are `com.google.auto.value`, `com.google.errorprone`, `com.google.guava` (33.7.2-jre), `com.google.testparameterinjector`, `com.ibm.icu`, `org.jspecify`, `org.yaml`.

### Hand-over state of session D (stopped)

- Commits: I6, `80b55ec5`. I7 has none; index clean. Row D72 orders no restore, so I7 is left in the tree, uncommitted: `app/build.gradle` (blob `e64bae47…`, E7.1 only), `gradle/verification-metadata.xml` (`d019f835…`; **not equal to HEAD**, written by the pass that had failing tests), this log and five `I7-` evidence
  files (all pass `scan.py`). To discard: `rs app/build.gradle gradle/verification-metadata.xml`.
- No probe, no build in progress. In the tree: Gradle 9.9.2, KSP 2.3.14, AGP 9.5.2, Hilt 2.60.1, Kotlin 2.4.21, androidx.hilt 1.4.0, Robolectric 4.18.1. At HEAD: Robolectric 4.15.1.
- `app/build` holds the outputs of the probe run and is no evidence. The work folder holds I6's coverage report, class list and R8 text outputs, and WP(7)'s test XML.
- Rows fired: D53, D112, D39 (noise), D44 (explained) at I6; D53, D27, D37, D72 (stop) at I7. Fallbacks: none. The lock-file rule (ruling 118) was not needed. Gradle runs of session D: 8.
- Substitutions: the plan's blocks run from scripts generated from the committed `plan.md` of `6f878903`; the probe ran after the writer pass instead of after EV-B, because row D72 asks for its list and G(7) was not reached.
- Needed: a decision by the orchestrator and the Solution Architect on the TLS tests under Robolectric 4.18.1 (Scope Concern 4 and design "In-flight work": CR-014's applier check is to be re-confirmed; a test edit needs an amendment), or on F5.

Next: I7 from VMP step 1 (E7.1 is in the tree), after the decision on row D72

## Session D2: S2-I7a, S2-I7 again (Amendment A8, ruling 148; ruling 138: no run with `--refresh-dependencies`)

### Resume check and step 0 (plan 4.R and A8.5, 2026-12-23T05:55:29Z)

- `work-exit=0`; HEAD `ef84f229`; the newest story commit is `80b55ec5` (I6), equal to `LAST`. The three commits since are documents only; nothing before `foreign-on-paths-end`. The porcelain list shows exactly
  `app/build.gradle` (blob `e64bae47…`, E7.1 only) and `gradle/verification-metadata.xml` (`d019f835…`, `244 0`), so `vm-clean-exit=1`: the state session D left, as A8.5 expects. Besides them only this log and the five `I7-` files; row D90 not used.
- Two `LOCAL ADDITION` lines; no probe; seven `APPLYING` headings and seven `restored` lines; no Gradle process at all; index clean. All twelve tool blobs equal plan 4.0's list.
- `net "$(lastrun)"` on `I7-probe.log`: `net=ok exit=0`, `last-run-net-exit=0`; `again` on it: `again=yes`. `base I6`: `base-ok I6`.
- VER(`resume-version-d2`) 05:55:46Z, 2 s, `exit=0`, `net=ok`: Gradle 9.9.2, the Daemon JVM line citing `gradle/gradle-daemon-jvm.properties`.
- **Step 0, the stopped attempt set aside (05:56Z):** `rs app/build.gradle gradle/verification-metadata.xml` gave `rs-ok 2`, `restored-exit=0`. The five evidence files are renamed to `I7-writer-attempt1.txt`, `I7-vm-proof-attempt1.txt`,
  `I7-vm-added-attempt1.txt`, `I7-cold-meta-attempt1.txt` and `I7-probe-attempt1.txt` (`mv -n`, new names free, hashes equal before and after). `keeplog` renamed the five raw logs (`keep=ok attempt1` each). The first attempt's part above stays as written.

### S2-I7a: TLS tests independent of the provider's old protocol versions (Amendment A8.3 to A8.5; Robolectric 4.15.1)

- The five test files, `DefaultTrustedSocketFactory.java` and `PinnedCertificateSocketFactory.java` have the "before" blobs of A8.3 and A8.4.

`net=ok` after every run.

| Step | Started | Duration | Result | Evidence |
|------|---------|----------|--------|----------|
| 1a `T-1-before` (HEAD's tests) | 05:57:42Z | 106 s | `exit=1` as intended: 10 of 59 fail, exactly the ten names of A8.4, all by assertion; restored 05:59:29Z, three proofs ok | `tls-injection-log.md`, `I7a-T-1-before-cases.txt` |
| 1b `a8.patch`, the helper | 06:00:59Z | | `git apply --check` and `git apply` `exit=0`; all six blobs equal A8.3's "after"; porcelain on `app/src/test` shows exactly these six; nothing else of the build or the app differs from HEAD | `I7a-checks.txt` |
| 1c G(7a) | 06:01:08Z | 227 s | `exit=0`; **881 tests, 0 failures, 0 errors, 2 skipped**; case list and totals equal I6's; count with `--untracked` 881 = `C0`; 18 floors hold; backgrounded (row D53), notice awaited | `I7a-gates.txt`, `I7a-warnings.txt`, EV-T |
| 1f `T-1-after` (edited tests) | 06:05:33Z | 34 s | `exit=1` as intended: 18 of 59 fail, the set of A8.4, all by assertion; restored 06:06:08Z, three proofs ok | `tls-injection-log.md`, `I7a-T-1-after-cases.txt` |

- **The edited tests pass under the real Robolectric runner on 4.15.1 at the first run**, which the plan's self-test could not show (A8.8). Row D116 not used.
- **Coverage against I6 (D39, ruling 131):** `cov-diff-exit=0`. The only lines printed are `ROSE activity/MainViewModel` 50 to 52 of 110 and `LINE-GAINED` `MainViewModel.kt` `:255`, `:256`, the two lines I6 lost: the known alternation (2.6). No other counter changed.
  `activity` 198 of 1,008 (I0 198, lowest allowed 188; `bound-exit=0`). `worker` 10/10.
- **Class inventory:** no `NEW` and no `GONE` line, so `new 0`, `gone 0`. `OldVersionTestTlsProvider` does not appear in the report (0 in the class lines, 0 in the XML).
- **Warnings:** the same lines as I6's apart from a temporary file's number and the order of two lint lines; no error-class item.
- **`T-1-before` against `T-1-after`:** the eight old-version refusals did not notice a removed floor (since U-066) and do so again. The table of A8.4 gives the four JDK-provider cases as a number only; they are the four named for `T-1-before`.
- **O-54:** `lastrun` does not know the names `T-….log`. After each injection run `net` was given that run's own log by name.
- Tests added, deleted or renamed: none (AC-19). No app source is changed (`git status --porcelain -- app/src/main k9mail-vendored` empty).

**Contract adherence.** CNTR-MODERNIZATION-001 (TLS socket factories): production code untouched; its tests pass and T-1 shows that they still guard the TLS 1.2 floor. No other contract is reached by this increment.

Commit: `U-071 S2-I7a: TLS tests independent of the provider's old protocol versions`, 19 files listed; its id is recorded in the next entry.

Next: I7 step 1 (E7.1, VMP(7) with a new WP(7); `<p>` = I6)

### S2-I7, second attempt (Amendment A8): Robolectric 4.18.1 (AC-12; D7)

I7a commit: `b5bfe97d0bf63045bca8c5892d5a6150c7942a1c` (19 files staged).

- PROBE APPLYING 2026-12-23T06:17:44Z (copy of `evidence/tools/U071ProviderProbeTest.java.txt` to `app/src/test/java/com/zegoggles/smssync/mail/ssl/U071ProviderProbeTest.java`)
- PROBE removed 2026-12-23T06:18:39Z absent-ok test-porcelain-ok
- Before the edit, 06:06:58Z: `base-ok I6`, `I6-kclasses.txt` 125 lines, `net` on `T-1-after.log` by name (O-54): `net=ok`.

`net=ok` after every run. **Nothing was downloaded:** the writer log has no download line, and no file was added to Robolectric's folder in the local Maven repository or to the Gradle module cache.

| Step | Started | Duration | Result | Evidence |
|------|---------|----------|--------|----------|
| 1 E7.1 | | | `1 1` (blob `e64bae47…`, as in the first attempt) | |
| VMP 1 | 06:07Z | | `rs-ok 1`, `vm-pristine-exit=0` | |
| VMP 2, WP(7) | 06:07:13Z | 185 s | `exit=1`, only `:app:lintDebug` failed (33 errors, 18 filtered, as before); **881 tests, 0 failures, 0 errors, 2 skipped**: the edited TLS tests pass on 4.18.1; D73 search no hit; backgrounded (row D53), notice awaited | `I7-writer.txt` |
| VMP 3, proof | | | configuration block unchanged; 0 removed or altered; 58 added in 31 components; `proof-exit=0`; `trust=3 also-trust=0`; numstat `236 0`; now 965 components, 1,771 artifacts | `I7-vm-proof.txt`, `I7-vm-added.txt` |
| VMP 4a | | | `cold-meta-exit=0`; `missing=3`, `unread-new=0` (row D112, below) | `I7-cold-meta.txt` |
| VMP 5, ENF(7) | 06:11:21Z | 25 s | `exit=0` | `I7-enforced.txt` |
| G(7) | 06:12:03Z | 222 s | `exit=0`; 881 tests, 0 failures, 0 errors, 2 skipped; 18 floors hold; backgrounded (row D53) | `I7-gates.txt`, `I7-warnings.txt`, EV-T, EV-B |
| CMP(7), CMX(7) | 06:16Z | | decided below | `I7-compare.txt`, `I7-kotlin-warnings.txt` |
| 2 D7 scan, E7.2 | | | all six counts 0 in the log and in the XML, equal to I0; no flag; E7.2 applied (main path), `4 4` with E7.1; it is a comment and was applied after G(7), as step 2 orders | `I7-d7.txt` |
| 3 A14 | | | both annotations at `:140`, `:141`; 11 of 11 cases `PASS`, guards included | `I7-checks.txt` |
| 4 TLS classes | | | handshake 19, hardening 14, JDK provider 11, SNI 14, `PinnedCertificateSocketFactory*` 24: all `PASS`; no test file differs from I7a | `I7-checks.txt` |
| 5 DEP(7) release | 06:16:45Z | 19 s | `exit=0`; `TOTAL 84 MULTI 0`; equal to I6 | `I7-deps-releaseRuntime.txt` |
| 5 DEP(7) test | 06:17:06Z | 11 s | `exit=0`; `TOTAL 135 MULTI 0` | `I7-deps-debugUnitTestRuntime.txt` |
| 6 A21 | | | `monitor` 1.8.0; the AAR's SHA-256 matches the verification file; no metadata file in it (`aar-metadata-exit=1`, `aar-manifest-exit=0`), so it states no `minCompileSdk`; manifest `minSdkVersion="21"` | `I7-monitor.txt` |
| 7 android-all | | | one new folder since I0, `15-robolectric-14663667-2-i7` (SDK 35), fetched by the first attempt; jar and POM equal their `.sha512` files | `I7-android-all.txt` |
| 8 probe | 06:17:57Z | 39 s | `exit=0`; eight lines, equal to `I7-probe-attempt1.txt` | `I7-probe.txt` |
| 9 CK(7) | | | the edits only; nothing before `must-not-change-end`, `test-porcelain-end`, `robolectric-properties-end`; count with `--untracked` 881 | `I7-checks.txt` |
| A8.5 3, T-1 to T-4 | 06:19:21Z to 06:24:10Z | 72, 48, 49, 44 s | 18, 7, 8 and 17 of 59 fail: the sets of A8.4, all by assertion; each restored, three proofs ok | `tls-injection-log.md`, `I7-T-{1,2,3,4}-cases.txt` |

**Group review (VMP 4).**

| Group | Added | Belongs to |
|-------|-------|-----------|
| `org.robolectric` (13) | twelve modules 4.18.1, `nativeruntime-dist-compat` 1.0.20 | the raised component |
| `org.conscrypt` (1), `org.bouncycastle` (2) | `conscrypt-openjdk-uber` 2.8.0; `bcprov-jdk18on` 1.86, `bc-jdk18on-bom` 1.86.2 | expected; named by the POM of `robolectric` 4.18.1 |
| `org.ow2.asm` (3), `androidx.test` (1) | 9.11.1; `monitor` 1.8.0 | expected |
| `androidx.test.espresso` (1) | `espresso-idling-resource` 3.7.0 | **flagged, row D30**: named by `robolectric` 4.18.1's POM |
| `com.google.testparameterinjector` (2), `org.yaml` (1) | 1.25 (parent: `.pom` only); `snakeyaml` 2.7 | **flagged, row D30**: named by `robolectric` 4.18.1's POM |
| `com.ibm.icu` (1), `com.google.auto.value` (2) | `icu4j` 79.1; 1.11.1 (parent: `.pom` only) | **flagged, row D30**: named by `shadows-framework` 4.18.1's POM |
| `com.google.guava` (1), `org.jspecify` (1), `com.google.errorprone` (2) | `guava` 33.7.2-jre; `jspecify` 1.0.1; 2.50.0 (parent: `.pom` only) | **flagged, row D30**: `guava` by several Robolectric 4.18.1 POMs, `jspecify` by `annotations` 4.18.1, `error_prone_annotations` by `guava` 33.7.2-jre |

**For the final pass (row D112).** `cold_meta.py` lists I4's `guava-parent-33.6.0-jre.pom` and two new gaps of I7: `guava-parent-33.7.2-jre.pom` (named by `guava` 33.7.2-jre) and `bc-jdk18on-bom-1.86.2.pom` (named by `robolectric` 4.18.1; the
component itself is listed with its `.module` file). The first attempt's pass, which filled the cache, had written 60 entries in 32 components and showed neither gap; the one component this pass lacks is `guava-parent`
33.7.2-jre. This is the effect that Amendment A6 describes: a warm pass does not read again what is already parsed in the cache. ENF(7) and G(7) pass on this cache; on a cold one the two files would be missed until I14's complete pass (R25).

**Comparison with I6 (decides).**
- Equal: kept names (both lists), `seeds-core` (`changed=0`), `usage-core`, R8 sections (`ALL EQUAL`), merged manifests (bytes too) and packaged ones, both APK entry lists and the `ENTRY` names, KSP list, cases, totals, javap 61, 61, 52, `services-pairs`; 27 manifest classes, `not-identity=0`, all ten
  `rules` lines `OK`, `min_api: 24`; invariants, `so=0`, nine self-mapped classes, backup descriptor `4 4 2 2`. Against I0 only the differences accepted at I3 to I6.
- **Coverage (D39, ruling 131):** `cov-diff-exit=0`, every total equal. `NOISE` in `activity`, 8 lines together: `MainViewModel` 50 to 48 of 110, `MainViewModel$observeBackupWork$1$1` 6 to 0 of 9; `LINE-NOISE` `MainViewModel.kt` `:203`-`:206`, `:209`, `:213`, `:246`, `:266`, all in the two known blocks (2.6).
  **`activity` covers 188 of 1,008, exactly the lowest value ruling 142 allows** (`bound-exit=0`); it is the lower of the two expected values, and G(7a) of the same session read 198. `worker` 10/10.
- **Class inventory:** 437 classes, 125 compiled Kotlin classes, `new 0, gone 0`, `inventory-exit=0`. The helper `OldVersionTestTlsProvider` is not in the report.
- **Compiler warnings (ruling 141):** 31 in WP(7), 31 in WP(6) (main debug 2, main release 2, unit tests 27); no `NEW-WARNING`, no `GONE-WARNING`; `kwarn-exit=0`. No line of `I7-kotlin-warnings.txt` names `coroutineContext` (searched separately, count 0).
- `I7-warnings.txt` (Gradle, plugins, javac): I6's lines, with Conscrypt's restricted-method notice now naming `conscrypt-openjdk-uber` 2.8.0. No error-class item.
- Record only: mapping lines, dex counts, APK sizes and both baseline-profile hashes equal I6's; the release APK's hash differs, its size and entry list do not.

**DEP(7).** Release: equal to I6 (row D31 not used). Test classpath against I6: Robolectric 4.15.1 to 4.18.1 (`nativeruntime-dist-compat` 1.0.17 to 1.0.20); **`org.conscrypt:conscrypt-openjdk-uber` 2.5.2 to 2.8.0; `org.bouncycastle:bcprov-jdk18on` 1.80 to 1.86, with the new `bc-jdk18on-bom` 1.86.2**; ASM 9.8 to
9.11.1; `androidx.test:monitor` 1.7.2 to 1.8.0; `espresso-idling-resource` 3.6.1 to 3.7.0; `auto-value-annotations` 1.11.0 to 1.11.1; `error_prone_annotations` 2.36.0 to 2.50.0 (`error_prone_annotation` 2.38.0 gone); `guava` 33.4.8-jre to 33.7.2-jre; `j2objc-annotations` 3.0.0 to 3.1; `test-parameter-injector` 1.18
to 1.25; `icu4j` 77.1 to 79.1; `jspecify` 1.0.0 to 1.0.1; `snakeyaml` 2.4 to 2.7. The 22 S4-owned lines on the test classpath are equal, so nothing is handed over to U-073 here.

**Probe, before and after (AC-12 (d), row D96).** Every TLS test passes, so each difference is classified. The two libraries changed at this increment (DEP(7)), so the differences are Robolectric's and not "since the start".

| Probe line | I0 | I7 | Class |
|------------|----|----|-------|
| providers | …, `BC version 1.8` | …, `BC version 1.86`; the other 14 equal, same order | provider version: BouncyCastle 1.80 to 1.86 |
| `tls_provider` | `Conscrypt version 1.0` | equal | none visible: the library always prints 1.0; DEP(7) shows 2.5.2 to 2.8.0 |
| `default_protocols`, `supported_protocols`, `socket_enabled_protocols` | TLSv1, TLSv1.1, TLSv1.2, TLSv1.3 | TLSv1.2, TLSv1.3 | protocol change: TLSv1 and TLSv1.1 are no longer supported (Conscrypt 2.8.0) |
| `supported_cipher_suites_count` | 25 | 24 | suite set, supported only: `SSL_RSA_WITH_3DES_EDE_CBC_SHA` is gone (the name is from the plan and the plan review; the probe prints the count); it was not among the enabled ones |
| `sdk_int`, `socket_enabled_cipher_suites` (18) | 29; the 18 | equal, same order | none |

**Text for CR-014 (applier check; the plan-review report's text, which the story's A8 block puts in place of the sentence in A8.6; the change record itself is not edited here):** "Confirmed against Robolectric 4.18.1 (Conscrypt 2.8.0), story U-071: the 18 cipher suites the provider enables by default are unchanged, and
U-066's exact-list tests pass unedited, so part H, checks 1, 2 and 4 stand. The provider no longer supports TLS 1.0 and 1.1. The statement that a client with the provider's defaults completes a handshake at TLS 1.1 and 1.0 under the test provider holds for Conscrypt 2.5.2 only. V1 is now shown on the enabled lists: on a
test-only provider that has the two versions enabled by default, and on the JDK provider, which supports them. A server that selects an old version is answered with the alert protocol_version; under Conscrypt 2.8.0 that alert is the provider's own and does not show the app's part. The line numbers of the test traces have moved."
What the build adds to it: the four exact-list cases `PASS` under the real Robolectric runner on 4.18.1, unedited, and T-1 to T-4 fail exactly the expected sets. The security review confirms it next (A8.6).

**Injections, one observation.** On 4.18.1 the 12 helper cases catch T-1 in the helper's last check (the list the default factory works out), on 4.15.1 one check earlier (the socket's enabled list): under Conscrypt 2.8.0 the factory's static list holds no old version even without the floor. So on 4.18.1 that last check is what
makes these cases notice a removed floor; it must not be dropped as redundant.

**Must hold (AC-12):** gates green with no flag: yes. Both modes offered, guards pass: yes. TLS classes pass as I7a left them, U-066's four exact-list tests never edited: yes. `robolectric.properties` unchanged: yes. No fallback; F5 not triggered.

**Contract adherence.** CNTR-MODERNIZATION-001: production TLS code untouched, its tests pass and still detect T-1 to T-4. CNTR-MODERNIZATION-002, -003: backup exclusions `4 4 2 2`, Tink rule and seeds equal (`I7-r8.txt`, `I7-compare.txt`). CNTR-MODERNIZATION-004, -005: worker names, constructors and the `BACKUP` receiver's
manifest entry equal (the same files).

Commit: `U-071 S2-I7: Robolectric 4.18.1`, 53 files listed; its id is recorded in the next entry.

### Hand-over state of session D2

- I7a (`b5bfe97d`) and I7 are complete. In effect: Gradle 9.9.2, KSP 2.3.14, AGP 9.5.2, Hilt 2.60.1, Kotlin 2.4.21, androidx.hilt 1.4.0, Robolectric 4.18.1.
- Rows fired: D53 (three times), D30, D112, D39 (noise), D96. No stop row. Fallbacks: none; A8.7's order not taken. The lock-file rule (ruling 118) was not needed. Gradle runs: 14, as planned.
- Handling by O-54: after each of the six injection runs `net` was given that run's log by name. The last raw Gradle log is `T-4.log`; `lastrun` would name `I7-probe.log`, so the next session gives `T-4.log` to `net` itself (`net=ok exit=1`, expected to fail).
- Substitutions: the plan's blocks run from scripts generated from the committed `plan.md` of `ef84f229`; the injections run from one script that restores and proves the file right after the run.
- `app/build` holds the outputs of the last injection run (compiled from a changed `DefaultTrustedSocketFactory.java`) and is no evidence; the next gate starts with `clean`. The work folder holds I7's coverage report, class list and writer log.
- Not shown: the suite on Temurin 25 (first hosted CI run); a completed TLS 1.0 or 1.1 handshake (H-14).

Next: I8 step 1 (a new session starts with 4.R; first `net` on `T-4.log` by name, then `base I7`)

## Session E: S2-I8, S2-I9, S2-I10, S2-I11 (AC-13; ruling 138: no run with `--refresh-dependencies`)

### Resume check (plan 4.R, 2026-12-23T06:28:06Z)

- `work-exit=0`; HEAD `fb0ab950`, the newest story commit (I7) and equal to `LAST`; no commit since; nothing before `foreign-on-paths-end` or `porcelain-end`; `vm-clean-exit=0`; two `LOCAL ADDITION` lines; no probe; seven `APPLYING`
  headings and seven `restored` lines; no Gradle process at all; index clean. All twelve tool blobs equal plan 4.0's list.
- `lastrun` names `I7-probe.log`: `net=ok exit=0`, `last-run-net-exit=0`. By O-54 `net` was also given `T-4.log`, the newest raw log, by its name: `net=ok exit=1` (an injection run, meant to fail); `again` on it: `again=yes`.
- `base I7`: `base-ok I7`; `I7-kclasses.txt` has 125 lines.
- VER(`resume-version-e`) 06:28:21Z, 2 s, `exit=0`, `net=ok`: Gradle 9.9.2, the Daemon JVM line citing `gradle/gradle-daemon-jvm.properties`.

### S2-I8: Mockito 5.24.0 (AC-13)

I7 commit: `fb0ab950611c06e05ce3cb8f8f4bc2aacc364c86`.

`net=ok` after every run. The writer log has no download line.

| Step | Started | Duration | Result | Evidence |
|------|---------|----------|--------|----------|
| E8 | | | `mockito-core` 5.18.0 to 5.24.0; `app/build.gradle` `1 1` | `I8-checks.txt` |
| VMP 1 | 06:28Z | | `rs-ok 1`, `vm-pristine-exit=0` | |
| VMP 2, WP(8) | 06:28:48Z | 221 s | `exit=1`, only `:app:lintDebug` failed (33 errors, 18 filtered, as before); 881 tests, 0 failures; backgrounded (row D53), notice awaited | `I8-writer.txt` |
| VMP 3, proof | | | configuration block unchanged; 0 removed or altered; 7 added in 4 components; `proof-exit=0`; `trust=3 also-trust=0`; numstat `29 0`; now 969 components, 1,778 artifacts | `I8-vm-proof.txt`, `I8-vm-added.txt` |
| VMP 4a | | | `cold-meta-exit=0`; `missing=3`, `unread-new=0`: the three known gaps of I4 and I7; I8 adds none (row D112) | `I8-cold-meta.txt` |
| VMP 5, ENF(8) | 06:32:49Z | 22 s | `exit=0` | `I8-enforced.txt` |
| G(8) | 06:33:19Z | 198 s | `exit=0`; 881 tests, 0 failures, 0 errors, 2 skipped; 18 floors hold; backgrounded (row D53) | `I8-gates.txt`, `I8-warnings.txt`, EV-T, EV-B |

**Group review (VMP 4).** Both groups are expected ones (row D30 not used): `org.mockito` (1), `mockito-core` 5.24.0, the raised component; `net.bytebuddy` (3), `byte-buddy` and `byte-buddy-agent` 1.17.7, named by its POM, and their parent (`.pom` only). `objenesis` stays
3.3, which was on file.

**Byte Buddy and Java 25 (row D76 not used).** Resolved version 1.17.7, as expected. Stated fact of the supplement, Q-9 (not read again here): Byte Buddy's release notes, version 1.17.5 of 30 March 2025, say that ASM was updated to 9.8 to support Java 25 (`https://github.com/raphw/byte-buddy/blob/master/release-notes.md`,
fetched 2026-11-21); the Mockito 5.24.0 entry is silent on Java 25.

**JEP 451 debt (nothing changed).** The plan's search in the gate log counts 0, because the test JVM's error output goes into the JUnit XML and not into Gradle's log. **The warning is there:** "Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the
JDK" and "A Java agent has been loaded dynamically" stand in four of the 94 XML files of G(8), so the 0 in `I8-checks.txt` does not mean that the debt is gone.

**Comparison with I7 (decides).**
- Equal: kept names (both lists), `seeds-core` (`changed=0`), `usage-core`, R8 sections (`ALL EQUAL`), merged manifests (bytes too) and packaged ones, both APK entry lists and the `ENTRY` names, KSP list, cases, totals, javap 61, 61, 52, `services-pairs`; 27 manifest classes, `not-identity=0`, all ten
  `rules` lines `OK`, `min_api: 24`; invariants, `so=0`, nine self-mapped classes, backup descriptor `4 4 2 2`. Against I0 only the differences accepted at I3 to I6.
- **Coverage (D39, ruling 131):** `cov-diff-exit=0`, every total equal. `ROSE activity/MainViewModel` 48 to 52 of 110 and `activity/MainViewModel$observeBackupWork$1$1` 0 to 6 of 9; `LINE-GAINED` `MainViewModel.kt` `:203`-`:206`, `:209`, `:213`, `:246`, `:255`, `:256`, `:266`: the ten lines of the known alternation (2.6).
  `activity` 198 of 1,008 (I0 198, lowest allowed 188; `bound-exit=0`). `worker` 10/10.
- **Class inventory:** 437 classes, 125 compiled Kotlin classes, `new 0, gone 0`, `inventory-exit=0`.
- **Compiler warnings (ruling 141):** 31 in WP(8), 31 in WP(7) (main debug 2, main release 2, unit tests 27); no `NEW-WARNING`, no `GONE-WARNING`; `kwarn-exit=0`. No line of `I8-kotlin-warnings.txt` names `coroutineContext` (searched separately, count 0).
- `I8-warnings.txt` (Gradle, plugins, javac): I7's lines apart from a temporary file's number and the order of two lint lines. No error-class item.
- Record only: `I8-r8.txt` equals I7's line for line (dex counts, both baseline-profile hashes); APK sizes and mapping lines equal; only the release APK's hash differs.
- The release classpath was not reported: the plan has no DEP run at I8 to I11. The equal release APK entry list, seeds, R8 sections and dex counts show no trace of a change; I14's DEP is the direct check.

**Must hold (AC-13):** gates green: yes. One component changed: yes. All comparison cells equal: yes. No test file changed; the authoritative count with `--untracked` is 881. No fallback.

Commit: `U-071 S2-I8: Mockito 5.24.0`, 37 files listed; its id is recorded in the next entry.

Next: I9 step 1

### S2-I9: Truth 1.4.5 (AC-13)

I8 commit: `e4fe1917694306baa1cccd8facc9b5d78f42df8d` (37 files staged).

- Before the edit, 06:38Z: `base-ok I8`; the class list `I8-kclasses.txt` has 125 lines.
- **Correction to the I8 entry:** "The writer log has no download line" does not mean that nothing was fetched. In this form Gradle prints no download lines. By the dates in the Gradle module cache WP(8) fetched the POM of `mockito-core` 5.24.0 (06:29:18Z; the jar was there from another project), and WP(9) fetched Truth's two POMs
  and jar and the `guava` 33.4.3-android metadata (06:39Z). `net=ok` in both runs. I7's sentence "Nothing was downloaded" rests on more: it also compared the cache.

`net=ok` after every run.

| Step | Started | Duration | Result | Evidence |
|------|---------|----------|--------|----------|
| E9 | | | `truth` 1.4.4 to 1.4.5, double quotes kept; `app/build.gradle` `1 1` | `I9-checks.txt` |
| VMP 1 | 06:38Z | | `rs-ok 1`, `vm-pristine-exit=0` | |
| VMP 2, WP(9) | 06:38:45Z | 187 s | `exit=1`, only `:app:lintDebug` failed (33 errors, 18 filtered, as before); 881 tests, 0 failures; backgrounded (row D53), notice awaited | `I9-writer.txt` |
| VMP 3, proof | | | configuration block unchanged; 0 removed or altered; 7 added in 6 components; `proof-exit=0`; `trust=3 also-trust=0`; numstat `33 0`; now 975 components, 1,785 artifacts | `I9-vm-proof.txt`, `I9-vm-added.txt` |
| VMP 4a | | | `cold-meta-exit=0`; `missing=3`, `unread-new=0`: the three known gaps of I4 and I7; I9 adds none (row D112) | `I9-cold-meta.txt` |
| VMP 5, ENF(9) | 06:42:14Z | 15 s | `exit=0` | `I9-enforced.txt` |
| G(9) | 06:42:41Z | 167 s | `exit=0`; 881 tests, 0 failures, 0 errors, 2 skipped; 18 floors hold; ended in the foreground | `I9-gates.txt`, `I9-warnings.txt`, EV-T, EV-B |

**Group review (VMP 4).** All three groups are expected ones (row D30 not used). The only code artifact is `truth-1.4.5.jar`.

| Group | Added | Belongs to |
|-------|-------|-----------|
| `com.google.truth` (2) | `truth` 1.4.5; `truth-parent` 1.4.5 (`.pom` only) | the raised component |
| `com.google.guava` (2) | `guava` 33.4.3-android (`.module` only), `guava-parent` 33.4.3-android (`.pom` only) | named by `truth`; no jar is recorded, because the test classpath already resolves a newer `guava` (33.7.2-jre at DEP(7)) |
| `com.google.errorprone` (2) | `error_prone_annotations` and `error_prone_parent` 2.41.0 (`.pom` only) | named by `truth-parent` 1.4.5; the same reason |

**Comparison with I8 (decides).**
- All 19 `vs I8` comparisons read `exit=0`, the raw coverage files included: kept names (both lists), `seeds-core` (`changed=0`), `usage-core`, R8 sections (`ALL EQUAL`), merged and packaged manifests, both APK entry lists and the `ENTRY` names, KSP list, cases, totals, javap 61, 61, 52, `services-pairs`; 27 manifest
  classes, `not-identity=0`, `rules-exit=0`, `min_api: 24`; invariants, `so=0`, nine self-mapped classes, backup descriptor `4 4 2 2`. Against I0 only the differences accepted at I3 to I6.
- **Coverage (D39, ruling 131):** `cov-diff-exit=0` with no line printed: equal class by class and line by line. `activity` 198 of 1,008 (lowest allowed 188; `bound-exit=0`). `worker` 10/10.
- **Class inventory:** 437 classes, 125 compiled Kotlin classes, `new 0, gone 0`, `inventory-exit=0`.
- **Compiler warnings (ruling 141):** 31 in WP(9), 31 in WP(8) (main debug 2, main release 2, unit tests 27); no `NEW-WARNING`, no `GONE-WARNING`; `kwarn-exit=0`. No line of `I9-kotlin-warnings.txt` names `coroutineContext` (searched separately, count 0).
- `I9-warnings.txt`: I8's lines apart from a temporary file's number. No error-class item.
- Record only: `I9-r8.txt` equals I8's line for line; APK sizes and mapping lines equal; only the release APK's hash differs. No DEP run is planned here (as at I8).

**Must hold (AC-13):** gates green: yes. One component changed: yes. All comparison cells equal: yes. No test file changed; count with `--untracked` 881. No fallback.

Commit: `U-071 S2-I9: Truth 1.4.5`, 37 files listed; its id is recorded in the next entry.

Next: I10 step 1

### S2-I10: GreenMail 2.1.15 (AC-13)

I9 commit: `4d1fa222482c8d9baf02a61764e544d04a031519` (37 files staged).

- Before the edit, 06:46Z: `base-ok I9`; the class list `I9-kclasses.txt` has 125 lines.

`net=ok` after every run. WP(10) fetched GreenMail's files and the new closure (cache dates 06:47Z).

| Step | Started | Duration | Result | Evidence |
|------|---------|----------|--------|----------|
| E10 | | | `greenmail-junit4` 2.1.3 to 2.1.15; `app/build.gradle` `1 1` | `I10-checks.txt` |
| VMP 1 | 06:46Z | | `rs-ok 1`, `vm-pristine-exit=0` | |
| VMP 2, WP(10) | 06:46:44Z | 166 s | `exit=1`, only `:app:lintDebug` failed (33 errors, 18 filtered, as before); 881 tests, 0 failures; ended in the foreground | `I10-writer.txt` |
| VMP 3, proof | | | configuration block unchanged; 0 removed or altered; 19 added in 13 components, 12 of them new; `proof-exit=0`; `trust=3 also-trust=0`; numstat `81 0`; now 987 components, 1,804 artifacts | `I10-vm-proof.txt`, `I10-vm-added.txt` |
| VMP 4a | | | `cold-meta-exit=0`; `missing=2`, `unread-new=0`: **one gap fewer** (row D112, below) | `I10-cold-meta.txt` |
| VMP 5, ENF(10) | 06:49:49Z | 15 s | `exit=0` | `I10-enforced.txt` |
| G(10) | 06:50:12Z | 189 s | `exit=0`; 881 tests, 0 failures, 0 errors, 2 skipped; 18 floors hold; backgrounded (row D53), notice awaited | `I10-gates.txt`, `I10-warnings.txt`, EV-T, EV-B |

**Group review (VMP 4).** Origins read from the POMs Gradle resolved.

| Group | Added | Belongs to |
|-------|-------|-----------|
| `com.icegreen` (3) | `greenmail-junit4`, `greenmail` 2.1.15; `greenmail-parent` 2.1.15 (`.pom` only) | the raised component |
| `org.eclipse.angus` (4) | `jakarta.mail` 2.0.5 and its parent `all` 2.0.5 (`.pom` only); `angus-activation` 2.0.3 and its parent `angus-activation-project` 2.0.3 (`.pom` only) | expected; dependencies of `greenmail` with the versions of `greenmail-parent` |
| `jakarta.mail` (1), `jakarta.activation` (1) | `jakarta.mail-api` 2.1.5; `jakarta.activation-api` 2.1.4 | expected; the same |
| `com.fasterxml.jackson` (2), `com.fasterxml` (1) | `jackson-bom` 2.22.4, `jackson-parent` 2.22, `oss-parent` 79 (each `.pom` only) | **flagged, row D30**, recorded and flagged as metadata-only additions outside the increment: `greenmail-parent` 2.1.15 imports the BOM, the other two are its parents. No Jackson code artifact is added |
| `org.bouncycastle` (1) | the `.pom` of `bc-jdk18on-bom` 1.86.2, added to a component already on file | **flagged, row D30**, the same kind: `greenmail-parent` 2.1.15 imports this BOM too |

`slf4j-api` stays at 1.7.36, which was on file.

**For the final pass (row D112).** I7's gap `bc-jdk18on-bom-1.86.2.pom` is closed: Gradle's own writer added the file here. Two gaps are left: `guava-parent-33.6.0-jre.pom` (I4) and `guava-parent-33.7.2-jre.pom` (I7). I10 adds none.

**Integration test (AC-13, row D77 not used).** All 9 cases of `BackupImapStoreDelegateIntegrationTest`, the only class that uses GreenMail, `PASS`; the file is unmodified. All 82 cases of the TLS classes (`DefaultTrustedSocketFactory*` 58, `PinnedCertificateSocketFactory*` 24) `PASS`: row D72 not used.

**Comparison with I9 (decides).**
- Equal: kept names (both lists), `seeds-core` (`changed=0`), `usage-core`, R8 sections (`ALL EQUAL`), merged manifests (bytes too) and packaged ones, both APK entry lists and the `ENTRY` names, KSP list, cases, totals, javap 61, 61, 52, `services-pairs`; 27 manifest classes, `not-identity=0`, `rules-exit=0`,
  `min_api: 24`; invariants, `so=0`, nine self-mapped classes, backup descriptor `4 4 2 2`. Against I0 only the differences accepted at I3 to I6.
- **Coverage (D39, ruling 131):** `cov-diff-exit=0`, every total equal. `NOISE activity/MainViewModel` 52 to 51 of 110; `LINE-NOISE` `MainViewModel.kt:266`, one of the ten lines of the known alternation (2.6). `activity` 197 of 1,008 (I0 198, lowest allowed 188; `bound-exit=0`). `worker` 10/10.
- **Class inventory:** 437 classes, 125 compiled Kotlin classes, `new 0, gone 0`, `inventory-exit=0`.
- **Compiler warnings (ruling 141):** 31 in WP(10), 31 in WP(9) (main debug 2, main release 2, unit tests 27); no `NEW-WARNING`, no `GONE-WARNING`; `kwarn-exit=0`. No line of `I10-kotlin-warnings.txt` names `coroutineContext` (searched separately, count 0).
- `I10-warnings.txt`: I9's lines apart from a temporary file's number. No error-class item.
- Record only: `I10-r8.txt` equals I9's line for line; APK sizes and mapping lines equal; only the release APK's hash differs. No DEP run is planned here (as at I8).

**Must hold (AC-13):** gates green: yes. One component changed: yes. All comparison cells equal but for the known noise: yes. No test file changed; count with `--untracked` 881. No fallback.

Commit: `U-071 S2-I10: GreenMail 2.1.15`, 37 files listed; its id is recorded in the next entry.

Next: I11 step 1

### S2-I11: auto-service 1.1.1 (AC-13) — STOPPED at VMP step 3 by row D29; no commit

I10 commit: `de7b261be916a1b1c38930335abffdcc1d458254` (37 files staged).

- Before the edit, 06:55Z: `base-ok I10`; the class list `I10-kclasses.txt` has 125 lines.

| Step | Started | Duration | Result | Evidence |
|------|---------|----------|--------|----------|
| E11 | | | `auto-service` 1.0 to 1.1.1; `app/build.gradle` `1 1` (blob `ee5b9f3d…`) | |
| VMP 1 | 06:55Z | | `rs-ok 1`, `vm-pristine-exit=0` | |
| VMP 2, WP(11) | 06:55:40Z | 263 s | `exit=1`, `net=ok`, only `:app:lintDebug` failed (33 errors, 18 filtered, as before); 881 tests, 0 failures, 0 errors, 2 skipped; backgrounded (row D53), notice awaited | `I11-writer.txt` |
| VMP 3, proof | | | configuration block unchanged; 0 removed or altered; **`added entries: 0`, `proof-exit=1`: row D29, stop**; `trust=3 also-trust=0`; the verification file equals HEAD (987 components, 1,804 artifacts) | `I11-vm-proof.txt`, `I11-vm-added.txt` (empty) |
| VMP 4a (read for the report) | | | `cold-meta-exit=0`; `missing=2`, `unread-new=0`: the two known gaps of I4 and I7 | `I11-cold-meta.txt` |

Not run: ENF(11), G(11), EV-T, EV-B, CMP, CMX, CK, CM(11).

**What row D29 asks: did the edit take effect? Yes.** Read without another Gradle run:
- AGP's own list of the unit tests' annotation processors in WP(11)'s output (`annotationProcessors.json` of `javaPreCompileDebugUnitTest`) names `com.google.auto.service:auto-service:1.1.1`, and no 1.0. `:app:compileDebugUnitTestJavaWithJavac` ran in that pass and did not fail (row D78 not met there).
- `app/build.gradle` differs from HEAD in this one line only.

**Why nothing was added: every entry was already on file.** *Established:*
- The verification file at HEAD holds `auto-service`, `auto-service-annotations` and `auto-service-aggregator` 1.1.1, and also what their POMs name: `auto-common` 1.2.1, `auto-parent` 7, `guava` 32.0.1-jre and its parent. The SHA-256 of all five cached 1.1.1 files is in it.
- The 1.1.1 entry of `auto-service` came with commit `8dc3e417` (U-060, 2026-11-12); it was there at `<start>` and at each commit of this story that changed the file.

*Not established:* which component of the build needed 1.1.1 at U-060.

**Why this is a decision and not the developer's.** Row D29 says "stop … report", and VMP step 3 passes only with `added entries:` above 0; neither has an exception for a version that is already on file. The row's question is answered, but an expected value is not adapted here (brief of this session, item 4).

### Hand-over state of session E (stopped)

- Commits: I8 `e4fe1917`, I9 `4d1fa222`, I10 `de7b261b`. I11 has none; index clean. Row D29 orders no restore, so I11 is left in the tree, uncommitted: `app/build.gradle` (blob `ee5b9f3d…`, E11 only), this log and four `I11-` evidence files. **The verification file equals HEAD.** To discard: `rs app/build.gradle`.
- No probe, no build in progress. At HEAD: Gradle 9.9.2, KSP 2.3.14, AGP 9.5.2, Hilt 2.60.1, Kotlin 2.4.21, androidx.hilt 1.4.0, Robolectric 4.18.1, Mockito 5.24.0, Truth 1.4.5, GreenMail 2.1.15, auto-service 1.0. In the tree: the same with auto-service 1.1.1.
- Rows fired: D53 (five times), D30 (I10), D39 (noise, I10), D112, D29 (stop). Fallbacks: none. The lock-file rule (ruling 118) was not needed. Gradle runs of session E: 11 (one VER; three each for I8, I9 and I10; one for I11).
- Substitutions: the plan's blocks run from scripts generated from the committed `plan.md` of `fb0ab950`.
- If the zero is accepted, WP(11) need not run again: ENF(11) and G(11) follow on this tree. In CM(11) the verification file is then a listed file equal to HEAD (row D99), so 36 of the 37 listed files are staged.
- `app/build` holds WP(11)'s outputs; the next gate starts with `clean`. The work folder holds I10's coverage report and class list and the writer logs of I10 and I11. `lastrun` names `I11-writer.log` (`net=ok exit=1`, as expected for a writer pass).
- For the final pass (row D112): `guava-parent-33.6.0-jre.pom` (I4) and `guava-parent-33.7.2-jre.pom` (I7).
- Two documents of other work were changed in the checkout by someone else during this session; they were not touched or staged.

Next: I11, VMP step 3, after the orchestrator's decision on row D29; then VMP step 5 (ENF(11)) and G(11)

## Session E, resumed (ruling 152; decision appendix, Record 48)

### Resume check (2026-12-23T07:02:41Z)

- HEAD `27ccb958`, one commit since I10 (`de7b261b`): two documents of the orchestrator, nothing before `foreign-on-paths-end`. The porcelain list shows only `app/build.gradle` (blob `ee5b9f3d…`, E11), as left; `vm-clean-exit=0`; index clean; no probe; no Gradle process.
- `net "$(lastrun)"` on `I11-writer.log`: `net=ok exit=1` (a writer pass, as expected); `again` on it: `again=yes`. `base I10`: `base-ok I10`. No VER run was made: the wrapper was shown at the start of the session and is unchanged.

### S2-I11, second part: auto-service 1.1.1 (AC-13)

**Ruling 152:** the zero of row D29 is accepted for I11 under three conditions; WP(11) is not repeated; a zero at any other increment remains a stop.

1. **The processor list names 1.1.1 and not 1.0.** The line in `annotationProcessors.json` of `javaPreCompileDebugUnitTest`: `"auto-service-1.1.1.jar (com.google.auto.service:auto-service:1.1.1)":"INCREMENTAL_AP"`; `auto-service:1.0` occurs 0 times. Read in the output of WP(11), and again, the same line, in that of G(11).
2. **Every cached file has its checksum on file.** Eleven files, each SHA-256 compared with the entry of the same name, eleven matches: `auto-service-1.1.1.jar`, `.pom`; `auto-service-annotations-1.1.1.jar`, `.pom`; `auto-service-aggregator-1.1.1.pom`; and what their POMs name: `auto-common-1.2.1.jar`, `.pom`;
   `auto-parent-7.pom`; `guava-32.0.1-jre.jar`, `.pom`; `guava-parent-32.0.1-jre.pom`. Libraries named further down (for example by `auto-common` and `guava`) were not listed one by one; the enforced runs cover them.
3. **ENF(11) passes:** `exit=0`, no verification message. **What it shows by itself is limited:** its command is `:app:assembleDebug`, which runs no unit-test task and so does not resolve this processor. The enforced run that does is G(11): `clean`, no writer mode, `javaPreCompileDebugUnitTest` and
   `compileDebugUnitTestJavaWithJavac` run with 1.1.1, `exit=0`. The two together show that the file as it stands covers the build on this cache. Nothing was added by hand.

| Step | Started | Duration | Result | Evidence |
|------|---------|----------|--------|----------|
| VMP 5, ENF(11) | 07:03:02Z | 26 s | `exit=0`, `net=ok` | `I11-enforced.txt` |
| G(11) | 07:03:41Z | 206 s | `exit=0`, `net=ok`; 881 tests, 0 failures, 0 errors, 2 skipped; 18 floors hold; backgrounded (row D53), notice awaited | `I11-gates.txt`, `I11-warnings.txt`, EV-T, EV-B |

**Group review (VMP 4):** nothing was added, so there is no group to review.

**The processor (row D78 not used).** The test sources compile. `@AutoService` occurs in no source of the app or of `k9mail-vendored`, and no `META-INF/services` file lies in the generated sources or the Java class folders, so the processor has nothing to generate here.

**Comparison with I10 (decides).**
- Equal: kept names (both lists), `seeds-core` (`changed=0`), `usage-core`, R8 sections (`ALL EQUAL`), merged manifests (bytes too) and packaged ones, both APK entry lists (with them the `META-INF/services` entries, 4 in the debug and 3 in the release APK) and the `ENTRY` names, KSP list, cases, totals, javap 61, 61, 52; 27 manifest
  classes, `not-identity=0`, `rules-exit=0`, `min_api: 24`; invariants, `so=0`, nine self-mapped classes, backup descriptor `4 4 2 2`. Against I0 only the differences accepted at I3 to I6.
- **Service pairs in original names:** `services-pairs` `exit=0` against I10 and I0; the three pairs are `CharsetProvider` (jutf7), `CoroutineExceptionHandler` and `MainDispatcherFactory` (coroutines for Android).
- **Coverage (D39, ruling 131):** `cov-diff-exit=0`, every total equal. `ROSE activity/MainViewModel` 51 to 52 of 110; `LINE-GAINED` `MainViewModel.kt:266`, the line I10 lost: the known alternation (2.6). `activity` 198 of 1,008 (I0 198, lowest allowed 188; `bound-exit=0`). `worker` 10/10.
- **Class inventory:** 437 classes, 125 compiled Kotlin classes, `new 0, gone 0`, `inventory-exit=0`.
- **Compiler warnings (ruling 141):** 31 in WP(11), 31 in WP(10) (main debug 2, main release 2, unit tests 27); no `NEW-WARNING`, no `GONE-WARNING`; `kwarn-exit=0`. No line of `I11-kotlin-warnings.txt` names `coroutineContext` (searched separately, count 0).
- `I11-warnings.txt`: I10's lines apart from a temporary file's number. No error-class item.
- Record only: `I11-r8.txt` equals I10's line for line; APK sizes and mapping lines equal; only the release APK's hash differs. No DEP run is planned here (as at I8).

**Observation for the planner, not a check (JEP 451, I8).** The names of the four XML files of G(8) were not recorded then, and later runs replaced the files. In G(11), again four files hold "Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK.":
`TEST-com.zegoggles.smssync.activity.MainViewModelTest.xml`, `…auth.TokenRefresherTest.xml`, `…calendar.CalendarAccessorPost40Test.xml`, `…contacts.ContactAccessorTest.xml`. The gate log holds it 0 times. A search should read all `TEST-*.xml` files and not these names: the names may depend on which class uses
Mockito first in each test JVM (inferred).

**Must hold (AC-13):** gates green: yes. One component changed: yes. All comparison cells equal but for the known alternation: yes. No test file changed; count with `--untracked` 881. No fallback.

**Listed, unchanged, not staged (row D99, ruling 152):** `gradle/verification-metadata.xml`.

Commit: `U-071 S2-I11: auto-service 1.1.1`, 37 files listed, 36 staged; its id is recorded in the next entry.

### Hand-over state of session E

- I8, I9, I10 and I11 are complete. In effect: Gradle 9.9.2, KSP 2.3.14, AGP 9.5.2, Hilt 2.60.1, Kotlin 2.4.21, androidx.hilt 1.4.0, Robolectric 4.18.1, Mockito 5.24.0, Truth 1.4.5, GreenMail 2.1.15, auto-service 1.1.1. The verification file has 987 components and 1,804 artifacts.
- Rows fired since the stop: D29 (accepted by ruling 152), D53 (once), D99. Fallbacks: none. The lock-file rule (ruling 118) was not needed. Gradle runs of session E: 13, as planned.
- No probe, no build in progress, verification file equal to HEAD. `app/build` holds G(11)'s outputs. The work folder holds I11's coverage report, class list and writer log. The newest raw log is `I11-gates.log` (`net=ok exit=0`).
- For the final pass (row D112): `guava-parent-33.6.0-jre.pom` (I4) and `guava-parent-33.7.2-jre.pom` (I7).

Next: I12 step 1 (a new session starts with 4.R; first `net "$(lastrun)"` and `base I11`)

## Session F: S2-I12 (stopped); S2-I13 not started (ruling 138: no run with `--refresh-dependencies`)

### Resume check (plan 4.R, 2026-12-23T07:11:32Z)

- `work-exit=0`; HEAD `9c5eb2db`, the newest story commit (I11) and equal to `LAST`; no commit since; nothing before `foreign-on-paths-end` or `porcelain-end`; `vm-clean-exit=0`; two `LOCAL ADDITION` lines; no probe; seven `APPLYING`
  headings and seven `restored` lines; no Gradle process at all; index clean. All twelve tool blobs equal plan 4.0's list.
- `net "$(lastrun)"` on `I11-gates.log`: `net=ok exit=0`, `last-run-net-exit=0`; `again` on it: `again=yes`. `base I11`: `base-ok I11`; `I11-kclasses.txt` has 125 lines.
- VER(`resume-version-f`) 07:12:03Z, 4 s, `exit=0`, `net=ok`: Gradle 9.9.2, the Daemon JVM line citing `gradle/gradle-daemon-jvm.properties`.

I11 commit: `9c5eb2db134c02042fef9ed13ebed662fe493397`.

### S2-I12: JaCoCo 0.8.16 (AC-14; D8) — STOPPED at step 2 by row D79 (with D39, D40); no commit

`net=ok` after every run. WP(12) fetched JaCoCo's files (cache dates 07:16Z).

| Step | Started | Duration | Result | Evidence |
|------|---------|----------|--------|----------|
| 1 E12 | | | `toolVersion` 0.8.14 to 0.8.16; `app/build.gradle` `1 1` | `I12-checks.txt` |
| VMP 1 | 07:12Z | | `rs-ok 1`, `vm-pristine-exit=0` | |
| VMP 2, WP(12) | 07:12:31Z | 249 s | `exit=1`, only `:app:lintDebug` failed (33 errors, 18 filtered, as before); 881 tests, 0 failures; backgrounded (row D53), notice awaited | `I12-writer.txt` |
| VMP 3, proof | | | configuration block unchanged; 0 removed or altered; 10 added in 6 components; `proof-exit=0`; `trust=3 also-trust=0`; numstat `42 0`; now 993 components, 1,814 artifacts | `I12-vm-proof.txt`, `I12-vm-added.txt` |
| VMP 4a | | | `cold-meta-exit=0`; `missing=2`, `unread-new=0`: the two known gaps of I4 and I7; I12 adds none (row D112) | `I12-cold-meta.txt` |
| VMP 5, ENF(12) | 07:17:04Z | 12 s | `exit=0` | `I12-enforced.txt` |
| G(12) | 07:17:22Z | 173 s | `exit=0`; 881 tests, 0 failures, 0 errors, 2 skipped; 18 floors hold; ended in the foreground | `I12-gates.txt`, `I12-warnings.txt`, EV-T, EV-B |
| CMP(12), CMX(12), CK(12) | 07:20Z | | **`cov-diff-exit=1`, `inventory-exit=1`** | `I12-compare.txt`, `I12-kotlin-warnings.txt`, `I12-checks.txt` |
| 2 checks | 07:21Z | | **`class-counts-equal False`, `class-names-equal-exit=1`: row D79, stop**; `unsupported-major=0` (row D81 not used) | `I12-checks.txt` |

Not run: L(12) (step 3), CM(12), and all of I13. `ci.yml` is untouched.

**Group review (VMP 4).** Both groups are expected ones (row D30 not used): `org.jacoco` (5), `org.jacoco.core`, `.agent`, `.ant`, `.report` 0.8.16 and their parent `.build` (`.pom` only), the raised component; `org.ow2.asm` (1), `asm-bom` 9.11.1 (`.pom` only), imported by `org.jacoco.build` 0.8.16. ASM 9.11.1
itself was on file since I7.

**What fired.** 437 classes in the report at I11, 452 at I12: 15 new, none gone. All are `NOCOUNTER`: in the XML each is an empty class element without any counter or method.

| Package | Classes, I11 to I12 | New classes |
|---------|---------------------|-------------|
| `activity` | +3 | `MainActivity$2`, `MainViewModel$WhenMappings`, `StatusPreference$1` |
| `mail` | +4 | `HeaderGenerator$1`, `MessageConverter$1`, `MessageGenerator$1`, `PersonRecord$1` |
| `preferences` | +1 | `AuthPreferences$1` |
| `scheduler` | +1 | `WorkManagerScheduler$WhenMappings` |
| `service` | +4 | `BackupQueryBuilder$1`, `RestoreWorker$WhenMappings`; in test fixtures `BinaryCellProvider$query$1$1$1`, `ProviderDouble$WhenMappings` |
| `service.state` | +2 | `RestoreState$1`, `State$1` |

**Why it stops.** AC-14 and step 2 ask for an inventory equal to I11's; D79 and D40 name an inventory change at I12 as a stop; ruling 140's exception covers I5 and I6 only. No row accepts it, so the decision is not the developer's.

**Diagnosis (read-only, from the two reports, the class files and the two JaCoCo jars; not a passed check).**
- *Established:* the classes are not new in the build. The compiled Kotlin class set is identical (125, `kclasses-equal-exit=0`) and no source changed. Under the build's class filter exactly these 15 classes carry the compiler's `ACC_SYNTHETIC` flag: all 15 are in the new report, none was in the old. Fourteen are switch
  tables for enums (`$SwitchMap…`, `$EnumSwitchMapping…`), one is a lambda class of a test fixture.
- *Established, the cause:* `Analyzer.analyzeClass` in `org.jacoco.core` 0.8.14 returns at once for a synthetic class (`getAccess() & 0x1000`). In 0.8.16 that test is gone, and a new filter, `SyntheticClassFilter`, ignores all instructions of such a class instead. The class is therefore visited and listed, with nothing to count.
- *Consequence:* the change can add only empty entries. The supplement's Q-11 does not mention it; it lists no filter change.
- 0.8.16 also adds `KotlinExposeBoxedFilter` and `KotlinJvmStaticFilter`. They show no effect here: no total of any counter kind changed in any class.

**Coverage against I11.** `I12-coverage.txt` equals `I11-coverage.txt` byte for byte, so before and after are the same in every row. No `TOTAL`, `FELL`, `ROSE`, `LINE-LOST` or `LINE-GONE` entry.

| Package | Covered/total, I11 = I12 | Ratio | Floor | Spare |
|---------|--------------------------|-------|-------|-------|
| root | 17/29 | 0.5862 | 0.50 | 2 |
| `activity` | 198/1008 | 0.1964 | 0.10 | 97 |
| `activity.auth` | 0/135 | 0 | 0.00 | 0 |
| `activity.events` | 0/8 | 0 | 0.00 | 0 |
| `activity.fragments` | 58/472 | 0.1229 | 0.10 | 10 |
| `auth` | 185/235 | 0.7872 | 0.70 | 20 |
| `calendar` | 37/50 | 0.7400 | 0.70 | 2 |
| **`compat`** | 19/71 | 0.2676 | 0.20 | 4 |
| `contacts` | 43/53 | 0.8113 | 0.70 | 5 |
| `di` | 3/29 | 0.1034 | 0.03 | 2 |
| `mail` | 600/746 | 0.8043 | 0.70 | 77 |
| `mail.transport` | 241/287 | 0.8397 | 0.70 | 40 |
| `preferences` | 448/547 | 0.8190 | 0.65 | 92 |
| `receiver` | 40/58 | 0.6897 | 0.50 | 11 |
| `scheduler` | 137/185 | 0.7405 | 0.60 | 26 |
| `service` | 1152/1316 | 0.8754 | 0.70 | 230 |
| `service.exception` | 15/19 | 0.7895 | 0.70 | 1 |
| `service.state` | 116/122 | 0.9508 | 0.70 | 30 |
| `tasks` | 0/20 | 0 | 0.00 | 0 |
| `utils` | 30/199 | 0.1508 | 0.10 | 10 |
| **`worker`** | 10/10 | 1.0000 | 0.90 | 1 |

`activity` 198 (I0 198, lowest allowed 188; `bound-exit=0`). `worker` still counts no generated class (N9 holds; row D60 not used).

**One class changed in counters the plan does not compare.** Read from the full XML, all counter kinds of all 437 common classes are equal but one: `service/WorkerLogsKt`, a helper of the unit tests (`app/src/test/…/service/WorkerLogs.kt:15`), instructions 33 to 31 of 35 and branches 7 to 5 of 8; its lines stay 3 of 3 and all its totals are
equal. It read 33 and 7 in every earlier report (I0 to I11). *Inferred, not shown:* a coincidence of timing and not JaCoCo. The two lost branches are the "true" side of the `startsWith` test, which runs only if the credential migration's background thread writes its warning inside a test's window; the
file's own comment says that this can happen at any moment. A further gate run would show whether it comes back. No row reads branches, and the floors count lines.

**Everything else in CMP(12) and CMX(12) holds against I11.**
- Equal: kept names (both lists), `seeds-core` (`changed=0`), `usage-core`, R8 sections (`ALL EQUAL`), merged manifests (bytes too) and packaged ones, both APK entry lists and the `ENTRY` names, KSP list, cases, totals, javap 61, 61, 52, `services-pairs`; 27 manifest classes, `not-identity=0`, `rules-exit=0`, `min_api: 24`; invariants,
  `so=0`, nine self-mapped classes, backup descriptor `4 4 2 2`. Against I0 only the differences accepted at I3 to I6. `I12-r8.txt` equals I11's; only the release APK's hash differs.
- **Compiler warnings (ruling 141):** 31 in WP(12), 31 in WP(11) (main debug 2, main release 2, unit tests 27); no `NEW-WARNING`, no `GONE-WARNING`; `kwarn-exit=0`. No line of `I12-kotlin-warnings.txt` names `coroutineContext` (searched separately, count 0).
- `I12-warnings.txt`: I11's lines apart from a temporary file's number and the order of two lint lines. No error-class item. CK as expected; count with `--untracked` 881.

### Hand-over state of session F (stopped)

- Commits: none; index clean. Row D79 orders no restore, so I12 is left in the tree, uncommitted: `app/build.gradle` (blob `91ab782a…`, E12 only), `gradle/verification-metadata.xml` (`db096eea…`; **not equal to HEAD**), this log and 34 `I12-` evidence files (all pass `scan.py`). To discard: `rs app/build.gradle gradle/verification-metadata.xml`.
- For a state check at the resumption: SHA-256 over the `sha256sum` list of the 34 `I12-` files (as in 4.R's `evidence` line) `f30c8f7c48dd7d1a…`; the release `mapping.txt` `3bc75e994b0e5a12…`; `app/build` holds G(12)'s outputs. The newest raw log is `I12-gates.log` (`net=ok exit=0`). `base I12`: `base-ok I12`.
- No probe, no build in progress. In the tree: Gradle 9.9.2, KSP 2.3.14, AGP 9.5.2, Hilt 2.60.1, Kotlin 2.4.21, androidx.hilt 1.4.0, Robolectric 4.18.1, Mockito 5.24.0, Truth 1.4.5, GreenMail 2.1.15, auto-service 1.1.1, JaCoCo 0.8.16. At HEAD: the same with JaCoCo 0.8.14.
- Rows fired: D53 (once), D112, D79 with D39 and D40 (stop). Fallbacks: none. The lock-file rule (ruling 118) was not needed. Gradle runs of session F: 4 (VER, WP, ENF, G).
- Substitutions: the plan's blocks run from scripts generated from the committed `plan.md` of `9c5eb2db`.
- Needed: a decision on the 15 classes, that is, how AC-14's "class inventory equals the I11 inventory for every package" is read. If they are accepted, WP(12), ENF(12) and G(12) need not run again: L(12), this log's entry and CM(12) are left. I14 compares with I12, so its inventory check is not affected.
- For the final pass (row D112): `guava-parent-33.6.0-jre.pom` (I4) and `guava-parent-33.7.2-jre.pom` (I7).

Next: I12 step 2, after the orchestrator's decision on the 15 new classes (row D79); then I12 step 3 (L(12))

## Session F, resumed (ruling 154)

### Resume check (2026-12-23T07:25:52Z)

- HEAD `9c5eb2db`, no commit since; the porcelain list shows only the two build files with the blobs named above, so `vm-clean-exit=1`, as left; index clean; no probe; no Gradle process. The 34 `I12-` files still hash to `f30c8f7c…`, the release `mapping.txt` is `3bc75e99…`, both APKs under `app/build` equal `I12-apk.txt`.
- `net "$(lastrun)"` on `I12-gates.log`: `net=ok exit=0`. `base I11`: `base-ok I11`; `base I12`: `base-ok I12`. No VER run was made: the wrapper was shown at the start of the session and is unchanged.

### S2-I12, second part: JaCoCo 0.8.16 (AC-14)

**Ruling 154:** the 15 classes of row D79 are accepted. AC-14's "class inventory equals the I11 inventory for every package" is read for this increment as: the classes that carry a counter are the same as at I11, and every class listed in addition meets five conditions. A class with a counter that appears, or a class that disappears, stays a
stop at every increment. **From I13 on the inventory to compare against is I12's (452 classes).**

`class-counts-equal False`, `class-names-equal-exit=1` and `inventory-exit=1` (with `cov-diff-exit=1`) stand in the evidence as printed: **accepted by ruling 154**. No tool, expected value or row was changed.

**Conditions 1 and 2, class by class** (output appended to `I12-checks.txt`). The flags are the access flags in the header of the class file itself, read from the class folder the report reads; `0x1000` is `ACC_SYNTHETIC`. The counters are all `counter` elements, of any kind, at or below the class's element in the XML report.

| Class (`com/zegoggles/smssync/…`) | Class folder | Access flags | Counters | Methods listed |
|-----------------------------------|--------------|--------------|----------|----------------|
| `activity/MainActivity$2` | javac | `0x1020`, synthetic | 0 | 0 |
| `activity/MainViewModel$WhenMappings` | Kotlin | `0x1031`, synthetic | 0 | 0 |
| `activity/StatusPreference$1` | javac | `0x1020`, synthetic | 0 | 0 |
| `mail/HeaderGenerator$1` | javac | `0x1020`, synthetic | 0 | 0 |
| `mail/MessageConverter$1` | javac | `0x1020`, synthetic | 0 | 0 |
| `mail/MessageGenerator$1` | javac | `0x1020`, synthetic | 0 | 0 |
| `mail/PersonRecord$1` | javac | `0x1020`, synthetic | 0 | 0 |
| `preferences/AuthPreferences$1` | javac | `0x1020`, synthetic | 0 | 0 |
| `scheduler/WorkManagerScheduler$WhenMappings` | Kotlin | `0x1031`, synthetic | 0 | 0 |
| `service/BackupQueryBuilder$1` | javac | `0x1020`, synthetic | 0 | 0 |
| `service/BinaryCellProvider$query$1$1$1` | unit tests (`asm`) | `0x1030`, synthetic | 0 | 0 |
| `service/ProviderDouble$WhenMappings` | unit tests (`asm`) | `0x1031`, synthetic | 0 | 0 |
| `service/RestoreWorker$WhenMappings` | Kotlin | `0x1031`, synthetic | 0 | 0 |
| `service/state/RestoreState$1` | javac | `0x1020`, synthetic | 0 | 0 |
| `service/state/State$1` | javac | `0x1020`, synthetic | 0 | 0 |

The classes that carry any counter: 331 at I11, 331 at I12, the same names.

**Condition 3, the compiled class set.** *Shown:* the 125 Kotlin main classes are the same (`kotlin-class-set-equal-exit=0`). No list of I11's Java class files was kept, so they are shown through the APKs: the debug APK, whose code is not shrunk, is byte-identical to I11's, and so is the release dex. The debug APK holds all 13 app classes of the
table, so they were there at I11. *Not shown directly:* the unit-test classes, which are in no APK. For the two fixture classes it follows only from the unchanged test sources and the unchanged compiler.

**Condition 4.** `git diff --stat HEAD -- app/src` and the porcelain list for `app/src` are empty; no class is gone (`gone=0`).

**Condition 5.** `coverage-file-equal-exit=0`: `I12-coverage.txt` is byte-identical to I11's; `below=0`, 18 floors hold.

**Observation, not a check (no row reads branches):** the test helper `WorkerLogsKt` reads 5 of 8 covered branches, where every report from I0 to I11 reads 7; its lines are unchanged. Cause inferred (test timing), not tested.

| Step | Started | Duration | Result | Evidence |
|------|---------|----------|--------|----------|
| 3 L(12) | 07:26:13Z | 64 s | `exit=1` (pre-existing), `net=ok`: 33 errors, 18 filtered, 8 baseline entries not found, as at I0; `lint-errors was=33 now=33 exit=1`, no `lint-new-id` line | `I12-lint.txt`, `I12-lint-ids.txt` |

**Lint rule ids (AC-18 (e), row D113: recorded, no stop).** Errors: `UnusedResources` 18, `LogTagMismatch` 4, `CheckResult` 2, `CustomX509TrustManager` 2, `TrustAllX509TrustManager` 2, `AndroidGradlePluginVersion` 1, `ObsoleteLintCustomCheck` 1, `StaticFieldLeak` 1, `UseKtx` 1, `UseRequiresApi` 1; hints: `LintBaseline` 1,
`LintBaselineFixed` 1. Equal to I3 in every line. Against I0 only the two differences accepted by ruling 134: `ObsoleteLintCustomCheck` 0 to 1 (new) and `UseKtx` 2 to 1. `app/lint.xml` and `app/lint-baseline.xml` are unchanged.

**Must hold (AC-14):** gates green: yes. Inventory equal to I11 as ruling 154 reads it: yes. Every package at or above its floor: yes. Class-root guard unchanged and passed: yes. No fallback, no forced change. The comment at `:212` is corrected in I14.

Commit: `U-071 S2-I12: JaCoCo 0.8.16`, 39 files listed; its id is recorded in the next entry.

Next: I13 step 1

### S2-I13: CI workflow (AC-15; IC-3)

I12 commit: `98ccb6cbb45ea4ece85d86969b5a0395be2e3c03` (39 files staged).

- Before the edit: `base-ok I12`; Q-10 is in the supplement (row D83 not used); `ci.yml` and the build files equal HEAD.

| Step | Started | Duration | Result | Evidence |
|------|---------|----------|--------|----------|
| 1 E13.1 to E13.5 | | | four `uses:` lines, two comments; `ci.yml` blob `0f4f011a…` to `c6798aea…` | |
| 2 CK(13) | | | `8 7`; the six hunks `-17 +17`, `-19,2 +19,3`, `-22 +23`, `-27 +28`, `-33 +34`, `-41 +42`; no other build or source file differs | `I13-checks.txt` |
| 3 CIP, step 1 | 07:28:33Z | 16 s | `exit=1`, `net=ok`; one failed task, `:app:lintDebug` (pre-existing) | `I13-ci-parity.txt`, `I13-warnings.txt`, `I13-lint-ids.txt` |
| 4 CIP, step 2 | 07:29:13Z | 12 s | `exit=0`, `net=ok` | `I13-ci-coverage.txt` |
| 5 YAML parse | | | the plan's values in every line (row D82 not used), below | `I13-yaml.txt` |

**Per step of the workflow's first command (AC-15 (g)).**

| Task | Result in the parity run |
|------|--------------------------|
| `test` | reached, green: `:app:testDebugUnitTest` `UP-TO-DATE` (its results: 881 tests, 0 failures, 0 errors, 2 skipped); `:k9mail-vendored` has no test source |
| `lint` | reached: `:app:lintDebug` `FAILED`, 33 errors, 18 filtered; `:k9mail-vendored:lint` and `:metadata:lint` ran without failure |
| `jacocoTestReport` | reached, `UP-TO-DATE`; its finalizer `jacocoTestCoverageVerification` too |
| `assembleRelease` | reached, green (`:app` and `:k9mail-vendored`) |

**How fresh this run is.** The plan's command has no `clean`, and `app/build` still held the outputs of G(12) and L(12): 159 of 173 tasks were up to date, and in step 2 all 56. So the two runs show that the commands and tasks exist, are reached and end as expected; they did not run the tests, the coverage check or R8 again. The last
run of the same tasks from a clean tree is WP(12), on the same app sources and build files: `clean`, then `test`, `lint`, `jacocoTestReport` and `assembleRelease` executed, 183 of 195 tasks, 881 tests, only `:app:lintDebug` failed.

**Lint (row D113: no stop).** `lint-errors was=33 now=33 exit=1`, no `lint-new-id` line; the ids and counts equal I12's and I3's (the table is in the I12 entry), so against I0 again `ObsoleteLintCustomCheck` 0 to 1 and `UseKtx` 2 to 1. The report file is the one L(12) wrote, because the report task was up to date. The failing `lint` step is not
removed from the workflow; the follow-up is S3, story U-072 (design D17). **It will fail in the hosted CI as well, and without `--continue` the first command stops there:** the steps after it in that command may then not run, and the workflow's next step, the coverage gate, is not reached.

**YAML:** `parser: PyYAML 6.0.2`; `top-level keys: ['True', 'jobs', 'name']` (`on:` read as the YAML 1.1 boolean); `runs-on: ubuntu-22.04`; `uses: ['actions/checkout@v7', 'actions/setup-java@v6', 'actions/cache@v6', 'actions/cache@v6']`; `run:` the `sdkmanager` line and the two `./gradlew` commands, unchanged; `steps: 7`.

**Values relied on.**
- **AC-15 (c), REQ-MODERNIZATION-015 AC-16:** the AGP 9.5 minimum for the SDK Build Tools is **36.0.0**. Q-4, table values of `https://developer.android.com/build/releases/agp-9-5-0-release-notes` (columns "Minimum version | Default version", fetched 2026-11-21): SDK Build Tools `36.0.0 | 36.0.0`; Gradle `9.6.0 | 9.6.0`; JDK `17 | 17`. The page has no
  entry for 9.5.2 (gap G5). The `sdkmanager` step stays at 36.0.0.
- **AC-15 (d), A18:** Q-10, stated fact of `https://github.com/actions/runner-images`, fetched 2026-11-21: `ubuntu-22.04` is listed without a deprecation note. Not read again here.
- **AC-15 (a):** Q-10: latest releases checkout v7.0.1, setup-java v6.3.0, cache v6.1.0; the pin style (major tag) is kept.
- **AC-15 (e), (h):** triggers, `runs-on`, the three commands, cache keys and paths are unchanged.

**What IC-3 proves and what it does not.** It proves that the workflow file parses, that every task it calls (`test`, `lint`, `jacocoTestReport`, `assembleRelease`, `:app:jacocoTestCoverageVerification`) exists on the new toolchain, and that the local parity run reaches each. It does **not** prove that the Linux runner builds the project
(`org.gradle.jvmargs` in `gradle.properties` carries a Windows-only flag), that the three actions run at their new major versions, or that the `sdkmanager` step works there; `sdkmanager` was not run here. That is IC-6: "not reached (not run: the product owner decided not to open a pull request yet)". The hosted CI has not run on this toolchain; nothing
was pushed and GitHub was not contacted.

`I13-warnings.txt` holds Gradle's `propName = value` deprecations only; it says nothing about compiler warnings (Amendment A7). No error-class item.

**Must hold (AC-15):** YAML parses: yes. The three commands and the triggers unchanged: yes. The parity run reaches every step: yes. Rows D82 to D85 not used.

**Contract adherence (I12, I13).** The story lists no `integration_contracts`; no contract is reached by these increments. The comparison with I11 shows the entries the contracts rely on unchanged (`I12-compare.txt`, `I12-r8.txt`). **Runtime claims:** none beyond the runs recorded above.

Commit: `U-071 S2-I13: CI workflow on checkout v7, setup-java v6, cache v6`, 8 files listed; its id is recorded in the next entry.

### Hand-over state of session F

- I12 (`98ccb6cb`) and I13 are complete. In effect: Gradle 9.9.2, KSP 2.3.14, AGP 9.5.2, Hilt 2.60.1, Kotlin 2.4.21, androidx.hilt 1.4.0, Robolectric 4.18.1, Mockito 5.24.0, Truth 1.4.5, GreenMail 2.1.15, auto-service 1.1.1, JaCoCo 0.8.16; in the workflow checkout v7, setup-java v6, cache v6. The verification file has 993 components and 1,814 artifacts.
- Rows fired: D53 (once), D112, D79 with D39 and D40 (accepted by ruling 154), D113 (recorded). Fallbacks: none. The lock-file rule (ruling 118) was not needed. Gradle runs of session F: 7, as planned (VER, WP, ENF, G, L, CIP twice).
- No probe, no build in progress, verification file equal to HEAD. `app/build` holds the outputs of G(12) and the parity runs. The work folder holds I12's coverage report, class list and writer log. The newest raw log is `I13-ci-coverage.log` (`net=ok exit=0`).
- **For I14:** `<p>` is I12, whose inventory has 452 classes (ruling 154). The complete pass of I14 step 0 needs the orchestrator's word in that session's brief (ruling 138). Known gaps for it (row D112): `guava-parent-33.6.0-jre.pom` (I4) and `guava-parent-33.7.2-jre.pom` (I7).

Next: I14 step 0 (a new session starts with 4.R; first `net "$(lastrun)"` and `base I12`)

## Session G: S2-I14 (Amendment A9; ruling 138: no run with `--refresh-dependencies`; the brief does not name the complete pass)

### Resume check (plan 4.R, 2026-12-23T07:53:39Z)

- `work-exit=0`; HEAD `0a37e877`; the newest story commit is `93413222` (I13), equal to `LAST`. The four commits since are documents only; nothing before `foreign-on-paths-end` or `porcelain-end`; `vm-clean-exit=0`; two `LOCAL ADDITION` lines; no probe;
  seven `APPLYING` headings and seven `restored` lines in the mutation log, six and six in the TLS injection log; no Gradle process at all; index clean. All twelve tool blobs equal plan 4.0's list.
- `lastrun` (corrected by A9) names `I13-ci-coverage.log`: `net=ok exit=0`, `last-run-net-exit=0`. `base I12`: `base-ok I12`; `I12-kclasses.txt` has 125 lines; the control folder `i7-wp-xml` holds its 94 reports.
- VER(`resume-version-g`) 07:53:54Z, 2 s, `exit=0`, `net=ok`: Gradle 9.9.2, the Daemon JVM line citing `gradle/gradle-daemon-jvm.properties`.
- The last line of session F names "I14 step 0"; Amendment A9 changed the order (steps 1 to 9 first, the complete pass last as I14b). That is not row D90.
- `final_check.py` written with the Write tool, blob `868d904b0339c7ba3ae607224ea9c283ff282386` as in plan 4.0.

### S2-I14: documents, final gates and checks (AC-16, AC-18 to AC-24, IC-1, IC-2)

I13 commit: `93413222`.

`net=ok` after every run; the gate log has no download line. No run wrote verification metadata.

| Step | Started | Duration | Result | Evidence |
|------|---------|----------|--------|----------|
| 1 E14.1 to E14.15, CK(14) | 07:54Z | | each old text found exactly once; `build.gradle` `9 9`, `app/build.gradle` `8 8`, `code-location.md` `3 3`; 34 changed build-file lines, none without a comment; both build files are equal to HEAD's once comments are removed | `I14-checks.txt` |
| 2 G(14) | 07:55:29Z | 186 s | `exit=0`; **881 tests, 0 failures, 0 errors, 2 skipped**; 18 floors hold; backgrounded (row D53), notice awaited | `I14-gates.txt`, `I14-warnings.txt`, EV-T, EV-B |
| 2 CMP(14), CMX(14) | 07:59Z | | every `vs I12` line `exit=0`; `cov-diff-exit=0`, `inventory-exit=0`, `bound-exit=0` | `I14-compare.txt` |
| 2 VER | 07:59:29Z | 2 s | `exit=0`: Gradle 9.9.2, the Daemon JVM line citing the criteria file, no loopback error | `I14-gradle-version.txt` |
| 3 DEP(14) release | 07:59:36Z | 16 s | `exit=0`; `TOTAL 84 MULTI 0` | `I14-deps-releaseRuntime.txt`, `…-tree.txt` |
| 3 DEP(14) test | 07:59:57Z | 14 s | `exit=0`; `TOTAL 135 MULTI 0` | `I14-deps-debugUnitTestRuntime.txt` |
| 4 end proof | 08:00Z | | configuration block unchanged; 0 removed or altered; 346 added in 185 components; `proof-exit=0`; `components=993 artifacts=1814 trust=3 also-trust=0`; at `<start>` also 3 and 0 | `I14-vm-proof.txt`, `I14-vm-added.txt` |
| 5 sweep and searches | 08:00Z | | seven hits, below; `snapshot-exit=1`; `java-home-set-exit=1`; AC-22 (a) `1`, `4`, `14`, `5`; `buildToolsVersion=0` | `I14-sweep.txt` |
| 6 counts | 08:00Z | | 881 with `--untracked`, on the working tree before this commit; 881 at `<start>` | `I14-junit-totals.txt`, `I14-cases.txt` |
| 7 final checks | 08:01Z | | as expected in every point, below | `I14-final-checks.txt` |
| 8 records, hygiene scan in batches | | | `compatibility-record.md` completed; `scan-exit=0`, `files=554 ok=554 other=0` (518 at I13 and 36 new ones); row D88 not used | `I14-scan.txt` |

**The edited files.** `build.gradle` blob `d8500964…` to `7070c6c2…`; `app/build.gradle` `91ab782a…` to `5ec57e15…`; `code-location.md` `b59910c7…` to `5e57acec…`. Each was read once from top to bottom after the edits. No changed passage is untrue of the tree. The new statements were
checked against the build files, `I7-deps-debugUnitTestRuntime.txt` (ASM 9.11.1), the resolved Byte Buddy 1.17.7 and the research (C3, C6, C9 to C12, C15 to C17).

**Comparison with I12 (decides).** All 19 `vs I12` comparisons read `exit=0`, the raw coverage files included: kept names (both lists), `seeds-core` (`changed=0`), `usage-core`, R8 sections (`ALL EQUAL`), merged and packaged manifests, both APK entry lists,
KSP list, cases, totals, javap 61, 61, 52, `services-pairs`; 27 manifest classes, `not-identity=0`, all ten `rules` lines `OK`, `min_api: 24`; invariants, `so=0`, nine self-mapped classes, backup descriptor `4 4 2 2`. `cov-diff` prints no line. `I14-r8.txt` equals I12's line for line. The debug APK is byte-identical to I12's; of the
release APK only the hash differs, not the size or the entry list. `I14-warnings.txt`: I12's lines apart from a temporary file's number and the order of two lint lines; no error-class item.

**Comparison with I0 (recorded; `vs-I0-as-at-I12-exit=0`).** Eight `vs I0` lines are not equal, the same eight as at I12 (`I12-compare.txt`), each accepted when it arose:

| Line | What differs | Accepted at |
|------|--------------|-------------|
| `merged-debug.xml`, `merged-release.xml` | line endings only; `merged-*(text) vs I0 exit=0` | I3 (Amendment A5, D41) |
| `seeds-core.txt` | nine lines added, none removed | I3 (ruling 130) |
| `usage-core.txt` | 12 added, 72 removed: R8-synthetic classes (I3) and generated factories (I4) | I3, I4 (classified) |
| `apk-entries-debug.txt` | `META-INF/androidx/hilt/hilt-common/LICENSE.txt` added | I6 (D44) |
| `apk-entries-release.txt` | the same entry added; the two coroutines service entries have other short names, the pairs in original names are equal | I6; I3 and I4 (D101, D44) |
| `jacoco-inventory.json`, `jacoco-classes.txt` | 20 classes more; line counts of generated and receiver classes that rose | I3, I4 (ruling 131), I5 (ruling 140), I12 (ruling 154) |

**Class inventory against I0 (AC-20 (d); row D118 not used).** `final-inventory-exit=0`: 432 to 452 classes, with a line counter 331 to 331, none gone, every line total equal. The 20 classes, by name in `I14-checks.txt`: five by ruling 140 (the `…$$inlined$filterIsInstance$1$1` classes of `FlowCollectHelper`, `DialogsFlowHelper`,
`StatusPreferenceFlowHelper`, `OAuth2WebAuthFlowHelper`, `WorkManagerCancelCollector`) and 15 by ruling 154 (the table of the I12 entry).

**Coverage (AC-20).** `I14-coverage.txt` gives the same figures as I12's; the table with floors and spare lines is in the I12 entry. Against I0 every total is equal, and five packages cover one line more: `compat` 18 to 19 of 71 and `receiver` 39 to 40 of 58 (I3, two receiver constructors); `contacts` 42 to 43 of 53, `di` 2 to 3 of 29 and `service.state` 115 to 116 of 122 (I4, three generated classes). None covers less.
`activity` covers 198 of 1,008 (I0 198; lowest allowed 188 by ruling 142). `receiver` 0.6897, `scheduler` 0.7405, `worker` 10/10.

**Mockito's warning (JEP 451).** 94 reports read, 4 with the text, control 4: `final-mockito-exit=0`. The four are the classes named at I11. The debt remains (H-15).

**DEP(14) (AC-17 (e), IC-1).** Release: equal to I7's list and to I6's tree, so I8 to I12 changed nothing in the app. Against I0: `androidx.hilt:hilt-work`, `:hilt-common` 1.2.0 to 1.4.0; `com.google.dagger:dagger`, `:dagger-lint-aar`, `:hilt-android`, `:hilt-core` 2.59.2 to 2.60.1; `kotlin-stdlib`, `kotlin-stdlib-common` 2.3.21 to
2.4.21; and Gradle's quotes around `:k9mail-vendored`. Nothing else. The lines of the libraries S4 owns are equal to I0's on both classpaths (row D31 not used). Test classpath against I7: Mockito 5.24.0, Byte Buddy 1.17.7, Truth 1.4.5, GreenMail 2.1.15 with `jakarta.mail-api` 2.1.5, `jakarta.activation-api` 2.1.4, Angus Mail 2.0.5
and `angus-activation` 2.0.3; against I0 also the lines of the I4, I5, I6 and I7 entries.

**Sweep (AC-16 (c)), hit by hit.**

| Hit | Disposition |
|-----|-------------|
| `CHANGES:141`; `metadata/f-droid/com.zegoggles.smssync.txt:32`, `:33`, `:34` | the app's own release 1.4.4, unrelated |
| `gradle.properties:15` | history ("a Gradle 9.5.1 daemon"); the file is not edited (AC-23) |
| `DefaultTrustedSocketFactoryJdkProviderTest.java:60` | a test comment naming Robolectric 4.15.1; left (Scope Concern 4) |
| `OldVersionTestTlsProvider.java:34` | I7a's helper says until which Robolectric version the older provider was in use: history and true; its blob is fixed by AC-23's reading |

Pre-release search (AC-22 (b)): `app/build.gradle:136` (`core-role:1.0.0-beta01`, S4's) and the comments `:138`, `:140`, `:144` about `security-crypto`.

**Final checks (step 7; row D89 not used).** (ii) 14 subjects in the planned order, I7a before I7; (iii) no foreign commit on the code paths; (iv) only files of AC-23's list and I7a's six test files; (v) `b5bfe97d` (I7a) alone; (vi), (vii), (ix) empty; (viii) 35, 24, 35, 1602. Under `app/src/test` exactly I7a's six files differ from
`<start>`, each with the blob of A8.3; the files that must not change, `robolectric.properties` and `.claude/CLAUDE.md` included, are equal to `<start>`.

**Must hold (AC-16):** met for every comment the plan names, and no comment names a replaced version as current. **One point for the orchestrator:** see "Open for others", item 5.

### Contract Adherence

The story lists no `integration_contracts` (`[]`) and changes no app source. The contracts the plan reads (9.1) hold on the final gate:

| Contract | Shown by |
|----------|----------|
| CNTR-MODERNIZATION-001 (TLS socket factories) | production code untouched (`DefaultTrustedSocketFactory.java:157`, `:232`); its test classes pass; U-066's four exact-list cases `PASS` unedited (`I14-cases.txt`); T-1 to T-4 at I7 |
| CNTR-MODERNIZATION-002, -003 (pinned certificates, secret store) | backup exclusions (`app/src/main/res/xml/backup_descriptor.xml:4`, `:7`) in both APKs, `4 4 2 2` (`I14-compare.txt`); Tink's field rule `OK` (`I14-r8.txt`), its seeds equal |
| CNTR-MODERNIZATION-004 (scheduler) | the worker names and constructors kept, rules a to c `OK` (`I14-r8.txt`); `SystemForegroundService` (`AndroidManifest.xml:127`) with its type |
| CNTR-MODERNIZATION-005 (`BACKUP` broadcast) | receiver exported with its action (`AndroidManifest.xml:157`, `:161`): `bbr-exported=1 bbr-action=1` in both APKs |

### Capabilities Inventory (what the build had at `<start>` and must still have)

| Capability | State |
|------------|-------|
| The `gradlew` block for Windows | RETAINED, `gradlew:117-127`, byte for byte (SHA-256 `45364f3d…ea760`) |
| The daemon JVM criteria (JDK 25) | RETAINED, `gradle/gradle-daemon-jvm.properties` unchanged; cited by `I14-gradle-version.txt` |
| `-Werror -Xlint:unchecked` for the app's Java | RETAINED, `app/build.gradle:203` |
| R8 posture | RETAINED, `app/build.gradle:53-54`, `app/proguard-rules.pro:57` (`-dontoptimize`); the file unchanged |
| JaCoCo floors and class-root guard | RETAINED, 18 rules (`app/build.gradle:340-589`), guard `:223-229`, called at `:292`, `:338` |
| Verification configuration | RETAINED, `gradle/verification-metadata.xml:4-8`: metadata on, signatures off, the same two trust lines |

**Integration path.** No new class of the app; the raised versions are reached through `build.gradle:10-21`, `app/build.gradle:117-187`, `:212`, the wrapper properties and the workflow. The new test helper is used by I7a's tests only.

## Runtime Claims

None: the developer ran nothing on a device, and the log claims nothing that needs one. What the unit tests show was executed (gates, six mutations, six injections).

### Criteria and their evidence

| Criterion | State | Evidence |
|-----------|-------|----------|
| AC-14, AC-20 (b), (d) | met as the story's A9 notes read them | `I12-*`, `I14-compare.txt`, `I14-checks.txt` |
| AC-16 | met, with the point in "Open for others", item 5 | `I14-checks.txt`, `I14-sweep.txt`, `code-location.md:25`, `:26`, `:29` |
| **AC-17** | **open for I14b in (b)**, with the full gates on the final file; the rest met | `I<k>-vm-*`, `I14-vm-proof.txt`, `I14-deps-*` |
| AC-18 | met: gates at I0, at every increment and now; `--warning-mode all` in each; Daemon JVM line; lint recorded, new id named below | `I<k>-gates.txt`, `I14-gates.txt`, `I14-gradle-version.txt`, `I12-lint*` |
| AC-19 | met: 881 at `<start>` (`2893e6a0`) and 881 at the end; no test added, deleted or skipped; no foreign test | `I14-junit-totals.txt`, `I14-cases.txt` |
| AC-20 (a), (c) | met: no line of a floor changed; no floor breached | `I14-final-checks.txt` (vii), `I14-coverage.txt` |
| AC-21 | met; each accepted difference in the table above | `I14-compare.txt`, `I14-javap.txt`, `I14-ksp-files.txt` |
| AC-22 | met | `I14-sweep.txt`, `I14-final-checks.txt` (viii), (ix) |
| AC-23 | met as the A8 note reads it | `I14-final-checks.txt` |
| AC-24 | met up to I14; I14b is the last commit still to come | `I14-final-checks.txt` (ii) |
| IC-1, IC-2 | met | `I14-deps-*`, `I14-sweep.txt`, `I14-gradle-version.txt` |
| IC-3 | met at I13 with its limits | `I13-*` |
| IC-4 | open: the orchestrator's | |
| IC-5, IC-6 | IC-5 the orchestrator's (plan 10.2); IC-6 "not reached (not run: the product owner decided not to open a pull request yet)" | |

**What I14 leaves open for I14b:** AC-17 (b), the one complete writer pass, and with it the proof for a cold dependency cache. Two metadata files that a cold cache reads are not in the verification file: `guava-parent-33.6.0-jre.pom` (I4) and `guava-parent-33.7.2-jre.pom` (I7). On this machine's warm cache the build passes with
verification on; on a cold one it would stop at them (R25). The comparison of compiler warnings and the `coroutineContext` search on the final state belong to that pass too; the last ones are I12's (31 warnings, 0 lines). The sources and tool versions have not changed since.

### Final lists

**Debts.**
1. 31 compiler warnings in a full build (2 in the app's debug and 2 in its release build, both `startActivityForResult`; 27 in the unit tests).
2. Gradle's `propName = value` deprecations.
3. Mockito's self-attach warning, in four test reports, at least since Mockito 5.18.0, not visible in the gate log (H-15).
4. Lint.
5. Also in the gate log, not from this story's code: javac's and AGP's notice that source and target level 8 of `:k9mail-vendored` are obsolete; Conscrypt's restricted-method notice of the JDK in the unit tests; the line about processor options that no processor recognises; three manifest-merger notes.

**Lint (AC-18 (e), ruling 134, row D113).** 33 errors, 18 filtered by the baseline, as at the start. Against I0: `ObsoleteLintCustomCheck` 0 to 1 (new, accepted by ruling 134), `UseKtx` 2 to 1; every other rule id and count is equal. `app/lint.xml` and `app/lint-baseline.xml` are unchanged. Follow-up: U-072. The figures are those of
I12 and I13; I14b's pass gives the last ones.

**CI (IC-3, IC-6).** IC-6: "not reached (not run: the product owner decided not to open a pull request yet)". Stands instead: the YAML parses, and the local parity runs of I13 reached every step. They were mostly up to date (159 of 173 tasks, and all 56), so they show that the tasks exist and are reached; the tasks last ran from a
clean tree in WP(12), with `--continue`, which the workflow does not have. Not proven: that the Linux runner builds, that the new action majors run, that `sdkmanager` works there. REQ-MODERNIZATION-015 AC-18 is not met until it is run.

**TLS.** The provider table of the I7 entry is the final statement: protocols TLS 1.0 to 1.3 before, 1.2 and 1.3 after; 25 supported suites before, 24 after; the 18 enabled ones equal. Device check: H-14. CR-014's note is written at the close-out by the orchestrator's agent, with the text of the I7 entry above.

**Verification file.** 993 components and 1,814 artifacts after I14; 995 and 1,816 expected after I14b.

**Hand-overs (plan section 8).**
- **H-6, for U-072.** "Hosted CI has not run on the new toolchain. When it does, the workflow's first command, `./gradlew test lint jacocoTestReport assembleRelease`, is expected to fail at `lint` with the same 33 errors as here (18 more are filtered by the baseline), and, because it has no `--continue`, to stop before the rest of that
  command and before the coverage step. That red result is older than U-071. U-072 refreshes the lint baseline (its AC-6); until then a red CI run says nothing about the toolchain. After the refresh, both commands should be run once from a clean tree without `--continue`. The rule ids to start from: `I13-lint-ids.txt`; against the start of
  U-071 `ObsoleteLintCustomCheck` went from 0 to 1 and `UseKtx` from 2 to 1." **Until I14b is committed** (plan review, O-55): a hosted run on a cold cache would stop earlier than `lint`, at dependency verification, for the two missing `guava-parent` files. Also: the N-6 move did not happen (row D74 never fired); `ci.yml` lines from
  `:21` on moved by one.
- **H-14, for U-073 or the library swap.** On the API 24 virtual device, a handshake through the app's own socket factory against a local server limited to TLS 1.1 must be refused, for implicit TLS and for STARTTLS, with a control: a client with the platform's defaults completes TLS 1.1 against the same server. No unit test runs such a
  handshake since Robolectric 4.18.1. Details in the plan.
- **H-15, for U-073.** "The unit tests print 'Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK.' in four JUnit XML files of a full run, on Mockito 5.18.0 as on 5.24.0. Nothing fails on JDK 25. Before the build moves to a JDK that forbids it, the test JVM needs the
  Mockito agent at its start: a `-javaagent` argument for the unit-test task that points to the resolved `mockito-core` jar. This edits `app/build.gradle`, which this story's criteria do not allow. It is done when a search of all `TEST-*.xml` files finds the text no more, and the same search still finds it in a report that has it."
- H-3, H-7, H-8, H-12 and H-13 stand in the plan as written; `I14-deps-releaseRuntime.txt` is S4's baseline.

**Open for others.**
1. IC-4 has not run: it is the orchestrator's launch check after the last commit (I15). It records the start time as a figure, not as a criterion, because the generated component changed its form (R27).
2. IC-5: the orchestrator's. IC-6: not reached. Nothing here claims that the build was started on a device.
3. CR-014's note and the security review's applier check.
4. `DEVELOPMENT.md` and parts of `code-location.md` outside the plan's edits are out of date (plan review, O-57, O-58; H-8).
5. The coverage notes in `app/build.gradle` at `:470-471`, `:478`, `:523-527` and `:534` say, partly in the present tense, that AGP 9 gives Robolectric a unit-test manifest without the app's components, and `:534` says "zero headroom". Since I3 (AGP 9.5.2) that manifest holds the six receivers (`I3-unit-test-manifest.txt`), and
   `receiver` has 11 spare lines. The plan review read these notes as dated history and the plan has no edit for them, so they were left. AC-16 (b) also speaks of "a premise the upgrade has made false"; whether these notes fall under it is the orchestrator's to say.

**Not verified:** the build on a cold cache; the hosted CI; the app on any device, its start time included; the suite on another JDK vendor; a completed TLS 1.0 or 1.1 handshake; why Hilt's generated component changed its form.

Commit: `U-071 S2-I14: version comments and code-location for the new toolchain`, 43 files listed; its id is recorded in the next entry.

### Hand-over state of session G

- I14 is complete. In effect: Gradle 9.9.2, KSP 2.3.14, AGP 9.5.2, Hilt 2.60.1, Kotlin 2.4.21, androidx.hilt 1.4.0, Robolectric 4.18.1, Mockito 5.24.0, Truth 1.4.5, GreenMail 2.1.15, auto-service 1.1.1, JaCoCo 0.8.16; in the workflow checkout v7, setup-java v6, cache v6.
- Rows fired: D53 (once). No stop row. Fallbacks: none in the whole story (AC-5 "not triggered"). The lock-file rule (ruling 118) was not needed. Gradle runs of session G: 5, as planned (VER twice, G, DEP twice); 96 so far.
- Substitutions: the plan's blocks run from scripts generated from the committed `plan.md` of `0a37e877`; CMX without its `kwarn` line, as A9 orders.
- No probe, no mutation, no build in progress; verification file equal to HEAD. `app/build` holds G(14)'s outputs; the APKs' SHA-256 are in `I14-apk.txt`: debug `69c5d65fee73a6f88518e05fe0f6f399027ca00b2530928cdb84eaebf4682b1f`, release (unsigned) `2058ff1930dc5c78c2c92f128e62a3073e9fad3a0c4327daff94c588f7c0c3ea`.
- The newest raw log is `I14-deps-test.log` (`net=ok exit=0`). The work folder holds I14's coverage report and class list and I12's writer log, which I14b's step h needs.
- The complete pass was not started and no brief line for it was written. It is started only in a session whose brief names it (ruling 138), not before 2026-12-23T15:08:35Z.

Next: I14b step a, which waits for the orchestrator's brief that names the complete pass (a new session starts with 4.R; first `net "$(lastrun)"` and `base I14`)

## Session H: S2-I14 fix (Amendments A10 and A11 with correction 1; rulings 158, 160; the brief names the fix commit only, not the complete pass)

### Resume check (plan 4.R, 2026-12-23T09:03:17Z)

- `work-exit=0`; HEAD `888b7714`; the newest story commit is `d39a5592` (I14), equal to `LAST`. The two commits since are documents only; nothing before `foreign-on-paths-end` or `porcelain-end`; `vm-clean-exit=0`; two `LOCAL ADDITION` lines; no probe; seven and seven
  lines in the mutation log, six and six in the TLS injection log; no Gradle process; index clean. All thirteen tool blobs equal plan 4.0's list.
- `lastrun` names `I14-deps-test.log`: `net=ok exit=0`, `last-run-net-exit=0`; `base-ok I14`. The seven files of A11.1 have the blobs "before". `app/build` still held I14's two APKs with the hashes of `I14-apk.txt`; both were copied into the story's work folder before the gate.
- VER(`resume-version-h`) 09:03:35Z, 2 s, `exit=0`, `net=ok`: Gradle 9.9.2, the Daemon JVM line citing `gradle/gradle-daemon-jvm.properties`.
- The last line of session G names I14b; Amendments A10 and A11 put the fix commit before it. That is not row D90.

### S2-I14 fix: comments that this story had made untrue (AC-16 (b), AC-20 (a), AC-23, AC-24)

I14 commit: `d39a5592`.

**What and why.** Comments only; no character of code, no floor, no `TODO` changed.
- **`app/build.gradle`, four coverage notes (ruling 158; E14.16 to E14.19):** the notes on `compat` and `receiver` said that Robolectric's unit-test manifest holds none of the app's components. That was so at U-060; since AGP 9.5.2 (I3) it holds the six receivers. U-060's measurements stay as history, today's figures are added.
  That the manifest is the reason why two class-declaration lines run again is inferred, and the note says so.
- **Six test files, eleven comments (ruling 160; C1 to C11):** what Amendment A8 (I7a), the new TLS provider (Conscrypt 2.8.0) or the new Android plugin had made untrue: which JVM-wide state two classes touch (C1, C3), handshakes that "complete" against a server that never completes one (C2, C4), the provider's old protocol versions (C5), an
  assertion that looks redundant and is not (C6), outcomes and wrapping of the test server (C7 to C10), the contents of the unit-test manifest (C11).

**How.** The four edits with the Edit tool, each old text found exactly once; the test comments with A11.1's patch, cut out of the committed `plan.md` by its line numbers instead of being typed again (`git apply --check` and `git apply`, exit 0). `comments_only.py` written with the Write tool, blob `d51a18058b06439f531703b6a71fd1697d8d3008` as in A11.2.

| File | Blob before | Blob after | Numstat |
|------|-------------|------------|---------|
| `app/build.gradle` | `5ec57e15…` | `38384de434ed5958e4ac6425f44134cd1106d205` | `12 9` |
| `EnrollmentDialogThemeTest.java` | `72551514…` | `e95edf88fd25cc83740dc62d6e0f64addc8eb835` | `1 2` |
| `PinnedCertificateSocketFactoryCreateSocketTest.java` | `2b205a89…` | `1cea4c571799005776f0ae7241d9f93bbdb7c052` | `8 2` |
| `DefaultTrustedSocketFactoryHandshakeTest.java` | `a2f2662c…` | `74e25993a3d644613b034654da4f9494ab5575ca` | `7 4` |
| `DefaultTrustedSocketFactoryJdkProviderTest.java` | `f1208086…` | `5b578be2cdfb4bb585650f6f5cfb0cfc3b29e54a` | `5 3` |
| `LoopbackTlsTestServer.java` | `f1b24b0d…` | `5e42cb96d6ab36d8db499068287fd907263869c3` | `7 4` |
| `OldVersionTestTlsProvider.java` | `76a23e45…` | `9622e2373e08714c0b72732a92a3eff6bef89b88` | `3 1` |

**Proof that only comments change** (`I14-fix-checks.txt`, made before the gate): seven `OK` lines with 330, 115, 308, 335, 520, 211 and 215 code lines on both sides, `comments-only-exit=0`; no Java Unicode escape in the diff or in the files (`in-diff=0 in-files=0`; the same search finds a planted one; O-62). `app/src/main`, `k9mail-vendored`, `build.gradle`,
`gradle` and `.github` are equal to HEAD. The two changed `minimum` lines hold 0.20 and 0.50 on both sides, and `cov_floors.py` with the new build file on I14's report gives `I14-coverage.txt` again (18 rules).

**The gate** (one run, from `clean`; `net=ok`, no download line; no run wrote verification metadata):

| Step | Started | Duration | Result | Evidence |
|------|---------|----------|--------|----------|
| G(`I14-fix`) | 2026-12-23T09:04:19Z | 181 s | `exit=0`; **881 tests, 0 failures, 0 errors, 2 skipped**; backgrounded (row D53), notice awaited | `I14-fix-gates.txt`, `I14-fix-warnings.txt`, `I14-fix-junit-totals.txt` |
| Against I14 | | | case list, totals, class lines, packages and coverage equal (`exit=0` five times); `cov-diff-exit=0` with no class or line printed; `activity` 198 of 1,008, `bound-exit=0` | `I14-fix-checks.txt`, `I14-fix-cases.txt`, `I14-fix-jacoco-*`, `I14-fix-coverage.txt` |
| Floors | | | every package at or above its floor; `compat` 19/71, `receiver` 40/58, as the new notes say | `I14-fix-coverage.txt` |
| Classes against I12 | | | 452 to 452, `new 0, gone 0`, `inventory-exit=0` | `I14-fix-checks.txt` |
| Debug APK | | | SHA-256 `69c5d65fee73a6f88518e05fe0f6f399027ca00b2530928cdb84eaebf4682b1f`: **byte-identical to I14's** | `I14-fix-checks.txt` |
| Release APK (unsigned) | | | SHA-256 `176abf4dce665d92a82cc04ef63ae698596e7e9f3400c5d7ad453757fbd39658`; I14's was `2058ff19…`. Size (1,970,264) and entry list equal. Another hash was expected; the cause is not proven | `I14-fix-checks.txt` |

`I14-fix-warnings.txt` has I14's lines apart from a temporary file's number and the order of two lint lines; no error-class item. The inventory and release-APK lines at the end of `I14-fix-checks.txt` are an addition to A11.3's block, asked for by the session's brief. The commit stands on this gate alone; it does not depend on I14b.

**The extracts** (`I14-fix-extracts.txt`, 81 lines; nothing was built for them, and every source A11.3 names was there): `SwitchingProvider` 18 times at I3 and 0 at I4, debug and release alike; `-Adagger.fastInit=enabled` only in the option list of Hilt's plugin 2.59.2; the test for synthetic classes (`sipush 4096`) only in JaCoCo 0.8.14's `Analyzer`, `SyntheticClassFilter` only in 0.8.16.

> **Corrections to earlier entries, after the reviews (Amendment A11).** (2026-12-23)
> 1. *H-6 and "a cold hosted runner" (I14 entry).* The two `guava-parent` files are not the only reason. The verification file holds `aapt2` 9.5.2 for Windows only, and the runner is Linux, so the first hosted run stops at dependency verification also after I14b. H-6 of the plan has the corrected text.
> 2. *H-14 (I14 entry).* As worded it cannot show the app's TLS floor: a TLS 1.1 server is refused with the floor removed too, because the allowed cipher list has no suite for TLS 1.1. H-14 of the plan has the corrected check: read the enabled protocols on Android 11.
> 3. *Hilt's `fastInit` form (I4 entry, "why the form still changed is not established").* Likely cause, named by the code review and not confirmed by a build: Hilt's plugin 2.59.2 writes `-Adagger.fastInit=enabled` into `hiltJavaCompile<Variant>` itself; 2.60.1 does not, and only copies the option when the task is configured, which `tasks.withType(JavaCompile) { … }` in `app/build.gradle` causes before the option is added. `I14-fix-extracts.txt` shows the first half. H-17.
> 4. *Two diagnoses without evidence (I4 and I12 entries):* `I14-fix-extracts.txt`.

**Hand-overs as corrected (2026-12-23; the full texts are in plan section 8, and they replace the I14 entry's where they differ).**
- **H-6:** the first hosted CI run is expected to stop twice, one after the other: at dependency verification, for want of the Linux `aapt2` 9.5.2 entry (I14b runs on Windows and cannot add it), and, once that is solved, at `lint` with the 33 known errors. The entry is added by the owner's rule (compared with the published checksum, additions only, in a commit of its own), not
  by switching verification off, trusting the group or regenerating the file in CI. Proposed owner: the item that opens the first pull request.
- **H-14:** on an Android 11 (API 30) virtual device, sockets of both factories, for implicit TLS and STARTTLS, list exactly TLS 1.2 and 1.3 as enabled; control on the same device in the same run: a socket of the platform's default factory lists TLS 1.0 and 1.1 as well. A refused handshake alone does not show the floor.
- **R27, H-12:** the lost `fastInit` form: likely cause named by the code review, not confirmed by a build.
- **H-16, additions:** `systems.md:53` names the JitPack k-9 library, but the code is vendored; in `app/build.gradle` the comments at HEAD's lines `:73-75`, `:298-299`, `:321-323` and `:494` were untrue before this story (from `:470` on the lines moved with this commit); ten places in `app/src` name "Robolectric 4.12"; `EventModuleSingleInstanceTest.kt:111` says "kapt". None is edited here.
- **H-17:** the `fastInit` form, a bug with its own story; likely fix `.configureEach` in `app/build.gradle:190`. Do not try `-Pdagger.hilt.fastInit=enabled`: 2.60.1 counts only `true` as on.
- **H-18:** eight assignments of the form `name value` in the three build files stop working in Gradle 10.
- **H-19:** `auto-service` is a test annotation processor that no source file uses; proposed for U-073.
- **H-20:** repeat one failure injection each for trust, host name, pin and expiry on Conscrypt 2.8.0; U-073, or the library swap if it comes first.
- **H-21:** the comparison of every added checksum with the published value (A11.7): the orchestrator's, after I14b and before the story closes.

**How far "nothing else is untrue" goes (A11.9).** The planner searched the comments of 254 files (every file under `app/src/test`, every Java and Kotlin file under `app/src/main`) with seven patterns and read every hit; no other comment **that these patterns find** was judged untrue because of this story. The patterns do not find every kind: C1, C3 and
C6 to C8 came from reading the seven TLS files, and the other files were not read that way. Not searched: `k9mail-vendored/`, resources and XML under `app/src/main`, text inside code strings. This session did not repeat the search. A11.9 also says that a changed behaviour described without a version number would not be found. The plan review closed that for
the four such comments it found (`plan-review.md`, A11 correction 1, check 2, and O-67), by testing them against the cached libraries: GreenMail 2.1.15 still rejects the app's `UID SEARCH … HEADER` query; Robolectric 4.18.1 still has no AndroidKeyStore; the Mockito class named in a comment is unchanged in 5.24.0; the looper annotation is still deprecated.

**Contract adherence, integration path, runtime claims.** No contract is touched: production code and code lines of the tests are equal to HEAD. No new code of the app; `comments_only.py` is an evidence tool. Runtime claims: none.

**Not verified:** what I14's list names, except that the cause of Hilt's changed form now has a likely explanation; why the release APK's hash differs.

Commit: `U-071 S2-I14 fix: coverage notes and test comments state what is true on the new toolchain`, 19 files listed; its id is recorded in the next entry. Hygiene scan of the 19 files: `scan-exit=0`, 19 `OK`.

### Hand-over state of session H

- The fix commit is complete; I14b remains. Rows fired: D53 (once). No stop row. The lock-file rule (ruling 118) was not needed. Gradle runs of session H: 2 (VER, G); 98 so far.
- No probe, no mutation, no build in progress; verification file equal to HEAD: 993 components, 1,814 artifacts. `app/build` holds this gate's outputs.
- The newest raw log is `I14-fix-gates.log` (`net=ok exit=0`). For I14b step i the plan's expectations are those of A11.4: 16 subjects, eight test files, two commit ids under the forbidden paths, four floor lines.
- No run used `--refresh-dependencies`. The complete pass was not started and no brief line for it was written: it needs a brief that names it (ruling 138), and not before 2026-12-23T15:08:35Z.
- During the session the story file of U-072 changed in the checkout (not by this session); it is not staged here.

Next: I14b step a, which waits for the orchestrator's brief that names the complete pass (a new session starts with 4.R; first `net "$(lastrun)"` and `base I14`)

## Session I: S2-I14b (Amendments A9, A10, A11; rulings 136, 138, 156, 164; the brief names the complete pass)

### Resume check (plan 4.R, 2026-12-23T15:12:41Z)

- `work-exit=0`; HEAD `cfcf9877`; the newest story commit is `1093dc21` (I14 fix), equal to `LAST`. The five commits since are documents only; nothing before `foreign-on-paths-end` or `porcelain-end`; `vm-clean-exit=0`; two `LOCAL ADDITION` lines; no probe; seven and seven lines in the
  mutation log, six and six in the TLS injection log; no Gradle process; index clean. All fourteen tool blobs equal the plan's.
- `lastrun` names `I14-fix-gates.log`: `net=ok exit=0`, `last-run-net-exit=0`; `base-ok I14`, `base-ok I12`; I12's writer log is in the work folder. No file of I14b and no `wpf-` line existed before this session.
- `app/build` held a debug APK with I14's SHA-256 and a release APK with a hash that is not the one of the fix commit's gate, so a build ran after that gate outside this story's sessions (its raw log is not in the work folder). It changes nothing here: the pass and the gate both start with `clean`.
- VER(`resume-version-i`) 15:12:55Z, 2 s, `exit=0`, `net=ok`: Gradle 9.9.2, the Daemon JVM line citing `gradle/gradle-daemon-jvm.properties`.

### S2-I14b: the complete dependency verification pass (AC-17 (b), (f), (h))

I14 fix commit: `1093dc21`.

The orchestrator's brief for this session, quoted (step a), and the lines the pass writes itself:

- wpf-brief 2026-12-23 "The orchestrator orders the one complete dependency verification pass of story U-071 (I14b step c, the Gradle run WPF with `--refresh-dependencies`) to be run in this session, once, on 2026-12-23 after 15:08:35Z."

- wpf-started 2026-12-23T15:13:38Z

- wpf-ended 2026-12-23T15:16:51Z exit=1 net=ok

The guard, before the start (15:13:28Z) and again in the command itself: `quiet-ok hours=12`, `wpf=yes`; the last contact it read was the refusal of I4 (03:08:35Z). `vm-pristine-exit=0`. The pass ran once. Only it carried `--refresh-dependencies`.

| Step | Started | Duration | Result | Evidence |
|------|---------|----------|--------|----------|
| b state before | 15:13:28Z | | the two known `MISSING` lines, `components=993`, `missing=2`, `new-components=185 unread-new=0` | `I14-cold-meta.txt` (`before`) |
| c WPF | 15:13:38Z to 15:16:51Z | 193 s | `exit=1`, `net=ok`; the only failed task is `:app:lintDebug` (pre-existing); 881 tests, 0 failures, 0 errors, 2 skipped; backgrounded (row D53), notice awaited | `I14-final-writer.txt` |
| d proof | | | configuration block unchanged; 0 removed or altered; **2 added**, `proof-exit=0`; `10 0`; `components=995 artifacts=1816 trust=3 also-trust=0`; two `KNOWN-GAP` lines, no `ATTRIBUTE` line, `final-added-exit=0` | `I14-final-vm-proof.txt`, `I14-final-vm-added.txt` |
| f state after | | | `missing=0`, `components=995`, `new-components=187 unread-new=0` (row D112) | `I14-cold-meta.txt` (`after`) |
| g ENF(14) | 15:17:26Z | 12 s | `exit=0`, `net=ok` | `I14-final-enforced.txt` |
| g G(14b) | 15:17:45Z | 130 s | `exit=0`, `net=ok`; **881 tests, 0 failures, 0 errors, 2 skipped**; every package at or above its floor (18 rules) | `I14b-gates.txt`, `I14b-warnings.txt`, `I14b-junit-totals.txt`, `I14b-coverage.txt` |
| h compiler warnings | | | against I12's writer log: 31 and 31 (2 debug, 2 release, 27 unit tests), no `NEW-WARNING`, no `GONE-WARNING`, `errors=0`, `kwarn-exit=0`; `coroutineContext` 0 | `I14-kotlin-warnings.txt` |
| i end proof against `<start>` | | | configuration block unchanged; 0 removed or altered; 348 added in 187 components; `proof-exit=0`; trust 3 and also-trust 0 on both sides | `I14b-vm-proof.txt`, `I14b-vm-added.txt` |
| i final checks | | | as expected in every point, below | `I14b-final-checks.txt` |
| i hygiene scan, in batches | | | `scan-exit=0`, `files=583 ok=583 other=0` | `I14b-scan.txt` |

**The added entries (step e): found by the final pass.** Two, both metadata, both expected (D119 not used):

| Added entry | Asked for by (cached POM, its `<parent>` block, line 6 on) | Increment that brought the component |
|-------------|-------------------------------------------------------------|--------------------------------------|
| `com.google.guava:guava-parent:33.6.0-jre`, `guava-parent-33.6.0-jre.pom` | `guava-33.6.0-jre.pom`: `<groupId>com.google.guava</groupId> <artifactId>guava-parent</artifactId> <version>33.6.0-jre</version>` | I4 (`I4-vm-added.txt` lists `com.google.guava:guava:33.6.0-jre`) |
| `com.google.guava:guava-parent:33.7.2-jre`, `guava-parent-33.7.2-jre.pom` | `guava-33.7.2-jre.pom`: `<groupId>com.google.guava</groupId> <artifactId>guava-parent</artifactId> <version>33.7.2-jre</version>` | I7 (`I7-vm-added.txt` lists `com.google.guava:guava:33.7.2-jre`) |

The SHA-256 values are the writer's own and equal those of the two files in the local cache; the comparison with the published values is H-21. No `.jar`, `.aar`, `.klib` or `.exe` entry, no changed checksum, no lost entry.

**Lint (row D113: no stop).** `lint-errors was=33 now=33 exit=1`, no `lint-new-id` line; the ids and counts of the pass's report equal I12's in every line. These are the last figures of the story: 33 errors, 18 filtered by the baseline; against I0 `ObsoleteLintCustomCheck` 0 to 1 and `UseKtx` 2 to 1.

**The gate against I14** (`I14b-checks.txt`). Case list, totals, class lines, packages and coverage are equal (`exit=0` five times). `cov-diff` printed only `coverage-not-accepted=0`, `cov-diff-exit=0`: no class and no line. `activity` 198 of 1,008 (`bound-exit=0`), `preferences` 448 of 547; so neither the noise of
rulings 131 and 142 nor the exception of ruling 164 was used. Class inventory 452 to 452, `new 0, gone 0`, `inventory-exit=0`; against I0 `final-inventory-exit=0` (row D118 not used). `I14b-warnings.txt` has I14's lines apart from a temporary file's number; no error-class item.

**APKs.** Debug: SHA-256 `69c5d65fee73a6f88518e05fe0f6f399027ca00b2530928cdb84eaebf4682b1f`, **byte-identical to I14's** and the fix commit's. Release (unsigned): `53e748fb504fb11b0d9942f75a33cd6e48c4f2e48a965fe4628b9e80a3bdf023`, another hash, as at every build (A11.4; cause not proven). The build was made before this commit, on the same tree apart from documents and evidence.

**Final checks (step 7 again; row D89 not used).** (ii) 16 subjects in the planned order, before this commit; (iii) no foreign commit on the code paths; (iv) only files of AC-23's list and eight test files, with the blobs of A11.4; (v) `1093dc21` (I14 fix) and `b5bfe97d` (I7a), nothing else; (vi) and (ix) empty; (vii) the four `minimum` lines of A10.4,
`2 minimum = 0.20` and `2 minimum = 0.50`; (viii) 35, 24, 35, 1602. The files that must not change are equal to `<start>`.

**AC-17:** (b), (f) and (h) are met: the complete pass ran once to its expected end, the full gates ran on its result, and additions only are proven against HEAD and against `<start>`. The sentence of the I14 entry "What I14 leaves open for I14b" is settled by this entry.

**Contract adherence, integration path, runtime claims.** The commit changes no code: the verification file, this log and evidence only. Production and test sources and the build files equal HEAD. Runtime claims: none.

**Not verified:** a build on an empty dependency cache was not made. `cold_meta.py` finds no gap of the known kind any more, but it cannot read 282 POMs that are not in the local cache, and the pass resolved this Windows machine's artifacts only: the hosted Linux runner still lacks its `aapt2` entry (H-6, as corrected). The added checksums
have not been compared with the published ones (H-21). The rest of I14's list stands: hosted CI, any device, the start time.

Commit: `U-071 S2-I14b: complete dependency verification pass`, 21 files listed; its id is in the hand-off message.

### Hand-over state of session I

- I14b is complete, the 17th commit of the story. Rows fired: D53 (once). No stop row. The lock-file rule (ruling 118) was not needed; ruling 164 was not used. Gradle runs of session I: 4 (VER, WPF, ENF, G); 102 in the whole story.
- No probe, no mutation, no build in progress. The verification file has 995 components and 1,816 artifacts. `app/build` holds G(14b)'s outputs; IC-4 can use the debug APK named above.
- The last contact with the repositories by a forced refresh ended at 2026-12-23T15:16:51Z, without a refusal.

The story's implementation is complete. The orchestrator's steps follow: the comparison of the added checksums with the published ones (H-21), the launch check (IC-4), the reviewers' delta checks, and the close.
