"""U-077 checks. Run from the repository root: python -I -X utf8 u077_check.py <mode> ...
  text start|fixed              every anchor of the plan and every mention of the receiver, in the working tree
  inject                        on the fixed tree, in memory: each slip of plan table 4.7 is found by the text check
  merged start|fixed <xml>...   merged manifests (AGP output)
  mergedinject <xml>            on a fixed merged manifest, in memory: each slip is found by the merged check
  packaged start|fixed <txt>... aapt2 'dump xmltree' text of the packaged manifests
  apk start|fixed <apk>...      the receiver's class name in the dex files
  floor start|fixed <xml>       JaCoCo report: line ratio of the receiver package against 0.50
  baseline <xml>                entries of the lint baseline that name the receiver
  pkg before|after <txt>        'dumpsys package com.zegoggles.smssync' (device check)
  log <txt> <pid,pid,...> [after 'MM-DD HH:MM:SS.mmm']   'logcat -v threadtime': the lines of these processes, and any crash of the app (device check)
Exit 0 only when everything matches; 1 on a mismatch; 2 on wrong use or an unreadable file.
No file is ever written. Line endings are normalised before comparing."""
import os
import re
import sys
import xml.etree.ElementTree as ET
import zipfile

J, T = 'app/src/main/java/com/zegoggles/smssync/', 'app/src/test/java/com/zegoggles/smssync/'
MAN, APP, PORT = 'app/src/main/AndroidManifest.xml', J + 'App.java', J + 'scheduler/BackupScheduler.java'
CLS, TST = J + 'receiver/SmsBroadcastReceiver.java', T + 'receiver/SmsBroadcastReceiverTest.java'
NAME, ACTION = 'SmsBroadcastReceiver', 'SMS_RECEIVED'
ELEMENT = '''        <receiver android:name=".receiver.SmsBroadcastReceiver"
                  android:enabled="true"
                  android:exported="false"
                  android:permission="android.permission.BROADCAST_SMS">
            <intent-filter>
                <action android:name="android.provider.Telephony.SMS_RECEIVED"/>
            </intent-filter>
        </receiver>

'''
BOOT = '''        <receiver android:name=".receiver.BootReceiver"
                  android:enabled="true"
                  android:exported="false">
            <intent-filter>
                <action android:name="android.intent.action.BOOT_COMPLETED"/>
            </intent-filter>
        </receiver>
'''
DELIVER = '''        <receiver android:name=".compat.SmsReceiver"
                android:exported="true"
                android:permission="android.permission.BROADCAST_SMS">
            <intent-filter>
                <action android:name="android.provider.Telephony.SMS_DELIVER" />
            </intent-filter>
        </receiver>
'''
PERMISSION = '    <uses-permission android:name="android.permission.RECEIVE_SMS"/>\n'
IMPORT = 'import com.zegoggles.smssync.receiver.SmsBroadcastReceiver;\n'
TOGGLE = '        enableOrDisableComponent(enabled, SmsBroadcastReceiver.class);\n'
HEAD, KEPT = '    private void setBroadcastReceiversEnabled(boolean enabled) {\n', '        enableOrDisableComponent(enabled, BootReceiver.class);\n    }\n'
COMMENT = '        // U-017: %sBootReceiver enable/disable logic simplified:\n'
SITES = ' * All call sites (BackupBroadcastReceiver, BootReceiver,%s\n * SmsBackupService, App) are routed through this port.\n'
# (name, file, text, count at start, count after the change)
ANCHORS = [
    ('E1-element', MAN, ELEMENT + BOOT, 1, 0),
    ('K-permission', MAN, PERMISSION, 1, 1),
    ('K-deliver-receiver', MAN, DELIVER, 1, 1),
    ('K-boot-receiver', MAN, '-->\n\n' + BOOT, 0, 1),
    ('N-receivers', MAN, '<receiver ', 6, 5),
    ('N-permissions', MAN, '<uses-permission ', 20, 20),
    ('E2-import', APP, IMPORT, 1, 0),
    ('E3-comment-old', APP, COMMENT % 'SmsBroadcastReceiver / ', 1, 0),
    ('E3-comment-new', APP, COMMENT % '', 0, 1),
    ('E4-toggle', APP, HEAD + TOGGLE + KEPT, 1, 0),
    ('K-boot-toggle', APP, HEAD + KEPT, 0, 1),
    ('N-toggles', APP, 'enableOrDisableComponent(enabled, ', 2, 1),
    ('K-callers', APP, 'setBroadcastReceiversEnabled(preferences.isAutoBackupEnabled());\n', 2, 2),
    ('E5-sites-old', PORT, SITES % ' SmsBroadcastReceiver,', 1, 0),
    ('E5-sites-new', PORT, SITES % '', 0, 1),
]
# lines that mention the receiver or its broadcast, per file, at start (none after the change)
MENTIONS = {MAN: 2, APP: 3, PORT: 1, CLS: 3, TST: 8}
MENTION = re.compile(NAME + '|' + ACTION)


def read(path):
    with open(path, encoding='utf-8', newline='') as f:
        return f.read().replace('\r\n', '\n')


def tree():
    """The files searched for mentions; the lint baseline has its own mode."""
    out = {}
    paths = ['README.md', 'app/build.gradle', 'app/proguard-rules.pro', 'app/lint.xml']
    for folder, _, names in os.walk('app/src'):
        paths += [os.path.join(folder, n).replace('\\', '/') for n in names]
    for p in paths:
        try:
            out[p] = read(p)
        except UnicodeDecodeError:
            pass   # an image
    return out


def text(mode, files, out=print):
    fixed, bad = mode == 'fixed', []

    def row(name, found, want, where):
        out(f"{'ok ' if found == want else 'BAD'} {name} found={found} expected={want} {where}")
        if found != want:
            bad.append(name)
    for name, path, needle, *counts in ANCHORS:
        row(name, files.get(path, '').count(needle), counts[fixed], path)
    row('D1-class', CLS in files, not fixed, CLS)
    row('D2-test', TST in files, not fixed, TST)
    found = {p: n for p, t in files.items() if (n := sum(1 for line in t.split('\n') if MENTION.search(line)))}
    want = {} if fixed else MENTIONS
    for p in sorted(set(found) | set(want)):
        row('MENTION', found.get(p, 0), want.get(p, 0), p)
    out(f'RESULT mode={mode} files={len(files)} mismatches={len(bad)}')
    return set(bad)


def inject():
    files, ok = tree(), True
    if text('fixed', files, lambda s: None):
        print('RESULT inject: the tree is not the fixed one')
        return False

    def edit(path, old, new):
        assert files[path].count(old) == 1, (path, old)
        return {**files, path: files[path].replace(old, new)}
    slips = [
        ('S-1 manifest entry back', edit(MAN, BOOT, ELEMENT + BOOT), {'K-boot-receiver', 'E1-element', 'N-receivers', 'MENTION'}),
        ('S-2 toggle left behind', edit(APP, HEAD, HEAD + TOGGLE), {'E4-toggle', 'K-boot-toggle', 'N-toggles', 'MENTION'}),
        ('S-3 import left behind', edit(APP, 'import com.zegoggles.smssync.scheduler.BackupScheduler;\n',
                                       IMPORT + 'import com.zegoggles.smssync.scheduler.BackupScheduler;\n'), {'E2-import', 'MENTION'}),
        ('S-4 class left behind', {**files, CLS: 'public class SmsBroadcastReceiver {}\n'}, {'D1-class', 'MENTION'}),
        ('S-5 test left behind', {**files, TST: 'public class SmsBroadcastReceiverTest {}\n'}, {'D2-test', 'MENTION'}),
        ('S-6 permission removed', edit(MAN, PERMISSION, ''), {'K-permission', 'N-permissions'}),
        ('S-7 default-SMS receiver removed', edit(MAN, DELIVER, ''), {'K-deliver-receiver', 'N-receivers'}),
        ('S-8 boot toggle removed too', edit(APP, HEAD + KEPT, HEAD + '    }\n'), {'K-boot-toggle', 'N-toggles'}),
        ('S-9 boot receiver removed instead', edit(MAN, BOOT, ''), {'K-boot-receiver', 'N-receivers'}),
        ('S-10 name left in the javadoc', edit(PORT, SITES % '', SITES % ' SmsBroadcastReceiver,'), {'E5-sites-old', 'E5-sites-new', 'MENTION'}),
    ]
    for name, changed, want in slips:
        got = text('fixed', changed, lambda s: None)
        ok &= got == want
        print(f"{'ok ' if got == want else 'BAD'} {name}: found by {', '.join(sorted(got)) or 'nothing'}")
    print(f"RESULT inject slips={len(slips)} {'all found as expected' if ok else 'DOES NOT MATCH'}")
    return ok


A = '{http://schemas.android.com/apk/res/android}'
R = 'com.zegoggles.smssync.'
KEEP = {   # receiver: (action, exported, permission)
    R + 'receiver.BootReceiver': ('android.intent.action.BOOT_COMPLETED', 'false', None),
    R + 'receiver.PackageReplacedReceiver': ('android.intent.action.MY_PACKAGE_REPLACED', 'false', None),
    R + 'receiver.BackupBroadcastReceiver': (R + 'BACKUP', 'true', None),
    R + 'compat.SmsReceiver': ('android.provider.Telephony.SMS_DELIVER', 'true', 'android.permission.BROADCAST_SMS'),
    R + 'compat.MmsReceiver': ('android.provider.Telephony.WAP_PUSH_DELIVER', 'true', 'android.permission.BROADCAST_WAP_PUSH'),
}


def merged(mode, xml, label, out=print):
    n, bad = 0 if mode == 'fixed' else 1, []

    def row(name, found, want):
        out(f"{'ok ' if found == want else 'BAD'} {label} {name} found={found} expected={want}")
        if found != want:
            bad.append(name)
    root = ET.fromstring(xml)
    lines = xml.split('\n')
    row('lines-with-the-class', sum(NAME in x for x in lines), n)
    row('lines-with-SMS_RECEIVED', sum('android.provider.Telephony.' + ACTION in x for x in lines), n)
    row('RECEIVE_SMS', sum(p.get(A + 'name') == 'android.permission.RECEIVE_SMS' for p in root.iter('uses-permission')), 1)
    receivers = {}
    for r in root.iter('receiver'):
        receivers.setdefault(r.get(A + 'name'), []).append(r)
    own = [k for k in receivers if k.startswith(R)]
    row('receivers-of-the-app', len(own), len(KEEP) + n)
    for k, want in KEEP.items():
        got = [(','.join(a.get(A + 'name') for a in r.iter('action')), r.get(A + 'exported'), r.get(A + 'permission')) for r in receivers.get(k, [])]
        row(k[len(R):], got, [want])
    out(f'RESULT mode={mode} {label} mismatches={len(bad)}')
    return set(bad)


def mergedinject(path):
    xml, ok = read(path), True
    if merged('fixed', xml, 'x', lambda s: None):
        print('RESULT mergedinject: not a fixed manifest')
        return False
    entry = f'<receiver android:name="{R}receiver.{NAME}"><intent-filter><action android:name="android.provider.Telephony.{ACTION}"/></intent-filter></receiver>'
    slips = [
        ('S-1 manifest entry back', xml.replace('</application>', entry + '\n</application>'), {'lines-with-the-class', 'lines-with-SMS_RECEIVED', 'receivers-of-the-app'}),
        ('S-6 permission removed', re.sub(r'<uses-permission android:name="android\.permission\.RECEIVE_SMS" ?/>', '', xml), {'RECEIVE_SMS'}),
        ('S-7 default-SMS action changed', xml.replace('Telephony.SMS_DELIVER"', 'Telephony.SMS_OTHER"'), {'compat.SmsReceiver'}),
        ('S-9 boot receiver renamed', xml.replace(R + 'receiver.BootReceiver"', R + 'receiver.OtherReceiver"'), {'receiver.BootReceiver'}),
    ]
    for name, changed, want in slips:
        got = merged('fixed', changed, 'x', lambda s: None)
        ok &= got == want
        print(f"{'ok ' if got == want else 'BAD'} {name}: found by {', '.join(sorted(got)) or 'nothing'}")
    print(f"RESULT mergedinject slips={len(slips)} {'all found as expected' if ok else 'DOES NOT MATCH'}")
    return ok


def packaged(mode, path):
    n, ok, lines = 0 if mode == 'fixed' else 1, True, read(path).split('\n')
    names = [m.group(1) for x in lines if (m := re.search(r':name\(0x01010003\)="([^"]+)"', x))]
    checks = [(NAME, sum(NAME in x for x in lines), n), (ACTION, names.count('android.provider.Telephony.' + ACTION), n),
              ('RECEIVE_SMS', names.count('android.permission.RECEIVE_SMS'), 1),
              ('SMS_DELIVER', names.count('android.provider.Telephony.SMS_DELIVER'), 1)] + [(k[len(R):], names.count(k), 1) for k in KEEP]
    for name, found, want in checks:
        ok &= found == want
        print(f"{'ok ' if found == want else 'BAD'} {os.path.basename(path)} {name} found={found} expected={want}")
    return ok


def apk(mode, path):
    z = zipfile.ZipFile(path)
    dex = [z.read(i) for i in z.namelist() if re.fullmatch(r'classes\d*\.dex', i)]
    has = lambda c: any(f'L{R.replace(".", "/")}{c};'.encode() in d for d in dex)
    gone, boot = has('receiver/' + NAME), has('receiver/BootReceiver')
    ok = gone == (mode == 'start') and boot
    print(f"{'ok ' if ok else 'BAD'} {os.path.basename(path)} dex={len(dex)} {NAME}={gone} expected={mode == 'start'} BootReceiver={boot} expected=True")
    return ok


def floor(mode, path):
    p = next((p for p in ET.parse(path).getroot().iter('package') if p.get('name') == 'com/zegoggles/smssync/receiver'), None)

    def line(el):
        c = next((c for c in el.findall('counter') if c.get('type') == 'LINE'), None)
        return (int(c.get('covered')), int(c.get('covered')) + int(c.get('missed'))) if c is not None else (0, 0)
    rows = {c.get('name').rsplit('/', 1)[1]: line(c) for c in p.findall('class')}
    for name, (cov, tot) in sorted(rows.items()):
        print(f'CLASS {name} {cov}/{tot}')
    (cov, tot), (c1, t1) = line(p), rows.get(NAME, (0, 0))
    print(f'PACKAGE receiver {cov}/{tot} = {cov / tot:.4f}')
    if mode == 'start':
        print(f'EXPECTED after the deletion ({cov} - {c1}) / ({tot} - {t1}) = {cov - c1}/{tot - t1} = {(cov - c1) / (tot - t1):.4f}')
    cov, tot = cov - c1, tot - t1
    ok = 2 * cov >= tot and (NAME in rows) == (mode == 'start')
    print(f"RESULT mode={mode} floor=0.50 {'met' if 2 * cov >= tot else 'NOT MET'} spare-lines={cov - (tot + 1) // 2} class-present={NAME in rows}")
    return ok


def baseline(path):
    root = ET.parse(path).getroot()
    hits = [i for i in root.iter('issue') if NAME in ' '.join(list(i.attrib.values()) + [l.get('file') or '' for l in i.iter('location')])]
    for i in hits:
        print(f"ENTRY {i.get('id')} {[l.get('file') for l in i.iter('location')]}")
    print(f'RESULT entries={sum(1 for _ in root.iter("issue"))} naming-the-receiver={len(hits)}')
    return not hits


def pkg(mode, path):
    lines, section, listing, resolver, state = read(path).split('\n'), '', None, {}, {'enabled': set(), 'disabled': set()}
    grants, known = [], False
    for x in lines:
        if x and not x[0].isspace():
            section = x
        known |= 'Package [com.zegoggles.smssync]' in x
        indent = len(x) - len(x.lstrip())
        if m := re.fullmatch(r'\s+(enabled|disabled)Components:\s*', x):
            listing = (m.group(1), indent)
            continue
        if listing and x.strip() and indent > listing[1]:
            state[listing[0]].add(x.strip())
            continue
        listing = None
        if section.startswith('Receiver Resolver Table'):
            for c in ('receiver.' + NAME, 'receiver.BootReceiver', 'compat.SmsReceiver'):
                if f'com.zegoggles.smssync/.{c} ' in x + ' ' or f'com.zegoggles.smssync/{R}{c} ' in x + ' ':
                    resolver[c] = resolver.get(c, 0) + 1
        if m := re.search(r'android\.permission\.RECEIVE_SMS: granted=(\w+)', x):
            grants.append(m.group(1))
    print(f"package-found={known} resolver={resolver}")
    print(f"persisted-state {NAME}: enabled-list={R + 'receiver.' + NAME in state['enabled']} disabled-list={R + 'receiver.' + NAME in state['disabled']}")
    print(f"persisted-state BootReceiver: enabled-list={R + 'receiver.BootReceiver' in state['enabled']} disabled-list={R + 'receiver.BootReceiver' in state['disabled']}")
    print(f'RECEIVE_SMS granted={grants}')
    ok = known and resolver.get('receiver.BootReceiver', 0) > 0 and (resolver.get('receiver.' + NAME, 0) > 0) == (mode == 'before')
    print(f"RESULT mode={mode} {'as expected' if ok else 'DOES NOT MATCH'}")
    return ok


def log(path, pids, after=''):
    pids, form = {p for p in pids.split(',') if p.isdigit()}, re.compile(r'^(\d\d-\d\d \d\d:\d\d:\d\d\.\d{3})\s+(\d+)\s+\d+\s+[VDIWEF]\s+(.*?)\s*: (.*)$')
    hits = [m for x in read(path).split('\n') if (m := form.match(x)) and m.group(1) >= after]
    rows = [(m.group(3), m.group(4)) for m in hits if m.group(2) in pids]
    app = [t for tag, t in rows if tag == 'SMSBackup+']
    every = [t for _, t in rows]
    bad = {
        # by the process name Android writes under FATAL EXCEPTION, whatever ids were passed
        'crash-by-name': sum(re.match(r'Process: com\.zegoggles\.smssync, PID: \d+', m.group(4)) is not None for m in hits),
        'fatal': sum('FATAL EXCEPTION' in t for t in every),
        'unable-to-instantiate': sum('Unable to instantiate receiver' in t for t in every),
        'class-not-found': sum(NAME in t and ('ClassNotFoundException' in t or 'ComponentInfo' in t) for t in every),
        'component-does-not-exist': sum('Component class' in t and 'does not exist' in t for t in every),
        'toggle-of-the-receiver': sum(t.startswith('enableOrDisableComponent(') and NAME in t for t in app),
    }
    seen = {
        'toggle-boot': sum(re.fullmatch(r'enableOrDisableComponent\((true|false), BootReceiver\)', t) is not None for t in app),
        'bootup': app.count('bootup'),
        'trigger': sum(t.startswith('BackupTriggerWorker.doWork: content-URI trigger fired') for t in app),
        'enqueued-incoming': sum(t.startswith('WorkManagerScheduler.scheduleIncoming: enqueued INCOMING') for t in app),
    }
    print(f'app-lines={len(app)} ' + ' '.join(f'{k}={v}' for k, v in {**bad, **seen}.items()))
    ok = bool(app) and not any(bad.values())
    print(f"RESULT {'clean' if ok else 'NOT CLEAN' if app else 'no line of the app: the log or the process ids are wrong'}")
    return ok


def main(a):
    state = {'start', 'fixed'}
    if len(a) == 2 and a[0] == 'text' and a[1] in state:
        return not text(a[1], tree())
    if a == ['inject']:
        return inject()
    if len(a) == 2 and a[0] == 'mergedinject':
        return mergedinject(a[1])
    if len(a) == 2 and a[0] == 'baseline':
        return baseline(a[1])
    if len(a) == 3 and a[0] == 'floor' and a[1] in state:
        return floor(a[1], a[2])
    if len(a) == 3 and a[0] == 'pkg' and a[1] in ('before', 'after'):
        return pkg(a[1], a[2])
    if len(a) in (3, 4) and a[0] == 'log':
        return log(*a[1:])
    if len(a) >= 3 and a[0] in ('merged', 'packaged', 'apk') and a[1] in state:
        run = {'merged': lambda p: not merged(a[1], read(p), os.path.basename(p)), 'packaged': lambda p: packaged(a[1], p), 'apk': lambda p: apk(a[1], p)}[a[0]]
        return all([run(p) for p in a[2:]])
    print(__doc__)
    return None


if __name__ == '__main__':
    try:
        result = main(sys.argv[1:])
    except (OSError, ET.ParseError, zipfile.BadZipFile, AttributeError, ZeroDivisionError) as e:
        print(f'UNREADABLE {type(e).__name__}')
        result = None
    sys.exit(2 if result is None else 0 if result else 1)
