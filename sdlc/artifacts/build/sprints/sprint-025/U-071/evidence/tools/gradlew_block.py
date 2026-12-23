"""Check the gradlew LOCAL ADDITION block after a wrapper regeneration (U-071 S2-I1, story AC-6 (b)).
usage: python -I -X utf8 gradlew_block.py <start gradlew> <generated gradlew> <final gradlew>
Passes (exit 0) only if: all three files are LF-only; the start file's lines 117-127 are the block (first line
starts '# >>> LOCAL ADDITION', last is '# <<< END LOCAL ADDITION <<<') with line 116 blank; the generated file
has no block and still defines cygwin=false and msys=false; and the final file equals the generated file
with one blank line and the block inserted directly after the first 'esac' line that follows the
'case "$( uname )" in' line. Prints the block's SHA-256 (equal to `sed -n 117,127p <start> | sha256sum`)."""
import hashlib, sys
def read(p):
    b = open(p, 'rb').read()
    return b, b.split(b'\n')
(sb, s), (gb, g), (fb, f) = read(sys.argv[1]), read(sys.argv[2]), read(sys.argv[3])
ok = True
def check(cond, msg):
    global ok
    ok = ok and bool(cond)
    print(('OK   ' if cond else 'FAIL ') + msg)
check(not any(b'\r' in x for x in (sb, gb, fb)), 'LF-only line endings in the three files')
block = s[116:127]
check(len(block) == 11 and block[0].startswith(b'# >>> LOCAL ADDITION') and block[-1] == b'# <<< END LOCAL ADDITION <<<',
      'start lines 117-127 are the LOCAL ADDITION block')
check(s[115] == b'', 'start line 116 is blank')
check(not any(x.startswith(b'# >>> LOCAL ADDITION') for x in g), 'generated file carries no block')
check(b'cygwin=false' in g and b'msys=false' in g, 'generated file defines cygwin=false and msys=false')
c = next((i for i, x in enumerate(g) if x.startswith(b'case "$( uname )" in')), None)
e = None if c is None else next((i for i in range(c, len(g)) if g[i] == b'esac'), None)
check(e is not None, 'generated file has the uname case block and its esac')
if e is not None:
    check(f == g[:e + 1] + [b''] + block + g[e + 1:],
          'final = generated + one blank line + the block after the esac at generated line %d' % (e + 1))
print('block sha256', hashlib.sha256(b'\n'.join(block) + b'\n').hexdigest())
sys.exit(0 if ok else 1)
