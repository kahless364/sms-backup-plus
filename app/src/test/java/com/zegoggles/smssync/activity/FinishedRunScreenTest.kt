package com.zegoggles.smssync.activity

import android.content.ContentValues
import android.content.Context
import android.os.Looper
import android.util.Log
import android.view.ContextThemeWrapper
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import androidx.preference.PreferenceManager
import androidx.preference.PreferenceViewHolder
import androidx.work.Configuration
import androidx.work.ListenableWorker
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.testing.WorkManagerTestInitHelper
import androidx.work.workDataOf
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.App
import com.zegoggles.smssync.R
import com.zegoggles.smssync.contacts.ContactAccessor
import com.zegoggles.smssync.di.MailTransportFactory
import com.zegoggles.smssync.mail.DataType
import com.zegoggles.smssync.preferences.AuthPreferences
import com.zegoggles.smssync.preferences.Preferences
import com.zegoggles.smssync.preferences.SecretStore
import com.zegoggles.smssync.scheduler.WorkManagerScheduler
import com.zegoggles.smssync.service.BackupType
import com.zegoggles.smssync.service.BackupWorker
import com.zegoggles.smssync.service.Gate
import com.zegoggles.smssync.service.InMemoryCheckpointStore
import com.zegoggles.smssync.service.LateSmsHarness
import com.zegoggles.smssync.service.RecordingTransport
import com.zegoggles.smssync.service.RestoreInsertInterceptor
import com.zegoggles.smssync.service.RestoreWorker
import com.zegoggles.smssync.service.SmsFixture
import com.zegoggles.smssync.service.TURN_LIMIT_MS
import com.zegoggles.smssync.service.WorkerEngineFactory
import com.zegoggles.smssync.service.state.BackupState
import com.zegoggles.smssync.service.state.RestoreState
import com.zegoggles.smssync.service.state.SyncStateRepository
import java.util.concurrent.Executors
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * BUG-045: what the main screen says when a backup or a restore started there has ended. Each test goes
 * from MainViewModel through the scheduler and WorkManager's test library to the real status row. The
 * worker is the real one, or, where a test needs a certain result, a stand-in that returns it.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class FinishedRunScreenTest {

    private lateinit var context: Context
    private lateinit var harness: LateSmsHarness
    private lateinit var repository: SyncStateRepository
    private lateinit var row: StatusPreference
    private lateinit var view: View

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        context = RuntimeEnvironment.application
        harness = LateSmsHarness(context)
        repository = App.syncStateRepository()
        repository.emitState(BackupState())
        val themed = ContextThemeWrapper(context, R.style.SMSBackupPlusTheme_Light)
        view = LayoutInflater.from(themed).inflate(R.layout.status, FrameLayout(themed), false)
        row = StatusPreference(themed)
        row.onBindViewHolder(PreferenceViewHolder.createInstanceForTests(view))
        idle()
    }

    @After
    fun tearDown() {
        row.onDetached()
        WorkManager.getInstance(context).cancelAllWork()
    }

    /** AC-1, as on the owner's phone: one new SMS, the real worker. */
    @Test
    fun backupOfOneSms_saysOneItem() {
        harness.sms.add(SmsFixture.D, PHONE, "one")
        assertThat(afterBackup(realBackup())).isEqualTo("FINISHED_BACKUP 1 of 1: Done, ${backedUp(1)}")
    }

    /** AC-1, IC-1: each count comes from its own key. */
    @Test
    fun backupResultWithTwoDifferentCounts_showsTheItemsBackedUp() {
        val result = ListenableWorker.Result.success(workDataOf(
            BackupWorker.PROGRESS_KEY_BACKED_UP to 3, BackupWorker.PROGRESS_KEY_ITEMS_TO_SYNC to 5))
        assertThat(afterBackup(ending(result))).isEqualTo("FINISHED_BACKUP 3 of 5: Done, ${backedUp(3)}")
    }

    /**
     * AC-5 and AC-1: two SMS, the real worker, held in its second upload until the screen has shown the
     * first. Both texts are read before anything is asserted, so a failure leaves no backup behind.
     */
    @Test
    fun backupOfTwoSms_showsOneOfTwo_thenTwoItems() {
        for (n in 0L..1L) harness.sms.add(SmsFixture.D + n * 1000, PHONE, "sms $n")
        val gate = Gate()
        val transport = RecordingTransport().apply { beforeAppend = { if (count("appendMessages") == 2) gate.pass() } }
        val during = try {
            viewModel(realBackup(transport)).startBackup(BackupType.MANUAL)
            waitUntil { shownBackup().startsWith("BACKUP 1 of 2:") }
            shownBackup()
        } finally {
            gate.open()
        }
        waitForTheEnd()
        assertThat(during).isEqualTo("BACKUP 1 of 2: ${context.getString(R.string.status_backup)}, " +
            "${context.getString(R.string.status_backup_details, 1, 2)} (${context.getString(DataType.SMS.resId)})")
        assertThat(shownBackup()).isEqualTo("FINISHED_BACKUP 2 of 2: Done, ${backedUp(2)}")
    }

    /** AC-2: nothing on the phone to back up, the real worker. */
    @Test
    fun backupOfNothing_saysNoItems() {
        assertThat(afterBackup(realBackup())).isEqualTo("FINISHED_BACKUP 0 of 0: Done, $noItems")
    }

    /** AC-3: a limit of two and three new SMS, the real worker. */
    @Test
    fun backupThatStopsAtTheLimit_saysSo() {
        for (n in 0L..2L) harness.sms.add(SmsFixture.D + n * 1000, PHONE, "sms $n")
        harness.setMaxItemsPerSync(2)
        assertThat(afterBackup(realBackup())).isEqualTo(
            "FINISHED_BACKUP 2 of 2: Done, ${context.getString(R.string.status_backup_done_details_max_per_sync, 2)}")
    }

    /** AC-4: a success without any data. */
    @Test
    fun backupResultWithoutData_saysNoItems() {
        assertThat(afterBackup(ending(ListenableWorker.Result.success()))).isEqualTo("FINISHED_BACKUP 0 of 0: Done, $noItems")
    }

    /** AC-5: a failed backup is shown as before, whatever its data holds (a MailException is shown as "Error"). */
    @Test
    fun failedBackup_isStillAnError() {
        val result = ListenableWorker.Result.failure(workDataOf(BackupWorker.PROGRESS_KEY_BACKED_UP to 3))
        assertThat(afterBackup(ending(result))).isEqualTo("ERROR 0 of 0: ${context.getString(R.string.status_unknown_error)}, " +
            context.getString(R.string.status_unknown_error_details, context.getString(R.string.status_unknown_error)))
    }

    /**
     * AC-7: three SMS on the server, one of them already on the phone, the real worker. The number of
     * duplicates is taken as the state has it: RestoreWorker does not report it, so it is 0 today.
     */
    @Test
    fun restoreOfTwoSms_saysTwoItems() {
        harness.sms.add(SmsFixture.D, PHONE, "sms 0")
        val transport = RecordingTransport().apply { restoreItems = (0L..2L).map { n -> ContentValues().apply {
            put("date", SmsFixture.D + n * 1000); put("address", PHONE); put("body", "sms $n"); put("type", SmsFixture.INBOX); put("read", 1)
        } } }
        assertThat(afterRestore(realRestore(transport))).isEqualTo("FINISHED_RESTORE 2 of 3: Done, ${restored(2)}")
    }

    /** AC-7: with both kinds of restore switched off the real worker's result has no counts. */
    @Test
    fun restoreResultWithoutCounts_saysZeroItems() {
        PreferenceManager.getDefaultSharedPreferences(context).edit()
            .putBoolean("restore_sms", false).putBoolean("restore_calllog", false).commit()
        assertThat(afterRestore(realRestore(RecordingTransport()))).isEqualTo("FINISHED_RESTORE 0 of 0: Done, ${restored(0)}")
    }

    // ---- Helpers ------------------------------------------------------------------------------------

    private val noItems get() = context.getString(R.string.status_backup_done_details_noitems)

    private fun backedUp(n: Int) = context.resources.getQuantityString(R.plurals.status_backup_done_details, n, n)

    private fun restored(n: Int) = context.resources.getQuantityString(R.plurals.status_restore_done_details, n, n,
        (repository.state.value as RestoreState).duplicateCount)

    /** The state the screen was given, its counts, and the two lines of the row, after a backup started on the screen. */
    private fun afterBackup(worker: (Context, WorkerParameters) -> ListenableWorker): String {
        viewModel(worker).startBackup(BackupType.MANUAL)
        waitForTheEnd()
        return shownBackup()
    }

    private fun shownBackup(): String {
        val state = repository.state.value as BackupState
        return "${state.state} ${state.currentSyncedItems} of ${state.itemsToSync}: ${lines()}"
    }

    private fun afterRestore(worker: (Context, WorkerParameters) -> ListenableWorker): String {
        viewModel(worker).startRestore()
        waitForTheEnd()
        val state = repository.state.value as RestoreState
        return "${state.state} ${state.actualRestoredCount} of ${state.itemsToRestore}: ${lines()}"
    }

    private fun lines() = listOf(R.id.status_label, R.id.details_sync_label)
        .joinToString(", ") { view.findViewById<TextView>(it).text }

    private fun idle() = shadowOf(Looper.getMainLooper()).idle()

    /** A run that does not end in time fails here, by name. */
    private fun waitForTheEnd() {
        waitUntil { repository.state.value.isFinished }
        assertWithMessage("the run has ended within the limit; state: " + repository.state.value)
            .that(repository.state.value.isFinished).isTrue()
    }

    /**
     * Runs the main thread's tasks until [reached], for three times TURN_LIMIT_MS at most: the first test
     * of a process also loads the worker's classes in here. It says nothing when the time runs out; what
     * follows judges.
     */
    private fun waitUntil(reached: () -> Boolean) {
        val end = System.nanoTime() + 3 * TURN_LIMIT_MS * 1_000_000
        idle()
        while (!reached() && System.nanoTime() < end) {
            Thread.sleep(10)
            idle()
        }
    }

    /** The view model over the real scheduler and the test library's WorkManager, whose only worker is [worker]. */
    private fun viewModel(worker: (Context, WorkerParameters) -> ListenableWorker): MainViewModel {
        val factory = object : WorkerFactory() {
            override fun createWorker(appContext: Context, workerClassName: String, workerParameters: WorkerParameters) =
                worker(appContext, workerParameters)
        }
        val config = Configuration.Builder()
            .setMinimumLoggingLevel(Log.DEBUG)
            .setExecutor(Executors.newSingleThreadExecutor())
            .setWorkerFactory(factory)
            .build()
        WorkManagerTestInitHelper.initializeTestWorkManager(context, config)
        val secretStore = Mockito.mock(SecretStore::class.java)
        return MainViewModel(context, repository, WorkManagerScheduler(context, Preferences(context), secretStore), secretStore)
    }

    private fun ending(result: ListenableWorker.Result) = { appContext: Context, params: WorkerParameters ->
        object : Worker(appContext, params) {
            override fun doWork() = result
        }
    }

    private fun realBackup(transport: RecordingTransport = RecordingTransport()) = { appContext: Context, params: WorkerParameters ->
        val prefs = Preferences(appContext)
        val authPrefs = AuthPreferences(appContext)
        BackupWorker(appContext, params, prefs, authPrefs, MailTransportFactory { transport },
            ContactAccessor(), WorkerEngineFactory(appContext, prefs, authPrefs))
    }

    private fun realRestore(transport: RecordingTransport) = { appContext: Context, params: WorkerParameters ->
        val prefs = Preferences(appContext)
        val authPrefs = AuthPreferences(appContext)
        RestoreWorker(appContext, params, prefs, authPrefs, MailTransportFactory { transport }, InMemoryCheckpointStore(),
            RestoreInsertInterceptor.NoOp, ContactAccessor(), WorkerEngineFactory(appContext, prefs, authPrefs))
    }

    private companion object {
        const val PHONE = "+15550450001"
    }
}
