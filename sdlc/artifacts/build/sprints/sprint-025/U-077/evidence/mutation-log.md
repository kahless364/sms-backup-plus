# U-077: Injection Log

`$WORK` is the story's work folder, outside the repository. `$MAN` is `app/src/main/AndroidManifest.xml`.

### J-1 APPLYING 2026-12-23T20:33:05Z

- Change: E-1 backwards. The manifest entry of `SmsBroadcastReceiver` comes back; the class stays deleted.
- HW (blob of the fixed manifest, stored in Git): `c1f18f623687594ded974bed3f499c321c42389b`
- SHA-256 of the fixed manifest: `06fd2be350c55e64c54fb5c675314c9a637085a659a18472629daa7fa77da61c`
- Recovery: No `restored` line below: nothing else runs until `cp $WORK/pristine/AndroidManifest.xml $MAN`, or, if that copy
  is lost, `git cat-file --filters --path=$MAN c1f18f623687594ded974bed3f499c321c42389b > $MAN`. Never `git checkout` or
  `git restore`: they would bring the receiver back.

restored: 2026-12-23T20:34:21Z sha-exit=0

- After the restore: `text fixed` gives `mismatches=0`; the manifest's blob is `c1f18f623687594ded974bed3f499c321c42389b`.
- Applied manifest: blob `4d7576f65807fd4773452a24689bc241e60e9225`, the start blob, as planned.
- Run: `:app:processDebugManifest :app:lintDebug --continue`, `exit=1`, 54 s. The failed task is `:app:lintDebug`; the manifest
  task passes, so the build does not object to an entry without its class at that point.
- Merged manifest: `merged-exit=1` with three `BAD` lines (class, action, six receivers instead of five): `J-1-merged.txt`.
- Lint: one new error, `MissingClass`, severity `Error`, naming the receiver; the 51 baseline entries as before: `J-1-lint.txt`.
- Result: as the plan expects. Lint guards against the entry's return.
- Not tried (ruling 170): whether a unit test would now fail on an entry without its class.
