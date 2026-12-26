---
type: story
status: done
sprint: '025'
artifact_type: user-story
priority: medium
complexity: medium
parallel_eligible: true
iteration: 1
requirements: []
design_docs:
  - DES-MODERNIZATION-005
integration_contracts:
  - CNTR-MODERNIZATION-004
  - CNTR-MODERNIZATION-005
dependencies:
  - U-088
  - U-083
  - U-086
change_records: []
related_items:
  - BUG-032
  - BUG-033
  - BUG-049
  - BUG-050
  - BUG-051
  - BUG-052
  - U-073
  - U-074
  - U-075
  - U-081
  - U-085
  - BUG-053
  - CNTR-MODERNIZATION-006
platforms: []
tags: []
gate_additions: []
id: U-089
title: The owner is told, by one notification, when automatic backups have failed for about a day
pipeline: ''
domain: modernization
requirement_source: bug:BUG-032
updated_at: '2026-12-26T21:08:23.884Z'
resolution: done
updated_date: 2026-12-26
---

# U-089: The Owner Is Told When Automatic Backups Have Failed for About a Day

## Story
As the owner of this private, unpublished SMS Backup+ build (its only user),
I want one notification when automatic backups have failed for about a day,
So that a backup that has stopped does not stay unnoticed, and a short outage does not disturb me.

## What the owner will see

- **When automatic backups fail for about a day:** one notification, "Automatic backups are failing", with the date of the last complete backup for each kind of message. A tap opens the app.
- **When the server or the network is away for a few hours:** nothing, as today.
- **While the failures go on:** nothing more. The notification does not come back until a backup has been complete and a new day of failures has passed.
- **As soon as a backup is complete again:** the notification goes away by itself.
- **When you switch auto backup off:** the notification goes away, and none comes. After a Reset, or when you remove the account, a notification that is already there stays until you tap it, swipe it away or a backup is complete.
- **If you have not allowed notifications for the app:** nothing is shown until you allow them.
- **What it does not tell you:** why the backups fail. Tap "Backup" in the app to see the reason, if the mail server gives one.
- **Backups that never start are not reported,** for example when the phone has had no network, or no Wi-Fi with "Require Wifi" on.
- **If you restart the phone or swipe the notification away,** it does not come back for the same failures.
- **With a schedule of 24 hours** it can take up to about two days.

## Source and scope

The product owner's decisions PO-V (decision appendix, Record 88) and PO-Y (Record 90), both of 2026-12-24; ruling 195 (Record 90), which split this story from U-088; and ruling 196 (2026-12-24). It answers question Q-2 of BUG-032, item 4 (`sdlc/artifacts/stories/BUG-032-automatic-backup-findings-of-the-u-075-reviews.md`), and completes the second half of BUG-051's AC-5.

**Today** the app posts no notification at the end of any run, and nothing observes how an automatic backup ended (F-1, F-2). A wrong password, a revoked permission or a full mailbox stops all automatic backups without a sign.

**Out of scope** (none is an acceptance criterion):
- How a backup fails, is retried or goes on after a refusal: stories U-088, U-081 and U-074.
- What the main screen shows about automatic backups, and the setting "Notifications" (F-7): the later story on the screen (PO-P).
- Backups that never start (limit 1).
- Restores; a new permission, channel, unique work name or schedule.
- The edit of any contract or design (start condition 3; "For the change record").

## Bound decisions

| # | Decision | Source |
|---|----------|--------|
| B-1 | **PO-V: "Yes, after about a day".** "One notification when automatic backups have failed for roughly a day. Short outages stay quiet." | Record 88 |
| B-2 | **PO-Y: "From the first failure".** The clock starts at the first failed automatic backup since the last complete one. The notification comes once that first failure is at least 24 hours old and an automatic backup gives up again; once per stretch of failures | Decision appendix, Record 90 |
| B-3 | **PO-K: "No, run quietly".** Automatic backups run without a progress notification. Beyond the notification of B-1 nothing new is shown | Decision appendix, the row "Progress notification for automatic backups after the fix for BUG-029 (PO-K)" |
| B-4 | A fixed text; the last complete backup for each kind; no server text, folder or account name; a fixed, immutable intent; a partly successful run does not reset the count; the count survives a restart | BUG-051, `review-security.md`, "For the Follow-up Work Item", points 6 and 7. Its "count the day from the last complete success" is replaced by B-2, and its "say so too if notifications are not allowed" is left to the PO-P story (WA-2) |
| B-5 | A backup that could not read the phone's SMS counts as complete | Ruling 195, SC-8 (Record 90) |
| B-6 | The device step stays inside the owner's allowance; no debug-only setting; a blocked channel counts as "not allowed" if that is one check; a failed backup that another app started raises none | Ruling 196 (2026-12-24) |

## Acceptance Criteria

**Terms.** `<start>` is the commit this story starts from; `<end>` is its last commit. Line references are at `001f63c5`. U-085, BUG-049 and U-088 change `BackupWorker.kt` before `<start>`, so every place is located by its text. Paths without a prefix are under `app/src/main/java/com/zegoggles/smssync/`.

- **Kind** = a `DataType`: SMS, MMS, call log. **Refusal** = as in story U-088: the server's final reply to a message's `APPEND` is not `OK`.
- **Attempt** = one execution of `BackupWorker.doWork()`. An attempt **gives up** if it returns `Result.failure()`.
- **Automatic backup** = tag `INCOMING` or `REGULAR`, as in stories U-083 and U-086.
- **Complete** = an attempt of `INCOMING`, `REGULAR`, `BROADCAST_INTENT` or `MANUAL` that did its work and returned `Result.success()`; "nothing to back up" is complete. Not complete are: an attempt with a refusal (U-088, AC-4), a Skip, and an automatic run that ends because auto backup is off (`service/BackupWorker.kt:134`, `:188`), although the last two return success.
- **Gone through** (of a kind, in an attempt) = the attempt queried the kind and went through every row the query returned without a refusal, also if it returned none. A kind is not gone through if it was refused, if it was not queried because the limit per backup was used up before it (`service/BulkFetcher.java:29-33`), or if it was not reached because the attempt ended earlier. The same Term as in story U-088.
- **Failing since** = the stored time of the first failed attempt of a stretch. **Stretch** = the time from there to the next complete backup.
- **Red** = the test fails at `<start>` for the reason given. **Guard** = it passes at `<start>` and must pass at `<end>`. The labels are derived, not run; AC-8 proves them. A test that needs a type that does not exist at `<start>` is first run against a version that does nothing; the plan names those.
- **T** = the time of the first failure. All times come from a clock the test sets (AC-8, IC-4). Auto backup is on unless a row says otherwise.

### A. When

- [ ] AC-1 (the rule; **red**, except the rows marked guard):
  - **Failing since** is stored when an attempt of an automatic backup returns `Result.retry()` or `Result.failure()`, **auto backup is on at that moment**, and no such time is stored.
  - **The notification is posted** when an attempt of an automatic backup gives up, auto backup is on, failing since is 24 hours ago or more, and this stretch has not had its notification.

  | Case | Expected |
  |------|----------|
  | (a) First failure at T; attempts that give up at T + 2 h, T + 4 h … T + 23 h 59 min | nothing (guard) |
  | (b) The next attempt that gives up, at exactly T + 24 h, and in a second case at T + 26 h | posted, once |
  | (c) More attempts that give up on the following days, also after the owner has swiped it away | not posted again |
  | (d) Failures from T; a complete backup at T + 20 h; an attempt gives up at T + 25 h | nothing; failing since is now T + 25 h (guard for "nothing") |
  | (e) After (b): a complete backup; then failures for 24 hours again | posted a second time |
  | (f) Failures from T; at T + 20 h an attempt that stores MMS and calls and is refused for SMS | posted at the first attempt that gives up from T + 24 h on |
  | (g) The last complete backup is five days old; the phone had no network since; the first attempt gives up | nothing: that is the first failure (guard) |
  | (h) An attempt returns `Result.retry()` at T + 25 h and the next one is complete | nothing (guard) |
  | (i) An attempt gives up at T; the process ends; in a new process an attempt gives up at T + 24 h | posted |
  | (j) Failing since lies in the future (the phone's clock was set back) | it becomes the current time; nothing is posted; a note "posted" stays |
  | (k) `INCOMING` fails at T, `REGULAR` gives up at T + 24 h | posted: the two types share one stretch |
  | (l) `REGULAR` runs; auto backup is switched off and the event is handled; the run fails; auto backup is switched on seven days later and an attempt gives up | nothing; failing since is the time of that attempt |

- [ ] AC-2 (what counts as a failure):
  - (a) (**red**) Every reason counts: a refusal, new or already known, a connection error, a login error (`auth_failed`), a missing permission, an unexpected exception. One test for each, through `BackupWorker.doWork()`.
  - (b) (**guard**) None of these stores failing since or posts: a cancelled or stopped attempt; an automatic attempt that fails while auto backup is off; an automatic run that ends because auto backup is off; a `MANUAL` or `BROADCAST_INTENT` attempt that fails, a refused manual one included; a Skip, a failed one included; a restore.
- [ ] AC-3 (what ends a stretch and removes the notification; **red**):
  - (a) A complete backup of any type, a manual one included, removes failing since and the note "posted", and removes a notification that is shown.
  - (b) A Skip and an automatic run that ends because auto backup is off do **not** (they return success, but nothing was backed up).
  - (c) When the settings event is handled while auto backup is off (`App.java:280-291`, `rescheduleJobs()`, `:371-386`), both are forgotten and a shown notification is removed. If auto backup is switched on again later, the count starts at the next failure.
  - (d) A Reset or an account removal (`DataTypePreferences.clearLastSyncData()`) forgets both, and the times of AC-4 (b). It leaves a notification that is shown (AC-3 (a) or a tap removes it).

### B. What it says and does

- [ ] AC-4 (the text; **red**; WA-1):
  - (a) Title: `Automatic backups are failing`. Text: `Last complete backup: SMS <date and time>, MMS <…>, Call log <…>. Open the app and tap Backup to try it.` It names the enabled kinds only, with the names the app has (`DataType.resId`), in the phone's date format, and `not known` for a kind without a stored time. If no kind is enabled (every automatic backup then fails, `service/BackupWorker.kt:556-560`), the first sentence is left out. The whole text can be read in the opened notification.
  - (b) That time is stored per enabled kind at the end of an attempt of any type of backup, if the attempt is complete or gave up **only** because of refusals, and in both cases only for those kinds that it queried and went through to their end without a refusal (gone through). A kind that was not queried, because the limit per backup was used up before it, keeps its older time. An attempt that ended for another reason, and one that will be retried, store none.
  - (c) It contains no server text, folder, account name, address, message text or reason. The texts are new English strings; other languages fall back to them.
- [ ] AC-5 (its form; **red**):
  - (a) On a lock screen that hides private content only the title is shown (private visibility, with a public version that holds the title alone).
  - (b) A tap opens the app's main screen through a fixed, immutable intent of the app, as the backup's notification does (`service/BackupWorker.kt:586-590`), and removes the notification.
  - (c) It is not ongoing, can be swiped away, and has an id of its own; 1 and 2 are the backup's and the restore's (`BackupWorker.kt:612`, `RestoreWorker.kt:718`). It uses the existing channel `App.CHANNEL_ID` (F-4).
- [ ] AC-6 (notifications not allowed; **red**; WA-2): Given that the app may not post (Android 13 and later: the permission is refused; any version: the app's notifications are switched off; Android 8 and later: the channel of AC-5 (c) is blocked), when AC-1 would post, then nothing is posted, no exception leaves the worker, the attempt's result is unchanged, one warning line is logged, and the stretch does **not** count as notified. The first automatic attempt that gives up after the owner has allowed notifications posts it. An error while posting has the same outcome. The channel belongs here if asking for it is one check in the same place (ruling 196); if the plan shows that it is not, this case leaves the criterion with M-33 and becomes limit 7. The app asks for the permission as today, at each start of the main screen while it is missing (F-3); this story adds no other request.
- [ ] AC-7 (still quiet; **guard**): Automatic backups ask for no foreground service, post nothing else, and give the status row no new state. A manual backup's and a restore's progress notifications are unchanged.

### C. Proof and scope

- [ ] AC-8 (failing first, a clock instead of a day, and each new test detects something): No test waits: every time comes from a clock that is handed in (IC-4), and the attempts run through the real `BackupWorker.doWork()` with the type and attempt number set. The new tests are written and run before the production edit, and each result agrees with its label for the reason given. Each injection below is then applied alone, by the protocol of story U-070's plan, section I8, and recorded in `mutation-log.md`. Met when every injection is detected and every new test fails under at least one; a pure guard that no fault of this story can break (AC-7, the restore in AC-2 (b)) is excepted if the plan names it with the reason. No injection is present at a gate, a review or a commit.

  | Id | Injection (one change) | Must fail at least |
  |----|------------------------|--------------------|
  | M-1 | **the notification is posted after the first failure** | AC-1 (a), (g) |
  | M-2 | the limit is 25 hours | AC-1 (b), the case at exactly 24 h |
  | M-3 | failing since is overwritten by every failure | AC-1 (b) |
  | M-4 | **the day is counted anew from a partly successful attempt** | AC-1 (f) |
  | M-5 | the day is counted from the last complete backup | AC-1 (g) |
  | M-6 | "posted" is not stored | AC-1 (c) |
  | M-7 | "posted" is not removed by a complete backup | AC-1 (e) |
  | M-8 | it is posted at a retry too | AC-1 (h) |
  | M-9 | failing since is kept in memory only | AC-1 (i) |
  | M-10 | a time in the future is kept | AC-1 (j) |
  | M-11 | only refusals count | AC-2 (a) |
  | M-12 | the end through the broad `catch` is not seen | AC-2 (a), the unexpected exception |
  | M-13 | a manual failure stores failing since | AC-2 (b) |
  | M-14 | a cancelled attempt stores failing since | AC-2 (b) |
  | M-15 | a complete backup does not remove the notification | AC-3 (a) |
  | M-16 | every `Result.success()` ends the stretch | AC-3 (b) |
  | M-17 | the switch-off does not forget | AC-3 (c) |
  | M-18 | a refused kind gets the time of the attempt | AC-4 (b) |
  | M-19 | the lock-screen version carries the full text | AC-5 (a) |
  | M-20 | "posted" is stored although posting was not allowed | AC-6 |
  | M-21 | an error while posting leaves the worker | AC-6 |
  | M-22 | "automatic" is tested with `BackupType.isBackground()` (also true for `BROADCAST_INTENT`; CNTR-MODERNIZATION-004, Rule 4b warns of it) | AC-2 (b) |
  | M-23 | each type has a stretch of its own | AC-1 (k) |
  | M-24 | Reset does not forget | AC-3 (d) |
  | M-25 | a disabled kind is named | AC-4 (a) |
  | M-26 | the notification uses id 1 | AC-5 (c) |
  | M-27 | the notification does not go away when tapped | AC-5 (b) |
  | M-28 | the setting is not read when a failure is stored | AC-1 (l), AC-2 (b) |
  | M-29 | a complete backup does not remove failing since | AC-1 (d), AC-3 (a) |
  | M-30 | a failed Skip counts as an automatic failure | AC-2 (b) |
  | M-31 | a kind that was not queried gets the time of the attempt | AC-4 (b), with a limit per backup |
  | M-32 | with no kind enabled the first sentence stays | AC-4 (a) |
  | M-33 | the channel is not asked | AC-6, the blocked channel |

- [ ] AC-9 (existing tests): No existing test is edited. If one fails, stop and report before editing it.
- [ ] AC-10 (scope, count, gate):
  - `git diff --name-only <start> <end> -- app/src/main` lists only files of "Affected Code". For `sdlc/artifacts/design`, `sdlc/artifacts/requirements`, `k9mail-vendored`, `gradle`, `settings.gradle`, `build.gradle`, `app/build.gradle` and `app/src/main/AndroidManifest.xml` the same command prints nothing. New preference keys are listed by name in the log. There is no new permission, unique work name, dependency, setting or debug switch.
  - `git grep -h "@Test" <commit> -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"` is recorded at `<start>` and at the end; the difference equals the added tests, each listed by name.
  - `./gradlew --console=plain :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification :app:assembleRelease :app:jacocoTestReport` exits 0 at `<start>` and at the end, with 0 failed tests and no more skipped ones. No coverage floor is lowered and no test is `@Ignore`d. New test helpers either have "Test" in their class name or are named in the log with their lines (BUG-039, item 10).
- [ ] AC-11 (device; orchestrator, after the reviews): The step stays inside what the owner allowed for the virtual device (decision appendix, Record 20, PO-G; ruling 196): app settings may be changed through the app and are put back; no system setting is changed, no permission is taken away, no file or stored value of the app is written from outside, nothing is uninstalled and no app data are cleared.
  - The planner finds the least intrusive way inside that allowance to make an automatic backup give up and to let the notification be seen. The reviewer's proposal, read and not tried: a mail server address that does not exist, set in the app's settings and put back; no password is involved (P-6).
  - **The 24 hours cannot be waited for on a device; they are shown by the tests' clock** (AC-1, AC-8).
  - If the notification is seen, the record gives its text, what a locked screen that hides private content shows, that a tap opens the app and removes it, and that a complete backup removes it.
  - If no way inside the allowance exists, for the whole step or for the notification alone, that part is "not run", with the reason, and AC-4 to AC-6 rest on the tests.

### Integration Criteria

- [ ] IC-1 (one place): AC-1 to AC-3 are evaluated in one place of `BackupWorker.doWork()` that every returned result passes: success, retry, failure, the way through the broad `catch` (`service/BackupWorker.kt:156-164`), and the two ends because auto backup is off. An attempt that ends as a cancellation does not pass it.
- [ ] IC-2 (what it reads): It reads the outcome of the attempt in the app's own form that story U-088 provides (its IC-5), not WorkManager's `Result`, whose output data are restricted to the library's own group, and never an exception's text.
- [ ] IC-3 (nobody else changes): `RestoreWorker.kt`, `WorkerRetry.kt`, `BackupTurn.kt`, `BackupItemsFetcher.java`, `MainViewModel.kt`, `StatusPreference.java`, `mail/transport/` and everything under `scheduler/` are unchanged. The result an attempt returns is the same with and without this story.
- [ ] IC-4 (the clock): The rule gets the current time from outside; production passes the system's time. Nothing in the app, a debug build included, can shorten the 24 hours.
- [ ] IC-5 (the contracts say what the code does): When the story closes, CNTR-MODERNIZATION-004 and -005 hold the sentences of "For the change record" as that record words them, and the code does what they say. Checked by reading.

## Affected Code

| File | Current Behavior | Change |
|------|-----------------|--------|
| `service/BackupWorker.kt` (`doWork()`, `:117-165`; `backUpAtItsTurn`, `:186-195`) | Returns its result from several places; nobody looks at it | IC-1 |
| A new class for the rule and the notification (working name `service/BackupFailureNotice.kt`) | - | AC-1 to AC-6 |
| `preferences/DataTypePreferences.java` (`clearLastSyncData()`, `:315-327`), or a small store of its own | Reset and account removal forget the watermarks and the record | Failing since, "posted", one time per kind |
| `App.java` (`rescheduleJobs()`, `:371-386`) | Auto backup off: `cancelWaitingAutomatic()` | AC-3 (c) |
| The Hilt set-up or `WorkerEngineFactory.kt`, only if the plan injects the class | - | IC-4 |
| `app/src/main/res/values/strings.xml` | - | The texts of AC-4 |
| New test classes under `app/src/test/java/com/zegoggles/smssync/service/` | - | AC-1 to AC-7 |

## Existing Behavior to Preserve

- What an attempt returns and when it is retried (stories U-074, U-081, U-088), one backup at a time (U-086), the end of an automatic run while auto backup is off (U-083).
- Only `MANUAL` and `SKIP` ask for the foreground (U-075); ids, channel and text of the two progress notifications.
- The request for the notification permission at the start of the main screen.
- "Reset" and the account removal end in the app's first run (REQ-MODERNIZATION-020, AC-15).
- No address, message text, server text or credential in a log line, preference or notification.

## Verification Steps

Run Gradle in a shell without `MSYS_NO_PATHCONV`.

1. **Start conditions** (Technical Context). Record `<start>` and the count; run the gate (AC-10).
2. **Failing first (AC-8).** Write the new tests, run them on the unchanged production code, compare each result with its label.
3. **Build in two parts, with a run after each:** the rule and its store (AC-1 to AC-3); the notification (AC-4 to AC-7).
4. **Regression (AC-9).** Run the classes of the backup worker, the refusals (U-088), the retry cap, the cancelled run, the turn, the auto-backup switch, the foreground, the Reset and the status row.
5. **Injections (AC-8)**, one at a time. Read `mutation-log.md`.
6. **End.** Gate and commands of AC-10. Read the production diff for IC-1 to IC-4 and the contracts for IC-5.
7. **Device (AC-11),** by the orchestrator.

## Platform Work Breakdown

| Platform | Scope | Agent |
|----------|-------|-------|
| Android (Kotlin and Java, WorkManager, notifications, Robolectric) | AC-1 to AC-10 | Developer |
| Contract and design text | "For the change record", **before** the plan gates | Orchestrator, Artifact Librarian |
| Device | AC-11 | Orchestrator |

## Technical Context

### Start conditions (each with a stop rule)
1. **Story U-088 is done and committed,** and with it U-085 and BUG-049. If not, stop and report.
2. **U-088 gives what this story needs, in this form:**
   - an attempt with a refusal never returns success, for every type (its AC-4);
   - at the end of an attempt the worker knows, in one place and in a form of the app's own: (1) whether the attempt did a backup (a Skip and a run ended because auto backup is off do not); (2) whether it was successful; (3) which kinds were refused; (4) which kinds were gone through; (5) whether anything else failed; for a success, a retry and a failure (its IC-5, with "gone through" as in the Terms);
   - a refusal that ends an automatic backup returns `Result.failure()` with the reason `message_refused` and the refused kinds (its AC-6).

   The planner reads these three in the code at `<start>`. **If one is missing or has another shape, stop and report;** no agent adapts this story's criteria or derives the refused kinds or the kinds gone through in another way (for example from the stored marks, a log line or an exception's text). Other names alone are no reason to stop; the plan uses the real ones.
3. **The change record for the contracts is `implemented`** before the plan gates. If not, the build does not start.
4. **PO-Y stands, and the working assumptions below have not been overruled.** If one has, the criterion it names is changed first.
5. **WorkManager is still 2.9.1** (`app/build.gradle:155`). If not, F-6 is read again.
6. **No other work item is being built,** and the gate is green at `<start>`.

### Facts established (read at `001f63c5`)

| # | Fact | Source |
|---|------|--------|
| F-1 | The app posts no notification of its own. The only ones are the progress notifications of a manual backup, a Skip and a restore, through WorkManager's foreground request | search for `.notify(` over `app/src/main`: no hit; `service/BackupWorker.kt:124-127`, `:584-606`; `service/RestoreWorker.kt` |
| F-2 | Nothing observes the end of an automatic backup: the screen follows only backups it started. CNTR-MODERNIZATION-004 states it as a known gap | `activity/MainViewModel.kt:128-153`, `:198-215`; the contract, `:356` |
| F-3 | `POST_NOTIFICATIONS` is in the manifest. On Android 13 and later the main screen asks for it in `onCreate` whenever it is missing. The answer is only logged | `app/src/main/AndroidManifest.xml:69`; `activity/MainActivity.java:162`, `:514-525`, `:536-538` |
| F-4 | One channel, id `sms_backup_plus`, shown to the user as "default", normal importance, created at each start of the process from Android 8 on | `App.java:94`, `:245-247`, `:349-355` |
| F-5 | An automatic backup is `INCOMING` or `REGULAR`; both need a network, an unmetered one if "Require Wifi" is on. Without it they do not start, and so do not fail | `service/BackupWorker.kt:168-173`; `scheduler/WorkManagerScheduler.kt:155-160`, `:297-304` |
| F-6 | An attempt that fails for good returns a failure: after the fourth retry, at once for a login error, a missing permission and an unexpected exception. For `REGULAR` WorkManager then waits for the next period and records no failure, so the worker itself must notice it | `service/WorkerRetry.kt:24-32`; `service/BackupWorker.kt:319-322`, `:327-329`, `:160-163`; class file of WorkManager 2.9.1, `WorkerWrapper.handleResult` |
| F-7 | **The setting "Notifications / Background notifications" does nothing.** It is off by default, and its getter has no caller since story U-049 (commit `4b966da2`) removed the old services, which posted background errors only if it was on. Strings such as `notification_general_error` are left over from there | `app/src/main/res/xml/preferences.xml:267-271`; `preferences/Preferences.java:261-263`; `git grep` over `app` |
| F-8 | The app stores no time of a backup. The three watermarks are dates of messages, and the idle row's "Last item backed up" is the newest of them | `preferences/DataTypePreferences.java:67-78`, `:308-313`; `activity/StatusPreference.java:375-388` |
| F-9 | The schedules are 30 minutes, 1, 2 (default), 6 and 24 hours, or never; an incoming backup 1 minute (default) to 1 hour after the trigger, or never | `app/src/main/res/values/arrays.xml:74-106`; `preferences/Defaults.java:15`, `:19` |
| F-10 | A backup whose query for SMS, MMS or calls fails takes nothing of that kind and returns success; the worker cannot tell | `service/BackupItemsFetcher.java:115-122`, `:325-334` |
| F-11 | Test fixtures set the type and the attempt number of a `BackupWorker`; no production code reads the time through a clock that can be set | `app/src/test/java/com/zegoggles/smssync/service/BackupTurnFixtures.kt:120-123`, `AutoBackupOffRunTest.kt:253-258`; `git grep` for `currentTimeMillis` |
| F-12 | A removed account switches auto backup off by storing the value, without the settings event (BUG-033), and calls `clearLastSyncData()` | `activity/fragments/MainSettings.java:80-85` |

### When it comes, for each schedule (computed)
The first failure starts the clock; the notification comes with the first automatic backup that gives up after 24 hours. With a two-hour schedule that is after about 24 to 26 hours. With a schedule of 24 hours and no new messages it is the second failed backup, or, if that one falls just short of 24 hours, the third, a day later. New messages bring it forward, because each triggers a backup.

### Stated limits (accepted; rulings 195 and 196)
1. **Backups that never start are not reported:** no network, "Require Wifi" without Wi-Fi, a schedule "Never" without new messages, Android holding work back, the app force-stopped, the encryption gate. The rule counts failures.
2. **A backup that could not read the phone's SMS, MMS or calls counts as complete** (F-10; ruling 195, SC-8). The date shown for that kind can then be too new, and such a stretch is not reported. The same holds for an MMS whose addresses cannot be read (BUG-053): it is passed over, and the backup counts as complete.
3. **A refused MMS that shares its second with the one stored before it** is lost and the next backup counts as complete (U-088, limit 2; BUG-052).
4. **With a limit per backup set,** a backup that returned success at the limit ends the stretch although more is waiting. A kind it did not query keeps its older time (AC-4 (b)).
5. **After a restart of the phone** a notification that was shown is gone and is not posted again in the same stretch (general knowledge). The same if the owner swipes it away.
6. **After a Reset or an account removal** (F-12) the stretch is forgotten; a shown notification stays until it is tapped, swiped away or a backup is complete (AC-3 (d)).
7. **A channel the owner has blocked** is a limit only if the plan shows that it cannot be asked with one check (AC-6); the notification then counts as posted although nobody sees it.
8. **Android's own backup** copies the app's settings file to a new phone (`app/src/main/res/xml/backup_descriptor.xml` leaves out two other files only), with failing since. The first failure there could then be reported at once.
9. **Until the first complete backup after the update** every kind reads "not known". Failures before the update are not counted; the first failure after it starts the clock.
10. **The phone's clock.** If it was wrong at the first failure (for example years in the past) or is set forward, the notification can come at once.

### Plan obligations
- **P-1.** Show that every returned result passes the place of IC-1, that a thrown cancellation does not, and whether the place stands inside the turn of U-086. If outside, show that two attempts cannot both post or lose a write.
- **P-2.** List the new preference keys with their file, who writes each and in which commit; show that a process that ends between storing "posted" and posting (or the other way round) loses or repeats at most one notification, and say which.
- **P-3.** Say how a test reads posted notifications, on an API level with and one without the permission, and how it switches them off.
- **P-4.** Derive AC-1 for a start that the system stopped (attempt number above 0), for a `REPLACE` of `INCOMING` during its retries, and for a run that waited for its turn.
- **P-5.** Say which kinds count as enabled if the owner changes them during a run, and what AC-4 (b) stores then.
- **P-6.** For AC-11: make the backup give up by a server address that does not exist, set in the app's settings and put back afterwards (the old value is written down first and compared at the end; then a manual backup must end in "Done"). By reading, `checkSettings` then fails with an ordinary connection error (`ImapStore.java:306-315` in the vendored module), if there is at least one unsent message; after four retries, about seven and a half minutes, the backup gives up. No permission is taken away and no system setting is changed. If that does not work, the step is "not run". **This alone does not make the notification appear,** because the first failure is then minutes old and not a day; the plan says whether anything inside the allowance does, and otherwise records that part as "not run".

### Implementation constraints
- No agent calls the external programs `diff` or `cmp` (decision appendix, Record 18). Scratch work stays outside the repository. The developer commits nothing and runs no device step.
- No test starts a backup inside another backup's callback on the same thread (story U-086).

### Placement
Sprint 025, in the order U-085, BUG-049, U-088, **U-089**, U-073 (ruling 195), by the next revision of the sprint plan.

## Scope concerns (ruled)

By ruling 196 of the orchestrator, 2026-12-24. The findings of the independent review (`sdlc/artifacts/build/sprints/sprint-025/review-stories-U-088-U-089.md`) are taken; none is declined.

| # | Question | Ruling |
|---|----------|--------|
| SC-1 | How is the notification seen on a device without waiting a day? | No debug-only setting for a shorter period. The device step stays inside the owner's allowance (AC-11); nothing is written into the app from outside |
| SC-2 | A channel the owner has blocked | Treated like notifications that are not allowed, if that is one check (AC-6); otherwise limit 7 |

The third question, a failed backup that another app started, is WA-4 below.

## The orchestrator's working assumptions, open to the product owner

Each holds until the owner says otherwise. None blocks planning. **PO-Y is decided and not in this list.**

| # | Assumption | The question in plain words | If overruled |
|---|------------|-----------------------------|--------------|
| WA-1 | The text of AC-4 (a): "Automatic backups are failing", the last complete backup for each kind, "Open the app and tap Backup to try it."; only the first line on a locked screen; the app's existing channel, with its normal sound | Is this the text you want? | AC-4, AC-5 |
| WA-2 | While notifications are not allowed for the app, nothing is shown. The later story on the screen (PO-P) says it on the main screen when the app is opened | If you have not allowed notifications, is it enough that the main screen says it later, with the story on the screen? | AC-6, and a criterion for the screen |
| WA-3 | The setting "Notifications / Background notifications", which has no effect today (F-7), does **not** control this notification: it is off by default, so the owner might never be told. Removing or reviving it goes to the PO-P story | Should the notification come although that setting is off? | AC-1, and the setting's text |
| WA-4 | A failed backup that another app started raises no notification and does not count as an automatic failure (ruling 196); a complete one ends a stretch | Should a failed backup that another app started stay without a notification? | AC-2 (b); C-4 of "For the change record" |
| WA-5 | A complete backup of any type ends the stretch, a manual one too: then everything is backed up. If you back up by hand every day, you are not told that automatic backups fail | A complete manual backup also ends the count of failing automatic backups. If you back up by hand every day, you would not hear that the automatic ones fail. Is that what you want? | AC-3 (a): only `INCOMING` and `REGULAR` end a stretch |

## Not Verified

1. Nothing was run for this story. "Red" and "guard" are derived.
2. The end texts of U-085, BUG-049 and U-088: none is built at `001f63c5`. Start condition 2 covers the last.
3. What Android shows on a hidden lock screen, after a restart, or for a blocked channel: general knowledge, partly seen by AC-11.
4. The device step: the server address of P-6 was read, not tried, nor whether changing it has a side effect. By reading, no way inside the allowance is known that makes the notification itself appear.
5. The times under "When it comes" are computed; Android can start automatic backups later.

## Estimation Guidance

Production: one new class of about a hundred lines, one place in the worker, a few keys, one call in `App.java`, a few strings. Tests: about 30 new ones in one or two classes, 33 injections, no edit of an existing test. One or two developer sessions, split as in Verification step 3. The hard part is one place that every result passes (IC-1). The plan's figures govern.

## Hand-overs after this story's commit

1. **BUG-032, item 4:** its AC-4 is met (Q-2). Left for the PO-P story: that a running automatic backup is shown, and that "Done" is shown when the SMS could not be read. Items 1, 3, 5 and 6 are untouched.
2. **BUG-051, AC-5:** its second half is met, together with U-088.
3. **BUG-050, item 6:** the finished line still stays while later automatic backups fail; the notification eases it and does not solve it.
4. **The later story on the screen (PO-P):** the text on the main screen while notifications are not allowed (WA-2); the setting without effect and its leftover strings (F-7).
5. **BUG-052** right after U-088 and this story, if the owner agrees. The question to the owner: "BUG-052 (an MMS with the same second as a stored one can be missing for good) right after these two stories?" Until then limit 3 stands.
6. **U-073:** after the libraries are raised, that a failed attempt still passes the place of IC-1.

## Supporting Documentation

- Story U-088 (`sdlc/artifacts/build/sprints/sprint-025/U-088-a-refused-message-holds-back-only-its-own-kind-and-the-owner-is-told.md`): AC-4, AC-6, IC-5.
- BUG-032, item 4 and its questions; BUG-051 and its folder `sdlc/artifacts/build/sprints/sprint-025/BUG-051/`: `review-security.md` (SR-1 and "For the Follow-up Work Item", points 6 and 7), `expert-depth-check.md` (point 3).
- Decision appendix `sdlc/artifacts/build/feasibility/U-062/thunderbird-mail-libraries-feasibility-analysis.md`: Records 20 (PO-G), 87, 88, 89 and 90. Ruling 196 (2026-12-24).
- The independent review of this story and U-088: `sdlc/artifacts/build/sprints/sprint-025/review-stories-U-088-U-089.md`.
- Stories U-074, U-075, U-081, U-083 and U-086. No approved requirement covers a notification about failed backups; REQ-MODERNIZATION-001 asks only for the permission and its request.

## Integration Contract References

CNTR-MODERNIZATION-004 v6 (`sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md`; U-088's change record raises it first) and CNTR-MODERNIZATION-005 (`sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-005-backup-broadcast.md`). CNTR-MODERNIZATION-006 does not change: a notification is not a state of the screen, and its sentence "Automatic backups are not shown" (`:186-189`) stays true. **This story edits none of them.** They change by change record before the plan gates.

### For the change record

| # | Clause today | Change |
|---|--------------|--------|
| C-1 | CNTR-004, Error Handling: nothing on telling the owner | New bullet: "One notification after a day of failures. The first attempt of an `INCOMING` or `REGULAR` backup that ends in a retry or a failure starts a stretch; a complete backup of any type ends it. When such an attempt returns `Result.failure()` and the stretch is 24 hours old or more, the worker posts one notification, once per stretch. A partly successful attempt does not end a stretch. A failure is counted only while auto backup is on. If the app may not post, nothing is posted and the stretch stays open for it. The attempt's result does not depend on it." |
| C-2 | CNTR-004, "Known gap" (`:356`): "the end of any other run (`INCOMING`, `REGULAR`, `BROADCAST_INTENT`) is not observed. No story owns this gap." | "… is not observed by the screen; the worker itself counts the failures of `INCOMING` and `REGULAR` (see above)." The rest of the gap stays, as U-088's change record has left it |
| C-3 | CNTR-004, Rule 4b (`:341`) | Added: "The switch-off also ends the stretch of failures and removes its notification." |
| C-4 | CNTR-005, Error Handling (`:214-219`): a failed backup "is surfaced through the app's own notification/state channels …"; "Whether such a failure raises a notification is an open decision, BUG-032, item 4." | "It raises none (story U-089, WA-4; ruling 196): the notification counts `INCOMING` and `REGULAR` only. A complete backup that a broadcast started ends a stretch." Nothing a sender can observe changes |
| C-5 | DES-MODERNIZATION-005, Design Validation (table from `:380`) | A row for C-1: the cases of AC-1 with a clock that is set |
| C-6 | Version lines and changelogs of CNTR-004 and -005 | CNTR-004: the version after U-088's (8 if that one is 7), additive. CNTR-005: its clause changes in place; nothing a sender can observe changes |

## Implementation Notes
<!-- Added by agents during build -->

**Orchestrator note, 2026-12-26, at the start of this story: ruling 230.** Story U-088 is done and committed (code `83d6272f`, close `839f90fb`), and with it U-085 and BUG-049. The contracts this story's change record starts from are CNTR-MODERNIZATION-004 version 8 and CNTR-MODERNIZATION-005 version 1 (CR-025, closed out). 1164 unit tests; the gate was green on this code in the end gate of story U-088 and in QA's own run. WorkManager is 2.9.1 (`app/build.gradle:155`, read).

**Ruling 230 (orchestrator):** (1) **Start condition 2 holds, read with ruling 223 (1) of story U-088.** Read by the orchestrator in `service/BackupWorker.kt` at `83d6272f`: `BackupWorker.attempt` is a `BackupAttempt` with `didBackup`, `successful`, `refused`, `goneThrough` and `failedOtherwise`; a refused attempt returns `Result.failure()` with the reason `message_refused` and `refused_kinds`. "An attempt with a refusal never returns success" is true of a pass; a run can succeed in one case, when its first pass noted a refusal, then met a refused XOAUTH2 login, and its second pass offered every kind again and the server took all. That attempt is complete in this story's sense: `successful` is true and `refused` is empty for it. This is no other shape of what the story needs; the planner reads it and says so. (2) **"Gone through" is read as story U-088 built it:** in a pass that ended without another failure. The Term in this story's text has the same words added; the addendum of 2026-12-26 in the Notes says what else the planner must find. (3) **The two questions the addenda of 2026-12-25 raise are not decided by the plan:** attempts that the system stops or that hang count for nothing (BUG-049's addendum), and an SMS store that gives fewer rows than it announces lets every backup count as complete (U-085's addendum; bound decision B-5). **The plan builds the rule as PO-Y and B-5 have it and names these cases among the story's limits;** it also states, as an option with its cost, a rule that does not count failures (no automatic backup has been complete for about a day although one was due). A change of PO-Y or B-5 is the product owner's; the owner is asked, and nothing waits for the answer. (4) **Contract versions:** CNTR-MODERNIZATION-004 goes to version 9 (the story's C-6 was written when U-088's version was open); CNTR-MODERNIZATION-005 changes in place. (5) **The working assumptions WA-1 to WA-5 stay working assumptions;** the planner marks each place where one decides something. Story U-088's own assumptions WA-3 and WA-4 (a backup that another app started is a quiet one; a known refusal fails at once at its first attempt) are open too, and this story builds on what is built. (6) **From story U-088's build, binding for this plan:** every expected failing set says what it rests on, and an injection whose fault can disturb a shared fixture or a later case of the same test is looked at for that (U-088's M-14 stopped the build: rulings 226 and 227); a test with several cases is seen failing at its first failing line only, so a case that must be proven has a test of its own or is named as one that only passes; every step has its repeat as a command; the decision table's rows do not answer one run in two ways (ruling 225); the plan's sentences and the planned code comments say what the code does and no more.

**Orchestrator note, 2026-12-26, on the plan (`U-089/plan.md`, blob `d1d6248d`): ruling 231.** The plan gives PASS: one place that every returned result of `doWork` passes (`doWork` keeps its old body in a private function and hands the attempt to a new class, `BackupFailureNotice`, while the run's job is active), five new stored keys, 56 new tests (45 fail first, 11 guards; 1164 becomes 1220), 40 injections, 45 Gradle runs in three sessions. Its code, tests and every injection were compiled outside the app; **no test of the app was run for it.**

**Ruling 231 (orchestrator), on the plan's scope concerns:** (1) **SC-1: option (a).** The place asks one thing of WorkManager's `Result`: whether it equals `Result.retry()`. IC-2's reason stands (the output data are not read); the attempt's record is not widened at three places of story U-088's code. (2) **SC-2: option (a).** A result returned while the run's job is cancelled counts for nothing, a success too: WorkManager does not apply it, and the next backup that is complete ends the stretch. AC-3 (a) is read so. (3) **SC-3: option (a).** AC-1 (i) is shown by one `commit()` before the attempt returns and a second worker that posts from the stored time; no test ends a process. M-9 is the fault "written with `apply()`". (4) **SC-4:** the four injections M-12, M-16, M-23 and M-30 in the form the design allows, each named in the log. (5) **SC-5: option (a).** 56 tests, 40 injections and 45 Gradle runs, in place of the story's estimate: one case, one test. (6) **SC-6: option (a).** No new test for the restore and for AC-7; the end gate's numstat and search and the existing foreground tests stand for them, and the log says so. (7) **SC-7: option (a).** `FailureNoticeSwitchOffTest` stands in the root test package beside `AppSettingsEventTest`; "Affected Code" is read with it. (8) **SC-9: option (b).** The orchestrator runs `:app:lintDebug` once after the build's end gate and before the reviews, outside the developer's sessions and outside the gate, and reads the lines for `BackupFailureNotice.kt`; a finding there is a correction by an amendment before the commit. (9) **SC-8, SC-10 and SC-11 are the product owner's:** the text at a refusal (the kinds that were gone through show the time of the attempt that posts); a day of failures of which no attempt gives up is not reported; the rule that counts starts instead of failures. The plan builds as the story has it and names them; the owner is asked. (10) **The change record is CR-026.** CNTR-MODERNIZATION-004 goes to version 9; CNTR-MODERNIZATION-005 and DES-MODERNIZATION-005 change in place. The blobs the plan's start check needs come with an amendment after the record is applied.

**Orchestrator note, 2026-12-26, on the draft of CR-026: ruling 232.** The record's author held the plan's proposed sentences against the plan's code and did not take them in several places (its section "Against the plan's proposed texts"); it names nine scope concerns.

**Ruling 232 (orchestrator), on CR-026's scope concerns 1 to 9:** (1) **The plan's test C24 is wrong as written, and the plan is amended before the build.** Read by the orchestrator in the plan's text: the helper `aDayOfFailures()` lets an attempt give up at T + 25 h and asserts the notification "@T+25h"; C24 calls it and then expects "shown=… @T+24h since=T+0h told=true". On the complete change the notification shown is that of T + 25 h, so C24 would fail in the first whole-suite run. The plan's author corrects the expected value with the amendment after the plan gates, and reads every expected value of every planned test again against the bench's helpers: the author's model of the rule did not find this one. (2) **The switch-off forgets the stretch with `apply()`:** a process that ends before the file is written keeps the old stretch. It stays in the contract as a limit that is reasoned by the record's author; the plan's author confirms or corrects it in the amendment, and the depth check judges it. (3) The product owner's three open points (the plan's SC-8, SC-10, SC-11) stand in the contract as unanswered. (4) A failure before the attempt has begun its work is not counted; the contract names it. For an automatic backup only an unexpected exception before the attempt's record begins can be one (the record's reading). (5) CNTR-MODERNIZATION-005's sentence that a failure "is surfaced through the app's own notification/state channels" stays; its bracket says that this is not met for a backup another app started, by working assumption WA-4. It is reworded when the product owner has answered WA-4. (6) CNTR-MODERNIZATION-006 is not edited by this record; its two places that can be read for more go to the documentation pass. (7) The second half of this story's limit 2 (an MMS whose addresses cannot be read; BUG-053) stays in the story and is not in the contract's limit. (8) Where the record narrows the story's wording of C-1, the record's words govern. (9) The record's further edit of DES-MODERNIZATION-005 (a bracket) is taken; three older incomplete sentences of that design go to the documentation pass.

**Orchestrator note, 2026-12-26: CR-026 is implemented before the plan gates; ruling 233.** Three review passes: PASS with four Shoulds; FAIL on one clause; PASS. CNTR-MODERNIZATION-004 is version 9 (blob `3ebbbe87`), CNTR-MODERNIZATION-005 `dc4d4fa2`, DES-MODERNIZATION-005 `dfd37397`.

**Ruling 233 (orchestrator):** **the clause on a failed write of the note "posted" is struck from the contract.** The record's second round had added, at the reviewer's own suggestion, that a failed write lets the notification be posted once more. The reviewer then read the platform's settings store (API levels 34 and 36.1; not read by the orchestrator): a failed write leaves the value in memory, so a process that lives on posts nothing more. The clause was untrue as worded, and a narrowed form would state platform behaviour that nobody has read for the other levels. "Once per stretch" has two exceptions in the contract, both reasoned and run by nobody: a process that ends between the post and the note, and an attempt that has read the stretch while Reset forgets it. The reviewer's wish for a clause on BUG-053 in limit (7) stays declined until somebody has read the converter (ruling 232 (7)).

**Orchestrator note, 2026-12-26, on Amendment A1 of the plan (blob `e87962b8`, its tool `ef85fc3d`), written before the plan gates: ruling 234.** The plan's author corrected the test C24, read all 56 tests' expected values and the 187 values of the tool again (only C24 was wrong; the first text's claim that a script had held the model against the test text was untrue and is replaced), reworded 23 comments of the planned main code and 5 of the test code to the contract's words without changing a statement, set the start check to CR-026's status and three blobs, ran CR-026's eighteen close-out searches on a clone, and added one assertion (the notification is set to alert once) with an injection: 56 tests, 41 injections, 46 Gradle runs in three sessions.

**Ruling 234 (orchestrator):** (1) **The plan's SC-12: option (a).** The planned test N12 reads that the notification is set to alert once, and injection M-41 proves the assertion. CR-026 and DES-MODERNIZATION-005 as applied say that no planned test shows it and that it is read in the code, and the record's close-out expects 40 injections: **CR-026 gets an addition before its close-out** (its close-out texts Z-3 and Z-6 and the design's row), which the story's close needs in any case for the words of the device step and of the reviews. Until then the two documents say less than the tests will show, under their marks of open code. (2) **Limit (11) of the contract's bullet is confirmed by the plan's author against the planned code,** with two additions for the same addition of CR-026: the stretch that such a process end keeps is forgotten after all by the next settings event that is handled while auto backup is off, by a complete backup, or by Reset; and if the write of the setting itself is lost too, the old stretch goes on while its notification is gone. Both are reasoned; what a settings file holds when a process ends after a deferred write is general knowledge, read in no class file. (3) The plan's further corrections stand: each process end between the post and the note brings one more post (not "at most one repeat"); an exception before the attempt's record begins is not counted, and no test makes one.

**Orchestrator note, 2026-12-26, on the plan gates' first round (plan blob `e87962b8`, base `29db9ff8`): ruling 235.** Contract verification: PASS (111 sentences, none untrue; three Shoulds in the plan's words). Plan review: PASS (all 41 injections' failing sets derived independently and equal to the tool's; one Should). Depth check: FAIL on one sentence (B-1), the design holds. The depth check also ran, outside Gradle in a scratch clone, the 56 planned tests (all pass on the complete change; 45 and 17 fail in the two earlier states, as planned), all 41 injections (all match) and the 1164 existing tests (1161 pass, 2 skipped; `AppTest.shouldGetVersionCode` fails by that set-up and fails there without the change too), and a model of the rule over 2.79 million events. The first instances of all three gates had stopped on a usage limit before they wrote anything; these are new instances.

**Ruling 235 (orchestrator):** (1) **B-1 is right: limit C is untrue as worded,** in the plan (3.7, 3.8, SC-10) and in limit (3) of CNTR-MODERNIZATION-004's bullet. Read by the orchestrator: the content trigger is periodic work of at least 15 minutes (`WorkManagerScheduler.kt:126`, `:226-238`); its worker enqueues one `INCOMING` with `REPLACE` after the owner's delay (`:157-163`; `BackupTriggerWorker.kt:68`); the retries wait 30, 60, 120 and 240 s (`WorkerRetry.kt`), so with the default delay of 1 minute an attempt gives up about 8.5 minutes after the trigger plus the time of its five attempts, before the next trigger can replace it, unless the attempts last about 78 s or more each. The true limit has two cases, both only with the regular schedule "Never" and messages that keep coming: slow attempts of that length; and a delay of 30 minutes or 1 hour, with which each trigger replaces the backup before it starts, so that nothing runs and nothing fails. (2) **The plan is amended in words (Amendment A2); no code, test, injection, tool or blob of the tool changes.** The contract's limit (3) is corrected by the addition to CR-026 at the close, not now: the build's start check and end check compare the three documents' blobs, the bullet stands under its mark of open code, and no step of the build rests on that limit. The developer's brief says so. (3) **S-1 of the depth check is a stated limit:** a backup that finds nothing to send asks no server and is complete by this story's Term, so it ends a stretch; if the waiting messages are deleted on the phone while the server still refuses, a shown notification goes away. It goes into the plan's limits, into CR-026's addition, and to the product owner with B-5. (4) **The other findings are taken as text:** the contract verification's S-1 (the job is asked once; a cancel after that is not seen and the result is counted), S-2 (what the count writes) and S-3 (the device record's words, and a form for a step that was not run); the plan review's S-1 (SC-12 is ruled by 234; CR-026's addition stays out of `sdlc/artifacts/design` until I6 is saved); the depth check's C-1 to C-5; the Coulds of the other two where they make a sentence truer. The eight places of CR-026 and DES-MODERNIZATION-005 that the contract verification lists go to the addition at the close. A finding that would change the tool is not taken and is named (the depth check's C-4 for the two comments). (5) What the depth check ran outside Gradle is cited as that, not as the build's result: the build's runs decide. (6) **The second round** is the depth check's alone, limited to B-1, S-1 and what the amendment changed; the other two verdicts stand, because no code, test or tool changes. (7) **For the product owner, corrected:** the orchestrator had put limit C to the owner in the untrue form ("messages arrive every few minutes and each new trigger replaces a backup that is still retrying") and puts it right.

**Orchestrator note, 2026-12-26: the plan gates are passed; ruling 236.** Contract verification and plan review: PASS at the first round. Depth check: PASS at its second, limited round, on Amendment A2 (words only).

**Ruling 236 (orchestrator):** (1) The depth check's P2-1, P2-2 and P2-3 are corrected in the plan by the orchestrator, four sentences of Amendment A2 and of section 3.7: after a settings event the newly registered content trigger can run at the next message, without a wait of 15 minutes; an upload must last about 78 s (54 s) to count as slow; the 30 s for connecting begin once the server's name has been found. The tool taken out of the plan is unchanged (`ef85fc3d`). (2) No gate is run again for it. (3) P2-4 (limit E's two ways without a deletion were run by the depth check) and its observation (login data on a direct transfer to a new phone, BUG-042) go into the addition to CR-026 at the close.

**Orchestrator note, 2026-12-26, after the build, lint, the two reviews and the check on a device: ruling 237.** The build is complete: 46 Gradle runs in three sessions, no repeat, no stop, no row of the decision table fired; at the end gate 1220 tests, 0 failures, 2 skipped; 41 injections, each matching; every one of the 56 new tests seen failing at least once. Lint (`U-089/evidence/lint.txt`): no new issue, none for the new class. Code review: PASS (3 warnings). Security review: PASS (3 Low). The check on a device (`U-089/evidence/device-check.txt`): the count's beginning and its end were seen in the log under the real WorkManager; no notification came for an outage of ten minutes; an ordinary automatic backup wrote no line of this story. The notification itself was seen by nobody.

**Ruling 237 (orchestrator):** (1) **The code review's W-1: the texts stay, as ruled before the build (ruling 235 (4)).** Read by the orchestrator (`BackupFailureNotice.kt:115-123`, `BackupFailureCountTest.kt:30`, `BackupFailureTestBench.kt:38-39`; the others as the review gives them): each is inaccurate in an edge case only, no behaviour rests on them, and this story has no criterion on comments. A change now would part the committed files from those that the 46 runs name. They go to BUG-039 as an item, for the next edit of these files. (2) **W-2 goes to the same item:** no test shows that a complete backup removes a notification that has no stretch (after a Reset); five of the six pieces that the privacy test forbids were never seen failing. The closing note names both. (3) **W-3 and the security review's S-3:** the log's entry on two attempts that end at the same moment gives a reason of process; an orchestrator's addendum in the log names the depth check's run (1,750 rounds outside Gradle, one noted post in each) and keeps the claim as not verified by the build. (4) **The security review's S-1** (Android's backup copies the note "posted" too, so that the first failures on a new phone can go unreported) goes into the contract's limit (8) by CR-026's addition; **S-2** (a mail server or somebody on the path can keep the notification from coming; its absence is no proof that backups work) is accepted, belongs to BUG-056 and to the product owner's question on the rule, and is named in the closing note. (5) The covered line of package `service` beyond the plan's figure is one of a test fixture (`LateVisibleSmsFixtures.kt:382`, by the code review). (6) The security reviewer started `./gradlew --version` once against its brief and reported it; nothing in the build folders is newer than before that call by its reading.

**Orchestrator, closing note, 2026-12-26: ruling 238.** The story is built (code commit `e3c39fe0`), reviewed, checked on a device as far as the owner's allowance goes, and validated (QA: PASS; its own executed gate run 1220 tests, 0 failures, 2 skipped; of 16 criteria 8 met as written and 8 by a ruling's reading or as far as due). CR-026's close-out is applied (25 edits in three documents; no note of open code is left).

**Ruling 238 (orchestrator), for the close:** (1) **CR-026's addition had again said more than is known, in the sentence that was to correct limit (3):** "a connection that fails at once is reported" holds for the delays of 1 and 3 minutes only. Cured; the review's second Blocker (a list of what has only passed was not complete) too. (2) **AC-10's commands with the end commit,** run by the orchestrator at `e3c39fe0`: `git diff --name-only b0105ea6 e3c39fe0 -- app/src/main` lists five files, all of "Affected Code"; for the design, requirement, vendored, build files and the manifest it prints nothing; no existing test file is changed; 1220 `@Test` annotations, 1164 at `b0105ea6`. (3) **Not proven by a failing test, kept here so that the PASS is not read for more:** a complete backup removes a notification that has no stretch (after a Reset); an `INCOMING` attempt, a login error, a missing permission or an unexpected exception that posts after a day (that each begins the count is tested; the way to the post is one for all, by reading); five of the six pieces the privacy test forbids; the private visibility; that nothing is noted when the post fails. BUG-039, item 13. (4) **Seen by nobody:** the notification on a screen, a locked screen or a watch; a real day of failures; a refused permission on Android 13 and later; a process that ends between two writes. (5) **No notification is no proof that backups work** (the security review's S-2): attempts that hang or that Android stops count for nothing (BUG-056). (6) **Open for the product owner, none of them blocking:** the working assumptions WA-1 to WA-5 as built; the text at a refusal (SC-8); limit (3) in its corrected form (SC-10); whether a rule that asks "has an automatic backup been complete within about a day although one was due" is wanted (SC-11), which would also cover limit (1); whether a backup that could not read the phone's messages, or that found nothing to send, may end the count (B-5, limits (2) and (13)).

## Review Findings
<!-- Summarized from workspace artifacts -->

- **Plan gates** (`U-089/plan-review.md`, `contract-verification.md`, `expert-depth-check.md`): the plan had been amended before them (A1: a wrong expected value found by the change record's author; the contract's words). Contract verification PASS and plan review PASS at the first round; depth check FAIL on one sentence (limit C), PASS at a second, limited round after Amendment A2 (words only). The depth check ran the planned tests, all injections and the existing suite outside Gradle, a model of the rule over 2.79 million events and two attempts at once (1,750 rounds). The first instances of all three stopped on a usage limit before they wrote anything.
- **Build** (`U-089/implementation-log.md`): 46 Gradle runs in three sessions, no stop, no repeat, no row of the decision table fired. Red run 45 of 56 as planned; the complete change 1220 tests, 0 failures, 2 skipped; 41 injections, each matching; every one of the 56 new tests seen failing at least once.
- **Lint** (`U-089/evidence/lint.txt`): one run by the orchestrator; no new issue, none for the new class.
- **Code review** (`U-089/review-code.md`): PASS, no blocker. W-1 (texts inaccurate in edge cases): stay by rulings 235 (4) and 237 (1), BUG-039 item 13. W-2 (two things no failing test shows): closing note, BUG-039 item 13. W-3 (the log's reason for a claim not probed): the log's addendum.
- **Security review** (`U-089/review-security.md`): PASS; nothing above Low. S-1 (a copied note "posted" silences a new phone): the contract's limit (8). S-2 (a server or somebody on the path can keep the notification from coming): BUG-056 and the owner's question on the rule. S-3: the log's addendum.
- **QA** (`U-089/qa-results.md`): PASS; 16 criteria, 8 met as written, 8 by a ruling's reading or as far as due; its own executed gate run green (1220, 0, 2).
- **Device** (`U-089/evidence/device-check.txt`): the count's beginning and end seen in the log under the real WorkManager; no notification for an outage of ten minutes; settings put back. The notification itself was not seen.
- **Change record:** CR-026 (three rounds and three review passes before the build; an addition at the close with three replaced and sixteen new close-out edits, reviewed twice).

## Notes

**Where the sources differ, and which one this story follows.**
- The security review counts the day from the last complete success. PO-Y counts from the first failure after it. Counted from the last success, a phone without network for two days would report its first single failure.
- BUG-032 suggested a notification "only on failures that need the user". PO-V, the later decision, counts every failure that lasts about a day.

### Addendum of 2026-12-25 (from the close of story U-085)

For the planner, from U-085's plan (section 11) and its security review (S-1):

- `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt` has the blob `2d479c4dfea36440e6fa84eff57e4faa7d973400` since U-085; the lines below `:309` moved up by two. F-10's line references (`service/BackupItemsFetcher.java:115-122`, `:325-334`) moved: that file changed by 119 added and 35 removed lines (blob `e8e8585eb355dd40b767cd14ccbc59b6f63173c5`); read them again.
- **A read of the phone's SMS that ends early is a further way into B-5's state** (a backup that could not read the SMS counts as complete): the run takes no SMS and ends in success, so it counts as complete for this story.
- **A question this raises, for the plan to state and, if it changes B-5, for the product owner:** if a phone's SMS store announced more rows than it gives at every read, SMS backup would stand still while every run reports success, and by B-5 and limit 2 this story's notification would never fire. U-085's plan (R1) named this story as the place where the owner would learn of it; as the story stands, that is not so. No such phone is known. A cure the security review names: a mark in the worker's result when SMS were left to the next backup, which the count of this story can read (BUG-032, item 4, addendum of the same date). Whether such a run counts as a failure after about a day is B-5's question again.

### Addendum of 2026-12-25 (from the close of BUG-049)

For the planner. BUG-049 is done (code `0846512f`); `service/BackupWorker.kt` has the blob `e0f4b4fafd5f44c11405839e43571ca33f04bad2`.

- **A class of runs that nothing counts (BUG-049's security review, S-2; its contract verification, S-4).** An automatic backup that waits in the mail library until Android stops its job now ends as a **cancellation** at every attempt (before, it kept the turn; now the cancel closes its connections and the run ends cancelled). As this story is written it counts no cancelled or stopped attempt (AC-2 (b), IC-1), and none of its stated limits covers this. The class is wider than a hung server: a read under way on an encrypted connection, an upload whose go-ahead the server repeats, answers that come just inside every time limit, an upload that lasts longer than the time Android gives a job (it is cut at each stop and begun again at each start), and a backup that waits behind another for as long. And a backup that hangs where no cancel reaches it (CNTR-MODERNIZATION-004, Rule 9, limits (1), (6) and (9)) returns no result at all. **The plan either adds a rule that does not count failures** (for example: no automatic backup has completed for about a day although one was due) **or names these cases among the story's limits; if that changes a bound decision, the product owner is asked.**
- A run that meets the answer limit of 300 s without a cancel is a failed attempt under the retry cap and is counted as a failure is today.
- Where a hang ends only with the app's process, the owner's remedy is to force-stop the app and back up again (CNTR-MODERNIZATION-004, Rule 9); this story's notification is the only place where the app could say so.
- A class that wraps a mail transport must pass `close()` on (see U-088's addendum of the same date).

### Addendum of 2026-12-26 (from the close of story U-088)

**Story U-088 is built** (code commit `83d6272f`; CR-025; rulings 221 to 228 in its notes). What this story must find, and what differs from what the story's text of 2026-12-24 may assume:

1. **The contracts:** CNTR-MODERNIZATION-004 is version 8, with a bullet on a refused message in Error Handling (what the run does; the results for a manual and a quiet backup; "The marks"; numbered limits) and a changed known gap on the failure reason. This story's change record starts from version 8.
2. **What an attempt knows of itself (story U-088's IC-5):** `BackupWorker.attempt`, a `BackupAttempt` with `didBackup`, `successful`, `refused` (the kinds refused **in the last pass**, each with the server's filtered text or null), `goneThrough`, `failedOtherwise`, `knownAtStart`. Valid when `doWork` returns a result; it says nothing of a cancelled attempt. **After a second pass has begun (a refused XOAUTH2 login and a renewed token), `refused` holds only what that pass noted;** a mark the first pass wrote stays in the settings.
3. **"Gone through" means: in a pass that ended without another failure** (ruling 223 (2)). A kind whose rows were all done before a connection error ended the pass is not gone through and keeps its mark. A pass with a refusal never ends in success; **a run can, in one case:** a first pass that noted a refusal, then a refused login, then a second pass that offers every kind again and succeeds.
4. **The marks:** three boolean settings, `backup_refused_SMS`, `backup_refused_MMS`, `backup_refused_CALLLOG` (`DataTypePreferences.getRefused()`, `markRefused()`, `clearRefused()`); written with `commit()` at the refusal; read once when a run begins its work, after the wait for its turn; removed when a pass has gone through the kind, by Reset and by the removal of the account. **A kind that is switched off keeps its mark** until it is switched on again and gone through (or Reset, or the account's removal). No mark keeps a kind out of a run.
5. **The result of a refused attempt:** the reason `message_refused` (`BackupWorker.REASON_MESSAGE_REFUSED`), `refused_kinds` (`KEY_REFUSED_KINDS`: `DataType` names in the worker's order, joined by commas), `refused_text` (`KEY_REFUSED_TEXT`: the filtered text of the first refused kind; absent when that kind had none). A manual backup fails at once; every other backup retries at attempts 0 to 3 and fails from attempt 4 on, but fails at once at attempt 0 when every refused kind was marked when it began. The last rule and `BROADCAST_INTENT` as a quiet backup are the orchestrator's working assumptions WA-4 and WA-3, open to the product owner.
6. **Until this story, nothing but a manual backup tells the owner of a refusal,** and the date on the idle row moves while a kind is held back (working assumption WA-2).
7. **The filtered text is stored with a failed `INCOMING` or `BROADCAST_INTENT` backup too,** where nothing shows it (the security review's S-5; BUG-061, item 5): this story decides whether it reads the text there.
8. **A sentence of the loop's comment for this story to reword** when it edits `BackupWorker.kt` (ruling 228 (1); the code review's W-1): the older paragraph at `:358-366` says that an exception of the upload "propagates out of the loop"; the paragraph behind it says what a refusal does since story U-088.
9. **Tests:** 1164 unit tests. Fixtures of story U-088 that this story can use: `RefusingTestTransport` and `RefusedTestAttempt` (in `RefusedBackupResultTest.kt`). QA's note: a test with several cases is seen failing at its first failing line only; `BROADCAST_INTENT` as a quiet backup has passed in the tests and was not seen failing by itself.
10. **Not shown by anything:** a refusal by a real mail server, on a device, over TLS or under the real WorkManager; what WorkManager does with a failed periodic work was read in its class files by the security review of story U-088 (S-5: it sets the state, resets the attempt count, counts the period and stores no output) and by the depth check of its plan, not run.
