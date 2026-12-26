"""U-088: the tests, the version that does nothing, the fix, BUG-057's part, the injections and the verdict on a run.
From the repository root:
  python -B -I -X utf8 u088.py state start|tests|stub|fixed|b57tests|final   blobs of all files, nothing written
  python -B -I -X utf8 u088.py tests <plan.md>      F-4 to F-7 written from the plan, the edits S, R and H (the test side)
  python -B -I -X utf8 u088.py stub <plan.md>       F-1 to F-3 written from the plan, the edits N: types and functions that nothing calls
  python -B -I -X utf8 u088.py fix                  the edits U: the behaviour
  python -B -I -X utf8 u088.py b57tests <plan.md>   BUG-057's part: F-8, the edits BT (two existing tests)
  python -B -I -X utf8 u088.py b57fix               BUG-057's part: the edit B
  python -B -I -X utf8 u088.py pristine <WORK>      copies of the main files of the complete change
  python -B -I -X utf8 u088.py inject <WORK> <id>   one fault, only on the complete change
  python -B -I -X utf8 u088.py restore <WORK>       the pristine copies back
  python -B -I -X utf8 u088.py classes <run>        the --tests arguments of a run
  python -B -I -X utf8 u088.py judge <run> <test-results-dir> <Gradle's log>   a test of the run's may-fail set (MAY) may fail or pass
  python -B -I -X utf8 u088.py totals <test-results-dir>   the sums and one line for each class
  python -B -I -X utf8 u088.py cover <jacoco.xml>   the LINE counters of the packages, and the missed lines of the changed files with their text
  python -B -I -X utf8 u088.py newmissed <cover of I0> <cover of the end>
Texts are compared with LF; a file keeps the line ends it has. A blob is what Git would store.
PART_B57 = False takes BUG-057's part out: the complete change is then the state 'fixed', and the runs MB-1, R-49-14 and R-49-16 go."""
import glob, hashlib, os, re, sys
import xml.etree.ElementTree as ET

PART_B57 = True

IMAP = 'k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/'
NEG, FOLDER, NOTICE = IMAP + 'NegativeImapResponseException.java', IMAP + 'ImapFolder.java', 'k9mail-vendored/NOTICE'
MAIN = 'app/src/main/java/com/zegoggles/smssync/'
ADAPTER, PORT = MAIN + 'mail/transport/K9MailTransport.java', MAIN + 'mail/transport/MailTransport.java'
REFUSED_EX = MAIN + 'mail/transport/MessageRefusedException.java'
SCREEN_EX = MAIN + 'service/exception/RefusedBackupException.java'
BW, RETRY, CURSORS = MAIN + 'service/BackupWorker.kt', MAIN + 'service/WorkerRetry.kt', MAIN + 'service/BackupCursors.java'
DTP = MAIN + 'preferences/DataTypePreferences.java'
MVM, STATUS = MAIN + 'activity/MainViewModel.kt', MAIN + 'activity/StatusPreference.java'
STRINGS = 'app/src/main/res/values/strings.xml'
TEST = 'app/src/test/java/com/zegoggles/smssync/'
SERVER, APPEND_TEST = TEST + 'mail/transport/ScriptedImapServer.kt', TEST + 'mail/transport/RefusedAppendTest.kt'
TEXT_TEST, KINDS_TEST = TEST + 'mail/transport/RefusalTextTest.kt', TEST + 'mail/transport/RefusedKindsTest.kt'
RESULT_TEST, SCREEN_TEST = TEST + 'service/RefusedBackupResultTest.kt', TEST + 'activity/RefusedBackupScreenTest.kt'
CANCEL_TEST = TEST + 'service/CancelBeforeUploadTest.kt'
LATE_TEST, ORDER_TEST = TEST + 'service/LateVisibleSmsBackupTest.kt', TEST + 'service/LateVisibleSmsRegressionTest.kt'

# ---- N: the version that does nothing. Types, constants and functions that nothing calls yet ----------------
ATTEMPT_FIELD = r'''    /**
     * U-088 (IC-5): what this attempt did, in the app's own words. Read it when doWork has returned a result
     * (story U-089 does); WorkManager's Result is not asked.
     */
    @androidx.annotation.VisibleForTesting(otherwise = androidx.annotation.VisibleForTesting.PRIVATE)
    internal val attempt = BackupAttempt()

'''
ATTEMPT_CLASS = r'''
/**
 * U-088 (IC-5): what one attempt of a backup did. BackupWorker fills it as it goes; it is complete when doWork
 * returns a result, whether that is a success, a retry or a failure. An attempt that ends as a cancellation
 * returns no result and is not described here.
 *
 * An attempt has one pass, and a second one when its first meets a refused XOAUTH2 login and the token is
 * renewed. A kind is "gone through" when a pass that ended without another failure queried it and went through
 * every row the query returned without a refusal, also if it returned none. A kind that was refused, that is
 * switched off, that the limit per backup left unqueried, or that was finished before another failure ended the
 * pass is not gone through. After a second pass the refused kinds and the kinds gone through are those of the
 * second pass alone: the attempt can then be successful although its first pass noted a refusal.
 */
internal class BackupAttempt {
    private val refusedKinds = EnumMap<DataType, String?>(DataType::class.java)
    private val through = EnumSet.noneOf(DataType::class.java)

    /** (1) Whether the attempt did a backup. A Skip, and a run that ended because auto backup is off, did not. */
    var didBackup = false
        private set

    /** (5) Whether anything but a refusal failed: true from the start of the work, and of a second pass, until that pass has ended without such a failure. */
    var failedOtherwise = false
        private set

    /** The kinds that were marked as refused when the attempt began its work. */
    var knownAtStart: Set<DataType> = emptySet()
        private set

    /** (3) The kinds refused in the last pass, in the worker's order, each with the server's filtered text, or null where it gave none. */
    val refused: Map<DataType, String?> get() = refusedKinds

    /** (4) The kinds that were gone through in the last pass; empty unless that pass ended without another failure. */
    val goneThrough: Set<DataType> get() = through

    /** (2) Whether the attempt was a backup whose last pass ended without a refusal and without any other failure. */
    val successful: Boolean get() = didBackup && !failedOtherwise && refusedKinds.isEmpty()

    fun begin(marked: Set<DataType>) {
        didBackup = true
        failedOtherwise = true
        knownAtStart = marked.toSet()
    }

    /** The second pass, after a renewed login, starts anew: it fetches and tries every kind again. */
    fun beginPass() {
        refusedKinds.clear()
        through.clear()
        failedOtherwise = true
    }

    fun refuse(type: DataType, serverText: String?) {
        refusedKinds[type] = serverText
    }

    /** A pass has ended and nothing but, at most, refusals failed: what it [queried] and did not find refused is gone through. */
    fun endPass(queried: Set<DataType>) {
        through.addAll(queried - refusedKinds.keys)
        failedOtherwise = false
    }
}
'''
KEYS = r'''        /** U-088: the failure reason of an attempt that ended on nothing but messages the mail server refused. */
        const val REASON_MESSAGE_REFUSED = "message_refused"
        /** U-088: WorkData key of that failure: the refused kinds, DataType names in the worker's order, joined by commas. */
        const val KEY_REFUSED_KINDS = "refused_kinds"
        /** U-088: WorkData key of that failure: the server's filtered text for the first refused kind; absent when it gave none. */
        const val KEY_REFUSED_TEXT = "refused_text"
'''
MARKS = r'''    // -------------------------------------------------------------------------
    // U-088: the marks. A kind of message is marked from the moment the mail server refuses one of its
    // messages until a pass of a backup that ended without another failure has gone through the kind
    // (it queried the kind and met no refusal in it), or until Reset or the removal of the account
    // forgets it. One key for each kind, in this preferences file; each write is one commit(). A mark
    // says that the kind was refused and nothing else: not which message, and nothing the server said.
    // No mark keeps a kind out of a backup.
    // -------------------------------------------------------------------------

    private static final String REFUSED_KEY_PREFIX = "backup_refused_";

    private static String refusedKey(DataType dataType) {
        return REFUSED_KEY_PREFIX + dataType.name();
    }

    /** @return the kinds that are marked as refused, as a new set */
    public @NonNull Set<DataType> getRefused() {
        final EnumSet<DataType> refused = EnumSet.noneOf(DataType.class);
        for (DataType type : DataType.values()) {
            if (sharedPreferences.getBoolean(refusedKey(type), false)) refused.add(type);
        }
        return refused;
    }

    /** Marks a kind: the mail server has refused a message of it. */
    public boolean markRefused(@NonNull DataType dataType) {
        synchronized (SMS_RECORD_LOCK) {
            return sharedPreferences.edit().putBoolean(refusedKey(dataType), true).commit();
        }
    }

    /** Removes the marks of these kinds: a pass that ended without another failure has gone through them. Writes nothing when none of them is marked. */
    public void clearRefused(@NonNull Set<DataType> dataTypes) {
        synchronized (SMS_RECORD_LOCK) {
            SharedPreferences.Editor editor = null;
            for (DataType type : dataTypes) {
                if (!sharedPreferences.contains(refusedKey(type))) continue;
                if (editor == null) editor = sharedPreferences.edit();
                editor.remove(refusedKey(type));
            }
            if (editor != null) editor.commit();
        }
    }

'''
QUERIED = r'''    /**
     * U-088: the kinds this fetch has queried, also those whose query returned no row. A kind that the limit
     * per backup left out (BulkFetcher stops when the limit is used up) is not among them.
     */
    public EnumSet<DataType> queried() {
        return cursorMap.isEmpty() ? EnumSet.noneOf(DataType.class) : EnumSet.copyOf(cursorMap.keySet());
    }

'''
USER_NAME = r'''        /**
         * U-088: the account's user name, for the filter of a refusal's text. Decoded from the store's URI as the
         * constructor has decoded it, which is why it cannot fail here.
         */
        String userName() {
            return decodeUri(mStoreConfig.getStoreUri()).username;
        }

'''
TEXTS = r'''  <string name="status_refused_details">The mail server refused a message (<xliff:g id="kinds">%1$s</xliff:g>). The server says: \u201c<xliff:g id="server_text">%2$s</xliff:g>\u201d. The next backup tries it again.</string>
  <string name="status_refused_details_no_reason">The mail server refused a message (<xliff:g id="kinds">%1$s</xliff:g>) and gave no reason. The next backup tries it again.</string>
'''
GIVE_UP_OLD = '    return ListenableWorker.Result.failure(workDataOf(BackupWorker.KEY_FAILURE_REASON to "backoff_cap_exceeded"))\n'
GIVE_UP = '    return ListenableWorker.Result.failure(giveUpData ?: workDataOf(BackupWorker.KEY_FAILURE_REASON to "backoff_cap_exceeded"))\n'
N_EDITS = [
    (BW, 'import kotlinx.coroutines.ensureActive\nimport java.util.EnumSet\n',
         'import kotlinx.coroutines.ensureActive\nimport java.util.EnumMap\nimport java.util.EnumSet\n'),
    (BW, ') : CoroutineWorker(context, params) {\n\n    override suspend fun doWork(): Result {\n',
         ') : CoroutineWorker(context, params) {\n\n' + ATTEMPT_FIELD + '    override suspend fun doWork(): Result {\n'),
    (BW, '        const val KEY_FAILURE_REASON = "failure_reason"\n', '        const val KEY_FAILURE_REASON = "failure_reason"\n' + KEYS),
    (BW, '            } else null\n        }\n    }\n}\n', '            } else null\n        }\n    }\n}\n' + ATTEMPT_CLASS),
    (RETRY, 'import androidx.work.ListenableWorker\n', 'import androidx.work.Data\nimport androidx.work.ListenableWorker\n'),
    (RETRY, ''' * Call this only where a run asks for a retry, never at its start.
 */
internal fun ListenableWorker.retryOrGiveUp(tag: String, site: String): ListenableWorker.Result {
''', ''' * Call this only where a run asks for a retry, never at its start.
 *
 * U-088: [giveUpData] takes the place of the reason "backoff_cap_exceeded" in that failure: a backup
 * that asked for a retry because the mail server refused a message gives the refusal's data instead.
 * A restore passes none.
 */
internal fun ListenableWorker.retryOrGiveUp(tag: String, site: String, giveUpData: Data? = null): ListenableWorker.Result {
'''),
    (RETRY, GIVE_UP_OLD, GIVE_UP),
    (CURSORS, 'import java.util.ArrayList;\n', 'import java.util.ArrayList;\nimport java.util.EnumSet;\n'),
    (CURSORS, '    @Override public boolean hasNext() {\n', QUERIED + '    @Override public boolean hasNext() {\n'),
    (DTP, '    public long getMostRecentSyncedDate() {\n', MARKS + '    public long getMostRecentSyncedDate() {\n'),
    (ADAPTER, '        /** Package-private test seam: returns the resolved TrustedSocketFactory. */\n',
              USER_NAME + '        /** Package-private test seam: returns the resolved TrustedSocketFactory. */\n'),
    (STRINGS, '  <string name="status_canceled">Canceled</string>\n', TEXTS + '  <string name="status_canceled">Canceled</string>\n'),
]

# ---- U: the behaviour -------------------------------------------------------------------------------------
THROW_OLD = r'''                // BUG-051 (see NOTICE): only a final OK says that the message is stored.
                if (response.size() < 1 || !ImapResponseParser.equalsIgnoreCase(response.get(0), Responses.OK)) {
                    throw new NegativeImapResponseException("Command: " + command + "; response: " + response,
                            AlertResponse.getAlertText(response));
                }
'''
THROW = r'''                // BUG-051 (see NOTICE): only a final OK says that the message is stored.
                // U-088 (see NOTICE): the refusal has a type of its own, thrown here and nowhere else.
                if (response.size() < 1 || !ImapResponseParser.equalsIgnoreCase(response.get(0), Responses.OK)) {
                    throw new NegativeImapResponseException.RefusedAppend(
                            "Command: " + command + "; response: " + response, response);
                }
'''
GO_AHEAD_IF = '                    if (response.isContinuationRequested()) {\n                        EOLConvertingOutputStream eolOut'
NOTICE_OLD = 'Changes made since then, by SMS Backup+ (behavior changes unless noted):\n\n'
NOTICE_NEW = NOTICE_OLD + r'''  U-088    NegativeImapResponseException is public and has a nested class RefusedAppend,
           which ImapFolder.appendMessages throws for a final (tagged) reply to APPEND
           that is not OK, in place of the plain NegativeImapResponseException of
           BUG-051. No other command throws it. It carries the reply's free text: what
           follows the status word NO or BAD and an optional response code in brackets
           (null when there is none, and for another status word). The exception's
           message, the alert text and what is sent to the server are as before.
'''
CATCH_REFUSAL = r'''        } catch (NegativeImapResponseException.RefusedAppend e) {
            // U-088: the one place of the adapter that says "the server has refused this message".
            throw new MessageRefusedException(
                    MessageRefusedException.textToShow(e.getResponseText(), store.userName()), e);
'''
APPEND_TAIL = r'''            return result.getMaxDate();
        } catch (XOAuth2AuthenticationFailedException e) {
            throw new XOAuth2FailedException(e.getStatus(), e);
        } catch (AuthenticationFailedException e) {
            throw new RequiresLoginException();
'''
APPEND_DOC_OLD = r'''     * {@code result.getMaxDate()} independently. The confirmation is the server's final OK to each
     * message; on any other final reply the k-9 layer throws (BUG-051), and so does this method.
     * The rule, the date's unit (MMS: seconds) and the limits: CNTR-MODERNIZATION-007 v3, Rule 6.
     */
'''
APPEND_DOC = r'''     * {@code result.getMaxDate()} independently. The confirmation is the server's final OK to each
     * message; on any other final reply the k-9 layer throws (BUG-051), and so does this method:
     * a {@link MessageRefusedException} with the server's free text, filtered (U-088). No other
     * failure has that type, a refused search for the new message's id included.
     * The rule, the date's unit (MMS: seconds) and the limits: CNTR-MODERNIZATION-007, Rule 6.
     */
'''
SEAM_DOC_OLD = r'''     * XOAuth2 first (subtype of AuthenticationFailed), then AuthenticationFailed,
     * then magic-string check, then generic backstop.
     *
'''
SEAM_DOC = r'''     * XOAuth2 first (subtype of AuthenticationFailed), then AuthenticationFailed,
     * then magic-string check, then generic backstop. A refused APPEND is not translated here
     * but in {@link #appendMessages}, the only operation that can meet one (U-088).
     *
'''
PORT_DOC_OLD = r'''     * <p><b>Confirmed append (CNTR-MODERNIZATION-007 v3, Rule 6; BUG-010, BUG-051):</b> returns only
     * after the server has stored every message in {@code result}, and throws otherwise, also when the
     * server refuses a message. Callers MUST advance the watermark for this batch only after a normal
'''
PORT_DOC = r'''     * <p><b>Confirmed append (CNTR-MODERNIZATION-007, Rule 6; BUG-010, BUG-051, U-088):</b> returns only
     * after the server has stored every message in {@code result}, and throws otherwise. When the
     * server refuses a message (its final reply to the message's APPEND is not OK), it throws a
     * {@link MessageRefusedException}, which carries the server's free text for display; nothing else
     * has that type. The backup then holds back the refused message's kind for the rest of the pass
     * and goes on with the other kinds; any other failure ends the pass (CNTR-MODERNIZATION-004). Callers MUST advance the watermark for this batch only after a normal
'''
PORT_THROWS_OLD = r'''     * @throws MailException on any IMAP failure, a refusal by the server included; the caller must not
     *         advance the watermark
'''
PORT_THROWS = r'''     * @throws MailException on any IMAP failure; a refusal by the server is its subtype
     *         {@link MessageRefusedException}. The caller must not advance the watermark
'''
CLEAR_OLD = r'''            for (DataType type : DataType.values()) {
                editor.remove(type.maxSyncedPreference);
            }
            // U-070: Reset'''
FORGET = '                editor.remove(refusedKey(type));   // U-088: Reset and account removal forget the marks too\n'
CLEAR = r'''            for (DataType type : DataType.values()) {
                editor.remove(type.maxSyncedPreference);
''' + FORGET + r'''            }
            // U-070: Reset'''
BEGIN = '        attempt.begin(preferences.dataTypePreferences.refused)\n'
TURN_OLD = r'''            setProgress(workDataOf(PROGRESS_KEY_STATE to STATE_CALC))
        }
        return backUp(backupType)
'''
TURN = r'''            setProgress(workDataOf(PROGRESS_KEY_STATE to STATE_CALC))
        }
        // U-088 (IC-5): from here the attempt is a backup. Which kinds are marked as refused is read once, now:
        // a mark that this attempt writes itself does not make its own refusal a known one.
''' + BEGIN + r'''        return backUp(backupType)
'''
NOTHING_OLD = r'''                Log.i(TAG, "BackupWorker: nothing to backup")
                Result.success(workDataOf(PROGRESS_KEY_BACKED_UP to 0, PROGRESS_KEY_ITEMS_TO_SYNC to 0))
'''
NOTHING = r'''                Log.i(TAG, "BackupWorker: nothing to backup")
                passEnded(cursors.queried(), preferences)
                Result.success(workDataOf(PROGRESS_KEY_BACKED_UP to 0, PROGRESS_KEY_ITEMS_TO_SYNC to 0))
'''
LOOP_DOC_OLD = r'''     * if batch N succeeds and batch N+1 fails, batch N's watermark remains committed and only
     * batch N+1 is retried.
     *
'''
LOOP_DOC = r'''     * if batch N succeeds and batch N+1 fails, batch N's watermark remains committed and only
     * batch N+1 is retried.
     *
     * U-088: one failure does not leave the loop. A call of this function is a pass: a run has one, and a
     * second one when its first meets a refused XOAUTH2 login and the token is renewed. When the mail server
     * refuses a message ([MessageRefusedException]) while the run's job is active, nothing is recorded for
     * it, as after any throw; its kind is marked and held back for the rest of the pass (the refused message
     * and those behind it wait for the run's next attempt or the next backup), and the loop goes on with the
     * other kinds. A pass in which a kind was refused never ends in success ([endRefused]). A run can, in one
     * case: a first pass that noted a refusal and then met the refused XOAUTH2 login is followed by a second
     * pass, which begins anew, offers every kind again and decides alone. Every other exception leaves the
     * loop and ends the pass as before, also after a refusal: the connection error, the refused login or the
     * cancellation then decides the result.
     *
'''
SKIP_KIND = '                if (cursor.type in attempt.refused) continue\n'
HEAD_OLD = r'''                val cursor = cursors.next()
                Log.v(TAG, "BackupWorker: backing up: $cursor")
'''
HEAD = r'''                val cursor = cursors.next()
                // U-088: a kind of which the server has refused a message is held back for the rest of the pass. No
                // further row of it is converted; the cursor is moved through them, each still behind the check above.
                // Its folder is neither opened nor uploaded to again in this pass.
''' + SKIP_KIND + r'''                Log.v(TAG, "BackupWorker: backing up: $cursor")
'''
UPLOAD_OLD = r'''                    // U-053 (TE-003): delegate confirmed-append + watermark gating to the
                    // named internal seam so tests can exercise this production code directly.
                    appendBatchAndUpdateWatermark(transport, cursor.type, result, preferences.dataTypePreferences)
'''
UPLOAD_CALL = '                        appendBatchAndUpdateWatermark(transport, cursor.type, result, preferences.dataTypePreferences)\n'
CATCH = '                    } catch (e: MessageRefusedException) {\n'
HELD = r'''                        rethrowIfCancelled(e, TAG, "BackupWorker.backupCursors")
                        currentItemsToSync -= holdBack(cursor, e, preferences)
                        continue
                    }
'''
UPLOAD = r'''                    // U-053 (TE-003): delegate confirmed-append + watermark gating to the
                    // named internal seam so tests can exercise this production code directly.
                    // U-088: only a refusal by the server is caught here; any other failure ends the pass as before.
                    // A refusal that arrives in a cancelled run is part of the cancellation and is not noted.
                    try {
''' + UPLOAD_CALL + CATCH + HELD
END_OLD = r'''            Log.i(TAG, "BackupWorker: backup complete, backedUp=$backedUpItems")
            return Result.success(workDataOf(
'''
PASS_ENDED = '            passEnded(cursors.queried(), preferences)\n'
REFUSED_END = '            if (attempt.refused.isNotEmpty()) return endRefused(config.backupType, backedUpItems)\n'
END = PASS_ENDED + REFUSED_END + '\n' + END_OLD
MARK = '        preferences.dataTypePreferences.markRefused(cursor.type)\n'
CLEAR_MARKS = '        preferences.dataTypePreferences.clearRefused(attempt.goneThrough)\n'
STILL_ACTIVE = '        currentCoroutineContext().ensureActive()\n'
MANUAL_END = r'''        if (backupType == BackupType.MANUAL) {
            Log.w(TAG, "BackupWorker: backup ended, the mail server refused $kinds, backedUp=$backedUpItems; failure, no retry")
            return Result.failure(data)
        }
'''
IS_NEW = '        val isNew = runAttemptCount > 0 || !attempt.knownAtStart.containsAll(kinds)\n'
KINDS_DATA = '            .putString(KEY_REFUSED_KINDS, attempt.refused.keys.joinToString(",") { it.name })\n'
FIRST_TEXT = '        attempt.refused.values.first()?.let { builder.putString(KEY_REFUSED_TEXT, it) }\n'
SEAM_KDOC_OLD = r'''    /**
     * Confirmed-append / watermark-gating seam (U-053, TE-003).
'''
NEW_FUNCTIONS = r'''    /**
     * U-088: the mail server has refused a message of [cursor]'s kind. The kind is noted for this pass and
     * marked for the attempts and backups that follow, with one warning whose cause holds the server's whole
     * reply, as the device log had it before. Nothing is recorded for the message (CNTR-MODERNIZATION-007, Rule 6).
     *
     * @return how many rows of the kind now wait for the next backup, the refused one included
     */
    private fun holdBack(cursor: BackupCursors.CursorAndType, e: MessageRefusedException, preferences: Preferences): Int {
        attempt.refuse(cursor.type, e.serverText)
''' + MARK + r'''        Log.w(TAG, "BackupWorker: the mail server refused a message (${cursor.type}); this kind waits for the next backup", e)
        return cursor.cursor.count - cursor.cursor.position
    }

    /**
     * U-088: a pass has ended and nothing but, at most, refusals failed. Every kind it [queried] and did not find
     * refused is gone through, and loses its mark if it had one. A kind that the limit per backup left unqueried
     * keeps its mark.
     */
    private fun passEnded(queried: Set<DataType>, preferences: Preferences) {
        attempt.endPass(queried)
''' + CLEAR_MARKS + r'''    }

    /**
     * U-088: the end of a pass in which the server refused one or more kinds and nothing else failed. Such a pass
     * never ends in success, and a cancelled run ends as a cancellation, not with this result.
     *  - MANUAL: a failure at once, with the data for the screen, and no retry (the product owner's PO-X).
     *  - Every other type (BROADCAST_INTENT too: working assumption WA-3): a retry under the cap of INV-3, and at
     *    the cap a failure with the same data. But if this is the backup's first attempt and every kind refused
     *    in this pass was already marked when the attempt began its work, a failure at once: the next trigger or
     *    period tries again (working assumption WA-4).
     */
    private suspend fun endRefused(backupType: BackupType, backedUpItems: Int): Result {
''' + STILL_ACTIVE + r'''        val kinds = attempt.refused.keys
        val data = refusalData()
''' + MANUAL_END + IS_NEW + r'''        if (!isNew) {
            Log.w(TAG, "BackupWorker: backup ended, the mail server refused $kinds as before, backedUp=$backedUpItems; failure, no retry")
            return Result.failure(data)
        }
        Log.w(TAG, "BackupWorker: backup ended, the mail server refused $kinds, backedUp=$backedUpItems; asking for a retry")
        return retryOrGiveUp(TAG, "BackupWorker", data)
    }

    /**
     * U-088 (AC-6): the data of a refusal's failure: the reason, the refused kinds in the worker's order and the
     * server's filtered text for the first of them, if it gave one. Nothing else of the server's, no folder and no
     * account name.
     */
    private fun refusalData(): androidx.work.Data {
        val builder = androidx.work.Data.Builder()
            .putString(KEY_FAILURE_REASON, REASON_MESSAGE_REFUSED)
''' + KINDS_DATA + FIRST_TEXT + r'''        return builder.build()
    }

'''
SEAM_THROWS_OLD = '     * @throws MailException if [openFolder] or [appendMessages] fails\n'
SEAM_THROWS = r'''     * @throws MailException if [openFolder] or [appendMessages] fails; a [MessageRefusedException] when the server
     *   refuses the message. [backupCursors] catches that one, holds the kind back and goes on with the others (U-088)
'''
SECOND_OLD = r'''                    val newTransport = mailTransportFactory.create()
'''
SECOND = r'''                    attempt.beginPass()   // U-088: the second pass fetches and tries every kind again
                    val newTransport = mailTransportFactory.create()
'''
SECOND_PASS = r'''                        closingTransport(newTransport) {
                            backupCursors(retryCursors, retryConfig, preferences, converter, calendarSyncer, retryItemsToSync)
                        }
'''
SECOND_NOTHING_OLD = r'''                    } else {
                        Result.success(workDataOf(PROGRESS_KEY_BACKED_UP to 0, PROGRESS_KEY_ITEMS_TO_SYNC to 0))
                    }
                } catch (ignored: MailException) {
'''
SECOND_NOTHING = r'''                    } else {
                        passEnded(retryCursors.queried(), preferences)
                        Result.success(workDataOf(PROGRESS_KEY_BACKED_UP to 0, PROGRESS_KEY_ITEMS_TO_SYNC to 0))
                    }
                } catch (ignored: MailException) {
'''
RETRYING = r'''            rethrowIfCancelled(e, TAG, "BackupWorker.fetchAndBackupItems")
            Log.w(TAG, "BackupWorker: MailException — retrying", e)
'''
LOGIN_FAILED = '            Log.w(TAG, "BackupWorker: auth failed (RequiresLoginException)", e)\n'
TYPES = '        val typesToBackup = getEnabledBackupTypes(preferences)\n'
CALENDAR_OLD = '                    // Calendar sync per CALLLOG batch (AC-10c / BackupTask.java:282-284)\n'
FAILED_OLD = r'''            WorkInfo.State.FAILED ->
                BackupState(SmsSyncState.ERROR, 0, 0, backupType, null,
                    MailException("BackupWorker failed"))
            WorkInfo.State.CANCELLED ->
                BackupState(SmsSyncState.CANCELED_BACKUP, 0, 0, backupType, null, null)
'''
FAILED = r'''            WorkInfo.State.FAILED ->
                BackupState(SmsSyncState.ERROR, 0, 0, backupType, null, failureOf(workInfo.outputData))
            WorkInfo.State.CANCELLED ->
                BackupState(SmsSyncState.CANCELED_BACKUP, 0, 0, backupType, null, null)
'''
IS_REFUSAL = '        if (output.getString(BackupWorker.KEY_FAILURE_REASON) != BackupWorker.REASON_MESSAGE_REFUSED) {\n'
FAILURE_OF = r'''    /**
     * U-088: what a failed backup tells the screen. Only a refusal by the mail server has words of its own: the
     * refused kinds and the server's filtered text, read from the worker's named keys. Every other failure is
     * shown as before. The worker's general failure reason can hold a provider's or a library's own text and is
     * never shown.
     */
    private fun failureOf(output: Data): Exception {
''' + IS_REFUSAL + r'''            return MailException("BackupWorker failed")
        }
        val kinds = output.getString(BackupWorker.KEY_REFUSED_KINDS).orEmpty().split(',')
            .mapNotNull { name -> DataType.values().firstOrNull { it.name == name } }
        return RefusedBackupException(kinds, output.getString(BackupWorker.KEY_REFUSED_TEXT))
    }

'''
MAP_STATE_OLD = '    private fun mapBackupProgressState(progressState: String): SmsSyncState? {\n'
ROW_OLD = r'''                } else {
                    final String errorMessage = state.getErrorMessage(getContext().getResources());
                    statusLabel.setText(R.string.status_unknown_error);
'''
ROW = r'''                } else if (state.exception instanceof RefusedBackupException) {
                    // U-088: a backup the mail server refused. The headline is the one of every error.
                    statusLabel.setText(R.string.status_unknown_error);
                    syncDetailsLabel.setText(refusedDetails((RefusedBackupException) state.exception));
                } else {
                    final String errorMessage = state.getErrorMessage(getContext().getResources());
                    statusLabel.setText(R.string.status_unknown_error);
'''
WITH_TEXT = '                : getString(R.string.status_refused_details, kinds, refused.serverText);\n'
DETAILS = r'''    /**
     * U-088: the details of a refused backup. The kinds in brackets are the names the app has for them. The
     * server's text is a format argument, never a format string, and is set as plain text.
     */
    private String refusedDetails(RefusedBackupException refused) {
        final StringBuilder kinds = new StringBuilder();
        for (DataType kind : refused.kinds) {
            if (kinds.length() > 0) kinds.append(", ");
            kinds.append(getString(kind.resId));
        }
        return refused.serverText == null
                ? getString(R.string.status_refused_details_no_reason, kinds)
''' + WITH_TEXT + r'''    }

'''
SET_ATTRS_OLD = '    private void setViewAttributes(final SmsSyncState state) {\n'
U_EDITS = [
    (FOLDER, THROW_OLD, THROW),
    (NOTICE, NOTICE_OLD, NOTICE_NEW),
    (ADAPTER, 'import com.fsck.k9.mail.store.imap.ImapStore;\n',
              'import com.fsck.k9.mail.store.imap.ImapStore;\nimport com.fsck.k9.mail.store.imap.NegativeImapResponseException;\n'),
    (ADAPTER, APPEND_DOC_OLD, APPEND_DOC),
    (ADAPTER, APPEND_TAIL, APPEND_TAIL + CATCH_REFUSAL),
    (ADAPTER, SEAM_DOC_OLD, SEAM_DOC),
    (PORT, PORT_DOC_OLD, PORT_DOC),
    (PORT, PORT_THROWS_OLD, PORT_THROWS),
    (DTP, CLEAR_OLD, CLEAR),
    (BW, 'import com.zegoggles.smssync.mail.transport.MailTransport\n',
         'import com.zegoggles.smssync.mail.transport.MailTransport\nimport com.zegoggles.smssync.mail.transport.MessageRefusedException\n'),
    (BW, TURN_OLD, TURN),
    (BW, NOTHING_OLD, NOTHING),
    (BW, LOOP_DOC_OLD, LOOP_DOC),
    (BW, HEAD_OLD, HEAD),
    (BW, UPLOAD_OLD, UPLOAD),
    (BW, END_OLD, END),
    (BW, SEAM_KDOC_OLD, NEW_FUNCTIONS + SEAM_KDOC_OLD),
    (BW, SEAM_THROWS_OLD, SEAM_THROWS),
    (BW, SECOND_OLD, SECOND),
    (BW, SECOND_NOTHING_OLD, SECOND_NOTHING),
    (MVM, 'import androidx.lifecycle.viewModelScope\n', 'import androidx.lifecycle.viewModelScope\nimport androidx.work.Data\n'),
    (MVM, 'import com.zegoggles.smssync.service.exception.EncryptionDegradedException\n',
          'import com.zegoggles.smssync.service.exception.EncryptionDegradedException\nimport com.zegoggles.smssync.service.exception.RefusedBackupException\n'),
    (MVM, FAILED_OLD, FAILED),
    (MVM, MAP_STATE_OLD, FAILURE_OF + MAP_STATE_OLD),
    (STATUS, 'import com.zegoggles.smssync.activity.events.PerformAction;\n',
             'import com.zegoggles.smssync.activity.events.PerformAction;\nimport com.zegoggles.smssync.mail.DataType;\n'),
    (STATUS, 'import com.zegoggles.smssync.service.exception.EncryptionDegradedException;\n',
             'import com.zegoggles.smssync.service.exception.EncryptionDegradedException;\nimport com.zegoggles.smssync.service.exception.RefusedBackupException;\n'),
    (STATUS, ROW_OLD, ROW),
    (STATUS, SET_ATTRS_OLD, DETAILS + SET_ATTRS_OLD),
]

# ---- B: BUG-057's first criterion, a part of its own (ruling 221) ---------------------------------------------
ASK_AGAIN = '                        currentCoroutineContext().ensureActive()\n'
B57 = r'''                        // BUG-057 (AC-1): the folder is opened here, and the run asks once more whether it is cancelled,
                        // right before the upload. A cancel that came while the folder was being opened (for a run's
                        // first message two logins and a SELECT) begins no upload. The seam opens the folder again and
                        // gets the one the transport has.
                        transport.openFolder(cursor.type, preferences.dataTypePreferences)
''' + ASK_AGAIN
B_EDITS = [
    (BW, '                    try {\n' + UPLOAD_CALL, '                    try {\n' + B57 + UPLOAD_CALL),
]

# ---- the test side ------------------------------------------------------------------------------------------
STORED_OLD = '                if (step.startsWith("$TAG OK")) stored.add(message ?: NO_TEXT)\n'
STORED = r"""                if (step.startsWith("$TAG OK")) {
                    stored.add(message ?: NO_TEXT)
                    storedAs.add(named ?: "?")
                }
"""
S_EDITS = [
    (SERVER, """begins with "+" also reads the message's text; [CLOSE] closes the connection; [pause] waits (BUG-049).
""", """begins with "+" also reads the message's text; [CLOSE] closes the connection; [pause] waits (BUG-049).
 * Every SELECT is answered with [selectReply] (U-088).
"""),
    (SERVER, """    val ended = AtomicInteger()
""", """    val ended = AtomicInteger()
    /** U-088: the messages whose text has arrived, each as its kind and its date, for example "MMS 1700000120". */
    val receivedAs = CopyOnWriteArrayList<String>()
    /** U-088: the messages the server has answered with a final OK, in the same form. */
    val storedAs = CopyOnWriteArrayList<String>()
"""),
    (SERVER, """    var searchReply = "OK done"
""", """    var searchReply = "OK done"

    /** U-088: the final reply to every SELECT, without its tag. */
    @Volatile
    var selectReply = "OK done"
"""),
    (SERVER, """                    "SELECT" -> send("* 0 EXISTS")
""", """                    "SELECT" -> {
                        send("* 0 EXISTS")
                        send("$tag $selectReply")
                        continue
                    }
"""),
    (SERVER, """            var message: Long? = null
""", """            var message: Long? = null
            var named: String? = null
"""),
    (SERVER, STORED_OLD, STORED),
    (SERVER, """                    received.add(message)
""", """                    received.add(message)
                    named = (KIND.find(text)?.groupValues?.get(1) ?: "?") + " " + message
                    receivedAs.add(named)
"""),
    (SERVER, """        private val DATE = Regex("X-smssync-date: ([0-9]+)")
""", """        private val DATE = Regex("X-smssync-date: ([0-9]+)")
        private val KIND = Regex("X-smssync-datatype: ([A-Z]+)")
"""),
]
WORDS = """        assertWithMessage("words the server has read as commands and that are none of IMAP's")
            .that((server.commands.map { it.substringAfter(' ').substringBefore(' ') }.toSet() - IMAP_WORDS).toString()).isEqualTo("[]")
"""
R_EDITS = [
    (APPEND_TEST, """ * BackupWorker on top. What an upload promises: CNTR-MODERNIZATION-007 v3, Rule 6.
""", """ * BackupWorker on top. What an upload promises: CNTR-MODERNIZATION-007, Rule 6. Since story U-088 a refusal has
 * a type of its own, and a refused manual backup ends as a failure at once (RefusedKindsTest has the rest).
"""),
    (APPEND_TEST, """    /** AC-2: the server refuses at once, so the text is never sent. */
    @Test
    fun noInsteadOfTheGoAhead_isAFailedUpload_andTheTextIsNotSent() {
        server.onAppend("$TAG NO [OVERQUOTA] Mailbox is full")
        assertRefusal(failureOf(D), "NO, [OVERQUOTA], Mailbox is full")
        assertThat(server.received).isEmpty()
    }
""", """    /** AC-2: the server refuses at once, instead of the go-ahead. That the text is then not sent: the test of the same connection, below. */
    @Test
    fun noInsteadOfTheGoAhead_isAFailedUpload() {
        server.onAppend("$TAG NO [OVERQUOTA] Mailbox is full")
        assertRefusal(failureOf(D), "NO, [OVERQUOTA], Mailbox is full")
    }
"""),
    (APPEND_TEST, """     * The first refusal has no text, so its reply is the bare status word.
     */
""", """     * The first refusal has no text, so its reply is the bare status word. U-088 (ruling 194): nothing but
     * commands has reached the server, so the text of a message that was refused instead of the go-ahead was
     * not sent; the server would have read its lines as commands.
     */
"""),
    (APPEND_TEST, """        assertThat(upload(D + 2000, folder = folder)).isEqualTo(D + 2000)
        assertThat(server.stored).containsExactly(D + 2000)
""", """        assertThat(upload(D + 2000, folder = folder)).isEqualTo(D + 2000)
""" + WORDS + """        assertThat(server.stored).containsExactly(D + 2000)
"""),
    (APPEND_TEST, """    /** AC-1: a retry is asked for, watermark, record and count do not move, the log names the reason, and the next backup takes the SMS. */
""", """    /** AC-1: watermark, record and count do not move, the log names the reason, and the next backup takes the SMS. U-088: the manual backup fails at once. */
"""),
    (APPEND_TEST, """        assertThat(backup(harness)).isEqualTo("retry; watermark none; 0 recorded; on the server []")
        val reasons = appLines("BackupWorker: MailException — retrying").map { it.throwable?.cause?.message.orEmpty() }
""", """        assertThat(backup(harness)).isEqualTo("failure; watermark none; 0 recorded; on the server []")
        val reasons = appLines("BackupWorker: the mail server refused a message (SMS); this kind waits for the next backup")
            .map { it.throwable?.cause?.message.orEmpty() }
"""),
    (APPEND_TEST, """        assertThat(backup(harness)).isEqualTo("retry; watermark D+0; 1 recorded; on the server [0]")
""", """        assertThat(backup(harness)).isEqualTo("failure; watermark D+0; 1 recorded; on the server [0]")
"""),
    (APPEND_TEST, """    /** The exception of the library's ordinary commands, with the server's words, as the plain MailException. */
    private fun assertRefusal(e: MailException, reply: String) {
        assertThat(e.javaClass).isEqualTo(MailException::class.java)
        assertWithMessage("cause").that(e.cause?.javaClass?.simpleName).isEqualTo("NegativeImapResponseException")
""", """    /** U-088: the port's type for a refusal, which is a MailException; its cause is the library's type for a refused APPEND, with the server's words. */
    private fun assertRefusal(e: MailException, reply: String) {
        assertWithMessage("type of the failure").that(e.javaClass.simpleName).isEqualTo("MessageRefusedException")
        assertWithMessage("cause").that(e.cause?.javaClass?.simpleName).isEqualTo("RefusedAppend")
"""),
    (APPEND_TEST, """        const val PHONE = "+15550510001"
""", """        const val PHONE = "+15550510001"
        /** The commands of IMAP and of the extensions the vendored library can use. */
        val IMAP_WORDS = setOf("CAPABILITY", "NOOP", "LOGOUT", "STARTTLS", "AUTHENTICATE", "LOGIN", "SELECT", "EXAMINE", "CREATE",
            "DELETE", "RENAME", "SUBSCRIBE", "UNSUBSCRIBE", "LIST", "LSUB", "STATUS", "APPEND", "CHECK", "CLOSE", "EXPUNGE", "SEARCH",
            "FETCH", "STORE", "COPY", "UID", "NAMESPACE", "ID", "ENABLE", "COMPRESS", "IDLE", "DONE")
"""),
]
HUNG_TEST = TEST + 'mail/transport/HungConnectionTest.kt'
H_EDITS = [
    (HUNG_TEST, """        assertWithMessage("the refused backup").that(backup(newTransport()))
            .isEqualTo("retry; watermark none; 0 recorded; on the server []")
""", """        assertWithMessage("the refused backup").that(backup(newTransport()))
            .isEqualTo("failure; watermark none; 0 recorded; on the server []")
"""),
]
# BUG-057's part: the two existing tests that name openFolder
TWICE = 'calls=[checkSettings, openFolder, openFolder, appendMessages, openFolder, openFolder, appendMessages, closeFolders]",\n'
ONCE = 'calls=[checkSettings, openFolder, appendMessages, openFolder, appendMessages, closeFolders]",\n'
BT_EDITS = [
    (LATE_TEST, """        assertThat(run.calls).containsExactly("checkSettings", "openFolder", "appendMessages", "closeFolders").inOrder()
""", """        assertThat(run.calls).containsExactly("checkSettings", "openFolder", "openFolder", "appendMessages", "closeFolders").inOrder()
"""),
    (ORDER_TEST, '            "run=1|watermark=1700000002000|' + ONCE, '            "run=1|watermark=1700000002000|' + TWICE),
    (ORDER_TEST, '            "run=2|watermark=1700000003000|calls=[checkSettings, openFolder, appendMessages, closeFolders]",\n',
                 '            "run=2|watermark=1700000003000|calls=[checkSettings, openFolder, openFolder, appendMessages, closeFolders]",\n'),
    (ORDER_TEST, '            "run=3|watermark=1700000005000|' + ONCE, '            "run=3|watermark=1700000005000|' + TWICE),
]

# ---- the blobs of every state -----------------------------------------------------------------------------------
BLOBS = {
    'start': {
        'app/src/main/java/com/zegoggles/smssync/activity/MainViewModel.kt': 'b70e0d004e177af6b3167c934e5537b9e0150324',
        'app/src/main/java/com/zegoggles/smssync/activity/StatusPreference.java': 'c3e0693c7f9bd8bc6450eb89ca8763f6efe91850',
        'app/src/main/java/com/zegoggles/smssync/mail/transport/K9MailTransport.java': 'b13fe7a7b1ef45779f4906d170fd5152ae03a941',
        'app/src/main/java/com/zegoggles/smssync/mail/transport/MailTransport.java': '6234feb262155bf7e2da61605609058e5457bcae',
        'app/src/main/java/com/zegoggles/smssync/mail/transport/MessageRefusedException.java': 'absent',
        'app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java': '4547002f2df19af6a8ab1ee5d69872e46feeb99e',
        'app/src/main/java/com/zegoggles/smssync/service/BackupCursors.java': '2f467770ce18e4e91075f8a00135aa7aa6b1859e',
        'app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt': 'e0f4b4fafd5f44c11405839e43571ca33f04bad2',
        'app/src/main/java/com/zegoggles/smssync/service/WorkerRetry.kt': 'ae5fc6aa8ce74874a9f942ea973640f10f9d42c2',
        'app/src/main/java/com/zegoggles/smssync/service/exception/RefusedBackupException.java': 'absent',
        'app/src/main/res/values/strings.xml': 'a480bb22d8613ac328d5b4e75b36e02ae243d752',
        'app/src/test/java/com/zegoggles/smssync/activity/RefusedBackupScreenTest.kt': 'absent',
        'app/src/test/java/com/zegoggles/smssync/mail/transport/HungConnectionTest.kt': 'f91e8969d51fa4d1fa02a4610c33a0e367aff8f9',
        'app/src/test/java/com/zegoggles/smssync/mail/transport/RefusalTextTest.kt': 'absent',
        'app/src/test/java/com/zegoggles/smssync/mail/transport/RefusedAppendTest.kt': '9e5b38d0fd08c300d1580236f1a58b9a14618111',
        'app/src/test/java/com/zegoggles/smssync/mail/transport/RefusedKindsTest.kt': 'absent',
        'app/src/test/java/com/zegoggles/smssync/mail/transport/ScriptedImapServer.kt': 'ba850354f2deb38f308c9c8d7528fef418175005',
        'app/src/test/java/com/zegoggles/smssync/service/CancelBeforeUploadTest.kt': 'absent',
        'app/src/test/java/com/zegoggles/smssync/service/LateVisibleSmsBackupTest.kt': 'e7abb9e89b21b68f919819c23a6bd5e83b92b576',
        'app/src/test/java/com/zegoggles/smssync/service/LateVisibleSmsRegressionTest.kt': '997a7c679463f7c6dfd2994a931d0575f570ccc3',
        'app/src/test/java/com/zegoggles/smssync/service/RefusedBackupResultTest.kt': 'absent',
        'k9mail-vendored/NOTICE': '84940f3873423457dea2b5a03baf210424ceae41',
        'k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/ImapFolder.java': '3424c53b3cf9dfe4beb60ca108103e7b4fb044b0',
        'k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/NegativeImapResponseException.java': 'd3609013ea16d50b2ce94fd13d4bba622cf55a5b',
    },
    'tests': {
        'app/src/test/java/com/zegoggles/smssync/activity/RefusedBackupScreenTest.kt': '47d8932cc3bf07cab1a0093236837d3f978bba4b',
        'app/src/test/java/com/zegoggles/smssync/mail/transport/HungConnectionTest.kt': '1acca0123fea1e40dd921411aef2bfde223e68a2',
        'app/src/test/java/com/zegoggles/smssync/mail/transport/RefusalTextTest.kt': '2b79ad35046f292815c179e4a2c21bbe30a63c9b',
        'app/src/test/java/com/zegoggles/smssync/mail/transport/RefusedAppendTest.kt': 'd7fbbd280a187bf48c1c9051afb6f5599ed2b718',
        'app/src/test/java/com/zegoggles/smssync/mail/transport/RefusedKindsTest.kt': 'c52ddfa73d610223ffd213d8df791c5c7c07126f',
        'app/src/test/java/com/zegoggles/smssync/mail/transport/ScriptedImapServer.kt': '2750a36bdb34bb22dc52a081a981ba7c9964ae36',
        'app/src/test/java/com/zegoggles/smssync/service/RefusedBackupResultTest.kt': '2ee9f6b058c6f532036416cfd9695eb4341bb766',
    },
    'stub': {
        'app/src/main/java/com/zegoggles/smssync/mail/transport/K9MailTransport.java': 'fb5b04d1b0c08b2fbe6ce96d1d847d964c1b0c35',
        'app/src/main/java/com/zegoggles/smssync/mail/transport/MessageRefusedException.java': 'cdf287442bea1daeabc1a13c9cf774195fd2d8d9',
        'app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java': '9869078cc11f23f79e6d29283a9550bdcc71b4c1',
        'app/src/main/java/com/zegoggles/smssync/service/BackupCursors.java': '02de8df82f8330997335044c11904bcef855c122',
        'app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt': 'f7137fa98ae9bd1f5739769ea00d9d32998af552',
        'app/src/main/java/com/zegoggles/smssync/service/WorkerRetry.kt': '6984435a46648163a3248a05f24f31f479fe6246',
        'app/src/main/java/com/zegoggles/smssync/service/exception/RefusedBackupException.java': '8935e5206297ea3f08dff67832a305c3243bb168',
        'app/src/main/res/values/strings.xml': '958f55f33199976a8fd80dec4aee18af0599c516',
        'k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/NegativeImapResponseException.java': 'bbc6ee7db6d280427aef24cdba2cdf3ffc7e77e3',
    },
    'fixed': {
        'app/src/main/java/com/zegoggles/smssync/activity/MainViewModel.kt': '053c8d6558a5e94a05907182e13c581749e710b8',
        'app/src/main/java/com/zegoggles/smssync/activity/StatusPreference.java': 'c1bc8491b2940106de7fbdb937f6c1ca9b96236e',
        'app/src/main/java/com/zegoggles/smssync/mail/transport/K9MailTransport.java': '46e84e0ca5d744513ebd98428620d3032881b746',
        'app/src/main/java/com/zegoggles/smssync/mail/transport/MailTransport.java': 'b1a585d00dd0a401a4a9129ae267fd00f02c6fce',
        'app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java': 'db5f8ed66aee8e486521a228c34d13d9b94930ad',
        'app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt': '2eb65ab59842b0bb296f9f491a7f3e812a9e573d',
        'k9mail-vendored/NOTICE': 'd6d7b9d5d3e8934299106092f2da0054164f13c8',
        'k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/ImapFolder.java': '9f691db61ab521eb0e234b2557b4893131efbb2e',
    },
    'b57tests': {
        'app/src/test/java/com/zegoggles/smssync/service/CancelBeforeUploadTest.kt': '7df474f157b992d24d6fa40351bce18d58c0be67',
        'app/src/test/java/com/zegoggles/smssync/service/LateVisibleSmsBackupTest.kt': '8378697098ff31174755207de3f2af56561bbab7',
        'app/src/test/java/com/zegoggles/smssync/service/LateVisibleSmsRegressionTest.kt': '67949dbbf04ce324c952ae5bf99aac7a15d6e209',
    },
    'final': {
        'app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt': '7837821def851295e4c10972c40d89da44d0256f',
    },
}
for _before, _after in (('start', 'tests'), ('tests', 'stub'), ('stub', 'fixed'), ('fixed', 'b57tests'), ('b57tests', 'final')):
    BLOBS[_after] = {**BLOBS[_before], **BLOBS[_after]}
PARSER_BLOB, WC_BLOB = 'a6293ab5039da45b762040963733527a9dac5724', '0c10fc2105e1b3b431ba0b158c16c1d7ac9bf727'
# for each injection: the blobs of the files it changes, in the order of their paths
INJECTED = {
    'without': {
        'M-1': ['03ed8a032b334702f7fecc2b37c6ac1a254f1b25'],
        'M-2': ['371aea93c98263f66be45adc728e09c0b0474877'],
        'M-3': ['5f8fb6925b93be942eed881d8f7140759decc78f'],
        'M-4': ['5716ac705b1379e50e86cf10772e786de49261bb'],
        'M-5': ['af1277fecb0a8cd8199c12ab0f2fbe3b61d836a5', 'e27915e9a2221b550047bfaf86eae18c1c1d3506'],
        'M-6': ['2a96ba04ab41f4b6891b503b581560b0dcebf31b'],
        'M-7': ['f526ba7046a27ffe62c70985b72966dbfeb3ec0a'],
        'M-8': ['57db37741e321a9125bc796f207af3d38327541a'],
        'M-9': ['d698ad6d26e97eec38add87825714c2fd61c7f41'],
        'M-10': ['3cba68e0ced9fd45749d626eb9382bbf212d0873'],
        'M-11': ['f19d2e977d3d1e8ccc694ea9a1b11c4a4f3d226b'],
        'M-12': ['76103641b2a088af03d8a99fc739cea4ae30aea7'],
        'M-13': ['c4906927f7f71f36d9c9520e80ad7294d0cc1e9c'],
        'M-14': ['a1aade568df1ec2e50c0cc63b8bee618b8b3458e'],
        'M-15': ['85f4bc8cca24896ead6b2a8c084c77d006020f8d'],
        'M-16': ['b01fb2b490177b0b0adb03cde5830c2dd0951a6e'],
        'M-17': ['649baa1815a7b0bdb99c8f446e056515af04f188'],
        'M-18': ['8967819926b14a462ee386c0075d968840ae4123'],
        'M-19': ['2a05aee027a38160bfcc3359b0a7a0931e1a2850'],
        'M-20': ['495daafe54c4fe7c2305b0df0ad8d071f18a5793'],
        'M-21': ['defd9b78a946441575eb5c59ea9c70bdd6aef02a'],
        'M-22': ['3e74a9a4fc63f021f86cb715dcf7aed4c6ecf6b1'],
        'M-23': ['4e67ba3294bd0e3dab27153189f1858540c9e780'],
        'M-24': ['bb3c98f89d206d2f1a5ef66f8eab202fab8bfee7'],
        'M-25': ['9869078cc11f23f79e6d29283a9550bdcc71b4c1'],
        'M-26': ['65ae904acee6cb7e10a0129ae856b610adafcbba'],
        'M-27': ['0820f36d7bbadfb6e5d9286196cfc21b973e3429'],
        'M-28': ['19206763eee4565ba629bf68bc7266da5a76fd6d'],
        'M-29': ['f9703d0af8998e782957221885b2528f1a9492a2'],
        'M-30': ['ddd85d98ee456921b29b51c1398f26d797277a81'],
        'M-31': ['ac8b3fccaaf11b2cdc9d70bc3e3eb4db87e342ba'],
        'M-32': ['a7098f208c679bb1886796046517c6685fb648be'],
        'M-33': ['16f18fdc6e09d4fd458c7dc556e9c2309ae1941d'],
        'M-34': ['2b444f58c96fb2196f6666c9fd9b9a42d9cc9039'],
        'M-35': ['5cb70662d344dc3e5c6c870bcd53392c42dca89b'],
        'M-36': ['b1513bfb82e7081f5482ef76bb00fb9509e43d78'],
        'R-51-5': ['24b9b2ce80e5383dba326f42368a42feca68421f'],
        'R-49-3': ['522e5209e930f86553490691bde7d088167c5dcd'],
        'R-49-4': ['0c5384293ac0bce1950066854dcd35ef36cf3b23'],
        'R-49-5': ['292e50e6862aa5c84931dc565d9e9c9b6127aea8'],
        'R-86-13': ['15e5d3e81f4150f6e82d2b400905ad74630ae7c0'],
    },
    'with': {
        'M-1': ['da0a408e74db8298586bad286038ce6e9c018432'],
        'M-2': ['7e3e13cc9e1c0344b409028d1cc6e9857fb3dfa4'],
        'M-3': ['1f18ffbe6e4d756f82bdfc43f076c76996746988'],
        'M-4': ['9808e04cca5c074df294210e02617dae852d5384'],
        'M-5': ['af1277fecb0a8cd8199c12ab0f2fbe3b61d836a5', 'e27915e9a2221b550047bfaf86eae18c1c1d3506'],
        'M-6': ['1177cadba7a052582972abdd8eea6cbbcfa419c5'],
        'M-7': ['6c6a6b077f17c44472d919299a61aaf246312fe7'],
        'M-8': ['f0679a77422f631a4ce0c5806695f16865538763'],
        'M-9': ['64d4eed39139c979c1c38e08a51a48ab804b88e3'],
        'M-10': ['3cba68e0ced9fd45749d626eb9382bbf212d0873'],
        'M-11': ['f19d2e977d3d1e8ccc694ea9a1b11c4a4f3d226b'],
        'M-12': ['76103641b2a088af03d8a99fc739cea4ae30aea7'],
        'M-13': ['c4906927f7f71f36d9c9520e80ad7294d0cc1e9c'],
        'M-14': ['a1aade568df1ec2e50c0cc63b8bee618b8b3458e'],
        'M-15': ['9d3a01fdfa4b227bf519010f92e8f6a3471e35e3'],
        'M-16': ['097c105969e8d83baa621dae79cc48ec8783c55f'],
        'M-17': ['aeee809fdf721008796fe0195fca8d85a9deda24'],
        'M-18': ['1131a1b052374958d988465fefcbd65a5526b2e7'],
        'M-19': ['d55f2081dd9b599c47519b328619c1b8f847bad0'],
        'M-20': ['fc1760b99ff1f5f618ec7bc3025ce23d39af1aad'],
        'M-21': ['684b0ecff44203bbd8cbafcb2d2d263e1f90a938'],
        'M-22': ['ad3e92b4c6abfe300bbe3aa1bf47459b4b72d517'],
        'M-23': ['e31c73bb3487120e17257187fab62e73abf63e3d'],
        'M-24': ['c93ca65f346c43b922f64879c6c8021522f54b06'],
        'M-25': ['9869078cc11f23f79e6d29283a9550bdcc71b4c1'],
        'M-26': ['fd31e8882e776aeb9090e192a1187b005b25aa89'],
        'M-27': ['5ea80c1d7cb8d6b312302eb36b71220173c6c983'],
        'M-28': ['aa10dbab94e680930eed63d86fdf1516d20d2aba'],
        'M-29': ['b7ebf7e72e8646c56c109ca81e63e9d2360379c2'],
        'M-30': ['ddd85d98ee456921b29b51c1398f26d797277a81'],
        'M-31': ['ac8b3fccaaf11b2cdc9d70bc3e3eb4db87e342ba'],
        'M-32': ['2585723786e53f774035b13fd8d41ed8c50e42f7'],
        'M-33': ['16f18fdc6e09d4fd458c7dc556e9c2309ae1941d'],
        'M-34': ['89b70c124e4a98dd3354a98bf747d7a4bb40172e'],
        'M-35': ['5cb70662d344dc3e5c6c870bcd53392c42dca89b'],
        'M-36': ['cf95c8d4363e4d95fc3d2803b1e08333a64d2c2a'],
        'MB-1': ['874146efb1455ba1dc17057476e03288cf9567e4'],
        'R-51-5': ['bcfbdbcfeee1035115a0503398e86857d98dd0f2'],
        'R-49-3': ['fcc903b624db72a77a990efb3aeedf3e7c9acf8e'],
        'R-49-4': ['297436a689bc606f6970ac5bb0a53f014036ea23'],
        'R-49-5': ['7ad7e63aec915b173e3e17edfce968beabd1b2ec'],
        'R-86-13': ['b016b9217363697e3ff71b056303f3e9cf8a25af'],
        'R-49-14': ['005150228f59b3255bb7338392a7030944e070bf'],
        'R-49-16': ['382802c26dbacf3d6ba9adef34f5b9197e8611fa'],
    },
}

# ---- the injections: id -> [(file, old, new), ...], each on the complete change -----------------------------------
PARSER, TEXT_FILTER = IMAP + 'ImapResponseParser.java', REFUSED_EX
WC = MAIN + 'service/WorkerCancellation.kt'
HELD_END = '                    }\n'
END_HEAD = '    private suspend fun endRefused(backupType: BackupType, backedUpItems: Int): Result {\n'
ONLY_REFUSAL = '                    // U-088: only a refusal by the server is caught here; any other failure ends the pass as before.\n'
OPEN_TAIL = '            return new BackupFolderHandle(store.openFolder(type, prefs));\n        } catch (XOAuth2AuthenticationFailedException e) {\n'
FILTERED = '                    MessageRefusedException.textToShow(e.getResponseText(), store.userName()), e);\n'
NAME_OUT = r'''        if (userName != null && !userName.isEmpty()) {
            text = Pattern.compile(Pattern.quote(userName), Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE)
                    .matcher(text).replaceAll(Matcher.quoteReplacement(ELLIPSIS));
        }
'''
CUT = r'''        if (text.length() > MAX_SHOWN) {
            int end = MAX_SHOWN - 1;
            if (Character.isHighSurrogate(text.charAt(end - 1))) end--;
            text = text.substring(0, end) + ELLIPSIS;
        }
'''
NOT_CANCELLED = '                        rethrowIfCancelled(e, TAG, "BackupWorker.backupCursors")\n'
IF_SPLIT = '            if (Character.isHighSurrogate(text.charAt(end - 1))) end--;\n'
AS_REFUSAL = '            if (attempt.refused.isNotEmpty()) return endRefused(config.backupType, 0)\n'
UPLOAD51 = '        val confirmedMaxDate: Long = transport.appendMessages(folder, result)\n'
AGAIN = 'backupCursors(retryCursors, retryConfig, preferences, converter, calendarSyncer, retryItemsToSync)\n'
RETHROW_1 = '            rethrowIfCancelled(e, TAG, "BackupWorker.fetchAndBackupItems")\n'
RETHROW_2 = '                    rethrowIfCancelled(ignored, TAG, "BackupWorker.handleAuthError")   // BUG-049, as in fetchAndBackupItems\n'
GRACE = '    if (!workEnded.await(CANCEL_GRACE_MS, TimeUnit.MILLISECONDS)) closeQuietly(transport)\n'
AT_END = '        workEnded.countDown()\n        cancelWatch.complete()\n        closeQuietly(transport)\n'
INJ = {
    'M-1': [(BW, HELD, '                        throw e\n' + HELD_END)],
    'M-2': [(BW, SKIP_KIND, '')],
    'M-3': [(BW, REFUSED_END, '')],
    'M-4': [(BW, CATCH, CATCH.replace('MessageRefusedException', 'MailException')),
            (BW, 'holdBack(cursor, e, preferences)\n', 'holdBack(cursor, e as? MessageRefusedException ?: MessageRefusedException(null, e), preferences)\n')],
    'M-5': [(PARSER, '            throw new NegativeImapResponseException(message, alertText);\n',
                     '            throw new NegativeImapResponseException.RefusedAppend(message, response);\n'),
            (ADAPTER, OPEN_TAIL, OPEN_TAIL.replace('        } catch (XOAuth2', '        } catch (NegativeImapResponseException.RefusedAppend e) {\n'
                                                   '            throw new MessageRefusedException(null, e);\n        } catch (XOAuth2'))],
    'M-6': [(BW, SKIP_KIND, '                if (cursor.type in attempt.refused) {\n'
                            '                    if (cursor.type == DataType.SMS) preferences.dataTypePreferences.recordExaminedSms(cursor.cursor)\n'
                            '                    continue\n                }\n')],
    'M-7': [(BW, IS_NEW, '        val isNew = true\n')],
    'M-8': [(BW, IS_NEW, '        val isNew = runAttemptCount > 0 || attempt.knownAtStart.none { it in kinds }\n')],
    'M-9': [(BW, TYPES, TYPES[:-1] + '.apply { removeAll(preferences.dataTypePreferences.refused) }\n')],
    'M-10': [(ADAPTER, FILTERED, '                    e.getResponseText(), e);\n')],
    'M-11': [(TEXT_FILTER, NAME_OUT + CUT, CUT + NAME_OUT)],
    'M-12': [(STATUS, WITH_TEXT, '                : String.format(refused.serverText, kinds);\n')],
    'M-13': [(MVM, IS_REFUSAL, '        if (true) {\n')],
    'M-14': [(FOLDER, GO_AHEAD_IF, GO_AHEAD_IF.replace('response.isContinuationRequested()', 'response.isContinuationRequested() || '
              '(response.getTag() != null && !ImapResponseParser.equalsIgnoreCase(response.get(0), Responses.OK))'))],
    'M-15': [(BW, MANUAL_END, '')],
    'M-16': [(BW, HELD, HELD.replace('                        continue\n', '                        if (config.backupType == BackupType.MANUAL) '
              'return endRefused(config.backupType, backedUpItems)\n                        continue\n'))],
    'M-17': [(BW, IS_NEW, '        val isNew = false\n')],
    'M-18': [(BW, RETRYING, RETHROW_1 + '            if (config.backupType == BackupType.MANUAL) '
              'return Result.failure(workDataOf(KEY_FAILURE_REASON to "manual_ends_at_once"))\n' + RETRYING[len(RETHROW_1):])],
    'M-19': [(BW, MARK, '        if (BackupType.MANUAL.name !in tags) preferences.dataTypePreferences.markRefused(cursor.type)\n')],
    'M-20': [(BW, CLEAR_MARKS, '')],
    'M-21': [(BW, RETRYING, RETHROW_1 + AS_REFUSAL + RETRYING[len(RETHROW_1):]), (BW, LOGIN_FAILED, AS_REFUSAL + LOGIN_FAILED)],
    'M-22': [(BW, HELD, HELD[:-len(HELD_END)] + '                    } catch (e: MailException) {\n'
              '                        if (attempt.refused.isEmpty()) throw e\n                        continue\n' + HELD_END)],
    'M-23': [(BW, SECOND_PASS, SECOND_PASS[:-1] + '.let { if (attempt.refused.isEmpty()) it else '
              'Result.failure(workDataOf(KEY_FAILURE_REASON to "auth_error_after_refresh")) }\n')],
    'M-24': [(BW, FIRST_TEXT, FIRST_TEXT.replace('.first()', '.last()'))],
    'M-25': [(DTP, FORGET, '')],
    'M-26': [(BW, PASS_ENDED + REFUSED_END, '            passEnded(EnumSet.allOf(DataType::class.java), preferences)\n' + REFUSED_END)],
    'M-27': [(BW, HELD, HELD[:-len(HELD_END)] + '                    } catch (e: RuntimeException) {\n                        continue\n' + HELD_END)],
    'M-28': [(BW, END_HEAD + STILL_ACTIVE, END_HEAD)],
    'M-29': [(BW, ONLY_REFUSAL, '                    if (cursor.type == DataType.CALLLOG && calendarSyncer != null) calendarSyncer.syncCalendar(result)\n' + ONLY_REFUSAL)],
    'M-30': [(TEXT_FILTER, '        if (userName != null && !userName.isEmpty()) {\n', '        if (userName != null) {\n')],
    'M-31': [(MVM, IS_REFUSAL, '        if (false) {\n')],
    'M-32': [(BW, KINDS_DATA, '            .putString(KEY_REFUSED_KINDS, attempt.refused.keys.first().name)\n')],
    # beyond the story's table: the adapter's own decision, so that every test of the port's type is seen failing under a fault
    'M-33': [(ADAPTER, CATCH_REFUSAL, '')],
    # for the guards W14 and X10, and for AC-2's count (Amendment A1)
    'M-34': [(BW, HELD, HELD[len(NOT_CANCELLED):])],
    'M-35': [(TEXT_FILTER, IF_SPLIT, '')],
    'M-36': [(BW, 'currentItemsToSync -= holdBack(cursor, e, preferences)\n', 'holdBack(cursor, e, preferences)\n')],
    # BUG-057's part
    'MB-1': [(BW, B57, B57[:-len(ASK_AGAIN)])],
    # run again, word for word from the tools of BUG-051, BUG-049 and U-086
    'R-51-5': [(BW, UPLOAD51, '        dataTypePreferences.setMaxSyncedDateAfterAppend(type, result.maxDate, result.mapList)\n' + UPLOAD51)],
    'R-49-3': [(BW, RETHROW_1, '')],
    'R-49-4': [(BW, RETHROW_2, '')],
    'R-49-5': [(BW, SECOND_PASS, '                        ' + AGAIN)],
    'R-86-13': [(BW, AGAIN, 'BackupTurn.take({}) { ' + AGAIN[:-1] + ' }\n')],
    'R-49-14': [(WC, GRACE, '    closeQuietly(transport)\n')],
    'R-49-16': [(WC, AT_END, '        cancelWatch.complete()\n        closeQuietly(transport)\n')],
}
B57_ONLY = ('MB-1', 'R-49-14', 'R-49-16')   # the runs that go when BUG-057's part goes

# ---- the tests, and what each run must show ----------------------------------------------------------------------
PKG = 'com.zegoggles.smssync.'
A, X, K = PKG + 'mail.transport.RefusedAppendTest', PKG + 'mail.transport.RefusalTextTest', PKG + 'mail.transport.RefusedKindsTest'
W, S, C = PKG + 'service.RefusedBackupResultTest', PKG + 'activity.RefusedBackupScreenTest', PKG + 'service.CancelBeforeUploadTest'
HUNG, WAIT, SHOWN = PKG + 'mail.transport.HungConnectionTest', PKG + 'service.BackupsWaitTest', PKG + 'activity.FinishedRunScreenTest'
LATE, ORDER = PKG + 'service.LateVisibleSmsBackupTest', PKG + 'service.LateVisibleSmsRegressionTest'
A_NO, A_BAD, A_NOGO = 'noAfterTheText_isAFailedUpload', 'badAfterTheText_isAFailedUpload', 'noInsteadOfTheGoAhead_isAFailedUpload'
A_LOGIN, A_TAG = 'refusalThatNamesALogin_isStillAMailException', 'refusalUnderAnotherTag_isAFailedUpload'
A_SAME = 'afterARefusal_theNextUploadUsesTheSameConnection'
A_SEVERAL = 'severalMessagesInOneCall_theSecondRefused_theCallFails'
A_SMS, A_THREE = 'refusedSms_leavesNoTrace_andTheNextBackupTakesIt', 'secondOfThreeSmsRefused_theFirstCounts_theOthersWaitForTheNextBackup'
A_SEARCH, A_MALFORMED = 'searchRefusedAfterTheOk_theUploadFails_andIsRepeated', 'malformedReply_failsTheBackupAtOnce_andLeavesNoTrace'
X1, X2, X3 = 'refusedAppend_isAMessageRefusedException_withTheServersWords', 'replyWithoutWords_hasNoText', 'controlCharactersAndLineBreaks_becomeOneSpace'
X4, X5, X6 = 'longText_isCutTo200_andEndsInAnEllipsis', 'userName_isReplacedInAnyCase_beforeTheTextIsCut', 'otherStatusWord_isARefusalWithoutText'
X7, X8 = 'formatCharactersAndMarkup_arePassedOnAsTheyAre', 'searchRefusedAfterTheOk_isNotARefusal_norIsARefusedSelect'
X9, X10 = 'emptyOrMissingUserName_replacesNothing', 'noCharacterIsCutInHalf'
K1, K2 = 'secondSmsRefused_theOtherKindsAreBackedUp_manual', 'secondSmsRefused_theOtherKindsAreBackedUp_regular'
K3, K4 = 'firstMmsRefused_theCallIsBackedUp_andTheSecondMmsIsNotOffered', 'firstCallRefused_theSmsIsStored_andTheSecondCallIsNotOffered'
K5, K6, K7 = 'everyKindRefused_threeAppends_nothingStored', 'refusalWithoutTheGoAhead_doesTheSame', 'nextBackup_takesTheHeldBackSms_andNothingTwice'
K8A, K8B = 'connectionEndsDuringTheFirstSms_isARetry_andNoOtherKindIsOffered', 'searchRefusedAfterTheOk_isARetry_andNoOtherKindIsOffered'
K8C, K8D = 'replyThatCannotBeRead_failsAtOnce_andNoOtherKindIsOffered', 'folderThatCannotBeOpened_isARetry_andNothingIsOffered'
K8E = 'smsRefused_thenTheConnectionEndsDuringTheFirstMms_isARetry_andNoCallIsOffered'
W1, W2 = 'manualRefusal_failsAtOnce_whateverTheAttempt_newOrKnown', 'quietNewRefusal_retriesAtAttempts0To3'
W3, W4 = 'quietNewRefusal_givesUpAtTheCap_withTheRefusalsData', 'quietKnownRefusal_firstAttempt_failsWithoutRetries'
W5, W6 = 'knownRefusalOfOneKind_doesNotStopTheRetriesOfANewOne', 'refusal_writesAMark_alsoInAManualBackup_andAKindGoneThroughLosesIt'
W7, W8 = 'kindWithoutRows_isGoneThrough_andLosesItsMark_alsoWhenNothingIsBackedUp', 'kindTheLimitLeftOut_keepsItsMark'
W9, W10, W11 = 'resetAndAccountRemoval_forgetTheMarks', 'noMarkKeepsAKindOutOfARun', 'refusalInTheSecondPass_endsAsInTheFirst'
W12, W13 = 'refusalThenALoginError_isAuthFailed', 'refusalThenACancelDuringTheNextKind_endsAsACancellation'
W14, W15 = 'refusalThatArrivesInACancelledRun_isNotNoted', 'manualConnectionError_retriesAsBefore'
W16, W17 = 'manualConnectionErrorAfterARefusal_retriesAsBefore', 'failureData_holdsTheReason_theKindsInOrder_andTheFirstText'
W18, W19 = 'refusedCall_hasNoCalendarEntry_andAStoredOneHas', 'attemptOutcome_isKnownAfterASuccess_ARetry_AndAFailure'
W20 = 'secondPassThatFindsNothing_goesThroughItsKinds_andRemovesTheirMarks'
S1, S2 = 'refusedBackup_showsTheKindAndTheServersWords', 'refusedBackupWithoutWords_saysThatTheServerGaveNoReason'
S3, S4, S5 = 'serversWords_areShownCharacterForCharacter', 'otherFailures_areShownAsBefore', 'realRefusedManualBackup_endsAfterOneAttempt_withTheReason'
C1 = 'cancelledWhileTheFolderIsBeingOpened_neverUploads_andTheNextBackupTakesTheSms'
H_CANCEL = 'cancelledWhileItWaitsForTheServer_endsCancelled_andTheNextBackupIsServed'
H_IN_TIME = 'cancelledDuringAnUploadTheServerConfirmsInTime_theMessageCounts_andIsNotUploadedAgain'
H_SECOND_TRY = 'cancelledInTheSecondAttemptAfterARefusedLogin_theSecondTransportIsClosedToo'
H_SECOND_FAILS = 'secondAttemptFailsWhileTheRunIsNotCancelled_keepsItsMapping_andItsTransportIsClosedOnTheRunsThread'
H_REFUSED = 'afterARefusedBackup_noConnectionOfTheRunIsLeftOpen'
H_TRICKLE = 'serverThatNeverEndsItsAnswer_theUploadFailsAtTheLimit_andTheNextBackupTakesTheSms'
CASES = {
    A: {A_NO, A_BAD, A_NOGO, A_LOGIN, A_TAG, A_SAME, 'severalMessagesInOneCall_theSecondRefused_theCallFails',
        'okWithAppendUid_isStored_withoutASearch', 'okWithoutAppendUid_isStored_andTheMessageIsLookedUp', 'untaggedLinesBeforeTheOk_decideNothing',
        'connectionClosedBeforeTheReply_isAnIoError', A_SMS, A_THREE, A_SEARCH, A_MALFORMED},
    X: {X1, X2, X3, X4, X5, X6, X7, X8, X9, X10},
    K: {K1, K2, K3, K4, K5, K6, K7, K8A, K8B, K8C, K8D, K8E},
    W: {W1, W2, W3, W4, W5, W6, W7, W8, W9, W10, W11, W12, W13, W14, W15, W16, W17, W18, W19, W20},
    S: {S1, S2, S3, S4, S5},
    C: {C1},
    HUNG: 10, WAIT: 30, SHOWN: 9, LATE: 26, ORDER: 3,   # the other classes: the number of their tests
}
# what a failure must hold: the asserting line's own message and a piece of the value that was found ('' = any failure)
PLAIN = ('type of the failure', 'MailException')
NOT_THE_TYPE = 'MailException: <none>'
ONLY_FIRST = '[SMS+0]'
AS_ANY_ERROR = 'Error during backup/restore'
NEVER_ENDS = ('the refused backup has ended within 30000 ms',)
REAL_ROW = "the row after the real worker's refused backup"
ON_MANUAL, ON_REGULAR = 'on the server after the MANUAL backup', 'on the server after the REGULAR backup'
ON_MMS, ON_CALL = 'on the server after a backup whose first MMS was refused', 'on the server after a backup whose first call was refused'
FULL, NO_GO = 'offered to the server when the mailbox is full', 'on the server after a refusal without the go-ahead'
NEXT, THEN_LOST = 'offered to the server by the next backup', 'a backup with a refused SMS whose connection then ended during its first MMS'
LOST, NO_SEARCH = 'a backup whose connection ended during its first SMS', 'a backup whose search after the OK was refused'
UNREADABLE, LOCKED = 'a backup whose reply could not be read', 'a backup whose folder could not be opened'
END_MANUAL, END_REGULAR = 'end of the MANUAL backup', 'end of the REGULAR backup'
END_MMS, END_FULL = 'end of a backup whose first MMS was refused', 'end of the backup when the mailbox is full'
END_NO_GO = 'end of a backup with a refusal without the go-ahead'
MANUAL_NEW, MANUAL_KNOWN = 'end of a refused MANUAL backup at attempt 0, the refusal new', 'end of a refused MANUAL backup at attempt 0, the refusal known'
QUIET_NEW, AT_CAP = 'end of a refused REGULAR backup at attempt 0, the refusal new', 'end of a refused REGULAR backup at attempt 4'
KNOWN_FIRST = 'end of the first attempt of a REGULAR backup whose refusal was known'
KNOWN_SECOND = 'end of the second attempt of a REGULAR backup whose refusal was known'
MIXED = 'end of a REGULAR backup with a known refusal (MMS) and a new one (SMS)'
MARKED, UNMARKED = 'marks after a refused MANUAL backup', 'marks after the backup the server took'
NOTHING, RESET = 'marks after a backup with nothing to back up', 'marks after clearLastSyncData()'
SECOND_NOTHING_LEFT = ('marks after a second pass that found nothing to upload', '[SMS]')
SECOND_REGULAR, SECOND_MANUAL = 'end of a REGULAR backup refused in its second pass', 'end of a MANUAL backup refused in its second pass'
LOGIN, CANCELLED = 'kinds offered when a login is refused after a refusal', 'end of a backup that was cancelled during its MMS, after a refused SMS'
CONNECTION = 'end of a MANUAL backup with a connection error at attempt 0'
BOTH = 'a MANUAL backup with a refused SMS and then a connection error, at attempt 0'
DATA = 'data of a failure with a refused SMS and a refused call'
OUT_QUIET = 'outcome of a REGULAR attempt that asked for a retry after a refusal'
OUT_MANUAL, OUT_LOST = 'outcome of a MANUAL attempt that failed on a refusal', 'outcome of an attempt that asked for a retry after a connection error'
ROW_SMS, ROW_NONE = 'the row after a backup whose SMS was refused', 'the row after a backup whose SMS was refused without a reason'
ROW_TRICKY = 'the row after a refusal whose words hold format characters, markup and a link'
RED_A = {A_NO: PLAIN, A_BAD: PLAIN, A_NOGO: PLAIN, A_LOGIN: PLAIN, A_TAG: PLAIN,
         A_SMS: ('retry; watermark none; 0 recorded',), A_THREE: ('retry; watermark D+0; 1 recorded',)}
RED_X = {X1: ('what the port gives for "NO [OVERQUOTA] Mailbox is full"', NOT_THE_TYPE), X2: ('what the port gives for a reply without words (2 characters)', NOT_THE_TYPE),
         X3: ('what the port gives for a reply with a line feed and a tab', NOT_THE_TYPE), X4: ('what the port gives for a text of 300 characters', NOT_THE_TYPE),
         X5: ('what the port gives for a text with the user name', NOT_THE_TYPE), X6: ('what the port gives for the final reply "FOO bar baz"', NOT_THE_TYPE),
         X7: ('what the port gives for a text with format characters, markup and a link', NOT_THE_TYPE)}
RED_K = {K1: (ON_MANUAL, ONLY_FIRST), K2: (ON_REGULAR, ONLY_FIRST), K3: (ON_MMS, '[]'), K5: (FULL, ONLY_FIRST), K6: (NO_GO, ONLY_FIRST),
         K7: (NEXT, '[SMS+1, SMS+2, MMS+120, CALLLOG+300]'), K8E: (THEN_LOST, 'retry [SMS+0] SMS none')}
WANT = {
    'RED': {A: RED_A, X: RED_X, K: RED_K,
            W: {W1: (MANUAL_NEW, 'retry'), W3: (AT_CAP, 'failure(backoff_cap_exceeded)'), W4: (KNOWN_FIRST, 'retry'), W6: (MARKED, '[]'),
                W7: (NOTHING, '[SMS, MMS, CALLLOG]'), W9: (RESET, '[SMS, MMS, CALLLOG]'), W11: (SECOND_REGULAR, 'failure(auth_error_after_refresh)'),
                W12: (LOGIN, 'retry [SMS]'), W13: (CANCELLED, 'retry'), W16: (BOTH, 'retry [SMS]'), W17: (DATA, 'no failure: retry'),
                W19: (OUT_QUIET, 'backup=false successful=false refused=[] through=[] otherFailure=false'), W20: SECOND_NOTHING_LEFT},
            S: {S1: (ROW_SMS, AS_ANY_ERROR), S2: (ROW_NONE, AS_ANY_ERROR), S3: (ROW_TRICKY, AS_ANY_ERROR), S5: NEVER_ENDS},
            HUNG: {H_REFUSED: ('the refused backup', 'retry; watermark none; 0 recorded')}},
    'FIXED': {A: {}, X: {}, K: {}, W: {}, S: {}, HUNG: {}},
    'FINAL': {A: {}, X: {}, K: {}, W: {}, S: {}, HUNG: {}, C: {}, LATE: {}, ORDER: {}},
    'B57-RED': {C: {C1: ('uploads of a backup that was cancelled while its folder was being opened',)},
                LATE: {'ac19_onlyRowsWithinWAreReturned_oneExtraQuery_noExtraServerCall': ''}, ORDER: {'ac6_inOrderSequence_isTheStartCommitSequence': ''}},
    'M-1': {A: {A_SMS: ('retry; watermark none; 0 recorded',), A_THREE: ('retry; watermark D+0; 1 recorded',)}, X: {}, K: RED_K,
            W: {W1: (MANUAL_NEW, 'retry'), W3: (AT_CAP, 'failure(backoff_cap_exceeded)'), W4: (KNOWN_FIRST, 'retry'), W6: (MARKED, '[]'),
                W11: (SECOND_REGULAR, 'failure(auth_error_after_refresh)'), W12: (LOGIN, 'retry [SMS]'), W13: (CANCELLED, 'retry'),
                W16: (BOTH, 'retry [SMS]'), W17: (DATA, 'no failure: retry'), W19: (OUT_QUIET, 'refused=[] through=[] otherFailure=true')},
            S: {S5: NEVER_ENDS}},
    'M-2': {A: {A_THREE: ('on the server [0, 2]',)}, X: {},
            K: {K1: (ON_MANUAL, '[SMS+0, SMS+2, MMS+120, CALLLOG+300]'), K2: (ON_REGULAR, '[SMS+0, SMS+2, MMS+120, CALLLOG+300]'), K3: (ON_MMS, '[MMS+180, CALLLOG+300]'),
                K4: (ON_CALL, '[SMS+0, CALLLOG+360]'), K6: (NO_GO, '[SMS+0, SMS+2, MMS+120, CALLLOG+300]'), K7: (NEXT, '[SMS+1]')}, W: {}, S: {}},
    'M-3': {A: {A_SMS: ('success, 0 backed up; watermark none',), A_THREE: ('success, 1 backed up; watermark D+0; 1 recorded',)}, X: {},
            K: {K1: (END_MANUAL, 'success'), K2: (END_REGULAR, 'success'), K3: (END_MMS, 'success'), K5: (END_FULL, 'success'), K6: (END_NO_GO, 'success')},
            W: {W1: (MANUAL_NEW, 'success'), W2: (QUIET_NEW, 'success'), W3: (AT_CAP, 'success'), W4: (KNOWN_FIRST, 'success'), W5: (MIXED, 'success'),
                W11: (SECOND_REGULAR, 'success'), W13: (CANCELLED, 'success'), W17: (DATA, 'no failure: success')},
            S: {S5: (REAL_ROW, 'FINISHED_BACKUP')}},
    'M-4': {A: {A_SEARCH: ('failure; watermark none; 0 recorded; on the server [0]',)}, X: {},
            K: {K8A: (LOST, 'failure(message_refused) [SMS+0, MMS+120]'), K8B: (NO_SEARCH, 'failure(message_refused) [SMS+0, MMS+120]'),
                K8D: (LOCKED, 'failure(message_refused) 0 APPEND'), K8E: (THEN_LOST, 'failure(message_refused) [SMS+0, MMS+120, CALLLOG+300]')},
            W: {W15: (CONNECTION, 'failure(message_refused)'), W16: (BOTH, 'failure(message_refused) [SMS, MMS, CALLLOG]'), W19: (OUT_LOST, 'refused=[MMS]')}, S: {}},
    'M-5': {A: {A_SEARCH: ('failure; watermark none; 0 recorded; on the server [0]',)},
            X: {X8: ('what the port gives when the search after the OK is refused', 'MessageRefusedException')},
            K: {K8B: (NO_SEARCH, 'failure(message_refused) [SMS+0, MMS+120]'), K8D: (LOCKED, 'failure(message_refused) 0 APPEND')}, W: {}, S: {}},
    'M-6': {A: {A_THREE: ('failure; watermark D+0; 2 recorded',)}, X: {},
            K: {K1: ('what the MANUAL backup left', '2 recorded'), K2: ('what the REGULAR backup left', '2 recorded'),
                K6: ('what a backup with a refusal without the go-ahead left', '2 recorded'), K7: (NEXT, '[SMS+1]')}, W: {}, S: {}},
    'M-7': {A: {}, X: {}, K: {}, W: {W4: (KNOWN_FIRST, 'retry')}, S: {}},
    'M-8': {A: {}, X: {}, K: {}, W: {W5: (MIXED, 'failure(message_refused)')}, S: {}},
    'M-9': {A: {A_SMS: ('success, 0 backed up; watermark none',), A_THREE: ('success, 0 backed up; watermark D+0; 1 recorded',)}, X: {}, K: {K7: (NEXT, '[]')},
            W: {W1: (MANUAL_KNOWN, 'success'), W4: (KNOWN_FIRST, 'success'), W6: (UNMARKED, '[SMS]'), W7: ('end of a backup with nothing to back up', 'failure('),
                W10: ('end of a backup whose kinds were all marked', 'failure('), W16: ('a MANUAL backup with a refused SMS and then a connection error, at attempt 4', '[MMS]'),
                W18: ('calendar entries of a stored call',), W19: (OUT_LOST, 'successful=true'), W20: SECOND_NOTHING_LEFT}, S: {}},
    'M-10': {A: {}, X: {X2: ('what the port gives for a reply without words (7 characters)',), X3: ('what the port gives for a reply with a line feed and a tab',),
                        X4: ('what the port gives for a text of 300 characters',), X5: ('what the port gives for a text with the user name', 'USER and User')}, K: {}, W: {}, S: {}},
    'M-11': {A: {}, X: {X5: ('what the port gives for a text with the user name across the limit', 'us\u2026')}, K: {}, W: {}, S: {}},
    'M-12': {A: {}, X: {}, K: {}, W: {}, S: {S1: (ROW_SMS, 'ERROR: Error, Mailbox is full'), S3: '', S5: (REAL_ROW, 'ERROR: Error, Mailbox is full')}},
    'M-13': {A: {}, X: {}, K: {}, W: {}, S: {S1: (ROW_SMS, AS_ANY_ERROR), S2: (ROW_NONE, AS_ANY_ERROR), S3: (ROW_TRICKY, AS_ANY_ERROR), S5: (REAL_ROW, AS_ANY_ERROR)}},
    'M-14': {A: {A_SAME: ("words the server has read as commands and that are none of IMAP's",)}, X: {}, K: {}, W: {}, S: {}},
    'M-15': {A: {A_SMS: ('retry; watermark none; 0 recorded',), A_THREE: ('retry; watermark D+0; 1 recorded',)}, X: {},
             K: {K1: (END_MANUAL, 'retry'), K3: (END_MMS, 'retry'), K5: (END_FULL, 'retry'), K6: (END_NO_GO, 'retry')},
             W: {W1: (MANUAL_NEW, 'retry'), W11: (SECOND_MANUAL, 'retry'), W17: (DATA, 'no failure: retry')}, S: {S5: NEVER_ENDS}},
    'M-16': {A: {}, X: {}, K: {K1: (ON_MANUAL, ONLY_FIRST), K3: (ON_MMS, '[]'), K5: (FULL, ONLY_FIRST), K6: (NO_GO, ONLY_FIRST),
                               K7: (NEXT, '[SMS+1, SMS+2, MMS+120, CALLLOG+300]'), K8E: (THEN_LOST, 'failure(message_refused) [SMS+0] SMS none')},
             W: {W12: (LOGIN, 'failure(message_refused) [SMS]'), W13: (CANCELLED, 'failure(message_refused)'), W16: (BOTH, 'failure(message_refused) [SMS]'),
                 W17: (DATA, 'refused_kinds=SMS; refused_text'), W19: (OUT_MANUAL, 'through=[] otherFailure=true')},
             S: {S5: (REAL_ROW, 'message (SMS)')}},
    'M-17': {A: {}, X: {}, K: {K2: (END_REGULAR, 'failure(message_refused)')},
             W: {W2: (QUIET_NEW, 'failure(message_refused)'), W4: (KNOWN_SECOND, 'failure(message_refused)'), W5: (MIXED, 'failure(message_refused)'),
                 W11: (SECOND_REGULAR, 'failure(message_refused)')}, S: {}},
    'M-18': {A: {A_SEARCH: ('failure; watermark none; 0 recorded; on the server [0]',)}, X: {},
             K: {K8A: (LOST, 'failure(manual_ends_at_once)'), K8B: (NO_SEARCH, 'failure(manual_ends_at_once)'), K8D: (LOCKED, 'failure(manual_ends_at_once)'),
                 K8E: (THEN_LOST, 'failure(manual_ends_at_once)')},
             W: {W15: (CONNECTION, 'failure(manual_ends_at_once)'), W16: (BOTH, 'failure(manual_ends_at_once)')}, S: {}},
    'M-19': {A: {}, X: {}, K: {K1: ('what the MANUAL backup left', 'marked []'), K3: ('what a backup left whose first MMS was refused', 'marked []'),
                               K5: ('what the backup left when the mailbox is full', 'marked []'), K6: ('what a backup with a refusal without the go-ahead left', 'marked []'),
                               K8E: (THEN_LOST, 'marked []')},
             W: {W6: (MARKED, '[]'), W13: ('marks the cancelled backup left', '[]')}, S: {}},
    'M-20': {A: {}, X: {}, K: {K7: ('what the next backup left', 'marked [SMS]')}, W: {W6: (UNMARKED, '[SMS]'), W7: (NOTHING, '[SMS, MMS, CALLLOG]'), W20: SECOND_NOTHING_LEFT}, S: {}},
    'M-21': {A: {}, X: {}, K: {K8E: (THEN_LOST, 'failure(message_refused) [SMS+0, MMS+120] SMS none')},
             W: {W12: (LOGIN, 'failure(message_refused) [SMS, MMS]'), W16: (BOTH, 'failure(message_refused) [SMS, MMS]')}, S: {}},
    'M-22': {A: {}, X: {}, K: {K8E: (THEN_LOST, 'failure(message_refused) [SMS+0, MMS+120, CALLLOG+300]')}, W: {W16: (BOTH, 'failure(message_refused) [SMS, MMS, CALLLOG]')}, S: {}},
    'M-23': {A: {}, X: {}, K: {}, W: {W11: (SECOND_REGULAR, 'failure(auth_error_after_refresh)')}, S: {}},
    'M-24': {A: {}, X: {}, K: {}, W: {W17: (DATA, 'refused_text=Calls are closed')}, S: {}},
    'M-25': {A: {}, X: {}, K: {}, W: {W9: (RESET, '[SMS, MMS, CALLLOG]')}, S: {}},
    'M-26': {A: {}, X: {}, K: {}, W: {W8: ('marks after a backup that did not query the MMS', '[]'),
                                     W19: ('outcome of a successful attempt whose limit left two kinds unqueried', 'through=[SMS, MMS, CALLLOG]')}, S: {}},
    'M-27': {A: {A_MALFORMED: ('success, 0 backed up; watermark none',)}, X: {}, K: {K8C: (UNREADABLE, 'success [SMS+0, MMS+120]')},
             W: {W19: ('end of an attempt with an unchecked exception', 'success')}, S: {}},
    'M-28': {A: {}, X: {}, K: {}, W: {W13: (CANCELLED, 'failure(message_refused)')}, S: {}},
    'M-29': {A: {}, X: {}, K: {}, W: {W18: ('calendar entries of a refused call',)}, S: {}},
    'M-30': {A: {}, X: {X9: ('the text with an empty user name',)}, K: {}, W: {}, S: {}},
    'M-31': {A: {}, X: {}, K: {}, W: {}, S: {S4: ('the row after a failed backup with the reason of 20 characters', 'The mail server refused a message')},
             SHOWN: {'failedBackup_isStillAnError': ('The mail server refused a message',)}},
    'M-32': {A: {}, X: {}, K: {}, W: {W17: (DATA, 'refused_kinds=SMS; refused_text')}, S: {S5: (REAL_ROW, 'message (SMS)')}},
    'M-33': {A: RED_A, X: RED_X, K: RED_K, W: {}, S: {}},
    'M-34': {A: {}, X: {}, K: {}, W: {W14: ('marks after a refusal in a cancelled run', '[SMS]')}, S: {}},
    'M-35': {A: {}, X: {X10: ('length, last character and the one before it, of 300 units cut after an even number', '200 true false')}, K: {}, W: {}, S: {}},
    'M-36': {A: {}, X: {}, K: {K1: ('counts the MANUAL backup published', '2 of 5 MMS'), K2: ('counts the REGULAR backup published', '2 of 5 MMS')}, W: {}, S: {}},
    'MB-1': {C: {C1: ('uploads of a backup that was cancelled while its folder was being opened',)}, LATE: {}, ORDER: {}},
    'R-51-5': {A: {A_SMS: ('failure; watermark D+0; 1 recorded',), A_THREE: ('failure; watermark D+1; 2 recorded',), A_SEARCH: '', A_MALFORMED: ''},
               HUNG: {H_CANCEL: ('what the cancelled backup left', 'watermark D+0; 1 recorded'), H_REFUSED: ('the refused backup', 'failure; watermark D+0; 1 recorded'),
                      H_TRICKLE: ('the backup against the server that never ends its answer', 'retry; watermark D+0; 1 recorded')}},
    'R-49-3': {HUNG: {H_CANCEL: ('end of the cancelled backup', 'retry')}},
    'R-49-4': {HUNG: {H_SECOND_TRY: ('end of the backup that was cancelled in its second attempt', 'failure(auth_error_after_refresh)')}},
    'R-49-5': {HUNG: {H_SECOND_TRY: ('what ended the upload of the second transport', "the fixture's own limit"),
                      H_SECOND_FAILS: ('closes of the second transport', 'closed 0 time(s)')}},
    'R-86-13': {WAIT: {'refusedLogin_theRunDoesNotWaitForItself_andGivesTheTurnBack': '', 'refusedLogin_theSecondAttemptIsInsideTheTurn': ''},
                HUNG: {H_SECOND_TRY: ('fixture: the upload of the second transport was not reached',),
                       H_SECOND_FAILS: ('end of the backup whose second attempt failed', 'no result')}},
    'R-49-14': {HUNG: {H_IN_TIME: ('what the backup left that was cancelled during its upload', 'watermark none; 0 recorded')}},
    'R-49-16': {HUNG: {H_IN_TIME: ('closes after a work that ended inside the grace', '1 by the closing thread')}},
}
# ---- Amendment A2 (ruling 226): the tests whose result in a run is not determined; each may fail or pass ---------
# Under M-14 the library writes a refused message's text to the connection, in four writes: the header lines, the
# empty line, the body, the line end. The scripted server reads the lines as commands, ends that connection's thread
# at the empty line (an unchecked exception) and closes the socket. A write of the library that comes after that can
# end as an I/O error; the upload then fails as a plain MailException and not as a refusal. That can meet every
# upload that a tagged reply other than OK refuses, the first one of a test too. An upload that follows on the same
# folder finds its connection closed, and the library opens another. Which thread is first is a matter of timing:
# the plan does not say what such a test does, and the judge takes both. The value is the reason it prints.
ONE, AGAIN_ON_ONE = 'one refused upload', ' refused uploads on one folder, each after the other'
MAY = {
    'M-14': {
        A: {A_NO: ONE, A_BAD: ONE, A_NOGO: ONE, A_LOGIN: ONE, A_TAG: ONE, A_SEVERAL: ONE, A_SMS: ONE, A_THREE: ONE},
        X: {X1: ONE, X2: 'four' + AGAIN_ON_ONE, X3: 'two' + AGAIN_ON_ONE, X4: ONE, X5: 'two' + AGAIN_ON_ONE, X6: ONE, X7: ONE},
        K: {K1: ONE, K2: ONE, K3: ONE, K4: ONE, K5: 'three refused uploads, one of each kind, each on its own folder', K6: ONE, K7: ONE, K8E: ONE},
    },
}
# what the judge counts in the error stream of a class of such a run: the sign that a server thread has ended so
SIGN = {'M-14': 'IndexOutOfBoundsException'}
# the files whose missed lines 'cover' lists: (package in the report, source file)
SVC, MT = 'com/zegoggles/smssync/service', 'com/zegoggles/smssync/mail/transport'
COVERED = [(SVC, BW), (SVC, RETRY), (SVC, CURSORS), (MT, ADAPTER), (MT, REFUSED_EX), (MT, SERVER),
           ('com/zegoggles/smssync/service/exception', SCREEN_EX), ('com/zegoggles/smssync/preferences', DTP),
           ('com/zegoggles/smssync/activity', MVM), ('com/zegoggles/smssync/activity', STATUS)]

# lines of package activity that are covered or not by timing (BUG-045's thirty, by their text at the start commit)
TIMING = [
    ('MainViewModel.kt', '?: return null'),
    ('MainViewModel.kt', 'else -> null'),
    ('MainViewModel.kt', 'BackupWorker.STATE_LOGIN    -> SmsSyncState.LOGIN'),
    ('MainViewModel.kt', 'BackupWorker.STATE_CALC     -> SmsSyncState.CALC'),
    ('MainViewModel.kt', 'val progressState = workInfo.progress.getString(RestoreWorker.PROGRESS_KEY_STATE)'),
    ('MainViewModel.kt', '?: return null'),
    ('MainViewModel.kt', 'val smsSyncState = mapRestoreProgressState(progressState) ?: return null'),
    ('MainViewModel.kt', 'val currentItem = workInfo.progress.getInt(RestoreWorker.PROGRESS_KEY_CURRENT_ITEM, 0)'),
    ('MainViewModel.kt', 'val itemsToRestore = workInfo.progress.getInt(RestoreWorker.PROGRESS_KEY_ITEMS_TO_RESTORE, 0)'),
    ('MainViewModel.kt', 'val restoredCount = workInfo.progress.getInt(RestoreWorker.PROGRESS_KEY_RESTORED_COUNT, 0)'),
    ('MainViewModel.kt', 'RestoreState(smsSyncState, currentItem, itemsToRestore, restoredCount, 0, null, null)'),
    ('MainViewModel.kt', 'else -> null'),
    ('MainViewModel.kt', 'return when (progressState) {'),
    ('MainViewModel.kt', 'RestoreWorker.STATE_LOGIN    -> SmsSyncState.LOGIN'),
    ('MainViewModel.kt', 'RestoreWorker.STATE_CALC     -> SmsSyncState.CALC'),
    ('MainViewModel.kt', 'RestoreWorker.STATE_RESTORE  -> SmsSyncState.RESTORE'),
    ('StatusPreference.java', 'backupButton.setEnabled(false);'),
    ('StatusPreference.java', 'restoreButton.setText(R.string.ui_restore_button_label_restoring);'),
    ('StatusPreference.java', 'statusLabel.setText(R.string.status_restore);'),
    ('StatusPreference.java', 'syncDetailsLabel.setText(newState.getNotificationLabel(getContext().getResources()));'),
    ('StatusPreference.java', 'progressBar.setIndeterminate(false);'),
    ('StatusPreference.java', 'progressBar.setProgress(newState.currentRestoredCount);'),
    ('StatusPreference.java', 'progressBar.setMax(newState.itemsToRestore);'),
    ('StatusPreference.java', 'break;'),
    ('StatusPreference.java', 'statusLabel.setText(R.string.status_working);'),
    ('StatusPreference.java', 'syncDetailsLabel.setText(R.string.status_calc_details);'),
    ('StatusPreference.java', 'progressBar.setIndeterminate(true);'),
    ('StatusPreference.java', '}'),
    ('StatusPreference.java', 'calc();'),
    ('StatusPreference.java', 'break;'),
]
EXPECTED_MISSED = {f'MISSED {f} | {t}' for f, t in TIMING}   # no other line may be missed that was covered at the start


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
        print('ok ' if found == want else 'BAD', found, path if path.startswith(('app/', 'k9mail-vendored/')) else os.path.basename(path))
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


def judge(run, results, log):
    """A test of the run's set must fail with the set's texts; a test of its may-fail set (MAY, Amendment A2) may
    fail or pass; every other test must pass. A failure outside both sets, or a pass inside the first, does not match."""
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
            texts = want.get(name)
            texts = (texts,) if isinstance(texts, str) else texts
            if name in may:
                good = case.find('skipped') is None
                open_failed += fault is not None
                print('may' if good else 'BAD', 'passed' if fault is None else 'failed', case.get('time') + ' s', name, '| not determined under this fault:', may[name])
            else:
                good = (fault is None and case.find('skipped') is None) if texts is None else fault is not None and all(t in text for t in texts)
                print('ok ' if good else 'BAD', 'passed' if fault is None else 'failed', case.get('time') + ' s', name)
            bad += not good
            if fault is not None:
                print('      ' + '\n      '.join(text.strip().splitlines()[:6]))
        known = CASES[cls]
        if (seen != known) if isinstance(known, set) else (len(seen) != known) or not (set(want) | set(may)) <= seen:
            bad += 1
            print(f'BAD cases of {cls}: {len(seen)} seen;', sorted(seen ^ known) if isinstance(known, set) else f'{known} expected, or an expected one is missing')
        cases, expected, open_cases = cases + len(seen), expected + len(want), open_cases + len(may)
        print(f"class {cls.split('.')[-1]} time {suite.get('time')} s")
        if run in SIGN:
            print(f"class {cls.split('.')[-1]} error stream: {(suite.findtext('system-err') or '').count(SIGN[run])} times {SIGN[run]}")
    end = [x for x in read(log).decode('utf-8', 'replace').splitlines() if x.startswith('exit=')]
    if len(end) != 1 or (end[0] == 'exit=0') != (expected + open_failed == 0):
        bad += 1
        print('BAD Gradle ended with', end or 'no exit line')
    open_text = f' may-fail={open_cases} of-them-failed={open_failed}' if run in MAY else ''
    print(f'RESULT run={run} cases={cases} expected-failures={expected}{open_text}', 'matches' if not bad else 'DOES NOT MATCH')
    sys.exit(1 if bad else 0)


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
        if not source:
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
    end = BLOBS['final' if PART_B57 else 'fixed']
    injected = INJECTED['with' if PART_B57 else 'without']
    if cmd == 'judge':
        judge(sys.argv[2], sys.argv[3], sys.argv[4])
    elif cmd == 'totals':
        totals(sys.argv[2])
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
        from_plan(sys.argv[2], [TEXT_TEST, KINDS_TEST, RESULT_TEST, SCREEN_TEST])
        swap(S_EDITS + R_EDITS + H_EDITS)
        must(BLOBS['tests'])
    elif cmd == 'stub':
        must(BLOBS['tests'])
        from_plan(sys.argv[2], [REFUSED_EX, SCREEN_EX, NEG])
        swap(N_EDITS)
        must(BLOBS['stub'])
    elif cmd == 'fix':
        must(BLOBS['stub'])
        swap(U_EDITS)
        must(BLOBS['fixed'])
    elif cmd == 'b57tests' and PART_B57:
        must(BLOBS['fixed'])
        from_plan(sys.argv[2], [CANCEL_TEST])
        swap(BT_EDITS)
        must(BLOBS['b57tests'])
    elif cmd == 'b57fix' and PART_B57:
        must(BLOBS['b57tests'])
        swap(B_EDITS)
        must(BLOBS['final'])
    else:
        mains = [path for path in end if path.startswith(('app/src/main/', 'k9mail-vendored/')) and end[path] != 'absent'] + [PARSER, WC]
        copies = {path: os.path.join(sys.argv[2], 'end-' + os.path.basename(path)) for path in mains}
        whole = {**end, PARSER: PARSER_BLOB, WC: WC_BLOB}
        saved = {copies[path]: whole[path] for path in copies}
        if cmd == 'pristine':
            must(whole)
            for path, copy in copies.items():
                write(copy, read(path))
            must(saved)
        elif cmd == 'inject':
            if sys.argv[3] in B57_ONLY and not PART_B57:
                sys.exit("BAD this run belongs to BUG-057's part, which is not built")
            must(whole)
            must(saved)
            faults = INJ[sys.argv[3]]
            swap(faults)
            changed = sorted({path for path, _, _ in faults})
            must({**whole, **dict(zip(changed, injected[sys.argv[3]]))})
            print('APPLIED', sys.argv[3])
        elif cmd == 'restore':
            must(saved)
            for path, copy in copies.items():
                if read(path) != read(copy):
                    write(path, read(copy))
            must(whole)
            print('RESTORED')
        else:
            sys.exit('unknown command')


main()
