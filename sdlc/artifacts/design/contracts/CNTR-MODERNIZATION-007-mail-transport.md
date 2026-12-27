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
  - CR-023
  - CR-024
  - CR-025
  - CR-027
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
  │ BackupTask   : openFolder → appendMessages → closeFolders → close   │
  │ RestoreTask  : openFolder → getMessages → fetch → closeFolders      │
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
`RestoreTask.java:153`). `close()` (v4, CR-023) has no legacy call site: it is new with bug record BUG-049 (Rule 7).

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
        // a message: then with the subtype MessageRefusedException (Validation Rule 6; v3,
        // CR-021; the subtype: v5, CR-025).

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

  - close(): void
        // NEW in v4 (CR-023; bug record BUG-049); replaces no legacy call. Ends this transport's
        // use of the network: every connection it has made is closed, and none is opened
        // afterwards. No throw; from any thread; more than once; it can wait. Has a default that
        // does nothing; an implementation that makes connections overrides it (Validation Rule 7).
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

mail.transport.MessageRefusedException                // NEW in v5 (CR-025; story U-088)
    extends MailException
    // The server has refused a message: its final (tagged) reply to the message's APPEND
    // was not OK (Validation Rule 6). appendMessages throws it, and nothing else does.
    // MUST expose: String getServerText() — the reply's free text, filtered for display,
    //   or null when there is none (Rule 6, "The server's reason").
    // errorResourceId() is that of MailException, so State needs no new branch and shows
    //   it as it shows the base type. getCause() is the library's exception, whose text
    //   holds the command and the whole reply: for the device log, never for display.
    // Consumed by type in the backup worker's upload loop (CNTR-MODERNIZATION-004 v8,
    //   Error Handling).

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
| `com.fsck.k9.mail.store.imap.NegativeImapResponseException.RefusedAppend` (v5, CR-025: a nested type that story U-088 adds to the vendored library; the library throws it for a final, tagged reply to an `APPEND` that is not `OK`, and for nothing else) | the adapter's `appendMessages`, at one place | `MessageRefusedException` (carries the reply's free text, filtered, or none; the library's exception is its cause) | the backup worker's upload loop, by TYPE (CNTR-MODERNIZATION-004 v8, Error Handling). `State` needs no new branch: the screen's error state gets an exception of the app's own (CNTR-MODERNIZATION-006, Error Handling) |
| generic `MessagingException` (connect/folder/append/getMessages/fetch failure; every refused command but a message's `APPEND`, the search for a new message's id included, Rule 6) | `BackupTask.java:172`, `RestoreTask.java:145`, `SmsRestoreService.java:105`, `ServiceBase.java:99,102` | `MailException` (base) | `State.getErrorMessage` LocalizableException branch |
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
- **Current version:** v5 (amended in place by CR-025, 2026-12-26, and by CR-027 on the same day, without a version step). v5 adds one app-owned exception subtype, `MessageRefusedException`, for a message that the server refuses, with the server's free text for display, and says in Rule 6 what a refusal is and what it holds back. The policy below calls a new subtype a breaking change for `State` and asks for a contract revision and a `State` update. This is the revision (ruling 222 (4)). `State` is not edited: the subtype has the base type's text, and the one consumer that tells it from the base type is the backup worker, which catches it in its upload loop (CNTR-MODERNIZATION-004 v8, Error Handling). No operation and no signature changes, and a consumer that catches `MailException` and does not know the subtype behaves as before. New for the producer is the duty to throw the subtype for a refused `APPEND` and for nothing else; new for the engine is what Rule 6 says a backup does after it. `status` remains `approved`.
- **Previous version:** v4 (amended in place by CR-023, 2026-12-25, and corrected in place by CR-024 on the same day, before any code had reached it). v4 adds one operation, `close()`, and one rule on closing a transport and on the time limits of a call (Rule 7). The policy below calls a new port operation breaking for the engine. No implementation and no caller has to change: the operation has a default that does nothing, so every implementation of the port, the test doubles included, compiles as it is, and it is called in one place, a helper of the backup worker (`closingTransport`) that only `BackupWorker` uses, with bug record BUG-049. New for the producer and for the engine are the duties of Rule 7; new for every caller is the limit of 300 s for the server's answer. `status` remains `approved`.
- **Version before that:** v3 (amended in place by CR-021, 2026-12-24). The signature of `appendMessages` changes in this text from `void` to `long`, and its `throws` clause gains `RequiresLoginException`; the policy below calls a changed signature breaking for the engine. No consumer has to change: the code has had this signature since stories U-025 and U-042 (BUG-010), and its one caller, `BackupWorker`, uses the returned date. New is what a return and a throw mean (Rule 6). `status` remains `approved`.
- **Earlier versions:** v2 (amended in place by DES-MODERNIZATION-012 / REQ-MODERNIZATION-012; v1 introduced by MU-008 / DES-MODERNIZATION-009), implemented by story U-030. That amendment is below-the-port (adapter construction + converter collaborator) and **non-breaking for consumers** (it narrows `throws` clauses and strengthens the ACL invariant; no port signature changes).

### Changelog

- **v5, two sentences of Rule 7 on CNTR-MODERNIZATION-004's Rule 9 — 2026-12-26 (CR-027; story U-073; the orchestrator's ruling 248 (1)); no version step.** "Who closes" says that no backup waits for a restore for its turn, and points to a wait of another kind, which that rule names in its new limit (11). The head of the known gaps names limit (11) among the limits that are not this contract's. No operation, signature or exception mapping changes, and no duty of the producer or of the engine.
- **v5 — 2026-12-26 (CR-025; story U-088; the product owner's decisions PO-U of 2026-12-24, decision appendix Record 88, and PO-X of the same day, Record 90; the orchestrator's rulings 195, 196, 221 and 222).**
  1. **New app-owned exception subtype `MessageRefusedException`,** a `MailException`. `appendMessages` throws it when the server's final reply to a message's `APPEND` is not `OK`, and nothing else throws it; it has a row of its own in the translation table. The policy below asks for a contract revision for a new subtype: this is it (ruling 222 (4)). No operation and no signature changes, and `State` is not edited.
  2. **Rule 6, "The server's reason",** in place of "Not promised here": the exception carries the reply's free text, filtered for display, or none.
  3. **Rule 6, known gap "a message the server refuses every time":** it holds back the later entries of its own kind and no other kind, because after a refusal the run goes on with the other kinds (CNTR-MODERNIZATION-004 v8, Error Handling); the app never skips a message (PO-U). Three accepted limits are named: a limit per backup, a restore or a Skip beside a held-back SMS, and that only a refused `APPEND` lets a run go on.
  4. **Rule 6, known gap "the same date"** (ruling 196): a refusal is named as a way into it, which it was before v5 too; new with v5 is only that the refusal's mark goes with the next pass that goes through the kind and ends without another failure (CNTR-MODERNIZATION-004 v8, Error Handling, "The marks"). And the gap is open without a throw as well: when a run ends between two entries of one date, and for an entry that becomes visible late. Reasoned from a reading of the two queries; run by nobody; BUG-052 holds the gap.
  5. Consequences in the interface's comment, in the breaking-change policy and in the backup example; a bullet in Rule 6 said what the sentences of v5 rested on before the build (at the close: what was shown, item 8).
  6. **Frontmatter:** `CR-025` in `change_records`.
  7. Story U-088 brought the code to items 1 to 3; it is done.
  8. **Completed at the close of story U-088 (2026-12-26; CR-025, its addition at the close; the orchestrator's rulings 224 to 228); no version step.** Rule 6 says what was shown and by what, and what nobody ran. "The server's reason" has a third stated limit of the user name's replacement (a stored name with a blank at its end) and says that the filter has run on a desktop Java runtime only and that the server's words can close a consumer's quotation marks. "Throw" and Error Handling name one known case that is no refusal although its reply is tagged and not `OK` (an unchecked exception; reasoned, run by nobody; as before v5). The known gap "a message the server refuses every time" and the backup example say "pass" where they said "run", as CNTR-MODERNIZATION-004 does. The bug records that hold what stays open: BUG-061 (the filter and the server's words) and, for the same date, BUG-052. No operation, signature or exception mapping changes.
- **v5, the part for bug record BUG-057 — 2026-12-26 (CR-025, its edits Q-6 and Q-7; BUG-057, AC-1; the orchestrator's ruling 221).** Rule 7, "Rule 6 stands": an upload does not begin late in the grace behind the opening of a folder, because the engine asks once more whether the run is cancelled right before the upload (CNTR-MODERNIZATION-004 v8, Rule 9). No operation, signature or exception mapping changes. Story U-088 brought the code there; it is done.
- **v4 — 2026-12-25 (CR-023; bug record BUG-049; the product owner's decision PO-S of 2026-12-24, decision appendix Record 84, that BUG-049 is fixed in this sprint before story U-073; the orchestrator's rulings 208 to 211 on the scope concerns of BUG-049's plan and of CR-023 and on its review).**
  1. **New operation `close()`,** with a default that does nothing. It ends a transport's use of the network. The port in the code has one more operation, `importMessageBody`, which this contract still does not list (CR-021).
  2. **New Rule 7:** what `close()` does, also to a call in flight; who closes, and that a restore does not; the time limits of a call, among them a new limit of 300 s for the server's answer, counted from the last byte the transport has sent; what a restore does when a limit ends a call; eight known gaps, which are the accepted limits (1) to (8) of CNTR-MODERNIZATION-004's Rule 9, among them that a close does not end a write that is blocked on an encrypted connection. A change of the mail library must preserve the rule (Backward compatibility).
  3. **Rule 6 is unchanged.** Its accepted limit "a message can be uploaded twice" names the two new ways in which a call can be cut: before the `OK` is read, or in the search for the new message's id after it.
  4. Consequences in the boundary diagram, in the list of call sites, in Error Handling and in the backup example.
  5. **Frontmatter:** `CR-023` in `change_records`.
  6. Bug record BUG-049 brought the code to items 1 and 2; it is done.
  7. **Corrected in place by CR-024 (2026-12-25; the orchestrator's rulings 213 to 215, after the first round of the plan gates of BUG-049), before bug record BUG-049 was built; no version step.** Rule 7: the engine closes at a cancel after a grace of 2 s in which the run's work may end by itself, and when a cancel can still leave a second copy ("Who closes", "Rule 6 stands"); known gap 1 has a second case, a read behind a full send buffer on an encrypted connection, which a close does not end; known gap 5 no longer says that such a close was not run; known gap 6 also names the library's own close of a connection after an I/O error; known gap 8 also names the login by XOAUTH2; the known gaps are eight, as before; connections that the mail library drops without closing them are named; "A call that a limit ends" says what a later call on the same folder can do, and Error Handling names it as a known exception beside the malformed reply, and says that the two are not a complete count; "What was shown" is written anew (ten tests; the runs of the plan gates; the kind of TLS socket that each Android level makes; what nothing shows). Versioning names the one place that calls `close()`. No operation, signature or exception mapping changes; one MUST of the engine is narrowed in time ("at once" became "after a grace of 2 s"). Frontmatter: `CR-024` in `change_records`.
  8. **Completed at the close of bug record BUG-049 (2026-12-25; CR-023, its addition at the close; the orchestrator's rulings 216, 217, 219 and 220); no version step.** Rule 6 has a new known gap, a message whose size cannot be computed (BUG-059). Rule 6 and "Rule 6 stands": an MMS or a call-log entry with the date of the one stored before it is not uploaded again after a cut, and a close and the limit are new ways into that gap. Rule 7: a server that works on a search for more than 300 s is cut off, with what follows after an upload on a server that names no id; the limits are of running time; known gap 1 is narrow by chance only; known gap 6 without a close by the engine was run in two probes outside the app; an implementation that wraps another transport must pass `close()` on; "What was shown" has a fourth kind, the check on a device, and says what that check did not run. Error Handling names a third known unchecked exception, in a restore. The bug records that hold what stays open are named (BUG-056, BUG-057, BUG-058, BUG-059, and BUG-052 for the same date). No operation, signature or exception mapping changes.
- **v3 — 2026-12-24 (CR-021; BUG-010, BUG-051; the product owner's decision PO-R, decision appendix Record 84).**
  1. **`appendMessages` returns `long`,** the highest message date of the call, and its `throws` clause also names `RequiresLoginException`. The contract catches up with the code (stories U-025 and U-042).
  2. **Confirmed append (new Rule 6):** what a return and a throw mean, what the caller may do only after a return, and the accepted limits and known gaps. A change of the mail library must preserve it (Backward compatibility).
  3. Consequences in the translation table, in Error Handling (a refused login is not a `MailException`) and in the backup example.
  4. **Frontmatter:** `CR-021` in `change_records`; `REQ-MODERNIZATION-020` in `related_requirements`.
  5. BUG-051 brought the code to Rule 6; it is done.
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
  branch may be required) — it requires a contract revision and a `State` update (v5 is such
  a revision, for `MessageRefusedException`; `State` is not edited for it, and "Current
  version" says why). Adding a new
  port operation, removing one, or changing a signature is breaking for the engine. The
  `MailException` backstop means an unmapped k-9 throwable degrades gracefully to a generic
  error rather than leaking — that is **not** a break, but it is a contract defect to be fixed.
- **Backward compatibility:** The producer may change *which* k-9 mechanism implements an
  operation (e.g. swap the resolved k-9 coordinate for the vendored `:k9mail-vendored` module
  per DES-009 ADR-009-A) without affecting consumers, as long as the port signatures, the
  exception mapping, the confirmed append (Rule 6) and the closing of a transport with the time limits of a call (Rule 7) are preserved. This swappability is the entire point of the ACL.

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
     whatever its text says, and so is an I/O error. A refused `APPEND` has the subtype
     `MessageRefusedException` (v5, CR-025; story U-088). Every final, tagged reply to an
     `APPEND` that is not `OK` counts as one, also a reply with another status word than `NO`
     or `BAD`, which no server that keeps to the protocol sends. One known case is none,
     although its reply is tagged and not `OK`: a reply that is no status reply and has
     `[ALERT]` with a list in round brackets behind it would make the library throw an
     unchecked exception as it takes the alert's text, and that exception would cross the
     port (reasoned by the security review of story U-088 from the parser; run by nobody; the
     same before v5; held by BUG-061; Error Handling). No other failure has that
     subtype, and no other operation of the port throws it: not an I/O error, not a reply that
     cannot be read, not a refused login, not a folder that the server refuses to open (a
     refused `SELECT` or `NOOP` at the head of an upload included), and not the search for the
     new message's id after an `OK`, although the library throws the same base class for
     every refused command. A login refused as the connection is opened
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
     search for the new message's id fails after the `OK` (a close by the app and the time limit
     for the server's answer are two more ways to these two: Rule 7); a later message of the
     same call is refused. A later backup can then upload them again.
   - **The server's reason (v5, CR-025; story U-088; the product owner's decisions PO-U and
     PO-X).** A `MessageRefusedException` carries the refusing reply's free text for display,
     through `getServerText()`: what follows the status word `NO` or `BAD` and an optional
     response code in brackets, up to the carriage return, as the library has read it, one
     character for each byte (a line feed before the carriage return is part of the text and
     becomes a space). Before it is given out it passes one filter, in this order. Every
     control, format, line-separator, paragraph-separator and space-separator character
     (Unicode Cc, Cf, Zl, Zp and Zs; Zs by ruling 222 (5)) and every surrogate without its
     partner counts as a space; a run of them becomes one space, and the ends are trimmed.
     Each occurrence of the account's user name, as it is decoded from the store's URI, is
     replaced by an ellipsis, whatever the case of its letters; an empty name replaces
     nothing. Then a text longer than 200 UTF-16 units is cut so that it has at most 200 and
     ends in an ellipsis; no surrogate pair is split. The text is null when nothing is left,
     when the reply has no free text, and for a reply with another status word than `NO` or
     `BAD`. Everything else is passed on as it is. The filter removes what cannot be shown,
     not what misleads: the text is the server's own, and a consumer shows it as plain text
     and as the server's words, never as a format string or as markup. The exception's own
     message is not for display (the hierarchy above). What is shown, and to whom, is the
     consumer's (CNTR-MODERNIZATION-004 v8, Error Handling; CNTR-MODERNIZATION-006, Error
     Handling). Stated limits (story U-088, stated limit 5; rulings 223 (4) and 228 (5); bug
     record BUG-061 holds those of the filter). A text that is not ASCII can come out
     garbled, because the library reads one character for each byte. For the same reason a
     user name with characters outside ASCII is not found in a text that the server sends as
     UTF-8, and a name that the server writes in another form (a part of it, or encoded) is
     not found either (reasoned from the library's reading and the filter; run by the
     security review of story U-088 on the built filter, outside the app, for a name with an
     umlaut sent as UTF-8 and for a part of an address, and found as stated; through the
     library or a server run by nobody; the text is shown to the owner alone). A stored name
     with a blank at its end is not found in a text that has the name without the blank (run
     by the same review on the built filter). The filter lets a straight quotation mark
     through, so the server's words can close the quotation marks between which a consumer
     shows them, with a straight mark where the app's are curly (run by the same review;
     CNTR-MODERNIZATION-006, Error Handling). The filter walks the whole line before it cuts,
     so its time grows with the line's length (run by the same review on a desktop: 16.5 s
     for a line of 40 million characters with a name of 254); by that review's reasoning this
     time runs on the worker's thread and a cancel does not end it, so the bound of
     CNTR-MODERNIZATION-004's Rule 9 is not stated for it. The filter has run on a desktop
     Java runtime only, in the tests of the app and in the probes; on Android its character
     classes and its search without regard to case use other tables, and the story's check
     on a device could make no refusal (by the same review nothing that can arrive today,
     one character for each byte, depends on the difference: reasoned). What a real mail
     server writes when it refuses, and in which character set, is not known. A change of
     the mail library must keep the type; with a library that gives no free text for a
     failed `APPEND` the text is null (Backward compatibility).
   - **Known gap: a malformed reply.** A reply that is not valid IMAP (for example a malformed
     number) can surface as an unchecked exception, which the adapter does not translate. No date
     is returned and nothing is recorded or counted, but the backup ends as failed at once
     instead of asking for a retry.
   - **Known gap: a size that cannot be computed.** When the calculation of a message's size
     fails (a read error, or a checked error of the library), the vendored library logs it,
     takes the size for 0 and announces an upload of 0 bytes. What the server then gets and
     answers was not run: if the text cannot be written either, the call throws; an `OK` to the
     empty upload would count as stored, although the message's text is not there. By reading
     (the library's size calculation and its `APPEND`); run by nobody; as before v3 and not
     changed by bug record BUG-049; held by BUG-059.
   - **Known gap: a message the server refuses every time (v5, CR-025; story U-088).** The app
     never skips it on its own: the product owner has decided so (PO-U). Every backup that
     comes as far as the message offers it again (exception: the next gap), and until the
     cause is removed it holds back the later entries of its own kind in each pass (a run has
     a second pass only after a renewed XOAUTH2 login, and that pass offers every kind
     again). It holds back no other kind: after a refusal, and only then, the run goes on
     with the other kinds
     (CNTR-MODERNIZATION-004 v8, Error Handling, "A message the mail server refuses"). Before
     v5 a refused SMS also held back all MMS and call-log entries, and a refused MMS all
     call-log entries. Three accepted limits (rulings 195 and 196; story U-088, "Stated
     limits" 1, 3 and 4). (1) With a limit per backup set (the default is none), the kinds
     share the limit in their order, the waiting entries of the refused kind count against it
     in every run, and when they use it up the later kinds are not even queried: a refused
     SMS then holds back MMS and call-log entries as before v5, and a refused MMS call-log
     entries (read in `BulkFetcher`). (2) A held-back SMS waits like any SMS whose upload has
     stopped: if the watermark is put six hours or more above it before the next backup (a
     restore can do that), no later backup takes it (REQ-MODERNIZATION-020, its note of
     2026-12-24 on overlapping operations; as before v5). A Skip marks everything on the
     phone as backed up, the refused and the held-back entries included; the owner asks for
     that with it. (3) Only a refused `APPEND` lets a run go on. A folder that the server
     refuses to open or to create ends the run for every kind, like any other failure and as
     before v5.
   - **Known gap: the same date.** An MMS or call-log entry whose call throws is **not** tried
     again if an entry of its type with the same date was stored just before it: the next query
     asks only for later dates. SMS are safe through the look-back record, unless two are the
     same in date, address and text (BUG-051, plan, SC-2; held by BUG-052). A close by the
     engine after the grace of Rule 7, and the limit for the server's answer, are two more ways
     in which such a call throws. In practice the entries that share a date are two MMS of
     the same second; the date of a call-log entry is in milliseconds (added at the close of
     bug record BUG-049). A refusal is such a throw, as it was before v5: a refused MMS that
     has the second of the MMS stored just before it is not offered again. A later backup
     that meets no refusal and no other failure ends in success, and from v5 on it also
     removes the refusal's mark (CNTR-MODERNIZATION-004 v8, Error Handling), so that the
     entry is missing from the backup and nothing shows it (accepted until BUG-052 is fixed:
     ruling 195; story U-088, stated limit 2). The gap is open without a throw as well
     (named with v5; ruling 196): when a run ends between two entries of one date, because
     the limit per backup falls between them or because the run is cancelled there; and for
     an entry that becomes visible on the phone only after a later one of its kind was
     stored. All of this rests on one reading: the queries for MMS and for the call log ask
     for a date later than the stored one, the MMS query in seconds, in the order of the
     dates and cut at the limit, and neither kind has a look-back (`BackupQueryBuilder`).
     The ways without a throw are reasoned from that reading and were run by nobody. BUG-052
     holds the gap; story U-088 does not build it.
   - **What was shown (v5; story U-088).** By tests of the app, against a scripted server on
     the loopback address, unencrypted, with the real adapter and mail library; they passed in
     the end gate of the build (`evidence/I6-gate.txt` beside the story's plan: 1164 tests, 0
     failures). Through the port (`RefusalTextTest`, 10 tests): a refused `APPEND` is a
     `MessageRefusedException` with the server's words and with the library's exception as
     its cause; through the server, these cases of the filter: a reply without words;
     control characters, a line feed, a no-break space and a soft hyphen; a long text; the
     user name in any case of its letters, replaced before the cut; another status word; the
     signs of a format string (`%s`, `%1$d`), markup and a link, which are passed on. A
     search that is refused after the `OK`, and a refused `SELECT`, are no refusal. And, on
     the filter alone, that an empty or a missing user name replaces nothing and that no
     surrogate pair is cut. Each of the ten was seen failing at least once: seven on the
     version of the code that does nothing (`evidence/I1-red.txt`), the other three each
     under one fault that the build put into the complete code (the search and the `SELECT`:
     `evidence/M-5.txt`; the user name: `evidence/M-30.txt`; the surrogate pairs:
     `evidence/M-35.txt`). A test stops at its first failing line, so a run proves one
     asserting line of it, and a line that failed in no run has only passed. Of what is
     named above these are: that the library's exception is the cause; of the replies without
     words, the two with a response code in brackets; the four characters of Latin-1; the
     refused `SELECT` (the worker's test of a folder that cannot be opened failed under the
     same fault); the missing user name; and of the surrogate pairs the cut after an odd
     number of units and the surrogate without its partner. Under one fault, M-14, the
     scripted server's conversation breaks, and what a test that uses that server does then
     is not determined: the failure of one of these ten in each of its two runs shows
     nothing (rulings 226 and 227). With the real
     worker on top (`RefusedKindsTest`, 12 tests): that a refusal holds back its own kind
     only, and that four other failures end the run (CNTR-MODERNIZATION-004 v8, Error
     Handling, "What was shown"). By probes outside the app: for the plan of story U-088 the
     library's own parser from the build before the story, the planned type and the planned
     filter gave, for 20 final replies and three direct inputs, the texts that "The server's
     reason" describes; and the security review of story U-088 ran the built filter for the
     three limits of the user name and for the quotation mark, as "The server's reason"
     says. Read or reasoned only, and run by
     nobody: what a real mail server writes when it refuses, and in which character set; a
     text beyond Latin-1, or one sent as UTF-8, as a server sends it (one test sends four
     characters of Latin-1 through the scripted server, and the filter alone meets
     characters beyond them); a user name outside ASCII, or in another form, through the
     library and a server; the filter on Android's own runtime;
     the limit per backup and the restore of the known gap "a message the server refuses
     every time"; every way into the known gap "the same date"; and anything of a refusal on
     a device: the story's check there (`evidence/device-check.txt`) met none, because the
     owner's server refuses nothing; an ordinary manual backup still ended in "Done".
7. **Closing a transport, and the time limits of a call (v4, CR-023 and CR-024; bug record
   BUG-049; rulings 208 to 211 and 213 to 215).** The rule holds for a backup and a restore
   alike, except where it names one of them.
   - **`close()`.** Ends the transport's use of the network. Every connection the transport has
     made is closed, whether it lies in the pool, is in use or is being opened, and no
     connection is opened afterwards: every later operation that needs the server fails, with a
     `MailException` (the import of a message body reports a failure instead: below).
     `closeFolders()` may still be called. `close()` MUST NOT throw. It may be called from any
     thread and more than once. It can wait: the close of an encrypted connection does not
     return while another thread's write on that connection is blocked, or while the
     connection's send buffer is full (known gap 1), and the connections are closed one after
     the other (known gap 5). A caller that must not wait therefore calls it from a thread of
     its own.
   - **A call in flight.** A call of another thread that waits in a read or in a TLS handshake
     on one of these connections, or in a write on an unencrypted one, ends: with a
     `MailException`, or, for the import of a message body, with its report of a failure. The
     exception is a read on an encrypted connection whose send buffer is full, which a close
     does not end (known gap 1, case (b)). The known gaps 1 to 5 name the calls that a close
     does not end, or not at once.
   - **Who closes.** The engine MUST close each transport it has used for a backup: when the
     run's work has ended, however it ended, and when the run's job is cancelled. At a cancel it
     closes after a grace of 2 s in which the run's work may end by itself, and not before
     (CNTR-MODERNIZATION-004 v7, its Rule 9, with the bound for the turn, which holds the
     grace). If the work ends within the grace, the cancel cuts nothing: a call in flight
     returns as it would have without the cancel, the caller records an upload that the server
     has confirmed in that time (Rule 6), and the transport is closed once, at the end. If the
     work has not ended after the grace, the transport is closed under it, and a call in flight
     ends as said above. The grace and the close at a cancel run on a thread of their own; the
     thread that cancels waits for neither. The thread of that close stays blocked in it in the
     cases of known gap 1. In case (b), with the engine kind of socket, the run ends and gives
     its turn back while that thread remains, with the connection's socket, until the operating
     system gives the connection up: one thread and one socket for each such cancel, and nothing
     in the app bounds their number. The close at the end runs on the run's own thread, before
     the turn is given back (known gap 5). When a close has returned, no connection of that
     transport is left open, with two exceptions. One whose TCP connect was in flight is closed
     as soon as it is connected (known gap 2). One that the mail library has dropped without
     closing it is no longer known to the transport once nothing holds it and the garbage
     collector has cleared it; the platform closes its socket when it collects it (read, not
     run). The vendored library has two such paths (read, not run): its check of the settings
     leaves its connection open when the server offers the listing of the special folders and
     then refuses it; and a pooled connection whose `NOOP` the server refuses is neither closed
     nor put back into the pool. **A restore** does not close its transport, neither at a cancel
     nor at its end (ruling 208; BUG-058): the thread of a cancelled restore goes on until its
     call returns, and a restore leaves its pooled connections open until the server drops
     them. For its turn no backup waits for a restore (CNTR-MODERNIZATION-004, Rule 9; that
     rule's limit (11) names a wait of another kind).
   - **The time limits of a call.** 30 s for the TCP connect, for all addresses and tries of
     one connection together. The TLS handshake has no limit of its own: it runs inside the
     first read of the connection's stream, and known gap 7 holds for it. 120 s of silence for
     each single read from the socket. New in v4, 300 s for the server's answer: no read of the
     connection's stream begins later than 300 s after the last byte the transport has sent on
     that connection (for the server's greeting: after the connection's streams were set up). A
     read that began in time is not cut off. On a connection that is neither encrypted nor
     compressed it is one read from the socket and can last its 120 s more, so a call never
     waits for the server longer than 420 s after the transport's last byte, whatever the
     server sends meanwhile. On an encrypted or a compressed connection the 420 s do not hold
     (known gap 7). The limit counts from the transport's last byte and is no total for a
     command or an operation, because everything the transport sends starts the 300 s anew. The
     upload of a message's text is therefore no answer, and the limit bounds neither the size
     of a message nor the time its upload takes; an upload has two answers, the go-ahead and
     the final reply. An answer that needs more than 300 s to arrive is cut off, however
     steadily it comes. By the reckoning of BUG-049's plan the largest answer is the list of a
     very large folder in a restore; over a link slow enough for it to take more than 300 s,
     that restore fails at each attempt (BUG-058). That reckoning is by size alone. A server
     that works on a command for more than 300 s and sends lines of progress meanwhile is cut
     off too; before v4 such a server could take as long as it liked. Two commands of the
     transport are searches: the restore's list of a folder's messages, and, in an upload, the
     search for the new message's id on a server that does not name it in its confirmation
     (where the server names it, with `APPENDUID`, the library takes it from the confirmation
     and does not search). If that second search is cut, the message is stored, the call throws
     and nothing is recorded. The backup is then tried again, and later backups begin with the
     same message: one more copy at each attempt, each meeting the same search, and what comes
     after that message in the run is held back, the other kinds of message included: a search
     that is cut is no refusal in the sense of Rule 6, and the run ends with it. By reading;
     run by nobody; whether a given server names the id is that server's
     to say (BUG-057). The 300 s, like the 120 s, are counted on a clock that does not advance
     while the phone sleeps; it does advance while the system has frozen the process, so a
     process that is frozen between its last byte and its next read for more than 300 s is cut
     when it runs again, although the answer may have arrived (general knowledge of the platform
     and a reading of the clock used; run by nobody).
   - **A call that a limit ends** fails as after any other I/O error. The operations that can
     throw do so with a `MailException`; a backup, and a restore whose check of the settings,
     opening of a folder or list of messages is ended, is then tried again and at last fails
     (CNTR-MODERNIZATION-004, Error Handling). The restore's import of one message body
     (`importMessageBody` in the code, which this contract does not list yet: CR-021) does not
     throw: it reports that message as failed. The library has then closed that folder and
     nothing opens it again, so no later message of the same folder is fetched: each fails.
     Before it fails, the library asks the server once more on another connection of the
     transport (a `NOOP` on a pooled one, or a new connection). With a server that answers,
     this is at once (seen in a probe); with one that does not, each later message waits for
     it again: for the reply to the `NOOP`, or for a new connection, with the time limits above
     and their known gaps 3 and 7 (read, not run). Messages of the other kind go on, and
     the restore ends as a success with a smaller count (rulings 209 and 211; BUG-058). What a
     later call on the same folder does after a call that a limit has ended, as after any other
     I/O error, is not promised: if the connection that should replace the cut one cannot be
     made, the next upload to that folder fails with a `MailException`, and a further one can
     throw an unchecked exception across the port (seen in a probe, with the server gone after
     the cut; as before v4; the engine makes no such call).
   - **Known gaps (rulings 208 to 211, 213, 215, 216).** They are the accepted limits (1) to (8)
     of CNTR-MODERNIZATION-004's Rule 9, with the same numbers. That rule's limits (9) to (11)
     (a call outside the mail transport; who can cancel a run; the threads that WorkManager
     shares with the workers) are not this contract's. A close
     does not end, or not at once, the calls of 1 to 4, and 5 is the close itself; no time limit
     ends those of 6 to 8. Bug record BUG-056 gathers the eight and says for each what would end
     it.
   - **Known gap 1: an encrypted connection whose close cannot write its closing alert** (TLS
     from the start, or after STARTTLS; the app's default). The transport holds only the TLS
     socket, and the close of a TLS socket writes a closing alert before it closes the socket.
     While that alert cannot be written, the close waits and ends nothing on that connection.
     Case (a): a thread is blocked in a write on the connection. A close does not end such a
     write, and `close()` itself does not return, until the write ends by itself: when the
     operating system gives the connection up; while the peer acknowledges without reading, not
     at all. Case (b): no thread writes, but the connection's send buffer is full, for instance
     with the end of an upload that the network has not taken, while the caller's thread already
     waits in a read for the server's reply. A close does not end that read either. The read
     ends by its own limit of 120 s. What follows depends on the kind of socket. With the engine
     kind, as far as it was run, the reading thread's own close of the connection returns and
     its call throws then; `close()` does not return, and the thread that called it stays in the
     close, with the socket, until the operating system gives the connection up. With a TLS
     whose second close waits behind the first, the reading thread stays in its own close of the
     connection, and its call does not return either, as in case (a). Which of the two the other
     kind of Android's sockets does, the one over the file descriptor, is not known. Case (b) is
     narrow by chance: it needs a message whose end fills the send buffer just when the network
     stops taking data. A mail server can aim for it, because it decides how many bytes it takes
     (reasoned in the security review of bug record BUG-049; run by nobody). Without a `close()`
     the same state is that of known gap 6. Both cases were seen in probes outside the app, on
     desktop TLS ("What was shown", (b)). In case (b) the read ended by its time-out with both
     implementations; with Conscrypt's engine socket the reading thread ended 117.5 s after the
     close began, and its own close of the connection returned within a millisecond; with the
     desktop Java runtime's TLS the thread then waited in its own close of the connection,
     behind the first close, and had not ended 131 s after the close began; with 8 KiB less in
     the send buffer the close took about 2 ms and released the reader. The file-descriptor kind
     was run nowhere.
   - **Known gap 2: a TCP connect in flight** is not interrupted. It ends by itself within the
     30 s for connecting, and the call throws then.
   - **Known gap 3: a host-name lookup** is not interrupted either and has no limit of the
     transport's; the connect follows it.
   - **Known gap 4: the adapter's pause** between two tries to open a folder it has just
     created (the pauses are 1, 2, 4, 8 and 8 s): the call throws at its next try.
   - **Known gap 5: a close that waits.** A transport closes its connections one after the
     other, on the thread that called `close()`. A close that waits holds back the closes
     behind it; at a cancel the connection on which another thread waits in a read can be among
     them. At the end of a backup the engine closes on the run's own thread, and nothing ends a
     close that waits there. Seen in a probe: an idle encrypted connection closed within a
     millisecond although its peer never answered the closing alert. A close whose closing
     alert cannot be written waits (known gap 1); a second close of such a connection, by the
     caller's own thread, waited behind it with the desktop Java runtime's TLS and returned
     within a millisecond with Conscrypt's engine socket.
   - **Known gap 6: a write that the server does not take** has no time limit, and a close ends
     it on an unencrypted connection only (known gap 1). On an encrypted connection the
     library's own close of the connection after an I/O error is such a write too: it runs on
     the caller's thread before the call throws, and it writes the closing alert first. When a
     read has ended by its time limit behind a full send buffer and no close by the engine came
     first, that close waits, the call does not return, and a later `close()` by the engine does
     not end it. Seen in two probes outside the app, the planner's and the plan gates', through
     the vendored library on the loopback address, with both desktop TLS implementations and a
     read time-out of 4 s or 5 s in place of the 120 s: after the time-out the calling thread
     stood in the library's own close of the connection; a later close by the app ended nothing,
     and with the desktop Java runtime's TLS it did not return either; the thread returned when
     the server dropped the connection. The same on the code as it was before v4. Not run on
     Android.
   - **Known gap 7: a read under way on an encrypted or a compressed connection.** There one
     read of the connection's stream can take many reads from the socket, each with its own
     120 s: until a whole TLS record has arrived, and for the first read until the handshake
     has ended; on a compressed connection until the stream can give out data. A server, or
     somebody on the network path who only delays the genuine bytes, can let them arrive a byte
     at a time and so keep that one read, and the call, far beyond the 420 s. No time limit
     ends it; a close does. The app asks for no compression; the library compresses all the
     same when the system reports no active network and the server offers it (read, not run).
   - **Known gap 8: a go-ahead that is repeated.** During an upload the vendored library sends
     the message's text each time the server asks for it with a continuation request, and what
     it sends starts the 300 s anew. A server that answers each text with another go-ahead
     instead of the final reply keeps one `appendMessages` call going without end. The login by
     XOAUTH2 has the same loop: for every continuation request that carries a challenge the
     library sends an empty line, which starts the 300 s anew, so a server that repeats the
     request keeps the check of the settings, and every operation that opens a connection, going
     without end (read, not run). Only the server can do either; on an unencrypted connection
     also somebody on the network path. No time limit ends them; a close does.
   - **Rule 6 stands.** An `appendMessages` call that a close or a time limit ends throws and
     returns no date, and the caller records nothing for that call. The cut can fall before the
     final `OK` of a message is read, or after it: in the search for the new message's id, or at
     a later message of the same call. In the first case the server may have stored the message,
     in the others it has. A later backup then uploads it again (Rule 6, "a message can be
     uploaded twice"). The exception is Rule 6's known gap of the same date: an MMS or a
     call-log entry that has the date of the entry of its kind stored just before it is not
     taken again after such a throw, so that a cut can leave it out of the backup for good; an
     SMS is taken again by the look-back record, with the exception named there (BUG-052). At a
     cancel a second copy needs that what the caller has in flight ("Who closes") does not end
     within the grace, counted from the cancel (for a transport that the engine first uses after
     the cancel: from that first use), and that the close then falls between the last byte of an
     upload and the return of the call: before the confirmation is read or, where the server
     names no id for the new message, in the search that follows it. That needs no slow server:
     an upload that is itself slow does it, and a server that is slow to confirm does it too.
     An upload does not begin late in the grace because the calls before it, the opening of a
     folder with its logins, took their time: when the folder is open the engine asks once
     more whether the run is cancelled, and a cancelled run begins no upload
     (CNTR-MODERNIZATION-004 v8, Rule 9; v5, CR-025, its part for bug record BUG-057, AC-1).
     If the call returns within the grace, the
     message is stored and recorded once. A cancel during an upload is an ordinary event, though
     not a frequent one (CNTR-MODERNIZATION-004, Rule 9, which names where such cancels come
     from). Reasoned from the code and seen in a probe outside the app ("What was shown", (b));
     no test of the app and no run on a device has produced such a cut, and nobody has seen a
     second copy in a mail account. What the check on a device measured, what of bug record
     BUG-057 is part of v5 and what is not: CNTR-MODERNIZATION-004, Rule 9; BUG-057.
   - **Implementations.** An implementation that makes no connection and wraps no other
     transport may keep the default `close()`, which does nothing. One that makes connections
     MUST override it: the default does not meet this rule for it. One that wraps another
     transport MUST override it too and pass the call on. A Kotlin class that delegates the port
     with `by` does not pass it on by itself, because the default is a method of a Java
     interface (the code review's reading at bug record BUG-049, not confirmed by a compile; no
     class of the app delegates the port today). A change of the mail library must preserve this
     rule (Backward compatibility): its adapter must close every connection from another thread,
     refuse new ones, and bound the server's answer.
   - **What was shown,** in four kinds that are not to be mixed. (a) By tests of the app (bug
     record BUG-049; ten tests), through the port, with the real adapter and library and real
     sockets on the loopback address, all unencrypted. A close ends a blocked read: a backup
     that is cancelled while it waits for a reply that never comes ends as a cancellation and
     gives its turn back within 5 s, the grace included. The 5 s are asserted and were kept (the
     whole test took 2.3 to 2.5 s in four runs); no fault that was put into the code makes that
     assertion the one that fails. A cancel during an upload that the server confirms half a
     second later cuts nothing: the message is recorded once, the next backup does not upload it
     again, and the thread of the close at a cancel closes nothing. No connection is left open
     after a backup, also after one whose upload the server refused. No connection is opened
     after a close, and every later operation fails with a `MailException`: the check of the
     settings, and a first and a second upload to a folder that was open. The limit for the
     answer cuts off a server that goes on sending whole lines and never ends its answer (with
     the limit set to 1.5 s), and does not cut off an answer whose reads each begin in time
     (with the limit set to 4.5 s: the final reply came 6 s after the transport's last byte and
     was not cut, because its read had begun before the limit ran out). Shown with transport
     doubles, not with the library: a backup cancelled in its second pass closes its second
     transport; a second pass that fails while the run is not cancelled keeps its mapping, and
     its transport is closed once, at the end. That this close runs on the run's own thread and
     inside the turn is asserted by that test, but none of the faults that were put into the
     code to prove the tests moves the close to another thread or behind the turn, so those
     words of the assertion are not proven. Nothing is tried near the 2 s of the grace: the
     server of the tests answers after half a second or never. Every test uploads SMS; that an
     MMS or a call-log entry is recorded only after its upload has returned rests on a reading
     of the same lines. (b) By probes outside the app, on a desktop Java runtime and the
     loopback address; none of them is a test of the app. The planner's (the plan of BUG-049;
     the library's classes, the desktop Java runtime's TLS and the engine kind of socket of
     Conscrypt's desktop build): on a connection that was encrypted from the start (not on one
     encrypted after STARTTLS) a close ended a read, a read in the middle of a record and a
     handshake within milliseconds; it did not end a blocked write, nor did the close return;
     and an idle one closed within a millisecond although its peer never answered the closing
     alert. On an unencrypted connection a close ended a blocked write. One read of an encrypted
     stream stayed blocked for about 20 s under a read time-out of 1 s while a record arrived a
     byte at a time. Twenty go-aheads made the library send a text twenty times. After a limit
     in one message body the later bodies of that folder failed at once, the server answering.
     After a close, three uploads to a folder that was open each failed with the library's
     checked exception; after a cut by the limit for the answer the same folder went on with the
     transport's other connection; with the server gone after that cut, the second upload failed
     with the checked exception and the third threw an unchecked one across the port ("A call
     that a limit ends"). A skip on the watched stream was refused after the limit. A close in
     which the close of one connection throws left none of the other connections open. In a
     model of the worker's helper a reply that came half a second after the cancel was recorded
     and nothing was closed under the work, and a reply that would have come after two and a
     half seconds was cut at 2 s. Without any close by the engine, a read that timed out behind
     a full send buffer was followed by the library's own close on the same thread, which waited
     (known gap 6). The plan gates' (the reports `expert-depth-check.md` and `plan-review.md`
     beside the plan; they ran the planned library code as it stood before ruling 213 changed it
     in three places: the check at the head of the opening of a connection, the skip, and the
     close of every connection although one throws): 30,000 runs of a backup's sequence of calls
     with a close at a random moment (12,500 unencrypted, 6,000 with the desktop Java runtime's
     TLS, 11,500 with Conscrypt's engine socket) left no connection open and never hung, and
     every run that the close cut ended with the library's checked exception and no other; a
     second race run of 6,400 rounds found no operation that succeeded after the close had
     returned. Through the library, with both TLS implementations, a close released a thread
     that waited for a reply within 0.3 to 3.5 ms and one that was opening a connection within
     36.2 ms (unencrypted: 73.5 ms at worst). A blocked write on an encrypted connection was not
     ended, and neither was a read behind a full send buffer: known gap 1, with its figures. At
     the plan gates' second round, on the library code as it was then planned, which is the code
     that was built: the races were forced again (9,500 rounds in the plan review, 23,000 runs
     in the depth check) without a connection left open, a hang or another class of exception;
     the worker's helper, run around the library, recorded an upload that was confirmed 0.3, 1
     and 1.9 s after the cancel and cut, at 2.0 s, one that was confirmed after 2.1 s or never;
     the state of known gap 6 was seen as the planner had seen it, and the same on the code
     before the fix; and in a model of a whole run with assumed delays, cancels at random
     moments left a message on the server unrecorded in none of 400 runs on a fast link and in
     32 of 400 on a mobile-like one, each of them after a cancel in the pass of a run's first
     message. (c) By reading or general knowledge only: a connect and a lookup in flight; the
     adapter's pause; the figure of 300 s, which is the default in the code; the grace near its
     2 s through the worker (the model in (b) is of the helper alone); when a cancel still
     leaves a second copy ("Rule 6 stands": a cancel early in a pass of the loop was run by one
     test of the app, with a transport double that waits in the opening of a folder and with
     no real socket (`CancelBeforeUploadTest`, story U-088; bug record BUG-057, AC-1), and
     three times on a device, where each run ended before an upload was recorded
     (CNTR-MODERNIZATION-004, Rule 9); nobody ran a large message on a slow link); that the
     close at a cancel has a thread of its own; that
     `close()` does not throw; the retry after a limit; the login by XOAUTH2 in known gap 8; the
     one place where the library skips on a connection's stream, which no input was found to
     reach; a connection that the library drops without closing it (two paths were read); after
     a close, the calls other than the three of (a): on a folder that was never opened, the list
     and the fetch of messages, and the import's report; a server that works on a search for
     more than 300 s; the third unchecked exception of Error Handling; the same date of an MMS
     or a call-log entry after a cut; a wrapper that does not pass `close()` on; what the limits
     and the grace do on a sleeping phone or in a frozen process; a connection encrypted after
     STARTTLS; a compressed connection; a restore beyond the library's part, and one whose
     server has stopped answering. Which kind of TLS socket Android makes was read in the
     platform's class files and sources (API 24, 26, 28, 29 and 33 to 37; not API 25, 27 and 30
     to 32): the engine kind, which is the one that ran in (b), by default from API 33 (Android
     13) on; at API 24 (Android 7) only the other kind, over the file descriptor, which is also
     the default at API 26, 28 and 29 (Android 8, 9 and 10). That other kind closes in another
     order (it interrupts the pending read and write first) and was run nowhere; and a phone's
     copy of the TLS library can be newer than the files that were read. And everything on
     Android but what (d) names: each of the cases of (b) could differ there. (d) On a device
     (the check of bug record BUG-049, `evidence/device-check.txt` beside its plan: a virtual
     device at API level 36, whose TLS socket is the engine kind by the reading named under (c);
     the owner's mail server over an encrypted connection; the build of the end gate). Ordinary
     backups ended in "Done", no line of a failed close was written, and the login of the next
     backup worked: the two streams and the close at a run's end did no harm there. That the
     connections were closed was not looked at. A manual backup was stopped once after its third
     message had been recorded, and three times in or before its first message. Each time the
     run ended as a cancellation within two seconds of the tap, the next backup was served, and
     no call was cut, because what was in flight ended inside the grace. So the grace was seen
     under the real WorkManager for a run that ends in time, and "Stop" was seen to reach the
     run's job. Not run there: a close under a call in flight, so that a close ends a read on
     Android's TLS is still shown by no run on Android; a replacing start and a stop by the
     system; anything of the known gaps. Measured there: the pass of a backup's first message
     lasted 2.1 to 3.0 s (ten backups), longer than the grace; the passes of later messages
     lasted 0.4 to 1.0 s (142 passes). Whether a message arrived twice in the mail account was
     not looked at: the counts are the app's own, which cannot show a second copy; with no call
     cut, none is expected.

## Error Handling

All cross-boundary failures are communicated as app-owned `MailException` (or a subtype), or as
`RequiresLoginException`, which is not a subtype of it (translation table; v3, CR-021); the known
exceptions are four: a malformed reply (Rule 6); a tagged reply to an `APPEND` that is no status
reply and has `[ALERT]` with a list behind it (Rule 6, "Throw"; reasoned, run by nobody; held by
BUG-061); a further call on a folder whose cut
connection could not be replaced (Rule 7, "A call that a limit ends"; v4, CR-024); and, in a
restore, a failure inside the reading of a message's body that is no I/O error, which the
library's parser throws on as an unchecked exception: a body that the MIME parser refuses, and a
`FETCH` reply that names the body before the message's `UID`, which is valid IMAP (by reading,
run by nobody; as before v4; BUG-058).
The adapter translates only the
library's checked exceptions, and nobody has searched the vendored library for every unchecked one; one
more stands in the adapter itself and is not reached today: `openFolder` for a kind of message that has
no folder name. `checkSettings`, `openFolder`, `getMessages` and `fetch` throw
`RequiresLoginException` too, although their clauses above name only `MailException`. It carries no
cause: what is said of `getCause()` below holds for `MailException`. The adapter never lets a k-9 `MessagingException` (or subtype) propagate to a consumer. The
original k-9 throwable is preserved as `getCause()` so existing diagnostic output continues to
work: `State.getDetailedErrorMessage()` (`State.java:42-57`) reads
`exception.getCause().toString()` for the "underlying=" suffix — behavior preserved (AC-5).
`closeFolders()` does not throw (it swallows per-folder errors today,
`BackupImapStore.java:80-84`); that is preserved so `finally { closeFolders() }` blocks
(`BackupTask.java:299-301`, `RestoreTask.java:152-154`) keep their current semantics.
`close()` does not throw either. A call that `close()` or a time limit of Rule 7 ends throws a
`MailException`, as after any other I/O error (v4, CR-023; the one operation that does not
throw is named there).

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
            // v5 (CR-025): this example leaves one catch out. The worker catches a
            // MessageRefusedException here, by its type, which only the upload throws, holds
            // the refused kind back for the rest of the pass and goes on with the other kinds
            // (CNTR-MODERNIZATION-004 v8, Error Handling).
        }
    }
} catch (XOAuth2FailedException e) {                     // app-owned (was k-9 XOAuth2AuthenticationFailedException)
    return handleAuthError(config, e);                   // branches on e.getStatus() == 400
} catch (RequiresLoginException | MailException e) {     // app-owned (was AuthenticationFailedException, MessagingException)
    return transition(ERROR, e);
} finally {
    transport.closeFolders();
}
// The worker that created the transport also calls transport.close(): when the run's work has
// ended; and, when the run is cancelled, from a thread of its own after a grace of 2 s in which
// that work may end by itself (Rule 7; v4, CR-023 and CR-024).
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
  value and Rule 6); v4 amended in place per CR-023 (the operation `close()` and Rule 7) and corrected in place per CR-024; v5 amended in place per CR-025 (the exception subtype `MessageRefusedException` for a message that the server refuses, and what Rule 6 says of a refusal) and in place per CR-027 (two sentences of Rule 7 on limit (11) of CNTR-MODERNIZATION-004's Rule 9). Status: approved.
