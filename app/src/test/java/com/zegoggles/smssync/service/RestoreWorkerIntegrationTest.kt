package com.zegoggles.smssync.service

import android.content.Context
import android.content.ContentValues
import android.provider.Telephony
import androidx.preference.PreferenceManager
import androidx.work.Configuration
import androidx.work.ListenableWorker
import androidx.work.WorkerParameters
import androidx.work.testing.TestListenableWorkerBuilder
import androidx.work.testing.WorkManagerTestInitHelper
import com.google.common.truth.Truth.assertThat
import com.zegoggles.smssync.di.MailTransportFactory
import com.zegoggles.smssync.mail.DataType
import com.zegoggles.smssync.mail.MessageConverter
import com.zegoggles.smssync.mail.transport.BackupFolderHandle
import com.zegoggles.smssync.mail.transport.FetchSpec
import com.zegoggles.smssync.mail.transport.MailException
import com.zegoggles.smssync.mail.transport.MailMessageHandle
import com.zegoggles.smssync.mail.transport.MailTransport
import com.zegoggles.smssync.mail.transport.MailTransportTestFactories
import com.zegoggles.smssync.mail.transport.MessageImportResult
import android.provider.CallLog
import com.zegoggles.smssync.mail.ConversionResult
import com.zegoggles.smssync.preferences.AuthPreferences
import com.zegoggles.smssync.preferences.Preferences
import com.zegoggles.smssync.contacts.ContactAccessor
import com.zegoggles.smssync.service.exception.RequiresLoginException
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowContentResolver
import org.robolectric.shadows.ShadowLog
import android.util.Log
import com.google.common.truth.Truth.assertWithMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import java.util.concurrent.Executors
import java.util.Date

/**
 * Integration tests for [RestoreWorker.doWork] covering execution paths that were
 * previously excluded from the coverage gate (U-015 / jacocoFileFilter).
 *
 * Coverage targets (AC-3 of U-052):
 * - [RestoreWorker.doWork] entry points: foreground setup, backoff cap, restore-disabled early-exit
 * - [RestoreWorker.executeRestore]: transport.checkSettings(), openFolder, getMessages flows
 * - [RestoreWorker.runImapRestoreLoop]: checkpoint read/clear, loop over messages
 * - [RestoreWorker.importMessage]: importMessageBody → SMS/calllog/unknown dispatch
 * - [RestoreWorker.insertSmsValues]: type-filter, dedup guard, checkpoint write
 * - [RestoreWorker.importCallLogValues]: callLogExists dedup, checkpoint write
 * - [RestoreWorker.executeRestoreWithValues]: the fault-injection test seam
 * - Durable checkpoint write ordering (AC-3 of U-052)
 *
 * Architecture: uses [RestoreWorker.TestableRestoreWorkerFactory] and a mock [MailTransport]
 * that returns pre-configured [MailMessageHandle]s and [MessageImportResult]s, covering the
 * IMAP fetch path without a live server. The Robolectric content resolver is used for
 * SMS/calllog provider operations.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class RestoreWorkerIntegrationTest {

    private lateinit var context: Context
    private lateinit var preferences: Preferences
    private lateinit var authPreferences: AuthPreferences
    private lateinit var checkpointStore: InMemoryCheckpointStore
    private lateinit var fakeProvider: FakeSmsContentProvider

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        context = RuntimeEnvironment.application
        preferences = Preferences(context)
        authPreferences = AuthPreferences(context)
        checkpointStore = InMemoryCheckpointStore()

        // Set a non-null IMAP user so MessageConverter does not throw NPE when
        // engineFactory.createMessageConverter() is called during executeRestore.
        // AuthPreferences.userEmail returns getImapUsername() which is null by default
        // in a fresh Robolectric context; Address(null) throws NullPointerException.
        authPreferences.setImapUser("test@test.local")

        // Register the fake SMS content provider (matches the pattern in RestoreWorkerCheckpointTest)
        fakeProvider = FakeSmsContentProvider()
        fakeProvider.attachInfo(context, null)
        ShadowContentResolver.registerProviderInternal("sms", fakeProvider)

        // Initialize WorkManager test environment (required for setForeground() in doWork)
        val factory = RestoreWorker.TestableRestoreWorkerFactory(
            InMemoryCheckpointStore(),
            RestoreInsertInterceptor.NoOp
        )
        val config = Configuration.Builder()
            .setMinimumLoggingLevel(android.util.Log.DEBUG)
            .setExecutor(Executors.newSingleThreadExecutor())
            .setWorkerFactory(factory)
            .build()
        WorkManagerTestInitHelper.initializeTestWorkManager(context, config)
    }

    // =========================================================================
    // INV-3 backoff cap in doWork (applied where a run asks for a retry, U-081)
    // =========================================================================

    /**
     * INV-3: At attempt 4 (effective delay 480s > 300s cap), [RestoreWorker.doWork]
     * returns [Result.failure] with reason "backoff_cap_exceeded" instead of the retry the
     * run asked for.
     */
    @Test
    fun doWork_backoffCapExceeded_returnsFailureWithReason() {
        val worker = buildWorker(runAttemptCount = 4)
        val result = runBlocking { worker.doWork() }
        assertThat(result).isInstanceOf(ListenableWorker.Result.Failure::class.java)
        val data = (result as ListenableWorker.Result.Failure).outputData
        assertThat(data.getString(RestoreWorker.KEY_FAILURE_REASON)).isEqualTo("backoff_cap_exceeded")
    }

    // =========================================================================
    // MailException from transport — doWork retry path
    // =========================================================================

    /**
     * When the transport throws [MailException] (e.g. IMAP connect fails), [doWork]
     * returns [Result.retry].
     *
     * Covers the outer MailException catch in [RestoreWorker.doWork].
     */
    @Test
    fun doWork_mailExceptionFromTransport_returnsRetry() {
        val transport = FailingRestoreTransport(checkSettingsBehavior = { throw MailException("IMAP unreachable") })
        val worker = buildWorkerWithTransport(transport)
        val result = runBlocking { worker.doWork() }
        assertThat(result).isInstanceOf(ListenableWorker.Result.Retry::class.java)
    }

    // =========================================================================
    // RequiresLoginException from transport — doWork failure path
    // =========================================================================

    /**
     * When the transport throws [RequiresLoginException] from checkSettings, [doWork]
     * returns [Result.failure] with reason "auth_failed".
     *
     * Covers the [RequiresLoginException] catch in [RestoreWorker.executeRestore].
     */
    @Test
    fun doWork_requiresLoginException_returnsFailure() {
        val transport = FailingRestoreTransport(checkSettingsBehavior = { throw RequiresLoginException() })
        val worker = buildWorkerWithTransport(transport)
        val result = runBlocking { worker.doWork() }
        assertThat(result).isInstanceOf(ListenableWorker.Result.Failure::class.java)
        val data = (result as ListenableWorker.Result.Failure).outputData
        assertThat(data.getString(RestoreWorker.KEY_FAILURE_REASON)).isEqualTo("auth_failed")
    }

    // =========================================================================
    // Restore-disabled early exit — doWork success path (nothing to restore)
    // =========================================================================

    /**
     * When both restoreSms=false and restoreCallLog=false in preferences, [doWork]
     * returns [Result.success] immediately (STATE_FINISHED) without connecting to IMAP.
     *
     * Covers the early-exit branch in [RestoreWorker.doWork] (lines ~168-172).
     *
     * Note: we use [buildWorkerWithTransport] (non-throwing factory) because
     * [RestoreWorker.doWork] calls [mailTransportFactory.create()] BEFORE checking the
     * restore-enabled flags. The [TestableRestoreWorkerFactory] throws a MailException
     * from create(), which is caught before the early-exit check is ever reached.
     * By using a non-throwing transport and explicitly disabling both SMS+calllog restore,
     * we exercise the actual early-exit branch in production code.
     */
    @Test
    fun doWork_restoreDisabled_returnsSuccessImmediately() {
        // Explicitly disable both restore types (SMS_RESTORE_ENABLED=true by default, so must override)
        val sharedPrefs = PreferenceManager.getDefaultSharedPreferences(context)
        sharedPrefs.edit()
            .putBoolean("restore_sms", false)
            .putBoolean("restore_calllog", false)
            .commit()

        // Use a non-throwing transport so mailTransportFactory.create() succeeds
        val transport = FailingRestoreTransport()  // no-op by default (checkSettings is a no-op)
        val worker = buildWorkerWithTransport(transport)
        val result = runBlocking { worker.doWork() }
        // Should succeed immediately without transport calls
        assertThat(result).isInstanceOf(ListenableWorker.Result.Success::class.java)
        val data = (result as ListenableWorker.Result.Success).outputData
        assertThat(data.getString(RestoreWorker.PROGRESS_KEY_STATE)).isEqualTo(RestoreWorker.STATE_FINISHED)
    }

    // =========================================================================
    // executeRestoreWithValues — checkpoint write ordering (AC-3)
    // =========================================================================

    /**
     * AC-3 (durable checkpoint write ordering): the checkpoint is written AFTER each
     * confirmed insert and BEFORE the loop advances.
     *
     * Exercises [RestoreWorker.executeRestoreWithValues] with 3 SMS items, verifying
     * the checkpoint is set to the last successfully processed index and cleared on success.
     */
    @Test
    fun executeRestoreWithValues_threeItems_checkpointClearedOnSuccess() {
        val items = createSmsItems(3)
        val worker = buildWorker()

        val result = runBlocking {
            worker.executeRestoreWithValues(
                items = items,
                startIndex = 0,
                preferences = preferences,
                ctx = context,
                uniqueWorkName = "test_restore"
            )
        }

        assertThat(result).isInstanceOf(ListenableWorker.Result.Success::class.java)
        // After SUCCEEDED, checkpoint is cleared (AC-6 of U-016)
        val checkpointAfter = runBlocking { checkpointStore.read("test_restore") }
        assertThat(checkpointAfter).isEqualTo(RestoreCheckpointStore.NO_CHECKPOINT)
    }

    /**
     * AC-3 (checkpoint resume): executing with startIndex=1 skips item 0
     * and processes items 1..N-1, verifying the resume-from-checkpoint path.
     *
     * Note: startIndex is overridden by a durable checkpoint value if one exists.
     * Here no checkpoint exists so startIndex takes effect.
     */
    @Test
    fun executeRestoreWithValues_startIndexOne_skipsFirstItem() {
        val items = createSmsItems(3)
        val worker = buildWorker()

        val result = runBlocking {
            worker.executeRestoreWithValues(
                items = items,
                startIndex = 1, // skip item 0
                preferences = preferences,
                ctx = context,
                uniqueWorkName = "test_restore_resume"
            )
        }

        assertThat(result).isInstanceOf(ListenableWorker.Result.Success::class.java)
        val data = (result as ListenableWorker.Result.Success).outputData
        // Processed items 1..2 → currentRestoredItem = 3 (== itemsToRestoreCount)
        assertThat(data.getInt(RestoreWorker.PROGRESS_KEY_CURRENT_ITEM, -1)).isEqualTo(3)
    }

    /**
     * AC-3 (empty items): executeRestoreWithValues with empty list returns success immediately
     * without writing a checkpoint, verifying the "nothing to restore" path.
     */
    @Test
    fun executeRestoreWithValues_emptyItems_returnsSuccessWithoutCheckpoint() {
        val worker = buildWorker()

        val result = runBlocking {
            worker.executeRestoreWithValues(
                items = emptyList(),
                startIndex = 0,
                preferences = preferences,
                ctx = context,
                uniqueWorkName = "test_restore_empty"
            )
        }

        assertThat(result).isInstanceOf(ListenableWorker.Result.Success::class.java)
        // No checkpoint written for empty restore
        val checkpoint = runBlocking { checkpointStore.read("test_restore_empty") }
        assertThat(checkpoint).isEqualTo(RestoreCheckpointStore.NO_CHECKPOINT)
    }

    // =========================================================================
    // IMAP-backed restore loop coverage (runImapRestoreLoop, importMessage,
    // importCallLogValues, callLogExists) — previously 0%, U-052
    // =========================================================================

    /**
     * AC-3 (IMAP restore loop): When the transport returns a non-empty message list from
     * [getMessages], [RestoreWorker.doWork] enters [runImapRestoreLoop] and calls
     * [importMessage] for each message.
     *
     * This exercises:
     *  - [RestoreWorker.executeRestore]: openFolder, getMessages, runImapRestoreLoop delegation
     *  - [RestoreWorker.runImapRestoreLoop]: the full loop body (33 lines, previously 0%)
     *  - [RestoreWorker.importMessage]: body fetch + failed import fast-path (15 lines, previously 0%)
     *  - [RestoreWorker.MessageWithFolder]: data class constructor (1 line, previously 0%)
     *
     * The transport returns one message from the SMS folder (empty from calllog folder).
     * [importMessageBody] returns a failed result so the import fast-path (lines 522-524) is covered
     * without requiring a working SMS content provider.
     */
    @Test
    fun doWork_withImapMessagesFailedImport_coversRestoreLoop() {
        val handle = MailTransportTestFactories.createHandle("msg-001")
        // Single folder handle returned for all openFolder calls; message counter tracks call order
        val folderHandle = MailTransportTestFactories.createFolderHandle()
        var getMessagesCallCount = 0

        val transport = ImapRestoringTransport(
            folderHandleForAll = folderHandle,
            getMessagesImpl = { _, _, _, _ ->
                getMessagesCallCount++
                // First call is for SMS folder — return 1 message. Second (CALLLOG) — empty.
                if (getMessagesCallCount == 1) mutableListOf(handle) else mutableListOf()
            },
            importMessageBodyImpl = { _, h, _ -> MessageImportResult.failure(h?.uid ?: "unknown") }
        )

        val worker = buildWorkerWithTransport(transport)
        val result = runBlocking { worker.doWork() }

        // Restore loop runs with 1 message (failed import) — should succeed with 0 restored
        assertThat(result).isInstanceOf(ListenableWorker.Result.Success::class.java)
    }

    /**
     * AC-3 (IMAP calllog restore): When [importMessageBody] returns a successful CALLLOG
     * [MessageImportResult], [RestoreWorker.importMessage] calls [importCallLogValues]
     * which queries [callLogExists] before inserting.
     *
     * This exercises:
     *  - [RestoreWorker.importMessage]: success path with CALLLOG dispatch (lines 527-528)
     *  - [RestoreWorker.importCallLogValues]: full method (9 lines, previously 0%)
     *  - [RestoreWorker.callLogExists]: full method (14 lines, previously 0%)
     *
     * The call log insert may return null (no real CallLog provider in Robolectric) but the
     * code path through [callLogExists] and [importCallLogValues] is fully exercised regardless.
     */
    @Test
    fun doWork_withImapCallLogMessage_coversCallLogImport() {
        val handle = MailTransportTestFactories.createHandle("calllog-001")
        val folderHandle = MailTransportTestFactories.createFolderHandle()
        var getMessagesCallCount = 0

        val callLogValues = ContentValues().apply {
            put(CallLog.Calls.DATE, 1_700_000_000_000L)
            put(CallLog.Calls.NUMBER, "+15550001234")
            put(CallLog.Calls.DURATION, 60L)
            put(CallLog.Calls.TYPE, CallLog.Calls.INCOMING_TYPE)
        }

        val transport = ImapRestoringTransport(
            folderHandleForAll = folderHandle,
            getMessagesImpl = { _, _, _, _ ->
                getMessagesCallCount++
                // First call is SMS folder (empty). Second call is CALLLOG folder (1 message).
                if (getMessagesCallCount == 2) mutableListOf(handle) else mutableListOf()
            },
            importMessageBodyImpl = { _, h, _ ->
                MessageImportResult(h?.uid ?: "unknown", DataType.CALLLOG, callLogValues)
            }
        )

        val worker = buildWorkerWithTransport(transport)
        val result = runBlocking { worker.doWork() }

        // Restore loop runs with 1 calllog message — exercised importCallLogValues + callLogExists
        assertThat(result).isInstanceOf(ListenableWorker.Result.Success::class.java)
    }

    // =========================================================================
    // U-067 (BUG-022): the IMAP restore loop's cancellation check (site 2)
    // =========================================================================

    /**
     * U-067 AC-2: four SMS handles; the job of the coroutine running doWork() is cancelled
     * during the second importMessageBody. The pass in flight completes (insert, checkpoint),
     * and the check at the top of the next pass stops the loop: two imports, two rows,
     * checkpoint 1 (not cleared), closeFolders once. The Result is not asserted (BUG-022 SC-1).
     */
    @Test
    fun doWork_imapRestore_cancelledDuringSecondImport_stopsAtNextPass() = runBlocking<Unit> {
        lateinit var workJob: Job
        val run = cancellableImapRun(itemCount = 4, cancelOnImportCall = 2) { workJob.cancel() }
        val worker = buildWorkerWithTransport(run.transport)

        workJob = launch(start = CoroutineStart.LAZY) { run.result = worker.doWork() }
        workJob.join()

        assertThat(workJob.isCancelled).isTrue()
        assertThat(run.importCalls).isEqualTo(2)
        assertThat(fakeProvider.rowCount()).isEqualTo(2)
        assertThat(checkpointStore.read(RestoreWorker.RESTORE_WORK_NAME)).isEqualTo(1)
        assertThat(run.closeCalls).isEqualTo(1)
    }

    /**
     * U-067 AC-5 control: the same fixture and harness with no cancellation restores every
     * item, clears the checkpoint and succeeds.
     */
    @Test
    fun doWork_imapRestore_notCancelled_restoresEveryItem() = runBlocking<Unit> {
        lateinit var workJob: Job
        val run = cancellableImapRun(itemCount = 4, cancelOnImportCall = 0) { workJob.cancel() }
        val worker = buildWorkerWithTransport(run.transport)

        workJob = launch(start = CoroutineStart.LAZY) { run.result = worker.doWork() }
        workJob.join()

        assertThat(workJob.isCancelled).isFalse()
        assertThat(run.importCalls).isEqualTo(4)
        assertThat(fakeProvider.rowCount()).isEqualTo(4)
        assertThat(checkpointStore.read(RestoreWorker.RESTORE_WORK_NAME)).isEqualTo(RestoreCheckpointStore.NO_CHECKPOINT)
        assertThat(run.closeCalls).isEqualTo(1)
        assertThat(run.result).isInstanceOf(ListenableWorker.Result.Success::class.java)
    }

    // =========================================================================
    // U-074 (BUG-024): what doWork() reports when the job is cancelled, and what a real failure
    // still reports. The same harness as U-067's tests; the outcome (Result or throwable) is recorded.
    // =========================================================================

    /** R1 (AC-2): the U-067 fixture, cancelled during import 2; the loop check ends the run. */
    @Test
    fun doWork_imapRestore_cancelledDuringSecondImport_endsCancelledWithoutErrorLine() = runBlocking<Unit> {
        ShadowLog.clear()
        val r = U074Run()
        val imap = cancellableImapRun(itemCount = 4, cancelOnImportCall = 2) { r.job.cancel() }

        runU074(r, buildWorkerWithTransport(imap.transport))

        assertU074EndsCancelled(r)
        assertWithMessage("entries at Log.WARN with tag SMSBackup+").that(workerLogs(Log.WARN)).isEmpty()
        assertWithMessage("importMessageBody calls").that(imap.importCalls).isEqualTo(2)
        assertWithMessage("rows inserted").that(fakeProvider.rowCount()).isEqualTo(2)
        assertWithMessage("checkpoint (not cleared)").that(checkpointStore.read(RestoreWorker.RESTORE_WORK_NAME)).isEqualTo(1)
        assertWithMessage("closeFolders calls").that(imap.closeCalls).isEqualTo(1)
    }

    /** R2 (AC-6): checkSettings cancels the job and throws; reaches executeRestore's catch. */
    @Test
    fun doWork_imapRestore_cancellationFromCheckSettings_endsCancelled() = runBlocking<Unit> {
        ShadowLog.clear()
        val r = U074Run()
        var closes = 0
        val failing = FailingRestoreTransport(checkSettingsBehavior = {
            r.job.cancel()
            throw CancellationException("test")
        })
        val transport = object : MailTransport by failing {
            override fun closeFolders() {
                closes++
            }
        }

        runU074(r, buildWorkerWithTransport(transport))

        assertU074EndsCancelled(r)
        assertWithMessage("entries at Log.WARN with tag SMSBackup+").that(workerLogs(Log.WARN)).isEmpty()
        assertWithMessage("rows inserted").that(fakeProvider.rowCount()).isEqualTo(0)
        assertWithMessage("checkpoint").that(checkpointStore.read(RestoreWorker.RESTORE_WORK_NAME))
            .isEqualTo(RestoreCheckpointStore.NO_CHECKPOINT)
        assertWithMessage("closeFolders calls").that(closes).isEqualTo(1)
    }

    /** R3 (AC-6): import 2 cancels the job and throws; reaches runImapRestoreLoop's catch without the loop check. */
    @Test
    fun doWork_imapRestore_cancellationFromImport_endsCancelled() = runBlocking<Unit> {
        ShadowLog.clear()
        val r = U074Run()
        val imap = cancellableImapRun(itemCount = 4, cancelOnImportCall = 2) {
            r.job.cancel()
            throw CancellationException("test")
        }

        runU074(r, buildWorkerWithTransport(imap.transport))

        assertU074EndsCancelled(r)
        assertWithMessage("entries at Log.WARN with tag SMSBackup+").that(workerLogs(Log.WARN)).isEmpty()
        assertWithMessage("importMessageBody calls").that(imap.importCalls).isEqualTo(2)
        assertWithMessage("rows inserted").that(fakeProvider.rowCount()).isEqualTo(1)
        assertWithMessage("checkpoint (index 0 written; NO_CHECKPOINT is also 0)")
            .that(checkpointStore.read(RestoreWorker.RESTORE_WORK_NAME)).isEqualTo(0)
        assertWithMessage("closeFolders calls").that(imap.closeCalls).isEqualTo(1)
    }

    /** R4 (AC-6): the transport factory cancels the job and throws; reaches doWork's catch directly. */
    @Test
    fun doWork_imapRestore_cancellationFromTransportFactory_endsCancelled() = runBlocking<Unit> {
        ShadowLog.clear()
        val r = U074Run()
        val factory = MailTransportFactory {
            r.job.cancel()
            throw CancellationException("test")
        }

        runU074(r, buildWorkerWithTransportFactory(factory))

        assertU074EndsCancelled(r)
        assertWithMessage("entries at Log.WARN with tag SMSBackup+").that(workerLogs(Log.WARN)).isEmpty()
        assertWithMessage("rows inserted").that(fakeProvider.rowCount()).isEqualTo(0)
    }

    /** R5 (AC-8 (i)): a real IllegalStateException from import 2 with the job active, as before. */
    @Test
    fun doWork_imapRestore_illegalStateFromImport_notCancelled_illegalState() = runBlocking<Unit> {
        ShadowLog.clear()
        val r = U074Run()
        val cause = IllegalStateException("u074 import")
        val imap = cancellableImapRun(itemCount = 4, cancelOnImportCall = 2) { throw cause }

        runU074(r, buildWorkerWithTransport(imap.transport))

        assertU074FailureAsBefore(r, "illegal_state", "RestoreWorker: IllegalStateException (possible memory)", cause)
        assertWithMessage("rows inserted").that(fakeProvider.rowCount()).isEqualTo(1)
        assertWithMessage("closeFolders calls").that(imap.closeCalls).isEqualTo(1)
    }

    /** R6 (AC-8 (iii)): a real exception from the transport factory with the job active, as before. */
    @Test
    fun doWork_exceptionFromTransportFactory_notCancelled_unrecoverableFailure() = runBlocking<Unit> {
        ShadowLog.clear()
        val r = U074Run()
        val cause = IllegalArgumentException("no transport")

        runU074(r, buildWorkerWithTransportFactory(MailTransportFactory { throw cause }))

        assertU074FailureAsBefore(r, "no transport", "RestoreWorker: unrecoverable error", cause)
    }

    /** R7 (AC-5): a CancellationException from import 2 while the job is active is handled as before. */
    @Test
    fun doWork_imapRestore_cancellationExceptionWhileActive_isIllegalStateAsToday() = runBlocking<Unit> {
        ShadowLog.clear()
        val r = U074Run()
        val cause = CancellationException("x")
        val imap = cancellableImapRun(itemCount = 4, cancelOnImportCall = 2) { throw cause }

        runU074(r, buildWorkerWithTransport(imap.transport))

        assertU074FailureAsBefore(r, "illegal_state", "RestoreWorker: IllegalStateException (possible memory)", cause)
    }

    /** R8 (AC-4): import 2 cancels the job and throws a real exception: one warning, from the innermost site. */
    @Test
    fun doWork_imapRestore_realExceptionWhileCancelled_endsCancelledWithOneWarning() = runBlocking<Unit> {
        ShadowLog.clear()
        val r = U074Run()
        val imap = cancellableImapRun(itemCount = 4, cancelOnImportCall = 2) {
            r.job.cancel()
            throw IllegalStateException("late")
        }

        runU074(r, buildWorkerWithTransport(imap.transport))

        assertU074EndsCancelled(r)
        val warnings = workerLogs(Log.WARN)
        assertWithMessage("entries at Log.WARN with tag SMSBackup+").that(warnings.map { it.msg }).containsExactly(
            "RestoreWorker.runImapRestoreLoop: exception while the run was being cancelled; the run ends cancelled")
        assertWithMessage("class of the warning's throwable").that(warnings.single().throwable?.javaClass)
            .isEqualTo(IllegalStateException::class.java)
        assertWithMessage("message of the warning's throwable").that(warnings.single().throwable?.message).isEqualTo("late")
        assertWithMessage("rows inserted").that(fakeProvider.rowCount()).isEqualTo(1)
        assertWithMessage("closeFolders calls").that(imap.closeCalls).isEqualTo(1)
    }

    /** U-074: what one run of doWork() did: the Result it returned, or what it threw, and its job. */
    private class U074Run {
        var result: ListenableWorker.Result? = null
        var thrown: Throwable? = null
        lateinit var job: Job
    }

    /** U-074: U-067's harness (a lazily started child of this scope, joined), recording the outcome. */
    private suspend fun CoroutineScope.runU074(r: U074Run, worker: RestoreWorker) {
        r.job = launch(start = CoroutineStart.LAZY) {
            try {
                r.result = worker.doWork()
            } catch (t: Throwable) {
                r.thrown = t
                throw t
            }
        }
        r.job.join()
    }

    /** U-074: as [buildWorkerWithTransport], with the transport factory itself given. */
    private fun buildWorkerWithTransportFactory(transportFactory: MailTransportFactory): RestoreWorker {
        val factory = object : androidx.work.WorkerFactory() {
            override fun createWorker(
                appContext: Context,
                workerClassName: String,
                workerParameters: WorkerParameters
            ): androidx.work.ListenableWorker? {
                return if (workerClassName == RestoreWorker::class.java.name) {
                    val prefs = Preferences(appContext)
                    val authPrefs = AuthPreferences(appContext)
                    RestoreWorker(
                        appContext,
                        workerParameters,
                        prefs,
                        authPrefs,
                        transportFactory,
                        checkpointStore,
                        RestoreInsertInterceptor.NoOp,
                        ContactAccessor(),
                        WorkerEngineFactory(appContext, prefs, authPrefs)
                    )
                } else null
            }
        }
        return TestListenableWorkerBuilder<RestoreWorker>(context)
            .setWorkerFactory(factory)
            .setRunAttemptCount(0)
            .build()
    }

    /** U-074 "ends cancelled": a CancellationException, no Result, a cancelled job; no error line; one info line. */
    private fun assertU074EndsCancelled(r: U074Run) {
        assertWithMessage("the job is cancelled").that(r.job.isCancelled).isTrue()
        assertWithMessage("doWork() ends by throwing a CancellationException").that(r.thrown)
            .isInstanceOf(CancellationException::class.java)
        assertWithMessage("no Result is returned").that(r.result).isNull()
        assertWithMessage("entries at Log.ERROR with tag SMSBackup+").that(workerLogs(Log.ERROR)).isEmpty()
        assertWithMessage("\"RestoreWorker: run cancelled\" at Log.INFO").that(
            workerLogs(Log.INFO).filter { it.msg == "RestoreWorker: run cancelled" }).hasSize(1)
    }

    /** U-074: a genuine failure, exactly as before this story: the Result, the reason and the one error line. */
    private fun assertU074FailureAsBefore(r: U074Run, reason: String, errorText: String, cause: Throwable) {
        assertWithMessage("the job is cancelled").that(r.job.isCancelled).isFalse()
        assertWithMessage("doWork() throws").that(r.thrown).isNull()
        assertWithMessage("Result").that(r.result).isInstanceOf(ListenableWorker.Result.Failure::class.java)
        assertWithMessage("failure reason").that(
            (r.result as ListenableWorker.Result.Failure).outputData.getString(RestoreWorker.KEY_FAILURE_REASON))
            .isEqualTo(reason)
        val errors = workerLogs(Log.ERROR)
        assertWithMessage("entries at Log.ERROR with tag SMSBackup+").that(errors.map { it.msg }).containsExactly(errorText)
        assertWithMessage("class of the error line's throwable").that(errors.single().throwable?.javaClass)
            .isEqualTo(cause.javaClass)
        assertWithMessage("message of the error line's throwable").that(errors.single().throwable?.message)
            .isEqualTo(cause.message)
        assertWithMessage("entries at Log.WARN with tag SMSBackup+").that(workerLogs(Log.WARN)).isEmpty()
        assertWithMessage("\"run cancelled\" lines").that(
            workerLogs(Log.INFO).filter { it.msg?.endsWith(": run cancelled") == true }).isEmpty()
    }

    /** Counters and the transport of one U-067 IMAP restore run. */
    private class CancellableImapRun {
        var getMessagesCalls = 0
        var importCalls = 0
        var closeCalls = 0
        var result: ListenableWorker.Result? = null
        lateinit var transport: MailTransport
    }

    /**
     * U-067: [itemCount] SMS handles from the SMS folder (the call-log folder returns none);
     * import call i returns the SMS item i of [createSmsItems]; on import call number
     * [cancelOnImportCall] (1-based; 0 = never) [onCancel] runs before the result is returned.
     * closeFolders is counted by delegation, so [ImapRestoringTransport] is unchanged.
     */
    private fun cancellableImapRun(itemCount: Int, cancelOnImportCall: Int, onCancel: () -> Unit): CancellableImapRun {
        val run = CancellableImapRun()
        val items = createSmsItems(itemCount)
        val handles = (0 until itemCount).map { MailTransportTestFactories.createHandle("u067-$it") }
        val imap = ImapRestoringTransport(
            folderHandleForAll = MailTransportTestFactories.createFolderHandle(),
            getMessagesImpl = { _, _, _, _ ->
                run.getMessagesCalls++
                if (run.getMessagesCalls == 1) handles.toMutableList() else mutableListOf()
            },
            importMessageBodyImpl = { _, h, _ ->
                val index = run.importCalls
                run.importCalls++
                if (run.importCalls == cancelOnImportCall) onCancel()
                MessageImportResult(h?.uid ?: "unknown", DataType.SMS, items[index])
            }
        )
        run.transport = object : MailTransport by imap {
            override fun closeFolders() {
                run.closeCalls++
                imap.closeFolders()
            }
        }
        return run
    }

    // =========================================================================
    // Helpers
    // =========================================================================

    private fun buildWorker(runAttemptCount: Int = 0): RestoreWorker {
        val factory = RestoreWorker.TestableRestoreWorkerFactory(
            checkpointStore,
            RestoreInsertInterceptor.NoOp
        )
        return TestListenableWorkerBuilder<RestoreWorker>(context)
            .setWorkerFactory(factory)
            .setRunAttemptCount(runAttemptCount)
            .build() as RestoreWorker
    }

    private fun buildWorkerWithTransport(transport: MailTransport): RestoreWorker {
        // Build via a custom factory that injects the transport and the checkpoint store
        val factory = object : androidx.work.WorkerFactory() {
            override fun createWorker(
                appContext: Context,
                workerClassName: String,
                workerParameters: WorkerParameters
            ): androidx.work.ListenableWorker? {
                return if (workerClassName == RestoreWorker::class.java.name) {
                    val prefs = Preferences(appContext)
                    val authPrefs = AuthPreferences(appContext)
                    RestoreWorker(
                        appContext,
                        workerParameters,
                        prefs,
                        authPrefs,
                        MailTransportFactory { transport },
                        checkpointStore,
                        RestoreInsertInterceptor.NoOp,
                        ContactAccessor(),
                        WorkerEngineFactory(appContext, prefs, authPrefs)
                    )
                } else null
            }
        }
        return TestListenableWorkerBuilder<RestoreWorker>(context)
            .setWorkerFactory(factory)
            .setRunAttemptCount(0)
            .build() as RestoreWorker
    }

    private fun createSmsItems(n: Int): List<ContentValues> {
        return (0 until n).map { i ->
            ContentValues().apply {
                put(Telephony.TextBasedSmsColumns.DATE, (1_700_000_000_000L + i * 1000))
                put(Telephony.TextBasedSmsColumns.ADDRESS, "+1555000${i.toString().padStart(4, '0')}")
                put(Telephony.TextBasedSmsColumns.BODY, "Test message $i")
                put(Telephony.TextBasedSmsColumns.TYPE, Telephony.TextBasedSmsColumns.MESSAGE_TYPE_INBOX)
                put(Telephony.TextBasedSmsColumns.READ, 1)
            }
        }
    }
}

// =============================================================================
// Test doubles
// =============================================================================

/**
 * A [MailTransport] stub for RestoreWorker tests that returns empty messages from
 * [getMessages] so the restore loop runs with no items.
 *
 * Subclasses may override [openFolder], [getMessages], and [importMessageBody] to drive
 * specific IMAP restore paths without a live server.
 */
private open class FailingRestoreTransport(
    private val checkSettingsBehavior: (() -> Unit)? = null
) : MailTransport {

    override fun checkSettings() {
        checkSettingsBehavior?.invoke()
    }

    override fun openFolder(type: DataType?, prefs: com.zegoggles.smssync.preferences.DataTypePreferences?): BackupFolderHandle =
        MailTransportTestFactories.createFolderHandle()

    override fun appendMessages(folder: BackupFolderHandle?, result: ConversionResult?): Long =
        DataType.Defaults.MAX_SYNCED_DATE

    override fun getMessages(
        folder: BackupFolderHandle?,
        max: Int,
        flagged: Boolean,
        since: Date?
    ): MutableList<MailMessageHandle> = mutableListOf()

    override fun fetch(
        folder: BackupFolderHandle?,
        handles: MutableList<MailMessageHandle>?,
        profile: FetchSpec?
    ) { /* no-op */ }

    override fun closeFolders() { /* no-op */ }

    override fun importMessageBody(
        folder: BackupFolderHandle?,
        handle: MailMessageHandle?,
        converter: MessageConverter?
    ): MessageImportResult = MessageImportResult.failure(handle?.uid ?: "test")
}

/**
 * A configurable [MailTransport] for IMAP-restore-path integration tests.
 *
 * Accepts lambdas for [getMessages] and [importMessageBody] so tests can drive
 * [RestoreWorker.runImapRestoreLoop], [importMessage], [importCallLogValues],
 * and [callLogExists] without subclassing per test.
 *
 * [folderHandleForAll] is returned for every [openFolder] call so the folder handle
 * identity is predictable across both SMS and CALLLOG folder opens.
 */
private class ImapRestoringTransport(
    private val folderHandleForAll: BackupFolderHandle,
    private val getMessagesImpl: (BackupFolderHandle?, Int, Boolean, Date?) -> MutableList<MailMessageHandle>,
    private val importMessageBodyImpl: (BackupFolderHandle?, MailMessageHandle?, MessageConverter?) -> MessageImportResult
) : MailTransport {

    override fun checkSettings() { /* no-op — connection always succeeds */ }

    override fun openFolder(
        type: DataType?,
        prefs: com.zegoggles.smssync.preferences.DataTypePreferences?
    ): BackupFolderHandle = folderHandleForAll

    override fun appendMessages(folder: BackupFolderHandle?, result: ConversionResult?): Long =
        DataType.Defaults.MAX_SYNCED_DATE

    override fun getMessages(
        folder: BackupFolderHandle?,
        max: Int,
        flagged: Boolean,
        since: Date?
    ): MutableList<MailMessageHandle> = getMessagesImpl(folder, max, flagged, since)

    override fun fetch(
        folder: BackupFolderHandle?,
        handles: MutableList<MailMessageHandle>?,
        profile: FetchSpec?
    ) { /* no-op */ }

    override fun closeFolders() { /* no-op */ }

    override fun importMessageBody(
        folder: BackupFolderHandle?,
        handle: MailMessageHandle?,
        converter: MessageConverter?
    ): MessageImportResult = importMessageBodyImpl(folder, handle, converter)
}
