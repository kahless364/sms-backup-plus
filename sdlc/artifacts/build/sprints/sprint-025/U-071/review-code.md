---
artifact_type: review-code
story_id: "U-071"
verdict: "PASS"
agent: "Code Reviewer"
timestamp: "2026-12-23T15:25:13Z"
blockers: 0
warnings: 3
---

# Code Review: U-071

Scope: the story's seventeen commits on start commit `2893e6a0`: `133f4eea`, `7e4c3e8c`, `077f03d5`, `98611c40`, `b825ef9f`, `80b55ec5`, `b5bfe97d`, `fb0ab950`, `e4fe1917`, `4d1fa222`, `de7b261b`, `9c5eb2db`, `98ccb6cb`, `93413222` and `d39a5592` (first review), and `1093dc21` and `b83a2ba8` (delta check at the end). The text between here and the delta section is the first review as written; `warnings` in the front matter counts what is open after the delta.

## Verdict: PASS WITH FINDINGS

Nothing Critical or High is open. Two findings are Medium, five Low, five Informational.

The version raises are clean, no gate was loosened, and the one test change kept its assertions and can still fail. Two points need an owner:

- **Hosted CI will stop at dependency verification, before lint, even after I14b** (R-1). U-071's hand-over H-6 says otherwise.
- **The changed form of Hilt's generated component has a traceable cause** (R-2). The log and plan call it "not established".

| Aspect | Status |
|--------|--------|
| Contract compliance | No file under `app/src/main` or `k9mail-vendored` changed (`git diff --stat` empty). CNTR-MODERNIZATION-001 tests still detect a removed floor |
| Test coverage | 881 tests, 0 failures, 2 skipped at every gate; 18 floors unchanged and met |
| Code quality | Good; findings are mostly comments that became untrue |

## Findings

| Id | Severity | File:line | Finding | Why it matters | Suggested fix or owner |
|----|----------|-----------|---------|----------------|------------------------|
| R-1 | Medium | `gradle/verification-metadata.xml:1347-1354`; `.github/workflows/ci.yml:13`; `implementation-log.md`, H-6 | The only `aapt2` 9.5.2 code artifact on file is `aapt2-9.5.2-16666295-windows.jar`. The runner is `ubuntu-22.04`, where the Android plugin resolves the `-linux` jar | The first hosted run stops at verification. I14b runs on Windows, so it cannot add the entry. H-6 and the story's A9 note say the only expected failure is `lint` (plus the two `guava-parent` files until I14b). The gap is older than this story: 8.7.3 and 9.0.1 also have Windows entries only | Correct H-6 with I14b. Record 52 (ruling 159) already lists the gap as probable for U-072; before a pull request is opened, let Gradle's writer record the Linux file, for example by one writer pass on Linux |
| R-2 | Medium | `app/build.gradle:190` | The eager `tasks.withType(JavaCompile) { ... }` very probably makes Hilt 2.60.1 lose its `dagger.fastInit` default for `hiltJavaCompile*`. Details below | The app silently runs without the mode Hilt's own source calls "the best mode for Hilt"; the start-up effect is unmeasured. The same ordering can drop other options in later versions | Own small change: use `.configureEach`, then check that `SwitchingProvider` is back. It changes the release code, so it needs the R8 comparison; U-073 is a natural owner. Until then record the cause in R27 and H-12 |
| R-3 | Low | `DefaultTrustedSocketFactoryHandshakeTest.java:320-322`; `PinnedCertificateSocketFactoryCreateSocketTest.java:274` | Both comments say that with the floor removed "the same handshake completes". Since I7a it cannot: `startSelecting` sends one ServerHello and never finishes a handshake | A reader takes the refusal as proof of the app's part. That proof is now the helper's check, not the handshake | Reword: with the floor removed, the helper's check fails. Orchestrator to decide whether this joins the planned comment commit |
| R-4 | Low | `PinnedCertificateSocketFactoryCreateSocketTest.java:124`; `DefaultTrustedSocketFactoryHandshakeTest.java:127` | "Global state. None is changed" and "The only JVM-wide state this class touches is ..." are untrue: both classes now install a security provider JVM-wide for a moment, through the helper | Someone chasing cross-test interference will rule these classes out | Name `OldVersionTestTlsProvider` in both paragraphs; same owner as R-3 |
| R-5 | Low | `DefaultTrustedSocketFactoryJdkProviderTest.java:53-54` | "TLS 1.0 and 1.1 are enabled by the provider itself", said of Conscrypt, is false under 2.8.0 | It is one of the three stated reasons for the class. The sweep found only the version at `:60` in this file, not this premise | Date the sentence; the class is still needed. Same owner as R-3 |
| R-6 | Low | `app/build.gradle:470-471`, `:478`, `:523-527`, `:534` | The known notes on the unit-test manifest and "zero headroom" are false since I3. I agree with ruling 158 | `receiver` has 11 spare lines, `compat` has 4 | The planned comment commit. One more to consider there: `:494` "only a single provider line is covered" (now 3 of 29, already 2 at the start) |
| R-7 | Low | `build.gradle:35`; `app/build.gradle:20`, `:44`, `:55`, `:67`, `:68`; `k9mail-vendored/build.gradle` (`namespace`, `abortOnError`) | Eight Groovy space assignments are deprecated and "scheduled to be removed in Gradle 10" | The build will not configure on Gradle 10. This is the only deprecation in the final gate that breaks the build scripts at the next major version | Mechanical `=` edit in a later story; no owner is named today |
| R-8 | Info | `app/build.gradle:166` | `auto-service` is a test annotation processor, but `@AutoService` occurs in no source | An unused dependency was raised and must be verified each time | Remove it in a later story |
| R-9 | Info | `implementation-log.md`, I4 and I12 entries | Two diagnoses have no committed evidence: the `SwitchingProvider` counts (18 to 0) and the reading of JaCoCo's `Analyzer` | A later reader cannot check them. The conclusions that decide the criteria are supported | Note the limit, or add a short extract with I14b |
| R-10 | Info | `OldVersionTestTlsProvider.java:77-101`; `LoopbackTlsTestServer.java:164-194` | The `fail(...)` branch of the eight refusal tests is now unreachable; and the helper's last check (`:96`) is the only one that notices a removed floor on 4.18.1 | Neither is a defect: the helper check runs first and can fail. `:96` looks redundant but must stay; its Javadoc explains why | None |
| R-11 | Info | `evidence/tools/cold_meta.py`; `I12-cold-meta.txt` | The tool reads POM relations only. 282 POMs were not in the cache, and it cannot see OS-specific jars (R-1) | "Exactly two entries" is a forecast. More metadata entries for older components would not be suspicious in themselves | Judge I14b's additions by origin, not by count |
| R-12 | Info | `gradle.properties:20`; `ci.yml:17-41` | Also unproven on a hosted runner: the Windows-only selector flag in `org.gradle.jvmargs` with the full Android build, the three action majors, and the `sdkmanager` step | Local parity cannot show these; the log says so | IC-6 |

Classification of the non-blocking findings (`review-finding-classification.md`):

- R-1 — Classification: defer-justified — the Linux checksum needs a resolution on Linux and cannot be settled by reading the diff.
- R-2 — Classification: defer-justified — the fix changes generated release code and must be proven by a build.
- R-3 — Classification: defer-justified — a semantic comment correction, outside the closed allowlist.
- R-4 — Classification: defer-justified — a semantic comment correction, outside the closed allowlist.
- R-5 — Classification: defer-justified — a semantic comment correction, outside the closed allowlist.
- R-6 — Classification: defer-justified — already ruled (158) and planned as its own commit.
- R-7 — Classification: defer-justified — nothing breaks before Gradle 10, and the edit needs a build.
- R-8 — Classification: defer-justified — removing a dependency needs a build.
- R-9 — Classification: defer-justified — no criterion rests on the two diagnoses.
- R-10 — Classification: defer-justified — no change is needed.
- R-11 — Classification: defer-justified — applies to how I14b is judged.
- R-12 — Classification: defer-justified — only a hosted run can show it.

## R-2 in detail: why Hilt's component left its `fastInit` form

I read the plugin's published source (2.60.1) and its classes (2.59.2) in the local Gradle cache.

**Established**

1. Plugin 2.59.2 adds the literal `-Adagger.fastInit=enabled` to the `hiltJavaCompile<Variant>` task itself. In 2.60.1 that line is gone.
2. In 2.60.1 the option reaches the task only as a `HiltCommandLineArgumentProvider`, copied from the variant's provider list when the task is configured (`HiltGradlePlugin.kt:335-339`).
3. The plugin registers that task in `configureAggregatingTask()`, and adds the provider in `configureProcessorFlags()`, which is called after it (`:107-108`).
4. `app/build.gradle:190` uses `withType(JavaCompile) { }`, which is eager: it configures every such task at registration.

**Inferred:** the task is configured before the provider is in the list, so it never receives the option. This fits the observation (form lost at I4, debug and release alike). It was not run. The plan's A6 note says both versions pass the option "by the same filter"; it missed the literal in point 1.

Setting `dagger.hilt.fastInit` as a project property would probably not help, because it controls the same provider.

## What I checked, point by point

**1. Build files and wrapper.**
- Every changed line in both build files is a version line or a comment. The `app/build.gradle` hunks end at `:212` and resume at `:592`, so no JaCoCo class root, floor, lint, R8 or test option changed. No `@Ignore`, `Assume`, suppression or disabled check was added.
- The five Hilt lines agree, `kotlin-stdlib` equals the plugin, and both `androidx.hilt` lines agree.
- `build.gradle:12-13` is still true: the 9.5.2 POM names Kotlin plugin 2.2.10.
- The `gradlew` block (`:117-127`) hashes to `45364f3d...ea760` at both commits, sits after the `uname` case, and the mode is 100755.
- The committed wrapper jar hashes to `621008af...cdaf8`, and the properties pin `971fcd71...c76b`. Both equal the published values in the research supplement.
- The distribution proof is sound for what it claims: the jar refuses a wrong checksum before unpacking. It does not re-hash the archive, and the log says so.
- Other warnings: Mockito's self-attach (H-15), Conscrypt's native access and Java 8 source level in `k9mail-vendored` are notices about future JDKs. None matters on JDK 25.

**2. Verification metadata.** I compared the two versions with my own script.
- Configuration block identical; 1,468 to 1,814 artifacts; 346 added, none removed or altered.
- All additions are SHA-256, 64 characters, origin "Generated by Gradle"; no `-SNAPSHOT`, no artifact with two checksums, no `also-trust`.
- Every one of the 83 external modules on the release classpath and 133 on the test classpath has an entry.
- `guava-33.7.2-android.jar` under version `33.7.2-jre` looks odd but follows the existing 33.4.8 entry (Guava's own variant metadata).
- The groups match the raises. The Jackson entries are POM-only, through GreenMail's parent.
- The writer method can record metadata that no later build needs; that is harmless. The account of the cold-cache gaps is consistent across I4 to I12: three gaps at I7, one closed at I10, two left. It is incomplete for Linux (R-1).

**3. I7a, assertion by assertion.**
- Removed: the precondition that the real provider enables TLS 1.0 and 1.1 (three uses). It is replaced by the same precondition on the test provider, checked on the spot.
- Tightened: the server outcome in eight refusals, from "not OK" to exactly "alert 70".
- Unchanged: the no-certificate-rejection check, the floor, parity and order checks on the real provider, and the four exact-list tests.
- Lost, and disclosed (ruling 148, H-14): a control in which a permissive client really completes TLS 1.1.
- The helper is correct. The factory class is initialised before the provider is installed; removal is in `finally`; nothing between insertion and `try` can throw. Forks are separate JVMs and tests in one JVM run in sequence, so the window is only visible to a background thread that opens TLS at that moment. A leftover provider would fail the helper's own preconditions.
- Its 296 lines are mostly mandatory overrides. A stand-in socket would not cover the whole `createSocket`, so I see no simpler form with the same reach.
- JKS is acceptable: the store is in memory, holds throwaway keys and is never written. The comment gives the reason.
- Injections: I recounted all six case files. They give 10, 18, 18, 7, 8 and 17 failures of 59, all assertions, with the names the log lists. Each of the 12 changed cases fails under at least one injection.
- Honesty about the alert: the Handshake class says "the refusal alone could be the provider's". The Pinned class does not say it as plainly, and R-3 contradicts it. The test names still say `serverLimitedTo...`; they were kept for the case count, and the class comments explain the new server.

**4. CI workflow.** Only the four `uses:` lines and two comments changed; major-tag pins, triggers, commands and cache keys are the same. Lint is not the only expected failure: see R-1 and R-12.

**5. Five claims against the committed evidence.**

| Claim | Result |
|-------|--------|
| R8 output equal across increments | Supported. `r8` files equal for I1/I2, I8/I9 and I12/I14; seeds, usage and rules equal for I12/I14. Against I0: exactly the nine WorkManager lines of ruling 130 |
| Release classpath unchanged but for named artifacts | Supported. Eight modules differ (two `androidx.hilt`, four Dagger/Hilt, two `kotlin-stdlib`), plus Gradle's quoting of the project line |
| Coverage per package | Supported. I14 equals I12; against I0 no total changed and no class covers less |
| Class inventory (rulings 140, 154) | Supported. 432 to 452 classes, 331 with counters at both ends, none of the 20 new ones has a counter |
| Injections and the six mutations | Supported. Failing sets recounted; each mutation fails the named tests |

**6. Comments.** R-3 to R-6. The comments changed by `d39a5592` are true as far as the build files, the evidence and the research show.

**7. What the next story inherits.** R-1, R-2, R-7 and R-8, and in addition:
- `activity` coverage moves between 188 and 198 lines because ten lines of `MainViewModel` run or not depending on timing. The floor is far away (97 spare lines), but a strict comparison will keep tripping; a test that waits for the collector would end it.
- The 20 extra classes in the report are compiler-generated and empty. A later inventory should start from I12.

## Runtime claims

The log declares none beyond executed test runs, and the story's device criteria (IC-4 to IC-6) are kept open and not claimed. No escape hatch is used. No probe left a file in the tree, and the evidence shows no write to a sibling repository.

## What I did not check

- Nothing was built, tested or run on a device, and no network was used. Test, coverage and R8 results are the developer's recorded ones.
- Checksums were compared with the committed research, not with the vendors.
- The added checksums were not compared with independent copies of the files.
- The plan was read in part: its outline, the `fastInit` and hand-over passages, and the uncommitted A10 draft. The amendments were read mainly through the story's notes.
- Vendor statements in comments were checked against the research files only.
- The cause in R-2 was not confirmed by a build.

## Delta check, 2026-12-23: commits `1093dc21` and `b83a2ba8`

**Verdict unchanged: PASS WITH FINDINGS.** Both commits do what they say. R-3 to R-6 are resolved. Two new findings, both Informational.

### New findings

| Id | Severity | File:line | Finding | Why it matters | Suggested fix or owner |
|----|----------|-----------|---------|----------------|------------------------|
| D-1 | Info | `evidence/tools/comments_only.py:3-6` | The tool can pass some code changes. I ran its `strip` function on small samples. It missed: a blank line or trailing space inside a Java text block; a Unicode newline escape that ends a `//` comment; a changed URL on a later line of a Groovy triple-quoted string; a changed Groovy slashy string containing `//`. It also checks only the files it is given | None of this occurs here: the seven files hold no triple quote, no Unicode escape and no slashy string, and my own scanner agrees. It matters if the tool is reused, for example for BUG-038 | State the limits in the tool, or use it only with a check that these forms are absent |
| D-2 | Info | `implementation-log.md`, I14b entry, "Lint" | The log says the final pass's lint ids and counts equal I12's and calls them "the last figures of the story". The committed I14b evidence shows only that `:app:lintDebug` failed; the 33 errors and the ids are not in it | The last lint figures a reader can check are those of I12 and I13. Lint is recorded, not gated, and U-072 replaces the baseline | None needed; U-072 should start from `I13-lint-ids.txt` |

- D-1 — Classification: defer-justified — no effect on these commits; concerns later reuse of an evidence tool.
- D-2 — Classification: defer-justified — lint is not gated and checkable figures exist at I13.

### `1093dc21`, comments only

- **No code changed.** I read the full diff: every changed line is a comment or a trailing comment. My own character scanner, written separately from the tool, finds the same code on both sides of all seven files. Both `minimum` values are unchanged.
- Nothing under `app/src/main`, `k9mail-vendored`, `build.gradle`, `gradle/` or `.github/` changed.
- **The new texts are true.**
  - The coverage notes match `I0-coverage.txt`, `I3-compare.txt` and `I14-coverage.txt`, and mark the manifest as an inferred reason.
  - The statement that the helper's last check is the only one to notice a removed floor under Conscrypt 2.8.0 matches injection T-1 at I7.
  - The notes on the test server, the provider and the global state match the code.
- **Gate:** 881 tests, 0 failures, 2 skipped. Case list, coverage and class lines equal I14's by my comparison. The recorded debug APK hash is I14's.

**Correction to my R-3.** I wrote that the handshake could not complete "since I7a". With the floor removed it had already stopped completing at U-066, whose cipher list has no suite for TLS 1.1; `T-1-before` shows it. The corrected comments are right.

### `b83a2ba8`, the complete verification pass

- **Exactly two entries were added**, `guava-parent-33.6.0-jre.pom` and `guava-parent-33.7.2-jre.pom`. By my own comparison nothing was removed or altered, and the configuration block and trust entries are the same, against both the previous commit and `2893e6a0` (348 added, 0 removed).
- **The stated origin is right.** The cached POMs of `guava` 33.6.0-jre and 33.7.2-jre each name that `guava-parent` version as `<parent>`. Both checksums equal the cached files. That is not a comparison with published values (H-21).
- **Gate on the final file:** supported. 881 tests, 0 failures, 2 skipped; cases, coverage and the 452 class lines equal I14's; the recorded debug APK hash is the same.
- **Step h:** supported. 31 Kotlin warnings, the same lines as I12's in another order; none names `coroutineContext`.
- The log's limits are stated correctly: no build on an empty cache, 282 POMs unread, no Linux `aapt2`.

### Hand-overs and dated corrections in the log

They state my findings correctly and do not overclaim. R-2 reads "likely cause, named by the code review and not confirmed by a build", and the log says the extract shows only the first half. R-1, R-7 and R-8 match H-6, H-18 and H-19. The corrected H-14 is also right: a refused TLS 1.1 handshake alone would not show the floor.

### Status of the first review's findings

| Id | Status | Home |
|----|--------|------|
| R-1 | Hand-over corrected; the Linux entry is still missing | BUG-039 item 6 |
| R-2 | Open | BUG-037, story U-087 |
| R-3, R-4, R-5 | Resolved by `1093dc21` | |
| R-6 | Resolved; the `di` note, untrue before this story, remains | BUG-038 item 11 |
| R-7 | Open | BUG-039 item 1 |
| R-8 | Open | BUG-039 item 2 |
| R-9 | Resolved: `I14-fix-extracts.txt` holds both extracts | |
| R-10 | Closed: the Javadoc now says why the check must stay | |
| R-11 | Closed: the additions were judged by origin; a cold-cache build is still unproven | BUG-039 item 6 |
| R-12 | Open | BUG-039 item 6 |
| `activity` coverage (section 7) | Open | BUG-039 item 4 |

No open finding is without a home. Two homes have no story yet: BUG-039 proposes U-073 for items 1 and 2, and says itself that U-073's AC-22 does not allow those edits. U-087 states R-2 correctly: it diagnoses first, changes one line, and stops if the inference is wrong.

### Not checked in the delta

Nothing was built or run, and no network was used. APK hashes and gate results are the recorded ones. The orchestrator's open steps (H-21, IC-4, the close) are not counted here.
