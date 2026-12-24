package com.zegoggles.smssync.service

import android.app.ForegroundServiceStartNotAllowedException
import android.app.InvalidForegroundServiceTypeException
import android.app.MissingForegroundServiceTypeException
import android.content.Context
import android.content.pm.ServiceInfo
import android.util.Log
import androidx.preference.PreferenceManager
import androidx.work.ForegroundInfo
import androidx.work.ForegroundUpdater
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.testing.TestForegroundUpdater
import androidx.work.testing.TestListenableWorkerBuilder
import com.google.common.truth.Truth.assertWithMessage
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.SettableFuture
import com.zegoggles.smssync.App
import com.zegoggles.smssync.contacts.ContactAccessor
import com.zegoggles.smssync.di.MailTransportFactory
import com.zegoggles.smssync.mail.DataType
import com.zegoggles.smssync.mail.transport.MailException
import com.zegoggles.smssync.mail.transport.MailTransport
import com.zegoggles.smssync.preferences.AuthPreferences
import com.zegoggles.smssync.preferences.Preferences
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLog
import java.util.UUID
import java.util.concurrent.CancellationException

/*
 * U-075 (BUG-029): how BackupWorker.doWork asks for the foreground, and what it does when the
 * request is refused. The refusal (android.app.ForegroundServiceStartNotAllowedException) exists
 * from API 31 and the foreground-service type exceptions from API 34, so the main class runs at
 * SDK 35 (plan P-1). The declarations at the top level of this file name no class above API 24:
 * the API 24 class at the end of the file loads them in a sandbox where those classes do not exist.
 */

/** U-075: the order of what a run did: foreground requests, transport creations, provider queries. */
internal class ForegroundCallLog {
    val events = mutableListOf<String>()
    val infos = mutableListOf<ForegroundInfo>()
    val foregroundCalls: Int get() = infos.size

    fun record(info: ForegroundInfo) {
        events.add(FOREGROUND)
        infos.add(info)
    }

    companion object {
        const val FOREGROUND = "foreground"
        const val CREATE = "create"
        const val QUERY = "query"
    }
}

/** U-075: records each request and completes it at once, as the builder's default updater does. */
internal class CountingForegroundUpdater(private val calls: ForegroundCallLog) : ForegroundUpdater {
    private val delegate = TestForegroundUpdater()

    override fun setForegroundAsync(context: Context, id: UUID, foregroundInfo: ForegroundInfo): ListenableFuture<Void> {
        calls.record(foregroundInfo)
        return delegate.setForegroundAsync(context, id, foregroundInfo)
    }
}

/** U-075: records the request, then throws [error]'s result from the call itself. */
internal class ThrowingForegroundUpdater(
    private val calls: ForegroundCallLog,
    private val error: () -> Throwable
) : ForegroundUpdater {
    override fun setForegroundAsync(context: Context, id: UUID, foregroundInfo: ForegroundInfo): ListenableFuture<Void> {
        calls.record(foregroundInfo)
        throw error()
    }
}

/** U-075: records the request and returns a future that has already failed with [error]'s result. */
internal class FailedFutureForegroundUpdater(
    private val calls: ForegroundCallLog,
    private val error: () -> Throwable
) : ForegroundUpdater {
    override fun setForegroundAsync(context: Context, id: UUID, foregroundInfo: ForegroundInfo): ListenableFuture<Void> {
        calls.record(foregroundInfo)
        return Futures.immediateFailedFuture<Void>(error())
    }
}

/** U-075: records the request and returns [future], which the test fails later (WorkManager's own form). */
internal class PendingFutureForegroundUpdater(private val calls: ForegroundCallLog) : ForegroundUpdater {
    val future: SettableFuture<Void> = SettableFuture.create<Void>()

    override fun setForegroundAsync(context: Context, id: UUID, foregroundInfo: ForegroundInfo): ListenableFuture<Void> {
        calls.record(foregroundInfo)
        return future
    }
}

/** U-075: log reading shared by the two worker test files. */
internal object ForegroundTestLog {
    const val TAG = "SMSBackup+"
    const val BACKUP_PREFIX = "BackupWorker: foreground start not allowed; continuing without the foreground"
    const val RESTORE_PREFIX = "RestoreWorker: foreground start not allowed; continuing without the foreground"

    /** Every entry, under any tag and at any level, whose text starts with [prefix]. */
    fun withPrefix(prefix: String): List<ShadowLog.LogItem> =
        ShadowLog.getLogs().filter { it.msg?.startsWith(prefix) == true }

    fun errors(): List<ShadowLog.LogItem> = ShadowLog.getLogsForTag(TAG).filter { it.type == Log.ERROR }

    fun hasDebugLine(text: String): Boolean = ShadowLog.getLogsForTag(TAG).any { it.type == Log.DEBUG && it.msg == text }

    /** The warning of the story's Terms, exactly once, with the refusal's simple class name and no throwable. */
    fun assertRefusalLoggedOnce(prefix: String, simpleClassName: String) {
        val hits = withPrefix(prefix)
        assertWithMessage("entries whose text starts with the refusal warning's prefix").that(hits).hasSize(1)
        val warning = hits.single()
        assertWithMessage("level of the refusal warning").that(warning.type).isEqualTo(Log.WARN)
        assertWithMessage("tag of the refusal warning").that(warning.tag).isEqualTo(TAG)
        assertWithMessage("text of the refusal warning").that(warning.msg).isEqualTo("$prefix ($simpleClassName)")
        assertWithMessage("throwable of the refusal warning").that(warning.throwable).isNull()
        assertWithMessage("entries at Log.ERROR with tag $TAG").that(errors()).isEmpty()
    }
}

/** U-075: one worker built for one run, with the updater and transport factory the test chooses. */
internal fun foregroundTestBackupWorker(
    context: Context,
    tags: List<String>,
    updater: ForegroundUpdater?,
    transportFactory: MailTransportFactory
): BackupWorker {
    val factory = object : WorkerFactory() {
        override fun createWorker(appContext: Context, workerClassName: String,
                                  workerParameters: WorkerParameters): ListenableWorker? {
            if (workerClassName != BackupWorker::class.java.name) return null
            val prefs = Preferences(appContext)
            val authPrefs = AuthPreferences(appContext)
            return BackupWorker(appContext, workerParameters, prefs, authPrefs, transportFactory,
                ContactAccessor(), WorkerEngineFactory(appContext, prefs, authPrefs))
        }
    }
    val builder = TestListenableWorkerBuilder<BackupWorker>(context)
        .setWorkerFactory(factory)
        .setTags(tags)
        .setRunAttemptCount(0) // a first run, as WorkManager starts it; the builder's default is 1
    if (updater != null) builder.setForegroundUpdater(updater)
    return builder.build()
}

/** U-075: a transport factory that records each create() and then fails, as BackupWorkerIntegrationTest's does. */
internal fun failingTransportFactory(calls: ForegroundCallLog): MailTransportFactory = MailTransportFactory {
    calls.events.add(ForegroundCallLog.CREATE)
    throw MailException("U-075: no transport in this test")
}

/** U-075: a transport factory that records each create() and returns [transport]. */
internal fun recordingTransportFactory(calls: ForegroundCallLog, transport: MailTransport): MailTransportFactory =
    MailTransportFactory {
        calls.events.add(ForegroundCallLog.CREATE)
        transport
    }

/** U-075: the tags WorkManagerScheduler gives a run: the worker's class name and the type. */
internal fun foregroundTestTags(type: String?): List<String> =
    listOfNotNull(BackupWorker::class.java.name, type)

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class BackupWorkerForegroundTest {

    private lateinit var context: Context
    private lateinit var harness: LateSmsHarness

    private class AutomaticCase(val label: String, val tag: String?, val logged: String)

    companion object {
        /** Fixture values; none is personal data. The sender is alphanumeric so no id or date can contain it. */
        const val ADDRESS = "U075SENDER"
        const val BODY = "u075 body kiwi"
        const val SMS_FOLDER = "u075-sms-folder"
        const val CALL_FOLDER = "u075-call-folder"
        private val AUTOMATIC_CASES = listOf(
            AutomaticCase("INCOMING", BackupType.INCOMING.name, "INCOMING"),
            AutomaticCase("REGULAR", BackupType.REGULAR.name, "REGULAR"),
            AutomaticCase("BROADCAST_INTENT tag", BackupType.BROADCAST_INTENT.name, "BROADCAST_INTENT"),
            AutomaticCase("no type tag", null, "BROADCAST_INTENT")
        )
    }

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        context = RuntimeEnvironment.application
        ShadowLog.clear()
        harness = LateSmsHarness(context)
        PreferenceManager.getDefaultSharedPreferences(context).edit()
            .putString("imap_folder", SMS_FOLDER)
            .putString("imap_folder_calllog", CALL_FOLDER)
            .putBoolean("enable_auto_sync", true) // U-083: with auto backup off, INCOMING and REGULAR end at once
            .commit()
        // A known contact, so that PersonLookup does not take its verbose "unknown address" branch
        // (an existing line outside this story, ruling 39 of the decision appendix).
        harness.registerContacts().contacts[ADDRESS] = 7L to 70L
        harness.sms.add(date = SmsFixture.D, address = ADDRESS, body = BODY)
    }

    // ---------------------------------------------------------------------------------------
    // AC-1, AC-2: a user-started backup whose foreground start is refused still runs
    // ---------------------------------------------------------------------------------------

    @Test
    fun manual_foregroundRefused_continuesAndBacksUp() {
        val calls = ForegroundCallLog()
        val transport = RecordingTransport()
        val updater = ThrowingForegroundUpdater(calls) { ForegroundServiceStartNotAllowedException("test") }

        val result = runBlocking {
            foregroundTestBackupWorker(context, foregroundTestTags(BackupType.MANUAL.name), updater,
                recordingTransportFactory(calls, transport)).doWork()
        }

        assertBackedUpOnce(result, transport)
        ForegroundTestLog.assertRefusalLoggedOnce(ForegroundTestLog.BACKUP_PREFIX, "ForegroundServiceStartNotAllowedException")
        assertWithMessage("the starting line").that(
            ForegroundTestLog.hasDebugLine("BackupWorker.doWork: starting backup, type=MANUAL, attempt=0")).isTrue()
        assertNoFixtureValueLogged()
    }

    /** AC-1 control, and the probe that U-070's fixtures run at this SDK level (plan P-1). */
    @Test
    fun manual_foregroundAllowed_backsUp_control() {
        val calls = ForegroundCallLog()
        val transport = RecordingTransport()

        val result = runBlocking {
            foregroundTestBackupWorker(context, foregroundTestTags(BackupType.MANUAL.name), null,
                recordingTransportFactory(calls, transport)).doWork()
        }

        assertBackedUpOnce(result, transport)
        assertWithMessage("refusal warnings").that(ForegroundTestLog.withPrefix(ForegroundTestLog.BACKUP_PREFIX)).isEmpty()
        assertWithMessage("entries at Log.ERROR").that(ForegroundTestLog.errors()).isEmpty()
        assertNoFixtureValueLogged()
    }

    @Test
    fun skip_foregroundRefused_sameOutcomeAsAllowed() {
        val allowed = runBlocking {
            foregroundTestBackupWorker(context, foregroundTestTags(BackupType.SKIP.name), null,
                recordingTransportFactory(ForegroundCallLog(), RecordingTransport())).doWork()
        }
        val allowedWatermark = harness.watermark()
        assertWithMessage("control: the SMS watermark after an allowed Skip").that(allowedWatermark).isEqualTo(SmsFixture.D)
        harness.dataTypePreferences.setMaxSyncedDate(DataType.SMS, DataType.Defaults.MAX_SYNCED_DATE)
        ShadowLog.clear()

        val calls = ForegroundCallLog()
        val refused = runBlocking {
            foregroundTestBackupWorker(context, foregroundTestTags(BackupType.SKIP.name),
                ThrowingForegroundUpdater(calls) { ForegroundServiceStartNotAllowedException("test") },
                recordingTransportFactory(calls, RecordingTransport())).doWork()
        }

        assertWithMessage("Result of a refused Skip against an allowed one").that(refused).isEqualTo(allowed)
        assertWithMessage("SMS watermark of a refused Skip against an allowed one").that(harness.watermark()).isEqualTo(allowedWatermark)
        ForegroundTestLog.assertRefusalLoggedOnce(ForegroundTestLog.BACKUP_PREFIX, "ForegroundServiceStartNotAllowedException")
        assertWithMessage("the starting line").that(
            ForegroundTestLog.hasDebugLine("BackupWorker.doWork: starting backup, type=SKIP, attempt=0")).isTrue()
        assertNoFixtureValueLogged()
    }

    /** The refusal as WorkManager's own updater delivers it when the future has completed already. */
    @Test
    fun manual_foregroundRefusedThroughFailedFuture_continuesAndBacksUp() {
        val calls = ForegroundCallLog()
        val transport = RecordingTransport()
        val updater = FailedFutureForegroundUpdater(calls) { ForegroundServiceStartNotAllowedException("test") }

        val result = runBlocking {
            foregroundTestBackupWorker(context, foregroundTestTags(BackupType.MANUAL.name), updater,
                recordingTransportFactory(calls, transport)).doWork()
        }

        assertBackedUpOnce(result, transport)
        ForegroundTestLog.assertRefusalLoggedOnce(ForegroundTestLog.BACKUP_PREFIX, "ForegroundServiceStartNotAllowedException")
    }

    /** The refusal as WorkManager's own updater delivers it in production: the future fails after doWork suspended. */
    @Test
    fun manual_foregroundRefusedThroughPendingFuture_continuesAndBacksUp() = runBlocking<Unit> {
        val calls = ForegroundCallLog()
        val transport = RecordingTransport()
        val updater = PendingFutureForegroundUpdater(calls)

        val run = async(start = CoroutineStart.UNDISPATCHED) {
            foregroundTestBackupWorker(context, foregroundTestTags(BackupType.MANUAL.name), updater,
                recordingTransportFactory(calls, transport)).doWork()
        }
        assertWithMessage("doWork() is suspended in its foreground request, before create()").that(
            run.isActive && calls.foregroundCalls == 1 && !calls.events.contains(ForegroundCallLog.CREATE)).isTrue()
        updater.future.setException(ForegroundServiceStartNotAllowedException("test"))
        val result = run.await()

        assertBackedUpOnce(result, transport)
        ForegroundTestLog.assertRefusalLoggedOnce(ForegroundTestLog.BACKUP_PREFIX, "ForegroundServiceStartNotAllowedException")
    }

    // ---------------------------------------------------------------------------------------
    // AC-3: automatic backups do not ask for the foreground
    // ---------------------------------------------------------------------------------------

    @Test
    fun automaticTypes_doNotRequestForeground() {
        for (case in AUTOMATIC_CASES) {
            ShadowLog.clear()
            val calls = ForegroundCallLog()

            val result = runBlocking {
                foregroundTestBackupWorker(context, foregroundTestTags(case.tag), CountingForegroundUpdater(calls),
                    failingTransportFactory(calls)).doWork()
            }

            assertWithMessage("${case.label}: foreground requests").that(calls.foregroundCalls).isEqualTo(0)
            assertWithMessage("${case.label}: transport factory create() calls").that(
                calls.events.count { it == ForegroundCallLog.CREATE }).isEqualTo(1)
            assertWithMessage("${case.label}: the starting line").that(ForegroundTestLog.hasDebugLine(
                "BackupWorker.doWork: starting backup, type=${case.logged}, attempt=0")).isTrue()
            assertWithMessage("${case.label}: Result").that(result).isEqualTo(ListenableWorker.Result.retry())
        }
    }

    @Test
    fun automaticTypes_foregroundRefused_runAsToday() {
        for (case in AUTOMATIC_CASES) {
            ShadowLog.clear()
            val calls = ForegroundCallLog()
            val updater = ThrowingForegroundUpdater(calls) { ForegroundServiceStartNotAllowedException("test") }

            val result = runBlocking {
                foregroundTestBackupWorker(context, foregroundTestTags(case.tag), updater,
                    failingTransportFactory(calls)).doWork()
            }

            assertWithMessage("${case.label}: Result").that(result).isEqualTo(ListenableWorker.Result.retry())
            assertWithMessage("${case.label}: refusal warnings").that(
                ForegroundTestLog.withPrefix(ForegroundTestLog.BACKUP_PREFIX)).isEmpty()
            assertWithMessage("${case.label}: foreground requests").that(calls.foregroundCalls).isEqualTo(0)
        }
    }

    // ---------------------------------------------------------------------------------------
    // AC-4: a user-started backup still asks once, first, with today's notification
    // ---------------------------------------------------------------------------------------

    @Test
    fun userStartedTypes_requestForegroundOnce() {
        for (type in listOf(BackupType.MANUAL, BackupType.SKIP)) {
            val calls = ForegroundCallLog()
            harness.sms.beforeQuery = { calls.events.add(ForegroundCallLog.QUERY) }

            val result = runBlocking {
                foregroundTestBackupWorker(context, foregroundTestTags(type.name), CountingForegroundUpdater(calls),
                    recordingTransportFactory(calls, RecordingTransport())).doWork()
            }

            assertWithMessage("$type: Result").that(result).isInstanceOf(ListenableWorker.Result.Success::class.java)
            assertWithMessage("$type: foreground requests").that(calls.foregroundCalls).isEqualTo(1)
            assertWithMessage("$type: first event of the run").that(calls.events.first()).isEqualTo(ForegroundCallLog.FOREGROUND)
            assertWithMessage("$type: create() after the request").that(calls.events.indexOf(ForegroundCallLog.CREATE)).isGreaterThan(0)
            assertWithMessage("$type: provider queries made").that(calls.events.count { it == ForegroundCallLog.QUERY }).isAtLeast(1)
            assertWithMessage("$type: first provider query after the request").that(
                calls.events.indexOf(ForegroundCallLog.QUERY)).isGreaterThan(0)
            val info = calls.infos.single()
            assertWithMessage("$type: notification id").that(info.notificationId).isEqualTo(1)
            assertWithMessage("$type: notification channel").that(info.notification.channelId).isEqualTo(App.CHANNEL_ID)
            assertWithMessage("$type: foreground-service type").that(info.foregroundServiceType).isEqualTo(
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        }
    }

    // ---------------------------------------------------------------------------------------
    // AC-5: nothing but the refusal is swallowed
    // ---------------------------------------------------------------------------------------

    @Test
    fun foreground_otherIllegalState_propagates() {
        assertForegroundErrorPropagates(context, harness, "IllegalStateException") { IllegalStateException("x") }
    }

    @Test
    fun foreground_typeException_propagates() {
        assertForegroundErrorPropagates(context, harness, "InvalidForegroundServiceTypeException") {
            InvalidForegroundServiceTypeException("x")
        }
        assertForegroundErrorPropagates(context, harness, "MissingForegroundServiceTypeException") {
            MissingForegroundServiceTypeException("x")
        }
    }

    @Test
    fun foreground_securityException_propagates() {
        assertForegroundErrorPropagates(context, harness, "SecurityException") { SecurityException("x") }
    }

    @Test
    fun foreground_cancelled_endsCancelled() = runBlocking<Unit> {
        val calls = ForegroundCallLog()
        harness.sms.beforeQuery = { calls.events.add(ForegroundCallLog.QUERY) }
        lateinit var workJob: Job
        var thrown: Throwable? = null
        var result: ListenableWorker.Result? = null
        val worker = foregroundTestBackupWorker(context, foregroundTestTags(BackupType.MANUAL.name),
            ThrowingForegroundUpdater(calls) {
                workJob.cancel()
                CancellationException("test")
            },
            failingTransportFactory(calls))

        workJob = launch(start = CoroutineStart.LAZY) {
            try {
                result = worker.doWork()
            } catch (t: Throwable) {
                thrown = t
                throw t
            }
        }
        workJob.join()

        assertWithMessage("the job is cancelled").that(workJob.isCancelled).isTrue()
        assertWithMessage("doWork() ends by throwing a CancellationException").that(thrown).isInstanceOf(
            CancellationException::class.java)
        assertWithMessage("no Result is returned").that(result).isNull()
        assertWithMessage("refusal warnings").that(ForegroundTestLog.withPrefix(ForegroundTestLog.BACKUP_PREFIX)).isEmpty()
        assertWithMessage("what the run did (no create(), no provider query)").that(calls.events).containsExactly(
            ForegroundCallLog.FOREGROUND)
    }

    // ---------------------------------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------------------------------

    private fun assertBackedUpOnce(result: ListenableWorker.Result, transport: RecordingTransport) {
        assertWithMessage("Result").that(result).isInstanceOf(ListenableWorker.Result.Success::class.java)
        assertWithMessage("backed_up in the output").that(
            (result as ListenableWorker.Result.Success).outputData.getInt(BackupWorker.PROGRESS_KEY_BACKED_UP, -1)).isEqualTo(1)
        assertWithMessage("appendMessages calls").that(transport.count("appendMessages")).isEqualTo(1)
        assertWithMessage("appended messages").that(transport.appended).hasSize(1)
        assertWithMessage("SMS watermark (the date the append confirmed)").that(harness.watermark()).isEqualTo(SmsFixture.D)
    }

    /** AC-2: no entry under any tag carries the row's body or address, the account name or a folder name. */
    private fun assertNoFixtureValueLogged() {
        val values = listOf(BODY, ADDRESS, SmsFixture.OWNER, SMS_FOLDER, CALL_FOLDER)
        for (item in ShadowLog.getLogs()) {
            val text = (item.msg ?: "") + " " + (item.throwable?.message ?: "")
            for (value in values) {
                assertWithMessage("a log entry with tag ${item.tag} carries a fixture value of the row, the account or a folder")
                    .that(text.contains(value)).isFalse()
            }
        }
    }
}

/**
 * U-075 (AC-5 (a) and the class-loading rule of the helper): under ART on API 24 to 30 the refusal's
 * class does not exist. At SDK 24 an IllegalStateException from the foreground request must reach the
 * caller as itself, not as a NoClassDefFoundError. This class names no class above API 24.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [24])
class BackupWorkerForegroundApi24Test {

    @Test
    fun manual_atApi24_otherIllegalState_propagatesWithoutLinkageError() {
        @Suppress("DEPRECATION")
        val context: Context = RuntimeEnvironment.application
        ShadowLog.clear()
        val harness = LateSmsHarness(context)
        assertForegroundErrorPropagates(context, harness, "IllegalStateException at API 24") { IllegalStateException("x") }
    }
}

/** U-075 (AC-5): a MANUAL run whose foreground request throws [error]'s result throws it, logs no warning and does nothing else. */
internal fun assertForegroundErrorPropagates(
    context: Context,
    harness: LateSmsHarness,
    label: String,
    error: () -> Throwable
) {
    ShadowLog.clear()
    val calls = ForegroundCallLog()
    harness.sms.beforeQuery = { calls.events.add(ForegroundCallLog.QUERY) }
    var expected: Throwable? = null
    val worker = foregroundTestBackupWorker(context, foregroundTestTags(BackupType.MANUAL.name),
        ThrowingForegroundUpdater(calls) { error().also { expected = it } }, failingTransportFactory(calls))

    val thrown = runCatching { runBlocking { worker.doWork() } }.exceptionOrNull()

    assertWithMessage("$label: doWork() throws").that(thrown).isNotNull()
    assertWithMessage("$label: class of what doWork() throws").that(thrown!!.javaClass).isEqualTo(expected!!.javaClass)
    assertWithMessage("$label: message of what doWork() throws").that(thrown.message).isEqualTo("x")
    assertWithMessage("$label: refusal warnings").that(ForegroundTestLog.withPrefix(ForegroundTestLog.BACKUP_PREFIX)).isEmpty()
    assertWithMessage("$label: what the run did (no create(), no provider query)").that(calls.events).containsExactly(
        ForegroundCallLog.FOREGROUND)
}
