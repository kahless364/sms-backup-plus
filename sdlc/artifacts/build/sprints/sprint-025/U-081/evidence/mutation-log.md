# U-081: Mutation Log (plan section 4.8)

**Protocol.** Each entry: (1) `clean` prints `clean=yes`. (2) This file gets the `APPLYING` line with the file, its SHA-256, the
edit and the expected failing set, before the edit. (3) One edit; the blob of the edited file equals the plan's. (4) One
run of the same eight test classes; `u081_check.py cases <id>` compares the failing set. (5) `back <file>` at once, from the
pristine copy, whatever the result. (6) The result, the verdict and, last, the restored line with `clean=yes`. No
injection is present at a gate, a review or a commit. The time in an `APPLYING` line is that of the `clean=yes` directly before it.

**Recovery.** An entry with `APPLYING` and no `restored` line: nothing else runs until `back <file>` prints `clean=yes`. If the
pristine copy is lost, write the file from its blob: `git cat-file --filters --path=<path> <blob> > <path>` where I0 or I3
showed a CRLF working copy (the two workers), `git cat-file blob <blob> > <path>` where it showed LF (`WorkerRetry.kt`); then
`clean`. Never `git checkout` or `git restore`: they would remove the fix.

`START` = `f6f88f677dbf8e102ab772d6ac3fe83d40642344`

| File (`app/src/main/java/com/zegoggles/smssync/service/`) | SHA-256 of the working copy at I3 | Blob |
|------|---------|------|
| `BackupWorker.kt` | `b5fbb7f19d713461058ae520ee07e3930931116ddac816a35a5e0886528b2f95` | `e59f4e6dd3293c6f49102c95d4c6c0ef01f201a7` |
| `RestoreWorker.kt` | `a3bf9ab081ad06558ddb084522415afaead35071fc9e41c9743dedae2c5d1322` | `e85596146031b02dabf471fa76d075821ace3616` |
| `WorkerRetry.kt` | `1e4b0ba17635f7f8b45e44d64cb37430d7488234619d55c14855a79ae57bddd5` | `ae5fc6aa8ce74874a9f942ea973640f10f9d42c2` |

### M-R1 APPLYING 2026-12-23T21:29:32Z
- file: `BackupWorker.kt`, sha256 `b5fbb7f19d713461058ae520ee07e3930931116ddac816a35a5e0886528b2f95`
- edit: the old check back at the start of `doWork`
- expected failing set (5): backup `start` @4 and @10, P2@4, `stoppedRun`, backup `cancelledRun`
- run: exit=1
- result: RESULT run=M-R1 cases=77 failed=5 expected=5 matches
- verdict: detected
- restored: 2026-12-23T21:30:35Z clean=yes

### M-R2 APPLYING 2026-12-23T21:30:35Z
- file: `RestoreWorker.kt`, sha256 `a3bf9ab081ad06558ddb084522415afaead35071fc9e41c9743dedae2c5d1322`
- edit: the old check back at the start of `doWork`
- expected failing set (3): restore `start`, P4@4, restore `cancelledRun`
- run: exit=1
- result: RESULT run=M-R2 cases=77 failed=3 expected=3 matches
- verdict: detected
- restored: 2026-12-23T21:31:39Z clean=yes

### M-R3 APPLYING 2026-12-23T21:31:39Z
- file: `BackupWorker.kt`, sha256 `b5fbb7f19d713461058ae520ee07e3930931116ddac816a35a5e0886528b2f95`
- edit: a plain retry at P1
- expected failing set (4): P1@4, P1@64, the cap tests of `BackupWorkerTest` and `BackupWorkerIntegrationTest`
- run: exit=1
- result: RESULT run=M-R3 cases=77 failed=4 expected=4 matches
- verdict: detected
- restored: 2026-12-23T21:32:42Z clean=yes

### M-R4 APPLYING 2026-12-23T21:32:42Z
- file: `BackupWorker.kt`, sha256 `b5fbb7f19d713461058ae520ee07e3930931116ddac816a35a5e0886528b2f95`
- edit: a plain retry at P2
- expected failing set (2): P2@4, P2@64
- run: exit=1
- result: RESULT run=M-R4 cases=77 failed=2 expected=2 matches
- verdict: detected
- restored: 2026-12-23T21:33:43Z clean=yes

### M-R5 APPLYING 2026-12-23T21:33:43Z
- file: `RestoreWorker.kt`, sha256 `a3bf9ab081ad06558ddb084522415afaead35071fc9e41c9743dedae2c5d1322`
- edit: a plain retry at P3
- expected failing set (4): P3@4, P3@64, the cap tests of `RestoreWorkerTest` and `RestoreWorkerIntegrationTest`
- run: exit=1
- result: RESULT run=M-R5 cases=77 failed=4 expected=4 matches
- verdict: detected
- restored: 2026-12-23T21:34:41Z clean=yes

### M-R6 APPLYING 2026-12-23T21:34:41Z
- file: `RestoreWorker.kt`, sha256 `a3bf9ab081ad06558ddb084522415afaead35071fc9e41c9743dedae2c5d1322`
- edit: a plain retry at P4
- expected failing set (2): P4@4, P4@64
- run: exit=1
- result: RESULT run=M-R6 cases=77 failed=2 expected=2 matches
- verdict: detected
- restored: 2026-12-23T21:35:38Z clean=yes

### M-R7 APPLYING 2026-12-23T21:35:38Z
- file: `WorkerRetry.kt`, sha256 `1e4b0ba17635f7f8b45e44d64cb37430d7488234619d55c14855a79ae57bddd5`
- edit: no overflow guard
- expected failing set (4): P1@64, P2@64, P3@64, P4@64
- run: exit=1
- result: RESULT run=M-R7 cases=77 failed=4 expected=4 matches
- verdict: detected
- restored: 2026-12-23T21:36:36Z clean=yes

### M-R8 APPLYING 2026-12-23T21:36:36Z
- file: `WorkerRetry.kt`, sha256 `1e4b0ba17635f7f8b45e44d64cb37430d7488234619d55c14855a79ae57bddd5`
- edit: the delay of the next attempt
- expected failing set (6): W1, W2, W3, W4, `inv3_backoffCap_atAttempt3_doesNotCapYet` in both worker tests
- run: exit=1
- result: RESULT run=M-R8 cases=77 failed=6 expected=6 matches
- verdict: detected
- restored: 2026-12-23T21:37:30Z clean=yes

### M-R9 APPLYING 2026-12-23T21:37:30Z
- file: `WorkerRetry.kt`, sha256 `1e4b0ba17635f7f8b45e44d64cb37430d7488234619d55c14855a79ae57bddd5`
- edit: no log line
- expected failing set (8): P1 to P4, each @4 and @64
- run: exit=1
- result: RESULT run=M-R9 cases=77 failed=8 expected=8 matches
- verdict: detected
- restored: 2026-12-23T21:38:30Z clean=yes

### M-R10 APPLYING 2026-12-23T21:38:30Z
- file: `BackupWorker.kt`, sha256 `b5fbb7f19d713461058ae520ee07e3930931116ddac816a35a5e0886528b2f95`
- edit: the cap before `rethrowIfCancelled`
- expected failing set (1): backup `cancelledRun`
- run: exit=1
- result: RESULT run=M-R10 cases=77 failed=1 expected=1 matches
- verdict: detected
- restored: 2026-12-23T21:39:35Z clean=yes

### M-R11 APPLYING 2026-12-23T21:39:35Z
- file: `RestoreWorker.kt`, sha256 `a3bf9ab081ad06558ddb084522415afaead35071fc9e41c9743dedae2c5d1322`
- edit: the cap before `rethrowIfCancelled`
- expected failing set (1): restore `cancelledRun`
- run: exit=1
- result: RESULT run=M-R11 cases=77 failed=1 expected=1 matches
- verdict: detected
- restored: 2026-12-23T21:40:40Z clean=yes

### M-R12 APPLYING 2026-12-23T21:40:40Z
- file: `WorkerRetry.kt`, sha256 `1e4b0ba17635f7f8b45e44d64cb37430d7488234619d55c14855a79ae57bddd5`
- edit: the delay of the previous attempt
- expected failing set (8): P1@4, P2@4, P3@4, P4@4, the four older cap tests
- run: exit=1
- result: RESULT run=M-R12 cases=77 failed=8 expected=8 matches
- verdict: detected
- restored: 2026-12-23T21:41:42Z clean=yes

### M-R13 APPLYING 2026-12-23T21:41:42Z
- file: `BackupWorker.kt`, sha256 `b5fbb7f19d713461058ae520ee07e3930931116ddac816a35a5e0886528b2f95`
- edit: a start check through the new helper
- expected failing set (8): backup `start` @4, @10 and @64, P1@64, P2@4, P2@64, `stoppedRun`, backup `cancelledRun`
- run: exit=1
- result: RESULT run=M-R13 cases=77 failed=8 expected=8 matches
- verdict: detected
- restored: 2026-12-23T21:42:46Z clean=yes

### M-C1 APPLYING 2026-12-23T21:42:46Z
- file: `BackupWorker.kt`, sha256 `b5fbb7f19d713461058ae520ee07e3930931116ddac816a35a5e0886528b2f95`
- edit: re-run of story U-074: `rethrowIfCancelled` removed from the broad catch of `BackupWorker.doWork`
- expected failing set (5): `stoppedRun`, backup `cancelledRun`, U-074 B1, B2, B6
- run: exit=1
- result: RESULT run=M-C1 cases=77 failed=5 expected=5 matches
- verdict: detected
- restored: 2026-12-23T21:43:51Z clean=yes

### M-C2 APPLYING 2026-12-23T21:43:51Z
- file: `RestoreWorker.kt`, sha256 `a3bf9ab081ad06558ddb084522415afaead35071fc9e41c9743dedae2c5d1322`
- edit: re-run of story U-074: `rethrowIfCancelled` removed from the broad catch of `RestoreWorker.doWork`
- expected failing set (6): restore `cancelledRun`, U-074 R1, R2, R3, R4, R8
- run: exit=1
- result: RESULT run=M-C2 cases=77 failed=6 expected=6 matches
- verdict: detected
- restored: 2026-12-23T21:44:55Z clean=yes

### M-1b APPLYING 2026-12-23T21:44:55Z
- file: `BackupWorker.kt`, sha256 `b5fbb7f19d713461058ae520ee07e3930931116ddac816a35a5e0886528b2f95`
- edit: re-run of story U-067: the backup loop check off
- expected failing set (4): `stoppedRun`, backup `cancelledRun`, the U-067 backup loop test, U-074 B1
- run: exit=1
- result: RESULT run=M-1b cases=77 failed=4 expected=4 matches
- verdict: detected
- restored: 2026-12-23T21:45:59Z clean=yes

### M-2b APPLYING 2026-12-23T21:45:59Z
- file: `RestoreWorker.kt`, sha256 `a3bf9ab081ad06558ddb084522415afaead35071fc9e41c9743dedae2c5d1322`
- edit: re-run of story U-067: the IMAP restore loop check off
- expected failing set (3): restore `cancelledRun`, the U-067 restore loop test, U-074 R1
- run: exit=1
- result: RESULT run=M-2b cases=77 failed=3 expected=3 matches
- verdict: detected
- restored: 2026-12-23T21:47:02Z clean=yes
