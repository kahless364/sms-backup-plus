package com.zegoggles.smssync.service

import android.content.Context
import android.util.Log
import androidx.work.Configuration
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.ListenableWorker
import androidx.work.OneTimeWorkRequest
import androidx.work.Operation
import androidx.work.PeriodicWorkRequest
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import androidx.work.testing.WorkManagerTestInitHelper
import com.google.common.truth.Truth.assertWithMessage
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.SettableFuture
import com.zegoggles.smssync.mail.DataType
import com.zegoggles.smssync.preferences.DataTypePreferences
import com.zegoggles.smssync.preferences.Preferences
import com.zegoggles.smssync.preferences.SecretStore
import com.zegoggles.smssync.scheduler.WorkManagerScheduler
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations
import org.mockito.stubbing.Answer
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLog
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException

/**
 * U-083 (CNTR-MODERNIZATION-004 v5, Rule 4b): switching auto backup off cancels the automatic
 * backups that wait and the content trigger, and leaves a running one alone.
 *
 * The harness is WorkManagerSchedulerTest's, with a handle on its single worker thread. WorkManager's
 * task executor is synchronous there, so the scheduler call has taken effect when it returns. A run is
 * held in the state RUNNING by a plain Worker that waits on a latch on that worker thread; the scheduler
 * decides by unique name and state, not by worker class. What this cannot show is the order of tasks on
 * a phone, where a waiting backup can start between the reading of its state and its cancellation.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class AutoBackupOffSwitchTest {

    private lateinit var context: Context
    private lateinit var scheduler: WorkManagerScheduler
    private lateinit var workerExecutor: ExecutorService

    @Mock private lateinit var preferences: Preferences
    @Mock private lateinit var dataTypePreferences: DataTypePreferences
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
            .setWorkerFactory(BackupWorker.TestableBackupWorkerFactory())
            .build()
        WorkManagerTestInitHelper.initializeTestWorkManager(context, config)

        `when`(preferences.dataTypePreferences).thenReturn(dataTypePreferences)
        `when`(preferences.isAutoBackupEnabled).thenReturn(true)
        `when`(preferences.incomingTimeoutSecs).thenReturn(60)
        `when`(preferences.regularTimeoutSecs).thenReturn(3600)
        `when`(preferences.isWifiOnly).thenReturn(false)
        `when`(preferences.isCallLogBackupAfterCallEnabled()).thenReturn(false)
        `when`(dataTypePreferences.isBackupEnabled(DataType.CALLLOG)).thenReturn(false)
        `when`(secretStore.isEncryptionDegraded()).thenReturn(false)

        scheduler = WorkManagerScheduler(context, preferences, secretStore)
    }

    @After
    fun tearDown() {
        HeldRun.current.release.countDown()
        workerExecutor.shutdownNow()
        workerExecutor.awaitTermination(10L, TimeUnit.SECONDS)
    }

    /** The call under test. */
    private fun switchOff() {
        `when`(preferences.isAutoBackupEnabled).thenReturn(false)
        scheduler.cancelWaitingAutomatic()
    }

    // ---- AC-1, AC-2: what waits is cancelled ------------------------------------------------

    @Test
    fun switchOff_waitingIncoming_inItsDelay_cancelled() {
        scheduler.scheduleIncoming()
        val waiting = entries(INCOMING).single()
        assertWithMessage("precondition: state").that(waiting.state).isEqualTo(WorkInfo.State.ENQUEUED)

        switchOff()

        assertWithMessage("state of the entry in its delay").that(state(waiting.id)).isEqualTo("CANCELLED")
        assertWithMessage("unfinished entries under INCOMING").that(unfinished(INCOMING)).isEmpty()
    }

    @Test
    fun switchOff_waitingIncoming_afterRetry_cancelled() {
        val request = OneTimeWorkRequest.Builder(RetryingSeedWorker::class.java).build()
        workManager().enqueueUniqueWork(INCOMING, ExistingWorkPolicy.REPLACE, request).result.get()
        workerIsIdle()
        val waiting = entries(INCOMING).single()
        assertWithMessage("precondition: it ran once and waits again")
            .that("${waiting.state} after ${waiting.runAttemptCount}").isEqualTo("ENQUEUED after 1")

        switchOff()

        assertWithMessage("state of the entry after its retry").that(state(request.id)).isEqualTo("CANCELLED")
        assertWithMessage("unfinished entries under INCOMING").that(unfinished(INCOMING)).isEmpty()
    }

    /** Guard: cancelAll() did this too. The first call has nothing to cancel. */
    @Test
    fun switchOff_regularAndContentTrigger_cancelled() {
        switchOff()
        for (name in listOf(REGULAR, INCOMING, CONTENT_TRIGGER)) {
            assertWithMessage("entries under $name after a call with nothing enqueued").that(entries(name)).isEmpty()
        }
        `when`(preferences.isAutoBackupEnabled).thenReturn(true)
        scheduler.scheduleRegular()
        scheduler.scheduleContentTrigger()
        assertWithMessage("precondition: REGULAR").that(unfinished(REGULAR)).hasSize(1)
        assertWithMessage("precondition: CONTENT_TRIGGER").that(unfinished(CONTENT_TRIGGER)).hasSize(1)

        switchOff()

        assertWithMessage("unfinished entries under REGULAR").that(unfinished(REGULAR)).isEmpty()
        assertWithMessage("unfinished entries under CONTENT_TRIGGER").that(unfinished(CONTENT_TRIGGER)).isEmpty()
    }

    /** Guard. Builds before story U-076 left a one-time entry under REGULAR at every restart. */
    @Test
    fun switchOff_oneTimeRegularOfAnEarlierBuild_cancelled() {
        val id = seedWaiting(REGULAR)

        switchOff()

        assertWithMessage("state of the one-time REGULAR entry").that(state(id)).isEqualTo("CANCELLED")
        assertWithMessage("unfinished entries under REGULAR").that(unfinished(REGULAR)).isEmpty()
    }

    // ---- AC-3, AC-4: what runs finishes; the decision is made per entry ---------------------

    @Test
    fun switchOff_runningRegular_finishes() {
        val request = PeriodicWorkRequest.Builder(HeldSeedWorker::class.java, 3600L, TimeUnit.SECONDS).build()
        workManager().enqueueUniquePeriodicWork(REGULAR, ExistingPeriodicWorkPolicy.UPDATE, request).result.get()
        awaitHeldRun(request.id)

        switchOff()

        assertWithMessage("the running REGULAR entry").that(heldRun(request.id)).isEqualTo(STILL_RUNNING)
        releaseHeldRun()
        val ended = entries(REGULAR).single()
        assertWithMessage("REGULAR after its run (a retry or a stop would keep its attempt number)")
            .that("${ended.id} ${ended.state} after ${ended.runAttemptCount}").isEqualTo("${request.id} ENQUEUED after 0")
    }

    /** Guard: cancelAll() never named INCOMING. */
    @Test
    fun switchOff_runningIncoming_finishes() {
        val request = OneTimeWorkRequest.Builder(HeldSeedWorker::class.java).build()
        workManager().enqueueUniqueWork(INCOMING, ExistingWorkPolicy.REPLACE, request).result.get()
        awaitHeldRun(request.id)

        switchOff()

        assertWithMessage("the running INCOMING entry").that(heldRun(request.id)).isEqualTo(STILL_RUNNING)
        releaseHeldRun()
        assertWithMessage("INCOMING after its run").that(state(request.id)).isEqualTo("SUCCEEDED")
    }

    /**
     * Two entries under one name, one running and one BLOCKED behind it. The app builds no such chain;
     * the test shows that BLOCKED counts as waiting and that an entry is cancelled by its id: a cancel by
     * name would stop the running one too.
     */
    @Test
    fun switchOff_blockedIncoming_cancelled_theRunningOneFinishes() {
        val running = OneTimeWorkRequest.Builder(HeldSeedWorker::class.java).build()
        val blocked = OneTimeWorkRequest.Builder(IdleSeedWorker::class.java).build()
        workManager().beginUniqueWork(INCOMING, ExistingWorkPolicy.REPLACE, running).then(blocked).enqueue().result.get()
        awaitHeldRun(running.id)
        assertWithMessage("precondition: the second entry").that(state(blocked.id)).isEqualTo("BLOCKED")

        switchOff()

        assertWithMessage("state of the blocked entry").that(state(blocked.id)).isEqualTo("CANCELLED")
        assertWithMessage("the running entry of the same name").that(heldRun(running.id)).isEqualTo(STILL_RUNNING)
        releaseHeldRun()
        assertWithMessage("the running entry after its run").that(state(running.id)).isEqualTo("SUCCEEDED")
    }

    /** Guard. The harness runs every task at once, so this does not show the order of a phone. */
    @Test
    fun switchOff_thenOnAgain_oneRegistrationEach() {
        scheduler.scheduleRegular()
        scheduler.scheduleContentTrigger()

        switchOff()
        `when`(preferences.isAutoBackupEnabled).thenReturn(true)
        scheduler.cancelAll()
        scheduler.scheduleRegular()
        scheduler.scheduleContentTrigger()

        assertWithMessage("unfinished entries under REGULAR").that(unfinished(REGULAR)).hasSize(1)
        assertWithMessage("unfinished entries under CONTENT_TRIGGER").that(unfinished(CONTENT_TRIGGER)).hasSize(1)
    }

    // ---- AC-6: other work is untouched ------------------------------------------------------

    /** Guard (ruling 119): a backup asked for by another app is not an automatic backup here. */
    @Test
    fun switchOff_waitingBroadcastBackup_untouched() = assertUntouched("BROADCAST_INTENT")

    /** Guard. */
    @Test
    fun switchOff_waitingManualSkipRestore_untouched() = assertUntouched("MANUAL", "SKIP", "RESTORE")

    // ---- The state cannot be read -----------------------------------------------------------

    /** WorkManager's database fails: one warning per name, nothing thrown, the content trigger still cancelled. */
    @Test
    fun switchOff_stateUnreadable_warnsAndCancelsNothingByState() {
        val implClass = Class.forName("androidx.work.impl.WorkManagerImpl")
        val setDelegate = implClass.getMethod("setDelegate", implClass)
        val real = workManager()
        val cancels = mutableListOf<String>()
        val operation = Mockito.mock(Operation::class.java)
        val unreadable: Any = Mockito.mock(implClass, Answer<Any?> { call ->
            when (call.method.name) {
                "getWorkInfosForUniqueWork" -> Futures.immediateFailedFuture<List<WorkInfo>>(IllegalStateException("u083 private text"))
                "cancelUniqueWork", "cancelWorkById" -> {
                    cancels.add("${call.method.name} ${call.arguments[0]}")
                    operation
                }
                else -> null
            }
        })
        ShadowLog.clear()
        setDelegate.invoke(null, unreadable)
        try {
            switchOff()
        } finally {
            setDelegate.invoke(null, real)
        }

        val warnings = ShadowLog.getLogsForTag(BackupWorker.TAG)
            .filter { it.type == Log.WARN && it.msg?.contains("state not readable") == true }
        assertWithMessage("warnings about the unreadable state").that(warnings).hasSize(2)
        for (warning in warnings) {
            assertWithMessage("the warning names the failure's class").that(warning.msg).contains("(IllegalStateException)")
            assertWithMessage("the warning does not carry its text").that(warning.msg).doesNotContain("private text")
        }
        assertWithMessage("cancels").that(cancels).containsExactly("cancelUniqueWork CONTENT_TRIGGER")
    }

    /** Rule 4b has no condition on the encryption, so the gate of the scheduling operations does not belong here. */
    @Test
    fun switchOff_encryptionDegraded_waitingIncoming_cancelled() {
        scheduler.scheduleIncoming()
        val waiting = entries(INCOMING).single()
        `when`(secretStore.isEncryptionDegraded()).thenReturn(true)

        switchOff()

        assertWithMessage("state of the waiting entry, encryption degraded").that(state(waiting.id)).isEqualTo("CANCELLED")
    }

    /**
     * AC-5: the state arrives later than the call returns, so the caller, the main thread, must not wait for it.
     * The listener must not wait for its cancels either: on a phone it runs on WorkManager's serial thread, where
     * a cancel is queued behind it, and the wait would never end.
     */
    @Test
    fun switchOff_stateStillOpen_callerDoesNotWait() {
        val waiting = WorkInfo(UUID.randomUUID(), WorkInfo.State.ENQUEUED, emptySet())
        val state = SettableFuture.create<List<WorkInfo>>()
        val openCancel = Mockito.mock(Operation::class.java)
        `when`(openCancel.result).thenReturn(SettableFuture.create<Operation.State.SUCCESS>())
        val cancels = mutableListOf<String>()
        val caller = CallerThread()
        withWorkManagerStandIn(workManager(), caller, { name, arguments ->
            when (name) {
                "getWorkInfosForUniqueWork" -> state
                "cancelUniqueWork", "cancelWorkById" -> {
                    cancels.add("$name ${arguments[0]}")
                    openCancel
                }
                else -> null
            }
        }) {
            caller.assertReturns("the switch-off while the state is open") { switchOff() }
            assertWithMessage("cancels while the state is open").that(cancels).containsExactly("cancelUniqueWork CONTENT_TRIGGER")

            caller.assertReturns("the listener while its cancels are open") { state.set(listOf(waiting)) }

            assertWithMessage("cancels once the state is there").that(cancels).contains("cancelWorkById ${waiting.id}")
        }
    }

    // ---- Helpers ----------------------------------------------------------------------------

    private fun workManager(): WorkManager = WorkManager.getInstance(context)

    private fun entries(name: String): List<WorkInfo> = workManager().getWorkInfosForUniqueWork(name).get()

    private fun unfinished(name: String): List<WorkInfo> = entries(name).filter { !it.state.isFinished }

    private fun state(id: UUID): String = workManager().getWorkInfoById(id).get()?.state?.name ?: "no entry"

    /** An entry under [name] that waits one hour for its first run. */
    private fun seedWaiting(name: String): UUID {
        val request = OneTimeWorkRequest.Builder(IdleSeedWorker::class.java).setInitialDelay(1L, TimeUnit.HOURS).build()
        workManager().enqueueUniqueWork(name, ExistingWorkPolicy.REPLACE, request).result.get()
        assertWithMessage("precondition: $name").that(state(request.id)).isEqualTo("ENQUEUED")
        return request.id
    }

    private fun assertUntouched(vararg names: String) {
        val ids = names.associateWith { seedWaiting(it) }

        switchOff()

        for ((name, id) in ids) {
            assertWithMessage("entries under $name").that(entries(name).map { "${it.id} ${it.state}" }).containsExactly("$id ENQUEUED")
        }
    }

    private fun awaitHeldRun(id: UUID) {
        assertWithMessage("precondition: the held worker started")
            .that(HeldRun.current.started.await(10L, TimeUnit.SECONDS)).isTrue()
        assertWithMessage("precondition: the held entry").that(heldRun(id)).isEqualTo(STILL_RUNNING)
    }

    private fun heldRun(id: UUID): String = "${state(id)}, worker stopped: ${HeldRun.current.worker!!.isStopped}"

    private fun releaseHeldRun() {
        HeldRun.current.release.countDown()
        workerIsIdle()
    }

    /** Completion barrier: the runs handed to the single worker thread before this task have ended. */
    private fun workerIsIdle() {
        workerExecutor.submit(Runnable {}).get(10L, TimeUnit.SECONDS)
    }

    private companion object {
        /** The persisted unique names, written out so that a rename fails here. */
        const val REGULAR = "REGULAR"
        const val INCOMING = "INCOMING"
        const val CONTENT_TRIGGER = "CONTENT_TRIGGER"
        const val STILL_RUNNING = "RUNNING, worker stopped: false"
    }
}

/** U-083: what a held worker shares with its test; a new one for each test. */
internal class HeldRun {
    val started = CountDownLatch(1)
    val release = CountDownLatch(1)
    @Volatile var worker: ListenableWorker? = null

    companion object {
        @Volatile var current = HeldRun()
    }
}

/** U-083: keeps its entry RUNNING until the test releases it, then succeeds. Built by reflection. */
class HeldSeedWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result {
        val run = HeldRun.current
        run.worker = this
        run.started.countDown()
        run.release.await(60L, TimeUnit.SECONDS)
        return Result.success()
    }
}

/** U-083: asks for a retry. Built by reflection. */
class RetryingSeedWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result = Result.retry()
}

/** U-083: the worker of the entries that only wait. */
class IdleSeedWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result = Result.success()
}

/**
 * U-083: a thread in the place of the app's main thread. A call that waits there for a result that does
 * not come is reported after ten seconds; the test itself never hangs.
 */
internal class CallerThread {
    private val executor = Executors.newSingleThreadExecutor { task -> Thread(task).apply { isDaemon = true } }

    fun assertReturns(label: String, call: () -> Unit) {
        val done = executor.submit(Runnable { call() })
        val outcome = try {
            done.get(10L, TimeUnit.SECONDS)
            "returned"
        } catch (e: TimeoutException) {
            "still waiting after 10 s"
        }
        assertWithMessage(label).that(outcome).isEqualTo("returned")
    }

    /**
     * Interrupts a call that still waits, and returns when the thread has ended, after ten seconds at the
     * latest. A call that waits a second time is left behind, on a daemon thread.
     */
    fun end() {
        executor.shutdownNow()
        executor.awaitTermination(10L, TimeUnit.SECONDS)
    }
}

/**
 * U-083: runs [test] while a stand-in answers in place of [real], as in U-076's test of a failed fallback;
 * [answer] gets the method's name and its arguments. [caller] is ended before [real] is put back, so that no
 * call of the test starts on it late.
 */
internal fun withWorkManagerStandIn(
    real: WorkManager, caller: CallerThread, answer: (String, Array<Any?>) -> Any?, test: () -> Unit
) {
    val implClass = Class.forName("androidx.work.impl.WorkManagerImpl")
    val setDelegate = implClass.getMethod("setDelegate", implClass)
    val standIn: Any = Mockito.mock(implClass, Answer<Any?> { call -> answer(call.method.name, call.arguments) })
    setDelegate.invoke(null, standIn)
    try {
        test()
    } finally {
        caller.end()
        setDelegate.invoke(null, real)
    }
}
