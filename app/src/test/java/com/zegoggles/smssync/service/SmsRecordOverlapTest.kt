package com.zegoggles.smssync.service

import android.content.ContentValues
import android.content.SharedPreferences
import android.database.sqlite.SQLiteException
import android.provider.CallLog
import android.util.Log
import androidx.preference.PreferenceManager
import androidx.work.ListenableWorker
import androidx.work.testing.TestListenableWorkerBuilder
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.mail.DataType
import com.zegoggles.smssync.preferences.DataTypePreferences
import com.zegoggles.smssync.preferences.Preferences
import com.zegoggles.smssync.preferences.SmsBackupWindow
import com.zegoggles.smssync.service.SmsFixture.D
import com.zegoggles.smssync.service.SmsFixture.HOUR
import com.zegoggles.smssync.service.SmsFixture.INBOX
import com.zegoggles.smssync.service.SmsFixture.SENT
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLog

/**
 * U-084 (BUG-031, items 4, 6, 8 and 10): a restore or a Reset that overlaps a backup loses no late
 * SMS, lowers no watermark and causes no second upload; a second backup causes none that the first
 * could have known of; recorded rows do not use up the per-run limit; the log says what happened to
 * the watermark; and the window cursor is closed when the forward query fails. Backups run through
 * BackupWorker.doWork, restores through RestoreWorker's insert loop, three tests call the fetch or
 * the preferences directly.
 *
 * Every overlap is one fixed interleaving. Between two queries the other operation runs on the same
 * thread, from the provider double's hook. Between two reads of the preferences it runs on a thread
 * of its own ([OtherOperation]): a lock does not hold up the thread that has it, so an operation on
 * the same thread would show nothing.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class SmsRecordOverlapTest {

    private lateinit var h: LateSmsHarness

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        h = LateSmsHarness(RuntimeEnvironment.application)
    }

    /** One backup, which must succeed. */
    private fun backup(sharedPreferences: SharedPreferences? = null): RecordingTransport {
        val transport = RecordingTransport()
        assertThat(h.backup(transport, sharedPreferences = sharedPreferences))
            .isInstanceOf(ListenableWorker.Result.Success::class.java)
        return transport
    }

    private fun ids(t: RecordingTransport) = t.appended.map { it.smsId!!.toLong() }

    private fun restored(date: Long) = ContentValues().apply {
        put("date", date); put("address", "+15550300001"); put("body", "restored $date"); put("type", INBOX); put("read", 1)
    }

    /** One restore of [items], which must succeed. */
    private fun restore(preferences: Preferences, vararg items: ContentValues) {
        val worker = TestListenableWorkerBuilder<RestoreWorker>(h.context)
            .setWorkerFactory(RestoreWorker.TestableRestoreWorkerFactory(InMemoryCheckpointStore(), RestoreInsertInterceptor.NoOp))
            .setRunAttemptCount(0)
            .setTags(emptyList())
            .build() as RestoreWorker
        val result = runBlocking { worker.executeRestoreWithValues(items.toList(), 0, preferences, h.context, "u084_overlap") }
        assertThat(result).isInstanceOf(ListenableWorker.Result.Success::class.java)
    }

    /** The first row raises the watermark to D + 3 h; the entry of the second prunes the record up to D - 3 h. */
    private fun restoreThatPrunes() = restore(h.preferences, restored(D + 3 * HOUR), restored(D + 2 * HOUR))

    /** Runs [action] once, at the start of the next query whose selection begins with [selection]. */
    private fun atTheNextQuery(selection: String, action: () -> Unit) {
        h.sms.beforeQuery = {
            if (it.startsWith(selection)) {
                h.sms.beforeQuery = null
                action()
            }
        }
    }

    // ---- AC-1 ------------------------------------------------------------------------------------

    /** AC-1: a backup commits D + 2 h after the restore has read the watermark for its raise to D + 1 h. */
    @Test
    fun restoreRaise_overlappingBackup() {
        h.dataTypePreferences.setMaxSyncedDate(DataType.SMS, D)
        val backupPreferences = Preferences(h.context).dataTypePreferences
        val row = mapOf("date" to (D + 2 * HOUR).toString(), "address" to PHONE, "body" to "uploaded meanwhile")
        val commit = OtherOperation { backupPreferences.setMaxSyncedDateAfterAppend(DataType.SMS, D + 2 * HOUR, listOf(row)) }
        val watched = WatchedPreferences(h) {
            // The restore also reads the watermark before the insert, for the row's entry. That is not the raise.
            if (!commit.started && h.sms.rows.isNotEmpty()) commit.startAndWait()
        }
        restore(Preferences(h.context, watched), restored(D + HOUR))
        assertWithMessage("the commit began during the raise").that(commit.started).isTrue()
        commit.finish()
        assertWithMessage("watermark after both").that(h.watermark()).isEqualTo(D + 2 * HOUR)
    }

    // ---- AC-2: a Reset during a backup --------------------------------------------------------------

    /**
     * Two uploaded SMS, one late SMS and one new one. The backup with the Reset uploads the late and the
     * new SMS and nothing else, whenever the Reset lands ([arrange] prepares it; null is the app's own
     * preferences). The next backup uploads the two others, because the Reset has emptied the record.
     */
    private fun resetDuringABackup(arrange: () -> SharedPreferences?) {
        val recorded = listOf(h.sms.add(D - HOUR, PHONE, "backed up"), h.sms.add(D, PHONE, "watermark row"))
        assertThat(ids(backup())).isEqualTo(recorded)
        val late = h.sms.add(D - 2 * HOUR, PHONE, "late")
        val new = h.sms.add(D + MINUTE, PHONE, "new")
        val preferences = arrange()
        assertWithMessage("uploads of the backup with the Reset").that(ids(backup(preferences))).containsExactly(late, new).inOrder()
        assertThat(h.sms.beforeQuery).isNull()
        assertWithMessage("uploads of the next backup").that(ids(backup())).isEqualTo(recorded)
        assertThat(backup().calls).isEmpty()
    }

    private fun reset() = h.dataTypePreferences.clearLastSyncData()

    /** AC-2: at the start of the window query, between the run's two uses of the watermark. */
    @Test
    fun resetBetweenTheQueries() = resetDuringABackup {
        atTheNextQuery(WINDOW) { reset() }
        null
    }

    /** At the start of the forward query, before the record is read again. */
    @Test
    fun resetDuringTheForwardQuery() = resetDuringABackup {
        atTheNextQuery(FORWARD) { reset() }
        null
    }

    /** After the backup has read the watermark and before it reads the marker and the record. */
    @Test
    fun resetBetweenWatermarkAndRecord() = resetDuringABackup {
        val reset = OtherOperation { reset() }
        atTheNextQuery(WINDOW) {
            check(reset.started) { "the Reset has not begun" }
            reset.finish()
        }
        WatchedPreferences(h) { if (!reset.started) reset.startAndWait() }
    }

    // ---- AC-3, P-4: a restore during a backup with a per-run limit ----------------------------------

    /** Limit 2, watermark D, two uploaded SMS about five hours below it, and one late SMS at D - 4 h. */
    private fun oneLateSmsAndLimitTwo(): Long {
        h.sms.add(D - 5 * HOUR, PHONE, "uploaded 1")
        h.sms.add(D - 5 * HOUR + MINUTE, PHONE, "uploaded 2")
        h.sms.add(D, PHONE, "watermark row")
        assertThat(ids(backup())).hasSize(3)
        assertThat(h.watermark()).isEqualTo(D)
        h.setMaxItemsPerSync(2)
        return h.sms.add(D - 4 * HOUR, PHONE, "late")
    }

    private fun assertUploadedOnce(late: Long, overlapped: RecordingTransport) {
        assertThat(h.sms.beforeQuery).isNull()
        assertThat(h.sms.rows).hasSize(6)
        assertThat(h.watermark()).isEqualTo(D + 3 * HOUR)
        assertWithMessage("uploads of this backup and the next").that(ids(overlapped) + ids(backup())).containsExactly(late)
        assertWithMessage("transport calls of a further backup").that(backup().calls).isEmpty()
    }

    /** AC-3, first case: the restore runs at the start of the forward query. */
    @Test
    fun restorePrunes_duringForwardQuery_lateSmsUploaded() {
        val late = oneLateSmsAndLimitTwo()
        atTheNextQuery(FORWARD) { restoreThatPrunes() }
        assertUploadedOnce(late, backup())
    }

    /** AC-3, second case: the restore runs at the start of the window query. */
    @Test
    fun restorePrunes_duringWindowQuery_lateSmsUploaded() {
        val late = oneLateSmsAndLimitTwo()
        atTheNextQuery(WINDOW) { restoreThatPrunes() }
        assertUploadedOnce(late, backup())
    }

    /** P-4: the restore begins after the backup has read the watermark and before it reads the record. */
    @Test
    fun restorePrunes_betweenWatermarkAndRecord_lateSmsUploaded() {
        val late = oneLateSmsAndLimitTwo()
        val restore = OtherOperation { restoreThatPrunes() }
        val watched = WatchedPreferences(h) { if (!restore.started) restore.startAndWait() }
        atTheNextQuery(WINDOW) { restore.finish() }
        val overlapped = backup(watched)
        assertWithMessage("the restore began during the reading").that(restore.started).isTrue()
        assertUploadedOnce(late, overlapped)
    }

    /** An upgrade (a watermark, no marker): the restore prunes the entries the seeding is about to write. */
    @Test
    fun upgradeSeeding_restorePrunesDuringTheSeedQuery_nothingUploaded() {
        h.dataTypePreferences.setMaxSyncedDate(DataType.SMS, D)
        h.sms.add(D - 5 * HOUR, PHONE, "on the phone 1")
        h.sms.add(D - 4 * HOUR, PHONE, "on the phone 2")
        // The seed query is the first query of the run; its selection is the window query's.
        atTheNextQuery(WINDOW) { restoreThatPrunes() }
        assertWithMessage("uploads after the upgrade").that(ids(backup())).isEmpty()
        assertThat(h.sms.rows).hasSize(4)
        assertThat(backup().calls).isEmpty()
    }

    /**
     * Guard: two SMS restored above the watermark after the backup began must not use up its limit of 2.
     * The new SMS behind them would wait for the next backup, and by then the restore has raised the
     * watermark by ten hours, so that no later backup looks for it.
     */
    @Test
    fun restoredRowsAboveTheWatermark_duringWindowQuery_newSmsUploaded() {
        h.sms.add(D, PHONE, "watermark row")
        assertThat(ids(backup())).hasSize(1)
        h.setMaxItemsPerSync(2)
        val new = h.sms.add(D + 2 * HOUR, PHONE, "new")
        atTheNextQuery(WINDOW) { restore(h.preferences, restored(D + HOUR), restored(D + 90 * MINUTE)) }
        val overlapped = backup()
        assertThat(h.sms.beforeQuery).isNull()
        restore(h.preferences, restored(D + 10 * HOUR))
        assertWithMessage("uploads of the new SMS").that(ids(overlapped) + ids(backup())).containsExactly(new)
        assertThat(backup().calls).isEmpty()
        assertThat(h.watermark()).isEqualTo(D + 10 * HOUR)
    }

    private fun later(vararg hours: Double) = hours.map { h.sms.add(D + (it * HOUR).toLong(), PHONE, "waiting $it") }

    private fun watermarkAtDAndLimit(limit: Int) {
        h.sms.add(D, PHONE, "watermark row")
        assertThat(ids(backup())).hasSize(1)
        h.setMaxItemsPerSync(limit)
    }

    /** A restored SMS whose entry is pruned as soon as it is written takes no place of the limit. */
    @Test
    fun restoredRowPrunedAtOnce_newSmsUploaded() {
        watermarkAtDAndLimit(1)
        val new = later(9.0)
        // D + 8 h raises the watermark, so that the entry of D + 1 h is W or more below it.
        atTheNextQuery(WINDOW) { restore(h.preferences, restored(D + 8 * HOUR), restored(D + HOUR)) }
        val overlapped = backup()
        restore(h.preferences, restored(D + 16 * HOUR))
        assertWithMessage("uploads of the new SMS").that(ids(overlapped) + ids(backup())).isEqualTo(new)
        assertThat(backup().calls).isEmpty()
    }

    /**
     * Nor does an SMS that other backups have uploaded, and pruned, since this one began. Since U-086
     * backups wait for one another, so the others are run below the turn: this test and
     * [twoBackupsChooseAtOnce_bothHear] guard what a run hears, which a restore still needs.
     */
    @Test
    fun otherBackupsUploadAndPrune_newSmsUploaded() {
        watermarkAtDAndLimit(1)
        val before = later(1.0, 8.0)
        var new = emptyList<Long>()
        atTheNextQuery(WINDOW) {
            val others = List(2) { RecordingTransport().also { h.backupBelowTheTurn(it) } }
            assertThat(others.flatMap { ids(it) }).isEqualTo(before)
            new = later(9.0)
        }
        val overlapped = backup()
        restore(h.preferences, restored(D + 16 * HOUR))
        assertWithMessage("uploads after the other backups").that(ids(overlapped) + ids(backup())).isEqualTo(new)
        assertThat(backup().calls).isEmpty()
    }

    /** SMS above a raise come first, as if the run had begun there; the place left goes to the oldest of the others. */
    @Test
    fun raiseDuringWindowQuery_smsAboveItFirst_thenTheOldest() {
        watermarkAtDAndLimit(2)
        val (plus1, plus2, plus4) = later(1.0, 2.0, 4.0)
        atTheNextQuery(WINDOW) { restore(h.preferences, restored(D + 3 * HOUR)) }
        assertWithMessage("uploads of three backups").that((1..3).map { ids(backup()) })
            .containsExactly(listOf(plus4, plus1), listOf(plus2), emptyList<Long>()).inOrder()
    }

    /**
     * Guard: the first backup after an upgrade, and a restore raises the watermark during the seed query.
     * A run before U-084 spent its place on the SMS at D, whose entry was pruned. So D + 11 h does not
     * come first: its upload would put D + 2 h out of the reach of every later backup.
     */
    @Test
    fun raiseDuringTheSeedQuery_olderSmsIsNotPassedOver() {
        h.dataTypePreferences.setMaxSyncedDate(DataType.SMS, D)
        h.sms.add(D, PHONE, "uploaded by the old version")
        h.setMaxItemsPerSync(1)
        val waiting = later(2.0, 11.0)
        atTheNextQuery(WINDOW) { restore(h.preferences, restored(D + 7 * HOUR)) }
        assertWithMessage("uploads of four backups").that((1..4).flatMap { ids(backup()) }).containsAtLeastElementsIn(waiting)
    }

    /** Guard, without a limit: the upload stops after one SMS, and it was the one above the raise, as before U-084. */
    @Test
    fun uploadStops_smsAboveTheRaiseWentFirst() {
        watermarkAtDAndLimit(-1)
        val (plus1, plus4) = later(1.0, 4.0)
        atTheNextQuery(WINDOW) { restore(h.preferences, restored(D + 3 * HOUR)) }
        val stopped = RecordingTransport().apply { beforeAppend = { check(appended.isEmpty()) { "fixture: the upload stops" } } }
        h.backup(stopped)
        assertWithMessage("uploads before the stop").that(ids(stopped)).containsExactly(plus4)
        assertWithMessage("uploads of the next backup").that(ids(backup())).containsExactly(plus1)
    }

    /**
     * Guard: a recorded row above the raise stands for the place it had in a query with a LIMIT. Without
     * that, D + 9 h would be uploaded first and put D + 1 h out of the reach of every later backup.
     */
    @Test
    fun recordedRowAboveARaise_olderSmsIsNotPassedOver() {
        watermarkAtDAndLimit(1)
        val waiting = later(1.0, 9.0)
        atTheNextQuery(WINDOW) {
            restore(h.preferences, restored(D + 3 * HOUR))
            // A restore that is between the insert of D + 4 h and its raise.
            h.dataTypePreferences.recordRestoredSms(restored(D + 4 * HOUR))
            h.sms.add(D + 4 * HOUR, "+15550300001", "restored ${D + 4 * HOUR}")
        }
        assertWithMessage("uploads of four backups").that((1..4).flatMap { ids(backup()) }).isEqualTo(waiting)
    }

    // ---- What a running backup hears --------------------------------------------------------------

    /** Every method that adds an entry tells the running backup, also when the entry does not stay. */
    @Test
    fun everyWayIntoTheRecord_isHeard() {
        watermarkAtDAndLimit(-1)
        later(1.0, 2.0, 3.0, 4.0, 5.0)
        fun text(hours: Int) = "waiting $hours.0"
        fun entry(hours: Int) = SmsBackupWindow.entryOf("${D + hours * HOUR}", PHONE, text(hours))!!
        atTheNextQuery(WINDOW) {
            val preferences = Preferences(h.context).dataTypePreferences
            preferences.raise(D + 12 * HOUR) // from here on each of these entries is pruned when it is written
            preferences.setMaxSyncedDateAfterAppend(DataType.SMS, D + HOUR,
                listOf(mapOf("date" to "${D + HOUR}", "address" to PHONE, "body" to text(1))))
            preferences.recordExaminedSms(smsRow(D + 2 * HOUR, PHONE, text(2)))
            preferences.seedSmsBackupRecord(listOf(entry(3)))
            preferences.setSmsWatermarkAndSeed(D + 12 * HOUR, listOf(entry(4)))
            preferences.recordRestoredSms(ContentValues().apply { put("date", D + 5 * HOUR); put("address", PHONE); put("body", text(5)) })
            assertWithMessage("entries that stayed").that(preferences.getSmsBackupRecord()).isEmpty()
        }
        assertWithMessage("uploads of SMS that were recorded meanwhile").that(ids(backup())).isEmpty()
    }

    private fun DataTypePreferences.raise(date: Long) = setMaxSyncedDate(DataType.SMS, date)

    /** Two backups choose at the same time. Both hear of the first row; the outer one still hears after the inner one has ended. */
    @Test
    fun twoBackupsChooseAtOnce_bothHear() {
        watermarkAtDAndLimit(-1)
        val inner = RecordingTransport()
        atTheNextQuery(WINDOW) {
            atTheNextQuery(WINDOW) { restore(h.preferences, restored(D + 8 * HOUR), restored(D + HOUR)) }
            h.backupBelowTheTurn(inner)
            restore(h.preferences, restored(D + 90 * MINUTE))
        }
        val outer = backup()
        assertThat(h.sms.beforeQuery).isNull()
        assertThat(h.sms.rows).hasSize(4)
        assertWithMessage("uploads of restored SMS").that(ids(inner) + ids(outer)).isEmpty()
        assertThat(backup().calls).isEmpty()
    }

    /** One fetch without a backup around it. */
    private fun fetch() =
        BackupItemsFetcher(h.context.contentResolver, BackupQueryBuilder(h.dataTypePreferences)).getItemsForDataType(DataType.SMS, null, -1).close()

    /** A backup is told only while it chooses. The list is private, so the test reads it by reflection. */
    @Test
    fun selectionEndsWithTheFetch_alsoWhenItFails() {
        val list = DataTypePreferences::class.java.getDeclaredField("SMS_SELECTIONS").apply { isAccessible = true }.get(null) as List<*>
        val during = mutableListOf<Int>()
        fun check(case: String) = assertWithMessage("selections after $case").that(list).isEmpty()
        h.sms.beforeQuery = { during += list.size }
        fetch()
        check("a first run")
        assertThat(during).containsExactly(0)
        h.dataTypePreferences.setMaxSyncedDate(DataType.SMS, D)
        fetch()
        check("a look-back")
        assertWithMessage("selections during the seed, window and forward query").that(during.drop(1)).containsExactly(1, 1, 1)
        for (query in listOf(WINDOW, FORWARD)) {
            h.sms.beforeQuery = { if (it.startsWith(query)) throw SecurityException("fixture") }
            assertThrows(SecurityException::class.java) { fetch() }
            check("an exception at [$query]")
        }
        h.sms.beforeQuery = { if (it.startsWith(WINDOW)) throw SQLiteException("fixture") }
        fetch()
        check("a failed window query")
    }

    /**
     * A look at what a backup knows waits for a write that another thread has begun, and then knows its
     * entry. The restore reads the watermark while it holds the record's lock, before it tells anybody.
     * The two methods are called by reflection, because they do not exist before the change.
     */
    @Test
    fun lookDuringAWrite_waitsForItsEntry() {
        h.dataTypePreferences.setMaxSyncedDate(DataType.SMS, D)
        val run = DataTypePreferences::class.java.getMethod("beginSmsSelection").invoke(h.dataTypePreferences) as AutoCloseable
        run.use {
            var seen: Set<*> = emptySet<String>()
            val look = OtherOperation { seen = run.javaClass.getMethod("entries").invoke(run) as Set<*> }
            val restoring = Preferences(h.context, WatchedPreferences(h) { if (!look.started) look.startAndWait() }).dataTypePreferences
            restoring.recordRestoredSms(restored(D + HOUR))
            look.finish()
            assertWithMessage("entries seen by a look during the write").that(seen).hasSize(1)
        }
    }

    // ---- A cursor (QA of story U-082, F-1) -----------------------------------------------------------

    /** Guard: when the forward query throws there is no forward cursor yet. The window cursor is closed all the same. */
    @Test
    fun forwardQueryThrows_windowCursorClosed() {
        h.dataTypePreferences.setMaxSyncedDate(DataType.SMS, D)
        val faults = SmsProviderFaults(h.sms)
        registerProvider(h.context, "sms", faults)
        faults.answer(SmsQuery.FORWARD) { throw IllegalStateException("fixture: no answer") }
        val thrown = assertThrows(IllegalStateException::class.java) { fetch() }
        assertThat(thrown).hasMessageThat().isEqualTo("fixture: no answer")
        assertWithMessage("window cursor closed").that(faults.lastCursor(SmsQuery.WINDOW).isClosed).isTrue()
    }

    // ---- BUG-031, item 10 -------------------------------------------------------------------------

    /**
     * Limit 1 and two rows above the watermark that share one recorded key: same date, no address (so
     * the converter rejects them and the watermark stays below them), same text. The first backup
     * records the key. The later SMS follow, one per backup.
     */
    @Test
    fun limitOne_twoRowsShareARecordedKey_laterSmsUploaded() {
        h.sms.add(D, PHONE, "watermark row")
        assertThat(ids(backup())).hasSize(1)
        h.setMaxItemsPerSync(1)
        repeat(2) { h.sms.add(D + 1000, "", "no address") }
        val later1 = h.sms.add(D + 2000, PHONE, "later 1")
        val later2 = h.sms.add(D + 3000, PHONE, "later 2")
        assertWithMessage("uploads of four backups").that((1..4).map { ids(backup()) })
            .containsExactly(emptyList<Long>(), listOf(later1), listOf(later2), emptyList<Long>()).inOrder()
        assertThat(h.watermark()).isEqualTo(D + 3000)
    }

    // ---- AC-4 ------------------------------------------------------------------------------------

    /** AC-4: a late SMS, an SMS that advances the watermark, an MMS (its date is in seconds) and a call. */
    @Test
    fun logLine_lateSms() {
        h.sms.add(D, PHONE, "watermark row")
        assertThat(ids(backup())).hasSize(1)
        val mms = h.registerMms()
        registerProvider(h.context, "mms", MmsWithAddressAndText(mms, PHONE))
        h.dataTypePreferences.setBackupEnabled(true, DataType.MMS)
        h.dataTypePreferences.setBackupEnabled(true, DataType.CALLLOG)
        h.sms.add(D - HOUR, PHONE, "late")
        h.sms.add(D + MINUTE, PHONE, "new")
        mms.add(D / 1000 + 120, null, null, type = SENT)
        h.registerCallLog().add(D + 3 * MINUTE, PHONE, null, type = CallLog.Calls.INCOMING_TYPE)
        ShadowLog.clear()
        assertThat(backup().appended).hasSize(4)
        assertWithMessage("lines about the watermark").that(workerLogs(Log.DEBUG).map { it.msg }.filter { "watermark" in it })
            .containsExactly(
                "BackupWorker: append confirmed for SMS dated ${D - HOUR}, watermark stays at $D",
                "BackupWorker: watermark advanced for SMS to ${D + MINUTE}",
                "BackupWorker: watermark advanced for MMS to ${D / 1000 + 120}",
                "BackupWorker: watermark advanced for CALLLOG to ${D + 3 * MINUTE}").inOrder()
    }

    private companion object {
        const val MINUTE = 60_000L
        const val PHONE = "+15550100001"
        /** How the selections of the window query (and the seed query) and of the forward query begin. */
        const val WINDOW = "date > ? AND date <= ?"
        const val FORWARD = "date > ? AND type <> ?"
    }
}

/** The app's preferences; [afterRead] is called each time the SMS watermark has been read, before the reader has the value. */
private class WatchedPreferences(h: LateSmsHarness, private val afterRead: () -> Unit) :
    SharedPreferences by PreferenceManager.getDefaultSharedPreferences(h.context) {
    private val delegate = PreferenceManager.getDefaultSharedPreferences(h.context)

    override fun getLong(key: String?, defValue: Long): Long {
        val value = delegate.getLong(key, defValue)
        if (key == DataType.SMS.maxSyncedPreference) afterRead()
        return value
    }
}

/** Another operation of the app, on a thread of its own, begun while the calling thread stands between two reads. */
private class OtherOperation(private val action: () -> Unit) {
    var started = false
        private set
    private var failure: Throwable? = null
    private val thread = Thread { try { action() } catch (t: Throwable) { failure = t } }.apply { isDaemon = true }

    /**
     * Returns when the operation is finished. Or when it has been waiting for a lock for half a second
     * (50 looks in a row, 10 ms apart): the calling thread holds that lock, and the operation goes on
     * once it is released. After 3000 looks without either the test fails: no order was forced.
     */
    fun startAndWait() {
        started = true
        thread.start()
        var looks = 0
        var blocked = 0
        while (thread.isAlive && blocked < 50 && looks++ < 3000) {
            thread.join(10)
            blocked = if (thread.state == Thread.State.BLOCKED) blocked + 1 else 0
        }
        check(!thread.isAlive || blocked >= 50) { "the other operation neither finished nor waited for the lock" }
    }

    /** Waits for the end of the operation and passes on its failure. */
    fun finish() {
        thread.join(60_000)
        failure?.let { throw it }
        check(!thread.isAlive) { "the other operation did not finish" }
    }
}
