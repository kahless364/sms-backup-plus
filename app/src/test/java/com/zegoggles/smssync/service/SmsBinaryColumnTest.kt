package com.zegoggles.smssync.service

import android.content.ContentValues
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import android.provider.CallLog
import androidx.preference.PreferenceManager
import androidx.work.ListenableWorker
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.mail.DataType
import com.zegoggles.smssync.preferences.SmsBackupWindow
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

/**
 * U-079 (BUG-031, item 1): an SMS whose address or body is a binary value does not stop a backup;
 * it is uploaded once, with "[BLOB]" in place of the value. Driven through BackupWorker.doWork,
 * except the key tests (AC-5 to AC-7, P-1), which call SmsBackupWindow.entryOf(Cursor).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class SmsBinaryColumnTest {

    private lateinit var h: LateSmsHarness
    private lateinit var binarySms: BinaryCellProvider
    private lateinit var mms: ProviderDouble
    private lateinit var calls: ProviderDouble

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        h = LateSmsHarness(RuntimeEnvironment.application)
        binarySms = BinaryCellProvider(h.sms)
        registerProvider(h.context, "sms", binarySms)
    }

    private fun enableMmsAndCallLog() {
        mms = h.registerMms()
        registerProvider(h.context, "mms", MmsWithAddressAndText(mms, FRIEND))
        calls = h.registerCallLog()
        h.dataTypePreferences.setBackupEnabled(true, DataType.CALLLOG)
    }

    /** One backup (or Skip), which must succeed; on failure the message is the worker's failure reason. */
    private fun backup(skip: Boolean = false): RecordingTransport {
        val transport = RecordingTransport()
        val result = h.backup(transport, skip = skip)
        val reason = (result as? ListenableWorker.Result.Failure)?.outputData?.getString(BackupWorker.KEY_FAILURE_REASON)
        assertWithMessage("failure reason").that(reason).isNull()
        assertThat(result).isInstanceOf(ListenableWorker.Result.Success::class.java)
        return transport
    }

    private fun typeOf(m: AppendedMessage) = Regex("X-smssync-datatype=([A-Z]+)").find(m.canonical)!!.groupValues[1]

    /** What a backup uploaded, in order, as "TYPE id". */
    private fun uploads(t: RecordingTransport) = t.appended.map { "${typeOf(it)} ${it.smsId}" }

    /** Date, address and body of the SMS a backup uploaded. */
    private fun smsTexts(t: RecordingTransport) = t.appended.filter { typeOf(it) == "SMS" }.map { it.triple }

    /** Adds an SMS whose [column] ("address" or "body") holds a binary value. */
    private fun addBinary(date: Long, column: String): Long {
        val id = if (column == "address") h.sms.add(date, STORED, "text beside a binary address")
                 else h.sms.add(date, "+15550100002", STORED)
        binarySms.makeBinary(id, column)
        return id
    }

    /** The upload of a row made by [addBinary]. */
    private fun binaryText(date: Long, column: String) =
        if (column == "address") "$date|[BLOB]|text beside a binary address" else "$date|+15550100002|[BLOB]"

    private fun establishWatermarkAtD() {
        val id = h.sms.add(D, FRIEND, "watermark row", person = FRIEND_RAW_ID)
        assertThat(uploads(backup())).containsExactly("SMS $id")
        assertThat(h.watermark()).isEqualTo(D)
        assertThat(h.dataTypePreferences.hasSmsBackupRecordMarker()).isTrue()
    }

    // ---- AC-1: the fetch of a later run --------------------------------------------------------

    private fun laterRuns(column: String) {
        enableMmsAndCallLog()
        val before = h.sms.add(D, FRIEND, "normal before")
        val binary = addBinary(D + MINUTE, column)
        val after = h.sms.add(D + 2 * MINUTE, FRIEND, "normal after")
        val first = backup()
        assertThat(uploads(first)).containsExactly("SMS $before", "SMS $binary", "SMS $after").inOrder()

        val new = h.sms.add(D + 3 * MINUTE, FRIEND, "new")
        val newMms = mms.add(D / 1000 + 240, null, null, type = SENT)
        val newCall = calls.add(D + 5 * MINUTE, FRIEND, null, type = CallLog.Calls.INCOMING_TYPE)
        val second = backup()
        assertThat(uploads(second)).containsExactly("SMS $new", "MMS $newMms", "CALLLOG $newCall").inOrder()
        assertWithMessage("transport calls of a backup with nothing new").that(backup().calls).isEmpty()

        assertThat(smsTexts(first) + smsTexts(second)).containsExactly(
            "$D|$FRIEND|normal before", binaryText(D + MINUTE, column),
            "${D + 2 * MINUTE}|$FRIEND|normal after", "${D + 3 * MINUTE}|$FRIEND|new").inOrder()
    }

    /** AC-1, body. */
    @Test
    fun ac1_binaryBody_laterBackupsSucceed_rowUploadedOnce() = laterRuns("body")

    /** AC-1, address. */
    @Test
    fun ac1_binaryAddress_laterBackupsSucceed_rowUploadedOnce() = laterRuns("address")

    // ---- AC-2: the recording of a row the converter rejects --------------------------------------

    /**
     * Body: the address is empty, so the converter rejects the row. Address: a sent row, which the
     * query lets through whatever the contact group is, and "[BLOB]" is not in the group.
     */
    private fun rejectedRow(column: String, watermarkStored: Boolean) {
        if (column == "address") {
            val contacts = h.registerContacts()
            contacts.contacts[FRIEND] = 7L to FRIEND_RAW_ID
            contacts.groups[5L] = mutableListOf(FRIEND)
            PreferenceManager.getDefaultSharedPreferences(h.context).edit().putString("backup_contact_group", "5").commit()
        }
        enableMmsAndCallLog()
        if (watermarkStored) establishWatermarkAtD()

        val date = D + MINUTE
        val rejected = if (column == "address") h.sms.add(date, STORED, "sent text", type = SENT)
                       else h.sms.add(date, "", STORED)
        binarySms.makeBinary(rejected, column)
        val normal = h.sms.add(D + 2 * MINUTE, FRIEND, "normal", person = FRIEND_RAW_ID)
        val waitingMms = mms.add(D / 1000 + 180, null, null, type = SENT)
        val waitingCall = calls.add(D + 4 * MINUTE, FRIEND, null, type = CallLog.Calls.INCOMING_TYPE)

        assertThat(uploads(backup())).containsExactly("SMS $normal", "MMS $waitingMms", "CALLLOG $waitingCall").inOrder()
        assertThat(h.dataTypePreferences.getSmsBackupRecord()).contains(
            if (column == "address") SmsBackupWindow.entryOf(date.toString(), "[BLOB]", "sent text")
            else SmsBackupWindow.entryOf(date.toString(), "", "[BLOB]"))
        assertWithMessage("transport calls of the next backup").that(backup().calls).isEmpty()
    }

    /** AC-2, body, no watermark stored. */
    @Test
    fun ac2_binaryBody_rejectedRow_firstRun_recordedAndTheRestUploaded() = rejectedRow("body", watermarkStored = false)

    /** AC-2, body, with a watermark and the marker. */
    @Test
    fun ac2_binaryBody_rejectedRow_laterRun_recordedAndTheRestUploaded() = rejectedRow("body", watermarkStored = true)

    /** AC-2, address, no watermark stored. */
    @Test
    fun ac2_binaryAddress_rejectedRow_firstRun_recordedAndTheRestUploaded() = rejectedRow("address", watermarkStored = false)

    /** AC-2, address, with a watermark and the marker. */
    @Test
    fun ac2_binaryAddress_rejectedRow_laterRun_recordedAndTheRestUploaded() = rejectedRow("address", watermarkStored = true)

    // ---- AC-3: the other ways into the key ---------------------------------------------------------

    /** AC-3 (a): a watermark from the version before U-070 and no marker: both rows count as backed up. */
    @Test
    fun ac3a_upgradeSeeding_binaryRowsNotUploaded_newSmsUploaded() {
        h.dataTypePreferences.setMaxSyncedDate(DataType.SMS, D)
        addBinary(D - 2 * HOUR, "body")
        addBinary(D - HOUR, "address")
        val new = h.sms.add(D + MINUTE, FRIEND, "new")
        assertThat(uploads(backup())).containsExactly("SMS $new")
        assertThat(backup().calls).isEmpty()
    }

    /** AC-3 (b): Skip records both rows; only an SMS that arrives later is uploaded. */
    @Test
    fun ac3b_skip_binaryRowsNotUploaded_laterSmsUploaded() {
        addBinary(D - 2 * HOUR, "body")
        addBinary(D - HOUR, "address")
        h.sms.add(D, FRIEND, "newest at Skip")
        assertThat(backup(skip = true).calls).isEmpty()
        assertThat(h.watermark()).isEqualTo(D)
        val later = h.sms.add(D + MINUTE, FRIEND, "after Skip")
        assertThat(uploads(backup())).containsExactly("SMS $later")
    }

    /** AC-3 (c): the record holds an entry above the watermark (a rejected normal row), so the new rows are looked up in it. */
    @Test
    fun ac3c_entryAboveTheWatermark_binaryRowsUploadedOnce() {
        establishWatermarkAtD()
        h.sms.add(D + 1000, "", "no address")
        assertThat(backup().appended).isEmpty()
        assertThat(h.watermark()).isEqualTo(D)
        val rows = listOf(addBinary(D + 2000, "body"), addBinary(D + 3000, "address"))
        assertThat(uploads(backup())).containsExactlyElementsIn(rows.map { "SMS $it" }).inOrder()
        assertThat(uploads(backup())).isEmpty()
    }

    /** AC-3 (d): rows that become visible late are read through the merged look-back cursor. */
    @Test
    fun ac3d_binaryRowsVisibleLate_uploadedOnce() {
        val rows = listOf(addBinary(D - 2 * HOUR, "body"), addBinary(D - HOUR, "address"))
        rows.forEach { h.sms.hide(it) }
        establishWatermarkAtD()
        rows.forEach { h.sms.release(it) }
        val run = backup()
        assertThat(uploads(run)).containsExactlyElementsIn(rows.map { "SMS $it" }).inOrder()
        assertThat(smsTexts(run)).containsExactly(binaryText(D - 2 * HOUR, "body"), binaryText(D - HOUR, "address")).inOrder()
        assertThat(uploads(backup())).isEmpty()
    }

    // ---- AC-4: the first run (guard) -----------------------------------------------------------

    private fun firstRun(column: String) {
        h.sms.add(D, FRIEND, "normal before")
        addBinary(D + MINUTE, column)
        h.sms.add(D + 2 * MINUTE, FRIEND, "normal after")
        assertThat(smsTexts(backup())).containsExactly(
            "$D|$FRIEND|normal before", binaryText(D + MINUTE, column), "${D + 2 * MINUTE}|$FRIEND|normal after").inOrder()
    }

    /** AC-4, body. */
    @Test
    fun ac4_firstRun_binaryBody_uploadedWithTheBlobText() = firstRun("body")

    /** AC-4, address. */
    @Test
    fun ac4_firstRun_binaryAddress_uploadedWithTheBlobText() = firstRun("address")

    // ---- AC-5 to AC-7: the key --------------------------------------------------------------------

    /** AC-5 (a): the keys of normal rows, as SmsBackupWindowTest pins them for the text form. */
    @Test
    fun ac5a_normalRows_keysUnchanged() {
        assertThat(SmsBackupWindow.entryOf(smsRow(D, "+15550100001", "hello"))).isEqualTo("1700000000000:d6a72b9c218f03eb")
        assertThat(SmsBackupWindow.entryOf(smsRow(D, null, null))).isEqualTo("1700000000000:3706ccdcb316cbe4")
    }

    /** AC-5 (b): the key of a binary row, and the same key from the row the converter stores after the upload. */
    @Test
    fun ac5b_binaryCells_sameKeyAsTheConvertedRow() {
        val binaryBody = SmsBackupWindow.entryOf(smsRow(D, "+15550100001", STORED, mapOf("body" to ::blobReadAsText)))
        assertThat(binaryBody).isEqualTo("1700000000000:34fff912efb1ceac")
        assertThat(binaryBody).isEqualTo(SmsBackupWindow.entryOf(
            mapOf("date" to D.toString(), "address" to "+15550100001", "body" to "[BLOB]")))

        val binaryAddress = SmsBackupWindow.entryOf(smsRow(D, STORED, "hello", mapOf("address" to ::blobReadAsText)))
        assertThat(binaryAddress).isEqualTo("1700000000000:405f39e6f69b5545")
        assertThat(binaryAddress).isEqualTo(SmsBackupWindow.entryOf(
            mapOf("date" to D.toString(), "address" to "[BLOB]", "body" to "hello")))
    }

    /** AC-6: a binary date gives no key and no exception. */
    @Test
    fun ac6_binaryDate_noKey() {
        assertThat(SmsBackupWindow.entryOf(smsRow(D, "+15550100001", "hello", mapOf("date" to ::blobReadAsText)))).isNull()
    }

    /** AC-7: only SQLiteException is absorbed, as in the converter. */
    @Test
    fun ac7_anotherException_isNotAbsorbed() {
        val row = smsRow(D, "+15550100001", "hello", mapOf("body" to { IllegalStateException("fixture: row not readable") }))
        assertThrows(IllegalStateException::class.java) { SmsBackupWindow.entryOf(row) }
    }

    // ---- P-1: a real BLOB ----------------------------------------------------------------------------

    /**
     * P-1: a BLOB in a TEXT column of an in-memory SQLite table, read through the platform's own
     * SQLiteCursor and CursorWindow: it behaves as [UnreadableCellCursor] does (type BLOB, not null,
     * SQLiteException from getString), and the key is the one of a row with the text "[BLOB]".
     * The database is Robolectric's; no phone and no vendor's SMS provider is involved.
     */
    @Test
    fun p1_realBlobInADatabase_throwsTheCaughtType_andGivesTheBlobKey() {
        SQLiteDatabase.create(null).use { db ->
            db.execSQL("CREATE TABLE sms (date INTEGER, address TEXT, body TEXT)")
            db.insertOrThrow("sms", null, ContentValues().apply {
                put("date", D); put("address", "+15550100001"); put("body", byteArrayOf(1, 2, 3))
            })
            db.query("sms", arrayOf("date", "address", "body"), null, null, null, null, null).use { row ->
                assertThat(row.moveToFirst()).isTrue()
                assertThat(row.getType(2)).isEqualTo(Cursor.FIELD_TYPE_BLOB)
                assertThat(row.isNull(2)).isFalse()
                assertThrows(SQLiteException::class.java) { row.getString(2) }
                assertThat(SmsBackupWindow.entryOf(row)).isEqualTo("1700000000000:34fff912efb1ceac")
            }
        }
    }

    private companion object {
        const val MINUTE = 60_000L
        const val FRIEND = "+15550200001"
        const val FRIEND_RAW_ID = 70L
        /** The double's value of a binary cell; it must never reach an upload or a key. */
        const val STORED = "value of the binary cell"
    }
}
