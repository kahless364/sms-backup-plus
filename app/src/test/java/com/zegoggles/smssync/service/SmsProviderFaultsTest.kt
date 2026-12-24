package com.zegoggles.smssync.service

import android.content.ContentValues
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import android.provider.CallLog
import android.util.Log
import androidx.work.ListenableWorker
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.mail.DataType
import com.zegoggles.smssync.preferences.DataTypePreferences
import com.zegoggles.smssync.service.SmsFixture.D
import com.zegoggles.smssync.service.SmsFixture.HOUR
import com.zegoggles.smssync.service.SmsFixture.INBOX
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
 * U-082 (BUG-031, items 2, 3 and 9): a failed SMS query is not taken for "no SMS", Skip changes
 * nothing when it cannot read the phone's messages, and the look-back closes what it opens. Driven
 * through BackupWorker.doWork, except the cursor tests (AC-6, AC-7), which call the fetcher.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class SmsProviderFaultsTest {

    private lateinit var h: LateSmsHarness
    private lateinit var faults: SmsProviderFaults
    private val preferences: DataTypePreferences get() = h.dataTypePreferences

    /** The two ways a query fails: no cursor, and an exception whose own text quotes a message. */
    private val noCursor: () -> Cursor? = { null }
    private val exception: () -> Cursor? = { throw SQLiteException("fixture: $SENDER $TEXT") }

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        h = LateSmsHarness(RuntimeEnvironment.application)
        faults = SmsProviderFaults(h.sms)
        registerProvider(h.context, "sms", faults)
    }

    /** One backup, which must succeed. */
    private fun backup(): RecordingTransport {
        val transport = RecordingTransport()
        assertThat(h.backup(transport)).isInstanceOf(ListenableWorker.Result.Success::class.java)
        return transport
    }

    /** What a backup uploaded, in order, as "TYPE id". */
    private fun uploads(t: RecordingTransport) = t.appended.map {
        Regex("X-smssync-datatype=([A-Z]+)").find(it.canonical)!!.groupValues[1] + " " + it.smsId
    }

    private fun values(date: Long, text: String) = ContentValues().apply {
        put("date", date); put("address", SENDER); put("body", text); put("type", INBOX); put("read", 1)
    }

    private fun establishWatermarkAtD() {
        val id = h.sms.add(D, SENDER, "watermark row")
        assertThat(uploads(backup())).containsExactly("SMS $id")
        assertThat(h.watermark()).isEqualTo(D)
        assertThat(preferences.hasSmsBackupRecordMarker()).isTrue()
    }

    // ---- AC-1: the upgrade -----------------------------------------------------------------------

    private fun failedSeedAtUpgrade(failure: () -> Cursor?) {
        preferences.setMaxSyncedDate(DataType.SMS, D)
        h.sms.add(D - 2 * HOUR, SENDER, "old 1")
        h.sms.add(D - HOUR, SENDER, "old 2")
        val above = h.sms.add(D + MINUTE, SENDER, "above the watermark")
        faults.answer(SmsQuery.SEED, failure)
        assertThat(uploads(backup())).containsExactly("SMS $above")
        assertWithMessage("marker after the failed seeding").that(preferences.hasSmsBackupRecordMarker()).isFalse()

        faults.clear()
        assertWithMessage("transport calls of the run that seeds").that(backup().calls).isEmpty()
        assertWithMessage("marker after the seeding").that(preferences.hasSmsBackupRecordMarker()).isTrue()

        val late = h.sms.add(D - 3 * HOUR, SENDER, "visible late")
        assertThat(uploads(backup())).containsExactly("SMS $late")
        assertThat(backup().calls).isEmpty()
    }

    /** AC-1, the query returns null. */
    @Test
    fun failedSeed_upgrade_noCursor() = failedSeedAtUpgrade(noCursor)

    /** AC-1, the query throws. */
    @Test
    fun failedSeed_upgrade_exception() = failedSeedAtUpgrade(exception)

    /** Guard: also in the run without a look-back, a restored SMS above the watermark is not uploaded. */
    @Test
    fun failedSeed_upgrade_restoredSmsAboveTheWatermark_notUploaded() {
        preferences.setMaxSyncedDate(DataType.SMS, D)
        preferences.recordRestoredSms(values(D + MINUTE, "restored"))
        h.sms.add(D + MINUTE, SENDER, "restored")
        val new = h.sms.add(D + 2 * MINUTE, SENDER, "new")
        faults.answer(SmsQuery.SEED, noCursor)
        assertThat(uploads(backup())).containsExactly("SMS $new")
    }

    // ---- AC-2, AC-5: Skip ------------------------------------------------------------------------

    /** Everything Skip can change: the three watermarks, the record and the marker. */
    private fun state(): List<Any> =
        DataType.values().map { preferences.getMaxSyncedDate(it) } +
            preferences.getSmsBackupRecord() + preferences.hasSmsBackupRecordMarker()

    private fun skipWarnings() = workerLogs(Log.WARN).map { it.msg }.filter { it.startsWith("BackupItemsFetcher: Skip not done") }

    /**
     * Skip on a phone with SMS, an MMS and a call newer than the stored watermarks, a record and no
     * marker (so that a written marker shows); [query] fails for the reason [cause] once [arrange] ran.
     */
    private fun skipFails(query: String, cause: String, arrange: () -> Unit) {
        h.sms.add(D - HOUR, SENDER, TEXT)
        h.sms.add(D + HOUR, SENDER, TEXT)
        h.registerMms().add(D / 1000 + 60, null, null, type = SENT)
        h.registerCallLog().add(D + MINUTE, SENDER, null, type = CallLog.Calls.INCOMING_TYPE)
        preferences.setBackupEnabled(true, DataType.CALLLOG)
        preferences.setMaxSyncedDate(DataType.SMS, D)
        preferences.setMaxSyncedDate(DataType.MMS, D / 1000)
        preferences.setMaxSyncedDate(DataType.CALLLOG, D)
        preferences.recordRestoredSms(values(D - HOUR, TEXT))
        val before = state()
        arrange()
        ShadowLog.clear()

        val transport = RecordingTransport()
        val result = h.backup(transport, skip = true)
        assertThat(result).isInstanceOf(ListenableWorker.Result.Failure::class.java)
        assertWithMessage("watermarks, record and marker after Skip").that(state()).isEqualTo(before)
        assertThat(transport.calls).isEmpty()
        assertWithMessage("Skip warnings").that(skipWarnings()).hasSize(1)
        assertThat(skipWarnings().single()).contains("the $query failed ($cause)")

        val reason = (result as ListenableWorker.Result.Failure).outputData.getString(BackupWorker.KEY_FAILURE_REASON)
        val logged = ShadowLog.getLogs().filter { it.type >= Log.DEBUG }
            .flatMap { item -> listOf(item.msg) + generateSequence(item.throwable) { it.cause }.map { it.message } }
        (logged + reason).filterNotNull().forEach {
            assertThat(it).doesNotContain(SENDER)
            assertThat(it).doesNotContain(TEXT)
        }
    }

    /** AC-2, the seed query returns null. */
    @Test
    fun failedSeed_skip_noCursor() = skipFails("seed query", "no cursor") { faults.answer(SmsQuery.SEED, noCursor) }

    /** AC-2, the seed query throws. */
    @Test
    fun failedSeed_skip_exception() = skipFails("seed query", "SQLiteException") { faults.answer(SmsQuery.SEED, exception) }

    /** AC-2, the newest-date query returns null. */
    @Test
    fun failedNewest_skip_noCursor() =
        skipFails("newest-date query", "no cursor") { faults.answer(SmsQuery.NEWEST_DATE, noCursor) }

    /** AC-2, the newest-date query throws. */
    @Test
    fun failedNewest_skip_exception() =
        skipFails("newest-date query", "SQLiteException") { faults.answer(SmsQuery.NEWEST_DATE, exception) }

    /** AC-2, guard: a phone without SMS is not a failure. */
    @Test
    fun emptyPhone_skip() {
        preferences.setMaxSyncedDate(DataType.SMS, D)
        ShadowLog.clear()
        assertThat(h.backup(RecordingTransport(), skip = true)).isInstanceOf(ListenableWorker.Result.Success::class.java)
        assertThat(h.watermark()).isEqualTo(-1L)
        assertThat(preferences.hasSmsBackupRecordMarker()).isTrue()
        assertThat(skipWarnings()).isEmpty()
    }

    /** AC-5: the newest date throws from getLong, as Android's cursor does for a binary value. */
    @Test
    fun binaryNewestDate_skip() = skipFails("newest-date query", "SQLiteException") {
        faults.markCell(SmsQuery.NEWEST_DATE, CellFault(0, "date", 1) { SQLiteException("fixture: $SENDER $TEXT") })
    }

    /**
     * AC-5 with the platform's own cursor: a binary date in an in-memory SQLite database. It is the
     * newest (it sorts above every number) and getLong throws SQLiteException, as [WatchedCursor]
     * does. The database is Robolectric's; no phone and no vendor's SMS provider is involved.
     */
    @Test
    fun realBinaryNewestDate_skip() {
        SQLiteDatabase.create(null).use { db ->
            db.execSQL("CREATE TABLE sms (date INTEGER)")
            db.insertOrThrow("sms", null, ContentValues().apply { put("date", D + 2 * HOUR) })
            db.insertOrThrow("sms", null, ContentValues().apply { put("date", byteArrayOf(1, 2, 3)) })
            fun newest(): Cursor = db.query("sms", arrayOf("date"), null, null, null, null, "date DESC", "1")
            newest().use { row ->
                assertThat(row.moveToFirst()).isTrue()
                assertThat(row.getType(0)).isEqualTo(Cursor.FIELD_TYPE_BLOB)
                assertThrows(SQLiteException::class.java) { row.getLong(0) }
            }
            val handedOver = newest()
            skipFails("newest-date query", "SQLiteException") { faults.answer(SmsQuery.NEWEST_DATE) { handedOver } }
            assertWithMessage("the newest-date cursor is closed").that(handedOver.isClosed).isTrue()
        }
    }

    // ---- AC-3: the window query ------------------------------------------------------------------

    private fun failedWindow(failure: () -> Cursor?) {
        establishWatermarkAtD()
        val mms = h.registerMms()
        registerProvider(h.context, "mms", MmsWithAddressAndText(mms, SENDER))
        val calls = h.registerCallLog()
        preferences.setBackupEnabled(true, DataType.CALLLOG)
        val late = h.sms.add(D - 5 * HOUR, SENDER, "late")
        val new = h.sms.add(D + 2 * HOUR, SENDER, "new")
        val waitingMms = mms.add(D / 1000 + 60, null, null, type = SENT)
        val waitingCall = calls.add(D + MINUTE, SENDER, null, type = CallLog.Calls.INCOMING_TYPE)

        faults.answer(SmsQuery.WINDOW, failure)
        assertThat(uploads(backup())).containsExactly("MMS $waitingMms", "CALLLOG $waitingCall").inOrder()
        assertThat(h.watermark()).isEqualTo(D)

        faults.clear()
        assertThat(uploads(backup())).containsExactly("SMS $late", "SMS $new").inOrder()
        assertThat(backup().calls).isEmpty()
    }

    /** AC-3, the query returns null. */
    @Test
    fun failedWindow_nothingPassedOver_noCursor() = failedWindow(noCursor)

    /** AC-3, the query throws. */
    @Test
    fun failedWindow_nothingPassedOver_exception() = failedWindow(exception)

    // ---- AC-4: overlapping first runs after an upgrade ---------------------------------------------

    /**
     * AC-4: a second backup seeds and writes the marker while the first one is about to query. Since
     * U-086 backups wait for one another, so the second one is run below the turn: this test guards the
     * second look for the marker, which stays in the code.
     */
    @Test
    fun overlappingUpgradeSeeding_lateSmsUploaded() {
        preferences.setMaxSyncedDate(DataType.SMS, D)
        h.sms.add(D - HOUR, SENDER, "visible at the upgrade")
        val hidden = h.sms.add(D - 2 * HOUR, SENDER, "hidden")
        h.sms.hide(hidden)
        val inner = RecordingTransport()
        h.sms.beforeQuery = {
            h.sms.beforeQuery = null
            h.backupBelowTheTurn(inner)
            assertWithMessage("marker after the second backup").that(preferences.hasSmsBackupRecordMarker()).isTrue()
            h.sms.release(hidden)
        }
        val outer = backup()
        assertWithMessage("the second backup ran inside the first").that(h.sms.beforeQuery).isNull()
        assertThat(uploads(inner) + uploads(outer) + uploads(backup())).containsExactly("SMS $hidden")
    }

    // ---- AC-6, AC-7: cursors -----------------------------------------------------------------------

    private fun fetch(max: Int): Cursor =
        BackupItemsFetcher(h.context.contentResolver, BackupQueryBuilder(preferences)).getItemsForDataType(DataType.SMS, null, max)

    /** The body of the first row of [query] cannot be read from read number [atRead] on. */
    private fun lateException(query: SmsQuery, atRead: Int) {
        establishWatermarkAtD()
        h.sms.add(D + MINUTE, SENDER, "new")
        // An entry above the watermark, so that the forward rows are looked up in the record.
        preferences.recordRestoredSms(values(D + 2 * MINUTE, "restored"))
        faults.markCell(query, CellFault(0, "body", atRead) { IllegalStateException("fixture: row not readable") })
        val thrown = assertThrows(IllegalStateException::class.java) { fetch(-1) }
        assertThat(thrown).hasMessageThat().isEqualTo("fixture: row not readable")
        assertWithMessage("window cursor closed").that(faults.lastCursor(SmsQuery.WINDOW).isClosed).isTrue()
        assertWithMessage("forward cursor closed").that(faults.lastCursor(SmsQuery.FORWARD).isClosed).isTrue()
    }

    /** AC-6 (a): the second pass over the window rows throws. */
    @Test
    fun lateException_window() = lateException(SmsQuery.WINDOW, atRead = 2)

    /** AC-6 (b): the pass over the forward rows throws. */
    @Test
    fun lateException_forward() = lateException(SmsQuery.FORWARD, atRead = 1)

    private fun forwardRowsNotRead(withLateSms: Boolean) {
        establishWatermarkAtD()
        val expected = mutableListOf<Long>()
        if (withLateSms) expected += h.sms.add(D - HOUR, SENDER, "late")
        var moves = 0
        fun rows(max: Int): List<Long> = fetch(max).use { cursor ->
            moves = faults.lastCursor(SmsQuery.FORWARD).moves
            generateSequence { if (cursor.moveToNext()) cursor.getLong(cursor.getColumnIndexOrThrow("_id")) else null }.toList()
        }
        (1..10).forEach { expected += h.sms.add(D + it * MINUTE, SENDER, "new $it") }
        assertThat(rows(-1)).isEqualTo(expected)
        val movesFor10 = moves
        (11..100).forEach { expected += h.sms.add(D + it * MINUTE, SENDER, "new $it") }
        assertThat(rows(5)).isEqualTo(expected.take(5))
        assertThat(rows(-1)).isEqualTo(expected)
        assertWithMessage("moves of the forward cursor for 100 rows, compared with 10").that(moves).isEqualTo(movesFor10)
    }

    /** AC-7: nothing is late. */
    @Test
    fun forwardRowsNotRead_nothingLate() = forwardRowsNotRead(withLateSms = false)

    /** AC-7: one late SMS. */
    @Test
    fun forwardRowsNotRead_oneLateSms() = forwardRowsNotRead(withLateSms = true)

    private companion object {
        const val MINUTE = 60_000L
        const val SENDER = "+15550200001"
        /** The text of a message; it must never reach a log line or a failure reason. */
        const val TEXT = "private text 314159"
    }
}
