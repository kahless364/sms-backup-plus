---
status: approved
artifact_type: interface-contract
consumers: []
related_requirements:
  - REQ-MODERNIZATION-012
  - REQ-MODERNIZATION-020
related_design_docs:
  - DES-MODERNIZATION-012
related_stories: []
change_records:
  - CR-002
  - CR-021
id: CNTR-MODERNIZATION-007
title: ''
domain: modernization
contract_type: ''
producer: ''
---

# CNTR-MODERNIZATION-007: MailTransport — the k-9 Anti-Corruption-Layer Port

## Overview

This contract defines `MailTransport`, the app-owned **Anti-Corruption-Layer (ACL) port** that
isolates the SMS Backup+ engine (`service.*`) from the k-9 mail library
(`com.fsck.k9.mail.*`). It formalizes the single cross-component boundary introduced by
**DES-MODERNIZATION-009** (MU-008): the engine's only door to IMAP. It also fixes the
**invariant** that no `com.fsck.k9.*` type may cross this boundary — every operation
signature, return type, and thrown exception on the port is expressed in **app-owned types**.

The producer side is the k-9 adapter `K9MailTransport` (the reshaped `BackupImapStore`,
`app/src/main/java/com/zegoggles/smssync/mail/BackupImapStore.java:55`, today
`extends ImapStore`). The consumer side is the engine: `BackupTask`, `RestoreTask`, and the
`ServiceBase` construction seam (`getBackupImapStore()` at `ServiceBase.java:99` method /
`:104` construction), plus the `State` error-classification path
(`service/state/State.java:32-40`).

This contract is a **service / module-interface** contract. It is the contract gate for any
MU-008 story: per DES-MODERNIZATION-009 §Integration Contracts, no MU-008 story may be
sprint-planned until this artifact is `approved`, and the k-9-throwable → app-exception
mapping below must be **exhaustive** (DES-009 Validation check #5).

## Contract Boundary

```
  CONSUMERS  (service.* — engine + state machine; ZERO com.fsck.k9.* after MU-008)
  ┌──────────────────────────────────────────────────────────────────┐
  │ BackupTask   : openFolder → appendMessages → close                  │
  │ RestoreTask  : openFolder → getMessages → fetch → close             │
  │ ServiceBase  : obtains MailTransport (construction seam → injection)│
  │ State        : classifies thrown app-owned exceptions BY TYPE       │
  └───────────────────────────────┬──────────────────────────────────┘
                                   │  MailTransport port — APP-OWNED TYPES ONLY
  ═════════════════════════════════▼═══════════════ (the ACL invariant) ════════
  PRODUCER  (mail.transport.* — the only place k-9 transport types live)
  ┌──────────────────────────────────────────────────────────────────┐
  │ K9MailTransport implements MailTransport  (was BackupImapStore)     │
  │   • holds ImapStore / BackupFolder(ImapFolder) / FetchProfile       │
  │   • receives a resolved TrustedSocketFactory  ◀── CNTR-MODERNIZATION-001 │
  │   • resolves MailMessageHandle ⇄ k-9 Message for Preserved-Core      │
  │     converters (inside mail.* only — never crosses the port)        │
  │   • translates MessagingException &c → app-owned MailException tree  │
  └───────────────────────────────┬──────────────────────────────────┘
                                   │  k-9 ImapStore API (UNCHANGED — not rewritten)
                                   ▼
                          IMAP server (Gmail 993 / self-hosted)
```

**Producer responsibilities.** Own all `com.fsck.k9.mail.*` transport types (`ImapStore`,
`ImapFolder`, `ImapMessage`, `FetchProfile`, `ImapSearcher`, `MessagingException` and its
subtypes). Translate every k-9 throwable to an app-owned exception **before it returns to a
consumer**. Resolve the opaque `MailMessageHandle` back to a k-9 `Message` only for the
Preserved-Core converter call, entirely inside `mail.*`. Receive the resolved
`TrustedSocketFactory` from CNTR-MODERNIZATION-001 (never select trust behavior itself).

**Consumer responsibilities.** Depend only on `MailTransport` and the app-owned value/exception
types below. Never import `com.fsck.k9.*`. Classify failures by app-owned exception **type**,
never by exception **message text** (this removes the `State.java:33`
`"Unable to get IMAP prefix"` string-match — REQ-MODERNIZATION-009 AC-3).

## Contract Definition

### Interface: `MailTransport`

`com.zegoggles.smssync.mail.transport.MailTransport`

The operation set is derived from the **verified** engine call sites, not invented:
`store.checkSettings()` (`BackupTask.java:262`, `RestoreTask.java:103`); `getFolder(...)`
(`BackupTask.java:280`, `RestoreTask.java:110,113`); `folder.appendMessages(...)`
(`BackupTask.java:280`); `folder.getMessages(...)` (`RestoreTask.java:110,113`, impl
`BackupImapStore.java:148`); per-message `fetch(...)` (`RestoreTask.java:225`, impl
`BackupImapStore.java:169`); `store.closeFolders()` (`BackupTask.java:300`,
`RestoreTask.java:153`).

```
Interface: MailTransport
Methods:
  - checkSettings(): void
        throws MailException
        // replaces store.checkSettings() (k-9 ImapStore). Verifies the connection /
        // credentials before backup/restore. Verified call sites: BackupTask:262, RestoreTask:103.

  - openFolder(type: DataType, prefs: DataTypePreferences): BackupFolderHandle
        throws MailException
        // replaces getFolder(type, prefs) (BackupImapStore.java:65). DataType and
        // DataTypePreferences are ALREADY app-owned (com.zegoggles.smssync.mail.DataType,
        // .preferences.DataTypePreferences) — they may appear in the signature.
        // Returns an OPAQUE app-owned handle; the engine never sees ImapFolder.

  - appendMessages(folder: BackupFolderHandle, result: ConversionResult): long
        throws MailException, RequiresLoginException
        // replaces folder.appendMessages(result.getMessages()) (BackupTask.java:280).
        // ConversionResult is Preserved-Core and app-owned; the adapter unwraps the k-9
        // Message list from it INSIDE mail.* — the k-9 List<Message> never crosses the port.
        // Returns only after the server has stored every message of the call, and then the
        // highest message date among them. Throws otherwise, also when the server refuses
        // a message (Validation Rule 6; v3, CR-021).

  - getMessages(folder: BackupFolderHandle,
                max: int, flagged: boolean, since: java.util.Date): List<MailMessageHandle>
        throws MailException
        // replaces folder.getMessages(max, flagged, since) (BackupImapStore.java:148, which
        // returns List<ImapMessage>). Returns app-owned OPAQUE handles, NOT ImapMessage.
        // 'since' nullable (engine passes null today).

  - fetch(folder: BackupFolderHandle,
          handles: List<MailMessageHandle>, profile: FetchSpec): void
        throws MailException
        // replaces message.getFolder().fetch(messages, fetchProfile, null)
        // (RestoreTask.java:225 — per-message BODY fetch; BackupImapStore.java:169 — envelope
        // DATE fetch). FetchSpec is an app-owned enum replacing k-9 FetchProfile.Item.

  - closeFolders(): void
        // replaces store.closeFolders() (BackupImapStore.java:77). No throw — current impl
        // swallows per-folder close errors (BackupImapStore.java:80-84); preserved.
```

### App-owned value types crossing the port

These replace k-9 types in port signatures. All live under
`com.zegoggles.smssync.mail.transport`.

```
Type: MailTransportConfig          // assembled by ServiceBase / Hilt; passed to the adapter
Fields:
  - storeUri: String                       [required]  // the IMAP store URI (was the String
                                                        //   ctor arg, BackupImapStore.java:58)
  - tlsPolicy: TlsTrustPolicy              [required]  // app-owned; the adapter maps it to a
                                                        //   resolved TrustedSocketFactory via
                                                        //   CNTR-MODERNIZATION-001. NOT a boolean
                                                        //   trust-all (that arm is deleted by DES-002).

Type: BackupFolderHandle           // OPAQUE app-owned handle for an open backup folder
  - implementation note: the adapter's concrete handle wraps the k-9 BackupFolder/ImapFolder;
    the wrapped k-9 reference is package-private to mail.transport and NEVER exposed.

Type: MailMessageHandle            // OPAQUE app-owned handle for a server-side message
  - the adapter resolves handle ⇄ k-9 Message for the Preserved-Core converter call only,
    inside mail.*; the engine treats it as an opaque token (uid + adapter-private k-9 ref).

Enum: FetchSpec                    // replaces k-9 com.fsck.k9.mail.FetchProfile.Item
Values:
  - ENVELOPE_DATE   // == FetchProfile.Item.DATE  (envelope sort, BackupImapStore.java:168)
  - BODY            // == FetchProfile.Item.BODY  (full body, RestoreTask.java:221)
```

> **`MailTransportConfig.tlsPolicy` is the CNTR-MODERNIZATION-001 seam.** The engine expresses
> *intent* (`SYSTEM_VALIDATED` / `PINNED_CERTIFICATE`) in an app-owned `TlsTrustPolicy`; the
> adapter alone maps it to the resolved `com.fsck.k9.mail.ssl.TrustedSocketFactory`. The k-9
> `TrustedSocketFactory` type therefore **does not cross this port** — it is consumed by the
> adapter, supplied per CNTR-MODERNIZATION-001 (the TLS-factory boundary established by
> DES-MODERNIZATION-002, which must land first; see Dependencies).

### App-owned exception hierarchy (replaces `MessagingException` at the boundary)

**Verified prerequisite:** `com.zegoggles.smssync.service.exception.LocalizableException` is an
**interface** — `int errorResourceId()` (`LocalizableException.java:3-5`), NOT a base class.
Existing exceptions follow the pattern `extends Exception implements LocalizableException`
(e.g. `RequiresLoginException.java:5`). The new ACL exceptions follow the same pattern. The
DES-009 phrase "LocalizableException base/subtype" is corrected here to this verified shape.

```
mail.transport.MailException                          // NEW
    extends Exception implements LocalizableException
    // The base app-owned transport error. errorResourceId() →
    //   R.string.err_communication_error (the existing generic-IMAP-failure string;
    //   confirm exact id at impl). Catch-all backstop so an unmapped k-9 throwable
    //   NEVER leaks across the port (DES-009 Risk row 2). Carries the original k-9
    //   throwable as getCause() for getDetailedErrorMessage() (State.java:42-57, which
    //   reads exception.getCause()).

mail.transport.TemporaryImapException                 // NEW
    extends MailException
    // errorResourceId() → R.string.status_gmail_temp_error.
    // Replaces the State.java:32-34 string-match on "Unable to get IMAP prefix".
    // The adapter throws THIS when it observes that specific k-9 condition; State then
    // selects on TYPE via the existing LocalizableException branch (State.java:35-36).

mail.transport.XOAuth2FailedException                 // NEW
    extends MailException
    // Replaces k-9 com.fsck.k9.mail.store.imap.XOAuth2AuthenticationFailedException at the
    // boundary. MUST expose: int getStatus()  — the engine branches on getStatus()==400
    // for token refresh (BackupTask.java:184, RestoreTask.java:158). Recognized by
    // State.isAuthException() (rewired from the k-9 type at State.java:79-81).

(reused, existing — Preserved Core, NOT new)
service.exception.RequiresLoginException
    // The app-owned target for k-9 AuthenticationFailedException. Already in
    // State.isAuthException() (State.java:81). The adapter translates k-9
    // AuthenticationFailedException → RequiresLoginException.
```

### Exception-translation mapping (the ACL core — MUST be exhaustive)

The adapter catches every k-9 throwable at the boundary and translates **before return**.
This table is the seed enumerated from verified catch sites; the implementing story must prove
it covers every `MessagingException` subtype reachable from `checkSettings`/`getFolder`/
`appendMessages`/`getMessages`/`fetch` (DES-009 Validation check #5). The `MailException`
base is the **mandatory backstop** — any k-9 throwable not matched by a more specific row maps
to `MailException`, so no k-9 type can escape.

| k-9 throwable (current, verified) | Observed at (verified) | App-owned target | Engine/State consumer |
|-----------------------------------|------------------------|------------------|------------------------|
| `MessagingException` with message `"Unable to get IMAP prefix"` | `State.java:32-34` (string-match — REMOVED) | `TemporaryImapException` | `State` LocalizableException branch (by TYPE) |
| `com.fsck.k9.mail.AuthenticationFailedException` | `BackupTask.java:170`, `RestoreTask.java:143`, `State.java:79` | `RequiresLoginException` (existing) | `State.isAuthException()` |
| `com.fsck.k9.mail.store.imap.XOAuth2AuthenticationFailedException` | `BackupTask.java:168,183`, `RestoreTask.java:141,157`, `State.java:79` | `XOAuth2FailedException` (preserves `getStatus()`) | `State.isAuthException()`; engine `getStatus()==400` retry |
| generic `MessagingException` (connect/folder/append/getMessages/fetch failure; an `APPEND` the server refuses is an append failure, Rule 6) | `BackupTask.java:172`, `RestoreTask.java:145`, `SmsRestoreService.java:105`, `ServiceBase.java:99,102` | `MailException` (base) | `State.getErrorMessage` LocalizableException branch |
| any other `com.fsck.k9.mail.*` throwable (incl. `IllegalArgumentException` re-wrapped at `BackupImapStore.java:129-133`) | adapter internals | `MailException` (backstop) | generic error |

> **`ServiceBase.getBackupImapStore()` (`:99` method, `:104` construction)** today declares
> `throws MessagingException` and itself throws `new MessagingException("No valid IMAP URI...")`
> (`ServiceBase.java:102`). Under this contract the seam returns a `MailTransport` and throws
> `MailException` instead; the k-9 import at `ServiceBase.java:36` is removed.

### Adapter-construction & converter-boundary clauses (v2 — REQ-MODERNIZATION-012)

> These two clauses move the **remaining** k-9 exception translation **below** the ACL boundary,
> so that **zero** `com.fsck.k9.*` type is named (import, FQN catch, FQN `throws`, FQN local) in
> any `service.*` class — the literal grep-zero CNTR Validation Rule 1 demands. They do **not**
> touch the `MailTransport` **interface**: every port method signature and `throws` clause in
> §"Interface: `MailTransport`" is **byte-unchanged** (REQ-MODERNIZATION-012 AC-8). The changes are
> on the **producer/adapter construction** side and on a **related mail-conversion collaborator**,
> both of which already legitimately import k-9 inside `mail.*` / `mail.transport.*`. Verified
> against source this session.

**Clause C-1 — `K9MailTransport` public-constructor `throws` narrowing (adapter construction).**
The public adapter constructor today is
`public K9MailTransport(Context context, MailTransportConfig config) throws MailException, MessagingException`
(`K9MailTransport.java:117-118`, verified). The `com.fsck.k9.mail.MessagingException` arises from
`new BackupImapStoreDelegate(context, config.storeUri, resolvedSocketFactory)` at
`K9MailTransport.java:120-121`. Under this contract the constructor MUST:

- **Narrow its `throws` clause to `throws MailException` only** — `com.fsck.k9.mail.MessagingException`
  is removed from the constructor signature.
- **Translate the `MessagingException` inside the constructor body**: wrap the delegate
  construction in `try { … } catch (com.fsck.k9.mail.MessagingException e) { throw new MailException(e); }`.
  The `com.fsck.k9.mail.MessagingException` **import stays in `K9MailTransport.java`** (a permitted
  k-9 zone, `mail.transport.*`); it is removed only from the *signature*, not the file.
- **Preserve the `BinaryTempFileBody.setTempDirectory(context.getCacheDir())` call**
  (`K9MailTransport.java:125`) inside the constructor, after the delegate is built — it is unaffected
  by the catch relocation (the MIME-residual relocation per §Notes is independent of this narrowing).
- **Preserve the cause chain:** the wrapped exception MUST be the original `MessagingException`
  (`new MailException(e)` → `MailException.getCause()` returns it; verified `MailException(Throwable)`
  at `MailException.java:44`). This keeps `State.getDetailedErrorMessage()` ("underlying=" suffix,
  reads `exception.getCause().toString()`, `State.java`) working unchanged (AC-5 cause-chain).
- **Effect on the consumer side:** the consumer-side FQN catch
  `catch (com.fsck.k9.mail.MessagingException e) { throw new MailException(e); }` at
  `ServiceBase.java:171-175` (around `return new K9MailTransport(getApplicationContext(), config);`)
  collapses to a direct `return new K9MailTransport(getApplicationContext(), config);` whose only
  declared `throws` is `MailException` — the second of the two surviving `service.*` k-9 **code**
  catches is eliminated. (The redundant wrap in `MailModule.kt:93-97`, the workers' factory lambda,
  MAY be simplified to a plain ctor call but is not required by this clause.)
- **The package-private test constructor** `K9MailTransport(BackupImapStoreDelegate, TrustedSocketFactory)`
  (`K9MailTransport.java:93`) is **unchanged** — it takes a pre-built delegate and throws nothing;
  `MailTransportTestFactories` depends on it.

**Clause C-2 — `MessageConverter.convertMessages` thrown-type narrowing (converter boundary).**
`MessageConverter` is a **mail-conversion collaborator** in `mail.*`, **not** the `MailTransport`
port and **not** the `K9MailTransport` adapter; this is therefore a *related-boundary* clause
recorded here (the converter's thrown type is the **first** of the two `service.*` k-9 leaks, via
`BackupTask.java:306-310`). `MessageConverter.convertMessages(Cursor, DataType)` today declares
`throws com.fsck.k9.mail.MessagingException` (`MessageConverter.java:120-121`, verified). Under
REQ-MODERNIZATION-012 it MUST:

- **Throw an app-owned exception instead of `com.fsck.k9.mail.MessagingException`** so no `service.*`
  caller names a k-9 type. The chosen app-owned type is **`mail.transport.MailException`** (the
  existing ACL base; `extends Exception implements LocalizableException`, `MailException.java:36`),
  carrying the original `MessagingException` as `getCause()` via `new MailException(e)`. (A dedicated
  `MessageConversionException extends MailException` is an acceptable equivalent **only if** it
  preserves the same cause chain and `LocalizableException` shape; `MailException` is the
  contract-preferred minimal choice. The internal k-9 `Message`/`Flag` usage inside `convertMessages`
  is permitted — `mail.*` is a k-9-allowed zone, DES-MODERNIZATION-009 ADR-009-B — only the *thrown*
  type changes.) This requires `MessageConverter.java` to import `com.zegoggles.smssync.mail.transport.MailException`
  (an app-owned type; an allowed `mail.* → mail.transport.*` dependency).
- **Preserve the cause chain:** `convertMessages` MUST wrap as `new MailException(originalMessagingException)`
  so `MailException.getCause()` is the original `MessagingException` (AC-5 cause-chain, same diagnostic
  contract as Clause C-1).
- **Effect on the consumer side:** the FQN catch at `BackupTask.java:306-310`
  (`catch (com.fsck.k9.mail.MessagingException e) { throw new MailException(e); }` around
  `result = converter.convertMessages(...)`) collapses to a direct `result = converter.convertMessages(...)`
  caught by the existing outer `catch (MailException e)`. The other live caller,
  `BackupWorker.kt:310` (`val result = converter.convertMessages(...)`), already runs inside a
  `try` that catches `MailException` (`BackupWorker.kt:138`) and already imports `MailException`
  (`BackupWorker.kt:34`) — so the narrowing is compile-safe at both call sites. (`BackupTask` is
  deleted by REQ-MODERNIZATION-013, but REQ-012 lands first, so both call sites must compile under
  the new signature.)
- **Auth-escalation safety (AC-5):** `convertMessages` performs **no** IMAP/transport operation
  (`MessageConverter.java:120-131` calls only `messageGenerator.messageForDataType(...)` and
  `m.setFlag(...)`), so it cannot originate an `XOAuth2AuthenticationFailedException` /
  `AuthenticationFailedException`; wrapping its `MessagingException` as `MailException` cannot swallow
  an auth-failure type. Auth translation remains exclusively in the `K9MailTransport` adapter methods
  (`:152-247`, subtype-first ordering), which Clause C-1 does **not** touch.

> **Invariant strengthening, not weakening.** Clauses C-1 and C-2 are **narrowing** (a `throws`
> clause loses a type) and **additive** (an in-body catch is added). They do not remove, relax, or
> contradict any existing Validation Rule. They make Validation Rule 1 ("no `com.fsck.k9.*` crosses
> `MailTransport`" / grep `com.fsck.k9` in `service/` → 0) hold **unconditionally** by sealing the
> two surviving FQN-catch code leaks. Validation Rules 2–5, the exception-translation table, the
> opaque-handle rule, and the `MailException` backstop are all unchanged. The `MailTransport`
> interface (§"Interface: `MailTransport`") is not edited.

## Versioning
- **Current version:** v3 (amended in place by CR-021, 2026-12-24). The signature of `appendMessages` changes in this text from `void` to `long`, and its `throws` clause gains `RequiresLoginException`; the policy below calls a changed signature breaking for the engine. No consumer has to change: the code has had this signature since stories U-025 and U-042 (BUG-010), and its one caller, `BackupWorker`, uses the returned date. New is what a return and a throw mean (Rule 6). `status` remains `approved`.
- **Previous version:** v2 (amended in place by DES-MODERNIZATION-012 / REQ-MODERNIZATION-012; v1 introduced by MU-008 / DES-MODERNIZATION-009), implemented by story U-030. That amendment is below-the-port (adapter construction + converter collaborator) and **non-breaking for consumers** (it narrows `throws` clauses and strengthens the ACL invariant; no port signature changes).

> **Code not yet at v3 (CR-021), until bug record BUG-051 is done.** v3 states the target. The code differs in one point: when the server refuses a message (a tagged `NO` or `BAD`, also instead of the continuation request), `appendMessages` returns normally, with the date, because the vendored `ImapFolder.appendMessages` does not test the final reply. The caller then counts the message as backed up and passes over it. Affected here: Rule 6, its known gap on a message refused every time included, and the places that point to it. The orchestrator deletes this note when BUG-051 closes.

### Changelog

- **v3 — 2026-12-24 (CR-021; BUG-010, BUG-051; the product owner's decision PO-R, decision appendix Record 84).**
  1. **`appendMessages` returns `long`,** the highest message date of the call, and its `throws` clause also names `RequiresLoginException`. The contract catches up with the code (stories U-025 and U-042).
  2. **Confirmed append (new Rule 6):** what a return and a throw mean, what the caller may do only after a return, and the accepted limits and known gaps. A change of the mail library must preserve it (Backward compatibility).
  3. Consequences in the translation table, in Error Handling (a refused login is not a `MailException`) and in the backup example.
  4. **Frontmatter:** `CR-021` in `change_records`; `REQ-MODERNIZATION-020` in `related_requirements`.
  5. The code reaches Rule 6 with BUG-051; until then the note above says how it differs.
- **v2 — 2026-06-04 (DES-MODERNIZATION-012 / REQ-MODERNIZATION-012).** Added §"Adapter-construction & converter-boundary clauses (v2)" capturing the relocation of the two surviving `service.*` k-9 exception leaks **below** the ACL boundary:
  1. **Clause C-1** — `K9MailTransport`'s public constructor narrows from `throws MailException, MessagingException` to `throws MailException` only; the `com.fsck.k9.mail.MessagingException` from `new BackupImapStoreDelegate(...)` is translated **inside** the constructor body (`new MailException(e)`, cause preserved). The k-9 import stays in `K9MailTransport.java` (permitted zone); only the *signature* narrows. The `ServiceBase.java:171-175` FQN catch collapses. `BinaryTempFileBody.setTempDirectory(...)` is preserved. The package-private test constructor is unchanged.
  2. **Clause C-2** (related-boundary, converter) — `MessageConverter.convertMessages` narrows from `throws com.fsck.k9.mail.MessagingException` to throwing app-owned `mail.transport.MailException` (cause preserved), so the `BackupTask.java:306-310` FQN catch collapses; `BackupWorker.kt:310` already catches `MailException`. Auth-escalation (AC-5) is unaffected (the converter performs no transport op).
  3. **Cause-chain preservation** (`MailException.getCause()` == original `MessagingException`) reaffirmed at both new translation sites for `State.getDetailedErrorMessage()` ("underlying=" suffix).
  4. The `MailTransport` **interface is byte-unchanged** (AC-8). Both clauses are **narrowing/additive** — they strengthen Validation Rule 1 to hold unconditionally and weaken no existing rule.
  5. **Frontmatter:** added `REQ-MODERNIZATION-012` to `related_requirements` and `DES-MODERNIZATION-012` to `related_design_docs`.
- **v1 — introduced by MU-008 / DES-MODERNIZATION-009.** Initial `MailTransport` ACL port, app-owned exception hierarchy, exhaustive translation table.

### Breaking change policy
- **Breaking change policy:** Adding a new k-9 throwable on the producer side that maps to a
  **new** app-owned exception subtype is a breaking change for `State` (a new `instanceof`
  branch may be required) — it requires a contract revision and a `State` update. Adding a new
  port operation, removing one, or changing a signature is breaking for the engine. The
  `MailException` backstop means an unmapped k-9 throwable degrades gracefully to a generic
  error rather than leaking — that is **not** a break, but it is a contract defect to be fixed.
- **Backward compatibility:** The producer may change *which* k-9 mechanism implements an
  operation (e.g. swap the resolved k-9 coordinate for the vendored `:k9mail-vendored` module
  per DES-009 ADR-009-A) without affecting consumers, as long as the port signatures, the
  exception mapping and the confirmed append (Rule 6) are preserved. This swappability is the entire point of the ACL.

## Validation Rules

1. **The ACL invariant — no `com.fsck.k9.*` crosses `MailTransport`.** No port method
   signature, return type, field of a crossing value type, or thrown exception names a
   `com.fsck.k9.*` type. Enforced by grep: `com.fsck.k9` in `service/` → **0**; in `State.java`
   → **0** (DES-009 AC-2, scoped per ADR-009-B). k-9 transport imports are confined to
   `mail.transport.K9MailTransport`.
2. **Classify by type, never by text.** Consumers (esp. `State`) branch on app-owned exception
   **type**. The string `"Unable to get IMAP prefix"` must not appear in `app/src/main` (AC-3).
3. **Total exception coverage.** Every k-9 throwable the boundary can emit maps to a defined
   app-owned exception; `MailException` is the mandatory backstop (no unmapped leak).
4. **Opaque handles.** `BackupFolderHandle` / `MailMessageHandle` expose no k-9 type via any
   public accessor; the wrapped k-9 reference is package-private to `mail.transport`.
5. **MIME residual stays behind the adapter** (see Notes — `BinaryTempFileBody`).
6. **Confirmed append (v3, CR-021; BUG-010, BUG-051; for SMS REQ-MODERNIZATION-020 AC-9 and
   AC-11).** `appendMessages` returns only after the server has stored **every** message of the
   call. "Stored" rests on the server's final, tagged reply to each message's `APPEND`: only
   `OK` counts.
   - **Return value.** The highest message date among the messages of the call
     (`ConversionResult.getMaxDate()`), in the unit of the phone's own record (SMS and call log:
     milliseconds; MMS: seconds). Never a wall-clock time. A call without a message uploads
     nothing and returns -1; the caller makes none
     (`K9MailTransportTest.appendMessages_emptyResult_returnsDefaultMaxDate`).
   - **Throw.** If the server refuses a message (a tagged `NO` or `BAD`, also one that comes
     instead of the continuation request), if the connection fails, or if the reply cannot be
     read, the operation MUST throw and returns no date. A refused `APPEND` is a `MailException`,
     whatever its text says, and so is an I/O error. A login refused as the connection is opened
     is translated as in the translation table (`RequiresLoginException`; XOAUTH2:
     `XOAuth2FailedException`); a login the server breaks off before it has asked for the
     credentials (`AUTHENTICATE PLAIN` or CRAM-MD5) is a plain `MailException`.
   - **Caller.** Only after a normal return may the caller, for the messages of that call,
     advance the watermark (from the returned date and no other), enter them into the look-back
     record or count them as backed up. After a throw, of whatever type, it MUST NOT. Messages of
     earlier calls that returned stay stored, and the watermark and the look-back record written
     for them stand; the count of a run that throws is not carried into the next attempt.
   - **Accepted limit: the tag is not compared.** The first tagged reply after an `APPEND` is
     taken for its answer, so an `OK` under any tag counts as stored. By reading, this cannot
     arise with a server that keeps to the protocol: an I/O error closes the connection, so no
     late reply is left over on an open one (BUG-051, plan, SC-3).
   - **Accepted limit: a message can be uploaded twice.** A call can throw although the server
     has stored some or all of its messages: the connection fails before the `OK` is read; the
     search for the new message's id fails after the `OK`; a later message of the same call is
     refused. A later backup can then upload them again.
   - **Not promised here:** what the owner is shown about the server's reason.
   - **Known gap: a malformed reply.** A reply that is not valid IMAP (for example a malformed
     number) can surface as an unchecked exception, which the adapter does not translate. No date
     is returned and nothing is recorded or counted, but the backup ends as failed at once
     instead of asking for a retry.
   - **Known gap: a message the server refuses every time.** Each backup tries it again
     (exception: the next gap), and until the cause is removed it holds back what comes after
     it: a refused SMS the SMS after it in the run and all MMS and call-log entries; a refused
     MMS the later MMS and all call-log entries; a refused call-log entry the later ones. The
     product owner has not decided otherwise (BUG-051, plan, SC-1).
   - **Known gap: the same date.** An MMS or call-log entry whose call throws is **not** tried
     again if an entry of its type with the same date was stored just before it: the next query
     asks only for later dates. SMS are safe through the look-back record, unless two are the
     same in date, address and text (BUG-051, plan, SC-2).

## Error Handling

All cross-boundary failures are communicated as app-owned `MailException` (or a subtype), or as
`RequiresLoginException`, which is not a subtype of it (translation table; v3, CR-021); the one known
exception is a malformed reply (Rule 6). `checkSettings`, `openFolder`, `getMessages` and `fetch` throw
`RequiresLoginException` too, although their clauses above name only `MailException`. It carries no
cause: what is said of `getCause()` below holds for `MailException`. The adapter never lets a k-9 `MessagingException` (or subtype) propagate to a consumer. The
original k-9 throwable is preserved as `getCause()` so existing diagnostic output continues to
work: `State.getDetailedErrorMessage()` (`State.java:42-57`) reads
`exception.getCause().toString()` for the "underlying=" suffix — behavior preserved (AC-5).
`closeFolders()` does not throw (it swallows per-folder errors today,
`BackupImapStore.java:80-84`); that is preserved so `finally { closeFolders() }` blocks
(`BackupTask.java:299-301`, `RestoreTask.java:152-154`) keep their current semantics.

## Example Payloads

**Backup write path (engine, app-owned types only):**

```java
// in BackupTask.backupCursors(...) — AFTER MU-008
MailTransport transport = service.getMailTransport();   // injected; was getBackupImapStore()
transport.checkSettings();                               // throws MailException (was MessagingException)
try {
    while (!isCancelled() && cursors.hasNext()) {
        BackupCursors.CursorAndType cursor = cursors.next();
        ConversionResult result = converter.convertMessages(cursor.cursor, cursor.type);   // unchanged (Preserved Core)
        if (!result.isEmpty()) {
            BackupFolderHandle folder =
                transport.openFolder(cursor.type, preferences.getDataTypePreferences());
            long confirmedMaxDate =
                transport.appendMessages(folder, result);   // throws unless the server has stored it (Rule 6)
            // ... only now: watermark (from confirmedMaxDate), look-back record, count ...
        }
    }
} catch (XOAuth2FailedException e) {                     // app-owned (was k-9 XOAuth2AuthenticationFailedException)
    return handleAuthError(config, e);                   // branches on e.getStatus() == 400
} catch (RequiresLoginException | MailException e) {     // app-owned (was AuthenticationFailedException, MessagingException)
    return transition(ERROR, e);
} finally {
    transport.closeFolders();
}
```

**Restore read path (engine):**

```java
// in RestoreTask.restore(...) — AFTER MU-008
transport.checkSettings();
List<MailMessageHandle> handles = new ArrayList<>();
if (config.restoreSms)
    handles.addAll(transport.getMessages(
        transport.openFolder(SMS, prefs), config.maxRestore, config.restoreOnlyStarred, null));
// per-message body fetch (was message.getFolder().fetch(msgs, fp, null)):
transport.fetch(folder, Collections.singletonList(handle), FetchSpec.BODY);
DataType dataType = converter.getDataType(/* adapter-resolved message */);   // converter call lives behind the port
```

**Exception translation (producer, inside the adapter — the only place k-9 appears):**

```java
// in K9MailTransport (mail.transport) — the ACL boundary
@Override public BackupFolderHandle openFolder(DataType type, DataTypePreferences prefs)
        throws MailException {
    try {
        return new K9BackupFolderHandle(delegate.getFolder(type, prefs));   // k-9 BackupFolder wrapped, never exposed
    } catch (com.fsck.k9.mail.store.imap.XOAuth2AuthenticationFailedException e) {
        throw new XOAuth2FailedException(e.getStatus(), e);
    } catch (com.fsck.k9.mail.AuthenticationFailedException e) {
        throw new RequiresLoginException();                                 // existing Preserved-Core type
    } catch (com.fsck.k9.mail.MessagingException e) {
        if ("Unable to get IMAP prefix".equals(e.getMessage()))
            throw new TemporaryImapException(e);                            // was the State.java:33 string-match
        throw new MailException(e);                                          // backstop — no k-9 type escapes
    }
}
```

## Dependencies

- **CNTR-MODERNIZATION-001** (TLS socket-factory boundary). The adapter consumes a resolved
  `com.fsck.k9.mail.ssl.TrustedSocketFactory` produced by the TLS-policy layer
  (DES-MODERNIZATION-002 / MU-003). `MailTransportConfig.tlsPolicy` (app-owned
  `TlsTrustPolicy`) is the engine-side handle the adapter maps to that factory. **Sequencing is
  a hard constraint:** MU-003 (and CNTR-MODERNIZATION-001) land **before** MU-008/this contract,
  because both touch `BackupImapStore.java` and the ACL must wrap an already-validated transport
  (DES-009 §Sequencing; DES-002 §Composition). The two contracts MUST agree on the
  `TlsTrustPolicy` shape (`SYSTEM_VALIDATED` / `PINNED_CERTIFICATE`).
- **DES-MODERNIZATION-008** (Hilt). The `MailTransport` binding is provided via Hilt
  (`MailTransport` → `K9MailTransport`, or a fake in tests). Per DES-009 §Hilt the first binding
  may be hand-wired on the existing `ServiceBase.getBackupImapStore()` seam if MU-007 has not
  yet landed; the port/adapter do not depend on Hilt existing.
- **DES-MODERNIZATION-009 / MU-008** — the design this contract formalizes.

## Notes

- **`BinaryTempFileBody` MIME residual.** `SmsRestoreService.onCreate()` calls
  `com.fsck.k9.mail.internet.BinaryTempFileBody.setTempDirectory(getCacheDir())`
  (`SmsRestoreService.java:51`, import `:10`) — a k-9 MIME body-staging type leaking into the
  engine (`service.*`). Per DES-009 Context bucket 4 this is **in scope** for MU-008: the
  temp-directory configuration moves **behind the adapter** (it belongs on the `mail.transport`
  side, where the converter resolves `MailMessageHandle` → k-9 `Message`), so
  `SmsRestoreService.java:10` reaches **0** under the AC-2 engine grep. This is the notable
  catch — a MIME value type that had escaped `mail.*` into the engine, pulled back behind the
  port. The Preserved-Core MIME *converters* (`MessageConverter` &c) keep their k-9 value-type
  imports inside `mail.*` — a documented, bounded residual (DES-009 ADR-009-B), NOT a violation
  of this port's invariant (they do not cross `MailTransport`).
- **One-line note:** Contract content for CNTR-MODERNIZATION-007; v2 amended in place per
  DES-MODERNIZATION-012 / REQ-MODERNIZATION-012 (adapter-construction + converter-boundary clauses;
  `MailTransport` interface unchanged); v3 amended in place per CR-021 (`appendMessages`: return
  value and Rule 6). Status: approved.
