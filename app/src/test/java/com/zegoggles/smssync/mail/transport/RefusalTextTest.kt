package com.zegoggles.smssync.mail.transport

import android.content.Context
import com.fsck.k9.mail.internet.MimeMessage
import com.fsck.k9.mail.internet.MimeMessageHelper
import com.fsck.k9.mail.internet.TextBody
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.mail.ConversionResult
import com.zegoggles.smssync.mail.DataType
import com.zegoggles.smssync.mail.TlsTrustPolicy
import com.zegoggles.smssync.mail.transport.ScriptedImapServer.Companion.GO_AHEAD
import com.zegoggles.smssync.mail.transport.ScriptedImapServer.Companion.TAG
import com.zegoggles.smssync.preferences.Preferences
import com.zegoggles.smssync.service.SmsFixture
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * U-088 (AC-5): what crosses the mail port when the server refuses a message: an exception type of its own, with
 * the server's free text ready to show. The adapter, the vendored ImapFolder and its connection are the real
 * ones; only the server is scripted, and its account's user name is "user". The last two tests call the one
 * filter directly, for inputs that cannot come over this server's connection.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class RefusalTextTest {

    private lateinit var context: Context
    private lateinit var server: ScriptedImapServer
    private lateinit var transport: K9MailTransport

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        context = RuntimeEnvironment.application
        server = ScriptedImapServer()
        transport = K9MailTransport(context, MailTransportConfig(server.uri, TlsTrustPolicy.SYSTEM_VALIDATED))
    }

    @After
    fun tearDown() {
        if (::transport.isInitialized) transport.closeFolders()
        server.close()
    }

    /** The type, the text after the code in brackets, and the library's exception as the cause, with the whole reply for the device log. */
    @Test
    fun refusedAppend_isAMessageRefusedException_withTheServersWords() {
        server.onAppend(GO_AHEAD, "$TAG NO [OVERQUOTA] Mailbox is full")
        val e = failureOfAnUpload()
        assertWithMessage("what the port gives for \"NO [OVERQUOTA] Mailbox is full\"").that(described(e))
            .isEqualTo("MessageRefusedException: Mailbox is full")
        assertWithMessage("cause of the refusal").that(e.cause?.javaClass?.simpleName).isEqualTo("RefusedAppend")
        assertWithMessage("message of the cause of the refusal").that(e.cause?.message.orEmpty()).contains("NO, [OVERQUOTA], Mailbox is full")
    }

    @Test
    fun replyWithoutWords_hasNoText() {
        for (reply in listOf("NO", "NO [LIMIT]", "NO \t \u0001 ", "BAD [CLIENTBUG] \u0007")) {
            assertWithMessage("what the port gives for a reply without words (${reply.length} characters)").that(refusal(reply))
                .isEqualTo("MessageRefusedException: <none>")
        }
    }

    @Test
    fun controlCharactersAndLineBreaks_becomeOneSpace() {
        assertWithMessage("what the port gives for a reply with a line feed and a tab").that(refusal("BAD Message\n\tis too large"))
            .isEqualTo("MessageRefusedException: Message is too large")
        assertWithMessage("what the port gives for a reply with a no-break space, a soft hyphen and a control character")
            .that(refusal("NO caf\u00e9 \u00a0\u00ad zero\u0085width")).isEqualTo("MessageRefusedException: caf\u00e9 zero width")
    }

    @Test
    fun longText_isCutTo200_andEndsInAnEllipsis() {
        val long = (0 until 300).joinToString("") { ('a' + it % 26).toString() }
        assertWithMessage("what the port gives for a text of 300 characters").that(refusal("NO $long"))
            .isEqualTo("MessageRefusedException: " + long.take(199) + "\u2026")
    }

    /** The server's account is "user". The second text has the name across the limit of 200. */
    @Test
    fun userName_isReplacedInAnyCase_beforeTheTextIsCut() {
        assertWithMessage("what the port gives for a text with the user name").that(refusal("NO Quota of USER and User exceeded for user"))
            .isEqualTo("MessageRefusedException: Quota of \u2026 and \u2026 exceeded for \u2026")
        assertWithMessage("what the port gives for a text with the user name across the limit")
            .that(refusal("NO " + "x".repeat(197) + "user is over quota"))
            .isEqualTo("MessageRefusedException: " + "x".repeat(197) + "\u2026 \u2026")
    }

    /** A tagged reply with another status word is a refusal by the story's definition; the parser splits it into tokens. */
    @Test
    fun otherStatusWord_isARefusalWithoutText() {
        assertWithMessage("what the port gives for the final reply \"FOO bar baz\"").that(refusal("FOO bar baz"))
            .isEqualTo("MessageRefusedException: <none>")
    }

    @Test
    fun formatCharactersAndMarkup_arePassedOnAsTheyAre() {
        assertWithMessage("what the port gives for a text with format characters, markup and a link").that(refusal("NO $TRICKY"))
            .isEqualTo("MessageRefusedException: $TRICKY")
    }

    /** P-1: no other refused command has the type, the search for the new message's id after an OK included. */
    @Test
    fun searchRefusedAfterTheOk_isNotARefusal_norIsARefusedSelect() {
        server.onAppend(GO_AHEAD, "$TAG OK stored")
        server.searchReply = "NO Search is off"
        assertWithMessage("what the port gives when the search after the OK is refused").that(described(failureOfAnUpload()).substringBefore(':'))
            .isEqualTo("MailException")
        server.selectReply = "NO Folder is locked"
        val other = K9MailTransport(context, MailTransportConfig(server.uri, TlsTrustPolicy.SYSTEM_VALIDATED))
        val opened = try {
            other.openFolder(DataType.MMS, Preferences(context).dataTypePreferences)
            "returned normally"
        } catch (e: MailException) {
            e.javaClass.simpleName
        } finally {
            other.closeFolders()
        }
        assertWithMessage("what the port gives when the SELECT is refused").that(opened).isEqualTo("MailException")
    }

    /** The filter itself: an empty or missing user name replaces nothing. */
    @Test
    fun emptyOrMissingUserName_replacesNothing() {
        assertWithMessage("the text with an empty user name").that(MessageRefusedException.textToShow("Mailbox is full", ""))
            .isEqualTo("Mailbox is full")
        assertWithMessage("the text without a user name").that(MessageRefusedException.textToShow("Mailbox is full", null))
            .isEqualTo("Mailbox is full")
    }

    /** The filter itself: the cut splits no surrogate pair, and a surrogate without its partner is not shown. */
    @Test
    fun noCharacterIsCutInHalf() {
        val faces = "\ud83d\ude00".repeat(150)
        val cut = MessageRefusedException.textToShow("a$faces", null)!!
        assertWithMessage("length, last character and the one before it, of 301 units cut after an odd number")
            .that("${cut.length} ${cut.last() == '\u2026'} ${Character.isLowSurrogate(cut[cut.length - 2])}").isEqualTo("200 true true")
        val even = MessageRefusedException.textToShow(faces, null)!!
        assertWithMessage("length, last character and the one before it, of 300 units cut after an even number")
            .that("${even.length} ${even.last() == '\u2026'} ${Character.isLowSurrogate(even[even.length - 2])}").isEqualTo("199 true true")
        assertWithMessage("a surrogate without its partner, and characters that are not shown")
            .that(MessageRefusedException.textToShow("a\ud83d b\u200b\u202ec\u2028d", null)).isEqualTo("a b c d")
    }

    // ---- Helpers ----------------------------------------------------------------------------------------------

    /** One upload whose final reply is [reply] after the go-ahead, and what the port gave for it. */
    private fun refusal(reply: String): String {
        server.onAppend(GO_AHEAD, "$TAG $reply")
        return described(failureOfAnUpload())
    }

    private fun described(e: MailException) =
        e.javaClass.simpleName + ": " + ((e as? MessageRefusedException)?.serverText ?: "<none>")

    private fun failureOfAnUpload(): MailException {
        val result = ConversionResult(DataType.SMS)
        val message = MimeMessage()
        message.setHeader("Message-ID", "<$D@test>")
        message.setHeader("X-smssync-date", D.toString())
        MimeMessageHelper.setBody(message, TextBody("text"))
        result.add(message, emptyMap())
        try {
            transport.appendMessages(transport.openFolder(DataType.SMS, Preferences(context).dataTypePreferences), result)
        } catch (e: MailException) {
            return e
        }
        throw AssertionError("no exception was thrown: the upload returned")
    }

    private companion object {
        const val D = SmsFixture.D
        const val TRICKY = "100%s %1\$d <b>x</b> https://example.org"
    }
}
