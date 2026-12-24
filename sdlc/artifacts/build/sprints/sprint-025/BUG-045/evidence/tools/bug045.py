"""BUG-045: the fix, the injections and the verdict on a run. From the repository root:
  python -I -X utf8 bug045.py state start|fixed      blobs of the two files, nothing written
  python -I -X utf8 bug045.py fix <WORK>             E-1 to E-4, then the pristine copy
  python -I -X utf8 bug045.py inject <WORK> <id>     one fault, only on the fixed file
  python -I -X utf8 bug045.py restore <WORK>         the pristine copy back
  python -I -X utf8 bug045.py judge RED|FIXED|<id> <test-results-dir>
  python -I -X utf8 bug045.py cover start|end <jacocoTestReport.xml>
  python -I -X utf8 bug045.py retest                 (A2) the test file's edit, T-A2
  python -I -X utf8 bug045.py times <test-results-dir>
Texts are compared with LF; a file keeps the line ends it has. A blob is what Git would store."""
import glob, hashlib, os, sys
import xml.etree.ElementTree as ET

VM = 'app/src/main/java/com/zegoggles/smssync/activity/MainViewModel.kt'
TEST = 'app/src/test/java/com/zegoggles/smssync/activity/FinishedRunScreenTest.kt'
CLASS = 'com.zegoggles.smssync.activity.FinishedRunScreenTest'
START, FIXED, TESTBLOB = '73d7ecba4fe976b250bdef001080525dc40fabd9', 'b70e0d004e177af6b3167c934e5537b9e0150324', '058d5e90d46e5d6e30f244afd651e673aeead9fd'

B_OLD = '''                BackupState(SmsSyncState.FINISHED_BACKUP, 0, 0, backupType, null, null)
'''
B_NEW = '''                BackupState(SmsSyncState.FINISHED_BACKUP,
                    workInfo.outputData.getInt(BackupWorker.PROGRESS_KEY_BACKED_UP, 0),
                    workInfo.outputData.getInt(BackupWorker.PROGRESS_KEY_ITEMS_TO_SYNC, 0),
                    backupType, null, null)
'''
F_OLD = '''                BackupState(SmsSyncState.ERROR, 0, 0, backupType, null,
                    MailException("BackupWorker failed"))
'''
R_OLD = '''                RestoreState(SmsSyncState.FINISHED_RESTORE, 0, 0, 0, 0, null, null)
'''
R_NEW = '''                RestoreState(SmsSyncState.FINISHED_RESTORE,
                    workInfo.outputData.getInt(RestoreWorker.PROGRESS_KEY_CURRENT_ITEM, 0),
                    workInfo.outputData.getInt(RestoreWorker.PROGRESS_KEY_ITEMS_TO_RESTORE, 0),
                    workInfo.outputData.getInt(RestoreWorker.PROGRESS_KEY_RESTORED_COUNT, 0),
                    0, null, null)
'''
TEST_A1 = 'aaccd8d405c20d1fe622b42e4722df31fcf1f314'
RETEST = [
    ('''import com.google.common.truth.Truth.assertThat
''', '''import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
'''),
    ('''    private fun waitForTheEnd() = waitUntil { repository.state.value.isFinished }

    /** Runs the main thread's tasks until [reached], for TURN_LIMIT_MS at most; the assertion then judges. */
''', '''    /** A run that does not end in time fails here, by name. */
    private fun waitForTheEnd() {
        waitUntil { repository.state.value.isFinished }
        assertWithMessage("the run has ended within the limit; state: " + repository.state.value)
            .that(repository.state.value.isFinished).isTrue()
    }

    /**
     * Runs the main thread's tasks until [reached], for three times TURN_LIMIT_MS at most: the first test
     * of a process also loads the worker's classes in here. It says nothing when the time runs out; what
     * follows judges.
     */
'''),
    ('''        val end = System.nanoTime() + TURN_LIMIT_MS * 1_000_000
''', '''        val end = System.nanoTime() + 3 * TURN_LIMIT_MS * 1_000_000
'''),
]
EDITS = [
    ('''     * Mirrors SmsBackupService.mapWorkInfoToBackupState().
''', '''     * BUG-045: the counts of a finished run are in the worker's result (none there: 0), not in its progress.
'''),
    (B_OLD, B_NEW),
    ('''     * Mirrors SmsRestoreService.mapWorkInfoToRestoreState().
''', '''     * BUG-045: as for a backup, the counts of a finished run are in the worker's result. RestoreWorker
     * does not report duplicates, so their number stays 0.
'''),
    (R_OLD, R_NEW),
]
FAULTS = {
    'M-1': (B_NEW, B_OLD),
    'M-2': (B_NEW, B_NEW.replace('outputData', 'progress')),
    'M-3': (B_NEW, B_NEW.replace('BACKED_UP', '#').replace('ITEMS_TO_SYNC', 'BACKED_UP').replace('#', 'ITEMS_TO_SYNC')),
    'M-4': (B_NEW, B_NEW.replace('BACKED_UP, 0', 'BACKED_UP, -1')),
    'M-5': (R_NEW, R_OLD),
    'M-6': (R_NEW, R_NEW.replace('RESTORED_COUNT', 'CURRENT_ITEM')),
    'M-7': (R_NEW, R_NEW.replace('RESTORED_COUNT, 0', 'RESTORED_COUNT, -2')),
    'M-8': (F_OLD, F_OLD.replace('ERROR, 0', 'ERROR, workInfo.outputData.getInt(BackupWorker.PROGRESS_KEY_BACKED_UP, 0)')),
}
INJECTED = {
    'M-1': '923212e0e4d1fa7548d15da052825f3d8254975a', 'M-2': 'd9ab8d1f01b08f074a46b45896ab3d11cc6b26ae',
    'M-3': '4424c58a7ef9c84eb69fe5a495d3fa76c7b1105d', 'M-4': '3277ecb24642483d7a20c213192330de9deca54d',
    'M-5': '3af51735bb30830ab2d13032097efbddf3ab0430', 'M-6': 'f0464839cd9f9802873cdc089627ba8a67cbbf41',
    'M-7': '0dee370ef3d4e62ef13e7393d896bdf40cc2f815', 'M-8': '9b23c2a791b95f8ddbb6c0a1a0533f7a24517fe3',
}
ONE, TWO, LIMIT = 'backupOfOneSms_saysOneItem', 'backupResultWithTwoDifferentCounts_showsTheItemsBackedUp', 'backupThatStopsAtTheLimit_saysSo'
PAIR, FAILED = 'backupOfTwoSms_showsOneOfTwo_thenTwoItems', 'failedBackup_isStillAnError'
NODATA, REST, RESTNO = 'backupResultWithoutData_saysNoItems', 'restoreOfTwoSms_saysTwoItems', 'restoreResultWithoutCounts_saysZeroItems'
ALL = {ONE, TWO, PAIR, LIMIT, NODATA, REST, RESTNO, FAILED, 'backupOfNothing_saysNoItems'}
NONE = 'FINISHED_BACKUP 0 of 0: Done, There were no items to backup.'
ZERO = 'FINISHED_RESTORE 0 of 0: Done, Successfully restored 0 items (0 dups).'
BACKUPS = {ONE: NONE, TWO: NONE, PAIR: NONE, LIMIT: NONE}
# run -> the tests that must fail, each with what it must have seen instead; every other test must pass
WANT = {
    'RED': {**BACKUPS, REST: ZERO}, 'FIXED': {}, 'M-1': BACKUPS, 'M-2': BACKUPS,
    'M-3': {TWO: 'FINISHED_BACKUP 5 of 3: Done, Successfully backed up 5 items.'},
    'M-4': {NODATA: 'FINISHED_BACKUP -1 of 0: Done, Maximum of -1 items per backup reached. Restart backup to continue.'},
    'M-5': {REST: ZERO},
    'M-6': {REST: 'FINISHED_RESTORE 3 of 3: Done, Successfully restored 3 items (0 dups).'},
    'M-7': {RESTNO: 'FINISHED_RESTORE -2 of 0: Done, Successfully restored -2 items (0 dups).'},
    'M-8': {FAILED: 'ERROR 3 of 0: Error, Error during backup/restore:\nError'},
}


def lines(text):
    pairs = [x.partition('-') for x in text.split()]
    return {n for a, _, b in pairs for n in range(int(a), int(b or a) + 1)}


# Lines of package activity that no test covers. START: the state with 295 of 1016; TEN: the ten ruled lines (BUG-039, item 4).
START_MISSED = lines('149-151 176-177 179-180 182-185 187-189 191 214 223-231 233-235 237-239 248 250-251 262 273-278 287 289 '
                     '291-292 294 296-302 304 309-315 332-334')
TEN = lines('203-206 209 213 246 255-256 266')
# After the change, by reading: lines never covered, and lines covered or not by timing (30 in all).
END = {
    'MainViewModel.kt': (lines('149-151 187-189 214 238 279-281 299-300 302 321-323'), lines('259 269 276-277 304-310 312 317-320')),
    'StatusPreference.java': (lines('130-131 155-156 163 214-218 220-221 268-269 277 279-283 299 301-304 306-310 312-313 315-316 318 321 '
                                    '324 326-327 329 331 334-336 394-395 411 413 418-423 468-469 471-474 476-485 487 560'),
                              lines('201-208 339-342 402-403')),
}
SURE = lines('248-251 293-297')   # the two finished branches


def read(path):
    return open(path, 'rb').read()


def blob(data):
    data = data.replace(b'\r\n', b'\n')
    return hashlib.sha1(b'blob %d\0' % len(data) + data).hexdigest()


def must(path, wanted):
    found = blob(read(path)) if os.path.exists(path) else 'absent'
    print('ok ' if found == wanted else 'BAD', found, path)
    if found != wanted:
        sys.exit(1)


def swap(pairs, path=VM):
    data = read(path)
    crlf = b'\r\n' in data
    text = data.decode('utf-8').replace('\r\n', '\n')
    for old, new in pairs:
        if text.count(old) != 1:
            sys.exit(f'BAD old text found {text.count(old)} times, nothing written:\n{old}')
        text = text.replace(old, new)
    open(path, 'wb').write((text.replace('\n', '\r\n') if crlf else text).encode('utf-8'))


def cover(when, report):
    package = next(p for p in ET.parse(report).getroot().iter('package') if p.get('name') == 'com/zegoggles/smssync/activity')
    count = next(c for c in package.findall('counter') if c.get('type') == 'LINE')
    covered = int(count.get('covered'))
    print(f"activity {covered}/{covered + int(count.get('missed'))}" + (' (range by the plan: 390 to 420 of 1023)' if when == 'end' else ''))
    missed = {s.get('name'): {int(n.get('nr')) for n in s.iter('line') if n.get('ci') == '0'} for s in package.iter('sourcefile')}
    for name, (never, timing) in END.items():
        print(name, 'missed:', *sorted(missed[name]))
        if when == 'end':
            print('  of the timing set:', *sorted(missed[name] & timing), '| not named by the plan:', *sorted(missed[name] - never - timing))
    if when == 'start':
        more = missed['MainViewModel.kt'] - START_MISSED
        print('MainViewModel.kt beyond the 295 state:', *sorted(more))
        bad = more - TEN
    else:
        bad = missed['MainViewModel.kt'] & SURE
    print('RESULT cover', when, 'OK' if not bad else f'NOT OK {sorted(bad)}')
    sys.exit(1 if bad else 0)


def seen_text(text):
    """How Truth prints the value a test has seen: a text of several lines stands indented below its label."""
    return 'but was:\n    ' + text.replace('\n', '\n    ') if '\n' in text else 'but was : ' + text


def judge(run, results):
    want, bad, seen = WANT[run], 0, set()
    files = glob.glob(os.path.join(results, f'TEST-{CLASS}.xml'))
    for case in (ET.parse(files[0]).getroot().iter('testcase') if files else ()):
        name = case.get('name')
        seen.add(name)
        fault = case.find('failure') if case.find('failure') is not None else case.find('error')
        text = '' if fault is None else (fault.get('message') or '') + (fault.text or '')
        good = (fault is None) if name not in want else seen_text(want[name]) in text
        bad += not good
        print('ok ' if good else 'BAD', 'passed' if fault is None else 'failed', name)
        if fault is not None:
            print('      ' + '\n      '.join(text.split('\n\tat ')[0].strip().splitlines()[:8]))
    if seen != ALL:
        bad += 1
        print('BAD cases missing or unknown:', sorted(seen ^ ALL))
    print(f'RESULT run={run} cases={len(seen)} expected-failures={len(want)}', 'matches' if not bad else 'DOES NOT MATCH')
    sys.exit(1 if bad else 0)


def times(results):
    suite = ET.parse(os.path.join(results, f'TEST-{CLASS}.xml')).getroot()
    print(f"class {suite.get('time')} s, {suite.get('tests')} tests")
    for case in suite.iter('testcase'):
        print(f"  {case.get('time')} s {case.get('name')}")


cmd = sys.argv[1]
if cmd == 'judge':
    judge(sys.argv[2], sys.argv[3])
elif cmd == 'cover':
    cover(sys.argv[2], sys.argv[3])
elif cmd == 'times':
    times(sys.argv[2])
elif cmd == 'retest':
    must(VM, FIXED)
    must(TEST, TEST_A1)
    swap(RETEST, TEST)
    must(TEST, TESTBLOB)
elif cmd == 'state':
    must(TEST, TESTBLOB)
    must(VM, {'start': START, 'fixed': FIXED}[sys.argv[2]])
else:
    copy = os.path.join(sys.argv[2], 'MainViewModel.kt.fixed')
    if cmd == 'fix':
        must(VM, START)
        swap(EDITS)
        must(VM, FIXED)
        open(copy, 'wb').write(read(VM))
    elif cmd == 'inject':
        must(VM, FIXED)
        must(copy, FIXED)
        swap([FAULTS[sys.argv[3]]])
        must(VM, INJECTED[sys.argv[3]])
    elif cmd == 'restore':
        must(copy, FIXED)
        open(VM, 'wb').write(read(copy))
        must(VM, FIXED)
    else:
        sys.exit('unknown command')
