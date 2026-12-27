---
status: implemented
severity: medium
artifact_type: change-request
requirements: []
design_docs: []
related_stories:
  - BUG-048
  - BUG-042
  - BUG-043
tags:
  - change-record
  - modernization
  - cntr-003
  - cntr-005
  - cntr-006
  - secret-store
id: CR-029
title: 'CNTR-MODERNIZATION-003, -005 and -006 after the plan gates of BUG-048: what a settings event does to the registrations, a refused broadcast, and who publishes a state'
type: DCR
domain: change-records
summary: 'After the plan gates of BUG-048 and before its code: CNTR-MODERNIZATION-003 no longer says that a registered regular backup keeps its id when the same start handles a settings event; it names the third reader of the mark, limits the rule on leftovers that stay to the case beside the marker, and says what does not bind the test double. CNTR-MODERNIZATION-005 says that a broadcast is refused while the mark is set. At the close of BUG-048: CNTR-MODERNIZATION-006 names who publishes a state, and the close-out edits of CR-028 are done here.'
updated_at: '2026-12-27T14:35:30.032Z'
---

# CR-029: CNTR-MODERNIZATION-003, -005 and -006 after the plan gates of BUG-048

## Metadata

| Field | Value |
|-------|-------|
| **CR Number** | CR-029 |
| **Type** | DCR (Design Correction) |
| **Severity** | Medium |
| **Status** | Frontmatter `status` is the record of state |
| **Reported By** | Requirements Analyst, on the orchestrator's instruction (ruling 258 (4)) |
| **Date Reported** | 2026-12-27 |
| **Source** | `sdlc/artifacts/build/sprints/sprint-026/BUG-048/contract-verification.md` (CV) and `expert-depth-check.md` (DC) beside it |

It follows CR-028, which stays as it is. *Mark*, *marker* and *leftover* as there. Line numbers are those of `6d001c1d`.

---

## Finding

| Finding | Held against the code here | Edit |
|---|---|---|
| **B-1** (Blocker, an error of CR-028): "All this holds also if the same start handles a settings event" says that the regular backup keeps its id | Right. `App.java`, `rescheduleJobs()`: `cancelAll()` first, then the registrations. In neither order does the id stay | A-7 |
| S-1: "MUST stay … no later start migrates it" is too wide | Right. Without the marker, clause 2 migrates it | A-5 |
| S-2: the app's start will read the mark too | Right, from BUG-048 on | A-2 |
| S-3: the test double breaks three rules | Right. `InMemorySecretStore.migrateFromPlaintext()` returns at the marker and overwrites; it inherits `isEncryptionDegraded()`, always false | A-4 |
| S-5: CNTR-MODERNIZATION-005 promises an enqueue without exception | Right. `BackupBroadcastReceiver` calls `scheduleImmediate()`, which returns without work while the mark is set (`WorkManagerScheduler.kt:395`) | A-11 |
| C-1, C-5 | Right. The backup rules leave out `credentials.xml` and `pinned_certs.xml` only | A-8, A-6 |
| S-4: `close` of CR-028 stops once the contract has changed | Right, and intended there. Its Z-1 and Z-2 are made here | Z-1, Z-2 |
| CNTR-MODERNIZATION-006, `:47`, names the workers | `MainViewModel` is the only caller of `emitState` in the app today | Z-5 |
| DC, M-1: `BackupState()` would not take the error off the screen | Right. `StatusPreference.java:236` drops a state of a background type that is no error; `BackupType.isBackground()` is true for `UNKNOWN` | Z-5 |

**CNTR-MODERNIZATION-006 elsewhere fits.** Rule 2 asks for a seed that is `INITIAL` and not running and names `BackupState()` for the seed only; the seed replaces nothing on the screen. The payload facts give `BackupState()` the type `UNKNOWN`. A `BackupState` with `INITIAL` and `MANUAL` is made with the existing constructor, so the payload's shape stays.

### Where the reviewer's words were left

| Edit | Why |
|---|---|
| A-2 | "and nothing else" goes: the app's start also runs the migration. The class name goes too, because the class is not there yet; "from BUG-048 on" is true before and after |
| A-4 | Names the three rules instead of "what CR-028 added" |
| A-6, A-7 | Shorter; the same content |
| A-11 | **"The next start of the app that can open the store ends this" is left out:** it is untrue until BUG-048 is in, and CNTR-MODERNIZATION-005 has no note of open code. CNTR-MODERNIZATION-003, to which the bullet points, says it. "One log line" became "only the app's log": the receiver writes a line too |
| Z-3 | Shorter |
| Z-5 | The idle state with the type `MANUAL` (M-1), and why; also the error that the view model publishes when no run was started (`MainViewModel.kt:152`, `:190`) |

---

## Impact Analysis

Design layer only: three contracts. No code, test, requirement or design document changes by this record. **All three stay at version 1, in place:** no signature, key, type or value changes, and no consumer has to change. S-5 writes down a refusal that has been in the code since story U-054.

CNTR-MODERNIZATION-003 gets its entry in the version line and the Notes, CNTR-MODERNIZATION-006 in the version line. CNTR-MODERNIZATION-005 has neither for its earlier amendments: they stand in the text with "noted by", and so does this one.

---

## Proposed Change

Apply by the text, not by the line. The last line end before a closing fence is not part of the text.

| Key | Path |
|---|---|
| `CNTR-003` | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-003-secret-store.md` |
| `CNTR-005` | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-005-backup-broadcast.md` |
| `CNTR-006` | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-006-sync-state-repository.md` |

### Part 1: `apply`, before the build

The note of open code in CNTR-MODERNIZATION-003 stays and needs no new point.

**A-1. [CNTR-003] Frontmatter**
Old:
~~~text
  - CR-028
id: CNTR-MODERNIZATION-003
~~~
New:
~~~text
  - CR-028
  - CR-029
id: CNTR-MODERNIZATION-003
~~~

**A-2. [CNTR-003] S-2: who reads the mark (`:55`)**
Old:
~~~text
`WorkManagerScheduler` and `MainViewModel` read the mark and nothing else ("The mark of an unavailable store").
~~~
New:
~~~text
The mark is read by `WorkManagerScheduler`, `MainViewModel` and, from BUG-048 on, the app's start ("The mark of an unavailable store").
~~~

**A-3. [CNTR-003] Version (`:134`)**
Old:
~~~text
(amended in place by CR-028, 2026-12-27, without a version step: no
~~~
New:
~~~text
(amended in place by CR-028 and CR-029, 2026-12-27, without a version step: no
~~~

**A-4. [CNTR-003] S-3: the test double (`:161`)**
Old:
~~~text
  it MUST still honor the method-surface, migration-ordering, and `null`-on-absent clauses.
~~~
New:
~~~text
  it MUST still honor the method-surface, migration-ordering, and `null`-on-absent clauses. Three
  rules below do not bind it: that a value in the store wins, that a start with the marker removes
  readable leftovers, and the mark.
~~~

**A-5. [CNTR-003] S-1: a leftover that stays (`:184-185`)**
Old:
~~~text
   stay as they are. An old entry whose secret the store lacks or cannot decrypt MUST stay: it can
   be the only copy. It is not used for a login, and no later start migrates it.
~~~
New:
~~~text
   stay as they are. Beside the marker, an old entry whose secret the store lacks or cannot decrypt
   MUST stay: it can be the only copy. It is not used for a login, and no later start migrates it.
   (Without the marker the migration takes it: clause 2.)
~~~

**A-6. [CNTR-003] C-5: a mark from another phone (`:196`)**
Old:
~~~text
  change, so that a mark already on a phone is found.
~~~
New:
~~~text
  change, so that a mark already on a phone is found. Android's backup can copy the file: on a new
  phone the mark can be the old phone's, and it goes like any other.
~~~

**A-7. [CNTR-003] B-1: a settings event in the same start (`:217-219`)**
Old:
~~~text
All
  this holds also if the same start handles a settings event, before or after. The encryption
  error leaves the screen if it is still what the screen shows. Known limit: a process that ends
  between the removal and the registration can leave both unregistered (BUG-043).
~~~
New:
~~~text
What
  the settings ask for is registered at the end also if the same start handles a settings event,
  before or after; but with auto backup on that event cancels both entries first, so they are then
  new ones, with new ids. The encryption error leaves the screen if it is still what the screen
  shows. Known limit: a process that ends between the removal and the registration can leave both
  unregistered (BUG-043).
~~~

**A-8. [CNTR-003] C-1: table of crash points (`:301`)**
Old:
~~~text
| After step-4 | cleared | complete + marker | steady-state no-op |
~~~
New:
~~~text
| After step-4 | cleared | complete + marker | steady-state no-op; a mark that is still set is removed |
~~~

**A-9. [CNTR-003] Notes, at the end (`:320`)**
Old:
~~~text
BUG-048 brings the code to this text.
~~~
New:
~~~text
BUG-048 brings the code to this text.

Amended 2026-12-27 by CR-029 (v1, in place, no version step), after the plan gates of BUG-048. Corrected: a settings event in the start at which the mark goes gives the registrations new ids. Made precise: a leftover that the store does not hold stays only beside the marker; the app's start reads the mark too; three rules do not bind the test double; a mark can come from another phone, and one can be left after step 4.
~~~

**A-10. [CNTR-005] Frontmatter**
Old:
~~~text
  - CR-026
id: CNTR-MODERNIZATION-005
~~~
New:
~~~text
  - CR-026
  - CR-029
id: CNTR-MODERNIZATION-005
~~~

**A-11. [CNTR-005] S-5: a new bullet under Error Handling (before `:214`)**
Old:
~~~text
- **Backup enqueue/execution failure:** any failure
~~~
New:
~~~text
- **The credential store could not be opened** (CNTR-MODERNIZATION-003, "The mark of an unavailable
  store"): while that mark is set, a broadcast enqueues nothing, also with the gate open. Only the
  app's log says so; the sender learns nothing. The post-condition, here and under Versioning, holds
  with this exception. So in the code since story U-054; noted by CR-029.
- **Backup enqueue/execution failure:** any failure
~~~

### Part 2: `close`, at the close of BUG-048

**Conditions, for all six:** the code is committed, and AC-1 to AC-9 are met. For Z-5 also: the class is named `CredentialStoreStart` and publishes `INITIAL` with the type `MANUAL` (`git grep -n "emitState" -- app/src/main` shows it and `MainViewModel` as the only callers). If the code differs, Z-5 is corrected first, with its blob.

**Z-1. [CNTR-003] The note of open code goes (Z-1 of CR-028)**
Old:
~~~text
# CNTR-MODERNIZATION-003: SecretStore Credential Port

> **Code not yet at this text (CR-028).** Until BUG-048 is in: (1) a start that finds the
> migration marker returns at once, so the mark and the readable leftovers stay; (2) a start
> without the marker lets an old value replace the one in the store; (3) no start registers the
> automatic backups again or takes the encryption error off the screen.

## Overview
~~~
New:
~~~text
# CNTR-MODERNIZATION-003: SecretStore Credential Port

## Overview
~~~

**Z-2. [CNTR-003] Notes (Z-2 of CR-028)**
Old:
~~~text
BUG-048 brings the code to this text.
~~~
New:
~~~text
BUG-048 brought the code to this text; it is done.
~~~

**Z-3. [CNTR-003] The first note (`:318`)**
Old:
~~~text
was left unmodified — this contract is **not finalized** (still `draft`).
~~~
New:
~~~text
was left unmodified. This contract is approved, as its frontmatter has said since its first commit (2026-06-02); the words "not finalized" that stood here were wrong (CR-029).
~~~

**Z-4. [CNTR-006] Frontmatter**
Old:
~~~text
  - CR-025
id: CNTR-MODERNIZATION-006
~~~
New:
~~~text
  - CR-025
  - CR-029
id: CNTR-MODERNIZATION-006
~~~

**Z-5. [CNTR-006] Who publishes a state (`:47`)**
Old:
~~~text
no other receiver publishes one (CR-018). |
~~~
New:
~~~text
no other receiver publishes one (CR-018). A **state** is published in the code by two components (CR-029; BUG-048). `MainViewModel` publishes the states of the backups, Skips and restores that the screen starts, read from WorkManager's record of the run, an error if none was started, and the encryption error when the main screen opens while the credential store is marked as unavailable (CNTR-MODERNIZATION-003). The app's start (`CredentialStoreStart`), when that mark has gone, replaces the encryption error, and no other state, with an idle one: a `BackupState` with `INITIAL` and the type `MANUAL`. Not `BackupState()`: its type `UNKNOWN` counts as a background type, and the status row passes over a `BackupState` of such a type unless it is an error, so the error would stay on the screen. The workers publish no state here. |
~~~

**Z-6. [CNTR-006] Version (`:273`)**
Old:
~~~text
carries, under Error Handling; no type,
~~~
New:
~~~text
carries, under Error Handling; and by CR-029, at the close of BUG-048: who publishes a state, in the producer row; no type,
~~~

---

## The script

Standard library only; it reads the edits out of this record. Save the fence as `cr029.py` in a folder outside every repository and run it from there. `check` writes nothing and tries both parts in memory. `apply` and `close` write all documents of their part or none. `applied` and `closed` read them back. `close` looks at CNTR-MODERNIZATION-003 and -006 only.

~~~python
"""CR-029. Usage, from a folder outside every repository:
   python -I -X utf8 -B cr029.py <root> check|apply|applied|close|closed [record]"""
import hashlib, os, re, sys
here = os.path.abspath(os.getcwd())
while True:
    if os.path.exists(os.path.join(here, '.git')): sys.exit('stop: the current directory is inside a repository')
    if os.path.dirname(here) == here: break
    here = os.path.dirname(here)
if len(sys.argv) < 3 or sys.argv[2] not in ('check', 'apply', 'applied', 'close', 'closed'): sys.exit(__doc__)
root, mode = sys.argv[1], sys.argv[2]
REC = 'sdlc/artifacts/build/change-records/CR-029-cntr-003-005-006-after-the-plan-gates-of-bug-048.md'
C = 'sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-'
# document -> path; blobs (LF form, as Git stores it): before, after apply, after close
DOCS = {
    'CNTR-003': (C + '003-secret-store.md', '42342081cd09c7be8dcfe5de236d29866d4c1874',
                 '2dba3e03f40798b318e7bb60e822e87ea0de0ed8', '14d0a8992d9e8b5777f1b54ef5c3611997f4f3bf'),
    'CNTR-005': (C + '005-backup-broadcast.md', '8aa8b93aa2006dcf1e914d2be4e9ce04c9c8bfde',
                 '3f63ca5007659a8b62d53d41badf02f93008549e', '3f63ca5007659a8b62d53d41badf02f93008549e'),
    'CNTR-006': (C + '006-sync-state-repository.md', 'a89a49cf01f87fb73da5d52de94f03f7be423a2c',
                 'a89a49cf01f87fb73da5d52de94f03f7be423a2c', 'c3b95acfd7462759405e98188089017daa7c6cf1')}
NAMES = ['A-%d' % i for i in range(1, 12)] + ['Z-%d' % i for i in range(1, 7)]
bad = 0
def test(ok, *what):
    global bad
    bad += not ok
    print('ok ' if ok else 'BAD', *what)
def raw(p):
    with open(p, 'rb') as f: return f.read().decode('utf8')
def lf(t): return t.replace('\r\n', '\n')
def blob(t):
    b = lf(t).encode('utf8')
    return hashlib.sha1(b'blob %d\0' % len(b) + b).hexdigest()
def state(docs, stage):
    for k, t in docs.items():
        test(blob(t) == DOCS[k][1 + stage], k, ('before', 'after apply', 'after close')[stage], 'blob', blob(t))
def do(docs, edits):
    """Each old text must stand once; a new line gets the line end of the place where it goes in."""
    docs = dict(docs)
    for i, k, o, n in edits:
        t = docs[k]
        c, was = lf(t).count(o), lf(t).count(n)
        m = re.search('\r?\n'.join(re.escape(l) for l in o.split('\n')), t)
        if m:
            j = t.find('\n', m.start())
            t = docs[k] = t[:m.start()] + n.replace('\n', '\r\n' if j > 0 and t[j - 1] == '\r' else '\n') + t[m.end():]
        test(c == 1 and was == o.count(n) and lf(t).count(n) == 1 and lf(t).count(o) == n.count(o),
             i, k, 'old text before: %d, new text after: %d' % (c, lf(t).count(n)))
    return docs
def store(docs):
    """All new texts are written beside the documents first; if a replacement fails, the old bytes are put back."""
    global bad
    old, done = {}, []
    try:
        for k in docs:
            with open(paths[k], 'r+b') as f: old[k] = f.read()
            with open(paths[k] + '.cr029-new', 'wb') as f: f.write(docs[k].encode('utf8'))
        for k in docs:
            os.replace(paths[k] + '.cr029-new', paths[k])
            done.append(k)
        for k in docs: test(raw(paths[k]) == docs[k], 'written and read back:', k, blob(docs[k]))
    except OSError as e:
        bad += 1
        for k in done:
            with open(paths[k], 'wb') as f: f.write(old[k])
        print('BAD writing failed (%s); put back: %s' % (type(e).__name__, ' '.join(done) or 'nothing to put back'))
    finally:
        for k in docs:
            if os.path.exists(paths[k] + '.cr029-new'): os.remove(paths[k] + '.cr029-new')
paths = {k: os.path.join(root, d[0]) for k, d in DOCS.items()}
rec = lf(raw(sys.argv[3] if len(sys.argv) > 3 else os.path.join(root, REC)))
edits = re.findall(r'^\*\*([AZ]-\d+)\. \[([A-Z]+-\d+)\][^\n]*\*\*\nOld:\n~~~text\n(.*?)\n~~~\nNew:\n~~~text\n(.*?)\n~~~$', rec, re.M | re.S)
test([e[0] for e in edits] == NAMES, len(edits), 'edits found in the record')
if bad: sys.exit('bad %d' % bad)
part1, part2 = [e for e in edits if e[0][0] != 'Z'], [e for e in edits if e[0][0] == 'Z']
docs = {k: raw(p) for k, p in paths.items()}
def of(part): return {k: docs[k] for k in docs if k in [e[1] for e in part]}    # only the documents of that part
def there(part):
    for i, k, o, n in part:
        test((lf(docs[k]).count(o), lf(docs[k]).count(n)) == (n.count(o), 1), i, k, 'new text stands once')
if mode in ('check', 'apply'):
    state(docs, 0)
    new = do(docs, part1)
    state(new, 1)
    state(do(new, part2), 2)
    if mode == 'apply' and not bad: store({k: new[k] for k in of(part1)})
elif mode == 'applied':
    state(of(part1), 1)
    there(part1)
elif mode == 'close':
    state(of(part2), 1)
    new = do(of(part2), part2)
    state(new, 2)
    if not bad: store(new)
else:
    state(of(part2), 2)
    there(part2)
print('mode', mode, 'edits', len(edits), 'bad', bad)
sys.exit(1 if bad else 0)
~~~

**Calls:** `python -I -X utf8 -B cr029.py <repository root> check`, `apply`, `applied`; at the close `close`, `closed`. `cr028.py close` is not run any more: it stops at the blob.

### The blobs

`git hash-object <path>`, LF form.

| Document | Before (`6d001c1d`) | After `apply` | After `close` |
|---|---|---|---|
| CNTR-MODERNIZATION-003 | `42342081cd09c7be8dcfe5de236d29866d4c1874` | `2dba3e03f40798b318e7bb60e822e87ea0de0ed8` | `14d0a8992d9e8b5777f1b54ef5c3611997f4f3bf` |
| CNTR-MODERNIZATION-005 | `8aa8b93aa2006dcf1e914d2be4e9ce04c9c8bfde` | `3f63ca5007659a8b62d53d41badf02f93008549e` | unchanged |
| CNTR-MODERNIZATION-006 | `a89a49cf01f87fb73da5d52de94f03f7be423a2c` | unchanged | `c3b95acfd7462759405e98188089017daa7c6cf1` |

### The runs

On copies of the three documents outside every repository, once as in the working copy (CRLF) and once as in Git (LF), with the script taken out of this record:

| Call | Result |
|---|---|
| `check`, `apply`, `applied`, `close`, `closed` | `edits 17 bad 0` each; the blobs of the table; line ends kept |
| `apply` or `close` a second time; `close` before `apply` | exit 1, nothing written |
| `apply` with CNTR-MODERNIZATION-005, `close` with CNTR-MODERNIZATION-006 read-only | exit 1, nothing written, no file left behind |
| `check` on the repository, which writes nothing | `mode check edits 17 bad 0` |

---

## Scope Concerns

1. **CNTR-MODERNIZATION-006 ends with "*Draft — not finalized …*"** while its frontmatter says `approved`: the same error as the note of Z-3. Not in the instruction, so not edited. *Recommended:* the same correction, at the close.
2. **CNTR-MODERNIZATION-005 calls a change of its post-condition prohibited.** Story U-054 made one, without a change record. The bullet records it as an exception; it does not judge it.

## Not verified

- BUG-048's code does not exist yet: A-2, A-7 and Z-5 rest on its plan and on the gates. Nothing of the app was run.
- That the error stays on the screen with `BackupState()` was run by DC; here it was read.
- That Android's backup copies the file of the mark is read from the app's backup rules; no backup was made.

## Execution (2026-12-27, before the code of BUG-048)

The orchestrator read the 17 edits against the gate reports and the code and ran the script (`check`, `apply`, `applied`: `bad 0`); the blobs are those of the table. The second round of the contract verification of BUG-048 is the review of this record.

**Ruling 259 (orchestrator), on "For you to rule":** (1) the note "Draft — not finalized" at the end of CNTR-MODERNIZATION-006 is corrected at the close too, by hand after `close`, as this record says; (2) that story U-054 changed a post-condition which CNTR-MODERNIZATION-005 calls prohibited is recorded and stays: the sender of a broadcast is the owner's own, and a refused backup is the safe side.

## Close-out (2026-12-27, at the close of BUG-048)

The code is committed (`c76e4d18`) and AC-1 to AC-9 are met (QA: PASS). The class is named `CredentialStoreStart` and publishes `INITIAL` with the type `MANUAL` (read). `close` and `closed` each ended in `bad 0`; blobs as in the table (`14d0a899…`, `c3b95acf…`). Then by hand in CNTR-MODERNIZATION-006, with the words of the contract verification: S-6 (the sentence on the workers in the producer row) and S-7 (the last note; ruling 259). No note of open code is left. This also closes CR-028.

- **Root Cause Category:** A sentence that joined two rules ("all this holds also if …") and was true for one of them only
- **Prevention Recommendation:** A change record that states new behaviour gets a review of its own before it is applied, or its first gate is run before the plan is finished
- **Closed By:** Orchestrator
- **Date Closed:** 2026-12-27
