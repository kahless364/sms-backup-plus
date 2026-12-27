---
type: bug
status: done
sprint: '026'
artifact_type: bug
severity: high
priority: high
complexity: medium
parallel_eligible: true
iteration: 1
requirements:
  - REQ-MODERNIZATION-004
design_docs:
  - DES-MODERNIZATION-004
integration_contracts:
  - CNTR-MODERNIZATION-003
  - CNTR-MODERNIZATION-004
dependencies: []
related_items:
  - U-087
  - BUG-042
  - BUG-008
  - U-040
  - U-054
  - BUG-032
  - BUG-043
  - U-089
  - U-092
platforms: []
tags: []
id: BUG-048
title: One failed opening of the credential store blocks manual, incoming and broadcast backups and every restore for good; a password left readable by an interrupted migration is never removed
domain: build
origin: code-review
updated_at: '2026-12-27T15:44:36.118Z'
resolution: done
updated_date: 2026-12-27
---

# BUG-048: One Failed Opening of the Credential Store Blocks Backups and Restores for Good; a Password Left Readable by an Interrupted Migration Is Never Removed

**How to read this record.** *Read*: read in the code or a library at `19531d7c`. *Run*: executed. *Assumed*: neither. **Nothing here was run.** `…` stands for `app/src/main/java/com/zegoggles/smssync`; "the class" is `…/preferences/EncryptedPrefsSecretStore.java`.

**Words.** *Store*: the encrypted credential store. *Opening*: `getEncrypted()`, which needs the phone's key store. *Marker*: "migration complete", inside the store. *Mark*: the flag "encryption failed" (`__secretstore_encryption_degraded__`) in the file `credentials_meta`. *Old entries*: the readable `login_password`, `oauth2_token`, `oauth2_refresh_token` of a build before the store. *Regular backup* and *trigger*: the lasting entries `REGULAR` and `CONTENT_TRIGGER`.

## Description

One cause, two effects. At every start of the app a background thread runs `migrateFromPlaintext()`. **When it finds the marker it returns at once (`:229-231`, `:267-269`), before anything is tidied up.**

1. **The mark stays for good (the serious one).** If the store cannot be opened at a start, the class sets the mark (`:253-263`), also when the migration was finished long ago. The next start opens the store, finds the marker and returns before the line that takes the mark away (`:290`). No later start does better. The mark refuses manual backups, incoming backups, backups asked for by another app, and restores.
2. **Old entries stay for good (the original finding, SR-1 of story U-087).** The migration writes the encrypted values and the marker, then removes the old entries. If the process ends between the two writes, the next start finds the marker and returns. The password or tokens stay readable in the app's private file.

### What the mark stops, and what it does not (read)

| Path | With the mark |
|------|---------------|
| "Backup", "Skip", "Restore" on the screen | Refused, with "Encryption error — backup paused" (`…/activity/MainViewModel.kt:132`, `:168`) |
| A new message (incoming backup) | Refused, log line only (`…/scheduler/WorkManagerScheduler.kt:144`) |
| A backup asked for by another app | Refused, log line only (`:395`) |
| Registering the regular backup or the trigger (settings change, app update, restart) | Refused (`:187`, `:213`, `:265`, `:337`) |
| **A regular backup that is already registered** | **Runs, and succeeds if the store opens again:** the worker does not ask for the mark (BUG-032, item 3) |

So "all backups are blocked" is not exact: the regular backup goes on, **until the next change of a schedule setting or the next app update.** Both cancel the two entries first and are then refused the new ones (`…/App.java`, `rescheduleJobs()`; BUG-043, row g). From then on nothing backs up. With the regular schedule "Never" that is so from the first day.

### Can the mark go away in another way? No (read)

Only `migrateFromPlaintext()` writes the mark (search over `app/src/main`), and only `App.onCreate` leads to it (`App.java:200-218`), once per process, on its own thread.

- Entering the password or signing in again stores the value and leaves the mark. **The screen promises the opposite:** "Backup and restore are blocked until credentials are re-entered" (`values/strings.xml:85`).
- Reset, account removal, restart and app update leave it. Clearing the app's data removes it, together with the settings and the positions of the last backup.

### The cases

| | State at a start | Today | Wanted |
|---|---|---|---|
| A | Marker there, mark set by an earlier failed opening; the store opens | **The mark stays for good** | The mark goes; automatic backups are registered again (AC-1 to AC-3) |
| B | No marker, mark set; the store opens | Values move, mark goes. But **a password entered in the meantime is replaced by the old one** (`:275-277` write without looking) | As today, but what the store already holds wins (AC-4) |
| C | Marker there, old entries left | They stay for good | Removed, if the store holds a value for them (AC-6, AC-7) |
| D | The store cannot be opened, at this and every later start (key lost, file from another phone) | Mark stays, nothing removed or read | The same (AC-5). The way out is BUG-042, item 2 |
| E | Marker there, store opens, one value cannot be decrypted | `get` answers "none" | The same; the mark goes, an old entry of that name stays |
| F | A new phone set up from a cloud backup: the mark is copied, the credentials file is not | No marker: like B, the mark goes | The same |
| G | Marker there, no mark, no old entries (the normal case) | Nothing is written | The same (AC-8) |

**Does a failed opening do lasting harm to the file?** No, as read in `tink-android` 1.8.0: existing key sets are only read, and an error is passed on. So case A is real if the key store fails for a moment. How often that happens is not known.

**Later openings in the same process** (read): a failure is not remembered; each `AuthPreferences` has its own store object, and each use tries again. The credentials can be usable seconds after the start while the mark refuses every backup.

## Severity

**High; before: low.** One short failure stops the app's main function without an end, the advice on the screen does not help, and the only cure costs the settings and a second upload of all messages. Automatic backups can stop without a sign. Not critical: no message or password is lost, and it has never been seen. **Priority high:** the product owner made it the first item of sprint 026 (2026-12-27). It must also come before BUG-032, item 3, which would make the mark stop the regular backup too. Effect 2 alone would still be low: a window of milliseconds in one start, in a private file.

## Steps to Reproduce

Not run; to be shown by tests, with a store whose `getEncrypted()` the test controls.

1. **Effect 1.** Migrate. New object whose opening throws: `migrateFromPlaintext()`. New object whose opening works: `migrateFromPlaintext()`. `isEncryptionDegraded()` is still true.
2. **Effect 2.** A store with marker and password, and an old file that still holds `login_password`: `migrateFromPlaintext()`. The old entry is still there.
3. **Case B.** Old password "old", no marker, the store already holds "new": `migrateFromPlaintext()`. The store now holds "old".

## Expected Behavior

As the column "Wanted". In no case does the app read or write a credential in readable form to get a backup going, and in no case does it clear or replace the encrypted file by itself.

**In the same process** the mark stays, even if the store opens there later; it goes at the next start (WA-1).

## Acceptance Criteria

**Terms.** *Start* = what `App.onCreate` starts for the migration, run to its end, with what it hands to the main thread. **Red** = fails at `19531d7c`; **guard** = holds today and must hold. Labels are derived, not run. All are unit tests; the orders are forced, not timed.

- [ ] AC-1 (the mark goes; **red**): Given the marker and the mark, when a start opens the store, then `isEncryptionDegraded()` is false afterwards, also for a new object, and `scheduleManual`, `scheduleIncoming`, `scheduleImmediate` and `scheduleRestore` enqueue again. This holds for **both** early returns (`:229` and `:267`), or the first one is removed.
- [ ] AC-2 (automatic backups come back): Given a start at which the mark was set before and is gone after the migration:
  - (a) (**red**) auto backup on, neither entry registered: afterwards the regular backup and the trigger are registered.
  - (b) (**red**) the same start is the one after an app update, whose settings event cancels both entries: afterwards both are registered, whether the event is handled before the mark goes, or after.
  - (c) (**guard**) a regular backup that is still registered keeps its id, and nothing is cancelled by the recovery itself.
  - (d) (**guard**) auto backup off: nothing is registered. Regular schedule "Never": no regular backup. Incoming schedule "Never": no trigger.
  - (e) (**guard**) a start at which the mark was not set, or is still set at the end, makes no call to the scheduler.
- [ ] AC-3 (the screen; **red**): Given the main screen was opened during such a start and shows the encryption error, when the mark has gone, then the state no longer carries `EncryptionDegradedException`. Another state (a running backup, another error) is not replaced. If the mark stays, the error stays.
- [ ] AC-4 (failed before the migration): Given no marker, the mark, and old entries, when a start opens the store, then
  - (a) (**guard**) the store holds the values and the marker, the old entries and the mark are gone;
  - (b) (**red**) a value the store already holds is kept, and the old entry of that name is removed.
- [ ] AC-5 (lasting failure; **guard**): Given an opening that fails at three starts in a row, with and without old entries, then the mark is set after each; the credentials file is unchanged, entry by entry; `get("login_password")` is null although an old entry exists; `put` throws and writes no readable entry; the scheduler refuses as today.
- [ ] AC-6 (old entries are removed; **red**): Given the marker and old entries for which the store returns a value, when a start opens the store, then these old entries are gone and the store's values and marker are unchanged. If the two values differ, **the store's wins:** no code has written the old entries since the store came, so the store's value is never the older one. One test uses a double that keeps old and encrypted entries **in one file under different names**, as the library does.
- [ ] AC-7 (nothing is lost; **guard**, tested against fault F-5): Given the marker and three old entries, of which the store holds one, lacks one and fails to decrypt one, then only the first is removed, no exception leaves the method, and the mark goes.
- [ ] AC-8 (no needless write): A start in case G writes to neither file (**guard**). A failed opening while the mark is already set does not write it again (**red**).
- [ ] AC-9 (order and existing tests; **guard**): An old entry is removed only after the store's commit has returned. The tests of `EncryptedPrefsSecretStoreDegradedTest`, `EncryptionDegradedGateTest`, `AuthPreferencesTest`, `CredentialMigrationGateTest` and the scheduler pass unedited. The gate passes; no coverage floor is lowered. `@Test` count at `19531d7c`: 1225; the new count is recorded.
- [ ] AC-10 (log): One line when the mark goes and one when old entries are removed. New lines name no value, account or exception text.

**Faults the tests must catch** (each put in alone, then taken out; recorded):

| Fault | Caught by |
|---|---|
| F-1: the mark is taken away only at the second early return | AC-1 |
| F-2: the mark is taken away before the opening, or after a failed one | AC-5 |
| F-3: the registration is left out; F-4: it goes through `cancelAll()` | AC-2 (a), (b); (c) |
| F-5: old entries are removed without asking the store | AC-7 |
| F-6: the migration overwrites what the store holds | AC-4 (b) |
| F-7: the mark is written at every start | AC-8 |
| F-8: the encryption error is taken off the screen while the mark stays | AC-3 |

### Integration Criteria

- [ ] IC-1: A change record for CNTR-MODERNIZATION-003 is approved **before** the code (see "Contract").
- [ ] IC-2: A test goes through the entry point that `App.onCreate` calls, and a check shows that `App.onCreate` calls it.
- [ ] IC-3: File name and key of the mark, and the marker, are unchanged, so that marks already on a phone are found.
- [ ] IC-4: The recovery does not send the settings event. CNTR-MODERNIZATION-004, Rule 4b, stays true: "Starting the process or opening the main screen does not emit the event."

## A Block That Already Exists on a Phone

The update lifts it without any action or password, if the store can be opened. Installing it starts the app (`…/receiver/PackageReplacedReceiver.java`); that start takes the mark away.

**The trap:** the same start handles the settings event of the update, which cancels the regular backup and the trigger and asks for new ones. It runs beside the migration, so it can still see the mark and be refused. **Without AC-2 (b) the update that lifts the block could end the last automatic backup.** Messages that arrived during the block are not lost: the position of the last backup has not moved. A regular backup registered anew runs at once and takes them. With "Never", the next message, a tap, or story U-092 does.

If the store still cannot be opened, the mark stays, rightly.

## Contract

A change record comes first. Sentences of `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-003-secret-store.md` that become untrue:

| Line | Sentence | Why |
|---|---|---|
| 71 | "no-op once MIGRATION_COMPLETE marker is set" | A start with the marker may take the mark away and remove old entries |
| 156-157 | "If the marker is present, the routine is a no-op (return immediately)." | The same. It already contradicts 172-173 |
| 162; 226 | "if marker present → return;" and the example's first line | The same |
| 163; 231-234 | "`put` each present secret as ciphertext" and the example | Not if the store already holds one (AC-4 b) |
| 166-167 | "the three key strings MUST NOT be readable as plaintext from any backing file" | An old entry the store does not hold stays (AC-7) |
| 172-173; 247 | "an opportunistic clear removes any residue" | Only what the store holds (AC-7) |

**Already untrue or missing today;** the same change record should settle them:

- 167-168 and 247, "the encrypted store overwrites in place": the library encrypts the names too (read), so old entries stay beside the new ones until they are removed. DES-MODERNIZATION-004, lines 269 and 277, says the same.
- **The contract does not mention the mark at all,** nor `isEncryptionDegraded()`: when it is set, when it goes, what it refuses.
- 194-196, "the only consequence is a one-time re-auth": not after a lost key (BUG-042, item 2). Leave it to that record.

DES-MODERNIZATION-004, line 231, needs a dated note. No sentence found in CNTR-MODERNIZATION-004 becomes untrue; its caller note (line 56) already names `App` for both registrations.

## Suggested Approach

1. **In the class:** one tidy-up for both early returns. Old entries: for each of the three names that is present, ask the store for its value; if there is one, remove the old entry; one commit for all. Then take the mark away if it is set. In the migration itself, skip a name the store already holds. Set the mark only if it is not set.
2. **At the start:** read the mark before and after the migration. If it was set and is gone, post **one step to the main thread**: with auto backup on, `scheduleRegular()` and, with an incoming delay above 0, `scheduleContentTrigger()`, without `cancelAll()`; and replace the encryption error on the screen if it is the current state. The settings event and the screen's check also run on the main thread, so each of them runs wholly before or wholly after this step, and no order is left in which the old mark wins.
3. Put step 2 in a small class, so that a test can reach it.
4. Correct the comments that become untrue: the class (`:58-66`, `:199-200`, `:299-307`; `:326-328` is untrue today, BUG-042), `SecretStore.java:52-66`, `App.java` at the migration.

A note for the tests: a double that overrides `getEncrypted()` never reaches the first early return, because the private field stays empty.

## Affected Code

- `…/preferences/EncryptedPrefsSecretStore.java`, `…/App.java`, a new small class for the start; comments in `…/preferences/SecretStore.java`
- `app/src/test/java/com/zegoggles/smssync/preferences/EncryptedPrefsSecretStoreDegradedTest.java` (new tests beside the existing ones); tests for the new class

## Impact Analysis

- **Who is affected:** any phone on which the opening failed at one start since story U-054 made the mark refuse backups. Its owner sees "Encryption error — backup paused" at each opening of the app. Whether the owner's phones are in this state is not known.
- **Exposure by effect 2:** a readable mail password or tokens in the app's private file. Other apps cannot read it; a transfer to a new phone can copy it (BUG-042). On the virtual device the three names occurred 0 times on 2026-12-24 (run then, counts only).
- **Risk of the change:** removing an old entry the store does not hold (AC-7); taking the mark away while credentials are still only readable ones (AC-5).

## Existing Behavior to Preserve

- The order of the migration and its synchronous commit; a retry at each start after a failure; the mark after a failed opening, also when the migration is complete.
- All refusals of story U-054. No key-store work on the main thread at a start (story U-035).
- A process that ends between the mark's removal and the step on the main thread leaves the registrations missing, as in BUG-043, row g. The window is milliseconds; accepted.

## Verification Steps

1. The tests, each red one first seen failing; the table of faults.
2. `./gradlew :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification`.
3. **Device (`Pixel_9_Pro`): the cure itself cannot be shown there.** A failed opening, a mark or an old entry would have to be written into the app's data or forced through the key store, and neither is allowed. What can be shown, by reading only, is that a healthy app is unharmed:
   - after the update: mark not set, three names 0 times (counts only), regular backup and trigger registered;
   - after two further cold starts: modification times of `credentials.xml` and `credentials_meta.xml` unchanged;
   - the main screen shows no encryption error.

   The record of the build says that the cure rests on tests with a double, not on the real key store.

## Open Question for the Owner

**Q-1: Should a notification tell you when backups are blocked because the credential store cannot be opened?**

- After this fix only a *lasting* failure still blocks. The app's screen says so, but only when you open it.
- The notification of story U-089 covers it in part (read). Refused backups are not counted. A regular backup that is still registered runs, fails at the login and is counted, so the notification comes after about a day. After a settings change or an app update no entry is left, and nothing tells you.
- **Recommendation: yes, one notification, but together with BUG-042, item 2.** Today it could not say what helps: by the code, entering the password again fails in that state.
- **Working assumption:** this record builds no notification.

## Working Assumptions and Scope Concerns

- **WA-1: the mark does not go inside the same process.** A successful later opening happens in a getter or while a password is stored, often on the main thread, and the registrations of AC-2 would be needed there too. The next start does it in one place, off the main thread. Cost: until the process ends, backups stay refused, also after the password was entered again as the screen advises. *Alternative:* a stored password also ends the block.
- **SC-1:** After an interrupted migration *and* a later sign-out, the store lacks the tokens, so AC-7 keeps their old entries readable. Two rare events together; to copy them back would undo the sign-out. *Alternative:* `remove()` also removes the old entry of that name.
- **SC-2:** The migration does not look at the answer of its commit (`:279`), against the contract's lines 199-200. No loss follows, as read in Android's `SharedPreferencesImpl` (level 36): both writes go to one file, and the second writes the whole content. Left as it is.
- **SC-3:** By the order of calls in `tink-android` 1.8.0, a **new** credentials file whose key store fails at the wrong moment could get its key set unencrypted. Not examined further; not part of this record.

**Out of scope:** the way out of a lasting failure and the exclusions (BUG-042); the mark at the start of a worker (BUG-032, item 3); missing registrations for other reasons (BUG-043); waiting messages at a start (U-092).

## Root Cause Analysis

The check for the marker was put in front of everything, tidying up included. The contract's table of crash points foresaw the old entries; the code did not carry it over. Story U-040 then added the mark for the time *before* the migration (its tests cover only that), but set it at every failed opening. Story U-054 made it refuse backups, which turned a wrong flag into a block.

## Supporting Documentation

- `sdlc/artifacts/build/sprints/sprint-025/U-087/review-security.md` (SR-1) and `qa-results.md` beside it; decision appendix, Records 76 and 110
- CNTR-MODERNIZATION-003; DES-MODERNIZATION-004; REQ-MODERNIZATION-004; BUG-008, U-040, U-054; BUG-042, BUG-043

## Implementation Notes
<!-- Added by agents during build -->

**Orchestrator note, 2026-12-27 (rulings 254 and 256; CR-028).**

- **CR-028 is `implemented`:** CNTR-MODERNIZATION-003 and DES-MODERNIZATION-004 already state what this record's code will do, with a note of open code. IC-1 is met. The line numbers in "Contract" above are those before CR-028.
- **AC-2 (c):** its test uses a regular schedule above 0. With "Never", `scheduleRegular()` cancels a leftover `REGULAR` entry by Rule 4a of CNTR-MODERNIZATION-004, and that is right.
- **SC-1:** a readable old entry whose secret the store does not hold stays, because it can be the only copy; REQ-MODERNIZATION-004 has a dated note.
- **At the close:** the close-out edits of CR-028; the last note of CNTR-MODERNIZATION-003 ("still `draft`"); one clause in CNTR-MODERNIZATION-006 (the view model and the app's start publish or replace the encryption error).
- **Q-1 (a notification that backups are blocked)** is not built here; it is named to the product owner at the close.

**Ruling 258 (orchestrator), 2026-12-27, after the plan gates (plan review PASS; contract verification FAIL on a contract sentence; expert depth FAIL on M-1).**

1. **M-1 is right** (checked at `StatusPreference.java:236`): the step publishes the idle state with the type `MANUAL`, because the status row drops every state of a background type but an error, and `BackupState()` is of type `UNKNOWN`. The filter of the row stays. AC-3 is tested on the real row.
2. **Taken into the plan:** depth check S-1, S-2, C-1 (its test), C-4 (the figure); plan review S-1 (the same as the depth check's S-1 for the tokens), C-1, C-2, C-3; contract verification C-2, C-3. All faults run again.
3. **Not tested, accepted:** X5 (`apply()` in place of `commit()`; one repetition at the next start at most) and X8 (the gate signalled before the start) unless one assertion does it without a sleep.
4. **B-1 and the Shoulds of the contract verification** go into CR-029, before the code.
5. **Scope concerns:** SC-1 and SC-2 to BUG-042; SC-3 to BUG-038, and the contract says that the double is not bound (CR-029). Depth check C-3 (a sign-in without a refresh token counts as "not held") to BUG-042 as an addendum at the close.

**Ruling 260 (orchestrator), 2026-12-27, after the second round of the plan gates (all PASS; plan blob `c59398e3…`).** The plan is built as it stands.

1. Contract verification S-6 and S-7: into the correction by hand of CNTR-MODERNIZATION-006 at the close (after CR-029's `close` and `closed`). C-4 (`clear()` throws beside a readable old entry): to BUG-042 at the close.
2. Contract verification C-6 (the status row has no key, so its saved picture is never kept, and a text about a missing permission is lost at every rotation already today): R7 is no new risk. No code or test depends on it; it goes to the list of small points at the close.
3. Depth check C-5 (the assertion on the gate goes blind if the log text is reworded; one control line cures it): to BUG-038 at the close, so that the text the gates have read is the text that is built.

**Ruling 261 (orchestrator), 2026-12-27, after the code review (PASS, 5 Low), the security review (PASS, 4 Low, all older than this change) and the device step (PASS).**

1. No code changes now. Code review L-1 (a log line that is also written when nothing is registered), L-2, L-3 and L-5 (comments) and L-4 (an exception of the migration is not logged) go to BUG-042, which will change the same files.
2. Security review S-1 to S-4 go to BUG-042 at the close. **Corrects ruling 258 (5):** "SC-1 to SC-3" there are the plan's numbers. This record's own SC-1 (signing out leaves a readable entry) and SC-3 (the library can write its own keys unencrypted when the credentials file is first created) had no owner by that; both go to BUG-042.
3. The cure rests on tests with a double. No failed opening of the real key store has been seen or made.

**Orchestrator, closing note, 2026-12-27.** Built (`c76e4d18`, `2934a847`, `9099daef`), reviewed (code: PASS, five Low; security: PASS, four Low, all older), checked on the virtual device with Android 16 and validated (QA: PASS, 14 of 14 criteria; 1254 tests, 0 failures, 2 skipped; 30 of 30 faults caught). The close-out of CR-029 is applied; no note of open code is left. **Not shown by anybody:** the cure with the real key store; the tests use a double of the opening.

## Review Findings
<!-- Summarized from workspace artifacts -->

- **Plan gates** (`BUG-048/plan-review.md`, `contract-verification.md`, `expert-depth-check.md`): two FAILs at the first round (one untrue contract sentence of CR-028; the encryption error would have stayed on the screen), PASS at the second (rulings 258 to 260). The depth check ran 1000 starts in random order: the automatic backups were registered after each.
- **Build** (`BUG-048/implementation-log.md`): 32 Gradle runs, none repeated; 19 of 29 new tests red before the change; 1254 tests, 0 failures, 2 skipped; all coverage floors held; lint green.
- **Code review:** L-1 to L-5 to BUG-042 (ruling 261). **Security review:** S-1 to S-4 to BUG-042; S-1 weighs most.
- **Device** (`BUG-048/evidence/device-emulator.txt`): the update, two cold starts and one message; both files untouched, the registrations kept their ids at the cold starts.
- **QA** (`BUG-048/qa-results.md`): PASS; own run of 13 classes, one own fault caught.
- **Change records:** CR-028 (before the plan), CR-029 (after the plan gates; closed out here).

## Notes

- Raised by the orchestrator on 2026-12-24 from the security review of story U-087, as the interrupted migration alone.
- 2026-12-27: rewritten after the finding that the same early return leaves the mark set for good.
- **Not verified:** nothing was run; no failed opening has been seen on a device; how often a key store fails for a moment; what the real library does in the cases above, beyond its compiled code; whether any of the owner's phones has the mark or old entries.
