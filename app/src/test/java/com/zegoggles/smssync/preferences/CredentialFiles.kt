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
