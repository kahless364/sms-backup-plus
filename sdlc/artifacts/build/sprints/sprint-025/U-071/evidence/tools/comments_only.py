import re, subprocess, sys
def strip(t, java):
    parts = [r'"""(?:\\.|[^\\])*?"""', r'"(?:\\.|[^"\\\n])*"', r"'(?:\\.|[^'\\\n])*'"] if java else [r'"(?:\\.|[^"\\\n])*"', r"'(?:\\.|[^'\\\n])*'"]
    comment = r'//[^\n]*|/\*.*?\*/' if java else r'//[^\n]*'
    t = re.sub('(' + '|'.join(parts) + ')|' + comment, lambda m: m[1] or ' ', t.replace('\r\n', '\n'), flags=re.S)
    return [l.rstrip() for l in t.split('\n') if l.strip()]
bad = 0
for f in sys.argv[1:]:
    old = subprocess.run(['git', 'show', 'HEAD:' + f], capture_output=True, check=True).stdout.decode('utf-8'); new = open(f, encoding='utf-8', newline='').read()
    a, b = (strip(t, f.endswith('.java')) for t in (old, new)); ok = a == b and old.replace('\r\n', '\n') != new.replace('\r\n', '\n'); bad += not ok
    print('OK  ' if ok else 'STOP', f'code-lines {len(a)} {len(b)}', f.rsplit('/', 1)[-1])
print(f'comments-only-exit={1 if bad else 0}'); sys.exit(1 if bad else 0)
