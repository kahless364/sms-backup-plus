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
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.isActive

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
