package com.zegoggles.smssync.service

import org.robolectric.shadows.ShadowLog

/**
 * U-074 (BUG-024): the entries written with the app's log tag (SMSBackup+, the tag of both
 * workers and of WorkManagerCancelCollector) at exactly [priority] (android.util.Log.ERROR,
 * WARN, INFO, ...), in the order they were written. The tests call ShadowLog.clear() first.
 * Left out: the credential migration's own warning. App.onCreate runs that migration on a
 * background thread for every test, and without AndroidKeyStore (Robolectric) it writes one
 * warning at any moment, also after ShadowLog.clear(); it is not part of the run under test.
 */
internal fun workerLogs(priority: Int): List<ShadowLog.LogItem> =
    ShadowLog.getLogsForTag(BackupWorker.TAG).filter {
        it.type == priority && it.msg?.startsWith("EncryptedPrefsSecretStore.migrateFromPlaintext():") != true
    }
