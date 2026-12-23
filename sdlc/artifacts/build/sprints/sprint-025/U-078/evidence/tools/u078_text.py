"""U-078: check, apply and verify the text edits; read the string out of an APK.
usage, from the repository root (python -I -X utf8 u078_text.py ...):
  start | apply | end <start commit> | apk <aapt2> <apk> | ui <dump.xml>
start: the old texts are there (reads the working tree, writes nothing). apply: the same check, then all
26 edits, or none on a mismatch (a write error can leave some files written; end shows it). end: the result against the start commit.
ui: the two texts in a uiautomator dump; prints nothing else of the dump. Exit 0 only with mismatches=0.
Line endings: files are edited as bytes; each keeps LF or CRLF, a byte-order mark and its final newline."""
import glob, hashlib, re, subprocess, sys
import xml.etree.ElementTree as ET

NAME = 'ui_auto_backup_incoming_schedule_desc'
LABEL = 'ui_auto_backup_incoming_schedule_label'
RES = 'app/src/main/res/'
DEF = RES + 'values/strings.xml'
OLD = 'When to backup incoming SMS (after arrival)'
NEW = ('Wait after an SMS arrives before backing up. The backup can start up to about 15 minutes later than this, '
       'or longer, for example if you rarely open the app. Open the app to let a held backup run, or tap Backup '
       'to back up now.')
R_OLD = '''Incoming backup schedule is used for incoming messages. 3 minutes here means
that any incoming SMS will trigger a backup after 3 minutes. It is a full
backup (including any sent messages). You should set the incoming schedule to a
low value if you want to make sure that incoming SMS show up in
Gmail shortly after arrival.
'''
R_NEW = '''Incoming backup schedule is used for incoming messages. 3 minutes here means
that SMS Backup+ waits about 3 minutes after an incoming SMS before it starts a
backup. It is a full backup (including any sent messages). Set the incoming
schedule to a low value if you want new messages backed up soon after they
arrive.

The backup does not always start on time. SMS Backup+ notices new messages at
most about once every 15 minutes, so a backup can start up to about 15 minutes
later than the incoming schedule. With a schedule of 30 minutes or 1 hour, a
further message noticed during the wait starts the wait again. If you rarely
open SMS Backup+, Android can hold the app's background work for longer.
Opening the app lets a held backup run; tap Backup to back up at once. With
"Require Wifi" on, a scheduled backup also waits for a Wi-Fi connection.
'''
HEAD_LINE = '#### <a id="faq-backup-schedule">'
# path: (start blob, end blob), both of the LF form Git stores, first 12 digits
BLOBS = {
    'README.md': ('bb5d76e77b0f', 'e8204ff7c109'),
    'app/src/main/res/values/strings.xml': ('b1f4204bfec0', '47781ae9b442'),
    'app/src/main/res/values-ca/strings.xml': ('af014bb505ef', 'fec394af9dc1'),
    'app/src/main/res/values-cs/strings.xml': ('eb75e408f1e8', '56310731e470'),
    'app/src/main/res/values-da/strings.xml': ('d9904e1b27e8', 'e02ad0bc02de'),
    'app/src/main/res/values-de/strings.xml': ('ca2fede43ce6', '7fdc81dd5972'),
    'app/src/main/res/values-es/strings.xml': ('24c1d9b53a16', '39e14355afa9'),
    'app/src/main/res/values-fr/strings.xml': ('1aa6fc7d49ec', '14a5c890151c'),
    'app/src/main/res/values-gl/strings.xml': ('d84ccd8774c0', 'b09d51d3e640'),
    'app/src/main/res/values-gr/strings.xml': ('f3acf869e71c', '9dd9f2e485c1'),
    'app/src/main/res/values-hu/strings.xml': ('8ae966a1315f', '7c4bb05d2733'),
    'app/src/main/res/values-it/strings.xml': ('62d162974240', '9852db71f8c8'),
    'app/src/main/res/values-ko/strings.xml': ('2cee6e0156df', '05372d986d3a'),
    'app/src/main/res/values-nb-rNO/strings.xml': ('38d9d3a28250', 'f90531aaa153'),
    'app/src/main/res/values-nl/strings.xml': ('d61a67a6c769', 'da307f5617ee'),
    'app/src/main/res/values-pl/strings.xml': ('7942603bde3e', 'ecc2239a3420'),
    'app/src/main/res/values-pt-rPT/strings.xml': ('8191c4f11b4c', '72fc34ba5829'),
    'app/src/main/res/values-ru/strings.xml': ('4361fe4feead', 'ccfc1192efa0'),
    'app/src/main/res/values-sk/strings.xml': ('2d6a046a3c7b', '02ca9b99ed4a'),
    'app/src/main/res/values-sq/strings.xml': ('4eb5546f9a1c', '092533b63a41'),
    'app/src/main/res/values-sr/strings.xml': ('feaf4f47391b', '3041f413281e'),
    'app/src/main/res/values-sv/strings.xml': ('bc6c8552ada5', '49e5bfb1eed0'),
    'app/src/main/res/values-tr/strings.xml': ('79fbaea9df01', '05579ed32d86'),
    'app/src/main/res/values-uk/strings.xml': ('80b33dc5d3c3', '563899d96680'),
    'app/src/main/res/values-zh-rCN/strings.xml': ('7562acb33406', '513290f65cab'),
    'app/src/main/res/values-zh-rTW/strings.xml': ('504b011e0988', '65b6a137b4b4'),
}
LOCALES = [p for p in BLOBS if p.startswith(RES + 'values-')]
bad = []

def check(ok, what):
    if not ok:
        bad.append(what)
        print('MISMATCH', what)

def read(path):
    """(text with LF, line ending). A mixed file is a mismatch."""
    raw = open(path, 'rb').read()
    crlf, lf = raw.count(b'\r\n'), raw.count(b'\n')
    check(crlf in (0, lf), f'{path}: mixed line endings ({crlf} of {lf})')
    return raw.decode('utf-8').replace('\r\n', '\n'), '\r\n' if crlf else '\n'

def blob(text):
    b = text.encode('utf-8')
    return hashlib.sha1(b'blob %d\0' % len(b) + b).hexdigest()[:12]

def strings(text):
    return [(e.get('name'), ET.tostring(e, encoding='unicode').strip()) for e in ET.fromstring(text.encode('utf-8'))]

def edited(path, text):
    """The text after the edit, or None when the old text is not there exactly once."""
    if path == 'README.md':
        at = text.find(HEAD_LINE)
        ok = text.count(R_OLD) == 1 and text.count(HEAD_LINE) == 1 and text[text.index('\n', at):].startswith('\n\n' + R_OLD)
        return text.replace(R_OLD, R_NEW) if ok else None
    line = re.compile(r'^[ \t]*<string name="' + NAME + r'">([^<\n]*)</string>\n', re.M)
    m = line.findall(text)
    if len(m) != 1 or text.count(NAME) != 1:
        return None
    if path == DEF:
        return text.replace('>' + OLD + '</string>', '>' + NEW + '</string>') if m[0] == OLD else None
    return line.sub('', text)

def locales_found():
    out = subprocess.run(['git', 'ls-files', '--', RES], capture_output=True, check=True).stdout.decode()
    return sorted(p for p in out.splitlines() if re.match(re.escape(RES) + r'values-[^/]+/strings\.xml$', p))

def start(write):
    check(locales_found() == sorted(LOCALES), 'the set of values-*/strings.xml files')
    todo = []
    for path, (b0, _) in BLOBS.items():
        text, eol = read(path)
        new = edited(path, text)
        check(new is not None, f'{path}: old text not found exactly once')
        if blob(text) != b0:
            print('NOTE', path, 'start blob', blob(text), 'planned', b0)
        todo.append((path, new, eol))
    print('files', len(BLOBS), 'locales', len(LOCALES))
    if write and not bad:
        for path, new, eol in todo:
            open(path, 'wb').write(new.replace('\n', eol).encode('utf-8'))
        print('edited', len(todo))

def end(commit):
    used = subprocess.run(['git', 'grep', '-hoE', r'@string/[A-Za-z0-9_]+|(android\.)?R\.string\.[A-Za-z0-9_]+', '--',
                           'app/src/main'], capture_output=True, check=True).stdout.decode()
    used = {re.split(r'[/.]', u)[-1] for u in used.splitlines() if not u.startswith('android.')}
    default = {n for f in glob.glob(RES + 'values/*.xml') for n in re.findall(r'<string name="([^"]+)"', read(f)[0])}
    names = {}
    for path, (_, b1) in BLOBS.items():
        text, _ = read(path)
        old = subprocess.run(['git', 'show', f'{commit}:{path}'], capture_output=True, check=True).stdout.decode('utf-8')
        check(edited(path, old) == text, f'{path}: not exactly the planned edit of {commit[:12]}')
        if blob(text) != b1:
            print('NOTE', path, 'end blob', blob(text), 'planned', b1)
        if path == 'README.md':
            continue
        before, after = strings(old), strings(text)
        names[path] = [n for n, _ in after]
        check([s for s in before if s[0] != NAME] == [s for s in after if s[0] != NAME], f'{path}: another string changed')
        check(names[path].count(NAME) == (1 if path == DEF else 0), f'{path}: definitions of the string')
        check(names[path].count(LABEL) == 1, f'{path}: the label')
        if path == DEF:
            value = next(e for e in ET.fromstring(text.encode('utf-8')) if e.get('name') == NAME).text
            check(value == NEW, 'the value of the default string')
            check(not re.search(r'''['"\\%&<\n]|^[@?\s]|\s$|  ''', value), 'the value needs escaping')
    missing = sorted(used - default)
    check(not missing, f'string ids used but not in the default folder: {missing}')
    print('files', len(BLOBS), 'used ids', len(used), 'missing', len(missing))

def apk(aapt2, path):
    p = subprocess.run([aapt2, 'dump', 'resources', path], capture_output=True)
    check(p.returncode == 0, f'aapt2 exit {p.returncode}')
    lines = p.stdout.decode('utf-8', 'replace').replace('\r\n', '\n').split('\n')
    for name in (NAME, LABEL):
        at = [i for i, l in enumerate(lines) if re.match(r'\s+resource 0x[0-9a-f]+ string/' + name + r'\b', l)]
        check(len(at) == 1, f'string/{name}: {len(at)} entries')
        values = []
        for l in lines[at[0] + 1:] if at else []:
            m = re.match(r'\s+\(([^)]*)\) "(.*)"$', l)
            if not m:
                break
            values.append(m.groups())
        print(name, 'configurations', len(values), [c or 'default' for c, _ in values])
        if name == NAME:
            check(values == [('', NEW)], 'the packaged string is the new text, in the default configuration only')
        else:
            check(len(values) == 1 + len(LOCALES), 'the label is packaged in the default and every locale')

def ui(path):
    nodes = list(ET.parse(path).getroot().iter('node'))
    for text in ('Incoming schedule', NEW):
        hits = [n.get('bounds') for n in nodes if n.get('text') == text]
        check(len(hits) == 1, f'{len(hits)} nodes with the text: {text}')
        print('bounds', hits, 'text', text)

mode = sys.argv[1]
{'start': lambda: start(False), 'apply': lambda: start(True), 'end': lambda: end(sys.argv[2]),
 'apk': lambda: apk(sys.argv[2], sys.argv[3]), 'ui': lambda: ui(sys.argv[2])}[mode]()
print(f'RESULT mode={mode} mismatches={len(bad)}')
sys.exit(1 if bad else 0)
