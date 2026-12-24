---
status: implemented
severity: medium
artifact_type: change-request
requirements:
  - REQ-MODERNIZATION-020
design_docs:
  - DES-MODERNIZATION-005
  - DES-MODERNIZATION-014
related_stories:
  - U-086
  - U-073
  - U-083
  - U-084
  - U-085
  - BUG-032
  - BUG-043
  - BUG-045
tags:
  - change-record
  - modernization
  - cntr-004
  - cntr-005
  - cntr-006
  - backup-scheduler
  - one-backup-at-a-time
  - auto-backup
  - product-owner-decision
id: CR-020
title: 'CNTR-MODERNIZATION-004 v6: at most one backup reads, chooses and uploads at a time, and a second one waits for its turn; one sentence in CNTR-MODERNIZATION-005; one state for a waiting backup in CNTR-MODERNIZATION-006; the texts of the designs and of stories U-073 and U-086 that go with it'
type: DCR
domain: change-records
summary: 'CNTR-MODERNIZATION-004 (backup scheduler, v5) moves to v6, and CNTR-MODERNIZATION-005 (backup broadcast) gets one sentence, as story U-086 needs before it is planned and built (its start condition 2; ruling 157; rulings 162 and 182; the product owner''s decisions PO-N and PO-O of 2026-12-24): a new Rule 9 (at most one backup run at a time in the process; a second one waits in order of arrival and then runs; a restore and Skip neither wait nor are waited for), a sentence in Rule 4b (a run that waits for its turn has not begun and ends at its turn if auto backup is off by then), a sentence on run attempts while waiting, a sentence on what immediate means, the progress state of a waiting manual backup, and a list of open code for U-086''s item with its close-out edits. Additive: no signature, BackupType value, SchedulerState variant or invariant changes. By ruling 183, CNTR-MODERNIZATION-006 (sync state) gets one additive value, WAITING_BACKUP, for the waiting state on the screen that PO-N asks for.'
updated_at: '2026-12-24T15:47:51.184Z'
---

# CR-020: Scheduler contract v6: one backup at a time

## Metadata

| Field | Value |
|-------|-------|
| **CR Number** | CR-020 |
| **Type** | DCR (Design Correction), with one rule that carries out ruling 157 and two decisions of the product owner |
| **Severity** | Medium |
| **Status** | Draft, amended after ruling 183 and after both passes of its review (2026-12-24); frontmatter `status` is the record of state |
| **Reported By** | Requirements Analyst, on the orchestrator's instruction (decision appendix, Record 77) |
| **Date Reported** | 2026-12-24 |
| **Source** | Sprint work: story U-086, start condition 2 and "Integration Contract References" (its texts C-1 to C-6); rulings 157, 162 and 182; the product owner's decisions PO-N and PO-O |

This record takes CNTR-MODERNIZATION-004 from version 5 to version 6. **Version 6 states the target.** No code does it yet; story U-086
builds it. It also adds one state to CNTR-MODERNIZATION-006 (ruling 183). The record edits no code and no test. It is applied inline, after approval, before U-086 is planned in detail.

Line numbers are at `f5902188` (`HEAD` when this was written). Rulings and Records are those of the decision appendix,
`sdlc/artifacts/build/feasibility/U-062/thunderbird-mail-libraries-feasibility-analysis.md`. Code paths are under
`app/src/main/java/com/zegoggles/smssync/`.

---

## Finding

### Description

Ruling 157 decided that backups wait for one another. Version 5 does not say so, and three of its sentences do not fit the decided behaviour.

| # | What version 5 says | What it lacks | Decided by | Story's text |
|---|---------------------|---------------|------------|--------------|
| 1 | INV-1: one non-terminal work item per unique name. Nothing on backups of different types | That only one backup works at a time, that the second one waits, and for whom this does not hold | Rulings 157, 162, 182 (SC-3, SC-4) | C-1 |
| 2 | Rule 4b: a running automatic backup "MUST NOT be stopped by the switch"; one that starts with auto backup off ends at once | What holds for a run that WorkManager calls running but that still waits for its turn. As worded, the rule forbids ending it | Ruling 182 (SC-2, reading 2); PO-D (Record 26): what waits does not run, what runs finishes | C-2 |
| 3 | Error Handling: a stopped run counts as an attempt; accepted limit after four stops | That stops during the wait count too | Ruling 182 (SC-5) | C-3 |
| 4 | Rules 3 and 8: "no delay", "no initial delay"; the operations are called immediate | That this describes the enqueueing and not the start of the upload | Follows from 1 | C-4, C-5 |
| 5 | Known gap: how a run started on the screen reaches the screen | How a waiting run is reported | PO-N (SC-1, option a), PO-O (SC-7, option a) | C-6 |
| 6 | No list of open code: U-083's close removed it | A list that says what the code does until U-086 is done | The orchestrator's note of 2026-12-24 in U-086 | C-6 |

**CNTR-MODERNIZATION-006 lacks a state for it (row 7).** PO-N asks for a waiting state of its own on the screen. That contract carries the screen's state type: it says that `SmsSyncState` has 11 constants, lists those for which `isRunning()` is true, and
calls altering the carried types "forbidden here" and something that MUST NOT be done. Story U-086 (AC-8, "Affected Code") plans "one value, counted as running" and names neither the value nor this contract. Decided by ruling 183: an additive amendment here.

### Source of Truth

- **For the target:** ruling 157 (Record 52), ruling 162 (Record 53), ruling 182 and PO-N, PO-O, PO-P (Record 77), PO-D (Record 26); ruling 183 on this record (Record 78); the note of 2026-12-24 at the end of U-086's
  Implementation Notes, which carries them into the story.
- **For today:** the code at `f5902188`.

### Evidence: the code at `f5902188`

| Fact | Where |
|------|-------|
| Nothing keeps two runs apart: no `Mutex` or `Semaphore` in the app's sources | search over `app/src/main` |
| Each type has its own unique name | `scheduler/WorkManagerScheduler.kt:163`, `:311`, `:407`, `:448` |
| Order at the start of a backup: foreground request (`MANUAL`, `SKIP`), check of the setting (`INCOMING`, `REGULAR`), then the `try` with the transport as its first statement | `service/BackupWorker.kt:125-150` |
| The setting is read once | `service/BackupWorker.kt:133` |
| The broad `catch` begins with `rethrowIfCancelled` | `service/BackupWorker.kt:168-169` |
| Skip is a `BackupWorker` run; it makes no transport call and writes the watermark | `service/BackupWorker.kt:182-226` |
| A run without a known tag counts as `BROADCAST_INTENT`, so `UNKNOWN` never runs | `service/BackupWorker.kt:525-531` |
| Progress states today: `LOGIN`, `CALC`, `BACKUP`; none before the fetch has returned | `service/BackupWorker.kt:327-379`, `:582-586` |
| A running entry without a progress state gives the screen nothing | `activity/MainViewModel.kt:254-257` |
| The screen's state type: 11 constants; five count as running; `isFinished()` is "neither initial nor running" | `service/state/SmsSyncState.java:3-15`; `service/state/State.java:73-88` |
| **Running alone does not give the "Stop" label.** `isRunning()` decides whether the button cancels; label and disabled Restore button are set only for `BACKUP`, not for `LOGIN` and `CALC`. A value the row does not know falls into its `default` branch and is painted as idle | `activity/StatusPreference.java:234-249`, `:264-290`, `:384-397`, `:422-452` |
| `isRunning()` is read at three more places: twice for the buttons, once for the default-SMS role during a restore | `activity/StatusPreference.java:268`, `:296`; `activity/SmsDefaultRoleHelper.kt:148` |
| Another app can start a `MANUAL` backup through the exported main screen (its permissions extra); that run is observed on the screen like one started by the button | `activity/MainActivity.java:526-533`, `:555-557`; `AndroidManifest.xml:85-87`; BUG-035, item 1 |
| The broadcast's request has one unique name and `REPLACE` | `scheduler/WorkManagerScheduler.kt:406-407` |
| The row drops the states of background types except errors; `MainViewModel` observes only the work it has started (`MANUAL`, `SKIP`, restore) | `activity/StatusPreference.java:234`; `activity/MainViewModel.kt:129-150`, `:193-215` |
| `observe()` returns a constant | `scheduler/WorkManagerScheduler.kt:577-579` |
| **The legacy service had a rule of this kind:** it dropped a backup that was requested while another backup or a restore was running ("Only start a backup if there's no other operation going on at this time") | branch `master` (`ef97bfa9`), `service/SmsBackupService.java`, `handleIntent()`. U-049 deleted the class (`4b966da2`) |

---

## Triage

- **Type:** DCR. The contract is silent on two backups, and one rule forbids the decided outcome.
- **Root:** Design and contracts. The code follows with story U-086.
- **Layers affected:** contracts (3 files), designs (2 files), stories (2 files); one requirement at U-086's close.
- **Severity justification:** Medium. The version is start condition 2 of story U-086, the next story of sprint 025. Nothing that is being built waits for it.

---

## Impact Analysis

### Layer Impact Matrix

| # | Layer | Affected? | Files | Edits | Action |
|---|-------|-----------|-------|-------|--------|
| 1 | Decisions and code | Read only | see Source of Truth | — | None |
| 2 | Contracts | Yes | CNTR-MODERNIZATION-004; CNTR-MODERNIZATION-005; CNTR-MODERNIZATION-006 | 13; 2; 11 | A-1 to A-13; B-1, B-2; G-1 to G-11 |
| 3 | Designs | Yes | DES-MODERNIZATION-005; DES-MODERNIZATION-014 | 8; 2 | D-1 to D-8; E-1, E-2 |
| 4 | Stories' texts | Yes | U-073; U-086 | 16; 18 | S-1 to S-16; T-1 to T-18 |
| 5 | Requirements | At U-086's close | REQ-MODERNIZATION-020 | 4 | Z-4 to Z-7 |
| 6 | Code and tests | **No** | — | — | Story U-086 |

70 edits now, eight at U-086's close (Z-8 is in CNTR-MODERNIZATION-006).

### The version step

The contract's policy: breaking for consumers is a change to a signature, the `BackupType` values or the `SchedulerState` variants; breaking for the behavioural contract is a change to an
invariant. Rule 9 changes none of these. **Version 6, additive, in place; `status: approved` stays.** What the owner sees changes on purpose (PO-N).

**CNTR-MODERNIZATION-006 stays at v1.** Its policy calls a change of the payload's shape breaking. Ruling 183: one more enum value is additive. No field, constructor or method signature changes, and no existing value changes its meaning. The one thing an added value can break, a Kotlin `when` over the
enum without `else`, does not exist in the app: the two mappings in `MainViewModel` run over the worker's strings, and the Java `switch` statements compile without the new case. That contract has no changelog; CR-018 amended it without a version step too. G-7 names the amendment in its version line.

### Consumers of the port

| Consumer | Calls | Effect of version 6 |
|----------|-------|---------------------|
| `BackupBroadcastReceiver` | `scheduleImmediate()` | None at the call. The backup may start its work later. A sender sees no difference |
| `BootReceiver`, `App`, `BackupTriggerWorker` | their operations | None |
| `MainViewModel` | `scheduleManual()`, `scheduleRestore()` | None at the call. It maps one more progress state (U-086) |

### Consumers of the screen's state type

| Consumer | Use | Effect of `WAITING_BACKUP` |
|----------|-----|----------------------------|
| `State` (`isRunning()`, `isFinished()`, `getNotificationLabel()`) | Classifies the constants | U-086 adds the value to `isRunning()`; `isFinished()` follows from it |
| `MainViewModel` | Maps the worker's progress strings | One more case (U-086) |
| `StatusPreference` | Paints the row, chooses what the buttons do | Text, colour and buttons for the value (U-086); without them it is painted as idle |
| `MainActivity.java:312` | `isFinished()` of a *restore* state | None: a restore never has the value |
| `SmsDefaultRoleHelper.kt:148` | `isRunning()` of a *restore* state | None: it acts on a `RestoreState` only |
| `BackupState`, `RestoreState` | Carry the value | None |
| Tests: `StateTest`, `BackupStateCoverageTest`, `RestoreStateTest`, `MainViewModelTest`, `StatusPreferenceTest`, the repository tests | Use single constants | None found that counts or lists all of them (search) |

### Who reads the contract next

| Reader | What it takes from version 6 |
|--------|------------------------------|
| U-086, its planner and gates | Rule 9, the sentences of Rules 3, 4b and 8 and of Error Handling, item K-5. The close-out edits below |
| BUG-045's fix (after U-086, PO-Q) | Nothing that binds it: it reads the output data of a finished run. Its AC-5 ("running mappings are unchanged") then covers the waiting state |
| U-085 | One backup at a time, as its text assumes already |
| U-073 | Version 6 without an open item, and CNTR-MODERNIZATION-006 without its marker (S-1 to S-16) |
| PO-P's later story (show when any backup runs, block Restore) | Nothing from this record; G-6 says that it is a later story |
| BUG-043's change record (not written) | Its texts are made against version 6 |

---

## Proposed Change

### How the edits are written

- Each edit has an id, the document, its line at `f5902188` as a help, the old text and the new text. **Apply by the text, not by the line.**
- The last line end of a block, before the closing fence, is not part of the text. Many old texts begin or end inside a line.
- An insertion spans its place, so that the old text is gone afterwards. **Two edits cannot do that,** A-13 and D-8: they add the last paragraph of a file. There the old text stays, and the script expects it.
- `id`, `status` and `artifact_type` of every document stay.

| File key | Path |
|----------|------|
| `CNTR-004` | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md` |
| `CNTR-005` | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-005-backup-broadcast.md` |
| `CNTR-006` | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-006-sync-state-repository.md` |
| `DES-005` | `sdlc/artifacts/design/modernization/DES-MODERNIZATION-005-workmanager-scheduler-design.md` |
| `DES-014` | `sdlc/artifacts/design/modernization/DES-MODERNIZATION-014-toolchain-runtime-libraries-platform-level-design.md` |
| `U-073` | `sdlc/artifacts/build/sprints/sprint-025/U-073-runtime-libraries-latest-stable.md` |
| `U-086` | `sdlc/artifacts/build/sprints/sprint-025/U-086-backups-wait-for-one-another.md` |
| `REQ-020` | `sdlc/artifacts/requirements/modernization/REQ-MODERNIZATION-020-backup-completeness-for-late-visible-messages.md` |

`REQ-020` is changed only by close-out edits.

### How the ids map to story U-086's C-1 to C-6

| Story | Edits here | Where the wording differs from the story's, and why |
|-------|------------|------------------------------------------------------|
| C-1 | A-11 | "whatever its type" became the list of the four types: `SKIP` is a `BackupType` as well and does not wait (ruling 182, SC-4). Two pointers, the note on the legacy service and the accepted limit of a blocked call (ruling 182, SC-6) are added; "counts as busy" is limited to a run whose turn had come. The last sentence is the ruled one |
| C-2 | A-8 | The sentence names `INCOMING` and `REGULAR`. "A run that is waiting" would also have ended a waiting `MANUAL` or `BROADCAST_INTENT` run, against AC-6. "Counts as one that starts while auto backup is off" became "counts as one that starts when its turn comes", because only the setting at the turn decides |
| C-3 | A-9 | The sentence stands before the accepted limit instead of after it, so that CR-018's open edit X-6 keeps its old text whole |
| C-4 | A-7 (Rule 3), A-10 (Rule 8) | Rule 8 says "no initial delay", so the sentence quotes that; it says that `SKIP` does not wait |
| C-5 | B-2 | "from story U-086 on" is added: that contract has no list of open code, and so the sentence is true before and after. The clause on a further broadcast during the wait is added after the review |
| C-6 | A-12 (progress state), A-3 and A-4 (version), A-5 (list), A-6 (changelog) | The progress state is promised for a waiting `MANUAL` run only: Skip is started on the screen too and does not wait |

Added beyond the story's six: A-1 (frontmatter), A-2 (Overview), A-13 (three lines of the Notes), B-1, G-1 to G-11 (ruling 183), and all edits of designs and stories.

### CNTR-MODERNIZATION-004, edits A-1 to A-13

**A-1. [CNTR-004] `:16-17` — Frontmatter, `change_records`**
Old:
~~~text
  - CR-018
id: CNTR-MODERNIZATION-004
~~~
New:
~~~text
  - CR-018
  - CR-020
id: CNTR-MODERNIZATION-004
~~~

**A-2. [CNTR-004] `:34` — Overview: rules the legacy code did not have**
Old:
~~~text
Where a later version adds a rule the legacy code did not have (v5, Rule 4b), the rule says so.
~~~
New:
~~~text
Where a later version adds a rule the legacy code did not have (v5, Rule 4b; v6, Rule 9), the rule says so.
~~~

**A-3. [CNTR-004] `:308` — Versioning, Current version**
Old:
~~~text
- **Current version:** v5 (amended in place by CR-018, 2026-12-22).
~~~
New:
~~~text
- **Current version:** v6 (amended in place by CR-020, 2026-12-24). v6 is non-breaking for consumers: it changes no operation, no signature, no `BackupType` value, no `SchedulerState` variant and no invariant, so no consumer migration is required. That a backup waits while another one is busy (Rule 9) is new behaviour, gated by its tests (Changelog, v6, item 1). `status` remains `approved`.
- **Previous version:** v5 (amended in place by CR-018, 2026-12-22).
~~~

**A-4. [CNTR-004] `:309` — Versioning, the bullet of v4**
Old:
~~~text
- **Previous version:** v4 (amended in place by CR-017, 2026-11-21;
~~~
New:
~~~text
- **Version before that:** v4 (amended in place by CR-017, 2026-11-21;
~~~

**A-5. [CNTR-004] `:309-311` — The list of open code, between the versions and the Changelog**
Old:
~~~text
(Changelog, v4, item 2); no invariant's clause changes. `status` remains `approved`.

### Changelog
~~~
New:
~~~text
(Changelog, v4, item 2); no invariant's clause changes. `status` remains `approved`.

> **Code not yet at v6 (CR-020).** v6 states the target. Until the story named in an item is done, the code differs as the item says; the orchestrator deletes the item when that story closes. The items K-1 to K-4 of the lists for v4 and v5 are done (stories U-076, U-077, U-081 and U-083).
> - **K-5, until story U-086:** nothing keeps two backups apart. Runs of different types can read, choose and upload at the same time, and so can a run that was cancelled or replaced during an upload and the next run of its name. No run waits for a turn; `BackupWorker` therefore reads the auto-backup setting only once, at its start, and has no progress state for a wait. Affected here: Rule 9, the sentences on a run's turn in Rules 3, 4b and 8, and in Error Handling the sentence on stops during the wait and the last sentences of the known gap.

### Changelog
~~~

**A-6. [CNTR-004] `:311-313` — Changelog, the v6 entry**
Old:
~~~text
### Changelog

- **v5 — 2026-12-22 (CR-018;
~~~
New:
~~~text
### Changelog

- **v6 — 2026-12-24 (CR-020; BUG-032, item 2; story U-086; the product owner's decisions PO-N and PO-O of 2026-12-24; decision appendix Records 52, 53 and 77, rulings 157, 162 and 182).** Non-breaking for consumers: no operation, signature, `BackupType` value, `SchedulerState` variant or invariant changes. 1. **One backup at a time (new Rule 9).** A backup that finds another one busy waits in order of arrival and then runs; a restore and `SKIP` neither wait nor are waited for. Additive; the changed behaviour is intended and is gated by the Rule 9 tests in DES-MODERNIZATION-005 §Design Validation. 2. **Auto backup switched off during the wait (Rule 4b).** An automatic run that still waits has not begun: if auto backup is off when its turn comes, it ends without reading messages or connecting. 3. **Stops by the system during the wait count as run attempts** (Error Handling); stated as a limit, the cap of INV-3 is unchanged. 4. **"Immediate" and "no delay"** describe the enqueueing (Rules 3 and 8; the same sentence in CNTR-MODERNIZATION-005). 5. **How a waiting run is reported** (Error Handling, known gap): `RUNNING`, with a progress state for a waiting `MANUAL` run (its state on the screen: CNTR-MODERNIZATION-006). 6. Frontmatter: `CR-020` in `change_records`. 7. The code reaches items 1 to 5 with story U-086; until then the list of open code above says how it differs.
- **v5 — 2026-12-22 (CR-018;
~~~

**A-7. [CNTR-004] `:335` — Rule 3: what "no delay" means**
Old:
~~~text
`BackupType.BROADCAST_INTENT`, REPLACE, no delay. Any network constraint here is a contract violation (INV-2).
~~~
New:
~~~text
`BackupType.BROADCAST_INTENT`, REPLACE, no delay. "Immediate" and "no delay" describe the enqueueing; the run itself may have to wait for its turn (Rule 9; v6, CR-020). Any network constraint here is a contract violation (INV-2).
~~~

**A-8. [CNTR-004] `:338` — Rule 4b: a run that waits for its turn**
Old:
~~~text
MUST end at once with `Result.success()`, without reading messages or connecting. `BROADCAST_INTENT`, `MANUAL`, `SKIP` and restore work are not affected.
~~~
New:
~~~text
MUST end at once with `Result.success()`, without reading messages or connecting. An `INCOMING` or `REGULAR` run that waits for its turn (Rule 9) has not begun, although WorkManager reports it as `RUNNING` and `cancelWaitingAutomatic()` leaves it alone: it counts as one that starts when its turn comes. If auto backup is off then, it MUST end with `Result.success()`, without reading messages or connecting (v6, CR-020; ruling 182). `BROADCAST_INTENT`, `MANUAL`, `SKIP` and restore work are not affected.
~~~

**A-9. [CNTR-004] `:351` — Error Handling, "A cancel and a system stop end differently": stops during the wait**
Old:
~~~text
but no number of stops refuses a start. Accepted limit: after four stops by the system,
~~~
New:
~~~text
but no number of stops refuses a start. Stops while a run waits for its turn (Rule 9) count too, so a long backup makes the following limit easier to reach (v6, CR-020). Accepted limit: after four stops by the system,
~~~

**A-10. [CNTR-004] `:342` — Rule 8: what "no initial delay" means**
Old:
~~~text
and `MANUAL` reaches the normal IMAP path. It MUST accept **only** `BackupType.MANUAL` or `BackupType.SKIP`;
~~~
New:
~~~text
and `MANUAL` reaches the normal IMAP path. "Immediate" and "no initial delay" describe the enqueueing; a `MANUAL` run may have to wait for its turn, a `SKIP` run does not (Rule 9; v6, CR-020). It MUST accept **only** `BackupType.MANUAL` or `BackupType.SKIP`;
~~~

**A-11. [CNTR-004] `:342-344` — New Rule 9 after Rule 8**
Old:
~~~text
(DES-MODERNIZATION-012 §Integration Design; EPIC-MODERNIZATION-005 SC-10).

## Error Handling
~~~
New:
~~~text
(DES-MODERNIZATION-012 §Integration Design; EPIC-MODERNIZATION-005 SC-10).
9. **One backup at a time.** (v6, CR-020; rulings 157, 162 and 182. The legacy service dropped a backup that was requested while another backup or a restore was running; this rule makes a backup wait instead, and only for another backup.) At most one backup run of the types `INCOMING`, `REGULAR`, `BROADCAST_INTENT` and `MANUAL` reads, chooses and uploads at a time in the process. A run that finds another one busy MUST wait, in order of arrival, and then run (an automatic run that starts, or whose turn comes, while auto backup is off: Rule 4b); it MUST NOT fail, ask for a retry or end because another one is busy. The wait MUST be cancellable (Rule 7). A run that is cancelled or stopped after its turn has come counts as busy until it has returned. Accepted limit: while a call of such a run is blocked, later backups wait (ruling 182). A restore neither waits nor is waited for; `SKIP` likewise.

## Error Handling
~~~

**A-12. [CNTR-004] `:352-354` — Error Handling, Known gap: how a waiting run is reported**
Old:
~~~text
(`INCOMING`, `REGULAR`, `BROADCAST_INTENT`) is not observed. No story owns this gap.

## Example Payloads
~~~
New:
~~~text
(`INCOMING`, `REGULAR`, `BROADCAST_INTENT`) is not observed. No story owns this gap. A run that waits for its turn (Rule 9) is reported as `RUNNING`; there is no `SchedulerState` variant for it. For a waiting `MANUAL` run the worker publishes a progress state, which `MainViewModel` maps to the screen's state `SmsSyncState.WAITING_BACKUP` (CNTR-MODERNIZATION-006; not a type of this port), so that the screen can say that the backup waits and can cancel it (v6, CR-020; the product owner's decision PO-N).

## Example Payloads
~~~

**A-13. [CNTR-004] `:479-483` — Notes: Status, Port javadoc, and a new last bullet**
This edit has three parts, A-13a to A-13c, each with its own texts.

**A-13a. [CNTR-004] `:479` — Notes, Status bullet**
Old:
~~~text
- **Status:** approved (v5 amended in place by CR-018;
~~~
New:
~~~text
- **Status:** approved (v6 amended in place by CR-020; v5 amended in place by CR-018;
~~~

**A-13b. [CNTR-004] `:480` — Notes, Port javadoc**
Old:
~~~text
the javadoc names eleven operations and contract version 5 (story U-083 added `cancelWaitingAutomatic()`).
- **Amended 2026-11-21 by CR-015 (v3):**
~~~
New:
~~~text
the javadoc names eleven operations and contract version 5 (story U-083 added `cancelWaitingAutomatic()`). v6 changes no operation, and story U-086 does not edit the port (its IC-2), so the javadoc keeps version 5 until the port is next edited.
- **Amended 2026-11-21 by CR-015 (v3):**
~~~

**A-13c. [CNTR-004] `:483` — Notes, a new last bullet (the old text stays)**
Old:
~~~text
the `observe()` gap is recorded; statements that were false for other reasons are corrected. See the Changelog, v5.
~~~
New:
~~~text
the `observe()` gap is recorded; statements that were false for other reasons are corrected. See the Changelog, v5.
- **Amended 2026-12-24 by CR-020 (v6):** at most one backup reads, chooses and uploads at a time, and a second one waits for its turn (Rule 9); what an automatic run does whose turn comes while auto backup is off (Rule 4b); stops during the wait, and how a waiting run is reported (Error Handling); what "immediate" means (Rules 3 and 8). See the Changelog, v6.
~~~

### CNTR-MODERNIZATION-005, edits B-1 and B-2

This contract has a version line ("v1, the only version") and no changelog. CR-018 changed it without a version step, with a remark that names the record; CR-015 and CR-017 did not change it. B-2 follows CR-018's form:
nothing a sender can observe changes, so v1 stays.

**B-1. [CNTR-005] `:9-10` — Frontmatter, `change_records`**
Old:
~~~text
  - CR-018
id: CNTR-MODERNIZATION-005
~~~
New:
~~~text
  - CR-018
  - CR-020
id: CNTR-MODERNIZATION-005
~~~

**B-2. [CNTR-005] `:224-226` — Error Handling, the post-condition**
Old:
~~~text
gate is open)**, not a synchronous response. There is no error channel to the external sender, and
~~~
New:
~~~text
gate is open)**, not a synchronous response. "Immediate" describes the enqueueing: from story U-086
on, the backup itself may have to wait until another backup has ended (CNTR-MODERNIZATION-004 v6,
Rule 9). A further broadcast during that wait replaces the waiting backup (Validation Rule 5), and the
new one waits at the end of the line. Noted by CR-020; nothing a sender can observe changes. There is no error channel to the external sender, and
~~~

### CNTR-MODERNIZATION-006, edits G-1 to G-11

By ruling 183. **The name is `WAITING_BACKUP`, fixed here:** U-086 calls it only "the waiting state" and leaves the name open. The enum names a state that belongs to one kind of run by a participle and the kind: `CANCELED_BACKUP`, `FINISHED_BACKUP`,
`CANCELED_RESTORE`, `FINISHED_RESTORE`. A restore never waits, so `WAITING_BACKUP` says what it is and leaves no question about a `WAITING_RESTORE`. The name of the worker's progress constant is not fixed: it is inside `BackupWorker` and `MainViewModel`, and the plan chooses it (the pattern there is
`STATE_FINISHED = "FINISHED_BACKUP"`).

**G-1. [CNTR-006] `:9-10` — Frontmatter, `change_records`**
Old:
~~~text
  - CR-018
id: CNTR-MODERNIZATION-006
~~~
New:
~~~text
  - CR-018
  - CR-020
id: CNTR-MODERNIZATION-006
~~~

**G-2. [CNTR-006] `:57-59` — The Preserved-Core boundary: the one exception**
Old:
~~~text
> state hierarchy is explicitly deferred (future MU-012, Phase 3) and is out of scope.

## Contract Definition
~~~
New:
~~~text
> state hierarchy is explicitly deferred (future MU-012, Phase 3) and is out of scope.
> One exception, by CR-020: the enum value `WAITING_BACKUP` ("Type: SyncState").

## Contract Definition
~~~

**G-3. [CNTR-006] `:138` — Type SyncState: the count of constants**
Old:
~~~text
SmsSyncState (11 constants)
~~~
New:
~~~text
SmsSyncState (12 constants; WAITING_BACKUP by CR-020)
~~~

**G-4. [CNTR-006] `:147-148` — Carried-payload facts: the list of constants**
Old:
~~~text
FINISHED_BACKUP|FINISHED_RESTORE|UPDATING_THREADS
  final Exception  exception
~~~
New:
~~~text
FINISHED_BACKUP|FINISHED_RESTORE|UPDATING_THREADS|
                                    // WAITING_BACKUP (CR-020; see below)
  final Exception  exception
~~~

**G-5. [CNTR-006] `:150-151` — Carried-payload facts: what counts as running**
Old:
~~~text
true for LOGIN|CALC|BACKUP|RESTORE|UPDATING_THREADS  (State.java:63-70)
  boolean isInitialState()
~~~
New:
~~~text
true for LOGIN|CALC|BACKUP|RESTORE|UPDATING_THREADS  (State.java:63-70)
                        // and for WAITING_BACKUP (CR-020; see below)
  boolean isInitialState()
~~~

**G-6. [CNTR-006] `:166-168` — Type SyncState: the new value**
Old:
~~~text
> becomes `repository.state.value.isRunning()` — a read of this single source of truth.

### Type: SyncEvent
~~~
New:
~~~text
> becomes `repository.state.value.isRunning()` — a read of this single source of truth.

**`WAITING_BACKUP`: a backup that waits for its turn (CR-020; the product owner's decision PO-N of 2026-12-24).**
The other eleven constants keep their meaning.

- **Meaning.** The backup the user started on the screen waits until another backup has ended
  (CNTR-MODERNIZATION-004 v6, Rule 9). This is a state of the screen. `SchedulerState`, the scheduler
  port's own type, has no value for it.
- **It counts as running.** `isRunning()` is `true` and `isFinished()` is `false`, so the backup button
  cancels the waiting backup and does not request another one. While the state lasts, the status row
  labels that button "Stop" until it is pressed and disables the Restore button.
- **Who has it.** Only a `MANUAL` backup that has to wait. `BackupWorker` publishes a progress state for
  the wait, and `MainViewModel` maps it to a `BackupState` with this value. A backup that does not wait,
  a Skip and a restore never have it.
- **How it ends.** After the wait it is replaced before the run's first transport call, or by the state
  of the run's end. A cancel during the wait gives `CANCELED_BACKUP`.
- **Automatic backups are not shown.** An automatic backup, or one that the
  `com.zegoggles.smssync.BACKUP` broadcast started, has no state here, neither while it works nor while
  it waits; `isRunning()` says nothing about it. This is as before. That the screen shows when any backup runs, and blocks a restore meanwhile, is a later story
  (the product owner's decision PO-P) and not part of this amendment.
- **Not yet in the code, until story U-086 (CR-020).** `SmsSyncState` has the eleven other constants, `isRunning()` does not know this one, and a waiting backup does not exist.

### Type: SyncEvent
~~~

**G-7. [CNTR-006] `:249-250` — Versioning, Current version**
Old:
~~~text
- **Current version:** v1
- **Breaking change policy.**
~~~
New:
~~~text
- **Current version:** v1 (amended in place by CR-020, 2026-12-24: the additive value `WAITING_BACKUP`)
- **Breaking change policy.**
~~~

**G-8. [CNTR-006] `:259-260` — Versioning, the policy line on the payload**
Old:
~~~text
    forbidden here).
  - Changing the threading
~~~
New:
~~~text
    forbidden here). The enum value `WAITING_BACKUP` (CR-020) is not such a change: no field,
    constructor or method signature and no existing value changes.
  - Changing the threading
~~~

**G-9. [CNTR-006] `:382-384` — Dependencies, Preserved Core**
Old:
~~~text
  unchanged; this contract depends on their current shape and MUST NOT alter it.
- **REQ-MODERNIZATION-001
~~~
New:
~~~text
  unchanged; this contract depends on their current shape and MUST NOT alter it. The added value
  `WAITING_BACKUP` leaves the shape as it is (CR-020).
- **REQ-MODERNIZATION-001
~~~

**G-10. [CNTR-006] `:127-131` — Type SyncState: "does not introduce new state semantics"**
Old:
~~~text
it carries the existing payload across the
new channel.

```kotlin
// MU-006 binding form
~~~
New:
~~~text
it carries the existing payload across the
new channel. One value was added to that payload later, by CR-020: `WAITING_BACKUP` (below).

```kotlin
// MU-006 binding form
~~~

**G-11. [CNTR-006] `:406-410` — Notes: the carried-payload facts**
Old:
~~~text
were read in full this session and
are exact.

*Draft
~~~
New:
~~~text
were read in full this session and
are exact; `WAITING_BACKUP` was added later by CR-020.

*Draft
~~~

**For U-086's planner: the places that decide by the screen's state** (from the review; the lines were read at `f5902188`). Information, no edit.

| Place | What it does with a value it does not know | For `WAITING_BACKUP` |
|-------|--------------------------------------------|----------------------|
| `service/state/State.java:78-83` | The `EnumSet` of running states | Needs the value; otherwise `isRunning()` is false and `isFinished()` true |
| `activity/MainViewModel.kt:271` | `when` over the worker's strings, `else -> null`: no state is emitted | Needs a case for the new progress string |
| `activity/StatusPreference.java:423` | `default`: painted idle, buttons back to their defaults | Needs a case |
| `activity/StatusPreference.java:386` | No `default`: the old text stays | Needs a case |
| `activity/StatusPreference.java:238` | No `default`: no "Stop", Restore not disabled | Needs a case |
| `activity/StatusPreference.java:199` | Restore states only | Nothing |
| `service/state/State.java:123` | `default` gives null; `BackupState.java:51-61` then returns "" | Nothing, unless the plan takes the details text from there |
| `service/state/RestoreState.java:60` | Restore states only | Nothing |
| `isRunning()` read at `StatusPreference.java:268`, `:296`; `SmsDefaultRoleHelper.kt:148` | The first decides that the button cancels; the other two act on a `RestoreState` only | Follow from `State` |
| `isFinished()` read at `MainActivity.java:312` | A restore state only | Nothing |

More notes for the plan, none of them settled here:

- **Progress after a stop by the system.** If WorkManager keeps a worker's progress across such a stop, a manual run that is started again could show the waiting state for a moment without waiting. To be checked in the plan; the library was not read for it.
- **Where the lock can stand.** A `SKIP` run goes through `doWork()` like the others and branches off only at `service/BackupWorker.kt:188`, after the transport is created (`:150`). The story speaks of a lock "around a whole backup run" ("What changes") and "before `mailTransportFactory.create()`" ("Affected Code"). Both together have one clear place only if the lock is taken by type.
- **The heading "D. The restore"** of the story's criteria now covers the Skip too (AC-9).
- **`handleAuthError`** stands at `service/BackupWorker.kt:457-506` at `f5902188`. The story's `:453-502` is dated to an earlier commit; places are located by their text.

**Where the marker of open code stands, and why there.** It is the last bullet of G-6, in CNTR-MODERNIZATION-006 itself. K-5 in CNTR-MODERNIZATION-004 is about the scheduler and is not extended: a reader of the state types does not read the other contract's list, and U-073 relies on both contracts. Z-8 removes the bullet.

**Not touched, on purpose:** the producer row (`:45`, the workers publish; today `MainViewModel` does), Rule 7 and its example, and the "Draft — not finalized" line at the end. CR-018 lists them as untrue and leaves them to a later revision of this contract. Ruling 183 asks for no more than the decision needs.

### DES-MODERNIZATION-005, edits D-1 to D-8

**Decided: they belong in this record, now.** (1) CR-018 added the validation rows for Rule 4b and for the cap before the code existed. (2) The contract's changelog says that the new behaviour is gated by tests listed in this design, so the
row has to exist when the contract says so. (3) "Added by story U-086" is true before and after the build, so no close-out edit is needed. (4) U-086's AC-12 demands that no design changes between its first and its last commit.
This replaces the story's hand-over 2 (T-3); its close then only checks the rows by reading.

**D-1. [DES-005] `:18-19` — Frontmatter, `change_records`**
Old:
~~~text
  - CR-018
type: ''
~~~
New:
~~~text
  - CR-018
  - CR-020
type: ''
~~~

**D-2. [DES-005] `:386` — Design Validation, the row on Rule 4b**
Old:
~~~text
`BROADCAST_INTENT` and `MANUAL` back up. Added by story U-083 (its AC-1 to AC-10), which records which of them fail before the change. |
~~~
New:
~~~text
`BROADCAST_INTENT` and `MANUAL` back up. Added by story U-083 (its AC-1 to AC-10), which records which of them fail before the change. When auto backup is switched off while a run waits for its turn (v6, Rules 4b and 9; CR-020): `INCOMING` and `REGULAR` end at their turn in the same way; `BROADCAST_INTENT` and `MANUAL` back up at theirs. Added by story U-086 (its AC-6). |
~~~

**D-3. [DES-005] `:387-389` — Design Validation, a new row for Rule 9**
Old:
~~~text
Which state WorkManager records is not asserted at unit level; story U-073 carries that. |

### Public broadcast contract
~~~
New:
~~~text
Which state WorkManager records is not asserted at unit level; story U-073 carries that. |
| **One backup at a time (CNTR-MODERNIZATION-004 v6, Rule 9; CR-020)** | While one backup is held inside an upload, a second one of another type makes no provider query and no transport call until the first has returned; then it runs and ends with its own result, and an SMS that both would have chosen is uploaded once. Waiting runs work in order of arrival. After a run that ended in success, with nothing to back up, with a retry, with a failure, as cancelled or after a refused login, the next backup does its work. A waiting run that is cancelled ends at once as a cancellation, having read nothing. The replacement of a run that is blocked in an upload waits until that run has returned. A restore and a Skip do not wait, and no backup waits for them. A waiting `MANUAL` run publishes a progress state for the wait; a run that does not wait publishes none. A run that had to wait returns its own result, also at attempt 4 and later. Added by story U-086 (its AC-1 to AC-9), which records which of them fail before the change. |

### Public broadcast contract
~~~

**D-4. [DES-005] `:453` — Port table, the `cancelWaitingAutomatic()` row**
Old:
~~~text
a running one finishes (CNTR-MODERNIZATION-004 v5, Rule 4b; CR-018) |
~~~
New:
~~~text
a running one finishes, except one that still waits for its turn: if auto backup is off when its turn comes, it ends then (CNTR-MODERNIZATION-004 v6, Rules 4b and 9; CR-018, CR-020) |
~~~

**D-5. [DES-005] `:473` — Binding invariants: one backup at a time**
Old:
~~~text
public broadcast contract honored. **Cancellation:** structured
~~~
New:
~~~text
public broadcast contract honored. **One backup at a time:** a backup waits while another one is busy, in
order of arrival, and then runs; a restore and Skip are outside this rule (CNTR-MODERNIZATION-004 v6,
Rule 9; CR-020). **Cancellation:** structured
~~~

**D-6. [DES-005] `:474-475` — Binding invariants: the switch-off**
Old:
~~~text
it cancels only what is waiting
(CNTR-MODERNIZATION-004 v5, Rule 4b). A cancelled run
~~~
New:
~~~text
it cancels only what is waiting
(CNTR-MODERNIZATION-004 v5, Rule 4b), and an automatic run that waits for its turn ends when that comes,
if auto backup is off then (v6, Rule 4b; CR-020). A cancelled run
~~~

**D-7. [DES-005] `:517-519` — Risks table, a new last row**
Old:
~~~text
the run ends as a cancellation and cannot start again (Rule 4b; CR-018) |

## Notes
~~~
New:
~~~text
the run ends as a cancellation and cannot start again (Rule 4b; CR-018) |
| A backup that is blocked in an upload keeps every later backup waiting until its call returns, also after a cancel (Rule 9) | Low | Accepted (ruling 182): the later backups are delayed, not lost. A time limit on writes in the mail transport would be a story of its own (CR-020) |

## Notes
~~~

**D-8. [DES-005] `:536` — Notes, a new last paragraph (the old text stays)**
Old:
~~~text
The operation `scheduleManual` (v2 of the contract) belongs to DES-MODERNIZATION-012 and is not listed in the tables of this design.
~~~
New:
~~~text
The operation `scheduleManual` (v2 of the contract) belongs to DES-MODERNIZATION-012 and is not listed in the tables of this design.

Amended 2026-12-24 by CR-020 (CNTR-MODERNIZATION-004 v6): at most one backup reads, chooses and uploads at a time, and a second one waits for its turn (a validation row, the binding invariants, a risk row); an automatic run whose turn comes while auto backup is off ends without reading or connecting (the Rule 4b validation row, the port table, cancellation). Story U-086 brings the code there. No operation, constraint or policy of this design changes.
~~~

### DES-MODERNIZATION-014, edits E-1 and E-2

The note of CR-018 at its top says that story S4 (U-073) relies on v5 of the contract. Without E-2 the design would send U-073 to the wrong version.

**E-1. [DES-014] `:37-38` — Frontmatter, `change_records`**
Old:
~~~text
  - CR-019
type: ''
~~~
New:
~~~text
  - CR-019
  - CR-020
type: ''
~~~

**E-2. [DES-014] `:69-71` — A dated note after the CR-019 note**
Old:
~~~text
> of D14 has a fourth condition, (iv), and its outcomes tell two log lines apart.

## Overview
~~~
New:
~~~text
> of D14 has a fourth condition, (iv), and its outcomes tell two log lines apart.

> Note added 2026-12-24 by CR-020 (no decision of this design changes). CNTR-MODERNIZATION-004 is at v6 (one
> backup at a time, Rule 9). Where story S4 relies on that contract, v6 is meant.

## Overview
~~~

### Story U-073, edits S-1 to S-16

Two reasons: version 6, and the sprint's present order (sprint plan, Revision 5; ruling 177; PO-Q for BUG-045). CR-018's edits S-0 to S-38 of the same story are applied; the ids here are this record's own.

**Two of these edits change what an acceptance criterion asks** (accepted, ruling 183). The contract-verification gate of U-073's plan checks them. The other fourteen change frontmatter, start conditions, versions, pointers, checks and notes.

| Edit | Criterion | Before | After |
|------|-----------|--------|-------|
| **S-9** | AC-23 | The tests of U-074, U-075, U-076, U-081 and U-083 pass after every increment | The tests of U-086 for one backup at a time as well |
| **S-10** | AC-24 (ii) | After a `REPLACE` during an upload the new request runs | It does its work only after the replaced run has returned, so the test releases the transport after the `REPLACE` and before it expects that work |

**S-1. [U-073] `:32-33` — Frontmatter, `dependencies`**
Old:
~~~text
  - U-084
change_records:
~~~
New:
~~~text
  - U-084
  - U-085
  - U-086
  - U-087
change_records:
~~~

**S-2. [U-073] `:34-35` — Frontmatter, `change_records`**
Old:
~~~text
  - CR-018
related_items:
~~~
New:
~~~text
  - CR-018
  - CR-020
related_items:
~~~

**S-3. [U-073] `:40-41` — Frontmatter, `related_items`: the change record**
Old:
~~~text
  - CR-018
  - U-067
~~~
New:
~~~text
  - CR-018
  - CR-020
  - U-067
~~~

**S-4. [U-073] `:57-58` — Frontmatter, `related_items`: the stories**
Old:
~~~text
  - U-084
  - BUG-005
~~~
New:
~~~text
  - U-084
  - U-085
  - U-086
  - U-087
  - BUG-005
~~~

**S-5. [U-073] `:67-68` — Frontmatter, `related_items`: the bug**
Old:
~~~text
  - BUG-030
  - REQ-MODERNIZATION-015
~~~
New:
~~~text
  - BUG-030
  - BUG-045
  - REQ-MODERNIZATION-015
~~~

**S-6. [U-073] `:131` — Start condition SC-5a**
Old:
~~~text
- **SC-5a U-074 to U-084 are done (added by CR-018).** Orchestrator rulings 94, 99 and 119, and Revision 4 of the sprint 025 plan: this story is the last of the sprint. U-075 and U-080 ran in sprint 024; the order in sprint 025 is U-074, U-079, U-071, U-072, U-076, U-077, U-078, U-081, U-083, U-082, U-084, U-073. Their tests are part of this story's baseline (AC-23), and the scheduler contract is at v5 with no open item: the list "Code not yet at v5" is gone from the contract. Stop rule: if one of them is not `done`, or the list still has an item, stop and ask the orchestrator.
~~~
New:
~~~text
- **SC-5a U-074 to U-087 and the fix of BUG-045 are done (added by CR-018; brought up to date by CR-020).** Orchestrator rulings 94, 99, 119 and 177, Revision 5 of the sprint 025 plan, and the product owner's decision PO-Q of 2026-12-24: this story is the last of the sprint. U-075 and U-080 ran in sprint 024; the order in sprint 025 is U-074, U-079, U-071, U-072, U-076, U-077, U-078, U-081, U-083, U-082, U-084, U-087, U-086, the fix of BUG-045, U-085, U-073. Their tests are part of this story's baseline (AC-23), and the scheduler contract is at v6 with no open item: story U-086 is closed, the close-out edits Z-1 to Z-3 and Z-8 of CR-020 are applied, the contract holds no list of open code, whatever version such a list names, and CNTR-MODERNIZATION-006 no longer marks its state `WAITING_BACKUP` as "Not yet in the code". Stop rule: if one of them is not `done`, or one of the two contracts still says that code is open, stop and ask the orchestrator.
~~~

**S-7. [U-073] `:132` — Start condition SC-6: the change records**
Old:
~~~text
CR-010, CR-011, CR-017 and CR-018 are `implemented` as well.
~~~
New:
~~~text
CR-010, CR-011, CR-017, CR-018 and CR-020 are `implemented` as well.
~~~

**S-8. [U-073] `:199` — AC-23: the version**
Old:
~~~text
hand-overs of U-074, U-075, U-076, U-081 and U-083): Given the tests that carry CNTR-MODERNIZATION-004 v5, then
~~~
New:
~~~text
hand-overs of U-074, U-075, U-076, U-081 and U-083; the tests of U-086 added by CR-020): Given the tests that carry CNTR-MODERNIZATION-004 v6, then
~~~

**S-9. [U-073] `:199` — AC-23: the tests of U-086**
Old:
~~~text
the tests of U-083 for switching auto backup off. The names of the last three are read from the close-outs of those stories.
~~~
New:
~~~text
the tests of U-083 for switching auto backup off; the tests of U-086 for one backup at a time (Rule 9). The names of the last four are read from the close-outs of those stories.
~~~

**S-10. [U-073] `:200` — AC-24 (ii): the replacement waits for the replaced run**
Old:
~~~text
then the old id is gone or `CANCELLED`, the new request runs, and no such error line is written,
~~~
New:
~~~text
then the old id is gone or `CANCELLED`, the new request runs (by Rule 9 of the contract it does its work only after the replaced run has returned, so the test releases the transport after the `REPLACE` and before it expects that work; added by CR-020), and no such error line is written,
~~~

**S-11. [U-073] `:248` — Existing Behavior to Preserve: the version**
Old:
~~~text
CNTR-MODERNIZATION-004 (v5): INV-1 to INV-4,
~~~
New:
~~~text
CNTR-MODERNIZATION-004 (v6): INV-1 to INV-4,
~~~

**S-12. [U-073] `:248` — Existing Behavior to Preserve: Rule 9**
Old:
~~~text
what switching auto backup off cancels (Rule 4b), the retry cap
~~~
New:
~~~text
what switching auto backup off cancels (Rule 4b), one backup at a time (Rule 9), the retry cap
~~~

**S-13. [U-073] `:260` — Verification step 1: the stories before the start**
Old:
~~~text
shows the commits of U-067 to U-072 and U-074 to U-084 before `<start>`;
~~~
New:
~~~text
shows the commits of U-067 to U-072, of U-074 to U-087 and of the fix of BUG-045 before `<start>`;
~~~

**S-14. [U-073] `:260` — Verification step 1: the change records, and the check of the contract**
Old:
~~~text
sdlc/artifacts/build/change-records/CR-018-*.md` shows `implemented`; `grep -c "Code not yet at v5 (" sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md` prints 0;
~~~
New:
~~~text
sdlc/artifacts/build/change-records/CR-018-*.md sdlc/artifacts/build/change-records/CR-020-*.md` shows `implemented`; `grep -c "^- \*\*Current version:\*\* v6 " sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md` prints 1 and `grep -c "Code not yet at v" sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md` prints 0 (it prints 1 as long as a list of open code is there, for whatever version; if the first command prints 0, the version has moved again and SC-5a is read anew); `grep -c "Not yet in the code" sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-006-sync-state-repository.md` prints 0;
~~~

**S-15. [U-073] `:358` — Integration Contract References: CNTR-MODERNIZATION-004**
Old:
~~~text
(backup scheduler, v5, approved, CR-015, CR-017, CR-018): the contract whose tests REQ-016 AC-8 keeps unmodified (AC-13 and AC-23 here). Sections relied on: Rules 4, 4a and 4b; Error Handling
~~~
New:
~~~text
(backup scheduler, v6, approved, CR-015, CR-017, CR-018, CR-020): the contract whose tests REQ-016 AC-8 keeps unmodified (AC-13 and AC-23 here). Sections relied on: Rules 4, 4a, 4b and 9; Error Handling
~~~

**S-16. [U-073] `:410-412` — Implementation Notes: a dated note**
Old:
~~~text
the two references in AC-16 and AC-18 above are corrected.

## Review Findings
~~~
New:
~~~text
the two references in AC-16 and AC-18 above are corrected.

**Corrections of 2026-12-24 (change record CR-020).** They are binding for the plan. The scheduler contract is at version 6: backups wait for one another (Rule 9, story U-086). SC-5a gives the sprint's present order; where the corrections of 2026-12-22 above say "after U-074 to U-084", SC-5a governs. The check for a list of open code in Verification step 1 finds a list for any version. AC-23 covers the tests of U-086, and AC-24 (ii) says when the replacement does its work.

## Review Findings
~~~

### Story U-086, edits T-1 to T-18

**Seven of these edits change what a criterion or a definition asks.** U-086's plan gates check them. T-13 only follows from T-11 and T-12, and T-16 from T-15.

| Edit | Place | Before | After |
|------|-------|--------|-------|
| **T-10** | IC-3 | The contracts -004 and -005 hold the sentences C-1 to C-6 as ruled | The contracts -004, -005 and -006 hold them as CR-020 words them |
| **T-11** | Terms, "The work of a run" | `SKIP` takes the lock | `SKIP` is outside (ruling 182, SC-4) |
| **T-12** | AC-9 | A restore only | A restore and a Skip |
| **T-14** | IC-1 | Every production `BackupWorker` uses the lock | Every run of the four types of Rule 9 uses it; a Skip does not |
| **T-15** | AC-11, the table | 14 injections; none makes the Skip cases fail | M-15: a `SKIP` run takes the lock |
| **T-17** | IC-4 | The comment names the restore as outside | It names the restore and the Skip |
| **T-18** | Terms, "Busy" | Any cancelled or stopped run that has not returned | Only one whose turn had come, as in Rule 9 |

**T-1. [U-086] `:19` — Frontmatter, `change_records`**
Old:
~~~text
change_records: []
~~~
New:
~~~text
change_records:
  - CR-020
~~~

**T-2. [U-086] `:210` — Start condition 2**
Old:
~~~text
A change record takes CNTR-MODERNIZATION-004 to version 6 and adds the sentence to CNTR-MODERNIZATION-005 (C-1 to C-6), as CR-018 did for version 5. If it is not approved, the build does not start.
~~~
New:
~~~text
Change record CR-020 takes CNTR-MODERNIZATION-004 to version 6, adds the sentence to CNTR-MODERNIZATION-005 (C-1 to C-6), as CR-018 did for version 5, and adds the state `WAITING_BACKUP` to CNTR-MODERNIZATION-006. If it is not approved and applied (`implemented`) at `<start>`, the build does not start.
~~~

**T-3. [U-086] `:304` — Hand-over 2: DES-MODERNIZATION-005**
Old:
~~~text
its row on Rule 4b under "Design Validation" (`:386`) and `:475` follow C-2; a row for C-1 is added.
~~~
New:
~~~text
done before the build by CR-020 (its edits D-1 to D-8): the row on Rule 4b, a row on Rule 9, the port table and the binding invariants. At the close the rows are read against the tests as built.
~~~

**T-4. [U-086] `:307` — Hand-over 5: the list of open code**
Old:
~~~text
**The contract's list "Code not yet at …":** the item for this story is deleted (C-6).
~~~
New:
~~~text
**The contract's list "Code not yet at v6":** the item for this story (K-5) is deleted, then the list's first line, and the changelog entry is completed: close-out edits Z-1 to Z-3 of CR-020, with the conditions stated there. Z-8 removes the marker "Not yet in the code" from CNTR-MODERNIZATION-006.
~~~

**T-5. [U-086] `:319` — Integration Contract References: the version**
Old:
~~~text
CNTR-MODERNIZATION-004 v5 (`sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md`) and
~~~
New:
~~~text
CNTR-MODERNIZATION-004 v6 (by CR-020; v5 when this story was written) (`sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md`),
~~~

**T-6. [U-086] `:319` — Integration Contract References: the record**
Old:
~~~text
The change record makes version 6 of the first; it is additive: no signature, `BackupType` value, `SchedulerState` variant or invariant changes. Its number is given when it is raised. Proposed texts:
~~~
New:
~~~text
Change record CR-020 makes version 6 of the first; it is additive: no signature, `BackupType` value, `SchedulerState` variant or invariant changes. **The texts of the contracts, as CR-020 words them, govern; the table below is the proposal they came from,** with line numbers of an earlier state. CR-020 lists where the two differ ("How the ids map"). Proposed texts:
~~~

**T-7. [U-086] `:303` — Hand-over 1: REQ-MODERNIZATION-020**
Old:
~~~text
If SC-4 is ruled (b), Skip can still raise the watermark beside a backup, and the note says so.
~~~
New:
~~~text
SC-4 is ruled (b): Skip can still raise the watermark beside a backup, and the note says so. The exact texts are close-out edits Z-4 to Z-7 of CR-020.
~~~

**T-8. [U-086] `:319` — Integration Contract References: the third contract**
Old:
~~~text
CNTR-MODERNIZATION-005 (`sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-005-backup-broadcast.md`). **This story edits neither.**
~~~
New:
~~~text
CNTR-MODERNIZATION-005 (`sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-005-backup-broadcast.md`) and CNTR-MODERNIZATION-006 (`sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-006-sync-state-repository.md`). **This story edits none of them.** The third one fixes the name and the meaning of the waiting state of AC-8, `SmsSyncState.WAITING_BACKUP` (CR-020, ruling 183); the plan chooses the name of the worker's progress constant.
~~~

**T-9. [U-086] `:34-35` — Frontmatter, `related_items`**
Old:
~~~text
  - CNTR-MODERNIZATION-005
platforms: []
~~~
New:
~~~text
  - CNTR-MODERNIZATION-005
  - CNTR-MODERNIZATION-006
platforms: []
~~~

**T-10. [U-086] `:147` — IC-3: which texts the contracts hold**
Old:
~~~text
When the story closes, the approved text of CNTR-MODERNIZATION-004 and -005 holds the sentences C-1 to C-6 of "Integration Contract References", as ruled. Checked by reading.
~~~
New:
~~~text
When the story closes, the approved texts of CNTR-MODERNIZATION-004, -005 and -006 hold the sentences of C-1 to C-6 as CR-020 words them, and the code does what they say. Checked by reading.
~~~

**T-11. [U-086] `:81` — Terms: `SKIP` is not among the runs that take the lock**
Old:
~~~text
`service/BackupWorker.kt:453-502`), and `SKIP` included (see SC-4). The foreground request and the check of the auto-backup setting at the start come before it.
~~~
New:
~~~text
`service/BackupWorker.kt:453-502`). The foreground request and the check of the auto-backup setting at the start come before it. A `SKIP` run does not take the lock (ruling 182, SC-4): it never waits and never counts as busy.
~~~

**T-12. [U-086] `:113` — AC-9: the Skip case**
Old:
~~~text
AC-9 (a restore does not wait, and nobody waits for it; **guard**): Given a busy backup, when `RestoreWorker.doWork()` runs, then it inserts its SMS and ends while the backup is still busy. Given a restore that is held inside its work, when a backup starts, then the backup does its work and ends.
~~~
New:
~~~text
AC-9 (a restore and a Skip do not wait, and nobody waits for them; **guard**): Given a busy backup, when `RestoreWorker.doWork()` runs, then it inserts its SMS and ends while the backup is still busy. Given a restore that is held inside its work, when a backup starts, then the backup does its work and ends. Given a busy backup that is held inside an upload, when a `SKIP` run starts, then it stores its watermark and its record and ends with `Result.success()` while the backup is still busy, without a transport call. Given a Skip that is held inside its reading of the phone's SMS, when a backup starts, then the backup does its work and ends while the Skip is still held. What a backup that is still choosing makes of the SMS a Skip has marked is story U-084's and does not change (its plan, 2.1, row 14).
~~~

**T-13. [U-086] `:277` — Scope Concerns, the sentence above the table**
Old:
~~~text
The criteria are written for the recommended option, except SC-4, where they follow the brief.
~~~
New:
~~~text
The criteria are written for the recommended option, SC-4 included since CR-020 (ruling 182).
~~~

**T-14. [U-086] `:145` — IC-1: which runs use the lock**
Old:
~~~text
Every production `BackupWorker` of the process uses the same lock, whichever way WorkManager created it.
~~~
New:
~~~text
Every run of the types `INCOMING`, `REGULAR`, `BROADCAST_INTENT` and `MANUAL` uses the same lock, whichever way WorkManager created its worker; a `SKIP` run does not take it.
~~~

**T-15. [U-086] `:135-137` — AC-11, the injection table: a row for the Skip cases**
Old:
~~~text
  | M-14 | a waiting `MANUAL` run goes ahead | AC-3 |

- [ ] AC-12 (scope, count, gate):
~~~
New:
~~~text
  | M-14 | a waiting `MANUAL` run goes ahead | AC-3 |
  | M-15 | a `SKIP` run takes the lock | AC-9, both Skip cases |

- [ ] AC-12 (scope, count, gate):
~~~

**T-16. [U-086] `:299` — Estimation Guidance: the count of injections**
Old:
~~~text
about 16 new ones and four rewritten; 14 injections plus the re-runs;
~~~
New:
~~~text
about 16 new ones and four rewritten; 15 injections plus the re-runs;
~~~

**T-17. [U-086] `:148` — IC-4: what the comment at the lock says**
Old:
~~~text
that a restore does not take it, and that it must not be taken twice.
~~~
New:
~~~text
that a restore and a Skip do not take it, and that it must not be taken twice.
~~~

**T-18. [U-086] `:82` — Terms: "Busy"**
Old:
~~~text
- **Busy** = a run is doing its work, or has been cancelled or stopped but has not yet returned.
~~~
New:
~~~text
- **Busy** = a run is doing its work, or was cancelled or stopped after its turn had come and has not yet returned.
~~~

**T-12 is a guard at `f5902188`, by reading.** Nothing keeps two runs apart there. A Skip holds the record's lock only while it writes, not while it reads the phone's SMS (`service/BackupItemsFetcher.java:241-258`), so a Skip that is held in that reading does not stop a backup. "Without a transport call": the worker creates the
transport object for a Skip as well, but does not use it (`service/BackupWorker.kt:150`, `:182-226`).

---

## Close-out edits for the close of story U-086

Applied by the orchestrator after U-086's last commit, in the order of their numbers. Their old texts are those of the files after this record is applied. None needs a version step.

### Conditions

| Edit | What must be true | What shows it |
|------|-------------------|---------------|
| Z-1 | Every clause K-5 names is met: one lock, taken in one place on the path of `BackupWorker.doWork()`; the setting read again after the wait; the progress state for a waiting `MANUAL` run; `SKIP` and `RestoreWorker` outside | U-086's AC-1 to AC-9 pass in its end gate; IC-1 and IC-2 are met. `git grep -n "<name of the lock>" <end> -- app/src/main` shows the declaration, one use and, if injected, the binding. `git diff --name-only <start> <end> -- app/src/main/java/com/zegoggles/smssync/scheduler app/src/main/java/com/zegoggles/smssync/service/RestoreWorker.kt app/src/main/java/com/zegoggles/smssync/worker` prints nothing |
| Z-2 | Z-1 is applied and no other item is in the list | The old text of Z-2 exists only then: the script finds it 0 times before Z-1 and once after |
| Z-3 | As Z-1 | As Z-1 |
| Z-8 | The value exists, counts as running, is published for a waiting `MANUAL` run only, and the row shows "Stop" and a disabled Restore button | AC-8 (b) to (d) pass in U-086's end gate. `git grep -n "WAITING_BACKUP" <end> -- app/src/main` shows it in `SmsSyncState.java`, `State.java`, `MainViewModel.kt` and `StatusPreference.java` |
| Z-4 to Z-7 | Two backups can no longer choose at the same time (AC-1, AC-2); Skip is outside the lock (the Skip case of AC-9, T-12) | U-086's end gate |

If U-086 is built otherwise than Rule 9 says, none of them is applied and the difference goes to a change record.

### The edits

**Z-1. [CNTR-004] The list of open code: item K-5**
Old:
~~~text
> - **K-5, until story U-086:** nothing keeps two backups apart. Runs of different types can read, choose and upload at the same time, and so can a run that was cancelled or replaced during an upload and the next run of its name. No run waits for a turn; `BackupWorker` therefore reads the auto-backup setting only once, at its start, and has no progress state for a wait. Affected here: Rule 9, the sentences on a run's turn in Rules 3, 4b and 8, and in Error Handling the sentence on stops during the wait and the last sentences of the known gap.
~~~
New: (line deleted)

**Z-2. [CNTR-004] The list of open code: its first line, once no item is left**
Old:
~~~text
> **Code not yet at v6 (CR-020).** v6 states the target. Until the story named in an item is done, the code differs as the item says; the orchestrator deletes the item when that story closes. The items K-1 to K-4 of the lists for v4 and v5 are done (stories U-076, U-077, U-081 and U-083).

### Changelog
~~~
New:
~~~text
### Changelog
~~~

**Z-3. [CNTR-004] Changelog of v6, item 7**
Old:
~~~text
7. The code reaches items 1 to 5 with story U-086; until then the list of open code above says how it differs.
~~~
New:
~~~text
7. Story U-086 brought the code to items 1 to 5; it is done.
~~~

**Z-4. [REQ-020] `:14-15` — Frontmatter, `change_records`**
Old:
~~~text
  - CR-019
id: REQ-MODERNIZATION-020
~~~
New:
~~~text
  - CR-019
  - CR-020
id: REQ-MODERNIZATION-020
~~~

**Z-5. [REQ-020] `:56` — The note on overlapping operations: two backups at the same time**
Old:
~~~text
these are accepted, once per SMS and run: an SMS that two backups running at the same time have both selected; and a restored SMS when a first restore
~~~
New:
~~~text
this is accepted, once per SMS and run: a restored SMS when a first restore
~~~

**Z-6. [REQ-020] `:56` — The same note: who raises the watermark while a backup is choosing**
Old:
~~~text
When a restore or another backup raises the watermark while a backup is choosing its SMS,
~~~
New:
~~~text
When a restore or a Skip raises the watermark while a backup is choosing its SMS (another backup cannot: backups wait for one another, story U-086),
~~~

**Z-7. [REQ-020] The end of the file, a new last paragraph (the old text stays)**
Old:
~~~text
name accepted cases in which some do not hold; the text of no acceptance criterion, constraint or priority is changed.
~~~
New:
~~~text
name accepted cases in which some do not hold; the text of no acceptance criterion, constraint or priority is changed.

Amended by CR-020 at the close of story U-086: in the note on overlapping operations, the cases of two backups at the same time are gone, because backups wait for one another. A backup that follows can still pass an SMS that has to wait, and that sentence stays. The text of no acceptance criterion, constraint or priority is changed.
~~~

**Z-8. [CNTR-006] Type SyncState: the marker of open code**
Old:
~~~text
- **Not yet in the code, until story U-086 (CR-020).** `SmsSyncState` has the eleven other constants, `isRunning()` does not know this one, and a waiting backup does not exist.
~~~
New: (line deleted)

Source of Z-5 and Z-6: U-086's hand-over 1. A Skip counts as a raise because the choice compares the stored watermark with the run's own, whoever wrote it (`service/BackupItemsFetcher.java`, `raised`).

### CR-018's open close-out edit X-6

X-6 (story U-073) replaces the sentence "These states are read in the library, not observed on a device; story U-073 observes them." No edit of this record contains, touches or changes it; A-9 changes an earlier sentence of the same
bullet. **The two are independent of order.** The script counts X-6's old text: once at the start, after this record, and after Z-1 to Z-8.

---

## Order of application

**A, B, G, D, E, S, T, each by number. Any order gives the same result,** because no old text exists only through another edit. The script applies all edits forwards and backwards and compares.

- A-5 and A-6 share the heading "### Changelog". Both keep it, so each finds its old text after the other.
- G-4 and G-5 stand three lines apart in one block, G-10 and G-3 a few lines apart above it; no two share a word.
- T-5, T-8 and T-6 change neighbouring parts of one line of U-086 and share no word.
- S-1 and S-2 share no line: S-1 ends with the key `change_records:`, S-2 begins with the entry below it.
- The close-out edits come later. Among them only Z-2 depends on another one (Z-1).

This record is applied **before** `<start>` of U-086 and Z-1 to Z-8 **after** its `<end>`: the story's AC-12 allows no change under `sdlc/artifacts/design` and `sdlc/artifacts/requirements` between the two.

---

## Applier's check

### The script

Save it as `cr020.py` in a folder outside every repository and run it from there. It reads the edits, paths and blobs from this record, so the texts exist only once. It works on the documents as they are, line by
line, so a document with mixed line endings (story U-086's file in this working copy) keeps them; an inserted line gets the ending of the place it is inserted at.

```python
"""CR-020 applier. Usage, from a folder outside every repository:
   python -I -X utf8 cr020.py <root> check|apply|applied|closeout|close [record]
<root>:   the repository, or a folder with copies of the documents under the same relative paths.
check:    applies the edits in memory, forwards and backwards, compares the end blobs, then simulates the close-out.
apply:    the same check; writes the seven documents only if nothing is bad.
applied:  reads the documents as they are: old texts gone, new texts once, end blobs.
closeout: at U-086's close, applies Z-1 to Z-8 in memory to the documents as they are then. Writes nothing.
close:    the same; writes the three documents only if nothing is bad."""
import hashlib, os, re, sys
here = os.path.abspath(os.getcwd())
while True:
    if os.path.exists(os.path.join(here, '.git')): sys.exit('stop: the current directory is inside a repository')
    if os.path.dirname(here) == here: break
    here = os.path.dirname(here)
root, mode = sys.argv[1], sys.argv[2]
if mode not in ('check', 'apply', 'applied', 'closeout', 'close'): sys.exit('stop: unknown mode')
REC = 'sdlc/artifacts/build/change-records/CR-020-cntr-004-v6-one-backup-at-a-time.md'
OPEN = '- **Not yet in the code, until story U-086 (CR-020).**'
X6 = 'These states are read in the library, not observed on a device; story U-073 observes them.'
STAY = ['A-13c', 'D-8', 'Z-7']
def raw(p):
    with open(p, 'rb') as f: return f.read()
def blob(t): return hashlib.sha1(b'blob %d\0' % len(t.encode('utf8')) + t.encode('utf8')).hexdigest()
def lf(t): return t.replace('\r\n', '\n')
def style(t):
    n, c = t.count('\n'), t.count('\r\n')
    return 'lf' if c == 0 else 'crlf' if c == n else 'mixed'
rec = lf(raw(sys.argv[3] if len(sys.argv) > 3 else os.path.join(root, REC)).decode('utf8'))
paths = dict(re.findall(r'^\| `([A-Z]+-\d+)` \| `(sdlc/[^`]+)` \|', rec, re.M))
want = {k: v for k, *v in re.findall(r'^\| `([A-Z]+-\d+)` blobs \| `(\w{40})` \| `(\w{40})` \| (\w+) \| `(\w{40})` \|', rec, re.M)}
rows = re.findall(r'^\*\*([A-Z]-\d+[a-z]?)\. \[([A-Z]+-\d+)\][^\n]*\*\*\nOld:\n~~~text\n(.*?)\n~~~\n'
                  r'(?:New:\n~~~text\n(.*?)\n~~~|New: (\(line deleted\)))$', rec, re.M | re.S)
edits = [r for r in rows if r[0][0] != 'Z']
close = [r for r in rows if r[0][0] == 'Z']
bad = 0
def test(ok, *what):
    global bad
    if not ok: bad += 1
    print('ok ' if ok else 'BAD', *what)
def do(text, old, new, gone):
    """One replacement in a text with its own line endings."""
    m = re.search('\r?\n'.join(re.escape(l) for l in old.split('\n')) + ('\r?\n' if gone else ''), text)
    i = text.find('\n', m.start())
    if i < 0: i = text.rfind('\n')
    end = '\r\n' if text[i - 1] == '\r' else '\n'
    return text[:m.start()] + new.replace('\n', end) + text[m.end():]
def run(text, order, show, tag=''):
    text, first = dict(text), dict(text)
    for i, k, o, n, gone in order:
        s, b = lf(first[k]).count(o), (lf(text[k]).count(o), 0 if gone else lf(text[k]).count(n))
        good = b[0] == 1 and (b[1] == 0 or i == 'Z-2') and (s == 1 or i == 'Z-2')
        if b[0] == 1: text[k] = do(text[k], o, n, gone)
        a = (lf(text[k]).count(o), 0 if gone else lf(text[k]).count(n))
        good = good and a == (int(i in STAY), int(not gone))
        if show or not good:
            test(good, tag + i, k, 'old at start %d, old before %d, new before %d; old after %d, new after %d%s'
                 % ((s,) + b + a + (' (line deleted)' if gone else '',)))
    return text
def closing(text):
    out = run(text, close, True, 'close-out ')
    c = lf(out['CNTR-004'])
    test(c.count('Code not yet at v') == 0 and c.count('> - **K-') == 0, 'after the close-out: no list of open code, no item')
    test(lf(out['CNTR-006']).count(OPEN) == 0, 'after the close-out: no marker of open code in CNTR-006')
    test(c.count(X6) == 1, 'after the close-out: CR-018 X-6 finds its old text once')
    return out
start = {k: raw(os.path.join(root, p)).decode('utf8') for k, p in paths.items()}
kinds = {k: style(t) for k, t in start.items()}
test(len(edits) == 72 and len(close) == 8 and len({r[0] for r in rows}) == 80, 'texts read from the record:', len(edits), 'and close-out', len(close))
if mode in ('closeout', 'close'):
    out = closing(start)
    if mode == 'close' and not bad:
        for k in ('CNTR-004', 'CNTR-006', 'REQ-020'):
            with open(os.path.join(root, paths[k]), 'wb') as f: f.write(out[k].encode('utf8'))
        print('written: 3 documents')
else:
    if mode == 'applied': end = start
    else:
        for k in want: test(blob(lf(start[k])) == want[k][0], k, 'start blob is the recorded one; line ending', kinds[k])
        test(lf(start['CNTR-004']).count(X6) == 1, 'at the start: CR-018 X-6 finds its old text once')
        end = run(start, edits, True)
        test(run(start, edits[::-1], False) == end, 'reverse order gives the same texts')
    for i, k, o, n, gone in edits:
        c = (lf(end[k]).count(o), lf(end[k]).count(n))
        if c != (int(i in STAY), 1): test(False, i, k, 'at the end: old %d, new %d' % c)
    for k in want:
        print('    end', k, 'LF', blob(lf(end[k])), style(end[k]), blob(end[k]))
        test(blob(lf(end[k])) == want[k][1], k, 'end blob (LF form) is the recorded one')
        if style(end[k]) == want[k][2]: test(blob(end[k]) == want[k][3], k, 'end blob (working copy) is the recorded one')
    c = lf(end['CNTR-004'])
    test(c.count(X6) == 1, 'at the end: CR-018 X-6 finds its old text once')
    test(c.count('Code not yet at v') == 1 and c.count('> - **K-') == 1, 'at the end: one list of open code, one item')
    test(len(re.findall(r'^- \*\*Current version:\*\* v6 ', c, re.M)) == 1, 'at the end: the current version is v6')
    test(lf(end['CNTR-006']).count(OPEN) == 1, 'at the end: one marker of open code in CNTR-006')
    if mode == 'apply' and not bad:
        for k in want:
            with open(os.path.join(root, paths[k]), 'wb') as f: f.write(end[k].encode('utf8'))
        print('written:', len(want), 'documents')
    if mode == 'check': closing(end)
print('mode', mode, 'texts', len(edits), 'close-out', len(close), 'bad', bad)
sys.exit(1 if bad else 0)
```

- **Before applying:** `python -I -X utf8 cr020.py <repository> check` ends in `bad 0`, exit code 0.
- **Applying:** `… apply` ends in `written: 7 documents` and `bad 0`.
- **After applying:** `… applied` ends in `bad 0`. A further `check` reports `BAD`, as it must.
- **At U-086's close:** `… closeout`, then `… close`.

A-13 consists of three texts, so the script counts 72 texts for the 70 edits.

### The blobs

| Document | Start, LF | End, LF | Working copy | End, as the working copy is |
|----------|-----------|---------|--------------|-----------------------------|
| `CNTR-004` blobs | `c6c7794a4ac6de468af5c8bc09473ac22039287a` | `0b242f786e5adb487936025b122ba002bc3d46ca` | crlf | `1a69f7be928a175c147ab590b8961bd259e84114` |
| `CNTR-005` blobs | `bfe4440b8aeeb8fd4dfebb240f1433e2ab682b60` | `024056def3d6d42e6dd4a4f36efd2ef7b89574dd` | crlf | `ac94ed509789093446dc7865b07f6801d78a8c39` |
| `CNTR-006` blobs | `b821faf77b01f8d93359fb551167eebf9bc45ab0` | `8505ac86f27492eddcfd047e5cd6c701c3f714e1` | crlf | `f5f1affccb586e6643feeb3486120bffdd58d7fd` |
| `DES-005` blobs | `b34ae8eaacce172f1de460aaae597b7318c163da` | `042a1408bf15d734b8c658a70d4cfcf31ea47e10` | crlf | `60e53f77769e3650cb17d096f1f0056729c25205` |
| `DES-014` blobs | `42e76f7efe6bcb8ad3f8f02cadc211ff88de3965` | `1e6068184aa10823f23c2944c66876104bd8acb0` | lf | `1e6068184aa10823f23c2944c66876104bd8acb0` |
| `U-073` blobs | `92ec700dd0bb3b7eab3815f26630769d84284616` | `5851fad176cb42f35b2bf78f853ddcaf667bf7a4` | lf | `5851fad176cb42f35b2bf78f853ddcaf667bf7a4` |
| `U-086` blobs | `ded58b318f7cae4b3b316a1096faabc5c29f6834` | `d29c12554d42b5940e6a560ec7f0deddb7c833ab` | mixed | `9235e0aa92ca49fb686c43a96b73141c5df749a4` |

`mixed`: the file of U-086 has LF up to line 43 and CRLF from line 44 on, in this working copy only; git stores the LF form of all seven. In a checkout with other line endings only the "End, LF" column is compared.

**After the close-out edits,** if nothing else changes these three documents before U-086 closes (information; the script does not compare them):

| Document | LF | Working copy |
|----------|----|--------------|
| `CNTR-004` | `dfdcd6cebd814ff8ab3f72c9902b364f2126e2af` | `64e13bf953b9834c02abd16cfb44627136b1cacf` |
| `CNTR-006` | `63277172d49a4b36d7ba65baba9f94cf544091f1` | `396e716ebd83e96cee3c8fc4be4ad70830cb9d4e` |
| `REQ-020` | `6a9845ce49f81bc617ccf07b6db67c431b85d399` | `6a9845ce49f81bc617ccf07b6db67c431b85d399` |

If a hook of the framework changes `updated_at` when a document is written, the end blob differs and `applied` reports it. Then `git diff` must show that line as the only surplus.

### The output

Run on 2026-12-24, after the second pass of the review, with the script taken out of this record, on scratch copies outside the repository.

```text
$ cr020.py <copies as in the working copy> check
ok  texts read from the record: 72 and close-out 8
ok  CNTR-004 start blob is the recorded one; line ending crlf
ok  CNTR-005 start blob is the recorded one; line ending crlf
ok  CNTR-006 start blob is the recorded one; line ending crlf
ok  DES-005 start blob is the recorded one; line ending crlf
ok  DES-014 start blob is the recorded one; line ending lf
ok  U-073 start blob is the recorded one; line ending lf
ok  U-086 start blob is the recorded one; line ending mixed
ok  at the start: CR-018 X-6 finds its old text once
ok  A-1 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  A-2 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  A-3 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  A-4 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  A-5 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  A-6 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  A-7 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  A-8 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  A-9 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  A-10 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  A-11 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  A-12 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  A-13a CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  A-13b CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  A-13c CNTR-004 old at start 1, old before 1, new before 0; old after 1, new after 1
ok  B-1 CNTR-005 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  B-2 CNTR-005 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  G-1 CNTR-006 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  G-2 CNTR-006 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  G-3 CNTR-006 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  G-4 CNTR-006 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  G-5 CNTR-006 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  G-6 CNTR-006 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  G-7 CNTR-006 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  G-8 CNTR-006 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  G-9 CNTR-006 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  G-10 CNTR-006 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  G-11 CNTR-006 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  D-1 DES-005 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  D-2 DES-005 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  D-3 DES-005 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  D-4 DES-005 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  D-5 DES-005 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  D-6 DES-005 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  D-7 DES-005 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  D-8 DES-005 old at start 1, old before 1, new before 0; old after 1, new after 1
ok  E-1 DES-014 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  E-2 DES-014 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  S-1 U-073 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  S-2 U-073 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  S-3 U-073 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  S-4 U-073 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  S-5 U-073 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  S-6 U-073 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  S-7 U-073 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  S-8 U-073 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  S-9 U-073 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  S-10 U-073 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  S-11 U-073 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  S-12 U-073 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  S-13 U-073 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  S-14 U-073 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  S-15 U-073 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  S-16 U-073 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  T-1 U-086 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  T-2 U-086 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  T-3 U-086 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  T-4 U-086 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  T-5 U-086 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  T-6 U-086 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  T-7 U-086 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  T-8 U-086 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  T-9 U-086 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  T-10 U-086 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  T-11 U-086 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  T-12 U-086 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  T-13 U-086 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  T-14 U-086 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  T-15 U-086 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  T-16 U-086 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  T-17 U-086 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  T-18 U-086 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  reverse order gives the same texts
    end CNTR-004 LF 0b242f786e5adb487936025b122ba002bc3d46ca crlf 1a69f7be928a175c147ab590b8961bd259e84114
ok  CNTR-004 end blob (LF form) is the recorded one
ok  CNTR-004 end blob (working copy) is the recorded one
    end CNTR-005 LF 024056def3d6d42e6dd4a4f36efd2ef7b89574dd crlf ac94ed509789093446dc7865b07f6801d78a8c39
ok  CNTR-005 end blob (LF form) is the recorded one
ok  CNTR-005 end blob (working copy) is the recorded one
    end CNTR-006 LF 8505ac86f27492eddcfd047e5cd6c701c3f714e1 crlf f5f1affccb586e6643feeb3486120bffdd58d7fd
ok  CNTR-006 end blob (LF form) is the recorded one
ok  CNTR-006 end blob (working copy) is the recorded one
    end DES-005 LF 042a1408bf15d734b8c658a70d4cfcf31ea47e10 crlf 60e53f77769e3650cb17d096f1f0056729c25205
ok  DES-005 end blob (LF form) is the recorded one
ok  DES-005 end blob (working copy) is the recorded one
    end DES-014 LF 1e6068184aa10823f23c2944c66876104bd8acb0 lf 1e6068184aa10823f23c2944c66876104bd8acb0
ok  DES-014 end blob (LF form) is the recorded one
ok  DES-014 end blob (working copy) is the recorded one
    end U-073 LF 5851fad176cb42f35b2bf78f853ddcaf667bf7a4 lf 5851fad176cb42f35b2bf78f853ddcaf667bf7a4
ok  U-073 end blob (LF form) is the recorded one
ok  U-073 end blob (working copy) is the recorded one
    end U-086 LF d29c12554d42b5940e6a560ec7f0deddb7c833ab mixed 9235e0aa92ca49fb686c43a96b73141c5df749a4
ok  U-086 end blob (LF form) is the recorded one
ok  U-086 end blob (working copy) is the recorded one
ok  at the end: CR-018 X-6 finds its old text once
ok  at the end: one list of open code, one item
ok  at the end: the current version is v6
ok  at the end: one marker of open code in CNTR-006
ok  close-out Z-1 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 0 (line deleted)
ok  close-out Z-2 CNTR-004 old at start 0, old before 1, new before 1; old after 0, new after 1
ok  close-out Z-3 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  close-out Z-4 REQ-020 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  close-out Z-5 REQ-020 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  close-out Z-6 REQ-020 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  close-out Z-7 REQ-020 old at start 1, old before 1, new before 0; old after 1, new after 1
ok  close-out Z-8 CNTR-006 old at start 1, old before 1, new before 0; old after 0, new after 0 (line deleted)
ok  after the close-out: no list of open code, no item
ok  after the close-out: no marker of open code in CNTR-006
ok  after the close-out: CR-018 X-6 finds its old text once
mode check texts 72 close-out 8 bad 0
exit 0

$ cr020.py <the same> apply      (last lines)
written: 7 documents
mode apply texts 72 close-out 8 bad 0
exit 0

$ cr020.py <the same> applied      (last line)
mode applied texts 72 close-out 8 bad 0
exit 0

# the checks of U-073 (S-14), and the old one, before the close-out
grep -c "^- \*\*Current version:\*\* v6 " <CNTR-004>: 1
grep -c "Code not yet at v" <CNTR-004>: 1
grep -c "Code not yet at v5 (" <CNTR-004>: 0
grep -c "Not yet in the code" <CNTR-006>: 1

$ cr020.py <the same> check      (a second time: first BAD line and last line)
BAD CNTR-004 start blob is the recorded one; line ending crlf
mode check texts 72 close-out 8 bad 155
exit 1

$ cr020.py <the same> closeout      (last line)
mode closeout texts 72 close-out 8 bad 0
exit 0

$ cr020.py <the same> close      (last lines)
written: 3 documents
mode close texts 72 close-out 8 bad 0
exit 0

# the same checks after the close-out
grep -c "^- \*\*Current version:\*\* v6 " <CNTR-004>: 1
grep -c "Code not yet at v" <CNTR-004>: 0
grep -c "Code not yet at v5 (" <CNTR-004>: 0
grep -c "Not yet in the code" <CNTR-006>: 0

$ cr020.py <copies, all LF> check      (last line)
mode check texts 72 close-out 8 bad 0
exit 0

$ cr020.py <copies, all LF> apply      (last line)
mode apply texts 72 close-out 8 bad 0
exit 0

$ cr020.py <copies, all LF> applied      (last line)
mode applied texts 72 close-out 8 bad 0
exit 0

$ cr020.py <copies, all LF> check      (last line)
mode check texts 72 close-out 8 bad 153
exit 1

$ cr020.py <copies, all LF> closeout      (last line)
mode closeout texts 72 close-out 8 bad 0
exit 0

$ cr020.py <copies, all LF> close      (last line)
mode close texts 72 close-out 8 bad 0
exit 0

$ cr020.py <copies, all CRLF> check      (last line)
mode check texts 72 close-out 8 bad 0
exit 0

$ cr020.py <copies, all CRLF> apply      (last line)
mode apply texts 72 close-out 8 bad 0
exit 0

$ cr020.py <copies, all CRLF> applied      (last line)
mode applied texts 72 close-out 8 bad 0
exit 0

$ cr020.py <copies, all CRLF> check      (last line)
mode check texts 72 close-out 8 bad 155
exit 1

$ cr020.py <copies, all CRLF> closeout      (last line)
mode closeout texts 72 close-out 8 bad 0
exit 0

$ cr020.py <copies, all CRLF> close      (last line)
mode close texts 72 close-out 8 bad 0
exit 0

$ cr020.py <repository> check      (last line)
mode check texts 72 close-out 8 bad 0
exit 0
```

---

## A reading of the two contracts as amended

Version 5 was read in full; then the edits were applied to a scratch copy, and that text was read as a whole. After the reading one redundant clause of Rule 9 was removed (point 8), and that rule was read again. The review changed Rule 9 once more (who counts as busy, the accepted limit, the pointer to Rule 4b); it was read again after that too.

### The rules, invariants and operations against Rule 9

| Clause | Why it stands, or what it needed |
|--------|----------------------------------|
| INV-1 | Stands. It counts WorkManager's entries per unique name, not runs at work. `REPLACE` still stops a busy or waiting run of its name; the new run then waits until the old one has returned |
| INV-2 | Stands. Constraints are set at the enqueueing, and WorkManager holds them during the wait |
| INV-3 | Stands. The 300 s limit the delay WorkManager puts before a retry. A wait for a turn comes after the start, and a waiting run asks for no retry |
| INV-4, Rule 5 | Stand. The content trigger enqueues; it is no backup run and takes no turn |
| Rules 1, 2, 6 | Stand. No type crosses the port; no enqueue path changes; a restore is outside Rule 9 |
| Rules 3 and 8 | Needed a sentence each (A-7, A-10) |
| Rule 4 | Stands. "A running regular backup" includes one that waits for its turn: a restart does not cancel it either |
| Rule 4a | Stands. "Never" cancels `REGULAR` by name, waiting or not |
| Rule 4b | Needed A-8. Its other sentences stand, limit (2) included: a waiting regular run is left at the switch, ends at its turn and stays registered |
| Rule 7 | Stands and covers the cancel of a waiting run: "It MUST cooperatively cancel the running coroutine (unwinding at the next suspension point)". Its sentence that `cancelWaitingAutomatic()` "never stops a run it has read as running" stays true: a waiting run ends itself at its turn |
| "What the worker does when its job is cancelled" | Stands and covers a cancel during the wait: "When an exception reaches one of the worker's broad catches … while that job is cancelled, the run ends by throwing a `CancellationException` and returns no `Result`". It asks U-086 to wait inside the `try`, as the story plans |
| "Worker failure → retry", "Process death is not an error" | Stand. The order of arrival lives in the process and ends with it; the work itself is run again |
| "A cancel and a system stop end differently" | Needed A-9. "Returns to `ENQUEUED` and runs again" holds for a waiting run too |
| `scheduleIncoming`, `scheduleRegular`, `scheduleBootup` | Stand. They describe the enqueueing |
| `scheduleImmediate`, `scheduleManual` | Stand with Rules 3 and 8, which are the rules for them |
| `cancel`, `cancelRegular`, `cancelAll`, "Cancelling" | Stand: "cancel by unique name, which also stops a running run", a waiting one included |
| `cancelWaitingAutomatic` | Stands. **A second place for C-2 is not needed in this contract:** the interface comment, "Cancelling" and Rule 7 each point to Rule 4b. In DES-MODERNIZATION-005 two more places needed it (D-4, D-6) |
| `observe`, `SchedulerState` | Stand. `Running` would be the value for a waiting run; the operation is still a stub. Said in A-12 |
| Unique-name table, enum notes, `SchedulerConfig`, example payloads | Stand. They describe requests. No example shows an order of runs. The heading "(v4, v5)" stays, because the table does not change |
| Caller note, Consumers row | Stand. No caller changes |

### What the reading changed

1. **The subject of C-2.** With the story's words a waiting `MANUAL` run would have had to end when auto backup is off, against the next sentence of Rule 4b. A-8 names the two automatic types.
2. **"Whatever its type" in C-1** contradicted "`SKIP` likewise" in the same rule. A-11 lists the four types.
3. **"And then run" in Rule 9** contradicted Rule 4b for an automatic run whose turn comes with auto backup off. A-11 points to Rule 4b.
4. **"Waiting" has two meanings:** WorkManager's (`ENQUEUED`, `BLOCKED`; Rule 4b, `cancelWaitingAutomatic()`) and Rule 9's. The version 6 texts therefore say "waits for its turn", and A-8 says how WorkManager sees such a run.
5. **The Overview** says that a rule the legacy code did not have says so. The legacy service had a different rule (Evidence), so Rule 9 names it (A-2, A-11).
6. **The Notes** said that the javadoc names version 5, and would have looked like an omission (A-13b).
7. **"Previous version"** would have stood there twice (A-4).
8. **Rule 9** named the four types and then said "whichever of these types it has". The second clause is gone (A-11).

### CNTR-MODERNIZATION-006

Read in full before the edits; then the amended text was read as a whole.

1. **Eight places** would have contradicted the new value: the Preserved-Core note, the count, the list, `isRunning()`, the policy line, the Dependencies ("MUST NOT alter it"), the sentence that the contract "does not introduce new state semantics", and the Notes ("are exact"). G-2 to G-5 and G-8 to G-11 cover them. G-10 was found when the amended text was read, G-11 by the review.
2. **"The single source of truth" and "Is a sync running?"** (`:48-52`, `:165-166`, `:373`) can be read as an answer about any backup. It never was one: automatic runs reach no state. With a screen that says "waiting for another backup" the misreading comes easily, so G-6 says it at that place, with PO-P's story as a later one. The other two places are not edited.
3. **Running is not enough for the "Stop" label** (Evidence). G-6 therefore states the label and the Restore button as rules for the status row, beside `isRunning()`. The label and the disabled Restore button then stay through `LOGIN` and `CALC`, because those states set neither; this is read, not run.
4. **`SchedulerState` and `SmsSyncState`** are kept apart: each contract says that the other type is another one (A-12, G-6).
5. **Validation Rules 1 to 7** stand. The value is carried on `state` like every other, a waiting `BackupState` is a new instance, and the initial value stays `INITIAL`.
6. **A stop by the system during the wait** gives the screen no new state, because the mapping has no case for `ENQUEUED`; the row keeps the waiting text until the run starts again. It is the same today for a stopped manual backup. G-6 therefore promises a replacement only "after the wait". For U-086's planner to know; no edit.

### The two together

CNTR-MODERNIZATION-004 says who waits and that the worker publishes a progress state for a waiting `MANUAL` run; CNTR-MODERNIZATION-006 says what the screen makes of it. Both limit it to `MANUAL`, both name story U-086 as the one that builds it, and neither says anything about a notification.

After these changes I found no sentence in the new texts that contradicts another. Three older statements of CNTR-MODERNIZATION-006 are untrue and stay for a later revision ("Not touched, on purpose"). What U-086's planner needs is there: who waits, for whom, in which order, what ends the wait, what a cancel, a system stop and the switch-off do, and what is reported. The contract does not
promise a bound on the wait (Rule 9 names the blocked call as an accepted limit), a priority, anything about a restore, the words on the screen (they are PO-N's, in the story), or a notification that changes. How the lock is built stays with the plan.

---

## Cascade Analysis

**Root Layer:** Contracts (CNTR-MODERNIZATION-004; its consequence for the screen in CNTR-MODERNIZATION-006).
**Root Defect:** The contract regulates one run per name and says nothing about runs of different names.
**Cascade Direction:** Contract first, then the designs and the stories' texts (this record), then the code (U-086), then the requirement's note (Z-4 to Z-7) and the markers of open code (Z-1 to Z-3, Z-8).

### Searches

At `f5902188`, over `sdlc/artifacts/design`, `sdlc/artifacts/requirements`, the stories of sprint 025, `sdlc/artifacts/stories`, `app/src` and `README.md`, ignoring case, for: `CNTR-MODERNIZATION-004` with a version; "Rule 4b", "Rule 9"; "Code not yet at"; "two backups",
"another backup", "at the same time", "concurrent", "overlap", "side by side", "simultaneous", "single-flight"; "immediate"; `isWorking`, "already running"; `SmsSyncState`, `isRunning`.

| Place | What it says | Disposition |
|-------|--------------|-------------|
| CNTR-004 `:15`, `:34`, `:308-313`, `:335`, `:338`, `:342`, `:351`, `:352`, `:479-483` | see the edits | Changed by this record |
| CNTR-004 `:50`, `:89-91`, `:121`, `:129-131`, `:195`, `:299`, `:341`, `:350` and other "v5" marks | They mark in which version a sentence came in | Consistent already |
| CNTR-005 `:107`, `:170`, `:266`, `:269` | "immediate backup" | Consistent already: enqueueing, with the sentence at the post-condition (B-2) |
| CNTR-005 `:197-201` | Repeated broadcasts coalesce | Consistent already |
| CNTR-005 `:218` | "v5, Known gap" | Consistent already: the gap is still there |
| CNTR-006 `:57`, `:128`, `:138`, `:145-151`, `:166`, `:249`, `:258`, `:382`, `:406-408` | `SmsSyncState` has 11 constants; what counts as running; altering the carried types is "forbidden here" | Changed by this record (G-1 to G-11) |
| CNTR-006 `:45`, `:299-302`, `:356`, `:410` | The workers publish; `mayInterruptIfRunning()`; "Draft" | Another record's: a later revision of that contract (CR-018, "Not edited, on purpose") |
| CNTR-006 `:48-52`, `:373` | The one source of truth; "Is a sync running?" | Consistent with G-6, which says what it does not cover |
| DES-005 `:386`, `:387`, `:453`, `:473-475`, the risks, the Notes | see the edits | Changed by this record |
| DES-005 `:96`, `:99`, `:283`, `:381`, `:383-385`, `:426`, `:449`, `:515`, `:517` | Port block, INV-1, version marks, "immediate one-off" | Consistent already |
| DES-014 `:63-65` | "Where story S4 relies on CNTR-MODERNIZATION-004, v5 is meant" | Changed by this record: E-2 adds the present version; the dated note of CR-018 stays |
| DES-014 `:1837` | CNTR-006 at S4: tests unchanged | Consistent already: U-073's S4 changes no state type |
| Story U-073 `:184`, `:246`, `:361` | The `state` tests prove CNTR-006 | Consistent already; S-6 and S-14 check the marker |
| DES-014 `:1507-1512` | An immediate backup by broadcast; the auto-backup check, Rule 4b | Consistent already |
| DES-014, D14 as a whole | Its runs start one backup after another | Consistent already; no text on overlapping backups, as U-086's hand-over 2 expected |
| DES-012 `:185-208`, `:402`, `:606`, `:650-663`, `:826` | `scheduleImmediate()`, `scheduleManual()`, the `isWorking()` gate | Consistent already: the migration as designed, history |
| DES-007 `:72-73`, `:89`, `:115`, `:352`, `:359`, `:442` | 11 constants; the legacy "is it running" query | Consistent already: the state before the migration, history |
| DES-001 `:308` | v4 no longer describes the SMS receiver | Consistent already |
| DES-008, DES-013 | Nothing on these subjects | Consistent already |
| REQ-020 `:56` | Two backups at the same time; "a restore or another backup raises the watermark" | Close-out edit at U-086's close (Z-4 to Z-7). "If a restore, another backup or that run itself puts the watermark six hours or more above it" stays: a backup that follows can do that |
| REQ-005 `:89-93` | "Preserving all current scheduling behavior", read with the notes of CR-017 and CR-018 | Consistent already. The legacy service allowed one backup at a time; Rule 9 brings that back, with a wait instead of a drop (ruling 157). No criterion speaks of it |
| REQ-016 | Names the contract without a version | Consistent already |
| Story U-073 `:131`, `:132`, `:199`, `:200`, `:248`, `:260`, `:358` | v5; the order of Revision 4; the check for "Code not yet at v5 (" | Changed by this record |
| Story U-073 `:212` (IC-7 b), `:381` | The second press; "after U-074 to U-084" | IC-7 (b) consistent: the replacement starts and waits until the old run has returned. `:381` is a dated note; S-16 says what governs |
| Story U-085 | One backup at a time; ruling 162 on the restore | Consistent already. It quotes no text of the contract, and ruling 182 answers what its table leaves open |
| Story U-086 | v5; "its number is given when it is raised"; hand-overs 1, 2 and 5; the Terms (the work of a run, "Busy"), AC-9, IC-1, IC-3, IC-4 and the injection table, with the two sentences that follow from them | Changed by this record |
| Sprint plan `:66`, `:71`, `:161`, `:172` | Version 6 is still to be raised; U-073's text is due | Another's: the plan's next revision, which also places BUG-045 (Record 77) |
| CR-018, CR-019; stories U-074 to U-084, U-087 | v4, v5 | Records of their time |
| `app/src`: `BackupScheduler.java:36`, `:101`, `:179`; `WorkManagerScheduler.kt:507`; `App.java:382`; `BackupWorker.kt:77`, `:129`; the tests | "v5, Rule 4b" and other marks | Consistent already: v5 brought the clause in. The comment at `BackupWorker.kt:129-132` ("read once") is U-086's IC-4. `BackupScheduler.java:36` stays at v5 (ruling 183, point 2) |
| `README.md:318`, `strings.xml:170` | "tap Backup to back up at once", "back up now" | U-086's: kept true or changed there (its note from U-078) |

**Open bug records that name the contract:**

| Record | What it names | Disposition |
|--------|---------------|-------------|
| BUG-032 | INV-2 (item 1); "the change record for contract version 5" (`:212`) | No edit here. Item 2 is answered at U-086's close. Item 1 needs a change record of its own, against version 6 |
| BUG-033 | The contract, without a version | Consistent already |
| BUG-036 | "check it at version 5 before the fix is designed" | No edit: its planner reads the current version. What a restore reports does not change |
| BUG-040 | Rule 6, Error Handling | Consistent already: restore only |
| **BUG-043** | v5; Rules 4, 4a and 4b, with line numbers; the known-limit sentence of Rule 4a (its AC-16) | No edit. It needs a contract change record of its own, not written here; **its texts are to be made against version 6.** This record touches neither Rule 4a nor Rule 4b's sentence on the start of the process |
| BUG-035, BUG-045 | No clause and no version | Consistent already |

BUG-021 to BUG-027, BUG-029 and BUG-030 name older versions; they are records of closed or earlier work.

### Affected In-Progress Work

None is being built.

---

## Plan

- **Execution Window:** Inline, after approval, in one step and one commit of documents, before U-086 is planned in detail
- **Assigned To:** Orchestrator
- **Sprint:** 025, as start condition 2 of U-086

### Fix Checklist

1. [x] Rulings on the scope concerns (ruling 183). [x] Independent review, two passes (PASS); findings taken. [x] Approval of this record
2. [x] The seven documents have no uncommitted change (`git status --short`)
3. [x] Script, mode `check`: `bad 0`
4. [x] Script, mode `apply`: `written: 7 documents`, `bad 0`
5. [x] Script, mode `applied`: `bad 0`; `git hash-object` of each document gives the "End, LF" blob
6. [x] `git diff --stat` names the seven documents and what else the orchestrator changed; the frontmatter of the seven loads as YAML; `change_records` ends in CR-020 in all seven
7. [x] Searches: "Code not yet at" in CNTR-004 once (the list's first line); "Code not yet at v5" in U-073 none; "v5 is meant" in DES-014 once, in the note of CR-018, followed by the note of CR-020; "Not yet in the code" in CNTR-006 once
8. [x] "Execution" filled in; this record set to implemented; commit
9. [ ] **Stays open: Z-1 to Z-8,** by the orchestrator, when story U-086 closes, in a documents commit after `<end>`, which is not itself `<end>`. (X-6 of CR-018 stays open until story U-073 closes.)

If a text is changed in the review, the end blobs change too: `check` then reports `BAD` for them and prints the new ones.

---

## Scope Concerns

The first draft raised five. The orchestrator ruled on them on 2026-12-24 (**ruling 183**). **None is open.** It is in the decision appendix, Record 78.

| # | Question | Ruling | Place |
|---|----------|--------|-------|
| SC-1 | CNTR-MODERNIZATION-006 forbids, by its words, the state PO-N asks for | Amended additively in this record, with no more than the decision needs. PO-P's later story is not part of it | G-1 to G-11, Z-8, T-2, T-8, T-9 |
| SC-2 | The port's javadoc keeps "v5" | Accepted, until U-086 or a later story edits that file | A-13b |
| SC-3 | Two edits change what a criterion of U-073 asks | Accepted now; U-073's contract gate checks them | S-9, S-10 and the table above them |
| SC-4 | The correction of REQ-MODERNIZATION-020 as close-out edits here | Accepted | Z-4 to Z-7 |
| SC-5 | BUG-045 has no wave yet | The sprint plan's next revision places it after U-086. U-073's text names the order with it | S-6, S-13 |

---

## Not verified

- **Nothing of the app was run:** no Gradle, test, device or network. The code was read at `f5902188`.
- **Rule 9 is a target.** That a lock of the planned kind serves in order of arrival, can be cancelled while it waits and is given back in every case is U-086's obligation P-1 and its tests. If a sentence cannot be met, it comes back to a change record.
- **WorkManager's behaviour** (a stopped run returns to `ENQUEUED`, stops count as attempts, a replaced run that is blocked can still store its upload) is taken from the contract, story U-086 (F-4, F-11) and their gates. It was not read again in the library.
- **How the row looks in the new state,** and that no test lists every `SmsSyncState` constant, are from reading and searching.
- **That the app is one process** is U-086's fact F-1; not checked again.
- **The figures behind ruling 157** were not repeated.
- **The legacy rule** was read on the branch `master` only, not traced through every version.
- **Whether a framework hook** changes `updated_at` when the documents are written.
- **The documents' other line references** into code and into each other were not checked.
- **The script's mode `close`** was run on scratch copies only, on today's text of REQ-MODERNIZATION-020.

---

## Artifacts Consulted

| Artifact | Read |
|----------|------|
| Story U-086 | Full |
| CNTR-MODERNIZATION-004, CNTR-MODERNIZATION-005, CNTR-MODERNIZATION-006 | Full |
| DES-MODERNIZATION-005 | Full |
| DES-MODERNIZATION-014 | Frontmatter, notes at the top, D14 (the end), search hits |
| DES-MODERNIZATION-012 | Integration design (part), contracts (part), search hits |
| DES-MODERNIZATION-001, -007, -008, -013 | Search hits |
| REQ-MODERNIZATION-020 | Frontmatter, the note on overlapping operations, the end; search hits |
| REQ-MODERNIZATION-005 | Notes |
| Story U-073 | Full |
| Story U-085 | Search hits |
| BUG-032 (items 3 to 7, criteria), BUG-045 | As listed; the second to its supporting documentation |
| The other bug records that name the contract | Search hits |
| Sprint plan of sprint 025 | Revision 5 (part), wave table (part), search hits |
| CR-018 | Structure, edits of the version step, the list and its close-out edits, Amendment 1, the scripts, the addition of 2026-12-24 |
| CR-019 | Full |
| Decision appendix (path above) | Records 26, 65 to 67 and 74 to 78; rulings 153, 155, 157, 162, 175, 182, 183 |
| Plan of U-084, section 10.6 and row 14 of its section 2.1; its `contract-verification.md`, re-check of Amendment A5, sections 2 and 3 | Full |
| Code at `f5902188` | `BackupScheduler.java` (full), `WorkManagerScheduler.kt` (from its constants on), `BackupWorker.kt` (the start, the backup loop, Skip, the type), `RestoreWorker.kt` (the start), `WorkerCancellation.kt`, `BackupItemsFetcher.java` (the choice), `BackupType.java` (part), `MainViewModel.kt` (observation and mapping), `StatusPreference.java` (status and buttons), `SmsSyncState.java`, `State.java`, `BackupState.java`; search hits elsewhere |
| Code on `master` | `SmsBackupService.java` (`handleIntent()` and the checks after it) |

---

## Review (2026-12-24)

The independent review passed: no Blocker, five Shoulds, eight Coulds, four Observations. Its own run of the script gave the end blobs the record had then and refused a second application. All thirteen findings are taken, after a check against the code and the decisions.

| # | Severity | Finding | Result | Place |
|---|----------|---------|--------|-------|
| 1 | Should | Two texts of DES-MODERNIZATION-005 end a waiting automatic run whatever the setting is at its turn | Taken in the reviewer's words | D-4, D-6 |
| 2 | Should | Another app can start a backup that the screen shows, through the exported main screen | Taken; confirmed in the code (Evidence) | G-6 |
| 3 | Should | U-086's IC-3 would fail by its letter and leaves out CNTR-MODERNIZATION-006 | Taken in the reviewer's words | T-10 |
| 4 | Should | When the test of AC-24 (ii) releases the transport | Taken in the reviewer's words | S-10 |
| 5 | Should | The Plan put the close-out into U-086's closing commit, against "Order of application" | Taken in the reviewer's words | Plan, item 9 |
| 6 | Could | Rule 9: an automatic run that starts while auto backup is off | Taken in the reviewer's words | A-11 |
| 7 | Could | Rule 9: who counts as busy; the blocked call as an accepted limit | Taken in the reviewer's words. The ruled last sentence of the rule stays last | A-11 |
| 8 | Could | An eighth place in CNTR-MODERNIZATION-006, the Notes | Taken in the reviewer's words | G-11 |
| 9 | Could | The button says "Stop" only until it is pressed | Taken; confirmed (`StatusPreference.java:281-282`) | G-6 |
| 10 | Could | The Rule 9 row left out AC-7 | Taken in the reviewer's words | D-3 |
| 11 | Could | A further reader of `isRunning()` | Taken | Evidence; "Consumers of the screen's state type" |
| 12 | Could | Ruling 183 is in the decision appendix | Taken (Record 78) | Scope Concerns; Not verified |
| 13 | Could | A repeated broadcast while one waits | Taken, worded from Rule 5 of that contract and Rule 9; the unique name and `REPLACE` confirmed in the code | B-2 |

**From the observations, by the orchestrator's decision:** U-086's Terms and AC-9 follow ruling 182 (T-11, T-12). T-13 is mine: without it the story would still say that its criteria follow the brief on Skip. The reviewer's table of places that decide by the screen's state, and its note on the progress after a stop by the system, stand under the CNTR-MODERNIZATION-006 edits for U-086's planner. I read every line the table names.

### Second pass

The second review passed: no Blocker, all thirteen findings closed, T-11 to T-13 right against the code and the decisions. Its own run of the script, in a new folder, gave the end blobs the record had then and refused two wrong states. Its seven points are taken.

| # | Severity | Point | Result | Place |
|---|----------|-------|--------|-------|
| 1 | Should | IC-1 contradicts T-11, and Z-1 requires IC-1 | Taken in the reviewer's words | T-14 |
| 2 | Should | No injection makes the Skip cases fail, so AC-11 could not be met | Taken in the reviewer's words. M-15 fails both: a Skip that takes the lock waits for the busy backup, and a held Skip then keeps a backup waiting | T-15; the count in T-16 |
| 3 | Could | IC-4 leaves out the Skip | Taken in the reviewer's words | T-17 |
| 4 | Could | "Come before it" had lost its reference | Taken: the sentence on `SKIP` stands at the end | T-11 |
| 5 | Could | "Busy" in line with Rule 9 | Taken in the reviewer's words | T-18 |
| 6 | Could | The row C-5 of the id map | Taken in the reviewer's words | "How the ids map" |
| 7 | Could | Three stale places in this record | Taken | This section; "A reading of the two contracts"; "Searches" |

The reviewer's findings on where the lock can stand are with the notes for U-086's planner, under the CNTR-MODERNIZATION-006 edits.

---

## Execution

Applied by the orchestrator on 2026-12-24, after the second review pass (PASS), its seven points taken, and the record's approval (draft, in-review, approved through the Artifact Librarian). Applied before story U-086's start commit, as the order of application requires.

### Changes Made

| File | Change | Layer |
|------|--------|-------|
| `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md` | Edits A-1 to A-13: version 6, Rule 9, the sentences in Rules 3, 4b and 8 and in Error Handling, the list of open code with item K-5, the changelog, the notes | Contract |
| `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-005-backup-broadcast.md` | Edits B-1 and B-2 | Contract |
| `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-006-sync-state-repository.md` | Edits G-1 to G-11: the value `WAITING_BACKUP`, additive | Contract |
| `sdlc/artifacts/design/modernization/DES-MODERNIZATION-005-workmanager-scheduler-design.md` | Edits D-1 to D-8 | Design |
| `sdlc/artifacts/design/modernization/DES-MODERNIZATION-014-toolchain-runtime-libraries-platform-level-design.md` | Edits E-1 and E-2 | Design |
| `sdlc/artifacts/build/sprints/sprint-025/U-073-runtime-libraries-latest-stable.md` | Edits S-1 to S-16 (S-9 and S-10 change what a criterion asks) | Story text (not built) |
| `sdlc/artifacts/build/sprints/sprint-025/U-086-backups-wait-for-one-another.md` | Edits T-1 to T-18 (seven of them change a criterion or a definition) | Story text (not built) |

No code and no test is changed by this record; the code follows in story U-086.

### Verification Evidence

The script of the section "Applier's check", taken out of this record after its approval and run from a folder outside the repository:

- `check` before applying: `mode check texts 72 close-out 8 bad 0`, exit code 0. The seven documents had no uncommitted change.
- `apply`: `written: 7 documents`, `mode apply texts 72 close-out 8 bad 0`.
- `applied`: `mode applied texts 72 close-out 8 bad 0`.
- A further `check`: `bad 155`, exit code 1, as intended.
- `closeout` (the close-out edits simulated on the applied state): `bad 0`; CR-018's open edit X-6 still finds its old text once.
- `git hash-object` of the seven documents gives the "End, LF" blobs of the table, and with `--no-filters` the working-copy blobs; no hook changed `updated_at` in any of them.
- The frontmatter of all seven loads as YAML; `change_records` ends in CR-020 in all seven; the five contracts and designs are still `approved`, the two stories `planned`.
- Searches: "Code not yet at" in CNTR-004 once (the list's first line); "Code not yet at v5" in U-073 none; "v5 is meant" in DES-014 once; "Not yet in the code" in CNTR-006 once.
- `git diff --stat` named the seven documents and the decision appendix (Record 78, with ruling 183).

### Commit Traceability

| Commit | Date | Branch | Scope | Author |
|--------|------|--------|-------|--------|
| the commit that adds this record (its message names CR-020) | 2026-12-24 | `sdlc/modernization-plan` | this record, the seven documents, the decision appendix (Record 78) | Orchestrator |

**The close-out edits Z-1 to Z-8 are applied (2026-12-24, after story U-086's end commit `4f1d4fae`).** The conditions were read on that commit: `git grep -n "BackupTurn" 4f1d4fae -- app/src/main` shows the declaration (`service/BackupTurn.kt:35`) and one use (`service/BackupWorker.kt:154`); `git diff --name-only e4200ee4 4f1d4fae` prints nothing for `scheduler`, `service/RestoreWorker.kt` and `worker`; `git grep -c "WAITING_BACKUP" 4f1d4fae -- app/src/main` names `SmsSyncState.java`, `State.java`, `MainViewModel.kt`, `StatusPreference.java` and the worker; story U-086's AC-1 to AC-9 and IC-1, IC-2 pass in its end gate and in QA's own gate run (`sdlc/artifacts/build/sprints/sprint-025/U-086/qa-results.md`). The script, run from a folder outside the repository: `closeout` printed `mode closeout texts 72 close-out 8 bad 0`; `close` printed `written: 3 documents` and `mode close texts 72 close-out 8 bad 0`. `git hash-object` of the three documents gives the blobs of the table "After the close-out edits" in both forms (CNTR-004 `dfdcd6ce…` and, with `--no-filters`, `64e13bf9…`; CNTR-006 `63277172…` and `396e716e…`; REQ-020 `6a9845ce…`). CNTR-004 holds neither "K-5" nor "Code not yet at v6" any more; both contracts are still `approved`. Committed with the close of story U-086 (the commit names CR-020). **Nothing of this record is open.** One sentence of Rule 9 stays to be corrected by a later change record: its "Accepted limit" does not say that a blocked read has no total time limit (bug record BUG-049, AC-5).

---

## Closure

- **Root Cause Category:** A decided behaviour (ruling 157; the product owner's decisions of 2026-12-24) that the approved contracts did not yet allow: a contract change ahead of the story that builds it
- **Prevention Recommendation:** When a contract gives each kind of work its own name, it also says whether two kinds may work at the same time.
- **Closed By:** Orchestrator (the record is implemented; its close-out edits were applied on 2026-12-24 when story U-086 closed)
- **Date Closed:** 2026-12-24
