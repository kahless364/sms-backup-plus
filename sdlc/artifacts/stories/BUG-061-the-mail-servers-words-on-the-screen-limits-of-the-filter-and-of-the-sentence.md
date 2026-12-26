---
type: bug
status: ready
artifact_type: bug
severity: low
priority: medium
complexity: medium
parallel_eligible: true
iteration: 1
requirements: []
design_docs: []
integration_contracts: []
dependencies: []
related_items:
  - U-088
  - U-073
  - U-089
  - BUG-051
  - BUG-058
platforms: []
tags: []
id: BUG-061
title: 'The mail server''s words on the screen: limits of the filter and of the sentence'
domain: build
origin: code-review
updated_at: '2026-12-26T13:06:55.442Z'
---

# BUG-061: The Mail Server's Words on the Screen: Limits of the Filter and of the Sentence

## Description

Since story U-088 a manual backup that fails because the mail server refused a message shows the server's own words on the status row, after one filter (`MessageRefusedException.textToShow`). The security review of story U-088 (`sdlc/artifacts/build/sprints/sprint-025/U-088/review-security.md`, PASS, nothing above Low) found six limits of that filter and of the sentence it stands in, and one older fault beside them. None loses or repeats a message, and none shows anything to anybody but the owner. They are collected here (the orchestrator's ruling 228 (5)).

1. **The server's words can pass for the app's (S-1).** The row reads `The mail server refused a message (SMS). The server says: “…”. The next backup tries it again.` The filter passes a straight quotation mark, so a reply can close the quotation itself, and the app's last sentence follows it. **Run by the review:** a reply of 103 characters that closes the quotation, says that the password has expired and names a web address came out unchanged. Nothing in the row can be tapped or selected; the text is at most 200 characters, today Latin-1 only, and is shown only after the owner's own tap on "Backup".
2. **An account name with a blank at its end is not taken out (S-2).** The stored name is not trimmed (`AuthPreferences.java:205`, `:304-306`, read by the review). **Run by the review on the built filter:** a name `user` with a blank at its end is not found in a text that ends in `user`; a name of one blank replaces every blank. Whether a server accepts a login with such a name was not tried. This stands beside the two stated limits of ruling 223 (4) (a name with characters outside ASCII in a text sent as UTF-8; a name the server writes in another form).
3. **The filter runs over the whole line before the cut (S-3).** The library reads a reply's line whole, whatever its length, as before this story; the filter then walks all of it and searches all of it for the name, and only then cuts to 200. **Run by the review on a desktop JDK 25:** a line of 40 million characters with a worst-case name of 254 characters took 16.5 s; of 10 million, 5.2 s; without a name 0.26 s for 40 million. A phone was not measured. The time runs on the worker's thread and is not ended by a cancel (reasoned); the line ends when memory does or 300 s after the app's last write.
4. **Only the adapter's one call filters (S-4).** `MessageRefusedException`'s constructor takes any string; the worker stores and the screen shows what the exception holds. Today one place constructs it, and it filters (`K9MailTransport.java:218-219`). An adapter written anew (story U-073) that forgets the call would put raw text on the screen.
5. **The filtered text is stored where nothing shows it (S-5).** A failed `INCOMING` or `BROADCAST_INTENT` backup stores the text in WorkManager's database as a `MANUAL` one does (read by the review in the class files of WorkManager 2.9.1: a failed one-time work keeps its output; a periodic work stores none). The database is in the app's no-backup folder. Story U-089 decides whether it reads the text there.
6. **The filter has run on desktop Java only (S-6).** The tests run under Robolectric with the desktop's character tables and expression engine; on a phone both are ICU's. Nothing that can arrive today (one character for each byte, 00 to FF) depends on the difference (reasoned). No refusal can be made on the device.
7. **A tagged reply that is no status reply, with `[ALERT]` and a list in round brackets behind it, would throw an unchecked exception across the port (the review's note N-4).** `AlertResponse.getAlertText` casts a list to a string inside the new exception's constructor. The code before story U-088 evaluates the same expression at the same place. **Reasoned from the parser; run by nobody.** CNTR-MODERNIZATION-007 counts every tagged reply that is not `OK` as a refusal; this one would end the run as the general failure. Of a kind with BUG-058's unchecked exceptions.

## Steps to Reproduce

Not reproduced in the app. Items 1 to 3 were run by the security review on the built filter outside the app (the file compiled unchanged against two stand-in classes); items 4 to 6 are read; item 7 is reasoned. For items 1 to 3 a unit test in `RefusalTextTest` can show each with the scripted server:

1. Item 1: script the final reply `NO ". Your password has expired, see example.test. "`, run a manual backup with one SMS, read the status row's text.
2. Item 2: set the account's name to `user` with a blank at its end, script `NO over quota: user`, read the text the port gives.
3. Item 3: script a final reply of some million characters and measure the time of `appendMessages`.
4. Item 7: script the final reply `TAG FOO [ALERT] (a b)` and see what `appendMessages` throws.

## Expected Behavior

1. What the server said can be told from what the app says, whatever the server writes.
2. The account's name does not reach the screen or WorkManager's database through the server's text, in the forms a stored name can have.
3. The time the filter needs does not grow with the length of a reply's line beyond a stated bound.
4. A `MessageRefusedException` cannot hold unfiltered text.
5. The server's text is stored only where something reads it.
7. Every tagged reply that is not `OK` ends as a refusal or as a `MailException`, never as an unchecked exception across the port.

## Actual Behavior

As the Description says, item by item. Item 6 has no expected behaviour of its own: it says what the tests cannot show.

## Evidence

- `sdlc/artifacts/build/sprints/sprint-025/U-088/review-security.md`: S-1 to S-6 with their runs, N-4, N-1 (what the filter keeps: letters of all scripts, combining marks, private-use and unassigned code points; none can arrive through today's parser).
- `sdlc/artifacts/build/sprints/sprint-025/U-088/expert-depth-check.md`: its runs of the planned filter (area 4) and its observation O-3 (a line is read whole).
- Story U-088, "Implementation Notes", rulings 223 (4) and 228 (5).

## Acceptance Criteria

Not written yet: this record is not placed. A story or a fix states them. The product owner decides item 1 (the order of the sentence is fixed by story U-088's AC-7 (a) and by CNTR-MODERNIZATION-006).

- [ ] AC-1: [to be written when the record is placed]
- [ ] AC-2: [existing behaviour is kept: story U-088's tests pass unchanged, or change by name]

## Impact Analysis

| Layer | Finding |
|---|---|
| Mail port (`mail/transport`) | Items 2, 3, 4: `MessageRefusedException.java` (the filter), `K9MailTransport.java` (the one call) |
| Vendored library | Items 3 and 7: `ImapResponseParser.java` (a line of any length), `AlertResponse.java`, `NegativeImapResponseException.java` |
| Worker | Item 5: `BackupWorker.kt` (`endRefused`, the same data for every type) |
| Screen | Item 1: `strings.xml` (`status_refused_details`), `StatusPreference.java` |
| Contracts | CNTR-MODERNIZATION-007 v5, Rule 6, "The server's reason" (stated limits); CNTR-MODERNIZATION-006, "Errors are state"; CNTR-MODERNIZATION-004 v8, Error Handling |

## Suggested Approach

The security review's, not checked by anybody else:

1. Item 1: the server's words last and on a line of their own (`… The next backup tries it again. The server says:` and then the text alone). With the later story on the screen (PO-P) or story U-073.
2. Item 2: trim the name before the search and replace nothing for a blank one.
3. Item 3: a limit for a line's length in the parser, with an I/O error beyond it; or the filter stops reading once it has enough filtered text.
4. Item 4: the constructor takes the raw text and the name and filters itself, or the worker refuses a text longer than the filter's limit. With story U-073, which writes the adapter anew.
5. Item 5: story U-089 says whether it needs the text for a quiet backup; if not, only a `MANUAL` failure stores it.
6. Item 6: when a device and a server that refuses are at hand; story U-073 reads the filter again when a library decodes UTF-8.
7. Item 7: with BUG-058's unchecked exceptions.

## Affected Code

| File | Current Behavior | Change |
|------|-----------------|--------|
| `app/src/main/java/com/zegoggles/smssync/mail/transport/MessageRefusedException.java` | Filters the whole text, then cuts; searches the name as stored | Items 2, 3, 4 |
| `app/src/main/res/values/strings.xml`, `activity/StatusPreference.java` | The server's words inside the app's sentence | Item 1 |
| `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt` | The same failure data for every backup type | Item 5 |
| `k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/ImapResponseParser.java`, `AlertResponse.java` | A line of any length; a cast in `getAlertText` | Items 3, 7 |

## Existing Behavior to Preserve

- Story U-088's behaviour as CNTR-MODERNIZATION-004 v8, -006 and -007 v5 state it: the kinds held back, the results, the marks, the text's filter in the cases its tests show.
- The confirmed append (BUG-010, BUG-051).

## Verification Steps

To be written with the acceptance criteria.

## Root Cause Analysis

Not done. Items 1, 2, 4 and 5 are choices of story U-088's design, stated or accepted there; items 3 and 7 are older than the story (the parser reads a line whole; the cast in the library).

## Technical Context

- Only the mail server, or somebody on the path of an unencrypted connection (the settings offer "none"), can send the text.
- Today's parser gives one character for each byte, so only 00 to FF arrive; the filter turns 00–1F, 20, 7F–9F, A0 and AD into a space (run by the review).
- The row is a plain `TextView` without links; test `RefusedBackupScreenTest` asserts no link.

## Supporting Documentation

- Story U-088: `sdlc/artifacts/build/sprints/sprint-025/U-088-a-refused-message-holds-back-only-its-own-kind-and-the-owner-is-told.md` (AC-5 to AC-7; "Stated limits"; rulings 223 (4), 228 (5)).
- CNTR-MODERNIZATION-007 v5, Rule 6, "The server's reason"; CNTR-MODERNIZATION-006, "Errors are state".

## Implementation Notes
<!-- Added by agents during build -->

## Review Findings
<!-- Summarized from workspace artifacts -->

## Notes

- Raised on 2026-12-26 at the close of story U-088. Severity low; not placed in a sprint.
- The number BUG-060 is not used: a scaffold call that failed on a field's value took it.
- Not verified by the orchestrator: every item is the security review's; items 1 to 3 run by it outside the app, 4 to 6 read, 7 reasoned.

### Addendum of 2026-12-26 (from the close of story U-089)

**Item 5:** story U-089 does not read the filtered text of a failed quiet backup. The text is still stored with a failed `INCOMING` or `BROADCAST_INTENT` backup, where nothing shows it. The alternative named in this record's approach, that only a `MANUAL` failure stores it, is therefore open to whoever takes the record up.
