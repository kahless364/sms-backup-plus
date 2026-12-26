package com.zegoggles.smssync.mail.transport

import android.content.Context
import android.provider.CallLog
import androidx.preference.PreferenceManager
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.mail.DataType
import com.zegoggles.smssync.mail.TlsTrustPolicy
import com.zegoggles.smssync.mail.transport.ScriptedImapServer.Companion.ACCEPTED
import com.zegoggles.smssync.mail.transport.ScriptedImapServer.Companion.CLOSE
import com.zegoggles.smssync.mail.transport.ScriptedImapServer.Companion.GO_AHEAD
import com.zegoggles.smssync.mail.transport.ScriptedImapServer.Companion.TAG
import com.zegoggles.smssync.service.BackupType
import com.zegoggles.smssync.service.LateSmsHarness
import com.zegoggles.smssync.service.MmsWithAddressAndText
import com.zegoggles.smssync.service.ProviderDouble
import com.zegoggles.smssync.service.RefusedTestAttempt
import com.zegoggles.smssync.service.SmsFixture
import com.zegoggles.smssync.service.registerProvider
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLog

/**
 * U-088 (AC-1 to AC-3): a message the mail server refuses holds back only its own kind. The worker is the real
 * BackupWorker, the adapter, the vendored mail library and the sockets are the real ones, on the loopback
 * address; only the server is scripted, one script for each APPEND in the order of their arrival. All three
 * kinds are enabled and there is no limit per backup.
 *
 * The phone has SMS at D+0, D+1 and D+2 (seconds), MMS at D+120 and D+180 and calls at D+300 and D+360, as far
 * as a test adds them. A message is named by its kind and those seconds: "MMS+120".
 *
 * Every attempt runs inside the limit of [RefusedTestAttempt]; a connection the client leaves alone is closed
 * by the server after 30 s. No test can hang.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class RefusedKindsTest {

    private lateinit var context: Context
    private lateinit var harness: LateSmsHarness
    private lateinit var server: ScriptedImapServer
    private lateinit var mms: ProviderDouble
    private lateinit var calls: ProviderDouble

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        context = RuntimeEnvironment.application
        harness = LateSmsHarness(context)
        // Rule 4b: a REGULAR run ends at once while auto backup is off, and off is the default.
        PreferenceManager.getDefaultSharedPreferences(context).edit().putBoolean("enable_auto_sync", true).commit()
        mms = harness.registerMms()
        registerProvider(context, "mms", MmsWithAddressAndText(mms, PHONE))
        calls = harness.registerCallLog()
        harness.dataTypePreferences.setBackupEnabled(true, DataType.CALLLOG)
        server = ScriptedImapServer()
        ShadowLog.clear()
    }

    @After
    fun tearDown() {
        if (::server.isInitialized) server.close()
    }

    // ---- AC-1, AC-2: the run goes on with the other kinds -----------------------------------------------------

    /** AC-1 (a): the second of three SMS is refused, after its text. A manual backup then ends as a failure, at once. */
    @Test
    fun secondSmsRefused_theOtherKindsAreBackedUp_manual() = secondSmsRefused(BackupType.MANUAL, "failure(message_refused)")

    /** AC-1 (a): the same in an automatic backup, which asks for a retry of the new refusal. */
    @Test
    fun secondSmsRefused_theOtherKindsAreBackedUp_regular() = secondSmsRefused(BackupType.REGULAR, "retry")

    private fun secondSmsRefused(type: BackupType, end: String) {
        threeSms(); oneMms(); oneCall()
        server.onAppend(*ACCEPTED.toTypedArray())
        server.onAppend(GO_AHEAD, "$TAG NO [OVERQUOTA] Mailbox is full")
        val ended = backup(type)
        assertWithMessage("on the server after the $type backup").that(held()).isEqualTo("[SMS+0, MMS+120, CALLLOG+300]")
        assertWithMessage("offered to the server by the $type backup").that(offered()).isEqualTo("[SMS+0, SMS+1, MMS+120, CALLLOG+300]")
        assertWithMessage("APPEND commands of the $type backup").that(server.commandsNamed("APPEND").size).isEqualTo(4)
        assertWithMessage("end of the $type backup").that(ended).isEqualTo(end)
        assertWithMessage("what the $type backup left").that(left()).isEqualTo("SMS D+0; MMS D+120; CALLLOG D+300; 1 recorded; marked [SMS]")
        // AC-2, the count: of the five rows two SMS wait from the refusal on, so the other kinds count up to three.
        assertWithMessage("counts the $type backup published").that(last.progress.toString())
            .isEqualTo("[1 of 5 SMS, 2 of 3 MMS, 3 of 3 CALLLOG]")
    }

    /** AC-1 (b): the first of two MMS is refused. */
    @Test
    fun firstMmsRefused_theCallIsBackedUp_andTheSecondMmsIsNotOffered() {
        oneMms(); mms.add(D / 1000 + 180, null, null, type = SmsFixture.SENT); oneCall()
        server.onAppend(GO_AHEAD, "$TAG NO [OVERQUOTA] Mailbox is full")
        val ended = backup(BackupType.MANUAL)
        assertWithMessage("on the server after a backup whose first MMS was refused").that(held()).isEqualTo("[CALLLOG+300]")
        assertWithMessage("offered to the server by a backup whose first MMS was refused").that(offered()).isEqualTo("[MMS+120, CALLLOG+300]")
        assertWithMessage("end of a backup whose first MMS was refused").that(ended).isEqualTo("failure(message_refused)")
        assertWithMessage("what a backup left whose first MMS was refused").that(left())
            .isEqualTo("SMS none; MMS none; CALLLOG D+300; 0 recorded; marked [MMS]")
    }

    /** AC-1 (c), a guard: the calls are the last kind, so the run ends at the refusal as it did before. */
    @Test
    fun firstCallRefused_theSmsIsStored_andTheSecondCallIsNotOffered() {
        harness.sms.add(D, PHONE, "sms 0"); oneCall(); calls.add(D + 360_000, PHONE, null, type = CallLog.Calls.INCOMING_TYPE)
        server.onAppend(*ACCEPTED.toTypedArray())
        server.onAppend(GO_AHEAD, "$TAG NO [OVERQUOTA] Mailbox is full")
        backup(BackupType.MANUAL)
        assertWithMessage("on the server after a backup whose first call was refused").that(held()).isEqualTo("[SMS+0]")
        assertWithMessage("offered to the server by a backup whose first call was refused").that(offered()).isEqualTo("[SMS+0, CALLLOG+300]")
        assertWithMessage("watermarks and record after a backup whose first call was refused").that(left().substringBefore("; marked"))
            .isEqualTo("SMS D+0; MMS none; CALLLOG none; 1 recorded")
    }

    /** AC-1 (d): a full mailbox refuses one message of each kind. */
    @Test
    fun everyKindRefused_threeAppends_nothingStored() {
        harness.sms.add(D, PHONE, "sms 0"); oneMms(); oneCall()
        repeat(3) { server.onAppend(GO_AHEAD, "$TAG NO [OVERQUOTA] Mailbox is full") }
        val ended = backup(BackupType.MANUAL)
        assertWithMessage("offered to the server when the mailbox is full").that(offered()).isEqualTo("[SMS+0, MMS+120, CALLLOG+300]")
        assertWithMessage("on the server when the mailbox is full").that(held()).isEqualTo("[]")
        assertWithMessage("end of the backup when the mailbox is full").that(ended).isEqualTo("failure(message_refused)")
        assertWithMessage("what the backup left when the mailbox is full").that(left())
            .isEqualTo("SMS none; MMS none; CALLLOG none; 0 recorded; marked [SMS, MMS, CALLLOG]")
    }

    /** AC-1 (e): a refusal that comes instead of the go-ahead does the same; the message's text is then never sent. */
    @Test
    fun refusalWithoutTheGoAhead_doesTheSame() {
        threeSms(); oneMms(); oneCall()
        server.onAppend(*ACCEPTED.toTypedArray())
        server.onAppend("$TAG NO [OVERQUOTA] Mailbox is full")
        val ended = backup(BackupType.MANUAL)
        assertWithMessage("on the server after a refusal without the go-ahead").that(held()).isEqualTo("[SMS+0, MMS+120, CALLLOG+300]")
        assertWithMessage("APPEND commands of a backup with a refusal without the go-ahead").that(server.commandsNamed("APPEND").size).isEqualTo(4)
        assertWithMessage("end of a backup with a refusal without the go-ahead").that(ended).isEqualTo("failure(message_refused)")
        assertWithMessage("what a backup with a refusal without the go-ahead left").that(left())
            .isEqualTo("SMS D+0; MMS D+120; CALLLOG D+300; 1 recorded; marked [SMS]")
    }

    /** AC-4 (e), (g): the next backup offers the held-back SMS, and nothing a second time; when the server takes them, no mark is left. */
    @Test
    fun nextBackup_takesTheHeldBackSms_andNothingTwice() {
        threeSms(); oneMms(); oneCall()
        server.onAppend(*ACCEPTED.toTypedArray())
        server.onAppend(GO_AHEAD, "$TAG NO [OVERQUOTA] Mailbox is full")
        backup(BackupType.MANUAL)
        val before = server.receivedAs.size
        val ended = backup(BackupType.REGULAR)
        assertWithMessage("offered to the server by the next backup").that(offered(from = before)).isEqualTo("[SMS+1, SMS+2]")
        assertWithMessage("end of the next backup").that(ended).isEqualTo("success")
        assertWithMessage("what the next backup left").that(left()).isEqualTo("SMS D+2; MMS D+120; CALLLOG D+300; 3 recorded; marked []")
    }

    // ---- AC-3: only a refusal lets the run go on --------------------------------------------------------------

    /** Row 1, and AC-4 (h): a connection that ends during the first SMS ends the run with a retry, in a manual backup too. */
    @Test
    fun connectionEndsDuringTheFirstSms_isARetry_andNoOtherKindIsOffered() {
        harness.sms.add(D, PHONE, "sms 0"); oneMms()
        server.onAppend(GO_AHEAD, CLOSE)
        assertWithMessage("a backup whose connection ended during its first SMS").that(backup(BackupType.MANUAL) + " " + offered() + " " + left())
            .isEqualTo("retry [SMS+0] SMS none; MMS none; CALLLOG none; 0 recorded; marked []")
    }

    /** Row 2: the SMS is stored, but the search for its id is refused. That is no refusal of the message. */
    @Test
    fun searchRefusedAfterTheOk_isARetry_andNoOtherKindIsOffered() {
        harness.sms.add(D, PHONE, "sms 0"); oneMms()
        server.onAppend(GO_AHEAD, "$TAG OK stored")
        server.searchReply = "NO Search is off"
        assertWithMessage("a backup whose search after the OK was refused").that(backup(BackupType.MANUAL) + " " + offered() + " " + left())
            .isEqualTo("retry [SMS+0] SMS none; MMS none; CALLLOG none; 0 recorded; marked []")
    }

    /** Row 3: a reply that cannot be read fails the backup at once, as before. */
    @Test
    fun replyThatCannotBeRead_failsAtOnce_andNoOtherKindIsOffered() {
        harness.sms.add(D, PHONE, "sms 0"); oneMms()
        server.onAppend(GO_AHEAD, "* 99999999999 EXISTS")
        val ended = backup(BackupType.MANUAL)
        assertWithMessage("a backup whose reply could not be read").that(ended.substringBefore('(') + " " + offered() + " " + left())
            .isEqualTo("failure [SMS+0] SMS none; MMS none; CALLLOG none; 0 recorded; marked []")
    }

    /** Row 4: a folder the server refuses to open ends the run with a retry; a refused SELECT is no refused message. */
    @Test
    fun folderThatCannotBeOpened_isARetry_andNothingIsOffered() {
        harness.sms.add(D, PHONE, "sms 0"); oneMms()
        server.selectReply = "NO Folder is locked"
        assertWithMessage("a backup whose folder could not be opened")
            .that(backup(BackupType.MANUAL) + " " + server.commandsNamed("APPEND").size + " APPEND; " + left())
            .isEqualTo("retry 0 APPEND; SMS none; MMS none; CALLLOG none; 0 recorded; marked []")
    }

    /** Row 5, and AC-4 (h), ruling 196: after a refused SMS the connection ends during the first MMS. The error decides. */
    @Test
    fun smsRefused_thenTheConnectionEndsDuringTheFirstMms_isARetry_andNoCallIsOffered() {
        harness.sms.add(D, PHONE, "sms 0"); oneMms(); oneCall()
        server.onAppend(GO_AHEAD, "$TAG NO [OVERQUOTA] Mailbox is full")
        server.onAppend(GO_AHEAD, CLOSE)
        assertWithMessage("a backup with a refused SMS whose connection then ended during its first MMS")
            .that(backup(BackupType.MANUAL) + " " + offered() + " " + left())
            .isEqualTo("retry [SMS+0, MMS+120] SMS none; MMS none; CALLLOG none; 0 recorded; marked [SMS]")
    }

    // ---- Helpers ----------------------------------------------------------------------------------------------

    private fun threeSms() { for (n in 0L..2L) harness.sms.add(D + n * 1000, PHONE, "sms $n") }
    private fun oneMms() { mms.add(D / 1000 + 120, null, null, type = SmsFixture.SENT) }
    private fun oneCall() { calls.add(D + 300_000, PHONE, null, type = CallLog.Calls.INCOMING_TYPE) }

    /** The attempt of the last [backup], for what it published. */
    private lateinit var last: RefusedTestAttempt

    /** One attempt (attempt 0) of a backup of [type] over a transport of its own, and how it ended. */
    private fun backup(type: BackupType): String {
        last = RefusedTestAttempt(harness, type, 0, K9MailTransport(context, MailTransportConfig(server.uri, TlsTrustPolicy.SYSTEM_VALIDATED)))
        return last.run()
    }

    /** The messages the server has stored. */
    private fun held() = server.storedAs.map(::named).toString()

    /** The messages whose text the server has received, from the [from]th on. */
    private fun offered(from: Int = 0) = server.receivedAs.drop(from).map(::named).toString()

    /** "SMS 1700000002000" is "SMS+2"; the date of an MMS is in seconds. */
    private fun named(message: String): String {
        val (kind, date) = message.split(' ')
        return kind + "+" + if (kind == "MMS") date.toLong() - D / 1000 else (date.toLong() - D) / 1000
    }

    /** The watermark of each kind as seconds after D, the entries of the SMS record, and the marks. */
    private fun left(): String {
        val prefs = harness.dataTypePreferences
        val watermarks = DataType.values().joinToString("; ") { type ->
            val date = prefs.getMaxSyncedDate(type)
            "$type " + if (date < 0) "none" else "D+${(date - D) / 1000}"
        }
        return "$watermarks; ${prefs.getSmsBackupRecord().size} recorded; marked ${prefs.refused}"
    }

    private companion object {
        const val D = SmsFixture.D
        const val PHONE = "+15550880002"
    }
}
