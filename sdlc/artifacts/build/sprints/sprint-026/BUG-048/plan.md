---
artifact_type: plan
story_id: "BUG-048"
gate_id: "planning"
checkpoint: "planning"
verdict: "PASS"
agent: "Solution Architect"
timestamp: "2026-12-27T08:46:10-06:00"
iteration: 2   # corrected in place after the plan gates (ruling 258)
base_commit: "23431bf9"
contracts_verified:
  - CNTR-MODERNIZATION-003   # v1, approved, with CR-028 and CR-029 (blob 2dba3e03)
  - CNTR-MODERNIZATION-004   # v9, approved: Rules 4, 4a, 4b, Error Handling
  - CNTR-MODERNIZATION-005   # v1, approved, with CR-029 (blob 3f63ca50): a broadcast is refused while the mark is set
  - CNTR-MODERNIZATION-006   # approved (blob a89a49cf); CR-029 completes its producer row at the close
risks_identified: 7
---

# Implementation Plan: BUG-048 — One Failed Opening of the Credential Store No Longer Blocks Backups for Good

**In five lines.** (1) `migrateFromPlaintext()` keeps one early return. With the marker there it removes the old entries whose secret the store holds, and the mark. (2) Without the marker a value in the store wins over an old one. (3) A new small class, `CredentialStoreStart`, runs the migration on its thread and compares the mark before and after. (4) If the mark was set and has gone, one step is posted to the main thread: it replaces the encryption error by an idle state that the status row draws, and registers the regular backup and the trigger, as the settings say, without cancelling. (5) `App.onCreate` calls that class instead of `preferences.migrate()`.

**Numbers.** 29 new tests (1225 becomes **1254**): 19 red, 10 guards. 30 faults. 32 Gradle runs: 1 red, 1 full gate with lint, 30 faults.

**Words** as in the bug record: *store*, *opening*, *marker*, *mark*, *old entries*. *Step* = what is posted to the main thread. *Event* = the settings event. Paths beginning with `…` are under `app/src/main/java/com/zegoggles/smssync`. **Read** = by the planner at HEAD; **run** = outside Gradle, section 9.

## 1. What Is True at HEAD

The code is that of `19531d7c`, which the bug record cites (`git diff` over `app`, `k9mail-vendored` and the build files: empty). All read.

| # | Fact | Where |
|---|------|-------|
| 1 | Both early returns stand before any tidying up; the mark is removed only at the end of a migration | `…/preferences/EncryptedPrefsSecretStore.java:229-231`, `:267-269`, `:290` |
| 2 | The mark is written only by `migrateFromPlaintext()`, whose only caller in the app is `AuthPreferences.migrate()` (`:365`), called by `Preferences.migrate()` (`:293`), called by `App.onCreate` | search over `app/src/main`; `…/App.java:209` |
| 3 | `Preferences.migrate()` makes a new store object each time. **So the first early return (`:229`) is never reached in the app:** its field is still empty | `…/preferences/Preferences.java:294`, `AuthPreferences.java:134` |
| 4 | The scheduler and the view model hold another store object (`SecretModule`). Both read the mark from the same file through the application context, so in one process they see the same values, and a `commit()` that has returned is seen by both | `EncryptedPrefsSecretStore.java:317-321`; `…/di/SecretModule.kt:35` |
| 5 | **The event is handled on the main thread.** The collector runs on `Dispatchers.Main.immediate` and begins in `App.onCreate`. Its handler, `rescheduleJobs()`, has no other caller: with auto backup on `cancelAll()`, `scheduleRegular()`, then `scheduleContentTrigger()` if the incoming delay is above 0 | `…/FlowCollectHelper.kt:29`; `App.java:281-293`, `:372-381` |
| 6 | **The screen's check runs on the main thread:** its only caller is `MainActivity.onCreate`. `emitState` is called in `MainViewModel` only, from the screen's calls and from two collectors in `viewModelScope`, which is the main thread too | `…/activity/MainActivity.java:171`; `MainViewModel.kt:110`, `:134`, `:152`, `:170`, `:190`, `:209`, `:233` |
| 7 | Each of the two registrations reads the mark by itself. `scheduleContentTrigger()` does **not** ask whether auto backup is on; its callers must | `…/scheduler/WorkManagerScheduler.kt:187`, `:213-216` |
| 8 | WorkManager 2.12.0 hands cancels by name and unique periodic registrations to the same serial executor, so they take effect in the order of the calls | read in the library's compiled code: `CancelWorkRunnable.forName`, `WorkerUpdater.enqueueUniquelyNamedPeriodic` |
| 9 | `UPDATE` keeps the id of a registered entry | `WorkManagerScheduler.kt:310-316`; `WorkManagerSchedulerRegularBootTest` |
| 10 | The library encrypts the names of its entries, so old and encrypted entries stand side by side in one file | compiled code of `security-crypto` 1.1.0: `encryptKey` before `putString` and `remove` |
| 11 | `credentials_meta.xml` is **not** left out of Android's backup | `app/src/main/res/xml/backup_descriptor.xml` |
| 12 | **The status row draws no state of a background type except an error.** `BackupState()` is of type `UNKNOWN`, which counts as a background type; so the row would keep the encryption error | `…/activity/StatusPreference.java:236`; `BackupState.java:16-17`; `BackupType.java:37-39` |

**What differs from the bug record:**

1. **AC-7 is not a guard.** Its test fails at HEAD, because there not even the first old entry goes and the mark stays. It is counted as red.
2. **The first early return** has no effect in the app (fact 3). It is removed all the same, so that nothing can bring the defect back; one test holds it.
3. **AC-2 (d)** at a schedule "Never" and **AC-9**'s test are red in the form planned here, because each asserts more than the guard: that the *other* entry is registered; that a first migration writes no mark. The guarded part of each holds at HEAD.
4. **There is one more order:** the mark can go *while* the event is handled. Then the regular backup is refused and the trigger is not. It has its own test.
5. **More comments become untrue:** `AuthPreferences.java:363-364`, `CredentialMigrationGate.java:50-53` and `:118-119`, `MainViewModel.kt:126-128`, `SecretStore.java:65`, and the first sentence on `isEncryptionDegraded()` in `EncryptedPrefsSecretStore.java:296-297` and `SecretStore.java:72-73`. All are corrected. The comment at `EncryptedPrefsSecretStore.java:55` names the wrong file already today.

## 2. Design

### The start, event by event

| | Thread | What |
|---|---|---|
| 1 | main | `App.onCreate`: Hilt injects; `CredentialStoreStart` is made; the gate is prepared; the migration is handed to its own thread. WorkManager is initialised; the collector of the event begins |
| 2 | migration | Reads the mark ("before") |
| 3 | migration | `preferences.migrate()`. The store opens: old entries are tidied up or migrated, then the mark is removed by a `commit()` (**C**). Or it does not open: the mark is set, unless it is set already |
| 4 | migration | Reads the mark ("after"). Set before and gone now: the step is **posted** to the main thread, also if something later in `migrate()` has thrown |
| 5 | migration | The gate is signalled, as today |
| 6 | main | The step (**R**): if the screen's state carries the encryption error, it becomes `INITIAL` with the type `MANUAL` (fact 12). If auto backup is on: `scheduleRegular()`, and `scheduleContentTrigger()` if the incoming delay is above 0 |

### No order leaves the automatic backups unregistered (AC-2 b)

E = the handling of the event, S = the screen's check.

1. The step is posted after C has returned. So in R every reading of the mark says "not set".
2. E, S and R run on the main thread (facts 5 and 6). None begins before another has ended. C can fall into the middle of E or S.
3. **E before R,** wholly before C or overlapped by it: E has cancelled both and was refused one or both registrations. R comes later and registers both; WorkManager carries out E's cancels first (fact 8).
4. **E after R:** E is after C. It cancels both, and its own registrations are not refused.
5. So whichever of E and R is the last registers both. If only one of them runs, it does.
6. **Auto backup:** R reads the setting itself. If it is switched off after R, the event of that switch cancels what waits (Rule 4b), as today.
7. **The screen:** if S reads the mark before C, it shows the error before R begins, and R replaces it. If S reads it after C, it shows nothing. A tap on Backup, Skip or Restore is the same case. R reads the state and then writes it; nothing on another thread writes it in between (fact 6).
8. **`BootReceiver`** (main thread) only registers while auto backup is on (Rule 4). Before R it may be refused; after R it is an `UPDATE`.

### Who reads the state that the step publishes

All readers were searched. `INITIAL` of type `MANUAL` differs from `BackupState()` in one place only, the status row.

| Reader | What it does with it |
|---|---|
| Status row, `backupStateChanged` | Draws "idle" and sets both buttons to their default. With `BackupState()` it would return at once |
| Status row after a rotation | It first draws the saved picture, then the current state. A picture that still shows the error is overwritten by "idle"; with `BackupState()` it would stay (both run). The reverse side is R7 |
| Status row, `onBackup` and `onRestore`; `SmsDefaultRoleHelper.kt:148` | Ask only whether something runs: no |
| `MainActivity.onBackupStateChanged` (`:317`) | Asks the type, but acts only on a missing permission: nothing |
| `MainViewModel` | Never reads the state itself, it passes it on |

The filter in the row stays as it is. The workers and the notifications do not read the repository's state.

### If the process ends

| The process ends | What remains |
|---|---|
| before C, also after E | The mark. The next start does everything |
| after the old entries went, before C | The same |
| after C, before WorkManager has stored R's registrations | No mark, so no later start runs a step. **If E had cancelled both, or neither was registered before, none is registered** until the next settings change, app update or (regular backup only) restart: BUG-043, row g, the known limit in the contract. The window is that of one message on the main thread and one database write. It cannot be closed by registering first, because the mark refuses the registration |
| in the middle of E | As today, with or without a mark |

### Beside U-092 (built later)

U-092's look waits for the gate, which is signalled after the step is posted; it reads the mark after the migration and enqueues only `INCOMING`. The step touches only `REGULAR` and `CONTENT_TRIGGER`. So the order of the two does not matter, and neither has to know the other. If both a newly registered regular backup and an `INCOMING` are due, one waits for the other (Rule 9). In the lost window above, U-092's look at the next start still plans a backup for what waits. The tests here ask the scheduler that is given to the class, not all calls of `App.onCreate`, so U-092 need not change them.

### Decisions

- **`BackupState()` stays the first state of a process** (CNTR-MODERNIZATION-006, Rule 2); only the replacement of the error has a type.
- **The registration is not shared with `rescheduleJobs()`.** Four lines are alike; sharing them would touch the settings path for no gain.
- **The mark is read through the injected `SecretStore`;** the migration goes on through `Preferences.migrate()`. No new binding is needed.
- **`credentialMigration`**, a package-private field in `App`, lets a test wait for the end of the migration's thread instead of sleeping.
- **The log statement at `:259-261` stays,** although "Credentials remain in plaintext" is untrue after a finished migration (SC-2).

## 3. Exact Edits

**The developer types none of this.** `evidence/tools/bug048.py` reads the blocks out of this file, demands that each old text occurs exactly once, and keeps the line ends (the working copies have CRLF). In a hunk ` ` keeps a line, `-` removes it, `+` adds it.

#### E-1 `app/src/main/java/com/zegoggles/smssync/preferences/EncryptedPrefsSecretStore.java`

~~~diff
@@
      * store) when the encrypted store cannot be opened due to a Keystore failure during
-     * migrateFromPlaintext(). Persisted in the default shared-preferences file so it survives
+     * migrateFromPlaintext(). It stands in a file of its own ({@code credentials_meta}), so it survives
-     * app restarts and is readable without the encrypted store.
+     * app restarts and is readable without the encrypted store. Key and file must not change, or a
-     *
-     * A later successful migration run MUST clear this flag after writing MIGRATION_COMPLETE_KEY.
+     * mark that is already on a phone is not found (CNTR-MODERNIZATION-003, "The mark of an
+     * unavailable store").
      *
      * U-040 (BUG-008): replaces silent WARN-only behavior on Keystore failure. The flag:
-     *  1. Is set when getEncrypted() throws in migrateFromPlaintext().
+     *  1. Is set when getEncrypted() throws in migrateFromPlaintext(), also long after the migration.
-     *  2. Is NOT set on a successful migration (or on idempotency short-circuit).
-     *  3. Is cleared on successful migration completion (step 3 commit succeeded).
+     *  2. Is NOT set by a start that opens the store.
+     *  3. Is cleared by the next start that opens the store, with or without a migration (BUG-048).
      *  4. Can be read externally via isEncryptionDegraded() to gate backup or surface UI.
@@
      * 1. If the {@code __secretstore_migration_complete__} marker is present in the encrypted
-     *    store, return immediately (idempotent short-circuit).
+     *    store, migrate nothing and only tidy up: remove the readable entries whose secret the
+     *    store holds, and the mark of an unavailable store (BUG-048).
      * 2. Read the three legacy plaintext values from a raw (non-encrypted) SharedPreferences
@@
      * {@link #getEncrypted()}, which opens EncryptedSharedPreferences over the same file.
-     * By the time EncryptedSharedPreferences is created, the plaintext entries have already
-     * been buffered in memory and the commit in step 3 overwrites them with ciphertext.
+     * The library encrypts the names too, so the readable entries stand beside the encrypted
+     * ones until step 4 removes them; the commit in step 3 does not overwrite them.
      *
@@
     public void migrateFromPlaintext() {
-        // Step 1: idempotent short-circuit. We must check the encrypted store first.
-        // However, to avoid the Option-A ordering problem (encrypted store created over
-        // plaintext file), we check via a quick raw-prefs probe for the marker first,
-        // then fall through to a full encrypted-store check if no marker found.
-        //
-        // Primary idempotency check: use a raw SharedPreferences handle to look for the
-        // migration marker (the marker key is encrypted-at-rest, so a raw handle won't
-        // find it — but the encrypted store check below covers that case).
-        // The fast-path idempotency check uses the encrypted store (already initialized
-        // on subsequent launches after migration is complete).
-        if (encrypted != null && encrypted.contains(MIGRATION_COMPLETE_KEY)) {
-            return;
-        }
-
         // Step 2: Read legacy plaintext values into memory using a raw SharedPreferences
@@
             // written, so the next app launch will retry migrateFromPlaintext() automatically
-            // once the Keystore recovers. The degraded flag gates backup and enables future UI.
+            // once the Keystore recovers. The degraded flag gates backup and shows the error. It is
+            // set also if the migration was complete long before (BUG-048).
             Log.w(TAG, "EncryptedPrefsSecretStore.migrateFromPlaintext(): encrypted store "
@@
                     + "Credentials remain in plaintext. Will retry on next launch. Cause: " + e.getMessage());
+            if (!isEncryptionDegraded()) {
-            setEncryptionDegraded(true);
+                setEncryptionDegraded(true);
+            }
             return;
@@

-        // Step 1 (deferred): encrypted store is now open — do the definitive idempotency check.
+        // Step 1: the encrypted store is open. With the marker there, only tidy up (BUG-048).
         if (enc.contains(MIGRATION_COMPLETE_KEY)) {
+            removeOldEntriesHeldByTheStore(legacy);
+            removeTheMark();
             return;
@@
         // Step 3: Write each present value to the encrypted store, then write the marker,
-        // then commit synchronously (the durability barrier).
+        // then commit synchronously (the durability barrier). A value the store already holds
+        // wins: nothing writes the readable entries any more, so it is never the older one.
         // Safety invariant: plaintext is NEVER cleared until this commit returns successfully.
         SharedPreferences.Editor editor = enc.edit();
-        if (pw != null) editor.putString("login_password", pw);
+        if (pw != null && get("login_password") == null) editor.putString("login_password", pw);
-        if (at != null) editor.putString("oauth2_token", at);
+        if (at != null && get("oauth2_token") == null) editor.putString("oauth2_token", at);
-        if (rt != null) editor.putString("oauth2_refresh_token", rt);
+        if (rt != null && get("oauth2_refresh_token") == null) editor.putString("oauth2_refresh_token", rt);
         editor.putString(MIGRATION_COMPLETE_KEY, "1");
@@

+        // U-040 (BUG-008): the store opened — remove the mark that an earlier start has set.
+        removeTheMark();
-        // U-040 (BUG-008): Migration succeeded — clear the degraded-security flag if it was
-        // previously set (e.g., Keystore was unavailable on a prior launch but has now recovered).
-        setEncryptionDegraded(false);

@@
     /**
-     * Returns {@code true} if the Keystore/EncryptedSharedPreferences store was unavailable
-     * during the last migration attempt, leaving credentials in plaintext (U-040 / BUG-008).
+     * BUG-048: removes the readable entries that an interrupted migration has left, each only if the
+     * store returns a value for it. One whose secret the store lacks or cannot decrypt stays: it can be
+     * the only copy.
+     */
+    private void removeOldEntriesHeldByTheStore(SharedPreferences legacy) {
+        SharedPreferences.Editor editor = legacy.edit();
+        int removed = 0;
+        for (String name : new String[] {"login_password", "oauth2_token", "oauth2_refresh_token"}) {
+            if (legacy.contains(name) && get(name) != null) {
+                editor.remove(name);
+                removed++;
+            }
+        }
+        if (removed > 0) {
+            editor.commit();
+            Log.i(TAG, "EncryptedPrefsSecretStore: removed " + removed
+                    + " readable credential entries left by an interrupted migration");
+        }
+    }
+
+    /** BUG-048: a start has opened the store. Writes nothing if the mark is not set. */
+    private void removeTheMark() {
+        if (isEncryptionDegraded()) {
+            setEncryptionDegraded(false);
+            Log.i(TAG, "EncryptedPrefsSecretStore: the credential store opens again; backups are no longer refused");
+        }
+    }
+
+    /**
+     * Returns {@code true} if the last start of the app could not open the credential store
+     * (U-040 / BUG-008, BUG-048).
      *
@@
      *       {@link #migrateFromPlaintext()}, indicating a Keystore failure.</li>
+     *   <li>Cleared ({@code false}) by the next start that opens the store (BUG-048).</li>
-     *   <li>Cleared ({@code false}) after a successful migration completes (the Keystore
-     *       has recovered and credentials are now encrypted).</li>
      *   <li>Persisted in plaintext SharedPreferences so it survives restarts and is
@@
      *
+     * @return {@code true} iff the last start could not open the store.
-     * @return {@code true} iff the last migration attempt failed due to Keystore unavailability
-     *         and credentials may still be in plaintext.
      */
@@
      * Uses a separate file ({@code credentials_meta}) rather than the default prefs file so
-     * the flag does not pollute the app's main SharedPreferences namespace and is excluded
+     * the flag does not pollute the app's main SharedPreferences namespace. Android's backup does
-     * from backups by the same file-level exclusion policy applied to {@code credentials.xml}.
+     * not leave this file out (BUG-042); on a new phone the first start that opens the store clears it.
      *
~~~

#### E-2 `app/src/main/java/com/zegoggles/smssync/preferences/SecretStore.java`

~~~diff
@@
      *
-     * 1. If the {@code __secretstore_migration_complete__} marker is present, return immediately.
+     * 1. If the {@code __secretstore_migration_complete__} marker is present, migrate nothing;
+     *    remove the legacy entries whose secret the store holds, and the mark of an unavailable store.
      * 2. Read the three legacy plaintext values ({@code login_password}, {@code oauth2_token},
      *    {@code oauth2_refresh_token}) into memory.
-     * 3. Write each present value as ciphertext, then write the marker, then commit
+     * 3. Write each present value that the store does not hold as ciphertext, then the marker, then commit
      *    synchronously (the durability barrier).
@@
      * A process kill between step 3 and step 4 leaves the marker in the encrypted store,
-     * so the next launch short-circuits at step 1 — the user is never unable to authenticate.
+     * so the next launch only tidies up at step 1 — the user is never unable to authenticate.
      *
@@
     /**
-     * Returns {@code true} if the Keystore/EncryptedSharedPreferences store was unavailable
-     * during the last migration attempt, leaving credentials stored in plaintext (U-040/BUG-008).
+     * Returns {@code true} if the last start of the app could not open the credential store
+     * (U-040 / BUG-008, BUG-048).
      *
@@
      *
+     * @return {@code true} iff the last start could not open the store; {@code false} otherwise.
-     * @return {@code true} iff credentials may still be in plaintext due to a prior Keystore
-     *         failure; {@code false} otherwise.
      */
~~~

#### E-3 `app/src/main/java/com/zegoggles/smssync/preferences/AuthPreferences.java`

~~~diff
@@
         // The call is idempotent: guarded by the __secretstore_migration_complete__
-        // marker so subsequent launches are no-ops (CNTR-MODERNIZATION-003 §Migration).
+        // marker so subsequent launches only tidy up (CNTR-MODERNIZATION-003 §Migration).
         secretStore.migrateFromPlaintext();
~~~

#### E-4 `app/src/main/java/com/zegoggles/smssync/preferences/CredentialMigrationGate.java`

~~~diff
@@
  *   <li>On a second launch (migration already complete), {@code migrateFromPlaintext()}
- *       hits the idempotency short-circuit immediately and returns. The background task
+ *       migrates nothing and only tidies up (BUG-048). The background task
  *       still calls {@code signalComplete()}, so the gate releases immediately without
@@
      * task after {@link SecretStore#migrateFromPlaintext()} returns (whether it performed
-     * the full migration or hit the idempotency short-circuit).
+     * the full migration or only tidied up).
      *
~~~

#### E-5 `app/src/main/java/com/zegoggles/smssync/App.java`

~~~diff
@@
 import com.zegoggles.smssync.preferences.Preferences;
+import com.zegoggles.smssync.preferences.SecretStore;
 import com.zegoggles.smssync.receiver.BootReceiver;
@@
 import java.util.concurrent.Executors;
+import java.util.concurrent.Future;
 import javax.inject.Inject;
@@
     @Inject BackupScheduler scheduler;

+    /** BUG-048: only the mark "the store could not be opened" is read through it here ({@link CredentialStoreStart}). */
+    @Inject SecretStore secretStore;
+
+    /** The credential migration of this start, which runs on a thread of its own; a test waits for its end. */
+    Future<?> credentialMigration;
+
     @NonNull
@@
         //
-        // IC-1: Migration still fires on every App.onCreate() until the
-        // MIGRATION_COMPLETE_KEY marker is present (EncryptedPrefsSecretStore idempotency
-        // short-circuit). After migration, the background task completes quickly and the
-        // gate is signalled before any BackupWorker credential read occurs.
+        // IC-1: this runs at every App.onCreate(). Once the MIGRATION_COMPLETE_KEY marker is
+        // present nothing is migrated: the start only removes leftovers and the mark of an
+        // unavailable store. If the mark has gone, one step on the main thread registers the
+        // automatic backups again (BUG-048; CredentialStoreStart).
         //
         // See CredentialMigrationGate for the full race-safety argument.
-        final Preferences capturedPreferences = preferences;
+        final CredentialStoreStart credentialStoreStart = new CredentialStoreStart(
+            secretStore, preferences, scheduler, syncStateRepository, ContextCompat.getMainExecutor(this));
         CredentialMigrationGate.prepare();
         final ExecutorService migrationExecutor = Executors.newSingleThreadExecutor();
-        migrationExecutor.submit(new Runnable() {
+        credentialMigration = migrationExecutor.submit(new Runnable() {
             @Override
@@
                 try {
-                    // Both commit() calls inside migrateFromPlaintext() run here,
+                    // Every commit() inside migrateFromPlaintext() runs here,
                     // on a background I/O thread — NOT the main thread (AC-3).
-                    capturedPreferences.migrate();
+                    credentialStoreStart.run();
                 } finally {
~~~

#### E-6 `app/src/main/java/com/zegoggles/smssync/activity/MainViewModel.kt`

~~~diff
@@
      * [EncryptionDegradedException] is emitted so the UI shows the persistent warning. This
-     * preserves the BUG-008 retry path: the next successful migration clears the flag, after
+     * preserves the BUG-008 retry path: the next start that opens the store clears the flag, after
      * which [scheduler.scheduleManual] will enqueue normally.
~~~

#### N-1 `app/src/main/java/com/zegoggles/smssync/CredentialStoreStart.kt`

~~~kotlin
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
~~~

## 4. Exact Tests

| Test (class `CredentialMarkAndLeftoversTest`) | Criterion | At HEAD |
|---|---|---|
| `marker_andMark_storeOpens_theMarkGoes` | AC-1, IC-3 | red |
| `marker_andMark_storeOpenAlreadyInTheObject_theMarkGoes` | AC-1, first return | red |
| `noMarker_mark_oldEntries_areMigrated_andTheMarkGoes`; the mark goes last | AC-4 (a) | guard |
| `noMarker_aValueInTheStoreIsKept_andTheOldEntryGoes`, one round for each of the three names | AC-4 (b) | red |
| `openingFailsAtThreeStarts_noOldEntries_…`, `…_oldEntries_markStays_fileUnchanged` | AC-5 | 2 guards |
| `marker_oldEntriesTheStoreHolds_areRemoved_andTheStoreWins` | AC-6 | red |
| `marker_oldEntriesTheStoreLacksOrCannotDecrypt_stay_andTheMarkGoes` | AC-7, case E | red |
| `marker_noMark_noOldEntries_nothingIsWritten` | AC-8 | guard |
| `openingFails_markSetAlready_isNotWrittenAgain` | AC-8, IC-3 | red |
| `migration_writesTheStoreFirst_andNoMarkIfNoneIsSet` | AC-9, AC-8 | red |
| `oneLineForTheOldEntries_andOneForTheMark` | AC-10 | red |

| Test (class `CredentialStoreStartTest`) | Criterion | At HEAD |
|---|---|---|
| `theMarkHasGone_backupsAndRestoreAreEnqueuedAgain` | AC-1 | red |
| `theStoreNeverOpens_everythingStaysRefused` | AC-5 | guard |
| `nothingRegistered_bothAreRegistered` | AC-2 (a) | red |
| `settingsEvent_beforeTheMarkGoes_…`, `…whileTheMarkGoes_…`, `…afterTheMarkHasGone_beforeTheStep_…`, `…afterTheStep_bothAreRegistered` | AC-2 (b) | 4 red |
| `bothStillRegistered_keepTheirIds` (regular schedule 2 h) | AC-2 (c) | guard |
| `autoBackupOff_nothingIsRegistered`, also if switched off just before the step | AC-2 (d) | guard |
| `oneScheduleIsNever_onlyTheOtherIsRegistered` | AC-2 (d) | red |
| `notMarkedBefore_orStillMarked_theSchedulerIsNotCalled` | AC-2 (e) | guard |
| `theStep_runsOnTheMainThread_makesTwoCalls_andSendsNoEvent` | IC-4, section 2 | red |
| `theMigrationThrowsAfterTheMarkHasGone_bothAreRegistered` | section 2, line 4 | red |
| `theEncryptionErrorOnTheScreen_goesWithTheMark`, on the real status row | AC-3 | red |
| `anotherStateOnTheScreen_isNotReplaced`, `theMarkStays_theErrorStays` | AC-3 | 2 guards |
| `appOnCreate_runsTheStart`; migration not on the main thread, step not before it is free, gate signalled after | IC-2, section 2 | red |

- **"Red" is shown** with the tests, the new class and its call in `App`, but with fault F-0 in (the class only runs the migration) and without E-1: the app then behaves as at HEAD, and the tests compile.
- **Forced orders:** the step waits in the main looper until the test lets it run; the event is handled inside `tryEmitEvent`, because the test's thread is the main thread, and the helper checks that it was handled.
- **The double** (N-2) replaces only `getEncrypted()`. Its files have names of their own, because in every Robolectric test the real `App` runs the real migration on another thread, which fails there and sets the real mark at any moment.
- **Not shown by any test:** the real key store and library; a process that ends in between; that the leftovers go with `commit()` and not `apply()` (accepted, ruling 258: one repetition at the next start at most).

#### N-2 `app/src/test/java/com/zegoggles/smssync/preferences/CredentialFiles.kt`

~~~kotlin
package com.zegoggles.smssync.preferences

import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences

/**
 * BUG-048: the files of the credential store for a test, under names of their own. Robolectric creates the real App
 * for every test, and its start runs the real migration on a background thread; without an AndroidKeyStore that sets
 * the real mark at any moment. Nothing it does reaches these files.
 *
 * As the library does with this app's file name, the old readable entries and the encrypted ones stand in one file
 * under different names: the double puts [ENCRYPTED] before the names of the encrypted ones.
 */
internal class CredentialFiles(base: Context) : ContextWrapper(base) {

    /** Each commit() and apply(), noted when it has returned: the file, and "+name" or "-name" for each entry. */
    val writes = mutableListOf<String>()

    /** Names whose encrypted value cannot be decrypted. */
    val undecryptable = mutableSetOf<String>()

    private fun file(name: String): SharedPreferences =
        baseContext.getSharedPreferences("bug048_$name", Context.MODE_PRIVATE)

    override fun getApplicationContext(): Context = this

    override fun getSharedPreferences(name: String, mode: Int): SharedPreferences = Entries(file(name), name, "")

    fun encrypted(): SharedPreferences = Entries(file("credentials"), "store", ENCRYPTED)

    /** The credentials file as it is, entry by entry. */
    fun credentials(): Map<String, Any?> = file("credentials").all.toMap()

    fun putOld(name: String, value: String) = check(file("credentials").edit().putString(name, value).commit())

    fun putEncrypted(name: String, value: String) = putOld(ENCRYPTED + name, value)

    /** The names are written out: a mark or a marker that is on a phone already must be found (IC-3). */
    fun putMarker() = putEncrypted("__secretstore_migration_complete__", "1")

    fun putMark() =
        check(file("credentials_meta").edit().putBoolean("__secretstore_encryption_degraded__", true).commit())

    /** A new store object, as each start makes one; [opens] says whether the key store works. */
    fun store(opens: Boolean = true): EncryptedPrefsSecretStore = TestStore(this, opens)

    private class TestStore(private val files: CredentialFiles, private val opens: Boolean) :
        EncryptedPrefsSecretStore(files) {
        override fun getEncrypted(): SharedPreferences =
            if (opens) files.encrypted() else throw RuntimeException("no key store in this test")
    }

    /** The entries of [file] whose names begin with [prefix], under their names without it. */
    private inner class Entries(
        private val file: SharedPreferences,
        private val label: String,
        private val prefix: String
    ) : SharedPreferences by file {
        override fun contains(key: String): Boolean = file.contains(prefix + key)
        override fun getBoolean(key: String, defValue: Boolean): Boolean = file.getBoolean(prefix + key, defValue)
        override fun getString(key: String, defValue: String?): String? {
            if (prefix == ENCRYPTED && key in undecryptable) throw SecurityException("Could not decrypt value.")
            return file.getString(prefix + key, defValue)
        }
        override fun edit(): SharedPreferences.Editor = Edits(file.edit(), label, prefix)
    }

    private inner class Edits(
        private val editor: SharedPreferences.Editor,
        private val label: String,
        private val prefix: String
    ) : SharedPreferences.Editor by editor {
        private val names = mutableListOf<String>()
        override fun putString(key: String, value: String?) = apply { names += "+$key"; editor.putString(prefix + key, value) }
        override fun putBoolean(key: String, value: Boolean) = apply { names += "+$key=$value"; editor.putBoolean(prefix + key, value) }
        override fun remove(key: String) = apply { names += "-$key"; editor.remove(prefix + key) }
        override fun commit(): Boolean = editor.commit().also { writes += "$label ${names.joinToString(" ")}" }
        override fun apply() {
            editor.apply()
            writes += "$label ${names.joinToString(" ")} (not waited for)"
        }
    }

    companion object {
        const val ENCRYPTED = "encrypted:"
    }
}
~~~

#### N-3 `app/src/test/java/com/zegoggles/smssync/preferences/CredentialMarkAndLeftoversTest.kt`

~~~kotlin
package com.zegoggles.smssync.preferences

import android.util.Log
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.App
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLog

/**
 * BUG-048: what a start does to the mark "the store could not be opened" and to the old readable entries
 * (CNTR-MODERNIZATION-003, "One-time migration semantics" and "The mark of an unavailable store"). A start is one
 * call of migrateFromPlaintext() on a new object. "Guard": passes before the fix too.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class CredentialMarkAndLeftoversTest {

    private lateinit var files: CredentialFiles

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        files = CredentialFiles(RuntimeEnvironment.application)
    }

    @Test
    fun marker_andMark_storeOpens_theMarkGoes() {
        files.putMarker()
        files.store(opens = false).migrateFromPlaintext()
        assertWithMessage("precondition: marked after a failed opening").that(marked()).isTrue()
        val store = files.store()
        store.migrateFromPlaintext()
        assertWithMessage("marked, by the same object").that(store.isEncryptionDegraded).isFalse()
        assertWithMessage("marked, by a new object").that(marked()).isFalse()
    }

    /** The class's own object, opened before: the double never fills the private field that the old code asked first. */
    @Test
    fun marker_andMark_storeOpenAlreadyInTheObject_theMarkGoes() {
        files.putMarker()
        files.putMark()
        val store = EncryptedPrefsSecretStore(files)
        EncryptedPrefsSecretStore::class.java.getDeclaredField("encrypted").apply { isAccessible = true }
            .set(store, files.encrypted())
        store.migrateFromPlaintext()
        assertWithMessage("marked").that(marked()).isFalse()
    }

    /** Guard. */
    @Test
    fun noMarker_mark_oldEntries_areMigrated_andTheMarkGoes() {
        OLD.forEach { (name, value) -> files.putOld(name, value) }
        files.putMark()
        files.store().migrateFromPlaintext()
        assertThat(files.credentials()).isEqualTo(encrypted(OLD) + MARKER)
        assertWithMessage("marked").that(marked()).isFalse()
        assertWithMessage("the mark goes last").that(files.writes.map { it.substringBefore(' ') })
            .containsExactly("store", "credentials", "credentials_meta").inOrder()
    }

    @Test
    fun noMarker_aValueInTheStoreIsKept_andTheOldEntryGoes() {
        for (name in OLD.keys) {
            files.store().clear()
            OLD.forEach { (old, value) -> files.putOld(old, value) }
            files.putEncrypted(name, "new $name")
            files.putMark()
            files.store().migrateFromPlaintext()
            assertWithMessage(name).that(files.credentials()).isEqualTo(encrypted(OLD + (name to "new $name")) + MARKER)
            assertWithMessage("marked").that(marked()).isFalse()
        }
    }

    /** Guard. */
    @Test
    fun openingFailsAtThreeStarts_noOldEntries_markStays_fileUnchanged() {
        files.putMarker()
        files.putEncrypted(PASSWORD, "in the store")
        assertLastingFailure()
    }

    /** Guard. */
    @Test
    fun openingFailsAtThreeStarts_oldEntries_markStays_fileUnchanged() {
        OLD.forEach { (name, value) -> files.putOld(name, value) }
        assertLastingFailure()
    }

    private fun assertLastingFailure() {
        val before = files.credentials()
        for (start in 1..3) {
            val store = files.store(opens = false)
            store.migrateFromPlaintext()
            assertWithMessage("start $start: marked").that(marked()).isTrue()
            assertWithMessage("start $start: password").that(store.get(PASSWORD)).isNull()
            assertThrows(RuntimeException::class.java) { store.put(PASSWORD, "typed again") }
            assertWithMessage("start $start: the credentials file").that(files.credentials()).isEqualTo(before)
        }
    }

    @Test
    fun marker_oldEntriesTheStoreHolds_areRemoved_andTheStoreWins() {
        val held = mapOf(PASSWORD to "new password", TOKEN to "old token", REFRESH to "new refresh token")
        files.putMarker()
        held.forEach { (name, value) -> files.putEncrypted(name, value) }
        OLD.forEach { (name, value) -> files.putOld(name, value) }
        files.store().migrateFromPlaintext()
        assertThat(files.credentials()).isEqualTo(encrypted(held) + MARKER)
    }

    @Test
    fun marker_oldEntriesTheStoreLacksOrCannotDecrypt_stay_andTheMarkGoes() {
        OLD.forEach { (name, value) -> files.putOld(name, value) }
        files.putMarker()
        files.putMark()
        files.putEncrypted(PASSWORD, "password")
        files.putEncrypted(REFRESH, "not readable")
        files.undecryptable += REFRESH
        files.store().migrateFromPlaintext()
        assertThat(files.credentials()).isEqualTo(
            OLD - PASSWORD + encrypted(mapOf(PASSWORD to "password", REFRESH to "not readable")) + MARKER)
        assertWithMessage("marked").that(marked()).isFalse()
    }

    /** Guard. */
    @Test
    fun marker_noMark_noOldEntries_nothingIsWritten() {
        files.putMarker()
        files.putEncrypted(PASSWORD, "password")
        files.store().migrateFromPlaintext()
        assertThat(files.writes).isEmpty()
    }

    @Test
    fun openingFails_markSetAlready_isNotWrittenAgain() {
        repeat(3) { files.store(opens = false).migrateFromPlaintext() }
        assertThat(files.writes).containsExactly("credentials_meta +__secretstore_encryption_degraded__=true")
    }

    /** The order of the two lines is the guard of AC-9: an old entry goes only after the store's commit has returned. */
    @Test
    fun migration_writesTheStoreFirst_andNoMarkIfNoneIsSet() {
        files.putOld(PASSWORD, "old")
        files.store().migrateFromPlaintext()
        assertThat(files.writes).containsExactly("store +$PASSWORD +__secretstore_migration_complete__",
            "credentials -$PASSWORD -$TOKEN -$REFRESH").inOrder()
    }

    @Test
    fun oneLineForTheOldEntries_andOneForTheMark() {
        files.putMarker()
        files.putMark()
        files.putEncrypted(PASSWORD, "secret one")
        files.putOld(PASSWORD, "secret two")
        ShadowLog.clear()
        repeat(2) { files.store().migrateFromPlaintext() }
        assertThat(ShadowLog.getLogsForTag(App.TAG).filter { it.type == Log.INFO }.map { it.msg }).containsExactly(
            "EncryptedPrefsSecretStore: removed 1 readable credential entries left by an interrupted migration",
            "EncryptedPrefsSecretStore: the credential store opens again; backups are no longer refused").inOrder()
    }

    private fun marked() = files.store().isEncryptionDegraded

    private fun encrypted(entries: Map<String, String>): Map<String, Any?> =
        entries.mapKeys { CredentialFiles.ENCRYPTED + it.key }

    private companion object {
        const val PASSWORD = "login_password"
        const val TOKEN = "oauth2_token"
        const val REFRESH = "oauth2_refresh_token"
        val OLD = mapOf(PASSWORD to "old password", TOKEN to "old token", REFRESH to "old refresh token")
        val MARKER = mapOf<String, Any?>(CredentialFiles.ENCRYPTED + "__secretstore_migration_complete__" to "1")
    }
}
~~~

#### N-4 `app/src/test/java/com/zegoggles/smssync/CredentialStoreStartTest.kt`

~~~kotlin
package com.zegoggles.smssync

import android.content.Context
import android.os.Looper
import android.view.ContextThemeWrapper
import android.view.LayoutInflater
import android.widget.FrameLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.preference.PreferenceManager
import androidx.preference.PreferenceViewHolder
import androidx.work.Configuration
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.testing.WorkManagerTestInitHelper
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.activity.MainViewModel
import com.zegoggles.smssync.activity.StatusPreference
import com.zegoggles.smssync.mail.transport.MailException
import com.zegoggles.smssync.preferences.CredentialFiles
import com.zegoggles.smssync.preferences.Preferences
import com.zegoggles.smssync.scheduler.BackupScheduler
import com.zegoggles.smssync.scheduler.RestoreSchedulerConfig
import com.zegoggles.smssync.scheduler.ScheduledJob
import com.zegoggles.smssync.scheduler.WorkManagerScheduler
import com.zegoggles.smssync.service.BackupType
import com.zegoggles.smssync.service.exception.EncryptionDegradedException
import com.zegoggles.smssync.service.state.BackupState
import com.zegoggles.smssync.service.state.RestoreState
import com.zegoggles.smssync.service.state.SmsSyncState
import com.zegoggles.smssync.service.state.SyncEvent
import com.zegoggles.smssync.service.state.SyncState
import com.zegoggles.smssync.service.state.SyncStateRepository
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLog
import java.util.concurrent.Executor
import java.util.concurrent.TimeUnit

/**
 * BUG-048: what a start does after the mark "the store could not be opened" has gone (CNTR-MODERNIZATION-003,
 * "After it has gone"). The real App handles the settings event (rescheduleJobs) with the real settings, the real
 * scheduler and WorkManager's test form, whose tasks run at once in the order of the calls; no worker starts. Only
 * the store's opening is a double ([CredentialFiles]). A start is [CredentialStoreStart.run]; its step waits in the
 * main looper until [idle], so each order is forced, not timed. "Guard": passes before the fix too.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class CredentialStoreStartTest {

    private lateinit var app: App
    private lateinit var files: CredentialFiles
    private lateinit var preferences: Preferences
    private lateinit var scheduler: BackupScheduler
    private lateinit var repository: SyncStateRepository
    private var opens = true

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        app = RuntimeEnvironment.application as App
        app.credentialMigration.get(30, TimeUnit.SECONDS)
        idle()
        WorkManagerTestInitHelper.initializeTestWorkManager(app,
            Configuration.Builder().setExecutor(Executor { }).build())

        files = CredentialFiles(app)
        files.putMarker()
        preferences = Mockito.spy(Preferences(app))
        Mockito.doAnswer { files.store(opens).migrateFromPlaintext() }.`when`(preferences).migrate()
        scheduler = WorkManagerScheduler(app, preferences, files.store())
        repository = App.syncStateRepository()
        app.preferences = preferences
        app.scheduler = scheduler
        set("enable_auto_sync", true)
    }

    @Test
    fun theMarkHasGone_backupsAndRestoreAreEnqueuedAgain() {
        files.putMark()
        assertWithMessage("precondition: refused while marked").that(enqueueAll()).containsExactly(null, null, null, null)
        startAndStep()
        assertWithMessage("manual, incoming, broadcast, restore").that(enqueueAll()).doesNotContain(null)
    }

    /** Guard (AC-5): an opening that fails at three starts leaves everything refused. */
    @Test
    fun theStoreNeverOpens_everythingStaysRefused() {
        opens = false
        repeat(3) {
            startAndStep()
            assertWithMessage("manual, incoming, broadcast, restore").that(enqueueAll())
                .containsExactly(null, null, null, null)
        }
        assertThat(registered()).isEmpty()
    }

    private fun enqueueAll(): List<ScheduledJob?> = listOf(
        scheduler.scheduleManual(BackupType.MANUAL), scheduler.scheduleIncoming(), scheduler.scheduleImmediate(),
        scheduler.scheduleRestore(RestoreSchedulerConfig("restore", "restore")))

    // ---- AC-2 (a), (b): both are registered, whatever the order ----

    @Test
    fun nothingRegistered_bothAreRegistered() {
        files.putMark()
        startAndStep()
        assertThat(registered().keys).containsExactly(REGULAR, TRIGGER)
    }

    @Test
    fun settingsEvent_beforeTheMarkGoes_bothAreRegistered() {
        registerBothThenMark()
        settingsEvent()
        assertWithMessage("precondition: cancelled, and refused the new ones").that(registered()).isEmpty()
        startAndStep()
        assertThat(registered().keys).containsExactly(REGULAR, TRIGGER)
    }

    /** The mark goes after the event's scheduleRegular() was refused and before its scheduleContentTrigger(). */
    @Test
    fun settingsEvent_whileTheMarkGoes_bothAreRegistered() {
        registerBothThenMark()
        val real = scheduler
        app.scheduler = object : BackupScheduler by real {
            override fun scheduleContentTrigger(): ScheduledJob? {
                start()
                return real.scheduleContentTrigger()
            }
        }
        settingsEvent()
        idle()
        assertThat(registered().keys).containsExactly(REGULAR, TRIGGER)
    }

    @Test
    fun settingsEvent_afterTheMarkHasGone_beforeTheStep_bothAreRegistered() {
        registerBothThenMark()
        start()
        settingsEvent()
        idle()
        assertThat(registered().keys).containsExactly(REGULAR, TRIGGER)
    }

    @Test
    fun settingsEvent_afterTheStep_bothAreRegistered() {
        registerBothThenMark()
        startAndStep()
        settingsEvent()
        assertThat(registered().keys).containsExactly(REGULAR, TRIGGER)
    }

    // ---- AC-2 (c), (d), (e) ----

    /** Guard. */
    @Test
    fun bothStillRegistered_keepTheirIds() {
        registerBothThenMark()
        val before = registered()
        startAndStep()
        assertThat(registered()).isEqualTo(before)
    }

    /** Guard. The second half: switched off between the migration and the step, which reads the setting itself. */
    @Test
    fun autoBackupOff_nothingIsRegistered() {
        files.putMark()
        set("enable_auto_sync", false)
        startAndStep()
        assertThat(registered()).isEmpty()

        files.putMark()
        set("enable_auto_sync", true)
        start()
        set("enable_auto_sync", false)
        idle()
        assertThat(registered()).isEmpty()
    }

    @Test
    fun oneScheduleIsNever_onlyTheOtherIsRegistered() {
        for ((never, other) in listOf("auto_backup_schedule" to TRIGGER, "auto_backup_incoming_schedule" to REGULAR)) {
            files.putMark()
            set(never, "-1")
            startAndStep()
            assertWithMessage("$never = Never").that(registered().keys).containsExactly(other)
            scheduler.cancelAll()
            set(never, "3600")
        }
    }

    /** Guard. Only the scheduler given to the start is asked: another part of App.onCreate may call App's. */
    @Test
    fun notMarkedBefore_orStillMarked_theSchedulerIsNotCalled() {
        scheduler = Mockito.mock(BackupScheduler::class.java)
        startAndStep()
        assertWithMessage("precondition: not marked").that(files.store().isEncryptionDegraded).isFalse()
        opens = false
        repeat(2) { startAndStep() }
        assertWithMessage("precondition: marked").that(files.store().isEncryptionDegraded).isTrue()
        Mockito.verifyNoInteractions(scheduler)
    }

    /** IC-4 and the thread: two calls on the main thread, no cancel, no settings event. */
    @Test
    fun theStep_runsOnTheMainThread_makesTwoCalls_andSendsNoEvent() {
        files.putMark()
        val calls = mutableListOf<String>()
        scheduler = Mockito.mock(BackupScheduler::class.java) { call ->
            calls += "${call.method.name} main=${Looper.myLooper() == Looper.getMainLooper()}"
            null
        }
        val events = mutableListOf<SyncEvent>()
        val real = repository
        repository = object : SyncStateRepository by real {
            override fun tryEmitEvent(event: SyncEvent): Boolean = events.add(event)
        }
        val start = newStart()
        Thread { start.run() }.apply { start() }.join()
        assertWithMessage("calls before the main thread is free").that(calls).isEmpty()
        idle()
        assertThat(calls).containsExactly("scheduleRegular main=true", "scheduleContentTrigger main=true").inOrder()
        assertThat(events).isEmpty()
    }

    /** What follows in Preferences.migrate() can throw; the mark has gone by then, and no later start would see it. */
    @Test
    fun theMigrationThrowsAfterTheMarkHasGone_bothAreRegistered() {
        files.putMark()
        Mockito.doAnswer {
            files.store().migrateFromPlaintext()
            throw IllegalStateException("after the store")
        }.`when`(preferences).migrate()
        assertThrows(IllegalStateException::class.java) { start() }
        idle()
        assertThat(registered().keys).containsExactly(REGULAR, TRIGGER)
    }

    // ---- AC-3: the screen ----

    /** On the real status row: it draws not every state that is published. */
    @Test
    fun theEncryptionErrorOnTheScreen_goesWithTheMark() {
        val themed = ContextThemeWrapper(app, R.style.SMSBackupPlusTheme_Light)
        val view = LayoutInflater.from(themed).inflate(R.layout.status, FrameLayout(themed), false)
        val row = StatusPreference(themed)
        row.onBindViewHolder(PreferenceViewHolder.createInstanceForTests(view))
        val label = view.findViewById<TextView>(R.id.status_label)
        val screen = MainViewModel(app, repository, scheduler, files.store())
        for (show in listOf<() -> Unit>({ screen.checkDegradedOnLaunch() },
            { screen.startBackup(BackupType.MANUAL) }, { screen.startRestore() })) {
            files.putMark()
            show()
            assertWithMessage("precondition: the row").that(label.text.toString())
                .isEqualTo(app.getString(R.string.status_encryption_degraded))
            startAndStep()
            assertThat(repository.state.value.exception).isNull()
            assertThat(repository.state.value.state).isEqualTo(SmsSyncState.INITIAL)
            assertWithMessage("the row").that(label.text.toString()).isEqualTo(app.getString(R.string.status_idle))
        }
        row.onDetached()
    }

    /** Guard. */
    @Test
    fun anotherStateOnTheScreen_isNotReplaced() {
        for (state in listOf<SyncState>(
            BackupState(SmsSyncState.BACKUP, 1, 2, BackupType.MANUAL, null, null),
            BackupState(SmsSyncState.ERROR, 0, 0, BackupType.MANUAL, null, MailException("another error")),
            RestoreState(SmsSyncState.RESTORE, 1, 2, 1, 0, null, null))) {
            files.putMark()
            repository.emitState(state)
            startAndStep()
            assertThat(repository.state.value).isSameInstanceAs(state)
        }
    }

    /** Guard. */
    @Test
    fun theMarkStays_theErrorStays() {
        files.putMark()
        MainViewModel(app, repository, scheduler, files.store()).checkDegradedOnLaunch()
        opens = false
        startAndStep()
        assertThat(repository.state.value.exception).isInstanceOf(EncryptionDegradedException::class.java)
    }

    /**
     * IC-2: the start of App itself, with the mark in the real file and a migration that takes it away. App.onCreate
     * runs a second time here; Hilt injects only at the first, so the stand-ins stay. Another part of onCreate may
     * make further calls, but not this one before the main thread is free. The migration runs on a thread of its own,
     * and the gate for the readers of the credentials opens after it.
     */
    @Test
    fun appOnCreate_runsTheStart() {
        val mark = app.getSharedPreferences("credentials_meta", Context.MODE_PRIVATE)
        val key = "__secretstore_encryption_degraded__"
        check(mark.edit().putBoolean(key, true).commit())
        var onTheMainThread = true
        var gateOpen = true
        Mockito.doAnswer {
            onTheMainThread = Looper.myLooper() == Looper.getMainLooper()
            gateOpen = ShadowLog.getLogs().any { "migration gate signalled" in it.msg.orEmpty() }
            check(mark.edit().putBoolean(key, false).commit())
        }.`when`(preferences).migrate()
        app.scheduler = Mockito.mock(BackupScheduler::class.java)
        ShadowLog.clear()
        app.onCreate()
        app.credentialMigration.get(30, TimeUnit.SECONDS)
        assertWithMessage("migrated on the main thread").that(onTheMainThread).isFalse()
        assertWithMessage("the gate was open during the migration").that(gateOpen).isFalse()
        Mockito.verify(app.scheduler, Mockito.never()).scheduleRegular()
        idle()
        assertThat(Mockito.mockingDetails(app.scheduler).invocations.map { it.method.name })
            .containsAtLeast("scheduleRegular", "scheduleContentTrigger").inOrder()
    }

    // ---- helpers ----

    private fun newStart() =
        CredentialStoreStart(files.store(), preferences, scheduler, repository, ContextCompat.getMainExecutor(app))

    /** A start up to the end of its migration; what it hands to the main thread waits there until [idle]. */
    private fun start() = newStart().run()

    private fun startAndStep() {
        start()
        idle()
    }

    private fun idle() = shadowOf(Looper.getMainLooper()).idle()

    private fun registerBothThenMark() {
        scheduler.scheduleRegular()
        scheduler.scheduleContentTrigger()
        assertWithMessage("precondition: registered").that(registered().keys).containsExactly(REGULAR, TRIGGER)
        files.putMark()
    }

    /** The settings event as an app update sends it, handled by App at once: this thread is the main thread. */
    private fun settingsEvent() {
        val handled = Mockito.mockingDetails(preferences).invocations.size
        check(App.syncStateRepository().tryEmitEvent(SyncEvent.AutoBackupSettingsChanged))
        check(Mockito.mockingDetails(preferences).invocations.size > handled) { "fixture: the event was not handled" }
    }

    /** The unfinished entries: unique name to id. */
    private fun registered(): Map<String, Any> = listOf(REGULAR, TRIGGER).flatMap { name ->
        WorkManager.getInstance(app).getWorkInfosForUniqueWork(name).get()
            .filter { it.state == WorkInfo.State.ENQUEUED }.map { name to it.id }
    }.toMap()

    private fun set(key: String, value: Any) {
        PreferenceManager.getDefaultSharedPreferences(app).edit().apply {
            if (value is Boolean) putBoolean(key, value) else putString(key, value as String)
        }.commit()
    }

    private companion object {
        const val REGULAR = "REGULAR"
        const val TRIGGER = "CONTENT_TRIGGER"
    }
}
~~~

## 5. Faults

**The exact old and new texts are in `evidence/tools/faults.md`** (same form as section 3); this table says what they do. All 30 were put in, compiled and run outside Gradle: exactly the named tests failed. F-1 to F-8 are the bug record's; F-22 to F-28 answer the plan gates.

| Fault | File | What | Must fail |
|---|---|---|---|
| F-1 | `EncryptedPrefsSecretStore` | the mark is taken away only at the second early return; the first is put back | 1: `marker_andMark_storeOpenAlreadyInTheObject_theMarkGoes` |
| F-2a | `EncryptedPrefsSecretStore` | the mark is taken away after a failed opening | 7: `marker_andMark_storeOpens_theMarkGoes`, `notMarkedBefore_orStillMarked_theSchedulerIsNotCalled`, … |
| F-2b | `EncryptedPrefsSecretStore` | the mark is taken away before the opening | 3: `noMarker_mark_oldEntries_areMigrated_andTheMarkGoes`, `oneLineForTheOldEntries_andOneForTheMark`, … |
| F-3 | `CredentialStoreStart` | the registration is left out | 7: `appOnCreate_runsTheStart`, `nothingRegistered_bothAreRegistered`, … |
| F-4 | `CredentialStoreStart` | the registration goes through `cancelAll()` | 2: `bothStillRegistered_keepTheirIds`, `theStep_runsOnTheMainThread_makesTwoCalls_andSendsNoEvent` |
| F-5 | `EncryptedPrefsSecretStore` | old entries are removed without asking the store | 1: `marker_oldEntriesTheStoreLacksOrCannotDecrypt_stay_andTheMarkGoes` |
| F-6 | `EncryptedPrefsSecretStore` | the migration overwrites the password that the store holds | 1: `noMarker_aValueInTheStoreIsKept_andTheOldEntryGoes` |
| F-7a | `EncryptedPrefsSecretStore` | the mark is written at every failed start | 1: `openingFails_markSetAlready_isNotWrittenAgain` |
| F-7b | `EncryptedPrefsSecretStore` | the mark is written at every good start | 3: `marker_noMark_noOldEntries_nothingIsWritten`, `migration_writesTheStoreFirst_andNoMarkIfNoneIsSet`, … |
| F-8 | `CredentialStoreStart` | the step runs, and takes the error off the screen, while the mark stays | 2: `notMarkedBefore_orStillMarked_theSchedulerIsNotCalled`, `theMarkStays_theErrorStays` |
| F-9 | `EncryptedPrefsSecretStore` | the old entries go before the store's commit | 2: `migration_writesTheStoreFirst_andNoMarkIfNoneIsSet`, `noMarker_mark_oldEntries_areMigrated_andTheMarkGoes` |
| F-10 | `CredentialStoreStart` | the step runs on the migration's thread | 3: `appOnCreate_runsTheStart`, `autoBackupOff_nothingIsRegistered`, … |
| F-11 | `CredentialStoreStart` | an exception of the migration skips the step | 1: `theMigrationThrowsAfterTheMarkHasGone_bothAreRegistered` |
| F-12 | `CredentialStoreStart` | the step sends the settings event (IC-4) | 2: `bothStillRegistered_keepTheirIds`, `theStep_runsOnTheMainThread_makesTwoCalls_andSendsNoEvent` |
| F-13 | `App` | `App.onCreate` does not call the start (IC-2) | 1: `appOnCreate_runsTheStart` |
| F-14 | `CredentialStoreStart` | the trigger is registered at the incoming schedule "Never" | 1: `oneScheduleIsNever_onlyTheOtherIsRegistered` |
| F-15 | `CredentialStoreStart` | the setting "auto backup" is not asked | 1: `autoBackupOff_nothingIsRegistered` |
| F-16 | `CredentialStoreStart` | any state on the screen is replaced | 1: `anotherStateOnTheScreen_isNotReplaced` |
| F-17 | `EncryptedPrefsSecretStore` | a completed migration leaves the mark | 2: `noMarker_aValueInTheStoreIsKept_andTheOldEntryGoes`, `noMarker_mark_oldEntries_areMigrated_andTheMarkGoes` |
| F-18 | `EncryptedPrefsSecretStore` | the mark has another key (IC-3) | 12: `appOnCreate_runsTheStart`, `noMarker_mark_oldEntries_areMigrated_andTheMarkGoes`, … |
| F-19 | `EncryptedPrefsSecretStore` | nothing removes the old entries beside the marker | 3: `marker_oldEntriesTheStoreHolds_areRemoved_andTheStoreWins`, `marker_oldEntriesTheStoreLacksOrCannotDecrypt_stay_andTheMarkGoes`, … |
| F-20 | `CredentialStoreStart` | the step runs at every start that opens the store | 1: `notMarkedBefore_orStillMarked_theSchedulerIsNotCalled` |
| F-21 | `EncryptedPrefsSecretStore` | beside the marker the mark is not taken away (the defect itself) | 14: `marker_andMark_storeOpenAlreadyInTheObject_theMarkGoes`, `marker_andMark_storeOpens_theMarkGoes`, … |
| F-22 | `CredentialStoreStart` | the idle state has no type, so the status row does not draw it (M-1) | 1: `theEncryptionErrorOnTheScreen_goesWithTheMark` |
| F-23 | `EncryptedPrefsSecretStore` | the migration overwrites the refresh token | 1: `noMarker_aValueInTheStoreIsKept_andTheOldEntryGoes` |
| F-24 | `EncryptedPrefsSecretStore` | the mark goes before the store's commit | 1: `noMarker_mark_oldEntries_areMigrated_andTheMarkGoes` |
| F-25 | `App` | `App` hands over an executor that runs at once | 1: `appOnCreate_runsTheStart` |
| F-26 | `App` | `App` runs the start on the main thread | 1: `appOnCreate_runsTheStart` |
| F-27 | `CredentialStoreStart` | the setting "auto backup" is read before the migration | 1: `autoBackupOff_nothingIsRegistered` |
| F-28 | `App` | `App` signals the gate before the start runs | 1: `appOnCreate_runsTheStart` |

Each of the 29 tests fails under at least one of them.

## 6. Steps

Session rules: one Gradle run at a time, in the foreground, tool timeout 600000 ms; if it moves to the background, wait for its notice. Never `diff` or `cmp`; `command ls -1`; Python as below. Raw logs go to the work folder the brief names, which no repository file names. Never stage the bug record, `sprint-plan.md` or `sdlc/.skill-context.json`.

This block opens every shell call, from the repository root:

```bash
unset MSYS_NO_PATHCONV; set -o pipefail
W=sdlc/artifacts/build/sprints/sprint-026/BUG-048; E=$W/evidence; L="<work folder>"
SAN=sdlc/artifacts/build/sprints/sprint-020/U-063/evidence/tools/sanitize.py
A=com.zegoggles.smssync.preferences.CredentialMarkAndLeftoversTest; B=com.zegoggles.smssync.CredentialStoreStartTest
t() { python -I -X utf8 -B $E/tools/bug048.py . $W/plan.md "$@"; }
# run <name> <id for the judge> <Gradle arguments>. The judge refuses results older than the edited files.
run() { local n=$1 j=$2 x; shift 2
  ./gradlew --console=plain "$@" > "$L/$n.log" 2>&1; x=$?
  { grep -E '^BUILD ' "$L/$n.log"; echo "gradle-exit=$x"; t judge "$j"; } > "$L/$n.txt" 2>&1
  python -I -X utf8 -B $SAN "$L/$n.txt" "$E/$n.txt"; cat "$E/$n.txt"; }
# inj <F-n>: one fault, its run and the way back, in one call
inj() { t inject $1 || return 1; run $1 $1 :app:testDebugUnitTest --rerun $(t classes $1); t restore $1
  git diff --quiet HEAD -- app; echo "restored=$?"; }
```

**I0, start (no Gradle, no commit).** `git status --short` shows nothing under `app/`; `git log -1` is the commit that holds this plan; the `@Test` count of `.claude/CLAUDE.md` says 1225; `t list` prints 41 lines. `git hash-object sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-003-secret-store.md` begins with `2dba3e03`: the contract as CR-029 left it.

**I1, red, fix, gate (runs 1 and 2; one commit).**

1. `t apply E-2 E-3 E-4 E-5 E-6 N-1 N-2 N-3 N-4 && t inject F-0`
2. `run I1-red F-0 :app:testDebugUnitTest --rerun --tests $A --tests $B`. Expected: `BUILD FAILED`, `gradle-exit=1`, 12 cases with 8 failed, 17 cases with 11 failed, `RESULT F-0 matches`.
3. `t restore F-0 && t apply E-1 && t check E-1 E-2 E-3 E-4 E-5 E-6 N-1 N-2 N-3 N-4`: ten times `ok`.
4. `run I1-gate GREEN :app:assembleDebug :app:testDebugUnitTest --rerun :app:jacocoTestCoverageVerification :app:jacocoTestReport :app:lintDebug --continue`. Expected: `BUILD SUCCESSFUL`, `gradle-exit=0`, `suite tests=1254 failures=0 errors=0 skipped=2`, `RESULT GREEN matches`. The green run of the two classes is part of it; there is no separate one.
5. `python -I -X utf8 -B sdlc/artifacts/build/sprints/sprint-020/U-063/evidence/tools/jacoco_pkgs.py app/build/reports/jacoco/jacocoTestReport/jacocoTestReport.xml > $E/I1-coverage.txt`
6. Commit: the six changed and four new files under `app/`, and the evidence files.

**I2, faults (runs 3 to 32; one commit).** `inj F-1`, `inj F-2a`, `inj F-2b`, and so on, in the order of section 5. After each: `gradle-exit=1`, `RESULT F-n matches`, `restored=0`. Then `mutation-log.md`: one row per fault (fault, planned and failed tests, verdict line), from the evidence files. Commit.

**I3, end (no Gradle; one commit).**

1. `git diff --quiet <commit of I1> -- app k9mail-vendored gradle build.gradle gradle.properties; echo same=$?`: `same=0`. **Then the gate of I1 is the gate of the end state, and it is not run again.** If anything under these paths has changed since, run it again as `I3-gate`.
2. The `@Test` count: 1254. `git diff --stat 6d001c1d -- app`: ten files.
3. `git grep -n "credentialStoreStart.run()" -- app/src/main`: one line, in `App.java`. `git grep -n "AutoBackupSettingsChanged" -- app/src/main/java/com/zegoggles/smssync/CredentialStoreStart.kt`: nothing. `git grep -n "emitState(" -- app/src/main`: calls only in `MainViewModel.kt` and `CredentialStoreStart.kt`, besides the repository itself.
4. `implementation-log.md`: the runs with their figures, the count, what was not done. Every figure stands in an evidence file.
5. `python -I -X utf8 -B sdlc/artifacts/build/sprints/sprint-025/U-071/evidence/tools/scan.py` over all new files under `$W`: no `HIT`. Commit.

After I2 the folder `app/build` holds the classes of the last fault. **Before the device check the orchestrator runs `:app:assembleDebug` again.**

## 7. Decision Table

The developer stops and reports with the evidence file; nothing is repaired silently, and no text, test or expected set is changed.

| # | Outcome | Do |
|---|---------|-----|
| D1 | I0 differs, or the tool prints `BAD` | Stop. Nothing was written by that call for the block it names |
| D2 | The red run or a fault ends with `DOES NOT MATCH` | Stop; save the names and the messages of the failed tests. After a fault first see that `restored=0` |
| D3 | A compile error, also in a fault | Stop; `t restore` first if a fault is in |
| D4 | The gate: an existing test fails | Look up its message. If it is a test with a known timing fault and does not touch a changed file, repeat the gate once as `I1-gate-r2` and name both runs. Otherwise stop |
| D5 | The gate: a coverage floor fails | Stop. No floor is lowered |
| D6 | The gate: only `:app:lintDebug` fails | Save the new issues. If each only names a newer release of a tool or library, go on and report it (U-093, AC-4). Otherwise stop |
| D7 | Gradle cannot resolve a dependency, or a repository refuses (403, 429) | Stop; no `--refresh-dependencies` |
| D8 | A program is killed or refused by the endpoint security | Stop at once; no other way round it |
| D9 | `restored=1` | `t check` on all ten blocks; stop. No `git checkout` |
| D10 | A call was interrupted between fault and restore | First command: `t restore F-n`; then `git diff --quiet HEAD -- app`; repeat that fault once |

## 8. Device Check (the orchestrator's, `Pixel_9_Pro`)

**It cannot show the cure.** A mark, an old entry or a failed opening would have to be put into the app's data from outside, and that is not allowed. What it can show, by reading only, is that a healthy app is unharmed:

1. Note the modification times of `credentials.xml` and `credentials_meta.xml` and, as counts only, the three names (0) and the mark (not `true`). Update the app over the installed one. Afterwards: no encryption error on the screen; `REGULAR` and `CONTENT_TRIGGER` registered (the event of the update makes them anew, as today).
2. Two further cold starts: both files keep their times; the ids of the two entries do not change.
3. One round trip: a new SMS on the device arrives in the test mailbox.
4. The log of all these starts holds **neither** `the credential store opens again` **nor** `readable credential entries` **nor** `CredentialStoreStart:`. If one appears, the device was in the state of this bug: keep the log and look, do not repeat.

It cannot show the encryption error leave the screen either. The build's record says that the cure rests on tests with a double, not on the real key store.

## 9. What Was Run, and What Nobody Has Run

**Run by the planner** in a scratch folder, with JDK 25, the Kotlin compiler 2.4.21 and the class files and libraries of the last build; no Gradle, no device, no network:

- Every text of sections 3 to 5 was applied by the tool to copies of HEAD's sources, compiled (`javac` with `-Werror -Xlint:unchecked`) and run with JUnit and Robolectric: the red state (19 of 29 fail), the complete change (0 of 29 fail), and each fault. `faults.md` holds the names from those runs.
- The whole suite with the complete change, once and alone (two suites side by side would share the test mail server's fixed port): 1254 cases in 125 classes: 1252 run, none failed, 2 ignored, as at HEAD. The figures come from the class files of the last build plus the changed classes.
- The status row after a rotation during the step, as a probe that is not one of the tests: "idle" with the planned state, the old error with `BackupState()`.
- **Two substitutions there:** `App` was compiled against `Hilt_App` directly, and the new injected field was filled by one line, because Hilt's generators were not run. That Hilt injects it is therefore not shown; the binding exists (`SecretModule.kt:31-35`) and `MainViewModel` already receives it.

**Run by the depth check, on the code before this correction:** the tidying up with the real encryption library, without the phone's key store; 1000 starts in random order with real threads, none without both registrations.

**Not verified by anybody:** the Gradle build, Hilt's generated code, coverage, lint; anything on a device; a real failed opening; how often one happens. **Read, not run:** facts 8 and 10, in compiled code.

## 10. Contracts, and the Close-Out

The contracts are as CR-029 left them (blobs in the front matter). Every sentence that concerns this change:

| Contract sentence | Met by |
|---|---|
| CNTR-MODERNIZATION-003: a start with the marker migrates nothing, removes the leftovers the store holds and the mark, and writes nothing if there is neither | E-1; AC-6 to AC-8 tests |
| a value in the store wins; the old entries go only after the commit; the mark goes after it | E-1; AC-4, AC-9 tests; F-6, F-9, F-23, F-24 |
| the mark is set only by a start that cannot open the store; no old entry is used for a login; within a process the mark stays | E-1; AC-5 tests. No getter or `put` touches the mark |
| "After it has gone": both registered again, without a settings event, as the settings say; the error leaves the screen | N-1; AC-2, AC-3, IC-4 tests; F-22 |
| the same: the id is kept; with a settings event in the same start both entries are new ones | N-1; `bothStillRegistered_keepTheirIds`; the four order tests ask for the names only |
| the same: the known limit | section 2, "If the process ends" |
| CNTR-MODERNIZATION-005: a broadcast enqueues nothing while the mark is set | unchanged; `scheduleImmediate()` in the AC-1 and AC-5 tests |
| CNTR-MODERNIZATION-006, Rule 2: a process begins with `BackupState()` | unchanged |
| CNTR-MODERNIZATION-004, Rule 4a: at "Never" `scheduleRegular()` cancels a leftover `REGULAR` | unchanged; the step calls that same operation |
| CNTR-MODERNIZATION-004, Rule 4b: starting the process does not emit the event | N-1; fault F-12 |

The app's start becomes the third reader of the mark, as CNTR-MODERNIZATION-003 now says, and the second publisher of a state, as CNTR-MODERNIZATION-006 will say after the close. No other boundary changes.

**The close is the orchestrator's, not the developer's:**

1. CR-029, Part 2, by its script: `close`, then `closed`. It takes the place of `close` of CR-028, which stops at the changed blob. *Conditions, from the record:* the code is committed; AC-1 to AC-9 are met; the class is named `CredentialStoreStart` and publishes `INITIAL` with the type `MANUAL`, and only it and `MainViewModel` call `emitState` (I3, point 3).
2. After that, by hand: the note "Draft — not finalized" at the end of CNTR-MODERNIZATION-006 (ruling 259 (1)). Not before, because the script compares the blob.
3. Q-1 of the bug record (a notification that backups are blocked) is named to the product owner.
4. BUG-042 gets an addendum: a sign-in without a refresh token counts as "not held" (ruling 258 (5)).

## 11. Risks and Scope Concerns

| # | Risk | Answer |
|---|------|--------|
| R1 | The real library behaves otherwise than the double | Only calls the class makes today are used, and one more `get`; fact 10. The rest stays open (section 9) |
| R2 | A regular backup registered anew runs at once, after an update that lifts the block | Wanted: it takes what the block held back |
| R3 | `App.onCreate` runs twice in one test; a later story may add work there that does not bear it | The test says so; it demands only "at least" the two calls. For the planners of U-091 and U-092 |
| R4 | A leftover that cannot be decrypted is asked for at every start and writes the class's existing warning each time (key name and exception class) | Accepted: three lines at most, no value |
| R5 | The process ends between C and the registration | Section 2; BUG-043 |
| R6 | Removing the wrong copy of a password | Only if the store returned a value for that name; F-5 |
| R7 | A text about a missing permission, shown on the row after the step, is lost at a rotation, because the row then draws the current state, "idle" | Accepted: the same happens today after every backup started on the screen, and only in the process in which the step has replaced the error |

**Scope concerns, ruled (ruling 258 (5)):**

- **SC-1:** the text at `values/strings.xml:85` ("until credentials are re-entered") is untrue and stays; it goes to BUG-042.
- **SC-2:** log lines that say "credentials in plaintext" after a finished migration (`EncryptedPrefsSecretStore.java:259-261`; seven in `WorkManagerScheduler.kt`), and comments that say the same (`MainViewModel.kt:93`), stay; they go to BUG-042.
- **SC-3:** the test double `InMemorySecretStore` keeps the old rule; it goes to BUG-038; CNTR-MODERNIZATION-003 now says that the three rules do not bind it.

## 12. Criteria and Quality

| Criterion | Step | | Criterion | Step |
|---|---|---|---|---|
| AC-1 | E-1; both classes | | AC-8, AC-9 | E-1; the gate |
| AC-2 | N-1; `CredentialStoreStartTest` | | AC-10 | E-1; log test. N-1 writes one more line, after the step: no value in it |
| AC-3 | N-1 | | IC-1 | met by CR-028 and CR-029 |
| AC-4 | E-1 | | IC-2 | E-5; `appOnCreate_runsTheStart`; I3, point 3 |
| AC-5 | E-1; both classes | | IC-3 | Key, file and marker unchanged; the tests write them out; F-18 |
| AC-6, AC-7 | E-1 | | IC-4 | N-1; F-12 |

**ISO/IEC 25010.** *Functional Suitability:* the criteria above. *Reliability:* the subject itself; orders and process ends in section 2. *Security:* fewer readable secrets, none used; a value is never logged. *Performance Efficiency:* at a healthy start five look-ups in memory (the mark twice, the three names once) and one small file loaded, all on the migration's thread; the step does what a settings change does. *Compatibility:* stands beside U-092; marks already on a phone are found. *Usability:* the error leaves the screen by itself; SC-1 stays. *Maintainability:* one early return instead of two, one class of 62 lines. *Portability:* not applicable; no call depends on the Android version (`ContextCompat`).

## Artifacts Consulted

| Artifact | Path | Purpose |
|----------|------|---------|
| BUG-048 | `sdlc/artifacts/build/sprints/sprint-026/BUG-048-interrupted-credential-migration-leaves-plaintext-residue.md` | Criteria; read in full |
| Plan gates | `plan-review.md`, `contract-verification.md`, `expert-depth-check.md` beside this plan | The findings taken in; ruling 258 |
| CR-029 | `sdlc/artifacts/build/change-records/CR-029-cntr-003-005-006-after-the-plan-gates-of-bug-048.md` | Read in full: what it corrected, its conditions and its script's modes |
| CR-028 | `sdlc/artifacts/build/change-records/CR-028-cntr-003-the-mark-of-an-unavailable-store-and-readable-leftovers-before-bug-048.md` | Impact, Part 2, script conditions, rulings |
| CNTR-MODERNIZATION-003 | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-003-secret-store.md` | Binding; read in full |
| CNTR-MODERNIZATION-004, -005, -006 | `sdlc/artifacts/design/contracts/` | Rules 4, 4a, 4b, 7, 9; the refused broadcast; the producer row and Rule 2 |
| REQ-MODERNIZATION-004, DES-MODERNIZATION-004 | `sdlc/artifacts/requirements/modernization/`, `sdlc/artifacts/design/modernization/` | Criterion 3 with its note; the migration with the notes of CR-028 |
| U-092, sprint plan | `sdlc/artifacts/build/sprints/sprint-026/` | What stands beside the step |
| Main code | `App.java`, `FlowCollectHelper.kt`, `preferences/` (`EncryptedPrefsSecretStore`, `SecretStore`, `AuthPreferences`, `CredentialMigrationGate`), `scheduler/` (`WorkManagerScheduler`, `BackupScheduler`), `activity/MainViewModel.kt`, `di/`, `service/state/`, `receiver/PackageReplacedReceiver.java`: read in full; `MainActivity`, `StatusPreference`, `SmsDefaultRoleHelper`, `Preferences`: in part | Section 1 |
| Tests | `EncryptedPrefsSecretStoreDegradedTest`, `EncryptionDegradedGateTest`, `CredentialMigrationGateTest`, `AppSettingsEventTest`, `FailureNoticeSwitchOffTest`: in full; `WorkManagerSchedulerRegularBootTest`, `AutoBackupOffSwitchTest`, `InMemorySecretStore`: in part | Patterns, AC-9 |
| Build | `app/build.gradle`, `app/lint.xml`, `app/lint-baseline.xml` | Floors; `ApplySharedPref` is switched off, so a new `commit()` raises no lint issue |

The other requirements and designs of the domain were not read for this fix; no requirement is marked as a standard (searched).

## Verdict

**PASS.** The sentences of CNTR-MODERNIZATION-003, -004, -005 and -006 and all criteria are met by code that compiles and by tests that were run outside Gradle in the red state, on the complete change and under every fault. Open: the first Gradle run with Hilt's generators, and the real key store.

## Phase Completion Report
---
story_id: "BUG-048"
phase: "planning"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-026/BUG-048/plan.md"
story_status: "in-progress"
current_build_phase: "planning"
errors: []
notes: "Iteration 2 (ruling 258). 29 tests (19 red, 10 guards; 1225 becomes 1254), 30 faults, 32 Gradle runs. Texts applied by evidence/tools/bug048.py; faults in evidence/tools/faults.md. Scope concerns SC-1 to SC-3 are ruled."
---
