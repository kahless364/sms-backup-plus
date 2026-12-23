"""Per-package LINE coverage against the configured JaCoCo floors, with spare lines (U-071, design D8).
usage: python -I -X utf8 cov_floors.py <app/build.gradle> <jacocoTestReport.xml>
Floors are read from the violationRules block: each "includes = ['<pattern>']" with the next "minimum = <f>".
A package is checked against every rule whose pattern matches its dotted name ('*' matches any characters).
spare = covered - ceil(f * total), computed exactly (fractions); if JaCoCo rounds the ratio to the floor's
decimals, that can only make a pass easier, so 'spare' is the conservative margin. One line per (package,
rule), then 'RULES <n> MIN-SPARE <m>'. Exit 1 if a package is below a floor or no rule was read."""
import math, re, sys
import xml.etree.ElementTree as ET
from fractions import Fraction
text = open(sys.argv[1], encoding='utf-8').read()
block = text[text.index('violationRules'):]
found = re.findall(r"includes = \['([^']+)'\][\s\S]*?minimum = ([0-9.]+)", block)
rules = [(p, Fraction(f), re.compile('^' + re.escape(p).replace(r'\*', '.*') + '$')) for p, f in found]
root = ET.parse(sys.argv[2]).getroot()
bad, low = False, None
for pkg in sorted(root.findall('package'), key=lambda x: x.get('name')):
    name = pkg.get('name').replace('/', '.')
    line = next((c for c in pkg.findall('counter') if c.get('type') == 'LINE'), None)
    cov = int(line.get('covered')) if line is not None else 0
    tot = cov + (int(line.get('missed')) if line is not None else 0)
    for pat, floor, rx in rules:
        if not rx.match(name):
            continue
        spare = cov - math.ceil(floor * tot)
        ok = tot == 0 or Fraction(cov, tot) >= floor
        bad = bad or not ok
        low = spare if low is None else min(low, spare)
        print(f"{name} rule={pat} floor={float(floor):.2f} {cov}/{tot} "
              f"ratio={(cov / tot if tot else 0):.4f} spare={spare} {'OK' if ok else 'BELOW'}")
print(f'RULES {len(rules)} MIN-SPARE {low}')
sys.exit(1 if bad or not rules else 0)
