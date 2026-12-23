"""Resolved coordinates of one configuration from `gradlew :app:dependencies` text output (U-071, AC-17 (e), IC-1).
usage: python -I -X utf8 deps_resolved.py <dependencies.log> <configuration> <coords-out> <tree-out>
Writes the configuration's tree lines to <tree-out>, and to <coords-out> the sorted unique resolved
'group:artifact:version' (for 'a:b:1 -> 2' the 2; for 'a:b:1 -> c:d:3' the c:d:3; 'project :x' as is).
Constraint lines '(c)' and not-resolved lines '(n)' are skipped; '(*)' repeats count once.
Prints 'TOTAL <n> MULTI <k>' where MULTI counts group:artifact pairs resolved at more than one version.
Exit 1 if the configuration is not found or empty."""
import collections, re, sys
log, conf, coords_out, tree_out = sys.argv[1:5]
tree, coords, inside = [], set(), False
pat = re.compile(r'^[| ]*[+\\]--- (.+?)(?: \((c|n|\*)\))?$')
for raw in open(log, encoding='utf-8', errors='replace'):
    line = raw.rstrip('\r\n')
    if not inside:
        inside = line.startswith(conf + ' - ')
        if inside:
            tree.append(line)
        continue
    if line.strip() == '':
        break
    tree.append(line)
    m = pat.match(line)
    if not m or m.group(2) in ('c', 'n'):
        continue
    body = m.group(1)
    if body.startswith('project '):
        coords.add(body.split(' (')[0])
        continue
    left, _, right = body.partition(' -> ')
    g = left.split(':')
    if len(g) < 2:
        continue
    if right and ':' in right:
        r = right.split(' ')[0].split(':')
        coords.add(f'{r[0]}:{r[1]}:{r[2] if len(r) > 2 else "?"}')
    else:
        ver = right.split(' ')[0] if right else (g[2].split(' ')[0] if len(g) > 2 else '?')
        coords.add(f'{g[0]}:{g[1]}:{ver}')
open(tree_out, 'w', encoding='utf-8').write('\n'.join(tree) + '\n')
open(coords_out, 'w', encoding='utf-8').write(''.join(c + '\n' for c in sorted(coords)))
multi = [k for k, n in collections.Counter(c.rsplit(':', 1)[0] for c in coords if not c.startswith('project ')).items() if n > 1]
print(f'TOTAL {len(coords)} MULTI {len(multi)}' + ''.join(f'\nMULTI {k}' for k in sorted(multi)))
sys.exit(0 if coords else 1)
