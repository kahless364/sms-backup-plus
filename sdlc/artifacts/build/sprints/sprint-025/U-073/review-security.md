---
artifact_type: review-security
story_id: "U-073"
verdict: "PASS"
agent: "Security Reviewer"
timestamp: "2026-12-27T03:48:56Z"
blockers: 0
warnings: 4
---

# Security Review: U-073

## Review Summary

Reviewed the committed change `504ea552..eb9c3eda`: six runtime library families raised, 497 added lines in `gradle/verification-metadata.xml`, one line removed from `MainViewModel.kt`, one manifest comment, three test files, and CR-027 with its two contracts.

**The checksums are sound.** Nothing in the verification file was removed, altered or loosened. All 119 added files were hashed by this review from the Gradle cache, and all 119 equal the recorded SHA-256.

**No other app gains a new way in.** No permission, provider, `queries` entry or exported component was added, in debug or release. Six unexported components of WorkManager are gone.

**No server name, account name or message text reaches a new place.** WorkManager's new database columns hold nothing of the app's data, and its new log lines at the app's level hold ids, class names and tags.

**The main thing to know: with WorkManager 2.12.0 two more kinds of automatic backup end without being counted** by the notification of story U-089: one stopped because the network is blocked (S-1), and one whose worker cannot be created (S-2). In the second case the app used to crash, which the owner could see.

**Four Low findings. None needs a code change in this story.**

Short names. `BW` = `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt`, `RW` = `RestoreWorker.kt` beside it, `VM` = `gradle/verification-metadata.xml`, `C4` = CNTR-MODERNIZATION-004, `E/` = `U-073/evidence/`, `WM` = WorkManager. `I0` is the state before the story, `W` the last increment.

How each statement is known: **read** (by this review, in the code, a class file or a record), **computed** (by a script of this review), **searched**, **reasoned** (my inference, run by nobody), **general** (general knowledge, not checked), **taken** (from the log, the depth check or an evidence file, not repeated). **This review ran no code of the app, no Gradle and no emulator, and made no web request.**

## Verdict: PASS

No Critical, High or Medium finding. Four Low warnings, eleven notes.

## Findings

### Blockers

None (no Critical, no High).

### Warnings

| Id | Severity | Place | Finding | Evidence | What to do |
|----|----------|-------|---------|----------|------------|
| S-1 | Low | `app/build.gradle:155`; `BW:135-148`; `C4:368`, limit (1) | An automatic backup that WM 2.12.0 stops because the network is blocked is not counted, so the notification of U-089 can stay away | read; taken; reasoned | Accept. Name the case in limit (1) at the close |
| S-2 | Low | `app/build.gradle:155`; `app/src/main/java/com/zegoggles/smssync/App.java:162-166` | A worker that cannot be created is now silent; with 2.9.1 the app crashed | read; taken | Accept for this story. Write the sentence CR-027 plans (Part 2, row 5); consider a handler in a later story |
| S-3 | Low | `C4:362`, limit (11) | On a phone with two cores, a mail server that stalls a backup and a restore can hold up "Stop" | read; taken | Accept. Ruling 240 (4) and limit (11) cover it; BUG-056 is the cure |
| S-4 | Low | `implementation-log.md:618-619`; `E/W-kept-names.txt` | The shrunk release build was never started, though the library's keep rules became weaker | read | Start it once on an emulator before it is used |

**S-1 in detail.**

- *Read.* `NetworkRequestConstraintController` replaces the controllers of 2.9.1. On Android 11 and later its shared callback reacts to `onBlockedStatusChanged`; 2.9.1's network state has no such field (taken for 2.9.1).
- *Taken.* The depth check ran it: a running `REGULAR` work was stopped, went back to `ENQUEUED`, and a new job was registered.
- *What follows.* A stopped attempt is cancelled, and `BW:135-148` counts an attempt only while its job is active. On 2.9.1 the same backup would have failed at the socket and been counted (reasoned).
- *Who can cause it.* The phone's own policy: data saver, battery saver, a VPN set to block other traffic (general). Not somebody on the network.
- *A related change.* For "Require Wifi", 2.9.1 asked for a connected, unmetered network. 2.12.0 also asks for a validated one, as both versions do for any network on Android 8 and later (read). Somebody who controls the Wi-Fi and can make Android withdraw the validation could stop such a run. They could already make it fail, and a system job has asked for validation before too (general).
- *Loss:* later backups are missing and the owner is not told. No message or password is exposed.
- *Cure:* limit (1) already excludes "attempts that Android stops before they end". It should also name WM as the one that stops them.
- — Classification: defer-justified — the behaviour is the library's, and the contract's sentence belongs to the close-out that CR-027 has prepared.

**S-2 in detail.**

- *Read.* `WorkerWrapper.runWorker` of 2.12.0 catches the error, writes one ERROR line, calls a handler if one is set, and records a failure. The app sets no handler (`App.java:162-166`).
- *Taken* (the plan's probe, section 2.6, row BUG-043). Periodic work goes back to `ENQUEUED` and one-time work becomes `FAILED`. On 2.9.1 the exception ended the process. `doWork()` never runs, so nothing is counted.
- *How likely.* The dependency nearest to a failure is the encrypted store, and it opens on first use, not when it is built (`EncryptedPrefsSecretStore.java:80-88`, read). A broken Keystore therefore does not lead here. The rest of the object graph was not followed.
- *Loss:* if it happens, every automatic backup fails in silence.
- *Cure, checked:* `Configuration.Builder.setWorkerInitializationExceptionHandler` is public in 2.12.0 (read in the class file). A handler could count the failure. That is new behaviour.
- — Classification: defer-justified — a handler is new production behaviour, which AC-22 keeps out of this story, and no way to reach the fault is known.

**S-3 in detail.**

- *Read.* The default task executor and the workers' context are both `Dispatchers.Default` in 2.12.0. 2.9.1 had a pool of its own (taken).
- *Taken.* With two blocked runs a cancel took 14 ms on four threads and 5.4 s on two, until one run ended.
- *The attack.* A mail server, or somebody on the path, lets a backup and a restore wait at the same time. Each read may wait up to 120 s, and longer if bytes trickle (BUG-056). Meanwhile "Stop", a system stop and every new start wait.
- *Loss:* the owner's "Stop" comes late. Both transfers are blocked at that moment, so little or nothing is sent meanwhile (reasoned).
- — Classification: defer-justified — ruling 240 (4) accepts it, limit (11) states it, and the stalled connection itself is BUG-056.

**S-4 in detail.**

- *Read.* The workers' rule goes from `-keep` to `-keepnames` with constructors, and the kept names go from 135 to 96. The three app workers, `OverwritingInputMerger`, `WorkerParameters`, `WorkDatabase_Impl`, `SystemJobService`, `SystemForegroundService` and all app components are still kept.
- *What is left.* A class missed by the rules shows only at run time. For a worker it would then be silent (S-2).
- *Loss:* a release build whose automatic backups do not run. No data is exposed.
- — Classification: defer-justified — only a run of the release build can answer it, and the build is not published.

### Notes

- **N-1.** Three of the 119 comparisons with the repositories were made by SHA-1, because nothing else is published for `collection-ktx-1.1.0.jar`, its POM and `core-ktx-1.1.0.pom` (read in `E/P-published.txt`). The entries in `VM` are SHA-256 all the same.
- **N-2.** A published checksum comes from the same host as the file. It guards against a damaged or altered local copy, not against a compromised repository. Signature checks are off, as before.
- **N-3.** `VM` also trusts the code of six versions that no final runtime classpath uses: `annotation-experimental` 1.4.0, `collection-ktx` 1.1.0 and 1.4.2, `core` 1.12.0, `lifecycle-livedata-core-ktx` 2.6.2 and `savedstate-ktx` 1.2.1 (computed). All are genuine files of the families. Pruning is housekeeping.
- **N-4.** The merged manifest now has two `<uses-library>` lines, `androidx.window.extensions` and `androidx.window.sidecar`, both `required="false"`, through `preference` 1.2.1. Where the phone's maker ships them, they are loaded into the app. They are system code, and the app does not use the feature.
- **N-5.** `BW:196` and `RW:193` put an exception's message into the work's output data, which WM stores. This is older than the story and unchanged.
- **N-6.** One log line got safer: 2.9.1's DEBUG line that printed a worker's result no longer appears among those of 2.12.0's `WorkerWrapper` (read). It was below the app's level anyway.
- **N-7.** Open-code note K-9 of `C4` (`:322`) says it holds "until increment W of story U-073 is committed". W is `eb9c3eda`, so the note is out of date. CR-027 has its removal planned (Z-1, Z-2).
- **N-8.** At Android's time limit a restore is stopped and starts again at once, while the old thread may still finish one message (CR-027, reasoned there). One doubled message is possible, no exposure. It belongs to BUG-058.
- **N-9.** `security-crypto` 1.1.0 stays and is deprecated as a whole. The story records it; item PO-F.
- **N-10.** `evidence/tools/u073.py` asks two fixed HTTPS hosts for checksum files, with the neutral name `checksum-check`. It sends nothing about the user or the project.
- **N-11.** `sdlc/.skill-context.json` lies untracked in the tree. It is not part of the story and should stay out of its commits.

## 1. Dependency Verification

| Check | Result | Known by |
|---|---|---|
| Configuration block, `verify-metadata`, the two `trust` rules for javadoc and sources | Identical | computed |
| Entries removed or altered | 0 and 0 | computed |
| Components | 995 to 1065: 70 added, with 119 files | computed |
| `also-trust`, `ignored-key`, `trusted-key`, `pgp`, `sha1`, `md5` | 0 before and after | computed |
| Files hashed from the cache | 119 of 119 equal | computed |
| Added components reachable from the ten raised coordinates | 70 of 70, by plain dependencies | computed, from the modules and POMs in the cache |
| Coordinates of W's three runtime classpaths without an entry | 0 | computed |
| `E/*-published.txt` against each commit's additions | R 2, A 3, P 25, C 9, L 51, W 29: same files, same values, all `equal`, each `COMPLETE` for that commit's file | computed |

The start of some of the hashes, for a second reader:

| File | SHA-256 begins |
|---|---|
| `work-runtime-2.12.0.aar` | `a967c776d2c2ff9a` |
| `work-testing-2.12.0.aar` | `eeb7898f7e3098ce` |
| `lifecycle-runtime.aar` (2.11.1) | `f2d47c2a332fe66a` |
| `lifecycle-viewmodel.aar` (2.11.1) | `5305020bb0eb1944` |
| `kotlinx-coroutines-core-jvm-1.11.0.jar` | `d1d75aa01dffbb4d` |
| `kotlinx-coroutines-android-1.11.0.jar` | `c2cb206d27017c7d` |
| `preference-1.2.1.aar` | `40ca8adfdb7effb6` |
| `core-role-1.1.0.aar` | `fbb4e3291d79ae8a` |
| `annotation-jvm-1.11.0.jar` | `a83b827cc17fd6b4` |
| `core-1.13.1.aar` | `2c27de1995356750` |
| `room-runtime-release.aar` (2.7.0) | `8310b9ba101646bd` |

**Not shown by this review:** that these are the files the repositories publish. That is the build's record.

**Rulings 246 and 247 (2) are sound.** They cover five versions that lost the resolution: `core` 1.6.0, `core-ktx` 1.1.0 and 1.12.0, `savedstate-ktx` 1.2.0, `collection-ktx` 1.3.0.

- *Why the entries are needed.* `verify-metadata` is on, so Gradle must also verify the module files it reads and then discards. The alternative would be to loosen the configuration.
- *What they allow.* Nothing runs from a `.module` or `.pom` file. If one of these versions were ever resolved, its JAR or AAR would have no entry and the build would fail.
- *The widening in ruling 247 (2)* lets an older component be the asker, and lets the request be a constraint. That is harmless, because (b), (c) and (d) carry the safety: metadata only, not resolved, checksum equal. Here all five are also reached by plain dependencies from the raised coordinates (computed).
- *One limit.* The commit tool does not look at the mark, so the four conditions rest on the developer's printed check. For these five I confirmed (b), and (c) on W's three classpaths.

## 2. The Merged and Packaged Manifests

Compared by a script, I0 against W, debug and release.

| Item | Change |
|---|---|
| Permissions, `queries`, providers, `allowBackup`, network security configuration, `foregroundServiceType` | None |
| Exported components | The same ten |
| Gone | `SystemAlarmService`, `ConstraintProxyUpdateReceiver`, four `ConstraintProxy` receivers (all unexported); two time actions of `RescheduleReceiver` |
| New | The two optional `uses-library` lines (N-4) |
| W against W0 (the comment edit) | Identical (taken from `E/W-compare.txt`) |

Who can reach the exported library components: `SystemJobService` only the system (`BIND_JOB_SERVICE`); `DiagnosticsReceiver` and `ProfileInstallReceiver` only a holder of `DUMP`, in practice the shell. `SystemForegroundService` is not exported and keeps `dataSync`. `InitializationProvider` stays removed.

## 3. What the Libraries Keep and Log

- **New columns of the work table:** `trace_tag` (from the worker's class name), `backoff_on_system_interruptions` and `required_network_request`. None takes data of the app (read).
- **The failure texts of U-088** go into the `output` column as before. The place is the same in both versions: `androidx.work.workdb` in the no-backup directory, so it is not in Android's backup (read).
- **The record of U-089** lies in the app's settings file, which no raised library's change moves (reasoned).
- **Level:** the app sets none, so WM logs INFO and above.
- **New or changed lines at that level** hold fixed text, work ids, class names, tags and the foreground type. The tags are the app's fixed names of backup types. No output data is among them (read, class files of both versions).
- **Exceptions:** WM logs a throwable that leaves a worker at ERROR, in both versions. No change.
- **Diagnostics** print id, class, job id, state, unique name and tags, to a holder of `DUMP` only, as before.
- **Trace tag:** on Android 15 and later the class's name is also given to the system's job (read). It says nothing about the owner.

## 4. Behaviour That Matters for Safety

- **Network constraint:** S-1. The request asks for `INTERNET` and `VALIDATED` and accepts a VPN (read). TLS and certificate checks are the app's own and untouched.
- **Foreground time limit:** `onTimeout` stops only work of the type concerned, with stop reason -128, and then the service (read). It matches limit (10). Android used to end the app here, so this is an improvement. N-8 names the one side effect.
- **Threads:** S-3. The code matches limit (11).
- **R8:** S-4. `app/proguard-rules.pro` is unchanged. The rules now keep annotations at run time, which are names from the code and no secrets.
- **`super.onCleared()` removed:** the method is empty in both versions (taken), so nothing that was cleared stays behind. The BUG-005 test and lint pass (read in the records).

## 5. Versions

- **No pre-release is left** on W's three classpaths (searched for alpha, beta, rc, dev, snapshot).
- **I know of no published vulnerability in the new versions.** That rests on general knowledge up to October 2026 and on no live list. Lifecycle 2.11.1 is younger than that. The log names the same gap.
- The repositories, the root build files, `gradle.properties` and the Gradle wrapper are unchanged (read).

## 6. Tests and Evidence

Searched in all 46,396 added lines of 265 files, without a cut-off:

| Looked for | Found |
|---|---|
| Assigned passwords, tokens, keys; key material; app-password shape | 0 real hits (11 are English phrases) |
| E-mail addresses, profile paths, user and host names, emulator serials | 0 |
| Phone numbers | 1, `+15550730001` in `RecordedWorkStateTest.kt`, made up |
| Message texts | Only "sms 0" and "sms 1", made up |
| The sibling plugin repository | 0 |

## Security Checklist

- [x] No hardcoded credentials or secrets
- [x] Input validation: no new input; the exported receivers are unchanged
- [x] Output encoding and injection: not touched
- [x] Path traversal: not touched
- [x] Authentication tokens handled securely: the credential store and its library are unchanged; reading the old credentials after the update is device check IC-5
- [x] Authorization checks: exported components and their permissions unchanged
- [x] Sensitive data encrypted at rest and in transit: unchanged
- [x] Error messages do not leak internal details: no new text at the app's log level
- [x] Dependencies have no known critical vulnerabilities: as far as section 5 goes

Requirements read: REQ-MODERNIZATION-002 and -004 by searched passages (transport and credentials: nothing touched), REQ-MODERNIZATION-016 by searched passages. None is violated by what was read.

### Runtime Claims Verified

- [x] The inventory was read (`implementation-log.md:566-607`): five claims, all with a probe
- [x] Every declared claim has a stated design and output. The records of the test cases and the 15 mutation results were opened; every mutation says `matches`
- [x] The designs are adequate for what they claim. The cancel and replace probe uses the real scheduler, WM and worker on real threads, with the transport held inside the upload. The mutations make the cancel claims falsifiable. Each design names what it does not cover
- [x] One weakness, not blocking: the fault for "collects nothing while stopped" ran on Lifecycle 2.6.2 only. The same test passes on 2.11.1, and the claim protects no secret
- [x] Escape hatches: none
- [x] Completeness: the runtime criteria that bear on security are IC-5 (old credentials are read) and IC-6 (no `SecurityException`). Both are device checks set for after the reviews. The log claims neither and lists every device step as not shown, so nothing is under-declared
- [x] No probe wrote into the sibling plugin repository: no design or command names it, and the search found no trace
- [x] UNVERIFIED (escape-hatch) claims: None. **Open, not verified: IC-3 to IC-8**

## What to Look At on the Device

1. **IC-5:** the stored credentials are read after `install -r`: a backup without a login error.
2. **The update over a waiting backup:** database 20 to 24, the jobs in their new namespace, one entry of each kind, no message lost or doubled.
3. **The log since the update:** no server name, account name or message text in any `WM-` line. The plan's `bad73` looks for errors only, so this is an extra search.
4. **"Could not create" lines:** none (S-2). The plan's `bad73` finds them.
5. **If it is allowed:** a start of the shrunk release build with one automatic backup (S-4).

## What Was Not Examined

- No test, build or probe was repeated.
- The repositories' published checksums were not asked for.
- The source code of the raised libraries was not reviewed. Class files of WM were read where a question needed it; Lifecycle, coroutines, Room and preference were not.
- What the exceptions behind WM's "Data" ERROR lines can contain.
- The full object graph behind a worker's construction (S-2).
- WM's behaviour on a blocked network, at the time limit and on two cores was read or taken, not run.
- Of CR-027 the passages on this story's limits and its Part 2 were read, not the whole record. The design DES-MODERNIZATION-014 was not opened.

## Phase Completion Report
---
story_id: "U-073"
phase: "security-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-073/review-security.md"
story_status: "in-progress"
current_build_phase: "review"
blockers: 0
warnings: 4
errors: []
notes: "Four Low findings, all defer-justified. S-1 and S-2 need a sentence in CNTR-MODERNIZATION-004, limit (1), at the close. IC-3 to IC-8 are open."
---
