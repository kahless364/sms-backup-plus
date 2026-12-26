package com.zegoggles.smssync.service

import android.content.Context
import android.provider.CallLog
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.mail.DataType
import com.zegoggles.smssync.mail.transport.MailException
import com.zegoggles.smssync.preferences.Preferences
import com.zegoggles.smssync.service.FailureTestBench.Companion.DAY
import com.zegoggles.smssync.service.FailureTestBench.Companion.GAVE_UP
import com.zegoggles.smssync.service.FailureTestBench.Companion.HOUR
import com.zegoggles.smssync.service.FailureTestBench.Companion.MINUTE
import com.zegoggles.smssync.service.FailureTestBench.Companion.PHONE
import com.zegoggles.smssync.service.FailureTestBench.Companion.TITLE
import com.zegoggles.smssync.service.exception.RequiresLoginException
import java.io.IOException
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * U-089 (AC-1 to AC-3): when the stretch of failed automatic backups begins and ends, what counts as a failure,
 * and when its one notification is posted. Every attempt is the real BackupWorker.doWork with its type and its
 * attempt number, and the time comes from the clock the test sets: no test waits.
 *
 * A failure is, unless a test says otherwise, an attempt whose one SMS the mail server refuses: it is retried at
 * attempt 1 and gives up at attempt 4. Only one test gives up at exactly 24 hours; the others take 25. Each
 * asserting line has a message of its own.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class BackupFailureCountTest {

    private lateinit var context: Context
    private lateinit var bench: FailureTestBench

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        context = RuntimeEnvironment.application
        bench = FailureTestBench(context)
    }

    // ---- AC-1: when ---------------------------------------------------------------------------------------------

    /** (a), guard: failures of less than a day stay quiet. */
    @Test
    fun underADay_nothingIsShown() {
        bench.fails(0)
        for (hours in 2..22 step 2) bench.givesUp(hours * HOUR)
        bench.givesUp(23 * HOUR + 59 * MINUTE)
        assertWithMessage("what is shown after failures of less than a day").that(bench.shown()).isEqualTo("none")
    }

    /** (b): the attempt that gives up exactly 24 hours after the first failure posts it. */
    @Test
    fun atExactlyADay_theNotificationIsShown() {
        bench.fails(0)
        bench.givesUp(DAY)
        assertWithMessage("what is shown when a backup gives up exactly a day after the first failure").that(bench.shown())
            .isEqualTo("$TITLE @T+24h")
    }

    /** (b), second case. */
    @Test
    fun afterMoreThanADay_theNotificationIsShown() {
        bench.fails(0)
        bench.givesUp(26 * HOUR)
        assertWithMessage("what is shown when a backup gives up 26 hours after the first failure").that(bench.shown())
            .isEqualTo("$TITLE @T+26h")
    }

    /** (c): no second post while the note is stored. A second post would carry the time of the later attempt. */
    @Test
    fun furtherFailures_doNotPostAgain() {
        bench.aDayOfFailures()
        bench.givesUp(27 * HOUR)
        bench.givesUp(50 * HOUR)
        assertWithMessage("what is shown after further failures on the following days").that(bench.shown())
            .isEqualTo("$TITLE @T+25h")
    }

    /** (c): also when the owner has swiped it away. */
    @Test
    fun afterASwipe_itDoesNotComeBack() {
        bench.aDayOfFailures()
        bench.swipeAway()
        bench.givesUp(50 * HOUR)
        assertWithMessage("what is shown after the owner swiped it away and a backup gave up again").that(bench.shown())
            .isEqualTo("none")
    }

    /** (d): a complete backup ends the stretch, and the next failure begins a new one. */
    @Test
    fun completeBackupInBetween_startsTheDayAnew() {
        bench.fails(0)
        bench.completes(20 * HOUR)
        bench.givesUp(25 * HOUR)
        assertWithMessage("what is shown at T+25h, after a complete backup at T+20h").that(bench.shown()).isEqualTo("none")
        assertWithMessage("the stretch at T+25h, after a complete backup at T+20h").that(bench.stretch())
            .isEqualTo("since=T+25h told=false")
    }

    /** (e): a new stretch gets a notification of its own. */
    @Test
    fun afterACompleteBackup_aSecondDayOfFailuresIsShownAgain() {
        bench.aDayOfFailures()
        bench.completes(30 * HOUR)
        bench.fails(31 * HOUR)
        bench.givesUp(57 * HOUR)
        assertWithMessage("what is shown after a second day of failures").that(bench.shown()).isEqualTo("$TITLE @T+57h")
    }

    /** (f): an attempt that stores the MMS and the call and is refused for the SMS does not end the stretch. */
    @Test
    fun partlySuccessfulAttempt_doesNotStartTheDayAnew() {
        bench.enable(DataType.MMS, DataType.CALLLOG)
        bench.fails(0)
        bench.mms.add(SmsFixture.D / 1000 + 120, null, null, type = SmsFixture.SENT)
        bench.calls.add(SmsFixture.D + 300_000, PHONE, null, type = CallLog.Calls.INCOMING_TYPE)
        val server = bench.refusing()
        bench.ended("retry", bench.attempt(BackupType.REGULAR, 20 * HOUR, 1, server))
        check(server.recording.appended.size == 2) { "fixture: the MMS and the call were not stored" }
        bench.givesUp(25 * HOUR)
        assertWithMessage("what is shown at T+25h, after a partly successful attempt at T+20h").that(bench.shown())
            .isEqualTo("$TITLE @T+25h")
    }

    /** (g), guard: the day is not counted from the last complete backup. */
    @Test
    fun firstFailureDaysAfterTheLastCompleteBackup_showsNothing() {
        bench.completes(-5 * DAY)
        bench.givesUp(0)
        assertWithMessage("what is shown at the first failure, five days after the last complete backup").that(bench.shown())
            .isEqualTo("none")
    }

    /** (h), guard: an attempt that will be retried posts nothing. */
    @Test
    fun retryAfterADay_showsNothing() {
        bench.fails(0)
        bench.fails(25 * HOUR)
        assertWithMessage("what is shown after an attempt that will be retried, 25 hours after the first failure").that(bench.shown())
            .isEqualTo("none")
        bench.completes(26 * HOUR)
    }

    /**
     * (i): the first failure is in the settings file when the attempt ends, by one commit() and no apply(); a
     * second worker, which has none of the first one's objects, posts from it. A process that ends is not simulated.
     */
    @Test
    fun firstFailureIsWrittenAtOnce_andASecondWorkerPostsFromIt() {
        val counting = CountingSharedPreferences(androidx.preference.PreferenceManager.getDefaultSharedPreferences(context))
        bench.ended(GAVE_UP, bench.attempt(BackupType.REGULAR, 0, 4, bench.refusing(), sharedPreferences = counting))
        assertWithMessage("writes of the first failure's time when the attempt has ended")
            .that("commits=${counting.commits.filter { "auto_backup_failing_since" in it }} applies=${counting.applies}")
            .isEqualTo("commits=[[auto_backup_failing_since]] applies=0")
        bench.givesUp(25 * HOUR)
        assertWithMessage("what is shown when a second worker gives up 25 hours later").that(bench.shown()).isEqualTo("$TITLE @T+25h")
    }

    /** (j): at a failure, a stored time that lies in the future becomes the current time, and nothing is posted. */
    @Test
    fun timeInTheFuture_becomesTheCurrentTime() {
        bench.fails(48 * HOUR)
        bench.givesUp(0)
        assertWithMessage("what is shown and stored when the clock was set back behind the first failure").that(bench.state())
            .isEqualTo("shown=none since=T+0h told=false")
    }

    /** (j): the note that the notification was posted stays, so the same stretch gets no second one. */
    @Test
    fun timeInTheFuture_keepsTheNoteOfThePostedNotification() {
        bench.aDayOfFailures()
        bench.givesUp(-10 * HOUR)
        bench.givesUp(16 * HOUR)
        assertWithMessage("what is shown and stored a day after the clock was set back in a stretch that had its notification")
            .that(bench.state()).isEqualTo("shown=$TITLE @T+25h since=T-10h told=true")
    }

    /** (k): INCOMING and REGULAR share one stretch. */
    @Test
    fun incomingAndRegular_shareOneStretch() {
        bench.fails(0, BackupType.INCOMING)
        bench.givesUp(25 * HOUR, BackupType.REGULAR)
        assertWithMessage("what is shown when REGULAR gives up 25 hours after INCOMING failed").that(bench.shown())
            .isEqualTo("$TITLE @T+25h")
    }

    /** (l): a run that fails after the switch-off is not counted; the count starts at the next failure. */
    @Test
    fun failureAfterTheSwitchOff_isNotCounted_andTheCountStartsAtTheNextFailure() {
        val switchedOffMeanwhile = bench.refusing().apply {
            recording.onOpenFolder = {
                bench.setAutoBackup(false)
                BackupFailureNotice(context, Preferences(context)).autoBackupSwitchedOff()   // what App does at the settings event
            }
        }
        bench.ended("retry", bench.attempt(BackupType.REGULAR, 0, 1, switchedOffMeanwhile))
        bench.setAutoBackup(true)
        bench.givesUp(7 * DAY)
        assertWithMessage("what is shown and stored at the first failure after auto backup was switched on again").that(bench.state())
            .isEqualTo("shown=none since=T+168h told=false")
    }

    // ---- AC-2 (a): every reason counts --------------------------------------------------------------------------

    /** An INCOMING backup, so that one test shows a failure of that type alone beginning a stretch. */
    @Test
    fun newRefusal_counts() {
        val end = bench.attempt(BackupType.INCOMING, 0, 0, bench.refusing()).run()
        assertWithMessage("end and stretch of an INCOMING attempt with a new refusal").that("$end ${bench.stretch()}")
            .isEqualTo("retry since=T+0h told=false")
    }

    /** A refusal that was known when the attempt began fails at once (story U-088, its working assumption WA-4). */
    @Test
    fun knownRefusal_counts() {
        bench.store.markRefused(DataType.SMS)
        val end = bench.attempt(BackupType.REGULAR, 0, 0, bench.refusing()).run()
        assertWithMessage("end and stretch of an attempt with a known refusal").that("$end ${bench.stretch()}")
            .isEqualTo("$GAVE_UP since=T+0h told=false")
    }

    @Test
    fun connectionError_counts() = assertCounts("a connection error", "retry") { throw MailException(IOException("Connection reset")) }

    @Test
    fun refusedLogin_counts() = assertCounts("a refused login", "failure(auth_failed)") { throw RequiresLoginException() }

    @Test
    fun missingPermission_counts() =
        assertCounts("a missing permission", "failure(missing_permission)") { throw SecurityException("no permission in this test") }

    /** The result that doWork's broad catch returns. */
    @Test
    fun unexpectedException_counts() = assertCounts("an unexpected exception", "failure(unchecked)") { throw IllegalStateException("unchecked") }

    // ---- AC-2 (b): what does not count ---------------------------------------------------------------------------

    /** A cancelled attempt ends by throwing and returns no result. The second SMS gives the loop a check to stop at. */
    @Test
    fun cancelledAttempt_isNotCounted() {
        bench.addSms()
        val transport = bench.accepting()
        val attempt = bench.attempt(BackupType.REGULAR, 0, 1, transport)
        transport.onUpload = { attempt.cancel() }
        assertWithMessage("end and stretch of an attempt that was cancelled").that("${attempt.run()} ${bench.stretch()}")
            .isEqualTo("cancelled since=none told=false")
    }

    /** A refused login keeps its result in a cancelled run (CNTR-MODERNIZATION-004, Error Handling): it is returned, and not counted. */
    @Test
    fun failureReturnedByACancelledAttempt_isNotCounted() {
        val transport = bench.accepting()
        val attempt = bench.attempt(BackupType.REGULAR, 0, 1, transport)
        transport.onUpload = {
            attempt.cancel()
            throw RequiresLoginException()
        }
        assertWithMessage("end and stretch of a cancelled attempt that still returned a failure").that("${attempt.run()} ${bench.stretch()}")
            .isEqualTo("failure(auth_failed) since=none told=false")
    }

    /** A run that is cancelled during its last upload meets no further check and returns its success: it ends no stretch. */
    @Test
    fun successReturnedByACancelledAttempt_endsNoStretch() {
        bench.aDayOfFailures()
        val transport = bench.accepting()
        val attempt = bench.attempt(BackupType.REGULAR, 30 * HOUR, 0, transport)
        transport.onUpload = { attempt.cancel() }
        bench.ended("success", attempt)
        assertWithMessage("what is shown and stored after a cancelled attempt that still returned a success").that(bench.state())
            .isEqualTo(NOTIFIED)
    }

    /** Auto backup is switched off in the settings while the run works; no settings event is handled. */
    @Test
    fun failureWhileAutoBackupIsOff_isNotCounted() {
        val offMeanwhile = bench.refusing().apply { recording.onOpenFolder = { bench.setAutoBackup(false) } }
        val end = bench.attempt(BackupType.REGULAR, 0, 1, offMeanwhile).run()
        assertWithMessage("end and stretch of an automatic attempt that failed while auto backup was off").that("$end ${bench.stretch()}")
            .isEqualTo("retry since=none told=false")
    }

    @Test
    fun manualFailure_isNotCounted() {
        val lost = bench.accepting().apply { onUpload = { throw MailException(IOException("Connection reset")) } }
        val end = bench.attempt(BackupType.MANUAL, 0, 4, lost).run()
        assertWithMessage("end and stretch of a MANUAL attempt that gave up on a connection error").that("$end ${bench.stretch()}")
            .isEqualTo("failure(backoff_cap_exceeded) since=none told=false")
    }

    @Test
    fun refusedManualBackup_isNotCounted() {
        val end = bench.attempt(BackupType.MANUAL, 0, 0, bench.refusing()).run()
        assertWithMessage("end and stretch of a refused MANUAL attempt").that("$end ${bench.stretch()}")
            .isEqualTo("$GAVE_UP since=none told=false")
    }

    /** A backup that another app started is not an automatic one (working assumption WA-4). */
    @Test
    fun broadcastFailure_isNotCounted() {
        val end = bench.attempt(BackupType.BROADCAST_INTENT, 0, 4, bench.refusing()).run()
        assertWithMessage("end and stretch of a BROADCAST_INTENT attempt that gave up").that("$end ${bench.stretch()}")
            .isEqualTo("$GAVE_UP since=none told=false")
    }

    @Test
    fun failedSkip_isNotCounted() {
        bench.harness.sms.beforeQuery = { throw SecurityException("no permission in this test") }
        val end = bench.attempt(BackupType.SKIP, 0, 0, bench.accepting()).run()
        assertWithMessage("end and stretch of a Skip that failed").that("$end ${bench.stretch()}")
            .isEqualTo("failure(missing_permission) since=none told=false")
    }

    // ---- AC-3: what ends a stretch -------------------------------------------------------------------------------

    @Test
    fun completeManualBackup_endsTheStretch_andRemovesTheNotification() = assertACompleteBackupEndsIt(BackupType.MANUAL)

    @Test
    fun completeRegularBackup_endsTheStretch_andRemovesTheNotification() = assertACompleteBackupEndsIt(BackupType.REGULAR)

    @Test
    fun completeIncomingBackup_endsTheStretch_andRemovesTheNotification() = assertACompleteBackupEndsIt(BackupType.INCOMING)

    @Test
    fun completeBroadcastBackup_endsTheStretch_andRemovesTheNotification() = assertACompleteBackupEndsIt(BackupType.BROADCAST_INTENT)

    /** (b): a Skip returns a success and backs nothing up. */
    @Test
    fun skip_doesNotEndTheStretch() {
        bench.aDayOfFailures()
        bench.ended("success", bench.attempt(BackupType.SKIP, 30 * HOUR, 0, bench.accepting()))
        assertWithMessage("what is shown and stored after a Skip").that(bench.state()).isEqualTo(NOTIFIED)
    }

    /** (b): so does an automatic run that ends because auto backup is off (here: off in the settings, no event handled). */
    @Test
    fun runThatEndsBecauseAutoBackupIsOff_doesNotEndTheStretch() {
        bench.aDayOfFailures()
        bench.setAutoBackup(false)
        val transport = bench.accepting()
        bench.ended("success", bench.attempt(BackupType.REGULAR, 30 * HOUR, 0, transport))
        check(transport.recording.calls.isEmpty()) { "fixture: the run did not end at once" }
        assertWithMessage("what is shown and stored after an automatic run that ended because auto backup is off").that(bench.state())
            .isEqualTo(NOTIFIED)
    }

    /** (d): Reset and the removal of the account (both call clearLastSyncData) forget the stretch and leave the notification. */
    @Test
    fun reset_forgetsTheStretch_andLeavesTheNotification() {
        bench.aDayOfFailures()
        bench.store.clearLastSyncData()
        assertWithMessage("what is shown and stored after clearLastSyncData()").that(bench.state())
            .isEqualTo("shown=$TITLE @T+25h since=none told=false")
    }

    // ---- Helpers --------------------------------------------------------------------------------------------------

    /** AC-2 (a): one REGULAR attempt at T whose upload ends with [failure]. */
    private fun assertCounts(reason: String, end: String, failure: () -> Unit) {
        val transport = bench.accepting().apply { onUpload = { failure() } }
        val ended = bench.attempt(BackupType.REGULAR, 0, 0, transport).run()
        assertWithMessage("end and stretch of an attempt with $reason").that("$ended ${bench.stretch()}")
            .isEqualTo("$end since=T+0h told=false")
    }

    private fun assertACompleteBackupEndsIt(type: BackupType) {
        bench.aDayOfFailures()
        bench.completes(30 * HOUR, type)
        assertWithMessage("what is shown and stored after a complete $type backup").that(bench.state())
            .isEqualTo("shown=none since=none told=false")
    }

    private companion object {
        /** A stretch that began at T and has had its notification at T+25h. */
        const val NOTIFIED = "shown=$TITLE @T+25h since=T+0h told=true"
    }
}
