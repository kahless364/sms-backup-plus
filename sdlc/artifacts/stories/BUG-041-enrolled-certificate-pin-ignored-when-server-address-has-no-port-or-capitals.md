---
type: bug
status: ready
artifact_type: bug
severity: medium
priority: medium
complexity: medium
parallel_eligible: true
iteration: 1
requirements: []
design_docs: []
integration_contracts: []
dependencies: []
related_items: []
platforms: []
tags: []
id: BUG-041
title: An enrolled certificate pin is ignored when the server address has no port or has capital letters, and a mistyped address puts the password into the device log
domain: build
origin: code-review
updated_at: '2026-12-23T19:13:01.824Z'
---

# BUG-041: An enrolled certificate pin is ignored when the server address has no port or has capital letters, and a mistyped address puts the password into the device log

## Description

From the security review of story U-072 (findings SR-1, SR-7 and SR-8), which read code and reproduced nothing. This record read the code again and **also ran nothing**. Both items are older than U-072, which changed no app code. Line numbers are those of HEAD (`26785e49`). In the paths below, `…` stands for `app/src/main/java/com/zegoggles/smssync` and `k9…` for `k9mail-vendored/src/main/java/com/fsck/k9/mail`. `mail.example.org` is a made-up example name.

### Item 1: the settings screen says "pinned", the connection does not use the pin (SR-1)

**Read from the code: three parsers for one address.** The address is used as typed; nothing trims or checks it when it is saved (`res/xml/preferences.xml:21-27`; `…/activity/fragments/AdvancedSettings.java` sets no listener on it).

| Step | Place | Host | Port if none is typed |
|------|-------|------|-----------------------|
| Enrolment | `…/activity/fragments/PinCertificateEnrollmentFlow.java:121-122`, `:186-230`, `:449` | Text before the last colon, or up to `]`; stored in lower case | 993, also if the port cannot be read |
| Display and "Remove" | `…/activity/fragments/AdvancedSettings.java:415-421`, `:497-504` | The same functions, lower case | 993 |
| Choice of the socket factory | `…/di/MailModule.kt:83-89`, with Android's `Uri` | **As typed** | **-1** |
| The connection itself | `k9…/store/imap/ImapStoreUriDecoder.java:42-79`, with `java.net.URI` | As typed | 993 for TLS; **143 for STARTTLS and "None"** |

The key is `host:port` with no normalisation of its own (`…/mail/PinnedCertStore.java:134-136`). If the lookup finds no key, the policy is `SYSTEM_VALIDATED` (`:124-128`). Nothing reports that a pin exists under another form.

**Inputs and keys** (derived by reading, connection security TLS unless stated):

| # | Address as typed | Key stored and shown | Key looked up | Same? | Result |
|---|------------------|----------------------|---------------|-------|--------|
| 1 | `mail.example.org:993` | `mail.example.org:993` | `mail.example.org:993` | Yes | Pin used |
| 2 | `mail.example.org` | `mail.example.org:993` | `mail.example.org:-1` | **No** | **Shown as pinned; pin ignored** |
| 3 | `Mail.example.org:993` | `mail.example.org:993` | `Mail.example.org:993` | **No** | **Shown as pinned; pin ignored** |
| 4 | `mail.example.org:` (colon, no number) | `mail.example.org:993` | `mail.example.org:-1` | **No** | **Shown as pinned; pin ignored** |
| 5 | `mail.example.org.:993` (trailing dot) | `mail.example.org.:993` | the same | Yes | Pin used, but separate from the pin of row 1 |
| 6 | `[::1]:993` | `[::1]:993` | the same | Yes | Pin used |
| 7 | `[::1]`, or `[2001:DB8::1]:993` | `[::1]:993`, `[2001:db8::1]:993` | `[::1]:-1`, `[2001:DB8::1]:993` | **No** | **Shown as pinned; pin ignored** |
| 8 | `mail.example.org:993` with a space at the end | `mail.example.org:993` | host `mail.example.org:993` plus the space, port -1 | **No** | Shown as pinned; no connection at all, and item 2 |
| 9 | With a scheme in front, or an IPv6 address without brackets | Not a usable host | Not a usable host | – | Enrolment should fail to fetch a certificate, and backup cannot connect |
| 10 | `mail.example.org`, STARTTLS | `mail.example.org:993` | `mail.example.org:-1` | **No** | Pinned is the certificate of port 993; the connection goes to port 143 |

**What the user sees (read):** in rows 2, 3, 4 and 7 the summary "Relaxed validation active — pinned certificate for …" and the entry "Remove pinned certificate". What then happens depends on the server:

- **Certificate from a public authority:** backups succeed with the normal check. Nothing shows that the pin is not used.
- **Self-signed or private certificate**, the case the setting is offered for (`res/values/strings.xml:95`): the normal check rejects it and no backup succeeds, although the screen says "pinned". The connection fails closed.

**Can a stored pin match later by accident?** Not for another host: enrolment stores the typed host in lower case, and the lookup compares the whole key. It can **begin to match later** when the user completes the address, for example from row 2 to row 1. That is the right server, but the pin may be old by then. A public certificate that was renewed in the meantime no longer equals the pinned one, and backups then stop until it is pinned again (`…/mail/PinnedCertificateSocketFactory.java:152-163`). The same would happen on the day a fix takes effect (question Q-1).

**When the user edits the address (read):** the stored pin stays under its old key. "Remove" reaches only the key of the current address, so a pin of a former address stays in the file and works again if that address is typed again. The display is refreshed in `onResume` and after an enrolment or removal only (`AdvancedSettings.java:430`, `:455`, `:422`). **Inferred:** right after an edit it still shows the state of the old address.

**Also read:**

- **The display does not look at the connection security (first half of SR-7).** With "None" the connection is a plain socket, no certificate is involved (`k9…/store/imap/ImapConnection.java:208-212`; `ImapStoreUriDecoder.java:62-64`), and the screen still says "pinned".
- **With the Google sign-in** the connection always uses the app's fixed default address (`…/preferences/AuthPreferences.java:248-255`), while the display reads the typed one.
- **A server that offers only STARTTLS cannot be enrolled (inferred):** enrolment always opens a direct TLS connection (`PinCertificateEnrollmentFlow.java:346-351`).

**Security meaning.** To use the gap, an attacker must stand between the phone and the server **and** hold a certificate for that host name that the phone trusts, for example one issued wrongly by a public authority or by an authority added to the phone. A pin is meant to stop exactly that. Without it the connection is still an ordinary verified TLS connection: `DefaultTrustedSocketFactory` checks the authority and the host name (`k9…/ssl/TrustManagerFactory.java:76-77`). So this is a lost second protection and a false display, not an open connection.

### Item 2: an address the code cannot use puts the whole connection string into the device log (SR-8, wider than reported)

**What the string holds (read):** the scheme, the sign-in kind, the account name, the **password** and the address (`AuthPreferences.java:78`, `:281-290`). Account name and password are URL-encoded twice. That is not encryption; anyone can undo it.

**Two ways into an exception (read):**

- **(a) An address without a host,** for example `:993`: `MailModule.kt:81` puts the string into its own message. This is the way SR-8 names.
- **(b) An address `java.net.URI` rejects, for example one with a space in it (row 8 of the table).** The check at `MailModule.kt:80` accepts it, because Android's `Uri` finds a host. Then `java.net.URI` throws `URISyntaxException`, whose message ends with the whole input (platform source, level 36, `java/net/URISyntaxException.java:123-133`). It is passed on as the cause of the cause (`ImapStoreUriDecoder.java:43-47`; `k9…/store/imap/ImapStore.java:80-84`; `…/mail/transport/K9MailTransport.java:120-125`). **The review does not name this way. It needs only a stray space, which some keyboards add.**

**Where it ends up (read):**

| Place | Reached? |
|-------|----------|
| Device log (logcat) | **Yes.** `…/service/BackupWorker.kt:170` and `…/service/RestoreWorker.kt:196` log the exception with all its causes. The run is then retried, so it is written again on later attempts. `BackupWorker.kt:286`, which SR-8 names, is reached after the transport exists and does not carry this case |
| The app's own log file | No. The only writer is `…/receiver/SmsBroadcastReceiver.java:89`, with a fixed text |
| Screen | No. The screen shows a generic error built by `…/activity/MainViewModel.kt:249-251`, not the worker's exception |
| Notification, WorkManager's stored result | No. A `MailException` gives a retry without data (`BackupWorker.kt:171`) |

**Who can read it (platform knowledge, not checked here):** the device log is open to the app itself, to a computer connected by USB debugging, to system apps, and it is part of a bug report the owner sends. Other ordinary apps cannot read it.

**Why SR-8 is an item and SR-7 is not.** SR-8 is a fault of its own with its own criterion, and it starts from the same cause: the address is not checked. Of SR-7, the false display belongs to item 1. The rest (should "None" stay, should it warn) is the owner's decision, Q-3; the wrong comment is a note below.

## Advice for the owner until this is fixed

**Enter the server address in small letters, with its port and without spaces, for example `mail.example.org:993`.** The code confirms the review's advice (row 1). After changing the address, leave the server settings, open them again and check that they still say "pinned"; if backups then fail, pin the certificate again, because the stored one may be out of date. With STARTTLS or "None" the advice does not give a working pin.

## Steps to Reproduce

Derived from the code. **None was run.**

**Item 1:**

1. In the server settings choose TLS and enter the address of a server with a self-signed certificate, without a port.
2. Choose "Pin server certificate" and confirm. The screen says "pinned".
3. Start a backup. Expected from the code: the connection is refused as untrusted. With the port added to the address, it works.

**Item 2** (use a test account with a throw-away password):

1. Enter a password, and an address with a space at the end.
2. Start a backup and read the device log for "MailException — retrying" and its causes.

## Expected Behavior

1. A pin applies to the server it was made for, however the address is written, and the screen says "pinned" only when the connection uses the pin.
2. No log line and no exception text holds the account name or the password.

## Actual Behavior

1. For the forms in the table the pin is stored and shown, but not used.
2. The whole connection string is written to the device log.

## Evidence

- `sdlc/artifacts/build/sprints/sprint-025/U-072/review-security.md`, SR-1, SR-7, SR-8 and section 1 (uncommitted when this was written).
- Code at HEAD, lines as named above. Platform source, level 36: `android/net/Uri.java:1121-1178` (host and port) and `java/net/URI.java:3177-3240` (a space is refused). Level 34 has the same port rule at the same lines.
- **The rule is written down.** CNTR-MODERNIZATION-002 "Key format (normative)", lines 124-130: the host in lower case, the port always explicit, and a pin is found "whether the saved `SERVER_ADDRESS` carried an explicit port or not"; also Validation Rule 4, line 238. Story U-009, lines 350-351, says the same. REQ-MODERNIZATION-002, AC-4, asks for a pin keyed to host and port.
- **But the example in CNTR-MODERNIZATION-001, lines 232-237, shows the faulty lookup** (host and port straight from the parsed address). U-008's code review passed it (`U-008/review-code.md:63`).

**Tests (read):**

| Test | What it covers |
|------|----------------|
| `PinnedCertStoreTest` | Store, read, remove, two separate keys; always lower case with a port |
| `AdvancedSettingsServerTest`, `parseHost_*` and `parsePort_*` | The enrolment parser, including no port |
| `AdvancedSettingsServerTest.u034_trustClickListener_storesCert` | Storing after "Trust" |
| `BackupImapStoreTest`, `K9MailTransportTest` | `isValidUri`, and the masked form for logging |

**Missing:** no test names `MailModule`; the worker tests supply their own transport factory. So nothing takes a pin through enrolment to the lookup, and no test looks at what an exception or log line contains.

## Acceptance Criteria

**Item 1**

- [ ] AC-1: for rows 1 to 4, 6 and 7 of the table, a certificate stored through the enrolment's "Trust" action is the one used by the transport that the app's own transport factory builds for the same address; a test proves it for each row and fails on today's code for rows 2, 3, 4 and 7.
- [ ] AC-2: enrolment, display, removal and connection take the key from one shared function; a search shows no second place that builds it.
- [ ] AC-3: the screen says "pinned" only if the next connection would use the pin; tests cover connection security "None", and an address edited while the screen is open.
- [ ] AC-4: a pin stored by today's version under a lower-case host and an explicit port is found after the update without a new enrolment; a test starts from such a stored file.
- [ ] AC-5: a pin is never applied to another host or another port; a test proves both.
- [ ] AC-6: without a pin, a certificate from an unknown authority and one for another host name are still refused; the existing tests for this pass unchanged.
- [ ] AC-7: for STARTTLS the port in the key is the port the connection uses, and enrolment behaves as decided in **Q-2**.
- [ ] AC-8: a pin that was ignored until now and no longer matches the server is treated as decided in **Q-1**.

**Item 2**

- [ ] AC-9: with a marker as account name and another as password, neither marker, plain or encoded, occurs in any log line or in any message of the exception chain, for the addresses `:993`, one with a space at the end, one with a space in the middle and one with a scheme in front; the test fails on today's code for the first three.

**Both**

- [ ] AC-10: existing tests pass unchanged except where a criterion above, with its change record, names a change; no coverage floor is lowered.

### Integration Criteria (if fix modifies component boundaries)

- [ ] IC-1: the example in CNTR-MODERNIZATION-001 (lines 232-237) and the default port in CNTR-MODERNIZATION-002 (lines 124-128) are corrected by a change record.

## Impact Analysis

- **User:** item 1 affects only those who pinned a certificate and typed the address in one of the forms above. Whether the owner has a pin at all is not known here. Item 2 affects anyone whose address holds a space or no host.
- **Layers:** settings screen (`AdvancedSettings`, `PinCertificateEnrollmentFlow`), transport set-up (`MailModule`), pin store (`PinnedCertStore`); for item 2 also `K9MailTransport` or the vendored decoder.
- **Stored key format:** no change is needed if the lookup is brought to the form enrolment already stores: existing pins of rows 1 to 4, 6 and 7 are then found. **A migration is needed only if the normal form itself changes** (trailing dot removed, IPv6 rewritten, STARTTLS keyed by 143). It would have to read each stored key, write the entry under the new key, decide what happens when two entries meet, and remove the old key in the same write. An entry made for STARTTLS without a port cannot be converted: it holds the certificate of port 993. CNTR-MODERNIZATION-002, line 216, calls a change of the key format breaking.
- **Severity stays medium:** the promised protection is silently absent, or the pin does not work at all for a self-signed server; but the connection stays verified, an attack needs a trusted false certificate, and a simple way round exists. Item 2 alone would be low to medium: the password leaves the app's protection, but only into a log that other apps cannot read.

## Suggested Approach

Advisory; nothing is decided. One function that turns the typed address and the connection security into host and effective port, used by all four steps, with spaces at both ends removed. For item 2, an exception text without the address string and without the original cause's message.

## Affected Code

| File | Current Behavior | Change |
|------|-----------------|--------|
| `…/di/MailModule.kt:79-92` | Looks up the host as typed and port -1; puts the connection string into the message | Shared key function; message without the string |
| `…/activity/fragments/PinCertificateEnrollmentFlow.java:186-230`, `:449` | Own parser, 993 as default | Shared key function |
| `…/activity/fragments/AdvancedSettings.java:415-421`, `:497-520` | Same parser; ignores the connection security; not refreshed after an edit | Shared key function; true display |
| `…/mail/transport/K9MailTransport.java:120-125` | Passes on the cause that holds the string | No connection string in the chain |

## Existing Behavior to Preserve

- Pins that work today (rows 1, 5 and 6) keep working without a new enrolment.
- Without a pin, the normal check verifies authority and host name; there is no accept-all path.
- A pin that is present but damaged stops the connection (`K9MailTransport.java:138-142`).
- The enrolment dialog: the four certificate fields, "Cancel" as the safe choice, storing only after "Trust".
- The TLS floor and cipher list on both factories (BUG-019, BUG-020, CR-014).
- The masked form for logging (`K9MailTransport.java:461`).

## Verification Steps

1. AC-1 to AC-8: unit tests that go through the enrolment's "Trust" listener and the real factory of `MailModule`.
2. AC-9: a unit test that captures the log and walks the exception chain.
3. If a device is used: a test server with a self-signed certificate, address with and without port.

## Root Cause Analysis

Item 1: the typed address is parsed in several places with different rules, and the key format was written into the contract but not into shared code. The lookup without a port came with story U-008 (commit `7f19061b`) and moved to `MailModule` with U-026 (`52dd729d`). Item 2: the password is part of the address string, so every error text that quotes the string quotes the password.

## Technical Context

- The connection string is built anew for every run; the pin store is read at that moment.
- **Lint:** `app/lint-baseline.xml:197-238` hides two `TrustAllX509TrustManager` and two `CustomX509TrustManager` findings in the two classes of this item. The review found none of the four to be a hole. If the fix moves these classes, the count must stay four (SR-3).

## Supporting Documentation

- CNTR-MODERNIZATION-001, CNTR-MODERNIZATION-002; REQ-MODERNIZATION-002, AC-4; DES-MODERNIZATION-002; stories U-008, U-009, U-026.
- BUG-019 and BUG-020 (both done): protocols, ciphers and server name of the two factories. They do not touch the choice between them.
- BUG-039, items 7 and 8: TLS checks not repeated on the new test provider, and the device check of the TLS floor. Neither covers the lookup.
- CR-014 (approved, not applied): the protocol floor in CNTR-MODERNIZATION-001.

## Implementation Notes
<!-- Added by agents during build -->

**Added by the orchestrator on 2026-12-23 (security review of story U-081, findings S-2 and S-3; not yet items or criteria of this record, to be taken up when it is planned):**

- **To item 2 (the login in an exception text):** the lines that log that exception are `BackupWorker.kt:157` and `RestoreWorker.kt:188`. Since U-081 a series against an unusable server address makes five runs instead of four before it gives up, so the text is logged once more per series.
- **A related point, new:** a refused login is final for the workers, unless the server closes the connection right after refusing it; that counts as a mail error, so the wrong password is sent again at each retry, up to five runs per series (four before U-081), and again at each regular period. A provider that locks an account after repeated wrong logins could be provoked by a mistyped password. Found by reading; not reproduced.

## Review Findings
<!-- Summarized from workspace artifacts -->

## Notes

**The wrong comment (rest of SR-7, a note):** `app/src/main/res/xml/network_security_config.xml:3-9` says the app uses only TLS. The server settings offer "None" (`res/values/arrays.xml:108-122`). That the platform setting does not stop a plain socket the app opens itself is platform knowledge, not tested. With "None" the password crosses the network readable.

### Questions for the product owner

- **Q-1:** when the fix makes the app use a pin it had ignored, and the server's certificate was renewed since, backups stop until you pin it again. Is that acceptable if the app says so, or should such a pin be shown for a new confirmation first?
- **Q-2:** should pinning also work for servers that offer only STARTTLS? Today it cannot.
- **Q-3:** should "None" stay in the list? If yes, with a warning that the password is then sent unprotected?

### Scope concerns

- **For the owner:** Q-1 to Q-3.
- **For the orchestrator:**
  1. CNTR-MODERNIZATION-001's example shows the fault; a later reader could copy it back.
  2. CNTR-MODERNIZATION-002 names 993 as the only default port; the connection uses 143 for STARTTLS.
  3. The two contracts disagree on a damaged pin: CNTR-MODERNIZATION-002, line 255, falls back to the normal check; CNTR-MODERNIZATION-001, line 198, and the code stop. The code's way is the stricter one.
  4. The mail library swap (REQ-MODERNIZATION-019) replaces the code around both items. Its AC-B8 tests that a pin accepts and rejects, not that it is found.
  5. Item 2 (b) goes beyond SR-8 as the review states it.

### Where the record could go (proposal, not decided)

- **A small story of its own for both items.** Same files, unit tests only, no device needed.
- Not with BUG-032 to BUG-036 or BUG-040: those concern scheduling and restore, not the server address.
- Not with story U-073 as written: its AC-22 allows only library lines and what they force.

### Not verified

- Nothing was run: neither item was reproduced, and every row of the table is derived by reading.
- The behaviour of Android's `Uri` and of `java.net.URI` on versions other than the two whose source was read (34 and 36; `URI` only 36); the app runs from level 24.
- What the enrolment does with row 9, and that a STARTTLS server gives no certificate.
- That the display stays stale after an edit (the settings library's behaviour).
- Who can read the device log, and that the platform prints all causes on every version (read for level 36 only).
- Host names with non-ASCII letters.
