"""U-074: compare the failing cases of one targeted run with the plan's complete failing set for that run.
usage (from the repository root): python -I -X utf8 failset.py <cases.txt> <failsets.txt> <run-id>
<cases.txt> is U-063's junit_cases.py output for the run (CRLF or LF). <failsets.txt> holds sections: a line
'[<run-id>]' followed by one 'SimpleClassName#method' per line (an empty section is an empty set); blank lines and
lines starting with '#' are ignored. A case is failing when its status is FAIL or ERROR. Prints the failing cases,
then 'run=<id> cases=<n> failing=<k> expected=<m> matches=True|False', then 'missing=' and 'extra=' lines.
Exit 0 only when the sets are equal and the run has at least one case; exit 1 otherwise, and also when the
section is absent (an empty or unreadable run, or an unknown id, is never a match)."""
import sys

cases_path, sets_path, run_id = sys.argv[1:4]
cases, failing = 0, set()
for raw in open(cases_path, encoding='utf-8', errors='replace'):
    parts = raw.strip().split()
    if len(parts) < 2 or '#' not in parts[0]:
        continue
    cases += 1
    if parts[1] in ('FAIL', 'ERROR'):
        cls, _, method = parts[0].partition('#')
        failing.add(cls.rsplit('.', 1)[-1] + '#' + method)
sections, current = {}, None
for raw in open(sets_path, encoding='utf-8', errors='replace'):
    line = raw.strip()
    if not line or line.startswith('#'):
        continue
    if line.startswith('[') and line.endswith(']'):
        current = line[1:-1]
        sections.setdefault(current, set())
    elif current is not None:
        sections[current].add(line)
expected = sections.get(run_id)
for name in sorted(failing):
    print(f'failing {name}')
ok = expected is not None and cases > 0 and failing == expected
exp = expected if expected is not None else set()
print(f'run={run_id} cases={cases} failing={len(failing)} expected={len(exp) if expected is not None else "absent"} matches={ok}')
print('missing=' + ','.join(sorted(exp - failing)))
print('extra=' + ','.join(sorted(failing - exp)))
sys.exit(0 if ok else 1)
