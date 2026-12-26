package com.zegoggles.smssync.activity

import android.content.Context
import android.os.Looper
import android.util.Log
import android.view.ContextThemeWrapper
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.TextView
import androidx.preference.PreferenceViewHolder
import androidx.work.Configuration
import androidx.work.ListenableWorker
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.testing.WorkManagerTestInitHelper
import androidx.work.workDataOf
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
import com.zegoggles.smssync.service.LateSmsHarness
import com.zegoggles.smssync.service.MmsWithAddressAndText
import com.zegoggles.smssync.service.RefusingTestTransport
import com.zegoggles.smssync.service.SmsFixture
import com.zegoggles.smssync.service.TURN_LIMIT_MS
import com.zegoggles.smssync.service.WorkerEngineFactory
import com.zegoggles.smssync.service.registerProvider
import com.zegoggles.smssync.service.state.BackupState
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
 * U-088 (AC-7): what the main screen says when a backup started there has ended because the mail server refused
 * a message. As in FinishedRunScreenTest, each test goes from MainViewModel through the scheduler and
 * WorkManager's test library to the real status row; the worker is a stand-in that returns a certain result, or
 * the real one over a transport that refuses.
 *
 * A run that does not end is waited for during three times TURN_LIMIT_MS, as in that class (the first test of
 * a process also loads the worker's classes inside its wait), and then fails its test by name.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class RefusedBackupScreenTest {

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

    /** AC-7 (a): the kind in brackets, or several, and the server's words. */
    @Test
    fun refusedBackup_showsTheKindAndTheServersWords() {
        assertWithMessage("the row after a backup whose SMS was refused").that(afterBackup(refusal("SMS", "Mailbox is full")))
            .isEqualTo("ERROR: Error, The mail server refused a message (SMS). The server says: \u201cMailbox is full\u201d. The next backup tries it again.")
        assertWithMessage("what another reader of the state gets as the error's text").that(repository.state.value.getErrorMessage(context.resources))
            .isEqualTo(context.getString(R.string.status_unknown_error))
        assertWithMessage("the row after a backup whose MMS and calls were refused").that(afterBackup(refusal("MMS,CALLLOG", "Over quota")))
            .isEqualTo("ERROR: Error, The mail server refused a message (MMS, Call log). The server says: \u201cOver quota\u201d. The next backup tries it again.")
    }

    /** AC-7 (b). */
    @Test
    fun refusedBackupWithoutWords_saysThatTheServerGaveNoReason() {
        assertWithMessage("the row after a backup whose SMS was refused without a reason").that(afterBackup(refusal("SMS", null)))
            .isEqualTo("ERROR: Error, The mail server refused a message (SMS) and gave no reason. The next backup tries it again.")
    }

    /** AC-7 (c): the server's words are a format argument and plain text. */
    @Test
    fun serversWords_areShownCharacterForCharacter() {
        assertWithMessage("the row after a refusal whose words hold format characters, markup and a link")
            .that(afterBackup(refusal("SMS", TRICKY)))
            .isEqualTo("ERROR: Error, The mail server refused a message (SMS). The server says: \u201c$TRICKY\u201d. The next backup tries it again.")
        val details = view.findViewById<TextView>(R.id.details_sync_label)
        assertWithMessage("links in the details, and its auto-link mask").that("${details.urls.size} ${details.autoLinkMask}").isEqualTo("0 0")
    }

    /** AC-7 (d): every other failed backup, and a failed restore, are shown as before, whatever their data hold. */
    @Test
    fun otherFailures_areShownAsBefore() {
        val asBefore = "ERROR: ${context.getString(R.string.status_unknown_error)}, " +
            context.getString(R.string.status_unknown_error_details, context.getString(R.string.status_unknown_error))
        for (reason in listOf("backoff_cap_exceeded", "auth_error_after_refresh", "For input string: \"99999999999\"")) {
            val result = ListenableWorker.Result.failure(workDataOf(BackupWorker.KEY_FAILURE_REASON to reason,
                BackupWorker.KEY_REFUSED_KINDS to "SMS", BackupWorker.KEY_REFUSED_TEXT to "Mailbox is full"))
            assertWithMessage("the row after a failed backup with the reason of ${reason.length} characters").that(afterBackup(result)).isEqualTo(asBefore)
        }
        assertWithMessage("the row after a failed backup without data").that(afterBackup(ListenableWorker.Result.failure())).isEqualTo(asBefore)
        repository.emitState(BackupState())
        viewModel(ending(refusal("SMS", "Mailbox is full"))).startRestore()
        waitForTheEnd("the failed restore")
        assertWithMessage("the row after a failed restore whose data name a refusal").that(shown()).isEqualTo(asBefore)
    }

    /**
     * AC-7 (a), from the worker to the row: the real BackupWorker, a refused SMS and a refused MMS. The backup
     * ends after one attempt, the row leaves the running state, and the buttons are as after any error.
     */
    @Test
    fun realRefusedManualBackup_endsAfterOneAttempt_withTheReason() {
        harness.sms.add(SmsFixture.D, PHONE, "sms 0")
        val mms = harness.registerMms()
        registerProvider(context, "mms", MmsWithAddressAndText(mms, PHONE))
        mms.add(SmsFixture.D / 1000 + 120, null, null, type = SmsFixture.SENT)
        val transport = RefusingTestTransport().apply {
            refuse[DataType.SMS] = "Mailbox is full"
            refuse[DataType.MMS] = "Mailbox is full"
        }
        viewModel(realBackup(transport)).startBackup(BackupType.MANUAL)
        waitForTheEnd("the refused backup")
        assertWithMessage("the row after the real worker's refused backup").that(shown())
            .isEqualTo("ERROR: Error, The mail server refused a message (SMS, MMS). The server says: \u201cMailbox is full\u201d. The next backup tries it again.")
        assertWithMessage("kinds the refused backup offered").that(transport.offered.toString()).isEqualTo("[SMS, MMS]")
        val backup = view.findViewById<Button>(R.id.sync_button)
        val restore = view.findViewById<Button>(R.id.restore_button)
        assertWithMessage("the buttons after the refused backup")
            .that("${backup.text} ${backup.isEnabled}, ${restore.text} ${restore.isEnabled}")
            .isEqualTo("${context.getString(R.string.ui_sync_button_label_idle)} true, ${context.getString(R.string.ui_restore_button_label_idle)} true")
    }

    // ---- Helpers ----------------------------------------------------------------------------------------------

    /** The failure the worker returns for a refusal: its reason, the kinds, and the text if there is one. */
    private fun refusal(kinds: String, text: String?): ListenableWorker.Result = ListenableWorker.Result.failure(
        if (text == null) workDataOf(BackupWorker.KEY_FAILURE_REASON to BackupWorker.REASON_MESSAGE_REFUSED, BackupWorker.KEY_REFUSED_KINDS to kinds)
        else workDataOf(BackupWorker.KEY_FAILURE_REASON to BackupWorker.REASON_MESSAGE_REFUSED, BackupWorker.KEY_REFUSED_KINDS to kinds,
            BackupWorker.KEY_REFUSED_TEXT to text))

    /**
     * The state the screen was given and the two lines of the row, after a backup that was started on the screen
     * and ended with [result]. Each call has a view model and a WorkManager of its own, as each test of
     * FinishedRunScreenTest has, so that no earlier work of the same name is there to be observed.
     */
    private fun afterBackup(result: ListenableWorker.Result): String {
        repository.emitState(BackupState())
        viewModel(ending(result)).startBackup(BackupType.MANUAL)
        waitForTheEnd("the backup")
        return shown()
    }

    /** A stand-in for either worker that returns [result]. */
    private fun ending(result: ListenableWorker.Result) = { appContext: Context, params: WorkerParameters ->
        object : Worker(appContext, params) {
            override fun doWork() = result
        }
    }

    private fun shown() = "${repository.state.value.state}: " +
        listOf(R.id.status_label, R.id.details_sync_label).joinToString(", ") { view.findViewById<TextView>(it).text }

    private fun idle() = shadowOf(Looper.getMainLooper()).idle()

    /** Runs the main thread's tasks until the run has ended, for three times TURN_LIMIT_MS at most; a run that has not ended fails here, by name. */
    private fun waitForTheEnd(what: String) {
        val limit = 3 * TURN_LIMIT_MS
        val end = System.nanoTime() + limit * 1_000_000
        idle()
        while (!repository.state.value.isFinished && System.nanoTime() < end) {
            Thread.sleep(10)
            idle()
        }
        assertWithMessage("$what has ended within $limit ms; state " + repository.state.value.state)
            .that(repository.state.value.isFinished).isTrue()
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

    private fun realBackup(transport: RefusingTestTransport) = { appContext: Context, params: WorkerParameters ->
        val prefs = Preferences(appContext)
        val authPrefs = AuthPreferences(appContext)
        BackupWorker(appContext, params, prefs, authPrefs, MailTransportFactory { transport },
            ContactAccessor(), WorkerEngineFactory(appContext, prefs, authPrefs))
    }

    private companion object {
        const val PHONE = "+15550880003"
        const val TRICKY = "100%s %1\$d <b>x</b> https://example.org"
    }
}
