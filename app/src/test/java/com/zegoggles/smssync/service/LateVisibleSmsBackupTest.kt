package com.zegoggles.smssync.service

import android.content.ContentValues
import android.util.Log
import androidx.preference.PreferenceManager
import androidx.work.testing.TestListenableWorkerBuilder
import com.fsck.k9.mail.store.imap.ImapMessage
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.auth.TokenRefresher
import com.zegoggles.smssync.mail.ConversionResult
import com.zegoggles.smssync.mail.DataType
import com.zegoggles.smssync.mail.Headers
import com.zegoggles.smssync.mail.transport.MailException
import com.zegoggles.smssync.mail.transport.XOAuth2FailedException
import com.zegoggles.smssync.preferences.SmsBackupWindow
import com.zegoggles.smssync.service.SmsFixture.D
import com.zegoggles.smssync.service.SmsFixture.DRAFT
import com.zegoggles.smssync.service.SmsFixture.HOUR
import com.zegoggles.smssync.service.SmsFixture.OUTBOX
import com.zegoggles.smssync.service.SmsFixture.SENT
import com.zegoggles.smssync.service.SmsFixture.W_MS
import com.zegoggles.smssync.service.exception.RequiresLoginException
import kotlinx.coroutines.CancellationException
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLog

/**
 * U-070 (REQ-MODERNIZATION-020): the look-back below the SMS watermark and the local record,
 * driven through BackupWorker.doWork with a provider double and a recording transport; dates
 * are fixed epoch values and the selection uses the watermark, never the wall clock.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class LateVisibleSmsBackupTest {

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

    private fun isWindowQuery(q: ProviderQuery) = q.selection!!.startsWith("date > ? AND date <= ?")

    // ---- AC-2: the per-run limit --------------------------------------------------------

    /** AC-2 (a): limit 2 and three late-visible SMS: the first backup uploads two (oldest first), the next the last. */
    @Test
    fun ac2a_limitN_nPlusOneLate_firstRunUploadsN_nextRunUploadsTheLast() {
        establishWatermarkAtD()
        val late = (1..3).map { h.sms.add(D - it * HOUR, "+1555010000$it", "late $it") }
        h.setMaxItemsPerSync(2)
        assertThat(ids(h.backupRecording())).containsExactly(late[2], late[1]).inOrder()
        assertThat(ids(h.backupRecording())).containsExactly(late[0])
        assertThat(h.backupRecording().appended).isEmpty()
        assertThat(h.watermark()).isEqualTo(D)
    }

    /** AC-2 (b): limit 5, two late SMS and one forward SMS: the MMS query of the same run gets LIMIT 2. */
    @Test
    fun ac2b_lateRowsCountAgainstTheLimit_mmsBudgetReducedByExactlyThatNumber() {
        val mms = h.registerMms()
        establishWatermarkAtD()
        h.sms.add(D - 2 * HOUR, "+15550100001", "late 1")
        h.sms.add(D - HOUR, "+15550100002", "late 2")
        h.sms.add(D + 1000, "+15550100003", "forward 1")
        h.setMaxItemsPerSync(5)
        mms.clearQueries()
        assertThat(h.backupRecording().appended).hasSize(3)
        assertThat(mms.queries.map { it.sortOrder }).containsExactly("date LIMIT 2")
    }

    /**
     * AC-2 (c) (REQ AC-22): limit 3; five SMS already backed up within W below the watermark, one
     * late-visible SMS and three forward SMS. The run uploads three items, the late one first;
     * the next run uploads the remaining forward SMS; the backed-up rows are not counted.
     */
    @Test
    fun ac2c_alreadyBackedUpWindowRows_areNotCountedAgainstTheLimit() {
        val backedUp = (4 downTo 1).map { h.sms.add(D - it * 1000L, "+1555010010$it", "backed up $it") } +
            h.sms.add(D, "+15550100009", "watermark row")
        assertThat(ids(h.backupRecording())).containsExactlyElementsIn(backedUp).inOrder()
        assertThat(h.watermark()).isEqualTo(D)
        val late = h.sms.add(D - 500, "+15550100201", "late")
        val forward = (1..3).map { h.sms.add(D + it * 1000L, "+1555010030$it", "forward $it") }
        h.setMaxItemsPerSync(3)
        assertThat(ids(h.backupRecording())).containsExactly(late, forward[0], forward[1]).inOrder()
        assertThat(ids(h.backupRecording())).containsExactly(forward[2])
        assertThat(h.backupRecording().appended).isEmpty()
    }

    // ---- AC-3: same selection rules -----------------------------------------------------

    /**
     * AC-3: with a contact group chosen, a late draft and a late message outside the group are not
     * uploaded; a late message inside the group is. The window query carries the forward query's
     * draft exclusion and group clause.
     */
    @Test
    fun ac3_lateDraftAndOutOfGroupNotUploaded_inGroupUploaded_windowCarriesTheSameClauses() {
        val contacts = h.registerContacts()
        contacts.contacts["+15550200001"] = 7L to 70L
        contacts.contacts["+15550200002"] = 8L to 71L
        contacts.groups[5L] = mutableListOf("+15550200001")
        PreferenceManager.getDefaultSharedPreferences(h.context).edit().putString("backup_contact_group", "5").commit()

        h.sms.add(D, "+15550200001", "in the group, uploaded first", person = 70L)
        assertThat(h.backupRecording().appended).hasSize(1)

        h.sms.add(D - 3 * HOUR, "+15550200001", "late draft", type = DRAFT, person = 70L)
        h.sms.add(D - 2 * HOUR, "+15550200002", "late, outside the group", person = 71L)
        val inGroup = h.sms.add(D - HOUR, "+15550200001", "late, inside the group", person = 70L)
        h.sms.clearQueries()
        assertThat(ids(h.backupRecording())).containsExactly(inGroup)

        val window = h.sms.queries.single { isWindowQuery(it) }
        assertThat(window.selection).isEqualTo("date > ? AND date <= ? AND type <> ?  AND (type = 2 OR person IN (70))")
        assertThat(window.args).containsExactly((D - W_MS).toString(), D.toString(), "3").inOrder()
        val forward = h.sms.queries.single { it.selection!!.startsWith("date > ? AND type <> ?") }
        assertThat(forward.selection).isEqualTo("date > ? AND type <> ?  AND (type = 2 OR person IN (70))")
    }

    // ---- AC-5: the boundary --------------------------------------------------------------

    /** AC-5: a message that becomes visible W minus 1 ms below the watermark is uploaded. */
    @Test
    fun ac5_lateRowAtWMinus1msBelowTheWatermark_isUploaded() {
        establishWatermarkAtD()
        val edge = h.sms.add(D - W_MS + 1, "+15550100001", "W minus 1 ms below")
        assertThat(ids(h.backupRecording())).containsExactly(edge)
    }

    /** AC-5: a message exactly W below the watermark is not returned by the provider (the bound is exclusive). */
    @Test
    fun ac5_rowExactlyWBelowTheWatermark_isNotReturnedByTheProvider() {
        establishWatermarkAtD()
        val atW = h.sms.add(D - W_MS, "+15550100001", "exactly W below")
        h.sms.clearQueries()
        h.backupRecording()
        assertThat(h.sms.queries.flatMap { it.returnedIds }).doesNotContain(atW)
    }

    // ---- AC-7, AC-8: no row stored twice -------------------------------------------------

    /** AC-7: four uninterrupted runs with a late row between runs: no row, identity or triple twice. */
    @Test
    fun ac7_runsWithALateRow_noRowIdentityOrTripleTwice() {
        val all = mutableListOf<AppendedMessage>()
        h.sms.add(D - HOUR, "+15550100001", "one")
        h.sms.add(D, "+15550100002", "two")
        all += h.backupRecording().appended
        h.sms.add(D - 30 * 60_000L, "+15550100003", "late three")
        all += h.backupRecording().appended
        h.sms.add(D + 1000, "+15550100004", "four")
        all += h.backupRecording().appended
        all += h.backupRecording().appended
        assertThat(all).hasSize(4)
        assertThat(all.map { it.smsId }).containsNoDuplicates()
        assertThat(all.map { it.messageId }).containsNoDuplicates()
        assertThat(all.map { it.triple }).containsNoDuplicates()
    }

    /** AC-8: a row uploaded as outbox whose type then becomes sent (same date, within W) is not appended again. */
    @Test
    fun ac8_rowWhoseTypeChangesFromOutboxToSent_isNotAppendedAgain() {
        val outbox = h.sms.add(D - HOUR, "+15550100001", "queued", type = OUTBOX)
        h.sms.add(D, "+15550100002", "watermark row")
        assertThat(h.backupRecording().appended).hasSize(2)
        h.sms.setType(outbox, SENT)
        assertThat(h.backupRecording().appended).isEmpty()
    }

    // ---- AC-9: no state change without a confirmed append ---------------------------------

    /** The interruption configured on the transport happens before the server confirms the first append of the run. */
    private fun assertInterruptedBeforeConfirmation(configure: RecordingTransport.() -> Unit) {
        establishWatermarkAtD()
        val late = h.sms.add(D - HOUR, "+15550100001", "late")
        val forward = h.sms.add(D + 1000, "+15550100002", "forward")
        val recordBefore = h.dataTypePreferences.getSmsBackupRecord()
        h.backup(RecordingTransport().apply(configure))
        assertThat(h.watermark()).isEqualTo(D)
        assertThat(h.dataTypePreferences.getSmsBackupRecord()).isEqualTo(recordBefore)
        assertThat(ids(h.backupRecording())).containsExactly(late, forward).inOrder()
    }

    /** AC-9: the folder open throws. */
    @Test
    fun ac9_openFolderFails_nothingSaved_rowsUploadedByTheNextBackup() =
        assertInterruptedBeforeConfirmation { onOpenFolder = { throw MailException("folder error") } }

    /** AC-9: the append throws. */
    @Test
    fun ac9_appendFails_nothingSaved_rowsUploadedByTheNextBackup() =
        assertInterruptedBeforeConfirmation { beforeAppend = { throw MailException("append error") } }

    /** AC-9: the login fails. */
    @Test
    fun ac9_loginFails_nothingSaved_rowsUploadedByTheNextBackup() =
        assertInterruptedBeforeConfirmation { onCheckSettings = { throw RequiresLoginException() } }

    /** AC-9: the run is cancelled while the append is in flight, before the server confirms. */
    @Test
    fun ac9_cancelledDuringTheAppend_nothingSaved_rowsUploadedByTheNextBackup() =
        assertInterruptedBeforeConfirmation { beforeAppend = { throw CancellationException("cancelled before confirmation") } }

    // ---- AC-10: an interruption after the server's confirmation ----------------------------

    /**
     * AC-10: the transport records the append of "forward 1" and the process then dies before the
     * state is saved. The next backup appends that one message again (accepted), no other
     * message twice, and a further backup appends none. One commit per saved row carries the
     * watermark and the record together; no apply().
     */
    @Test
    fun ac10_deathAfterTheServerConfirmed_onlyThatMessageTwice_oneCommitPerRowCarriesBoth() {
        val counting = CountingSharedPreferences(PreferenceManager.getDefaultSharedPreferences(h.context))
        establishWatermarkAtD()
        val late = h.sms.add(D - HOUR, "+15550100001", "late")
        val f1 = h.sms.add(D + 1000, "+15550100002", "forward 1")
        val f2 = h.sms.add(D + 2000, "+15550100003", "forward 2")
        var appends = 0
        val dying = RecordingTransport().apply {
            afterAppendRecorded = { if (++appends == 2) throw SimulatedProcessDeath("died after the confirmed append") }
        }
        h.backup(dying, sharedPreferences = counting)
        assertThat(ids(dying)).containsExactly(late, f1).inOrder()
        val smsCommits = counting.commits.filter {
            DataType.SMS.maxSyncedPreference in it || SmsBackupWindow.RECORD_KEY in it
        }
        assertThat(smsCommits).hasSize(1)
        assertThat(smsCommits.single()).containsAtLeast(DataType.SMS.maxSyncedPreference, SmsBackupWindow.RECORD_KEY)
        assertThat(counting.applies).isEqualTo(0)

        val next = h.backupRecording()
        assertThat(ids(next)).containsExactly(f1, f2).inOrder()
        val further = h.backupRecording()
        assertThat(further.appended).isEmpty()
        val twice = (ids(dying) + ids(next)).groupingBy { it }.eachCount().filterValues { it > 1 }.keys
        assertThat(twice).containsExactly(f1)
    }

    // ---- AC-11: the watermark never moves backwards ----------------------------------------

    /** AC-11: a backup that uploads only a late row older than the stored watermark leaves it at least as high. */
    @Test
    fun ac11_backupOfOnlyAnOlderLateRow_neverLowersTheWatermark() {
        establishWatermarkAtD()
        h.sms.add(D - 5 * HOUR, "+15550100001", "older late row")
        assertThat(h.backupRecording().appended).hasSize(1)
        assertThat(h.watermark()).isAtLeast(D)
    }

    /** AC-11: a result with no parseable date (max date -1) leaves the SMS watermark unchanged (production seam). */
    @Test
    fun ac11_confirmedDateMinusOne_leavesTheWatermarkUnchanged() {
        h.dataTypePreferences.setMaxSyncedDate(DataType.SMS, 5000L)
        val transport = RecordingTransport()
        val worker = TestListenableWorkerBuilder<BackupWorker>(h.context)
            .setWorkerFactory(BackupWorker.TestableBackupWorkerFactoryWithTransport(transport))
            .build() as BackupWorker
        worker.appendBatchAndUpdateWatermark(transport, DataType.SMS, ConversionResult(DataType.SMS), h.dataTypePreferences)
        assertThat(h.watermark()).isEqualTo(5000L)
    }

    // ---- AC-15: first run ------------------------------------------------------------------

    /** AC-15: no watermark: only today's query is sent; every SMS is uploaded once, within the limit. */
    @Test
    fun ac15_firstRun_sendsOnlyTodaysQuery_andUploadsEverySmsOnce() {
        val rows = (1..3).map { h.sms.add(D + it * 1000L, "+1555010000$it", "first run $it") }
        h.setMaxItemsPerSync(2)
        assertThat(h.preferences.isFirstBackup).isTrue()
        assertThat(ids(h.backupRecording())).containsExactly(rows[0], rows[1]).inOrder()
        assertThat(h.sms.queries.map { it.selection }).containsExactly("date > ? AND type <> ?")
        assertThat(h.sms.queries.single().args).containsExactly("-1", "3").inOrder()
        assertThat(ids(h.backupRecording())).containsExactly(rows[2])
        assertThat(h.backupRecording().appended).isEmpty()
    }

    /**
     * AC-15: a first run that only examines a row the converter rejects records it but stays a
     * first run (the record's keys never end it); a first run that finds nothing writes the -1
     * sentinel to SMS and MMS, as today.
     */
    @Test
    fun ac15_recordOnlyWritesKeepTheFirstRun_emptyFirstRunWritesTheSentinel() {
        h.sms.add(D, "", "no address")
        h.backupRecording()
        assertThat(h.preferences.isFirstBackup).isTrue()
        assertThat(h.dataTypePreferences.getSmsBackupRecord()).hasSize(1)
        h.sms.rows.clear()
        h.backupRecording()
        val raw = PreferenceManager.getDefaultSharedPreferences(h.context)
        assertThat(raw.getLong(DataType.SMS.maxSyncedPreference, 0L)).isEqualTo(-1L)
        assertThat(raw.getLong(DataType.MMS.maxSyncedPreference, 0L)).isEqualTo(-1L)
        assertThat(h.preferences.isFirstBackup).isFalse()
    }

    // ---- AC-16: upgrade --------------------------------------------------------------------

    /**
     * AC-16: a stored watermark and no record (the version before U-070). The first backup
     * uploads exactly the SMS above the watermark; every SMS visible at its start at or below the
     * watermark is not uploaded (today's outcome); an SMS that becomes visible afterwards is.
     */
    @Test
    fun ac16_upgrade_firstBackupUploadsExactlyTheForwardRows_laterLateRowUploaded() {
        h.sms.add(D - W_MS - HOUR, "+15550100001", "older than W")
        h.sms.add(D - 2 * HOUR, "+15550100002", "below, inside W")
        h.sms.add(D, "+15550100003", "at the watermark")
        val above1 = h.sms.add(D + 1000, "+15550100004", "above 1")
        val above2 = h.sms.add(D + 2000, "+15550100005", "above 2")
        h.dataTypePreferences.setMaxSyncedDate(DataType.SMS, D)
        assertThat(h.dataTypePreferences.hasSmsBackupRecordMarker()).isFalse()
        assertThat(ids(h.backupRecording())).containsExactly(above1, above2).inOrder()
        val late = h.sms.add(D + 1500, "+15550100006", "visible after the first post-upgrade backup")
        assertThat(ids(h.backupRecording())).containsExactly(late)
        assertThat(h.backupRecording().appended).isEmpty()
    }

    // ---- AC-18: MMS and call log unchanged ---------------------------------------------------

    /** AC-18: late MMS and call-log rows are not selected; their queries are today's; no window query for either. */
    @Test
    fun ac18_mmsAndCallLog_keepTodaysQueries_noWindowQuery_lateRowsNotSelected() {
        val mms = h.registerMms()
        val calls = h.registerCallLog()
        h.dataTypePreferences.setBackupEnabled(true, DataType.CALLLOG)
        h.dataTypePreferences.setMaxSyncedDate(DataType.MMS, 1_700_000_000L)
        h.dataTypePreferences.setMaxSyncedDate(DataType.CALLLOG, D)
        h.dataTypePreferences.setMaxSyncedDate(DataType.SMS, D)
        mms.add(1_700_000_000L - 3_600L, null, null, type = 128)
        calls.add(D - HOUR, "+15550100001", null, type = 3)
        h.sms.add(D, "+15550100009", "sms row at the watermark")
        h.backupRecording()
        assertThat(mms.queries.map { it.selection }).containsExactly("date > ? AND m_type <> ?")
        assertThat(mms.queries.single().args).containsExactly("1700000000", "134").inOrder()
        assertThat(mms.queries.single().returnedIds).isEmpty()
        assertThat(calls.queries.map { it.selection }).containsExactly("date > ?")
        assertThat(calls.queries.single().args).containsExactly(D.toString())
        assertThat(calls.queries.single().returnedIds).isEmpty()
    }

    /** AC-18: an MMS upload writes the MMS watermark exactly as today: the confirmed value, in seconds, outright. */
    @Test
    fun ac18_mmsWatermark_isWrittenAsToday_inSecondsAndOutright() {
        val raw = PreferenceManager.getDefaultSharedPreferences(h.context)
        h.dataTypePreferences.setMaxSyncedDate(DataType.MMS, 1_700_000_500L)
        val transport = StubMailTransport()
        val worker = TestListenableWorkerBuilder<BackupWorker>(h.context)
            .setWorkerFactory(BackupWorker.TestableBackupWorkerFactoryWithTransport(transport))
            .build() as BackupWorker
        val result = ConversionResult(DataType.MMS)
        val message = Mockito.mock(ImapMessage::class.java)
        Mockito.`when`(message.getHeader(Headers.DATE)).thenReturn(arrayOf("1700000100"))
        result.add(message, emptyMap())
        worker.appendBatchAndUpdateWatermark(transport, DataType.MMS, result, h.dataTypePreferences)
        assertThat(raw.getLong(DataType.MMS.maxSyncedPreference, 0L)).isEqualTo(1_700_000_100L)
        assertThat(h.dataTypePreferences.getMaxSyncedDate(DataType.MMS)).isEqualTo(1_700_000_100_000L)
        assertThat(h.dataTypePreferences.getSmsBackupRecord()).isEmpty()
    }

    // ---- AC-19: cost ---------------------------------------------------------------------------

    /**
     * AC-19: no row dated W or more below the run's starting watermark is returned; a run sends one
     * SMS query beyond today's (the upgrade run one more, the seed, once); a run uploading one row
     * makes today's transport calls; a run selecting nothing makes none.
     */
    @Test
    fun ac19_onlyRowsWithinWAreReturned_oneExtraQuery_noExtraServerCall() {
        h.sms.add(D - W_MS - 30 * 60_000L, "+15550100001", "6.5 h below")
        h.sms.add(D - W_MS, "+15550100002", "exactly W below")
        h.sms.add(D - HOUR, "+15550100003", "1 h below")
        h.sms.add(D, "+15550100004", "at the watermark")
        h.dataTypePreferences.setMaxSyncedDate(DataType.SMS, D)
        val upgrade = h.backupRecording()
        assertThat(upgrade.calls).isEmpty()
        assertThat(h.sms.queries).hasSize(3)
        assertThat(h.sms.queries.count { it.projection == listOf("date", "address", "body") }).isEqualTo(1)
        assertThat(h.sms.queries.flatMap { it.returnedDates }.all { it > D - W_MS }).isTrue()

        val late = h.sms.add(D - 2 * HOUR, "+15550100005", "late")
        h.sms.clearQueries()
        val run = h.backupRecording()
        assertThat(ids(run)).containsExactly(late)
        assertThat(h.sms.queries).hasSize(2)
        assertThat(h.sms.queries.flatMap { it.returnedDates }.all { it > D - W_MS }).isTrue()
        assertThat(run.calls).containsExactly("checkSettings", "openFolder", "openFolder", "appendMessages", "closeFolders").inOrder()

        h.sms.clearQueries()
        val idle = h.backupRecording()
        assertThat(idle.calls).isEmpty()
        assertThat(h.sms.queries).hasSize(2)
    }

    // ---- AC-20: pruning boundary -------------------------------------------------------------

    /** AC-20: after the watermark reaches D, the entry W minus 1 ms below stays and suppresses its row; the one exactly W below is gone. */
    @Test
    fun ac20_pruning_entryWMinus1msBelowKeptAndSuppresses_entryExactlyWBelowRemoved() {
        h.sms.add(D - W_MS, "+15550100001", "exactly W below")
        h.sms.add(D - W_MS + 1, "+15550100002", "W minus 1 ms below")
        h.sms.add(D, "+15550100003", "watermark row")
        assertThat(h.backupRecording().appended).hasSize(3)
        val dates = h.dataTypePreferences.getSmsBackupRecord().map { it.substringBefore(':').toLong() }
        assertThat(dates).containsExactly(D - W_MS + 1, D).inOrder()
        assertThat(h.backupRecording().appended).isEmpty()
    }

    // ---- AC-21: rows the converter does not upload ------------------------------------------

    /**
     * AC-21: limit 2 and two late rows the converter rejects (empty address): after one run that
     * examined them they are recorded, a genuine late SMS is uploaded by the next run, and a run
     * that finds only such rows makes no transport call.
     */
    @Test
    fun ac21_rowsTheConverterRejects_recordedAsExamined_lateSmsNotStarved_noLogin() {
        establishWatermarkAtD()
        h.sms.add(D - 3 * HOUR, "", "no address 1")
        h.sms.add(D - 2 * HOUR, "", "no address 2")
        h.setMaxItemsPerSync(2)
        assertThat(h.backupRecording().appended).isEmpty()
        val late = h.sms.add(D - HOUR, "+15550100001", "genuine late")
        assertThat(ids(h.backupRecording())).containsExactly(late)
        assertThat(h.backupRecording().calls).isEmpty()
    }

    // ---- AC-22: observable and private -------------------------------------------------------

    /**
     * AC-22: the seeding and selection lines carry counts only; no log line (priority DEBUG and
     * above), exception message or preference value carries the address or body; every record
     * entry is a date and a 16-hex digest. VERBOSE lines are excluded: they run only in debug
     * builds (App.LOCAL_LOGV) and PersonLookup's existing one logs the address (plan 2.5).
     */
    @Test
    fun ac22_logLinesCarryCountsOnly_noAddressOrBodyAnywhere() {
        val address = "+44 PRIVATE ADDRESS"
        val body = "PRIVATE BODY TEXT 271828"
        h.sms.add(D, "+15550100009", "watermark row")
        h.dataTypePreferences.setMaxSyncedDate(DataType.SMS, D)
        ShadowLog.clear()
        h.backupRecording()
        h.sms.add(D - HOUR, address, body)
        assertThat(h.backupRecording().appended).hasSize(1)
        val items = ShadowLog.getLogs().filter { it.type >= Log.DEBUG }
        val lines = items.map { it.msg }
        assertThat(lines).contains("BackupItemsFetcher: look-back seeded 1 SMS already on the phone (upgrade)")
        assertThat(lines).contains("BackupItemsFetcher: look-back selected 1 late SMS, skipped 1 already backed up")
        lines.filter { it.startsWith("BackupItemsFetcher: look-back") }.forEach { assertThat(it).matches(LOOK_BACK_LINE) }
        (lines + items.mapNotNull { it.throwable?.message }).forEach {
            assertThat(it).doesNotContain(address)
            assertThat(it).doesNotContain(body)
        }
        PreferenceManager.getDefaultSharedPreferences(h.context).all.values.forEach {
            assertThat(it.toString()).doesNotContain(address)
            assertThat(it.toString()).doesNotContain(body)
        }
        h.dataTypePreferences.getSmsBackupRecord().forEach { assertThat(it).matches("-?[0-9]+:[0-9a-f]{16}") }
    }

    // ---- IC-2: the XOAuth2 retry fetch reaches the look-back ---------------------------------

    /** IC-2: the second fetch call site (the XOAuth2 retry, BackupWorker handleAuthError) also runs the window query. */
    @Test
    fun ic2_xoauthRetryPath_alsoRunsTheLookBack() {
        establishWatermarkAtD()
        val late = h.sms.add(D - HOUR, "+15550100001", "late")
        var logins = 0
        val transport = RecordingTransport().apply {
            onCheckSettings = { if (++logins == 1) throw XOAuth2FailedException(400, null) }
        }
        h.sms.clearQueries()
        h.backup(transport, engine = { real ->
            Mockito.spy(real).also {
                Mockito.doReturn(Mockito.mock(TokenRefresher::class.java)).`when`(it).createTokenRefresher()
            }
        })
        assertWithMessage("SMS queries: ${h.sms.queries}").that(ids(transport)).containsExactly(late)
        assertThat(h.sms.queries.count { isWindowQuery(it) }).isEqualTo(2)
    }

    // ---- Iteration 2: a restore running while the backup's queries run (contract-verification O-1) ----

    /**
     * REQ AC-16 with a concurrent restore: the provider double performs a restore's two steps
     * (the write-ahead entry, then the insert) at the start of the window query, for a row within
     * W below the watermark, and at the start of the forward query, for a row above it. That is
     * after any record read the fetch makes before its queries. The backup uploads neither restored
     * row, uploads the genuine late SMS, and the next backup uploads nothing.
     */
    @Test
    fun race_restoreRecordsAndInsertsWhileTheQueriesRun_restoredRowsNotUploaded() {
        establishWatermarkAtD()
        val late = h.sms.add(D - 3 * HOUR, "+15550100001", "genuine late")
        fun restoreStep(date: Long, address: String) {
            val values = ContentValues().apply {
                put("date", date); put("address", address); put("body", "restored $date"); put("type", SmsFixture.INBOX)
            }
            h.dataTypePreferences.recordRestoredSms(values)
            h.sms.add(date, address, "restored $date")
        }
        h.sms.beforeQuery = { selection ->
            when {
                selection.startsWith("date > ? AND date <= ?") -> restoreStep(D - HOUR, "+15550300001")
                selection.startsWith("date > ? AND type <> ?") -> restoreStep(D + HOUR, "+15550300002")
            }
        }
        val run = h.backupRecording()
        h.sms.beforeQuery = null
        assertWithMessage("SMS queries: ${h.sms.queries}").that(ids(run)).containsExactly(late)
        assertThat(h.sms.rows).hasSize(4)
        assertThat(h.backupRecording().appended).isEmpty()
    }

    private companion object {
        const val LOOK_BACK_LINE = "BackupItemsFetcher: look-back (seeded [0-9]+ SMS already on the phone \\((upgrade|skip)\\)|selected [0-9]+ late SMS, skipped [0-9]+ already backed up)"
    }
}
