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
package com.zegoggles.smssync.service

import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.zegoggles.smssync.App
import com.zegoggles.smssync.R
import com.zegoggles.smssync.activity.MainActivity
import com.zegoggles.smssync.auth.TokenRefreshException
import com.zegoggles.smssync.auth.TokenRefresher
import com.zegoggles.smssync.contacts.ContactAccessor
import com.zegoggles.smssync.di.MailTransportFactory
import com.zegoggles.smssync.mail.ConversionResult
import com.zegoggles.smssync.mail.DataType
import com.zegoggles.smssync.mail.MessageConverter
import com.zegoggles.smssync.mail.PersonLookup
import com.zegoggles.smssync.mail.transport.BackupFolderHandle
import com.zegoggles.smssync.mail.transport.MailException
import com.zegoggles.smssync.mail.transport.MailTransport
import com.zegoggles.smssync.mail.transport.MessageRefusedException
import com.zegoggles.smssync.mail.transport.XOAuth2FailedException
import com.zegoggles.smssync.preferences.AuthPreferences
import com.zegoggles.smssync.preferences.DataTypePreferences
import com.zegoggles.smssync.preferences.Preferences
import com.zegoggles.smssync.service.exception.RequiresLoginException
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.hilt.work.HiltWorker
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.isActive
import java.util.EnumMap
import java.util.EnumSet
import java.util.Locale
import kotlinx.coroutines.currentCoroutineContext

/**
 * Real CoroutineWorker backup implementation — replaces the BackupWorkerStub from U-014.
 *
 * U-026: Rewired from BackupImapStore (k-9 type) to
 * [MailTransport] (app-owned ACL port). No k-9 transport or MIME import remains in this
 * file. [buildMailTransport] replaces the former [buildImapStore].
 *
 * This worker contains the backup execution logic ported from [BackupTask] (AsyncTask-based).
 * It preserves all BackupTask behaviors:
 *   - SKIP type early-return path (AC-10a / BackupTask.java:207-218)
 *   - XOAuth2 token-refresh retry, at most once (AC-10b / BackupTask.java:183-205)
 *   - CalendarSyncer.syncCalendar per CALLLOG batch (AC-10c / BackupTask.java:282-284)
 *   - setMaxSyncedDateAfterAppend per type after append (AC-10d / BackupTask.java:285)
 *   - Cooperative cancellation via ensureActive() (AC-5, replaces isCancelled() polling)
 *
 * Progress is emitted via setProgress(workDataOf(...)) using keys defined in companion,
 * replacing the Otto App.post(BackupState) path (AC-6).
 *
 * INV-3 backoff cap: WorkManager's MAX_BACKOFF_MILLIS is ~5 hours. Per CNTR-MODERNIZATION-004
 * §INV-3 (v5), the 300s cap is applied where a run asks for a retry and never refuses a start:
 * [retryOrGiveUp] (WorkerRetry.kt) returns the retry, or Result.failure() when WorkManager would
 * delay it by more than 300s. The delay after attempt N is 30s * 2^N, so that is from N = 4 on
 * (30 * 16 = 480 > 300).
 *
 * U-024: Annotated @HiltWorker with @AssistedInject constructor. @Assisted Context and
 * @Assisted WorkerParameters are supplied by WorkManager via HiltWorkerFactory; the
 * remaining constructor params (preferences, authPreferences, mailTransportFactory,
 * contactAccessor, engineFactory) are supplied by the Hilt SingletonComponent graph.
 *
 * The direct construction of Preferences/AuthPreferences/MailTransport inside doWork() and
 * fetchAndBackupItems() is replaced by injected fields. The buildMailTransport() helper
 * is replaced by mailTransportFactory.create() to preserve the per-run construction semantics
 * (no cached singleton transport — auth-retry path requires a fresh store each time,
 * per DES-MODERNIZATION-008 §Behavior-preservation guarantees, point 2).
 *
 * U-050 AR-004: PersonLookup, MessageConverter, TokenRefresher, and CalendarSyncer are no
 * longer hand-`new`-ed inside fetchAndBackupItems(). They are created per run via the
 * injected [WorkerEngineFactory] (captures Context, Preferences, AuthPreferences as
 * Hilt @Singleton deps). ContactAccessor has a zero-arg @Inject constructor and is
 * injected directly. CalendarSyncer must remain factory-built because it requires a
 * runtime calendarId (Long) and a legacy static CalendarAccessor.Get.instance() —
 * both documented in [WorkerEngineFactory.createCalendarSyncerIfEnabled].
 *
 * U-017: This is now the sole production execution path. The legacy Firebase JobDispatcher
 * path (LegacyScheduler, BackupJobs, the firebase job service) has been deleted (Gate G3).
 */
@HiltWorker
class BackupWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val preferences: Preferences,
    private val authPreferences: AuthPreferences,
    private val mailTransportFactory: MailTransportFactory,
    /** U-050 AR-004: Injected; zero-arg @Inject constructor, no per-run state. */
    private val contactAccessor: ContactAccessor,
    /** U-050 AR-004: Injected factory; creates per-run PersonLookup/MessageConverter/TokenRefresher/CalendarSyncer. */
    private val engineFactory: WorkerEngineFactory
) : CoroutineWorker(context, params) {

    /**
     * U-088 (IC-5): what this attempt did, in the app's own words. It is final when the run has its result;
     * doWork then hands it to BackupFailureNotice (U-089), if the run's job is active. Of WorkManager's Result
     * doWork asks one thing: whether it is a retry.
     */
    @androidx.annotation.VisibleForTesting(otherwise = androidx.annotation.VisibleForTesting.PRIVATE)
    internal val attempt = BackupAttempt()

    /**
     * U-089 (IC-4): the clock of the count of failed automatic backups: the system's time of day in milliseconds,
     * unless a test sets another. doWork reads it once, when it hands the attempt to BackupFailureNotice.
     */
    @androidx.annotation.VisibleForTesting(otherwise = androidx.annotation.VisibleForTesting.PRIVATE)
    internal var now: () -> Long = System::currentTimeMillis

    override suspend fun doWork(): Result {
        val backupType = inferBackupType()
        val result = resultOf(backupType)
        // U-089 (IC-1): every result that doWork returns comes past here, whichever line of resultOf returned it:
        // a success, a retry, a failure, the failure of the broad catch, and both ends because auto backup is off.
        // No turn of BackupTurn is held here. A run that ends by throwing, as a cancelled one does, does not come
        // here. A result that is returned while the run's job is cancelled is not handed on either, a success no
        // more than a failure (CNTR-MODERNIZATION-004 v9, Error Handling: WorkManager does not apply the result
        // of a stopped run).
        if (currentCoroutineContext().isActive) {
            BackupFailureNotice(applicationContext, preferences).attemptEnded(backupType, attempt, result == Result.retry(), now())
        }
        return result
    }

    /** The run from its foreground request to its result: what doWork did before U-089, with the type handed in. */
    private suspend fun resultOf(backupType: BackupType): Result {
        // U-075 (BUG-029): the type is inferred first (by doWork), and only a run the user started from the
        // screen (MANUAL, SKIP) asks for the foreground, as the legacy SmsBackupService did.
        // Android 12+ refuses a foreground-service start while the app is in the background, so
        // automatic backups (INCOMING, REGULAR, BROADCAST_INTENT) run as ordinary background work
        // without the notification, and a refused user-started run continues without it
        // (WorkerForeground.kt). The notification itself is unchanged (App.CHANNEL_ID, id 1, dataSync).
        if (!backupType.isBackground()) {
            setForegroundOrContinue(createBackupForegroundInfo(), TAG, "BackupWorker")
        }

        // U-083 (CNTR-MODERNIZATION-004 v5, Rule 4b): no automatic backup starts while auto backup
        // is off. Switching it off cancels only what waits; a run left to finish can come back for
        // its next period or a retry, and ends here. BROADCAST_INTENT has its own setting. The
        // setting is read here and, if the run then has to wait for another backup, once more when
        // its turn comes (U-086, backUpAtItsTurn). A run that has begun its work is not cut short.
        if (endsBecauseAutoBackupIsOff(backupType)) return Result.success()

        val runAttempt = runAttemptCount

        // U-024: preferences and authPreferences are now @AssistedInject-injected fields;
        // no more manual construction here.

        Log.d(TAG, "BackupWorker.doWork: starting backup, type=$backupType, attempt=$runAttempt")

        return try {
            if (backupType == BackupType.SKIP) {
                backUp(backupType)
            } else {
                // U-086 (CNTR-MODERNIZATION-004 v6, Rule 9): one backup at a time. The turn covers the
                // whole work of the run, from its first reading of the watermark, the record, the
                // limit, the types or the account to its result, the second fetch and upload after a
                // refused login (handleAuthError) included. It must not be taken a second time in
                // there: the run would wait for itself. SKIP and a restore do not take it. The wait
                // stands inside this try, so that a run cancelled while it waits ends as a
                // cancellation (rethrowIfCancelled below).
                BackupTurn.take(ifBusy = { announceWait(backupType) }) { waited -> backUpAtItsTurn(backupType, waited) }
            }
        } catch (e: MailException) {
            // U-026: MailException replaces MessagingException
            Log.w(TAG, "BackupWorker: MailException — retrying", e)
            retryOrGiveUp(TAG, "BackupWorker")
        } catch (e: Exception) {
            rethrowIfCancelled(e, TAG, "BackupWorker", logCancel = true)
            Log.e(TAG, "BackupWorker: unrecoverable error", e)
            Result.failure(workDataOf(KEY_FAILURE_REASON to (e.message ?: "unknown")))
        }
    }

    /** Rule 4b: true, with one line in the log, for an automatic run while auto backup is off. */
    private fun endsBecauseAutoBackupIsOff(backupType: BackupType): Boolean {
        val automatic = backupType == BackupType.INCOMING || backupType == BackupType.REGULAR
        if (!automatic || preferences.isAutoBackupEnabled) return false
        Log.i(TAG, "BackupWorker: skipped, auto backup is off (type=$backupType)")
        return true
    }

    /**
     * U-086: this run has found another backup busy and is about to wait. Only MANUAL has a screen to
     * tell. The state is handed to WorkManager without waiting for it to be stored: a suspension here
     * would let a run that came later get into the line first.
     */
    private fun announceWait(backupType: BackupType) {
        Log.i(TAG, "BackupWorker: waiting for another backup to finish (type=$backupType)")
        if (backupType == BackupType.MANUAL) setProgressAsync(workDataOf(PROGRESS_KEY_STATE to STATE_WAITING))
    }

    /** U-086: what a run does when its turn has come; [waited] says whether it found another one busy. */
    private suspend fun backUpAtItsTurn(backupType: BackupType, waited: Boolean): Result {
        // Rule 4b: a run that had to wait has not begun yet, so the setting counts as it is now.
        if (waited && endsBecauseAutoBackupIsOff(backupType)) return Result.success()
        // The waiting state ends here. WorkManager keeps the progress of a run the system has stopped,
        // so a later start can still show the waiting state of an earlier one: it is replaced too.
        if (backupType == BackupType.MANUAL && (waited || runAttemptCount > 0)) {
            setProgress(workDataOf(PROGRESS_KEY_STATE to STATE_CALC))
        }
        // U-088 (IC-5): from here the attempt is a backup. Which kinds are marked as refused is read once, now:
        // a mark that this attempt writes itself does not make its own refusal a known one.
        attempt.begin(preferences.dataTypePreferences.refused)
        return backUp(backupType)
    }

    /** The work of a run, SKIP's included: everything from its first reading to its result. */
    private suspend fun backUp(backupType: BackupType): Result {
        // U-024: mailTransportFactory.create() replaces buildMailTransport() — factory is injected
        // via Hilt and constructs a fresh K9MailTransport per run (preserves per-run semantics
        // for the auth-retry path per DES-MODERNIZATION-008 §Behavior-preservation, point 2).
        val transport = mailTransportFactory.create()
        val typesToBackup = getEnabledBackupTypes(preferences)

        val config = BackupConfig(
            transport,
            0,
            preferences.maxItemsPerSync,
            preferences.backupContactGroup,
            backupType,
            typesToBackup,
            preferences.isAppLogDebug
        )

        // BUG-049: the transport is closed when the run's work has ended, and after a short grace when the run is
        // cancelled (closingTransport says which waiting calls that ends; CNTR-MODERNIZATION-007, Rule 7).
        return closingTransport(transport) { executeBackup(config, preferences, authPreferences, applicationContext) }
    }

    /**
     * Executes the backup. Mirrors BackupTask.doInBackground.
     *
     * Note: wakelock/wifi-lock (ServiceBase.acquireLocks/releaseLocks) is not reproduced
     * here because WorkManager manages wakelock internally for CoroutineWorker. The
     * service-layer wakelock will be removed in U-017 (cutover story).
     */
    private suspend fun executeBackup(
        config: BackupConfig,
        preferences: Preferences,
        authPreferences: AuthPreferences,
        ctx: Context
    ): Result {
        return if (config.backupType == BackupType.SKIP) {
            executeSkip(config, preferences)
        } else {
            fetchAndBackupItems(config, preferences, authPreferences, ctx)
        }
    }

    /**
     * SKIP path: marks max synced date for each type without connecting to IMAP.
     * Preserves BackupTask.skip() (AC-10a / BackupTask.java:207-218).
     */
    private fun executeSkip(config: BackupConfig, preferences: Preferences): Result {
        Log.i(TAG, "BackupWorker: SKIP backup — marking max synced dates without IMAP")
        val resolver = applicationContext.contentResolver
        val fetcher = BackupItemsFetcher(
            resolver,
            BackupQueryBuilder(preferences.dataTypePreferences)
        )
        for (type in config.typesToBackup) {
            try {
                if (type == DataType.SMS) {
                    // U-070 (REQ-MODERNIZATION-020 AC-13, AC-14): the SMS watermark is set as before
                    // and every SMS visible now within W below it is recorded as backed up, in one
                    // commit; an SMS hidden from the app now is backed up when Android shows it.
                    fetcher.skipSms(preferences.dataTypePreferences)
                } else {
                    preferences.dataTypePreferences.setMaxSyncedDate(
                        type,
                        fetcher.getMostRecentTimestamp(type)
                    )
                }
            } catch (e: SecurityException) {
                Log.w(TAG, "BackupWorker: SecurityException during SKIP for $type", e)
                return Result.failure(workDataOf(KEY_FAILURE_REASON to "missing_permission"))
            }
        }
        Log.i(TAG, "BackupWorker: SKIP complete")
        return Result.success(workDataOf(PROGRESS_KEY_BACKED_UP to 0, PROGRESS_KEY_ITEMS_TO_SYNC to 0))
    }

    /**
     * Main fetch-and-backup path. Mirrors BackupTask.fetchAndBackupItems.
     * Handles XOAuth2 token-refresh retry (at most once, AC-10b).
     *
     * U-026: catches [XOAuth2FailedException] and [RequiresLoginException] instead of k-9 types.
     */
    private suspend fun fetchAndBackupItems(
        config: BackupConfig,
        preferences: Preferences,
        authPreferences: AuthPreferences,
        ctx: Context
    ): Result {
        val resolver = ctx.contentResolver
        val fetcher = BackupItemsFetcher(
            resolver,
            BackupQueryBuilder(preferences.dataTypePreferences)
        )
        // U-050 AR-004: collaborators created via injected WorkerEngineFactory instead of hand-new.
        // PersonLookup is per-run (fresh LRU cache each run). MessageConverter reads userEmail from
        // AuthPreferences at creation time — both created via engineFactory, not via 'new'.
        // CalendarSyncer is still created via factory method because it requires a runtime
        // calendarId (Long) and a legacy static CalendarAccessor.Get.instance() — see
        // WorkerEngineFactory.createCalendarSyncerIfEnabled() for the rationale.
        val personLookup = engineFactory.createPersonLookup()
        val converter = engineFactory.createMessageConverter(personLookup, contactAccessor)
        val calendarSyncer: CalendarSyncer? = engineFactory.createCalendarSyncerIfEnabled(personLookup)
        val tokenRefresher = engineFactory.createTokenRefresher()

        var cursors: BackupCursors? = null
        return try {
            val groupIds = contactAccessor.getGroupContactIds(resolver, config.groupToBackup)
            cursors = BulkFetcher(fetcher).fetch(config.typesToBackup, groupIds, config.maxItemsPerSync)
            val itemsToSync = cursors.count()

            if (itemsToSync > 0) {
                backupCursors(cursors, config, preferences, converter, calendarSyncer, itemsToSync)
            } else {
                // First-backup sentinel, so that future runs know a backup was done. U-085: written only
                // while there is no watermark, checked under the record's lock (a restore may run beside).
                preferences.dataTypePreferences.markFirstRunDone()
                Log.i(TAG, "BackupWorker: nothing to backup")
                passEnded(cursors.queried(), preferences)
                Result.success(workDataOf(PROGRESS_KEY_BACKED_UP to 0, PROGRESS_KEY_ITEMS_TO_SYNC to 0))
            }
        } catch (e: XOAuth2FailedException) {
            // U-026: XOAuth2FailedException replaces k-9 XOAuth2AuthenticationFailedException
            handleAuthError(config, preferences, ctx, e, fetcher, converter, calendarSyncer, tokenRefresher)
        } catch (e: RequiresLoginException) {
            // U-026: RequiresLoginException replaces k-9 AuthenticationFailedException
            Log.w(TAG, "BackupWorker: auth failed (RequiresLoginException)", e)
            Result.failure(workDataOf(KEY_FAILURE_REASON to "auth_failed"))
        } catch (e: MailException) {
            // U-026: MailException replaces k-9 MessagingException
            // BUG-049: a cancelled run ends as a cancellation here too; closing its transport causes such an exception.
            rethrowIfCancelled(e, TAG, "BackupWorker.fetchAndBackupItems")
            Log.w(TAG, "BackupWorker: MailException — retrying", e)
            retryOrGiveUp(TAG, "BackupWorker")
        } catch (e: SecurityException) {
            Log.w(TAG, "BackupWorker: SecurityException (missing permission)", e)
            Result.failure(workDataOf(KEY_FAILURE_REASON to "missing_permission"))
        } finally {
            cursors?.close()
        }
    }

    /**
     * Core backup loop. Mirrors BackupTask.backupCursors() (BackupTask.java:258-302).
     * Uses ensureActive() for cooperative cancellation (AC-5, replaces isCancelled() polling).
     * Emits setProgress at each iteration (AC-3b, replaces publishProgress + App.post).
     *
     * U-026: uses [MailTransport.openFolder] + [MailTransport.appendMessages] instead of
     * [BackupImapStore.getFolder] + folder.appendMessages.
     *
     * BUG-010 fix (U-042): the watermark ([DataTypePreferences.setMaxSyncedDateAfterAppend]) is advanced
     * ONLY after a confirmed successful IMAP append. The confirmation is the return value of
     * [MailTransport.appendMessages]: it returns the confirmed max-date if and only if the
     * k-9 append returned normally (no exception). If [openFolder] or [appendMessages] throws
     * (folder error, login error, append error, cancellation), [setMaxSyncedDateAfterAppend] is not
     * called, so the watermark is never updated for the failed batch; whether the exception then leaves
     * the loop is said below (U-088). Per-batch watermark writes are preserved (durable checkpoint behavior):
     * if batch N succeeds and batch N+1 fails, batch N's watermark remains committed and only
     * batch N+1 is retried.
     *
     * U-088: one failure does not leave the loop. A call of this function is a pass: a run has one, and a
     * second one when its first meets a refused XOAUTH2 login and the token is renewed. When the mail server
     * refuses a message ([MessageRefusedException]) while the run's job is active, nothing is recorded for
     * it, as after any throw; its kind is marked and held back for the rest of the pass (the refused message
     * and those behind it wait for the run's next attempt or the next backup), and the loop goes on with the
     * other kinds. A pass in which a kind was refused never ends in success ([endRefused]). A run can, in one
     * case: a first pass that noted a refusal and then met the refused XOAUTH2 login is followed by a second
     * pass, which begins anew, offers every kind again and decides alone. Every other exception leaves the
     * loop and ends the pass as before, also after a refusal: the connection error, the refused login or the
     * cancellation then decides the result.
     *
     * U-053 (TE-003): the confirmed-append/watermark gating is now in [appendBatchAndUpdateWatermark],
     * a named `internal` seam exercised directly by [BackupWorkerWatermarkTest].
     */
    @androidx.annotation.VisibleForTesting(otherwise = androidx.annotation.VisibleForTesting.PRIVATE)
    internal suspend fun backupCursors(
        cursors: BackupCursors,
        config: BackupConfig,
        preferences: Preferences,
        converter: MessageConverter,
        calendarSyncer: CalendarSyncer?,
        itemsToSync: Int
    ): Result {
        Log.i(TAG, String.format(Locale.ENGLISH, "BackupWorker: starting backup (%d messages)", itemsToSync))

        val transport = config.imapStore

        // Emit LOGIN state (mirrors publish(LOGIN) at BackupTask.java:261)
        setProgress(workDataOf(PROGRESS_KEY_STATE to STATE_LOGIN))
        // U-026: checkSettings via transport port
        transport.checkSettings()

        try {
            // Emit CALC state (mirrors publish(CALC) at BackupTask.java:265)
            setProgress(workDataOf(PROGRESS_KEY_STATE to STATE_CALC))
            var backedUpItems = 0
            var currentItemsToSync = itemsToSync

            // Loop mirrors: while (!isCancelled() && cursors.hasNext()) at BackupTask.java:267
            // Cooperative cancellation: ensureActive() replaces isCancelled() polling (AC-5)
            while (cursors.hasNext()) {
                currentCoroutineContext().ensureActive()

                val cursor = cursors.next()
                // U-088: a kind of which the server has refused a message is held back for the rest of the pass. No
                // further row of it is converted; the cursor is moved through them, each still behind the check above.
                // Its folder is neither opened nor uploaded to again in this pass.
                if (cursor.type in attempt.refused) continue
                Log.v(TAG, "BackupWorker: backing up: $cursor")

                val result = converter.convertMessages(cursor.cursor, cursor.type)
                if (!result.isEmpty) {
                    val messages = result.messages

                    Log.v(TAG, String.format(Locale.ENGLISH,
                        "BackupWorker: sending %d %s message(s) to server.",
                        messages.size, cursor.type))

                    // U-053 (TE-003): delegate confirmed-append + watermark gating to the
                    // named internal seam so tests can exercise this production code directly.
                    // U-088: only a refusal by the server is caught here; any other failure ends the pass as before.
                    // A refusal that arrives in a cancelled run is part of the cancellation and is not noted.
                    try {
                        // BUG-057 (AC-1): the folder is opened here, and the run asks once more whether it is cancelled,
                        // right before the upload. A cancel that came while the folder was being opened (for a run's
                        // first message two logins and a SELECT) begins no upload. The seam opens the folder again and
                        // gets the one the transport has.
                        transport.openFolder(cursor.type, preferences.dataTypePreferences)
                        currentCoroutineContext().ensureActive()
                        appendBatchAndUpdateWatermark(transport, cursor.type, result, preferences.dataTypePreferences)
                    } catch (e: MessageRefusedException) {
                        rethrowIfCancelled(e, TAG, "BackupWorker.backupCursors")
                        currentItemsToSync -= holdBack(cursor, e, preferences)
                        continue
                    }

                    // Calendar sync per CALLLOG batch (AC-10c / BackupTask.java:282-284)
                    if (cursor.type == DataType.CALLLOG && calendarSyncer != null) {
                        calendarSyncer.syncCalendar(result)
                    }

                    backedUpItems += messages.size
                } else {
                    Log.w(TAG, "BackupWorker: no messages converted")
                    // U-070 (AC-21): an SMS row that converts to nothing is recorded as examined
                    // (watermark unchanged), so the look-back does not select it again every run.
                    if (cursor.type == DataType.SMS) {
                        preferences.dataTypePreferences.recordExaminedSms(cursor.cursor)
                    }
                    currentItemsToSync -= 1
                }

                // Emit progress (AC-3b, replaces publishProgress(BackupState) + App.post at
                // BackupTask.java:292 and BackupTask.onProgressUpdate)
                setProgress(workDataOf(
                    PROGRESS_KEY_BACKED_UP to backedUpItems,
                    PROGRESS_KEY_ITEMS_TO_SYNC to currentItemsToSync,
                    PROGRESS_KEY_DATA_TYPE to (cursor.type?.name ?: ""),
                    PROGRESS_KEY_STATE to STATE_BACKUP
                ))
            }

            passEnded(cursors.queried(), preferences)
            if (attempt.refused.isNotEmpty()) return endRefused(config.backupType, backedUpItems)

            Log.i(TAG, "BackupWorker: backup complete, backedUp=$backedUpItems")
            return Result.success(workDataOf(
                PROGRESS_KEY_BACKED_UP to backedUpItems,
                PROGRESS_KEY_ITEMS_TO_SYNC to currentItemsToSync,
                PROGRESS_KEY_STATE to STATE_FINISHED
            ))
        } finally {
            // U-026: closeFolders via transport port (does not throw)
            transport.closeFolders()
        }
    }

    /**
     * U-088: the mail server has refused a message of [cursor]'s kind. The kind is noted for this pass and
     * marked for the attempts and backups that follow, with one warning whose cause holds the server's whole
     * reply, as the device log had it before. Nothing is recorded for the message (CNTR-MODERNIZATION-007, Rule 6).
     *
     * @return how many rows of the kind now wait for the next backup, the refused one included
     */
    private fun holdBack(cursor: BackupCursors.CursorAndType, e: MessageRefusedException, preferences: Preferences): Int {
        attempt.refuse(cursor.type, e.serverText)
        preferences.dataTypePreferences.markRefused(cursor.type)
        Log.w(TAG, "BackupWorker: the mail server refused a message (${cursor.type}); this kind waits for the next backup", e)
        return cursor.cursor.count - cursor.cursor.position
    }

    /**
     * U-088: a pass has ended and nothing but, at most, refusals failed. Every kind it [queried] and did not find
     * refused is gone through, and loses its mark if it had one. A kind that the limit per backup left unqueried
     * keeps its mark.
     */
    private fun passEnded(queried: Set<DataType>, preferences: Preferences) {
        attempt.endPass(queried)
        preferences.dataTypePreferences.clearRefused(attempt.goneThrough)
    }

    /**
     * U-088: the end of a pass in which the server refused one or more kinds and nothing else failed. Such a pass
     * never ends in success, and a cancelled run ends as a cancellation, not with this result.
     *  - MANUAL: a failure at once, with the data for the screen, and no retry (the product owner's PO-X).
     *  - Every other type (BROADCAST_INTENT too: working assumption WA-3): a retry under the cap of INV-3, and at
     *    the cap a failure with the same data. But if this is the backup's first attempt and every kind refused
     *    in this pass was already marked when the attempt began its work, a failure at once: the next trigger or
     *    period tries again (working assumption WA-4).
     */
    private suspend fun endRefused(backupType: BackupType, backedUpItems: Int): Result {
        currentCoroutineContext().ensureActive()
        val kinds = attempt.refused.keys
        val data = refusalData()
        if (backupType == BackupType.MANUAL) {
            Log.w(TAG, "BackupWorker: backup ended, the mail server refused $kinds, backedUp=$backedUpItems; failure, no retry")
            return Result.failure(data)
        }
        val isNew = runAttemptCount > 0 || !attempt.knownAtStart.containsAll(kinds)
        if (!isNew) {
            Log.w(TAG, "BackupWorker: backup ended, the mail server refused $kinds as before, backedUp=$backedUpItems; failure, no retry")
            return Result.failure(data)
        }
        Log.w(TAG, "BackupWorker: backup ended, the mail server refused $kinds, backedUp=$backedUpItems; asking for a retry")
        return retryOrGiveUp(TAG, "BackupWorker", data)
    }

    /**
     * U-088 (AC-6): the data of a refusal's failure: the reason, the refused kinds in the worker's order and the
     * server's filtered text for the first of them, if it gave one. Nothing else of the server's, no folder and no
     * account name.
     */
    private fun refusalData(): androidx.work.Data {
        val builder = androidx.work.Data.Builder()
            .putString(KEY_FAILURE_REASON, REASON_MESSAGE_REFUSED)
            .putString(KEY_REFUSED_KINDS, attempt.refused.keys.joinToString(",") { it.name })
        attempt.refused.values.first()?.let { builder.putString(KEY_REFUSED_TEXT, it) }
        return builder.build()
    }

    /**
     * Confirmed-append / watermark-gating seam (U-053, TE-003).
     *
     * Performs the three-step BUG-010 invariant in one named, testable unit:
     *   1. [MailTransport.openFolder] — can throw; watermark never touched if it does
     *   2. [MailTransport.appendMessages] — can throw; watermark never touched if it does
     *   3. [DataTypePreferences.setMaxSyncedDateAfterAppend] — reached ONLY after a confirmed append
     *
     * This is the single production implementation of the "watermark advances only on
     * confirmed append" rule. [BackupWorkerWatermarkTest] invokes this method directly
     * to assert BUG-010 cases against production code (not a re-implementation copy).
     *
     * Visibility: `internal` so it is accessible from tests in the same Gradle module
     * without reflection, while remaining hidden from external callers outside the module.
     *
     * @param transport  the active [MailTransport] for this backup run
     * @param type       the [DataType] whose IMAP folder receives the messages
     * @param result     the [ConversionResult] containing the messages to append
     * @param dataTypePreferences  the preferences used to persist the watermark
     * @throws MailException if [openFolder] or [appendMessages] fails; a [MessageRefusedException] when the server
     *   refuses the message. [backupCursors] catches that one, holds the kind back and goes on with the others (U-088)
     * @throws RequiresLoginException if credentials are rejected
     */
    @androidx.annotation.VisibleForTesting(otherwise = androidx.annotation.VisibleForTesting.PRIVATE)
    internal fun appendBatchAndUpdateWatermark(
        transport: MailTransport,
        type: DataType,
        result: ConversionResult,
        dataTypePreferences: DataTypePreferences
    ) {
        // BUG-010 fix (U-042): openFolder + appendMessages via transport port.
        // appendMessages returns the confirmed max-date of the appended messages.
        // The watermark is advanced from this value only — never from a separately-computed
        // date and never ahead of unconfirmed messages. For MMS and call log it becomes this
        // value, for SMS the higher of the stored date and this value.
        // If openFolder or appendMessages throws, confirmedMaxDate is never assigned
        // and setMaxSyncedDateAfterAppend is never called for this batch.
        val folder: BackupFolderHandle = transport.openFolder(type, dataTypePreferences)
        val confirmedMaxDate: Long = transport.appendMessages(folder, result)

        // BUG-010 fix: the watermark is written ONLY from confirmedMaxDate (the value
        // returned by appendMessages, not wall-clock time and not a pre-computed
        // result field). Per-batch write for durable checkpoint behavior (U-016).
        // U-070 (REQ-MODERNIZATION-020 AC-10, AC-12): for SMS the watermark becomes
        // max(stored, confirmedMaxDate) and the appended row joins the look-back record in the
        // same commit; MMS and call log are written exactly as before.
        dataTypePreferences.setMaxSyncedDateAfterAppend(type, confirmedMaxDate, result.mapList)
        // U-084 (BUG-031, item 6): a late SMS leaves the watermark where it is, and the log says so.
        // Compared for SMS only: the stored MMS date is in seconds.
        val stored = if (type == DataType.SMS) dataTypePreferences.getMaxSyncedDate(type) else confirmedMaxDate
        if (stored == confirmedMaxDate) {
            Log.d(TAG, "BackupWorker: watermark advanced for $type to $confirmedMaxDate")
        } else {
            Log.d(TAG, "BackupWorker: append confirmed for $type dated $confirmedMaxDate, watermark stays at $stored")
        }
    }

    /**
     * XOAuth2 token-refresh retry. At most one retry (config.currentTry < 1).
     * Mirrors BackupTask.handleAuthError (AC-10b / BackupTask.java:183-205).
     *
     * U-026: catches [MailException] instead of k-9 MessagingException for token-refresh errors.
     */
    private suspend fun handleAuthError(
        config: BackupConfig,
        preferences: Preferences,
        ctx: Context,
        e: XOAuth2FailedException,
        fetcher: BackupItemsFetcher,
        converter: MessageConverter,
        calendarSyncer: CalendarSyncer?,
        tokenRefresher: TokenRefresher
    ): Result {
        if (e.status == 400) {
            Log.d(TAG, "BackupWorker: XOAuth2 400 — need token refresh")
            if (config.currentTry < 1) {
                return try {
                    tokenRefresher.refreshOAuth2Token()
                    Log.d(TAG, "BackupWorker: token refreshed, retrying with new transport")
                    // U-024: mailTransportFactory.create() constructs a fresh transport per retry
                    // (auth params are immutable; the retry path always needs a new transport
                    // per DES-MODERNIZATION-008 §Behavior-preservation guarantees, point 2).
                    // U-050 AR-004: contactAccessor is now the injected field, not a new ContactAccessor().
                    attempt.beginPass()   // U-088: the second pass fetches and tries every kind again
                    val newTransport = mailTransportFactory.create()
                    val retryConfig = config.retryWithTransport(newTransport)
                    val retryGroupIds = contactAccessor.getGroupContactIds(
                        ctx.contentResolver, retryConfig.groupToBackup
                    )
                    val retryCursors = BulkFetcher(fetcher).fetch(
                        retryConfig.typesToBackup, retryGroupIds, retryConfig.maxItemsPerSync
                    )
                    val retryItemsToSync = retryCursors.count()
                    if (retryItemsToSync > 0) {
                        // BUG-049: the second transport is closed like the first.
                        closingTransport(newTransport) {
                            backupCursors(retryCursors, retryConfig, preferences, converter, calendarSyncer, retryItemsToSync)
                        }
                    } else {
                        passEnded(retryCursors.queried(), preferences)
                        Result.success(workDataOf(PROGRESS_KEY_BACKED_UP to 0, PROGRESS_KEY_ITEMS_TO_SYNC to 0))
                    }
                } catch (ignored: MailException) {
                    // U-026: MailException replaces MessagingException
                    rethrowIfCancelled(ignored, TAG, "BackupWorker.handleAuthError")   // BUG-049, as in fetchAndBackupItems
                    Log.w(TAG, "BackupWorker: MailException during token refresh", ignored)
                    Result.failure(workDataOf(KEY_FAILURE_REASON to "auth_error_after_refresh"))
                } catch (refreshEx: TokenRefreshException) {
                    Log.w(TAG, "BackupWorker: token refresh failed: $refreshEx")
                    Result.failure(workDataOf(KEY_FAILURE_REASON to "token_refresh_failed"))
                }
            } else {
                Log.w(TAG, "BackupWorker: no new token obtained, giving up (currentTry=${config.currentTry})")
            }
        } else {
            Log.w(TAG, "BackupWorker: unexpected XOAuth2 status ${e.status}")
        }
        return Result.failure(workDataOf(KEY_FAILURE_REASON to "auth_error"))
    }

    /**
     * Returns the set of enabled DataTypes from preferences.
     *
     * U-026: throws [MailException] instead of k-9 MessagingException.
     */
    private fun getEnabledBackupTypes(preferences: Preferences): EnumSet<DataType> {
        val enabled = preferences.dataTypePreferences.enabled()
        if (enabled.isEmpty()) {
            throw MailException("No backup types enabled")
        }
        return enabled
    }

    /**
     * Infers BackupType from worker tags (set by WorkManagerScheduler).
     * Falls back to BROADCAST_INTENT if no recognized tag is found.
     */
    private fun inferBackupType(): BackupType {
        for (tag in tags) {
            val type = BackupType.fromName(tag)
            if (type != BackupType.UNKNOWN) return type
        }
        return BackupType.BROADCAST_INTENT
    }

    /**
     * U-049 AC-2: Builds the ForegroundInfo used by setForeground() at the start of doWork().
     * Replaces the foreground-service notification that SmsBackupService.notifyAboutBackup()
     * previously posted via startForeground(). Same notification channel (App.CHANNEL_ID),
     * same notification ID (BACKUP_ID = 1), same content as the legacy service notification.
     * The pending intent opens MainActivity so the user can monitor progress.
     */
    @Suppress("DEPRECATION")
    private fun createBackupForegroundInfo(): ForegroundInfo {
        val ctx = applicationContext
        val intent = Intent(ctx, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            ctx, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification: Notification = NotificationCompat.Builder(ctx)
            .setSmallIcon(R.drawable.ic_notification)
            .setChannelId(App.CHANNEL_ID)
            .setTicker(ctx.getString(R.string.status_backup))
            .setContentTitle(ctx.getString(R.string.status_backup))
            .setContentText(ctx.getString(R.string.status_backup))
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setWhen(System.currentTimeMillis())
            .build()
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ForegroundInfo(BACKUP_NOTIFICATION_ID, notification, android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            ForegroundInfo(BACKUP_NOTIFICATION_ID, notification)
        }
    }

    companion object {
        internal const val TAG = "SMSBackup+"

        /** Foreground-service notification ID for backup (matches SmsBackupService.BACKUP_ID). */
        const val BACKUP_NOTIFICATION_ID = 1

        /** WorkData key: number of messages backed up so far */
        const val PROGRESS_KEY_BACKED_UP = "backed_up"
        /** WorkData key: total messages to sync */
        const val PROGRESS_KEY_ITEMS_TO_SYNC = "items_to_sync"
        /** WorkData key: current DataType name */
        const val PROGRESS_KEY_DATA_TYPE = "data_type"
        /** WorkData key: current state name */
        const val PROGRESS_KEY_STATE = "state"
        /** WorkData key: failure reason in Result.failure output */
        const val KEY_FAILURE_REASON = "failure_reason"
        /** U-088: the failure reason of an attempt that ended on nothing but messages the mail server refused. */
        const val REASON_MESSAGE_REFUSED = "message_refused"
        /** U-088: WorkData key of that failure: the refused kinds, DataType names in the worker's order, joined by commas. */
        const val KEY_REFUSED_KINDS = "refused_kinds"
        /** U-088: WorkData key of that failure: the server's filtered text for the first refused kind; absent when it gave none. */
        const val KEY_REFUSED_TEXT = "refused_text"

        /** U-086: a MANUAL run waits for another backup; the screen's SmsSyncState.WAITING_BACKUP. */
        const val STATE_WAITING = "WAITING_BACKUP"
        const val STATE_LOGIN = "LOGIN"
        const val STATE_CALC = "CALC"
        const val STATE_BACKUP = "BACKUP"
        const val STATE_FINISHED = "FINISHED_BACKUP"
        const val STATE_CANCELED = "CANCELED_BACKUP"
    }

    /**
     * Test-only [WorkerFactory] for [BackupWorker] unit tests.
     *
     * U-024: BackupWorker's @AssistedInject constructor requires Preferences, AuthPreferences,
     * and MailTransportFactory — none of which are available via the default reflective factory.
     * Tests use this factory to construct the worker with production-equivalent instances from
     * context (no real IMAP transport — tests that reach the backup logic will fail with a
     * MailException due to no IMAP URI, which is the expected behaviour for unit tests).
     *
     * Tests that require real transport behaviour or full DI should use the Hilt test harness
     * (@HiltAndroidTest + HiltAndroidRule) with instrumented tests.
     */
    class TestableBackupWorkerFactory : androidx.work.WorkerFactory() {
        override fun createWorker(
            appContext: Context,
            workerClassName: String,
            workerParameters: WorkerParameters
        ): androidx.work.ListenableWorker? {
            return if (workerClassName == BackupWorker::class.java.name) {
                val prefs = Preferences(appContext)
                val authPrefs = AuthPreferences(appContext)
                BackupWorker(
                    appContext,
                    workerParameters,
                    prefs,
                    authPrefs,
                    MailTransportFactory { throw MailException("TestableBackupWorkerFactory: transport not available in unit tests") },
                    // U-050 AR-004: supply ContactAccessor and WorkerEngineFactory for the new params
                    ContactAccessor(),
                    WorkerEngineFactory(appContext, prefs, authPrefs)
                )
            } else null
        }
    }

    /**
     * Test-only [WorkerFactory] for [BackupWorker] watermark regression tests (U-042 / BUG-010).
     *
     * Accepts a pre-built [MailTransport] so tests can inject a mock that either succeeds or
     * throws on [MailTransport.appendMessages]. This enables regression testing of the
     * "watermark advances only on confirmed append" invariant without a live IMAP connection.
     *
     * Usage: pass a Mockito mock (or a lambda-based stub) for [transport]; the factory injects
     * it via [MailTransportFactory] so each [doWork] call receives the same transport instance.
     */
    class TestableBackupWorkerFactoryWithTransport(
        private val transport: MailTransport
    ) : androidx.work.WorkerFactory() {
        override fun createWorker(
            appContext: Context,
            workerClassName: String,
            workerParameters: WorkerParameters
        ): androidx.work.ListenableWorker? {
            return if (workerClassName == BackupWorker::class.java.name) {
                val prefs = Preferences(appContext)
                val authPrefs = AuthPreferences(appContext)
                BackupWorker(
                    appContext,
                    workerParameters,
                    prefs,
                    authPrefs,
                    MailTransportFactory { transport },
                    // U-050 AR-004: supply ContactAccessor and WorkerEngineFactory for the new params
                    ContactAccessor(),
                    WorkerEngineFactory(appContext, prefs, authPrefs)
                )
            } else null
        }
    }
}

/**
 * U-088 (IC-5): what one attempt of a backup did. BackupWorker fills it as it goes; it is complete when doWork
 * returns a result, whether that is a success, a retry or a failure. An attempt that ends as a cancellation
 * returns no result and is not described here.
 *
 * An attempt has one pass, and a second one when its first meets a refused XOAUTH2 login and the token is
 * renewed. A kind is "gone through" when a pass that ended without another failure queried it and went through
 * every row the query returned without a refusal, also if it returned none. A kind that was refused, that is
 * switched off, that the limit per backup left unqueried, or that was finished before another failure ended the
 * pass is not gone through. After a second pass the refused kinds and the kinds gone through are those of the
 * second pass alone: the attempt can then be successful although its first pass noted a refusal.
 */
internal class BackupAttempt {
    private val refusedKinds = EnumMap<DataType, String?>(DataType::class.java)
    private val through = EnumSet.noneOf(DataType::class.java)

    /** (1) Whether the attempt did a backup. A Skip, and a run that ended because auto backup is off, did not. */
    var didBackup = false
        private set

    /** (5) Whether anything but a refusal failed: true from the start of the work, and of a second pass, until that pass has ended without such a failure. */
    var failedOtherwise = false
        private set

    /** The kinds that were marked as refused when the attempt began its work. */
    var knownAtStart: Set<DataType> = emptySet()
        private set

    /** (3) The kinds refused in the last pass, in the worker's order, each with the server's filtered text, or null where it gave none. */
    val refused: Map<DataType, String?> get() = refusedKinds

    /** (4) The kinds that were gone through in the last pass; empty unless that pass ended without another failure. */
    val goneThrough: Set<DataType> get() = through

    /** (2) Whether the attempt was a backup whose last pass ended without a refusal and without any other failure. */
    val successful: Boolean get() = didBackup && !failedOtherwise && refusedKinds.isEmpty()

    fun begin(marked: Set<DataType>) {
        didBackup = true
        failedOtherwise = true
        knownAtStart = marked.toSet()
    }

    /** The second pass, after a renewed login, starts anew: it fetches and tries every kind again. */
    fun beginPass() {
        refusedKinds.clear()
        through.clear()
        failedOtherwise = true
    }

    fun refuse(type: DataType, serverText: String?) {
        refusedKinds[type] = serverText
    }

    /** A pass has ended and nothing but, at most, refusals failed: what it [queried] and did not find refused is gone through. */
    fun endPass(queried: Set<DataType>) {
        through.addAll(queried - refusedKinds.keys)
        failedOtherwise = false
    }
}
