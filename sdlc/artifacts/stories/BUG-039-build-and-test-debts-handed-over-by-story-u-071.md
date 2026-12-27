---
type: bug
status: ready
artifact_type: bug
severity: low
priority: medium
complexity: medium
parallel_eligible: true
iteration: 1
requirements:
  - REQ-MODERNIZATION-015
design_docs: []
integration_contracts: []
dependencies: []
related_items:
  - U-071
  - U-072
  - U-073
  - BUG-037
  - BUG-038
  - CNTR-MODERNIZATION-001
platforms: []
tags:
  - build
  - tests
  - coverage
  - ci
  - tls
  - review-findings
id: BUG-039
title: Build and test debts handed over by story U-071
domain: build
origin: code-review
updated_at: '2026-12-23T09:39:17.799Z'
---

# BUG-039: Build and test debts handed over by story U-071

## Description

Story U-071 (the toolchain raise) passed its code review, security review and QA with findings and handed over debts that were recorded only in its own files (`qa-results.md`, Q-2). They are collected here. None is a known fault of the app. Line numbers are those of HEAD. Each item says what is established, what is inferred and what is not verified.

### Item 1: eight Groovy assignments of the form `name value` stop working in Gradle 10

- **Place:** `build.gradle:35` (`maven { url … }`); `app/build.gradle:20` (`namespace`), `:44` (`buildConfig`), `:55` (`signingConfig`), `:67` (`warningsAsErrors`), `:68` (`baseline`); `k9mail-vendored/build.gradle:51` (`namespace`), `:91` (`abortOnError`).
- **What is wrong:** Gradle reports them as deprecated and "scheduled to be removed in Gradle 10"; they need `name = value`.
- **Why it matters:** the build will not configure on Gradle 10. It is the only deprecation in the final gate that breaks the build scripts at that version (plan H-18; `review-code.md`, R-7). Established by the gate log (QA counted eight); not tried on Gradle 10.
- **Done when:** a gate run with `--warning-mode all` prints none of the eight.
- **Proposed owner:** the story that raises Gradle to 10, or U-073 if it edits these files anyway.

### Item 2: `auto-service` is a test annotation processor that no source uses

- **Place:** `app/build.gradle:166` (`testAnnotationProcessor 'com.google.auto.service:auto-service:1.1.1'`).
- **What is wrong:** `@AutoService` occurs in no source (`git grep` at HEAD outside `sdlc/`: no hit).
- **Why it matters:** an unused dependency has to be raised and verified each time (`review-code.md`, R-8).
- **Done when:** the line is removed and the full gate passes with the same case list. Its entries in the verification file may stay.
- **Proposed owner:** U-073 (plan H-19).

### Item 3: coverage of five lines in `CredentialMigrationGate.java` changes between runs of the same tree

- **Place:** `app/src/main/java/com/zegoggles/smssync/preferences/CredentialMigrationGate.java:157`, `:164`, `:165`, `:172`, `:173`: what runs after a caller has found the gate not yet open. Its test is `app/src/test/java/com/zegoggles/smssync/preferences/CredentialMigrationGateTest.java`.
- **What is wrong (established):** two runs of the same tree covered 443 and 448 of 547 lines in the `preferences` package (`qa-results.md`, Q-1).
- **Cause (inferred, not proven):** thread timing in the test: a consumer thread sometimes reaches the gate after it has been opened.
- **Why it matters:** a comparison of coverage between two runs reports a fall that is no change. Ruling 164 accepts exactly these five lines for U-071's complete pass only. The floor is far away (0.65; 0.8099 in the lower run).
- **Done when:** the cause is established and the test covers the five lines in every run, or the reason why it cannot is recorded. QA's suggestion: a test that waits for the consumer to be inside the gate.
- **Proposed owner:** no source names one. Suggested: U-073.

### Item 4: the `activity` package's coverage alternates between 188 and 198 lines

- **Place:** ten lines of `app/src/main/java/com/zegoggles/smssync/activity/MainViewModel.kt` (`:203-206`, `:209`, `:213`, `:246`, `:255`, `:256`, `:266`), with its collector `MainViewModel$observeBackupWork$1$1`.
- **What the evidence shows (established):** of 1,008 lines, I0 to I3 cover 198; I4 188; I5 198; I6 196; I7 188; I7a to I9 198; I10 197; I11 to the commit "I14 fix" 198 (`evidence/I*-jacoco-packages.txt`). The lines that differ are among the ten named (implementation log, I4, I5, I6, I7, I10, I11 entries). Totals never change.
- **Cause (inferred, not proven):** timing: whether the collector runs before the test ends (`review-code.md`, section 7).
- **Why it matters:** every strict comparison trips on it, and U-071 needed two rulings: 131 (up to ten lines in this package are noise) and 142 (but never more than ten below the baseline). The floor is far away (0.10; 97 spare lines at 198).
- **Done when:** a test waits for the collector and the ten lines are covered in every run, or the reason why that cannot be done is recorded.
- **Proposed owner:** no source names one. Suggested: with item 3.

### Item 5: the test helper `WorkerLogsKt` moved from 7 to 5 covered branches of 8

- **Place:** `app/src/test/java/com/zegoggles/smssync/service/WorkerLogs.kt:15`.
- **What is observed (established):** every report from I0 to I11 reads 7 of 8 branches; at the JaCoCo increment (I12) it reads 5 of 8, instructions 31 of 35 instead of 33. Lines stay 3 of 3 (implementation log, I12 entries).
- **Cause (inferred, not tested):** timing, not JaCoCo: the two lost branches are the "true" side of the `startsWith` filter, which runs only if the credential migration's background thread writes its warning inside a test's window. No further run was made to see whether 7 comes back.
- **Why it matters:** little: no row or floor reads branches. It is the same kind of timing dependence as items 3 and 4, from the same background migration as item 3 (the last point is inferred).
- **Done when:** the cause is confirmed by runs, or a test makes the filter's both sides run every time.
- **Proposed owner:** no source names one. Suggested: with item 3.

### Item 6: hosted CI, for the item that opens the first pull request

No pull request has been opened, by the product owner's decision of 2026-12-22 (decision appendix, Record 26), so **this item needs the product owner.** Hosted CI has not run on the new toolchain.

- **First stop (established from the files; the run itself not made):** `gradle/verification-metadata.xml:1347-1354` lists `aapt2` 9.5.2 for Windows only, and the runner is `ubuntu-22.04` (`.github/workflows/ci.yml:13`). The first hosted run is expected to stop at dependency verification (plan H-6; `review-code.md`, R-1; `review-security.md`, SR-5).
  - **How to add the entry:** by the owner's rule of 2026-12-22: compare the Linux jar's checksum with the value Google's repository publishes, then add it, additions only, in a commit of its own. A new plugin version needs a new entry each time.
  - **How not:** not by switching verification off, not by trusting the group, not by writing or regenerating the file in CI.
  - **A way, untested** (story U-072's plan, A1.4): in a scratch copy, one writer run without a forced refresh with `-Pandroid.aapt2Platform=linux` on a task that needs `aapt2`; accept only if exactly `aapt2-9.5.2-16666295-linux.jar` is added.
- **Second stop:** `lint`, with the 33 known errors (`ci.yml:50`, no `--continue`). Story U-072 refreshes the lint baseline. After that, run both workflow commands once from a clean tree without `--continue`.
- **Unproven until a hosted run** (`review-code.md`, R-12): the Windows-only selector class in `org.gradle.jvmargs` (`gradle.properties:20`) with the full Android build on Linux; the three action majors (checkout v7, setup-java v6, cache v6; `ci.yml:17`, `:23`, `:34`, `:42`); the `sdkmanager` step (`ci.yml:29-31`).
- **To decide in the same item** (security review):
  - the actions are pinned by major tag, which their publisher can move (SR-3);
  - the workflow has no `permissions:` key, so the token has the repository's default rights; proposed: `permissions: contents: read` (SR-3);
  - the cache key leaves out `gradle/verification-metadata.xml`, and the caches hold the unpacked Gradle distribution (`ci.yml:33-47`) (SR-4). This is older than U-071.
- **Done when:** a hosted run on a cold cache passes, and the three decisions are recorded.
- **Proposed owner:** the item that opens the first pull request; the lint part U-072.

### Item 7: the TLS tests' other injections were not repeated on the new provider

- **Place:** the TLS tests under `app/src/test/java/com/zegoggles/smssync/mail/`, run on Robolectric 4.18.1 with Conscrypt 2.8.0.
- **What is missing:** U-071 repeated the failure injections for protocols and cipher suites only. Those for trust, host name, pin and expiry were last made in U-063 to U-065 on Conscrypt 2.5.2 (`review-security.md`, SR-7).
- **Why it matters:** not shown that these tests still turn red on the new provider. The risk is small: the tests are unedited, pass, and assert the app's own exception types and texts.
- **Done when:** one injection each for trust, host name, pin and expiry turns the tests red that the earlier mutation logs name, and the source is restored and shown to be so.
- **Proposed owner:** U-073, or the library swap if it comes first (plan H-20).

### Item 8: the device check of the TLS floor

- **Place:** the app's two socket factories (default and pinned), both shapes (implicit TLS and STARTTLS); CNTR-MODERNIZATION-001.
- **What is missing:** nobody has read the enabled protocols of the app's own sockets on a device since the floor was added (`review-security.md`, SR-2 and "Residual risk").
- **The check** (plan H-14, as reworded): on an **Android 11 (API 30)** virtual device, `getEnabledProtocols()` on all four sockets gives exactly TLS 1.2 and TLS 1.3. **Control, same device, same run:** a socket of the platform's default factory lists TLS 1.0 and 1.1 as well; if it does not, the check is not counted. A refused TLS 1.1 handshake alone does not show the floor: it is refused with the floor removed too, because the allowed cipher list has no suite for TLS 1.1.
- **What it needs:** a small test that runs on the device (the repository has none) and a new virtual device; no account, no message, no server. The Android 11 system image is already installed (plan, H-14, seen 2026-12-23).
- **Why it matters:** Android 11 is the oldest version the owner's phones run, and its platform still switches the two old versions on.
- **Done when:** the check and its control are run and recorded.
- **Proposed owner:** U-073, or the library swap.

### Item 9: Mockito attaches its agent to the running JVM

- **Place:** the unit-test task in `app/build.gradle`; `testImplementation 'org.mockito:mockito-core:5.24.0'` at `:163`.
- **What is observed (established):** four JUnit XML files of a full run hold the text "Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK." The same on 5.18.0 as on 5.24.0, so older than U-071. The gate log does not show it. At I11 the four were the reports of `MainViewModelTest`, `TokenRefresherTest`, `CalendarAccessorPost40Test` and `ContactAccessorTest`.
- **Why it matters:** nothing fails on JDK 25; a later JDK that forbids the attach would break these tests.
- **The fix:** a `-javaagent` argument for the unit-test task that points to the resolved `mockito-core` jar (that Mockito documents this form is recalled, not looked up).
- **Done when:** a search of **all** `TEST-*.xml` files finds the text no more, and the same search still finds it in a report that has it.
- **Proposed owner:** U-073 (plan H-15; ruling 156).

## Steps to Reproduce

1. Item 1: run the gate with `--warning-mode all` and read the deprecations.
2. Items 3 to 5: run the unit tests with the JaCoCo report several times on one tree and compare. The change does not appear on demand.
3. Item 9: run the unit tests and search all `TEST-*.xml` files for "self-attaching".
4. Items 2, 6, 7 and 8 are visible in the files named or are checks not yet made.

## Expected Behavior

The build configures on the next Gradle major version, declares no unused dependency, gives the same coverage for the same tree, passes on a hosted runner, and its TLS protections are shown both by the tests and on a device.

## Actual Behavior

As described per item.

## Evidence

- `sdlc/artifacts/build/sprints/sprint-025/U-071/plan.md`: section 8 (H-6, H-14, H-15, H-18 to H-20), A11.
- The same folder: `review-code.md` (R-1, R-7, R-8, R-12, section 7), `review-security.md` (SR-2 to SR-5, SR-7), `qa-results.md` (Q-1, Q-2, "Open Items and Debts"), `implementation-log.md` (I4 to I14 fix), `evidence/I*-jacoco-packages.txt`.
- Decision appendix (`sdlc/artifacts/build/feasibility/U-062/thunderbird-mail-libraries-feasibility-analysis.md`): rulings 131, 142, 156, 164.

## Acceptance Criteria

The "Done when" line of each item is its criterion; the story that takes an item carries it over.

- [ ] AC-1 (item 1): no such deprecation is printed.
- [ ] AC-2 (item 2): the line is gone, same case list.
- [ ] AC-3 (items 3 to 5): the figures are the same in repeated runs of one tree, or the reason is recorded.
- [ ] AC-4 (item 6): a hosted run passes on a cold cache; verification is not weakened; the three decisions are recorded.
- [ ] AC-5 (item 7): the four injections turn their tests red.
- [ ] AC-6 (item 8): the device check and its control are recorded.
- [ ] AC-7 (item 9): the warning is in no `TEST-*.xml` file.
- [ ] AC-8: existing tests pass, no coverage floor is lowered, no check is switched off.

### Integration Criteria (if fix modifies component boundaries)

- [ ] IC-1: none expected; no component boundary changes.

## Impact Analysis

Build scripts, test code, the CI workflow and the verification file. No item needs a change of the app's code. Item 6 changes what runs on a hosted runner; items 7 and 8 change nothing that ships.

## Suggested Approach

Advisory. Carry each item with the story named under "Where the items go". Items 3 to 5 are best taken together, since all three look like timing in tests.

## Affected Code

| File | Current Behavior | Change |
|------|-----------------|--------|
| `build.gradle`, `app/build.gradle`, `k9mail-vendored/build.gradle` | Items 1, 2, 9 | `name = value`; remove the processor; add the agent argument |
| `CredentialMigrationGateTest.java`, `MainViewModelTest.kt`, `WorkerLogs.kt` | Coverage depends on timing | Tests wait for what they cover |
| `.github/workflows/ci.yml`, `gradle/verification-metadata.xml` | Item 6 | Linux entry; permissions, pins and cache key as decided |
| A new on-device test | None exists | Item 8 |

## Existing Behavior to Preserve

- The TLS floor, the cipher list and the trust, host-name and pin checks, and the tests that guard them.
- Dependency verification stays on, and its file changes by additions only.
- The coverage floors.

## Verification Steps

Written with the story that takes each item.

## Root Cause Analysis

Items 1, 2, 6 and 9 are older than U-071 or follow from the versions as they are. For items 3 to 5 the cause is inferred, as said per item. Items 7 and 8 are checks not made, not defects shown.

## Technical Context

- Gradle 9.9.2, AGP 9.5.2, JDK 25, Robolectric 4.18.1 with Conscrypt 2.8.0, Mockito 5.24.0, JaCoCo 0.8.16.

## Supporting Documentation

- Story U-071; CNTR-MODERNIZATION-001 (TLS socket factories); REQ-MODERNIZATION-015.

## Implementation Notes
<!-- Added by agents during build -->

**Added by the orchestrator on 2026-12-23, at the close of story U-071 (from the delta checks of its reviews; not yet in the items or criteria above, to be taken up when the items are planned):**

- **With item 6 (hosted CI):** adding the verification file to the cache key does not close the cache finding alone; the prefix `restore-keys` would still restore an older cache, and an unpacked Gradle distribution is not checked again. Also drop `restore-keys`, or do not cache the unpacked distribution (security review of U-071, delta finding SD-3).
- **With item 6 or story U-073:** the dependencies have not been checked against a live advisory database; the security review knew of no advisory against the versions U-071 brought, from its own knowledge only (finding SR-9, which had no home; SD-4).
- **With item 8 (the device check of the TLS floor):** the STARTTLS half needs a plain loopback listener on the device, because the socket is layered over a connected plain socket; no TLS server is needed (SD-2).
- **For BUG-038, if the tool `comments_only.py` is reused:** it would miss a whitespace change inside a Java text block, a Unicode newline that ends a comment, and `//` inside Groovy triple-quoted or slashy strings (code review of U-071, delta finding D-1).

**Added by the orchestrator on 2026-12-23, at the close of story U-072 (from its reviews and QA; not yet in the items or criteria above, to be taken up when the items are planned):**

- **A test that asserts nothing:** `ContactAccessorTest.java:110` and `:111` call `assertThat(x.contains(...))` without `.isTrue()`; the two `CheckResult` entries that story U-072 put into the lint baseline are these (code review of U-072, R-4). Cure: append `.isTrue()` and remove the two baseline entries.
- **A test class that cannot run above SDK 36:** `DefaultTrustedSocketFactoryJdkProviderTest` is annotated `@LooperMode(LEGACY)`, which Robolectric refuses above SDK 36; in U-072's measurement at SDK 37 all 11 of its cases fail in the set-up (`sdlc/artifacts/build/sprints/sprint-025/U-072/evidence/I3-probe-failure-extract.txt`). It must be changed before the default test level or the target level is raised (the targetSdk story has no file yet; code review R-5 (a)).
- **Lint turns red at the next Gradle release without a change in the repository:** one baselined finding names the newest Gradle version (ruling 167). The cure the log of U-072 proposes (two version checks set to informational, their baseline entries removed) contradicts story U-073's AC-19 and AC-22 as written; the orchestrator rules where it is built when U-073 is planned (code review R-1, QA F-1). The same finding says Gradle 9.9.4 is newer than the wrapper's 9.9.2: checked at the next version check.
- **The four trust-manager findings in the lint baseline have no reason beside the code:** a suppression with a stated reason at the two classes, and the four baseline entries removed, would keep a replaced trust manager in the same file visible (security review of U-072, SR-3).
- **Robolectric's platform jars are outside Gradle's dependency verification** and are checked only when downloaded, against a checksum from the same host; the new one for level 17 stays on the machine (SR-4). A pinned checksum in the repository for the levels the suite uses would close it.
- **With item 6 (hosted CI):** `sdkmanager` installs the newest revision of the platform package, not a fixed one (SR-5).
- **`LintError` is set to ignore in `app/lint.xml`,** so a lint check that crashes leaves no trace (SR-6).
- **JaCoCo counts 0 of `MainActivity`'s 207 lines** because of a class mismatch that is older than both stories (QA of U-072, F-4).
- **The app's sync log is nearly empty since story U-049:** 15 of the 18 unused strings now in the lint baseline are its messages; the only remaining writer is one line in `SmsBroadcastReceiver`, yet the setting and its viewer are still offered (code review R-3). Whether to restore the messages or remove the function is the owner's; it is put to them.
- **If the tools of U-072 are reused** (`evidence/tools/check72.py`, `s72.sh`): four weak spots that did not affect that story (code review R-6): `baseline` accepts any entry of the same id in the same file as "changed"; the guard of `three` is satisfied by lint's own hint entries; `crcdiff` keeps one of two zip entries of the same name; `grun` returns the network check's result, so it succeeds when Gradle exits 1.

**Added by the orchestrator on 2026-12-23, at the close of story U-077:**

- **The app log now has no writer at all.** The addition of this date above says its only remaining writer is one line in `SmsBroadcastReceiver`; story U-077 removed that class. The setting "app log" and its viewer are still offered. Restoring the messages or removing the function is the owner's decision.
- **A manifest entry without its class is caught by lint only** (U-077's injection; QA showed that `AppTest` passes in that state). Lint runs locally and in the CI workflow, which has not yet run on a hosted runner (item 6); a regenerated lint baseline could hide the finding.
- **The tool `u077_check.py` (mode `log`) prints `RESULT clean` even when none of the expected lines appeared** (code review of U-077, R-3): read its counts, not that line, if it is reused.

**Added by the orchestrator on 2026-12-24 (story U-087 closed; its security review SR-3, code review W-2, contract verification and QA). Three further build and test debts, not yet items or criteria of this record:**

- **The shrunk release build has never been started on a device,** as far as the engagement's records show: it is unsigned and cannot be installed; every device check used a debug build. After U-087 the release build's component differs in form from the one of stories U-071 and U-072. The assurance is equal generated source, R8 without optimisation and the kept names. A step that signs a copy with the local debug key outside the repository and starts it once would close the gap (U-087's Scope Concern 4; the owner's call).
- **No unit test creates a worker through `HiltWorkerFactory`:** the tests build workers through test factories. That the app's `Configuration.Provider` and the generated worker map produce the three workers is shown only on a device (last on 2026-12-24, U-087's device step).
- **The laziness of the Java compile block in `app/build.gradle` is guarded by a comment only** (ruling 178): any other build line that configures `JavaCompile` tasks, or a supertype of them, eagerly loses Hilt's fast-init option again without a sign. A build check that counts `SwitchingProvider` in the generated component would tie the build to a generated name; not decided.

**Added by the orchestrator on 2026-12-24 (story U-086 closed, commit `4f1d4fae`; rulings 184 and 187):**

- **To item 3:** package `preferences` now reads **481 or 476** covered lines of 574 (it was 476 or 471): U-086's tests reach `Preferences.getMostRecentSyncedDate()` (four lines) and `Preferences.java:205`. The five timing-dependent lines of `CredentialMigrationGate.java` are unchanged; 476 no longer means "as before", it means those five were missed.
- **To item 4:** package `activity` reads 295 or 294 of 1016 after U-086 (the developer's end gate 295, QA's run 294); the ten ruled lines are as before.
- **A test not written:** story U-083 handed over a test of the settings switch (auto backup switched off on the settings screen cancels the waiting automatic backups, driven through the screen and not through the handler). U-086 did not take it (ruling 184, SC-6). It belongs to the later story on what the screen shows (the owner's decision PO-P); until that story exists it is recorded here.

**Added by the orchestrator on 2026-12-24 (BUG-045 closed, commit `0f6934be`), to item 4:** package `activity` now has 1023 lines and reads **390 to 420** covered. BUG-045's tests bind the status row through running states, so thirty named lines are covered or not by timing (`MainViewModel.kt` 259, 269, 276, 277, 304-310, 312, 317-320; `StatusPreference.java` 201-208, 339-342, 402, 403); 419 in the developer's and in QA's last run. The package's floor is 0.10, so the gate cannot turn red from this; only comparisons between runs are disturbed, and a start check judges by the named lines. Holding the restore in a test the way the two-SMS backup test holds its second upload would take most of the remaining lines out of the variation; nobody has asked for it.

**Added by the orchestrator on 2026-12-24 (BUG-051's build, its stop at the end gate; ruling 193): a new item, "Item 10: the coverage report and its gate count test code".**

- **What is so.** The two coverage tasks of `app/build.gradle` (`jacocoTestReport`, `jacocoTestCoverageVerification`) read class folders that also hold compiled test classes, and keep them out only by the name pattern `**/*Test*.*` of the list `jacocoFileFilter`. A test helper or fixture whose class name does not contain "Test" is therefore counted as if it were production code; that includes separate top-level classes declared in a test file (for example `FakeSmsContentProvider`, `HeldRun`), while classes nested in a class whose name contains "Test" do match the pattern and stay out.
- **How much.** At the end gate of BUG-051 the report holds **18 source files that exist only under `app/src/test`, about 840 lines**: `LateVisibleSmsFixtures.kt` 243, `BackupTurnFixtures.kt` 120, `ScriptedImapServer.kt` 70, `SmsBinaryColumnFixtures.kt` 59, `RestoreWorkerCheckpointTest.kt` 54, `SmsProviderFaults.kt` 52, `RetryCapFixtures.kt` 31, `LateVisibleSmsOverlapAndGuardsTest.kt` 29, `AutoBackupOffSwitchTest.kt` 28, `BackupWorkerForegroundTest.kt` 25, `BackupWorkerIntegrationTest.kt` 25, `InMemorySecretStore.java` 24, `RestoreWorkerIntegrationTest.kt` 22, `SmsRecordOverlapTest.kt` 22, `BackupWorkerWatermarkTest.kt` 17, `AutoBackupOffOrderTest.kt` 11, `WorkerLogs.kt` 3 (item 5 of this record is one case of this), `WorkManagerSchedulerRegularBootTest.kt` 2 (read from the JaCoCo XML by source-file name; not checked class by class).
- **Why it matters.** Test helpers are nearly always fully covered, so they raise a package's figure and make its floor easier to meet: in BUG-051 package `mail.transport` reads 88.0 % with the helper and 85.0 % without. A real drop in the coverage of production code can hide behind it. The figures of packages `service`, `mail.transport` and `preferences` quoted in this sprint's records include such lines.
- **What a fix needs.** The coverage tasks read production classes only (the class folders of the main source set, or an exclusion by source set and not by name), and every per-package floor is read again against the new, lower figures; a floor that then fails is a finding about production code, not a reason to keep counting test code. A change of `app/build.gradle`: a work item of its own, before or with story U-073 if the owner wants the gate honest before the libraries move.
- **Not done in BUG-051:** nothing was renamed and no filter was changed; its figure 314 of 357 for `mail.transport` is accepted with this explanation.

## Review Findings
<!-- Summarized from workspace artifacts -->

## Notes

- Severity low: no fault of the app is known; these are risks for later raises, for the first hosted run and for the strength of the checks.

### Where the items go

| Item | Owner as the sources propose it |
|------|---------------------------------|
| 1 Gradle 10 assignments | the Gradle 10 story, or U-073 if it edits these files |
| 2 `auto-service` | U-073 |
| 3 `preferences` coverage | none named (ruling 164 records it as a debt); suggested U-073 |
| 4 `activity` coverage | none named; suggested with item 3 |
| 5 `WorkerLogsKt` branches | none named; suggested with item 3 |
| 6 hosted CI | the item that opens the first pull request (needs the product owner); the lint part U-072 |
| 7 TLS injections | U-073, or the library swap |
| 8 TLS device check | U-073, or the library swap |
| 9 Mockito agent | U-073 (ruling 156) |

Items 7 to 9 are recorded here so that they are not lost, and are carried by the named story when it is planned.

**Scope concern:** story U-073 as written does not cover these. Its AC-22 limits `app/build.gradle` to the ten library lines and their comments, with no toolchain line, and it mentions neither the TLS check nor Mockito's agent. Taking items 1, 2 or 9, or items 7 and 8, needs an addition to that story or a story of their own.

### Not verified

- A hosted run; a build on Gradle 10; any TLS behaviour on a device.
- The causes of items 3, 4 and 5.
- The comparison of the 346 added checksums with published values is not part of this record: it is the orchestrator's (plan H-21), and by Record 54 its first part is done.

### Addendum of 2026-12-25 (from the close of story U-085)

- **Tests that call `doWork()` without the harness keep no time limit** (U-085's plan, SC-P4; ruling 198: a small later clean-up or this record). Since story U-086 a backup's work stands behind one lock for the process, so such a test can hang instead of failing; the harness's limit (60 s since U-085, `LateVisibleSmsFixtures.kt`) covers only tests that go through it.
- **Item 10:** all test helpers that U-085 added have "Test" in their class names (`ShortReadTestFixtures.kt`: `ShortReadTestCursor` and others), so the pattern `**/*Test*.*` leaves them out of the coverage count; the count of test-only source files that are counted is unchanged by U-085.
- **A gate run after a build reports the test task UP-TO-DATE and executes no test** (seen by U-085's QA). A run that is to confirm a state independently needs `:app:testDebugUnitTest --rerun`; the orchestrator ran the gate so on U-085's end commit (1106 tests, 0 failures, 2 skipped).

### Addendum of 2026-12-25 (from the close of BUG-049)

**Item 11 (new, a test debt; ruling 218 (5)): `AuthPreferencesTest.u035_oauth2User_notLoggedOut_tokensAvailableAfterMigration` fails now and then.** In BUG-049's build it failed in 1 of 5 runs of the whole suite (`expected: oauth2-access` / `but was : null` at `AuthPreferencesTest.java:931`) and passed at each repeat. Read by the orchestrator, by BUG-049's code review and by its QA, proven by nobody: `App.onCreate()`, which Robolectric runs for each test, migrates on a background thread and signals the process-wide `CredentialMigrationGate` in a `finally` (`App.java:200-216`); the test class resets the gate in `@Before` without waiting for that thread. A signal that lands after the reset opens the gate before the test's own migration has run, and the reader finds nothing. The test at `AuthPreferencesTest.java:797` has the same window; ruling 164 already records that this gate's tests vary with thread timing (five lines of coverage in `preferences`: 490 or 485). None of BUG-049's files is on that path; whether one more test class with real threads widened the window on this machine is not known.

Cures the code review names, neither tried: in the tests, `@Config(application = android.app.Application.class)` on `AuthPreferencesTest` and `CredentialMigrationGateTest` (no start-up migration runs for them), or a wait for the start-up's signal in `@Before` before the reset; in production, the whole cure: `signalComplete()` acts only for the latch it was prepared with. Until it is cured, a failure of exactly this test with exactly this message in a run of the whole suite has one repeat (ruling 218 (3)).

**Also from BUG-049's build:** after a Gradle run whose test task failed there is no coverage report; a plan's coverage lines must not run then (they wrote tracebacks with machine paths into the evidence folder and a false "none"). And the coverage count leaves out classes by the pattern `**/*Test*.*`, which also drops the two `BackupWorker$TestableBackupWorkerFactory…` classes of production code (item 10): `BackupWorker.kt` counts 197 lines with the filter and 224 without.

### Addendum of 2026-12-26 (from the close of story U-088)

**Item 12 (new): the scripted mail server of the tests is fragile.** `ScriptedImapServer.kt` reads each line as `tag command` and ends the connection's thread with an unchecked exception at a line without a blank (`:101`); it answers `OK` to every command it does not know (`:120`). Under one injected fault of story U-088 (M-14: the library writes a refused message's text) the server read the text's lines as commands, its thread ended at the text's empty line, and what 23 tests of three classes did then was not determined: one failed in each of two runs, and not the same one (story U-088, rulings 226 and 227; its plan's Amendment A2; code review W-3). No test of the complete change depends on it. A server that reads on after such a line, and that answers `BAD` to what it does not know, would make such runs determined; the code review reasons that M-14 would then have one required failure and 61 required passes (not run).

**Also from story U-088's build:** the test with the known timing fault (item 11) failed in none of five whole-suite runs (four of the build, one of QA). The coverage count of package `service` was two lines better than the plan's figure from the first whole-suite run on, in files the change does not touch; nobody has named the two lines (ruling 228 (6)). All new test-side classes of the story have "Test" in their names; the scripted server still has not (item 10).

### Addendum of 2026-12-26 (from the close of story U-089)

**Item 13 (new): texts and two missing test cases of story U-089, for the next edit of these files** (rulings 235 (4) and 237 (1), (2); the plan of story U-089, hand-over 10; its code review, W-1 and W-2). No behaviour depends on the texts; each is inaccurate in an edge case.

- `BackupFailureNotice.failed`, a log text: "the day after which the owner is told begins now" is also written when a stored time lay in the future and the notification had already been posted; then nobody is told again.
- `DataTypePreferences.clearFailureStretchLater`: a process that ends before the write "keeps both in the file": both only if the note was stored.
- `BackupFailureNotice.notification`: a public version "that has the title and the icon alone": it also has the time at which it was made.
- `BackupFailureTestBench.kt`: "no test can hang", "ends within six times TURN_LIMIT_MS": the limit ends an attempt only where it suspends. "Whether a tap removes the notification": what is read is the auto-cancel flag (also in a message of `BackupFailureNotificationTest`).
- `BackupFailureCountTest.kt`: "the others take 25": two take 26. The comment on a run cancelled during its last upload holds only if the progress update behind the upload is stored by then.
- `BackupFailureNotificationTest.kt`: the manager "refuses the post as the platform does": the platform can also drop a post without an exception (general knowledge).
- **Missing cases:** a complete backup removes a notification that has no stretch (after a Reset); no test would fail if it did not. An `INCOMING` attempt that gives up and posts, and a login error, a missing permission or an unexpected exception that posts after a day (QA). Five of the six pieces that the privacy test forbids in the text were never seen failing. Two more parts have only ever passed (found with CR-026's addition): that the notification is private on a locked screen (in the test of its form), and that a kind that is switched off gets no time.

**Also from story U-089's build:** the test with the known timing fault (item 11) failed in none of its whole-suite runs (three of the build, one of QA). **Lint was run once by hand** (`:app:lintDebug`, offline, 50 s): no new issue; the baseline has one entry that no longer matches anything. Neither the gate nor a plan of this sprint runs lint.

### Addendum of 2026-12-27 (from the close of story U-073)

**Item 14 (new): what story U-073 leaves for a small build-upkeep story** (rulings 245 (2), 250 (5) and 252 (2)). No fault of the app is known in any of it.

- **From earlier stories, not possible under U-073's scope:** the Mockito agent (ruling 156); the unused `auto-service`; the eight assignments in the build files that Gradle 10 will refuse; lint that turns red when a library brings out a new release.
- **Tests that let a fault through:** no test fails if the two `cancel()` calls in `MainViewModel.onCleared()` are lost, though the comment in `MainViewModelTest.kt:180-182` says that the cancel collectors are covered (code review L-1; tried by QA); no test asserts that the state is collected only while the screen is started (QA I-1; tried); `RecordedWorkStateTest` lets the `setProgressAsync` error line pass at an ordinary cancel too (L-2; without the exception the class passed three times in QA) and does not check that its run gave the turn back (L-3). The cures are in the code review, not run.
- **Two new Kotlin warnings,** `MainViewModel.kt:206` and `:230`: `?: return@collect` can go, the list's elements are no longer nullable.
- **Comments that name WorkManager 2.9.1 alone:** `WorkManagerScheduler.kt:359`, `BackupWorkerLoopCancellationTest.kt:38`, `WorkManagerSchedulerRegularBootTest.kt:52` and `:240`. A comment that is untrue: `WorkerForeground.kt:31`.
- **The shrunk release build was never started** (security S-4); the new library's keep rules are weaker. Once on a virtual device before it goes on the phone. **No live check for known vulnerabilities** of the new versions was made.
- **For information:** on Android 9 and 10 a change from Wi-Fi to mobile data can stop a running automatic backup, which starts again later (code review O-2, read). The owner's phones have Android 11 or later. With two processor cores, two blocked calls can hold up "Stop" (security S-3; CNTR-MODERNIZATION-004, Rule 9, limit (11); the cure is BUG-056).

### Addendum of 2026-12-27: item 8 is done

**The product owner allowed one start of `Pixel_4_2` (Android 11). The check passes:** the app's four sockets (default and pinned factory, implicit TLS and STARTTLS) enable exactly TLS 1.2 and TLS 1.3; in the same run the platform's default factory enables TLS 1.0 and 1.1 as well. Limit: the app's classes were loaded by a shell program, not by the installed app. Evidence: `sdlc/artifacts/build/sprints/sprint-025/U-071/evidence/H14-api30-tls-floor.txt`, program beside it in `tools/`. AC-6 of this record is met.
