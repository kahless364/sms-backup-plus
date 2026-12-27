---
status: implemented
severity: medium
artifact_type: change-request
requirements:
  - REQ-MODERNIZATION-004
design_docs:
  - DES-MODERNIZATION-004
related_stories:
  - BUG-048
  - BUG-042
  - BUG-043
  - BUG-032
tags:
  - change-record
  - modernization
  - cntr-003
  - secret-store
id: CR-028
title: 'CNTR-MODERNIZATION-003, amended in place before BUG-048: the mark of an unavailable credential store, and which readable leftovers of the migration are removed'
type: DCR
domain: change-records
summary: 'Before BUG-048 is built, CNTR-MODERNIZATION-003 says what holds for the mark that the encrypted credential store could not be opened: when it is set, what it refuses, and that the next start that can open the store takes it away and lets the automatic backups be registered again; a start with the migration marker may also remove readable leftovers, but only those that the store holds; a value already in the store is never overwritten by the migration. DES-MODERNIZATION-004 gets a dated note.'
updated_at: '2026-12-27T13:19:35.500Z'
---

# CR-028: CNTR-MODERNIZATION-003, the mark of an unavailable store and readable leftovers, before BUG-048

## Metadata

| Field | Value |
|-------|-------|
| **CR Number** | CR-028 |
| **Type** | DCR (Design Correction) |
| **Severity** | Medium |
| **Status** | Frontmatter `status` is the record of state |
| **Reported By** | Requirements Analyst, on the orchestrator's instruction |
| **Date Reported** | 2026-12-27 |
| **Source** | BUG-048, section "Contract" and IC-1; decision appendix, Record 111, item 1 |

**Words.** *Store*: the encrypted credential store. *Marker*: "migration complete", inside the store. *Mark*: "the store could not be opened", outside it. *Leftover*: a readable password or token of a build before the store. Line numbers are those of `19531d7c`.

---

## Finding

1. **The contract does not know the mark.** The code has it since story U-040, and since story U-054 it refuses backups and restores. The contract names neither the mark nor `isEncryptionDegraded()`.
2. **The contract contradicts itself on leftovers.** Lines 71, 156-157, 162 and 226 say that a start with the marker does nothing; lines 172-173 and 247 say that it removes leftovers. The code does nothing (BUG-048).
3. **"The encrypted store overwrites in place" (167-168, 247) is wrong.** The library encrypts the key names too (the contract says so itself, 145-146), so an old entry stays beside the new one. DES-MODERNIZATION-004, lines 269 and 277, has the same error.
4. **BUG-048 needs three rules that are not there:** a value in the store wins over an old one; a leftover that the store does not hold stays; the start at which the mark goes has the automatic backups registered again.

**Source of truth:** the criteria of BUG-048 for what will hold; the code at `19531d7c` for what holds today.

| Fact | Read here in |
|---|---|
| The mark: key, file, set at a failed opening, cleared only at the end of a migration | `EncryptedPrefsSecretStore.java:68`, `:229-231`, `:250-269`, `:290`, `:317-338` |
| A start runs the migration once, on a thread of its own | `App.java`, `onCreate()` |
| Who refuses | `WorkManagerScheduler.kt`, all seven scheduling operations and the second try after a failed `UPDATE`; `MainViewModel.kt:108`, `:132`, `:168` |
| The workers do not read the mark | Search for `isEncryptionDegraded` over `app/src/main`: no other caller |
| A settings event cancels first and registers then | `App.java`, `rescheduleJobs()` |
| The library encrypts the names | `EncryptedPrefsSecretStore.java:119` (AES256_SIV for keys); what it leaves in the file: taken from BUG-048 |

---

## Impact Analysis

| Layer | Affected | What |
|-------|----------|------|
| Requirements | No edit | REQ-MODERNIZATION-004, criterion 3: Scope Concern 1 |
| Design: contracts | Yes | CNTR-MODERNIZATION-003, 16 edits. CNTR-MODERNIZATION-004: none, see below |
| Design: CNTR-MODERNIZATION-006 | No edit | Scope Concern 4 |
| Design: documents | Yes | DES-MODERNIZATION-004: `change_records` and two dated notes |
| Code, tests | Not by this record | BUG-048 |

### The version stays v1, amended in place

The contract's own rule (lines 126-131) asks for a new version when one of the five method signatures, a return type, one of the three key strings, the `null` of `get` or the `commit()` of `put` changes. Nothing of that changes, and no consumer has to change: `isEncryptionDegraded()` is in the code already, with a default. The rule for changes without a step (132-136) does not name an added rule for the producer; it is read here as "not breaking, so no step". The contract has no changelog; the entry goes into its Notes and its version line.

### CNTR-MODERNIZATION-004 needs no sentence

| Place | After BUG-048 |
|---|---|
| Caller note, `:56`: `App` calls `scheduleRegular` and `scheduleContentTrigger` | True, and dated by its commit. It stays so if the two calls stand in a small class that `App` starts |
| Consumers row, `:51`: "`App` (it handles the settings event …)" | True. It does not say that this is all `App` does |
| Rule 4b, `:354`: "Starting the process or opening the main screen does not emit the event." | True: the registration comes without the event (BUG-048, IC-4) |
| Rule 4b, "Switched off" and its known limits | True: with auto backup off nothing is registered |
| Rules 4 and 4a, `:352-353`: "The encryption-degraded check comes first and changes nothing" | True: when the registration comes, the mark has gone |
| Rule 4a: "Never" cancels an existing `REGULAR` work | True, also at this start. So the new section does not say "cancels nothing" |
| Error Handling, `:365`: "the encryption gate" among what is not reported | True |

The contract does not say that `scheduleIncoming`, `scheduleImmediate`, `scheduleManual`, `scheduleRestore` and `scheduleContentTrigger` are refused too. That is missing, not untrue; CNTR-MODERNIZATION-003 now says it.

---

## Proposed Change

Apply by the text, not by the line. The last line end before a closing fence is not part of the text. Git stores LF; the working copy of the contract has CRLF, that of the design both kinds. The script keeps what it finds.

| Key | Path |
|---|---|
| `CNTR-003` | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-003-secret-store.md` |
| `DES-004` | `sdlc/artifacts/design/modernization/DES-MODERNIZATION-004-encrypted-credential-store-design.md` |

### Part 1: applied now, before the code

**C-1. [CNTR-003] Frontmatter**
Old:
~~~text
related_stories: []
change_records: []
~~~
New:
~~~text
related_stories: []
change_records:
  - CR-028
~~~

**C-2. [CNTR-003] The note of open code, under the title**
Old:
~~~text
# CNTR-MODERNIZATION-003: SecretStore Credential Port

## Overview
~~~
New:
~~~text
# CNTR-MODERNIZATION-003: SecretStore Credential Port

> **Code not yet at this text (CR-028).** Until BUG-048 is in: (1) a start that finds the
> migration marker returns at once, so the mark and the readable leftovers stay; (2) a start
> without the marker lets an old value replace the one in the store; (3) no start registers the
> automatic backups again or takes the encryption error off the screen.

## Overview
~~~

**C-3. [CNTR-003] Overview, point 3 (`:40-42`)**
Old:
~~~text
   Android Keystore encryption, the one-time plaintext→ciphertext migration semantics
   (idempotent, rollback-safe, no plaintext residue), and the `credentials.xml`
   backup-exclusion invariant.
~~~
New:
~~~text
   Android Keystore encryption, the one-time plaintext→ciphertext migration semantics
   (idempotent, rollback-safe, readable leftovers removed if the store holds the value), the
   mark of an unavailable store, and the `credentials.xml` backup-exclusion invariant.
~~~

**C-4. [CNTR-003] Consumer row (`:49`)**
Old:
~~~text
they go through `AuthPreferences`'s unchanged public typed accessors. |
~~~
New:
~~~text
they go through `AuthPreferences`'s unchanged public typed accessors. `WorkManagerScheduler` and `MainViewModel` read the mark and nothing else ("The mark of an unavailable store"). |
~~~

**C-5. [CNTR-003] Interface (`:71`)**
Old:
~~~text
  - migrateFromPlaintext()          : void        // one-time, idempotent, rollback-safe; no-op once MIGRATION_COMPLETE marker is set
~~~
New:
~~~text
  - migrateFromPlaintext()          : void        // called at every start; migrates once, idempotent, rollback-safe; once the MIGRATION_COMPLETE marker is set it only tidies up

State of the store (see Validation Rules, "The mark of an unavailable store"):
  - isEncryptionDegraded()          : boolean     // true iff the mark is set; false for a store that has no mark
~~~

**C-6. [CNTR-003] Version (`:125`)**
Old:
~~~text
- **Current version: v1.**
~~~
New:
~~~text
- **Current version: v1** (amended in place by CR-028, 2026-12-27, without a version step: no
  signature, key string or durability rule changes, and no consumer has to change; see Notes).
~~~

**C-7. [CNTR-003] Migration, clause 1 (`:156-157`)**
Old:
~~~text
   *inside the encrypted store*. If the marker is present, the routine is a no-op (return
   immediately). Running it twice MUST NOT throw and MUST leave values and the single marker
   stable.
~~~
New:
~~~text
   *inside the encrypted store*. If the marker is present, nothing is migrated: the start only
   removes readable leftovers (clause 3) and the mark ("The mark of an unavailable store"), and
   writes nothing if there is neither. Running it twice MUST NOT throw and MUST leave values and
   the single marker stable.
~~~

**C-8. [CNTR-003] Migration, clause 2, step 1 (`:162`)**
Old:
~~~text
   1. if marker present → return;
~~~
New:
~~~text
   1. if marker present → no migration, only clause 3 and the removal of the mark;
~~~

**C-9. [CNTR-003] Migration, clause 2, step 3 (`:163-164`)**
Old:
~~~text
   3. `put` each present secret as ciphertext, then `put` the marker, then **synchronously
      commit** (durability barrier);
~~~
New:
~~~text
   3. `put` as ciphertext each present secret that the store does not hold yet, then `put` the
      marker, then **synchronously commit** (durability barrier). A value in the store wins:
      nothing writes the old entries any more, so the store's value is never the older one;
~~~

**C-10. [CNTR-003] Migration, clause 3 (`:166-168`)**
Old:
~~~text
3. **No plaintext residue (AC-3).** After a completed migration, the three key strings MUST
   NOT be readable as plaintext from any backing file. (Option A same-file: the encrypted
   store overwrites in place; Option B: the legacy `credentials.xml` entries are cleared.)
~~~
New:
~~~text
3. **Readable leftovers (AC-3).** The store *holds* a secret if `get` returns a value for it.
   When the migration has run to its end, none of the three old entries is left in any backing
   file. The encrypted store does not overwrite them: the library encrypts the key names too, so
   with Option A old and new entries stand side by side until the old ones are removed. If an
   interruption has left old entries, the next start that opens the store MUST remove each one
   whose secret the store holds, also if the two values differ; the store's values and the marker
   stay as they are. An old entry whose secret the store lacks or cannot decrypt MUST stay: it can
   be the only copy. It is not used for a login, and no later start migrates it.
~~~

**C-11. [CNTR-003] Migration, clause 4 (`:172-173`)**
Old:
~~~text
   commit before step-4 clear → marker short-circuits and an opportunistic clear removes any
   residue.
~~~
New:
~~~text
   commit before step-4 clear → no second migration; the next start that opens the store removes
   the leftovers (clause 3).
~~~

**C-12. [CNTR-003] A new section before "Backup exclusion" (`:175`)**
Old:
~~~text
### Backup exclusion (producer; AC-4)
~~~
New:
~~~text
### The mark of an unavailable store (producer and the app's start)
- **What it is.** One boolean, key `__secretstore_encryption_degraded__`, in the unencrypted
  preferences file `credentials_meta`: the last start could not open the store. It holds no
  secret, and `isEncryptionDegraded()` reads it without opening the store. Key and file MUST NOT
  change, so that a mark already on a phone is found.
- **When it is set.** Only a start sets it, when it cannot open the store, also if the migration
  was complete long before. It MUST be kept until a start opens the store. A start that cannot
  open it MUST NOT remove an old entry and MUST NOT clear or replace the credentials file; no old
  entry is used for a login.
- **When it goes.** The next start that opens the store MUST remove it, with or without the
  migration marker, and also if a single value cannot be decrypted. If that start migrates, it
  goes after the commit of the migration. Within a process it stays: a store that opens later, a
  password that is entered or a new sign-in does not remove it.
- **What it refuses.** `WorkManagerScheduler` enqueues nothing: no incoming, broadcast or manual
  backup, no Skip, no restore, and no registration of the regular backup or the content trigger
  (for the regular backup and the boot path also CNTR-MODERNIZATION-004, Rules 4 and 4a).
  `MainViewModel` starts no backup, Skip or restore and shows the encryption error.
- **What it does not.** It cancels and stops nothing: a regular backup that is already registered
  runs, and can succeed if the store opens again, because the workers do not read the mark. But a
  settings event that is handled while auto backup is on cancels the regular backup and the
  content trigger first, and their new registration is then refused.
- **After it has gone.** The start at which it goes MUST have the regular backup and the content
  trigger registered again, without a settings event, as the settings say: neither while auto
  backup is off, no regular backup at the regular schedule "Never", no trigger at the incoming
  schedule "Never" (CNTR-MODERNIZATION-004, Rules 4a and 4b). A regular backup that is still
  registered keeps its id and its schedule, but for the exceptions of Rules 4 and 4a there. All
  this holds also if the same start handles a settings event, before or after. The encryption
  error leaves the screen if it is still what the screen shows. Known limit: a process that ends
  between the removal and the registration can leave both unregistered (BUG-043).

### Backup exclusion (producer; AC-4)
~~~

**C-13. [CNTR-003] Example, step 1 (`:226`)**
Old:
~~~text
    if (encrypted.contains("__secretstore_migration_complete__")) return;          // 1. idempotent no-op
~~~
New:
~~~text
    // A store that cannot be opened: the mark is set, and the routine ends here.
    if (encrypted.contains("__secretstore_migration_complete__")) {                 // 1. no second migration,
        removeLeftoversThatTheStoreHolds();                                         //    only tidying up
        removeTheMarkIfSet();
        return;
    }
~~~

**C-14. [CNTR-003] Example, steps 3 and 4 (`:231-238`)**
Old:
~~~text
    SharedPreferences.Editor e = encrypted.edit();                                  // 3. ciphertext first...
    if (pw != null) e.putString("login_password", pw);
    if (at != null) e.putString("oauth2_token", at);
    if (rt != null) e.putString("oauth2_refresh_token", rt);
    e.putString("__secretstore_migration_complete__", "1");
    e.commit();                                                                     //    ...durability barrier
    legacy.edit().remove("login_password")                                          // 4. ONLY now clear plaintext
                 .remove("oauth2_token").remove("oauth2_refresh_token").commit();
~~~
New:
~~~text
    SharedPreferences.Editor e = encrypted.edit();                                  // 3. ciphertext first, a value in the store wins...
    if (pw != null && get("login_password") == null) e.putString("login_password", pw);
    if (at != null && get("oauth2_token") == null) e.putString("oauth2_token", at);
    if (rt != null && get("oauth2_refresh_token") == null) e.putString("oauth2_refresh_token", rt);
    e.putString("__secretstore_migration_complete__", "1");
    e.commit();                                                                     //    ...durability barrier
    legacy.edit().remove("login_password")                                          // 4. ONLY now clear plaintext
                 .remove("oauth2_token").remove("oauth2_refresh_token").commit();
    removeTheMarkIfSet();
~~~

**C-15. [CNTR-003] Table of crash points (`:247`)**
Old:
~~~text
| After step-3 commit, before step-4 clear | intact (Opt B) / overwritten (Opt A) | complete + marker | marker short-circuits; opportunistic clear |
~~~
New:
~~~text
| After step-3 commit, before step-4 clear | intact; with Opt A beside the encrypted entries | complete + marker | no second migration; the leftovers whose secret the store holds are removed |
~~~

**C-16. [CNTR-003] Notes, at the end (`:265`)**
Old:
~~~text
this contract is **not finalized** (still `draft`).
~~~
New:
~~~text
this contract is **not finalized** (still `draft`).

Amended 2026-12-27 by CR-028 (v1, in place, no version step). New: "The mark of an unavailable store", with `isEncryptionDegraded()`, which the code has had since stories U-040 and U-054. Changed: a start that finds the migration marker tidies up; a value in the store wins over an old one; a readable leftover stays if the store does not hold its secret. Corrected: the encrypted store does not overwrite the old entries. BUG-048 brings the code to this text.
~~~

**D-1. [DES-004] Frontmatter**
Old:
~~~text
change_records: []
type: ''
~~~
New:
~~~text
change_records:
  - CR-028
type: ''
~~~

**D-2. [DES-004] A note under the steps of the migration (`:231`, `:235`)**
Old:
~~~text
  5. (steady state) SecretStore reads/writes only the encrypted store
```
~~~
New:
~~~text
  5. (steady state) SecretStore reads/writes only the encrypted store
```

> **Note added 2026-12-27 by CR-028.** Steps 1 and 3 above are amended by CNTR-MODERNIZATION-003,
> which governs. Step 1: a start that finds the marker migrates nothing, but it removes readable
> leftovers whose secret the store holds, and the mark that an earlier start could not open the
> store. Step 3: a value that the store already holds is not overwritten. The code: BUG-048.
~~~

**D-3. [DES-004] A note under the table of crash points (`:269`, `:277`; also `:369-370`)**
Old:
~~~text
| After step 4 | cleared | complete + marker | Steady state; no-op |
~~~
New:
~~~text
| After step 4 | cleared | complete + marker | Steady state; no-op |

> **Note added 2026-12-27 by CR-028.** "None in the Option-A same-file case" and "N/A (Opt A)" are
> wrong: the library encrypts the key names too, so the old entries stand beside the encrypted ones
> until they are removed. After an interruption between steps 3 and 4 the next start that opens the
> store removes them. One whose secret the store lacks or cannot decrypt stays, because it can be
> the only copy; the first two answers under Design Validation are to be read with this exception.
~~~

### Part 2: at the close of BUG-048

| Edit | Condition |
|---|---|
| Z-1 | The code of BUG-048 is committed; AC-1, AC-2, AC-3, AC-4 (b) and AC-6 are met. If only a part is in, the note keeps the points that are still open, and `close` is not run |
| Z-2 | The same |
| None in DES-MODERNIZATION-004 | Its notes point to BUG-048 and promise nothing |
| Not written out: the sentence "Within a process it stays" | Only if WA-1 of BUG-048 is decided the other way (a stored password also ends the block). Then this section needs a new text before that code |

**Z-1. [CNTR-003] The note of open code goes**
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

**Z-2. [CNTR-003] Notes**
Old:
~~~text
BUG-048 brings the code to this text.
~~~
New:
~~~text
BUG-048 brought the code to this text; it is done.
~~~

---

## The script

Standard library only; it reads the edits out of this record. Save the fence as `cr028.py` in a folder outside every repository and run it from there. `check` writes nothing and tries both parts in memory. `apply` writes both documents or none. `applied` reads them back, between `apply` and `close`. `close` applies Part 2 to the contract.

~~~python
"""CR-028. Usage, from a folder outside every repository:
   python -I -X utf8 -B cr028.py <root> check|apply|applied|close [record]"""
import hashlib, os, re, sys
here = os.path.abspath(os.getcwd())
while True:
    if os.path.exists(os.path.join(here, '.git')): sys.exit('stop: the current directory is inside a repository')
    if os.path.dirname(here) == here: break
    here = os.path.dirname(here)
if len(sys.argv) < 3 or sys.argv[2] not in ('check', 'apply', 'applied', 'close'): sys.exit(__doc__)
root, mode = sys.argv[1], sys.argv[2]
REC = ('sdlc/artifacts/build/change-records/'
       'CR-028-cntr-003-the-mark-of-an-unavailable-store-and-readable-leftovers-before-bug-048.md')
# document -> path; blobs (LF form, as Git stores it): before, after apply, after close
DOCS = {
    'CNTR-003': ('sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-003-secret-store.md',
                 'bb0e55bb05d22246abb39009a078b8de4fcede5e',
                 '42342081cd09c7be8dcfe5de236d29866d4c1874',
                 '693a42f5df4ac5d24c0c5bf2e5d01146699633d9'),
    'DES-004': ('sdlc/artifacts/design/modernization/DES-MODERNIZATION-004-encrypted-credential-store-design.md',
                '2ff7e8d8c98ca8050051cbbdbcfafed32bbb449d',
                '29b0a618f379ab7d1fd616caef250e7faceb4f62',
                '29b0a618f379ab7d1fd616caef250e7faceb4f62')}
NAMES = ['C-%d' % i for i in range(1, 17)] + ['D-1', 'D-2', 'D-3', 'Z-1', 'Z-2']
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
            with open(paths[k] + '.cr028-new', 'wb') as f: f.write(docs[k].encode('utf8'))
        for k in docs:
            os.replace(paths[k] + '.cr028-new', paths[k])
            done.append(k)
        for k in docs: test(raw(paths[k]) == docs[k], 'written and read back:', k, blob(docs[k]))
    except OSError as e:
        bad += 1
        for k in done:
            with open(paths[k], 'wb') as f: f.write(old[k])
        print('BAD writing failed (%s); put back: %s' % (type(e).__name__, ' '.join(done) or 'nothing to put back'))
    finally:
        for k in docs:
            if os.path.exists(paths[k] + '.cr028-new'): os.remove(paths[k] + '.cr028-new')
paths = {k: os.path.join(root, d[0]) for k, d in DOCS.items()}
rec = lf(raw(sys.argv[3] if len(sys.argv) > 3 else os.path.join(root, REC)))
edits = re.findall(r'^\*\*([CDZ]-\d+)\. \[([A-Z]+-\d+)\][^\n]*\*\*\nOld:\n~~~text\n(.*?)\n~~~\nNew:\n~~~text\n(.*?)\n~~~$', rec, re.M | re.S)
test([e[0] for e in edits] == NAMES, len(edits), 'edits found in the record')
if bad: sys.exit('bad %d' % bad)
part1, part2 = [e for e in edits if e[0][0] != 'Z'], [e for e in edits if e[0][0] == 'Z']
docs = {k: raw(p) for k, p in paths.items()}
if mode in ('check', 'apply'):
    state(docs, 0)
    new = do(docs, part1)
    state(new, 1)
    state(do(new, part2), 2)
    if mode == 'apply' and not bad: store(new)
elif mode == 'applied':
    state(docs, 1)
    for i, k, o, n in part1:
        test((lf(docs[k]).count(o), lf(docs[k]).count(n)) == (n.count(o), 1), i, k, 'new text stands once')
else:
    state(docs, 1)
    new = do(docs, part2)
    state(new, 2)
    if not bad: store({'CNTR-003': new['CNTR-003']})
print('mode', mode, 'edits', len(edits), 'bad', bad)
sys.exit(1 if bad else 0)
~~~

**Call:** `python -I -X utf8 -B cr028.py <repository root> check`, then `apply`, then `applied`; at the close of BUG-048, `close`. If the contract has changed in between, `close` stops at the blob; then Z-1 and Z-2 are made by hand, by their text.

### The blobs

`git hash-object <path>`, LF form.

| Document | Before (`19531d7c`) | After `apply` | After `close` |
|---|---|---|---|
| CNTR-MODERNIZATION-003 | `bb0e55bb05d22246abb39009a078b8de4fcede5e` | `42342081cd09c7be8dcfe5de236d29866d4c1874` | `693a42f5df4ac5d24c0c5bf2e5d01146699633d9` |
| DES-MODERNIZATION-004 | `2ff7e8d8c98ca8050051cbbdbcfafed32bbb449d` | `29b0a618f379ab7d1fd616caef250e7faceb4f62` | unchanged |

### The runs

The script was taken out of this record and run on copies of the two documents outside every repository: the working copies (CRLF; both kinds) and the texts from Git (LF).

| Call | Result |
|---|---|
| `check`, `apply`, `applied`, `close`, on both copies | `edits 21 bad 0` each; the blobs of the table; line ends kept (on the working copies the two lines of DES-MODERNIZATION-004 with a bare LF stay the only ones) |
| `apply` or `close` a second time | exit 1, nothing written |
| `apply` with the second document read-only | exit 1, nothing written, no file left behind |
| `check` on the repository, which writes nothing | `mode check edits 21 bad 0` |

---

## Scope Concerns

1. **REQ-MODERNIZATION-004, criterion 3,** says that after the migration no readable credential remains in any preferences file. BUG-048, AC-7, keeps a leftover that the store does not hold, and the contract now says so. This follows the bug record as approved; the requirement is not edited. It can happen only after an interrupted migration, and then after a later sign-out or with a value that cannot be decrypted (BUG-048, SC-1). *To be decided by the orchestrator:* a dated note in the requirement, or the alternative of SC-1.
2. **The contract's last note** says "not finalized (still `draft`)", while its frontmatter says `approved`. Older than this record, and left alone.
3. **BUG-048, AC-2 (c),** says that the recovery cancels nothing. With the regular schedule "Never", `scheduleRegular()` cancels a `REGULAR` entry that an earlier build left (CNTR-MODERNIZATION-004, Rule 4a). The contract's text allows it; the test of AC-2 (c) should use a positive interval.
4. **CNTR-MODERNIZATION-006, `:47`,** names the workers as the publishers of the state, not the main screen's view model, which publishes the encryption error today. BUG-048 adds the app's start, which replaces that error. The row is incomplete before and after; not edited here. *Recommended:* one clause at the close of BUG-048.
5. **"The only consequence is a one-time re-auth" (`:194-196`)** is untrue after a lost key. It stays: BUG-042, item 2, corrects it with its own change record.

## Not verified

- No code of BUG-048 exists yet; the rules of the new section come from its criteria. Nothing of the app was run.
- That the library leaves the old entries beside the new ones, and that nothing writes the old entries any more, is taken from BUG-048 (read there, not run).
- Line numbers that other documents give for CNTR-MODERNIZATION-003 (DES-MODERNIZATION-014, BUG-042, BUG-048) are those of earlier commits and are not followed up.

## Execution (2026-12-27, before the code of BUG-048)

The orchestrator read the 21 edits against the code and the bug record, confirmed by a search that nothing but the credential store's own class writes the three entries, ran the script (`check`, `apply`, `applied`: `bad 0`) and compared the blobs with the table: `42342081…` for CNTR-MODERNIZATION-003, `29b0a618…` for DES-MODERNIZATION-004. There was no separate review of this record: the plan gates of BUG-048 hold the contract against the plan and the code.

**Ruling 256 (orchestrator), on the Scope Concerns:** (1) A readable old entry whose secret the store does not hold stays, because it can be the only copy; REQ-MODERNIZATION-004 gets a dated note. (2) The contract's last note ("still `draft`") is corrected at the close. (3) The test of AC-2 (c) uses a regular schedule above 0; with "Never", a leftover `REGULAR` entry is cancelled by Rule 4a, and that is right. (4) CNTR-MODERNIZATION-006 gets one clause at the close: the view model and the app's start publish or replace the encryption error. (5) BUG-042, item 2, keeps the sentence on the one-time sign-in.
