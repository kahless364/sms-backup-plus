package com.zegoggles.smssync.service

import android.content.Context
import androidx.preference.PreferenceManager
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * BUG-057 (AC-1): the backup's loop asks once more whether the run is cancelled when the folder of a message is
 * open, right before the upload. A run that is cancelled while its folder is being opened uploads nothing.
 * Two backups are brought together as BackupTurnFixtures.kt describes; every wait has that file's limits.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class CancelBeforeUploadTest {

    private lateinit var context: Context
    private lateinit var harness: LateSmsHarness
    private lateinit var bench: TurnBench

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        context = RuntimeEnvironment.application
        harness = LateSmsHarness(context)
        PreferenceManager.getDefaultSharedPreferences(context).edit().putBoolean("enable_auto_sync", true).commit()
        bench = TurnBench(harness)
    }

    /** Every test here ends with this check: no run has kept the turn. It fails only a test that had passed. */
    @get:Rule
    val everyRunGivesTheTurnBack: TestWatcher = object : TestWatcher() {
        override fun succeeded(description: Description) = bench.close()
        override fun failed(e: Throwable, description: Description) {
            if (::bench.isInitialized) runCatching { bench.close() }
        }
    }

    /** The transport double waits in the first openFolder of the run; the run is cancelled there, and then let go. */
    @Test
    fun cancelledWhileTheFolderIsBeingOpened_neverUploads_andTheNextBackupTakesTheSms() {
        val id = harness.sms.add(SmsFixture.D, PHONE, "sms 0")
        val gate = bench.gate()
        val transport = RecordingTransport()
        transport.onOpenFolder = { if (transport.count("openFolder") == 1) gate.pass() }
        val cancelled = TurnBackup(harness, BackupType.REGULAR, transport = transport)
        bench.beside(cancelled)
        gate.awaitReached()
        cancelled.run.job.cancel()
        gate.open()
        val end = cancelled.finish()
        assertWithMessage("uploads of a backup that was cancelled while its folder was being opened")
            .that(transport.count("appendMessages")).isEqualTo(0)
        assertWithMessage("end of a backup that was cancelled while its folder was being opened").that(end).isEqualTo("cancelled")
        assertWithMessage("what that backup left").that("watermark ${harness.watermark()}; ${harness.dataTypePreferences.getSmsBackupRecord().size} recorded")
            .isEqualTo("watermark -1; 0 recorded")
        val next = TurnBackup(harness, BackupType.INCOMING)
        bounded {
            arrive(next)
            assertWithMessage("end of the next backup").that(next.awaitEnd()).isEqualTo("success")
        }
        assertWithMessage("uploads of the next backup").that(next.uploads.toString()).isEqualTo("[$id]")
    }

    private companion object {
        const val PHONE = "+15550570001"
    }
}
