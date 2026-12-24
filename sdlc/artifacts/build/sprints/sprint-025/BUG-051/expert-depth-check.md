---
artifact_type: gate-result
gate: expert-depth-check
gate_id: "expert-depth-check"
checkpoint: plan-gate
story_id: "BUG-051"
verdict: PASS
verdict_detail: "PASS with recommendations (0 must, 4 should, 5 could)"
severity: warning
iteration: 1
agent: "Solution Architect (separate instance)"
timestamp: "2026-12-24T21:46:00Z"
artifact_reviewed: "sdlc/artifacts/build/sprints/sprint-025/BUG-051/plan.md (iteration 1 with Amendment A1, working tree, blob 30075691b168c161672455830ebfdf0716f72897)"
base_commit: "40b1b8ed"
blockers: 0
---

# Gate Report: expert-depth-check — BUG-051

## Verdict: PASS with recommendations

The six lines are right and stand in the right place. By reading, every refusal reaches them, no stored message is newly refused, and no test can wait without limit.

The four "should" items are about text: one untrue sentence, and three gaps in what the product owner is told for SC-1 and in the hand-over to the library move. None of them changes the fix, a test, a blob or the number of Gradle runs.

## 1. What I did

- **Read in full:** the plan, the bug record, `ImapFolder.java`, `ImapConnection.java`, `ImapResponseParser.java`, `ImapStore.java`, `K9MailTransport.java`, `BackupWorker.kt`, `BulkFetcher.java`, `BackupTriggerWorker.kt`, Rule 6 of CNTR-MODERNIZATION-007.
- **Read in part:** `WorkManagerScheduler.kt`, `WorkerRetry.kt`, CNTR-MODERNIZATION-004, `MessageGenerator.java`, `HeaderGenerator.java`, `Attachment.java`, `DataTypePreferences.java`, `MainViewModel.kt`, the vendored message classes, the test harness, BUG-032, the mail library analysis (U-062).
- **Read as byte code** (Gradle cache): `calculateNextRunTime` and part of `WorkerWrapper` of `work-runtime` 2.9.1; `AppendCommand` of GreenMail 2.1.15.
- **Ran in a scratch clone outside the repository:** the plan's three files extracted and `bug051.py` with `fix`, all seven `inject` and `restore`. Every blob and numstat pair is as stated.
- **Not done:** no Gradle, build, test, socket, device or network. I did not repeat the planner's probe. What I say of test behaviour is read.

"GK" marks general knowledge that I did not check.

## 2. The points asked

### Point 1: the protocol cases

The library always sends a synchronizing literal `{n}` and waits for `+`. It never uses `LITERAL+` (read).

| Server's answer | After the fix (read) |
|-----------------|----------------------|
| `+`, then `OK [APPENDUID …]` | stored, no search |
| `+`, then `OK` without the code | stored, then the search |
| tagged `NO` or `BAD`, before or after the text | throws; the connection is in step |
| `NO [TRYCREATE]` | throws, **and the retry cures it**: each attempt builds a new transport, which asks `STATUS`, creates the folder and uploads. The library itself does nothing with the code. Today the message is lost |
| untagged `EXISTS`, `OK [ALERT]`, `NO` | decide nothing |
| `BYE`, then the end of the connection | I/O error, as today |

**What Gmail sends (GK):** `[OVERQUOTA]` for a full account and for its bandwidth limits; it announces a size limit of about 35 MB through `APPENDLIMIT`. I know of no documented code for a throttled upload.

**What of the library's own output could a strict server reject?**

- Flags (`()` or `(\Seen)`), the quoted UTF-7 folder name, line ends (converted to CRLF) and bodies (quoted-printable or base64, so no NUL) are sound (read).
- **The date is the one weak place.** A date after the year 9999 gives a five-digit year, which is not valid IMAP. Such a row can exist, for example an MMS whose date was stored in milliseconds and is multiplied by 1000 again (GK that such phones exist). A strict server answers `BAD` every time. This is a more likely permanent refusal than size (C-4).

**The search after an `OK` without `APPENDUID`:**

- If the search is refused, `NegativeImapResponseException` passes `getUidFromMessageId`, which catches only `IOException`. **It throws today too.** The premise "today: no exception" is wrong for a refused search and right for an empty one, which returns `null` before and after the fix.
- The six lines change nothing here. For a refused `APPEND` they only skip the useless search.
- The plan is right that the message is then stored again by the next backup. Catching the refused search would be better behaviour, but it is a separate change, and SC-4 carries it.
- Gmail announces UIDPLUS (GK), so the owner's account should not reach this corner.

### Point 2: no stored message is refused

- The test ignores case.
- For `tag OK [APPENDUID 1 2] done` the parser gives element 0 `OK` and element 1 the list. For a bare `tag OK` it gives one element, `OK`, which passes.
- The library does not pipeline. A late `OK` of another command could only be taken for this one (SC-3), never cause a refusal.
- Gmail is reported to drop a second identical copy and still answer `OK` (GK, not certain). Then "stored twice" would not be visible to the owner. The plan rightly says this is not known.

### Point 3: retries, days, and the owner

**The figures are confirmed.** WorkManager waits 30 s × 2^(starts − 1), and the worker gives up at attempt 4. So 30, 60, 120, 240 s: five uploads, 450 s of waiting plus the uploads. It is the same for all types.

- A regular run then waits a full period **from its failure**, so the cycle is about 2 h 7.5 min.
- An incoming run starts at most every 15 minutes, because the content trigger is a 15-minute periodic work. A new SMS replaces a waiting retry and starts again at attempt 0.

**What a permanent refusal costs per day** (computed; Doze makes it less, GK):

| | Uploads | Logins |
|---|---------|--------|
| Regular, every 2 h | about 56 | about 170 |
| Each incoming trigger adds | 5 | 15 |
| Upper bound of incoming triggers (96 a day) | 480 | 1,440 |

- **Three logins for each attempt** (read): `checkSettings` opens and closes one connection, and `exists()` opens two, one for the prefix and one for `STATUS`. These two go back to a pool that is dropped without being closed.
- Today a run with nothing new makes no connection at all. A stuck backup always has something to send.
- **Weight:** low for the battery. For the provider it is modest: the logins succeed, so it does not look like password guessing. Gmail limits simultaneous connections (15) and daily upload volume (about 500 MB) and can block IMAP for up to a day (GK). A refused 3 MB MMS would cost about 170 MB a day from the regular runs alone. It belongs in SC-1, but it does not decide it (S-2).

**Is option (i) defensible as the default?** Yes. It loses nothing, and a full mailbox is the likely cause: SMS are tiny, and Gmail's quota is shared with other services (GK). For that cause "fail and keep for later" is exactly right.

**It is not good enough to leave silent.** The plan says the standing "last backup" date is the only other sign. That is true only if everything is refused. The date is the newest of all three types (`getMostRecentSyncedDate`). If an MMS is refused, SMS still go up and **the date keeps moving**, while MMS and calls have stopped (S-1).

**The minimum the app should do later:** one notification when automatic backups have ended in failure for about a day, with the date of the last complete backup.

**A safe option is missing (S-3).** Each type has its own watermark. A run could stop only the refused type, go on with the others and still end as "retry". That passes over nothing and needs no reading of the server's text.

### Point 4: the scripted server

**The exchange is complete** (read, command by command):

| Step | Commands |
|------|----------|
| First connection | greeting with capabilities, `LOGIN`, `LIST "" ""` |
| Second connection | `LOGIN`, `STATUS` |
| Opening, on the first connection | `NOOP`, `SELECT` |
| Each upload | `NOOP`, `APPEND` |

- Only `IMAP4rev1` is advertised, so there is no `AUTH=PLAIN`, `NAMESPACE`, `COMPRESS` or `SPECIAL-USE` exchange. `APPENDUID` depends on the script, not on a capability.
- Port 0, the loopback address, CRLF and the `size + 2` read are right. Plain text is allowed, as in the GreenMail test; the network security configuration does not govern raw sockets (GK).

**What bounds a test:**

- The server closes after 30 s of silence. The library gives up connecting after 30 s and reading after 120 s. A write cannot block, because the server always reads or closes.
- If a security product accepted connections and passed nothing on, each test would take up to 120 s and the class up to about 30 minutes. The 600 s limit and row D8 catch that. A stuck run is slow, not endless.
- An unexpected error in a server thread closes the socket, so the client gets an I/O error at once.

**A blocked socket would not say "IO Error"** in most cases, so D13 names the wrong texts (C-2). The action is the same through D2 to D4. No worker test passes for the wrong reason: `refusedSms_…` also checks the server's words in the log.

### Point 5: do the tests prove what they say?

Yes, by reading. The nine red tests fail because today's code returns normally, and the six guards pass today.

| Fault | Noticed? |
|-------|----------|
| The test only when `response.size() > 1` | **No.** Every scripted refusal has a text (C-1) |
| The check after the UID handling | No, and harmless: it still throws, after a useless search |
| The check where the early `NO` does not reach it | Yes, `noInsteadOfTheGoAhead_…` |
| A refusal that names a login turned into `RequiresLoginException` | Yes, `refusalThatNamesALogin_…` |
| The worker counts before the call | No, and harmless: a run that throws reports no count |
| Watermark before the call | Yes, M-5 |

**GreenMail's reply is settled:** its `AppendCommand` answers a stored message with `APPENDUID` (byte code). The plan lists this as not verified (C-3).

### Point 6: the later library move

- The repository already holds the evidence: claim **C-311** of the U-062 analysis, opened at a fixed upstream commit, says that a negative reply throws `NegativeImapResponseException("APPEND failed")`. The plan calls this "believed (general knowledge)".
- **The difference matters:** the server's words are not in that text. After the move the log no longer names the reason, `assertRefusal` and `refusedSms_…` fail on the text, and option (iii) needs another source for the reason (S-4).
- Also recorded there: upstream sends no date with `APPEND` (C-264), and its read timeout is 60 s.
- **Same function, listed and not to be fixed here:**
  - `uidMap` is filled after `setUid`, so it maps the new id to itself. The app ignores the map.
  - `calculateSize()` returns 0 when it fails to read the message (C-5).

### Point 7: is the plan heavier than it needs to be?

The fix and the server are not. The seven injections for six lines are at the upper end. M-3, M-6 and M-7 guard against mistakes nobody has made, but each costs one short run and they are already prepared. I would keep them. `refusalUnderAnotherTag_…` pins a side effect of an accepted limit; whoever later compares tags will have to change it.

## 3. Recommendations

### Must

None.

### Should (text only; no blob and no Gradle run changes)

| # | Place | Change |
|---|-------|--------|
| **S-1** | Section 11, hand-over "BUG-032, item 4" | Replace "The "last backup" date stands still, which is the only other sign." with: "If everything is refused, the "last backup" date stands still. If only an MMS or a call is refused, it keeps moving, because it is the newest date of all types (`DataTypePreferences.getMostRecentSyncedDate`): then nothing shows that MMS or calls have stopped." |
| **S-2** | Section 2, AC-5, after "Each start uploads the message up to five times; …" | Add: "With a regular backup every 2 h that is about 56 uploads and 170 logins a day (three logins for each attempt), and 5 uploads and 15 logins more for each incoming trigger, at most one every 15 minutes. Low cost for the battery; the provider could throttle the account (general knowledge)." |
| **S-3** | Section 2, table of options, and SC-1 | Add option (v): "**Stop only the refused type.** The run goes on with the other types and still ends as a retry. Each type has its own watermark, so nothing is passed over and the server's text need not be understood. A refused SMS no longer holds back MMS and calls. Cost: with a full mailbox up to three refused uploads for each attempt instead of one. Needs a change in `BackupWorker` and in Rule 6's known gap." Recommend it with (iii), before (ii) or (iv). Not built here |
| **S-4** | Section 11, R6 and the hand-over "U-073 …" | Replace "The current upstream library is believed to make the same test (general knowledge)." with: "The current upstream library makes the same test and throws `NegativeImapResponseException("APPEND failed")` (U-062 analysis, C-311). The server's words are not in that text: `assertRefusal`, `refusedSms_…` and the reason in the log must be adapted at the move." In R6, "(`assertRefusal` names one library class)" becomes "(`assertRefusal` names one library class and, like `refusedSms_…`, expects the server's words in its text)" |

### Could

| # | Place | Change |
|---|-------|--------|
| **C-1** | F-2, `afterARefusal_theNextUploadUsesTheSameConnection` | `server.onAppend("$TAG NO refused at once")` becomes `server.onAppend("$TAG NO")`. This covers a refusal without a text at no extra run, and no expected text changes. New blobs: `RefusedAppendTest.kt` `5e7163e55004d1da876c63bf048e0d2fe8ee3081`, `bug051.py` `a956f5008587b3c9631d0289f7cba4bdbc8b6a72`; the old ones stand in the A1 table, F-2, T-1 and I0. Skip it if the plan is not opened for anything else that changes a blob |
| **C-2** | Section 8, D13 | Add the texts a blocked socket really gives: "Cannot connect to host", "Unable to get IMAP prefix", "Unable to connect", or tests that take 30 s or 120 s each |
| **C-3** | Section 12, "Not verified" | Take out "GreenMail's reply included": GreenMail 2.1.15 answers a stored message with `OK [APPENDUID …]` (byte code of `AppendCommand`) |
| **C-4** | Section 2, AC-5 | Add: "Refusals that repeat need not be about size: a row dated after the year 9999 gives a date the server may answer with `BAD` every time. A deleted folder (`[TRYCREATE]`) is no such case: the retry creates it again." |
| **C-5** | Section 1, "Can (g) happen?" | The announced size is 0 if `Message.calculateSize()` fails to read the message (it logs and returns 0). If the text is then sent after all, the server reads it as commands. Name it as one more neighbour for BUG-049; do not fix it here |

## 4. For the product owner, on SC-1

1. After this fix the app no longer says "backed up" for a message the server refused. The price: the app stops at that message and keeps trying.
2. The likely cause is a full mailbox. Then stopping is right: nothing is lost, and the backup goes on by itself once there is room.
3. The rare case is one message the server never accepts. Everything behind it then waits, for an SMS also all MMS and calls, until you act.
4. You would probably not notice. Automatic backups fail without a message, and the "last backup" date can even keep moving.
5. My advice: keep "stop and retry" for now, and do not let the app skip messages on its own. Ask for two small follow-ups: a notification when backups have failed for about a day, and that a refused message holds back only its own kind.
6. The repeated attempts cost little battery. A large refused MMS could use noticeable data and, in a bad case, make the provider slow the account down for a while.

## Phase Completion Report

---
story_id: "BUG-051"
phase: "plan-gate/expert-depth-check"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/BUG-051/expert-depth-check.md"
errors: []
notes: "PASS with recommendations: 0 must, 4 should (text only), 5 could. Fix, tests and tool may stay as they are."
---
