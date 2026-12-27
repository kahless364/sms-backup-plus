# BUG-048: the faults, as exact texts

Read by `bug048.py` beside this file; the form is explained there. Each fault is put in alone, on the complete change, and taken out again. F-1 to F-8 are the bug record's, F-22 to F-28 answer the plan gates; F-0 is the start as it is before the fix and serves the red run only. The names after "Must fail" are those that failed in the planner's run outside Gradle.

#### F-0 `app/src/main/java/com/zegoggles/smssync/CredentialStoreStart.kt` Not a fault of its own: the start as it is at HEAD, for the red run only
Must fail: `appOnCreate_runsTheStart`, `marker_andMark_storeOpenAlreadyInTheObject_theMarkGoes`, `marker_andMark_storeOpens_theMarkGoes`, `marker_oldEntriesTheStoreHolds_areRemoved_andTheStoreWins`, `marker_oldEntriesTheStoreLacksOrCannotDecrypt_stay_andTheMarkGoes`, `migration_writesTheStoreFirst_andNoMarkIfNoneIsSet`, `noMarker_aValueInTheStoreIsKept_andTheOldEntryGoes`, `nothingRegistered_bothAreRegistered`, `oneLineForTheOldEntries_andOneForTheMark`, `oneScheduleIsNever_onlyTheOtherIsRegistered`, `openingFails_markSetAlready_isNotWrittenAgain`, `settingsEvent_afterTheMarkHasGone_beforeTheStep_bothAreRegistered`, `settingsEvent_afterTheStep_bothAreRegistered`, `settingsEvent_beforeTheMarkGoes_bothAreRegistered`, `settingsEvent_whileTheMarkGoes_bothAreRegistered`, `theEncryptionErrorOnTheScreen_goesWithTheMark`, `theMarkHasGone_backupsAndRestoreAreEnqueuedAgain`, `theMigrationThrowsAfterTheMarkHasGone_bothAreRegistered`, `theStep_runsOnTheMainThread_makesTwoCalls_andSendsNoEvent`
~~~diff
@@
     fun run() {
-        val marked = secretStore.isEncryptionDegraded()
-        try {
-            preferences.migrate()
+        preferences.migrate()
-        } finally {
-            if (marked && !secretStore.isEncryptionDegraded()) {
-                mainThread.execute { storeOpensAgain() }
-            }
-        }
     }
~~~

#### F-1 `app/src/main/java/com/zegoggles/smssync/preferences/EncryptedPrefsSecretStore.java` the mark is taken away only at the second early return; the first is put back
Must fail: `marker_andMark_storeOpenAlreadyInTheObject_theMarkGoes`
~~~diff
@@
     public void migrateFromPlaintext() {
+        if (encrypted != null && encrypted.contains(MIGRATION_COMPLETE_KEY)) {
+            return;
+        }
         // Step 2: Read legacy plaintext values into memory using a raw SharedPreferences
~~~

#### F-2a `app/src/main/java/com/zegoggles/smssync/preferences/EncryptedPrefsSecretStore.java` the mark is taken away after a failed opening
Must fail: `marker_andMark_storeOpens_theMarkGoes`, `notMarkedBefore_orStillMarked_theSchedulerIsNotCalled`, `openingFailsAtThreeStarts_noOldEntries_markStays_fileUnchanged`, `openingFailsAtThreeStarts_oldEntries_markStays_fileUnchanged`, `openingFails_markSetAlready_isNotWrittenAgain`, `theMarkStays_theErrorStays`, `theStoreNeverOpens_everythingStaysRefused`
~~~diff
@@
                     + "Credentials remain in plaintext. Will retry on next launch. Cause: " + e.getMessage());
-            if (!isEncryptionDegraded()) {
-                setEncryptionDegraded(true);
+            setEncryptionDegraded(false);
-            }
             return;
~~~

#### F-2b `app/src/main/java/com/zegoggles/smssync/preferences/EncryptedPrefsSecretStore.java` the mark is taken away before the opening
Must fail: `noMarker_mark_oldEntries_areMigrated_andTheMarkGoes`, `oneLineForTheOldEntries_andOneForTheMark`, `openingFails_markSetAlready_isNotWrittenAgain`
~~~diff
@@
     public void migrateFromPlaintext() {
+        removeTheMark();
         // Step 2: Read legacy plaintext values into memory using a raw SharedPreferences
~~~

#### F-3 `app/src/main/java/com/zegoggles/smssync/CredentialStoreStart.kt` the registration is left out
Must fail: `appOnCreate_runsTheStart`, `nothingRegistered_bothAreRegistered`, `oneScheduleIsNever_onlyTheOtherIsRegistered`, `settingsEvent_beforeTheMarkGoes_bothAreRegistered`, `settingsEvent_whileTheMarkGoes_bothAreRegistered`, `theMigrationThrowsAfterTheMarkHasGone_bothAreRegistered`, `theStep_runsOnTheMainThread_makesTwoCalls_andSendsNoEvent`
~~~diff
@@
-        }
-        if (preferences.isAutoBackupEnabled) {
-            scheduler.scheduleRegular()
-            if (preferences.incomingTimeoutSecs > 0) {
-                scheduler.scheduleContentTrigger()
-            }
         }
         Log.i(App.TAG, "CredentialStoreStart: automatic backups registered again as the settings say")
~~~

#### F-4 `app/src/main/java/com/zegoggles/smssync/CredentialStoreStart.kt` the registration goes through `cancelAll()`
Must fail: `bothStillRegistered_keepTheirIds`, `theStep_runsOnTheMainThread_makesTwoCalls_andSendsNoEvent`
~~~diff
@@
         if (preferences.isAutoBackupEnabled) {
+            scheduler.cancelAll()
             scheduler.scheduleRegular()
~~~

#### F-5 `app/src/main/java/com/zegoggles/smssync/preferences/EncryptedPrefsSecretStore.java` old entries are removed without asking the store
Must fail: `marker_oldEntriesTheStoreLacksOrCannotDecrypt_stay_andTheMarkGoes`
~~~diff
@@
         for (String name : new String[] {"login_password", "oauth2_token", "oauth2_refresh_token"}) {
-            if (legacy.contains(name) && get(name) != null) {
+            if (legacy.contains(name)) {
                 editor.remove(name);
~~~

#### F-6 `app/src/main/java/com/zegoggles/smssync/preferences/EncryptedPrefsSecretStore.java` the migration overwrites the password that the store holds
Must fail: `noMarker_aValueInTheStoreIsKept_andTheOldEntryGoes`
~~~diff
@@
         SharedPreferences.Editor editor = enc.edit();
-        if (pw != null && get("login_password") == null) editor.putString("login_password", pw);
+        if (pw != null) editor.putString("login_password", pw);
         if (at != null && get("oauth2_token") == null) editor.putString("oauth2_token", at);
~~~

#### F-7a `app/src/main/java/com/zegoggles/smssync/preferences/EncryptedPrefsSecretStore.java` the mark is written at every failed start
Must fail: `openingFails_markSetAlready_isNotWrittenAgain`
~~~diff
@@
                     + "Credentials remain in plaintext. Will retry on next launch. Cause: " + e.getMessage());
-            if (!isEncryptionDegraded()) {
-                setEncryptionDegraded(true);
+            setEncryptionDegraded(true);
-            }
             return;
~~~

#### F-7b `app/src/main/java/com/zegoggles/smssync/preferences/EncryptedPrefsSecretStore.java` the mark is written at every good start
Must fail: `marker_noMark_noOldEntries_nothingIsWritten`, `migration_writesTheStoreFirst_andNoMarkIfNoneIsSet`, `oneLineForTheOldEntries_andOneForTheMark`
~~~diff
@@
     private void removeTheMark() {
-        if (isEncryptionDegraded()) {
+        {
             setEncryptionDegraded(false);
~~~

#### F-8 `app/src/main/java/com/zegoggles/smssync/CredentialStoreStart.kt` the step runs, and takes the error off the screen, while the mark stays
Must fail: `notMarkedBefore_orStillMarked_theSchedulerIsNotCalled`, `theMarkStays_theErrorStays`
~~~diff
@@
         } finally {
-            if (marked && !secretStore.isEncryptionDegraded()) {
+            if (marked) {
                 mainThread.execute { storeOpensAgain() }
~~~

#### F-9 `app/src/main/java/com/zegoggles/smssync/preferences/EncryptedPrefsSecretStore.java` the old entries go before the store's commit
Must fail: `migration_writesTheStoreFirst_andNoMarkIfNoneIsSet`, `noMarker_mark_oldEntries_areMigrated_andTheMarkGoes`
~~~diff
@@
         editor.putString(MIGRATION_COMPLETE_KEY, "1");
+        legacy.edit().remove("login_password").remove("oauth2_token").remove("oauth2_refresh_token").commit();
         editor.commit();  // synchronous durability barrier — MUST be commit(), not apply()
~~~

#### F-10 `app/src/main/java/com/zegoggles/smssync/CredentialStoreStart.kt` the step runs on the migration's thread
Must fail: `appOnCreate_runsTheStart`, `autoBackupOff_nothingIsRegistered`, `theStep_runsOnTheMainThread_makesTwoCalls_andSendsNoEvent`
~~~diff
@@
             if (marked && !secretStore.isEncryptionDegraded()) {
-                mainThread.execute { storeOpensAgain() }
+                storeOpensAgain()
             }
~~~

#### F-11 `app/src/main/java/com/zegoggles/smssync/CredentialStoreStart.kt` an exception of the migration skips the step
Must fail: `theMigrationThrowsAfterTheMarkHasGone_bothAreRegistered`
~~~diff
@@
         val marked = secretStore.isEncryptionDegraded()
-        try {
-            preferences.migrate()
+        preferences.migrate()
-        } finally {
-            if (marked && !secretStore.isEncryptionDegraded()) {
+        if (marked && !secretStore.isEncryptionDegraded()) {
-                mainThread.execute { storeOpensAgain() }
+            mainThread.execute { storeOpensAgain() }
-            }
         }
~~~

#### F-12 `app/src/main/java/com/zegoggles/smssync/CredentialStoreStart.kt` the step sends the settings event (IC-4)
Must fail: `bothStillRegistered_keepTheirIds`, `theStep_runsOnTheMainThread_makesTwoCalls_andSendsNoEvent`
~~~diff
@@
         }
+        repository.tryEmitEvent(com.zegoggles.smssync.service.state.SyncEvent.AutoBackupSettingsChanged)
-        if (preferences.isAutoBackupEnabled) {
-            scheduler.scheduleRegular()
-            if (preferences.incomingTimeoutSecs > 0) {
-                scheduler.scheduleContentTrigger()
-            }
-        }
         Log.i(App.TAG, "CredentialStoreStart: automatic backups registered again as the settings say")
~~~

#### F-13 `app/src/main/java/com/zegoggles/smssync/App.java` `App.onCreate` does not call the start (IC-2)
Must fail: `appOnCreate_runsTheStart`
~~~diff
@@
                     // on a background I/O thread — NOT the main thread (AC-3).
-                    credentialStoreStart.run();
+                    preferences.migrate();
                 } finally {
~~~

#### F-14 `app/src/main/java/com/zegoggles/smssync/CredentialStoreStart.kt` the trigger is registered at the incoming schedule "Never"
Must fail: `oneScheduleIsNever_onlyTheOtherIsRegistered`
~~~diff
@@
             scheduler.scheduleRegular()
-            if (preferences.incomingTimeoutSecs > 0) {
+            if (true) {
                 scheduler.scheduleContentTrigger()
~~~

#### F-15 `app/src/main/java/com/zegoggles/smssync/CredentialStoreStart.kt` the setting "auto backup" is not asked
Must fail: `autoBackupOff_nothingIsRegistered`
~~~diff
@@
         }
-        if (preferences.isAutoBackupEnabled) {
+        if (true) {
             scheduler.scheduleRegular()
~~~

#### F-16 `app/src/main/java/com/zegoggles/smssync/CredentialStoreStart.kt` any state on the screen is replaced
Must fail: `anotherStateOnTheScreen_isNotReplaced`
~~~diff
@@
     private fun storeOpensAgain() {
-        if (repository.state.value.exception is EncryptionDegradedException) {
+        if (true) {
             // Of type MANUAL, because the status row draws no state of a background type but an error, and the type of
~~~

#### F-17 `app/src/main/java/com/zegoggles/smssync/preferences/EncryptedPrefsSecretStore.java` a completed migration leaves the mark
Must fail: `noMarker_aValueInTheStoreIsKept_andTheOldEntryGoes`, `noMarker_mark_oldEntries_areMigrated_andTheMarkGoes`
~~~diff
@@
         // U-040 (BUG-008): the store opened — remove the mark that an earlier start has set.
-        removeTheMark();

~~~

#### F-18 `app/src/main/java/com/zegoggles/smssync/preferences/EncryptedPrefsSecretStore.java` the mark has another key (IC-3)
Must fail: `appOnCreate_runsTheStart`, `noMarker_mark_oldEntries_areMigrated_andTheMarkGoes`, `nothingRegistered_bothAreRegistered`, `oneLineForTheOldEntries_andOneForTheMark`, `oneScheduleIsNever_onlyTheOtherIsRegistered`, `openingFails_markSetAlready_isNotWrittenAgain`, `settingsEvent_beforeTheMarkGoes_bothAreRegistered`, `theEncryptionErrorOnTheScreen_goesWithTheMark`, `theMarkHasGone_backupsAndRestoreAreEnqueuedAgain`, `theMarkStays_theErrorStays`, `theMigrationThrowsAfterTheMarkHasGone_bothAreRegistered`, `theStep_runsOnTheMainThread_makesTwoCalls_andSendsNoEvent`
~~~diff
@@
      */
-    static final String ENCRYPTION_DEGRADED_KEY = "__secretstore_encryption_degraded__";
+    static final String ENCRYPTION_DEGRADED_KEY = "__secretstore_unavailable__";

~~~

#### F-19 `app/src/main/java/com/zegoggles/smssync/preferences/EncryptedPrefsSecretStore.java` nothing removes the old entries beside the marker
Must fail: `marker_oldEntriesTheStoreHolds_areRemoved_andTheStoreWins`, `marker_oldEntriesTheStoreLacksOrCannotDecrypt_stay_andTheMarkGoes`, `oneLineForTheOldEntries_andOneForTheMark`
~~~diff
@@
         if (enc.contains(MIGRATION_COMPLETE_KEY)) {
-            removeOldEntriesHeldByTheStore(legacy);
             removeTheMark();
~~~

#### F-20 `app/src/main/java/com/zegoggles/smssync/CredentialStoreStart.kt` the step runs at every start that opens the store
Must fail: `notMarkedBefore_orStillMarked_theSchedulerIsNotCalled`
~~~diff
@@
         } finally {
-            if (marked && !secretStore.isEncryptionDegraded()) {
+            if (!secretStore.isEncryptionDegraded()) {
                 mainThread.execute { storeOpensAgain() }
~~~

#### F-21 `app/src/main/java/com/zegoggles/smssync/preferences/EncryptedPrefsSecretStore.java` beside the marker the mark is not taken away (the defect itself)
Must fail: `marker_andMark_storeOpenAlreadyInTheObject_theMarkGoes`, `marker_andMark_storeOpens_theMarkGoes`, `marker_oldEntriesTheStoreLacksOrCannotDecrypt_stay_andTheMarkGoes`, `nothingRegistered_bothAreRegistered`, `oneLineForTheOldEntries_andOneForTheMark`, `oneScheduleIsNever_onlyTheOtherIsRegistered`, `settingsEvent_afterTheMarkHasGone_beforeTheStep_bothAreRegistered`, `settingsEvent_afterTheStep_bothAreRegistered`, `settingsEvent_beforeTheMarkGoes_bothAreRegistered`, `settingsEvent_whileTheMarkGoes_bothAreRegistered`, `theEncryptionErrorOnTheScreen_goesWithTheMark`, `theMarkHasGone_backupsAndRestoreAreEnqueuedAgain`, `theMigrationThrowsAfterTheMarkHasGone_bothAreRegistered`, `theStep_runsOnTheMainThread_makesTwoCalls_andSendsNoEvent`
~~~diff
@@
             removeOldEntriesHeldByTheStore(legacy);
-            removeTheMark();
             return;
~~~

#### F-22 `app/src/main/java/com/zegoggles/smssync/CredentialStoreStart.kt` the idle state has no type, so the status row does not draw it (M-1)
Must fail: `theEncryptionErrorOnTheScreen_goesWithTheMark`
~~~diff
@@
             // BackupState() is UNKNOWN, which counts as one (StatusPreference.backupStateChanged).
-            repository.emitState(BackupState(SmsSyncState.INITIAL, 0, 0, BackupType.MANUAL, null, null))
+            repository.emitState(BackupState())
         }
~~~

#### F-23 `app/src/main/java/com/zegoggles/smssync/preferences/EncryptedPrefsSecretStore.java` the migration overwrites the refresh token
Must fail: `noMarker_aValueInTheStoreIsKept_andTheOldEntryGoes`
~~~diff
@@
         if (at != null && get("oauth2_token") == null) editor.putString("oauth2_token", at);
-        if (rt != null && get("oauth2_refresh_token") == null) editor.putString("oauth2_refresh_token", rt);
+        if (rt != null) editor.putString("oauth2_refresh_token", rt);
         editor.putString(MIGRATION_COMPLETE_KEY, "1");
~~~

#### F-24 `app/src/main/java/com/zegoggles/smssync/preferences/EncryptedPrefsSecretStore.java` the mark goes before the store's commit
Must fail: `noMarker_mark_oldEntries_areMigrated_andTheMarkGoes`
~~~diff
@@
         editor.putString(MIGRATION_COMPLETE_KEY, "1");
+        removeTheMark();
         editor.commit();  // synchronous durability barrier — MUST be commit(), not apply()
~~~

#### F-25 `app/src/main/java/com/zegoggles/smssync/App.java` `App` hands over an executor that runs at once
Must fail: `appOnCreate_runsTheStart`
~~~diff
@@
         final CredentialStoreStart credentialStoreStart = new CredentialStoreStart(
-            secretStore, preferences, scheduler, syncStateRepository, ContextCompat.getMainExecutor(this));
+            secretStore, preferences, scheduler, syncStateRepository, Runnable::run);
         CredentialMigrationGate.prepare();
~~~

#### F-26 `app/src/main/java/com/zegoggles/smssync/App.java` `App` runs the start on the main thread
Must fail: `appOnCreate_runsTheStart`
~~~diff
@@
         CredentialMigrationGate.prepare();
+        credentialStoreStart.run();
         final ExecutorService migrationExecutor = Executors.newSingleThreadExecutor();
@@
                     // on a background I/O thread — NOT the main thread (AC-3).
-                    credentialStoreStart.run();
                 } finally {
~~~

#### F-27 `app/src/main/java/com/zegoggles/smssync/CredentialStoreStart.kt` the setting "auto backup" is read before the migration
Must fail: `autoBackupOff_nothingIsRegistered`
~~~diff
@@
     fun run() {
+        val auto = preferences.isAutoBackupEnabled
         val marked = secretStore.isEncryptionDegraded()
@@
             if (marked && !secretStore.isEncryptionDegraded()) {
-                mainThread.execute { storeOpensAgain() }
+                mainThread.execute { storeOpensAgain(auto) }
             }
@@
     /** The step on the main thread. */
-    private fun storeOpensAgain() {
+    private fun storeOpensAgain(auto: Boolean) {
         if (repository.state.value.exception is EncryptionDegradedException) {
@@
         }
-        if (preferences.isAutoBackupEnabled) {
+        if (auto) {
             scheduler.scheduleRegular()
~~~

#### F-28 `app/src/main/java/com/zegoggles/smssync/App.java` `App` signals the gate before the start runs
Must fail: `appOnCreate_runsTheStart`
~~~diff
@@
                     // on a background I/O thread — NOT the main thread (AC-3).
+                    CredentialMigrationGate.signalComplete();
                     credentialStoreStart.run();
~~~
