package com.zegoggles.smssync.mail.transport

import android.content.Context
import androidx.work.ListenableWorker
import com.fsck.k9.mail.internet.MimeMessage
import com.fsck.k9.mail.internet.MimeMessageHelper
import com.fsck.k9.mail.internet.TextBody
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.mail.ConversionResult
import com.zegoggles.smssync.mail.DataType
import com.zegoggles.smssync.mail.TlsTrustPolicy
import com.zegoggles.smssync.mail.transport.ScriptedImapServer.Companion.CLOSE
import com.zegoggles.smssync.mail.transport.ScriptedImapServer.Companion.GO_AHEAD
import com.zegoggles.smssync.mail.transport.ScriptedImapServer.Companion.TAG
import com.zegoggles.smssync.preferences.Preferences
import com.zegoggles.smssync.service.BackupWorker
import com.zegoggles.smssync.service.LateSmsHarness
import com.zegoggles.smssync.service.SmsFixture
import com.zegoggles.smssync.service.appLines
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * BUG-051: a message the mail server refuses is a failed upload. The adapter, the vendored ImapFolder and
 * its connection are the real ones; only the server is scripted. The last four tests put the real
 * BackupWorker on top. What an upload promises: CNTR-MODERNIZATION-007, Rule 6. Since story U-088 a refusal has
 * a type of its own, and a refused manual backup ends as a failure at once (RefusedKindsTest has the rest).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class RefusedAppendTest {

    private lateinit var context: Context
    private lateinit var server: ScriptedImapServer
    private lateinit var transport: K9MailTransport

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        context = RuntimeEnvironment.application
        server = ScriptedImapServer()
        transport = newTransport()
    }

    @After
    fun tearDown() {
        if (::transport.isInitialized) transport.closeFolders()
        server.close()
    }

    // ---- Refusals -----------------------------------------------------------------------------------

    /** AC-1: the usual refusal, after the message's text has been sent. */
    @Test
    fun noAfterTheText_isAFailedUpload() {
        server.onAppend(GO_AHEAD, "$TAG NO [OVERQUOTA] Mailbox is full")
        assertRefusal(failureOf(D), "NO, [OVERQUOTA], Mailbox is full")
        assertThat(server.received).containsExactly(D)
    }

    /** AC-2. */
    @Test
    fun badAfterTheText_isAFailedUpload() {
        server.onAppend(GO_AHEAD, "$TAG BAD Message is too large")
        assertRefusal(failureOf(D), "BAD, Message is too large")
    }

    /** AC-2: the server refuses at once, instead of the go-ahead. That the text is then not sent: the test of the same connection, below. */
    @Test
    fun noInsteadOfTheGoAhead_isAFailedUpload() {
        server.onAppend("$TAG NO [OVERQUOTA] Mailbox is full")
        assertRefusal(failureOf(D), "NO, [OVERQUOTA], Mailbox is full")
    }

    /** What the refusal says does not make it a rejected login: that is decided when the connection is opened. */
    @Test
    fun refusalThatNamesALogin_isStillAMailException() {
        server.onAppend(GO_AHEAD, "$TAG NO [AUTHENTICATIONFAILED] Session expired")
        assertRefusal(failureOf(D), "NO, [AUTHENTICATIONFAILED], Session expired")
    }

    /** The upload ends at the first tagged reply, whatever its tag; a refusal among those is never taken for a stored message. */
    @Test
    fun refusalUnderAnotherTag_isAFailedUpload() {
        server.onAppend(GO_AHEAD, "999 NO not for you")
        assertRefusal(failureOf(D), "NO, not for you")
    }

    /**
     * After a refusal, early or late, the connection is in step: the next message goes out on it and is stored.
     * The first refusal has no text, so its reply is the bare status word. U-088 (ruling 194): nothing but
     * commands has reached the server, so the text of a message that was refused instead of the go-ahead was
     * not sent; the server would have read its lines as commands.
     */
    @Test
    fun afterARefusal_theNextUploadUsesTheSameConnection() {
        server.onAppend("$TAG NO")
        server.onAppend(GO_AHEAD, "$TAG NO refused after the text")
        val folder = openFolder()
        failureOf(D, folder = folder)
        failureOf(D + 1000, folder = folder)
        assertThat(upload(D + 2000, folder = folder)).isEqualTo(D + 2000)
        assertWithMessage("words the server has read as commands and that are none of IMAP's")
            .that((server.commands.map { it.substringAfter(' ').substringBefore(' ') }.toSet() - IMAP_WORDS).toString()).isEqualTo("[]")
        assertThat(server.stored).containsExactly(D + 2000)
        assertThat(server.commandsNamed("APPEND").map { it.substringBefore(' ') }).containsExactly("1", "1", "1")
    }

    /**
     * AC-4, below the app: several messages in one call. The call fails as a whole although the first message
     * is stored, and nothing after the refused one is sent. The app passes one message with each call.
     */
    @Test
    fun severalMessagesInOneCall_theSecondRefused_theCallFails() {
        server.onAppend(*ScriptedImapServer.ACCEPTED.toTypedArray())
        server.onAppend(GO_AHEAD, "$TAG NO [OVERQUOTA] Mailbox is full")
        failureOf(D, D + 1000, D + 2000)
        assertThat(server.stored).containsExactly(D)
        assertThat(server.received).containsExactly(D, D + 1000).inOrder()
    }

    // ---- Guards: not a refusal, as before ------------------------------------------------------------

    /** AC-3. The status word may come in any case. */
    @Test
    fun okWithAppendUid_isStored_withoutASearch() {
        server.onAppend(GO_AHEAD, "$TAG ok [APPENDUID 1 7] stored")
        assertThat(upload(D)).isEqualTo(D)
        assertThat(server.commandsNamed("UID SEARCH")).isEmpty()
    }

    /** AC-3. */
    @Test
    fun okWithoutAppendUid_isStored_andTheMessageIsLookedUp() {
        server.onAppend(GO_AHEAD, "$TAG OK stored")
        assertThat(upload(D)).isEqualTo(D)
        assertThat(server.commandsNamed("UID SEARCH")).containsExactly("1 UID SEARCH HEADER MESSAGE-ID \"<$D@test>\"")
    }

    /** Only the tagged reply decides: an untagged NO is a warning. */
    @Test
    fun untaggedLinesBeforeTheOk_decideNothing() {
        server.onAppend(GO_AHEAD, "* 1 EXISTS", "* OK [ALERT] Nearly full", "* NO Nearly full", "$TAG OK [APPENDUID 1 7] stored")
        assertThat(upload(D)).isEqualTo(D)
        assertThat(server.stored).containsExactly(D)
    }

    /** A connection that ends before the tagged reply is an I/O error, with or without a goodbye. */
    @Test
    fun connectionClosedBeforeTheReply_isAnIoError() {
        server.onAppend(GO_AHEAD, "* BYE Shutting down", CLOSE)
        assertThat(failureOf(D).cause).hasMessageThat().isEqualTo("IO Error")
        server.onAppend(GO_AHEAD, CLOSE)
        assertThat(failureOf(D).cause).hasMessageThat().isEqualTo("IO Error")
    }

    // ---- The real worker on top ----------------------------------------------------------------------

    /** AC-1: watermark, record and count do not move, the log names the reason, and the next backup takes the SMS. U-088: the manual backup fails at once. */
    @Test
    fun refusedSms_leavesNoTrace_andTheNextBackupTakesIt() {
        val harness = LateSmsHarness(context)
        harness.sms.add(D, PHONE, "sms 0")
        server.onAppend(GO_AHEAD, "$TAG NO [OVERQUOTA] Mailbox is full")
        assertThat(backup(harness)).isEqualTo("failure; watermark none; 0 recorded; on the server []")
        val reasons = appLines("BackupWorker: the mail server refused a message (SMS); this kind waits for the next backup")
            .map { it.throwable?.cause?.message.orEmpty() }
        assertThat(reasons).hasSize(1)
        assertThat(reasons.single()).contains("NO, [OVERQUOTA], Mailbox is full")
        assertThat(backup(harness)).isEqualTo("success, 1 backed up; watermark D+0; 1 recorded; on the server [0]")
    }

    /**
     * AC-4: three SMS, the second refused. The first is stored and stays so, the second and the third are held
     * back, and the next backup takes exactly those two.
     */
    @Test
    fun secondOfThreeSmsRefused_theFirstCounts_theOthersWaitForTheNextBackup() {
        val harness = LateSmsHarness(context)
        for (n in 0L..2L) harness.sms.add(D + n * 1000, PHONE, "sms $n")
        server.onAppend(*ScriptedImapServer.ACCEPTED.toTypedArray())
        server.onAppend("$TAG NO [OVERQUOTA] Mailbox is full")
        assertThat(backup(harness)).isEqualTo("failure; watermark D+0; 1 recorded; on the server [0]")
        assertThat(server.commandsNamed("APPEND")).hasSize(2)
        assertThat(backup(harness)).isEqualTo("success, 2 backed up; watermark D+2; 3 recorded; on the server [0, 1, 2]")
    }

    /**
     * Guard of an accepted limit (Rule 6) that is older than BUG-051: the message is stored, but the search for
     * its id is refused. The upload counts as failed, and the next backup stores the message a second time.
     */
    @Test
    fun searchRefusedAfterTheOk_theUploadFails_andIsRepeated() {
        val harness = LateSmsHarness(context)
        harness.sms.add(D, PHONE, "sms 0")
        server.onAppend(GO_AHEAD, "$TAG OK stored")
        server.searchReply = "NO Search is off"
        assertThat(backup(harness)).isEqualTo("retry; watermark none; 0 recorded; on the server [0]")
        assertWithMessage("searches").that(server.commandsNamed("UID SEARCH").size).isEqualTo(1)
        assertThat(backup(harness)).isEqualTo("success, 1 backed up; watermark D+0; 1 recorded; on the server [0, 0]")
    }

    /**
     * Guard of a known gap (Rule 6): a number the library cannot read makes it throw an unchecked exception. The
     * backup fails at once and asks for no retry, but nothing is recorded, and the next backup takes the SMS.
     */
    @Test
    fun malformedReply_failsTheBackupAtOnce_andLeavesNoTrace() {
        val harness = LateSmsHarness(context)
        harness.sms.add(D, PHONE, "sms 0")
        server.onAppend(GO_AHEAD, "* 99999999999 EXISTS")
        assertThat(backup(harness)).isEqualTo("failure; watermark none; 0 recorded; on the server []")
        assertThat(backup(harness)).isEqualTo("success, 1 backed up; watermark D+0; 1 recorded; on the server [0]")
    }

    // ---- Helpers -------------------------------------------------------------------------------------

    private fun newTransport() = K9MailTransport(context, MailTransportConfig(server.uri, TlsTrustPolicy.SYSTEM_VALIDATED))

    private fun openFolder() = transport.openFolder(DataType.SMS, Preferences(context).dataTypePreferences)

    /** One call of appendMessages with one message for each date; returns what the adapter returns. */
    private fun upload(vararg dates: Long, folder: BackupFolderHandle = openFolder()): Long {
        val result = ConversionResult(DataType.SMS)
        for (date in dates) {
            val message = MimeMessage()
            message.setHeader("Message-ID", "<$date@test>")
            message.setHeader("X-smssync-date", date.toString())
            MimeMessageHelper.setBody(message, TextBody("text"))
            result.add(message, emptyMap())
        }
        return transport.appendMessages(folder, result)
    }

    private fun failureOf(vararg dates: Long, folder: BackupFolderHandle = openFolder()): MailException {
        val returned = try {
            upload(*dates, folder = folder)
        } catch (e: MailException) {
            return e
        }
        throw AssertionError("no exception was thrown; appendMessages returned D+" + (returned - D) / 1000)
    }

    /** U-088: the port's type for a refusal, which is a MailException; its cause is the library's type for a refused APPEND, with the server's words. */
    private fun assertRefusal(e: MailException, reply: String) {
        assertWithMessage("type of the failure").that(e.javaClass.simpleName).isEqualTo("MessageRefusedException")
        assertWithMessage("cause").that(e.cause?.javaClass?.simpleName).isEqualTo("RefusedAppend")
        assertThat(e.cause).hasMessageThat().contains(reply)
    }

    /** One backup through BackupWorker.doWork with a transport of its own, and what it left behind. */
    private fun backup(harness: LateSmsHarness): String {
        val result = harness.backup(newTransport())
        val end = when (result) {
            is ListenableWorker.Result.Success ->
                "success, ${result.outputData.getInt(BackupWorker.PROGRESS_KEY_BACKED_UP, -1)} backed up"
            ListenableWorker.Result.retry() -> "retry"
            else -> "failure"
        }
        val watermark = harness.watermark().let { if (it < 0) "none" else "D+${(it - D) / 1000}" }
        return "$end; watermark $watermark; ${harness.dataTypePreferences.getSmsBackupRecord().size} recorded; " +
            "on the server ${server.stored.map { (it - D) / 1000 }}"
    }

    private companion object {
        const val D = SmsFixture.D
        const val PHONE = "+15550510001"
        /** The commands of IMAP and of the extensions the vendored library can use. */
        val IMAP_WORDS = setOf("CAPABILITY", "NOOP", "LOGOUT", "STARTTLS", "AUTHENTICATE", "LOGIN", "SELECT", "EXAMINE", "CREATE",
            "DELETE", "RENAME", "SUBSCRIBE", "UNSUBSCRIBE", "LIST", "LSUB", "STATUS", "APPEND", "CHECK", "CLOSE", "EXPUNGE", "SEARCH",
            "FETCH", "STORE", "COPY", "UID", "NAMESPACE", "ID", "ENABLE", "COMPRESS", "IDLE", "DONE")
    }
}
