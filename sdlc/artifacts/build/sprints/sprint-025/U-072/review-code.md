---
artifact_type: review-code
story_id: "U-072"
verdict: "PASS"
agent: "Code Reviewer"
timestamp: "2026-12-23T19:05:00Z"
blockers: 0
warnings: 6
---

# Code Review: U-072

Scope: `138d21c4`, `6052d3e9`, `d155b053` and `26785e49` on start commit `16b6148f`. HEAD is `26785e49`.

## Verdict: PASS WITH FINDINGS

Nothing Critical or High is open. One finding is Medium, five Low, four Informational. None asks for a change to the four commits.

- **Ruling 166 holds.** I checked the diagnosis with my own parser and found two facts that make it stronger: the 111 added classes are exactly the set a simple rule predicts, and the changed interface order explains exactly the two changed instructions.
- **The point that needs action is the next story.** The lint cure handed to U-073 contradicts U-073's own criteria (R-1).

| Aspect | Status |
|--------|--------|
| Scope | Six files changed outside `sdlc/artifacts/build`. Nothing under `app/src/main`, no test source, no other build file; `app/lint.xml`, `proguard-rules.pro` and the verification file are unchanged |
| Contract compliance | CNTR-MODERNIZATION-005: the receiver stays exported with its action; packaged manifests differ in four values only |
| Test coverage | 881 tests, 0 failures, 2 skipped; case list and coverage files identical at every increment |
| Runtime claims | None declared, and none is missing: no app code changed. The two device records are the orchestrator's |

## Findings

### Blockers

None.

### Warnings (Medium and Low)

| Id | Severity | File:line | Finding | Why it matters | Fix or owner |
|----|----------|-----------|---------|----------------|--------------|
| R-1 | Medium | `sdlc/artifacts/build/sprints/sprint-025/U-073-runtime-libraries-latest-stable.md:195`, `:198`, `:234`, `:373`; `implementation-log.md:584-586` | The log hands U-073 the lint cure (two ids set to `informational`, their baseline entries removed), the removal of the `ObsoleteLintCustomCheck` entry, and the correction of `code-location.md:82`. U-073 does not mention the cure. Its AC-19 and AC-22 require an empty diff of `app/lint-baseline.xml` and allow only dependency lines in `app/build.gradle`. It also stops if lint turns red | A new Gradle release would stop U-073 for a cause that is not its own, and the cure could not be made there. `BUG-038:233` already says U-073 carries it | Rule it into U-073 before planning, or give the cure its own small item. Classification: defer-justified — home: U-073's planning, orchestrator |
| R-2 | Low | `evidence/I3-probe.txt:26-29`; `implementation-log.md:467-469`, `:482-487` | The text `LEGACY LooperMode is not supported on SDKs > Baklava`, its stack, the jar's SHA-512 and the four downloaded files are in the log only. The evidence has 11 `IllegalStateException` and the class name | The "no test body ran" conclusion rests on that text. It is plausible: the class has `@LooperMode(LEGACY)` at line 143 and all 11 cases fail alike | Add an extract if the raw report still exists, else state the limit. Classification: defer-justified — home: story close-out, orchestrator |
| R-3 | Low | `app/src/main/res/values/strings.xml:293-302`, `:304-308`; `utils/AppLog.java`; `receiver/SmsBroadcastReceiver.java:89`; `res/xml/preferences.xml:280-291` | 15 of the 18 baselined `UnusedResources` are the sync log's messages. Commit `4b966da2` (U-049) removed the code that wrote them. The only remaining writer is one "not set up" line in `SmsBroadcastReceiver`, yet the setting "app log" and its viewer are still offered | A user-visible function has been nearly empty since U-049. Lint was the only signal, and the baseline now hides it. I found no record of it | New bug record: write the log from the workers again, or remove the setting. Do not just delete the strings. Classification: defer-justified — no home today, orchestrator |
| R-4 | Low | `app/src/test/java/com/zegoggles/smssync/contacts/ContactAccessorTest.java:110`, `:111`; `app/lint-baseline.xml` | Both baselined `CheckResult` findings are real. `assertThat(x.contains(...))` without `.isTrue()` asserts nothing, so the test cannot fail on its result | The test counts as a pass while checking only that no exception is thrown | Append `.isTrue()` and remove the two entries. Classification: defer-justified — AC-12 forbids test edits here; propose `BUG-039` as home |
| R-5 | Low | `implementation-log.md:587`, `:591`; `.travis.yml:5-6` | Three hand-overs have no firm home. (a) `DefaultTrustedSocketFactoryJdkProviderTest` cannot run above SDK 36: only in this log, and the targetSdk story has no file yet. (b) `k9mail-vendored/build.gradle:20`: listed in `BUG-038` as "not counted". (c) `.travis.yml` names Build Tools 29.0.2 and `android-29`: not named anywhere | (a) would surface as 11 unexplained failures when the default level moves | (a) `BUG-039`; (b) and (c) counted items of `BUG-038`. Classification: defer-justified — homes as named |
| R-6 | Low | `evidence/tools/check72.py:221`, `:199`, `:29`; `evidence/tools/s72.sh:67-68` | Four weak spots, none of which affected this story. `baseline` accepts any same-id entry in the same file as "changed", even with another message. The `BLIND` guard of `three` is satisfied by lint's own hint entries. `crcdiff` keeps one of two zip entries with the same name. `grun` returns the network check's result, so it succeeds when Gradle exits 1 | These tools are likely to be reused | Correct when reused. The three changed entries I read by hand; every log row names `exit=`. Classification: defer-justified — home: U-073's plan |

### Observations (Informational)

| Id | File:line | Finding | Classification |
|----|-----------|---------|----------------|
| R-7 | `evidence/I1-D8-api24-launch.txt:14-15`, `:37`; ruling 166 | "Nothing loaded or named one of the stub classes" is wider than the log can show: the search covered two names and the error types, and a successful load leaves no line. Also, dex2oat ran with `interpret-only`, which verifies classes and does not compile them. The conclusion stands on the reference search, not on this | defer-justified — wording only, no action needed |
| R-8 | `evidence/tools/dex_facts.py:252-258` | The script reproduces 734 of 738 facts lines. The four missing lines list text profiles in `app/build` and support no part of the ruling. The four APKs and the mappings it reads are not committed, so a later reader must rebuild both levels | defer-justified — acceptable; both builds are reproducible |
| R-9 | `.github/workflows/ci.yml:31` | The step is right as far as can be said offline (section 5). The first hosted run still stops at the Linux `aapt2` entry | defer-justified — home: `BUG-039`, item 6 |
| R-10 | `evidence/IC3-launch.txt` | This file appeared untracked during my review. It is the orchestrator's launch on Android 16 with the final debug APK. Its hash equals the APK I read. It is in none of the four commits | defer-justified — orchestrator commits it |

## 1. Ruling 166, point by point

**Method.** I read the debug and release APKs in `app/build`. Their SHA-256 values equal S3-I4's in the log, and the debug APK equals S3-I1's. I used my own dex reader, the SDK's `dexdump`, and class files from the installed `android.jar` levels. The compileSdk 35 APKs were not available to me, so statements about 35 rest on the committed facts file.

### (a) Is the diagnosis sound and complete? Yes

- `dex_facts.py` compares what it claims. Per class: flags, superclass, interfaces, source name, fields, static values, annotations. Per method: flags, registers, instructions with every index resolved to its name, array and switch tables, exception ranges, debug data. Whole string, type, proto, field and method tables are compared as counted sets.
- It cannot skip silently. An unknown opcode, an instruction overrun or a method missing on one side ends it with an error.
- Its two injected controls (a static value, an array byte) are real but narrow. I loaded the committed parser and made four more changes to the release dex: class flags, a superclass, one method index in one instruction, one string byte. **Each was reported as exactly one changed class.**
- One limit: method handles inside annotation or static values are compared by raw index. That could cause a false alarm or miss a change there. The unchanged tables make a miss implausible.

### (b) The debug stubs

**Established:**
- My count gives the same 111 names as the facts file: 832 classes, of which 716 are also in `android.jar` 35 and 5 are the dexer's own.
- All 111 have one identical body: create `NoClassDefFoundError`, call its constructor, throw.
- **The set is exactly predictable.** `android.jar` 37.0 has 463 classes that 35 lacks. Of these, 120 are non-final or throwable. Nine of the 120 are `java.*`; the other 111 are the stubs. So nothing unexplained is among them, and nothing expected is missing.
- No type id of another dex file names a stub. I also searched the raw bytes of every other entry of both APKs, in dotted, slashed and UTF-16 form: no hit. The release APK contains none of the 111.
- The facts file shows the dex equal to the output of `generateDebugGlobalSynthetics`. Build Tools 36.0.0's `d8.jar` contains a tool named `GlobalSyntheticsGenerator` that writes a single dex file.

**Inferred from what I know of the tools, not looked up:** D8 makes these stubs so that code which extends or catches a newer platform class still verifies on older devices. The set above (non-final or throwable) fits that purpose.

**Can an unreferenced stub change behaviour from API 24 up? No.**
- An app class loader asks the boot class loader first, so a device that has the real class uses it.
- A device without it links the stub only when something asks for it, and nothing does.
- The one way to notice a stub is `Class.forName` with a caught `ClassNotFoundException`, because a stub throws an `Error` instead. The byte search found no such name.
- For the three `hpke` stubs below API 33, the missing superclass matters only at linking. The installer's verification on Android 7.0 passed over them, and that is the relevant test.

### (c) The release change

- **Same call, same object: yes.** I read the listing in the current release APK. Register `v4` holds the result of `Resources.getXml` from 000f and is not written before 0029 or 0038. Arguments and result registers are as in the facts file. This matches `PreferenceTitles.java:35` and `:37`.
- **Valid on every level from 24: yes.** `api-versions.xml` gives `AttributeSet`, `XmlPullParser` and `XmlResourceParser` since API 1, and neither method has a later value. The call at 0032 already used `AttributeSet` at 35.
- **The stated cause is very probably right, and I could test its prediction without a build:**
  - The interface order is `XmlPullParser, AttributeSet, AutoCloseable` in 29, 34 and 35, and `AttributeSet, AutoCloseable, XmlPullParser` in 36, 36.1 and 37.0. So the change came with 36.
  - The unshrunk debug dex shows which calls use the static type `XmlResourceParser` and a method both interfaces declare. There are only two callers: `PreferenceTitles` (two calls) and `FileProvider`.
  - R8 removes `FileProvider` (it is listed in `usage.txt`). The explanation therefore predicts exactly two changed instructions, which is what happened.
  - From memory of R8's source, it rewrites such a call to the declaring interface and takes the first of several equal candidates.
- **What would settle it fully:** one R8 run against a platform jar with only that order changed. It is not worth a story step.

### (d) The baseline profile

Enough. The profile names methods by index and carries the dex file's checksum, so its bytes must change when two method ids go. The four decoded sets are equal, and both checksums match their dex files. I read the decoder but did not decode the profile again.

### (e) Facts without support, and real risks

- Every fact in the ruling is supported by the committed evidence, except the wording in R-7.
- **None of the "not established" points is a real risk for the owner's phone.**
  - Android 8 to 12 on a device: the stubs are unreferenced, and Android 11 and 12 behave like 7.0 here.
  - The release APK on a device: the changed call is valid since API 1. A normal start of the settings screen would exercise it.
  - Names built at run time: they would have to name a platform class of API 36 or later. The app's code did not change, so such code would already have failed.

### (f) 734 of 738 lines

Acceptable; see R-8.

## 2. The build line

- `app/build.gradle:21` is the only change in a build file. The DSL name, `targetSdkVersion 35`, `minSdkVersion 24` and `versionCode 1602` are unchanged.
- **Comments now untrue:** `app/build.gradle:153` and `k9mail-vendored/build.gradle:20`, as the log says. I searched all tracked files outside `sdlc`. `DEVELOPMENT.md:57`, `:60-63` and `:85-87` were stale before and are in `BUG-038`, items 3 and 4. `.travis.yml` was also stale before (R-5).
- **`k9mail-vendored` at 35 has no consequence.** A library may compile against a lower level than the app. The 22 other debug dex files are byte-equal, so its code did not change.

## 3. The lint baseline

- **Every entry is accounted for.** I read the whole diff: 26 to 51 entries, 15 unchanged, 3 changed, 8 removed, 33 added.
- **All 33 added findings existed at 35.** `I0-lint-ids.txt` and `I2-pre-lint-ids.txt` have the same ids and counts, and the comparison by finding gives 33 same, 0 new, 0 gone.
- **Forbidden categories:** no `NewApi`, no `ForegroundServiceType`. The one `ExportedReceiver` entry is the contract-bound receiver.
- **The three changed entries are the same findings at moved lines** (`:82`, `:86`, `:157` of the manifest). Messages are unchanged.
- **The cut path is safe.** Its form is now `transformed/lifecycle-runtime-ktx-2.6.2/jars/lint.jar`, without user, drive or hash. Lint matches baseline paths by their end, as the plan's test of lint's own class showed. The part that differs on another machine is the part removed. The next run filtered 51 of 51, which is sufficient proof here. A Linux run has not been made.
- **Ruling 167's sentence (`code-location.md:82`) is true as written.** Older evidence supports it: under Android plugin 9.0.1, story U-068's lint run reported one finding of this id, and it was about the Gradle wrapper. The plugin line itself was not reported.

**Which of the 33 I would fix, in order** (this does not affect the verdict):

| Priority | Findings | Reason |
|----------|----------|--------|
| 1 | `CheckResult` 2 | The test asserts nothing (R-4) |
| 2 | `UnusedResources` 15, `app_log_*` | They mark a lost function (R-3) |
| 3 | `StaticFieldLeak` 1, `PinCertificateEnrollmentFlow.java:299` | An inner `AsyncTask` holds its screen during a network call |
| 4 | `ObsoleteLintCustomCheck` 1, `AndroidGradlePluginVersion` 1 | Two lifecycle checks are off; the version entry will turn lint red (R-1) |
| 5 | `LogTagMismatch` 4, `UseRequiresApi` 1, `UseKtx` 1 | Mechanical |
| 6 | `UnusedResources` 3, `notification_*` | Keep until `BUG-032` item 4 is decided; it may need them |
| Keep | `CustomX509TrustManager` 2, `TrustAllX509TrustManager` 2 | Intentional. The findings concern the empty `checkClientTrusted`, which a client does not use. The pinned manager checks fingerprint and validity; the enrolment one accepts any certificate by design. A reasoned suppression at the site would be clearer than a baseline entry. The security review decides |

## 4. Documents and comment

- `robolectric.properties`: only comment lines changed, and `sdk=29` stays. The comment is true and says nothing about targetSdk. The range 24 to 37 rests on the plan's reading of the Robolectric jar and on the probe at 37; I did not open the jar.
- `code-location.md:27` and `:82`, `DEVELOPMENT.md:56`: correct. No text says targetSdk is 37.
- **The probe's figures use the right denominators.** 610 cases at SDK 37 (597 passed, 11 failed, 2 skipped), 252 pinned, 19 without a level. These add up to 881, and the log says "11 of the 608 cases that ran".
- The one failing class is reported for what it is: a limit of the test tool, with TLS behaviour at 37 "not measured". Its evidence is thin (R-2).

## 5. The CI step

- **The package name is right.** The installed platform's `package.xml` has `path="platforms;android-37.0"`, the name the plan found for level 37.
- **Licence:** the platform uses `android-sdk-license`, the same one as Build Tools. If the existing step passes on the runner, this one should.
- **Not shown:** the runner's `sdkmanager` version, its run under JDK 25, and the package's availability there.
- **What stops the first hosted run:** `gradle/verification-metadata.xml:1347-1354` lists `aapt2` 9.5.2 for Windows only. If Gradle has a release newer than 9.9.4 by then, lint stops it as well.
- **Parity evidence:** both workflow commands ended with exit 0 from a clean tree, without `--continue`. The second did no work, because the first had already run it, as the log says. The YAML record shows 7 steps and only this one changed.

## 6. Quality of the evidence

| Claim | My check | Result |
|-------|----------|--------|
| Packaged manifests differ in exactly four values | Compared the I0 and I1 dumps for both APKs | Supported |
| R8's outputs are equal | Git blobs of kept names, seeds, usage, configuration and services are identical for I0 and I1 | Supported. The mapping comparison is in `I1-compare.txt` only |
| Coverage equal line by line | `jacoco-classes`, `coverage` and case lists have the same blob from I0 to I4 | Supported |
| Lint findings at 37 equal those at 35 | Id lists identical; finding comparison 33 same | Supported |
| Final checks: six files, three subjects before the last commit | `I4-checks.txt` against `git diff` and `git log` | Supported |
| `bad=4 good=27`, then `bad=0 good=14` three times | Recounted from the four compare files | Supported |

The checks that decide a pass are sound. A missing file gives `exit=missing`, and the count of good lines exposes a check that did not run. `vcs` demands the exact commit id. `grun` refuses refreshes, weaker verification and a second run after a refusal. The remaining weak spots are in R-6.

## 7. Hand-overs

| Hand-over | Home |
|-----------|------|
| Lint cure, `ObsoleteLintCustomCheck` entry, `code-location.md:82` | U-073 named, but its criteria forbid it (R-1) |
| `app/build.gradle:153` | U-073, scope concern 7 |
| Failing class at SDK 37, `OldTargetApi`, target half of AC-2 | targetSdk story, not yet written (R-5) |
| JVM flag result | Part B; in this log only |
| Linux `aapt2`, first hosted run | `BUG-039`, item 6 |
| `DEVELOPMENT.md:57`, `:60-62` | `BUG-038`, item 3 |
| `k9mail-vendored/build.gradle:20` | `BUG-038`, mentioned but not counted (R-5) |
| Groovy assignment deprecations | `BUG-039` |
| The 33 newly baselined findings | None as a list; R-3 and R-4 matter most |

## Patterns and integration

- [x] Follows existing patterns; no hard-coded value that should be configurable; no needless complexity
- [x] `compileSdkVersion` reaches both variants, shown by the packaged manifests
- [x] `lint-baseline.xml` is the file lint reads (51 of 51 filtered)
- [x] No signature changed, no new code, no dead code
- [x] No capability removed; no replacement or rewrite, so no inventory is needed
- [x] Runtime Claims section present and correctly empty; no unverified escape-hatch claim

## Not checked

- No Gradle, test, lint or R8 run, no device, no network.
- The compileSdk 35 APKs, the raw logs and the developer's work folder.
- Lint's and Robolectric's own classes; for these I rely on the plan's record.
- Decoding of the baseline profile, and `sdkmanager` on a runner.
- The device results rest on the orchestrator's records.

My scratch scripts ran outside the repository behind a guard. This report is the only file I wrote in the checkout.

## Phase Completion Report
---
story_id: "U-072"
phase: "review/code-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-072/review-code.md"
story_status: "in-progress"
current_build_phase: "review"
errors: []
notes: "PASS WITH FINDINGS: 0 Critical/High, 1 Medium, 5 Low, 4 Informational. Ruling 166 confirmed independently; the lint cure handed to U-073 contradicts that story's AC-19 and AC-22 and needs a ruling before planning."
---
