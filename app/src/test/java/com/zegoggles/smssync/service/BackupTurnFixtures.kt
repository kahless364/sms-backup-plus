package com.zegoggles.smssync.service

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ForegroundInfo
import androidx.work.ForegroundUpdater
import androidx.work.ListenableWorker
import androidx.work.ProgressUpdater
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.testing.TestForegroundUpdater
import androidx.work.testing.TestListenableWorkerBuilder
import androidx.work.testing.TestProgressUpdater
import com.google.common.util.concurrent.ListenableFuture
import com.zegoggles.smssync.contacts.ContactAccessor
import com.zegoggles.smssync.di.MailTransportFactory
import com.zegoggles.smssync.mail.transport.MailTransport
import com.zegoggles.smssync.preferences.AuthPreferences
import com.zegoggles.smssync.preferences.Preferences
import java.util.UUID
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull

/*
 * U-086: two backups in one test.
 *
 * The busy one runs on a thread of its own ([TurnBench.beside]) and is held at a [Gate], for example
 * inside its upload. The other one is started with [arrive] in the test's own coroutine: that call
 * returns when the run has ended or has suspended, so when it returns nothing of the run is still to
 * come. [TurnBackup.situation] then tells "waits" (suspended, and the worker has written that it
 * waits for another backup) from "has ended". No test sleeps and hopes. A run that waits goes on only
 * when the test's coroutine suspends, in [TurnBackup.awaitEnd].
 *
 * Every wait has a limit of TURN_LIMIT_MS, so a run that waits for ever fails its test by name. What
 * stands inside [bounded] ends after six times that; thread waits outside it have the limit only.
 * [TurnBench.close] ends what is left and gives the turn back for the tests that follow. If it had to
 * take the turn away, a run has lost it: then it throws, so that a test that had passed fails.
 */

internal const val TURN_LIMIT_MS = 10_000L

/** U-086: a point at which a run stands still until the test opens it. */
internal class Gate {
    private val reached = CountDownLatch(1)
    private val opened = CountDownLatch(1)

    /** Called by the run. It passes at once when the gate is open. */
    fun pass() {
        reached.countDown()
        check(opened.await(12 * TURN_LIMIT_MS, TimeUnit.MILLISECONDS)) { "fixture: the gate was never opened" }
    }

    fun awaitReached() = check(reached.await(TURN_LIMIT_MS, TimeUnit.MILLISECONDS)) { "fixture: the run has not reached the gate" }

    fun open() = opened.countDown()
}

/** U-086: a run of a worker, on the test's coroutine or beside it. */
internal open class TurnRun(val label: String, private val build: () -> CoroutineWorker) {
    val run = RetryCapRun()
    val worker: CoroutineWorker by lazy(LazyThreadSafetyMode.NONE) { build() }
    /** Several runs can share one, to see their order: "<label> begins" (a backup's create()), "<label> ends". */
    var diary: MutableList<String> = CopyOnWriteArrayList()
    private var thread: Thread? = null

    fun startBeside() {
        worker
        thread = Thread { runBlocking<Unit> { runToEnd(run, worker) } }.apply { isDaemon = true; start() }
    }

    /** Called by [arrive] just before the run starts. */
    open fun aboutToArrive() = Unit

    /** For a run that was started beside the test: waits for its thread, and says how the run ended. */
    fun finish(): String {
        val t = checkNotNull(thread) { "fixture: not started beside the test" }
        t.join(TURN_LIMIT_MS)
        return if (t.isAlive) "still runs" else run.end
    }

    /** For a run that was started with [arrive]: lets it go on, and says how it ended ("no result": it has not). */
    suspend fun awaitEnd(): String {
        withTimeoutOrNull(TURN_LIMIT_MS) { run.job.join() }
        return if (run.job.isCompleted) run.end else "no result"
    }
}

/** U-086: one run of BackupWorker as WorkManager would start it, and what it did. */
internal class TurnBackup(
    private val harness: LateSmsHarness,
    val type: BackupType,
    attempt: Int = 0,
    val transport: RecordingTransport = RecordingTransport(),
    engine: (WorkerEngineFactory) -> WorkerEngineFactory = { it },
    /** What WorkManager answers to a published progress state; at once by default. */
    publication: (state: String?) -> ListenableFuture<Void>? = { null },
    events: MutableList<String> = CopyOnWriteArrayList()
) : TurnRun(type.name, {
    val factory = object : WorkerFactory() {
        override fun createWorker(appContext: Context, workerClassName: String,
                                  workerParameters: WorkerParameters): ListenableWorker? {
            if (workerClassName != BackupWorker::class.java.name) return null
            val prefs = Preferences(appContext)
            val authPrefs = AuthPreferences(appContext)
            return BackupWorker(appContext, workerParameters, prefs, authPrefs,
                MailTransportFactory { events.add(CREATE); transport },
                ContactAccessor(), engine(WorkerEngineFactory(appContext, prefs, authPrefs)))
        }
    }
    TestListenableWorkerBuilder<BackupWorker>(harness.context)
        .setWorkerFactory(factory)
        .setTags(listOf(BackupWorker::class.java.name, type.name))
        .setRunAttemptCount(attempt)
        .setForegroundUpdater(object : ForegroundUpdater {
            override fun setForegroundAsync(context: Context, id: UUID, foregroundInfo: ForegroundInfo): ListenableFuture<Void> {
                events.add(FOREGROUND)
                return TestForegroundUpdater().setForegroundAsync(context, id, foregroundInfo)
            }
        })
        .setProgressUpdater(object : ProgressUpdater {
            override fun updateProgress(context: Context, id: UUID, data: Data): ListenableFuture<Void> {
                val state = data.getString(BackupWorker.PROGRESS_KEY_STATE)
                events.add("state $state")
                return publication(state) ?: TestProgressUpdater().updateProgress(context, id, data)
            }
        })
        .build()
}) {
    /** In order: the foreground request, each published state ("state LOGIN"), each transport created. */
    val events: List<String> = events

    val transportsCreated: Int get() = events.count { it == CREATE }
    val uploads: List<Long> get() = transport.appended.map { it.smsId!!.toLong() }

    private var waitingLinesBefore = 0
    private fun waitingLines() =
        appLines("BackupWorker: waiting for another backup to finish (type=$type)").count { it.type == Log.INFO }

    /** So that the waiting line of an earlier run of this type is not taken for this one's. */
    override fun aboutToArrive() { waitingLinesBefore = waitingLines() }

    /** Asked after [arrive] has returned: where the run is. */
    fun situation(): String = when {
        run.job.isCompleted -> "has ended: ${run.end}"
        waitingLines() > waitingLinesBefore -> "waits"
        else -> "is suspended, but does not wait for its turn"
    }

    companion object {
        const val CREATE = "create"
        const val FOREGROUND = "foreground"
        /** How the worker names the waiting state; the constant does not exist before the change. */
        const val WAITING = "WAITING_BACKUP"
    }
}

/** U-086: starts [turnRun] in this scope and returns when it has ended or has suspended for the first time. */
internal fun CoroutineScope.arrive(turnRun: TurnRun) {
    val run = turnRun.run
    turnRun.aboutToArrive()
    run.job = launch(start = CoroutineStart.UNDISPATCHED) {
        try {
            run.result = turnRun.worker.doWork()
        } catch (t: Throwable) {
            run.thrown = t
            throw t
        } finally {
            turnRun.diary.add("${turnRun.label} ends")
        }
    }
}

/** U-086: the test's coroutine. The limit ends it where it suspends; it is above the sum of the waits in any one test. */
internal fun bounded(test: suspend CoroutineScope.() -> Unit) = runBlocking<Unit> { withTimeout(6 * TURN_LIMIT_MS) { test() } }

/** U-086: the runs beside a test, their gates, and the clean-up after it. */
internal class TurnBench(private val harness: LateSmsHarness) : AutoCloseable {
    private val gates = mutableListOf<Gate>()
    private val runs = mutableListOf<TurnRun>()

    init {
        // A worker an earlier test left to WorkManager may still have its turn for a moment.
        for (look in 1..500) if (mutex()?.isLocked == true) Thread.sleep(10)
        check(mutex()?.isLocked != true) { "fixture: an earlier test has not given the turn back" }
    }

    fun gate() = Gate().also { gates.add(it) }

    fun beside(turnRun: TurnRun) {
        runs.add(turnRun)
        turnRun.startBeside()
    }

    /** Starts a backup of [type] that is held in its first upload, before the server has the SMS, until the gate opens. */
    fun heldInItsUpload(type: BackupType): Pair<TurnBackup, Gate> {
        val gate = gate()
        val backup = TurnBackup(harness, type).apply { transport.beforeAppend = { gate.pass() } }
        beside(backup)
        gate.awaitReached()
        return backup to gate
    }

    /**
     * Called after every test that uses the bench. Throws when the turn was still taken. A test that has
     * failed already keeps its own failure: `use` adds this one to it, the rule of BackupsWaitTest drops it.
     */
    override fun close() {
        gates.forEach { it.open() }
        runs.forEach { it.finish() }
        // After a failed test the turn can still be taken. A run that was just served has it rightfully and
        // gives it back by itself, so each round waits for that first; only what is then left is taken away.
        val mutex = mutex() ?: return
        var takenAway = false
        repeat(5) {
            for (look in 1..200) if (mutex.isLocked) Thread.sleep(10)
            if (mutex.isLocked) {
                takenAway = true
                runCatching { mutex.unlock() }
            }
        }
        runs.forEach { it.finish() }
        check(!takenAway) { "the turn was still taken after the test: a run has not given it back" }
    }

    /** The lock itself, by reflection, so that production has no door for tests. Null before the change. */
    private fun mutex(): Mutex? = try {
        Class.forName("com.zegoggles.smssync.service.BackupTurn").getDeclaredField("mutex").apply { isAccessible = true }.get(null) as Mutex
    } catch (e: ClassNotFoundException) {
        null
    }
}

/**
 * U-086: what a backup does below the turn: the real fetch and the real upload loop, without doWork and so
 * without the lock. For the tests that need a second backup inside a first one, on the same thread.
 */
internal fun LateSmsHarness.backupBelowTheTurn(transport: MailTransport) {
    val prefs = Preferences(context)
    val types = prefs.dataTypePreferences.enabled()
    val engine = WorkerEngineFactory(context, prefs, AuthPreferences(context))
    val worker = TestListenableWorkerBuilder<BackupWorker>(context)
        .setWorkerFactory(BackupWorker.TestableBackupWorkerFactoryWithTransport(transport))
        .build()
    val config = BackupConfig(transport, 0, prefs.maxItemsPerSync, prefs.backupContactGroup, BackupType.MANUAL, types, false)
    val cursors = BulkFetcher(BackupItemsFetcher(context.contentResolver, BackupQueryBuilder(prefs.dataTypePreferences)))
        .fetch(types, null, prefs.maxItemsPerSync)
    try {
        val count = cursors.count()
        if (count > 0) runBlocking {
            worker.backupCursors(cursors, config, prefs, engine.createMessageConverter(engine.createPersonLookup(), ContactAccessor()), null, count)
        }
    } finally {
        cursors.close()
    }
}
