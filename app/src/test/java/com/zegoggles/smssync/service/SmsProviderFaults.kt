package com.zegoggles.smssync.service

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri

/** U-082: the SMS queries the app sends, told apart by their projection and selection. */
internal enum class SmsQuery {
    /** Skip: the date of the newest SMS. */
    NEWEST_DATE,
    /** Upgrade and Skip: the SMS that count as backed up. */
    SEED,
    /** The look-back below the watermark. */
    WINDOW,
    /** The SMS above the watermark. */
    FORWARD;

    companion object {
        fun of(projection: Array<out String>?, selection: String?): SmsQuery = when {
            selection == "type <> ?" -> NEWEST_DATE
            selection?.startsWith("date > ? AND date <= ? AND type <> ?") == true -> if (projection == null) WINDOW else SEED
            selection?.startsWith("date > ? AND type <> ?") == true -> FORWARD
            else -> throw AssertionError("SmsQuery: unrecognised selection [$selection]")
        }
    }
}

/** U-082: the cell ([row], [column]) throws from its read number [atRead] on (1 is the first). */
internal class CellFault(val row: Int, val column: String, val atRead: Int, val exception: () -> RuntimeException)

/**
 * U-082: a MatrixCursor that counts its moves and throws when the cell of [fault] is read with
 * getString or getLong. AbstractCursor.moveToPosition is final and calls onMove for every real move,
 * so onMove is where moves are counted; a move to where the cursor already is, before the first row
 * or behind the last one is not a move. Whether it was closed is isClosed.
 */
internal class WatchedCursor(private val names: Array<String>, private val fault: CellFault?) : MatrixCursor(names) {
    var moves = 0
        private set
    private var reads = 0

    override fun onMove(oldPosition: Int, newPosition: Int): Boolean {
        moves++
        return super.onMove(oldPosition, newPosition)
    }

    override fun getString(column: Int): String? {
        failIfMarked(column)
        return super.getString(column)
    }

    override fun getLong(column: Int): Long {
        failIfMarked(column)
        return super.getLong(column)
    }

    private fun failIfMarked(column: Int) {
        val f = fault ?: return
        if (position != f.row || names[column] != f.column) return
        reads++
        if (reads >= f.atRead) throw f.exception()
    }
}

/**
 * U-082 (BUG-031, item 7, row I-6): the SMS authority of a [ProviderDouble] that can fail. Every
 * call goes to [rows], which selects, sorts and records as before, and the result is copied into a
 * [WatchedCursor]. For a chosen query it can instead give another answer (null, an exception, or any
 * cursor), or return a cursor with one unreadable cell.
 *
 * Still not modelled: the paging of a real cursor window (a row too big for it, or a window that
 * cannot be filled, fails in the move and not in the read), and the database's own ordering of a
 * binary date (above every number); [rows] compares and sorts by the row's stored date.
 */
internal class SmsProviderFaults(private val rows: ProviderDouble) : ContentProvider() {
    private val answers = mutableMapOf<SmsQuery, () -> Cursor?>()
    private val cells = mutableMapOf<SmsQuery, CellFault>()
    private val returned = mutableListOf<Pair<SmsQuery, WatchedCursor>>()

    /** From now on [query] is answered by [answer], which returns a cursor or null, or throws. */
    fun answer(query: SmsQuery, answer: () -> Cursor?) { answers[query] = answer }

    /** From now on the cursors of [query] have an unreadable cell. */
    fun markCell(query: SmsQuery, fault: CellFault) { cells[query] = fault }

    /** Ends every fault. */
    fun clear() {
        answers.clear()
        cells.clear()
    }

    /** The cursor the last [query] returned. */
    fun lastCursor(query: SmsQuery): WatchedCursor = returned.last { it.first == query }.second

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
        answers[query]?.let { return it() }
        val source = rows.query(uri, projection, selection, selectionArgs, sortOrder) ?: return null
        val copy = WatchedCursor(source.columnNames, cells[query])
        while (source.moveToNext()) {
            copy.addRow(Array<Any?>(source.columnCount) { column ->
                when (source.getType(column)) {
                    Cursor.FIELD_TYPE_NULL -> null
                    Cursor.FIELD_TYPE_INTEGER -> source.getLong(column)
                    else -> source.getString(column)
                }
            })
        }
        source.close()
        returned.add(query to copy)
        return copy
    }
}
