package com.zegoggles.smssync

import android.util.Log
import com.zegoggles.smssync.preferences.Preferences
import com.zegoggles.smssync.preferences.SecretStore
import com.zegoggles.smssync.scheduler.BackupScheduler
import com.zegoggles.smssync.service.BackupType
import com.zegoggles.smssync.service.exception.EncryptionDegradedException
import com.zegoggles.smssync.service.state.BackupState
import com.zegoggles.smssync.service.state.SmsSyncState
import com.zegoggles.smssync.service.state.SyncStateRepository
import java.util.concurrent.Executor

/**
 * BUG-048: what a start of the app does with the credential store (CNTR-MODERNIZATION-003, "The mark of an
 * unavailable store"). [App.onCreate] calls [run] on the migration's own thread.
 *
 * If the mark "the store could not be opened" was set before the migration and is gone after it, one step is
 * posted to the main thread. It registers the automatic backups that were refused while the mark was set, and
 * takes the encryption error off the screen. The settings event (App.rescheduleJobs) and the main screen's check
 * run on the main thread too, so each of them runs wholly before or wholly after the step: whichever comes last
 * finds the mark gone. The step calls no cancel of its own (at "Never" scheduleRegular() removes a leftover regular
 * backup, Rule 4a) and sends no settings event (CNTR-MODERNIZATION-004, Rule 4b).
 *
 * Known limit: a process that ends between the removal of the mark and the step registers nothing (BUG-043).
 */
class CredentialStoreStart(
    private val secretStore: SecretStore,
    private val preferences: Preferences,
    private val scheduler: BackupScheduler,
    private val repository: SyncStateRepository,
    private val mainThread: Executor
) {

    /** Runs the migration on the caller's thread, which must not be the main thread, and posts the step if it is due. */
    fun run() {
        val marked = secretStore.isEncryptionDegraded()
        try {
            preferences.migrate()
        } finally {
            if (marked && !secretStore.isEncryptionDegraded()) {
                mainThread.execute { storeOpensAgain() }
            }
        }
    }

    /** The step on the main thread. */
    private fun storeOpensAgain() {
        if (repository.state.value.exception is EncryptionDegradedException) {
            // Of type MANUAL, because the status row draws no state of a background type but an error, and the type of
            // BackupState() is UNKNOWN, which counts as one (StatusPreference.backupStateChanged).
            repository.emitState(BackupState(SmsSyncState.INITIAL, 0, 0, BackupType.MANUAL, null, null))
        }
        if (preferences.isAutoBackupEnabled) {
            scheduler.scheduleRegular()
            if (preferences.incomingTimeoutSecs > 0) {
                scheduler.scheduleContentTrigger()
            }
        }
        Log.i(App.TAG, "CredentialStoreStart: automatic backups registered again as the settings say")
    }
}
