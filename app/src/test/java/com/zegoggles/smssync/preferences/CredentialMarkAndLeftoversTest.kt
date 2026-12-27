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
