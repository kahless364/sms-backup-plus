package com.zegoggles.smssync.service

import android.content.ContentValues
import android.content.Context
import androidx.preference.PreferenceManager
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.testing.TestListenableWorkerBuilder
import com.google.common.truth.Truth.assertWithMessage
import com.google.common.util.concurrent.SettableFuture
import com.zegoggles.smssync.auth.TokenRefresher
import com.zegoggles.smssync.contacts.ContactAccessor
import com.zegoggles.smssync.di.MailTransportFactory
import com.zegoggles.smssync.mail.transport.MailException
import com.zegoggles.smssync.mail.transport.XOAuth2FailedException
import com.zegoggles.smssync.preferences.AuthPreferences
import com.zegoggles.smssync.preferences.Preferences
import com.zegoggles.smssync.service.BackupType.BROADCAST_INTENT
import com.zegoggles.smssync.service.BackupType.INCOMING
import com.zegoggles.smssync.service.BackupType.MANUAL
import com.zegoggles.smssync.service.BackupType.REGULAR
import com.zegoggles.smssync.service.BackupType.SKIP
import com.zegoggles.smssync.service.SmsFixture.D
import com.zegoggles.smssync.service.SmsFixture.HOUR
import com.zegoggles.smssync.service.SmsFixture.INBOX
import com.zegoggles.smssync.service.TurnBackup.Companion.CREATE
import com.zegoggles.smssync.service.TurnBackup.Companion.FOREGROUND
import com.zegoggles.smssync.service.TurnBackup.Companion.WAITING
import java.util.concurrent.CopyOnWriteArrayList
import kotlinx.coroutines.CoroutineScope
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLog

/**
 * U-086 (CNTR-MODERNIZATION-004 v6, Rules 4b and 9): at most one backup reads, chooses and uploads at a
 * time. How two runs are brought together, and how a test knows that one of them waits, is described in
 * BackupTurnFixtures.kt. The screen's side of the wait is in WaitingBackupScreenTest.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class BackupsWaitTest {

    private lateinit var h: LateSmsHarness
    private lateinit var bench: TurnBench

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        h = LateSmsHarness(RuntimeEnvironment.application)
        setAutoBackup(true)
        ShadowLog.clear()
        bench = TurnBench(h)
    }

    /** Every test here ends with this check: no run has kept the turn. It fails only a test that had passed. */
    @get:Rule
    val everyRunGivesTheTurnBack: TestWatcher = object : TestWatcher() {
        override fun succeeded(description: Description) = bench.close()
        override fun failed(e: Throwable, description: Description) {
            if (::bench.isInitialized) runCatching { bench.close() }
        }
    }

    // ---- AC-1: one at a time -------------------------------------------------------------------------

    @Test
    fun regularBusy_incomingWaits() = secondWaitsForTheFirst(REGULAR, INCOMING)

    @Test
    fun incomingBusy_broadcastWaits() = secondWaitsForTheFirst(INCOMING, BROADCAST_INTENT)

    @Test
    fun regularBusy_manualWaits() = secondWaitsForTheFirst(REGULAR, MANUAL)

    private fun secondWaitsForTheFirst(first: BackupType, second: BackupType) {
        val id = sms(0)
        val (busy, gate) = bench.heldInItsUpload(first)
        val waiting = TurnBackup(h, second)
        bounded {
            arriveAndWait(waiting)
            val published = if (second == MANUAL) listOf("state $WAITING") else emptyList()
            assertWithMessage("states published while it waits").that(waiting.states()).isEqualTo(published)
            gate.open()
            assertWithMessage("end of the busy backup").that(busy.finish()).isEqualTo("success")
            assertWithMessage("end of the waiting backup").that(waiting.awaitEnd()).isEqualTo("success")
        }
        assertWithMessage("uploads of both").that(busy.uploads + waiting.uploads).containsExactly(id)
        assertWithMessage("transports the second one created at its turn").that(waiting.transportsCreated).isEqualTo(1)
        assertWithMessage("items the second one reports").that(backedUp(waiting)).isEqualTo(0)
    }

    // ---- AC-2: what the waiting run finds --------------------------------------------------------------

    /** Guard. The new SMS arrives after the busy backup has chosen and before the second one starts. */
    @Test
    fun smsBeforeTheWait_uploadedByTheSecondBackup() {
        sms(0)
        val (busy, gate) = bench.heldInItsUpload(REGULAR)
        val new = sms(1)
        val second = TurnBackup(h, INCOMING)
        bounded {
            arrive(second)
            gate.open()
            assertWithMessage("end of the busy backup").that(busy.finish()).isEqualTo("success")
            assertWithMessage("end of the second backup").that(second.awaitEnd()).isEqualTo("success")
        }
        assertWithMessage("uploads of the second backup").that(second.uploads).contains(new)
    }

    /** The new SMS arrives while the second backup waits. */
    @Test
    fun smsDuringTheWait_uploadedByTheWaitingBackup() {
        val old = sms(0)
        val (busy, gate) = bench.heldInItsUpload(REGULAR)
        val waiting = TurnBackup(h, INCOMING)
        var new = 0L
        bounded {
            arriveAndWait(waiting)
            new = sms(1)
            gate.open()
            assertWithMessage("end of the busy backup").that(busy.finish()).isEqualTo("success")
            assertWithMessage("end of the waiting backup").that(waiting.awaitEnd()).isEqualTo("success")
        }
        assertWithMessage("uploads of the busy backup").that(busy.uploads).containsExactly(old)
        assertWithMessage("uploads of the waiting backup").that(waiting.uploads).containsExactly(new)
    }

    /**
     * Case T1 of U-084's plan: limit 1, a and b dated D + 4 h, c dated D + 12 h, and a second backup that
     * begins before the first has stored a. The first stores a at the start of the second one's window query,
     * or, when the second one waits, as soon as the test opens the gate. Without the lock the second one
     * passes over b, uploads c and so puts b out of the reach of every later backup.
     */
    @Test
    fun limitOne_secondBeginsBeforeTheFirstHasStored_nothingPassedOver() {
        h.sms.add(D, PHONE, "watermark row")
        assertWithMessage("end of the first backup of all").that(runAlone(TurnBackup(h, REGULAR))).isEqualTo("success")
        h.setMaxItemsPerSync(1)
        val waiting = listOf(4, 4, 12).mapIndexed { n, hours -> h.sms.add(D + hours * HOUR, PHONE, "waiting $n") }
        val (first, gate) = bench.heldInItsUpload(REGULAR)
        val second = TurnBackup(h, INCOMING)
        h.sms.beforeQuery = {
            if (it.startsWith("date > ? AND date <= ?")) {
                h.sms.beforeQuery = null
                gate.open()
                first.finish()
            }
        }
        bounded {
            arrive(second)
            gate.open()
            assertWithMessage("end of the first backup").that(first.finish()).isEqualTo("success")
            assertWithMessage("end of the second backup").that(second.awaitEnd()).isEqualTo("success")
        }
        val third = TurnBackup(h, REGULAR)
        assertWithMessage("end of the third backup").that(runAlone(third)).isEqualTo("success")
        assertWithMessage("uploads of three backups").that(first.uploads + second.uploads + third.uploads)
            .containsExactlyElementsIn(waiting).inOrder()
    }

    // ---- AC-3: order of arrival -----------------------------------------------------------------------

    @Test
    fun waitingBackups_workInOrderOfArrival() {
        sms(0)
        val (busy, gate) = bench.heldInItsUpload(BROADCAST_INTENT)
        val diary = CopyOnWriteArrayList<String>()
        val waiting = listOf(INCOMING, REGULAR, MANUAL).map { type -> diaryOf(TurnBackup(h, type, engine = begins(type, diary)), diary) }
        bounded {
            waiting.forEach { arriveAndWait(it) }
            gate.open()
            assertWithMessage("end of the busy backup").that(busy.finish()).isEqualTo("success")
            waiting.forEach { assertWithMessage("end of the ${it.type} backup").that(it.awaitEnd()).isEqualTo("success") }
        }
        assertWithMessage("order of work").that(diary).containsExactly("INCOMING begins", "INCOMING ends",
            "REGULAR begins", "REGULAR ends", "MANUAL begins", "MANUAL ends").inOrder()
    }

    /** WorkManager has not yet stored the waiting state of a manual backup when the next backup arrives. */
    @Test
    fun manualWhoseWaitIsNotStoredYet_keepsItsPlace() {
        sms(0)
        val (busy, gate) = bench.heldInItsUpload(REGULAR)
        val diary = CopyOnWriteArrayList<String>()
        val neverStored = SettableFuture.create<Void>()
        val manual = diaryOf(TurnBackup(h, MANUAL, engine = begins(MANUAL, diary),
            publication = { state -> neverStored.takeIf { state == WAITING } }), diary)
        val incoming = diaryOf(TurnBackup(h, INCOMING, engine = begins(INCOMING, diary)), diary)
        bounded {
            arriveAndWait(manual)
            arriveAndWait(incoming)
            gate.open()
            assertWithMessage("end of the busy backup").that(busy.finish()).isEqualTo("success")
            assertWithMessage("end of the MANUAL backup").that(manual.awaitEnd()).isEqualTo("success")
            assertWithMessage("end of the INCOMING backup").that(incoming.awaitEnd()).isEqualTo("success")
        }
        assertWithMessage("order of work").that(diary)
            .containsExactly("MANUAL begins", "MANUAL ends", "INCOMING begins", "INCOMING ends").inOrder()
    }

    // ---- AC-4: the turn is always given back (guards) --------------------------------------------------

    @Test
    fun turnIsGivenBack_afterSuccess_nothing_retry_failure() = bounded {
        sms(0)
        assertRunsNow("a first backup", TurnBackup(h, REGULAR), "success")
        assertRunsNow("a backup after a successful one", TurnBackup(h, INCOMING), "success")
        sms(1)
        val refused = TurnBackup(h, BROADCAST_INTENT).apply { transport.onCheckSettings = { throw MailException("u086 login") } }
        assertRunsNow("a backup after one with nothing to back up", refused, "retry")
        val broken = TurnBackup(h, REGULAR).apply { transport.beforeAppend = { throw IllegalStateException("u086 upload") } }
        assertRunsNow("a backup after one that asked for a retry", broken, "failure(u086 upload)")
        assertRunsNow("a backup after an unexpected exception", TurnBackup(h, INCOMING), "success")
    }

    @Test
    fun turnIsGivenBack_afterACancelDuringAnUpload() = bounded {
        val ids = listOf(sms(0), sms(1))
        val cancelled = TurnBackup(h, REGULAR)
        cancelled.transport.beforeAppend = { cancelled.run.job.cancel() }
        runToEnd(cancelled.run, cancelled.worker)
        assertWithMessage("end of the cancelled backup").that(cancelled.run.end).isEqualTo("cancelled")
        val next = TurnBackup(h, INCOMING)
        assertRunsNow("a backup after a cancelled one", next, "success")
        assertWithMessage("uploads of both").that(cancelled.uploads + next.uploads).isEqualTo(ids)
    }

    /** Status 400, a token refresh, a second fetch and upload in the same run: it does not wait for itself. */
    @Test
    fun refusedLogin_theRunDoesNotWaitForItself_andGivesTheTurnBack() = bounded {
        val id = sms(0)
        var logins = 0
        val refused = TurnBackup(h, REGULAR, engine = ::withAnEasyTokenRefresh)
        refused.transport.onCheckSettings = { if (++logins == 1) throw XOAuth2FailedException(400, null) }
        assertRunsNow("a backup with a refused login", refused, "success")
        assertWithMessage("logins").that(logins).isEqualTo(2)
        assertWithMessage("uploads after the second login").that(refused.uploads).containsExactly(id)
        assertRunsNow("a backup after a refused login", TurnBackup(h, INCOMING), "success")
    }

    /**
     * The second fetch and upload after a refused login stand inside the turn. The run is held in the only
     * upload it gets to, the one after the second login; a backup that arrives then has to wait.
     */
    @Test
    fun refusedLogin_theSecondAttemptIsInsideTheTurn() {
        val id = sms(0)
        val gate = bench.gate()
        var logins = 0
        val refused = TurnBackup(h, REGULAR, engine = ::withAnEasyTokenRefresh)
        refused.transport.onCheckSettings = { if (++logins == 1) throw XOAuth2FailedException(400, null) }
        refused.transport.beforeAppend = { gate.pass() }
        bench.beside(refused)
        gate.awaitReached()
        val second = TurnBackup(h, INCOMING)
        bounded {
            arriveAndWait(second)
            gate.open()
            assertWithMessage("end of the backup with a refused login").that(refused.finish()).isEqualTo("success")
            assertWithMessage("end of the second backup").that(second.awaitEnd()).isEqualTo("success")
        }
        assertWithMessage("logins").that(logins).isEqualTo(2)
        assertWithMessage("uploads of both").that(refused.uploads + second.uploads).containsExactly(id)
    }

    // ---- AC-5: cancel ---------------------------------------------------------------------------------

    @Test
    fun waitingBackup_cancelled_endsAtOnce_theNextOneIsServed() {
        sms(0)
        val (busy, gate) = bench.heldInItsUpload(REGULAR)
        val cancelled = TurnBackup(h, INCOMING)
        val next = TurnBackup(h, BROADCAST_INTENT)
        bounded {
            arriveAndWait(cancelled)
            arriveAndWait(next)
            val queries = h.sms.queries.size
            cancelled.run.job.cancel()
            assertEndedCancelledHavingDoneNothing(cancelled)
            assertWithMessage("provider queries after the cancel").that(h.sms.queries.size - queries).isEqualTo(0)
            assertWithMessage("the next backup while the busy one is held").that(next.situation()).isEqualTo("waits")
            gate.open()
            assertWithMessage("end of the busy backup").that(busy.finish()).isEqualTo("success")
            assertWithMessage("end of the next backup").that(next.awaitEnd()).isEqualTo("success")
        }
    }

    /** The busy backup has given the turn to the first in the line, which is cancelled before it goes on. */
    @Test
    fun waitingBackup_cancelledAsItsTurnComes_theNextOneIsServed() {
        sms(0)
        val (busy, gate) = bench.heldInItsUpload(REGULAR)
        val cancelled = TurnBackup(h, INCOMING)
        val next = TurnBackup(h, BROADCAST_INTENT)
        bounded {
            arriveAndWait(cancelled)
            arriveAndWait(next)
            gate.open()
            assertWithMessage("end of the busy backup").that(busy.finish()).isEqualTo("success")
            // This coroutine has not suspended since, so the run that was served has not gone on yet.
            cancelled.run.job.cancel()
            assertEndedCancelledHavingDoneNothing(cancelled)
            assertWithMessage("end of the next backup").that(next.awaitEnd()).isEqualTo("success")
        }
    }

    /** A replacement (or the next start) of a run that is cancelled while a call of it blocks. */
    @Test
    fun cancelledInsideAnUpload_theReplacementWaitsUntilItHasReturned() {
        val (inFlight, other) = listOf(sms(0), sms(1))
        val (cancelled, gate) = bench.heldInItsUpload(INCOMING)
        val replacement = TurnBackup(h, INCOMING)
        bounded {
            cancelled.run.job.cancel()
            arriveAndWait(replacement)
            gate.open()
            assertWithMessage("end of the cancelled backup").that(cancelled.finish()).isEqualTo("cancelled")
            assertWithMessage("end of the replacement").that(replacement.awaitEnd()).isEqualTo("success")
        }
        assertWithMessage("uploads of the cancelled backup").that(cancelled.uploads).containsExactly(inFlight)
        assertWithMessage("uploads of the replacement").that(replacement.uploads).containsExactly(other)
    }

    // ---- AC-6: auto backup switched off during the wait -------------------------------------------------

    @Test
    fun switchedOffDuringTheWait_incomingEndsAtItsTurn() = automaticEndsAtItsTurn(INCOMING)

    @Test
    fun switchedOffDuringTheWait_regularEndsAtItsTurn() = automaticEndsAtItsTurn(REGULAR)

    private fun automaticEndsAtItsTurn(type: BackupType) {
        val old = sms(0)
        val (busy, gate) = bench.heldInItsUpload(BROADCAST_INTENT)
        val waiting = TurnBackup(h, type)
        var new = 0L
        bounded {
            arriveAndWait(waiting)
            setAutoBackup(false)
            new = sms(1)
            gate.open()
            assertWithMessage("end of the busy backup").that(busy.finish()).isEqualTo("success")
            val before = storedProgress()
            val queries = h.sms.queries.size
            assertWithMessage("end of the waiting backup").that(waiting.awaitEnd()).isEqualTo("success")
            assertWithMessage("provider queries at its turn").that(h.sms.queries.size - queries).isEqualTo(0)
            assertWithMessage("watermark, record, marker").that(storedProgress()).isEqualTo(before)
        }
        assertWithMessage("transports it created").that(waiting.transportsCreated).isEqualTo(0)
        assertWithMessage("lines that say why it ended").that(skippedLines()).hasSize(1)
        assertWithMessage("uploads of the busy backup").that(busy.uploads).containsExactly(old)
        // It ended early while it had the turn, and has given it back: the next backup is served.
        val next = TurnBackup(h, MANUAL)
        bounded { assertRunsNow("a backup after one that ended at its turn", next, "success") }
        assertWithMessage("uploads of the next backup").that(next.uploads).containsExactly(new)
    }

    /** Rule 4b asks for the setting when the turn comes, not for what it was in between. */
    @Test
    fun switchedOffAndOnAgainDuringTheWait_theRunWorks() {
        sms(0)
        val (busy, gate) = bench.heldInItsUpload(BROADCAST_INTENT)
        val waiting = TurnBackup(h, INCOMING)
        var new = 0L
        bounded {
            arriveAndWait(waiting)
            setAutoBackup(false)
            new = sms(1)
            setAutoBackup(true)
            gate.open()
            assertWithMessage("end of the busy backup").that(busy.finish()).isEqualTo("success")
            assertWithMessage("end of the waiting backup").that(waiting.awaitEnd()).isEqualTo("success")
        }
        assertWithMessage("uploads with auto backup on again").that(waiting.uploads).containsExactly(new)
        assertWithMessage("lines that say why it ended").that(skippedLines()).isEmpty()
    }

    @Test
    fun switchedOffDuringTheWait_broadcastAndManualBackUp() {
        sms(0)
        val (busy, gate) = bench.heldInItsUpload(REGULAR)
        val broadcast = TurnBackup(h, BROADCAST_INTENT)
        val manual = TurnBackup(h, MANUAL)
        val new = listOf(sms(1), sms(2))
        bounded {
            arriveAndWait(broadcast)
            arriveAndWait(manual)
            h.setMaxItemsPerSync(1) // read at the turn, like everything else
            setAutoBackup(false)
            gate.open()
            assertWithMessage("end of the busy backup").that(busy.finish()).isEqualTo("success")
            assertWithMessage("end of the BROADCAST_INTENT backup").that(broadcast.awaitEnd()).isEqualTo("success")
            assertWithMessage("end of the MANUAL backup").that(manual.awaitEnd()).isEqualTo("success")
        }
        assertWithMessage("uploads, one by each").that(listOf(broadcast.uploads, manual.uploads)).isEqualTo(new.map { listOf(it) })
        assertWithMessage("lines that say why it ended").that(skippedLines()).isEmpty()
    }

    /** Guard (Rule 4b): an automatic run that starts while auto backup is off does not even wait. */
    @Test
    fun autoBackupOff_startBesideABusyBackup_endsWithoutWaiting() {
        sms(0)
        val (busy, gate) = bench.heldInItsUpload(BROADCAST_INTENT)
        setAutoBackup(false)
        bounded {
            for (type in listOf(INCOMING, REGULAR)) {
                val started = TurnBackup(h, type)
                arrive(started)
                assertWithMessage("a $type backup that starts with auto backup off").that(started.situation()).isEqualTo("has ended: success")
                assertWithMessage("transports it created").that(started.transportsCreated).isEqualTo(0)
            }
            assertWithMessage("lines that say why they ended").that(skippedLines()).hasSize(2)
            gate.open()
            assertWithMessage("end of the busy backup").that(busy.finish()).isEqualTo("success")
        }
    }

    // ---- Handed over by story U-083 (its QA, Q-1): the start rule looks at auto backup only (guards) -------

    @Test
    fun autoBackupOn_incomingScheduleNever_backsUp() = backsUpWithItsScheduleAtNever(INCOMING, "auto_backup_incoming_schedule")

    @Test
    fun autoBackupOn_regularScheduleNever_backsUp() = backsUpWithItsScheduleAtNever(REGULAR, "auto_backup_schedule")

    private fun backsUpWithItsScheduleAtNever(type: BackupType, key: String) {
        PreferenceManager.getDefaultSharedPreferences(h.context).edit().putString(key, "-1").commit()
        val schedule = if (type == INCOMING) h.preferences.incomingTimeoutSecs else h.preferences.regularTimeoutSecs
        assertWithMessage("fixture: the stored schedule").that(schedule).isEqualTo(-1)
        val id = sms(0)
        val backup = TurnBackup(h, type)
        assertWithMessage("end of the backup").that(runAlone(backup)).isEqualTo("success")
        assertWithMessage("uploads with the schedule at Never").that(backup.uploads).containsExactly(id)
    }

    // ---- AC-7: waiting is not a failed attempt ----------------------------------------------------------

    /** Two runs at attempts 4 and 10 wait. The first then fails at its login and gives up; the second backs up. */
    @Test
    fun waitAtAttemptsFourAndTen_eachRunReturnsItsOwnResult() {
        sms(0)
        val (busy, gate) = bench.heldInItsUpload(REGULAR)
        val new = sms(1)
        val failing = TurnBackup(h, BROADCAST_INTENT, attempt = 4).apply { transport.onCheckSettings = { throw MailException("u086 login") } }
        val working = TurnBackup(h, INCOMING, attempt = 10)
        bounded {
            arriveAndWait(failing)
            arriveAndWait(working)
            gate.open()
            assertWithMessage("end of the busy backup").that(busy.finish()).isEqualTo("success")
            assertWithMessage("end of the backup whose login fails").that(failing.awaitEnd()).isEqualTo("failure(backoff_cap_exceeded)")
            assertWithMessage("end of the backup that works").that(working.awaitEnd()).isEqualTo("success")
        }
        assertWithMessage("uploads at attempt 10").that(working.uploads).containsExactly(new)
    }

    // ---- AC-8 (a), (b), (d): what a manual backup asks for and publishes ----------------------------------

    @Test
    fun manualThatWaits_foregroundOnce_waitPublished_replacedBeforeTheLogin() {
        sms(0)
        val (busy, gate) = bench.heldInItsUpload(REGULAR)
        sms(1)
        val events = CopyOnWriteArrayList<String>()
        val manual = TurnBackup(h, MANUAL, events = events).apply { transport.onCheckSettings = { events.add("login") } }
        bounded {
            arriveAndWait(manual)
            assertWithMessage("what it did before its turn").that(manual.events).containsExactly(FOREGROUND, "state $WAITING").inOrder()
            gate.open()
            assertWithMessage("end of the busy backup").that(busy.finish()).isEqualTo("success")
            assertWithMessage("end of the manual backup").that(manual.awaitEnd()).isEqualTo("success")
        }
        assertWithMessage("what it did in all").that(manual.events).containsExactly(FOREGROUND, "state $WAITING", "state CALC",
            CREATE, "state LOGIN", "login", "state CALC", "state BACKUP").inOrder()
    }

    /** Guard: a run that finds nothing busy behaves as before. */
    @Test
    fun manualThatDoesNotWait_neverPublishesTheWait() {
        sms(0)
        val manual = TurnBackup(h, MANUAL)
        assertWithMessage("end of the manual backup").that(runAlone(manual)).isEqualTo("success")
        assertWithMessage("what it did").that(manual.events)
            .containsExactly(FOREGROUND, CREATE, "state LOGIN", "state CALC", "state BACKUP").inOrder()
    }

    /** WorkManager keeps the progress of a stopped run, so a later start has to replace an old waiting state. */
    @Test
    fun manualStartedAgain_replacesAnOldWaitingState() {
        sms(0)
        val manual = TurnBackup(h, MANUAL, attempt = 1)
        assertWithMessage("end of the manual backup").that(runAlone(manual)).isEqualTo("success")
        assertWithMessage("states of a second start").that(manual.states())
            .containsExactly("state CALC", "state LOGIN", "state CALC", "state BACKUP").inOrder()
    }

    // ---- AC-9: a restore and a Skip are outside (guards) ---------------------------------------------------

    @Test
    fun restoreBesideABusyBackup_ends() {
        sms(0)
        val (busy, gate) = bench.heldInItsUpload(REGULAR)
        val restore = restore(RecordingTransport())
        bounded {
            arrive(restore)
            assertWithMessage("end of the restore while the backup is held").that(restore.awaitEnd()).isEqualTo("success")
            assertWithMessage("SMS on the phone after the restore").that(h.sms.rows).hasSize(2)
            gate.open()
            assertWithMessage("end of the busy backup").that(busy.finish()).isEqualTo("success")
        }
    }

    @Test
    fun backupBesideAHeldRestore_ends() {
        val id = sms(0)
        val gate = bench.gate()
        val restore = restore(RecordingTransport().apply { onOpenFolder = { gate.pass() } })
        bench.beside(restore)
        gate.awaitReached()
        val backup = TurnBackup(h, INCOMING)
        bounded {
            arrive(backup)
            assertWithMessage("end of the backup while the restore is held").that(backup.awaitEnd()).isEqualTo("success")
        }
        assertWithMessage("uploads of the backup").that(backup.uploads).containsExactly(id)
        gate.open()
        assertWithMessage("end of the restore").that(restore.finish()).isEqualTo("success")
    }

    @Test
    fun skipBesideABusyBackup_ends() {
        sms(0)
        val (busy, gate) = bench.heldInItsUpload(REGULAR)
        val skip = TurnBackup(h, SKIP)
        bounded {
            arrive(skip)
            assertWithMessage("end of the Skip while the backup is held").that(skip.awaitEnd()).isEqualTo("success")
            assertWithMessage("watermark after the Skip").that(h.watermark()).isEqualTo(D)
            assertWithMessage("record after the Skip").that(h.dataTypePreferences.smsBackupRecord).hasSize(1)
            assertWithMessage("transport calls of the Skip").that(skip.transport.calls).isEmpty()
            gate.open()
            assertWithMessage("end of the busy backup").that(busy.finish()).isEqualTo("success")
        }
    }

    @Test
    fun backupBesideAHeldSkip_ends() {
        val id = sms(0)
        val gate = bench.gate()
        h.sms.beforeQuery = {
            h.sms.beforeQuery = null
            gate.pass()
        }
        val skip = TurnBackup(h, SKIP)
        bench.beside(skip)
        gate.awaitReached()
        val backup = TurnBackup(h, INCOMING)
        bounded {
            arrive(backup)
            assertWithMessage("end of the backup while the Skip is held").that(backup.awaitEnd()).isEqualTo("success")
        }
        assertWithMessage("uploads of the backup").that(backup.uploads).containsExactly(id)
        gate.open()
        assertWithMessage("end of the Skip").that(skip.finish()).isEqualTo("success")
    }

    // ---- Helpers -----------------------------------------------------------------------------------------

    /** Starts [backup]; it must be waiting when this returns, having read nothing and connected to nothing. */
    private fun CoroutineScope.arriveAndWait(backup: TurnBackup) {
        val queries = h.sms.queries.size
        arrive(backup)
        assertWithMessage("a ${backup.type} backup beside a busy one").that(backup.situation()).isEqualTo("waits")
        assertWithMessage("provider queries before its turn").that(h.sms.queries.size - queries).isEqualTo(0)
        assertWithMessage("transports created before its turn").that(backup.transportsCreated).isEqualTo(0)
        assertWithMessage("transport calls before its turn").that(backup.transport.calls).isEmpty()
    }

    private suspend fun CoroutineScope.assertRunsNow(label: String, backup: TurnBackup, end: String) {
        arrive(backup)
        assertWithMessage("end of $label").that(backup.awaitEnd()).isEqualTo(end)
    }

    /** Called while another backup still waits or works: this one is over, as a cancellation (story U-074). */
    private suspend fun assertEndedCancelledHavingDoneNothing(backup: TurnBackup) {
        assertWithMessage("end of the cancelled backup").that(backup.awaitEnd()).isEqualTo("cancelled")
        assertWithMessage("its Result").that(backup.run.result).isNull()
        assertWithMessage("transports it created").that(backup.transportsCreated).isEqualTo(0)
        assertWithMessage("\"run cancelled\" lines").that(appLines("BackupWorker: run cancelled")).hasSize(1)
        assertWithMessage("\"unrecoverable error\" lines").that(appLines("BackupWorker: unrecoverable error")).isEmpty()
    }

    private fun runAlone(backup: TurnBackup): String {
        var end = ""
        bounded {
            arrive(backup)
            end = backup.awaitEnd()
            backup.run.job.cancel() // only a run that still waits is left here; the caller's assertion then speaks
        }
        return end
    }

    /** The token refresh after a refused login succeeds and does nothing. */
    private fun withAnEasyTokenRefresh(real: WorkerEngineFactory): WorkerEngineFactory = Mockito.spy(real).also {
        Mockito.doReturn(Mockito.mock(TokenRefresher::class.java)).`when`(it).createTokenRefresher()
    }

    /** "<type> begins" when the run makes its collaborators, which is after its turn has come. */
    private fun begins(type: BackupType, diary: MutableList<String>): (WorkerEngineFactory) -> WorkerEngineFactory = { real ->
        Mockito.spy(real).also {
            Mockito.doAnswer { call ->
                diary.add("$type begins")
                call.callRealMethod()
            }.`when`(it).createPersonLookup()
        }
    }

    private fun diaryOf(backup: TurnBackup, diary: MutableList<String>) = backup.also { it.diary = diary }

    private fun restore(transport: RecordingTransport): TurnRun {
        transport.restoreItems = listOf(ContentValues().apply {
            put("date", D + HOUR); put("address", "+15550300001"); put("body", "restored"); put("type", INBOX); put("read", 1)
        })
        val factory = object : WorkerFactory() {
            override fun createWorker(appContext: Context, workerClassName: String,
                                      workerParameters: WorkerParameters): ListenableWorker? {
                if (workerClassName != RestoreWorker::class.java.name) return null
                val prefs = Preferences(appContext)
                val authPrefs = AuthPreferences(appContext)
                return RestoreWorker(appContext, workerParameters, prefs, authPrefs, MailTransportFactory { transport },
                    InMemoryCheckpointStore(), RestoreInsertInterceptor.NoOp, ContactAccessor(),
                    WorkerEngineFactory(appContext, prefs, authPrefs))
            }
        }
        return TurnRun("RESTORE") {
            TestListenableWorkerBuilder<RestoreWorker>(h.context).setWorkerFactory(factory).setRunAttemptCount(0).build()
        }
    }

    private fun TurnBackup.states() = events.filter { it.startsWith("state ") }

    private fun backedUp(backup: TurnBackup) =
        (backup.run.result as ListenableWorker.Result.Success).outputData.getInt(BackupWorker.PROGRESS_KEY_BACKED_UP, -1)

    /** The SMS number [n], dated D + n minutes. */
    private fun sms(n: Int): Long = h.sms.add(D + n * 60_000L, PHONE, "u086 row $n")

    private fun storedProgress(): List<Any> =
        listOf(h.watermark(), h.dataTypePreferences.smsBackupRecord, h.dataTypePreferences.hasSmsBackupRecordMarker())

    private fun skippedLines() =
        ShadowLog.getLogsForTag(BackupWorker.TAG).filter { it.msg?.startsWith("BackupWorker: skipped, auto backup is off") == true }

    private fun setAutoBackup(on: Boolean) {
        PreferenceManager.getDefaultSharedPreferences(h.context).edit().putBoolean("enable_auto_sync", on).commit()
    }

    private companion object {
        const val PHONE = "+15550860001"
    }
}
