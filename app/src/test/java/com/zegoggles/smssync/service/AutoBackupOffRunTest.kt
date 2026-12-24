package com.zegoggles.smssync.service

import android.content.Context
import android.util.Log
import androidx.preference.PreferenceManager
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.testing.TestListenableWorkerBuilder
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.contacts.ContactAccessor
import com.zegoggles.smssync.di.MailTransportFactory
import com.zegoggles.smssync.mail.transport.MailException
import com.zegoggles.smssync.preferences.AuthPreferences
import com.zegoggles.smssync.preferences.Preferences
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLog

/**
 * U-083 (CNTR-MODERNIZATION-004 v5, Rule 4b): an INCOMING or REGULAR run that starts while auto backup
 * is off ends at once; every other run, and a run that has already started, is not affected. The worker
 * runs over story U-070's SMS provider double and recording transport, with its type tag and its attempt
 * number always given (the builder's own default attempt is 1).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class AutoBackupOffRunTest {

    private lateinit var context: Context
    private lateinit var harness: LateSmsHarness
    private var transportsCreated = 0

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        context = RuntimeEnvironment.application
        harness = LateSmsHarness(context)
        ShadowLog.clear()
    }

    // ---- AC-8: an automatic run that starts while auto backup is off ------------------------

    @Test
    fun autoBackupOff_startingIncoming_endsAtOnce() = assertSkippedAndNothingLost(BackupType.INCOMING)

    @Test
    fun autoBackupOff_startingRegular_endsAtOnce() = assertSkippedAndNothingLost(BackupType.REGULAR)

    @Test
    fun autoBackupOff_incomingAtHighAttempts_endsAtOnce() = assertSkippedAndNothingLost(BackupType.INCOMING, 4, 10)

    @Test
    fun autoBackupOff_regularAtHighAttempts_endsAtOnce() = assertSkippedAndNothingLost(BackupType.REGULAR, 4, 10)

    // ---- AC-9: the rule holds after a run that was left alone -------------------------------

    @Test
    fun switchedOffDuringFailingIncoming_retries_nextStartEndsAtOnce() = assertRetryThenSkipped(BackupType.INCOMING)

    @Test
    fun switchedOffDuringFailingRegular_retries_nextStartEndsAtOnce() = assertRetryThenSkipped(BackupType.REGULAR)

    /** Guard: the setting is read once, at the start. */
    @Test
    fun switchedOffDuringIncoming_theRunFinishes() = assertRunFinishes(BackupType.INCOMING)

    /** Guard: the setting is read once, at the start. */
    @Test
    fun switchedOffDuringRegular_theRunFinishes() = assertRunFinishes(BackupType.REGULAR)

    // ---- AC-10: only INCOMING and REGULAR are subject to the rule (guards) ------------------

    @Test
    fun autoBackupOff_startingBroadcastBackup_backsUp() = assertBacksUp(BackupType.BROADCAST_INTENT.name, autoBackup = false)

    @Test
    fun autoBackupOff_startingManualBackup_backsUp() = assertBacksUp(BackupType.MANUAL.name, autoBackup = false)

    @Test
    fun autoBackupOff_startingRunWithoutTypeTag_backsUp() = assertBacksUp(null, autoBackup = false)

    @Test
    fun autoBackupOff_startingSkip_setsTheWatermark() = assertSkipSetsTheWatermark(0)

    @Test
    fun autoBackupOn_startingIncoming_backsUp() = assertBacksUp(BackupType.INCOMING.name, autoBackup = true)

    @Test
    fun autoBackupOn_startingRegular_backsUp() = assertBacksUp(BackupType.REGULAR.name, autoBackup = true)

    // ---- The type and the setting decide, never the attempt number (U-081, F-1 and Q-1; guards) ----
    // An automatic run that Android stopped four times or more must still start (INV-3, story U-081).

    @Test
    fun autoBackupOn_incomingAtHighAttempts_backsUp() = assertBacksUpAtAttempts(BackupType.INCOMING, true, 4, 10)

    @Test
    fun autoBackupOn_regularAtHighAttempts_backsUp() = assertBacksUpAtAttempts(BackupType.REGULAR, true, 4, 10)

    @Test
    fun autoBackupOff_manualAtHighAttempts_backsUp() = assertBacksUpAtAttempts(BackupType.MANUAL, false, 4, 10)

    @Test
    fun autoBackupOn_manualAtAnyAttempt_backsUp() = assertBacksUpAtAttempts(BackupType.MANUAL, true, 0, 4, 10)

    @Test
    fun autoBackupOff_broadcastAtHighAttempts_backsUp() = assertBacksUpAtAttempts(BackupType.BROADCAST_INTENT, false, 4, 10)

    @Test
    fun autoBackupOff_skipAtHighAttempts_setsTheWatermark() = assertSkipSetsTheWatermark(4, 10)

    // ---- Helpers ----------------------------------------------------------------------------

    private fun assertSkippedAndNothingLost(type: BackupType, vararg attempts: Int = intArrayOf(0)) {
        setAutoBackup(false)
        val id = addSms(0)

        for (attempt in attempts) assertEndsAtOnce(type, attempt)

        val transport = RecordingTransport()
        run(BackupType.MANUAL.name, 0, transport)
        assertWithMessage("SMS a manual backup uploads afterwards").that(transport.appended.map { it.smsId }).containsExactly(id)
    }

    private fun assertRetryThenSkipped(type: BackupType) {
        setAutoBackup(true)
        addSms(0)
        val failing = RecordingTransport().apply {
            onCheckSettings = {
                setAutoBackup(false)
                throw MailException("u083 checkSettings")
            }
        }

        val first = run(type.name, 0, failing)
        assertWithMessage("Result of the run in progress at the switch").that(first).isEqualTo(ListenableWorker.Result.retry())
        assertWithMessage("checkSettings calls of that run").that(failing.count("checkSettings")).isEqualTo(1)

        assertEndsAtOnce(type, 1)
    }

    private fun assertRunFinishes(type: BackupType) {
        setAutoBackup(true)
        val ids = listOf(addSms(0), addSms(1))
        val transport = RecordingTransport().apply { beforeAppend = { setAutoBackup(false) } }

        val result = run(type.name, 0, transport)

        assertWithMessage("Result").that(result).isInstanceOf(ListenableWorker.Result.Success::class.java)
        assertWithMessage("uploaded SMS").that(transport.appended.map { it.smsId }).containsExactlyElementsIn(ids).inOrder()
    }

    private fun assertBacksUp(type: String?, autoBackup: Boolean) {
        setAutoBackup(autoBackup)
        val id = addSms(0)
        val transport = RecordingTransport()

        val result = run(type, 0, transport)

        assertWithMessage("Result").that(result).isInstanceOf(ListenableWorker.Result.Success::class.java)
        assertWithMessage("uploaded SMS").that(transport.appended.map { it.smsId }).containsExactly(id)
        assertWithMessage("skipped entries").that(skippedLines()).isEmpty()
    }

    /** One new SMS and one run for each attempt number: the run uploads that SMS, whatever its number. */
    private fun assertBacksUpAtAttempts(type: BackupType, autoBackup: Boolean, vararg attempts: Int) {
        setAutoBackup(autoBackup)
        for ((n, attempt) in attempts.withIndex()) {
            val id = addSms(n)
            val transport = RecordingTransport()

            val result = run(type.name, attempt, transport)

            assertWithMessage("Result at attempt $attempt").that(result).isInstanceOf(ListenableWorker.Result.Success::class.java)
            assertWithMessage("uploaded SMS at attempt $attempt").that(transport.appended.map { it.smsId }).containsExactly(id)
        }
        assertWithMessage("skipped entries").that(skippedLines()).isEmpty()
    }

    /** Skip with auto backup off: one new SMS and one run for each attempt number, and the watermark follows. */
    private fun assertSkipSetsTheWatermark(vararg attempts: Int) {
        setAutoBackup(false)
        for ((n, attempt) in attempts.withIndex()) {
            addSms(n)

            val result = run(BackupType.SKIP.name, attempt, RecordingTransport())

            assertWithMessage("Result at attempt $attempt").that(result).isInstanceOf(ListenableWorker.Result.Success::class.java)
            assertWithMessage("SMS watermark at attempt $attempt").that(harness.watermark()).isEqualTo(SmsFixture.D + n * 1000L)
        }
        assertWithMessage("skipped entries").that(skippedLines()).isEmpty()
    }

    /** "Ends at once", as the story's Terms define it. */
    private fun assertEndsAtOnce(type: BackupType, attempt: Int) {
        ShadowLog.clear()
        harness.sms.clearQueries()
        transportsCreated = 0
        val before = storedProgress()
        val transport = RecordingTransport()

        val result = run(type.name, attempt, transport)

        assertWithMessage("Result of a start with auto backup off").that(result).isEqualTo(ListenableWorker.Result.success())
        val lines = ShadowLog.getLogsForTag(BackupWorker.TAG).filter { it.msg?.startsWith("BackupWorker") == true }
        assertWithMessage("entries of the run").that(lines).hasSize(1)
        assertWithMessage("text of the entry").that(lines.single().msg).startsWith(SKIPPED)
        assertWithMessage("level of the entry").that(lines.single().type).isEqualTo(Log.INFO)
        assertWithMessage("provider queries").that(harness.sms.queries).isEmpty()
        assertWithMessage("transports created").that(transportsCreated).isEqualTo(0)
        assertWithMessage("transport calls").that(transport.calls).isEmpty()
        assertWithMessage("watermark, look-back record, marker").that(storedProgress()).isEqualTo(before)
    }

    private fun storedProgress(): List<Any> = listOf(
        harness.watermark(),
        harness.dataTypePreferences.smsBackupRecord,
        harness.dataTypePreferences.hasSmsBackupRecordMarker()
    )

    private fun skippedLines(): List<ShadowLog.LogItem> =
        ShadowLog.getLogsForTag(BackupWorker.TAG).filter { it.msg?.startsWith(SKIPPED) == true }

    private fun setAutoBackup(on: Boolean) {
        PreferenceManager.getDefaultSharedPreferences(context).edit().putBoolean("enable_auto_sync", on).commit()
    }

    /** Adds the SMS number [n], dated D + n seconds, and returns its row id as the transport records it. */
    private fun addSms(n: Int): String =
        harness.sms.add(date = SmsFixture.D + n * 1000L, address = "+1555083000$n", body = "u083 row $n").toString()

    private fun run(type: String?, attempt: Int, transport: RecordingTransport): ListenableWorker.Result {
        val factory = object : WorkerFactory() {
            override fun createWorker(appContext: Context, workerClassName: String,
                                      workerParameters: WorkerParameters): ListenableWorker? {
                if (workerClassName != BackupWorker::class.java.name) return null
                val prefs = Preferences(appContext)
                val authPrefs = AuthPreferences(appContext)
                val transportFactory = MailTransportFactory {
                    transportsCreated++
                    transport
                }
                return BackupWorker(appContext, workerParameters, prefs, authPrefs, transportFactory,
                    ContactAccessor(), WorkerEngineFactory(appContext, prefs, authPrefs))
            }
        }
        val worker = TestListenableWorkerBuilder<BackupWorker>(context)
            .setWorkerFactory(factory)
            .setTags(listOfNotNull(BackupWorker::class.java.name, type))
            .setRunAttemptCount(attempt)
            .build()
        return runBlocking { worker.doWork() }
    }

    private companion object {
        const val SKIPPED = "BackupWorker: skipped, auto backup is off"
    }
}
