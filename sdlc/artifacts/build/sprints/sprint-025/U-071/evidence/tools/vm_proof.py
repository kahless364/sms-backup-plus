"""Additions-only proof for gradle/verification-metadata.xml. Lines marked U-060 are the U-060 plan Step 6.3
script, unchanged; U-071 adds the list of added components and their groups (design D5 step 5).
usage: python -I -X utf8 vm_proof.py <old.xml> <new.xml> <added-components-out>
Exit 0 only if the configuration block is unchanged, 0 entries are removed or altered and more than 0 added."""
import collections, sys, xml.etree.ElementTree as ET
NS = '{https://schema.gradle.org/dependency-verification}'                                   # U-060
def load(p):                                                                                  # U-060
    r = ET.parse(p).getroot(); s = set()                                                      # U-060
    for c in r.iter(NS + 'component'):                                                        # U-060
        for a in c.findall(NS + 'artifact'):                                                  # U-060
            for h in a: s.add((c.get('group'), c.get('name'), c.get('version'), a.get('name'), h.tag[len(NS):], h.get('value')))  # U-060
    return s, ET.tostring(r.find(NS + 'configuration'))                                       # U-060
old, oc = load(sys.argv[1]); new, nc = load(sys.argv[2])                                      # U-060
print('configuration block unchanged:', oc == nc)                                             # U-060
print('removed-or-altered entries:', len(old - new)); [print('  -', e) for e in sorted(old - new)]  # U-060
print('added entries:', len(new - old))                                                       # U-060
comps = sorted({e[:3] for e in new - old})
open(sys.argv[3], 'w', encoding='utf-8').write(''.join(f'{g}:{n}:{v}\n' for g, n, v in comps))
print('added components:', len(comps))
for g, k in sorted(collections.Counter(c[0] for c in comps).items()):
    print(f'  group {g}: {k}')
sys.exit(0 if (oc == nc and not (old - new) and (new - old)) else 1)
