"""U-082 tool. From the repository root, always: python -I -X utf8 u082.py <command> ...
  files <plan.md>            write F-1 to F-3 (LF); refuses if one exists
  apply <plan.md> <part>     apply the edits of part 1, 2 or 3; all or none (3: the existing test of ruling 173)
  text start|red|part1|fixed|end   count every anchor and compare blobs (red: the start plus the new files;
                             fixed: both production files done; end: the existing test's set-up corrected too)
  inject <id>                apply one injection and compare the blob; refuses if the file is not the fixed one
  expect <run>               print the expected failing set of a run
  cases <run> <results>      failing set of this story's two classes against SETS, with the reasons of WHY; every
                             other class that ran must have no failure; SUITE: also the totals of the whole suite
  recorded <M-L..> <results> failing set of U-070's five classes against the set and the reasons U-070 recorded
  next                       counts of the mutation log, and the next injection without the verdict "detected"
Exit 0 only when everything matches. Files keep their line endings (CRLF or LF). A failure is judged by the
test's name and the message, never by the exception's class. SURVIVED: the run is sound, but a test that
should have failed passed; DOES NOT MATCH: anything else, so the run shows nothing."""
import hashlib, os, re, sys
import xml.etree.ElementTree as ET

S = 'app/src/main/java/com/zegoggles/smssync/'
T = 'app/src/test/java/com/zegoggles/smssync/service/'
FE, PR = S + 'service/BackupItemsFetcher.java', S + 'preferences/DataTypePreferences.java'
IT = T + 'BackupWorkerIntegrationTest.kt'   # the one existing test file that is edited (ruling 173)
BW, OG, FX = S + 'service/BackupWorker.kt', T + 'LateVisibleSmsOverlapAndGuardsTest.kt', T + 'LateVisibleSmsFixtures.kt'
NAMES = {'Fetcher': FE, 'Prefs': PR, 'SkipTest': IT}
REC = 'sdlc/artifacts/build/sprints/sprint-024/U-070/evidence/mutations/'
LOG = 'sdlc/artifacts/build/sprints/sprint-025/U-082/evidence/mutation-log.md'
IT_START, IT_END = '104a39b8e750fcf60e85c371996d24356866a472', '2572525b3fc857d792a8cf8c6d1ad3a8042e4fd5'
BLOBS = {  # state -> (Fetcher, Prefs, SkipTest)
    'start': ('6af6f4551e551b23bc056a08afef53e694a4900d', '38de99619791a23222c6db1b26f6e49a6a8ae2bb', IT_START),
    'red': ('6af6f4551e551b23bc056a08afef53e694a4900d', '38de99619791a23222c6db1b26f6e49a6a8ae2bb', IT_START),
    'part1': ('d19d7acdd977dfb364ad376166926cca0d616fbd', '59575cd3494a4d7ad258f5808a8bdb47a1132068', IT_START),
    'fixed': ('10f5afbab75dddf79ad682bba122b7d337624ba4', '59575cd3494a4d7ad258f5808a8bdb47a1132068', IT_START),
    'end': ('10f5afbab75dddf79ad682bba122b7d337624ba4', '59575cd3494a4d7ad258f5808a8bdb47a1132068', IT_END),
}
NEW = {T + 'SmsProviderFaults.kt': '81bc44588cce30dc3fe4b0ac58f65f65324d132c',
       T + 'SmsProviderFaultsTest.kt': '26b6707e2655d20225a06d69d5a4e0165f3804ce',
       T + 'UpgradeSeedLockTest.kt': 'f2307dc25be64cb8f7b52a55ca1e6d5c4cb671b0'}
EMPTY = '            return emptyCursor();\n'
LEFT = '            Log.w(TAG, "BackupItemsFetcher: SMS are left to the next backup, " + e.getMessage());\n'
SEED = 'entriesOf(queryOrFail(queryBuilder.buildSmsSeedQuery(newest), "seed query"))'
FLAG = '                lookBack = false;\n'
LOOP = '            for (int i = 0; entriesAbove > 0 ? forward.moveToPosition(i) : i < forward.getCount(); i++) {\n'
CLOSE = '            window.close();\n            if (forward != null) forward.close();\n'
SKIP = '            Log.w(TAG, "BackupItemsFetcher: Skip not done, nothing is changed, " + e.getMessage());\n'
FORWARD = 'return performQuery(queryBuilder.buildQueryForDataType(DataType.SMS, group, max));\n'
HELD = '            return !hasSmsBackupRecordMarker() && seedSmsBackupRecord(entries);\n'
# id -> (file, old, new), in the order of the runs. M-F1 to M-F13 are this story's; M-L are U-070's, re-anchored where noted in the plan.
INJ = {
    'M-F1': (FE, FLAG, '                preferences.seedSmsBackupRecord(new HashSet<String>());\n'),
    'M-F2': (FE, SEED, 'entriesOf(performQuery(queryBuilder.buildSmsSeedQuery(newest)))'),
    'M-F3': (FE, 'queryOrFail(queryBuilder.buildMostRecentQueryForDataType(DataType.SMS), "newest-date query")',
             'performQuery(queryBuilder.buildMostRecentQueryForDataType(DataType.SMS))'),
    'M-F4': (FE, 'if (!cursor.moveToFirst()) return DataType.Defaults.MAX_SYNCED_DATE;',
             'if (!cursor.moveToFirst()) throw new QueryFailedException("newest-date query", null);'),
    'M-F5': (FE, LEFT + EMPTY, LEFT + '            ' + FORWARD),
    'M-F6': (PR, 'return !hasSmsBackupRecordMarker() && seedSmsBackupRecord(entries);', 'return seedSmsBackupRecord(entries);'),
    'M-F7': (FE, 'throw new QueryFailedException("newest-date query", e);', 'return DataType.Defaults.MAX_SYNCED_DATE;'),
    'M-F8': (FE, CLOSE, '            if (forward != null) forward.close();\n'),
    'M-F9': (FE, CLOSE, '            window.close();\n'),
    'M-F10': (FE, LOOP, '            for (int i = 0; forward.moveToPosition(i); i++) {\n'),
    'M-F11': (FE, SKIP, ''),
    'M-F12': (FE, FLAG, '                ' + FORWARD),
    'M-F13': (PR, '        synchronized (SMS_RECORD_LOCK) {\n' + HELD + '        }\n', HELD[4:]),
    'M-L1': (FE, '        boolean lookBack = true;\n', '        boolean lookBack = false;\n'),
    'M-L5': (FE, '            if (isRecorded(record, SmsBackupWindow.entryOf(window))) {\n', '            if (false) {\n'),
    'M-L15': (FE, SEED, 'new HashSet<String>()'),
    'M-L17': (FE, '                if (entriesAbove > 0 && isRecorded(record, SmsBackupWindow.entryOf(forward))) continue;\n',
              '                if (false) continue;\n'),
    'M-L18a': (FE, '        if (!preferences.hasSmsBackupRecordMarker()) {\n', '        if (false) {\n'),
    'M-L18b': (PR, '        return sharedPreferences.contains(SmsBackupWindow.MARKER_KEY);\n', '        return false;\n'),
    'M-L19i': (FE, '            remaining = max > 0 ? max - Math.min(lateBefore, max) : max;\n', '            remaining = max;\n'),
    'M-L19ii': (FE, '                if (!isRecorded(before, SmsBackupWindow.entryOf(window))) lateBefore++;\n', '                lateBefore++;\n'),
    'M-L26': (FE, '            final Set<String> record = preferences.getSmsBackupRecord();\n', '            final Set<String> record = before;\n'),
}
INJ_BLOBS = {
    'M-F1': '9097a17b6110', 'M-F2': '5ccdd664074e', 'M-F3': 'f855e34fc259', 'M-F4': '9aa3c27be048',
    'M-F5': 'f72ef5fb80f4', 'M-F6': 'c1d61e835850', 'M-F7': 'a55034ed241f', 'M-F8': 'e2e026ac1874',
    'M-F9': '219c6f81492e', 'M-F10': '2f8908a31b77', 'M-F11': 'c55a55485b95', 'M-F12': 'a8e7f4f93bec',
    'M-F13': '4f237aeff1dc',
    'M-L1': '1485e50fc642', 'M-L5': '6fbfdfdd68f0', 'M-L15': '2a759d136c62', 'M-L17': '1c26c7934c9b',
    'M-L18a': '1dfa4d0ffa52', 'M-L18b': 'e8a1d117ab85', 'M-L19i': '6bcd87fe98fc', 'M-L19ii': '53e4c15d43a6',
    'M-L26': '6613778d3ecb',
}
UPGRADE = {'failedSeed_upgrade_noCursor', 'failedSeed_upgrade_exception'}
GUARDS = {'failedSeed_upgrade_restoredSmsAboveTheWatermark_notUploaded', 'emptyPhone_skip'}
SKIPSEED = {'failedSeed_skip_noCursor', 'failedSeed_skip_exception'}
SKIPNEW = {'failedNewest_skip_noCursor', 'failedNewest_skip_exception'}
BINARY = {'binaryNewestDate_skip', 'realBinaryNewestDate_skip'}
WINDOW = {'failedWindow_nothingPassedOver_noCursor', 'failedWindow_nothingPassedOver_exception'}
OVERLAP = {'overlappingUpgradeSeeding_lateSmsUploaded'}
CLOSED = {'lateException_window', 'lateException_forward'}
MOVES = {'forwardRowsNotRead_nothingLate', 'forwardRowsNotRead_oneLateSms'}
LOCK = {'markerLookedForAgain_anotherBackupsWriteWaitsForTheSeeding'}
RED = UPGRADE | SKIPSEED | SKIPNEW | BINARY | WINDOW | OVERLAP | CLOSED | MOVES | LOCK
ALL = RED | GUARDS
SUITE = (995, 2)   # tests and skipped tests of the whole suite: 977 + 18
SETS = {'RED': RED, 'PART1': CLOSED | MOVES, 'GREEN': set(), 'SUITE': set(),
        'M-F1': UPGRADE, 'M-F2': SKIPSEED, 'M-F3': SKIPNEW, 'M-F4': {'emptyPhone_skip'}, 'M-F5': WINDOW, 'M-F6': OVERLAP | LOCK,
        'M-F7': BINARY, 'M-F8': CLOSED, 'M-F9': CLOSED, 'M-F10': MOVES, 'M-F11': SKIPSEED | SKIPNEW | BINARY,
        'M-F12': GUARDS - {'emptyPhone_skip'}, 'M-F13': LOCK}


def why(text, names):
    return {n: text for n in names}


# what the message of each expected failure must contain, so that a test does not fail for another reason
UNREAD, NOLOOK = {**why('window cursor closed', CLOSED), **why('moves of the forward cursor', MOVES)}, why('no second look', LOCK)
WHY = {'RED': {**why('unexpected (', UPGRADE | WINDOW), **why('instance of', SKIPSEED | SKIPNEW), **why('Skip warnings', BINARY),
               **why('missing (1)', OVERLAP), **UNREAD, **NOLOOK},
       'PART1': UNREAD, 'M-F1': why('unexpected (2)', UPGRADE), 'M-F2': why('instance of', SKIPSEED), 'M-F3': why('instance of', SKIPNEW),
       'M-F4': why('instance of', {'emptyPhone_skip'}), 'M-F5': why('unexpected (1)', WINDOW), 'M-F6': {**why('missing (1)', OVERLAP), **NOLOOK},
       'M-F7': why('instance of', BINARY), 'M-F8': why('window cursor closed', CLOSED), 'M-F9': why('forward cursor closed', CLOSED),
       'M-F10': why('moves of the forward cursor', MOVES), 'M-F11': why('Skip warnings', SKIPSEED | SKIPNEW | BINARY),
       'M-F12': why('unexpected (1)', GUARDS - {'emptyPhone_skip'}), 'M-F13': why('has written', LOCK)}
# (name, file, text, count at start, after part 1, after part 2); old and new texts of the edits are checked by apply
ANCHORS = [
    ('lock-test-seeds', OG, 'restorePreferences.seedSmsBackupRecord(listOf(expected[i]))', 1, 1, 1),
    ('seed-method', PR, '    public boolean seedSmsBackupRecord(@NonNull Collection<String> entries) {\n', 1, 1, 1),
    ('unless-marked', PR, 'seedSmsBackupRecordUnlessMarked(', 0, 1, 1),
    ('unless-marked-use', FE, 'seedSmsBackupRecordUnlessMarked(', 0, 1, 1),
    ('queryOrFail', FE, 'queryOrFail(', 0, 6, 6),
    ('performQuery', FE, 'performQuery(', 6, 4, 4),
    ('selectRows', FE, 'selectRows(', 0, 0, 2),
    ('key-window', FE, 'SmsBackupWindow.entryOf(window)', 2, 2, 2),
    ('key-forward', FE, 'SmsBackupWindow.entryOf(forward)', 1, 1, 1),
    ('key-seed', FE, 'SmsBackupWindow.entryOf(cursor)', 1, 1, 1),
    ('BW-skip', BW, 'fetcher.skipSms(preferences.dataTypePreferences)', 1, 1, 1),
    ('BW-newest', BW, 'fetcher.getMostRecentTimestamp(type)', 1, 1, 1),
    ('BW-broad-catch', BW, 'Log.e(TAG, "BackupWorker: unrecoverable error", e)', 1, 1, 1),
    ('BW-reason', BW, 'Result.failure(workDataOf(KEY_FAILURE_REASON to (e.message ?: "unknown")))', 1, 1, 1),
    ('BW-permission', BW, 'Log.w(TAG, "BackupWorker: SecurityException during SKIP for $type", e)', 1, 1, 1),
    ('FX-double', FX, 'internal class ProviderDouble(private val kind: DataType) : ContentProvider() {\n', 1, 1, 1),
    ('FX-hook', FX, '    var beforeQuery: ((String) -> Unit)? = null\n', 1, 1, 1),
    ('memory-prefs', OG, 'internal class InMemorySharedPreferences : SharedPreferences {\n', 1, 1, 1),
    ('FX-backup', FX, '    fun backup(transport: MailTransport, skip: Boolean = false,', 1, 1, 1),
    ('MMS-fixture', T + 'SmsBinaryColumnFixtures.kt', 'internal class MmsWithAddressAndText(private val rows: ProviderDouble, private val recipient: String)', 1, 1, 1),
    ('log-helper', T + 'WorkerLogs.kt', 'internal fun workerLogs(priority: Int): List<ShadowLog.LogItem> =\n', 1, 1, 1),
]


def load(path):
    """-> (text with LF, True if the file has CRLF); a missing file ends the tool."""
    if not os.path.isfile(path):
        sys.exit(f'BAD no such file: {path}')
    raw = open(path, 'rb').read()
    crlf = b'\r\n' in raw
    if crlf and raw.count(b'\n') != raw.count(b'\r\n'):
        sys.exit(f'BAD mixed line endings: {path}')
    return raw.decode('utf-8').replace('\r\n', '\n'), crlf


def write(results):
    """Writes (path, text, crlf, expected blob or its beginning) only if every blob is the expected one."""
    ok = all(blob(text).startswith(want) for _, text, _, want in results)
    for path, text, crlf, want in results:
        if ok:
            with open(path, 'wb') as f:
                f.write((text.replace('\n', '\r\n') if crlf else text).encode('utf-8'))
        print(f"{'ok ' if blob(text).startswith(want) else 'BAD'} {blob(text)} {'' if ok else 'NOT WRITTEN '}{path}")
    return ok


def blob(text):
    b = text.encode('utf-8')
    return hashlib.sha1(b'blob %d\0' % len(b) + b).hexdigest()


def swap(path, pairs):
    text, crlf = load(path)
    for name, old, new in pairs:
        if text.count(old) != 1:
            sys.exit(f'BAD {name}: old text found {text.count(old)} times in {path}; nothing written')
        text = text.replace(old, new)
    return text, crlf


def files(plan):
    found = re.findall(r'^#### F-\d+ `([^`]+)`\n+```kotlin\n(.*?)^```$', load(plan)[0], re.S | re.M)
    if [p for p, _ in found] != list(NEW) or any(os.path.exists(p) for p in NEW):
        sys.exit('BAD the plan does not hold exactly F-1 to F-3, or one of them exists already; nothing written')
    return write([(path, text, False, NEW[path]) for path, text in found])


def apply(plan, part):
    found = re.findall(r'^#### (E-\d+) (Fetcher|Prefs|SkipTest) part (\d)[^\n]*\n+old:\n```\w+\n(.*?)^```\nnew:\n```\w+\n(.*?)^```$',
                       load(plan)[0], re.S | re.M)
    if [e[0] for e in found] != [f'E-{i}' for i in range(1, 11)]:
        sys.exit('BAD the plan does not hold exactly E-1 to E-10; nothing written')
    done = {}
    for name, path in NAMES.items():
        pairs = [(i, old, new) for i, f, p, old, new in found if f == name and p == part]
        if pairs:
            done[path] = swap(path, pairs)
    want = dict(zip((FE, PR, IT), BLOBS[{'1': 'part1', '2': 'fixed', '3': 'end'}[part]]))
    return write([(path, text, crlf, want[path]) for path, (text, crlf) in done.items()])


def text(mode):
    bad = 0
    for path, want in zip((FE, PR, IT), BLOBS[mode]):
        got = blob(load(path)[0])
        bad += got != want
        print(f"{'ok ' if got == want else 'BAD'} blob={got[:8]} expected={want[:8]} {path}")
    for name, path, needle, *counts in ANCHORS:
        n, want = load(path)[0].count(needle), counts[{'start': 0, 'red': 0, 'part1': 1, 'fixed': 2, 'end': 2}[mode]]
        bad += n != want
        print(f"{'ok ' if n == want else 'BAD'} {name} found={n} expected={want} {path}")
    for path, want in NEW.items():
        got = blob(load(path)[0]) if os.path.isfile(path) else 'absent'
        fine = got == ('absent' if mode == 'start' else want)
        bad += not fine
        print(f"{'ok ' if fine else 'BAD'} {got[:8]} {path}")
    print(f'RESULT mode={mode} mismatches={bad}')
    return bad == 0


def inject(name):
    path, old, new = INJ[name]
    if blob(load(path)[0]) != BLOBS['fixed'][(FE, PR).index(path)]:
        sys.exit(f'BAD {path} is not the fixed file; nothing written')
    got, crlf = swap(path, [(name, old, new)])
    return write([(path, got, crlf, INJ_BLOBS[name])])


def kind(message):
    """The leading words of a failure: 'missing', 'unexpected', 'expected to be empty', 'SMS queries', ..."""
    first = re.sub(r'^[\w$]+(\.[\w$]+)+: ', '', message).split(' / ')[0]
    return re.split(r'[(:\[]', first)[0].strip()


def recording(name):
    """-> (every case, {failing case: leading words of its recorded message})"""
    rows = [l.split() for l in load(f'{REC}{name}-cases.txt')[0].split('\n') if l.startswith('com.') and '#' in l]
    said = dict(l.split(' :: ', 1) for l in load(f'{REC}{name}-message.txt')[0].split('\n') if ' :: ' in l)
    return {r[0] for r in rows}, {r[0]: kind(said[r[0].split('#')[1]]) for r in rows if r[1] in ('FAIL', 'ERROR')}


def expect(run):
    names = recording(run)[1] if run.startswith('M-L') else SETS[run]
    print(f'expected failing set ({len(names)}): ' + ', '.join(sorted(n.rsplit('.', 1)[-1] for n in names)))
    return True


def failing(results, classes):
    """-> ({failed case: message}, every case, disturbances)"""
    failed, seen, odd = {}, set(), set()
    for cls in classes:
        path = os.path.join(results, f'TEST-{cls}.xml')
        if not os.path.isfile(path):
            odd.add(f'no result file: {cls}')
            continue
        for tc in ET.parse(path).getroot().iter('testcase'):
            key = f"{cls}#{tc.get('name')}"
            seen.add(key)
            if tc.find('skipped') is not None:
                odd.add(f'skipped: {key}')
            el = next((e for e in (tc.find('failure'), tc.find('error')) if e is not None), None)
            if el is not None:
                failed[key] = ' / '.join((el.get('message') or '').split('\n'))
                print(f"FAIL {key} [{el.get('type')}] {failed[key][:400]}")
    return failed, seen, odd


def elsewhere(run, results, classes):
    """The classes that ran besides [classes]: none may have a failing test. -> disturbances"""
    rest = sorted(set(f[5:-4] for f in os.listdir(results) if re.fullmatch(r'TEST-.*\.xml', f)) - set(classes)) if os.path.isdir(results) else []
    failed, seen, odd = failing(results, rest)
    skips = sum(o.startswith('skipped: ') for o in odd)
    print(f"{'BAD' if failed else 'ok '} other classes={len(rest)} tests={len(seen)} failed={len(failed)} skipped={skips}")
    bad = {f'failed in another class: {k}' for k in failed}
    if run == 'SUITE' and (len(seen) + len(ALL), skips) != SUITE:
        bad.add(f'the whole suite has {len(seen) + len(ALL)} tests, {skips} skipped, not {SUITE[0]} and {SUITE[1]}')
    return bad


def compare(run, seen, every, failed, want, wrong, odd):
    passed = want - failed
    other = (('disturbed', odd), ('not run', every - seen), ('unknown', seen - every),
             ('failed, not expected', failed - want), ('failed for another reason', wrong))
    for label, names in other + (('expected to fail, passed', passed),):
        for n in sorted(names):
            print(f'BAD {label}: {n}')
    sound = not any(names for _, names in other)
    end = 'matches' if sound and not passed else 'SURVIVED' if sound and run in INJ else 'DOES NOT MATCH'
    print(f'RESULT run={run} cases={len(seen)} failed={len(failed)} expected={len(want)} {end}')
    return end == 'matches'


def cases(run, results):
    classes = ['com.zegoggles.smssync.service.' + c for c in ('SmsProviderFaultsTest', 'UpgradeSeedLockTest')]
    failed, seen, odd = failing(results, classes)
    odd |= elsewhere(run, results, classes)
    short = {k.split('#')[1]: v for k, v in failed.items()}
    wrong = {n for n, m in short.items() if n in SETS[run] and WHY[run][n] not in m}
    return compare(run, {k.split('#')[1] for k in seen}, ALL, set(short), SETS[run], wrong, odd)


def recorded(name, results):
    every, want = recording(name)
    classes = sorted({k.split('#')[0] for k in every})
    failed, seen, odd = failing(results, classes)
    odd |= elsewhere(name, results, classes)
    wrong = {n for n, m in failed.items() if n in want and kind(m) != want[n]}
    return compare(name, seen, every, set(failed), set(want), wrong, odd)


def following():
    log = load(LOG)[0]
    verdict = {}
    for part in re.split(r'^### ', log, flags=re.M)[1:]:
        found = re.search(r'^- verdict: (detected|survived|not conclusive)', part, re.M)
        verdict[part.split(' APPLYING ')[0]] = found.group(1) if found else 'none'
    count = lambda v: sum(x == v for x in verdict.values())
    print(f"applied={len(verdict)} restored={len(re.findall('^- restored: ', log, re.M))} detected={count('detected')} "
          f"survived={count('survived')} not-conclusive={count('not conclusive')} no-verdict={count('none')}")
    due = [i for i in INJ if 'detected' not in (verdict.get(i), verdict.get(i + '-r2'))]
    print(f"next={due[0] if due else 'none: go to I7'}")
    return True


if __name__ == '__main__':
    a = sys.argv[1:]
    here = (len(a) == 2 and a[0] == 'files' and files, len(a) == 3 and a[0] == 'apply' and a[2] in ('1', '2', '3') and apply,
            len(a) == 2 and a[0] == 'text' and a[1] in BLOBS and text, len(a) == 2 and a[0] == 'inject' and a[1] in INJ and inject,
            len(a) == 2 and a[0] == 'expect' and (a[1] in SETS or a[1] in INJ) and expect,
            a == ['next'] and following,
            len(a) == 3 and a[0] == 'cases' and a[1] in SETS and cases,
            len(a) == 3 and a[0] == 'recorded' and a[1] in INJ and a[1].startswith('M-L') and recorded)
    run = next((f for f in here if f), None)
    if run is None:
        sys.exit(__doc__)
    sys.exit(0 if run(*a[1:]) else 1)
