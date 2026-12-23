"""R8 evidence for U-071 (contract-verification R8-1 to R8-6). usage (from the repository root):
  python -I -X utf8 r8_check.py normalize <configuration.txt> <out>     R8-6: one '=== <key>' line per section, then its
        body; key = kind:artifact without version, Gradle version or transform hash; sections sorted by key
  python -I -X utf8 r8_check.py compare <old normalized> <new normalized>   per key: EQUAL, CHANGED +a -r, ADDED, REMOVED
  python -I -X utf8 r8_check.py rules <normalized> <proguard-rules.pro>    R8-4: the contract-bearing rules are present
  python -I -X utf8 r8_check.py closure <packaged release manifest dump> <mapping.txt>   R8-2: manifest classes identity-mapped
  python -I -X utf8 r8_check.py core <seeds.txt|usage.txt> <out>        R8-3: entries of the contract prefixes only
  python -I -X utf8 r8_check.py seeds-diff <old seeds-core> <new seeds-core> <I4|I5|I6|other> [--prev-ksp=<file>] [<generated root> ...]
        ruling 58: every added (+) or removed (-) line printed with the pattern it matched, or FORBIDDEN / NO MATCH /
        NOT-GENERATED; a class of the app's own package must have its source under one of the generated roots (a
        removed line may instead be found as '.../java/<path>.java' in the previous increment's KSP file list)
  python -I -X utf8 r8_check.py services <release apk> <mapping.txt> <out>   Amendment A1: each META-INF/services entry
        with its name and implementation lines translated to original names through mapping.txt
  python -I -X utf8 r8_check.py section <normalized> <key> <out>        Amendment A1: the body of one section, to compare
        with the jar file's own content
  python -I -X utf8 r8_check.py zip-list <archive> <out>               Amendment A3: entry names, one per line, byte order, LF
  python -I -X utf8 r8_check.py zip-read <archive> <entry or pattern> <out>   Amendment A3: the entry's bytes unchanged; for
        a pattern ('*') all matching entries in archive order, one after the other; exit 1 and no output file if none matches
  python -I -X utf8 r8_check.py same-text <old> <new>                  Amendment A5: equal once CRLF is read as LF (in memory);
        the byte result is printed too
  python -I -X utf8 r8_check.py cov-diff <old jacoco-classes> <new jacoco-classes> <old jacoco.xml> <new jacoco.xml>
        Amendment A5: FELL, TOTAL, GONE, NEW, LINE-LOST and LINE-GONE fail, and so do missing reports; ROSE is recorded; in
        activity, falls (and lost lines) of together at most 10 are NOISE
  python -I -X utf8 r8_check.py seeds-listed <old seeds-core> <new seeds-core> <old mapping> <new mapping> <old dex> <new dex>
        Amendment A5, I3 only: every changed line must be an added abstract method that both release builds contain alike
Exit 1 when a check fails (compare: when any key is not EQUAL; seeds-diff: when any line is not MATCH)."""
import fnmatch, os, re, sys, zipfile
PREFIXES = ('com.zegoggles.smssync.', 'androidx.work.', 'com.google.crypto.tink.', 'androidx.core.app.CoreComponentFactory',
            'androidx.profileinstaller.', 'androidx.room.MultiInstance')
HEAD = '# The proguard configuration file for the following section is '
END = '# End of content from '
def key(path):
    p = path.strip().replace('\\', '/')
    m = re.match(r'^(.*?) \(extracted file: (.+)\)$', p)   # AGP 9.5's header: <coordinate or label> (extracted file: <path>)
    if m:
        lib = re.match(r'^[\w.\-]+:([\w.\-]+):[\w.\-]+$', m.group(1))
        if lib and m.group(2).split('/')[-2:-1] == ['transformed']:   # the path no longer names the library
            return 'lib:' + lib.group(1) + '/' + m.group(2).rsplit('/', 1)[-1]
        p = m.group(2)
    if p == '<unknown>':
        return 'unknown'
    name = p.rsplit('/', 1)[-1]
    if '/aapt_proguard_file/' in p:
        return 'aapt:' + name
    if '/default_proguard_files/' in p:
        return 'agp-default:' + re.sub(r'-\d[\w.\-]*$', '', name)
    if '/generated_proguard_file/' in p:
        return 'generated:' + name
    if p.endswith('/app/proguard-rules.pro'):
        return 'app:proguard-rules.pro'
    m = re.search(r'/transformed/shrink-rules/(.+)$', p)
    if m:
        return 'jar-rules:' + m.group(1)
    m = re.search(r'/transformed/([^/]+)/(.+)$', p)
    if m:
        return 'lib:' + re.sub(r'-\d[\w.\-]*$', '', m.group(1)) + '/' + m.group(2)
    return 'other:' + name
def sections(path):
    out, stray, cur, body = [], [], None, []
    for n, raw in enumerate(open(path, encoding='utf-8', errors='replace'), 1):
        line = raw.rstrip('\r\n')
        if line.startswith(HEAD):
            if cur is not None: stray.append(f'line {n}: a header inside {cur}')
            cur, body = key(line[len(HEAD):]), []
        elif line.startswith(END):
            if cur is None: stray.append(f'line {n}: an end line without a header')
            else: out.append((cur, body))
            cur = None
        elif cur is not None:
            body.append(line)
        elif line.strip():
            stray.append(f'line {n}: {line}')
    if cur is not None: stray.append(f'end of file: {cur} has no end line')
    return out, stray
def read_norm(path):
    d, cur = {}, None
    for raw in open(path, encoding='utf-8'):
        line = raw.rstrip('\n')
        if line.startswith('=== '):
            cur = line[4:]; d.setdefault(cur, [])
        elif cur is not None:
            d[cur].append(line)
    return d
def trim(lines):
    n = len(lines)
    while n and not lines[n - 1].strip(): n -= 1
    return lines[:n]
def read_map(path):
    cls, mem, cur = {}, {}, None
    for raw in open(path, encoding='utf-8', errors='replace'):
        line = raw.rstrip('\r\n')
        m = re.match(r'^(\S+) -> (\S+):$', line)
        if m:
            cur = m.group(1); cls[cur] = m.group(2); continue
        m = re.match(r'^\s+(?:\d+:\d+:)?(\S+ [^\s(]+\([^)]*\))(?::\d+){0,2} -> (\S+)$', line)
        if m and cur: mem.setdefault((cur, m.group(1)), set()).add(m.group(2))
    return cls, mem
def dex_methods(path):
    d = open(path, 'rb').read()
    u = lambda o: int.from_bytes(d[o:o + 4], 'little')
    h = lambda o: int.from_bytes(d[o:o + 2], 'little')
    def leb(o):
        r = s = 0
        while True:
            b = d[o]; o += 1; r |= (b & 127) << s; s += 7
            if b < 128: return r, o
    def string(i):
        o = u(u(60) + 4 * i); _, o = leb(o); return d[o:d.index(b'\0', o)].decode('utf-8', 'replace')
    typ = lambda i: string(u(u(68) + 4 * i))
    def proto(i):
        o = u(76) + 12 * i; par = u(o + 8)
        return '(' + ''.join(typ(h(par + 4 + 2 * k)) for k in range(u(par) if par else 0)) + ')' + typ(u(o + 4))
    out = {}
    for i in range(u(96)):
        base = u(100) + 32 * i; o = u(base + 24)
        if not o: continue
        n = []
        for _ in range(4):
            v, o = leb(o); n.append(v)
        for _ in range(n[0] + n[1]): _, o = leb(o); _, o = leb(o)
        for count in n[2:]:
            idx = 0
            for _ in range(count):
                diff, o = leb(o); acc, o = leb(o); code, o = leb(o); idx += diff
                q = u(92) + 8 * idx
                out[(typ(u(base)), string(u(q + 4)) + proto(h(q + 2)))] = (acc, code != 0)
    return out
mode = sys.argv[1]
if mode == 'normalize':
    secs, stray = sections(sys.argv[2])
    if stray:
        for s in stray: print('OUTSIDE', s)
        sys.exit(f'outside={len(stray)}: text outside a section; nothing written')
    seen = {}
    with open(sys.argv[3], 'w', encoding='utf-8') as f:
        for k, body in sorted(secs, key=lambda s: s[0]):
            n = seen[k] = seen.get(k, 0) + 1
            f.write(f'=== {k}' + (f' #{n}' if n > 1 else '') + '\n' + ''.join(b + '\n' for b in body))
    print(f'sections={len(secs)} keys={len(seen)}')
    sys.exit(0 if secs else 1)
if mode == 'compare':
    a, b = read_norm(sys.argv[2]), read_norm(sys.argv[3])
    bad = 0
    for k in sorted(set(a) | set(b)):
        if k not in b: print('REMOVED', k); bad += 1
        elif k not in a: print('ADDED', k); bad += 1
        elif a[k] == b[k]: print('EQUAL', k)
        elif trim(a[k]) == trim(b[k]): print('TRAILING-BLANKS', k, len(a[k]) - len(trim(a[k])), '->', len(b[k]) - len(trim(b[k])))
        else:
            add = sum(1 for x in b[k] if x not in a[k]); rem = sum(1 for x in a[k] if x not in b[k])
            print(f'CHANGED +{add} -{rem}', k); bad += 1
    print('ALL EQUAL' if not bad else f'DIFFERENT {bad}')
    sys.exit(1 if bad else 0)
if mode == 'rules':
    d = read_norm(sys.argv[2]); text = '\n'.join(l for v in d.values() for l in v)
    def has(s): return s in text
    checks = [
        ('a|b worker names or constructors', has('-keepnames @androidx.hilt.work.HiltWorker class * extends androidx.work.ListenableWorker')
             or ('-keep public class * extends androidx.work.ListenableWorker {' in text and 'public <init>(...);' in text)),
        ('a -keepnames @HiltWorker', has('-keepnames @androidx.hilt.work.HiltWorker class * extends androidx.work.ListenableWorker')),
        ('b -keep ListenableWorker constructors', has('-keep public class * extends androidx.work.ListenableWorker {') and has('public <init>(...);')),
        ('c -keep WorkerParameters', has('-keep class androidx.work.WorkerParameters')),
        ('d Tink protobuf fields', has('-keepclassmembers class * extends com.google.crypto.tink.shaded.protobuf.GeneratedMessageLite {') and has('<fields>;')),
        ('e SystemForegroundService <init>', has('-keep class androidx.work.impl.foreground.SystemForegroundService { <init>(); }')),
        ('f Hilt @EntryPoint', has('-keep,allowobfuscation,allowshrinking @dagger.hilt.EntryPoint class *')),
    ]
    agp = next((v for k, v in d.items() if k.startswith('agp-default:proguard-android-optimize.txt')), [])
    agptext = '\n'.join(agp)
    checks.append(('AGP default -keepattributes has Signature and RuntimeVisibleAnnotations',
                   '-keepattributes' in agptext and 'Signature' in agptext and 'RuntimeVisibleAnnotations' in agptext))
    strip = lambda ls: [x for x in '\n'.join(ls).rstrip('\n').split('\n')]
    app = strip(d.get('app:proguard-rules.pro', []))
    pro = strip([l.rstrip('\r') for l in open(sys.argv[3], encoding='utf-8').read().split('\n')])
    checks.append(('g app:proguard-rules.pro section equals the committed file', app == pro))
    checks.append(('g -dontoptimize present', '-dontoptimize' in app))
    for name, ok in checks: print(('OK   ' if ok else 'FAIL ') + name)
    sys.exit(0 if all(ok for name, ok in checks if not name.startswith(('a -', 'b -'))) else 1)
if mode == 'closure':
    names = set(re.findall(r':(?:name|appComponentFactory)\(0x[0-9a-f]+\)="([A-Za-z0-9_.$]+)"', open(sys.argv[2], encoding='utf-8').read()))
    mapped = {}
    for line in open(sys.argv[3], encoding='utf-8', errors='replace'):
        m = re.match(r'^([A-Za-z0-9_.$]+) -> ([A-Za-z0-9_.$]+):$', line.rstrip('\r\n'))
        if m: mapped[m.group(1)] = m.group(2)
    bad = 0
    for n in sorted(names):
        if n in mapped:
            ok = mapped[n] == n; bad += not ok
            print(('OK   ' if ok else 'FAIL ') + f'{n} -> {mapped[n]}')
        elif re.match(r'^[a-z][\w]*(\.[\w$]+)+$', n) and re.match(r'^[A-Z]\w*[a-z]', n[n.rfind('.') + 1:]):
            print(f'NOT-IN-MAPPING {n}')
    print(f'manifest-classes-in-mapping={sum(1 for n in names if n in mapped)} not-identity={bad}')
    sys.exit(1 if bad else 0)
if mode == 'seeds-diff':
    HILT = ['Hilt_*', '*_Factory', '*_HiltModules*', '*_HiltModule', '*_AssistedFactory*', '*_MembersInjector',
            '*_GeneratedInjector', '*_HiltComponents*', '*_ComponentTreeDeps', 'Dagger*']
    HILT_PKG = ['hilt_aggregated_deps.*', 'dagger.hilt.internal.aggregatedroot.codegen.*']
    KOTLIN = [r'\$default\(', r'access\$', r'\bCompanion\b', r'\$WhenMappings', r'\$EntriesMappings', r'\$\$delegatedProperties']
    WORKER = re.compile(r'^com\.zegoggles\.smssync\.(service\.BackupWorker|service\.RestoreWorker|worker\.BackupTriggerWorker): '
                        r'(BackupWorker|RestoreWorker|BackupTriggerWorker)\(')
    old = open(sys.argv[2], encoding='utf-8').read().splitlines()
    new = open(sys.argv[3], encoding='utf-8').read().splitlines()
    inc = sys.argv[4]
    prev_ksp = [a.split('=', 1)[1] for a in sys.argv[5:] if a.startswith('--prev-ksp=')]
    roots = [a for a in sys.argv[5:] if not a.startswith('--prev-ksp=')]
    prev = [l.strip() for p in prev_ksp for l in open(p, encoding='utf-8')]
    LIBRARY = ('androidx.work.', 'androidx.core.app.', 'androidx.profileinstaller.', 'androidx.room.')
    from collections import Counter
    co, cn = Counter(old), Counter(new)
    changed = [('-', l) for l in sorted((co - cn).elements())] + [('+', l) for l in sorted((cn - co).elements())]
    bad = 0
    for sign, line in changed:
        cls, _, member = line.partition(': ')
        simple = cls[cls.rfind('.') + 1:]
        top = simple.split('$')[0]
        if cls.startswith('com.google.crypto.tink.') or WORKER.match(line):
            verdict = 'FORBIDDEN'
        elif cls.startswith(LIBRARY) or (inc == 'I5' and not cls.startswith('com.zegoggles.smssync.')):
            verdict = 'NO MATCH'
        elif inc in ('I4', 'I6'):
            pat = next((p for p in HILT if fnmatch.fnmatchcase(simple, p) or fnmatch.fnmatchcase(top, p)), None) \
                or next((p for p in HILT_PKG if fnmatch.fnmatchcase(cls, p)), None)
            verdict = f'MATCH {pat}' if pat else 'NO MATCH'
            if pat and cls.startswith('com.zegoggles.smssync.'):
                rel = cls.split('$')[0].replace('.', '/') + '.java'
                found = any(os.path.isfile(os.path.join(r, rel)) for r in roots)
                if not found and sign == '-' and any(l.endswith('/java/' + rel) for l in prev):
                    found, verdict = True, f'MATCH {pat} (generated at the previous increment)'
                if not found:
                    verdict = f'NOT-GENERATED {pat}'
        elif inc == 'I5':
            text = member or simple
            pat = next((p for p in KOTLIN if re.search(p, text)), None)
            verdict = f'MATCH {pat}' if pat else 'NO MATCH'
        else:
            verdict = 'NO MATCH'
        bad += not verdict.startswith('MATCH')
        print(f'{verdict} {sign} {line}')
    print(f'changed={len(changed)} not-accepted={bad}')
    sys.exit(1 if bad else 0)
if mode == 'core':
    blocks = []
    for raw in open(sys.argv[2], encoding='utf-8', errors='replace'):
        line = raw.rstrip('\r\n')
        if line and not line[0].isspace():
            blocks.append([line])
        elif blocks and line:
            blocks[-1].append(line)
    keep = sorted([b[0]] + sorted(b[1:]) for b in blocks if b[0].startswith(PREFIXES))
    out = [l for b in keep for l in b]
    open(sys.argv[3], 'w', encoding='utf-8').write(''.join(l + '\n' for l in out))
    print(f'core-entries={len(keep)} core-lines={len(out)}')
    sys.exit(0 if out else 1)
if mode == 'services':
    orig = {}
    for line in open(sys.argv[3], encoding='utf-8', errors='replace'):
        m = re.match(r'^([A-Za-z0-9_.$]+) -> ([A-Za-z0-9_.$]+):$', line.rstrip('\r\n'))
        if m: orig[m.group(2)] = m.group(1)
    tr = lambda n: orig.get(n, n + ' (unmapped)')
    entries, pairs = [], []
    with zipfile.ZipFile(sys.argv[2]) as z:
        for name in sorted(z.namelist()):
            if not name.startswith('META-INF/services/') or name.endswith('/'):
                continue
            iface = name[len('META-INF/services/'):]
            impls = [l.split('#')[0].strip() for l in z.read(name).decode('utf-8', 'replace').splitlines()]
            impls = sorted(tr(i) for i in impls if i)
            entries.append(f'ENTRY {iface} = {tr(iface)}')
            pairs.append(f'PAIR {tr(iface)} -> ' + ', '.join(impls))
    open(sys.argv[4], 'w', encoding='utf-8').write(''.join(l + '\n' for l in sorted(pairs) + entries))
    print(f'services={len(entries)} unmapped={sum(l.count("(unmapped)") for l in pairs)}')
    sys.exit(0 if entries else 1)
if mode == 'section':
    d = read_norm(sys.argv[2])
    if sys.argv[3] not in d:
        sys.exit(f'no section {sys.argv[3]}')
    body = '\n'.join(d[sys.argv[3]]).strip('\n')
    open(sys.argv[4], 'w', encoding='utf-8', newline='\n').write(body + '\n')   # LF on every OS (Amendment A2, B-8)
    print(f'section {sys.argv[3]} lines={body.count(chr(10)) + 1}')
    sys.exit(0)
if mode == 'zip-list':
    with zipfile.ZipFile(sys.argv[2]) as z:
        names = sorted(z.namelist(), key=lambda n: n.encode('utf-8'))
    open(sys.argv[3], 'wb').write(''.join(n + '\n' for n in names).encode('utf-8'))
    print(f'entries={len(names)} so={sum(n.endswith(".so") for n in names)} '
          f'dex={sum(bool(re.match(r"classes[0-9]*[.]dex$", n)) for n in names)}')
    sys.exit(0 if names else 1)
if mode == 'zip-read':
    with zipfile.ZipFile(sys.argv[2]) as z:
        names = z.namelist()
        hit = [n for n in names if n == sys.argv[3]] or [n for n in names if fnmatch.fnmatchcase(n, sys.argv[3])]
        if not hit:
            print('entries-read=0')
            sys.exit(1)
        data = b''.join(z.read(n) for n in hit)
    open(sys.argv[4], 'wb').write(data)
    print(f'entries-read={len(hit)} bytes={len(data)}')
    sys.exit(0)
if mode == 'same-text':
    a, b = (open(p, 'rb').read() for p in sys.argv[2:4])
    x, y = a.replace(b'\r\n', b'\n'), b.replace(b'\r\n', b'\n')
    print(f"bytes={'equal' if a == b else 'different'} text={'equal' if x == y else 'different'} "
          f"cr={a.count(bytes([13]))}/{b.count(bytes([13]))} lines={x.count(bytes([10]))}/{y.count(bytes([10]))}")
    sys.exit(0 if x == y and x else 1)
if mode == 'cov-diff':
    def rows(path):
        r = {}
        for line in open(path, encoding='utf-8').read().splitlines():
            n, _, v = line.rpartition(' ')
            if line.startswith('NOCOUNTER '): r[line] = None
            else: r[n] = tuple(map(int, v.split('/')))
        return r
    old, new = rows(sys.argv[2]), rows(sys.argv[3])
    act = 'com/zegoggles/smssync/activity/'
    falls = sum(max(0, v[0] - new[n][0]) for n, v in old.items() if v and new.get(n) and n.startswith(act))
    bad = 0 if old and new else 1
    for n in sorted(set(old) | set(new)):
        if n not in new: verdict = 'GONE'
        elif n not in old: verdict = 'NEW'
        elif old[n] == new[n]: continue
        elif old[n][1] != new[n][1]: verdict = 'TOTAL'
        elif new[n][0] > old[n][0]: verdict = 'ROSE'
        else: verdict = 'NOISE' if n.startswith(act) and falls <= 10 else 'FELL'   # the known alternation (plan 2.6)
        bad += verdict not in ('ROSE', 'NOISE')
        show = lambda v: '-' if v is None else f'{v[0]}/{v[1]}'
        print(verdict, n, show(old.get(n)), '->', show(new.get(n)))
    if len(sys.argv) < 6 or not all(os.path.isfile(p) for p in sys.argv[4:6]):
        print('LINES-NOT-COMPARED: a jacoco.xml is missing'); bad += 1
    else:
        import xml.etree.ElementTree as ET
        def hit(path):
            return {(p.get('name'), s.get('name'), int(l.get('nr'))): int(l.get('ci')) > 0
                    for p in ET.parse(path).getroot().iter('package') for s in p.findall('sourcefile') for l in s.findall('line')}
        x, y = hit(sys.argv[4]), hit(sys.argv[5])
        bad += not x or not y
        inact = lambda k: k[0].startswith(act.rstrip('/'))
        lost = sum(1 for k in x if inact(k) and x[k] and y.get(k) is False)
        for k in sorted(set(x) | set(y)):
            o, w = x.get(k), y.get(k)
            if o == w: continue
            if o and w is False: verdict = 'LINE-NOISE' if inact(k) and lost <= 10 else 'LINE-LOST'
            elif o: verdict = 'LINE-GONE'                       # a covered line the report no longer counts
            else: verdict = 'LINE-GAINED' if w else 'LINE-UNCOVERED-MOVED'
            bad += verdict in ('LINE-LOST', 'LINE-GONE')
            print(verdict, f'{k[0]}/{k[1]}:{k[2]}')
    print(f'coverage-not-accepted={bad}')
    sys.exit(1 if bad else 0)
if mode == 'seeds-listed':
    from collections import Counter
    old, new = (open(p, encoding='utf-8').read().splitlines() for p in sys.argv[2:4])
    maps = [read_map(p) for p in sys.argv[4:6]]
    dexes = [dex_methods(p) for p in sys.argv[6:8]]
    PRIM = {'void': 'V', 'boolean': 'Z', 'byte': 'B', 'char': 'C', 'short': 'S', 'int': 'I', 'long': 'J', 'float': 'F', 'double': 'D'}
    def desc(name, cls):
        dims = name.count('[]'); name = name.replace('[]', '')
        return '[' * dims + (PRIM.get(name) or 'L' + cls.get(name, name).replace('.', '/') + ';')
    def judge(sign, line):
        if sign == '-': return 'removed'
        cls, _, member = line.partition(': ')
        if cls.startswith(('com.zegoggles.', 'com.google.crypto.tink.')): return 'app or Tink class'
        m = re.match(r'^(\S+) ([^\s(]+)\(([^)]*)\)$', member)
        if not m: return 'not a method'
        if cls not in old or cls not in new: return 'its class is not a seed in both'
        found = []
        for (names, members), dex in zip(maps, dexes):
            if names.get(cls) != cls: return 'its class is not kept by name'
            short = members.get((cls, member), set())
            if len(short) != 1: return 'not in both mappings'
            sig = '(' + ''.join(desc(a, names) for a in m.group(3).split(',') if a) + ')' + desc(m.group(1), names)
            got = dex.get((desc(cls, names), min(short) + sig))
            if got is None: return 'not in both release dex files'
            found.append((min(short), *got))
        if found[0] != found[1]: return f'differs between the builds {found[0]} {found[1]}'
        if not found[0][1] & 0x400 or found[0][2]: return 'not abstract'
        return f'LISTED name={found[0][0]} flags={found[0][1]:#x} abstract'
    changed = [('-', l) for l in sorted((Counter(old) - Counter(new)).elements())] + [('+', l) for l in sorted((Counter(new) - Counter(old)).elements())]
    bad = 0
    for sign, line in changed:
        verdict = judge(sign, line); ok = verdict.startswith('LISTED'); bad += not ok
        print((verdict if ok else 'REFUSED (' + verdict + ')') + f' {sign} {line}')
    print(f'changed={len(changed)} refused={bad}')
    sys.exit(1 if bad else 0)
sys.exit('unknown mode')
