# U-071 compatibility record (AC-2 to AC-5)

Written at S2-I0 (2026-12-23 UTC) from plan sections 2.1, 2.2 and 2.4, the research
`sdlc/artifacts/build/research/2026-11-21-latest-stable-versions.md` ("the research") and the orchestrator's supplement
`sdlc/artifacts/build/research/2026-11-21-u071-quote-supplement.md` ("the supplement", items Q-1 to Q-17; every page fetched
on 2026-11-21, the planning date). The developer fetched nothing. Each supplement item is labelled "table value",
"checksum" or "stated fact" (the orchestrator's ruling on AC-3's form); nothing below is called verbatim that is not.

## 1. Versions chosen and the two D1a resolutions

The 19 rows are in the implementation log ("D1a table"). No row moved between the design and the planning date.

**(a) AGP 9.5.2, which no Android page yet describes.** Table values: `9.5 | 9.6.0` (about-agp); Gradle `9.6.0 | 9.6.0`, SDK
Build Tools `36.0.0 | 36.0.0`, JDK `17 | 17` (AGP 9.5 release notes, "Minimum version | Default version"). Stated facts
(Q-4): maximum API level 37; the notes have a heading for 9.5.1 and no entry for 9.5.2; neither page names 9.5.2. The
research lists 9.5.2 on Google Maven, published 2026-11-20, as the newest non-pre-release. Design rule D1a excludes
pre-releases (rule 4) and releases the vendor marks defective (rule 5); it has no rule that excludes a release whose notes
are not yet published. **Decision: the target stays 9.5.2.** The release notes describe 9.5.1 and not 9.5.2 on the planning
date (gap G5), and Gradle 9.9.2's tested range ends at a 9.5.0 alpha (gap G1). Fallback F1 (9.5.1) is the version the notes
describe.

**(b) Kotlin 2.4.21's documented maxima.** Table value (Q-5): `2.4.20–2.4.21 | 7.6.3–9.7.0 | 8.5.2–9.3.1` (columns "KGP
version | Gradle min and max versions | AGP min and max versions"). Stated fact: Gradle and AGP versions up to the latest
releases can also be used, with the caution that deprecation warnings may appear or some new features might not work.
Gradle 9.9.2 and AGP 9.5.2 are above both maxima. This is a compatibility statement, not a version, so no row moves; it is
gap G2, the gap fallback F2 exists for.

## 2. Reading applied (the SC-5 method of U-060)

- **Primary, binding:** the Gradle 9.9.2 compatibility page and the AGP 9.5 release notes (minimum Gradle, minimum JDK, Build
  Tools, maximum API level).
- **Secondary, checks:** the Kotlin Gradle plugin table (`https://kotlinlang.org/docs/gradle-configure-project.html`), the KSP
  and Dagger release notes, the Robolectric compatibility table (`https://robolectric.org/compatibility_table/`).

No triple of Gradle, AGP and Kotlin is listed as supported at stable versions by all three vendors. The research's "newest
triple that sits inside every published range" (Gradle 9.7.0 + AGP 9.3.1 + KGP 2.4.21, research section 3.2 point 2) is
**contradicted** (design A17, D3 Context): the Gradle 9.7.x page, as read for U-060, lists Kotlin only "through 2.4.20-Beta1"
and AGP "9.0 through 9.4.0-alpha03". It is not used as evidence. **F2 is "inside Kotlin's range", never "inside every range"**
(FD-VAL-004).

## 3. Statements relied on (C1 to C21)

"In the research" says how the research carries the statement. The supplement column gives the planning-date re-read where the
plan relies on the row. No citation was found to say something else than the research says.

| # | Statement (the research's text) | URL | In the research | Supplement, 2026-11-21 (label) |
|---|---------------------------------|-----|-----------------|--------------------------------|
| C1 | "A JVM version between 17 and 27 is required to execute Gradle." Java 25: toolchains 9.1.0, running Gradle "9.1.0 and after" | https://docs.gradle.org/current/userguide/compatibility.html | partly quoted | Q-3, `https://docs.gradle.org/9.9.2/userguide/compatibility.html`: `25 \| 9.1.0 \| 9.1.0 and after` (table value); JVM 17 to 27 to run Gradle, 28 and later not yet supported (stated fact) |
| C2 | "Gradle is tested with Kotlin 2.0.0 through 2.5.0-Beta1." "Gradle is tested with Android Gradle Plugin 9.0 through 9.5.0-alpha10." | same | quoted | Q-3: the same two ranges (stated facts) |
| C3 | AGP to Gradle minimums: 9.5: 9.6.0; 9.4: 9.6.0; 9.3: 9.5.0; 9.2: 9.4.1; 9.1: 9.3.1; 9.0: 9.1.0 | https://developer.android.com/build/releases/about-agp | values read from a table | Q-4: `9.5 \| 9.6.0` (table value) |
| C4 | "The maximum API level that Android Gradle plugin 9.5 supports is API level 37." Build Tools minimum and default 36.0.0; JDK minimum 17 | https://developer.android.com/build/releases/agp-9-5-0-release-notes | partly quoted | Q-4: Gradle `9.6.0 \| 9.6.0`, Build Tools `36.0.0 \| 36.0.0`, JDK `17 \| 17` (table values); maximum API level 37 (stated fact) |
| C5 | Minimum AGP for API 37.0: 9.1.1; 36.1: 8.13.0; 36: 8.9.1. AGP 9.0's maximum is API 36.1 | https://developer.android.com/build/releases/about-agp ; https://developer.android.com/build/releases/agp-9-0-0-release-notes | values read from a table | not requested (used only by the N-6 move) |
| C6 | AGP 9.0 has a "runtime dependency on Kotlin Gradle plugin (KGP) 2.2.10 ..."; "built-in Kotlin requires KGP 2.2.10 or higher"; the POMs of 9.5.1 and 9.5.2 still depend on `kotlin-gradle-plugin:2.2.10` | https://developer.android.com/build/releases/agp-9-0-0-release-notes | partly quoted; POM values read from the artifact | Q-13 to Q-17: KGP row `2.2.10 / 2.2.10` on 9.1 and 9.2 only (table value) |
| C7 | KGP 2.4.20 to 2.4.21: Gradle 7.6.3 to 9.7.0, AGP 8.5.2 to 9.3.1. "You can also use Gradle and AGP versions up to the latest releases, but ... you might encounter deprecation warnings or some new features might not work." | https://kotlinlang.org/docs/gradle-configure-project.html | partly quoted (elided) | Q-5: `2.4.20–2.4.21 \| 7.6.3–9.7.0 \| 8.5.2–9.3.1` (table value) and the caution (stated fact) |
| C8 | Kotlin 2.3.0 added Java 25 support; 2.4.0 added Java 26 | https://kotlinlang.org/docs/whatsnew23.html ; https://kotlinlang.org/docs/whatsnew24.html | values read | not requested |
| C9 | KSP since 2.3.0: "KSP version is no longer tied to the Kotlin compiler version"; 2.3.10 fixes R-class resolution with AGP 9 built-in Kotlin; 2.3.12 raises the minimum AGP to 8.12.0; 2.3.14 is tested against AGP base 9.3.0-alpha01 | https://github.com/google/ksp/releases ; https://raw.githubusercontent.com/google/ksp/2.3.14/gradle/libs.versions.toml | partly quoted; values read from repository files | Q-6: 2.3.14 lists six fixes or additions inside KSP, among them the fix for the concurrent-run regression; 2.3.13 carries a section "Defect in release" (issue 3286) (stated facts) |
| C10 | Hilt 2.59: "if you use the Hilt Gradle Plugin, AGP 9 is now a requirement along with AGP 9's own requirements like Gradle 9.1+" | https://github.com/google/dagger/releases/tag/dagger-2.59 | quoted | Q-7: 2.60.1 lists two bug fixes, issues 5203 and 5204, and no AGP or Gradle statement (stated fact) |
| C11 | Hilt 2.59.2 fails on Kotlin 2.4 metadata: "Provided Metadata instance has version 2.4.0, while maximum supported version is 2.3.0"; 2.60: "Updated Kotlin version to 2.3.21" | https://github.com/google/dagger/issues/5190 ; https://github.com/google/dagger/releases/tag/dagger-2.60 | quoted | Q-7, as C10 |
| C12 | "Dagger's KSP support is stable as of Dagger 2.60+ and KSP 2.3.9+." | https://dagger.dev/dev-guide/ksp | quoted | not requested |
| C13 | Hilt 2.60: "Multidex support is removed. minSDK for Hilt is now 23, matching AndroidX"; the AAR manifest of 2.60.1 still says 14 | https://github.com/google/dagger/releases/tag/dagger-2.60 | quoted; manifest value read from the artifact | Q-7, as C10 |
| C14 | hilt-work 1.3.0 and 1.4.0: minSdk 23, minCompileSdk 34, minimum AGP 8.1.1; the 1.4.0 POM depends on hilt-android 2.59 and work-runtime 2.3.4 | https://dl.google.com/dl/android/maven2/androidx/hilt/hilt-work/1.4.0/hilt-work-1.4.0.aar | values read from the artifact | not requested |
| C15 | Robolectric 4.18: "Support for SDK 23 has been removed. The minimum supported SDK is now 24, matching AndroidX"; 4.18 runs 24 to 37 | https://github.com/robolectric/robolectric/releases/tag/robolectric-4.18 ; https://robolectric.org/compatibility_table/ | partly quoted | Q-8: `4.18 \| 24 → 37 \| 9.8.2 \| 9.5.0` (table value); 4.18.1 notes: content providers are now installed for lazily created applications (stated fact) |
| C16 | SDK 36 and 37 need Java 21; "When running tests on Java 17 or higher, the JVM requires --add-opens flags"; sandbox ASM 9.11.1 | https://robolectric.org/compatibility_table/ ; https://robolectric.org/getting-started/ | partly quoted | Q-8: Java 21 for API 37 (table value); the 4.18.1 notes name no JDK flag change (stated fact) |
| C17 | JaCoCo 0.8.14 "officially supports Java 25"; 0.8.16 "officially supports Java 27", experimental Java 28, ASM 9.11.1 | https://www.jacoco.org/jacoco/trunk/doc/changes.html | quoted | Q-11: Release 0.8.16 (2026/10/24), the same content; no filter change listed (stated facts) |
| C18 | WorkManager 2.12.0: "The minSdk has been updated from API 23 to API 24" | https://developer.android.com/jetpack/androidx/releases/work | quoted | not requested (S4) |
| C19 | Lifecycle 2.11.1 AARs: minSdk 23, minCompileSdk 34, minimum AGP 8.1.1 | https://dl.google.com/dl/android/maven2/androidx/lifecycle/lifecycle-runtime-android/2.11.1/lifecycle-runtime-android-2.11.1.aar | values read from the artifact | not requested (S4) |
| C20 | AGP 9.5.0-alpha08 fixed "Warning in generateReleaseRFile task when using JDK 25" (issue 553121473) | https://developer.android.com/build/releases/agp-9-5-0-release-notes | quoted | not requested |
| C21 | Coroutines 1.11.0: "Kotlin was updated to 2.2.20" | https://github.com/Kotlin/kotlinx.coroutines/releases/tag/1.11.0 | quoted | not requested (S4) |

Further items the plan relies on: Q-1 and Q-2, Gradle 9.9.2 (checksums): `gradle-9.9.2-bin.zip`
`971fcd7150ca4ba04852c0b2ca0d2d0ab9468e14b03473eab19528809914c76b` and `gradle-9.9.2-wrapper.jar`
`621008afc4f5d59357fcf06ffa644dd5aade5e091bdc363742710445f73cdaf8`, from
`https://downloads.gradle.org/distributions/gradle-9.9.2-bin.zip.sha256` and
`https://downloads.gradle.org/distributions/gradle-9.9.2-wrapper.jar.sha256` (the `services.gradle.org` address redirects
there), both equal to `https://gradle.org/release-checksums/`. Q-9 (stated facts): Byte Buddy's release notes, version 1.17.5
(30 March 2025), say ASM was updated to 9.8 to support Java 25; the Mockito 5.24.0 entry is silent on Java 25. Q-10 (stated
fact): `ubuntu-22.04` is listed without a deprecation note. Q-12 (stated fact): a single `wrapper` run updates
`gradle-wrapper.properties` only; the task must be run a second time for all files.

## 4. Residual gaps (design D3), their detection and the planning-date re-read

The column "Symptom seen" was filled at S2-I14.

| Gap | What the sources say | Detection | Re-read on 2026-11-21 | Symptom seen |
|-----|----------------------|-----------|-----------------------|--------------|
| G1 | The Gradle 9.9 page tests AGP "9.0 through 9.5.0-alpha10" (C2); AGP 9.5.2 is beyond that pre-release bound | Build plus `--warning-mode all`; any AGP-originated error | Q-3, stated fact at the versioned URL: the same range; holds | None. No AGP-originated error at I3 to I13. Gradle's only deprecations are the `propName = value` assignments of the build files (debt) |
| G2 | KGP 2.4.21 is fully supported only up to Gradle 9.7.0 and AGP 9.3.1 (C7) | KGP-originated warnings (debt) or errors (trigger) | Q-5, table value `2.4.20–2.4.21 \| 7.6.3–9.7.0 \| 8.5.2–9.3.1` and the page's caution; holds; F2 is the fallback for it | No error of the Kotlin plugin; F2 not triggered. Two side effects of Kotlin 2.4.21: with `--warning-mode all` the compiler's warnings appear in another form and incompletely (ruling 141), and five generated classes are new (ruling 140) |
| G3 | KSP 2.3.14 is tested against AGP base 9.3.0-alpha01 (C9) | KSP tasks pass, and the KSP generated-file list equals the S2-I0 list (116 files at `<start>`) | Q-6, stated fact: six KSP-internal fixes and additions, no AGP statement; holds | None. The KSP file list equals I0's 116 files at every increment |
| G4 | The Hilt Gradle plugin 2.60.1 has no statement for AGP 9.5 or Gradle 9.9 (research section 3.2 point 4) | `hiltJavaCompileDebug`, the ASM transform, Hilt tests, R8 C-2 | Q-7, stated fact: two bug fixes (issues 5203, 5204), no AGP or Gradle statement; holds | The Hilt tasks, the ASM transform and the Hilt tests pass. The generated component is no longer in its `fastInit` form, in debug and release alike; cause not established; start time not measured (IC-4) |
| G5 | AGP 9.5.2 has no release notes (research section 6.1) | Build; F1 | Q-4, stated fact: the 9.5 notes have no entry for 9.5.2 and neither Android page names it; holds | None. The new R8 lists nine more seeds, abstract methods of WorkManager classes (ruling 130) |
| G6 | Robolectric 4.18.1 on JDK 25 without flags is not re-tested (research section 6.7) | D7 | Q-8, table value `4.18 \| 24 → 37 \| 9.8.2 \| 9.5.0`; the 4.18.1 notes (stated fact) name no JDK flag change; holds | None: no `--add-opens` flag is needed at SDK 24, 29 and 35. The provider that Robolectric 4.18.1 brings (Conscrypt 2.8.0) no longer supports TLS 1.0 and 1.1; the tests were repaired first (I7a) |

## 5. Fallbacks (plan section 2.4)

A warning is debt, never a trigger. When a trigger is met the developer records the error verbatim, restores the increment and
stops (the orchestrator's ruling). F1 AGP 9.5.2 to 9.5.1; F2 Gradle 9.9.2 to 9.7.0 and AGP to 9.3.1 (inside Kotlin's range); F3
KSP 2.3.14 to 2.3.12, never 2.3.13; F4 Kotlin stays 2.3.21, Hilt 2.60.1 kept; F5 Robolectric 4.18.1 to 4.17. Never taken: a JDK
change, a version below today's, a pre-release. The state per increment is in the implementation log.

**Closing statement (S2-I14).** F1 to F5: not triggered. Evidence: `I<k>-warnings.txt`, and from I6 on `I<k>-kotlin-warnings.txt`. The first attempt at I7 stopped on the TLS
tests; F5 was considered and declined (ruling 148), because its trigger was not met.

## 6. Ordering constraints

| Edge | Source | Order it decides | If the statement does not hold |
|------|--------|------------------|--------------------------------|
| AGP 9.5 needs Gradle 9.6.0 or newer | C3; Q-4 table value `9.5 \| 9.6.0` | I1 before I3 | D13: stop before I1 |
| Gradle 9.9 tests AGP 9.0 | C2; Q-3 | I1 can build on AGP 9.0.1 | D26 detects it |
| KSP is independent of the Kotlin version since 2.3.0 | C9 | I2 before I5 | D54: the pre-specified reorder |
| An older KSP under a newer AGP is the riskier pairing (2.3.10 fixed R-class resolution with AGP 9 built-in Kotlin) | design S2 table, C9 | I2 before I3 | an order choice; the build detects |
| Hilt 2.60 is built with Kotlin 2.3.21 | C11 | I4 before I5 | D59, D35 |
| Kotlin 2.4 metadata needs Hilt 2.60 (Hilt 2.59.2 fails on it) | C10, C11 | I5 after I4 | F4 |
| androidx.hilt 1.3 and newer need minSdk 23 | C14 | I6 after S1 | S1 is done |
| Robolectric 4.18 runs no test below SDK 24 | C15; Q-8 | I7 after S1 | S1 is done |
| JaCoCo last among build changes, so a coverage change from JaCoCo itself is isolated | design S2 table | I12 after I11 | none |
