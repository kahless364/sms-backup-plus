---
type: bug
status: ready
artifact_type: bug
severity: medium
priority: medium
complexity: medium
parallel_eligible: true
iteration: 1
requirements: []
design_docs: []
integration_contracts: []
dependencies: []
related_items: []
platforms: []
tags: []
id: BUG-042
title: The backup exclusions do not cover a device-to-device transfer on Android 12 and later, and a transferred credentials file blocks the app
domain: build
origin: code-review
updated_at: '2026-12-23T19:13:01.834Z'
---

# BUG-042: The backup exclusions do not cover a device-to-device transfer on Android 12 and later, and the app cannot recover from a transferred credentials file

## Description

From the security review of story U-072 (finding SR-2), which read code and reproduced nothing. This record read the code again and **also ran nothing**. The weakness is older than U-072, which changed no app code. Line numbers are those of HEAD (`26785e49`). In the paths below, `…` stands for `app/src/main/java/com/zegoggles/smssync`.

### Item 1: the exclusions are not applied to a transfer (SR-2)

**Read from the app:** backup is allowed (`android:allowBackup="true"`) and the rules are in `android:fullBackupContent="@xml/backup_descriptor"` (`app/src/main/AndroidManifest.xml:81-82`). There is no `android:dataExtractionRules`. The descriptor excludes `credentials.xml` and `pinned_certs.xml`, nothing else (`app/src/main/res/xml/backup_descriptor.xml:4`, `:7`). The target level is 35, the minimum 24 (`app/build.gradle:24-25`).

**Read from the platform's source** (`android/app/backup/FullBackup.java`, levels 34 and 36, lines 575 to 625; the two are equal):

| Kind of backup | Rules used today |
|----------------|------------------|
| Cloud backup | The descriptor (used when there are no new rules) |
| Device-to-device transfer, Android 12 and later, app targets level 31 or higher | **None: the descriptor is skipped and everything is copied** |
| Device-to-device transfer, Android 11 and older | The descriptor (inferred: the platform change is tied to Android 12) |

Levels 31 to 33 and 35 were not read. That they behave alike is inferred from the text of the platform change, which names target level 31. Never copied in any kind: the cache folders and the folder Android calls "no backup" (`BackupAgent.java`, level 36, lines 426-430, 594-596).

**What the app stores** (search for preference files, databases and files over `app/src/main` and the vendored mail library):

| File | What it holds | Cloud backup today | Transfer, Android 12+ | On the new phone |
|------|---------------|--------------------|------------------------|------------------|
| `credentials.xml` | Password or sign-in tokens, encrypted, **with the two key sets that decrypt them**; these are themselves locked by a key in the old phone's key store | Excluded | **Travels** | Cannot be read: item 2 |
| `pinned_certs.xml` | The pinned certificates (public data), by host and port | Excluded | **Travels** | The pin works without a new enrolment |
| Default preferences | Account name, server address, all settings; the watermarks of the three data types; the record of recently backed-up SMS (dates and digests, no text) | Copied | Travels | The next backup continues where the old phone stopped; wanted, see below |
| `restore_checkpoints.xml` | The position of an unfinished restore (BUG-040) | **Copied** | Travels | The first restore can skip messages: BUG-040, case h |
| `credentials_meta.xml` | One flag: encryption failed at the last start | **Copied** | Travels | See below |
| `sms_backup_plus.log`, in the app's external files folder | The app's log; the only writer stores a set-up status line, and only with the debug log on (`…/receiver/SmsBroadcastReceiver.java:86-89`) | Copied | Travels | Harmless |
| WorkManager's database | Waiting and past work | Never copied: it is in the "no backup" folder (read from the 2.9.1 library) | Never copied | – |
| Attachments being loaded | Temporary files in the cache folder (`…/mail/transport/K9MailTransport.java:129`) | Never copied | Never copied | – |

- The app has no database of its own, and no file holds message texts. `credentials_fallback` is named in `…/preferences/PlaintextSharedPrefsSecretStore.java:33`, but nothing creates that class. The mail library's own key file is never created, because nothing sets its folder. The About dialog's web view and the libraries may write files of their own; those were not listed.
- **`credentials_meta.xml`:** the comment at `…/preferences/EncryptedPrefsSecretStore.java:326-328` says it is excluded with `credentials.xml`. **It is not:** the descriptor names the exact file. The effect after a cloud backup is small (inferred): the first start writes the credentials file anew and clears the flag (`:266-290`).
- **If encryption had failed on the old phone (BUG-008),** `credentials.xml` can still hold the password readable. A transfer then copies it so, and the new phone encrypts it at its first start.

**The watermark is meant to travel.** REQ-MODERNIZATION-020, AC-19, requires that the first backup on another phone uploads nothing the old phone had backed up, and story U-070 built its record for that. On the new phone the next backup takes SMS newer than the watermark, and those up to six hours older that are not in the record (`…/preferences/SmsBackupWindow.java:51`). **An older message that is only on the new phone is not backed up.** That is so after a cloud backup too, and is not part of this bug. **New rules must therefore not exclude the default preferences.**

### Item 2: a credentials file that cannot be read stops backup and restore, and entering the password again fails

**Read from the code and the two libraries** (`security-crypto` 1.1.0 and `tink-android` 1.8.0, compiled code). After a transfer to a phone whose key store lacks the old key:

1. At the first start the app creates a new master key and tries to open `credentials.xml`. The key sets in the file cannot be unlocked with the new key. The library then tries to read them unencrypted, fails, and passes the error on.
2. The app catches it, sets the "encryption failed" flag and leaves the file as it is (`EncryptedPrefsSecretStore.java:250-264`). It tries again at every start, with the same result. Nothing removes or replaces the file.
3. While the flag is set, every backup and restore is refused (`…/activity/MainViewModel.kt:130`, `:166`; `…/scheduler/WorkManagerScheduler.kt:134`, `:171`, `:219`, `:263`, `:304`, `:345`, `:381`).
4. The screen says "Credential encryption failed on a prior launch. Backup and restore are blocked until credentials are re-entered" (`res/values/strings.xml:78`).
5. **Following that advice fails:** saving the password opens the same file, and the error is not caught (`EncryptedPrefsSecretStore.java:162-164`; `…/activity/fragments/AdvancedSettings.java:391-393`). The same holds for a new Google sign-in (`…/activity/MainActivity.java:334`) and for removing the account (`…/preferences/AuthPreferences.java:187`). **Inferred: the app crashes.**

**Way out (inferred):** clear the app's data or reinstall it, then set it up again. The watermarks are then gone too, and the next backup uploads all messages on the phone again, unless a cloud backup brings the settings back.

**Not only a transfer:** any loss of the key in the key store, with the file still there, should lead to the same state. This item therefore needs its own fix; new exclusion rules alone do not help a phone that already has the file.

### Who is exposed to what

A transfer goes from the owner's old phone to the owner's new phone, started by the owner. **No third party receives anything.** The encrypted password is useless without the old phone's key, and the certificates are public. The realistic harm is a wrong state on the new phone:

- an app that cannot back up, and may crash when the password is entered (item 2);
- a pin that is active without a new consent, against CNTR-MODERNIZATION-002, lines 86-87. It is the same certificate for the same server, so the check is as strict as before;
- a restore checkpoint that belongs to the old phone (BUG-040).

## Steps to Reproduce

Derived from the code. **None was run.** Two devices, the new one with Android 12 or later; no real password.

1. On the old phone set up an account with a password, pin a certificate and make one backup.
2. Set up the new phone with a direct transfer from the old one, apps included.
3. Open the app on the new phone. Expected from the code: the message "Encryption error — backup paused", and the server settings show the certificate as pinned.
4. Enter the password in the server settings. Expected from the code: the app crashes.

## Expected Behavior

1. What the app excludes from backup is excluded from every kind of backup, and what it needs on a new phone is copied by every kind.
2. When the stored credentials cannot be read, entering them again makes the app work.

## Actual Behavior

1. On Android 12 and later a transfer copies the credentials file and the pinned certificates.
2. The app refuses backup and restore, and by the code cannot store a new password.

## Evidence

- `sdlc/artifacts/build/sprints/sprint-025/U-072/review-security.md`, SR-2 and section "Backup" (uncommitted when this was written).
- Code at HEAD, lines as named above. `app/lint-baseline.xml:262-271`: lint reports `DataExtractionRules` for the manifest's line 82; the baseline hides it.
- Platform source on this machine: `FullBackup.java` (levels 34, 36), `BackupAgent.java` (level 36).
- Compiled libraries, read with `javap`: `EncryptedSharedPreferences` keeps both key sets in the file it encrypts; `AndroidKeysetManager.Builder` passes the error on; `WorkDatabasePathHelper` uses the "no backup" folder.
- CNTR-MODERNIZATION-002, lines 86-87: a pin never travels silently to a new device. CNTR-MODERNIZATION-003, lines 110-122: no file with the secret keys, encrypted or not, is in Android's auto-backup. REQ-MODERNIZATION-004, condition 4 (line 49). None of them names device transfers.
- Story U-070's security review (line 49) had noted that the descriptor's effect on Android 12 and later was not probed.
- **Tests:** `LateVisibleSmsSkipResetRestoreTest` (`:208-283`) reads the descriptor and copies what it allows. It models the cloud backup only. No test covers a transfer, or an unreadable credentials file followed by a new password.

## Acceptance Criteria

**Item 1**

- [ ] AC-1: the manifest names a `dataExtractionRules` resource with a `cloud-backup` and a `device-transfer` section, and both exclude `credentials.xml` and `pinned_certs.xml`; a test reads the resource and proves it for each section.
- [ ] AC-2: `fullBackupContent` stays for Android 11 and older, and a test shows that the descriptor and both sections exclude the same files, except where **Q-1** decides otherwise.
- [ ] AC-3: the default preferences are excluded nowhere, and the two tests of REQ-MODERNIZATION-020, AC-19, pass for the file sets of the descriptor and of both sections.
- [ ] AC-4: for `restore_checkpoints.xml` and `credentials_meta.xml` the decision to exclude or to copy is recorded and stated in all three rule sets; the comment at `EncryptedPrefsSecretStore.java:326-328` is true afterwards.
- [ ] AC-5: on a device or virtual device with Android 12 or later, a transfer or the platform's test for one shows that the two excluded files do not arrive and the default preferences do; the record names the means used.
- [ ] AC-6: the lint baseline has no `DataExtractionRules` entry, and lint reports none.

**Item 2**

- [ ] AC-7: with a credentials file whose key sets cannot be unlocked, entering a password does not end the app, the password can be read back, it is stored encrypted, and the "encryption failed" flag is cleared; a test proves it and fails on today's code. The same holds for a new Google sign-in and for removing the account.
- [ ] AC-8: a temporary failure of the key store does not delete credentials that a later start could still read; a test proves it. What the app may discard, and when, follows **Q-2**.

**Both**

- [ ] AC-9: existing tests pass unchanged except where a criterion above, with its change record, names a change; no coverage floor is lowered.

### Integration Criteria (if fix modifies component boundaries)

- [ ] IC-1: CNTR-MODERNIZATION-002 (lines 86-87) and CNTR-MODERNIZATION-003 (lines 110-122) name device transfers and the new resource, by a change record.

## Impact Analysis

- **User:** only on a change of phone with a direct transfer to Android 12 or later; then item 2 stops the app until its data are cleared.
- **Layers:** manifest and `res/xml` (item 1); `EncryptedPrefsSecretStore`, and the callers that store or remove credentials (item 2).
- **Contract:** CNTR-MODERNIZATION-002 and 003 as above. Their file names do not change.
- **BUG-040, AC-8** says that a checkpoint "restored from Android's backup" is never applied, "shown by the backup descriptor or by the identity the checkpoint carries". Its first way assumes that an entry in the descriptor keeps the file out of every backup. **That assumption holds for cloud backups and for transfers on Android 11 and older, not for transfers on Android 12 and later.** For those the file must be excluded in the `device-transfer` section, or the second way (identity) be taken, which works for every kind.
- **Severity stays medium:** nothing reaches a third party and no message is lost, and the event is rare; but when it happens, backup stops, the app's own advice does not work, and the way out costs the settings.

## Suggested Approach

Advisory; nothing is decided. **What a rules file would have to state:** a root element `data-extraction-rules` with the two sections `cloud-backup` and `device-transfer`, each with `exclude` elements of domain `sharedpref` for the same paths as today. A section that is left out is not neutral: without `cloud-backup` the platform uses the old descriptor; without `device-transfer` everything is copied. For item 2, tell "cannot be unlocked with this key" from "key store not available now", and only in the first case start a new file when the user enters credentials.

## Affected Code

| File | Current Behavior | Change |
|------|-----------------|--------|
| `app/src/main/AndroidManifest.xml:81-82` | Names the old descriptor only | Also names the new rules |
| `app/src/main/res/xml/` | `backup_descriptor.xml` with two exclusions | A second resource with two sections |
| `…/preferences/EncryptedPrefsSecretStore.java:105-130`, `:162-190`, `:250-264` | An unreadable file stays for ever; storing throws | Recovery when credentials are entered |
| `app/src/test/…/service/LateVisibleSmsSkipResetRestoreTest.kt:208-283` | Reads the old descriptor only | Also the two new sections |
| `app/lint-baseline.xml:262-271` | Hides the finding | Entry removed |

## Existing Behavior to Preserve

- A cloud backup excludes `credentials.xml` and `pinned_certs.xml`.
- Settings, watermarks and the SMS record reach a new phone, so nothing is uploaded twice (REQ-MODERNIZATION-020, AC-19).
- Credentials are never stored readable as a way out (BUG-008), and backup stays refused while encryption does not work (story U-054).
- The move of old readable credentials into the encrypted file, with its order of steps (CNTR-MODERNIZATION-003).

## Verification Steps

1. AC-1 to AC-4: unit tests that parse the manifest's resources.
2. AC-5: a device check; the platform's backup tool may offer a transfer mode (from platform knowledge, not tried).
3. AC-7 and AC-8: tests with a store whose opening fails permanently, and one whose opening fails once. The unit-test environment has no Android key store, so the failure is injected through `getEncrypted()`, which is open for that. Whether a real key loss behaves alike needs a device.

## Root Cause Analysis

Item 1: Android 12 split the backup rules in two and stopped applying the old descriptor to transfers for apps that target level 31. The target went from 29 to 35 with story U-003 (commit `e86ef3f9`, 2026-06-02), and the new rules were not added; lint's hint went into the baseline. Item 2: the failure path was written for a key store that recovers by itself, not for a file that can never be read again.

## Technical Context

- The descriptor and the encrypted file share the name `credentials` on purpose, so that the old exclusion keeps matching (CNTR-MODERNIZATION-003, option A).
- WorkManager's entries never travel. **Inferred:** after any move the regular backup is registered only at the next restart or settings change (`…/App.java:373-385`; `…/receiver/BootReceiver.java:31-34`).

## Supporting Documentation

- CNTR-MODERNIZATION-002, CNTR-MODERNIZATION-003; REQ-MODERNIZATION-004; REQ-MODERNIZATION-020, AC-19; DES-MODERNIZATION-004.
- BUG-008 (readable credentials after a key store failure), stories U-040, U-054, U-055, U-070; BUG-040, case h and AC-8; BUG-041 (the pins).

## Implementation Notes
<!-- Added by agents during build -->

## Review Findings
<!-- Summarized from workspace artifacts -->

## Notes

**Seen while reading, not part of either item:** the chosen contact group and calendar are stored as numbers of the old phone's databases (`…/preferences/Preferences.java:126-141`). After any move, by cloud backup or transfer, the same number can mean another group or calendar. Read only.

### Questions for the product owner

- **Q-1:** should a pinned certificate move to a new phone when you transfer directly, or do you want to confirm it again there? The written rule today is to confirm again; this record keeps to it.
- **Q-2:** if the stored password cannot be read any more, may the app discard it when you enter a new one?

### Scope concerns

- **For the owner:** Q-1 and Q-2.
- **For the orchestrator:**
  1. Item 2 goes beyond SR-2: the review calls the file "useless elsewhere"; by the code it also blocks the app.
  2. BUG-040, AC-8, needs a note that the old descriptor alone is not enough. This record does not change BUG-040.
  3. `restore_checkpoints.xml` is touched by both records; one of them must own its exclusion.
  4. The security-crypto library is deprecated, and its replacement waits for the owner (item PO-F). Item 2 changes the same class; plan the order.
  5. The contact group and calendar numbers (above) have no home.

### Where the record could go (proposal, not decided)

- **Item 1:** with the story that takes BUG-040, item 2, because both decide about `restore_checkpoints.xml`; or a small story of its own with item 2.
- **Item 2:** a story of its own. It changes how credentials are stored and needs its own security review.
- Not with story U-073 as written: its AC-22 allows only library lines and one manifest comment, and it leaves the lint baseline alone.
- Not with BUG-032 to BUG-036: they concern scheduling, the account removal's schedule and the restore. One contact point: BUG-033 changes what happens when the account is removed, and item 2 makes that step fail when the file cannot be read.

### Not verified

- Nothing was run: no transfer, no cloud backup, no unreadable file. The crash in item 2 is inferred from an error that nothing in the app's code catches.
- The platform's behaviour on Android 12, 12L, 13 and 15 (levels 31, 32, 33, 35) and on the level after 36; levels 34 and 36 were read.
- What transfer tools of phone makers copy; they may not follow the platform's rules.
- Whether Android restores the app's data before its first start in every case.
- Files that libraries or the web view write themselves.
- Whether the owner has ever used a transfer.

### Addendum of 2026-12-27 (from the close of BUG-048; rulings 258, 260 and 261)

BUG-048 has cured the block after a **passing** failure of the key store: the next start that opens the store lifts it. Item 2 here (a file that can **never** be read again) is as it was. To this record come:

1. **The library's own keys can be written unencrypted (security review S-1; read in the compiled library, not reproduced; the one that weighs most).** If the key store fails at the moment at which the credentials file is first created (`EncryptedPrefsSecretStore.java:115-121`), the library goes on without it and stores its keys readable in the same file. The store then opens at every start and counts as sound. **It needs a criterion of its own:** the app notices this and does not take such a file for an encrypted one.
2. **A readable leftover that stays is not reported, and signing out does not remove it** (S-2; SC-1 of BUG-048). `SecretStore.clear()` throws while such an entry stands in the file, because the library decrypts the name of every entry (read); nothing calls it today, but whoever clears the file for item 2 must remove the readable entries first, or the file itself.
3. **Two narrow cases of an old secret in place of a new one** (S-3): a password typed in the instant of the migration; an old refresh token beside a new sign-in that brought none.
4. **`credentials.xml.bak`,** the copy that Android keeps during a write, is not in the backup exclusions (S-4); `credentials_meta.xml` is not either (harmless: the mark goes at the first start that opens the store).
5. **Untrue texts:** `strings.xml:85` advises to enter the credentials again, which does not lift the block: ending the app and opening it does. Seven log lines of `WorkManagerScheduler.kt` and one of the store say "credentials in plaintext" also after a finished migration. The log line of `CredentialStoreStart.kt:60` is also written when nothing is registered. Comments: `EncryptedPrefsSecretStore.java:28-31`, `:329-331` and the order of its numbered steps; `CredentialMigrationGate.java:32`.
6. **An exception of the migration is kept in the `Future` and never logged** (`App.java:212-227`; code review L-4).
7. **For the product owner:** a notification when backups are blocked (BUG-048, Q-1; recommended, together with item 2).
