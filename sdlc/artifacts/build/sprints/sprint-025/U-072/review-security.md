---
artifact_type: review-security
story_id: "U-072"
verdict: "PASS"
agent: "Security Reviewer"
timestamp: "2026-12-23T19:01:42Z"
blockers: 0
warnings: 4
---

# Security Review: U-072

Scope: commits `138d21c4`, `6052d3e9`, `d155b053` and `26785e49` on top of `16b6148f`; HEAD is `26785e49`.

## Verdict: PASS WITH FINDINGS

(`PASS` for the pipeline.) Nothing Critical or High is open. The story introduced or worsened nothing above Low.

## Review Summary

- **The app's code is unchanged.** `git diff 16b6148f HEAD` is empty for `app/src/main` (manifest included), `app/src/test/java`, `app/lint.xml`, `app/proguard-rules.pro`, `gradle/` (verification file included), `k9mail-vendored/` and the root build files.
- **None of the four hidden trust-manager findings is a hole.** The pinned factory compares the certificate on every connection. The enrolment trust manager accepts anything on purpose, and sends no mail data.
- **Hiding them is acceptable.** Lint would still report a new trust manager in another file of `:app`.
- **Two older weaknesses of the app came up, both Medium.** An enrolled pin can be silently ignored (SR-1), and the backup exclusions do not apply to device-to-device transfer on Android 12 and later (SR-2). **Neither should stop this story. Each needs a new bug record.**

**For the owner, in plain words:** The certificate-pinning code does what it should: with a pin in use, the app talks only to a server that shows exactly the certificate you approved. One gap is older than this change: if your server address is typed without a port or with capital letters, the settings screen says "pinned", but backups use the normal certificate check instead. Until that is fixed, enter the address in small letters with its port.

## Findings

### Blockers

None.

### Findings table

| Id | Severity | File:line | Finding | Why it matters | Origin | Fix and home |
|----|----------|-----------|---------|----------------|--------|--------------|
| SR-1 | Medium | `app/src/main/java/com/zegoggles/smssync/di/MailModule.kt:83-92`; compare `PinCertificateEnrollmentFlow.java:203-230`, `:449` and `AdvancedSettings.java:501-504` | The pin is stored under the lower-case host and port 993 if none is typed. The transport looks it up with the host as typed and port `-1` if none is typed. With no port, or with a capital letter, it finds no pin and uses the normal system check, while the settings screen shows the pin as active | The user believes only one certificate is accepted, but any certificate from a public authority for that host name is. CNTR-MODERNIZATION-002, lines 124-127, requires the lower-case host and the effective port. A self-signed server fails closed (no backup). No test names `MailModule` | Pre-existing | One shared function for the key, used by enrolment, display and transport, with a test for both cases. **No home: raise a new bug** |
| SR-2 | Medium | `app/src/main/AndroidManifest.xml:81-82`; `app/src/main/res/xml/backup_descriptor.xml:4`, `:7` | There is no `dataExtractionRules`. For a device-to-device transfer, the platform ignores `fullBackupContent` when the app targets level 31 or higher. `credentials.xml` and `pinned_certs.xml` are then not excluded | See "Backup" below. CNTR-MODERNIZATION-002, lines 86-87, says a pin never travels silently to a new device | Pre-existing | Add `dataExtractionRules` with both sections (cloud and transfer) and keep the old descriptor for Android 11. **No home: raise a new bug**, and link it to BUG-040, AC-8 |
| SR-3 | Low | `app/lint-baseline.xml`, the `TrustAllX509TrustManager` and `CustomX509TrustManager` entries | The baseline hides the four findings without a reason beside the code. A trust manager that *replaces* one of these in the same file would stay hidden | A later reader sees neither the warning nor why it was accepted | Introduced | Later: a suppression with a reason at each of the two classes, and the four entries removed. **Home: U-073's lint work, if the orchestrator adds it; otherwise BUG-039** |
| SR-4 | Low | Local Maven repository, `android-all-instrumented` `17-robolectric-16653203-i7`; `app/src/test/resources/robolectric.properties:8` | Robolectric's jars are outside Gradle's verification, and the new one stays on the machine. Robolectric checks a jar only when it downloads it | A jar changed later on this machine would run in the unit tests unnoticed. It does not reach the app | Mechanism pre-existing; this jar added by the probe | Pin the SHA-512 of the levels the suite uses, and check them before the tests. **Home: propose an item in BUG-039; it has none today** |
| SR-5 | Informational | `.github/workflows/ci.yml:31` | `sdkmanager` installs the newest revision of `android-37.0`, not a fixed one | The compile platform can change without a commit | Introduced, same kind as before | None needed. BUG-039, item 6, if wanted |
| SR-6 | Informational | `evidence/tools/check72.py:19`, `:196-200`; `app/lint.xml:25` | The check for the three forbidden categories was shown to find `NewApi` only. `LintError` is set to ignore, so a lint check that crashes leaves no trace | Small: I confirmed the result another way (below) | Check: introduced; `LintError`: pre-existing | **No home;** BUG-039 if wanted |
| SR-7 | Informational | `app/src/main/res/values/arrays.xml:114`; `app/src/main/res/xml/network_security_config.xml:3-9` | The user can choose connection security "None". The password then goes over a plain socket, and the pin display does not depend on that choice. The file's comment says the app is TLS-only | The platform setting does not stop plain sockets the app opens itself (from my knowledge, not tested) | Pre-existing | Correct the comment and warn at "None". **No home;** put it in SR-1's bug |
| SR-8 | Informational | `MailModule.kt:81`; `BackupWorker.kt:170`, `:286` | If the server address has no host (for example `:993`), the exception text holds the whole connection string, with the encoded password. The worker writes such exceptions to the device log | Needs a malformed address and access to the device log | Pre-existing | Leave the address out of the message. **No home;** put it in SR-1's bug |

Classification:

- SR-1 — Classification: defer-justified — a change to production code this story does not touch; it needs tests.
- SR-2 — Classification: defer-justified — a manifest change outside the story's scope; its effect shows only on a device.
- SR-3 — Classification: defer-justified — it needs an edit of production files, which this build-only story excludes.
- SR-4 — Classification: defer-justified — it needs a new check in the test set-up and a test run.

## 1. The trust managers

### Site by site

| Site | What the code does | Is lint right here? |
|------|--------------------|---------------------|
| `PinCertificateEnrollmentFlow.java:268` (`CustomX509TrustManager`) | Records the first certificate of the chain and rejects nothing | **True, and accepted by design.** This one does accept any server. The user starts it, the socket is closed right after the handshake, and nothing is sent over it. The certificate is stored only after the user presses "Trust" |
| `PinCertificateEnrollmentFlow.java:272` (`TrustAllX509TrustManager`) | Empty `checkClientTrusted` | **No risk.** A client never calls this method. Lint does not mention the permissive `checkServerTrusted` at `:277`, because that method is not empty |
| `PinnedCertificateSocketFactory.java:135` (`CustomX509TrustManager`) | Compares the server's certificate with the enrolled one | **No weakness found.** A custom trust manager is needed for a pin |
| `PinnedCertificateSocketFactory.java:138` (`TrustAllX509TrustManager`) | Empty `checkClientTrusted` | **No risk,** for the same reason |

Neither class can be used for a server socket: each trust manager is created inside its own method and handed only to a client socket.

### What the pinned `checkServerTrusted` verifies (`:144-168`)

| Case | Result |
|------|--------|
| Null or empty chain | Rejected (`:146-149`) |
| First certificate is not the pinned one | Rejected, even if the pinned one comes later in the chain (`:152-163`) |
| What is compared | SHA-256 over the whole encoded certificate, not only its key. A renewed certificate must be enrolled again |
| Validity dates | Checked on the enrolled certificate (`:167`), which at that point equals the presented one |
| Host name | **Not checked, by decision** (`:59-61`). The pin is stored per host and port. Whoever passes must hold the private key of that exact certificate |

### Is there a way past the pin?

- **With the pinned factory: none found.**
  - Each connection makes a new `SSLContext`, so no earlier session can be resumed.
  - The allowed cipher list has no anonymous or pre-shared-key suite, so the server must always present a certificate.
  - STARTTLS uses the same factory and stops if the server does not offer it.
- **A damaged stored pin fails closed** (`K9MailTransport.java:138-142`).
- **Before the factory is chosen: yes, SR-1.** The pinned factory is then not used at all. The normal check still verifies authority and host name.
- With connection security "None" there is no certificate at all (SR-7).

**Limit of enrolment:** it trusts what the network shows at that moment. An attacker present then could offer their own certificate, and only comparing the fingerprint with one obtained another way protects against that. The dialog shows the fingerprint.

### Is hiding them acceptable? Yes

I read the compiled matching code of the lint version in use (`LintBaseline` in `lint-api` 32.5.2).

**What the code shows:**

- An entry matches on the issue id, the message and the end of the file path. **The line number is not compared.**
- Each entry is used up by one finding.

**What I infer from that; no lint run was made:**

| Case | Reported? |
|------|-----------|
| A new empty trust manager in another file of `:app` | **Yes**; the build fails |
| A second one in one of these two files | **Yes**, one more finding than entries |
| `checkServerTrusted` made empty at one of these sites | **Yes**, the message is different |
| One of them replaced by another in the same file | **No** (SR-3) |
| `checkServerTrusted` weakened but not empty | **No**, with or without the baseline. Only the tests guard this |
| A new one in `k9mail-vendored` | It would not fail the build: that module sets `abortOnError false` (`k9mail-vendored/build.gradle:91`). Older than this story |

**Condition:** whenever the baseline is regenerated, the number of `X509TrustManager` entries must still be four, at these two files.

## 2. The other baseline entries

- **`ExportedReceiver`:** one entry, `BackupBroadcastReceiver` (`AndroidManifest.xml:157`), the same receiver with only its line moved.
  - It is the only exported receiver without a permission in both merged manifests. The other four need `BROADCAST_SMS`, `BROADCAST_WAP_PUSH` or `DUMP`.
  - A second such receiver would be reported, because one entry covers one finding. If this one were removed and another added, the entry would hide the new one.
  - The receiver reads no extras and acts only if the user switched on third-party integration (off by default), as CNTR-MODERNIZATION-005 says.
- **`StaticFieldLeak`** (`PinCertificateEnrollmentFlow.java:299`): the task can keep the settings screen in memory while it connects. No secret is involved.
- **`LogTagMismatch`** (4): the lines log a position, a message number or a data type. No message text or address.
- **`UseRequiresApi`:** about the navigation bar colour. No security meaning.
- **Forbidden categories:** the baseline has no `NewApi` and no `ForegroundServiceType` entry.

**Can the check `three` pass blindly?** Not on an empty report: it stops with `BLIND`. It read 35 findings, and the injected `NewApi` call was found. Its limits are in SR-6. The later `baseline` check covers the gap: it stops on any entry of these categories except the one receiver.

### Backup (`DataExtractionRules`, SR-2)

I read the platform's own source for level 36 (`android/app/backup/FullBackup.java`, lines 111-112 and 588-613). That it is the same on 31 to 35 and on 37 is inferred.

| Kind of backup | Are the two exclusions applied? |
|----------------|------|
| Cloud backup, all versions | Yes. Without the new rules, the platform falls back to the old descriptor |
| Device-to-device transfer, Android 11 | Yes |
| Device-to-device transfer, Android 12 and later | **No.** For apps that target level 31 or higher the old descriptor is skipped |

What could travel in such a transfer:

- **`credentials.xml`:** normally encrypted with a key that stays in the old phone's key store, so useless elsewhere. If the encryption had failed earlier (BUG-008), the password can still be there in plain text.
- **`pinned_certs.xml`:** public certificates, but the pin arrives without a new enrolment.
- **Settings, never excluded in any kind of backup:** they include the account name, the server address and the restore checkpoint.
- I found no store of message texts in the app's settings files.

The transfer goes to a phone its owner sets up, which is why this is not High.

## 3. The changed dex content (ruling 166)

I read both APKs in `app/build` with my own script. Their SHA-256 values equal the log's final ones.

- **Debug:** all 111 classes are in `classes22.dex`. No other dex file names one of them, as a type or as a text.
- **Release:** none of the 111 is present.

**Can a placeholder replace a real security class? No.**

- An app's class loader asks the platform first, so a device that has `android.net.ssl.EchConfigList` gives the real one. The platform's own code never looks in the app. (This is from my knowledge of Android, not tested here.)
- On an older device a placeholder can be found, but its first use throws `NoClassDefFoundError`. It fails loudly and cannot act as a weak substitute.
- One side effect in theory: a library that tests for a class by name and expects `ClassNotFoundException` would get the other error. No complete name of the 111 occurs in the APK.

**Debug or release:** the owner may install the debug build. The placeholders add no risk there. That a debug build can be debugged over USB is older and unrelated.

**Release change:** none in security terms. The same two methods are called on the same object, which reads the app's own packaged file.

**Supply chain: sound.**

- The verification file is unchanged, and no dependency line changed.
- `android.jar` of `android-37.0` is dated 2026-06-08, months before the story, and its SHA-256 equals the one recorded at the start (`I0-sdk.txt`).
- Limit: this shows it was not downloaded by the story, not that it is the vendor's file.

## 4. The probe's download

- I computed the jar's SHA-512: it equals the `.sha512` file beside it.
- **That proves** the transfer was complete. **It does not prove** the origin, because the checksum comes from the same host.
- **The risk is acceptable:** the jar runs only in unit tests, with the rights of the user who runs them, and no part of it enters the app.
- **It stays on the machine.** The suite does not use it while the default is 29. If the default is raised to 37, later runs will use it. Robolectric's code skips the download, and with it the check, when the file exists.
- **Better:** SR-4. For this jar, the SHA-512 in the implementation log can serve as the pinned value.

## 5. The CI step

- `sdkmanager` comes from the runner image, as before. The step accepts no licence by itself, so a missing licence should stop it.
- `sdkmanager` checks its downloads against the vendor's package list (from my knowledge). The project has no check of its own.
- The change does not touch the cache keys, the action versions or the token rights. SR-3 to SR-5 of U-071's review stand as they were, in BUG-039, item 6.

## 6. Behaviour on the device

- The packaged manifests differ in exactly four values: `compileSdkVersion`, its codename, `platformBuildVersionCode` and `platformBuildVersionName`, for debug and release alike.
- The merged manifests are equal. So permissions, components, `exported` flags, `allowBackup`, the network setting, minimum 24 and target 35 are as before.
- **Can the compile level alone change a security default?** In principle through generated code, merged library manifests or resources. Here the manifests are equal, and the only other changed APK entries are the ones in section 3. I found no such change.

## 7. Homes

| Finding | Home |
|---------|------|
| SR-1, with SR-7 and SR-8 | **None. New bug to raise** |
| SR-2 | **None. New bug to raise**; BUG-040, AC-8, relies on the backup descriptor and must know that it does not cover transfers |
| SR-3 | None yet; proposed U-073 or BUG-039 |
| SR-4, SR-6 | None yet; proposed BUG-039 |
| SR-5 | BUG-039, item 6 |

BUG-037, BUG-038 and U-085 to U-087 fit none of these. One older open point stays in BUG-039: the check against a live advisory database.

### Security Checklist

- [x] Input validation: no app code changed
- [x] Path traversal prevention: no app code changed
- [x] Authentication/authorization: no app code changed; SR-1 is pre-existing
- [x] Data exposure: nothing found in the added lines; SR-2 is pre-existing
- [x] Error handling (no information leakage): no app code changed; SR-8 is pre-existing
- [ ] Dependencies free of known critical vulnerabilities: none changed; not checked against a live database

### Runtime Claims Verified

- [x] The inventory in the log was read; it declares none, which fits a change without app code
- [x] No escape-hatch entry is used, and no claim is left unverified under one
- [x] The injected lint and compiler checks have output and a stated design
- [x] No probe wrote into the sibling plugin repository, as far as the log shows

## What I checked and how

- **Read in full:** the story, the implementation log, both trust classes, `PinnedCertStore`, `DefaultTrustedSocketFactory`, the manifest, the refreshed baseline, the diffs of the build file, workflow, properties file and documents, and Records 59 and 60.
- **Read in part:** the plan, `check72.py`, the mail connection code, the credential store, contracts 001, 002, 003 and 005, `I1-dexwhy-facts.txt`, bug records 037 to 040.
- **Outside the repository, read-only:** the lint and Robolectric jars in the Gradle cache (with `javap`), the platform source for level 36, `android.jar`, the Robolectric jar.
- **Own scripts,** run outside the repository: the dex reading and the jar checksum. I also searched all added lines for e-mail addresses, user paths, the user name, key headers, tokens and passwords: no hit. A control text with an address, a path and a password was found.

## What I did not check

- Nothing was built, run or installed, and no network was used. Test, lint and device results are the recorded ones.
- SR-1 and SR-2 come from reading code and were not reproduced.
- The published checksum of the Robolectric jar, the vendor's value for `android.jar`, and current advisories.
- The two changed instructions in the release dex: I relied on the evidence, because the APK from before the raise is not in the checkout.
- `evidence/IC3-launch.txt` appeared, uncommitted, during this review. It is the orchestrator's record, and I read only its first part.

## Phase Completion Report
---
story_id: "U-072"
phase: "review/security-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-072/review-security.md"
story_status: "in-progress"
current_build_phase: "review"
blockers: 0
warnings: 4
errors: []
notes: "PASS WITH FINDINGS: hiding the four trust-manager findings is acceptable. Two pre-existing Medium weaknesses need new bug records and do not stop the story: an enrolled pin is ignored when the address has no port or has capitals (SR-1), and backup exclusions do not apply to device transfer on Android 12 and later (SR-2)."
---
