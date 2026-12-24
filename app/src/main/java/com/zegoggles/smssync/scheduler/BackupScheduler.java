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
package com.zegoggles.smssync.scheduler;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.zegoggles.smssync.service.BackupType;

/**
 * Hexagonal port — the single scheduling boundary between caller code and the
 * background-execution mechanism in SMS Backup+.
 * <p>
 * <strong>No Android scheduler types appear in any method signature.</strong>
 * No {@code com.firebase.*}, {@code androidx.work.*}, {@code android.app.AlarmManager},
 * {@code Constraints}, {@code WorkRequest}, or {@code BackoffPolicy} types appear
 * here. Android-specific construction lives entirely in the adapters
 * ({@code WorkManagerScheduler}).
 * <p>
 * All call sites (BackupBroadcastReceiver, BootReceiver,
 * SmsBackupService, App) are routed through this port.
 * U-017: binding flipped from LegacyScheduler to WorkManagerScheduler (Gate G3).
 * <p>
 * <strong>Contract: CNTR-MODERNIZATION-004 v5</strong> — all eleven operations below,
 * the {@link ScheduledJob} return type, and the {@link SchedulerObservable} observable
 * state surface are binding clauses of that contract.
 */
public interface BackupScheduler {

    // -----------------------------------------------------------------------
    // Scheduling operations
    // -----------------------------------------------------------------------

    /**
     * Schedules a delayed one-off backup triggered by an incoming SMS.
     * <p>
     * Delay = {@code Preferences.getIncomingTimeoutSecs()}; network constraint per
     * {@code isWifiOnly()}; REPLACE semantics. Returns {@code null} if auto-backup is
     * disabled or the timeout is ≤ 0.
     *
     * @return the enqueued job, or {@code null} if nothing was scheduled
     */
    @Nullable
    ScheduledJob scheduleIncoming();

    /**
     * Schedules a recurring automatic backup.
     * <p>
     * Network constraint per {@code isWifiOnly()}; exponential backoff (30 s initial,
     * 300 s cap); UPDATE on a stable unique name, re-registered (cancel and re-enqueue) only
     * when that update fails. Interval = {@code getRegularTimeoutSecs()}; a positive value
     * below 15 minutes is raised to 15 minutes. A non-positive value ("Never") registers
     * nothing, cancels an existing regular backup and returns {@code null}
     * (CNTR-MODERNIZATION-004 v4, Rule 4a). Returns {@code null} if auto-backup is disabled.
     *
     * @return the enqueued job, or {@code null} if not scheduled ("Never", auto-backup
     *         disabled, or encryption degraded)
     */
    @Nullable
    ScheduledJob scheduleRegular();

    /**
     * Schedules a recurring content-URI observer over the SMS provider (and the
     * call-log URI when call-log backup is enabled and
     * {@code isCallLogBackupAfterCallEnabled()}).
     * <p>
     * Every supported level (minSdk 24) has content-URI triggers, so this call carries no
     * version condition (CNTR-MODERNIZATION-004 v3, INV-4).
     *
     * @return the enqueued job, or {@code null} if the adapter does not schedule it (today:
     *         when encryption is degraded, U-054)
     */
    @Nullable
    ScheduledJob scheduleContentTrigger();

    /**
     * Keeps the regular backup registered on device boot.
     * <p>
     * If {@code !isAutoBackupEnabled()}: calls {@link #cancelAll()} and returns
     * {@code null}. Otherwise registers the regular recurring backup exactly as
     * {@link #scheduleRegular()} does, with the 60-second boot delay as the first-run delay of
     * a new registration. An existing registration is kept (its schedule once it has run), and
     * a running regular backup is not cancelled. A registration that has not run yet gets a new
     * first run, 60 seconds after it was first registered. When WorkManager reports a storage or
     * scheduling error, the registration is replaced as a one-off left by an earlier build is,
     * also a healthy or a running one, and its period starts again. It never schedules a one-off
     * regular backup and starts no separate boot backup. A regular schedule of "Never" (a
     * non-positive interval) registers nothing, cancels an existing regular backup and returns
     * {@code null} (CNTR-MODERNIZATION-004 v5, Rule 4). Legacy source:
     * {@code BackupJobs.java:86-97}, both branches.
     *
     * @return the registered job, or {@code null} ("Never", auto-backup disabled, or
     *         encryption degraded)
     */
    @Nullable
    ScheduledJob scheduleBootup();

    /**
     * Schedules an immediate one-off backup with no network constraint.
     * <p>
     * Triggered by the {@code com.zegoggles.smssync.BACKUP} broadcast intent
     * (CNTR-MODERNIZATION-005). {@code BackupType.BROADCAST_INTENT}; REPLACE; no delay;
     * no network constraint ({@code Constraints.NONE} in the WorkManager adapter).
     *
     * @return the enqueued job, or {@code null}
     */
    @Nullable
    ScheduledJob scheduleImmediate();

    /**
     * Schedules an immediate one-off manual backup carrying the engine {@link BackupType}.
     * <p>
     * U-031 / CNTR-MODERNIZATION-004 v2 (Validation Rule 8): dispatches the manual backup
     * or skip initiated from {@code SmsBackupService} (originally from {@code MainActivity}).
     * Preserves {@code MANUAL} vs {@code SKIP} semantics (notification, foreground, early-return
     * path) by tagging the worker with {@code backupType.name()}, so
     * {@code BackupWorker.inferBackupType()} resolves the correct type.
     * <p>
     * Constraint-identical to {@link #scheduleImmediate()} ({@code Constraints.NONE},
     * {@code REPLACE}, {@code EXPONENTIAL}/30s, no delay) but uses
     * {@code backupType.name()} as the unique-work name — distinct from
     * {@code "BROADCAST_INTENT"} so a manual run and an automation-broadcast run do NOT
     * replace each other.
     * <p>
     * Accepts only {@link BackupType#MANUAL} or {@link BackupType#SKIP}; passing any
     * other type is a contract violation.
     *
     * @param backupType {@link BackupType#MANUAL} or {@link BackupType#SKIP}
     * @return the enqueued job, or {@code null}
     */
    @Nullable
    ScheduledJob scheduleManual(@NonNull BackupType backupType);

    /**
     * Schedules a one-off restore job.
     * <p>
     * New capability — there is no restore scheduler in the current source. The
     * {@link LegacyScheduler} stub returns {@code null} with a log message; callers
     * must not crash when this returns {@code null}. The full implementation arrives
     * in U-014 / U-016.
     *
     * @param config restore configuration carrying the unique-work identity and
     *               durable checkpoint key
     * @return the enqueued job, or {@code null} if the adapter does not support it yet
     */
    @Nullable
    ScheduledJob scheduleRestore(@NonNull RestoreSchedulerConfig config);

    // -----------------------------------------------------------------------
    // Cancellation operations
    // -----------------------------------------------------------------------

    /**
     * Cancels all scheduled jobs (equivalent to {@link #cancelRegular()} plus cancel
     * of the content-trigger job). It also stops a running regular backup, and it does not touch
     * a waiting incoming one; switching auto backup off uses {@link #cancelWaitingAutomatic()}.
     */
    void cancelAll();

    /**
     * Cancels the periodic backup job only.
     */
    void cancelRegular();

    /**
     * Cancels the content-trigger job and every automatic backup that is waiting, and leaves an
     * automatic backup that is running (CNTR-MODERNIZATION-004 v5, Rule 4b). Used when auto
     * backup is switched off.
     * <p>
     * Automatic backups are {@link BackupType#INCOMING} and {@link BackupType#REGULAR}. One is
     * waiting when it is not running and not finished: in its delay, between two periods, without
     * a network, or after a retry or a stop by the system. Backups started by another app, manual
     * backups, Skip and restores are not affected. This method does not block.
     */
    void cancelWaitingAutomatic();

    /**
     * Cancels a single job by kind.
     *
     * @param jobKind the job type to cancel
     */
    void cancel(@NonNull BackupType jobKind);

    // -----------------------------------------------------------------------
    // Observability
    // -----------------------------------------------------------------------

    /**
     * Returns an observable carrying the current state of the given job kind.
     * <p>
     * The {@link LegacyScheduler} returns an observable permanently set to
     * {@link SchedulerState#Unknown} — Firebase JobDispatcher has no state API.
     * The {@code WorkManagerScheduler} (U-014) will return a live observable backed
     * by WorkManager {@code WorkInfo}. This method must not block.
     *
     * @param jobKind the job type to observe
     * @return an observable emitting {@link SchedulerState} values; never {@code null}
     */
    @NonNull
    SchedulerObservable<SchedulerState> observe(@NonNull BackupType jobKind);
}
