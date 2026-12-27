---
status: approved
artifact_type: design-document
applicable_prompts:
  - system-architecture
  - integration-design
  - design-validation
related_requirements:
  - REQ-MODERNIZATION-005
related_stories: []
related_design_docs: []
integration_contracts:
  - CNTR-MODERNIZATION-004
  - CNTR-MODERNIZATION-005
change_records:
  - CR-015
  - CR-017
  - CR-018
  - CR-020
  - CR-023
  - CR-024
  - CR-025
  - CR-026
  - CR-027
type: ''
id: DES-MODERNIZATION-005
title: WorkManager Scheduler Spine Design
domain: modernization
---

# DES-MODERNIZATION-005: WorkManager Scheduler Spine Design

## Overview

This design replaces the four overlapping background-execution mechanisms in SMS Backup+
with a single WorkManager spine driven by `CoroutineWorker`, behind an app-owned
`BackupScheduler` port. It realizes REQ-MODERNIZATION-005 (migration unit MU-005, "THE
SPINE") — the central, highest-risk migration of the engagement, in which one binding
flip retires four dead mechanisms at once while preserving every current scheduling
behavior and the public `com.zegoggles.smssync.BACKUP` broadcast contract.

The four mechanisms, **verified against current source**, are:

| Mechanism | Source (verified) | Role today |
|-----------|-------------------|------------|
| Firebase JobDispatcher | `app/src/main/java/com/zegoggles/smssync/service/BackupJobs.java` (`FirebaseJobDispatcher` + `GooglePlayDriver`) | Primary scheduler when Play Services present |
| `JobService` lifecycle bridge | `app/src/main/java/com/zegoggles/smssync/service/SmsJobService.java` (extends `com.firebase.jobdispatcher.JobService`) | `onStartJob` manually instantiates `SmsBackupService` to dodge the API-26 background-start ban — so `onCreate()` never runs |
| AlarmManager fallback driver | `app/src/main/java/com/zegoggles/smssync/service/AlarmManagerDriver.java` (implements `com.firebase.jobdispatcher.Driver`) | Selected when `Preferences.isUseOldScheduler()` is true |
| `AsyncTask` execution | `app/src/main/java/com/zegoggles/smssync/service/BackupTask.java`, `.../RestoreTask.java` (extend `android.os.AsyncTask`) | Off-main-thread backup/restore loop; progress via the Otto event bus (`App.post` / `@Subscribe`) |

## Context

Why this design is needed (per REQ-MODERNIZATION-005 and the source assessment):
`firebase-jobdispatcher` is deprecated and is served **only** from the non-Google
`maven.scijava.org` mirror — a supply-chain risk, verified at
`build.gradle:26-27`. `AsyncTask` is removed in API 33 — verified at
`BackupTask.java:50` and `RestoreTask.java:48` (both `extends AsyncTask`). The
`SmsJobService` lifecycle bypass is a structural hazard — verified at
`SmsJobService.java:82-84`, where it does `new SmsBackupService(); attachBaseContext(this);
handleIntent(...)`. `AlarmManagerDriver` is a third parallel scheduling path — verified
at `AlarmManagerDriver.java:44`. WorkManager natively subsumes `JobScheduler` (API 23+)
and `AlarmManager` (below 23), owns worker lifecycle plus foreground promotion, and
provides durable work state that is the prerequisite for a resumable restore checkpoint.

The existing `Driver` Strategy at `BackupJobs.java:66-72` (the `isUseOldScheduler()`
ternary selecting `AlarmManagerDriver` vs `GooglePlayDriver`) is already half of the
`BackupScheduler` port this design requires — confirming candidates.md's CAND-001
assessment.

This design depends on and conforms to: target-state.md (BackupScheduler port, the
program-level WorkManager ADR, the JobDispatcher→WorkManager contract-mapping table),
migration-units.md (MU-005, the four invariants, broadcast-contract detail, rollback
story), approach.md (strangler-fig + branch-by-abstraction, AsyncTask→CoroutineWorker
concern split, debug parallel-run), candidates.md (CAND-001 Driver Strategy), DES-001
(shared library that hosts the scheduling-independent backup/restore loop), DES-003
(Gate G2 tests green before cutover), and DES-008 (Hilt `@HiltWorker` wiring, traces to
REQ-MODERNIZATION-008). Verified build facts: `firebase-jobdispatcher` + scijava mirror in
`build.gradle`; AGP `4.1.3` (REQ-001 raises this for WorkManager 2.9.x+).

## Design

## System Architecture

### BackupScheduler port (CAND-001 realized)

A single hexagonal port owns all scheduling. Per target-state.md's module topology it
lives in the shared core module (DES-001) with no `com.firebase.*` or WorkManager types in
its signature, so the program logic that decides *when and how* to schedule is unit-testable
off-device. Android-specific construction (`Constraints`, `WorkRequest`, `BackoffPolicy`)
lives entirely in the adapter.

```
core (no Android scheduler types in signature)
  port: BackupScheduler
    scheduleIncoming()                  // one-off, delay = incomingTimeoutSecs
    scheduleRegular()                   // periodic / recurring, constraint-bound; "Never" (<= 0): none, REGULAR cancelled
    scheduleContentTrigger()            // recurring content-URI observer (every supported level, minSdk 24)
    scheduleBootup()                    // honors isAutoBackupEnabled(); cancelAll() if off; else registers the REGULAR periodic (no one-off)
    scheduleImmediate()                 // one-off NOW, BROADCAST_INTENT, no constraint
    scheduleRestore(config)             // one-off restore (NEW — no scheduler today)
    cancelAll()                         // cancelRegular() + cancel the content trigger; also stops a running REGULAR
    cancelWaitingAutomatic()            // auto backup switched off: cancels waiting INCOMING/REGULAR and the content trigger, leaves a running one (CR-018)
    cancelRegular()
    cancel(jobKind)                     // single-flight cancellation (AC-2/AC-3)
    observe(jobKind): SchedulerObservable<SchedulerState>   // observability; a stub today (CNTR-MODERNIZATION-004 v5, Known gap)
```

The surface is derived **directly** from the public methods verified in `BackupJobs.java`:
`scheduleIncoming` (74), `scheduleRegular` (78), `scheduleContentTriggerJob` (82),
`scheduleBootup` (86), `scheduleImmediate` (99), `cancelAll` (103), `cancelRegular` (108) —
plus restore scheduling (AC-6, new), cancellation, and observation. Every caller depends on
the port, never on a concrete mechanism (AC-1). This is CAND-001's driver strategy: once all
call sites use the port, the JobDispatcher→WorkManager swap is a binding change plus a worker
implementation, not a call-site rewrite.

> Verified caller note: the only constructor call sites of `BackupJobs` are
> `new BackupJobs(this)` inside `SmsJobService.getBackupJobs()` (`SmsJobService.java:147`)
> and the public `BackupJobs(Context)` constructor used by external entry points (boot
> receiver, broadcast receiver, settings). Each must be migrated to depend on the injected
> port. Scope assumed for the broadcast/boot receivers — not yet grep-verified across the
> full tree; to be confirmed at implementation planning time.

### WorkManager + CoroutineWorker: four mechanisms collapse to one, flipped once

`WorkManagerScheduler` (in the app module) is the sole production implementation of the
port. It collapses all four legacy mechanisms behind one enqueue path:

| Legacy mechanism | Subsumed by | How |
|------------------|-------------|-----|
| Firebase JobDispatcher (scheduling) | `WorkManager.enqueue*` | `PeriodicWorkRequest` (regular, content-trigger) / `OneTimeWorkRequest` (incoming, immediate, manual, restore). The boot path registers the regular `PeriodicWorkRequest`, not a one-off (CR-017) |
| AlarmManager fallback driver | WorkManager internal scheduler | WorkManager selects `JobScheduler` (API 23+) or its own `AlarmManager`+`BroadcastReceiver` implementation (API 14–22); the `isUseOldScheduler()` driver-selection ternary (`BackupJobs.java:68-71`) is **deleted, not ported** |
| `SmsJobService` lifecycle bridge | `CoroutineWorker.doWork()` | The worker *is* the execution context; there is no separate `JobService` that hand-instantiates `SmsBackupService` (eliminating the `SmsJobService.java:82-84` bypass) |
| `BackupTask`/`RestoreTask` (`AsyncTask`) | `BackupWorker`/`RestoreWorker` (`CoroutineWorker`) | The backup/restore loop moves to core (DES-001) as suspending functions; the worker is a thin adapter that calls core logic and reports progress through WorkManager state |

This is the "four mechanisms, one flip" property (AC-1, AC-2): because every call site already
routes through the port, cutover is a single change to the bound implementation
(`LegacyScheduler` → `WorkManagerScheduler`). The `SmsJobService` lifecycle bypass disappears
entirely — there is no longer an `onStartJob` that starts a foreground `Service`; the
`CoroutineWorker` runs the work directly, and where a user-visible notification is required it
uses `setForeground` / `getForegroundInfo`. (One notification is not a run's and is not posted that
way: after a day of failed automatic backups the worker's side posts it directly, when an attempt
has ended; CNTR-MODERNIZATION-004 v9, Error Handling; CR-026; built with story U-089.)

> Behavioral preservation note — the content-trigger follow-up. Today
> `SmsJobService.onStartJob` (`SmsJobService.java:72-77`), when triggered by the
> `contentTrigger` job, does NOT back up directly — it calls `scheduleIncoming()` to enqueue
> a delayed follow-up. WorkManager content-URI triggers reproduce this two-stage behavior:
> the content-trigger work enqueues the delayed incoming-backup work; the design must keep the
> debounce (delay = `getIncomingTimeoutSecs()`), not back up on the raw content change.

### Branch-by-abstraction parallel-run (debug only)

Per approach.md and the MU-005 rollback story, a debug-only composite binding wraps both
drivers:

```
CompositeScheduler (debug builds only)
  delegates to LegacyScheduler  (wraps today's BackupJobs machinery, unchanged)
  delegates to WorkManagerScheduler  (the target)
  logs divergence in enqueued constraints, backoff, and trigger timing
```

Never present in release builds. It validates that the WorkManager adapter produces
behaviorally-equivalent scheduling before the binding flip. Rollback is the reverse flip of
the bound implementation; because the port surface is identical, rollback requires no
call-site change.

### Durable restore checkpoint via WorkManager state

`RestoreTask` today is an `AsyncTask` with no durability: process death loses all progress.
Notably, `RestoreConfig` already carries `currentRestoredItem` (read at `RestoreTask.java:100`,
advanced in the loop at `:119`) and `retryWithStore(currentRestoredItem, ...)` is used for the
in-process OAuth retry path (`:165`) — so the restore loop is already cursor-shaped; it is
simply not **durable** across process death. The `RestoreWorker` design makes restore resumable
(AC-6) by combining two WorkManager guarantees:

1. **Guaranteed re-execution.** A `OneTimeWorkRequest` that has not reached a terminal state is
   re-run by WorkManager after process death/reboot. The worker needs no restart machinery of
   its own.
2. **Durable checkpoint.** The worker persists the restore cursor (the `currentRestoredItem`
   index already tracked in `RestoreConfig`, promoted to durable storage) via `setProgressAsync`
   (observable, for UI) **and** to a durable store in core, written *after* each successful
   provider insert and *before* advancing. On re-execution the worker reads the checkpoint and
   resumes from the next uncommitted item.

Idempotency (no duplicate rows) is enforced at the write seam, not by the scheduler. The
existing dedup guards are **verified present**: `smsExists(values)` keys on `date + address +
type` (`RestoreTask.java:308-327`) and `callLogExists(values)` keys on `date + number +
duration + type` (`:288-306`); inserts are gated on `!smsExists(...)` (`:259`) and
`!callLogExists(...)` (`:280`). The checkpoint guarantees committed items are never
re-attempted; the existing dedup guard guarantees that even an item committed-but-not-yet-
checkpointed (the crash window between provider insert and cursor advance) cannot duplicate.
Both are required because that window is non-zero.

### ADR-005-A — WorkManager subsumes JobScheduler **and** AlarmManager

**Status.** Accepted (realizes the program-level WorkManager ADR in target-state.md).

**Decision.** Adopt AndroidX WorkManager as the single background-execution API. Do not port
the `GooglePlayDriver` / `AlarmManagerDriver` selection logic (`BackupJobs.java:68-71`).
WorkManager internally chooses `JobScheduler` on API 23+ and its own
`AlarmManager`+`BroadcastReceiver` implementation on API 14–22 — covering the project's API-14
floor (`app/build.gradle:14`; raised to 21 later by MU-011/REQ-MODERNIZATION-006, a separate
not-yet-landed change) without a hand-written fallback driver. WorkManager's own minimum is also
API 14, so the entire current floor is covered.

**Consequences.** `AlarmManagerDriver.java`, `GooglePlayDriver` usage, the
`com.firebase:firebase-jobdispatcher` dependency, and the `maven.scijava.org` repository entry
(`build.gradle:27`) are all removed (AC-5). Dependence on Google Play Services for scheduling
is eliminated. Add `androidx.work:work-runtime-ktx` (2.9.x+, gated on the AGP/SDK bump in
REQ-001).

**Alternatives rejected.** (a) Keep `AlarmManager` directly for pre-23 and `JobScheduler` for
23+ — reintroduces the exact dual-mechanism fragmentation MU-005 exists to remove.
(b) `androidx.work:work-multiprocess` — no multi-process requirement; rejected as unnecessary
surface.

### ADR-005-B — CoroutineWorker rewrite of the execution model

**Status.** Accepted (realizes approach.md "AsyncTask → CoroutineWorker").

**Decision.** Replace `BackupTask` / `RestoreTask` (`AsyncTask`) with `BackupWorker` /
`RestoreWorker` extending `CoroutineWorker`. Per approach.md's concern split, the backup/restore
*loop* becomes plain suspending functions in core (DES-001); the worker owns only threading,
lifecycle, constraint/result mapping, and progress emission.

**Consequences.** Structured cancellation replaces the `AsyncTask.cancel(true)` + `isCancelled()`
polling verified in both tasks (`BackupTask.java:117,234,267`; `RestoreTask.java:78,119,206`):
cancellation cooperatively cancels the coroutine, which unwinds the suspending loop at the next
suspension point. Progress reporting moves off the **Otto** event bus (verified
`com.squareup.otto` imports and `App.register`/`App.post`/`@Subscribe` in `BackupTask.java:12,110,
113,255` and `RestoreTask.java:18,74,77,213`) to WorkManager `setProgress` + an observable
`SchedulerState`/`BackupState` flow. This intersects DES-007 (Otto→StateFlow) — the progress
channel is migrated as part of that work; this design only requires that the worker emit through
the new observable channel, not Otto. The deprecated `AsyncTask` is removed (AC-5).

**Alternatives rejected.** Plain `Worker` (blocking `doWork`) — loses structured cancellation and
forces manual thread management. Hand-rolled `ListenableWorker` — more boilerplate, no benefit
over `CoroutineWorker`.

### Traceability to REQ-MODERNIZATION-005

| REQ element | Design realization |
|-------------|--------------------|
| AC-1 single port, WM only adapter | `BackupScheduler` port; all call sites depend on it; one binding flip |
| AC-2 CoroutineWorker, no lifecycle bypass | `BackupWorker`/`RestoreWorker`; `SmsJobService` bypass deleted |
| AC-3 (a) REPLACE semantics | `ExistingWorkPolicy.REPLACE` / unique periodic work (Integration Design) |
| AC-3 (b) 30s/300s exponential backoff | `BackoffPolicy.EXPONENTIAL`, 30s initial / 300s cap (Integration Design) |
| AC-3 (c) UNMETERED/ANY_NETWORK per type | network-constraint mapping incl. empty-constraint for immediate (Integration Design) |
| AC-3 (d) content-URI trigger (the clause "with broadcast fallback below API 24" has no case at minSdk 24; CR-015) | `addContentUriTrigger` on every supported level; the delayed one-off (`initialDelay = incomingTimeoutSecs`) as the second stage |
| AC-4 public broadcast preserved | `com.zegoggles.smssync.BACKUP` → `scheduler.scheduleImmediate()`; ADB test |
| AC-5 removals | ADR-005-A/B; build + source removal; grep gate |
| AC-6 durable resumable restore | checkpoint + guaranteed re-execution + existing dedup guard |

## Architecture

See **System Architecture** above for the component decomposition (port, adapter, workers,
composite debug binding). The runtime topology after cutover: external triggers (broadcast
receiver, boot receiver, settings UI, content-URI observer) → `BackupScheduler` port →
`WorkManagerScheduler` adapter → `WorkManager` → `BackupWorker` / `RestoreWorker`
(`CoroutineWorker`) → core suspending backup/restore use-cases → IMAP store + SMS/call-log
content providers, with progress surfaced via WorkManager `WorkInfo` → `SchedulerState` flow
(target; today through `MainViewModel` only, see "Observability validation"; CR-018).

## Components

| Component | Module | Responsibility |
|-----------|--------|----------------|
| `BackupScheduler` (port) | core | Scheduling contract; no Android scheduler types in signature |
| `WorkManagerScheduler` (adapter) | app | Sole production impl; maps port calls to `WorkRequest`s; the content-URI trigger needs no version branch at the minSdk 24 floor (CR-015; the code branch is removed by story S1 of DES-MODERNIZATION-014) |
| `LegacyScheduler` (adapter) | app (debug) | Wraps today's `BackupJobs` machinery for parallel-run only |
| `CompositeScheduler` | app (debug) | Delegates to both adapters; logs divergence |
| `BackupWorker` | app | `@HiltWorker` `CoroutineWorker`; calls core backup use-case; emits progress |
| `RestoreWorker` | app | `@HiltWorker` `CoroutineWorker`; durable checkpoint; calls core restore use-case |
| `BackupTriggerWorker` | app | `@HiltWorker` `Worker` (U-069); the content-URI-triggered worker of the INV-4 debounce: it runs on a content-URI change (stage 1) and calls `BackupScheduler.scheduleIncoming()` to enqueue the delayed incoming backup (stage 2); never backs up itself |
| backup/restore use-cases | core | Suspending loop extracted from `BackupTask`/`RestoreTask` |
| `SchedulerConfig` (value object) | core | Constraint + backoff config (see Interfaces) |

## Interfaces

## Integration Design

### JobDispatcher → WorkManager contract mapping (the load-bearing detail)

This extends target-state.md's program-level mapping with the **verified** source values, so
implementation is a mechanical translation rather than a reinterpretation. Left column = exact
construct in current source (line cited).

| Current source (verified) | WorkManager equivalent | Invariant |
|---------------------------|------------------------|-----------|
| `setReplaceCurrent(true)` on **every** job (`createBuilder`, `BackupJobs.java:188`) | one-off: `ExistingWorkPolicy.REPLACE`; periodic: `enqueueUniquePeriodicWork(name, REPLACE/UPDATE, …)` with a stable unique name per `BackupType` | INV-1 single-flight |
| `setRecurring(backupType.isRecurring())` (`:163`); content-trigger `setRecurring(true)` (`:171`) | `PeriodicWorkRequest` for recurring types; `OneTimeWorkRequest` otherwise | timing |
| `Trigger.NOW` when `inSeconds <= 0` (`:162`), reachable only for a forced job, that is `scheduleImmediate()` (`:99-100`); a job that was not forced and had `inSeconds <= 0` was not scheduled at all (`schedule()`, `:132`) | `OneTimeWorkRequest` with no initial delay (immediate and manual only); a non-positive regular interval ("Never") registers nothing and cancels `REGULAR` (CNTR-MODERNIZATION-004 v4, Rule 4a; CR-017) | — |
| `Trigger.executionWindow(inSeconds, inSeconds)` — **degenerate window, start == end** (`:162`) | `setInitialDelay(inSeconds, SECONDS)` (one-off) / `PeriodicWorkRequest(interval)` (recurring) | timing |
| `Trigger.contentUriTrigger(observedUris())` over SMS + (optional) call-log providers (`:170,177-184`) | `Constraints.addContentUriTrigger(uri, triggerForDescendants=true)` per observed URI (every supported level); see "Incoming-SMS trigger" below | INV-4(d) |
| `newRetryStrategy(RETRY_POLICY_EXPONENTIAL, 30, 300)` — **30 = initial backoff, 300 = maximum/cap** (`:205`) | `setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, SECONDS)`; WorkManager caps backoff at `MAX_BACKOFF_MILLIS` (≈5 h), so the 300s ceiling is enforced at the worker, at the point where a run asks for a retry: when WorkManager would delay that retry by more than 300s, the run returns `Result.failure()` instead of `Result.retry()`; the cap never refuses a start (CR-018) | INV-3 backoff fidelity |
| `ON_UNMETERED_NETWORK` when `isWifiOnly()` (`:199`) | `Constraints.setRequiredNetworkType(NetworkType.UNMETERED)` | INV-2 |
| `ON_ANY_NETWORK` otherwise (`:199`) | `Constraints.setRequiredNetworkType(NetworkType.CONNECTED)` | INV-2 |
| `BROADCAST_INTENT` → `new int[0]` — **no network constraint for immediate backup** (`jobConstraints`, `:197`) | `Constraints.NONE` (no network requirement) for `scheduleImmediate` | INV-2 |
| `Lifetime.FOREVER` (recurring) / `UNTIL_NEXT_BOOT` (one-off) (`:164`) | WorkManager work survives reboot by default; one-off work survives it too (a pending `INCOMING` from before a restart ran after it: `sdlc/artifacts/build/research/2026-11-21-background-backup-and-boot-observation.md`, Run 1, 09:27:45), so legacy `UNTIL_NEXT_BOOT` is not reproduced. At boot the app registers only the regular periodic backup (`UPDATE`, which keeps the id of an existing registration, and its schedule once it has run; CR-018) and enqueues no one-off (CR-017) | NFR durability |
| `GooglePlayDriver` / `AlarmManagerDriver` selection (`:68-71`) | *deleted* — WorkManager selects the platform scheduler internally | AC-5 |

**Honesty notes (verified-vs-asserted) — corrections from reading the real source:**

- **The retry strategy is a SINGLE strategy with `(initial=30, maximum=300)`** — `newRetryStrategy
  (RETRY_POLICY_EXPONENTIAL, 30, 300)` at `BackupJobs.java:205`, whose Firebase signature is
  `(policy, initialBackoffSeconds, maximumBackoffSeconds)`. AC-3(b)'s phrase "30s/300s exponential
  backoff" therefore means **initial 30s growing exponentially, capped at 300s** — it is NOT "30s
  for backup, 300s for restore." The legacy source had no restore scheduler, so there was no
  restore backoff to preserve; the restore work uses the same strategy and cap (CR-018). INV-3 must assert `EXPONENTIAL`, `backoffDelayDuration == 30s`, and that
  effective retry delay is capped at 300s. (This corrects a plausible misreading.)
- **Immediate backup has NO network constraint.** `jobConstraints` returns `new int[0]` for
  `BROADCAST_INTENT` (`:197`). The WorkManager mapping for `scheduleImmediate` must use
  `Constraints.NONE`, not `CONNECTED`. INV-2 must encode this per-type difference.
- **The execution window is degenerate** (`executionWindow(inSeconds, inSeconds)`, `:162`), not a
  10% flex window. The mapping is a single `setInitialDelay(inSeconds)`; no flex window to
  preserve. The `AlarmManagerDriver` path confirms this — it reads only `getWindowStart()`
  (`AlarmManagerDriver.java:134-135`).
- **No charging constraint exists anywhere.** `jobConstraints` (`:195-201`) emits network only.
  INV-2 must assert charging is **not** required, to avoid silently changing semantics.
- **Progress bus is Otto, not greenrobot.** Verified `com.squareup.otto` imports in both tasks.
  The migration off Otto is owned by DES-007; this design requires the worker to emit through the
  new observable channel.

### Incoming-SMS trigger (AC-3d)

Today this is two cooperating jobs: a recurring `contentTrigger` job
(`scheduleContentTriggerJob`, `BackupJobs.java:82,168-175`) observing the SMS provider (and the
call-log provider when call-log backup and call-log-after-call are both enabled, `:180-181`), and a delayed `INCOMING`
follow-up enqueued by `SmsJobService.onStartJob` (`:76`) with delay
`getIncomingTimeoutSecs()`. The design preserves this two-stage debounce with one mechanism on every supported level (minSdk 24, REQ-MODERNIZATION-015):

- **Content-URI trigger (every supported level):** `Constraints.addContentUriTrigger(SMS_PROVIDER, triggerForDescendants = true)` (the `FLAG_NOTIFY_FOR_DESCENDANTS` equivalent verified at `:179,181`), plus the call-log URI under the same condition as the legacy job: call-log backup enabled and `isCallLogBackupAfterCallEnabled()` (`BackupJobs.java:180`; CR-017). The triggered worker enqueues the delayed incoming-backup work (preserving the `getIncomingTimeoutSecs()` debounce) — it does not back up on the raw content change, matching today's follow-up behavior.
- **No SMS-received path (CR-017).** The SMS-received receiver is not an incoming path: it has not been delivered `SMS_RECEIVED` since U-001 made it non-exported (2026-06-02; `RECEIVE_SMS` is never requested at run time; BUG-023), and the product owner decided on 2026-11-21 to remove it (decision appendix, Record 20, ruling 56). The story that removes it deletes the class, its manifest entry, its enable/disable in `App` and its test. `RECEIVE_SMS` (`AndroidManifest.xml:17`) stays: the default-SMS `SMS_DELIVER` receiver (`compat/SmsReceiver`) needs it while the app holds the SMS role during a restore (CR-017, ruling 3). The story checks, by static inspection of the merged manifest, that no `<receiver>` for `SMS_RECEIVED` remains and that `RECEIVE_SMS` is still declared. The content trigger above is the one incoming path; it also sees sent messages and, when enabled, call-log changes.

History: before the minSdk 24 floor (CR-011, CR-015) the project floor was API 14, later 21, and AC-3(d)'s "broadcast fallback below API 24" was the only trigger on those levels, for incoming SMS only. Ruled by CR-015: the removal of that obligation is not a behavioural break of CNTR-MODERNIZATION-004.

The content trigger needs no version branch: after story S1 of DES-MODERNIZATION-014 (D4, row S-7) `WorkManagerScheduler.scheduleContentTrigger()` has no `SDK_INT` check, so the port surface is version-agnostic and callers are unaffected.

### Public broadcast contract preservation (AC-4)

The public contract `com.zegoggles.smssync.BACKUP` is unchanged. Only the receiver body changes:
where it currently constructs `new BackupJobs(context).scheduleImmediate()`, it instead resolves
the injected `BackupScheduler` and calls `scheduler.scheduleImmediate()`. Action string, receiver
class, manifest filter, and exported semantics are preserved byte-for-byte so third-party
automation (Tasker, etc.) keeps working. This is a public API contract; no drift allowed.

> Verification gap to close at planning time: confirm the exact receiver class and manifest
> `intent-filter` for `com.zegoggles.smssync.BACKUP` via grep over `app/src/main/AndroidManifest.xml`
> and the receiver source. Scope assumed from REQ-005 AC-4 — not yet grep-confirmed in this session.

### Dependency gates (sequencing)

- **DES-001 (shared core library).** The backup/restore loop must be extracted to core as
  suspending functions before `BackupWorker`/`RestoreWorker` can be thin adapters (ADR-005-B).
  MU-005 cutover is **blocked** until DES-001 lands.
- **DES-003 (test harness + CI), Gate G2.** Characterization/instrumented tests pinning retry and
  constraint behavior MUST be **green before the binding flip** (REQ-005 constraints; AC-3/AC-6).
  The four-invariant tests and the resumable-restore test run under this harness.
- **REQ-001 (SDK/AGP).** WorkManager 2.9.x+ requires the AGP/SDK bump from REQ-001; AGP is
  verified at `4.1.3` today (`build.gradle:8`), which is below the floor — so REQ-001 is a hard
  predecessor.
- **Gate G3 (grep gate).** After cutover, no references to `com.firebase.jobdispatcher`,
  `AlarmManagerDriver`, `SmsJobService`, or `extends AsyncTask` (in the service package) may
  remain (AC-5). The `firebase-jobdispatcher` dependency and the scijava repo are removed from
  `build.gradle`.

### Hilt worker construction (DES-008 / REQ-008)

`BackupWorker`, `RestoreWorker` and, since U-069, `BackupTriggerWorker` (a plain `Worker`, injected with the `BackupScheduler` port and `Preferences`) are annotated `@HiltWorker` with `@AssistedInject` constructors
taking `@Assisted Context`, `@Assisted WorkerParameters`, plus the injected core collaborators
(backup/restore use-cases, message store / restore-checkpoint store, `Preferences`, auth/token
dependencies — replacing the hand-construction seen in `BackupTask`'s constructor at
`BackupTask.java:61-88`). The application configures a `HiltWorkerFactory` via
`Configuration.Provider` (custom WorkManager initialization, default initializer removed in the
manifest). The `BackupScheduler` binding (`WorkManagerScheduler`) is provided by a Hilt module;
the debug `CompositeScheduler` is bound only in the debug variant. Detailed DI wiring is owned by
DES-008; this design states only the integration points it requires.

## Design Validation

### The four MU-005 invariants → tests (AC-3)

All run under the WorkManager test harness (`WorkManagerTestInitHelper.initializeTestWorkManager`,
`SynchronousExecutor`, `WorkManagerTestInitHelper.getTestDriver()`).

| Invariant | Test |
|-----------|------|
| **INV-1 single-flight (AC-3a)** | Enqueue the same job kind twice via the port; query `WorkManager.getWorkInfosForUniqueWork(name)`; assert exactly one non-terminal work item — covering `ExistingWorkPolicy.REPLACE` / `enqueueUniquePeriodicWork`, the equivalent of `setReplaceCurrent(true)`. For `REGULAR` (CNTR-MODERNIZATION-004 v4, Rule 4), with auto backup on, encryption not degraded and `regularTimeoutSecs` 3600: (1) after `scheduleRegular()`, `scheduleBootup()` leaves exactly one entry under `REGULAR`, periodic and `ENQUEUED`, with the same `id`, a repeat interval of 3 600 000 ms and a `generation` raised by exactly one; (2) with nothing registered, `scheduleBootup()` leaves exactly one periodic `ENQUEUED` entry with the configured interval, `initialDelayMillis == 60000`, the regular network constraint (for both `isWifiOnly()` values) and the tag `REGULAR`; (3) with a one-time `BackupWorker` entry seeded under `REGULAR` directly through WorkManager, in `ENQUEUED` and in `CANCELLED` state, each of `scheduleRegular()` and `scheduleBootup()` leaves exactly one entry under `REGULAR`, periodic and `ENQUEUED`; (4) after each of the sequences `scheduleRegular()`, `scheduleBootup()`; `scheduleBootup()`, `scheduleRegular()`; and `scheduleRegular()`, `scheduleBootup()`, `cancelAll()`, `scheduleRegular()`, `getWorkInfosByTag("REGULAR")` holds exactly one non-terminal item, it is periodic and it is under `REGULAR`, and no other unique name holds a `REGULAR`-tagged item. These tests are added by the story that fixes BUG-026 and BUG-027 (BUG-027 AC-1 to AC-5); each of (1) to (4) fails on the scheduler code at commit `fd70325a`, and the story records that run. |
| **INV-2 constraint fidelity (AC-3c)** | For `isWifiOnly()=true` assert enqueued `WorkSpec.constraints.requiredNetworkType == UNMETERED`; for `false` assert `CONNECTED`. For `scheduleImmediate` (`BROADCAST_INTENT`) assert **no network constraint** (`NetworkType.NOT_REQUIRED`). Assert charging is **not** required in all cases — matching verified `jobConstraints`. |
| **INV-3 backoff fidelity (AC-3b)** | Assert `WorkSpec.backoffPolicy == EXPONENTIAL` and `backoffDelayDuration == 30_000ms`; assert effective retry delay is capped at `300s` (the maximum from `newRetryStrategy(…, 30, 300)`). The cap is asserted where a run asks for a retry (CNTR-MODERNIZATION-004 v5, INV-3; CR-018), in both workers and at each place that asks for one: a run that ends in a `MailException` retries at attempts 0 to 3 and returns `Result.failure()` with the reason `backoff_cap_exceeded` at attempts 4 and 64, after it has done its work (from CNTR-MODERNIZATION-004 v8 on a run that ends on nothing but messages the mail server refused is the exception: the row "A message the mail server refuses" below); a backup and a restore that start at attempt 4 with nothing failing succeed; a backup stopped at attempt 3 and started again at attempt 4 continues above the watermark. These tests are added by story U-081 (its AC-1 to AC-5), which also records which of them fail before the fix. |
| **INV-4 content-URI trigger (AC-3d)** | On every supported level, asserted at the lowest, API 24 (`@Config(sdk = [24])`): `scheduleContentTrigger()` returns a job, unique work `CONTENT_TRIGGER` is enqueued, and `WorkSpec.constraints.contentUriTriggers` includes the SMS provider URI with `triggerForDescendants=true`. The test that carries this after story S1 is named `inv4_contentTrigger_atMinSdk24_enqueuesContentTrigger` (DES-MODERNIZATION-014 D4, table T; retargeted from `inv4_contentTrigger_pre24_returnsNull_fallbackToBroadcast`). The call-log URI case and the SMS-only case are asserted at API 29 by `inv4_contentTrigger_callLogEnabled_bothUrisPresent` and `inv4_contentTrigger_callLogDisabled_onlySmsUri`. There is no SMS-received path from CNTR-MODERNIZATION-004 v4 (CR-017): `SmsBroadcastReceiverTest` is not INV-4 evidence and is deleted with the receiver by the story that removes it. Stage 2 of the debounce (the trigger worker calls `scheduleIncoming()`) is asserted by `BackupTriggerWorkerTest` (U-069). |
| **Regular schedule "Never" (CNTR-MODERNIZATION-004 v4, Rule 4a)** | With auto backup on and encryption not degraded: (1) with `regularTimeoutSecs` of −1 and of 0, `scheduleRegular()` returns `null` and leaves no non-terminal entry under `REGULAR`, also after an earlier registration with 3600 and without a `cancelAll()` in between; (2) `scheduleBootup()` with −1 or 0 does the same; (3) the upgrade case: with a periodic `BackupWorker` entry seeded under `REGULAR` with a 900 s interval and tag `REGULAR` (what the code at `fd70325a` registers for "Never") and `regularTimeoutSecs` of −1, each of `scheduleBootup()` (the next boot) and `scheduleRegular()` (the next settings event) leaves no non-terminal entry under `REGULAR`. Each test of (1) to (3) fails on the scheduler code at `fd70325a`, and the story records that run. Guards of unchanged behaviour, which pass at `fd70325a` by design (BUG-026 AC-3, AC-4) and are not gate evidence: a positive value below 900 (60, 899) and 900 give `repeatIntervalMillis` 900 000; each offered value (1800, 3600, 7200, 21600, 86400) gives its own interval in milliseconds. Added by the story that fixes BUG-026 and BUG-027 (BUG-026 AC-1 to AC-4; BUG-027 AC-11). |
| **Auto backup switched off (CNTR-MODERNIZATION-004 v5, Rule 4b; CR-018)** | At the switch: a waiting `INCOMING` entry (in its initial delay, and after a retry), a waiting `REGULAR` entry and `CONTENT_TRIGGER` are `CANCELLED`; an `INCOMING` or `REGULAR` entry whose worker is running stays `RUNNING`, is not stopped and ends with its own result; waiting entries under `BROADCAST_INTENT`, `MANUAL`, `SKIP` and the restore name keep their id and state. `App` calls `cancelWaitingAutomatic()` for the switch-off and only for it. At the start of a run with auto backup off: `INCOMING` and `REGULAR` end with `Result.success()`, read no message provider, make no transport call and leave the watermark unchanged; `BROADCAST_INTENT` and `MANUAL` back up. Added by story U-083 (its AC-1 to AC-10), which records which of them fail before the change. When auto backup is switched off while a run waits for its turn (v6, Rules 4b and 9; CR-020): `INCOMING` and `REGULAR` end at their turn in the same way; `BROADCAST_INTENT` and `MANUAL` back up at theirs. Added by story U-086 (its AC-6). |
| **Report of a cancelled run (CNTR-MODERNIZATION-004 v5, Error Handling; CR-018)** | With the worker's job cancelled, an exception that reaches a broad catch ends the run with a `CancellationException` and no `Result`, without an error line; with the job active, the same exception is a failure, a `CancellationException` included. Asserted since story U-074 by `BackupWorkerCancelledRunTest`, `WorkManagerCancelCollectorTest` and the tests it added to `RestoreWorkerIntegrationTest` and `RestoreWorkerCheckpointTest`. Which state WorkManager records is not asserted at unit level; story U-073 carries that. |
| **One backup at a time (CNTR-MODERNIZATION-004 v6, Rule 9; CR-020)** | While one backup is held inside an upload, a second one of another type makes no provider query and no transport call until the first has returned; then it runs and ends with its own result, and an SMS that both would have chosen is uploaded once. Waiting runs work in order of arrival. After a run that ended in success, with nothing to back up, with a retry, with a failure, as cancelled or after a refused login, the next backup does its work. A waiting run that is cancelled ends at once as a cancellation, having read nothing. The replacement of a run that is blocked in an upload waits until that run has returned. For a turn a restore and a Skip do not wait, and no backup waits for them. A waiting `MANUAL` run publishes a progress state for the wait; a run that does not wait publishes none. A run that had to wait returns its own result, also at attempt 4 and later. Added by story U-086 (its AC-1 to AC-9), which records which of them fail before the change. |
| **A cancelled backup that waits in a read gives its turn back; the server's answer has a time limit (CNTR-MODERNIZATION-004 v7, Rule 9 and Error Handling; CNTR-MODERNIZATION-007 v4, its Rule 7; CR-023 and CR-024)** | Through the real adapter and mail library, against a scripted server on the loopback address: a backup that is cancelled while its thread waits in a read for a reply to an upload that the server never sends ends as a cancellation within 5 s, which hold the grace of 2 s before the close, with one warning that names the I/O error and no line "MailException — retrying"; the watermark and the look-back record are as before, and the next backup in line, which had waited, uploads the message. A backup that is cancelled during an upload which the server confirms half a second later, inside the grace of 2 s, ends as a cancellation with that message recorded once; nothing is closed under its work, and the next backup does not upload the message again. A backup that is cancelled in its second pass after a refused login ends as a cancellation too, and its second transport is closed; a second pass that fails while the run is not cancelled keeps its result, a failure, and its transport is closed once, at the end, on the run's own thread and inside its turn (both shown with transport doubles; the thread and the turn are asserted, and no injected fault proves them). After a backup, also one whose upload the server refused, no connection of the run is open. A transport that was closed opens no connection, and each of its later calls fails with a `MailException`: the check of the settings, and a first and a second upload to a folder that was open. A server that goes on sending whole lines and never ends its answer makes the upload fail at the limit for the answer, as a retry, and the next backup uploads the message (with the limit set to 1.5 s; the figure of 300 s is read in the code). An answer that comes in time is not cut off, although the upload as a whole takes longer than the limit (set to 4.5 s). Ten tests, added by bug record BUG-049 (its AC-1 to AC-4), which records which of them fail before the change. Not shown by a test of the app: anything on an encrypted connection, a blocked write, a full send buffer, a connect in flight, a reply that comes near the end of the grace, a cancel that falls early in a pass of the loop with real sockets (with a transport double that waits in the opening of a folder it is shown by `CancelBeforeUploadTest`, one test, which story U-088 added for bug record BUG-057, AC-1: the run uploads nothing), anything on a device. Seen only in probes outside the app, on desktop TLS: a close ends a read and a handshake on a connection that was encrypted from the start, and ends neither a blocked write there nor a read behind a full send buffer (CNTR-MODERNIZATION-007, its Rule 7, "What was shown" and known gap 1). On a device, in the check of bug record BUG-049 (a virtual device at API level 36, the owner's encrypted connection): backups with the fixed build ended in "Done", and a manual backup that was stopped four times ended as a cancellation within two seconds of the tap, each time without a cut call; that a close ends a read on Android's TLS was not run there (the same place, (d)). |
| **A message the mail server refuses (CNTR-MODERNIZATION-004 v8, Error Handling; CNTR-MODERNIZATION-007 v5, its Rule 6; CNTR-MODERNIZATION-006, Error Handling; CR-025)** | Shown by 47 tests in four classes, which story U-088 added (its AC-1 to AC-7): `RefusedKindsTest` (12 tests), `RefusedBackupResultTest` (20), `RefusalTextTest` (10) and `RefusedBackupScreenTest` (5). All passed in the build's end gate (1164 tests, 0 failures, 2 skipped). 31 of them failed on the version of the code that does nothing, and the 16 others, which pass there, each failed under one of the faults that the build put into the complete code one at a time; the story's implementation log names the run for each. A test stops at its first failing line, so a run proves one asserting line of it; a line that failed in no run has only passed, among them the cases for `INCOMING` and for `BROADCAST_INTENT`, the later attempts of the retry, of a `MANUAL` run and of the cap, the absent key and the size of the failure's data, and all but the first of the other failures on the screen. The two contracts have the whole list (CNTR-MODERNIZATION-004 v8, Error Handling, and CNTR-MODERNIZATION-007 v5, its Rule 6, each under "What was shown"). Two of the tests also assert the counts that a refused run publishes. Through the real worker, adapter and mail library, against a scripted server on the loopback address: after a refused SMS the MMS and the call-log entries of the run are stored, the refused SMS was offered once and no later SMS was offered, in a `MANUAL` and in a `REGULAR` run; the like in a `MANUAL` run for a refused MMS and for a refused call-log entry, for a run in which every kind is refused, and for a refusal that comes instead of the go-ahead; for a refused kind the watermark and the look-back record hold only what was stored; the next backup offers the held-back SMS and uploads nothing twice. Only a refusal lets a run go on: a connection that ends, a refused search for a stored message's id, a reply that cannot be read and a folder that cannot be opened end the run as before, with no other kind offered, and a connection that ends after a refusal decides the result. With a transport double that refuses by kind: a `MANUAL` run returns a failure with the reason `message_refused` at attempts 0, 2 and 5, whether the refusal is new or known; a quiet run of each of the three types with a new refusal asks for a retry at attempts 0 to 3, and a `REGULAR` run fails at attempts 4 and 64 with the reason `message_refused` in place of `backoff_cap_exceeded`; a quiet run of each type at attempt 0 whose refusal was known fails at once, and at attempt 1 it asks for a retry; a known refusal of one kind does not end the retries for a new refusal of another; a mark is written at a refusal, by a `MANUAL` run too, is removed for a kind that was gone through, also for one without rows and in a second pass, is kept for a kind that the limit per backup left out, and is forgotten by `clearLastSyncData()`, which Reset and the removal of the account call (that both call it is read); no mark keeps a kind out of a run; a refusal in a second pass ends as one in a first; a refused login after a refusal is `auth_failed`; a connection error after a refusal in a `MANUAL` run is a retry at attempt 0 and the failure `backoff_cap_exceeded` at attempt 4; a run that is cancelled after a refusal ends as a cancellation and keeps its mark, and a refusal that arrives in a cancelled run ends it as a cancellation and is not marked; the data of a `MANUAL` run's failure hold the reason, the kinds in order and the text of the first, and nothing else, and stay under 1,000 bytes with three kinds and a text of 200 characters of three bytes each; a refused call-log entry has no calendar entry. Through the port: the subtype, and the cases of the filter (two of them on the filter alone). From the view model through WorkManager's test library to the status row: the row names the kinds and gives the server's words character for character, or says that the server gave no reason; three other failed backups, a failure without data and a failed restore are shown as before (that every other failure is shown so is read: one comparison); a refused `MANUAL` backup of the real worker over a transport double ends after one attempt with the reason. Four of these follow working assumptions of story U-088 that the product owner has not answered: `BROADCAST_INTENT` as a quiet run (WA-3), the known refusal (WA-4), the connection error that decides (WA-5) and, on the screen, the kinds in brackets (WA-1); the two contracts say so at each place. Not shown by any of them: a refusal by a real mail server; anything on an encrypted connection or on a device (the owner's server refuses nothing); a text beyond Latin-1, or one sent as UTF-8, as a server sends it. |
| **One notification after a day of failed automatic backups (CNTR-MODERNIZATION-004 v9, Error Handling and Rule 4b; CNTR-MODERNIZATION-005, Error Handling; CR-026)** | Shown by 56 tests in three classes, which story U-089 added and which passed in its end gate (1220 tests, 0 failures, 2 skipped). 45 of them failed on the version of the code that does nothing, and each of the 56 failed under at least one of the 41 faults that the build put into the complete code one at a time; the story's implementation log names the runs. Which parts have only passed, and what was run or read outside the tests, is in CNTR-MODERNIZATION-004 v9, Error Handling, at the end of the bullet of this name. Each attempt is the real `BackupWorker.doWork()`, started as WorkManager starts it, with its type and its attempt number, over provider doubles and a transport double, under Robolectric at API 29; every time comes from a clock that the test sets, and no test waits. A failure is a `REGULAR` attempt whose one SMS the server refuses, which asks for a retry at attempt 1 and gives up at attempt 4, unless the test is about another failure; a complete backup is an attempt at attempt 0 that the server takes. `BackupFailureCountTest` (36 tests). The rule: after a first failure, attempts that give up every two hours and at 23 hours 59 minutes show nothing; the notification is shown when an attempt gives up at exactly 24 hours, and at 26 hours; further attempts that give up at 27 and at 50 hours do not post it again, nor does one after the owner has swiped it away; a complete backup at 20 hours begins the day anew, and after a complete backup a second day of failures is shown again; an attempt at 20 hours that stores an MMS and a call and is refused for the SMS ends no stretch; a first failure five days after the last complete backup shows nothing; an attempt that asks for a retry at 25 hours shows nothing; the first failure's time is written by one `commit()` and no `apply()` before the attempt returns, and a second worker posts from it (no process is ended); a stored time in the future becomes the current time and nothing is shown, and the note of a posted notification stays; an `INCOMING` failure and a `REGULAR` attempt that gives up share one stretch; a failure of a run during which auto backup is switched off and the switch-off is handled is not counted, and the count starts at the next failure after it is on again (the test calls the function that `App` calls). What counts, one test each, at attempt 0: a new refusal of an `INCOMING` backup, and of a `REGULAR` backup a known refusal, a connection error, a refused login, a missing permission and an unexpected exception. What does not count: an attempt that ends as a cancellation; a failure, and a success, that an attempt whose job is cancelled still returns; a failure of an attempt that ends while auto backup is off; a `MANUAL` attempt that gives up on a connection error and a refused `MANUAL` backup; an attempt of a backup that a broadcast started that gives up on a refusal; a failed Skip. A complete backup of each of the four types ends the stretch and removes the notification; a Skip and a run that ends because auto backup is off do not; `clearLastSyncData()` forgets the stretch and leaves the notification. `BackupFailureNotificationTest` (18 tests): title and text with three kinds switched on, of which the refused one shows its older time and the two others the time of the attempt that posts; with a kind that has no time; with a kind that was switched off after its last backup; with no kind switched on. The kinds' times after a `MANUAL` attempt that gave up on a refused SMS, after a complete backup under a limit per backup that queried the SMS only, after an attempt that will be retried, and after a complete backup and then `clearLastSyncData()`. That the notification and its public version hold none of six texts of the message, the server's reply, the folder, the owner and the reason; what a lock screen that hides private content is given; the activity, the immutability, the missing action and extras of the tap's intent, and auto-cancel; id, channel, "not ongoing" and "alert once". With the app's notifications switched off, and with the channel blocked, the attempt returns its failure, nothing is posted, one warning is logged and the stretch is not noted; once notifications are allowed the next attempt that gives up posts (once more at API 35). A post that throws a `SecurityException`, and one that throws another exception, leave the attempt's result as it was, log one warning and note nothing. `FailureNoticeSwitchOffTest` (2 tests), with a scheduler double: the settings event forgets the stretch and removes the notification while auto backup is off, and keeps both while it is on. Five things here follow working assumptions of story U-089 that the product owner has not answered: the text, the form and the channel (WA-1), nothing while the app may not post (WA-2), a backup that a broadcast started (WA-4), a complete manual backup that ends the stretch (WA-5), and, by having no test and no code, the setting "Notifications" (WA-3); the known refusal that gives up at attempt 0 rests on WA-4 of story U-088. Not shown by any of them: a restore; a refused permission to post, which under Robolectric does not change the platform's answer; a process that ends between two writes; two attempts, or an attempt and a settings event or Reset, at the same time; an attempt that another failure ended, which dates no kind; a failure before an attempt has begun its work; a kind that is switched on or off during a run; the notification below API 26, where no channel exists; what a locked screen shows, what an opened notification shows, that a tap removes a notification that is set to go at a tap, the channel's sound and a restart of the phone; a post by an attempt of the type `INCOMING`, and one after a connection error, a refused login, a missing permission or an unexpected exception; a complete backup that removes a notification without a stretch; a cancel that comes after the worker has asked its job; the accepted limits of the contract's bullet, but for what this row names; the notification on a device, which needs a stretch of a day (the story's device record says what was seen there of the count). |

### Public broadcast contract — ADB test (AC-4)

Instrumented test driving the real broadcast:
`adb shell am broadcast -a com.zegoggles.smssync.BACKUP` against the installed debug build; assert
a backup work item is enqueued (`getWorkInfosForUniqueWork` for the immediate/BROADCAST_INTENT
unique name shows an enqueued item). Verifies the public contract survives the migration.

### Resumable restore, no duplicates (AC-6)

Instrumented test: seed a restore of N messages; inject a fault that throws after committing K
(`< N`) rows but **before** checkpoint advance; simulate process death by re-initializing the test
WorkManager; let the worker re-execute. Assert: (a) the worker resumes from the persisted cursor;
(b) final SMS-provider row count == N — no duplicates from the K-row crash window, exercising the
verified `smsExists`/`callLogExists` dedup guards (`RestoreTask.java:259,280,308`); (c) the restore
reaches a terminal `SUCCEEDED` state.

### Removal verification (AC-5, Gate G3)

CI grep gate asserting zero matches for `com.firebase.jobdispatcher`, `AlarmManagerDriver`,
`SmsJobService`, and `extends AsyncTask` (in the service package). The `firebase-jobdispatcher`
dependency and the `maven.scijava.org` repository entry are removed from `build.gradle`
(verified present at lines 26-27); `androidx.work:work-runtime-ktx` is present.

### Parallel-run divergence check (pre-cutover confidence)

In a debug build with `CompositeScheduler` bound, drive each scheduling entry point and assert the
WorkManager-produced constraints / backoff / trigger match the legacy-produced equivalents. Logged
divergences outside the documented allow-list (none expected, since the source mapping is exact)
fail the check. This is the gate that justifies the binding flip and the documented rollback.

### Observability validation

Assert `scheduler.observe(jobKind)` emits the WorkManager-backed state transitions
(`ENQUEUED → RUNNING → SUCCEEDED/FAILED`) and that the worker's `setProgress` values surface to the
flow — replacing the Otto `App.post(BackupState)` / `@Subscribe` progress path verified in the
tasks and in the legacy `SmsJobService.backupStateChanged` (`SmsJobService.java:110-126`).
**Not met today (CR-018):** `observe()` is a stub and no test asserts these transitions
(CNTR-MODERNIZATION-004 v5, Known gap). Runs started on the screen are observed by `MainViewModel`
through WorkManager's `WorkInfo`.

## Integration Contracts

> This design introduces one new internal cross-component boundary (the `BackupScheduler` port,
> core ↔ app) and preserves one existing external boundary (the public BACKUP broadcast). The
> internal port boundary requires a CNTR artifact before stories referencing this design can be
> sprint-planned.

| Boundary | Producer | Consumer(s) | Contract Type | CNTR Artifact | Status |
|----------|----------|-------------|---------------|---------------|--------|
| `BackupScheduler` port (core) → `WorkManagerScheduler` (app) | core (port owner) | app adapter, broadcast/boot receivers, settings UI | service | CNTR-MODERNIZATION-005-scheduler (needed) | needed |
| `com.zegoggles.smssync.BACKUP` broadcast (external trigger) | third-party automation / app | broadcast receiver → `scheduler.scheduleImmediate()` | event | CNTR-MODERNIZATION-005-broadcast (needed) | needed |

### `BackupScheduler` port (operations)

| Operation | Semantics | Maps to |
|-----------|-----------|---------|
| `scheduleIncoming()` | delayed one-off, delay = `getIncomingTimeoutSecs()`, network per `isWifiOnly()` | unique `OneTimeWorkRequest` |
| `scheduleRegular()` | recurring backup, network per `isWifiOnly()`, exponential backoff (30s→300s); a non-positive interval ("Never") registers nothing and cancels `REGULAR`; a positive interval below 15 min is raised to 15 min | `enqueueUniquePeriodicWork(REGULAR, UPDATE)`; `CANCEL_AND_REENQUEUE` only when `UPDATE` fails (CR-017) |
| `scheduleContentTrigger()` | recurring content-URI observer over SMS (+ call-log when enabled), every supported level (minSdk 24) | `PeriodicWorkRequest` + content-URI triggers |
| `scheduleBootup()` | if `!isAutoBackupEnabled()` → `cancelAll()`; else registers the regular periodic backup as `scheduleRegular()` does, with the 60 s boot delay as the first-run delay of a new registration or of one that has not run yet; no one-off, no separate boot backup; "Never" registers nothing | the same periodic `REGULAR` request, `UPDATE` (fallback `CANCEL_AND_REENQUEUE`), `setInitialDelay(60 s)`. Translates both legacy branches: the old-scheduler branch restarted the recurring regular job 60 s after boot, the default branch kept the persisted job (`BackupJobs.java:91-95`) (CR-017) |
| `scheduleImmediate()` | immediate one-off, **no network constraint**, REPLACE | one-off, no delay, `Constraints.NONE` |
| `scheduleRestore(config)` | one-off restore; resumable via durable checkpoint (NEW) | unique `OneTimeWorkRequest` |
| `cancelAll()` | cancel regular (waiting or running) + content-trigger; not used when auto backup is switched off (CR-018) | `cancelUniqueWork(REGULAR)` + `cancelUniqueWork(CONTENT_TRIGGER)` |
| `cancelRegular()` | cancel periodic backup, waiting or running | `cancelUniqueWork(REGULAR)` |
| `cancelWaitingAutomatic()` | auto backup switched off: cancel the content trigger and every waiting `INCOMING` and `REGULAR` entry; a running one finishes, except one that still waits for its turn: if auto backup is off when its turn comes, it ends then (CNTR-MODERNIZATION-004 v6, Rules 4b and 9; CR-018, CR-020) | `cancelUniqueWork(CONTENT_TRIGGER)`; for `REGULAR` and `INCOMING` read the entries, then `cancelWorkById` for each waiting one |
| `cancel(jobKind)` | cancel running/pending job; structured-cancel the coroutine; clear retry | `cancelUniqueWork(name)` |
| `observe(jobKind): SchedulerObservable<SchedulerState>` | observable job state + progress (target; a stub today, CR-018) | `getWorkInfosForUniqueWork*` flow |

### Constraint + backoff configuration (value object, core)

| Field | Type / values | Source of truth (verified) |
|-------|---------------|----------------------------|
| `networkType` | `UNMETERED` (wifi-only) \| `CONNECTED` (any) \| `NONE` (immediate, manual; also the content-trigger observer, which is not backup work, CR-017) | `Preferences.isWifiOnly()`; `BROADCAST_INTENT → new int[0]` (`BackupJobs.java:197-199`) |
| `requiresCharging` | `Boolean`, default `false` | not enforced today (`jobConstraints` emits network only) |
| `backoffPolicy` | `EXPONENTIAL` | `RETRY_POLICY_EXPONENTIAL` (`:205`) |
| `initialBackoff` | `30s` | `newRetryStrategy(…, 30, 300)` initial (`:205`) |
| `maximumBackoff` | `300s` (cap, applied in the workers where a run asks for a retry; CR-018) | `newRetryStrategy(…, 30, 300)` maximum (`:205`) |
| `existingPolicy` | `REPLACE` (one-off); `UPDATE` (periodic: `REGULAR`, content trigger), `REGULAR` falling back to `CANCEL_AND_REENQUEUE` when `UPDATE` fails (CR-017) | `setReplaceCurrent(true)`, universal (`:188`) |
| `uniqueName` | per `BackupType` (`REGULAR`/`INCOMING`/`BROADCAST_INTENT`/`MANUAL`/`SKIP`) + `CONTENT_TRIGGER` (unique name and tag) + restore; the boot path uses `REGULAR`, because it registers the regular backup (CR-017) | `setTag(backupType.name())` (`:190`); `CONTENT_TRIGGER_TAG` (`:57`) |
| `incomingDelaySecs` | `getIncomingTimeoutSecs()` | `scheduleIncoming` (`:74-75`) |
| `bootDelaySecs` | `60` (`BOOT_BACKUP_DELAY`): the first-run delay of a `REGULAR` registration made at boot, or updated at boot before its first run (CR-017, CR-018) | `BackupJobs.java:56,92` |

**Binding invariants:** single-flight (REPLACE); constraint fidelity (network per type, immediate
unconstrained, charging never required); backoff fidelity (30s initial, 300s cap, exponential);
public broadcast contract honored. **One backup at a time:** a backup waits while another one is busy, in
order of arrival, and then runs; a restore and Skip are outside this rule (CNTR-MODERNIZATION-004 v6,
Rule 9; CR-020). **Cancellation:** structured — cancels the coroutine and clears
the scheduled retry; switching auto backup off is the exception, it cancels only what is waiting
(CNTR-MODERNIZATION-004 v5, Rule 4b), and an automatic run that waits for its turn ends when that comes,
if auto backup is off then (v6, Rule 4b; CR-020). A cancelled run reports a cancellation, not a failure. When a backup's job is cancelled, the worker closes its mail transport after a grace of 2 s in which the run's work may end by itself, so that an upload which the server confirms in that time is recorded and not cut, and a thread which then still waits for the mail server in a read or a TLS handshake ends and the turn is given back; a write that is blocked on an encrypted connection does not end, and a read on one whose send buffer is full ends only by its own 120 s (accepted limits); a mail error that the close produces is part of the cancellation (CNTR-MODERNIZATION-004 v7, Rule 9 and Error Handling; CR-023 and CR-024). A stop
by the system is not a cancel: the work runs again (CR-018). **Durability:** restore survives process death via WorkManager re-execution +
durable checkpoint; the existing `smsExists`/`callLogExists` write-seam guards guarantee no
duplicate rows.

### Contracts Needed (pre-sprint gate)

These boundaries do NOT yet have an approved CNTR-* artifact. They must be resolved by running
`/amp:create-contracts` before any story referencing this design can be approved for a sprint.

- [ ] CNTR needed: `BackupScheduler` port (core → app) — service contract; operations + constraint/backoff value object above.
- [ ] CNTR needed: `com.zegoggles.smssync.BACKUP` broadcast — external event contract; action string, receiver, intent-filter (exact receiver/filter to be grep-confirmed at contract authoring).

## Trade-offs

- **Single delay vs. flex window.** WorkManager periodic/one-off scheduling does not reproduce a
  JobDispatcher flex window — but the source uses a **degenerate** window (`executionWindow(s, s)`),
  so there is no flex behavior to lose. Net: no behavioral regression.
- **Backoff cap semantics.** Firebase's `(30, 300)` is an explicit initial+max pair. WorkManager
  expresses initial backoff directly and caps internally at a much larger ceiling; the 300s cap is
  re-imposed at the worker, at the point where a run asks for a retry: a run whose retry would wait
  longer ends as failed, and no start is refused (CR-018). Slightly more code. The delays up to the
  cap equal the legacy ones; whether the legacy scheduler went on retrying at 300s or gave up was
  not verified (BUG-030).
- **Otto coupling deferred to DES-007.** This design routes worker progress through the new
  observable channel rather than ripping out Otto here, keeping MU-005 focused on the scheduler
  spine. Risk: temporary dual presence of observable + Otto until DES-007 lands; mitigated by the
  worker emitting only through the new channel.

## Risks

| Risk | Severity | Mitigation |
|------|----------|------------|
| Public BACKUP broadcast breaks third-party automation | High | Preserve action/receiver/filter byte-for-byte; ADB broadcast test (AC-4); parallel-run before flip |
| Restore duplicates across crash window | High | Durable checkpoint + verified `smsExists`/`callLogExists` dedup guards; fault-injection test (AC-6) |
| Cutover sequencing (DES-001/003/REQ-001 not landed) | High | Hard predecessor gates; cutover blocked until all green |
| scijava removal breaks another consumer | Medium | Grep-confirm no remaining `firebase-jobdispatcher` consumer before removing the repo entry |
| Content-URI debounce regresses (backs up on every SMS) | Medium | Reproduce the two-stage trigger→delayed-follow-up; INV-4 test asserts the debounce delay |
| Misreading `(30,300)` as two strategies | Medium | Corrected in this design; INV-3 asserts initial=30s, cap=300s on one strategy |
| A one-time entry under a periodic unique name blocks `UPDATE` (WorkManager rejects the change of work type) silently, because the returned `Operation` is not read; the regular backup is then gone until WorkManager prunes the entry | Medium | The boot path never enqueues a one-off under `REGULAR`; `scheduleRegular()` and the boot path re-register with `CANCEL_AND_REENQUEUE` when `UPDATE` fails; tests with a one-time entry in `ENQUEUED` and in `CANCELLED` state (BUG-027 AC-3; CR-017) |
| The `CANCEL_AND_REENQUEUE` fallback replaces a healthy periodic registration after a storage or scheduling error inside WorkManager; its period starts again and a running backup is stopped | Low | Accepted: no message is lost, and any failed `UPDATE` must be repaired (CNTR-MODERNIZATION-004 v5, Rule 4; CR-018) |
| Stops by the system raise WorkManager's attempt count, so after four stops the first real mail failure of one-time work ends it without a retry | Low | Accepted (rulings 93 and 119): nothing confirmed is lost, and the next trigger continues above the watermark; no start is refused (CR-018) |
| A waiting backup starts between the reading of its state and its cancellation at the switch-off, and is stopped | Low | Accepted: WorkManager offers no atomic form; the run ends as a cancellation and cannot start again (Rule 4b; CR-018) |
| A backup whose thread is blocked in a call keeps every later backup waiting until that call returns (Rule 9) | Low | From bug record BUG-049 on (CNTR-MODERNIZATION-004 v7; CNTR-MODERNIZATION-007 v4, its Rule 7; CR-023), which takes the place of the limit that ruling 182 accepted: a cancel closes the run's mail transport, after a grace of 2 s in which the run's work may end by itself; a thread that then still waits for the mail server in a read or a TLS handshake returns, and the turn is free within 5 s. What stays, accepted by rulings 208 to 211 and 213 and numbered in Rule 9: a cancel does not end a write that is blocked on an encrypted connection, which is the app's default (the turn then stays taken until the operating system gives the connection up or the process ends, as before), nor a read on such a connection while its send buffer is full (that read ends by its own 120 s, and the thread that closes stays behind with the socket); a connection that is being opened (the 30 s for connecting, and a host-name lookup before them); the adapter's pause after it has created a folder (8 s); a close that waits at the end of a run, which nothing ends (in the probes an idle encrypted connection closed within a millisecond; with the desktop Java runtime's TLS a run's own close waited behind the close of a cancel that could not write its closing alert); a call outside the mail transport (no bound). Where a limit ends only with the process, the owner's remedy is to force-stop the app and to back up again. Without a cancel only the mail transport's time limits end the call, among them, new, 300 s for the server's answer; a write that the server does not take, a read under way on an encrypted or a compressed connection and a go-ahead that the server repeats are not bounded. The later backups are delayed, not lost. Note 2026-12-27 (CR-027): Rule 9 has eleven accepted limits; this row does not name (10), what can stop a run in the foreground, and (11): with WorkManager 2.12.0, on a phone with two cores, two blocked calls can hold up the cancel itself, and the 5 s count from when it is carried out. What stays open is held by bug records: BUG-056 (no watchdog for the calls that a close or a time limit does not end), BUG-057 (a cancel during the first message of a backup can leave a second copy) and BUG-052 (an MMS or a call-log entry of the same date that a cut upload leaves out) |

## Notes

This design corrects three misreadings that a summary-only reading would have introduced:
the `(30, 300)` retry pair is a single initial+max strategy (not backup-30 / restore-300); the
immediate/BROADCAST_INTENT job carries **no** network constraint; and the execution window is
degenerate (no 10% flex). All scheduling values are cited to verified source lines in
`BackupJobs.java`. The Otto-vs-greenrobot progress bus and the already-cursor-shaped
`RestoreConfig.currentRestoredItem` were likewise verified directly. Cross-cutting boundaries that
must be owned before sprint planning: the `BackupScheduler` CNTR and the BACKUP broadcast CNTR
(both listed as needed). Open verification items deferred to implementation planning: exact
BACKUP receiver class + manifest intent-filter, and the full set of `BackupJobs` external call
sites — both flagged inline as "scope assumed — not verified" rather than asserted.

Amended 2026-11-21 by CR-015: the pre-API-24 content-trigger fallback is retired by the minSdk 24 floor (REQ-MODERNIZATION-015, CR-011) and ruled not a behavioural break of CNTR-MODERNIZATION-004 (now v3). The INV-4 validation row now specifies the API 24 assertion. The code branch and the test follow in story S1 of DES-MODERNIZATION-014. Lines in ADR-005-A that name API 14 to 22 and the "AlarmManager fallback driver" row of the legacy-mechanism table under "WorkManager + CoroutineWorker: four mechanisms collapse to one, flipped once" describe WorkManager's own scheduler choice and the old floor as history and are not edited.

Amended 2026-11-21 by CR-017 (CNTR-MODERNIZATION-004 v4): (1) a regular schedule of "Never" (a non-positive interval) registers nothing and cancels `REGULAR`, and the `Trigger.NOW` mapping row is corrected (it applied only to the forced immediate job); (2) the boot path registers the regular periodic backup (`UPDATE`, fallback `CANCEL_AND_REENQUEUE`) instead of a one-time `REGULAR` backup, and the legacy-mechanism table, the lifetime row, the port table, the value-object rows and a new risk row say so; (3) `BackupTriggerWorker` is listed as a `@HiltWorker` (U-069) and the content-trigger observer as carrying no network constraint; (4) the SMS-received receiver is no longer described as an incoming path (product owner's decision, Record 20, ruling 56). The code reaches (1) and (2) with the story that fixes BUG-026 and BUG-027 and loses the receiver with the story of ruling 56; both are done (stories U-076 and U-077). The Design Validation rows for (1) and (2) name tests those stories add.

Amended 2026-12-22 by CR-018 (CNTR-MODERNIZATION-004 v5): (1) the 300s cap is applied where a run asks for a retry and never refuses a start (mapping row, INV-3 validation row, value object, trade-offs); story U-081 brings the code there; (2) switching auto backup off cancels waiting automatic backups and lets a running one finish (port block and table, a validation row, cancellation, risks); story U-083 brings the code there; (3) what a cancelled run reports (a validation row, cancellation), true in the code since story U-074; (4) `UPDATE` keeps the schedule of a registration only once it has run, and the fallback can replace a healthy registration (lifetime row, port table, value object, risks); (5) `observe()` is a stub, so "Observability validation" is not met. The branch-by-abstraction section, the parallel-run check and the component rows of `LegacyScheduler` and `CompositeScheduler` describe the migration; both classes are gone since the cutover. The caller notes on `BackupJobs`, the text of "Public broadcast contract preservation" and the open verification items describe the state before the cutover; the current callers are in the contract's caller note. The operation `scheduleManual` (v2 of the contract) belongs to DES-MODERNIZATION-012 and is not listed in the tables of this design.

Amended 2026-12-24 by CR-020 (CNTR-MODERNIZATION-004 v6): at most one backup reads, chooses and uploads at a time, and a second one waits for its turn (a validation row, the binding invariants, a risk row); an automatic run whose turn comes while auto backup is off ends without reading or connecting (the Rule 4b validation row, the port table, cancellation). Story U-086 brings the code there. No operation, constraint or policy of this design changes.

Amended 2026-12-25 by CR-023 (CNTR-MODERNIZATION-004 v7, CNTR-MODERNIZATION-007 v4): a cancelled backup closes its mail transport and, if its thread waits in a read or a TLS handshake, gives its turn back; a mail error in a cancelled backup is part of the cancellation; the mail server's answer has a time limit; what stays is stated as accepted limits (a validation row, cancellation in the binding invariants, the risk row on a blocked call). Corrected on the same day by CR-024, before any code had reached it: the close at a cancel comes after a grace of 2 s, a read behind a full send buffer on an encrypted connection is among the accepted limits, and the validation row names ten tests. Bug record BUG-049 brought the code there; it is done. No operation of the scheduler port and no constraint or policy of this design changes.

Amended 2026-12-26 by CR-025 (CNTR-MODERNIZATION-004 v8, CNTR-MODERNIZATION-007 v5; CNTR-MODERNIZATION-006 amended in place): after a refusal by the mail server, and only then, a backup run goes on with the other kinds of message; a `MANUAL` run that only refusals stopped fails at once with the server's reason, and every other run retries under INV-3 unless the refusal was already known (the INV-3 validation row; a new validation row). That a backup which another app started is one of these other runs rests on working assumption WA-3 of story U-088, and the exception for a known refusal on WA-4; both are open to the product owner. Story U-088 brought the code there; it is done. No operation of the scheduler port and no constraint or policy of this design changes by it.

Amended 2026-12-26 by CR-026 (CNTR-MODERNIZATION-004 v9; CNTR-MODERNIZATION-005 amended in place): the worker counts the failed attempts of automatic backups and posts one notification when they have failed for a day; a complete backup of any type ends the count, and the switch-off of auto backup forgets it (a new validation row). That a complete manual backup and one that a broadcast started end the count, and that a failed backup that a broadcast started is not counted, rests on the working assumptions WA-5 and WA-4 of story U-089, which are open to the product owner. Story U-089 brought the code there; it is done. No operation of the scheduler port and no constraint or policy of this design changes by it.

Amended 2026-12-27 by CR-027 (CNTR-MODERNIZATION-004 v9, amended in place), at the close of story U-073, which brought WorkManager 2.12.0: the validation row on one backup at a time speaks of the turn alone, and the risk row on a blocked call says that Rule 9 has eleven accepted limits. No operation of the scheduler port and no constraint or policy of this design changes by it.
