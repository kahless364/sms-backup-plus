"""U-075: list the classes of a dex disassembly that name a type.
usage: <dexdump> -d <classes.dex> | python -I -X utf8 dex_refs.py <type descriptor, e.g. Landroid/app/Foo;>
Prints 'CLASS <descriptor> lines=<n>' for each class whose disassembly names the type (instructions and catch
lists), then 'TOTAL classes=<k>'. Exit 0 always; the caller compares the output with the plan."""
import re
import sys
want = sys.argv[1]
head = re.compile(r"\s*Class descriptor\s*:\s*'([^']+)'")
current, counts = None, {}
for line in sys.stdin:
    m = head.match(line)
    if m:
        current = m.group(1)
        continue
    if current is not None and want in line:
        counts[current] = counts.get(current, 0) + 1
for name in sorted(counts):
    print(f'CLASS {name} lines={counts[name]}')
print(f'TOTAL classes={len(counts)}')
