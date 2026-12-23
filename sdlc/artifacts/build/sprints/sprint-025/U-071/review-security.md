---
artifact_type: review-security
story_id: "U-071"
verdict: "PASS"
agent: "Security Reviewer"
timestamp: "2026-12-23"   # first review; delta check the same day, at the end
blockers: 0
warnings: 5
---

# Security Review: U-071

Scope: the 15 story commits `133f4eea` to `d39a5592` on top of `2893e6a0`. The two later commits, `1093dc21` and `b83a2ba8`, and the checksum comparison `f7ed4df6` are covered by the delta check of 2026-12-23 at the end. The text before it is the first review, unchanged; where the two differ, the delta counts.

## Verdict: PASS WITH FINDINGS

(`PASS` for the pipeline.) Nothing Critical or High is open. Two Medium, five Low and four Informational findings.

## Review Summary

- **The app that ships has no source change.** `git diff --name-only 2893e6a0..d39a5592` lists the 14 announced files and nothing under `app/src/main`, `k9mail-vendored`, `metadata`, the ProGuard rules, `settings.gradle` or `gradle.properties`.
- **The app's libraries moved only where the story says:** Hilt/Dagger, androidx.hilt and the Kotlin standard library. Manifests are text-equal to the baseline.
- **The TLS tests still guard the floor and the cipher list.** The failure injections were run on the new test provider and give the expected failures.
- **Main weakness, supply chain:** none of the 346 added checksums was compared with a published value. They record what this machine downloaded first.
- **Second weakness:** the handed-over device check (H-14), as worded, would pass even if the app's TLS floor were missing.

## Findings

### Blockers

None.

### Warnings

| Id | Severity | File:line | Finding | Risk | Recommended action and owner |
|----|----------|-----------|---------|------|------------------------------|
| SR-1 | Medium | `gradle/verification-metadata.xml` (346 added entries); decision appendix, Record 26 (`thunderbird-mail-libraries-feasibility-analysis.md:2599`) | The owner decided on 2026-12-22 that a new checksum is compared with the value the serving repository publishes before it is added. That was done for the eight entries of commit `6739a619`. The evidence shows no such comparison for this story's 346. AC-17 and REQ-MODERNIZATION-015 AC-11 ask only that Gradle's own writer makes the entries, so no criterion is broken. The decision was given for the eight entries; whether it binds later additions is not recorded | A file altered on its way to this machine, or in its cache, before the first writer pass would now be recorded as correct. The entries include build plugins, which run code on the build machine, and libraries that go into the app | **Orchestrator, before the close-out, best together with I14b:** compare the added entries with the published `.sha256` or `.sha1` files and record the result as in the 2026-12-22 record. Start with the release libraries and the build plugins. Otherwise ask the owner to confirm that first-use trust is enough here |
| SR-2 | Medium | `plan.md`, section 8, H-14; `implementation-log.md:1665` | H-14 cannot show the app's TLS floor. A refusal by the app's factory against a TLS 1.1 server also happens when the floor is removed, because the allowed cipher list has no suite that TLS 1.1 can use. The plan says so itself (A8.1, item 5: with the floor removed, none of the eight refusal tests failed on the old provider). The control, a client with platform defaults, differs from the app in both respects. H-14 also names only "the app's own socket factory", and API 24, which is not what the owner's phones run. The story file of U-073, its first receiver, mentions neither H-14 nor TLS | The check could pass and be read as proof of the floor when it proves only "floor or cipher list" | **Orchestrator / Solution Architect:** reword H-14 as in "Residual risk for real devices" below, and write it into the receiving story |
| SR-3 | Low | `.github/workflows/ci.yml:17`, `:23`, `:34`, `:42`; no `permissions:` key | Actions are pinned by major tag, which their publisher can move. The story chose this on purpose (AC-15 (a): "with the pin style kept"). The workflow sets no `permissions`, so the token has the repository's default rights | A taken-over tag would run foreign code in CI. The impact is limited: all three actions are GitHub's own, and the workflow uses no secret, signs nothing and publishes nothing | **Owner's item for the first hosted run:** add `permissions: contents: read`; pin by commit hash if wanted |
| SR-4 | Low | `.github/workflows/ci.yml:33-46` | The CI cache holds all of `~/.gradle/caches` and the unpacked wrapper distributions, with prefix `restore-keys`. Neither key includes `verification-metadata.xml`. Older than this story | A poisoned cache could get past verification: an unpacked distribution with its marker is not checked again, compiled scripts and transformed jars are not covered, and parsed metadata is not read again (this project's own finding of 2026-12-22). As far as I know, GitHub keeps a pull request's cache away from `master` | **Same item as SR-3:** cache only the downloaded modules, or use Gradle's own setup action; add the verification file to the key |
| SR-5 | Low | `gradle/verification-metadata.xml:1348` | Only the Windows file of `aapt2` 9.5.2 is listed; a Linux runner needs the Linux one. Older than this story, and already noted in U-072 (concern 10). I14b runs on Windows and will not add it. The log (`implementation-log.md:1663`) names only the two `guava-parent` files as the reason a cold hosted run would stop | It fails closed, so it is not a hole. The risk is the quick fix: switching verification off, or regenerating the file in CI | **Owner's item for the first hosted run:** add the Linux file's checksum after comparing it with the published one |
| SR-6 | Low | `OldVersionTestTlsProvider.java:96-98` | On Conscrypt 2.8.0 the 12 cases that use the helper notice a removed floor only through its last assertion, the list worked out by `protocolsToEnable`. The log says it must not be dropped; the code comment gives the reason, but not that warning | A later clean-up could remove the assertion as redundant. Six other cases would still catch T-1, but the eight refusal cases would not | **Next story that edits these tests:** add one sentence to the comment |
| SR-7 | Low | `tls-injection-log.md` | T-1 to T-4 take out the protocol and cipher handling. Trust, host-name, pin, expiry and server-name checks were last injected in U-063 to U-065, on the old provider | Small. Those tests are unedited, pass on 4.18.1, and assert the app's own exception types and texts, which the provider cannot produce | **U-073 or the library swap:** repeat one injection each for trust, host name, pin and expiry |

Classification of the Medium and Low findings under the review standard:

- SR-1 — Classification: defer-justified — needs published values from the network, not a reading of the diff.
- SR-2 — Classification: defer-justified — changes a hand-over and needs a device to carry out.
- SR-3 — Classification: defer-justified — its effect shows only in a hosted run, which the owner has postponed.
- SR-4 — Classification: defer-justified — older than the story, and its effect shows only in a hosted run.
- SR-5 — Classification: defer-justified — needs a Linux artifact and its published checksum.
- SR-6 — Classification: defer-justified — a comment addition is not one of the allowed in-cycle types.
- SR-7 — Classification: defer-justified — needs test runs.

### Informational

- **SR-8.** Robolectric fetches its `android-all` jars itself, outside Gradle's verification (recorded in the story). The one new jar and its POM match their `.sha512` files (`I7-android-all.txt`). Test runtime only.
- **SR-9.** No live advisory database was consulted. From my own knowledge I know of no advisory against the versions this story brings onto the release classpath.
- **SR-10.** Until I14b, a cold cache stops at `guava-parent-33.6.0-jre.pom` and `guava-parent-33.7.2-jre.pom`. This fails closed. Both should get the SR-1 comparison.
- **SR-11.** The release APK's hash differs between I6, I7 and I14 with equal size and entry list. It contains `META-INF/version-control-info.textproto`, which normally records the commit, so this is the likely cause (inferred). The debug APK is byte-identical at I6, I7 and I14.

## CR-014 applier check (security review)

**Confirmed for Robolectric 4.18.1 with Conscrypt 2.8.0. Every statement of the plan-review gate's text is true, and the text can be used unchanged.** The basis of each statement differs:

| Statement | Finding | Basis |
|---|---|---|
| The 18 cipher suites enabled by default are unchanged | True | `I0-probe.txt` and `I7-probe.txt`: same names, same order |
| U-066's exact-list tests pass unedited | True | The four methods are byte-identical at `2893e6a0` and `d39a5592`; all four `PASS` (`I7-checks.txt`) |
| Part H, checks 1, 2 and 4 stand | True | The allowed list holds the ten ruled names, three of them TLS 1.3 suites; the tests exist and pass |
| The provider no longer supports TLS 1.0 and 1.1 | True | `I7-probe.txt`: supported and enabled are TLS 1.2 and 1.3. `I7-deps-debugUnitTestRuntime.txt`: Conscrypt 2.5.2 to 2.8.0, BouncyCastle 1.80 to 1.86 |
| A client with provider defaults completes TLS 1.1 and 1.0 on Conscrypt 2.5.2 only | True | For 2.8.0 it follows from the probe. The completed handshakes on 2.5.2 were measured by the planner and the plan-review gate outside the build, not by the build |
| V1 is shown on the enabled lists: on the test-only provider and on the JDK provider | True | T-1 fails 18 cases: 12 through the helper, 4 on the JDK provider, 2 on the computed list directly |
| An old-version server is answered with `protocol_version`; under 2.8.0 that alert is the provider's own | True | The eight cases assert that alert and pass. That it is the provider's own follows from the probe. The injections do not show it directly, because those cases stop at the helper's check before any server starts. The plan-review gate measured it |
| The line numbers of the test traces have moved | True | The three edited test classes changed length |

The injections on 4.18.1 failed 18, 7, 8 and 17 of 59 cases (T-1 to T-4). I counted them in the case files; all are assertion failures.

**Optional precision, not a correction:** the JDK provider supports the two old versions but does not enable them by default. Only the test-only provider has them on.

## Answers to the six questions

### 1. Supply chain

**Gradle wrapper: sound, with one stated limit.**

- The pinned checksum equals the value recorded on 2026-11-21 from Gradle's download server and its checksum page, a month before the download. So the proof does **not** just compare the download with itself.
- `I1-dist-proof.txt` shows that the wrapper jar which did the download refuses a wrong checksum before unpacking. I hashed the start commit's jar: it is that jar (`497c8c2a…`).
- The committed jar's SHA-256 is `621008af…cdaf8`, the published value.
- Limit: the archive itself was not hashed a second time, because the wrapper deletes it. That the checksum was in place at the download rests on the developer's log.
- `gradlew`: the Windows block is byte-identical to the start commit. It sets two JVM options (the selector provider and an unusable socket folder), only under Cygwin or MSYS. Otherwise two comment lines changed.
- `gradlew.bat`: with CRLF line ends its hash equals the one logged for the generator's output.

**Verification file (my own parse of both versions).**

- The configuration block is identical: metadata verification on, two trusted patterns (sources and javadoc jars), no ignored keys. Signature verification is off, as it was before the story.
- 1,468 to 1,814 artifacts: 346 added, 0 removed, 0 altered. Every added entry has one well-formed SHA-256; there is no `also-trust`.
- All added groups fit the raised components or what the log traces to their POMs. The file does not record which repository served an artifact, so that cannot be read from it.
- I hashed the 346 files in the local Gradle cache: all match. This shows the file is faithful to the cache; it is **not** an independent check.

**What first-use trust gives.** It protects against a file changing later, on this machine or another. It does not protect against a file that was already bad at the first download, or against a malicious release by the real publisher. Comparing with the repository's published checksum closes part of the first gap; only signatures address who published a file.

**When adding a dependency, a maintainer should:** run the writer; review the added groups; compare each new checksum with the published one; never loosen the configuration; commit additions only.

**Repositories and the 429 episode.** The repository declarations are unchanged (Google and Maven Central). The log records two refused passes at I4, no third pass, and a later pass without forced refresh. It records no mirror, proxy or manual download, and no build file shows one.

**Release classpath, I0 against I14.** Changed: `androidx.hilt` 1.2.0 to 1.4.0 (two modules), Dagger/Hilt 2.59.2 to 2.60.1 (four), `kotlin-stdlib` and `kotlin-stdlib-common` 2.3.21 to 2.4.21. No library is new. The only other difference is how Gradle prints the project name.

### 2. Did the shipped app change?

Not in any way that matters for security.

| Difference | Reading |
|---|---|
| Merged and packaged manifests | Text-equal; the merged ones differ in line endings only. So permissions, exported components, `allowBackup`, `debuggable` and the network security setting are as before |
| Kept classes (seeds +9) | Nine method names on WorkManager base classes; no app class |
| Removed code (+12/-72) | Compiler helper classes and generated Hilt factories |
| APK entries | One licence file; two service entries renamed by R8 that stand for the same two coroutine services |

**Hilt's changed component form:** by the log, the component now creates its factories at start-up, with the same eight scoped providers. A factory is not the object it makes, so this alone creates no credential-holding object earlier. I relied on the log here, because the generated source is not in the evidence.

### 3. The TLS tests

| Property | Test cases | Shown to fail by |
|---|---|---|
| TLS 1.0 and 1.1 are switched off where a provider has them on | 4 refusals in Handshake; `createSocket_enabledProtocols_…` and `createSocket_legacyProtocols_…` in Hardening; 4 refusals and both `createSocket_…_appliesDefaultFactoryProtocolAndCipherHandling` in Pinned | T-1, T-2, T-3, T-4 on 4.18.1; each of the 12 by at least one |
| The same on a real provider that supports them | The JDK-provider class | T-1 (4 cases), T-4 (4), T-2 (1) |
| The enabled suites are exactly the allowed list | U-066's four `…_areExactlyTheAllowedList_…` cases | T-4 (default factory, both providers), T-3 (pinned, both providers) |
| A pruned suite is refused in a handshake | 4 cases in Handshake, 4 in Pinned | T-4 (Handshake), T-3 (the two pinned STARTTLS cases): the handshake then completed |
| Wrong pin and expired certificate refused | `handshake_certificateOtherThanEnrolled_isRejected`; `handshake_expiredEnrolledCertificate_isRejectedAsExpired`; the untrusted and expired chain cases in Handshake | Older provider only: U-063 (M-E4, M-E5, M-B and M-C series), U-064 (M-N1). See SR-7 |
| Host name and server name | The two `…_otherHost_rejectedByHostnameCheck` cases; the 14 SNI cases; the JDK-provider server-name cases | Host name: U-063 (M-B series). Server name: U-063 (M-A series); one JDK-provider case also under T-4 |

All 82 cases of these classes pass at I14.

**The patch, assertion by assertion.** The precondition "the provider has the old versions on" moved from the real provider to the helper's own socket. The server outcome became stricter: from "not OK" to exactly the alert `protocol_version`. No assertion about the app was removed or loosened.

**The helper.**

- It lies under `app/src/test` only and is used by three test classes. No `META-INF/services` file in the test tree registers it.
- The APK entry lists do not name classes, so they cannot prove its absence. The debug APK can: it is byte-identical at I6 (before the helper existed), I7 and I14.
- It is installed directly before a `try` whose `finally` removes it, so a failing assertion removes it too.
- Mistaken use is unlikely: the class says "TEST-ONLY", its constructor is private, and its sockets cannot connect.

**Key store and keys.** JKS is used only for an in-memory store, so its weaker format has no effect. The private keys in `TlsTestFixtures.java` are documented throw-away keys for `.test` names. I found no key store file and no other private key in the repository.

**Residual risk for real devices: Low.**

- On the Android 11 emulator the platform enabled TLS 1.0 to 1.3, and Gmail accepted TLS 1.0 and 1.1 (BUG-019, 2026-11-20). So the floor does real work on such phones.
- The code that applies it has no Android-version branch and is tested against two providers that support the old versions. The cipher list is a second barrier.
- Still missing: nobody has read the enabled lists of the app's own sockets on a device since the floor was added.

**H-14 should instead say:**

1. Use the Android 11 emulator, which matches the owner's phones better; API 24 is an extra.
2. Create sockets with **both** factories, for implicit TLS and STARTTLS, and read the enabled protocols: exactly TLS 1.2 and 1.3, while a platform-default socket shows all four. This is the direct proof of the floor.
3. Keep the refused TLS 1.1 handshake with its control as a second, end-to-end check of floor and cipher list together.

### 4. CI workflow

- Triggers are `push` and `pull_request` on `master`, not `pull_request_target`. No secret is referenced, so a fork's pull request has none to steal.
- The `sdkmanager` step installs one fixed package and accepts no licence automatically.
- Pinning, permissions and caches: SR-3 and SR-4. The hosted run has not happened.

### 5. Secrets and personal data

I searched every added line of the 617 changed files for e-mail addresses, user-profile paths, the user name, private-key headers, common token formats, password assignments and host-name attributes. The only hit was the environment-variable name `COMPUTERNAME` in the scan tool. A control text with an address, a path and a password was found. I also read the probe output, JUnit totals, dependency reports and gate excerpts: clean.

### 6. Test libraries

- Mockito's agent attaches to the test JVM only; Mockito is not on the release classpath. The handed-over item concerns future JDKs, not security.
- GreenMail, its mail and activation libraries, Conscrypt and BouncyCastle are absent from `I14-deps-releaseRuntime.txt`. They are test scope only.

### Security Checklist

- [x] Input validation: no app code changed
- [x] Path traversal prevention: no app code changed
- [x] Authentication/authorization: no app code changed; TLS trust, pin and host-name tests pass
- [x] Data exposure: none found in the added lines
- [x] Error handling (no information leakage): no app code changed
- [ ] Dependencies free of known critical vulnerabilities: not checked against a live advisory database

### Runtime Claims Verified

- [x] The inventory in the log was read; it declares "None" (nothing was run on a device)
- [x] The security-relevant runtime criteria (AC-12, the TLS tests) have run evidence: the gates, the probe and six injections, each with design and result
- [x] No escape-hatch entry is used
- [x] No probe wrote outside the repository's own tree, as far as the log shows
- Disclosed as **not verified**: the app's sockets on a device, a completed TLS 1.0 or 1.1 handshake, a cold-cache build, the hosted CI

## What I checked and how

- Read in full: the diffs of the wrapper files, build files, workflow and TLS tests; the helper; both socket factories. CR-014, the plan, the plan review and the log I read in the parts this review needs.
- The default factory is not in the folder the brief names. It is `k9mail-vendored/src/main/java/com/fsck/k9/mail/ssl/DefaultTrustedSocketFactory.java`; the pinned one is `app/src/main/java/com/zegoggles/smssync/mail/PinnedCertificateSocketFactory.java`.
- My own scripts, run outside the repository: the verification-file comparison, the cache hashes, the wrapper hashes, the comparison of the four exact-list tests, the injection counts, the probe comparison and the secrets search.
- While I worked, another session added one documents-only commit (`abddef52`) and has uncommitted edits in `plan.md` (Amendment A10). Neither is part of this review.

## What I did not check

- Without the network: published checksums of the 346 entries, current advisories, the actions' tags, and Gradle's published values beyond the repository's own record of them.
- No build, test or device run; every test result is taken from the evidence.
- `app/build` was not read, so the APKs and the generated Hilt code were not inspected directly.
- The two commits still to come.

**For the delta check:** the comment commit must change comments only. I14b must add exactly the two `guava-parent` files, no code artifact, and change no existing entry.

## Phase Completion Report
---
story_id: "U-071"
phase: "review/security-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-071/review-security.md"
story_status: "in-progress"
current_build_phase: "review"
blockers: 0
warnings: 7
errors: []
notes: "PASS WITH FINDINGS: 2 Medium (346 added checksums not compared with published values; device check H-14 cannot show the TLS floor), 5 Low, 4 Informational. CR-014's applier check is confirmed without correction; a delta check is due for the two commits still to come."
---

## Delta check, 2026-12-23: commits `1093dc21`, `b83a2ba8` and the checksum comparison

**Verdict unchanged: PASS WITH FINDINGS** (`PASS` for the pipeline). Nothing Critical, High or Medium is open.

- **SR-1 is resolved, with a stated limit.**
- **SR-2 is resolved as to the wording.** The device check itself has not been run; what remains is Low.
- Both commits do what they say. The verification file gained two metadata entries, and the other commit changes comments only.
- Four new Informational findings (SD-1 to SD-4). None blocks the close.

### New findings

| Id | Severity | Place | Finding | Recommended action and owner |
|----|----------|-------|---------|------------------------------|
| SD-1 | Informational | `evidence/I14b-published-checksums.txt` | The record gives only `equal` per entry, not the published values, and the script that fetched them is not committed. Nobody can re-check the network half from the repository. Also, "39 minutes after the complete pass ended" fits neither time given: the pass ended at 15:16:51Z, and the queries ran from 15:50:33Z to 15:57:20Z, about 34 to 40 minutes later | **Orchestrator:** correct the figure when the file is next touched; next time, record the published values |
| SD-2 | Informational | `plan.md`, H-14, "no server for the first check" | The STARTTLS socket is layered over a plain socket. As far as I know, Android's provider refuses a plain socket that is not connected, so that half needs a plain listener on the device itself. The unit tests use one. No TLS server is needed | **Whoever builds the check:** use a loopback listener |
| SD-3 | Informational | BUG-039, item 6 (SR-4) | Adding the verification file to the cache key does not close SR-4 alone. The prefix `restore-keys` would still restore an older cache, and an unpacked Gradle distribution is still not checked again | **Item of the first pull request:** also drop `restore-keys`, or do not cache the unpacked distribution |
| SD-4 | Informational | SR-9 | The check against a live advisory database has no home: it is in none of BUG-037, BUG-038, BUG-039, U-087 and U-073 | **Orchestrator:** add it to BUG-039 or U-073 |

### The checksum comparison (SR-1)

**What I checked myself, offline:**

- The record lists exactly the entries added since `2893e6a0`: 348 rows, 348 different entries, the same set as in the file at `b83a2ba8`.
- The totals are right: 136 and 108 on Maven Central, 104 on Google's repository. The groups fit the repositories.
- All 348 pinned SHA-256 values equal the SHA-256 of the files in the local Gradle cache.
- The other path for `guava-33.7.2-android.jar` is the one that the component's own module metadata names.

**What I could not check:** the published values. That they are equal rests on the orchestrator's record.

**Is the method sound? Yes, for what it claims.** The published value is a second statement about each file, fetched separately from the file.

| Question | Answer |
|---|---|
| A damaged download, or a file changed in this machine's cache | Excluded for all 348, if the record is right |
| A file substituted on the network at download time | Excluded, unless the attacker also controlled the later checksum requests. Both came from the same hosts to the same machine, so this is not a fully separate path |
| A compromised repository, or a malicious release by the real publisher | **Not excluded.** The file and its checksum would be changed together. Only signatures or a separate source could help, and signature checking is off, as before this story |

**SHA-1 for 108 files.** They include 50 code files, among them five on the app's release classpath: `dagger`, `dagger-lint-aar`, `hilt-android`, `hilt-core` and `kotlin-stdlib`.

- To hide a substitution, an attacker would need a different file with the same SHA-1 as the genuine one (a second preimage). No practical way to do that is publicly known.
- The known SHA-1 attacks produce two files with the same value, but the attacker must prepare both. That needs influence over the publisher's genuine file, which this comparison cannot exclude anyway.
- **The build does not rely on SHA-1.** It pins the SHA-256 of the local file, so every later build must match that exact file.
- For 7 of the 50 code files, `kotlin-stdlib` among them, the component's module metadata also names a SHA-256, and it equals the pinned one. That metadata comes from the same repository, so it adds only a little.

**The deviation is stated openly.** The comparison came after the entries were added, so the build ran these files before they were compared. With 348 of 348 equal, that had no consequence.

**For the owner, in plain words:** Every file this update added to the build is the same file its public repository offers, by the repository's own published checksum. This does not protect against a repository or a publisher that has itself been compromised.

### `b83a2ba8`, the complete verification pass

- **My own comparison of the parsed files:** against `2893e6a0`, 348 added, 0 removed, 0 altered; against `d39a5592`, 2 added, 0 removed, 0 altered. The configuration block is identical in all three versions: metadata checking on, signature checking off, the same two trusted patterns.
- **The two entries are metadata only:** `guava-parent-33.6.0-jre.pom` and `guava-parent-33.7.2-jre.pom`, the two files expected. The log's origin (the parents of `guava` 33.6.0-jre and 33.7.2-jre, from I4 and I7) agrees with `I14-cold-meta.txt`, where the gap count goes from 2 to 0.
- **The command weakened nothing beyond the writer pass itself.** It has no option that relaxes verification, and none is set in the project's Gradle files or in the user-wide Gradle settings on this machine.
- **What such a pass trusts:** in writer mode Gradle records what it receives instead of refusing what it does not know, and it runs the plugins meanwhile. The protection comes afterwards, from the proof that nothing old changed and from the checksum comparison. Both hold.
- **Enforcement afterwards:** the plan's commands for the short run and for the full gate carry neither the writer option nor the forced refresh, and both succeeded. The gate started from `clean`: 881 tests, 0 failures, 2 skipped.
- **Still not shown:** a build on an empty cache. The log says so.

### `1093dc21`, comments only

- I read the whole diff of the seven files. Every changed line is a comment or a trailing comment, and both `minimum` values are the same. The recorded debug APK hash equals I14's.
- **The TLS comments are correct.** They now say that the check on the enabled lists notices a removed floor and the handshake does not, that the alert is the provider's own under Conscrypt 2.8.0, and that the helper is briefly the JVM's first provider.
- The helper's comment now says that its last check must not be dropped, and why. That settles SR-6.

**H-14 as reworded says what I meant.** It reads the enabled protocols on sockets from both factories, in both shapes, on Android 11, and it does not count without the platform-default control in the same run. This can show the floor: with the floor removed, the default lists on that Android version would contain TLS 1.0 and 1.1. It shows an emulator, not the owner's phone. The log's short form and BUG-039, item 8, agree with the plan. The one correction is SD-2.

### CR-014

**My confirmed paragraph stands unchanged.** Neither commit changes a code line of the tests, a library version or an injection result. The four exact-list tests are untouched. Only the line numbers in the test files moved again, which the text already allows for.

### Status of SR-1 to SR-11

| Id | Status now | Home |
|----|------------|------|
| SR-1 | **Resolved, with the limit above** | Done: `I14b-published-checksums.txt` |
| SR-2 | Wording resolved. The check has not been run: open, now Low | BUG-039, item 8 (proposed: U-073 or the library swap). U-073's file does not name it yet; that is planned for the close-out |
| SR-3 | Open, Low | BUG-039, item 6; needs the owner's first pull request |
| SR-4 | Open, Low | BUG-039, item 6, with SD-3 |
| SR-5 | Open, Low. The log's reason is corrected | BUG-039, item 6 |
| SR-6 | **Resolved** by `1093dc21` | None needed |
| SR-7 | Open, Low | BUG-039, item 7 |
| SR-8 | Accepted as recorded; no action asked | Story notes and design D5 |
| SR-9 | Open, Informational | **None** (SD-4) |
| SR-10 | **Resolved** by `b83a2ba8` | None needed |
| SR-11 | **Resolved:** QA found the commit id in the release APK and got the same hash from two builds of one commit | `qa-results.md` |

SR-9 is the only open finding without a home. The lost fast-init form of the Hilt component, which I noted without a number, is in BUG-037 and story U-087.

**Classification of what stays open:** SR-2, SR-3, SR-4, SR-5 and SR-7 — Classification: defer-justified — each needs a device, a hosted run, a Linux file or test runs.

### Not checked in the delta

Nothing was built or run, and no network or device was used. Gate results and APK hashes are the recorded ones. The launch check (IC-4), QA's delta and the close are the orchestrator's and are not counted here.

## Phase Completion Report

(Delta check; replaces the report above.)

---
story_id: "U-071"
phase: "review/security-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-071/review-security.md"
story_status: "in-progress"
current_build_phase: "review"
blockers: 0
warnings: 5
errors: []
notes: "Delta check of 1093dc21, b83a2ba8 and f7ed4df6: verdict unchanged. SR-1 resolved with a stated limit; SR-2's wording resolved, its device check not yet run. Five Low findings stay open, all with a home in BUG-039; SR-9 (Informational) has none."
---
