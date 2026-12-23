"""U-079 checks. From the repository root:
  python -I -X utf8 u079_check.py text start|fixed      every anchor of the plan, counted in the working tree
  python -I -X utf8 u079_check.py cases <id> <results>  failing set of SmsBinaryColumnTest against plan table 4.8
Exit 0 only when everything matches. Line endings are normalised before counting."""
import os, sys
import xml.etree.ElementTree as ET

S = 'app/src/main/java/com/zegoggles/smssync/'
T = 'app/src/test/java/com/zegoggles/smssync/service/'
W, MC, BW = S + 'preferences/SmsBackupWindow.java', S + 'mail/MessageConverter.java', S + 'service/BackupWorker.kt'
PR, FE, FX = S + 'preferences/DataTypePreferences.java', S + 'service/BackupItemsFetcher.java', T + 'LateVisibleSmsFixtures.kt'
READ = 'return index < 0 || row.isNull(index) ? null : row.getString(index);\n'
# (name, file, text, count at start, count after the fix); a text ending in \n and starting a line is a whole line
ANCHORS = [
    ('E1-old', W, 'import android.database.Cursor;\nimport android.provider.Telephony;\n', 1, 0),
    ('E1-new', W, 'import android.database.sqlite.SQLiteException;\n', 0, 1),
    ('E2-old', W, '                final int index = row.getColumnIndex(column);\n                ' + READ, 1, 0),
    ('E2-new', W, '                try {\n                    ' + READ, 0, 1),
    ('M-B1..4', W, '                    return "[BLOB]";\n', 0, 1),
    ('M-B5', W, '                } catch (SQLiteException e) {\n', 0, 1),
    ('M-B6', W, '                    ' + READ, 0, 1),
    ('M-B7', MC, '                value = "[BLOB]";\n', 1, 1),
    ('CONV-catch', MC, '            } catch (SQLiteException ignored) {\n', 1, 1),
    ('KEY-window', FE, 'SmsBackupWindow.entryOf(window)', 2, 2),
    ('KEY-forward', FE, 'SmsBackupWindow.entryOf(forward)', 1, 1),
    ('KEY-seed', FE, 'SmsBackupWindow.entryOf(cursor)', 1, 1),
    ('KEY-prefs', PR, 'SmsBackupWindow.entryOf(row)', 2, 2),
    ('KEY-restore', PR, 'SmsBackupWindow.entryOf(values)', 1, 1),
    ('M-L11', BW, '\n        val confirmedMaxDate: Long = transport.appendMessages(folder, result)\n', 1, 1),
    ('M-L20', BW, '\n                    if (cursor.type == DataType.SMS) {\n', 1, 1),
    ('M-L22', BW, '\n                if (type == DataType.SMS) {\n', 1, 1),
    ('BW-reason', BW, 'const val KEY_FAILURE_REASON = "failure_reason"', 1, 1),
    ('FX-double', FX, 'internal class ProviderDouble(private val kind: DataType) : ContentProvider() {\n', 1, 1),
    ('FX-ids', FX, '    val returnedIds: List<Long>,\n', 1, 1),
    ('FX-message', FX, '    val triple: String get() = "$date|$address|$body"\n', 1, 1),
    ('FX-register', FX, 'internal fun registerProvider(context: Context, authority: String, provider: ContentProvider) {\n', 1, 1),
    ('FX-harness', FX, 'internal class LateSmsHarness(val context: Context) {\n', 1, 1),
    ('FX-backup', FX, '    fun backup(transport: MailTransport, skip: Boolean = false,', 1, 1),
    ('FX-contacts', FX, '    val groups = mutableMapOf<Long, MutableList<String>>()\n', 1, 1),
]

A1 = {'ac1_binaryBody_laterBackupsSucceed_rowUploadedOnce', 'ac1_binaryAddress_laterBackupsSucceed_rowUploadedOnce'}
A2B = {'ac2_binaryBody_rejectedRow_firstRun_recordedAndTheRestUploaded', 'ac2_binaryBody_rejectedRow_laterRun_recordedAndTheRestUploaded'}
A2A = {'ac2_binaryAddress_rejectedRow_firstRun_recordedAndTheRestUploaded', 'ac2_binaryAddress_rejectedRow_laterRun_recordedAndTheRestUploaded'}
SEEDS = {'ac3a_upgradeSeeding_binaryRowsNotUploaded_newSmsUploaded', 'ac3b_skip_binaryRowsNotUploaded_laterSmsUploaded'}
TWICE = {'ac3c_entryAboveTheWatermark_binaryRowsUploadedOnce', 'ac3d_binaryRowsVisibleLate_uploadedOnce'}
A4 = {'ac4_firstRun_binaryBody_uploadedWithTheBlobText', 'ac4_firstRun_binaryAddress_uploadedWithTheBlobText'}
K5A, K5B = {'ac5a_normalRows_keysUnchanged'}, {'ac5b_binaryCells_sameKeyAsTheConvertedRow'}
K6, K7 = {'ac6_binaryDate_noKey'}, {'ac7_anotherException_isNotAbsorbed'}
REAL = {'p1_realBlobInADatabase_throwsTheCaughtType_andGivesTheBlobKey'}
ALL = A1 | A2B | A2A | SEEDS | TWICE | A4 | K5A | K5B | K6 | K7 | REAL
RED = A1 | A2B | A2A | SEEDS | TWICE | K5B | K6 | REAL
body = lambda names: {n for n in names if 'binaryBody' in n}
SETS = {
    'RED': RED, 'GREEN': set(), 'M-B1': RED,
    'M-B2': A1 | A2B | A2A | TWICE | K5B | REAL,
    'M-B3': (A1 - body(A1)) | A2A | SEEDS | TWICE | K5B | K6,
    'M-B4': body(A1) | A2B | SEEDS | TWICE | K5B | K6 | REAL,
    'M-B5': K7, 'M-B6': K5A, 'M-B7': A1 | TWICE | A4,
}
REASON = 'fixture: BLOB read as text'   # every failure of these runs must be the SQLiteException: the fixture's,
REAL_REASON = 'android.database.sqlite.SQLiteException: '   # or, thrown out of entryOf in REAL, the database's own
REASON_RUNS = {'RED', 'M-B1', 'M-B3', 'M-B4'}


def text(mode):
    bad = 0
    for name, path, needle, *counts in ANCHORS:
        with open(path, encoding='utf-8', newline='') as f:
            found = f.read().replace('\r\n', '\n').count(needle)
        want = counts[mode == 'fixed']
        bad += found != want
        print(f"{'ok ' if found == want else 'BAD'} {name} found={found} expected={want} {path}")
    for p in (T + 'SmsBinaryColumnFixtures.kt', T + 'SmsBinaryColumnTest.kt'):
        there, want = os.path.exists(p), mode == 'fixed'
        bad += there != want
        print(f"{'ok ' if there == want else 'BAD'} exists={there} expected={want} {p}")
    print(f'RESULT mode={mode} mismatches={bad}')
    return bad == 0


def cases(run, results):
    failed, seen, wrong = set(), set(), []
    root = ET.parse(os.path.join(results, 'TEST-com.zegoggles.smssync.service.SmsBinaryColumnTest.xml')).getroot()
    for tc in root.iter('testcase'):
        name = tc.get('name')
        seen.add(name)
        el = next((e for e in (tc.find('failure'), tc.find('error'), tc.find('skipped')) if e is not None), None)
        if el is not None:
            failed.add(name)
            message = ' / '.join((el.get('message') or '').split('\n'))[:200]
            if run in REASON_RUNS and not (message.startswith(REAL_REASON) if name in REAL else REASON in message):
                wrong.append(name)
            print(f"FAIL {name} [{el.get('type')}] {message}")
    ok = seen == ALL and failed == SETS[run] and not wrong
    for label, names in (('not run', ALL - seen), ('unknown', seen - ALL), ('expected to fail, passed', SETS[run] - failed),
                         ('failed, not expected', failed - SETS[run]), ('failed for another reason', wrong)):
        for n in sorted(names):
            print(f'BAD {label}: {n}')
    print(f"RESULT run={run} cases={len(seen)} failed={len(failed)} expected={len(SETS[run])} {'matches' if ok else 'DOES NOT MATCH'}")
    return ok


if __name__ == '__main__':
    a = sys.argv[1:]
    if len(a) == 2 and a[0] == 'text' and a[1] in ('start', 'fixed'):
        sys.exit(0 if text(a[1]) else 1)
    if len(a) == 3 and a[0] == 'cases' and a[1] in SETS:
        sys.exit(0 if cases(a[1], a[2]) else 1)
    sys.exit(__doc__)
