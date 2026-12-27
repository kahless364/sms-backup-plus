"""BUG-048: applies the exact texts of plan.md (E-n, N-n) and of faults.md beside this file (F-n), so that none is
typed, and holds a run against them. Standard library only.
Call:  python -I -X utf8 -B bug048.py <repository root> <plan.md> <verb> <id> ...

  list                        every block and its file
  apply   E-1 N-2 ...         edits and new files, each once
  check   E-1 N-2 ...         is each in place? writes nothing
  inject  F-1 | restore F-1   one fault on the complete change, and back
  classes F-1                 Gradle's --tests for the run of a fault
  judge   F-1 | GREEN         the last run against the plan

A block begins with '#### <id> `<path>`' and holds one ~~~ fence. N-n: the whole file. E-n, F-n: hunks, each after a
line '@@'; ' ' keeps a line, '-' takes it away, '+' adds it. The old lines of a hunk must stand in the file exactly
once, or nothing is written. The file keeps its line ends. F-n also has a line 'Must fail:'; every other test of the
classes that hold those tests must pass. GREEN: all tests of the two new classes pass, and the totals of the run
follow. A result that is older than the edited files does not count.
"""
import glob
import os
import re
import sys
import xml.etree.ElementTree as ET


def blocks(*sources):
    text = '\n'.join(read(source)[0] for source in sources)
    out = {}
    for m in re.finditer(r'^#### ([ENF]-\w+) `([^`]+)`[^\n]*\n(.*?)^~~~\w+\n(.*?)^~~~$', text, re.S | re.M):
        name, body = m[1], m[4]
        if name in out:
            sys.exit('BAD plan: two blocks ' + name)
        part = out[name] = {'path': m[2], 'fail': set()}
        fail = re.search(r'^Must fail: (.*)$', m[3], re.M)
        if fail:
            part['fail'] = set(re.findall(r'`(\w+)`', fail[1]))
        if name[0] == 'N':
            part['text'] = body
            continue
        part['hunks'] = []
        for hunk in re.split(r'^@@\n', body, flags=re.M)[1:]:
            lines = hunk.splitlines(True)
            if any(line[0] not in ' -+\n' for line in lines):
                sys.exit('BAD plan block ' + name)
            lines = [' \n' if line == '\n' else line for line in lines]
            part['hunks'].append(tuple(''.join(line[1:] for line in lines if line[0] in keep) for keep in (' -', ' +')))
    return out


def read(path):
    raw = open(path, 'rb').read().decode('utf-8')
    return raw.replace('\r\n', '\n'), '\r\n' in raw


def write(path, text, crlf):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'wb') as f:
        f.write((text.replace('\n', '\r\n') if crlf else text).encode('utf-8'))


def swap(path, name, hunks, back):
    text, crlf = read(path)
    for old, new in hunks:
        if back:
            old, new = new, old
        if text.count(old) != 1:
            sys.exit('BAD %s: a hunk occurs %d times; nothing written. It begins: %s' % (name, text.count(old), old[:90]))
        text = text.replace(old, new)
    write(path, text, crlf)


def new_tests(known):
    """Full class name -> the names of its tests, from the plan's test files."""
    out = {}
    for part in known.values():
        text = part.get('text', '')
        names = set(re.findall(r'@Test\s+fun (\w+)', text))
        if names:
            out[re.search(r'^package (\S+)', text, re.M)[1] + '.' + re.search(r'^class (\w+)', text, re.M)[1]] = names
    return out


def judge(root, known, name):
    results = os.path.join(root, 'app/build/test-results/testDebugUnitTest')
    want, bad = known[name]['fail'] if name != 'GREEN' else set(), False
    touched = [os.path.join(root, p['path']) for n, p in known.items() if n == name or (name == 'GREEN' and n[0] != 'F')]
    since = max(os.path.getmtime(path) for path in touched if os.path.exists(path))
    for cls, names in new_tests(known).items():
        if name != 'GREEN' and not names & want:
            continue
        path = os.path.join(results, 'TEST-%s.xml' % cls)
        if not os.path.exists(path) or os.path.getmtime(path) < since:
            print('BAD no result, or one older than the last edit:', cls)
            bad = True
            continue
        cases = {c.get('name'): any(c.find(k) is not None for k in ('failure', 'error', 'skipped'))
                 for c in ET.parse(path).getroot().iter('testcase')}
        failed = {n for n, f in cases.items() if f}
        differs = sorted((failed ^ (names & want)) | (set(cases) ^ names))
        bad |= bool(differs)
        print('%s cases=%d failed=%d %s' % (cls, len(cases), len(failed), 'NOT AS PLANNED' if differs else 'as planned'))
        for n in differs:
            print('  %s: %s' % ('failed' if n in failed else 'passed' if n in cases else 'not run', n))
    if name == 'GREEN':
        total = [0, 0, 0, 0]
        for path in glob.glob(os.path.join(results, 'TEST-*.xml')):
            suite = ET.parse(path).getroot()
            total = [t + int(suite.get(k)) for t, k in zip(total, ('tests', 'failures', 'errors', 'skipped'))]
        print('suite tests=%d failures=%d errors=%d skipped=%d' % tuple(total))
    print('RESULT', name, 'DOES NOT MATCH' if bad else 'matches')
    return 1 if bad else 0


def main():
    if len(sys.argv) < 4:
        sys.exit(__doc__)
    root, verb, names = sys.argv[1], sys.argv[3], sys.argv[4:]
    known = blocks(sys.argv[2], os.path.join(os.path.dirname(os.path.abspath(__file__)), 'faults.md'))
    if verb == 'list':
        for name, part in known.items():
            print(name, part['path'])
        return 0
    allowed = {'apply': 'EN', 'check': 'EN', 'inject': 'F', 'restore': 'F', 'classes': 'F', 'judge': 'F'}.get(verb, '')
    if verb == 'judge' and names == ['GREEN']:
        return judge(root, known, 'GREEN')
    if not names or any(n not in known or n[0] not in allowed for n in names) or (allowed == 'F' and len(names) != 1):
        sys.exit(__doc__)
    if verb == 'judge':
        return judge(root, known, names[0])
    if verb == 'classes':
        print(' '.join('--tests ' + c for c, t in new_tests(known).items() if t & known[names[0]]['fail']))
        return 0
    bad = 0
    for name in names:
        part = known[name]
        path = os.path.join(root, part['path'])
        if verb == 'check':
            text = read(path)[0] if os.path.exists(path) else ''
            good = text == part['text'] if 'text' in part else all(text.count(new) == 1 for _, new in part['hunks'])
            bad += not good
            print('ok' if good else 'BAD', name, part['path'])
            continue
        if 'text' in part:
            write(path, part['text'], False)
        else:
            swap(path, name, part['hunks'], verb == 'restore')
        print({'apply': 'APPLIED', 'inject': 'INJECTED', 'restore': 'RESTORED'}[verb], name, part['path'])
    return 1 if bad else 0


sys.exit(main())
