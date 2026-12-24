---
status: implemented
severity: medium
artifact_type: change-request
requirements:
  - REQ-MODERNIZATION-005
design_docs:
  - DES-MODERNIZATION-005
  - DES-MODERNIZATION-014
related_stories:
  - BUG-024
  - BUG-030
  - BUG-032
  - BUG-033
  - U-073
  - U-074
  - U-076
  - U-077
  - U-081
  - U-083
tags:
  - change-record
  - modernization
  - cntr-004
  - backup-scheduler
  - cancellation
  - retry-cap
  - auto-backup
  - product-owner-decision
id: CR-018
title: 'CNTR-MODERNIZATION-004 v5: what a cancelled or stopped run reports, switching auto backup off cancels waiting automatic backups, the retry cap applied where a run asks for a retry, and corrections'
type: ''
domain: change-records
summary: 'CNTR-MODERNIZATION-004 (backup scheduler, v4) moves to v5 in one step, as ruled (decision appendix, rulings 77, 82, 87, 93, 119): (1) what a cancelled, replaced or system-stopped backup or restore reports (story U-074, closed 2026-12-22); (2) switching auto backup off cancels automatic backups that are waiting while one that is running finishes, and a backup started by another app is not an automatic backup for this rule (the product owner''s decision of 2026-12-22; story U-083); (3) the retry cap is applied where a run asks for a retry, never at the start of a run (BUG-030; story U-081); (4) two sentences that the contract-verification gate of story U-076 found true only under a condition; (5) statements that are stale or false for other reasons (CR-017 concerns 7 and 8; the sentences story U-077''s gates listed). The designs and requirements that repeat these statements are corrected with it, and the text of story U-073 is brought up to date. No code changes by this record.'
updated_at: '2026-12-23T01:47:55.950Z'
---

# CR-018: Scheduler contract v5: cancelled and stopped runs, waiting backups when auto backup is switched off, the retry cap, and corrections

## Metadata

| Field | Value |
|-------|-------|
| **CR Number** | CR-018 |
| **Type** | DCR (Design Correction), with one rule that carries out a product-owner decision (Rule 4b) and a dated note on one approved requirement that changes no criterion |
| **Severity** | Medium |
| **Status** | Approved, with the orchestrator's rulings on its questions (2026-12-22, ruling 123, Record 35). The 93 edits were applied on `9d4e48bf` and committed as `2893e6a0`. The 30 edits of Amendment 1 are applied in the working tree; the orchestrator commits them. The 18 close-out edits are open. Frontmatter `status` is the record of state |
| **Reported By** | Requirements Analyst, on the orchestrator's rulings 77, 82, 87, 93 and 119 |
| **Date Reported** | 2026-12-22 |
| **Source** | Sprint work: story U-074 and its gates, the contract-verification gates of stories U-076 and U-077, BUG-030, the product owner's decision PO-D of 2026-12-22, and concerns 7 and 8 of CR-017 |

This record takes CNTR-MODERNIZATION-004 from version 4 to version 5. It edits approved text and the text of one planned
story. It edits no code and no test. It is applied inline, after approval, in a step of its own. It must be approved before
story U-081 is built (ruling 119) and before story U-073 is planned (ruling 87).

All line references are at commit `50480439` (`HEAD` when this was written), read with `git show`. `HEAD` is now `9d4e48bf` (story
U-079); the seven files this record edits are the same there, byte for byte, and have no uncommitted change. Rulings and Records are those of the decision appendix,
`sdlc/artifacts/build/feasibility/U-062/thunderbird-mail-libraries-feasibility-analysis.md`.

---

## Finding

### Description

1. **What a cancelled or stopped run reports.** The contract says that cancellation is terminal and not a failure (`:331`). It
   does not say what the worker returns or throws, and it does not separate a cancel from a stop by the system, after which the
   work runs again. Story U-074 (closed 2026-12-22, commit `fa01fd7a`) fixed the worker's behaviour.
2. **Switching auto backup off.** The product owner decided on 2026-12-22: "Cancel it (Recommended)", recorded as "Switching auto
   backup off also cancels automatic backups that are waiting; a backup that is already running finishes" (Record 26). The
   contract has no such rule. Its `cancelAll()` (`:106-107`), which `App` calls for every settings event, does the opposite in
   both directions: it leaves a waiting `INCOMING` backup and stops a running regular one.
3. **The retry cap (BUG-030).** INV-3 says the cap is applied "by capping retry scheduling" (`:280`). The code refuses the fifth
   start of a run instead, before it does any work, also when the earlier starts were only stopped by the system.
4. **Two sentences of v4 are true only under a condition:** "UPDATE keeps an existing registration (its id and schedule …)"
   (`:80-82`) and "it MUST NOT cancel or reset a registered or running regular backup" (`:319`).
5. **Other statements are stale or false:** the contract calls itself a draft, names two classes that no longer exist, gives
   return types the port never had, and lists open verification items that are long closed. The designs and requirements that
   repeat the changed statements, and story U-073, need the same corrections.

### Source of Truth

| Subject | Source |
|---------|--------|
| 1 | `sdlc/artifacts/build/sprints/sprint-025/U-074/contract-verification.md`, section 3 (the wording; ruling 87); the story, Implementation Notes and Review Findings; its plan, sections 2.2 to 2.4, 2.7 and 10; `WorkerCancellation.kt` and its six call sites at `50480439` |
| 2 | Record 26 (the decision, verbatim); rulings 82 and 119; story U-083, "Integration Contract References" |
| 3 | `sdlc/artifacts/stories/BUG-030-retry-cap-counts-stopped-runs.md`, "Contract impact"; ruling 93; story U-081, "Integration Contract References" |
| 4 | `sdlc/artifacts/build/sprints/sprint-025/U-076/contract-verification.md`, O-1, O-2 and O-3; rulings 87 and 88 |
| 5 | CR-017, Scope Concerns 7 and 8 and their rulings; `sdlc/artifacts/build/sprints/sprint-025/U-077/contract-verification.md`, O-3; the plan in the same folder, SC-7 and section 9 |
| Story U-073 | Rulings 87 and 108; Revision 4 of `sdlc/artifacts/build/sprints/sprint-025/sprint-plan.md`; the hand-overs of U-074, U-075, U-076, U-077, U-081 and U-083 |

### Evidence

#### E-1. The code at `50480439`

Paths are under `app/src/main/java/com/zegoggles/smssync/`.

| Fact | What the code does | Where |
|------|--------------------|-------|
| Cancelled run | `rethrowIfCancelled` returns if the job of the running coroutine is active. Otherwise it throws: a `CancellationException` as it is; for any other exception it logs one warning and throws the job's own `CancellationException` | `service/WorkerCancellation.kt` |
| Its six call sites | `BackupWorker.kt:173`; `RestoreWorker.kt:199`, `:274`, `:351`, `:437`; `WorkManagerCancelCollector.kt:54`. Each is the first statement of its catch | `git grep` |
| Typed catches, unchanged | `MailException` (retry); `RequiresLoginException` (failure); `SecurityException` in `BackupWorker` only. `RestoreWorker` has none, so there a `SecurityException` reaches the broad catch | `BackupWorker.kt:168`, `:223`, `:280-288`; `RestoreWorker.kt:194`, `:265-268` |
| Retry cap | Both workers return `Result.failure()` from attempt 4 on, before their `try`. Four places return a plain `Result.retry()` | `BackupWorker.kt:134-142`, `:171`, `:287`; `RestoreWorker.kt:151-158`, `:197`, `:272` |
| Switch-off | The settings event calls `rescheduleJobs()`: `cancelAll()` first, then nothing if auto backup is off | `App.java:290`, `:373-385` |
| `cancelAll()` | `cancelUniqueWork(REGULAR)` and `cancelUniqueWork(CONTENT_TRIGGER)` | `scheduler/WorkManagerScheduler.kt:403-413` |
| `observe()` | Returns a constant `SchedulerState.Enqueued`; no production caller | `WorkManagerScheduler.kt:448-450`; `git grep` |
| Runs started on the screen | `MainViewModel` maps `WorkInfo.State`; `FAILED` becomes a fixed exception text, without the reason | `activity/MainViewModel.kt:245-268`, `:285-293` |
| Port types | The scheduling operations return a nullable `ScheduledJob`, `observe` returns `SchedulerObservable<SchedulerState>`; the same at the port's first commit `f1c27969` | `scheduler/BackupScheduler.java` |
| `SchedulerState` | A flat enum with an extra `Unknown`, no cause, no progress | `scheduler/SchedulerState.java` |
| `LegacyScheduler`, `CompositeScheduler`, `BackupJobs`, `SmsBackupService` | No such class; the names occur only in comments | `git ls-tree`, `git grep` |
| Receivers that publish an event | `PackageReplacedReceiver` only | `git grep` for `SyncEvent` under `receiver/` |

#### E-2. The wording for subject 1, checked against what was built

The three bullets of the contract-verification report are taken over, with these changes. Each has a reason in the code or in a
ruling.

| Report | This record (C-39) | Reason |
|--------|--------------------|--------|
| "one of the worker's broad catches" | names them: `Exception`, in a restore also `IllegalStateException` | The five worker sites |
| "A typed exception (…, `SecurityException`)" | "in a backup also `SecurityException`" | `RestoreWorker` does not catch it by type |
| "stops count towards the worker's INV-3 cap, and the attempt that exceeds the cap returns `Result.failure()`" | the replacement sentence of BUG-030 | Ruling 93: the old sentence describes the defect |
| (nothing) | the accepted limit after four stops | Rulings 93 and 119 |
| "the end of an automatic run is not observed" | "the end of any other run (`INCOMING`, `REGULAR`, `BROADCAST_INTENT`) is not observed" | Under Rule 4b a broadcast run is not "automatic", but nobody observes it either |
| (nothing) | "These states are read in the library, not observed on a device" | U-074, Review Findings, "Not verified on a device" |

#### E-3. Search for sentences that would contradict version 5

Scope: all contracts, designs, requirements and epics (`sdlc/artifacts/design`, `sdlc/artifacts/requirements`) with `git grep` at
`50480439`; the open stories of sprint 025 and the open bugs, for the contract's name and "Code not yet at". Every hit was read
in its context.

| Pattern | Where it hits outside CNTR-004 and DES-005 | Result |
|---------|--------------------------------------------|--------|
| `cancel` | CNTR-002 (a dialog), CNTR-006, CNTR-007, DES-002, DES-007, DES-010, DES-012, DES-014 F-1, REQ-018, REQ-020 | None contradicts v5. DES-012 `:429-446` is a completed design. DES-014 F-1 stays true |
| `backoff`, `attempt`, `300s`, `Result.retry`, `Result.failure` | DES-003, EPIC-001, EPIC-002, REQ-003, REQ-005 `:56`, REQ-012 | They name the values 30 and 300, which do not change. REQ-005 gets a note (R-1) |
| `observe(`, `SchedulerState` | none | CNTR-004 and DES-005 only (C-17, C-23, C-38, C-39, D-2, D-7, D-11) |
| `auto backup` (any spelling) | CNTR-005 `:30`; CNTR-006 `:229`, `:244`; DES-014 `:1368-1370`, `:1489`; REQ-017 AC-11; REQ-020 `:90`, `:94` | CNTR-005 `:30` agrees with Rule 4b. DES-014: X-2g and "Not edited". The rest true |
| the backup type decides … | DES-014 `:1477` ("only affects the status display") | **False** under Rule 4b, and since U-075: E-2 |
| failure is surfaced … | CNTR-005 `:212-213` | **Contradicts** the recorded gap: B-1 (ruling 123) |
| `LegacyScheduler`, `CompositeScheduler` | none | CNTR-004: C-3, C-24, C-32, C-41, C-44; DES-005: migration history, D-17 says so |
| "keeps an existing registration", "new registration" | none | CNTR-004: C-12, C-19, C-21, C-40; DES-005: D-4, D-8, D-13 |
| "no restore scheduler" | none | CNTR-004: C-15, C-18, C-22; DES-005: D-18 |
| `operations` (the count nine or ten) | DES-012 `:828`, `:996` | Completed design, history |
| `SmsBroadcastReceiver`, "SMS receiver", "to be removed" | CNTR-006 `:44`; DES-014 `:56`, `:1339`, `:1368`, `:1423`; REQ-005 `:90` | N-1; the others are close-out edits X-2e to X-2i. `:1368` was not in U-077's list |
| "Code not yet at v4" | none | CNTR-004 `:181`, `:283`, `:291`, `:297`, `:461`; DES-005 `:517` |

**Files of the brief in which nothing repeats a changed statement:** DES-MODERNIZATION-008, DES-MODERNIZATION-001,
REQ-MODERNIZATION-001 and REQ-MODERNIZATION-013. They get no edit. In DES-008 the binding is `WorkManagerScheduler` alone
(`:132`, `:147`), which is what C-41 makes the contract say.

#### E-4. What emits the settings event (added with ruling 123; read at `9d4e48bf`)

`App.rescheduleJobs()` has one caller, the handler of `SyncEvent.AutoBackupSettingsChanged` (`App.java:281-292`). The start of the
process only sets the receivers' enabled state (`:258`). The event is emitted in three places in the code, and nowhere else:

| Emitter | When |
|---------|------|
| `SMSBackupPreferenceFragment.addPreferenceListener` (`:31-55`) | The user changes a preference it listens to: auto backup (`MainSettings.java:71`), the two schedules, "Require Wifi" and the old-scheduler switch (`AutoBackupSettings.java`), SMS and MMS backup and the call-log-after-call setting (`AdvancedSettings.java:172`, `:293`) |
| `AdvancedSettings.java:205` | The user grants the call-log permission there |
| `PackageReplacedReceiver.java:24-25` | After an app update (`MY_PACKAGE_REPLACED`) |

**No emitter was found on the way to the main screen.** `MainActivity.onCreate` and `MainViewModel` emit nothing of the kind.
`MainSettings.onResume` registers the listener and sets the values of two list preferences; the listener runs only on a change by the
user. That the library's `setValue` calls no change listener is recalled; for `setChecked` it was read by story U-083.

**The observation of 2026-12-22 on the Android 7.0 emulator** (opening the main screen with auto backup off was followed by
`autoBackupSettingsChanged()` and `cancelAll`) is explained by the update, not by the screen. In that step the APK had just been
installed over the existing one (`sdlc/artifacts/build/sprints/sprint-024/U-075/evidence/AC12-emulator.txt`, step (vi)). The same check
on Android 16 shows the order in its committed log: `MY_PACKAGE_REPLACED` and `now installed version: 1602`, two milliseconds later
`autoBackupSettingsChanged()`, then `cancelRegular` and `cancelAll` (`AC12-iii-log-attempt1.txt`, 17:04:22.095 to .115). For the
Android 7.0 run this is inferred, because its raw log is not in the repository: a line `now installed version` just before the event
would confirm it. Rule 4b and K-4 are worded for every emitter, so they do not depend on it.

---

## Triage

### Classification

- **Type:** DCR. The contract is silent, conditional or stale; one new rule carries out a decision of the product owner.
- **Root:** Design and contracts. For the retry cap and the switch-off the code is behind the target too; stories U-081 and U-083
  bring it there.
- **Layers affected:** design and contracts (5 files), requirements (1 file, a note), stories (1 file); code and tests later.
- **Severity justification:** Medium. Nothing that is being built waits for it: U-079 and U-071 touch no edited statement. It is a
  start condition of U-081 and U-083 and a precondition for planning U-073.

---

## The ruling on the version step

The contract's own rule (`:309`): breaking for **consumers** is a change to a method signature, the `BackupType` values or the
`SchedulerState` variants; breaking for the **behavioural contract** is a change to the four invariants.

| Part | For consumers | Behavioural contract | Ruling |
|------|---------------|----------------------|--------------------|
| 1. Report of a cancelled run | Nothing changes | No invariant; WorkManager's record does not depend on the worker's report | Not a break (already ruled, ruling 77) |
| 2. Switching auto backup off | One operation is added; no existing one changes | No invariant changes. What the user sees changes on purpose: a waiting incoming backup no longer runs, a running regular one is no longer cut off | Additive; new behaviour, gated by the Rule 4b tests; not a break (ruling 123) |
| 3. Retry cap | Nothing changes | INV-3's rule and values stay; the clause now says what is not a retry; `:310` classes the worker-side cap mechanism as non-breaking | Not a break |
| 4. Two conditions | Nothing changes | A description of what the approved mechanism already does | Not a break |
| 5. Corrections | The contract's return types now match the port; no code signature changes | None | Not a break |

**Consumers, checked one by one:**

| Consumer | Calls | Effect of version 5 |
|----------|-------|---------------------|
| `BackupBroadcastReceiver` | `scheduleImmediate()` | None. Its backup is neither cancelled nor refused by Rule 4b |
| `BootReceiver` | `scheduleBootup()` | None |
| `App` | `cancelAll()`, `scheduleRegular()`, `scheduleContentTrigger()` | Story U-083 calls the new operation for the switch-off; every other path stays |
| `BackupTriggerWorker` | `scheduleIncoming()` | None |
| `MainViewModel` | `scheduleManual()`, `scheduleRestore()` | None |
| `SmsBroadcastReceiver` | `scheduleIncoming()` | None; deleted by story U-077 |

**The version step:** v5, a whole number, in place; `status: approved` stays. One step for all five parts, as rulings 82 and 87 ask.

**Rule 4b changes what the user sees.** A waiting automatic backup no longer runs after auto backup is switched off, and a running
regular backup is no longer stopped by the switch. That is the product owner's decision of 2026-12-22 (Record 26). It is not a
breaking change for the contract's consumers: it adds an operation and a rule on when it is called, the consumers of the port are
all inside this app, and the tests of story U-083 gate the behaviour (ruling 123).

### Changed invariant and rule texts, in full

INV-1, INV-2 and INV-4 (clause and realization), and Rules 1, 2, 3, 4a, 5, 6 and 8 are untouched. In the INV-4 note only the name
of the list changes.

**INV-3**

| **INV-3 — backoff fidelity** | Retry MUST be **exponential, 30s initial, capped at 300s** — one strategy. The effective retry delay MUST never exceed 300s. A start that resumes work the system stopped, or work whose process died, is not a retry. Its wait is WorkManager's own, at most 5h after the last enqueue. (v5, CR-018) | `newRetryStrategy(RETRY_POLICY_EXPONENTIAL, 30, 300)` (`:205`) | `setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, SECONDS)`; because WorkManager's internal ceiling is `MAX_BACKOFF_MILLIS` (~5h), the **300s cap is re-imposed at the worker, at the point where a run asks for a retry**: when WorkManager would delay that retry by more than 300s, the run returns `Result.failure()` instead of `Result.retry()`. The cap never refuses a start. (v5, CR-018) |

**Rules 4, 4a and 4b** (4a is unchanged and is shown for its place)

> 4. **`scheduleBootup` honors `isAutoBackupEnabled()` and keeps the regular backup.** If auto-backup is off, it MUST `cancelAll()` (not schedule). Else it MUST register the regular periodic backup through the same request and policy as `scheduleRegular()` (`REGULAR`, `UPDATE`, `CANCEL_AND_REENQUEUE` only when `UPDATE` fails), with the 60s boot delay as the first-run delay of a new registration. It MUST NOT enqueue a one-time work under `REGULAR` and starts no separate boot backup. With a positive regular interval it MUST NOT cancel or reset a registered or running regular backup, except through the `CANCEL_AND_REENQUEUE` fallback after a failed `UPDATE`. That fallback replaces whatever is under `REGULAR`: normally the one-off an earlier build left there; after a storage or scheduling error inside WorkManager, the periodic registration, whose period then starts again. Moving the first run of a registration that has not run yet (`scheduleBootup()` block) is not a reset. (v5, CR-018) With a non-positive regular interval ("Never") it registers nothing and cancels an existing `REGULAR` work, including a periodic one that an earlier build registered under "Never"; there Rule 4a governs. The encryption-degraded check comes first and changes nothing (U-054). (v4, CR-017)
> 4a. **A non-positive regular interval means "Never".** `scheduleRegular()` (and the boot path) MUST register no regular backup when `getRegularTimeoutSecs() <= 0`, MUST cancel an existing `REGULAR` work, and returns no job. A positive interval below 15 minutes is raised to WorkManager's 15-minute minimum; every other positive value is used as given. The encryption-degraded check comes first and changes nothing (U-054). (v4, CR-017; the legacy rule, `BackupJobs.java:132`. Numbered 4a so that Rules 5 to 8 keep their numbers.)
> 4b. **Switching auto backup off cancels what is waiting and leaves what is running.** When auto backup is switched off, every automatic backup (`INCOMING`, `REGULAR`) that is waiting (`ENQUEUED` or `BLOCKED`, a wait after a retry or after a stop by the system included) MUST be cancelled, and the content trigger MUST be cancelled; an automatic backup that is running MUST NOT be stopped by the switch. An `INCOMING` or `REGULAR` run that starts while auto backup is off MUST end at once with `Result.success()`, without reading messages or connecting. `BROADCAST_INTENT`, `MANUAL`, `SKIP` and restore work are not affected. A backup started by another app's broadcast is not an automatic backup for this rule: it is neither cancelled nor refused (CNTR-MODERNIZATION-005; ruling 119). `BackupType.isBackground()` is also true for `BROADCAST_INTENT`, so it is not the test for this rule. "Switched off" means that `App` handles the settings event (`SyncEvent.AutoBackupSettingsChanged`) while `isAutoBackupEnabled()` is false, whatever emitted the event: a settings screen after the user changed a setting there, or `PackageReplacedReceiver` after an app update. The operation is then `cancelWaitingAutomatic()`. Starting the process or opening the main screen does not emit the event. Known limits: (1) A backup that starts between the reading of its state and its cancellation is stopped; WorkManager offers no atomic form. (2) A regular backup that was running at the switch stays registered when it ends; each later start ends at once, until the next settings event or app update cancels it. (3) Disconnecting the account stores "off" without the settings event, so the registrations stay until the event is next handled, and each start ends at once (BUG-033). (v5, CR-018; the product owner's decision of 2026-12-22, decision appendix, Record 26. The legacy code had no such rule. Numbered 4b so that Rules 5 to 8 keep their numbers.)

**Rule 7**

> 7. **`cancel` is structured.** It MUST cooperatively cancel the running coroutine (unwinding at the next suspension point) and clear any scheduled retry — not merely poll an `isCancelled()` flag. The same holds for `cancelRegular()` and `cancelAll()`. `cancelWaitingAutomatic()` is the exception on purpose: it never stops a run it has read as running (Rule 4b; v5, CR-018).

**Error Handling**

> - **Worker failure → retry under INV-3.** A failed `doWork()` returns `Result.retry()`; WorkManager re-enqueues under the EXPONENTIAL/30s policy, and a run whose retry would be delayed by more than 300s returns `Result.failure()` instead (INV-3). Non-retryable failures return `Result.failure()` and surface as `SchedulerState.Failed(cause)` (target; see "Known gap" below). For periodic work WorkManager does not record `FAILED`; the work waits for its next period.
> - **No silent swallowing across the port (target; not met today, see "Known gap" below).** Failures surface to consumers via `observe(jobKind)` emitting `SchedulerState.Failed`, replacing the Otto error-event path. The `SchedulerFailure` cause carries the app-owned reason (consistent with the preserved `LocalizableException` hierarchy in MU-000); no `com.fsck.k9.*` or raw provider exception type crosses this port (those are translated at the MailTransport ACL, MU-008 / a separate boundary).
> - **Process death is not an error.** A non-terminal `OneTimeWorkRequest`/`PeriodicWorkRequest` is re-executed by WorkManager after process death/reboot; restore resumes from the durable checkpoint. No restart machinery in the worker.
> - **Cancellation is terminal, not failure.** A structured-cancelled job emits `SchedulerState.Cancelled`, distinct from `Failed`.
> - **What the worker does when its job is cancelled (v5, CR-018; story U-074).** The state of the job running the worker decides, not the type of the exception. When an exception reaches one of the worker's broad catches (`Exception`; in a restore also `IllegalStateException`) while that job is cancelled, the run ends by throwing a `CancellationException` and returns no `Result`; an exception that is not a cancellation is logged once as a warning first. An exception that is caught by its own type before that (`MailException`, `RequiresLoginException`, in a backup also `SecurityException`) keeps its mapping, and a run that meets no further cancellation check may finish normally; WorkManager does not apply the `Result` of a stopped run. A `CancellationException` thrown while the job is active is a failure. (Read in WorkManager 2.9.1 and 2.12.0.)
> - **A cancel and a system stop end differently (v5, CR-018).** For a cancel or a `REPLACE`, WorkManager sets the work to `CANCELLED` before it stops the run; a `REPLACE` then deletes that record, so an observer of the unique name sees only the new work. A stop by the system (constraints lost, quota, time limit) is not terminal: the work returns to `ENQUEUED` and runs again. Neither is recorded as `FAILED`. A stopped run counts as a run attempt. Stops therefore lengthen the delay of a later retry and can bring it over the INV-3 cap, but no number of stops refuses a start. Accepted limit: after four stops by the system, the first real mail failure of one-time work ends it as failed without a retry; nothing confirmed is lost, and for a backup the next trigger continues above the watermark. These states are read in the library, not observed on a device; story U-073 observes them.
> - **Known gap (v5, CR-018).** `WorkManagerScheduler.observe()` is a stub that always holds `SchedulerState.Enqueued`, and no production code calls it. `SchedulerState.Failed` and `SchedulerState.Cancelled` are therefore not emitted; the code's `SchedulerState` is a flat enum with an additional `Unknown` and carries no cause and no progress. For a backup or restore started on the screen, `MainViewModel` maps `WorkInfo.State` to the status shown, without the failure reason; the end of any other run (`INCOMING`, `REGULAR`, `BROADCAST_INTENT`) is not observed. No story owns this gap.

### Unique work names and policies after the change

| Unique name | Request and policy | Enqueued by | When auto backup is switched off (Rule 4b) | Start with auto backup off |
|-------------|--------------------|-------------|--------------------------------------------|----------------------------|
| `REGULAR` | periodic, at least 15 min; network per `isWifiOnly()`; `UPDATE`, `CANCEL_AND_REENQUEUE` only when `UPDATE` fails; first-run delay 60 s when the boot path makes a new registration **or updates one that has not run yet** | `scheduleRegular()`, `scheduleBootup()` | waiting: cancelled by id; running: finishes | ends at once, `Result.success()` |
| `INCOMING` | one-off, delay `getIncomingTimeoutSecs()`; network per `isWifiOnly()`; `REPLACE` | `scheduleIncoming()` | waiting: cancelled by id; running: finishes | ends at once, `Result.success()` |
| `CONTENT_TRIGGER` | periodic 15 min, content-URI triggers; no network constraint, no backoff; `UPDATE` | `scheduleContentTrigger()` | cancelled by name | — (`scheduleIncoming()` declines) |
| `BROADCAST_INTENT` | one-off, no constraint, no delay; `REPLACE` | `scheduleImmediate()` | not touched | runs |
| `MANUAL`, `SKIP` | the same | `scheduleManual(type)` | not touched | runs |
| restore name | the same | `scheduleRestore(config)` | not touched | runs |

Backoff for all backup and restore work: `EXPONENTIAL` 30 s; the 300 s cap applies where a run asks for a retry. Only the `REGULAR`
row of the contract's table changes (C-19); the two right-hand columns are in the contract as Rule 4b and the "Cancelling"
paragraph (C-20). The columns on Rule 4b are true once U-083 is done, the `REGULAR` row once U-076 is done.

---

## Impact Analysis

### Layer Impact Matrix

| # | Layer | Affected? | Files | Changes | Action |
|---|-------|-----------|-------|---------|--------|
| 1 | Ground truth: Record 26, the rulings, the gate reports, the code at `50480439` | Read only | see Source of Truth | — | None |
| 2 | Requirements | Yes, a note | REQ-MODERNIZATION-005 | 2 | R-0, R-1 |
| 3 | Contracts | Yes | CNTR-MODERNIZATION-004 (46), -005 (2), -006 (2) | 50 | C-0 to C-45, B-0, B-1, N-0, N-1 |
| 4 | Designs | Yes | DES-MODERNIZATION-005 (19), -014 (3) | 22 | D-0 to D-18, E-0 to E-2 |
| 5 | Stories | Yes, one | U-073 | 19 | S-0 to S-18 |
| 6 | Application code | Later | U-081: `service/BackupWorker.kt`, `service/RestoreWorker.kt`, one new file. U-083: `App.java`, `scheduler/BackupScheduler.java`, `scheduler/WorkManagerScheduler.kt`, `service/BackupWorker.kt` | — | Not by this record |
| 7 | Tests | Later | The new test classes of U-081 and U-083 | — | Not by this record |
| 8 | Documentation | No | `README.md:141-146` ("even when Auto Backup is disabled") agrees with Rule 4b | — | None |

Total: 93 edits in 7 files, and 15 close-out edits.

### What each story must cite

**U-081 (retry cap).** This record and contract v5: INV-3 (C-25, C-26), the first bullet of Error Handling (C-36), the sentences on
stopped runs in C-39, item K-3 (C-30); DES-005 D-3, D-5, D-12, D-15. The sentences of its IC-3 are in the contract word for word. At
its close: X-4.

**U-083 (waiting backups).** This record and contract v5: Rule 4b (C-34), the operation and the `cancelAll()` text (C-16),
"Cancelling" (C-20), Rule 7 (C-35), item K-4 (C-30); DES-005 D-1, D-6 (first row), D-9, D-10, D-14, D-16. The name
`cancelWaitingAutomatic()`, a working name in the story, is the contract's name (ruling 123). If the story's plan proposes
another name, it raises that as a scope concern, and the contract's text is corrected with close-out edit X-5a. The port's javadoc then names eleven
operations and v5 (its P-5, C-44). At its close: X-5a and X-5b.

**U-076.** Built against the clauses of v4, which v5 keeps, with the conditions of C-9, C-12, C-19, C-21, C-33 and C-40; its plan
already states both conditions (section 8.5). Its javadoc edit names v4; that is not an error, and U-083 raises it. At its close:
X-1a and X-1b as written here.

**U-077.** Built against the Consumers row, the INV-4 note and the content-trigger example. This record changes only the name of the
list in the note (C-27) and adds callers to the row (C-4). At its close: X-2a to X-2i as written here. Two texts of the story and its
sibling are superseded: "Once U-077 has also closed, the whole blockquote goes" (U-076, `:627`; U-077 plan, 8.1). The list now has
K-3 and K-4, so only the K-2 line goes; U-077's plan already says to look first.

**U-073.** Contract v5 with an empty list, Rules 4, 4a and 4b, INV-3 and Error Handling (S-17); its new criteria AC-23, AC-24, IC-7
and IC-8 (S-9, S-10). At its close: X-6.

### Interaction with U-073 (WorkManager 2.12.0)

- The statements on a cancel, a `REPLACE` and a system stop were read in 2.9.1 and in 2.12.0 and are the same in both. What was
  taken from another report and not read again is listed in U-074's contract verification, section 8.
- The attempt count is raised and reset the same way in both versions (BUG-030, item 7). The new option
  `setBackoffForSystemInterruptions()` stays off.
- The `UPDATE` repair covers more failures in 2.12.0, because the whole update reports through the `Operation`. C-33 is worded for
  both versions.
- For Rule 4b only the cancel itself was read in 2.12.0 (U-083, L1). U-073 re-reads the rest.
- REQ-MODERNIZATION-016 AC-8 ("every test covering CNTR-MODERNIZATION-004 passes unmodified") now covers the tests of U-074, U-076,
  U-081 and U-083 as well.

### Affected In-Progress Work

| Story | Phase | Action |
|-------|-------|--------|
| U-079 | implemented at `9d4e48bf` | None: one file of the look-back; no edited statement |
| U-071 | plan through its gates | None. Its story names the contract at v3 (`:350`) and relies on no clause that changes |
| U-072, U-078, U-082, U-084 | planned | None |
| U-076, U-077 | plans through their gates | None before the build; the close-out edits are restated here |
| U-081, U-083 | planned, no plan yet | Their start condition 3 is met when this record is approved and applied |
| U-073 | planned, no plan yet | Edits S-0 to S-18 |

---

## Proposed Change

### How the edits are written

- Each edit has a number, the file, the line at `50480439` as a help, the exact old text and the exact new text. **Apply by the
  text, not by the line.** Blank lines and leading spaces inside a block belong to the text; the line break before the closing
  fence does not.
- Every old text occurs exactly once in its file at `50480439`. Where an edit inserts, the old text spans the place of the
  insertion, so that it is gone afterwards.
- Apply the edits in the order given. No two edits change the same words. C-30 and C-31 share the heading `### Changelog` as an
  anchor; both orders work.
- The committed files have LF line endings. In this checkout CNTR-004, CNTR-005, CNTR-006 and DES-005 have CRLF; keep the line
  endings each file has. The check reads both.
- `id`, `status` and `artifact_type` of every file stay.

### Dated-note and frontmatter convention

As in CR-017: `CR-018` is added to `change_records` of every edited file; the contract gets a new version line, a changelog entry and
a Notes bullet; DES-005 and REQ-005 get a dated paragraph, DES-014 a dated note. In CNTR-005 and CNTR-006 one passage each changes
and names this record in the text; their own versions do not change, because nothing a sender or a collector relies on changes.

The contract's list of open code is kept and renamed **"Code not yet at v5"**. Its first line gives the old name, so that the v4
changelog entry, which is history and is not edited, still leads somewhere. K-1 and K-2 stay word for word. Sentences that become
true only when a story closes are close-out edits.

| File key | Path |
|----------|------|
| `CNTR-004` | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md` |
| `CNTR-005` | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-005-backup-broadcast.md` |
| `CNTR-006` | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-006-sync-state-repository.md` |
| `DES-005` | `sdlc/artifacts/design/modernization/DES-MODERNIZATION-005-workmanager-scheduler-design.md` |
| `DES-014` | `sdlc/artifacts/design/modernization/DES-MODERNIZATION-014-toolchain-runtime-libraries-platform-level-design.md` |
| `REQ-005` | `sdlc/artifacts/requirements/modernization/REQ-MODERNIZATION-005-migrate-scheduler-to-workmanager.md` |
| `U-073` | `sdlc/artifacts/build/sprints/sprint-025/U-073-runtime-libraries-latest-stable.md` |

### CNTR-MODERNIZATION-004, edits C-0 to C-45

**C-0. [CNTR-004] `:15-16` — Frontmatter, `change_records`**
Old:
~~~text
  - CR-017
id: CNTR-MODERNIZATION-004
~~~
New:
~~~text
  - CR-017
  - CR-018
id: CNTR-MODERNIZATION-004
~~~

**C-1. [CNTR-004] `:25-27` — One-line note: the status words (CR-017 concern 7 a)**
Old:
~~~text
verified line-for-line against `BackupJobs.java`. Draft; not finalized.

## Overview
~~~
New:
~~~text
verified line-for-line against `BackupJobs.java`.

## Overview
~~~

**C-2. [CNTR-004] `:33` — Overview: "current" legacy class, and rules the legacy code did not have**
Old:
~~~text
so that the WorkManager adapter is a mechanical translation of the current `BackupJobs.java` behavior, not a reinterpretation of it.
~~~
New:
~~~text
so that the WorkManager adapter is a mechanical translation of the behavior of the legacy `BackupJobs.java` (deleted by story U-017), not a reinterpretation of it. Where a later version adds a rule the legacy code did not have (v5, Rule 4b), the rule says so.
~~~

**C-3. [CNTR-004] `:43` — Contract Boundary, the debug-only producer row (concern 7 b)**
Old:
~~~text
| **Producer (debug-only impls)** | `LegacyScheduler` (wraps today's `BackupJobs`) and `CompositeScheduler` (delegates to both, logs divergence) | app (debug) | Parallel-run / branch-by-abstraction validation only; never in release builds. |
~~~
New:
~~~text
| **Producer (debug-only impls)** | None. `LegacyScheduler` (wrapped `BackupJobs`) and `CompositeScheduler` (delegated to both, logged divergence) no longer exist | — | History: they served the parallel run before the cutover of story U-017. |
~~~

**C-4. [CNTR-004] `:44` — Contract Boundary, Consumers row: the callers that are missing**
Old:
~~~text
content-URI observer path (the content-trigger worker), settings UI. From v4
~~~
New:
~~~text
content-URI observer path (the content-trigger worker), settings UI, `App` (it handles the settings event that the settings UI and the package-replaced receiver raise), the main screen's view model (manual backup, Skip, restore). From v4
~~~

**C-5. [CNTR-004] `:47` — The Consumers line under the table (concern 7 e)**
Old:
~~~text
**Consumers:** the services/receivers/UI that currently construct and call `BackupJobs` directly; rewired to depend on the injected `BackupScheduler` (Hilt-provided per DES-008).
~~~
New:
~~~text
**Consumers:** the components of the Consumers row. None constructs `BackupJobs` any more; each uses the Hilt-provided `BackupScheduler` (DES-008), by injection or, in the receivers, through `App.getScheduler(context)`.
~~~

**C-6. [CNTR-004] `:49` — The caller note (concern 7 e)**
Old:
~~~text
> Verified caller note (DES-MODERNIZATION-005 §System Architecture): the only `BackupJobs` constructor call sites confirmed are `new BackupJobs(this)` in `SmsJobService.getBackupJobs()` (`SmsJobService.java:147`) and the public `BackupJobs(Context)` constructor used by external entry points. The full set of external `BackupJobs` call sites across receivers/settings is **scope-assumed, not yet grep-verified** in the design session — it must be grep-confirmed at implementation planning time before this contract's consumer list is treated as exhaustive.
~~~
New:
~~~text
> Caller note (v5; `git grep` over `app/src/main` at commit `50480439`). `BackupJobs` and `SmsJobService` no longer exist. The production callers of the port are `BackupBroadcastReceiver` (`scheduleImmediate`), `BootReceiver` (`scheduleBootup`), `App` (`cancelAll`, `scheduleRegular`, `scheduleContentTrigger`), `BackupTriggerWorker` (`scheduleIncoming`) and `MainViewModel` (`scheduleManual`, `scheduleRestore`). `SmsBroadcastReceiver` also calls `scheduleIncoming` until story U-077 deletes it; it is not delivered its broadcast. `cancelRegular` is called only inside the adapter; `cancel(jobKind)` and `observe` have no production caller. The cancel button of the main screen does not go through the port: `WorkManagerCancelCollector` calls WorkManager's `cancelUniqueWork` for the unique name of the run.
~~~

**C-7. [CNTR-004] `:59-60` — Interface, the scheduling heading and `scheduleIncoming()`: return type (concern 7 c)**
Old:
~~~text
  // --- scheduling (surface derived directly from BackupJobs.java public methods) ---
  scheduleIncoming(): Unit
~~~
New:
~~~text
  // --- scheduling (surface derived directly from BackupJobs.java public methods) ---
  // Each returns the enqueued job as a ScheduledJob (core value object: unique-work name
  // and a description), or null when nothing was enqueued.
  scheduleIncoming(): ScheduledJob?
~~~

**C-8. [CNTR-004] `:63` — Interface, `scheduleRegular()`: return type**
Old:
~~~text
  scheduleRegular(): Unit
~~~
New:
~~~text
  scheduleRegular(): ScheduledJob?
~~~

**C-9. [CNTR-004] `:67-68` — Interface, `scheduleRegular()`: when the fallback runs**
Old:
~~~text
      // CANCEL_AND_REENQUEUE (the periodic REPLACE). (BackupJobs.java:78)
      // interval = getRegularTimeoutSecs();
~~~
New:
~~~text
      // CANCEL_AND_REENQUEUE (the periodic REPLACE). (BackupJobs.java:78) A storage or
      // scheduling error inside WorkManager also makes UPDATE fail; the re-registration
      // then replaces a healthy registration (v5, CR-018; Rule 4).
      // interval = getRegularTimeoutSecs();
~~~

**C-10. [CNTR-004] `:72` — Interface, `scheduleContentTrigger()`: return type**
Old:
~~~text
  scheduleContentTrigger(): Unit
~~~
New:
~~~text
  scheduleContentTrigger(): ScheduledJob?
~~~

**C-11. [CNTR-004] `:76` — Interface, `scheduleBootup()`: return type**
Old:
~~~text
  scheduleBootup(): Unit
~~~
New:
~~~text
  scheduleBootup(): ScheduledJob?
~~~

**C-12. [CNTR-004] `:80-83` — Interface, `scheduleBootup()`: what `UPDATE` keeps (U-076 contract verification, O-1)**
Old:
~~~text
      // BOOT_BACKUP_DELAY = 60s as the first-run delay of a new registration. UPDATE
      // keeps an existing registration (its id and schedule; a running regular backup
      // is not cancelled). Never enqueues a one-time REGULAR work and starts no separate
      // boot backup. (BackupJobs.java:86-97, :56; v4, CR-017; Rule 4)
~~~
New:
~~~text
      // BOOT_BACKUP_DELAY = 60s as the first-run delay of a new registration. UPDATE
      // keeps an existing registration: its id, and its schedule once it has run. A
      // registration that has not run yet gets its first run at its original enqueue
      // time plus the delay of the latest call (60s from the boot path, none from
      // scheduleRegular()). UPDATE does not cancel a running regular backup. Never
      // enqueues a one-time REGULAR work and starts no separate boot backup.
      // (BackupJobs.java:86-97, :56; v4, CR-017; v5, CR-018; Rule 4)
~~~

**C-13. [CNTR-004] `:84` — Interface, `scheduleImmediate()`: return type**
Old:
~~~text
  scheduleImmediate(): Unit
~~~
New:
~~~text
  scheduleImmediate(): ScheduledJob?
~~~

**C-14. [CNTR-004] `:89` — Interface, `scheduleManual()`: return type**
Old:
~~~text
  scheduleManual(backupType: BackupType): Unit          // NEW (v2;
~~~
New:
~~~text
  scheduleManual(backupType: BackupType): ScheduledJob? // NEW (v2;
~~~

**C-15. [CNTR-004] `:101-103` — Interface, `scheduleRestore()`: return type**
Old:
~~~text
  scheduleRestore(config: RestoreSchedulerConfig): Unit
      // one-off restore; resumable via durable WorkManager checkpoint (NEW —
      // there is no restore scheduler in current source). (DES-005 AC-6)
~~~
New:
~~~text
  scheduleRestore(config: RestoreSchedulerConfig): ScheduledJob?
      // one-off restore; resumable via durable WorkManager checkpoint (new with
      // WorkManager; the legacy source had no restore scheduler). (DES-005 AC-6)
~~~

**C-16. [CNTR-004] `:107-109` — Interface, the cancellation block (U-083 hand-over, items 2 and 3)**
Old:
~~~text
      // cancelRegular() + cancel content-trigger. (BackupJobs.java:103)
  cancelRegular(): Unit
      // cancel the periodic backup. (BackupJobs.java:108)
~~~
New:
~~~text
      // cancelRegular() + cancel content-trigger. (BackupJobs.java:103)
      // It also stops a running regular backup. The switch-off of auto backup does not
      // use it (Rule 4b). It does not touch INCOMING. (v5, CR-018)
  cancelRegular(): Unit
      // cancel the periodic backup, waiting or running. (BackupJobs.java:108)
  cancelWaitingAutomatic(): Unit                        // NEW (v5; CR-018, story U-083)
      // cancels the content trigger and every INCOMING and REGULAR entry that is
      // waiting; leaves running entries (Rule 4b). Used when auto backup is switched off.
~~~

**C-17. [CNTR-004] `:115-117` — Interface, `observe()`: return type and state today (concern 7 c; U-074 contract verification)**
Old:
~~~text
  observe(jobKind: BackupType): Flow<SchedulerState>
      // observable job state + progress; replaces the Otto App.post(BackupState)
      // path. Backed by WorkManager WorkInfo. (DES-005 §Observability validation)
~~~
New:
~~~text
  observe(jobKind: BackupType): SchedulerObservable<SchedulerState>
      // Target: observable job state + progress, backed by WorkManager WorkInfo; replaces
      // the Otto App.post(BackupState) path. (DES-005 §Observability validation)
      // Not met: the implementation is a stub ("Known gap" under Error Handling, v5).
~~~

**C-18. [CNTR-004] `:120` — Surface provenance: the net-new operations**
Old:
~~~text
`scheduleRestore`, `cancel(jobKind)`, and `observe` are net-new (AC-6, AC-2/AC-3, observability) — there is no restore scheduler in current source, so restore has **no** current backoff/constraint value to preserve.
~~~
New:
~~~text
`scheduleRestore`, `scheduleManual` (v2), `cancel(jobKind)`, `cancelWaitingAutomatic` (v5) and `observe` are net-new (AC-6, REQ-MODERNIZATION-013, AC-2/AC-3, Rule 4b, observability). The legacy source had no restore scheduler, so there was no restore backoff or constraint value to preserve.
~~~

**C-19. [CNTR-004] `:174` — Unique-name table, the `REGULAR` row: the first-run delay**
Old:
~~~text
first-run delay 60s when the boot path makes a new registration |
~~~
New:
~~~text
first-run delay 60s when the boot path makes a new registration or updates one that has not run yet |
~~~

**C-20. [CNTR-004] `:181` — Below the unique-name table: how each cancel works, and the name of the list**
Old:
~~~text
No `BOOT` unique name is used. See "Code not yet at v4" for the rows the code reaches only with a later story.
~~~
New:
~~~text
**Cancelling (v5, CR-018).** `cancel(jobKind)`, `cancelRegular()` and `cancelAll()` cancel by unique name, which also stops a running run. `cancelWaitingAutomatic()` cancels `CONTENT_TRIGGER` by name and each waiting `INCOMING` and `REGULAR` entry by its id, and leaves a running one (Rule 4b).

No `BOOT` unique name is used. See "Code not yet at v5" for the rows the code reaches only with a later story.
~~~

**C-21. [CNTR-004] `:203-204` — `SchedulerConfig`, the boot comment of `initialDelaySecs`**
Old:
~~~text
                                           // first-run delay of a new REGULAR registration (v4)
  recurring: Boolean
~~~
New:
~~~text
                                           // first-run delay of a new REGULAR registration (v4)
                                           // or of one that has not run yet (v5)
  recurring: Boolean
~~~

**C-22. [CNTR-004] `:234` — The backoff note: restore has the same backoff today**
Old:
~~~text
There is no restore scheduler today, so restore has no current backoff at all.
~~~
New:
~~~text
The legacy source had no restore scheduler, so there was no restore backoff to preserve; the restore work uses this same strategy and the same cap (unique-name table; INV-3).
~~~

**C-23. [CNTR-004] `:269` — `SchedulerState`, Notes: a pointer to the gap**
Old:
~~~text
    contract requires only that progress surface through observe(), not through Otto.
~~~
New:
~~~text
    contract requires only that progress surface through observe(), not through Otto (target).
  - Not met today: observe() is a stub, and the code's type is a flat enum. See "Known
    gap" under Error Handling (v5, CR-018).
~~~

**C-24. [CNTR-004] `:274` — The introduction of the invariants: the parallel run is history (concern 7 b)**
Old:
~~~text
the parallel-run `CompositeScheduler` exists to prove it before the binding flip. Each maps line-for-line to current `BackupJobs.java` source
~~~
New:
~~~text
the parallel-run `CompositeScheduler` existed to prove it before the binding flip (story U-017) and is gone. Each maps line-for-line to the legacy `BackupJobs.java` source
~~~

**C-25. [CNTR-004] `:280` — INV-3, clause (U-081 hand-over)**
Old:
~~~text
The effective retry delay MUST never exceed 300s. |
~~~
New:
~~~text
The effective retry delay MUST never exceed 300s. A start that resumes work the system stopped, or work whose process died, is not a retry. Its wait is WorkManager's own, at most 5h after the last enqueue. (v5, CR-018) |
~~~

**C-26. [CNTR-004] `:280` — INV-3, realization (U-081 hand-over)**
Old:
~~~text
the **300s cap is re-imposed at the worker** by capping retry scheduling. |
~~~
New:
~~~text
the **300s cap is re-imposed at the worker, at the point where a run asks for a retry**: when WorkManager would delay that retry by more than 300s, the run returns `Result.failure()` instead of `Result.retry()`. The cap never refuses a start. (v5, CR-018) |
~~~

**C-27. [CNTR-004] `:283` — INV-4 note: the name of the list**
Old:
~~~text
but is not an incoming path in fact (see "Code not yet at v4").
~~~
New:
~~~text
but is not an incoming path in fact (see "Code not yet at v5").
~~~

**C-28. [CNTR-004] `:289` — Versioning, Current version**
Old:
~~~text
- **Current version:** v4 (amended in place by CR-017, 2026-11-21; v3 amended
~~~
New:
~~~text
- **Current version:** v5 (amended in place by CR-018, 2026-12-22). v5 is non-breaking for consumers: it adds one operation (`cancelWaitingAutomatic()`) and changes no existing operation, no `BackupType` value and no `SchedulerState` variant, so no consumer migration is required. INV-3's rule and values are unchanged; its clause now says what is not a retry. The rule for switching auto backup off (Rule 4b) is new behaviour, gated by its tests (Changelog, v5, item 2). `status` remains `approved`.
- **Previous version:** v4 (amended in place by CR-017, 2026-11-21; v3 amended
~~~

**C-29. [CNTR-004] `:291` — The list of open code: its first line**
Old:
~~~text
> **Code not yet at v4 (CR-017).** v4 states the target. Until the story named in an item is done, the code differs as the item says; the orchestrator deletes the item when that story closes.
~~~
New:
~~~text
> **Code not yet at v5 (CR-018; until v5 this list was named "Code not yet at v4").** v5 states the target. Until the story named in an item is done, the code differs as the item says; the orchestrator deletes the item when that story closes. K-1 (story U-076) and K-2 (story U-077) come from v4, K-3 (story U-081) and K-4 (story U-083) from v5; an item that is no longer listed is done.
~~~

**C-30. [CNTR-004] `:293-295` — The list of open code: items K-3 and K-4**
Old:
~~~text
is not an incoming path in fact (BUG-023).

### Changelog
~~~
New:
~~~text
is not an incoming path in fact (BUG-023).
> - **K-3, until story U-081 (BUG-030):** both workers refuse a start from attempt 4 on (the fifth start) with `Result.failure()`, before any work and whatever ended the earlier starts, and return a plain `Result.retry()` at their four `MailException` catches. Affected here: the INV-3 clause (its last sentences) and realization, and in Error Handling the retry sentence of the first bullet and the sentences on stopped runs and the cap.
> - **K-4, until story U-083:** `cancelWaitingAutomatic()` does not exist. `App` answers every settings event with `cancelAll()`, also while auto backup is off, whether the user switched it off or an app update emitted the event. That leaves a waiting `INCOMING` backup in place and stops a running regular one. `BackupWorker` does not read the setting when it starts. Affected here: the cancellation block of the interface, "Cancelling" below the unique-name table, and Rules 4b and 7.

### Changelog
~~~

**C-31. [CNTR-004] `:295-297` — Changelog, the v5 entry**
Old:
~~~text
### Changelog

- **v4 — 2026-11-21 (CR-017;
~~~
New:
~~~text
### Changelog

- **v5 — 2026-12-22 (CR-018; story U-074, BUG-030, the product owner's decision of 2026-12-22 on waiting backups; decision appendix Records 25 to 28 and 33, rulings 77, 82, 87, 93 and 119).** Non-breaking for consumers: no existing operation, `BackupType` value or `SchedulerState` variant changes. 1. **What a cancelled or stopped run reports (BUG-024, story U-074, done).** New bullets in Error Handling: the state of the worker's job decides; a cancelled run ends as a cancellation and returns no `Result`; a cancel and a system stop end differently. Not a break: the worker's own report now matches "Cancellation is terminal, not failure", and WorkManager's record does not depend on it. 2. **Switching auto backup off (new Rule 4b; story U-083).** Automatic backups that are waiting are cancelled, one that is running finishes, and an automatic run that starts while auto backup is off ends at once. A backup started by another app is not an automatic backup for this rule. New operation `cancelWaitingAutomatic()`; net operation count, `observe` not counted: **ten → eleven**. Additive, as `scheduleManual` was in v2; the changed behaviour is intended and is gated by the Rule 4b tests in DES-MODERNIZATION-005 §Design Validation. Rule 7 says which operations stop a running run. 3. **The retry cap (BUG-030, story U-081).** INV-3's rule and values are unchanged. The cap is applied where a run asks for a retry and never refuses a start; a start after a stop or a process death is not a retry. Not a break (Breaking change policy, "the worker-side 300s cap mechanism"). 4. **Two sentences get their condition (contract verification of story U-076).** `UPDATE` keeps the schedule of a registration that has run and moves the first run of one that has not; the `CANCEL_AND_REENQUEUE` fallback can, after an error inside WorkManager, replace a healthy registration (`scheduleRegular()`, `scheduleBootup()`, Rule 4). 5. **Known gap recorded:** `observe()` is a stub. 6. **Statements that were false for other reasons (CR-017, concern 7):** the "Draft" words, the debug-only implementations, the return types (`ScheduledJob?` and `SchedulerObservable`, as the port has had them since it was introduced; no code signature changes), the caller notes, the v2 implementation note, the restore backoff. 7. The product owner answered PO-1 and PO-2 (v4, item 2) on 2026-12-22 as v4 states them: a restart only resumes the schedule, and under "Never" it starts nothing (Record 26). 8. Frontmatter: `CR-018` in `change_records`. 9. Story U-081 brings the code to item 3 and story U-083 to item 2; an open one is listed under "Code not yet at v5".
- **v4 — 2026-11-21 (CR-017;
~~~

**C-32. [CNTR-004] `:310` — Backward compatibility: the swap sentence (concern 7 b), and new operations**
Old:
~~~text
Swapping the bound implementation (`LegacyScheduler` ↔ `WorkManagerScheduler` ↔ `CompositeScheduler`) is non-breaking by construction — the port surface is identical, which is exactly what makes the cutover and rollback a binding flip with **no** call-site change.
~~~
New:
~~~text
Swapping the bound implementation behind the port is non-breaking by construction — the port surface is identical, so it needs **no** call-site change (the cutover of story U-017 was such a swap; `WorkManagerScheduler` is the only implementation since). Adding an operation is additive (`scheduleManual` in v2, `cancelWaitingAutomatic` in v5).
~~~

**C-33. [CNTR-004] `:319` — Rule 4: the fallback as an exception (U-076 contract verification, O-2)**
Old:
~~~text
With a positive regular interval it MUST NOT cancel or reset a registered or running regular backup.
~~~
New:
~~~text
With a positive regular interval it MUST NOT cancel or reset a registered or running regular backup, except through the `CANCEL_AND_REENQUEUE` fallback after a failed `UPDATE`. That fallback replaces whatever is under `REGULAR`: normally the one-off an earlier build left there; after a storage or scheduling error inside WorkManager, the periodic registration, whose period then starts again. Moving the first run of a registration that has not run yet (`scheduleBootup()` block) is not a reset. (v5, CR-018)
~~~

**C-34. [CNTR-004] `:320-321` — New Rule 4b after Rule 4a (U-083 hand-over, items 1 and 4)**
Old:
~~~text
Numbered 4a so that Rules 5 to 8 keep their numbers.)
5. **Content-trigger
~~~
New:
~~~text
Numbered 4a so that Rules 5 to 8 keep their numbers.)
4b. **Switching auto backup off cancels what is waiting and leaves what is running.** When auto backup is switched off, every automatic backup (`INCOMING`, `REGULAR`) that is waiting (`ENQUEUED` or `BLOCKED`, a wait after a retry or after a stop by the system included) MUST be cancelled, and the content trigger MUST be cancelled; an automatic backup that is running MUST NOT be stopped by the switch. An `INCOMING` or `REGULAR` run that starts while auto backup is off MUST end at once with `Result.success()`, without reading messages or connecting. `BROADCAST_INTENT`, `MANUAL`, `SKIP` and restore work are not affected. A backup started by another app's broadcast is not an automatic backup for this rule: it is neither cancelled nor refused (CNTR-MODERNIZATION-005; ruling 119). `BackupType.isBackground()` is also true for `BROADCAST_INTENT`, so it is not the test for this rule. "Switched off" means that `App` handles the settings event (`SyncEvent.AutoBackupSettingsChanged`) while `isAutoBackupEnabled()` is false, whatever emitted the event: a settings screen after the user changed a setting there, or `PackageReplacedReceiver` after an app update. The operation is then `cancelWaitingAutomatic()`. Starting the process or opening the main screen does not emit the event. Known limits: (1) A backup that starts between the reading of its state and its cancellation is stopped; WorkManager offers no atomic form. (2) A regular backup that was running at the switch stays registered when it ends; each later start ends at once, until the next settings event or app update cancels it. (3) Disconnecting the account stores "off" without the settings event, so the registrations stay until the event is next handled, and each start ends at once (BUG-033). (v5, CR-018; the product owner's decision of 2026-12-22, decision appendix, Record 26. The legacy code had no such rule. Numbered 4b so that Rules 5 to 8 keep their numbers.)
5. **Content-trigger
~~~

**C-35. [CNTR-004] `:323-324` — Rule 7: which operations stop a running run**
Old:
~~~text
and clear any scheduled retry — not merely poll an `isCancelled()` flag.
8. **`scheduleManual` carries
~~~
New:
~~~text
and clear any scheduled retry — not merely poll an `isCancelled()` flag. The same holds for `cancelRegular()` and `cancelAll()`. `cancelWaitingAutomatic()` is the exception on purpose: it never stops a run it has read as running (Rule 4b; v5, CR-018).
8. **`scheduleManual` carries
~~~

**C-36. [CNTR-004] `:328` — Error Handling, first bullet: the retry sentence (U-081 hand-over)**
Old:
~~~text
WorkManager re-enqueues under the EXPONENTIAL/30s policy, with the effective delay capped at 300s at the worker.
~~~
New:
~~~text
WorkManager re-enqueues under the EXPONENTIAL/30s policy, and a run whose retry would be delayed by more than 300s returns `Result.failure()` instead (INV-3).
~~~

**C-37. [CNTR-004] `:328` — Error Handling, first bullet: what a failure becomes**
Old:
~~~text
Non-retryable failures return `Result.failure()` and surface as `SchedulerState.Failed(cause)`.
~~~
New:
~~~text
Non-retryable failures return `Result.failure()` and surface as `SchedulerState.Failed(cause)` (target; see "Known gap" below). For periodic work WorkManager does not record `FAILED`; the work waits for its next period.
~~~

**C-38. [CNTR-004] `:329` — Error Handling, second bullet: target, not met**
Old:
~~~text
**No silent swallowing across the port.** Failures surface to consumers via `observe(jobKind)`
~~~
New:
~~~text
**No silent swallowing across the port (target; not met today, see "Known gap" below).** Failures surface to consumers via `observe(jobKind)`
~~~

**C-39. [CNTR-004] `:331-333` — Error Handling: three new bullets after "Cancellation is terminal, not failure"**
Old:
~~~text
emits `SchedulerState.Cancelled`, distinct from `Failed`.

## Example Payloads
~~~
New:
~~~text
emits `SchedulerState.Cancelled`, distinct from `Failed`.
- **What the worker does when its job is cancelled (v5, CR-018; story U-074).** The state of the job running the worker decides, not the type of the exception. When an exception reaches one of the worker's broad catches (`Exception`; in a restore also `IllegalStateException`) while that job is cancelled, the run ends by throwing a `CancellationException` and returns no `Result`; an exception that is not a cancellation is logged once as a warning first. An exception that is caught by its own type before that (`MailException`, `RequiresLoginException`, in a backup also `SecurityException`) keeps its mapping, and a run that meets no further cancellation check may finish normally; WorkManager does not apply the `Result` of a stopped run. A `CancellationException` thrown while the job is active is a failure. (Read in WorkManager 2.9.1 and 2.12.0.)
- **A cancel and a system stop end differently (v5, CR-018).** For a cancel or a `REPLACE`, WorkManager sets the work to `CANCELLED` before it stops the run; a `REPLACE` then deletes that record, so an observer of the unique name sees only the new work. A stop by the system (constraints lost, quota, time limit) is not terminal: the work returns to `ENQUEUED` and runs again. Neither is recorded as `FAILED`. A stopped run counts as a run attempt. Stops therefore lengthen the delay of a later retry and can bring it over the INV-3 cap, but no number of stops refuses a start. Accepted limit: after four stops by the system, the first real mail failure of one-time work ends it as failed without a retry; nothing confirmed is lost, and for a backup the next trigger continues above the watermark. These states are read in the library, not observed on a device; story U-073 observes them.
- **Known gap (v5, CR-018).** `WorkManagerScheduler.observe()` is a stub that always holds `SchedulerState.Enqueued`, and no production code calls it. `SchedulerState.Failed` and `SchedulerState.Cancelled` are therefore not emitted; the code's `SchedulerState` is a flat enum with an additional `Unknown` and carries no cause and no progress. For a backup or restore started on the screen, `MainViewModel` maps `WorkInfo.State` to the status shown, without the failure reason; the end of any other run (`INCOMING`, `REGULAR`, `BROADCAST_INTENT`) is not observed. No story owns this gap.

## Example Payloads
~~~

**C-40. [CNTR-004] `:407-408` — The regular example: the first-run delay**
Old:
~~~text
not a delay; 60 when the boot path makes a new registration
  recurring        = true,
~~~
New:
~~~text
not a delay; 60 when the boot path makes a new registration or updates one that has not run yet
  recurring        = true,
~~~

**C-41. [CNTR-004] `:449` — Dependencies, the DES-008 row (concern 7 b)**
Old:
~~~text
the `BackupScheduler` binding (`WorkManagerScheduler` in release; `CompositeScheduler` in debug).
~~~
New:
~~~text
the `BackupScheduler` binding (`WorkManagerScheduler` in every build type).
~~~

**C-42. [CNTR-004] `:457` — Notes: the open verification items are closed (concern 7 e)**
Old:
~~~text
- **Open verification items deferred to implementation planning** (flagged in DES-005 as "scope assumed — not verified"): the exact `com.zegoggles.smssync.BACKUP` receiver class + manifest `intent-filter` (owned by CNTR-MODERNIZATION-005), and the full set of external `BackupJobs` call sites that become port consumers. Both MUST be grep-confirmed before this contract's consumer list and the broadcast cross-reference are treated as exhaustive.
~~~
New:
~~~text
- **Verification items of v1, closed (v5, CR-018):** the receiver class and `intent-filter` of `com.zegoggles.smssync.BACKUP` are specified in CNTR-MODERNIZATION-005; the callers of the port are listed in the caller note under "Contract Boundary".
~~~

**C-43. [CNTR-004] `:458` — Notes, Status bullet**
Old:
~~~text
- **Status:** approved (v4 amended in place by CR-017;
~~~
New:
~~~text
- **Status:** approved (v5 amended in place by CR-018; v4 amended in place by CR-017;
~~~

**C-44. [CNTR-004] `:459` — Notes, the v2 implementation note (concern 7 d)**
Old:
~~~text
- **v2 implementation note (BackupScheduler.java javadoc).** The port interface javadoc (`BackupScheduler.java:36`) currently reads "all **nine** operations below … are binding clauses." When the implementing story adds `scheduleManual(BackupType)` to `BackupScheduler.java` + `WorkManagerScheduler.kt` (+ the debug `LegacyScheduler`/`CompositeScheduler` impls, if still present), it MUST update that javadoc count to **ten** and add the new method's javadoc. This is a source change owned by the REQ-MODERNIZATION-013 story, not by this contract amendment.
~~~
New:
~~~text
- **Port javadoc (`BackupScheduler.java`).** The v2 change is done: the javadoc names ten operations. Story U-083 adds the eleventh, `cancelWaitingAutomatic()`, and sets the count and the contract version the javadoc names to those of v5.
~~~

**C-45. [CNTR-004] `:461` — Notes, the last bullet and a new one after it**
Old:
~~~text
The code follows in two stories; see "Code not yet at v4" and the Changelog, v4.
~~~
New:
~~~text
The code follows in stories U-076 and U-077; see "Code not yet at v5" and the Changelog, v4.
- **Amended 2026-12-22 by CR-018 (v5):** what a cancelled, replaced or system-stopped run reports (Error Handling; story U-074); switching auto backup off cancels waiting automatic backups and lets a running one finish (Rule 4b, `cancelWaitingAutomatic()`; story U-083); the retry cap is applied where a run asks for a retry and never refuses a start (INV-3; story U-081); two v4 sentences get their condition; the `observe()` gap is recorded; statements that were false for other reasons are corrected. See the Changelog, v5.
~~~


### CNTR-MODERNIZATION-005, edits B-0 and B-1

**B-0. [CNTR-005] `:8` — Frontmatter, `change_records`**
Old:
~~~text
change_records: []
~~~
New:
~~~text
change_records:
  - CR-018
~~~

**B-1. [CNTR-005] `:214-216` — Error Handling, enqueue or execution failure: not met today**
Old:
~~~text
The broadcast contract guarantees *enqueue*, not *successful backup
  completion*.
- **Sender-side delivery:**
~~~
New:
~~~text
The broadcast contract guarantees *enqueue*, not *successful backup
  completion*. (Not met today on the app's own side: nothing observes the end of a run that a
  broadcast started, so a failure shows only in the log and in WorkManager's record;
  CNTR-MODERNIZATION-004 v5, Known gap. Whether such a failure raises a notification is an open
  decision, BUG-032, item 4. Noted by CR-018; nothing a sender can observe changes.)
- **Sender-side delivery:**
~~~


### CNTR-MODERNIZATION-006, edits N-0 and N-1

**N-0. [CNTR-006] `:8` — Frontmatter, `change_records`**
Old:
~~~text
change_records: []
~~~
New:
~~~text
change_records:
  - CR-018
~~~

**N-1. [CNTR-006] `:44` — Contract Boundary, Producer row: who publishes from non-coroutine contexts (CR-017 concern 8)**
Old:
~~~text
Receivers (`App.onCreate`, `BackupBroadcastReceiver`, `SmsBroadcastReceiver`) publish one-shot events from non-coroutine contexts. |
~~~
New:
~~~text
From non-coroutine contexts, one-shot events are published by the screens (`Dialogs`, `StatusPreference`, `MainActivity`, the settings fragments, the sign-in flow) and by one receiver, `PackageReplacedReceiver` (`AutoBackupSettingsChanged`); no other receiver publishes one (CR-018). |
~~~


### DES-MODERNIZATION-005, edits D-0 to D-18

D-18 comes last in the list; in the file it stands between D-4 and D-5.

**D-0. [DES-005] `:17-18` — Frontmatter, `change_records`**
Old:
~~~text
  - CR-017
type: ''
~~~
New:
~~~text
  - CR-017
  - CR-018
type: ''
~~~

**D-1. [DES-005] `:94` — Port block: the cancellation operations**
Old:
~~~text
    cancelAll()                         // cancelRegular() + cancelContentUriTrigger()
~~~
New:
~~~text
    cancelAll()                         // cancelRegular() + cancel the content trigger; also stops a running REGULAR
    cancelWaitingAutomatic()            // auto backup switched off: cancels waiting INCOMING/REGULAR and the content trigger, leaves a running one (CR-018)
~~~

**D-2. [DES-005] `:97` — Port block: `observe`**
Old:
~~~text
    observe(jobKind): Flow<SchedulerState>   // observability
~~~
New:
~~~text
    observe(jobKind): SchedulerObservable<SchedulerState>   // observability; a stub today (CNTR-MODERNIZATION-004 v5, Known gap)
~~~

**D-3. [DES-005] `:285` — Contract-mapping table, the retry row**
Old:
~~~text
so the 300s ceiling is enforced at the worker by capping retry scheduling at 300s |
~~~
New:
~~~text
so the 300s ceiling is enforced at the worker, at the point where a run asks for a retry: when WorkManager would delay that retry by more than 300s, the run returns `Result.failure()` instead of `Result.retry()`; the cap never refuses a start (CR-018) |
~~~

**D-4. [DES-005] `:289` — Contract-mapping table, the lifetime row**
Old:
~~~text
(`UPDATE`, which keeps an existing registration)
~~~
New:
~~~text
(`UPDATE`, which keeps the id of an existing registration, and its schedule once it has run; CR-018)
~~~

**D-5. [DES-005] `:380` — Design Validation, INV-3 row**
Old:
~~~text
(the maximum from `newRetryStrategy(…, 30, 300)`). |
~~~
New:
~~~text
(the maximum from `newRetryStrategy(…, 30, 300)`). The cap is asserted where a run asks for a retry (CNTR-MODERNIZATION-004 v5, INV-3; CR-018), in both workers and at each place that asks for one: a run that ends in a `MailException` retries at attempts 0 to 3 and returns `Result.failure()` with the reason `backoff_cap_exceeded` at attempts 4 and 64, after it has done its work; a backup and a restore that start at attempt 4 with nothing failing succeed; a backup stopped at attempt 3 and started again at attempt 4 continues above the watermark. These tests are added by story U-081 (its AC-1 to AC-5), which also records which of them fail before the fix. |
~~~

**D-6. [DES-005] `:382-384` — Design Validation, two new rows after the "Never" row**
Old:
~~~text
Added by the story that fixes BUG-026 and BUG-027 (BUG-026 AC-1 to AC-4; BUG-027 AC-11). |

### Public broadcast contract
~~~
New:
~~~text
Added by the story that fixes BUG-026 and BUG-027 (BUG-026 AC-1 to AC-4; BUG-027 AC-11). |
| **Auto backup switched off (CNTR-MODERNIZATION-004 v5, Rule 4b; CR-018)** | At the switch: a waiting `INCOMING` entry (in its initial delay, and after a retry), a waiting `REGULAR` entry and `CONTENT_TRIGGER` are `CANCELLED`; an `INCOMING` or `REGULAR` entry whose worker is running stays `RUNNING`, is not stopped and ends with its own result; waiting entries under `BROADCAST_INTENT`, `MANUAL`, `SKIP` and the restore name keep their id and state. `App` calls `cancelWaitingAutomatic()` for the switch-off and only for it. At the start of a run with auto backup off: `INCOMING` and `REGULAR` end with `Result.success()`, read no message provider, make no transport call and leave the watermark unchanged; `BROADCAST_INTENT` and `MANUAL` back up. Added by story U-083 (its AC-1 to AC-10), which records which of them fail before the change. |
| **Report of a cancelled run (CNTR-MODERNIZATION-004 v5, Error Handling; CR-018)** | With the worker's job cancelled, an exception that reaches a broad catch ends the run with a `CancellationException` and no `Result`, without an error line; with the job active, the same exception is a failure, a `CancellationException` included. Asserted since story U-074 by `BackupWorkerCancelledRunTest`, `WorkManagerCancelCollectorTest` and the tests it added to `RestoreWorkerIntegrationTest` and `RestoreWorkerCheckpointTest`. Which state WorkManager records is not asserted at unit level; story U-073 carries that. |

### Public broadcast contract
~~~

**D-7. [DES-005] `:419` — Observability validation: not met today**
Old:
~~~text
tasks and in `SmsJobService.backupStateChanged` (`SmsJobService.java:110-126`).
~~~
New:
~~~text
tasks and in the legacy `SmsJobService.backupStateChanged` (`SmsJobService.java:110-126`).
**Not met today (CR-018):** `observe()` is a stub and no test asserts these transitions
(CNTR-MODERNIZATION-004 v5, Known gap). Runs started on the screen are observed by `MainViewModel`
through WorkManager's `WorkInfo`.
~~~

**D-8. [DES-005] `:440` — Port table, `scheduleBootup()` row**
Old:
~~~text
with the 60 s boot delay as the first-run delay of a new registration; no one-off
~~~
New:
~~~text
with the 60 s boot delay as the first-run delay of a new registration or of one that has not run yet; no one-off
~~~

**D-9. [DES-005] `:443` — Port table, `cancelAll()` row**
Old:
~~~text
| `cancelAll()` | cancel regular + content-trigger |
~~~
New:
~~~text
| `cancelAll()` | cancel regular (waiting or running) + content-trigger; not used when auto backup is switched off (CR-018) |
~~~

**D-10. [DES-005] `:444-445` — Port table, a new row after `cancelRegular()`**
Old:
~~~text
| `cancelRegular()` | cancel periodic backup | `cancelUniqueWork(REGULAR)` |
| `cancel(jobKind)`
~~~
New:
~~~text
| `cancelRegular()` | cancel periodic backup, waiting or running | `cancelUniqueWork(REGULAR)` |
| `cancelWaitingAutomatic()` | auto backup switched off: cancel the content trigger and every waiting `INCOMING` and `REGULAR` entry; a running one finishes (CNTR-MODERNIZATION-004 v5, Rule 4b; CR-018) | `cancelUniqueWork(CONTENT_TRIGGER)`; for `REGULAR` and `INCOMING` read the entries, then `cancelWorkById` for each waiting one |
| `cancel(jobKind)`
~~~

**D-11. [DES-005] `:446` — Port table, `observe` row**
Old:
~~~text
| `observe(jobKind): Flow<SchedulerState>` | observable job state + progress | `getWorkInfosForUniqueWork*` flow |
~~~
New:
~~~text
| `observe(jobKind): SchedulerObservable<SchedulerState>` | observable job state + progress (target; a stub today, CR-018) | `getWorkInfosForUniqueWork*` flow |
~~~

**D-12. [DES-005] `:456` — Value-object table, `maximumBackoff` row**
Old:
~~~text
| `maximumBackoff` | `300s` (cap) |
~~~
New:
~~~text
| `maximumBackoff` | `300s` (cap, applied in the workers where a run asks for a retry; CR-018) |
~~~

**D-13. [DES-005] `:460` — Value-object table, `bootDelaySecs` row**
Old:
~~~text
the first-run delay of a new `REGULAR` registration made at boot (CR-017) |
~~~
New:
~~~text
the first-run delay of a `REGULAR` registration made at boot, or updated at boot before its first run (CR-017, CR-018) |
~~~

**D-14. [DES-005] `:464-465` — Binding invariants: cancellation**
Old:
~~~text
**Cancellation:** structured — cancels the coroutine and clears
the scheduled retry.
~~~
New:
~~~text
**Cancellation:** structured — cancels the coroutine and clears
the scheduled retry; switching auto backup off is the exception, it cancels only what is waiting
(CNTR-MODERNIZATION-004 v5, Rule 4b). A cancelled run reports a cancellation, not a failure. A stop
by the system is not a cancel: the work runs again (CR-018).
~~~

**D-15. [DES-005] `:483-484` — Trade-offs, backoff cap semantics**
Old:
~~~text
  expresses initial backoff directly and caps internally at a much larger ceiling; the 300s cap is
  re-imposed at the worker. Slightly more code, exact behavioral parity.
~~~
New:
~~~text
  expresses initial backoff directly and caps internally at a much larger ceiling; the 300s cap is
  re-imposed at the worker, at the point where a run asks for a retry: a run whose retry would wait
  longer ends as failed, and no start is refused (CR-018). Slightly more code. The delays up to the
  cap equal the legacy ones; whether the legacy scheduler went on retrying at 300s or gave up was
  not verified (BUG-030).
~~~

**D-16. [DES-005] `:500` — Risks table, three new rows at the end**
Old:
~~~text
tests with a one-time entry in `ENQUEUED` and `CANCELLED` state (BUG-027 AC-3; CR-017) |
~~~
New:
~~~text
tests with a one-time entry in `ENQUEUED` and in `CANCELLED` state (BUG-027 AC-3; CR-017) |
| The `CANCEL_AND_REENQUEUE` fallback replaces a healthy periodic registration after a storage or scheduling error inside WorkManager; its period starts again and a running backup is stopped | Low | Accepted: no message is lost, and any failed `UPDATE` must be repaired (CNTR-MODERNIZATION-004 v5, Rule 4; CR-018) |
| Stops by the system raise WorkManager's attempt count, so after four stops the first real mail failure of one-time work ends it without a retry | Low | Accepted (rulings 93 and 119): nothing confirmed is lost, and the next trigger continues above the watermark; no start is refused (CR-018) |
| A waiting backup starts between the reading of its state and its cancellation at the switch-off, and is stopped | Low | Accepted: WorkManager offers no atomic form; the run ends as a cancellation and cannot start again (Rule 4b; CR-018) |
~~~

**D-17. [DES-005] `:517` — Notes, the CR-017 paragraph and a new last paragraph**
Old:
~~~text
until then see the contract's "Code not yet at v4". The Design Validation rows for (1) and (2) name tests those stories add.
~~~
New:
~~~text
until then see the contract's "Code not yet at v5" (named "Code not yet at v4" before CR-018). The Design Validation rows for (1) and (2) name tests those stories add.

Amended 2026-12-22 by CR-018 (CNTR-MODERNIZATION-004 v5): (1) the 300s cap is applied where a run asks for a retry and never refuses a start (mapping row, INV-3 validation row, value object, trade-offs); story U-081 brings the code there; (2) switching auto backup off cancels waiting automatic backups and lets a running one finish (port block and table, a validation row, cancellation, risks); story U-083 brings the code there; (3) what a cancelled run reports (a validation row, cancellation), true in the code since story U-074; (4) `UPDATE` keeps the schedule of a registration only once it has run, and the fallback can replace a healthy registration (lifetime row, port table, value object, risks); (5) `observe()` is a stub, so "Observability validation" is not met. The branch-by-abstraction section, the parallel-run check and the component rows of `LegacyScheduler` and `CompositeScheduler` describe the migration; both classes are gone since the cutover. The operation `scheduleManual` (v2 of the contract) belongs to DES-MODERNIZATION-012 and is not listed in the tables of this design.
~~~

**D-18. [DES-005] `:298-299` — Honesty notes, the retry strategy: restore**
Old:
~~~text
There is no restore scheduler today, so restore has no current
  backoff value at all.
~~~
New:
~~~text
The legacy source had no restore scheduler, so there was no
  restore backoff to preserve; the restore work uses the same strategy and cap (CR-018).
~~~


### DES-MODERNIZATION-014, edits E-0 to E-2

**E-0. [DES-014] `:35-36` — Frontmatter, `change_records`**
Old:
~~~text
  - CR-017
type: ''
~~~
New:
~~~text
  - CR-017
  - CR-018
type: ''
~~~

**E-1. [DES-014] `:59-61` — A dated note after the CR-017 note**
Old:
~~~text
> and the D14 file list name the receiver as it was when they were written; they are history and are not edited.

## Overview
~~~
New:
~~~text
> and the D14 file list name the receiver as it was when they were written; they are history and are not edited.

> Note added 2026-12-22 by CR-018 (no decision of this design changes). CNTR-MODERNIZATION-004 is at v5. D14,
> "Operator practicalities", now says what the backup type decides. "The scheduler contract" in story S4 is v5.

## Overview
~~~

**E-2. [DES-014] `:1477-1478` — D14, "Operator practicalities": what the backup type decides**
Old:
~~~text
  (`BackupBroadcastReceiver.java:49-55`; the backup type only affects the status display,
  `BackupType.java:37-39`). Every backup after M0a
~~~
New:
~~~text
  (`BackupBroadcastReceiver.java:49-55`). The backup type affects the status display
  (`BackupType.java:37-39`), the foreground request (story U-075) and, for `INCOMING` and `REGULAR`
  only, the auto-backup check of CNTR-MODERNIZATION-004 v5, Rule 4b; a backup started by this
  broadcast runs with auto backup off (CR-018). Every backup after M0a
~~~


### REQ-MODERNIZATION-005, edits R-0 and R-1

**R-0. [REQ-005] `:19-20` — Frontmatter, `change_records`**
Old:
~~~text
  - CR-017
notes: |
~~~
New:
~~~text
  - CR-017
  - CR-018
notes: |
~~~

**R-1. [REQ-005] `:90` — Notes, the last sentence of the CR-017 note and a new last paragraph**
Old:
~~~text
is not kept unless the product owner decides otherwise (BUG-027, PO-1 and PO-2).
~~~
New:
~~~text
is not kept; the product owner confirmed that on 2026-12-22 (BUG-027, PO-1 and PO-2; decision appendix, Record 26).

Amended 2026-12-22 by CR-018: no criterion changes. AC-3(b), "30s/300s exponential backoff", limits the delay of a retry: a run whose retry would wait more than 300s ends as failed instead, and no start is refused because of the starts before it (CNTR-MODERNIZATION-004 v5, INV-3; BUG-030). "Preserving all current scheduling behavior" (Description) is read with one deliberate change that the product owner decided on 2026-12-22: switching auto backup off cancels automatic backups that are waiting and lets one that is running finish (v5, Rule 4b; decision appendix, Record 26). AC-4 is not affected: a backup started by the public broadcast is not an automatic backup for that rule.
~~~


### Story U-073, edits S-0 to S-18

The story is `planned` and has no plan. Its frontmatter `status` is not touched.

**S-0. [U-073] `:20-22` — Frontmatter, `dependencies` and `change_records`**
Old:
~~~text
  - U-071
  - U-072
change_records: []
~~~
New:
~~~text
  - U-071
  - U-072
  - U-074
  - U-075
  - U-076
  - U-077
  - U-078
  - U-079
  - U-080
  - U-081
  - U-082
  - U-083
  - U-084
change_records:
  - CR-018
~~~

**S-1. [U-073] `:25-27` — Frontmatter, `related_items`: change records**
Old:
~~~text
  - CR-011
  - CR-016
  - U-067
~~~
New:
~~~text
  - CR-011
  - CR-016
  - CR-017
  - CR-018
  - U-067
~~~

**S-2. [U-073] `:32-33` — Frontmatter, `related_items`: stories**
Old:
~~~text
  - U-072
  - BUG-005
~~~
New:
~~~text
  - U-072
  - U-074
  - U-075
  - U-076
  - U-077
  - U-078
  - U-079
  - U-080
  - U-081
  - U-082
  - U-083
  - U-084
  - BUG-005
~~~

**S-3. [U-073] `:38-39` — Frontmatter, `related_items`: bugs**
Old:
~~~text
  - BUG-023
  - REQ-MODERNIZATION-015
~~~
New:
~~~text
  - BUG-023
  - BUG-024
  - BUG-025
  - BUG-027
  - BUG-030
  - REQ-MODERNIZATION-015
~~~

**S-4. [U-073] `:101-102` — Start conditions: a new SC-5a**
Old:
~~~text
The Kotlin version in use at the start is recorded (AC-1).
- **SC-6
~~~
New:
~~~text
The Kotlin version in use at the start is recorded (AC-1).
- **SC-5a U-074 to U-084 are done (added by CR-018).** Orchestrator rulings 94, 99 and 119, and Revision 4 of the sprint 025 plan: this story is the last of the sprint. U-075 and U-080 ran in sprint 024; the order in sprint 025 is U-074, U-079, U-071, U-072, U-076, U-077, U-078, U-081, U-083, U-082, U-084, U-073. Their tests are part of this story's baseline (AC-23), and the scheduler contract is at v5 with no open item: the list "Code not yet at v5" is gone from the contract. Stop rule: if one of them is not `done`, or the list still has an item, stop and ask the orchestrator.
- **SC-6
~~~

**S-5. [U-073] `:102` — Start conditions, SC-6: the later change records**
Old:
~~~text
CR-010 and CR-011 are `implemented` as well.
~~~
New:
~~~text
CR-010, CR-011, CR-017 and CR-018 are `implemented` as well.
~~~

**S-6. [U-073] `:159` — AC-13: the tests written since**
Old:
~~~text
`RestoreWorkerCheckpointTest`, `BackupTriggerWorkerTest`), then
~~~
New:
~~~text
`RestoreWorkerCheckpointTest`, `BackupTriggerWorkerTest`, and the classes AC-23 names), then
~~~

**S-7. [U-073] `:161` — AC-15: the tests this story adds**
Old:
~~~text
added, the tests of `MainActivityFlowCollectionStopTest` (AC-9), by name, and any other the plan adds;
~~~
New:
~~~text
added, the tests of `MainActivityFlowCollectionStopTest` (AC-9) and of AC-24, by name, and any other the plan adds;
~~~

**S-8. [U-073] `:168` — AC-22: the second new test file**
Old:
~~~text
the new test `app/src/test/java/com/zegoggles/smssync/activity/MainActivityFlowCollectionStopTest.kt`, any test or production file
~~~
New:
~~~text
the new test `app/src/test/java/com/zegoggles/smssync/activity/MainActivityFlowCollectionStopTest.kt`, the new test file of AC-24, any test or production file
~~~

**S-9. [U-073] `:168-170` — Two new acceptance criteria after AC-22**
Old:
~~~text
shows that one comment line and nothing else.

### Integration Criteria
~~~
New:
~~~text
shows that one comment line and nothing else.
- [ ] AC-23 (the tests written after this story; added by CR-018; hand-overs of U-074, U-075, U-076, U-081 and U-083): Given the tests that carry CNTR-MODERNIZATION-004 v5, then after every increment they pass, and `git diff <start>..` over their files is empty or each hunk is justified as AC-13 says. They are: the 19 tests of story U-074 (`BackupWorkerCancelledRunTest`, `WorkManagerCancelCollectorTest`, and those it added to `RestoreWorkerIntegrationTest` and `RestoreWorkerCheckpointTest`); `BackupWorkerForegroundTest` and `RestoreWorkerForegroundTest` (U-075); `WorkManagerSchedulerRegularBootTest` (U-076); the retry-cap tests of U-081; the tests of U-083 for switching auto backup off. The names of the last three are read from the close-outs of those stories. At increments C and W the 19 tests of U-074 belong to the stop rule of AC-8 (c) and AC-11 (e). Before increment W the plan re-reads in WorkManager 2.12.0 and its test library what those tests rely on (Implementation Notes, "Hand-overs", item 3). A failure across the raise is treated first as a question about the library, not as a reason to edit the test. Decided by the evidence file `AC23-tests.txt`: per increment, each class with its tests, failures, errors and skipped from the JUnit XML, and the diff. Not conclusive: a class that did not run (for example the Robolectric lock-file error of ruling 118); the run is repeated once, and the increment is not closed while a class has no result.
- [ ] AC-24 (what WorkManager records for a cancelled and a replaced run; added by CR-018; U-074, hand-over H-2): Given the test WorkManager on a real executor and a `BackupWorker` whose transport blocks in `appendMessages`, when (i) `cancelUniqueWork` is called while it blocks and the transport is then released, then the entry's `WorkInfo.State` is `CANCELLED` and no error-priority line with the tag `SMSBackup+` is written; and when (ii) the same unique name is enqueued again with `REPLACE` while it blocks, then the old id is gone or `CANCELLED`, the new request runs, and no such error line is written, except the known window (an `IllegalStateException` "Calls to setProgressAsync() must complete" during a `REPLACE`, U-074's plan, section 2.4), which is recorded. The test is one new class, written inside increment W: first run on 2.9.1, before the version is raised, then unmodified on 2.12.0. First step: a probe whether the foreground request of a manual backup runs under the real wrapper in Robolectric. Decided by the evidence file `AC24-cancel-replace.txt`: the probe, the run on 2.9.1 and the run on 2.12.0, each with the version, the states read and the test result. Not conclusive: the worker did not reach `appendMessages` before the cancel or the `REPLACE`; that run counts neither way and is repeated once. If the probe shows that the test cannot be built, the file says why, the criterion is recorded "not feasible at unit level", and IC-7 carries the case.

### Integration Criteria
~~~

**S-10. [U-073] `:179-181` — Two new device criteria after IC-6**
Old:
~~~text
any app setting that was touched is restored, and the emulator is shut down. No password is handled by an agent.

## Affected Code
~~~
New:
~~~text
any app setting that was touched is restored, and the emulator is shut down. No password is handled by an agent.
- [ ] IC-7 (which state WorkManager records for a cancelled, replaced and stopped run; device; added by CR-018; U-074's hand-over): Given the final debug build on `Pixel_9_Pro`, the app on screen and enough unsent test SMS for a run of several seconds, when the orchestrator (a) cancels a manual backup with the button while it runs, (b) starts new work under the same unique name while it runs, and (c) lets a running automatic backup be stopped by the system, then the evidence file `IC7-emulator.txt` holds for each case the state WorkManager stores for the work (read from its database by the procedure of story U-076's plan, section 9), WorkManager's own log line for the work, and the app's lines. **Pass:** (a) `CANCELLED`; (b) the old entry is gone and the new one runs; (c) `ENQUEUED`, and the work starts again; and in none of them an error-priority line reports the stop as a failure, except the `REPLACE` window of AC-24. **Fail:** another state, or such an error line. **Not conclusive:** the run ended before the action reached it; WorkManager's line `Work [ id=…] was cancelled` is missing, or a `Worker result` line stands for that start; the two copies of the database do not agree; or, for (c), the system did not stop the run. The app's line `run cancelled` only confirms a stop, and its absence decides nothing (ruling 85). A case that is not conclusive is repeated once and then recorded so, never as a pass. The boundary for backups of IC-6 applies. The step changes no device setting, no permission and no standby bucket; only the app's own state changes. The result goes to the orchestrator for close-out edit X-6 of CR-018.
- [ ] IC-8 (the regular backup after a restart, and a refused manual backup; device; added by CR-018; hand-overs of U-075 and U-076): decided by the evidence file `IC8-emulator.txt`, on `Pixel_9_Pro`; `Pixel_10_Pro` is never started or touched. (a) Given the regular schedule registered and run once, when the emulator is restarted and the app is not opened, then WorkManager's database still holds one periodic `REGULAR` entry with the same id and the same next run time, and when that backup is next due it starts as an ordinary job, with no foreground request and no refusal. Since U-076 a restart starts no backup of its own. **Pass:** both. **Fail:** the entry is missing, has another id or another next run time, or the backup starts and is refused or asks for the foreground. **Not conclusive** (the second part only): the backup has not started fifteen minutes after it was due and the system's job list shows the job held, for example by its quota or by the network condition (BUG-025); the lines of the job list are recorded. The app's quota and standby bucket are read, never changed. (b) If during the session a manual backup or a restore is refused the foreground because the app is off screen, the file holds the app's warning, the run's result, and whether its progress reached the status screen. **Pass:** the run went on to its result without the foreground. **Fail:** the refusal ended the run. **Not conclusive:** no refusal happened; it is not provoked. The boundary for backups of IC-6 applies. The step changes no device setting, no permission and no standby bucket.

## Affected Code
~~~

**S-11. [U-073] `:193` — Affected Code: the new test row is no longer the only new file**
Old:
~~~text
The only new file |
~~~
New:
~~~text
One of two new test files; AC-24 names the other |
~~~

**S-12. [U-073] `:213` — Existing Behavior to Preserve: the contract version**
Old:
~~~text
CNTR-MODERNIZATION-004 (v3): INV-1 to INV-4, the unique periodic work
~~~
New:
~~~text
CNTR-MODERNIZATION-004 (v5): INV-1 to INV-4, the regular periodic work across a restart and its repair (Rule 4), "Never" (Rule 4a), what switching auto backup off cancels (Rule 4b), the retry cap applied only where a run asks for a retry (INV-3), the report of a cancelled run (Error Handling), the unique periodic work
~~~

**S-13. [U-073] `:225` — Verification step 1: the stories before the start**
Old:
~~~text
`git log --oneline` shows the commits of U-067, U-068, U-069, U-070, U-071 and U-072 before `<start>`;
~~~
New:
~~~text
`git log --oneline` shows the commits of U-067 to U-072 and U-074 to U-084 before `<start>`;
~~~

**S-14. [U-073] `:225` — Verification step 1: the change records**
Old:
~~~text
sdlc/artifacts/build/change-records/CR-016-*.md` shows `implemented`;
~~~
New:
~~~text
sdlc/artifacts/build/change-records/CR-016-*.md sdlc/artifacts/build/change-records/CR-017-*.md sdlc/artifacts/build/change-records/CR-018-*.md` shows `implemented`; `grep -c "Code not yet at v5 (" sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md` prints 0;
~~~

**S-15. [U-073] `:241-243` — Verification: a new step 18**
Old:
~~~text
a backup that would append beyond the SMS folder is not run and is recorded "not run: needs PO-3".

## Platform Work Breakdown
~~~
New:
~~~text
a backup that would append beyond the SMS folder is not run and is recorded "not run: needs PO-3".
18. AC-23, AC-24, IC-7 and IC-8: read `AC23-tests.txt`, `AC24-cancel-replace.txt`, `IC7-emulator.txt` and `IC8-emulator.txt` in this story's evidence folder. For AC-23 compare the file with the JUnit XML of one increment, and run `git diff <start>.. --stat` over the named test files. For AC-24 both runs, or the record of the probe, are dated inside increment W. IC-7 and IC-8 are run by the orchestrator under SC-9; each case is judged by its own pass, fail and not-conclusive rule.

## Platform Work Breakdown
~~~

**S-16. [U-073] `:276` — Scope Concern 1: the count of criteria**
Old:
~~~text
The story has 22 acceptance criteria and six integration criteria, more than
~~~
New:
~~~text
The story has 24 acceptance criteria and eight integration criteria (22 and six before CR-018), more than
~~~

**S-17. [U-073] `:322` — Integration Contract References: CNTR-MODERNIZATION-004**
Old:
~~~text
- `CNTR-MODERNIZATION-004` (backup scheduler, v3, approved, CR-015): the contract whose tests REQ-016 AC-8 keeps unmodified (AC-13 here). Sections relied on: INV-1 to INV-4 (INV-4 as v3 states it, one mechanism
~~~
New:
~~~text
- `CNTR-MODERNIZATION-004` (backup scheduler, v5, approved, CR-015, CR-017, CR-018): the contract whose tests REQ-016 AC-8 keeps unmodified (AC-13 and AC-23 here). Sections relied on: Rules 4, 4a and 4b; Error Handling (what a cancelled or stopped run reports; IC-7 observes the states it names); INV-1 to INV-4 (INV-3 with the cap applied where a run asks for a retry; INV-4 as v3 states it, one mechanism
~~~

**S-18. [U-073] `:343-345` — Implementation Notes: the corrections and the hand-overs**
Old:
~~~text
are orchestrator rulings of 2026-11-21, recorded here, with no Record 17 row.

Alignment audit:
~~~
New:
~~~text
are orchestrator rulings of 2026-11-21, recorded here, with no Record 17 row.

**Corrections and hand-overs of 2026-12-22 (change record CR-018, by ruling 87).** They are binding for the plan. The order line above is extended: this story also comes after U-074 to U-084 (SC-5a).

Hand-overs:

1. **From U-074:** which state WorkManager records after a cancel, a replacement and a system stop was read in the library, not observed (AC-24, IC-7). Its 19 tests guard increments C and W. Optional, for the plan to decide: write the stop reason on the "run cancelled" line, on 2.12.0 only and behind an API 31 check. U-075's evidence tool no longer recognises a stopped run; it is not edited (ruling 77).
2. **From U-075:** the regular backup after a restart with the app never opened was not reached on a device (IC-8; ruling 108). WorkManager ignores the system's stops for work it has moved to the foreground, even when the foreground start was refused; that matters now only for a refused manual backup or restore. The foreground tests use the test library's `TestForegroundUpdater` and `setForegroundUpdater`; whether 2.12.0 keeps them is to be confirmed. A search of a device log for `ForegroundServiceStartNotAllowedException` also finds the app's own warning (refused, continued); only the line of `WM-WorkerWrapper` is the defect.
3. **From U-076** (its plan, section 10, item 2; its contract verification, O-8): its tests read internals of WorkManager and of its test library: the work database and its `WorkSpec` fields, the generation, the period count and the last enqueue time, the default task executor of `initializeTestWorkManager`, the `TestDriver`, `WorkManagerImpl.setDelegate`. In 2.12.0 the whole `UPDATE`, its first database reads included, reports errors through the `Operation`, so the repair covers more failures than in 2.9.1; `NOT_APPLIED` is still reported as success. The log lines to look for are `scheduleRegular: registered REGULAR (UPDATE)` and `scheduleBootup: registered REGULAR (UPDATE)`.
4. **From U-077 and CR-017 (ruling 3):** when a restore is run on the emulator (IC-3, IC-6; needs PO-3), the grant of `RECEIVE_SMS` and the delivery to the default-SMS receiver are read. The list of nine self-mapped classes in U-071's evidence has eight after U-077.
5. **From U-081 (BUG-030):** `setBackoffForSystemInterruptions()`, new and experimental in 2.12.0, stays off. If a device log shows a start at attempt 4 or later, the log is kept.
6. **From U-083:** its library facts were read in 2.9.1, and only one of them in 2.12.0 as well (its L1). The plan re-reads L2 to L5 before increment W.

Alignment audit:
~~~


---

## Close-out edits

Applied by the orchestrator when the named story closes, not with this record. Their old texts are those of the files **after**
this record is applied; none needs a version step, because each removes or completes a statement about a story.

**How CR-017's open edits read against version 5.** X-1 and X-2 of CR-017 stay valid in substance. Their two list lines (K-1 and K-2)
are unchanged. The other texts they and rulings 88 and 113 name now say "v5" or carry a story number, so all of them are restated
here with the new old text. **The restated forms supersede CR-017's.** X-3 of CR-017 was applied when U-075 closed.

### Code not yet at v5: the list as this record writes it

> **Code not yet at v5 (CR-018; until v5 this list was named "Code not yet at v4").** v5 states the target. Until the story named in an item is done, the code differs as the item says; the orchestrator deletes the item when that story closes. K-1 (story U-076) and K-2 (story U-077) come from v4, K-3 (story U-081) and K-4 (story U-083) from v5; an item that is no longer listed is done.
> - **K-1, until the story that fixes BUG-026 and BUG-027:** `scheduleRegular()` raises a non-positive interval to 15 minutes and registers a periodic backup (BUG-026). `scheduleBootup()` enqueues a one-time `BackupWorker` under `REGULAR` with `REPLACE`, which deletes the periodic regular backup at every restart, and the next `scheduleRegular()` then fails silently on that entry (BUG-027). Affected here: the `scheduleRegular()` and `scheduleBootup()` blocks, the boot-path bullet of the `BackupType` notes, the boot comment of `initialDelaySecs`, the `REGULAR` fallback in the `ExistingPolicy` note, the `REGULAR` row of the unique-name table, the INV-1 realization, Rules 4 and 4a, and the regular example.
> - **K-2, until the story that removes the SMS-received receiver (ruling 56):** `SmsBroadcastReceiver`, its manifest entry and its enable/disable in `App` are still in the code. The receiver is not delivered `SMS_RECEIVED` and is not an incoming path in fact (BUG-023).
> - **K-3, until story U-081 (BUG-030):** both workers refuse a start from attempt 4 on (the fifth start) with `Result.failure()`, before any work and whatever ended the earlier starts, and return a plain `Result.retry()` at their four `MailException` catches. Affected here: the INV-3 clause (its last sentences) and realization, and in Error Handling the retry sentence of the first bullet and the sentences on stopped runs and the cap.
> - **K-4, until story U-083:** `cancelWaitingAutomatic()` does not exist. `App` answers every settings event with `cancelAll()`, also while auto backup is off, whether the user switched it off or an app update emitted the event. That leaves a waiting `INCOMING` backup in place and stops a running regular one. `BackupWorker` does not read the setting when it starts. Affected here: the cancellation block of the interface, "Cancelling" below the unique-name table, and Rules 4b and 7.

| Item | Story whose close removes it | Close-out edits |
|------|------------------------------|-----------------|
| K-1 | U-076 | X-1a, X-1b |
| K-2 | U-077 | X-2a, and the overtaken sentences X-2b to X-2i |
| K-3 | U-081 | X-4 |
| K-4 | U-083 | X-5a |
| the first line | the last of the four | X-5b |

In X-1a, X-2a, X-4 and X-5a the whole line goes, with its line break. X-5b finds its old text only when no item is left, so it cannot
be applied too early.

#### When story U-076 closes (X-1; supersedes the X-1 of CR-017 and ruling 88's sentence)

**X-1a. [CNTR-004] as version 5 reads — The list of open code: item K-1**
Old:
~~~text
> - **K-1, until the story that fixes BUG-026 and BUG-027:** `scheduleRegular()` raises a non-positive interval to 15 minutes and registers a periodic backup (BUG-026). `scheduleBootup()` enqueues a one-time `BackupWorker` under `REGULAR` with `REPLACE`, which deletes the periodic regular backup at every restart, and the next `scheduleRegular()` then fails silently on that entry (BUG-027). Affected here: the `scheduleRegular()` and `scheduleBootup()` blocks, the boot-path bullet of the `BackupType` notes, the boot comment of `initialDelaySecs`, the `REGULAR` fallback in the `ExistingPolicy` note, the `REGULAR` row of the unique-name table, the INV-1 realization, Rules 4 and 4a, and the regular example.
~~~
New: (line deleted)

**X-1b. [CNTR-004] as version 5 reads — Below the unique-name table: the pointer to the list**
Old:
~~~text
No `BOOT` unique name is used. See "Code not yet at v5" for the rows the code reaches only with a later story.
~~~
New:
~~~text
No `BOOT` unique name is used.
~~~

#### When story U-077 closes (X-2; supersedes the X-2 of CR-017)

**X-2a. [CNTR-004] as version 5 reads — The list of open code: item K-2**
Old:
~~~text
> - **K-2, until the story that removes the SMS-received receiver (ruling 56):** `SmsBroadcastReceiver`, its manifest entry and its enable/disable in `App` are still in the code. The receiver is not delivered `SMS_RECEIVED` and is not an incoming path in fact (BUG-023).
~~~
New: (line deleted)

**X-2b. [CNTR-004] as version 5 reads — INV-4 note: the half-sentence (U-077 plan, SC-7)**
Old:
~~~text
its enable/disable in `App`; until then the class is in the code but is not an incoming path in fact (see "Code not yet at v5").
~~~
New:
~~~text
its enable/disable in `App` (done, story U-077).
~~~

**X-2c. [CNTR-004] as version 5 reads — Notes, the CR-017 bullet, last sentence**
Old:
~~~text
The code follows in stories U-076 and U-077; see "Code not yet at v5" and the Changelog, v4.
~~~
New:
~~~text
The code followed in stories U-076 and U-077; see the Changelog, v4.
~~~

**X-2d. [DES-005] as version 5 reads — Notes, the CR-017 paragraph**
Old:
~~~text
until then see the contract's "Code not yet at v5" (named "Code not yet at v4" before CR-018).
~~~
New:
~~~text
both are done (stories U-076 and U-077).
~~~

**X-2e. [DES-014] as version 5 reads — The CR-017 note at the top**
Old:
~~~text
> (`SmsBroadcastReceiver`) is not delivered `SMS_RECEIVED` and is to be removed by its own story (product owner's
~~~
New:
~~~text
> (`SmsBroadcastReceiver`) was not delivered `SMS_RECEIVED` and was removed by story U-077 (product owner's
~~~

**X-2f. [DES-014] as version 5 reads — D14, the OTP paragraph**
Old:
~~~text
the app has no receiver for it that is delivered (the SMS-received receiver is to be removed by its own story (ruling 56), CR-017), so
~~~
New:
~~~text
the app has no receiver for it (the SMS-received receiver was removed by story U-077; ruling 56, CR-017), so
~~~

**X-2g. [DES-014] as version 5 reads — D14, Preconditions, "Auto backup OFF during every counted run"**
Old:
~~~text
The SMS receiver is enabled, and the content trigger
  scheduled, only when auto backup is on (`App.java:258`, `:376-383`).
~~~
New:
~~~text
The content trigger is scheduled
  only when auto backup is on (`App.java`, `rescheduleJobs()`).
~~~

**X-2h. [DES-014] as version 5 reads — D14, Run R**
Old:
~~~text
(the SMS-received receiver is not delivered the broadcast and is to be removed by its own story (ruling 56), CR-017): around T0
~~~
New:
~~~text
(the SMS-received receiver was removed by story U-077; ruling 56, CR-017): around T0
~~~

**X-2i. [REQ-005] as version 5 reads — Notes, the CR-017 note**
Old:
~~~text
has not been delivered the broadcast since U-001 and is to be removed by its own story (ruling 56).
~~~
New:
~~~text
had not been delivered the broadcast since U-001 and was removed by story U-077 (ruling 56).
~~~

#### When story U-081 closes (X-4)

**X-4. [CNTR-004] as version 5 reads — The list of open code: item K-3**
Old:
~~~text
> - **K-3, until story U-081 (BUG-030):** both workers refuse a start from attempt 4 on (the fifth start) with `Result.failure()`, before any work and whatever ended the earlier starts, and return a plain `Result.retry()` at their four `MailException` catches. Affected here: the INV-3 clause (its last sentences) and realization, and in Error Handling the retry sentence of the first bullet and the sentences on stopped runs and the cap.
~~~
New: (line deleted)

#### When story U-083 closes (X-5a; its old text is superseded, use the restated X-5a of Amendment 1; X-7 and X-8 go with it)

**X-5a. [CNTR-004] as version 5 reads — The list of open code: item K-4**
Old:
~~~text
> - **K-4, until story U-083:** `cancelWaitingAutomatic()` does not exist. `App` answers every settings event with `cancelAll()`, also while auto backup is off, whether the user switched it off or an app update emitted the event. That leaves a waiting `INCOMING` backup in place and stops a running regular one. `BackupWorker` does not read the setting when it starts. Affected here: the cancellation block of the interface, "Cancelling" below the unique-name table, and Rules 4b and 7.
~~~
New: (line deleted)

#### When the last of U-076, U-077, U-081 and U-083 to close (expected: U-083) (X-5b)

**X-5b. [CNTR-004] as version 5 reads — The list of open code: its first line, once no item is left**
Old:
~~~text
> **Code not yet at v5 (CR-018; until v5 this list was named "Code not yet at v4").** v5 states the target. Until the story named in an item is done, the code differs as the item says; the orchestrator deletes the item when that story closes. K-1 (story U-076) and K-2 (story U-077) come from v4, K-3 (story U-081) and K-4 (story U-083) from v5; an item that is no longer listed is done.

### Changelog
~~~
New:
~~~text
### Changelog
~~~

#### When story U-073 closes (X-6)

**X-6. [CNTR-004] as version 5 reads — Error Handling, "A cancel and a system stop end differently", last sentence**
Old:
~~~text
These states are read in the library, not observed on a device; story U-073 observes them.
~~~
New:
~~~text
These states were read in the library and observed on a device (story U-073).
~~~

**X-5a and the name of the operation.** If story U-083 was built with another name than `cancelWaitingAutomatic()` (a scope concern of
its plan, accepted by the orchestrator), every occurrence of the name in CNTR-004 and DES-005 is corrected together with X-5a.


**X-6 has a condition.** It is applied only if the states observed in U-073's IC-7 are those the bullet names. If a case was not
observed, the sentence names that case as not observed. If an observation differs, X-6 is not applied; the bullet is corrected by a
change record.

---

## Not edited, on purpose

| Place | Statement | Reason |
|-------|-----------|--------|
| **DES-014, D14, Run A** (`:1407`, `:1443`, `:1452`) and the statements about the look-back record (BUG-031, "Hand-over to the orchestrator: design D14"; ruling 95) | The log line "watermark advanced" as proof | No scheduler-contract statement. It belongs to the hand-over of story **U-084** (its Notes, "Hand-over to the orchestrator"), which writes the two log lines the design will name. **Ruling 95** stays open for the next record that touches DES-014 (ruling 123) |
| DES-014, D5, the procedure for adding checksums (rulings 84 and 111) | One writer pass, without a forced refresh | No scheduler-contract statement, and no edit of this record touches the sentence. **Ruling 84** (and 111) stays open for the next record that touches DES-014 (ruling 123) |
| DES-014 `:1369-1370`, `:1489` | "With auto backup off, no backup starts except the manual ones the procedure runs"; the check that no job is waiting | A target until U-083 is done, and true afterwards. The check at `:1489` covers the time before. After U-083 a regular backup that was running at the switch can leave a registration whose starts end at once (Rule 4b, limit 2); then the check fails and is repeated after a further settings change |
| DES-014 `:1294`, `:1829-1844`, `:2176` | The SMS-received receiver | History (the note at the top of the design) |
| CNTR-004 `:42` | "re-imposes the 300s backoff cap at the worker" | True: the place is the worker; INV-3 says where in it |
| CNTR-004 `:126`, `:89-92`, `:365-375` | `SmsBackupService`, `BackupTask` | The history of v2 and its example. The class is gone; the enqueue the example shows is right |
| CNTR-004 `:335-348` | The receiver example with an injected scheduler and without the third-party gate | An illustration; the gate is CNTR-005's |
| CNTR-004 `:33`, `:283`, `:310` | The words on story S1 and on "line-for-line" | True as statements about what S1 did and what the legacy code was |
| CNTR-004 `:297-305` | Changelog v4 to v1 | History. That PO-1 and PO-2 "are open" is answered in the v5 entry, item 7 |
| CNTR-004 `:450-452` | "MUST be green before the binding flip", AGP `4.1.3` "today" | Preconditions of the migration, met long ago; no scheduling statement |
| CNTR-004, line references into workers and the port (`:99`, `:143`, `:165`, `:324`) | Old line numbers | The names still find the places |
| CNTR-006 `:44`, first sentences; Rule 7 (`:298-301`) and its example (`:355`); the "Draft" line at its end | The workers publish state; a consumer branches on `mayInterruptIfRunning()` | Not met today (U-074 contract verification, O-7), but another contract's matter, not a scheduler statement. The next revision of CNTR-006 |
| DES-005 `:35-71`, `:123-129`, `:141-156`, `:260-261`, `:366`, `:407-412`, `:429-431`, `:471-475` | The legacy mechanisms, the parallel run, `LegacyScheduler`, `CompositeScheduler`, "CNTR needed" | The migration as designed; D-17 says that both classes are gone |
| DES-005 `:110-115`, `:333-341`, `:527-529` (lines after applying) | The caller note on `BackupJobs`, "Public broadcast contract preservation" ("currently constructs"), the open verification items | History of the state before the cutover (Amendment 1, S-4 and S-13). D-20 says so in the design's dated note and points to the contract's caller note |
| DES-005 port block and table | `scheduleManual` is missing | An omission, not a contradiction; DES-012 owns the operation; D-17 says so |
| DES-012 `:429-446`, `:828`, `:949`, `:996`; DES-007 `:325`; DES-003 | Cancel path, "nine operations", receiver, legacy tests | Completed designs, history |
| DES-008, DES-001, REQ-001, REQ-013, REQ-016, REQ-017, REQ-020, the epics | — | No sentence repeats or contradicts a changed statement (E-3) |
| Stories U-074, U-076, U-077, U-081, U-083 and their plans; BUG-023 to BUG-035; the sprint plan; CR-017 | "v4", "Code not yet at v4", "the whole blockquote goes" | Records of their time or plans through their gates. Where one is superseded, "What each story must cite" says so |
| Code and javadoc | "v2", "ten operations", the KDoc of the cap, the KDoc of `WorkManagerScheduler` | Stories U-076, U-081 and U-083 |

---

## Amendment 1 (2026-12-22): texts the applied-text check found

**Source.** After the 93 edits were applied, an independent check of the applied text (`sdlc/artifacts/build/change-records/evidence/CR-018-applied-text-check.md`)
found every edit in its file word for word and nothing else changed, the rulings carried and the list of open code complete. Its
verdict is `FAIL`, on two passages: M-1 and M-2. It adds thirteen should-fix points.

**What this amendment does.** It adds 30 edits in five files, restates close-out edit X-5a and adds X-7, X-8 and X-9. It changes no
ruling, no rule, no invariant and no version: the contract stays v5. Where an edit below replaces words an earlier edit of this record
wrote, the amendment's text governs. Line references are at `2893e6a0`, the commit of the 93 edits.

### Findings and dispositions

| Finding | Place | Disposition | Edits |
|---------|-------|-------------|-------|
| **M-1**: "each uses the Hilt-provided `BackupScheduler`" is false for the settings UI and the package-replaced receiver | CNTR-004 `:48`, and the last cell of `:45` | **Adopted as proposed.** Checked at `HEAD`: `PackageReplacedReceiver.java` and the settings fragments only emit the event | C-46, C-47 |
| **M-2**: step 6 does not allow AC-24's test file in increment W | U-073 `:264` | **Adopted, extended.** The same step now also names the file at L0 as AC-9's and the 19 tests of U-074 in the stop rule; step 9 allows the file of AC-24 | S-29 to S-32 |
| **S-1**: heading "(v4)" | CNTR-004 `:184` | **Adopted** | C-48 |
| **S-2**: K-4 misses three places | CNTR-004 `:315` | **Adopted.** X-5a is restated | C-49, X-5a |
| **S-3**: two sentences go stale when U-083 closes, one when U-077 closes | CNTR-004 `:50`, `:486` | **Adopted** as close-out edits | X-7, X-8, X-9 |
| **S-4, S-13**: passages on `BackupJobs` | DES-005 `:110-115`, `:333-341`, `:527-529` | **History, all three.** Each is written for the time before the cutover ("Each must be migrated", "it instead resolves", "deferred to implementation planning"). The dated note of the design says so, and "Not edited, on purpose" lists them | D-20 |
| **S-5**: progress "via … `SchedulerState` flow" | DES-005 `:253-254` | **Adopted** | D-19 |
| **S-6**: a quoted phrase that occurs nowhere | DES-014 `:63` | **Adopted** | E-3 |
| **S-7**: unbuilt behaviour without its story | DES-014 `:1482-1484`; REQ-005 `:93` | **Adopted.** In REQ-005 the two stories are named each at its own sentence | E-4, R-2, R-3 |
| **S-8**: sentences the criteria overtook | U-073 `:204`, `:211`, `:247`, `:282`, `:284`, `:339`, `:368` | **Adopted.** Reading every list in the story found four more: `:141` (what increment W holds), `:207` (IC-2, "the new test"), `:227` (no row for AC-24's file) and `:285` (the review of "the new test"). At `HEAD` only `MANUAL`, `SKIP` and a restore ask for the foreground | S-19 to S-22, S-26 to S-28, S-33 to S-37 |
| **S-9**: IC-7 (b) names no way; IC-8 (a) lacks a rule | U-073 `:212`, `:213` | **Adopted.** The way for (b) is a second press of the backup button before the screen shows the running state. `StatusPreference.onBackup()` sends a new backup request as long as the state is not "running", and a cancel afterwards; a second request is enqueued under the same name with `REPLACE`. Derived from the code; U-074's plan (section 9) foresaw the case; not observed | S-23 to S-25 |
| **S-10**: the alignment audit predates four criteria | U-073 `:99`, `:391` | **By ruling 125:** no new audit; the plan's contract-verification gate checks the four criteria. The sentence stands at the story's paragraph "Alignment audit" (`:391`), because `:99` is a frontmatter value that cannot hold a sentence; the value is not changed | S-38 |
| **S-11**: stale passages of this record | this record | **Adopted**: Metadata, Fix Order, Execution, Commit Traceability and "Applied 2026-12-22" are up to date | (record text) |
| **S-12**: ruling 123 and Record 35 not yet in the appendix | this record | **Citations kept.** The orchestrator writes Record 35 with rulings 122 to 125 | — |
| N-1 to N-4 | — | No action, as the report says. N-4 belongs to the next revision of CNTR-005 | — |

Nothing is declined. No wording of the report was found wrong against the code.

### New edits

The form is that of "Proposed Change". Each old text occurs once in its file at `2893e6a0`.

#### CNTR-MODERNIZATION-004, edits C-46 to C-49

**Edit C-46. [CNTR-004] `:48` — The Consumers line under the table (M-1)**
Old:
~~~text
None constructs `BackupJobs` any more; each uses the Hilt-provided `BackupScheduler` (DES-008), by injection or, in the receivers, through `App.getScheduler(context)`.
~~~
New:
~~~text
None constructs `BackupJobs` any more. Those that call the port (caller note below) use the Hilt-provided `BackupScheduler` (DES-008), by injection or, in the receivers, through `App.getScheduler(context)`. The settings UI and the package-replaced receiver only raise the settings event, which `App` handles.
~~~

**Edit C-47. [CNTR-004] `:45` — Consumers row, last cell (M-1)**
Old:
~~~text
| app | Resolve the **injected** `BackupScheduler` (Hilt; DES-008) and call its operations.
~~~
New:
~~~text
| app | Except the settings UI and the package-replaced receiver, which only raise the settings event: resolve the **injected** `BackupScheduler` (Hilt; DES-008) and call its operations.
~~~

**Edit C-48. [CNTR-004] `:184` — Heading of the unique-name table (S-1)**
Old:
~~~text
### Unique work names and policies (v4)
~~~
New:
~~~text
### Unique work names and policies (v4, v5)
~~~

**Edit C-49. [CNTR-004] `:315` — Item K-4, "Affected here" (S-2)**
Old:
~~~text
Affected here: the cancellation block of the interface, "Cancelling" below the unique-name table, and Rules 4b and 7.
~~~
New:
~~~text
Affected here: the cancellation block of the interface, the net-new operations in "Surface provenance", "Cancelling" below the unique-name table, "Current version" and "Backward compatibility" (both name the operation as added), and Rules 4b and 7.
~~~

#### DES-MODERNIZATION-005, edits D-19 and D-20

**Edit D-19. [DES-005] `:254` — Architecture, the end of the runtime topology (S-5)**
Old:
~~~text
content providers, with progress surfaced via WorkManager `WorkInfo` → `SchedulerState` flow.
~~~
New:
~~~text
content providers, with progress surfaced via WorkManager `WorkInfo` → `SchedulerState` flow
(target; today through `MainViewModel` only, see "Observability validation"; CR-018).
~~~

**Edit D-20. [DES-005] `:535` — Notes, the CR-018 paragraph: the passages on `BackupJobs` are history (S-4, S-13)**
Old:
~~~text
both classes are gone since the cutover. The operation `scheduleManual`
~~~
New:
~~~text
both classes are gone since the cutover. The caller notes on `BackupJobs`, the text of "Public broadcast contract preservation" and the open verification items describe the state before the cutover; the current callers are in the contract's caller note. The operation `scheduleManual`
~~~

#### DES-MODERNIZATION-014, edits E-3 and E-4

**Edit E-3. [DES-014] `:63` — The CR-018 note at the top (S-6)**
Old:
~~~text
> "Operator practicalities", now says what the backup type decides. "The scheduler contract" in story S4 is v5.
~~~
New:
~~~text
> "Operator practicalities", now says what the backup type decides. Where story S4 relies on
> CNTR-MODERNIZATION-004, v5 is meant.
~~~

**Edit E-4. [DES-014] `:1483` — D14, "Operator practicalities": the story that builds the check (S-7)**
Old:
~~~text
  only, the auto-backup check of CNTR-MODERNIZATION-004 v5, Rule 4b; a backup started by this
~~~
New:
~~~text
  only, the auto-backup check of CNTR-MODERNIZATION-004 v5, Rule 4b (from story U-083); a backup started by this
~~~

#### REQ-MODERNIZATION-005, edits R-2 and R-3

**Edit R-2. [REQ-005] `:93` — The CR-018 note: the story that moves the cap (S-7)**
Old:
~~~text
no start is refused because of the starts before it (CNTR-MODERNIZATION-004 v5, INV-3; BUG-030).
~~~
New:
~~~text
no start is refused because of the starts before it (from story U-081; CNTR-MODERNIZATION-004 v5, INV-3; BUG-030).
~~~

**Edit R-3. [REQ-005] `:93` — The CR-018 note: the story that builds the switch-off (S-7)**
Old:
~~~text
lets one that is running finish (v5, Rule 4b; decision appendix, Record 26).
~~~
New:
~~~text
lets one that is running finish (from story U-083; v5, Rule 4b; decision appendix, Record 26).
~~~

#### Story U-073, edits S-19 to S-38

**Edit S-19. [U-073] `:141` — Bound decisions, the increments: what W also holds (S-8)**
Old:
~~~text
L Lifecycle 2.11.1; W WorkManager and work-testing 2.12.0.
~~~
New:
~~~text
L Lifecycle 2.11.1; W WorkManager and work-testing 2.12.0, with the new test of AC-24 (CR-018).
~~~

**Edit S-20. [U-073] `:204` — Integration Criteria, introduction: the new classes (S-8)**
Old:
~~~text
The one new class is a test class (IC-2). IC-3 to IC-6 are the device criteria REQ-016 AC-9, AC-11, AC-12 and AC-13;
~~~
New:
~~~text
The two new classes are test classes (IC-2 for the one of AC-9; AC-24). IC-7 and IC-8 are device criteria added by CR-018, each with its own rule. IC-3 to IC-6 are the device criteria REQ-016 AC-9, AC-11, AC-12 and AC-13;
~~~

**Edit S-21. [U-073] `:207` — IC-2: which new test (S-8)**
Old:
~~~text
- [ ] IC-2 (the new test is run by the build):
~~~
New:
~~~text
- [ ] IC-2 (the new test of AC-9 is run by the build; the one of AC-24 is decided by AC-24):
~~~

**Edit S-22. [U-073] `:211` — IC-6: which runs use the foreground worker (S-8)**
Old:
~~~text
no Hilt initialisation error (the foreground worker starts with `FOREGROUND_SERVICE_TYPE_DATA_SYNC`);
~~~
New:
~~~text
no Hilt initialisation error (the manual backup and the restore start the foreground worker with `FOREGROUND_SERVICE_TYPE_DATA_SYNC`; the scheduled run is an ordinary job since U-075 and starts none);
~~~

**Edit S-23. [U-073] `:212` — IC-7 (b): how the replacing work is started (S-9)**
Old:
~~~text
(b) starts new work under the same unique name while it runs, and (c)
~~~
New:
~~~text
(b) starts new work under the same unique name while it runs, by pressing the backup button a second time directly after the first press, before the screen shows the running state (from then on the button cancels), and (c)
~~~

**Edit S-24. [U-073] `:212` — IC-7: when (b) is not conclusive (S-9)**
Old:
~~~text
the two copies of the database do not agree; or, for (c), the system did not stop the run.
~~~
New:
~~~text
the two copies of the database do not agree; for (b), the second press was taken as a cancel, opened a dialog or found the first run ended (no other way lies inside the authorisation: the broadcast needs the third-party setting, which is PO-3); or, for (c), the system did not stop the run.
~~~

**Edit S-25. [U-073] `:213` — IC-8 (a): the "not conclusive" rule of the first part (S-9)**
Old:
~~~text
**Not conclusive** (the second part only): the backup has not started
~~~
New:
~~~text
**Not conclusive** (the first part): the two copies of the database do not agree, the reading taken before the restart is missing, or the regular backup had not run once before it. **Not conclusive** (the second part): the backup has not started
~~~

**Edit S-26. [U-073] `:227` — Affected Code: a row for the test file of AC-24 (S-8)**
Old:
~~~text
One of two new test files; AC-24 names the other |
~~~
New:
~~~text
One of two new test files |
| The new test file of AC-24 (new; name and package fixed by the plan) | None. No test asserts which state WorkManager records for a cancelled or replaced run | The test of AC-24, written inside increment W; absent if the probe shows that it cannot be built |
~~~

**Edit S-27. [U-073] `:247` — Existing Behavior: the foreground service (S-8)**
Old:
~~~text
`setForeground(..., FOREGROUND_SERVICE_TYPE_DATA_SYNC)` still starts (`BackupWorker.kt`). Shown by:
~~~
New:
~~~text
`setForeground(..., FOREGROUND_SERVICE_TYPE_DATA_SYNC)` still starts for a manual backup, Skip and a restore (`WorkerForeground.kt`), and automatic backups do not ask for it (U-075). Shown by:
~~~

**Edit S-28. [U-073] `:247` — Existing Behavior: what shows it (S-8)**
Old:
~~~text
the stop rule and mutation re-run (AC-11), IC-6 (a scheduled run on a device).
~~~
New:
~~~text
the stop rule and mutation re-run (AC-11), the later tests (AC-23), the recorded states (AC-24, IC-7), IC-6 (a scheduled run on a device) and IC-8 (the regular backup after a restart).
~~~

**Edit S-29. [U-073] `:264` — Verification step 6: the file allowed at L0 (M-2)**
Old:
~~~text
L0: only the new test file (and the story's records), no change
~~~
New:
~~~text
L0: only the new test file of AC-9 (and the story's records), no change
~~~

**Edit S-30. [U-073] `:264` — Verification step 6: the files allowed at W (M-2)**
Old:
~~~text
`app/src/main/AndroidManifest.xml` (the one comment line) and `gradle/verification-metadata.xml`; run the gates;
~~~
New:
~~~text
`app/src/main/AndroidManifest.xml` (the one comment line), `gradle/verification-metadata.xml` and the new test file of AC-24 (absent if AC-24's probe shows that the test cannot be built); run the gates;
~~~

**Edit S-31. [U-073] `:264` — Verification step 6: the tests of the stop rule (M-2)**
Old:
~~~text
read the stop-rule result: run the BUG-022 cancellation tests, then
~~~
New:
~~~text
read the stop-rule result: run the BUG-022 cancellation tests and the 19 tests of U-074 (AC-23), then
~~~

**Edit S-32. [U-073] `:267` — Verification step 9: the new test file (M-2)**
Old:
~~~text
lists only the new test file, if the plan adds any, and no existing test;
~~~
New:
~~~text
lists only the new test file of AC-24, if the plan puts it in this folder, and any other the plan adds, and no existing test;
~~~

**Edit S-33. [U-073] `:282` — Platform Work Breakdown, Android row (S-8)**
Old:
~~~text
| Android (Gradle dependency lines, one new Robolectric test, dependency verification, evidence) |
~~~
New:
~~~text
| Android (Gradle dependency lines, two new Robolectric tests (AC-9, AC-24), dependency verification, evidence) |
~~~

**Edit S-34. [U-073] `:284` — Platform Work Breakdown, device row (S-8)**
Old:
~~~text
| Device checks | IC-3 to IC-6 on `Pixel_9_Pro`: the part inside the authorisation is run; the PO-3 part only if decided. Never
~~~
New:
~~~text
| Device checks | IC-3 to IC-6 on `Pixel_9_Pro`: the part inside the authorisation is run; the PO-3 part only if decided. IC-7 and IC-8 on the same emulator. Never
~~~

**Edit S-35. [U-073] `:285` — Platform Work Breakdown, review row (S-8)**
Old:
~~~text
Code review of the build-file diffs and the new test; QA runs
~~~
New:
~~~text
Code review of the build-file diffs and the two new tests; QA runs
~~~

**Edit S-36. [U-073] `:339` — Estimation Guidance: the new test classes (S-8)**
Old:
~~~text
ten version tokens and one new test class; the weight
~~~
New:
~~~text
ten version tokens and two new test classes; the weight
~~~

**Edit S-37. [U-073] `:368` — Implementation Notes: the device criteria (S-8)**
Old:
~~~text
the plan splits each device criterion (IC-3 to IC-6) into the part
~~~
New:
~~~text
the plan splits each of the device criteria IC-3 to IC-6 (IC-7 and IC-8, added by CR-018, need no PO-3 part: the third-party setting is not used and no restore is started for them) into the part
~~~

**Edit S-38. [U-073] `:391-393` — Implementation Notes, "Alignment audit" (S-10)**
Old:
~~~text
because every finding was a text correction with a stated fix.

## Review Findings
~~~
New:
~~~text
because every finding was a text correction with a stated fix. **Added 2026-12-22 (CR-018, Amendment 1; ruling 125):** the criteria AC-23, AC-24, IC-7 and IC-8 were added by CR-018 after this audit. They are checked by the contract-verification gate of this story's plan, not by a new alignment audit; `alignment_audit: passed` in the frontmatter speaks of the criteria before them.

## Review Findings
~~~

### Close-out edits: one restated, three new

The restated X-5a supersedes the one above, because C-49 changes the line it deletes. X-9 is applied when U-077 closes, X-7 and X-8 when
U-083 closes. If U-083 was built with another name for the operation, X-7 and X-8 take that name.

**Close-out X-5a. [CNTR-004] when U-083 closes — The list of open code: item K-4 (restated; supersedes the X-5a above)**
Old:
~~~text
> - **K-4, until story U-083:** `cancelWaitingAutomatic()` does not exist. `App` answers every settings event with `cancelAll()`, also while auto backup is off, whether the user switched it off or an app update emitted the event. That leaves a waiting `INCOMING` backup in place and stops a running regular one. `BackupWorker` does not read the setting when it starts. Affected here: the cancellation block of the interface, the net-new operations in "Surface provenance", "Cancelling" below the unique-name table, "Current version" and "Backward compatibility" (both name the operation as added), and Rules 4b and 7.
~~~
New: (line deleted)

**Close-out X-7. [CNTR-004] when U-083 closes — Caller note: `App` calls the new operation**
Old:
~~~text
`App` (`cancelAll`, `scheduleRegular`, `scheduleContentTrigger`)
~~~
New:
~~~text
`App` (`cancelAll`, `scheduleRegular`, `scheduleContentTrigger` and, since story U-083, `cancelWaitingAutomatic`)
~~~

**Close-out X-8. [CNTR-004] when U-083 closes — Notes, "Port javadoc"**
Old:
~~~text
the javadoc names ten operations. Story U-083 adds the eleventh, `cancelWaitingAutomatic()`, and sets the count and the contract version the javadoc names to those of v5.
~~~
New:
~~~text
the javadoc names eleven operations and contract version 5 (story U-083 added `cancelWaitingAutomatic()`).
~~~

**Close-out X-9. [CNTR-004] when U-077 closes — Caller note: the SMS-received receiver**
Old:
~~~text
`SmsBroadcastReceiver` also calls `scheduleIncoming` until story U-077 deletes it; it is not delivered its broadcast.
~~~
New:
~~~text
`SmsBroadcastReceiver`, which also called `scheduleIncoming` and was not delivered its broadcast, was deleted by story U-077.
~~~

With these there are 18 close-out edits. In order: X-1a, X-1b (U-076); X-2a to X-2i, X-9 (U-077); X-4 (U-081); X-5a, X-7, X-8 (U-083); X-5b
(the last of the four); X-6 (U-073).

### Changes to obligations elsewhere in this record

- **U-077**, "What each story must cite": at its close also X-9.
- **U-083**, the same list: at its close the restated X-5a, X-7, X-8 and X-5b.
- **U-073:** S-19 to S-38 are added to S-0 to S-18. The rule for X-6 is unchanged; case (b) of IC-7 can well end as "not conclusive", and
  X-6 then names that case as not observed.
- **Edit counts:** 123 edits in seven files: CNTR-004 50, CNTR-005 2, CNTR-006 2, DES-005 21, DES-014 5, REQ-005 4, U-073 39.

### Applier's check, extended

This script replaces modes `applied` and `closeout` of the first one. Read-only; saved as `cr018_check_a1.py` in a folder outside the
repository and run from there with `python -I cr018_check_a1.py <repository>`. It expects the state before the first close-out edit.

```python
"""CR-018 with Amendment 1: check. Read-only. From a folder outside the repository:
   python -I cr018_check_a1.py <repository path>
Builds the expected files in memory (commit 9d4e48bf, the 93 edits, then the edits of Amendment 1), compares
them with the working tree, counts every old and new text, and applies the open close-out edits in memory."""
import os, re, subprocess, sys
repo, base = os.path.abspath(sys.argv[1]), '9d4e48bf'
if os.path.normcase(os.getcwd()).startswith(os.path.normcase(repo)):
    sys.exit('stop: the current directory is inside the repository')
REC = 'sdlc/artifacts/build/change-records/CR-018-cntr-004-v5-cancellation-waiting-backups-retry-cap.md'
def disk(p): return open(os.path.join(repo, p), 'rb').read().decode('utf8').replace('\r\n', '\n')
rec = disk(REC)
paths = dict(re.findall(r'^\| `([A-Z]+-\d+)` \| `(sdlc/[^`]+)` \|', rec, re.M))
def blocks(prefix):
    return re.findall(r'^\*\*' + prefix + r'([A-Z]-\d+[a-z]?)\. \[([A-Z]+-\d+)\][^\n]*\*\*\nOld:\n~~~text\n(.*?)\n~~~\n'
                      r'(?:New:\n~~~text\n(.*?)\n~~~|New: \(line deleted\))', rec, re.M | re.S)
first = blocks('')
edits, close = [r for r in first if r[0][0] != 'X'], {r[0]: r for r in first if r[0][0] == 'X'}
more = blocks('Edit '); close.update({r[0]: r for r in blocks('Close-out ')})
now = {k: disk(p) for k, p in paths.items()}
want = {k: subprocess.check_output(['git', '-C', repo, 'show', base + ':' + p]).decode('utf8').replace('\r\n', '\n')
        for k, p in paths.items()}
bad = amended = 0
def fail(*a):
    global bad; bad += 1; print('BAD', *a)
for i, f, o, n in edits + more:
    if want[f].count(o) != 1: fail(i, f, 'old at its turn:', want[f].count(o))
    want[f] = want[f].replace(o, n)
for k in paths:
    if now[k] != want[k]: fail(k, 'differs from the expected text')
for i, f, o, n in edits:
    final = n
    for _, g, p, q in more:                       # an amended new text is expected in its amended form
        if g == f and p in final: final = final.replace(p, q)
    amended += final != n
    if (now[f].count(o), now[f].count(final)) != (0, 1): fail(i, f, 'old, new:', now[f].count(o), now[f].count(final))
for i, f, o, n in more:
    if (now[f].count(o), now[f].count(n)) != (0, 1): fail(i, f, 'old, new:', now[f].count(o), now[f].count(n))
order = ('X-1a X-1b X-2a X-2b X-2c X-2d X-2e X-2f X-2g X-2h X-2i X-9 X-4 X-5a X-7 X-8 X-5b X-6').split()
if sorted(order) != sorted(close): fail('close-out ids', sorted(close))
for i in order:
    _, f, o, n = close[i]
    if now[f].count(o) != 1: fail(i, f, 'old at its turn:', now[f].count(o))
    now[f] = now[f].replace(o, n) if n else now[f].replace(o + '\n', '')
print('edits', len(edits), '(amended', str(amended) + ') amendment', len(more), 'close-out', len(order), 'bad', bad)
sys.exit(1 if bad else 0)
```

Expected: `edits 93 (amended 8) amendment 30 close-out 18 bad 0`, exit code 0. "Amended" counts the earlier edits whose new text the
amendment changes; for them the amended text must occur once.

---

## Order relative to the code

| Statements | True in the code | How the text marks it |
|------------|------------------|-----------------------|
| The report of a cancelled run; the known gap; the corrections; the stops and the attempt count | Now | Nothing to mark |
| "no number of stops refuses a start", INV-3's new sentences, C-36 | From U-081 | K-3 |
| Rule 4b, the operation, `cancelAll()` not used for the switch-off, Rule 7's exception | From U-083 | K-4 |
| The conditions of C-9, C-12, C-19, C-21, C-33, C-40 | From U-076, with the clauses they belong to | K-1 |
| Test rows D-5 and D-6 | "Added by story …" is true before and after | — |

The text is applied before the code, as in CR-017: U-081 and U-083 may not start without the approved text.

---

## Rulings on the questions, and scope concerns

The five questions of the first draft are answered by the orchestrator (2026-12-22; ruling 123, Record 35).

1. **Q-1. Ruling, 2026-12-22:** Rule 4b is not a breaking change for the contract's consumers. It is additive and gated by the tests of
   story U-083; it changes what the user sees, by the product owner's decision ("The version step").
2. **Q-2. Ruling, 2026-12-22:** CNTR-MODERNIZATION-005 gets the remark in brackets (B-0, B-1). BUG-032, item 4, is cited as an open item, not
   as a promise.
3. **Q-3. Ruling, 2026-12-22:** the two corrections of DES-MODERNIZATION-014 that rulings 84 and 95 left for a later record stay out. They are
   listed under "Not edited, on purpose". No edit here touches either sentence.
4. **Q-4. Ruling, 2026-12-22:** `cancelWaitingAutomatic()` is the contract's name for the operation. The plan of U-083 may propose another as a
   scope concern; the contract is then corrected with X-5a.
5. **Q-5. Ruling, 2026-12-22:** the hand-overs to U-073 are criteria (AC-23, AC-24, IC-7, IC-8), each decided by a named evidence file, each
   with its "not conclusive" rule, and none needs a device setting, a permission or a standby-bucket command.

**Scope Concerns**

6. **BUG-033 and what emits the settings event.** See Evidence E-4. BUG-033 says that the registrations stay "until the next app
   start". Neither the start of the process nor the opening of the main screen emits the event. The orchestrator corrects the bug's
   sentence.
7. **No story owns `observe()`.** The contract now says that the operation is a stub. Building it, or removing it from the port, is a
   decision for later. It is not in the "Code not yet at v5" list, because every item there has a story (U-074 contract
   verification, section 3).

---

## Plan

- **Execution Window:** Inline, after approval, in one step and one commit of documents. Not a story to schedule.
- **Assigned To:** Solution Architect or orchestrator (contracts, designs), Requirements Analyst (requirement note, story U-073); Design Auditor (applied-text check)
- **Sprint:** None

### Fix Order

1. [x] Orchestrator: rulings on Q-1 to Q-5 (ruling 123); no edit is dropped. [x] Approval of this record (2026-12-22)
2. [x] CNTR-MODERNIZATION-004: C-0 to C-45 — ROOT FIX
3. [x] DES-MODERNIZATION-005: D-0 to D-18; DES-MODERNIZATION-014: E-0 to E-2; CNTR-MODERNIZATION-005: B-0, B-1; CNTR-MODERNIZATION-006: N-0, N-1
4. [x] REQ-MODERNIZATION-005: R-0, R-1; story U-073: S-0 to S-18
5. [x] The applier's check, mode `applied`, and the searches below it
6. [x] Design Auditor: independent check of the applied text (`evidence/CR-018-applied-text-check.md`): FAIL on M-1 and M-2; findings taken up by Amendment 1
7. [x] Amendment 1: C-46 to C-49, D-19, D-20, E-3, E-4, R-2, R-3, S-19 to S-38
8. [ ] Delta check of Amendment 1 and of the close-out edits
9. [ ] Close-out edits, each when its story closes: X-1 (U-076), X-2 and X-9 (U-077), X-4 (U-081), X-5, X-7 and X-8 (U-083), X-6 (U-073)

---

## Cascade Analysis

**Root Layer:** Design and contracts (CNTR-MODERNIZATION-004).
**Root Defect:** INV-3 left open where the cap is applied, and the code put it at the start of a run. The contract had no rule for a
cancelled run or for switching auto backup off, and it kept migration-time statements after the migration.
**Cascade Direction:** Subject 1: code first (U-074), then the contract. Subjects 2 and 3: contract first, then the code. Subjects 4
and 5: text only.

| Step | From | To | Propagated? | Evidence |
|------|------|----|-------------|----------|
| 1 | INV-3 ("by capping retry scheduling") | Code | Yes, in the wrong place | BUG-030, Root Cause Analysis |
| 2 | `cancelAll()` for every settings event | User behaviour | Yes, against the later decision | Story U-083, "What happens today" |
| 3 | Contract | DES-MODERNIZATION-005 | Yes | Mapping row, trade-offs, port table |
| 4 | Contract | Story U-073 | Stale version and dependencies | Ruling 87 |

---

## Applier's check

### The script

(For the files as they stand after Amendment 1, use the script of that amendment; mode `head` below stays valid.) Read-only. Save it as `cr018_check.py` in a folder outside the repository and run it from there. It reads the edits from this record,
so the texts exist only once.

```python
"""CR-018 check. Read-only. Usage, from a folder outside the repository:
   python -I cr018_check.py <repository path> head|applied|closeout [commit]
head:     every old text occurs once at the commit; the edits are applied in memory, in order, and the result is checked.
applied:  in the working tree every old text occurs 0 times and every new text once.
closeout: in the working tree, the count of the old and the new text of each close-out edit."""
import os, re, subprocess, sys
repo, mode = os.path.abspath(sys.argv[1]), sys.argv[2]
base = sys.argv[3] if len(sys.argv) > 3 else '9d4e48bf'
if os.path.normcase(os.getcwd()).startswith(os.path.normcase(repo)):
    sys.exit('stop: the current directory is inside the repository')
REC = 'sdlc/artifacts/build/change-records/CR-018-cntr-004-v5-cancellation-waiting-backups-retry-cap.md'
def disk(p): return open(os.path.join(repo, p), 'rb').read().decode('utf8').replace('\r\n', '\n')
def head(p): return subprocess.check_output(['git', '-C', repo, 'show', base + ':' + p]).decode('utf8').replace('\r\n', '\n')
rec = disk(REC)
paths = dict(re.findall(r'^\| `([A-Z]+-\d+)` \| `(sdlc/[^`]+)` \|', rec, re.M))
pat = (r'^\*\*([A-Z]-\d+[a-z]?)\. \[([A-Z]+-\d+)\][^\n]*\*\*\nOld:\n~~~text\n(.*?)\n~~~\n'
       r'(?:New:\n~~~text\n(.*?)\n~~~|New: \(line deleted\))')
rows = re.findall(pat, rec, re.M | re.S)
edits, close = [r for r in rows if r[0][0] != 'X'], [r for r in rows if r[0][0] == 'X']
text = {k: (head if mode == 'head' else disk)(p) for k, p in paths.items()}
bad = 0
if mode == 'closeout':
    for i, f, o, n in close: print(i, f, 'old', text[f].count(o), 'new', text[f].count(n) if n else '-')
    sys.exit(0)
if mode == 'head':
    start = dict(text)
    for i, f, o, n in edits:
        c = (start[f].count(o), text[f].count(o))
        if c != (1, 1): bad += 1; print('BAD', i, f, 'old at commit, old in sequence:', c)
        text[f] = text[f].replace(o, n)
for i, f, o, n in edits:
    c = (text[f].count(o), text[f].count(n))
    if c != (0, 1): bad += 1; print('BAD', i, f, 'old, new:', c)
if mode == 'head':
    for i, f, o, n in close:
        if text[f].count(o) != 1: bad += 1; print('BAD', i, f, 'old:', text[f].count(o))
        text[f] = text[f].replace(o + '\n', '') if not n else text[f].replace(o, n)
print('edits', len(edits), 'close-out', len(close), 'bad', bad)
sys.exit(1 if bad else 0)
```

- **Before applying:** `python -I cr018_check.py <repository> head` prints `edits 93 close-out 15 bad 0`. Exit code 0.
- **After applying:** `python -I cr018_check.py <repository> applied` prints `edits 93 close-out 15 bad 0`. Every old text then occurs 0
  times and every new text once.
- **At each close-out:** `python -I cr018_check.py <repository> closeout` prints the counts. Before an edit its old text counts 1 (X-5b:
  0 until the four items are gone); afterwards 0.
- The `applied` mode is for this step only: later close-out edits change some of the new texts.

### Searches after applying

| Search | Expected |
|--------|----------|
| "Code not yet at v4" in CNTR-004 and DES-005 | The first line of the list, the v4 changelog entry, and the bracket in DES-005's CR-017 paragraph |
| `CompositeScheduler`, `LegacyScheduler` in CNTR-004 | Only sentences that say they are gone |
| `Flow<` in CNTR-004 and in DES-005's port block and table | None |
| "capping retry scheduling" in CNTR-004 and DES-005 | None |
| "Draft; not finalized" in CNTR-004 | None |
| `cancelWaitingAutomatic` in CNTR-004 | The interface, the provenance sentence, "Cancelling", the version line, K-4, the changelog, the compatibility bullet, Rules 4b and 7, two Notes bullets |
| `CR-018` in `change_records` | All seven files |
| An absolute path in an edited text | None |

### Counts found when this record was written

The script above was taken out of this record and run in mode `head` against `9d4e48bf` and against `50480439`: each time 93 edits, 15
close-out edits, 0 bad. "After" is the result of applying the edits in memory, in order. "Old at `9d4e48bf`" is the required 1 for
every edit.

| Edit | File | Old at `9d4e48bf` | After: old | After: new |
|---|---|---|---|---|
| C-0 | CNTR-004 | 1 | 0 | 1 |
| C-1 | CNTR-004 | 1 | 0 | 1 |
| C-2 | CNTR-004 | 1 | 0 | 1 |
| C-3 | CNTR-004 | 1 | 0 | 1 |
| C-4 | CNTR-004 | 1 | 0 | 1 |
| C-5 | CNTR-004 | 1 | 0 | 1 |
| C-6 | CNTR-004 | 1 | 0 | 1 |
| C-7 | CNTR-004 | 1 | 0 | 1 |
| C-8 | CNTR-004 | 1 | 0 | 1 |
| C-9 | CNTR-004 | 1 | 0 | 1 |
| C-10 | CNTR-004 | 1 | 0 | 1 |
| C-11 | CNTR-004 | 1 | 0 | 1 |
| C-12 | CNTR-004 | 1 | 0 | 1 |
| C-13 | CNTR-004 | 1 | 0 | 1 |
| C-14 | CNTR-004 | 1 | 0 | 1 |
| C-15 | CNTR-004 | 1 | 0 | 1 |
| C-16 | CNTR-004 | 1 | 0 | 1 |
| C-17 | CNTR-004 | 1 | 0 | 1 |
| C-18 | CNTR-004 | 1 | 0 | 1 |
| C-19 | CNTR-004 | 1 | 0 | 1 |
| C-20 | CNTR-004 | 1 | 0 | 1 |
| C-21 | CNTR-004 | 1 | 0 | 1 |
| C-22 | CNTR-004 | 1 | 0 | 1 |
| C-23 | CNTR-004 | 1 | 0 | 1 |
| C-24 | CNTR-004 | 1 | 0 | 1 |
| C-25 | CNTR-004 | 1 | 0 | 1 |
| C-26 | CNTR-004 | 1 | 0 | 1 |
| C-27 | CNTR-004 | 1 | 0 | 1 |
| C-28 | CNTR-004 | 1 | 0 | 1 |
| C-29 | CNTR-004 | 1 | 0 | 1 |
| C-30 | CNTR-004 | 1 | 0 | 1 |
| C-31 | CNTR-004 | 1 | 0 | 1 |
| C-32 | CNTR-004 | 1 | 0 | 1 |
| C-33 | CNTR-004 | 1 | 0 | 1 |
| C-34 | CNTR-004 | 1 | 0 | 1 |
| C-35 | CNTR-004 | 1 | 0 | 1 |
| C-36 | CNTR-004 | 1 | 0 | 1 |
| C-37 | CNTR-004 | 1 | 0 | 1 |
| C-38 | CNTR-004 | 1 | 0 | 1 |
| C-39 | CNTR-004 | 1 | 0 | 1 |
| C-40 | CNTR-004 | 1 | 0 | 1 |
| C-41 | CNTR-004 | 1 | 0 | 1 |
| C-42 | CNTR-004 | 1 | 0 | 1 |
| C-43 | CNTR-004 | 1 | 0 | 1 |
| C-44 | CNTR-004 | 1 | 0 | 1 |
| C-45 | CNTR-004 | 1 | 0 | 1 |
| D-0 | DES-005 | 1 | 0 | 1 |
| D-1 | DES-005 | 1 | 0 | 1 |
| D-2 | DES-005 | 1 | 0 | 1 |
| D-3 | DES-005 | 1 | 0 | 1 |
| D-4 | DES-005 | 1 | 0 | 1 |
| D-5 | DES-005 | 1 | 0 | 1 |
| D-6 | DES-005 | 1 | 0 | 1 |
| D-7 | DES-005 | 1 | 0 | 1 |
| D-8 | DES-005 | 1 | 0 | 1 |
| D-9 | DES-005 | 1 | 0 | 1 |
| D-10 | DES-005 | 1 | 0 | 1 |
| D-11 | DES-005 | 1 | 0 | 1 |
| D-12 | DES-005 | 1 | 0 | 1 |
| D-13 | DES-005 | 1 | 0 | 1 |
| D-14 | DES-005 | 1 | 0 | 1 |
| D-15 | DES-005 | 1 | 0 | 1 |
| D-16 | DES-005 | 1 | 0 | 1 |
| D-17 | DES-005 | 1 | 0 | 1 |
| D-18 | DES-005 | 1 | 0 | 1 |
| E-0 | DES-014 | 1 | 0 | 1 |
| E-1 | DES-014 | 1 | 0 | 1 |
| E-2 | DES-014 | 1 | 0 | 1 |
| B-0 | CNTR-005 | 1 | 0 | 1 |
| B-1 | CNTR-005 | 1 | 0 | 1 |
| N-0 | CNTR-006 | 1 | 0 | 1 |
| N-1 | CNTR-006 | 1 | 0 | 1 |
| R-0 | REQ-005 | 1 | 0 | 1 |
| R-1 | REQ-005 | 1 | 0 | 1 |
| S-0 | U-073 | 1 | 0 | 1 |
| S-1 | U-073 | 1 | 0 | 1 |
| S-2 | U-073 | 1 | 0 | 1 |
| S-3 | U-073 | 1 | 0 | 1 |
| S-4 | U-073 | 1 | 0 | 1 |
| S-5 | U-073 | 1 | 0 | 1 |
| S-6 | U-073 | 1 | 0 | 1 |
| S-7 | U-073 | 1 | 0 | 1 |
| S-8 | U-073 | 1 | 0 | 1 |
| S-9 | U-073 | 1 | 0 | 1 |
| S-10 | U-073 | 1 | 0 | 1 |
| S-11 | U-073 | 1 | 0 | 1 |
| S-12 | U-073 | 1 | 0 | 1 |
| S-13 | U-073 | 1 | 0 | 1 |
| S-14 | U-073 | 1 | 0 | 1 |
| S-15 | U-073 | 1 | 0 | 1 |
| S-16 | U-073 | 1 | 0 | 1 |
| S-17 | U-073 | 1 | 0 | 1 |
| S-18 | U-073 | 1 | 0 | 1 |

Close-out edits:

| Edit | File | Trigger | Old, once this record is applied | Old, before |
|---|---|---|---|---|
| X-1a | CNTR-004 | U-076 | 1 | 1 |
| X-1b | CNTR-004 | U-076 | 1 | 0 |
| X-2a | CNTR-004 | U-077 | 1 | 1 |
| X-2b | CNTR-004 | U-077 | 1 | 0 |
| X-2c | CNTR-004 | U-077 | 1 | 0 |
| X-2d | DES-005 | U-077 | 1 | 0 |
| X-2e | DES-014 | U-077 | 1 | 1 |
| X-2f | DES-014 | U-077 | 1 | 1 |
| X-2g | DES-014 | U-077 | 1 | 1 |
| X-2h | DES-014 | U-077 | 1 | 1 |
| X-2i | REQ-005 | U-077 | 1 | 1 |
| X-4 | CNTR-004 | U-081 | 1 | 0 |
| X-5a | CNTR-004 | U-083 | 1 | 0 |
| X-5b | CNTR-004 | the last of the four | 0 | 0 |
| X-6 | CNTR-004 | U-073 | 1 | 0 |

---

## Execution

### Changes Made

The 93 edits of this record, on `9d4e48bf` ("Applied 2026-12-22"), and the 30 edits of Amendment 1 ("Amendment 1 applied 2026-12-22"). The
close-out edits are open.

### Verification Evidence

The counts of both runs are in the two "applied" sections at the end. Independent check:
`sdlc/artifacts/build/change-records/evidence/CR-018-applied-text-check.md`.

### Commit Traceability

| Commit | Date | Branch | Scope | Author |
|--------|------|--------|-------|--------|
| `2893e6a0` | 2026-12-22 | sdlc/modernization-plan | The 93 edits in the seven files, and this record | Orchestrator (text by the Requirements Analyst) |
| (to be added by the orchestrator) | | sdlc/modernization-plan | Amendment 1: five files, and this record | |

---

## Not verified

- **What emitted the settings event in the Android 7.0 observation** is inferred, not proved (E-4).
- **Whether a system stop can be produced on the emulator** without a device setting. If not, IC-7 (c) is "not conclusive".
- **Nothing was run on the app.** No Gradle, test, device or network. Code was read with `git show` and `git grep` at `50480439`.
- **Which state WorkManager records for a cancelled, replaced or system-stopped run was not observed on a device.** It is read in the
  library by U-074's planner and gate. Story U-073 observes it (IC-7).
- **The library facts** behind C-9, C-12, C-25, C-33, C-34 and C-39 are taken from the reports of U-074, U-076, BUG-030 and U-083. They
  were not read again for this record.
- **Rule 4b and the new place of the cap are targets.** U-083 has no plan yet; that a running entry can be held in the test harness is
  its open obligation P-1. If its plan finds that a sentence cannot be met, the sentence comes back to a change record.
- **What the legacy scheduler did beyond 300 s** (BUG-030, Not verified 3). D-15 no longer claims parity there.
- **How often** a fallback replaces a healthy registration, or the system stops a backup four times, on a real phone.
- **Class names in S-9** for the tests of U-076, U-081 and U-083 are plans or working names; the criterion says where the final names
  are read.
- **The `SMS_DELIVER` rule** behind `RECEIVE_SMS` (CR-017, "Not verified") is still recalled, not read.

---

## Artifacts Consulted

| Artifact | Read |
|----------|------|
| `sdlc/artifacts/build/change-records/CR-017-cntr-004-scheduler-never-boot-example-and-receiver.md` | Full |
| Decision appendix (path above) | `### Record 24` to the end (Record 34) |
| `CNTR-MODERNIZATION-004` | Full |
| `CNTR-MODERNIZATION-005`, `CNTR-MODERNIZATION-006` | Boundary, definition or type parts, rules, error handling |
| `CNTR-MODERNIZATION-001`, `-002`, `-003`, `-007`, `-008` | Search hits only |
| `DES-MODERNIZATION-005` | Full |
| `DES-MODERNIZATION-014` | Frontmatter, top notes, D10, D13 (part), D14, Integration Contracts (part), Risks, search hits |
| `DES-MODERNIZATION-012` | Dispatch and cancel passages, contract part, Risks |
| `DES-MODERNIZATION-001`, `-002`, `-003`, `-007`, `-008`, `-010`, `-013` | Search hits; Notes of -008 |
| `REQ-MODERNIZATION-005` | Full |
| `REQ-MODERNIZATION-013`, `-016`, `-017`, `-020` | The parts on scheduling, execution and tests |
| Other requirements and the epics | Search hits only |
| Story U-074, its plan (Amendment A1, 2.2 to 2.4, 2.7, 2.8, 8.1, 9, 10) and `contract-verification.md` | As listed; the report in full |
| Story U-076 (contract references, notes), its plan (Amendment A1, 8.1 to 8.5, 10) and `contract-verification.md` | As listed; the report in full |
| Story U-077 (story, criteria, contract references, notes), its plan (Amendment A1, 8, 9) and `contract-verification.md` | As listed; the report in full |
| Stories U-073, U-081, U-083 | Full |
| Story U-075 (implementation notes, review findings, notes), its plan, section 10, and its evidence files `AC12-emulator.txt` and `AC12-iii-log-attempt1.txt` | As listed; the evidence in part |
| Stories U-071, U-072, U-078, U-079, U-082, U-084 | Search hits for contract, design and hand-over |
| `sdlc/artifacts/build/sprints/sprint-025/sprint-plan.md` | Full |
| BUG-030; BUG-031 (from Suggested Approach); BUG-032; BUG-033 | Full or as listed |
| Code at `50480439` | `WorkerCancellation.kt`, `BackupWorker.kt`, `RestoreWorker.kt`, `WorkManagerCancelCollector.kt`, `WorkManagerScheduler.kt`, `BackupScheduler.java`, `SchedulerState.java`, `ScheduledJob.java`, `BackupType.java`, `App.java`, `MainViewModel.kt`, `BackupBroadcastReceiver.java`, `PackageReplacedReceiver.java`, `MainActivity.java`, the settings fragments, `FlowCollectHelper.kt`, `FlowSyncStateRepository.kt` (the parts cited; the last four at `9d4e48bf`); the port at `f1c27969` |

---

## Closure

- **Root Cause Category:** (at closure)
- **Prevention Recommendation:** When a contract states a limit, it states where in the code the limit is applied and what must not
  count towards it. When a story deletes a class, it searches the contracts for the class name.
- **Closed By:**
- **Date Closed:**

---

## Applied 2026-12-22

The 93 edits were applied to the working tree on commit `9d4e48bf8a53fb5f4df389dd99eb58a0e85ec166`, in the order of this record. The
orchestrator committed them afterwards as `2893e6a0`.

| File | Edits | Lines before | Lines after | Line endings, before and after |
|------|-------|--------------|-------------|--------------------------------|
| CNTR-MODERNIZATION-004 | 46 | 461 | 489 | CRLF only |
| CNTR-MODERNIZATION-005 | 2 | 278 | 282 | CRLF only |
| CNTR-MODERNIZATION-006 | 2 | 410 | 411 | CRLF only |
| DES-MODERNIZATION-005 | 19 | 517 | 535 | CRLF only |
| DES-MODERNIZATION-014 | 3 | 2281 | 2287 | LF only |
| REQ-MODERNIZATION-005 | 2 | 90 | 93 | LF only |
| Story U-073 | 19 | 354 | 400 | LF only |

- **Before applying:** none of the seven files had an uncommitted change.
- **Applier's check, mode `applied`:** 93 edits, 0 bad. Every old text occurs 0 times and every new text once.
- **Frontmatter:** loads as YAML in all seven files. Only `change_records` changed, and in U-073 also `dependencies` and `related_items`.
- **Close-out edits X-1a to X-6 are open.** The old text of 14 of the 15 occurs once. X-5b counts 0, as intended: its old text appears only
  when no item is left in the list. Applying all close-out edits in memory, in order, finds each old text once, X-5b included.

---

## Amendment 1 applied 2026-12-22

The 30 edits of Amendment 1 were applied to the working tree on the text committed as `2893e6a0`. The five files had no uncommitted
change before. The orchestrator commits the result.

| File | Edits | Lines before | Lines after | Line endings, before and after |
|------|-------|--------------|-------------|--------------------------------|
| CNTR-MODERNIZATION-004 | 4 | 489 | 489 | CRLF only |
| DES-MODERNIZATION-005 | 2 | 535 | 536 | CRLF only |
| DES-MODERNIZATION-014 | 2 | 2287 | 2288 | LF only |
| REQ-MODERNIZATION-005 | 2 | 93 | 93 | LF only |
| Story U-073 | 20 | 400 | 401 | LF only |

- **Extended check:** `edits 93 (amended 8) amendment 30 close-out 18 bad 0`. All seven files equal the text at `9d4e48bf` with the 123
  edits applied, apart from line endings. Every old text occurs 0 times. Every new text occurs once, eight of them in their amended form.
- **Close-out edits:** all 18 are open, and each finds its old text once when they are applied in memory in the order given.
- **Frontmatter:** unchanged by the amendment in all seven files; it loads as YAML.
- **Still to do:** the delta check of this amendment, and the orchestrator's commit.

## After the re-check (2026-12-22, orchestrator)

The independent check of the applied text (`sdlc/artifacts/build/change-records/evidence/CR-018-applied-text-check.md`) failed the first application on two passages (M-1, M-2) and passed after Amendment 1: all 123 edits are in place, the 18 close-out edits apply in order, and no must-fix item remains. Its four remaining points are settled as follows.

- **T-1** (story U-073, IC-7 (b): "no other way lies inside the authorisation"): corrected by a dated note in the story: the way BUG-035 item 1 describes (opening the main screen with the extra it trusts) also starts a manual backup; the story's plan decides which way the device step uses, and says that the fix of BUG-035 will remove that way.
- **T-2** (story U-073, SC-9: "Each device criterion is split in two"): corrected by the same note: IC-7 and IC-8 have no part that waits for the product owner.
- **T-3** (no check script for the time of the close-outs): accepted as it is. Whoever applies a close-out edit checks that edit alone: its old text occurs exactly once before, its new text exactly once after. The bullet that points to the superseded mode of the script is read with this sentence.
- **T-4** (this record's own row for S-12): Record 35 of the decision appendix exists, with rulings 122 to 126.

The record is set to implemented. The close-out edits X-1a to X-9 stay open and are applied by the orchestrator when their stories close.

## Addition of 2026-12-24: four further close-out edits at the close of story U-083 (ruling 171)

Story U-083 is closed. Its plan (section 8.2, Amendments A3 and A4) and its contract verification of 2026-12-23 (recommendations R-1 and R-3) found
four texts of the contract that the close needs and that are not among the 18 close-out edits above. The orchestrator accepted them with ruling 171
(decision appendix, Record 66). The contract stays `approved` at version 5; no item is added to the list of open code. They are applied after X-5a, X-7,
X-8 and X-5b, in this order.

**Close-out X-10. [CNTR-004] when U-083 closes — Rule 4a: a known limit (BUG-043, Item 3)**
Old:
~~~text
The encryption-degraded check comes first and changes nothing (U-054). (v4, CR-017; the legacy rule, `BackupJobs.java:132`.
~~~
New:
~~~text
The encryption-degraded check comes first and changes nothing (U-054). Known limit: when an `UPDATE` has failed, the gates are read again before the `CANCEL_AND_REENQUEUE` fallback. If the schedule is set to "Never" between that reading and the fallback's enqueue, the regular backup is registered at the old interval; the next restart, app update or settings event cancels it (BUG-043). (v4, CR-017; the legacy rule, `BackupJobs.java:132`.
~~~

**Close-out X-11. [CNTR-004] when U-083 closes — Rule 4b, the end of known limit (2)**
Old:
~~~text
each later start ends at once, until the next settings event or app update cancels it. (3) Disconnecting
~~~
New:
~~~text
each later start ends at once, until the next settings event or app update cancels it. The same holds for an entry that is enqueued just after the switch by a call that had still read "on". (3) Disconnecting
~~~

**Close-out X-12. [CNTR-004] when U-083 closes — Changelog of v5, item 9**
Old:
~~~text
9. Story U-081 brings the code to item 3 and story U-083 to item 2; an open one is listed under "Code not yet at v5".
~~~
New:
~~~text
9. Story U-081 brought the code to item 3 and story U-083 to item 2; both are done.
~~~

**Close-out X-13. [CNTR-004] when U-083 closes — Changelog of v4, item 7**
Old:
~~~text
; until then see "Code not yet at v4".
~~~
New:
~~~text
; both are done (stories U-076 and U-077).
~~~

With these there are 22 close-out edits. Applied so far: X-1a, X-1b (U-076); X-2a to X-2i, X-9 (U-077); X-4 (U-081); X-5a, X-7, X-8, X-5b and X-10 to X-13 (U-083).
Open: X-6 (story U-073). Each old text above is a part of a longer line. X-10 states that the remaining window breaks Rule 4a as worded until BUG-043's
Item 3 is fixed (its criterion AC-16 removes the sentence again). X-12 and X-13 correct two changelog sentences that pointed to the list X-5b removes.
