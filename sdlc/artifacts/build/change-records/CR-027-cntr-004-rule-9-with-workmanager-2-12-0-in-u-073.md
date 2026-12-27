---
status: implemented
severity: medium
artifact_type: change-request
requirements: []
design_docs:
  - DES-MODERNIZATION-014
related_stories:
  - U-073
  - BUG-035
  - BUG-049
  - BUG-056
  - BUG-058
tags:
  - change-record
  - modernization
  - cntr-004
  - cntr-007
  - backup-scheduler
  - workmanager
  - cancellation
id: CR-027
title: 'CNTR-MODERNIZATION-004, Rule 9, and two sentences of CNTR-MODERNIZATION-007, amended in place before story U-073 commits WorkManager 2.12.0: the time limit for a run in the foreground, and a cancel that two blocked calls hold up'
type: DCR
domain: change-records
summary: 'Before story U-073 commits WorkManager 2.12.0, CNTR-MODERNIZATION-004, Rule 9, says what changes with it: limit (10), WorkManager stops a run in the foreground when Android''s time limit for a foreground service of the type dataSync is used up, and starts the work again at once; a new limit (11), WorkManager''s own tasks share their threads with the workers, so that on a phone with two cores two blocked calls can hold up a cancel. CNTR-MODERNIZATION-007, Rule 7, follows in two sentences. At the story''s close: the sentences that name a library version, DES-MODERNIZATION-014 (A16, A20, D1, D10, D19, risk 4, PO-3), and close-out edit X-6 of CR-018.'
updated_at: '2026-12-27T03:09:59.509Z'
---

# CR-027: CNTR-MODERNIZATION-004, Rule 9, with WorkManager 2.12.0, before story U-073 commits it

## Metadata

| Field | Value |
|-------|-------|
| **CR Number** | CR-027 |
| **Type** | DCR (Design Correction): the contract says what WorkManager 2.9.1 does; increment W of story U-073 changes that |
| **Severity** | Medium |
| **Status** | Draft, second round (the first review: FAIL on one sentence of a second contract); frontmatter `status` is the record of state |
| **Reported By** | Requirements Analyst, on the orchestrator's instruction (rulings 240 (2), 241 (3), 242 (3), 248) |
| **Date Reported** | 2026-12-26 |
| **Source** | Sprint work: the plan of story U-073, section 10, and its two gates |

**Two parts.** Part 1, nine edits of CNTR-MODERNIZATION-004 (R-1 to R-9) and six of CNTR-MODERNIZATION-007 (M-1 to M-6), is applied now, before session 3 of the story. Part 2 lists what the story's close changes; only the removal of the mark of open code (Z-1, Z-2) is written out. This record changes no code, no test and no story.

"The story" = U-073; "the plan" = `sdlc/artifacts/build/sprints/sprint-025/U-073/plan.md`; CV and DC = `contract-verification.md` and `expert-depth-check.md` beside it. Line numbers are those of `58e6df6c`. **Read here** = read by this record's author in the file named.

---

## Second round (2026-12-26)

Ruling 248 binds this round. The text below is amended in place; this table is the only place that tells old from new.

| Finding | What has changed | Where |
|---|---|---|
| B-1: "No backup waits for a restore." in CNTR-MODERNIZATION-007 | Taken with the review's words, now. Checked against the place: it stands in "Who closes", right behind the thread of a cancelled restore that goes on until its call returns, which is the case of limit (11) | M-4 |
| S-2: the pointer there to Rule 9's limits (9) and (10) | Taken with the review's words, now; the promise for the close is gone | M-5 |
| — (follows from both) | That contract's `change_records`, version line, changelog and status line, in its own way: in place at version 5, "no version step" | M-1, M-2, M-3, M-6 |
| **A mark of open code in CNTR-MODERNIZATION-007?** | **None, for either.** M-4: that no backup waits for a restore for its turn is true with 2.9.1 and 2.12.0; its bracket only says that limit (11) names another wait, and that limit carries its version and the mark K-9. M-5 says which limits are not that contract's; that holds as soon as the limit is written | M-4, M-5 |
| S-1: it takes two blocked calls | Taken in the changelog entry and in the closing note, and in this record's title and summary | R-3, R-7 |
| S-3: the status line of CNTR-MODERNIZATION-004 | Taken | R-8 |
| C-1, C-2, C-3 | Not taken (ruling 248 (3)) | |
| C-4: the head of the accepted limits names the rulings | Taken | R-9 |
| C-5: K-9 says too much does not hold yet | Taken: K-9 names what does not hold | R-3, Z-1 |
| C-6, C-7 | Taken | Part 2, row 5; "Cascade" |
| The observation on a restore at the time limit | Passed on | "Cascade", BUG-058 |
| Scope Concerns 1 to 3 | Ruled as recommended, concern 2 for now | "Scope Concerns" |

**The search for sentences of the same kind** (run in Python over all contracts and designs, across line ends, for the turn and any wait of a backup, a restore or a Skip, for "within 5 s", for what a cancel does at once or ends, and for a stop by the system or of a run in the foreground; each hit in CNTR-MODERNIZATION-005, -006 and -007 and in DES-MODERNIZATION-005 was read in its sentence, of the others those that speak of these subjects):

| Place | Sentence | Judged |
|---|---|---|
| CNTR-MODERNIZATION-007 `:642`, `:696` | The two of this round | Corrected |
| CNTR-MODERNIZATION-007 `:811-816` | A cancelled backup "gives its turn back within 5 s" | Stays: what a test showed, on an unencrypted connection |
| CNTR-MODERNIZATION-005 `:234-236` | The backup "may have to wait until another backup has ended" | Stays: "may", and no word that nothing else holds it up |
| CNTR-MODERNIZATION-006 `:173-190` | The waiting backup; a cancel during the wait gives `CANCELED_BACKUP` | Stays: a state of the screen, no time is named |
| **DES-MODERNIZATION-005 `:395`** | "A restore and a Skip do not wait, and no backup waits for them." In the row "One backup at a time" | **The same kind as B-1.** Meant of the turn, and incomplete in the letter from W on. Not edited: Scope Concern 4 |
| **DES-MODERNIZATION-005 `:532`** | "a cancel closes the run's mail transport …, and the turn is free within 5 s", with a list of what stays accepted | **Incomplete:** the list ends at limit (9). Not edited: Scope Concern 4 |
| DES-MODERNIZATION-005 `:484-492` | "a restore and Skip are outside this rule"; what a cancel does; a stop by the system runs again | Stays: true of the rule, no time is named |
| DES-MODERNIZATION-014 `:1308`, `:1331` | Only work that the user starts asks for a `dataSync` service; no page on Android 16 or 17 lists a change of foreground services | Stays: says nothing of the limit of Android 15 |
| DES-MODERNIZATION-001 `:285` | `dataSync` was chosen because a shorter type would cut long runs | Stays: the choice for Android 14, dated; `dataSync` has a limit of its own since Android 15 |

**No sentence was found that says a system stop of a run in the foreground is ignored,** but for limit (10) and the changelog entry v7 of CNTR-MODERNIZATION-004, which is history.

---

## Finding

### Description

Rule 9 lists ten accepted limits. With WorkManager 2.12.0 one becomes untrue and one is missing:

1. **Limit (10)** says that a stop by the system does not reach a `MANUAL` run in the foreground. 2.12.0 answers Android's time limit for a foreground service of the type `dataSync` and stops every run in the foreground. The old sentence was also narrow for 2.9.1: the stop is ignored too when Android refused the foreground, and `cancel(jobKind)` cancels such a run as well.
2. **No limit says that a cancel itself can wait.** 2.12.0 runs its own tasks on the threads of the workers. With as many blocked calls as threads, a cancel, a stop or a new start waits for one of them.

### Is this a change of meaning for the user?

In two rare cases, yes. A manual backup or a restore that runs for six hours with the app off the screen, on Android 15 or later: today Android ends the app; then the run is stopped and starts again. And on a phone with two cores: "Stop" during a backup and a restore that both wait for the server can take effect later than today. No operation, signature or invariant is touched. (What else changes with 2.12.0 is the plan's section 2.6; it needs no other sentence of this contract before the close.)

### Source of Truth

The library and the platform, as the gates read and ran them; rulings 240 to 242 and 248 in the story's Implementation Notes. Ruling 242 (3) names the two sentences (CV, pass 2, section 2) and the place of limit (11); ruling 248 this round's edits.

### Evidence

| Fact in the limits | Rests on |
|---|---|
| (10) A system stop is ignored for a run that has asked for the foreground, also after a refusal | Read in 2.9.1 and 2.12.0 (CV). Run by DC on both versions, outside the app. Read here in 2.12.0: `Processor.java:202` puts the run into the foreground map before `:205` asks Android; `:240-243` ignores the stop |
| (10) Six hours in 24, off the screen, set back by opening the app; apps that target Android 15 | Read by DC in Android 15's source and by CV in the documentation. Read here: `app/build.gradle:25` targets 35. Not observed |
| (10) Every run in the foreground is stopped, a restore and a Skip included | Read here: `SystemForegroundDispatcher.java:243-256` stops every entry of the type; `BackupWorker.kt:158-160` (`MANUAL`, `SKIP`) and `RestoreWorker.kt:148` ask for the foreground |
| (10) Cancellation, `ENQUEUED`, counted, started again at once | Run by DC in a probe outside the app, with a recording worker and the clock set ahead: a manual backup and a restore started again 23 ms after the stop, attempt 1 |
| (10) Or after WorkManager's wait since the last enqueue | Read by CV; run by nobody |
| (10) The new start is refused the foreground and goes on | Android's refusal read by DC; the app's part read here (`WorkerForeground.kt:44-52`). Run by nobody as one course |
| (10) 2.9.1 does not answer; Android ends the app | Read by DC and CV. Read here: the class files of 2.9.1's service and dispatcher have no `onTimeout`, those of 2.12.0 have it |
| (10) "only" by "Stop", `cancel(jobKind)` or a `REPLACE` | Read here: `WorkManagerScheduler.kt:494-498`, `cancelAll()` cancels `REGULAR` and `CONTENT_TRIGGER` only, `:545-560`, `cancel(jobKind)` maps `MANUAL` |
| (11) Shared threads | Read here: `Configuration.kt:235` and `:242`, both `Dispatchers.Default`; no worker of the app changes its dispatcher, and `App.java:163-165` sets no executor. 2.9.1 made a pool of its own. That `Dispatchers.Default` has one thread for each core and at least two: read by CV |
| (11) A cancel waits | Run by DC outside the app: two blocked runs on two threads, 5.4 s, until one run ended by itself; on four threads 14 ms; 2.9.1 on two threads 28 ms. Not observed on a phone |

---

## Triage

- **Type:** DCR. **Root:** the design layer, two contracts. **Layers affected:** 1.
- **Severity:** Medium. A contract would state the opposite of what the library does. Nothing is lost: an interrupted run starts again.

---

## Impact Analysis

| Layer | Affected | What |
|-------|----------|------|
| Requirements | No | Searched for the type `dataSync`, "foreground service" and "six hours": none speaks of the time limit |
| Design: contracts | Yes | CNTR-MODERNIZATION-004: nine edits. CNTR-MODERNIZATION-007: six, of which two change a sentence of Rule 7 |
| Design: documents | At the close | DES-MODERNIZATION-014; DES-MODERNIZATION-005 by ruling only (Scope Concern 4) |
| Code, tests | No | Story U-073, increment W. No test gates the two limits: they describe the library |
| Stories | No | "Cascade" |

### The versions stay, amended in place

The contract's "Breaking change policy" calls breaking a change of a signature, a `BackupType` value, a `SchedulerState` variant or an invariant, and calls adapter-internal changes non-breaking. It gives no rule for a step without a break; its changelog shows one by use: v5 to v9 each brought new behaviour that the app must have and that tests gate, while corrections and completions stayed in place with the words "no version step" (v7, items 7 and 8; v8 and v9, item 8). **This record is of the second kind:** two accepted limits follow the library below the port; no MUST, operation, invariant or test changes, and the app's code does not change. A step to version 10 would announce behaviour that nobody has to build, and would make the code comments that cite version 9 look old.

**CNTR-MODERNIZATION-007 stays at version 5** for the same reason: its policy asks for a revision at a new operation, a changed signature or a new exception subtype; its corrections by CR-024 and at two closes took no step.

---

## Proposed Change

### How the edits are written

Apply by the text, not by the line. The last line end before a closing fence is not part of the text. R-7 only adds: its old text stays, once. The working copies have CRLF, Git stores LF; the script keeps what it finds. R and Z are CNTR-MODERNIZATION-004, M is CNTR-MODERNIZATION-007.

| File key | Path |
|----------|------|
| `CNTR-004` | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md` |
| `CNTR-007` | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-007-mail-transport.md` |

**The mark of open code,** as CR-026 has it: one note before the changelog (item K-9; K-1 to K-8 are done and gone) and a pointer in the changelog entry. The limits themselves name the WorkManager version of each statement. CNTR-MODERNIZATION-007 needs no mark ("Second round").

### Against the approved sentences

- **Limit (10): word for word** the sentence of CV's second pass.
- **Limit (11): one clause changed.** Approved: "A connect or a read ends at the latest by the time limits above;". Now: "A connect, or a read outside limit (7), ends at the latest by the time limits above;". The approved words said more than the gates' facts: limit (7) of the same rule is a read that no time limit ends, and CV's own finding S2-2 names (6) to (9) among those that have none, or another.
- **The changelog does not repeat the words that session 3 of the plan counts.**

### Part 1: the edits, applied now

**R-1. [CNTR-004] `:21-22` — Frontmatter, `change_records`**
Old:
~~~text
  - CR-026
id: CNTR-MODERNIZATION-004
~~~
New:
~~~text
  - CR-026
  - CR-027
id: CNTR-MODERNIZATION-004
~~~

**R-2. [CNTR-004] `:313` — Versioning, Current version**
Old:
~~~text
- **Current version:** v9 (amended in place by CR-026, 2026-12-26).
~~~
New:
~~~text
- **Current version:** v9 (amended in place by CR-026, 2026-12-26, and by CR-027 on the same day, without a version step).
~~~

**R-3. [CNTR-004] `:318-322` — The mark of open code, and the changelog entry**
Old:
~~~text
(Changelog, v4, item 2); no invariant's clause changes. `status` remains `approved`.

### Changelog

- **
~~~
New:
~~~text
(Changelog, v4, item 2); no invariant's clause changes. `status` remains `approved`.

> **Code not yet at this text (CR-027).** The orchestrator deletes the item when story U-073 closes.
> - **K-9, until increment W of story U-073 is committed:** the app has WorkManager 2.9.1. What Rule 9's limit (10) says of the one stop by the system that reaches a run in the foreground, and of what follows it, does not hold yet: when Android's time limit is used up, Android ends the app. Limit (11) does not arise: WorkManager 2.9.1 has threads of its own for its tasks.

### Changelog

- **v9, the part for WorkManager 2.12.0 — 2026-12-26 (CR-027; story U-073; the orchestrator's rulings 240 to 242 and 248); no version step.** Rule 9: limit (10) names the one stop by the system that reaches a run in the foreground, Android's time limit for a foreground service, and what follows it; limit (11) is new: on a phone with two cores two blocked calls can hold up a cancel, a stop or a new start. There are eleven accepted limits now. Two sentences beside them are more exact: which runs are ordinary jobs, and that a restore and a `SKIP` have no part in the turn. No operation, signature, `BackupType` value, `SchedulerState` variant or invariant changes, and nothing that the app must do. Not in the code until increment W of story U-073 is committed (the note of open code, K-9).
- **
~~~

**R-4. [CNTR-004] `:357` — Rule 9, limit (10)**
Old:
~~~text
(10) A stop by the system does not reach a `MANUAL` run in the foreground: WorkManager ignores it (read in 2.9.1). Such a run is cancelled only by "Stop" on the screen or by a `REPLACE`.
~~~
New:
~~~text
(10) A stop by the system does not reach a `MANUAL` run that has asked for the foreground, also when Android refused the request: WorkManager ignores it (read in 2.9.1 and 2.12.0). One stop does, with WorkManager 2.12.0. On Android 15 and later, for an app that targets that level, as this one does, the foreground services of the type `dataSync` may run for six hours in total within 24 hours while the app is off the screen; opening the app sets the time back (read in Android 15's source and documentation, not observed). When the time is used up, WorkManager stops every run in the foreground, a restore and a Skip included: the run's job is cancelled, it ends as a cancellation, the work goes back to `ENQUEUED`, the start has counted as an attempt, and the work is started again at once (run in a probe outside the app), or, if its last enqueue was only moments ago, when WorkManager's wait after that enqueue is over (read). While the app is off the screen Android refuses the foreground to that new start, and the run goes on without its notification and without the protection of a foreground service (read; run by nobody). (WorkManager 2.9.1 did not answer Android at all, and Android then ended the app; read.) Otherwise such a run is cancelled only by "Stop" on the screen, by `cancel(jobKind)` or by a `REPLACE`.
~~~

**R-5. [CNTR-004] `:357` — Rule 9, the sentence on every other run, and limit (11) behind it**
Old:
~~~text
Every other run is an ordinary job; a stop by the system, when it comes, cancels it and so closes its transports. **The owner's remedy:**
~~~
New:
~~~text
Every other run of this rule's four types is an ordinary job; a stop by the system, when it comes, cancels it and so closes its transports. (11) With WorkManager 2.12.0 its own tasks share their threads with the workers, one thread for each processor core and at least two. On a phone with two cores a backup and a restore that both wait for the mail server hold both: a cancel, a stop or a new start is carried out only when one of the calls returns, and the 5 s count from then. A connect, or a read outside limit (7), ends at the latest by the time limits above; a call that has none can hold the cancel up for as long as it lasts (read; on two threads a probe outside the app saw a cancel wait for 5.4 s; not observed on a phone). **The owner's remedy:**
~~~
Why the first sentence changes: limit (10) now names a restore and a Skip in the foreground right before it, and "every other run" would call them ordinary jobs.

**R-6. [CNTR-004] `:357` — Rule 9, last sentence**
Old:
~~~text
A restore neither waits nor is waited for; `SKIP` likewise.
~~~
New:
~~~text
For a turn, a restore neither waits nor is waited for; `SKIP` likewise.
~~~
Why: by limit (11) a new start can wait until a restore's call returns. The rule is about the turn, and stays.

**R-7. [CNTR-004] `:504` — Notes, the last bullet; a new one behind it**
Old:
~~~text
Sentences rest on working assumptions of story U-089 that the product owner has not answered (WA-1 to WA-5); each says so. See the Changelog, v9.
~~~
New:
~~~text
Sentences rest on working assumptions of story U-089 that the product owner has not answered (WA-1 to WA-5); each says so. See the Changelog, v9.
- **Amended 2026-12-26 by CR-027 (v9, in place):** what changes with WorkManager 2.12.0 (Rule 9): a run in the foreground is stopped when Android's time limit for it is used up (limit (10)), and on a phone with two cores two blocked calls can hold up a cancel (limit (11)); eleven accepted limits now. See the Changelog, v9, the part for WorkManager 2.12.0.
~~~

**R-8. [CNTR-004] `:496` — Notes, the status line**
Old:
~~~text
approved (v9 amended in place by CR-026; v8
~~~
New:
~~~text
approved (v9 amended in place by CR-026 and by CR-027; v8
~~~

**R-9. [CNTR-004] `:357` — Rule 9, the head of the accepted limits**
Old:
~~~text
**Accepted limits (rulings 208 to 211, 213 and 215; they
~~~
New:
~~~text
**Accepted limits (rulings 208 to 211, 213 and 215, and for (10) and (11) also 240 to 242 and 248; they
~~~

**M-1. [CNTR-007] `:16-17` — Frontmatter, `change_records`**
Old:
~~~text
  - CR-025
id: CNTR-MODERNIZATION-007
~~~
New:
~~~text
  - CR-025
  - CR-027
id: CNTR-MODERNIZATION-007
~~~

**M-2. [CNTR-007] `:347` — Versioning, Current version**
Old:
~~~text
- **Current version:** v5 (amended in place by CR-025, 2026-12-26).
~~~
New:
~~~text
- **Current version:** v5 (amended in place by CR-025, 2026-12-26, and by CR-027 on the same day, without a version step).
~~~

**M-3. [CNTR-007] `:352-354` — Changelog**
Old:
~~~text
### Changelog

- **v5 — 2026-12-26 (CR-025;
~~~
New:
~~~text
### Changelog

- **v5, two sentences of Rule 7 on CNTR-MODERNIZATION-004's Rule 9 — 2026-12-26 (CR-027; story U-073; the orchestrator's ruling 248 (1)); no version step.** "Who closes" says that no backup waits for a restore for its turn, and points to a wait of another kind, which that rule names in its new limit (11). The head of the known gaps names limit (11) among the limits that are not this contract's. No operation, signature or exception mapping changes, and no duty of the producer or of the engine.
- **v5 — 2026-12-26 (CR-025;
~~~

**M-4. [CNTR-007] `:642` — Rule 7, "Who closes", last sentence**
Old:
~~~text
     them. No backup waits for a restore.
~~~
New:
~~~text
     them. For its turn no backup waits for a restore (CNTR-MODERNIZATION-004, Rule 9; that
     rule's limit (11) names a wait of another kind).
~~~

**M-5. [CNTR-007] `:696-697` — Rule 7, the head of the known gaps**
Old:
~~~text
That rule's limits (9) and (10)
     (a call outside the mail transport; who can cancel a run) are not this contract's. A close
~~~
New:
~~~text
That rule's limits (9) to (11)
     (a call outside the mail transport; who can cancel a run; the threads that WorkManager
     shares with the workers) are not this contract's. A close
~~~

**M-6. [CNTR-007] `:1049` — Notes, the status line**
Old:
~~~text
and what Rule 6 says of a refusal). Status: approved.
~~~
New:
~~~text
and what Rule 6 says of a refusal) and in place per CR-027 (two sentences of Rule 7 on limit (11) of CNTR-MODERNIZATION-004's Rule 9). Status: approved.
~~~

### Part 2: for the close of story U-073

**An addition to this record writes these as exact old and new texts at the close,** against what was built and observed, as CR-025 and CR-026 did. Each has its condition.

| # | Place | Today | Becomes | Condition |
|---|-------|-------|---------|-----------|
| 1 | CNTR-004, "A message the mail server refuses": the data of a failure | "read in the class files of WorkManager 2.9.1" | Read in 2.9.1 and 2.12.0 | W committed with 2.12.0 |
| 2 | The same bullet: the probe of the data class | 79, 298, 698, 696 bytes with 2.9.1 | The figures stay as run; added: with 2.12.0 at most 692 (run by CV) | As 1 |
| 3 | The same bullet, end: "(the story's reading of 2.9.1)". **Not in the plan's list** | 2.9.1 | The addition reads it in 2.12.0 and says so, or it stays as a dated reading | As 1 |
| 4 | CNTR-004, "One notification after a day": "WorkManager 2.9.1's own reckoning"; "class files of WorkManager 2.9.1 and androidx.core 1.9.0"; "read in 2.9.1 for earlier stories, not again" | Three places | The reckoning was run with 2.9.1, its formula read again in 2.12.0; equal retries and the stopped run's result read in 2.12.0; the resolved version of androidx.core | As 1; androidx.core from the evidence of W's release classpath (expected 1.13.1) |
| 5 | The same bullet, limit (1): what never starts | A list without this case | Added: a worker that cannot be created (WorkManager 2.12.0 records it and writes one line in the log), and a start that is held up by blocked calls (Rule 9, limit (11)) | As 1 |
| 6 | CNTR-004, "A cancel and a system stop end differently": **X-6 of CR-018** | "These states are read in the library, not observed on a device; story U-073 observes them." | X-6's text, but for the stop `ENQUEUED` is **concluded from the attempt count and not read** (ruling 241 (2)) | IC-7 passed in all three cases. A case not observed is named in the sentence. Another state: no X-6, a change record of its own |
| 7 | DES-MODERNIZATION-014, D1, second table: `androidx.core:core` 1.12.0 | WorkManager 2.12.0 | Dated note: resolved is 1.13.1 from increment L on, through `savedstate`. The addition also looks at A12, which quotes 1.12.0 | The evidence of L and W |
| 8 | DES-MODERNIZATION-014, D10, row WorkManager | "**Nothing stated** about the `SystemForegroundService` manifest entry, … `ForegroundInfo` …" | Dated note: the notes of 2.10.0-alpha03 name the time-out of "data sync" foreground workers | None |
| 9 | DES-MODERNIZATION-014: A16, D19 (row S4), risk 4, PO-3; **and D10, "Database" (`:1175`), not in the plan's list** | "unknown", "possible" | Dated note: rollback cost "none" (the plan, 2.7) | Step W.3 confirmed it in the resolved artifact |
| 10 | DES-MODERNIZATION-014: A20; **and D10, F-1 (`:1156`), not in the plan's list** | "not verifiable here" | Dated note: read; `setProgress` awaits a future, and the wait can be cancelled | The six mutations caught at W |
| 11 | CNTR-004: the mark of open code | R-3 | **Z-1 and Z-2, below** | Their table |

**Stays:** "(Read in WorkManager 2.9.1 and 2.12.0.)" in "What the worker does when its job is cancelled" (it stands once; the plan says twice); the changelog entry v7 and the note of CR-023, which say "ten"; the old versions that the plan's section 10 names as history.

**Z-1. [CNTR-004] The note of open code**
Old:
~~~text
> **Code not yet at this text (CR-027).** The orchestrator deletes the item when story U-073 closes.
> - **K-9, until increment W of story U-073 is committed:** the app has WorkManager 2.9.1. What Rule 9's limit (10) says of the one stop by the system that reaches a run in the foreground, and of what follows it, does not hold yet: when Android's time limit is used up, Android ends the app. Limit (11) does not arise: WorkManager 2.9.1 has threads of its own for its tasks.

### Changelog
~~~
New:
~~~text
### Changelog
~~~

**Z-2. [CNTR-004] The pointer in the changelog entry**
Old:
~~~text
Not in the code until increment W of story U-073 is committed (the note of open code, K-9).
~~~
New:
~~~text
Story U-073 brought WorkManager 2.12.0 into the code; it is done.
~~~

| Edit | Condition | Shown by |
|------|-----------|----------|
| **Z-1** | Increment W is committed and stands in the story's end commit | `git grep -n "androidx.work:work" HEAD -- app/build.gradle` shows 2.12.0 twice and 2.9.1 not at all |
| **Z-2** | As Z-1, and the story is done | The story's `status` |

---

## Order of application

1. The review of this record (its second round is the last, ruling 248); then `apply`, the commit of the two contracts and this record, `status: implemented`. **Before session 3 of the story:** its opening check looks for exactly this.
2. Session 3, increment W. If W is not committed, the contracts stay true, CNTR-MODERNIZATION-004 through its mark; if W is given up, a correction takes the edits back.
3. At the close: the addition for rows 1 to 10, then Z-1 and Z-2, all together.

---

## Applier's check

### The script

Standard library only. It reads the edits from this record. Save it as `cr027.py` in a folder outside every repository and run it from there. `apply` and `close` write only if nothing is bad, and all their documents or none: each new text goes to a file beside its document first, and if a replacement fails, those already replaced are put back.

~~~python
"""CR-027 applier. Usage, from a folder outside every repository:
   python -I -X utf8 -B cr027.py <root> check|apply|applied|closeout|close [record [CNTR-004=<blob>]]
check:    each old text stands once in its document; the edits in memory, both ways round; blobs; the close-out simulated. Writes nothing.
apply:    the same; writes both documents, or none if anything is bad.   applied: reads them back.
closeout: Z-1 and Z-2 in memory; CNTR-004 must have its blob after apply (LF form), or the one given.   close: writes CNTR-004."""
import hashlib, os, re, sys
MODES = ('check', 'apply', 'applied', 'closeout', 'close')
here = os.path.abspath(os.getcwd())
while True:
    if os.path.exists(os.path.join(here, '.git')): sys.exit('stop: the current directory is inside a repository')
    if os.path.dirname(here) == here: break
    here = os.path.dirname(here)
if len(sys.argv) < 3 or sys.argv[2] not in MODES: sys.exit(__doc__)
root, mode = sys.argv[1], sys.argv[2]
REC = 'sdlc/artifacts/build/change-records/CR-027-cntr-004-rule-9-with-workmanager-2-12-0-in-u-073.md'
ADDS = ('R-7',)    # only adds: its old text stays
# document -> stage -> LF form, working copy with CRLF; the close-out does not touch CNTR-007
BLOB = {
    'CNTR-004': {'start': ('aeaed3f62ff5e11065e74adab5f962976176ae10', '606a593076d5599087f36e438b3b7bf8d1fe43a4'),
                 'end':   ('79de615ef832ce7d708305b6fe06e4aab470b325', '2dd5eac91584a0b4d89b2447f9e794de0123897d'),
                 'close': ('cf46d32810b3e58231b754485aa09fd05ec51ac4', 'fe544a372abb2c11c95af4dbef3d16ccd3c1f381')},
    'CNTR-007': {'start': ('4ff4d2114cf089437510ba73122473b615b741f0', '5afefa011ce555c4b8a2bfcfca2ae4c84d8ca8dc'),
                 'end':   ('f5470a3e2a51b4c6186a255139851bc5437ccad8', '75c5d1c0e5057e3562ebe4da7d2ec3e332a86666')}}
BLOB['CNTR-007']['close'] = BLOB['CNTR-007']['end']
# document, text -> how often it stands at the start, after the edits, after the close-out
COUNT = [
    ('CNTR-004', 'WorkManager ignores it (read in 2.9.1).', 1, 0, 0),                # session 3 of the plan: 0
    ('CNTR-004', 'its own tasks share their threads with the workers', 0, 1, 1),     # session 3 of the plan: 1
    ('CNTR-004', 'Code not yet at this text', 0, 1, 0),                              # the four marks of open code
    ('CNTR-004', 'until increment W of story U-073 is committed', 0, 2, 0),
    ('CNTR-004', 'the note of open code', 0, 1, 0),
    ('CNTR-004', 'These states are read in the library, not observed on a device; story U-073 observes them.', 1, 1, 1),    # CR-018, X-6
    ('CNTR-004', 'two blocked calls can hold up a cancel', 0, 2, 2),
    ('CNTR-004', '- **Current version:** v9 ', 1, 1, 1),
    ('CNTR-007', '- **Current version:** v5 ', 1, 1, 1),
    ('CNTR-007', 'No backup waits for a restore', 1, 0, 0),
    ('CNTR-007', "limits (9) and (10)", 1, 0, 0),
    ('CNTR-007', 'until increment W', 0, 0, 0)]                                      # no mark of open code there
COUNT += [(k, s, a, b, b) for k in BLOB for s, a, b in (('\nstatus: approved\n', 1, 1), ('\n  - CR-027\n', 0, 1))]
bad = 0
def raw(p):
    with open(p, 'rb') as f: return f.read().decode('utf8')
def lf(t): return t.replace('\r\n', '\n')
def blob(t): b = t.encode('utf8'); return hashlib.sha1(b'blob %d\0' % len(b) + b).hexdigest()
def test(ok, *what):
    global bad
    bad += not ok
    print('ok ' if ok else 'BAD', *what)
def do(docs, edits, show):
    first, docs = {k: lf(t) for k, t in docs.items()}, dict(docs)
    for i, k, o, n in edits:
        t = docs[k]
        s, b, was = first[k].count(o), lf(t).count(o), lf(t).count(n)
        m = re.search('\r?\n'.join(re.escape(l) for l in o.split('\n')), t)
        if m:
            j = t.find('\n', m.start())
            t = docs[k] = t[:m.start()] + n.replace('\n', '\r\n' if j > 0 and t[j - 1] == '\r' else '\n') + t[m.end():]
        a = lf(t).count(o), lf(t).count(n)
        good = s == b == 1 and was == o.count(n) and a == (n.count(o), 1)
        if show or not good: test(good, i, k, 'old at start %d, before %d; new before %d; old after %d, new after %d' % ((s, b, was) + a))
    return docs
def state(docs, stage):
    for k, t in docs.items():
        want = BLOB[k][stage]
        test(blob(lf(t)) == want[0], k, stage, 'blob, LF form', blob(lf(t)))
        if t.count('\n') == t.count('\r\n'): test(blob(t) == want[1], k, stage, 'blob, working copy', blob(t))
        else: print('    ', k, stage, 'no CRLF throughout; working copy not compared')
def counts(docs, stage):
    for row in COUNT:
        n = lf(docs[row[0]]).count(row[1])
        test(n == row[2 + ('start', 'end', 'close').index(stage)], row[0], stage, 'count %d of %r' % (n, row[1][:60]))
def store(docs):
    """Each new text goes to a file beside its document; the documents are replaced only when all are written.
    If a replacement fails, those already replaced are put back from what was read before."""
    global bad
    before, done, failed = {}, [], None
    try:
        for k in docs:
            with open(paths[k], 'r+b') as f: before[k] = f.read()    # fails here if the document cannot be written
            with open(paths[k] + '.cr027-new', 'wb') as f: f.write(docs[k].encode('utf8'))
        for k in docs:
            os.replace(paths[k] + '.cr027-new', paths[k])
            done.append(k)
    except OSError as e:
        failed, back = e, []
        for k in done:
            try:
                with open(paths[k], 'wb') as f: f.write(before[k])
                back.append(k)
            except OSError: pass
        bad += 1
        print('BAD writing failed (%s). Replaced before: %s; put back: %s' % (type(e).__name__, ' '.join(done) or 'none', ' '.join(back) or 'none'))
        if len(back) < len(done): print('    Restore the documents from Git and run again.')
    finally:
        for k in docs:
            if os.path.exists(paths[k] + '.cr027-new'): os.remove(paths[k] + '.cr027-new')
    if failed: return
    for k in docs: print('written:', k, 'new blob, LF form', blob(lf(docs[k])), '; working copy', blob(docs[k]))
rec = lf(raw(sys.argv[3] if len(sys.argv) > 3 else os.path.join(root, REC)))
given = dict(a.split('=', 1) for a in sys.argv[4:]).get('CNTR-004')
path_rows = re.findall(r'^\| `(CNTR-\d+)` \| `(sdlc/[^`]+)` \|', rec, re.M)
paths = {k: os.path.join(root, p) for k, p in path_rows}
rows = re.findall(r'^\*\*([RMZ]-\d+)\. \[(CNTR-\d+)\][^\n]*\*\*\nOld:\n~~~text\n(.*?)\n~~~\nNew:\n~~~text\n(.*?)\n~~~$', rec, re.M | re.S)
terms = re.findall(r'^\| \*\*(Z-\d+)\*\* \| (.+?) \| (.+?) \|$', rec, re.M)
edits, close = [r for r in rows if r[0][0] != 'Z'], [r for r in rows if r[0][0] == 'Z']
names = ['R-%d' % i for i in range(1, 10)] + ['M-%d' % i for i in range(1, 7)] + ['Z-1', 'Z-2']
test(len(path_rows) == 2 and sorted(paths) == sorted(BLOB) and [r[0] for r in rows] == names and [t[0] for t in terms] == ['Z-1', 'Z-2']
     and all(r[1] == ('CNTR-007' if r[0][0] == 'M' else 'CNTR-004') for r in rows),
     '2 paths, 9 + 6 edits, 2 close-out edits with a condition each, found in the record')
if bad: sys.exit(1)
docs = {k: raw(p) for k, p in paths.items()}
if mode in ('closeout', 'close'):
    now = blob(lf(docs['CNTR-004']))
    test(now == (given or BLOB['CNTR-004']['end'][0]), 'CNTR-004 as expected before the close-out; blob, LF form', now)
    out = do(docs, close, True)
    test(do(docs, close[::-1], False) == out, 'reverse order gives the same text')
    if given: print('after the close-out, LF form', blob(lf(out['CNTR-004'])))
    else: state(out, 'close'); counts(out, 'close')
    for i, must, shows in terms: print('condition', i + ':', must, '|| shown by:', shows)
    if mode == 'close' and not bad: store({'CNTR-004': out['CNTR-004']})
elif mode == 'applied':
    for i, k, o, n in edits: test((lf(docs[k]).count(o), lf(docs[k]).count(n)) == (n.count(o), 1), i, k, 'old text gone (R-7: stays), new text once')
    state(docs, 'end'); counts(docs, 'end')
else:
    state(docs, 'start'); counts(docs, 'start')
    test(all((n.count(o) == 1) == (i in ADDS) for i, k, o, n in edits), 'only R-7 keeps its old text')
    out = do(docs, edits, True)
    test(do(docs, edits[::-1], False) == out, 'reverse order gives the same texts')
    state(out, 'end'); counts(out, 'end')
    done = do(out, close, True)
    state(done, 'close'); counts(done, 'close')
    if mode == 'apply' and not bad: store(out)
print('mode', mode, 'edits', len(edits), 'close-out', len(close), 'bad', bad)
sys.exit(1 if bad else 0)
~~~

**To apply:** `python -I -X utf8 -B cr027.py <repository root> apply`. **At the close:** the addition's own edits come first and change the blob; Z-1 and Z-2 then run with `close <record> CNTR-004=<blob>`, or the addition's script takes them in.

### The blobs

`git hash-object <path>` gives the LF form, `git hash-object --no-filters <path>` the working copy.

| Document | State | LF form | Working copy (CRLF) |
|----------|-------|---------|---------------------|
| CNTR-MODERNIZATION-004 | Start (`58e6df6c`) | `aeaed3f62ff5e11065e74adab5f962976176ae10` | `606a593076d5599087f36e438b3b7bf8d1fe43a4` |
| | **After `apply`** | `79de615ef832ce7d708305b6fe06e4aab470b325` | `2dd5eac91584a0b4d89b2447f9e794de0123897d` |
| | After `close`, without rows 1 to 10 | `cf46d32810b3e58231b754485aa09fd05ec51ac4` | `fe544a372abb2c11c95af4dbef3d16ccd3c1f381` |
| CNTR-MODERNIZATION-007 | Start (`58e6df6c`) | `4ff4d2114cf089437510ba73122473b615b741f0` | `5afefa011ce555c4b8a2bfcfca2ae4c84d8ca8dc` |
| | **After `apply`,** and after `close` | `f5470a3e2a51b4c6186a255139851bc5437ccad8` | `75c5d1c0e5057e3562ebe4da7d2ec3e332a86666` |

### The output

On fresh copies of both documents as `58e6df6c` has them, with CRLF line ends, outside every repository; and `check` on the repository, which writes nothing. Second round, with the script as it stands.

| Call | Result |
|------|--------|
| `check`, on a copy and on the repository | `mode check edits 15 close-out 2 bad 0` |
| `apply` | `written: CNTR-004 new blob, LF form 79de615ef832ce7d708305b6fe06e4aab470b325 ; working copy 2dd5eac91584a0b4d89b2447f9e794de0123897d`; `written: CNTR-007 new blob, LF form f5470a3e2a51b4c6186a255139851bc5437ccad8 ; working copy 75c5d1c0e5057e3562ebe4da7d2ec3e332a86666`; `bad 0`; `git hash-object --no-filters` agrees |
| Session 3's two counts, on the applied copy | `old-limit-10 0 limit-11 1`; the words of limit (11) stand exactly once in the whole contract |
| `applied` | `bad 0` |
| `check` and `apply` a second time | exit 1, 50 `BAD` lines each, nothing written |
| `closeout`, `close` | `bad 0`; `close` writes CNTR-MODERNIZATION-004 only |
| `close` a second time | exit 1, nothing written |
| `closeout` on CNTR-MODERNIZATION-004 with a further change | exit 1; with its blob given as `CNTR-004=<blob>`: `bad 0` |
| `apply` with the second document read-only | exit 1, `BAD writing failed (PermissionError). Replaced before: none; put back: none`; both blobs those of the start, no file left beside them |
| `apply` with the second replacement made to fail | exit 1, `Replaced before: CNTR-004; put back: CNTR-004`; both blobs those of the start, no file left |

---

## A reading of Rule 9 as amended

Read as a whole on the applied copy, with Rules 4b, 7 and 8, INV-3 and Error Handling beside it.

1. **"Its turn is free within 5 s of the cancel"** and Rule 7 count from the moment the run's job is cancelled. Limit (11) says when that moment comes late. No contradiction.
2. **"(by "Stop" …, or by a stop of the system that reaches the run)"** in "Giving the turn back" covers the new stop of limit (10): the job is cancelled, so a backup's transports are closed after the grace. A restore's are not (Rule 7).
3. **"A cancel ends (7) and (8)"** in the part on runs without a cancel holds once the cancel is carried out; limit (11) says what can hold it up.
4. **"In these cases the turn stays taken for longer"** holds for (11). At limit (10)'s stop the turn is given back; the new start waits for its turn like any other.
5. **INV-3** gives a start after a system stop WorkManager's own wait; limit (10) says the same ("at once", or when that wait is over).
6. **Error Handling, "A cancel and a system stop end differently"** already lists "time limit" as a stop that is not terminal, goes back to `ENQUEUED` and counts as an attempt. Its accepted limit (four stops, then the first mail failure is final) now holds for a manual backup and a restore in the foreground too; no word changes.
7. **"After a stop by the system, which leaves no wake lock":** true of ordinary jobs, which is what the sentence is about. At limit (10)'s stop WorkManager lets its wake lock go with the last run in the foreground and takes one again at the new start, before it asks Android (read here, `Processor.java:198-201`, `:409-413`). The sentence says that the close "can" come later; it stays.
8. **"The owner's remedy"** speaks of limits that end only with the process: (11) is one when the blocked call is.
9. **The heads "At a cancel", "At the end of a run", "Outside the mail transport"** do not name (11), which is about all calls; it says so itself.
10. **CNTR-MODERNIZATION-007, Rule 7,** agrees with Rule 9 after M-4 and M-5: the turn is Rule 9's, the eight known gaps are its limits (1) to (8), and the other three are named as not that contract's.

---

## Cascade

| Who reads Rule 9 next | What this record means for it |
|---|---|
| Story U-073 | Session 3 may open after the commit. Its addendum on the six hours ("is not known") is answered by limit (10), by reading and a probe |
| BUG-035, item 1 | Another app can start a manual backup through the main screen. Limit (10) says who can cancel such a run; with 2.12.0 also Android's time limit |
| BUG-056 | It gathers limits (1) to (8) and says that for a manual backup only "Stop" ends states 6 and 7: the time limit does too, once, after six hours. Limit (11) is one more reason for its watchdog: a call that never returns can also hold up "Stop" |
| The later story on targetSdk 37 | Limit (10) holds for an app that targets Android 15 or a later level. Whether Android 16 or 17 changed the time limit is to be read there; this record rests on Android 15 |
| BUG-054, BUG-058 | They cite "a restore neither waits for a backup nor is waited for": still the rule, for the turn (R-6, M-4). For BUG-058, from the review: at Android's time limit WorkManager starts a restore again without waiting for the old thread, and a restore's transport is not closed, so the two can overlap; the old one can still import the one message it was fetching, behind the check for a message that is already there (reasoned; run by nobody) |
| The follow-up on comments that the plan's section 10 names | `WorkerForeground.kt:31`, "the run continues as ordinary background work", contradicts limit (10): WorkManager still counts a refused run as one in the foreground |

The orchestrator writes the addenda; no work item is edited here. Searched in designs, requirements and contracts: the limits by number, "waited for", `dataSync`, "foreground service", "six hours". The first round found the pointer in CNTR-MODERNIZATION-007 and passed over the sentence of B-1; the second search and all it found stand under "Second round".

---

## Scope Concerns

**1 to 3 are ruled as recommended (ruling 248 (2)), concern 2 for now and not for the close. 4 is new.**

| # | Concern | Options | Recommendation |
|---|---------|---------|----------------|
| 1 | **Three wordings go beyond ruling 242 (3):** the clause on limit (7) in (11); "of this rule's four types" (R-5); "For a turn" (R-6). The plan says that the sentence on every other run "stays where it is": it does, with four words more | (a) as written; (b) the approved words alone, which leaves three sentences that the limits contradict | (a) |
| 2 | **CNTR-MODERNIZATION-007 `:696`,** "That rule's limits (9) and (10) (…) are not this contract's", does not know limit (11). Incomplete, not untrue | (a) with the close-out, one clause; (b) now | Ruled: now (M-5) |
| 3 | **Three places for the close are not in the plan's list** (Part 2, rows 3, 9 and 10), and A12 may need the note of row 7 | (a) the addition takes them; (b) left as history | (a) |
| 4 | **DES-MODERNIZATION-005 has two places of the same kind** (`:395`, `:532`; "Second round", the search). Both speak of Rule 9 and point to it; neither orders the code to do anything that it does not do. The document is not among those that ruling 248 names | (a) at the close, with the rows for the other design: "for a turn" in `:395`, and a dated note at `:532` that Rule 9 has eleven limits; (b) now, by a third document in the script; (c) left as they are | (a) |

---

## Not verified

1. **On a device: nothing** of the two limits. The plan's device step does not reach them.
2. **What follows if Android lets the service start and refuses only its type.** Not known. DC names a case (an app that the owner has exempted from battery limits) and reads that WorkManager logs it, goes on and still counts the run as one in the foreground.
3. **Not read here, taken from the gates:** Android's source and documentation; that WorkManager reckons the wait from the last enqueue; the probes, whose workers were stand-ins for the app's. That a device maker can change the six hours is general knowledge.
4. **2.9.1** was looked at here only for the presence of two names in its class files.
5. Rows 1 to 10 of Part 2 are the plan's findings; only the places in the contract and the design were looked up.
6. **Second round:** CNTR-MODERNIZATION-007 was read in its head, Versioning, Rule 7 up to the first known gap, parts of "What was shown" and the Notes, and searched elsewhere; the other contracts and the designs were searched, and read where a hit stands. A sentence that no search word meets is not ruled out. The restore's overlap (Cascade, BUG-058) is the review's reasoning and was not read again.

---

## Artifacts Consulted

| Artifact | Used for |
|----------|----------|
| `sdlc/artifacts/build/sprints/sprint-025/U-073/plan.md` (blob `3c4d8c61…`) | Amendments A1 and A2, 2.6, 2.7, 3.1, session 3, sections 10 and 11 |
| `contract-verification.md` (`e447341c…`), `expert-depth-check.md` (`ddc03584…`) beside it | The approved sentences; what was read and run |
| `sdlc/artifacts/build/sprints/sprint-025/U-073-runtime-libraries-latest-stable.md` | Rulings 240 to 248; IC-7; the addendum on the six hours |
| `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md` (`aeaed3f6…`) | Edited |
| `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-007-mail-transport.md` | Edited (`4ff4d211…`) |
| `sdlc/artifacts/design/modernization/DES-MODERNIZATION-014-toolchain-runtime-libraries-platform-level-design.md` (`fed55dda…`) | The places of rows 7 to 10 |
| `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-005-backup-broadcast.md`, `CNTR-MODERNIZATION-006-sync-state-repository.md`; `sdlc/artifacts/design/modernization/DES-MODERNIZATION-005-workmanager-scheduler-design.md` and the other designs | The search of the second round |
| `CR-018` (X-6), `CR-024` (no version step), `CR-026` (form and script) under `sdlc/artifacts/build/change-records/` | The model |
| `sdlc/artifacts/stories/BUG-035-…`, `BUG-056-…` | Cascade |
| WorkManager 2.12.0's sources and class files, 2.9.1's class files (local Gradle cache); `BackupWorker.kt`, `RestoreWorker.kt`, `WorkerForeground.kt`, `WorkManagerScheduler.kt`, `app/build.gradle` | "Evidence" |

---

## Execution and Closure

Written by the orchestrator when the edits are applied and when the story closes.

---

## Review (2026-12-26)

**Verdict: FAIL.** One Blocker, three Shoulds, seven Coulds, two Observations. One pass. The two limits themselves are right: each clause of (10) and (11) was held against what the gates read or ran and, where the source was at hand, against WorkManager 2.12.0's own files, and none is untrue. The author's change of one clause in (11), R-5, R-6 and "no version step" are right. The Blocker lies outside the seven edits: CNTR-MODERNIZATION-007 has the sentence that R-6 corrects here, and this record does not name it. Its cure is one sentence.

Short names as in this record. "The plan" is that of story U-073. The reviewer has no shell: the script was read and not run.

### Blockers

| # | Place | Finding | Expected words |
|---|-------|---------|----------------|
| B-1 | CNTR-MODERNIZATION-007, Rule 7, "Who closes", `:642`; "Impact Analysis"; "Cascade", its last paragraph | **"No backup waits for a restore." becomes untrue with limit (11), for the reason that R-6 gives for the same statement in CNTR-MODERNIZATION-004, and no place of this record names it.** "Cascade" says that the search found only the pointer at `:696`. The sentence right before it gives the case: "the thread of a cancelled restore goes on until its call returns". A restore that was cancelled in a waiting call and one that was started after it hold both threads of a phone with two cores; the start of a backup then waits until a restore's call returns (by reading; run by nobody). The contract verification's "nothing in -007 becomes untrue" is of its first pass, which searched that contract and did not read it in full | "For its turn no backup waits for a restore (CNTR-MODERNIZATION-004, Rule 9; that rule's limit (11) names a wait of another kind)." It is true with 2.9.1 and with 2.12.0, so it can be applied now and needs no mark of open code. If it goes to the close instead, it needs a row in Part 2, and the sentence is untrue from W's commit until then: "To be ruled", 1 |

### Shoulds

| # | Edit | Finding | Expected words |
|---|------|---------|----------------|
| S-1 | R-3 (the changelog entry); R-7 | **"on a phone with two cores a blocked call can hold up a cancel": it takes two.** With one blocked call the second thread carries the cancel out. Limit (11) says "hold both", the depth check ran two blocked runs on two threads, and ruling 241 (3) has "two blocked calls" | R-3: "on a phone with two cores two blocked calls can hold up a cancel, a stop or a new start". R-7: "on a phone with two cores two blocked calls can hold up a cancel (limit (11))" |
| S-2 | Part 2; "Order of application", step 3 | **The pointer in CNTR-MODERNIZATION-007 `:696` is promised for the close and is not in the list.** "Impact Analysis" and Scope Concern 2 put it there; the table has no row and no condition for it, and step 3 takes "rows 1 to 10" | Best together with B-1, now: "That rule's limits (9) to (11) (a call outside the mail transport; who can cancel a run; the threads that WorkManager shares with the workers) are not this contract's." Otherwise a row of its own, with the condition "W committed", and step 3 and the table of blobs count it |
| S-3 | An eighth edit is missing: CNTR-MODERNIZATION-004, Notes, `:496` | **The status line lists every amendment in place and will not list this one:** "approved (v9 amended in place by CR-026; v8 amended in place by CR-025; v7 amended in place by CR-023 and corrected in place by CR-024; …". CR-024, the model for "no version step", is named there | "approved (v9 amended in place by CR-026 and by CR-027; v8 amended …". The old words stand once in the contract (searched) |

### Coulds

| # | Edit | Finding | Proposed |
|---|------|---------|----------|
| C-1 | R-4, first sentence | "WorkManager ignores it (read in 2.9.1 and 2.12.0)" says less than is known: the depth check ran it on both versions, after a refused request (its pass 2, section 2) | "(read in 2.9.1 and 2.12.0, and run on both in a probe outside the app)". Session 3's count of the old words stays 0 |
| C-2 | R-5, limit (11), "only when one of the calls returns" | True as a condition, but the return alone is not always enough. The thread is free when the run suspends, and some calls follow each other without that: in a backup the opening of the folder and the upload (`BackupWorker.kt:459-461`; the next suspension is `setProgress`, `:486`), in a restore the opening and the listing of both folders (`RestoreWorker.kt:235-244`). The check for a cancellation between them does not help, because the job is not cancelled yet | "…is carried out only when one of the calls has returned and its run makes no further call right behind it, and the 5 s count from then" |
| C-3 | R-5, limit (11), "a read outside limit (7)" | Right against limit (7), and better than the approved words. But limit (7) is "a read under way on an encrypted or a compressed connection", and an encrypted one is the app's default: a reader can take it that no read there has a bound | "A connect ends within its 30 s, and a read to which nothing more arrives after its 120 s; a read of limit (7), or a call that has no time limit, can hold the cancel up for as long as it lasts" |
| C-4 | Rule 9, the head "Accepted limits (rulings 208 to 211, 213 and 215; …" | Limit (10) in its new form and limit (11) rest on other rulings | Add "; for (10) and (11) also 240 to 242" |
| C-5 | R-3, K-9 | "Of Rule 9's limit (10) then holds only what is said of 2.9.1": its last sentence (who can cancel such a run) and what it says of Android hold too | "Of Rule 9's limit (10) the stop by WorkManager at Android's time limit, and what follows it, does not hold yet: …" |
| C-6 | Part 2, row 5 | The same list of what never starts could name limit (11): a start that waits for a thread is not reported either | "…, and a start that is held up by blocked calls (Rule 9, limit (11))" |
| C-7 | "Cascade" | The comment at `WorkerForeground.kt:31`, "the run continues as ordinary background work", contradicts limit (10). The plan keeps it for a follow-up (section 10); this record does not name it | One row |

### Observations

- **A restore at Android's time limit.** By reading, WorkManager 2.12.0 starts the work again without waiting for a thread that is blocked in a call (`WorkerWrapper.kt`: the stop cancels the wait for the worker, then the entry goes back to `ENQUEUED`), and a restore's transport is not closed at a cancel. So the old thread and the new start can overlap; with 2.9.1 no stop by the system reached a restore that had asked for the foreground. When the old call returns, that thread can still import the one message it was fetching, behind the check for a message that is already there. It touches no sentence of Rule 9; it is a point for BUG-058. Reasoned; run by nobody.
- **This section holds no line of the forms that the script reads from the record** (an edit's head, a row of the file key, a condition row).

### Read and found right

| Text | Against |
|------|---------|
| Limit (10): the stop that is ignored | `Processor.java`: the run goes into the foreground map (`:202`) before Android is asked (`:205`); `stopWork` returns for every run in that map (`:240-243`) |
| Limit (10): the one stop that reaches it | `SystemForegroundService.onTimeout(int, int)`, `SystemForegroundDispatcher.java:243-256`: every entry of the type. The other way there, a constraint that is no longer met (`:354-363`), does not arise: `MANUAL`, `SKIP` and a restore are enqueued with `Constraints.NONE`. `app/build.gradle:25` targets 35 |
| Limit (10): what follows | `resetWorkerStatus` sets `ENQUEUED` and keeps the attempt count and the enqueue time; "at once" is the depth check's run (23 ms, attempt 1), the wait after a recent enqueue is read, and each has its word |
| Limit (10): "only … by" | The app's calls of WorkManager's cancel functions, searched: `WorkManagerCancelCollector` ("Stop"), `cancel(jobKind)`, and for other names `cancelRegular()`, `cancelAll()` and `cancelWaitingAutomatic()`. The app's notification has no cancel action |
| Limit (11): shared threads | `Configuration.kt:235` and `:242`; `App.java:163-165` sets the worker factory only; no worker changes its dispatcher. A cancel, a stop and an enqueue all pass through that executor (`CancelWorkRunnable.kt`, `WorkManagerImpl.java:605-608`). The size of `Dispatchers.Default` is the gates' |
| R-5, "of this rule's four types" | `BackupWorker.kt:158`: of the four only `MANUAL` asks for the foreground. Needed, because limit (10) now names a restore and a Skip right before it |
| R-6, "For a turn" | Only `BackupWorker.kt:187` takes the turn, and not for a Skip; `RestoreWorker.kt` does not take it. Needed, because of limit (11) |
| Rule 9 as a whole | The 5 s count from the moment the job is cancelled, and (11) says when that moment comes late: no contradiction, nor with limits (1) to (9), Rules 7 and 8, INV-3, the two bullets on cancelled jobs and system stops, or the owner's remedy. The nine points of "A reading of Rule 9 as amended" hold; point 7 was read again in `Processor.java:198-201` and `:409-413`. (11) stands behind the sentence on every other run, so that sentence keeps its reference |
| No version step | The contract's own practice: v7, item 7 (CR-024, although it narrowed a MUST), v7, item 8, v8 and v9, item 8. Here no MUST changes |
| Other sentences of CNTR-MODERNIZATION-004, -005 and -006 | -004 read in full, the other two in the parts on states, errors and rules: none becomes untrue that this record does not name. In -007 `:642` and `:696` only |
| Part 2 | Every row of the plan's list for the close is there; the author's rows 3, 9 and 10 are right (`:362`; DES-MODERNIZATION-014 `:1175`, `:1156`). All mentions of 2.9.1 in the contracts are covered (searched). "(Read in WorkManager 2.9.1 and 2.12.0.)" stands once, as this record says. Each row has a condition; row 8 needs none |
| The mark of open code | K-9 and its pointer, removed by Z-1 and Z-2, each with a condition |
| Session 3's opening check | On the edit texts: the old words of limit (10) stand once today and in no new text; the counted words of limit (11) stand nowhere today and once in the new texts, in R-5. The check also asks for `status: implemented` and a commit. The proposals above change neither count |

### Script

Read, not run. By reading, each of the seven old texts is in the contract as quoted. An eighth edit (S-3) changes the script's fixed number of edits; an edit of CNTR-MODERNIZATION-007 (B-1, S-2) needs a second file key, and that contract's own `change_records` and changelog. Every text that is taken changes the blobs after `apply` and after `close`; `check` and the tables are then done again. The runs are the orchestrator's.

### To be ruled by the orchestrator

1. **B-1 and S-2, now or at the close.** The reviewer would do both now: story U-073's ruling 239 (9) asks for a change record before the commit when a raise changes what a contract states, and both sentences are true with 2.9.1 as well.
2. **C-1 to C-3** change words that ruling 242 (3) has approved. They are improvements; without them the sentences are true.
3. **Scope Concern 1:** (a), as the author recommends.

### Not verified in the review

- **Nothing was built or run,** neither the app nor the script; the blobs were not computed.
- **Taken from the gates:** Android's source and documentation; everything about 2.9.1's class files; the probes; the number of threads of `Dispatchers.Default`; the release notes.
- **The plan** was read in 2.6, 2.7, the opening of session 3, section 10 and 11; the story in rulings 239 (7) to 247. The other parts of both were not.
- **CNTR-MODERNIZATION-007** was read in `:480-854` and searched elsewhere; -005 in `:100-295`; -006 in `:160-399`. DES-MODERNIZATION-014 was read at D10 and searched; DES-MODERNIZATION-005 and the requirements were not read for this question.
- **Not opened:** BUG-035, BUG-054, BUG-056 and BUG-058; CR-018's text of X-6; CR-024.

---

## Execution

Applied by the orchestrator on 2026-12-26, after two rounds of the author and one review (FAIL on one sentence of a second contract, cured with the review's words in the second round and read by the orchestrator), rulings 240 to 242, 248 and 249, and the record's approval through the Artifact Librarian. Applied before increment W of story U-073 (WorkManager 2.12.0) is begun.

| File | Change | Layer |
|------|--------|-------|
| `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md` | In place at version 9: Rule 9, limit (10) anew, limit (11), two clauses beside them, the head of the accepted limits; the version line, the changelog with the mark of open code K-9, the status line, a note | Contract |
| `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-007-mail-transport.md` | In place at version 5: two sentences of Rule 7 on Rule 9's limit (11); version line, changelog, status line | Contract |

**Evidence:** the script of this record, taken out after its approval and run from a folder outside the repository: `check`, `apply` and `applied` end in `bad 0`; the blobs after `apply` (`git hash-object`, LF form) are `79de615ef832ce7d708305b6fe06e4aab470b325` and `f5470a3e2a51b4c6186a255139851bc5437ccad8`, those of the table. Both contracts are still `approved`.

**Open after this commit:** Part 2 (at the story's close, by an addition with exact texts, the two places of DES-MODERNIZATION-005 among them: ruling 249) and the removal of the mark K-9.
