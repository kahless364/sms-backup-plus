package com.zegoggles.smssync.service

import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.service.SmsFixture.INBOX
import com.zegoggles.smssync.service.SmsFixture.SENT
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.File
import java.util.TimeZone

/**
 * U-070 (BUG-021 AC-9, REQ-MODERNIZATION-020 AC-1 and AC-24): the regression test and the
 * in-order sequence. Both use only what exists on the start commit, are run there first (the
 * AC-1 tests fail, the AC-6 sequence is captured), and then pass after the change.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class LateVisibleSmsRegressionTest {

    private lateinit var h: LateSmsHarness

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        h = LateSmsHarness(RuntimeEnvironment.application)
    }

    private fun ids(t: RecordingTransport) = t.appended.map { it.smsId!!.toLong() }

    /**
     * AC-1: message B (date 2000, inbox) is uploaded and the SMS watermark is 2000; message A
     * (date 1000, inbox) is then added. The next backup uploads A exactly once, does not upload B
     * again and leaves the watermark at 2000; a further backup uploads nothing. On the start
     * commit the run's query record shows "date > 2000 AND type <> 3" and A is not uploaded.
     */
    @Test
    fun ac1_lateVisibleSms_isUploadedOnceByTheNextBackup() {
        val b = h.sms.add(2000L, "+15550100002", "message B")
        assertThat(ids(h.backupRecording())).containsExactly(b)
        assertThat(h.watermark()).isEqualTo(2000L)

        val a = h.sms.add(1000L, "+15550100001", "message A")
        h.sms.clearQueries()
        val second = h.backupRecording()
        assertWithMessage("SMS queries of the run: ${h.sms.queries}").that(ids(second)).containsExactly(a)
        assertThat(h.watermark()).isEqualTo(2000L)

        assertThat(h.backupRecording().appended).isEmpty()
    }

    /** AC-1: other backups ran in between before A became visible; A is still uploaded once. */
    @Test
    fun ac1_lateVisibleSms_afterBackupsInBetween_isUploadedOnce() {
        h.sms.add(1_000_000L, "+15550100002", "message B")
        h.backupRecording()
        h.backupRecording()
        val c = h.sms.add(1_100_000L, "+15550100003", "message C")
        assertThat(ids(h.backupRecording())).containsExactly(c)
        h.backupRecording()
        val a = h.sms.add(900_000L, "+15550100001", "message A")
        h.sms.clearQueries()
        assertWithMessage("SMS queries of the run: ${h.sms.queries}").that(ids(h.backupRecording())).containsExactly(a)
        assertThat(h.watermark()).isEqualTo(1_100_000L)
        assertThat(h.backupRecording().appended).isEmpty()
    }

    /**
     * AC-6 (REQ AC-6, AC-24): rows that never become visible below the watermark. Four runs
     * upload the same messages, in the same order, with the same headers (apart from
     * X-smssync-backup-time and X-smssync-version), to the same folder, with the same transport
     * calls and the same watermark after each run, as the start commit. EXPECTED_IN_ORDER is
     * the literal captured by running this body on the start commit (plan step I1).
     */
    @Test
    fun ac6_inOrderSequence_isTheStartCommitSequence() {
        val zone = TimeZone.getDefault()
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
        try {
            h.preferences.setReferenceUid("u070reference000000000000")
            val t0 = 1_700_000_000_000L
            val observed = mutableListOf<String>()
            h.sms.add(t0 + 1000, "+15550100001", "in-order one", type = INBOX)
            h.sms.add(t0 + 2000, "+15550100002", "in-order two", type = SENT)
            backupAndRecord(observed, 1)
            h.sms.add(t0 + 3000, "+15550100001", "in-order three", type = INBOX)
            backupAndRecord(observed, 2)
            h.sms.add(t0 + 4000, "+15550100002", "in-order four", type = SENT)
            h.sms.add(t0 + 5000, "+15550100001", "in-order five", type = INBOX)
            backupAndRecord(observed, 3)
            backupAndRecord(observed, 4)
            val literal = observed.joinToString("\n") {
                "            \"" + it.replace("\\", "\\\\").replace("\"", "\\\"").replace("$", "\\$")
                    .replace("\r", "\\r").replace("\n", "\\n") + "\","
            }
            if (EXPECTED_IN_ORDER.isEmpty()) {
                val out = File(System.getProperty("user.dir"), "build/u070/ac6-in-order-capture.txt")
                out.parentFile!!.mkdirs()
                out.writeText(literal + "\n")
            }
            assertWithMessage("captured in-order sequence:\n$literal\n")
                .that(observed).containsExactlyElementsIn(EXPECTED_IN_ORDER).inOrder()
        } finally {
            TimeZone.setDefault(zone)
        }
    }

    private fun backupAndRecord(observed: MutableList<String>, run: Int) {
        val t = h.backupRecording()
        t.appended.forEach { observed.add("run=$run|${it.canonical}") }
        observed.add("run=$run|watermark=${h.watermark()}|calls=${t.calls}")
    }

    companion object {
        /** I1b: the lines of app/build/u070/ac6-in-order-capture.txt from the start commit, pasted unchanged. */
        private val EXPECTED_IN_ORDER: List<String> = listOf<String>(
            "run=1|folder=SMS|Content-Transfer-Encoding=quoted-printable;Content-Type=text/plain;\r\n charset=utf-8;Date=Tue, 14 Nov 2023 22:13:21 +0000;From=+15550100001 <+15550100001(at)unknown.email>;MIME-Version=1.0;Message-ID=<a47de1477df7a1f56e069f77b15f2cf9(at)sms-backup-plus.local>;References=<u070reference000000000000.1(at)sms-backup-plus.local>;Subject=SMS with +15550100001;To=backup-owner;X-smssync-address=+15550100001;X-smssync-datatype=SMS;X-smssync-date=1700000001000;X-smssync-id=1;X-smssync-read=1;X-smssync-status=-1;X-smssync-thread=1;X-smssync-type=1|seen=true|body=in-order one",
            "run=1|folder=SMS|Content-Transfer-Encoding=quoted-printable;Content-Type=text/plain;\r\n charset=utf-8;Date=Tue, 14 Nov 2023 22:13:22 +0000;From=backup-owner;MIME-Version=1.0;Message-ID=<679273385a77bd897b6bcb3e625fb929(at)sms-backup-plus.local>;References=<u070reference000000000000.1(at)sms-backup-plus.local>;Subject=SMS with +15550100002;To=+15550100002 <+15550100002(at)unknown.email>;X-smssync-address=+15550100002;X-smssync-datatype=SMS;X-smssync-date=1700000002000;X-smssync-id=2;X-smssync-read=1;X-smssync-status=-1;X-smssync-thread=1;X-smssync-type=2|seen=true|body=in-order two",
            "run=1|watermark=1700000002000|calls=[checkSettings, openFolder, openFolder, appendMessages, openFolder, openFolder, appendMessages, closeFolders]",
            "run=2|folder=SMS|Content-Transfer-Encoding=quoted-printable;Content-Type=text/plain;\r\n charset=utf-8;Date=Tue, 14 Nov 2023 22:13:23 +0000;From=+15550100001 <+15550100001(at)unknown.email>;MIME-Version=1.0;Message-ID=<c8d7686d3b767f1559fb59169aa79b09(at)sms-backup-plus.local>;References=<u070reference000000000000.1(at)sms-backup-plus.local>;Subject=SMS with +15550100001;To=backup-owner;X-smssync-address=+15550100001;X-smssync-datatype=SMS;X-smssync-date=1700000003000;X-smssync-id=3;X-smssync-read=1;X-smssync-status=-1;X-smssync-thread=1;X-smssync-type=1|seen=true|body=in-order three",
            "run=2|watermark=1700000003000|calls=[checkSettings, openFolder, openFolder, appendMessages, closeFolders]",
            "run=3|folder=SMS|Content-Transfer-Encoding=quoted-printable;Content-Type=text/plain;\r\n charset=utf-8;Date=Tue, 14 Nov 2023 22:13:24 +0000;From=backup-owner;MIME-Version=1.0;Message-ID=<cb725351ed0002dc94fe152f10504f8e(at)sms-backup-plus.local>;References=<u070reference000000000000.1(at)sms-backup-plus.local>;Subject=SMS with +15550100002;To=+15550100002 <+15550100002(at)unknown.email>;X-smssync-address=+15550100002;X-smssync-datatype=SMS;X-smssync-date=1700000004000;X-smssync-id=4;X-smssync-read=1;X-smssync-status=-1;X-smssync-thread=1;X-smssync-type=2|seen=true|body=in-order four",
            "run=3|folder=SMS|Content-Transfer-Encoding=quoted-printable;Content-Type=text/plain;\r\n charset=utf-8;Date=Tue, 14 Nov 2023 22:13:25 +0000;From=+15550100001 <+15550100001(at)unknown.email>;MIME-Version=1.0;Message-ID=<e32b0d35778fa5403a48c10cc5087d80(at)sms-backup-plus.local>;References=<u070reference000000000000.1(at)sms-backup-plus.local>;Subject=SMS with +15550100001;To=backup-owner;X-smssync-address=+15550100001;X-smssync-datatype=SMS;X-smssync-date=1700000005000;X-smssync-id=5;X-smssync-read=1;X-smssync-status=-1;X-smssync-thread=1;X-smssync-type=1|seen=true|body=in-order five",
            "run=3|watermark=1700000005000|calls=[checkSettings, openFolder, openFolder, appendMessages, openFolder, openFolder, appendMessages, closeFolders]",
            "run=4|watermark=1700000005000|calls=[]",
        )
    }
}
