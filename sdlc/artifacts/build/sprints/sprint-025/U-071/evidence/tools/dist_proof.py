"""U-071 Amendment A4: does this wrapper jar verify distributionSha256Sum before it unpacks, and what did it install?
usage: python -I -X utf8 dist_proof.py <java> <wrapper.jar> <jar sha256> <gradle-wrapper.properties> <pinned sha256>
         <attempt log> <distribution folder> <run start UTC> <run end UTC> <new work folder outside any repository>
Part 1 runs the jar offline: a small local archive (file: URL), a Gradle user home inside the work folder and the given
properties file with only distributionUrl and distributionSha256Sum replaced; once each with the right sum, a wrong sum
and no sum. No Gradle is started: the archive holds an empty launcher jar. Part 2 reads the recorded run and the
installed distribution (nothing there is changed). Prints OK/FAIL lines without paths; exit 1 on any FAIL."""
import hashlib, os, re, subprocess, sys, zipfile
from datetime import datetime, timezone
java, jar, jar_sha, props, pin, log, dist, t0, t1, work = sys.argv[1:11]
work = os.path.abspath(work)
d = work
while True:
    if os.path.exists(os.path.join(d, '.git')):
        sys.exit('STOP: the work folder is inside a repository')
    if os.path.dirname(d) == d:
        break
    d = os.path.dirname(d)
if os.path.exists(work):
    sys.exit('STOP: the work folder exists; give a new one')
bad = 0
def check(name, ok, note=''):
    global bad
    bad += not ok
    print(('OK   ' if ok else 'FAIL ') + name + (f' [{note}]' if note else ''))
sha = lambda b: hashlib.sha256(b).hexdigest()
jar_bytes = open(jar, 'rb').read()
check('the jar is the expected one', sha(jar_bytes) == jar_sha, sha(jar_bytes)[:12])
text = open(props, encoding='latin-1').read().replace('\r\n', '\n')
def value(key):
    found = re.findall(rf'(?m)^{key}=(.*)$', text)
    return found[0] if len(found) == 1 else None
check('the properties file pins the published sum', value('distributionSha256Sum') == pin)
check('the properties file names the 9.9.2 archive', (value('distributionUrl') or '').endswith('/gradle-9.9.2-bin.zip'))
os.makedirs(work)
archive = os.path.join(work, 'fake-0.0-bin.zip')
with zipfile.ZipFile(archive, 'w') as z:
    launcher = os.path.join(work, 'empty.jar')
    zipfile.ZipFile(launcher, 'w').close()
    for folder in ('fake-0.0/', 'fake-0.0/lib/', 'fake-0.0/bin/'):   # the wrapper creates folders from their own entries
        z.writestr(folder, '')
    z.write(launcher, 'fake-0.0/lib/gradle-launcher-0.0.jar')
    z.writestr('fake-0.0/bin/gradle', '')
good = sha(open(archive, 'rb').read())
url = 'file:///' + archive.replace('\\', '/').lstrip('/').replace(' ', '%20')
def case(name, total):
    root = os.path.join(work, name)
    os.makedirs(os.path.join(root, 'gradle', 'wrapper'))
    lines = [l for l in text.split('\n') if not l.startswith(('distributionUrl=', 'distributionSha256Sum='))]
    lines = [l for l in lines if l] + ['distributionUrl=' + url.replace(':', '\\:')] + ([f'distributionSha256Sum={total}'] if total else [])
    open(os.path.join(root, 'gradle', 'wrapper', 'gradle-wrapper.properties'), 'w', encoding='latin-1', newline='\n').write('\n'.join(lines) + '\n')
    copy = os.path.join(root, 'gradle', 'wrapper', 'gradle-wrapper.jar')
    open(copy, 'wb').write(jar_bytes)
    home = os.path.join(root, 'home')
    env = {k: v for k, v in os.environ.items() if k.upper() not in ('GRADLE_USER_HOME', 'GRADLE_OPTS', 'JAVA_OPTS')}
    run = subprocess.run([java, '-jar', copy, '-g', home, '--version'], cwd=root, env=env, capture_output=True, text=True, timeout=120)
    names = [os.path.join(p, n) for p, ds, fs in os.walk(home) for n in ds + fs]
    has = lambda end: any(n.replace('\\', '/').endswith(end) for n in names)
    refused = 'Verification of Gradle distribution failed' in run.stdout + run.stderr
    return refused, run.returncode, has('/fake-0.0'), has('.zip.ok'), has('.zip')
state = lambda r: f'refused={r[0]} exit={r[1]} unpacked={r[2]} marker={r[3]} archive-kept={r[4]}'
right, wrong, none = case('right', good), case('wrong', '0' * 64), case('none', None)
check('right sum: accepted, unpacked, marker written, archive deleted', not right[0] and right[2:] == (True, True, False), state(right))
check('wrong sum: refused, run fails, nothing unpacked, no marker', wrong[0] and wrong[1] != 0 and wrong[2:4] == (False, False), state(wrong))
print('NOTE no sum: ' + state(none) + ' (a marker alone does not prove a check)')
seen = open(log, encoding='utf-8', errors='replace').read()
check('the recorded run downloaded the archive and ended with exit=0',
      re.search(r'(?m)^Downloading https://(services|downloads)\.gradle\.org/distributions/gradle-9\.9\.2-bin\.zip\s*$', seen) is not None
      and seen.strip().endswith('exit=0') and 'Verification of Gradle distribution failed' not in seen)
marks = [os.path.join(dist, h, 'gradle-9.9.2-bin.zip.ok') for h in os.listdir(dist)]
marks = [m for m in marks if os.path.isfile(m)]
check('exactly one installed 9.9.2 with a marker, its folder present', len(marks) == 1 and os.path.isdir(os.path.join(os.path.dirname(marks[0]), 'gradle-9.9.2')))
if marks:
    utc = datetime.fromtimestamp(os.path.getmtime(marks[0]), timezone.utc)
    parse = lambda s: datetime.strptime(s, '%Y-%m-%dT%H:%M:%SZ').replace(tzinfo=timezone.utc)
    check('the marker was written during the recorded run', parse(t0) <= utc <= parse(t1), utc.strftime('%Y-%m-%dT%H:%M:%SZ'))
    print('NOTE archive kept beside the marker: ' + str(os.path.exists(marks[0][:-3])))
print('ALL OK' if not bad else f'FAILED {bad}')
sys.exit(1 if bad else 0)
