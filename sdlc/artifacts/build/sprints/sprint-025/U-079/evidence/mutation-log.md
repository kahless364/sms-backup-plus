# U-079 mutation log

Protocol: U-079 plan 4.8 (story AC-10; story U-070's plan, section I8). The fix is uncommitted. The two files were saved outside
the repository and hashed first. For each injection: clean check; write-ahead `APPLYING` entry with the expected failing set; one
Edit, proven by the blob the plan's table gives; one targeted run of `SmsBinaryColumnTest`; restore by `cp` from the saved copy
directly after the run, before the results are read; clean check (the two hashes, and `git status --porcelain -- app/src/main`
listing only `SmsBackupWindow.java`). No injection is present at a gate, a review or a commit. The time in an `APPLYING` line is
that of the clean check directly before the entry. Repository-relative paths.

- `START` = `50480439d9100969c765666f1f1e279cf7b4766c`
- sha256 of `$WIN` = `app/src/main/java/com/zegoggles/smssync/preferences/SmsBackupWindow.java` (with the fix):
  `db1d3dabdb2634aa7b378c7925b49f371cb8646c95499398377c76d8ae7fb76f`
- sha256 of `$MC` = `app/src/main/java/com/zegoggles/smssync/mail/MessageConverter.java` (unchanged, CRLF in the working tree):
  `e2cfabe9061cf775b6e0f31750aa969dad1047d43007a8c4cea3fe2e5882d726`
- `HW` (`$WIN` with the fix, in the object store) = `5b2679bfc4ee671d630a796b3e8ee6bbc5e0d6ea`

**Recovery note.** If an entry says `APPLYING` and has no `restored` line, nothing else runs until its file is restored with `cp`
from the pristine copy; if that copy is lost, `git cat-file blob <HW> > $WIN` (I0 showed `w/lf`), or
`git cat-file --filters HEAD:$MC > $MC`. Never `git checkout` or `git restore`: they would remove the fix.

**Helper script.** The runs, the restores and the clean checks are made by a script in the work folder. Its restore path was
tested before the first injection (2026-12-23T01:13:14Z to 01:13:17Z) on a scratch repository outside this one with a stand-in for
Gradle: an injection in `$WIN`, one in `$MC`, and a wrong blob (refused without a run); both files were restored each time and
both hashes matched.

`B` is the line `                    return "[BLOB]";` of `$WIN`.

### M-B1 APPLYING 2026-12-23T01:13:23Z
- File `$WIN`, sha256 before `db1d3dabdb2634aa7b378c7925b49f371cb8646c95499398377c76d8ae7fb76f`; clean check before: ok.
- Edit: `B` → `                    throw e;`; blob while applied `1d60f319…`
- Expected failing set (13): the red tests: `ac1` ×2, `ac2` ×4, `ac3a` to `ac3d`, `ac5b`, `ac6`, `p1`.
- restored: 2026-12-23T01:14:13Z sha-exit=0
- run `exit=1`; `RESULT run=M-B1 cases=17 failed=13 expected=13 matches`
- verdict: detected

### M-B2 APPLYING 2026-12-23T01:14:13Z
- File `$WIN`, sha256 before `db1d3dabdb2634aa7b378c7925b49f371cb8646c95499398377c76d8ae7fb76f`; clean check before: ok.
- Edit: `B` → `                    return null;`; blob while applied `fd64e924…`
- Expected failing set (10): `ac1` ×2, `ac2` ×4, `ac3c`, `ac3d`, `ac5b`, `p1`.
- restored: 2026-12-23T01:15:04Z sha-exit=0
- run `exit=1`; `RESULT run=M-B2 cases=17 failed=10 expected=10 matches`
- verdict: detected

### M-B3 APPLYING 2026-12-23T01:15:04Z
- File `$WIN`, sha256 before `db1d3dabdb2634aa7b378c7925b49f371cb8646c95499398377c76d8ae7fb76f`; clean check before: ok.
- Edit: `B` → `                    if (!"body".equals(column)) throw e;` + newline + `B`; blob while applied `7b19f23e…`
- Expected failing set (9): `ac1_binaryAddress`, `ac2_binaryAddress` ×2, `ac3a` to `ac3d`, `ac5b`, `ac6`.
- restored: 2026-12-23T01:15:53Z sha-exit=0
- run `exit=1`; `RESULT run=M-B3 cases=17 failed=9 expected=9 matches`
- verdict: detected

### M-B4 APPLYING 2026-12-23T01:15:53Z
- File `$WIN`, sha256 before `db1d3dabdb2634aa7b378c7925b49f371cb8646c95499398377c76d8ae7fb76f`; clean check before: ok.
- Edit: `B` → `                    if (!"address".equals(column)) throw e;` + newline + `B`; blob while applied `296c4d86…`
- Expected failing set (10): `ac1_binaryBody`, `ac2_binaryBody` ×2, `ac3a` to `ac3d`, `ac5b`, `ac6`, `p1`.
- restored: 2026-12-23T01:16:40Z sha-exit=0
- run `exit=1`; `RESULT run=M-B4 cases=17 failed=10 expected=10 matches`
- verdict: detected

### M-B5 APPLYING 2026-12-23T01:16:40Z
- File `$WIN`, sha256 before `db1d3dabdb2634aa7b378c7925b49f371cb8646c95499398377c76d8ae7fb76f`; clean check before: ok.
- Edit: `                } catch (SQLiteException e) {` → `                } catch (RuntimeException e) {`; blob while applied `1df3536d…`
- Expected failing set (1): `ac7`.
- restored: 2026-12-23T01:17:31Z sha-exit=0
- run `exit=1`; `RESULT run=M-B5 cases=17 failed=1 expected=1 matches`
- verdict: detected

### M-B6 APPLYING 2026-12-23T01:17:31Z
- File `$WIN`, sha256 before `db1d3dabdb2634aa7b378c7925b49f371cb8646c95499398377c76d8ae7fb76f`; clean check before: ok.
- Edit: `                    return index < 0 || row.isNull(index) ? null : row.getString(index);` →
  `                    return index < 0 ? null : row.isNull(index) ? "[BLOB]" : row.getString(index);`; blob while applied `27e994be…`
- Expected failing set (1): `ac5a`.
- restored: 2026-12-23T01:18:19Z sha-exit=0
- run `exit=1`; `RESULT run=M-B6 cases=17 failed=1 expected=1 matches`
- verdict: detected

### M-B7 APPLYING 2026-12-23T01:18:19Z
- File `$MC`, sha256 before `e2cfabe9061cf775b6e0f31750aa969dad1047d43007a8c4cea3fe2e5882d726`; clean check before: ok.
- Edit: `                value = "[BLOB]";` → `                value = "[BINARY]";`; blob while applied `a2acb8f9…`
- Expected failing set (6): `ac1` ×2, `ac3c`, `ac3d`, `ac4` ×2.
- restored: 2026-12-23T01:19:15Z sha-exit=0
- run `exit=1`; `RESULT run=M-B7 cases=17 failed=6 expected=6 matches`
- verdict: detected
