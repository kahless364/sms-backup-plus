package com.zegoggles.smssync.service

import android.content.ContentValues
import android.database.Cursor
import android.database.sqlite.SQLiteException
import android.provider.CallLog
import android.util.Log
import androidx.work.ListenableWorker
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.mail.DataType
import com.zegoggles.smssync.preferences.DataTypePreferences
import com.zegoggles.smssync.preferences.Preferences
import com.zegoggles.smssync.service.SmsFixture.D
import com.zegoggles.smssync.service.SmsFixture.HOUR
import com.zegoggles.smssync.service.SmsFixture.SENT
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLog

/**
 * U-085 (BUG-031, item 11 and the leftovers of U-082 and U-084): a read of the phone's SMS that ends
 * early, or fails at a row, is not taken for a complete one. Driven through BackupWorker.doWork, except
 * where a test calls the fetcher to see the rows of one fetch.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class SmsShortReadTest {

    private lateinit var h: LateSmsHarness
    private lateinit var reads: ShortReadTestProvider
    private val preferences: DataTypePreferences get() = h.dataTypePreferences

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        h = LateSmsHarness(RuntimeEnvironment.application)
        reads = ShortReadTestProvider(h.sms)
        registerProvider(h.context, "sms", reads)
    }

    /** The provider of story U-082, for an unreadable cell, a query without an answer or one that throws. */
    private fun useFaults() = SmsProviderFaults(h.sms).also { registerProvider(h.context, "sms", it) }

    /** One backup, which must succeed. */
    private fun backup(): RecordingTransport {
        val transport = RecordingTransport()
        assertWithMessage("end of the backup").that(h.backup(transport)).isInstanceOf(ListenableWorker.Result.Success::class.java)
        return transport
    }

    /** What a backup uploaded, in order, as "TYPE id". */
    private fun uploads(t: RecordingTransport) = t.appended.map {
        Regex("X-smssync-datatype=([A-Z]+)").find(it.canonical)!!.groupValues[1] + " " + it.smsId
    }

    private fun warnings(beginning: String) = workerLogs(Log.WARN).map { it.msg }.filter { it.startsWith(beginning) }

    private fun fetch(): Cursor =
        BackupItemsFetcher(h.context.contentResolver, BackupQueryBuilder(preferences)).getItemsForDataType(DataType.SMS, null, -1)

    /** The ids of the rows of one fetch, in order. */
    private fun fetchedIds(): List<Long> = fetch().use { cursor ->
        generateSequence { if (cursor.moveToNext()) cursor.getLong(cursor.getColumnIndexOrThrow("_id")) else null }.toList()
    }

    private fun assertNothingPrivate(result: ListenableWorker.Result) {
        val reason = result.outputData.getString(BackupWorker.KEY_FAILURE_REASON)
        val logged = ShadowLog.getLogs().filter { it.type >= Log.DEBUG }
            .flatMap { item -> listOf(item.msg) + generateSequence(item.throwable) { it.cause }.map { it.message } }
        (logged + reason).filterNotNull().forEach {
            assertThat(it).doesNotContain(SENDER)
            assertThat(it).doesNotContain(TEXT)
        }
    }

    // ---- AC-1, AC-4: the seeding after an upgrade ----------------------------------------------------

    /**
     * A watermark D without a marker, five SMS below it and one above. [spoil] makes the seed query give
     * two rows of the five it announces; [repair] ends that.
     */
    private fun incompleteSeedAtUpgrade(cause: String, repair: () -> Unit = { reads.clear() }, spoil: () -> Unit) {
        preferences.setMaxSyncedDate(DataType.SMS, D)
        (1..5).forEach { h.sms.add(D - it * HOUR, SENDER, TEXT) }
        val above = h.sms.add(D + MINUTE, "+15550200009", "above the watermark")
        spoil()
        ShadowLog.clear()
        val transport = RecordingTransport()
        val result = h.backup(transport)
        assertWithMessage("end of the backup").that(result).isInstanceOf(ListenableWorker.Result.Success::class.java)
        assertWithMessage("uploads beside the incomplete seeding").that(uploads(transport)).containsExactly("SMS $above")
        assertWithMessage("marker after the incomplete seeding").that(preferences.hasSmsBackupRecordMarker()).isFalse()
        assertWithMessage("warnings").that(warnings("BackupItemsFetcher: this backup does not look back"))
            .containsExactly("BackupItemsFetcher: this backup does not look back, the seed query failed ($cause)")
        assertNothingPrivate(result)

        repair()
        assertWithMessage("transport calls of the run that seeds").that(backup().calls).isEmpty()
        assertWithMessage("marker after the seeding").that(preferences.hasSmsBackupRecordMarker()).isTrue()
    }

    /** AC-1. */
    @Test
    fun shortSeed_upgrade() = incompleteSeedAtUpgrade("ended early") { reads.endEarly(SmsQuery.SEED, EarlyEndTestFault(row = 2)) }

    /** AC-4: the move to a further row throws. */
    @Test
    fun seedReadError_upgrade_move() = incompleteSeedAtUpgrade("SQLiteException") {
        reads.endEarly(SmsQuery.SEED, EarlyEndTestFault(row = 2) { SQLiteException("fixture: $SENDER $TEXT") })
    }

    /** AC-4: a cell cannot be read. */
    @Test
    fun seedReadError_upgrade_cell() {
        val faults = useFaults()
        incompleteSeedAtUpgrade("IllegalStateException", repair = { faults.clear() }) { faults.markCell(SmsQuery.SEED, unreadableText()) }
    }

    private fun unreadableText() = CellFault(2, "body", 1) { IllegalStateException("fixture: $SENDER $TEXT") }

    /** AC-1, guard: rows are counted, not entries. The seed query's last row has no key; the seeding is complete. */
    @Test
    fun seedRowWithoutKey_isNotAShortRead() {
        preferences.setMaxSyncedDate(DataType.SMS, D)
        (1..2).forEach { h.sms.add(D - it * HOUR, SENDER, "on the phone $it") }
        reads.addRowWithoutKey(SmsQuery.SEED)
        assertWithMessage("transport calls").that(backup().calls).isEmpty()
        assertWithMessage("rows of the seed query").that(reads.answers.single { it.first == SmsQuery.SEED }.second.count).isEqualTo(3)
        assertWithMessage("marker after a complete seeding").that(preferences.hasSmsBackupRecordMarker()).isTrue()
        assertThat(preferences.getSmsBackupRecord()).hasSize(2)
    }

    // ---- AC-2, AC-4: Skip ----------------------------------------------------------------------------

    /** What Skip can change for SMS. */
    private fun state(): List<Any> =
        listOf(h.watermark(), preferences.getSmsBackupRecord(), preferences.hasSmsBackupRecordMarker())

    /** Five SMS within six hours, an older watermark without a marker, one recorded SMS; Skip cannot read all of [query]. */
    private fun skipFails(query: String, cause: String, repair: () -> Unit = { reads.clear() }, spoil: () -> Unit) {
        (0..4).forEach { h.sms.add(D - it * HOUR, SENDER, TEXT) }
        preferences.setMaxSyncedDate(DataType.SMS, D - 10 * HOUR)
        preferences.recordRestoredSms(ContentValues().apply { put("date", D - HOUR); put("address", SENDER); put("body", TEXT) })
        val before = state()
        spoil()
        ShadowLog.clear()
        val transport = RecordingTransport()
        val result = h.backup(transport, skip = true)
        assertWithMessage("end of the Skip").that(result).isInstanceOf(ListenableWorker.Result.Failure::class.java)
        assertWithMessage("Skip warnings").that(warnings("BackupItemsFetcher: Skip not done"))
            .containsExactly("BackupItemsFetcher: Skip not done, nothing is changed, the $query failed ($cause)")
        assertWithMessage("watermark, record and marker after Skip").that(state()).isEqualTo(before)
        assertThat(transport.calls).isEmpty()
        assertNothingPrivate(result)

        repair()
        assertThat(h.backup(RecordingTransport(), skip = true)).isInstanceOf(ListenableWorker.Result.Success::class.java)
        assertWithMessage("transport calls of the backup after a complete Skip").that(backup().calls).isEmpty()
    }

    /** AC-2 (a). */
    @Test
    fun shortSeed_skip() = skipFails("seed query", "ended early") { reads.endEarly(SmsQuery.SEED, EarlyEndTestFault(row = 2)) }

    /** AC-2 (b): one row is announced, and the move to it answers false. */
    @Test
    fun shortNewest_skip() = skipFails("newest-date query", "ended early") { reads.endEarly(SmsQuery.NEWEST_DATE, EarlyEndTestFault(row = 0)) }

    /** AC-4: the move to a further row throws. */
    @Test
    fun seedReadError_skip_move() = skipFails("seed query", "SQLiteException") {
        reads.endEarly(SmsQuery.SEED, EarlyEndTestFault(row = 2) { SQLiteException("fixture: $SENDER $TEXT") })
    }

    /** AC-4: a cell cannot be read. */
    @Test
    fun seedReadError_skip_cell() {
        val faults = useFaults()
        skipFails("seed query", "IllegalStateException", repair = { faults.clear() }) { faults.markCell(SmsQuery.SEED, unreadableText()) }
    }

    // ---- AC-3: the look-back's window ------------------------------------------------------------------

    /**
     * Two uploaded SMS (D - 5 h 30 min and D), a late one at D - 5 h, a new one at D + 2 h, an MMS and a
     * call. From pass [pass] on, the window rows end after the first of three.
     */
    private fun shortWindow(pass: Int) {
        h.sms.add(D - 5 * HOUR - 30 * MINUTE, SENDER, "recorded")
        h.sms.add(D, SENDER, "watermark row")
        assertThat(backup().appended).hasSize(2)
        val mms = h.registerMms()
        registerProvider(h.context, "mms", MmsWithAddressAndText(mms, SENDER))
        val calls = h.registerCallLog()
        preferences.setBackupEnabled(true, DataType.CALLLOG)
        val late = h.sms.add(D - 5 * HOUR, SENDER, "late")
        val new = h.sms.add(D + 2 * HOUR, SENDER, "new")
        val waitingMms = mms.add(D / 1000 + 60, null, null, type = SENT)
        val waitingCall = calls.add(D + MINUTE, SENDER, null, type = CallLog.Calls.INCOMING_TYPE)

        reads.clear()
        reads.endEarly(SmsQuery.WINDOW, EarlyEndTestFault(row = 1, pass = pass))
        ShadowLog.clear()
        assertWithMessage("uploads beside the incomplete window").that(uploads(backup()))
            .containsExactly("MMS $waitingMms", "CALLLOG $waitingCall").inOrder()
        assertWithMessage("watermark after the incomplete window").that(h.watermark()).isEqualTo(D)
        assertWithMessage("warnings").that(warnings("BackupItemsFetcher: SMS are left to the next backup"))
            .containsExactly("BackupItemsFetcher: SMS are left to the next backup, the window query failed (ended early)")
        val expected = if (pass == 1) listOf(SmsQuery.WINDOW) else listOf(SmsQuery.WINDOW, SmsQuery.FORWARD)
        assertWithMessage("SMS queries").that(reads.answers.map { it.first }).isEqualTo(expected)
        assertWithMessage("cursors left open").that(reads.answers.filter { !it.second.isClosed }).isEmpty()

        reads.clear()
        assertWithMessage("uploads of the next backup").that(uploads(backup())).containsExactly("SMS $late", "SMS $new").inOrder()
        assertThat(backup().calls).isEmpty()
    }

    @Test
    fun shortWindow_firstPass() = shortWindow(pass = 1)

    @Test
    fun shortWindow_secondPass() = shortWindow(pass = 2)

    /**
     * Guard (hand-over of U-084): a window row that cannot be read in the first pass still fails the whole
     * run (ruling 197, SC-2), and the window cursor is closed. There is no forward cursor yet.
     */
    @Test
    fun windowReadError_firstPass_failsTheFetch_cursorClosed() {
        preferences.setMaxSyncedDate(DataType.SMS, D)
        h.sms.add(D - HOUR, SENDER, "on the phone")
        val faults = useFaults()
        faults.markCell(SmsQuery.WINDOW, CellFault(0, "body", 1) { IllegalStateException("fixture: row not readable") })
        val thrown = assertThrows(IllegalStateException::class.java) { fetch() }
        assertThat(thrown).hasMessageThat().isEqualTo("fixture: row not readable")
        assertWithMessage("window cursor closed").that(faults.lastCursor(SmsQuery.WINDOW).isClosed).isTrue()
    }

    // ---- AC-5: the marker after a failed seeding -------------------------------------------------------

    /** AC-5: the marker is written, and an SMS becomes visible, while the seed query is on its way to no answer. */
    @Test
    fun failedSeed_markerWrittenMeanwhile_looksBack() {
        preferences.setMaxSyncedDate(DataType.SMS, D)
        val hidden = h.sms.add(D - HOUR, SENDER, "hidden")
        h.sms.hide(hidden)
        useFaults().answer(SmsQuery.SEED) {
            Preferences(h.context).dataTypePreferences.seedSmsBackupRecord(emptyList())
            h.sms.release(hidden)
            null
        }
        ShadowLog.clear()
        assertWithMessage("rows of this fetch").that(fetchedIds()).containsExactly(hidden)
        assertThat(warnings("BackupItemsFetcher: this backup does not look back")).isEmpty()
    }

    /**
     * Guard: since U-086 only a Skip can write the marker beside a backup, and its record begins six hours
     * below the date it sets. Here that is D + 4 h, so the record does not hold the SMS at D - 1 h, which
     * the version before U-070 backed up. It must not be taken for a late one.
     */
    @Test
    fun failedSeed_skipMeanwhileSetsALaterDate_olderSmsNotUploaded() {
        preferences.setMaxSyncedDate(DataType.SMS, D)
        h.sms.add(D - HOUR, SENDER, "backed up by the old version")
        h.sms.add(D + 10 * HOUR, SENDER, "skipped")
        val faults = useFaults()
        faults.answer(SmsQuery.SEED) {
            faults.clear()
            BackupItemsFetcher(h.context.contentResolver, BackupQueryBuilder(preferences)).skipSms(preferences)
            null
        }
        assertWithMessage("rows of this fetch").that(fetchedIds()).isEmpty()
        assertWithMessage("the Skip ran").that(h.watermark()).isEqualTo(D + 10 * HOUR)
        assertThat(preferences.hasSmsBackupRecordMarker()).isTrue()
    }

    // ---- Hand-over of U-082 ----------------------------------------------------------------------------

    /** Guard: a missing permission is not a failed read, at any SMS query and at a further row. It ends the run with its own reason. */
    @Test
    fun missingPermission_isNotAFailedRead() {
        h.sms.add(D - HOUR, SENDER, TEXT)
        h.sms.add(D, SENDER, TEXT)
        fun assertRefused(point: String, skip: Boolean) {
            ShadowLog.clear()
            val before = state()
            val result = h.backup(RecordingTransport(), skip = skip)
            assertWithMessage("reason at $point").that(result.outputData.getString(BackupWorker.KEY_FAILURE_REASON)).isEqualTo("missing_permission")
            assertWithMessage("state at $point").that(state()).isEqualTo(before)
            assertWithMessage("warnings at $point").that(warnings("BackupItemsFetcher:")).isEmpty()
        }
        fun queryRefused(query: SmsQuery, point: String, skip: Boolean) {
            useFaults().answer(query) { throw SecurityException("fixture") }
            assertRefused(point, skip)
        }
        queryRefused(SmsQuery.NEWEST_DATE, "Skip's newest-date query", skip = true)
        queryRefused(SmsQuery.SEED, "Skip's seed query", skip = true)
        registerProvider(h.context, "sms", reads)
        reads.endEarly(SmsQuery.SEED, EarlyEndTestFault(row = 1) { SecurityException("fixture") })
        assertRefused("a row of Skip's seed query", skip = true)
        preferences.setMaxSyncedDate(DataType.SMS, D)
        queryRefused(SmsQuery.SEED, "the upgrade's seed query", skip = false)
        preferences.seedSmsBackupRecord(emptyList())
        queryRefused(SmsQuery.WINDOW, "the window query", skip = false)
        queryRefused(SmsQuery.FORWARD, "the forward query", skip = false)
    }

    private companion object {
        const val MINUTE = 60_000L
        const val SENDER = "+15550200001"
        /** The text of a message; it must never reach a log line or a failure reason. */
        const val TEXT = "private text 271828"
    }
}
