package com.zegoggles.smssync.preferences;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

import java.io.IOException;
import java.security.GeneralSecurityException;

import static com.zegoggles.smssync.App.TAG;

/**
 * SecretStore adapter backed by EncryptedSharedPreferences (AES-256-GCM values,
 * AES-256-SIV key names, Android Keystore master key).
 *
 * File name: "credentials" — Option A from DES-MODERNIZATION-004 §Migration.
 * Using the same file name as the legacy plaintext store means the existing
 * backup_descriptor.xml rule ({@code <exclude domain="sharedpref" path="credentials.xml"/>})
 * continues to match without any descriptor change (AC-5 / CNTR-MODERNIZATION-003
 * §Backing-store invariant).
 *
 * Lazy initialization: the EncryptedSharedPreferences backing store is NOT opened in the
 * constructor. It is opened on first use (get/put/remove/contains/clear) via
 * {@link #getEncrypted()}. This is required for the Option-A migration ordering (U-012):
 * {@link #migrateFromPlaintext()} must buffer the legacy plaintext values from a raw
 * SharedPreferences("credentials") handle BEFORE EncryptedSharedPreferences is created over
 * the same backing file — otherwise the library would attempt to decrypt pre-existing
 * plaintext entries and throw.
 *
 * Version note: uses androidx.security:security-crypto:1.1.0 stable
 * (U-055 / SE-003 / BT-004 — upgraded from 1.1.0-alpha06). The 1.1.0 stable release
 * retains the MasterKey.Builder API (including setRequestStrongBoxBacked()) introduced
 * in the 1.1.x alpha line. The older 1.0.0 stable line uses the deprecated
 * MasterKeys.getOrCreate() idiom and does not expose StrongBox best-effort configuration.
 * 1.1.0 stable is the first non-alpha/non-beta release on the 1.1.x line;
 * data at rest is compatible with 1.1.0-alpha06 (both use Tink-backed AES-256-GCM/SIV).
 *
 * Contract: CNTR-MODERNIZATION-003
 * Design: DES-MODERNIZATION-004
 */
public class EncryptedPrefsSecretStore implements SecretStore {

    /** Backing file name — must match the backup_descriptor.xml exclude rule. */
    static final String CREDENTIALS_FILE_NAME = "credentials";

    /** Migration completion marker key — written inside the encrypted store. */
    static final String MIGRATION_COMPLETE_KEY = "__secretstore_migration_complete__";

    /**
     * Degraded-security flag key — written in PLAINTEXT SharedPreferences (not the encrypted
     * store) when the encrypted store cannot be opened due to a Keystore failure during
     * migrateFromPlaintext(). It stands in a file of its own ({@code credentials_meta}), so it survives
     * app restarts and is readable without the encrypted store. Key and file must not change, or a
     * mark that is already on a phone is not found (CNTR-MODERNIZATION-003, "The mark of an
     * unavailable store").
     *
     * U-040 (BUG-008): replaces silent WARN-only behavior on Keystore failure. The flag:
     *  1. Is set when getEncrypted() throws in migrateFromPlaintext(), also long after the migration.
     *  2. Is NOT set by a start that opens the store.
     *  3. Is cleared by the next start that opens the store, with or without a migration (BUG-048).
     *  4. Can be read externally via isEncryptionDegraded() to gate backup or surface UI.
     *  5. Never triggers MIGRATION_COMPLETE_KEY being written — so a later launch retries
     *     migration automatically once the Keystore recovers.
     */
    static final String ENCRYPTION_DEGRADED_KEY = "__secretstore_encryption_degraded__";

    private final Context appContext;

    /**
     * Lazily-initialized encrypted SharedPreferences instance.
     * Null until first use. Initialized in {@link #getEncrypted()}.
     * Guarded by synchronized access in getEncrypted().
     */
    private volatile SharedPreferences encrypted;

    /**
     * Constructs the adapter. Does NOT open EncryptedSharedPreferences eagerly —
     * the encrypted store is opened lazily on first use to preserve the Option-A
     * migration ordering (see class Javadoc and U-012 §Technical Context).
     *
     * @param context application context
     */
    public EncryptedPrefsSecretStore(Context context) {
        this.appContext = context.getApplicationContext();
    }

    /**
     * Lazily opens (or returns the already-opened) EncryptedSharedPreferences store.
     *
     * Thread-safe via double-checked locking on the volatile {@code encrypted} field.
     *
     * Package-private (not private) so test subclasses can override to inject a throwing
     * or no-op implementation for unit testing the degraded-security path (U-040 / BUG-008).
     *
     * @throws RuntimeException wrapping GeneralSecurityException or IOException if the
     *                          Keystore master key or the backing file cannot be opened.
     *                          Construction failure is not silently swallowed because there
     *                          is no safe fallback that satisfies the confidentiality
     *                          requirement. The single-arg AuthPreferences constructor
     *                          catches this via buildEncryptedStoreSafe().
     */
    SharedPreferences getEncrypted() {
        if (encrypted == null) {
            synchronized (this) {
                if (encrypted == null) {
                    try {
                        MasterKey masterKey = new MasterKey.Builder(appContext)
                                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                                .setRequestStrongBoxBacked(true)  // best-effort; falls back to TEE/software silently
                                .build();

                        encrypted = EncryptedSharedPreferences.create(
                                appContext,
                                CREDENTIALS_FILE_NAME,
                                masterKey,
                                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
                        );
                    } catch (GeneralSecurityException | IOException e) {
                        throw new RuntimeException(
                                "EncryptedPrefsSecretStore: failed to open encrypted store", e);
                    }
                }
            }
        }
        return encrypted;
    }

    /**
     * Returns the decrypted value for {@code key}, or {@code null} if the key is
     * absent or the ciphertext cannot be decrypted.
     *
     * Per CNTR-MODERNIZATION-003 §Error Handling, decrypt failures (AEADBadTagException,
     * InvalidKeyException, and related GeneralSecurityException/IOException) are caught
     * here and surfaced as {@code null} rather than re-thrown. The only consequence is a
     * one-time re-auth; a hard crash would strand the user.
     */
    @Override
    public String get(String key) {
        try {
            return getEncrypted().getString(key, null);
        } catch (Exception e) {
            // CNTR-MODERNIZATION-003 §Error Handling: AEADBadTagException, InvalidKeyException,
            // GeneralSecurityException, IOException — all surfaced as null, never rethrown.
            Log.w(TAG, "EncryptedPrefsSecretStore.get(): decrypt failure for key '"
                    + key + "', returning null. Cause: " + e.getClass().getSimpleName());
            return null;
        }
    }

    /**
     * Encrypts and persists {@code value} for {@code key}.
     *
     * Uses commit() (synchronous/durable), not apply(), as required by
     * CNTR-MODERNIZATION-003 §Type notes: "put MUST be synchronous and durable on
     * return (commit() semantics) so the migration durability barrier is meaningful."
     */
    @Override
    public void put(String key, String value) {
        getEncrypted().edit().putString(key, value).commit();
    }

    /**
     * Removes the entry for {@code key}.
     *
     * Uses commit() for durability consistency with put().
     */
    @Override
    public void remove(String key) {
        getEncrypted().edit().remove(key).commit();
    }

    /**
     * Returns true iff the store contains an entry for {@code key}.
     */
    @Override
    public boolean contains(String key) {
        return getEncrypted().contains(key);
    }

    /**
     * Removes all entries from the store.
     */
    @Override
    public void clear() {
        getEncrypted().edit().clear().commit();
    }

    /**
     * One-time, idempotent, rollback-safe migration of legacy plaintext credentials from
     * {@code SharedPreferences("credentials", MODE_PRIVATE)} to the encrypted store.
     *
     * Follows the exact rollback-safe step ordering from CNTR-MODERNIZATION-003
     * §Validation Rules §One-time migration semantics:
     *
     * 1. If the {@code __secretstore_migration_complete__} marker is present in the encrypted
     *    store, migrate nothing and only tidy up: remove the readable entries whose secret the
     *    store holds, and the mark of an unavailable store (BUG-048).
     * 2. Read the three legacy plaintext values from a raw (non-encrypted) SharedPreferences
     *    handle over the "credentials" file into local variables — BEFORE constructing the
     *    EncryptedSharedPreferences over the same file (Option-A ordering invariant).
     * 3. Open the encrypted store (via {@link #getEncrypted()}), write each present value
     *    and the marker, then commit synchronously (durability barrier).
     * 4. ONLY after step-3 commit succeeds: clear the plaintext entries from the legacy handle.
     *
     * Option A reasoning: using the same file name "credentials" means
     * {@code backup_descriptor.xml} requires no change (the existing exclude rule matches).
     * The ordering risk is mitigated by reading the raw plaintext handle BEFORE calling
     * {@link #getEncrypted()}, which opens EncryptedSharedPreferences over the same file.
     * The library encrypts the names too, so the readable entries stand beside the encrypted
     * ones until step 4 removes them; the commit in step 3 does not overwrite them.
     *
     * Contract: CNTR-MODERNIZATION-003 §Migration entry point
     */
    @Override
    public void migrateFromPlaintext() {
        // Step 2: Read legacy plaintext values into memory using a raw SharedPreferences
        // handle BEFORE opening EncryptedSharedPreferences over the same file.
        // This is the critical Option-A ordering step: we buffer the plaintext first,
        // then the encrypted store is constructed in step 3's getEncrypted() call.
        SharedPreferences legacy = appContext.getSharedPreferences(
                CREDENTIALS_FILE_NAME, Context.MODE_PRIVATE);

        String pw = legacy.getString("login_password", null);
        String at = legacy.getString("oauth2_token", null);
        String rt = legacy.getString("oauth2_refresh_token", null);

        // We call getEncrypted() here (which may construct the encrypted store for the first
        // time). After this call, any legacy plaintext in the raw file has already been
        // buffered into pw/at/rt above (Option-A ordering invariant preserved).
        // If the encrypted store cannot be opened (e.g., Keystore unavailable in unit-test
        // environments without AndroidKeyStore JCA provider), log a warning and return without
        // clearing plaintext. The migration will be retried on the next app launch.
        SharedPreferences enc;
        try {
            enc = getEncrypted();
        } catch (RuntimeException e) {
            // U-040 (BUG-008): Keystore failure — surface a persisted degraded-security signal
            // rather than silently swallowing the error. The plaintext credentials remain on disk
            // (safer than clearing them with no encrypted backup). MIGRATION_COMPLETE_KEY is NOT
            // written, so the next app launch will retry migrateFromPlaintext() automatically
            // once the Keystore recovers. The degraded flag gates backup and shows the error. It is
            // set also if the migration was complete long before (BUG-048).
            Log.w(TAG, "EncryptedPrefsSecretStore.migrateFromPlaintext(): encrypted store "
                    + "unavailable (Keystore failure), skipping migration. "
                    + "Credentials remain in plaintext. Will retry on next launch. Cause: " + e.getMessage());
            if (!isEncryptionDegraded()) {
                setEncryptionDegraded(true);
            }
            return;
        }

        // Step 1: the encrypted store is open. With the marker there, only tidy up (BUG-048).
        if (enc.contains(MIGRATION_COMPLETE_KEY)) {
            removeOldEntriesHeldByTheStore(legacy);
            removeTheMark();
            return;
        }

        // Step 3: Write each present value to the encrypted store, then write the marker,
        // then commit synchronously (the durability barrier). A value the store already holds
        // wins: nothing writes the readable entries any more, so it is never the older one.
        // Safety invariant: plaintext is NEVER cleared until this commit returns successfully.
        SharedPreferences.Editor editor = enc.edit();
        if (pw != null && get("login_password") == null) editor.putString("login_password", pw);
        if (at != null && get("oauth2_token") == null) editor.putString("oauth2_token", at);
        if (rt != null && get("oauth2_refresh_token") == null) editor.putString("oauth2_refresh_token", rt);
        editor.putString(MIGRATION_COMPLETE_KEY, "1");
        editor.commit();  // synchronous durability barrier — MUST be commit(), not apply()

        // Step 4: ONLY after step-3 commit succeeds, clear the legacy plaintext entries.
        legacy.edit()
              .remove("login_password")
              .remove("oauth2_token")
              .remove("oauth2_refresh_token")
              .commit();

        // U-040 (BUG-008): the store opened — remove the mark that an earlier start has set.
        removeTheMark();

        Log.i(TAG, "EncryptedPrefsSecretStore: plaintext-to-encrypted credential migration complete.");
    }

    /**
     * BUG-048: removes the readable entries that an interrupted migration has left, each only if the
     * store returns a value for it. One whose secret the store lacks or cannot decrypt stays: it can be
     * the only copy.
     */
    private void removeOldEntriesHeldByTheStore(SharedPreferences legacy) {
        SharedPreferences.Editor editor = legacy.edit();
        int removed = 0;
        for (String name : new String[] {"login_password", "oauth2_token", "oauth2_refresh_token"}) {
            if (legacy.contains(name) && get(name) != null) {
                editor.remove(name);
                removed++;
            }
        }
        if (removed > 0) {
            editor.commit();
            Log.i(TAG, "EncryptedPrefsSecretStore: removed " + removed
                    + " readable credential entries left by an interrupted migration");
        }
    }

    /** BUG-048: a start has opened the store. Writes nothing if the mark is not set. */
    private void removeTheMark() {
        if (isEncryptionDegraded()) {
            setEncryptionDegraded(false);
            Log.i(TAG, "EncryptedPrefsSecretStore: the credential store opens again; backups are no longer refused");
        }
    }

    /**
     * Returns {@code true} if the last start of the app could not open the credential store
     * (U-040 / BUG-008, BUG-048).
     *
     * <p>This flag is:
     * <ul>
     *   <li>Set ({@code true}) when {@link #getEncrypted()} throws during
     *       {@link #migrateFromPlaintext()}, indicating a Keystore failure.</li>
     *   <li>Cleared ({@code false}) by the next start that opens the store (BUG-048).</li>
     *   <li>Persisted in plaintext SharedPreferences so it survives restarts and is
     *       readable without requiring the encrypted store to be open.</li>
     * </ul>
     *
     * <p>Callers (e.g., {@code SmsBackupService}) may gate backup operations on this flag
     * returning {@code false}. Future UI layers may surface a user-visible warning when it
     * returns {@code true}.
     *
     * @return {@code true} iff the last start could not open the store.
     */
    @Override
    public boolean isEncryptionDegraded() {
        return appContext
                .getSharedPreferences(CREDENTIALS_FILE_NAME + "_meta", Context.MODE_PRIVATE)
                .getBoolean(ENCRYPTION_DEGRADED_KEY, false);
    }

    /**
     * Writes or clears the degraded-security flag in plaintext SharedPreferences.
     *
     * Uses a separate file ({@code credentials_meta}) rather than the default prefs file so
     * the flag does not pollute the app's main SharedPreferences namespace. Android's backup does
     * not leave this file out (BUG-042); on a new phone the first start that opens the store clears it.
     *
     * Not exposed publicly — only called by {@link #migrateFromPlaintext()}.
     */
    private void setEncryptionDegraded(boolean degraded) {
        appContext
                .getSharedPreferences(CREDENTIALS_FILE_NAME + "_meta", Context.MODE_PRIVATE)
                .edit()
                .putBoolean(ENCRYPTION_DEGRADED_KEY, degraded)
                .commit();
    }
}
