---
artifact_type: qa-results
story_id: "U-072"
verdict: "PASS"
agent: "QA Analyst"
timestamp: "2026-12-23T19:15:00Z"
ac_total: 13
ac_passed: 13
ac_failed: 0
tests_run: 881
tests_passed: 879
---

# QA Validation: U-072

## Verdict: PASS

All 13 acceptance criteria are met; eight of them (AC-1, AC-4 to AC-9, AC-12) with a stated reading. IC-1 and IC-2 are met. IC-3 (optional) is met on the orchestrator's record alone.

- My own gate at `26785e49` is green and reproduces the debug APK byte for byte.
- My own script confirms the diagnosis behind ruling 166.
- No finding blocks the story. One needs action before U-073 starts: the lint cure handed to it contradicts its own criteria (F-1).

In this file "evidence" means `sdlc/artifacts/build/sprints/sprint-025/U-072/evidence/`, and "own" means I ran or computed it myself.

## My runs

Four Gradle runs, one at a time, at HEAD `26785e49`, on JDK 25 (the "Daemon JVM" line cites `gradle/gradle-daemon-jvm.properties`). None used a refresh or a verification writer. I searched the logs of runs 2 to 4 for a repository refusal and found none. The lock-file rule was not needed.

| # | Command | Seconds | Result |
|---|---------|---------|--------|
| 1 | `./gradlew --version` | not timed | Gradle 9.9.2, JDK 25 |
| 2 | `./gradlew clean :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification` | 140 | `exit=0`; 94 result files, 881 tests, 0 failures, 0 errors, 2 skipped |
| 3 | `./gradlew :app:lintDebug` | 60 | `exit=0`; lint analysis executed, not taken as up to date |
| 4 | `./gradlew :app:jacocoTestReport` (a reserve run) | 16 | `exit=0`; the tests stayed up to date and the execution data file is unchanged, so the report describes run 2 |

Run 4 was needed because the gate command writes no coverage report.

The build paths were clean before and after. During my runs other people's documents appeared or changed under `sdlc/`: the two reviews, the status lines of the story and the sprint plan, BUG-041 and BUG-042. None is read by the build.

**Compared with the committed evidence:**

- **Cases:** my 881 case names and results equal `I0-cases.txt` and `I4-cases.txt`.
- **Coverage:** all 23 packages and all 331 classes with line counters equal `I4-jacoco-packages.txt` and `I4-jacoco-classes.txt`. `activity` is 198 and `preferences` 448, so neither known unstable pattern showed.
- **Debug APK:** SHA-256 `bfeda8140111cbf9ba27966a6b7d938d892270b2673e5a31e576b494a73521c6`, the expected value. The debug build is reproducible at HEAD on this machine.

## Acceptance Criteria Results

| AC | Status | Evidence |
|----|--------|----------|
| AC-1 baseline | PASS, stated reading | Evidence `I0-*` holds points (a) to (l): `I0-gates.txt`, `I0-junit-totals.txt:1`, `I0-jacoco-*`, `I0-manifest-*`, `I0-merged-*`, `I0-kept-names*`, `I0-configuration.txt`, `I0-lint-ids.txt`, `I0-warnings-all.txt`, `I0-sdk.txt`, `I0-start.txt`. Own: `@Test` count 881 and two `@Ignore` at `16b6148f`; own manifest dumps of the 35 APKs equal the committed ones. **Reading (mine):** (g) asks for ids from the text report; the log counted them from the XML report although a text report exists. Same lint run, no effect on the result |
| AC-2 compile level | PASS | `app/build.gradle:21` is 37; `:24` is 24, `:25` is 35, `:26` is 1602. The file's diff is that one line. `k9mail-vendored/build.gradle:52` is still 35. Own: packaged manifests name 37; the SDK's platform list equals `I0-sdk.txt`, `android-37.0` revision 2 |
| AC-3 `-Werror` | PASS | `app/build.gradle:203` unchanged. Own gate: no javac warning in `:app`; the three `[options]` warnings are the vendored module's and are in `I0-javac.txt` too. `I0-` and `I1-` files for javac, Kotlin and `--warning-mode all` are equal. `I1-inject.txt` shows that the check can fail. The release compile rests on `I1-gates.txt` |
| AC-4 manifests | PASS, ruling 159 (1) | Own `aapt2` dumps of both pairs: exactly four values differ per APK (`compileSdkVersion`, `compileSdkVersionCodename`, `platformBuildVersionCode`, `platformBuildVersionName`). Target 35 and min 24 on both sides. Merged manifests equal. Invariants hold: `dataSync`, no `InitializationProvider`, receiver exported with its action (`app/src/main/AndroidManifest.xml:157`). The criterion's words name two values; the other two carry the same level, so the reading is sound |
| AC-5 APK contents, R8 | PASS, ruling 166 | Own: entry names and order equal (537 and 517), no `.so`. Kept names, seeds, removed members, configuration and class inventory equal (`git diff --no-index`). Every content difference is listed and explained; see "Ruling 166" below. `I1-compare.txt` has exactly the four accepted lines. **The ruling allows nothing the criterion forbids:** the criterion speaks of entry lists, names, configuration and inventory, and all are equal |
| AC-6 lint | PASS, rulings 159 and 161 | See "AC-6, point by point" |
| AC-7 Robolectric record | PASS, rulings 159 (4, 6) and 167 | `app/src/test/resources/robolectric.properties:4-8`: comment lines only changed, `sdk=29` stands. Own: Robolectric 4.18.1's `DefaultSdkProvider` lists 24 to 37 and gives Java 21 for 36 and 37. Own grep: 35 `@Config` lines, values 24, 29, 35, N, Q. Documents: `sdlc/artifacts/engagement/code-location.md:27`, `:82`, `DEVELOPMENT.md:56`. **Readings:** the vendor pages are cited as read on 2026-11-21; line 82 is a second line in that file, allowed by ruling |
| AC-8 probe at SDK 37 | PASS, ruling 159 (5) | Figures are consistent: 597 + 11 + 2 = 610, and 610 + 252 + 19 = 881. Own count of `I3-probe-cases.txt`: 881 cases with the start's names, 11 failed, 2 skipped, one failing class. Flag not needed; download recorded (`I3-probe.txt`). Own: folder `17-robolectric-16653203-i7` exists; no copy is left in the checkout. "Empty `git status`" is read as clean build paths plus an equal fingerprint; the fingerprint rests on the log |
| AC-9 CI | PASS, ruling 163 | `.github/workflows/ci.yml:29` and `:31` are the only changed lines. Own YAML parse: 7 steps, both packages in the third. `I4-ci-parity.txt` and `I4-ci-coverage.txt`: `test`, `lint`, `jacocoTestReport`, `assembleRelease` and the coverage check green without `--continue`, a stricter run than the criterion names. Hosted run "not reached", as the criterion requires it to be recorded |
| AC-10 gates, count, floors | PASS | `I0-` to `I4-gates.txt` each `exit=0` with 881, 0, 0, 2. Own final gate as above. `@Test` 881 and `@Ignore` 2 at both ends. The coverage check ran in my gate; no floor changed (the only changed line of `app/build.gradle` is `:21`). My gate leaves out `assembleRelease`, as ordered; that part rests on `I4-gates.txt` |
| AC-11 verification | PASS | `gradle/verification-metadata.xml` has the same blob (`8659ed49`) at the start and at HEAD. My runs passed with verification as configured |
| AC-12 nothing else changes | PASS, ruling 159 (4) | Outside `sdlc/artifacts/build` exactly six files changed, all on the list. The diff is empty for every path the criterion names, `app/src/main` and `app/src/test/java` included. The criterion allows one line in `code-location.md`; the ruling adds `:82` |
| AC-13 order, rollback | PASS | `138d21c4`, `6052d3e9`, `d155b053`, `26785e49`, in that order, one per increment. HEAD is not in `master`. The rollback command is in `implementation-log.md:568`; it was not run on these commits |

### Integration criteria

| IC | Status | Evidence |
|----|--------|----------|
| IC-1 | Met | Own clean compile at 37; no source file changed, so no caller did |
| IC-2 | Met | `app/build.gradle:67-68`; own lint run: "51 errors were filtered out because they are listed in the baseline file, lint-baseline.xml" |
| IC-3, optional | Met, on the orchestrator's record alone | `IC3-launch.txt` (uncommitted when I read it): Android 16, installed over the configured app, started, watched errors 0. Its APK hash is the one I built, and its times fit the last commit's. I could not see the raw log |

### AC-6, point by point

| Point | Result |
|-------|--------|
| (a) | `I0-lint-ids.txt` and `I2-pre-lint-ids.txt` are equal; `I2-findings.txt`: 33 to 33, none new. No id appears only at 37 |
| (b) | Task `:app:updateLintBaseline`. **Own count:** 26 to 51 entries; 15 unchanged, 3 changed (line numbers, one also in its quoted text), 8 removed, 33 added; equal to `I2-baseline-account.txt`. Added: `UnusedResources` 18, `LogTagMismatch` 4, `CheckResult` 2, `CustomX509TrustManager` 2, `TrustAllX509TrustManager` 2, and one each of `AndroidGradlePluginVersion`, `ObsoleteLintCustomCheck`, `StaticFieldLeak`, `UseKtx`, `UseRequiresApi`. Removed: `GradleDependency` 5, `NonConstantResourceId` 3 |
| (c) | Own: `NewApi` 0, `ForegroundServiceType` 0, `ExportedReceiver` 1 (`BackupBroadcastReceiver`, an old entry whose line moved from 167 to 157) |
| (d) | `OldTargetApi` is absent because `app/lint.xml:13` ignores it. `GradleDependency` is absent because lint reports none at 35 or 37; the log says openly that it does not know why. **Reading (mine):** I accept this as "says why", because the absence is stated, not hidden, and does not come from the raise. The cause stays open (O-6) |
| (e) | Own run: `exit=0`, no error, 51 filtered of 51 entries, no unmatched entry. So the cut path `transformed/lifecycle-runtime-ktx-2.6.2/jars/lint.jar` is matched |
| (f) | `app/lint.xml` unchanged; no change in `lint { }` |
| (g), (h) | The old findings are baselined, not fixed; no other category needed a code change |

## Ruling 166, checked independently

The four APK copies the orchestrator provided have the SHA-256 values in `I0-apk.txt` and `I1-apk.txt`. I used my own Python script and the SDK's `dexdump`, not the developer's `dex_facts.py`.

**(a) Entries.** Debug: `AndroidManifest.xml` and `classes22.dex` differ. Release: `AndroidManifest.xml`, `classes.dex` and `assets/dexopt/baseline.prof` differ. Nothing else.

**(b) Debug `classes22.dex`.**

- 721 classes before, 832 after; none gone, 111 new. The 721 old ones have the same flags, superclass, members and instructions.
- All 111 names begin with `android.` and all are marked synthetic. Each has one method with the same three instructions, which throw `NoClassDefFoundError`.
- By the SDK's data they exist since API 36 (56), 36.1 (9) and 37.0 (46).
- None of the names is a type or a string in any other dex file, in an instruction of `classes22.dex`, or in any other file of the APK.

**(c) Release `classes.dex`.**

- Header counts are equal (strings 14109, types 4440, protos 6138, fields 8904, classes 3515), except methods: 23086 to 23084.
- Of 18,400 methods with code (261,097 listed instructions), exactly one differs: the constructor of `uc0`, at two instructions.

```
0029  XmlPullParser.getAttributeCount()               -> AttributeSet.getAttributeCount()
0038  XmlPullParser.getAttributeValue(String,String)  -> AttributeSet.getAttributeValue(String,String)
```

- The register is the result of `Resources.getXml` in both. The source is `app/src/main/java/com/zegoggles/smssync/activity/PreferenceTitles.java:35` and `:37`.
- The string and type tables, class definitions and all 237 array and switch tables are equal.
- `baseline.prof`: I decoded both. They hold the same 444 hot methods, 144 classes, 443 startup and 523 post-startup methods. Each carries the CRC of its own dex file.

**How far this goes.** Instructions were compared with indices replaced by names. I did not compare annotations or debug line data; for those the developer's facts file is the only source.

**(d) My judgement.** I see no way these entries change what the app does on Android 7 to 17.

- **Stubs:** on a device that has the platform class, the platform's is loaded first. On one that does not, nothing found asks for the stub.
- **Release calls:** the same method is called on the same object with the same arguments. `XmlResourceParser` and both interfaces exist since API 1.
- **Interface order:** `javap` confirms that the order of `XmlResourceParser`'s interfaces changed (`XmlPullParser` first at 35, `AttributeSet` first at 37). That this caused the compiler's choice remains an inference.

**Unproven:** a class name put together at run time; the release APK on any device; Android 7.1 to 15 and 17 on a device. The Android 7.0 launch (`I1-D8-api24-launch.txt`) rests on the orchestrator's record.

## Integration Path Verification

| Component | Entry point | Path | Verified |
|-----------|-------------|------|----------|
| `compileSdkVersion 37` | every build | `app/build.gradle:21`, Android plugin, platform `android-37.0`, value in the packaged manifest | yes, own build |
| Lint baseline | `:app:lintDebug`, CI `lint` | `app/build.gradle:68`, `app/lint-baseline.xml` | yes, own run |
| Robolectric level | `:app:testDebugUnitTest` | `robolectric.properties:8`, default for classes without `@Config` | yes, own run |
| CI step | pull request or push to `master` | `.github/workflows/ci.yml:29-31` | parsed; not run on a runner |

No new class or function was added.

## Behavioral Contract Verification

| Contract | Clause | Implementation | Match |
|----------|--------|----------------|-------|
| CNTR-MODERNIZATION-005 | `BackupBroadcastReceiver` exported with `com.zegoggles.smssync.BACKUP` | `app/src/main/AndroidManifest.xml:157`; own dumps of both APKs at 37 | yes |
| "Behavior preserved" (REQ-017) | Raising the compile level alone changes nothing at run time | AC-4, AC-5, AC-10, AC-12 and the check above | yes, within the limits stated |

## Requirement Scope Coverage

| Requirement | Scope item | Covered | Evidence |
|-------------|------------|---------|----------|
| REQ-MODERNIZATION-017 AC-2 | compileSdk 37 | yes | `app/build.gradle:21` |
| same | targetSdk 37 | no, on purpose; tracked for the targetSdk story | `app/build.gradle:25`; the story's "Out of scope" |
| AC-13 | Robolectric supports the level, or the reason for the default is recorded | yes | `implementation-log.md:504-512`, `robolectric.properties:4-8` |
| AC-14 (a) | Lint at the new level, categories listed | yes | `app/lint-baseline.xml`, `I2-baseline-account.txt` |
| AC-15 | Gates, count | yes | own run |
| AC-16 | Release manifest compared with the one before | yes | `I0-` and `I1-manifest-release.txt`, own dumps |
| DES-MODERNIZATION-014 S3 | Increments S3-I0 to S3-I4 | yes | the four commits and `I0-*`. I judged the design through the story and the plan and did not read it in full |

## Runtime claims

No criterion claims new runtime behaviour of the app, and no app code changed, so an empty inventory is right. The probe figures come with command and output.

## Documents

- `code-location.md:27` and `:82` and `DEVELOPMENT.md:56` are true as written. No text says that targetSdk is 37.
- Still untrue: `app/build.gradle:153`, `k9mail-vendored/build.gradle:20`, `DEVELOPMENT.md:57` and `:60` to `:62`. All are named in the log.
- **Beyond the log's list:** `DEVELOPMENT.md:85-87`, the upgrade history, stops at "S3 (U-003, planned) … compileSdk 35". It was out of date before this story and is BUG-038 item 4.
- `app/build.gradle:192-198` ("deprecated at SDK 35") is history and still true. Other mentions of 35 in the code concern device behaviour, and those in older analyses and designs are records of their time.

## Findings (none blocks)

| Id | Severity | Finding | For |
|----|----------|---------|-----|
| F-1 | Medium | The lint cure handed to U-073 (`implementation-log.md:584`) changes `lint { }` in `app/build.gradle` and removes baseline entries. U-073's AC-19 requires an empty diff of `app/lint-baseline.xml`, and its AC-22 allows only dependency lines in `app/build.gradle`. As written, U-073 cannot take it | orchestrator, before U-073 is planned |
| F-2 | Low | The four commits were pushed to `origin/sdlc/modernization-plan` at 18:56Z, before the reviews were done. SC-6 says the orchestrator pushes after them. AC-13 is not broken (same branch, no merge, no force) | orchestrator, to record |
| F-3 | Low | `k9mail-vendored/build.gradle:20` ("matches host project") became untrue through this story. BUG-038 mentions it (`:241`) but only as a note for "whoever next edits that file", not as one of its numbered items, so it can be missed | BUG-038 |
| F-4 | Info | JaCoCo reports that `MainActivity` does not match its execution data and counts 0 of its 207 lines. Known since earlier stories (for example U-051, U-057) and not caused here. This story's log does not mention it, and I found no mention in BUG-039 | BUG-039 |

## Open items and hand-overs for the close-out

| # | Item | Receiver |
|---|------|----------|
| O-1 | Lint and the CI step turn red with the next Gradle release (`AndroidGradlePluginVersion` names 9.9.4). The cure needs F-1 settled first, and it makes `code-location.md:82` untrue again | a ruling, then U-073 or an item of its own |
| O-2 | `app/build.gradle:153` (WorkManager and compileSdk 35) | U-073 |
| O-3 | After the Lifecycle raise: `ObsoleteLintCustomCheck` must be gone and its two checks must run again. If the baseline is regenerated earlier, repeat the path cut | U-073 |
| O-4 | Lint names Gradle 9.9.4 as newer than the wrapper's 9.9.2 | version check in U-073's planning |
| O-5 | Watch for a library that refers to the removed fingerprint classes (plan F9) | U-073 |
| O-6 | Why lint reports no `GradleDependency` finding for three old versions still declared | U-073 or BUG-039 |
| O-7 | Target half of REQ-017 AC-2; `OldTargetApi` ignored in `app/lint.xml:13` | the targetSdk story |
| O-8 | `DefaultTrustedSocketFactoryJdkProviderTest` (11 cases) cannot start at SDK 37: "LEGACY LooperMode is not supported on SDKs > Baklava" (quoted at `implementation-log.md:484`; the committed evidence files hold only the exception type). TLS on the JDK provider at 37 is unmeasured | the targetSdk story, or whoever moves the Robolectric default |
| O-9 | The `--add-opens` flag was not needed by the cases that ran at 37 | Part B |
| O-10 | First hosted CI run: probably stops at dependency verification (`aapt2` listed for Windows only; inferred). Whether a runner accepts `platforms;android-37.0` is not shown | the owner's item on hosted CI (PO-B) |
| O-11 | `DEVELOPMENT.md:57`, `:60-62`, `:85-87`; `k9mail-vendored/build.gradle:20` (F-3) | BUG-038 |
| O-12 | 51 baselined findings, 31 Kotlin warnings, 7 kinds of Gradle deprecation warnings | BUG-039 |
| O-13 | Four baselined trust-manager findings (`PinCertificateEnrollmentFlow.java:268`, `:272`; `PinnedCertificateSocketFactory.java:135`, `:138`) are no longer shown by lint | the security review |
| O-14 | `IC3-launch.txt` is not committed | orchestrator |
| O-15 | BUG-037 (Hilt fast-init form) and BUG-040 (restore) stay open; this story does not touch them. BUG-041 and BUG-042 appeared as drafts while I ran; I did not judge them | their own records |

## What I did not verify

- The release build, the CI-parity run and the SDK 37 probe: I judged them from the committed evidence.
- Anything on a device, and the hosted CI run.
- The vendors' web pages, and the checksum of the downloaded Robolectric jar.
- The checkout fingerprint around the probe, and the rollback on the real commits.
- Why the shrinker chooses the other interface.
