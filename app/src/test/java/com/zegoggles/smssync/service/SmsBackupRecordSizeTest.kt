package com.zegoggles.smssync.service

import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.preferences.Preferences
import com.zegoggles.smssync.preferences.SmsBackupWindow
import com.zegoggles.smssync.service.SmsFixture.HOUR
import com.zegoggles.smssync.service.SmsFixture.W_MS
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * U-070 AC-20 (REQ AC-23): the record is bounded by the window, not by the age of the install.
 *
 * U-080: the worker's preferences are held in memory, so its 10,000 commits write no file. The
 * record must be read from that same object: [LateSmsHarness.dataTypePreferences] reads the real
 * file, where the record of these backups is not. Other U-070 tests cover the real file.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class SmsBackupRecordSizeTest {

    /**
     * 200 backups of 50 SMS each, in date order, each group more than W after the one before. Each
     * backup's first upload moves every earlier entry out of the window, so 50 entries remain.
     */
    @Test
    fun ac20_twoHundredBackupsOfFifty_recordAfterThe200thNoLargerThanAfterThe2nd() {
        @Suppress("DEPRECATION")
        val h = LateSmsHarness(RuntimeEnvironment.application)
        val memory = InMemorySharedPreferences()
        val stored = Preferences(h.context, memory).dataTypePreferences
        val transport = RecordingTransport()
        val t0 = 1_700_000_000_000L
        var countAfter2 = -1
        var lengthAfter2 = -1
        for (run in 1..200) {
            val groupStart = t0 + (run - 1) * (W_MS + HOUR)
            for (i in 0 until 50) {
                h.sms.add(groupStart + i * 1000L, "+1555${run.toString().padStart(3, '0')}${i.toString().padStart(4, '0')}", "run $run message $i")
            }
            h.backup(transport, sharedPreferences = memory)
            val count = stored.getSmsBackupRecord().size
            val length = memory.getString(SmsBackupWindow.RECORD_KEY, "")!!.length
            assertWithMessage("record entries after backup $run").that(count).isEqualTo(50)
            if (run == 2) { countAfter2 = count; lengthAfter2 = length }
            if (run > 2) {
                assertWithMessage("record entries after backup $run, limit: after backup 2").that(count).isAtMost(countAfter2)
                assertWithMessage("record length after backup $run, limit: after backup 2").that(length).isAtMost(lengthAfter2)
            }
        }
        assertThat(transport.appended).hasSize(200 * 50)
        assertThat(transport.appended.map { it.smsId }).containsNoDuplicates()
    }
}
