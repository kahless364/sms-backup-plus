---
artifact_type: review-security
story_id: "BUG-049"
verdict: "PASS"
agent: "Security Reviewer"
timestamp: "2026-12-26T03:30:37Z"
blockers: 0
warnings: 6
---

# Security Review: BUG-049

## Review Summary

Reviewed the uncommitted change on `4d612040`: the seven production and library files, `ScriptedImapServer.kt`, the new `HungConnectionTest.kt`, the evidence, the tool and the log. The blobs of all nine code files, of the tool and of the plan are those the log names (computed here with `git hash-object`). Nothing was built or run by this review.

**The change does what its texts say, and its texts say where it stops.** A backup whose thread waits for the mail server in a read gives its turn back at a cancel, a server that never ends its answer is cut off, connections are closed at the end of a run, and nothing is recorded that the server has not confirmed. I found no path on which the close, the grace or the limit records an upload the server did not confirm, weakens TLS, or puts a new datum into a log.

**What remains is availability, and silence.** Against the mail server itself, and against someone on the path who can forge TCP segments, a blocked write on an encrypted connection still keeps the turn until the process ends. That is stated. Four things are not stated anywhere I read:

- after this change every automatic backup that is kept waiting ends as a cancellation, and story U-089 as written counts no cancelled attempt, so the owner is never told (S-2);
- a cut can lose an MMS or a call-log entry instead of doubling it, through the same-date gap of Rule 6 (S-3);
- another app can now make copies of one message by cancelling in a loop (S-4);
- an upload that needs longer than Android gives a job is cut at every attempt (S-5).

**Nothing of the cure has run on Android or on an encrypted connection through the app** (S-1). The log says so; the device step is its first trial.

Short names. Under `app/src/main/java/com/zegoggles/smssync/`: `WC` = `service/WorkerCancellation.kt`, `BW` = `service/BackupWorker.kt`, `Turn` = `service/BackupTurn.kt`, `Adapter` = `mail/transport/K9MailTransport.java`, `Port` = `mail/transport/MailTransport.java`, `Builder` = `service/BackupQueryBuilder.java`. Under `k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/`: `Conn` = `ImapConnection.java`, `Store` = `ImapStore.java`, `Folder` = `ImapFolder.java`. `C4` = `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md`, `C7` = `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-007-mail-transport.md`. Line numbers are those of the working tree.

How each statement is known: **read** (in the code, by this review), **traced** (followed call by call), **test** (shown by a test of the app, in the evidence), **probe** (taken from the plan's or a gate's run outside the app, on desktop TLS), **general** (general knowledge, not checked), **reasoned** (my own inference, run by nobody).

## Verdict: PASS

No Critical or High finding. Nothing has to change before the commit. Two Medium and four Low warnings are to be handed over; eight notes.

## Findings

### Blockers

None (no Critical, no High).

### Warnings

| Id | Severity | Place | Finding | Evidence | Hand over to |
|----|----------|-------|---------|----------|--------------|
| S-1 | Medium | `WC:92-110`; `Conn:783-786`; the log, "The Three Lists", list 3 | The base of the cure, that a close from another thread ends a read on the phone's TLS socket, has run nowhere on Android and through no test of the app on an encrypted connection | read (the log, the plan's section 13) | the device step (plan, section 10, steps 5 and 5b) and the item's close |
| S-2 | Medium | `BW:326`, `:541`; `WC:50-59`; story U-089, AC-2 (b), IC-1 and its stated limits; plan, section 12, hand-over to U-089 | An automatic backup that is kept waiting until Android stops it now ends as a cancellation at every attempt. U-089 counts no cancelled or stopped attempt, so its notification never comes | traced; U-089 read | U-089's plan; the bug record of the watchdog |
| S-3 | Low | `Builder:133`, `:148`; `BW:476-485`; `C7`, Rule 7, "Rule 6 stands"; `C4`, Rule 9 | "A later backup uploads it again" is not true of an MMS or a call-log entry that has the date of the one stored before it: after a cut it is never taken again. A cancel is a new way into that older gap | read | BUG-052; the close-out's dated addition in CR-023 |
| S-4 | Low | `app/src/main/AndroidManifest.xml:148-155`; `receiver/BackupBroadcastReceiver.java` (`backupRequested`); `WC:92-110` | Another app that starts backups in a loop now cuts the run in flight each time. Each cut can leave one more copy of the same first message | traced; the rate from the depth check's model | the second-copy record of the close; BUG-035, item 1 |
| S-5 | Low | `WC:108-110`; `BW:384-400` | An upload that needs longer than Android gives a job is cut at each stop and begun again at each start. No progress, the data spent each time, no failure counted | reasoned; general | the second-copy record; U-089 |
| S-6 | Low | `WC:95-97`; `Conn:783-786`; `Store:406-419`; `C4`, limit (1), case (b) | The closing thread and socket that stay after a read behind a full send buffer can be aimed for by the server, and nothing counts or logs them | reasoned from the contracts' own case | the bug record of the watchdog |

**S-1 in detail.**

- *What is shown, and where.* By tests: a read on an unencrypted loopback connection, the real worker, adapter and library (`evidence/I1-red.txt`, `I4-gate.txt`, `M-1.txt`). By probes outside the app: a read, a read inside a record and a handshake on desktop TLS, with the engine kind of Conscrypt's socket. On Android: nothing.
- *Why it matters.* Every connection of the app is encrypted by default. If a close did not end a read on the phone's socket, the item would be cured in its tests and not on the phone.
- *What speaks for it.* The engine kind is the one Android 13 and later make by default (the depth check's reading; not repeated here), and it is the kind that ran.
- *What I would do.* Run step 5b as the depth check words it, and record its outcome in the item before it closes. If no cut is seen in three tries, the item's record says that AC-1 was not seen on Android. If a cut is seen and the run does not end, the item goes back to the developer.
- Classification: defer-justified — it needs a device, and the step is the orchestrator's after the reviews.

**S-2 in detail.**

- *The mechanism.* Android stops an automatic job after about ten minutes (general). The stop cancels the job; after the grace the transport is closed; the `MailException` that follows ends the run as a cancellation (`BW:326`). WorkManager queues the work again. Nothing returns a failure.
- *Who is in that state.* (a) A server, or someone on the path, that keeps a read under way or repeats a go-ahead (limits (7) and (8)), or that answers each command just inside its limit. (b) A write that is blocked (limits (1) and (6)): there the run does not return at all. (c) An honest upload that is too slow (S-5).
- *U-089 as written.* Its AC-2 (b) says that a cancelled or stopped attempt stores nothing and posts nothing, and IC-1 that such an attempt does not pass the one place where the rule is evaluated. Its stated limit 1 covers backups that never start. No limit covers backups that start and are stopped every time.
- *The plan's hand-over* names limits (1), (6) and (9) ("returns no result at all"). The class is wider: every attempt that Android stops while it waits.
- *Compared with before.* Not worse: a hung run told nobody then either. But this item is where the worker's own report changes from "retry" or "failure" to a cancellation, on purpose (ruling 208, SC-5), and U-089 was written before that.
- *What I would do.* In U-089, add a second rule that does not count failures: a started automatic backup, messages waiting, and no complete automatic backup for a day. It needs the time of the first start since the last complete backup, written at the head of `doWork`. If the product owner wants no second rule, state the three cases by name among U-089's limits.
- Classification: defer-justified — the rule of the notification is the product owner's (PO-V, PO-Y) and belongs to U-089.

**S-3 in detail.**

- *Read.* The MMS query asks for `date > ?` with the stored second (`Builder:124-137`), the call-log query for `date > ?` (`Builder:144-152`). After entry A is stored the watermark is A's date. If entry B has the same date and its call throws, no later query returns B. `C7`, Rule 6, states this as "Known gap: the same date", and BUG-051's review (SR-2) showed it to be wider.
- *What is new.* Before this item a cancel never made a call in flight throw: B's upload ended and was recorded. Now a cancel whose grace runs out cuts B. If the cut falls before the text's last byte, B is in neither place.
- *How narrow.* MMS dates are whole seconds, so two MMS of one second are possible; two calls of one millisecond are not likely. The cancel must fall in B's pass, and the pass must last longer than the grace. A cancel between A and B lost B before this item as well.
- *The words.* `C7`, "Rule 6 stands": "A later backup then uploads it again". `C4`, Rule 9: "a later backup uploads it again", and "they are delayed, not lost". Each needs the clause "an MMS or a call-log entry with the date of the one stored before it is not taken again (Rule 6, known gap)".
- An SMS is safe: the look-back finds it (read in `BW:479-485` and Rule 6; the look-back itself was not re-read).
- Classification: defer-justified — the cure is the watermark rule of BUG-052, and the sentences are contract text for the close-out.

**S-4 in detail.**

- *The way in.* The receiver for the backup broadcast is exported without a permission; its guard is the setting for other apps, off by default (`preferences/Preferences.java:177-179`). Each broadcast replaces the running backup of that kind, which cancels it. The entry through the main screen (BUG-035, item 1) does the same for a manual backup and needs no setting.
- *Before.* A replaced run finished the message in flight and recorded it.
- *Now.* 2 s after each cancel the run is cut. When the cut falls between the last byte and the confirmation, the server has the message and the app has recorded nothing. The next run of the loop uploads the same message again. The depth check's model found 32 of 164 cancels in a first message's pass on a mobile-like link to end so; a loop gets that chance at each round.
- *Bounds.* Only the looped kind is cut. The owner's other backups take their turns in order (U-086's review, question 1) and record the message, which ends the copies. Whether the owner's server keeps two copies with one message id is not known (the plan says so).
- *What I would do.* Give the second-copy record this case. Its option (a), a check right before the upload, removes it for a cancel that comes early in a pass. A lower bound between two broadcast starts would remove the loop.
- Classification: defer-justified — the entry points are older and frozen by CNTR-MODERNIZATION-005, and the cure is the second-copy record's.

**S-5 in detail.**

- An automatic run begins with the oldest waiting message at every attempt. If that one message needs more than the job's time, for example a large MMS on a throttled link, each attempt is stopped in its upload, cut 2 s later, and begun again.
- Before this item the stopped run's thread went on, and the upload could end if Android left the process running. How often it does was not looked at.
- A manual backup runs in the foreground and is not stopped, so it is the owner's way out. Nothing tells the owner (S-2).
- The cut of a write that makes progress is reasoned: the close gets the socket between two blocks of the upload. The plan's probes ran a write that was blocked, not one that was slow.
- Classification: defer-justified — it needs a rule for a run that is stopped in an upload, which is the second-copy record's subject.

**S-6 in detail.**

- *"Narrow"* (`C4`, limit (1), case (b); `C7`, known gap 1) is true of chance. A server knows the size the app has announced and decides how many bytes it takes, so it can stop where the send buffer is just full. Reasoned; the plan's sixth probe needed a search in small steps to find that point, which says how exact it must be.
- *How many.* One thread and one socket for each such cancel, as the contracts say. No faster than one for each 120 s, because the read's limit must run out before the turn is free again; from Android's own stops about six an hour. After a plain network fault each ends when the operating system gives the connection up, so few exist at a time.
- *Can they exhaust the process?* Only with a server that holds every one of them open. The descriptor limit is 1,024 on older Android versions and 32,768 on current ones (general, not checked): days to months of one unbroken process. At the limit new sockets fail, the backup ends as failed, and the end of the process clears all of it.
- *Where the turn stays taken* (a blocked write; a TLS whose second close waits) no later run reaches the helper, so two threads at most stay.
- *What I would do.* In the watchdog record: count the closing threads that have not ended, and write one warning when one is older than a minute, so that a bug report shows the state.
- Classification: defer-justified — the contracts state the leak, and the cure is the plain socket under the TLS layer, which the watchdog record already holds.

### Notes

- **N-1. An interrupt of the closing thread would end the app.** `WC:109`: the wait stands outside `closeQuietly`'s `runCatching`. Nobody holds that thread, so nobody interrupts it. The depth check has it (C-1). When the helper is next touched: the wait inside the same `runCatching`.
- **N-2. `closeQuietly` also catches errors** (`WC:114`: `runCatching` takes every `Throwable`). An `OutOfMemoryError` from a close would be logged and passed over. Harmless here.
- **N-3. The limit's clock runs while the process is frozen.** `Conn:842-846` uses the running clock. A run that Android freezes between its last byte and its next read for more than 300 s is cut when it wakes, although the answer has arrived. Nothing is recorded wrongly; a second copy is possible. Reasoned.
- **N-4. Known gap 7 gives the party on the path more than it can do.** "A byte at a time" needs someone who can cut a TCP segment into smaller ones. Someone who only delays or drops whole segments is bound by the 120 s of a read for an answer that fits one segment, which every answer of a backup does. The words are less favourable than the code; no correction is needed. Reasoned.
- **N-5. The plan's risk R5** says a connection has a full send buffer at the end of a run only if the run has failed before. A server that answers at the level of the protocol while it leaves the app's bytes unacknowledged could bring it about after a run that succeeded. Limit (5) does not make R5's claim, so no contract text is wrong. Reasoned, run by nobody.
- **N-6. `bug049.py restore`** checks the saved copies, not the files it overwrites. Run later with the old work folder it would put nine files back to this item's end state. `fix`, `inject` and `tests` refuse on any other state. As BUG-051's note I-8.
- **N-7. `sdlc/.skill-context.json`** is untracked and not part of the item. Leave it out of the commit.
- **N-8. `ScriptedImapServer.kt:31`** holds a made-up account in an address on the loopback interface; unchanged since BUG-051.

## Who Can Still Keep the Turn

Parties. **Server**: the mail server. **Path-D**: someone on the network path who can only delay or drop genuine segments. **Path-T**: someone on the path who can also forge or re-cut TCP segments without touching the encrypted bytes (acknowledgements, window sizes). **Fault**: a plain network fault. **App**: another app on the phone. The contracts do not tell Path-D from Path-T; the difference is "until the operating system gives up" against "until the process ends".

The known gaps 1 to 8 of `C7`, Rule 7, are the limits (1) to (8) of `C4`, Rule 9, with the same numbers. I read both texts; where they differ in a point it is named.

| Limit | Who can cause it | How long, and what ends it | Cost to them | The contract's words against the code |
|-------|------------------|----------------------------|--------------|---------------------------------------|
| (1) a: a write blocked on an encrypted connection, at a cancel | Server; Path-T. Path-D and Fault for a time. Not App (a VPN app is the path) | Server, Path-T: until the process ends. Path-D, Fault: until the operating system gives the connection up (general: a quarter of an hour or more). Needs more unsent bytes than the send buffer takes: a large message, not an SMS | One idle connection that is never read | Accurate (read: `Conn:783-786` closes the TLS socket only; probe) |
| (1) b: a read behind a full send buffer, at a cancel | Server, which can aim for it (S-6); Fault and Path-D by chance | The read ends by its 120 s (read: `Conn:239`). Engine kind: the turn is free then, a thread and a socket stay. Other kinds: the turn stays, or not known | As above | Accurate. "Narrow" holds for chance only (S-6) |
| (2) a connect in flight | Fault; Path-D; a server that does not accept | 30 s for all addresses and tries (read: `Conn:213-224`), up to 2 s more; ends by itself. The flag is asked right after it (`Conn:125`) | None | Accurate |
| (3) a host-name lookup | Fault; Path-D; the resolver | The resolver's own time (general; not read), then the connect | None | Accurate: "no limit of the app's" |
| (4) the adapter's pause | Server only, by answering as a label that is not ready yet | 8 s at most. After a close the next try fails with a text that is not tried again (read: `Adapter:657-669`; `Folder:99-102`) | None | Accurate |
| (5) the close at the end, on the run's own thread | Server, Path-T: only with a full send buffer; Fault after a failed upload | Until the operating system gives up, or the process ends. No cancel ends it (read: `WC:100-104` stands inside `Turn:50-54`) | As (1) | Accurate. See N-5 for the plan's R5 |
| (6) a write that is not taken, without a cancel | As (1) a | As (1) a. Android's stop of an automatic job cancels and frees nothing | As (1) a | Accurate |
| (7) a read under way on an encrypted connection | Server; Path-T. Path-D only where an answer spans several segments | One read for as long as one record can be let through: at 16 KiB and one byte each 120 s about three weeks (arithmetic). A cancel ends it (probe; not on Android): for an automatic run Android's stop after about ten minutes, then again at the next start (S-2); for a manual run in the foreground only "Stop" | A trickle of bytes | Accurate. For Path-D the words say more than it can do (N-4) |
| (8) a go-ahead, or an XOAUTH2 request, that is repeated | Server only on an encrypted connection (read: `Folder:1182-1194`; `Conn:392-407`) | No end without a cancel; then as (7) | The server must take the text each time. **The owner pays too:** the message's bytes go out again at each repeat | Accurate |
| (9) a call outside the mail transport | The token server, Path, Fault: the token call sets no time limit (read: `auth/OAuth2Client.java:216`); only for an account that logs in with XOAUTH2. A provider of the phone that hangs | Until the call returns or the process ends | None | Accurate |
| (10) a manual run in the foreground | Not a cause: it takes Android's stop away | (6) to (8) then last until "Stop" or a replacing start. On Android 15 a foreground service of this type is ended after about six hours (general; handed to U-073 by the depth check) | - | Accurate as far as read; WorkManager's class files were not read again |

**In none of the lists as a state of its own:**

| State | Who | What it does | Where |
|-------|-----|--------------|-------|
| Answers that come just inside every limit | Server; Path-D | The run never fails and crawls: about two to five minutes for each answer, three answers for each message. An automatic run is stopped by Android with one or two messages done; a manual one goes on. Rule 7 says the limit is no total for an operation, which covers it in substance | S-2 |
| A stop by Android at every attempt | Server; Path; a slow link | Each attempt ends as a cancellation; nothing fails; nobody is told | S-2 |
| An upload longer than a job's time | A slow link | Cut and begun again at each attempt | S-5 |
| A loop of replacing starts | App | Keeps no turn; makes copies | S-4 |
| Closing threads that stay | Server | One thread and one socket for each such cancel | S-6 |

I found no further state in which a thread or a socket stays for ever. A close that throws is caught for each connection (`Store:412-417`) and again around the port's call (`WC:114`). The closing thread waits 2 s at most for its latch and ends at once when the work has ended (`WC:108-110`). A connection the library drops without closing leaves the weak set only when it is collected, and the platform then closes its socket (general; the contract names the two paths, and I confirm both by reading: `Store:320-330`, `:332-341`). The library's close writes and does not read (`Conn:646-657`); whether the phone's TLS socket waits for the peer's closing alert was not read (see "What Was Not Examined").

## Assessment by Review Question

### 1. Availability

The table above. In short: against a plain fault the worst case is now the operating system's own limit, and for a read 5 s after a cancel. Against the server and Path-T the turn can still be kept until the process ends, by a write. Against Path-D the worst case is the operating system's limit for a write and Android's stop for a read. For the owner's own mail provider none of the three is a realistic attacker; a fault in a large upload is the realistic case, and it ends by itself.

### 2. Integrity

**Traced: what is recorded.** `BW:476-485`: the folder, the upload, then the watermark and the record, in this order and with no branch between. The upload returns normally only after a tagged `OK` was read (`Folder:1194-1200`). A close and the limit can only throw or let a read end; neither can make an `OK`.

| Where the close or the limit falls | The call | Recorded | On the server | The next backup |
|------------------------------------|----------|----------|---------------|-----------------|
| Before the text's last byte | throws | nothing | nothing (general: an unfinished upload is dropped) | uploads it |
| After the last byte, before the `OK` is read | throws | nothing | perhaps | uploads it again: a second copy |
| After an `OK` that names the new id | returns | yes | yes | does not |
| After an `OK` without an id, in the search (`Folder:1231`, `:1274-1287`) | throws | nothing | yes | a second copy |
| Any throwing row, for an MMS or a call with the date of the one before | throws | nothing | as above | **does not take it again** (S-3) |

- **A stale reply cannot be taken for an answer.** After a close every `open()` fails at its head (`Conn:109`), so no command is sent on an aborted connection. After the limit the connection is closed on the path of every I/O error (`Conn:742-745`, `:683-686`). The limit's exception is thrown before a read, never after bytes were taken (`Conn:816-825`), and the end of the stream passes through unchanged, where the parser throws (`ImapResponseParser.java:321`, `:386`, `:412`, `:427`).
- **A failed run cannot end as a success.** Success is returned only at the end of the loop or with nothing to upload (`BW:428-433`, `:314`). `closingTransport` returns the work's own result or exception (`WC:98-104`).
- **Giving up.** The retry cap ends one work; the next trigger starts above the watermark. A cancelled run meets no cap. Nothing is passed over by either.
- **"Cancelled" where "failed" was meant.** The mapping acts only while the job is cancelled (`WC:52`), and WorkManager applies no result of such a run. A server cannot cancel a job, but it can make Android stop one: S-2.
- **A login error cannot come from a cut.** After an abort the XOAUTH2 login ends with an `IOException` (`Conn:109`, `:712-715`), which its `catch (MessagingException)` does not take (`Conn:410-412`). So a close or the limit never leads to a token refresh or to "auth_failed". Read.
- **A restore** at the limit can end as a success with a smaller count. That is what a silent read of 120 s did before; the contract states it, and the restore's bug record takes it. A restore fetches SMS and calls only (`service/RestoreWorker.kt:234-241`), so no large body is at risk.

### 3. Confidentiality

| Place | Text | Carries |
|-------|------|---------|
| `Conn:790` | "The connection was closed by the app" | a constant |
| `Conn:844` | "No end of the server's answer within … ms" | a constant and the limit |
| `Store:416` | one warning when a socket's close throws | that exception; no content |
| `WC:114` | "closing the mail transport failed" | as above; the transport itself is not written |
| `WC:54`, now reached from `BW:326` and `:541` | the existing warning of a cancelled run, with the exception | what "MailException — retrying" wrote for the same exception before: it can hold the server's own words, the folder's label, a message's date, size and id, and the server's name in a connect error. No text, number or credential: the login command is logged as hidden (`Conn:675-677`) and the XOAUTH2 command is not kept (`Conn:386`) |
| The library at a cut: `Folder:1384`, `Conn:150` | existing lines | the folder's label, a thread's name, an object's default name. No address: `mail/BackupStoreConfig.java` has no `toString` (read) |

- All of it goes to the system log. No caller writes the app's own log file (`utils/AppLog` is only displayed), and no new text reaches WorkManager's stored result.
- **On the wire.** A cut leaves an unfinished record or an unfinished command inside TLS. Neither can be read by a third party, and no credential is sent on a connection that was aborted before its login.
- **In a pool.** An aborted connection cannot be used again: `open()` asks the flag first, and `sendCommand` begins with `open()` (`Conn:696`). A connection made after the close is aborted when it is made (`Store:392-394`). A transport, its store and its pool live for one run.

### 4. TLS and sockets

- **Not touched,** confirmed by the diff of `Conn`: the changes are two imports, the `volatile` on the socket field, three fields, two calls in `open()`, three lines of `setUpStreamsAndParser`, and the new members at `:774-866`. `connectToAddress` (`:199-236`), the STARTTLS path (`:298-336`) and the logins (`:338-503`) have no changed line. The `ssl` package, the manifest and the network configuration are unchanged.
- **A connect that slips through.** Traced, three cases. Made after the store's flag: aborted at once, and `open()` fails before any lookup. Connecting when the flag is set: the check after `connect()` throws, and `open()`'s own `finally` closes the socket before a greeting is read or a credential sent (`Conn:125`, `:148-152`). Past that check: `abort()` reads the socket field, which is `volatile`, and closes it. Each side writes its own field and then reads the other's, so one of the two always sees the other. The depth check forced these races in 23,000 runs on this code; I did not.
- **After STARTTLS** the socket field is replaced without a further check (`Conn:326`). If an abort has closed the plain socket under it, every later byte fails, and no fall back to an unencrypted connection exists. Read only; no probe ran this path.
- **The wrapper** stands between the socket's stream and the buffer (`Conn:248`). It has no buffer of its own, so no byte of before STARTTLS is carried over. It turns nothing into a normal return: see question 2.

### 5. The vendored library

`git status --short` and `git diff --stat HEAD`: `NOTICE`, `Conn`, `Store` and nothing else under `k9mail-vendored`; no untracked file there. No build file, wrapper, version list, manifest, permission or resource changed. `NOTICE` lists the change, and each changed place carries a comment that points to it. `ImapFolder.java` is untouched.

### 6. Evidence, log, tool and tests

- **Personal data: none found.** Searched the item's folder (plan, three gate reports, log, 44 evidence files, the tool) and both test files for e-mail-like tokens, profile and drive paths, this machine's name, the account's name, the committer's names, token forms, and addresses other than loopback. The one path-like hit is a search pattern (`plan.md:2202`). The one e-mail-like hit is N-8.
- **Numbers:** one, of the fictional 555 form (`HungConnectionTest.kt:393`).
- **The tool** imports `glob`, `hashlib`, `os`, `re`, `sys` and the XML reader. It starts no process and uses no network. It writes the named source files, the new test class, and copies in the work folder it is given. Safe to keep; N-6.
- **The tests' server** binds to the loopback address with a port the system chooses (`ScriptedImapServer.kt:27`), is closed in `tearDown` (`HungConnectionTest.kt:93-96`), and runs on daemon threads. The transport is built with `SYSTEM_VALIDATED`; no trust-all manager is set.

### 7. Earlier findings

| Finding | Now |
|---------|-----|
| U-086 S-1 (a hung call holds the turn; Medium) | **Better.** Cured for a read at a cancel and for an answer that never ends, by tests on an unencrypted connection. Open for a write on an encrypted connection and for limits (2) to (10). Its second half, that nobody is told, is unchanged (S-2) |
| U-086 S-2, S-3 (starts by another app) | **Changed:** such a start now cuts the run it replaces (S-4) |
| U-086 S-4, I-1 | Unchanged |
| BUG-051 SR-1 (a refused message stops the backup unseen) | Unchanged. A refused run now closes its connections |
| BUG-051 SR-2 (the same-date gap) | **One more way in** (S-3) |
| BUG-051 SR-3, SR-4 (losses before the upload; a size of 0) | Unchanged; SR-4 is not built here and gets its own record |
| BUG-051 SR-5 (connections left logged in) | **Closed for a backup** (tests `afterABackup_…`, `afterARefusedBackup_…`: "0 of 3 still open"). Open for a restore, by decision |
| BUG-051 I-3 (the server's words in the log) | Unchanged; one more line can carry them (question 3) |
| U-085 S-1 to S-4 | Unchanged. S-4 can lengthen a turn; it is a call outside the transport, limit (9) |

### 8. The owner's remedy, and what the owner is told

**The residual risk is acceptable for this app.** One owner, an own mail account, nothing lost, and the realistic case ends by itself. Not acceptable for long is that an automatic backup can stand still without a word: that is S-2, and it is U-089's to cure.

**For U-089:**

1. A cancelled, a stopped and a hung attempt return no failure. Name the three cases of S-2, or add the rule proposed there.
2. Where the platform gives a stop's reason, a stop for the job's time during a mail call is a failure for the clock; a cancel by the owner or by a replacing start is not. Whether WorkManager 2.9.1 passes that reason on was not read.
3. The notification's fixed text should hold the remedy: open the app and back up; if it shows the waiting state, force-stop the app first.
4. A count of uploaded messages must not take a second copy for a new message (already handed over).

**For the bug record of a watchdog:**

1. A limit for a write that makes no progress, as a read has one.
2. No close on the run's own thread without a limit: the close at the end on the closing thread, with a wait of a few seconds.
3. A count of closing threads that have not ended, and a warning line (S-6).
4. A total for one call in a manual run in the foreground, where no stop by Android arrives.
5. As an option to judge: a run that has waited for its turn longer than a stated time behind a cancelled holder ends the process. That is the owner's remedy done by the app; WorkManager starts the work again. It would also end a restore that runs beside.
6. The repeated go-ahead costs the owner data at each repeat (limit (8)).

### Security Checklist

- [x] No hardcoded credentials or secrets
- [x] Input validation (no new input from outside; the server's reply is read as before)
- [x] Path traversal prevention (no path is built from input)
- [x] Output encoding prevents injection (no command text changed)
- [x] Authentication tokens handled securely (logins untouched; a cut cannot end as a login error)
- [x] Authorization checks (unchanged; S-4 uses an older entry)
- [x] Sensitive data encrypted at rest and in transit (TLS code untouched)
- [x] Error messages do not leak internal details (two constants; the existing chain in one more line)
- [x] Dependencies (none changed; no vulnerability database was consulted)

### Runtime Claims Verified

- [x] `## Runtime Claims` inventory read: five claims, each with a class, a design, a command and raw output; no escape-hatch entry.
- [x] Every declared claim and every security-relevant runtime-behaviour criterion (AC-1 to AC-4) has an embedded probe. Raw output read here: the red run (`I1-red.txt`, eight failures), the end gate (`I4-gate.txt`, the three timed tests passing), `M-1.txt` ("still runs"), and the `RESULT` line of each of the 23 judged runs (the start run has totals only).
- [x] The designs are adequate for the claims as worded. Topology: the real worker, adapter, library and sockets, with a cancel from a second thread; only the server is scripted. Failure mode: a thread that really sits in a socket read; a server that really never ends its answer. Preconditions: stated where they differ from the phone (unencrypted; limits of 1.5 s and 4.5 s; no real WorkManager). Falsifiable: each probe failed on the old code or under a named injection, and both guards were made to fail (M-12; M-14 and M-16).
- [x] Escape-hatch justifications: none to judge.
- [x] Completeness audited against AC-1 to AC-4: no gap. The log reports AC-1 and AC-2 as met in part and claims nothing beyond its probes.
- [x] No probe wrote into the sibling plugin repository: the tool and the commands name this repository and the work folder only; a search of the item's folder for that path finds nothing.
- [x] UNVERIFIED (escape-hatch) claims: None. **Not claimed and not verified:** everything on Android and on TLS through the app (S-1); the grace near its 2 s; the default of 300 s.

The rubric makes a probe reviewable; it does not make a wrong probe impossible. These probes show the mechanism on a desktop Java runtime, and S-1 is what that leaves open.

## What Was Not Examined

- **Nothing was run:** no build, test, device, socket or network. Every test result is the developer's evidence; every probe figure is the plan's or a gate's.
- **Android's TLS sockets** (either kind) were not read. Which kind a version makes, what its close waits for and whether it waits for the peer are the depth check's readings or desktop probes.
- **WorkManager's class files** were not read: the stop of a job, the count of attempts, the foreground, a stop's reason.
- **The plan** was read in its amendments and sections 2, 3, 12 and 13. Sections 4 to 11, 14 and 15 were not; the edits were checked through the diff and the blobs instead. Of the gate reports the depth check was read in full, the other two by their verdicts and headings.
- **The evidence** was read in part (see "Runtime Claims Verified") and otherwise searched by pattern. The tool's edit tables were not compared word for word with the diff; the end blobs are equal.
- **The contracts:** `C4`, Rules 7 and 9 and Error Handling; `C7`, Rules 6 and 7 and Error Handling. Nothing else of them.
- **The test fixtures in other files** (the bench of U-086, the harness) and the restore's worker beyond the kinds it restores.
- **S-4, S-5, S-6, N-3 and N-5 are reasoned,** not reproduced. Android's time for a job and the descriptor limits are general knowledge.
- **What a real mail server does** with a cut upload, or with one message id twice.

## Phase Completion Report
---
story_id: "BUG-049"
phase: "security-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/BUG-049/review-security.md"
story_status: "in-progress"
current_build_phase: "review"
blockers: 0
warnings: 6
errors: []
notes: "Critical 0, High 0, Medium 2, Low 4, eight notes. Medium S-1: nothing of the cure has run on Android or on TLS through the app; the device step 5b is its first trial. Medium S-2: an automatic backup that is kept waiting ends as a cancellation at each stop by Android, and U-089 as written counts no cancelled attempt. Low: a cut can lose an MMS or a call with the date of the one before it (Rule 6's gap; two contract sentences say 'uploads it again'); another app can make copies of one message by replacing starts in a loop; an upload longer than a job's time is cut at each attempt; the closing threads that stay can be aimed for and are not counted. No change needed before the commit."
---
