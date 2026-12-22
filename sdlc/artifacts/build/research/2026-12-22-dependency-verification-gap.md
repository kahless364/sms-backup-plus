# Dependency verification: eight metadata files had no checksum on file

Made by the orchestrator on 2026-12-22. Decision appendix, Record 26 (the product owner's decision "Add after
independent check (Recommended)" and ruling 80). This record is the evidence for the maintenance commit that adds eight
entries to `gradle/verification-metadata.xml`. It belongs to no story.

## What happened

- Story U-070's final gate was started on 2026-12-22 and stopped after 18 seconds, while Gradle was configuring the
  project: "Dependency verification failed for configuration 'classpath'", four artifacts with no checksum in
  `gradle/verification-metadata.xml`. Nothing had changed in the build files since the last successful gate on
  2026-11-21.
- No build had run on this machine for 31 days. Gradle removes cached dependencies that were not used for 30 days. On
  the first build after that, the dependencies were downloaded again and their raw metadata files (`.pom`, `.module`)
  were read and verified. The verification file has `verify-metadata` on; eight such files had never been recorded.
- A second ordinary build a few minutes later passed without any change. Gradle verifies a raw metadata file when it
  reads it, and it reads it only when the parsed form is not yet in its cache. So the gap shows only on a cold cache
  (a new machine, a CI runner, or this machine after the next expiry), and a writer pass on a warm cache cannot see it:
  the project's usual writer pass, run in full, added one entry; the same pass with `--refresh-dependencies` added
  eight.

## The eight entries

All eight are parent POMs or BOM metadata of libraries the build already resolves. None is a code artifact. "Local"
is the file in Gradle's cache, downloaded on 2026-12-22; "published" is the content of the checksum file that Maven
Central serves next to the artifact (`https://repo1.maven.org/maven2/<group path>/<name>/<version>/<file>.sha1` and
`.sha256`), fetched separately on the same day. The SHA-256 in the verification file is the one Gradle's writer
recorded; it equals the local file's.

| Component | File | SHA-256 recorded | Local SHA-1 | Published SHA-1 | Published SHA-256 |
|-----------|------|------------------|-------------|-----------------|-------------------|
| `com.google.guava:guava-parent:33.2.1-android` | `guava-parent-33.2.1-android.pom` | `5af287a2deb741f38c24a0b390a7a388faee5d7cf0edc4c7b7b98559a5f29fbf` | `890af09543e458b452e9fe425d1419230e2fa750` | equal | none published |
| `com.google.guava:guava-parent:33.3.1-jre` | `guava-parent-33.3.1-jre.pom` | `55441db27e8869dfefe053059bdf478bdc7e95585642bf391f0023345fd56287` | `94729a0ed1dc35f623edd13afa6c1c2fe9a15d7c` | equal | none published |
| `com.google.guava:guava-parent:33.4.8-jre` | `guava-parent-33.4.8-jre.pom` | `a03c5199a1be14443df7fd40ba8673b1c6aae04deef6688ce7d573ea489e3a20` | `59c58a0aeeae9d89b4ab534645dbffe7038843bf` | equal | none published |
| `org.jetbrains.intellij.deps.kotlinx:kotlinx-coroutines-bom:1.8.0-intellij-14` | `kotlinx-coroutines-bom-1.8.0-intellij-14.pom` | `1d41634d229b1ef886b0483a17e4b6db936b4643f9401ab34be51609cfba603d` | `acc5cf0109a8a795dfc06d0b8abae9b9a82e3d62` | equal | equal |
| `org.jetbrains.kotlinx:kotlinx-coroutines-bom:1.8.0` | `kotlinx-coroutines-bom-1.8.0.pom` | `1239e9dbe1397cd5971342956b2511bc3ace7b641842e4372a088dcfa8b9ad55` | `ffe074f050e215c80d7d76f740f8c1095a8da403` | equal | equal |
| `org.junit:junit-bom:5.10.2` | `junit-bom-5.10.2.module` | `de23b114b3e4119a8fe6eb17bed5a3852816698bace67071579d6d927ebb080a` | `ce536748a853ae6ac09e7815fce0678a96cff778` | equal | equal |
| `org.junit:junit-bom:5.11.0-M2` | `junit-bom-5.11.0-M2.module` | `86477abcf490d6ca059aa9973cb108d22a506f49d1a5569bb32cc6cbf43c2cce` | `4546561225def9f7f99c7c1abc3828dec51aad2a` | equal | equal |
| `org.junit:junit-bom:5.9.2` | `junit-bom-5.9.2.module` | `ab137ba5a8e32c9b066bf9126a1c76dd5614b724ba5c0b02549772b5e9f4cf1f` | `911eb82319eec8e880e4d32ab4da7323837dfc00` | equal | equal |

For the three Guava parent POMs Maven Central publishes no `.sha256` file; their published SHA-1 equals the local
file's, and the recorded SHA-256 is that same local file's.

## Checks

| Check | Result |
|-------|--------|
| Additions-only comparison of the file before and after (parsed, not textual): the configuration block (`verify-metadata` true, `verify-signatures` false, the two trusted patterns) | Equal |
| Entries before / after | 1,460 / 1,468: 8 added, 0 removed, 0 altered, 0 existing entries given an extra trusted value |
| `git diff --numstat` of the file | 34 lines added, 0 removed |
| Enforcing run (no writer mode) with a forced refresh, `./gradlew --refresh-dependencies help` | Before the change this is the case that fails; after it: `BUILD SUCCESSFUL` |
| Enforcing run of the full gate | Story U-070's final gate, run after this commit |

## What it does not cover

- The comparison shows that the downloaded files are the ones Maven Central publishes today. It does not show who
  published them; the build does not check signatures (`verify-signatures` is off, unchanged).
- Entries for files that only another configuration, another operating system or a later Gradle or plugin version
  reads on a cold cache may still be missing. The forced-refresh dry run resolves every resolvable configuration of
  the project as it stands; the toolchain story (U-071) changes the plugin and library set and runs its own writer
  passes. Its developer and later ones are told: a writer pass that is meant to be complete uses
  `--refresh-dependencies`.
- The hosted checks were not run (the product owner decided on 2026-12-22 not to open a pull request yet). They start
  from a cold cache and are the next place such a gap would show.
