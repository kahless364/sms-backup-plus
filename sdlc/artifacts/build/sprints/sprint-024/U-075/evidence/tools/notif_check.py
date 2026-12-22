"""U-075 device steps (iii) and (i): the app's records in a 'dumpsys notification --noredact' dump.
usage: python -I -X utf8 notif_check.py <dump.txt>
A record starts at a line containing 'NotificationRecord(' and ends before the next such line; it is the app's when
that line contains 'pkg=com.zegoggles.smssync '. Prints one line and exits 0:
'dump=ok records=<n> id1=<n> id1-channel=<True|False> id1-title-backing-up=<True|False>'
(id1: the app's records with id=1; id1-channel: one of them names channel=sms_backup_plus; id1-title-backing-up: one
of them carries 'android.title=String (Backing up)'). Prints 'dump=unreadable' and exits 1 when the file is empty or
has neither 'Notification Manager state' nor 'NotificationRecord(' in it. Prints no other text from the dump."""
import re
import sys
try:
    text = open(sys.argv[1], encoding='utf-8', errors='replace').read()
except OSError:
    text = ''
if not text.strip() or ('Notification Manager state' not in text and 'NotificationRecord(' not in text):
    print('dump=unreadable')
    sys.exit(1)
blocks, current = [], None
for line in text.splitlines():
    if 'NotificationRecord(' in line:
        current = [line]
        blocks.append(current)
    elif current is not None:
        current.append(line)
app = [b for b in blocks if 'pkg=com.zegoggles.smssync ' in b[0]]
id1 = [b for b in app if re.search(r'\bid=1\b', b[0])]
channel = any('channel=sms_backup_plus' in '\n'.join(b) for b in id1)
title = any('android.title=String (Backing up)' in '\n'.join(b) for b in id1)
print(f'dump=ok records={len(app)} id1={len(id1)} id1-channel={channel} id1-title-backing-up={title}')
