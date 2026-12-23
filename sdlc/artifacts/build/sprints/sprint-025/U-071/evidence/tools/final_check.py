"""U-071 Amendment A9: the checks only I14 needs. Reads only.
usage: python -I -X utf8 final_check.py inventory <evidence folder> <I0-style prefix now, e.g. I14>
       python -I -X utf8 final_check.py mockito <folder with TEST-*.xml> <control folder known to hold the text>
       python -I -X utf8 final_check.py added <verification file before> <verification file after>
exit 0: as expected; 1: stop"""
import glob, os, re, sys
import xml.etree.ElementTree as ET

mode, a = sys.argv[1], sys.argv[2:]
bad = []

if mode == 'inventory':
    def report(prefix):
        r = {}
        for l in open(os.path.join(a[0], prefix + '-jacoco-classes.txt'), encoding='utf-8').read().splitlines():
            if l.startswith('NOCOUNTER '): r[l[10:]] = None
            elif re.search(r' \d+/\d+$', l): r[l.rpartition(' ')[0]] = int(l.rpartition('/')[2])
        if not r: sys.exit('empty: ' + prefix)
        return r
    first, now = report('I0'), report(a[1])
    ruled = {}
    for ruling, old, new, count in ((140, 'I4', 'I5', 5), (154, 'I11', 'I12', 15)):   # where each ruling accepted its classes
        names = set(report(new)) - set(report(old))
        if len(names) != count: bad.append(f'ruling {ruling}: the evidence shows {len(names)} classes, not {count}')
        ruled.update({n: ruling for n in names})
    for n in sorted(set(now) - set(first)):
        if n not in ruled: bad.append('listed now, not at I0, no ruling: ' + n)
        elif now[n] is not None: bad.append(f'ruling {ruled[n]} accepts it without a line counter only: ' + n)
        else: print(f'ACCEPTED ruling-{ruled[n]} {n}')
    for n in sorted(set(first) - set(now)): bad.append('listed at I0, gone now: ' + n)
    for n in sorted(set(ruled) - set(now)): bad.append(f'accepted by ruling {ruled[n]}, not listed any more: ' + n)
    for n in sorted(set(first) & set(now)):
        if first[n] != now[n]: bad.append(f'line total {first[n]} at I0, {now[n]} now: ' + n)
    counted = [sum(v is not None for v in r.values()) for r in (first, now)]
    print(f'classes {len(first)} -> {len(now)}, with a line counter {counted[0]} -> {counted[1]}')
elif mode == 'mockito':
    def holders(folder):
        files = sorted(glob.glob(os.path.join(folder, 'TEST-*.xml')))
        return files, [f for f in files if 'Mockito is currently self-attaching' in open(f, encoding='utf-8', errors='replace').read()]
    files, hits = holders(a[0]); _, control = holders(a[1])
    print(f'xml-files={len(files)} with-the-warning={len(hits)} control={len(control)}')
    for f in hits: print('  ' + os.path.basename(f))
    if not files: bad.append('no TEST-*.xml file read')
    if not control: bad.append('BLIND: the search does not find the text in the control folder')
elif mode == 'added':
    def entries(path):
        r = {}
        for c in ET.parse(path).getroot().iter():
            if c.tag.endswith('}component'):
                for x in c:
                    if x.tag.endswith('}artifact'): r[':'.join(c.get(k) for k in ('group', 'name', 'version')), x.get('name')] = [s.get('value') for s in x]
        return r
    old, new = entries(a[0]), entries(a[1])
    if len(old) < 1000: sys.exit('the file before was not read')
    known = {('com.google.guava:guava-parent:' + v, f'guava-parent-{v}.pom') for v in ('33.6.0-jre', '33.7.2-jre')}
    fresh = set(new) - set(old)
    for e in sorted(known & fresh): print('KNOWN-GAP', *e)
    for e in sorted(known - fresh): bad.append('known gap not closed by this pass: ' + ' '.join(e))
    for e in sorted(fresh - known):
        if e[1].endswith(('.pom', '.module')): print('ATTRIBUTE', *e)
        else: bad.append('a code artifact was added: ' + ' '.join(e))
    for e in sorted(set(old) - set(new)): bad.append('entry gone: ' + ' '.join(e))
    for e in sorted(set(old) & set(new)):
        if old[e] != new[e]: bad.append('checksum changed: ' + ' '.join(e))
    print(f'entries {len(old)} -> {len(new)}, added {len(fresh)}')
else: sys.exit('unknown mode')
for b in bad: print('STOP', b)
print(f'final-{mode}-exit={1 if bad else 0}')
sys.exit(1 if bad else 0)
