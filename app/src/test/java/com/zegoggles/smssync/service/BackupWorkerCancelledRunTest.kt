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
import com.zegoggles.smssync.mail.DataType
import com.zegoggles.smssync.preferences.AuthPreferences
import com.zegoggles.smssync.preferences.Preferences
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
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

/**
 * U-074 (BUG-024): what BackupWorker.doWork reports when the job running it is cancelled, and
 * that a genuine failure is reported exactly as before. The worker is built as U-070's
 * LateSmsHarness.backup builds it (real MessageConverter over U-070's SMS provider double, U-070's
 * RecordingTransport) and run as U-067's tests run a worker: in a lazily started child coroutine
 * that is joined; the job is cancelled from inside the transport, and a transport that throws
 * cancels the job first, as a suspension point fails on a cancelled job in production.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class BackupWorkerCancelledRunTest {

    private lateinit var context: Context
    private lateinit var harness: LateSmsHarness

    /** What one run of doWork() did: the Result it returned, or what it threw, and its job. */
    private class Run {
        var result: ListenableWorker.Result? = null
        var thrown: Throwable? = null
        lateinit var job: Job
    }

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        context = RuntimeEnvironment.application
        harness = LateSmsHarness(context)
        for (i in 0 until ROWS) {
            harness.sms.add(date = SmsFixture.D + i * STEP, address = "+1555074000$i", body = "u074 row $i")
        }
        ShadowLog.clear()
    }

    /** Control: no cancellation; every row is appended and nothing is written at warning or error level. */
    @Test
    fun doWork_notCancelled_backsUpEveryRow_noWarningOrErrorLine_control() = runBlocking<Unit> {
        val run = Run()
        val transport = RecordingTransport()

        runDoWork(run, worker(transport))

        assertWithMessage("the job is cancelled").that(run.job.isCancelled).isFalse()
        assertWithMessage("doWork() throws").that(run.thrown).isNull()
        assertWithMessage("Result").that(run.result).isInstanceOf(ListenableWorker.Result.Success::class.java)
        assertWithMessage("backed_up in the output").that(
            (run.result as ListenableWorker.Result.Success).outputData.getInt(BackupWorker.PROGRESS_KEY_BACKED_UP, -1))
            .isEqualTo(ROWS)
        assertWithMessage("appended messages").that(transport.appended).hasSize(ROWS)
        assertWithMessage("SMS watermark").that(harness.watermark()).isEqualTo(SmsFixture.D + (ROWS - 1) * STEP)
        assertWithMessage("closeFolders calls").that(transport.count("closeFolders")).isEqualTo(1)
        assertWithMessage("entries at Log.ERROR with tag SMSBackup+").that(workerLogs(Log.ERROR)).isEmpty()
        assertWithMessage("entries at Log.WARN with tag SMSBackup+").that(workerLogs(Log.WARN)).isEmpty()
        assertWithMessage("\"run cancelled\" lines").that(runCancelledLines()).isEmpty()
    }

    /** B1 (AC-1): cancelled during the second append; the check at the top of the next pass ends the run. */
    @Test
    fun doWork_cancelledDuringSecondAppend_endsCancelledWithoutErrorLine() = runBlocking<Unit> {
        val run = Run()
        var appends = 0
        val transport = RecordingTransport().apply { beforeAppend = { if (++appends == 2) run.job.cancel() } }

        runDoWork(run, worker(transport))

        assertEndsCancelled(run)
        assertWithMessage("entries at Log.WARN with tag SMSBackup+").that(workerLogs(Log.WARN)).isEmpty()
        assertWithMessage("appendMessages calls").that(transport.count("appendMessages")).isEqualTo(2)
        assertWithMessage("appended messages").that(transport.appended).hasSize(2)
        assertWithMessage("SMS watermark (the date the second append confirmed)").that(harness.watermark())
            .isEqualTo(SmsFixture.D + STEP)
        assertWithMessage("closeFolders calls").that(transport.count("closeFolders")).isEqualTo(1)
    }

    /** B2 (AC-6): the first append cancels the job and throws a CancellationException. */
    @Test
    fun doWork_cancellationThrownByAppend_endsCancelled() = runBlocking<Unit> {
        val run = Run()
        val transport = RecordingTransport().apply {
            beforeAppend = {
                run.job.cancel()
                throw CancellationException("test")
            }
        }

        runDoWork(run, worker(transport))

        assertEndsCancelled(run)
        assertWithMessage("entries at Log.WARN with tag SMSBackup+").that(workerLogs(Log.WARN)).isEmpty()
        assertWithMessage("appendMessages calls").that(transport.count("appendMessages")).isEqualTo(1)
        assertWithMessage("appended messages").that(transport.appended).isEmpty()
        assertWithMessage("SMS watermark (unchanged)").that(harness.watermark())
            .isEqualTo(DataType.Defaults.MAX_SYNCED_DATE)
        assertWithMessage("closeFolders calls").that(transport.count("closeFolders")).isEqualTo(1)
    }

    /** B3 (AC-8 (ii)): a real IllegalStateException with the job active is a failure, as before. */
    @Test
    fun doWork_illegalStateFromAppend_notCancelled_unrecoverableFailure() = runBlocking<Unit> {
        val run = Run()
        val boom = IllegalStateException("boom")
        val transport = RecordingTransport().apply { beforeAppend = { throw boom } }

        runDoWork(run, worker(transport))

        assertFailureAsBefore(run, "boom", boom)
        assertWithMessage("closeFolders calls").that(transport.count("closeFolders")).isEqualTo(1)
    }

    /** B4 (AC-8 (ii)): an exception without a message gives the reason "unknown", as before. */
    @Test
    fun doWork_exceptionWithoutMessage_notCancelled_reasonUnknown() = runBlocking<Unit> {
        val run = Run()
        val io = java.io.IOException()
        val transport = RecordingTransport().apply { beforeAppend = { throw io } }

        runDoWork(run, worker(transport))

        assertFailureAsBefore(run, "unknown", io)
    }

    /** B5 (AC-5): a CancellationException thrown while the job is active is a failure, as before. */
    @Test
    fun doWork_cancellationExceptionWhileActive_isAFailureAsToday() = runBlocking<Unit> {
        val run = Run()
        val x = CancellationException("x")
        val transport = RecordingTransport().apply { beforeAppend = { throw x } }

        runDoWork(run, worker(transport))

        assertFailureAsBefore(run, "x", x)
    }

    /** B6 (AC-4): a real exception thrown while the job is cancelled is part of the cancel: one warning. */
    @Test
    fun doWork_realExceptionWhileCancelled_endsCancelledWithOneWarning() = runBlocking<Unit> {
        val run = Run()
        var appends = 0
        val transport = RecordingTransport().apply {
            beforeAppend = {
                if (++appends == 2) {
                    run.job.cancel()
                    throw IllegalStateException("late")
                }
            }
        }

        runDoWork(run, worker(transport))

        assertEndsCancelled(run)
        val warnings = workerLogs(Log.WARN)
        assertWithMessage("entries at Log.WARN with tag SMSBackup+").that(warnings.map { it.msg }).containsExactly(
            "BackupWorker: exception while the run was being cancelled; the run ends cancelled")
        assertWithMessage("class of the warning's throwable").that(warnings.single().throwable?.javaClass)
            .isEqualTo(IllegalStateException::class.java)
        assertWithMessage("message of the warning's throwable").that(warnings.single().throwable?.message).isEqualTo("late")
        assertWithMessage("appended messages").that(transport.appended).hasSize(1)
        assertWithMessage("SMS watermark (the date the first append confirmed)").that(harness.watermark())
            .isEqualTo(SmsFixture.D)
        assertWithMessage("closeFolders calls").that(transport.count("closeFolders")).isEqualTo(1)
    }

    // ---------------------------------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------------------------------

    /** U-067's harness: doWork() in a lazily started child of this scope, joined; the outcome is recorded. */
    private suspend fun CoroutineScope.runDoWork(run: Run, worker: BackupWorker) {
        run.job = launch(start = CoroutineStart.LAZY) {
            try {
                run.result = worker.doWork()
            } catch (t: Throwable) {
                run.thrown = t
                throw t
            }
        }
        run.job.join()
    }

    /** The worker LateSmsHarness.backup builds (tag MANUAL), with [transport]. */
    private fun worker(transport: RecordingTransport): BackupWorker {
        val factory = object : WorkerFactory() {
            override fun createWorker(appContext: Context, workerClassName: String,
                                      workerParameters: WorkerParameters): ListenableWorker? {
                if (workerClassName != BackupWorker::class.java.name) return null
                val prefs = Preferences(appContext)
                val authPrefs = AuthPreferences(appContext)
                return BackupWorker(appContext, workerParameters, prefs, authPrefs, MailTransportFactory { transport },
                    ContactAccessor(), WorkerEngineFactory(appContext, prefs, authPrefs))
            }
        }
        return TestListenableWorkerBuilder<BackupWorker>(context)
            .setWorkerFactory(factory)
            .setTags(listOf(BackupType.MANUAL.name))
            .build()
    }

    private fun runCancelledLines(): List<ShadowLog.LogItem> =
        workerLogs(Log.INFO).filter { it.msg == "BackupWorker: run cancelled" }

    /** "Ends cancelled": a CancellationException, no Result, a cancelled job; no error line; one info line. */
    private fun assertEndsCancelled(run: Run) {
        assertWithMessage("the job is cancelled").that(run.job.isCancelled).isTrue()
        assertWithMessage("doWork() ends by throwing a CancellationException").that(run.thrown)
            .isInstanceOf(CancellationException::class.java)
        assertWithMessage("no Result is returned").that(run.result).isNull()
        assertWithMessage("entries at Log.ERROR with tag SMSBackup+").that(workerLogs(Log.ERROR)).isEmpty()
        assertWithMessage("\"BackupWorker: run cancelled\" at Log.INFO").that(runCancelledLines()).hasSize(1)
    }

    /** A genuine failure, exactly as before this story: the Result, the reason and the one error line. */
    private fun assertFailureAsBefore(run: Run, reason: String, cause: Throwable) {
        assertWithMessage("the job is cancelled").that(run.job.isCancelled).isFalse()
        assertWithMessage("doWork() throws").that(run.thrown).isNull()
        assertWithMessage("Result").that(run.result).isInstanceOf(ListenableWorker.Result.Failure::class.java)
        assertWithMessage("failure reason").that(
            (run.result as ListenableWorker.Result.Failure).outputData.getString(BackupWorker.KEY_FAILURE_REASON))
            .isEqualTo(reason)
        val errors = workerLogs(Log.ERROR)
        assertWithMessage("entries at Log.ERROR with tag SMSBackup+").that(errors.map { it.msg })
            .containsExactly("BackupWorker: unrecoverable error")
        assertWithMessage("class of the error line's throwable").that(errors.single().throwable?.javaClass)
            .isEqualTo(cause.javaClass)
        assertWithMessage("message of the error line's throwable").that(errors.single().throwable?.message)
            .isEqualTo(cause.message)
        assertWithMessage("entries at Log.WARN with tag SMSBackup+").that(workerLogs(Log.WARN)).isEmpty()
        assertWithMessage("\"run cancelled\" lines").that(runCancelledLines()).isEmpty()
    }

    private companion object {
        const val ROWS = 4
        const val STEP = 1000L
    }
}
