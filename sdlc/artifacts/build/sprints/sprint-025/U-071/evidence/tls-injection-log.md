# U-071 failure injections on the TLS hardening (Amendment A8.4; I7a and I7)

Protocol: U-071 plan 4.M's write-ahead form (entry with clock time, one Edit, one targeted run, restore by copying the pristine file, hash, diff-hash and porcelain check, `restored` line) with the injections of plan A8.4. Repository-relative paths.

- KF: `k9mail-vendored/src/main/java/com/fsck/k9/mail/ssl/DefaultTrustedSocketFactory.java`, blob `2be4e4a21f6b0aa47cb9ad67d64270f6ba3ee8ca` (equal to HEAD's)
- PF: `app/src/main/java/com/zegoggles/smssync/mail/PinnedCertificateSocketFactory.java`, blob `1448bb7d3a9a4544fe1e4df0b526d83aa3befea3` (equal to HEAD's)
- PROD_DIFF (`git diff HEAD -- app/src/main k9mail-vendored | git hash-object --stdin`): `e69de29bb2d1d6434b8b29ae775ad8c2e48c5391` (empty)

Recovery note: If a session is lost while an entry says `APPLYING` and has no `restored` line, nothing else runs until `git hash-object` of KF and PF has been compared with the two blobs and, if one differs, the file has been restored from the work folder's `pristine/`; if that copy is lost, `git cat-file --filters --path=<path> <blob> > <path>`. `git checkout` is never used.

Class set per entry (59 cases, all `PASS` in `I6-cases.txt`): `DefaultTrustedSocketFactoryHandshakeTest` (19), `DefaultTrustedSocketFactoryHardeningTest` (14), `DefaultTrustedSocketFactoryJdkProviderTest` (11), `PinnedCertificateSocketFactoryCreateSocketTest` (15).

Log check (plan-review O-54): the plan's function `lastrun` does not know the names `T-….log`, so after each injection run `net` is given that run's log by its name.

Entries:

### T-1-before APPLYING 2026-12-23T05:57:24Z
- tree: HEAD `ef84f229`, Robolectric 4.15.1, HEAD's TLS tests (before `a8.patch`)
- file: KF; hash before: `2be4e4a21f6b0aa47cb9ad67d64270f6ba3ee8ca`
- edit: `return enabled.toArray(new String[enabled.size()]);` -> `return ordered;` (the protocol floor removed for both factories)
- expected: exactly the 10 cases of A8.4 fail (hardening 4, JDK provider 4, pinned 2), none of the eight old-version refusals

- run_exit: 1 (started 05:57:42Z, 106 s; `net` on `T-1-before.log` by name: `net=ok exit=1`; injected line confirmed before the run; `I7a-T-1-before-cases.txt`)
- cases: 59, the same as at I6
- failed: 10, exactly the ten A8.4 names, all `AssertionErrorWithFacts` (an old version or `SSLv2Hello` found in the enabled list); none of the eight old-version refusals
- passed: 49
- expected: matches
- verdict: the older gap is shown: HEAD's refusal tests do not notice a removed floor
- restored: 2026-12-23T05:59:29Z hash-ok diff-hash-ok porcelain-ok

### T-1-after APPLYING 2026-12-23T06:05:20Z
- tree: HEAD `ef84f229` with the six test files of A8.3 (blobs "after"), Robolectric 4.15.1, after G(7a)
- file: KF; hash before: `2be4e4a21f6b0aa47cb9ad67d64270f6ba3ee8ca`
- edit: `return enabled.toArray(new String[enabled.size()]);` -> `return ordered;` (the same as T-1-before)
- expected: the 18 cases of A8.4's row T-1 fail (handshake 4, hardening 4, JDK provider 4, pinned 6)

- run_exit: 1 (started 06:05:33Z, 34 s; `net` on `T-1-after.log` by name: `net=ok exit=1`; injected line confirmed before the run; `I7a-T-1-after-cases.txt`)
- cases: 59, the same as at I6
- failed: 18, all `AssertionErrorWithFacts`. Handshake: the 4 old-version refusals. Hardening: the 4 named ones. JDK provider: the same 4 as in T-1-before (the table gives the number only). Pinned: the 4 old-version refusals and both `createSocket_…_appliesDefaultFactoryProtocolAndCipherHandling`
- where they fail: the 12 cases that call the helper fail in its check "enabled protocols where the provider enables TLS 1.0 and 1.1 by default"
- passed: 41
- expected: matches
- verdict: DETECTED; the eight old-version refusals notice a removed floor again
- restored: 2026-12-23T06:06:08Z hash-ok diff-hash-ok porcelain-ok
