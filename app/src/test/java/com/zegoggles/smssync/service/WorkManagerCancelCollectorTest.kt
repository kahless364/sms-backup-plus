package com.zegoggles.smssync.service

import android.content.Context
import android.util.Log
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.service.state.SyncEvent
import com.zegoggles.smssync.service.state.SyncStateRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLog

/**
 * U-074 (BUG-024, SC-2): MainViewModel cancels the job WorkManagerCancelCollector.collect returns
 * when a run finishes, when a new run starts and in onCleared. That cancel is not an error and
 * writes no warning; a real error in the collector, with its job active, is still logged. The
 * collector runs on Dispatchers.IO, so each test joins the returned job before it reads the log.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class WorkManagerCancelCollectorTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        context = RuntimeEnvironment.application
        ShadowLog.clear()
    }

    /** K1 (AC-14): the collector's own job is cancelled while it waits for a Cancel event. */
    @Test
    fun collect_jobCancelledWhileWaiting_logsNothing() = runBlocking<Unit> {
        val events = MutableSharedFlow<SyncEvent>()
        val repository = Mockito.mock(SyncStateRepository::class.java)
        Mockito.`when`(repository.events).thenReturn(events)

        val job = WorkManagerCancelCollector.collect(context, repository, "MANUAL")
        // The collector is waiting in first() once it has subscribed; only then is the cancel a cancel of a waiting collector.
        withTimeout(WAIT_MS) { events.subscriptionCount.first { it > 0 } }
        job.cancel()
        job.join()

        assertWithMessage("the collector's job is cancelled").that(job.isCancelled).isTrue()
        assertWithMessage("entries at Log.WARN with tag SMSBackup+").that(workerLogs(Log.WARN)).isEmpty()
        assertWithMessage("entries at Log.ERROR with tag SMSBackup+").that(workerLogs(Log.ERROR)).isEmpty()
    }

    /** K2 (AC-14): a real error while the job is active is still a warning with its throwable. */
    @Test
    fun collect_eventsFlowFails_logsWarning() = runBlocking<Unit> {
        val failure = IllegalStateException("u074 events unavailable")
        val repository = Mockito.mock(SyncStateRepository::class.java)
        Mockito.`when`(repository.events).thenThrow(failure)

        val job = WorkManagerCancelCollector.collect(context, repository, "MANUAL")
        withTimeout(WAIT_MS) { job.join() }

        assertWithMessage("the collector's job is cancelled").that(job.isCancelled).isFalse()
        val warnings = workerLogs(Log.WARN)
        assertWithMessage("entries at Log.WARN with tag SMSBackup+").that(warnings.map { it.msg }).containsExactly(
            "WorkManagerCancelCollector: error collecting cancel for MANUAL")
        assertWithMessage("class of the warning's throwable").that(warnings.single().throwable?.javaClass)
            .isEqualTo(IllegalStateException::class.java)
        assertWithMessage("message of the warning's throwable").that(warnings.single().throwable?.message)
            .isEqualTo("u074 events unavailable")
    }

    private companion object {
        const val WAIT_MS = 10_000L
    }
}
