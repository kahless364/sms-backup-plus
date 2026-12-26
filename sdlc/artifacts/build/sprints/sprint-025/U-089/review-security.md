---
artifact_type: review-security
story_id: "U-089"
verdict: "PASS"
agent: "Security Reviewer"
timestamp: "2026-12-26T20:27:10Z"
blockers: 0
warnings: 3
---

# Security Review: U-089

## Review Summary

Reviewed the uncommitted change on `b0105ea6`: the new `BackupFailureNotice.kt` and the changes to `BackupWorker.kt`, `DataTypePreferences.java`, `App.java` and `strings.xml`. All were read in full, `strings.xml` in its changed part. The blobs are the ones the log records (computed again).

**Nothing of the server, the account or a message can reach the notification.** Its text is made of three fixed strings, the kinds' names from the app's resources, and stored times. The rule is given the attempt's record, which holds the server's filtered text, but reads only four yes/no values and the kinds gone through from it.

**Another app gains no new way in.** The intent is explicit, immutable, and has no action and no extras. No component, permission or broadcast is added.

**The new code cannot change a backup's result,** except through an `Error` of the virtual machine. It runs after the result is fixed and outside the backup's turn.

**The main thing to know: the notification's absence does not prove that backups work.** A mail server, or in one way somebody on the network path, can keep it from coming (S-2). A copied settings file can do so on a new phone (S-1). Before this story the owner was told nothing at all, so neither makes the app worse.

**Three Low findings. None needs a code change before the commit.** S-3 is about the reasoning in the implementation log.

Short names. Under `app/src/main/java/com/zegoggles/smssync/`: `Notice` = `service/BackupFailureNotice.kt`, `BW` = `service/BackupWorker.kt`, `Prefs` = `preferences/DataTypePreferences.java`, `App` = `App.java`. `C4`, `C5` = CNTR-MODERNIZATION-004 and -005. Line numbers are those of the working tree.

How each statement is known: **read** (by this review, in the code or a class file), **searched**, **reasoned** (my inference, run by nobody), **general** (general knowledge, not checked), **taken** (from the depth check, the log or a bug record, not repeated). **This review ran no code of the app.**

## Verdict: PASS

No Critical, High or Medium finding. Three Low warnings, nine notes.

## Findings

### Blockers

None (no Critical, no High).

### Warnings

| Id | Severity | Place | Finding | Evidence | What to do |
|----|----------|-------|---------|----------|------------|
| S-1 | Low | `Notice:123`; `Prefs:373-374`; `app/src/main/res/xml/backup_descriptor.xml` | A copied note "posted" silences the notification on a new phone, where backups are most likely to fail | read; taken | Accept. Put the second half into limit (8) of `C4`'s bullet at the close; it is already on the plan's list |
| S-2 | Low | `BW:144`; `Notice:90`; `C4`, limit (1) | A mail server, or somebody on the network path, can keep the notification from coming | read; taken; reasoned | Accept. Part of BUG-056 and of the product owner's open question SC-11 |
| S-3 | Low | `implementation-log.md:601-606` | The reason given for not probing "two attempts at once" is a choice of the plan, not something missing | read | Reword the entry before the close; the code review and QA judge the claim |

**S-1 in detail.**

- *Read.* `failed` posts only while `isFailureNotified` is false (`Notice:123`). Both keys of the stretch lie in the default settings file, which Android's backup copies: the descriptor leaves out `credentials.xml` and `pinned_certs.xml` only.
- *What follows.* If the old phone had been told, the copy says "told". On the new phone the login is missing, so every automatic backup fails, and none is reported until one backup has been complete. The depth check ran this: 100 hours of failures with the note in place posted nothing (taken, its C-3).
- *How likely.* The old phone must have been in a told stretch when the copy was made. The same holds for a reinstall that restores the settings (general).
- *In the contract.* Limit (8) names only the other half, a notification that comes at once. The plan's section 11 (D) lists this half for the addition to CR-026.
- *A cure, if one is wanted:* keep the stretch in a file that is not copied. BUG-042 has to be solved for that too, because a direct transfer on Android 12 and later ignores the descriptor (taken).
- — Classification: defer-justified — it needs a new file and backup rules, which AC-10 keeps out of this story, and the contract's words are the close-out's.

**S-2 in detail.** What the worst server or network can do to keep the owner from being told:

| Who | How | Known by | New with this story? |
|-----|-----|----------|----------------------|
| The mail server | It answers `OK` and throws the message away. Every backup is complete | read (`Notice:90`; `BW:610`) | No. It cannot be detected from the phone |
| The mail server | It takes everything once a day. The stretch ends each time | read | The rule is; PO-Y wants it so |
| The mail server, or somebody on the path without any key | It sends the bytes of the TLS handshake one at a time. The 120 s limit counts anew at each read (`RemoteStore.java:21`), so the attempt lasts until Android stops the job. A stopped attempt is cancelled and counts for nothing (`BW:144`) | The trickled read, handshake included: taken from BUG-056, row 6. That Android stops the job: general. The combination: reasoned | The failed backups are not. That the notification misses them is limit (1) of `C4` |

- *Silence alone is not enough for the attacker.* A server that takes the connection and then says nothing makes each attempt fail after 120 s, and that is counted. With the regular schedule "Never" such attempts can be replaced before they give up (the plan's limit C).
- *What the attacker gains:* later backups are missing and the owner is not told. No message, password or token is exposed.
- *What would help:* a rule that counts starts instead of failures (the plan's option, SC-11), or BUG-056's watchdog. The later story on the screen can show how long ago a backup was complete.
- — Classification: defer-justified — the rule is bound decision PO-Y, and the alternative is the product owner's open question.

**S-3 in detail.**

- *Read.* The claim is "two attempts that end at the same moment post once, and no write of the count is lost". The log marks it UNVERIFIED because "the approved plan has no test with two threads, and the developer may add none", and "no narrower probe exists in" the bench.
- *Why it falls short.* The rubric asks for the missing infrastructure and for why no narrower probe is possible. A probe is possible: the depth check ran one outside Gradle, with one post in each of 1,750 rounds and no deadlock (its section 2). It ran the plan's code, whose blobs are those of the build.
- *Why it does not fail this review.* The claim is about AC-1's "once". At worst there is a second notification or a lost note; no secret, permission or other app is involved. It is not a claim of a security-relevant criterion. **Whether it blocks is for the code review and QA, whose rule covers every claim.**
- *What I would do.* Name the depth check's file, section and figures in the entry, and give the reason as what it is: ruling 231 approved a plan without a two-thread test.
- — Classification: defer-justified — it changes the meaning of a statement in the log, which is more than a typo.

### Notes

- **N-1. A locked screen that hides private content** still shows the app's name, its icon and "Automatic backups are failing". Whoever holds the phone learns that its messages are not being backed up. AC-5 (a) asks for exactly this.
- **N-2. The dates can reassure wrongly.** Beside "backups are failing", a kind can show the time of the very attempt that posted (SC-8), or of a backup that contacted nobody (the plan's limit E). Both are with the product owner.
- **N-3. One chance to see it.** An app with notification access can dismiss the notification, and a dismissed one does not come back in the same stretch. The owner grants that access; "once per stretch" is PO-Y.
- **N-4. The app has one channel, called "default".** An owner who mutes the progress notifications by blocking it also blocks this one. The app then writes a log line and shows nothing (WA-1, WA-2).
- **N-5. `autoBackupSwitchedOff` has no `try`** (`Notice:77-82`), and it runs on the main thread, where it can wait for a worker's write to disk. The depth check measured 325 ms at most on a desktop, and only a system server that has ended could make the `cancel` throw (both taken). Accept.
- **N-6. Any app can post a notification that looks like this one** (general). This one asks only to open the app and tap "Backup"; it asks for no password and has no link. Keep it so.
- **N-7. A certificate that no longer matches fails like any connection error** and is reported after a day without its reason (B-4: no reason). A manual backup does not name it either (`C4`, Known gap). Older than this story.
- **N-8. `sdlc/.skill-context.json`** is untracked and not part of the story. Leave it out of the commit.
- **N-9. A slip of this review.** The brief forbids Gradle. I started `./gradlew --version` once by mistake, at about 20:24 UTC. It builds nothing. Checked afterwards: no Gradle process was running, and the newest file under the build folders was from 20:19:03 UTC, before the call. No test or build result comes from it.

## 1. What the Notification Reveals, and to Whom

**Every input, traced (read).**

| Part | Where from | Can somebody else choose it? |
|------|------------|------------------------------|
| Title | `strings.xml:53` | No |
| Kinds' names | `DataType.resId` (`Notice:199`): `sms`, `mms`, `calllog` in the app's resources | No. No translation holds a format character (searched) |
| Which kinds | The three switches (`Prefs:50-58`) | The owner |
| Times | `Prefs:432`, written only at `Notice:88` with the worker's clock | Only through the phone's clock |
| Fixed words | `strings.xml:54-56` | No. The kinds and times go in as an argument, never as a format |
| The notification's time | The worker's clock | As above |

- **Not used:** `attempt.refused` with the server's text, the result's data, an exception's message, the folder, the account (searched in `Notice`: only `failedOtherwise`, `goneThrough`, `successful` and `didBackup` are read).
- **Test N9** looks through every extra of the notification and of its public version for the phone number, the message, the server's words, the folder and the account, and finds none (read; the run is the build's).

| Who | What they get | Known by |
|-----|---------------|----------|
| The owner, phone unlocked | Title, kinds and dates | read |
| A locked screen that hides private content | The title, the icon, and the app's name | The request: read (`Notice:162-165`, `:175-176`); M-19 shows that the test sees a fuller version. What Android then shows: general |
| A locked screen set to show everything | The full text: the owner's setting | general |
| An app with notification access | The full text | general |
| A paired watch or car | The full text; nothing restricts it to the phone (read) | general |
| The notification history, if switched on | Title and text; Android 15 takes them from the full notification, not from the public version | read (`NotificationManagerService`, `NotificationHistoryManager`) |

**What the dates tell:** when this phone last backed up each kind, and so that its owner backs up messages. They name no correspondent, number of messages or place. That is acceptable for each of these receivers.

## 2. The Intent

- **Explicit and immutable:** `Intent(context, MainActivity)`, `FLAG_UPDATE_CURRENT or FLAG_IMMUTABLE`, no action, no extras (`Notice:158-161`). This meets REQ-MODERNIZATION-001, criterion 12. A mutable intent is caught by a test (M-39).
- **Another app cannot alter it.** For an immutable intent Android 15 skips the step that merges a sender's data (read: `PendingIntentRecord`).
- **Another app cannot cancel it.** Cancelling asks for the same app and otherwise throws (read: `PendingIntentController`).
- **An app with notification access can send it.** That opens the main screen, which every app can do already, because the activity is exported (read: the manifest).
- **Request code 0 is shared with the two progress notifications** (`BW:728-731`; `RestoreWorker.kt:693`). All three intents are equal and none has extras, so an update changes nothing. There is no fourth (searched).
- **The main screen reads one extra from its intent,** a list of permissions to ask for (`MainActivity.java:526-532`). This intent carries none. That another app can send that extra is older than this story.
- **A tap on a locked phone** asks for the unlock first (general). A tap while the app is open puts a second main screen on the first, as the progress notification does.

## 3. Can Another App Make It Appear, Suppress It or Clear It?

| Way | What it can do | Judged |
|-----|----------------|--------|
| The backup broadcast | Ignored by default: `third_party_integration` is off (`Preferences.java:177-179`), and the receiver checks the action and that setting. If on, any app can start a backup. A failed one counts for nothing. A complete one ends the stretch (WA-4) | Weak. It is complete only if the server took every waiting message, or if none is waiting. An automatic backup at that moment would have ended the stretch too |
| Many broadcasts in a row | Each replaces the broadcast's own backup only. Turns go in order of arrival, so an automatic backup still gets its turn | reasoned |
| "Nothing to send" (limit E) | An app that may delete messages, which is the default SMS app, can empty the waiting list while the server refuses. The stretch then ends | That app can delete the messages in any case |
| The settings event | Comes from the app's own screens and from a receiver that is not exported | No way in |
| The app's channel, id 3 | Belong to the app | No way in (general) |
| Notification access | Can dismiss it, for the whole stretch | N-3 |
| Making it appear | Needs a day of failing backups, or a permission to set the clock | The text would be true, or early (limit (10)) |

**The worst a malicious app can do** without a special permission is nothing, with the default setting. The worst a mail server can do is S-2.

## 4. What Is Stored and Logged

- **Five keys:** two times of day, one yes/no, and one time for each of the three kinds, all in the default settings file (`Prefs:373-379`). They hold no message, address, folder, account or server text.
- **Who can read the file:** the app alone. Android 15 gives others access only if the file's mode asks for it (read), and the mode of the default settings file is private (general).
- **Android's backup copies them** (S-1). The manifest and the descriptor are unchanged. `credentials.xml` stays left out, as REQ-MODERNIZATION-004, criterion 4, asks; the gap for direct transfers is BUG-042.
- **Reset and the removal of the account** remove all five in the commit that removes the rest (`Prefs:472-489`).
- **Six log lines** (`Notice:67`, `:103`, `:121`, `:126`, `:134`, `:138`): fixed words. Two add an exception of the platform's calls or of the count. No value, date, kind or account is logged.

## 5. "May Not Post"

- **Two questions right before the post** (`Notice:146-148`). The support library passes them on to the system (read in androidx.core 1.9.0). On Android 13 and later the first is "no" without the permission (taken: read by the depth check in Android 15; no test shows it, and the log says so).
- **A `SecurityException`** is caught at the post, any other `RuntimeException` one level up. Both leave the result alone and store no note; M-40 and M-21 show that the tests notice when a catch is missing.
- **No permission is asked for and none is added:** the manifest is unchanged (`git status`), and the only request is the main screen's, as before.
- **No loop.** One attempt posts at most once and never tries again by itself. While posting is not allowed there is one warning for each attempt that gives up after the day.
- **A post that Android drops silently** is noted as posted. That needs a missing channel or a change between question and post. Accepted: limit (8) and the plan's section 3.5.

## 6. Availability and Integrity

- **The result.** It is fixed at `BW:137`; the count returns nothing, and `BW:147` returns the same object.
- **The turn** is given back before the count begins. The count does not touch the network and does not suspend.
- **The watermarks, the marks and the SMS record** are not written by the count. Its two commits at most add one small write to an attempt.
- **Locks.** The notice's lock is always taken before the store's. The other direction would need a caller that holds the store's lock and reaches the switch-off. There is none: the settings event is sent from posted tasks, a permission answer and a receiver, and the one settings listener only enables a row (read, searched). The depth check saw no deadlock with threads (taken).
- **The main thread** can wait for one attempt's writes and calls (N-5). No network call is made under the lock.
- **A wrong or hostile clock.** Forward: the notification can come at once, still once. Back behind the first failure: the day begins again and the note stays. Neither makes it repeat, because only a complete backup, the switch-off or Reset removes the note. A clock set back again and again could put it off for ever; that needs control of the phone's time (reasoned).
- **How often at worst:** once a day, if one backup in between is complete. Beyond that, one more post for each process that ends between post and note (limit (4)).

## 7. Credentials

**Nothing of the password, the token or the account name reaches a new place.** The added lines of the main code read no login setting (searched), and `Notice` is given only the general settings. The TLS code, the login, the vendored library and the filter of the server's text are unchanged (`git status`).

## Security Checklist

- [x] No hardcoded credentials or secrets (the diff was searched; the tests use a made-up account and a fictional number)
- [x] Input validation (no outside input reaches the new code but the clock; a time in the future is repaired)
- [x] Path traversal prevention (no path is built)
- [x] Output encoding prevents injection (fixed strings and dates; arguments, never formats)
- [x] Authentication tokens handled securely (untouched)
- [x] Authorization checks (no component, permission or entry added; the intent is immutable and explicit)
- [x] Sensitive data encrypted at rest and in transit (the new keys are not sensitive; TLS untouched)
- [x] Error messages do not leak internal details (no reason is shown; the log lines are fixed)
- [x] Dependencies (none changed; no vulnerability database was consulted)

### Runtime Claims Verified

- [x] The `## Runtime Claims` inventory was read: five claims, three with a probe and two with a justification.
- [x] The three probes are adequate for their claims as worded, and the raw output says what the log says (read: `evidence/M-9.txt:82-85`, `M-10.txt:78-81`, `M-2.txt:48`, `M-14.txt:50-60`, `M-34.txt:60-63`, `I3-suite.txt:153-154`, `:163`, `:185`). Topology: the real worker, with a transport double and a set clock, both named. Failure mode: a cancel on the attempt's own thread, named as such. Each probe was seen failing under a fault.
- [ ] The justifications. **"A process that ends" is accepted:** it names what is missing (a test cannot end its own process; a device would need a stretch that is a day old, which ruling 196 forbids to write). It does not mention the narrower probe that the depth check made with thrown errors. **"Two attempts at once" is not adequate as worded** (S-3). It belongs to no security-relevant criterion, so it is no FAIL here.
- [x] Completeness, for the security-relevant criteria (AC-4 (c), AC-5, AC-6, IC-3): no gap. They are settled by reading and by tests of a fixed input. For AC-6 the log says that a refused permission was not tested.
- [x] No probe wrote into the sibling plugin repository: every probe is a Gradle test run in this repository, and the story's folder names no path of the other one (searched).
- [x] **UNVERIFIED claims, disclosed:** (1) two attempts that end at the same moment post once and lose no write; (2) a process that ends between the post and the note brings one more post, and one that ends before the switch-off's write keeps the old stretch.

## What Was Not Examined

- **Nothing of the app was run:** no test, no device, no emulator. Every test result is the build's. The runs "taken" from the depth check were not repeated.
- **On no device seen:** the notification, a locked screen, a watch, the history, a tap, a refused permission.
- **Platform class files:** parts of five classes of Android 15 and one of androidx.core 1.9.0. No other Android level, and not the code that draws the locked screen.
- **Read in part:** the plan (sections 3.3 to 3.8, 11, 12 and part of 14); the log (hand-over, files, keys, runtime claims, contract table, "not run"); `C4` (the new bullet in full, the rest by search); `C5` (Error Handling, the rest by search); REQ-MODERNIZATION-001 by search and -004 by its criteria; BUG-042 and BUG-056. **Not read:** CR-026, DES-MODERNIZATION-005, the plan review, the contract verification, REQ-MODERNIZATION-002, the other requirements, the evidence beyond the lines named.
- **Tests:** `BackupFailureNotificationTest.kt`, `FailureNoticeSwitchOffTest.kt` and the bench in full; `BackupFailureCountTest.kt` not read. The rule's correctness, the tests and the coverage are the code review's.
- **The trickled handshake of S-2** was run against the mail library for BUG-049, not with this story's code; its effect on the count is reasoned.
- **Personal data:** the story's folder was searched for e-mail addresses and profile paths, and the folder and the new `BackupFailure*` tests for the committer's name. Nothing was found.

## Phase Completion Report
---
story_id: "U-089"
phase: "security-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-089/review-security.md"
story_status: "in-progress"
current_build_phase: "review"
blockers: 0
warnings: 3
errors: []
notes: "Critical 0, High 0, Medium 0, Low 3, nine notes. No code change needed before the commit. The notification is made of fixed strings, the kinds' names and stored times; no server text, folder, account, message or reason can reach it. The intent is explicit, immutable and without extras. S-1: a copied note 'posted' silences the notification on a new phone (for limit (8) of the contract at the close). S-2: a mail server, or somebody on the network path who trickles the TLS handshake, can keep the notification from coming (limit (1), BUG-056, SC-11); its absence is no proof that backups work. S-3: the log's reason for not probing two attempts at once is a choice of the plan, not missing infrastructure; the code review and QA judge that claim. Two runtime claims stay UNVERIFIED. This review ran nothing of the app; it started './gradlew --version' once by mistake, against the brief, and found no process and no changed build file afterwards."
---
