"""U-080: print a test class's case and suite times from its JUnit XML and judge a limit.
usage: python -I -X utf8 case_time.py <results-dir> <fqcn> [limit-seconds]
Exit 0 only if the class has cases, every case passed, and (with a limit) every case time is within it.
Prints no host name."""
import os, sys
import xml.etree.ElementTree as ET
path = os.path.join(sys.argv[1], 'TEST-' + sys.argv[2] + '.xml')
limit = float(sys.argv[3]) if len(sys.argv) > 3 else None
if not os.path.isfile(path):
    print('result=no-xml')
    sys.exit(1)
root = ET.parse(path).getroot()
cases, ok = 0, True
for tc in root.iter('testcase'):
    cases += 1
    seconds = float(tc.get('time').replace(',', ''))
    passed = all(tc.find(tag) is None for tag in ('failure', 'error', 'skipped'))
    over = limit is not None and seconds > limit
    ok = ok and passed and not over
    print(f"case={tc.get('name')} time={seconds} {'pass' if passed else 'NOT-PASSED'}{' OVER-LIMIT' if over else ''}")
print(f"suite={sys.argv[2]} time={root.get('time')} timestamp={root.get('timestamp')} cases={cases}")
ok = ok and cases > 0
print('result=' + ('ok' if ok else 'STOP'))
sys.exit(0 if ok else 1)
