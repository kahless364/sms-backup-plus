package com.zegoggles.smssync

import android.content.Context
import android.os.Looper
import android.view.ContextThemeWrapper
import android.view.LayoutInflater
import android.widget.FrameLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.preference.PreferenceManager
import androidx.preference.PreferenceViewHolder
import androidx.work.Configuration
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.testing.WorkManagerTestInitHelper
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.activity.MainViewModel
import com.zegoggles.smssync.activity.StatusPreference
import com.zegoggles.smssync.mail.transport.MailException
import com.zegoggles.smssync.preferences.CredentialFiles
import com.zegoggles.smssync.preferences.Preferences
import com.zegoggles.smssync.scheduler.BackupScheduler
import com.zegoggles.smssync.scheduler.RestoreSchedulerConfig
import com.zegoggles.smssync.scheduler.ScheduledJob
import com.zegoggles.smssync.scheduler.WorkManagerScheduler
import com.zegoggles.smssync.service.BackupType
import com.zegoggles.smssync.service.exception.EncryptionDegradedException
import com.zegoggles.smssync.service.state.BackupState
import com.zegoggles.smssync.service.state.RestoreState
import com.zegoggles.smssync.service.state.SmsSyncState
import com.zegoggles.smssync.service.state.SyncEvent
import com.zegoggles.smssync.service.state.SyncState
import com.zegoggles.smssync.service.state.SyncStateRepository
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLog
import java.util.concurrent.Executor
import java.util.concurrent.TimeUnit

/**
 * BUG-048: what a start does after the mark "the store could not be opened" has gone (CNTR-MODERNIZATION-003,
 * "After it has gone"). The real App handles the settings event (rescheduleJobs) with the real settings, the real
 * scheduler and WorkManager's test form, whose tasks run at once in the order of the calls; no worker starts. Only
 * the store's opening is a double ([CredentialFiles]). A start is [CredentialStoreStart.run]; its step waits in the
 * main looper until [idle], so each order is forced, not timed. "Guard": passes before the fix too.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class CredentialStoreStartTest {

    private lateinit var app: App
    private lateinit var files: CredentialFiles
    private lateinit var preferences: Preferences
    private lateinit var scheduler: BackupScheduler
    private lateinit var repository: SyncStateRepository
    private var opens = true

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        app = RuntimeEnvironment.application as App
        app.credentialMigration.get(30, TimeUnit.SECONDS)
        idle()
        WorkManagerTestInitHelper.initializeTestWorkManager(app,
            Configuration.Builder().setExecutor(Executor { }).build())

        files = CredentialFiles(app)
        files.putMarker()
        preferences = Mockito.spy(Preferences(app))
        Mockito.doAnswer { files.store(opens).migrateFromPlaintext() }.`when`(preferences).migrate()
        scheduler = WorkManagerScheduler(app, preferences, files.store())
        repository = App.syncStateRepository()
        app.preferences = preferences
        app.scheduler = scheduler
        set("enable_auto_sync", true)
    }

    @Test
    fun theMarkHasGone_backupsAndRestoreAreEnqueuedAgain() {
        files.putMark()
        assertWithMessage("precondition: refused while marked").that(enqueueAll()).containsExactly(null, null, null, null)
        startAndStep()
        assertWithMessage("manual, incoming, broadcast, restore").that(enqueueAll()).doesNotContain(null)
    }

    /** Guard (AC-5): an opening that fails at three starts leaves everything refused. */
    @Test
    fun theStoreNeverOpens_everythingStaysRefused() {
        opens = false
        repeat(3) {
            startAndStep()
            assertWithMessage("manual, incoming, broadcast, restore").that(enqueueAll())
                .containsExactly(null, null, null, null)
        }
        assertThat(registered()).isEmpty()
    }

    private fun enqueueAll(): List<ScheduledJob?> = listOf(
        scheduler.scheduleManual(BackupType.MANUAL), scheduler.scheduleIncoming(), scheduler.scheduleImmediate(),
        scheduler.scheduleRestore(RestoreSchedulerConfig("restore", "restore")))

    // ---- AC-2 (a), (b): both are registered, whatever the order ----

    @Test
    fun nothingRegistered_bothAreRegistered() {
        files.putMark()
        startAndStep()
        assertThat(registered().keys).containsExactly(REGULAR, TRIGGER)
    }

    @Test
    fun settingsEvent_beforeTheMarkGoes_bothAreRegistered() {
        registerBothThenMark()
        settingsEvent()
        assertWithMessage("precondition: cancelled, and refused the new ones").that(registered()).isEmpty()
        startAndStep()
        assertThat(registered().keys).containsExactly(REGULAR, TRIGGER)
    }

    /** The mark goes after the event's scheduleRegular() was refused and before its scheduleContentTrigger(). */
    @Test
    fun settingsEvent_whileTheMarkGoes_bothAreRegistered() {
        registerBothThenMark()
        val real = scheduler
        app.scheduler = object : BackupScheduler by real {
            override fun scheduleContentTrigger(): ScheduledJob? {
                start()
                return real.scheduleContentTrigger()
            }
        }
        settingsEvent()
        idle()
        assertThat(registered().keys).containsExactly(REGULAR, TRIGGER)
    }

    @Test
    fun settingsEvent_afterTheMarkHasGone_beforeTheStep_bothAreRegistered() {
        registerBothThenMark()
        start()
        settingsEvent()
        idle()
        assertThat(registered().keys).containsExactly(REGULAR, TRIGGER)
    }

    @Test
    fun settingsEvent_afterTheStep_bothAreRegistered() {
        registerBothThenMark()
        startAndStep()
        settingsEvent()
        assertThat(registered().keys).containsExactly(REGULAR, TRIGGER)
    }

    // ---- AC-2 (c), (d), (e) ----

    /** Guard. */
    @Test
    fun bothStillRegistered_keepTheirIds() {
        registerBothThenMark()
        val before = registered()
        startAndStep()
        assertThat(registered()).isEqualTo(before)
    }

    /** Guard. The second half: switched off between the migration and the step, which reads the setting itself. */
    @Test
    fun autoBackupOff_nothingIsRegistered() {
        files.putMark()
        set("enable_auto_sync", false)
        startAndStep()
        assertThat(registered()).isEmpty()

        files.putMark()
        set("enable_auto_sync", true)
        start()
        set("enable_auto_sync", false)
        idle()
        assertThat(registered()).isEmpty()
    }

    @Test
    fun oneScheduleIsNever_onlyTheOtherIsRegistered() {
        for ((never, other) in listOf("auto_backup_schedule" to TRIGGER, "auto_backup_incoming_schedule" to REGULAR)) {
            files.putMark()
            set(never, "-1")
            startAndStep()
            assertWithMessage("$never = Never").that(registered().keys).containsExactly(other)
            scheduler.cancelAll()
            set(never, "3600")
        }
    }

    /** Guard. Only the scheduler given to the start is asked: another part of App.onCreate may call App's. */
    @Test
    fun notMarkedBefore_orStillMarked_theSchedulerIsNotCalled() {
        scheduler = Mockito.mock(BackupScheduler::class.java)
        startAndStep()
        assertWithMessage("precondition: not marked").that(files.store().isEncryptionDegraded).isFalse()
        opens = false
        repeat(2) { startAndStep() }
        assertWithMessage("precondition: marked").that(files.store().isEncryptionDegraded).isTrue()
        Mockito.verifyNoInteractions(scheduler)
    }

    /** IC-4 and the thread: two calls on the main thread, no cancel, no settings event. */
    @Test
    fun theStep_runsOnTheMainThread_makesTwoCalls_andSendsNoEvent() {
        files.putMark()
        val calls = mutableListOf<String>()
        scheduler = Mockito.mock(BackupScheduler::class.java) { call ->
            calls += "${call.method.name} main=${Looper.myLooper() == Looper.getMainLooper()}"
            null
        }
        val events = mutableListOf<SyncEvent>()
        val real = repository
        repository = object : SyncStateRepository by real {
            override fun tryEmitEvent(event: SyncEvent): Boolean = events.add(event)
        }
        val start = newStart()
        Thread { start.run() }.apply { start() }.join()
        assertWithMessage("calls before the main thread is free").that(calls).isEmpty()
        idle()
        assertThat(calls).containsExactly("scheduleRegular main=true", "scheduleContentTrigger main=true").inOrder()
        assertThat(events).isEmpty()
    }

    /** What follows in Preferences.migrate() can throw; the mark has gone by then, and no later start would see it. */
    @Test
    fun theMigrationThrowsAfterTheMarkHasGone_bothAreRegistered() {
        files.putMark()
        Mockito.doAnswer {
            files.store().migrateFromPlaintext()
            throw IllegalStateException("after the store")
        }.`when`(preferences).migrate()
        assertThrows(IllegalStateException::class.java) { start() }
        idle()
        assertThat(registered().keys).containsExactly(REGULAR, TRIGGER)
    }

    // ---- AC-3: the screen ----

    /** On the real status row: it draws not every state that is published. */
    @Test
    fun theEncryptionErrorOnTheScreen_goesWithTheMark() {
        val themed = ContextThemeWrapper(app, R.style.SMSBackupPlusTheme_Light)
        val view = LayoutInflater.from(themed).inflate(R.layout.status, FrameLayout(themed), false)
        val row = StatusPreference(themed)
        row.onBindViewHolder(PreferenceViewHolder.createInstanceForTests(view))
        val label = view.findViewById<TextView>(R.id.status_label)
        val screen = MainViewModel(app, repository, scheduler, files.store())
        for (show in listOf<() -> Unit>({ screen.checkDegradedOnLaunch() },
            { screen.startBackup(BackupType.MANUAL) }, { screen.startRestore() })) {
            files.putMark()
            show()
            assertWithMessage("precondition: the row").that(label.text.toString())
                .isEqualTo(app.getString(R.string.status_encryption_degraded))
            startAndStep()
            assertThat(repository.state.value.exception).isNull()
            assertThat(repository.state.value.state).isEqualTo(SmsSyncState.INITIAL)
            assertWithMessage("the row").that(label.text.toString()).isEqualTo(app.getString(R.string.status_idle))
        }
        row.onDetached()
    }

    /** Guard. */
    @Test
    fun anotherStateOnTheScreen_isNotReplaced() {
        for (state in listOf<SyncState>(
            BackupState(SmsSyncState.BACKUP, 1, 2, BackupType.MANUAL, null, null),
            BackupState(SmsSyncState.ERROR, 0, 0, BackupType.MANUAL, null, MailException("another error")),
            RestoreState(SmsSyncState.RESTORE, 1, 2, 1, 0, null, null))) {
            files.putMark()
            repository.emitState(state)
            startAndStep()
            assertThat(repository.state.value).isSameInstanceAs(state)
        }
    }

    /** Guard. */
    @Test
    fun theMarkStays_theErrorStays() {
        files.putMark()
        MainViewModel(app, repository, scheduler, files.store()).checkDegradedOnLaunch()
        opens = false
        startAndStep()
        assertThat(repository.state.value.exception).isInstanceOf(EncryptionDegradedException::class.java)
    }

    /**
     * IC-2: the start of App itself, with the mark in the real file and a migration that takes it away. App.onCreate
     * runs a second time here; Hilt injects only at the first, so the stand-ins stay. Another part of onCreate may
     * make further calls, but not this one before the main thread is free. The migration runs on a thread of its own,
     * and the gate for the readers of the credentials opens after it.
     */
    @Test
    fun appOnCreate_runsTheStart() {
        val mark = app.getSharedPreferences("credentials_meta", Context.MODE_PRIVATE)
        val key = "__secretstore_encryption_degraded__"
        check(mark.edit().putBoolean(key, true).commit())
        var onTheMainThread = true
        var gateOpen = true
        Mockito.doAnswer {
            onTheMainThread = Looper.myLooper() == Looper.getMainLooper()
            gateOpen = ShadowLog.getLogs().any { "migration gate signalled" in it.msg.orEmpty() }
            check(mark.edit().putBoolean(key, false).commit())
        }.`when`(preferences).migrate()
        app.scheduler = Mockito.mock(BackupScheduler::class.java)
        ShadowLog.clear()
        app.onCreate()
        app.credentialMigration.get(30, TimeUnit.SECONDS)
        assertWithMessage("migrated on the main thread").that(onTheMainThread).isFalse()
        assertWithMessage("the gate was open during the migration").that(gateOpen).isFalse()
        Mockito.verify(app.scheduler, Mockito.never()).scheduleRegular()
        idle()
        assertThat(Mockito.mockingDetails(app.scheduler).invocations.map { it.method.name })
            .containsAtLeast("scheduleRegular", "scheduleContentTrigger").inOrder()
    }

    // ---- helpers ----

    private fun newStart() =
        CredentialStoreStart(files.store(), preferences, scheduler, repository, ContextCompat.getMainExecutor(app))

    /** A start up to the end of its migration; what it hands to the main thread waits there until [idle]. */
    private fun start() = newStart().run()

    private fun startAndStep() {
        start()
        idle()
    }

    private fun idle() = shadowOf(Looper.getMainLooper()).idle()

    private fun registerBothThenMark() {
        scheduler.scheduleRegular()
        scheduler.scheduleContentTrigger()
        assertWithMessage("precondition: registered").that(registered().keys).containsExactly(REGULAR, TRIGGER)
        files.putMark()
    }

    /** The settings event as an app update sends it, handled by App at once: this thread is the main thread. */
    private fun settingsEvent() {
        val handled = Mockito.mockingDetails(preferences).invocations.size
        check(App.syncStateRepository().tryEmitEvent(SyncEvent.AutoBackupSettingsChanged))
        check(Mockito.mockingDetails(preferences).invocations.size > handled) { "fixture: the event was not handled" }
    }

    /** The unfinished entries: unique name to id. */
    private fun registered(): Map<String, Any> = listOf(REGULAR, TRIGGER).flatMap { name ->
        WorkManager.getInstance(app).getWorkInfosForUniqueWork(name).get()
            .filter { it.state == WorkInfo.State.ENQUEUED }.map { name to it.id }
    }.toMap()

    private fun set(key: String, value: Any) {
        PreferenceManager.getDefaultSharedPreferences(app).edit().apply {
            if (value is Boolean) putBoolean(key, value) else putString(key, value as String)
        }.commit()
    }

    private companion object {
        const val REGULAR = "REGULAR"
        const val TRIGGER = "CONTENT_TRIGGER"
    }
}
