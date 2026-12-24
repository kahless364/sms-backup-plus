package com.zegoggles.smssync.service

import android.content.Context
import android.util.Log
import androidx.work.Configuration
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequest
import androidx.work.Operation
import androidx.work.PeriodicWorkRequest
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.testing.WorkManagerTestInitHelper
import com.google.common.truth.Truth.assertWithMessage
import com.google.common.util.concurrent.SettableFuture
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
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLog
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/**
 * U-083 (ruling 169; CNTR-MODERNIZATION-004 v5, Rule 4): what story U-076's tests leave open about the
 * registration of the regular backup. A run in progress is not stopped by the registration at a restart;
 * the first-run delay is that of the caller, also after the fallback; and no result of WorkManager is
 * waited for on the caller's thread, which is the main thread in the boot receiver.
 *
 * Every test here is a guard: story U-076's code passes them, and each one is seen failing under an
 * injection. The harness is AutoBackupOffSwitchTest's, and so are HeldRun, the seed workers, CallerThread
 * and withWorkManagerStandIn. The running worker is a plain Worker in place of BackupWorker, and the
 * restart is the call that BootReceiver makes: no process ends here.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class RegularRegistrationTest {

    private lateinit var context: Context
    private lateinit var scheduler: WorkManagerScheduler
    private lateinit var workerExecutor: ExecutorService
    private val caller = CallerThread()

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
            .setWorkerFactory(BackupWorker.TestableBackupWorkerFactory())
            .build()
        WorkManagerTestInitHelper.initializeTestWorkManager(context, config)

        `when`(preferences.isAutoBackupEnabled).thenReturn(true)
        `when`(preferences.regularTimeoutSecs).thenReturn(3600)
        `when`(preferences.isWifiOnly).thenReturn(false)
        `when`(secretStore.isEncryptionDegraded()).thenReturn(false)

        scheduler = WorkManagerScheduler(context, preferences, secretStore)
    }

    @After
    fun tearDown() {
        HeldRun.current.release.countDown()
        workerExecutor.shutdownNow()
        workerExecutor.awaitTermination(10L, TimeUnit.SECONDS)
        caller.end()
    }

    // ---- Ruling 169, point 1: a running regular backup and the registration at a restart ----

    @Test
    fun boot_whileRegularIsRunning_leavesItRunning() {
        val request = PeriodicWorkRequest.Builder(HeldSeedWorker::class.java, 3600L, TimeUnit.SECONDS).build()
        workManager().enqueueUniquePeriodicWork(REGULAR, ExistingPeriodicWorkPolicy.UPDATE, request).result.get()
        assertWithMessage("precondition: the held worker started")
            .that(HeldRun.current.started.await(10L, TimeUnit.SECONDS)).isTrue()
        val before = onlyEntry()
        assertWithMessage("precondition: the held entry").that(describe(before)).isEqualTo("${request.id} RUNNING, worker stopped: false")

        scheduler.scheduleBootup()

        val after = onlyEntry()
        assertWithMessage("the running REGULAR entry").that(describe(after)).isEqualTo("${request.id} RUNNING, worker stopped: false")
        assertWithMessage("generation (the UPDATE did reach the entry)").that(after.generation).isEqualTo(before.generation + 1)
        HeldRun.current.release.countDown()
        workerIsIdle()
        val ended = onlyEntry()
        assertWithMessage("REGULAR after its run (a retry or a stop would keep its attempt number)")
            .that("${ended.id} ${ended.state} after ${ended.runAttemptCount}").isEqualTo("${request.id} ENQUEUED after 0")
    }

    // ---- Ruling 169, point 2: the first-run delay --------------------------------------------

    @Test
    fun regular_nothingRegistered_firstRunHasNoDelay() {
        scheduler.scheduleRegular()

        assertFirstRunDelay(0L)
    }

    @Test
    fun regular_overOneTimeSeed_firstRunHasNoDelay() {
        seedOneTime(WorkInfo.State.ENQUEUED)

        scheduler.scheduleRegular()

        assertFirstRunDelay(0L)
    }

    @Test
    fun boot_overOneTimeSeed_enqueued_firstRunAfter60s() = assertBootOverSeedDelays(WorkInfo.State.ENQUEUED)

    @Test
    fun boot_overOneTimeSeed_cancelled_firstRunAfter60s() = assertBootOverSeedDelays(WorkInfo.State.CANCELLED)

    @Test
    fun boot_overOneTimeSeed_succeeded_firstRunAfter60s() = assertBootOverSeedDelays(WorkInfo.State.SUCCEEDED)

    /** The port's javadoc: a registration that has not run yet is kept and gets a new first run at a restart. */
    @Test
    fun boot_beforeTheFirstRun_keepsTheEntry_firstRunAfter60s() {
        scheduler.scheduleRegular()
        val registered = onlyEntry()

        scheduler.scheduleBootup()

        assertWithMessage("id (an in-place UPDATE keeps it)").that(onlyEntry().id).isEqualTo(registered.id)
        assertFirstRunDelay(60_000L)
    }

    // ---- Ruling 169, point 2: no result is waited for on the caller's thread -----------------

    @Test
    fun boot_updateStillOpen_callerDoesNotWait() = withOpenOperations { _, _, policies ->
        caller.assertReturns("scheduleBootup() while its UPDATE is open") { scheduler.scheduleBootup() }

        assertWithMessage("enqueues while the UPDATE is open").that(policies).containsExactly(ExistingPeriodicWorkPolicy.UPDATE)
    }

    @Test
    fun fallback_enqueueStillOpen_callerDoesNotWait() = withOpenOperations { update, fallback, policies ->
        caller.assertReturns("scheduleBootup() while its UPDATE is open") { scheduler.scheduleBootup() }
        caller.assertReturns("the listener on the failed UPDATE while the fallback's enqueue is open") {
            update.setException(UnsupportedOperationException("u083 one-time entry"))
        }
        assertWithMessage("enqueues after the UPDATE has failed").that(policies)
            .containsExactly(ExistingPeriodicWorkPolicy.UPDATE, ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE).inOrder()
        assertWithMessage("failed-fallback warnings while the enqueue is open").that(failedFallbackWarnings()).isEmpty()

        fallback.setException(IllegalStateException("u083 storage"))

        assertWithMessage("failed-fallback warnings").that(failedFallbackWarnings()).hasSize(1)
        assertWithMessage("enqueues at the end").that(policies).hasSize(2)
    }

    // ---- Helpers ----------------------------------------------------------------------------

    private fun workManager(): WorkManager = WorkManager.getInstance(context)

    private fun onlyEntry(): WorkInfo {
        val entries = workManager().getWorkInfosForUniqueWork(REGULAR).get()
        assertWithMessage("entries under REGULAR").that(entries).hasSize(1)
        return entries.single()
    }

    private fun describe(entry: WorkInfo) = "${entry.id} ${entry.state}, worker stopped: ${HeldRun.current.worker!!.isStopped}"

    private fun assertFirstRunDelay(millis: Long) {
        val entry = onlyEntry()
        assertWithMessage("the entry is periodic").that(entry.periodicityInfo).isNotNull()
        assertWithMessage("state").that(entry.state).isEqualTo(WorkInfo.State.ENQUEUED)
        assertWithMessage("first-run delay in ms").that(entry.initialDelayMillis).isEqualTo(millis)
    }

    private fun assertBootOverSeedDelays(state: WorkInfo.State) {
        seedOneTime(state)

        scheduler.scheduleBootup()

        assertFirstRunDelay(60_000L)
    }

    /** A one-time entry under REGULAR, as builds before story U-076 left one, in [state]. */
    private fun seedOneTime(state: WorkInfo.State) {
        val builder = OneTimeWorkRequest.Builder(IdleSeedWorker::class.java)
        if (state != WorkInfo.State.SUCCEEDED) builder.setInitialDelay(1L, TimeUnit.HOURS)
        val request = builder.build()
        workManager().enqueueUniqueWork(REGULAR, ExistingWorkPolicy.REPLACE, request).result.get()
        if (state == WorkInfo.State.CANCELLED) workManager().cancelWorkById(request.id).result.get()
        workerIsIdle()
        assertWithMessage("precondition: the seed's state").that(onlyEntry().state).isEqualTo(state)
    }

    /**
     * Runs [test] with a WorkManager whose periodic enqueues return operations that are still open: the
     * first one for the UPDATE, the second for the fallback. [test] gets the two results, which it can
     * complete, and the list of the policies asked for.
     */
    private fun withOpenOperations(
        test: (SettableFuture<Operation.State.SUCCESS>, SettableFuture<Operation.State.SUCCESS>, List<Any?>) -> Unit
    ) {
        val results = List(2) { SettableFuture.create<Operation.State.SUCCESS>() }
        val operations = results.map { result ->
            Mockito.mock(Operation::class.java).also { `when`(it.result).thenReturn(result) }
        }
        val policies = mutableListOf<Any?>()
        ShadowLog.clear()
        withWorkManagerStandIn(workManager(), caller, { name, arguments ->
            if (name == "enqueueUniquePeriodicWork") {
                policies.add(arguments[1])
                operations[policies.size - 1]
            } else null
        }) { test(results[0], results[1], policies) }
    }

    private fun failedFallbackWarnings(): List<ShadowLog.LogItem> = ShadowLog.getLogsForTag(BackupWorker.TAG)
        .filter { it.type == Log.WARN && it.msg?.contains("re-registration of REGULAR failed (IllegalStateException)") == true }

    /** Completion barrier: the runs handed to the single worker thread before this task have ended. */
    private fun workerIsIdle() {
        workerExecutor.submit(Runnable {}).get(10L, TimeUnit.SECONDS)
    }

    private companion object {
        /** The persisted unique name, written out so that a rename fails here. */
        const val REGULAR = "REGULAR"
    }
}
