package com.zegoggles.smssync.activity

import android.content.Context
import android.os.Looper
import android.util.Log
import android.view.ContextThemeWrapper
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.preference.PreferenceManager
import androidx.preference.PreferenceViewHolder
import androidx.work.Configuration
import androidx.work.ListenableWorker
import androidx.work.WorkManager
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.testing.WorkManagerTestInitHelper
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.App
import com.zegoggles.smssync.R
import com.zegoggles.smssync.contacts.ContactAccessor
import com.zegoggles.smssync.di.MailTransportFactory
import com.zegoggles.smssync.preferences.AuthPreferences
import com.zegoggles.smssync.preferences.Preferences
import com.zegoggles.smssync.preferences.SecretStore
import com.zegoggles.smssync.scheduler.WorkManagerScheduler
import com.zegoggles.smssync.service.BackupType
import com.zegoggles.smssync.service.BackupWorker
import com.zegoggles.smssync.service.LateSmsHarness
import com.zegoggles.smssync.service.RecordingTransport
import com.zegoggles.smssync.service.SmsFixture
import com.zegoggles.smssync.service.TURN_LIMIT_MS
import com.zegoggles.smssync.service.TurnBench
import com.zegoggles.smssync.service.WorkerEngineFactory
import com.zegoggles.smssync.service.appLines
import com.zegoggles.smssync.service.state.BackupState
import com.zegoggles.smssync.service.state.SmsSyncState
import com.zegoggles.smssync.service.state.SyncEvent
import com.zegoggles.smssync.service.state.SyncStateRepository
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLog

/**
 * U-086 (CNTR-MODERNIZATION-006, WAITING_BACKUP; the product owner's decision PO-N): what the main
 * screen shows while a backup started there waits for another one, and what its button does. The status
 * row is the real StatusPreference bound to its real layout, over the app's own repository. The second
 * test goes the whole way: MainViewModel, the scheduler, WorkManager's test library and the real worker.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class WaitingBackupScreenTest {

    private lateinit var context: Context
    private lateinit var repository: SyncStateRepository
    private lateinit var row: StatusPreference
    private lateinit var view: View
    private val events = CopyOnWriteArrayList<SyncEvent>()
    private val collector = CoroutineScope(Job() + Dispatchers.Main.immediate)

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        context = RuntimeEnvironment.application
        repository = App.syncStateRepository()
        val themed = ContextThemeWrapper(context, R.style.SMSBackupPlusTheme_Light)
        view = LayoutInflater.from(themed).inflate(R.layout.status, FrameLayout(themed), false)
        row = StatusPreference(themed)
        row.onBindViewHolder(PreferenceViewHolder.createInstanceForTests(view))
        collector.launch { repository.events.collect { events.add(it) } }
        idle()
        ShadowLog.clear()
    }

    @After
    fun tearDown() {
        row.onDetached()
        collector.cancel()
    }

    /** The row alone, state by state. */
    @Test
    fun row_whileABackupWaits_thenAtItsLogin_thenStopped() {
        assertWithMessage("states of the screen").that(SmsSyncState.values().map { it.name }).contains(WAITING)
        val waiting = manual(WAITING)
        assertWithMessage("a waiting backup counts as running, as finished").that(listOf(waiting.isRunning, waiting.isFinished))
            .containsExactly(true, false).inOrder()

        repository.emitState(waiting)
        idle()
        assertShowsTheWait()

        repository.emitState(manual("LOGIN"))
        idle()
        assertWithMessage("the row at the login after the wait").that(shown())
            .containsExactly("Working", "Logging in…", "Stop", "enabled", "Restore disabled").inOrder()

        repository.emitState(manual(WAITING))
        idle()
        backupButton().performClick()
        idle()
        assertWithMessage("the row after the button was pressed").that(shown())
            .containsExactly("Working", WAITING_TEXT, "Stopping", "disabled", "Restore disabled").inOrder()
        assertWithMessage("events of the button").that(events).containsExactly(SyncEvent.Cancel(SyncEvent.Cancel.Origin.USER))

        repository.emitState(manual("CANCELED_BACKUP"))
        idle()
        assertWithMessage("the row after the cancel").that(shown().filter { it != detailsText() })
            .containsExactly("Canceled", "Backup", "enabled", "Restore enabled").inOrder()
    }

    /** From the start on the screen to "Canceled", while another backup is held in its upload. */
    @Test
    fun manualBackupThatWaits_isShown_andStoppedFromTheScreen() {
        val harness = LateSmsHarness(context)
        PreferenceManager.getDefaultSharedPreferences(context).edit().putBoolean("enable_auto_sync", true).commit()
        harness.sms.add(SmsFixture.D, "+15550860001", "u086 screen")
        val transportsCreated = AtomicInteger()
        startWorkManager(transportsCreated)
        val secretStore = Mockito.mock(SecretStore::class.java)
        val viewModel = MainViewModel(context, repository, WorkManagerScheduler(context, Preferences(context), secretStore), secretStore)

        TurnBench(harness).use { bench ->
            try {
                val (busy, gate) = bench.heldInItsUpload(BackupType.REGULAR)
                val listeners = listeners()
                viewModel.startBackup(BackupType.MANUAL)
                waitUntil { state() == WAITING || repository.state.value.isFinished }
                assertWithMessage("state of the screen while the backup waits").that(state()).isEqualTo(WAITING)
                assertShowsTheWait()

                // The view model listens for the cancel on a thread of its own; events are not repeated for latecomers.
                waitUntil { listeners() > listeners }
                backupButton().performClick()
                waitUntil { repository.state.value.isFinished }
                assertWithMessage("state of the screen after the button").that(state()).isEqualTo("CANCELED_BACKUP")
                assertWithMessage("headline after the button").that(shown().first()).isEqualTo("Canceled")
                assertWithMessage("events of the button").that(events).containsExactly(SyncEvent.Cancel(SyncEvent.Cancel.Origin.USER))
                waitUntil { appLines("BackupWorker: run cancelled").isNotEmpty() }
                assertWithMessage("\"run cancelled\" lines").that(appLines("BackupWorker: run cancelled").map { it.type }).containsExactly(Log.INFO)
                assertWithMessage("transports the manual backup created").that(transportsCreated.get()).isEqualTo(0)

                gate.open()
                assertWithMessage("end of the busy backup").that(busy.finish()).isEqualTo("success")
            } finally {
                // After a failure the manual backup may still wait; without this it would get the turn when the bench closes.
                WorkManager.getInstance(context).cancelAllWork()
            }
        }
    }

    // ---- Helpers ------------------------------------------------------------------------------------

    private fun manual(state: String) = BackupState(SmsSyncState.valueOf(state), 0, 0, BackupType.MANUAL, null, null)

    private fun state(): String = repository.state.value.state.name

    private fun assertShowsTheWait() {
        assertWithMessage("the row while the backup waits").that(shown())
            .containsExactly("Working", WAITING_TEXT, "Stop", "enabled", "Restore disabled").inOrder()
        // The colour is set beside the icon; without the row's own attributes every colour is 0 here.
        val bar = view.findViewById<ProgressBar>(R.id.details_sync_progress)
        assertWithMessage("icon and moving bar while the backup waits").that(listOf(row.currentIconKind.name, bar.isIndeterminate))
            .containsExactly("SYNCING", true).inOrder()
    }

    /** Headline, details, label and state of the backup button, state of the restore button. */
    private fun shown(): List<String> {
        val restoreButton = view.findViewById<Button>(R.id.restore_button)
        return listOf(view.findViewById<TextView>(R.id.status_label).text.toString(), detailsText(), backupButton().text.toString(),
            if (backupButton().isEnabled) "enabled" else "disabled",
            if (restoreButton.isEnabled) "Restore enabled" else "Restore disabled")
    }

    private fun detailsText() = view.findViewById<TextView>(R.id.details_sync_label).text.toString()

    private fun backupButton() = view.findViewById<Button>(R.id.sync_button)

    private fun idle() = shadowOf(Looper.getMainLooper()).idle()

    /** Runs the main thread's tasks until [reached], for TURN_LIMIT_MS at most; what follows asserts the outcome. */
    private fun waitUntil(reached: () -> Boolean) {
        val end = System.nanoTime() + TURN_LIMIT_MS * 1_000_000
        idle()
        while (!reached() && System.nanoTime() < end) {
            Thread.sleep(10)
            idle()
        }
    }

    /** How many collectors the repository's events have now. The interface shows a read-only flow, so by reflection. */
    private fun listeners(): Int =
        (repository.javaClass.getDeclaredField("_events").apply { isAccessible = true }.get(repository) as MutableSharedFlow<*>)
            .subscriptionCount.value

    /** The test library's WorkManager; its workers are real BackupWorkers over a recording transport. */
    private fun startWorkManager(transportsCreated: AtomicInteger) {
        val factory = object : WorkerFactory() {
            override fun createWorker(appContext: Context, workerClassName: String,
                                      workerParameters: WorkerParameters): ListenableWorker? {
                if (workerClassName != BackupWorker::class.java.name) return null
                val prefs = Preferences(appContext)
                val authPrefs = AuthPreferences(appContext)
                val transportFactory = MailTransportFactory {
                    transportsCreated.incrementAndGet()
                    RecordingTransport()
                }
                return BackupWorker(appContext, workerParameters, prefs, authPrefs, transportFactory,
                    ContactAccessor(), WorkerEngineFactory(appContext, prefs, authPrefs))
            }
        }
        val config = Configuration.Builder()
            .setMinimumLoggingLevel(Log.DEBUG)
            .setExecutor(Executors.newSingleThreadExecutor())
            .setWorkerFactory(factory)
            .build()
        WorkManagerTestInitHelper.initializeTestWorkManager(context, config)
    }

    private companion object {
        /** CNTR-MODERNIZATION-006 fixes the name; the value does not exist before the change. */
        const val WAITING = "WAITING_BACKUP"
        const val WAITING_TEXT = "Waiting for another backup to finish…"
    }
}
