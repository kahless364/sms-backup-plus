package com.zegoggles.smssync

import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.os.Looper
import androidx.preference.PreferenceManager
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.preferences.DataTypePreferences
import com.zegoggles.smssync.preferences.Preferences
import com.zegoggles.smssync.scheduler.BackupScheduler
import com.zegoggles.smssync.service.BackupFailureNotice
import com.zegoggles.smssync.service.state.SyncEvent
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * U-089 (AC-3 (c)): what the settings event does to a stretch of failed automatic backups. This is the real App,
 * as in AppSettingsEventTest: Robolectric creates it, Hilt injects it, and its onCreate() subscribes to the event
 * on the main thread; only its scheduler is replaced. The stretch and its notification are put in place as
 * BackupFailureNotice leaves them, under the id it uses.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class FailureNoticeSwitchOffTest {

    private lateinit var app: App
    private lateinit var store: DataTypePreferences
    private lateinit var manager: NotificationManager

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        app = RuntimeEnvironment.application as App
        app.scheduler = Mockito.mock(BackupScheduler::class.java)
        store = Preferences(app).dataTypePreferences
        manager = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        store.setFailingSince(SINCE)
        store.setFailureNotified()
        manager.notify(BackupFailureNotice.NOTIFICATION_ID, Notification.Builder(app, App.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification).setContentTitle("a shown notification").build())
    }

    @Test
    fun settingsEvent_autoBackupOff_forgetsTheStretch_andRemovesTheNotification() {
        setAutoBackup(false)
        handleTheSettingsEvent()
        assertWithMessage("notifications and stretch after the settings event with auto backup off").that(state())
            .isEqualTo("shown=0 since=${DataTypePreferences.NO_TIME} told=false")
    }

    /** Guard: a settings event while auto backup is on (another setting changed, or the app was updated) forgets nothing. */
    @Test
    fun settingsEvent_autoBackupOn_keepsTheStretch() {
        setAutoBackup(true)
        handleTheSettingsEvent()
        assertWithMessage("notifications and stretch after the settings event with auto backup on").that(state())
            .isEqualTo("shown=1 since=$SINCE told=true")
    }

    private fun state() = "shown=${shadowOf(manager).size()} since=${store.failingSince} told=${store.isFailureNotified}"

    private fun setAutoBackup(on: Boolean) {
        PreferenceManager.getDefaultSharedPreferences(app).edit().putBoolean("enable_auto_sync", on).commit()
    }

    private fun handleTheSettingsEvent() {
        check(App.syncStateRepository().tryEmitEvent(SyncEvent.AutoBackupSettingsChanged)) { "fixture: the event was not accepted" }
        shadowOf(Looper.getMainLooper()).idle()
    }

    private companion object {
        const val SINCE = 1_800_000_000_000L
    }
}
