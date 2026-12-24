package com.zegoggles.smssync.service

import android.content.ContentValues
import android.content.SharedPreferences
import android.database.MatrixCursor
import androidx.work.testing.TestListenableWorkerBuilder
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.mail.DataType
import com.zegoggles.smssync.preferences.Preferences
import com.zegoggles.smssync.preferences.SmsBackupWindow
import com.zegoggles.smssync.service.SmsFixture.D
import com.zegoggles.smssync.service.SmsFixture.HOUR
import com.zegoggles.smssync.service.SmsFixture.INBOX
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/**
 * U-070, additions asked for by its code review. M-2: overlapping runs lose no message and upload
 * each at most twice, and the record's lock keeps every entry. L-3: the widened row limit, a
 * rejected row above the watermark, and equal dates split by the per-run limit.
 *
 * The two overlap tests run one fixed interleaving each, on one thread, through the hooks of the
 * provider double and the recording transport. They do not explore other interleavings.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class LateVisibleSmsOverlapAndGuardsTest {

    private lateinit var h: LateSmsHarness

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        h = LateSmsHarness(RuntimeEnvironment.application)
    }

    private fun ids(t: RecordingTransport) = t.appended.map { it.smsId!!.toLong() }

    /** Uploads one row at D, so the watermark is D, the record holds it and the marker exists. */
    private fun establishWatermarkAtD(): Long {
        val id = h.sms.add(D, "+15550100009", "watermark row")
        assertThat(ids(h.backupRecording())).containsExactly(id)
        assertThat(h.watermark()).isEqualTo(D)
        return id
    }

    /** Runs [action] once, at the start of the next forward SMS query (after the window query returned). */
    private fun duringTheNextForwardQuery(action: () -> Unit) {
        h.sms.beforeQuery = { selection ->
            if (selection.startsWith("date > ? AND type <> ?")) {
                h.sms.beforeQuery = null
                action()
            }
        }
    }

    private fun assertEachUploadedOnceOrTwice(rows: Collection<Long>, uploads: List<Long>) {
        val counts = uploads.groupingBy { it }.eachCount()
        rows.forEach { assertWithMessage("uploads of row $it (all uploads: $uploads)").that(counts[it] ?: 0).isIn(1..2) }
    }

    private fun smsValues(date: Long, address: String, body: String) = ContentValues().apply {
        put("date", date); put("address", address); put("body", body); put("type", INBOX); put("read", 1)
    }

    private fun restore(vararg items: ContentValues) {
        val worker = TestListenableWorkerBuilder<RestoreWorker>(h.context)
            .setWorkerFactory(RestoreWorker.TestableRestoreWorkerFactory(InMemoryCheckpointStore(), RestoreInsertInterceptor.NoOp))
            .build() as RestoreWorker
        runBlocking { worker.executeRestoreWithValues(items.toList(), 0, h.preferences, h.context, "u070_overlap_restore") }
    }

    // ---- M-2: overlapping runs ---------------------------------------------------------------

    /**
     * A second backup starts beside the first, at two points in turn, and waits for it (U-086; until
     * then it ran inside the first, and a row could be uploaded twice).
     *
     * (a) At the start of the first run's forward query.
     * (b) At the first run's login, after it selected its rows and before it uploaded any, with
     * newer SMS arriving in between: the second run uploads those.
     *
     * After each: every row uploaded once, the watermark at the newest row's date, and a third run
     * uploads nothing.
     */
    @Test
    fun overlap_secondBackupInsideTheFirst_noRowLost_atMostTwice_thirdRunUploadsNothing() {
        establishWatermarkAtD()
        TurnBench(h).use { bench ->
            val rowsA = listOf(
                h.sms.add(D - 2 * HOUR, "+15550100001", "late 1"),
                h.sms.add(D - HOUR, "+15550100002", "late 2"),
                h.sms.add(D + 1000, "+15550100003", "forward 1"),
                h.sms.add(D + 2000, "+15550100004", "forward 2")
            )
            val atTheQuery = bench.gate()
            duringTheNextForwardQuery { atTheQuery.pass() }
            assertThat(uploadsOfTwoBackups(bench, atTheQuery, TurnBackup(h, BackupType.BROADCAST_INTENT))).containsExactlyElementsIn(rowsA)
            assertThat(h.watermark()).isEqualTo(D + 2000)
            assertAThirdRunUploadsNothing()

            val rowsB = mutableListOf(
                h.sms.add(D - 90 * 60_000L, "+15550100005", "late 3"),
                h.sms.add(D - 30 * 60_000L, "+15550100006", "late 4")
            )
            val atTheLogin = bench.gate()
            val first = TurnBackup(h, BackupType.BROADCAST_INTENT)
            first.transport.onCheckSettings = {
                rowsB += h.sms.add(D + 3000, "+15550100007", "arrived during the first run 1")
                rowsB += h.sms.add(D + 4000, "+15550100008", "arrived during the first run 2")
                atTheLogin.pass()
            }
            assertThat(uploadsOfTwoBackups(bench, atTheLogin, first)).containsExactlyElementsIn(rowsB)
            assertWithMessage("watermark after both runs").that(h.watermark()).isEqualTo(D + 4000)
            assertAThirdRunUploadsNothing()
        }
    }

    private fun assertAThirdRunUploadsNothing() {
        val third = TurnBackup(h, BackupType.MANUAL)
        bounded {
            arrive(third)
            assertWithMessage("end of the third backup").that(third.awaitEnd()).isEqualTo("success")
        }
        assertWithMessage("uploads of the third backup").that(third.uploads).isEmpty()
    }

    /** [first] is held at [gate]; a manual backup starts and waits; the gate opens and both end. What both uploaded. */
    private fun uploadsOfTwoBackups(bench: TurnBench, gate: Gate, first: TurnBackup): List<Long> {
        val second = TurnBackup(h, BackupType.MANUAL)
        bench.beside(first)
        gate.awaitReached()
        bounded {
            arrive(second)
            assertWithMessage("the second backup while the first is held").that(second.situation()).isEqualTo("waits")
            gate.open()
            assertWithMessage("end of the first backup").that(first.finish()).isEqualTo("success")
            assertWithMessage("end of the second backup").that(second.awaitEnd()).isEqualTo("success")
        }
        return first.uploads + second.uploads
    }

    /**
     * A restore runs at the start of the backup's forward query, after its window query returned.
     * The first restored row raises the watermark by three hours; the write-ahead entry of the
     * second prunes the record against it, so the entry of "backed up before" (4 h below the old
     * watermark) goes. Every phone row is uploaded, also the late one that the raise left more
     * than W below the watermark; no row is uploaded more than twice over all runs (the one whose
     * entry was pruned may be: accepted limitation); no restored row is uploaded.
     */
    @Test
    fun overlap_restoreRaisesTheWatermarkAndPrunesInsideABackup_noRowLost_atMostOneDuplicate() {
        val backedUp = listOf(
            h.sms.add(D - 4 * HOUR, "+15550100001", "backed up before"),
            h.sms.add(D, "+15550100009", "watermark row")
        )
        val uploads = ids(h.backupRecording()).toMutableList()
        assertThat(uploads).containsExactlyElementsIn(backedUp)
        assertThat(h.watermark()).isEqualTo(D)

        val pending = listOf(
            h.sms.add(D - 5 * HOUR, "+15550100002", "late, outside the window after the raise"),
            h.sms.add(D - HOUR, "+15550100003", "late, inside the window after the raise"),
            h.sms.add(D + 1000, "+15550100004", "forward")
        )
        val phoneRows = backedUp + pending
        duringTheNextForwardQuery {
            restore(smsValues(D + 3 * HOUR, "+15550300001", "restored, raises the watermark"),
                    smsValues(D + 2 * HOUR, "+15550300002", "restored, prunes the record"))
            assertThat(h.watermark()).isEqualTo(D + 3 * HOUR)
            assertWithMessage("oldest entry after the restore's pruning")
                .that(h.dataTypePreferences.getSmsBackupRecord().first().substringBefore(':').toLong()).isEqualTo(D)
        }
        uploads += ids(h.backupRecording())
        assertWithMessage("the restore ran inside the backup").that(h.sms.rows).hasSize(phoneRows.size + 2)
        uploads += ids(h.backupRecording())

        assertEachUploadedOnceOrTwice(phoneRows, uploads)
        assertWithMessage("uploads of restored rows").that(uploads - phoneRows.toSet()).isEmpty()
        assertThat(h.watermark()).isEqualTo(D + 3 * HOUR)
        assertThat(h.backupRecording().appended).isEmpty()
    }

    /**
     * Two threads, each with its own DataTypePreferences over the same preferences, write
     * [ENTRIES] different rows each: one as a backup does (upload commit, examined row), the other
     * as a restore and the upgrade seeding do. Every entry is there afterwards. Skip and Reset
     * take the same lock but replace or clear state, so they are not part of this test.
     *
     * The preferences are held in memory: with the real file, the disk write of every commit() is
     * so much longer than the read-modify-write that two unlocked threads can miss each other for
     * a whole run, and the test would pass without the lock.
     */
    @Test
    fun recordLock_twoThreadsWithSeparatePreferences_everyEntryIsKept() {
        fun address(i: Int) = "+1555${1_000_000 + i}"
        val expected = (0 until 2 * ENTRIES).map { SmsBackupWindow.entryOf((D + it).toString(), address(it), "body $it")!! }
        val shared = InMemorySharedPreferences()
        val backupPreferences = Preferences(h.context, shared).dataTypePreferences
        val restorePreferences = Preferences(h.context, shared).dataTypePreferences
        assertThat(backupPreferences).isNotSameInstanceAs(restorePreferences)

        val ready = CountDownLatch(2)
        val go = CountDownLatch(1)
        val threads = Executors.newFixedThreadPool(2)
        fun start(indices: IntRange, write: (Int) -> Unit) = threads.submit {
            ready.countDown()
            go.await()
            indices.forEach(write)
        }
        try {
            val backup = start(0 until ENTRIES) { i ->
                if (i % 2 == 0) {
                    val row = mapOf("date" to (D + i).toString(), "address" to address(i), "body" to "body $i")
                    backupPreferences.setMaxSyncedDateAfterAppend(DataType.SMS, D + i, listOf(row))
                } else {
                    val row = MatrixCursor(arrayOf("date", "address", "body"))
                    row.addRow(arrayOf<Any>(D + i, address(i), "body $i"))
                    row.moveToFirst()
                    backupPreferences.recordExaminedSms(row)
                }
            }
            val restore = start(ENTRIES until 2 * ENTRIES) { i ->
                if (i % 2 == 0) restorePreferences.recordRestoredSms(smsValues(D + i, address(i), "body $i"))
                else restorePreferences.seedSmsBackupRecord(listOf(expected[i]))
            }
            ready.await()
            go.countDown()
            // The limit only stops a hung run; it is not a wait the result depends on.
            backup.get(5, TimeUnit.MINUTES)
            restore.get(5, TimeUnit.MINUTES)
        } finally {
            threads.shutdownNow()
        }

        val record = Preferences(h.context, shared).dataTypePreferences.getSmsBackupRecord()
        assertWithMessage("entries lost, of ${expected.size}").that(expected.count { it !in record }).isEqualTo(0)
        assertThat(record).hasSize(expected.size)
    }

    // ---- L-3: guards ---------------------------------------------------------------------------

    /**
     * Limit 2, two rows above the watermark that the converter rejects (empty address) and one
     * genuine later row. The first run examines the two; from then on they are recorded, stay above
     * the watermark and are returned by every forward query, so its LIMIT must allow for them.
     */
    @Test
    fun widenedLimit_recordedRowsAboveTheWatermark_doNotStarveALaterRow() {
        establishWatermarkAtD()
        h.sms.add(D + 1000, "", "no address 1")
        h.sms.add(D + 2000, "", "no address 2")
        val genuine = h.sms.add(D + 3000, "+15550100001", "genuine")
        h.setMaxItemsPerSync(2)
        val uploads = ids(h.backupRecording()) + ids(h.backupRecording())
        assertWithMessage("uploads of the first two runs").that(uploads).containsExactly(genuine)
        assertThat(h.watermark()).isEqualTo(D + 3000)
        assertThat(h.backupRecording().appended).isEmpty()
    }

    /**
     * A row the converter rejects (empty address) above an existing watermark: recorded by the run
     * that examined it, without moving the watermark; the next run does not try it again (no
     * transport call); a later row is still uploaded.
     */
    @Test
    fun rejectedRowAboveTheWatermark_recorded_notTriedAgain_laterRowUploaded() {
        establishWatermarkAtD()
        h.sms.add(D + 1000, "", "no address")
        assertThat(h.backupRecording().appended).isEmpty()
        assertThat(h.watermark()).isEqualTo(D)
        assertWithMessage("transport calls of the run after the row was examined")
            .that(h.backupRecording().calls).isEmpty()
        assertThat(h.dataTypePreferences.getSmsBackupRecord())
            .contains(SmsBackupWindow.entryOf((D + 1000).toString(), "", "no address"))

        val later = h.sms.add(D + 2000, "+15550100001", "later")
        assertThat(ids(h.backupRecording())).containsExactly(later)
        assertThat(h.watermark()).isEqualTo(D + 2000)
        assertThat(h.backupRecording().calls).isEmpty()
    }

    /**
     * Two rows with the same date (different senders) and limit 1: the first run uploads one and
     * moves the watermark to their common date, the second run uploads the other, a third none.
     */
    @Test
    fun equalDatesSplitByTheLimit_bothUploadedAcrossTwoRuns_neitherTwice() {
        establishWatermarkAtD()
        val twins = listOf(h.sms.add(D + 1000, "+15550100001", "same date 1"),
                           h.sms.add(D + 1000, "+15550100002", "same date 2"))
        h.setMaxItemsPerSync(1)
        val first = ids(h.backupRecording())
        assertThat(first).hasSize(1)
        assertThat(h.watermark()).isEqualTo(D + 1000)
        assertWithMessage("uploads of the first two runs")
            .that(first + ids(h.backupRecording())).containsExactlyElementsIn(twins)
        assertThat(h.backupRecording().appended).isEmpty()
    }

    private companion object {
        /** Rows each thread writes in the lock test. */
        const val ENTRIES = 300
    }
}

/**
 * U-070: SharedPreferences held in memory, for the lock test and, since U-080, for the record-size
 * test (SmsBackupRecordSizeTest). As in the platform's class, each read and each commit() is atomic
 * and visible to every thread; a read followed by a commit is not. Listeners are never called.
 */
internal class InMemorySharedPreferences : SharedPreferences {
    private val lock = Any()
    private val values = mutableMapOf<String?, Any?>()

    private inline fun <reified T> read(key: String?, default: T): T = synchronized(lock) { values[key] as? T ?: default }

    override fun getAll(): MutableMap<String?, Any?> = synchronized(lock) { values.toMutableMap() }
    override fun getString(key: String?, defValue: String?): String? = read(key, defValue)
    override fun getStringSet(key: String?, defValues: MutableSet<String>?): MutableSet<String>? = read(key, defValues)
    override fun getInt(key: String?, defValue: Int): Int = read(key, defValue)
    override fun getLong(key: String?, defValue: Long): Long = read(key, defValue)
    override fun getFloat(key: String?, defValue: Float): Float = read(key, defValue)
    override fun getBoolean(key: String?, defValue: Boolean): Boolean = read(key, defValue)
    override fun contains(key: String?): Boolean = synchronized(lock) { key in values }
    override fun registerOnSharedPreferenceChangeListener(l: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit
    override fun unregisterOnSharedPreferenceChangeListener(l: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit

    override fun edit(): SharedPreferences.Editor = object : SharedPreferences.Editor {
        private val changes = mutableListOf<() -> Unit>()
        private fun put(key: String?, value: Any?): SharedPreferences.Editor {
            changes += { if (value == null) values.remove(key) else values[key] = value }
            return this
        }
        override fun putString(key: String?, value: String?) = put(key, value)
        override fun putStringSet(key: String?, values: MutableSet<String>?) = put(key, values)
        override fun putInt(key: String?, value: Int) = put(key, value)
        override fun putLong(key: String?, value: Long) = put(key, value)
        override fun putFloat(key: String?, value: Float) = put(key, value)
        override fun putBoolean(key: String?, value: Boolean) = put(key, value)
        override fun remove(key: String?) = put(key, null)
        override fun clear(): SharedPreferences.Editor { changes.add(0) { values.clear() }; return this }
        override fun commit(): Boolean { synchronized(lock) { changes.forEach { it() } }; return true }
        override fun apply() { commit() }
    }
}
