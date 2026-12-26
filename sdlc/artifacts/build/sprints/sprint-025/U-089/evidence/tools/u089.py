"""U-089: the tests, the version that does nothing, the rule, the notification, the injections and the verdict on a run.
From the repository root:
  python -B -I -X utf8 u089.py state start|tests|stub|rule|final   blobs of all files, nothing written
  python -B -I -X utf8 u089.py tests <plan.md>      F-2 to F-5 written from the plan: the bench and the three test classes
  python -B -I -X utf8 u089.py stub <plan.md>       F-1 written from the plan, the edits N: the store, the clock, a class that does nothing, the texts
  python -B -I -X utf8 u089.py rule                 the edits R: the one place in doWork, the rule, the switch-off, Reset (AC-1 to AC-3)
  python -B -I -X utf8 u089.py notification         the edits T: the text, the times, the form, "not allowed" (AC-4 to AC-6)
  python -B -I -X utf8 u089.py pristine <WORK>      copies of the main files of the complete change
  python -B -I -X utf8 u089.py inject <WORK> <id>   one fault, only on the complete change
  python -B -I -X utf8 u089.py restore <WORK>       the pristine copies back
  python -B -I -X utf8 u089.py classes <run>        the --tests arguments of a run
  python -B -I -X utf8 u089.py judge <run> <test-results-dir> <Gradle's log>   exit 0: matches; 1: does not; 2: a whole-suite run whose only failure is the known timing fault
  python -B -I -X utf8 u089.py totals <test-results-dir>   the sums and one line for each class
  python -B -I -X utf8 u089.py known <test-results-dir>    the failed tests of a whole-suite run, and whether the only one is the known timing fault
  python -B -I -X utf8 u089.py cover <jacoco.xml>   the LINE counters of the packages, and the missed lines of the changed files with their text
  python -B -I -X utf8 u089.py newmissed <cover of I0> <cover of the end>
Texts are compared with LF; a file keeps the line ends it has. A blob is what Git would store."""
import glob, hashlib, os, re, sys
import xml.etree.ElementTree as ET

MAIN = 'app/src/main/java/com/zegoggles/smssync/'
BW = MAIN + 'service/BackupWorker.kt'
NOTICE = MAIN + 'service/BackupFailureNotice.kt'
DTP = MAIN + 'preferences/DataTypePreferences.java'
APP = MAIN + 'App.java'
STRINGS = 'app/src/main/res/values/strings.xml'
TEST = 'app/src/test/java/com/zegoggles/smssync/'
BENCH = TEST + 'service/BackupFailureTestBench.kt'
COUNT_TEST = TEST + 'service/BackupFailureCountTest.kt'
NOTIFICATION_TEST = TEST + 'service/BackupFailureNotificationTest.kt'
APP_TEST = TEST + 'FailureNoticeSwitchOffTest.kt'

# ---- N: the version that does nothing. The store, the clock, the texts; a class whose two functions are empty ------
STORE = r'''    // -------------------------------------------------------------------------
    // U-089: what BackupFailureNotice keeps in this preferences file. A stretch of failed automatic
    // backups has two keys: its time, which BackupFailureNotice stores at a failure, and a note that
    // its notification has been posted. setFailureNotified writes the note only if the time is
    // stored, and each of the three functions that remove the time removes the note in the same
    // write. Each kind has one more key: a time that BackupFailureNotice stores for the kinds an
    // attempt went through. The times are longs, in milliseconds as the worker's clock gives them.
    // The functions below store and forget; BackupFailureNotice decides.
    // -------------------------------------------------------------------------

    /** What a getter of a time answers when none is stored. */
    public static final long NO_TIME = -1L;

    private static final String FAILING_SINCE_KEY = "auto_backup_failing_since";
    private static final String FAILURE_NOTIFIED_KEY = "auto_backup_failure_notified";
    private static final String GONE_THROUGH_AT_KEY_PREFIX = "backup_gone_through_at_";

    private static String goneThroughAtKey(DataType dataType) {
        return GONE_THROUGH_AT_KEY_PREFIX + dataType.name();
    }

    /** @return the stored time of the stretch ({@link #setFailingSince}), or {@link #NO_TIME} */
    public long getFailingSince() {
        return sharedPreferences.getLong(FAILING_SINCE_KEY, NO_TIME);
    }

    /** Stores the stretch's time, with a commit(). The note is left as it is. */
    public boolean setFailingSince(long time) {
        return sharedPreferences.edit().putLong(FAILING_SINCE_KEY, time).commit();
    }

    /** @return whether the note is stored ({@link #setFailureNotified}) */
    public boolean isFailureNotified() {
        return sharedPreferences.getBoolean(FAILURE_NOTIFIED_KEY, false);
    }

    /**
     * Notes, with a commit(), that the stored stretch has had its notification. The look for the stretch
     * and the write are one step under the record's lock, which {@link #clearLastSyncData} holds too.
     *
     * @return true when the note was written; false when no stretch is stored (nothing is written then)
     *         or when the commit failed
     */
    public boolean setFailureNotified() {
        synchronized (SMS_RECORD_LOCK) {
            return sharedPreferences.contains(FAILING_SINCE_KEY)
                && sharedPreferences.edit().putBoolean(FAILURE_NOTIFIED_KEY, true).commit();
        }
    }

    private boolean hasFailureStretch() {
        return sharedPreferences.contains(FAILING_SINCE_KEY) || sharedPreferences.contains(FAILURE_NOTIFIED_KEY);
    }

    /** Forgets the stretch and its note in one commit(). Writes nothing when neither is stored. */
    public void clearFailureStretch() {
        if (hasFailureStretch()) {
            sharedPreferences.edit().remove(FAILING_SINCE_KEY).remove(FAILURE_NOTIFIED_KEY).commit();
        }
    }

    /**
     * The same with apply(), for the main thread: both are gone for this process at once, and the file is
     * written later. A process that ends before that write keeps both in the file.
     */
    public void clearFailureStretchLater() {
        if (hasFailureStretch()) {
            sharedPreferences.edit().remove(FAILING_SINCE_KEY).remove(FAILURE_NOTIFIED_KEY).apply();
        }
    }

    /** @return the time that {@link #setGoneThroughAt} stored for {@code dataType}, or {@link #NO_TIME} */
    public long getGoneThroughAt(@NonNull DataType dataType) {
        return sharedPreferences.getLong(goneThroughAtKey(dataType), NO_TIME);
    }

    /** Stores {@code time} for each of these kinds in one commit(). Writes nothing for an empty set. */
    public void setGoneThroughAt(@NonNull Set<DataType> dataTypes, long time) {
        if (dataTypes.isEmpty()) return;
        final SharedPreferences.Editor editor = sharedPreferences.edit();
        for (DataType type : dataTypes) {
            editor.putLong(goneThroughAtKey(type), time);
        }
        editor.commit();
    }

'''
CLOCK = r'''    /**
     * U-089 (IC-4): the clock of the count of failed automatic backups: the system's time of day in milliseconds,
     * unless a test sets another. doWork reads it once, when it hands the attempt to BackupFailureNotice.
     */
    @androidx.annotation.VisibleForTesting(otherwise = androidx.annotation.VisibleForTesting.PRIVATE)
    internal var now: () -> Long = System::currentTimeMillis

'''
TEXTS = r'''  <string name="notification_auto_backup_failing_title">Automatic backups are failing</string>
  <string name="notification_auto_backup_failing_last">Last complete backup: <xliff:g id="kinds_with_times">%1$s</xliff:g>.</string>
  <string name="notification_auto_backup_failing_not_known">not known</string>
  <string name="notification_auto_backup_failing_action">Open the app and tap Backup to try it.</string>
'''
ATTEMPT_FIELD = '    internal val attempt = BackupAttempt()\n\n'
LOGIN_ERROR_TEXT = '  <string name="notification_auth_failure">SMSBackup+ login error</string>\n'
N_EDITS = [
    (BW, ATTEMPT_FIELD + '    override suspend fun doWork(): Result {\n', ATTEMPT_FIELD + CLOCK + '    override suspend fun doWork(): Result {\n'),
    (DTP, '    public long getMostRecentSyncedDate() {\n', STORE + '    public long getMostRecentSyncedDate() {\n'),
    (STRINGS, LOGIN_ERROR_TEXT, LOGIN_ERROR_TEXT + TEXTS),
]

# ---- R: the rule (AC-1 to AC-3) ---------------------------------------------------------------------------------
ATTEMPT_DOC_OLD = r'''     * U-088 (IC-5): what this attempt did, in the app's own words. Read it when doWork has returned a result
     * (story U-089 does); WorkManager's Result is not asked.
'''
ATTEMPT_DOC = r'''     * U-088 (IC-5): what this attempt did, in the app's own words. It is final when the run has its result;
     * doWork then hands it to BackupFailureNotice (U-089), if the run's job is active. Of WorkManager's Result
     * doWork asks one thing: whether it is a retry.
'''
DO_WORK_OLD = r'''    override suspend fun doWork(): Result {
        // U-075 (BUG-029): the type is inferred first, and only a run the user started from the
'''
IF_ACTIVE = '        if (currentCoroutineContext().isActive) {\n'
ENDED = '            BackupFailureNotice(applicationContext, preferences).attemptEnded(backupType, attempt, result == Result.retry(), now())\n'
PLACE = IF_ACTIVE + ENDED + '        }\n'
DO_WORK_HEAD = r'''    override suspend fun doWork(): Result {
        val backupType = inferBackupType()
        val result = resultOf(backupType)
        // U-089 (IC-1): every result that doWork returns comes past here, whichever line of resultOf returned it:
        // a success, a retry, a failure, the failure of the broad catch, and both ends because auto backup is off.
        // No turn of BackupTurn is held here. A run that ends by throwing, as a cancelled one does, does not come
        // here. A result that is returned while the run's job is cancelled is not handed on either, a success no
        // more than a failure (CNTR-MODERNIZATION-004 v9, Error Handling: WorkManager does not apply the result
        // of a stopped run).
'''
RESULT_OF = r'''        return result
    }

    /** The run from its foreground request to its result: what doWork did before U-089, with the type handed in. */
    private suspend fun resultOf(backupType: BackupType): Result {
        // U-075 (BUG-029): the type is inferred first (by doWork), and only a run the user started from the
'''
DO_WORK = DO_WORK_HEAD + PLACE + RESULT_OF
INFER_OLD = r'''        // (WorkerForeground.kt). The notification itself is unchanged (App.CHANNEL_ID, id 1, dataSync).
        val backupType = inferBackupType()
        if (!backupType.isBackground()) {
'''
INFER = r'''        // (WorkerForeground.kt). The notification itself is unchanged (App.CHANNEL_ID, id 1, dataSync).
        if (!backupType.isBackground()) {
'''
LOOP_DOC_OLD = r'''     * k-9 append returned normally (no exception). If [openFolder] or [appendMessages] throws
     * (folder error, login error, append error, cancellation), the exception propagates out of
     * the loop before [setMaxSyncedDateAfterAppend] can be called, so the watermark is never updated for
     * the failed batch. Per-batch watermark writes are preserved (durable checkpoint behavior):
'''
LOOP_DOC = r'''     * k-9 append returned normally (no exception). If [openFolder] or [appendMessages] throws
     * (folder error, login error, append error, cancellation), [setMaxSyncedDateAfterAppend] is not
     * called, so the watermark is never updated for the failed batch; whether the exception then leaves
     * the loop is said below (U-088). Per-batch watermark writes are preserved (durable checkpoint behavior):
'''
ENDED_BODY_OLD = r'''    internal fun attemptEnded(type: BackupType, attempt: BackupAttempt, willBeRetried: Boolean, now: Long) {
    }
'''
COUNTED = '        synchronized(LOCK) { count(type, attempt, willBeRetried, now) }\n'
ENDED_BODY = '    internal fun attemptEnded(type: BackupType, attempt: BackupAttempt, willBeRetried: Boolean, now: Long) {\n' + COUNTED + '    }\n'
SWITCHED_OFF_OLD = r'''    fun autoBackupSwitchedOff() {
    }
'''
SWITCHED_OFF = r'''    fun autoBackupSwitchedOff() {
        synchronized(LOCK) {
            preferences.dataTypePreferences.clearFailureStretchLater()
            NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
        }
    }
'''
STORE_VAL = '        val store = preferences.dataTypePreferences\n'
AUTOMATIC = '        val automatic = type == BackupType.INCOMING || type == BackupType.REGULAR\n'
IF_SUCCESSFUL = '        if (attempt.successful) {\n'
IF_FAILED = '        } else if (attempt.didBackup && automatic && preferences.isAutoBackupEnabled) {\n'
FAILED_CALL = '            failed(store, gaveUp = !willBeRetried, now = now)\n'
CANCEL = '        NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)\n'
CLEAR = '        store.clearFailureStretch()\n'
IF_FIRST = '        if (since == DataTypePreferences.NO_TIME || since > now) {\n'
SINCE_NOW = '            since = now\n            store.setFailingSince(now)\n'
IF_NOT_YET = '        if (!gaveUp || now - since < DAY_MS || store.isFailureNotified) return\n'
POST_PLAIN = '        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification(now))\n'
NOTED = '        store.setFailureNotified()\n'
PLAIN_NOTIFICATION = r'''    /** The notification, so far: the fixed title, on the app's channel, with the time of the attempt. */
    private fun notification(now: Long): Notification =
        NotificationCompat.Builder(context, App.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(R.string.notification_auto_backup_failing_title))
            .setWhen(now)
            .build()

'''
RULE = r'''    private fun count(type: BackupType, attempt: BackupAttempt, willBeRetried: Boolean, now: Long) {
''' + STORE_VAL + AUTOMATIC + IF_SUCCESSFUL + r'''            completed(store)
''' + IF_FAILED + FAILED_CALL + r'''        }
    }

    /**
     * A complete backup: the stored time and the note are removed in one write, and the notification is removed,
     * whether a stretch was stored or not (DataTypePreferences.clearLastSyncData can leave one shown without a stretch).
     */
    private fun completed(store: DataTypePreferences) {
        if (store.failingSince != DataTypePreferences.NO_TIME) {
            Log.i(BackupWorker.TAG, "BackupWorker: a backup is complete; the count of failed automatic backups ends")
        }
''' + CLEAR + CANCEL + r'''    }

    /**
     * A failure: an attempt of an automatic backup that began its work and is not complete, while auto backup is on.
     * [gaveUp]: it will not be retried.
     */
    private fun failed(store: DataTypePreferences, gaveUp: Boolean, now: Long) {
        var since = store.failingSince
''' + IF_FIRST + r'''            // No stretch is stored: this failure begins one. Or the stored time lies in the future (for instance
            // because the phone's clock was set back behind the first failure): it becomes the current time, the
            // day begins anew, and the note of a posted notification stays as it is.
''' + SINCE_NOW + r'''            Log.i(BackupWorker.TAG, "BackupWorker: an automatic backup failed; the day after which the owner is told begins now")
        }
''' + IF_NOT_YET + POST_PLAIN + NOTED + r'''        Log.i(BackupWorker.TAG, "BackupWorker: automatic backups have failed for a day; the owner is told by a notification")
    }

'''
RESET_OLD = r'''                editor.remove(refusedKey(type));   // U-088: Reset and account removal forget the marks too
            }
'''
FORGET_TIMES = '                editor.remove(goneThroughAtKey(type));   // U-089: and the time that setGoneThroughAt stored for the kind\n'
FORGET_STRETCH = r'''            // U-089: and the stretch of failed automatic backups with its note. No notification is removed here.
            editor.remove(FAILING_SINCE_KEY);
            editor.remove(FAILURE_NOTIFIED_KEY);
'''
RESET = '                editor.remove(refusedKey(type));   // U-088: Reset and account removal forget the marks too\n' + FORGET_TIMES + '            }\n' + FORGET_STRETCH
RESCHEDULE_HEAD = '    private void rescheduleJobs() {\n'
OFF_OLD = r'''            scheduler.cancelWaitingAutomatic();
        }
    }
'''
OFF_CALL = '            new BackupFailureNotice(this, preferences).autoBackupSwitchedOff();\n'
OFF = r'''            scheduler.cancelWaitingAutomatic();
            // U-089 (CNTR-MODERNIZATION-004 v9, Rule 4b): while auto backup is off, each settings event that is
            // handled here also forgets the stretch of failed automatic backups and removes its notification.
''' + OFF_CALL + r'''        }
    }
'''
R_EDITS = [
    (BW, 'import kotlinx.coroutines.ensureActive\n', 'import kotlinx.coroutines.ensureActive\nimport kotlinx.coroutines.isActive\n'),
    (BW, ATTEMPT_DOC_OLD, ATTEMPT_DOC),
    (BW, DO_WORK_OLD, DO_WORK),
    (BW, INFER_OLD, INFER),
    (BW, LOOP_DOC_OLD, LOOP_DOC),
    (NOTICE, ENDED_BODY_OLD, ENDED_BODY),
    (NOTICE, SWITCHED_OFF_OLD, SWITCHED_OFF),
    (NOTICE, '    companion object {\n', RULE + PLAIN_NOTIFICATION + '    companion object {\n'),
    (DTP, RESET_OLD, RESET),
    (APP, 'import com.zegoggles.smssync.scheduler.BackupScheduler;\n',
          'import com.zegoggles.smssync.scheduler.BackupScheduler;\nimport com.zegoggles.smssync.service.BackupFailureNotice;\n'),
    (APP, OFF_OLD, OFF),
]

# ---- T: the notification (AC-4 to AC-6) --------------------------------------------------------------------------
CATCH = '        } catch (e: RuntimeException) {\n'
ENDED_SAFELY = ('    internal fun attemptEnded(type: BackupType, attempt: BackupAttempt, willBeRetried: Boolean, now: Long) {\n'
                '        try {\n    ' + COUNTED + CATCH +
                '            Log.w(BackupWorker.TAG, "BackupWorker: the count of failed automatic backups, or its notification, failed", e)\n'
                '        }\n    }\n')
DATED = '        if (!attempt.failedOtherwise && !willBeRetried) store.setGoneThroughAt(attempt.goneThrough, now)\n'
DATING = r'''        // An attempt that is complete, and one that will not be retried and failed on nothing but refusals, date
        // the kinds they went through. An attempt that did no backup went through none.
''' + DATED
IF_MAY_NOT = '        if (!mayPost(manager)) {\n'
POST = '            manager.notify(NOTIFICATION_ID, notification(now))\n'
CATCH_REFUSED = '        } catch (e: SecurityException) {\n'
POSTING = r'''        val manager = NotificationManagerCompat.from(context)
''' + IF_MAY_NOT + r'''            Log.w(BackupWorker.TAG, "BackupWorker: automatic backups have failed for a day, but the app may not post notifications")
            return
        }
        try {
''' + POST + CATCH_REFUSED + r'''            // notify threw a SecurityException after mayPost had said yes. Nothing is noted, so the next automatic
            // attempt that gives up asks again.
            Log.w(BackupWorker.TAG, "BackupWorker: automatic backups have failed for a day, but the notification was refused", e)
            return
        }
'''
ENABLED = '            manager.getNotificationChannelCompat(App.CHANNEL_ID)?.importance != NotificationManagerCompat.IMPORTANCE_NONE\n'
ARE_ENABLED = '        manager.areNotificationsEnabled() &&\n'
IMMUTABLE = '            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE\n'
TITLE_ALONE = r'''        val titleAlone = NotificationCompat.Builder(context, App.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .build()
'''
AUTO_CANCEL = '            .setAutoCancel(true)\n'
ALERT_ONCE = '            .setOnlyAlertOnce(true)\n'
IF_NO_KIND = '        if (kinds.isEmpty()) return whatToDo\n'
KINDS = '        val kinds = store.enabled()\n'
WHOLE_TEXT = '        return context.getString(R.string.notification_auto_backup_failing_last, times) + " " + whatToDo\n'
NOTIFICATION = r'''    /**
     * Asks the platform two things: whether the app's notifications are enabled, and whether the app's channel has
     * another importance than "none". A channel that the platform does not know counts as not blocked; before
     * Android 8 it knows none.
     */
    private fun mayPost(manager: NotificationManagerCompat): Boolean =
''' + ARE_ENABLED + ENABLED + r'''
    /**
     * The notification: the fixed title; the text of [text], also as the big text; a content intent for
     * MainActivity, immutable, without an action and without extras; auto-cancel; private visibility, with a
     * public version that has the title and the icon alone; "alert once"; and [now] as its time.
     */
    private fun notification(now: Long): Notification {
        val title = context.getString(R.string.notification_auto_backup_failing_title)
        val text = text()
        val opensTheApp = PendingIntent.getActivity(
            context, 0, Intent(context, MainActivity::class.java),
''' + IMMUTABLE + r'''        )
''' + TITLE_ALONE + r'''        return NotificationCompat.Builder(context, App.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(opensTheApp)
''' + AUTO_CANCEL + ALERT_ONCE + r'''            .setWhen(now)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setPublicVersion(titleAlone)
            .build()
    }

    /**
     * The kinds that are enabled now, in the order of DataType, each with its stored time
     * (DataTypePreferences.getGoneThroughAt; the default locale's medium date and short time) or "not known"; then
     * what the owner can do. With no kind enabled, only the latter. It is made of the kinds' names, those times and
     * three fixed texts, and of nothing else.
     */
    private fun text(): String {
''' + STORE_VAL + r'''        val whatToDo = context.getString(R.string.notification_auto_backup_failing_action)
''' + KINDS + IF_NO_KIND + r'''        val format = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
        val times = kinds.joinToString(", ") { kind ->
            val at = store.getGoneThroughAt(kind)
            val time = if (at == DataTypePreferences.NO_TIME) {
                context.getString(R.string.notification_auto_backup_failing_not_known)
            } else {
                format.format(Date(at))
            }
            context.getString(kind.resId) + " " + time
        }
''' + WHOLE_TEXT + r'''    }

'''
T_EDITS = [
    (NOTICE, ENDED_BODY, ENDED_SAFELY),
    (NOTICE, STORE_VAL + AUTOMATIC, STORE_VAL + DATING + AUTOMATIC),
    (NOTICE, POST_PLAIN, POSTING),
    (NOTICE, PLAIN_NOTIFICATION, NOTIFICATION),
]

# ---- the blobs of every state ---------------------------------------------------------------------------------------
BLOBS = {
    'start': {
        'app/src/main/java/com/zegoggles/smssync/App.java': 'fdad0ea2dabab19d5a464815c9ece6dad90110ef',
        'app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java': 'db5f8ed66aee8e486521a228c34d13d9b94930ad',
        'app/src/main/java/com/zegoggles/smssync/service/BackupFailureNotice.kt': 'absent',
        'app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt': '7837821def851295e4c10972c40d89da44d0256f',
        'app/src/main/res/values/strings.xml': '958f55f33199976a8fd80dec4aee18af0599c516',
        'app/src/test/java/com/zegoggles/smssync/FailureNoticeSwitchOffTest.kt': 'absent',
        'app/src/test/java/com/zegoggles/smssync/service/BackupFailureCountTest.kt': 'absent',
        'app/src/test/java/com/zegoggles/smssync/service/BackupFailureNotificationTest.kt': 'absent',
        'app/src/test/java/com/zegoggles/smssync/service/BackupFailureTestBench.kt': 'absent',
    },
    'tests': {
        'app/src/main/java/com/zegoggles/smssync/App.java': 'fdad0ea2dabab19d5a464815c9ece6dad90110ef',
        'app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java': 'db5f8ed66aee8e486521a228c34d13d9b94930ad',
        'app/src/main/java/com/zegoggles/smssync/service/BackupFailureNotice.kt': 'absent',
        'app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt': '7837821def851295e4c10972c40d89da44d0256f',
        'app/src/main/res/values/strings.xml': '958f55f33199976a8fd80dec4aee18af0599c516',
        'app/src/test/java/com/zegoggles/smssync/FailureNoticeSwitchOffTest.kt': 'd894fce764a4b78f09c42f63088031d609adc888',
        'app/src/test/java/com/zegoggles/smssync/service/BackupFailureCountTest.kt': '1e3382c8aa08c1ef656080b822d4fdfcd1434c4f',
        'app/src/test/java/com/zegoggles/smssync/service/BackupFailureNotificationTest.kt': '7b6a3c6d57eb992be1f7b2b78080c5ee4219c2f4',
        'app/src/test/java/com/zegoggles/smssync/service/BackupFailureTestBench.kt': 'ee1db3dde2885373d3139e5be732c7122dd63132',
    },
    'stub': {
        'app/src/main/java/com/zegoggles/smssync/App.java': 'fdad0ea2dabab19d5a464815c9ece6dad90110ef',
        'app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java': '26519c3050526588cd32bc4847646e493d360591',
        'app/src/main/java/com/zegoggles/smssync/service/BackupFailureNotice.kt': '3f6ee1d21d4791a2cd6acd1a0f3a62221f6bf1a7',
        'app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt': '7e83e72dcd6bd0ab0d623d1c0ae54852ff200cf8',
        'app/src/main/res/values/strings.xml': '47267121b79bb3bde3b5d9358e25ae0b2e77ae01',
        'app/src/test/java/com/zegoggles/smssync/FailureNoticeSwitchOffTest.kt': 'd894fce764a4b78f09c42f63088031d609adc888',
        'app/src/test/java/com/zegoggles/smssync/service/BackupFailureCountTest.kt': '1e3382c8aa08c1ef656080b822d4fdfcd1434c4f',
        'app/src/test/java/com/zegoggles/smssync/service/BackupFailureNotificationTest.kt': '7b6a3c6d57eb992be1f7b2b78080c5ee4219c2f4',
        'app/src/test/java/com/zegoggles/smssync/service/BackupFailureTestBench.kt': 'ee1db3dde2885373d3139e5be732c7122dd63132',
    },
    'rule': {
        'app/src/main/java/com/zegoggles/smssync/App.java': 'b63726d1a278ece57c3c438da2991af6710f1b25',
        'app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java': '7fbc64748e374eef80eb2890d52c4824c7fe030c',
        'app/src/main/java/com/zegoggles/smssync/service/BackupFailureNotice.kt': 'bb50f2c08d7de8c837f7a17f82c1d6e73135d6af',
        'app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt': '1e210b04a27696862efbe773d723b06958df57c2',
        'app/src/main/res/values/strings.xml': '47267121b79bb3bde3b5d9358e25ae0b2e77ae01',
        'app/src/test/java/com/zegoggles/smssync/FailureNoticeSwitchOffTest.kt': 'd894fce764a4b78f09c42f63088031d609adc888',
        'app/src/test/java/com/zegoggles/smssync/service/BackupFailureCountTest.kt': '1e3382c8aa08c1ef656080b822d4fdfcd1434c4f',
        'app/src/test/java/com/zegoggles/smssync/service/BackupFailureNotificationTest.kt': '7b6a3c6d57eb992be1f7b2b78080c5ee4219c2f4',
        'app/src/test/java/com/zegoggles/smssync/service/BackupFailureTestBench.kt': 'ee1db3dde2885373d3139e5be732c7122dd63132',
    },
    'final': {
        'app/src/main/java/com/zegoggles/smssync/App.java': 'b63726d1a278ece57c3c438da2991af6710f1b25',
        'app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java': '7fbc64748e374eef80eb2890d52c4824c7fe030c',
        'app/src/main/java/com/zegoggles/smssync/service/BackupFailureNotice.kt': '47588ad7044ac4837a16a66f07b43149abc208cc',
        'app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt': '1e210b04a27696862efbe773d723b06958df57c2',
        'app/src/main/res/values/strings.xml': '47267121b79bb3bde3b5d9358e25ae0b2e77ae01',
        'app/src/test/java/com/zegoggles/smssync/FailureNoticeSwitchOffTest.kt': 'd894fce764a4b78f09c42f63088031d609adc888',
        'app/src/test/java/com/zegoggles/smssync/service/BackupFailureCountTest.kt': '1e3382c8aa08c1ef656080b822d4fdfcd1434c4f',
        'app/src/test/java/com/zegoggles/smssync/service/BackupFailureNotificationTest.kt': '7b6a3c6d57eb992be1f7b2b78080c5ee4219c2f4',
        'app/src/test/java/com/zegoggles/smssync/service/BackupFailureTestBench.kt': 'ee1db3dde2885373d3139e5be732c7122dd63132',
    },
}

# ---- the injections: id -> [(file, old, new), ...], each on the complete change -------------------------------------
DAY_LINE = '        private const val DAY_MS = 24 * 60 * 60 * 1000L\n'
ID_LINE = '        const val NOTIFICATION_ID = 3\n'
SINCE_KEPT = '        return sharedPreferences.edit().putLong(FAILING_SINCE_KEY, time).commit();\n'
CLEAR_COMMIT = '            sharedPreferences.edit().remove(FAILING_SINCE_KEY).remove(FAILURE_NOTIFIED_KEY).commit();\n'
NOT_ALLOWED_END = ('            Log.w(BackupWorker.TAG, "BackupWorker: automatic backups have failed for a day, but the app may not post notifications")\n'
                   '            return\n')
RESULT = '        val result = resultOf(backupType)\n'
BROAD_FAILURE = '            Result.failure(workDataOf(KEY_FAILURE_REASON to (e.message ?: "unknown")))\n'
FILE_END = '        through.addAll(queried - refusedKinds.keys)\n        failedOtherwise = false\n    }\n}\n'
FAILED_HEAD = '    private fun failed(store: DataTypePreferences, gaveUp: Boolean, now: Long) {\n        var since = store.failingSince\n'
KINDS_OF = 'com.zegoggles.smssync.mail.DataType'
INJ = {
    'M-1': [(NOTICE, IF_NOT_YET, '        if (!gaveUp || store.isFailureNotified) return\n')],
    'M-2': [(NOTICE, DAY_LINE, DAY_LINE.replace('24', '25'))],
    'M-3': [(NOTICE, IF_FIRST, '        if (since != now) {\n')],
    'M-4': [(NOTICE, IF_SUCCESSFUL, '        if (attempt.successful || attempt.goneThrough.isNotEmpty()) {\n')],
    'M-5': [(NOTICE, SINCE_NOW, '            since = ' + KINDS_OF + '.values().map { store.getGoneThroughAt(it) }.filter { it != DataTypePreferences.NO_TIME }.maxOrNull() ?: now\n'
                                '            store.setFailingSince(since)\n')],
    'M-6': [(NOTICE, NOTED, '')],
    'M-7': [(DTP, CLEAR_COMMIT, '            sharedPreferences.edit().remove(FAILING_SINCE_KEY).commit();\n')],
    'M-8': [(NOTICE, IF_NOT_YET, '        if (now - since < DAY_MS || store.isFailureNotified) return\n')],
    'M-9': [(DTP, SINCE_KEPT, '        sharedPreferences.edit().putLong(FAILING_SINCE_KEY, time).apply();\n        return true;\n')],
    'M-10': [(NOTICE, IF_FIRST, '        if (since == DataTypePreferences.NO_TIME) {\n')],
    'M-11': [(NOTICE, IF_FAILED, IF_FAILED.replace(') {', ' && attempt.refused.isNotEmpty()) {'))],
    'M-12': [(BW, RESULT, '        val result = try {\n            resultOf(backupType)\n        } catch (notSeen: NotSeenInjected) {\n            return notSeen.result\n        }\n'),
             (BW, BROAD_FAILURE, '            throw NotSeenInjected(Result.failure(workDataOf(KEY_FAILURE_REASON to (e.message ?: "unknown"))))\n'),
             (BW, FILE_END, FILE_END + '\n/** Injected (M-12): carries the broad catch\'s failure past the place in doWork. */\n'
                                       'internal class NotSeenInjected(val result: ListenableWorker.Result) : RuntimeException()\n')],
    'M-13': [(NOTICE, AUTOMATIC, AUTOMATIC.replace('REGULAR\n', 'REGULAR || type == BackupType.MANUAL\n'))],
    'M-14': [(BW, IF_ACTIVE, '        run {\n')],
    'M-15': [(NOTICE, CLEAR + CANCEL, CLEAR)],
    'M-16': [(NOTICE, IF_SUCCESSFUL, '        if (!attempt.failedOtherwise && attempt.refused.isEmpty() && !willBeRetried) {\n')],
    'M-17': [(APP, OFF_CALL, '')],
    'M-18': [(NOTICE, DATED, DATED.replace('attempt.goneThrough', 'attempt.goneThrough + attempt.refused.keys'))],
    'M-19': [(NOTICE, TITLE_ALONE, TITLE_ALONE.replace('            .build()\n', '            .setContentText(text)\n            .build()\n'))],
    'M-20': [(NOTICE, NOT_ALLOWED_END, NOT_ALLOWED_END.replace('            return\n', '            store.setFailureNotified()\n            return\n'))],
    'M-21': [(NOTICE, CATCH, '        } catch (e: IllegalMonitorStateException) {\n')],
    'M-22': [(NOTICE, AUTOMATIC, '        val automatic = type.isBackground()\n')],
    'M-23': [(NOTICE, FAILED_CALL, FAILED_CALL.replace('now = now)', 'now = now, incoming = type == BackupType.INCOMING)')),
             (NOTICE, FAILED_HEAD, '    private fun failed(store: DataTypePreferences, gaveUp: Boolean, now: Long, incoming: Boolean) {\n'
                                   '        val apart = androidx.preference.PreferenceManager.getDefaultSharedPreferences(context)\n'
                                   '        var since = if (incoming) apart.getLong("auto_backup_failing_since_INCOMING", DataTypePreferences.NO_TIME) else store.failingSince\n'),
             (NOTICE, SINCE_NOW, '            since = now\n'
                                 '            if (incoming) apart.edit().putLong("auto_backup_failing_since_INCOMING", now).commit() else store.setFailingSince(now)\n')],
    'M-24': [(DTP, FORGET_TIMES, ''), (DTP, FORGET_STRETCH, '')],
    'M-25': [(NOTICE, KINDS, '        val kinds = ' + KINDS_OF + '.values().toList()\n')],
    'M-26': [(NOTICE, ID_LINE, ID_LINE.replace('3', '1'))],
    'M-27': [(NOTICE, AUTO_CANCEL, '')],
    'M-28': [(NOTICE, IF_FAILED, '        } else if (attempt.didBackup && automatic) {\n')],
    'M-29': [(DTP, CLEAR_COMMIT, '            sharedPreferences.edit().remove(FAILURE_NOTIFIED_KEY).commit();\n')],
    'M-30': [(NOTICE, IF_FAILED, '        } else if ((attempt.didBackup && automatic || type == BackupType.SKIP) && preferences.isAutoBackupEnabled) {\n')],
    'M-31': [(NOTICE, DATED, DATED.replace('attempt.goneThrough', 'preferences.dataTypePreferences.enabled()'))],
    'M-32': [(NOTICE, IF_NO_KIND, '')],
    'M-33': [(NOTICE, ARE_ENABLED + ENABLED, '        manager.areNotificationsEnabled()\n')],
    'M-34': [(BW, RESULT, '        val result = try {\n            resultOf(backupType)\n        } catch (e: kotlinx.coroutines.CancellationException) {\n'
                          '            BackupFailureNotice(applicationContext, preferences).attemptEnded(backupType, attempt, false, now())\n'
                          '            throw e\n        }\n')],
    'M-35': [(NOTICE, IF_SUCCESSFUL, '        if (attempt.successful && automatic) {\n')],
    'M-36': [(APP, RESCHEDULE_HEAD, RESCHEDULE_HEAD + '        new BackupFailureNotice(this, preferences).autoBackupSwitchedOff();\n')],
    'M-37': [(NOTICE, DATED, '        store.setGoneThroughAt(attempt.goneThrough, now)\n')],
    'M-38': [(NOTICE, WHOLE_TEXT, WHOLE_TEXT.replace('+ " " + whatToDo', '+ " " + store.getFolder(' + KINDS_OF + '.SMS) + " " + whatToDo'))],
    'M-39': [(NOTICE, IMMUTABLE, IMMUTABLE.replace('FLAG_IMMUTABLE', 'FLAG_MUTABLE'))],
    'M-40': [(NOTICE, CATCH_REFUSED, '        } catch (e: IllegalMonitorStateException) {\n')],
    'M-41': [(NOTICE, ALERT_ONCE, '')],
}
# for each injection: the blobs of the files it changes, in the order of their paths
INJECTED = {
    'M-1': ['04a1b08098506f1b4f75b452038d1083e1b606b4'],
    'M-2': ['b167f32190ef381927898509205450bf66052a16'],
    'M-3': ['2eef84b4d9ea498a80776bc38d575740ccbc0424'],
    'M-4': ['7bbe0dc712c21496ab5ca873c1ee440ec393a528'],
    'M-5': ['f880e617111f6491d0654a923c4b51513cab4ebd'],
    'M-6': ['9166b5f7bb349be79cecf52dbfa7f4c14163580b'],
    'M-7': ['bdf83b5b527ca1e46118dd1470e593dd0282c5b0'],
    'M-8': ['356170092758eca692ce9ced96063a3483899030'],
    'M-9': ['688ec6bb256153cf75e8435681d6a39f9c33105e'],
    'M-10': ['8b549fad689db5e5b0e764c1cc2e2ffca76dc2bd'],
    'M-11': ['31c0972988bf5c7257c54ec85233ecfd3ea4cdf8'],
    'M-12': ['bd3e1e2de57fac6a362f2867e7006dfc72fc5d15'],
    'M-13': ['8bb43a41944e506cfd2945fc8537759920db35a9'],
    'M-14': ['0806d8605c270c8e2f1ada766171b23ece0a30aa'],
    'M-15': ['fe6e3ac740b3d1f0ac9b78b6326317c12bb9a22f'],
    'M-16': ['35a753ef98db5b90b34909feda2f96414c427195'],
    'M-17': ['4593901f53d4dab1b137e2187416d545e78178e2'],
    'M-18': ['c784520e3ea829af19cbbcfd9111642787050fa8'],
    'M-19': ['0eab3a4094f6b7cbd8428118d5452575400deaad'],
    'M-20': ['e3ca4a5ff048ef42d4e8000f9ac538234b6114db'],
    'M-21': ['acff3b08b74e72f711acc8e6cc2f22e1dc706cdd'],
    'M-22': ['cf9257600837cc014fa13efa3bf2ce1aebdd52d5'],
    'M-23': ['ef249a0498e934d1c20cfd05141dec2abb76d552'],
    'M-24': ['26519c3050526588cd32bc4847646e493d360591'],
    'M-25': ['a1423efccf5596157c684acb5cd9cc16d87618b7'],
    'M-26': ['495f1fca5f98d154bd16c913a2b464ce87483356'],
    'M-27': ['fe36ac3aabe1d66813c8ae14a8598f1eb2a1b290'],
    'M-28': ['8804f84de4af4e40d3791463ebf6e1c26a245a2b'],
    'M-29': ['bcd8c7a3dacab618b14471a14bfb2275ef6a0ebf'],
    'M-30': ['b0ad902f584a4e16213f459b6d904dbe6aa44d1d'],
    'M-31': ['c48f2a405a4c7dfc983d72928a0433c5aa3e5d95'],
    'M-32': ['31a95efbcfbeba8691dc7e0dc9cc59a5cf33e24c'],
    'M-33': ['f6af3ac357cd01ac9954b51cbd248ba86c71bd04'],
    'M-34': ['694844ff2d6f287a8b72ceb34801189577e43abe'],
    'M-35': ['1923bc929fba33f0e5adc6de52c1ebfb797bf187'],
    'M-36': ['9a8ac4654f72ca837219f61ee2887b405d50fd96'],
    'M-37': ['4948c7a59fde7cb77d000774479b7109d93c8307'],
    'M-38': ['2396e60763d3333a366d82e433c20285c7e39f74'],
    'M-39': ['5303ff2ed65dc01a37ae6a9bc5e2992ae87e95eb'],
    'M-40': ['9a418dced4c29fce78674eb688ba79e643212ce8'],
    'M-41': ['43289e3a9f5b6f2aa5d79a1d5081c568323c5c9b'],
}

# ---- the tests, and what each run must show --------------------------------------------------------------------------
PKG = 'com.zegoggles.smssync.'
C, N, A = PKG + 'service.BackupFailureCountTest', PKG + 'service.BackupFailureNotificationTest', PKG + 'FailureNoticeSwitchOffTest'
CASES = {
    C: {
        'underADay_nothingIsShown',
        'atExactlyADay_theNotificationIsShown',
        'afterMoreThanADay_theNotificationIsShown',
        'furtherFailures_doNotPostAgain',
        'afterASwipe_itDoesNotComeBack',
        'completeBackupInBetween_startsTheDayAnew',
        'afterACompleteBackup_aSecondDayOfFailuresIsShownAgain',
        'partlySuccessfulAttempt_doesNotStartTheDayAnew',
        'firstFailureDaysAfterTheLastCompleteBackup_showsNothing',
        'retryAfterADay_showsNothing',
        'firstFailureIsWrittenAtOnce_andASecondWorkerPostsFromIt',
        'timeInTheFuture_becomesTheCurrentTime',
        'timeInTheFuture_keepsTheNoteOfThePostedNotification',
        'incomingAndRegular_shareOneStretch',
        'failureAfterTheSwitchOff_isNotCounted_andTheCountStartsAtTheNextFailure',
        'newRefusal_counts',
        'knownRefusal_counts',
        'connectionError_counts',
        'refusedLogin_counts',
        'missingPermission_counts',
        'unexpectedException_counts',
        'cancelledAttempt_isNotCounted',
        'failureReturnedByACancelledAttempt_isNotCounted',
        'successReturnedByACancelledAttempt_endsNoStretch',
        'failureWhileAutoBackupIsOff_isNotCounted',
        'manualFailure_isNotCounted',
        'refusedManualBackup_isNotCounted',
        'broadcastFailure_isNotCounted',
        'failedSkip_isNotCounted',
        'completeManualBackup_endsTheStretch_andRemovesTheNotification',
        'completeRegularBackup_endsTheStretch_andRemovesTheNotification',
        'completeIncomingBackup_endsTheStretch_andRemovesTheNotification',
        'completeBroadcastBackup_endsTheStretch_andRemovesTheNotification',
        'skip_doesNotEndTheStretch',
        'runThatEndsBecauseAutoBackupIsOff_doesNotEndTheStretch',
        'reset_forgetsTheStretch_andLeavesTheNotification',
    },
    N: {
        'text_namesEachKindThatIsSwitchedOn_withItsTime',
        'text_saysNotKnown_forAKindWithoutATime',
        'text_leavesOutAKindThatIsSwitchedOff',
        'text_withNoKindSwitchedOn_saysOnlyWhatToDo',
        'refusedKind_keepsItsOlderTime',
        'kindTheLimitLeftOut_keepsItsOlderTime',
        'attemptThatWillBeRetried_datesNoKind',
        'completeBackup_datesEachKindItWentThrough_andResetForgetsTheTimes',
        'notification_holdsNothingOfTheServer_theMessages_orTheAccount',
        'lockedScreen_getsTheTitleAlone',
        'tap_opensTheMainScreen_andRemovesTheNotification',
        'notification_hasAnIdOfItsOwn_theAppsChannel_andIsNotOngoing',
        'notificationsSwitchedOff_nothingIsPosted_andTheStretchStaysOpen',
        'onceNotificationsAreAllowed_theNextAttemptThatGivesUpPosts',
        'blockedChannel_countsAsNotAllowed',
        'postThatThePlatformRefuses_staysInTheWorker_andTheStretchStaysOpen',
        'otherErrorWhilePosting_staysInTheWorker_andTheStretchStaysOpen',
        'atApi35_onceNotificationsAreAllowed_theNextAttemptThatGivesUpPosts',
    },
    A: {
        'settingsEvent_autoBackupOff_forgetsTheStretch_andRemovesTheNotification',
        'settingsEvent_autoBackupOn_keepsTheStretch',
    },
}
# for each run and class: the tests that must fail, each with the message of the asserting line that fails first and the
# value found there (None: the test ends with another exception, and the text is looked for in it); every other test passes
WANT = {
    'RED': {
        C: {
            'atExactlyADay_theNotificationIsShown':
                ('what is shown when a backup gives up exactly a day after the first failure', 'none'),
            'afterMoreThanADay_theNotificationIsShown':
                ('what is shown when a backup gives up 26 hours after the first failure', 'none'),
            'furtherFailures_doNotPostAgain':
                ('what is shown after a day of failures', 'none'),
            'afterASwipe_itDoesNotComeBack':
                ('what is shown after a day of failures', 'none'),
            'completeBackupInBetween_startsTheDayAnew':
                ('the stretch at T+25h, after a complete backup at T+20h', 'since=none told=false'),
            'afterACompleteBackup_aSecondDayOfFailuresIsShownAgain':
                ('what is shown after a day of failures', 'none'),
            'partlySuccessfulAttempt_doesNotStartTheDayAnew':
                ('what is shown at T+25h, after a partly successful attempt at T+20h', 'none'),
            'firstFailureIsWrittenAtOnce_andASecondWorkerPostsFromIt':
                ("writes of the first failure's time when the attempt has ended", 'commits=[] applies=0'),
            'timeInTheFuture_becomesTheCurrentTime':
                ('what is shown and stored when the clock was set back behind the first failure', 'shown=none since=none told=false'),
            'timeInTheFuture_keepsTheNoteOfThePostedNotification':
                ('what is shown after a day of failures', 'none'),
            'incomingAndRegular_shareOneStretch':
                ('what is shown when REGULAR gives up 25 hours after INCOMING failed', 'none'),
            'failureAfterTheSwitchOff_isNotCounted_andTheCountStartsAtTheNextFailure':
                ('what is shown and stored at the first failure after auto backup was switched on again', 'shown=none since=none told=false'),
            'newRefusal_counts':
                ('end and stretch of an INCOMING attempt with a new refusal', 'retry since=none told=false'),
            'knownRefusal_counts':
                ('end and stretch of an attempt with a known refusal', 'failure(message_refused) since=none told=false'),
            'connectionError_counts':
                ('end and stretch of an attempt with a connection error', 'retry since=none told=false'),
            'refusedLogin_counts':
                ('end and stretch of an attempt with a refused login', 'failure(auth_failed) since=none told=false'),
            'missingPermission_counts':
                ('end and stretch of an attempt with a missing permission', 'failure(missing_permission) since=none told=false'),
            'unexpectedException_counts':
                ('end and stretch of an attempt with an unexpected exception', 'failure(unchecked) since=none told=false'),
            'successReturnedByACancelledAttempt_endsNoStretch':
                ('what is shown after a day of failures', 'none'),
            'completeManualBackup_endsTheStretch_andRemovesTheNotification':
                ('what is shown after a day of failures', 'none'),
            'completeRegularBackup_endsTheStretch_andRemovesTheNotification':
                ('what is shown after a day of failures', 'none'),
            'completeIncomingBackup_endsTheStretch_andRemovesTheNotification':
                ('what is shown after a day of failures', 'none'),
            'completeBroadcastBackup_endsTheStretch_andRemovesTheNotification':
                ('what is shown after a day of failures', 'none'),
            'skip_doesNotEndTheStretch':
                ('what is shown after a day of failures', 'none'),
            'runThatEndsBecauseAutoBackupIsOff_doesNotEndTheStretch':
                ('what is shown after a day of failures', 'none'),
            'reset_forgetsTheStretch_andLeavesTheNotification':
                ('what is shown after a day of failures', 'none'),
        },
        N: {
            'text_namesEachKindThatIsSwitchedOn_withItsTime':
                ('title and text after a day of failures, with three kinds switched on', 'none'),
            'text_saysNotKnown_forAKindWithoutATime':
                ('title and text after a day of failures on a phone that never had a complete backup', 'none'),
            'text_leavesOutAKindThatIsSwitchedOff':
                ('title and text after a day of failures, the MMS switched off after their last backup', 'none'),
            'text_withNoKindSwitchedOn_saysOnlyWhatToDo':
                ('title and text after a day of failures with no kind switched on', 'none'),
            'refusedKind_keepsItsOlderTime':
                ('times of the kinds after a backup at T+2h whose SMS was refused', 'SMS=none MMS=none CALLLOG=none'),
            'kindTheLimitLeftOut_keepsItsOlderTime':
                ('times of the kinds after a complete backup at T+2h that queried the SMS only', 'SMS=none MMS=none CALLLOG=none'),
            'attemptThatWillBeRetried_datesNoKind':
                ('times of the kinds after an attempt at T+2h that will be retried', 'SMS=none MMS=none CALLLOG=none'),
            'completeBackup_datesEachKindItWentThrough_andResetForgetsTheTimes':
                ('times of the kinds after a complete backup at T', 'SMS=none MMS=none CALLLOG=none'),
            'notification_holdsNothingOfTheServer_theMessages_orTheAccount':
                ('what is shown after a day of failures', 'none'),
            'lockedScreen_getsTheTitleAlone':
                ('what is shown after a day of failures', 'none'),
            'tap_opensTheMainScreen_andRemovesTheNotification':
                ('what is shown after a day of failures', 'none'),
            'notification_hasAnIdOfItsOwn_theAppsChannel_andIsNotOngoing':
                ('what is shown after a day of failures', 'none'),
            'notificationsSwitchedOff_nothingIsPosted_andTheStretchStaysOpen':
                ("end, notification, stretch and warnings while the app's notifications are switched off", 'failure(message_refused) shown=none since=none told=false warnings=0'),
            'onceNotificationsAreAllowed_theNextAttemptThatGivesUpPosts':
                ('what is shown at T+27h, after the owner allowed notifications', 'none'),
            'blockedChannel_countsAsNotAllowed':
                ("end, notification, stretch and warnings while the app's channel is blocked", 'failure(message_refused) shown=none since=none told=false warnings=0'),
            'postThatThePlatformRefuses_staysInTheWorker_andTheStretchStaysOpen':
                ('end, stretch and warnings of an attempt whose notification the platform refused', 'failure(message_refused) since=none told=false warnings=0'),
            'otherErrorWhilePosting_staysInTheWorker_andTheStretchStaysOpen':
                ('end, stretch and warnings of an attempt whose notification could not be posted', 'failure(message_refused) since=none told=false warnings=0'),
            'atApi35_onceNotificationsAreAllowed_theNextAttemptThatGivesUpPosts':
                ('what is shown at T+27h at API 35, after the owner allowed notifications', 'none'),
        },
        A: {
            'settingsEvent_autoBackupOff_forgetsTheStretch_andRemovesTheNotification':
                ('notifications and stretch after the settings event with auto backup off', 'shown=1 since=1800000000000 told=true'),
        },
    },
    'RULE': {
        C: {},
        N: {
            'text_namesEachKindThatIsSwitchedOn_withItsTime':
                ('title and text after a day of failures, with three kinds switched on', 'Automatic backups are failing | null'),
            'text_saysNotKnown_forAKindWithoutATime':
                ('title and text after a day of failures on a phone that never had a complete backup', 'Automatic backups are failing | null'),
            'text_leavesOutAKindThatIsSwitchedOff':
                ('title and text after a day of failures, the MMS switched off after their last backup', 'Automatic backups are failing | null'),
            'text_withNoKindSwitchedOn_saysOnlyWhatToDo':
                ('title and text after a day of failures with no kind switched on', 'Automatic backups are failing | null'),
            'refusedKind_keepsItsOlderTime':
                ('times of the kinds after a backup at T+2h whose SMS was refused', 'SMS=none MMS=none CALLLOG=none'),
            'kindTheLimitLeftOut_keepsItsOlderTime':
                ('times of the kinds after a complete backup at T+2h that queried the SMS only', 'SMS=none MMS=none CALLLOG=none'),
            'attemptThatWillBeRetried_datesNoKind':
                ('times of the kinds after an attempt at T+2h that will be retried', 'SMS=none MMS=none CALLLOG=none'),
            'completeBackup_datesEachKindItWentThrough_andResetForgetsTheTimes':
                ('times of the kinds after a complete backup at T', 'SMS=none MMS=none CALLLOG=none'),
            'lockedScreen_getsTheTitleAlone':
                ('what a lock screen that hides private content is given', 'visibility=private in its place=none'),
            'tap_opensTheMainScreen_andRemovesTheNotification':
                ('what a tap on the notification opens', 'nothing'),
            'notification_hasAnIdOfItsOwn_theAppsChannel_andIsNotOngoing':
                ('id, channel and kind of the notification', 'ids=[3] channel=sms_backup_plus ongoing=false alertsOnce=false'),
            'notificationsSwitchedOff_nothingIsPosted_andTheStretchStaysOpen':
                ("end, notification, stretch and warnings while the app's notifications are switched off", 'failure(message_refused) shown=Automatic backups are failing @T+25h since=T+0h told=true warnings=0'),
            'onceNotificationsAreAllowed_theNextAttemptThatGivesUpPosts':
                ('what is shown at T+27h, after the owner allowed notifications', 'Automatic backups are failing @T+25h'),
            'blockedChannel_countsAsNotAllowed':
                ("end, notification, stretch and warnings while the app's channel is blocked", 'failure(message_refused) shown=Automatic backups are failing @T+25h since=T+0h told=true warnings=0'),
            'postThatThePlatformRefuses_staysInTheWorker_andTheStretchStaysOpen': (None, 'posting is refused in this test'),
            'otherErrorWhilePosting_staysInTheWorker_andTheStretchStaysOpen': (None, 'posting fails in this test'),
            'atApi35_onceNotificationsAreAllowed_theNextAttemptThatGivesUpPosts':
                ('what is shown at T+27h at API 35, after the owner allowed notifications', 'Automatic backups are failing @T+25h'),
        },
        A: {},
    },
    'FINAL': {
        C: {},
        N: {},
        A: {},
    },
    'M-1': {
        C: {
            'underADay_nothingIsShown':
                ('what is shown after failures of less than a day', 'Automatic backups are failing @T+2h'),
            'completeBackupInBetween_startsTheDayAnew':
                ('what is shown at T+25h, after a complete backup at T+20h', 'Automatic backups are failing @T+25h'),
            'firstFailureDaysAfterTheLastCompleteBackup_showsNothing':
                ('what is shown at the first failure, five days after the last complete backup', 'Automatic backups are failing @T+0h'),
            'firstFailureIsWrittenAtOnce_andASecondWorkerPostsFromIt':
                ('what is shown when a second worker gives up 25 hours later', 'Automatic backups are failing @T+0h'),
            'timeInTheFuture_becomesTheCurrentTime':
                ('what is shown and stored when the clock was set back behind the first failure', 'shown=Automatic backups are failing @T+0h since=T+0h told=true'),
            'failureAfterTheSwitchOff_isNotCounted_andTheCountStartsAtTheNextFailure':
                ('what is shown and stored at the first failure after auto backup was switched on again', 'shown=Automatic backups are failing @T+168h since=T+168h told=true'),
            'knownRefusal_counts':
                ('end and stretch of an attempt with a known refusal', 'failure(message_refused) since=T+0h told=true'),
            'refusedLogin_counts':
                ('end and stretch of an attempt with a refused login', 'failure(auth_failed) since=T+0h told=true'),
            'missingPermission_counts':
                ('end and stretch of an attempt with a missing permission', 'failure(missing_permission) since=T+0h told=true'),
            'unexpectedException_counts':
                ('end and stretch of an attempt with an unexpected exception', 'failure(unchecked) since=T+0h told=true'),
        },
        N: {},
        A: {},
    },
    'M-2': {
        C: {
            'atExactlyADay_theNotificationIsShown':
                ('what is shown when a backup gives up exactly a day after the first failure', 'none'),
        },
        N: {},
        A: {},
    },
    'M-3': {
        C: {
            'atExactlyADay_theNotificationIsShown':
                ('what is shown when a backup gives up exactly a day after the first failure', 'none'),
            'afterMoreThanADay_theNotificationIsShown':
                ('what is shown when a backup gives up 26 hours after the first failure', 'none'),
            'furtherFailures_doNotPostAgain':
                ('what is shown after a day of failures', 'none'),
            'afterASwipe_itDoesNotComeBack':
                ('what is shown after a day of failures', 'none'),
            'afterACompleteBackup_aSecondDayOfFailuresIsShownAgain':
                ('what is shown after a day of failures', 'none'),
            'partlySuccessfulAttempt_doesNotStartTheDayAnew':
                ('what is shown at T+25h, after a partly successful attempt at T+20h', 'none'),
            'firstFailureIsWrittenAtOnce_andASecondWorkerPostsFromIt':
                ('what is shown when a second worker gives up 25 hours later', 'none'),
            'timeInTheFuture_keepsTheNoteOfThePostedNotification':
                ('what is shown after a day of failures', 'none'),
            'incomingAndRegular_shareOneStretch':
                ('what is shown when REGULAR gives up 25 hours after INCOMING failed', 'none'),
            'successReturnedByACancelledAttempt_endsNoStretch':
                ('what is shown after a day of failures', 'none'),
            'completeManualBackup_endsTheStretch_andRemovesTheNotification':
                ('what is shown after a day of failures', 'none'),
            'completeRegularBackup_endsTheStretch_andRemovesTheNotification':
                ('what is shown after a day of failures', 'none'),
            'completeIncomingBackup_endsTheStretch_andRemovesTheNotification':
                ('what is shown after a day of failures', 'none'),
            'completeBroadcastBackup_endsTheStretch_andRemovesTheNotification':
                ('what is shown after a day of failures', 'none'),
            'skip_doesNotEndTheStretch':
                ('what is shown after a day of failures', 'none'),
            'runThatEndsBecauseAutoBackupIsOff_doesNotEndTheStretch':
                ('what is shown after a day of failures', 'none'),
            'reset_forgetsTheStretch_andLeavesTheNotification':
                ('what is shown after a day of failures', 'none'),
        },
        N: {
            'text_namesEachKindThatIsSwitchedOn_withItsTime':
                ('title and text after a day of failures, with three kinds switched on', 'none'),
            'text_saysNotKnown_forAKindWithoutATime':
                ('title and text after a day of failures on a phone that never had a complete backup', 'none'),
            'text_leavesOutAKindThatIsSwitchedOff':
                ('title and text after a day of failures, the MMS switched off after their last backup', 'none'),
            'text_withNoKindSwitchedOn_saysOnlyWhatToDo':
                ('title and text after a day of failures with no kind switched on', 'none'),
            'notification_holdsNothingOfTheServer_theMessages_orTheAccount':
                ('what is shown after a day of failures', 'none'),
            'lockedScreen_getsTheTitleAlone':
                ('what is shown after a day of failures', 'none'),
            'tap_opensTheMainScreen_andRemovesTheNotification':
                ('what is shown after a day of failures', 'none'),
            'notification_hasAnIdOfItsOwn_theAppsChannel_andIsNotOngoing':
                ('what is shown after a day of failures', 'none'),
            'notificationsSwitchedOff_nothingIsPosted_andTheStretchStaysOpen':
                ("end, notification, stretch and warnings while the app's notifications are switched off", 'failure(message_refused) shown=none since=T+25h told=false warnings=0'),
            'onceNotificationsAreAllowed_theNextAttemptThatGivesUpPosts':
                ('what is shown at T+27h, after the owner allowed notifications', 'none'),
            'blockedChannel_countsAsNotAllowed':
                ("end, notification, stretch and warnings while the app's channel is blocked", 'failure(message_refused) shown=none since=T+25h told=false warnings=0'),
            'postThatThePlatformRefuses_staysInTheWorker_andTheStretchStaysOpen':
                ('end, stretch and warnings of an attempt whose notification the platform refused', 'failure(message_refused) since=T+25h told=false warnings=0'),
            'otherErrorWhilePosting_staysInTheWorker_andTheStretchStaysOpen':
                ('end, stretch and warnings of an attempt whose notification could not be posted', 'failure(message_refused) since=T+25h told=false warnings=0'),
            'atApi35_onceNotificationsAreAllowed_theNextAttemptThatGivesUpPosts':
                ('what is shown at T+27h at API 35, after the owner allowed notifications', 'none'),
        },
        A: {},
    },
    'M-4': {
        C: {
            'partlySuccessfulAttempt_doesNotStartTheDayAnew':
                ('what is shown at T+25h, after a partly successful attempt at T+20h', 'none'),
        },
        N: {
            'text_namesEachKindThatIsSwitchedOn_withItsTime':
                ('title and text after a day of failures, with three kinds switched on', 'none'),
        },
        A: {},
    },
    'M-5': {
        C: {
            'completeBackupInBetween_startsTheDayAnew':
                ('the stretch at T+25h, after a complete backup at T+20h', 'since=T+20h told=false'),
            'firstFailureDaysAfterTheLastCompleteBackup_showsNothing':
                ('what is shown at the first failure, five days after the last complete backup', 'Automatic backups are failing @T+0h'),
        },
        N: {},
        A: {},
    },
    'M-6': {
        C: {
            'furtherFailures_doNotPostAgain':
                ('what is shown after further failures on the following days', 'Automatic backups are failing @T+50h'),
            'afterASwipe_itDoesNotComeBack':
                ('what is shown after the owner swiped it away and a backup gave up again', 'Automatic backups are failing @T+50h'),
            'timeInTheFuture_keepsTheNoteOfThePostedNotification':
                ('what is shown and stored a day after the clock was set back in a stretch that had its notification', 'shown=Automatic backups are failing @T+16h since=T-10h told=false'),
            'successReturnedByACancelledAttempt_endsNoStretch':
                ('what is shown and stored after a cancelled attempt that still returned a success', 'shown=Automatic backups are failing @T+25h since=T+0h told=false'),
            'skip_doesNotEndTheStretch':
                ('what is shown and stored after a Skip', 'shown=Automatic backups are failing @T+25h since=T+0h told=false'),
            'runThatEndsBecauseAutoBackupIsOff_doesNotEndTheStretch':
                ('what is shown and stored after an automatic run that ended because auto backup is off', 'shown=Automatic backups are failing @T+25h since=T+0h told=false'),
        },
        N: {},
        A: {},
    },
    'M-7': {
        C: {
            'afterACompleteBackup_aSecondDayOfFailuresIsShownAgain':
                ('what is shown after a second day of failures', 'none'),
            'completeManualBackup_endsTheStretch_andRemovesTheNotification':
                ('what is shown and stored after a complete MANUAL backup', 'shown=none since=none told=true'),
            'completeRegularBackup_endsTheStretch_andRemovesTheNotification':
                ('what is shown and stored after a complete REGULAR backup', 'shown=none since=none told=true'),
            'completeIncomingBackup_endsTheStretch_andRemovesTheNotification':
                ('what is shown and stored after a complete INCOMING backup', 'shown=none since=none told=true'),
            'completeBroadcastBackup_endsTheStretch_andRemovesTheNotification':
                ('what is shown and stored after a complete BROADCAST_INTENT backup', 'shown=none since=none told=true'),
        },
        N: {},
        A: {},
    },
    'M-8': {
        C: {
            'retryAfterADay_showsNothing':
                ('what is shown after an attempt that will be retried, 25 hours after the first failure', 'Automatic backups are failing @T+25h'),
        },
        N: {},
        A: {},
    },
    'M-9': {
        C: {
            'firstFailureIsWrittenAtOnce_andASecondWorkerPostsFromIt':
                ("writes of the first failure's time when the attempt has ended", 'commits=[] applies=1'),
        },
        N: {},
        A: {},
    },
    'M-10': {
        C: {
            'timeInTheFuture_becomesTheCurrentTime':
                ('what is shown and stored when the clock was set back behind the first failure', 'shown=none since=T+48h told=false'),
            'timeInTheFuture_keepsTheNoteOfThePostedNotification':
                ('what is shown and stored a day after the clock was set back in a stretch that had its notification', 'shown=Automatic backups are failing @T+25h since=T+0h told=true'),
        },
        N: {},
        A: {},
    },
    'M-11': {
        C: {
            'connectionError_counts':
                ('end and stretch of an attempt with a connection error', 'retry since=none told=false'),
            'refusedLogin_counts':
                ('end and stretch of an attempt with a refused login', 'failure(auth_failed) since=none told=false'),
            'missingPermission_counts':
                ('end and stretch of an attempt with a missing permission', 'failure(missing_permission) since=none told=false'),
            'unexpectedException_counts':
                ('end and stretch of an attempt with an unexpected exception', 'failure(unchecked) since=none told=false'),
        },
        N: {
            'text_withNoKindSwitchedOn_saysOnlyWhatToDo':
                ('title and text after a day of failures with no kind switched on', 'none'),
        },
        A: {},
    },
    'M-12': {
        C: {
            'unexpectedException_counts':
                ('end and stretch of an attempt with an unexpected exception', 'failure(unchecked) since=none told=false'),
        },
        N: {},
        A: {},
    },
    'M-13': {
        C: {
            'manualFailure_isNotCounted':
                ('end and stretch of a MANUAL attempt that gave up on a connection error', 'failure(backoff_cap_exceeded) since=T+0h told=false'),
            'refusedManualBackup_isNotCounted':
                ('end and stretch of a refused MANUAL attempt', 'failure(message_refused) since=T+0h told=false'),
        },
        N: {},
        A: {},
    },
    'M-14': {
        C: {
            'failureReturnedByACancelledAttempt_isNotCounted':
                ('end and stretch of a cancelled attempt that still returned a failure', 'failure(auth_failed) since=T+0h told=false'),
            'successReturnedByACancelledAttempt_endsNoStretch':
                ('what is shown and stored after a cancelled attempt that still returned a success', 'shown=none since=none told=false'),
        },
        N: {},
        A: {},
    },
    'M-15': {
        C: {
            'completeManualBackup_endsTheStretch_andRemovesTheNotification':
                ('what is shown and stored after a complete MANUAL backup', 'shown=Automatic backups are failing @T+25h since=none told=false'),
            'completeRegularBackup_endsTheStretch_andRemovesTheNotification':
                ('what is shown and stored after a complete REGULAR backup', 'shown=Automatic backups are failing @T+25h since=none told=false'),
            'completeIncomingBackup_endsTheStretch_andRemovesTheNotification':
                ('what is shown and stored after a complete INCOMING backup', 'shown=Automatic backups are failing @T+25h since=none told=false'),
            'completeBroadcastBackup_endsTheStretch_andRemovesTheNotification':
                ('what is shown and stored after a complete BROADCAST_INTENT backup', 'shown=Automatic backups are failing @T+25h since=none told=false'),
        },
        N: {},
        A: {},
    },
    'M-16': {
        C: {
            'skip_doesNotEndTheStretch':
                ('what is shown and stored after a Skip', 'shown=none since=none told=false'),
            'runThatEndsBecauseAutoBackupIsOff_doesNotEndTheStretch':
                ('what is shown and stored after an automatic run that ended because auto backup is off', 'shown=none since=none told=false'),
        },
        N: {},
        A: {},
    },
    'M-17': {
        C: {},
        N: {},
        A: {
            'settingsEvent_autoBackupOff_forgetsTheStretch_andRemovesTheNotification':
                ('notifications and stretch after the settings event with auto backup off', 'shown=1 since=1800000000000 told=true'),
        },
    },
    'M-18': {
        C: {},
        N: {
            'text_namesEachKindThatIsSwitchedOn_withItsTime':
                ('title and text after a day of failures, with three kinds switched on', 'Automatic backups are failing | Last complete backup: SMS <T+25h>, MMS <T+25h>, Call log <T+25h>. Open the app and tap Backup to try it.'),
            'text_saysNotKnown_forAKindWithoutATime':
                ('title and text after a day of failures on a phone that never had a complete backup', 'Automatic backups are failing | Last complete backup: SMS <T+25h>. Open the app and tap Backup to try it.'),
            'text_leavesOutAKindThatIsSwitchedOff':
                ('title and text after a day of failures, the MMS switched off after their last backup', 'Automatic backups are failing | Last complete backup: SMS <T+25h>. Open the app and tap Backup to try it.'),
            'refusedKind_keepsItsOlderTime':
                ('times of the kinds after a backup at T+2h whose SMS was refused', 'SMS=T+2h MMS=T+2h CALLLOG=T+2h'),
        },
        A: {},
    },
    'M-19': {
        C: {},
        N: {
            'lockedScreen_getsTheTitleAlone':
                ('what a lock screen that hides private content is given', 'visibility=private in its place=Automatic backups are failing | Last complete backup: SMS not known. Open the app and tap Backup to try it.'),
        },
        A: {},
    },
    'M-20': {
        C: {},
        N: {
            'notificationsSwitchedOff_nothingIsPosted_andTheStretchStaysOpen':
                ("end, notification, stretch and warnings while the app's notifications are switched off", 'failure(message_refused) shown=none since=T+0h told=true warnings=1'),
            'onceNotificationsAreAllowed_theNextAttemptThatGivesUpPosts':
                ('what is shown at T+27h, after the owner allowed notifications', 'none'),
            'blockedChannel_countsAsNotAllowed':
                ("end, notification, stretch and warnings while the app's channel is blocked", 'failure(message_refused) shown=none since=T+0h told=true warnings=1'),
            'atApi35_onceNotificationsAreAllowed_theNextAttemptThatGivesUpPosts':
                ('what is shown at T+27h at API 35, after the owner allowed notifications', 'none'),
        },
        A: {},
    },
    'M-21': {
        C: {},
        N: {
            'otherErrorWhilePosting_staysInTheWorker_andTheStretchStaysOpen': (None, 'posting fails in this test'),
        },
        A: {},
    },
    'M-22': {
        C: {
            'broadcastFailure_isNotCounted':
                ('end and stretch of a BROADCAST_INTENT attempt that gave up', 'failure(message_refused) since=T+0h told=false'),
        },
        N: {},
        A: {},
    },
    'M-23': {
        C: {
            'incomingAndRegular_shareOneStretch':
                ('what is shown when REGULAR gives up 25 hours after INCOMING failed', 'none'),
            'newRefusal_counts':
                ('end and stretch of an INCOMING attempt with a new refusal', 'retry since=none told=false'),
        },
        N: {},
        A: {},
    },
    'M-24': {
        C: {
            'reset_forgetsTheStretch_andLeavesTheNotification':
                ('what is shown and stored after clearLastSyncData()', 'shown=Automatic backups are failing @T+25h since=T+0h told=true'),
        },
        N: {
            'completeBackup_datesEachKindItWentThrough_andResetForgetsTheTimes':
                ('times of the kinds after clearLastSyncData()', 'SMS=T+0h MMS=T+0h CALLLOG=none'),
        },
        A: {},
    },
    'M-25': {
        C: {},
        N: {
            'text_saysNotKnown_forAKindWithoutATime':
                ('title and text after a day of failures on a phone that never had a complete backup', 'Automatic backups are failing | Last complete backup: SMS not known, MMS not known, Call log not known. Open the app and tap Backup to try it.'),
            'text_leavesOutAKindThatIsSwitchedOff':
                ('title and text after a day of failures, the MMS switched off after their last backup', 'Automatic backups are failing | Last complete backup: SMS <T-2h>, MMS <T-2h>, Call log not known. Open the app and tap Backup to try it.'),
            'text_withNoKindSwitchedOn_saysOnlyWhatToDo':
                ('title and text after a day of failures with no kind switched on', 'Automatic backups are failing | Last complete backup: SMS not known, MMS not known, Call log not known. Open the app and tap Backup to try it.'),
        },
        A: {},
    },
    'M-26': {
        C: {},
        N: {
            'notification_hasAnIdOfItsOwn_theAppsChannel_andIsNotOngoing':
                ('id, channel and kind of the notification', 'ids=[1] channel=sms_backup_plus ongoing=false alertsOnce=true'),
        },
        A: {},
    },
    'M-27': {
        C: {},
        N: {
            'tap_opensTheMainScreen_andRemovesTheNotification':
                ('whether a tap removes the notification', 'false'),
        },
        A: {},
    },
    'M-28': {
        C: {
            'failureAfterTheSwitchOff_isNotCounted_andTheCountStartsAtTheNextFailure':
                ('what is shown and stored at the first failure after auto backup was switched on again', 'shown=Automatic backups are failing @T+168h since=T+0h told=true'),
            'failureWhileAutoBackupIsOff_isNotCounted':
                ('end and stretch of an automatic attempt that failed while auto backup was off', 'retry since=T+0h told=false'),
        },
        N: {},
        A: {},
    },
    'M-29': {
        C: {
            'completeBackupInBetween_startsTheDayAnew':
                ('what is shown at T+25h, after a complete backup at T+20h', 'Automatic backups are failing @T+25h'),
            'completeManualBackup_endsTheStretch_andRemovesTheNotification':
                ('what is shown and stored after a complete MANUAL backup', 'shown=none since=T+0h told=false'),
            'completeRegularBackup_endsTheStretch_andRemovesTheNotification':
                ('what is shown and stored after a complete REGULAR backup', 'shown=none since=T+0h told=false'),
            'completeIncomingBackup_endsTheStretch_andRemovesTheNotification':
                ('what is shown and stored after a complete INCOMING backup', 'shown=none since=T+0h told=false'),
            'completeBroadcastBackup_endsTheStretch_andRemovesTheNotification':
                ('what is shown and stored after a complete BROADCAST_INTENT backup', 'shown=none since=T+0h told=false'),
        },
        N: {},
        A: {},
    },
    'M-30': {
        C: {
            'failedSkip_isNotCounted':
                ('end and stretch of a Skip that failed', 'failure(missing_permission) since=T+0h told=false'),
        },
        N: {},
        A: {},
    },
    'M-31': {
        C: {},
        N: {
            'text_namesEachKindThatIsSwitchedOn_withItsTime':
                ('title and text after a day of failures, with three kinds switched on', 'Automatic backups are failing | Last complete backup: SMS <T+25h>, MMS <T+25h>, Call log <T+25h>. Open the app and tap Backup to try it.'),
            'text_saysNotKnown_forAKindWithoutATime':
                ('title and text after a day of failures on a phone that never had a complete backup', 'Automatic backups are failing | Last complete backup: SMS <T+25h>. Open the app and tap Backup to try it.'),
            'text_leavesOutAKindThatIsSwitchedOff':
                ('title and text after a day of failures, the MMS switched off after their last backup', 'Automatic backups are failing | Last complete backup: SMS <T+25h>. Open the app and tap Backup to try it.'),
            'refusedKind_keepsItsOlderTime':
                ('times of the kinds after a backup at T+2h whose SMS was refused', 'SMS=T+2h MMS=T+2h CALLLOG=T+2h'),
            'kindTheLimitLeftOut_keepsItsOlderTime':
                ('times of the kinds after a complete backup at T+2h that queried the SMS only', 'SMS=T+2h MMS=T+2h CALLLOG=T+2h'),
        },
        A: {},
    },
    'M-32': {
        C: {},
        N: {
            'text_withNoKindSwitchedOn_saysOnlyWhatToDo':
                ('title and text after a day of failures with no kind switched on', 'Automatic backups are failing | Last complete backup: . Open the app and tap Backup to try it.'),
        },
        A: {},
    },
    'M-33': {
        C: {},
        N: {
            'blockedChannel_countsAsNotAllowed':
                ("end, notification, stretch and warnings while the app's channel is blocked", 'failure(message_refused) shown=Automatic backups are failing @T+25h since=T+0h told=true warnings=0'),
        },
        A: {},
    },
    'M-34': {
        C: {
            'cancelledAttempt_isNotCounted':
                ('end and stretch of an attempt that was cancelled', 'cancelled since=T+0h told=false'),
        },
        N: {},
        A: {},
    },
    'M-35': {
        C: {
            'completeManualBackup_endsTheStretch_andRemovesTheNotification':
                ('what is shown and stored after a complete MANUAL backup', 'shown=Automatic backups are failing @T+25h since=T+0h told=true'),
            'completeBroadcastBackup_endsTheStretch_andRemovesTheNotification':
                ('what is shown and stored after a complete BROADCAST_INTENT backup', 'shown=Automatic backups are failing @T+25h since=T+0h told=true'),
        },
        N: {},
        A: {},
    },
    'M-36': {
        C: {},
        N: {},
        A: {
            'settingsEvent_autoBackupOn_keepsTheStretch':
                ('notifications and stretch after the settings event with auto backup on', 'shown=0 since=-1 told=false'),
        },
    },
    'M-37': {
        C: {},
        N: {
            'attemptThatWillBeRetried_datesNoKind':
                ('times of the kinds after an attempt at T+2h that will be retried', 'SMS=T+0h MMS=T+2h CALLLOG=T+2h'),
        },
        A: {},
    },
    'M-38': {
        C: {},
        N: {
            'text_namesEachKindThatIsSwitchedOn_withItsTime':
                ('title and text after a day of failures, with three kinds switched on', 'Automatic backups are failing | Last complete backup: SMS <T-2h>, MMS <T+25h>, Call log <T+25h>. SMS Open the app and tap Backup to try it.'),
            'text_saysNotKnown_forAKindWithoutATime':
                ('title and text after a day of failures on a phone that never had a complete backup', 'Automatic backups are failing | Last complete backup: SMS not known. SMS Open the app and tap Backup to try it.'),
            'text_leavesOutAKindThatIsSwitchedOff':
                ('title and text after a day of failures, the MMS switched off after their last backup', 'Automatic backups are failing | Last complete backup: SMS <T-2h>. SMS Open the app and tap Backup to try it.'),
            'notification_holdsNothingOfTheServer_theMessages_orTheAccount':
                ('pieces of the server, the folder, the account or a message in the notification', '[u089-folder]'),
        },
        A: {},
    },
    'M-39': {
        C: {},
        N: {
            'tap_opensTheMainScreen_andRemovesTheNotification':
                ('what a tap on the notification opens', 'activity=com.zegoggles.smssync.activity.MainActivity immutable=false action=null extras=null'),
        },
        A: {},
    },
    'M-40': {
        C: {},
        N: {
            'postThatThePlatformRefuses_staysInTheWorker_andTheStretchStaysOpen':
                ('end, stretch and warnings of an attempt whose notification the platform refused', 'failure(message_refused) since=T+0h told=false warnings=0'),
        },
        A: {},
    },
    'M-41': {
        C: {},
        N: {
            'notification_hasAnIdOfItsOwn_theAppsChannel_andIsNotOngoing':
                ('id, channel and kind of the notification', 'ids=[3] channel=sms_backup_plus ongoing=false alertsOnce=false'),
        },
        A: {},
    },
}

# may-fail sets: run -> {class: {test: reason}}. None of this story's runs has one: no fault here meets a second thread,
# a socket or a shared fixture (section 6). The judge keeps the form for a run that an amendment gives one.
MAY = {}
# the files whose missed lines 'cover' lists: (package in the report, source file)
SVC, PREFS, ROOT = 'com/zegoggles/smssync/service', 'com/zegoggles/smssync/preferences', 'com/zegoggles/smssync'
COVERED = [(SVC, BW), (SVC, NOTICE), (PREFS, DTP), (ROOT, APP)]
EXPECTED_MISSED = set()   # no line of the four files is known to be covered or not by timing


def read(path):
    with open(path, 'rb') as f:
        return f.read()


def write(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'wb') as f:
        f.write(data)


def blob(data):
    data = data.replace(b'\r\n', b'\n')
    return hashlib.sha1(b'blob %d\0' % len(data) + data).hexdigest()


def must(wanted):
    bad = 0
    for path, want in wanted.items():
        found = blob(read(path)) if os.path.exists(path) else 'absent'
        bad += found != want
        print('ok ' if found == want else 'BAD', found, path if path.startswith('app/') else os.path.basename(path))
    if bad:
        sys.exit(1)


def swap(edits):
    """All old texts are looked for before anything is written."""
    texts, crlf = {}, {}
    for path, old, new in edits:
        if path not in texts:
            data = read(path)
            crlf[path] = b'\r\n' in data
            texts[path] = data.decode('utf-8').replace('\r\n', '\n')
        if texts[path].count(old) != 1:
            sys.exit(f'BAD old text found {texts[path].count(old)} times in {path}, nothing written:\n{old}')
        texts[path] = texts[path].replace(old, new)
    for path, text in texts.items():
        write(path, (text.replace('\n', '\r\n') if crlf[path] else text).encode('utf-8'))


def from_plan(plan, files):
    """Writes the files of section 5 from the plan's text; a file that exists keeps the line ends it has."""
    text = read(plan).decode('utf-8').replace('\r\n', '\n')
    for path in files:
        found = re.search(r'^#### F-\d+ \x60' + re.escape(path) + r'\x60\n.*?^\x60{3}(?:kotlin|java)\n(.*?)^\x60{3}$', text, re.S | re.M)
        if not found:
            sys.exit('BAD not in the plan: ' + path)
        body = found.group(1)
        if os.path.exists(path) and b'\r\n' in read(path):
            body = body.replace('\n', '\r\n')
        write(path, body.encode('utf-8'))


def same(shown, value):
    """Truth shortens two long strings where they are equal and writes an ellipsis there (it keeps 20 characters
    around the difference, and only shortens when that hides 60 or more). What is shown must then be the planned
    value's end, its beginning, or a piece of it."""
    lead, tail = shown.startswith('\u2026'), shown.endswith('\u2026')
    core = shown[1 if lead else 0:len(shown) - (1 if tail else 0)]
    if lead and tail:
        return core in value
    if lead:
        return value.endswith(core)
    return value.startswith(core) if tail else shown == value


def judge(run, results, log):
    """A test of the run's set must fail at the asserting line with the set's message, and with the value the set names;
    a test of its may-fail set (MAY) may fail or pass; every other test must pass. The value is looked for behind
    Truth's "but was", whatever blanks stand around the colon (see same()); where the set gives no message (the test
    ends with an exception of another kind), the value is looked for in the whole text."""
    bad, cases, expected, open_cases, open_failed = 0, 0, 0, 0, 0
    for cls, want in WANT[run].items():
        may = MAY.get(run, {}).get(cls, {})
        if set(want) & set(may):
            sys.exit('BAD a test stands in both sets of ' + run)
        files = glob.glob(os.path.join(results, f'TEST-{cls}.xml'))
        suite = ET.parse(files[0]).getroot() if files else ET.Element('none')
        seen = set()
        for case in suite.iter('testcase'):
            name = case.get('name')
            seen.add(name)
            fault = case.find('failure') if case.find('failure') is not None else case.find('error')
            text = '' if fault is None else ((fault.get('message') or '') + '\n' + (fault.text or '')).split('\n\tat ')[0]
            if name in may:
                good = case.find('skipped') is None
                open_failed += fault is not None
                print('may' if good else 'BAD', 'passed' if fault is None else 'failed', case.get('time') + ' s', name, '| not determined under this fault:', may[name])
            elif name not in want:
                good = fault is None and case.find('skipped') is None
                print('ok ' if good else 'BAD', 'passed' if fault is None else 'failed', case.get('time') + ' s', name)
            else:
                message, value = want[name]
                was = re.search(r'^\s*but was\s*: ?(.*)$', text, re.M)
                if message is None:
                    good = fault is not None and value in text
                else:
                    good = fault is not None and message in text and was is not None and same(was.group(1).rstrip(), value)
                print('ok ' if good else 'BAD', 'passed' if fault is None else 'failed', case.get('time') + ' s', name)
                if not good and fault is not None:
                    print(f'      planned: {message} | {value}')
            bad += not good
            if fault is not None:
                print('      ' + '\n      '.join(text.strip().splitlines()[:6]))
        known = CASES[cls]
        if seen != known or not (set(want) | set(may)) <= seen:
            bad += 1
            print(f'BAD cases of {cls}: {len(seen)} seen;', sorted(seen ^ known))
        cases, expected, open_cases = cases + len(seen), expected + len(want), open_cases + len(may)
        print(f"class {cls.split('.')[-1]} time {suite.get('time')} s")
    end = [x for x in read(log).decode('utf-8', 'replace').splitlines() if x.startswith('exit=')]
    others = failed(results, set(WANT[run]))
    if not bad and end == ['exit=1'] and expected + open_failed == 0 and only_known(others):
        # a whole-suite run in which this run's classes are as planned and the one failed test is the known one
        print(f'RESULT run={run} cases={cases} expected-failures={expected} NOT CONCLUSIVE: only the known timing fault failed (row D4)')
        sys.exit(2)
    if len(end) != 1 or (end[0] == 'exit=0') != (expected + open_failed == 0):
        bad += 1
        print('BAD Gradle ended with', end or 'no exit line', '| failed outside this run\'s classes:', [f'{c}.{n}' for c, n, _ in others][:5])
    open_text = f' may-fail={open_cases} of-them-failed={open_failed}' if run in MAY else ''
    print(f'RESULT run={run} cases={cases} expected-failures={expected}{open_text}', 'matches' if not bad else 'DOES NOT MATCH')
    sys.exit(1 if bad else 0)


def failed(results, without=frozenset()):
    """Every failed test of the result files, but for the classes of [without]: (class, test, the failure's text)."""
    return [(c.get('classname'), c.get('name'), (f.get('message') or '') + (f.text or ''))
            for p in sorted(glob.glob(os.path.join(results, 'TEST-*.xml')))
            for c in ET.parse(p).getroot().iter('testcase') if c.get('classname') not in without
            for f in list(c.findall('failure')) + list(c.findall('error'))]


def only_known(tests):
    """True when the one failed test is the one with the known timing fault (BUG-039, item 11), with its text."""
    return (len(tests) == 1 and tests[0][0].endswith('AuthPreferencesTest')
            and tests[0][1] == 'u035_oauth2User_notLoggedOut_tokensAvailableAfterMigration'
            and 'oauth2-access' in tests[0][2] and 'null' in tests[0][2])


def known(results):
    """For a whole-suite run that no set is held against (I0): how many tests failed, and whether it is only the known one."""
    tests = failed(results)
    print('failed tests:', len(tests), '| only the known timing fault: row D4' if only_known(tests) else '')
    for c, n, _ in tests[:10]:
        print(f'  {c}.{n}')


def totals(results):
    sums, lines = [0, 0, 0, 0], []
    for path in sorted(glob.glob(os.path.join(results, 'TEST-*.xml'))):
        suite = ET.parse(path).getroot()
        counts = [int(suite.get(k, 0)) for k in ('tests', 'failures', 'errors', 'skipped')]
        sums = [a + b for a, b in zip(sums, counts)]
        lines.append(f"  {suite.get('name')} tests={counts[0]} failures={counts[1]} errors={counts[2]} skipped={counts[3]} {suite.get('time')} s")
    print(f'files={len(lines)} tests={sums[0]} failures={sums[1]} errors={sums[2]} skipped={sums[3]}', *lines, sep='\n')
    sys.exit(0 if lines else 1)


def cover(report):
    """The gate's report has the class filter applied. For each package of a changed file: its LINE counter. For each
    changed file: its lines in the report, and each missed line with its text (not its number, which moves)."""
    packages = {p.get('name'): p for p in ET.parse(report).getroot().iter('package')}
    for package in sorted({p for p, _ in COVERED}):
        counter = [c for c in packages[package].findall('counter') if c.get('type') == 'LINE'] if package in packages else []
        if counter:
            covered, missed = int(counter[0].get('covered')), int(counter[0].get('missed'))
            print(f"PACKAGE {package.replace('/', '.')} covered={covered} of {covered + missed}")
    for package, path in COVERED:
        name = os.path.basename(path)
        source = [s for s in packages[package].iter('sourcefile') if s.get('name') == name] if package in packages else []
        if not source or not os.path.exists(path):
            print(f'FILE {name} not in the report')
            continue
        text = read(path).decode('utf-8').replace('\r\n', '\n').split('\n')
        lines = list(source[0].iter('line'))
        missed = [text[int(x.get('nr')) - 1].strip() for x in lines if x.get('ci') == '0']
        print(f'FILE {name} lines={len(lines)} missed={len(missed)}')
        for m in missed:
            print(f'MISSED {name} | {m}')


def newmissed(before, after):
    def missed(path):
        found = {}
        for line in read(path).decode('utf-8').replace('\r\n', '\n').split('\n'):
            if line.startswith('MISSED '):
                found[line] = found.get(line, 0) + 1
        return found
    old, new = missed(before), missed(after)
    more = [(line, n - old.get(line, 0)) for line, n in sorted(new.items()) if n > old.get(line, 0)]
    for line, n in more:
        print(f'NEW x{n} {line}', '(expected: timing)' if line in EXPECTED_MISSED else '')
    unexpected = [line for line, n in more if line not in EXPECTED_MISSED]
    print('RESULT newmissed', 'none beyond the expected' if not unexpected else f'{len(unexpected)} texts beyond the expected: NOT OK')
    sys.exit(1 if unexpected else 0)


def main():
    cmd = sys.argv[1]
    end = BLOBS['final']
    if cmd == 'judge':
        judge(sys.argv[2], sys.argv[3], sys.argv[4])
    elif cmd == 'totals':
        totals(sys.argv[2])
    elif cmd == 'known':
        known(sys.argv[2])
    elif cmd == 'cover':
        cover(sys.argv[2])
    elif cmd == 'newmissed':
        newmissed(sys.argv[2], sys.argv[3])
    elif cmd == 'classes':
        print(' '.join('--tests ' + cls for cls in WANT[sys.argv[2]]))
    elif cmd == 'state':
        must(BLOBS[sys.argv[2]])
    elif cmd == 'tests':
        must(BLOBS['start'])
        from_plan(sys.argv[2], [BENCH, COUNT_TEST, NOTIFICATION_TEST, APP_TEST])
        must(BLOBS['tests'])
    elif cmd == 'stub':
        must(BLOBS['tests'])
        from_plan(sys.argv[2], [NOTICE])
        swap(N_EDITS)
        must(BLOBS['stub'])
    elif cmd == 'rule':
        must(BLOBS['stub'])
        swap(R_EDITS)
        must(BLOBS['rule'])
    elif cmd == 'notification':
        must(BLOBS['rule'])
        swap(T_EDITS)
        must(BLOBS['final'])
    else:
        mains = [path for path in end if path.startswith('app/src/main/java/')]
        copies = {path: os.path.join(sys.argv[2], 'end-' + os.path.basename(path)) for path in mains}
        saved = {copies[path]: end[path] for path in copies}
        if cmd == 'pristine':
            must(end)
            for path, copy in copies.items():
                write(copy, read(path))
            must(saved)
        elif cmd == 'inject':
            must(end)
            must(saved)
            faults = INJ[sys.argv[3]]
            swap(faults)
            changed = sorted({path for path, _, _ in faults})
            must({**end, **dict(zip(changed, INJECTED[sys.argv[3]]))})
            print('APPLIED', sys.argv[3])
        elif cmd == 'restore':
            must(saved)
            for path, copy in copies.items():
                if read(path) != read(copy):
                    write(path, read(copy))
            must(end)
            print('RESTORED')
        else:
            sys.exit('unknown command')


main()
