"""Per-class LINE counters of a JaCoCo XML report (U-071; class-level companion of U-060's inventory).
usage: python -I -X utf8 jacoco_class_lines.py <jacocoTestReport.xml>
Prints '<package/Class> covered/total' for every class with a LINE counter, then 'NOCOUNTER <package/Class>'
for classes without one (interfaces, generated classes JaCoCo filters), each group sorted.
Exit 1 if the report lists no class."""
import sys
import xml.etree.ElementTree as ET
root = ET.parse(sys.argv[1]).getroot()
rows, none = [], []
for pkg in root.iter('package'):
    for cls in pkg.findall('class'):
        c = next((x for x in cls.findall('counter') if x.get('type') == 'LINE'), None)
        if c is None:
            none.append(f"NOCOUNTER {cls.get('name')}")
        else:
            cov, mis = int(c.get('covered')), int(c.get('missed'))
            rows.append(f"{cls.get('name')} {cov}/{cov + mis}")
for r in sorted(rows) + sorted(none):
    print(r)
sys.exit(0 if rows or none else 1)
