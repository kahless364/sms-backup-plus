"""U-075: check that every text this story's edits, mutations and test fixtures rely on occurs as expected.
usage (from the repository root): python -I -X utf8 oldtext_check.py start|fixed
start: before any edit (the workers and U-070's fixtures as at <start>). fixed: after E-B1, E-B2, E-R1 and the new
helper file. Files are read with universal newlines, so CRLF and LF working trees give the same result. Prints one
line per check and a RESULT line; exit 1 if any count differs from the expected one."""
import os
import sys
S = 'app/src/main/java/com/zegoggles/smssync/service/'
T = 'app/src/test/java/com/zegoggles/smssync/service/'
BW, RW, WF = S + 'BackupWorker.kt', S + 'RestoreWorker.kt', S + 'WorkerForeground.kt'
FX, CK, PG = T + 'LateVisibleSmsFixtures.kt', T + 'RestoreWorkerCheckpointTest.kt', 'app/proguard-rules.pro'
CALL_B = '            setForegroundOrContinue(createBackupForegroundInfo(), TAG, "BackupWorker")\n'
CALL_R = '        setForegroundOrContinue(createRestoreForegroundInfo(), TAG, "RestoreWorker")\n'
LOGW = ('            Log.w(tag, "$site: foreground start not allowed; continuing without the foreground '
        '(${e.javaClass.simpleName})")\n')
SHARED = [
    ('START-B', BW, '        Log.d(TAG, "BackupWorker.doWork: starting backup, type=$backupType, attempt=$runAttempt")\n', 1),
    ('START-R', RW, '        Log.d(TAG, "RestoreWorker.doWork: starting restore, attempt=$runAttempt")\n', 1),
    ('RETRY-B', BW, '        } catch (e: MailException) {\n            // U-026: MailException replaces MessagingException\n'
                    '            Log.w(TAG, "BackupWorker: MailException — retrying", e)\n            Result.retry()\n', 1),
    ('RETRY-R', RW, '        } catch (e: MailException) {\n            // U-026: MailException replaces MessagingException\n'
                    '            Log.w(TAG, "RestoreWorker: MailException — retrying", e)\n            Result.retry()\n', 1),
    ('CTOR-B', BW, 'class BackupWorker @AssistedInject constructor(\n    @Assisted context: Context,\n'
                   '    @Assisted params: WorkerParameters,\n    private val preferences: Preferences,\n'
                   '    private val authPreferences: AuthPreferences,\n    private val mailTransportFactory: MailTransportFactory,\n', 1),
    ('FACTORY-R', RW, '    class TestableRestoreWorkerFactory(\n        private val checkpointStore: RestoreCheckpointStore,\n'
                      '        private val interceptor: RestoreInsertInterceptor\n    ) : WorkerFactory() {\n', 1),
    ('M-L11', BW, '        val confirmedMaxDate: Long = transport.appendMessages(folder, result)\n', 1),
    ('M-L20', BW, '                    if (cursor.type == DataType.SMS) {\n', 1),
    ('M-L22', BW, '                if (type == DataType.SMS) {\n', 1),
    ('U071-M-1', BW, '                currentCoroutineContext().ensureActive()\n', 1),
    ('FX-provider', FX, 'internal class ProviderDouble(private val kind: DataType) : ContentProvider() {\n', 1),
    ('FX-beforeQuery', FX, '    var beforeQuery: ((String) -> Unit)? = null\n', 1),
    ('FX-add', FX, '    fun add(date: Long, address: String?, body: String?, type: Int = SmsFixture.INBOX,\n', 1),
    ('FX-contacts', FX, 'internal class ContactsProviderDouble : ContentProvider() {\n', 1),
    ('FX-contacts-map', FX, '    val contacts = mutableMapOf<String, Pair<Long, Long>>()\n', 1),
    ('FX-transport', FX, 'internal class RecordingTransport : MailTransport {\n', 1),
    ('FX-appended', FX, '    val appended = mutableListOf<AppendedMessage>()\n', 1),
    ('FX-count', FX, '    fun count(call: String) = calls.count { it == call }\n', 1),
    ('FX-harness', FX, 'internal class LateSmsHarness(val context: Context) {\n', 1),
    ('FX-sms', FX, '    val sms = ProviderDouble(DataType.SMS)\n', 1),
    ('FX-dtp', FX, '    val dataTypePreferences: DataTypePreferences get() = preferences.dataTypePreferences\n', 1),
    ('FX-registerContacts', FX, '    fun registerContacts(): ContactsProviderDouble =\n', 1),
    ('FX-watermark', FX, '    fun watermark(): Long = dataTypePreferences.getMaxSyncedDate(DataType.SMS)\n', 1),
    ('FX-D', FX, '    const val D = 1_700_000_000_000L\n', 1),
    ('FX-OWNER', FX, '    const val OWNER = "backup-owner"\n', 1),
    ('CKPT', CK, 'open class InMemoryCheckpointStore : RestoreCheckpointStore {\n', 1),
    ('R8-dontoptimize', PG, '-dontoptimize\n', 1),
]
START = SHARED + [
    ('E-B1', BW, '        // U-049 AC-2: Set foreground notification early in doWork() so the backup shows\n'
                 '        // a foreground-service notification on Android 12+ without ANR risk.\n'
                 '        // Uses the same notification channel (App.CHANNEL_ID) and content that\n'
                 '        // SmsBackupService.notifyAboutBackup() previously provided.\n'
                 '        setForeground(createBackupForegroundInfo())\n', 1),
    ('E-B2', BW, '        // no more manual construction here.\n        val backupType = inferBackupType()\n', 1),
    ('E-R1', RW, '        // U-049 AC-2: Set foreground notification early in doWork() so the restore shows\n'
                 '        // a foreground-service notification on Android 12+ without ANR risk.\n'
                 '        // Uses the same notification channel (App.CHANNEL_ID) and content that\n'
                 '        // SmsRestoreService.restoreStateChanged() previously provided via startForeground().\n'
                 '        setForeground(createRestoreForegroundInfo())\n', 1),
    ('NO-HELPER-B', BW, 'setForegroundOrContinue', 0),
    ('NO-HELPER-R', RW, 'setForegroundOrContinue', 0),
]
FIXED = SHARED + [
    ('M-F1a/M-F5', BW, CALL_B, 1),
    ('M-F4', BW, '        if (!backupType.isBackground()) {\n' + CALL_B + '        }\n', 1),
    ('M-F1b', RW, CALL_R, 1),
    ('M-F2', WF, '        if (e is CancellationException) throw e\n'
                 '        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && ForegroundRefusal.isRefusal(e)) {\n'
                 + LOGW + '            return false\n        }\n        throw e\n', 1),
    ('M-F3', WF, '    fun isRefusal(e: IllegalStateException): Boolean = e is ForegroundServiceStartNotAllowedException\n', 1),
    ('M-F6', WF, LOGW + '            return false\n', 1),
    ('M-X1', WF, '        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && ForegroundRefusal.isRefusal(e)) {\n', 1),
    ('ONE-INFER', BW, '        val backupType = inferBackupType()\n', 1),
    ('OLD-CALL-B', BW, 'setForeground(createBackupForegroundInfo())', 0),
    ('OLD-CALL-R', RW, 'setForeground(createRestoreForegroundInfo())', 0),
    ('ONE-CALL-WF', WF, 'setForeground(info)', 1),
]
mode = sys.argv[1]
checks = START if mode == 'start' else FIXED
bad = 0
for cid, path, text, want in checks:
    n = open(path, encoding='utf-8').read().count(text)
    bad += n != want
    print(f'{cid} {path} occurrences={n} expected={want}' + ('' if n == want else ' MISMATCH'))
if mode == 'start':
    exists = os.path.exists(WF)
    bad += exists
    print(f'NO-FILE {WF} exists={exists} expected=False' + (' MISMATCH' if exists else ''))
print(f'RESULT mode={mode} mismatches={bad}')
sys.exit(1 if bad else 0)
