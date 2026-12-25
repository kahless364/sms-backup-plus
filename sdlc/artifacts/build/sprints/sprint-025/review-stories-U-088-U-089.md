---
artifact_type: review
reviewed: [U-088, U-089]
verdict: PASS
agent: "Requirements Reviewer (separate from the author)"
timestamp: "2026-12-24"
---

# Review of the Draft Stories U-088 and U-089

| Story | Verdict | Blocker | Should | Could | Observation |
|-------|---------|---------|--------|-------|-------------|
| U-088 | **PASS** | 0 | 6 | 8 | 3 |
| U-089 | **PASS** | 0 | 9 | 5 | 2 |

PASS means: no Blocker; the Shoulds are for the author, before the plan is written. The verdict rule used is the one of the review order, not a percentage score.

Read at `001f63c5`. Nothing was built, run or tried on a device. "CNTR-004" to "CNTR-007" are CNTR-MODERNIZATION-004 to -007. Paths without a prefix are under `app/src/main/java/com/zegoggles/smssync/`.

## In short

- **Nothing is skipped.** U-088 stops the refused kind at the refused message, never ends such a run as a success, and lets only a refused `APPEND` go on. I found no path in the criteria by which the run would go on to a later message of the same kind.
- **U-089's eleven cases follow from PO-Y and do not contradict one another.** One criterion does contradict another: AC-1 stores a failure also while auto backup is off, and AC-3 (c) promises that the count then starts afresh (S-1).
- **Both stories tell a date or clear a mark too early when a limit per backup is set** and a kind was never reached (U-088 S-3, U-089 S-2).
- **The device step of U-089 should not take a permission away.** The owner's allowance names app settings, not permissions, and an app setting does the same job (S-4).

## U-088: findings

### Should

**S-1. AC-4 (c), "The orchestrator's working assumptions": a narrowing of PO-X is not shown to the owner as one.** PO-X says "Automatic backups keep their quiet retries". AC-4 (c) takes them away for a refusal that is already known. Ruling 195 decided this, but neither the list of assumptions nor "Where the sources differ" says that it narrows the owner's words. Proposed row:

> WA-4 | An automatic backup that meets only refusals it already knew does not retry within minutes; it tries again at its next trigger or period (ruling 195, SC-2). This narrows PO-X's "automatic backups keep their quiet retries" | Row (c) of AC-4 goes; the marks (AC-4 (d), (g)) and M-7 to M-9 and M-19 go with it

**S-2. AC-4 (h) and AC-3, row 5, for a `MANUAL` run: the reason can be lost, and the owner is not told.** If a message is refused and the connection then fails at another kind, a manual backup retries for about seven and a half minutes and can end in "Error" without the reason, although a refusal was met. That is a sensible default, but PO-X does not say it. Add to "What the owner will see", and as an assumption:

> If the connection also fails during the same backup, the app retries as it does today, and the screen may then say only "Error", without the server's reason.

**S-3. AC-4 (d) and IC-5: "goes through everything it has of that kind" is unclear when the kind was not queried.** With a limit per backup, `BulkFetcher.fetch` stops when the limit is used up (`service/BulkFetcher.java:29-33`), so a later kind has no cursor at all. A builder can read that as "has nothing" and clear its mark. U-089 needs the same knowledge (its S-2). Proposed text for AC-4 (d):

> … It is removed when an attempt queried that kind and went through every row the query returned without a refusal (also if it returned none). A kind that was not queried, because the limit per backup was used up before it, or not reached, because the attempt ended earlier, keeps its mark.

And in IC-5, after "which kinds were refused": "which kinds were queried and gone through to their end,". U-089's start condition 2 names the same.

**S-4. AC-9: faults with the worst effect have no injection, and some new tests cannot meet "fails under at least one".** Nothing in the table touches AC-4 (d) "removed", AC-4 (f), AC-3 rows 5 to 7, or the choice of the text in AC-6. Add:

| Id | Injection | Must fail at least |
|----|-----------|--------------------|
| M-20 | a mark is never removed | AC-4 (d), (e) |
| M-21 | after a refusal, a later connection or login error is reported as a refusal | AC-3, rows 5 and 6; AC-4 (h) |
| M-22 | after a refusal, a connection error at another kind lets the run go on | AC-3, row 5 |
| M-23 | a refusal in the second pass still gives `auth_error_after_refresh` | AC-4 (f) |
| M-24 | the text of the last refused kind is passed on | AC-6 |
| M-25 | Reset does not remove the marks | AC-4 (d) |

Guards that no fault of this story can break (AC-7 (d)) need either an injection or an exception in AC-9's sentence.

**S-5. "For the change record": sentences are missing.**

| Clause | Why | Proposed |
|--------|-----|----------|
| CNTR-007, Rule 6, "Known gap: the same date" (`:408-411`) | C-4 says it "stays". The security review (SR-2) asks that this follow-up's change record correct it: it names only a call that throws, and the gap also arises when the limit falls between two entries, or when an entry appears later | "An MMS or call-log entry is not taken once the watermark stands at its date: after a throw between two entries of one date, when the limit per backup falls between them, or when it becomes visible later (BUG-052)." |
| CNTR-007, example "Backup write path" (`:436-450`) | It shows every `MailException` ending the loop | Add the catch of a refusal inside the loop, or one line that says the example leaves it out |
| CNTR-004, Error Handling (`:350`) | "A failed `doWork()` returns `Result.retry()`" stays beside C-5's new bullet, which says the opposite for a refused `MANUAL` run and for a known refusal | Add to the sentence: "(for a refusal by the mail server see the next bullet)" |
| CNTR-004, cancellation (`:354`) | "An exception that is caught by its own type before that (`MailException` …) keeps its mapping": a refusal no longer ends the run where it is caught | Add: "A refusal is noted and the run goes on to its next cancellation check." |
| Version lines and changelogs of CNTR-004, -006 and -007 | C-1 names the number for -007 only | Name the next version of CNTR-004; say whether -006 stays v1, as CR-020 did |

**S-6. "What the owner will see": two things the owner should read are only in "Stated limits".** Add below the table:

> - If you set a limit per backup, a refused message can still hold back the other kinds, because the waiting messages use up the limit.
> - An MMS that is refused and has the same second as the MMS before it is not tried again and is missing from the backup without a sign, until BUG-052 is fixed.

The sentence "A refused message is tried again by every backup until the server takes it" is not true for the second case; add "(one exception below)".

### Could

- **C-1. AC-2, "the watermark stands at its last stored message":** wrong for a late SMS of the look-back, whose upload leaves the watermark where it is (`preferences/DataTypePreferences.java:189`). Say: "the watermark is what an ordinary upload of its stored messages leaves".
- **C-2. AC-5, table:** two inputs are missing. A tagged reply with another status word counts as a refusal by the story's definition, but the parser splits it into tokens (`ImapResponseParser.java:138-149`): say "none". An empty account name must replace nothing; a plain text replacement of an empty string would put "…" between all characters.
- **C-3. AC-1:** say the type. Proposed: "run as `MANUAL` and, for (a), also as `REGULAR`". M-16 already speaks of "AC-1, run as `MANUAL`".
- **C-4. Front matter:** `design_docs` is empty although C-8 changes DES-MODERNIZATION-009 and DES-MODERNIZATION-005. Name both, as the author recommends. Requirement and contracts are right.
- **C-5. "Neighbouring records", BUG-053:** it says why the record is left, not what the owner risks. Add: "Until then an MMS whose addresses cannot be read is missing from the backup, and an attachment that cannot be opened is uploaded empty, both without a sign."
- **C-6. WA-3:** "not yet seen by the orchestrator" is out of date. Record 90 lists it among the assumptions taken.
- **C-7. AC-4 (d), change of the account without "remove":** if the owner only changes the server or user name, the marks stay. Harmless (every backup still tries every kind; only the quick retries of the first refusal are missing). Add it to limit 7.
- **C-8. "Tests that change on purpose":** the harness sets `MANUAL` at `LateVisibleSmsFixtures.kt:445`, not `:444`.

### Observations

- **O-1. The vendored change is sound and the smallest I can see.** The class is package-private and also thrown for every other refused command (`ImapResponseParser.java:119-123`). A public subclass thrown only at `ImapFolder.java:1198` cannot come from the search after an `OK` (`:1275`), from `SELECT` or from `NOOP`. IC-2 and P-1 are clear about it.
- **O-2. A mark cannot get a kind stuck,** given AC-4 (g) and the text of S-3. A mark left too long costs quick retries, never an upload.
- **O-3. Size.** Large but coherent. If it has to be cut, the line is between AC-1 to AC-6 with AC-8 (port and worker) and AC-7 (screen). I would not cut it: Verification step 3 already builds it in these two parts.

## U-089: findings

### Should

**S-1. AC-1 (first bullet) against AC-3 (c): a failure is stored also while auto backup is off.** A backup that is running when auto backup is switched off finishes (CNTR-004, Rule 4b). If it then fails, AC-1 stores failing since *after* AC-3 (c) has forgotten it. When auto backup is switched on a week later, the first failure finds a stretch that is a week old and notifies at once. AC-3 (c) promises "the count starts at the next failure". Proposed first bullet:

> **Failing since** is stored when an attempt of an automatic backup returns `Result.retry()` or `Result.failure()`, **auto backup is on at that moment**, and no such time is stored.

Add case (l): "`REGULAR` runs; auto backup is switched off and the event is handled; the run fails; auto backup is switched on seven days later and an attempt gives up: nothing; failing since is the time of that attempt." Add the injection "the setting is not read when a failure is stored".

**S-2. AC-4 (b): a kind that was never reached gets the date of a "complete backup".** With a limit per backup, refused SMS can use up the limit, so MMS are not even queried. The attempt then "gave up only because of refusals", MMS "were not refused", and the notification says that MMS were completely backed up today, although they are held back. This is the state the notification is there to show. Proposed:

> … if it gave up **only** because of refusals, for those kinds that it queried and went through to their end without a refusal.

It needs U-088, S-3, and an entry in start condition 2. Limit 4 covers only an attempt that ended as complete.

**S-3. No enabled kind.** With SMS, MMS and call log all switched off and auto backup on, every automatic backup throws "No backup types enabled" and gives up after its retries (`service/BackupWorker.kt:556-560`, `:156-159`). By AC-2 (a) that counts; the text of AC-4 (a) then names no kind and reads "Last complete backup: ." Proposed for AC-4 (a): "If no kind is enabled, the first sentence is left out." Add the case to its tests.

**S-4. AC-11 and P-6: taking the SMS permission away is not covered by what the owner has allowed.** For `Pixel_9_Pro` the owner allowed a restore, the role hand-over, "toggling an app setting and putting it back" and backups to the other folders; system settings stay the owner's (decision appendix, Record 20, item PO-G; Record 14, row 4). A run-time permission is granted by the owner in Android's own dialog and is neither. P-6 also only says "give it back afterwards", without a check.

There is a way with an app setting only, **by reading, not tried:** set the server address in the app's settings to a name that does not exist, with one unsent test SMS on the device. `checkSettings` then fails with "Unable to connect" (`ImapStore.java:306-315`), which is an ordinary connection error: four retries, then the backup gives up after about seven and a half minutes. No password is touched, and no login leaves the device. Afterwards the address is put back and a manual backup must end in "Done". Proposed P-6:

> Make the backup give up by a server address that does not exist, set in the app's settings and put back afterwards (the old value is written down first and compared at the end). No permission is taken away and no system setting is changed. If that does not work, the step is "not run".

Setting the stored time from outside the app is not a toggle of a setting either. It changes one value of the app's own data; the orchestrator must say whether it is allowed (below), and the plan must read the value back and remove it at the end.

**S-5. AC-3 (a): that a manual backup ends a stretch is an interpretation and is not listed as one.** PO-Y speaks of "the first failed automatic backup since the last complete one". The story reads "the last complete one" as any type. That is sensible: after a complete manual backup nothing is missing. But an owner who taps "Backup" every day would never learn that the automatic ones fail. Proposed row:

> WA-5 | A complete backup of any type ends the stretch, a manual one too: then everything is backed up. If you back up by hand every day, you are not told that automatic backups fail | AC-3 (a): only `INCOMING` and `REGULAR` end a stretch

**S-6. "What the owner will see" leaves out what the owner will not see.** Silence can be read as "all is well". Add:

> - **What it does not tell you:** why the backups fail. Tap "Backup" in the app to see the reason, if the mail server gives one.
> - **Backups that never start are not reported,** for example when the phone has had no network, or no Wi-Fi with "Require Wifi" on.
> - **If you restart the phone or swipe the notification away,** it does not come back for the same failures.
> - **With a schedule of 24 hours** it can take up to about two days.

**S-7. AC-8: with the table as it stands, "every new test fails under at least one" cannot be met.** No injection touches AC-1 (k), AC-2 (b) for `BROADCAST_INTENT`, a Skip and a restore, AC-3 (d), the text of AC-4 (a), AC-5 (b) and (c), or AC-7. Add at least:

| Id | Injection | Must fail at least |
|----|-----------|--------------------|
| M-22 | "automatic" is tested with `BackupType.isBackground()` (also true for `BROADCAST_INTENT`; CNTR-004, Rule 4b warns of it) | AC-2 (b) |
| M-23 | each type has a stretch of its own | AC-1 (k) |
| M-24 | Reset does not forget | AC-3 (d) |
| M-25 | a disabled kind is named | AC-4 (a) |
| M-26 | the notification uses id 1 | AC-5 (c) |
| M-27 | the notification does not go away when tapped | AC-5 (b) |
| M-28 | the setting is not read when a failure is stored | AC-1 (l), S-1 above |

For pure guards (AC-7, the restore) allow an exception, named in the plan with a reason.

**S-8. Front matter:** `integration_contracts` lacks CNTR-MODERNIZATION-005, although C-4 changes it, IC-5 checks it and "Integration Contract References" names it. Move it there from `related_items`. Put DES-MODERNIZATION-005 into `design_docs` (C-5). `requirements: []` is right.

**S-9. SC-1 to SC-3 are open, so a planner still has to ask.** They need rulings, and the criteria must follow. My advice: SC-1 (a). SC-2 (b), with AC-6 naming it: "or the channel of AC-5 (c) is blocked"; otherwise "posted" is stored for a notification nobody saw, and limit 7 falls away. SC-3 (a), which is the same question as WA-4: keep one of the two.

### Could

- **C-1. The clock set forward.** Case (j) covers a clock set back. If the clock was wrong at the first failure (for example years in the past) or is set forward, the notification can come at once. Accept it as a limit. Say for (j) that a note "posted" stays.
- **C-2. A stretch from before the update.** Not stated. Add to limit 9: "Failures before the update are not counted; the first failure after it starts the clock."
- **C-3. F-10 and limit 2 speak of SMS only.** A failed MMS or call-log query also gives an empty result and a success (`service/BackupItemsFetcher.java:325-334`). Say "SMS, MMS or calls". BUG-053 belongs in the limits as well: such an MMS is passed over and the backup counts as complete.
- **C-4. Limit 6** could be closed: AC-3 (d) forgets the stretch and leaves the notification standing. Either remove it in the same place or say in the owner's section that only the switch-off removes it.
- **C-5. B-4** says that only point 7's counting rule is replaced. Point 7 also asks to "say so too if notifications are not allowed"; that is left to the PO-P story (WA-2). Say so in B-4.

### Observations

- **O-1. AC-6 is testable and sensible.** The stretch stays open, "posted" is not stored, and the first attempt that gives up after the owner has allowed notifications posts it.
- **O-2. Size.** Right as it is. No further split.

## The questions of the review order

### 1. Faithfulness

| Decision | Result |
|----------|--------|
| PO-U | Met. Holding back is by kind (AC-1, B-4, M-2); never a success (AC-4, M-3) |
| PO-X | Met for a run in which only refusals happened. The meaning of "at once" (other kinds first) is stated and visible in the owner's table, and I find it acceptable: stopping at the refused SMS would hold back MMS and calls again. Two edges to show: S-1, S-2 |
| PO-V, PO-Y | Met. Cases (a) to (k) follow. Missing: auto backup off during a run (S-1) |
| PO-W | Met |
| WA-3 of U-088 (broadcast) | Reasonable, and marked (C-6) |

### 2. The security review's points

The review has eight points, not seven.

| Point | Where |
|-------|-------|
| 1 by kind, never by message | U-088 AC-1, AC-2 |
| 2 never a success; a type of its own | U-088 AC-3 to AC-5 |
| 3 only the free text, cleaned and shortened | U-088 AC-5 |
| 4 marked as the server's words, plain text | U-088 AC-7 |
| 5 shortened before WorkManager's result | U-088 AC-6 |
| 6 the notification's content | U-089 AC-4, AC-5; the date can be wrong (S-2) |
| 7 the day's count; say so if not allowed | U-089 AC-1; replaced by PO-Y; the second half deferred (C-5) |
| 8 fewer repeats, connections, at least daily | U-088 AC-4 (c); connections: BUG-049, whose record holds the note (`:143`) |

Code review S-1 is U-088 AC-8. Code review O-3 is met by AC-3's last paragraph: after a refusal the refused kind's folder is not used again, and after any other error the transport is not used at all.

### 3. The two stories against each other

U-088's AC-4, AC-6 and IC-5 and U-089's start condition 2 say the same, with the stop rule on U-089's side. Both need the addition of S-3 / S-2. Each kind has its own watermark (`mail/DataType.java:16-18`), so "other kinds are not uploaded again" is true. The assumed states of U-085 and BUG-049 are marked to be read again at the start commit.

### 4. Facts checked at `001f63c5`

| # | Claim | Result |
|---|-------|--------|
| 1 | Order SMS, MMS, call log | True: `mail/DataType.java:16-18`, `service/BulkFetcher.java:25` |
| 2 | Retries after 30, 60, 120, 240 s, then failure | True: `service/WorkerRetry.kt:24-32` |
| 3 | `NegativeImapResponseException` is not visible outside its package and is thrown elsewhere | True: `NegativeImapResponseException.java:5`, `ImapResponseParser.java:119-123` |
| 4 | The channel exists | True: `App.java:94`, `:245-247`, `:349-355`; name "default", normal importance |
| 5 | The setting "Notifications" has no effect | True: `preferences/Preferences.java:261-263` has no caller; off by default (`preferences.xml:267-271`) |
| 6 | The idle row says "Last item backed up: …", the newest date of all kinds | True: `strings.xml:19`, `preferences/DataTypePreferences.java:308-313` |
| 7 | The app posts no notification of its own | True: no `.notify(` in `app/src/main` |
| 8 | A `MailException` in the second pass fails at once with `auth_error_after_refresh` | True: `service/BackupWorker.kt:534-537` |
| 9 | The permission is asked for at each start of the main screen while missing | True: `activity/MainActivity.java:162`, `:514-525` |
| 10 | Android's backup leaves out two files only | True: `res/xml/backup_descriptor.xml:4`, `:7` |
| 11 | The free text runs to the carriage return; a line feed stays in it | True: `ImapResponseParser.java:176-191`, `:415-435` |
| 12 | "A backup whose SMS query fails … returns success" | True, but not only for SMS (U-089, C-3) |
| 13 | The harness sets `MANUAL` at `LateVisibleSmsFixtures.kt:444` | Off by one: `:445` |

## For the orchestrator to rule

1. U-089, SC-1, SC-2 and SC-3 (S-9).
2. The device step: no permission is taken away; whether one stored value of the debug build may be set from outside on `Pixel_9_Pro` (S-4).
3. That a connection error decides over a refusal in a manual backup (U-088, S-2).
4. That the change record also corrects the gap "the same date" (U-088, S-5).

## For the product owner

None of these blocks planning; each has a default in the stories.

1. **Quick retries.** You said automatic backups keep their quiet retries. For a refusal the app already knows, it would try once per schedule or new message instead of five times in eight minutes. Is that all right? (U-088, S-1)
2. **A complete manual backup** also ends the count of failing automatic backups. Is that what you want? (U-089, S-5)
3. **BUG-052** (an MMS with the same second as a stored one can be missing for good) right after these two stories?

## Not verified

- Whether the server-address way of S-4 works on the device, and whether changing the address has a side effect there.
- WorkManager's class files (U-088 F-8 and F-9, U-089 F-6): taken from the stories.
- What Android shows on a hidden lock screen, after a restart or for a blocked channel.
- The end states of U-085 and BUG-049, which are not built.
- The labels "red" and "guard" are plausible by reading; none was run.
