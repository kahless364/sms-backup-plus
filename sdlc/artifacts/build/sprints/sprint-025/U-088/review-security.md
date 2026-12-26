---
artifact_type: review-security
story_id: "U-088"
verdict: "PASS"
agent: "Security Reviewer"
timestamp: "2026-12-26T12:34:05Z"
blockers: 0
warnings: 6
---

# Security Review: U-088

## Review Summary

Reviewed the uncommitted change on `73bce2b8`: the two new main files, the twelve changed main and vendored files, and the tests of the filter, the screen and the result's data. Read in full: `BackupWorker.kt`, `K9MailTransport.java`, `MainViewModel.kt`, `StatusPreference.java`, `MessageRefusedException.java`, `RefusedBackupException.java`, `NegativeImapResponseException.java`, `ImapResponseParser.java`, and the parts of the library, the preferences, the manifest and the layout that the text or the marks touch.

**The server's text can act as nothing but text.** From the socket to the `TextView` it is used in five places and no other (searched): made at `K9MailTransport.java:219`, noted at `BackupWorker.kt:493`, put into the result at `:544`, read at `MainViewModel.kt:286`, shown at `StatusPreference.java:449-451`. It is never a format string, markup, a link, an intent, a path, a query or a log line.

**With the library as it is, only the bytes 00 to FF can arrive,** one character each. Of these the filter turns every control character, the no-break space and the soft hyphen into a space; 188 printable Latin-1 characters stay. Directional overrides, combining marks and curly quotation marks cannot arrive at all today (run: their UTF-8 bytes come out as a letter and spaces). The filter's handling of the rest of Unicode is for the library that story U-073 brings.

**Nothing of the password or the token reaches a new place.** The account's user name can reach the screen and WorkManager's database where the filter's stated limits bite, and in one way the limits do not name (S-2). The device log holds the whole reply, as it did.

**A server that refuses for ever costs fewer uploads than today, and no retry is without bound.** By choosing what it refuses, a server cannot make the app record a message it did not confirm.

**What remains is six Low findings:** the server can write words that read like the app's own (S-1); three edges of the user name's replacement (S-2); a very long line costs time before the cut (S-3); the filter is a habit of one caller, not a property of the type (S-4); the text is also stored for quiet backups, where nothing shows it (S-5); the filter has run on desktop Java only (S-6). None has to change before the commit.

**Run by this review** (outside the app, in a scratch folder outside the repository; no Gradle, no device, no network):

- The built filter, `MessageRefusedException.java` (blob `cdf28744`), compiled unchanged with the `javac` of JDK 25 against two stand-in classes (the annotation, the base exception), and called from a driver in its package: every one of the 1,114,112 code points, the 255 byte values a reply can hold, 35 hostile texts, 300,000 random texts, and lines of 1, 10 and 40 million characters.
- `javap` on five classes of WorkManager 2.9.1 from the Gradle cache.

Short names. Under `app/src/main/java/com/zegoggles/smssync/`: `Filter` = `mail/transport/MessageRefusedException.java`, `Adapter` = `mail/transport/K9MailTransport.java`, `BW` = `service/BackupWorker.kt`, `VM` = `activity/MainViewModel.kt`, `Row` = `activity/StatusPreference.java`, `Prefs` = `preferences/DataTypePreferences.java`, `Auth` = `preferences/AuthPreferences.java`. Under `k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/`: `Parser` = `ImapResponseParser.java`, `Folder` = `ImapFolder.java`, `Neg` = `NegativeImapResponseException.java`, `Conn` = `ImapConnection.java`. `C4`, `C6`, `C7` = CNTR-MODERNIZATION-004, -006, -007 under `sdlc/artifacts/design/contracts/`. Line numbers are those of the working tree.

How each statement is known: **run** (by this review, as above), **read** (in the code or a class file, by this review), **searched**, **reasoned** (my inference, run by nobody), **general** (general knowledge, not checked), **taken** (from the depth check or the log, named, not repeated).

## Verdict: PASS

No Critical, High or Medium finding. Six Low warnings, each to be handed over; eight notes.

## Findings

### Blockers

None (no Critical, no High).

### Warnings

| Id | Severity | Place | Finding | Evidence | What to do |
|----|----------|-------|---------|----------|------------|
| S-1 | Low | `app/src/main/res/values/strings.xml:73`; `Row:443-452`; `Filter:70-96` | The server's words stand in the middle of the app's sentence, can close the quotation themselves, and are followed by words of the app | run, read | Accept for this story. For the later story on the screen (PO-P) or U-073: the server's words last and on a line of their own |
| S-2 | Low | `Filter:86-89`; `Auth:205`, `:304-306` | Three ways the user name stays, or the text is spoilt, beside the two stated limits | run, read | A bug record (low), or with U-073: trim the name and pass over a blank one; one more stated limit at the close |
| S-3 | Low | `Filter:72-89`; `Parser:415-435` | The filter runs over the whole line before the cut, and the search for the name costs line length times name length | run (desktop) | A bug record (low): a limit for a line's length in the parser |
| S-4 | Low | `Filter:45`; `BW:493`, `:544`; `VM:286` | Nothing but the adapter's one call makes the text filtered; worker and screen pass on whatever the exception holds | read | Hand over to U-073, which writes the adapter anew |
| S-5 | Low | `BW:526-532`; `service/WorkerRetry.kt:36` | The filtered text is stored in WorkManager's database for a failed `INCOMING` or `BROADCAST_INTENT` backup too, where nothing shows it | read | Accept (AC-6 asks for it); U-089 decides whether it needs the text there |
| S-6 | Low | `Filter:87`, `:100`; the tests' runner | The filter has run on desktop Java only. On the phone the two things it rests on are ICU's | read; general | Accept; name it in the QA record; U-073 reads the filter again |

**S-1 in detail.**

- *What the row shows* (`strings.xml:73`): `The mail server refused a message (SMS). The server says: “…”. The next backup tries it again.`
- *Run.* The filter passes an ASCII quotation mark. A reply of 103 characters, a text that closes the quotation, says that the password has expired and names a web address, came out unchanged, and the sentence reads as two statements of the app with the server's in between.
- *What cannot arrive today.* The curly mark the app uses: its three UTF-8 bytes come out as one letter and a space (run). So today the forgery shows a straight mark where the app's is curly.
- *Who can send it.* (1) The mail server, or whoever controls it. (2) Someone on the path of an unencrypted connection: the settings offer "none" (`res/values/arrays.xml:108-122`; `Auth:281-290`); `res/xml/network_security_config.xml` forbids cleartext for HTTP stacks and, as far as I know, not for a plain socket (general). Such a party reads the password and every message already. (3) Perhaps the sender of a message, if an honest server repeats a part of a message in its refusal (a scanner's verdict, a file name). Not known: nobody has seen a real refusal.
- *The worst case.* Up to 200 characters, today Latin-1 only, under the headline "Error" on the app's main screen, in the app's own type. Nothing in it can be tapped or selected (read: `res/layout/status.xml:57-61` has no `autoLink`; test S3 asserts no link and mask 0). It is shown only after the owner's own tap on "Backup", only while the process lives, and to the owner alone. The owner would have to type an address or a number by hand.
- *Why the app's last sentence matters.* "The next backup tries it again." comes after the server's words. What stands between two sentences of the app reads as the app's.
- *What I would do.* Not here: AC-7 (a) fixes the sentence word for word, and `C7` says that the filter "removes what cannot be shown, not what misleads". Later: `The mail server refused a message (SMS). The next backup tries it again. The server says:` and then the text alone on its own line. Everything after "The server says:" is then the server's, whatever it holds.
- — Classification: defer-justified — the sentence is bound by AC-7 (a) and by CNTR-MODERNIZATION-006, so another order is the product owner's decision and belongs to the later story on the screen.

**S-2 in detail.** All run on the built filter; the two stated limits (ruling 223 (4)) were run too and are as stated.

| Case | Name | Text | Shown |
|------|------|------|-------|
| (a) A blank at the name's end, the name last in the text | `user` and a blank | `over quota: user` and a blank | `over quota: user` |
| (a) The same name inside the text | `user` and a blank | `over quota: user`, two blanks, `is full` | `over quota: …is full` |
| (b) A name of one blank | one blank | `Mailbox is full` | `Mailbox…is…full` |
| (c) A name with a control character, or with two blanks | | the same name | never found (the character is a space by then) |
| Stated: another form | an address | its part before the at sign | not found |
| Stated: outside ASCII, sent as UTF-8 | four letters, one with an umlaut | the same | not found; found when the server sends Latin-1 |

- *(a) is the one that can happen.* The stored name is not trimmed (`Auth:205`, `:304-306`, read), and a keyboard adds a blank after a suggested address (general). Whether a server accepts such a login was not tried. If it does, it will write the name without the blank.
- *Where the name then is, and for whom.* On the row: the owner, and whoever sees the screen or a picture of it. In WorkManager's database: the app alone (S-5). The device log has the whole reply in any case, as before.
- *No name is made by the filter.* A control character becomes a space and is not taken out, so two halves never join (run: a name split by a soft hyphen is not found, and no random text of 300,000 still held the name).
- *What I would do.* Trim the name before the search and replace nothing for a blank one. Add (a) to the stated limits of `C7`, "The server's reason", at the close.
- — Classification: defer-justified — it changes what the filter does and needs a test of its own, and the sentence on the limits is contract text for the close-out.

**S-3 in detail.**

- *Read.* `Parser:415-435` reads a line into memory up to its carriage return, whatever its length, as at HEAD. `Filter:72-84` walks all of it, `:87-88` searches all of it for the name, and only `:90` cuts. The order is on purpose (AC-5; injection M-11).
- *Run, on a desktop JDK 25,* with a text of the letter `a` and the worst name for it (letters `a`, then a `b`):

  | Line | No name | Name of 30 | Name of 64 | Name of 254 |
  |------|---------|------------|------------|-------------|
  | 1 million characters | 6 ms | 63 ms | 116 ms | 412 ms |
  | 10 million | 59 ms | 0.7 s | 1.4 s | 5.2 s |
  | 40 million | 0.26 s | 2.7 s | 5.6 s | 16.5 s |

  A phone is slower, and its expression engine is another one (S-6); by how much was not measured.
- *What it means.* The time runs on the worker's thread. A cancel does not end it: the grace and the close of BUG-049 end a call that waits for the network, not one that computes (reasoned). The run keeps its turn until the filter returns.
- *Bounds.* Only the server, or the path of an unencrypted connection, can send such a line. It must send every byte: the app asks for no compression (`mail/BackupStoreConfig.java:21-23`). The line ends when memory does (no large heap is asked for) or 300 s after the app's last write (`ImapStore.java:64`; `Conn:810-846`). So tens of seconds to minutes at most, and it ends.
- *Memory.* The filter holds two to four more copies of the text for a moment. The warning that follows (`BW:495`) builds the stack text with the reply in it twice, as the old warning did. The highest use is therefore about the same as before (reasoned, not measured).
- *What I would do.* A limit for a line in the parser, with an I/O error beyond it. That also answers the depth check's O-3, which is older than this story. Or, without touching the library: the filter stops reading once it has 202 times the name's length of filtered text, which gives the same result (reasoned, run by nobody).
- — Classification: defer-justified — the cure is a change of the vendored parser or a bound that must be shown to change no result, and the unbounded line is older than this story.

**S-4 in detail.**

- *Read.* The constructor is public and takes any string (`Filter:45`). The worker stores what the exception holds (`BW:493`, `:544`); the view model and the row show what the data hold (`VM:286`; `Row:449-451`). The tests' transport doubles hand over unfiltered text and are taken at their word (`app/src/test/java/com/zegoggles/smssync/service/RefusedBackupResultTest.kt:316-322`: 200 euro signs).
- *Today* there is one producer, and it filters (`Adapter:218-219`; searched: no other `new MessageRefusedException` in the main code).
- *Why it is a finding.* U-073 replaces the adapter. An adapter that forgets the one call puts raw text on the screen: line breaks, format characters, the user name, and any length up to about 3,400 characters of three bytes. Beyond that `Data.Builder.build()` refuses (limit 10,240, read in the class file) and the run ends as the general failure, of which nothing is shown (`VM:281-283`).
- *What I would do.* In U-073: the constructor takes the raw text and the name and filters itself, or the worker refuses a text longer than `MAX_SHOWN`.
- — Classification: defer-justified — nothing is wrong today, and the change touches the type, the worker and the doubles of three test classes.

**S-5 in detail.**

- *Read.* `endRefused` gives the same data for every type (`BW:521`). A one-time work that fails keeps its output: `WorkerWrapper.setFailedAndResolve` calls `setOutput` (class file). So `MANUAL`, `INCOMING` and `BROADCAST_INTENT` store the text; only `MANUAL` is ever shown. A periodic work stores none: `resetPeriodicAndResolve` sets the state, resets the attempt count and counts the period, and calls no `setOutput` (class file).
- *How long.* Until the next work of that name replaces it, or until the database is opened a day or more after the work's start: the pruning statement runs at each open (`CleanupCallback`, read; the value of the threshold is general).
- *Where.* `androidx.work.workdb` in the app's no-backup folder (`WorkDatabasePathHelper`, read): private to the app and never copied by Android's backup.
- *What it holds.* At most 200 characters of the server's, with the account's name where S-2 or a stated limit bites. No message text, no address of a correspondent, no folder.
- — Classification: defer-justified — AC-6 asks for the data in the failures of AC-4 (b2) and (c), and story U-089 has yet to say whether it reads the text there.

**S-6 in detail.**

- The tests run under Robolectric, which takes `java.lang.Character` and `java.util.regex` from the desktop Java that runs them (general). The depth check and this review ran JDK 25.
- On the phone both are ICU's (general): the character classes are those of the phone's Unicode version, and the expression engine is ICU's, in which case-insensitive matching is always Unicode's.
- What could differ: the class of single code points between Unicode versions; which letters count as equal without regard to case; the cost of the search (S-3). None of it matters for the 255 values that can arrive today (reasoned).
- The device step cannot show it: no refusal can be made there (AC-12).
- — Classification: defer-justified — it needs a device and a server that refuses, and nothing that can arrive today depends on it.

### Notes

- **N-1. What stays after the filter** (run; JDK 25's tables). Turned into a space: all of Cc (65), Cf (170), Zl, Zp, Zs (17) and every lone surrogate (2,048). Kept, every one: letters of all scripts, right-to-left letters included; combining marks (2,020 non-spacing, 468 spacing, 13 enclosing), variation selectors among them; private-use (137,468) and unassigned (819,533) code points; letters and symbols that show nothing, such as the Hangul fillers and the Braille blank. A right-to-left word between neutral characters can change the order of what is read without any format character. None of this can arrive through today's parser. **For U-073:** read the list again when a library decodes UTF-8.
- **N-2. Another app, with the setting for other apps on** (off by default, `preferences/Preferences.java:177-179`). Each broadcast starts a backup at attempt 0 (`receiver/BackupBroadcastReceiver.java:51-54`). With a known refusal that is one upload for each refused kind, where today's run made one. There is no lower bound between two broadcasts, as before (BUG-049's review, S-4; BUG-035, item 1). The app sends no broadcast (searched), so another app learns nothing of a refusal.
- **N-3. The same second.** A server can refuse the second of two MMS of one second. The app then never offers it again, the mark goes and the next backup succeeds. This is the story's stated limit 2 and `C4`'s limit (7), for BUG-052; the story does not widen it.
- **N-4. A tagged reply that is neither a status reply nor a refusal the app can take.** For a final reply whose first word is no status word, followed by `[ALERT]` and a list in round brackets, `AlertResponse.getAlertText` casts a list to a string (`AlertResponse.java:24`; `ImapList.java:35-37`) inside the new exception's constructor (`Neg:33`). The unchecked exception crosses the port and ends the run as the general failure. HEAD evaluates the same expression at the same place. Reasoned from the parser (`Parser:128-149`), run by nobody. `C7` counts every tagged reply that is not `OK` as a refusal; this one is not.
- **N-5. Until U-089,** nothing but a manual backup tells the owner of a refusal, and the date on the idle row now moves while SMS are held back (working assumption WA-2). U-089 as written counts a refusal, new or known (its AC-2 (a), searched).
- **N-6. A name that holds the ellipsis** can stand in the text again after the replacement (run: name `x…y`, text `xx…yy`). No account has such a name.
- **N-7. `sdlc/.skill-context.json`** is untracked and not part of the story. Leave it out of the commit.
- **N-8. The manifest has `fullBackupContent` and no `dataExtractionRules`** (`app/src/main/AndroidManifest.xml:81-82`; target 35). Which rules Android 12 and later apply to a copy from phone to phone was not read. Older than this story, and the text is in no file a backup takes.

## 1. The Server's Text, from the Socket to the Screen

| Step | Place | What happens to the text |
|------|-------|--------------------------|
| Bytes to characters | `Parser:176-191`, `:415-435` | One character for each byte, up to the carriage return; any length; a line feed and NUL stay in it. Read |
| The refusal's type | `Folder:1198-1201`; `Neg:27-61` | Made in one place (searched). Its constructor is package-private, so the app cannot make one. The text is given only for `NO` or `BAD` with exactly one string after the optional code; else null. Read |
| The adapter | `Adapter:216-219`, `:501-503` | One catch, before the general one, in `appendMessages` only. The name is the one the library logs in with: the app encodes it twice into the URI (`Auth:281-290`), and the decoder decodes it twice (`ImapStoreUriDecoder.java:81-109`). The call cannot throw: the constructor decoded the same URI (`ImapStore.java:89-98`). Read |
| The filter | `Filter:70-96` | Run: see below |
| The exception's own message | `MailException.java` (cause's text) | The whole reply, unfiltered, with the command. It goes to the log and nowhere else: `State.getDetailedErrorMessage` has no caller (searched) |
| The worker | `BW:438-441`, `:492-497`, `:540-546` | Into the attempt's record and the result's data. Not logged: the new log lines (`:495`, `:523`, `:528`, `:531`) name kinds and a count |
| WorkManager | its `Data`, its database | Three strings. With 200 units at most the data stay under 1,000 bytes (`RefusedBackupResultTest.kt:321-322`; 698 at most by the depth check's run, taken) |
| The view model | `VM:280-287` | Reads three keys. The reason is only compared with the constant; the kinds are matched against the enum's names; the general reason, which can hold an exception's text (`BW:172`), is never shown |
| The state | `service/exception/RefusedBackupException.java:19-33` | The message is fixed words; `toString` holds no text. Every other reader gets "Error" (`service/state/State.java:42-54`, `:123-130`) |
| The row | `Row:425-428`, `:443-452`, `:517-519`; `strings.xml:73-74` | `Resources.getString(id, args)`: the resource is the format, the text is argument 2. `setText(String)` on a plain `TextView` |
| The row's saved state | `Row:171-182`, `:534-584` | Would put the details text into a parcel. The row has no key (`res/xml/preferences.xml:4-13`), and a preference without a key is not asked for its state (taken from the depth check) |

**The filter, run.**

| Input | Result |
|-------|--------|
| Each code point between two letters | A space, or kept as it is; nothing else (N-1) |
| The bytes 00 to FF (0D ends the line) | A space: 00 to 1F, 20, 7F to 9F, A0, AD. Kept: 21 to 7E and A1 to FF without AD |
| A right-to-left override, as characters | Gone |
| The same, as the parser reads its UTF-8 | A letter, a space and a sign: harmless |
| Line feeds and a made-up log line | One line; and the filtered text is never logged |
| `100%s %1$d %n %% %2$s %<s {0}` | The same characters; formatted into the row's sentence as an argument they stay so |
| Markup, `tel:`, `intent:`, `content:` and `file:` addresses | The same characters; plain text on the row |
| A name of expression characters (`a.c`, `(a|b)*`, backslash `E$1`) | Taken word for word; so is the replacement |
| The name in another case; long s and the Kelvin sign against `sk` | Replaced: the comparison is Unicode's |
| The name across the limit; just behind it; 250 times | Replaced before the cut; 200 units at most |
| Lone surrogates; 300 combining marks on one letter | A space each; cut at 200, the marks kept |
| 300,000 random texts | None longer than 200; none with a filtered character, a lone surrogate, a space at an end or two spaces; none still holding the name; none changed by a second pass |

**Can the text act as something else?** As a format string: no (read; run with the sentence's own text). As markup or a link: no (read; test S3). As an intent, a path or a query: it is used in no such call (searched: the five places above). As a forged log line: the filtered text is not logged; the unfiltered reply is, with its line feeds, in the warning's cause, as the old warning had it (`BW:495`; before, `BW:340`). As the app's own words: yes, within S-1.

## 2. Where the Text and the Marks Rest

| Place | What | For how long | Who can read it |
|-------|------|--------------|-----------------|
| The process's memory | The attempt's record; the error state; the row's text | Until the next state, or the end of the process | The app |
| WorkManager's database | The filtered text, for a failed `MANUAL`, `INCOMING` or `BROADCAST_INTENT` backup; not for `REGULAR` (S-5) | Until replaced or pruned | The app. No-backup folder |
| The device log | The whole reply, unfiltered, with the `APPEND` command (folder, flags, the message's date and size), at warning level, once for each refusal. As before in kind: the same exception was logged by "MailException — retrying" | As the log lives | The app itself, `adb`, a bug report (general) |
| The settings file | `backup_refused_SMS`, `_MMS`, `_CALLLOG`: three booleans (`Prefs:325-357`, `:391`). No text, no date, no message | Until the kind is gone through, Reset or the removal of the account | The app. Copied by Android's backup: `res/xml/backup_descriptor.xml` leaves out two other files only |
| WorkManager's diagnostics | Ids, class names, states, names and tags; not the output (`DiagnosticsWorkerKt`, class file) | — | A holder of the dump permission (general) |
| A notification | None. The foreground notification's text is fixed (`BW:708-717`) | — | — |
| Another app | Nothing. No broadcast is sent (searched), no component was added, the manifest is unchanged (not among the changed files) | — | — |

New log lines: `BW:495`, `:523`, `:528`, `:531`. They hold the kinds' names, a count and, in the cause of the first, the reply. No message text, no address, no credential.

## 3. Credentials

- **Only a refused `APPEND` takes the new path.** The type is made at `Folder:1199` and nowhere else, and caught at `Adapter:216` and nowhere else (searched). A refused `NOOP`, `SELECT` or search throws the base class (`Parser:119-123`).
- **A refused login is unchanged.** The library turns it into `AuthenticationFailedException` with the reply's text (`Conn:434-436`, `:463-465`, `:484-486`; no line of the file is changed), and the adapter into `RequiresLoginException()` without a cause (`Adapter:214-215`), so the text is dropped before the port, as at HEAD. The login command is logged as hidden (taken from BUG-049's review).
- **The password and the token** are read by `decodeUri` beside the name (`Adapter:502`); only the name is used. Neither is searched for in the text. A server that writes the password into a refusal already has it.
- **The account name:** S-2 and the stated limits.
- No new preference holds anything but a boolean. `credentials.xml` stays out of Android's backup (REQ-MODERNIZATION-004, criterion 4: unchanged).

## 4. The Vendored Change

- Three files and no other (`git status --short`, `git diff --stat HEAD`): `NOTICE`, `Folder` (the throw statement: 3 lines added, 2 removed), `Neg` (public; the nested type).
- **What else behaves otherwise: nothing found.** The message is the same expression, the alert text the same call, what is sent to the server is untouched. The base class is caught in ten places of the library (searched), none around `appendMessages`; a catch of the base class also takes the subtype, and none of the ten can meet it.
- **Public now.** The app could catch the base class and so take every refused command for a refusal; it catches the nested type only. The base class's constructor is public and was so before; the nested type's is package-private, so no code of the app can make a refusal.
- `NOTICE` says what the code does (read against `Neg:27-61` and `Folder:1196-1201`).
- REQ-MODERNIZATION-012: no reference to the library under `service/` or `activity/`, and none in the new exception (searched). `MailTransport.java` changes in its comment only.
- REQ-MODERNIZATION-002: no file of the TLS code, the network configuration or the manifest is among the changed ones.

## 5. Availability

- **A server that refuses for ever.** Read: a quiet backup at attempt 0 whose refused kinds were all marked fails at once (`BW:526-530`); otherwise it asks for a retry under the cap, which ends at attempt 4 (`BW:532`; `WorkerRetry.kt:29-36`). A `MANUAL` backup fails at once (`BW:522-525`). So one upload for each refused kind and trigger, where today's code makes five. The depth check's figures (12 uploads and 36 logins a day at two hours, against 56 and 169) follow from this for the uploads; its count of logins is its own run and was not repeated.
- **A server that alternates.** A mark goes only when the kind was gone through, which needs the server to take the waiting message. A new refusal then needs a new message. So the quick retries come back once for each new message at most: today's rate, not more (reasoned).
- **No retry without bound.** The attempt count rises at each retry and the cap ends the work; a second pass comes once in an attempt (`BW:623`); the loop is finite.
- **The marks as a lever.** A mark decides one thing: five attempts or one for a quiet backup's first attempt. No mark keeps a kind out (`BW:215`, `:316`: the kinds come from the settings alone). A server can write a mark by refusing and remove it by accepting, and gains nothing by either.
- **Bytes.** The whole message goes out at each try. A server that gives the go-ahead and then refuses costs the owner the message's size for each kind and try (taken: the depth check's O-8). Fewer tries than today.
- **Time.** S-3.

## 6. BUG-057's Part

No security bearing found. `BW:435-436` opens the folder, asks once more whether the run is cancelled, and then uploads; the second opening in the seam returns the folder the store has and sends nothing (`Adapter:448-457`, read). The check adds no call on a transport and no state. It narrows the window in which a start by another app, which replaces the running backup, leaves a second copy of a message (BUG-049's review, S-4): a gain.

## 7. Data Integrity, Where a Server's Choice Is the Cause

| What the server does | What the app does | Lost, marked or doubled? |
|----------------------|-------------------|--------------------------|
| Refuses a message | Records nothing for it; passes over the later rows of its kind (`BW:415`, `:438-441`) | No. The watermark of the kind cannot pass it: nothing of the kind is uploaded behind it in that pass, and the next pass begins with it |
| Refuses a late SMS of the look-back | The same; the SMS watermark does not move while SMS are held back | No, unless a restore or a Skip moves the watermark (the story's limit 3) |
| Refuses the second of two MMS or calls of one date | Never offers it again; the mark goes | **Lost, without a sign** (N-3; stated limit 2; BUG-052) |
| Stores a message and answers `NO` | Uploads it again at each try | A copy for each try: the server's own doing |
| Refuses while the run is being cancelled | Notes nothing, writes no mark (`BW:439`) | No |
| Refuses one kind, then breaks the connection or the login | The other failure decides; the mark stays | No |
| Answers `OK` without having taken the text | Records the message (the depth check's O-2, on the library at HEAD too) | Marked though not stored: older, `C7`'s accepted limit "the tag is not compared" |

A server that is the backup's store can drop everything it has confirmed. What matters is the honest server that refuses for a reason: there the one loss is the row in bold, and it is stated.

## Security Checklist

- [x] No hardcoded credentials or secrets (the diff was searched; the tests' account is a made-up one on the loopback address, as before)
- [x] Input validation (the server's text passes one filter; the result's keys are read by exact names)
- [x] Path traversal prevention (no path is built from input)
- [x] Output encoding prevents injection (a format argument, plain text, no link; no command text changed)
- [x] Authentication tokens handled securely (logins untouched; no credential in a new place)
- [x] Authorization checks (no component, permission or entry added)
- [x] Sensitive data encrypted at rest and in transit (TLS code untouched; the stored text is private to the app, not encrypted, and holds no message content)
- [x] Error messages do not leak internal details (the general failure reason is still never shown; the refusal's text is the server's own, filtered: S-1, S-2)
- [x] Dependencies (none changed; no vulnerability database was consulted)

### Runtime Claims Verified

- [x] `## Runtime Claims` inventory read: six claims, each with a class, a design, a command and raw output; no escape-hatch entry.
- [x] Every declared claim and every security-relevant runtime-behaviour criterion has an embedded probe. Raw output read here: `evidence/M-34.txt:178-180`, `evidence/MB-1.txt:121-123`, `evidence/M-28.txt:172-177`, `evidence/I1-red.txt:386`, `evidence/M-15.txt:236`, `evidence/I6-gate.txt:25-28` and `:210`.
- [x] The designs are adequate for the claims as worded. Topology: the real worker in all six; the real adapter, library and sockets in two (K1 and K7; the upload confirmed inside the grace), a transport double in four, each named so. Failure mode: a throw from an upload; a cancel while the folder opens, from a second thread; a cancel during the next kind. Preconditions: stated where they differ from the phone (unencrypted, the test library's WorkManager, a wait of 30 s). Falsifiable: each was seen failing, on the version that does nothing or under a named injection (M-28, M-34, MB-1, M-15, R-49-14, R-49-16).
- [x] One design is serial where its class is a race (W14: the cancel and the refusal on one thread, in a fixed order). It is adequate for its claim, which is about a state and not about an interleaving: the catch asks the job's state first (`BW:439`). A cancel that comes after that question leaves a mark and nothing else, and the run ends as a cancellation at its next check (reasoned).
- [x] Escape-hatch justifications: none to judge.
- [x] Completeness audited against the criteria: AC-1, AC-2 and AC-4 (e) (K1, K7), AC-3, row 7 (W13), a refusal in a cancelled run (W14), AC-4 (a) with AC-7 (a) (S5), BUG-057's AC-1 (C1), BUG-049's grace (R-49-14, R-49-16). AC-5, AC-6 and AC-7 (c) are settled by reading and by tests of a fixed input, and need no entry. No gap.
- [x] No probe wrote into the sibling plugin repository: every probe is a Gradle test run in this repository, with raw logs in a work folder outside it; a search of the story's folder for that repository's path finds nothing, and the tool starts no process and uses no network (searched).
- [x] UNVERIFIED (escape-hatch) claims: None. **Not claimed and not verified:** anything on a device, on TLS, against a real mail server or under the real WorkManager; the log says so.

The rubric makes a probe reviewable; it does not make a wrong probe impossible. These probes show the logic on a desktop Java runtime with a scripted server.

## What Was Not Examined

- **No Gradle, no test of the app, no device, no socket.** Every test result is the developer's evidence. My own runs are the filter on desktop Java and `javap`.
- **The filter on Android's runtime** (S-6), and what a phone needs for the lines of S-3.
- **The library was not run.** N-4, and which replies give the new type, are read; the depth check ran 22 replies on the planned files, which I did not repeat. I did not compare the built library files with the files the depth check ran.
- **The memory figures of S-3** are reasoned. What an `OutOfMemoryError` does to the worker and the process was not read.
- **WorkManager:** five classes by `javap` (`WorkDatabasePathHelper`, `CleanupCallback`, `WorkerWrapper` by its calls, `Data`'s limit, the diagnostics' column names). Not the value of the pruning threshold, not the scheduler's policies, not what `Data.Builder.build()` throws. Room's use of bound parameters is general knowledge.
- **Android:** that a plain socket is not bound by the network security configuration, who can read the device log, the keyboard's blank, a preference without a key, the rules for a copy from phone to phone: general knowledge or taken, not checked.
- **A real mail server:** what it writes when it refuses, in which character set, whether it repeats a part of a message or the account's name, whether it accepts a name with a blank.
- **Read in part:** the plan (sections 3.4 to 3.6, 12, 13, 14); the log (hand-over, summary, the three lists, the runtime claims and what follows them); the contracts (`C7`, Rule 6 from "Throw" to "The server's reason"; `C4`, the bullet on a refused message; `C6`, the two bullets on the error state); the requirements REQ-MODERNIZATION-002, -004 and -012 by their criteria. **Not read:** the plan review, the contract verification, CR-025, the design documents, the other requirements, the evidence files beyond the lines named, the tool beyond a search of what it opens and starts.
- **Tests:** `RefusalTextTest.kt` and `RefusedBackupScreenTest.kt` in full; of `RefusedBackupResultTest.kt` the test of the data and a search; `RefusedKindsTest.kt` and `CancelBeforeUploadTest.kt` not read. The loop's correctness, the tests and the coverage are the code review's.
- **Personal data:** the story's folder and the new and changed test files were searched for e-mail-like tokens, profile paths and the committer's names. The one hit is a search pattern in the plan (`plan.md:4411`). The numbers in the new tests are of the fictional 555 form.
- **S-1 (3), S-3's effect on the turn, the alternating server and N-4 are reasoned,** not reproduced.

## Phase Completion Report
---
story_id: "U-088"
phase: "security-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-088/review-security.md"
story_status: "in-progress"
current_build_phase: "review"
blockers: 0
warnings: 6
errors: []
notes: "Critical 0, High 0, Medium 0, Low 6, eight notes. The server's text is used in five places and acts as nothing but text: a format argument, plain text, no link, never logged after the filter. Run by this review on the built filter (desktop JDK 25): every code point, the 255 byte values a reply can hold, 35 hostile texts, 300,000 random texts, lines of up to 40 million characters. Low: S-1 the server's words stand inside the app's sentence, can close the quotation and are followed by the app's words; S-2 a user name with a blank at its end stays where the text has none, beside the two stated limits; S-3 the filter runs over the whole line before the cut (40 million characters and a name of 254: 16.5 s on a desktop); S-4 only the adapter's one call makes the text filtered; S-5 the text is stored for failed INCOMING and BROADCAST_INTENT backups, where nothing shows it; S-6 the filter has run on desktop Java only. No credential reaches a new place; a refused login is unchanged; fewer uploads than today for a server that refuses for ever, and no retry without bound; a server's choice loses a message only through the stated same-second gap (BUG-052). No change needed before the commit."
---
