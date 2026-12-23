package com.zegoggles.smssync.service

import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.ListenableWorker
import com.google.common.truth.Truth.assertWithMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.robolectric.shadows.ShadowLog

/** U-081: what one run of doWork() did: the Result it returned, or what it threw, and its job. */
internal class RetryCapRun {
    lateinit var job: Job
    var result: ListenableWorker.Result? = null
    var thrown: Throwable? = null

    /** The end of the run in one text, so that a failed assertion names what happened instead. */
    val end: String
        get() {
            val t = thrown
            val r = result
            return when {
                t is CancellationException -> "cancelled"
                t != null -> "threw ${t.javaClass.name}"
                r is ListenableWorker.Result.Success -> "success"
                r is ListenableWorker.Result.Retry -> "retry"
                r is ListenableWorker.Result.Failure -> "failure(${r.outputData.getString("failure_reason")})"
                else -> "no result"
            }
        }
}

/** U-081: story U-067's harness: doWork() in a lazily started child of this scope, joined. */
internal suspend fun CoroutineScope.runToEnd(run: RetryCapRun, worker: CoroutineWorker) {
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

/** U-081: the entries with the app's tag, at any level, whose text is exactly [text]. */
internal fun appLines(text: String): List<ShadowLog.LogItem> =
    ShadowLog.getLogsForTag(BackupWorker.TAG).filter { it.msg == text }

/** U-081: the entries with the app's tag, at any level, that speak of the retry cap. */
internal fun capLines(): List<ShadowLog.LogItem> =
    ShadowLog.getLogsForTag(BackupWorker.TAG).filter { it.msg?.contains("backoff cap exceeded") == true }

/** U-081 (AC-3, AC-6): the run gave its retry up: the failure, its reason and exactly one warning. */
internal fun assertGivenUp(run: RetryCapRun, site: String, attempt: Int) {
    assertWithMessage("end of the run at attempt $attempt").that(run.end).isEqualTo("failure(backoff_cap_exceeded)")
    val lines = capLines()
    assertWithMessage("entries about the cap").that(lines).hasSize(1)
    assertWithMessage("level of the entry about the cap").that(lines.single().type).isEqualTo(Log.WARN)
    assertWithMessage("text of the entry about the cap").that(lines.single().msg)
        .matches("$site: backoff cap exceeded at attempt $attempt\\b.*")
}
