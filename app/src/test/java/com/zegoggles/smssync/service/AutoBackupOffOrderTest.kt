package com.zegoggles.smssync.service

import android.content.Context
import android.util.Log
import androidx.work.Configuration
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequest
import androidx.work.WorkManager
import androidx.work.testing.WorkManagerTestInitHelper
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.preferences.Preferences
import com.zegoggles.smssync.preferences.SecretStore
import com.zegoggles.smssync.scheduler.WorkManagerScheduler
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLog
import java.util.UUID
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.Executor
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/**
 * U-083 (CNTR-MODERNIZATION-004 v5, Rule 4b, known limit (1)): the switch-off reads the state of an entry and
 * cancels it in a later task, so a start can come before the reading, between the two, or after the cancel.
 *
 * WorkManager runs its tasks one after the other on a serial executor over Configuration's task executor. The
 * test helper replaces that executor by a synchronous one only when none is configured. Here it is
 * [SteppedExecutor]: a task waits until the test runs it, so the test decides what comes between two tasks.
 * Nothing is counted: each test checks by the scheduler's own line and by the stored state that the order it
 * means is the order it got. The worker is AutoBackupOffSwitchTest's held one.
 *
 * Not shown: Android's job scheduler, and the main looper, which on a phone lies between the state RUNNING and
 * the call of doWork (the test helper runs that step at once).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class AutoBackupOffOrderTest {

    private lateinit var context: Context
    private lateinit var scheduler: WorkManagerScheduler
    private lateinit var workerExecutor: ExecutorService
    private val tasks = SteppedExecutor()

    @Mock private lateinit var preferences: Preferences
    @Mock private lateinit var secretStore: SecretStore

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        @Suppress("DEPRECATION")
        context = RuntimeEnvironment.application
        HeldRun.current = HeldRun()

        workerExecutor = Executors.newSingleThreadExecutor()
        val config = Configuration.Builder()
            .setMinimumLoggingLevel(Log.DEBUG)
            .setExecutor(workerExecutor)
            .setTaskExecutor(tasks)
            .setWorkerFactory(BackupWorker.TestableBackupWorkerFactory())
            .build()
        WorkManagerTestInitHelper.initializeTestWorkManager(context, config)
        tasks.runAll()

        // "off" is stored before the switch-off is handled, so every run in these tests starts after it.
        `when`(preferences.isAutoBackupEnabled).thenReturn(false)
        scheduler = WorkManagerScheduler(context, preferences, secretStore)
        ShadowLog.clear()
    }

    @After
    fun tearDown() {
        HeldRun.current.release.countDown()
        workerExecutor.shutdownNow()
        workerExecutor.awaitTermination(10L, TimeUnit.SECONDS)
    }

    /** Known limit (1). The run began after "off" was stored; the start rule would have ended it at once. */
    @Test
    fun startBetweenTheReadingAndTheCancel_isStopped() {
        val id = seedWaitingIncoming()

        askForStart(id)
        scheduler.cancelWaitingAutomatic()
        tasks.runUntil("the entry runs") { state(id) == "RUNNING" }

        assertWithMessage("placement: the start came before the cancel").that(run(id)).isEqualTo("RUNNING, worker stopped: false")
        assertWithMessage("placement: the reading came before the start").that(readings()).containsExactly("left 0 running")

        tasks.runAll()

        assertWithMessage("the entry after its cancel").that(run(id)).isEqualTo("CANCELLED, worker stopped: true")
        endTheRun()
        assertWithMessage("the entry after its run (it does not come back)").that(state(id)).isEqualTo("CANCELLED")
    }

    /** The start is under way when the switch-off is handled, and overtakes the reading. */
    @Test
    fun startBeforeTheReading_isLeft_andFinishes() {
        val id = seedWaitingIncoming()

        askForStart(id)
        runUpToHere()
        assertWithMessage("placement: the entry still waits at the switch-off").that(state(id)).isEqualTo("ENQUEUED")
        scheduler.cancelWaitingAutomatic()
        tasks.runAll()

        assertWithMessage("the entry that ran before the reading").that(run(id)).isEqualTo("RUNNING, worker stopped: false")
        assertWithMessage("placement: the start came before the reading").that(readings()).containsExactly("left 1 running")
        endTheRun()
        assertWithMessage("the entry after its run").that(state(id)).isEqualTo("SUCCEEDED")
    }

    /** The start is asked for after the switch-off, but before the cancel has run. */
    @Test
    fun cancelBeforeTheStart_theWorkerNeverRuns() {
        val id = seedWaitingIncoming()

        scheduler.cancelWaitingAutomatic()
        askForStart(id)
        assertWithMessage("placement: the entry still waits when its start is asked for").that(state(id)).isEqualTo("ENQUEUED")
        tasks.runAll()

        assertWithMessage("the entry whose cancel came first").that(state(id)).isEqualTo("CANCELLED")
        workerExecutor.submit(Runnable {}).get(10L, TimeUnit.SECONDS)
        assertWithMessage("a worker was started").that(HeldRun.current.worker != null).isFalse()
    }

    // ---- Helpers ----------------------------------------------------------------------------

    private fun workManager(): WorkManager = WorkManager.getInstance(context)

    /** An entry under INCOMING that waits one hour; when it is started, it is held until the test releases it. */
    private fun seedWaitingIncoming(): UUID {
        val request = OneTimeWorkRequest.Builder(HeldSeedWorker::class.java).setInitialDelay(1L, TimeUnit.HOURS).build()
        workManager().enqueueUniqueWork("INCOMING", ExistingWorkPolicy.REPLACE, request)
        tasks.runAll()
        assertWithMessage("precondition: the seed").that(state(request.id)).isEqualTo("ENQUEUED")
        return request.id
    }

    /** What the end of the delay does: WorkManager is asked to start the entry. The start itself is two later tasks. */
    private fun askForStart(id: UUID) = WorkManagerTestInitHelper.getTestDriver(context)!!.setInitialDelayMet(id)

    /** Runs the tasks that are queued now, and none of those they queue. */
    private fun runUpToHere() {
        var reached = false
        val taskExecutor = Class.forName(IMPL + "WorkManagerImpl").getMethod("getWorkTaskExecutor").invoke(workManager())
        val serial = Class.forName(IMPL + "utils.taskexecutor.TaskExecutor").getMethod("getSerialTaskExecutor").invoke(taskExecutor)
        (serial as Executor).execute { reached = true }
        tasks.runUntil("the tasks queued so far") { reached }
    }

    /** The stored state, read past the queue: getWorkInfoById would itself be a task and wait behind the others. */
    private fun state(id: UUID): String {
        val database = Class.forName(IMPL + "WorkManagerImpl").getMethod("getWorkDatabase").invoke(workManager())
        val dao = Class.forName(IMPL + "WorkDatabase").getMethod("workSpecDao").invoke(database)
        val stored = Class.forName(IMPL + "model.WorkSpecDao").getMethod("getState", String::class.java).invoke(dao, id.toString())
        return "$stored"
    }

    private fun run(id: UUID): String {
        assertWithMessage("the held worker started").that(HeldRun.current.started.await(10L, TimeUnit.SECONDS)).isTrue()
        return "${state(id)}, worker stopped: ${HeldRun.current.worker!!.isStopped}"
    }

    /** What the switch-off has read under INCOMING so far: the end of the line it writes with the reading. */
    private fun readings(): List<String> = ShadowLog.getLogsForTag(BackupWorker.TAG).mapNotNull { it.msg }
        .filter { it.startsWith("WorkManagerScheduler: auto backup is off, INCOMING: ") }.map { it.substringAfterLast(", ") }

    private fun endTheRun() {
        HeldRun.current.release.countDown()
        workerExecutor.submit(Runnable {}).get(10L, TimeUnit.SECONDS)
        tasks.runAll()
    }

    private companion object {
        const val IMPL = "androidx.work.impl."
    }
}

/** U-083: an executor whose tasks wait until the test runs them, in their order, on the test's thread. */
internal class SteppedExecutor : Executor {
    private val queue = ConcurrentLinkedQueue<Runnable>()

    override fun execute(command: Runnable) {
        queue.add(command)
    }

    /** Runs one task after the other until [reached]; fails when none is left, or after a thousand. */
    fun runUntil(label: String, reached: () -> Boolean) {
        var left = 1000
        while (!reached()) {
            val task = queue.poll()
            assertWithMessage("a task is left to run until: $label").that(task != null && left-- > 0).isTrue()
            task!!.run()
        }
    }

    /** Runs every task, those included that are queued meanwhile. */
    fun runAll() = runUntil("nothing is queued") { queue.isEmpty() }
}
