"""U-075 device check (AC-12): read one backup run of a given type from a 'logcat -v threadtime' file.
usage: python -I -X utf8 ac12_run.py <logcat.txt> <TYPE> --pids <pid>[,<pid>...] [--after '<MM-DD HH:MM:SS.mmm>']
Only lines of the given process ids are read. The run is the first 'BackupWorker.doWork: starting backup, type=<TYPE>'
line (at or after --after); its result is the first later 'Worker result <R> for Work [ id=<id>, tags={ ... } ]' line
whose tags hold the worker's class name and <TYPE>. Prints one line of key=value fields and exits 0; exits 1 with
'pids=missing' when no process id is given. Fields: start, tid, id, result, moved (WM-Processor 'Moving WorkSpec (<id>)
to the foreground' lines anywhere), watermark ('watermark advanced for SMS' lines of the run's thread between start and
result), backedUp, nothing, unrecoverable and unrecoverable-cancel (an 'unrecoverable error' line whose next line of
the same thread names a CancellationException), and over the whole file: refused-warn (the app's own warning that it
continued without the foreground), defect (a WM-WorkerWrapper error line naming ForegroundServiceStartNotAllowedException)
and svc-refusal ('Unable to start foreground service'). It prints no message text."""
import re
import sys
args = sys.argv[1:]
def opt(name):
    if name in args:
        i = args.index(name)
        value = args[i + 1] if i + 1 < len(args) else ''
        del args[i:i + 2]
        return value
    return None
pids = {p for p in (opt('--pids') or '').split(',') if p.strip().isdigit()}
after = opt('--after') or ''
if not pids or len(args) != 2:
    print('pids=missing' if not pids else 'usage=wrong')
    sys.exit(1)
path, kind = args
line_re = re.compile(r'^(\d\d-\d\d \d\d:\d\d:\d\d\.\d{3})\s+(\d+)\s+(\d+)\s+([VDIWEF])\s+(.*?): (.*)$')
rows = []
for raw in open(path, encoding='utf-8', errors='replace'):
    m = line_re.match(raw.rstrip('\r\n'))
    if m and m.group(2) in pids:
        rows.append(m.groups())
start = next((i for i, r in enumerate(rows) if r[4] == 'SMSBackup+' and r[3] == 'D' and r[0] >= after
              and r[5].startswith(f'BackupWorker.doWork: starting backup, type={kind}, attempt=')), None)
f = {'type': kind, 'start': 'none', 'tid': 'none', 'id': 'none', 'result': 'none', 'moved': 0, 'watermark': 0,
     'backedUp': 'none', 'nothing': 0, 'unrecoverable': 0, 'unrecoverable-cancel': 0}
result_re = re.compile(r'^Worker result (\w+) for Work \[ id=([0-9a-f-]+), tags=\{ (.*) \} \]$')
if start is not None:
    f['start'], f['tid'] = rows[start][0].replace(' ', '_'), rows[start][2]
    end = len(rows)
    for i in range(start + 1, len(rows)):
        m = result_re.match(rows[i][5]) if rows[i][4] == 'WM-WorkerWrapper' else None
        if m and {'com.zegoggles.smssync.service.BackupWorker', kind} <= set(t.strip() for t in m.group(3).split(',')):
            f['result'], f['id'], end = m.group(1), m.group(2), i
            break
    run = [r for r in rows[start:end + 1] if r[2] == f['tid'] and r[4] == 'SMSBackup+']
    for j, r in enumerate(run):
        if r[5].startswith('BackupWorker: watermark advanced for SMS to '):
            f['watermark'] += 1
        if r[5].startswith('BackupWorker: backup complete, backedUp='):
            f['backedUp'] = r[5].split('=', 1)[1].strip()
        if r[5] == 'BackupWorker: nothing to backup':
            f['nothing'] += 1
        if r[5] == 'BackupWorker: unrecoverable error':
            f['unrecoverable'] += 1
            if j + 1 < len(run) and 'CancellationException' in run[j + 1][5]:
                f['unrecoverable-cancel'] += 1
    if f['id'] != 'none':
        f['moved'] = sum(1 for r in rows if r[4] == 'WM-Processor' and r[5] == f"Moving WorkSpec ({f['id']}) to the foreground")
f['refused-warn'] = sum(1 for r in rows if r[4] == 'SMSBackup+' and r[3] == 'W'
                        and 'foreground start not allowed; continuing without the foreground' in r[5])
f['defect'] = sum(1 for r in rows if r[4] == 'WM-WorkerWrapper' and r[3] == 'E'
                  and 'ForegroundServiceStartNotAllowedException' in r[5])
f['svc-refusal'] = sum(1 for r in rows if 'Unable to start foreground service' in r[5])
print(' '.join(f'{k}={v}' for k, v in f.items()))
