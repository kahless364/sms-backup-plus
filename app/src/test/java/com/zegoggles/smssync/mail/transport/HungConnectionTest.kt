package com.zegoggles.smssync.mail.transport

import android.content.Context
import androidx.preference.PreferenceManager
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.testing.TestListenableWorkerBuilder
import com.fsck.k9.mail.internet.MimeMessage
import com.fsck.k9.mail.internet.MimeMessageHelper
import com.fsck.k9.mail.internet.TextBody
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.auth.TokenRefresher
import com.zegoggles.smssync.contacts.ContactAccessor
import com.zegoggles.smssync.di.MailTransportFactory
import com.zegoggles.smssync.mail.ConversionResult
import com.zegoggles.smssync.mail.DataType
import com.zegoggles.smssync.mail.TlsTrustPolicy
import com.zegoggles.smssync.mail.transport.ScriptedImapServer.Companion.CLOSE
import com.zegoggles.smssync.mail.transport.ScriptedImapServer.Companion.GO_AHEAD
import com.zegoggles.smssync.mail.transport.ScriptedImapServer.Companion.TAG
import com.zegoggles.smssync.mail.transport.ScriptedImapServer.Companion.pause
import com.zegoggles.smssync.preferences.AuthPreferences
import com.zegoggles.smssync.preferences.Preferences
import com.zegoggles.smssync.service.BackupType
import com.zegoggles.smssync.service.BackupWorker
import com.zegoggles.smssync.service.LateSmsHarness
import com.zegoggles.smssync.service.RecordingTransport
import com.zegoggles.smssync.service.SmsFixture
import com.zegoggles.smssync.service.TURN_LIMIT_MS
import com.zegoggles.smssync.service.TurnBackup
import com.zegoggles.smssync.service.TurnBench
import com.zegoggles.smssync.service.TurnRun
import com.zegoggles.smssync.service.WorkerEngineFactory
import com.zegoggles.smssync.service.appLines
import com.zegoggles.smssync.service.arrive
import com.zegoggles.smssync.service.bounded
import java.io.IOException
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.sync.Mutex
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLog

/**
 * BUG-049: a backup that waits for the mail server in a read gives its turn back when it is cancelled, after a
 * grace in which an upload the server confirms still counts; no read of the server's answer begins after the
 * limit; a run leaves no connection open; and a closed transport fails every later call with a MailException.
 * The adapter, the vendored mail library and the sockets are the real ones, on the loopback address; only the
 * server is scripted. The worker is the real BackupWorker; how two runs are brought together is described in
 * BackupTurnFixtures.kt.
 *
 * Every connection here is unencrypted, and the limit is set to 1.5 s or to 4.5 s. What these tests do
 * not show (a write that is blocked on an encrypted connection, a read under way there, a go-ahead that the
 * server repeats, the default of 300 s) is stated in CNTR-MODERNIZATION-007, Rule 7.
 *
 * Every wait has a limit that fails the test by name: a connection the client leaves alone is closed by the
 * server after 30 s, the trickle ends by itself, and [BlockedTestTransport] lets go after [BLOCK_LIMIT_MS].
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class HungConnectionTest {

    private lateinit var context: Context
    private lateinit var harness: LateSmsHarness
    private lateinit var server: ScriptedImapServer
    private lateinit var bench: TurnBench

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        context = RuntimeEnvironment.application
        harness = LateSmsHarness(context)
        // Rule 4b: a REGULAR or INCOMING run ends at once while auto backup is off, and off is the default.
        PreferenceManager.getDefaultSharedPreferences(context).edit().putBoolean("enable_auto_sync", true).commit()
        server = ScriptedImapServer()
        ShadowLog.clear()
        bench = TurnBench(harness)
    }

    /** Runs before the rule below: a run that still waits for the server is released by the server's end. */
    @After
    fun tearDown() {
        if (::server.isInitialized) server.close()
    }

    /** Every test here ends with this check: no run has kept the turn. It fails only a test that had passed. */
    @get:Rule
    val everyRunGivesTheTurnBack: TestWatcher = object : TestWatcher() {
        override fun succeeded(description: Description) = bench.close()
        override fun failed(e: Throwable, description: Description) {
            if (::bench.isInitialized) runCatching { bench.close() }
        }
    }

    // ---- AC-1, AC-3, AC-4: a cancelled run that waits for the server ---------------------------------------

    /** The server takes the text of the upload and then says nothing: the run's thread sits in a socket read. */
    @Test
    fun cancelledWhileItWaitsForTheServer_endsCancelled_andTheNextBackupIsServed() {
        val id = harness.sms.add(D, PHONE, "sms 0")
        server.onAppend(GO_AHEAD)
        val hung = runOf(BackupType.REGULAR, newTransport())
        bench.beside(hung)
        awaitThat("the server has the text of the upload") { server.received.size == 1 }
        val next = TurnBackup(harness, BackupType.INCOMING)
        bounded {
            arrive(next)
            assertWithMessage("the next backup while the first waits for the server").that(next.situation()).isEqualTo("waits")
            val cancelledAt = System.nanoTime()
            hung.run.job.cancel()
            assertWithMessage("end of the cancelled backup").that(hung.finish()).isEqualTo("cancelled")
            assertWithMessage("ms from the cancel to the end of the cancelled backup")
                .that((System.nanoTime() - cancelledAt) / 1_000_000).isAtMost(FREE_LIMIT_MS)
            // The next backup goes on only when this coroutine suspends, so this is what the cancelled one left.
            assertWithMessage("what the cancelled backup left").that(left()).isEqualTo("watermark none; 0 recorded; on the server []")
            assertWithMessage("end of the next backup").that(next.awaitEnd()).isEqualTo("success")
        }
        assertWithMessage("uploads of the next backup").that(next.uploads.toString()).isEqualTo("[$id]")
        assertWithMessage("lines that name the I/O error of the cancelled run")
            .that(appLines("BackupWorker.fetchAndBackupItems: exception while the run was being cancelled; the run ends cancelled").size).isEqualTo(1)
        assertWithMessage("\"MailException — retrying\" lines").that(appLines("BackupWorker: MailException — retrying").size).isEqualTo(0)
        assertWithMessage("\"run cancelled\" lines").that(appLines("BackupWorker: run cancelled").size).isEqualTo(1)
    }

    /**
     * The server confirms the upload half a second after the cancel, inside the grace: nothing is cut. The message
     * counts, as it did before BUG-049, the run stops at the loop's next check, the next backup does not upload
     * the message again, and the thread that would have closed the transport closes nothing, because the work
     * has ended. Guard: it passes on the code before the fix, which closed nothing.
     */
    @Test
    fun cancelledDuringAnUploadTheServerConfirmsInTime_theMessageCounts_andIsNotUploadedAgain() {
        harness.sms.add(D, PHONE, "sms 0")
        val later = harness.sms.add(D + 1000, PHONE, "sms 1")
        server.onAppend(GO_AHEAD, pause(REPLY_AFTER_MS), "$TAG OK [APPENDUID 1 7] stored")
        val transport = CountingTestTransport(newTransport())
        val cancelled = runOf(BackupType.REGULAR, transport)
        bench.beside(cancelled)
        awaitThat("the server has the text of the first upload") { server.received.size == 1 }
        cancelled.run.job.cancel()
        assertWithMessage("end of the backup that was cancelled during its upload").that(cancelled.finish()).isEqualTo("cancelled")
        assertWithMessage("what the backup left that was cancelled during its upload").that(left())
            .isEqualTo("watermark D+0; 1 recorded; on the server [0]")
        assertWithMessage("lines of a cut call, in a run whose call was not cut")
            .that(appLines("BackupWorker.fetchAndBackupItems: exception while the run was being cancelled; the run ends cancelled").size).isEqualTo(0)
        val next = TurnBackup(harness, BackupType.INCOMING)
        bounded {
            arrive(next)
            assertWithMessage("end of the backup after the cancelled upload").that(next.awaitEnd()).isEqualTo("success")
        }
        assertWithMessage("uploads of the backup after the cancelled upload").that(next.uploads.toString()).isEqualTo("[$later]")
        assertWithMessage("closes after a work that ended inside the grace").that(transport.closesByTheClosingThread())
            .isEqualTo("0 by the closing thread")
    }

    /**
     * Status 400, a token refresh and a second transport: the run is cancelled while that one's upload blocks.
     * Both transports are doubles: the scripted server cannot refuse a login.
     */
    @Test
    fun cancelledInTheSecondAttemptAfterARefusedLogin_theSecondTransportIsClosedToo() {
        harness.sms.add(D, PHONE, "sms 0")
        val first = RecordingTransport().apply { onCheckSettings = { throw XOAuth2FailedException(400, null) } }
        val second = BlockedTestTransport()
        val refused = runOf(BackupType.REGULAR, first, second, engine = ::withAnEasyTokenRefresh)
        bench.beside(refused)
        second.awaitUpload()
        refused.run.job.cancel()
        assertWithMessage("end of the backup that was cancelled in its second attempt").that(refused.finish()).isEqualTo("cancelled")
        assertWithMessage("what ended the upload of the second transport").that(second.endedBy).isEqualTo("close()")
    }

    /**
     * The same second attempt fails with a mail error while nobody has cancelled the run: it keeps its mapping,
     * and its transport is closed at the end, on the run's own thread and before the run gives its turn back.
     * Both transports are doubles.
     */
    @Test
    fun secondAttemptFailsWhileTheRunIsNotCancelled_keepsItsMapping_andItsTransportIsClosedOnTheRunsThread() {
        harness.sms.add(D, PHONE, "sms 0")
        val first = RecordingTransport().apply { onCheckSettings = { throw XOAuth2FailedException(400, null) } }
        val second = FailingTestTransport()
        val failing = runOf(BackupType.REGULAR, first, second, engine = ::withAnEasyTokenRefresh)
        val ownThread = Thread.currentThread()
        bounded {
            arrive(failing)
            assertWithMessage("end of the backup whose second attempt failed").that(failing.awaitEnd())
                .isEqualTo("failure(auth_error_after_refresh)")
        }
        assertWithMessage("closes of the second transport").that(second.closes(ownThread))
            .isEqualTo("closed 1 time(s), on the run's own thread, inside its turn")
    }

    // ---- The end of a run: no connection is left open (U-088 builds on it) ----------------------------------

    @Test
    fun afterABackup_noConnectionOfTheRunIsLeftOpen() {
        harness.sms.add(D, PHONE, "sms 0")
        assertWithMessage("the backup").that(backup(newTransport()))
            .isEqualTo("success, 1 backed up; watermark D+0; 1 recorded; on the server [0]")
        assertWithMessage("connections of the run after its end").that(stillOpen()).isEqualTo("0 of 3 still open")
    }

    @Test
    fun afterARefusedBackup_noConnectionOfTheRunIsLeftOpen() {
        harness.sms.add(D, PHONE, "sms 0")
        server.onAppend(GO_AHEAD, "$TAG NO [OVERQUOTA] Mailbox is full")
        assertWithMessage("the refused backup").that(backup(newTransport()))
            .isEqualTo("failure; watermark none; 0 recorded; on the server []")
        assertWithMessage("connections of the run after its end").that(stillOpen()).isEqualTo("0 of 3 still open")
    }

    /** After close() a transport reaches the server no more, and says so at once. A second close() does nothing. */
    @Test
    fun closedTransport_makesNoNewConnection_andItsCallsFailAtOnce() {
        val transport = newTransport()
        transport.checkSettings()
        val before = server.accepted
        close(transport)
        close(transport)
        assertWithMessage("checkSettings() after close()").that(endOf { transport.checkSettings() })
            .isEqualTo("MailException: The connection was closed by the app")
        Thread.sleep(SETTLE_MS) // a connection made in spite of the close has reached the server's count by now
        assertWithMessage("connections the server has accepted since the close").that("${server.accepted - before} new").isEqualTo("0 new")
    }

    /**
     * CNTR-MODERNIZATION-007, Rule 7: after close() every later operation that needs the server fails with a
     * MailException, however often it is asked: also a second upload to a folder that was open at the close.
     */
    @Test
    fun afterClose_everyLaterOperationFailsWithAMailException_alsoOnAFolderThatWasOpen() {
        val transport = newTransport()
        val folder = transport.openFolder(DataType.SMS, Preferences(context).dataTypePreferences)
        assertWithMessage("an upload before close()").that(endOf { upload(transport, folder, D) }).isEqualTo("returned normally")
        close(transport)
        assertWithMessage("the first upload after close()").that(endOf { upload(transport, folder, D + 1000) }).isEqualTo(CLOSED_BY_THE_APP)
        assertWithMessage("the second upload after close()").that(endOf { upload(transport, folder, D + 2000) }).isEqualTo(CLOSED_BY_THE_APP)
        assertWithMessage("checkSettings() after two failed uploads").that(endOf { transport.checkSettings() }).isEqualTo(CLOSED_BY_THE_APP)
        assertWithMessage("messages the server has stored").that(server.stored.map { (it - D) / 1000 }.toString()).isEqualTo("[0]")
    }

    // ---- AC-2: no read of the server's answer begins after the limit ----------------------------------------

    /** After the text the server sends an untagged line every 100 ms and never the final reply. */
    @Test
    fun serverThatNeverEndsItsAnswer_theUploadFailsAtTheLimit_andTheNextBackupTakesTheSms() {
        harness.sms.add(D, PHONE, "sms 0")
        server.onAppend(GO_AHEAD, *trickle(), CLOSE)
        val limited = newTransport().also { limitAnswers(it, TRICKLE_LIMIT_MS) }
        assertWithMessage("the backup against the server that never ends its answer").that(backup(limited))
            .isEqualTo("retry; watermark none; 0 recorded; on the server []")
        assertWithMessage("why the upload ended").that(retryReasons())
            .isEqualTo("[No end of the server's answer within $TRICKLE_LIMIT_MS ms]")
        assertWithMessage("the next backup").that(backup(newTransport()))
            .isEqualTo("success, 1 backed up; watermark D+0; 1 recorded; on the server [0]")
    }

    /**
     * Guard: the limit counts from the last byte the app has sent, not from the connection's or the command's
     * start. The go-ahead, an untagged line and the final reply each come 3 s after the app's last byte or the
     * line before, 9 s in all, and each inside the limit of 4.5 s.
     */
    @Test
    fun answerThatComesInTime_isNotCutOff_thoughTheUploadTakesLongerThanTheLimit() {
        harness.sms.add(D, PHONE, "sms 0")
        server.onAppend(pause(SLOW_MS), GO_AHEAD, pause(SLOW_MS), "* 1 EXISTS", pause(SLOW_MS), "$TAG OK [APPENDUID 1 7] stored")
        val limited = newTransport().also { limitAnswers(it, SLOW_LIMIT_MS) }
        assertWithMessage("the backup against the slow server").that(backup(limited))
            .isEqualTo("success, 1 backed up; watermark D+0; 1 recorded; on the server [0]")
    }

    // ---- Helpers ---------------------------------------------------------------------------------------------

    private fun newTransport() = K9MailTransport(context, MailTransportConfig(server.uri, TlsTrustPolicy.SYSTEM_VALIDATED))

    /** A run of BackupWorker beside the test; it gets [transports] in this order, one each time it asks for one. */
    private fun runOf(type: BackupType, vararg transports: MailTransport,
                      engine: (WorkerEngineFactory) -> WorkerEngineFactory = { it }): TurnRun {
        val waiting = ArrayDeque(transports.toList())
        val factory = object : WorkerFactory() {
            override fun createWorker(appContext: Context, workerClassName: String,
                                      workerParameters: WorkerParameters): ListenableWorker? {
                if (workerClassName != BackupWorker::class.java.name) return null
                val prefs = Preferences(appContext)
                val authPrefs = AuthPreferences(appContext)
                return BackupWorker(appContext, workerParameters, prefs, authPrefs, MailTransportFactory { waiting.removeFirst() },
                    ContactAccessor(), engine(WorkerEngineFactory(appContext, prefs, authPrefs)))
            }
        }
        return TurnRun(type.name) {
            TestListenableWorkerBuilder<BackupWorker>(harness.context)
                .setWorkerFactory(factory)
                .setTags(listOf(BackupWorker::class.java.name, type.name))
                .build()
        }
    }

    /** The token refresh after a refused login succeeds and does nothing. */
    private fun withAnEasyTokenRefresh(real: WorkerEngineFactory): WorkerEngineFactory = Mockito.spy(real).also {
        Mockito.doReturn(Mockito.mock(TokenRefresher::class.java)).`when`(it).createTokenRefresher()
    }

    /** One backup through BackupWorker.doWork on the test's thread, and what it left behind. */
    private fun backup(transport: MailTransport): String {
        val result = harness.backup(transport)
        val end = when (result) {
            is ListenableWorker.Result.Success ->
                "success, ${result.outputData.getInt(BackupWorker.PROGRESS_KEY_BACKED_UP, -1)} backed up"
            ListenableWorker.Result.retry() -> "retry"
            else -> "failure"
        }
        return "$end; ${left()}"
    }

    private fun left(): String {
        val watermark = harness.watermark().let { if (it < 0) "none" else "D+${(it - D) / 1000}" }
        return "watermark $watermark; ${harness.dataTypePreferences.getSmsBackupRecord().size} recorded; " +
            "on the server ${server.stored.map { (it - D) / 1000 }}"
    }

    /** Waits until every connection the server has accepted has ended, for [CLOSE_LIMIT_MS] at most. */
    private fun stillOpen(): String {
        val limit = System.nanoTime() + CLOSE_LIMIT_MS * 1_000_000
        while (server.ended.get() < server.accepted && System.nanoTime() < limit) Thread.sleep(20)
        return "${server.accepted - server.ended.get()} of ${server.accepted} still open"
    }

    private fun awaitThat(what: String, reached: () -> Boolean) {
        val limit = System.nanoTime() + TURN_LIMIT_MS * 1_000_000
        while (!reached() && System.nanoTime() < limit) Thread.sleep(20)
        check(reached()) { "fixture: not within $TURN_LIMIT_MS ms: $what" }
    }

    /** An untagged line every 100 ms, for [TRICKLE_MS] in all. */
    private fun trickle(): Array<String> =
        (1..TRICKLE_MS / 100).flatMap { listOf("* $it EXISTS", pause(100)) }.toTypedArray()

    /** The innermost cause of each "MailException — retrying" line; an I/O error that is not the limit's is named as such. */
    private fun retryReasons(): String = appLines("BackupWorker: MailException — retrying").map { line ->
        val text = generateSequence(line.throwable) { it.cause }.last().message.orEmpty()
        if (text.startsWith("No end of the server's answer")) text else "the connection ended first: $text"
    }.toString()

    private fun endOf(call: () -> Unit): String = try {
        call()
        "returned normally"
    } catch (e: MailException) {
        "MailException: " + generateSequence<Throwable>(e) { it.cause }.last().message
    } catch (e: RuntimeException) {
        e.javaClass.simpleName + ": " + e.message
    }

    /** One call of appendMessages with one message, dated [date], as RefusedAppendTest makes it. */
    private fun upload(transport: K9MailTransport, folder: BackupFolderHandle, date: Long) {
        val result = ConversionResult(DataType.SMS)
        val message = MimeMessage()
        message.setHeader("Message-ID", "<$date@test>")
        message.setHeader("X-smssync-date", date.toString())
        MimeMessageHelper.setBody(message, TextBody("text"))
        result.add(message, emptyMap())
        transport.appendMessages(folder, result)
    }

    /**
     * The port's close() and the store's setAnswerTimeout(int) are called by name, so that this class also
     * compiles on the code before BUG-049 and its tests fail there by what the app does (as TurnBench finds
     * the lock). On that code these two calls do nothing.
     */
    private fun close(transport: MailTransport) {
        MailTransport::class.java.methods.firstOrNull { it.name == "close" }?.invoke(transport)
    }

    private fun limitAnswers(transport: K9MailTransport, ms: Int) {
        val store = transport.storeDelegate
        store.javaClass.methods.firstOrNull { it.name == "setAnswerTimeout" }?.invoke(store, ms)
    }

    private companion object {
        const val D = SmsFixture.D
        const val PHONE = "+15550490001"
        /** AC-1's bound for a run that waits in a read: the grace of 2 s, then the close; the rest is room for a slow machine. */
        const val FREE_LIMIT_MS = 5_000L
        /** How long after the cancel the server confirms the upload: well inside the grace (CANCEL_GRACE_MS, 2 s). */
        const val REPLY_AFTER_MS = 500L
        const val CLOSE_LIMIT_MS = 3_000L
        const val SETTLE_MS = 500L
        const val TRICKLE_LIMIT_MS = 1_500
        const val TRICKLE_MS = 8_000
        const val SLOW_LIMIT_MS = 4_500
        const val SLOW_MS = 3_000L
        const val CLOSED_BY_THE_APP = "MailException: The connection was closed by the app"
    }
}

/** How long [BlockedTestTransport] blocks when nobody closes it: below the bench's limit, so that a test names it. */
internal const val BLOCK_LIMIT_MS = 6_000L

/**
 * BUG-049: a transport whose upload blocks its thread, as a read from a socket does, until the transport is
 * closed; then the upload fails as the real adapter's does. Everything else is a [RecordingTransport]'s.
 * It is also an AutoCloseable, so that close() is an override before and after the port has that operation.
 */
internal class BlockedTestTransport : MailTransport by RecordingTransport(), AutoCloseable {
    private val reached = CountDownLatch(1)
    private val closed = CountDownLatch(1)

    @Volatile
    var endedBy = "nothing yet"
        private set

    override fun appendMessages(folder: BackupFolderHandle?, result: ConversionResult?): Long {
        reached.countDown()
        endedBy = if (closed.await(BLOCK_LIMIT_MS, TimeUnit.MILLISECONDS)) "close()" else "the fixture's own limit"
        throw MailException(IOException("Socket closed"))
    }

    override fun close() = closed.countDown()

    fun awaitUpload() =
        check(reached.await(TURN_LIMIT_MS, TimeUnit.MILLISECONDS)) { "fixture: the upload of the second transport was not reached" }
}

/**
 * BUG-049: a transport whose upload fails at once, as after a mail error, and that remembers which threads have
 * closed it and whether the turn was taken then. Everything else is a [RecordingTransport]'s.
 */
internal class FailingTestTransport : MailTransport by RecordingTransport(), AutoCloseable {
    private val closedOn = CopyOnWriteArrayList<Thread>()
    private val insideTheTurn = CopyOnWriteArrayList<Boolean>()

    override fun appendMessages(folder: BackupFolderHandle?, result: ConversionResult?): Long =
        throw MailException("the second attempt fails")

    override fun close() {
        closedOn.add(Thread.currentThread())
        insideTheTurn.add(turn().isLocked)
    }

    /** "closed n time(s)", on [own], the thread the run was on, or on others by their names, and whether inside the turn. */
    fun closes(own: Thread): String = "closed ${closedOn.size} time(s)" + when {
        closedOn.isEmpty() -> ""
        closedOn.all { it === own } -> ", on the run's own thread"
        else -> ", on ${closedOn.map { it.name }}"
    } + when {
        closedOn.isEmpty() -> ""
        insideTheTurn.all { it } -> ", inside its turn"
        else -> ", after its turn"
    }

    /** The lock itself, by reflection, as TurnBench finds it. */
    private fun turn() =
        Class.forName("com.zegoggles.smssync.service.BackupTurn").getDeclaredField("mutex").apply { isAccessible = true }.get(null) as Mutex
}

/**
 * BUG-049: a transport that hands every call on to [real] and counts the closes of the thread that closes after
 * a cancel. Its close() calls the port's by name, as HungConnectionTest does, and is an override before and
 * after the port has that operation.
 */
internal class CountingTestTransport(private val real: MailTransport) : MailTransport by real, AutoCloseable {
    private val closedOn = CopyOnWriteArrayList<String>()

    override fun close() {
        closedOn.add(Thread.currentThread().name)
        MailTransport::class.java.methods.firstOrNull { it.name == "close" }?.invoke(real)
    }

    /** Waits until the threads that close after a cancel have ended; then: how many of the closes were theirs. */
    fun closesByTheClosingThread(): String {
        Thread.getAllStackTraces().keys.filter { it.name == CLOSING_THREAD }.forEach { it.join(TURN_LIMIT_MS) }
        return "${closedOn.count { it == CLOSING_THREAD }} by the closing thread"
    }

    private companion object {
        const val CLOSING_THREAD = "transport-close"
    }
}
