---
type: story
status: planned
sprint: '026'
artifact_type: user-story
priority: high
complexity: high
parallel_eligible: false
iteration: 1
requirements:
  - REQ-MODERNIZATION-013
  - REQ-MODERNIZATION-016
  - REQ-MODERNIZATION-020
design_docs:
  - DES-MODERNIZATION-005
integration_contracts:
  - CNTR-MODERNIZATION-004
  - CNTR-MODERNIZATION-006
  - CNTR-MODERNIZATION-007
dependencies: []
change_records: []
related_items:
  - BUG-018
  - BUG-036
  - BUG-040
  - BUG-050
  - BUG-058
  - U-016
  - U-074
  - U-081
  - U-084
  - U-085
  - U-091
platforms: []
tags:
  - restore
  - checkpoint
  - silent-failure
gate_additions: []
id: U-090
title: A restore examines every message and ends with its true result
pipeline: ''
domain: modernization
requirement_source: bug:BUG-040
updated_at: '2026-12-27T13:22:50.847Z'
---

# U-090: A Restore Examines Every Message and Ends with Its True Result

## Story
As the owner of this private, unpublished SMS Backup+ build (its only user),
I want a restore to look at every message in my backup, and to say truthfully how many it restored, found already there, could not restore and did not look at,
So that I can trust "Done", and know when to start the restore again.

## What the owner will see

| | Today | After this story |
|---|-------|------------------|
| A restore that puts messages back, Android 16 | "Error", although every message is back | "Done", with the number restored and the number already there |
| A new restore after one you stopped | Starts somewhere in the middle and says "Done"; earlier messages are not looked at | Starts at the first message |
| The connection is lost part-way | "Done", with a smaller number | The app tries again, up to four times, and goes on where it was. After about 10 minutes without progress at the latest it stops: "Restore incomplete", with the numbers |
| One message cannot be read | Left out without a word | Left out, and the line says that one could not be restored |
| You stop a restore | "0/0 items successfully restored." | The real numbers, for example "5/33 items successfully restored." |

On Android 10 and later the app is closed about a second after the restore ends (BUG-040, item 1), so these lines are hardly seen. Story U-091 brings the notification; this story gives it the numbers.

## Source and scope

**Decided (Record 110, ruling 253, addenda of 2026-12-27; binding):** a restore the user starts begins at the first message; a run that WorkManager starts again by itself may go on from its checkpoint, but skips only what was handled; BUG-018, BUG-036 and BUG-040 item 2 are built here; of BUG-050 only what the restore's counts need. After a lost connection the restore keeps trying, but **after about 10 minutes without progress it ends as incomplete** (the product owner, ruling 262); the cap of INV-3 stays and can end it sooner. BUG-048, which had to come first, is done.

| Record | Here | Not here |
|--------|------|----------|
| BUG-018 | all: AC-1, AC-10, AC-11 | whether the thread refresh is still needed at all |
| BUG-036 | all: AC-6 to AC-8, AC-10, AC-11 | the unchecked final reply of `ImapFolder.fetch` itself (Scope Concern 3) |
| BUG-040 item 2 | cases a to h: AC-2 to AC-5 | item 1 (the role, the notification): U-091 |
| BUG-050 | item 1; item 2 for a restore | items 3 to 6; item 2 for a backup |
| BUG-058 | what a lost connection does to later messages (its AC-2, AC-3); an unchecked exception from the import of a body (part of its AC-4) | closing the connections at the end and at a cancel (AC-1): U-091, ruling 254; unchecked exceptions of the other operations; the 300 s limit for the list of a very large folder (AC-5) |

**Terms.** *Request*: one enqueued restore, from the tap to its final state; it keeps one WorkManager id over all its attempts. *Attempt*: one start of the worker for a request. *Handled*: the message was put on the phone, or found there, or left out by rule. *Selected*: what the restore settings pick from the folders in this attempt. *Progress*: one more message handled or given up on (ruling 262); D-10 adds one finer step. *The limit*: 10 minutes (600 s) without progress.

**Short names:** `RW` = `service/RestoreWorker.kt`, `Port` = `mail/transport/MailTransport.java`, `K9` = `mail/transport/K9MailTransport.java`, `VM` = `activity/MainViewModel.kt`, `SP` = `activity/StatusPreference.java`, `IF` = the vendored `ImapFolder.java`, `Parser` = the vendored `ImapResponseParser.java`; all app paths under `app/src/main/java/com/zegoggles/smssync/`.

## The behaviour today (read at `19531d7c`; the lines cited here are the same at `9fff9dc7`)

1. **The thread refresh can fail the restore.** `RW:626` deletes `content://sms/conversations/-1` without a guard. It is called after both loops (`RW:325`, `:411`) and in the `MailException` branch (`RW:263`), where a throw also replaces the retry. The exception ends in `RW:190-194` as `Result.failure`, before the checkpoint is cleared (`RW:334`). Run on Android 16 by story U-073 (step 7 of its device check): "Unknown URL", result FAILURE, the message was back.
2. **The checkpoint is a list position.** Written only after an insert (`RW:472`, `:556`), read by every run (`RW:294-300`), cleared only on success (`RW:334`, `:420`). It names no request, account or folder. A cancel, a second request, a stop, a failure or a retry leaves it, and the next restore the user starts uses it. Position 0 means "none" (`RestoreCheckpointStore.kt:64`), so a checkpoint of the first message alone is ignored. BUG-040's table a to h follows from this.
3. **The list is made anew by each attempt** (`RW:233-245`): SMS, then calls. In a folder within the limit the order is oldest UID first; above the limit it is the newest by sent date (`K9`, `getMessagesInternal`; `mail/BackupImapStore.java` holds the same code but is constructed only by its own tests). The default limit is 500.
4. **A lost connection is taken for unreadable messages.** `K9:325-334` turns every checked exception and every `IllegalArgumentException` into `MessageImportResult.failure(uid)`. An I/O error has closed the folder by then (`IF:1384-1394`), so each later fetch fails in `checkOpen` (`IF:1378-1382`). `RW:522-525` skips each, the loop ends, the checkpoint is cleared, the result is a success. BUG-036's line numbers are older; its description holds.
5. **An unchecked exception can cross the port.** `Parser:47-49` rethrows what a body's callback threw as a `RuntimeException`. The command's final reply is then still unread on that connection, and `fetch` does not compare tags (`IF:733-789`), so the next fetch would read the old reply and end without its message. That happens only if nothing of the body was read, for example when the reply names the body before the UID. If some or all of it was read, `Parser:368-390` skips the rest and then reads the body's length a second time: nothing more comes, and the read ends by its limit of 120 s as an I/O error. `fetch` can also throw a checked exception after its command was sent (`IF:778`), again with the final reply unread and the folder open. So such a connection must not be used again: **catching the exception alone would turn one bad message into many "unreadable" ones.** Today it ends the restore as a failure.
6. **The result has one count.** `restored_count` is the size of two id sets of this worker object (`RW:330`), so an earlier attempt's messages are missing from it. `VM:308-318` passes 0 for duplicates, and zeros for a failed and a cancelled restore. The running progress never carries the restored count (`RW:315-319`).
7. **An insert that the phone rejects may count as restored.** `RW:462` checks only for `null`. The platform answers an insert from an app without the right to write SMS with a made-up address that ends in `0` (general knowledge of Android's `ContentProvider`; not run here). It would be counted, raise the watermark (`RW:467`) and move the checkpoint.
8. **`RW:733-736` says that the scheduler sets the input key `unique_work_name`. It does not** (`scheduler/WorkManagerScheduler.kt:476-480`); the default is used. `RestoreSchedulerConfig.checkpointKey` is read by nobody in `app/src/main`.
9. **Nothing limits the whole.** No time is kept over the attempts, and no call is ended from outside. L-8 has the times.

## Decisions of this story

| # | Question | Decision | Why |
|---|----------|----------|-----|
| D-1 | How is a run WorkManager starts again told from one the user starts? | By the **request's id** (`WorkerParameters.id`), written into the checkpoint. A checkpoint with another id, or none, is ignored | It is the same over retries, stops and process death, and new with every tap. The checkpoint says itself whose it is. An attempt count above 0 says only that this request ran before, not that the checkpoint is its own. A clear at the request can be undone by the replaced run, which may still write after it |
| D-2 | What does the checkpoint name? | Request id; a fingerprint of the account and server and of each folder's name; per kind the **UIDs handled**; the counts so far, the not restorable ones included; the **number selected in the last list that was read**; the **UIDs on which the connection broke, with how often**; the UIDs counted as not restorable; the **time of the last progress** (D-8) and how far the list had come (D-10). No position | The list changes between attempts (cases b, c, d). "Everything up to UID x" is wrong above the limit, where the order is by date and an older UID can move into the selection. The last two are needed by D-7 and by an attempt that ends before it has a list (AC-6 (e)) |
| D-3 | Why not start over in every attempt? It would be the simplest, and the duplicate checks make it safe | Resume | Starting over fetches every body again: measured on the virtual device 100 messages in 14 s (U-073) and 28 in 3.5 s (U-071), 3.5 s for one in BUG-018's run; so 10,000 messages take between 20 minutes and 10 hours. With at most five attempts per series of failures, a long restore over a weak connection would never get past the same point |
| D-4 | UIDVALIDITY | Not in the checkpoint. Limit L-1 | UIDs change their meaning only if the label is deleted and made again between two attempts of one request. The library asks for the value and drops the answer (`IF:275`). A restore started by hand recovers |
| D-5 | A lost connection or one bad message? | By where it fails: **any exception that leaves the library's `fetch`, checked or not, is a lost connection**, and the transport is closed. Only a failure after `fetch` has returned is this message | Neither the exception's class nor the folder's state tells (point 5). A `NO` and a vanished UID throw nothing: `fetch` returns, the message has no header, and the converter says so (`mail/MessageConverter.java:206-210`) |
| D-6 | What follows a lost connection? | The attempt stops at once and asks for a retry through `retryOrGiveUp`; at the cap, or if the next attempt would start past the limit, the request ends as **incomplete**, with counts | The rule for every other mail failure of a restore (INV-3), and ruling 262 |
| D-7 | A message that itself breaks the connection each time | The next attempt examines it **last**. If the connection breaks on it again, it is counted as not restorable and not fetched again in this request | Otherwise one bad message blocks all behind it, in every restore |
| D-8 | Which clock for the last progress? | The time since the phone was started, sleep included (`SystemClock.elapsedRealtime`), stored with the number of that start (`Settings.Global.BOOT_COUNT`). The wall clock is not used. After a restart of the phone the time starts anew, **once** for that start | The wall clock can jump: forward it would end a healthy restore, backward it would make the limit endless. The other clock cannot, but begins at 0 with the phone. The time the phone was off is not held against the restore, and each new start of the time needs a real restart |
| D-9 | How is a call that hangs ended? | A watch on a thread of its own closes the transport when the limit has run out. The worker then ends as incomplete, not with a retry | Only the close ends a waiting read (CNTR-MODERNIZATION-007, Rule 7). No grace is needed: an insert on the phone is not cut by it |
| D-10 | Can a healthy restore be without a handled message for 10 minutes? | Yes, in one step: the list of a very large folder. So **each answer that brings the list further than it had come since the last handled message** counts as progress too: the list of one folder, and each 100 dates | See "What takes long". Without "further than", a server that gives the list and then falls silent would renew the time in every attempt, up to 17.5 minutes |

## Acceptance Criteria

"**Red**" fails on today's code for the reason given; "guard" passes today and must go on passing. Unless a criterion says otherwise, tests drive the real `RestoreWorker` through `doWork()` with a scripted transport and the fake SMS and call-log providers.

### A. The end of a restore is not spoiled by its last step

- [ ] AC-1 (thread refresh is best effort; **red**, BUG-018): Given a provider that throws `IllegalArgumentException`, and in a second test `SecurityException`, on the delete of `content://sms/conversations/-1`,
  - (a) when a restore has put at least one SMS back, then the result is a success with state `FINISHED_RESTORE` and its counts, the checkpoint is gone, and exactly one warning carries the exception;
  - (b) when the restore instead met a `MailException` after an insert, then it still asks for a retry.
  - Any other exception type is not caught there.

### B. Which messages a restore examines

- [ ] AC-2 (a restore the user starts begins at the first message; **red**): Given a checkpoint left by another request, when a new request runs, then the transport is asked for the body of **every** selected message. One test each: (a) an earlier request was cancelled and one of its messages was deleted on the phone: it comes back; (b) messages were deleted on the server; (e) another account, and another folder name; (f) the list is shorter than the old checkpoint; (g) all SMS were removed from the phone. The letters are those of BUG-040's table.
- [ ] AC-3 (an attempt of the same request skips only what was handled; **red** for (c), (d) and the deletion): Given an attempt that handled k messages and was interrupted, when the same request runs again, then each selected message that was not handled is asked for exactly once, no handled one is asked for, and nothing is on the phone twice. Tests: nothing changed; an earlier message deleted on the server; (c) above the limit with new messages in the folder; (d) new SMS while the first attempt had already reached the calls; k = 1; a handled message that was a duplicate.
- [ ] AC-4 (a foreign, old or damaged checkpoint is never applied; **red**): the attempt begins at the first message and does not fail, when the stored value (a) has another request's id; (b) has this id but another account or folder name; (c) is the whole number an earlier version wrote under `checkpoint_RESTORE`; (d) cannot be read. Case (a) also covers a checkpoint that Android's app backup or a transfer brought to another phone (case h). The stored value holds no e-mail address, phone number or message text in readable form.
  - A new request takes the checkpoint over when it starts, before it asks for its first message. From then on a write or a clear by another request changes nothing in it. Test: the last write of a replaced run comes after the first write of the new one; the new request's UIDs and counts are untouched, and its next attempt goes on from them.
- [ ] AC-5 (write order; guard, reworded for the new form): for each insert the checkpoint is stored durably after the insert and before the next message is asked for. A process that dies between the two puts nothing on the phone twice.

### C. A lost connection and an unreadable message

- [ ] AC-6 (lost connection; **red**): Given n selected messages and a connection that is lost at message m,
  - (a) no body is asked for after m in that attempt, of either kind; the attempt asks for a retry (attempts 0 to 3, unless AC-17 ends the request); the checkpoint holds the messages before m;
  - (b) the next attempt, with a good connection, restores the rest, and the request ends as finished with counts over **both** attempts;
  - (c) at attempt 4, within the limit, the result is a failure with state `INCOMPLETE_RESTORE`, the reason `backoff_cap_exceeded` and the counts of AC-10;
  - (d) shown with the real `K9MailTransport` against the scripted IMAP server: the server closes the connection in the middle of a body; and an answer that the time limit of CNTR-MODERNIZATION-007, Rule 7, cuts;
  - (e) the list was read in attempt 0 and every later attempt fails before its own list (the transport cannot be made; the login fails): the end at the cap still carries `INCOMPLETE_RESTORE` and all counts of AC-10, and they add up. The same when a renewed login fails.
- [ ] AC-7 (one message cannot be restored; the count is **red**; (d) and the unchecked part of (c) also fail the whole restore today): it is counted, all others are restored, and the restore ends as finished. Cases: (a) the server answers the fetch with `NO`; (b) the message is gone from the server since the list was made; (c) the content cannot be converted, also when the conversion ends in an unchecked exception, such as a `SecurityException` from the contacts look-up; (d) date or address is missing, so that the duplicate check asks the provider with a null value (`RW:604-608`); (e) the provider returns `null` for its insert. Such a message is not "handled": a later attempt of the request tries it again and counts it once.
- [ ] AC-8 (a message that breaks its connection; **red**): Given one message of five whose body the mail library cannot take in, real transport and scripted server, in two cases, (a) it fails before the body is read (the reply names the body before the UID) and (b) it fails after some or all of the body was read, which shows as a read that times out, then no exception crosses the port, no later command goes over that connection, and the request ends as finished with 4 restored and 1 not restorable, after two attempts. With two such messages it ends as finished, all others restored, by attempt 3 at the latest.
- [ ] AC-9 (the phone rejects an SMS; **red**): Given a provider that answers an insert with an address ending in `/0`, then the message is counted as not restorable, the watermark is not raised for it, the checkpoint does not hold it, and the attempt ends at once, without a retry, as a failure with state `INCOMPLETE_RESTORE`, reason `sms_not_stored` and the counts.
- [ ] AC-16 (the time of the last progress; **red**): Given a clock that the test sets (time since the phone's start, number of that start),
  - (a) the time is set when the first attempt of a request takes the checkpoint over, before its first call to the server, and by each message that is handled, or counted as not restorable for the first time in this request. A new attempt, a renewed login, a new process, a handled message that is skipped, and a message that fails once more do **not** set it;
  - (b) when the wall clock is put forward or back by a day between two attempts, then nothing changes;
  - (c) when the phone was restarted (another start number, or, if the phone gives none, a time smaller than the stored one), then the first to ask afterwards sets the time anew and stores it before any call to the server; a second attempt in the same start does not;
  - (d) after a process death the stored time is at most 60 s behind the true one, also in a long run of messages that were already there.
- [ ] AC-17 (an end in place of a retry; **red**): Given an attempt that has lost its connection, or failed with any other `MailException`, then the first line that applies decides:
  1. the run is cancelled: it ends as cancelled (AC-13);
  2. the limit has run out: failure, `INCOMPLETE_RESTORE`, reason `no_progress`;
  3. it is attempt 4 or later: failure with `backoff_cap_exceeded` (AC-6 (c); without a state if no list was ever read, as today);
  4. the time since the last progress plus WorkManager's next wait (30, 60, 120, 240 s) is 600 s or more: the same as 2, at once;
  5. otherwise: a retry.
  - Tests: each line; line 4 at 599 s and at 600 s; the rows of L-8's table, with the clock set by hand. An attempt that starts when the limit has already run out (a sleeping phone, a process that was dead for long) ends as in 2 without a call to the server.
- [ ] AC-18 (a call that hangs; **red**): Given a server that is silent, or sends one byte now and then, in the login, in the list or in a body, when the limit runs out, then the transport in use is closed (after a renewed login the second one), the call ends, no further message is asked for, and the run ends as a failure with `INCOMPLETE_RESTORE`, `no_progress` and the counts of the checkpoint.
  - (a) It is no retry and no cancellation. A cancel at the same moment wins.
  - (b) A message that was put on the phone while the transport was being closed is counted; the run still ends as incomplete.
  - (c) When every selected message has been examined, the limit ends nothing any more: the restore ends as finished.
  - (d) No watch outlives its attempt, and none closes the transport of another.
  - The tests set the clock and wake the watch; one test runs the real transport against the scripted server with a limit of about a second.
- [ ] AC-19 (slow but healthy; guard for the limit, **red** without D-10): with the clock set by hand, a restore is not ended when (a) each message takes 9 minutes; (b) the list of a folder with 3,000 messages above "Items per restore" comes in 30 answers, one a minute; (c) after a handled message the connection is lost and the next attempt needs that list again. But (d) a server that gives the whole list in each attempt and then falls silent at the first message does not renew the time: the request ends within 10 minutes of the last answer of the **first** list.

### D. The numbers

- [ ] AC-10 (the result; **red**): every end of a request whose list was read at least once, whether finished or failed for any reason, carries the values below as named constants of the worker. They are totals of the request over all its attempts and over a login renewed part-way. An end without a list of its own takes them from the checkpoint. A request that the limit ends before any list was read carries the state and the reason too, with all counts 0. A failed end is always `INCOMPLETE_RESTORE`, also after a refused login.

  | Key | Meaning |
  |-----|---------|
  | `state` | `FINISHED_RESTORE`: every selected message was examined. `INCOMPLETE_RESTORE` (new): not every one was, or the phone rejected one |
  | `restored_count` | put on the phone by this request |
  | `already_there_count` (new) | found on the phone, not inserted |
  | `not_restorable_count` (new) | AC-7 and AC-8 |
  | `left_out_count` (new) | read, but of a kind the app does not put back, such as a draft or an unsent SMS (`RW:452-455`, `:530`) |
  | `not_examined_count` (new) | selected and not looked at; 0 when finished |
  | `items_to_restore` | the sum of the five counts above, in every end |
  | `failure_reason` | stands beside `state` in every failed end; the names of today, `sms_not_stored` (new, AC-9) and `no_progress` (new, AC-17, AC-18) |

  A test with one message of each kind checks each value and the sum; a second does so over two attempts. The BUG-018 scene (8 on the server, 3 on the phone) gives 5 and 3. A restore with both kinds switched off keeps its result without counts. The progress of a running restore carries the same counts.
- [ ] AC-11 (the screen; **red**; bound status row, English): (a) finished: today's text with the real number of duplicates; if some could not be restored, one more sentence with their number; (b) incomplete: headline and line of their own with the numbers, and the advice to start the restore again; if no list was read (`items_to_restore` is 0), "Nothing was checked." in place of the numbers; the screen's state stays a finished one, so the SMS role goes back as today; (c) cancelled: today's text with the restored count and the total that the screen last received, not the position; (d) a restore that failed before any list was read is shown as today. New strings stand in `values/strings.xml` only; no existing string changes its meaning.

### E. What must not break, and proof

- [ ] AC-12 (backup and watermark; guard): Given a restore that ends incomplete after k messages and a new SMS that arrived meanwhile, when a backup runs, then the new SMS is uploaded and no restored SMS is. (A restored call newer than the call watermark is uploaded again, as today: `RW:543-564` raises none.) When the restore is then started again, every message is on the phone once. The entry before the insert, the raise after it and "only to a higher date" stay (stories U-070, U-084, U-085; their tests pass unedited).
- [ ] AC-13 (cancel; **red** for a loss during login, opening of a folder or list; guard in the loop): a cancel ends the run as cancelled, also when the connection is lost at the same moment; no result, no retry; the loop stops before the next message. Today `RW:260-264` and `:186-189` return a retry without asking for the cancel. A refused login keeps its own end, as in a backup.
- [ ] AC-14 (each new test detects something): the plan lists injections, each with the tests it must fail, among them: the refresh's guard removed; the request id not compared; the folder name not compared; UIDs of the two kinds mixed; a loss treated as unreadable; an unreadable message treated as a loss; the broken connection used again; a checked exception of `fetch` treated as unreadable; the counts not carried over; the size of the last list not stored; a replaced run's write accepted; the cancel not asked at a loss during login; `/0` accepted; for the limit: the time not stored; set anew by each attempt, or by a renewed login; taken from the wall clock; a restart of the phone not noticed, or noticed in every attempt; a message that fails once more sets it; the next wait left out of the sum; the cap asked after line 4; the watch never closes, or closes the first transport after a renewed login; the end by the limit returned as a retry, or as a cancellation, or without its counts; a finished restore ended by the limit; an answer of the list not counted; every answer counted in every attempt. Each is applied alone and taken back.
- [ ] AC-15 (gate): unit tests, 18 coverage floors and lint pass; the `@Test` count is that of this story's start (1254 at `9fff9dc7`) plus the new ones minus those removed by name in the plan.

### Integration Criteria

- [ ] IC-1 (the port): the import's report tells "this message" from "the connection" in the app's own terms, without a library type. It stays a report and is not thrown (`K9MailTransportPortMethodsTest.java` expects a report for each checked exception). `Port`, `K9`, `MessageImportResult` and every implementation in the tests follow (`LateVisibleSmsFixtures.kt`, `RestoreWorkerIntegrationTest.kt`, `RestoreWorkerRetryCapTest.kt`, `BackupWorkerIntegrationTest.kt`, `BackupWorkerWatermarkTest.kt`). The decision of D-5 is made at one place, in `K9`. After a report of a lost connection the worker closes the transport by the port's `close()` (`K9:291-294`), which closes every connection and opens none; the attempt ends anyway. `getMessages` tells the worker of each answer that brings the list further (AC-19), without a library type. The adapter can do this without a change in the vendored library: it asks for the dates in portions of 100, as the library does by itself (`IF:714`), or passes a listener to `fetch`.
- [ ] IC-2 (the checkpoint store): port, adapter, Hilt binding (`di/CheckpointModule.kt`) and test double change together; the port still names no Android type.
- [ ] IC-3 (one loop): the tests and production run the same restore loop. Today `executeRestoreWithValues` (`RW:373-434`) is a second copy that only tests call; it goes, or hands over to the one loop.
- [ ] IC-4 (for U-091; the names stand in AC-10's table and nowhere else): the states, counts and reasons of that table are all that U-091 needs for "finished", "incomplete" and "failed". A failed end without `state` is a restore that never read a list. `INCOMPLETE_RESTORE` with `items_to_restore` 0 is one that the limit ended before it read a list. For "cancelled" WorkManager keeps no result; U-091 takes the numbers from the checkpoint, which names its request, holds the same counts, stays after a cancel and after an incomplete end, and is gone after a finished one or once a new request has started.
  - **For the end while no worker runs** U-091 also gets, usable without a worker: the limit as one named constant (600 s); from the checkpoint the request's id and the time of the last progress; one function that says how much of the limit is left for that request, or that it has run out. The rules of AC-16 are in this function alone, the new start after a restart of the phone included. It knows nothing of a request that has not started yet (no time is set), and it does not say whether the request still lives: that is asked of WorkManager first. U-091 uses the reason `no_progress` for such an end.
  - A restore has no network constraint (`scheduler/WorkManagerScheduler.kt:477`), so it never waits "for the network": what is left is the wait between two attempts, longer on a sleeping phone, and a process that has died.
  - A worker can still be running when the limit has run out (L-10). The time alone does not say that the restore has ended.
- [ ] IC-5 (the comments are true): `RW:86-91`, `:733-736`; `RestoreCheckpointStore.kt:18-61`; `MessageImportResult.java:45-49`; `Port:93-104` (`getMessages`), `:133-138`, `:149-152`, `:170-175`; `K9:306-307`; `WorkerRetry.kt:9-27` (when a run is not retried; "A restore passes none"); `VM:302-305`; `scheduler/WorkManagerScheduler.kt:457-461`.

### Device criteria (orchestrator, `Pixel_9_Pro`, Android 16, debug build)

No system setting is changed and no password typed. The app's own restore settings are noted, set to "All" with call log off, and put back, as in story U-073, step 7. The log is read by request id.

- [ ] DC-1: one test message is deleted on the phone, then a restore: worker result SUCCESS, one warning about the thread refresh, 1 restored, the rest already there, the message back once.
- [ ] DC-2: a restore is stopped on the screen after some messages; one message below that point is deleted; a new restore examines the whole list and brings it back.
- [ ] DC-3: during a restore the app's process is ended with `run-as com.zegoggles.smssync kill -9 <pid>` (debug build). WorkManager runs the same request again, it goes on after the handled messages, and its counts add up to the whole list. (If the new start comes more than 10 minutes after the last progress, it ends as incomplete, by AC-17; the times are noted, and the step is repeated.) The app's screen is not opened meanwhile (BUG-040, item 1: the start-up check would give the role away; U-091 cures it). A stop by the job scheduler cannot stand for this: WorkManager ignores it for a run that has asked for the foreground, and every restore has (`RW:148`; CNTR-MODERNIZATION-004:359, limit (10)).
- [ ] DC-4: a manual backup afterwards uploads none of the restored messages.

A lost connection is not tried on the device: it needs a system setting. AC-6 (d) and AC-18 stand for it, and for the limit.

## Affected Code

| File | Current behaviour | Change |
|------|-------------------|--------|
| `service/RestoreWorker.kt` | points 1 to 7 above | checkpoint by request and UID; stop on a loss; counts; guarded refresh; one loop; the limit |
| new, in `service/` | - | the clock, the time left, the watch (AC-16 to AC-18) |
| `service/RestoreCheckpointStore.kt`, `SharedPreferencesCheckpointStore.kt` | one whole number per work name | the content of D-2 |
| `mail/transport/MessageImportResult.java`, `MailTransport.java`, `K9MailTransport.java` | every failure looks the same; unchecked exceptions pass | two kinds of failure by D-5; the list tells how far it has come |
| `service/WorkerRetry.kt` | takes data for the end at the cap; only a backup passes some | a restore passes its counts; the limit is asked before a retry (AC-17), for a restore only |
| `activity/MainViewModel.kt`, `StatusPreference.java`, `service/state/RestoreState.java`, `res/values/strings.xml` | zeros and a fixed 0 | AC-11 |

No change: the vendored library, `scheduler/` (comments aside), `BackupWorker.kt`, `DataTypePreferences.java`, the manifest, `backup_descriptor.xml`.

**Tests that change on purpose:** those that state the old checkpoint form: in `RestoreWorkerCheckpointTest.kt` the calls of the store and `ac5_resumesFromCheckpoint_notFromZero`, `ac7_checkpointRetainedOnInterruption_notClearedOnCrash`; in `RestoreWorkerIntegrationTest.kt` the checkpoint reads (`:396`, `:416`, `:439`, `:464`, `:486`) and `executeRestoreWithValues_startIndexOne_skipsFirstItem`; in `RestoreWorkerRetryCapTest.kt` the expected store calls (`:64`, `:129`). The plan names every edit. If another existing test fails, stop and report before editing it.

## Existing Behavior to Preserve

- The duplicate checks: date, address, type for an SMS; date, number, duration, type for a call.
- Only received and sent SMS are put back; the order SMS, then calls; the limit and the starred setting select as today.
- The write-ahead entry and the watermark rules (AC-12); a cancel (AC-13); the waits between attempts and the cap (story U-081); a backup knows no such limit.
- `auth_failed`, `auth_error`, `token_refresh_failed`, `illegal_state` keep their names; a refused login is still renewed once.
- A restore neither waits for a backup nor is waited for; it closes its transport only after a lost connection and when the limit has run out (the end and the cancel: U-091); its notification while running is unchanged.
- One unreadable message does not stop a restore.

## Verification Steps

1. AC-1 to AC-5, AC-7, AC-9, AC-10, AC-12, AC-13, AC-16, AC-17, AC-19: worker tests as named; the red ones are written and run before the production edit, and each failure is read against its reason.
2. AC-6 (d), AC-8, the last test of AC-18: the real transport against `ScriptedImapServer.kt`. It can answer only `APPEND` by script and gives a fixed search result today, so it needs a scripted list and scripted `UID FETCH` replies. These tests set short limits, or they wait for minutes (P-3).
3. AC-11: the view model over WorkManager's test library to the status row, beside `FinishedRunScreenTest.kt`, whose restore tests pass unedited.
4. AC-14, AC-15: the injections one at a time; the gate; the count by `git grep`.
5. DC-1 to DC-4 after the reviews; numbers and short log lines are recorded, no message content.

## Platform Work Breakdown

| Platform | Scope | Agent |
|----------|-------|-------|
| Android app | worker, store, transport adapter, screen texts, tests | Developer |
| Virtual device | DC-1 to DC-4 | Orchestrator |

## Technical Context

### Stated limits

- **L-1:** a label deleted and made again on the server between two attempts of one request can make old UIDs mean new messages, which would be skipped. A new restore finds them.
- **L-2:** if the process dies between an insert and its checkpoint, that one message is counted as already there, not as restored. The sum stays right.
- **L-3:** if the connection is lost for real twice on the same message, it is counted as not restorable. A new restore tries it again.
- **L-4:** three or more messages of AC-8's kind in one request reach the cap: incomplete, but all others are restored.
- **L-5:** four starts that ended with the process, or by Android 15's six hours for such a service, use up the attempts, so the first lost connection after them ends the request (INV-3, accepted since CR-018).
- **L-6:** if the server refuses every single fetch with `NO`, the restore ends as finished with 0 restored and all counted as not restorable. The numbers are true; the headline is mild.
- **L-7:** a replaced or cancelled run that waits in a call may still put its one message on the phone after the new run has begun (as today). It does not touch the new run's checkpoint (AC-4).
- **L-8, how long the SMS role is held without progress:** by the limit at most about 10 minutes while a worker runs, apart from L-10. In the usual cases, counted from the last progress (reckoned, not run; what an attempt needs to reach the point of failure is left out):

  | After the loss, each attempt … | Starts of the later attempts | Last attempt, and what ends it | Without the limit |
  |---|---|---|---|
  | fails at once (no network) | 0:30, 1:30, 3:30, 7:30 | 4, the cap, at 7:30 | 7:30 |
  | gets no connection (30 s) | 0:30, 2:00, 4:30, 9:00 | 4, the cap, at 9:30 | 9:30 |
  | connects to a silent server (120 s) | 2:30, 5:30, 9:30 | 3, **the limit**, at 10:00 | 17:30 |
  | is cut after 300 s without a whole answer | 5:30 | 1, **the limit**, at 10:00 | 32:30 |
  | gets single bytes over an encrypted connection | none | 0, **the limit**, at 10:00 | no bound |

  This is for a loss in attempt 0. Progress renews the time, but WorkManager's count of attempts goes on. So a loss in a later attempt can end sooner: with a silent server at 9:00 (loss in attempt 1) or 6:00 (attempt 2), in place of a retry (AC-17, line 4), and by the cap at 8:00 (attempt 3) or 2:00 (attempt 4). A sleeping phone may start an attempt late; it then ends at its start (AC-17).
- **L-9:** a connection that the server closes in the middle of a body can take up to 300 s to be noticed. The library then skips the missing rest in a loop that does not advance and keeps one processor core busy (`Parser:368-375`). A body it cannot take in costs up to 120 s (point 5). The cure is in the vendored library and goes to BUG-058.
- **L-10, calls that the close does not end:** the look-up of the server's name, a write that the server does not take, and an encrypted connection whose closing alert cannot be written (CNTR-MODERNIZATION-007, Rule 7, known gaps 3, 6 and 1); and calls outside the transport: the renewal of the Google login, which has no time limit (`auth/OAuth2Client.java:215-228`; Scope Concern 6), and the phone's message provider. The run then ends when that call returns, as incomplete by the limit, and holds the role until then.
- **L-11:** a restore is ended although the server still works, if after a loss in attempt 3 (120 s until it is noticed, 240 s of waiting) the login and the list of the first folder together need more than 4 minutes; or if the connection is lost twice without a handled message between and the list alone takes more than 10 minutes. A new restore goes on from what is there.

### What takes long without a handled message

| Step | Longest honest time | Counts as progress |
|------|---------------------|--------------------|
| Login, opening or creating a folder | seconds; the pauses after creating a folder are 23 s together | no |
| The search in a folder | one answer: at most 300 s, and a last read of 120 s | at its end |
| The dates of all messages found, above "Items per restore" | one command for each 100: 10,000 messages at 6 s each take 10 minutes, and more is possible | each 100 |
| One message | one answer, as the search. **Attachments are not read:** a restore asks only for messages marked as SMS or call (`K9`, `buildSearchQuery`), and an MMS is not among them | at its end |

So no honest step between two marks is longer than about 7 minutes.

### Plan obligations

- P-1: how the store holds up to 10,000 handled UIDs, and the time of the last progress, without writing them all again for each message (for example a file that only grows), with the measured cost. A loss of "already there" entries is harmless, a loss after an insert is not; for the time AC-16 (d) holds.
- P-2: confirm by reading or probe: `WorkerParameters.id` is the same after a retry, a stop and process death, and the test builder can set it; the provider's answer to a rejected insert; what `smsExists` does with a missing address (AC-7 (d)).
- P-3: the limits in the tests of AC-6 (d) and AC-8: the answer limit as `HungConnectionTest.kt:386-388` sets it, and a short read time-out without a change in the vendored library (for example by the socket factory that the transport is given). Also which body makes the library fail after reading (AC-8 (b)); if none can be found, a body announced longer than it is sent stands for it, and the plan says so.
- P-4: which source gives AC-11 (c) its last numbers.
- P-5: search the vendored library for further unchecked throws on the path of one body fetch, and state the result (part of BUG-058, AC-4).
- P-6: confirm that `BOOT_COUNT` can be read by the app and rises with each start, on Android 7 to 16 as far as devices are at hand (AC-16 (c) has the way without it); that the phone stays awake while the worker runs, so that the watch wakes in time. A watch that wakes late asks the clock and then acts.
- P-7: the watch of this story and the closing at the end and at a cancel (U-091, by `closingTransport`) must fit together: one place in the worker knows the transport in use.

### Facts and their standing

- **Run by earlier stories, not by this author:** the failure of point 1; the times in D-3; the states after a cancel, a replace and a stop (CNTR-MODERNIZATION-004:370).
- **Read at HEAD:** points 1 to 6 and 8, the vendored paths, the contract sentences below.
- **Reckoned:** the tables of L-8 and "What takes long".
- **Assumed:** point 7; what P-2 and P-6 ask; that `run-as … kill` ends the process (DC-3).

### Build order (advice for the planner, from the review)

(1) One loop and the guarded thread refresh; (2) the port's two kinds of failure; (3) the checkpoint; (4) the counts, `/0` and the limit (AC-16 to AC-19); (5) the screen. The story stays whole (ruling 255). There is no sound place to stop between (2) and (4): the counts would be wrong.

## Working assumptions, named to the product owner at the close

No question to the product owner is open: how long to keep trying is answered by ruling 262. D-10 goes beyond its wording and is named here for that reason.

- **WA-1, the limit "Items per restore"** is applied to each kind and then once more to both together (`RW:247-248`). With 500 SMS or more and the default limit of 500, no call is restored, and nothing says so. A limit for each kind is recommended, in a later story; this one leaves the selection as it is.
- **WA-2, the new words:** "Restore incomplete", "5 restored, 3 already on the phone, 1 could not be restored, 24 not checked. Tap Restore to start again."; after a finished restore: "1 item could not be restored. It is still in your mail account."
- **WA-3:** drafts and unsent SMS (`left_out_count`) are in the result but not on the screen.
- **WA-4 (D-10):** ruling 262 counts only handled messages as progress. This story also counts each answer that brings the list further, because otherwise the restore of a very large folder would be ended while it works, each time. The longer time this can cost is that of the list itself.

## Scope Concerns

1. **To U-091:** it needs the state `INCOMPLETE_RESTORE`, and it must not take the wait between two attempts for the end: the request is then enqueued, not finished. The role is held during that wait (L-8), and what ends the restore if the limit runs out while no worker runs is U-091's (IC-4). While the wait lasts the screen shows the last progress.
2. **To U-091 (ruling 254):** closing the transport at a cancel and at the end. Until then a cancelled restore can sit in a call for minutes. The renewed login makes a second transport (`RW:661-664`).
3. **BUG-036's addendum on `IF.fetch`:** a refused body fetch is covered here from the outside (AC-7 (a)). A refused fetch of the **dates** (above the limit) is not: the selection is then not the newest messages, and nothing notices. It needs the vendored library. It goes to BUG-058 at the close (ruling 255), with the loop of L-9.
4. **BUG-050:** the running text "Restored x/y items" counts looked-at messages, not restored ones. Left as it is, for the later story on what the screen shows.
5. **A restore creates the backup folder on the server if it is missing** (`K9`, `createAndOpenFolder`), for example after a typing error in its name, and then finishes with 0. It goes to BUG-058 at the close (ruling 255).
6. **The renewal of the Google login has no time limit** (`auth/OAuth2Client.java:215-228`; no time-out is set, and the platform's default is none, by general knowledge). Closing the transport does not end it, so a restore can hang there past the limit. The cure is a time-out for connecting and reading. **Recommended: here,** because ruling 262 gives this story the call that hangs; but the backup uses the same code and CNTR-MODERNIZATION-004, Rule 9, limit (9), says of it "the app sets no limit". For the orchestrator to decide; until then it is a stated limit (L-10).

## Supporting Documentation

- BUG-018, BUG-036, BUG-040 (item 2 and the addendum), BUG-050, BUG-058; decision appendix, Record 110.
- Story U-016. Its AC-7 ("so that a subsequent re-schedule can resume from the same position if desired") and its AC-5 no longer hold as written; the story is closed and gets a dated note only.
- REQ-MODERNIZATION-016, AC-13 (a restore completes on the upgraded build), is reached with DC-1. REQ-MODERNIZATION-020, AC-16, is guarded by AC-12.

## Integration Contract References

A change record comes before the code. These sentences become untrue or incomplete:

| Place | Sentence | Why |
|-------|----------|-----|
| CNTR-MODERNIZATION-004:267-269 | "checkpointKey: String // durable cursor key (currentRestoredItem, promoted to durable store; …)" | no cursor position any more |
| 004:271-273 | "resumable across process death via WorkManager guaranteed re-execution + a durable checkpoint written AFTER each successful provider insert and BEFORE advancing the cursor" | true only within one request; what the checkpoint names |
| 004:305 (INV-3) | "when WorkManager would delay that retry by more than 300s, the run returns `Result.failure()` instead of `Result.retry()`" | a restore also does so when the limit has run out or the next attempt would start past it (AC-17). The cap itself stays |
| 004:356 (rule 6) | "`scheduleRestore` MUST persist the checkpoint after each successful insert and before cursor advance" | the same; and a new request never resumes |
| 004:363 | "A restore's import of a message body does not throw at a limit, and the restore is then not tried again" | it is tried again (AC-6) |
| 004:363 | "in a backup and in a restore: the run asks for a retry at attempts 0 to 3 and returns `Result.failure()` from attempt 4 on (INV-3)" | a restore only within the limit |
| 004:367 | "restore resumes from the durable checkpoint" | only the same request, only past handled messages, and only within the limit: a start that comes later ends as incomplete |
| 004:369 | "An exception that is caught by its own type before that keeps its mapping (…; in a restore every `MailException`)" | a `MailException` in a restore whose job is cancelled ends it as a cancellation, as in a backup (AC-13); a refused login keeps its mapping |
| 004:371 | "`MainViewModel` maps `WorkInfo.State` to the status shown, without the failure reason, with one exception" | a second one: the incomplete restore. The keys of AC-10 are named here too (BUG-050, IC-1) |
| CNTR-MODERNIZATION-007:641-642 | "**A restore** does not close its transport, neither at a cancel nor at its end" | it does after a lost connection (IC-1) and when the limit has run out (AC-18). The rest of the sentence is U-091's |
| 007:125-127 | the signature of `getMessages` | it also tells how far the list has come (IC-1) |
| 007:681-683 | "a restore whose check of the settings, opening of a folder or list of messages is ended, is then tried again and at last fails" | not tried again when the limit has run out, or would have by the next attempt |
| 007:683-692 | "does not throw: it reports that message as failed. … so no later message of the same folder is fetched: each fails"; "Messages of the other kind go on, and the restore ends as a success with a smaller count" | AC-6. `importMessageBody` is to be listed as an operation with its two kinds of failure ("which this contract still does not list", 007:367) |
| 007:926-934 | "the known exceptions are four: … and, in a restore, a failure inside the reading of a message's body that is no I/O error, which the library's parser throws on as an unchecked exception" | it no longer crosses the port (AC-8) |
| CNTR-MODERNIZATION-006:166-167 | `RestoreState`: "currentRestoredCount, itemsToRestore, actualRestoredCount, duplicateCount" | only if the plan adds fields for AC-11 |
| DES-MODERNIZATION-005:180-184, 190-191 | "The worker persists the restore cursor (the `currentRestoredItem` index …)"; "The checkpoint guarantees committed items are never re-attempted" | a dated note: a new request looks at them again, and the duplicate checks skip them |

These stay true in this story: 004:357 (a restore's transport is not closed at a cancel; U-091 changes it), the waits and the cap of INV-3, Rule 9. **To be added,** because no contract says it: to CNTR-MODERNIZATION-004, Error Handling, one bullet "A restore without progress": the limit, what counts as progress, the clock, the order of AC-17, and L-10.

## Implementation Notes
<!-- Added by agents during build -->

**Orchestrator note, 2026-12-27: the product owner's answers and ruling 254 (Record 111).** 
- **Q-1, answered by the product owner:** after a lost connection the restore keeps trying and then ends as incomplete. How long is decided by ruling 262 (below).
- **Q-2 and Q-3:** the working assumptions stand (the limit per kind is a later story; the texts as proposed). They are named to the product owner at the close.
- **Closing the restore's mail connections** goes to U-091 (its SC-1), not here. The connection that is dropped after a broken answer (AC-8) stays here.
- **BUG-048 is built before this story.** It changes `EncryptedPrefsSecretStore` and `App.java` and adds a small class for the start; none of these is a file of this story.

**Ruling 255 (orchestrator), 2026-12-27, on the review of the four stories (two FAILs: one Blocker each in U-090 and U-091; ten Shoulds):** all Blockers and Shoulds are taken into the stories before their plans. For this story: B-1 (DC-3 ends the process instead of a system stop), S-1 to S-5, C-1 to C-5. The story is not cut in two; the plan builds it in the review's five steps. Its Scope Concerns 3 and 5 go to BUG-058 at the close.

**Product owner's decision, 2026-12-27 (ruling 262): an overall limit for a restore without progress.** It replaces the answer "keep trying" of the same day, which was given for "about 8 minutes", and ruling 257's "built without it". The restore keeps trying after a lost connection, but **after about 10 minutes without any progress it ends as incomplete, the SMS role goes back, and the owner is told.** A new restore begins from the start and skips what is there.

- *Progress* = one more message handled (restored, found there, or given up on). The time runs across the attempts and the waits between them, and starts anew with each handled message.
- This story carries the rule: the time of the last progress in the checkpoint, the end in place of a retry that would come too late, and the end of a call that hangs past the limit. What ends the restore while no worker runs is U-091's.

## Review Findings
<!-- Summarized from workspace artifacts -->

## Notes

**Not verified by the author:** nothing was run. In particular: the assumed points above; whether the platform itself ever retries or refuses single inserts in practice; that a message with a missing date or address exists in the owner's mailbox; how often a real connection breaks; how long the list of the owner's folder takes; whether the row shows AC-11's texts before the system closes the app.
