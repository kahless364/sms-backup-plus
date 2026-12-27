---
type: bug
status: ready
artifact_type: bug
severity: low
priority: medium
complexity: medium
parallel_eligible: true
iteration: 1
requirements: []
design_docs: []
integration_contracts: []
dependencies: []
related_items:
  - U-071
  - U-072
  - U-073
  - BUG-037
  - BUG-039
platforms: []
tags:
  - documentation
  - comments
  - build
  - review-findings
id: BUG-038
title: Development documents and code comments are out of date, and no document explains dependency verification
domain: build
origin: code-review
updated_at: '2026-12-23T09:39:17.794Z'
---

# BUG-038: Development documents and code comments are out of date, and no document explains dependency verification

## Description

The reviews of story U-071 found development documents and code comments that say things that are not true, and one subject that no document covers. They are collected from the plan's hand-over H-16 (with the additions of Amendment A11) and the plan review's O-57. Story U-071 did not edit them: its criteria covered the version facts its own raises changed. Line numbers are those of HEAD and were checked against it. Each item says whether it was untrue before U-071 or became untrue through a named story. **None became untrue through U-071.** Where no source names the story, the item says so.

### Item 1: `DEVELOPMENT.md:5-17`, the JDK and plugin prerequisite

- **Says:** "JDK 17 (Required)", minimum JDK 17; "Android Gradle Plugin (AGP) 8.x, used in this project".
- **True:** Gradle, javac, kotlinc and the unit tests run on JDK 25, declared by `gradle/gradle-daemon-jvm.properties`; the plugin is 9.5.2 (`build.gradle:10`). Java 17 is the bytecode level only (`app/build.gradle:89-92`).
- **Source:** those files; `code-location.md:84-88`; plan H-16.
- **Since:** untrue before U-071; since U-060 (JDK 25 and AGP 9; comments at `app/build.gradle:51`, `:87`).

### Item 2: `DEVELOPMENT.md:19-54`, installing and pinning JDK 17

- **Says:** how to install JDK 17; to set `org.gradle.java.home`; "The project pins JDK 17 via `org.gradle.java.home` in `gradle.properties`".
- **True:** `gradle.properties` sets no `org.gradle.java.home`, and the daemon criteria file takes precedence over that property (`code-location.md:89-94`).
- **Source:** those files; plan H-16; plan review O-57.
- **Since:** untrue before U-071; since U-060 (plan, H-8).

### Item 3: `DEVELOPMENT.md:57` and `:60-63`, the target level and the SDK install

- **Says:** `targetSdkVersion: 29`; install `platforms;android-29` and `build-tools;29.0.2`.
- **True:** targetSdk is 35 (`app/build.gradle:25`); the build needs the platform of the compile level (35 at HEAD, 37 after story U-072) and Build Tools 36.0.0 (`code-location.md:29`).
- **Source:** those files; plan H-16; story U-072's plan, A1.4, "To the documentation item" (this is that item).
- **Since:** untrue before U-071; since the level uplift of story U-003 (comment at `app/build.gradle:198`).

### Item 4: `DEVELOPMENT.md:81-89`, the upgrade history

- **Says:** ends at AGP 8.7.3 and Gradle 8.14.1, with "S3 (U-003, planned)".
- **True:** the build uses AGP 9.5.2 and Gradle 9.9.2 (`build.gradle:10`; `code-location.md:25-26`).
- **Source:** plan H-16; plan review O-57.
- **Since:** incomplete before U-071; since AGP 9 came with U-060 (inferred from the build files' comments).

### Item 5: no document explains dependency verification

- **Missing:** neither the README, `DEVELOPMENT.md`, `CLAUDE.md` nor an engagement document says anything about dependency verification, how to add a dependency, or why a forced refresh is rare (plan H-16; plan review O-57).
- **The section must contain:**
  1. That `gradle/verification-metadata.xml` lists a SHA-256 for each artifact and that the build fails on one that is missing or different.
  2. **The owner's rule of 2026-12-22** (decision appendix, Record 26): a new checksum is compared with the value the serving repository publishes before it is added.
  3. **The writer pass without a forced refresh** (no `--refresh-dependencies`). The command U-071 used (plan, "WP(k)"): `./gradlew --write-verification-metadata sha256 --continue clean help test lint jacocoTestReport assembleRelease :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification`. Then check that the diff holds additions only, review the added groups, and never loosen the configuration (security review of U-071, answer 1).
  4. **Why a forced refresh is rare:** Maven Central's rate limit. At increment I4 of U-071 two writer passes with a forced refresh were refused with HTTP 429 (implementation log, I4; decision appendix, ruling 136), each pass re-validating about 1,600 artifacts. After such a refusal: stop, no second attempt and no workaround, and wait twelve hours.
  5. That a warm cache can hide a missing entry, and that an entry may be for one operating system only (the `aapt2` case, BUG-039 item 6).
- **Since:** older than U-071.

### Item 6: `sdlc/artifacts/engagement/code-location.md:35-37`, "Key Dependencies"

- **Says:** `com.squareup:otto`, `com.github.jberkel.k-9:k9mail-library`, `com.firebase:firebase-jobdispatcher`.
- **True:** none is in the build: Otto was removed by U-020, the JitPack k-9 coordinate replaced by the vendored module `k9mail-vendored` by U-027, firebase-jobdispatcher removed by U-017 (`app/build.gradle:125-133`).
- **Source:** that file; plan H-16.
- **Since:** untrue before U-071; through those three stories.

### Item 7: `sdlc/artifacts/engagement/systems.md:53`

- **Says:** "Email/IMAP: k-9 mail library (`com.github.jberkel.k-9:k9mail-library`)".
- **True:** the code is vendored in `k9mail-vendored/` (`app/build.gradle:127-131`; `settings.gradle:1`).
- **Source:** plan H-16 (Amendment A11).
- **Since:** untrue before U-071; since U-027.

### Item 8: `app/build.gradle:73-75`, the lint suppression's reason

- **Says:** `MmsReceiver` and `SmsReceiver` "are removed by MU-005 (WorkManager migration)".
- **True:** both exist: `app/src/main/java/com/zegoggles/smssync/compat/MmsReceiver.java` and `SmsReceiver.java`.
- **Source:** the files; plan review O-61.
- **Since:** untrue before U-071; the story is not established.

### Item 9: `app/build.gradle:277-282` and `:327-330`, the coverage class roots

- **Says:** at `:272`, that Hilt's transformation applies to `SmsBackupService`, `SmsRestoreService` and `App`; at `:321-324`, that "Service/App classes in javac dir are EXCLUDED".
- **True:** the two services no longer exist (no such source file), and the only class excluded from the javac root is `smssync/App.class` (`:283-286`, `:329-333`).
- **Source:** the files; plan H-16; plan review O-61 (the second place "in part").
- **Since:** untrue before U-071; the story is not established.

### Item 10: `app/build.gradle:304-305`, the number of gated packages

- **Says:** coverage is enforced "on each of the three gated packages (service/**, mail/**, auth/**)", at 70%.
- **True:** there are 18 rules with their own floors (`:340-592`; the count is the plan review's and QA's).
- **Source:** plan review O-61.
- **Since:** untrue before U-071; since rules were added by U-051 (`:390`) and later.

### Item 11: `app/build.gradle:501`, the `di` package

- **Says:** "only a single provider line is covered".
- **True:** 3 of 29 lines are covered now; 2 were at U-071's start (implementation log, I14 entry, "Coverage").
- **Source:** `review-code.md`, R-6; plan H-16, which gives the line as `:494`, its number before the commit "I14 fix".
- **Since:** untrue before U-071.

### Item 12: `app/build.gradle:505`, excluded classes in `di`

- **Says:** "excluded classes (BackupWorker) also live here".
- **True:** no class is excluded for `BackupWorker` (`:239-244`), and `BackupWorker` is in the `service` package (`:579`).
- **Source:** plan H-16, which gives the line as `:498`, its number before the commit "I14 fix".
- **Since:** untrue before U-071; since U-052 removed the exclusions (`:239-241`).

### Item 13: ten comments that name "Robolectric 4.12"

- **Say:** "Robolectric 4.12", "4.12.x" or "4.12.2".
- **True:** Robolectric is 4.18.1 (`app/build.gradle:160`); it was 4.15.1 when U-071 began.
- **Places:** `app/src/main/java/com/zegoggles/smssync/preferences/AuthPreferences.java:97`, `…/preferences/PlaintextSharedPrefsSecretStore.java:11`; under `app/src/test/java/com/zegoggles/smssync/`: `AppTest.java:18`, `activity/fragments/EnrollmentDialogThemeTest.java:42`, `:93`, `:174`, `preferences/AuthPreferencesTest.java:620`, `:1066`, `preferences/EncryptedPrefsSecretStoreDegradedTest.java:26`, `service/RestoreWorkerCheckpointTest.kt:55`. The text of an `@Ignore` at `AuthPreferencesTest.java:1079` says the same; it is code, not one of the ten.
- **Source:** plan, A11.9 (which gives `:175` for the third theme-test line; HEAD has it at `:174`).
- **Since:** untrue before U-071; the story that moved to 4.15.1 is not established.
- **Not verified:** whether the behaviour these comments describe still holds was checked for one thing only, the key store: Robolectric 4.18.1 has no AndroidKeyStore either (`plan-review.md`, A11 correction 1, check 2). Whoever corrects them tests the described behaviour, not only the number.

### Item 14: `app/src/test/java/com/zegoggles/smssync/di/EventModuleSingleInstanceTest.kt:111`

- **Says:** "Hilt's kapt-generated code".
- **True:** the code is generated with KSP (`app/build.gradle:3-7`).
- **Source:** plan H-16; A11.9.
- **Since:** untrue before U-071; since U-057.

## Steps to Reproduce

1. Open each file at the lines named.
2. Compare with the build files and sources named under "True".

## Expected Behavior

Documents and comments say what is true at the commit that holds them, and a maintainer can learn from a document how to add a dependency safely.

## Actual Behavior

As described per item. A reader following `DEVELOPMENT.md` installs a JDK, a platform and Build Tools the build does not use.

## Evidence

- `sdlc/artifacts/build/sprints/sprint-025/U-071/plan.md`: section 8 (H-8, H-16), A11.9.
- `sdlc/artifacts/build/sprints/sprint-025/U-071/plan-review.md`: O-57, O-61, and the A11 correction 1 re-check.
- `sdlc/artifacts/build/sprints/sprint-025/U-071/review-code.md`: R-6. `review-security.md`: answer 1, "When adding a dependency".
- The files at HEAD.

## Acceptance Criteria

- [ ] AC-1 (items 1 to 4): `DEVELOPMENT.md` states the JDK, plugin, Gradle, level and SDK facts of the build at that commit, with no instruction to pin JDK 17.
- [ ] AC-2 (item 5): a document holds the section on dependency verification with the five points of item 5.
- [ ] AC-3 (items 6 and 7): the two engagement documents name no library that is not in the build.
- [ ] AC-4 (items 8 to 12): the comments in `app/build.gradle` are true; no floor, exclusion, suppression or other code character changes.
- [ ] AC-5 (items 13 and 14): each comment is true; for each "4.12" comment the record says whether the described behaviour was tested on the current Robolectric and with what result.
- [ ] AC-6: the only changes under `app/` are comments, and the full gate passes with the same case list.

### Integration Criteria (if fix modifies component boundaries)

- [ ] IC-1: none; no component boundary changes.

## Impact Analysis

Documents and comments only. No effect on the app. The files under `app/src/main`, the tests and `app/build.gradle` are touched in comments, so the build is run once to show that nothing else changed.

## Suggested Approach

Advisory. One small documents story after U-072, so that the SDK levels are final (plan H-16, "Proposal"). Shorten `DEVELOPMENT.md` and point to `code-location.md` for facts that change, instead of keeping two copies.

## Affected Code

| File | Current Behavior | Change |
|------|-----------------|--------|
| `DEVELOPMENT.md` | Items 1 to 4 | Rewrite; add item 5's section here or link it |
| `sdlc/artifacts/engagement/code-location.md` | Item 6 | Correct the dependency list |
| `sdlc/artifacts/engagement/systems.md` | Item 7 | Name the vendored module |
| `app/build.gradle` | Items 8 to 12 | Comments only |
| `app/src/main/java/.../preferences/`, `app/src/test/java/...` | Items 13 and 14 | Comments only |

## Existing Behavior to Preserve

- Build, tests and coverage floors are unchanged.
- Dated history in comments stays as history; only statements about the present are corrected (ruling 158).

## Verification Steps

1. Read each place against its source.
2. For AC-6: show that the code files differ in comments only, then run the gate.

## Root Cause Analysis

Not done beyond the items: later stories changed versions, libraries and coverage rules without a criterion that covered these texts.

## Technical Context

- Story U-072 changes the compile level to 37 and edits `DEVELOPMENT.md:56` and `code-location.md`.

## Supporting Documentation

- Stories U-071, U-072, U-073; BUG-039.

## Implementation Notes
<!-- Added by agents during build -->

**Added by the orchestrator on 2026-12-23, at the close of story U-072 (texts that the raise to compileSdk 37 made untrue or that its reviews found; to be counted when the items are planned):**

- `k9mail-vendored/build.gradle:20` says its compile level 35 "matches host project"; the host project is at 37 since U-072 (code review R-5 (b), QA F-3).
- `app/build.gradle:153` says WorkManager 2.9.1 "is compatible with compileSdk 35" (ruled to story U-073, which raises that library; ruling 159).
- `DEVELOPMENT.md:57` and `:60` to `:62` still name targetSdk 29, platform 29 and Build Tools 29.0.2 (needed: `platforms;android-37.0`, `build-tools;36.0.0`).
- `.travis.yml:5-6` names Build Tools 29.0.2 and `android-29`; the file is a leftover of a CI service the project no longer uses (code review R-5 (c)).
- `sdlc/artifacts/engagement/code-location.md:8` holds the absolute path of one checkout (no user name); older than U-072 (its developer's hygiene scan).
- `sdlc/artifacts/engagement/code-location.md:82` (written by U-072, ruling 167) becomes untrue again when the lint finding it names is cured.

**Added by the orchestrator on 2026-12-23, at the close of story U-077 (texts that the removal of the SMS-received receiver left stale; the plan of U-077 accepted them, scope concern SC-6, and its code review added the fourth):**

- `app/src/main/java/com/zegoggles/smssync/scheduler/BackupScheduler.java`: the port's javadoc still names `SmsBackupService`, which does not exist, and omits `BackupTriggerWorker`, the one caller of `scheduleIncoming()`.
- `app/src/main/java/com/zegoggles/smssync/App.java`: the comment "Receivers remain enabled …" is not true for `BootReceiver`.
- `app/build.gradle`, coverage Rule 11: the heading says "SMS/MMS/boot broadcast receivers" (the SMS-received receiver is gone), and the comment ends with story U-071's measurement (40 of 58 lines, six receivers); since U-077 the package has five receivers of the app and measures 19 of 32 lines (59.4 %), three lines above the floor 0.50 (ruling 170).
- `README.md` still asks for the app log in bug reports; since U-077 nothing writes to that log (see BUG-039).
- `sdlc/artifacts/engagement/endpoints.md:5` and `:53` say the OAuth client id is not in the repository; it is in `app/src/main/res/values/keys.xml:3` (BUG-044).

**Added by the orchestrator on 2026-12-23, at the close of story U-078 (texts for users that its reviews found and that were outside its scope):**

- `app/src/main/res/values/strings.xml:173`, the summary of "Require Wifi", says "Only backup when connected to Wifi"; the Backup button's manual run is not held to Wi-Fi (`WorkManagerScheduler.kt`, the manual request has no network constraint), and the README now says that a *scheduled* backup waits for Wi-Fi. The translations repeat the old summary.
- `README.md:280`: a grammar slip ("that Android shows it late").
- The README's answer on the incoming schedule (story U-078) could also say, if the owner wants it: a sent message, and a call if "Backup after call" is on, start the wait again; with "Require Wifi" off a scheduled backup still waits for a network connection.

**Added by the orchestrator on 2026-12-24 (story U-087 closed):** (1) every line of `app/build.gradle` from old line 190 on moved by six with U-087's comment; the six references of items 3 and 9 to 12 above are corrected to the present lines. (2) One more outdated text, not yet an item: DES-MODERNIZATION-008, about lines 240 to 243, still names `-Xlint:deprecation` among the compiler flags; the build has `-Werror` and `-Xlint:unchecked` only (DES-MODERNIZATION-014, D3; contract verification of U-087).

## Review Findings
<!-- Summarized from workspace artifacts -->

## Notes

- Severity low: nothing in the app is affected; a maintainer can be misled.

### Where the items go

All fourteen items: one documents story after U-072 (not yet planned).

Left out because another story carries them:

- `DEVELOPMENT.md:56` (compile level) and `code-location.md:82` (the statement that lint fails): story U-072 (rulings on its scope concerns, 159).
- `app/build.gradle:153` (WorkManager and the compile level) and the lasting lint cure: story U-073 (U-072's plan, A1.4). That cure makes `code-location.md:82` untrue again, and U-073's hand-over has to name it (story U-072's notes).
- `app/src/test/resources/robolectric.properties:5`: story U-072.

### Seen while writing this record, not among the reviews' findings

Offered to the story that takes this bug; not counted as items.

- `systems.md:31` and `:39` name services and schedulers that no longer exist as source files (`SmsBackupService`, `SmsRestoreService`); `:48` names the Otto event bus and `:54` Firebase JobDispatcher, both removed (`app/build.gradle:125-133`).
- `k9mail-vendored/build.gradle:20` says its level 35 "matches host project"; untrue once U-072 raises the app's level (U-072's plan, section 14: for whoever next edits that file).

### Not verified

- Item 13's described behaviour beyond the key store.
- Comments that the searches of U-071 did not reach: `k9mail-vendored/`, resources and XML under `app/src/main`, text inside code strings (plan, A11.9).

### Addendum of 2026-12-27 (from the close of BUG-048; rulings 258 and 260)

- **`InMemorySecretStore`** (test double) follows the rules of before CR-028: it may let an old value win and does not tidy up. The contract says that these rules do not bind it. If it is brought into line, its tests change with it.
- **`CredentialStoreStartTest`:** the assertion that the gate is signalled after the start looks for the log text "migration gate signalled" and goes blind if that text is reworded. One control line cures it (`sdlc/artifacts/build/sprints/sprint-026/BUG-048/expert-depth-check.md`, C-5).
- **The status row has no key,** so Android never keeps its saved picture (story U-018), and a text about a missing permission is lost at every rotation. Small; found by reading (`contract-verification.md` there, C-6).
