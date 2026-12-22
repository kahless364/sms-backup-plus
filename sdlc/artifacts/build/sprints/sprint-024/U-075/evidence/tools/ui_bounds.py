"""U-075 device step (iii): the centre of the app's backup button, from a uiautomator dump.
usage: python -I -X utf8 ui_bounds.py <dump.xml>
Prints 'X Y enabled=<true|false> label-is-backup=<True|False>' for the one node whose resource-id is
com.zegoggles.smssync:id/sync_button, and exit 0 (the label is compared without regard to case). Otherwise one line
'xml=unreadable', 'nodes=<n>' or 'bounds=unreadable' and exit 1. It never prints text from the dump, which can
contain the account's address."""
import re
import sys
import xml.etree.ElementTree as ET
try:
    root = ET.parse(sys.argv[1]).getroot()
except (ET.ParseError, OSError):
    print('xml=unreadable')
    sys.exit(1)
nodes = [n for n in root.iter('node') if n.get('resource-id') == 'com.zegoggles.smssync:id/sync_button']
if len(nodes) != 1:
    print(f'nodes={len(nodes)}')
    sys.exit(1)
m = re.fullmatch(r'\[(\d+),(\d+)\]\[(\d+),(\d+)\]', nodes[0].get('bounds', ''))
if not m:
    print('bounds=unreadable')
    sys.exit(1)
x1, y1, x2, y2 = map(int, m.groups())
print(f"{(x1 + x2) // 2} {(y1 + y2) // 2} enabled={nodes[0].get('enabled')} "
      f"label-is-backup={(nodes[0].get('text') or '').strip().lower() == 'backup'}")
