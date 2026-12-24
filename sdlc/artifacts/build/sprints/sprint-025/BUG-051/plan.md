---
artifact_type: plan   # the value every other plan of this sprint and the framework's template carry
story_id: "BUG-051"
gate_id: "planning"
checkpoint: "planning"
verdict: "PASS"
agent: "Solution Architect"
timestamp: "2026-12-24T21:50:41Z"
iteration: 1
amendment: "A2"   # after the plan gates, 2026-12-24 (A1: before them, after CR-021)
base_commit: "40b1b8ed"   # documents only since 1510c1e6; the code is as at 0f6934be
contracts_verified:
  - CNTR-MODERNIZATION-007   # v3, CR-021
  - CNTR-MODERNIZATION-004
  - CNTR-MODERNIZATION-006
risks_identified: 6
---

# Implementation Plan: BUG-051 — A Message the Mail Server Refuses Is a Failed Upload

**The change:** six lines in the vendored `ImapFolder.appendMessages`: after the read loop, a final reply that is not `OK` throws `NegativeImapResponseException`, by the same test the library's other commands use. Beside it only text: the module's `NOTICE` and the javadoc of the port and the adapter. No statement of app code changes.
**The tests:** a scripted IMAP server and one new class with 15 tests on the real mail library, four of them with the real `BackupWorker` on top (1058 becomes **1073**). Nine fail first, six are guards. No existing test changes.
**The work:** one developer session, **13 Gradle runs** (gate, red run, whole suite, 9 injections, gate). The developer commits nothing and decides nothing: what is not expected is a row of section 8.
**For the product owner:** SC-1, and with it the second half of AC-5, which this build does not meet (section 13). After the fix one message that is always refused holds back what comes after it (section 2). Ruling 191: option (i) is built, nothing of the others.

Short names: `IMAP/` = `k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/`; `Folder` = `IMAP/ImapFolder.java`; `Adapter`, `Port` = `K9MailTransport.java`, `MailTransport.java` in `app/src/main/java/com/zegoggles/smssync/mail/transport/`; `BW` = `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt`. "Probe" = section 12.

## Amendment A2 (after the plan gates, 2026-12-24; the build starts on it)

Plan review, contract verification and depth check: PASS, no blocker, no "must". Everything they ask for is taken; nothing is declined. The sections below are corrected in place. **The six lines of the fix are unchanged:** `ImapFolder.java` keeps `3424c53b3cf9dfe4beb60ca108103e7b4fb044b0`.

| Finding | Taken | Place |
|---------|-------|-------|
| Plan review F-1: the privacy scan skips the implementation log | Yes: `--include` is gone, `tools/` is left out by name | I4; D10 |
| F-2: `NOTICE` says "as every other command does" | Yes: "as the commands read through readStatusResponse do"; section 1: "every other command of a backup" | E-2; 1 |
| F-3; contract verification R-2: the status of AC-5 | Yes: first half met, second half not met by the build, deferred to the product owner. Never reported as met | 2; I4; 13; Verdict |
| F-4: the status word in another case | Yes: `okWithAppendUid_…` answers `ok`; injection M-8 | F-2; 5 |
| Depth check C-1: a refusal without a text | Yes, in `afterARefusal_…`. No existing injection shows that fault (M-1 and the red run remove the whole test), so **M-9** is added | F-2; 5 |
| F-5: `df /data` | Yes, with `MSYS_NO_PATHCONV=1` | 9 |
| F-6; depth check C-2: a blocked socket, a killed shell | Yes | D8, D13 |
| O-1: a tagged `OK` instead of the go-ahead | Named beside SC-3 | 1; 11 |
| O-2: the connection after a malformed reply | A sentence | 1 |
| O-3: `BW:396`, `:674` | Added; both true after the fix | 3 |
| O-4: `enableCompression`, `retrievePathDelimiter` | Added; harmless | 6 |
| O-5: `setUp` fails before `tearDown` can close | One condition in `tearDown`. That the server answers an unknown command with `OK` is a note | F-2; 5 |
| Contract verification R-1: what is only read | The list in the log's brief, and section 13 | I4; 13 |
| R-3, R-4: section 10 | Two further edits, the uncorrected text, a line on the owner's answer | 10 |
| R-5, R-6; depth check S-4: later contract revision, library move | Yes | 11 |
| S-1, S-2, C-4 | Yes, as worded | 11; 2 |
| S-3: option (v), "stop only the refused type" | Yes, in the table and in SC-1. Not built | 2; 11 |
| C-3: GreenMail's reply | No longer "not verified" | 5; 12 |
| C-5: an announced size of 0 | A neighbour for BUG-049 | 1; 11 |
| The premise on the search after an `OK` | Said plainly: it throws today too when it is refused; the six lines change nothing there | 1; 2; F-2 |
| `[TRYCREATE]` | Described: lost today, cured by the retry after the fix | 1 |

| Item | Before | Now |
|------|--------|-----|
| `NOTICE`, end | `809ac410…`, `14 1` | `c2cf4a7271ebcc6516c562b2417eee3029900b1b`, `15 1` |
| `RefusedAppendTest.kt` | `b767f411…` | `9e5b38d0fd08c300d1580236f1a58b9a14618111` |
| `bug051.py` | `6c9c5ffa…` | `5c9da90b79999e71aa847c9c72f4dfdf674bae36` |
| M-8, M-9, injected (`ImapFolder.java`) | - | `5e355c0f989f4cb51f739858690f43c2b42885ad`; `3c492bb904d31d84594012d09cd0e3419452cd1d` |
| `ImapFolder.java`, `K9MailTransport.java`, `MailTransport.java`, `BackupWorker.kt`, `ScriptedImapServer.kt`; M-1 to M-7 | | unchanged |
| Tests: new, in all; failing first, guards | 15, 1073; 9, 6 | unchanged |
| Injections; Gradle runs; sessions | 7; 11; 1 | **9; 13;** 1 |

## Amendment A1 (before the plan gates, 2026-12-24)

(Counts and blobs in this section are those of A1; where they differ, Amendment A2 and the sections govern.)

CNTR-MODERNIZATION-007 now stands at version 3 (CR-021, applied in `40b1b8ed`), and ruling 191 has answered the scope concerns. The sections below are corrected in place. **The fix itself is unchanged:** `ImapFolder.java` keeps its end blob `3424c53b3cf9dfe4beb60ca108103e7b4fb044b0`. Everything asked for is taken. I found nothing in the contract that is wrong on the facts.

| Point | What changed | Place |
|-------|--------------|-------|
| Must 1: the unit of the returned date | The port's `@return` says: SMS and call log milliseconds, MMS seconds. The adapter's javadoc names it too. "epoch ms" is gone | E-3, E-4 |
| Must 2: "a duplicate, never a loss" | Out of the javadoc and out of this plan's own statements. Now: a call can throw although the server has stored a message, and a later backup can then upload it again | E-4; 2; 11 |
| Must 3: point to the contract | Both javadocs name CNTR-MODERNIZATION-007 v3, Rule 6, for details, limits and gaps. The old E-4 and E-5 are one edit | E-3, E-4 |
| Rule 6, "whatever its text says"; a login broken off early | Agree. The first is a test (`refusalThatNamesALogin_…`), the second is read | 2, point 1; 6; 13 |
| Known gap: a malformed reply | It was missing in this plan. Traced, run in the probe, and **a guard test added**: the backup fails at once, nothing is recorded, the next backup takes the SMS | 1, case (h); 2, point 4; F-2; 5 |
| Twice uploaded: the search fails after the `OK` | Traced, run in the probe, and **a guard test added**: retry, nothing recorded, the message is on the server twice after the next backup | 1, case (b); 2; F-1, F-2; 5 |
| The caller's duty | M-5 is its test, and now fails four tests | 5; 13 |
| Close-out conditions of CR-021 | The `git grep`, with its surroundings, and AC-1 to AC-4 are saved at the end | I4; 10 |
| Section 10 | Replaced: what CR-021 took, changed and declined; Z-1 and Z-2 | 10 |
| The contract map | Rule 6, sentence by sentence | 13 |
| Ruling 191 | SC-1 (i) built, the rest the owner's; SC-2 a low record; SC-3 accepted; SC-4 to BUG-036 | 11 |

| Item | Before | Now |
|------|--------|-----|
| `MailTransport.java`, end | `1a01f5a7…`, `9 4` | `5f439147e0ccdd7598a088c75baa41a9dd57b26f`, `11 11` |
| `K9MailTransport.java`, end | `0fa490c2…`, `3 2` | `761edcd89de154d5de34f9e77a87ffe05643244c`, `3 2` |
| `ScriptedImapServer.kt` (one switch for the search's reply) | `2a9c75e8…` | `e2593edac2d216b06472bd68dd78cc8e06c8df7b` |
| `RefusedAppendTest.kt` | `c1816624…` | `b767f411…` |
| `bug051.py` | `53fd7f2f…` | `6c9c5ffa…` |
| M-4, injected (`K9MailTransport.java`) | `71756e48…` | `8f2373ff74d7699f2ecd6478e5db59efac92d10a` |
| `ImapFolder.java`, `NOTICE`, `BackupWorker.kt`; M-1 to M-3, M-5 to M-7, injected | | unchanged |
| Tests: new, in all; failing first, guards | 13, 1071; 9, 4 | **15, 1073; 9, 6** |
| Edits; injections; Gradle runs; sessions | 5; 7; 11; 1 | 4; 7; 11; 1 |

## 1. The Defect, and the Reply Cases

`Folder:1181-1194` sends `APPEND` and reads until the first reply that has a tag. `:1196-1233` then looks for `APPENDUID` and otherwise searches for the message's id. Nothing tests the status. The parser hands over a refusal as a list whose element 0 is the status word: `5 NO [OVERQUOTA] Mailbox is full` becomes `[NO, [OVERQUOTA], Mailbox is full]` (`IMAP/ImapResponseParser.java:128-139`, `:176-191`). The library's ordinary path makes exactly this test: `response.size() < 1 || !equalsIgnoreCase(response.get(0), Responses.OK)` throws `NegativeImapResponseException(message, alertText)` (`:119-123`). The fix uses it, with the same form of message.

Read in the code, and each case also run in the probe against the real library, before and after the fix:

| Case | Today | After the fix |
|------|-------|---------------|
| (a) `OK` with `APPENDUID` | stored; the id is taken; no search | unchanged |
| (b) `OK` without it | stored; `UID SEARCH HEADER MESSAGE-ID` follows. **If that search is refused or the connection fails in it, the call throws although the message is stored, today as well** (`Folder:1225`, `:1269`, `:1279-1281`); an empty search result does not throw | unchanged: the six lines change nothing here. Rule 6: accepted limit, older than this fix |
| (c) `NO` after the text | **returns normally**, after a useless search | throws; the connection stays open and in step |
| (d) `BAD` after the text | **returns normally** | throws |
| (e) `NO` instead of the go-ahead | the loop ends at once, the text is never sent; **returns normally** | throws. Nothing is left in the output, so the next command (`NOOP`, then `APPEND`) goes out on the same connection and works |
| (f) untagged `BYE`, or the connection closes | `BYE` is an untagged line and decides nothing; the next read meets the end of the stream: `IOException`, connection and folder closed, `MessagingException("IO Error")` | unchanged |
| (g) a reply under another command's tag | the loop ends at **any** tag. The ordinary path (`readStatusResponse`, `:88-110`) logs such a reply, drops it and reads on | a foreign `NO`/`BAD` throws (nothing is recorded); a foreign `OK` still counts as stored: SC-3, accepted limit of Rule 6 |
| (h) a malformed reply, for example `* 99999999999 EXISTS` | `NumberFormatException` out of `handleUntaggedResponse` (`Folder:980`, `IMAP/ImapList.java:48`); unchecked, so neither the library nor the adapter catches it. Other broken lines end as an `IOException`, like (f) | unchanged. Rule 6: known gap |

**A ninth case, of the same kind as (g):** a tagged `OK` *instead of* the go-ahead ends the loop, and the message counts as stored although its text was never sent. Only a server that breaks the protocol does this (SC-3).

**`NO [TRYCREATE]`** (the folder has been deleted) is an ordinary refusal; the library does nothing with the code. Today the message is lost to the backup. After the fix the call throws, and the retry cures it: it builds a new transport, which finds no folder, creates it and uploads.

**Can (g) happen?** By reading, not with a sound server. Every other command of a backup reads up to its own tag; every `IOException` while reading or sending closes the connection (`IMAP/ImapConnection.java:672-675`, `:701-704`, `:731-734`), so no late reply can wait on an open one; the announced size is counted with the same conversion that sends the text (`Message.java:198-212`). Two remarks. After a malformed reply (h) the connection stays open with the reply to the `APPEND` unread; harmless, because the run ends there and the next one has a new transport. And if `calculateSize()` cannot read the message, it logs that and returns 0; should the text then be sent after all, the server would read it as commands: a neighbour for BUG-049, not fixed here.

**What is not a refusal:** an untagged `* NO …` is a warning (RFC 3501, general knowledge) and must not throw. That is why the test stands behind the loop and not in it.

## 2. What the App Does After the Throw

1. **The adapter** (`Adapter:208-217`). `NegativeImapResponseException` is a `MessagingException` and neither of the two login types, so it becomes a plain `MailException` with the server's words in its cause. A refusal whose text names a login (`[AUTHENTICATIONFAILED]`) is a `MailException` too (Rule 6: "whatever its text says"; tested). Login failures arise where the connection is opened and are translated as before: `RequiresLoginException` or `XOAuth2FailedException`, and a plain `MailException` when the server breaks the login off before it has asked for the credentials (read; section 6). An I/O error is a `MailException`, or its subtype `TemporaryImapException` if it comes while the folder prefix is fetched.
2. **Nothing moves.** `appendBatchAndUpdateWatermark` calls `appendMessages` at `BW:475`. The watermark, and for SMS the look-back record in the same commit, are written at `:483`; the calendar entry (`:401`), the count (`:405`) and the progress (`:418`) come after it in the loop. None of these lines runs for the refused message. `finally` closes the folders.
3. **What was stored before it in the same run stays:** each message has had its own commit of watermark and record. The refused message and all behind it are above that watermark, or not in the record, and are taken by the next backup. One exception, for MMS and calls with the same date: SC-2.
4. **The result.** `BW:323-326` catches the `MailException`: `Result.retry()` for attempts 0 to 3, after 30, 60, 120 and 240 s; at attempt 4 `Result.failure("backoff_cap_exceeded")` (`WorkerRetry.kt`, story U-081). So **five uploads in about seven and a half minutes**, then failure. Exception: if the refusal comes in the second pass after a renewed login, the run fails at once with "auth_error_after_refresh" (`BW:534-537`). **A malformed reply (h)** is no `MailException`: it passes `BW:316-329`, the folders are closed, and the broad `catch` (`BW:160-163`) returns `Result.failure` at once, without a retry. Nothing is recorded; the next backup takes the message.
5. **After the failure.** `MANUAL`, `INCOMING` and the broadcast backup are finished; the next SMS or tap starts a new one with attempt 0. The regular backup waits for its next period. Each starts from the unmoved watermark.

**What the owner sees.**

| Backup | During the retries | At the end |
|--------|--------------------|------------|
| Manual | The row keeps its last text, because a waiting run is mapped to no state (`MainViewModel.kt`, `else -> null`): "Working / Calculating…" if the first message was refused, else "Backing up / Backed up n/m items…". The button cancels | **"Error" / "Error during backup/restore: Error"** (`MailException("BackupWorker failed")`; `StatusPreference.java`, `ERROR`). Not the server's reason |
| Automatic | nothing | nothing (BUG-032, item 4) |

The device log has one warning for each attempt, `BackupWorker: MailException — retrying`, with the stack trace and in it `Command: APPEND "SMS" (…) … response: #5# [NO, [OVERQUOTA], Mailbox is full]`: folder, date, size and the server's words, no message text and no phone number.

**Existing tests that prove these rules:** `FinishedRunScreenTest.failedBackup_isStillAnError` (the text), `BackupWorkerRetryCapTest.ownRetry_withinCap_retries_p2` and `ownRetry_beyondCap_fails_p2_attempt4` (the same `catch`, with a `MailException` from `checkSettings`), `BackupWorkerWatermarkTest.ac3a_appendMessagesFails_watermarkUnchanged` and `ac3c_partialSuccess_watermarkEqualsBatch1MaxDate`, `LateVisibleSmsBackupTest.ac9_appendFails_nothingSaved_rowsUploadedByTheNextBackup` (record included). They use a transport double that throws; that the real one throws was the gap. The two guards `searchRefusedAfterTheOk_…` and `malformedReply_…` show the worker's side of (b) and (h).

### AC-4: one message in each call

`MessageConverter.convertMessages` turns the **one** row the cursor stands on into at most one message; the loop (`BW:382-398`) makes one `appendMessages` call for it. So a "batch" is one message, and AC-4 holds as written: after three SMS with the second refused, watermark and record hold the first; the next backup uploads the second and the third.

If somebody ever passed several messages in one call, the call would fail as a whole although the first ones are stored, and a later backup could upload those again. **The same happens to a single message today** when the connection fails before the `OK` is read, or when the search after an `OK` without `APPENDUID` fails (case (b)): it is stored once more with every attempt until one gets through. This is older than the fix, which changes nothing in it. Rule 6 accepts it. The app's message ids are the same both times (made from date, address and type, `HeaderGenerator.java`), but the app does not look for them before an upload; whether the mail server drops the second copy is not known (REQ-MODERNIZATION-020 says the same). The port's javadoc states it in one sentence and points to Rule 6.

### AC-5: a refusal that never ends (SC-1; ruling 191: option (i) is built)

The worker takes SMS, then MMS, then calls (order of `DataType`), each oldest first. After the fix, for a message that is refused every time:

| Refused | Still backed up | Held back until the cause is gone |
|---------|-----------------|-----------------------------------|
| an SMS | the SMS before it | that SMS, every newer SMS, **all MMS and calls** |
| an MMS | all SMS, the MMS before it | that MMS, every newer MMS, **all calls** |
| a call | all SMS and MMS, the calls before it | that call and every newer one |
| everything (full mailbox) | nothing | everything |

Late SMS from the look-back go before the newer ones and follow the first row. Each start uploads the message up to five times; if the server refuses only after the text, that is the data volume of a large MMS five times for each start. With a regular backup every 2 h that is about 56 uploads and 170 logins a day (three logins for each attempt), and 5 uploads and 15 logins more for each incoming trigger, at most one every 15 minutes. Low cost for the battery; the provider could throttle the account (general knowledge).

Refusals that repeat need not be about size: a row dated after the year 9999 gives a date the server may answer with `BAD` every time. A deleted folder (`[TRYCREATE]`) is no such case: the retry creates it again.

| Option | What the owner would see | Facts |
|--------|--------------------------|-------|
| **(i) Fail until the cause is gone. Built here** | A manual backup ends in "Error"; automatic ones fail unseen | Passes over nothing (but SC-2). The refused message has no backup while the refusal lasts. A full mailbox cures itself when room is made. One message refused for good blocks as in the table; today it is passed over silently. Ways out: delete that message on the phone; for an MMS, switch MMS backup off; or "Reset" and "Skip", which passes over **everything** not yet backed up |
| (ii) Pass over a message that can never succeed, and tell the owner | "Done", N items, "1 message refused" (new text, and a place that remembers it) | The reply must say which kind it is. General knowledge, not checked: `[OVERQUOTA]` (RFC 5530) is temporary; `[LIMIT]` (RFC 5530) says a limit was hit, not which; `[TOOBIG]` (RFC 4469) is the clear one; many servers send plain text. What the owner's provider sends is not known here. A wrong guess is this bug again. `BAD` can also come from a passing server fault |
| (iii) As (i), and the screen gives the reason | "Error: the mail server refused a message: Mailbox is full" | Needs a new key in the worker's result, a mapping and a text; no pass-over. It fits the later story on what the screen shows (PO-P; BUG-032, item 4) |
| (iv) Ask the limit first (`APPENDLIMIT`, RFC 7889, general knowledge) and pass over only what is larger | As (ii), but certain and without uploading | Works only if the server announces it; covers size only |
| **(v) Stop only the refused type** | A refused SMS no longer holds back MMS and calls. A manual backup still ends in "Error" | The run goes on with the other types and still ends as a retry. Each type has its own watermark, so nothing is passed over and the server's text need not be understood. Cost: with a full mailbox up to three refused uploads for each attempt instead of one. Needs a change in `BackupWorker` and in Rule 6's known gap |

**Recommendation: (i) now; next (iii) together with (v), with the PO-P story; (ii) or (iv) only if a permanent refusal is ever seen.** Reasons: (i) is REQ-MODERNIZATION-020's order (rather a delay or a second copy than a message left out), and for a full mailbox, the likely cause, stopping is right; MMS are usually far below mail size limits (general knowledge); the log now names the reason, so a real case can be told apart. The depth check adds a minimum for later: one notification when automatic backups have ended in failure for about a day, with the date of the last complete backup.

**AC-5 is therefore met only in its first half.** Read: what the owner sees and which result comes back. The second half is **not met by this build**: a message refused every time makes every later backup of what is behind it fail, an automatic backup tells the owner nothing and a manual one gives no reason. It is deferred to the product owner (SC-1, ruling 191).

## 3. Exact Changes

`T-1` holds the edits, checks each file's blob before and after, and injects and restores the faults. It keeps each file's line ends (CRLF in the working tree, LF in Git).

| Edit | File | Old text (found once) | New text |
|------|------|-----------------------|----------|
| E-1 | `Folder` | the end of the append loop, `} while (response.getTag() == null);`, an empty line, `if (response.size() > 1) {` and the UIDPLUS comment | the block below between them |
| E-2 | `k9mail-vendored/NOTICE` | `No other source modifications were made.` | that this holds for the capture, and a list of the changes made since (IC-1). The list was never kept there: it now names this one and, from the module's Git history (seven commits), the earlier ones |
| E-3 | `Adapter:193-194` | "If the k-9 layer throws (or the append silently fails and we detect it), …" | the block below |
| E-4 | `Port:71-84` | from "**Confirmed-append contract (BUG-010 fix):**" to "`@throws MailException` …" (with "epoch ms") | the block below |

```java
// BUG-051 (see NOTICE): only a final OK says that the message is stored.
if (response.size() < 1 || !ImapResponseParser.equalsIgnoreCase(response.get(0), Responses.OK)) {
    throw new NegativeImapResponseException("Command: " + command + "; response: " + response,
            AlertResponse.getAlertText(response));
}
```

E-3, `K9MailTransport.java` (the last three lines are new, the comment inside the method stays):

```text
BUG-010 fix: returns {@code result.getMaxDate()} after a successful append so callers
can gate the watermark advance on the CONFIRMED return value rather than reading
{@code result.getMaxDate()} independently. The confirmation is the server's final OK to each
message; on any other final reply the k-9 layer throws (BUG-051), and so does this method.
The rule, the date's unit (MMS: seconds) and the limits: CNTR-MODERNIZATION-007 v3, Rule 6.
```

E-4, `MailTransport.java`:

```text
<p><b>Confirmed append (CNTR-MODERNIZATION-007 v3, Rule 6; BUG-010, BUG-051):</b> returns only
after the server has stored every message in {@code result}, and throws otherwise, also when the
server refuses a message. Callers MUST advance the watermark for this batch only after a normal
return and only from the returned date; the SMS watermark never moves down (U-070). A call can
throw although the server has stored a message, and a later backup can then upload it again.
Rule 6 has the details, the accepted limits and the known gaps.

@param folder the folder handle returned by {@link #openFolder}
@param result the converter result whose messages should be appended
@return the highest message date of the call, {@link ConversionResult#getMaxDate()}, in the unit of
        the phone's own record (SMS and call log: milliseconds; MMS: seconds). Never a wall-clock
        "now" value.
@throws MailException on any IMAP failure, a refusal by the server included; the caller must not
        advance the watermark
```

| File | Start blob | End blob | numstat |
|------|-----------|----------|---------|
| `Folder` | `40dea070ab9cb35afb7ba0ba2bd3c61f6f303a17` | `3424c53b3cf9dfe4beb60ca108103e7b4fb044b0` | `6 0` |
| `NOTICE` | `c902122e6ea9a8dd76066252935b2d23c5034749` | `c2cf4a7271ebcc6516c562b2417eee3029900b1b` | `15 1` |
| `Adapter` | `1c13c3513bc76f15a6b4cbc653004565a5eb219b` | `761edcd89de154d5de34f9e77a87ffe05643244c` | `3 2` |
| `Port` | `3611bf701b1bcec1b569fdb976d6d93c86b6a39f` | `5f439147e0ccdd7598a088c75baa41a9dd57b26f` | `11 11` |
| `BW` | `d01ac664b88b0eee86022141b7987d602d714a28` | unchanged | - |

**AC-6, the other comments.** `git grep -i "confirmed\|confirms"` over `app/src/main`: `BW:343-354`, `:396`, `:439-448`, `:467-473`, `:477-482`, `:674`, `Adapter:202-206` and `DataTypePreferences.java:175-181` say that the date comes back only for a confirmed append. They were untrue for a refusal and **are true after E-1 as they stand**. The only unit any of them names, "the stored MMS date is in seconds" (`BW:485`), is right. The remaining hits speak of the restore's inserts or of other things.

**Alternatives not taken.** The test in the adapter: it cannot see the reply. `APPEND` through `readStatusResponse` with a handler for the go-ahead: also cures (g), but rewrites the loop, and its handler may not throw. Comparing the tag here: SC-3.

**The build.** `:app` depends on `:k9mail-vendored` (`app/build.gradle:131`), so all three gate tasks compile it. No build file, dependency, verification entry or lint baseline changes; the gate runs no lint task. **The coverage gate does not include the module:** its class folders are the app's three only (`app/build.gradle:223-227`, `:332-342`), and its rules name `com.zegoggles.smssync…` packages.

## 4. New Files

#### F-1 `app/src/test/java/com/zegoggles/smssync/mail/transport/ScriptedImapServer.kt`

Blob `e2593edac2d216b06472bd68dd78cc8e06c8df7b`.

```kotlin
package com.zegoggles.smssync.mail.transport

import java.io.BufferedInputStream
import java.io.DataInputStream
import java.io.IOException
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.concurrent.thread

/**
 * BUG-051: a small IMAP server on the loopback address, for the real mail library to talk to. It accepts
 * every login and has every folder; what it answers to an APPEND is scripted, one script for each APPEND in
 * the order of their arrival. Without a script it stores the message and answers [ACCEPTED].
 *
 * A script is a list of steps: a line to send, in which [TAG] stands for the command's tag; a line that
 * begins with "+" also reads the message's text; [CLOSE] closes the connection.
 *
 * Messages are named by their X-smssync-date header. Everything recorded is recorded before the answer goes
 * out, so a test may read it when the library's call has returned. A connection that stays silent for
 * [SILENCE_MS] is closed, so a client that waits for an answer gets an I/O error instead of waiting on.
 */
internal class ScriptedImapServer : AutoCloseable {
    private val listener = ServerSocket(0, 5, InetAddress.getByName("127.0.0.1"))
    private val sockets = CopyOnWriteArrayList<Socket>()
    private val scripts = ConcurrentLinkedQueue<List<String>>()

    val uri = "imap://PLAIN:user:pass@127.0.0.1:${listener.localPort}"

    /** Each command without its tag, after the number of its connection, for example "1 NOOP". */
    val commands = CopyOnWriteArrayList<String>()
    /** The messages whose text has arrived. */
    val received = CopyOnWriteArrayList<Long>()
    /** The messages the server has answered with a final OK. */
    val stored = CopyOnWriteArrayList<Long>()

    /** The final reply to every UID SEARCH, without its tag. */
    @Volatile
    var searchReply = "OK done"

    init {
        thread(isDaemon = true, name = "bug051-imap-accept") {
            try {
                while (true) {
                    val socket = listener.accept()
                    sockets.add(socket)
                    val number = sockets.size
                    thread(isDaemon = true, name = "bug051-imap-$number") { serve(socket, number) }
                }
            } catch (closed: IOException) {
                // close() ends the listener
            }
        }
    }

    /** The script for the next APPEND that has none yet. */
    fun onAppend(vararg steps: String) {
        scripts.add(steps.toList())
    }

    fun commandsNamed(name: String) = commands.filter { it.substringAfter(' ').startsWith(name) }

    override fun close() {
        listener.close()
        sockets.forEach { it.close() }
    }

    private fun serve(socket: Socket, number: Int) = try {
        socket.use {
            it.soTimeout = SILENCE_MS
            Conversation(it, number).run()
        }
    } catch (ended: IOException) {
        // the client has gone, or was silent for too long
    }

    private inner class Conversation(socket: Socket, private val number: Int) {
        private val input = DataInputStream(BufferedInputStream(socket.getInputStream()))
        private val output = socket.getOutputStream()

        fun run() {
            send("* OK [CAPABILITY IMAP4rev1] ready")
            while (true) {
                val (tag, command) = readLine().split(" ", limit = 2)
                commands.add("$number $command")
                when (command.substringBefore(' ')) {
                    "LIST" -> send("* LIST (\\Noselect) \"/\" \"\"")
                    "SELECT" -> send("* 0 EXISTS")
                    "UID" -> {
                        send("* SEARCH 7")
                        send("$tag $searchReply")
                        continue
                    }
                    "APPEND" -> {
                        if (!append(tag, command)) return
                        continue
                    }
                }
                send("$tag OK done")
            }
        }

        /** False when the script has closed the connection. */
        private fun append(tag: String, command: String): Boolean {
            val size = command.substringAfterLast('{').removeSuffix("}").toInt()
            var message: Long? = null
            for (step in scripts.poll() ?: ACCEPTED) {
                if (step == CLOSE) return false
                if (step.startsWith("$TAG OK")) stored.add(message ?: NO_TEXT)
                send(step.replace(TAG, tag))
                if (step.startsWith("+")) {
                    val text = ByteArray(size + 2).also { input.readFully(it) }.toString(Charsets.ISO_8859_1)
                    message = DATE.find(text)?.groupValues?.get(1)?.toLong() ?: NO_TEXT
                    received.add(message)
                }
            }
            return true
        }

        private fun send(line: String) {
            output.write((line + "\r\n").toByteArray(Charsets.ISO_8859_1))
            output.flush()
        }

        private fun readLine(): String {
            val line = StringBuilder()
            while (true) {
                val c = input.readByte().toInt().toChar()
                if (c == '\n') return line.toString().removeSuffix("\r")
                line.append(c)
            }
        }
    }

    companion object {
        const val TAG = "<tag>"
        const val GO_AHEAD = "+ go ahead"
        const val CLOSE = "<close>"
        val ACCEPTED = listOf(GO_AHEAD, "$TAG OK [APPENDUID 1 7] stored")
        private const val SILENCE_MS = 30_000
        /** A message without the date header, or an OK without a text. */
        private const val NO_TEXT = -1L
        private val DATE = Regex("X-smssync-date: ([0-9]+)")
    }
}
```

#### F-2 `app/src/test/java/com/zegoggles/smssync/mail/transport/RefusedAppendTest.kt`

Blob `9e5b38d0fd08c300d1580236f1a58b9a14618111`.

```kotlin
package com.zegoggles.smssync.mail.transport

import android.content.Context
import androidx.work.ListenableWorker
import com.fsck.k9.mail.internet.MimeMessage
import com.fsck.k9.mail.internet.MimeMessageHelper
import com.fsck.k9.mail.internet.TextBody
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.mail.ConversionResult
import com.zegoggles.smssync.mail.DataType
import com.zegoggles.smssync.mail.TlsTrustPolicy
import com.zegoggles.smssync.mail.transport.ScriptedImapServer.Companion.CLOSE
import com.zegoggles.smssync.mail.transport.ScriptedImapServer.Companion.GO_AHEAD
import com.zegoggles.smssync.mail.transport.ScriptedImapServer.Companion.TAG
import com.zegoggles.smssync.preferences.Preferences
import com.zegoggles.smssync.service.BackupWorker
import com.zegoggles.smssync.service.LateSmsHarness
import com.zegoggles.smssync.service.SmsFixture
import com.zegoggles.smssync.service.appLines
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * BUG-051: a message the mail server refuses is a failed upload. The adapter, the vendored ImapFolder and
 * its connection are the real ones; only the server is scripted. The last four tests put the real
 * BackupWorker on top. What an upload promises: CNTR-MODERNIZATION-007 v3, Rule 6.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class RefusedAppendTest {

    private lateinit var context: Context
    private lateinit var server: ScriptedImapServer
    private lateinit var transport: K9MailTransport

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        context = RuntimeEnvironment.application
        server = ScriptedImapServer()
        transport = newTransport()
    }

    @After
    fun tearDown() {
        if (::transport.isInitialized) transport.closeFolders()
        server.close()
    }

    // ---- Refusals -----------------------------------------------------------------------------------

    /** AC-1: the usual refusal, after the message's text has been sent. */
    @Test
    fun noAfterTheText_isAFailedUpload() {
        server.onAppend(GO_AHEAD, "$TAG NO [OVERQUOTA] Mailbox is full")
        assertRefusal(failureOf(D), "NO, [OVERQUOTA], Mailbox is full")
        assertThat(server.received).containsExactly(D)
    }

    /** AC-2. */
    @Test
    fun badAfterTheText_isAFailedUpload() {
        server.onAppend(GO_AHEAD, "$TAG BAD Message is too large")
        assertRefusal(failureOf(D), "BAD, Message is too large")
    }

    /** AC-2: the server refuses at once, so the text is never sent. */
    @Test
    fun noInsteadOfTheGoAhead_isAFailedUpload_andTheTextIsNotSent() {
        server.onAppend("$TAG NO [OVERQUOTA] Mailbox is full")
        assertRefusal(failureOf(D), "NO, [OVERQUOTA], Mailbox is full")
        assertThat(server.received).isEmpty()
    }

    /** What the refusal says does not make it a rejected login: that is decided when the connection is opened. */
    @Test
    fun refusalThatNamesALogin_isStillAMailException() {
        server.onAppend(GO_AHEAD, "$TAG NO [AUTHENTICATIONFAILED] Session expired")
        assertRefusal(failureOf(D), "NO, [AUTHENTICATIONFAILED], Session expired")
    }

    /** The upload ends at the first tagged reply, whatever its tag; a refusal among those is never taken for a stored message. */
    @Test
    fun refusalUnderAnotherTag_isAFailedUpload() {
        server.onAppend(GO_AHEAD, "999 NO not for you")
        assertRefusal(failureOf(D), "NO, not for you")
    }

    /**
     * After a refusal, early or late, the connection is in step: the next message goes out on it and is stored.
     * The first refusal has no text, so its reply is the bare status word.
     */
    @Test
    fun afterARefusal_theNextUploadUsesTheSameConnection() {
        server.onAppend("$TAG NO")
        server.onAppend(GO_AHEAD, "$TAG NO refused after the text")
        val folder = openFolder()
        failureOf(D, folder = folder)
        failureOf(D + 1000, folder = folder)
        assertThat(upload(D + 2000, folder = folder)).isEqualTo(D + 2000)
        assertThat(server.stored).containsExactly(D + 2000)
        assertThat(server.commandsNamed("APPEND").map { it.substringBefore(' ') }).containsExactly("1", "1", "1")
    }

    /**
     * AC-4, below the app: several messages in one call. The call fails as a whole although the first message
     * is stored, and nothing after the refused one is sent. The app passes one message with each call.
     */
    @Test
    fun severalMessagesInOneCall_theSecondRefused_theCallFails() {
        server.onAppend(*ScriptedImapServer.ACCEPTED.toTypedArray())
        server.onAppend(GO_AHEAD, "$TAG NO [OVERQUOTA] Mailbox is full")
        failureOf(D, D + 1000, D + 2000)
        assertThat(server.stored).containsExactly(D)
        assertThat(server.received).containsExactly(D, D + 1000).inOrder()
    }

    // ---- Guards: not a refusal, as before ------------------------------------------------------------

    /** AC-3. The status word may come in any case. */
    @Test
    fun okWithAppendUid_isStored_withoutASearch() {
        server.onAppend(GO_AHEAD, "$TAG ok [APPENDUID 1 7] stored")
        assertThat(upload(D)).isEqualTo(D)
        assertThat(server.commandsNamed("UID SEARCH")).isEmpty()
    }

    /** AC-3. */
    @Test
    fun okWithoutAppendUid_isStored_andTheMessageIsLookedUp() {
        server.onAppend(GO_AHEAD, "$TAG OK stored")
        assertThat(upload(D)).isEqualTo(D)
        assertThat(server.commandsNamed("UID SEARCH")).containsExactly("1 UID SEARCH HEADER MESSAGE-ID \"<$D@test>\"")
    }

    /** Only the tagged reply decides: an untagged NO is a warning. */
    @Test
    fun untaggedLinesBeforeTheOk_decideNothing() {
        server.onAppend(GO_AHEAD, "* 1 EXISTS", "* OK [ALERT] Nearly full", "* NO Nearly full", "$TAG OK [APPENDUID 1 7] stored")
        assertThat(upload(D)).isEqualTo(D)
        assertThat(server.stored).containsExactly(D)
    }

    /** A connection that ends before the tagged reply is an I/O error, with or without a goodbye. */
    @Test
    fun connectionClosedBeforeTheReply_isAnIoError() {
        server.onAppend(GO_AHEAD, "* BYE Shutting down", CLOSE)
        assertThat(failureOf(D).cause).hasMessageThat().isEqualTo("IO Error")
        server.onAppend(GO_AHEAD, CLOSE)
        assertThat(failureOf(D).cause).hasMessageThat().isEqualTo("IO Error")
    }

    // ---- The real worker on top ----------------------------------------------------------------------

    /** AC-1: a retry is asked for, watermark, record and count do not move, the log names the reason, and the next backup takes the SMS. */
    @Test
    fun refusedSms_leavesNoTrace_andTheNextBackupTakesIt() {
        val harness = LateSmsHarness(context)
        harness.sms.add(D, PHONE, "sms 0")
        server.onAppend(GO_AHEAD, "$TAG NO [OVERQUOTA] Mailbox is full")
        assertThat(backup(harness)).isEqualTo("retry; watermark none; 0 recorded; on the server []")
        val reasons = appLines("BackupWorker: MailException — retrying").map { it.throwable?.cause?.message.orEmpty() }
        assertThat(reasons).hasSize(1)
        assertThat(reasons.single()).contains("NO, [OVERQUOTA], Mailbox is full")
        assertThat(backup(harness)).isEqualTo("success, 1 backed up; watermark D+0; 1 recorded; on the server [0]")
    }

    /**
     * AC-4: three SMS, the second refused. The first is stored and stays so, the second and the third are held
     * back, and the next backup takes exactly those two.
     */
    @Test
    fun secondOfThreeSmsRefused_theFirstCounts_theOthersWaitForTheNextBackup() {
        val harness = LateSmsHarness(context)
        for (n in 0L..2L) harness.sms.add(D + n * 1000, PHONE, "sms $n")
        server.onAppend(*ScriptedImapServer.ACCEPTED.toTypedArray())
        server.onAppend("$TAG NO [OVERQUOTA] Mailbox is full")
        assertThat(backup(harness)).isEqualTo("retry; watermark D+0; 1 recorded; on the server [0]")
        assertThat(server.commandsNamed("APPEND")).hasSize(2)
        assertThat(backup(harness)).isEqualTo("success, 2 backed up; watermark D+2; 3 recorded; on the server [0, 1, 2]")
    }

    /**
     * Guard of an accepted limit (Rule 6) that is older than BUG-051: the message is stored, but the search for
     * its id is refused. The upload counts as failed, and the next backup stores the message a second time.
     */
    @Test
    fun searchRefusedAfterTheOk_theUploadFails_andIsRepeated() {
        val harness = LateSmsHarness(context)
        harness.sms.add(D, PHONE, "sms 0")
        server.onAppend(GO_AHEAD, "$TAG OK stored")
        server.searchReply = "NO Search is off"
        assertThat(backup(harness)).isEqualTo("retry; watermark none; 0 recorded; on the server [0]")
        assertWithMessage("searches").that(server.commandsNamed("UID SEARCH").size).isEqualTo(1)
        assertThat(backup(harness)).isEqualTo("success, 1 backed up; watermark D+0; 1 recorded; on the server [0, 0]")
    }

    /**
     * Guard of a known gap (Rule 6): a number the library cannot read makes it throw an unchecked exception. The
     * backup fails at once and asks for no retry, but nothing is recorded, and the next backup takes the SMS.
     */
    @Test
    fun malformedReply_failsTheBackupAtOnce_andLeavesNoTrace() {
        val harness = LateSmsHarness(context)
        harness.sms.add(D, PHONE, "sms 0")
        server.onAppend(GO_AHEAD, "* 99999999999 EXISTS")
        assertThat(backup(harness)).isEqualTo("failure; watermark none; 0 recorded; on the server []")
        assertThat(backup(harness)).isEqualTo("success, 1 backed up; watermark D+0; 1 recorded; on the server [0]")
    }

    // ---- Helpers -------------------------------------------------------------------------------------

    private fun newTransport() = K9MailTransport(context, MailTransportConfig(server.uri, TlsTrustPolicy.SYSTEM_VALIDATED))

    private fun openFolder() = transport.openFolder(DataType.SMS, Preferences(context).dataTypePreferences)

    /** One call of appendMessages with one message for each date; returns what the adapter returns. */
    private fun upload(vararg dates: Long, folder: BackupFolderHandle = openFolder()): Long {
        val result = ConversionResult(DataType.SMS)
        for (date in dates) {
            val message = MimeMessage()
            message.setHeader("Message-ID", "<$date@test>")
            message.setHeader("X-smssync-date", date.toString())
            MimeMessageHelper.setBody(message, TextBody("text"))
            result.add(message, emptyMap())
        }
        return transport.appendMessages(folder, result)
    }

    private fun failureOf(vararg dates: Long, folder: BackupFolderHandle = openFolder()): MailException {
        val returned = try {
            upload(*dates, folder = folder)
        } catch (e: MailException) {
            return e
        }
        throw AssertionError("no exception was thrown; appendMessages returned D+" + (returned - D) / 1000)
    }

    /** The exception of the library's ordinary commands, with the server's words, as the plain MailException. */
    private fun assertRefusal(e: MailException, reply: String) {
        assertThat(e.javaClass).isEqualTo(MailException::class.java)
        assertWithMessage("cause").that(e.cause?.javaClass?.simpleName).isEqualTo("NegativeImapResponseException")
        assertThat(e.cause).hasMessageThat().contains(reply)
    }

    /** One backup through BackupWorker.doWork with a transport of its own, and what it left behind. */
    private fun backup(harness: LateSmsHarness): String {
        val result = harness.backup(newTransport())
        val end = when (result) {
            is ListenableWorker.Result.Success ->
                "success, ${result.outputData.getInt(BackupWorker.PROGRESS_KEY_BACKED_UP, -1)} backed up"
            ListenableWorker.Result.retry() -> "retry"
            else -> "failure"
        }
        val watermark = harness.watermark().let { if (it < 0) "none" else "D+${(it - D) / 1000}" }
        return "$end; watermark $watermark; ${harness.dataTypePreferences.getSmsBackupRecord().size} recorded; " +
            "on the server ${server.stored.map { (it - D) / 1000 }}"
    }

    private companion object {
        const val D = SmsFixture.D
        const val PHONE = "+15550510001"
    }
}
```

#### T-1 `sdlc/artifacts/build/sprints/sprint-025/BUG-051/evidence/tools/bug051.py`

Blob `5c9da90b79999e71aa847c9c72f4dfdf674bae36`.

```python
"""BUG-051: the fix, the injections and the verdict on a run. From the repository root:
  python -B -I -X utf8 bug051.py state start|fixed      blobs of all files, nothing written
  python -B -I -X utf8 bug051.py fix <WORK>             E-1 to E-4, then the pristine copies
  python -B -I -X utf8 bug051.py inject <WORK> <id>     one fault, only on the fixed files
  python -B -I -X utf8 bug051.py restore <WORK>         the pristine copies back
  python -B -I -X utf8 bug051.py judge RED|FIXED|<id> <test-results-dir> <Gradle's log>
  python -B -I -X utf8 bug051.py totals <test-results-dir>   the sums and one line for each class
Texts are compared with LF; a file keeps the line ends it has. A blob is what Git would store."""
import glob, hashlib, os, sys
import xml.etree.ElementTree as ET

IMAP = 'k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/ImapFolder.java'
NOTICE = 'k9mail-vendored/NOTICE'
ADAPTER = 'app/src/main/java/com/zegoggles/smssync/mail/transport/K9MailTransport.java'
PORT = 'app/src/main/java/com/zegoggles/smssync/mail/transport/MailTransport.java'
WORKER = 'app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt'
TESTS = 'app/src/test/java/com/zegoggles/smssync/mail/transport/'
CLASS = 'com.zegoggles.smssync.mail.transport.RefusedAppendTest'
START = {
    IMAP: '40dea070ab9cb35afb7ba0ba2bd3c61f6f303a17', NOTICE: 'c902122e6ea9a8dd76066252935b2d23c5034749',
    ADAPTER: '1c13c3513bc76f15a6b4cbc653004565a5eb219b', PORT: '3611bf701b1bcec1b569fdb976d6d93c86b6a39f',
    WORKER: 'd01ac664b88b0eee86022141b7987d602d714a28',
}
FIXED = {
    IMAP: '3424c53b3cf9dfe4beb60ca108103e7b4fb044b0', NOTICE: 'c2cf4a7271ebcc6516c562b2417eee3029900b1b',
    ADAPTER: '761edcd89de154d5de34f9e77a87ffe05643244c', PORT: '5f439147e0ccdd7598a088c75baa41a9dd57b26f',
    WORKER: 'd01ac664b88b0eee86022141b7987d602d714a28',   # unchanged by the fix
}
NEWTESTS = {
    TESTS + 'ScriptedImapServer.kt': 'e2593edac2d216b06472bd68dd78cc8e06c8df7b',
    TESTS + 'RefusedAppendTest.kt': '9e5b38d0fd08c300d1580236f1a58b9a14618111',
}

LOOP_END = '''                } while (response.getTag() == null);

'''
AFTER = '''                if (response.size() > 1) {
                    /*
                     * If the server supports UIDPLUS'''
CHECK = '''                // BUG-051 (see NOTICE): only a final OK says that the message is stored.
                if (response.size() < 1 || !ImapResponseParser.equalsIgnoreCase(response.get(0), Responses.OK)) {
                    throw new NegativeImapResponseException("Command: " + command + "; response: " + response,
                            AlertResponse.getAlertText(response));
                }

'''
IN_LOOP = '''                    handleUntaggedResponse(response);

                    if (response.isContinuationRequested()) {
                        EOLConvertingOutputStream'''
APPEND_CALL = '''            folder.folder.appendMessages(messages);
            // Return the confirmed max date.'''
SWALLOW = '''            try {
                folder.folder.appendMessages(messages);
            } catch (MessagingException e) {
                if (!e.getClass().getSimpleName().startsWith("Negative")) throw e;
            }
            // Return the confirmed max date.'''
UPLOAD = '''        val confirmedMaxDate: Long = transport.appendMessages(folder, result)
'''
EDITS = [
    # E-1: the fix
    (IMAP, LOOP_END + AFTER, LOOP_END + CHECK + AFTER),
    # E-2: IC-1
    (NOTICE, '''No other source modifications were made.
''', '''No other source modifications were made at the capture (U-027).

Changes made since then, by SMS Backup+ (behavior changes unless noted):

  BUG-051  ImapFolder.appendMessages: a final (tagged) reply to APPEND that is not
           OK throws NegativeImapResponseException, as the commands read through
           readStatusResponse do. Before, a message the server refused passed for a
           stored one.
  BUG-013  ImapStore.closePooledConnections: added, so that the app can force a
           fresh login after creating a folder.
  BUG-012, BUG-015, U-065, U-066
           DefaultTrustedSocketFactory: server name indication, TLS 1.2 floor,
           allow-list of cipher suites.
  U-058    mime4j 0.8.x and commons-io adaptation, removal of the
           org.apache.http.legacy library: listed in build.gradle.
'''),
    # E-3: the adapter's javadoc
    (ADAPTER, '''     * {@code result.getMaxDate()} independently. If the k-9 layer throws (or the append
     * silently fails and we detect it), this method throws and never returns a date.
     */
''', '''     * {@code result.getMaxDate()} independently. The confirmation is the server's final OK to each
     * message; on any other final reply the k-9 layer throws (BUG-051), and so does this method.
     * The rule, the date's unit (MMS: seconds) and the limits: CNTR-MODERNIZATION-007 v3, Rule 6.
     */
'''),
    # E-4: the port's javadoc
    (PORT, '''     * <p><b>Confirmed-append contract (BUG-010 fix):</b> Returns the maximum message date among
     * the messages that were confirmed appended (i.e. the value of
     * {@link ConversionResult#getMaxDate()} at the point the append completed successfully).
     * Callers MUST use this return value — not any separately-computed date — as the date to
     * which the watermark may advance for this batch; the SMS watermark never moves down (U-070).
     * If the append fails, this method throws and never returns a date, so the caller's watermark
     * is never updated ("watermark only advances on confirmed append", compiler-enforced).
     *
     * @param folder the folder handle returned by {@link #openFolder}
     * @param result the converter result whose messages should be appended
     * @return the maximum message date (epoch ms) among the confirmed-appended messages;
     *         equals {@code result.getMaxDate()} if all messages were appended successfully.
     *         Never returns a wall-clock "now" value — always a message-derived date.
     * @throws MailException on any IMAP failure (append never confirmed; caller must not advance watermark)
''', '''     * <p><b>Confirmed append (CNTR-MODERNIZATION-007 v3, Rule 6; BUG-010, BUG-051):</b> returns only
     * after the server has stored every message in {@code result}, and throws otherwise, also when the
     * server refuses a message. Callers MUST advance the watermark for this batch only after a normal
     * return and only from the returned date; the SMS watermark never moves down (U-070). A call can
     * throw although the server has stored a message, and a later backup can then upload it again.
     * Rule 6 has the details, the accepted limits and the known gaps.
     *
     * @param folder the folder handle returned by {@link #openFolder}
     * @param result the converter result whose messages should be appended
     * @return the highest message date of the call, {@link ConversionResult#getMaxDate()}, in the unit of
     *         the phone's own record (SMS and call log: milliseconds; MMS: seconds). Never a wall-clock
     *         "now" value.
     * @throws MailException on any IMAP failure, a refusal by the server included; the caller must not
     *         advance the watermark
'''),
]
FAULTS = {
    'M-1': (IMAP, CHECK, ''),
    'M-2': (IMAP, 'response.size() < 1 || !ImapResponseParser.equalsIgnoreCase(response.get(0), Responses.OK)',
            'response.size() < 1 || ImapResponseParser.equalsIgnoreCase(response.get(0), Responses.NO)'),
    'M-3': (IMAP, IN_LOOP, IN_LOOP.replace('''                    if (response.isC''', '''                    if (!response.isContinuationRequested()
                            && !ImapResponseParser.equalsIgnoreCase(response.get(0), Responses.OK)) {
                        throw new NegativeImapResponseException("Command: " + command + "; response: " + response, null);
                    }

                    if (response.isC''')),
    'M-4': (ADAPTER, APPEND_CALL, SWALLOW),
    'M-5': (WORKER, UPLOAD, '''        dataTypePreferences.setMaxSyncedDateAfterAppend(type, result.maxDate, result.mapList)
''' + UPLOAD),
    'M-6': (IMAP, '''                    throw new NegativeImapResponseException("Command: " + command + "; response: " + response,
                            AlertResponse''', '''                    connection.close();
                    throw new NegativeImapResponseException("Command: " + command + "; response: " + response,
                            AlertResponse'''),
    'M-7': (IMAP, 'if (response.size() < 1 || !ImapResponseParser.equalsIgnoreCase(response.get(0), Responses.OK)) {',
            'if (!response.isList(1) || !ImapResponseParser.equalsIgnoreCase(response.get(0), Responses.OK)) {'),
    'M-8': (IMAP, '!ImapResponseParser.equalsIgnoreCase(response.get(0), Responses.OK)', '!Responses.OK.equals(response.get(0))'),
    'M-9': (IMAP, 'response.size() < 1 || !ImapResponseParser', 'response.size() > 1 && !ImapResponseParser'),
}
INJECTED = {
    'M-1': '40dea070ab9cb35afb7ba0ba2bd3c61f6f303a17', 'M-2': '6211c4764ffb1fd41c4392844ccba37a67d81b0c',
    'M-3': '1ce8cc762a0aece227d15f9b80504805cb74ed46', 'M-4': '8f2373ff74d7699f2ecd6478e5db59efac92d10a',
    'M-5': '9d5730fcc55a744224c46c80e82cc2801379f56a', 'M-6': 'ecc39e950b648db9310390ddbc853bee8f5a3bdb',
    'M-7': 'dfe4966a2f0b04878600e1b036b517b82a45beca', 'M-8': '5e355c0f989f4cb51f739858690f43c2b42885ad',
    'M-9': '3c492bb904d31d84594012d09cd0e3419452cd1d',
}

NO, BAD, EARLY = 'noAfterTheText_isAFailedUpload', 'badAfterTheText_isAFailedUpload', 'noInsteadOfTheGoAhead_isAFailedUpload_andTheTextIsNotSent'
LOGIN, OTHER = 'refusalThatNamesALogin_isStillAMailException', 'refusalUnderAnotherTag_isAFailedUpload'
NEXT, MANY = 'afterARefusal_theNextUploadUsesTheSameConnection', 'severalMessagesInOneCall_theSecondRefused_theCallFails'
UID, NOUID = 'okWithAppendUid_isStored_withoutASearch', 'okWithoutAppendUid_isStored_andTheMessageIsLookedUp'
UNTAGGED, CLOSED = 'untaggedLinesBeforeTheOk_decideNothing', 'connectionClosedBeforeTheReply_isAnIoError'
ONE, THREE = 'refusedSms_leavesNoTrace_andTheNextBackupTakesIt', 'secondOfThreeSmsRefused_theFirstCounts_theOthersWaitForTheNextBackup'
SEARCH, MALFORMED = 'searchRefusedAfterTheOk_theUploadFails_andIsRepeated', 'malformedReply_failsTheBackupAtOnce_andLeavesNoTrace'
ALL = {NO, BAD, EARLY, LOGIN, OTHER, NEXT, MANY, UID, NOUID, UNTAGGED, CLOSED, ONE, THREE, SEARCH, MALFORMED}
NONE = 'no exception was thrown; appendMessages returned D+'
PASSED = {
    **{name: NONE + '0' for name in (NO, BAD, EARLY, LOGIN, OTHER, NEXT)}, MANY: NONE + '2',
    ONE: 'success, 1 backed up; watermark D+0; 1 recorded; on the server []',
    THREE: 'success, 3 backed up; watermark D+2; 3 recorded; on the server [0, 2]',
}
# run -> the tests that must fail, each with a text its failure must hold; every other test must pass
WANT = {
    'RED': PASSED, 'FIXED': {}, 'M-1': PASSED,
    'M-2': {BAD: NONE + '0'},
    'M-3': {UNTAGGED: 'NegativeImapResponseException: Command: APPEND', CLOSED: 'BYE, Shutting down'},
    'M-4': {**PASSED, SEARCH: 'success, 1 backed up; watermark D+0; 1 recorded; on the server [0]'},
    'M-5': {ONE: 'retry; watermark D+0; 1 recorded; on the server []', THREE: 'retry; watermark D+1; 2 recorded; on the server [0]',
            SEARCH: 'retry; watermark D+0; 1 recorded; on the server [0]', MALFORMED: 'failure; watermark D+0; 1 recorded; on the server []'},
    'M-6': {NEXT: 'open() called after close()'},
    'M-7': {NOUID: 'NegativeImapResponseException: Command: APPEND', SEARCH: 'but was : 0'},
    'M-8': {UID: 'NegativeImapResponseException: Command: APPEND'},
    'M-9': {NEXT: NONE + '0'},
}


def read(path):
    with open(path, 'rb') as f:
        return f.read()


def write(path, data):
    with open(path, 'wb') as f:
        f.write(data)


def blob(data):
    data = data.replace(b'\r\n', b'\n')
    return hashlib.sha1(b'blob %d\0' % len(data) + data).hexdigest()


def must(wanted):
    bad = 0
    for path, want in wanted.items():
        found = blob(read(path)) if os.path.exists(path) else 'absent'
        bad += found != want
        print('ok ' if found == want else 'BAD', found, path if path.startswith(('app/', 'k9mail-vendored/')) else os.path.basename(path))
    if bad:
        sys.exit(1)


def swap(edits):
    """All old texts are looked for before anything is written."""
    texts, crlf = {}, {}
    for path, old, new in edits:
        if path not in texts:
            data = read(path)
            crlf[path] = b'\r\n' in data
            texts[path] = data.decode('utf-8').replace('\r\n', '\n')
        if texts[path].count(old) != 1:
            sys.exit(f'BAD old text found {texts[path].count(old)} times in {path}, nothing written:\n{old}')
        texts[path] = texts[path].replace(old, new)
    for path, text in texts.items():
        write(path, (text.replace('\n', '\r\n') if crlf[path] else text).encode('utf-8'))


def judge(run, results, log):
    want, bad, seen = WANT[run], 0, set()
    files = glob.glob(os.path.join(results, f'TEST-{CLASS}.xml'))
    suite = ET.parse(files[0]).getroot() if files else ET.Element('none')
    for case in suite.iter('testcase'):
        name = case.get('name')
        seen.add(name)
        fault = case.find('failure') if case.find('failure') is not None else case.find('error')
        text = '' if fault is None else (fault.get('message') or '') + '\n' + (fault.text or '')
        good = (fault is None and case.find('skipped') is None) if name not in want else want[name] in text
        bad += not good
        print('ok ' if good else 'BAD', 'passed' if fault is None else 'failed', case.get('time') + ' s', name)
        if fault is not None:
            print('      ' + '\n      '.join(text.split('\n\tat ')[0].strip().splitlines()[:6]))
    end = [x for x in read(log).decode('utf-8', 'replace').splitlines() if x.startswith('exit=')]
    if len(end) != 1 or (end[0] == 'exit=0') != (not want):
        bad += 1
        print('BAD Gradle ended with', end or 'no exit line')
    if seen != ALL:
        bad += 1
        print('BAD cases missing or unknown:', sorted(seen ^ ALL))
    print(f"class time {suite.get('time')} s")
    print(f'RESULT run={run} cases={len(seen)} expected-failures={len(want)}', 'matches' if not bad else 'DOES NOT MATCH')
    sys.exit(1 if bad else 0)


def totals(results):
    sums, lines = [0, 0, 0, 0], []
    for path in sorted(glob.glob(os.path.join(results, 'TEST-*.xml'))):
        suite = ET.parse(path).getroot()
        counts = [int(suite.get(k, 0)) for k in ('tests', 'failures', 'errors', 'skipped')]
        sums = [a + b for a, b in zip(sums, counts)]
        lines.append(f"  {suite.get('name')} tests={counts[0]} failures={counts[1]} errors={counts[2]} skipped={counts[3]} {suite.get('time')} s")
    print(f'files={len(lines)} tests={sums[0]} failures={sums[1]} errors={sums[2]} skipped={sums[3]}', *lines, sep='\n')
    sys.exit(0 if lines else 1)


cmd = sys.argv[1]
if cmd == 'judge':
    judge(sys.argv[2], sys.argv[3], sys.argv[4])
elif cmd == 'totals':
    totals(sys.argv[2])
elif cmd == 'state':
    must({**NEWTESTS, **{'start': START, 'fixed': FIXED}[sys.argv[2]]})
else:
    copies = {path: os.path.join(sys.argv[2], 'fixed-' + os.path.basename(path)) for path in FIXED}
    saved = {copies[path]: FIXED[path] for path in FIXED}
    if cmd == 'fix':
        must(START)
        swap(EDITS)
        must(FIXED)
        for path, copy in copies.items():
            write(copy, read(path))
        must(saved)
    elif cmd == 'inject':
        must(FIXED)
        must(saved)
        fault = FAULTS[sys.argv[3]]
        swap([fault])
        must({**FIXED, fault[0]: INJECTED[sys.argv[3]]})
        print('APPLIED', sys.argv[3])
    elif cmd == 'restore':
        must(saved)
        for path, copy in copies.items():
            if read(path) != read(copy):
                write(path, read(copy))
        must(FIXED)
        print('RESTORED')
    else:
        sys.exit('unknown command')
```

## 5. Tests

(A1: two guards more, for a limit and a gap the contract now states.)

**The means.** The vendored module has no tests, against what the bug record supposes. The app's tests have GreenMail, a complete IMAP server that accepts what it is sent; it cannot be told to refuse in a given way. `ImapFolder`'s and `ImapConnection`'s seams are package-private to the library. But the library speaks to any address, so a server of about 90 working lines on the loopback address drives the **real** `K9MailTransport`, `ImapFolder`, `ImapConnection` and parser without any production seam. The adapter test the assignment asks about therefore costs nothing extra: every test goes through it.

The server answers a command it does not know with `OK`, so an unexpected command would not fail by itself; the exchange was read command by command (plan review, depth check).

**Waits.** No test sleeps or polls. The server records before it answers, and the client's call returns after the answer. A connection silent for 30 s is closed by the server, so a client that waits in vain gets an I/O error and the test fails by its text (the library's own limit would be 120 s for each read). Backups run one after the other on the test's thread through `LateSmsHarness`, never one inside another.

| Test | Criterion, case | Today |
|------|-----------------|-------|
| `noAfterTheText_isAFailedUpload` | AC-1 (c) | **fails:** "no exception was thrown; appendMessages returned D+0" |
| `badAfterTheText_isAFailedUpload` | AC-2 (d) | **fails**, same text |
| `noInsteadOfTheGoAhead_isAFailedUpload_andTheTextIsNotSent` | AC-2 (e) | **fails**, same |
| `refusalThatNamesALogin_isStillAMailException` | point 1 of section 2 | **fails**, same |
| `refusalUnderAnotherTag_isAFailedUpload` | (g), its safe half | **fails**, same |
| `afterARefusal_theNextUploadUsesTheSameConnection` | (c), (e): the connection; the first refusal has no text | **fails**, same; M-9 |
| `severalMessagesInOneCall_theSecondRefused_theCallFails` | AC-4, the port | **fails**, "… returned D+2" |
| `okWithAppendUid_isStored_withoutASearch` | AC-3 (a), answered with `ok` in small letters | guard; M-8 |
| `okWithoutAppendUid_isStored_andTheMessageIsLookedUp` | AC-3 (b) | guard; M-7 |
| `untaggedLinesBeforeTheOk_decideNothing` | the test's place | guard; M-3 |
| `connectionClosedBeforeTheReply_isAnIoError` | (f) | guard; M-3 |
| `searchRefusedAfterTheOk_theUploadFails_andIsRepeated` | (b), Rule 6's accepted limit, whole path | guard: `retry; watermark none; 0 recorded; on the server [0]`, then the same message twice; M-4, M-5, M-7 |
| `malformedReply_failsTheBackupAtOnce_andLeavesNoTrace` | (h), Rule 6's known gap, whole path | guard: `failure; watermark none; 0 recorded; on the server []`; M-5. Whoever closes the gap changes "failure" to "retry" here |
| `refusedSms_leavesNoTrace_andTheNextBackupTakesIt` | AC-1, whole path; the log's reason | **fails:** expected `retry; watermark none; 0 recorded; on the server []`, but was `success, 1 backed up; watermark D+0; 1 recorded; on the server []` |
| `secondOfThreeSmsRefused_theFirstCounts_theOthersWaitForTheNextBackup` | AC-4, whole path; newer ones held back | **fails:** expected `retry; watermark D+0; 1 recorded; on the server [0]`, but was `success, 3 backed up; watermark D+2; 3 recorded; on the server [0, 2]` |

**Existing tests the change could turn red:** none expected. Scope: every test that names `appendMessages`, `ImapFolder`, `ImapStore` or GreenMail was searched for. Only `BackupImapStoreDelegateIntegrationTest` lets the real `appendMessages` run. One of its tests finds the message in the folder afterwards, and the others upload the same message in the same way, so GreenMail's reply is an `OK`; its code (2.1.15, `AppendCommand`) answers a stored message with `OK [APPENDUID …]` (depth check). The `MessagingException` it allows (its line 195) belongs to a **search** GreenMail does not support, not to an upload. All others use a mocked folder or a transport double. The whole suite (I2) shows it: row D2.

### Injections (one at a time, on the fixed files; each run is the new class only)

| Id | Fault | Must fail |
|----|-------|-----------|
| M-1 | The status test removed (the defect) | the nine that fail first, with the same texts |
| M-2 | The test made for `NO` only | `badAfterTheText_…`: "no exception was thrown" |
| M-3 | The same test also inside the loop, for every reply but the go-ahead | `untaggedLines…` (the upload throws at `* 1 EXISTS`); `connectionClosed…` ("BYE" instead of "IO Error") |
| M-4 | `Adapter`: the refusal caught and the date returned | the nine, as M-1; `searchRefused…` (`success, 1 backed up; watermark D+0; 1 recorded`) |
| M-5 | `BW`: watermark and record written before the upload: **the caller's duty of Rule 6** | all four with the worker: `refusedSms_…`, `searchRefused…`, `malformedReply_…` (`watermark D+0; 1 recorded`); `secondOfThree…` (`watermark D+1; 2 recorded`) |
| M-6 | The connection closed at a refusal, as after an I/O error | `afterARefusal_…`: "open() called after close()" |
| M-7 | An `OK` without `APPENDUID` taken for a refusal (the likely over-correction) | `okWithoutAppendUid_…`; `searchRefused…` (no search was made) |
| M-8 | The status word compared with regard to case: `!Responses.OK.equals(response.get(0))` | `okWithAppendUid_…`: the upload throws although the server said `ok` |
| M-9 | The test made only for a reply with a text: `response.size() > 1 && …` | `afterARefusal_…`: "no exception was thrown; appendMessages returned D+0" |

Not detected, and stated: a foreign `OK`, or one instead of the go-ahead, taken for this message's (SC-3).

## 6. AC-7: Every Place That Reads Replies by Hand

`git grep readResponse` over the module and the app: scope verified by search. The app has no call of its own.

| Place | Tagged status tested? | Reached by the app | A refusal there today | Right? |
|-------|----------------------|--------------------|-----------------------|--------|
| `Folder:1183`, `appendMessages` | no | every upload | counted as stored | **Corrected here** |
| `Folder:734`, `fetch` | no | **restore**: each message's body (`Adapter:302`), and the dates when more messages are found than asked for (`BackupFolder.getMessagesInternal`) | Body: the message stays empty, "Datatype header is missing" is thrown, `importMessageBody` reports a failed import, and the restore **skips the message and ends as a success** (`RestoreWorker.kt:522-525`). Dates: all count as 1970, so the choice of the newest N is arbitrary | **No. Raised, SC-4** (neighbour of BUG-036). Nothing is marked as backed up or deleted |
| `Folder:821`, `fetchPart` | no | no (no caller in `app/src/main`) | - | Unused |
| `ImapConnection:243`, greeting | no; the greeting has no tag | every connection | A `BYE` greeting is not noticed; the next command finds the connection closed: `IOException` or a refusal, both thrown | Right enough: nothing is taken for done |
| `ImapConnection:747`, `readContinuationResponse` | any own tagged reply throws; foreign tags are skipped | login with a password where the server offers `AUTH=PLAIN` (or CRAM-MD5) | `MessagingException("Command continuation aborted …")`, so a `MailException` and a retry, not "login failed" | Right for safety. The wording for the owner is less exact than for a refusal one step later; not raised further |
| `ImapResponseParser:88`, `readStatusResponse` | **yes** | all other commands: login, capability, `LIST`, `STATUS`, `CREATE`, `SELECT`, `NOOP`, `UID SEARCH` | throws | Right. This is the pattern |
| `ImapFolderPusher` | uses `readStatusResponse` | no (`getPusher` has no caller) | - | Unused |

Callers that turn a thrown refusal into a value, for completeness: `exists()` and `create()` return `false`, and the app checks both (`Adapter:583-589`). `enableCompression` (`ImapConnection:524`) goes on without compression and `retrievePathDelimiter` (`:591`) without a delimiter; both harmless. `getUidFromMessageId` (`Folder:1269`) lets a refused search after a **stored** upload through: the upload then counts as failed and is repeated with every attempt, today as after the fix. That needs a server without `APPENDUID` that also refuses the search. It is older than this fix and unchanged; an accepted limit of Rule 6, tested as a guard, and carried by SC-4.

## 7. Steps

### 7.0 This block opens every shell call (from the repository root)

```bash
unset MSYS_NO_PATHCONV
W=sdlc/artifacts/build/sprints/sprint-025/BUG-051; E=$W/evidence; TL=$E/tools
T=sdlc/artifacts/build/sprints/sprint-020/U-063/evidence/tools      # read-only: sanitize.py, jacoco_pkgs.py
B45=sdlc/artifacts/build/sprints/sprint-025/BUG-045/evidence/tools/bug045.py      # read-only: the named lines of package activity
R=app/build/test-results/testDebugUnitTest; JX=app/build/reports/jacoco/jacocoTestReport/jacocoTestReport.xml
NT=app/src/test/java/com/zegoggles/smssync/mail/transport
IF=k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/ImapFolder.java
WORK="<the work folder the brief names>"; L=$WORK/logs              # raw logs, pristine copies; never named in a repository file
py() { python -B -I -X utf8 "$@"; }
bug() { py $TL/bug051.py "$@"; }
san() { rm -f "$2"; py $T/sanitize.py "$@"; echo "san-exit=$?"; }
ref() { if grep -nE 'HTTP[^ ]* (403|429)|status code (403|429)|Too Many Requests|Could not (GET|HEAD)|[Rr]ate.?limit' "$L/$1.log"; then echo "refusal=YES: row D7"; else echo "refusal=none"; fi; }
run() { local n=$1; shift; rm -rf app/build/test-results/testDebugUnitTest app/build/reports/jacoco/jacocoTestReport/jacocoTestReport.xml
  ./gradlew --console=plain "$@" > "$L/$n.log" 2>&1; echo "exit=$?" >> "$L/$n.log"
  { grep -E '^BUILD |^exit=' "$L/$n.log"; ref "$n"; bug totals $R; } > "$L/$n-run.txt" 2>&1; }
# save <verdict's name> <run>: Gradle's time and exit, the refusal check, the totals for each class and the verdict, in one evidence file
save() { { cat "$L/$2-blobs.txt" 2>/dev/null; cat "$L/$2-run.txt"; bug judge "$1" $R "$L/$2.log"; echo "judge-exit=$?"; } > "$L/$2-all.txt" 2>&1
  san "$L/$2-all.txt" "$E/$2.txt"; grep -vE '^  com\.' "$E/$2.txt"; }
cov() { py $T/jacoco_pkgs.py $JX > "$E/$1-coverage.txt"; grep -E 'smssync\.(activity|mail|mail\.transport|preferences|service) ' "$E/$1-coverage.txt"
  py $B45 cover end $JX > "$E/$1-lines.txt" 2>&1; echo "cover-exit=$?" >> "$E/$1-lines.txt"; cat "$E/$1-lines.txt"; }
GATE=":app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification :app:jacocoTestReport"
ONLY=":app:testDebugUnitTest --tests com.zegoggles.smssync.mail.transport.RefusedAppendTest"
```

- One Gradle run at a time, in the foreground, tool timeout 600000 ms, never with `MSYS_NO_PATHCONV` set. If the harness moves it to the background, wait for the notice. **Never `--refresh-dependencies` or `--write-verification-metadata`.** A repository's refusal ends the session.
- **Never the programs `diff` or `cmp`**; `git diff` and `git diff --no-index` are fine. No `unzip`/`zipinfo` (Python `zipfile`); `javap` only by a JDK's full path; `command ls -1`; Python writes CRLF in text mode; Python always with `-B`.
- No commit, `git stash`, `reset`, `checkout` or `restore`. No process is stopped that this session did not start. No user-profile path, user name, host name or e-mail address in a repository file.
- The framework's hooks change the bug record's front matter, its row in `sprint-plan.md` and `sdlc/.skill-context.json`. Not the developer's; never edited back.
- **Every figure the log states stands in an evidence file.** What does not is left out of the log.

### I0 — Start (run 1)

```bash
mkdir -p "$L" $TL
python -B -I -X utf8 -c "
import re, sys
t = open(sys.argv[1], encoding='utf-8', newline='').read().replace('\r\n', '\n')
for p, b in re.findall(r'^#### [FT]-\d \x60([^\x60]+)\x60\n.*?^\x60{3}\w+\n(.*?)^\x60{3}$', t, re.S | re.M):
    p = p if p.startswith('sdlc') else sys.argv[2] + '/' + p.split('/')[-1]
    open(p, 'wb').write(b.encode()); print(p.split('/')[-1])
" $W/plan.md "$WORK"
{ git rev-parse HEAD; git status --porcelain --untracked-files=all -- app k9mail-vendored build.gradle settings.gradle gradle; echo "porcelain-end"
git hash-object k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/ImapFolder.java k9mail-vendored/NOTICE app/src/main/java/com/zegoggles/smssync/mail/transport/{K9MailTransport,MailTransport}.java app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt
git hash-object --no-filters "$WORK/ScriptedImapServer.kt" "$WORK/RefusedAppendTest.kt" $TL/bug051.py
git grep -h "@Test" HEAD -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"; ./gradlew --status; } > "$L/I0-start.log" 2>&1; san "$L/I0-start.log" $E/I0-start.txt; cat $E/I0-start.txt
run I0 $GATE; san "$L/I0-run.txt" "$E/I0-gate.txt"; grep -vE '^  com\.' "$E/I0-gate.txt"; cov I0
```

Expected: three file names; HEAD, noted as `START`; nothing before `porcelain-end`; the five start blobs of section 3; `e2593edac2d216b06472bd68dd78cc8e06c8df7b`, `9e5b38d0fd08c300d1580236f1a58b9a14618111`, `5c9da90b79999e71aa847c9c72f4dfdf674bae36`; `1058`; no daemon `BUSY`. Gate: `BUILD SUCCESSFUL`, `exit=0`, `refusal=none`, `files=107 tests=1058 failures=0 errors=0 skipped=2`. Coverage: `activity` 390 to 420 of 1023 with `RESULT cover end OK`; `mail` 600 of 746, `mail.transport` 241 of 287, `preferences` 481 or 476 of 574, `service` 1474 of 1645. (The two test files wait in `WORK`, so that the baseline runs without them.) **Begin the implementation log now.**

### I1 — Red (run 2)

```bash
cp "$WORK/ScriptedImapServer.kt" $NT/ScriptedImapServer.kt; cp "$WORK/RefusedAppendTest.kt" $NT/RefusedAppendTest.kt
bug state start > "$L/I1-red-blobs.txt" 2>&1; run I1-red $ONLY; save RED I1-red
```

Expected: seven `ok` blobs; `exit=1`; 15 cases, nine failed with the texts of section 5; `RESULT run=RED cases=15 expected-failures=9 matches`; `judge-exit=0`.

### I2 — The fix, and the whole suite before any injection (run 3)

```bash
{ bug fix "$WORK"; echo "fix-exit=$?"; bug state fixed; git diff --numstat -- app k9mail-vendored; } > "$L/I2-suite-blobs.txt" 2>&1
grep -q "^fix-exit=0" "$L/I2-suite-blobs.txt" && run I2-suite :app:testDebugUnitTest; save FIXED I2-suite
```

Expected: only `ok`; `fix-exit=0`; the four numstat pairs of section 3 and no other line; `exit=0`; **`files=108 tests=1073 failures=0 errors=0 skipped=2`**; `RESULT run=FIXED … matches`.

### I3 — Injections (runs 4 to 12), each in one call of its own, `M-1` to `M-9`

```bash
I=M-1; bug inject "$WORK" $I > "$L/$I-blobs.txt" 2>&1; if grep -q "^APPLIED $I" "$L/$I-blobs.txt"; then run $I $ONLY; fi
{ bug restore "$WORK"; echo "restore-exit=$?"; } >> "$L/$I-blobs.txt" 2>&1; save $I $I
```

Expected each time: only `ok`, `APPLIED M-n`, `RESTORED`, `restore-exit=0`; `exit=1`; `RESULT run=M-n … matches`; `judge-exit=0`. After an interrupted call the first command is `bug restore "$WORK"`.

### I4 — End (run 13)

```bash
bug state fixed > "$L/I4-gate-blobs.txt" 2>&1; run I4-gate $GATE; save FIXED I4-gate; cov I4
mkdir -p "$WORK/apk"; cp app/build/outputs/apk/debug/*.apk "$WORK/apk/end-app-debug.apk"
{ sha256sum < "$WORK/apk/end-app-debug.apk"; bug state fixed; git status --porcelain --untracked-files=all -- app k9mail-vendored build.gradle settings.gradle gradle; git diff --numstat -- app k9mail-vendored
git grep --untracked -h "@Test" -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"
echo "--- CR-021, conditions for Z-1 and Z-2"; git grep -nF "ImapResponseParser.equalsIgnoreCase(response.get(0), Responses.OK)" -- $IF; echo "grep-exit=$?"
git grep -nF -B 4 -A 14 "BUG-051 (see NOTICE)" -- $IF; bug judge FIXED $R "$L/I4-gate.log"; echo "judge-exit=$?"; } > "$L/I4-final.log" 2>&1; san "$L/I4-final.log" $E/I4-final.txt; cat $E/I4-final.txt
```

Expected: `exit=0`, `refusal=none`, `files=108 tests=1073 failures=0 errors=0 skipped=2`, `RESULT run=FIXED … matches`; ` M` for the four files, `??` for the two new ones, nothing else; the four numstat pairs; `1073`. **For CR-021's close-out:** the `git grep` prints **one** line, `…ImapFolder.java:1197:`, `grep-exit=0`; the passage shows it between the end of the loop and the `APPENDUID` comment; the verdict names every test of AC-1 to AC-4 as passed, `judge-exit=0`. It is read from the working tree; after the commit the orchestrator repeats the `git grep` with `<end>`. **Coverage:** every total as at I0, because no app statement changes. `cover end OK`, and `activity` differs only inside BUG-045's 30 named lines; `mail`, `mail.transport` and `service` as at I0 or above; `preferences` 481 or 476. No floor and no build file changes.

**The implementation log** (`$W/implementation-log.md`) says: `START`, blobs, totals, coverage, the hash of the saved APK, Gradle runs with their times, rows that fired; per criterion what is shown by a test **seen failing** (AC-1, AC-2, AC-4; the place of the test, an `OK` without `APPENDUID`, an `ok` in small letters and a refusal without a text through M-3, M-7, M-8 and M-9), what rests on a **guard** (the second upload after a refused search; the malformed reply), and what is only **read** (the table of section 6, the order of the types, the screen during the retries, the retry after a renewed login, SC-3; and, not tested though Rule 6 speaks of it: `BAD` in place of the go-ahead; a login broken off before the credentials are asked for; "from the returned date and no other" (the existing watermark tests use the same date for both); `RequiresLoginException` thrown by the upload itself; the unit of the MMS date; the same-date gap, SC-2). **AC-5, in these words, in the log and in the QA record:** "AC-5: first half met (read: what the owner sees and which result comes back); second half not met by the build: a message refused every time makes every later backup of what is behind it fail, an automatic backup tells the owner nothing and a manual one gives no reason; deferred to the product owner (SC-1, ruling 191)". The criterion's box is not reported as met. IC-2: "javadoc here; contract v3 by CR-021". Last:

```bash
grep -rnE '[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+\.[A-Za-z]{2,}|Users[/\\]|AppData' $W/implementation-log.md $E --exclude-dir=tools; echo "scan-exit=$?"     # 1 = nothing found
command ls -1 $TL     # bug051.py only
```

(The same command in BUG-045's plan had `--include='*.txt'`, which also skips a log named on the command line; the orchestrator's own check covered that log.)

**Files for the orchestrator's commit:** the four files of section 3; the two new test files; `$W/implementation-log.md`; `$TL/bug051.py`; `$E/I0-{start,gate,coverage,lines}.txt`, `I1-red.txt`, `I2-suite.txt`, `M-1.txt` to `M-9.txt`, `I4-{gate,coverage,lines,final}.txt`.

## 8. Decision Table (no row is a repair)

| Row | Observation | What the developer does |
|-----|-------------|-------------------------|
| D1 | At I0 another blob, another count, an uncommitted change under the checked paths, a daemon `BUSY` | Stop and report |
| D2 | A gate or the suite fails, or another total | Except in D5: stop and report. A failing **existing** test is a stop, never an edit |
| D3 | The red run does not match: a red test passes, a guard fails, another text | Except in D5: **stop and report** the case and its text. Nothing is adjusted |
| D4 | An injection does not match | It is restored already (check with `bug state fixed`). Stop and report; no repeat |
| D5 | The only extra failures are class-level ones with no test case run and "Couldn't create lock file … `.robolectric-download-lock`" | Not conclusive: infrastructure. The same step **once** more, its files named with `-r2`. A second occurrence is a stop |
| D6 | The tool prints `BAD` for a blob or an old text, or `restore` fails | Stop and report. Nothing else runs; never by Git |
| D7 | `refusal=YES`, or a dependency's verification fails | The session ends at once |
| D8 | A log without `exit=`, a run that reaches the 600000 ms, or the shell or a tool ends without a visible reason | With a fault injected first `bug restore "$WORK"`, once `./gradlew --status` shows no `BUSY` daemon. Then stop, no second try, report |
| D9 | Coverage: `cover end NOT OK`; `mail`, `mail.transport` or `service` below I0; another total | Stop and report. **No stop:** `activity` inside the 30 named lines; other missed lines there, or a figure outside 390 to 420: into the log with the lines |
| D10 | `sanitize.py` refuses, or the scan finds a line | Leave the file out, stop and report the line numbers |
| D11 | The brief names no work folder | Ask; start nothing |
| D12 | A test passes in one run and fails in another on the same code | Stop and report: a finding, also if a repeat would pass |
| D13 | A failure text "IO Error" where section 5 does not expect it, or "Cannot connect to host", "Unable to get IMAP prefix", "Unable to connect", "Address already in use" or another socket error; or tests that take 30 s or 120 s each | The loopback connection is blocked or did not answer as read (endpoint security?). Stop, no second try, report the text and the times |

## 9. Device: a Regression Check Only (orchestrator, after the reviews)

**The defect itself cannot be shown on a device:** it needs a server that refuses on purpose, and the owner's account must not be brought to its limit. The record says so. Worth a short check is that an ordinary upload still counts, because every upload now passes the new line.

Only `Pixel_9_Pro`, never `Pixel_10_Pro`. No system setting, no uninstall, no clearing of app data. The shell block, `ui`, `tap`, `mark`, `log` and `n` are those of `U-083/plan.md`, section 9a; `OW` is a new empty folder outside the repository.

1. `MSYS_NO_PATHCONV=1 "$ADB" -s $SER shell df /data` shows at least 1 GB available, else "not run: storage".
2. Copy the saved APK to `OW`, compare its hash with the log's; `install -r`, then `shell sync` and `shell sleep 10`: `Success`.
3. Run steps 2 and 3 of `BUG-045/plan.md`, section 7, with the text "BUG-051 test", and judge by its table. **Observed** means: "Done", "Successfully backed up 1 item.", one log line `backedUp=1`, and in addition no line `BackupWorker: MailException`.
4. Delete the raw captures; `sync` and `sleep 10` before any shutdown. Record: `$E/device-check.txt` through `sanitize.py`: date, device, SDK level, APK hash, label counts, fixed log lines, outcome. View dumps and pictures show the account's address and never go in.

A `MailException` with a refusal from the owner's provider would be a **finding of value**: an upload that was silently lost until now. Its response code goes into the record, not the message's date.

## 10. The Change Record (IC-2): CR-021, Applied

`sdlc/artifacts/build/change-records/CR-021-cntr-007-append-returns-only-after-the-server-stored-the-message.md`, applied in `40b1b8ed`. CNTR-MODERNIZATION-007 is at version 3, DES-MODERNIZATION-009 has the right signature, and the work item's front matter lists the requirement, the design and the contract.

| This plan's proposal | What CR-021 did |
|----------------------|-----------------|
| Signature, throws clause, translation row, example, version line, changelog; DES-MODERNIZATION-009; front matter | Taken. The comment at the operation is shorter and points to Rule 6 |
| Rule 6 "Confirmed append" | Taken and widened: what counts as stored, when it throws and with what, the unit of the date, the caller's duty, two accepted limits, three known gaps |
| "a duplicate, never a loss" | **Declined** as too strong: a message refused every time has no backup, and SC-2 is a loss. Amendment A1 follows |
| - | Added: Rule 6 binds any later mail library; the example's `catch` and Error Handling name `RequiresLoginException`, and that it carries no cause; REQ-MODERNIZATION-020 in the contract's `related_requirements` |

**Untrue or missing in the contract, listed by CR-021 and not corrected:** the operation `importMessageBody` is not in the list; the deleted `BackupTask`, `RestoreTask`, `ServiceBase` and `BackupImapStore` are still named; four clauses name only `MailException`; `err_communication_error` where the code uses `status_unknown_error`; gaps in the front matter.

**Left for the close, the orchestrator's:** Z-1 deletes the note "Code not yet at v3", Z-2 changes item 5 of the changelog. The conditions, and where this build shows them:

| Condition of CR-021 | Shown by |
|---------------------|----------|
| AC-1 to AC-4 pass in the end gate | `I4-gate.txt`, `I4-final.txt` |
| The `git grep` prints one line, between the end of the loop and the `APPENDUID` comment | E-1's text holds the searched words exactly once; `I4-final.txt`; repeated on `<end>` |
| The owner's answer on SC-1 is open, or (i) or (iii) | **Before Z-1 and Z-2 the orchestrator writes down the owner's answer, or that it is open.** No build step saves it. CR-021 does not know option (v): it passes over nothing, but once chosen it changes what the known gap says is held back, so Rule 6 needs a change record when (v) is built |
| The contract is the one CR-021 left (LF blob `be5fc5dc7218de4476edbc26a23cd3d8fdba2ae9`) | CR-021's script |

## 11. Risks, Scope Concerns, Hand-Overs

| # | Risk | Answer |
|---|------|--------|
| R1 | A message that has always been refused, and silently passed over, now blocks what is behind it | Intended by option (i), ruling 191; a known gap of Rule 6. The log names the reason; the ways out are in section 2 |
| R2 | A full mailbox makes automatic backups fail where they "succeeded" | True and right; nothing is seen either way (BUG-032, item 4) |
| R3 | A server that stores the message and still answers `NO` | The message can be stored again with each attempt. Not a conforming server (general knowledge) |
| R4 | The loopback server behaves otherwise under Robolectric than in the probe | GreenMail's tests already use loopback sockets there; the red run shows it; D3, D13 |
| R5 | More data volume through retries of a large MMS | Up to five uploads for each start; only while a refusal lasts |
| R6 | The later move to the current mail libraries loses the change | The tests go through the port against a server, not against the library's classes; they move with it (`assertRefusal` names one library class and, like `refusedSms_…`, expects the server's words in its text) |

**Scope concerns (ruling 191 of the orchestrator, 2026-12-24; decision appendix, Record 86):**

| # | Concern | Ruling |
|---|---------|--------|
| **SC-1** | **AC-5: a message the server refuses every time.** Options (i) to (v) with what the owner sees: section 2. Recommended: (i) now, then (iii) together with **(v), stop only the refused type**, before (ii) or (iv) | **The build is (i); nothing of the others is built.** Whether such a message is passed over is the product owner's and is put to them at the close. If they choose (ii) or (iv), CR-021's close-out stops until Rule 6 is corrected |
| SC-2 | **Two MMS, or two calls, with the same date, the first stored and the second refused:** the watermark then stands at the second one's date, the next query asks for `date >` it, and the second is never taken. MMS dates have whole seconds. SMS are safe through the look-back record, unless two are the same in date, address and text. Every interruption between the two does it, not only a refusal; older than this fix | A low bug record at the close; not this work item. Known gap of Rule 6 |
| SC-3 | A final `OK` under another command's tag counts as this message's (case (g)). By reading it cannot arise with a sound server. Of the same kind: an `OK` instead of the go-ahead, before the text was sent | Accepted; accepted limit of Rule 6 (the second form is covered by its words "the first tagged reply … is taken for its answer") |
| SC-4 | The restore's `fetch` does not test the final reply either: a refused fetch skips the message and the restore still says "Successfully restored" (section 6). A refused search after a stored upload repeats the upload (case (b)) | Added to BUG-036 at the close; not this work item |

**Hand-overs.**

- **U-085 (next):** `BW` and the look-back's files keep their blobs. The suite starts at 1073 tests in 108 files. `ScriptedImapServer` with `LateSmsHarness.backup(K9MailTransport(…))` gives a whole backup over the real mail library. A run now ends in "retry" where it "succeeded", if a test ever scripts a refusal.
- **BUG-049:** the append loop is six lines longer; its reads still have no total limit. `ScriptedImapServer` can trickle untagged lines (a script of many) but has no pause yet; a step for that belongs to BUG-049. Neighbour: `Message.calculateSize()` returns 0 when it cannot read the message, and the text could then follow an announced size of 0. A total limit must end in an exception, never in a normal return (Rule 6).
- **BUG-032, item 4, with PO-P:** after this fix a full mailbox makes every automatic backup fail. The owner sees **nothing** unless they open the app and tap "Backup": then the running texts for about seven and a half minutes, then "Error". If everything is refused, the "last backup" date stands still. If only an MMS or a call is refused, it keeps moving, because it is the newest date of all types (`DataTypePreferences.getMostRecentSyncedDate`): then nothing shows that MMS or calls have stopped. The server's words are in the exception's cause in the worker and are lost at `BW:326`; option (iii) starts there.
- **U-073 and the move to the current mail libraries:** Rule 6 binds the replacement; `RefusedAppendTest` tests it. The current upstream library makes the same test and throws `NegativeImapResponseException("APPEND failed")` (U-062 analysis, C-311). The server's words are not in that text: `assertRefusal`, `refusedSms_…` and the reason in the log must be adapted at the move, and option (iii) needs another source for the reason. More tests pin this library beyond Rule 6: `connectionClosed…` ("IO Error"), the two `okWith…` (whether and how it searches), `afterARefusal_…` (one connection), `noInsteadOfTheGoAhead_…` and `severalMessages…` (what is not sent). `malformedReply_…` pins the known gap.
- **A later revision of CNTR-MODERNIZATION-007:** Rule 2 says that "Unable to get IMAP prefix" must not appear in `app/src/main` (it stands there on eight lines, the adapter's catch blocks among them); Rule 1's last sentence confines the library's imports to `K9MailTransport` (other files under `mail/` have them); the gap on a malformed reply could add "or a number the library cannot hold" (a count above 2,147,483,647).
- **The owner's interim advice in the bug record** (after a time when the mailbox was full: "Reset" and back up again) stays valid for messages lost **before** this fix. The fix does not find them.

## 12. What Was Tried, and What Is Not Verified

**Done outside the repository, in the planner's scratch folder; no Gradle, no JUnit or Robolectric test, no device, no network beyond the loopback address:**

- Both test files compiled with Kotlin 2.4.21 against the build's class files; `ImapFolder.java` in its fixed form and under M-2, M-3, M-6, M-7, and both adapter files, the adapter also under M-4, with the JDK's compiler: no error. For A1 the tests, both adapter files and M-4 again. For A2 the tests, M-8 and M-9. M-5's added statement was compiled in a small function, not in `BackupWorker.kt`.
- **A probe** (not run again for A2, which allows no socket: M-8, M-9, the `ok` in small letters and the refusal without a text are compiled and read only): a small program with the library's class files from the last build, three-line stand-ins for `android.util.Log` and `TextUtils`, and `ScriptedImapServer`. It ran every case of section 1, (h) and the refused search of (b) included, against today's classes, the fixed class and those four injections (the two cases of A1 against today's and the fixed class only: the same outcome in both). **Today's library returns normally for (c), (d), (e) and (g) while the server has stored nothing: the defect is reproduced at the library's level.** Fixed: as in the table. The injections: as planned.
- The worker tests' failure texts and M-3's printed by Truth 1.4.5 itself.
- The tool and all shell blocks of section 7 taken from this text and run in a clone, with a stand-in for `gradlew` that writes result files from the state of the sources: every blob, set and total as stated; for A1 and for A2 all of it again, each in a new clone of `40b1b8ed` (for A2 also the scan, with an address in the log: found); a second fix, a second injection, a wrong set and a missing `exit=` line were refused. This tests the commands, not the tests.

**Not verified:** the new tests on Robolectric, above all the four with the real worker (the red run is their first trial; the worker's side of the two new guards is read); the whole suite with the fix; the coverage at the end; what any real mail server sends; the RFC statements marked as general knowledge; the row's text during the retries (read).

## 13. Criteria, Contracts, Quality

| Criterion | Where |
|-----------|-------|
| AC-1 | E-1; `noAfterTheText_…`, `refusedSms_…`; the existing tests named in section 2; M-1, M-4; **M-5 for the caller's duty** |
| AC-2 | `badAfterTheText_…`, `noInsteadOfTheGoAhead_…`, `afterARefusal_…`; M-2, M-6, M-9 |
| AC-3 | the two `okWith…` guards; `untaggedLines…`; M-3, M-7, M-8 |
| AC-4 | section 2; `secondOfThreeSmsRefused_…`, `severalMessagesInOneCall_…` |
| AC-5 | **First half met (read: what the owner sees and which result comes back; section 2). Second half not met by the build:** a message refused every time makes every later backup of what is behind it fail, an automatic backup tells the owner nothing and a manual one gives no reason; deferred to the product owner (SC-1, ruling 191). Not to be reported as met |
| AC-6 | E-3, E-4 (the unit included); section 3, "the other comments" |
| AC-7 | section 6; SC-4 |
| IC-1 | E-1 (six lines), E-2 |
| IC-2 | E-4; CNTR-MODERNIZATION-007 v3 (CR-021), section 10 |

**CNTR-MODERNIZATION-007 v3, Rule 6, sentence by sentence** (after the fix):

| Sentence | Shown by | Kind |
|----------|----------|------|
| Returns only after every message is stored; only a tagged `OK` counts | the seven refusal tests; `untaggedLines…` | seen failing (M-1 to M-4) |
| Return value: the highest date, in the phone's unit, no clock time | `okWith…`, and `K9MailTransportTest.appendMessages_success_returnsConfirmedMaxDate` for the date; the unit for MMS by reading (`HeaderGenerator.java`, `DataTypePreferences.java:67-74`) | guard; read |
| A call without a message returns -1; the caller makes none | `K9MailTransportTest.appendMessages_emptyResult_…`; `BW:389` | existing test; read |
| Throws on `NO`, `BAD`, also instead of the go-ahead | `noAfterTheText_…`, `badAfterTheText_…`, `noInsteadOfTheGoAhead_…`; `BAD` instead of the go-ahead by reading (the same statement) | seen failing; read |
| Throws if the connection fails or the reply cannot be read | `connectionClosed…`; `malformedReply_…` | guards |
| A refused `APPEND` is a `MailException`, whatever its text; so is an I/O error | `refusalThatNamesALogin_…`; `connectionClosed…` | seen failing; guard |
| A login refused, or broken off, while the connection is opened | `K9MailTransportPortMethodsTest`, `K9MailTransportTest` for the translation; the early break by reading (`IMAP/ImapConnection.java:408`, `:440`, `:752`) | existing tests; read |
| Caller: only after a normal return, from the returned date and no other; after a throw nothing | the four worker tests; `BackupWorkerWatermarkTest`; `LateVisibleSmsBackupTest.ac9_…`; `RequiresLoginException` thrown by the upload itself by reading | seen failing (**M-5**, for the order; "no other date" by reading, `BW:475-483`) |
| Earlier calls stand; the count of a run that throws is not carried on | `secondOfThreeSmsRefused_…` (one recorded, then "2 backed up") | seen failing |
| Limit: the tag is not compared | `refusalUnderAnotherTag_…` for the safe half; the `OK` half in the probe and by reading | seen failing; probe |
| Limit: a message can be uploaded twice | `searchRefusedAfterTheOk_…`; `severalMessagesInOneCall_…` (the throw); the lost connection by reading | guard; seen failing; read |
| Not promised: what the owner is shown | section 2 | read |
| Gap: a malformed reply | `malformedReply_…` | guard |
| Gap: a message refused every time | `secondOfThreeSmsRefused_…` (the third is held back); that it repeats in every backup, and MMS and calls, by reading | seen failing; read |
| Gap: the same date | SC-2 | read |

The translation table, Error Handling and the example fit the code after the fix.

**Other contracts and requirements.** CNTR-MODERNIZATION-004 v6 (approved): "a failed `doWork()` returns `Result.retry()`" and the cap hold as written. CNTR-MODERNIZATION-006 (approved): no state changes. REQ-MODERNIZATION-020 (SMS) AC-9, by its letter, and AC-11, by its purpose, are met for refusals for the first time; AC-10's accepted second copy is the limit above. No requirement of `type: standard` exists. No new boundary, no wiring: the line stands in the path every upload already takes.

**Quality Attribute Coverage (ISO/IEC 25010)**

| Characteristic | Finding |
|----------------|---------|
| Functional Suitability | "Backed up" now means stored on the server |
| Performance Efficiency | One comparison for each upload; a refused message is sent up to five times for each start |
| Compatibility | No stored data, key or signature changes; servers with and without UIDPLUS as before |
| Usability | "Error" replaces a false "Done"; the reason is only in the log (SC-1, option iii) |
| Reliability | The heart of the change. The price: a message refused for good holds back what comes after it (SC-1) |
| Security | The server's words reach the device log, as for every other command; no message text, address or credential |
| Maintainability | The same test as the other commands; the module's list of local changes is complete for the first time; a reusable scripted server |
| Portability | Not applicable: plain Java at every supported level |

## 14. Artifacts Consulted

| Artifact | Path | Purpose |
|----------|------|---------|
| BUG-051 | `sdlc/artifacts/build/sprints/sprint-025/BUG-051-a-message-the-mail-server-refuses-is-counted-as-backed-up.md` | The specification |
| BUG-045 plan and evidence (parts); U-083 plan (part); U-086 fixtures | `sdlc/artifacts/build/sprints/sprint-025/` | Pattern, conventions, coverage, device helpers |
| Decision appendix, Records 83 to 86 | `sdlc/artifacts/build/feasibility/U-062/thunderbird-mail-libraries-feasibility-analysis.md` | PO-R, rulings 190 and 191, the device |
| CNTR-MODERNIZATION-007 | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-007-mail-transport.md` | The port, as applied (v3) |
| CNTR-MODERNIZATION-004 (rules, error handling); CNTR-MODERNIZATION-006 (through BUG-045's plan) | `sdlc/artifacts/design/contracts/` | Retry rules; states |
| DES-MODERNIZATION-009, DES-MODERNIZATION-014 (parts); REQ-MODERNIZATION-020 (backup criteria); other approved designs and requirements searched, not read in full | `sdlc/artifacts/design/modernization/`, `sdlc/artifacts/requirements/modernization/` | What they say of an append |
| CR-021 (full); CR-020 (part) | `sdlc/artifacts/build/change-records/` | What was applied, close-out, hand-over; form |
| The three gate reports of this plan | `sdlc/artifacts/build/sprints/sprint-025/BUG-051/` | Amendment A2 |
| BUG-049; BUG-032 (item 4); U-085 and BUG-031 (parts) | `sdlc/artifacts/build/sprints/sprint-025/`, `sdlc/artifacts/stories/` | Neighbours |
| `ImapFolder.java`, `ImapConnection.java`, `ImapResponseParser.java`, `ImapResponse.java`, `ImapList.java`, `NegativeImapResponseException.java`, `AlertResponse.java`, `ImapStore.java`, `ImapFolderPusher.java` (most) | `k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/` | The defect, the pattern, AC-7 |
| `Message.java` (part), `MessagingException.java`, `NOTICE`, `build.gradle`, Git history | `k9mail-vendored/` | Size of a message; local changes |
| `K9MailTransport.java`, `MailTransport.java`, `MailException.java`, `ConversionResult.java`, `MessageConverter.java`, `MessageGenerator.java`, `HeaderGenerator.java` (parts) | `app/src/main/java/com/zegoggles/smssync/mail/` | Adapter, port, one message for each row |
| `BackupWorker.kt`, `WorkerRetry.kt`, `BulkFetcher.java`, `BackupCursors.java`, `BackupQueryBuilder.java`, `BackupItemsFetcher.java`, `RestoreWorker.kt` (parts), `State.java` | `app/src/main/java/com/zegoggles/smssync/service/` | After the throw |
| `DataTypePreferences.java`, `WorkManagerScheduler.kt`, `MainViewModel.kt`, `StatusPreference.java` (parts); `strings.xml` (searched) | `app/src/main/` | Watermark, schedules, screen |
| `BackupImapStoreDelegateIntegrationTest.java`, `K9MailTransportTest.java` (parts), `MailTransportTestFactories.java`, `BackupWorkerWatermarkTest.kt`, `BackupWorkerRetryCapTest.kt` (part), `LateVisibleSmsBackupTest.kt` (part), `LateVisibleSmsFixtures.kt`, `BackupTurnFixtures.kt` | `app/src/test/java/com/zegoggles/smssync/` | What exists, harness |
| `app/build.gradle` (dependencies, coverage) | `app/build.gradle` | What the gate covers |

## Verdict

**PASS.** The defect is read and reproduced against the library's own class files, the cure is the library's own test in the one place that lacks it, every criterion has a test, a reading or a named decision, and every state the developer passes through is checked by its blob. AC-5 is met in its first half only; the second is the product owner's (SC-1) and does not hold up the build (ruling 191). The contract is at version 3, and section 13 maps each sentence of its Rule 6.

## Phase Completion Report
---
story_id: "BUG-051"
phase: "planning"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/BUG-051/plan.md"
story_status: "in-progress"
current_build_phase: "planning"
errors: []
notes: "Amendment A2 after the plan gates (all PASS). The fix is unchanged: six lines in the vendored ImapFolder; javadoc and NOTICE. 15 new tests (9 fail first, 6 guards), 1073 in all; 9 injections; 13 Gradle runs; one developer session. AC-5: first half met, second half not met by the build, deferred to the product owner (SC-1). Z-1 and Z-2 of CR-021 stay for the close."
---
