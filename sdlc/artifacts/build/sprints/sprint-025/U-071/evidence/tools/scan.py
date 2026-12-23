"""Fail-closed hygiene scan of evidence files before a commit (the detection rules of U-063's sanitize.py, IC-8),
one process for many files. usage (from the repository root): python -I -X utf8 scan.py <file> [<file> ...]
Flags the repository root, the home directory, the user name, the host name, a profile path, the
application-data folder name and e-mail-like tokens. Prints 'OK <file>' or 'HIT <file>:<line numbers>'
(never the text). Exit 1 on any hit. The folder-name pattern is assembled from parts so this file passes."""
import os, re, socket, sys
def forms(path):
    if not path:
        return []
    fwd = path.replace('\\', '/')
    out = {path, fwd, fwd.replace('/', '\\')}
    m = re.match(r'^([A-Za-z]):/(.*)$', fwd)
    if m:
        out.add('/' + m.group(1).lower() + '/' + m.group(2))
    return list(out)
tokens = forms(os.getcwd()) + forms(os.path.expanduser('~'))
tokens += [os.environ.get('USERNAME') or os.environ.get('USER') or '', socket.gethostname(), os.environ.get('COMPUTERNAME') or '']
tokens = [t.lower() for t in tokens if len(t) >= 3]
bad = re.compile('Users[/\\\\]|' + 'App' + 'Data' + r'|[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+\.[A-Za-z]{2,}', re.I)
rc = 0
for path in sys.argv[1:]:
    hits = [n for n, line in enumerate(open(path, encoding='utf-8', errors='replace'), 1)
            if bad.search(line) or any(t in line.lower() for t in tokens)]
    if hits:
        rc = 1
        print('HIT ' + path + ':' + ','.join(map(str, hits[:20])))
    else:
        print('OK ' + path)
sys.exit(rc)
