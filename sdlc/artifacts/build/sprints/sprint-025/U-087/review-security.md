---
artifact_type: review-security
story_id: "U-087"
verdict: "PASS"
agent: "Security Reviewer"
timestamp: "2026-12-24T06:20:00Z"
blockers: 0
warnings: 3
---

# Security Review: U-087

## Review Summary

Reviewed the uncommitted change on `7ffe5ffd`: `app/build.gradle` (blob `82cc027e…`, one changed line and a six-line comment), the 78 evidence files, the tools, and the app code that holds or reaches secrets. Nothing was run.

The change gives Hilt's two compile tasks four options they had missed and takes nothing away. The compiler's strictness holds, no secret-holding object changed its scope or its dependencies, and no security check moves behind the first use it protects. The evidence holds no personal data and no secret.

There are three Low findings. One is an old gap in the credential migration that this review came across; the story does not touch it.

Short names: `E/` = `sdlc/artifacts/build/sprints/sprint-025/U-087/evidence/`; `…` = `app/src/main/java/com/zegoggles/smssync`; `Store` = `…/preferences/EncryptedPrefsSecretStore.java`.

## Verdict: PASS

**PASS WITH FINDINGS.** No Critical, High or Medium finding. Nothing here should stop the story.

## Findings

### Blockers

None (no Critical, no High).

### Warnings

| Id | Severity | Place | Finding | Why it matters | Origin | Fix or owner |
|----|----------|-------|---------|----------------|--------|--------------|
| SR-1 | Low | `Store:267-269`, against `:279` and `:282-290` | If the app's process ends after the encrypted commit (`:279`) and before the plaintext is removed (`:282-286`), the next start finds the marker and returns at `:267`. The readable password or tokens are then never removed. A "degraded" flag set by an earlier start is not cleared either (`:290`) | CNTR-MODERNIZATION-003 (Interruption safety) promises that "an opportunistic clear removes any residue"; the code has none. The secret would stay readable in the app's private file, which a device transfer copies (BUG-042). With the flag left on, backups stay blocked. The window is milliseconds, in the one start that migrates | **Pre-existing**, unchanged. Read, not reproduced | **New bug to raise.** When the marker is present, remove the three plaintext keys and clear the flag before returning |
| SR-2 | Low | `plan.md`, section 9a, "Record" and step 5 | The raw captures (48 logs of the whole device, screen dumps) "stay in `OW`", with no step that deletes them. Step 5 also says to "name the line" of an error, and that line can hold a server name, an account or a password (BUG-041, item 2) | Private data would lie unprotected on the computer for no further use | **Introduced** (plan text; no code) | Orchestrator, in the device step: see "Advice for the Device Step" |
| SR-3 | Low | `app/build.gradle:48-56`; `E/I2-compare.txt` | The shrunk release build has never been started on a device. The records of U-060, U-061, U-069, U-071, U-072, U-075 and U-077 that I searched all say so, and this story changes 38 of its classes | A fault that only the shrunk build has would show first on the owner's phone, as a crash at start or a worker that is not created. The static evidence makes this unlikely (question 3) | **Pre-existing**; this story adds a little to it | Add as an item to BUG-039: one start and one backup of a locally signed release build. The owner decides, because it needs a signing key and a device without the configured debug app |

- SR-1 — Classification: defer-justified — it is a behaviour change in the credential store, outside this build-only story, and needs a test.
- SR-2 — Classification: defer-justified — it concerns how the orchestrator runs a later step, not a file of this change.
- SR-3 — Classification: defer-justified — it can only be settled by running a signed release build, which ruling 178 leaves out of this story.

### Informational

| Id | Place | Note |
|----|-------|------|
| I-1 | `E/I3-inject.txt`, `E/I2-args.txt` | The failing compile was made for **debug** only. For release the proof is the argument list: `-Werror` and `-Xlint:unchecked` stand first, equal to before. That is enough, because both variants use the same compiler and the same two flags |
| I-2 | `E/I3-inject.txt`; `E/tools/s87.sh:70` | The function prints the blob of the copied `app/build.gradle`, but the evidence file does not hold that line. That the scratch copy had the changed file rests on the tool's text |
| I-3 | `E/I2-javac.txt` | The warning comparison does not list Hilt's own compile tasks. A warning there would have failed the build, since both have `-Werror`; a mere "Note" would not be seen |
| I-4 | `sdlc/artifacts/build/sprints/sprint-025/U-072/evidence/tools/s72.sh:47-53` | `net=ok` means "no repository refused and no connection failed". It does **not** mean "nothing was downloaded". See question 4 |
| I-5 | `…/preferences/AuthPreferences.java:133-135`; `…/preferences/Preferences.java:293-295` | The scoped `SecretStore` is not the only one in the process: every `AuthPreferences` builds its own. Same in both forms; no effect of this change |

### Security Checklist

- [x] No hardcoded credentials or secrets in the change or the evidence
- [x] Input validation: not touched
- [x] Path traversal: the tools extract no archive; the one recursive delete is guarded
- [x] Authentication and authorisation: no code, manifest or permission changed
- [x] Sensitive data at rest and in transit: store, pin and trust code unchanged, same wiring
- [x] Error messages: unchanged (BUG-041 stays open)
- [x] Dependencies and `gradle/verification-metadata.xml`: unchanged

### Runtime Claims Verified

- [x] `## Runtime Claims` read: eight claims, each with a probe, its design and output; no escape hatch.
- [x] Probe design is adequate. The argument reading has a control (the two flags on the app's own task) and was seen giving the other answer right after the edit (`E/I2-switch-args-check.txt`: both Hilt tasks `EXECUTED`).
- [x] The strictness claim is probed by a compile that really fails, in the changed tree's scratch copy (I-1 and I-2 are its limits).
- [x] Completeness: the security-relevant runtime criteria (AC-4, IC-2) are covered. The log states openly that no worker was created through Hilt on a device and that nothing is claimed about the release APK at run time.
- [x] No probe wrote into `../amp`; the tools name only this repository and the work folder.
- [x] UNVERIFIED (escape-hatch) claims: None.

## For the Owner

This change is safe for your password, your certificate pin and your messages: the app builds the same objects in the same places as before. One old, very unlikely gap in the first-start encryption of the password should get its own bug record.

## The Seven Questions

### 1. Does the compiler's strictness still hold? Yes

- **No task escapes.** `configureEach` covers tasks that exist already and tasks added later, as the old form did. The condition on the name (`app/build.gradle:197`) is unchanged, so test compiles stay exempt. The vendored mail module was never covered by this block.
- **No task gets the flags too late.** The block replaces the whole list (`:209`), so running after a plugin would erase the plugin's arguments. In all four non-test lists the two flags are arguments 0 and 1 and the plugins' arguments follow, before and after (`E/I0-args.txt`, `E/I2-args.txt`).
- **Nothing disappeared.** I compared the lists with my own script: the three non-Hilt tasks are equal in content and order. Both Hilt tasks keep their six arguments in order and gain four.
- **The four added arguments are harmless:** `dagger.fastInit=enabled` (the wanted form), `projectType=APP`, and `disableAndroidSuperclassValidation=true` and `useAggregatingRootProcessor=false`, which were there already with the same values. The name of the third sounds like a check switched off, but its value did not change. No JDK image argument was added.
- **The flags act** in the debug compile: `E/I3-inject.txt` holds both required messages. For release see I-1.

### 2. Does the generated code change what is created, when, and for whom? No

I read the sources, the wiring table (`E/I2-wiring.txt`) and the scoped lines of both components (`E/I0-component-lines.txt`, `E/I2-component-lines.txt`). The same eight bindings are `DoubleCheck` in both.

| Object | Scope before and after | What its creation does | First real work |
|--------|------------------------|------------------------|-----------------|
| `SecretStore` | One per app | Keeps the context (`Store:86-88`) | Encrypted file and key: at first use (`Store:106-134`) |
| `AuthPreferences` | One per app | Keeps references; builds its own store object, also lazy | At a read of a credential, after the migration gate |
| `Preferences` | One per app | Opens the settings file | At start, in both forms |
| `WorkManagerScheduler` | One per app | Keeps three references (`…/scheduler/WorkManagerScheduler.kt:88-92`) | At a scheduling call |
| `MailTransportFactory` | New per request | Returns a function (`…/di/MailModule.kt:73-105`) | Address, pin and trust policy are read at **each** `create()` |
| `TokenRefresher`, `OAuth2Client` | Not in the component | Built by hand per run (`…/service/WorkerEngineFactory.kt:93-98`) | During the run |
| Certificate pin store | Not in the component | Built by hand per transport (`…/di/MailModule.kt:86`) | At the connection |
| State repository | One per app | Two in-memory flows | – |

- **No dependency was swapped.** Workers, both maps and `App`'s four injections get the same things in the same order. The `SingleCheck` on the three assisted factories keeps a small factory object, not a worker.
- **No security step moves.** No injected constructor or `@Provides` method reads or migrates a credential, makes a key, checks a pin or registers a receiver.
- **The order that protects the credentials is written by hand** in `App.onCreate()`, after injection: the gate is prepared, then the migration starts, then WorkManager. It does not depend on the form.
- **The contract verification's statement is confirmed for these objects.** `App` asks for the state repository, the settings, the worker factory and the scheduler (with its secret store) at start in both forms.

### 3. The release build

- **The counts are right:** 34 mapping classes and 27 usage entries, no class outside the allowed kinds (`E/I2-compare.txt`). Kept names, seeds, R8 rules, manifests and backup rules are equal; I compared the saved pairs myself.
- **Nothing reached by name was lost:**
  - The three workers keep their names in the mapping and in the dex (`E/I2-form.txt`), as `-keepnames @HiltWorker` requires.
  - All manifest classes keep their names (`E/I2-r8.txt`).
  - The three service entries point to the same classes. The two renamed entry files follow R8's new short names (`E/I2-services.txt`).
- **What R8 now removes** is generated factories that nothing calls any more. They are reached by direct calls, never by name.
- **The `androidx.hilt` factory is harmless.** `dagger.internal.Factory` adds no method to `Provider`; the class kept its code and only names the parent interface.
- **Residual risk:** SR-3. The project has `-dontoptimize`, so R8 only removes and renames here, which keeps the risk low.

### 4. The build as an attack surface

- **Init script** (`E/tools/u087-read.init.gradle.txt`): it registers two listeners and prints. It changes no task, writes no file and uses no network. It was passed on the command line, not placed in the Gradle user home. Gradle keeps a compiled copy of any script in its cache (recalled); that copy does nothing by itself. The committed `.txt` is referenced by no build file.
- **`u087_check.py`:** reads text and archives, writes one output file or numbered dex files in the work folder, and starts only `dexdump`, without a shell. It runs nothing from an input file and extracts no archive by entry name.
- **`s87.sh`:** sources U-072's `s72.sh` and writes evidence, the work folder and, in `edit87`, the one edit of `app/build.gradle`. In the scratch copy it runs the project's own Gradle wrapper.
- **The removal is safe** (`s72.sh`, `rmcopy`): the name allows only small letters and digits, the path must be absolute, and neither it nor a parent may be a repository. It can only delete `copy-<name>` inside the work folder.
- **Downloads:** no refresh and no writer mode (`grun` refuses both), `verification-metadata.xml` has the blob of HEAD, and no dependency changed. The evidence cannot prove that nothing was fetched (I-4). Any fetched library would have had to match a recorded checksum, because verification is on; only `-sources` and `-javadoc` files are exempt.

### 5. Information in the evidence: clean

- I searched all 83 text files of the story folder, not only twelve, for the user name and its parts, the host name, profile paths, drive paths, private network addresses, mail addresses and key or signing words. The only hit is a library method name (`setKeyStore`, `E/I0-usage-core.txt:1329` and the same line at I2).
- The argument lists show the JDK image as `<home>\.gradle\…`, and no processor jar path.
- **Signing:** `app/build.gradle:13-17` and `:32-39` read the values from `keystore.properties`, which is ignored by Git and does not exist here. The release build is therefore unsigned (`:55`).
- `sdlc/.skill-context.json` is untracked and not part of the story. It holds only times and step names; leave it out of the commit.

### 6. The device step

See the next section.

### 7. Known open records

| Record | Effect of this change |
|--------|------------------------|
| BUG-037 | AC-1 to AC-4 are met and AC-6 did not arise. **AC-5 (start times) is open** until the device step. Close it after that, or note AC-5 as open, as ruling 178 says |
| BUG-039 | Not touched. The lines its items name in `app/build.gradle` all lie above line 190, so none moved |
| BUG-041 | Not touched: address, pin lookup and log texts are the same |
| BUG-042 | Not touched: manifests and backup rules are equal. SR-1 would make its effect worse in a rare case |
| BUG-044 | Not touched: the redirect screen and the sign-in code are the same |

## Advice for the Device Step

**What the app logs at a normal start (read):** the receiver being switched on or off, "migration gate signalled", the first backup and restore state, and perhaps a missing Google Play Services or permission. The debug build can also log the address of a changed SMS or call-log row, which holds a row number. **None of these carries a phone number, an account or a server name.**

**Lines that can carry them**, all outside a normal start:

- a stack trace or any exception text;
- `BackupWorker: MailException` with its causes: with an unusable address it holds the whole connection string, **password included** (BUG-041, item 2);
- `onActivityResult(…)`, "Looked up unknown address", "ignoring call log entry", "messageFromMapMms".

**So:**

1. Keep the plan's rule: only its three listed line patterns enter the repository, never "all lines of the process id".
2. For an error, record the exception's **class name** and the source line, not the text.
3. Treat the folder `OW` as secret. Delete it once the record is written; keep a single raw log only if a crash has to be examined.
4. Putting auto backup back starts a **real backup** to the configured mail account. That is expected. Its log is the one most likely to hold private data.
5. Read both settings back, on every route, also after a stop.

**Can 48 abrupt ends damage data? Not that I can find.**

- **Credential migration:** on a device where it has finished, a start finds the marker and writes nothing. SR-1 needs a kill in the one start that migrates. A check that shows no value, before the first kill: count `name="login_password"`, `name="oauth2_token"` and `name="oauth2_refresh_token"` in `shared_prefs/credentials.xml` through `run-as`. **All must be 0;** otherwise stop and tell the owner.
- **Settings:** the start can write a version number and small flags. Android replaces a settings file as a whole and keeps the old one until the new one is complete (recalled).
- **WorkManager's database:** SQLite is built to survive a killed process (recalled). With auto backup off, nothing of the app should be waiting.
- **Timing:** the plan ends the process at least seven seconds after the start, in the background, long after these writes. Keep that wait if `run-as … kill -9` replaces `am kill`.
- **A line that is not a fault:** WorkManager may log that the app "was force-stopped, rescheduling" after `am kill` (recalled, not checked).
- **The real risk is the installation:** keep `sync` and the wait after each one (Record 62).

## What Was Checked, and How

- **The change:** `git status`, `git diff HEAD` and blob hashes. Only `app/build.gradle` differs. Sources, manifest, resources, R8 rules, lint baseline, other build files, wrapper and verification file equal HEAD.
- **Read in full:** the story, the implementation log, both build files, the R8 rules, the two tools, the init script, `s72.sh`, `sanitize.py`, the contract verification and the depth check, `App.java`, all Hilt modules, `Store` and `CredentialMigrationGate.java`.
- **Read in part:** the plan (sections 0, 1, 2, 9a, 11), `AuthPreferences`, `Preferences`, the injected constructors, `MainActivity`, `StatusPreference`, all log calls of the app, BUG-037, 039, 041, 042 and 044, REQ-MODERNIZATION-002 and 004, CNTR-MODERNIZATION-003.
- **Computed by my own script,** run outside the repository: the argument lists, 33 pairs of saved evidence, and the search for private data.

## What Was Not Checked

- Nothing was run: no Gradle, build, test, device or network. Test results and APK contents are the developer's evidence.
- The full generated component, the APKs, the mappings and the raw Gradle logs lie in the developer's work folder and in `app/build`, which I did not open. The wiring rests on the table and the saved lines.
- The classes of Gradle and of Hilt's plugin were not read again; the depth check did that.
- The plan review was not read, and the plan's other sections were not judged.
- Statements marked "recalled" are general knowledge about Android, Gradle and WorkManager.

## Phase Completion Report
---
story_id: "U-087"
phase: "review/security-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-087/review-security.md"
story_status: "in-progress"
current_build_phase: "review"
blockers: 0
warnings: 3
errors: []
notes: "No Critical, High or Medium finding; the compiler's strictness, scopes, wiring and secret handling are unchanged. Three Low: an old gap in the interrupted credential migration (new bug to raise), raw device logs to be deleted after the device step, and the release build never started on a device."
---
