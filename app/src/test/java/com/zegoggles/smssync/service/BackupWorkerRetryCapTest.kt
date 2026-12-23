package com.zegoggles.smssync.service

import android.content.Context
import android.util.Log
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.testing.TestListenableWorkerBuilder
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.contacts.ContactAccessor
import com.zegoggles.smssync.di.MailTransportFactory
import com.zegoggles.smssync.mail.transport.MailException
import com.zegoggles.smssync.preferences.AuthPreferences
import com.zegoggles.smssync.preferences.Preferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLog

/**
 * U-081 (BUG-030, CNTR-MODERNIZATION-004 INV-3): BackupWorker never refuses a start, and applies
 * the 300 s cap where a run asks for a retry. Place P1 is doWork's MailException catch (the
 * transport factory fails), P2 is fetchAndBackupItems' (checkSettings fails). Every worker is
 * built with an explicit attempt number; the first start is attempt 0. The worker runs over story
 * U-070's SMS provider double and recording transport.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class BackupWorkerRetryCapTest {

    private lateinit var context: Context
    private lateinit var harness: LateSmsHarness

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        context = RuntimeEnvironment.application
        harness = LateSmsHarness(context)
        ShadowLog.clear()
    }

    // ---- AC-1: a start is never refused ----------------------------------------------------

    @Test
    fun start_afterManyAttempts_backsUp_attempt4() = assertStartBacksUp(4)

    @Test
    fun start_afterManyAttempts_backsUp_attempt10() = assertStartBacksUp(10)

    /** A guard before the fix: 30L shl 64 is 30 again, so the old check let this start through. */
    @Test
    fun start_afterManyAttempts_backsUp_attempt64() = assertStartBacksUp(64)

    // ---- AC-3, AC-6: the cap where the run asks for a retry --------------------------------

    @Test
    fun ownRetry_withinCap_retries_p1() = runBlocking<Unit> {
        for (attempt in 0..3) {
            assertRetries(attempt, FAILING_FACTORY)
        }
    }

    @Test
    fun ownRetry_withinCap_retries_p2() = runBlocking<Unit> {
        addSms(1)
        for (attempt in 0..3) {
            val transport = failingCheckSettings()
            assertRetries(attempt, MailTransportFactory { transport })
            assertWithMessage("checkSettings calls").that(transport.count("checkSettings")).isEqualTo(1)
        }
    }

    /** Passes before the fix too: the refused start gave the same result and the same beginning of the line. */
    @Test
    fun ownRetry_beyondCap_fails_p1_attempt4() = runBlocking<Unit> {
        val run = RetryCapRun()
        runToEnd(run, worker(4, FAILING_FACTORY))
        assertGivenUp(run, "BackupWorker", 4)
    }

    @Test
    fun ownRetry_beyondCap_fails_p1_attempt64() = runBlocking<Unit> {
        val run = RetryCapRun()
        runToEnd(run, worker(64, FAILING_FACTORY))
        assertGivenUp(run, "BackupWorker", 64)
        assertWorkedFirst(64)
    }

    @Test
    fun ownRetry_beyondCap_fails_p2_attempt4() = assertP2GivesUp(4)

    @Test
    fun ownRetry_beyondCap_fails_p2_attempt64() = assertP2GivesUp(64)

    // ---- AC-4: a stopped run, then the next start ------------------------------------------

    /** Attempt 3 is cancelled after its first confirmed append; attempt 4 backs up the rest, nothing twice. */
    @Test
    fun stoppedRun_thenAttempt4_continuesAboveTheWatermark() = runBlocking<Unit> {
        val ids = addSms(3)
        val first = RetryCapRun()
        val firstTransport = RecordingTransport().apply { afterAppendRecorded = { first.job.cancel() } }
        runToEnd(first, worker(3, MailTransportFactory { firstTransport }))
        assertWithMessage("end of the stopped run").that(first.end).isEqualTo("cancelled")
        assertWithMessage("SMS appended by the stopped run").that(smsIds(firstTransport)).containsExactly(ids[0])
        assertWithMessage("watermark after the stopped run").that(harness.watermark()).isEqualTo(SmsFixture.D)

        val second = RetryCapRun()
        val secondTransport = RecordingTransport()
        runToEnd(second, worker(4, MailTransportFactory { secondTransport }))
        assertWithMessage("end of the run at attempt 4").that(second.end).isEqualTo("success")
        assertWithMessage("SMS appended by both runs").that(smsIds(firstTransport) + smsIds(secondTransport))
            .containsExactlyElementsIn(ids).inOrder()
        assertWithMessage("watermark after both runs").that(harness.watermark()).isEqualTo(SmsFixture.D + 2 * STEP)
    }

    // ---- AC-5: a cancelled run does not meet the cap ---------------------------------------

    @Test
    fun cancelledRun_atAttempt4_endsCancelled() = runBlocking<Unit> {
        addSms(3)
        val run = RetryCapRun()
        var appends = 0
        val transport = RecordingTransport().apply { beforeAppend = { if (++appends == 2) run.job.cancel() } }
        runToEnd(run, worker(4, MailTransportFactory { transport }))
        assertWithMessage("end of the run at attempt 4").that(run.end).isEqualTo("cancelled")
        assertWithMessage("Result of the cancelled run").that(run.result).isNull()
        assertWithMessage("appendMessages calls").that(transport.count("appendMessages")).isEqualTo(2)
        assertWithMessage("run cancelled entries").that(appLines("BackupWorker: run cancelled").map { it.type })
            .containsExactly(Log.INFO)
        assertWithMessage("entries about the cap").that(capLines()).isEmpty()
    }

    // ---- Helpers ---------------------------------------------------------------------------

    /** Adds [count] SMS dated D, D + STEP, ... and returns their row ids in that order. */
    private fun addSms(count: Int): List<Long> = (0 until count).map {
        harness.sms.add(date = SmsFixture.D + it * STEP, address = "+1555081000$it", body = "u081 row $it")
    }

    private fun smsIds(transport: RecordingTransport): List<Long> = transport.appended.map { it.smsId!!.toLong() }

    private fun failingCheckSettings() =
        RecordingTransport().apply { onCheckSettings = { throw MailException("u081 checkSettings") } }

    private fun assertStartBacksUp(attempt: Int) = runBlocking<Unit> {
        addSms(1)
        val run = RetryCapRun()
        val transport = RecordingTransport()
        runToEnd(run, worker(attempt, MailTransportFactory { transport }))
        assertWithMessage("end of the run at attempt $attempt").that(run.end).isEqualTo("success")
        assertWithMessage("appendMessages calls").that(transport.count("appendMessages")).isEqualTo(1)
        assertWithMessage("appended messages").that(transport.appended).hasSize(1)
        assertWithMessage("SMS watermark").that(harness.watermark()).isEqualTo(SmsFixture.D)
        assertWithMessage("entries about the cap").that(capLines()).isEmpty()
        assertWithMessage("starting entries").that(appLines(startingLine(attempt))).hasSize(1)
    }

    private suspend fun CoroutineScope.assertRetries(attempt: Int, factory: MailTransportFactory) {
        ShadowLog.clear()
        val run = RetryCapRun()
        runToEnd(run, worker(attempt, factory))
        assertWithMessage("end of the run at attempt $attempt").that(run.end).isEqualTo("retry")
        assertWithMessage("entries about the cap at attempt $attempt").that(capLines()).isEmpty()
        assertWithMessage("MailException entries at attempt $attempt").that(appLines(MAIL_LINE).map { it.type })
            .containsExactly(Log.WARN)
    }

    private fun assertP2GivesUp(attempt: Int) = runBlocking<Unit> {
        addSms(1)
        val run = RetryCapRun()
        val transport = failingCheckSettings()
        runToEnd(run, worker(attempt, MailTransportFactory { transport }))
        assertGivenUp(run, "BackupWorker", attempt)
        assertWithMessage("checkSettings calls").that(transport.count("checkSettings")).isEqualTo(1)
        assertWorkedFirst(attempt)
    }

    /** The run started as usual and met its MailException before it gave up. */
    private fun assertWorkedFirst(attempt: Int) {
        assertWithMessage("starting entries").that(appLines(startingLine(attempt))).hasSize(1)
        assertWithMessage("MailException entries").that(appLines(MAIL_LINE).map { it.type }).containsExactly(Log.WARN)
    }

    private fun startingLine(attempt: Int) = "BackupWorker.doWork: starting backup, type=MANUAL, attempt=$attempt"

    /** The worker story U-070's harness builds (tag MANUAL), at [attempt], with [transportFactory]. */
    private fun worker(attempt: Int, transportFactory: MailTransportFactory): BackupWorker {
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
        return TestListenableWorkerBuilder<BackupWorker>(context)
            .setWorkerFactory(factory)
            .setTags(listOf(BackupType.MANUAL.name))
            .setRunAttemptCount(attempt)
            .build()
    }

    private companion object {
        const val STEP = 1000L
        const val MAIL_LINE = "BackupWorker: MailException — retrying"
        val FAILING_FACTORY = MailTransportFactory { throw MailException("u081 transport factory") }
    }
}
