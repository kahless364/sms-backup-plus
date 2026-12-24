package com.zegoggles.smssync;

import android.content.ComponentName;
import android.os.Looper;
import androidx.preference.PreferenceManager;
import com.zegoggles.smssync.receiver.BootReceiver;
import com.zegoggles.smssync.scheduler.BackupScheduler;
import com.zegoggles.smssync.service.state.SyncEvent;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.List;
import java.util.stream.Collectors;

import static android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_DISABLED;
import static android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_ENABLED;
import static com.google.common.truth.Truth.assertWithMessage;
import static org.robolectric.Shadows.shadowOf;

/**
 * U-083 (AC-7; CNTR-MODERNIZATION-004 v5, Rule 4b): what App asks of the scheduler when the settings
 * event arrives. This is the real App: Robolectric creates it from the manifest, Hilt injects it, and its
 * onCreate() subscribes to the event on the main thread. Only its scheduler is replaced, through the
 * package-private injected field. The calls are compared by name and in order, so an extra call fails too.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 29)
public class AppSettingsEventTest {
    private App app;
    private BackupScheduler scheduler;

    @Before public void setUp() {
        app = (App) RuntimeEnvironment.application;
        scheduler = Mockito.mock(BackupScheduler.class);
        app.scheduler = scheduler;
    }

    @Test public void settingsEvent_autoBackupOff_cancelsOnlyWhatWaits() {
        store("enable_auto_sync", false);

        assertWithMessage("calls to the scheduler").that(callsAfterSettingsEvent())
            .containsExactly("cancelWaitingAutomatic");
        assertWithMessage("BootReceiver").that(bootReceiverState()).isEqualTo(COMPONENT_ENABLED_STATE_DISABLED);
    }

    /** Guard: with auto backup on, nothing changes. */
    @Test public void settingsEvent_autoBackupOn_cancelsAllAndSchedulesAgain() {
        store("enable_auto_sync", true);

        assertWithMessage("calls to the scheduler").that(callsAfterSettingsEvent())
            .containsExactly("cancelAll", "scheduleRegular", "scheduleContentTrigger").inOrder();
        assertWithMessage("BootReceiver").that(bootReceiverState()).isEqualTo(COMPONENT_ENABLED_STATE_ENABLED);

        PreferenceManager.getDefaultSharedPreferences(app).edit().putString("auto_backup_incoming_schedule", "-1").commit();
        assertWithMessage("calls to the scheduler, incoming schedule Never").that(callsAfterSettingsEvent())
            .containsExactly("cancelAll", "scheduleRegular").inOrder();
    }

    /** Guard: the condition is "above 0". The settings do not offer 0; "Never" is -1 (the test above). */
    @Test public void settingsEvent_autoBackupOn_incomingDelayZero_noContentTrigger() {
        store("enable_auto_sync", true);
        PreferenceManager.getDefaultSharedPreferences(app).edit().putString("auto_backup_incoming_schedule", "0").commit();

        assertWithMessage("calls to the scheduler, incoming delay 0").that(callsAfterSettingsEvent())
            .containsExactly("cancelAll", "scheduleRegular").inOrder();
    }

    /** Guard: App does not judge the regular schedule; "Never" is the scheduler's rule (Rule 4a). */
    @Test public void settingsEvent_autoBackupOn_regularNever_isLeftToTheScheduler() {
        store("enable_auto_sync", true);
        PreferenceManager.getDefaultSharedPreferences(app).edit().putString("auto_backup_schedule", "-1").commit();

        assertWithMessage("calls to the scheduler, regular schedule Never").that(callsAfterSettingsEvent())
            .containsExactly("cancelAll", "scheduleRegular", "scheduleContentTrigger").inOrder();
    }

    private void store(String key, boolean value) {
        PreferenceManager.getDefaultSharedPreferences(app).edit().putBoolean(key, value).commit();
    }

    private List<String> callsAfterSettingsEvent() {
        Mockito.clearInvocations(scheduler);
        assertWithMessage("the event is accepted")
            .that(App.syncStateRepository().tryEmitEvent(SyncEvent.AutoBackupSettingsChanged.INSTANCE)).isTrue();
        shadowOf(Looper.getMainLooper()).idle();
        return Mockito.mockingDetails(scheduler).getInvocations().stream()
            .map(invocation -> invocation.getMethod().getName()).collect(Collectors.toList());
    }

    private int bootReceiverState() {
        return app.getPackageManager().getComponentEnabledSetting(new ComponentName(app, BootReceiver.class));
    }
}
