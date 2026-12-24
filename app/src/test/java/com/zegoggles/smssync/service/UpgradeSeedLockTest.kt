package com.zegoggles.smssync.service

import android.content.SharedPreferences
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.mail.DataType
import com.zegoggles.smssync.preferences.Preferences
import com.zegoggles.smssync.preferences.SmsBackupWindow
import com.zegoggles.smssync.service.SmsFixture.D
import com.zegoggles.smssync.service.SmsFixture.HOUR
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * U-082 (BUG-031, item 2 d): the upgrade seeding looks for the marker again after its query, and no
 * other backup can write between that look and the seeding's own write. SmsProviderFaultsTest shows
 * the look itself, with both backups on one thread; here the second backup is a second thread.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class UpgradeSeedLockTest {

    /** Preferences that call [afterLook] once the marker was looked for, before the app gets the answer. */
    private class WatchedPreferences(private val stored: SharedPreferences, private val afterLook: () -> Unit) :
        SharedPreferences by stored {
        override fun contains(key: String?): Boolean {
            val there = stored.contains(key)
            if (key == SmsBackupWindow.MARKER_KEY) afterLook()
            return there
        }
    }

    /**
     * Looks at [writer] every 10 ms until it has ended, or has waited for a lock at 50 looks in a row,
     * for 10 s at most. BLOCKED is the state of a thread that waits for a synchronized block, as the
     * record's lock is one; 50 in a row, because a thread can be BLOCKED for a moment elsewhere, for
     * example while a class is loaded. A writer that comes too late is not taken for one kept out.
     */
    private fun arrival(writer: Thread): String {
        var blocked = 0
        repeat(1_000) {
            when (writer.state) {
                Thread.State.TERMINATED -> return "has written"
                Thread.State.BLOCKED -> if (++blocked == 50) return "waits"
                else -> blocked = 0
            }
            Thread.sleep(10)
        }
        return "has not arrived"
    }

    /**
     * The other backup starts to write at the first look after the seed query. It must arrive at the
     * record's lock and be kept waiting there, and it must finish after the seeding.
     */
    @Test
    fun markerLookedForAgain_anotherBackupsWriteWaitsForTheSeeding() {
        @Suppress("DEPRECATION")
        val context = RuntimeEnvironment.application
        val stored = InMemorySharedPreferences()
        val other = Preferences(context, stored).dataTypePreferences
        other.setMaxSyncedDate(DataType.SMS, D)
        var queried = false
        val sms = ProviderDouble(DataType.SMS).apply {
            add(D - HOUR, "+15550200001", "visible at the upgrade")
            beforeQuery = { queried = true }
        }
        registerProvider(context, "sms", sms)

        val otherBackup = Thread { other.seedSmsBackupRecord(emptyList()) }.apply { isDaemon = true }
        var write = "not started, no second look"
        val watched = WatchedPreferences(stored) {
            if (queried && otherBackup.state == Thread.State.NEW) {
                otherBackup.start()
                write = arrival(otherBackup)
            }
        }
        val upgraded = Preferences(context, watched).dataTypePreferences
        BackupItemsFetcher(context.contentResolver, BackupQueryBuilder(upgraded)).getItemsForDataType(DataType.SMS, null, -1).close()

        assertWithMessage("the other backup's write at the second look for the marker").that(write).isEqualTo("waits")
        otherBackup.join(10_000)
        assertWithMessage("the other backup ends after the seeding").that(otherBackup.isAlive).isFalse()
        assertThat(upgraded.hasSmsBackupRecordMarker()).isTrue()
        assertWithMessage("entries of the seeding").that(upgraded.getSmsBackupRecord()).hasSize(1)
    }
}
