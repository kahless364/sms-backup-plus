---
type: story
status: done
sprint: '025'
artifact_type: user-story
priority: medium
complexity: medium
parallel_eligible: true
iteration: 1
requirements:
  - REQ-MODERNIZATION-020
design_docs:
  - DES-MODERNIZATION-009
  - DES-MODERNIZATION-005
integration_contracts:
  - CNTR-MODERNIZATION-007
  - CNTR-MODERNIZATION-004
  - CNTR-MODERNIZATION-006
dependencies:
  - BUG-051
  - U-086
  - U-085
  - BUG-049
change_records: []
related_items:
  - BUG-032
  - BUG-036
  - BUG-039
  - BUG-045
  - BUG-050
  - BUG-052
  - BUG-053
  - U-073
  - U-074
  - U-075
  - U-081
  - U-083
  - U-089
  - CR-021
platforms: []
tags: []
gate_additions: []
id: U-088
title: A message the mail server refuses holds back only its own kind, and the screen gives the server's reason
pipeline: ''
domain: modernization
requirement_source: bug:BUG-051
updated_at: '2026-12-26T13:51:52.622Z'
resolution: done
updated_date: 2026-12-26
---

# U-088: A Message the Mail Server Refuses Holds Back Only Its Own Kind, and the Screen Gives the Server's Reason

## Story
As the owner of this private, unpublished SMS Backup+ build (its only user),
I want a message my mail server refuses to hold back only messages of its own kind, and to read the server's reason after a manual backup,
So that one refused message does not stop the rest of my backup, and I know what to do about it.

## What the owner will see

| | Today | After this story |
|---|-------|------------------|
| The server refuses an SMS | All later SMS, all MMS and all call-log entries wait | Only that SMS and the later SMS wait; MMS and calls are backed up |
| The server refuses an MMS | Later MMS and all calls wait | Only that MMS and the later MMS wait |
| You tap "Backup" and the server refuses a message | About seven and a half minutes of retries, then "Error during backup/restore: Error" | The other kinds are backed up, then the backup ends at once with the kind of message and the server's own words, for example "Mailbox is full". You can tap "Backup" again |
| An automatic backup is refused | Nothing | Nothing yet. It keeps trying quietly, less often than today; story U-089 tells you when automatic backups have failed for about a day |

The app never skips a message on its own. A refused message is tried again by every backup until the server takes it (one exception below).

- If the connection also fails during the same backup, the app retries as it does today, and the screen may then say only "Error", without the server's reason.
- If you set a limit per backup, a refused message can still hold back the other kinds, because the waiting messages use up the limit.
- An MMS that is refused and has the same second as the MMS before it is not tried again and is missing from the backup without a sign, until BUG-052 is fixed.

## Source and scope

The product owner's decisions PO-U and PO-W (decision appendix, Record 88) and PO-X (Record 90), all of 2026-12-24, and the rulings 195 (Record 90) and 196 (2026-12-24). This is the follow-up of BUG-051 (`sdlc/artifacts/build/sprints/sprint-025/BUG-051-a-message-the-mail-server-refuses-is-counted-as-backed-up.md`), of whose AC-5 it builds the second half together with story U-089. Until ruling 195 the two were one story.

**Out of scope** (none is an acceptance criterion):
- The notification: story U-089 (`sdlc/artifacts/build/sprints/sprint-025/U-089-the-owner-is-told-when-automatic-backups-have-failed-for-about-a-day.md`).
- Skipping a message, or judging from the server's words whether a refusal is for good (options (ii) and (iv) of BUG-051's plan, section 2; not chosen).
- The restore, and everything of the later story on what the screen shows (PO-P).
- The watermark rule for equal dates (BUG-052), MMS that cannot be read (BUG-053), the status texts of BUG-050, the coverage filter (BUG-039, item 10): "Neighbouring records" says what is left and why.
- Unique names, policies, network constraints and backoff values in the scheduler.
- The edit of any contract, design or requirement (start condition 2; "For the change record").

## Bound decisions

| # | Decision | Source |
|---|----------|--------|
| B-1 | **PO-U: "Limit the hold-up, show reason".** "The rule 'stop and retry, skip nothing' stays. As a follow-up, a refused message holds back only its own kind (a refused SMS no longer holds back MMS and call-log entries), and after a manual backup the error shows the server's reason. Nothing is ever left out of the backup; the app does not skip messages on its own." | Record 88 |
| B-2 | **PO-X: "Stop at once, show reason".** A manual backup that the server refuses ends at once, without retries, and the screen shows the server's reason; the owner can tap "Backup" again. Automatic backups keep their quiet retries. It narrows the "retry" of B-1 for manual backups only | Decision appendix, Record 90 |
| B-3 | **PO-W: "This sprint, before U-073".** Met by this story and U-089, both before U-073 | Record 88; ruling 195 (Record 90) |
| B-4 | Hold back **by kind, never by message**: if a run went on to a later message of the same kind, the watermark would pass the refused one and it would be lost | BUG-051, `review-security.md`, "For the Follow-up Work Item", point 1 |
| B-5 | Points 2 to 5 of the same list bind AC-3 to AC-7, and point 8 binds AC-4 (c) in the form of ruling 195 | the same |
| B-6 | **Ruling 194:** the check at `RefusedAppendTest.kt:78`, which cannot fail, is replaced here | Record 89 |
| B-7 | **Ruling 195** on this story's scope concerns: see "Scope concerns (ruled)" | Record 90 |
| B-8 | **Ruling 196:** in a manual backup a connection error decides over a refusal (AC-4 (h)); the change record also corrects the contract's gap "the same date" (C-4b); the device step stays inside the owner's allowance (AC-12) | The orchestrator, 2026-12-24 |

## Acceptance Criteria

**Terms.** `<start>` is the commit this story starts from; `<end>` is its last commit. Line references are at `001f63c5`. U-085 and BUG-049 change `BackupWorker.kt` before `<start>`, so every place is located by its text. Paths without a prefix are under `app/src/main/java/com/zegoggles/smssync/`; `Folder` = `k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/ImapFolder.java`.

- **Kind** = a `DataType`: SMS, MMS, call log. The worker takes them in this order (`mail/DataType.java:16-18`; `service/BulkFetcher.java:25`), each oldest first; late SMS of the look-back come before the newer ones.
- **Refusal** = the server's final (tagged) reply to a message's `APPEND` is not `OK`; the code is the test at `Folder:1197-1200`. **Nothing else is a refusal**, also when the library throws the same exception class for it: a refused `SELECT`, `NOOP` or `UID SEARCH`, a folder that cannot be created, a refused login (F-3).
- **Attempt** = one execution of `BackupWorker.doWork()`. **Backup** = an attempt with the retries WorkManager makes of it.
- **Manual backup** = tag `MANUAL`. **Quiet backup** = `INCOMING`, `REGULAR` or `BROADCAST_INTENT`.
- **Gone through** (of a kind, in an attempt) = the attempt queried the kind and went through every row the query returned without a refusal, also if it returned none. A kind is not gone through if it was refused, if it was not queried because the limit per backup was used up before it (`service/BulkFetcher.java:29-33`), or if it was not reached because the attempt ended earlier.
- **Mark** = the stored note that a kind was refused (AC-4 (d)).
- **Red** = the test fails at `<start>` for the reason given. **Guard** = it passes at `<start>` and must pass at `<end>`. The labels are derived, not run; AC-9 proves them. A test that needs a type or function that does not exist at `<start>` is first run against a version that does nothing; the plan names those.

### A. A refused message holds back only its own kind

- [ ] AC-1 (the run goes on with the other kinds; **red**, except (c), a guard: the run ends at the first refusal): Given all three kinds enabled, no limit per backup, and the real `BackupWorker` and `K9MailTransport` against the scripted server, run as `MANUAL` and, for (a), also as `REGULAR`,
  - (a) SMS s1, s2, s3, MMS m1 and call c1, with s2 refused: the server holds s1, m1 and c1; s2 was offered once; no `APPEND` for s3 was sent.
  - (b) MMS m1, m2 and call c1, with m1 refused: the server holds c1; no `APPEND` for m2 was sent.
  - (c) SMS s1 and calls c1, c2, with c1 refused: the server holds s1; no `APPEND` for c2 was sent.
  - (d) one message of each kind, all three refused (a full mailbox): three `APPEND` commands, nothing stored.
  - (e) A refusal without the go-ahead and one after the message's text do the same.
- [ ] AC-2 (what is stored; **red** for MMS and calls in (a) and (b)): After each case of AC-1, for the refused kind the watermark is what an ordinary upload of its stored messages leaves (unchanged if there is none, or only a late SMS), and for SMS the look-back record holds only stored SMS; nothing of that kind behind the refused message was converted, uploaded, recorded or counted. For every other kind, watermark, record and progress count are those of an ordinary backup. A refused call has no calendar entry.
- [ ] AC-3 (only a refusal lets the run go on):

  | Case | Expected | Label |
  |------|----------|-------|
  | The connection ends during the upload of the first SMS | `Result.retry()` as today; no MMS or call was offered | guard |
  | The SMS is stored, but the search for its id is refused | as above; the existing test `searchRefusedAfterTheOk_theUploadFails_andIsRepeated`, with an MMS added | guard |
  | The reply cannot be read | `Result.failure()` at once, as today; no MMS was offered | guard |
  | The SMS folder cannot be opened (`SELECT` refused) | `Result.retry()` as today; no MMS was offered | guard |
  | An SMS is refused; then the connection ends during the first MMS | the result of a connection error, by today's retry rules and reasons; no call was offered | red |
  | An SMS is refused; then the login for the next folder is refused | `Result.failure()` with `auth_failed` | red |
  | An SMS is refused; then the run is cancelled during the first MMS | the run ends as a cancellation (story U-074), with no `Result` | red |

  After a refusal the folder of the refused kind is not used again in that run. The transport is therefore never used again after any other error, so the unusable folder of BUG-051's code review, O-3, stays out of reach.
- [ ] AC-4 (the result, and fewer repeats): Given an attempt in which one or more kinds were refused and nothing else failed, then it first goes through all the other enabled kinds, never returns `Result.success()`, and ends so:

  | Situation | Result | Label |
  |-----------|--------|-------|
  | (a) **`MANUAL`**, whatever the attempt number, whether the refusal is new or known | **`Result.failure()` with the data of AC-6; no retry.** The next try is the owner's tap or the next automatic backup | red: it retries |
  | (b) Quiet; the refusal is **new**: at least one refused kind had no mark when the attempt began, or this is not the first attempt of the backup. Attempts 0 to 3 | `Result.retry()`: again after 30, 60, 120 and 240 s | guard |
  | (b2) As (b), from attempt 4 on | `Result.failure()` with the data of AC-6 | red: the reason is `backoff_cap_exceeded` |
  | (c) Quiet, first attempt of a backup; every refused kind was already marked when it began | `Result.failure()` with the data of AC-6, **without** quick retries; the next trigger or period tries again | red: it retries |

  - (d) A mark is written, per kind, when that kind is refused, by a manual backup too. It is removed when an attempt queried that kind and went through every row the query returned without a refusal (also if it returned none), that is, when the kind was gone through, and by a Reset or an account removal. A kind that was not queried, because the limit per backup was used up before it, or not reached, because the attempt ended earlier, keeps its mark. It outlives the process.
  - (e) (**red**) After AC-1 (a), the next attempt or backup offers s2 and s3 and does **not** upload m1 or c1 again. If the server now takes them, it ends with success and no mark is left.
  - (f) (**red**: today `auth_error_after_refresh`) A refusal in the second pass, after a renewed login (`service/BackupWorker.kt:510-541`), has the same results as one in the first.
  - (g) A mark never keeps a kind out of a run: every backup tries every enabled kind.
  - (h) (**guard**) A manual backup that meets a connection error keeps today's behaviour: retries after 30, 60, 120 and 240 s, then "Error". This holds too if a message was refused earlier in the same attempt (that part is **red**): the error decides (AC-3; ruling 196), and the screen can then say only "Error". If a later attempt ends on a refusal only, (a) applies to that attempt.

  **What "at once" means:** no further attempt. It does not mean that the backup stops at the refused message: with many MMS behind a refused SMS, the screen shows their progress first and the reason when they are done.

### B. The reason on the screen

- [ ] AC-5 (what crosses the port; **red**): For a refusal the port throws an exception type of its own, a subtype of `MailException`, that carries the server's free text ready to show, or says that there is none. Consumers tell it by type, never by text (CNTR-MODERNIZATION-007, Rule 2). The free text is what follows the status word and an optional code in brackets; never the command, the folder, the tag or the exception's message. For each input:

  | Final reply | Text |
  |-------------|------|
  | `NO [OVERQUOTA] Mailbox is full` | `Mailbox is full` |
  | `NO`, `NO [LIMIT]`, or a text of spaces or control characters only | none |
  | `BAD Message`, then a line feed and a tab, then `is too large` | `Message is too large`: control, line-break and invisible formatting characters (Unicode Cc, Cf, Zl, Zp) become a space, runs of spaces become one, ends are trimmed |
  | a text of 300 characters | at most 200 characters, the last one "…", no character cut in half |
  | a text with the account's user name, in any case | the name is replaced by "…", **before** the text is shortened |
  | a tagged reply with another status word than `OK`, `NO` or `BAD` (a refusal by this story's definition; the parser splits it into tokens, `ImapResponseParser.java:138-149`) | none |
  | any text, when the account has no user name | the text unchanged: an empty name replaces nothing |
  | `NO 100%s %1$d <b>x</b> https://example.org` | the same characters |

  The original exception stays the cause, so the device log keeps the full reply, as today.
- [ ] AC-6 (the way to the screen; **red**): The failure of AC-4 (a), (b2) and (c) carries in its result data, under named constants of the worker: the reason `message_refused`, the refused kinds in the worker's order, and the text of the **first** refused kind, if it has one. The data hold no other server text, folder or account name, and stay under 1,000 bytes with a 200-character text and three kinds (WorkManager refuses more than 10,240; F-9).
- [ ] AC-7 (what the screen shows; bound status row, English): Given a `MANUAL` backup that ended with that failure,
  - (a) (**red**) after **one** attempt, without a retry, the row leaves the running state, the buttons are as after any error, and the headline is "Error", as today, and the details are: `The mail server refused a message (SMS). The server says: “Mailbox is full”. The next backup tries it again.` In the brackets stand the names of the refused kinds the app already has (`DataType.resId`), for example "SMS, MMS".
  - (b) (**red**) without a text: `The mail server refused a message (SMS) and gave no reason. The next backup tries it again.`
  - (c) (**red**) The server's text is a format argument and never a format string; it is shown as plain text, without HTML or links that can be tapped. The last input of AC-5's table is shown character for character.
  - (d) (**guard**) Every other failed backup, and a failed restore, show what they show today: "Error during backup/restore:" and "Error". The texts for a login error, missing permissions and the encryption warning do not change.
  - (e) The texts are new English strings; other languages fall back to them, as with story U-086's string. No existing string changes.

### C. Test debt, proof and scope

- [ ] AC-8 (ruling 194): In `RefusedAppendTest.kt` the assertion at `:78` goes, and the end `_andTheTextIsNotSent` of that test's name (`:75`) with it. `afterARefusal_theNextUploadUsesTheSameConnection` asserts after its third upload that `server.commands` holds only the IMAP command words the library uses. The new assertion fails under injection M-14.
- [ ] AC-9 (failing first, and each new test detects something): The new tests are written and run before the production edit, and each result agrees with its label for the reason given. Each injection below is then applied alone, by the protocol of story U-070's plan, section I8, and recorded in `mutation-log.md`. Met when every injection is detected and every new test fails under at least one; a guard that no fault of this story can break (such as a failed restore in AC-7 (d)) is excepted if the plan names it with the reason. No injection is present at a gate, a review or a commit.

  | Id | Injection (one change) | Must fail at least |
  |----|------------------------|--------------------|
  | M-1 | after a refusal the run ends, as before | AC-1 (a), (b), (d) |
  | M-2 | **the run goes on with the next message of the same kind** | AC-1 (a), AC-2 |
  | M-3 | **the run ends with success after a refusal** | AC-4 (a), (b), (b2), (c) |
  | M-4 | **a connection error also lets the run go on** | AC-3, first row |
  | M-5 | every refused IMAP command counts as a refusal | AC-3, the search and the `SELECT` |
  | M-6 | the refused kind's rows are still recorded as examined | AC-2 |
  | M-7 | the mark is ignored (always quick retries) | AC-4 (c) |
  | M-8 | a mark at the start stops the retries of a new refusal of another kind | AC-4 (b) |
  | M-9 | a marked kind is left out of the run | AC-4 (e), (g) |
  | M-10 | **the server's text is passed on unfiltered** | AC-5 |
  | M-11 | the text is shortened before the account name is replaced (the name stands across the limit) | AC-5 |
  | M-12 | the server's text is used as the format string | AC-7 (c) |
  | M-13 | the screen ignores the reason | AC-7 (a), (b) |
  | M-14 | the library sends the message's text after a refusal that came instead of the go-ahead | AC-8 |
  | M-15 | **a refused manual backup asks for a retry** | AC-4 (a), AC-7 (a) |
  | M-16 | **a refused manual backup ends before the other kinds** | AC-1, run as `MANUAL` |
  | M-17 | a new refusal ends a quiet backup at once | AC-4 (b) |
  | M-18 | a manual backup that meets a connection error ends at once | AC-4 (h) |
  | M-19 | a manual refusal writes no mark | AC-4 (d) |
  | M-20 | a mark is never removed | AC-4 (d), (e) |
  | M-21 | after a refusal, a later connection or login error is reported as a refusal | AC-3, rows 5 and 6; AC-4 (h) |
  | M-22 | after a refusal, a connection error at another kind lets the run go on | AC-3, row 5 |
  | M-23 | a refusal in the second pass still gives `auth_error_after_refresh` | AC-4 (f) |
  | M-24 | the text of the last refused kind is passed on | AC-6 |
  | M-25 | Reset does not remove the marks | AC-4 (d) |
  | M-26 | a kind that was not queried loses its mark | AC-4 (d), with a limit per backup |
  | M-27 | a reply that cannot be read lets the run go on | AC-3, row 3 |
  | M-28 | a cancel after a refusal ends with the refusal's result | AC-3, row 7 |
  | M-29 | the calendar entry of a call is written before its upload | AC-2 |
  | M-30 | an empty account name is replaced | AC-5 |
  | M-31 | every failed manual backup gets the text of a refusal | AC-7 (d) |
  | M-32 | only the first refused kind is passed on, not all of them | AC-6, AC-7 (a) with two kinds |

- [ ] AC-10 (existing tests): Only the places of "Tests that change on purpose" are edited. If another test fails, stop and report before editing it.
- [ ] AC-11 (scope, count, gate):
  - `git diff --name-only <start> <end> -- app/src/main k9mail-vendored` lists only files of "Affected Code". For `sdlc/artifacts/design`, `sdlc/artifacts/requirements`, `gradle`, `settings.gradle`, `build.gradle`, `app/build.gradle` and `AndroidManifest.xml` the same command prints nothing. New preference keys are listed by name in the log. There is no new permission, unique work name or dependency.
  - `git grep -h "@Test" <commit> -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"` is recorded at `<start>` and at the end; the difference equals the added minus removed tests, each listed by name. (1073 at `001f63c5`; U-085 and BUG-049 add theirs before `<start>`.)
  - `./gradlew --console=plain :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification :app:assembleRelease :app:jacocoTestReport` exits 0 at `<start>` and at the end, with 0 failed tests and no more skipped ones. No coverage floor is lowered and no test is `@Ignore`d. New test helpers either have "Test" in their class name or are named in the log with their lines, because the gate counts them otherwise (BUG-039, item 10).
- [ ] AC-12 (device; orchestrator, after the reviews): On the virtual device an ordinary manual backup still ends in "Done" with its count. The step stays inside what the owner allowed for the virtual device (decision appendix, Record 20, PO-G; ruling 196): app settings may be changed through the app and are put back; no system setting is changed, no permission is taken away, no file or stored value of the app is written from outside, nothing is uninstalled and no app data are cleared. **The refusal itself cannot be shown:** it needs a mail server that refuses on purpose, which the owner's account does not. The record says so and claims nothing about it.

### Integration Criteria

- [ ] IC-1 (one place each): The decision "this was a refusal" is made at one place in the vendored module and one in `mail/transport/K9MailTransport.java`. The filter of AC-5 is one function.
- [ ] IC-2 (the vendored change is the smallest that does it): It adds the way to tell a refused `APPEND` by type and to read the reply's free text, and nothing else. It is listed in `k9mail-vendored/NOTICE`. `NegativeImapResponseException` is package-private today and carries only a composed message and, for `[ALERT]`, the alert text (F-3).
- [ ] IC-3 (nobody else changes): `RestoreWorker.kt`, `BackupItemsFetcher.java`, `BackupQueryBuilder.java`, `BackupTurn.kt` and everything under `scheduler/` are unchanged. `WorkerRetry.kt` keeps its behaviour for a restore.
- [ ] IC-4 (the contracts say what the code does): When the story closes, CNTR-MODERNIZATION-004, -006 and -007 hold the sentences of "For the change record" as that record words them, and the code does what they say. Checked by reading.
- [ ] IC-5 (what story U-089 builds on): At the end of an attempt the worker knows, in one place and in a form of the app's own: (1) whether the attempt did a backup (a Skip and a run ended because auto backup is off do not); (2) whether it was successful; (3) which kinds were refused; (4) which kinds were gone through; (5) whether anything else failed. This holds for a success, a retry and a failure. "Gone through" is the Term above and means the same in story U-089. It is not read back from WorkManager's `Result`, whose output data are open to the library's own group only (F-9).
- [ ] IC-6 (the comments are true): The comments in `BackupWorker.kt` that say a failed upload leaves the loop (`:343-354`, `:438-459`) and the port's javadoc (`mail/transport/MailTransport.java:71-86`) say what a refusal does now.

## Affected Code

| File | Current Behavior | Change |
|------|-----------------|--------|
| `Folder` (`:1196-1200`), `NegativeImapResponseException.java`, `k9mail-vendored/NOTICE` | A refused `APPEND` throws a package-private exception with a composed message | Type and free text readable by the adapter (IC-2) |
| `mail/transport/K9MailTransport.java` (`:208-218`, and the test seam `translateMessagingException`, `:390-401`) | Every other library exception becomes a plain `MailException` | A refusal becomes the new type, with the filtered text |
| `mail/transport/` (a new exception class), `MailTransport.java` (javadoc) | - | AC-5, IC-6 |
| `service/BackupWorker.kt` (`:277-333`, `:357-436`, `:500-549`, companion) | The first exception ends the loop and the run | AC-1 to AC-4, AC-6; IC-5 |
| `service/WorkerRetry.kt` (`:24-32`) | Failure always with `backoff_cap_exceeded` | The caller's data for a refusal |
| `service/BackupCursors.java` (`:69-86`), only if the plan lets the iterator skip a kind | Walks all rows of all kinds | AC-1 |
| `activity/MainViewModel.kt` (`:252-254`) | `FAILED` gives a fixed `MailException("BackupWorker failed")` | Reads the reason (AC-7) |
| `service/state/State.java` (`:42-54`) or `activity/StatusPreference.java` (`:409-428`); an exception class for the state | An error text without arguments | AC-7; the plan chooses the place |
| `preferences/DataTypePreferences.java` (`clearLastSyncData()`, `:315-327`) or a small store of its own | - | The marks |
| `app/src/main/res/values/strings.xml` | - | New English texts |
| Tests: new classes beside `RefusedAppendTest.kt`, in `service/` and `activity/`; helpers on `ScriptedImapServer.kt` and `LateSmsHarness` | See F-11 | AC-1 to AC-8 |

### Tests that change on purpose

| Test and place (`app/src/test/java/com/zegoggles/smssync/mail/transport/RefusedAppendTest.kt`) | Why | Becomes |
|---|---|---|
| `noInsteadOfTheGoAhead_isAFailedUpload_andTheTextIsNotSent` (`:75-79`) | AC-8 | Without the last assertion and the end of its name |
| `afterARefusal_theNextUploadUsesTheSameConnection` (`:100-109`) | AC-8 | One assertion more |
| `assertRefusal` (`:246-250`), used by the refusal tests | It asserts that the class is exactly `MailException` (`:247`) | It asserts the new type, which is a `MailException` |
| `refusedSms_leavesNoTrace_andTheNextBackupTakesIt` (`:163-172`) | It reads the log line `BackupWorker: MailException — retrying` (`:168`) | The harness runs it as `MANUAL` (`LateVisibleSmsFixtures.kt:445`), so its result becomes "failure" by AC-4 (a). The log line may stay or change with the plan; the server's reply stays in its cause |
| `secondOfThreeSmsRefused_theFirstCounts_theOthersWaitForTheNextBackup` (`:179-187`) | It expects "retry" from a `MANUAL` run (`:184`) | "failure" by AC-4 (a); watermark, record and the next backup's result stay as they are |

`FinishedRunScreenTest.failedBackup_isStillAnError` stays unedited (AC-7 (d)).

## Existing Behavior to Preserve

- The confirmed append (BUG-010, BUG-051): watermark, look-back record and count move only after a normal return of the upload.
- What a backup selects and in which order (stories U-070, U-082, U-084, U-085; frozen by ruling 153).
- One backup at a time (U-086): the turn is given back on every way out, and a refused quiet backup holds no turn between its retries. A cancelled run is a cancellation (U-074). The retry cap applies only where a run asks for a retry (U-081; INV-3).
- An ordinary run without a refusal has the same transport calls, log lines, progress, result and texts as before.
- Whatever BUG-049 has added: its time limits and its closing of connections.
- Only `MANUAL` and `SKIP` ask for the foreground (U-075). The counts of a finished run (BUG-045).
- No address, message text or credential in a log line, exception message, preference or result; the one exception is the filtered text of AC-5, in the failure's data.

## Verification Steps

Run Gradle in a shell without `MSYS_NO_PATHCONV`.

1. **Start conditions** (Technical Context). Record `<start>` and the count; run the gate (AC-11).
2. **Failing first (AC-9).** Write the new tests, run them on the unchanged production code, compare each result with its label.
3. **Fix in two parts, with a run after each:** the port and the worker (AC-1 to AC-6, AC-8); the screen (AC-7).
4. **Regression (AC-10).** Run the classes of the mail transport, the backup worker, the retry cap, the cancelled run, the turn, the auto-backup switch, the look-back, the view model and the status row.
5. **Injections (AC-9)**, one at a time. Read `mutation-log.md`.
6. **End.** Gate and commands of AC-11. Read the production diff for IC-1 to IC-3, IC-5 and IC-6, and the contracts for IC-4.
7. **Device (AC-12),** by the orchestrator.

## Platform Work Breakdown

| Platform | Scope | Agent |
|----------|-------|-------|
| Android (Kotlin and Java, WorkManager, Robolectric) and the vendored mail module | AC-1 to AC-11 | Developer |
| Contract and design text | "For the change record", **before** the plan gates | Orchestrator, Artifact Librarian |
| Device | AC-12 | Orchestrator |

## Technical Context

### Start conditions (each with a stop rule)
1. **U-085 and BUG-049 are done and committed.** Both change `BackupWorker.kt`. If not, stop and report.
2. **The change record for the contracts is `implemented`** before the plan gates, as CR-021 was for BUG-051. If not, the build does not start.
3. **The rulings and answers this story rests on still stand** (rulings 195 and 196; PO-X; the working assumptions below). If the owner overrules an assumption, the plan follows before the build.
4. **Every line reference is read again at `<start>`.** If a run no longer ends at the first `MailException`, or a refusal is no longer thrown at the place of `Folder:1197`, stop for an amendment.
5. **BUG-049 has closed the pooled connections at the end of a run** (its note "Connections are not closed at the end of a run"). If it closed without that, stop for a ruling: this story opens more connections in a refused run (ruling 195, SC-6).
6. **WorkManager is still 2.9.1** (`app/build.gradle:155`). If not, F-8 and F-9 are read again.
7. **No other work item is being built,** and the gate is green at `<start>`.

### Facts established (read at `001f63c5`)

| # | Fact | Source |
|---|------|--------|
| F-1 | One loop walks all rows of all kinds, one message for each upload. The first exception leaves it; `finally` closes the folders | `service/BackupWorker.kt:382-435`, `:475` |
| F-2 | A `MailException` gives `retryOrGiveUp`: a retry for attempts 0 to 3 (30, 60, 120, 240 s), then a failure with `backoff_cap_exceeded`. In the second pass after a renewed login it is a failure at once | `BackupWorker.kt:323-326`, `:534-537`; `service/WorkerRetry.kt:24-32`; `scheduler/WorkManagerScheduler.kt:111`, `:119` |
| F-3 | The library throws the same class, `NegativeImapResponseException`, for a refused `APPEND` and for every other refused command. After an `OK` without `APPENDUID` the search for the message's id can throw it **although the message is stored**. The class is package-private and holds only the message "Command: …; response: …" and the alert text of an `[ALERT]` code | `ImapResponseParser.java:119-123`; `Folder:1197-1200`, `:1231`, `:1254-1288`; `NegativeImapResponseException.java:5-19`; `AlertResponse.java:14-25` (all in the vendored module's `store/imap/`) |
| F-4 | The reply is parsed as status word, then the code as a list, then the free text as one string, up to the carriage return. A line feed inside stays in it. Each byte becomes one character, so text that is not ASCII comes out garbled | `ImapResponseParser.java:176-191`, `:415-435` |
| F-5 | After a refusal the connection is in step and usable. Each kind has a folder object and a connection of its own, also SMS and MMS, which share the label "SMS" by default | `RefusedAppendTest.kt:100-109`; `K9MailTransport.java:417-441`; `DataType.java:16-17` |
| F-6 | Folders are closed at the end of a run; the pooled connections are not | `K9MailTransport.java:447-457`; `ImapStore.java:342-369` |
| F-7 | **A limit per backup is shared by the kinds in their order.** If the waiting SMS fill it, no MMS and no call is even queried. The default is no limit, and BUG-052 records that the owner has none | `service/BulkFetcher.java:23-34`; `preferences/Defaults.java:23`; BUG-052, Impact Analysis |
| F-8 | WorkManager 2.9.1 deletes a worker's progress whenever an attempt returns a result, a retry included. The screen maps a waiting retry to no state, so the row keeps its last text for up to about seven and a half minutes | class file, `WorkerWrapper.onWorkFinished`; `activity/MainViewModel.kt:245-271` |
| F-9 | WorkManager's `Data` holds at most 10,240 bytes. A retry carries no data. The failure of a periodic work stores no output; the work waits for its next period with its attempt count at 0. `Result.getOutputData()` is restricted to the library's own group (the tests use it, production code should not) | class files: `Data.MAX_DATA_BYTES`; `ListenableWorker.Result`; `WorkerWrapper.handleResult`, `resetPeriodicAndResolve` |
| F-10 | The schedules are 30 minutes, 1, 2 (default), 6 and 24 hours, or never | `res/values/arrays.xml:74-90`; `Defaults.java:19` |
| F-11 | The scripted server can refuse any `APPEND` and names messages by their date header; the harness has provider doubles for MMS and calls, but its `backup` runs as `MANUAL` or `SKIP` without an attempt count. Fixtures of U-086 and U-083 set both | `ScriptedImapServer.kt:58-61`, `:106-120`; `LateVisibleSmsFixtures.kt:415-448`; `BackupTurnFixtures.kt:120-123`; `AutoBackupOffRunTest.kt:253-258` |
| F-12 | The idle row says "Last **item** backed up: …", the newest date of all kinds. It does not claim that a run was complete | `strings.xml:19`; `StatusPreference.java:375-388`; `DataTypePreferences.java:308-313` |
| F-13 | The error row shows a string of the exception without arguments, or the exception's own text. The detail view has no automatic links | `State.java:42-54`; `StatusPreference.java:423-428`; `res/layout/status.xml:57-61` |

### What the repeats cost, and why AC-4 (c)
Computed, for automatic backups with a schedule of two hours and a refusal that lasts: today about 56 uploads of the refused message a day (depth check of BUG-051). With holding back by kind alone, a full mailbox could make that three times as many, one for each kind. With AC-4 (c) it is 12 a day for each refused kind, 16 on the first day, and one more for each incoming trigger (at most one every 15 minutes) instead of five. Every schedule the app offers (F-10) tries at least daily. A mailbox that has room again is noticed at the next period. A tap on "Backup" costs one upload for each refused kind.

### Stated limits (accepted; rulings 195 and 196)
1. **With a limit per backup set, a refused kind can still hold back the others** (F-7): refused and waiting SMS can fill the run. AC-1 is promised without a limit. (SC-3)
2. **Two entries of the same second.** A refused MMS that shares its second with the MMS stored just before it is **lost from the backup, and the backup looks complete**: the next query does not find it, the backup ends with success, and the mark goes. This is BUG-052, case 1; it stays so until that record is fixed. (SC-4)
3. **A restore or a Skip beside a held-back SMS** (security review, I-5). If a restore inserts an SMS more than six hours newer than the held-back one, the watermark passes it and no later backup takes it. The same is true today after any failed upload. A Skip marks everything on the phone as backed up, the refused message included; that is what the owner asks for with it. Advice until PO-P's story: no restore while a backup ends in an error. (SC-7)
4. **A folder the server refuses to open or create** ends the whole run, as today. (SC-9)
5. **Text that is not ASCII** in the server's reply can look garbled (F-4).
6. **The reason needs the open screen.** The screen follows only a backup it started itself, and only while it lives (story U-086, limit 5). If it is closed before the backup has ended, the reason is not shown; the next tap shows it again.
7. **Android's own backup** copies the app's settings file to a new phone (`res/xml/backup_descriptor.xml` leaves out two other files only), with the marks. The first refusal there would then get no quick retries; nothing is lost. The same if the owner changes only the server or the user name without removing the account: the marks stay, every backup still tries every kind, and only the quick retries of the first refusal are missing.
8. **A connection error in the same manual backup hides the reason** (AC-4 (h); WA-5).

### Neighbouring records

| Record | Taken here | Left, and why |
|--------|------------|---------------|
| BUG-051, AC-5, second half | "without the owner being told", for a manual backup; and that one refusal does not stop the other kinds | That automatic backups tell the owner: story U-089 |
| BUG-032, item 4 | nothing | Story U-089 and the PO-P story |
| BUG-049 | nothing; it is built before | Closing the pooled connections: there (ruling 195, SC-6) |
| BUG-050 | none of its six items | All. The refused text says no count, so its item 4 is not made worse |
| BUG-052 | nothing | Another watermark rule for MMS and calls, with a contract gap of its own; to be placed right after U-088 and U-089 if the owner agrees (SC-4) |
| BUG-053 | nothing | It needs the owner's word on attachments that are gone. "Hold back by kind" as built here is what its AC-1 can use later (SC-5). Until then an MMS whose addresses cannot be read is missing from the backup, and an attachment that cannot be opened is uploaded empty, both without a sign |
| BUG-036 | nothing | The restore |
| BUG-039, item 10 | only the naming of new helpers (AC-11) | The filter is a build change |

### Plan obligations
- **P-1.** State how the adapter learns "refused `APPEND`" by type (a public subclass thrown only at `Folder:1198`, or another way) and show that the search after an `OK` cannot give it.
- **P-2.** Show the loop's form: how the rows of a refused kind are left without reading them, and that `ensureActive()` still runs for each step.
- **P-3.** Show the form of IC-5, how it tells a kind that was not queried from one that had no rows, and that every way an attempt ends sets it, the broad `catch` of `doWork()` (`service/BackupWorker.kt:156-164`) included.
- **P-4.** List the new preference keys with their file, who writes each and in which commit; say what an app update from `<start>` finds (no marks).
- **P-5.** Look for every other test that expects a retry from a refused `MANUAL` run; at `001f63c5` the two named above are known.
- **P-6.** Derive AC-4 (a) to (c) and (h) for each of the four types, for a start that the system stopped, and for a `REPLACE` during the wait for a retry.
- **P-7.** Look up every caller and test that reads `KEY_FAILURE_REASON` or catches `MailException`.

### Implementation constraints
- No agent calls the external programs `diff` or `cmp` (decision appendix, Record 18). Scratch work stays outside the repository. The developer commits nothing and runs no device step.
- No test starts a backup inside another backup's callback on the same thread (story U-086).

### Placement
Sprint 025, in the order U-085, BUG-049, **U-088**, U-089, U-073 (ruling 195), by the next revision of the sprint plan.

## Scope concerns (ruled)

All by ruling 195 of the orchestrator, 2026-12-24 (Record 90). The findings of the independent review (`sdlc/artifacts/build/sprints/sprint-025/review-stories-U-088-U-089.md`) are taken; none is declined.

| # | Question | Ruling |
|---|----------|--------|
| SC-1 | One story or two | Two: this one, then U-089 |
| SC-2 | No quick retries for a refusal that is already known | Taken: AC-4 (c) |
| SC-3 | A limit per backup lets a refused kind hold back the others | Accepted, limit 1 |
| SC-4 | BUG-052, case 1 | Left out, limit 2; BUG-052 right after these two stories if the owner agrees |
| SC-5 | BUG-053 | Left out |
| SC-6 | Closing the pooled connections | BUG-049; start condition 5 checks it |
| SC-7 | A restore or a Skip beside a held-back SMS | Limit 3; handed to the PO-P story |
| SC-8 | A backup that could not read the phone's SMS counts as complete | Accepted; it matters in U-089 |
| SC-9 | A folder the server refuses to open | Ends the run as today, limit 4 |

## The orchestrator's working assumptions, open to the product owner

Each holds until the owner says otherwise. None blocks planning.

| # | Assumption | The question in plain words | If overruled |
|---|------------|-----------------------------|--------------|
| WA-1 | The screen names the kind of message in brackets, "(SMS)", "(MMS)", "(Call log)" or several, with the texts of AC-7 | Should the screen say which kind of message was refused? | AC-7 (a), (b) |
| WA-2 | A partly successful backup moves the date "Last item backed up" on the idle screen, as today. The line speaks of the last item, not of a complete backup, and stays true (F-12) | May the date move although one kind is held back? | A new criterion for the idle row |
| WA-3 | A backup that another app starts (`BROADCAST_INTENT`) is treated after a refusal like an automatic one, with quiet retries, because nobody is looking at a screen. PO-X names manual and automatic backups only (Record 90) | Should a backup that another app starts retry quietly, like an automatic one? | AC-4: the type moves from the rows (b), (b2) and (c) to row (a) |
| WA-4 | An automatic backup that meets only refusals it already knew does not retry within minutes; it tries again at its next trigger or period (ruling 195, SC-2). This narrows PO-X's "automatic backups keep their quiet retries" | You said automatic backups keep their quiet retries. For a refusal the app already knows, it would try once per schedule or new message instead of five times in eight minutes. Is that all right? | Row (c) of AC-4 goes; the marks (AC-4 (d), (g)) and M-7 to M-9, M-19, M-20, M-25 and M-26 go with it |
| WA-5 | If the connection also fails during a manual backup in which a message was refused, the connection error decides: the app retries as today, and the screen can end on "Error" without the server's reason (ruling 196). PO-X does not say it | If the server refuses a message and then the connection breaks, may the app retry as today, even if the screen then says only "Error"? | AC-4 (h), AC-3, rows 5 and 6 |

## Not Verified

1. Nothing was run for this story. "Red" and "guard" are derived.
2. The end texts of U-085 and BUG-049: neither is built at `001f63c5`.
3. What a real mail server writes when it refuses, and in which character set.
4. That the owner has no limit per backup set is taken from BUG-052, not read on the phone.
5. The cost figures are computed; Android can start automatic backups less often.

## Estimation Guidance

Production: a few lines in the vendored module; one exception type and one filter at the port; the worker's loop, results and marks; one mapping and two strings for the screen. Tests: about 30 new ones in two or three classes, 32 injections, and the edits of five places in one test file. Two developer sessions, split as in Verification step 3. The hard part is the table of AC-3. The plan's figures govern.

## Hand-overs after this story's commit

1. **Story U-089** gets the form of IC-5 with "gone through", the names of the result keys and of the marks, and the count of tests.
2. **The later story on the screen (PO-P):** a restore or a Skip beside a held-back SMS (SC-7).
3. **U-073 and the move to the current mail libraries:** the current upstream library throws "APPEND failed" without the server's words (U-062 analysis, claim C-311). AC-5's text then needs another source, and AC-7 falls back to "gave no reason". The type of a refusal must be kept.
4. **BUG-052** is to be placed right after U-088 and U-089 if the owner agrees (ruling 195, SC-4). The question to the owner: "BUG-052 (an MMS with the same second as a stored one can be missing for good) right after these two stories?" Until then limit 2 stands. **BUG-053:** its AC-1 can use "hold back by kind" as built here.
5. **BUG-051:** its AC-5, second half, is met when U-089 has closed too.

## Supporting Documentation

- BUG-051 and its folder `sdlc/artifacts/build/sprints/sprint-025/BUG-051/`: `plan.md`, section 2; `expert-depth-check.md`, points 1, 3 and 6; `review-security.md` (SR-1, SR-5, I-3, I-5, and "For the Follow-up Work Item"); `review-code.md` (S-1, O-1, O-3); `qa-results.md`.
- Decision appendix `sdlc/artifacts/build/feasibility/U-062/thunderbird-mail-libraries-feasibility-analysis.md`: Records 20 (PO-G), 87, 88, 89 and 90; rulings 92, 153, 191, 192, 194 and 195. Ruling 196 (2026-12-24).
- The independent review of this story and U-089: `sdlc/artifacts/build/sprints/sprint-025/review-stories-U-088-U-089.md`.
- REQ-MODERNIZATION-020, AC-9 and AC-11: an SMS whose upload was not confirmed stays to be backed up. This story changes no criterion of it. No approved requirement covers MMS and calls.
- Stories U-074, U-075, U-081, U-083, U-085 and U-086; U-089; BUG-032, BUG-045, BUG-049, BUG-050, BUG-052 and BUG-053.

## Integration Contract References

CNTR-MODERNIZATION-007 v3 (`sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-007-mail-transport.md`), CNTR-MODERNIZATION-004 v6 (`sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md`), CNTR-MODERNIZATION-006 v1 (`sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-006-sync-state-repository.md`). **This story edits none of them.** They change by change record before the plan gates.

### For the change record

| # | Clause today | Change |
|---|--------------|--------|
| C-1 | CNTR-007, exception hierarchy (`:184-212`) and translation table (`:228`: "an `APPEND` the server refuses is an append failure, Rule 6" gives `MailException`) | A new subtype of `MailException` for a refused `APPEND`, with the server's free text, filtered as AC-5 says, or none; a row of its own. By the contract's breaking-change policy (`:344`) a new subtype needs a revision: the next free version number (ruling 192: CR-005 and CR-006 wait for one too) |
| C-2 | CNTR-007, Rule 6, "Throw" (`:378-384`): "A refused `APPEND` is a `MailException`, whatever its text says" | Stays true; added: "of the type for refusals. No other refused command has that type, the search for the new message's id included." |
| C-3 | CNTR-007, Rule 6 (`:398`): "**Not promised here:** what the owner is shown about the server's reason." | "The exception carries the server's free text for display; what is shown is the consumer's." |
| C-4 | CNTR-007, Rule 6, the known gap (`:403-407`): "… a refused SMS the SMS after it in the run and all MMS and call-log entries; a refused MMS the later MMS and all call-log entries … The product owner has not decided otherwise (BUG-051, plan, SC-1)." | "It holds back the later entries of its own kind and no other kind (a limit per backup: see story U-088). The product owner decided that the app never skips it (PO-U)."|
| C-4b | CNTR-007, Rule 6, "Known gap: the same date" (`:408-411`), which names only a call that throws | "An MMS or call-log entry is not taken once the watermark stands at its date: after a throw between two entries of one date, when the limit per backup falls between them, or when it becomes visible later (BUG-052)." (Ruling 196; BUG-051's security review, SR-2.) The sentence on SMS stays. BUG-052 is not built here |
| C-4c | CNTR-007, example "Backup write path" (`:436-450`): every `MailException` ends the loop | The catch of a refusal inside the loop, or one line that says the example leaves it out |
| C-5 | CNTR-004, Error Handling, "Worker failure → retry under INV-3" (`:350`) | New bullet: after a refusal, and only then, the run goes on with the other kinds; it never ends with success. A `MANUAL` run then returns a failure and asks for no retry (PO-X). Any other run asks for a retry, or, if every refused kind was already known as refused when the backup began, returns a failure and waits for its next trigger; the keys of that failure's data. INV-3 does not change. To the sentence "A failed `doWork()` returns `Result.retry()`" is added: "(for a refusal by the mail server see the next bullet)" |
| C-5b | CNTR-004, Error Handling, "What the worker does when its job is cancelled" (`:354`): "An exception that is caught by its own type before that (`MailException` …) keeps its mapping" | Added: "A refusal is noted and the run goes on to its next cancellation check." |
| C-6 | CNTR-004, Error Handling, "Known gap" (`:356`): "`MainViewModel` maps `WorkInfo.State` to the status shown, without the failure reason; the end of any other run (`INCOMING`, `REGULAR`, `BROADCAST_INTENT`) is not observed. No story owns this gap." | Except for a refusal: its kinds and the server's text are shown for a manual backup. The rest of the gap stays; story U-089 changes it further |
| C-7 | CNTR-006, Error Handling, "Errors are state" (`:330-333`) | Added: the error state of a refused manual backup carries an app-owned exception with the refused kinds and the filtered text. No field, constructor or `SmsSyncState` value changes. "Automatic backups are not shown" (`:186-189`) stays |
| C-8 | DES-MODERNIZATION-009, translation table (`:183`); DES-MODERNIZATION-005, Design Validation (`:384-389`) | The new row; a row for C-5 |
| C-9 | Version lines and changelogs of the three contracts | CNTR-004 goes to version 7 (additive: no operation, signature, `BackupType` value or invariant changes). CNTR-007 goes to its next free version (C-1). CNTR-006 stays version 1, amended in place, as CR-020 did. Each changelog names this story, PO-X and rulings 195 and 196 |

## Implementation Notes
<!-- Added by agents during build -->

**Orchestrator note, 2026-12-25, at the start of this story: ruling 221.** Start conditions 1 and 5 hold: U-085 and BUG-049 are done and committed (`70fb7261`), and BUG-049 closes the connections of each transport a backup has used when its work has ended. The contracts this story's change record starts from are CNTR-MODERNIZATION-004 version 7 and CNTR-MODERNIZATION-007 version 4 (CR-023 and CR-024, closed out). 1116 unit tests.

**Ruling 221 (orchestrator):** (1) **The plan of this story includes BUG-057's first criterion as a part of its own that can be taken out again:** a check for a cancel right before the upload (the form of BUG-049's depth check: `backupCursors` opens the folder, asks whether the run is cancelled, then calls `appendBatchAndUpdateWatermark` as it stands), with its test and its injection, and the sentence of CNTR-MODERNIZATION-004's Rule 9 it changes in this story's change record. Reason: this story rewrites the same loop, BUG-049's device check measured the pass of a backup's first message at 2.1 to 3.0 s against a grace of 2 s, and the depth check's model found every second copy after a cancel in that pass and none with the check. **The product owner has been asked and has not answered yet; if the owner says no or later, the part is taken out by an amendment before the build.** (2) The addenda of 2026-12-25 in this story's Notes (from the closes of U-085 and BUG-049) bind the plan: every use of a transport inside `closingTransport`; a wrapper passes `close()` on; a cancelled run ends as a cancellation also on a `MailException`; no further call on a folder whose connection was lost; the general failure reason is never shown. (3) The five working assumptions of this story stay working assumptions; the planner builds on them and marks each place where one decides something, so that an answer of the owner can be followed.

**Orchestrator note, 2026-12-26, on the plan (`U-088/plan.md`, blob `f29fe1f8`): ruling 222.** The plan gives PASS for a build that starts when the change record is `implemented` and its scope concerns SC-1 to SC-4 are ruled. No test of the app was run for it; its expected failing sets are derived, and its decision table stops the build at the first difference.

**Ruling 222 (orchestrator):** (1) **SC-1: option (a).** `HungConnectionTest.afterARefusedBackup_noConnectionOfTheRunIsLeftOpen` (`app/src/test/java/com/zegoggles/smssync/mail/transport/HungConnectionTest.kt:217-223`) belongs to "Tests that change on purpose": its one word `retry` becomes `failure`. Read by the orchestrator: the test expects `retry; watermark none; 0 recorded; on the server []` from a refused backup, and its `backup(...)` goes through the harness's `backup`, which tags the work `MANUAL` (`LateVisibleSmsFixtures.kt:450`); BUG-049 added the test after this story was written. In `RefusedAppendTest.kt` the class comment and the one constant for AC-8's new assertion belong to the list too. AC-10 holds for every other test. (2) **SC-2: option (a).** `BackupCursors.java` gets the accessor `queried()`; the worker does not repeat `BulkFetcher`'s arithmetic. The file is in "Affected Code"; the reason for its change is this one. (3) **SC-3: option (a).** `NegativeImapResponseException` becomes public with the nested type `RefusedAppend`; no fourth vendored file. Read by the orchestrator: the class is package-private today. The app catches the nested type only, at one place (IC-1). (4) **SC-4:** CNTR-MODERNIZATION-004 goes to version 8 and CNTR-MODERNIZATION-007 to version 5; CNTR-MODERNIZATION-006 stays version 1 and is amended in place, as CR-020 did. The story's C-9 ("to version 7") was written before CR-023 gave that number away. (5) **SC-7, SC-8, SC-9: as planned.** The filter takes Unicode's space separators for spaces; AC-8's new assertion allows the 31 command words of the plan; M-33 is a further injection, and X10 and W14 are guards that no injection breaks, named so in the log. (6) **SC-5, SC-6 and SC-10 are the product owner's,** with WA-4, ruling 221 and WA-5; the plan builds as the story's rules give it, and section 12 of the plan says what goes with each assumption if the owner overrules it. (7) **For the plan gates:** the plan's section 13 names what its author did not read or run. The depth check reads `scheduler/WorkManagerScheduler.kt` and `worker/BackupTriggerWorker.kt` against the plan's table of section 3.2 (items 6 and 9), and judges item 10 (a second tap on "Backup" right after a refused one). (8) **The change record is CR-025.** It carries the 19 rows of the plan's section 11; the rows marked B57 are a part of their own in it, so that they can be left out if the owner says no or later to BUG-057's part.

**Orchestrator note, 2026-12-26, on the draft of CR-025: ruling 223.** The record's author read the three contracts in full and did not take the plan's words in rows 3 to 6, 9, 10, 11 and 17; its section "Against the plan's proposed texts" says where and why. It names eleven scope concerns.

**Ruling 223 (orchestrator), on CR-025's scope concerns 1 to 11:** (1) **The record's wording stands: a pass with a refusal never ends in success; a run can, in one case.** Read by the orchestrator in the plan (section 3.3, `beginPass()`; the planned test W20, whose second pass finds nothing to upload and ends in success): a second pass after a renewed login starts anew and can succeed. The plan's row 9 said "such a run never returns `Result.success()`"; the plan is amended in that row and in what it hands to story U-089, with the amendments after the plan gates. (2) **"Gone through" has the code's meaning:** a kind is gone through, and its mark removed, in a pass that ended without another failure. This story's Term is read with these words added; a mark that stays one backup longer loses nothing. Story U-089 gets the same words in its hand-over. (3) The third way into the gap "the same date" (a run cancelled between two entries of one date) stays in the text, marked as reasoned and run by nobody. (4) **The two limits of the filter are stated limits by this ruling:** a user name with characters outside ASCII is not found in a text sent as UTF-8, and a user name written in another form is not found. The text is shown to the owner alone, on the owner's own screen; the product owner is told. (5) The sentence that a kind which is switched off keeps its mark stays, as the record's own reading; the plan gates judge it against the planned code. (6) The record is applied with `PART_B57 = True`, by ruling 221; if the owner says no or later, the plan is amended and a correction record takes the eight Q texts out. (7) The older inexact resource id in CNTR-MODERNIZATION-007's hierarchy is left for the contract's next amendment (noted for the documentation pass). (8) The close-out texts are written now and guarded by the conditions of the close-out table; an addition at the close stays possible. (9) The record is applied although five sentences rest on working assumptions; each says so. (10) With BUG-057's part a version has two changelog entries. (11) DES-MODERNIZATION-012 searched and not read: accepted.

**Orchestrator note, 2026-12-26, on the plan gates' first round (plan blob `f29fe1f8`, base `44c94c51`): ruling 224.** Plan review: FAIL (two Blockers: untrue sentences and code comments; the repeat that the decision table orders cannot be run with the steps as written). Contract verification: FAIL (three Blockers, all in the plan's words; 167 sentences of the three contracts checked against the planned code, none untrue). Depth check: PASS with recommendations (a model of the planned loop over 218,664 attempts, the filter on every code point, the planned library files against a scripted server, the scheduler and WorkManager 2.9.1's class files read). No gate found a criterion the planned code misses, and none ran a test of the app.

**Ruling 224 (orchestrator):** (1) **The plan is amended in place (Amendment A1) in every place the contract verification lists (27) and the plan review names:** "never a success" is said of a pass, with the one case in which a run succeeds; "gone through" and the removal of a mark have "in a pass that ended without another failure"; the planned code comments say "pass" where CNTR-MODERNIZATION-004 says pass, and the filter's javadoc says what the contract says (at most 200; no surrogate pair is split). The tool's blobs are stated anew from a clone. (2) **The repeat of the decision table's rows D5 and D16 is given as commands** for each step, with `-r2` names, never through the tool's edit steps again; the line for new missed lines gets the condition the coverage line has. (3) **Start condition C2** names CR-025 as applied at `44c94c51` and checks it by the five documents' blobs. (4) **The screen tests wait three times the turn's limit,** as their model does since BUG-045's code review. (5) **AC-2's count:** one assertion on the count of a refused run with an injection for it, if a planned test can read the count through fixtures that exist; if not, the count is named in the plan's list of what is only read, with the reason. (6) **Two more injections,** for the guards W14 and X10, by the faults the plan review names; they then count as seen failing. (7) **Not built in this story:** a test of a second tap on "Backup" after a refused backup (the depth check's C-4; for the later story on the screen, PO-P), and a general error for a refusal's result without a kind (the contract verification's C-1: the worker never writes such data). The plan's "Not verified" says of the second tap what the depth check read: the new work is the first the screen can see, and the old sentence stays on the row until the new run's first state. (8) The other Shoulds and Coulds of the three gates that are text are taken: the list of what nobody ran, the two clauses of "The marks" that no test shows, that BUG-057's part is taken out by a correction record now, the device step's words, the stale references to `70fb7261`, v4 and v7, the rotation, "no row is converted", the quotation marks, the filter's two stated limits. (9) **Outside this story, from the depth check's run of the library** (its O-2; not read by the orchestrator in the code): a tagged `OK` in place of the go-ahead counts as stored although the text was never sent, and a second go-ahead sends the text twice; the same on the last build. A server that keeps to the protocol does neither. It goes to BUG-051's accepted limit by an addendum at this story's close. (10) **The second round** is for the plan review and the contract verification, on the amended plan; the depth check's verdict stands unless the amendment changes behaviour.

**Orchestrator note, 2026-12-26: the plan gates are passed at the second round; ruling 225.** The plan has Amendment A1 (blob `817d5090`, its tool `36f0258c`): comments and sentences in the contracts' words, the repeats as commands, the screen tests' wait of 30 s, an assertion on the published counts in two tests, three more injections (36 for the story, 1 for BUG-057's part, 7 run again; 50 Gradle runs in three sessions). Plan review, pass 2: PASS (both Blockers cured; the three new failing sets derived by the reviewer and equal to the tool's; the repeat commands run against a stand-in for Gradle). Contract verification, pass 2: PASS (the amendment changed comment lines only in four main files, so the 167 checked sentences stand). Depth check: PASS at the first round. **No gate and no author ran a test of the app.**

**Ruling 225 (orchestrator):** (1) **Where rows D6 and D16 of the plan's decision table answer one run differently, row D16 decides, and row D5 likewise** (the plan review's S-3 of pass 2): a whole-suite run whose only failed test is the one with the known timing fault (the helper `known` prints "only the known timing fault"), or whose only extra failures are those of row D5, gets the step's "Repeat" command once, although the tool also prints `BAD Gradle ended with ['exit=1']`, `DOES NOT MATCH` and `judge-exit=1` for the first run. Every other `BAD` is a stop by row D6. A second occurrence in the repeat is a stop. The developer's brief carries this ruling; the plan is not amended for it. (2) The Coulds of the second round are not taken into the plan: "keeps its mark until Reset or the removal of the account" (it also goes when the kind is switched on again and gone through), a bracket on W19 in section 3.3, one loose sentence in the quality table. They are corrected in the story's closing note and in the hand-over to story U-089. (3) For the close: an addition to CR-025's close-out text Z-3 names the two clauses of "The marks" that no test shows; a try on the device whose tap cannot be placed gets its own words beside Y-4.

**Orchestrator note, 2026-12-26, on the build: session 1 ran as planned; session 2 stopped at its second injection; ruling 226.** Session 1 (runs 1 to 17): the gate at the start 1116 tests, 0 failures, 2 skipped; the red run 39 of 72 failed, as planned; the story's fix 1163, 0, 2; the red run of BUG-057's part 3 of 30; the complete change 1164, 0, 2; the injections M-1 to M-12 each matched its set; no repeat. Package `service` has 158 missed lines where the plan states 160 (fewer is no stop; the code review names the two lines). Session 2: M-13 matched. **M-14 (run 19) did not match (row D4):** the planned test failed with the planned text, and beside it `RefusalTextTest.userName_isReplacedInAnyCase_beforeTheTextIsCut` failed at its second asserting line (`expected: MessageRefusedException: …`, `but was : MailException: <none>`). The fault was restored; the tree is at the state `final`; nothing was adjusted.

**Ruling 226 (orchestrator):** (1) **The expected set of M-14 was wrong in the plan, not the code or a test.** Read by the orchestrator: under M-14 the library writes a refused message's text to the connection; the scripted server reads each line of it as a command (`ScriptedImapServer.kt:101`, `readLine().split(" ", limit = 2)` with two names on the left), and a line without a blank ends that connection's thread with an unchecked exception and closes the socket. The tests of `RefusalTextTest` upload more than once through one transport (`refusal(…)` on the class's `transport`), so every upload after the first refusal meets a conversation that is out of step or closed. The plan's risk R4 said "the other tests open new connections (traced, not run)", which is untrue of these tests; the plan review derived the same set by the same reading. In this one run a test with four uploads passed and one with two failed: what such a test does under M-14 is not determined. (2) **The plan's author amends the plan (Amendment A2):** for M-14 the planned test must fail with the planned text, and the tests that upload again on the same connection after a refusal may fail or pass; the amendment names them by reading, each with its reason, and says that their result under this fault is not determined. The tool judges so. The first run's files stay; M-14 is run again under a name of its own, and the log names both runs. No test, no wait and no code changes. (3) **The same mechanism is looked for in every injection not yet run** (M-15 to M-36, MB-1, the seven runs again): a fault that leaves the scripted server's conversation out of step, or a sentence of the plan that rests on "traced, not run"; the amendment says which sets it read again and what it found. (4) The injections M-1 to M-13 stand as run. Session 2 goes on after the amendment with M-14's second run and M-15 to M-29.

**Orchestrator note, 2026-12-26, on Amendment A2 of the plan (blob `f52a9a5e`, its tool `4b7d489b`): ruling 227.** **Ruling 227 (orchestrator):** (1) **M-14's set as Amendment A2 has it stands, although it is wider than ruling 226 (2) named:** one test must fail with the planned text (`afterARefusal_theNextUploadUsesTheSameConnection`); 23 tests of the three classes with a scripted server may fail or pass; 38 must pass. The plan's author read a second way the fault acts, which needs no second upload: the library writes a message's text in four writes, the server's thread ends at the second and closes the socket, and a later write of the same upload can fail, so that the upload ends as a plain mail failure in place of the refusal (read by the author in the library; a probe with plain sockets outside the app: the fourth write failed in 5 of 300 rounds without a pause and in 295 with a pause of 200 microseconds). What one of the 23 does under this fault is not determined and is not predicted; in run 19 one failed and 22 passed. The injection still shows what it is for (AC-8): the test that reads the server's recorded words fails with them. (2) **R-49-14 stays a required failure,** although it rests on a race with about half a second of room (the close at a cancel against the server's reply 500 ms later): in a may-fail set the run would show nothing. If the test passes there, that is row D4 and a stop, and comes to the orchestrator. (3) **No plan gate is run again for Amendment A2:** it changes a judging set, the tool's judge and the sessions' commands; no test, no wait, no code and no state blob changes (the author ran the tool's state check on the working tree: 24 lines `ok`), and what it rests on is the build's own run 19. The code review and QA judge M-14 from both runs' evidence. (4) The author read the 30 runs not yet run for the same mechanism and changed no set: only M-14 edits the library's write path. That is the author's reading; a set that does not match is a stop as before. (5) The plan with Amendment A2 and these notes are committed before the build goes on; the build's code stays uncommitted in the working tree, and the brief names the new HEAD.

**Orchestrator note, 2026-12-26, after the build, the two reviews and the check on a device: ruling 228.** The build is complete (51 Gradle runs in three sessions; one stop, at run 19, ruled by 226 and 227): at the end gate 1164 tests, 0 failures, 2 skipped; 37 injections and 7 runs again, each matching its set (M-14 at its second run, under Amendment A2); every one of the 48 new tests seen failing at least once; no repeat; the test with the known timing fault failed in none of the four whole-suite runs. Code review: PASS (no blocker, 4 warnings). Security review: PASS (nothing above Low; 6 Low). The check on a device (`U-088/evidence/device-check.txt`): an ordinary manual backup ended in "Done" with its count, a second one found nothing, the idle row shows the newest item's date; three tries of BUG-057's part with a tap on "Stop" about 0.2 s after the first message's "sending" line: each run ended as a cancellation 1.4 to 1.9 s after the tap with no line for a stored message and no warning, and the next backup took both messages. No refusal was seen on the device, and none can be made there.

**Ruling 228 (orchestrator):** (1) **The code review's W-1 is no breach of IC-6 and changes nothing before the commit.** Read by the orchestrator (`BackupWorker.kt:358-377`): the older paragraph of the loop's comment says that an exception of the upload "propagates out of the loop", and the paragraph right behind it, added by this story, begins "one failure does not leave the loop" and says what a refusal does. The comment as a whole says what the code does; the older sentence is reworded at the worker's next edit, which is story U-089's (hand-over). A change of one comment now would be an amendment of the plan and a new build of the end state. (2) **W-2 is a wording for the close:** "its folder is not used again" is true of the folder object of the refused kind, not of the mailbox; SMS and MMS share a label by default, so after a refused SMS the MMS of the same pass go into the same mailbox. An addition to CR-025's close-out says so in CNTR-MODERNIZATION-004, and story U-073 gets a hand-over line. (3) **W-3 goes to BUG-039 as an item:** the scripted server of the tests ends a connection's thread at a line without a blank and answers `OK` to any command it does not know. (4) **W-4:** AC-9 and Verification step 5 name a file `mutation-log.md`. The record of the injections is the table of the implementation log with its 45 evidence files, as the plan's section 8 has it; that is taken as AC-9's record, and the closing note says so. (5) **The six Low findings of the security review go to one bug record at the close** (low): the server's words can close the app's quotation marks themselves; an account name stored with a blank at its end is not found in a text that has it without; the filter runs over the whole line before the cut (16.5 s for a line of 40 million characters on a desktop); only the adapter's one call filters; the filtered text is stored with failed quiet one-time backups, where nothing shows it; the filter has run on desktop Java only. Its note N-4 (a tagged reply that is no status reply, with `[ALERT]` and a list behind it, would throw an unchecked exception across the port; the same at HEAD; reasoned, not run) goes into the same record. (6) **The two lines of package `service` that are covered beyond the plan's figure are not named:** the code review found them in files this change does not touch, the same in three runs; no Gradle run is spent on them. (7) By the orchestrator's mistake the app on the virtual device was force-stopped once during the check and opened again right after (its scheduled jobs: 0 before the start, 2 after it; settings unchanged; no data cleared). The evidence file says so.

**Orchestrator, closing note, 2026-12-26: ruling 229.** The story is built (code commit `83d6272f`), reviewed, checked on a device and validated (QA: PASS, its own executed gate run 1164 tests, 0 failures, 2 skipped; of 18 criteria 8 met as written and 10 by a ruling's reading or as far as due). CR-025's close-out is applied (33 close-out edits in five documents; no note of open code is left).

**Ruling 229 (orchestrator), for the close:** (1) **The filter's time on a very long line** (the security review's S-3; BUG-061, item 3) stands as one sentence among the stated limits of "The server's reason" in CNTR-MODERNIZATION-007, not as an eleventh limit in CNTR-MODERNIZATION-004's Rule 9: Rule 9 states its 5 s for a thread that waits on a mail connection and does not call its limits complete (read by the change record's reviewer and its author in the closed text); that a cancel does not end the filter is the security review's reasoning, run by nobody. (2) **Close-out edit Y-10 stands as written:** it says of the one test of BUG-057's part that a cancelled run uploads nothing and that the next backup takes the message, and that the test failed without the check. Only the count of uploads was ever the failing line; the sentence does not say otherwise, and on the device the backup after each of three stopped runs took both messages. (3) **The Coulds of the plan gates' second round** (ruling 225 (2)), corrected here and in the hand-over to story U-089: a kind that is switched off keeps its mark until it is switched on again and gone through, or until Reset or the removal of the account (the plan's section 3.2 named only the last two); the bracket on W19 in the plan's section 3.3 names a case W19 does not run; one sentence of the plan's quality table still says "stepped over without a read", where the amended text says that no row is converted and the cursor is moved through them. (4) **What the build's record found beside the QA record** (the change record's author, from all 47 evidence files of the red runs and the injections): the `MANUAL` case of a refusal in a second pass was seen failing, under M-15; QA's record has it among the cases that only passed. The contracts' close-out texts say which asserting lines failed in no run. (5) **AC-11's commands with the end commit,** run by the orchestrator at `83d6272f`: `git diff --name-only 9129eeda 83d6272f -- app/src/main k9mail-vendored` lists 14 files, all of "Affected Code"; for the design, requirement and build files it prints nothing; 1164 `@Test` annotations at `83d6272f`, 1116 at `9129eeda`. (6) **Raised at the close:** bug record BUG-061 (low; the security review's findings on the server's words and the filter; the number BUG-060 is not used); item 12 of BUG-039 (the tests' scripted server); addenda to BUG-051, BUG-052, BUG-057 and to stories U-089 and U-073. BUG-057 stays open with its criteria 2 to 5. (7) **Open for the product owner, none of them blocking:** the working assumptions WA-1 to WA-5 as built, with the two consequences of WA-4 and the one of WA-5 that the plan's scope concerns SC-5 and SC-10 name; whether BUG-057's part stays (it is built; the check on a device showed three stopped runs that ended before an upload); the order of the sentence on the screen (BUG-061, item 1).

**What nobody has shown** (QA's list, kept here so that the PASS is not read for more): a refusal by a real mail server, what it writes and in which character set; anything of a refusal on a device, over TLS or under the real WorkManager; the filter on Android's own runtime; that a mark outlives the process; a run that ends in success after its first pass noted a refusal; a limit per backup used up by waiting refused entries; the real retry waits and what WorkManager does with failed periodic work; the screen between attempts, after a second tap, a rotation or a process death; BUG-057's part with real sockets in a test; that no second copy arose in the mail account.

## Review Findings
<!-- Summarized from workspace artifacts -->

- **Plan gates** (`U-088/plan-review.md`, `contract-verification.md`, `expert-depth-check.md`): round one: plan review FAIL (untrue sentences and code comments; a repeat that the decision table ordered and the steps could not run), contract verification FAIL (three Blockers in the plan's words; 167 contract sentences checked against the planned code, none untrue), depth check PASS (a model of the planned loop over 218,664 attempts in every order of events; the filter on every code point; the planned library files against a scripted server; the scheduler and WorkManager 2.9.1's class files read). Round two, on Amendment A1: plan review PASS and contract verification PASS. No gate ran a test of the app. The plan review derived the expected failing set of every injection by reading and found them equal to the plan's; the set of M-14 was wrong all the same (rulings 226 and 227).
- **Build** (`U-088/implementation-log.md`, 72 evidence files): 51 Gradle runs in three sessions. Red run 39 of 72 as planned; the complete change 1164 tests, 0 failures, 2 skipped; 37 injections and 7 runs again, each matching its set; every one of the 48 new tests seen failing at least once. One stop, at run 19: under injection M-14 a test failed beside the plan's set, because that fault breaks the scripted server's conversation; Amendment A2 gave M-14 a required failure and a set of 23 tests whose result under the fault is not determined; the second run matched. No repeat; the test with the known timing fault failed in no whole-suite run.
- **Code review** (`U-088/review-code.md`): PASS, no blocker. W-1 (one older sentence of the loop's comment is untrue alone and corrected by the paragraph behind it): ruling 228 (1), reworded with story U-089. W-2 ("its folder is not used again" is true of the folder object, not of the mailbox): CR-025's close-out and the hand-over to U-073. W-3 (the scripted server ends a thread at a line without a blank): BUG-039, item 12. W-4 (AC-9 names a file `mutation-log.md`): the record is the log's table with its evidence files, ruling 228 (4). The two lines of package `service` covered beyond the plan's figure are in files the change does not touch and were not named.
- **Security review** (`U-088/review-security.md`): PASS; nothing above Low. The server's text is used in five places and acts as nothing but text; the built filter was run on every code point, 35 hostile texts and 300,000 random ones. S-1 to S-6 and the note N-4: bug record BUG-061; five of them also stated in the contracts at the close-out; S-4 handed to U-073, S-5 to U-089.
- **QA** (`U-088/qa-results.md`): PASS; 18 criteria, 8 met as written, 10 by a ruling's reading or as far as due; its own executed gate run green (1164, 0, 2); all 48 new tests found failing in the evidence; AC-8's assertion failed in both runs of M-14. Its list of what nothing has shown stands in the closing note above.
- **Device** (`U-088/evidence/device-check.txt`): an ordinary manual backup, a second one and the idle row as before; three tries of BUG-057's part, each stopped about 0.2 s after the first message's "sending" line and ended as a cancellation 1.4 to 1.9 s later with no upload recorded; no refusal can be made there. One force-stop of the app by the orchestrator's mistake, recorded.
- **Change record:** CR-025 (three rounds and two review passes before the build: FAIL on three sentences that said more than was known, then PASS; an addition at the close with seven replaced and ten new close-out edits, reviewed once and corrected in a last round). Its author found the plan's proposed sentence "such a run never returns a success" untrue of the plan's own code, and six of its own close-out sentences beyond what their tests show.

## Notes

**Where the sources differ, and which one this story follows.**
- PO-U says "stop and retry"; PO-X, the later decision, ends a manual backup after one attempt if only refusals happened. The refused message is still tried again by the next backup, so nothing is skipped.
- PO-X says that automatic backups keep their quiet retries; ruling 195 takes the quick ones away for a refusal that is already known (WA-4).
- The security review asks to "wait longer" between repeats and to try at least daily (its point 8). Ruling 195 takes the simple form: one try for each trigger. Every schedule the app offers tries at least daily (F-10); with the schedule "Never" and no new message nothing tries, as today.

### Addendum of 2026-12-25 (from the close of story U-085)

For the planner, from U-085's plan (section 11) and its security review:

- `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt` has the blob `2d479c4dfea36440e6fa84eff57e4faa7d973400` since U-085; the lines below `:309` moved up by two, nothing else changed.
- **A read of the phone's SMS that ends early is a further way into the state this story's SC-8 accepts** (a backup that could not read the SMS counts as complete): such a run takes no SMS and ends in success, so it would remove an SMS refusal mark (AC-4 (d)). Nothing this story has to detect; the plan should say so.
- **The general failure reason can hold a provider's own text** (`BackupWorker.kt:160-163`: a read error in the window rows, in the first run's rows, or of a class the seed does not catch; security review of U-085, I-1). The screen shows a fixed text today (`activity/MainViewModel.kt:252-254`). What this story shows of a refusal must be its own named and filtered data and never this general reason.

### Addendum of 2026-12-25 (from the close of BUG-049)

For the planner. BUG-049 is done (code `0846512f`): `service/BackupWorker.kt` has the blob `e0f4b4fafd5f44c11405839e43571ca33f04bad2` (10 lines added, 2 removed), `service/WorkerCancellation.kt` holds the new helper `closingTransport`, the port has `close()`, and CNTR-MODERNIZATION-004 is at version 7 and CNTR-MODERNIZATION-007 at version 4 (CR-023, CR-024); this story's own change record starts from those versions.

- **Start condition 5 is answered: yes.** A backup closes the connections of each transport it has used when its work has ended, pooled ones included.
- **Every use of a mail transport by a backup stands inside `closingTransport`** (CNTR-MODERNIZATION-004, Rule 9: "every mail transport on which the run has called an operation"). A transport this story uses anywhere else is not closed at a cancel.
- **A class that wraps a transport must pass `close()` on** (CNTR-MODERNIZATION-007, Rule 7): Kotlin's `by` delegation does not forward an interface's default method, by the code review's reading (not confirmed by a compile): a wrapper written `: MailTransport by inner` would answer `close()` with the default that does nothing.
- **A cancelled backup now ends as a cancellation also when the exception it sees is a `MailException`** (`rethrowIfCancelled` at the head of the two catch sites): a refusal that arrives in a cancelled run is not a refusal to record. And **in the test row "cancelled during the first MMS" (AC-3) the grace of 2 s decides what the server and the record hold:** the test either lets the server confirm within the grace (stored and recorded) or waits the grace out before it expects the close.
- **After a cut, a further call on the same folder can throw an unchecked exception across the port** when the cut connection cannot be replaced (CNTR-MODERNIZATION-007, Error Handling; neighbour (c) of BUG-049's notes): a run that goes on with other kinds after a refusal must not use a folder whose connection was lost.
- **BUG-057** (a cancel during the first message of a backup can leave a second copy) asks for two lines in this story's loop: `backupCursors` opens the folder, asks whether the run is cancelled, and then calls `appendBatchAndUpdateWatermark` as it stands. The product owner is asked whether it is built with this story (ruling 217 (2)).
- `retryCursors` is never closed (`BackupWorker.kt:527-535`, as before; BUG-035, item 2; BUG-049's code review).
