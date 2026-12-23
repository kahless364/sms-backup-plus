---
artifact_type: implementation-log
story_id: "U-072"
verdict: "PASS"
agent: "Developer"
timestamp: "2026-12-23T18:55:17Z"
files_changed: 6                  # S3-I1 1, S3-I2 1, S3-I3 3, S3-I4 1
files_created: 0
tests_added: 0
tests_passing: 879
---

# Implementation Log: U-072

- START=16b6148f1daaf2c072f6c025685fe848d9ae21ae

Plan: `sdlc/artifacts/build/sprints/sprint-025/U-072/plan.md` (iteration 1 with Amendment A1). Evidence:
`sdlc/artifacts/build/sprints/sprint-025/U-072/evidence/`. Raw logs stay in the work folder. "Row D<n>" is a row of the plan's
section 10. Times are UTC. The log's last line names the next step.

## Session A: S3-I0, S3-I1

### S3-I0 step 1: tools

Extracted from the plan at 2026-12-23T16:35:05Z with the plan's command: `check72.py` `f32da07009778f983e0bc7f1dcc5acdc3fcf1790`,
`s72.sh` `0edb2b2402ab9385a6b2e3a2647204cf15b98c98`. Both equal section 6.2.

### S3-I0: start conditions (evidence: `I0-start.txt`, `I0-sdk.txt`, `I0-version.txt`; read 2026-12-23T16:35:21Z)

| Condition | Check and result |
|-----------|------------------|
| SC-1 U-071 done | `status: done`. Its S2-I14 commits: `d39a5592`, `1093dc21` (fix), `b83a2ba8` (I14b). AGP 9.5.2 (`build.gradle:10`), Robolectric 4.18.1 (`app/build.gradle:160`), Gradle 9.9.2 (`gradle/wrapper/gradle-wrapper.properties:4`); `compileSdkVersion 35` still on `app/build.gradle:21` |
| SC-2 U-068 done | `status: done`; `minSdkVersion 24` (`app/build.gradle:24`); no test below 24 (`below-24-exit=1`); `reports.junitXml.required = true` (`build.gradle:30`) |
| SC-3 platform | `platforms/android-37.0` present, `Pkg.Revision=2`, `ApiLevel=37.0`, `android.jar` present; `build-tools/36.0.0` present. Revision 2 confirmed as the newest stable package on 2026-11-21 (research record `2026-11-21-latest-stable-versions.md`, section 4.2, from the vendor's package list; the plan's F2). The command-line tools are installed too (Scope Concern 9); not used |
| SC-4 start | commit `16b6148f` (the START line above); `@Test` count 881; two `@Ignore` lines (`AppTest.java:13`, `AuthPreferencesTest.java:1079`) |
| SC-5 nobody else builds | `gstate` empty; nothing before `porcelain-end` |
| SC-6 commits | one local commit per increment by explicit path, no push (Record 17) |
| SC-7 device steps | the orchestrator's; none run |

Levels: 35, 24, 35, `versionCode 1602`; vendored module 35; `-Werror` on line 203; no `buildToolsVersion` or `sdkDownload` line. JDK: `toolchainVersion=25`,
"Daemon JVM" cites `gradle/gradle-daemon-jvm.properties`. All six "before" blobs equal section 5, in HEAD and in the tree. Verification file: 995 components,
1,816 artifacts (blob `8659ed49`). Lint baseline: 26 entries. `tools=ok`.

### S3-I0: runs

| Run | Command (all through `grun`) | Started | Seconds | Result |
|-----|------------------------------|---------|---------|--------|
| `I0-version` | `--version` | 16:35:39 | 1 | `net=ok exit=0` |
| `I0-wm` | `--warning-mode all clean :app:assembleDebug` | 16:35:49 | 49 | `net=ok exit=0` |
| `I0-gates` | `clean`, the four gates, `:app:jacocoTestReport` | 16:36:49 | 127 | `net=ok exit=0` |
| `I0-lint` | `:app:lintDebug` | 16:39:28 | 38 | `net=ok exit=1` (pre-existing, expected) |

### S3-I0: figures (evidence: `I0-*`)

- JUnit: 94 files, 881 tests, 0 failures, 0 errors, 2 skipped. Coverage: `cov-floors-exit=0`, 18 rules; `activity` 198 (bound 188, `bound-exit=0`); `preferences` 448; 452 class lines.
- Compiler warnings from the gate log: Kotlin 31 (`kwarn-exit=0`), javac none in `:app` main code (`javac-exit=0`). Gradle's own: 7 kinds (`I0-warnings-all.txt`), debt.
- Debug APK: 537 entries, 23 dex files, no `.so`, SHA-256 `69c5d65fee73a6f88518e05fe0f6f399027ca00b2530928cdb84eaebf4682b1f`, the same as U-071's last. Release APK: 517 entries, 1 dex file, no `.so`,
  SHA-256 `6c0e818b056aed0317c8177e63553ea59828b2f644b8c93862eb923ff91bf963`. `vcs exit=0`: the version-control entry has the expected form.
- R8: 48 kept names in the contract prefixes, 28 configuration sections, `rules-exit=0`, `closure-exit=0`, `min_api: 24`; `backup-exclude=4`.
- Manifest invariants for both variants: `fgs=1 init=0 bbr-exported=1 bbr-action=1 merged-fgs=1 merged-init=0 merged-bbr=2 merged-min=1 merged-target=1`.
- Lint at 35: 33 errors, 18 filtered, 8 baseline entries not found; the ids equal U-071's last record (`I13-lint-ids.txt`), row D14 not fired. The ids are counted from the XML report
  `app/build/reports/lint-results-debug.xml`, as the plan says. Command `find app/build -name 'lint-results-debug*'` returned:
  `app/build/intermediates/lint_intermediate_text_report/debug/lintReportDebug/lint-results-debug.txt`, and `lint-results-debug` as `.html`, `.sarif`, `.txt`, `.xml` under `app/build/reports/`.
  So a text report exists too, where AC-1 (g) expects it.

No commit for S3-I0. Rows fired: none.

### S3-I1 steps 1 to 3: edit, gate, comparison

E1 applied: `app/build.gradle` `38384de434ed5958e4ac6425f44134cd1106d205` to `c017a4d9b47745f1377db91ea7f61d831743c639`, numstat `1 1`; levels 37, 24, 35, 1602, vendored 35.

`I1-gates` started 16:40:55, ended 16:44:04 (189 s), `net=ok exit=0`: 881 tests, 0 failures, 0 errors, 2 skipped; `cov-floors-exit=0`; Kotlin 31 warnings, `kwarn-exit=0`; `javac-exit=0`; `rules-exit=0`, `closure-exit=0`.
It compiles at 37 and no compiler warning is new. The verification file is unchanged (`8659ed49`).

Comparison (`I1-compare.txt`): **`bad=4 good=27`, planned `bad=0 good=31`.** The four are `crcdiff-exit=1` and `content-*` for each of the two APKs. All other checks are 0: totals, cases, count, coverage (`activity` 198, no line changed),
class list 452, kept names, seeds, usage, configuration (`ALL EQUAL`), mapping without header, entry lists, KSP files, services, backup descriptor, merged manifests (byte-equal), packaged manifests (eight `EXPECTED` lines, the four values in each APK), `vcs`, invariants, no `.so`.

### STOP: row D8 (entries differ beyond the manifest)

```
CHANGED classes22.dex d7ddc1c8 113604 -> 642c5975 129304                    (debug)
CHANGED assets/dexopt/baseline.prof 7d7f0e6c 1405 -> 3979437d 1400          (release)
CHANGED classes.dex 28b65d14 2436188 -> 398595ce 2436172                    (release)
```

APKs at 37: debug SHA-256 `bfeda8140111cbf9ba27966a6b7d938d892270b2673e5a31e576b494a73521c6`, release `13ae5d912666b2710ea9878865334b9f532c1e5357fa1491e467e6f2105c7080`.

Diagnosis with `dexwhy I1` (no Gradle). Outcomes in the terms of 4.1:

**Debug: new outside reference.** 111 new classes, each with one new `<clinit>` (list below); no class or method that was there before is gone or changed. Verbatim references:
```
+class Landroid/text/style/TtsSpan$SemioticClassBuilder;
+class Ljava/security/spec/NamedParameterSpec;
```

**Release: changed code, no new outside reference.** Two method references are gone, one method differs. Verbatim:
```
-method Lorg/xmlpull/v1/XmlPullParser;->getAttributeCount()I
-method Lorg/xmlpull/v1/XmlPullParser;->getAttributeValue(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
    - invoke-interface {v4}, Lorg/xmlpull/v1/XmlPullParser;.getAttributeCount:()I
    - invoke-interface {v4, v0, v1}, Lorg/xmlpull/v1/XmlPullParser;.getAttributeValue:(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
    + invoke-interface {v4}, Landroid/util/AttributeSet;.getAttributeCount:()I
    + invoke-interface {v4, v0, v1}, Landroid/util/AttributeSet;.getAttributeValue:(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
STOP changed code: Luc0; '<init>' '(Landroid/content/res/Resources;I)V'
```

Facts looked up afterwards, read-only, for the orchestrator's decision:
- `uc0` is `com.zegoggles.smssync.activity.PreferenceTitles` (`mapping.txt`).
- `javap`: `XmlResourceParser` extends the same three interfaces at both levels, in another order: `XmlPullParser, AttributeSet, AutoCloseable` at 35; `AttributeSet, AutoCloseable, XmlPullParser` at 37. `AttributeSet` declares both called methods at 35 and at 37.
- All 111 new debug classes are platform names that are in `android.jar` 37.0 and not in 35. `classes22.dex` held 716 classes with platform names already at 35 (827 now). The one new class whose body was read, `android.app.TaskLocation`, is synthetic and its `<clinit>` only throws `NoClassDefFoundError`.

Not established: the cause of `baseline.prof`'s change; where the two new debug references are used; the bodies of the other 110 classes; and, because the tool cannot see them (plan review A1-O1), any changed static constant, array content or text with ` // `.
That these are D8/R8 stub classes for newer platform APIs, and a re-chosen interface for the same call, is the developer's reading, not a proof. Nothing is accepted here: the orchestrator decides.

New debug classes (`dexwhy`, the `STOP new:` class lines; the matching `<clinit>` lines left out):
```
Landroid/adservices/ondevicepersonalization/ExecuteInIsolatedServiceRequest$OutputSpec;
Landroid/adservices/ondevicepersonalization/ExecuteInIsolatedServiceRequest;
Landroid/adservices/ondevicepersonalization/ExecuteInIsolatedServiceResponse;
Landroid/app/InfeasibleActivityOptionsException;
Landroid/app/KeyguardManager$DeviceLockedStateListener;
Landroid/app/Notification$Metric$MetricValue;
Landroid/app/Notification$ProgressStyle;
Landroid/app/TaskLocation;
Landroid/app/appfunctions/AppFunction;
Landroid/app/appfunctions/AppFunctionException;
Landroid/app/appfunctions/AppFunctionObservation;
Landroid/app/appfunctions/AppFunctionObserver;
Landroid/app/appfunctions/AppFunctionRegistration;
Landroid/app/appfunctions/AppFunctionService;
Landroid/app/appsearch/SetBlobVisibilityRequest;
Landroid/app/backup/FullRestoreDataInput;
Landroid/app/jank/RelativeFrameTimeHistogram;
Landroid/app/permissionui/LocationButtonClient;
Landroid/app/permissionui/LocationButtonProvider;
Landroid/app/permissionui/LocationButtonProviderFactory;
Landroid/app/permissionui/LocationButtonSession;
Landroid/app/privatecompute/DataMigrationToPccService;
Landroid/app/privatecompute/MigrationException;
Landroid/app/privatecompute/PccClient;
Landroid/app/privatecompute/PccService;
Landroid/app/sdksandbox/sdkprovider/SdkSandboxClientImportanceListener;
Landroid/content/pm/SigningInfoException;
Landroid/content/pm/webapp/WebAppInstallRequest;
Landroid/content/pm/webapp/WebAppQueryRequest;
Landroid/crypto/hpke/AeadParameterSpec;
Landroid/crypto/hpke/Hpke;
Landroid/crypto/hpke/KdfParameterSpec;
Landroid/crypto/hpke/KemParameterSpec;
Landroid/crypto/hpke/Message;
Landroid/crypto/hpke/Recipient$Builder;
Landroid/crypto/hpke/Recipient;
Landroid/crypto/hpke/Sender$Builder;
Landroid/crypto/hpke/Sender;
Landroid/graphics/RuntimeColorFilter;
Landroid/graphics/RuntimeXfermode;
Landroid/graphics/pdf/component/PdfAnnotation;
Landroid/graphics/pdf/component/PdfPageObject;
Landroid/graphics/pdf/component/PdfPageTextObjectFont;
Landroid/hardware/DisplayLuts$Entry;
Landroid/hardware/camera2/MultiResolutionImageReader$OnActiveOutputSurfacesListener;
Landroid/hardware/display/VirtualDisplayConfig$BrightnessListener;
Landroid/hardware/serial/SerialPortListener;
Landroid/health/connect/ReadMedicalResourcesRequest;
Landroid/health/connect/datatypes/AlcoholConsumptionRecord;
Landroid/icu/number/SkeletonSyntaxException;
Landroid/media/MediaRouter2$DeviceSuggestionsUpdatesCallback;
Landroid/media/projection/AppContentProjectionService;
Landroid/media/projection/AppContentProjectionSession;
Landroid/media/quality/MediaQualityContract;
Landroid/media/quality/MediaQualityManager$AmbientBacklightCallback;
Landroid/media/quality/MediaQualityManager$PictureProfileCallback;
Landroid/media/quality/MediaQualityManager$SoundProfileCallback;
Landroid/media/tv/ad/TvAdManager$TvAdServiceCallback;
Landroid/media/tv/ad/TvAdService$Session;
Landroid/media/tv/ad/TvAdService;
Landroid/media/tv/ad/TvAdView$OnUnhandledInputEventListener;
Landroid/media/tv/ad/TvAdView$TvAdCallback;
Landroid/media/tv/ad/TvAdView;
Landroid/net/TetheringManager$StartTetheringCallback;
Landroid/net/TetheringManager$StopTetheringCallback;
Landroid/net/TetheringManager$TetheringEventCallback;
Landroid/net/TetheringManager$TetheringRequest$Builder;
Landroid/net/TetheringManager;
Landroid/net/dns/HttpsEndpoint;
Landroid/net/dns/HttpsRecord;
Landroid/net/http/Proxy$HttpConnectCallback;
Landroid/net/ssl/EchConfigList;
Landroid/net/ssl/EchConfigMismatchException;
Landroid/net/ssl/InvalidEchDataException;
Landroid/net/wifi/WifiManager$WifiStateChangedListener;
Landroid/nfc/cardemulation/CardEmulation$NfcEventCallback;
Landroid/os/Build$VERSION_CODES_FULL;
Landroid/os/IBinder$FrozenStateChangeCallback;
Landroid/os/PowerManager$OnThermalHeadroomChangedListener;
Landroid/os/RemoteCallbackList$Builder$InterfaceDiedCallback;
Landroid/os/flagging/AconfigPackage;
Landroid/os/flagging/AconfigStorageReadException;
Landroid/os/storage/operations/sources/OperationSource;
Landroid/os/storage/operations/targets/OperationTarget;
Landroid/ranging/RangingConfig;
Landroid/ranging/RangingManager$RangingCapabilitiesCallback;
Landroid/ranging/RangingSession$Callback;
Landroid/ranging/oob/TransportHandle$ReceiveCallback;
Landroid/ranging/oob/TransportHandle;
Landroid/security/advancedprotection/AdvancedProtectionManager$Callback;
Landroid/service/chooser/ChooserManager;
Landroid/service/chooser/ChooserSession$StateListener;
Landroid/service/messaging/AlternativeMessageTransportService;
Landroid/service/settings/preferences/SettingsPreferenceService;
Landroid/service/settings/preferences/SettingsPreferenceServiceClient;
Landroid/telephony/PhoneNumberManager;
Landroid/telephony/TelephonyCallback$CarrierRoamingNtnListener;
Landroid/telephony/satellite/SatelliteStateChangeListener;
Landroid/text/style/TtsSpan$DurationBuilder;
Landroid/view/BlurRegion;
Landroid/view/SurfaceControl$JankData;
Landroid/view/SurfaceControl$OnJankDataListener;
Landroid/view/SurfaceControl$OnJankDataListenerRegistration;
Landroid/view/SurfaceControlViewHost$LayoutParams;
Landroid/view/View$CalledFromWrongThreadListener;
Landroid/view/accessibility/AccessibilityManager$HighContrastTextStateChangeListener;
Landroid/view/accessibility/AccessibilityNodeInfo$StructuredDataInfo;
Landroid/widget/photopicker/EmbeddedPhotoPickerClient;
Landroid/widget/photopicker/EmbeddedPhotoPickerProvider;
Landroid/widget/photopicker/EmbeddedPhotoPickerProviderFactory;
Landroid/widget/photopicker/EmbeddedPhotoPickerSession;
```

State left: E1 in the working tree, not committed, nothing staged; evidence `I0-*`, `I1-*` (steps 2 and 3) untracked; both APK pairs, mappings and raw logs in the work folder; no scratch copy, no build running. S3-I1 steps 4 to 8 were not run
(warnings run, SDK listing after, injected warnings, checks, commit). Rows fired: D8 (with D10 pointing to it). The lock-file rule was not used; no coverage alternation was seen. Gradle runs so far: 5.

### D8: further facts for the orchestrator

Ordered by the orchestrator after the stop; nothing is accepted by this section. Read-only: both APK pairs, the mappings, the I1 outputs in `app/build`, `dexdump`, `javap`, the installed platforms. No Gradle, network or device. Full lists: `I1-dexwhy-facts.txt`.
Method: a scratch script reads each dex file completely and compares every index by the name it stands for: headers, fields, static values, annotations, instructions, array and switch tables, exception ranges, debug data. So it covers what `check72.py code` leaves out (plan review A1-O1).
Control: in copies in memory, one changed byte in a static value and one in an array table were each reported (1 class); an unchanged copy gave 0.

**A. Debug `classes22.dex`**

1. Shapes. 721 classes at 35, 832 at 37 (the "716" and "827" above count platform names; 5 more are `com.android.tools.r8.*`). By fields, methods and instructions there are 6 shapes: one holds all 111 new and all 716 old platform-named classes (no field, one `<clinit>` that only throws
   `NoClassDefFoundError`); the other five are one class each, old and unchanged: `DesugarMethodHandlesLookup`, `DesugarVarHandle`, `DesugarVarHandle$0`, `RecordTag`, `annotations.LambdaMethod`. Every class is marked synthetic.
   With flags, superclass and interfaces included there are 99 shapes at 37, 21 among the new. Of the 111 new: 46 have exactly `TaskLocation`'s header, 36 are plain interfaces, 29 name another superclass or an interface (all listed, A1b). Of the 716 old: 306, 168, 242.
2. All 721 classes of 35 are at 37, each identical in every compared part; exceptions: none.
3. `TtsSpan$SemioticClassBuilder` (`since` 21) is the superclass of `TtsSpan$DurationBuilder`. `NamedParameterSpec` (`since` 33) is the superclass of `android.crypto.hpke.AeadParameterSpec`, `KdfParameterSpec`, `KemParameterSpec`. Neither is in an instruction.
   At 35 **no** old class names a superclass or interface outside the APK that is newer than 24, so there are no three examples: the three `hpke` classes are the first of that kind.
4. None of the 111 names is in the type ids of any other dex file, at 35 or at 37, nor as text in their string tables at 37; none is used by another class of `classes22.dex`. So there are no referring program classes to name. For comparison, 25 of the 716 old names are in another dex file's type ids.
5. The file equals `intermediates/global_synthetics_dex/debug/generateDebugGlobalSynthetics/classes.dex`, byte for byte; the task folder is `generateDebugGlobalSynthetics`. No file lies beside it, so nothing to quote.
6. `since` of the 111: 36: 56; 36.1: 9; 37.0: 46. None is 35 or lower.

**B. Release**

1. Both listings are in the evidence. They differ in two instructions, at 0029 and 0038; the interface named changes, the registers (`{v4}`, `{v4, v0, v1}`) do not. `v4` is the result of `Resources.getXml` at 000f and is not written again before either call. Source: `PreferenceTitles.java:35` (`getAttributeCount`) and `:37` (`getAttributeValue(NS, "key")`).
   `getAttributeResourceValue` (`:36`) was already called through `AttributeSet` on the same object at 35.
2. `since`: `AttributeSet` 1, both methods as the class (no own value); `XmlResourceParser` 1, implements `AttributeSet` and `XmlPullParser` (as the class) and `AutoCloseable` (19). `javap` of 29 and 35: `XmlPullParser, AttributeSet, AutoCloseable`; of 37.0: `AttributeSet, AutoCloseable, XmlPullParser`. Both methods are in `AttributeSet` in all three. Levels 24 to 28 rest on the `since` data; no platform below 29 was read.
3. Header counts, 35 and 37: strings 14109, types 4440, protos 6138, fields 8904, classes 3515, all equal; methods 23086 to 23084. The two method ids gone are the `XmlPullParser` ones; none is new. Defined fields 8668 and methods 19601: none gone, none new. Methods whose instructions differ: exactly one (`check72.py code` says the same: one `changed code`, 31784 members on both sides).
4. Equal: static values (1065 in 98 classes), the 237 array and switch tables, the string table as a set with counts (14109), annotations, debug data, exception ranges.
5. `baseline.prof`: magic `pro\0`, version `010\0` in both. File 1405 to 1400 bytes, body decompressed 7863 to 7862. Checksum carried: `28b65d14` and `398595ce`, each the CRC-32 of its `classes.dex` in the archive (not the Adler-32 in the dex header, `91bc0189` and `c50c5755`).
   246 bytes differ at equal positions (header 5, method list 1, class list 0, bitmap 240), and the body is one byte shorter, because the bitmap holds two bits per method id. Decoded to names, the profiles are equal: hot methods 444, classes 144, startup 443, post-startup 523. This answers "the cause of `baseline.prof`'s change" above.
   Text profiles below `app/build/intermediates` (no S3-I0 copy exists to compare with): `merged_art_profile/release/mergeReleaseArtProfile/baseline-prof.txt` 703 lines, SHA-256 `973144433ffe82435585000ca89c15baa1c7756e2056f132a926438bef1b8807`;
   `r8_art_profile/release/minifyReleaseWithR8/baseline-prof.txt` and `combined_art_profile/release/compileReleaseArtProfile/baseline-prof.txt` 668 lines, `ff3dcdb8d5c8e5278cd18a79e3068fb7b2afa1a33145e3133770031f8556f7b7`.

**C.** Debug: 23 dex files, 22 byte-equal, only `classes22.dex` changed. Release: one dex file, changed. Sizes and CRCs are in the evidence.

**Not established:** why the compiler picks the other interface (that the order of the interfaces decides is an inference from `javap`); what an Android 7 to 12 device does with the three `hpke` classes, whose superclass it does not have (nothing found refers to them; not run); names built at run time from parts, which a string search cannot find; the text profiles of S3-I0.
`I1-dexwhy-facts.txt` is not in `files72 I1`, so `stage72 I1` would leave it out: whether it joins the commit needs a word.

### Ruling 166 (orchestrator, 2026-12-23): row D8 at S3-I1

> The plan predicted that only `AndroidManifest.xml` changes in both APKs. That prediction was wrong in three entries. They are accepted as what they are shown to be in `I1-dexwhy-facts.txt`, and not as 'the new platform':
> (a) Debug APK, `classes22.dex`, the output of the Android plugin's task `generateDebugGlobalSynthetics` (byte-equal to that task's file): the 721 classes of S3-I0 are all present and identical; 111 classes are added, each marked synthetic, without fields, with one `<clinit>` that only throws `NoClassDefFoundError`, each named after a platform class that exists since API 36, 36.1 or 37.0 and not before; no class of the APK refers to any of them, in a type id or in a string. Two outside references are new, both as superclasses of such stubs only: `android.text.style.TtsSpan$SemioticClassBuilder` (since API 21) and `java.security.spec.NamedParameterSpec` (since API 33, superclass of three `android.crypto.hpke` stubs). The other 22 dex files are byte-equal.
> (b) Release APK, `classes.dex`: two instructions of `PreferenceTitles.<init>(Resources, int)` (`PreferenceTitles.java:35` and `:37`) call `getAttributeCount()` and `getAttributeValue(String, String)` on the same register, the `XmlResourceParser` that `Resources.getXml` returned, through the interface `android.util.AttributeSet` in place of `org.xmlpull.v1.XmlPullParser`. Both methods, both interfaces and `XmlResourceParser`'s implementing both exist since API 1 (the SDK's `api-versions.xml`); the call on line 36 went through `AttributeSet` already at 35. Two method ids are gone; no class, field or method came or went; the static values, array tables, strings, annotations, debug data and exception ranges are equal.
> (c) Release APK, `assets/dexopt/baseline.prof`: the decoded profile is the same (444 hot methods, 144 classes, 443 startup, 523 post-startup); its bytes follow the dex file (its checksum, and the bitmap shifted by two method ids).
> Why this is accepted: nothing that the app's own code or a library's code does has changed. In the debug APK no instruction of any existing class differs and nothing refers to the added classes; on a device that has the real platform class the platform's class is used, on a device that lacks it nothing asks for it. In the release APK the same method is called on the same object with the same arguments; the receiver's class implements both interfaces on every supported level. The orchestrator read the method listing and the source lines, and tested the one point left 'not established' for the stubs on a device: `I1-D8-api24-launch.txt` (the S3-I1 debug APK installs on Android 7.0, is compiled by the installer without an error, and the app starts; nothing loads a stub).
> Not established, and stated as such: why the shrinker now chooses `AttributeSet` (the changed order of `XmlResourceParser`'s interfaces in `android.jar` 37 is an inference); API 25 to 32 on a device; the call targets on API 24 to 28 rest on the SDK's `since` data and on the API 24 launch of the debug APK, not on the release APK run there; names built at run time.
> Conditions: (1) `I1-dexwhy-facts.txt`, `I1-D8-api24-launch.txt` (written by the orchestrator; do not edit it) and the scratch script that produced the facts join S3-I1's commit, staged by explicit path beside the plan's list; the script goes to `evidence/tools/` under a name of its own, with its blob stated in the log, after the hygiene scan. (2) In the comparison of S3-I1 with S3-I0 exactly four `bad` lines are the accepted ones: `crcdiff-exit=1` and the `content-*` line for each of the two APKs. Any other `bad` line, a `good` below 27, or a fifth changed entry stops as before. (3) From S3-I2 on the reference for the APK comparisons is S3-I1, as the plan has it: any content difference against S3-I1 beyond what the plan predicts there is row D8 again. (4) AC-5 is read as the story words it: the entry lists are equal, and each content difference is listed and explained. (5) The reviews and QA are asked to check this diagnosis independently; the hand-overs of the log name the points not established.

### S3-I1 steps 4 to 8 (after ruling 166)

| Run | Command | Started | Seconds | Result |
|-----|---------|---------|---------|--------|
| `I1-gates` | `clean`, the four gates, `:app:jacocoTestReport` | 16:40:55 | 189 | `net=ok exit=0` |
| `I1-wm` | `--warning-mode all clean :app:assembleDebug` | 17:37:32 | 47 | `net=ok exit=0` |
| `I1-inject` | in the copy: `:app:compileDebugJavaWithJavac` | 17:38:44 | 41 | `net=ok exit=1` (wanted) |
| `I1-newapi` | in the copy: `:app:lintDebug` | 17:39:37 | 57 | `net=ok exit=1` (wanted) |

- Step 3, read again under condition (2): `bad=4 good=27`. The four are `crcdiff-exit=1` and `content-debug exit=1`, `crcdiff-exit=1` and `content-release exit=1`. Changed entries: the manifest in both APKs, `classes22.dex`, `classes.dex`, `baseline.prof`; no other.
- Step 4: 7 Gradle warnings, no `NEW`, no `GONE`; no new Kotlin warning. No new debt (AC-3: no javac warning came from the platform, no site was fixed). The debug APK of this run has the SHA-256 of the gate's.
- Step 5: SDK listing equal to S3-I0: nothing was downloaded.
- Step 6, copy: 513 files, 513 tracked, `git=0 outputs=0 gradlew-cr=0`. javac: `RAN :app:compileDebugJavaWithJavac`; `U072Inject.java:3: warning: [unchecked] …`; `error: warnings found and -Werror specified`. Lint: `STOP NewApi U072Inject.java:3`, the only finding in the three categories.
  `rmcopy=ok inject`; fingerprint before and after equal.
- Step 7 (`I1-checks.txt`): one file, `1 1`, the two lines of E1; levels 37, 24, 35, 1602, vendored 35; no `Xlint` or `SuppressWarnings` line.
- Verification file unchanged (`8659ed49`); no writer pass, no refresh.

**The script of the D8 facts:** `evidence/tools/dex_facts.py`, blob `ff6655ea93ac3dd0800bda58a43476a6542cafd6`. The scratch version was two files and read the APKs and mappings from the work folder; the committed copy is one file and takes every path as an argument (its header says how to call it). The checks are the same text.
Run once from the repository root without Gradle: 734 of the 738 lines of `I1-dexwhy-facts.txt` are reproduced exactly and no line is added or different. **Four lines are missing:** the "text profile" lines of B5. They describe files of the release build in `app/build`,
not the APKs, and `clean` in step 4 removed those files; another release build is needed to list them again. Everything read from the APKs is reproduced.

**Must hold:** gates green: yes. "The APKs differ in the manifest's four values only": no; three more entries differ, accepted by ruling 166.

Contract Adherence: `integration_contracts` is empty. CNTR-MODERNIZATION-005 (invariant): the receiver stays exported with `com.zegoggles.smssync.BACKUP` in both packaged manifests (`I1-compare.txt`, `bbr-exported=1 bbr-action=1`).
Integration path: `app/build.gradle:21` `compileSdkVersion` is read by the Android plugin, which compiles both variants against `android-37.0` (shown by the packaged manifests).

## Runtime Claims

None by this increment: no code of the app changed. The launch on API 24 is the orchestrator's record (`I1-D8-api24-launch.txt`).

Hand-over to the reviews and QA (ruling 166, condition 5): check the D8 diagnosis independently. Not established: why the shrinker now chooses `AttributeSet`; API 25 to 32 on a device; the release APK on API 24 to 28 (the call targets rest on the SDK's `since` data); names built at run time.

Rows fired in session A: D8 (with D10), decided by ruling 166. The lock-file rule was not used; the known coverage alternation was not seen. Gradle runs in session A: 8 (`I0-version`, `I0-wm`, `I0-gates`, `I0-lint` and the four above).
The commit of S3-I1 is named at the top of the next session's entry. Session A ends here.

Next step: session B, S3-I2 step 1 (after `resume72`; the APK reference is S3-I1, ruling 166 condition 3).

## Session B: S3-I2 (stopped at step 4 on row D20, then continued and committed; see the end of this section)

S3-I1's commit is `138d21c4`. Resume at `9432fc40`: as section 9 expects (the one story commit; nothing before `foreign-end`, `porcelain-end`, `copies-end`; `index exit=0`; one `gradlew`; `tools=ok`; last run `net=ok`; no build).
Own tools `f32da070…`, `0edb2b24…`; `base-ok I0`, `base-ok I1`. "Before" blob of `app/lint-baseline.xml` is E2's `ff797daa…`.

| Run | Command | Started | Seconds | Result |
|-----|---------|---------|---------|--------|
| `I2-pre-lint` | `:app:lintDebug`, old baseline | 18:24:51 | 52 | `net=ok exit=1` (expected) |
| `I2-update` | `:app:updateLintBaseline` (runs `:app:updateLintBaselineDebug`) | 18:26:13 | 22 | `net=ok exit=0` |

### Step 1: lint at 37 against S3-I0 at 35

33 errors, 18 filtered, 8 baseline entries not found, at both levels. `lintcmp`: twelve `same` lines; no `NEW`, no `GONE`, no `COUNT`. Finding by finding (`I2-findings.txt`):
```
findings 33 -> 33: same 33, new 0, gone 0
findings-exit=0
```
So no id and no finding appears only at compileSdk 37.

### Step 2: the three forbidden categories, before any baseline was written

`findings read 35, in the three categories 0`, `three-exit=0`. Row D18 not fired. (The report leaves out baselined findings, so the existing `ExportedReceiver` entry is not in it.)

### Step 4: the account (complete tool output: `I2-baseline-account.txt`)

```
entries 26 -> 51: unchanged 15, changed 3, removed 8, added 33
STOP TRANSFORM path in an entry (row D20): ObsoleteLintCustomCheck
baseline-exit=1
```
The count command gives 26 before and 51 after. Refreshed file: blob `997285d79ae3b12199b78343ba7fc5c83d6ac913`, numstat `351 60`.

**REMOVED, 8** (row D19: the number is the planned 8):
- `NonConstantResourceId` 3, `MainActivity.java:181`, `:184`, `:187`: the `switch` on `R.id` is an `if`/`else` now (`MainActivity.java:212`, `:215`, `:218`; U-059).
- `GradleDependency` 5. `mockito-core` 5.14.2 and `auto-service` 1.0 are no longer declared (5.24.0 and 1.1.1 are). `annotation` 1.1.0, `preference` 1.1.0 and `core-role` 1.0.0-beta01 are still declared (`app/build.gradle:134` to `:136`), but lint reports no `GradleDependency` finding at 35 or at 37; why is not known (plan 4.3).

**ADDED, 33**, each marked "at 35 too"; no `ONLY AT 37` line: `UnusedResources` 18, `LogTagMismatch` 4, `CheckResult` 2, `CustomX509TrustManager` 2, `TrustAllX509TrustManager` 2, `AndroidGradlePluginVersion` 1, `ObsoleteLintCustomCheck` 1, `StaticFieldLeak` 1, `UseKtx` 1, `UseRequiresApi` 1.

**CHANGED, 3**, all because the manifest moved since the old baseline; for `DataExtractionRules` the line also no longer ends the tag, so the quoted text lost its `>`:
```
CHANGED DataExtractionRules AndroidManifest.xml:82 | (message unchanged)
    line: '96' -> '82'
    quoted: 'android:fullBackupContent="@xml/backup_descriptor">' -> 'android:fullBackupContent="@xml/backup_descriptor"'
    the source there reads: android:fullBackupContent="@xml/backup_descriptor"
CHANGED ExportedReceiver AndroidManifest.xml:157 | Exported receiver does not require permission
    line: '167' -> '157'
    the source there reads: <receiver android:name=".receiver.BackupBroadcastReceiver"
    contract-bound entry (CNTR-005): the same receiver, moved in the manifest
CHANGED RedundantLabel AndroidManifest.xml:86 | Redundant label can be removed
    line: '99' -> '86'
    the source there reads: android:label="@string/app_name"
```
("(message unchanged)" stands here for the long message text; the evidence has it.)

`OldTargetApi` is absent because `app/lint.xml:13` sets it to `ignore`. `GradleDependency` is absent because lint does not report it (above). In the refreshed file: `NewApi` and `ForegroundServiceType` 0, `ExportedReceiver` 1. `app/lint.xml` and `app/build.gradle` have no change.

### STOP: row D20

One entry holds a path through a Gradle transform folder, `app/lint-baseline.xml:8`, id `ObsoleteLintCustomCheck`. Its `file` attribute has the form
`$GRADLE_USER_HOME/caches/9.9.2/transforms/<32 hex digits>/transformed/lifecycle-runtime-ktx-2.6.2/jars/lint.jar`: lint wrote its own variable, so there is no user name or drive in it, and `scan.py` says `OK`; the hashed folder is there. It is the only `transforms` in the file, and none is in a message text.

The plan's row D20 goes on with `check72.py cut` and proves it by lint's next run (rulings 159 (7), 161). This session's brief says for this case "stop and report" and stands above the plan, so **the cut was not made and not tried**, not even on a copy. Steps 5 to 8 were not run, except that the step 5 scan was already made (`OK`).

**Seen beside the account, for the orchestrator (not judged here):** the `AndroidGradlePluginVersion` entry is not about the Android plugin. It reads `A newer version of Gradle than 9.9.2 is available: 9.9.4`, at `../gradle/wrapper/gradle-wrapper.properties:4`. The plan speaks of a new release of the Android Gradle Plugin (F14, Scope Concern 3, A1.4), and so does E3b's prepared text for
`code-location.md:82` ("A new Android Gradle Plugin release can turn it red"). By this entry it is a new Gradle release that changes the message. S3-I3 step 7 only checks that an entry of this id exists, so it would not notice.

**State left:** the refreshed baseline in the working tree, not staged, not committed; five evidence files of this session and this log entry uncommitted; no copy, no build running. Verification file unchanged (`8659ed49`); no writer pass, no refresh. Rows fired: D20. The lock-file rule was not used; no gate ran, so the known coverage alternation could not show. Gradle runs in session B: 2.

**Not verified:** that lint matches the entry, as written or after a cut; that lint is green with the refreshed baseline; the gate and the APK comparison with S3-I1.

Next step at the stop: the orchestrator's decision on row D20.

### Orchestrator, 2026-12-23: row D20

> The orchestrator's brief for session B said a transform path in the refreshed baseline is 'row D20, stop and report'. That sentence was an error of the brief: row D20 of the plan (rulings 159 (7) and 161) orders the cut of that one attribute and makes step 6 the proof. The session stopped on the brief, reported, and continues with the plan's row by the orchestrator's word. No new ruling.

### Row D20: the cut

`check72.py cut app/lint-baseline.xml`: `paths cut 1, left 0`, `cut-exit=0`. The `file` attribute on line 8 (the 32 digits of the folder name are left out here):
```
before: $GRADLE_USER_HOME/caches/9.9.2/transforms/<32 hex digits>/transformed/lifecycle-runtime-ktx-2.6.2/jars/lint.jar
after:  transformed/lifecycle-runtime-ktx-2.6.2/jars/lint.jar
```
Nothing else changed: against the task's own output, copied to the work folder before the cut, `git diff --no-index` shows one line (`1 1`), and that file with the 75 bytes of the prefix taken out is byte-equal to the new one (25,853 to 25,778 bytes).
Blob `997285d79ae3b12199b78343ba7fc5c83d6ac913` to `08b58cbb8e799ec487073b3c9593ca2f2848bd9a`. The cut must be repeated if the baseline is regenerated while this entry exists (ruling 161).

### Steps 4 to 8 after the cut

| Run | Command | Started | Seconds | Result |
|-----|---------|---------|---------|--------|
| `I2-lint` | `:app:lintDebug`, refreshed baseline | 18:29:48 | 18 | `net=ok exit=0` |
| `I2-gates` | `clean`, the four gates, `:app:jacocoTestReport` | 18:30:18 | 161 | `net=ok exit=0` |

- **Step 4 again:** `entries 26 -> 51: unchanged 15, changed 3, removed 8, added 33`, `baseline-exit=0`. Against the first account only the `STOP TRANSFORM` line is gone and the exit line differs. `I2-baseline-account.txt` holds this second account.
- **Step 5 again:** `OK app/lint-baseline.xml`.
- **Step 6, the proof of the cut (IC-2):** no error in the ids; `NOTE LintBaseline: 51 errors were filtered out because they are listed in the baseline file, lint-baseline.xml`; `baseline-entries=51`; no `LintBaselineFixed`. So lint matches the cut entry too. Row D21 not fired.
- **Step 7:** 881 tests, 0 failures, 0 errors, 2 skipped; count 881; `cov-floors-exit=0`; `cov-diff exit=0`; `activity` 198 (bound 188); 452 class lines; Kotlin 31 warnings and javac none, nothing new. Comparison (`I2-compare.txt`): **`bad=0 good=14`**, the APKs against S3-I1.
  Both APKs equal S3-I1's in every entry, except the release APK's version-control entry, which differs in the commit id only (`16b6148f` to `9432fc40`, `vcs-exit=0`). Debug SHA-256 `bfeda8140111cbf9ba27966a6b7d938d892270b2673e5a31e576b494a73521c6`, the same as S3-I1's; release `504a80598e103762308fe444ed440dd5b45a30cc8cda9bed1b25541b218d8564`.
- **Step 8 (`I2-checks.txt`):** only `app/lint-baseline.xml` (`351 60`); `NewApi` and `ForegroundServiceType` 0; `ExportedReceiver` 1; nothing before `suppression-end`.
- Verification file unchanged (`8659ed49`); no writer pass, no refresh.

**Must hold:** `:app:lintDebug` exits 0: yes.

### For the reviews: what the refreshed baseline now hides

The baseline grows from 26 to 51 entries although lint's findings at 37 equal those at 35 (33 errors, none new). The 33 added entries are findings that already existed at compileSdk 35 and failed lint there (story U-071 left lint red with them). None appears only at 37; none is in `NewApi`, `ExportedReceiver` or `ForegroundServiceType`.

| Id | Count | Place (below `app/src/main/java/com/zegoggles/smssync/` unless named otherwise) |
|----|-------|-------|
| `CustomX509TrustManager` | 2 | `activity/fragments/PinCertificateEnrollmentFlow.java:268`, `mail/PinnedCertificateSocketFactory.java:135` |
| `TrustAllX509TrustManager` | 2 | `activity/fragments/PinCertificateEnrollmentFlow.java:272`, `mail/PinnedCertificateSocketFactory.java:138` |
| `StaticFieldLeak` | 1 | `activity/fragments/PinCertificateEnrollmentFlow.java:299` |
| `LogTagMismatch` | 4 | `service/RestoreWorker.kt:487`, `:531`, `:539`, `:570` |
| `UseKtx` | 1 | `service/RestoreWorker.kt:634` |
| `UseRequiresApi` | 1 | `activity/ThemeActivity.java:26` |
| `UnusedResources` | 18 | `app/src/main/res/values/strings.xml:48`, `:52`, `:66`, `:293` to `:302`, `:304` to `:308` |
| `CheckResult` | 2 | `app/src/test/java/com/zegoggles/smssync/contacts/ContactAccessorTest.java:110`, `:111` |
| `AndroidGradlePluginVersion` | 1 | `gradle/wrapper/gradle-wrapper.properties:4` |
| `ObsoleteLintCustomCheck` | 1 | `lint.jar` of `lifecycle-runtime-ktx` 2.6.2 |

**For the security review:** the four `CustomX509TrustManager` and `TrustAllX509TrustManager` entries lie in production code that handles trust decisions. They were visible as lint errors until now; baselining hides them. They are named here, not judged.

**Hand-overs, not judged:**
- The `AndroidGradlePluginVersion` entry is about the Gradle wrapper, not the Android plugin: `A newer version of Gradle than 9.9.2 is available: 9.9.4`. E3b's prepared text for `code-location.md:82` is therefore inexact; the orchestrator rules its text before session C. Nothing of it was changed here.
- Lint names Gradle 9.9.4 as newer than the wrapper's 9.9.2, at compileSdk 35 and at 37 alike.

**Not known:** why lint reports no `GradleDependency` finding for the three old dependency versions that are still declared; whether lint would also match the entry with the uncut path (not run).

Contract Adherence: `integration_contracts` is empty. CNTR-MODERNIZATION-005: the baseline's one `ExportedReceiver` entry is still `BackupBroadcastReceiver` (`app/src/main/AndroidManifest.xml:157`), and the packaged manifests are byte-equal to S3-I1's.
Integration path: `app/build.gradle:68` `baseline file('lint-baseline.xml')` is read by `:app:lintDebug`, which reports the 51 filtered findings from it.
Runtime Claims: none by this increment; no code of the app changed.

Rows fired in session B: D20. The lock-file rule was not used; the known coverage alternation was not seen (`preferences` and `activity` as at S3-I0). Gradle runs in session B: 4. The commit of S3-I2 is named at the top of the next session's entry. Session B ends here.

Next step: session C, S3-I3 step 1 (after `resume72`, and after the orchestrator's ruling on the text of E3b for `code-location.md:82`).

## Session C: S3-I3, S3-I4

S3-I2's commit is `6052d3e9`. Resume at `c9b04929`, 2026-12-23T18:36:51Z: as section 9 expects (the two story commits; nothing before `foreign-end`, `porcelain-end`, `copies-end`; `index exit=0`; one `gradlew`; `tools=ok`; last run `net=ok`; no build).
Own tools `f32da070…`, `0edb2b24…`; `base-ok` for I0, I1, I2. All "before" blobs of E3a, E3b, E3c and E4 equal section 5.

### S3-I3 steps 1 to 6: the SDK 37 probe (AC-8; evidence: `I3-probe.txt`, `I3-probe-cases.txt`)

**Copy:** `git archive` of `c9b04929`, build paths only, into the work folder, outside the repository: `files=513 tracked=513 git=0 outputs=0`, so no build output was copied. Set in the copy only: `sdk=37`, one download host, Robolectric's log on, the probe test: `level [sdk=37] one-host=1 probe-test=1`.

| Run (in the copy) | Command | Started | Seconds | Result |
|-------------------|---------|---------|---------|--------|
| `I3-probe1` | `:app:testDebugUnitTest --tests …ssl.U071ProviderProbeTest` | 18:37:29 | 93 | `net=ok exit=0` |
| `I3-probe2` | `:app:testDebugUnitTest` (probe test removed) | 18:39:24 | 193 | `net=ok exit=1` (a result, not a fault) |

**Level:** `U071-PROBE sdk_int=37`.

**Download:** the jar was not on this machine, so Robolectric fetched it, in the first run, from `repo.maven.apache.org` (Maven Central) and no other host: `refusal-files=0 second-host-files=0` in both runs. Four files of `android-all-instrumented` `17-robolectric-16653203-i7`, now in the local Maven repository; no other new folder there.
The jar has 248,937,044 bytes. Its SHA-512, computed, equals the published `.sha512`:
`4f3f5dfe017d905949e5c1c1efaf77e9207032d156178a390f8e9f5079a82165b10368fcabd0ffef8b8960a50d1acbd442da10b43fa0564b9cff469308ce4ace`. The `.pom` (1,391 bytes) matches its own too. File and checksum come from the same host, so this shows an intact transfer, not an independent origin.

**Figures by level:**

| Cases | Number | Passed | Failed | Skipped |
|-------|--------|--------|--------|---------|
| **at the copy's default level, SDK 37** | **610** | **597** | **11** | **2** (the two known `@Ignore`) |
| kept their pinned level (24, 29, 35) | 252 | 252 | 0 | 0 |
| use no Android level | 19 | 19 | 0 | 0 |
| listed at S3-I0, no result here | 0 | | | |

So 11 of the 608 cases that ran at SDK 37 failed. The tool assigns levels from the sources; that the default is really 37 is shown by the probe test's `SDK_INT`, not case by case.

**Failing classes: one,** `com.zegoggles.smssync.mail.ssl.DefaultTrustedSocketFactoryJdkProviderTest`, all 11 cases, `java.lang.IllegalStateException`, each with the same message:
```
java.lang.IllegalStateException: LEGACY LooperMode is not supported on SDKs > Baklava
	at org.robolectric.shadows.ShadowLegacyLooper.__constructor__(ShadowLegacyLooper.java:101)
	at org.robolectric.android.internal.AndroidTestEnvironment.setUpApplicationState(AndroidTestEnvironment.java:260)
```
The class carries `@LooperMode(LEGACY)` (its line 143) to get a sandbox of its own, as its comment says; Robolectric refuses that mode above SDK 36 while it sets the test up. No test body of the class ran, so this says nothing about the app's code, and **how the socket factories behave on the JDK's TLS provider at SDK 37 is not measured**.

**JVM flag:** none of the seven patterns (`jdk.internal.access`, `InaccessibleObjectException`, `IllegalAccessError`, the `opens` and `exports` texts) is in any of the 94 reports, so the run with `--add-opens=java.base/jdk.internal.access=ALL-UNNAMED` was not made. The cases of this suite that ran at SDK 37 did not need the flag; the 11 above did not get far enough to tell.

**End:** `rmcopy=ok probe`; fingerprint of the checkout before and after equal (`ts-d vs ts-c exit=0`); no change on the build paths. Rows D17, D22 to D25, D31, D36: not fired.

### S3-I3 step 7: the edits

| Edit | File | Before | After | Numstat |
|------|------|--------|-------|---------|
| E3a | `app/src/test/resources/robolectric.properties` | `ccf01406…` | `3e49ee055f21a751b573cd874be84fdf96a03b30`, as planned | `4 4` |
| E3b | `sdlc/artifacts/engagement/code-location.md` | `5e57acec…` | `86de3beafeb499ac0224cc80ec0b90ea3f0e567c` | `2 2` |
| E3c | `DEVELOPMENT.md` | `f1b18baa…` | `b2afee9809f357a91702bd5103eae0ccd5ee0f52`, as planned | `1 1` |

E3b: line 82 has the text of ruling 167, so the plan's blob `92250f5c…` does not apply. `git diff -U0` shows two hunks, `@@ -27 +27 @@` and `@@ -82 +82 @@`, and nothing else. The baseline holds the one `AndroidGradlePluginVersion` entry the line speaks of.

### S3-I3 step 8: the Robolectric record (AC-7; REQ-MODERNIZATION-017 AC-13)

- **(a) Range.** Robolectric 4.18.1 (`app/build.gradle:160`) supports SDK 24 to 37; SDK 36 and 37 need Java 21 or newer, and this build runs on JDK 25. Sources: `https://robolectric.org/compatibility_table/` and `https://github.com/robolectric/robolectric/releases/tag/robolectric-4.18.1`, as quoted in the research record of 2026-11-21 (C15, C16); not read again in this session.
  The stronger proof is the resolved jar's own list, class `DefaultSdkProvider`, read at planning on 2026-12-23 (plan F15), and since today a run at SDK 37 on this machine.
- **(b)** `sdk=29` is unchanged (`robolectric.properties:8`). **(c)** The comment is rewritten; the diff of the file has comment lines only.
- **(d) Why the default stays at 29** (design D6): 1. the expectations of the tests were written and characterised at 29; a move changes `SDK_INT` and every shadow at once, in a story that must change nothing. 2. Platform behaviour at 37 is proven on a device, not in Robolectric. 3. Each new level costs an `android-all` download outside Gradle's verification and memory per sandbox, with `maxParallelForks = 4` and `forkEvery = 100`.
  Declined: default 37 now (that cost, and no requirement needs it); default 24 (the same churn, and the paths for Android 10 and newer would need explicit pins).
- **(e)** The 35 `@Config` lines with a level are in `I3-checks.txt`. Every value is 24, 29, 35, `N` (24) or `Q` (29), within 24 to 37.
- **(f)** The document lines: step 7. No text says that targetSdk is 37.

### S3-I3 step 10: gate and comparison

`I3-gates` started 18:43:54, 154 s, `net=ok exit=0`: 881 tests, 0 failures, 0 errors, 2 skipped; count 881; `cov-floors-exit=0`; `cov-diff exit=0`; `activity` 198 (bound 188), `preferences` 448; 452 class lines; Kotlin 31 warnings, nothing new; `javac-exit=0`.
Comparison with S3-I2 (`I3-compare.txt`): **`bad=0 good=14`**. Both APKs equal S3-I2's in every entry, except the version-control entry of the release APK, which differs in the commit id only (`9432fc40` to `c9b04929`).
Debug SHA-256 `bfeda8140111cbf9ba27966a6b7d938d892270b2673e5a31e576b494a73521c6`, the same as S3-I1's and S3-I2's; release `270f15cf7f11e6e0ebef28121ebdac4c9736d43fd2197f82247505fa1edf3185`. Verification file unchanged (`8659ed49`).

**Must hold:** only comment lines in `robolectric.properties` and the three document lines changed; no trace of the probe in the checkout: yes. (The fetched jar stays in the local Maven repository, beside the other levels' jars.)

Contract Adherence: `integration_contracts` is empty; no contract is touched.
Integration path: `robolectric.properties` is read by Robolectric for every test class without a level of its own.
Runtime Claims: none about the app. The probe's figures are a measurement, with command and output above.

Rows fired in S3-I3: none.

Next step: S3-I4 step 1 (edit E4). The commit of S3-I3 is named in the entry of S3-I4.

### S3-I4 (the commit of S3-I3 is `d155b053`)

**Step 1, E4:** `.github/workflows/ci.yml` `c6798aea…` to `357f249a473d914581c55f1c9ec725edea3ca898`, as planned; numstat `2 2`; the step's name and its command, nothing else.

**Step 2, parse (`I4-yaml.txt`):** PyYAML 6.0.2, 7 steps; the third is "Install Android SDK Build Tools 36.0.0 and platform android-37.0" with both packages; actions `@v7`, `@v6`, `@v6`, `@v6`; both `./gradlew` commands unchanged; `ubuntu-22.04`.

| Run | Command | Started | Seconds | Result |
|-----|---------|---------|---------|--------|
| `I4-ci` | `clean test lint jacocoTestReport assembleRelease` | 18:48:07 | 170 | `net=ok exit=0` |
| `I4-ci2` | `:app:jacocoTestCoverageVerification` | 18:51:11 | 13 | `net=ok exit=0` |
| `I4-gates` | `clean`, the four gates, `:app:jacocoTestReport` | 18:51:34 | 153 | `net=ok exit=0` |

**Step 3, parity run (AC-9; ruling 163: without `--continue`; evidence `I4-ci-parity.txt`, `I4-ci-coverage.txt`, `I4-lint-ids.txt`):**

| Workflow task | Result |
|---------------|--------|
| `test` | green: `:app:testDebugUnitTest` 881 tests, 0 failures, 0 errors, 2 skipped; `:k9mail-vendored` has no tests (`NO-SOURCE`) |
| `lint` | green in `:app`, `:k9mail-vendored`, `:metadata`; `Lint found no new issues (and 51 errors filtered by baseline lint-baseline.xml)`, 51 entries in the file |
| `jacocoTestReport` | green; it also ran the coverage verification |
| `assembleRelease` | green in both modules |
| `:app:jacocoTestCoverageVerification` | green; every task up to date, because the first command had already run it. The workflow has the same order |

The workflow has no `clean`, because its checkout is new. `sdkmanager` was not run, so that the runner accepts the platform's package name is not shown. **The hosted run is "not reached"** (item PO-B: it needs a pull request, the owner's decision); no CI result is claimed.

**Step 4, final gate:** 881 tests, 0 failures, 0 errors, 2 skipped; `cov-floors-exit=0`; `cov-diff exit=0`; `activity` 198 (bound 188), `preferences` 448; 452 class lines; Kotlin 31 warnings, nothing new; `javac-exit=0`. Comparison with S3-I3 (`I4-compare.txt`): **`bad=0 good=14`**;
the only changed entry is the release APK's commit id (`c9b04929` to `d155b053`, `vcs-exit=0`).
Debug SHA-256 `bfeda8140111cbf9ba27966a6b7d938d892270b2673e5a31e576b494a73521c6`, the same as at S3-I1, S3-I2 and S3-I3; release `cec155019df33a97d3cccbee75431f12c661501bda73711a92078523bee70870`.

**Step 5, final checks (`I4-checks.txt`):** three subjects before this commit; exactly the six planned files; nothing before `forbidden-end`, `foreign-end`, `copies-end`; `app/build.gradle` differs from the start in E1's line only; 37, 24, 35, 1602; vendored module 35; no `buildToolsVersion`. Row D28 not fired.

**Must hold:** the YAML parses and the parity run is recorded: yes.

## Closing part

- **Test count (AC-10):** 881 at `16b6148f` and 881 at `d155b053`; S3-I4 changes no test. `@Ignore` lines 2 and 2. JUnit totals and the case list equal S3-I0's. No floor was changed.
- **Dependency verification (AC-11):** `gradle/verification-metadata.xml` is unchanged (`8659ed49`): no run stopped on a missing checksum, because no dependency version depends on the compile level, the platform comes from the SDK folder, and Robolectric fetches its jar outside Gradle (plan 4.5). No writer pass, no refresh.
- **IC-1:** no signature changed, no site was fixed, no caller edited; it compiles at 37. **IC-2:** S3-I2 step 6, and again in the parity run. **IC-3:** the orchestrator's, optional; not run by the developer.
- **Commits (AC-13):** `138d21c4` S3-I1, `6052d3e9` S3-I2, `d155b053` S3-I3; S3-I4's id is in the hand-off message and the close-out. S3-I0 made no commit. Nothing was pushed.
- **Rollback:** all of the story's commits, newest first: `git revert --no-edit $(git log --format=%H --grep='^U-072 S3-' 16b6148f1daaf2c072f6c025685fe848d9ae21ae..HEAD)`, pushed normally; not S3-I1 alone, because a baseline refreshed at 37 must not stay on a build at 35.
  It restores the start state, the red lint included. A later edit of the same lines makes a conflict, and the revert takes this log and the evidence out of the tree. The plan tried the method in a clone; it was not run on these commits.
- **Gradle runs:** 18 as planned: 8, 4 and 6; no conditional run.
- **Contract Adherence:** `integration_contracts` is empty. CNTR-MODERNIZATION-005: `BackupBroadcastReceiver` stays exported with its action (`app/src/main/AndroidManifest.xml:157`, unchanged by this story; packaged manifests checked at S3-I1, byte-equal since).
- **Integration path:** `.github/workflows/ci.yml:31` installs the platform that `app/build.gradle:21` names; the other paths are in the entries above. No new code.
- **Runtime Claims:** none by the story; no code of the app changed.

### Debts

- Gradle's 7 kinds of deprecation warnings and the 31 Kotlin warnings, all from before this story.
- 51 baselined lint findings (the account is in S3-I2).
- **Lint will not stay green by itself.** The plan (F14, Scope Concern 3, A1.4) says a new release of the Android plugin turns it red. Corrected by ruling 167: the baselined `AndroidGradlePluginVersion` finding is about the Gradle wrapper ("A newer version of Gradle than 9.9.2 is available: 9.9.4"), so a new **Gradle** release can turn lint and the CI step red without a change here.

### Hand-overs

- **Code review, security review, QA:** the D8 diagnosis (ruling 166, with its points not established); for S3-I1 against S3-I0 the accepted result is `bad=4 good=27`. For the security review the four trust-manager entries now hidden by the baseline (S3-I2). `code-location.md:8` holds the absolute path of the checkout (no user name), from before this story; the hygiene scan names it, and AC-12 does not allow the edit.
- **U-073, lint cure** (plan A1.4, corrected by ruling 167): "Set `informational 'AndroidGradlePluginVersion', 'GradleDependency'` in the `lint { }` block of `app/build.gradle` and remove these ids' entries from `app/lint-baseline.xml`. The baselined entry names the newest Gradle version and stops matching when a newer one appears; then `warningsAsErrors` turns lint and the CI step red.
  As informational findings they stay visible in the report. That `warningsAsErrors` leaves them alone is inferred; one lint run confirms it." The cure makes `sdlc/artifacts/engagement/code-location.md:82` untrue again; correct it in the same change.
- **U-073, further:** `app/build.gradle:153` says WorkManager 2.9.1 is compatible with compileSdk 35; it is 37 now. After the Lifecycle raise `ObsoleteLintCustomCheck` and its baseline entry must be gone. If the baseline is regenerated before that, the cut of row D20 must be repeated. Watch for a library that refers to the removed fingerprint classes (plan F9).
- **The targetSdk story, and whoever moves the Robolectric default:** at SDK 37 one class fails, `DefaultTrustedSocketFactoryJdkProviderTest` (11 cases), because Robolectric 4.18.1 refuses `LooperMode(LEGACY)` above SDK 36. It needs another way to a sandbox of its own, or a pinned level. The comment in `robolectric.properties` may then name the target level; `OldTargetApi`'s ignore in `app/lint.xml`; the target half of REQ-017 AC-2.
- **Part B:** `--add-opens=java.base/jdk.internal.access=ALL-UNNAMED` was not needed by the cases of this suite that ran at SDK 37 on JDK 25.
- **The owner's item on the first hosted run (PO-B):** it will probably stop at dependency verification, because the file lists AGP's `aapt2` for Windows only (inferred, not tested). The untested way is in the plan, A1.4.
- **The documentation item:** `DEVELOPMENT.md:57` says targetSdk 29 (it is 35); `:60` to `:62` tell the reader to install platform 29 and Build Tools 29.0.2 (needed: `platforms;android-37.0`, `build-tools;36.0.0`).
- **Whoever next edits `k9mail-vendored/build.gradle`:** its line 20 says its level 35 "matches host project"; false since S3-I1.

### Not verified

The hosted CI run and the `sdkmanager` step on a runner; the release APK on any device; the 11 TLS cases at SDK 37; the vendors' pages after 2026-11-21; the rollback on the real commits.

Rows fired in session C: none. The lock-file rule was not used; the known coverage alternation was not seen. Gradle runs in session C: 6.

Next step: none for the developer; the story goes to the reviews and QA.
