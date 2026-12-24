---
artifact_type: review-security
story_id: "U-082"
verdict: "PASS"
agent: "Security Reviewer"
timestamp: "2026-12-24T02:06:00Z"
blockers: 0
warnings: 8
---

# Security Review: U-082

## Review Summary

Reviewed the uncommitted change on `91faada1`: `BackupItemsFetcher.java` (blob `10f5afba…`) and `DataTypePreferences.java` (blob `59575cd3…`), the four test files, the evidence and the two tools. Nothing was run. The change closes two ways of losing an SMS silently, makes Skip all-or-nothing for SMS, and closes the look-back's cursors on an exception. No Critical or High finding. One Medium: a run whose window query fails still ends as "Done". One narrow path (S-3) can lose an SMS that the start commit would have uploaded; it is ruled and accepted, but the owner has not been told.

Short names, under `app/src/main/java/com/zegoggles/smssync/`: `Fetcher` = `service/BackupItemsFetcher.java`, `Prefs` = `preferences/DataTypePreferences.java`, `BW` = `service/BackupWorker.kt`, `VM` = `activity/MainViewModel.kt`, `Status` = `activity/StatusPreference.java`. Lines are those of the reviewed working tree.

## Verdict: PASS

**PASS WITH FINDINGS.** Nothing here has to stop the story.

## Findings

### Blockers

None (no Critical, no High).

### Warnings

| Id | Severity | Place | Finding | Why it matters | Origin | Fix or owner |
|----|----------|-------|---------|----------------|--------|--------------|
| S-1 | Medium | `Fetcher:98-102`; `BW:264-271`; `Status:346`, `:349`, `:370`; `Prefs:232-237` | After a failed window query the run takes no SMS and reports success; the only trace is one warning in the system log | The owner can believe the SMS are saved. No counter, time limit or escalation exists | Same silence as before for a failed forward query; **the story adds the window query** (ruling 92) | BUG-032, item 4 |
| S-2 | Low | `VM:247-248`; `Status:338-347` | Every successful manual backup and Skip ends with "There were no items to backup", also when items were uploaded: the count is set to 0 and the worker's result data is not read | The one message that could hint at S-1 is the same after a good run | Pre-existing | New bug to raise, or BUG-032, item 4 |
| S-3 | Low | `Fetcher:85-90` | After a failed seeding, an SMS that becomes visible before the run that seeds, dated at or below that run's watermark, is recorded as backed up and never uploaded | Silent, permanent loss. At the start commit the empty record with the marker cost duplicates, but uploaded such an SMS | **Introduced**, accepted by ruling 132 (SC-2) | Tell the owner (S-4); no code change now |
| S-4 | Low | `plan.md`, 10.4 | The text for the owner covers Skip only. It leaves out S-1, S-3 and the case in which Android withholds the SMS with an empty answer | The remaining ways to be misled are written down for developers, not for the owner | Introduced (document) | Orchestrator, at the close |
| S-5 | Low | `Fetcher:205`; comment `:175` | A newest date stored as non-numeric **text** does not throw. `getLong` gives 0, or the leading digits, so Skip stores that as the watermark and reports success | The next backup uploads every SMS the owner chose to skip. The comment "or the newest date is not a number, nothing is written" is true for a binary value only | Behaviour pre-existing; comment introduced | With U-085, SC-8 (the bug it proposes): check the cell's type |
| S-6 | Low | `Fetcher:114-115`; `service/BulkFetcher.java:29-33` | A row with a binary or text date lies above every watermark, so every backup uploads it again. With a per-run limit, as many such rows as the limit leave no budget for MMS and calls | A quiet stop of MMS and call backup, and a growing mailbox. The default is no limit | Pre-existing | U-085, SC-8; add the effect on MMS and calls there |
| S-7 | Low | `service/BulkFetcher.java:24-28`; `BW:474-482` | The SMS cursors stay open if a later type's fetch throws, and the second fetch after a token refresh is never closed | Repeated failures hold provider cursors until they are collected | Pre-existing | BUG-035, item 2. Add the `BulkFetcher` case, which no bug or story carries |
| S-8 | Low | `BW:214-217`; `Fetcher:237-252` | Skip for MMS and call log still takes a failed newest-date query for "none", stores -1 and reports success | The next backup uploads every MMS or call; Skip is all-or-nothing for SMS only | Pre-existing | U-085, SC-8 |

Classification of the non-blocking findings:

- S-1 (Medium) — Classification: defer-justified — the outcome is ruled (ruling 92), and what the owner should see is the open product decision Q-2 of BUG-032.
- S-2 (Low) — Classification: defer-justified — it is older than the story and lies in screen code outside its two production files.
- S-3 (Low) — Classification: defer-justified — it is ruled, needs a failed query and a hidden SMS at the same moment, and taking no SMS instead would let a seeding that always fails stop SMS backup.
- S-4 (Low) — Classification: defer-justified — the text is the orchestrator's to complete at the close and changes no code.
- S-5 (Low) — Classification: defer-justified — the behaviour is older, and correcting the comment needs a judgement of runtime behaviour, which the in-cycle list excludes.
- S-6 (Low) — Classification: defer-justified — it is older than the story, which excludes it by name, and it needs a writer to the SMS store.
- S-7 (Low) — Classification: defer-justified — both places are outside the two files AC-12 allows.
- S-8 (Low) — Classification: defer-justified — the story excludes it by name.

### Informational

- **I-1. Provider text can still leave Skip by another exception.** Skip turns only a failed query or a failed newest-date read into its own message. An exception from a seed row's move, or an `IllegalStateException`, reaches `BW:168-171` with the provider's text in the log and the result data. Unchanged; U-085, AC-4 covers the seed's rows.
- **I-2. A failed disk write is not noticed.** `Fetcher:194` ignores the result of the commit, so Skip can report success although nothing reached the disk. `Prefs:174-178` returns false both for "already marked" and for "write failed". Pre-existing for Skip; the effect is a repeated upload, not a loss. No home needed.
- **I-3. `performQuery` still logs the provider's exception with its stack** (`Fetcher:270`, WARN), as before. The app's selections hold placeholders, column names and numeric contact ids, no phone number.

## Failure Paths

"Before" is `91faada1`.

| Failure | Stored, before | Stored, after | What the owner sees, after | Can an SMS be missed? | Recovers by itself? |
|---------|----------------|---------------|----------------------------|-----------------------|---------------------|
| Seed query at the upgrade | Marker and an empty record | No marker; watermark raised by the SMS uploaded | Success; warning in the log only | Before: no, up to six hours of duplicates. After: **yes, S-3**; no duplicates | Yes, the next run with a working query seeds |
| Window query | Watermark raised by newer SMS | SMS watermark and record unchanged; MMS and calls go on | "Done", "There were no items to backup"; an automatic run shows nothing | Before: **yes**, a late SMS for good. After: not by this path. All new SMS wait longer, and are lost only if they leave the phone first | Yes, at the next run that works |
| Skip, newest-date query | -1 and the marker | Nothing | "Error", "BackupWorker failed"; the reason is in the log only | No. Before: everything was uploaded | Skip has to be chosen again |
| Skip, seed query | Watermark without entries | Nothing | The same | No. Before: skipped SMS were uploaded | The same |
| Skip, binary newest date | Nothing (general error) | Nothing, with the Skip warning | The same | No | Not until the row is deleted or a normal backup is made |
| Exception after a cursor was opened | Nothing; cursors left open | Nothing; both cursors closed | A manual run shows the error; an automatic one shows nothing | No, the run fails before any upload | If the cause passes |
| Provider dies between two pages | Partial answer taken as complete | The same | Nothing | Yes, unchanged | No. BUG-031 item 11, story U-085 |

**Empty record with the marker.** A failed query can no longer store this state. An *empty answer* still can: a phone without SMS, or Android withholding them. The state hides nothing, because with an empty record every SMS in the window looks late and is uploaded. The harm is duplicates, or an upload of what was skipped. Losses come from a watermark raised too far or an SMS recorded without upload.

## Assessment by Review Question

### 1. Backup completeness

**What the owner could wrongly conclude after a failed window query:** that no new SMS is waiting and everything is saved. "Last item backed up" strengthens this, because it is the newest date of SMS, MMS and calls together (`Prefs:232-237`), so an uploaded MMS moves it forward while SMS stand still.

**For how long:** as long as that query keeps failing; nothing in the app ends or reports the state. The SMS watermark stays, so the window stays too and a late SMS is not lost by waiting. The next run comes with the next trigger, or only at the next tap if auto backup is off. In practice a provider that fails the window query probably fails the forward query too, which was equally silent before.

### 2. Who can cause these failures

- **A failed query.** I found no way for an ordinary app to provoke one at will. The app reads through `READ_SMS`, and a change of the default SMS app does not by itself make the query fail. The default SMS app can keep the store busy, and memory pressure can end the provider; both are chance events.
- **Withheld SMS.** If the read permission check fails softly (the app-operations setting), Android answers with an empty cursor (`ContentProvider.java:255-291`, SDK 36.1). A backup then says there is nothing to do for as long as the setting lasts, and Skip stores -1 and reports success. This is the main remaining blind spot. The plan states it under 10.4, but not in the text for the owner (S-4). Changing the setting takes the owner, the system or a privileged tool.
- **A binary or text date.** It needs write access to the SMS store: the default SMS app, a holder of the write operation, or the system. An SMS sender cannot do it. This app is itself such a writer during a restore: it passes the date header of a mail on as text (`mail/MessageConverter.java:179`), so someone who can write to the owner's mail folder could plant a text date. I did not verify that the phone's provider stores it unchanged.
- **Denial of backup.** A binary date stops Skip visibly, as before, and does not stop SMS backup. S-6 is the quiet variant for MMS and calls. A writer can also store a date far in the future, which raises the watermark past later SMS; this is older and noted in REQ-MODERNIZATION-020. The story makes none of these worse.

### 3. Logs, exceptions and result data

- New lines: `Fetcher:88`, `:101`, `:190`. Each holds fixed text, the query's name and an exception's class name.
- The exception thrown out of Skip (`:192`) has no cause, so `BW:170-171` logs and stores only that text. It holds no number, message text, account or server name.
- `VM:249-251` replaces every failure by "BackupWorker failed", so no reason string reaches the screen, and no notification carries one.
- The tests search log lines, exception causes and the reason for a planted number and text in all Skip failures. For the upgrade and window warnings I rely on reading.

### 4. The lock and concurrency

- **The query is made before the lock** (`Fetcher:79`, then `:81`), so a hung provider blocks its own run and does not hold the record's lock.
- **One hold.** `Prefs:174-178` does the look and the write in one `synchronized` block; the inner method takes the same monitor again. I read this for the plan's request.
- **Inside the lock:** preference reads, set work and one synchronous commit, which waits for the disk. No call to another process.
- **Exceptions and deadlock.** `synchronized` releases on every exit. The only monitors taken inside are those of the platform's preferences, which are released before listeners are called (`SharedPreferencesImpl.java:603-653`). I found no reverse order.
- **Two first backups.** Only one can seed. The other writes nothing and uses the existing record, so no seed overwrites a newer record.

### 5. Cursors

| Cursor | Result |
|--------|--------|
| Seed (upgrade, Skip) | Closed by the `finally` at `Fetcher:221-223` |
| Newest SMS date | Closed by the `finally` at `:208-210` |
| Window and forward | Closed at `:122-127` until the hand-over, then by the worker (`BW:288`) |
| Window query failed | None open |

I found no path in the changed code where a failure before the hand-over leaves one open. The open places outside it are S-7.

### 6. Tests, evidence and tools

- The new tests use provider doubles, in-memory preferences or an in-memory database, and fictional `+1555…` numbers.
- A pattern search of all 42 evidence files, the story folder's documents and the four test files found no user name, host name, mail address, git identity or profile path. The hits were the plan's own search pattern, a test account on a reserved domain, and a drive path without a user name in `compiled-pipeline.json`, which Git ignores.
- I opened eleven evidence files, four of them under `evidence/mutations/`, and part of the mutation log: 22 injections applied, 22 restored, 22 detected.
- Both tools equal the text in the plan. `u082.py` writes only the files the plan names, and only when the result has the expected hash.
- `u082_inject.sh` refuses to start on an unclean tree, writes its log entry first, makes one edit, deletes the old unit-test results, runs Gradle, copies both files back and checks hash and status. A kill in between leaves the edit in place; the log then shows an open entry, and `restore` repairs it. It uses no Git command that changes the tree.

### 7. Known open records

| Record | Effect of this story | Where it goes |
|--------|----------------------|---------------|
| BUG-031 | Better. Closes items 2, 3, 9 and row I-6 of item 7 | Items 4, 5, 6, 8, 10 and the rest of 7: U-084. Items 11 and 12, the seed's read error and the marker after a failed seeding: U-085, which closes the bug |
| BUG-032, item 4 | One more silent case (S-1) | Stays there; add S-2 and the "Last item backed up" date |
| BUG-035, item 2 | Unchanged | Leaving it out is right: AC-12 excludes `BW`. "With or after U-082" is still met, but **no story carries it**. The next story that edits the fetch in `BW` is U-086; the orchestrator should assign it there or to a story of its own |
| BUG-036, BUG-040 | Unchanged; no restore code is touched | Stay as they are |

### Scope

`git status` and `git diff` show no change to the manifest, permissions, resources, build files, lint, ProGuard rules, dependencies, the vendored library, designs, requirements or `gradle/verification-metadata.xml`. The untracked `sdlc/.skill-context.json` is the framework's and should not be committed.

## For the Owner

If the phone's message store fails at the wrong moment, a backup can say "Done" although new SMS were not saved; they stay on the phone, and the next backup that works saves them. In one very rare case, right after an update or a restore, a message that Android shows late can be missed for good, and nothing tells you.

### Security Checklist

- [x] Input validation (binary date handled; text date: S-5)
- [x] Path traversal prevention (no path is built from input)
- [x] Authentication/authorization (no change; `SecurityException` still ends as `missing_permission`)
- [x] Data exposure (new lines and reasons carry no personal data)
- [x] Error handling (no information leakage in the new paths; I-1 is older)
- [x] No hardcoded credentials or secrets
- [x] Injection: no query text changed
- [x] Dependencies: unchanged

### Runtime Claims Verified

- [x] `## Runtime Claims` read: seven claims, each with a probe, its design and output; no escape hatch.
- [x] Probe design is adequate for each claim as worded. Every probe was seen failing at the start commit, after part 1, or under an injection. The lock probe needs the second thread to be `BLOCKED`, and M-F13 breaks it.
- [x] Limits are disclosed: the provider runs in the app's process, the database is Robolectric's, and one hold of the lock is read, not observed.
- [x] Completeness: the security-relevant runtime criteria (AC-1 to AC-6) are all covered.
- [x] No probe wrote into `../amp`.
- [x] UNVERIFIED (escape-hatch) claims: None.

## What Was Checked, and How

- Both production files in full, with their hashes checked before the reading and again at the end; the diff against HEAD; `BackupWorker.kt`; the query builder, record, merged cursor, `BulkFetcher`, and the parts of the converter, restore and status screen on these paths.
- The story, the plan sections named in the brief, the implementation log, BUG-031, BUG-032, the parts of BUG-035, BUG-036 and BUG-040 that bear on this change, the scope of U-084 and U-085, the U-070 security review and the relevant text of REQ-MODERNIZATION-020.
- SDK 36.1 sources for `ContentResolver.query`, the soft permission denial, the cursor's page change, `getLong` on text, and the preference commit.

## What Was Not Checked

- Nothing was run: no build, test or device. Test results are the developer's evidence.
- How a real phone's SMS provider fails, whether a vendor's provider accepts a binary or text date, and what the screen shows, were read or inferred, not observed.
- The remaining evidence files were searched by pattern, not read. `app/build` and the developer's work folder were not opened.

## Phase Completion Report
---
story_id: "U-082"
phase: "review/security-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-082/review-security.md"
story_status: "in-progress"
current_build_phase: "review"
blockers: 0
warnings: 8
errors: []
notes: "No Critical or High finding. One Medium (a failed window query still ends as Done; BUG-032 item 4) and seven Low; S-3 is a narrow accepted loss the owner should be told about."
---
