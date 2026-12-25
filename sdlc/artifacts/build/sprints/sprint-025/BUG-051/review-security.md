---
artifact_type: review-security
story_id: "BUG-051"
verdict: "PASS"
agent: "Security Reviewer"
timestamp: "2026-12-25T00:55:00Z"
blockers: 0
warnings: 5
---

# Security Review: BUG-051

## Review Summary

Reviewed the uncommitted change on `5729b5f0`: `ImapFolder.java` (blob `3424c53b`), `NOTICE` (`c2cf4a72`), the javadoc of the port and the adapter, `ScriptedImapServer.kt` (`e2593eda`), `RefusedAppendTest.kt` (`9e5b38d0`), the evidence and its tool. Nothing was built or run.

**The original finding (SR-1 of BUG-045) is closed.** Every reply to an `APPEND` that is not `OK` now makes the upload throw, and nothing behind the call (watermark, look-back record, count) runs.

**Paths to silent loss remain, none of them through a refused reply as such.** The nearest is the known same-date gap for MMS and calls, which is wider than Rule 6 says (SR-2). Two others lie outside the reply handling and are older (SR-3, SR-4).

The price of the fix is a backup that stops without telling the owner (SR-1). That is the better state, and the follow-up the product owner has ordered addresses it.

Short names: `…` = `app/src/main/java/com/zegoggles/smssync`; `Imap` = `k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap`. "GK" marks general knowledge that was not checked.

## Verdict: PASS

**PASS WITH FINDINGS.** No Critical or High finding. One Medium, four Low, nine Informational.

## Findings

### Blockers

None (no Critical, no High).

### Warnings

| Id | Severity | Place | Finding | Origin | Recommendation |
|----|----------|-------|---------|--------|----------------|
| SR-1 | Medium | `…/service/BackupWorker.kt:323-326`, `:382-398`; `…/service/WorkerRetry.kt:24-32`; `…/activity/MainViewModel.kt:252-254` | **A message refused every time stops the backup of what is behind it, for as long as the refusal lasts, and automatic runs say nothing.** The retries of one run are bounded (five uploads); the number of periods is not. If only an MMS or a call is refused, the "last backup" date can keep moving | **New state, chosen on purpose** (ruling 191; PO-U, PO-V). It replaces silent, lasting loss | **The follow-up work item**, in this sprint as decided. Until then the owner should know it (last section) |
| SR-2 | Low | `…/service/BackupQueryBuilder.java:124-153`, `:61-64`; `…/preferences/DataTypePreferences.java:184-186` | **The same-date gap is wider than Rule 6 states.** Rule 6 names a call that throws. The limit per backup does the same **in a run that ends with success**: if the limit falls between two MMS of the same second, the next query asks for `date >` that second and the second MMS is never taken. An MMS that appears later with an already stored second is lost in the same way. MMS dates have whole seconds, so this is possible for MMS and very unlikely for calls (milliseconds) | **Pre-existing** | **Bug record**: the one planned for SC-2, with these two cases added. Correct Rule 6's gap with the follow-up's change record |
| SR-3 | Low | `…/mail/MessageGenerator.java:129-131` with `…/mail/MmsSupport.java:93-129`; `…/mail/Attachment.java:76-86`, `:56-63`; `BackupWorker.kt:406-414` | **Two losses before the upload.** (a) If the address query of an MMS gives no cursor or no recipients, the MMS converts to nothing; only a log line is written, and the next stored MMS moves the watermark past it. (b) If an attachment cannot be opened, an empty one is uploaded and the MMS counts as backed up | **Pre-existing**, found while tracing the watermark | **New bug record** (low): tell "the query failed" from "no recipients", and log or count an attachment that could not be read |
| SR-4 | Low | `k9mail-vendored/src/main/java/com/fsck/k9/mail/Message.java:198-212`; `Imap/ImapFolder.java:1166`, `:1177-1193` | **The announced size and the sent text can differ.** `calculateSize()` returns 0 if writing the message fails once. If the second writing succeeds, the server is told `{0}` and reads the message's text as commands of the logged-in session. An `OK` for the empty message would count as stored. Needs a read error that goes away between two readings; an outsider cannot time it. The depth check named it (C-5) | **Pre-existing** | **BUG-049's work item** or a record of its own: treat a failed size calculation as a failed upload, and stop if the count of bytes sent differs |
| SR-5 | Low | `…/mail/transport/K9MailTransport.java:447-457`; `Imap/ImapStore.java:342-348`, `:362-369` | **Connections are not closed at the end of a run.** `closeFolders()` puts them into a pool that is then dropped. Each attempt leaves up to two open until the system collects them. With five attempts in about eight minutes that can be up to ten, and providers limit simultaneous connections (Gmail: 15, GK) | **Pre-existing**; the retries after a refusal make it matter more | **The follow-up work item**: call the existing `closePooledConnections()` after `closeFolders()` |

- SR-1 — Classification: defer-justified — the product owner has decided the rule and ordered the follow-up in this sprint.
- SR-2 — Classification: defer-justified — it needs a different watermark rule for MMS and calls, not a change of this diff.
- SR-3 — Classification: defer-justified — it is in the conversion of messages, outside the diff.
- SR-4 — Classification: defer-justified — it is an older weakness of the library with a test of its own to write.
- SR-5 — Classification: defer-justified — it changes the end of every run and belongs with the retry work.

### Informational

| Id | Place | Note | Recommendation |
|----|-------|------|----------------|
| I-1 | `Imap/ImapFolder.java:1194`, `:1160`; `Imap/ImapResponseParser.java:94-110` | The tag is not compared. **No worse than stated:** each call starts with a `NOOP`, whose reader drops tagged replies left over from before. Only a server that sends an `OK` nobody asked for can use this, and it could as well answer `OK` properly | Accepted. The `NOOP` is a second reason Rule 6 could name |
| I-2 | `Imap/ImapResponseParser.java:346`, `:382`; `Imap/AlertResponse.java:86`; `Imap/ImapFolder.java:1215` | More malformed replies end unchecked than Rule 6's example: a huge or negative literal size, a list where a text is expected. **None records anything.** A malformed list after an `OK` fails the run although the message is stored, so it is uploaded again | Accepted (known gap). A huge literal raises an `Error`, which `catch (e: Exception)` (`BackupWorker.kt:160`) does not see; the lock is still given back (`BackupTurn.kt:50-54`) |
| I-3 | `Imap/ImapFolder.java:1198`; `Imap/ImapResponseParser.java:430-435` | The exception's text holds the server's words without a length limit or filter. A line ends only at a carriage return, so a line feed inside can fake a line in the device log | Accepted today (log only). Must be filtered before it is shown (last section) |
| I-4 | `app/src/main/res/values/arrays.xml:108-122`; `Imap/ImapConnection.java:208-212` | The connection security can be set to "None". Then someone on the path can read the password and forge an `OK`: silent loss. The default is TLS, and `network_security_config.xml` does not cover raw sockets (GK; BUG-041 notes its wrong comment) | Accepted: the owner's own setting. Keep "TLS" or "STARTTLS" |
| I-5 | `…/service/RestoreWorker.kt:467`; `…/preferences/SmsBackupWindow.java:51` | A restore or "Skip" can raise the SMS watermark past an SMS that is held back. If it then lies more than six hours below, no later backup takes it. Not likely by a restore (it needs restored SMS that are newer) | Consider in the follow-up |
| I-6 | `RefusedAppendTest.kt:43-54`; `ScriptedImapServer.kt:65-77` | If the transport cannot be built in `setUp`, `tearDown` still closes the server. A connection accepted in the instant of `close()` can outlive the test by up to 30 s, on a daemon thread | Accepted |
| I-7 | `evidence/I4-scan.txt`; plan, line 1127 | The corrected scan did read the log. It leaves out `tools/` and does not look for user or host names | This review searched for them everywhere: nothing found |
| I-8 | `evidence/tools/bug051.py:282-287` | `restore` checks the saved copies, not the files it overwrites. Run later with the old work folder, it would replace newer edits of five source files | Accepted: a one-off evidence tool |
| I-9 | `sdlc/.skill-context.json` | Untracked, not part of the work item (times and step names) | Leave it out of the commit |

## The Six Questions

### 1. Is the original finding closed? Yes

| What the server does | What the code does | Counted or passed over? |
|----------------------|--------------------|-------------------------|
| Tagged `NO` or `BAD` after the text | The loop ends (`ImapFolder.java:1194`), `:1197-1200` throws; the adapter gives a `MailException` (`K9MailTransport.java:213-217`) | No |
| The same instead of the go-ahead | The same; the text is never sent | No |
| `NO` without a text; `ok` in small letters | Throws; counts as `OK` | No; stored |
| Any other tagged word | Throws | No |
| Untagged `NO`, `OK [ALERT]`, `EXISTS` | Decide nothing; the loop reads on | No |
| `BYE`, or a closed connection | The next read throws `IOException`; "IO Error"; both ends closed | No |
| No answer | The read ends after 120 s; "IO Error". A trickle can go on without end (BUG-049) | No |
| Malformed reply | `IOException` (retry) or an unchecked exception (failure at once) | No |
| `NO` or `BAD` under another tag | Throws | No |
| `OK` under another tag, or instead of the go-ahead | Counts as stored | **Yes** (I-1): only a server that breaks the protocol |
| `OK`, but the message is not kept | Counts as stored | **Yes**: no client can notice this at the upload |

After a throw nothing behind `BackupWorker.kt:475` runs: neither the watermark and record (`:483`) nor the count (`:405`).

**Rule 6 against the code:**

| Statement | Judgement |
|-----------|-----------|
| Limit: the tag is not compared | True, and not worse (I-1) |
| Limit: a message can be uploaded twice | True. A duplicate, not a loss |
| Gap: a malformed reply | True, with more forms than the example (I-2). No loss |
| Gap: a message refused every time | True. Nothing is passed over (SR-1) |
| Gap: the same date | True, but **wider than stated** (SR-2) |

**Silent loss that remains, plainly:**

1. Two MMS of the same second, separated by a refusal, any interruption or the limit per backup (SR-2).
2. An MMS that converts to nothing, or whose attachment cannot be read (SR-3).
3. A message sent under a wrong size and answered with `OK` (SR-4): very unlikely.
4. A server that says `OK` and does not keep the message, or a forged `OK` on a connection without TLS (I-4).
5. Above a held-back SMS, a raised watermark (I-5).

The list covers the paths read here; it is not a proof that there are no others.

### 2. Stalling and abuse: the new state is the better one

- **Before**, a refusal lost messages for good and the screen said they were saved. **Now** nothing is lost while the phone keeps the messages, and the backup goes on by itself when the cause is gone. The risk left is time: a phone lost during a long, unnoticed stop takes the waiting messages with it.
- **Who can cause it:** the mail server. With TLS someone on the network path cannot forge a refusal: `DefaultTrustedSocketFactory` allows only TLS 1.2 and 1.3, and the certificate and the host name are checked (`TrustManagerFactory.java:76-77`), or the pinned certificate is. Such a person can cut or delay the connection, which stopped backups before this change too.
- **Bounded within a run:** five uploads, with 30, 60, 120 and 240 s between them, then failure. **Not bounded over days.** The depth check's figures (about 56 uploads and 170 logins a day at a 2 h schedule; up to 480 uploads more from incoming messages) follow from the code.
- **Account lock:** unlikely through the logins, because they succeed. More likely is throttling through volume: a refused 3 MB MMS costs about 170 MB a day from the regular runs alone, and providers limit volume and connections (GK). A bound belongs in the follow-up. It is not a finding against this change.
- **The lock of BUG-049: confirmed, a refusal does not hold it.** The exception leaves `BackupTurn.take` through its `finally` (`BackupTurn.kt:50-54`), `closeFolders()` sends nothing to the server, and the lock is free during the waiting time between retries.

### 3. Information in the exception and the log

| Part | Content | Sensitive? |
|------|---------|------------|
| `command` | Folder name, flags (`\Seen` or none), the message's date and time, its size in bytes. **No text, no phone number, no address, no credential** | Little: when a message was sent or received, and the label the owner chose |
| `response` | Tag, status word, code and the server's free text | Normally not. A server **can** put the account name, an identifier or a web address into it, and a bad one could echo message content |

- **Where it goes:** the device log, tag `SMSBackup+`, level warning, with the cause chain (`BackupWorker.kt:325`; `:536` after a renewed login). Also in release builds: no rule in `app/proguard-rules.pro` removes log calls. Other apps cannot read it on current Android (GK); it is part of a bug report.
- **The app's own log file:** nothing writes to it. The only use of `AppLog` left in the app is its display. With debug logging on, the library also logs each server reply under the tag `k9`, as before.
- **The screen:** nothing. `MainViewModel.kt:254` builds a fixed text. `State.getDetailedErrorMessage` (`State.java:56-71`) would show the cause chain, but no code calls it.
- **The alert text:** `NegativeImapResponseException.getAlertText()` has no caller. It is text the server chooses, so a spoofing concern once it is shown.

### 4. No new surface: confirmed

`git status` and the diff show six new lines in one method, `NOTICE`, and javadoc in two files. Manifest, permissions, exported components, network configuration, TLS code, credential handling, Gradle files and dependencies have no change.

**Licence:** the Apache licence asks that changed files carry a notice of the change. The new lines carry a comment that points to `NOTICE`, and `NOTICE` now lists the change. Its former sentence "No other source modifications were made" was no longer true and is corrected.

### 5. The test server and the tests: sound

- **Socket:** bound to `127.0.0.1` with a port the system chooses (`ScriptedImapServer.kt:26`); closed in `tearDown`; daemon threads; 30 s of silence end a connection (see I-6).
- **Plain text, on loopback only.** The transport is built with `SYSTEM_VALIDATED`. No trust-all manager, no security override and no flag for other tests is set.
- **Credentials:** a generic user and password word in the address, obviously fake.
- **Another local process** could connect and would get scripted replies only. It could use up a script and make a test fail. The server serves no file and no data of the machine; what it records stays in the test's memory.

### 6. Files to be committed: clean

- Searched all files of the work item's folder (with `evidence/` and `tools/`) and both test files for the user and host names, profile and drive paths, mail addresses, host addresses, phone numbers and secret words. **No private value.** Hits are the loopback address, a public Gradle documentation address, names of test classes, the pattern of the plan's own scan, and two message ids of the form `<date@test>`.
- The one phone number is in the 555 form.
- **The scan covered the log:** the command of plan line 1127 no longer has the filter that skipped it, and its control line agrees with the log (one line with "Rule 6"). Repeated here over the log, the evidence and the three gate reports: nothing found.
- **The tool** uses no network, starts no process and deletes nothing. `fix` and `inject` refuse if a file is not in the expected state; see I-8 for `restore`. Its blob is the one the log names.
- No `__pycache__` or `.pyc`.

## Security Checklist

- [x] Input validation: the server's final status is now tested
- [x] Path traversal prevention: no path is built from input
- [x] Authentication/authorization: not touched
- [x] Data exposure: no text, number, address or credential in the new message
- [x] Error handling: fails closed; the server's words go to the device log only (I-3)
- [x] No hardcoded credentials or secrets
- [x] Dependencies: unchanged (no vulnerability database was consulted)

## Runtime Claims Verified

- [x] `## Runtime Claims` read: two claims, each with a design, a command and raw output
- [x] Every declared claim has an embedded probe; no escape hatch
- [x] Probe design adequate: the real adapter, folder, connection and parser over a real socket; only the server is a double. Both were seen failing under an injected fault (`M-3`, `M-6`). Stated limits: no TLS, no device, a closed connection and not a hanging one
- [x] Completeness: the security-relevant criteria AC-1, AC-2 and AC-4 are shown by tests that failed on the old code (`I1-red.txt`)
- [x] No probe wrote into `../amp`: the tool names only this repository and the work folder
- [x] UNVERIFIED: no escape-hatch claim. **Second half of AC-5: not met by this build**, as the log says

## What Was Not Checked

- Nothing was run: no Gradle, test, device, socket or network. SR-2 to SR-5 are read, not reproduced.
- What a real mail server sends, and any provider's limits.
- The plan and the contract verification were searched and read in part, not judged.

## For the Follow-up Work Item

1. **Hold back by data type, never by message.** "The refused kind" must mean SMS, MMS or calls. If a run went on to a later message of the same type, the watermark would pass the refused one, and the loss would be back: for SMS beyond six hours, for MMS and calls at once.
2. **The run must still end as failed or retried** when one type was refused, and must not say "Successfully backed up". Go on only after a refusal (`NO`, `BAD`), not after an I/O or login error. That needs an exception type of its own at the port, not a test of its text.
3. **Show only the server's free text,** never the exception's message or `getDetailedErrorMessage()`. Remove control characters and line breaks, limit the length (about 200 characters), and leave out the command. Replace the account name if it occurs.
4. **Mark it as the server's words** ("The mail server says: …"), as plain text: no links that can be tapped, no HTML, not as a format string. A server could otherwise write an instruction in the app's name.
5. **If the reason passes through WorkManager's result, shorten it first:** that data is stored on the phone and limited to about 10 KB (GK).
6. **The notification:** a fixed text and the date of the last complete backup for each type, not the newest of all. No server text, folder or account name on the lock screen. The app's own fixed intent, immutable.
7. **Count the day from the last complete success,** kept across restarts. A partly successful run must not reset it. Say so too if notifications are not allowed.
8. **Bound the repeats:** after a refusal of the same message, wait longer (for example one attempt per period, then fewer), and close the connections (SR-5). Keep trying at least daily, so that a full mailbox cures itself.

## For the Owner

The fault is fixed: a message your mail account refuses is no longer reported as saved. The app now stops at that message and keeps trying. Until the follow-up is built it does not tell you when automatic backups have stopped, so start a manual backup now and then: if it ends in "Error", look first whether the mailbox is full. Do not use "Skip" or delete the waiting messages from the phone in that state.

## Phase Completion Report
---
story_id: "BUG-051"
phase: "security-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/BUG-051/review-security.md"
story_status: "in-progress"
current_build_phase: "review"
blockers: 0
warnings: 5
errors: []
notes: "BUG-045's SR-1 is closed. No Critical or High. Medium: a permanent refusal stops backups unseen (decided; follow-up). Low: same-date gap wider than Rule 6 states; MMS lost or emptied before the upload; announced size can be 0; pooled connections not closed. Nine Informational. Second half of AC-5 not met by this build."
---
