"""U-071 Amendment A7: three checks beside r8_check.py cov-diff (rulings 140, 141, 142). Reads only.
usage: python -I -X utf8 inv_check.py inventory <old jacoco-classes> <new jacoco-classes> <old class list> <new class list>
                                                <compare.txt with cov-diff's output> <lines of git diff on app/src/main>
       python -I -X utf8 inv_check.py bound <I0-coverage.txt> <I<k>-coverage.txt>
       python -I -X utf8 inv_check.py kwarn <raw log> [<raw log of the previous increment>]
exit 0: accepted; 1: stop"""
import re, sys

def lines(path): return open(path, encoding='utf-8', errors='replace').read().splitlines()
mode, a = sys.argv[1], sys.argv[2:]
bad = []

if mode == 'inventory':
    def report(path):
        r = {}
        for l in lines(path):
            if l.startswith('NOCOUNTER '): r[l[10:]] = None
            elif re.search(r' \d+/\d+$', l): r[l.rpartition(' ')[0]] = l.rpartition(' ')[2]
        return r
    def compiled(path): return {re.sub(r'^\./', '', l)[:-6] for l in lines(path) if l.endswith('.class')}
    old, new, cold, cnew = report(a[0]), report(a[1]), compiled(a[2]), compiled(a[3])
    if not (old and new and cold and cnew): bad.append('an input is empty')
    text = lines(a[4])
    ends = [i for i, l in enumerate(text) if l.startswith('coverage-not-accepted=')]
    starts = [i for i, l in enumerate(text) if l.startswith('coverage vs ')]
    if len(ends) != 1 or len(starts) != 1: bad.append("cov-diff's output is not in the compare file exactly once")
    cov = text[starts[0]:ends[0]] if not bad else []
    fresh, gone = sorted(set(new) - set(old)), sorted(set(old) - set(new))
    for n in gone: bad.append('class gone: ' + n)
    for n in sorted(cold - cnew): bad.append('compiled class gone: ' + n)
    for n in fresh:
        why = [] if new[n] is None else ['has a line counter ' + new[n]]
        if not re.search(r'\$\$inlined\$\w+(\$\d+)+$', n): why.append('not a name of the compiler pattern')
        if n.split('$')[0] not in old: why.append('its outer class is new')
        if n not in cnew - cold: why.append('not among the new compiled Kotlin classes')
        print('NEW-CLASS', 'accepted' if not why else 'REFUSED (' + '; '.join(why) + ')', n)
        bad += ['new class: ' + n] if why else []
    for n in sorted((cnew - cold) - set(fresh)): bad.append('compiled class new, not in the report as new: ' + n)
    if fresh:
        shown = sum(l.startswith('NEW ') for l in cov)
        if shown != len(fresh): bad.append(f'cov-diff shows {shown} NEW, the class lists {len(fresh)}')
        for l in cov:
            if l.startswith(('FELL', 'TOTAL', 'GONE', 'LINE-LOST', 'LINE-GONE', 'LINES-NOT')): bad.append('cov-diff also stops on: ' + l)
        if a[5] != '0': bad.append('app/src/main differs from HEAD')
    print(f'classes {len(old)} -> {len(new)}, compiled Kotlin classes {len(cold)} -> {len(cnew)}, new {len(fresh)}, gone {len(gone)}')
elif mode == 'bound':
    def covered(path):
        m = [re.search(r' (\d+)/(\d+) ', l) for l in lines(path) if l.startswith('com.zegoggles.smssync.activity ')]
        return int(m[0][1]) if len(m) == 1 and m[0] else None
    first, now = covered(a[0]), covered(a[1])
    print(f'activity covered: I0={first} now={now} lowest={None if first is None else first - 10}')
    if first is None or now is None: bad.append('a figure is missing')
    elif now < first - 10: bad.append('more than 10 lines below I0 (ruling 142)')
elif mode == 'kwarn':
    def read(path):
        found, ran, task = [], set(), '?'
        for l in lines(path):
            m = re.match(r'> Task (\S+)(.*)', l)
            if m:
                task = m[1]
                if re.search(r':compile\w*Kotlin$', task) and not re.search(r'UP-TO-DATE|FROM-CACHE|NO-SOURCE|SKIPPED', m[2]): ran.add(task)
            elif re.match(r'[we]: ', l): found.append(l[:3] + task + ' ' + re.sub(r'^file:/+\S*?/(?=(app|k9mail-vendored)/src/)', '', l[3:]))
        return found, ran
    now, ran = read(a[0])
    before = read(a[1])[0] if len(a) > 1 else None
    for t in sorted(ran): print(f'TASK {t} warnings={sum(l.startswith("w: " + t + " ") for l in now)}')
    for l in now: print(l)
    if before is not None:
        for l in sorted(set(now) - set(before)): print('NEW-WARNING', l[3:])
        for l in sorted(set(before) - set(now)): print('GONE-WARNING', l[3:])
        if not before: bad.append('BLIND: the previous log shows no compiler warning')
    print(f'kotlin-warnings={sum(l.startswith("w: ") for l in now)} errors={sum(l.startswith("e: ") for l in now)}')
    want = {':app:compileDebugKotlin', ':app:compileReleaseKotlin', ':app:compileDebugUnitTestKotlin'}
    if want - ran: bad.append('did not compile: ' + ' '.join(sorted(want - ran)))
    if not any(l.startswith('w: ') for l in now): bad.append('BLIND: no compiler warning of any kind in this log (ruling 141)')
else: sys.exit('unknown mode')
for b in bad: print('STOP', b)
print(f'{mode}-exit={1 if bad else 0}')
sys.exit(1 if bad else 0)
