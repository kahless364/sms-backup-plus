package com.zegoggles.smssync.service

import android.content.ContentValues
import android.content.SharedPreferences
import androidx.preference.PreferenceManager
import androidx.work.ListenableWorker
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.mail.DataType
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

/**
 * U-085 (BUG-031, item 12): a first backup with a per-run limit gets past SMS the converter rejects, and
 * the first-run marker of -1 never replaces a date that a restore stores at the same time.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class SmsFirstRunTest {

    private lateinit var h: LateSmsHarness

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        h = LateSmsHarness(RuntimeEnvironment.application)
    }

    /** One backup, which must succeed. */
    private fun backup(sharedPreferences: SharedPreferences? = null): RecordingTransport {
        val transport = RecordingTransport()
        assertWithMessage("end of the backup").that(h.backup(transport, sharedPreferences = sharedPreferences))
            .isInstanceOf(ListenableWorker.Result.Success::class.java)
        return transport
    }

    private fun ids(t: RecordingTransport) = t.appended.map { it.smsId!!.toLong() }

    /** An SMS without an address: the converter returns nothing for it. */
    private fun rejected(date: Long) = h.sms.add(date, "", "no address")

    private fun normal(date: Long) = h.sms.add(date, "+15550100001", "normal $date")

    /** What the backups upload one after the other; one more backup then makes no transport call. */
    private fun assertUploads(vararg expected: List<Long>) {
        assertWithMessage("uploads of the backups").that(expected.map { ids(backup()) }).isEqualTo(expected.toList())
        assertWithMessage("transport calls of a further backup").that(backup().calls).isEmpty()
    }

    // ---- AC-6 ------------------------------------------------------------------------------------------

    @Test
    fun firstRun_limitOne_rejectedRowFirst_laterSmsUploaded() {
        h.setMaxItemsPerSync(1)
        rejected(D)
        val normal = normal(D + MINUTE)
        assertUploads(emptyList(), listOf(normal))
    }

    @Test
    fun firstRun_limitOne_twoRejectedRows_laterSmsUploaded() {
        h.setMaxItemsPerSync(1)
        rejected(D)
        rejected(D + MINUTE)
        val normal = normal(D + 2 * MINUTE)
        assertUploads(emptyList(), emptyList(), listOf(normal))
    }

    /** The recorded rows take no place of the limit, and the others still keep to it. */
    @Test
    fun firstRun_limitTwo_recordedRowsDoNotCount_theOthersDo() {
        h.setMaxItemsPerSync(2)
        rejected(D)
        rejected(D + MINUTE)
        val (first, second, third) = (2..4).map { normal(D + it * MINUTE) }
        assertUploads(emptyList(), listOf(first, second), listOf(third))
    }

    /** Guard: a row outside the chosen contact group is recorded, and is uploaded once the group is everybody. */
    @Test
    fun firstRun_rejectedRowIsTriedAgain() {
        val contacts = h.registerContacts()
        contacts.contacts[FRIEND] = 7L to 70L
        contacts.groups[5L] = mutableListOf(FRIEND)
        setContactGroup(5)
        h.setMaxItemsPerSync(1)
        // The query lets every sent SMS through; the converter then looks at its recipient.
        val sent = h.sms.add(D, "+15550200002", "to somebody outside the group", type = SENT)
        assertThat(backup().appended).isEmpty()
        assertWithMessage("entries after the first backup").that(h.dataTypePreferences.getSmsBackupRecord()).hasSize(1)
        assertThat(h.preferences.isFirstBackup).isTrue()

        setContactGroup(-1)
        assertWithMessage("uploads after the group was widened").that(ids(backup())).containsExactly(sent)
        assertThat(backup().calls).isEmpty()
    }

    // ---- PO-AB: SMS recorded before the first upload are not left out ----------------------------------

    /** The group of one friend, who has sent nothing. The query then returns the sent SMS only, and the converter rejects them. */
    private fun chooseTheGroupOfAFriend() {
        val contacts = h.registerContacts()
        contacts.contacts[FRIEND] = 7L to 70L
        contacts.groups[5L] = mutableListOf(FRIEND)
        setContactGroup(5)
    }

    private fun sent(date: Long, address: String = "+15550200002") = h.sms.add(date, address, "sent $date", type = SENT)

    /**
     * The first run stops at its limit before it reaches all recorded SMS: two sent ones, dated around three
     * received ones that the group's query never returned, and one without an address at the end. After the
     * group is widened every SMS is uploaded once; the one without an address is looked at once more, not for ever.
     */
    @Test
    fun groupWidened_recordedSmsBehindTheStop_uploaded() {
        chooseTheGroupOfAFriend()
        h.setMaxItemsPerSync(2)
        val sent1 = sent(D)
        val received = (1..3).map { normal(D + it * MINUTE) }
        val sent2 = sent(D + 4 * MINUTE)
        sent(D + 5 * MINUTE, address = "")
        assertThat(listOf(backup(), backup()).flatMap { ids(it) }).isEmpty()

        setContactGroup(-1)
        assertWithMessage("uploads of four backups after the group was widened").that((1..4).flatMap { ids(backup()) })
            .isEqualTo(listOf(sent1) + received + sent2)
        assertWithMessage("transport calls of a further backup").that(backup().calls).isEmpty()
    }

    /** The upload stops after the first SMS, for example with the connection. The next backup takes the others, also the one of the same date. */
    @Test
    fun groupWidened_uploadStopsAfterTheFirstSms_theOthersUploaded() {
        chooseTheGroupOfAFriend()
        val (first, twin, later) = listOf(sent(D), sent(D, "+15550200003"), sent(D + MINUTE))
        assertThat(backup().appended).isEmpty()

        setContactGroup(-1)
        assertWithMessage("uploads before the stop").that(uploadsUntilTheStop()).containsExactly(first)
        assertWithMessage("uploads after the stop").that(ids(backup())).containsExactly(twin, later).inOrder()
        assertThat(backup().calls).isEmpty()
    }

    /** One backup whose second upload fails. */
    private fun uploadsUntilTheStop(): List<Long> {
        val stopped = RecordingTransport().apply { beforeAppend = { check(appended.isEmpty()) { "fixture: the upload stops" } } }
        h.backup(stopped)
        return ids(stopped)
    }

    /** Guard: an ordinary first backup without a limit. What it rejects stays recorded, and the next backup has nothing to do. */
    @Test
    fun firstRun_withoutALimit_everySmsOnce_rejectedOnesStayRecorded() {
        rejected(D)
        val first = normal(D + MINUTE)
        rejected(D + 2 * MINUTE)
        val second = normal(D + 3 * MINUTE)
        rejected(D + 4 * MINUTE)
        assertUploads(listOf(first, second))
        assertThat(h.dataTypePreferences.getSmsBackupRecord()).hasSize(5)
    }

    /** Guard: only the first watermark makes the record forget. A rejected SMS above a later one is not looked at again. */
    @Test
    fun laterUpload_recordedSmsAboveIt_notLookedAtAgain() {
        normal(D)
        assertThat(backup().appended).hasSize(1)
        rejected(D + 2 * MINUTE)
        assertThat(backup().appended).isEmpty()
        assertUploads(listOf(normal(D + MINUTE)))
    }

    /**
     * Guard, the price: a restore was cut off between the insert of an SMS and the raise of the watermark. A
     * first backup uploads that SMS at most once more, also when its upload stops before it (rulings 89, 176).
     */
    @Test
    fun cutOffRestore_restoredSmsUploadedOnceMoreAtMost() {
        val own1 = normal(D)
        insertAsACutOffRestore(D + HOUR)
        val own2 = normal(D + 2 * HOUR)
        val uploads = uploadsUntilTheStop() + ids(backup()) + ids(backup())
        assertWithMessage("uploads of the phone's own SMS").that(uploads.filter { it == own1 || it == own2 }).containsExactly(own1, own2)
        assertWithMessage("uploads of the restored SMS").that(uploads - setOf(own1, own2)).containsNoDuplicates()
        assertThat(backup().calls).isEmpty()
    }

    private fun insertAsACutOffRestore(date: Long) {
        val sms: ContentValues = restoredTestSms(date)
        h.dataTypePreferences.recordRestoredSms(sms)
        h.sms.add(date, sms.getAsString("address"), sms.getAsString("body"), type = INBOX)
    }

    /** Guard, the price beside a running restore: only the SMS it is inserting at the moment of the first upload can go up once more. */
    @Test
    fun restoreBesideTheFirstUpload_onlyTheSmsInFlightUploadedOnceMore() {
        normal(D)
        val inFlight = restoredTestSms(D + HOUR)
        val transport = RecordingTransport().apply {
            beforeAppend = { h.dataTypePreferences.recordRestoredSms(inFlight) }
        }
        h.backup(transport)
        // The restore goes on: it inserts the SMS, raises the watermark, and restores two more.
        val inserted = h.sms.add(D + HOUR, inFlight.getAsString("address"), inFlight.getAsString("body"))
        h.dataTypePreferences.raiseSmsWatermark(D + HOUR)
        h.restoreInTest(restoredTestSms(D + 2 * HOUR), restoredTestSms(D + 30 * MINUTE))
        assertThat(h.sms.rows).hasSize(4)
        val uploads = ids(backup()) + ids(backup())
        assertWithMessage("uploads of restored SMS").that(uploads - inserted).isEmpty()
        assertWithMessage("uploads of the SMS in flight").that(uploads).containsNoDuplicates()
        assertThat(backup().calls).isEmpty()
    }

    private fun setContactGroup(id: Int) {
        PreferenceManager.getDefaultSharedPreferences(h.context).edit().putString("backup_contact_group", id.toString()).commit()
    }

    /** The rows are read before anybody else could close their cursor (as in U-082's look-back). */
    @Test
    fun firstRun_rowNotReadable_cursorClosed() {
        rejected(D)
        h.dataTypePreferences.recordRestoredSms(restoredTestSms(D))
        val faults = SmsProviderFaults(h.sms)
        registerProvider(h.context, "sms", faults)
        faults.markCell(SmsQuery.FORWARD, CellFault(0, "body", 1) { IllegalStateException("fixture: row not readable") })
        val fetcher = BackupItemsFetcher(h.context.contentResolver, BackupQueryBuilder(h.dataTypePreferences))
        val thrown = assertThrows(IllegalStateException::class.java) { fetcher.getItemsForDataType(DataType.SMS, null, 1) }
        assertThat(thrown).hasMessageThat().isEqualTo("fixture: row not readable")
        assertWithMessage("cursor closed").that(faults.lastCursor(SmsQuery.FORWARD).isClosed).isTrue()
    }

    // ---- AC-7 ------------------------------------------------------------------------------------------

    /**
     * AC-7: a backup has found nothing and has asked for the last of the three watermarks, the call log's;
     * before it has the answer, a restore on a second thread inserts an SMS dated D and raises the
     * watermark. Without the lock the restore ends first and the marker of -1 replaces D. With it the
     * restore waits at the record's lock until the marker is written, and raises -1 to D.
     */
    @Test
    fun firstRunMarker_overlappingRestore() {
        val restore = SecondTestThread { h.restoreInTest(restoredTestSms(D)) }
        val watched = WatchedTestPreferences(h, afterContains = { key ->
            if (key == DataType.CALLLOG.maxSyncedPreference && !restore.started) restore.startAndWatch()
        })
        assertThat(backup(watched).calls).isEmpty()
        assertWithMessage("the restore began at the check").that(restore.started).isTrue()
        restore.finish()
        assertThat(h.sms.rows).hasSize(1)
        assertWithMessage("watermark after both").that(h.watermark()).isEqualTo(D)
        assertWithMessage("transport calls of the next backup").that(backup().calls).isEmpty()
    }

    /** Guard: the marker belongs to a phone without any watermark; the call log's alone is enough to leave it out. */
    @Test
    fun firstRunMarker_notBesideAnotherWatermark() {
        val stored = PreferenceManager.getDefaultSharedPreferences(h.context)
        h.dataTypePreferences.setMaxSyncedDate(DataType.CALLLOG, D)
        backup()
        assertWithMessage("an SMS watermark").that(stored.contains(DataType.SMS.maxSyncedPreference)).isFalse()
        assertWithMessage("an MMS watermark").that(stored.contains(DataType.MMS.maxSyncedPreference)).isFalse()
    }

    private companion object {
        const val MINUTE = 60_000L
        const val FRIEND = "+15550200001"
    }
}
