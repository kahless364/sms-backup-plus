"""U-075 device step (i): seconds from device time A to device time B ('MM-DD HH:MM:SS.mmm', logcat's form).
usage: python -I -X utf8 dt_secs.py '<A>' '<B>'
Prints 'seconds=<B-A with 3 decimals>' and exits 0; prints 'time=unreadable' and exits 1 if either value has another
form. Both times are taken in the same year; a step that crosses New Year is read by hand."""
import re
import sys
from datetime import datetime
form = re.compile(r'^\d{2}-\d{2} \d{2}:\d{2}:\d{2}\.\d{3}$')
if len(sys.argv) != 3 or not all(form.match(v.strip()) for v in sys.argv[1:3]):
    print('time=unreadable')
    sys.exit(1)
a, b = (datetime.strptime('2000-' + v.strip(), '%Y-%m-%d %H:%M:%S.%f') for v in sys.argv[1:3])
print(f'seconds={(b - a).total_seconds():.3f}')
