package com.zegoggles.smssync.service

import android.content.ContentValues
import android.content.Context
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.testing.TestListenableWorkerBuilder
import com.google.common.truth.Truth.assertThat
import com.zegoggles.smssync.R
import com.zegoggles.smssync.contacts.ContactAccessor
import com.zegoggles.smssync.di.MailTransportFactory
import com.zegoggles.smssync.mail.DataType
import com.zegoggles.smssync.mail.transport.MailTransport
import com.zegoggles.smssync.preferences.AuthPreferences
import com.zegoggles.smssync.preferences.Preferences
import com.zegoggles.smssync.preferences.SmsBackupWindow
import com.zegoggles.smssync.service.SmsFixture.D
import com.zegoggles.smssync.service.SmsFixture.HOUR
import com.zegoggles.smssync.service.SmsFixture.INBOX
import com.zegoggles.smssync.service.SmsFixture.OWNER
import com.zegoggles.smssync.service.SmsFixture.W_MS
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.xmlpull.v1.XmlPullParser
import java.io.File

/** U-070: Skip, Reset, restore and Android's own backup to another phone, through their production entries. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class LateVisibleSmsSkipResetRestoreTest {

    private lateinit var h: LateSmsHarness

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        h = LateSmsHarness(RuntimeEnvironment.application)
    }

    private fun ids(t: RecordingTransport) = t.appended.map { it.smsId!!.toLong() }

    /** A transport that fails the test on any call: Skip connects to no server. */
    private fun refusingTransport() = RecordingTransport().apply {
        onCheckSettings = { throw AssertionError("Skip must not connect") }
        onOpenFolder = { throw AssertionError("Skip must not open a folder") }
        beforeAppend = { throw AssertionError("Skip must not upload") }
    }

    // ---- AC-12, AC-11: Skip ------------------------------------------------------------------

    /** AC-12 (a): every SMS visible at Skip, W or more below the new watermark or within W, is not uploaded later. */
    @Test
    fun ac12a_skip_everySmsVisibleAtSkip_isNeverUploaded() {
        h.sms.add(D - W_MS - HOUR, "+15550100001", "W + 1 h below")
        h.sms.add(D - W_MS, "+15550100002", "exactly W below")
        h.sms.add(D - 2 * HOUR, "+15550100003", "2 h below")
        h.sms.add(D, "+15550100004", "newest")
        val skip = refusingTransport()
        assertThat(h.backup(skip, skip = true)).isInstanceOf(ListenableWorker.Result.Success::class.java)
        assertThat(skip.calls).isEmpty()
        assertThat(h.watermark()).isEqualTo(D)
        val after = h.backupRecording()
        assertThat(after.appended).isEmpty()
        assertThat(after.calls).isEmpty()
    }

    /** AC-12 (b) (DP-3): an SMS hidden from the app at Skip and released within W is uploaded once. */
    @Test
    fun ac12b_skip_smsHiddenAtSkipAndReleasedWithinW_isUploadedOnce() {
        h.sms.add(D, "+15550100004", "newest")
        val hidden = h.sms.add(D - HOUR, "+15550100001", "one-time code 123456")
        h.sms.hide(hidden)
        h.backup(refusingTransport(), skip = true)
        h.sms.release(hidden)
        assertThat(ids(h.backupRecording())).containsExactly(hidden)
        assertThat(h.backupRecording().appended).isEmpty()
    }

    /** AC-12: Skip over a type set without SMS leaves the SMS watermark and the record untouched. */
    @Test
    fun ac12_skipWithoutSms_leavesTheSmsWatermarkAndRecordUntouched() {
        h.sms.add(D, "+15550100004", "backed up")
        h.backupRecording()
        val record = h.dataTypePreferences.getSmsBackupRecord()
        h.dataTypePreferences.setBackupEnabled(false, DataType.SMS)
        h.sms.add(D + HOUR, "+15550100005", "newer")
        h.backup(refusingTransport(), skip = true)
        assertThat(h.watermark()).isEqualTo(D)
        assertThat(h.dataTypePreferences.getSmsBackupRecord()).isEqualTo(record)
    }

    /** AC-11: Skip still sets the SMS watermark outright (here lower than the stored one). */
    @Test
    fun ac11_skip_stillSetsTheWatermarkOutright() {
        h.dataTypePreferences.setMaxSyncedDate(DataType.SMS, D + 5 * HOUR)
        h.sms.add(D, "+15550100004", "newest visible")
        h.backup(refusingTransport(), skip = true)
        assertThat(h.watermark()).isEqualTo(D)
    }

    // ---- AC-13: Reset and account removal ------------------------------------------------------

    /**
     * AC-13: after backups and a late row, clearLastSyncData returns the app to a first run with
     * no record and no marker; Backup then uploads every visible SMS once over three runs with
     * limit 2, and a further backup uploads none.
     */
    @Test
    fun ac13_reset_backupThenUploadsEveryVisibleSmsOnce_withTheLimit() {
        val rows = (1..4).map { h.sms.add(D + it * 1000L, "+1555010000$it", "message $it") }
        assertThat(h.backupRecording().appended).hasSize(4)
        val late = h.sms.add(D + 500, "+15550100009", "late")
        h.dataTypePreferences.clearLastSyncData()
        assertThat(h.preferences.isFirstBackup).isTrue()
        assertThat(h.dataTypePreferences.getSmsBackupRecord()).isEmpty()
        assertThat(h.dataTypePreferences.hasSmsBackupRecordMarker()).isFalse()
        h.setMaxItemsPerSync(2)
        val uploaded = mutableListOf<Long>()
        repeat(3) { uploaded += ids(h.backupRecording()) }
        assertThat(uploaded).containsExactly(late, rows[0], rows[1], rows[2], rows[3]).inOrder()
        assertThat(h.backupRecording().appended).isEmpty()
    }

    /** AC-13: Reset, then Skip: AC-12 applies, nothing visible is uploaded. */
    @Test
    fun ac13_reset_thenSkip_nothingVisibleIsUploaded() {
        h.sms.add(D - HOUR, "+15550100001", "one")
        h.sms.add(D, "+15550100002", "two")
        h.backupRecording()
        h.dataTypePreferences.clearLastSyncData()
        h.backup(refusingTransport(), skip = true)
        assertThat(h.backupRecording().appended).isEmpty()
    }

    // ---- AC-14: restore -------------------------------------------------------------------------

    private fun restoreItem(date: Long, address: String, body: String) = ContentValues().apply {
        put("date", date); put("address", address); put("body", body); put("type", INBOX); put("read", 1)
    }

    private fun restoreFactory(transport: MailTransport) = object : WorkerFactory() {
        override fun createWorker(appContext: Context, workerClassName: String,
                                  workerParameters: WorkerParameters): ListenableWorker? {
            if (workerClassName != RestoreWorker::class.java.name) return null
            val prefs = Preferences(appContext)
            val authPrefs = AuthPreferences(appContext)
            return RestoreWorker(appContext, workerParameters, prefs, authPrefs, MailTransportFactory { transport },
                InMemoryCheckpointStore(), RestoreInsertInterceptor.NoOp, ContactAccessor(),
                WorkerEngineFactory(appContext, prefs, authPrefs))
        }
    }

    private fun restoreLoopWorker() = TestListenableWorkerBuilder<RestoreWorker>(h.context)
        .setWorkerFactory(RestoreWorker.TestableRestoreWorkerFactory(InMemoryCheckpointStore(), RestoreInsertInterceptor.NoOp))
        .build() as RestoreWorker

    /** AC-14 (a): a restore from the server (doWork) inserts SMS within W below and above the watermark; a later backup uploads none of them. */
    @Test
    fun ac14a_restoreFromTheServer_laterBackupUploadsNoneOfTheRestoredSms() {
        h.sms.add(D, "+15550100009", "watermark row")
        h.backupRecording()
        val transport = RecordingTransport().apply {
            restoreItems = listOf(restoreItem(D - 2 * HOUR, "+15550300001", "restored below"),
                                  restoreItem(D + HOUR, "+15550300002", "restored above"))
        }
        val restore = TestListenableWorkerBuilder<RestoreWorker>(h.context).setWorkerFactory(restoreFactory(transport)).build() as RestoreWorker
        assertThat(runBlocking { restore.doWork() }).isInstanceOf(ListenableWorker.Result.Success::class.java)
        assertThat(h.sms.rows).hasSize(3)
        assertThat(h.watermark()).isEqualTo(D + HOUR)
        assertThat(h.backupRecording().appended).isEmpty()
    }

    /** AC-14 (b): the process dies after the insert and before the watermark is raised; the next backup does not upload that row. */
    @Test
    fun ac14b_deathAfterTheInsertBeforeTheWatermarkIsRaised_rowNotUploaded() {
        h.sms.add(D, "+15550100009", "watermark row")
        h.backupRecording()
        h.sms.dieAfterNextInsert = true
        val death = runCatching {
            runBlocking { restoreLoopWorker().executeRestoreWithValues(listOf(restoreItem(D + HOUR, "+15550300003", "restored, then died")), 0, h.preferences, h.context, "u070_restore_death") }
        }.exceptionOrNull()
        assertThat(generateSequence(death) { it.cause }.any { it is SimulatedProcessDeath }).isTrue()
        assertThat(h.sms.rows).hasSize(2)
        assertThat(h.watermark()).isEqualTo(D)
        val genuine = h.sms.add(D + 2 * HOUR, "+15550100010", "a genuine new SMS")
        assertThat(ids(h.backupRecording())).containsExactly(genuine)
    }

    /** AC-14 (c): a late row present before a restore that raises the watermark by about 2 hours is uploaded by the next backup. */
    @Test
    fun ac14c_lateRowBeforeARestoreThatRaisesTheWatermark_isUploaded() {
        h.sms.add(D, "+15550100009", "watermark row")
        h.backupRecording()
        val lateDate = D - 60_000L
        val late = h.sms.add(lateDate, "+15550100001", "late, visible before the restore")
        runBlocking { restoreLoopWorker().executeRestoreWithValues(listOf(restoreItem(lateDate + 2 * HOUR, "+15550300004", "restored 2 h above the late row")), 0, h.preferences, h.context, "u070_restore_raise") }
        assertThat(h.watermark()).isEqualTo(lateDate + 2 * HOUR)
        assertThat(ids(h.backupRecording())).containsExactly(late)
        assertThat(h.backupRecording().appended).isEmpty()
    }

    // ---- AC-17: Android's own backup to another phone -------------------------------------------

    private fun excludedSharedPrefFiles(): Set<String> {
        val parser = h.context.resources.getXml(R.xml.backup_descriptor)
        val excluded = mutableSetOf<String>()
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG && parser.name == "exclude" &&
                parser.getAttributeValue(null, "domain") == "sharedpref") {
                excluded += parser.getAttributeValue(null, "path")
            }
            event = parser.next()
        }
        return excluded
    }

    /**
     * Copies to a fresh store the preference files that backup_descriptor.xml lets Android copy
     * (the excluded names are parsed, not hard-coded): each copied file is snapshotted, cleared
     * and written back from the snapshot, and every excluded file is cleared, as a restored phone
     * has none of them (iteration 2, plan-review O-4). The owner then signs in again. Asserts the
     * record travels in a copied file.
     */
    private fun moveToAnotherPhone() {
        val excluded = excludedSharedPrefFiles()
        val defaultFile = h.context.packageName + "_preferences.xml"
        assertThat(excluded).doesNotContain(defaultFile)
        val listed = File(h.context.applicationInfo.dataDir, "shared_prefs").listFiles().orEmpty()
            .map { it.name }.filter { it.endsWith(".xml") }
        assertThat(listed).contains(defaultFile)
        val copied = listed.filter { it !in excluded }
            .associateWith { h.context.getSharedPreferences(it.removeSuffix(".xml"), Context.MODE_PRIVATE).all.toMap() }
        assertThat(copied.values.any { it.containsKey(SmsBackupWindow.RECORD_KEY) }).isTrue()
        copied.forEach { (name, values) ->
            val editor = h.context.getSharedPreferences(name.removeSuffix(".xml"), Context.MODE_PRIVATE).edit().clear()
            values.forEach { (key, value) ->
                when (value) {
                    is Long -> editor.putLong(key, value)
                    is Int -> editor.putInt(key, value)
                    is Boolean -> editor.putBoolean(key, value)
                    is Float -> editor.putFloat(key, value)
                    is String -> editor.putString(key, value)
                    is Set<*> -> editor.putStringSet(key, value.map { it.toString() }.toSet())
                }
            }
            editor.commit()
        }
        excluded.forEach { h.context.getSharedPreferences(it.removeSuffix(".xml"), Context.MODE_PRIVATE).edit().clear().commit() }
        AuthPreferences(h.context).setImapUser(OWNER)
    }

    private val oldPhone = listOf(
        Triple(D - 2 * HOUR, "+15550100001", "one"),
        Triple(D - HOUR, "+15550100002", "two"),
        Triple(D, "+15550100003", "three")
    )

    private fun newPhoneWithTheSameMessagesUnderNewIds(): ProviderDouble {
        oldPhone.forEach { h.sms.add(it.first, it.second, it.third) }
        assertThat(h.backupRecording().appended).hasSize(3)
        moveToAnotherPhone()
        val newPhone = ProviderDouble(DataType.SMS)
        oldPhone.forEachIndexed { i, r -> newPhone.add(r.first, r.second, r.third, id = 1001L + i) }
        registerProvider(h.context, "sms", newPhone)
        return newPhone
    }

    /** AC-17: the first backup on the new phone uploads nothing dated at or below the restored watermark. */
    @Test
    fun ac17_androidBackupToAnotherPhone_firstBackupThereUploadsNothingAlreadyBackedUp() {
        val newPhone = newPhoneWithTheSameMessagesUnderNewIds()
        assertThat(h.backupRecording().appended).isEmpty()
        assertThat(newPhone.queries).isNotEmpty()
    }

    /** AC-17: an SMS within W below the restored watermark that the old phone never uploaded is uploaded. */
    @Test
    fun ac17_androidBackupToAnotherPhone_smsTheOldPhoneNeverUploaded_isUploaded() {
        val newPhone = newPhoneWithTheSameMessagesUnderNewIds()
        newPhone.add(D - 30 * 60_000L, "+15550100004", "only on the new phone", id = 2001L)
        assertThat(ids(h.backupRecording())).containsExactly(2001L)
    }
}
