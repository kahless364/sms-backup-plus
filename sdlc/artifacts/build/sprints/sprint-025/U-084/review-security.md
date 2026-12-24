---
artifact_type: review-security
story_id: "U-084"
verdict: "PASS"
agent: "Security Reviewer"
timestamp: "2026-12-24T04:10:00Z"
blockers: 0
warnings: 5
---

# Security Review: U-084

## Review Summary

Reviewed the uncommitted change on `7f1dbd1d`: seven production files (all at the blobs named in the brief), the new test file, the evidence and the two tools. Nothing was run.

The change makes backups more complete. A restore or a Reset beside a backup no longer lowers the watermark, crowds out a late SMS, or causes recorded SMS to be uploaded again. In rare overlaps it can lose an SMS that HEAD would have saved; that is ruled and accepted (ruling 162). I found no upload loop, no deadlock, no new way in for another app, and no personal data in the logs.

One Medium finding is older than the story and unchanged by it: one SMS dated far in the future stops SMS backup silently, and a Reset alone does not cure it.

Short names, under `app/src/main/java/com/zegoggles/smssync/`: `Prefs` = `preferences/DataTypePreferences.java`, `Window` = `preferences/SmsBackupWindow.java`, `Fetcher` = `service/BackupItemsFetcher.java`, `BW` = `service/BackupWorker.kt`, `RW` = `service/RestoreWorker.kt`, `Sched` = `scheduler/WorkManagerScheduler.kt`, `Main` = `activity/MainActivity.java`, `Settings` = `activity/fragments/MainSettings.java`.

## Verdict: PASS

**PASS WITH FINDINGS.** No Critical or High finding, and nothing here should stop the story.

## Findings

### Blockers

None (no Critical, no High).

### Warnings

| Id | Severity | Place | Finding | Why it matters | Origin | Fix or owner |
|----|----------|-------|---------|----------------|--------|--------------|
| S-1 | Medium | `Prefs:167-171`, `:189`; `RW:464-467`; `mail/MessageConverter.java:179`; `mail/ConversionResult.java:23-29` | No date is checked against the clock. One SMS dated far in the future, uploaded or restored, raises the watermark to that date. Every later SMS lies below it, beyond the look-back | SMS backup stops silently and for good. **Reset alone does not cure it:** the next backup uploads everything, the future SMS last, and the watermark is back at the future date | Pre-existing; **unchanged** by the story | **New bug to raise.** Ignore dates well ahead of the clock when raising the watermark. No existing record carries it; REQ-MODERNIZATION-020 only mentions the case |
| S-2 | Low | `Fetcher:141-153`, `:172-185` | In rare overlaps an SMS is lost that HEAD would have uploaded (kinds A to D, below) | The loss is silent and permanent for the backup; the SMS stays on the phone | **Introduced**, accepted by ruling 162; better than HEAD overall | Without a restore: U-086. Beside a restore: the root cure in plan 10.5, which has no story yet |
| S-3 | Low | `Settings:80-85`, `:93-96`; `Prefs:187-204`, `:315-327` | A backup that is still uploading when the owner presses Reset **or disconnects the account** stores watermark, record and marker again | After Reset, the older SMS are not saved again. After a change of account, the new mailbox never receives the older SMS, and nothing says so | Pre-existing for the upload phase. For a Reset during the choice, the story makes the partial effect regular (accepted, ruling 149) | U-085, SC-5 (owner's decision). **Add the account change there** and to BUG-033, AC-2 |
| S-4 | Low | `plan.md`, 10.4 | The owner's text leaves out the future date (S-1), the change of account (S-3), and that another app can start a backup by opening the main screen, with "3rd party integration" off | Its remedy, Reset, fails in the S-1 case and costs a full second copy each time | Introduced (document) | Orchestrator, at the close; wording under question 7 |
| S-5 | Low | `Sched:407`, `:448`; `receiver/BackupBroadcastReceiver.java:50-54`; `Main:526-533`, `:554-557` | Another app can start a backup, and by starting it again cut off the previous one of the same type (`REPLACE`). The broadcast needs the setting. The main screen's extra needs none; it starts a `MANUAL` backup and so can also cut off the owner's own | An early end is what kind B needs, and a cut upload can be stored twice | Pre-existing; the story neither opens nor widens it | BUG-032, item 2 and U-086 (broadcast; add the cut-off); BUG-035 (the extra) |

Classification of the non-blocking findings:

- S-1 (Medium) — Classification: defer-justified — it is older than the story, and choosing a tolerance changes the watermark rule, which needs a requirement decision.
- S-2 (Low) — Classification: defer-justified — the selection rule is frozen (ruling 153), the four kinds are accepted (ruling 162), and the cure is a design change.
- S-3 (Low) — Classification: defer-justified — it changes what a Reset does, which is the owner's open decision in U-085, SC-5.
- S-4 (Low) — Classification: defer-justified — the text is the orchestrator's to complete at the close and changes no code.
- S-5 (Low) — Classification: defer-justified — the entry points are older and lie outside the files this story may change.

### Informational

- **I-1. The log can name another operation's value.** `BW:443-447` reads the watermark after the commit and outside the lock. A restore or Reset in that instant gives "watermark stays at" a date this upload did not leave, for example -1. It is a debug line with dates only; the plan states it (2.4).
- **I-2. No limit on the forward query, for good, in one state.** While a recorded entry lies above the watermark, the query has no `LIMIT` (`Fetcher:142-143`). A rejected SMS dated in the future keeps that state permanently. It costs time, not completeness: the per-run limit still holds (`:215`).
- **I-3. A failed preference write is not noticed.** `RW:467` ignores the result of `raiseSmsWatermark`, as HEAD ignored its own write. The entry written before the insert still prevents a second upload.
- **I-4. A raise without a stored row.** If the provider reports an insert it did not store (the open question in BUG-040, item 1), the watermark still rises. HEAD did the same.

## Remaining Ways an SMS Can Be Missed or Doubled

"Before" is `7f1dbd1d`. Kinds A to D each also need the SMS to be dated six hours or more below the watermark.

| Way | In plain words | Who can cause it | Before | After |
|-----|----------------|------------------|--------|-------|
| **A** (missed) | A restore or second backup writes in the instant a backup starts reading. Only with a per-run limit | Chance; another app can add backups but cannot aim at microseconds | Other SMS lost there | Fewer in all, sometimes a different one |
| **B** (missed) | Something writes while a backup chooses, and an upload then ends early. An older SMS was still waiting | Network loss, Android, a new trigger; another app through `REPLACE` (S-5) | The same family | Fewer in all, sometimes a different one |
| **C** (missed) | The phone shows an SMS only after a backup has asked, and a newer one is uploaded first. Without a limit it also needs B or D | The phone holding an SMS back for about six hours | The same family | Fewer in all, sometimes a different one |
| **D** (missed) | Another backup chooses while this one is at work, or later beside the same restore. Without a limit it also needs B or C | Automatic backups, another app, the owner | The same family | Fewer in all; U-086 ends it without a restore |
| Limit and a large raise (missed) | An SMS waits for a place, and the watermark passes it by six hours | The owner's restore, or the backup itself | Yes | The same (ruling 91) |
| Restore on a phone without a watermark (missed) | The phone's own SMS count as backed up, or lie too far below | The owner, by restoring first | Yes | The same; U-085, SC-4 |
| Future date (missed) | S-1 | A clock error, an app that may write SMS, or whoever can write to the mailbox, through a restore | Yes, for good | The same for good. The one backup running beside such a restore now still takes its waiting SMS |
| Failed seeding (missed) | U-082, S-3 | A provider failure | Yes | The same |
| Partial read (missed) | The provider dies between two pages | A provider failure | Yes | The same; U-085 |
| Reset or account change during an upload | S-3 | The owner | Yes | The same for the upload; see S-3 for the choice |
| Overlap with a restore or Reset (doubled) | Recorded SMS were uploaded again | The owner's tap at the wrong moment | Yes, up to the whole phone | **Closed** for a backup that looks back |
| Two backups chose the same SMS (doubled) | Each uploads it | Automatic backups, or another app | Yes | The same, though a backup now hears of uploads made while it chooses; U-086 |
| Restore cut off on a phone without a watermark (doubled) | One SMS | Process death | Yes | The same, documented (item 5) |
| Reset (doubled) | One full second copy each time | The owner | Yes | The same |

## Assessment by Review Question

### 1. Backup completeness and integrity

**(a) Silent loss.** Yes, in kinds A to D. The rates are the planner's model, not measurements: without a limit 506 orders worse and 90,606 better, of 1,139,417. By reading I confirm the central rule: forward rows are taken only when every late row the run counted has a place (`Fetcher:136-143`), because the known entries only grow.

**Can a sender do it on purpose?** I found no practical way.

- The look-back uses the `date` column, which the phone's SMS app sets, normally at receipt. The sender's own timestamp belongs in another column. This is platform knowledge, not checked on a phone; an SMS app that copies the sender's time into `date` would open S-1 to any sender.
- A flood cannot push another SMS out of reach by itself. Rows are taken oldest first, and passing an SMS needs one dated six hours later.
- A match in the record needs the same millisecond, address and text.

**(b) Unbounded duplicates.** I found no loop. The next backup starts from the stored record, which keeps every entry its window can reach, because both use the same bound (`Window:174-180`). A second copy needs a Reset, an overlap, or repeated starts by another app. The last costs about one copy per start and only while SMS are waiting (estimated by reading). The older case of an SMS with a binary or text date, uploaded at every run, is unchanged (U-085, SC-8).

**(c) A wrongly high watermark.** Yes, S-1. The restore takes the date from the mail header `X-smssync-date`, so whoever can write to the mailbox can plant it. HEAD raised in the same case, so "only ever raised" adds nothing here. The owner can notice it: the idle screen and the settings show the newest backed-up date, which would lie in the future. **Recovery:** delete the SMS with the future date from the phone, delete its mail so that a restore does not bring it back, then Reset and back up.

### 2. The lock and denial of backup

- **What runs inside:** preference reads, set work, the digest of the uploaded row, and at most one synchronous commit. No provider query, upload, suspension point or callback into a backup. "Telling" a choosing backup only adds strings to its set (`Prefs:153-158`).
- **A hung provider** blocks its own backup and does not hold the lock, because every query runs outside it.
- **A long restore** takes the lock twice for each inserted SMS and releases it in between, so others get in. There is no fairness and no timeout.
- **Reset** waits for one such hold, not for the backup's queries. If the disk hangs inside a commit, Reset blocks the screen's thread, as at HEAD.
- **One hold each.** I read this at the plan's request: `beginSmsSelection` (`:140-147`) makes its three readings and the list entry in one block; `raiseSmsWatermark` (`:167-172`) compares and writes in one block. All five writers and `close()` hold the lock when they touch the list.
- **Deadlock:** none found. There is one app lock; the preferences' own locks are taken inside it, and I found no reverse order.
- **State left behind:** `try`-with-resources (`Fetcher:54-58`) ends the selection on every exit. The fetch does not suspend, so a cancellation cannot fall inside it, and process death removes the static list. While a provider hangs, that backup's set grows by the SMS written meanwhile. This affects memory only.

### 3. Who can start the overlapping operations

A restore and a Reset need the owner. Another app can start backups in two ways (S-5), so during the owner's restore it can provoke D and duplicates, and B by cutting off the backup it started. It cannot choose the dates or aim at the choice, which takes milliseconds. Compared with HEAD this is **better**: overlaps with the restore no longer cause second uploads or crowd out late SMS. U-086 will make backups wait for one another, but not for a restore.

### 4. Logs and results

- New: one debug line (`BW:447`) with the data type and two dates. Nothing logs the selection, the raise or an overlap.
- The line for selected late SMS (`Fetcher:201-203`) is unchanged and holds counts. No result data changed.
- `performQuery` still logs a provider exception with its text (`Fetcher:330`), as before. The app's selections hold placeholders, column names and numeric ids.

### 5. Data at rest

- **Format unchanged:** the same keys, the same `date:digest` entries, version 1 (`Window:54-61`). `SmsBackupWindow.java` is not edited, and the selection is never stored.
- **Update, downgrade, another phone:** both versions read the same data, and damaged entries are skipped (`Window:150-157`). BUG-042 meets no new format.
- **Size:** the record has no cap by number. Its bound is the six-hour window below the watermark (U-070's review says the same), and pruning still happens at every write, after the telling. A choosing backup's set may exceed that bound, in memory only and until its rows are chosen.

### 6. Tests, evidence and tools

- The tests use provider doubles, a recording transport and one fictional `+1555…` number.
- A pattern search of all evidence, the log and the test file found no user name, host name, mail address, profile path or drive path. I read the first part of twelve evidence files, seven of them under `evidence/mutations/`, and the start of the mutation log: 28 entries restored, 28 detected.
- Both tools and the test file equal the text in the plan.
- `u084.py` writes only the test file and the production files, and only if the result has the expected hash.
- `u084_inject.sh` refuses to start on an unclean tree and writes its log entry first. It makes one edit, deletes the old unit-test results, runs Gradle once, copies all seven files back, then checks hashes and status. A kill in between leaves the edit in place; the log shows the open entry and `restore` repairs it. It uses no Git command that changes the tree.

### 7. The advice to the owner

**Accurate against the code:** back up first; the unseen automatic backup; the wrong "no items" line; a second copy after Reset; a missed SMS stays on the phone. "With your settings" rests on the default of no limit; the owner's actual setting was not checked.

**Add:**

1. "If the app shows a last backup date in the future, SMS backup has stopped. Delete the SMS with that date on the phone and its mail in the mailbox, then press Reset and back up. Reset alone does not help."
2. "Do not disconnect or change the account while a backup may be running. Otherwise the new mailbox may never get your older messages."
3. At point (3): "Another app can also start a backup by opening this app's main screen, whatever that setting says."
4. At Reset: "Press Backup afterwards, or switch auto backup on again." The text has just told the owner to switch it off, and Reset itself saves nothing.

**Cut:** the figures 506, 90,606 and 1,139,417. "Seldom worse, usually better; tested in a computer model" says what the owner needs.

### 8. Known open records

| Record | Effect of this story | Where it goes |
|--------|----------------------|---------------|
| BUG-031 | Better. Closes items 4, 6, 8, 10 and the rest of 7; item 5 stays as a documented limitation | Not only item 11 remains: **item 12** is open too, with the seed's read error, the marker after a failed seeding and the converter test. All are in U-085, which closes the bug |
| BUG-032 | Item 2 slightly better (a choosing backup hears of the other's uploads); the rest unchanged | U-086 for item 2; add the cut-off by repeated broadcasts (S-5) |
| BUG-033 | Unchanged | Add S-3 to AC-2 |
| BUG-035 | Unchanged | Carries the main screen's extra (S-5) |
| BUG-036 | Unchanged | Stays |
| BUG-040 | Unchanged. A leftover checkpoint skips mails, which stay in the mailbox. A skipped mail raises nothing, and HEAD also raised only upwards except in the race now closed. See I-4 | Stays |
| BUG-042 | Unchanged; no new format or file | Stays |
| BUG-045 | Unchanged | Stays; the advice names it |

### Scope

`git status` and `git diff` show no change to the manifest, permissions, resources, build files, lint, dependencies or `gradle/verification-metadata.xml`, and nothing under `sdlc/artifacts/design` or `sdlc/artifacts/requirements`. In the story file only two front-matter lines differ. The untracked `sdlc/.skill-context.json` belongs to the framework and should not be committed.

## For the Owner

This change makes it safer to restore or reset while a backup is running: fewer messages are missed and far fewer are saved twice. A message can still be missed in rare cases without any notice, so back up before you restore, and be suspicious if the app ever shows a last backup date in the future.

### Security Checklist

- [x] Input validation (dates that are not numbers are handled; future dates are not checked: S-1, pre-existing)
- [x] Path traversal prevention (no path is built from input)
- [x] Authentication/authorization (no change; S-5 is pre-existing)
- [x] Data exposure (the new log line carries dates only)
- [x] Error handling (no information leakage added)
- [x] No hardcoded credentials or secrets
- [x] Injection: the watermark stays a bound value; no query text changed
- [x] Sensitive data at rest: format and place unchanged
- [x] Dependencies: unchanged

### Runtime Claims Verified

- [x] `## Runtime Claims` read: eleven claims, each with a probe, its design and output; no escape hatch.
- [x] Probe design is adequate for each claim as worded. Lock claims use a second thread that must be seen `BLOCKED`; the others run the second operation where the backup holds no lock. Every probe was seen failing at an assertion that states its claim.
- [x] Limits are disclosed: single forced orders, one JVM, and one hold of the lock read, not observed. I did that reading (question 2).
- [x] Completeness: the security-relevant runtime criteria (AC-1 to AC-4 and item 10) are covered. The loss figures are marked as a model outside the build, not as a claim.
- [x] No probe wrote into `../amp`; the commands and tools name only this repository.
- [x] UNVERIFIED (escape-hatch) claims: None.

## What Was Checked, and How

- The full production diff; `Prefs`, `Window` and `Fetcher` in full apart from their file headers; the parts of `BW`, `RW`, the query builder, the converter, the scheduler, the settings and the main screen on these paths. Hashes were checked before the reading and, for the five files with code changes, again at the end. All matched, so the orchestrator's copy was not needed.
- The story's Implementation Notes, the plan sections named in the brief, the implementation log, the security reviews of U-070 and U-082, and the parts of BUG-031, 032, 033, 035 and 040 and of U-085 and U-086 that bear on this change.
- The evidence and tools as described under question 6.

## What Was Not Checked

- Nothing was run: no build, test, device or network. Test results are the developer's evidence.
- The planner's model and its figures were not repeated.
- How a real phone dates SMS, how long a commit takes, and what WorkManager does with a stopped run were read in the project's documents or recalled, not observed.
- BUG-036, BUG-042 and BUG-045 were judged from the plan and earlier reviews, not read in full. The remaining evidence files were searched by pattern only. `app/build` and the developer's work folder were not opened.

## Phase Completion Report
---
story_id: "U-084"
phase: "review/security-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-084/review-security.md"
story_status: "in-progress"
current_build_phase: "review"
blockers: 0
warnings: 5
errors: []
notes: "No Critical or High finding. One Medium, pre-existing and unchanged (an SMS dated in the future stops SMS backup and Reset alone does not cure it; new bug to raise), and four Low, among them the accepted loss kinds and gaps in the owner's text."
---
