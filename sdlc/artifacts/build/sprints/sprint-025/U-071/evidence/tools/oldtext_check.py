"""U-071 start-state text check (plan section 3, row D6): every old_string the plan edits or mutates must occur
exactly the expected number of times. usage (from the repository root): python -I -X utf8 oldtext_check.py [root]
Files are read with CRLF folded to LF (the working tree is CRLF for most files under core.autocrlf=true).
Prints 'OK|BAD <id> <file> count=<n> expected=<m>' per entry and 'ALL OK' or 'MISMATCH <k>'; exit 1 on any mismatch."""
import os, sys
root = sys.argv[1] if len(sys.argv) > 1 else '.'
B, A, C, L = 'build.gradle', 'app/build.gradle', '.github/workflows/ci.yml', 'sdlc/artifacts/engagement/code-location.md'
S = 'app/src/main/java/com/zegoggles/smssync/'
BW, RW = S + 'service/BackupWorker.kt', S + 'service/RestoreWorker.kt'
CHK = 'currentCoroutineContext().ensureActive()'
E = [
 ('E2', B, "        classpath 'com.google.devtools.ksp:com.google.devtools.ksp.gradle.plugin:2.3.6'\n", 1),
 ('E3', B, "        classpath 'com.android.tools.build:gradle:9.0.1'\n", 1),
 ('E4.1', B, "        classpath 'com.google.dagger:hilt-android-gradle-plugin:2.59.2'\n", 1),
 ('E4.2', A, "    implementation 'com.google.dagger:hilt-android:2.59.2'\n", 1),
 ('E4.3', A, "    ksp 'com.google.dagger:hilt-compiler:2.59.2'\n", 1),
 ('E4.4', A, "    testImplementation 'com.google.dagger:hilt-android-testing:2.59.2'\n", 1),
 ('E4.5', A, "    kspTest 'com.google.dagger:hilt-compiler:2.59.2'\n", 1),
 ('E5.1', B, "        classpath 'org.jetbrains.kotlin:kotlin-gradle-plugin:2.3.21'\n", 1),
 ('E5.2', A, "    implementation 'org.jetbrains.kotlin:kotlin-stdlib:2.3.21'\n", 1),
 ('E6.1', A, "    implementation 'androidx.hilt:hilt-work:1.2.0'\n", 1),
 ('E6.2', A, "    ksp 'androidx.hilt:hilt-compiler:1.2.0'\n", 1),
 ('E7.1', A, "'org.robolectric:robolectric:4.15.1'", 1),
 ('E7.2', A, "// U-005: The --add-opens jvmArgs block that was added as a stopgap for Robolectric 4.3.1\n"
             "// incompatibility with JDK 17 has been removed. Robolectric 4.15.x handles JDK 17-25\n"
             "// natively and no longer requires these JVM flags (re-verified on JDK 25 in U-060).\n", 1),
 ('E7.3-anchor', A, "            includeAndroidResources = true\n", 1),
 ('E8', A, "'org.mockito:mockito-core:5.18.0'", 1),
 ('E9', A, '"com.google.truth:truth:1.4.4"', 1),
 ('E10', A, "'com.icegreen:greenmail-junit4:2.1.3'", 1),
 ('E11', A, "'com.google.auto.service:auto-service:1.0'", 1),
 ('E12', A, 'toolVersion = "0.8.14"', 1),
 ('E13.1', C, "        uses: actions/checkout@v4\n", 1),
 ('E13.2', C, "        uses: actions/setup-java@v4\n", 1),
 ('E13.3', C, "        uses: actions/cache@v4\n", 2),
 ('E13.4', C, "      # Gradle 9.5 / AGP 9.0 run on JDK 17+; this project builds and tests on JDK 25, declared in\n"
              "      # gradle/gradle-daemon-jvm.properties. AGP 9.0 requires SDK Build Tools >= 36.0.0.\n", 1),
 ('E13.5', C, "      # AGP 9.0 needs Build Tools 36.0.0 (the runner image ships it today; this guards against image drift).\n", 1),
 ('E14.1', B, "        // U-060: Gradle 9.5.1 / AGP 9.0.1 / KGP 2.3.21 run the build on JDK 25 (app bytecode stays 17).\n"
              "        // AGP 9.0 needs Gradle >= 9.1.0, JDK >= 17, KGP >= 2.2.10, SDK Build Tools >= 36.0.0\n"
              "        // (developer.android.com/build/releases/agp-9-0-0-release-notes).\n", 1),
 ('E14.2', B, "        // U-060: KGP 2.3.21 (AGP 9 built-in Kotlin needs >= 2.2.10; declared here so a KGP newer than\n"
              "        // AGP's runtime 2.2.10 is used). 2.4.x is excluded: Hilt 2.59.2 cannot read Kotlin 2.4 metadata.\n", 1),
 ('E14.3', B, "        // U-057/U-060: KSP replaces kapt for Hilt. KSP 2.3.x is KSP2-only and the first line (2.3.1+)\n"
              "        // with AGP 9 built-in Kotlin support; 2.3.6 includes the Windows KSP2 recompilation fix.\n", 1),
 ('E14.4', B, "        // U-022/U-060: Hilt Gradle plugin (must precede app/build.gradle application of\n", 1),
 ('E14.5', B, "        // dependencies in app/build.gradle. 2.59.x is the first Hilt line with AGP 9 support.\n", 1),
 ('E14.6', A, "// U-060: the standalone Kotlin Android plugin application was removed - AGP 9 provides built-in Kotlin (KGP 2.3.21 on the root classpath).\n", 1),
 ('E14.7', A, "// U-060: KSP 2.3.6 (KSP2-only) matches the Kotlin 2.3.x line and supports AGP 9 built-in Kotlin.\n"
              "// Hilt 2.59.2 supports KSP for mixed Java+Kotlin source modules and requires AGP 9.\n", 1),
 ('E14.8', A, "    // U-057/U-060: kotlin-stdlib matches the Kotlin Gradle plugin (2.3.21).\n", 1),
 ('E14.9', A, "' // U-060: ASM 9.8 reads Java 25 class files. U-068: no test is configured below the minSdk of 24.\n", 1),
 ('E14.10', A, "' // U-060: bundles ByteBuddy 1.17.5 (Java 25)\n", 1),
 ('E14.11', A, "    // U-060: Hilt 2.59.2 (plugin, runtime, compiler, testing all identical) - AGP 9 + Kotlin 2.3.x + KSP2.\n", 1),
 ('E14.12', A, '" // U-060: first release with official Java 25 support\n', 1),
 ('E14.13', L, "| Build system | Gradle 9.5.1 (wrapper: `./gradlew`), running on **JDK 25** (see Build Environment) |\n", 1),
 ('E14.14', L, "| Android Gradle Plugin | 9.0.1 (`com.android.application`, built-in Kotlin); Kotlin 2.3.21, KSP 2.3.6, Hilt 2.59.2 |\n", 1),
 ('E14.15', L, "| Build tools | 36.0.0+ (AGP 9.0 minimum) |\n", 1),
 ('M-1', BW, "                " + CHK + "\n", 1),
 ('M-2', RW, "                    " + CHK + "\n\n                    val item = msgs[currentRestoredItem]\n", 1),
 ('M-3', RW, "                    " + CHK + "\n\n                    val values = items[currentRestoredItem]\n", 1),
 ('R9.1', S + 'activity/MainViewModel.kt', "    @ApplicationContext private val context: Context", 1),
 ('R9.2', S + 'scheduler/WorkManagerScheduler.kt', "    @ApplicationContext private val context: Context", 1),
 ('R9.3', S + 'service/SharedPreferencesCheckpointStore.kt', "    @ApplicationContext private val context: Context", 1),
 ('R9.4', S + 'service/WorkerEngineFactory.kt', "    @ApplicationContext private val context: Context", 1),
]
bad = 0
for i, f, old, want in E:
    text = open(os.path.join(root, f), encoding='utf-8', newline='').read().replace('\r\n', '\n')
    n = text.count(old)
    bad += n != want
    print(f"{'OK ' if n == want else 'BAD'} {i} {f} count={n} expected={want}")
print('ALL OK' if not bad else f'MISMATCH {bad}')
sys.exit(1 if bad else 0)
