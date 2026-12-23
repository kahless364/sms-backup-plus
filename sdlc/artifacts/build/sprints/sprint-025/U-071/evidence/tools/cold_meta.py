"""U-071 Amendment A6: which metadata files would a cold cache read that verification-metadata.xml does not list? Offline.
usage: python -I -X utf8 cold_meta.py <verification-metadata.xml> <Gradle files-2.1 folder> [<older verification-metadata.xml>]
For every listed component whose .pom is in the local cache: its own .pom (or its .module, if the POM says it was published
with Gradle metadata), its parent POM and the BOMs it imports (and theirs) must be listed. Reads named files only, writes nothing.
Prints 'MISSING <file> of <g:n:v> (named by <g:n:v>)' and a summary with what could not be read. It reports; it proves no
completeness: a POM that is not in the cache cannot be read. With an older file, the components added since then whose POM
could not be read are printed as UNREAD-NEW. Exit 0, or 2 when the inputs cannot be read."""
import os, re, sys
import xml.etree.ElementTree as ET
NS = '{https://schema.gradle.org/dependency-verification}'
MARK = 'published-with-gradle-metadata'
def load(path):
    d = {}
    for c in ET.parse(path).getroot().iter(NS + 'component'):
        d.setdefault((c.get('group'), c.get('name'), c.get('version')), set()).update(a.get('name') for a in c.findall(NS + 'artifact'))
    return d
listed = load(sys.argv[1])
cache = sys.argv[2]
if not listed or not os.path.isdir(cache):
    print('unusable input'); sys.exit(2)
poms = {}
def pom(gav):
    if gav not in poms:
        base, found = os.path.join(cache, *gav), None
        name = f'{gav[1]}-{gav[2]}.pom'
        for h in (os.listdir(base) if os.path.isdir(base) else []):
            p = os.path.join(base, h, name)
            if os.path.isfile(p):
                text = open(p, encoding='utf-8', errors='replace').read()
                try: found = (text, ET.fromstring(re.sub(r'\sxmlns(:\w+)?="[^"]*"', '', re.sub(r'\s\w+:schemaLocation="[^"]*"', '', text)).encode('utf-8')))
                except ET.ParseError: found = None
        poms[gav] = found
    return poms[gav]
val = lambda e, tag: (e.findtext(tag) or '').strip()
def parent(root):
    e = root.find('parent')
    return None if e is None else (val(e, 'groupId'), val(e, 'artifactId'), val(e, 'version'))
def props(gav, depth=0):
    got = pom(gav)
    if not got or depth > 12: return {}
    up = parent(got[1])
    p = props(up, depth + 1) if up else {}
    for e in got[1].findall('properties/*'): p[e.tag] = (e.text or '').strip()
    for k, v in zip(('groupId', 'artifactId', 'version'), gav): p['project.' + k] = p['pom.' + k] = v
    return p
def fill(s, p):
    for _ in range(8):
        n = re.sub(r'\$\{([^}]+)\}', lambda m: p.get(m[1], m[0]), s)
        if n == s: break
        s = n
    return s
missing, unread, seen, todo = {}, set(), set(), [(g, g) for g in sorted(listed)]
while todo:
    gav, by = todo.pop()
    if gav in seen: continue
    seen.add(gav)
    got = pom(gav)
    if not got: unread.add(gav); continue
    have = listed.get(gav, set())
    own = f'{gav[1]}-{gav[2]}' + ('.module' if MARK in got[0] else '.pom')
    if own not in have: missing.setdefault((gav, own), by)
    p = props(gav); needs = [parent(got[1])] if parent(got[1]) else []
    for d in got[1].findall('dependencyManagement/dependencies/dependency'):
        if val(d, 'scope') == 'import': needs.append(tuple(fill(val(d, t), p) for t in ('groupId', 'artifactId', 'version')))
    for n in needs:
        if '${' in ''.join(n) or not all(n): unread.add(n); continue
        if f'{n[1]}-{n[2]}.pom' not in listed.get(n, set()): missing.setdefault((n, f'{n[1]}-{n[2]}.pom'), gav)
        todo.append((n, gav))
for (gav, name), by in sorted(missing.items()): print(f"MISSING {name} of {':'.join(gav)} (named by {':'.join(by)})")
if len(sys.argv) > 3:
    new = set(listed) - set(load(sys.argv[3]))
    for gav in sorted(new & unread): print('UNREAD-NEW', ':'.join(gav))
    print(f'new-components={len(new)} unread-new={len(new & unread)}')
print(f'components={len(listed)} poms-read={len(seen) - len(unread & seen)} poms-not-in-cache={len(unread)} missing={len(missing)}')
