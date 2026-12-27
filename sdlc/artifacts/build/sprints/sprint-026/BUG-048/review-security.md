---
artifact_type: review-security
story_id: "BUG-048"
verdict: "PASS"
agent: "Security Reviewer"
timestamp: "2026-12-27T15:50:00Z"
blockers: 0
warnings: 4
---

# Security Review: BUG-048

## Review Summary

Reviewed `git diff f909de9e HEAD -- app` at `9099daef`: six changed and four new files, read as they stand, with every reader and writer of the credentials, the scheduler's checks, the manifest and the backup rules. The files under `app/` in the working tree equal the commit. Nothing was built or run by this review.

**The change makes the credential store safer than it was.** A readable password that an interrupted migration left behind now goes at the next start, a new password is no longer replaced by an old one, and the block ends by itself. I found no path on which the change loses a credential, sends a readable leftover, or puts a secret into a log.

**Four Low findings, none caused by this change.** One of them has no owner today: the encryption library can, in one rare case, write its own keys unencrypted, and the app then counts the store as sound (S-1).

Short names: `Store` = `app/src/main/java/com/zegoggles/smssync/preferences/EncryptedPrefsSecretStore.java`, `Start` = `app/src/main/java/com/zegoggles/smssync/CredentialStoreStart.kt`, `Auth` = `app/src/main/java/com/zegoggles/smssync/preferences/AuthPreferences.java`, `App` = `app/src/main/java/com/zegoggles/smssync/App.java`. *Marker*, *mark* and *old entries* as in the bug record. "The record" is the bug record.

How each statement is known: **read** (in the app's code, by this review), **platform** (read in Android's source, level 36), **library** (read in the compiled `security-crypto` 1.1.0 and `tink-android` 1.8.0), **evidence** (a test or a gate's run, not repeated), **reasoned** (my inference, run by nobody), **general** (general knowledge, not checked).

## Verdict: PASS

No Critical or High finding. Nothing has to change before the device check.

## Findings

### Blockers

None (no Critical, no High).

### Warnings

| Id | Severity | Place | Finding | Since | Hand over to |
|----|----------|-------|---------|-------|--------------|
| S-1 | Low | `Store:115-121`, `:237-259` | If the key store fails at one moment while the credentials file is first created, the library stores its own keys unencrypted beside the encrypted password. The store then opens at every start, so no mark is set and the old entries are removed as if all were well | Before | BUG-042, item 2. **No owner today** |
| S-2 | Low | `Store:292-306`, `:172-174`; `Auth:178-194` | An old entry that stays is never reported, and removing the account does not remove it | Before | BUG-042 |
| S-3 | Low | `Store:268-272`; `Auth:165-176` | Two narrow cases are left in which an old secret stands in place of a new one | Before; both smaller now | BUG-042 |
| S-4 | Low | `app/src/main/res/xml/backup_descriptor.xml:4` | The backup rule names `credentials.xml` only. The copy that Android keeps during a write, `credentials.xml.bak`, is not left out | Before | BUG-042, item 1 |

**S-1 in detail: the store opens, but its keys can lie open.**

- *The mechanism (library).* At the first creation of the file, Tink asks the key store for the master key once more. If that call fails with a security or provider error (`readOrGenerateNewMasterKey`), it returns "no key" instead of an error, and `generateKeysetAndWriteToPrefs` then writes the key set with `CleartextKeysetHandle`. At later starts the key set cannot be decrypted, the library reads it as unencrypted, succeeds, and logs a warning at most.
- *Scenario.* The first start that migrates; `MasterKey.build()` succeeds, and the next call to the key store fails once. The password is then encrypted with a key that stands in the same file. Whoever has the file has the password.
- *What the mark does.* Nothing: it asks whether the store opens, not whether its keys are protected.
- *How likely.* One failure between two calls, in one start in the app's life. No case is known. The file is private, as before.
- *Why it has no owner.* The record names it as its SC-3 ("not examined further; not part of this record"). Ruling 258 (5) sends "SC-3" to BUG-038, but that is the **plan's** SC-3, the test double. The two lists use the same numbers for different things.
- *Expected change.* In BUG-042, item 2, which rewrites the opening: after opening, check that neither key set can be read as unencrypted. If one can, treat the store as not opened. Test it with a file that holds such a key set. If the library is replaced first, state the point as a requirement for the new one.
- Classification: defer-justified — it depends on how the library behaves at run time, is older than this change, and belongs to the item that reworks the opening.

**S-2 in detail: a leftover that stays is silent, and signing out does not take it.**

- *Settled and not questioned:* such an entry stays, because it can be the only copy (ruling 256).
- *Silent.* `Store:301-305` writes a line if something was removed. If something was kept, no line, no screen and no count says so.
- *Signing out.* `clearOauth2Data()` removes the encrypted tokens and the user name (`Auth:182-188`). A readable old token of the same name stays, and beside the marker it stays for good, because the store no longer holds a value for it. Without the marker, the next start even moves it back into the store; it is not used there, because the user name is gone (`Auth:160-163`). The app does not withdraw the token at Google either; it only clears the phone's own cache.
- *Why "the only copy" does not apply here:* the owner has just asked for the secret to go.
- *Not handed over so far.* The record's SC-1 describes the sign-out and names the alternative. Ruling 258 (5) sends the **plan's** SC-1, the text on the screen, to BUG-042.
- *Expected change.* `remove(name)` also removes the readable entry of that name, in the same commit. And one line with the count of the entries that were kept, without names or values.
- Classification: defer-justified — it changes behaviour that was ruled on, and needs a test.

**S-3 in detail: an old secret in place of a new one.**

- *(a) A password typed at the wrong moment.* The migration asks whether the store holds a password (`:268`) and commits four lines later (`:272`). A password saved on the main thread in between is overwritten by the old one, and the login then fails until it is typed again. Before the change this could happen from the first line of the migration on, and also hours before it; now it is the time of a few calls, in a start that migrates. The app has several store objects (`Auth:133-135`), so a lock on the object would not help. *Expected:* one lock for the class around the question and the commit, and in `put` and `remove`.
- *(b) An old refresh token beside a new sign-in.* Known: the depth check's C-3, already on its way to BUG-042. A sign-in from the phone's account list stores no refresh token (`AccountManagerAuthActivity.java:165`), which counts as "not held". A migration that comes later adds the old one. What I add is the consequence: `TokenRefresher` then renews with the old token and stores the result under the new user name. If the accounts differ, the server refuses the login. The token goes to Google only, so nobody else learns it (reasoned).
- Classification: defer-justified — both need a test with two threads or two sign-ins, and are older than this change.

**S-4 in detail: the copy during a write.**

- *The mechanism (platform).* At each write Android renames `credentials.xml` to `credentials.xml.bak`, writes the new file and deletes the copy (`SharedPreferencesImpl.writeToFile`). If the process ends in between, the copy stays until the app next reads the file. The backup rules match exact paths. For databases Android adds the names of the side files; for preferences it adds only `.xml` (`FullBackup.java:752-780`).
- *Scenario.* The process ends during the commit at `Store:272`, `:279` or `:302`, and a cloud backup runs before the next start. The copy then holds the readable password and is uploaded to the owner's own backup.
- *This change* adds one such write, at `:302`, once per phone at most, and takes away the lasting leftovers. On balance the exposure falls.
- *Expected change.* `credentials.xml.bak` beside `credentials.xml` in all three rule sets that BUG-042 writes, and in its test.
- Classification: defer-justified — backup rules are BUG-042's subject, and its criteria have to name the file.

### Notes (no action asked for this item)

| Id | Note |
|----|------|
| N-1 | `Store:302-304`: the line "removed n readable credential entries" is written also if the commit failed, for instance on a full disk. The entries are then still on the disk, and the next start repeats it. No loss; the log is wrong for one start. BUG-042 opens this method again |
| N-2 | Versions before January 2018 kept two more secrets in the same file, `oauth_token` and `oauth_token_secret` (git history, `7bff266c`). No code removes them. This matters only if the app's data are that old; that sign-in no longer works at Google (general) |
| N-3 | "The store opens" does not mean "the password can be read". If one value is damaged, the mark goes, backups are registered, and each logs in with an empty password until the owner types it again (`Auth:281-290`, `:346-348`). No secret is sent. That is the contract's choice, and it was so before for a phone without a mark |
| N-4 | On a new phone with a restored mark, the first start that opens the store removes it and registers automatic backups if the restored settings ask for them. No password is there yet, so nothing can be uploaded |
| N-5 | BUG-041, item 2 (an unusable address puts the whole connection string, password included, into the log) is not made easier to reach. The old protocol names that would trigger it are corrected at every start, also at one that cannot open the store (`Auth:365-394`) |

## The Questions

### 1. Can the change lose, damage or expose a credential, or accept an old one for a new one?

**Lose or damage: no.**

- An old entry goes only if `get()` returned a value for its name. That means the value was found and decrypted, not merely present (`Store:296`; library). A missing value, a stored "none" and a damaged value all count as "not held", and the old entry stays.
- Without the marker, all three old entries go, but only after the commit that holds each value (`:268-279`). Before the change the same lines overwrote the store.
- The readable and the encrypted view are the same object in memory and one file on the disk, so there is no state in which one was written and the other lost (platform; library).
- The encryption keys are held in memory after the opening. A short failure of the key store after that cannot make a good value look missing (library).

**Expose: no.** No new place reads, copies or writes a readable value.

**Old for new:** only the two cases of S-3. If both values exist, the store's wins, and nothing in `app/src/main` writes the old entries any more (searched).

### 2. Can lifting the mark send a credential from an unencrypted source, or weaken the gate?

**No.** Every login reads through `secretStore.get()` (`Auth:145-158`, `:313-316`), and that reads encrypted names only. The class with a readable file, `PlaintextSharedPrefsSecretStore`, is created nowhere. A leftover that stays is never used for a login.

- **The mark goes only after a successful opening** (`Store:257-259`, `:282`). If anything throws before that, it stays. The gate therefore stays closed in case of doubt, except in the case of S-1.
- **A worker that starts at the same moment** still waits for the migration's end before it reads a password; the signal is given after `Start.run()` has returned (`App:215-226`). The limit of ten seconds is as before, and after it the read still goes to the encrypted store only.
- **TLS checks** are not touched.

**Another app** cannot set or remove the mark: the file is private, and no exported screen, receiver or service writes to it. Another app can cause a start of the process, but a start sets the mark only if the key store fails. Before the change one such failure blocked the app for good; now it lasts until the next good start.

**A restored `credentials_meta`** cannot do lasting harm in either direction. A restored mark goes at the first start that opens the store. A restored "no mark" is overwritten at the first start that cannot. Android's backup copies this file (known, BUG-042).

### 3. Do new log lines or test files hold a secret, an account or a value?

**No.** The change adds three lines: a count (`Store:303`) and two fixed texts (`Store:312`, `Start:60`). The existing warning in `get()` can now appear up to three times per start; it names the key and the class of the exception. The warning at a failed opening prints the text of the app's own wrapper exception, which is fixed. The tests use words such as "old password" and invented names.

### 4. Order and durability if the process ends at any point

Each commit writes the whole file, waits for the disk, and keeps the former version until the new one is complete (platform). So after an end there is always the state before or after a commit, never one in between.

| The process ends | On the disk | The next start that opens the store |
|---|---|---|
| Before or during the store's commit (`:272`) | Old entries, no marker | Migrates again |
| After it, before or during the removal (`:279`) | Encrypted values, marker, old entries | **Removes the old entries (new)** |
| After the removal, before the mark goes | Encrypted values, marker, mark | **Removes the mark and registers the backups (new)** |
| Before or during the tidying up (`:302`) | As it was before | Tidies up again |
| After the mark has gone, before the step on the main thread | All credentials in order, no mark | Nothing: backups can stay unregistered (known limit, BUG-043) |

**In no row is a credential missing.** The answers of the commits are not looked at (the record's SC-2). I followed a failed first commit with a good second one, and the reverse: because both write the same whole file, the disk holds either the old entries or the encrypted ones.

### 5. The evidence and test files

**No real credential and no personal data.** `scan.py` over all files changed since `f909de9e` reports two: `App.java` (the author line) and `Auth` (example addresses in comments). Both stood there before, and the diff does not touch those lines. My own search for mail addresses and user folders in the evidence folder and the three test files found nothing. The tool `bug048.py` reads and writes only below the folder it is given and opens no network connection.

### 6. What is left of the original finding SR-1?

**The finding is cured for the case it described:** the process ends between the two writes, and the next start removes the readable password. A readable secret stays on the phone in these cases only:

| # | Case | How long | How the owner gets rid of it |
|---|------|----------|------------------------------|
| a | Between the interruption and the next start that opens the store | Until that start | Open the app |
| b | The store never opens again (key lost) | For good; the app shows the encryption error | Clear the app's data. By the code, typing the password again fails in this state (BUG-042) |
| c | Marker there, but the store has no value for the name or cannot decrypt it. For the **password** this needs a damaged value | For good, without a sign | Type the password again in the server settings, then end the app and open it. The store now holds one, so the old entry goes |
| d | The same for the **tokens**: an interrupted migration, then a sign-out, or a sign-in from the phone's account list, before a good start has tidied up | For good, without a sign | Sign in through the browser, then end the app and open it. This works only if Google hands out a new refresh token. Otherwise clear the app's data |

- **Cases c and d have become rarer.** An interrupted migration has always written all three values to the store. Installing this version starts the app, and that start removes what the store holds. For a leftover to stay, the store must have lost the value *before* that start.
- **Clearing the app's data always works.** It costs the settings and the positions of the last backup, so all messages are uploaded again.
- **The surest remedy does not depend on the phone:** withdraw the app password, or the app's access, in the mail account and make a new one. That also covers copies this change cannot reach: an earlier transfer to another phone (BUG-042), and remains in the phone's memory after a file was replaced (general).
- **The owner cannot see cases c and d in the app** (S-2). On a debug build the count of the three names can be read, as in the plan's device check, step 1.

### Security Checklist

- [x] No hardcoded credentials or secrets
- [x] Input validation (no new input from outside)
- [x] Path traversal prevention (file names are constants; the evidence tool takes its paths from its caller)
- [x] Output encoding prevents injection (no command, address or query text changed)
- [x] Authentication tokens handled securely (S-2 and S-3 are older)
- [x] Authorization checks on protected resources (all refusals of the mark stand; exported components unchanged)
- [x] Sensitive data encrypted at rest and in transit (better than before; S-1 and S-4 are older)
- [x] Error messages do not leak internal details
- [x] Dependencies: none changed; known vulnerabilities were not looked up, as ordered

**Security requirement REQ-MODERNIZATION-004:** conditions 2, 3 and 6 are met better than before, condition 3 with its dated exception (ruling 256). Condition 1 holds but for S-1, condition 4 but for S-4 and BUG-042. Condition 5: no signature changed. No condition is newly violated.

### Runtime Claims Verified

- [x] `## Runtime Claims` inventory read: four claims.
- [x] Every declared claim and every security-relevant runtime criterion has a probe with raw output, or a stated escape hatch.
- [x] The designs are adequate. Claim 1: the four orders are forced on the one thread they share in the app. Claim 2: the real `App.onCreate` with its real executor. Claim 3: it kills no process and says so. That is enough for the claim as worded, because it is about what the **next start** does with a state, and the state it sets up is one of the whole-file states of question 4. Each probe was seen failing (`I1-red.txt`, `F-19.txt`, `F-26.txt`, `mutation-log.md`).
- [x] The escape hatch of claim 4 is specific: no `AndroidKeyStore` in the unit tests, and no permitted way to cause a failed opening on the device. It names the narrower probe that was made.
- [x] Completeness audited against AC-1 to AC-9: no gap. The log does not claim that a half-written file is harmless; question 4 answers that by reading.
- [x] No probe wrote into the sibling plugin repository: the tool and its calls name this repository only.
- [x] **UNVERIFIED (escape-hatch) claims:** claim 4, that after a failed opening of the **real** key store the next good start lifts the block.

The cure is shown with a double. The depth check ran the tidying up with the real encryption library, but without the phone's key store.

## What Was Not Examined

- **Nothing was run:** no build, test, device or network. Test results are the developer's and the gates' evidence.
- **The phone's key store:** how it fails, and how often. S-1 is read in compiled code and was not reproduced.
- **Android levels other than 36** for the writing of files and the backup rules. That a backup can run while the `.bak` file is there is reasoned.
- **Known vulnerabilities** of the libraries.
- **The plan** was read in sections 2 (part), 8, 9 and 11; its texts were not compared with the diff, which the code review did. Of the thirty fault files I read F-5 and F-19 and the summary table.
- **Whether the owner's phone** holds a mark or an old entry.
- **The browser sign-in** (BUG-044) and what Google hands out at a new sign-in.

## Phase Completion Report
---
story_id: "BUG-048"
phase: "security-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-026/BUG-048/review-security.md"
story_status: "in-progress"
current_build_phase: "review"
blockers: 0
warnings: 4
errors: []
notes: "Critical 0, High 0, Medium 0, Low 4, five notes; none of the four was caused by this change. S-1: at the first creation of the file one failure of the key store makes the library write its keys unencrypted, and the store then counts as sound; this is the bug record's SC-3 and has no owner, because ruling 258 (5) refers to the plan's SC-3. S-2: a readable entry that stays is not reported, and signing out does not remove it. S-3: two narrow cases of an old secret in place of a new one. S-4: the backup rule does not name credentials.xml.bak. All four to BUG-042. Claim 4 (the real key store) is UNVERIFIED. No change needed before the device check."
---
