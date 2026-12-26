---
type: bug
status: ready
artifact_type: bug
severity: low
priority: medium
complexity: medium
parallel_eligible: true
iteration: 1
requirements:
  - REQ-MODERNIZATION-013
  - REQ-MODERNIZATION-004
design_docs: []
integration_contracts: []
dependencies: []
related_items:
  - BUG-024
  - BUG-029
  - BUG-030
  - U-074
  - U-075
  - CNTR-MODERNIZATION-004
  - CNTR-MODERNIZATION-005
platforms: []
tags:
  - automatic-backup
  - broadcast
  - wifi-only
  - overlap
  - notification
  - review-findings
id: BUG-032
title: 'Findings of the reviews of story U-075: a backup started by another app ignores "Require Wifi", automatic backups can overlap, and a failed automatic backup is shown nowhere'
domain: build
origin: code-review
updated_at: '2026-12-22T23:25:33.033Z'
---

# BUG-032: Findings of the reviews of story U-075: a backup started by another app ignores "Require Wifi", automatic backups can overlap, and a failed automatic backup is shown nowhere

## Description

Story U-075 (the fix for BUG-029) made automatic backups run as ordinary background work, so on Android 12 and later they now run when the app is off screen. Before, every such run failed at its first statement. The code review, the security review and QA of U-075 (2026-12-22; reports in `sdlc/artifacts/build/sprints/sprint-024/U-075/`) passed the story and recorded findings that are older than U-075 but that its fix makes reachable on Android 12 and later, plus three small points in U-075's own text. None blocked U-075. They are collected here so that they are not lost. Each item says who found it and how far it is verified.

### Item 1: a backup started by another app ignores "Require Wifi" (security L-1, Low)

- The receiver `BackupBroadcastReceiver` is exported without a permission. Its only gate is the preference "3rd party integration" (off by default): `receiver/BackupBroadcastReceiver.java:51-54`.
- `WorkManagerScheduler.scheduleImmediate()` (`scheduler/WorkManagerScheduler.kt:303-316`) checks only the encryption-degraded gate, and builds the request with `Constraints.NONE`. Its comment says this is deliberate, so that Tasker and similar apps are not held up when there is no connection at that moment. It does not check auto backup either.
- The preference "Require Wifi" says "Only backup when connected to Wifi". Every other automatic type applies `NetworkType.UNMETERED` when it is on (`WorkManagerScheduler.kt:460-470`). A run started by the broadcast does not.
- Effect: with "3rd party integration" on and "Require Wifi" on, another app on the phone can start a backup over mobile data. The data goes only to the user's own mail account. Worst case: no first backup has been made yet, and one broadcast starts the upload of the whole history (within the per-run limit).
- Verified today by reading the code at commit `e38da720` (orchestrator): the receiver's gate, `Constraints.NONE`, and that `isWifiOnly` is used only in the scheduler's constraint function and one settings screen. Not observed on a device.
- **This needs a decision of the product owner** (question Q-1 below): either the broadcast run honours "Require Wifi", or the description of "3rd party integration" says that such backups may use mobile data.

### Item 2: automatic backups can run at the same time (security I-2, information)

- `INCOMING`, `REGULAR` and `BROADCAST_INTENT` are separate unique work names, and the security review found no lock under `service/` that keeps two backup runs apart. `REPLACE` on `BROADCAST_INTENT` can also start a new run while the cancelled one is still inside a blocking upload.
- Possible effect: two runs read the same not-yet-recorded message and both upload it, so the mail folder holds it twice. A repeated broadcast makes it more likely.
- Read from the code by the security review. **Not verified**: no test, no device observation, and the orchestrator has not checked whether the lock story U-070 added around the SMS backup record narrows the window. The legacy service ran one backup at a time; whether the WorkManager migration dropped that guard is to be established first.

### Item 3: the encryption-degraded gate is checked when work is queued, not when it runs (security I-3, information)

- `BackupWorker.doWork` does not call `isEncryptionDegraded()`; the scheduler functions do, before they enqueue (`WorkManagerScheduler.kt:134`, `:171`, `:219`, `:263`, `:304`, `:345`, `:381`).
- Periodic or waiting work that was queued before the device became degraded could run afterwards. On Android 12 and later such a run failed at the foreground start before U-075 when off screen; now it runs.
- Not verified: whether such a run can read the credentials at all in the degraded state.

### Item 4: a failed automatic backup is shown nowhere (security I-1, information)

- The workers post no notification at the end of a run or on an error; their only notification is the foreground one, which automatic runs no longer have (the product owner's decision of 2026-12-22: automatic backups run quietly).
- The main screen observes only work started from the screen, and the status display drops states of background types unless they are errors that reach it; the security review reads that an automatic `Result.failure` (for example a failed login) reaches no screen.
- The "last backup" text shows the date of the newest backed-up message, not when the last run happened or how it ended.
- **Added 2026-12-22 (depth-check gate of story U-082's plan, recommendation S-3):** a manual backup is affected too in one case. After story U-082, a backup whose SMS query fails backs up no SMS in that run and still succeeds (ruling 92); the screen then shows "Done" and "There were no items to backup", which the user reads as "nothing new". Whatever is decided for Q-2 should cover this message as well.
- Silent failure of automatic runs is older than U-075. **Whether a failed automatic backup should raise a notification is a decision of the product owner** (question Q-2).

### Item 5: no test notices if the Android version check in the foreground helper is removed (code L-1, QA information)

- `service/WorkerForeground.kt:49` tests `Build.VERSION.SDK_INT >= S` before the holder object that names the Android 12 exception class is touched. U-075's informational injection M-X1 removed the check and all 18 tests still passed, because Robolectric loads the class at any test SDK level. The comments of the API 24 test say more than it proves.
- The protection today is the check itself plus the dex evidence of U-075 (debug: only the holder names the class; release: R8 moved the reference into its own outline class).
- A later edit of that helper needs the dex check again, or a test that fails without the guard (for example a static scan of the helper's bytecode in a unit test).

### Item 6: comments that are not true (code L-2; U-075 story "Known stale comment")

- `service/BackupWorker.kt:119-120` says a run the user started asks for the foreground "as the legacy SmsBackupService did". The legacy service did so only for manual backups, not for Skip. The behaviour is right; the reason given is wrong.
- `app/src/test/java/com/zegoggles/smssync/service/BackupWorkerIntegrationTest.kt:40` says "foreground setup always runs in doWork". Since U-075 it runs only for manual backup and Skip.

### Item 7: a cancellation that arrives while the foreground request is waiting (code I-4)

- The helper rethrows a `CancellationException` before anything else, so a cancel during `setForeground` leaves `doWork` as a cancellation. This is right by reading and has no test.
- Story U-074 (cancelled runs are not failures) is the natural place for that test; see "Placement".

## Steps to Reproduce

Item 1 (by reading; a device run needs a second app or `adb shell am broadcast`, and mobile data):
1. In the app: "3rd party integration" on, "Require Wifi" on, an account configured, at least one SMS not yet backed up.
2. Put the device on mobile data only.
3. Send the broadcast `com.zegoggles.smssync.BACKUP` to the app.
4. Observe: `WorkManagerScheduler.scheduleImmediate: enqueued BROADCAST_INTENT with Constraints.NONE`, then a backup that uploads.

Items 2 to 4 have no reproduction yet; each is a reading of the code. Items 5 and 6 are visible in the files named.

## Expected Behavior

1. A backup started by another app either honours "Require Wifi" or the setting's description says it does not (owner's decision Q-1).
2. Two backup runs never upload the same message at the same time.
3. A run that starts on a device whose credential store is degraded does not send credentials or messages, whenever it was queued.
4. The user can find out that automatic backups are failing (owner's decision Q-2 on how).
5. A change that removes the Android version check in the foreground helper fails a test or a recorded check.
6. Comments say what the code does.

## Actual Behavior

As described per item.

## Evidence

- `sdlc/artifacts/build/sprints/sprint-024/U-075/review-security.md`: L-1 with the path and the table of gates; I-1 to I-3.
- `sdlc/artifacts/build/sprints/sprint-024/U-075/review-code.md`: L-1, L-2, I-4.
- `sdlc/artifacts/build/sprints/sprint-024/U-075/qa-results.md`: the information item on the version check; `evidence/mutation-log.md`, run M-X1.
- Code at commit `e38da720`: `scheduler/WorkManagerScheduler.kt:288-320` (the comment and `Constraints.NONE`), `receiver/BackupBroadcastReceiver.java:51-54`.

## Acceptance Criteria

To be written per item by the story that takes it (see "Placement"). In outline:

- [ ] AC-1 (item 1): the owner's decision Q-1 is carried out: with "Require Wifi" on, a broadcast-started backup either waits for an unmetered network or the setting's text names the exception; a unit test of `scheduleImmediate` proves the constraint that results.
- [ ] AC-2 (item 2): it is established by a test whether two automatic runs can upload the same message; if they can, a guard prevents it and the test proves the guard.
- [ ] AC-3 (item 3): a run that starts while the credential store is degraded ends without login and without upload, with one log line; a test proves it for work queued before the degradation.
- [ ] AC-4 (item 4): the owner's decision Q-2 is carried out.
- [ ] AC-5 (item 5): removing the version check in `WorkerForeground.kt` makes a test or a scripted check fail.
- [ ] AC-6 (item 6): the two comments are corrected; no behaviour changes.
- [ ] AC-7: existing tests pass unchanged except where a criterion above names a change; the count rule applies.

### Integration Criteria (if fix modifies component boundaries)

- [ ] IC-1: if item 1 changes the constraint of the broadcast run, CNTR-MODERNIZATION-004 INV-2 and CNTR-MODERNIZATION-005 (the broadcast contract) are changed by a change record first; the scheduler's comment at `WorkManagerScheduler.kt:288-296` follows.

## Impact Analysis

- Item 1 touches the scheduler contract (INV-2 names `Constraints.NONE` for `BROADCAST_INTENT`) and the broadcast contract; it is a contract change and needs a change record.
- Items 2 and 3 are inside the worker and its tests. Item 2 interacts with stories U-074 (cancellation) and U-076 (the regular schedule) and with BUG-030 (the retry cap): a guard that makes a second run wait or end must not count as a failed attempt.
- Item 4 adds a notification or a status text: strings, possibly the notification channel; it meets the product owner's wish for quiet automatic backups only if it speaks up on failure alone.
- Items 5 and 6 are tests and comments.

## Suggested Approach

Advisory; the planning story decides.

- Item 1: `scheduleImmediate` applies `NetworkType.UNMETERED` when `isWifiOnly` is on, and stays `Constraints.NONE` otherwise; or only the description changes. The first keeps the user's promise; the second keeps Tasker runs immediate on mobile data.
- Item 2: first a test with two workers over one in-memory provider; then, if needed, one process-wide mutex around the fetch-and-upload section, with the second run ending as "nothing to do" (not a retry).
- Item 3: the degraded check at the start of `doWork`, before login, returning a result that does not retry.
- Item 4: one notification on the existing channel when an automatic run ends in a failure that needs the user (login failed, permission missing), cleared by the next success.
- Item 5: a unit test that reads the compiled helper class and asserts that the reference to the Android 12 class is outside the method every API level runs.

## Affected Code

| File | Current Behavior | Change |
|------|-----------------|--------|
| `app/src/main/java/com/zegoggles/smssync/scheduler/WorkManagerScheduler.kt` | `scheduleImmediate` uses `Constraints.NONE` whatever "Require Wifi" says | Per Q-1 |
| `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt` | No check for a second run or for the degraded store at run time; one untrue comment | Items 2, 3, 6 |
| `app/src/main/java/com/zegoggles/smssync/service/WorkerForeground.kt` | Version check without a test that needs it | Item 5 (test only) |
| `app/src/test/java/com/zegoggles/smssync/service/BackupWorkerIntegrationTest.kt` | Stale comment at `:40` | Item 6 |
| `app/src/main/res/values/strings.xml` | Text of "3rd party integration" and "Require Wifi" | Per Q-1, Q-2 |

## Existing Behavior to Preserve

- A broadcast-started backup still starts at once when "Require Wifi" is off, also with auto backup off (the setting's promise).
- Automatic backups stay without a progress notification (owner's decision of 2026-12-22).
- Manual backup, Skip and restore keep the foreground request and its notification.
- The encryption-degraded gates at enqueue stay.

## Verification Steps

Written with the story that takes each item.

## Root Cause Analysis

Not done. Items 1 to 4 are older than story U-075; they were carried over from the legacy job code by the WorkManager migration or were never present (item 4). U-075 made them reachable on Android 12 and later by letting automatic runs get past their first statement.

## Technical Context

- WorkManager 2.9.1; unique names per backup type; `ExistingWorkPolicy.REPLACE` for one-off types.
- The security review grades item 1 Low: no loss of confidentiality or integrity; it needs the opt-in and another installed app; the harm is mobile data and battery on the user's own device.

## Supporting Documentation

- REQ-MODERNIZATION-013 (background execution), REQ-MODERNIZATION-004 (credential storage and the degraded gate).
- CNTR-MODERNIZATION-004 (scheduler; INV-2 network constraints), CNTR-MODERNIZATION-005 (broadcast).
- BUG-029 and story U-075; BUG-024 and story U-074; BUG-030.

## Implementation Notes
<!-- Added by agents during build -->

**Added by the orchestrator on 2026-12-24 (security review of story U-083, finding S-1), to item 4:** since U-083 a backup that is running when auto backup is switched off finishes (the owner's decision of 2026-12-22); for the regular backup that is new. Nothing on the screen shows that run and nothing there stops it; with no per-run limit set it uploads everything that is new. Whatever item 4 gives the owner to see about automatic backups should cover this run too.

**Added by the orchestrator on 2026-12-24 (security review of story U-082, S-1; QA), to item 4:** since U-082 a backup whose look-back query got no answer takes no SMS, keeps the SMS watermark, uploads MMS and calls and ends without an error (ruling 92). On the screen that is "Done" and "There were no items to backup"; "last item backed up" can even move forward through MMS or calls. It repeats as long as the query fails. Nothing tells the owner. **BUG-045** (raised the same day, confirmed on a device) shows that today *every* successful backup ends on "There were no items to backup"; item 4 should not be planned without it, because the two cases cannot be told apart otherwise.

**Added by the orchestrator on 2026-12-24 (the product owner's decision PO-P, decision appendix, Record 77), to item 4:** asked what should happen with a Restore beside a running backup that nothing on the screen shows, the owner chose **"Later story: show and block"**: story U-086 stays as planned (backups wait for one another; a restore neither waits nor is waited for), and a later story makes the screen show when any backup is running, automatic ones included, and stops a Restore from starting until it has finished. That story is to be written with item 4 (what the owner can see about automatic backups); BUG-045 (the status line after a backup) is fixed before it, right after U-086 (the owner's decision PO-Q).

**Added by the orchestrator on 2026-12-24 (story U-086 closed, commit `4f1d4fae`), to items 2 and 3:** **item 2 is answered.** One lock for the process stands around the work of a backup run; a second backup waits, in order of arrival, and then runs (CNTR-MODERNIZATION-004 version 6, Rule 9; this record's AC-2). The suggestion here that the second run should end as "nothing to do" was not followed (ruling 157: a backup that is asked for is not given up). **To item 3** (security review of U-086, I-1): the encryption-degraded gate is still read when work is queued, not when it runs, and a wait for a turn widens that gap. The natural second place for the check is the start of `backUpAtItsTurn` (`BackupWorker.kt:186`), where the auto-backup setting is already read again after a wait. Still open: items 1, 3, 4 (with the later story on the screen, PO-P), 5 and 6, and item 7 unless story U-074 covered it.

**Added by the orchestrator on 2026-12-24 (BUG-045 closed, commit `0f6934be`; its security review, SR-4), to item 4:** BUG-045 is fixed, so a finished manual backup now shows its real count and this item no longer waits for it. Two things the finished line still does not say belong to this item's decision (Q-2): if the phone's SMS could not be read, the line still reports the MMS or call-log entries that were uploaded and says nothing about the SMS; and the line carries no time, so it can stay on the screen while later automatic backups fail. The screen observes only a manual backup, a Skip and a restore; after an automatic backup the owner sees nothing, before and after BUG-045. The other status texts that are still wrong are in BUG-050.

**Added by the orchestrator on 2026-12-24 (the product owner's decisions PO-U, PO-V, PO-W; decision appendix, Record 88), to item 4:** **Q-2 is answered: one notification when automatic backups have failed for about a day** (PO-V); short outages stay quiet. It is built by the follow-up work item of BUG-051 in sprint 025, before story U-073, together with "a refused message holds back only its own kind" and "a manual backup's error shows the server's reason". Since BUG-051 a refused upload makes an automatic backup fail where it "succeeded" before, so this item now matters more: until the follow-up is built the owner sees nothing unless they open the app and tap Backup, and the "last backup" date keeps moving when only MMS or calls are refused (it is the newest date of all types).

## Review Findings
<!-- Summarized from workspace artifacts -->

## Notes

### Questions for the product owner

- **Q-1 (item 1):** when "Require Wifi" is on, should a backup that another app starts wait for Wi-Fi too? Recommended: yes. The setting says "Only backup when connected to Wifi", and a user who turned it on does not expect an exception.
- **Q-2 (item 4):** should a failed automatic backup raise a notification (only on failures that need the user, cleared by the next success)? Recommended: yes. Without it a wrong password or a revoked permission stops all automatic backups without any sign.

### Placement

- Item 7's test: story U-074, if its plan can take one more test without a new gate round; otherwise the story for this bug.
- Items 2 and 3: one story, after U-074 (cancellation) and before U-073 (the device checks), together with or next to the BUG-030 story.
- Items 1 and 4: after the owner's answers; item 1 needs the change record for contract version 5 (already planned after U-074).
- Items 5 and 6: with any of the above.

### Not verified

- Items 2 and 3 are readings of the code by one reviewer; no test and no device observation supports them yet.
- Item 1 was not run on a device.
- How often Android's job quota lets broadcast-started runs through was not measured.

### Addendum of 2026-12-25 (from the close of story U-085)

Two silent cases for item 4, from U-085's reviews (`sdlc/artifacts/build/sprints/sprint-025/U-085/review-code.md`, W-2; `review-security.md`, S-1). Since U-085 a read of the phone's SMS that ends early is no longer taken for a complete one: the backup takes no SMS, logs "SMS are left to the next backup" and ends in success (ruling 92 accepts this reaction).

- **A store that announces more rows than it gives at every read** would stop SMS backup for good while each run reports success ("Done"; one warning in the system log). No such phone is known; Android's own `SQLiteCursor` does not behave so. **U-085's plan (R1) named story U-089 as the place where the owner would learn of it. That answer is wrong as U-089 stands:** U-089 counts a backup that could not read the SMS as complete (its B-5 and limit 2), so its notification would not fire. Until item 4 or U-089 covers it, nothing shows this state.
- **A first run with a per-backup limit whose rows end early** can report success without a line in the log (`BackupItemsFetcher.java:88-91`); the forward rows have had no check since U-084. No SMS is lost; the sign is missing.

A cure the security review names: a mark in the worker's result when SMS were left to the next backup, which item 4's notification or status text (and U-089's count) can read.

### Addendum of 2026-12-26 (from the close of story U-089)

**Item 4, its question Q-2 and AC-4: answered and built** (story U-089, code commit `e3c39fe0`): one notification when automatic backups have failed for about a day, counted from the first failure (PO-V, PO-Y). **Not built, and still of this item:** a mark in the worker's result when SMS were left to the next backup, or when the phone's messages could not be read. Such a backup counts as complete (ruling 195, SC-8) and ends the count of failures; so does a backup that finds nothing to send, which asks no server (story U-089, ruling 235 (3)). Both are put to the product owner. That a running automatic backup is shown, and that "Done" is shown when the SMS could not be read, stay with the later story on the screen (PO-P). Items 1, 3, 5 and 6 are untouched.
