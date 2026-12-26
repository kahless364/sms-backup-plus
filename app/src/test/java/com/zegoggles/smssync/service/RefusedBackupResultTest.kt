package com.zegoggles.smssync.service

import android.content.Context
import android.provider.CallLog
import androidx.preference.PreferenceManager
import androidx.work.Data
import androidx.work.ListenableWorker
import androidx.work.ProgressUpdater
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.testing.TestListenableWorkerBuilder
import androidx.work.testing.TestProgressUpdater
import com.google.common.truth.Truth.assertWithMessage
import com.google.common.util.concurrent.ListenableFuture
import com.zegoggles.smssync.auth.TokenRefresher
import com.zegoggles.smssync.contacts.ContactAccessor
import com.zegoggles.smssync.di.MailTransportFactory
import com.zegoggles.smssync.mail.ConversionResult
import com.zegoggles.smssync.mail.DataType
import com.zegoggles.smssync.mail.transport.BackupFolderHandle
import com.zegoggles.smssync.mail.transport.MailException
import com.zegoggles.smssync.mail.transport.MailTransport
import com.zegoggles.smssync.mail.transport.MessageRefusedException
import com.zegoggles.smssync.mail.transport.XOAuth2FailedException
import com.zegoggles.smssync.preferences.AuthPreferences
import com.zegoggles.smssync.preferences.DataTypePreferences
import com.zegoggles.smssync.preferences.Preferences
import com.zegoggles.smssync.service.exception.RequiresLoginException
import java.io.IOException
import java.util.UUID
import java.util.concurrent.CopyOnWriteArrayList
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLog

/**
 * U-088: what the worker decides when the mail server refuses a message: how the attempt ends for each type of
 * backup, what it marks and when a mark goes, what its failure carries, and what it knows of itself at its end.
 * The worker is the real BackupWorker, run as WorkManager would start it; the transport is a double that
 * refuses by kind ([RefusingTestTransport]). The real mail library is in RefusedKindsTest.
 *
 * Every attempt runs on the test's thread inside the limit of [RefusedTestAttempt]; none can hang.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class RefusedBackupResultTest {

    private lateinit var context: Context
    private lateinit var harness: LateSmsHarness
    private lateinit var marks: DataTypePreferences
    private lateinit var mms: ProviderDouble
    private lateinit var calls: ProviderDouble

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        context = RuntimeEnvironment.application
        harness = LateSmsHarness(context)
        marks = harness.dataTypePreferences
        // Rule 4b: a REGULAR or INCOMING run ends at once while auto backup is off, and off is the default.
        PreferenceManager.getDefaultSharedPreferences(context).edit().putBoolean("enable_auto_sync", true).commit()
        mms = harness.registerMms()
        registerProvider(context, "mms", MmsWithAddressAndText(mms, PHONE))
        calls = harness.registerCallLog()
        marks.setBackupEnabled(true, DataType.CALLLOG)
        ShadowLog.clear()
    }

    // ---- AC-4: how a refused attempt ends ---------------------------------------------------------------------

    /** AC-4 (a), PO-X: a manual backup ends at once, at any attempt, whether the refusal is new or known. */
    @Test
    fun manualRefusal_failsAtOnce_whateverTheAttempt_newOrKnown() {
        harness.sms.add(D, PHONE, "sms 0")
        for (attempt in listOf(0, 2, 5)) {
            forget()
            assertWithMessage("end of a refused MANUAL backup at attempt $attempt, the refusal new")
                .that(refused(BackupType.MANUAL, attempt, DataType.SMS).run()).isEqualTo(REFUSED)
            assertWithMessage("end of a refused MANUAL backup at attempt $attempt, the refusal known")
                .that(refused(BackupType.MANUAL, attempt, DataType.SMS).run()).isEqualTo(REFUSED)
        }
    }

    /** AC-4 (b): a quiet backup with a new refusal asks for a retry at attempts 0 to 3. A backup that another app started is a quiet one (WA-3). */
    @Test
    fun quietNewRefusal_retriesAtAttempts0To3() {
        harness.sms.add(D, PHONE, "sms 0")
        for (type in QUIET) for (attempt in 0..3) {
            forget()
            assertWithMessage("end of a refused $type backup at attempt $attempt, the refusal new")
                .that(refused(type, attempt, DataType.SMS).run()).isEqualTo("retry")
        }
    }

    /** AC-4 (b2): at the cap the failure carries the refusal, not the cap. */
    @Test
    fun quietNewRefusal_givesUpAtTheCap_withTheRefusalsData() {
        harness.sms.add(D, PHONE, "sms 0")
        for (attempt in listOf(4, 64)) {
            forget()
            assertWithMessage("end of a refused REGULAR backup at attempt $attempt")
                .that(refused(BackupType.REGULAR, attempt, DataType.SMS).run()).isEqualTo(REFUSED)
        }
    }

    /** AC-4 (c), WA-4: a refusal that was known when the backup began gets no quick retries. */
    @Test
    fun quietKnownRefusal_firstAttempt_failsWithoutRetries() {
        harness.sms.add(D, PHONE, "sms 0")
        for (type in QUIET) {
            forget()
            marks.markRefused(DataType.SMS)
            assertWithMessage("end of the first attempt of a $type backup whose refusal was known")
                .that(refused(type, 0, DataType.SMS).run()).isEqualTo(REFUSED)
            assertWithMessage("end of the second attempt of a $type backup whose refusal was known")
                .that(refused(type, 1, DataType.SMS).run()).isEqualTo("retry")
        }
    }

    /** AC-4 (b): a mark of one kind does not take the retries from a new refusal of another kind. */
    @Test
    fun knownRefusalOfOneKind_doesNotStopTheRetriesOfANewOne() {
        harness.sms.add(D, PHONE, "sms 0")
        mms.add(D / 1000 + 120, null, null, type = SmsFixture.SENT)
        marks.markRefused(DataType.MMS)
        val attempt = refused(BackupType.REGULAR, 0, DataType.SMS, DataType.MMS)
        assertWithMessage("end of a REGULAR backup with a known refusal (MMS) and a new one (SMS)").that(attempt.run()).isEqualTo("retry")
    }

    // ---- AC-4 (d), (g): the marks -----------------------------------------------------------------------------

    /** A refusal marks its kind, in a manual backup too; the backup that goes through the kind removes the mark. */
    @Test
    fun refusal_writesAMark_alsoInAManualBackup_andAKindGoneThroughLosesIt() {
        harness.sms.add(D, PHONE, "sms 0")
        refused(BackupType.MANUAL, 0, DataType.SMS).run()
        assertWithMessage("marks after a refused MANUAL backup").that(marked()).isEqualTo("[SMS]")
        val next = RefusedTestAttempt(harness, BackupType.MANUAL, 0, RefusingTestTransport())
        assertWithMessage("end of the next backup, which the server takes").that(next.run()).isEqualTo("success")
        assertWithMessage("marks after the backup the server took").that(marked()).isEqualTo("[]")
    }

    /** "Gone through" also holds for a kind whose query returned no row, and when nothing at all is backed up. */
    @Test
    fun kindWithoutRows_isGoneThrough_andLosesItsMark_alsoWhenNothingIsBackedUp() {
        DataType.values().forEach { marks.markRefused(it) }
        assertWithMessage("end of a backup with nothing to back up").that(accepting(BackupType.MANUAL).run()).isEqualTo("success")
        assertWithMessage("marks after a backup with nothing to back up").that(marked()).isEqualTo("[]")
        marks.markRefused(DataType.MMS)
        harness.sms.add(D, PHONE, "sms 0")
        assertWithMessage("end of a backup of one SMS").that(accepting(BackupType.MANUAL).run()).isEqualTo("success")
        assertWithMessage("marks after a backup that found no MMS").that(marked()).isEqualTo("[]")
    }

    /** The same in the second pass after a renewed login: here the SMS is gone from the phone when that pass looks for it. */
    @Test
    fun secondPassThatFindsNothing_goesThroughItsKinds_andRemovesTheirMarks() {
        harness.sms.add(D, PHONE, "sms 0")
        marks.markRefused(DataType.SMS)
        val first = RecordingTransport().apply {
            onCheckSettings = {
                harness.sms.rows.clear()
                throw XOAuth2FailedException(400, null)
            }
        }
        val attempt = RefusedTestAttempt(harness, BackupType.MANUAL, 0, first, RefusingTestTransport(), engine = ::withAnEasyTokenRefresh)
        assertWithMessage("end of a backup whose second pass found nothing to upload").that(attempt.run()).isEqualTo("success")
        assertWithMessage("marks after a second pass that found nothing to upload").that(marked()).isEqualTo("[]")
    }

    /** A kind that was not queried, because the limit per backup was used up before it, keeps its mark. */
    @Test
    fun kindTheLimitLeftOut_keepsItsMark() {
        harness.sms.add(D, PHONE, "sms 0")
        mms.add(D / 1000 + 120, null, null, type = SmsFixture.SENT)
        harness.setMaxItemsPerSync(1)
        marks.markRefused(DataType.MMS)
        val attempt = accepting(BackupType.MANUAL)
        assertWithMessage("end of a backup whose limit the SMS used up").that(attempt.run()).isEqualTo("success")
        assertWithMessage("kinds offered by that backup").that(attempt.transport.offered.toString()).isEqualTo("[SMS]")
        assertWithMessage("marks after a backup that did not query the MMS").that(marked()).isEqualTo("[MMS]")
    }

    /** Reset and the removal of the account (both call clearLastSyncData) forget the marks. */
    @Test
    fun resetAndAccountRemoval_forgetTheMarks() {
        DataType.values().forEach { marks.markRefused(it) }
        marks.clearLastSyncData()
        assertWithMessage("marks after clearLastSyncData()").that(marked()).isEqualTo("[]")
    }

    /** AC-4 (g): a mark never keeps a kind out of a run. */
    @Test
    fun noMarkKeepsAKindOutOfARun() {
        harness.sms.add(D, PHONE, "sms 0")
        mms.add(D / 1000 + 120, null, null, type = SmsFixture.SENT)
        calls.add(D + 300_000, PHONE, null, type = CallLog.Calls.INCOMING_TYPE)
        DataType.values().forEach { marks.markRefused(it) }
        val attempt = accepting(BackupType.REGULAR)
        assertWithMessage("end of a backup whose kinds were all marked").that(attempt.run()).isEqualTo("success")
        assertWithMessage("kinds offered by a backup whose kinds were all marked").that(attempt.transport.offered.toString())
            .isEqualTo("[SMS, MMS, CALLLOG]")
    }

    // ---- AC-3, AC-4 (f), (h): a refusal and something else ----------------------------------------------------

    /** AC-4 (f): a refusal in the second pass, after a renewed login, ends as one in the first. */
    @Test
    fun refusalInTheSecondPass_endsAsInTheFirst() {
        harness.sms.add(D, PHONE, "sms 0")
        for ((type, end) in listOf(BackupType.REGULAR to "retry", BackupType.MANUAL to REFUSED)) {
            forget()
            val first = RecordingTransport().apply { onCheckSettings = { throw XOAuth2FailedException(400, null) } }
            val second = RefusingTestTransport().apply { refuse[DataType.SMS] = "Mailbox is full" }
            val attempt = RefusedTestAttempt(harness, type, 0, first, second, engine = ::withAnEasyTokenRefresh)
            assertWithMessage("end of a $type backup refused in its second pass").that(attempt.run()).isEqualTo(end)
            assertWithMessage("closes of the second transport of the $type backup").that(second.closes).isEqualTo(1)
        }
    }

    /** AC-3, row 6: a refused login after a refusal decides the result. */
    @Test
    fun refusalThenALoginError_isAuthFailed() {
        harness.sms.add(D, PHONE, "sms 0")
        mms.add(D / 1000 + 120, null, null, type = SmsFixture.SENT)
        calls.add(D + 300_000, PHONE, null, type = CallLog.Calls.INCOMING_TYPE)
        val attempt = refused(BackupType.MANUAL, 0, DataType.SMS)
        attempt.transport.onUpload = { if (it == DataType.MMS) throw RequiresLoginException() }
        assertWithMessage("kinds offered when a login is refused after a refusal").that(attempt.run() + " " + attempt.transport.offered)
            .isEqualTo("failure(auth_failed) [SMS, MMS]")
    }

    /** AC-3, row 7: a run that is cancelled after a refusal ends as a cancellation, with no result. The MMS is its last row. */
    @Test
    fun refusalThenACancelDuringTheNextKind_endsAsACancellation() {
        harness.sms.add(D, PHONE, "sms 0")
        mms.add(D / 1000 + 120, null, null, type = SmsFixture.SENT)
        val attempt = refused(BackupType.MANUAL, 0, DataType.SMS)
        attempt.transport.onUpload = { if (it == DataType.MMS) attempt.cancel() }
        assertWithMessage("end of a backup that was cancelled during its MMS, after a refused SMS").that(attempt.run()).isEqualTo("cancelled")
        assertWithMessage("uploads the cancelled backup had recorded").that(attempt.transport.recording.appended.size).isEqualTo(1)
        assertWithMessage("marks the cancelled backup left").that(marked()).isEqualTo("[SMS]")
    }

    /** Ruling 221 (2): a refusal that arrives when the run is already cancelled is part of the cancellation and is not noted. */
    @Test
    fun refusalThatArrivesInACancelledRun_isNotNoted() {
        harness.sms.add(D, PHONE, "sms 0")
        val transport = RefusingTestTransport()
        val attempt = RefusedTestAttempt(harness, BackupType.MANUAL, 0, transport)
        transport.onUpload = {
            attempt.cancel()
            throw MessageRefusedException("Mailbox is full", null)
        }
        assertWithMessage("end of a backup whose refusal arrived after its cancel").that(attempt.run()).isEqualTo("cancelled")
        assertWithMessage("marks after a refusal in a cancelled run").that(marked()).isEqualTo("[]")
    }

    /** AC-4 (h), guard: a manual backup that meets a connection error retries as before, and gives up at the cap. */
    @Test
    fun manualConnectionError_retriesAsBefore() {
        harness.sms.add(D, PHONE, "sms 0")
        for ((attempt, end) in listOf(0 to "retry", 3 to "retry", 4 to "failure(backoff_cap_exceeded)")) {
            val failing = accepting(BackupType.MANUAL, attempt)
            failing.transport.onUpload = { throw MailException(IOException("Connection reset")) }
            assertWithMessage("end of a MANUAL backup with a connection error at attempt $attempt").that(failing.run()).isEqualTo(end)
        }
    }

    /** AC-4 (h), ruling 196, WA-5: after a refusal in the same attempt the connection error still decides. */
    @Test
    fun manualConnectionErrorAfterARefusal_retriesAsBefore() {
        harness.sms.add(D, PHONE, "sms 0")
        mms.add(D / 1000 + 120, null, null, type = SmsFixture.SENT)
        calls.add(D + 300_000, PHONE, null, type = CallLog.Calls.INCOMING_TYPE)
        for ((attempt, end) in listOf(0 to "retry", 4 to "failure(backoff_cap_exceeded)")) {
            val failing = refused(BackupType.MANUAL, attempt, DataType.SMS)
            failing.transport.onUpload = { if (it == DataType.MMS) throw MailException(IOException("Connection reset")) }
            assertWithMessage("a MANUAL backup with a refused SMS and then a connection error, at attempt $attempt")
                .that(failing.run() + " " + failing.transport.offered).isEqualTo("$end [SMS, MMS]")
        }
    }

    // ---- AC-6: what the failure carries -----------------------------------------------------------------------

    @Test
    fun failureData_holdsTheReason_theKindsInOrder_andTheFirstText() {
        harness.sms.add(D, PHONE, "sms 0")
        mms.add(D / 1000 + 120, null, null, type = SmsFixture.SENT)
        calls.add(D + 300_000, PHONE, null, type = CallLog.Calls.INCOMING_TYPE)

        val two = RefusedTestAttempt(harness, BackupType.MANUAL, 0, RefusingTestTransport().apply {
            refuse[DataType.CALLLOG] = "Calls are closed"
            refuse[DataType.SMS] = "Mailbox is full"
        }).also { it.run() }
        assertWithMessage("data of a failure with a refused SMS and a refused call").that(two.data())
            .isEqualTo("failure_reason=message_refused; refused_kinds=SMS,CALLLOG; refused_text=Mailbox is full")

        forget()
        val firstWithout = RefusedTestAttempt(harness, BackupType.MANUAL, 0, RefusingTestTransport().apply {
            refuse[DataType.SMS] = null
            refuse[DataType.MMS] = "Too large"
        }).also { it.run() }
        assertWithMessage("data of a failure whose first refused kind has no text").that(firstWithout.data())
            .isEqualTo("failure_reason=message_refused; refused_kinds=SMS,MMS")

        forget()
        val longest = RefusedTestAttempt(harness, BackupType.MANUAL, 0, RefusingTestTransport().apply {
            DataType.values().forEach { refuse[it] = "\u20ac".repeat(200) }
        }).also { it.run() }
        assertWithMessage("kinds of a failure with three refused kinds").that(longest.data().substringBefore("; refused_text"))
            .isEqualTo("failure_reason=message_refused; refused_kinds=SMS,MMS,CALLLOG")
        val bytes = (longest.result as ListenableWorker.Result.Failure).outputData.toByteArray().size
        assertWithMessage("bytes of a failure with three kinds and a text of 200 characters of three bytes each").that(bytes).isLessThan(1000)
    }

    // ---- AC-2: the calendar -----------------------------------------------------------------------------------

    /** A refused call has no calendar entry; a stored one has. */
    @Test
    fun refusedCall_hasNoCalendarEntry_andAStoredOneHas() {
        calls.add(D + 300_000, PHONE, null, type = CallLog.Calls.INCOMING_TYPE)
        val calendar = Mockito.mock(CalendarSyncer::class.java)
        val withCalendar = { real: WorkerEngineFactory ->
            Mockito.spy(real).also { Mockito.doReturn(calendar).`when`(it).createCalendarSyncerIfEnabled(anyLookup()) }
        }
        RefusedTestAttempt(harness, BackupType.MANUAL, 0, RefusingTestTransport().apply { refuse[DataType.CALLLOG] = null },
            engine = withCalendar).run()
        assertWithMessage("calendar entries of a refused call").that(Mockito.mockingDetails(calendar).invocations.size).isEqualTo(0)
        RefusedTestAttempt(harness, BackupType.MANUAL, 0, RefusingTestTransport(), engine = withCalendar).run()
        assertWithMessage("calendar entries of a stored call").that(Mockito.mockingDetails(calendar).invocations.size).isEqualTo(1)
    }

    // ---- IC-5: what the attempt knows of itself ---------------------------------------------------------------

    @Test
    fun attemptOutcome_isKnownAfterASuccess_ARetry_AndAFailure() {
        harness.sms.add(D, PHONE, "sms 0")
        mms.add(D / 1000 + 120, null, null, type = SmsFixture.SENT)

        val refusedQuiet = refused(BackupType.REGULAR, 0, DataType.SMS).also { it.run() }
        assertWithMessage("outcome of a REGULAR attempt that asked for a retry after a refusal").that(refusedQuiet.outcome())
            .isEqualTo("backup=true successful=false refused=[SMS] through=[MMS, CALLLOG] otherFailure=false")

        forget()
        val refusedManual = refused(BackupType.MANUAL, 0, DataType.MMS).also { it.run() }
        assertWithMessage("outcome of a MANUAL attempt that failed on a refusal").that(refusedManual.outcome())
            .isEqualTo("backup=true successful=false refused=[MMS] through=[SMS, CALLLOG] otherFailure=false")

        val lost = accepting(BackupType.REGULAR)
        lost.transport.onUpload = { throw MailException(IOException("Connection reset")) }
        lost.run()
        assertWithMessage("outcome of an attempt that asked for a retry after a connection error").that(lost.outcome())
            .isEqualTo("backup=true successful=false refused=[] through=[] otherFailure=true")

        val broken = accepting(BackupType.REGULAR)
        broken.transport.onUpload = { throw IllegalStateException("unchecked") }
        assertWithMessage("end of an attempt with an unchecked exception").that(broken.run()).isEqualTo("failure(unchecked)")
        assertWithMessage("outcome of an attempt that failed on an unchecked exception").that(broken.outcome())
            .isEqualTo("backup=true successful=false refused=[] through=[] otherFailure=true")

        harness.sms.add(D + 1000, PHONE, "sms 1")
        harness.setMaxItemsPerSync(1)
        val limited = accepting(BackupType.REGULAR).also { it.run() }
        assertWithMessage("outcome of a successful attempt whose limit left two kinds unqueried").that(limited.outcome())
            .isEqualTo("backup=true successful=true refused=[] through=[SMS] otherFailure=false")

        harness.setMaxItemsPerSync(-1)
        val complete = accepting(BackupType.REGULAR).also { it.run() }
        assertWithMessage("outcome of a successful attempt").that(complete.outcome())
            .isEqualTo("backup=true successful=true refused=[] through=[SMS, MMS, CALLLOG] otherFailure=false")

        val skip = RefusedTestAttempt(harness, BackupType.SKIP, 0, RefusingTestTransport()).also { it.run() }
        assertWithMessage("outcome of a Skip").that(skip.outcome().substringBefore(" successful")).isEqualTo("backup=false")

        PreferenceManager.getDefaultSharedPreferences(context).edit().putBoolean("enable_auto_sync", false).commit()
        val off = accepting(BackupType.REGULAR)
        assertWithMessage("end of a REGULAR attempt while auto backup is off").that(off.run()).isEqualTo("success")
        assertWithMessage("outcome of a REGULAR attempt while auto backup is off").that(off.outcome().substringBefore(" refused"))
            .isEqualTo("backup=false successful=false")
    }

    // ---- Helpers ----------------------------------------------------------------------------------------------

    /** An attempt whose transport refuses every upload of [kinds] with the words "Mailbox is full". */
    private fun refused(type: BackupType, attempt: Int, vararg kinds: DataType) =
        RefusedTestAttempt(harness, type, attempt, RefusingTestTransport().apply { kinds.forEach { refuse[it] = "Mailbox is full" } })

    private fun accepting(type: BackupType, attempt: Int = 0) = RefusedTestAttempt(harness, type, attempt, RefusingTestTransport())

    private fun marked() = marks.refused.toString()

    /** Back to a phone on which nothing was refused and no SMS was backed up, so that each case uploads the same SMS. */
    private fun forget() = marks.clearRefused(DataType.values().toSet()).also { marks.clearLastSyncData() }

    private fun anyLookup() = Mockito.any(com.zegoggles.smssync.mail.PersonLookup::class.java) ?: harnessLookup

    private val harnessLookup by lazy { WorkerEngineFactory(context, Preferences(context), AuthPreferences(context)).createPersonLookup() }

    private companion object {
        const val D = SmsFixture.D
        const val PHONE = "+15550880001"
        const val REFUSED = "failure(message_refused)"
        val QUIET = listOf(BackupType.REGULAR, BackupType.INCOMING, BackupType.BROADCAST_INTENT)
    }
}

/** U-088: the token refresh after a refused login succeeds and does nothing (as in HungConnectionTest). */
internal fun withAnEasyTokenRefresh(real: WorkerEngineFactory): WorkerEngineFactory = Mockito.spy(real).also {
    Mockito.doReturn(Mockito.mock(TokenRefresher::class.java)).`when`(it).createTokenRefresher()
}

/**
 * U-088: a transport double that refuses by kind, as the real adapter does since this story: an upload of a kind
 * in [refuse] throws a MessageRefusedException with that kind's text (null: the server gave none). Everything
 * else is [recording]'s. It passes close() on (CNTR-MODERNIZATION-007, Rule 7) and counts the calls.
 */
internal class RefusingTestTransport(val recording: RecordingTransport = RecordingTransport()) : MailTransport by recording {
    val refuse = mutableMapOf<DataType, String?>()
    /** Called in every upload of a kind that is not refused, before the upload is recorded; it may throw. */
    var onUpload: ((DataType) -> Unit)? = null
    /** The kind of every upload that was begun, in order. */
    val offered = mutableListOf<DataType>()
    var closes = 0
        private set
    private var opened: DataType? = null

    override fun openFolder(type: DataType?, prefs: DataTypePreferences?): BackupFolderHandle {
        opened = type
        return recording.openFolder(type, prefs)
    }

    override fun appendMessages(folder: BackupFolderHandle?, result: ConversionResult?): Long {
        val type = checkNotNull(opened) { "fixture: an upload without an open folder" }
        offered.add(type)
        if (type in refuse) throw MessageRefusedException(refuse[type], null)
        onUpload?.invoke(type)
        return recording.appendMessages(folder, result)
    }

    override fun close() {
        closes++
        recording.close()
    }
}

/**
 * U-088: one attempt of BackupWorker as WorkManager would start it (its type as a tag, its attempt count), on the
 * caller's thread. It gets [transports] in this order, one each time it asks for one. The attempt ends within
 * six times TURN_LIMIT_MS or fails the test by name. What the worker publishes is handed on to the test library's
 * updater, as TurnBackup does, so a publication returns at once.
 */
internal class RefusedTestAttempt(
    private val harness: LateSmsHarness,
    private val type: BackupType,
    private val attempt: Int,
    vararg transports: MailTransport,
    private val engine: (WorkerEngineFactory) -> WorkerEngineFactory = { it }
) {
    private val waiting = ArrayDeque(transports.toList())
    private val run = RetryCapRun()

    /** Each count the attempt has published with an upload, in order: "<backed up> of <to sync> <kind>". */
    val progress: MutableList<String> = CopyOnWriteArrayList()

    /** The first transport, when it is a refusing one. */
    val transport: RefusingTestTransport = transports.filterIsInstance<RefusingTestTransport>().firstOrNull() ?: RefusingTestTransport()

    val worker: BackupWorker by lazy(LazyThreadSafetyMode.NONE) {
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
        TestListenableWorkerBuilder<BackupWorker>(harness.context)
            .setWorkerFactory(factory)
            .setTags(listOf(BackupWorker::class.java.name, type.name))
            .setRunAttemptCount(attempt)
            .setProgressUpdater(object : ProgressUpdater {
                override fun updateProgress(context: Context, id: UUID, data: Data): ListenableFuture<Void> {
                    if (data.getString(BackupWorker.PROGRESS_KEY_STATE) == BackupWorker.STATE_BACKUP) {
                        progress.add("${data.getInt(BackupWorker.PROGRESS_KEY_BACKED_UP, -1)} of " +
                            "${data.getInt(BackupWorker.PROGRESS_KEY_ITEMS_TO_SYNC, -1)} ${data.getString(BackupWorker.PROGRESS_KEY_DATA_TYPE)}")
                    }
                    return TestProgressUpdater().updateProgress(context, id, data)
                }
            })
            .build()
    }

    val result: ListenableWorker.Result? get() = run.result

    /** Cancels the attempt's job; for a transport's callback, which runs inside the attempt. */
    fun cancel() = run.job.cancel()

    /** Runs the attempt to its end: "success", "retry", "failure(<reason>)", "cancelled" or "threw <class>". */
    fun run(): String {
        runBlocking {
            withTimeoutOrNull(6 * TURN_LIMIT_MS) { runToEnd(run, worker) }
                ?: throw AssertionError("the $type attempt has not ended within ${6 * TURN_LIMIT_MS} ms")
        }
        return run.end
    }

    /** The failure's data, its keys in the worker's order of writing them: "failure_reason=…; refused_kinds=…; refused_text=…". */
    fun data(): String {
        val data = (run.result as? ListenableWorker.Result.Failure)?.outputData ?: return "no failure: ${run.end}"
        val known = listOf(BackupWorker.KEY_FAILURE_REASON, BackupWorker.KEY_REFUSED_KINDS, BackupWorker.KEY_REFUSED_TEXT)
        return (known.filter { data.keyValueMap.containsKey(it) } + (data.keyValueMap.keys - known.toSet()).sorted())
            .joinToString("; ") { "$it=${data.keyValueMap[it]}" }
    }

    /** IC-5: what the worker knows of the attempt at its end. */
    fun outcome(): String = worker.attempt.let {
        "backup=${it.didBackup} successful=${it.successful} refused=${it.refused.keys} through=${it.goneThrough} otherFailure=${it.failedOtherwise}"
    }
}
