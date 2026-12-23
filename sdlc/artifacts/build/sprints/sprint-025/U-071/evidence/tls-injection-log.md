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

### T-1 APPLYING 2026-12-23T06:18:59Z
- tree (T-1 to T-4): HEAD `b5bfe97d` (I7a) with I7's build edits, Robolectric 4.18.1, after CK(7)
- file: KF; hash before: `2be4e4a21f6b0aa47cb9ad67d64270f6ba3ee8ca`
- edit: `return enabled.toArray(new String[enabled.size()]);` -> `return ordered;` (the floor removed for both factories)
- expected: the 18 cases of A8.4's row T-1 fail (handshake 4, hardening 4, JDK provider 4, pinned 6)

- run_exit: 1 (started 06:19:21Z, 72 s; `net` on `T-1.log` by name: `net=ok exit=1`; injected line confirmed before the run; `I7-T-1-cases.txt`)
- cases: 59, the same as at I6
- failed: 18, all `AssertionErrorWithFacts`, the same names as in T-1-after
- where they fail: the 12 cases that call the helper now fail in its last check, "the list the default factory works out for such a provider". On 4.15.1 they failed one check earlier, on the socket's enabled list. Reason: under Conscrypt 2.8.0 the factory's static list, worked out from the real provider, holds no old version even without the floor; the helper checks the computed list for exactly this case
- passed: 41
- expected: matches
- verdict: DETECTED
- restored: 2026-12-23T06:20:34Z hash-ok diff-hash-ok porcelain-ok

### T-2 APPLYING 2026-12-23T06:20:50Z
- file: PF; hash before: `1448bb7d3a9a4544fe1e4df0b526d83aa3befea3`
- edit: `DefaultTrustedSocketFactory.hardenSocket(sslSocket);` -> `String[] m = sslSocket.getEnabledProtocols(); DefaultTrustedSocketFactory.hardenSocket(sslSocket); sslSocket.setEnabledProtocols(m);` (the pinned factory's protocols left as the provider has them)
- expected: the 7 cases of A8.4's row T-2 fail (JDK provider 1, pinned 6)

- run_exit: 1 (started 06:21:06Z, 48 s; `net` on `T-2.log` by name: `net=ok exit=1`; injected line confirmed before the run; `I7-T-2-cases.txt`)
- cases: 59, the same as at I6
- failed: 7, all `AssertionErrorWithFacts`. JDK provider: `pinnedAndDefaultFactories_sameProtocolsCiphersAndServerNames_jdkProvider`. Pinned: the 4 old-version refusals and both `createSocket_…_appliesDefaultFactoryProtocolAndCipherHandling`, all six in the helper's check of the socket's enabled list
- passed: 52
- expected: matches
- verdict: DETECTED
- restored: 2026-12-23T06:21:56Z hash-ok diff-hash-ok porcelain-ok

### T-3 APPLYING 2026-12-23T06:21:58Z
- file: PF; hash before: `1448bb7d3a9a4544fe1e4df0b526d83aa3befea3`
- edit: `if (socket == null) ` put in front of the lines `DefaultTrustedSocketFactory.hardenSocket(sslSocket);` and `DefaultTrustedSocketFactory.setSniHost(…` (the pinned handling on the direct shape only)
- expected: the 8 cases of A8.4's row T-3 fail (hardening 1, JDK provider 2, pinned 5)

- run_exit: 1 (started 06:22:16Z, 49 s; `net` on `T-3.log` by name: `net=ok exit=1`; injected lines confirmed before the run; `I7-T-3-cases.txt`)
- cases: 59, the same as at I6
- failed: 8, all assertions (6 `AssertionErrorWithFacts`, 2 `java.lang.AssertionError` from `fail(…)`). Hardening: `pinnedFactory_createSocket_enabledCipherSuites_areExactlyTheAllowedList_bothShapes`. JDK provider: `pinnedAndDefaultFactories_sameProtocolsCiphersAndServerNames_jdkProvider`, `pinnedFactory_createSocket_enabledCipherSuites_areExactlyTheAllowedList_bothShapes_jdkProvider`. Pinned: `createSocket_layered_…` and the 4 STARTTLS refusals; the two pruned-suite ones because the handshake completed with the pruned suite
- passed: 51
- expected: matches
- verdict: DETECTED
- restored: 2026-12-23T06:23:06Z hash-ok diff-hash-ok porcelain-ok

### T-4 APPLYING 2026-12-23T06:23:09Z
- file: KF; hash before: `2be4e4a21f6b0aa47cb9ad67d64270f6ba3ee8ca`
- edit: in `createSocket`, the line `hardenSocket(sslSocket);` deleted (the default factory's hardening step removed)
- expected: the 17 cases of A8.4's row T-4 fail (handshake 8, hardening 3, JDK provider 4, pinned 2)

- run_exit: 1 (started 06:23:26Z, 44 s; `net` on `T-4.log` by name: `net=ok exit=1`; the deleted line confirmed before the run; `I7-T-4-cases.txt`)
- cases: 59, the same as at I6
- failed: 17, all assertions (12 `AssertionErrorWithFacts`, 1 `ComparisonFailureWithFacts`, 4 `java.lang.AssertionError` from `fail(…)`). Handshake: the 4 old-version and the 4 pruned-suite refusals (the latter because the handshake completed with the pruned suite). Hardening: `createSocket_enabledCipherSuites_…`, `createSocket_enabledProtocols_…`, `createSocket_legacyProtocols_…`. JDK provider: `createSocket_enabledCipherSuites_…`, `createSocket_enabledProtocols_…`, `pinnedAndDefaultFactories_…`, `pinnedFactory_createSocket_implicit_…`. Pinned: both `createSocket_…_appliesDefaultFactoryProtocolAndCipherHandling`
- passed: 42
- expected: matches
- verdict: DETECTED
- restored: 2026-12-23T06:24:11Z hash-ok diff-hash-ok porcelain-ok

## Summary

| Entry | Robolectric | Must fail | Failed | By name | Verdict |
|-------|-------------|-----------|--------|---------|---------|
| T-1-before | 4.15.1, HEAD's tests | 10 | 10 | all ten | matches |
| T-1-after | 4.15.1, edited tests | 18 | 18 | 14 named; JDK provider 4 by number | matches |
| T-1 | 4.18.1 | 18 | 18 | the same names as T-1-after | matches |
| T-2 | 4.18.1 | 7 | 7 | all seven | matches |
| T-3 | 4.18.1 | 8 | 8 | 6 named; JDK provider 2 by number | matches |
| T-4 | 4.18.1 | 17 | 17 | 10 named; hardening 3 and JDK provider 4 by number | matches |

"By number": the plan's table gives only the count for that class. Every failure is an assertion, none an error. Six entries, six `restored` lines. Each of the 12 cases that I7a changed fails under at least one of T-1 to T-4:

| Changed cases | Made to fail by |
|---------------|-----------------|
| Handshake, the 4 old-version refusals | T-1, T-4 |
| Hardening, `createSocket_enabledProtocols_…` and `createSocket_legacyProtocols_…` | T-1, T-4 |
| Pinned, the 2 old-version refusals on implicit TLS | T-1, T-2 |
| Pinned, the 2 old-version refusals on STARTTLS | T-1, T-2, T-3 |
| Pinned, `createSocket_implicit_…` | T-1, T-2, T-4 |
| Pinned, `createSocket_layered_…` | T-1, T-2, T-3, T-4 |
