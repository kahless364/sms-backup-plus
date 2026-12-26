/*
 * Copyright (c) 2024 SMS Backup+
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.zegoggles.smssync.service

import android.util.Log
import com.zegoggles.smssync.mail.transport.MailTransport
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.isActive
import kotlinx.coroutines.job
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * U-074 (BUG-024): the first statement of each broad catch on a worker's run path and of the
 * cancel collector's catch.
 *
 * The state of the job running the caller decides, not the type of [e]. If that job is
 * cancelled (the user's cancel, a REPLACE of the unique work, a stop by the system), the run
 * ends cancelled, whatever was thrown: this function throws, so the caller's failure handling
 * (error line, Result.failure) does not run. A CancellationException is rethrown as it is; any
 * other exception is first written once at warning level with [tag], naming [site], so it is not
 * lost, and the job's own CancellationException is thrown. With [logCancel] (the two doWork
 * sites only) one information line "<site>: run cancelled" is written.
 * CNTR-MODERNIZATION-004, Error Handling: "Cancellation is terminal, not failure."
 *
 * If the job is active, this returns and the caller handles [e] as before, even when [e] is a
 * CancellationException: WorkManager (2.9.1 and 2.12.0) treats a worker that ends with a
 * CancellationException while it was not stopped as failed (one-time work is recorded FAILED,
 * periodic work waits for its next period), so the worker's report agrees.
 *
 * Call it from the run's own coroutine: inside a coroutineScope or withTimeout block the job
 * asked is the inner one, not the run's.
 */
internal suspend fun rethrowIfCancelled(e: Exception, tag: String, site: String, logCancel: Boolean = false) {
    val context = currentCoroutineContext()
    if (context.isActive) return
    if (e !is CancellationException) {
        Log.w(tag, "$site: exception while the run was being cancelled; the run ends cancelled", e)
    }
    if (logCancel) Log.i(tag, "$site: run cancelled")
    if (e is CancellationException) throw e
    context.ensureActive()
}

/** BUG-049: how long the work of a cancelled run gets to end by itself before its transport is closed. */
internal const val CANCEL_GRACE_MS = 2_000L

/**
 * BUG-049: [work] is what a backup run does with [transport]. The transport is closed when the
 * work has ended, however it ended, and when the job running the caller is cancelled meanwhile
 * (CNTR-MODERNIZATION-007, Rule 7; CNTR-MODERNIZATION-004, Rule 9).
 *
 * At a cancel the work first gets [CANCEL_GRACE_MS] to end by itself: an upload whose reply
 * comes in that time is recorded as before, and the run stops at its next check. Then the
 * transport is closed. That ends a call of [work] that waits in a read or a TLS handshake on
 * one of the transport's connections, or in a write on an unencrypted one: the call fails with
 * a MailException, and the catch that receives it asks [rethrowIfCancelled].
 *
 * The close of an encrypted connection writes a closing alert first. While that cannot be
 * written, the close waits and ends nothing on that connection (Rule 7, known gap 1): while
 * the work is blocked in a write on it, when the run keeps its turn until that write ends by
 * itself; or while its send buffer is full, when a read of the work ends by its own limit of
 * 120 s. What follows then depends on the kind of TLS socket. With the engine kind, as far as
 * it was run, the run ends and gives its turn back, and the closing thread and its socket stay
 * until the operating system gives the connection up: one of each for every such cancel. With
 * a TLS whose second close waits behind the first, the run stays in its own close of the
 * connection and keeps its turn. What the socket over the file descriptor does (Android 7 to
 * 10) is not known.
 *
 * A cancel reaches this on the thread that cancels (for a worker, a thread of WorkManager's),
 * which must not wait. So the grace and the close after a cancel run on a thread of their own.
 * The close at the end runs on the caller's thread. A cancel that comes when the work has ended
 * closes nothing itself. [work] runs in the caller's own coroutine: no scope is opened around
 * it, so [rethrowIfCancelled] inside it asks the run's own job.
 */
internal suspend fun <T> closingTransport(transport: MailTransport, work: suspend () -> T): T {
    val workEnded = CountDownLatch(1)
    val cancelWatch = Job(currentCoroutineContext().job)
    cancelWatch.invokeOnCompletion { cause ->
        if (cause != null) Thread({ closeUnlessTheWorkEnds(transport, workEnded) }, "transport-close").apply { isDaemon = true }.start()
    }
    try {
        return work()
    } finally {
        workEnded.countDown()
        cancelWatch.complete()
        closeQuietly(transport)
    }
}

/** On the closing thread: the grace, then the close. Once the work has ended nothing is closed here: its finally does that. */
private fun closeUnlessTheWorkEnds(transport: MailTransport, workEnded: CountDownLatch) {
    if (!workEnded.await(CANCEL_GRACE_MS, TimeUnit.MILLISECONDS)) closeQuietly(transport)
}

/** The port's close() does not throw. An implementation that does must not end the app or replace the run's result. */
private fun closeQuietly(transport: MailTransport) {
    runCatching { transport.close() }.onFailure { Log.w(BackupWorker.TAG, "closing the mail transport failed", it) }
}
