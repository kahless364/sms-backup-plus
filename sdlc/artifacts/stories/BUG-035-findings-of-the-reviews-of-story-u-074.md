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
design_docs: []
integration_contracts: []
dependencies: []
related_items:
  - U-074
  - BUG-024
  - BUG-032
  - BUG-031
  - CNTR-MODERNIZATION-005
platforms: []
tags:
  - exported-activity
  - manual-backup
  - cursor
  - review-findings
id: BUG-035
title: 'Findings of the reviews of story U-074: another app can start a manual backup through the main screen, and the cursors of the retry after a token refresh are never closed'
domain: build
origin: code-review
updated_at: '2026-12-23T01:06:38.802Z'
---

# BUG-035: Findings of the reviews of story U-074: another app can start a manual backup through the main screen, and the cursors of the retry after a token refresh are never closed

## Description

The code review and the security review of story U-074 (2026-12-22; reports in `sdlc/artifacts/build/sprints/sprint-025/U-074/`) passed the story and each recorded one finding that is older than the story. Neither blocked it. Both are low.

### Item 1: another app can start a manual backup through the main screen (security L-1)

- The main activity is exported, as a launcher activity must be (`app/src/main/AndroidManifest.xml:85-92` at commit `fa01fd7a`).
- At start it reads an extra from the intent that opened it and passes the named permissions to the system's permission request (`activity/MainActivity.java:526-532`, `requestPermissionsIfNeeded()`).
- When the result arrives with every permission granted, it starts a manual backup (`MainActivity.java:554-557`, the case `REQUEST_PERMISSIONS_BACKUP_SERVICE`: `startBackup(MANUAL)`).
- The extra was meant for the app's own use: the backup code opens the activity with it when a permission is missing. Nothing checks who sent the intent, and the "3rd party integration" setting is not consulted.
- Effect: another app on the phone can open SMS Backup+ with that extra; if the named permissions are already granted, the system answers at once and a manual backup starts. A manual backup has no network constraint, so it may use mobile data, and it replaces a manual backup that is already running. The activity comes to the front, so it is visible. Data goes only to the user's own mail account.
- Read from the code by the security review and checked by the orchestrator in the two places named. **Not run on a device.** Whether the system shows any dialog when everything named is already granted is recalled platform behaviour (it does not).

### Item 2: the cursors of the retry after a token refresh are never closed (code L-1)

- When a backup fails with an expired token, the worker refreshes the token and fetches the items again with a new transport (`service/BackupWorker.kt:478-483` at `fa01fd7a`: `retryCursors = BulkFetcher(fetcher).fetch(…)`).
- The code review reads that these cursors are not closed on any path: not when the retry has nothing to do, not when it succeeds, fails or is cancelled. The first attempt's cursors are closed by the `finally` of `fetchAndBackupItems`; the retry's are a second set.
- Effect: provider cursors stay open until they are collected. Rare (it needs an expired token in the middle of a backup) and bounded (one set per occurrence). It concerns the OAuth path, which the owner's set-up (an app password) does not use.
- Read from the code by one reviewer; not verified by a test.

## Steps to Reproduce

Item 1 (by reading; a device run needs a second app or `adb shell am start` with a string-array extra):
1. All of the app's permissions granted; an account configured; "3rd party integration" off.
2. From outside the app, start the main activity with the extra the activity reads, naming a permission the app holds.
3. Observe: `user requested sync` is not logged, but a manual backup starts (`WorkManagerScheduler.scheduleManual: enqueued MANUAL`).

Item 2: no reproduction; a test would need a fake fetcher that counts closes on the retry path.

## Expected Behavior

1. Only the app itself can use the main activity to start a backup; an intent from another app opens the screen and nothing more.
2. Every cursor the worker opens is closed on every path.

## Actual Behavior

As described per item.

## Evidence

- `sdlc/artifacts/build/sprints/sprint-025/U-074/review-security.md`, finding L-1.
- `sdlc/artifacts/build/sprints/sprint-025/U-074/review-code.md`, finding L-1.

## Acceptance Criteria

- [ ] AC-1 (item 1): an intent from outside the app that carries the extra does not lead to a permission request or a backup; the app's own use of the extra still works. A Robolectric test proves both and fails on today's code for the first.
- [ ] AC-2 (item 2): a test with a counting fetcher shows that the retry's cursors are closed when the retry has nothing to do, succeeds, fails and is cancelled; it fails on today's code.
- [ ] AC-3: existing tests pass unchanged; the count rule applies.

### Integration Criteria (if fix modifies component boundaries)

- [ ] IC-1: if item 1 changes how the backup code asks for a missing permission, every place that opens the activity with the extra is updated.

## Impact Analysis

- Item 1: the main activity and the code that opens it with the extra (find every sender of the extra first). The broadcast contract CNTR-MODERNIZATION-005 names the broadcast as the one way for other apps to start a backup; this item is a second, unintended way.
- Item 2: one block in the backup worker; it sits beside story U-082's work on leaked cursors in the look-back (BUG-031 item 3) and can share a story with it.

## Suggested Approach

Advisory.

- Item 1: do not trust the extra from an intent whose sender is not this app. Options: deliver the request inside the app (a state flow or a `PendingIntent` created by the app with an immutable, explicit intent) instead of an extra on the launcher activity; or mark the internal intent with a token only this process can know and ignore the extra without it; and in any case do not start a backup from a permission result that the user did not just answer.
- Item 2: close the retry's cursors in a `finally`, or let the retry go through the same function that owns the first set.

## Affected Code

| File | Current Behavior | Change |
|------|-----------------|--------|
| `app/src/main/java/com/zegoggles/smssync/activity/MainActivity.java` | Reads the extra from any intent; a granted result starts a manual backup | Item 1 |
| `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt` | The retry's cursors are not closed | Item 2 |

## Existing Behavior to Preserve

- The app still asks for a missing permission when an automatic backup finds one missing, and the user can still grant it and get the backup.
- The launcher entry still opens the app.
- The token-refresh retry still runs once with a new transport.

## Verification Steps

Written with the story that takes each item.

## Root Cause Analysis

Not done. Item 1's extra is older than this engagement; item 2's retry path was written in the WorkManager migration (stories U-050 and before).

## Technical Context

- Severity low for both: item 1 needs another app on the phone, shows the app's screen, and sends data only to the user's own account; item 2 is rare and bounded.

## Supporting Documentation

- Story U-074; BUG-032 (the broadcast path's findings); BUG-031 item 3 and story U-082 (cursor leaks in the look-back).

## Implementation Notes
<!-- Added by agents during build -->

**Added by the orchestrator on 2026-12-23 (security review of story U-077, finding SR-2), to item 1:** the same extra that lets another app start a manual backup through the main screen also makes the system ask the user for any permission the app declares, `RECEIVE_SMS` included (`activity/MainActivity.java:526-532`, `:555-557`). Since story U-077 no receiver of the app needs that permission outside a restore.

**Added by the orchestrator on 2026-12-23 (security review of story U-081, finding S-4), to item 1:** nothing limits how often another app can start a backup through the main screen's extra (or through the broadcast, when the third-party-integration setting is on; see BUG-032 item 1). Each start connects to the mail server and sends the login. Story U-081 makes this neither easier nor harder.

**Added by the orchestrator on 2026-12-24 (security review of story U-086, finding S-3), to item 1:** since U-086 a manual backup can wait for its turn, and a further request for a manual backup replaces the waiting one, which then joins the end of the line. Another app that starts manual backups through the main screen (this item) can so keep the owner's manual backup at the end of the line for as long as other backups keep arriving. It needs no "3rd party integration" setting, it is visible (the app comes to the front), and a replaced waiting backup has uploaded nothing, so nothing is lost. One more reason for this item's cure; no new record.

## Review Findings
<!-- Summarized from workspace artifacts -->

## Notes

- Placement: item 2 with or after story U-082; item 1 with the story that takes BUG-032's item 1 (both concern what another app may start), after the product owner's answer there.
- Not verified: item 1 on a device; item 2 by a test.

### Addendum of 2026-12-25 (from the close of BUG-049)

From BUG-049's security review (S-4; by reading, not run): the `BACKUP` broadcast (with "3rd party integration" on) and the main-screen entry of this record replace the running backup of their kind. Since BUG-049 a replaced run is cut when its work has not ended within 2 s of the cancel; before, it finished the message in flight and recorded it. A loop of replacing starts can therefore leave one more copy of the same first message in the mail account at each cut (BUG-057 holds the cure: a check for a cancel right before the upload). Item 1 of this record (who may start a backup) decides how far another app can drive this.
