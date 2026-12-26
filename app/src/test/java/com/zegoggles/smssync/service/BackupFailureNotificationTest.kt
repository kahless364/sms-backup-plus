package com.zegoggles.smssync.service

import android.content.Context
import androidx.preference.PreferenceManager
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.mail.DataType
import com.zegoggles.smssync.service.FailureTestBench.Companion.BODY
import com.zegoggles.smssync.service.FailureTestBench.Companion.GAVE_UP
import com.zegoggles.smssync.service.FailureTestBench.Companion.HOUR
import com.zegoggles.smssync.service.FailureTestBench.Companion.NOTICE_FAILED
import com.zegoggles.smssync.service.FailureTestBench.Companion.NOT_ALLOWED
import com.zegoggles.smssync.service.FailureTestBench.Companion.PHONE
import com.zegoggles.smssync.service.FailureTestBench.Companion.POST_REFUSED
import com.zegoggles.smssync.service.FailureTestBench.Companion.REFUSAL
import com.zegoggles.smssync.service.FailureTestBench.Companion.TITLE
import com.zegoggles.smssync.service.FailureTestBench.Companion.WHAT_TO_DO
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * U-089 (AC-4 to AC-6): what the notification says, the time it gives for each kind, its form, and what happens
 * while the app may not post. The notification is read from Robolectric's notification manager; the attempts are
 * those of [FailureTestBench], which also gives a time in the text by its name ("<T+25h>") when it is written in
 * the phone's format. The tests run at API 29, where no permission to post exists; one runs at API 35.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class BackupFailureNotificationTest {

    private lateinit var context: Context
    private lateinit var bench: FailureTestBench

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        context = RuntimeEnvironment.application
        bench = FailureTestBench(context)
    }

    // ---- AC-4 (a): the text -------------------------------------------------------------------------------------

    /** The SMS was last gone through two hours before the failures began; the attempt that gives up goes through the other two kinds. */
    @Test
    fun text_namesEachKindThatIsSwitchedOn_withItsTime() {
        bench.enable(DataType.MMS, DataType.CALLLOG)
        bench.completes(-2 * HOUR)
        bench.fails(0)
        bench.givesUp(25 * HOUR)
        assertWithMessage("title and text after a day of failures, with three kinds switched on").that(bench.texts())
            .isEqualTo("$TITLE | Last complete backup: SMS <T-2h>, MMS <T+25h>, Call log <T+25h>. $WHAT_TO_DO")
    }

    @Test
    fun text_saysNotKnown_forAKindWithoutATime() {
        bench.fails(0)
        bench.givesUp(25 * HOUR)
        assertWithMessage("title and text after a day of failures on a phone that never had a complete backup").that(bench.texts())
            .isEqualTo("$TITLE | Last complete backup: SMS not known. $WHAT_TO_DO")
    }

    /** The MMS have a time, and are switched off when the notification is written. */
    @Test
    fun text_leavesOutAKindThatIsSwitchedOff() {
        bench.enable(DataType.MMS)
        bench.completes(-2 * HOUR)
        bench.disable(DataType.MMS)
        bench.fails(0)
        bench.givesUp(25 * HOUR)
        assertWithMessage("title and text after a day of failures, the MMS switched off after their last backup").that(bench.texts())
            .isEqualTo("$TITLE | Last complete backup: SMS <T-2h>. $WHAT_TO_DO")
    }

    /** With no kind switched on every automatic backup fails before it has a mail connection. */
    @Test
    fun text_withNoKindSwitchedOn_saysOnlyWhatToDo() {
        bench.disable(DataType.SMS)
        bench.ended("retry", bench.attempt(BackupType.REGULAR, 0, 1, bench.accepting()))
        bench.ended("failure(backoff_cap_exceeded)", bench.attempt(BackupType.REGULAR, 25 * HOUR, 4, bench.accepting()))
        assertWithMessage("title and text after a day of failures with no kind switched on").that(bench.texts())
            .isEqualTo("$TITLE | $WHAT_TO_DO")
    }

    // ---- AC-4 (b): the time of each kind ------------------------------------------------------------------------

    /** A manual backup that gives up on nothing but the refused SMS dates the two kinds it went through. */
    @Test
    fun refusedKind_keepsItsOlderTime() {
        bench.enable(DataType.MMS, DataType.CALLLOG)
        bench.completes(0)
        bench.ended(GAVE_UP, bench.attempt(BackupType.MANUAL, 2 * HOUR, 0, bench.refusing()))
        assertWithMessage("times of the kinds after a backup at T+2h whose SMS was refused").that(bench.times())
            .isEqualTo("SMS=T+0h MMS=T+2h CALLLOG=T+2h")
    }

    /** With a limit of one message per backup the SMS uses the limit up, and the other kinds are not queried. */
    @Test
    fun kindTheLimitLeftOut_keepsItsOlderTime() {
        bench.enable(DataType.MMS, DataType.CALLLOG)
        bench.completes(0)
        bench.harness.setMaxItemsPerSync(1)
        bench.completes(2 * HOUR)
        assertWithMessage("times of the kinds after a complete backup at T+2h that queried the SMS only").that(bench.times())
            .isEqualTo("SMS=T+2h MMS=T+0h CALLLOG=T+0h")
    }

    /** The attempt went through the MMS and the calls, and it will be tried again. */
    @Test
    fun attemptThatWillBeRetried_datesNoKind() {
        bench.enable(DataType.MMS, DataType.CALLLOG)
        bench.completes(0)
        bench.fails(2 * HOUR)
        assertWithMessage("times of the kinds after an attempt at T+2h that will be retried").that(bench.times())
            .isEqualTo("SMS=T+0h MMS=T+0h CALLLOG=T+0h")
    }

    /**
     * A complete backup dates every kind it went through, also one without a message (the MMS); a kind that is
     * switched off gets none. AC-3 (d): Reset and the removal of the account (both call clearLastSyncData) forget the times.
     */
    @Test
    fun completeBackup_datesEachKindItWentThrough_andResetForgetsTheTimes() {
        bench.enable(DataType.MMS)
        bench.completes(0)
        assertWithMessage("times of the kinds after a complete backup at T").that(bench.times()).isEqualTo("SMS=T+0h MMS=T+0h CALLLOG=none")
        bench.store.clearLastSyncData()
        assertWithMessage("times of the kinds after clearLastSyncData()").that(bench.times()).isEqualTo("SMS=none MMS=none CALLLOG=none")
    }

    // ---- AC-4 (c): what it does not say -------------------------------------------------------------------------

    @Test
    fun notification_holdsNothingOfTheServer_theMessages_orTheAccount() {
        PreferenceManager.getDefaultSharedPreferences(context).edit().putString("imap_folder", FOLDER).commit()
        bench.aDayOfFailures()
        val forbidden = listOf(PHONE, BODY, REFUSAL, FOLDER, SmsFixture.OWNER, BackupWorker.REASON_MESSAGE_REFUSED)
        assertWithMessage("pieces of the server, the folder, the account or a message in the notification")
            .that(forbidden.filter { it in bench.everything() }.toString()).isEqualTo("[]")
    }

    // ---- AC-5: its form -----------------------------------------------------------------------------------------

    @Test
    fun lockedScreen_getsTheTitleAlone() {
        bench.aDayOfFailures()
        assertWithMessage("what a lock screen that hides private content is given").that(bench.lockScreen())
            .isEqualTo("visibility=private in its place=$TITLE | null")
    }

    @Test
    fun tap_opensTheMainScreen_andRemovesTheNotification() {
        bench.aDayOfFailures()
        assertWithMessage("what a tap on the notification opens").that(bench.tap())
            .isEqualTo("activity=com.zegoggles.smssync.activity.MainActivity immutable=true action=null extras=null")
        assertWithMessage("whether a tap removes the notification").that(bench.goesAtATap()).isEqualTo("true")
    }

    /** 1 and 2 are the ids of the backup's and the restore's progress notifications. The form also says whether it alerts once. */
    @Test
    fun notification_hasAnIdOfItsOwn_theAppsChannel_andIsNotOngoing() {
        bench.aDayOfFailures()
        assertWithMessage("id, channel and kind of the notification").that(bench.form()).isEqualTo("ids=[3] channel=sms_backup_plus ongoing=false alertsOnce=true")
    }

    // ---- AC-6: while the app may not post -----------------------------------------------------------------------

    @Test
    fun notificationsSwitchedOff_nothingIsPosted_andTheStretchStaysOpen() {
        bench.fails(0)
        bench.allowNotifications(false)
        val end = bench.attempt(BackupType.REGULAR, 25 * HOUR, 4, bench.refusing()).run()
        assertWithMessage("end, notification, stretch and warnings while the app's notifications are switched off")
            .that("$end ${bench.state()} warnings=${bench.warnings(NOT_ALLOWED)}")
            .isEqualTo("$GAVE_UP shown=none since=T+0h told=false warnings=1")
    }

    @Test
    fun onceNotificationsAreAllowed_theNextAttemptThatGivesUpPosts() {
        bench.fails(0)
        bench.allowNotifications(false)
        bench.givesUp(25 * HOUR)
        bench.allowNotifications(true)
        bench.givesUp(27 * HOUR)
        assertWithMessage("what is shown at T+27h, after the owner allowed notifications").that(bench.shown()).isEqualTo("$TITLE @T+27h")
    }

    @Test
    fun blockedChannel_countsAsNotAllowed() {
        bench.fails(0)
        bench.blockTheChannel()
        val end = bench.attempt(BackupType.REGULAR, 25 * HOUR, 4, bench.refusing()).run()
        assertWithMessage("end, notification, stretch and warnings while the app's channel is blocked")
            .that("$end ${bench.state()} warnings=${bench.warnings(NOT_ALLOWED)}")
            .isEqualTo("$GAVE_UP shown=none since=T+0h told=false warnings=1")
    }

    /** The worker's notification manager refuses the post as the platform does: with a SecurityException. */
    @Test
    fun postThatThePlatformRefuses_staysInTheWorker_andTheStretchStaysOpen() {
        bench.fails(0)
        val refusing = PostingFailsTestContext(context, SecurityException("posting is refused in this test"))
        val end = bench.attempt(BackupType.REGULAR, 25 * HOUR, 4, bench.refusing(), workerContext = refusing).run()
        assertWithMessage("end, stretch and warnings of an attempt whose notification the platform refused")
            .that("$end ${bench.stretch()} warnings=${bench.warnings(POST_REFUSED)}")
            .isEqualTo("$GAVE_UP since=T+0h told=false warnings=1")
    }

    /** Any other exception of the post, or of the count, stays in the worker too. */
    @Test
    fun otherErrorWhilePosting_staysInTheWorker_andTheStretchStaysOpen() {
        bench.fails(0)
        val failing = PostingFailsTestContext(context, IllegalStateException("posting fails in this test"))
        val end = bench.attempt(BackupType.REGULAR, 25 * HOUR, 4, bench.refusing(), workerContext = failing).run()
        assertWithMessage("end, stretch and warnings of an attempt whose notification could not be posted")
            .that("$end ${bench.stretch()} warnings=${bench.warnings(NOTICE_FAILED)}")
            .isEqualTo("$GAVE_UP since=T+0h told=false warnings=1")
    }

    /** At an API level that has the permission to post, the same check answers. Robolectric's answer does not follow the permission. */
    @Test
    @Config(sdk = [35])
    fun atApi35_onceNotificationsAreAllowed_theNextAttemptThatGivesUpPosts() {
        bench.fails(0)
        bench.allowNotifications(false)
        bench.givesUp(25 * HOUR)
        bench.allowNotifications(true)
        bench.givesUp(27 * HOUR)
        assertWithMessage("what is shown at T+27h at API 35, after the owner allowed notifications").that(bench.shown())
            .isEqualTo("$TITLE @T+27h")
    }

    private companion object {
        const val FOLDER = "u089-folder"
    }
}
