package com.zegoggles.smssync.preferences

import android.content.ContentValues
import android.content.Context
import androidx.preference.PreferenceManager
import com.google.common.truth.Truth.assertThat
import com.zegoggles.smssync.mail.DataType
import com.zegoggles.smssync.service.CountingSharedPreferences
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.util.concurrent.TimeUnit

/** U-070: W, the record's key and text form, and the DataTypePreferences writes that keep it. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class SmsBackupWindowTest {

    private lateinit var context: Context
    private val wm = 1_700_000_000_000L
    private val w = SmsBackupWindow.LOOK_BACK_MS

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        context = RuntimeEnvironment.application
    }

    /** AC-4: W is 6 hours, 21,600,000 ms. */
    @Test
    fun ac4_lookBackIsSixHours() {
        assertThat(SmsBackupWindow.LOOK_BACK_MS).isEqualTo(21_600_000L)
        assertThat(SmsBackupWindow.LOOK_BACK_MS).isEqualTo(TimeUnit.HOURS.toMillis(6))
    }

    /**
     * The key: the date and a stable truncated SHA-256 of the length-prefixed fields, hashed as
     * UTF-16 code units (vectors computed independently, L21). Malformed text (unpaired
     * surrogates) and "?" give three different keys.
     */
    @Test
    fun entry_isTheDateAndAStableDigest_ofLengthPrefixedFields() {
        val d = "1700000000000"
        assertThat(SmsBackupWindow.entryOf(d, "+15550100001", "hello")).isEqualTo("1700000000000:d6a72b9c218f03eb")
        assertThat(SmsBackupWindow.entryOf(d, null, null)).isEqualTo("1700000000000:3706ccdcb316cbe4")
        assertThat(SmsBackupWindow.entryOf(d, "+15550100001", "héllo 😀")).isEqualTo("1700000000000:5588e89c715c32e9")
        assertThat(SmsBackupWindow.entryOf(d, "+1555010000", "1hello")).isEqualTo("1700000000000:49c3523d5656f055")
        assertThat(SmsBackupWindow.entryOf(d, "+15550100001", "\uD800")).isEqualTo("1700000000000:b237423d5ff1a2c6")
        assertThat(SmsBackupWindow.entryOf(d, "+15550100001", "\uD801")).isEqualTo("1700000000000:e636bc987e5e57c5")
        assertThat(SmsBackupWindow.entryOf(d, "+15550100001", "?")).isEqualTo("1700000000000:570e37f30ca551d2")
        assertThat(SmsBackupWindow.entryOf("not a date", "+15550100001", "hello")).isNull()
        assertThat(SmsBackupWindow.entryOf(null, "+15550100001", "hello")).isNull()
    }

    /** The text form round-trips, ignores malformed parts, prunes at or below watermark - W, and counts entries above. */
    @Test
    fun record_roundTrips_prunesAtOrBelowWatermarkMinusW_countsEntriesAbove() {
        val record = SmsBackupWindow.parse(null)
        listOf(wm - w, wm - w + 1, wm, wm + 5).forEach { record.add(SmsBackupWindow.entryOf(it.toString(), "+1", "x")!!) }
        val text = SmsBackupWindow.serialise(record)!!
        assertThat(SmsBackupWindow.parse(text)).containsExactlyElementsIn(record).inOrder()
        assertThat(SmsBackupWindow.parse("$text,garbage,12:short")).containsExactlyElementsIn(record)
        SmsBackupWindow.prune(record, wm)
        assertThat(record.map { SmsBackupWindow.dateOf(it) }).containsExactly(wm - w + 1, wm, wm + 5).inOrder()
        assertThat(SmsBackupWindow.countAbove(record, wm)).isEqualTo(1)
        assertThat(SmsBackupWindow.serialise(SmsBackupWindow.parse(""))).isNull()
    }

    /**
     * AC-10, AC-11: the SMS write after an append is max(stored, confirmed), adds the row, and is
     * one commit carrying watermark and record; over a watermark with no marker (an upgrade not
     * yet seeded) it does not write the marker; over no watermark (a first backup) it does.
     */
    @Test
    fun afterAppend_sms_maxOfStoredAndConfirmed_oneCommit_markerOnlyWhenSafe() {
        val counting = CountingSharedPreferences(PreferenceManager.getDefaultSharedPreferences(context))
        val prefs = Preferences(context, counting).dataTypePreferences
        prefs.setMaxSyncedDate(DataType.SMS, 9_000L)
        counting.commits.clear()
        prefs.setMaxSyncedDateAfterAppend(DataType.SMS, 5_000L, listOf(mapOf("date" to "5000", "address" to "+1", "body" to "x")))
        assertThat(prefs.getMaxSyncedDate(DataType.SMS)).isEqualTo(9_000L)
        assertThat(prefs.getSmsBackupRecord()).containsExactly(SmsBackupWindow.entryOf("5000", "+1", "x"))
        assertThat(prefs.hasSmsBackupRecordMarker()).isFalse()
        assertThat(counting.commits).hasSize(1)
        assertThat(counting.commits.single()).containsAtLeast(DataType.SMS.maxSyncedPreference, SmsBackupWindow.RECORD_KEY)

        prefs.clearLastSyncData()
        prefs.setMaxSyncedDateAfterAppend(DataType.SMS, 100L, emptyList())
        assertThat(prefs.hasSmsBackupRecordMarker()).isTrue()
        assertThat(prefs.getMaxSyncedDate(DataType.SMS)).isEqualTo(100L)
    }

    /** AC-13: Reset and account removal (clearLastSyncData) remove the watermarks, the record and the marker. */
    @Test
    fun clearLastSyncData_removesTheRecordAndTheMarker() {
        val prefs = Preferences(context).dataTypePreferences
        prefs.setMaxSyncedDateAfterAppend(DataType.SMS, wm, listOf(mapOf("date" to wm.toString(), "address" to "+1", "body" to "x")))
        assertThat(prefs.getSmsBackupRecord()).hasSize(1)
        assertThat(prefs.hasSmsBackupRecordMarker()).isTrue()
        prefs.clearLastSyncData()
        assertThat(prefs.getSmsBackupRecord()).isEmpty()
        assertThat(prefs.hasSmsBackupRecordMarker()).isFalse()
        assertThat(Preferences(context).isFirstBackup).isTrue()
    }

    /** AC-14: the restore write records only rows the window can reach, and writes neither watermark nor marker. */
    @Test
    fun recordRestoredSms_recordsOnlyRowsTheWindowCanReach() {
        val prefs = Preferences(context).dataTypePreferences
        prefs.setMaxSyncedDate(DataType.SMS, wm)
        fun values(date: Long) = ContentValues().apply { put("date", date); put("address", "+1"); put("body", "r$date"); put("type", 1) }
        prefs.recordRestoredSms(values(wm - w - 1))
        prefs.recordRestoredSms(values(wm - w + 1))
        prefs.recordRestoredSms(values(wm + 3_600_000L))
        assertThat(prefs.getSmsBackupRecord().map { SmsBackupWindow.dateOf(it) }).containsExactly(wm - w + 1, wm + 3_600_000L).inOrder()
        assertThat(prefs.getMaxSyncedDate(DataType.SMS)).isEqualTo(wm)
        assertThat(prefs.hasSmsBackupRecordMarker()).isFalse()
    }
}
