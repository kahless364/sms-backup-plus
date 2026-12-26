---
status: approved
artifact_type: interface-contract
consumers: []
related_requirements:
  - REQ-MODERNIZATION-013
  - REQ-MODERNIZATION-015
related_design_docs:
  - DES-MODERNIZATION-012
  - DES-MODERNIZATION-014
related_stories: []
change_records:
  - CR-001
  - CR-015
  - CR-017
  - CR-018
  - CR-020
  - CR-023
  - CR-024
id: CNTR-MODERNIZATION-004
title: ''
domain: modernization
contract_type: ''
producer: ''
---

# CNTR-MODERNIZATION-004: BackupScheduler Port

> One-line note: defines the `BackupScheduler` port — the single core↔app scheduling boundary that retires the four legacy background-execution mechanisms behind one binding flip, preserving four behavioral invariants verified line-for-line against `BackupJobs.java`.

## Overview

This contract specifies the **`BackupScheduler` port** — the app-owned hexagonal port through which all background backup/restore scheduling flows in SMS Backup+. It is the central abstraction of migration unit MU-005 ("THE SPINE") and design DES-MODERNIZATION-005: a single port behind which four overlapping legacy mechanisms (Firebase JobDispatcher, the `SmsJobService` lifecycle bridge, `AlarmManagerDriver`, and `AsyncTask`-based execution) collapse into one WorkManager-backed implementation, swapped by one DI binding change.

The port lives in the **core module** and carries **no Android scheduler types in its signature** (no `com.firebase.*`, no `androidx.work.*`, no `Constraints`/`WorkRequest`/`BackoffPolicy`). All Android-specific construction lives in the adapter. This keeps the "when and how to schedule" decision logic unit-testable off-device and makes the legacy→WorkManager cutover a binding flip plus a worker implementation rather than a call-site rewrite.

This contract is the load-bearing artifact for the four MU-005 invariants. It encodes the **verified** source values (corrected from plausible misreadings) so that the WorkManager adapter is a mechanical translation of the behavior of the legacy `BackupJobs.java` (deleted by story U-017), not a reinterpretation of it. Where a later version adds a rule the legacy code did not have (v5, Rule 4b; v6, Rule 9), the rule says so.

## Contract Boundary

This is a **service / module-interface contract** across one internal boundary (core ↔ app).

| Side | Component | Module | Role |
|------|-----------|--------|------|
| **Producer (port owner)** | `BackupScheduler` interface | core | Declares the scheduling contract; owns the value objects (`BackupType`, `SchedulerConfig`, `SchedulerState`). No Android scheduler type in any signature. |
| **Producer (sole production impl)** | `WorkManagerScheduler` adapter | app | Implements the port by mapping each call to `WorkRequest`s; the content-URI trigger needs no version branch at the minSdk 24 floor (REQ-MODERNIZATION-015; the code branch that served the lower levels is removed by story S1 of DES-MODERNIZATION-014); re-imposes the 300s backoff cap at the worker (DES-MODERNIZATION-005 §System Architecture, ADR-005-A/B). |
| **Producer (debug-only impls)** | None. `LegacyScheduler` (wrapped `BackupJobs`) and `CompositeScheduler` (delegated to both, logged divergence) no longer exist | — | History: they served the parallel run before the cutover of story U-017. |
| **Consumers** | The `com.zegoggles.smssync.BACKUP` broadcast receiver (CNTR-MODERNIZATION-005), boot receiver, package-replaced receiver, content-URI observer path (the content-trigger worker), settings UI, `App` (it handles the settings event that the settings UI and the package-replaced receiver raise), the main screen's view model (manual backup, Skip, restore). From v4 the SMS-received receiver is not a consumer (CR-017) | app | Except the settings UI and the package-replaced receiver, which only raise the settings event: resolve the **injected** `BackupScheduler` (Hilt; DES-008) and call its operations. They depend on the port, never on a concrete mechanism (AC-1). |

**Producer:** `WorkManagerScheduler` adapter (DES-MODERNIZATION-005).
**Consumers:** the components of the Consumers row. None constructs `BackupJobs` any more. Those that call the port (caller note below) use the Hilt-provided `BackupScheduler` (DES-008), by injection or, in the receivers, through `App.getScheduler(context)`. The settings UI and the package-replaced receiver only raise the settings event, which `App` handles.

> Caller note (v5; `git grep` over `app/src/main` at commit `50480439`). `BackupJobs` and `SmsJobService` no longer exist. The production callers of the port are `BackupBroadcastReceiver` (`scheduleImmediate`), `BootReceiver` (`scheduleBootup`), `App` (`cancelAll`, `scheduleRegular`, `scheduleContentTrigger` and, since story U-083, `cancelWaitingAutomatic`), `BackupTriggerWorker` (`scheduleIncoming`) and `MainViewModel` (`scheduleManual`, `scheduleRestore`). `SmsBroadcastReceiver`, which also called `scheduleIncoming` and was not delivered its broadcast, was deleted by story U-077. `cancelRegular` is called only inside the adapter; `cancel(jobKind)` and `observe` have no production caller. The cancel button of the main screen does not go through the port: `WorkManagerCancelCollector` calls WorkManager's `cancelUniqueWork` for the unique name of the run.

## Contract Definition

### Interface: `BackupScheduler` (core port)

```
Interface: BackupScheduler   // module: core; no Android scheduler types in any signature

Methods:
  // --- scheduling (surface derived directly from BackupJobs.java public methods) ---
  // Each returns the enqueued job as a ScheduledJob (core value object: unique-work name
  // and a description), or null when nothing was enqueued.
  scheduleIncoming(): ScheduledJob?
      // delayed one-off; delay = Preferences.getIncomingTimeoutSecs();
      // network per isWifiOnly(); REPLACE. (BackupJobs.java:74)
  scheduleRegular(): ScheduledJob?
      // recurring backup; network per isWifiOnly(); EXPONENTIAL 30s→300s backoff;
      // UPDATE on the stable unique name REGULAR; if UPDATE fails (a one-time entry
      // under REGULAR left by an earlier build), it re-registers with
      // CANCEL_AND_REENQUEUE (the periodic REPLACE). (BackupJobs.java:78) A storage or
      // scheduling error inside WorkManager also makes UPDATE fail; the re-registration
      // then replaces a healthy registration (v5, CR-018; Rule 4).
      // interval = getRegularTimeoutSecs(); a positive value below 15 min is raised to
      // WorkManager's 15-min minimum. A non-positive value ("Never" is -1; 0 too)
      // registers nothing, cancels an existing REGULAR and returns no job: the legacy
      // `inSeconds > 0` rule (BackupJobs.java:132). (v4, CR-017; Rule 4a)
  scheduleContentTrigger(): ScheduledJob?
      // recurring content-URI observer over SMS provider (+ call-log when
      // call-log backup is enabled and isCallLogBackupAfterCallEnabled());
      // available on every supported level (minSdk 24). (BackupJobs.java:82)
  scheduleBootup(): ScheduledJob?
      // if !isAutoBackupEnabled() -> cancelAll(); else registers the regular periodic
      // backup exactly as scheduleRegular() does (same REGULAR request, UPDATE, the
      // CANCEL_AND_REENQUEUE fallback, the same "Never" rule), with
      // BOOT_BACKUP_DELAY = 60s as the first-run delay of a new registration. UPDATE
      // keeps an existing registration: its id, and its schedule once it has run. A
      // registration that has not run yet gets its first run at its original enqueue
      // time plus the delay of the latest call (60s from the boot path, none from
      // scheduleRegular()). UPDATE does not cancel a running regular backup. Never
      // enqueues a one-time REGULAR work and starts no separate boot backup.
      // (BackupJobs.java:86-97, :56; v4, CR-017; v5, CR-018; Rule 4)
  scheduleImmediate(): ScheduledJob?
      // immediate one-off, BackupType.BROADCAST_INTENT; NO NETWORK CONSTRAINT
      // (Constraints.NONE); REPLACE. (BackupJobs.java:99, jobConstraints :197)
      // UNCHANGED by the v2 amendment — third-party/automation BACKUP-broadcast
      // semantics preserved byte-for-byte (CNTR-MODERNIZATION-005 feed).
  scheduleManual(backupType: BackupType): ScheduledJob? // NEW (v2; DES-MODERNIZATION-012 / REQ-MODERNIZATION-013)
      // immediate one-off carrying the ENGINE backup type so the manual
      // MainActivity→SmsBackupService dispatch (migrated off startService→AsyncTask
      // onto the scheduler) preserves the MANUAL-vs-SKIP distinction at the worker.
      // Accepts ONLY BackupType.MANUAL or BackupType.SKIP (see Validation Rule 8).
      // NO NETWORK CONSTRAINT (Constraints.NONE, identical to scheduleImmediate);
      // REPLACE; no initial delay; unique-work name = backupType.name()
      // ("MANUAL" / "SKIP"); the type is carried to the worker via the worker TAG
      // (addTag(backupType.name())), which BackupWorker.inferBackupType() reads via
      // BackupType.fromName(tag). SKIP therefore reaches BackupWorker.executeSkip()
      // (BackupWorker.kt:161-162); MANUAL reaches the normal IMAP path. Does NOT
      // replace scheduleImmediate() — BROADCAST_INTENT keeps its own unique name.
  scheduleRestore(config: RestoreSchedulerConfig): ScheduledJob?
      // one-off restore; resumable via durable WorkManager checkpoint (new with
      // WorkManager; the legacy source had no restore scheduler). (DES-005 AC-6)

  // --- cancellation ---
  cancelAll(): Unit
      // cancelRegular() + cancel content-trigger. (BackupJobs.java:103)
      // It also stops a running regular backup. The switch-off of auto backup does not
      // use it (Rule 4b). It does not touch INCOMING. (v5, CR-018)
  cancelRegular(): Unit
      // cancel the periodic backup, waiting or running. (BackupJobs.java:108)
  cancelWaitingAutomatic(): Unit                        // NEW (v5; CR-018, story U-083)
      // cancels the content trigger and every INCOMING and REGULAR entry that is
      // waiting; leaves running entries (Rule 4b). Used when auto backup is switched off.
  cancel(jobKind: BackupType): Unit
      // single-flight cancellation; structured-cancels the running coroutine
      // and clears any scheduled retry. (AC-2/AC-3)

  // --- observability ---
  observe(jobKind: BackupType): SchedulerObservable<SchedulerState>
      // Target: observable job state + progress, backed by WorkManager WorkInfo; replaces
      // the Otto App.post(BackupState) path. (DES-005 §Observability validation)
      // Not met: the implementation is a stub ("Known gap" under Error Handling, v5).
```

**Surface provenance (verified).** Every scheduling method maps directly to a verified public method of `BackupJobs.java`: `scheduleIncoming` (:74), `scheduleRegular` (:78), `scheduleContentTriggerJob` (:82), `scheduleBootup` (:86), `scheduleImmediate` (:99), `cancelAll` (:103), `cancelRegular` (:108). `scheduleRestore`, `scheduleManual` (v2), `cancel(jobKind)`, `cancelWaitingAutomatic` (v5) and `observe` are net-new (AC-6, REQ-MODERNIZATION-013, AC-2/AC-3, Rule 4b, observability). The legacy source had no restore scheduler, so there was no restore backoff or constraint value to preserve.

### Enum: `BackupType` (core)

The job-kind discriminator. Source of truth: the existing `BackupType` enum read via `setTag(backupType.name())` (`BackupJobs.java:190`) and the `isRecurring()` / `Trigger.NOW` branching (`:162-163`). Carried verbatim so unique-work names and recurrence remain byte-stable.

> **Single-enum reconciliation (v2 correction; verified against source `BackupType.java`).** There is exactly **one** `BackupType` enum in the codebase — `com.zegoggles.smssync.service.BackupType` (`app/src/main/java/com/zegoggles/smssync/service/BackupType.java:6-12`, verified this session). It is shared by the scheduler (`WorkManagerScheduler.kt`, which imports `com.zegoggles.smssync.service.BackupType` at `:26`) AND the engine/service layer (`BackupWorker.kt`, `BackupTask`, `SmsBackupService`). v1 of this contract enumerated only the **three values the scheduler discriminator used at the time** (`REGULAR`/`INCOMING`/`BROADCAST_INTENT`); the actual enum has **six** members. There is **no** separate "engine-level backup type" enum — the MANUAL/SKIP distinction the manual-dispatch migration (REQ-MODERNIZATION-013) must preserve is carried by **additional members of this same enum**. v2 enumerates them and adds the `scheduleManual(BackupType)` operation that carries `MANUAL`/`SKIP` to the worker. The recurrence/network model of the original three members is **unchanged**.

```
Enum: BackupType        // com.zegoggles.smssync.service.BackupType (verified BackupType.java:6-12)
Values:
  // --- the three scheduler-discriminator members (v1; unchanged) ---
  REGULAR           // recurring=true  — periodic scheduled backup
  INCOMING          // recurring=false — delayed follow-up after an SMS arrives
  BROADCAST_INTENT  // recurring=false — immediate, user/automation-triggered;
                    //                   NO network constraint (Constraints.NONE)
  // --- the remaining members (always present in source; enumerated in v2) ---
  UNKNOWN           // fromName()/fromIntent() fallback (BackupType.java:10,24,34);
                    //                   inferBackupType() treats it as "no tag matched"
  MANUAL            // user-initiated backup from MainActivity (engine type);
                    //                   isBackground()==false (BackupType.java:38)
  SKIP              // user-initiated "mark-as-backed-up without IMAP"; routes to
                    //                   BackupWorker.executeSkip() (BackupType.java:12;
                    //                   BackupWorker.kt:161-162); isBackground()==false
Derived:
  isRecurring(): Boolean   // REGULAR -> true; all others -> false
                           // (verified BackupType.java:41 — `this == REGULAR`)
  isBackground(): Boolean  // false for MANUAL and SKIP; true for all others
                           // (verified BackupType.java:37-39) — the property that
                           // distinguishes the manual path from the scheduled path.
Notes:
  - The content-trigger job is recurring (setRecurring(true), BackupJobs.java:171)
    and is identified by the stable unique name and tag CONTENT_TRIGGER
    (WorkManagerScheduler.CONTENT_TRIGGER_UNIQUE_NAME; the legacy job's tag was
    CONTENT_TRIGGER_TAG = "contentTrigger", BackupJobs.java:57),
    distinct from the BackupType values above.
  - RESTORE is NOT a BackupType value — restore is a separate one-off via
    scheduleRestore(config); it is excluded from the backup recurrence model.
  - uniqueName per kind: REGULAR / INCOMING / BROADCAST_INTENT / MANUAL / SKIP +
    the CONTENT_TRIGGER unique name (also its tag) + a restore unique name. MANUAL and SKIP get their
    OWN unique-work names (backupType.name()), distinct from BROADCAST_INTENT, so a
    manual run and an automation-broadcast run do not REPLACE each other.
  - The boot path has no unique name of its own: it registers the REGULAR periodic
    work, because it is the regular backup (v4, CR-017). No BOOT unique name is used.
  - The worker resolves the carried type from its tag: BackupWorker.inferBackupType()
    (BackupWorker.kt:430-436) iterates tags and returns BackupType.fromName(tag);
    an unrecognized/absent tag falls back to BROADCAST_INTENT. This is the exact
    mechanism scheduleManual(backupType) relies on — it MUST addTag(backupType.name()).
```

### Unique work names and policies (v4, v5)

| Unique name | Work | Request | Policy | Enqueued by |
|-------------|------|---------|--------|-------------|
| `REGULAR` | `BackupWorker`, tag `REGULAR` | periodic, interval `max(getRegularTimeoutSecs(), 15 min)`; network per `isWifiOnly()`; `EXPONENTIAL` 30s; first-run delay 60s when the boot path makes a new registration or updates one that has not run yet | `UPDATE`; `CANCEL_AND_REENQUEUE` only when `UPDATE` fails | `scheduleRegular()`, `scheduleBootup()`; nothing is registered, and an existing entry is cancelled, when `getRegularTimeoutSecs() <= 0` (Rule 4a) |
| `INCOMING` | `BackupWorker`, tag `INCOMING` | one-off, initial delay `getIncomingTimeoutSecs()`; network per `isWifiOnly()`; `EXPONENTIAL` 30s | `REPLACE` | `scheduleIncoming()`, called by the content-trigger worker |
| `CONTENT_TRIGGER` | `BackupTriggerWorker`, tag `CONTENT_TRIGGER` | periodic, 15 min, content-URI triggers (SMS; call log when enabled); no network constraint; no backoff set | `UPDATE` | `scheduleContentTrigger()` |
| `BROADCAST_INTENT` | `BackupWorker` | one-off, `Constraints.NONE`, `EXPONENTIAL` 30s, no delay | `REPLACE` | `scheduleImmediate()` |
| `MANUAL`, `SKIP` | `BackupWorker`, tag = name | one-off, `Constraints.NONE`, `EXPONENTIAL` 30s, no delay | `REPLACE` | `scheduleManual(type)` |
| restore name | `RestoreWorker` | one-off, `Constraints.NONE`, `EXPONENTIAL` 30s | `REPLACE` | `scheduleRestore(config)` |

**Cancelling (v5, CR-018).** `cancel(jobKind)`, `cancelRegular()` and `cancelAll()` cancel by unique name, which also stops a running run. `cancelWaitingAutomatic()` cancels `CONTENT_TRIGGER` by name and each waiting `INCOMING` and `REGULAR` entry by its id, and leaves a running one (Rule 4b).

No `BOOT` unique name is used.

### Value object: `SchedulerConfig` (core) — constraint + backoff configuration

The Android-free description of *how* a job must be enqueued. The adapter translates this to `androidx.work.Constraints` + `BackoffPolicy`; core never names a WorkManager type. **All values verified against `BackupJobs.java` and carried exactly.**

```
Type: SchedulerConfig   // module: core; immutable value object

Fields:
  networkType: NetworkRequirement        // enum below — per-type, NOT uniform
  requiresCharging: Boolean = false       // VERIFIED never required (jobConstraints
                                           // emits network only, BackupJobs.java:195-201)
  backoff: BackoffConfig?                  // see below; null = none set: the content-trigger
                                           // observer only, which never retries (v4)
  existingPolicy: ExistingPolicy = REPLACE // one-off work; periodic work (REGULAR,
                                           // CONTENT_TRIGGER) uses UPDATE (v4; enum below).
                                           // Legacy: setReplaceCurrent(true) on every job (:188)
  uniqueName: String                       // per BackupType / content-trigger / restore
  initialDelaySecs: Long?                  // null = no delay (Trigger.NOW, :162);
                                           // INCOMING = getIncomingTimeoutSecs();
                                           // boot path: BOOT_BACKUP_DELAY = 60 (:56) as the
                                           // first-run delay of a new REGULAR registration (v4)
                                           // or of one that has not run yet (v5)
  recurring: Boolean                       // BackupType.isRecurring() / content-trigger=true
  contentUriTriggers: List<ContentUriTrigger>?  // content-trigger job only

Enum: NetworkRequirement
  UNMETERED   // adapter -> NetworkType.UNMETERED  ; when isWifiOnly()      (BackupJobs.java:199)
  CONNECTED   // adapter -> NetworkType.CONNECTED  ; when !isWifiOnly()     (BackupJobs.java:199)
  NONE        // adapter -> Constraints.NONE / NOT_REQUIRED ; for backup work:
              //   BROADCAST_INTENT (jobConstraints returns new int[0], BackupJobs.java:197)
              //   and MANUAL/SKIP (Rule 8). The content-trigger observer also has NONE: it
              //   is not backup work; INV-2 applies to the INCOMING backup it enqueues (v4)

Type: BackoffConfig   // ONE strategy — initial + cap, NOT two separate values
  policy: BackoffPolicy = EXPONENTIAL      // RETRY_POLICY_EXPONENTIAL (BackupJobs.java:205)
  initialBackoffSecs: Long = 30            // newRetryStrategy(EXPONENTIAL, 30, 300) initial
  maximumBackoffSecs: Long = 300           // newRetryStrategy(EXPONENTIAL, 30, 300) cap

Enum: BackoffPolicy { EXPONENTIAL }
Enum: ExistingPolicy { REPLACE, UPDATE }   // one-off: REPLACE; periodic: UPDATE (REGULAR,
                                           // CONTENT_TRIGGER); REGULAR falls back to
                                           // CANCEL_AND_REENQUEUE (the periodic REPLACE)
                                           // when UPDATE fails (v4)

Type: ContentUriTrigger
  uri: String                              // SMS provider URI; + call-log URI when
                                           // call-log backup is enabled and
                                           // isCallLogBackupAfterCallEnabled()
  triggerForDescendants: Boolean = true    // FLAG_NOTIFY_FOR_DESCENDANTS equivalent
                                           // (BackupJobs.java:179,181)
```

> **Backoff is ONE strategy, not two values.** `newRetryStrategy(RETRY_POLICY_EXPONENTIAL, 30, 300)` at `BackupJobs.java:205` has the Firebase signature `(policy, initialBackoffSeconds, maximumBackoffSeconds)`. It means **30s initial backoff growing exponentially, capped at 300s** — it is NOT "30s for backup, 300s for restore." The legacy source had no restore scheduler, so there was no restore backoff to preserve; the restore work uses this same strategy and the same cap (unique-name table; INV-3). A consumer or adapter that treats `30` and `300` as two separate strategies violates this contract.

### Value object: `RestoreSchedulerConfig` (core) — for `scheduleRestore`

```
Type: RestoreSchedulerConfig   // module: core
Fields:
  // the restore selection/params already shaped by the preserved RestoreConfig core type;
  // the scheduler only needs the unique-work identity + checkpoint key.
  uniqueName: String                       // restore unique work name
  checkpointKey: String                    // durable cursor key (currentRestoredItem,
                                           // promoted to durable store; RestoreConfig
                                           // already tracks it — RestoreTask.java:100,:119)
Semantics:
  - one-off OneTimeWorkRequest; resumable across process death via WorkManager
    guaranteed re-execution + a durable checkpoint written AFTER each successful
    provider insert and BEFORE advancing the cursor.
  - idempotency is enforced at the write seam by the preserved smsExists/callLogExists
    guards (RestoreTask.java:259,280,288-327) — NOT by this scheduler.
```

### Value object: `SchedulerState` (core) — for `observe`

```
Type: SchedulerState   // module: core; adapter maps from WorkManager WorkInfo.State
Variants (sealed):
  Enqueued
  Running(progress: BackupProgress?)   // progress surfaced via WorkManager setProgress
  Succeeded
  Failed(cause: SchedulerFailure)
  Cancelled
Notes:
  - Maps the WorkInfo lifecycle ENQUEUED -> RUNNING -> SUCCEEDED/FAILED/CANCELLED.
  - Replaces the Otto App.post(BackupState)/@Subscribe path (DES-005 ADR-005-B).
  - The concrete progress payload type is owned by DES-007 (Otto->StateFlow); this
    contract requires only that progress surface through observe(), not through Otto (target).
  - Not met today: observe() is a stub, and the code's type is a flat enum. See "Known
    gap" under Error Handling (v5, CR-018).
```

## The four preserved invariants (contract clauses)

These four invariants are **binding clauses**. The producer (`WorkManagerScheduler`) MUST satisfy all four; the parallel-run `CompositeScheduler` existed to prove it before the binding flip (story U-017) and is gone. Each maps line-for-line to the legacy `BackupJobs.java` source (DES-MODERNIZATION-005 §Integration Design contract-mapping table).

| Invariant | Clause | Verified source | WorkManager realization |
|-----------|--------|-----------------|-------------------------|
| **INV-1 — single-flight (REPLACE enqueue)** | Enqueuing a job kind that is already pending MUST replace it; at most one non-terminal work item per unique name. | `setReplaceCurrent(true)` on **every** job (`BackupJobs.java:188`) | one-off → `ExistingWorkPolicy.REPLACE`; periodic → `enqueueUniquePeriodicWork(name, REPLACE/UPDATE, …)` with a stable unique name per `BackupType`. `REGULAR` and `CONTENT_TRIGGER` use `UPDATE`; `REGULAR` falls back to `CANCEL_AND_REENQUEUE` (the periodic `REPLACE`) only when `UPDATE` fails. One work kind per unique name: the boot path registers the `REGULAR` periodic work and never enqueues a one-off under `REGULAR` (v4, CR-017). |
| **INV-2 — network constraints (per type)** | Network requirement is **per job type**, not uniform: `UNMETERED` when `isWifiOnly()`, `CONNECTED` otherwise, and **NONE** for the immediate `BROADCAST_INTENT` backup. Charging is **never** required. | `ON_UNMETERED_NETWORK`/`ON_ANY_NETWORK` (`:199`); `BROADCAST_INTENT → new int[0]` (`jobConstraints`, `:197`); no charging anywhere (`:195-201`) | `NetworkType.UNMETERED` / `NetworkType.CONNECTED` / `Constraints.NONE` for immediate; `setRequiresCharging` never set. |
| **INV-3 — backoff fidelity** | Retry MUST be **exponential, 30s initial, capped at 300s** — one strategy. The effective retry delay MUST never exceed 300s. A start that resumes work the system stopped, or work whose process died, is not a retry. Its wait is WorkManager's own, at most 5h after the last enqueue. (v5, CR-018) | `newRetryStrategy(RETRY_POLICY_EXPONENTIAL, 30, 300)` (`:205`) | `setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, SECONDS)`; because WorkManager's internal ceiling is `MAX_BACKOFF_MILLIS` (~5h), the **300s cap is re-imposed at the worker, at the point where a run asks for a retry**: when WorkManager would delay that retry by more than 300s, the run returns `Result.failure()` instead of `Result.retry()`. The cap never refuses a start. (v5, CR-018) |
| **INV-4 — content-URI trigger** | An SMS (and, when call-log-after-call is enabled, call-log) content change MUST trigger backup, on every supported level (minSdk 24 and above), via content-URI triggers. The trigger MUST preserve the **two-stage debounce**: the content change enqueues a *delayed* incoming-backup (delay = `getIncomingTimeoutSecs()`), it does NOT back up on the raw change. | `Trigger.contentUriTrigger(observedUris())` over SMS + optional call-log (`:170,177-184`); follow-up `scheduleIncoming()` in `SmsJobService.onStartJob` (`:76`); `FLAG_NOTIFY_FOR_DESCENDANTS` (`:179,181`) | `Constraints.addContentUriTrigger(uri, triggerForDescendants=true)` per observed URI; the triggered worker enqueues the delayed `OneTimeWorkRequest(initialDelay = incomingTimeoutSecs)` as unique work `INCOMING` (REPLACE). The port surface is version-agnostic. The content trigger is the one incoming path (v4); see the note below the table. |

> **INV-4 at the minSdk 24 floor (v3, CR-015).** Every supported level (minSdk 24, REQ-MODERNIZATION-015) has content-URI triggers, so INV-4 is one mechanism with no version split. The earlier clause "on API ≤23 via the broadcast fallback" is retired as obsolete scope, not as a lost capability: no supported level can run it, and this is not a behavioural break (see Breaking change policy). Below API 24 that clause was met at most by the SMS-received receiver, for incoming SMS only, and its API ≤23 assertion was never implemented. **The content trigger is the one incoming path (v4, CR-017).** The SMS-received receiver (`SmsBroadcastReceiver`, a manifest receiver for `SMS_RECEIVED`) is not part of this contract from v4. It has not been delivered the broadcast since 2026-06-02, when U-001 declared it `android:exported="false"`, and `RECEIVE_SMS` is never requested at run time (BUG-023). The product owner decided on 2026-11-21 to remove it (decision appendix, Record 20, ruling 56). INV-4 never depended on it: the content trigger sees incoming and sent messages and, when enabled, call-log changes. The story that removes the receiver deletes the class, its manifest entry and its enable/disable in `App` (done, story U-077). `scheduleIncoming()` stays a port operation; its production caller is the content-trigger worker. `RECEIVE_SMS` (`AndroidManifest.xml:17`) stays: the default-SMS `SMS_DELIVER` receiver (`compat/SmsReceiver`) needs it while the app holds the SMS role during a restore (CR-017, ruling 3); the story that removes the SMS-received receiver removes no permission. Test gate: INV-4's version-boundary assertion is made at the lowest supported level, API 24 (DES-MODERNIZATION-005 §Design Validation). The `SDK_INT < VERSION_CODES.N` branch of `WorkManagerScheduler.scheduleContentTrigger` and the test `inv4_contentTrigger_pre24_returnsNull_fallbackToBroadcast` are removed and retargeted by story S1 of DES-MODERNIZATION-014 (D4, row S-7 and table T). This contract states the target the code reaches with S1.

> **Degenerate execution window (not a flex window).** `Trigger.executionWindow(inSeconds, inSeconds)` (`:162`) has start == end — there is no JobDispatcher flex window to reproduce. The mapping is a single `setInitialDelay(inSeconds)`. Confirmed by `AlarmManagerDriver` reading only `getWindowStart()` (`AlarmManagerDriver.java:134-135`). A consumer expecting flex-window timing semantics is mistaken.

## Versioning

- **Current version:** v7 (amended in place by CR-023, 2026-12-25, and corrected in place by CR-024 on the same day, before any code had reached it). v7 is non-breaking for consumers: it changes no operation, no signature, no `BackupType` value, no `SchedulerState` variant and no invariant, so no consumer migration is required. That the worker closes the mail transport of a cancelled backup, so that a run whose thread waits for the mail server in a read or a TLS handshake gives its turn back (Rule 9), and that a `MailException` in a cancelled backup is part of the cancellation (Error Handling), is new behaviour, gated by its tests, which show the first for a read (Changelog, v7, items 1 and 2). `status` remains `approved`.
- **Previous version:** v6 (amended in place by CR-020, 2026-12-24). v6 is non-breaking for consumers: it changes no operation, no signature, no `BackupType` value, no `SchedulerState` variant and no invariant, so no consumer migration is required. That a backup waits while another one is busy (Rule 9) is new behaviour, gated by its tests (Changelog, v6, item 1). `status` remains `approved`.
- **Version before that:** v5 (amended in place by CR-018, 2026-12-22). v5 is non-breaking for consumers: it adds one operation (`cancelWaitingAutomatic()`) and changes no existing operation, no `BackupType` value and no `SchedulerState` variant, so no consumer migration is required. INV-3's rule and values are unchanged; its clause now says what is not a retry. The rule for switching auto backup off (Rule 4b) is new behaviour, gated by its tests (Changelog, v5, item 2). `status` remains `approved`.
- **Earlier versions:** v4 (amended in place by CR-017, 2026-11-21; v3 amended in place by CR-015, 2026-11-21; v2 amended in place by DES-MODERNIZATION-012 / REQ-MODERNIZATION-013; v1 introduced by MU-005 / DES-MODERNIZATION-005). v4 is non-breaking for consumers: it changes no port signature, no `BackupType` value and no `SchedulerState` variant, so no consumer migration is required. Its boot-path part is a behavioural break of the boot path, gated by tests (Changelog, v4, item 2); no invariant's clause changes. `status` remains `approved`.

### Changelog

- **v7 — 2026-12-25 (CR-023; bug record BUG-049; the product owner's decision PO-S of 2026-12-24, decision appendix Record 84, that BUG-049 is fixed in this sprint before story U-073; the orchestrator's rulings 208 to 211 on the scope concerns of BUG-049's plan and of CR-023 and on its review).** Non-breaking for consumers: no operation, signature, `BackupType` value, `SchedulerState` variant or invariant changes. 1. **A cancelled backup closes its mail transports (Rule 9).** When a run's job is cancelled, the worker closes the run's mail transports (CNTR-MODERNIZATION-007 v4, its Rule 7); a thread that waits for the mail server in a read or a TLS handshake ends, and the turn is free within 5 s. The accepted limit of v6, which named no bound, gives way to ten accepted limits, each stated. At a cancel: a write that is blocked on an encrypted connection (not ended, as before v7), a connect in flight (30 s), a host-name lookup, the adapter's pause after it has created a folder (8 s). At the end of a run: a close that waits. Without a cancel, three ways past the mail transport's time limits: a write that the server does not take, a read under way on an encrypted or a compressed connection, a go-ahead that the server repeats. And: a call outside the mail transport (no bound), and a stop by the system that does not reach a `MANUAL` run in the foreground. Where a limit ends only with the process, the rule names the owner's remedy. The changed behaviour is intended and is gated by the tests of the row "A cancelled backup that waits in a read gives its turn back" in DES-MODERNIZATION-005 §Design Validation. 2. **A `MailException` in a cancelled backup (Error Handling).** Caught in the run's work with its mail transport while the job is cancelled, it ends the run as a cancellation and not as a retry or a failure. Not a break: WorkManager does not apply the `Result` of a stopped run; the worker's own report and its log now agree with "Cancellation is terminal, not failure". A restore keeps the mapping. 3. **A call that the mail transport's time limits end is a failed attempt** (Error Handling, first bullet): a retry under INV-3, whose rule and values are unchanged. 4. **Rule 7** says what a cancel does to a thread that is blocked in a call. 5. Frontmatter: `CR-023` in `change_records`. 6. Bug record BUG-049 brought the code to items 1 to 4; it is done. 7. **Corrected in place by CR-024 (2026-12-25; the orchestrator's rulings 213 to 215, after the first round of the plan gates of BUG-049), before bug record BUG-049 was built; no version step.** The close at a cancel comes after a grace of 2 s in which the run's work may end by itself, so that an upload which is confirmed in that time is recorded and not uploaded again; the 5 s of the bound hold the grace, and the rule says when a cancel can still leave a second copy (Rule 9; Rule 7). Accepted limit (1) has a second case, a read on an encrypted connection whose send buffer is full, which a close does not end; limit (5) no longer says that such a close was not run; limit (6) also names the library's own close of a connection after an I/O error; limit (8) also names the login by XOAUTH2. The limits are ten, as before. What Rule 9 rests on is named anew, with the runs of the plan gates and the kind of TLS socket that each Android level makes. Error Handling says when a close produces the `MailException` of a cancelled run, and that of a run's two transports only the first is created before the work. No operation, signature, `BackupType` value, `SchedulerState` variant or invariant changes; one MUST is narrowed in time ("at once" became "after a grace of 2 s"). Frontmatter: `CR-024` in `change_records`. 8. **Completed at the close of bug record BUG-049 (2026-12-25; CR-023, its addition at the close; the orchestrator's rulings 216, 217, 219 and 220); no version step.** Rule 9 says what the build, its reviews and its check on a device added: the state of limit (6) without a cancel was run in two probes outside the app and is no longer only reasoned; what the check on a device saw, and what it did not, stands where the rule said that nothing had been run on Android; the pass of a backup's first message was measured there and is longer than the grace; an MMS or a call-log entry with the date of the one stored before it is not uploaded again after a cut; the 2 s and the 5 s are of running time; who on the network path can do what in limits (1) and (6); and the bug records that hold what stays open (BUG-056, BUG-057, and BUG-052 for the same date). No operation, signature, `BackupType` value, `SchedulerState` variant, invariant or figure changes.
- **v6 — 2026-12-24 (CR-020; BUG-032, item 2; story U-086; the product owner's decisions PO-N and PO-O of 2026-12-24; decision appendix Records 52, 53 and 77, rulings 157, 162 and 182).** Non-breaking for consumers: no operation, signature, `BackupType` value, `SchedulerState` variant or invariant changes. 1. **One backup at a time (new Rule 9).** A backup that finds another one busy waits in order of arrival and then runs; a restore and `SKIP` neither wait nor are waited for. Additive; the changed behaviour is intended and is gated by the Rule 9 tests in DES-MODERNIZATION-005 §Design Validation. 2. **Auto backup switched off during the wait (Rule 4b).** An automatic run that still waits has not begun: if auto backup is off when its turn comes, it ends without reading messages or connecting. 3. **Stops by the system during the wait count as run attempts** (Error Handling); stated as a limit, the cap of INV-3 is unchanged. 4. **"Immediate" and "no delay"** describe the enqueueing (Rules 3 and 8; the same sentence in CNTR-MODERNIZATION-005). 5. **How a waiting run is reported** (Error Handling, known gap): `RUNNING`, with a progress state for a waiting `MANUAL` run (its state on the screen: CNTR-MODERNIZATION-006). 6. Frontmatter: `CR-020` in `change_records`. 7. Story U-086 brought the code to items 1 to 5; it is done.
- **v5 — 2026-12-22 (CR-018; story U-074, BUG-030, the product owner's decision of 2026-12-22 on waiting backups; decision appendix Records 25 to 28 and 33, rulings 77, 82, 87, 93 and 119).** Non-breaking for consumers: no existing operation, `BackupType` value or `SchedulerState` variant changes. 1. **What a cancelled or stopped run reports (BUG-024, story U-074, done).** New bullets in Error Handling: the state of the worker's job decides; a cancelled run ends as a cancellation and returns no `Result`; a cancel and a system stop end differently. Not a break: the worker's own report now matches "Cancellation is terminal, not failure", and WorkManager's record does not depend on it. 2. **Switching auto backup off (new Rule 4b; story U-083).** Automatic backups that are waiting are cancelled, one that is running finishes, and an automatic run that starts while auto backup is off ends at once. A backup started by another app is not an automatic backup for this rule. New operation `cancelWaitingAutomatic()`; net operation count, `observe` not counted: **ten → eleven**. Additive, as `scheduleManual` was in v2; the changed behaviour is intended and is gated by the Rule 4b tests in DES-MODERNIZATION-005 §Design Validation. Rule 7 says which operations stop a running run. 3. **The retry cap (BUG-030, story U-081).** INV-3's rule and values are unchanged. The cap is applied where a run asks for a retry and never refuses a start; a start after a stop or a process death is not a retry. Not a break (Breaking change policy, "the worker-side 300s cap mechanism"). 4. **Two sentences get their condition (contract verification of story U-076).** `UPDATE` keeps the schedule of a registration that has run and moves the first run of one that has not; the `CANCEL_AND_REENQUEUE` fallback can, after an error inside WorkManager, replace a healthy registration (`scheduleRegular()`, `scheduleBootup()`, Rule 4). 5. **Known gap recorded:** `observe()` is a stub. 6. **Statements that were false for other reasons (CR-017, concern 7):** the "Draft" words, the debug-only implementations, the return types (`ScheduledJob?` and `SchedulerObservable`, as the port has had them since it was introduced; no code signature changes), the caller notes, the v2 implementation note, the restore backoff. 7. The product owner answered PO-1 and PO-2 (v4, item 2) on 2026-12-22 as v4 states them: a restart only resumes the schedule, and under "Never" it starts nothing (Record 26). 8. Frontmatter: `CR-018` in `change_records`. 9. Story U-081 brought the code to item 3 and story U-083 to item 2; both are done.
- **v4 — 2026-11-21 (CR-017; BUG-026, BUG-027, BUG-023; product owner's decision of 2026-11-21, decision appendix Record 20, rulings 55 and 56).** Non-breaking for consumers: no port signature, `BackupType` value or `SchedulerState` variant changes. 1. **"Never" schedules nothing (BUG-026).** A non-positive regular interval registers no regular backup and cancels an existing one; a positive interval below 15 minutes is raised to WorkManager's minimum (new Rule 4a; `scheduleRegular()` text). This states the legacy rule (`BackupJobs.java:132`) the contract always claimed to translate; not a break. 2. **The boot path keeps the regular backup (BUG-027).** `scheduleBootup()` registers the regular periodic backup through the same request and policy as `scheduleRegular()` (`REGULAR`, `UPDATE`, `CANCEL_AND_REENQUEUE` only when `UPDATE` fails), with the 60s boot delay as the first-run delay of a new registration. It no longer enqueues a one-time `REGULAR` backup with `REPLACE`, which deleted the periodic work at every restart. Rule 4 and the INV-1 realization say so. Ruled a behavioural break of the boot path (its policy changes from one-off `REPLACE` to periodic `UPDATE`; with a registered regular backup, a restart no longer starts an extra backup a minute later); INV-1's clause is unchanged; gated by the boot tests in DES-MODERNIZATION-005 §Design Validation. The product owner's questions PO-1 (a backup after a restart when the schedule is "Never") and PO-2 (a backup about a minute after every restart) are open; v4 states the answer "no" to both, which the fix uses until the owner decides (Record 20). 3. **Content-trigger example corrected (U-069; BUG-023, Suggested Approach §2).** The registration carries no network constraint and no backoff, and uses `UPDATE`; INV-2 and INV-3 apply to the `INCOMING` backup it enqueues (Rule 2, one scoping sentence). The `NetworkRequirement.NONE` and `ExistingPolicy` notes and the `backoff` field follow. The code has this shape (`WorkManagerScheduler.kt:218-250`); not a break. 4. **The SMS-received receiver is no longer part of the contract (BUG-023; ruling 56).** INV-4 is met by the content trigger alone; the receiver has not been delivered `SMS_RECEIVED` since U-001; it is removed by its own story. Not a break: nothing observable changes, and no consumer signature changes. 5. **Unique work names and policies** are stated in one table. 6. Frontmatter: `CR-017` in `change_records`. 7. The code reaches items 1 and 2 with the story that fixes BUG-026 and BUG-027, and item 4 with the story that removes the receiver; both are done (stories U-076 and U-077).
- **v3 — 2026-11-21 (CR-015; REQ-MODERNIZATION-015 / CR-011; DES-MODERNIZATION-014 story S1).** Non-breaking amendment: the minSdk 24 floor retires the pre-API-24 clauses. 1. **INV-4 is one mechanism on every supported level.** Removed "on API ≤23 via the broadcast fallback" from the INV-4 clause and realization, and "(+ pre-24 fallback)" from its title. Kept: an SMS (and, when enabled, call-log) content change MUST trigger backup via content-URI triggers, with the two-stage debounce. 2. **Ruling: not a behavioural break.** No supported level can run the removed branch, which only returned `null`; the SMS-received broadcast path is unchanged; the debounce is intact. 3. Removed the API 24+ / pre-24 wording from `scheduleContentTrigger()`, `contentUriTriggers`, the producer row and the content-trigger example; added a note stating what the broadcast path covers (incoming SMS only). 4. **Test gate retargeted, not dropped:** the INV-4 version-boundary assertion moves to the lowest supported level, API 24. The API ≤23 assertion that DES-MODERNIZATION-005 required was never implemented (the only test asserted a `null` return). 5. No change to any port signature, `BackupType` value, `SchedulerState` variant, other invariant or Validation Rule. 6. Frontmatter: `CR-015` in `change_records`, `REQ-MODERNIZATION-015` in `related_requirements`, `DES-MODERNIZATION-014` in `related_design_docs`. 7. The branch and its test are deleted and retargeted by story S1 of DES-MODERNIZATION-014 (D4); this entry states the target.
- **v2 — 2026-06-04 (DES-MODERNIZATION-012 / REQ-MODERNIZATION-013).** Additive amendment for the manual backup/restore dispatch migration off `startService(...)`→`AsyncTask` onto the scheduler.
  1. **Added port operation `scheduleManual(backupType: BackupType): Unit`** — an immediate one-off that carries the engine `BackupType` (`MANUAL` or `SKIP`) to the worker via the work tag (`addTag(backupType.name())`), so `BackupWorker.inferBackupType()` resolves it and `SKIP` reaches `executeSkip()`. Constraint-identical to `scheduleImmediate` (`Constraints.NONE`, REPLACE, EXPONENTIAL/30s, no delay) but with its own unique-work name (`backupType.name()`), so a manual run and a `BROADCAST_INTENT` automation run do not REPLACE each other. `scheduleImmediate()` is **unchanged** — existing callers and the `BROADCAST_INTENT` automation path are not broken. Net operation count: **nine → ten**.
  2. **Single-enum reconciliation.** Corrected the `BackupType` enum documentation: there is exactly **one** `BackupType` enum (`com.zegoggles.smssync.service.BackupType`, verified `BackupType.java:6-12`) shared by the scheduler and the engine; v1 documented only the three discriminator members (`REGULAR`/`INCOMING`/`BROADCAST_INTENT`). v2 enumerates the full member set (`+ UNKNOWN, MANUAL, SKIP`) and the `isBackground()` derived property. There is **no** separate engine-level backup-type enum; `MANUAL`/`SKIP` are members of this same enum.
  3. **Added Validation Rule 8** governing `scheduleManual` (type-carrying, accepts only `MANUAL`/`SKIP`, constraint-identical to `scheduleImmediate`, must not collapse onto `BROADCAST_INTENT`).
  4. **Added an Example Payload** for `scheduleManual(SKIP)`/`scheduleManual(MANUAL)`.
  5. **Frontmatter:** added `REQ-MODERNIZATION-013` to `related_requirements` and `DES-MODERNIZATION-012` to `related_design_docs`.
- **v1 — introduced by MU-005 / DES-MODERNIZATION-005.** Initial `BackupScheduler` port (nine operations, four invariants).

### Breaking change policy

- **Breaking change policy.** Breaking for **consumers** = any change to a method signature, the `BackupType` enum values, or the `SchedulerState` variant set. Breaking for the **behavioral contract** = any change to the four invariants (different `ExistingPolicy`, a network constraint on `BROADCAST_INTENT`, a backoff value other than `EXPONENTIAL`/30s/300s, or losing the content-trigger or its debounce on any supported level). Behavioral breaks are the higher-severity class: they can silently change scheduling semantics without a compile error and MUST be gated by the INV-1..4 tests (DES-005 §Design Validation); where an invariant's realization depends on the API level, it is asserted at the lowest supported level. From v3 the pre-24 fallback is not on this list: the minSdk 24 floor (REQ-MODERNIZATION-015) retired the pre-24 levels, so removing the branch that served them loses no behaviour on any supported level (CR-015).
- **Backward compatibility (non-breaking).** Swapping the bound implementation behind the port is non-breaking by construction — the port surface is identical, so it needs **no** call-site change (the cutover of story U-017 was such a swap; `WorkManagerScheduler` is the only implementation since). Adding an operation is additive (`scheduleManual` in v2, `cancelWaitingAutomatic` in v5). Adapter-internal changes (the worker-side 300s cap mechanism; an API-level branch inside the adapter, such as the `SDK_INT >= 24` branch of the content trigger that story S1 of DES-MODERNIZATION-014 removes, provided every supported level still meets INV-1..4) are non-breaking. Adding a new `observe`-only state variant is a breaking change for exhaustive consumers and must be versioned.

## Validation Rules

Both sides MUST honor:

1. **No Android scheduler type crosses the port.** No `com.firebase.*`, `androidx.work.*`, `Constraints`, `WorkRequest`, `BackoffPolicy`, or `Context`-as-scheduler in any port signature. `Constraints`/`WorkRequest`/`BackoffPolicy` construction is adapter-only (DES-005 §System Architecture).
2. **The four invariants (INV-1..INV-4) hold** for every enqueue path — asserted by the harness in DES-005 §Design Validation (`WorkManagerTestInitHelper`, `getWorkInfosForUniqueWork`, `WorkSpec.constraints`/`backoffPolicy`/`backoffDelayDuration`/`contentUriTriggers`). INV-2 and INV-3 govern backup work: the content-trigger observer, which does no network I/O and never retries, carries no network constraint and no backoff of its own, and the `INCOMING` backup it enqueues through `scheduleIncoming()` carries both (v4, CR-017).
3. **`scheduleImmediate` is unconstrained.** It MUST enqueue with `Constraints.NONE` (no network), `BackupType.BROADCAST_INTENT`, REPLACE, no delay. "Immediate" and "no delay" describe the enqueueing; the run itself may have to wait for its turn (Rule 9; v6, CR-020). Any network constraint here is a contract violation (INV-2).
4. **`scheduleBootup` honors `isAutoBackupEnabled()` and keeps the regular backup.** If auto-backup is off, it MUST `cancelAll()` (not schedule). Else it MUST register the regular periodic backup through the same request and policy as `scheduleRegular()` (`REGULAR`, `UPDATE`, `CANCEL_AND_REENQUEUE` only when `UPDATE` fails), with the 60s boot delay as the first-run delay of a new registration. It MUST NOT enqueue a one-time work under `REGULAR` and starts no separate boot backup. With a positive regular interval it MUST NOT cancel or reset a registered or running regular backup, except through the `CANCEL_AND_REENQUEUE` fallback after a failed `UPDATE`. That fallback replaces whatever is under `REGULAR`: normally the one-off an earlier build left there; after a storage or scheduling error inside WorkManager, the periodic registration, whose period then starts again. Moving the first run of a registration that has not run yet (`scheduleBootup()` block) is not a reset. (v5, CR-018) With a non-positive regular interval ("Never") it registers nothing and cancels an existing `REGULAR` work, including a periodic one that an earlier build registered under "Never"; there Rule 4a governs. The encryption-degraded check comes first and changes nothing (U-054). (v4, CR-017)
4a. **A non-positive regular interval means "Never".** `scheduleRegular()` (and the boot path) MUST register no regular backup when `getRegularTimeoutSecs() <= 0`, MUST cancel an existing `REGULAR` work, and returns no job. A positive interval below 15 minutes is raised to WorkManager's 15-minute minimum; every other positive value is used as given. The encryption-degraded check comes first and changes nothing (U-054). Known limit: when an `UPDATE` has failed, the gates are read again before the `CANCEL_AND_REENQUEUE` fallback. If the schedule is set to "Never" between that reading and the fallback's enqueue, the regular backup is registered at the old interval; the next restart, app update or settings event cancels it (BUG-043). (v4, CR-017; the legacy rule, `BackupJobs.java:132`. Numbered 4a so that Rules 5 to 8 keep their numbers.)
4b. **Switching auto backup off cancels what is waiting and leaves what is running.** When auto backup is switched off, every automatic backup (`INCOMING`, `REGULAR`) that is waiting (`ENQUEUED` or `BLOCKED`, a wait after a retry or after a stop by the system included) MUST be cancelled, and the content trigger MUST be cancelled; an automatic backup that is running MUST NOT be stopped by the switch. An `INCOMING` or `REGULAR` run that starts while auto backup is off MUST end at once with `Result.success()`, without reading messages or connecting. An `INCOMING` or `REGULAR` run that waits for its turn (Rule 9) has not begun, although WorkManager reports it as `RUNNING` and `cancelWaitingAutomatic()` leaves it alone: it counts as one that starts when its turn comes. If auto backup is off then, it MUST end with `Result.success()`, without reading messages or connecting (v6, CR-020; ruling 182). `BROADCAST_INTENT`, `MANUAL`, `SKIP` and restore work are not affected. A backup started by another app's broadcast is not an automatic backup for this rule: it is neither cancelled nor refused (CNTR-MODERNIZATION-005; ruling 119). `BackupType.isBackground()` is also true for `BROADCAST_INTENT`, so it is not the test for this rule. "Switched off" means that `App` handles the settings event (`SyncEvent.AutoBackupSettingsChanged`) while `isAutoBackupEnabled()` is false, whatever emitted the event: a settings screen after the user changed a setting there, or `PackageReplacedReceiver` after an app update. The operation is then `cancelWaitingAutomatic()`. Starting the process or opening the main screen does not emit the event. Known limits: (1) A backup that starts between the reading of its state and its cancellation is stopped; WorkManager offers no atomic form. (2) A regular backup that was running at the switch stays registered when it ends; each later start ends at once, until the next settings event or app update cancels it. The same holds for an entry that is enqueued just after the switch by a call that had still read "on". (3) Disconnecting the account stores "off" without the settings event, so the registrations stay until the event is next handled, and each start ends at once (BUG-033). (v5, CR-018; the product owner's decision of 2026-12-22, decision appendix, Record 26. The legacy code had no such rule. Numbered 4b so that Rules 5 to 8 keep their numbers.)
5. **Content-trigger debounce preserved.** The content-URI-triggered worker MUST NOT back up on the raw content change; it MUST enqueue the delayed incoming-backup (delay = `getIncomingTimeoutSecs()`). (INV-4, two-stage.)
6. **Restore is resumable and idempotent.** `scheduleRestore` MUST persist the checkpoint after each successful insert and before cursor advance; the preserved `smsExists`/`callLogExists` write-seam guards enforce no-duplicate-rows across the crash window. Both are required — the window is non-zero (DES-005 §Durable restore checkpoint).
7. **`cancel` is structured.** It MUST cooperatively cancel the running coroutine (unwinding at the next suspension point) and clear any scheduled retry — not merely poll an `isCancelled()` flag. The same holds for `cancelRegular()` and `cancelAll()`. A thread that is blocked in a call reaches no suspension point. The worker therefore closes a backup's mail transports when the run's job is cancelled, whatever cancelled it, after a grace of 2 s in which the run's work may end by itself: a call that then still waits for the mail server in a read or a TLS handshake ends, and the run unwinds. A write that is blocked on an encrypted connection does not end, nor does a call outside the mail transport: such a run unwinds only when its call returns. A read on an encrypted connection whose send buffer is full does not end either; it ends by its own time limit of 120 s (Rule 9, "Giving the turn back" and its accepted limits; v7, CR-023 and CR-024). A restore's transport is not closed at a cancel (CNTR-MODERNIZATION-007, its Rule 7): a cancelled restore unwinds when its call returns. `cancelWaitingAutomatic()` is the exception on purpose: it never stops a run it has read as running (Rule 4b; v5, CR-018).
8. **`scheduleManual` carries the engine type and is otherwise constraint-identical to `scheduleImmediate`.** (v2; DES-MODERNIZATION-012 / REQ-MODERNIZATION-013.) It MUST enqueue a `BackupWorker` with `Constraints.NONE` (no network — identical to `scheduleImmediate`, INV-2), `ExistingWorkPolicy.REPLACE` (INV-1), `EXPONENTIAL`/30s backoff (INV-3), **no** initial delay, a unique-work name of `backupType.name()`, and **`addTag(backupType.name())`** so `BackupWorker.inferBackupType()` (`BackupWorker.kt:430-436`, reads `BackupType.fromName(tag)`) resolves the carried type — `SKIP` then reaches `BackupWorker.executeSkip()` (`BackupWorker.kt:161-162`) and `MANUAL` reaches the normal IMAP path. "Immediate" and "no initial delay" describe the enqueueing; a `MANUAL` run may have to wait for its turn, a `SKIP` run does not (Rule 9; v6, CR-020). It MUST accept **only** `BackupType.MANUAL` or `BackupType.SKIP`; passing `REGULAR`/`INCOMING`/`BROADCAST_INTENT`/`UNKNOWN` is a contract violation (those have their own dedicated operations or are not a manual trigger). `scheduleManual` MUST NOT change, replace, or remove `scheduleImmediate()` — `BROADCAST_INTENT` keeps its own unique-work name and its byte-for-byte automation semantics (Rule 3 is untouched). Collapsing MANUAL/SKIP onto `scheduleImmediate()`'s `BROADCAST_INTENT` (losing the SKIP early-return and the manual notification/foreground semantics) is the prohibited behavior this amendment exists to prevent (DES-MODERNIZATION-012 §Integration Design; EPIC-MODERNIZATION-005 SC-10).
9. **One backup at a time.** (v6, CR-020; rulings 157, 162 and 182. The legacy service dropped a backup that was requested while another backup or a restore was running; this rule makes a backup wait instead, and only for another backup.) At most one backup run of the types `INCOMING`, `REGULAR`, `BROADCAST_INTENT` and `MANUAL` reads, chooses and uploads at a time in the process. A run that finds another one busy MUST wait, in order of arrival, and then run (an automatic run that starts, or whose turn comes, while auto backup is off: Rule 4b); it MUST NOT fail, ask for a retry or end because another one is busy. The wait MUST be cancellable (Rule 7). A run that is cancelled or stopped after its turn has come counts as busy until it has returned. **Giving the turn back (v7, CR-023 and CR-024; bug record BUG-049; rulings 208 to 211 and 213 to 215).** When the job of such a run is cancelled (by "Stop" on the screen, by a `REPLACE`, by `cancel(jobKind)`, `cancelRegular()` or `cancelAll()`, or by a stop of the system that reaches the run), the worker MUST close every mail transport on which the run has called an operation, after a grace of 2 s in which the run's work may end by itself (CNTR-MODERNIZATION-007 v4, its Rule 7; the grace and the close run on a thread of their own, because both wait and the thread that cancels must not). If the work ends within the grace, nothing is cut: a call in flight returns as it would have without the cancel, an upload that the server confirms in that time is recorded, the run stops at its next check for a cancellation and ends as one, and its transports are closed once, at the end (limit (5)). If the work has not ended after the grace, its transports are closed under it: a thread of the run that waits in a read or in a TLS handshake on a mail connection, or in a write on an unencrypted one, then gets an error; the run ends as a cancellation (Error Handling), and its turn is free within 5 s of the cancel. The 5 s hold the grace; the rest is the close and the unwinding of the run, which took milliseconds in every probe in which the close did not wait, and room for a loaded phone. The 2 s and the 5 s are counted on a clock that does not advance while the phone sleeps, and a process that the system has frozen does nothing until it runs again: after a stop by the system, which leaves no wake lock, the close can come later than 2 s and the turn be free later than 5 s by the clock on the wall (general knowledge of the platform and a reading of the clocks used; run by nobody). A connect, a lookup or a pause of limits (2) to (4) can still begin inside the grace, so counted from the cancel their times can be up to 2 s longer. The exception is a read on an encrypted connection whose send buffer is full: limit (1), case (b). Why a grace: a cancel finds a run wherever it stands, and a run that uploads many messages spends most of its time in uploads. "Stop" on the screen, a new start of the same kind and a stop by the system of a long automatic run are such cancels; so is the content trigger when it fires again while an `INCOMING` backup still runs (the trigger is a periodic request of 15 minutes), because the `INCOMING` backup that it enqueues replaces the running one (INV-1). A cancel during an upload is therefore an ordinary event, though not a frequent one; and an upload that a close cuts before the server's confirmation has been read may be stored on the server all the same, while nothing is recorded for it and a later backup uploads it again (CNTR-MODERNIZATION-007, its Rule 6). One kind of entry is not uploaded again: an MMS or a call-log entry whose upload is cut and which has the date of the entry of its kind that was stored just before it, because the queries for these two kinds ask for a later date than the stored one. If the cut fell before the server had the whole entry, it is in neither place and stays so. In practice these are two MMS of the same second; the date of a call-log entry is in milliseconds. This is the known gap "the same date" of that Rule 6 (read in the query builder; BUG-052); a close after the grace is a new way into it, since before v7 a cancel never made an upload in flight fail. An SMS is taken again by the look-back record, with the exception that Rule 6 names (two that are the same in date, address and text). When a cancel still leaves a second copy: the 2 s count from the cancel (for the transport of a second pass that begins after the cancel: from the beginning of that pass), and what must end in them is the rest of the pass of the run's loop that is in flight: the reading and the conversion of the message, the opening of its folder (for the first message of a run two logins and a `SELECT`), the upload, and its confirmation. Between the check for a cancellation at the head of the loop and the upload there is no further check. A second copy can arise when that rest lasts longer than 2 s and the close then falls between the last byte of the upload and the return of its call: before the confirmation is read or, where the server names no id for the new message, in the search for that id which follows the confirmation. That needs no slow server: a large message on a slow uplink can do it, and so can the first message of a run; a server that is slow to confirm does it too. Reasoned from the code, and seen in a probe outside the app: the worker's helper, run around the mail library, cut at 2.0 s an upload that the server confirmed 2.1 s after the cancel, and the server had the text (CNTR-MODERNIZATION-007, its Rule 7, "What was shown", (b)). No test of the app and no run on a device has produced such a cut, and nobody has seen a second copy in a mail account. Measured in the check on a device of bug record BUG-049 (a virtual device at API level 36 on the desktop's network, the owner's mail server): the pass of a backup's first message lasted 2.1 to 3.0 s in ten backups, longer than the grace, so that a cancel early in that pass outlasts the grace there; the passes of later messages lasted 0.4 to 1.0 s. A phone on a mobile network was not measured. The same close cuts an upload that is still under way when the grace runs out: an automatic run whose upload needs longer than the time the system gives it is cut at each stop and begins the same message again at each start (reasoned; run by nobody). A check for a cancellation right before the upload would spare the first message; it is not built (BUG-057). What this rests on, in four kinds (in full: CNTR-MODERNIZATION-007, its Rule 7, "What was shown"). Tests of the app, on an unencrypted connection to the loopback address: a run that is cancelled while it waits in a read for a reply that never comes ends as a cancellation, and its turn is free within the 5 s; a run that is cancelled during an upload which the server confirms half a second later records the message once, and nothing is closed under its work. Nothing is tried near the 2 s. Probes outside the app, on a desktop Java runtime: a read and a handshake ended within milliseconds of the close on a connection that was encrypted from the start (not on one encrypted after STARTTLS), with that runtime's TLS and with the engine kind of socket of Conscrypt's desktop build, and a write on an unencrypted connection likewise; through the mail library, with both, a thread that waited for a reply was released within 0.3 to 3.5 ms and one that was opening a connection within 36.2 ms. Read in the platform's class files and sources: Android makes the engine kind of socket by default from API 33 (Android 13) on; API 24 (Android 7) has only the other kind, over the file descriptor, which is also the default at API 26, 28 and 29 (Android 8, 9 and 10); API 25, 27 and 30 to 32 were not read. The other kind closes in another order and was run nowhere. On Android one check was run, at the close of bug record BUG-049, on a virtual device at API level 36 over the owner's encrypted connection (in full: CNTR-MODERNIZATION-007, its Rule 7, "What was shown", (d)). Backups with the fixed build ended in "Done". A manual backup that was stopped once after its third message had been recorded, and three times in or before its first message, ended as a cancellation within two seconds of the tap, and the next backup was served; no call was cut in any of them, because what was in flight ended inside the grace. So the grace was seen there for a run that ends in time. That a close ends a read on Android's TLS has still not been run on Android, and nothing of the accepted limits has. **Accepted limits (rulings 208 to 211, 213 and 215; they take the place of the limit of v6, which said only that later backups wait while a call is blocked and named no bound; the limits (1) to (8) stand, with the same numbers, as the known gaps of CNTR-MODERNIZATION-007's Rule 7).** In these cases the turn stays taken for longer, and later backups wait meanwhile; they are delayed, not lost (what a cut upload can lose is said above: an MMS or a call-log entry of the same date). Bug record BUG-056 gathers the limits (1) to (8) and says for each what would end it. At a cancel: (1) An encrypted connection, which is the app's default, whose close cannot write its closing alert. The close of an encrypted connection writes that alert before it closes the socket; while the alert cannot be written, the close waits and ends nothing on that connection. Case (a): a thread of the run is blocked in a write on the connection. The close does not end the write, and the thread that closes stays blocked in the close as well. The turn stays taken until the write ends by itself: after a plain network fault when the operating system gives the connection up; with a peer that keeps the connection alive without reading, not before the process ends. Somebody on the network path who can only delay or drop genuine segments is a network fault in this sense; one who can also forge acknowledgements is such a peer, as the mail server is (reasoned in the security review of bug record BUG-049 from general knowledge of TCP; run by nobody). For this case a cancel frees nothing, as before v7. Case (b): no thread writes, but the connection's send buffer is full, for instance with the end of an upload that the network has not taken, while the run's thread already waits in a read for the server's reply. The close does not end that read either. The read ends by its own limit of 120 s. What follows depends on the kind of socket. With the engine kind, as far as it was run, the run's own close of the connection returns, the run ends as a cancellation and the turn is free then, not within the 5 s; the thread that closes stays in the close, with the connection's socket, until the operating system gives the connection up: the turn has been given back and that thread remains, one thread and one socket for each such cancel, and nothing in the app bounds their number. With a TLS whose second close waits behind the first, the run's thread stays in its own close of the connection and the turn stays taken, as in case (a). Which of the two the other kind of Android's sockets does, the one over the file descriptor, is not known. Case (b) is narrow by chance: it needs a message whose end fills the send buffer just when the network stops taking data. A mail server can aim for it, because it decides how many bytes it takes; and nothing counts or logs the threads that stay (reasoned in the security review of bug record BUG-049; run by nobody). Without a cancel the same state is that of limit (6), as it was before v7, when nothing closed at a cancel. (Both cases were seen in probes outside the app, through the mail library on desktop TLS, and neither on Android. In case (b) the read ended by its time-out with both implementations. With Conscrypt's engine socket the run's thread ended 117.5 s after the close began, and its own close of the connection returned within a millisecond; with the desktop Java runtime's TLS the run's thread then waited in its own close of the connection, behind the first close, and had not ended 131 s after the close began. The file-descriptor kind was run nowhere.) (2) A TCP connect in flight is not interrupted. It ends within the 30 s that the mail transport allows for connecting, and the turn is free then. (3) A host-name lookup before the connect is not interrupted either and has no limit of the app's: the resolver's own time, and then up to the 30 s. (4) A thread in the adapter's pause between two tries to open a folder it has just created: up to 8 s. At the end of a run: (5) The worker also closes the run's transports when its work has ended, on the run's own thread and before the turn is given back. A close that waits there keeps the turn, and no cancel ends it. A transport closes its connections one after the other, so at a cancel too a close that waits holds back the closes behind it. (In the probes an idle encrypted connection closed within a millisecond. A close whose closing alert cannot be written waits, as limit (1) says; a second close of such a connection, by the run's own thread, waited behind it with the desktop Java runtime's TLS and returned within a millisecond with Conscrypt's engine socket. Nothing on Android.) Without a cancel a run keeps its turn while it works. If it waits for the mail server, only the mail transport's time limits end its call (CNTR-MODERNIZATION-007, its Rule 7): 30 s for the TCP connect, 120 s of silence in a read from the socket, and 300 s after which no read of the server's answer begins. They do not end: (6) a write that the server does not take, which has no time limit (the library's own close of an encrypted connection after an I/O error is such a write too, because it writes the closing alert first: when a read has ended by its time limit behind a full send buffer and no close by the worker came first, that close waits on the run's own thread, and the run keeps its turn until the peer drops the connection or the operating system gives it up, whatever is cancelled later. Seen in two probes outside the app, the planner's and the plan gates', through the mail library on the loopback address, with both desktop TLS implementations and a read time-out of 4 s or 5 s in place of the 120 s: after the time-out the run's thread stood in the library's own close of the connection; a later close by the app ended nothing, and with the desktop Java runtime's TLS it did not return either; the thread returned when the server dropped the connection. The same on the code as it was before v7. Not run on Android); (7) a read under way on an encrypted or a compressed connection, which lasts until a whole TLS record has arrived (for the first read: until the handshake has ended) or, on a compressed connection, until the stream can give out data, however slowly; (8) an upload whose go-ahead the server repeats, and a login by XOAUTH2 whose continuation request the server repeats (the library answers each with an empty line, and what it sends starts the 300 s anew; read, not run). A cancel ends (7) and (8), unless the connection's send buffer is full (limit (1), case (b)), and (6) on an unencrypted connection only; otherwise such a run keeps the turn until the operating system gives the connection up or the process ends (which of the two: as in limit (1), case (a)). Outside the mail transport: (9) A call of the token refresh, the calendar, the contacts or the phone's message providers. A cancel closes nothing there and the app sets no limit: the turn stays taken until the call returns or the process ends. (10) A stop by the system does not reach a `MANUAL` run in the foreground: WorkManager ignores it (read in 2.9.1). Such a run is cancelled only by "Stop" on the screen or by a `REPLACE`. Every other run is an ordinary job; a stop by the system, when it comes, cancels it and so closes its transports. **The owner's remedy:** where a limit ends only with the process, it is to end the app (force stop) and to back up again. Nothing in the app does it, and an automatic backup that waits tells nobody. A restore neither waits nor is waited for; `SKIP` likewise.

## Error Handling

- **Worker failure → retry under INV-3.** A failed `doWork()` returns `Result.retry()`; WorkManager re-enqueues under the EXPONENTIAL/30s policy, and a run whose retry would be delayed by more than 300s returns `Result.failure()` instead (INV-3). Non-retryable failures return `Result.failure()` and surface as `SchedulerState.Failed(cause)` (target; see "Known gap" below). For periodic work WorkManager does not record `FAILED`; the work waits for its next period. A `MailException` that the mail transport throws because one of its time limits has ended a call (CNTR-MODERNIZATION-007 v4, its Rule 7) is a mail failure like any other, in a backup and in a restore: the run asks for a retry at attempts 0 to 3 and returns `Result.failure()` from attempt 4 on (INV-3); in a backup's second pass after a refused login it fails at once, as every mail failure there does. A restore's import of a message body does not throw at a limit, and the restore is then not tried again (CNTR-MODERNIZATION-007, its Rule 7). Between two attempts the turn of Rule 9 is free. The 300 s that the transport allows for the server's answer are not the 300s cap of INV-3; the two figures only happen to be equal (v7, CR-023).
- **No silent swallowing across the port (target; not met today, see "Known gap" below).** Failures surface to consumers via `observe(jobKind)` emitting `SchedulerState.Failed`, replacing the Otto error-event path. The `SchedulerFailure` cause carries the app-owned reason (consistent with the preserved `LocalizableException` hierarchy in MU-000); no `com.fsck.k9.*` or raw provider exception type crosses this port (those are translated at the MailTransport ACL, MU-008 / a separate boundary).
- **Process death is not an error.** A non-terminal `OneTimeWorkRequest`/`PeriodicWorkRequest` is re-executed by WorkManager after process death/reboot; restore resumes from the durable checkpoint. No restart machinery in the worker.
- **Cancellation is terminal, not failure.** A structured-cancelled job emits `SchedulerState.Cancelled`, distinct from `Failed`.
- **What the worker does when its job is cancelled (v5, CR-018; story U-074).** The state of the job running the worker decides, not the type of the exception. When an exception reaches one of the worker's broad catches (`Exception`; in a restore also `IllegalStateException`) while that job is cancelled, the run ends by throwing a `CancellationException` and returns no `Result`; an exception that is not a cancellation is logged once as a warning first. An exception that is caught by its own type before that keeps its mapping (`RequiresLoginException`; a refused XOAUTH2 login, `XOAuth2FailedException`, although it is a `MailException` by type, and a failed token refresh; in a backup also `SecurityException`; in a restore every `MailException`), with one exception in a backup (v7, CR-023; bug record BUG-049; rulings 208, 209 and 211): a `MailException` that reaches the catch of `MailException` in the run's work with its mail transport (the fetch, the conversion and the upload; the second pass after a refused login included) while the run's job is cancelled ends the run as a cancellation too, after one warning that names it. Closing the transport at the cancel (Rule 9) produces such an exception when the run's work has not ended within the grace; the run is then neither a mail failure nor a retry, and it does not meet the cap of INV-3. If the work ends within the grace, nothing is closed under it and no such exception arises: the run ends at its next check for a cancellation. A `MailException` that is thrown in a backup before that work (no backup type is enabled, or the run's first transport cannot be created) keeps its mapping. In the second pass every `MailException` reaches that catch, also one that is thrown because the second transport cannot be created or because the server refuses the XOAUTH2 login a second time: in a cancelled run each ends as a cancellation. A run that meets no further cancellation check may finish normally; WorkManager does not apply the `Result` of a stopped run. A `CancellationException` thrown while the job is active is a failure. (Read in WorkManager 2.9.1 and 2.12.0.)
- **A cancel and a system stop end differently (v5, CR-018).** For a cancel or a `REPLACE`, WorkManager sets the work to `CANCELLED` before it stops the run; a `REPLACE` then deletes that record, so an observer of the unique name sees only the new work. A stop by the system (constraints lost, quota, time limit) is not terminal: the work returns to `ENQUEUED` and runs again. Neither is recorded as `FAILED`. A stopped run counts as a run attempt. Stops therefore lengthen the delay of a later retry and can bring it over the INV-3 cap, but no number of stops refuses a start. Stops while a run waits for its turn (Rule 9) count too, so a long backup makes the following limit easier to reach (v6, CR-020). Accepted limit: after four stops by the system, the first real mail failure of one-time work ends it as failed without a retry; nothing confirmed is lost, and for a backup the next trigger continues above the watermark. These states are read in the library, not observed on a device; story U-073 observes them.
- **Known gap (v5, CR-018).** `WorkManagerScheduler.observe()` is a stub that always holds `SchedulerState.Enqueued`, and no production code calls it. `SchedulerState.Failed` and `SchedulerState.Cancelled` are therefore not emitted; the code's `SchedulerState` is a flat enum with an additional `Unknown` and carries no cause and no progress. For a backup or restore started on the screen, `MainViewModel` maps `WorkInfo.State` to the status shown, without the failure reason; the end of any other run (`INCOMING`, `REGULAR`, `BROADCAST_INTENT`) is not observed. No story owns this gap. A run that waits for its turn (Rule 9) is reported as `RUNNING`; there is no `SchedulerState` variant for it. For a waiting `MANUAL` run the worker publishes a progress state, which `MainViewModel` maps to the screen's state `SmsSyncState.WAITING_BACKUP` (CNTR-MODERNIZATION-006; not a type of this port), so that the screen can say that the backup waits and can cancel it (v6, CR-020; the product owner's decision PO-N).

## Example Payloads

**Example: the public BACKUP broadcast triggers an immediate, unconstrained backup**

```kotlin
// Consumer: the broadcast receiver for com.zegoggles.smssync.BACKUP
// (formerly: new BackupJobs(context).scheduleImmediate())
class BackupBroadcastReceiver : BroadcastReceiver() {
    @Inject lateinit var scheduler: BackupScheduler   // Hilt-injected port (DES-008)

    override fun onReceive(context: Context, intent: Intent) {
        // Action/receiver/intent-filter preserved byte-for-byte (CNTR-MODERNIZATION-005).
        scheduler.scheduleImmediate()
    }
}
```

The resulting enqueue, expressed as the port's `SchedulerConfig` (what the adapter must produce):

```
SchedulerConfig(
  networkType      = NONE,                  // INV-2: BROADCAST_INTENT has NO network constraint
  requiresCharging = false,                 // INV-2: charging never required
  backoff          = BackoffConfig(EXPONENTIAL, initial=30s, maximum=300s),  // INV-3
  existingPolicy   = REPLACE,               // INV-1
  uniqueName       = "BROADCAST_INTENT",
  initialDelaySecs = null,                  // immediate (Trigger.NOW)
  recurring        = false,
  contentUriTriggers = null
)
```

**Example: manual backup/restore dispatch carrying the engine `BackupType` (v2)**

```kotlin
// Consumer: SmsBackupService.backup(BackupType), after the REQ-013 dispatch migration
// (formerly: getBackupTask().execute(getBackupConfig(..., getMailTransport()))).
// MainActivity.startBackup(MANUAL|SKIP) → startService(action = type) is UNCHANGED.
override fun backup(type: BackupType) {       // type is MANUAL or SKIP from the intent action
    // ... pre-flight checks (permissions, credentials, enabled-types) preserved verbatim ...
    scheduler.scheduleManual(type)            // was scheduleImmediate(); carries MANUAL vs SKIP
}
```

The resulting enqueue, expressed as the port's `SchedulerConfig` (what the adapter must produce):

```
// scheduleManual(BackupType.SKIP):
SchedulerConfig(
  networkType      = NONE,                  // identical to scheduleImmediate (INV-2)
  requiresCharging = false,                 // INV-2
  backoff          = BackoffConfig(EXPONENTIAL, initial=30s, maximum=300s),  // INV-3
  existingPolicy   = REPLACE,               // INV-1
  uniqueName       = "SKIP",                // backupType.name(); distinct from "BROADCAST_INTENT"
  initialDelaySecs = null,                  // immediate
  recurring        = false,                 // SKIP.isRecurring() == false
  contentUriTriggers = null
)
// WorkManager realization adds: addTag("SKIP").
// BackupWorker.inferBackupType() → BackupType.fromName("SKIP") → SKIP →
//   executeBackup() routes to executeSkip() (no IMAP). For MANUAL, uniqueName/tag = "MANUAL"
//   and the worker takes the normal IMAP path.
```

**Example: a regular Wi-Fi-only scheduled backup**

```
// isWifiOnly() == true; getRegularTimeoutSecs() == 7200 (a value <= 0 registers nothing, Rule 4a)
SchedulerConfig(
  networkType      = UNMETERED,             // INV-2
  requiresCharging = false,
  backoff          = BackoffConfig(EXPONENTIAL, 30s, 300s),  // INV-3
  existingPolicy   = UPDATE,                // INV-1 (periodic); CANCEL_AND_REENQUEUE only if UPDATE fails
  uniqueName       = "REGULAR",
  initialDelaySecs = null,                  // periodic interval, not a delay; 60 when the boot path makes a new registration or updates one that has not run yet
  recurring        = true,
  contentUriTriggers = null
)
```

**Example: content-URI trigger and its debounce follow-up**

```
// scheduleContentTrigger() — the recurring observer (BackupTriggerWorker) over the SMS
// provider, + the call-log provider when call-log backup is enabled and
// isCallLogBackupAfterCallEnabled()
SchedulerConfig(
  networkType        = NONE,                // the observer does no network I/O; INV-2 applies
                                            //   to the INCOMING backup it enqueues (Rule 2)
  requiresCharging   = false,
  backoff            = null,                // none set: the worker always returns success, so it
                                            //   never retries; INV-3 applies to the INCOMING backup
  existingPolicy     = UPDATE,              // INV-1 (periodic)
  uniqueName         = "CONTENT_TRIGGER",   // also its tag (WorkManagerScheduler.CONTENT_TRIGGER_UNIQUE_NAME; the legacy job's tag was CONTENT_TRIGGER_TAG = "contentTrigger")
  initialDelaySecs   = null,
  recurring          = true,                // PeriodicWorkRequest, every 15 min (WorkManager's minimum)
  contentUriTriggers = [
    ContentUriTrigger(uri = "<sms provider uri>",     triggerForDescendants = true),
    ContentUriTrigger(uri = "<call-log provider uri>", triggerForDescendants = true)  // only when call-log backup is enabled and isCallLogBackupAfterCallEnabled()
  ]
)
// On trigger, the worker does NOT back up directly — it calls scheduler.scheduleIncoming(),
// enqueuing a delayed one-off (delay = getIncomingTimeoutSecs()). INV-4 two-stage debounce.
// That INCOMING one-off carries INV-1 (REPLACE), INV-2 (network per isWifiOnly()) and
// INV-3 (EXPONENTIAL 30s); scheduleIncoming() is its only builder. There is no second
// incoming path (v4).
```

## Dependencies

| Dependency | Relationship |
|------------|--------------|
| **CNTR-MODERNIZATION-005** (`com.zegoggles.smssync.BACKUP` broadcast) | The external event contract that **feeds** this port. The broadcast receiver, on receiving `com.zegoggles.smssync.BACKUP`, resolves the injected `BackupScheduler` and calls `scheduleImmediate()` (the unconstrained `BROADCAST_INTENT` enqueue above). The action string, receiver class, manifest `intent-filter`, and exported semantics are preserved byte-for-byte and are specified there; this contract owns only the scheduler-side reaction. (DES-005 §Public broadcast contract preservation, AC-4.) |
| **DES-MODERNIZATION-005** (WorkManager Scheduler Spine Design) | Parent design; this contract realizes its `BackupScheduler` port, the JobDispatcher→WorkManager contract-mapping table, and the four invariants. |
| **REQ-MODERNIZATION-005** / **migration-units.md MU-005** | Source requirement and migration unit ("THE SPINE"); AC-1..AC-6 trace here. |
| **DES-001** (shared core library) | Hard predecessor — the backup/restore loop must be extracted to core as suspending functions before the workers can be thin adapters (ADR-005-B). |
| **DES-008** (Hilt DI) | Owns the `@HiltWorker`/`HiltWorkerFactory` wiring and the `BackupScheduler` binding (`WorkManagerScheduler` in every build type). This contract states only the injection points it requires. |
| **DES-003** (test harness, Gate G2) | The INV-1..INV-4 + resumable-restore tests run under this harness and MUST be green before the binding flip. |
| **DES-007** (Otto→StateFlow) | Owns the progress-payload migration that `observe()`/`SchedulerState.Running(progress)` surfaces. This contract requires only that progress flow through the port, not Otto. |
| **REQ-MODERNIZATION-001** (SDK/AGP uplift) | Hard predecessor — WorkManager 2.9.x+ requires the AGP/SDK bump (AGP is `4.1.3` today, below floor). |

## Notes

- **Three corrected misreadings carried from DES-MODERNIZATION-005 (verified against `BackupJobs.java`):** (1) `(30, 300)` is **one** exponential strategy — 30s initial, 300s cap — not two separate values and not backup-vs-restore; (2) the immediate `BROADCAST_INTENT` backup has **no** network constraint (`Constraints.NONE`); (3) the execution window is **degenerate** (`executionWindow(s, s)`), so there is no flex window to preserve. A consumer or adapter implemented from a summary rather than this contract is at risk of all three errors.
- **Verification items of v1, closed (v5, CR-018):** the receiver class and `intent-filter` of `com.zegoggles.smssync.BACKUP` are specified in CNTR-MODERNIZATION-005; the callers of the port are listed in the caller note under "Contract Boundary".
- **Status:** approved (v7 amended in place by CR-023 and corrected in place by CR-024; v6 amended in place by CR-020; v5 amended in place by CR-018; v4 amended in place by CR-017; v3 amended in place by CR-015; v2 amended in place per DES-MODERNIZATION-012 / REQ-MODERNIZATION-013). All paths are relative to the repository root.
- **Port javadoc (`BackupScheduler.java`).** The v2 change is done: the javadoc names eleven operations and contract version 5 (story U-083 added `cancelWaitingAutomatic()`). v6 changes no operation, and story U-086 does not edit the port (its IC-2), so the javadoc keeps version 5 until the port is next edited. v7 changes no operation either, and bug record BUG-049 does not edit that file.
- **Amended 2026-11-21 by CR-015 (v3):** the pre-API-24 clauses are removed because the minSdk 24 floor (REQ-MODERNIZATION-015, CR-011) leaves no supported level below API 24; ruled not a behavioural break. INV-4's version-boundary assertion moves to API 24. The code branch and the test follow in story S1 of DES-MODERNIZATION-014. See the Changelog, v3.
- **Amended 2026-11-21 by CR-017 (v4):** a regular schedule of "Never" schedules nothing (Rule 4a); the boot path registers the regular periodic backup and never a one-time `REGULAR` work (Rule 4; a behavioural break of the boot path, gated by tests); the content-trigger example matches the code (no network constraint, no backoff, `UPDATE`); the SMS-received receiver is no longer part of the contract, by the product owner's decision of 2026-11-21. The code followed in stories U-076 and U-077; see the Changelog, v4.
- **Amended 2026-12-22 by CR-018 (v5):** what a cancelled, replaced or system-stopped run reports (Error Handling; story U-074); switching auto backup off cancels waiting automatic backups and lets a running one finish (Rule 4b, `cancelWaitingAutomatic()`; story U-083); the retry cap is applied where a run asks for a retry and never refuses a start (INV-3; story U-081); two v4 sentences get their condition; the `observe()` gap is recorded; statements that were false for other reasons are corrected. See the Changelog, v5.
- **Amended 2026-12-24 by CR-020 (v6):** at most one backup reads, chooses and uploads at a time, and a second one waits for its turn (Rule 9); what an automatic run does whose turn comes while auto backup is off (Rule 4b); stops during the wait, and how a waiting run is reported (Error Handling); what "immediate" means (Rules 3 and 8). See the Changelog, v6.
- **Amended 2026-12-25 by CR-023 (v7):** when a backup's job is cancelled, the worker closes the run's mail transports, so that a run whose thread waits for the mail server in a read or a TLS handshake gives its turn back within 5 s; ten accepted limits are stated one by one, among them that a cancel does not end a write that is blocked on an encrypted connection, and with them the owner's remedy (Rule 9); a `MailException` in a cancelled backup is part of the cancellation, and a call that the mail transport's time limits end is a failed attempt under INV-3 (Error Handling); what a cancel does to a thread that is blocked in a call (Rule 7). Corrected in place by CR-024 on the same day, before any code had reached v7: the close at a cancel comes after a grace of 2 s in which the run's work may end by itself, and a read behind a full send buffer on an encrypted connection is a second case of accepted limit (1). See the Changelog, v7.
