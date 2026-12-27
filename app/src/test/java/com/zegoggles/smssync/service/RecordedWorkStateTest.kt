package com.zegoggles.smssync.service

import android.content.Context
import android.util.Log
import androidx.work.Configuration
import androidx.work.ListenableWorker
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.testing.WorkManagerTestInitHelper
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.contacts.ContactAccessor
import com.zegoggles.smssync.di.MailTransportFactory
import com.zegoggles.smssync.preferences.AuthPreferences
import com.zegoggles.smssync.preferences.Preferences
import com.zegoggles.smssync.preferences.SecretStore
import com.zegoggles.smssync.scheduler.WorkManagerScheduler
import java.util.UUID
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLog

/**
 * U-073 (AC-24; the hand-over H-2 of story U-074): which state WorkManager records for a backup that is cancelled
 * or replaced while it uploads, and that the app writes no error for it (CNTR-MODERNIZATION-004, Error Handling
 * and Rule 9).
 *
 * The real scheduler, the test library's WorkManager and the real worker, which runs on a thread of its own. Its
 * first transport stands still in appendMessages until the test opens the gate. Each test prints what it read
 * together with the version of WorkManager, for the story's evidence.
 *
 * Not shown: Android's job scheduler, and a stop by the system.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class RecordedWorkStateTest {

    private lateinit var context: Context
    private lateinit var scheduler: WorkManagerScheduler
    private lateinit var threads: ExecutorService
    private val gate = Gate()
    private val transports = CopyOnWriteArrayList<RecordingTransport>()

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        context = RuntimeEnvironment.application
        val harness = LateSmsHarness(context)
        for (n in 0L..1L) harness.sms.add(SmsFixture.D + n * 1000, "+15550730001", "sms $n")

        threads = Executors.newCachedThreadPool()
        val config = Configuration.Builder()
            .setMinimumLoggingLevel(Log.DEBUG)
            .setExecutor(threads)
            .setWorkerFactory(factory)
            .build()
        WorkManagerTestInitHelper.initializeTestWorkManager(context, config)
        scheduler = WorkManagerScheduler(context, Preferences(context), Mockito.mock(SecretStore::class.java))
        ShadowLog.clear()
    }

    @After
    fun tearDown() {
        gate.open()
        WorkManager.getInstance(context).cancelAllWork()
        threads.shutdown()
        threads.awaitTermination(TURN_LIMIT_MS, TimeUnit.MILLISECONDS)
    }

    /** The probe of AC-24: the request for the foreground runs through WorkManager's own code and lets the backup go on. */
    @Test
    fun manualBackup_asksForTheForeground_andReachesItsUpload() {
        val id = startedAndHeldInItsUpload()

        report("probe", "state ${state(id)}")
        assertWithMessage("WorkManager's line about the foreground")
            .that(wmLines("WM-Processor").filter { it.startsWith("Moving WorkSpec ($id) to the foreground") }).hasSize(1)
        assertWithMessage("state while the backup uploads").that(state(id)).isEqualTo("RUNNING")
    }

    /** AC-24 (i). */
    @Test
    fun cancelledInItsUpload_isRecordedAsCancelled() {
        val id = startedAndHeldInItsUpload()

        WorkManager.getInstance(context).cancelUniqueWork(BackupType.MANUAL.name).result.get(TURN_LIMIT_MS, TimeUnit.MILLISECONDS)
        val atTheCancel = state(id)
        gate.open()
        waitUntil { cancelledLines().isNotEmpty() }

        report("cancel", "state at the cancel $atTheCancel, after the run ${state(id)}")
        assertWithMessage("placement: the run has ended as cancelled").that(cancelledLines()).hasSize(1)
        assertWithMessage("state at the cancel, and after the run").that(listOf(atTheCancel, state(id)))
            .containsExactly("CANCELLED", "CANCELLED")
        assertNoErrorLine()
    }

    /** AC-24 (ii): the new request waits for the replaced run (Rule 9), then sends what that one left. */
    @Test
    fun replacedInItsUpload_isGone_andTheNewRequestDoesTheRest() {
        val old = startedAndHeldInItsUpload()

        scheduler.scheduleManual(BackupType.MANUAL)
        val entries = WorkManager.getInstance(context).getWorkInfosForUniqueWork(BackupType.MANUAL.name)
            .get(TURN_LIMIT_MS, TimeUnit.MILLISECONDS)
        val new = entries.single { it.id != old }.id
        val oldAfterwards = state(old)
        val waits = "BackupWorker: waiting for another backup to finish (type=MANUAL)"
        waitUntil { appLines(waits).isNotEmpty() }
        assertWithMessage("lines of the new run while it waits").that(appLines(waits)).isNotEmpty()
        assertWithMessage("transports while the replaced run still uploads").that(transports).hasSize(1)
        gate.open()
        waitUntil { state(new) == "SUCCEEDED" }

        report("replace", "old entry $oldAfterwards, new entry ${state(new)}, window lines ${windowLines()}")
        assertWithMessage("the old entry").that(oldAfterwards).isAnyOf("gone", "CANCELLED")
        assertWithMessage("the new entry").that(state(new)).isEqualTo("SUCCEEDED")
        assertWithMessage("SMS sent by the replaced run and by the new one").that(transports.map { t -> t.appended.map { it.smsId } })
            .containsExactly(listOf("1"), listOf("2")).inOrder()
        assertNoErrorLine()
    }

    // ---- Helpers ------------------------------------------------------------------------------------

    /** The worker's transports: the first is held in its first upload. */
    private val factory = object : WorkerFactory() {
        override fun createWorker(appContext: Context, workerClassName: String, workerParameters: WorkerParameters): ListenableWorker? {
            if (workerClassName != BackupWorker::class.java.name) return null
            val prefs = Preferences(appContext)
            val authPrefs = AuthPreferences(appContext)
            val transportFactory = MailTransportFactory {
                RecordingTransport().also { t ->
                    if (transports.isEmpty()) t.beforeAppend = { gate.pass() }
                    transports.add(t)
                }
            }
            return BackupWorker(appContext, workerParameters, prefs, authPrefs, transportFactory,
                ContactAccessor(), WorkerEngineFactory(appContext, prefs, authPrefs))
        }
    }

    private fun startedAndHeldInItsUpload(): UUID {
        scheduler.scheduleManual(BackupType.MANUAL)
        gate.awaitReached()
        return WorkManager.getInstance(context).getWorkInfosForUniqueWork(BackupType.MANUAL.name)
            .get(TURN_LIMIT_MS, TimeUnit.MILLISECONDS).single().id
    }

    private fun state(id: UUID): String {
        val info: WorkInfo? = WorkManager.getInstance(context).getWorkInfoById(id).get(TURN_LIMIT_MS, TimeUnit.MILLISECONDS)
        return info?.state?.name ?: "gone"
    }

    private fun cancelledLines() = appLines("BackupWorker: run cancelled")

    private fun wmLines(tag: String) = ShadowLog.getLogsForTag(tag).mapNotNull { it.msg }

    /** U-074's plan, 2.4: a progress state that arrives when a REPLACE has just deleted the entry. Recorded, no failure. */
    private fun isTheWindow(line: ShadowLog.LogItem) =
        line.throwable is IllegalStateException && line.throwable.message?.startsWith("Calls to setProgressAsync() must complete") == true

    private fun windowLines() = workerLogs(Log.ERROR).count { isTheWindow(it) }

    private fun assertNoErrorLine() =
        assertWithMessage("error lines of the app").that(workerLogs(Log.ERROR).filterNot { isTheWindow(it) }.map { it.msg }).isEmpty()

    private fun waitUntil(reached: () -> Boolean) {
        val end = System.nanoTime() + 3 * TURN_LIMIT_MS * 1_000_000
        while (!reached() && System.nanoTime() < end) Thread.sleep(10)
    }

    private fun report(case: String, read: String) {
        val version = javaClass.classLoader!!.getResource("META-INF/androidx.work_work-runtime.version")?.readText()?.trim()
        println("AC24 $case: WorkManager $version, $read")
    }
}
