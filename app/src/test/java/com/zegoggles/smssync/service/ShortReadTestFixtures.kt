package com.zegoggles.smssync.service

import android.content.ContentProvider
import android.content.ContentValues
import android.content.SharedPreferences
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import androidx.preference.PreferenceManager
import androidx.work.ListenableWorker
import androidx.work.testing.TestListenableWorkerBuilder
import com.zegoggles.smssync.preferences.Preferences
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout

/*
 * U-085: a message store that stops answering halfway, and a second thread between two looks at the
 * preferences. Every class here has "Test" in its name, so that the coverage report leaves it out.
 */

/** U-085: from row [row] on (0 is the first), in pass [pass] and every later one, a move answers false, or throws. */
internal class EarlyEndTestFault(val row: Int, val pass: Int = 1, val exception: (() -> RuntimeException)? = null)

/**
 * U-085: a cursor that keeps the number of rows it announced and stops handing them over, as Android's
 * cursor does when the provider's process dies between two pages. A pass begins with a move to row 0.
 */
internal class ShortReadTestCursor(names: Array<String>, private val fault: EarlyEndTestFault?) : MatrixCursor(names) {
    private var pass = 0

    override fun onMove(oldPosition: Int, newPosition: Int): Boolean {
        if (newPosition == 0) pass++
        if (fault != null && pass >= fault.pass && newPosition >= fault.row) {
            fault.exception?.let { throw it() }
            return false
        }
        return super.onMove(oldPosition, newPosition)
    }
}

/**
 * U-085: the SMS authority of a [ProviderDouble] whose answers can end early. Every query goes to [rows],
 * which selects, sorts and records as before; the result is copied into a [ShortReadTestCursor].
 */
internal class ShortReadTestProvider(private val rows: ProviderDouble) : ContentProvider() {
    private val faults = mutableMapOf<SmsQuery, EarlyEndTestFault>()
    private var rowWithoutKey: SmsQuery? = null
    /** Every query since the last [clear] and the cursor it got. */
    val answers = mutableListOf<Pair<SmsQuery, Cursor>>()

    fun endEarly(query: SmsQuery, fault: EarlyEndTestFault) { faults[query] = fault }

    /** The answers of [query] get one more row, at the end, whose date is not a number. */
    fun addRowWithoutKey(query: SmsQuery) { rowWithoutKey = query }

    fun clear() {
        faults.clear()
        rowWithoutKey = null
        answers.clear()
    }

    override fun onCreate() = true
    override fun getType(uri: Uri): String? = rows.getType(uri)
    override fun insert(uri: Uri, values: ContentValues?): Uri? = rows.insert(uri, values)
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?) =
        rows.update(uri, values, selection, selectionArgs)
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?) =
        rows.delete(uri, selection, selectionArgs)

    override fun query(uri: Uri, projection: Array<out String>?, selection: String?,
                       selectionArgs: Array<out String>?, sortOrder: String?): Cursor? {
        val query = SmsQuery.of(projection, selection)
        val source = rows.query(uri, projection, selection, selectionArgs, sortOrder) ?: return null
        val copy = ShortReadTestCursor(source.columnNames, faults[query])
        while (source.moveToNext()) {
            copy.addRow(Array<Any?>(source.columnCount) { column ->
                when (source.getType(column)) {
                    Cursor.FIELD_TYPE_NULL -> null
                    Cursor.FIELD_TYPE_INTEGER -> source.getLong(column)
                    else -> source.getString(column)
                }
            })
        }
        if (query == rowWithoutKey) copy.addRow(Array<Any?>(source.columnCount) { "not a number" })
        source.close()
        answers.add(query to copy)
        return copy
    }
}

/** U-085: the app's preferences. The hooks are called when a key has been looked up, before the app gets the answer. */
internal class WatchedTestPreferences(
    h: LateSmsHarness,
    private val afterContains: (key: String?) -> Unit = {},
    private val afterGetLong: (key: String?) -> Unit = {}
) : SharedPreferences by PreferenceManager.getDefaultSharedPreferences(h.context) {
    private val stored = PreferenceManager.getDefaultSharedPreferences(h.context)

    override fun contains(key: String?): Boolean = stored.contains(key).also { afterContains(key) }
    override fun getLong(key: String?, defValue: Long): Long = stored.getLong(key, defValue).also { afterGetLong(key) }
}

/** U-085: another operation of the app, on a thread of its own, begun while the calling thread stands between two reads. */
internal class SecondTestThread(private val action: () -> Unit) {
    var started = false
        private set
    private var failure: Throwable? = null
    private val thread = Thread { try { action() } catch (t: Throwable) { failure = t } }.apply { isDaemon = true }

    /**
     * Starts the operation and looks at it every 10 ms until it has ended, or has waited for a lock at 50
     * looks in a row: then the calling thread holds that lock, and the operation goes on once it is
     * released. Ends after 3000 looks at the latest.
     */
    fun startAndWatch(): String {
        started = true
        thread.start()
        var blocked = 0
        repeat(3_000) {
            thread.join(10)
            if (!thread.isAlive) return ENDED
            blocked = if (thread.state == Thread.State.BLOCKED) blocked + 1 else 0
            if (blocked == 50) return WAITS
        }
        return "has neither ended nor waited for a lock"
    }

    /** Waits for the end of the operation, a minute at most, and passes on its failure. */
    fun finish() {
        thread.join(6 * TURN_LIMIT_MS)
        failure?.let { throw it }
        check(started && !thread.isAlive) { "fixture: the other operation " + if (started) "has not ended" else "was never started" }
    }

    companion object {
        const val ENDED = "has ended"
        const val WAITS = "waits for the lock"
    }
}

/** U-085: an SMS as a restore inserts it. */
internal fun restoredTestSms(date: Long) = ContentValues().apply {
    put("date", date); put("address", "+15550300001"); put("body", "restored $date"); put("type", SmsFixture.INBOX); put("read", 1)
}

/** U-085: one restore through RestoreWorker's insert loop, which must succeed. */
internal fun LateSmsHarness.restoreInTest(vararg items: ContentValues) {
    val worker = TestListenableWorkerBuilder<RestoreWorker>(context)
        .setWorkerFactory(RestoreWorker.TestableRestoreWorkerFactory(InMemoryCheckpointStore(), RestoreInsertInterceptor.NoOp))
        .build()
    val result = runBlocking {
        withTimeout(6 * TURN_LIMIT_MS) { worker.executeRestoreWithValues(items.toList(), 0, Preferences(context), context, "u085") }
    }
    check(result is ListenableWorker.Result.Success) { "fixture: the restore ended with $result" }
}
