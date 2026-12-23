# U-076 mutation log (I5)

Protocol: U-076 plan 4.8 (U-074 AC-15 form: the production change uncommitted; each changed production file saved and
its `sha256sum` recorded first (I4); a write-ahead entry; one injection by `u076_edits.py mutate`; one targeted run;
restore by copying the saved file; the hash shown equal to the saved one; `git status --porcelain -- app/src/main`
listing only this story's files; never present at a gate, a review or a commit).

- `START` `ed66d4b4605d82fa89463165aa9f1fe02ec18f08`
- `SW` `98f9921ecaa4f33d7b1d16e303a5f93327b59aa63f20c671a3f5f4be764e68ea`
- `SB` `591807d2d60f2f829310e1e720c716d7845de27b70ac63203a8234a4f22d43b3`
- `HW` `bc397dda565d19272bb8b651b9103a384bfb32be`
- `HB` `bbb2945f5680ff5cb62c26b649907053cc46913a`
- `PROD_DIFF` `100c1b6f54ac1052e72c8b4afa3ea0d786c7d171`

`$WMS` is `app/src/main/java/com/zegoggles/smssync/scheduler/WorkManagerScheduler.kt`; `$BS` is `BackupScheduler.java`
beside it. The pristine copies are in the story's work folder. The time of an `APPLYING` line is that of the clean check
that passed just before the entry was written.

**Recovery note.** If a session is lost while an entry says `APPLYING` without a `restored` line, nothing else runs until
`$WMS` is restored by `cp` from its pristine copy, or, if that copy is lost, by
`for p in $WMS $BS; do git cat-file --filters $START:$p > $p; done; python -I -X utf8 $TL/u076_edits.py . apply`, then
`git hash-object $WMS $BS` = `HW HB` and `sha256sum` = `SW SB` (tested, 14.5). Never `git checkout` or `git restore`: they
would remove the fix without the re-apply.

Checker: `u076_sets.py` as corrected by ruling 168 (blob `2341f1c460fa7b4f9267c5df568ec20fd5ca3c3f`). Every entry runs
`WorkManagerSchedulerRegularBootTest` (32 cases) and `WorkManagerSchedulerTest` (25 cases) and changes `$WMS` only, whose
`sha256sum` before the injection is `SW`. "Every other case passes" means every other case of both classes.

### M-1 APPLYING 2026-12-23T19:31:37Z

- Injection: `scheduleBootup()`'s `return registerRegular("scheduleBootup", BOOT_BACKUP_DELAY_SECS)` becomes the old
  one-time `REPLACE` block.
- Expected failing set (12): T1, T2, T3, T31 ("after scheduleBootup(): the entry is periodic"); T7, T8, T9 ("after the
  call: the entry is periodic"); T10 ("that item is periodic"); T19, T20, T21, T22 ("returned job"). Every other case passes.
- run_exit: 1 (mutate-exit 0)
- `RESULT id=M-1 new-cases=32 expected-fail=12 observed-fail=12 old=25/25 probe=- mismatches=0 verdict=matches`
- verdict: detected
- restored: 2026-12-23T19:32:38Z sha256-ok diff-hash-ok porcelain-ok

### M-2 APPLYING 2026-12-23T19:32:38Z

- Injection: the `result.addListener(...)` line becomes a comment (the failed `UPDATE` is ignored again).
- Expected failing set (10): T4 to T9 ("after the call: the entry is periodic"); T13, T14, T15 ("the fallback ran and did
  not re-register"); T32 ("the enqueues"). Every other case passes.
- run_exit: 1 (mutate-exit 0)
- `RESULT id=M-2 new-cases=32 expected-fail=10 observed-fail=10 old=25/25 probe=- mismatches=0 verdict=matches`
- verdict: detected
- restored: 2026-12-23T19:33:36Z sha256-ok diff-hash-ok porcelain-ok

### M-3 APPLYING 2026-12-23T19:33:36Z

- Injection: the registration path's `ExistingPeriodicWorkPolicy.UPDATE,` becomes
  `if (initialDelaySecs > 0) ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE else ExistingPeriodicWorkPolicy.UPDATE,`.
- Expected failing set (5): T1, T31 ("id (an in-place UPDATE keeps it)"); T7, T8, T9 ("fallback warnings"). Every other
  case passes.
- run_exit: 1 (mutate-exit 0)
- `RESULT id=M-3 new-cases=32 expected-fail=5 observed-fail=5 old=25/25 probe=- mismatches=0 verdict=matches`
- verdict: detected
- restored: 2026-12-23T19:34:34Z sha256-ok diff-hash-ok porcelain-ok

### M-4 APPLYING 2026-12-23T19:34:34Z

- Injection: the "Never" block of `registerRegular` (six lines) becomes a comment.
- Expected failing set (8): T16 to T21, T22, T23 ("returned job"). Every other case passes.
- run_exit: 1 (mutate-exit 0)
- `RESULT id=M-4 new-cases=32 expected-fail=8 observed-fail=8 old=25/25 probe=- mismatches=0 verdict=matches`
- verdict: detected
- restored: 2026-12-23T19:35:31Z sha256-ok diff-hash-ok porcelain-ok

### M-5 APPLYING 2026-12-23T19:35:31Z

- Injection: the "Never" block's `if (regularSecs <= 0) {` becomes `if (regularSecs < 0) {`.
- Expected failing set (2): T17, T20 ("returned job"). Every other case passes.
- run_exit: 1 (mutate-exit 0)
- `RESULT id=M-5 new-cases=32 expected-fail=2 observed-fail=2 old=25/25 probe=- mismatches=0 verdict=matches`
- verdict: detected
- restored: 2026-12-23T19:36:27Z sha256-ok diff-hash-ok porcelain-ok

### M-6 APPLYING 2026-12-23T19:36:27Z

- Injection: the "Never" block's `cancelRegular()` line is removed.
- Expected failing set (4): T18, T21, T22, T23 ("non-terminal entries under REGULAR"). Every other case passes.
- run_exit: 1 (mutate-exit 0)
- `RESULT id=M-6 new-cases=32 expected-fail=4 observed-fail=4 old=25/25 probe=- mismatches=0 verdict=matches`
- verdict: detected
- restored: 2026-12-23T19:37:22Z sha256-ok diff-hash-ok porcelain-ok

### M-7 APPLYING 2026-12-23T19:37:22Z

- Injection: the fallback's `if (degraded || !autoBackup || regularSecs <= 0) {` becomes `if (false) {`.
- Expected failing set (3): T13, T14, T15 ("periodic entries under REGULAR"). Every other case passes.
- run_exit: 1 (mutate-exit 0)
- `RESULT id=M-7 new-cases=32 expected-fail=3 observed-fail=3 old=25/25 probe=- mismatches=0 verdict=matches`
- verdict: detected
- restored: 2026-12-23T19:38:18Z sha256-ok diff-hash-ok porcelain-ok

### M-8 APPLYING 2026-12-23T19:38:18Z

- Injection: `scheduleBootup()`'s `BOOT_BACKUP_DELAY_SECS` argument becomes `0L`.
- Expected failing set (2): T2, T3 ("initialDelayMillis (the boot delay of a new registration)"). Every other case passes.
- run_exit: 1 (mutate-exit 0)
- `RESULT id=M-8 new-cases=32 expected-fail=2 observed-fail=2 old=25/25 probe=- mismatches=0 verdict=matches`
- verdict: detected
- restored: 2026-12-23T19:39:19Z sha256-ok diff-hash-ok porcelain-ok

### M-9 APPLYING 2026-12-23T19:39:19Z

- Injection: the `retry.addListener({ logFailedReRegistration(...) }, ...)` line becomes a comment (a failed fallback is
  ignored).
- Expected failing set (1): T32 ("failed-fallback warnings"). Every other case passes.
- run_exit: 1 (mutate-exit 0)
- `RESULT id=M-9 new-cases=32 expected-fail=1 observed-fail=1 old=25/25 probe=- mismatches=0 verdict=matches`
- verdict: detected
- restored: 2026-12-23T19:40:17Z sha256-ok diff-hash-ok porcelain-ok

## Summary

Nine injections, nine detected, none undetected or invalid. Every failing set equals table 4.8. The production files are
back at `SW SB`.
