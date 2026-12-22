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

import android.app.ForegroundServiceStartNotAllowedException
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import java.util.concurrent.CancellationException

/**
 * U-075 (BUG-029): asks WorkManager to run this worker as a foreground service with [info].
 * Returns true when the request was accepted. When Android refuses the start because the app
 * is in the background (Android 12 and later, ForegroundServiceStartNotAllowedException), it
 * writes one warning with [tag], naming [site] and the exception's class only, and returns
 * false: the run continues as ordinary background work, without the notification.
 *
 * Only that refusal is absorbed. A cancellation (java.util.concurrent.CancellationException,
 * itself an IllegalStateException) is rethrown first. The Android 14 foreground-service type
 * errors (siblings of the refusal under ServiceStartNotAllowedException, which is therefore
 * not caught; a manifest regression such as BUG-016), WorkManager's own
 * IllegalStateException, SecurityException and every Error propagate unchanged.
 */
internal suspend fun CoroutineWorker.setForegroundOrContinue(
    info: ForegroundInfo,
    tag: String,
    site: String
): Boolean {
    try {
        setForeground(info)
        return true
    } catch (e: IllegalStateException) {
        if (e is CancellationException) throw e
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && ForegroundRefusal.isRefusal(e)) {
            Log.w(tag, "$site: foreground start not allowed; continuing without the foreground (${e.javaClass.simpleName})")
            return false
        }
        throw e
    }
}

/**
 * The only reference to an API 31 class. It is kept out of the function above so that on
 * API 24 to 30, where ForegroundServiceStartNotAllowedException does not exist, this class is
 * never loaded or verified: the SDK_INT test is the only way in.
 */
@RequiresApi(Build.VERSION_CODES.S)
private object ForegroundRefusal {
    fun isRefusal(e: IllegalStateException): Boolean = e is ForegroundServiceStartNotAllowedException
}
