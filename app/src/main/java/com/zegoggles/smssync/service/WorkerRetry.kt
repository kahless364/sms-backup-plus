package com.zegoggles.smssync.service

import android.util.Log
import androidx.work.Data
import androidx.work.ListenableWorker
import androidx.work.workDataOf
import com.zegoggles.smssync.scheduler.WorkManagerScheduler

/**
 * U-081 (BUG-030): what a run that wants to be tried again returns. It is a retry, or a failure
 * with the reason "backoff_cap_exceeded" when WorkManager would delay that retry by more than
 * 300 s (CNTR-MODERNIZATION-004, INV-3). Then one warning is written with [tag], naming [site].
 *
 * WorkManager delays a retry of attempt N by 30 s * 2^N, whatever ended the earlier starts
 * (N is runAttemptCount; the first start is attempt 0): 30, 60, 120 and 240 s for attempts 0
 * to 3, 480 s for attempt 4. So the first four attempts may be retried and later ones may not.
 *
 * WorkManager counts every start, also one that the system stopped or whose process died, and
 * sets the count back only at the end of a period of periodic work. Stops therefore never
 * refuse a start, but they lengthen the delay of a later retry: after four of them the first
 * real mail failure ends the work without a retry (periodic work waits for its next period).
 *
 * Call this only where a run asks for a retry, never at its start.
 *
 * U-088: [giveUpData] takes the place of the reason "backoff_cap_exceeded" in that failure: a backup
 * that asked for a retry because the mail server refused a message gives the refusal's data instead.
 * A restore passes none.
 */
internal fun ListenableWorker.retryOrGiveUp(tag: String, site: String, giveUpData: Data? = null): ListenableWorker.Result {
    // Shifting a Long by 64 shifts it by 0: without the limit, attempt 64 would count as 30 s.
    val delaySecs = WorkManagerScheduler.BACKOFF_INITIAL_SECS shl runAttemptCount.coerceAtMost(MAX_SHIFT)
    if (delaySecs <= WorkManagerScheduler.BACKOFF_MAX_SECS) return ListenableWorker.Result.retry()
    Log.w(tag, "$site: backoff cap exceeded at attempt $runAttemptCount; " +
        "a retry would wait more than ${WorkManagerScheduler.BACKOFF_MAX_SECS}s, returning failure")
    // RestoreWorker.KEY_FAILURE_REASON is the same key.
    return ListenableWorker.Result.failure(giveUpData ?: workDataOf(BackupWorker.KEY_FAILURE_REASON to "backoff_cap_exceeded"))
}

/** 30 s * 2^32 is far above the limit and does not overflow a Long. */
private const val MAX_SHIFT = 32
