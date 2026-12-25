---
artifact_type: review-code
story_id: "BUG-051"
verdict: "PASS"
agent: "Code Reviewer"
timestamp: "2026-12-25T00:50:00Z"
blockers: 0
warnings: 1
---

# Code Review: BUG-051

## Verdict: PASS

The six lines are right and in the right place. No reply case was found in which a refused message still counts as stored, or in which the change newly refuses a stored one, beyond the limits Rule 6 states. No blocker. One Should: an assertion that cannot fail (S-1); no criterion rests on it alone.

| Aspect | Status |
|--------|--------|
| AC-1 to AC-4 | Met, by tests that failed first or guards seen failing under an injection |
| AC-5 | First half met by reading. **Second half not met and not claimed**; log and code agree |
| AC-6, AC-7, IC-1, IC-2 | Met |
| CNTR-MODERNIZATION-007 v3, Rule 6 | Met. The code differs from v3 only where v3 states a limit or a gap, so the note "Code not yet at v3" can go at the close (see C-2) |
| Ruling 193 | Right; the helper should not be renamed here |
| Runtime claims | Two, each with an adequate probe |

**How reviewed.** By reading, in the working tree on `5729b5f0`; no build or test was run. The seven blobs (four changed files, two new tests, the unchanged `BackupWorker.kt`) are the ones the evidence files name. Short names: `Folder`, `Parser`, `Connection` are `ImapFolder.java`, `ImapResponseParser.java`, `ImapConnection.java` in `k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/`; `Adapter` is `K9MailTransport.java`; `BW` is `BackupWorker.kt`; `Test` and `Server` are `RefusedAppendTest.kt` and `ScriptedImapServer.kt`.

## Findings

### Blockers

None.

### Warnings

- **S-1 (Should). "The text is not sent" is asserted by something that cannot fail.** `Test:78` checks `server.received`, but the server fills that list only after a script step that begins with "+" (`Server:113-116`), and this script has none. If the library sent the text after an early refusal, the list would still be empty. The throw, which is what AC-2 asks for, is truly tested (`Test:77`). By reading, `afterARefusal_…` would catch the fault indirectly: the server would take the text for commands, fail at the blank line and close, and the third `APPEND` would not come over connection 1 (`Test:108`). **Do:** after the third upload of `afterARefusal_…`, assert that `server.commands` holds only the IMAP command words the library uses. That proves the text was not sent, and also closes the hole that an unknown command is answered with `OK` (`Server:88-101`). Then drop `Test:78` and the end of that test's name. It can be done with the follow-up work item; until then the log should not count this as tested (C-1). — Classification: defer-justified — a changed assertion has to be run to be trusted

### Observations

- **C-1 (Could). The log's list "Only read, not tested here" (`implementation-log.md:150-162`) is not complete.** **Do:** add (a) that the text is not sent after an early refusal (S-1); (b) the count during the refused run: a retry result carries no count and no test reads the progress, so only the next run's count is shown; (c) `NO [TRYCREATE]`, cured by the retry. — Classification: defer-justified — wording of a record, the orchestrator's at the close
- **C-2 (Could). The close-out condition of CR-021 does not name what the owner chose.** Its second condition allows option (i) or (iii). The decision (Record 88, PO-U) is (i) now, with (iii) **and (v)**, "hold back only its own kind", as a follow-up. The condition's purpose is met, because nothing is passed over and the gap's text stays true until the follow-up is built. **Do:** say so in the closing record. Three texts are now out of date, though not wrong in substance: Rule 6 "The product owner has not decided otherwise", and the log's "deferred to the product owner" (`:177`, `:255`). The follow-up's change record must rewrite the gap. — Classification: defer-justified — contract and records, not code
- **C-3 (Could). BUG-039, item 10, describes one cause wrongly.** It speaks of "nested classes of test files where the pattern does not match them". A nested class carries the outer name, so the pattern does match. The counted ones are **separate top-level classes declared in a test file**, for example `FakeSmsContentProvider` in `RestoreWorkerCheckpointTest.kt` and `HeldRun` in `AutoBackupOffSwitchTest.kt` (read from the JaCoCo XML). **Do:** correct the half-sentence. — Classification: defer-justified — a record outside this change
- **O-1. Each refused attempt leaves a logged-in connection behind.** `closeFolders` puts the open connection back into the pool of a transport that is then dropped (`ImapStore.java:342-348`); nothing closes it. This is older than the fix and happens after a successful run too, but five attempts in a row can leave five idle sessions on the server. **Do:** one line in BUG-049 or the follow-up. — Classification: defer-justified — existing behaviour, effect depends on the server
- **O-2. An announced size of 0.** If `Message.calculateSize()` fails it returns 0 (`Message.java:198-212`), and an `OK` to an empty literal would count as stored. The plan hands this to BUG-049. Rule 6 defines "stored" by the server's `OK`, so it is no deviation. **Do:** keep the hand-over. — Classification: defer-justified — existing library behaviour, already handed over
- **O-3. A lost connection during the id search leaves the folder with a closed connection** (`Folder:1285-1287` does not call `ioExceptionHandler`). A further use of that folder would throw an unchecked `IllegalStateException`. Not reached by the app, because the run ends at the first throw and the next has a new transport. **Do:** remember it in the follow-up, which goes on with other kinds after a refusal and so uses the transport again. — Classification: defer-justified — older than this change and not reachable today
- **O-4. Two weak spots of the test server, no action needed.** An `APPEND` without a readable size, or a line without a space, ends its thread with an uncaught exception; the socket is still closed, so the client gets an I/O error and does not hang. And a pause of 30 s between two client commands would fail a correct run; the slowest test took 2.9 s. — Classification: defer-justified — no realistic failure on correct code

## 1. The Six Lines

- **Place:** behind the loop, before the `APPENDUID` handling (`Folder:1194-1202`). An untagged `NO` therefore decides nothing.
- **Test and exception:** word for word those of `readStatusResponse` (`Parser:119-123`). For a tagged reply element 0 is always a string, the status word (`checkTokenIsString`, `Parser:128-139`). A continuation request holds its text there but has no tag, so it never reaches the test. An empty tagged reply already ends as an `IOException`, so `size() < 1` is only a safeguard.
- **What the message holds:** `command` is folder name, flags, the message's date and its size; `response` is only the server's reply. No message text, phone number or credential from the app. The server's own words are printed as they are, as for every other command.
- **After the throw:** the exception is a `MessagingException`, so `catch (IOException)` does not touch it. Connection and folder stay open, and the next call sends `NOOP` and then `APPEND` on the same connection.

| Reply | Result now | Changed? |
|-------|------------|----------|
| `OK` with `APPENDUID` | stored, no search | no |
| `OK` without it | stored, then the search. A refused or broken search throws, as before; an empty result does not throw | no |
| `NO` or `BAD` after the text | throws | **yes** |
| `NO` or `BAD` instead of the go-ahead | throws; text not sent, nothing left unread | **yes** |
| Untagged lines, `* NO` included | decide nothing | no |
| Connection closed, `BYE` or not | "IO Error", connection and folder closed | no |
| Refusal under another tag | throws | **yes** |
| `OK` under another tag, or instead of the go-ahead | counts as stored (accepted limit) | no |
| Malformed | `IOException`, or an unchecked exception (known gap) | no |

## 2. After the Throw, in the App

- **Adapter (`:208-217`).** The new exception is neither login type and its text can never equal "Unable to get IMAP prefix", so it becomes a plain `MailException` with its cause.
- **Worker.** The throw leaves `BW:475`; watermark and record (`:483`), calendar, count (`:405`) and progress come later and do not run. `BW:323-326` logs one warning and returns `retryOrGiveUp`: retry for attempts 0 to 3, then failure. In the second pass after a renewed login it is a failure at once (`BW:534-537`).
- **Other callers.** `Adapter:202` is the only production call of `ImapFolder.appendMessages`; restore and search do not use it.

## 3. Javadoc, `NOTICE`, AC-6 and AC-7

- **Javadoc:** true and in line with Rule 6. The unit is right: the date header is the phone's own column (`HeaderGenerator.java:67`, `:78`, `:86`), and MMS is multiplied by 1000 where it is read as a date (`MessageGenerator.java:152`, `DataTypePreferences.java:69-70`).
- **`NOTICE`:** agrees with the module's Git history (six commits after the capture), each listed the same way.

| "confirmed" in | True now? |
|----------------|-----------|
| `Adapter:189`, `:192`, `:203`; `MailTransport.java:71` | Yes |
| `BW:344-353`, `:396`, `:439-448`, `:468-490`, `:674` | Yes; untrue for a refusal before the fix |
| `DataTypePreferences.java:175-189` | Yes |
| `RestoreWorker.kt`, `RestoreCheckpointStore.kt`, `RestoreInsertInterceptor.kt` | Another subject: inserts into the phone's SMS store |
| `CalendarAccessorPost40.java:51`, `MailException.java:61`, `SyncEvent.kt:20`, `:58`, `NOTICE:40` | Unrelated uses of the word |

**AC-7:** a new search for `readResponse` gives the places in the plan's section 6 and no other. `fetch` (`Folder:734`) is the one the app uses that is not right; it goes to BUG-036.

## 4. Rule 6, Sentence by Sentence

| Sentence | Code | Shown by |
|----------|------|----------|
| Returns only after every message is stored; only `OK` counts | `Folder:1194-1200` | The seven refusal tests at the port, `untaggedLines…` |
| Highest date, the phone's unit, no clock time | `Adapter:208`, `ConversionResult.java:25-34` | `okWith…` tests; MMS unit only read |
| No message: -1; the caller makes no such call | `ConversionResult.java:13`; `BW:389` | Existing test; caller only read |
| Throws on `NO` and `BAD`, also instead of the go-ahead | `Folder:1197-1200` | Tests; early `BAD` only read |
| Throws if the connection fails or the reply is unreadable | `Folder:1248-1249`, `Parser` | `connectionClosed…`, `malformedReply_…` |
| A refusal is a `MailException`, whatever its text; so is an I/O error | `Adapter:213-217` | `refusalThatNamesALogin_…`, `connectionClosed…` |
| Login refused while connecting | `Adapter:209-212`, `Connection:351-494` | Existing translation tests; early break-off only read |
| Caller acts only after a return, from that date only | `BW:475-483`, `:405` | Four worker tests, M-5; "no other date" only read |
| Earlier calls stand; the count is not carried over | `BW:483`, `:377` | `secondOfThreeSmsRefused_…` |
| Limit: tag not compared | `Folder:1194` | Refusal half tested, `OK` half only read |
| Limit: uploaded twice | `Folder:1231`, `:1275-1287` | `searchRefused…`; lost connection only read |
| Not promised: what the owner sees | none | Only read |
| Gap: malformed reply | `Folder:980`, `BW:160-163` | `malformedReply_…` |
| Gap: refused every time | order of types in `BW` | The next SMS held back: tested; MMS and calls only read |
| Gap: the same date | `DataTypePreferences.java:184-186` | Only read |

**Does the code differ from v3 in any other point? No.**

## 5. The Test Server

- **Set-up and end:** loopback address only, port chosen by the system, so a taken port cannot occur. JUnit runs `tearDown` also after a failed `setUp`, and it closes the listener and every socket. All threads are daemons.
- **Hang:** the server closes a connection silent for 30 s, so a client that waits in vain gets an I/O error and the test fails. The messages are far too small to block a write. Even if every test waited, the class would end after minutes, not hang. `BackupTurn` has no time limit, so a turn left taken by *another* class would block these tests like every other user of `LateSmsHarness`; this class always gives it back.
- **Thread safety:** the lists are `CopyOnWriteArrayList`, written before the answer is sent and read after the client has it.
- **Line ends:** lines end in CRLF, and the literal is read as the announced size plus the closing CRLF.
- **Unknown commands get `OK`:** see S-1.

## 6. The 15 Tests

- **Red run:** each of the nine is red for the defect. Seven say "no exception was thrown"; the two with the worker report success with the refused message missing on the server. None is a set-up error.
- **Guards:** the six document unchanged behaviour. `searchRefused…` asserts the second upload itself (`[0, 0]` on the server), not only the throw. `malformedReply_…` pins "failure" instead of "retry", so whoever closes that gap must change it.
- **Worker tests:** `refusedSms_…` and `secondOfThreeSmsRefused_…` go through `BackupWorker.doWork` with `LateSmsHarness`. They assert result, watermark, look-back record and the server's content, and that the next backup takes the refused message. Backups run one after the other, never inside a callback, as U-086 requires. No state is left for other classes.

**Faults that all 1073 tests would pass:** an `OK` under a foreign tag taken for this one (stated); a lost alert text (`getAlertText`, used by nobody in the app); the wrong treatment of an early `BAD` alone; a wrong count in the progress of a refused run. None weakens a criterion.

**Injections M-1 to M-9:** each is a fault an edit could make. The failing sets and texts are what the code implies, and each file shows the injected blob and the restored ones.

## 7. Ruling 193

**The explanation is true.** `jacocoClassRootPaths.asm` holds the compiled test classes, `ScriptedImapServer` and its two nested classes among them, and only the name pattern keeps test classes out (`app/build.gradle:223-251`, `:324-342`). The 18 files add up to 837 lines.

**Nothing in this change is hidden by it.** Production coverage of the package rose from 241 to 244 of 287. The three new lines are, by derivation, `Adapter:158`, `:168` and `:169`: the normal return of `checkSettings`. Every older test of that method makes it throw, and the worker tests are the first to let it succeed on the real adapter. (The report of the start was not kept line by line, so this is derived from the end report and the tests.) The floor is 70 %; the package passes with the helper (88.0 %) and without it (85.0 %).

**I would not have asked for a rename.** It would hide one of 18 cases behind a name and leave the cause. The filter is the right place, as BUG-039 says.

## 8. The Implementation Log

It says what the evidence shows. The totals, the times in its table, the injections and the coverage figures were compared with the evidence files and agree. The stop at D9, the ruling and the plan's error are told plainly. AC-5's second half is worded as not met. The deviations are disclosed; none matters. Only C-1 and the dated wording in C-2 are open.

**Runtime claims:** both probes use the real library over a real socket, say what they do not cover, and were seen failing (M-3; the red run, M-1, M-4, M-6, M-9). No runtime criterion lacks an entry or a test. No escape hatch was used, and no probe wrote outside the repository's build. UNVERIFIED claims: none.

## Phase Completion Report
---
story_id: "BUG-051"
phase: "code-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/BUG-051/review-code.md"
story_status: "in-progress"
current_build_phase: "security-review"
blockers: 0
warnings: 1
errors: []
notes: "0 Blocker, 1 Should (S-1), 3 Could (C-1 to C-3), 4 Observations (O-1 to O-4). Nothing has to change before the commit. The note of open code in CNTR-MODERNIZATION-007 can be removed at the close."
---
