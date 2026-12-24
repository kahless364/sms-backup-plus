"""U-087: checks no tool of U-063, U-068, U-071 or U-072 makes. Reads only; writes only <out> and <temp folder>. Exit 0: as expected; 1: stop; 2: usage;
3 (args, comp): the reading is complete and gives the contrary answer: the option or the form is there before, or missing after. The line 'answer=' says so in words.
usage (from the repository root): python -I -X utf8 u087_check.py <mode> ...
  args <raw log> <out> before|switch|after   the javac options the reading printed for the five tasks; 'before': no Hilt task has fast-init; 'after': both have it;
                                           'switch': the reading right after the edit, without clean: both Hilt tasks have it and had to run, the app's two compile tasks did not
  argdiff <old out> <new out>              AC-4 (a): three lists equal; the two Hilt lists only longer, by the Android plugin's options
  comp <debug java> <release java> before|after [<baseline java>]   AC-1 (c), AC-3: counts, hashes, scoped bindings, worker map
  wire <before debug java> <after debug java> <before release java> <after release java> <out> [<reference java>]
                                           AC-3, IC-2: what each binding is made of, in either form, compared; <out>: the table. The reference is only reported on
  r8 <old mapping> <new mapping> <old usage> <new usage> <generated root>   AC-5: both lists class by class, by original names
  apk <old apk> <new apk> [<old mapping> <new mapping>]             AC-6: entry names, and which contents differ
  dex <old apk> <new apk> <dexdump> <temp folder> <generated root> [<old mapping> <new mapping>]   AC-6: class by class, method by method
  cov <output of r8_check.py cov-diff> <old packages> <new packages>   AC-7 (c), (d): only the ruled lines may differ (rulings 142, 164, 178, 179)
  form <debug apk> <release apk> <mapping> <dexdump> <temp folder> before|after   IC-1, IC-2: nested classes, worker names"""
import collections, glob, hashlib, os, re, subprocess, sys, zipfile
if len(sys.argv) < 4: print(__doc__); sys.exit(2)
mode, a, bad, contrary, code = sys.argv[1], sys.argv[2:], [], [], 1
C = collections.Counter
HILT = (':app:hiltJavaCompileDebug', ':app:hiltJavaCompileRelease')
FIVE = HILT + (':app:compileDebugJavaWithJavac', ':app:compileReleaseJavaWithJavac', ':app:compileDebugUnitTestJavaWithJavac')
FAST = '-Adagger.fastInit=enabled'
WORKERS = ('com.zegoggles.smssync.service.BackupWorker', 'com.zegoggles.smssync.service.RestoreWorker', 'com.zegoggles.smssync.worker.BackupTriggerWorker')
COMP = r'com\.zegoggles\.smssync\.(DaggerApp_HiltComponents_SingletonC|App_HiltComponents)(\$.*)?'
def lines(p): return open(p, encoding='utf-8', errors='replace').read().splitlines()

def kind(cls, root):          # why a class may differ, or None
    if re.fullmatch(COMP, cls): return 'component'
    if cls.startswith('dagger.'): return 'dagger'
    top = cls.split('$')[0]
    if re.fullmatch(r'\w+_(\w*Factory|AssistedFactory_Impl|MembersInjector)', top.rsplit('.', 1)[-1]):
        if not cls.startswith('com.zegoggles.'): return 'factory (library, by name)'
        if glob.glob(os.path.join(glob.escape(root), 'ksp', '*', 'java', *top.split('.')) + '.java'): return 'factory (generated source found)'
    return None

def judge(diff, root, what):  # diff: class -> text
    seen = C()
    for c in sorted(diff):
        k = kind(c, root); seen[k or 'NOT ALLOWED'] += 1
        print(what, (k or 'NOT ALLOWED') + ':', c, diff[c])
        if not k: bad.append(f'{what}: a class outside the allowed kinds differs: {c}')
    print(f'{what} classes that differ: {len(diff)} ' + ' '.join(f'[{k}]={n}' for k, n in sorted(seen.items())))

def read_map(p, number=True): # original class -> (residual name, {(residual member, argument types): {original names}}, {original member lines})
    out, cur = {}, None       # number: leave out the running number R8 writes into the internal name of a lambda ('...InternalSyntheticLambda$3$<hash>'); it is no original name
    for l in lines(p):
        if number: l = re.sub(r'(\$\$InternalSynthetic\w+\$)\d+\$', r'\1N$', l)
        m = re.match(r'(\S+) -> (\S+):$', l)
        if m: cur = out[m[1]] = (m[2], {}, set()); continue
        m = re.match(r'\s+(?:\d+:\d+:)?(\S+) ([^\s(]+)(\([^)]*\))?(?::\d+)*(?::\d+)? -> (\S+)$', l)
        if m and cur:
            args = m[3] if m[3] else ':' + m[1]
            cur[1].setdefault((m[4], args), set()).add(m[2]); cur[2].add(f'{m[1]} {m[2]}{m[3] or ""}')
    return out

PRIM = dict(V='void', Z='boolean', B='byte', C='char', S='short', I='int', J='long', F='float', D='double')
class Names:                  # residual -> original names, for a release dex; without a mapping every name stays
    def __init__(s, mapping, supers):
        s.map = read_map(mapping) if mapping else {}
        s.back = {v[0]: k for k, v in s.map.items()}; s.sup = supers; s.memo = {}
    def cls(s, n): return s.back.get(n, n)
    def desc(s, d): return re.sub(r'L([^;]+);', lambda m: 'L' + s.cls(m[1].replace('/', '.')) + ';', d)
    def java(s, d):           # one translated descriptor in the mapping's spelling
        n = len(d) - len(d.lstrip('[')); d = d[n:]
        return (d[1:-1] if d[0] == 'L' else PRIM[d]) + '[]' * n
    def member(s, holder, name, sig):   # holder: residual dotted name; sig: residual descriptor
        k = (holder, name, sig)
        if k not in s.memo:
            t = s.desc(sig)
            key = '(' + ','.join(s.java(x) for x in re.findall(r'\[*(?:L[^;]+;|[A-Z])', t[1:t.index(')')])) + ')' if t[0] == '(' else ':' + s.java(t)
            found, todo, done = None, [holder], set()
            while todo and not found:
                h = todo.pop(0)
                if h in done: continue
                done.add(h); e = s.map.get(s.cls(h)); found = e and e[1].get((name, key)); todo += s.sup.get(h, [])
            s.memo[k] = ('|'.join(sorted(found)) if found else name) + t
        return s.memo[k]

def dexes(apk, tag, tool, tmp):
    with zipfile.ZipFile(apk) as z: blobs = [z.read(n) for n in sorted(z.namelist()) if re.fullmatch(r'classes\d*\.dex', n)]
    os.makedirs(tmp, exist_ok=True)
    for i, b in enumerate(blobs):
        p = os.path.join(tmp, f'{tag}{i}.dex'); open(p, 'wb').write(b)
        r = subprocess.run([tool, '-d', p], capture_output=True)
        if r.returncode: sys.exit('dexdump failed')
        yield b, r.stdout.decode('utf-8', 'replace').splitlines()

def classes(apk, tag, tool, tmp, mapping=None):   # original class -> {member: [facts and instructions]}
    raw, sup, cur, key, name, part = {}, {}, None, None, None, ''
    for _, text in dexes(apk, tag, tool, tmp):
        for l in text:
            m = re.match(r"  Class descriptor  : 'L(.*);'", l)
            if m: cur = m[1].replace('/', '.'); raw[cur] = {('', '', ''): []}; sup[cur] = []; key = None; part = ''; continue
            if cur is None: continue
            m = re.match(r"  (Access flags|Superclass) +: (.*)|    #\d+ +: '(L.*;)'$", l)
            if m:
                if m[1] != 'Access flags':
                    d = m[3] or m[2].strip("'"); sup[cur].append(d[1:-1].replace('/', '.')); raw[cur]['', '', ''].append(('d', 'super ' + d))
                else: raw[cur]['', '', ''].append(('x', m[2]))
                continue
            m = re.match(r'  (Static fields|Instance fields|Direct methods|Virtual methods) ', l)
            if m: part = m[1]; continue
            m = re.match(r'      (name|type|access|value) +: (.*)', l)
            if m:
                if m[1] == 'name': name = m[2].strip("'")
                elif m[1] == 'type': key = ('m' if 'methods' in part else 'f', name, m[2].strip("'")); raw[cur][key] = [('x', part)]
                else: raw[cur][key].append(('x', l.strip()))
                continue
            m = re.match(r'[0-9a-f]+: .*?\|[0-9a-f]{4}: (.*)', l)
            if m and key: raw[cur][key].append(('i', re.sub(r' // .*', '', m[1]))); continue
            if key and re.match(r' {8}0x[0-9a-f]+ - 0x[0-9a-f]+$', l): raw[cur][key].append(('x', l.strip()))
            m = key and re.match(r' +(L\S+;|<any>) -> (0x[0-9a-f]+)$', l)
            if m: raw[cur][key].append(('d', m[1] + ' -> ' + m[2]))
    n = Names(mapping, sup)
    def fact(t, x):
        if t == 'd': return n.desc(x)
        m = re.match(r'(const-string\S* v\d+, |value +: )(".*)$', x)
        if m: return (m[1], m[2])                    # compared raw and translated, see same()
        if t == 'x': return x
        m = re.search(r'(\[*)L([^;\s]+);\.([^\s:]+):(\S+)$', x)
        if m: return x[:m.start()] + m[1] + 'L' + n.cls(m[2].replace('/', '.')) + ';.' + n.member(m[2].replace('/', '.'), m[3], m[4])
        return n.desc(x)
    out = {}
    for c, ms in raw.items():
        out[n.cls(c)] = {(k[0] + ' ' + n.member(c, k[1], k[2]) if k[0] else 'class'): [fact(t, x) for t, x in v] for k, v in ms.items()}
    return out, n

def same(u, v, nu, nv):
    if len(u) != len(v): return False
    for x, y in zip(u, v):
        if x == y: continue
        if isinstance(x, tuple) and isinstance(y, tuple) and x[0] == y[0] and '"' + nu.cls(x[1].strip('"')) + '"' == '"' + nv.cls(y[1].strip('"')) + '"': continue
        return False
    return True

if mode == 'args':
    log, got, out = lines(a[0]), {}, []
    for l in log:
        m = re.match(r'U087 (:\S+) (begin|end|set|from|arg)(?: (.*))?$', l)
        if m: got.setdefault(m[1], []).append((m[2], m[3] or ''))
    state = {m[1]: m[2] for m in (re.match(r'U087 (:\S+) outcome (\S+)$', l) for l in log) if m}
    for t in FIVE:
        rows = got.get(t, [])
        if not rows or rows[0][0] != 'begin' or rows[-1][0] != 'end' or sum(k == 'begin' for k, _ in rows) != 1: bad.append('BLIND: no complete reading of ' + t); continue
        args = [v.split(' ', 1)[1] for k, v in rows if k == 'arg']
        if rows[-1][1] != f'args={len(args)}': bad.append('BLIND: lines are missing for ' + t)
        out += [f'{t} {k} {v}' for k, v in rows]; print(t, state.get(t, 'NO-OUTCOME'), f'args={len(args)}', 'fast-init=' + str(args.count(FAST)))
        if t in HILT and (FAST in args) != (a[2] != 'before'): contrary.append(f'{t}: fast-init is ' + ('there' if FAST in args else 'missing'))
        if a[2] == 'switch':
            if t in FIVE[:4] and state.get(t) != ('EXECUTED' if t in HILT else 'UP-TO-DATE'): bad.append(f'{t}: outcome {state.get(t)} right after the edit')
        elif state.get(t) != 'UP-TO-DATE': bad.append(f'{t}: outcome {state.get(t)}, not UP-TO-DATE: this reading does not speak of the build before it')
        if t == FIVE[2] and not {'-Werror', '-Xlint:unchecked'} <= set(args): bad.append('BLIND: the control (-Werror, -Xlint:unchecked) is not shown for ' + t)
    open(a[1], 'w', encoding='utf-8', newline='\n').write(''.join(x + '\n' for x in out))
    usable = not any(b.startswith('BLIND') for b in bad) and (a[2] != 'switch' or all(state.get(t) == 'EXECUTED' for t in HILT))
    if contrary and usable: code = 3
    print('answer=' + ('none, the reading is not usable' if not usable else 'contrary, ' + '; '.join(contrary) if contrary else 'expected')); bad += contrary
elif mode == 'argdiff':
    ALLOWED = {FAST, '-Adagger.hilt.android.internal.disableAndroidSuperclassValidation=true', '-Adagger.hilt.android.internal.projectType=APP', '-Adagger.hilt.internal.useAggregatingRootProcessor=false'}
    def read(p):
        r = {}
        for l in lines(p):
            t, k, v = (l.split(' ', 2) + [''])[:3]; r.setdefault(t, {'arg': [], 'set': []})
            if k in ('arg', 'set'): r[t][k].append(v.split(' ', 1)[1] if k == 'arg' else v)
        return r
    x, y = read(a[0]), read(a[1])
    if set(x) != set(FIVE) or set(y) != set(FIVE): bad.append('BLIND: not the five tasks in both files')
    else:
        for t in FIVE:
            o, n = x[t]['arg'], y[t]['arg']
            if x[t]['set'] != y[t]['set']: bad.append(f'{t}: another setting: {x[t]["set"]} -> {y[t]["set"]}')
            if t not in HILT:
                print(t, 'EQUAL' if o == n else 'DIFFERENT', len(o), len(n))
                if o != n: bad.append(f'{t}: gone {list((C(o) - C(n)).elements())}, new {list((C(n) - C(o)).elements())}, or another order')
                continue
            more = n[len(o):]; print(t, f'{len(o)} -> {len(n)}, added: ' + ' '.join(more))
            if n[:len(o)] != o: bad.append(f'{t}: the earlier arguments are not all there in their order')
            rest = more[:]
            if '--system' in rest: i = rest.index('--system'); del rest[i:i + 2]
            for v in rest:
                if v not in ALLOWED: bad.append(f'{t}: an argument that is not in the allowed list: {v}')
            if FAST not in more: bad.append(f'{t}: {FAST} was not added')
elif mode == 'comp':
    src = [open(p, encoding='utf-8').read() for p in a[:2]]
    def scoped(t): return sorted(re.findall(r'this\.(\w+) = DoubleCheck\.provider\(', t))
    def count(t, w): return sum(w in l for l in t.splitlines())
    for v, t in zip(('debug', 'release'), src):
        print(v, f'lines={len(t.splitlines())} SwitchingProvider={count(t, "SwitchingProvider")} DoubleCheck.provider={count(t, "DoubleCheck.provider")} sha256={hashlib.sha256(t.encode()).hexdigest()}')
        if (count(t, 'SwitchingProvider') > 0) != (a[2] == 'after'): contrary.append(f'{v}: the form is not the one expected {a[2]} the change')
        for w in WORKERS:
            if len(re.findall(r'mapBuilder\.put\("' + re.escape(w) + '"', t)) != 1: bad.append(f'{v}: the worker map does not name {w} once')
    if src[0] != src[1]: bad.append('debug and release differ')
    for n in scoped(src[0]): print('scoped', n)
    if len(a) > 3:
        old = open(a[3], encoding='utf-8').read()
        if scoped(old) != scoped(src[0]) or count(old, 'DoubleCheck.provider') != count(src[0], 'DoubleCheck.provider'): bad.append('the scoped bindings are not the baseline\'s: ' + ' '.join(scoped(old)))
        else: print('scoped bindings equal the baseline\'s:', len(scoped(old)))
    if contrary: code = 3
    print('answer=' + ('contrary, ' + '; '.join(contrary) if contrary else 'expected')); bad += contrary
elif mode == 'wire':
    class Odd(Exception): pass
    def split(s):                              # top-level arguments
        out, d, w = [], 0, ''
        for ch in s:
            d += (ch in '(<{') - (ch in ')>}')
            if ch == ',' and d == 0: out.append(w.strip()); w = ''
            else: w += ch
        return out + [w.strip()] if w.strip() else out
    def call(s):                               # 'f(x, y)' -> f, [x, y]; the whole text must be one call
        m = re.match(r'(new )?([\w.]+)(<[^()]*>)?\(', s)
        if not m or not s.endswith(')'): raise Odd(s)
        d = 0
        for i in range(m.end() - 1, len(s)):
            d += (s[i] == '(') - (s[i] == ')')
            if d == 0 and i < len(s) - 1: raise Odd(s)
        return (m[1] or '') + m[2], split(s[m.end():-1])
    def wiring(p):
        text = re.sub(r'\s+', ' ', re.sub(r'//[^\n]*', '', open(p, encoding='utf-8').read())); rows = {}
        impls = re.split(r'(?=private static final class \w+CImpl extends )', text)[1:]
        fields, cases, methods = {}, {}, {}
        for part in impls:
            own = re.match(r'private static final class (\w+)', part)[1]
            for f, e in re.findall(r'this\.(\w+Provider) = (.*?);', part): fields[f] = (own, e)
            for n, e in re.findall(r'case (\d+): return \(T\) (.*?); (?=case \d+:|default:)', part): cases[own, n] = e
            for f, e in re.findall(r'[\w>] (\w+)\( ?\) \{ return (.*?); \}', part): methods[f] = e
        def strip(e):
            e = re.sub(r'^singletonCImpl\.|^activityRetainedCImpl\.', '', e.strip())
            m = re.fullmatch(r'\(Provider\) \((.*)\)|\(\(Provider\) \((.*)\)\)', e)
            return strip(m[1] or m[2]) if m else e
        def made(e, own=None, skip=()):        # -> (type or module method, wrapper, [dependencies])
            e = strip(e)
            m = re.fullmatch(r'(DoubleCheck|SingleCheck)\.provider\((.*)\)', e)
            if m: n, _, d = made(m[2], own); return n, m[1], d
            if e in fields: o, x = fields[e]; n, w, d = made(x, o); return n, w, d
            m = re.fullmatch(r'(\w+Provider)\.get\(\)', e)
            if m: return made(m[1])
            m = re.fullmatch(r'new SwitchingProvider<\w*>\(.*, (\d+)\)', e)
            if m:
                if (own, m[1]) not in cases: raise Odd(e)
                return made(cases[own, m[1]], own)
            m = re.fullmatch(r'new (\w+_AssistedFactory)\(\) \{ @Override public (\w+) create\(([^)]*)\) \{ return (.*); \} \}', e)
            if m:
                n, _, d = made(m[4], own, tuple(x.split()[-1] for x in m[3].split(',')))
                if n != m[2]: raise Odd(e)
                return m[1], '', [n + '(' + ', '.join(d) + ')']
            f, x = call(e)
            if re.fullmatch(r'\w+_AssistedFactory_Impl\.createFactoryProvider', f):
                n, _, d = made(x[0]); return f[:-len('_Impl.createFactoryProvider')], '', [n + '(' + ', '.join(d) + ')']
            m = re.fullmatch(r'(\w+)_(Provide\w+)Factory\.(create|provide\w*)', f)
            if m:
                if m[3] != 'create' and m[3].lower() != m[2].lower(): raise Odd(e)
                x = [] if m[1] == 'ApplicationContextModule' else x   # its one argument is the module that holds the Context
                return m[1] + '.' + m[2], '', [name(y) for y in x]
            m = re.fullmatch(r'(\w+)_Factory\.create', f) or re.fullmatch(r'new (\w+)', f)
            if m:
                if skip and tuple(x[:len(skip)]) != skip: raise Odd(e)
                return m[1], '', [name(y) for y in x[len(skip):]]
            if f in methods and not x: return made(methods[f], own)
            raise Odd(e)
        def name(e): n, w, _ = made(e); return n + ('*' if w == 'DoubleCheck' else '')      # '*': the one shared instance
        for f in fields:
            n, w, d = made(f)
            if n not in rows or w == 'DoubleCheck': rows[n] = (w, d)
        for f, e in methods.items():
            if re.match(r'\w+_Provide\w+Factory\.provide', e) and 'mapOf' not in e: n, w, d = made(e); rows[n] = (w, d)
        maps = [('worker map: ' + k, name(v)) for k, v in re.findall(r'mapBuilder\.put\("([\w.]+)", (.*?)\);', text)]
        maps += [('view-model map: ' + k, name(v)) for k, v in re.findall(r'singletonMap\((\w+)\.lazyClassKeyName, (\(\(Provider\) \(\w+\)\))\)', text)]
        maps += [('App: ' + k, name(v) if v.endswith('.get()') else ('the worker map' if 'mapOfString' in methods.get(v[:-2], '') else v)) for k, v in re.findall(r'App_MembersInjector\.(\w+)\(instance, (.*?)\);', text)]
        return rows, maps
    try: t = [wiring(p) for p in a[:4]]
    except Odd as e: t = None; bad.append(f'BLIND: an expression the reading does not know: {str(e)[:200]}')
    if t:
        x, y = t[0], t[1]; show = lambda r: ', '.join(r[1]) or '-'; table = ["'*': the one shared instance (DoubleCheck). SingleCheck keeps the object named in the row, here the small factory, not the worker it makes.", '', '| Made | Scope before | Scope after | Dependencies in order, before | After |', '|---|---|---|---|---|']
        if t[2] != t[0] or t[3] != t[1]: bad.append('debug and release are wired differently')
        for k in sorted(set(x[0]) | set(y[0])):
            p, q = x[0].get(k), y[0].get(k)
            if p is None or q is None: note = 'only ' + ('after' if p is None else 'before')     # a dependency without a field of its own stands in the lists of those who ask for it
            else: note = 'equal' if p[1] == q[1] else 'DIFFERENT: ' + show(q)
            table.append(f'| {k} | {(p or ("absent",))[0] or "none"} | {(q or ("absent",))[0] or "none"} | {show(p or q)} | {note} |')
            if p and q and p[1] != q[1]: bad.append('other dependencies: ' + k)
            if ((p or ('',))[0] == 'DoubleCheck') != ((q or ('',))[0] == 'DoubleCheck'): bad.append('another scope: ' + k)
            if (p is None or q is None) and k not in ('ApplicationContextModule.ProvideContext', 'FlowSyncStateRepository', 'MailModule.ProvideMailTransportFactory') + tuple(w.rsplit('.', 1)[1] for w in WORKERS): bad.append('a binding only ' + ('after' if p is None else 'before') + ': ' + k)
        table += ['', '| Map or injection | Before | After |', '|---|---|---|'] + [f'| {k} | {v} | {dict(y[1]).get(k)} |' for k, v in x[1]]
        if x[1] != y[1]: bad.append('a map or an injection of App differs')
        n = [sum(k.startswith(w) for k, _ in x[1]) for w in ('worker map', 'view-model map', 'App')]
        if len(x[0]) < 15 or n != [3, 1, 4]: bad.append(f'BLIND: {len(x[0])} bindings, maps and injections {n}, expected at least 15 and [3, 1, 4]')
        if len(a) > 5:
            try:
                r = wiring(a[5]); d = [k for k in sorted(set(r[0]) | set(y[0])) if r[0].get(k) != y[0].get(k)]
                table += ['', f'Reference file sha256={hashlib.sha256(open(a[5], "rb").read()).hexdigest()}: bindings that differ from the changed component: {d or "none"}; maps and injections ' + ('equal' if r[1] == y[1] else 'different')]
            except (Odd, OSError) as e: table += ['', f'Reference file not readable: {type(e).__name__}']
        open(a[4], 'w', encoding='utf-8', newline='\n').write('\n'.join(table) + '\n'); print(f'bindings {len(x[0])} -> {len(y[0])}, maps and injections {len(x[1])} -> {len(y[1])}'); print(table[-1] if len(a) > 5 else 'reference: not given')
elif mode == 'r8':
    def usage(p):
        r = {}; cur = None
        for l in lines(p):
            if l and not l[0].isspace(): cur = r.setdefault(l.rstrip(':'), ['whole' if not l.endswith(':') else 'part'])
            elif l.strip(): cur.append(l.strip())
        return r
    x, y = read_map(a[0]), read_map(a[1]); u, v = usage(a[2]), usage(a[3])
    if min(map(len, (x, y, u, v))) < 100: bad.append('BLIND: an input holds fewer than 100 classes')
    def show(p, q): return 'only before' if q is None else 'only now' if p is None else f'-{len(set(p) - set(q))} +{len(set(q) - set(p))}'
    d = {c: show(x.get(c) and x[c][2], y.get(c) and y[c][2]) for c in set(x) | set(y) if (c in x) != (c in y) or x[c][2] != y[c][2]}
    judge(d, a[4], 'mapping')
    p, q = read_map(a[0], False), read_map(a[1], False)
    only = sorted(c for c in set(p) & set(q) if c not in d and p[c][2] != q[c][2]); print("mapping: only R8's running number in a lambda's internal name differs:", len(only), ' '.join(only))
    d = {c: show(u.get(c), v.get(c)) for c in set(u) | set(v) if (c in u) != (c in v) or C(u[c]) != C(v[c])}
    judge(d, a[4], 'usage')
    print('renamed only:', sum(c in y and x[c][0] != y[c][0] for c in x), 'classes have another short name; no difference by original names')
    for w in WORKERS:
        if not (w in y and y[w][0] == w): bad.append('a worker class lost its name: ' + w)
elif mode == 'apk':
    def table(p, mapping):
        back = {v[0]: k for k, v in read_map(mapping).items()} if mapping else {}
        r = {}
        with zipfile.ZipFile(p) as z:
            for i in z.infolist():
                n, body = i.filename, (i.file_size, i.CRC)
                if n.startswith('META-INF/services/') and mapping:
                    s = n[18:]; n = 'META-INF/services/' + back.get(s, s)
                    body = sorted(back.get(t.strip(), t.strip()) for t in z.read(i).decode('utf-8').splitlines() if t.strip())
                if n in r: bad.append('an entry twice: ' + n)
                r[n] = body
        return r
    x, y = (table(a[i], a[i + 2] if len(a) > 2 else None) for i in (0, 1))
    if not x or not y: bad.append('BLIND: an archive is empty')
    for n in sorted(set(x) - set(y)): bad.append('entry gone: ' + n)
    for n in sorted(set(y) - set(x)): bad.append('entry new: ' + n)
    for n in sorted(set(x) & set(y)):
        if x[n] == y[n]: continue
        ok = re.fullmatch(r'classes\d*\.dex|assets/dexopt/.*|META-INF/version-control-info\.textproto', n)
        print('CONTENT', n, x[n], '->', y[n])
        if not ok: bad.append('content differs: ' + n)
    so = sum(n.endswith('.so') for n in y); print(f'entries {len(x)} -> {len(y)}, so={so}')
    if so: bad.append('a .so file')
elif mode == 'dex':
    old, new, tool, tmp, root = a[:5]; maps = a[5:7] if len(a) > 5 else (None, None)
    (x, nx), (y, ny) = classes(old, 'o', tool, tmp, maps[0]), classes(new, 'n', tool, tmp, maps[1])
    if min(len(x), len(y)) < 100: bad.append('BLIND: fewer than 100 classes read')
    d = {}
    for c in set(x) | set(y):
        if c not in y: d[c] = 'only before'
        elif c not in x: d[c] = 'only now'
        else:
            p, q = x[c], y[c]; ch = sorted(k for k in set(p) & set(q) if not same(p[k], q[k], nx, ny)); g, n = sorted(set(p) - set(q)), sorted(set(q) - set(p))
            if ch or g or n: d[c] = f'members changed={len(ch)} gone={len(g)} new={len(n)}: ' + ' ; '.join((ch + g + n)[:4])
    judge(d, root, 'dex')
    print(f'classes read {len(x)} -> {len(y)}, members {sum(map(len, x.values()))} -> {sum(map(len, y.values()))}, instructions and facts {sum(len(v) for m in x.values() for v in m.values())} -> {sum(len(v) for m in y.values() for v in m.values())}')
    if not any(re.fullmatch(COMP, c) for c in d): bad.append('BLIND: the component is not among the classes that differ')
elif mode == 'cov':
    P = 'com/zegoggles/smssync/'
    HOLD = {P + 'contacts/ContactAccessor_Factory': '40', P + 'service/state/FlowSyncStateRepository_Factory': '40', P + 'di/CheckpointModule_Companion_ProvideRestoreInsertInterceptorFactory': '42'}
    GATE = P + 'preferences/CredentialMigrationGate'; VIEW = P + 'activity/MainViewModel'
    OK = {f'{k}.java:{v}': 'form' for k, v in HOLD.items()} | {k + '$InstanceHolder': 'form' for k in HOLD} | {GATE: 'gate'} | {f'{GATE}.java:{n}': 'gate' for n in (157, 164, 165, 172, 173)} \
        | {VIEW: 'activity', VIEW + '$observeBackupWork$1$1': 'activity'} | {f'{VIEW}.kt:{n}': 'activity' for n in (203, 204, 205, 206, 209, 213, 246, 255, 256, 266)}
    text = lines(a[0]); ends = [l for l in text if l.startswith('coverage-not-accepted=')]; seen = C()
    if len(ends) != 1: bad.append("BLIND: not one complete output of cov-diff")
    for l in text:
        m = re.match(r'(FELL|ROSE|NOISE|TOTAL|GONE|NEW|LINE-LOST|LINE-GAINED|LINE-NOISE|LINE-GONE|LINE-UNCOVERED-MOVED|LINES-NOT\S*)\s+(?:NOCOUNTER )?(\S+)(.*)', l)
        if not m: continue
        why = OK.get(m[2]) if m[1] in ('FELL', 'ROSE', 'NOISE', 'LINE-LOST', 'LINE-GAINED', 'LINE-NOISE') else None
        seen[why or 'NOT RULED'] += 1; print(why or 'NOT RULED', l)
        if not why: bad.append('a coverage or class difference outside the rulings: ' + l)
    x, y = ({l.split()[0]: l.split()[1] for l in lines(p) if l.startswith('com.')} for p in a[1:3]); short = 'com.zegoggles.smssync.'
    for n, want in (('activity', tuple(f'{i}/1008' for i in range(188, 199))), ('preferences', ('471/574', '476/574'))):
        print(n, x.get(short + n), '->', y.get(short + n))
        for p in (x, y):
            if p.get(short + n) not in want: bad.append(f'package {n} reads {p.get(short + n)}, none of the ruled values {want[0]} to {want[-1]}')
    for n in ('contacts', 'di', 'service.state'): print(n, x.get(short + n), '->', y.get(short + n))
    print('differences ' + ' '.join(f'[{k}]={v}' for k, v in sorted(seen.items())))
elif mode == 'form':
    names = [m[1].replace('/', '.') for _, t in dexes(a[0], 'd', a[3], a[4]) for m in (re.match(r"  Class descriptor  : 'L(.*);'", l) for l in t) if m]
    m = read_map(a[2]); want = a[5] == 'after'
    for what, pool in (('debug dex', names), ('release mapping', m)):
        hit = sorted(c for c in pool if re.fullmatch(COMP, c) and re.search(r'\$SwitchingProvider(\$|$)', c))
        print(what, f'classes={len(pool)} component={sum(bool(re.fullmatch(COMP, c)) for c in pool)} SwitchingProvider={len(hit)}')
        for c in hit: print('  ' + c)
        if not pool or bool(hit) != want: bad.append(f'{what}: the nested classes are ' + ('there' if hit else 'missing'))
    with zipfile.ZipFile(a[1]) as z: body = b''.join(z.read(n) for n in sorted(z.namelist()) if re.fullmatch(r'classes\d*\.dex', n))
    for w in WORKERS:
        n = [len(re.findall(re.escape(s.encode()) + rb'(?![\w$/.])', body)) for s in (w, w.replace('.', '/'))]
        print('WORKER', w, f'dotted={n[0]} slashed={n[1]} mapping={m[w][0] if w in m else None}')
        if w not in m or m[w][0] != w or not n[0]: bad.append('worker name: ' + w)
else: print(__doc__); sys.exit(2)
for b in bad: print('STOP', b)
print(f'{mode}-exit={code if bad else 0}')
sys.exit(code if bad else 0)
