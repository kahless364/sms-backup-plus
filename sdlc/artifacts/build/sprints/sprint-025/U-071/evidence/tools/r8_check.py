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
Exit 1 when a check fails (compare: when any key is not EQUAL; seeds-diff: when any line is not MATCH)."""
import fnmatch, os, re, sys, zipfile
PREFIXES = ('com.zegoggles.smssync.', 'androidx.work.', 'com.google.crypto.tink.', 'androidx.core.app.CoreComponentFactory',
            'androidx.profileinstaller.', 'androidx.room.MultiInstance')
HEAD = '# The proguard configuration file for the following section is '
END = '# End of content from '
def key(path):
    p = path.strip().replace('\\', '/')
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
    out, cur, body = [], None, []
    for raw in open(path, encoding='utf-8', errors='replace'):
        line = raw.rstrip('\r\n')
        if line.startswith(HEAD):
            cur, body = key(line[len(HEAD):]), []
        elif line.startswith(END) and cur is not None:
            out.append((cur, body)); cur = None
        elif cur is not None:
            body.append(line)
    return out
def read_norm(path):
    d, cur = {}, None
    for raw in open(path, encoding='utf-8'):
        line = raw.rstrip('\n')
        if line.startswith('=== '):
            cur = line[4:]; d.setdefault(cur, [])
        elif cur is not None:
            d[cur].append(line)
    return d
mode = sys.argv[1]
if mode == 'normalize':
    secs = sections(sys.argv[2])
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
sys.exit('unknown mode')
