package com.zegoggles.smssync.service

import android.content.ContentValues
import android.content.Context
import android.util.Log
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.testing.TestListenableWorkerBuilder
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.contacts.ContactAccessor
import com.zegoggles.smssync.di.MailTransportFactory
import com.zegoggles.smssync.mail.MessageConverter
import com.zegoggles.smssync.mail.transport.BackupFolderHandle
import com.zegoggles.smssync.mail.transport.MailException
import com.zegoggles.smssync.mail.transport.MailMessageHandle
import com.zegoggles.smssync.mail.transport.MailTransport
import com.zegoggles.smssync.mail.transport.MessageImportResult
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
 * U-081 (BUG-030, CNTR-MODERNIZATION-004 INV-3): RestoreWorker never refuses a start, and applies
 * the 300 s cap where a run asks for a retry. Place P3 is doWork's MailException catch (the
 * transport factory fails), P4 is executeRestore's (checkSettings fails). Every worker is built
 * with an explicit attempt number; the first start is attempt 0. The messages come from story
 * U-070's recording transport and go into its SMS provider double.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class RestoreWorkerRetryCapTest {

    private lateinit var context: Context
    private lateinit var harness: LateSmsHarness
    private lateinit var checkpoints: RecordingCheckpointStore

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        context = RuntimeEnvironment.application
        harness = LateSmsHarness(context)
        checkpoints = RecordingCheckpointStore()
        ShadowLog.clear()
    }

    // ---- AC-2: a start is never refused ----------------------------------------------------

    @Test
    fun start_afterManyAttempts_restores() = runBlocking<Unit> {
        val run = RetryCapRun()
        val transport = RecordingTransport().apply { restoreItems = smsItems(1) }
        runToEnd(run, worker(4, MailTransportFactory { transport }))
        assertWithMessage("end of the run at attempt 4").that(run.end).isEqualTo("success")
        assertWithMessage("restored rows").that(harness.sms.rows.map { it.body }).containsExactly("u081 item 0")
        assertWithMessage("checkpoint calls").that(checkpoints.calls).containsExactly("write 0", "clear").inOrder()
        assertWithMessage("entries about the cap").that(capLines()).isEmpty()
        assertWithMessage("starting entries").that(appLines(startingLine(4))).hasSize(1)
    }

    // ---- AC-3, AC-6: the cap where the run asks for a retry --------------------------------

    @Test
    fun ownRetry_withinCap_retries_p3() = runBlocking<Unit> {
        for (attempt in 0..3) {
            assertRetries(attempt, FAILING_FACTORY, P3_LINE, Log.WARN)
        }
    }

    @Test
    fun ownRetry_withinCap_retries_p4() = runBlocking<Unit> {
        for (attempt in 0..3) {
            val transport = failingCheckSettings()
            assertRetries(attempt, MailTransportFactory { transport }, P4_LINE, Log.ERROR)
            assertWithMessage("checkSettings calls").that(transport.count("checkSettings")).isEqualTo(1)
        }
    }

    /** Passes before the fix too: the refused start gave the same result and the same beginning of the line. */
    @Test
    fun ownRetry_beyondCap_fails_p3_attempt4() = runBlocking<Unit> {
        val run = RetryCapRun()
        runToEnd(run, worker(4, FAILING_FACTORY))
        assertGivenUp(run, "RestoreWorker", 4)
    }

    @Test
    fun ownRetry_beyondCap_fails_p3_attempt64() = runBlocking<Unit> {
        val run = RetryCapRun()
        runToEnd(run, worker(64, FAILING_FACTORY))
        assertGivenUp(run, "RestoreWorker", 64)
        assertWorkedFirst(64, P3_LINE, Log.WARN)
    }

    @Test
    fun ownRetry_beyondCap_fails_p4_attempt4() = assertP4GivesUp(4)

    @Test
    fun ownRetry_beyondCap_fails_p4_attempt64() = assertP4GivesUp(64)

    // ---- AC-5: a cancelled run does not meet the cap ---------------------------------------

    /** Cancelled during the second of three imports; the loop's own check ends the run. */
    @Test
    fun cancelledRun_atAttempt4_endsCancelled() = runBlocking<Unit> {
        val run = RetryCapRun()
        val recording = RecordingTransport().apply { restoreItems = smsItems(3) }
        var imports = 0
        val transport = object : MailTransport by recording {
            override fun importMessageBody(folder: BackupFolderHandle?, handle: MailMessageHandle?,
                                           converter: MessageConverter?): MessageImportResult {
                if (++imports == 2) run.job.cancel()
                return recording.importMessageBody(folder, handle, converter)
            }
        }
        runToEnd(run, worker(4, MailTransportFactory { transport }))
        assertWithMessage("end of the run at attempt 4").that(run.end).isEqualTo("cancelled")
        assertWithMessage("Result of the cancelled run").that(run.result).isNull()
        assertWithMessage("importMessageBody calls").that(imports).isEqualTo(2)
        assertWithMessage("checkpoint calls (not cleared)").that(checkpoints.calls)
            .containsExactly("write 0", "write 1").inOrder()
        assertWithMessage("run cancelled entries").that(appLines("RestoreWorker: run cancelled").map { it.type })
            .containsExactly(Log.INFO)
        assertWithMessage("entries about the cap").that(capLines()).isEmpty()
    }

    // ---- Helpers ---------------------------------------------------------------------------

    /** The checkpoint store of the tests, recording its calls: NO_CHECKPOINT and index 0 are both 0. */
    private class RecordingCheckpointStore : InMemoryCheckpointStore() {
        val calls = mutableListOf<String>()

        override suspend fun write(workName: String, index: Int) {
            calls.add("write $index")
            super.write(workName, index)
        }

        override suspend fun clear(workName: String) {
            calls.add("clear")
            super.clear(workName)
        }
    }

    private fun smsItems(count: Int): List<ContentValues> = (0 until count).map {
        ContentValues().apply {
            put("date", SmsFixture.D + it * 1000L)
            put("address", "+1555081100$it")
            put("body", "u081 item $it")
            put("type", SmsFixture.INBOX)
            put("read", 1)
        }
    }

    private fun failingCheckSettings() =
        RecordingTransport().apply { onCheckSettings = { throw MailException("u081 checkSettings") } }

    private suspend fun CoroutineScope.assertRetries(attempt: Int, factory: MailTransportFactory, mailLine: String, level: Int) {
        ShadowLog.clear()
        val run = RetryCapRun()
        runToEnd(run, worker(attempt, factory))
        assertWithMessage("end of the run at attempt $attempt").that(run.end).isEqualTo("retry")
        assertWithMessage("entries about the cap at attempt $attempt").that(capLines()).isEmpty()
        assertWithMessage("MailException entries at attempt $attempt").that(appLines(mailLine).map { it.type })
            .containsExactly(level)
    }

    private fun assertP4GivesUp(attempt: Int) = runBlocking<Unit> {
        val run = RetryCapRun()
        val transport = failingCheckSettings()
        runToEnd(run, worker(attempt, MailTransportFactory { transport }))
        assertGivenUp(run, "RestoreWorker", attempt)
        assertWithMessage("checkSettings calls").that(transport.count("checkSettings")).isEqualTo(1)
        assertWorkedFirst(attempt, P4_LINE, Log.ERROR)
    }

    /** The run started as usual and met its MailException before it gave up. */
    private fun assertWorkedFirst(attempt: Int, mailLine: String, level: Int) {
        assertWithMessage("starting entries").that(appLines(startingLine(attempt))).hasSize(1)
        assertWithMessage("MailException entries").that(appLines(mailLine).map { it.type }).containsExactly(level)
    }

    private fun startingLine(attempt: Int) = "RestoreWorker.doWork: starting restore, attempt=$attempt"

    private fun worker(attempt: Int, transportFactory: MailTransportFactory): RestoreWorker {
        val factory = object : WorkerFactory() {
            override fun createWorker(appContext: Context, workerClassName: String,
                                      workerParameters: WorkerParameters): ListenableWorker? {
                if (workerClassName != RestoreWorker::class.java.name) return null
                val prefs = Preferences(appContext)
                val authPrefs = AuthPreferences(appContext)
                return RestoreWorker(appContext, workerParameters, prefs, authPrefs, transportFactory,
                    checkpoints, RestoreInsertInterceptor.NoOp, ContactAccessor(),
                    WorkerEngineFactory(appContext, prefs, authPrefs))
            }
        }
        return TestListenableWorkerBuilder<RestoreWorker>(context)
            .setWorkerFactory(factory)
            .setRunAttemptCount(attempt)
            .build()
    }

    private companion object {
        const val P3_LINE = "RestoreWorker: MailException — retrying"
        const val P4_LINE = "RestoreWorker: MailException"
        val FAILING_FACTORY = MailTransportFactory { throw MailException("u081 transport factory") }
    }
}
