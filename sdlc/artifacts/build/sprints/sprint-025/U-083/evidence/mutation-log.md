# U-083: Mutation Log (plan steps I3 and I4, table 4.8)

**Protocol.** One call of `inj <id>` (plan, block 4.0) per injection, in the order of table 4.8; `nxt` prints the next id. Each call: (1) `clean` must print
`clean=yes`. (2) The `APPLYING` heading with the file and its SHA-256 is written before the edit; the edit and the expected failing set are the row of table 4.8.
(3) The tool applies one edit and checks the blob of the edited file. (4) One Gradle run of the row's test classes. (5) `back <file>` at once, from the pristine copy,
whatever the result. (6) The result, the verdict and, last, the restored line with `clean=yes`. No injection is present at a gate, a review or a commit.

**Recovery.** An entry with `APPLYING` and no `restored … clean=yes` line: nothing else runs until `back <file>` prints `clean=yes`. If the pristine copy is lost:
`git cat-file --filters --path=<path> <blob> > <path>` (on this machine the working copies are CRLF; the plain `git cat-file blob` form writes LF, and `clean` then
says NO although the blob is right), then `clean`. Never `git checkout` or `git restore`: they would remove the change.

`START` = `162bdb116edbf59fe2c709ed6f504a5d0853085f`

| File (under `app/src/main/java/com/zegoggles/smssync/`) | SHA-256 of the working copy at I3 | Blob |
|------|---------|------|
| `App.java` | `3f9f3decd90f8b12f8ac5f11aa896475a7f1140072a50dcf39689e396e8ea4aa` | `fdad0ea2dabab19d5a464815c9ece6dad90110ef` |
| `scheduler/BackupScheduler.java` | `0ff4988aef8aa10b215b2ce3876ca3d67a1aca46ab6ce3e7ad51841d98e49d5b` | `fc0f2472d4b521d6e399370d7f4d357f820da5bf` |
| `scheduler/WorkManagerScheduler.kt` | `34676138bd1f823cfc48ccf1efb3d8e30e0ef05909d059f1f80596c522877fbf` | `352de240704597caf7ea55f7667bda053d0708e8` |
| `service/BackupWorker.kt` | `0c745a90af051b66816911d4f6ed54704171028c53080f5368dd7eff9e29e537` | `ced4ea5341d4608f2ab945f770ec76e10c553c28` |

### M-A1 APPLYING 2026-12-23T23:12:02Z
- file: app/src/main/java/com/zegoggles/smssync/scheduler/WorkManagerScheduler.kt, sha256 34676138bd1f823cfc48ccf1efb3d8e30e0ef05909d059f1f80596c522877fbf
- edit and expected failing set: plan, row M-A1 of table 4.8
- run: exit=1
- result: RESULT run=M-A1 cases=37 failed=5 expected=5 matches
- verdict: detected
- restored: 2026-12-23T23:12:44Z clean=yes

### M-A2 APPLYING 2026-12-23T23:12:51Z
- file: app/src/main/java/com/zegoggles/smssync/scheduler/WorkManagerScheduler.kt, sha256 34676138bd1f823cfc48ccf1efb3d8e30e0ef05909d059f1f80596c522877fbf
- edit and expected failing set: plan, row M-A2 of table 4.8
- run: exit=1
- result: RESULT run=M-A2 cases=37 failed=3 expected=3 matches
- verdict: detected
- restored: 2026-12-23T23:13:32Z clean=yes

### M-A3 APPLYING 2026-12-23T23:13:38Z
- file: app/src/main/java/com/zegoggles/smssync/scheduler/WorkManagerScheduler.kt, sha256 34676138bd1f823cfc48ccf1efb3d8e30e0ef05909d059f1f80596c522877fbf
- edit and expected failing set: plan, row M-A3 of table 4.8
- run: exit=1
- result: RESULT run=M-A3 cases=37 failed=3 expected=3 matches
- verdict: detected
- restored: 2026-12-23T23:14:26Z clean=yes

### M-A4 APPLYING 2026-12-23T23:14:32Z
- file: app/src/main/java/com/zegoggles/smssync/scheduler/WorkManagerScheduler.kt, sha256 34676138bd1f823cfc48ccf1efb3d8e30e0ef05909d059f1f80596c522877fbf
- edit and expected failing set: plan, row M-A4 of table 4.8
- run: exit=1
- result: RESULT run=M-A4 cases=37 failed=3 expected=3 matches
- verdict: detected
- restored: 2026-12-23T23:15:19Z clean=yes

### M-A5 APPLYING 2026-12-23T23:15:26Z
- file: app/src/main/java/com/zegoggles/smssync/scheduler/WorkManagerScheduler.kt, sha256 34676138bd1f823cfc48ccf1efb3d8e30e0ef05909d059f1f80596c522877fbf
- edit and expected failing set: plan, row M-A5 of table 4.8
- run: exit=1
- result: RESULT run=M-A5 cases=37 failed=3 expected=3 matches
- verdict: detected
- restored: 2026-12-23T23:16:10Z clean=yes

### M-A6 APPLYING 2026-12-23T23:16:16Z
- file: app/src/main/java/com/zegoggles/smssync/App.java, sha256 3f9f3decd90f8b12f8ac5f11aa896475a7f1140072a50dcf39689e396e8ea4aa
- edit and expected failing set: plan, row M-A6 of table 4.8
- run: exit=1
- result: RESULT run=M-A6 cases=37 failed=1 expected=1 matches
- verdict: detected
- restored: 2026-12-23T23:17:04Z clean=yes

### M-A7 APPLYING 2026-12-23T23:17:11Z
- file: app/src/main/java/com/zegoggles/smssync/App.java, sha256 3f9f3decd90f8b12f8ac5f11aa896475a7f1140072a50dcf39689e396e8ea4aa
- edit and expected failing set: plan, row M-A7 of table 4.8
- run: exit=1
- result: RESULT run=M-A7 cases=37 failed=3 expected=3 matches
- verdict: detected
- restored: 2026-12-23T23:17:58Z clean=yes

### M-A8 APPLYING 2026-12-23T23:18:04Z
- file: app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt, sha256 0c745a90af051b66816911d4f6ed54704171028c53080f5368dd7eff9e29e537
- edit and expected failing set: plan, row M-A8 of table 4.8
- run: exit=1
- result: RESULT run=M-A8 cases=37 failed=6 expected=6 matches
- verdict: detected
- restored: 2026-12-23T23:18:52Z clean=yes

### M-A9 APPLYING 2026-12-23T23:18:59Z
- file: app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt, sha256 0c745a90af051b66816911d4f6ed54704171028c53080f5368dd7eff9e29e537
- edit and expected failing set: plan, row M-A9 of table 4.8
- run: exit=1
- result: RESULT run=M-A9 cases=37 failed=3 expected=3 matches
- verdict: detected
- restored: 2026-12-23T23:19:41Z clean=yes

### M-A10 APPLYING 2026-12-23T23:19:48Z
- file: app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt, sha256 0c745a90af051b66816911d4f6ed54704171028c53080f5368dd7eff9e29e537
- edit and expected failing set: plan, row M-A10 of table 4.8
- run: exit=1
- result: RESULT run=M-A10 cases=37 failed=11 expected=11 matches
- verdict: detected
- restored: 2026-12-23T23:20:29Z clean=yes

### M-A11 APPLYING 2026-12-23T23:20:37Z
- file: app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt, sha256 0c745a90af051b66816911d4f6ed54704171028c53080f5368dd7eff9e29e537
- edit and expected failing set: plan, row M-A11 of table 4.8
- run: exit=1
- result: RESULT run=M-A11 cases=37 failed=6 expected=6 matches
- verdict: detected
- restored: 2026-12-23T23:21:19Z clean=yes

### M-A12 APPLYING 2026-12-23T23:21:26Z
- file: app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt, sha256 0c745a90af051b66816911d4f6ed54704171028c53080f5368dd7eff9e29e537
- edit and expected failing set: plan, row M-A12 of table 4.8
- run: exit=1
- result: RESULT run=M-A12 cases=37 failed=8 expected=8 matches
- verdict: detected
- restored: 2026-12-23T23:22:09Z clean=yes

### M-A13 APPLYING 2026-12-23T23:22:17Z
- file: app/src/main/java/com/zegoggles/smssync/scheduler/WorkManagerScheduler.kt, sha256 34676138bd1f823cfc48ccf1efb3d8e30e0ef05909d059f1f80596c522877fbf
- edit and expected failing set: plan, row M-A13 of table 4.8
- run: exit=1
- result: RESULT run=M-A13 cases=37 failed=1 expected=1 matches
- verdict: detected
- restored: 2026-12-23T23:23:02Z clean=yes

### M-A14 APPLYING 2026-12-23T23:23:09Z
- file: app/src/main/java/com/zegoggles/smssync/scheduler/WorkManagerScheduler.kt, sha256 34676138bd1f823cfc48ccf1efb3d8e30e0ef05909d059f1f80596c522877fbf
- edit and expected failing set: plan, row M-A14 of table 4.8
- run: exit=1
- result: RESULT run=M-A14 cases=37 failed=2 expected=2 matches
- verdict: detected
- restored: 2026-12-23T23:23:56Z clean=yes

### M-A15 APPLYING 2026-12-23T23:24:03Z
- file: app/src/main/java/com/zegoggles/smssync/scheduler/WorkManagerScheduler.kt, sha256 34676138bd1f823cfc48ccf1efb3d8e30e0ef05909d059f1f80596c522877fbf
- edit and expected failing set: plan, row M-A15 of table 4.8
- run: exit=1
- result: RESULT run=M-A15 cases=37 failed=1 expected=1 matches
- verdict: detected
- restored: 2026-12-23T23:24:50Z clean=yes

### M-A29 APPLYING 2026-12-23T23:24:58Z
- file: app/src/main/java/com/zegoggles/smssync/scheduler/WorkManagerScheduler.kt, sha256 34676138bd1f823cfc48ccf1efb3d8e30e0ef05909d059f1f80596c522877fbf
- edit and expected failing set: plan, row M-A29 of table 4.8
- run: exit=1
- result: RESULT run=M-A29 cases=37 failed=1 expected=1 matches
- verdict: detected
- restored: 2026-12-23T23:26:03Z clean=yes

### M-A30 APPLYING 2026-12-23T23:26:10Z
- file: app/src/main/java/com/zegoggles/smssync/scheduler/WorkManagerScheduler.kt, sha256 34676138bd1f823cfc48ccf1efb3d8e30e0ef05909d059f1f80596c522877fbf
- edit and expected failing set: plan, row M-A30 of table 4.8
- run: exit=1
- result: RESULT run=M-A30 cases=37 failed=1 expected=1 matches
- verdict: detected
- restored: 2026-12-23T23:27:15Z clean=yes

### M-A18 APPLYING 2026-12-23T23:27:23Z
- file: app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt, sha256 0c745a90af051b66816911d4f6ed54704171028c53080f5368dd7eff9e29e537
- edit and expected failing set: plan, row M-A18 of table 4.8
- run: exit=1
- result: RESULT run=M-A18 cases=37 failed=3 expected=3 matches
- verdict: detected
- restored: 2026-12-23T23:28:08Z clean=yes

### M-A19 APPLYING 2026-12-23T23:28:17Z
- file: app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt, sha256 0c745a90af051b66816911d4f6ed54704171028c53080f5368dd7eff9e29e537
- edit and expected failing set: plan, row M-A19 of table 4.8
- run: exit=1
- result: RESULT run=M-A19 cases=37 failed=2 expected=2 matches
- verdict: detected
- restored: 2026-12-23T23:29:03Z clean=yes

### M-A20 APPLYING 2026-12-23T23:29:11Z
- file: app/src/main/java/com/zegoggles/smssync/App.java, sha256 3f9f3decd90f8b12f8ac5f11aa896475a7f1140072a50dcf39689e396e8ea4aa
- edit and expected failing set: plan, row M-A20 of table 4.8
- run: exit=1
- result: RESULT run=M-A20 cases=37 failed=1 expected=1 matches
- verdict: detected
- restored: 2026-12-23T23:29:57Z clean=yes

### M-A16 APPLYING 2026-12-23T23:30:05Z
- file: app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt, sha256 0c745a90af051b66816911d4f6ed54704171028c53080f5368dd7eff9e29e537
- edit and expected failing set: plan, row M-A16 of table 4.8
- run: exit=1
- result: RESULT run=M-A16 cases=31 failed=14 expected=14 matches
- verdict: detected
- restored: 2026-12-23T23:30:53Z clean=yes

### M-A17 APPLYING 2026-12-23T23:31:01Z
- file: app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt, sha256 0c745a90af051b66816911d4f6ed54704171028c53080f5368dd7eff9e29e537
- edit and expected failing set: plan, row M-A17 of table 4.8
- run: exit=1
- result: RESULT run=M-A17 cases=12 failed=2 expected=2 matches
- verdict: detected
- restored: 2026-12-23T23:31:44Z clean=yes

### M-A21 APPLYING 2026-12-23T23:31:53Z
- file: app/src/main/java/com/zegoggles/smssync/scheduler/WorkManagerScheduler.kt, sha256 34676138bd1f823cfc48ccf1efb3d8e30e0ef05909d059f1f80596c522877fbf
- edit and expected failing set: plan, row M-A21 of table 4.8
- run: exit=1
- result: RESULT run=M-A21 cases=78 failed=5 expected=5 matches
- verdict: detected
- restored: 2026-12-23T23:32:49Z clean=yes

### M-A25 APPLYING 2026-12-23T23:32:59Z
- file: app/src/main/java/com/zegoggles/smssync/scheduler/WorkManagerScheduler.kt, sha256 34676138bd1f823cfc48ccf1efb3d8e30e0ef05909d059f1f80596c522877fbf
- edit and expected failing set: plan, row M-A25 of table 4.8
- run: exit=1
- result: RESULT run=M-A25 cases=46 failed=2 expected=2 matches
- verdict: detected
- restored: 2026-12-23T23:33:52Z clean=yes

### M-A26 APPLYING 2026-12-23T23:34:01Z
- file: app/src/main/java/com/zegoggles/smssync/scheduler/WorkManagerScheduler.kt, sha256 34676138bd1f823cfc48ccf1efb3d8e30e0ef05909d059f1f80596c522877fbf
- edit and expected failing set: plan, row M-A26 of table 4.8
- run: exit=1
- result: RESULT run=M-A26 cases=46 failed=3 expected=3 matches
- verdict: detected
- restored: 2026-12-23T23:34:52Z clean=yes

### M-A27 APPLYING 2026-12-23T23:35:01Z
- file: app/src/main/java/com/zegoggles/smssync/scheduler/WorkManagerScheduler.kt, sha256 34676138bd1f823cfc48ccf1efb3d8e30e0ef05909d059f1f80596c522877fbf
- edit and expected failing set: plan, row M-A27 of table 4.8
- run: exit=1
- result: RESULT run=M-A27 cases=46 failed=2 expected=2 matches
- verdict: detected
- restored: 2026-12-23T23:36:03Z clean=yes

### M-A28 APPLYING 2026-12-23T23:36:13Z
- file: app/src/main/java/com/zegoggles/smssync/scheduler/WorkManagerScheduler.kt, sha256 34676138bd1f823cfc48ccf1efb3d8e30e0ef05909d059f1f80596c522877fbf
- edit and expected failing set: plan, row M-A28 of table 4.8
- run: exit=1
- result: RESULT run=M-A28 cases=46 failed=1 expected=1 matches
- verdict: detected
- restored: 2026-12-23T23:37:05Z clean=yes

### M-A22 APPLYING 2026-12-23T23:37:15Z
- file: app/src/main/java/com/zegoggles/smssync/scheduler/WorkManagerScheduler.kt, sha256 34676138bd1f823cfc48ccf1efb3d8e30e0ef05909d059f1f80596c522877fbf
- edit and expected failing set: plan, row M-A22 of table 4.8
- run: exit=1
- result: RESULT run=M-A22 cases=78 failed=3 expected=3 matches
- verdict: detected
- restored: 2026-12-23T23:38:06Z clean=yes

### M-A23 APPLYING 2026-12-23T23:38:15Z
- file: app/src/main/java/com/zegoggles/smssync/scheduler/WorkManagerScheduler.kt, sha256 34676138bd1f823cfc48ccf1efb3d8e30e0ef05909d059f1f80596c522877fbf
- edit and expected failing set: plan, row M-A23 of table 4.8
- run: exit=1
- result: RESULT run=M-A23 cases=78 failed=2 expected=2 matches
- verdict: detected
- restored: 2026-12-23T23:39:05Z clean=yes

### M-A24 APPLYING 2026-12-23T23:39:16Z
- file: app/src/main/java/com/zegoggles/smssync/scheduler/WorkManagerScheduler.kt, sha256 34676138bd1f823cfc48ccf1efb3d8e30e0ef05909d059f1f80596c522877fbf
- edit and expected failing set: plan, row M-A24 of table 4.8
- run: exit=1
- result: RESULT run=M-A24 cases=78 failed=1 expected=1 matches
- verdict: detected
- restored: 2026-12-23T23:40:01Z clean=yes

### M-A31 APPLYING 2026-12-24T00:08:14Z
- file: app/src/main/java/com/zegoggles/smssync/scheduler/WorkManagerScheduler.kt, sha256 34676138bd1f823cfc48ccf1efb3d8e30e0ef05909d059f1f80596c522877fbf
- edit and expected failing set: plan, row M-A31 of table 4.8
- run: exit=1
- result: RESULT run=M-A31 cases=3 failed=3 expected=3 matches
- verdict: detected
- restored: 2026-12-24T00:08:50Z clean=yes
