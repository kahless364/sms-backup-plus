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
related_items:
  - U-084
  - BUG-031
  - BUG-045
platforms: []
tags: []
id: BUG-046
title: One SMS dated in the future stops the SMS backup silently and for good; Reset alone does not cure it
domain: build
origin: code-review
updated_at: '2026-12-24T04:12:52.196Z'
---

# BUG-046: One SMS Dated in the Future Stops the SMS Backup Silently and for Good; Reset Alone Does Not Cure It

## Description

The app remembers how far the SMS backup has come as one date, the SMS watermark: the date of the newest SMS that was uploaded or restored. No date is ever compared with the clock. If one SMS carries a date far in the future (a year ahead, say) and is uploaded by a backup or brought in by a restore, the watermark is raised to that date. From then on every SMS the phone receives is dated *below* the watermark. The backup asks only for SMS above it, and the look-back of story U-070 reaches six hours below it, so none of them is ever uploaded. Nothing tells the owner: each backup ends without an error (and, by BUG-045, with the same "There were no items to backup" as every other backup).

**Reset alone does not cure it.** Reset clears the watermark; the next backup uploads every SMS on the phone, oldest first and the future-dated one last, and the watermark is back at the future date. The cure today is to delete that SMS from the phone and then press Reset (and, if it came from the mailbox, to remove it there before a restore).

The defect is older than story U-084 and unchanged by it; it was found by reading in the security review of U-084 (finding S-1). Since U-084 the watermark is only ever raised, which is what the completeness of the backup needs in every other case; it also means that nothing lowers a watermark that is wrongly high except Reset. **Found by reading the code; not reproduced on a device or in a test.**

## Steps to Reproduce

Not run. By the code, on a phone or virtual device with the app configured and backed up:

1. Bring one SMS with a date about a year ahead onto the phone (an app that may write SMS, the default SMS app, can insert one; on a virtual device the phone's clock can be set ahead while an SMS is received and then set back; a restore from a mailbox that holds such a message does the same).
2. Run a backup. The SMS is uploaded and the watermark is its date.
3. Receive an ordinary SMS, dated now. Run a backup.
4. Observe: the new SMS is not uploaded, the backup ends without an error, and this repeats for every later SMS.
5. Press Reset and run a backup: everything on the phone is uploaded again; step 3 then repeats with the same result.

## Expected Behavior

An SMS whose date is implausibly far ahead of the phone's clock does not move the watermark past the SMS the phone will receive in the meantime. What exactly happens to such an SMS (it is uploaded and does not raise the watermark beyond the clock plus a tolerance; or it is uploaded once and remembered apart) is a rule to be decided: questions Q-1 and Q-2.

## Actual Behavior

The watermark takes the future date; every later SMS is left out of the backup without any sign, until that SMS is deleted and Reset is pressed.

## Evidence

By reading, at the commit that closes story U-084 (`9b7618d4`); line numbers from the security review of U-084, `sdlc/artifacts/build/sprints/sprint-025/U-084/review-security.md`, S-1:

- `preferences/DataTypePreferences.java:167-171` (`raiseSmsWatermark`) and `:189`: the watermark is raised to a given date when that date is higher; no upper bound.
- `service/RestoreWorker.kt:464-467`: a restore raises the watermark to the newest restored date.
- `mail/MessageConverter.java:179` and `mail/ConversionResult.java:23-29`: the date a batch reports is the highest date of its messages, as stored on the phone or in the mail.
- REQ-MODERNIZATION-020 mentions an SMS with a future date as a case, without a rule for it.

Which date is meant: the look-back and the watermark use the SMS provider's `date` column, which the phone's SMS app sets, normally to the time of receipt by the phone's clock; the sender's own time stands in another column (platform knowledge, not checked on a phone for this record).

## Acceptance Criteria

- [ ] AC-1: Given an SMS dated more than the tolerance of Q-1 ahead of the clock among the SMS to back up, when the backup has uploaded it, then an SMS that arrives afterwards with the current time is uploaded by the next backup. A test proves it and fails on today's code.
- [ ] AC-2: The same after a restore that brought in a message with such a date.
- [ ] AC-3: The future-dated SMS itself is uploaded once and not again at every backup (or as Q-2 decides); a test proves it over three backups.
- [ ] AC-4: An SMS dated within the tolerance (a clock that is a few minutes ahead) behaves exactly as today; the tests of stories U-070, U-082 and U-084 pass unedited, or a change record names the one whose expectation changes and why.
- [ ] AC-5: A phone that is already in this state when the fix is installed (a watermark far ahead of the clock) recovers without the owner's doing: the first backup after the update backs up the SMS that were passed over, each once. A test proves it with a stored watermark a year ahead.
- [ ] AC-6: What the owner is told when such an SMS or such a stored watermark is found (a log line at least; whether anything on the screen: Q-3). No phone number and no message text in it.
- [ ] AC-7: MMS and the call log: the record says whether their watermarks have the same weakness (by reading and a test each) and either fixes them in the same way or names the story that does.
- [ ] AC-8 (device): on a virtual device, the steps above with the clock set ahead for one received SMS and set back; after the fix an SMS received afterwards is uploaded. Recorded as observed, or as "not run" with the reason.

### Integration Criteria (if fix modifies component boundaries)

- [ ] IC-1: REQ-MODERNIZATION-020 gets the rule for a future date by a change record (the tolerance, what is uploaded, what the watermark does), and the look-back's design names it.
- [ ] IC-2: Every caller that raises a watermark is listed (the backup's commit, the restore's raise, Skip, the seeding) with how it treats a date ahead of the clock.

## Impact Analysis

- **Who is affected:** an owner whose phone holds one SMS with a date well ahead of the clock. How such an SMS comes about: the phone's clock was wrong when it was received (a dead battery, a wrong manual setting, a network time error) and was corrected later; a messaging app wrote it; or it was restored from the mailbox. The security review found no practical way for a remote sender to cause it on purpose, as long as the SMS app stores the time of receipt in `date`; an SMS app that copies the sender's time there would open it to any sender (not checked).
- **Data:** every SMS received after that point is missing from the mailbox for as long as the state lasts, with no sign of it. The SMS stay on the phone; they are lost only if the phone is.
- **How long:** until the future date is reached, or until the SMS is deleted and Reset pressed.
- **Why medium and not high:** the trigger is rare and not remote; but the effect is the worst this app can have (it silently stops doing its one job), and the natural remedy, Reset, does not help and costs a full second copy of everything each time.

## Suggested Approach

Not decided; to be planned. The security review suggests ignoring dates well ahead of the clock when the watermark is raised: the watermark takes at most "now plus a tolerance". The SMS above that bound then has to be kept from being uploaded again at every backup (it stays above the watermark): the SMS backup record of story U-070 already remembers uploaded rows above a line and could carry it. A stored watermark that is already ahead of the clock is lowered to the clock once, with the look-back or a one-time full comparison to catch what was passed over (AC-5). The rule changes what "the watermark" means and belongs in REQ-MODERNIZATION-020 first.

## Affected Code

- `app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java` (`raiseSmsWatermark`, the stored watermark's read)
- `app/src/main/java/com/zegoggles/smssync/service/RestoreWorker.kt` (the raise after a restore)
- `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt`, `service/BackupItemsFetcher.java`, `service/BackupQueryBuilder.java` (the commit of the watermark; the queries above it)
- `app/src/main/java/com/zegoggles/smssync/mail/MessageConverter.java`, `mail/ConversionResult.java` (the highest date of a batch)

## Existing Behavior to Preserve

- The watermark is never lowered by a restore or a backup beside another operation (story U-084), except the one-time repair of AC-5.
- Every SMS reaches the mailbox once; the look-back of six hours; the strict queries of story U-082.
- An SMS dated a little ahead of the clock (within the tolerance) is treated as today.

## Verification Steps

1. Tests for AC-1 to AC-5 and AC-7, failing first where the criteria say so.
2. The gate: `./gradlew :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification`.
3. The device step of AC-8.

## Root Cause Analysis

The watermark is "the highest date seen" with no reference to the clock, and everything below it is taken as done. One wrong date above the present therefore hides everything between the present and that date. Reset does not remove the cause, the SMS itself.

## Technical Context

- The stories that built the present mechanism: U-070 (the look-back and the SMS backup record), U-082 (failed queries), U-084 (the watermark only raised, under the record's lock). Their plans and reports are under `sdlc/artifacts/build/sprints/sprint-024/U-070/` and `sdlc/artifacts/build/sprints/sprint-025/`.
- Story U-085 (the third part of the look-back's robustness) and story U-086 (backups wait for one another) edit the same files; this record is planned after them or with one of them.

## Supporting Documentation

- `sdlc/artifacts/build/sprints/sprint-025/U-084/review-security.md` (S-1, S-4 and its table of the ways an SMS can be missed)
- REQ-MODERNIZATION-020 (completeness of the SMS backup)
- Decision appendix, Record 71

## Implementation Notes
<!-- Added by agents during build -->

## Review Findings
<!-- Summarized from workspace artifacts -->

## Notes

### Questions for the product owner

- **Q-1:** how far ahead of the phone's clock may an SMS be dated and still count as ordinary? Proposed: one day (it covers a wrong time zone and a clock that is hours off, and bounds the harm to a day).
- **Q-2:** what should happen to an SMS dated further ahead: uploaded once like any other, with its date as it is (proposed), or left out with a note?
- **Q-3:** should the app say anything on the screen when it finds such an SMS or repairs such a state, or only write it to the log (proposed: the log, until BUG-032 item 4 decides what the screen shows about backups at all)?

### What the owner can do until this is fixed

If backups suddenly stop taking new SMS although they end without an error: look for an SMS on the phone whose date is in the future, delete it, then press Reset while no backup runs. Reset alone does not help.

### Not verified

Everything in this record is read from the code; nothing was run. Whether a phone's SMS app ever stores a sender's time in the date column is not checked.
