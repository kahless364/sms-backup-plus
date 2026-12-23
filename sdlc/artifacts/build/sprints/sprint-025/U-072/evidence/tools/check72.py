"""U-072: checks that no tool of U-063, U-068 or U-071 makes. Reads only; writes only <out>. Exit 0: as expected; 1: stop; 2: usage.
usage (from the repository root): python -I -X utf8 check72.py <mode> ...
  crc <apk> <out>                      one line '<crc32> <size> <entry>' per entry, sorted by name
  crcdiff <old> <new> [<entry> ...]    entries added, removed or changed; only the named entries may be changed
  refs <apk> <out>                     what the dex files refer to outside themselves: classes, methods, fields
  manifest <old dump> <new dump>       aapt2 dumps: exactly the four compile-level values 35/15 -> 37/17 differ, nothing else
  javac <raw gate log> [<raw log of the baseline>]   both :app Java compilations ran; every javac warning with its task
  vcs <old release apk> <new release apk> <old commit> <new commit>   that one entry differs in the commit id only
  code <old apk> <new apk> <dexdump> <work folder>   instructions method by method, offsets and indices left out
  levels <I0 cases> <probe cases> <test source folder>   the probe's cases by the level they ran at
  three <lint report.xml>              no finding in NewApi, ExportedReceiver, ForegroundServiceType
  findings <lint report.xml at 35> <lint report.xml at 37>   finding by finding: SAME, NEW, GONE
  baseline <old baseline> <new baseline> <report made before the refresh> <report at 35> <module folder>   the account of AC-6 (b)
  cut <baseline>                       ruling 161: shorten a path that runs through Gradle's transforms/ folder; nothing else"""
import collections, os, re, subprocess, sys, zipfile
import xml.etree.ElementTree as ET
if len(sys.argv) < 3: sys.exit(__doc__)
mode, a, bad = sys.argv[1], sys.argv[2:], []
FORBIDDEN = ('NewApi', 'ExportedReceiver', 'ForegroundServiceType')
def lines(p): return open(p, encoding='utf-8', errors='replace').read().splitlines()
def put(p, rows): open(p, 'w', encoding='utf-8', newline='\n').write(''.join(r + '\n' for r in rows))

if mode == 'crc':
    with zipfile.ZipFile(a[0]) as z:
        rows = [f'{i.CRC:08x} {i.file_size} {i.filename}' for i in sorted(z.infolist(), key=lambda i: i.filename)]
    put(a[1], rows); print('entries', len(rows))
    if not rows: bad.append('empty archive')
elif mode == 'crcdiff':
    def table(p): return {l.split(' ', 2)[2]: tuple(l.split(' ', 2)[:2]) for l in lines(p)}
    old, new = table(a[0]), table(a[1])
    if not old or not new: bad.append('an input is empty')
    for n in sorted(set(old) - set(new)): bad.append('entry gone: ' + n)
    for n in sorted(set(new) - set(old)): bad.append('entry new: ' + n)
    for n in sorted(set(old) & set(new)):
        if old[n] != new[n]:
            print('CHANGED', n, *old[n], '->', *new[n])
            if n not in a[2:]: bad.append('content changed: ' + n)
    print(f'entries {len(old)} -> {len(new)}')
elif mode == 'refs':
    def dex(d):
        u4 = lambda o: int.from_bytes(d[o:o + 4], 'little')
        u2 = lambda o: int.from_bytes(d[o:o + 2], 'little')
        def text(i):
            o = u4(u4(60) + 4 * i)
            while d[o] & 128: o += 1
            return d[o + 1:d.index(b'\0', o + 1)].decode('utf-8', 'replace')
        kind = [text(u4(u4(68) + 4 * i)) for i in range(u4(64))]
        def proto(i):
            o = u4(76) + 12 * i; p = u4(o + 8)
            return '(' + ''.join(kind[u2(p + 4 + 2 * k)] for k in range(u4(p) if p else 0)) + ')' + kind[u4(o + 4)]
        own = {kind[u4(u4(100) + 32 * i)] for i in range(u4(96))}
        use = [(k, 'class ' + k) for k in kind if k.startswith('L')]
        for i in range(u4(80)):
            o = u4(84) + 8 * i; c = kind[u2(o)]; use.append((c, f'field {c}->{text(u4(o + 4))}:{kind[u2(o + 2)]}'))
        for i in range(u4(88)):
            o = u4(92) + 8 * i; c = kind[u2(o)]; use.append((c, f'method {c}->{text(u4(o + 4))}{proto(u2(o + 2))}'))
        return own, use
    own, use = set(), []
    with zipfile.ZipFile(a[0]) as z:
        names = [n for n in z.namelist() if re.fullmatch(r'classes\d*\.dex', n)]
        for n in names:
            o, u = dex(z.read(n)); own |= o; use += u
    rows = sorted({t for c, t in use if c not in own and not c.startswith('[')})
    put(a[1], rows); print(f'dex={len(names)} own-classes={len(own)} outside-references={len(rows)}')
    if not rows: bad.append('nothing read')
elif mode == 'vcs':
    n = 'META-INF/version-control-info.textproto'
    x, y = (zipfile.ZipFile(p).read(n).decode('utf-8') for p in a[:2])
    for text, want in ((x, a[2]), (y, a[3])):
        if re.findall(r'\b[0-9a-f]{40}\b', text) != [want]: bad.append('not exactly the commit id of its gate: ' + want[:8])
    if x.replace(a[2], '') != y.replace(a[3], ''): bad.append('differs in more than the commit id')
    print(f'{n}: {a[2][:8]} -> {a[3][:8]}')
elif mode == 'code':
    def methods(apk, tag):
        out = {}
        with zipfile.ZipFile(apk) as z: names = [n for n in z.namelist() if re.fullmatch(r'classes\d*\.dex', n)]; blobs = [z.read(n) for n in names]
        for i, b in enumerate(blobs):
            p = os.path.join(a[3], f'{tag}{i}.dex'); open(p, 'wb').write(b)
            run = subprocess.run([a[2], '-d', p], capture_output=True)
            if run.returncode: sys.exit('dexdump failed')
            cls = name = kind = key = None
            for l in run.stdout.decode('utf-8', 'replace').splitlines():
                m = re.match(r"  Class descriptor  : '(.*)'", l)
                if m: cls, key = m[1], None; out.setdefault(cls, []); continue
                m = re.match(r"      (name|type|access) +: (.*)", l)
                if m:
                    if m[1] == 'name': name = m[2]
                    elif m[1] == 'type': kind = m[2]
                    else: key = f'{cls} {name} {kind}'; out[key] = [m[2]]
                    continue
                m = re.match(r'[0-9a-f]+: .*\|[0-9a-f]{4}: (.*)', l)
                if m and key: out[key].append(re.sub(r' // .*', '', m[1]))
                elif key and re.match(r' {8}0x[0-9a-f]+ - 0x[0-9a-f]+$|  +(L\S+;|<any>) -> 0x', l): out[key].append(l.strip())
        return out
    x, y = methods(a[0], 'o'), methods(a[1], 'n')
    if not x or not y: bad.append('nothing read')
    for k in sorted(set(x) ^ set(y)): bad.append(('gone: ' if k in x else 'new: ') + k)
    for k in sorted(set(x) & set(y)):
        if x[k] != y[k]:
            bad.append('changed code: ' + k)
            for s, u, v in (('-', x[k], y[k]), ('+', y[k], x[k])):
                for l in list((collections.Counter(u) - collections.Counter(v)).elements())[:6]: print('   ', s, l)
    print(f'classes and members {len(x)} -> {len(y)}')
elif mode == 'levels':
    def cases(p): return {m[1]: m[2] for m in (re.match(r'(\S+#.+) (PASS|FAIL|ERROR|SKIP)( |$)', l) for l in lines(p)) if m}
    first, probe = cases(a[0]), cases(a[1])
    src = {}
    for d, _, fs in os.walk(a[2]):
        for f in fs:
            if f.endswith(('.java', '.kt')):
                text = re.sub(r'(?ms)^[ \t]*/\*.*?\*/|^[ \t]*//[^\n]*', '', open(os.path.join(d, f), encoding='utf-8').read())
                pack = re.search(r'(?m)^package ([\w.]+)', text)
                marks = [(m.start(), m[2]) for m in re.finditer(r'(?m)^(?:(?:public|final|abstract|open|internal|private) )*(class|object) (\w+)', text)]
                for i, (at, name) in enumerate(marks):
                    head = text[:at]; head = head[max(head.rfind('\n}'), head.rfind('\nimport'), 0):]
                    body = text[at:marks[i + 1][0] if i + 1 < len(marks) else len(text)]
                    pins = set(re.findall(r'@Config\([^)]*sdk[^)]*\)(?:\s*@\w+(?:\([^)]*\))?)*\s*(?:public )?(?:void|fun) (\w+|`[^`]+`)', body))
                    src[(pack[1] + '.' if pack else '') + name] = ('PINNED' if re.search(r'@Config\([^)]*sdk', head) else 'DEFAULT' if '@RunWith(RobolectricTestRunner' in head else 'NO-ROBOLECTRIC', {p.strip('`') for p in pins})
    def level(case):
        c, n = case.split('#', 1)
        if c not in src: return 'UNKNOWN'
        kind, pins = src[c]; return 'PINNED' if kind == 'DEFAULT' and n in pins else kind
    if not first or not probe: bad.append('BLIND: a case list is empty')
    table = collections.Counter((level(c), r) for c, r in probe.items())
    for k in ('DEFAULT', 'PINNED', 'NO-ROBOLECTRIC', 'UNKNOWN'):
        n = sum(v for (l, _), v in table.items() if l == k)
        what = {'DEFAULT': 'ran at the default level of the copy', 'PINNED': 'kept their pinned level', 'NO-ROBOLECTRIC': 'run without an Android level'}.get(k, 'class not found in the sources')
        if n or k != 'UNKNOWN': print(f'{k} {what}: cases={n} ' + ' '.join(f'{r.lower()}={table[(k, r)]}' for r in ('PASS', 'FAIL', 'ERROR', 'SKIP')))
        if n and k == 'UNKNOWN': bad.append('classes without a source, their level is not known: ' + ' '.join(sorted({c.split('#')[0] for c in probe if level(c) == k})))
    lost = sorted(set(first) - set(probe)); lk = collections.Counter(level(c) for c in lost)
    print(f'NOT-RUN listed at S3-I0, no result here: cases={len(lost)} ' + ' '.join(f'{k}={v}' for k, v in sorted(lk.items())))
    for c in sorted(set(probe) - set(first)): print('EXTRA', c, probe[c])
    for (l, c), n in sorted(collections.Counter((level(c), c.split('#')[0]) for c, r in probe.items() if r in ('FAIL', 'ERROR')).items()): print('FAILING', l, c, n)
elif mode == 'cut':
    raw = open(a[0], 'rb').read(); rx = rb'(<location\s+file=")[^"]*/transforms/[^"/]+/(transformed/[^"]+")'
    new, n = re.subn(rx, rb'\1\2', raw); left = len(re.findall(rb'file="[^"]*transforms/', new))
    if n: open(a[0], 'wb').write(new)
    print(f'paths cut {n}, left {left}')
    if not n or left: bad.append('nothing to cut, or a path of another form')
elif mode == 'manifest':
    want = {'compileSdkVersion(0x01010572)=35': 'compileSdkVersion(0x01010572)=37',
            'compileSdkVersionCodename(0x01010573)="15" (Raw: "15")': 'compileSdkVersionCodename(0x01010573)="17" (Raw: "17")',
            'platformBuildVersionCode=35': 'platformBuildVersionCode=37', 'platformBuildVersionName=15': 'platformBuildVersionName=17'}
    old, new = lines(a[0]), lines(a[1]); seen = []
    if len(old) != len(new): bad.append(f'line counts differ: {len(old)} and {len(new)}')
    for n, (x, y) in enumerate(zip(old, new), 1):
        if x == y: continue
        k = next((k for k in want if x.endswith(k) and re.search(r'[: ]$', x[:-len(k)])), None)
        if k and y == x[:-len(k)] + want[k]: seen.append(k); print('EXPECTED', x.strip(), '->', y.strip())
        else: bad.append(f'line {n}: {x.strip()} -> {y.strip()}')
    for k in want:
        if seen.count(k) != 1: bad.append(f'expected change seen {seen.count(k)} times: {k}')
    for f, r in ((old, a[0]), (new, a[1])):
        for s in ('targetSdkVersion(0x01010270)=35', 'minSdkVersion(0x0101020c)=24'):
            if sum(l.endswith(s) for l in f) != 1: bad.append(f'not exactly once in {os.path.basename(r)}: {s}')
elif mode == 'javac':
    def read(p):
        ran, found, task = set(), [], '?'
        for l in lines(p):
            m = re.match(r'> Task (\S+)(.*)', l)
            if m:
                task = m[1]
                if re.search(r':compile\w*JavaWithJavac$', task) and not re.search(r'UP-TO-DATE|FROM-CACHE|NO-SOURCE|SKIPPED', m[2]): ran.add(task)
            elif re.search(r'(^|: )(warning|error): |^Note: |^\d+ (warning|error)s?$', l) and re.search(r'JavaWithJavac$|:hiltJavaCompile', task):
                found.append(task + ' ' + re.sub(r'^\S*?[/\\](?=(app|k9mail-vendored)[/\\]src[/\\])', '', l.strip()).replace('\\', '/'))
        return ran, found
    ran, now = read(a[0])
    for t in sorted(ran): print('RAN', t)
    for l in now: print(l)
    need = {':app:compileDebugJavaWithJavac', ':app:compileReleaseJavaWithJavac'}
    if need - ran: bad.append('did not compile: ' + ' '.join(sorted(need - ran)))
    if not any(' Note: ' in l or 'warning: ' in l for l in now): bad.append('BLIND: no javac output of any kind in this log')
    if len(a) > 1:
        before = read(a[1])[1]
        for l in sorted(set(now) - set(before)):
            if ' Note: ' in l: print('NEW-NOTE', l)
            else: bad.append('new javac output: ' + l)
        for l in sorted(set(before) - set(now)): print('GONE', l)
    for l in now:
        if l.startswith(':app:') and re.search(r'warning: |error: ', l) and 'UnitTest' not in l.split(' ')[0]: bad.append('app javac warning: ' + l)
elif mode in ('three', 'findings', 'baseline'):
    C = collections.Counter
    def entries(p):
        out = []
        for i in ET.parse(p).getroot().findall('issue'):
            loc = i.find('location'); loc = {} if loc is None else loc.attrib
            out.append({'id': i.get('id'), 'message': i.get('message'), 'file': loc.get('file', '').replace('\\', '/'), 'line': loc.get('line', ''), 'column': loc.get('column', ''),
                        'quoted': (i.get('errorLine1') or '').strip(), 'marker': (i.get('errorLine2') or '').strip()})
        return out
    def place(e): return re.sub(r'^.*?/(?=app/)', '', e['file']) if re.match(r'[A-Za-z]:|/', e['file']) else e['file']
    def show(e): return f"{e['id']} {os.path.basename(e['file'])}:{e['line']} | {e['message']}"
    def real(es): return [e for e in es if not e['id'].startswith('LintBaseline')]
    def take(pool, test):                      # remove and return the first entry that fits
        for i, e in enumerate(pool):
            if test(e): return pool.pop(i)
    if mode == 'three':
        rep = entries(a[0]); hit = [e for e in rep if e['id'] in FORBIDDEN]
        print(f'findings read {len(rep)}, in the three categories {len(hit)}')
        if not rep: bad.append('BLIND: the report lists nothing')
        for e in hit: bad.append(show(e))
    elif mode == 'findings':
        x, y = real(entries(a[0])), real(entries(a[1])); key = lambda e: (e['id'], place(e), e['line'], e['column'], e['message'])
        if not x or not y: bad.append('BLIND: a report lists nothing')
        cx, cy = C(map(key, x)), C(map(key, y))
        for w, d in (('NEW', cy - cx), ('GONE', cx - cy)):
            for k, n in sorted(d.items()): print(f'{w} x{n} {k[0]} {k[1]}:{k[2]}:{k[3]} | {k[4]}')
        print(f'findings {len(x)} -> {len(y)}: same {sum((cx & cy).values())}, new {sum((cy - cx).values())}, gone {sum((cx - cy).values())}')
    else:
        old, new, rep, at35 = (entries(p) for p in a[:4]); total = len(old), len(new)
        note = ' '.join(e['message'] for e in rep if e['id'] == 'LintBaselineFixed'); rep, at35 = real(rep), real(at35)
        same = lambda e, f, *ks: all(e[k] == f[k] for k in ks) and os.path.basename(e['file']) == os.path.basename(f['file'])
        ALL = ('id', 'file', 'message', 'line', 'column', 'quoted', 'marker')
        added, kept, changed = [], 0, []
        for r in rep:                          # 1. what lint reported before the refresh, each finding by its line
            e = take(new, lambda e: same(e, r, 'id', 'message', 'line'))
            if e: added.append((e, take(at35, lambda q: same(q, r, 'id', 'message', 'line', 'column'))))
            else: bad.append('reported but not baselined: ' + show(r))
        for e in new[:]:                       # 2. unchanged in every attribute
            if take(old, lambda o: all(o[k] == e[k] for k in ALL)): new.remove(e); kept += 1
        for e in sorted(new, key=lambda e: (e['id'], e['file'], int(e['line'] or 0))):   # 3. same finding, something changed
            o = take(old, lambda o: all(o[k] == e[k] for k in ('id', 'file', 'message'))) or take(old, lambda o: (o['id'], o['file']) == (e['id'], e['file']))
            if o: changed.append((o, e))
            else: bad.append('baselined but not reported before the refresh: ' + show(e))
        for e in old: print('REMOVED', show(e))
        for i in sorted({e['id'] for e, _ in added}):
            es = [(e, q) for e, q in added if e['id'] == i]; print(f'ADDED {i} {len(es)} (at compileSdk 35: {sum(q is not None for _, q in es)})')
            for e, q in es: print('  ' + ('at 35 too  ' if q else 'ONLY AT 37 ') + show(e))
        def source(e):
            p = os.path.join(a[4], e['file']); n = int(e['line'] or 0)
            return open(p, encoding='utf-8').read().splitlines()[n - 1:n + 2] if os.path.isfile(p) and n else []
        for o, e in changed:
            print('CHANGED', show(e))
            for k in ALL[2:]:
                if o[k] != e[k]: print(f'    {k}: {o[k]!r} -> {e[k]!r}')
            s = source(e); print('    the source there reads: ' + (s[0].strip() if s else '(no source file)'))
            if e['id'] in FORBIDDEN:
                ok = e['id'] == 'ExportedReceiver' and e['file'] == 'src/main/AndroidManifest.xml' and o['message'] == e['message'] \
                    and '<receiver' in ''.join(s[:1]) and 'android:name=".receiver.BackupBroadcastReceiver"' in ''.join(s[:1]) and (not e['quoted'] or 'BackupBroadcastReceiver' in e['quoted'])
                print('    contract-bound entry (CNTR-005): ' + ('the same receiver, moved in the manifest' if ok else 'NOT SHOWN to be the same receiver'))
                if not ok: bad.append('changed entry in a forbidden category: ' + show(e))
        for e, _ in added:
            if e['id'] in FORBIDDEN: bad.append('newly baselined in a forbidden category: ' + show(e))
        final = entries(a[1])
        if any(e['id'] in ('NewApi', 'ForegroundServiceType') for e in final): bad.append('NewApi or ForegroundServiceType in the baseline')
        if [e['file'] for e in final if e['id'] == 'ExportedReceiver'] != ['src/main/AndroidManifest.xml']: bad.append('ExportedReceiver is not the one manifest entry')
        m = re.match(r'(\d+) errors?/warnings?', note); n = int(m[1]) if m else 0
        if n != len(old): bad.append(f'lint did not find {n} baseline entries, the refresh removed {len(old)}')
        for e in final:
            if 'transforms/' in e['file']: bad.append('TRANSFORM path in an entry (row D20): ' + e['id'])
            elif re.search(r'^([A-Za-z]:|/)|Use' + r'rs/|App' + 'Data', e['file']): bad.append('machine path in an entry (row D20): ' + e['id'])
        print(f'entries {total[0]} -> {total[1]}: unchanged {kept}, changed {len(changed)}, removed {len(old)}, added {len(added)}')
else: sys.exit(__doc__)
for b in bad: print('STOP', b)
print(f'{mode}-exit={1 if bad else 0}')
sys.exit(1 if bad else 0)
