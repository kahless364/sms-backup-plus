"""U-074: check that every text this story's edits, mutations and tests rely on occurs as expected.
usage (from the repository root): python -I -X utf8 oldtext_check.py start|fixed
start: at <start>, before any edit (both workers, the collector and U-075's helper as built; U-070's fixtures;
the two restore test classes unedited). fixed: after E-B1, E-R1 to E-R4, E-K1, T-I1, T-I2, T-C1, T-C2 and the four
new files. Files are read with universal newlines, so CRLF and LF trees give the same counts. A missing file
counts as text that occurs 0 times. Prints one line per check and a RESULT line; exit 1 on any mismatch."""
import os
import sys
S = 'app/src/main/java/com/zegoggles/smssync/service/'
T = 'app/src/test/java/com/zegoggles/smssync/service/'
BW, RW, KC, WF, WC = (S + n for n in ('BackupWorker.kt', 'RestoreWorker.kt', 'WorkManagerCancelCollector.kt',
                                      'WorkerForeground.kt', 'WorkerCancellation.kt'))
FX, IT, CT = T + 'LateVisibleSmsFixtures.kt', T + 'RestoreWorkerIntegrationTest.kt', T + 'RestoreWorkerCheckpointTest.kt'
BT, KT, WL = T + 'BackupWorkerCancelledRunTest.kt', T + 'WorkManagerCancelCollectorTest.kt', T + 'WorkerLogs.kt'
E = '        } catch (e: Exception) {\n'
ISE = '        } catch (e: IllegalStateException) {\n'
LOG_B = '            Log.e(TAG, "BackupWorker: unrecoverable error", e)\n'
LOG_R = '            Log.e(TAG, "RestoreWorker: unrecoverable error", e)\n'
LOG_M = '            Log.e(TAG, "RestoreWorker: IllegalStateException (possible memory)", e)\n'
LOG_V = '            Log.e(TAG, "RestoreWorker.executeRestoreWithValues: IllegalStateException", e)\n'
K_CATCH = '            } catch (e: Exception) {\n'
K_LOG = '                Log.w(TAG, "WorkManagerCancelCollector: error collecting cancel for $uniqueWorkName", e)\n'
C_B = '            rethrowIfCancelled(e, TAG, "BackupWorker", logCancel = true)\n'
C_R = '            rethrowIfCancelled(e, TAG, "RestoreWorker", logCancel = true)\n'
C_X = '            rethrowIfCancelled(e, TAG, "RestoreWorker.executeRestore")\n'
C_L = '            rethrowIfCancelled(e, TAG, "RestoreWorker.runImapRestoreLoop")\n'
C_V = '            rethrowIfCancelled(e, TAG, "RestoreWorker.executeRestoreWithValues")\n'
C_K = '                rethrowIfCancelled(e, TAG, "WorkManagerCancelCollector")\n'
IMP = 'import org.robolectric.annotation.Config\nimport org.robolectric.shadows.ShadowContentResolver\n'
I2 = '    /** Counters and the transport of one U-067 IMAP restore run. */\n    private class CancellableImapRun {\n'
C2 = '    // -----------------------------------------------------------------------\n    // InMemoryCheckpointStore unit tests\n'
SHARED = [
    # U-067's three loop checks (mutations M-1a to M-3b re-run at I6)
    ('U067-S1', BW, '                currentCoroutineContext().ensureActive()\n', 1),
    ('U067-S2', RW, '                    currentCoroutineContext().ensureActive()\n\n                    val item = msgs[currentRestoredItem]\n', 1),
    ('U067-S3', RW, '                    currentCoroutineContext().ensureActive()\n\n                    val values = items[currentRestoredItem]\n', 1),
    # U-070's mutation anchors in the two workers (re-run at I7)
    ('M-L11', BW, '        val confirmedMaxDate: Long = transport.appendMessages(folder, result)\n', 1),
    ('M-L20', BW, '                    if (cursor.type == DataType.SMS) {\n', 1),
    ('M-L22', BW, '                if (type == DataType.SMS) {\n', 1),
    ('M-L16a', RW, '            preferences.dataTypePreferences.recordRestoredSms(values)\n', 1),
    ('M-L16b', RW, '            preferences.dataTypePreferences.recordRestoredSms(values)\n'
                   '            val uri = ctx.contentResolver.insert(Consts.SMS_PROVIDER, values)\n', 1),
    # U-075's helper: its catch is left on purpose; both calls lie before the workers' try blocks
    ('FG-CATCH', WF, '    } catch (e: IllegalStateException) {\n        if (e is CancellationException) throw e\n', 1),
    ('FG-OUTSIDE-B', BW, '            setForegroundOrContinue(createBackupForegroundInfo(), TAG, "BackupWorker")\n        }\n\n'
                         '        // INV-3 backoff cap: cap effective retry delay at 300s.\n', 1),
    ('FG-OUTSIDE-R', RW, '        setForegroundOrContinue(createRestoreForegroundInfo(), TAG, "RestoreWorker")\n\n'
                         '        // INV-3 backoff cap: cap effective retry delay at 300s (same logic as BackupWorker)\n', 1),
    # the log tag and the failure-reason key the tests read
    ('TAG-B', BW, '        internal const val TAG = "SMSBackup+"\n', 1),
    ('TAG-K', KC, '    private val TAG = "SMSBackup+"\n', 1),
    ('REASON-B', BW, '        const val KEY_FAILURE_REASON = "failure_reason"\n', 1),
    ('REASON-R', RW, '        const val KEY_FAILURE_REASON = "failure_reason"\n', 1),
    # U-070's fixtures as the new backup tests use them (the file is not edited)
    ('FX-harness', FX, 'internal class LateSmsHarness(val context: Context) {\n', 1),
    ('FX-sms', FX, '    val sms = ProviderDouble(DataType.SMS)\n', 1),
    ('FX-add', FX, '    fun add(date: Long, address: String?, body: String?, type: Int = SmsFixture.INBOX,\n', 1),
    ('FX-watermark', FX, '    fun watermark(): Long = dataTypePreferences.getMaxSyncedDate(DataType.SMS)\n', 1),
    ('FX-D', FX, '    const val D = 1_700_000_000_000L\n', 1),
    ('FX-transport', FX, 'internal class RecordingTransport : MailTransport {\n', 1),
    ('FX-appended', FX, '    val appended = mutableListOf<AppendedMessage>()\n', 1),
    ('FX-beforeAppend', FX, '    var beforeAppend: (() -> Unit)? = null\n', 1),
    ('FX-append-order', FX, '        calls.add("appendMessages")\n        beforeAppend?.invoke()\n        val r = result!!\n', 1),
    ('FX-close', FX, '    override fun closeFolders() {\n        calls.add("closeFolders")\n    }\n', 1),
    ('FX-count', FX, '    fun count(call: String) = calls.count { it == call }\n', 1),
    # the private fixtures of the two restore test classes that the added tests reuse
    ('IT-run', IT, '    private fun cancellableImapRun(itemCount: Int, cancelOnImportCall: Int, onCancel: () -> Unit): CancellableImapRun {\n', 1),
    ('IT-onCancel', IT, '                if (run.importCalls == cancelOnImportCall) onCancel()\n'
                        '                MessageImportResult(h?.uid ?: "unknown", DataType.SMS, items[index])\n', 1),
    ('IT-build', IT, '    private fun buildWorkerWithTransport(transport: MailTransport): RestoreWorker {\n', 1),
    ('IT-failing', IT, 'private open class FailingRestoreTransport(\n    private val checkSettingsBehavior: (() -> Unit)? = null\n'
                       ') : MailTransport {\n', 1),
    ('IT-fields', IT, '    private lateinit var checkpointStore: InMemoryCheckpointStore\n'
                      '    private lateinit var fakeProvider: FakeSmsContentProvider\n', 1),
    ('CT-interceptor', CT, '    private class CancellingInterceptor(\n        private val cancelAtIndex: Int,\n'
                           '        private val onCancel: () -> Unit\n    ) : RestoreInsertInterceptor {\n', 1),
    ('CT-onCancel', CT, '            if (insertIndex == cancelAtIndex) onCancel()\n', 1),
    ('CT-rows', CT, '    private fun countSmsRows(): Int = fakeProvider.rowCount()\n', 1),
    ('CT-items', CT, '    private fun createSmsItems(n: Int): List<ContentValues> {\n', 1),
    ('CT-build', CT, '        store: RestoreCheckpointStore = checkpointStore,\n'
                     '        interceptor: RestoreInsertInterceptor = RestoreInsertInterceptor.NoOp\n', 1),
]
START = SHARED + [
    ('E-B1', BW, E + LOG_B, 1),
    ('E-R1', RW, E + LOG_R, 1),
    ('E-R2', RW, '            return Result.retry()\n' + ISE + LOG_M, 1),
    ('E-R3', RW, '            ))\n' + ISE + LOG_M, 1),
    ('E-R4', RW, ISE + LOG_V, 1),
    ('E-K1', KC, K_CATCH + K_LOG, 1),
    ('T-I1', IT, IMP, 1),
    ('T-I2', IT, I2, 1),
    ('T-C1', CT, IMP, 1),
    ('T-C2', CT, C2, 1),
    ('NO-CALL-B', BW, 'rethrowIfCancelled', 0),
    ('NO-CALL-R', RW, 'rethrowIfCancelled', 0),
    ('NO-CALL-K', KC, 'rethrowIfCancelled', 0),
    ('NO-NEW-IT', IT, '_endsCancelled', 0),
    ('NO-NEW-CT', CT, '_endsCancelled', 0),
]
FIXED = SHARED + [
    ('E-B1/M-C1', BW, E + C_B + LOG_B, 1),
    ('E-R1/M-C2', RW, E + C_R + LOG_R, 1),
    ('E-R2/M-C3', RW, '            return Result.retry()\n' + ISE + C_X + LOG_M, 1),
    ('E-R3/M-C4', RW, '            ))\n' + ISE + C_L + LOG_M, 1),
    ('E-R4/M-C5', RW, ISE + C_V + LOG_V, 1),
    ('E-K1/M-C8', KC, K_CATCH + C_K + K_LOG, 1),
    ('CALLS-B', BW, 'rethrowIfCancelled(', 1),
    ('CALLS-R', RW, 'rethrowIfCancelled(', 4),
    ('CALLS-K', KC, 'rethrowIfCancelled(', 1),
    ('INFO-B', BW, 'logCancel = true', 1),
    ('INFO-R', RW, 'logCancel = true', 1),
    ('INFO-K', KC, 'logCancel', 0),
    ('DEF', WC, 'internal suspend fun rethrowIfCancelled(e: Exception, tag: String, site: String, '
                'logCancel: Boolean = false) {\n', 1),
    ('M-C6/M-C9', WC, '    if (context.isActive) return\n', 1),
    ('M-C7', WC, '    if (logCancel) Log.i(tag, "$site: run cancelled")\n', 1),
    ('M-C10', WC, '    if (e !is CancellationException) {\n'
                  '        Log.w(tag, "$site: exception while the run was being cancelled; the run ends cancelled", e)\n'
                  '    }\n    if (logCancel) Log.i(tag, "$site: run cancelled")\n', 1),
    ('M-C11', WC, '    if (e is CancellationException) throw e\n    context.ensureActive()\n}\n', 1),
    ('T-I2-new', IT, '    fun doWork_imapRestore_realExceptionWhileCancelled_endsCancelledWithOneWarning()', 1),
    ('T-C2-new', CT, '    fun executeRestoreWithValues_illegalStateFromInterceptor_notCancelled_illegalState()', 1),
    ('T-I1-new', IT, IMP + 'import org.robolectric.shadows.ShadowLog\n', 1),
    ('T-C1-new', CT, IMP + 'import org.robolectric.shadows.ShadowLog\n', 1),
    ('NEW-BT', BT, 'class BackupWorkerCancelledRunTest {\n', 1),
    ('NEW-KT', KT, 'class WorkManagerCancelCollectorTest {\n', 1),
    ('NEW-WL', WL, 'internal fun workerLogs(priority: Int): List<ShadowLog.LogItem> =\n', 1),
]
mode = sys.argv[1] if len(sys.argv) > 1 else ''
if mode not in ('start', 'fixed'):
    print('usage: oldtext_check.py start|fixed')
    sys.exit(2)
checks = START if mode == 'start' else FIXED
bad = 0
cache = {}
for cid, path, text, want in checks:
    if path not in cache:
        cache[path] = open(path, encoding='utf-8').read() if os.path.exists(path) else ''
    n = cache[path].count(text)
    bad += n != want
    print(f'{cid} {path} occurrences={n} expected={want}' + ('' if n == want else ' MISMATCH'))
if mode == 'start':
    for path in (WC, BT, KT, WL):
        exists = os.path.exists(path)
        bad += exists
        print(f'NO-FILE {path} exists={exists} expected=False' + (' MISMATCH' if exists else ''))
print(f'RESULT mode={mode} mismatches={bad}')
sys.exit(1 if bad else 0)
