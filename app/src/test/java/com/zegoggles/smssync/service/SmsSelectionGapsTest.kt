package com.zegoggles.smssync.service

import androidx.preference.PreferenceManager
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.mail.DataType
import com.zegoggles.smssync.preferences.Preferences
import com.zegoggles.smssync.service.SmsFixture.D
import com.zegoggles.smssync.service.SmsFixture.HOUR
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * U-085: guards for four places of story U-084 that no test saw (its code review, W-2 and W-3; its QA,
 * F-1): two terms of the choice beside a raise, and the record's lock in Skip and at the end of a selection.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class SmsSelectionGapsTest {

    private lateinit var h: LateSmsHarness

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        h = LateSmsHarness(RuntimeEnvironment.application)
    }

    private fun ids(t: RecordingTransport) = t.appended.map { it.smsId!!.toLong() }

    private fun add(date: Long) = h.sms.add(date, FRIEND, "waiting $date", person = FRIEND_RAW_ID)

    /** A restore raises the watermark to D + 3 h at the start of the next look-back query. */
    private fun raiseAtTheNextWindowQuery() {
        h.sms.beforeQuery = {
            if (it.startsWith("date > ? AND date <= ?")) {
                h.sms.beforeQuery = null
                h.restoreInTest(restoredTestSms(D + 3 * HOUR))
            }
        }
    }

    /**
     * W-2: a contact group leaves the restored SMS out of the query, so nothing is dropped. The rows are
     * still not in the provider's order: the one above the raise goes first, and the upload stops after it.
     */
    @Test
    fun raise_nothingDropped_smsAboveItStillFirst() {
        val contacts = h.registerContacts()
        contacts.contacts[FRIEND] = 7L to FRIEND_RAW_ID
        contacts.groups[5L] = mutableListOf(FRIEND)
        PreferenceManager.getDefaultSharedPreferences(h.context).edit().putString("backup_contact_group", "5").commit()
        val first = add(D)
        assertThat(ids(h.backupRecording())).containsExactly(first)
        val plus1 = add(D + HOUR)
        val plus4 = add(D + 4 * HOUR)
        raiseAtTheNextWindowQuery()
        val stopped = RecordingTransport().apply { beforeAppend = { check(appended.isEmpty()) { "fixture: the upload stops" } } }
        h.backup(stopped)
        assertThat(h.sms.beforeQuery).isNull()
        assertWithMessage("uploads before the stop").that(ids(stopped)).containsExactly(plus4)
        assertWithMessage("uploads of the next backup").that(ids(h.backupRecording())).containsExactly(plus1)
    }

    /**
     * F-1: a rejected row above the raise that an earlier backup recorded stands for the place it had in a
     * query with a LIMIT, so the run goes on to the next row above the raise, as before U-084. (D + 1 h
     * then waits out of the look-back's reach: the accepted price of such a raise, ruling 162.)
     */
    @Test
    fun raise_rowRecordedBefore_keepsItsPlaceInTheCount() {
        add(D)
        assertThat(h.backupRecording().appended).hasSize(1)
        h.setMaxItemsPerSync(1)
        h.sms.add(D + 4 * HOUR, "", "no address")
        assertThat(h.backupRecording().appended).isEmpty()
        assertThat(h.dataTypePreferences.getSmsBackupRecord()).hasSize(2)
        add(D + HOUR)
        val plus9 = add(D + 9 * HOUR)
        raiseAtTheNextWindowQuery()
        assertWithMessage("uploads of the backup with the raise").that(ids(h.backupRecording())).containsExactly(plus9)
        assertThat(h.sms.beforeQuery).isNull()
    }

    /** What [other] does while a restore stands inside the record's lock, between its reading and its write. */
    private fun duringARestoresEntry(other: () -> Unit): String {
        val second = SecondTestThread(other)
        var seen = "never started"
        val watched = WatchedTestPreferences(h, afterGetLong = { key ->
            if (key == DataType.SMS.maxSyncedPreference && !second.started) seen = second.startAndWatch()
        })
        Preferences(h.context, watched).dataTypePreferences.recordRestoredSms(restoredTestSms(D + HOUR))
        second.finish()
        return seen
    }

    /** W-3: Skip's write. Afterwards both entries are there. */
    @Test
    fun skipsWrite_waitsForAWriteInProgress() {
        h.dataTypePreferences.setMaxSyncedDate(DataType.SMS, D)
        val skip = Preferences(h.context).dataTypePreferences
        val seen = duringARestoresEntry { skip.setSmsWatermarkAndSeed(D + 2 * HOUR, listOf("${D + 2 * HOUR}:0123456789abcdef")) }
        assertWithMessage("Skip's write beside a restore's").that(seen).isEqualTo(SecondTestThread.WAITS)
        assertThat(h.watermark()).isEqualTo(D + 2 * HOUR)
        assertThat(h.dataTypePreferences.getSmsBackupRecord()).hasSize(2)
    }

    /** W-3: the end of a backup's choice, which changes the list a write goes through. */
    @Test
    fun endOfAChoice_waitsForAWriteInProgress() {
        h.dataTypePreferences.setMaxSyncedDate(DataType.SMS, D)
        val run = h.dataTypePreferences.beginSmsSelection()
        val seen = duringARestoresEntry { run.close() }
        assertWithMessage("the end of a choice beside a restore's write").that(seen).isEqualTo(SecondTestThread.WAITS)
        assertThat(run.entries()).hasSize(1)
    }

    private companion object {
        const val FRIEND = "+15550200001"
        const val FRIEND_RAW_ID = 70L
    }
}
