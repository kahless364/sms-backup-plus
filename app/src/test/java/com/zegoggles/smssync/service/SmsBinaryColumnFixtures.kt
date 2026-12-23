package com.zegoggles.smssync.service

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.database.sqlite.SQLiteException
import android.net.Uri

/**
 * U-079: a MatrixCursor that throws when a marked cell is read as text, as Android's CursorWindow
 * does for a binary (BLOB) value (a plain MatrixCursor would turn a byte array into a text). For a
 * marked cell isNull is false and getType is FIELD_TYPE_BLOB. [failures] is keyed by position and
 * column index and makes the exception to throw.
 *
 * Not modelled: a numeric read of a marked cell. On Android getLong throws for a BLOB too; here it
 * returns the stored value, so this cursor cannot show what a binary date does to Skip's newest-date query.
 */
internal class UnreadableCellCursor(
    columns: Array<String>,
    private val failures: Map<Pair<Int, Int>, () -> RuntimeException>
) : MatrixCursor(columns) {

    private fun failure(column: Int) = failures[position to column]

    override fun getString(column: Int): String? {
        failure(column)?.let { throw it() }
        return super.getString(column)
    }

    override fun isNull(column: Int): Boolean = failure(column) == null && super.isNull(column)

    override fun getType(column: Int): Int =
        if (failure(column) != null) Cursor.FIELD_TYPE_BLOB else super.getType(column)
}

/** U-079: the exception Android throws for a BLOB read as text; the message says it is the fixture's. */
internal fun blobReadAsText() = SQLiteException("fixture: BLOB read as text")

/** U-079: one SMS row (date, address, body), positioned on it; the columns in [failures] throw when read as text. */
internal fun smsRow(date: Any?, address: Any?, body: Any?,
                    failures: Map<String, () -> RuntimeException> = emptyMap()): Cursor {
    val columns = arrayOf("date", "address", "body")
    return UnreadableCellCursor(columns, failures.mapKeys { 0 to columns.indexOf(it.key) }).apply {
        addRow(arrayOf(date, address, body))
        moveToFirst()
    }
}

/**
 * U-079: the SMS authority of a [ProviderDouble], with cells that hold a binary value. Every call
 * goes to [rows], which selects, sorts and records as before; the result is copied into an
 * [UnreadableCellCursor], so whatever reads it (the fetch, the record, the converter, the merged
 * look-back cursor) meets the exception at the cell itself.
 *
 * Not modelled: the paging of a real cursor window, and SQLite's own ordering of a binary date
 * (a BLOB sorts above every number); [rows] compares and sorts by the row's stored date.
 */
internal class BinaryCellProvider(private val rows: ProviderDouble) : ContentProvider() {
    private val binary = mutableSetOf<Pair<Long, String>>()

    fun makeBinary(id: Long, column: String) {
        binary.add(id to column)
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
        val source = rows.query(uri, projection, selection, selectionArgs, sortOrder) ?: return null
        val ids = rows.queries.last().returnedIds
        val columns = source.columnNames
        val failures = mutableMapOf<Pair<Int, Int>, () -> RuntimeException>()
        ids.forEachIndexed { position, id ->
            columns.forEachIndexed { column, name ->
                if (id to name in binary) failures[position to column] = ::blobReadAsText
            }
        }
        val copy = UnreadableCellCursor(columns, failures)
        while (source.moveToNext()) {
            copy.addRow(Array<Any?>(columns.size) { column ->
                when (source.getType(column)) {
                    Cursor.FIELD_TYPE_NULL -> null
                    Cursor.FIELD_TYPE_INTEGER -> source.getLong(column)
                    else -> source.getString(column)
                }
            })
        }
        source.close()
        return copy
    }
}

/**
 * U-079: the MMS authority of a [ProviderDouble], which has no addresses and parts: this one also
 * answers the two queries the converter sends for a message (content://mms/ID/addr and
 * content://mms/ID/part). Every message has one recipient, [recipient], and one text part.
 */
internal class MmsWithAddressAndText(private val rows: ProviderDouble, private val recipient: String) : ContentProvider() {
    override fun onCreate() = true
    override fun getType(uri: Uri): String? = rows.getType(uri)
    override fun insert(uri: Uri, values: ContentValues?): Uri? = rows.insert(uri, values)
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?) =
        rows.update(uri, values, selection, selectionArgs)
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?) =
        rows.delete(uri, selection, selectionArgs)

    override fun query(uri: Uri, projection: Array<out String>?, selection: String?,
                       selectionArgs: Array<out String>?, sortOrder: String?): Cursor? =
        when (uri.pathSegments.drop(1)) {
            listOf("addr") -> MatrixCursor(arrayOf("address", "type")).apply {
                addRow(arrayOf<Any?>(recipient, PDU_TO))
                addRow(arrayOf<Any?>("insert-address-token", PDU_FROM))
            }
            listOf("part") -> MatrixCursor(arrayOf("_id", "ct", "cl", "text")).apply {
                addRow(arrayOf<Any?>(1L, "text/plain", null, "text of the MMS"))
            }
            else -> rows.query(uri, projection, selection, selectionArgs, sortOrder)
        }

    private companion object {
        const val PDU_FROM = 137
        const val PDU_TO = 151
    }
}
