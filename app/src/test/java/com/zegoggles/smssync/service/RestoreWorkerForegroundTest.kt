package com.zegoggles.smssync.service

import android.app.ForegroundServiceStartNotAllowedException
import android.app.InvalidForegroundServiceTypeException
import android.app.MissingForegroundServiceTypeException
import android.content.Context
import android.content.pm.ServiceInfo
import androidx.work.Configuration
import androidx.work.ForegroundUpdater
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.testing.TestListenableWorkerBuilder
import androidx.work.testing.WorkManagerTestInitHelper
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.App
import com.zegoggles.smssync.contacts.ContactAccessor
import com.zegoggles.smssync.di.MailTransportFactory
import com.zegoggles.smssync.preferences.AuthPreferences
import com.zegoggles.smssync.preferences.Preferences
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLog
import java.util.concurrent.CancellationException
import java.util.concurrent.Executors

/**
 * U-075 (BUG-029, AC-6): RestoreWorker.doWork asks for the foreground on every run, through the same
 * helper as the backup, and continues when the request is refused. The transport factory records
 * each create() and fails with MailException, which today's mapping turns into Result.retry().
 * SDK 35 for the refusal and the type exceptions (plan P-1).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class RestoreWorkerForegroundTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        context = RuntimeEnvironment.application
        ShadowLog.clear()
        AuthPreferences(context).setImapUser(SmsFixture.OWNER)
        val config = Configuration.Builder()
            .setMinimumLoggingLevel(android.util.Log.DEBUG)
            .setExecutor(Executors.newSingleThreadExecutor())
            .setWorkerFactory(RestoreWorker.TestableRestoreWorkerFactory(InMemoryCheckpointStore(), RestoreInsertInterceptor.NoOp))
            .build()
        WorkManagerTestInitHelper.initializeTestWorkManager(context, config)
    }

    @Test
    fun restore_requestsForegroundOnce() {
        val calls = ForegroundCallLog()

        val result = runBlocking { restoreWorker(CountingForegroundUpdater(calls), failingTransportFactory(calls)).doWork() }

        assertWithMessage("Result (MailException from create())").that(result).isEqualTo(ListenableWorker.Result.retry())
        assertWithMessage("what the run did, in order").that(calls.events).containsExactly(
            ForegroundCallLog.FOREGROUND, ForegroundCallLog.CREATE).inOrder()
        val info = calls.infos.single()
        assertWithMessage("notification id").that(info.notificationId).isEqualTo(2)
        assertWithMessage("notification channel").that(info.notification.channelId).isEqualTo(App.CHANNEL_ID)
        assertWithMessage("foreground-service type").that(info.foregroundServiceType).isEqualTo(
            ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
    }

    @Test
    fun restore_foregroundRefused_continues() {
        val calls = ForegroundCallLog()
        val updater = ThrowingForegroundUpdater(calls) { ForegroundServiceStartNotAllowedException("test") }

        val result = runBlocking { restoreWorker(updater, failingTransportFactory(calls)).doWork() }

        assertWithMessage("Result (MailException from create())").that(result).isEqualTo(ListenableWorker.Result.retry())
        assertWithMessage("what the run did, in order").that(calls.events).containsExactly(
            ForegroundCallLog.FOREGROUND, ForegroundCallLog.CREATE).inOrder()
        assertWithMessage("the starting line").that(
            ForegroundTestLog.hasDebugLine("RestoreWorker.doWork: starting restore, attempt=0")).isTrue()
        ForegroundTestLog.assertRefusalLoggedOnce(ForegroundTestLog.RESTORE_PREFIX, "ForegroundServiceStartNotAllowedException")
        assertWithMessage("log entries carrying the configured account name").that(
            ShadowLog.getLogs().filter { (it.msg ?: "").contains(SmsFixture.OWNER) }).isEmpty()
    }

    @Test
    fun restore_foreground_otherIllegalState_propagates() {
        assertRestoreForegroundErrorPropagates("IllegalStateException") { IllegalStateException("x") }
    }

    @Test
    fun restore_foreground_typeException_propagates() {
        assertRestoreForegroundErrorPropagates("InvalidForegroundServiceTypeException") {
            InvalidForegroundServiceTypeException("x")
        }
        assertRestoreForegroundErrorPropagates("MissingForegroundServiceTypeException") {
            MissingForegroundServiceTypeException("x")
        }
    }

    @Test
    fun restore_foreground_cancelled_endsCancelled() = runBlocking<Unit> {
        val calls = ForegroundCallLog()
        lateinit var workJob: Job
        var thrown: Throwable? = null
        var result: ListenableWorker.Result? = null
        val worker = restoreWorker(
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
        assertWithMessage("refusal warnings").that(ForegroundTestLog.withPrefix(ForegroundTestLog.RESTORE_PREFIX)).isEmpty()
        assertWithMessage("what the run did (no create())").that(calls.events).containsExactly(ForegroundCallLog.FOREGROUND)
    }

    private fun assertRestoreForegroundErrorPropagates(label: String, error: () -> Throwable) {
        ShadowLog.clear()
        val calls = ForegroundCallLog()
        var expected: Throwable? = null
        val worker = restoreWorker(ThrowingForegroundUpdater(calls) { error().also { expected = it } },
            failingTransportFactory(calls))

        val thrown = runCatching { runBlocking { worker.doWork() } }.exceptionOrNull()

        assertWithMessage("$label: doWork() throws").that(thrown).isNotNull()
        assertWithMessage("$label: class of what doWork() throws").that(thrown!!.javaClass).isEqualTo(expected!!.javaClass)
        assertWithMessage("$label: message of what doWork() throws").that(thrown.message).isEqualTo("x")
        assertWithMessage("$label: refusal warnings").that(ForegroundTestLog.withPrefix(ForegroundTestLog.RESTORE_PREFIX)).isEmpty()
        assertWithMessage("$label: what the run did (no create())").that(calls.events).containsExactly(
            ForegroundCallLog.FOREGROUND)
    }

    private fun restoreWorker(updater: ForegroundUpdater, transportFactory: MailTransportFactory): RestoreWorker {
        val factory = object : WorkerFactory() {
            override fun createWorker(appContext: Context, workerClassName: String,
                                      workerParameters: WorkerParameters): ListenableWorker? {
                if (workerClassName != RestoreWorker::class.java.name) return null
                val prefs = Preferences(appContext)
                val authPrefs = AuthPreferences(appContext)
                return RestoreWorker(appContext, workerParameters, prefs, authPrefs, transportFactory,
                    InMemoryCheckpointStore(), RestoreInsertInterceptor.NoOp, ContactAccessor(),
                    WorkerEngineFactory(appContext, prefs, authPrefs))
            }
        }
        return TestListenableWorkerBuilder<RestoreWorker>(context)
            .setWorkerFactory(factory)
            .setForegroundUpdater(updater)
            .setRunAttemptCount(0) // a first run, as WorkManager starts it; the builder's default is 1
            .build()
    }
}
