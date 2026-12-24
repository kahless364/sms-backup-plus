/*
 * Copyright (c) 2024 SMS Backup+
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.zegoggles.smssync.scheduler

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.work.*
import androidx.work.PeriodicWorkRequest
import com.zegoggles.smssync.Consts
import com.zegoggles.smssync.preferences.Preferences
import com.zegoggles.smssync.preferences.SecretStore
import com.zegoggles.smssync.service.BackupType
import com.zegoggles.smssync.service.BackupWorker
import com.zegoggles.smssync.service.RestoreWorker
import com.zegoggles.smssync.worker.BackupTriggerWorker
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.ExecutionException
import java.util.concurrent.Executor
import java.util.concurrent.Future
import java.util.concurrent.TimeUnit
import javax.inject.Inject

/**
 * WorkManager implementation of [BackupScheduler] — the sole production adapter since U-017.
 *
 * This adapter maps all port operations to [WorkRequest]s while preserving the four
 * invariants mandated by CNTR-MODERNIZATION-004:
 *
 * - **INV-1 single-flight**: [ExistingWorkPolicy.REPLACE] for one-off work;
 *   [ExistingPeriodicWorkPolicy.UPDATE] for periodic work (REGULAR, CONTENT_TRIGGER). REGULAR
 *   falls back to [ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE] only when its UPDATE fails
 *   (a one-time entry left under REGULAR by an earlier build). One work kind per unique name:
 *   the boot path registers the REGULAR periodic work and never enqueues a one-off under
 *   REGULAR (CNTR-MODERNIZATION-004 v4). Source: `setReplaceCurrent(true)` on every job in
 *   `BackupJobs.java:188`.
 *
 * - **INV-2 network constraints**: [NetworkType.UNMETERED] when [Preferences.isWifiOnly];
 *   [NetworkType.CONNECTED] otherwise; [Constraints.NONE] for BROADCAST_INTENT (no
 *   network constraint for immediate backup). Source: `jobConstraints()` in
 *   `BackupJobs.java:195-201`; `BROADCAST_INTENT -> new int[0]`.
 *
 * - **INV-3 backoff fidelity**: [BackoffPolicy.EXPONENTIAL], initial 30 seconds. Source:
 *   `newRetryStrategy(RETRY_POLICY_EXPONENTIAL, 30, 300)` at `BackupJobs.java:205`.
 *   **IMPORTANT SPLIT-RESPONSIBILITY**: WorkManager's internal [WorkRequest.MAX_BACKOFF_MILLIS]
 *   is ~5 hours, much larger than 300s. The 300s ceiling MUST be re-imposed at the worker
 *   layer, where a run asks for a retry (`retryOrGiveUp` in service/WorkerRetry.kt, U-081): it
 *   returns [ListenableWorker.Result.failure] instead when WorkManager would delay the retry by
 *   more than 300s, and it never refuses a start. This is not implementable here because the
 *   WorkManager API does not provide a cap parameter.
 *
 * - **INV-4 content-URI trigger**: [Constraints.Builder.addContentUriTrigger] with
 *   `triggerForDescendants = true`, on every supported level (minSdk 24; no version branch,
 *   CNTR-MODERNIZATION-004 v3). The two-stage debounce is preserved: the triggered
 *   [BackupTriggerWorker] enqueues a delayed [BackupWorker] rather than backing up directly.
 *   Source: `Trigger.contentUriTrigger(observedUris())` + `FLAG_NOTIFY_FOR_DESCENDANTS`
 *   at legacy BackupJobs.java:179,181; two-stage debounce preserved in BackupTriggerWorker.
 *
 * **Production binding**: this is the sole production BackupScheduler implementation (U-017).
 * LegacyScheduler, BackupJobs, and the legacy Firebase JobDispatcher classes have been deleted.
 *
 * **Unique work names**: [BackupType.name] for regular/incoming/immediate/manual/skip, plus
 * [CONTENT_TRIGGER_UNIQUE_NAME] for the content-trigger periodic work. The boot path has no
 * unique name of its own: it registers the REGULAR periodic work (no BOOT name is used).
 * Names must be stable across app restarts because WorkManager persists work by unique name.
 *
 * **WorkManager initialization**: App implements [Configuration.Provider] and provides
 * [HiltWorkerFactory] via [App.getWorkManagerConfiguration()] (U-024). Auto-initialization
 * is disabled in AndroidManifest.xml. WorkManager is initialized explicitly in App.onCreate().
 *
 * **Hilt binding** (U-048): `@Inject` constructor allows Hilt to construct this as the
 * `@Singleton` [BackupScheduler] without any manual instantiation. `SchedulerModule` binds
 * [BackupScheduler] → [WorkManagerScheduler] via `@Binds`.
 */
class WorkManagerScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val preferences: Preferences,
    private val secretStore: SecretStore
) : BackupScheduler {

    // -----------------------------------------------------------------------
    // Constants
    // -----------------------------------------------------------------------

    companion object {
        private const val TAG = "SMSBackup+"

        /** Stable unique-work name for the content-trigger periodic job. */
        const val CONTENT_TRIGGER_UNIQUE_NAME = "CONTENT_TRIGGER"

        /** Boot delay from BackupJobs.java:56 (BOOT_BACKUP_DELAY = 60 seconds). */
        private const val BOOT_BACKUP_DELAY_SECS = 60L

        /**
         * WorkManager backoff initial delay (seconds) matching
         * newRetryStrategy(RETRY_POLICY_EXPONENTIAL, 30, 300) at BackupJobs.java:205.
         */
        const val BACKOFF_INITIAL_SECS = 30L

        /**
         * Maximum effective backoff delay (seconds) — matches the cap parameter of
         * newRetryStrategy(RETRY_POLICY_EXPONENTIAL, 30, 300) at BackupJobs.java:205.
         * This cap MUST be re-imposed at the worker layer (U-015); the WorkManager API
         * does not accept a cap parameter. Declared here for documentation and test reference.
         */
        const val BACKOFF_MAX_SECS = 300L

        /**
         * Minimum interval for PeriodicWorkRequest is 15 minutes per WorkManager API.
         * A positive getRegularTimeoutSecs() below 15 minutes is raised to it. A non-positive
         * value means "Never" and registers nothing (CNTR-MODERNIZATION-004 v4, Rule 4a).
         */
        private val PERIODIC_MIN_INTERVAL_SECS = TimeUnit.MINUTES.toSeconds(15)
    }

    // -----------------------------------------------------------------------
    // Scheduling operations
    // -----------------------------------------------------------------------

    /**
     * Schedules a delayed one-off incoming backup.
     * INV-1: REPLACE; INV-2: UNMETERED or CONNECTED per isWifiOnly(); INV-3: EXPONENTIAL/30s.
     * Delay = [Preferences.getIncomingTimeoutSecs] seconds.
     * Returns null if autoBackupEnabled is false or timeout <= 0.
     *
     * U-054 (SE-002): returns null without enqueuing any work when
     * [SecretStore.isEncryptionDegraded] returns true. A degraded device must not enqueue
     * automatic backup work that would fail when credentials cannot be decrypted.
     */
    override fun scheduleIncoming(): ScheduledJob? {
        if (secretStore.isEncryptionDegraded()) {
            Log.w(TAG, "WorkManagerScheduler.scheduleIncoming: blocked — encryption degraded, credentials in plaintext")
            return null
        }
        val timeoutSecs = preferences.incomingTimeoutSecs
        if (!preferences.isAutoBackupEnabled || timeoutSecs <= 0) {
            Log.d(TAG, "WorkManagerScheduler.scheduleIncoming: skipped (autoBackup=" +
                    "${preferences.isAutoBackupEnabled}, timeout=$timeoutSecs)")
            return null
        }

        val request = OneTimeWorkRequest.Builder(BackupWorker::class.java)
            .setConstraints(networkConstraints(BackupType.INCOMING))
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, BACKOFF_INITIAL_SECS, TimeUnit.SECONDS)
            .setInitialDelay(timeoutSecs.toLong(), TimeUnit.SECONDS)
            .addTag(BackupType.INCOMING.name)
            .build()

        WorkManager.getInstance(context)
            .enqueueUniqueWork(BackupType.INCOMING.name, ExistingWorkPolicy.REPLACE, request)

        Log.d(TAG, "WorkManagerScheduler.scheduleIncoming: enqueued INCOMING with " +
                "delay=${timeoutSecs}s, network=${constraintDescription(BackupType.INCOMING)}")
        return ScheduledJob(BackupType.INCOMING.name, "WorkManagerScheduler:INCOMING @ ${timeoutSecs}s")
    }

    /**
     * Registers the recurring regular backup (unique name and tag REGULAR, a periodic BackupWorker).
     * INV-1: [ExistingPeriodicWorkPolicy.UPDATE] on the stable unique name; only when that UPDATE
     * fails (a one-time entry under REGULAR left by an earlier build) is the same request
     * re-registered with [ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE].
     * INV-2: UNMETERED or CONNECTED; INV-3: EXPONENTIAL/30s.
     * Interval = [Preferences.getRegularTimeoutSecs] seconds; a positive value below 15 minutes is
     * raised to 15 minutes (the WorkManager minimum). A non-positive value ("Never" is -1; 0 too)
     * registers nothing, cancels REGULAR and returns null (CNTR-MODERNIZATION-004 v4, Rule 4a;
     * the legacy `inSeconds > 0` rule, BackupJobs.java:132).
     * Returns null if autoBackupEnabled is false (nothing is cancelled then).
     *
     * U-054 (SE-002): returns null without enqueuing any work when
     * [SecretStore.isEncryptionDegraded] returns true. A degraded device must not enqueue
     * automatic backup work that would fail when credentials cannot be decrypted.
     */
    override fun scheduleRegular(): ScheduledJob? {
        if (secretStore.isEncryptionDegraded()) {
            Log.w(TAG, "WorkManagerScheduler.scheduleRegular: blocked — encryption degraded, credentials in plaintext")
            return null
        }
        if (!preferences.isAutoBackupEnabled) {
            Log.d(TAG, "WorkManagerScheduler.scheduleRegular: skipped (autoBackup disabled)")
            return null
        }
        return registerRegular("scheduleRegular", 0L)
    }

    /**
     * Schedules the content-URI observer over the SMS provider (and call-log when enabled).
     *
     * Uses [Constraints.Builder.addContentUriTrigger] with triggerForDescendants=true. Every
     * supported level (minSdk 24) has content-URI triggers, so there is no version branch
     * (CNTR-MODERNIZATION-004 v3, INV-4).
     *
     * INV-4: two-stage debounce — the triggered [BackupTriggerWorker] enqueues a delayed
     * incoming backup rather than backing up directly.
     *
     * U-054 (SE-002): returns null without enqueuing any work when
     * [SecretStore.isEncryptionDegraded] returns true. A degraded device must not enqueue
     * automatic backup work that would fail when credentials cannot be decrypted.
     */
    override fun scheduleContentTrigger(): ScheduledJob? {
        if (secretStore.isEncryptionDegraded()) {
            Log.w(TAG, "WorkManagerScheduler.scheduleContentTrigger: blocked — encryption degraded, credentials in plaintext")
            return null
        }

        val constraintsBuilder = Constraints.Builder()
            .addContentUriTrigger(Consts.SMS_PROVIDER, true)

        if (preferences.dataTypePreferences.isBackupEnabled(com.zegoggles.smssync.mail.DataType.CALLLOG)
            && preferences.isCallLogBackupAfterCallEnabled()) {
            constraintsBuilder.addContentUriTrigger(Consts.CALLLOG_PROVIDER, true)
        }

        val request = PeriodicWorkRequest.Builder(
            BackupTriggerWorker::class.java,
            PERIODIC_MIN_INTERVAL_SECS,
            TimeUnit.SECONDS
        )
            .setConstraints(constraintsBuilder.build())
            .addTag(CONTENT_TRIGGER_UNIQUE_NAME)
            .build()

        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(
                CONTENT_TRIGGER_UNIQUE_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                request
            )

        Log.d(TAG, "WorkManagerScheduler.scheduleContentTrigger: enqueued CONTENT_TRIGGER")
        return ScheduledJob(CONTENT_TRIGGER_UNIQUE_NAME, "WorkManagerScheduler:CONTENT_TRIGGER")
    }

    /**
     * Keeps the regular backup registered on device boot (CNTR-MODERNIZATION-004 v4, Rule 4).
     * If !isAutoBackupEnabled: cancels all; returns null.
     * Otherwise registers the regular periodic backup exactly as [scheduleRegular] does (the same
     * REGULAR request, UPDATE, the CANCEL_AND_REENQUEUE fallback, the same "Never" rule), with
     * BOOT_BACKUP_DELAY (60s) as the first-run delay of a new registration. UPDATE keeps an
     * existing registration (its id; its schedule once it has run) and does not cancel a running
     * regular backup. It never enqueues a one-time REGULAR work and starts no separate boot
     * backup. "Never" (a non-positive interval) registers nothing, cancels REGULAR and returns
     * null.
     * Source: BackupJobs.java:86-97, both branches: the old-scheduler branch restarted the
     * recurring regular job 60s after boot, the default branch kept the persisted job;
     * BOOT_BACKUP_DELAY = 60 (line 56).
     *
     * U-054 (SE-002): returns null without enqueuing any work when
     * [SecretStore.isEncryptionDegraded] returns true. A degraded device must not enqueue
     * automatic backup work that would fail when credentials cannot be decrypted.
     */
    override fun scheduleBootup(): ScheduledJob? {
        if (secretStore.isEncryptionDegraded()) {
            Log.w(TAG, "WorkManagerScheduler.scheduleBootup: blocked — encryption degraded, credentials in plaintext")
            return null
        }
        if (!preferences.isAutoBackupEnabled) {
            Log.d(TAG, "WorkManagerScheduler.scheduleBootup: autoBackup disabled, cancelling all")
            cancelAll()
            return null
        }
        return registerRegular("scheduleBootup", BOOT_BACKUP_DELAY_SECS)
    }

    /**
     * The one registration path of the regular backup, shared by [scheduleRegular] (no delay) and
     * [scheduleBootup] ([BOOT_BACKUP_DELAY_SECS]); the caller's gates (encryption degraded, auto
     * backup) have run before. A non-positive interval ("Never") registers nothing, cancels
     * REGULAR and returns null (Rule 4a). Otherwise it builds the periodic REGULAR request and
     * enqueues it with UPDATE without waiting for the result: [onRegularUpdateResult] reads the
     * result when it completes, so the caller's thread (the boot receiver's main thread) never
     * blocks.
     */
    private fun registerRegular(caller: String, initialDelaySecs: Long): ScheduledJob? {
        val regularSecs = preferences.regularTimeoutSecs
        if (regularSecs <= 0) {
            Log.d(TAG, "WorkManagerScheduler.$caller: skipped (regular schedule is Never, " +
                    "regularTimeoutSecs=$regularSecs); cancelling REGULAR")
            cancelRegular()
            return null
        }

        val intervalSecs = maxOf(regularSecs.toLong(), PERIODIC_MIN_INTERVAL_SECS)

        val builder = PeriodicWorkRequest.Builder(
            BackupWorker::class.java,
            intervalSecs,
            TimeUnit.SECONDS
        )
            .setConstraints(networkConstraints(BackupType.REGULAR))
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, BACKOFF_INITIAL_SECS, TimeUnit.SECONDS)
            .addTag(BackupType.REGULAR.name)
        if (initialDelaySecs > 0) {
            builder.setInitialDelay(initialDelaySecs, TimeUnit.SECONDS)
        }
        val request = builder.build()

        val result = WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(
                BackupType.REGULAR.name,
                ExistingPeriodicWorkPolicy.UPDATE,
                request
            )
            .result

        Log.d(TAG, "WorkManagerScheduler.$caller: registered REGULAR (UPDATE) with " +
                "interval=${intervalSecs}s, firstRunDelay=${initialDelaySecs}s, " +
                "network=${constraintDescription(BackupType.REGULAR)}")
        result.addListener({ onRegularUpdateResult(caller, result, request) }, Executor { it.run() })
        return ScheduledJob(BackupType.REGULAR.name, "WorkManagerScheduler:REGULAR @ ${intervalSecs}s")
    }

    /**
     * Listener on the result of the REGULAR UPDATE. It runs on the thread that completes the
     * result, or at once when the result is already complete; the result is complete when it
     * runs, so get() does not block. On success it does nothing. On failure (the expected cause:
     * a one-time entry under REGULAR left by an earlier build, whose work type UPDATE may not
     * change) it reads the three gates again. If they still allow the registration, it logs one
     * warning and re-registers the same request with CANCEL_AND_REENQUEUE, which deletes every
     * entry under REGULAR and inserts the periodic one; otherwise it logs that it did not. The result
     * of that second enqueue is only logged ([logFailedReRegistration]), so there is no loop.
     */
    private fun onRegularUpdateResult(caller: String, result: Future<*>, request: PeriodicWorkRequest) {
        val failure = failureOf(result) ?: return
        val degraded = secretStore.isEncryptionDegraded()
        val autoBackup = preferences.isAutoBackupEnabled
        val regularSecs = preferences.regularTimeoutSecs
        if (degraded || !autoBackup || regularSecs <= 0) {
            Log.w(TAG, "WorkManagerScheduler.$caller: UPDATE failed on REGULAR " +
                    "(${failure.javaClass.simpleName}); not re-registered, a gate closed " +
                    "(degraded=$degraded, autoBackup=$autoBackup, regularTimeoutSecs=$regularSecs)")
            return
        }
        Log.w(TAG, "WorkManagerScheduler.$caller: UPDATE failed on REGULAR " +
                "(${failure.javaClass.simpleName}: ${failure.message}); re-registering with CANCEL_AND_REENQUEUE")
        val retry = WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(
                BackupType.REGULAR.name,
                ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE,
                request
            )
            .result
        retry.addListener({ logFailedReRegistration(caller, retry) }, Executor { it.run() })
    }

    /**
     * Listener on the result of the fallback's own enqueue: it only logs. WorkManager 2.9.1 writes no
     * line when that enqueue fails (it only fails the operation), and the regular backup may then be
     * gone until the next boot or settings event. The line names the failure's class, not its text.
     */
    private fun logFailedReRegistration(caller: String, result: Future<*>) {
        val failure = failureOf(result) ?: return
        Log.w(TAG, "WorkManagerScheduler.$caller: re-registration of REGULAR failed " +
                "(${failure.javaClass.simpleName}); the regular backup may not be registered")
    }

    /** The failure of a completed operation result, or null when it succeeded. Never waits. */
    private fun failureOf(result: Future<*>): Throwable? = try {
        result.get()
        null
    } catch (e: ExecutionException) {
        e.cause ?: e
    } catch (e: Exception) {
        e
    }

    /**
     * Schedules an immediate one-off backup with NO network constraint.
     * INV-1: REPLACE; INV-2: Constraints.NONE (no network for BROADCAST_INTENT).
     * Source: BackupJobs.java:99; jobConstraints BROADCAST_INTENT returns new int[0] (line 197).
     *
     * IMPORTANT: Constraints.NONE means NetworkType.NOT_REQUIRED — not CONNECTED.
     * Using CONNECTED would defer backups on devices without active connectivity at trigger
     * time, breaking Tasker / third-party automation that sends the BACKUP broadcast.
     *
     * U-054 (SE-002): returns null without enqueuing any work when
     * [SecretStore.isEncryptionDegraded] returns true. This gates the CNTR-MODERNIZATION-005
     * broadcast path (BackupBroadcastReceiver → scheduleImmediate) so that a Tasker-triggered
     * or 3rd-party backup on a degraded device is silently blocked rather than silently
     * transmitting credentials that remain in plaintext on disk.
     */
    override fun scheduleImmediate(): ScheduledJob? {
        if (secretStore.isEncryptionDegraded()) {
            Log.w(TAG, "WorkManagerScheduler.scheduleImmediate: blocked — encryption degraded, credentials in plaintext")
            return null
        }

        val request = OneTimeWorkRequest.Builder(BackupWorker::class.java)
            .setConstraints(Constraints.NONE)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, BACKOFF_INITIAL_SECS, TimeUnit.SECONDS)
            .addTag(BackupType.BROADCAST_INTENT.name)
            .build()

        WorkManager.getInstance(context)
            .enqueueUniqueWork(BackupType.BROADCAST_INTENT.name, ExistingWorkPolicy.REPLACE, request)

        Log.d(TAG, "WorkManagerScheduler.scheduleImmediate: enqueued BROADCAST_INTENT with Constraints.NONE")
        return ScheduledJob(BackupType.BROADCAST_INTENT.name, "WorkManagerScheduler:BROADCAST_INTENT immediate")
    }

    /**
     * Schedules an immediate one-off manual backup carrying the engine [BackupType].
     *
     * U-031 / CNTR-MODERNIZATION-004 v2 (Validation Rule 8): dispatches manual backup/skip from
     * [SmsBackupService]. Preserves MANUAL vs SKIP semantics by tagging with [BackupType.name],
     * so [BackupWorker.inferBackupType] resolves the correct type.
     *
     * Constraint-identical to [scheduleImmediate] (Constraints.NONE, REPLACE, EXPONENTIAL/30s)
     * but unique-work name = backupType.name() ("MANUAL" / "SKIP") — distinct from
     * "BROADCAST_INTENT", so manual and automation-broadcast runs do NOT replace each other.
     *
     * Accepts only [BackupType.MANUAL] or [BackupType.SKIP]; other values are contract violations.
     *
     * INV-1: REPLACE; INV-2: Constraints.NONE; INV-3: EXPONENTIAL/30s; INV unique-name: distinct.
     *
     * U-054 (SE-002): returns null without enqueuing any work when
     * [SecretStore.isEncryptionDegraded] returns true. The ViewModel caller (MainViewModel)
     * handles the null result by emitting a degraded-error [BackupState] to [SyncStateRepository].
     */
    override fun scheduleManual(backupType: BackupType): ScheduledJob? {
        require(backupType == BackupType.MANUAL || backupType == BackupType.SKIP) {
            "scheduleManual accepts only MANUAL or SKIP, got $backupType"
        }
        if (secretStore.isEncryptionDegraded()) {
            Log.w(TAG, "WorkManagerScheduler.scheduleManual: blocked — encryption degraded, credentials in plaintext")
            return null
        }

        val request = OneTimeWorkRequest.Builder(BackupWorker::class.java)
            .setConstraints(Constraints.NONE)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, BACKOFF_INITIAL_SECS, TimeUnit.SECONDS)
            .addTag(backupType.name)
            .build()

        WorkManager.getInstance(context)
            .enqueueUniqueWork(backupType.name, ExistingWorkPolicy.REPLACE, request)

        Log.d(TAG, "WorkManagerScheduler.scheduleManual: enqueued ${backupType.name} with Constraints.NONE")
        return ScheduledJob(backupType.name, "WorkManagerScheduler:${backupType.name} manual")
    }

    /**
     * Schedules a one-off restore job backed by [RestoreWorker].
     *
     * The full durable-checkpoint implementation (persist cursor after each insert,
     * resume from checkpointKey on re-execution) is U-016. This implementation enqueues
     * the real [RestoreWorker] so the restore executes via WorkManager; U-016 adds
     * durability/resumability on top without changing this enqueue call.
     *
     * INV-1: REPLACE semantics via [ExistingWorkPolicy.REPLACE].
     * No network constraint for restore (restore is user-initiated, not background-triggered).
     *
     * U-054 (SE-002): returns null without enqueuing any work when
     * [SecretStore.isEncryptionDegraded] returns true. Restore requires IMAP credentials;
     * credentials in plaintext must not be used to initiate a credentialed IMAP session.
     * The ViewModel caller (MainViewModel.startRestore) gates the restore path separately,
     * but this ensures the scheduler layer is also protected (defense-in-depth).
     */
    override fun scheduleRestore(config: RestoreSchedulerConfig): ScheduledJob? {
        if (secretStore.isEncryptionDegraded()) {
            Log.w(TAG, "WorkManagerScheduler.scheduleRestore: blocked — encryption degraded, credentials in plaintext")
            return null
        }
        val request = OneTimeWorkRequest.Builder(RestoreWorker::class.java)
            .setConstraints(Constraints.NONE)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, BACKOFF_INITIAL_SECS, TimeUnit.SECONDS)
            .addTag(config.uniqueName)
            .build()

        WorkManager.getInstance(context)
            .enqueueUniqueWork(config.uniqueName, ExistingWorkPolicy.REPLACE, request)

        Log.d(TAG, "WorkManagerScheduler.scheduleRestore: enqueued RestoreWorker for ${config.uniqueName}")
        return ScheduledJob(config.uniqueName, "WorkManagerScheduler:restore(${config.uniqueName})")
    }

    // -----------------------------------------------------------------------
    // Cancellation operations
    // -----------------------------------------------------------------------

    /** Cancels both the periodic backup job and the content-trigger job. */
    override fun cancelAll() {
        cancelRegular()
        WorkManager.getInstance(context).cancelUniqueWork(CONTENT_TRIGGER_UNIQUE_NAME)
        Log.d(TAG, "WorkManagerScheduler.cancelAll: cancelled REGULAR + CONTENT_TRIGGER")
    }

    /** Cancels the periodic backup job only. */
    override fun cancelRegular() {
        WorkManager.getInstance(context).cancelUniqueWork(BackupType.REGULAR.name)
        Log.d(TAG, "WorkManagerScheduler.cancelRegular: cancelled REGULAR")
    }

    /**
     * Auto backup was switched off (CNTR-MODERNIZATION-004 v5, Rule 4b; U-083): cancels the content
     * trigger and every REGULAR and INCOMING entry that waits, and leaves a running one.
     *
     * WorkManager has no call that cancels only what is not running: cancelUniqueWork and
     * cancelWorkById both stop a running worker. So the state of each entry is read first and a
     * waiting one is cancelled by its id. The state arrives on WorkManager's task thread through a
     * listener; nothing here blocks the caller, which is the main thread.
     *
     * A backup can start between the reading and the cancel. It started after the setting was
     * stored, so [BackupWorker] ends it at once anyway; a run that has passed that check was already
     * RUNNING when its state was read, and is left. [BackupWorker] also ends the later starts of a
     * run left here (the next period, a retry).
     */
    override fun cancelWaitingAutomatic() {
        val workManager = WorkManager.getInstance(context)
        workManager.cancelUniqueWork(CONTENT_TRIGGER_UNIQUE_NAME)
        for (name in listOf(BackupType.REGULAR.name, BackupType.INCOMING.name)) {
            val entries = workManager.getWorkInfosForUniqueWork(name)
            entries.addListener({ cancelWaitingEntries(workManager, name, entries) }, Executor { it.run() })
        }
    }

    /** Listener on the entries of one unique name: [entries] is complete, so get() does not wait. */
    private fun cancelWaitingEntries(workManager: WorkManager, name: String, entries: Future<out List<WorkInfo>>) {
        val failure = failureOf(entries)
        if (failure != null) {
            Log.w(TAG, "WorkManagerScheduler: auto backup is off, $name: state not readable " +
                    "(${failure.javaClass.simpleName}); nothing cancelled, a later start ends at once")
            return
        }
        val infos = entries.get()
        val waiting = infos.filter { it.state == WorkInfo.State.ENQUEUED || it.state == WorkInfo.State.BLOCKED }
        waiting.forEach { workManager.cancelWorkById(it.id) }
        val running = infos.count { it.state == WorkInfo.State.RUNNING }
        Log.d(TAG, "WorkManagerScheduler: auto backup is off, $name: cancelled ${waiting.size} waiting, left $running running")
    }

    /** Single-flight cancellation by job kind. */
    override fun cancel(jobKind: BackupType) {
        // U-031: MANUAL and SKIP use backupType.name() as unique-work names (distinct from
        // BROADCAST_INTENT). Cancel the correct unique-work name for each type.
        val uniqueName = when (jobKind) {
            BackupType.REGULAR -> BackupType.REGULAR.name
            BackupType.INCOMING -> BackupType.INCOMING.name
            BackupType.BROADCAST_INTENT -> BackupType.BROADCAST_INTENT.name
            BackupType.MANUAL -> BackupType.MANUAL.name
            BackupType.SKIP -> BackupType.SKIP.name
            else -> {
                Log.d(TAG, "WorkManagerScheduler.cancel($jobKind): no unique-work mapping; no-op")
                return
            }
        }
        WorkManager.getInstance(context).cancelUniqueWork(uniqueName)
        Log.d(TAG, "WorkManagerScheduler.cancel($jobKind): cancelled $uniqueName")
    }

    // -----------------------------------------------------------------------
    // Observability
    // -----------------------------------------------------------------------

    /**
     * Returns a [SchedulerObservable] carrying a static [SchedulerState.Enqueued] value.
     *
     * U-050 AR-005: The "until U-020 lands" comment is removed — U-020 (Otto→StateFlow)
     * has landed. The method is retained in the interface contract ([BackupScheduler.observe])
     * for API stability; no production caller currently invokes it (WorkInfo observation is
     * handled by [MainViewModel] via [WorkManager.getWorkInfosForUniqueWorkFlow] directly).
     * This implementation returns a stable non-null observable; a live WorkInfo-backed
     * implementation can be substituted if a caller is added.
     */
    override fun observe(jobKind: BackupType): SchedulerObservable<SchedulerState> {
        return SchedulerObservable(SchedulerState.Enqueued)
    }

    // -----------------------------------------------------------------------
    // Helpers
    // -----------------------------------------------------------------------

    /**
     * Builds [Constraints] for a given [BackupType].
     *
     * INV-2: BROADCAST_INTENT → Constraints.NONE (no network).
     * All other types: UNMETERED when isWifiOnly, CONNECTED otherwise.
     * requiresCharging: NEVER set (no charging constraint anywhere in legacy jobConstraints).
     */
    private fun networkConstraints(backupType: BackupType): Constraints {
        return when (backupType) {
            BackupType.BROADCAST_INTENT -> Constraints.NONE
            else -> Constraints.Builder()
                .setRequiredNetworkType(
                    if (preferences.isWifiOnly) NetworkType.UNMETERED
                    else NetworkType.CONNECTED
                )
                .build()
        }
    }

    private fun constraintDescription(backupType: BackupType): String {
        return when (backupType) {
            BackupType.BROADCAST_INTENT -> "NONE"
            else -> if (preferences.isWifiOnly) "UNMETERED" else "CONNECTED"
        }
    }
}
