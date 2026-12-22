package com.zegoggles.smssync.service

import androidx.preference.PreferenceManager
import com.google.common.truth.Truth.assertThat
import com.zegoggles.smssync.preferences.SmsBackupWindow
import com.zegoggles.smssync.service.SmsFixture.HOUR
import com.zegoggles.smssync.service.SmsFixture.W_MS
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** U-070 AC-20 (REQ AC-23): the record is bounded by the window, not by the age of the install. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class SmsBackupRecordSizeTest {

    /** 200 backups of 50 SMS each, in date order, each group more than W after the one before. */
    @Test
    fun ac20_twoHundredBackupsOfFifty_recordAfterThe200thNoLargerThanAfterThe2nd() {
        @Suppress("DEPRECATION")
        val h = LateSmsHarness(RuntimeEnvironment.application)
        val transport = RecordingTransport()
        val raw = PreferenceManager.getDefaultSharedPreferences(h.context)
        val t0 = 1_700_000_000_000L
        var countAfter2 = -1
        var lengthAfter2 = -1
        for (run in 1..200) {
            val groupStart = t0 + (run - 1) * (W_MS + HOUR)
            for (i in 0 until 50) {
                h.sms.add(groupStart + i * 1000L, "+1555${run.toString().padStart(3, '0')}${i.toString().padStart(4, '0')}", "run $run message $i")
            }
            h.backup(transport)
            val count = h.dataTypePreferences.getSmsBackupRecord().size
            val length = raw.getString(SmsBackupWindow.RECORD_KEY, "")!!.length
            if (run == 2) { countAfter2 = count; lengthAfter2 = length }
            if (run == 200) {
                assertThat(count).isAtMost(countAfter2)
                assertThat(length).isAtMost(lengthAfter2)
            }
        }
        assertThat(countAfter2).isEqualTo(50)
        assertThat(transport.appended).hasSize(200 * 50)
        assertThat(transport.appended.map { it.smsId }).containsNoDuplicates()
    }
}
