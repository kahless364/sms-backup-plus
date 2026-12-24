---
type: bug
status: ready
artifact_type: bug
severity: low
priority: medium
complexity: low
parallel_eligible: true
iteration: 1
requirements: []
design_docs: []
integration_contracts:
  - CNTR-MODERNIZATION-003
dependencies: []
related_items:
  - U-087
  - BUG-042
platforms: []
tags: []
id: BUG-048
title: If the app is killed in the middle of the one-time credential migration, the readable password stays in its private file for good
domain: build
origin: code-review
updated_at: '2026-12-24T06:45:00.914Z'
---

# BUG-048: If the App Is Killed in the Middle of the One-Time Credential Migration, the Readable Password Stays in Its Private File for Good

## Description

At its first start after the update that introduced the encrypted credential store, the app moves the mail password and the two OAuth tokens from the old, readable settings file into the encrypted one. It does this in two writes: first the encrypted copy with a "migration complete" marker, committed synchronously; then the removal of the three readable entries from the old file.

If the app's process ends between the two writes (the window is milliseconds, in that one start), the next start finds the marker and returns at once. **Nothing ever removes the readable entries afterwards.** The password or tokens then stay readable in the app's private file for as long as the app is installed. The same early return also skips the line that clears the "encryption degraded" flag, so a flag set by an earlier start (the key store was unavailable then) would stay on, and backups stay blocked.

The contract of the credential store promises otherwise: CNTR-MODERNIZATION-003, "Interruption safety": "crash after step-3 commit before step-4 clear → marker short-circuits and an opportunistic clear removes any residue." The code has the short-circuit and no clear.

Found by reading in the security review of story U-087 (finding SR-1), confirmed by reading by that story's QA and by the orchestrator. **Not reproduced.** It is older than U-087 and has nothing to do with its change; it came up because U-087's device step ends the app's process many times.

## Steps to Reproduce

Not run. By the code:

1. A device with the old, readable credentials (a build before the encrypted store) and a stored password.
2. Install a build with the encrypted store and start it; end the process after the encrypted commit and before the removal (a test can do this by a store whose second commit throws, or by a hook between the two writes).
3. Start the app again.
4. Observe: the marker is found, the method returns, and the old file still holds `login_password` (and the tokens, if there were any) in readable form.

## Expected Behavior

When the marker is present, the three readable entries are removed if they are still there, and the "encryption degraded" flag is cleared, before the method returns (the contract's "opportunistic clear").

## Actual Behavior

`EncryptedPrefsSecretStore.migrateFromPlaintext()` returns as soon as it finds the marker. The readable entries and a set flag stay.

## Evidence

`app/src/main/java/com/zegoggles/smssync/preferences/EncryptedPrefsSecretStore.java`, at the commit that closes story U-087:

- `:267-269`: `if (enc.contains(MIGRATION_COMPLETE_KEY)) { return; }`: the short-circuit, with nothing before the return.
- `:274-279`: the encrypted values and the marker, committed synchronously ("the durability barrier").
- `:282-286`: the removal of `login_password`, `oauth2_token` and `oauth2_refresh_token` from the old file, in a second commit.
- `:290`: `setEncryptionDegraded(false)`, after both.

Contract: `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-003-…md`, the rules "No plaintext residue" and "Interruption safety" (about lines 166 to 173) and the table of crash points (about line 247: "After step-3 commit, before step-4 clear … marker short-circuits; opportunistic clear").

On the engagement's own virtual device the migration finished long ago: on 2026-12-24 the three entries occurred 0, 0 and 0 times in the old file (counts only, read for U-087's device step).

## Acceptance Criteria

- [ ] AC-1: Given the encrypted store with the marker and an old file that still holds one or more of the three readable entries, when the migration method runs, then the three entries are gone from the old file afterwards and the encrypted values are unchanged. A test proves it and fails on today's code.
- [ ] AC-2: Given the same state with the "encryption degraded" flag set, then the flag is cleared. A test proves it and fails on today's code.
- [ ] AC-3: Given the marker and an old file without the entries (the ordinary case at every later start), then nothing is written (no commit to either file); a test proves it, so that a start does not gain a write.
- [ ] AC-4: The order that makes the migration safe is unchanged: the readable entries are never removed before the encrypted commit has returned; the tests of the migration pass unedited.
- [ ] AC-5: If the readable value differs from the encrypted one when the residue is found (the user changed the password between the two starts through a path that wrote the old file: the planner says whether such a path exists), the record says which one wins and why; no secret is logged.
- [ ] AC-6: The log line for a removed residue names no value and no account.

### Integration Criteria (if fix modifies component boundaries)

- [ ] IC-1: CNTR-MODERNIZATION-003's sentence on the opportunistic clear is met as worded, or the contract is corrected by a change record if the planner finds the sentence itself wrong.

## Impact Analysis

- **Who is affected:** a user whose app was killed in the few milliseconds between the two writes of the one start that migrated. For the owner's devices: the virtual device is not affected (checked); the owner's phones cannot be checked from here (the check needs a debuggable build and `run-as`, or a look at the file on a rooted device).
- **What is exposed:** the mail password (an app password of the mail account) or the OAuth tokens, readable in the app's private settings file. Another app cannot read that file. A device-to-device transfer or a backup of app data can copy it (BUG-042 is about exactly that file).
- **Why low:** a window of milliseconds in one start in the app's life; no remote trigger; the file is private. But the consequence lasts for good and the contract promises the opposite.

## Suggested Approach

In the branch that finds the marker: if the old file contains any of the three keys, remove them in one commit; clear the degraded flag if set; then return. A few lines, with the tests of AC-1 to AC-4. It can be planned alone or with BUG-042, which concerns the same file.

## Affected Code

- `app/src/main/java/com/zegoggles/smssync/preferences/EncryptedPrefsSecretStore.java` (`migrateFromPlaintext`, the branch at `:267-269`)
- The tests of the migration under `app/src/test/java/com/zegoggles/smssync/preferences/` (the planner names them)

## Existing Behavior to Preserve

- The migration's order and its synchronous commit; the behaviour when the key store is unavailable (no migration, the flag set, a retry at the next start).
- No write at an ordinary start.

## Verification Steps

1. Tests for AC-1 to AC-4, failing first where the criteria say so.
2. The gate: `./gradlew :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification`.

## Root Cause Analysis

The idempotency check (the marker) was put in front of everything, the clean-up included. The contract's crash-point table foresaw the case; the code did not carry it over.

## Technical Context

- Five lines of a neighbouring class, `CredentialMigrationGate.java` (157, 164, 165, 172, 173), are covered only by timing (BUG-039, item 3): the tests of that gate are thread-dependent; new tests for this record should not add to that.

## Supporting Documentation

- `sdlc/artifacts/build/sprints/sprint-025/U-087/review-security.md` (SR-1 and its advice for the device step)
- `sdlc/artifacts/build/sprints/sprint-025/U-087/qa-results.md` (confirmation by reading)
- CNTR-MODERNIZATION-003; BUG-042
- Decision appendix, Record 76

## Implementation Notes
<!-- Added by agents during build -->

## Review Findings
<!-- Summarized from workspace artifacts -->

## Notes

- Raised by the orchestrator on 2026-12-24 from the security review of story U-087.
- Not verified: nothing was run; whether any of the owner's phones is in this state is unknown.
