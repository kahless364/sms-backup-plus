package com.zegoggles.smssync.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import android.util.Log
import androidx.preference.PreferenceManager
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.testing.TestListenableWorkerBuilder
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.App
import com.zegoggles.smssync.contacts.ContactAccessor
import com.zegoggles.smssync.di.MailTransportFactory
import com.zegoggles.smssync.mail.DataType
import com.zegoggles.smssync.mail.transport.MailTransport
import com.zegoggles.smssync.preferences.AuthPreferences
import com.zegoggles.smssync.preferences.DataTypePreferences
import com.zegoggles.smssync.preferences.Preferences
import java.text.DateFormat
import java.util.Date
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import org.mockito.Mockito
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowLog

/**
 * U-089: a phone with one SMS that is not backed up yet, a mail server that takes it or refuses it, a clock that
 * the test sets, and what the tests read: the notifications that are shown and what the app has stored.
 *
 * Times are given in milliseconds after [T]. Auto backup is on. Only SMS are switched on, so an attempt whose SMS
 * the server refuses has gone through no kind. The worker is the real BackupWorker, run as WorkManager would start
 * it; the transport is story U-088's double. Every attempt runs on the test's thread inside the limit of
 * [FailureTestAttempt], and none is started inside another one: no test can hang.
 */
internal class FailureTestBench(val context: Context) {
    val harness = LateSmsHarness(context)
    val store: DataTypePreferences get() = harness.dataTypePreferences
    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    val mms: ProviderDouble = harness.registerMms()
    val calls: ProviderDouble
    private var smsAdded = 0
    private val timesOfAttempts = sortedSetOf<Long>()

    init {
        registerProvider(context, "mms", MmsWithAddressAndText(mms, PHONE))
        calls = harness.registerCallLog()
        store.setBackupEnabled(false, DataType.MMS)
        setAutoBackup(true)
        addSms()
        ShadowLog.clear()
    }

    fun setAutoBackup(on: Boolean) {
        PreferenceManager.getDefaultSharedPreferences(context).edit().putBoolean("enable_auto_sync", on).commit()
    }

    fun enable(vararg kinds: DataType) = kinds.forEach { store.setBackupEnabled(true, it) }

    fun disable(vararg kinds: DataType) = kinds.forEach { store.setBackupEnabled(false, it) }

    /** One more SMS on the phone, a second later than the one before. */
    fun addSms(): Long = harness.sms.add(SmsFixture.D + 1000L * smsAdded++, PHONE, BODY)

    // ---- attempts ---------------------------------------------------------------------------------------------

    /** A mail server that refuses every SMS with the words [REFUSAL]. */
    fun refusing() = RefusingTestTransport().apply { refuse[DataType.SMS] = REFUSAL }

    /** A mail server that takes everything. */
    fun accepting() = RefusingTestTransport()

    /** One attempt of [type] with the attempt number [number], at the time [at] after T. */
    fun attempt(type: BackupType, at: Long, number: Int, transport: MailTransport,
                workerContext: Context = context, sharedPreferences: SharedPreferences? = null): FailureTestAttempt {
        timesOfAttempts.add(T + at)
        return FailureTestAttempt(this, type, number, T + at, transport, workerContext, sharedPreferences)
    }

    /** An attempt whose SMS the server refuses and that will be retried: attempt 1, whatever was refused before. */
    fun fails(at: Long, type: BackupType = BackupType.REGULAR): String = ended("retry", attempt(type, at, 1, refusing()))

    /** An attempt whose SMS the server refuses and that gives up: attempt 4, where the retry cap allows no retry. */
    fun givesUp(at: Long, type: BackupType = BackupType.REGULAR): String = ended(GAVE_UP, attempt(type, at, 4, refusing()))

    /** A backup that the server takes. Afterwards the phone gets a new SMS, so that a later attempt has one to fail on. */
    fun completes(at: Long, type: BackupType = BackupType.REGULAR): String =
        ended("success", attempt(type, at, 0, accepting())).also { addSms() }

    /** A first failure at T and an attempt that gives up at T+25h, a day and an hour later: the notification is shown. */
    fun aDayOfFailures() {
        fails(0)
        givesUp(25 * HOUR)
        assertWithMessage("what is shown after a day of failures").that(shown()).isEqualTo("$TITLE @T+25h")
    }

    /** Runs [attempt]. Another end than [end] is the fixture's fault, not the notice's: the result of an attempt is the same in every state of this story. */
    fun ended(end: String, attempt: FailureTestAttempt): String =
        attempt.run().also { check(it == end) { "fixture: the attempt ended with $it, not with $end" } }

    // ---- what is shown ----------------------------------------------------------------------------------------

    /** The notifications that are shown, in the order of their ids (0 to 9 are looked at; any other counts as "more"). */
    fun active(): List<Notification> = IDS.mapNotNull { shadowOf(manager).getNotification(it) }

    fun ids(): String = IDS.filter { shadowOf(manager).getNotification(it) != null }.toString() +
        if (shadowOf(manager).size() > active().size) " and more" else ""

    /** "none", or each shown notification as "<title> @<its time>". */
    fun shown(): String = active().joinToString(" & ") { "${title(it)} @${label(it.`when`)}" }.ifEmpty { "none" } +
        if (shadowOf(manager).size() > active().size) " and more" else ""

    /**
     * Title and text of the one notification, and the text of the opened notification where that is another one.
     * A time that is written as the notification writes the time of one of the attempts is given as "<T+25h>".
     */
    fun texts(): String {
        val one = active().singleOrNull() ?: return shown()
        val text = named(one.extras.getCharSequence(Notification.EXTRA_TEXT))
        val opened = named(one.extras.getCharSequence(Notification.EXTRA_BIG_TEXT))
        return "${title(one)} | $text" + if (opened == text) "" else " | opened: $opened"
    }

    /** [text] with each time of an attempt, written in the phone's format (medium date, short time), replaced by its name. */
    private fun named(text: CharSequence?): String? = timesOfAttempts.fold(text?.toString()) { soFar, time ->
        soFar?.replace(DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(time)), "<${label(time)}>")
    }

    /** What a lock screen that hides private content is given. */
    fun lockScreen(): String {
        val one = active().singleOrNull() ?: return shown()
        val visibility = when (one.visibility) {
            Notification.VISIBILITY_PRIVATE -> "private"
            Notification.VISIBILITY_PUBLIC -> "public"
            else -> "secret"
        }
        val inItsPlace = one.publicVersion?.let { "${title(it)} | ${named(it.extras.getCharSequence(Notification.EXTRA_TEXT))}" } ?: "none"
        return "visibility=$visibility in its place=$inItsPlace"
    }

    /** What a tap on the one notification opens. */
    fun tap(): String {
        val one = active().singleOrNull() ?: return shown()
        val pending = one.contentIntent ?: return "nothing"
        val intent = shadowOf(pending).savedIntent
        val target = if (shadowOf(pending).isActivity) intent.component?.className else "no activity"
        return "activity=$target immutable=${shadowOf(pending).isImmutable} action=${intent.action} extras=${intent.extras?.keySet()}"
    }

    /** Whether a tap removes the one notification. */
    fun goesAtATap(): String = active().singleOrNull()?.let { "${it.flags and Notification.FLAG_AUTO_CANCEL != 0}" } ?: shown()

    /** The ids that are shown and, of the one notification, its channel and two of its flags: "ongoing" and "alert once". */
    fun form(): String {
        val one = active().singleOrNull() ?: return "ids=${ids()}"
        return "ids=${ids()} channel=${one.channelId} ongoing=${one.flags and Notification.FLAG_ONGOING_EVENT != 0}" +
            " alertsOnce=${one.flags and Notification.FLAG_ONLY_ALERT_ONCE != 0}"
    }

    /** Everything a notification says, its version for a locked screen included: every extra with its value, and the ticker. */
    @Suppress("DEPRECATION")   // Bundle.get: the values are of any type, and only their text is wanted
    fun everything(): String = active().flatMap { listOfNotNull(it, it.publicVersion) }.joinToString(" ") { n ->
        n.extras.keySet().sorted().joinToString(" ") { key -> "$key=${n.extras.get(key)}" } + " ticker=${n.tickerText}"
    }

    /** The owner swipes every notification away. */
    fun swipeAway() = manager.cancelAll()

    fun allowNotifications(allowed: Boolean) = shadowOf(manager).setNotificationsEnabled(allowed)

    /** Gives the app's channel the importance "none", which is what the check of "may post" reads as blocked. */
    fun blockTheChannel() {
        manager.createNotificationChannel(NotificationChannel(App.CHANNEL_ID, "default", NotificationManager.IMPORTANCE_NONE))
        check(manager.getNotificationChannel(App.CHANNEL_ID)?.importance == NotificationManager.IMPORTANCE_NONE) {
            "fixture: the channel is not blocked"
        }
    }

    // ---- what is stored ---------------------------------------------------------------------------------------

    fun stretch(): String = "since=${label(store.failingSince)} told=${store.isFailureNotified}"

    fun state(): String = "shown=${shown()} ${stretch()}"

    /** The stored time of each kind. */
    fun times(): String = DataType.values().joinToString(" ") { "${it.name}=${label(store.getGoneThroughAt(it))}" }

    /** The warnings of the app whose text begins with [beginning]. */
    fun warnings(beginning: String): Int = workerLogs(Log.WARN).count { it.msg?.startsWith(beginning) == true }

    companion object {
        /** The time of the first failure in most tests: 2027-01-15 08:00 UTC. */
        const val T = 1_800_000_000_000L
        const val MINUTE = 60_000L
        const val HOUR = 60 * MINUTE
        const val DAY = 24 * HOUR
        const val TITLE = "Automatic backups are failing"
        const val WHAT_TO_DO = "Open the app and tap Backup to try it."
        const val GAVE_UP = "failure(message_refused)"
        const val PHONE = "+15550890001"
        const val BODY = "u089 body kiwi"
        const val REFUSAL = "Mailbox is full u089"
        const val NOT_ALLOWED = "BackupWorker: automatic backups have failed for a day, but the app may not post notifications"
        const val POST_REFUSED = "BackupWorker: automatic backups have failed for a day, but the notification was refused"
        const val NOTICE_FAILED = "BackupWorker: the count of failed automatic backups, or its notification, failed"
        private val IDS = 0..9

        fun title(notification: Notification): String? = notification.extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()

        /** A time as the tests name it: "none", "T+24h", "T+23h59m", "T-10h". */
        fun label(time: Long): String {
            if (time == DataTypePreferences.NO_TIME) return "none"
            val minutes = (time - T) / MINUTE
            val hours = Math.abs(minutes) / 60
            val rest = Math.abs(minutes) % 60
            return "T" + (if (minutes < 0) "-" else "+") + "${hours}h" + (if (rest != 0L) "${rest}m" else "")
        }
    }
}

/**
 * U-089: one attempt of BackupWorker as WorkManager would start it (its type as a tag, its attempt number), on the
 * caller's thread, with [time] on the worker's clock. It ends within six times TURN_LIMIT_MS or fails the test by
 * name. Only the worker itself is given [workerContext]; everything else gets the context WorkManager hands over.
 */
internal class FailureTestAttempt(
    private val bench: FailureTestBench,
    private val type: BackupType,
    private val number: Int,
    private val time: Long,
    val transport: MailTransport,
    private val workerContext: Context,
    private val sharedPreferences: SharedPreferences?
) {
    private val run = RetryCapRun()

    /** Cancels the attempt's job; for a transport's callback, which runs inside the attempt. */
    fun cancel() = run.job.cancel()

    /** Runs the attempt to its end: "success", "retry", "failure(<reason>)" or "cancelled". */
    fun run(): String {
        val factory = object : WorkerFactory() {
            override fun createWorker(appContext: Context, workerClassName: String,
                                      workerParameters: WorkerParameters): ListenableWorker? {
                if (workerClassName != BackupWorker::class.java.name) return null
                val prefs = if (sharedPreferences != null) Preferences(appContext, sharedPreferences) else Preferences(appContext)
                val authPrefs = AuthPreferences(appContext)
                return BackupWorker(workerContext, workerParameters, prefs, authPrefs, MailTransportFactory { transport },
                    ContactAccessor(), WorkerEngineFactory(appContext, prefs, authPrefs))
            }
        }
        val worker = TestListenableWorkerBuilder<BackupWorker>(bench.context)
            .setWorkerFactory(factory)
            .setTags(listOf(BackupWorker::class.java.name, type.name))
            .setRunAttemptCount(number)
            .build()
        worker.now = { time }
        runBlocking {
            withTimeoutOrNull(6 * TURN_LIMIT_MS) { runToEnd(run, worker) }
                ?: throw AssertionError("the $type attempt has not ended within ${6 * TURN_LIMIT_MS} ms")
        }
        return run.end
    }
}

/** U-089: the app's context with a notification manager that allows notifications and then takes none: posting throws [error]. */
internal class PostingFailsTestContext(base: Context, error: RuntimeException) : ContextWrapper(base) {
    private val takesNone: NotificationManager = Mockito.mock(NotificationManager::class.java).also {
        Mockito.doReturn(true).`when`(it).areNotificationsEnabled()
        Mockito.doThrow(error).`when`(it).notify(Mockito.isNull(), Mockito.anyInt(), Mockito.any())
    }

    override fun getSystemService(name: String): Any? =
        if (name == Context.NOTIFICATION_SERVICE) takesNone else super.getSystemService(name)
}
