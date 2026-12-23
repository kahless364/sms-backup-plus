"""U-081 checks. From the repository root:
  python -I -X utf8 u081_check.py text start|end        every anchor of the plan, counted in the working tree
  python -I -X utf8 u081_check.py cases <id> <results>  the failing set of one run against plan table 4.8
Exit 0 only when everything matches. Line endings are normalised before counting. A file that is not
there is reported as MISSING and counts as a mismatch: nothing was checked in it."""
import os, re, sys
import xml.etree.ElementTree as ET

S = 'app/src/main/java/com/zegoggles/smssync/'
T = 'app/src/test/java/com/zegoggles/smssync/service/'
BW, RW, WR = S + 'service/BackupWorker.kt', S + 'service/RestoreWorker.kt', S + 'service/WorkerRetry.kt'
WC, SC = S + 'service/WorkerCancellation.kt', S + 'scheduler/WorkManagerScheduler.kt'
IT, FX, CP = T + 'BackupWorkerIntegrationTest.kt', T + 'LateVisibleSmsFixtures.kt', T + 'RestoreWorkerCheckpointTest.kt'
NEW_FILES = [WR, T + 'RetryCapFixtures.kt', T + 'BackupWorkerRetryCapTest.kt', T + 'RestoreWorkerRetryCapTest.kt']
CATCH_ALL, CATCH_SEC = '        } catch (e: Exception) {\n', '        } catch (e: SecurityException) {\n'
# (name, file, text, count at start, count at the end); a text that starts and ends with \n is a whole line
ANCHORS = [
    ('E-1 old', BW, 'import com.zegoggles.smssync.scheduler.WorkManagerScheduler\n', 1, 0),
    ('E-2 old', BW, ' * §INV-3, the 300s cap is enforced at the worker: once effective exponential backoff would\n', 1, 0),
    ('E-2 new', BW, ' * §INV-3 (v5), the 300s cap is applied where a run asks for a retry and never refuses a start:\n', 0, 1),
    ('E-3 old', BW, '        val runAttempt = runAttemptCount\n        if (runAttempt > 0) {\n', 1, 0),
    ('E-3 new', BW, '\n        val runAttempt = runAttemptCount\n\n        val ctx = applicationContext\n', 0, 1),
    ('E-4 old', BW, '            Result.retry()\n' + CATCH_ALL, 1, 0),
    ('E-4 new', BW, '            retryOrGiveUp(TAG, "BackupWorker")\n' + CATCH_ALL, 0, 1),
    ('E-5 old', BW, '            Result.retry()\n' + CATCH_SEC, 1, 0),
    ('E-5 new', BW, '            retryOrGiveUp(TAG, "BackupWorker")\n' + CATCH_SEC, 0, 1),
    ('E-6 old', RW, '        val runAttempt = runAttemptCount\n        if (runAttempt > 0) {\n', 1, 0),
    ('E-6 new', RW, '\n        val runAttempt = runAttemptCount\n\n        val ctx = applicationContext\n', 0, 1),
    ('E-7 old', RW, '            Result.retry()\n' + CATCH_ALL, 1, 0),
    ('E-7 new', RW, '            retryOrGiveUp(TAG, "RestoreWorker")\n' + CATCH_ALL, 0, 1),
    ('E-8 old', RW, '\n            return Result.retry()\n', 1, 0),
    ('E-8 new', RW, '\n            return retryOrGiveUp(TAG, "RestoreWorker")\n', 0, 1),
    ('E-9 old', IT, '        // Transport is irrelevant; cap check runs before any transport call\n', 1, 0),
    ('E-9 new', IT, '        // All backup types off: getEnabledBackupTypes() throws MailException, so the run asks for a retry\n', 0, 1),
    ('retry BW', BW, 'Result.retry()', 2, 0), ('retry RW', RW, 'Result.retry()', 2, 0),
    ('reason BW', BW, 'backoff_cap_exceeded', 1, 0), ('reason RW', RW, 'backoff_cap_exceeded', 1, 0),
    ('key BW', BW, 'const val KEY_FAILURE_REASON = "failure_reason"', 1, 1),
    ('key RW', RW, 'const val KEY_FAILURE_REASON = "failure_reason"', 1, 1),
    ('RW import', RW, 'import com.zegoggles.smssync.scheduler.WorkManagerScheduler\n', 1, 1),
    ('start line BW', BW, 'Log.d(TAG, "BackupWorker.doWork: starting backup, type=$backupType, attempt=$runAttempt")', 1, 1),
    ('start line RW', RW, 'Log.d(TAG, "RestoreWorker.doWork: starting restore, attempt=$runAttempt")', 1, 1),
    ('mail line BW', BW, 'Log.w(TAG, "BackupWorker: MailException — retrying", e)', 2, 2),
    ('mail line P3', RW, 'Log.w(TAG, "RestoreWorker: MailException — retrying", e)', 1, 1),
    ('mail line P4', RW, 'Log.e(TAG, "RestoreWorker: MailException", e)\n            updateAllThreadsIfAnySmsRestored(ctx)\n', 1, 1),
    ('AC-12 BW', BW, 'rethrowIfCancelled(', 1, 1), ('AC-12 RW', RW, 'rethrowIfCancelled(', 4, 4),
    ('AC-12 first BW', BW, CATCH_ALL + '            rethrowIfCancelled(e, TAG, "BackupWorker", logCancel = true)\n', 1, 1),
    ('AC-12 first RW', RW, CATCH_ALL + '            rethrowIfCancelled(e, TAG, "RestoreWorker", logCancel = true)\n', 1, 1),
    ('AC-12 ISE RW', RW, 'catch (e: IllegalStateException) {\n            rethrowIfCancelled(e, TAG, "RestoreWorker.', 3, 3),
    ('M-1 BW', BW, '\n                currentCoroutineContext().ensureActive()\n', 1, 1),
    ('M-2 RW', RW, '\n                    currentCoroutineContext().ensureActive()\n\n                    val item = msgs[currentRestoredItem]\n', 1, 1),
    ('M-L11', BW, '\n        val confirmedMaxDate: Long = transport.appendMessages(folder, result)\n', 1, 1),
    ('M-L20', BW, '\n                    if (cursor.type == DataType.SMS) {\n', 1, 1),
    ('M-L22', BW, '\n                if (type == DataType.SMS) {\n', 1, 1),
    ('constant 30', SC, 'const val BACKOFF_INITIAL_SECS = 30L\n', 1, 1),
    ('constant 300', SC, 'const val BACKOFF_MAX_SECS = 300L\n', 1, 1),
    ('U-074 helper', WC, 'internal suspend fun rethrowIfCancelled(e: Exception, tag: String, site: String, logCancel: Boolean = false) {\n', 1, 1),
    ('FX harness', FX, 'internal class LateSmsHarness(val context: Context) {\n', 1, 1),
    ('FX sms', FX, '    val sms = ProviderDouble(DataType.SMS)\n', 1, 1),
    ('FX transport', FX, 'internal class RecordingTransport : MailTransport {\n', 1, 1),
    ('FX hooks', FX, '    var onCheckSettings: (() -> Unit)? = null\n    var onOpenFolder: (() -> Unit)? = null\n    var beforeAppend: (() -> Unit)? = null\n    var afterAppendRecorded: (() -> Unit)? = null\n', 1, 1),
    ('FX items', FX, '    var restoreItems: List<ContentValues> = emptyList()\n', 1, 1),
    ('FX store', CP, 'open class InMemoryCheckpointStore : RestoreCheckpointStore {\n', 1, 1),
]

P = 'com.zegoggles.smssync.service.'
B, R = 'BackupWorkerRetryCapTest.', 'RestoreWorkerRetryCapTest.'
BT, RT = 'BackupWorkerTest.', 'RestoreWorkerTest.'
BI, RI = 'BackupWorkerIntegrationTest.', 'RestoreWorkerIntegrationTest.'
BC, BL = 'BackupWorkerCancelledRunTest.', 'BackupWorkerLoopCancellationTest.'
S4, S10, S64 = (B + 'start_afterManyAttempts_backsUp_attempt' + n for n in ('4', '10', '64'))
W1, W2 = (B + 'ownRetry_withinCap_retries_p' + n for n in '12')
P14, P164, P24, P264 = (B + 'ownRetry_beyondCap_fails_p' + n for n in ('1_attempt4', '1_attempt64', '2_attempt4', '2_attempt64'))
STOP, CB = B + 'stoppedRun_thenAttempt4_continuesAboveTheWatermark', B + 'cancelledRun_atAttempt4_endsCancelled'
SR = R + 'start_afterManyAttempts_restores'
W3, W4 = (R + 'ownRetry_withinCap_retries_p' + n for n in '34')
P34, P364, P44, P464 = (R + 'ownRetry_beyondCap_fails_p' + n for n in ('3_attempt4', '3_attempt64', '4_attempt4', '4_attempt64'))
CR = R + 'cancelledRun_atAttempt4_endsCancelled'
NEW = {S4, S10, S64, W1, W2, P14, P164, P24, P264, STOP, CB, SR, W3, W4, P34, P364, P44, P464, CR}
BT4, BT3 = BT + 'inv3_backoffCap_atAttempt4_returnsFailure', BT + 'inv3_backoffCap_atAttempt3_doesNotCapYet'
RT4, RT3 = RT + 'inv3_backoffCap_atAttempt4_returnsFailure', RT + 'inv3_backoffCap_atAttempt3_doesNotCapYet'
BI4, RI4 = BI + 'doWork_backoffCapExceeded_returnsFailureWithReason', RI + 'doWork_backoffCapExceeded_returnsFailureWithReason'
B1 = BC + 'doWork_cancelledDuringSecondAppend_endsCancelledWithoutErrorLine'
B2 = BC + 'doWork_cancellationThrownByAppend_endsCancelled'
B6 = BC + 'doWork_realExceptionWhileCancelled_endsCancelledWithOneWarning'
L1 = BL + 'backupCursors_cancelledAfterSecondAppend_stopsAtNextPass'
L2 = RI + 'doWork_imapRestore_cancelledDuringSecondImport_stopsAtNextPass'
R1 = RI + 'doWork_imapRestore_cancelledDuringSecondImport_endsCancelledWithoutErrorLine'
R2 = RI + 'doWork_imapRestore_cancellationFromCheckSettings_endsCancelled'
R3 = RI + 'doWork_imapRestore_cancellationFromImport_endsCancelled'
R4 = RI + 'doWork_imapRestore_cancellationFromTransportFactory_endsCancelled'
R8 = RI + 'doWork_imapRestore_realExceptionWhileCancelled_endsCancelledWithOneWarning'
KNOWN = NEW | {BT4, BT3, RT4, RT3, BI4, RI4, B1, B2, B6, L1, L2, R1, R2, R3, R4, R8}
SETS = {
    'RED': {S4, S10, P164, P24, P264, STOP, CB, SR, P364, P44, P464, CR},
    'OLD': {BI4}, 'GREEN': set(),
    'M-R1': {S4, S10, P24, STOP, CB}, 'M-R2': {SR, P44, CR},
    'M-R3': {P14, P164, BT4, BI4}, 'M-R4': {P24, P264}, 'M-R5': {P34, P364, RT4, RI4}, 'M-R6': {P44, P464},
    'M-R7': {P164, P264, P364, P464}, 'M-R8': {W1, W2, W3, W4, BT3, RT3},
    'M-R9': {P14, P164, P24, P264, P34, P364, P44, P464},
    'M-R10': {CB}, 'M-R11': {CR}, 'M-R12': {P14, P24, P34, P44, BT4, BI4, RT4, RI4},
    'M-R13': {S4, S10, S64, P164, P24, P264, STOP, CB},
    'M-C1': {B1, B2, B6, STOP, CB}, 'M-C2': {R1, R2, R3, R4, R8, CR},
    'M-1b': {L1, B1, STOP, CB}, 'M-2b': {L2, R1, CR},
}
TWO = ['BackupWorkerRetryCapTest', 'RestoreWorkerRetryCapTest']
EIGHT = TWO + [c[:-1] for c in (BT, BI, RT, RI, BC, BL)]
CLASSES = {'RED': TWO, 'OLD': TWO + ['BackupWorkerIntegrationTest']}      # every other run: the eight classes
REFUSED, CALLS, PLAIN = r'backoff_cap_exceeded', r'checkSettings calls', r'end of the run at attempt 64.*retry'
REASONS = {'RED': dict([(t, REFUSED) for t in (S4, S10, STOP, CB, SR, CR)] + [(t, CALLS) for t in (P24, P44)]
                       + [(t, PLAIN) for t in (P164, P264, P364, P464)]),
           'OLD': {BI4: r'Success'}}


def text(mode):
    bad = 0
    for name, path, needle, *counts in ANCHORS:
        want = counts[mode == 'end']
        if not os.path.isfile(path):
            bad += 1
            print(f'BAD {name} MISSING {path}')
            continue
        with open(path, encoding='utf-8', newline='') as f:
            found = f.read().replace('\r\n', '\n').count(needle)
        bad += found != want
        print(f"{'ok ' if found == want else 'BAD'} {name} found={found} expected={want} {path}")
    for p in NEW_FILES:
        there, want = os.path.isfile(p), mode == 'end'
        bad += there != want
        print(f"{'ok ' if there == want else 'BAD'} exists={there} expected={want} {p}")
    print(f'RESULT mode={mode} mismatches={bad}')
    return bad == 0


def cases(run, results):
    failed, seen, bad = set(), set(), []
    for c in CLASSES.get(run, EIGHT):
        path = os.path.join(results, f'TEST-{P}{c}.xml')
        if not os.path.isfile(path):
            bad.append(f'class did not run: {c}')
            continue
        for tc in ET.parse(path).getroot().iter('testcase'):
            name = f"{c}.{tc.get('name')}"
            seen.add(name)
            el = next((e for e in (tc.find('failure'), tc.find('error'), tc.find('skipped')) if e is not None), None)
            if el is None:
                continue
            failed.add(name)
            message = ' / '.join((el.get('message') or '').split('\n'))[:300]
            print(f"FAIL {name} [{el.get('type')}] {message}")
            want = REASONS.get(run, {}).get(name)
            if want and not re.search(want, message):
                bad.append(f'failed for another reason: {name}')
    due = {n for n in KNOWN if n.split('.')[0] in CLASSES.get(run, EIGHT)}
    bad += [f'not run: {n}' for n in sorted(due - seen)]
    bad += [f'unknown test in a new class: {n}' for n in sorted(seen - NEW) if n.startswith((B, R))]
    bad += [f'expected to fail, passed: {n}' for n in sorted(SETS[run] - failed)]
    bad += [f'failed, not expected: {n}' for n in sorted(failed - SETS[run])]
    for b in bad:
        print('BAD ' + b)
    print(f"RESULT run={run} cases={len(seen)} failed={len(failed)} expected={len(SETS[run])} {'DOES NOT MATCH' if bad else 'matches'}")
    return not bad


if __name__ == '__main__':
    a = sys.argv[1:]
    if len(a) == 2 and a[0] == 'text' and a[1] in ('start', 'end'):
        sys.exit(0 if text(a[1]) else 1)
    if len(a) == 3 and a[0] == 'cases' and a[1] in SETS:
        sys.exit(0 if cases(a[1], a[2]) else 1)
    sys.exit(__doc__)
