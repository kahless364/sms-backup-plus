package com.zegoggles.smssync.service

import android.content.ContentProvider
import android.content.ContentValues
import android.content.Context
import android.content.SharedPreferences
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import androidx.preference.PreferenceManager
import androidx.work.Configuration
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.testing.TestListenableWorkerBuilder
import androidx.work.testing.WorkManagerTestInitHelper
import com.fsck.k9.mail.Flag
import com.fsck.k9.mail.Message
import com.fsck.k9.mail.internet.TextBody
import com.zegoggles.smssync.contacts.ContactAccessor
import com.zegoggles.smssync.di.MailTransportFactory
import com.zegoggles.smssync.mail.ConversionResult
import com.zegoggles.smssync.mail.DataType
import com.zegoggles.smssync.mail.MessageConverter
import com.zegoggles.smssync.mail.transport.BackupFolderHandle
import com.zegoggles.smssync.mail.transport.FetchSpec
import com.zegoggles.smssync.mail.transport.MailMessageHandle
import com.zegoggles.smssync.mail.transport.MailTransport
import com.zegoggles.smssync.mail.transport.MailTransportTestFactories
import com.zegoggles.smssync.mail.transport.MessageImportResult
import com.zegoggles.smssync.preferences.AuthPreferences
import com.zegoggles.smssync.preferences.DataTypePreferences
import com.zegoggles.smssync.preferences.Preferences
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import org.robolectric.shadows.ShadowContentResolver
import java.util.Date
import java.util.concurrent.Executors

/** U-070: values the late-visible SMS tests share. */
internal object SmsFixture {
    const val INBOX = 1
    const val SENT = 2
    const val DRAFT = 3
    const val OUTBOX = 4
    const val HOUR = 3_600_000L
    /** W as REQ-MODERNIZATION-020 states it (6 hours); production reads SmsBackupWindow.LOOK_BACK_MS. */
    const val W_MS = 6 * HOUR
    /** The watermark most scenarios establish (epoch ms, 2023-11-14). */
    const val D = 1_700_000_000_000L
    /** IMAP user name; MessageConverter needs one (Address of null throws). Not an e-mail address. */
    const val OWNER = "backup-owner"
}

/**
 * U-070: a process death simulated inside a test. It propagates out of the restore loop
 * (executeRestoreWithValues catches only IllegalStateException). In the backup path doWork's
 * catch (e: Exception) turns it into Result.failure, after the same persisted state a real
 * death leaves (the throw comes before the commit).
 */
internal class SimulatedProcessDeath(message: String) : RuntimeException(message)

/** U-070: one row of a provider double. */
internal class ProviderRow(
    val id: Long,
    val date: Long,
    val address: String?,
    val body: String?,
    var type: Int,
    val person: Long?
) {
    var hidden = false
}

/** U-070: one query a provider double received, with the ids and dates it returned. */
internal class ProviderQuery(
    val uri: Uri,
    val projection: List<String>?,
    val selection: String?,
    val args: List<String>,
    val sortOrder: String?,
    val returnedIds: List<Long>,
    val returnedDates: List<Long>
) {
    /** The selection with each "?" replaced by its argument, e.g. "date > 2000 AND type <> 3". */
    val bound: String
        get() {
            var i = 0
            return (selection ?: "").replace(Regex("\\?")) { args.getOrElse(i++) { "?" } }
        }

    override fun toString() = "$uri [$bound] sort=$sortOrder returned=$returnedIds"
}

/**
 * U-070: a test-local provider for the SMS, MMS or call-log authority (a Fake Object). It
 * evaluates exactly the selection texts the app sends and throws AssertionError (not caught by
 * the workers' catch of Exception) on any other selection or sort order, records every query
 * with the rows it returned, and can add a row, change a row's type, hide a row until it is
 * released (Android 17's withholding as the app sees it) and store a row then throw from insert.
 */
internal class ProviderDouble(private val kind: DataType) : ContentProvider() {
    val rows = mutableListOf<ProviderRow>()
    val queries = mutableListOf<ProviderQuery>()
    /** When true, the next insert stores the row and then throws [SimulatedProcessDeath]. */
    var dieAfterNextInsert = false
    /**
     * Iteration 2 (B26): called with the selection text at the start of every query, before any
     * row is selected; a test uses it to run another writer between the app's reads. Null by
     * default, so the double behaves exactly as before.
     */
    var beforeQuery: ((String) -> Unit)? = null
    private var nextId = 1L

    fun add(date: Long, address: String?, body: String?, type: Int = SmsFixture.INBOX,
            person: Long? = null, id: Long? = null): Long {
        val rowId = id ?: nextId
        nextId = maxOf(nextId, rowId + 1)
        rows.add(ProviderRow(rowId, date, address, body, type, person))
        return rowId
    }

    fun row(id: Long): ProviderRow = rows.single { it.id == id }
    fun setType(id: Long, type: Int) { row(id).type = type }
    fun hide(id: Long) { row(id).hidden = true }
    fun release(id: Long) { row(id).hidden = false }
    fun clearQueries() = queries.clear()

    override fun onCreate() = true
    override fun getType(uri: Uri): String? = null
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?) = 0
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?) = 0

    override fun insert(uri: Uri, values: ContentValues?): Uri? {
        if (kind != DataType.SMS) throw AssertionError("ProviderDouble($kind): insert is served for SMS only")
        val v = values ?: return null
        val id = add(
            date = v.getAsString("date").toLong(),
            address = v.getAsString("address"),
            body = v.getAsString("body"),
            type = v.getAsInteger("type") ?: SmsFixture.INBOX
        )
        if (dieAfterNextInsert) {
            dieAfterNextInsert = false
            throw SimulatedProcessDeath("process died after the insert of row $id")
        }
        return Uri.parse("content://sms/$id")
    }

    override fun query(uri: Uri, projection: Array<out String>?, selection: String?,
                       selectionArgs: Array<out String>?, sortOrder: String?): Cursor? {
        beforeQuery?.invoke(selection.orEmpty())
        val args = selectionArgs?.toList() ?: emptyList()
        val match = matcher(selection, args)
        var selected = rows.filter { !it.hidden && match(it) }
        val sort = SORT.matchEntire(sortOrder ?: "date")
            ?: throw AssertionError("ProviderDouble($kind): unrecognised sort order [$sortOrder]")
        selected = if (sort.groupValues[1].isNotEmpty()) selected.sortedByDescending { it.date }
                   else selected.sortedBy { it.date }
        if (sort.groupValues[2].isNotEmpty()) selected = selected.take(sort.groupValues[2].toInt())
        val columns = projection?.toList() ?: allColumns()
        val cursor = MatrixCursor(columns.toTypedArray())
        selected.forEach { r -> cursor.addRow(columns.map { value(r, it) }.toTypedArray()) }
        queries.add(ProviderQuery(uri, projection?.toList(), selection, args, sortOrder,
            selected.map { it.id }, selected.map { it.date }))
        return cursor
    }

    private fun matcher(selection: String?, a: List<String>): (ProviderRow) -> Boolean {
        if (selection == null) {
            if (kind == DataType.SMS) throw AssertionError("ProviderDouble(SMS): query without selection")
            return { true }
        }
        FORWARD.matchEntire(selection)?.let { m ->
            val typeColumn = if (kind == DataType.MMS) "m_type" else "type"
            if (kind == DataType.CALLLOG || m.groupValues[1] != typeColumn) unknown(selection)
            val inGroup = groupFilter(m.groupValues[2], m.groupValues[3])
            return { it.date > a[0].toLong() && it.type != a[1].toInt() && inGroup(it) }
        }
        WINDOW.matchEntire(selection)?.let { m ->
            if (kind != DataType.SMS) unknown(selection)
            val inclusive = m.groupValues[1] == ">="
            val inGroup = groupFilter(m.groupValues[2], m.groupValues[3])
            return {
                (if (inclusive) it.date >= a[0].toLong() else it.date > a[0].toLong()) &&
                    it.date <= a[1].toLong() && it.type != a[2].toInt() && inGroup(it)
            }
        }
        when (selection) {
            "type <> ?" -> if (kind == DataType.SMS) return { it.type != a[0].toInt() }
            "date > ?" -> if (kind == DataType.CALLLOG) return { it.date > a[0].toLong() }
            "date = ? AND address = ? AND type = ?" -> if (kind == DataType.SMS) return {
                it.date.toString() == a[0] && it.address == a[1] && it.type.toString() == a[2]
            }
        }
        unknown(selection)
    }

    private fun unknown(selection: String): Nothing =
        throw AssertionError("ProviderDouble($kind): unrecognised selection [$selection]")

    private fun groupFilter(clause: String, ids: String): (ProviderRow) -> Boolean {
        if (clause.isEmpty()) return { true }
        val people = ids.split(",").filter { it.isNotEmpty() }.map { it.toLong() }.toSet()
        return { it.type == SmsFixture.SENT || (it.person != null && it.person in people) }
    }

    private fun allColumns(): List<String> = when (kind) {
        DataType.MMS -> listOf("_id", "thread_id", "date", "msg_box", "read", "m_type")
        DataType.CALLLOG -> listOf("_id", "number", "duration", "date", "type")
        else -> listOf("_id", "thread_id", "address", "person", "date", "read", "status", "type", "body")
    }

    private fun value(r: ProviderRow, column: String): Any? = when (column) {
        "_id" -> r.id
        "thread_id" -> 1L
        "address", "number" -> r.address
        "person" -> r.person
        "date" -> r.date
        "read" -> 1
        "status" -> -1
        "type", "m_type", "msg_box" -> r.type
        "body" -> r.body
        "duration" -> 0
        else -> throw AssertionError("ProviderDouble($kind): unknown column $column")
    }

    private companion object {
        const val GROUP = """( {2}AND \(type = 2 OR person IN \(([-0-9,]*)\)\))?"""
        val FORWARD = Regex("""^date > \? AND (type|m_type) <> \?$GROUP$""")
        val WINDOW = Regex("""^date (>|>=) \? AND date <= \? AND type <> \?$GROUP$""")
        val SORT = Regex("""^date( DESC)?(?: LIMIT ([0-9]+))?$""")
    }
}

/**
 * U-070: a Configurable Test Stub of the contacts provider: phone lookup by address, group
 * membership for one group query, and no e-mail addresses.
 */
internal class ContactsProviderDouble : ContentProvider() {
    /** address -> (contact id, raw contact id) */
    val contacts = mutableMapOf<String, Pair<Long, Long>>()
    /** group row id -> member addresses */
    val groups = mutableMapOf<Long, MutableList<String>>()

    override fun onCreate() = true
    override fun getType(uri: Uri): String? = null
    override fun insert(uri: Uri, values: ContentValues?): Uri? = throw AssertionError("contacts insert")
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?) = 0
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?) = 0

    override fun query(uri: Uri, projection: Array<out String>?, selection: String?,
                       selectionArgs: Array<out String>?, sortOrder: String?): Cursor? {
        val segments = uri.pathSegments
        return when {
            segments.size == 2 && segments[0] == "phone_lookup" ->
                MatrixCursor(arrayOf("_id", "display_name")).apply {
                    contacts[segments[1]]?.let { addRow(arrayOf<Any>(it.first, "Contact ${it.first}")) }
                }
            segments == listOf("data") && selection == "data1 = ? AND mimetype = ?" ->
                MatrixCursor(arrayOf("contact_id", "raw_contact_id", "data1")).apply {
                    val group = selectionArgs!![0].toLong()
                    groups[group].orEmpty().mapNotNull { contacts[it] }
                        .forEach { addRow(arrayOf<Any>(it.first, it.second, group)) }
                }
            segments == listOf("data", "emails") -> MatrixCursor(arrayOf("data1"))
            else -> throw AssertionError("ContactsProviderDouble: unexpected query $uri [$selection]")
        }
    }
}

/** U-070: one message the recording transport appended (at sign written as "(at)" in every text). */
internal class AppendedMessage(
    val folder: String?,
    val messageId: String?,
    val smsId: String?,
    val date: String?,
    val address: String?,
    val body: String?,
    /** Folder, every header except X-smssync-backup-time and X-smssync-version (sorted), SEEN, body. */
    val canonical: String
) {
    val triple: String get() = "$date|$address|$body"
}

/**
 * U-070: a Test Spy of the MailTransport port. Records every port call and, for every appended
 * message, its Message-ID, X-smssync-id, date, address and body; returns the result's max date
 * as the real adapter does. Can fail at each point before the server's confirmation, record and
 * then fail (a death after the confirmation), and serve SMS items to a restore.
 */
internal class RecordingTransport : MailTransport {
    val appended = mutableListOf<AppendedMessage>()
    val calls = mutableListOf<String>()
    var onCheckSettings: (() -> Unit)? = null
    var onOpenFolder: (() -> Unit)? = null
    var beforeAppend: (() -> Unit)? = null
    var afterAppendRecorded: (() -> Unit)? = null
    /** SMS items served to a restore: getMessages on the SMS folder returns one handle each. */
    var restoreItems: List<ContentValues> = emptyList()
    private var openedType: DataType? = null
    private var openedFolder: String? = null

    fun count(call: String) = calls.count { it == call }

    override fun checkSettings() {
        calls.add("checkSettings")
        onCheckSettings?.invoke()
    }

    override fun openFolder(type: DataType?, prefs: DataTypePreferences?): BackupFolderHandle {
        calls.add("openFolder")
        onOpenFolder?.invoke()
        openedType = type
        openedFolder = if (type != null) prefs?.getFolder(type) else null
        return MailTransportTestFactories.createFolderHandle()
    }

    override fun appendMessages(folder: BackupFolderHandle?, result: ConversionResult?): Long {
        calls.add("appendMessages")
        beforeAppend?.invoke()
        val r = result!!
        r.messages.forEach { appended.add(describe(it)) }
        afterAppendRecorded?.invoke()
        return r.maxDate
    }

    override fun getMessages(folder: BackupFolderHandle?, max: Int, flagged: Boolean,
                             since: Date?): MutableList<MailMessageHandle> {
        calls.add("getMessages")
        return if (openedType == DataType.SMS) {
            restoreItems.indices.map { MailTransportTestFactories.createHandle("restore-$it") }.toMutableList()
        } else mutableListOf()
    }

    override fun fetch(folder: BackupFolderHandle?, handles: MutableList<MailMessageHandle>?, profile: FetchSpec?) {
        calls.add("fetch")
    }

    override fun closeFolders() {
        calls.add("closeFolders")
    }

    override fun importMessageBody(folder: BackupFolderHandle?, handle: MailMessageHandle?,
                                   converter: MessageConverter?): MessageImportResult {
        calls.add("importMessageBody")
        val uid = handle?.uid ?: "unknown"
        return MessageImportResult(uid, DataType.SMS, ContentValues(restoreItems[uid.removePrefix("restore-").toInt()]))
    }

    private fun describe(m: Message): AppendedMessage {
        fun at(s: String?) = s?.replace("@", "(at)")
        fun h(name: String) = at(m.getHeader(name)?.firstOrNull())
        val headers = m.headerNames.orEmpty()
            .filter { it != "X-smssync-backup-time" && it != "X-smssync-version" }
            .sorted()
            .joinToString(";") { name -> name + "=" + m.getHeader(name).orEmpty().joinToString(",") }
        val body = (m.body as? TextBody)?.rawText
        return AppendedMessage(
            openedFolder, h("Message-ID"), h("X-smssync-id"), h("X-smssync-date"), h("X-smssync-address"), body,
            at("folder=$openedFolder|$headers|seen=${m.isSet(Flag.SEEN)}|body=$body")!!
        )
    }
}

/** U-070: a Decorator over SharedPreferences that records, for each commit(), the keys it wrote or removed. */
internal class CountingSharedPreferences(private val delegate: SharedPreferences) : SharedPreferences by delegate {
    val commits = mutableListOf<Set<String>>()
    var applies = 0
        private set

    override fun edit(): SharedPreferences.Editor = KeyRecordingEditor(delegate.edit())

    private inner class KeyRecordingEditor(private val editor: SharedPreferences.Editor) : SharedPreferences.Editor {
        private val keys = linkedSetOf<String>()
        private fun record(key: String?): SharedPreferences.Editor { keys.add(key ?: "<null>"); return this }
        override fun putString(key: String?, value: String?): SharedPreferences.Editor { editor.putString(key, value); return record(key) }
        override fun putStringSet(key: String?, values: MutableSet<String>?): SharedPreferences.Editor { editor.putStringSet(key, values); return record(key) }
        override fun putInt(key: String?, value: Int): SharedPreferences.Editor { editor.putInt(key, value); return record(key) }
        override fun putLong(key: String?, value: Long): SharedPreferences.Editor { editor.putLong(key, value); return record(key) }
        override fun putFloat(key: String?, value: Float): SharedPreferences.Editor { editor.putFloat(key, value); return record(key) }
        override fun putBoolean(key: String?, value: Boolean): SharedPreferences.Editor { editor.putBoolean(key, value); return record(key) }
        override fun remove(key: String?): SharedPreferences.Editor { editor.remove(key); return record(key) }
        override fun clear(): SharedPreferences.Editor { editor.clear(); return record("<clear>") }
        override fun commit(): Boolean { commits.add(keys.toSet()); return editor.commit() }
        override fun apply() { applies++; editor.apply() }
    }
}

/** U-070: registers [provider] for [authority] with Robolectric's content resolver. */
internal fun registerProvider(context: Context, authority: String, provider: ContentProvider) {
    provider.attachInfo(context, null)
    ShadowContentResolver.registerProviderInternal(authority, provider)
}

/**
 * U-070: the shared set-up: an SMS provider double, the test WorkManager, an IMAP user name,
 * and one backup through BackupWorker.doWork (the production entry) with a given transport.
 */
internal class LateSmsHarness(val context: Context) {
    val sms = ProviderDouble(DataType.SMS)
    val preferences = Preferences(context)
    val dataTypePreferences: DataTypePreferences get() = preferences.dataTypePreferences

    init {
        registerProvider(context, "sms", sms)
        AuthPreferences(context).setImapUser(SmsFixture.OWNER)
        val config = Configuration.Builder()
            .setMinimumLoggingLevel(android.util.Log.DEBUG)
            .setExecutor(Executors.newSingleThreadExecutor())
            .setWorkerFactory(BackupWorker.TestableBackupWorkerFactory())
            .build()
        WorkManagerTestInitHelper.initializeTestWorkManager(context, config)
    }

    fun registerMms(): ProviderDouble = ProviderDouble(DataType.MMS).also { registerProvider(context, "mms", it) }
    fun registerCallLog(): ProviderDouble = ProviderDouble(DataType.CALLLOG).also { registerProvider(context, "call_log", it) }
    fun registerContacts(): ContactsProviderDouble =
        ContactsProviderDouble().also { registerProvider(context, "com.android.contacts", it) }

    fun setMaxItemsPerSync(n: Int) {
        PreferenceManager.getDefaultSharedPreferences(context).edit().putString("max_items_per_sync", n.toString()).commit()
    }

    fun watermark(): Long = dataTypePreferences.getMaxSyncedDate(DataType.SMS)

    /**
     * One backup through doWork (tag MANUAL, or SKIP when [skip]). [sharedPreferences] replaces
     * the worker's preferences object; [engine] may replace its WorkerEngineFactory.
     *
     * U-085: the run has the limit of [bounded]. A backup that waits for a turn nobody gives back is
     * suspended; without a limit it would hold the whole test run and name no test. The limit ends a run
     * only where it suspends, not inside a call that blocks its thread.
     */
    fun backup(transport: MailTransport, skip: Boolean = false, sharedPreferences: SharedPreferences? = null,
               engine: ((WorkerEngineFactory) -> WorkerEngineFactory)? = null): ListenableWorker.Result {
        val factory = object : WorkerFactory() {
            override fun createWorker(appContext: Context, workerClassName: String,
                                      workerParameters: WorkerParameters): ListenableWorker? {
                if (workerClassName != BackupWorker::class.java.name) return null
                val prefs = if (sharedPreferences != null) Preferences(appContext, sharedPreferences) else Preferences(appContext)
                val authPrefs = AuthPreferences(appContext)
                val engineFactory = WorkerEngineFactory(appContext, prefs, authPrefs)
                return BackupWorker(appContext, workerParameters, prefs, authPrefs, MailTransportFactory { transport },
                    ContactAccessor(), engine?.invoke(engineFactory) ?: engineFactory)
            }
        }
        val worker = TestListenableWorkerBuilder<BackupWorker>(context)
            .setWorkerFactory(factory)
            .setTags(listOf(if (skip) BackupType.SKIP.name else BackupType.MANUAL.name))
            .build() as BackupWorker
        return runBlocking {
            withTimeoutOrNull(6 * TURN_LIMIT_MS) { worker.doWork() }
                ?: throw AssertionError("the backup has not ended within ${6 * TURN_LIMIT_MS} ms: does an earlier one still have the turn?")
        }
    }

    /** One backup with a fresh recording transport; returns the transport. */
    fun backupRecording(): RecordingTransport = RecordingTransport().also { backup(it) }
}
