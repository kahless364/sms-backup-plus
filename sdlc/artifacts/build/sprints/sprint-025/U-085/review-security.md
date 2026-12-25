---
artifact_type: review-security
story_id: "U-085"
verdict: "PASS"
agent: "Security Reviewer"
timestamp: "2026-12-25T06:15:00Z"
blockers: 0
warnings: 4
---

# Security Review: U-085

## Review Summary

Reviewed the uncommitted change on `f03483b2`: the five production files, the nine test files, the evidence, the tool and the log. The blobs of the three production files with code changes, the five new test files and the tool are those the log names. Nothing was built or run.

**The change closes what it says.** A short read of the seed, newest-date or window rows is no longer taken for a complete one. The entries the first upload takes out of the record belong to SMS that later queries still return, so I found no way for that to lose an SMS. No log line, query, dependency or lock exposes anything new.

**The price is availability.** If the phone's SMS store announced too many rows every time, SMS backup would stand still and still report success. Contrary to the plan, U-089 as written would not tell the owner (S-1).

Short names, under `app/src/main/java/com/zegoggles/smssync/`: `Fetcher` = `service/BackupItemsFetcher.java`, `Prefs` = `preferences/DataTypePreferences.java`, `BW` = `service/BackupWorker.kt`, `Builder` = `service/BackupQueryBuilder.java`.

## Verdict: PASS

No Critical or High finding. Nothing has to change before the commit.

## Findings

### Blockers

None (no Critical, no High).

### Warnings

| Id | Severity | Place | Finding | Origin | Hand over to |
|----|----------|-------|---------|--------|--------------|
| S-1 | Medium | `Fetcher:217-220`, `:172`, `:267`, `:357`, `:211-214`; plan, section 11, R1 | A store that always announces more rows than it gives stops SMS backup for good, and each run reports success. The plan names U-089 as the place where the owner would learn of it, but U-089 counts such a run as complete | Introduced for this cause; the reaction is ruling 92 | BUG-032, item 4; correct R1's answer at the close |
| S-2 | Low | `Fetcher:86-95` | One SMS row that cannot be read stops a limited first backup before it uploads anything. Before, the SMS ahead of that row were uploaded | Introduced | The bug record of the close |
| S-3 | Low | `contacts/ContactAccessor.java:77-91`; `Builder:154-170` | The read of the contact group is not checked for a failure or an early end. A smaller group leaves received SMS out of the query, and a later upload moves the watermark past them | Pre-existing, unchanged | The bug record of the close, or BUG-047 |
| S-4 | Low | `Fetcher:88-91`; `BW:408-410`; `Prefs:220-231` | Before the first upload, every run converts every recorded SMS again and rewrites the whole record in memory for each. The time grows with the square of their number | Older cost; this story lets the number grow past the limit | The bug record of the close (the plan already lists the cheap cure) |

**S-1 in detail.**

- *When it could happen every time (read in the SDK 36 sources):* the app's cursor answers false when the provider's process is dead, or when the provider hands back no window. The second happens if the provider's own cursor cannot move to a row it has counted. A vendor's provider that filters rows but passes on the unfiltered count would do that at every read. I know of no such phone; this is a possibility, not an observation.
- *Android's own `SQLiteCursor` does not:* its move always answers true. A row deleted between two pages therefore does not trigger the check either (that is BUG-047).
- *What the owner sees:*

| Short read | Effect at each run | Shown to the owner |
|------------|--------------------|--------------------|
| Window rows | No SMS at all; MMS and calls go on | "Done"; one warning in the system log |
| Seed rows, after an upgrade | New SMS go up; late ones are never looked for | The same |
| Seed or newest date, in Skip | Skip fails, nothing is changed | An error |

- *Nothing is marked as stored that is not,* and the SMS stay on the phone. A single death of the provider heals at the next run.
- *U-089:* its bound decision B-5 and its limit 2 say that a backup which could not read the SMS counts as complete.
- *What I would do:* keep the check. Let item 4 of BUG-032 cover "SMS were left to the next backup", for example by a mark in the worker's result.
- Classification: defer-justified — the reaction is ruled (ruling 92), no phone with this fault is known, and showing it belongs to BUG-032, item 4.

**S-2 in detail.**

- The loop reads up to `max` rows that are not recorded, every recorded row between them, and one row more. An exception in any of them ends the whole fetch, so SMS, MMS and calls all stay behind, at every run.
- At `f03483b2` the rows were read one by one during the upload, so the SMS before the bad row were stored first. The backup then stood still at that row too; the loss of ground is the SMS ahead of it.
- It needs a limit per backup (the default is none), no watermark, a record with an entry, and a row that can never be read. A binary cell is not such a row: `SmsBackupWindow.entryOf` handles it.
- The failure is visible. `firstRun_rowNotReadable_cursorClosed` shows that the exception leaves the fetch; the effect on the run is traced, not tested.
- *Cure:* when some rows are already chosen, hand those over and let the upload meet the bad row.
- Classification: defer-justified — it changes the selection the plan gates have passed, and it cannot occur with the default setting.

**S-3 in detail.**

- No cursor gives an empty group, not "everybody". The query then returns only sent SMS. If the converter's own, second reading of the group succeeds, a sent SMS can be uploaded, and the received ones below the new watermark are out of reach after six hours.
- It is the same mistake this story cures for SMS rows. BUG-031 (I-4) records "no action" for a related case, a contacts lookup that makes the converter reject an SMS; I found no record of the group query itself.
- Traced by reading, not reproduced. It needs a chosen contact group.
- *Cure:* treat no cursor, or fewer rows than announced, as a failed run.
- Classification: defer-justified — it is older and lies outside the files this story may change.

**S-4 in detail.**

- The depth check measured 1 s for 1,000 rejected SMS, 32 s for 5,000 and 122 s for 10,000 on a desktop; a phone is slower. Near Android's ten minutes an automatic backup would no longer get further.
- An unchanged record should cost no disk write (the preferences skip an equal value), so the cost is computing time.
- A stranger cannot cause it easily: with a group, the query returns only sent SMS and those of the group; without one, only SMS without an address are rejected.
- *Cure, as in the plan:* `recordExaminedSms` returns at once if the entry is already stored.
- Classification: defer-justified — accepted in the plan (R4), and it needs a limit and thousands of rejected SMS.

### Informational

- **I-1. A provider's own text can still reach the system log and WorkManager's stored result** (`BW:160-163`). This holds for a read error in the window rows, in the first-run rows, or of a class the seed does not catch (R2). The exit is older. The story closes it for the two named classes in the seed, for the upgrade and for Skip, and tests that. The screen shows a fixed text today (`activity/MainViewModel.kt:252-254`). U-088 should show only its own named data and never this general reason.
- **I-2. A Skip with a later date during a successful seeding** can still cause second uploads of up to six hours of SMS (SC-P3). Known, older, no loss; it goes to the bug record of the close.
- **I-3. `u085.py files`** takes its target paths from the plan, but writes only if paths and contents equal the five hashes in the tool. `inject` puts a fault into a production file; it runs only on the exact end state, writes a log entry first, and `git status` shows the edit. Accepted, like the tools of U-084 and U-086.
- **I-4. `sdlc/.skill-context.json`** is untracked and not ignored. It holds framework state only. Leave it out of the commit.

## Assessment by Review Question

### 1. Data integrity

- **Short read taken for complete:** closed at all five checks. Rows are counted, not entries, so a row without a key does not raise a false alarm.
- **Forward and first-run rows have no check, and need none.** They come in date order, so an unread row lies at or above the last one taken. Exceptions exist only beside a restore's raise (rulings 201 and 203).
- **A provider that dies during the upload** is not taken for the end. The cursor falls back to position -1, and the next cell read throws, so the run fails visibly. Read in the SDK sources, not tested.
- **The cure (`Prefs:196-198`).** It acts only at the first watermark above 0. A removed entry is dated at or above that watermark: the forward query returns what lies above, and the look-back window what has the same date. The marker is written in the same commit, so no seeding can record those SMS as done. Entries below stay; their SMS were rejected in this very run or are restored ones.
- **Doubles:** at most one restored SMS for each restore between an insert and its raise (rulings 89, 176, 202).
- **AC-5's condition** reads marker and watermark in two steps. I tried a Skip, a restore's raise and a Reset between them: each leads to no look-back, or to one with a record the run has heard. No loss or double found.
- **`markFirstRunDone`** asks for the same three keys as `isFirstBackup` and writes the same values, now in one commit.

### 2. Exposure of message content

- No log line is new. The existing warnings gain one reason, `ended early`. Each holds a query's name and at most an exception's class name. No count of rows is logged by the check.
- `QueryFailedException` keeps the provider's exception as its cause. The new uses log only the message, and Skip throws on without the cause (`Fetcher:321`).
- I found no caller in `app/src/main` that writes to the app's own log file; it is only displayed.

### 3. Queries

`Builder` is unchanged. Dates and types are bound. Put into the text are column names, a constant, the numeric limit, and the group's ids, which are `Long` values. The first run passes -1 as the limit, which leaves `LIMIT` out. Nothing the phone's data controls reaches SQL as text.

### 4. Resource exhaustion

- **Not every row is read.** The loop stops at the first unrecorded row beyond the limit. The provider still counts and sorts the whole result, as it does for the default setting without a limit.
- **Memory:** one number for each chosen row; the texts stay in the cursor's window. A huge announced count allocates nothing, because the loops follow the moves and not the count.
- **Cursors:** closed on every exception path I read (`Fetcher:93`, `:193`, `:196`, `:361`, `:341`).

### 5. Locks

- `markFirstRunDone` holds the record's lock for three lookups and one commit. The cure adds a pass over the record to an existing hold. No provider call, upload or wait stands inside.
- A restore at work can delay a backup by one such hold at a time, and the reverse. A hung disk would block both, as before. No second lock is taken inside, so no deadlock was found.

### 6. Evidence, tool and tests

- **Personal data:** none found in the evidence, the log, the story or the tool: no e-mail address, host or user name, profile path, drive path or token. The plan contains a search pattern for such paths (`plan.md:2818`), not a path.
- **Tests:** all numbers are of the fictional `+1555…` form. Two unchanged lines hold made-up addresses of a `.local` domain (`BackupWorkerIntegrationTest.kt:74`, `RestoreWorkerIntegrationTest.kt:89`).
- **`u085.py`:** its only external call is `git status`, without a shell. No network, no deletion. It reads the plan, logs and test results it is given; it writes to named source files, `mutation-log.md` and the copies in the work folder given as an argument. Safe to keep.

### 7. Dependencies and build

`git status` and `git diff --stat HEAD` show no build file, wrapper file, version or verification metadata, vendored library, manifest or resource. Nothing is staged.

### 8. Earlier findings

| Finding | Now |
|---------|-----|
| U-084: partial read (missed) | **Closed** for look-back, seeding and Skip |
| U-084 S-1 (future date), S-3 (Reset or account change during an upload) | Unchanged. After a Reset, the next upload now also counts as a first one; that loses nothing |
| U-084 S-2 and its kinds A to D | Unchanged; the frozen rule has the same text |
| U-084: failed seeding (missed) | Slightly more often, because a short or unreadable seed now counts as failed. Better than a half record or a failed backup |
| U-086 S-1 (hung call holds the turn) | Unchanged; S-4 can lengthen a turn |
| U-086 S-2 to S-4 | Unchanged |
| BUG-051 SR-1 (stops without telling) | S-1 is a further silent case |
| BUG-051 SR-2 to SR-5 | Unchanged |

### Security Checklist

- [x] No hardcoded credentials or secrets
- [x] Input validation (provider answers are now checked for completeness; S-3 is older)
- [x] Path traversal prevention (no path handling in the app's change; tool: I-3)
- [x] Output encoding and injection (no query text built from data)
- [x] Authentication and authorization (unchanged; a missing permission keeps its own reason, tested)
- [x] Sensitive data at rest and in transit (same keys and format)
- [x] Error handling (improved for the seed; I-1 is older)
- [x] Dependencies (unchanged)

### Runtime Claims Verified

- [x] `## Runtime Claims` read: four claims, each with probe, design and output.
- [x] Designs adequate as worded. The marker claim uses a real second thread and the real restore loop; its fault gives -1 (`M-H11.txt:144-145`). The lock claims fail with the lock removed (`M-H18.txt:186-187`; for M-H19 I rely on the log). The 60 s claim is shown by `M-H22.txt:118`.
- [x] The third claim, one more upload at most, is probed in one fixed order. The log says so and says that the bound itself was not seen failing. I confirm the bound by reading: only one inserted SMS can lack its raise.
- [x] Escape-hatch entries: none.
- [x] Completeness: AC-1 to AC-5 and AC-14 are proved by tests that failed first or under a fault, though not all are listed as runtime claims. No gap that matters.
- [x] No probe wrote into the sibling repository: the evidence names no such path, and the tool writes only to the places above.
- [x] UNVERIFIED (escape-hatch) claims: None. Disclosed as only read: how a real provider that dies behaves, and the half `watermark > 0` of the cure's condition.

## What Was Not Examined

- Nothing was run: no build, test, device or network. Test results are the developer's evidence.
- The plan was read in part (sections 2.2 to 2.9, 11 and 12). The contract verification, plan review and depth check were only searched.
- Of the evidence I read the end state in part and the results of six runs; the rest was searched by pattern. Injected faults were read in the tool, not replayed.
- No vendor's SMS provider was examined, so how likely S-1 is stays open. The quadratic times of S-4 are the depth check's.
- The restore was not reviewed beyond what the earlier reviews and the plan say about its order of writes.

## Phase Completion Report
---
story_id: "U-085"
phase: "security-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-085/review-security.md"
story_status: "in-progress"
current_build_phase: "review"
blockers: 0
warnings: 4
errors: []
notes: "Critical 0, High 0, Medium 1, Low 3, Informational 4. S-1: a store that always announces too many rows stops SMS backup while each run reports success, and U-089 would not report it. No change needed before the commit."
---
