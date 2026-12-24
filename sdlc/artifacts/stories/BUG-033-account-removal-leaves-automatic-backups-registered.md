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
  - U-083
  - U-020
  - BUG-023
  - CNTR-MODERNIZATION-004
platforms: []
tags:
  - scheduler
  - auto-backup
  - account
  - settings
id: BUG-033
title: Disconnecting the mail account switches auto backup off without telling the scheduler, so the registered automatic backups stay until a setting is next changed or the app is updated
domain: build
origin: code-review
updated_at: '2026-12-23T00:40:10.582Z'
---

# BUG-033: Disconnecting the mail account switches auto backup off without telling the scheduler, so the registered automatic backups stay until a setting is next changed or the app is updated

## Description

When the user disconnects the mail account, the settings screen clears the login data and switches the "Auto backup" preference off with `setChecked(false)` (`app/src/main/java/com/zegoggles/smssync/activity/fragments/MainSettings.java:80-85` at commit `d0791f9e`, method `onAccountRemoved()`). The scheduler is told about a change of that preference only through the preference's change listener (`SMSBackupPreferenceFragment.java:31-50`: `setOnPreferenceChangeListener` posts the event `AutoBackupSettingsChanged`, and `App.java:279-290` answers it with `rescheduleJobs()`). `setChecked` stores the value and does not call the change listener; the listener runs only when the user taps the preference (the preference library's behaviour, recalled, not read in its source for this record).

So after a disconnect the stored value says "off", but nothing is cancelled: the regular backup, a waiting incoming backup and the content trigger stay registered, and the boot receiver stays enabled, until the settings event is next handled, that is, until the user next changes a setting that emits it (or grants the call-log permission in the settings) or an app update is installed (`PackageReplacedReceiver`); starting the process or opening the main screen does not emit it (corrected 2026-12-22 from the reading made for change record CR-018).

Found by the Requirements Analyst while writing story U-083 (2026-12-22), by reading the code. Not observed on a device.

## Steps to Reproduce

1. Account connected, auto backup on. The log shows the regular backup and the content trigger registered.
2. Disconnect the account in the app.
3. Observe: no `autoBackupSettingsChanged()` line and no `cancelAll` line in the log; the app's jobs are still listed by the system's scheduler.

## Expected Behavior

Disconnecting the account cancels the automatic backups the app has registered, as switching "Auto backup" off by hand does.

## Actual Behavior

They stay registered until the settings event is next handled (a setting changed by the user, the call-log permission granted in the settings, or an app update). A run that starts in that time has no login data; what it then does (fails at login, or ends because auto backup is off once story U-083's check at the start of a run exists) is not verified.

## Evidence

- `MainSettings.java:80-85`, `SMSBackupPreferenceFragment.java:31-50`, `App.java:279-290` at `d0791f9e`.
- Story U-083 (`sdlc/artifacts/build/sprints/sprint-025/U-083-auto-backup-off-cancels-waiting-backups.md`), "Observations outside this story".

## Acceptance Criteria

- [ ] AC-1: after the account is disconnected, the scheduler's reschedule runs once, with the result that no automatic backup of the app stays registered; a test proves it and fails on today's code.
- [ ] AC-2: a backup that is running when the account is disconnected is treated as story U-083 rules for switching auto backup off.
- [ ] AC-3: existing tests pass unchanged; the count rule applies.

### Integration Criteria (if fix modifies component boundaries)

- [ ] IC-1: none expected; the fix emits the existing event or calls the existing handler.

## Impact Analysis

One settings fragment and its tests. After story U-083 the practical effect shrinks: an automatic run that starts with auto backup off ends at once. The registrations themselves would still stay.

## Suggested Approach

Advisory. In `onAccountRemoved()`, emit the `AutoBackupSettingsChanged` event after the preference is stored (the same call the change listener makes), or route the disconnect through one function that both stores the value and emits the event. Build it after story U-083, which defines what switching off does.

## Affected Code

| File | Current Behavior | Change |
|------|-----------------|--------|
| `app/src/main/java/com/zegoggles/smssync/activity/fragments/MainSettings.java` | `onAccountRemoved()` stores "off" without the event | Emit the event |

## Existing Behavior to Preserve

- The disconnect still clears the login data and the last-sync data.
- Tapping the preference behaves as today.

## Verification Steps

Written with the story that takes this bug.

## Root Cause Analysis

Not done beyond the Description.

## Technical Context

- The event path was moved from an event bus to a shared flow in story U-020; whether the disconnect told the scheduler before that move was not checked.

## Supporting Documentation

- Contract CNTR-MODERNIZATION-004 (scheduler); story U-083; decision appendix, Record 33 (ruling 119).

## Implementation Notes
<!-- Added by agents during build -->

**Added by the orchestrator on 2026-12-24 (story U-083 closed; its security review S-4 and QA):** this record stays open. U-083 changed what the settings switch does; disconnecting the account still stores "off" without the settings event, so the registrations stay. What U-083 changes for this record: every automatic backup that such a leftover registration starts now ends at once, before it reads a message or connects (the start rule in `BackupWorker`), with one log line. Still open: the registrations themselves, and a backup that is running at the moment of the disconnect, which finishes and can write the "last backup" position again, so that a new account could miss older messages (S-4).

**Added by the orchestrator on 2026-12-24 (security review of story U-084, S-3), to AC-2:** a backup that is still uploading when the account is disconnected stores the SMS watermark again when it commits; a new mailbox connected afterwards then never gets the older SMS. Since U-084 the watermark is only ever raised, so nothing but Reset lowers it afterwards. The same holds for a Reset pressed during a backup (story U-085, SC-5).

## Review Findings
<!-- Summarized from workspace artifacts -->

## Notes

- Severity low: the user has just disconnected the account, a run without login data uploads nothing, and the next settings change or app update corrects the registrations.
- Placement: after story U-083; it can share a story with other small scheduler items.
