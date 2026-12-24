"""U-084 tool. From the repository root, always: python -I -X utf8 u084.py <command> ...
  files <plan.md>              write F-1 (LF); refuses if it exists
  apply <plan.md> 1|2          apply the edits of a part; all or none; part 2 only after part 1
  text <plan.md> start|red|part1|fixed   blobs, and every old text (before) or new text (after) exactly once
                               (red: the start plus the new test file); the four fixture files F-1 uses are unedited
  inject <id>                  apply one injection and compare the blob; refuses unless the file is the fixed one
  expect <id>                  print the expected failing sets
  classes <id>                 print the --tests arguments of an injection run
  check <run> <results>        failing set and reasons of RED, PART1, GREEN, SUITE or an injection; every other class
                               that ran must have no failure; SUITE: also the totals of the whole suite
  next                         counts of the mutation log, and the next injection without the verdict "detected"
Exit 0 only when everything matches. Files keep their line endings (CRLF or LF). A failure is judged by the
test's name and the message, never by the exception's class. SURVIVED: the run is sound, but a test that
should have failed passed; DOES NOT MATCH: anything else, so the run shows nothing."""
import hashlib, os, re, sys
import xml.etree.ElementTree as ET

S = 'app/src/main/java/com/zegoggles/smssync/'
NEW = ('app/src/test/java/com/zegoggles/smssync/service/SmsRecordOverlapTest.kt', '9e40da701107f74b67330b289f2b4c557b7a35dc')
TS = 'app/src/test/java/com/zegoggles/smssync/service/'
FIXTURES = {TS + 'LateVisibleSmsFixtures.kt': 'e00ce4bb75d20e9b36d0c8c0b8abc03e668b91b0', TS + 'SmsBinaryColumnFixtures.kt': 'a9c0c6285883d30a8ae4c8f24753bf7dea496225',
            TS + 'WorkerLogs.kt': 'cfe7f9334f148ae34557ab8b8ca6b14c562fc836', TS + 'SmsProviderFaults.kt': '81bc44588cce30dc3fe4b0ac58f65f65324d132c'}
MUTATIONS = 'sdlc/artifacts/build/sprints/sprint-025/U-084/evidence/mutation-log.md'
REC = 'sdlc/artifacts/build/sprints/sprint-024/U-070/evidence/mutations/'
P = 'com.zegoggles.smssync.'
FE, PR, QB = S + 'service/BackupItemsFetcher.java', S + 'preferences/DataTypePreferences.java', S + 'service/BackupQueryBuilder.java'
RW, BW = S + 'service/RestoreWorker.kt', S + 'service/BackupWorker.kt'
FILES = {  # name in the edits -> (path, part, blob at the start, blob after its part)
    'Prefs': (PR, 1, '59575cd3494a4d7ad258f5808a8bdb47a1132068', '4c62b6bca1bfde464480518b0ce38ad82790df3c'),
    'Builder': (QB, 1, '43a23c4b0f2360451f73958bfd3fea4f015976a7', '682c78fa651ff79f48e03acdfc6366d11a08dc58'),
    'Fetcher': (FE, 1, '10f5afbab75dddf79ad682bba122b7d337624ba4', 'a48a5138f3e26e44398e86c53e6480af7fbf8372'),
    'RW': (RW, 1, 'e85596146031b02dabf471fa76d075821ace3616', 'f5b9c5e5c2a7f12dc30c51dba15560a86c653d09'),
    'BW': (BW, 2, 'ced4ea5341d4608f2ab945f770ec76e10c553c28', '30479589add1695a439adfcf3de5407beefe9b6f'),
    'K9': (S + 'mail/transport/K9MailTransport.java', 2, '54400276f0bc49ba7b44833f3c194dcfcb3a9447', '1c13c3513bc76f15a6b4cbc653004565a5eb219b'),
    'Conv': (S + 'mail/MessageConverter.java', 2, 'b5c6a75bf213483036e82e71c2a112f551d0bbb9', '0458602b33f1ff87195db24a2852bd9a969fb110'),
}
EDITS = [f'E-{i}' for i in range(1, 33)]
STATE = {'start': 0, 'red': 0, 'part1': 1, 'fixed': 2}
UNDER = '        synchronized (SMS_RECORD_LOCK) {\n            return '
OPEN = '        {\n            return '
READ2 = '            final Set<String> record = run.entries();\n'
LIMIT = 'queryBuilder.getQueryForSMS(group, watermark, recordedAbove ? -1 : remaining)'
SAID = '        if (stored == confirmedMaxDate) {\n'
TELL = '        for (SmsSelection selection : SMS_SELECTIONS) {\n            selection.entries.addAll(record);\n        }\n'
PRUNE = '        SmsBackupWindow.prune(record, watermark);\n'
BESIDE = '        if (forward != null && raised > watermark) {\n'
CLOSE = '            window.close();\n            if (forward != null) forward.close();\n'
COPY = 'synchronized (SMS_RECORD_LOCK) {\n                return new HashSet<String>(entries);\n'
SEEDS = '            record.addAll(entries);\n            %s(record, storedSmsWatermark());\n'
# id -> (file, old, new), in the order of the runs; M-L are U-070's, re-anchored where the plan says so
INJ = {
    'M-G1': (PR, UNDER + 'date > storedSmsWatermark()', OPEN + 'date > storedSmsWatermark()'),
    'M-G2': (FE, LIMIT, 'queryBuilder.buildQueryForDataType(DataType.SMS, group, recordedAbove ? -1 : remaining)'),
    'M-G3': (FE, READ2, '            final Set<String> record = preferences.getSmsBackupRecord();\n'),
    'M-G4': (FE, READ2, '            final Set<String> record = before;\n'),
    'M-G5': (BW, SAID, '        if (true) {\n'),
    'M-G6': (BW, SAID, '        if (type != DataType.SMS) {\n'),
    'M-G7': (FE, LIMIT, 'queryBuilder.getQueryForSMS(group, watermark, max > 0 ? remaining + SmsBackupWindow.countAbove(before, watermark) : max)'),
    'M-G8': (FE, '                if (max > 0 && accepted.size() >= remaining) break;\n', ''),
    'M-G9': (PR, '        synchronized (SMS_RECORD_LOCK) {\n            final SmsSelection selection =\n', '        {\n            final SmsSelection selection =\n'),
    'M-G10': (PR, SEEDS % 'tellSelectionsAndPrune', SEEDS % 'SmsBackupWindow.prune'),
    'M-G11': (FE, 'SmsBackupWindow.countAbove(run.entries(), watermark) > 0', 'SmsBackupWindow.countAbove(before, watermark) > 0'),
    'M-G12': (PR, TELL + PRUNE, PRUNE + TELL),
    'M-G13': (PR, '                SMS_SELECTIONS.remove(this);\n', ''),
    'M-G14': (PR, '                SMS_SELECTIONS.remove(this);\n', '                SMS_SELECTIONS.clear();\n'),
    'M-G15': (FE, BESIDE, '        if (false) {\n'),
    'M-G16': (FE, 'max > 0 && first > 0 ? first + SmsBackupWindow.countAbove(stored, watermark) : first;', 'Integer.MAX_VALUE;'),
    'M-G17': (FE, 'if (!isRecorded(stored, entry)) lateStored++;', 'if (!isRecorded(before, entry)) lateStored++;'),
    'M-G18': (FE, '        return chosen;\n', '        Collections.sort(chosen);\n        return chosen;\n'),
    'M-G19': (FE, CLOSE, '            if (forward != null) {\n                window.close();\n                forward.close();\n            }\n'),
    'M-G20': (PR, COPY, COPY.replace('synchronized (SMS_RECORD_LOCK) ', '')),
    'M-L8a': (FE, '        if (dataType == DataType.SMS) {\n', '        if (dataType == DataType.SMS || dataType == DataType.MMS) {\n'),
    'M-L17': (FE, '                if (entriesAbove > 0 && isRecorded(record, SmsBackupWindow.entryOf(forward))) continue;\n', '                if (false) continue;\n'),
    'M-L18a': (FE, '        if (!run.marked) {\n', '        if (false) {\n'),
    'M-L18b': (PR, '        return sharedPreferences.contains(SmsBackupWindow.MARKER_KEY);\n', '        return false;\n'),
    'M-L19i': (FE, '            remaining = max > 0 ? max - Math.min(lateBefore, max) : max;\n', '            remaining = max;\n'),
    'M-L19ii': (FE, '                if (!isRecorded(before, entry)) lateBefore++;\n', '                lateBefore++;\n'),
    'M-L21': (FE, '                    if (run.watermark > 0) {\n', '                    if (run.watermark != 0) {\n'),
    'M-L25': (PR, '            tellSelectionsAndPrune(record, stored);\n', '            for (SmsSelection s : SMS_SELECTIONS) s.entries.addAll(record);\n'),
}
INJ_BLOBS = {
    'M-G1': 'bc504c0fe91c', 'M-G2': '374227704b0b', 'M-G3': '3643b97a79dd', 'M-G4': '876611a88cf9', 'M-G5': 'bf8854c2cfc9',
    'M-G6': '52008fb6b332', 'M-G7': '0523b050bbf1', 'M-G8': '7da737c4ce58', 'M-G9': '8f6c2d712701', 'M-G10': '99663c76530f',
    'M-G11': 'f627baacc3e1', 'M-G12': 'a018bcf5cf27', 'M-G13': 'c63a294eb895', 'M-G14': '6459f013cdd0', 'M-G15': '82c480406f50',
    'M-G16': 'd8b8091ac929', 'M-G17': '4a64c9a1e1cb', 'M-G18': '02ef22f14f83', 'M-G19': '95080bae8c9d', 'M-G20': 'acfcbe644372',
    'M-L8a': '9affcd4dee4d', 'M-L17': '774cf2490bd5', 'M-L18a': 'bff9b0d3e0fc', 'M-L18b': '20f120867c75', 'M-L19i': '846c969ad1f3',
    'M-L19ii': '56f8db513d47', 'M-L21': 'e42eb8dffb62', 'M-L25': '8af040728329',
}
RECORDED = {'M-G4': 'M-L26', **{i: i for i in INJ if i.startswith('M-L')}}  # id -> U-070's recorded run
FIVE = [P + 'service.' + c for c in ('LateVisibleSmsRegressionTest', 'LateVisibleSmsBackupTest', 'LateVisibleSmsSkipResetRestoreTest',
                                     'BackupQueryBuilderWindowTest')] + [P + 'preferences.SmsBackupWindowTest']
OWN = P + 'service.SmsRecordOverlapTest'
RAISE, RESET = 'restoreRaise_overlappingBackup', 'resetBetweenTheQueries'
RESET2, RESET0 = 'resetDuringTheForwardQuery', 'resetBetweenWatermarkAndRecord'
FWD, WIN = 'restorePrunes_duringForwardQuery_lateSmsUploaded', 'restorePrunes_duringWindowQuery_lateSmsUploaded'
READING, SEED = 'restorePrunes_betweenWatermarkAndRecord_lateSmsUploaded', 'upgradeSeeding_restorePrunesDuringTheSeedQuery_nothingUploaded'
SHARED, LOG = 'limitOne_twoRowsShareARecordedKey_laterSmsUploaded', 'logLine_lateSms'
FILL, STANDS = 'restoredRowsAboveTheWatermark_duringWindowQuery_newSmsUploaded', 'recordedRowAboveARaise_olderSmsIsNotPassedOver'
SEEDING, STOPS = 'raiseDuringTheSeedQuery_olderSmsIsNotPassedOver', 'uploadStops_smsAboveTheRaiseWentFirst'
CLOSED, LOOK = 'forwardQueryThrows_windowCursorClosed', 'lookDuringAWrite_waitsForItsEntry'
GUARDS = (FILL, STANDS, SEEDING, STOPS, CLOSED)  # green at the start
PRUNED, OTHERS = 'restoredRowPrunedAtOnce_newSmsUploaded', 'otherBackupsUploadAndPrune_newSmsUploaded'
FIRST, EVERY = 'raiseDuringWindowQuery_smsAboveItFirst_thenTheOldest', 'everyWayIntoTheRecord_isHeard'
TWO, ENDS = 'twoBackupsChooseAtOnce_bothHear', 'selectionEndsWithTheFetch_alsoWhenItFails'
SUITE = (1017, 2)   # tests and skipped tests of the whole suite: 995 + 22
# what the message of a failure must contain, so that a test does not fail for another reason: the label of its assertion
WHY = {RAISE: 'watermark after both', **dict.fromkeys((RESET, RESET2, RESET0), 'uploads of the backup with the Reset'),
       **dict.fromkeys((FWD, WIN, READING), 'uploads of this backup and the next'), SEED: 'uploads after the upgrade',
       SHARED: 'uploads of four backups', LOG: 'lines about the watermark', PRUNED: 'uploads of the new SMS',
       OTHERS: 'uploads after the other backups', FIRST: 'uploads of three backups', EVERY: 'recorded meanwhile',
       TWO: 'uploads of restored SMS', ENDS: 'selections after', LOOK: 'entries seen by a look', FILL: 'uploads of the new SMS',
       STANDS: 'uploads of four backups', SEEDING: 'uploads of four backups', STOPS: 'uploads before the stop', CLOSED: 'window cursor closed'}
WHY_AT_START = {ENDS: 'SMS_SELECTIONS', LOOK: 'beginSmsSelection'}   # neither exists before part 1
SETS = {'RED': set(WHY) - set(GUARDS), 'PART1': {LOG}, 'GREEN': set(), 'SUITE': set(), 'M-G1': {RAISE},
        'M-G2': {RESET, RESET0, FIRST, STANDS, SEEDING},
        'M-G3': {RESET, RESET2, RESET0, FWD, WIN, READING, SEED, PRUNED, OTHERS, EVERY, TWO},
        'M-G4': {FWD, WIN, READING, EVERY, TWO, FILL, STANDS}, 'M-G5': {LOG}, 'M-G6': {LOG},
        'M-G7': {SHARED, FILL, PRUNED, OTHERS, FIRST}, 'M-G8': {SHARED}, 'M-G9': {READING, RESET0},
        'M-G10': {SEED, EVERY}, 'M-G11': {FILL, PRUNED, OTHERS, FIRST}, 'M-G12': {SEED, EVERY, TWO},
        'M-G13': {ENDS}, 'M-G14': {OTHERS, TWO}, 'M-G15': {FIRST, STOPS}, 'M-G16': {STANDS},
        'M-G17': {SEEDING}, 'M-G18': {FIRST, STOPS}, 'M-G19': {CLOSED}, 'M-G20': {LOOK}}


def load(path):
    """-> (text with LF, True if the file has CRLF); a missing file ends the tool."""
    if not os.path.isfile(path):
        sys.exit(f'BAD no such file: {path}; nothing written')
    raw = open(path, 'rb').read()
    crlf = b'\r\n' in raw
    if crlf and raw.count(b'\n') != raw.count(b'\r\n'):
        sys.exit(f'BAD mixed line endings: {path}; nothing written')
    return raw.decode('utf-8').replace('\r\n', '\n'), crlf


def blob(text):
    b = text.encode('utf-8')
    return hashlib.sha1(b'blob %d\0' % len(b) + b).hexdigest()


def write(results):
    """Writes (path, text, crlf, expected blob or '') only if every blob is the expected one."""
    ok = all(blob(t).startswith(want) for _, t, _, want in results)
    for path, t, crlf, want in results:
        if ok:
            with open(path, 'wb') as f:
                f.write((t.replace('\n', '\r\n') if crlf else t).encode('utf-8'))
        state = 'BAD' if not blob(t).startswith(want) else 'ok '
        print(f"{state} {blob(t)} {'' if ok else 'NOT WRITTEN '}{path}")
    return ok


def swap(path, pairs):
    t, crlf = load(path)
    for name, old, new in pairs:
        if t.count(old) != 1:
            sys.exit(f'BAD {name}: old text found {t.count(old)} times in {path}; nothing written')
        t = t.replace(old, new)
    return t, crlf


def edits(plan):
    found = re.findall(r'^#### (E-\d+) (\w+) part (\d)[^\n]*\n+old:\n```\w+\n(.*?)^```\nnew:\n```\w+\n(.*?)^```$', load(plan)[0], re.S | re.M)
    if [e[0] for e in found] != EDITS or any(e[1] not in FILES or FILES[e[1]][1] != int(e[2]) for e in found):
        sys.exit('BAD the plan does not hold exactly E-1 to E-32; nothing written')
    return found


def files(plan):
    found = re.findall(r'^#### F-1 `([^`]+)`\n+```kotlin\n(.*?)^```$', load(plan)[0], re.S | re.M)
    if [p for p, _ in found] != [NEW[0]] or os.path.exists(NEW[0]) or not os.path.isdir(os.path.dirname(NEW[0])):
        sys.exit('BAD the plan does not hold exactly F-1, or the file exists already, or this is not the repository root; nothing written')
    return write([(NEW[0], found[0][1], False, NEW[1])])


def apply(plan, part):
    found, done = edits(plan), []
    for name, (path, p, start, end) in FILES.items():
        got = blob(load(path)[0])
        if p == int(part) and not got.startswith(start) or p < int(part) and not got.startswith(end):
            sys.exit(f'BAD {path} is not in the state before part {part}; nothing written')
    for name, (path, p, start, end) in FILES.items():
        if p == int(part):
            done.append((path, *swap(path, [(i, old, new) for i, f, _, old, new in found if f == name]), end))
    return write(done)


def text(plan, mode):
    bad = 0

    def say(fine, line):
        nonlocal bad
        bad += not fine
        print(('ok  ' if fine else 'BAD ') + line)
    for name, (path, part, start, end) in FILES.items():
        want, got = end if STATE[mode] >= part else start, blob(load(path)[0])
        say(got.startswith(want), f"blob={got} expected={want} {path}")
    for i, name, part, old, new in edits(plan):
        after = STATE[mode] >= int(part)
        n = load(FILES[name][0])[0].count(new if after else old)
        say(n == 1, f"{i} {'new' if after else 'old'} text found={n} {FILES[name][0]}")
    if mode == 'fixed':
        for i, (path, old, _) in INJ.items():
            n = load(path)[0].count(old)
            say(n == 1, f'{i} old text found={n} {path}')
    if STATE[mode]:
        n = load(PR)[0].count('SmsBackupWindow.prune(')
        say(n == 1, f'one place prunes the record, found={n} {PR}')
    for path, want in FIXTURES.items():
        got = blob(load(path)[0])
        say(got == want, f'blob={got} expected={want} {path}')
    got = blob(load(NEW[0])[0]) if os.path.isfile(NEW[0]) else 'absent'
    say(got == ('absent' if mode == 'start' else NEW[1]), f'{got} {NEW[0]}')
    print(f'RESULT mode={mode} mismatches={bad}')
    return bad == 0


def inject(name):
    path, old, new = INJ[name]
    end = next(f[3] for f in FILES.values() if f[0] == path)
    if blob(load(path)[0]) != end:
        sys.exit(f'BAD {path} is not the fixed file; nothing written')
    return write([(path, *swap(path, [(name, old, new)]), INJ_BLOBS[name])])


def kind(message):
    """The leading words of a failure: 'missing', 'unexpected', 'expected to be empty', 'SMS queries', ..."""
    first = re.sub(r'^[\w$]+(\.[\w$]+)+: ', '', message).split(' / ')[0]
    return re.split(r'[(:\[]', first)[0].strip()


def recording(name):
    """-> (every case, {failing case: leading words of the message U-070 recorded})"""
    rows = [l.split() for l in load(f'{REC}{RECORDED[name]}-cases.txt')[0].split('\n') if l.startswith('com.') and '#' in l]
    said = dict(l.split(' :: ', 1) for l in load(f'{REC}{RECORDED[name]}-message.txt')[0].split('\n') if ' :: ' in l)
    return {r[0] for r in rows}, {r[0]: kind(said[r[0].split('#')[1]]) for r in rows if r[1] in ('FAIL', 'ERROR')}


def expected(run):
    """-> (all test cases of the run's own classes, {case that must fail: a check of its message})"""
    every, want = set(), {}
    if run in RECORDED:
        every, words = recording(run)
        want = {k: (lambda m, w=w: kind(m) == w) for k, w in words.items()}
    if run in SETS:
        every = every | {f'{OWN}#{n}' for n in WHY}
        label = {**WHY, **(WHY_AT_START if run == 'RED' else {})}
        want.update({f'{OWN}#{n}': (lambda m, w=label[n]: w in m) for n in SETS[run]})
    return every, want


def expect(run):
    want = expected(run)[1]
    print(f'expected failing set ({len(want)}): ' + ', '.join(sorted(n.rsplit('.', 1)[-1] for n in want)))
    return True


def classes(run):
    print(' '.join(f'--tests {c}' for c in ([OWN] if run in SETS else []) + (FIVE if run in RECORDED else [])))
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


def check(run, results):
    every, want = expected(run)
    classes = sorted({k.split('#')[0] for k in every})
    failed, seen, odd = failing(results, classes)
    # every other class that ran: none may have a failing test
    rest = sorted({f[5:-4] for f in os.listdir(results) if re.fullmatch(r'TEST-.*\.xml', f)} - set(classes)) if os.path.isdir(results) else []
    failed2, seen2, odd2 = failing(results, rest)
    skips = sum(o.startswith('skipped: ') for o in odd2)
    print(f"{'BAD' if failed2 else 'ok '} other classes={len(rest)} tests={len(seen2)} failed={len(failed2)} skipped={skips}")
    odd |= {f'failed in another class: {k}' for k in failed2}
    if run == 'SUITE' and (len(seen) + len(seen2), skips) != SUITE:
        odd.add(f'the whole suite has {len(seen) + len(seen2)} tests, {skips} skipped, not {SUITE[0]} and {SUITE[1]}')
    passed = set(want) - set(failed)
    other = (('disturbed', odd), ('not run', every - seen), ('unknown', seen - every), ('failed, not expected', set(failed) - set(want)),
             ('failed for another reason', {k for k, m in failed.items() if k in want and not want[k](m)}))
    for label, names in other + (('expected to fail, passed', passed),):
        for n in sorted(names):
            print(f'BAD {label}: {n}')
    sound = not any(names for _, names in other)
    end = 'matches' if sound and not passed else 'SURVIVED' if sound and run in INJ else 'DOES NOT MATCH'
    print(f'RESULT run={run} cases={len(seen)} failed={len(failed)} expected={len(want)} {end}')
    return end == 'matches'


def following():
    log = load(MUTATIONS)[0]
    verdict = {}
    for part in re.split(r'^### ', log, flags=re.M)[1:]:
        found = re.search(r'^- verdict: (detected|survived|not conclusive)', part, re.M)
        verdict[part.split(' APPLYING ')[0]] = found.group(1) if found else 'none'
    count = lambda v: sum(x == v for x in verdict.values())
    print(f"applied={len(verdict)} restored={len(re.findall('^- restored: ', log, re.M))} detected={count('detected')} "
          f"survived={count('survived')} not-conclusive={count('not conclusive')} no-verdict={count('none')}")
    due = [i for i in INJ if 'detected' not in (verdict.get(i), verdict.get(i + '-r2'))]
    print(f"next={due[0] if due else 'none: go to I6'}")
    return True


if __name__ == '__main__':
    a = sys.argv[1:]
    usage = {'files': lambda: len(a) == 2, 'apply': lambda: len(a) == 3 and a[2] in ('1', '2'), 'text': lambda: len(a) == 3 and a[2] in STATE,
             'inject': lambda: len(a) == 2 and a[1] in INJ, 'expect': lambda: len(a) == 2 and a[1] in INJ,
             'classes': lambda: len(a) == 2 and a[1] in INJ, 'check': lambda: len(a) == 3 and (a[1] in SETS or a[1] in INJ),
             'next': lambda: len(a) == 1}
    if not a or a[0] not in usage or not usage[a[0]]():
        sys.exit(__doc__)
    sys.exit(0 if {'next': following}.get(a[0], globals().get(a[0]))(*a[1:]) else 1)
