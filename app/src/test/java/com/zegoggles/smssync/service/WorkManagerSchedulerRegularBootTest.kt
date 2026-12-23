package com.zegoggles.smssync.service

import android.content.Context
import android.util.Log
import androidx.work.BackoffPolicy
import androidx.work.Configuration
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.ListenableWorker
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequest
import androidx.work.PeriodicWorkRequest
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import androidx.work.testing.WorkManagerTestInitHelper
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.mail.DataType
import com.zegoggles.smssync.preferences.DataTypePreferences
import com.zegoggles.smssync.preferences.Preferences
import com.zegoggles.smssync.preferences.SecretStore
import com.zegoggles.smssync.scheduler.ScheduledJob
import com.zegoggles.smssync.scheduler.WorkManagerScheduler
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations
import org.mockito.stubbing.Answer
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLog
import java.util.UUID
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/**
 * U-076 (BUG-026, BUG-027; CNTR-MODERNIZATION-004 v4, Rules 4 and 4a; DES-MODERNIZATION-005, the INV-1 row
 * (D-23) and the "Never" row (D-24)): the regular backup's one registration path, the boot path, the fallback
 * over a one-time entry under REGULAR, and the regular schedule "Never".
 *
 * The harness is WorkManagerSchedulerTest's (Robolectric at SDK 29; WorkManagerTestInitHelper with a
 * single-thread worker executor and BackupWorker.TestableBackupWorkerFactory; the same default stubs). The one
 * addition is a handle on that worker executor, used only by the seeds that run (the SUCCEEDED seed of AC-3 (c)
 * and the periodic seed that has run once) as a completion barrier. WorkManager 2.9.1's test helper replaces the default task executor with a synchronous one, so an
 * enqueue and the listener on its result have both run when the scheduler call returns: no test waits on time.
 *
 * Entries are read with WorkInfo's public accessors (id, generation, periodicityInfo, initialDelayMillis,
 * constraints, tags, state). The backoff is not on WorkInfo; it is read from the internal WorkSpec by
 * reflection, as BackupTriggerWorkerTest does (Room is not on the unit-test compile classpath).
 *
 * Seeded entries are made here, directly through WorkManager, so that no test depends on the scheduler code it
 * judges: (S1) today's boot request, a one-time BackupWorker under REGULAR with REPLACE; (S2) the 900 s periodic
 * that the old scheduleRegular() registered for "Never".
 *
 * Tests marked "Guard" pin behaviour that does not change; they pass before the fix by design and are not gate
 * evidence for the change.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class WorkManagerSchedulerRegularBootTest {

    private lateinit var context: Context
    private lateinit var scheduler: WorkManagerScheduler
    private lateinit var workerExecutor: ExecutorService

    @Mock private lateinit var preferences: Preferences
    @Mock private lateinit var dataTypePreferences: DataTypePreferences
    @Mock private lateinit var secretStore: SecretStore

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        context = RuntimeEnvironment.application

        workerExecutor = Executors.newSingleThreadExecutor()
        val config = Configuration.Builder()
            .setMinimumLoggingLevel(android.util.Log.DEBUG)
            .setExecutor(workerExecutor)
            .setWorkerFactory(BackupWorker.TestableBackupWorkerFactory())
            .build()
        WorkManagerTestInitHelper.initializeTestWorkManager(context, config)

        `when`(preferences.dataTypePreferences).thenReturn(dataTypePreferences)
        `when`(preferences.isAutoBackupEnabled).thenReturn(true)
        `when`(preferences.incomingTimeoutSecs).thenReturn(60)
        `when`(preferences.regularTimeoutSecs).thenReturn(3600)
        `when`(preferences.isWifiOnly).thenReturn(false)
        `when`(preferences.isCallLogBackupAfterCallEnabled()).thenReturn(false)
        `when`(dataTypePreferences.isBackupEnabled(DataType.CALLLOG)).thenReturn(false)
        `when`(secretStore.isEncryptionDegraded()).thenReturn(false)

        scheduler = WorkManagerScheduler(context, preferences, secretStore)
    }

    @After
    fun tearDown() {
        workerExecutor.shutdownNow()
    }

    // -----------------------------------------------------------------------
    // AC-1, AC-2: the boot path keeps or registers the periodic regular backup (D-23 (1), (2))
    // -----------------------------------------------------------------------

    @Test
    fun boot_afterRegisteredRegular_keepsSamePeriodicEntry() {
        scheduler.scheduleRegular()
        val registered = assertOnePeriodicEnqueued("after scheduleRegular()", 3_600_000L)

        scheduler.scheduleBootup()

        val entry = assertOnePeriodicEnqueued("after scheduleBootup()", 3_600_000L)
        assertWithMessage("id (an in-place UPDATE keeps it)").that(entry.id).isEqualTo(registered.id)
        assertWithMessage("generation (an in-place UPDATE raises it by exactly one)")
            .that(entry.generation).isEqualTo(registered.generation + 1)
    }

    @Test
    fun boot_nothingRegistered_registersPeriodic_wifiOnly() = assertBootRegistersNew(true, NetworkType.UNMETERED)

    @Test
    fun boot_nothingRegistered_registersPeriodic_anyNetwork() = assertBootRegistersNew(false, NetworkType.CONNECTED)

    /**
     * Rule 4 and the product owner's decision of 2026-12-22 ("Just resume the schedule"): a registration that has
     * already run keeps its period and its next run time across a boot; the 60 s boot delay has no effect on it.
     * The seed is a periodic entry under REGULAR driven through its first run by the test driver (P-3's form), so
     * WorkManager itself wrote the state a run leaves behind.
     */
    @Test
    fun boot_afterRegularHasRun_keepsTheSchedule() {
        val request = PeriodicWorkRequest.Builder(SucceedingSeedWorker::class.java, 3600L, TimeUnit.SECONDS)
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30L, TimeUnit.SECONDS)
            .addTag(REGULAR)
            .build()
        workManager().enqueueUniquePeriodicWork(REGULAR, ExistingPeriodicWorkPolicy.UPDATE, request).result.get()
        val driver = WorkManagerTestInitHelper.getTestDriver(context)
        assertWithMessage("precondition: the test driver").that(driver).isNotNull()
        driver!!.setAllConstraintsMet(request.id)
        // Completion barrier: the seed's doWork() was handed to the single worker thread before this task.
        workerExecutor.submit(Runnable {}).get()
        val before = assertOnePeriodicEnqueued("precondition: after one run", 3_600_000L)
        assertWithMessage("precondition: periodCount after one run").that(periodCount(before.id)).isEqualTo(1)
        assertWithMessage("precondition: next run = last finish + interval")
            .that(before.nextScheduleTimeMillis).isEqualTo(lastEnqueueTime(before.id) + 3_600_000L)

        scheduler.scheduleBootup()

        val entry = assertOnePeriodicEnqueued("after scheduleBootup()", 3_600_000L)
        assertWithMessage("id (an in-place UPDATE keeps it)").that(entry.id).isEqualTo(before.id)
        assertWithMessage("generation (an in-place UPDATE raises it by exactly one)")
            .that(entry.generation).isEqualTo(before.generation + 1)
        assertWithMessage("periodCount (the registration still counts as run)")
            .that(periodCount(entry.id)).isEqualTo(1)
        assertWithMessage("next run time (the schedule is kept)")
            .that(entry.nextScheduleTimeMillis).isEqualTo(before.nextScheduleTimeMillis)
    }

    // -----------------------------------------------------------------------
    // AC-3: a one-time entry left under REGULAR does not block the registration (D-23 (3))
    // -----------------------------------------------------------------------

    @Test
    fun regular_overOneTimeSeed_enqueued_registersPeriodic() =
        assertRegistersOverSeed(WorkInfo.State.ENQUEUED) { scheduler.scheduleRegular() }

    @Test
    fun regular_overOneTimeSeed_cancelled_registersPeriodic() =
        assertRegistersOverSeed(WorkInfo.State.CANCELLED) { scheduler.scheduleRegular() }

    @Test
    fun regular_overOneTimeSeed_succeeded_registersPeriodic() =
        assertRegistersOverSeed(WorkInfo.State.SUCCEEDED) { scheduler.scheduleRegular() }

    @Test
    fun boot_overOneTimeSeed_enqueued_registersPeriodic() =
        assertRegistersOverSeed(WorkInfo.State.ENQUEUED) { scheduler.scheduleBootup() }

    @Test
    fun boot_overOneTimeSeed_cancelled_registersPeriodic() =
        assertRegistersOverSeed(WorkInfo.State.CANCELLED) { scheduler.scheduleBootup() }

    @Test
    fun boot_overOneTimeSeed_succeeded_registersPeriodic() =
        assertRegistersOverSeed(WorkInfo.State.SUCCEEDED) { scheduler.scheduleBootup() }

    // -----------------------------------------------------------------------
    // AC-4: one non-terminal REGULAR-tagged item, periodic, under REGULAR (D-23 (4))
    // -----------------------------------------------------------------------

    @Test
    fun inv1_regularAndBoot_sequence1_oneNonTerminalPeriodic() {
        scheduler.scheduleRegular()
        scheduler.scheduleBootup()
        assertOneNonTerminalRegularWork()
    }

    @Test
    fun inv1_regularAndBoot_sequence2_oneNonTerminalPeriodic() {
        scheduler.scheduleBootup()
        scheduler.scheduleRegular()
        assertOneNonTerminalRegularWork()
    }

    @Test
    fun inv1_regularAndBoot_sequence3_oneNonTerminalPeriodic() {
        scheduler.scheduleRegular()
        scheduler.scheduleBootup()
        scheduler.cancelAll()
        scheduler.scheduleRegular()
        assertOneNonTerminalRegularWork()
    }

    // -----------------------------------------------------------------------
    // AC-6: the fallback re-reads the gates before it enqueues (BUG-027 Suggested Approach, "Risks")
    // Each gate is open at the first read (scheduleRegular) and closed at the second (the fallback).
    // -----------------------------------------------------------------------

    @Test
    fun fallback_autoBackupOffBeforeFallback_enqueuesNothing() =
        assertFallbackSkipped("autoBackup=false") { `when`(preferences.isAutoBackupEnabled).thenReturn(true, false) }

    @Test
    fun fallback_degradedBeforeFallback_enqueuesNothing() =
        assertFallbackSkipped("degraded=true") { `when`(secretStore.isEncryptionDegraded()).thenReturn(false, true) }

    @Test
    fun fallback_neverBeforeFallback_enqueuesNothing() =
        assertFallbackSkipped("regularTimeoutSecs=-1") { `when`(preferences.regularTimeoutSecs).thenReturn(3600, -1) }

    /**
     * The fallback's own enqueue can fail too, and WorkManager 2.9.1 writes no log line for it (EnqueueRunnable.run
     * only fails the Operation). The scheduler then writes one warning and does not try again. The failure is made by
     * a stand-in for WorkManager that answers every periodic enqueue with an Operation that has really failed.
     */
    @Test
    fun fallback_itselfFails_logsOnceAndDoesNotLoop() {
        seedOneTimeIn(WorkInfo.State.ENQUEUED)
        val real = workManager()
        val request = PeriodicWorkRequest.Builder(BackupWorker::class.java, 3600L, TimeUnit.SECONDS).build()
        val failed = real.enqueueUniquePeriodicWork(REGULAR, ExistingPeriodicWorkPolicy.UPDATE, request)
        assertWithMessage("precondition: the prepared operation has failed")
            .that(runCatching { failed.result.get() }.isFailure).isTrue()
        val policies = mutableListOf<Any?>()
        val implClass = Class.forName("androidx.work.impl.WorkManagerImpl")
        val setDelegate = implClass.getMethod("setDelegate", implClass)
        val failing: Any = Mockito.mock(implClass, Answer<Any?> { call ->
            if (call.method.name == "enqueueUniquePeriodicWork") {
                policies.add(call.arguments[1])
                failed
            } else {
                Mockito.RETURNS_DEFAULTS.answer(call)
            }
        })
        val mark = logMark()
        setDelegate.invoke(null, failing)
        try {
            scheduler.scheduleRegular()
        } finally {
            setDelegate.invoke(null, real)
        }

        val logs = logsSince(mark)
        assertWithMessage("the enqueues (UPDATE, then the fallback, then none)").that(policies)
            .containsExactly(ExistingPeriodicWorkPolicy.UPDATE, ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE).inOrder()
        assertWithMessage("fallback warnings").that(fallbackWarnings(logs)).hasSize(1)
        assertWithMessage("failed-fallback warnings").that(lines(logs, Log.WARN, FAILED_LINE)).hasSize(1)
    }

    // -----------------------------------------------------------------------
    // AC-8, AC-9, AC-10: the regular schedule "Never" (D-24 (1), (2), (3))
    // -----------------------------------------------------------------------

    @Test
    fun never_minusOne_registersNothing() = assertNever(-1, false, NEVER_REGULAR) { scheduler.scheduleRegular() }

    @Test
    fun never_zero_registersNothing() = assertNever(0, false, NEVER_REGULAR) { scheduler.scheduleRegular() }

    @Test
    fun never_afterRegistered_cancelsRegular() = assertNever(-1, true, NEVER_REGULAR) { scheduler.scheduleRegular() }

    @Test
    fun boot_never_minusOne_registersNothing() = assertNever(-1, false, NEVER_BOOT) { scheduler.scheduleBootup() }

    @Test
    fun boot_never_zero_registersNothing() = assertNever(0, false, NEVER_BOOT) { scheduler.scheduleBootup() }

    @Test
    fun boot_never_afterRegistered_cancelsRegular() = assertNever(-1, true, NEVER_BOOT) { scheduler.scheduleBootup() }

    @Test
    fun upgrade_neverSeed_boot_cancels() = assertNeverSeedCancelled { scheduler.scheduleBootup() }

    @Test
    fun upgrade_neverSeed_regular_cancels() = assertNeverSeedCancelled { scheduler.scheduleRegular() }

    // -----------------------------------------------------------------------
    // AC-11, AC-12: guards of unchanged behaviour (D-24 "Guards"; BUG-026 AC-3 to AC-5)
    // -----------------------------------------------------------------------

    /**
     * Guard. It pins the behaviour, not the mechanism: WorkManager itself raises a periodic interval below
     * 15 minutes to 15 minutes (BUG-026 Description item 5), so this still passes if the app's maxOf is removed.
     */
    @Test
    fun regular_belowMinimum_raisedTo900s() {
        for (value in listOf(60, 899, 900)) {
            `when`(preferences.regularTimeoutSecs).thenReturn(value)
            scheduler.scheduleRegular()
            assertOnePeriodicEnqueued("regularTimeoutSecs=$value", 900_000L)
        }
    }

    /** Guard: each offered value of auto_backup_schedule (arrays.xml) is used as given. */
    @Test
    fun regular_offeredValues_useOwnInterval() {
        for (value in listOf(1800, 3600, 7200, 21600, 86400)) {
            `when`(preferences.regularTimeoutSecs).thenReturn(value)
            scheduler.scheduleRegular()
            assertOnePeriodicEnqueued("regularTimeoutSecs=$value", value * 1000L)
        }
    }

    /** Guard: "Never" does not touch the incoming path (BUG-026 AC-5). */
    @Test
    fun never_incomingPathUnchanged() {
        `when`(preferences.regularTimeoutSecs).thenReturn(-1)
        `when`(preferences.incomingTimeoutSecs).thenReturn(60)

        assertWithMessage("scheduleContentTrigger()").that(scheduler.scheduleContentTrigger()).isNotNull()
        val trigger = contentTriggerEntries()
        assertWithMessage("CONTENT_TRIGGER entries").that(trigger).hasSize(1)
        assertWithMessage("CONTENT_TRIGGER state").that(trigger[0].state).isEqualTo(WorkInfo.State.ENQUEUED)

        assertWithMessage("scheduleIncoming()").that(scheduler.scheduleIncoming()).isNotNull()
        val incoming = workManager().getWorkInfosForUniqueWork("INCOMING").get()
        assertWithMessage("INCOMING entries").that(incoming).hasSize(1)
        assertWithMessage("INCOMING initialDelayMillis").that(incoming[0].initialDelayMillis).isEqualTo(60_000L)
    }

    // -----------------------------------------------------------------------
    // AC-13: guards of the gates and the content trigger (BUG-027 AC-6, AC-7; Rules 4 and 4a)
    // -----------------------------------------------------------------------

    /** Guard: the degraded check comes first and changes nothing. */
    @Test
    fun boot_degraded_afterRegistered_leavesItUnchanged() {
        scheduler.scheduleRegular()
        val before = assertOnePeriodicEnqueued("after scheduleRegular()", 3_600_000L)
        `when`(secretStore.isEncryptionDegraded()).thenReturn(true)

        assertWithMessage("scheduleBootup() while degraded").that(scheduler.scheduleBootup()).isNull()

        assertSameEntry(before)
    }

    /** Guard: the degraded check runs before the "Never" rule, so nothing is cancelled. */
    @Test
    fun boot_degraded_never_cancelsNothing() {
        scheduler.scheduleRegular()
        val before = assertOnePeriodicEnqueued("after scheduleRegular()", 3_600_000L)
        `when`(preferences.regularTimeoutSecs).thenReturn(-1)
        `when`(secretStore.isEncryptionDegraded()).thenReturn(true)

        assertWithMessage("scheduleBootup() while degraded, \"Never\"").that(scheduler.scheduleBootup()).isNull()

        assertSameEntry(before)
    }

    /** Guard: the boot path does not touch CONTENT_TRIGGER. */
    @Test
    fun boot_leavesContentTriggerUnchanged() {
        scheduler.scheduleContentTrigger()
        val before = contentTriggerEntries()
        assertWithMessage("CONTENT_TRIGGER entries before").that(before).hasSize(1)

        scheduler.scheduleBootup()

        val after = contentTriggerEntries()
        assertWithMessage("CONTENT_TRIGGER entries after").that(after).hasSize(1)
        assertWithMessage("CONTENT_TRIGGER id").that(after[0].id).isEqualTo(before[0].id)
        assertWithMessage("CONTENT_TRIGGER state").that(after[0].state).isEqualTo(before[0].state)
    }

    /** Guard: auto backup off at boot cancels all (Rule 4, first sentence). */
    @Test
    fun boot_autoBackupOff_cancelsAll() {
        scheduler.scheduleRegular()
        scheduler.scheduleContentTrigger()
        `when`(preferences.isAutoBackupEnabled).thenReturn(false)

        assertWithMessage("scheduleBootup() with auto backup off").that(scheduler.scheduleBootup()).isNull()

        assertWithMessage("non-terminal entries under REGULAR").that(nonTerminalRegularEntries()).isEmpty()
        assertWithMessage("non-terminal entries under CONTENT_TRIGGER")
            .that(contentTriggerEntries().filter { isNonTerminal(it) }).isEmpty()
    }

    // -----------------------------------------------------------------------
    // Shared assertions
    // -----------------------------------------------------------------------

    private fun assertBootRegistersNew(wifiOnly: Boolean, network: NetworkType) {
        `when`(preferences.isWifiOnly).thenReturn(wifiOnly)
        assertWithMessage("precondition: nothing under REGULAR").that(regularEntries()).isEmpty()
        val mark = logMark()

        val job = scheduler.scheduleBootup()

        val entry = assertOnePeriodicEnqueued("after scheduleBootup()", 3_600_000L)
        assertWithMessage("returned job").that(job).isNotNull()
        assertWithMessage("initialDelayMillis (the boot delay of a new registration)")
            .that(entry.initialDelayMillis).isEqualTo(60_000L)
        assertWithMessage("tags").that(entry.tags).contains(REGULAR)
        assertWithMessage("requiredNetworkType (INV-2)").that(entry.constraints.requiredNetworkType).isEqualTo(network)
        assertWithMessage("requiresCharging (INV-2)").that(entry.constraints.requiresCharging()).isFalse()
        val spec = workSpecOf(entry.id)
        assertWithMessage("WorkSpec of the entry").that(spec).isNotNull()
        val specClass = Class.forName("androidx.work.impl.model.WorkSpec")
        assertWithMessage("backoff policy (INV-3)").that(specClass.getField("backoffPolicy").get(spec))
            .isEqualTo(BackoffPolicy.EXPONENTIAL)
        assertWithMessage("backoff delay ms (INV-3)").that(specClass.getField("backoffDelayDuration").getLong(spec))
            .isEqualTo(WorkManagerScheduler.BACKOFF_INITIAL_SECS * 1000L)
        val logs = logsSince(mark)
        assertWithMessage("boot lines").that(lines(logs, Log.DEBUG, BOOT_LINE)).hasSize(1)
        assertWithMessage("fallback warnings").that(fallbackWarnings(logs)).isEmpty()
    }

    private fun assertRegistersOverSeed(state: WorkInfo.State, call: () -> Any?) {
        val seed = seedOneTimeIn(state)
        val mark = logMark()

        call()

        val entry = assertOnePeriodicEnqueued("after the call", 3_600_000L)
        assertWithMessage("the seed is gone (a new id)").that(entry.id).isNotEqualTo(seed)
        assertWithMessage("one-time entries left under REGULAR")
            .that(regularEntries().filter { it.periodicityInfo == null }).isEmpty()
        assertWithMessage("fallback warnings").that(fallbackWarnings(logsSince(mark))).hasSize(1)
    }

    private fun assertOneNonTerminalRegularWork() {
        val tagged = workManager().getWorkInfosByTag(REGULAR).get()
        val active = tagged.filter { isNonTerminal(it) }
        assertWithMessage("non-terminal REGULAR-tagged items").that(active).hasSize(1)
        assertWithMessage("that item is periodic").that(active[0].periodicityInfo).isNotNull()
        val underName = nonTerminalRegularEntries()
        assertWithMessage("non-terminal entries under REGULAR").that(underName).hasSize(1)
        assertWithMessage("the tagged item is the entry under REGULAR").that(active[0].id).isEqualTo(underName[0].id)
        assertWithMessage("every REGULAR-tagged id is an entry of REGULAR (no other unique name holds one)")
            .that(regularEntries().map { it.id }).containsAtLeastElementsIn(tagged.map { it.id })
    }

    private fun assertFallbackSkipped(closedGate: String, stubGateChange: () -> Unit) {
        scheduler.scheduleContentTrigger()
        val trigger = contentTriggerEntries()
        assertWithMessage("precondition: CONTENT_TRIGGER registered").that(trigger).hasSize(1)
        val seed = seedOneTimeIn(WorkInfo.State.ENQUEUED)
        stubGateChange()
        val mark = logMark()

        scheduler.scheduleRegular()

        val entries = regularEntries()
        assertWithMessage("entries under REGULAR").that(entries).hasSize(1)
        assertWithMessage("periodic entries under REGULAR").that(entries.filter { it.periodicityInfo != null }).isEmpty()
        assertWithMessage("the seed is left as it was (id)").that(entries[0].id).isEqualTo(seed)
        assertWithMessage("the seed is left as it was (state)").that(entries[0].state).isEqualTo(WorkInfo.State.ENQUEUED)
        val after = contentTriggerEntries()
        assertWithMessage("CONTENT_TRIGGER entries").that(after).hasSize(1)
        assertWithMessage("CONTENT_TRIGGER id").that(after[0].id).isEqualTo(trigger[0].id)
        assertWithMessage("CONTENT_TRIGGER state").that(after[0].state).isEqualTo(trigger[0].state)
        val logs = logsSince(mark)
        assertWithMessage("fallback warnings (re-registering)").that(fallbackWarnings(logs)).isEmpty()
        val skipped = lines(logs, Log.WARN, SKIP_LINE).filter { (it.msg ?: "").contains("not re-registered") }
        assertWithMessage("the fallback ran and did not re-register (one line)").that(skipped).hasSize(1)
        assertWithMessage("the closed gate named in that line").that(skipped[0].msg).contains(closedGate)
    }

    private fun assertNever(value: Int, registerFirst: Boolean, neverLine: String, call: () -> ScheduledJob?) {
        if (registerFirst) {
            scheduler.scheduleRegular()
            assertOnePeriodicEnqueued("after scheduleRegular() with 3600", 3_600_000L)
        }
        `when`(preferences.regularTimeoutSecs).thenReturn(value)
        val mark = logMark()

        val job = call()

        assertWithMessage("returned job (regularTimeoutSecs=$value)").that(job).isNull()
        assertWithMessage("non-terminal entries under REGULAR").that(nonTerminalRegularEntries()).isEmpty()
        assertWithMessage("non-terminal REGULAR-tagged items under any name")
            .that(workManager().getWorkInfosByTag(REGULAR).get().filter { isNonTerminal(it) }).isEmpty()
        assertWithMessage("\"Never\" lines starting \"$neverLine\"").that(lines(logsSince(mark), Log.DEBUG, neverLine))
            .hasSize(1)
    }

    private fun assertNeverSeedCancelled(call: () -> ScheduledJob?) {
        val request = PeriodicWorkRequest.Builder(BackupWorker::class.java, 900L, TimeUnit.SECONDS)
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30L, TimeUnit.SECONDS)
            .addTag(REGULAR)
            .build()
        workManager().enqueueUniquePeriodicWork(REGULAR, ExistingPeriodicWorkPolicy.UPDATE, request).result.get()
        assertOnePeriodicEnqueued("precondition: the \"Never\" seed (S2)", 900_000L)
        `when`(preferences.regularTimeoutSecs).thenReturn(-1)

        val job = call()

        assertWithMessage("returned job").that(job).isNull()
        assertWithMessage("non-terminal entries under REGULAR").that(nonTerminalRegularEntries()).isEmpty()
    }

    private fun assertOnePeriodicEnqueued(label: String, intervalMillis: Long): WorkInfo {
        val entries = regularEntries()
        assertWithMessage("$label: entries under REGULAR").that(entries).hasSize(1)
        val entry = entries[0]
        assertWithMessage("$label: the entry is periodic").that(entry.periodicityInfo).isNotNull()
        assertWithMessage("$label: state").that(entry.state).isEqualTo(WorkInfo.State.ENQUEUED)
        assertWithMessage("$label: repeatIntervalMillis").that(entry.periodicityInfo!!.repeatIntervalMillis)
            .isEqualTo(intervalMillis)
        return entry
    }

    private fun assertSameEntry(before: WorkInfo) {
        val entries = regularEntries()
        assertWithMessage("entries under REGULAR").that(entries).hasSize(1)
        assertWithMessage("id").that(entries[0].id).isEqualTo(before.id)
        assertWithMessage("state").that(entries[0].state).isEqualTo(before.state)
        assertWithMessage("generation").that(entries[0].generation).isEqualTo(before.generation)
    }

    // -----------------------------------------------------------------------
    // Seeds, reads and logs
    // -----------------------------------------------------------------------

    /**
     * (S1) today's boot request (WorkManagerScheduler.kt:273-281 before the fix), enqueued directly: a one-time
     * worker with the regular network constraint, EXPONENTIAL 30 s, a 60 s initial delay and tag REGULAR, under
     * REGULAR with REPLACE. ENQUEUED as enqueued; CANCELLED after cancelAll(), as App.rescheduleJobs() does;
     * SUCCEEDED by running it (P-3). The SUCCEEDED seed uses SucceedingSeedWorker in place of BackupWorker, a
     * coroutine worker that this harness cannot drive to SUCCEEDED; WorkManager's UPDATE checks only the type
     * (one-time or periodic) and the state of the entry, never its worker class.
     */
    private fun seedOneTimeIn(state: WorkInfo.State): UUID {
        val workerClass: Class<out ListenableWorker> =
            if (state == WorkInfo.State.SUCCEEDED) SucceedingSeedWorker::class.java else BackupWorker::class.java
        val request = OneTimeWorkRequest.Builder(workerClass)
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30L, TimeUnit.SECONDS)
            .setInitialDelay(60L, TimeUnit.SECONDS)
            .addTag(REGULAR)
            .build()
        workManager().enqueueUniqueWork(REGULAR, ExistingWorkPolicy.REPLACE, request).result.get()
        when (state) {
            WorkInfo.State.ENQUEUED -> Unit
            WorkInfo.State.CANCELLED -> scheduler.cancelAll()
            WorkInfo.State.SUCCEEDED -> {
                val driver = WorkManagerTestInitHelper.getTestDriver(context)
                assertWithMessage("precondition: the test driver").that(driver).isNotNull()
                driver!!.setInitialDelayMet(request.id)
                driver.setAllConstraintsMet(request.id)
                // Completion barrier: the seed's doWork() was handed to the single worker thread before this task.
                workerExecutor.submit(Runnable {}).get()
            }
            else -> throw IllegalArgumentException("not a seed state: $state")
        }
        val seeded = regularEntries()
        assertWithMessage("precondition: one seeded entry under REGULAR").that(seeded).hasSize(1)
        assertWithMessage("precondition: the seed is one-time").that(seeded[0].periodicityInfo).isNull()
        assertWithMessage("precondition: the seed's state").that(seeded[0].state).isEqualTo(state)
        return request.id
    }

    private fun workManager(): WorkManager = WorkManager.getInstance(context)

    private fun regularEntries(): List<WorkInfo> = workManager().getWorkInfosForUniqueWork(REGULAR).get()

    private fun contentTriggerEntries(): List<WorkInfo> =
        workManager().getWorkInfosForUniqueWork(WorkManagerScheduler.CONTENT_TRIGGER_UNIQUE_NAME).get()

    private fun isNonTerminal(info: WorkInfo): Boolean =
        info.state == WorkInfo.State.ENQUEUED || info.state == WorkInfo.State.RUNNING ||
            info.state == WorkInfo.State.BLOCKED

    private fun nonTerminalRegularEntries(): List<WorkInfo> = regularEntries().filter { isNonTerminal(it) }

    /** WorkManagerImpl.getWorkDatabase().workSpecDao().getWorkSpec(id), by reflection (BackupTriggerWorkerTest's form). */
    private fun workSpecOf(id: UUID): Any? {
        val database = Class.forName("androidx.work.impl.WorkManagerImpl").getMethod("getWorkDatabase").invoke(workManager())
        val dao = Class.forName("androidx.work.impl.WorkDatabase").getMethod("workSpecDao").invoke(database)
        return Class.forName("androidx.work.impl.model.WorkSpecDao").getMethod("getWorkSpec", String::class.java)
            .invoke(dao, id.toString())
    }

    private fun periodCount(id: UUID): Any? {
        val spec = workSpecOf(id)!!
        return spec.javaClass.getMethod("getPeriodCount").invoke(spec)
    }

    private fun lastEnqueueTime(id: UUID): Long {
        val spec = workSpecOf(id)!!
        return spec.javaClass.getField("lastEnqueueTime").getLong(spec)
    }

    private fun logMark(): Int = ShadowLog.getLogsForTag(TAG).size

    private fun logsSince(mark: Int): List<ShadowLog.LogItem> = ShadowLog.getLogsForTag(TAG).drop(mark)

    private fun lines(logs: List<ShadowLog.LogItem>, level: Int, prefix: String): List<ShadowLog.LogItem> =
        logs.filter { it.type == level && (it.msg ?: "").startsWith(prefix) }

    /** The fallback warning (Terms): at Log.w, containing "UPDATE failed" and "CANCEL_AND_REENQUEUE". */
    private fun fallbackWarnings(logs: List<ShadowLog.LogItem>): List<ShadowLog.LogItem> = logs.filter {
        it.type == Log.WARN && (it.msg ?: "").contains("UPDATE failed") && (it.msg ?: "").contains("CANCEL_AND_REENQUEUE")
    }

    private companion object {
        const val TAG = "SMSBackup+"
        /** The persisted unique name and tag (IC-2), written out so that a rename fails here. */
        const val REGULAR = "REGULAR"
        const val NEVER_REGULAR = "WorkManagerScheduler.scheduleRegular: skipped (regular schedule is Never"
        const val NEVER_BOOT = "WorkManagerScheduler.scheduleBootup: skipped (regular schedule is Never"
        const val BOOT_LINE = "WorkManagerScheduler.scheduleBootup: registered REGULAR"
        const val FAILED_LINE = "WorkManagerScheduler.scheduleRegular: re-registration of REGULAR failed"
        const val SKIP_LINE = "WorkManagerScheduler.scheduleRegular: UPDATE failed on REGULAR"
    }
}

/**
 * The worker of the seeds that run: the SUCCEEDED seed (AC-3 (c), P-3) and the periodic seed that has run once. TestableBackupWorkerFactory returns null for it, so WorkManager
 * builds it by reflection; doWork() runs on the harness's single worker thread and succeeds.
 */
class SucceedingSeedWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result = Result.success()
}
