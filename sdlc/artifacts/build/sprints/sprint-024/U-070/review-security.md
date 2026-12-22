---
artifact_type: review-security
story_id: "U-070"
verdict: "PASS"
agent: "Security Reviewer"
timestamp: "2026-12-22T21:30:00Z"
blockers: 0
warnings: 4
---

# Security Review: U-070

## Review Summary

Reviewed commit `20035bfb` (start `fd70325a`), read from git objects and not from the working tree. No Gradle run, test or device command was executed. No Critical, High or Medium finding. The record holds a clear date and a 64-bit SHA-256 prefix per SMS, in the app-private default preferences file. All new query values are bound, the two new log lines carry counts only, and no remote sender can realistically suppress another message's backup. There are four Low findings, the most relevant being that the plan's privacy statement understates what a holder of the file can recover.

All `file:line` references are at commit `20035bfb`. Short paths: `preferences/` and `service/` are under `app/src/main/java/com/zegoggles/smssync/`.

## Verdict: PASS

## Findings

### Blockers

None (no Critical, no High).

### Warnings

- **L1 (Low) - The privacy statement understates recovery: a sender address can be recovered when the body is guessable.** `preferences/SmsBackupWindow.java:82-93,195-214`; plan section 2.5 says "They cannot learn: ... an address on its own (a guess needs address and body together)". The requirement to guess both together is correct, but it is not a barrier when both spaces are small. A reply such as "Ok" or "Yes" leaves only the number to enumerate (about 10^10 for a national numbering plan, times the size of a phrase list). A short-code template with a 6-digit code is about 10^5 x 10^6 = 10^11. These are feasible offline with one GPU (estimate from the search-space size, not measured). The clear date is part of the input, so it prevents precomputation but does not slow a targeted search, and the 64-bit prefix is long enough that a match is unambiguous. The plan's one-code figure (10^6 hashes when address and template are known) is correct. OWASP Mobile Top 10 2024 M6 (inadequate privacy controls) and M10 (insufficient cryptography). Classification: defer-justified — the fix is a correction to the recorded privacy statement, and exposure needs the app-private file or the owner's Android backup, whose holder normally has easier routes to the same messages.

- **L2 (Low) - Two mitigating facts in the plan do not hold for all entries: some digested messages were never uploaded, and entries can outlive 6 hours.** (a) `service/BackupItemsFetcher.java:77-78` (upgrade seed), `:150-159` (Skip seed) and `service/BackupWorker.kt:367` (rows the converter rejects, including contacts outside the chosen group) put entries in the record for messages the app did not send to the server, so "the same texts are in the owner's mailbox" does not apply to them. The seed query also has no contact-group clause (`service/BackupQueryBuilder.java:206-215`). (b) `preferences/SmsBackupWindow.java:166-172` prunes relative to the watermark, not the clock, and only when a record write happens. On a quiet phone, or with automatic backup off, the last window stays in the file indefinitely, so plan 2.5 item (a) "SMS received or sent in the last 6 hours" should read "in the 6 hours below the newest backed-up SMS". Android backup snapshots keep their own copy. Deleting an SMS from the phone does not remove its entry. Classification: defer-justified — the storage is bounded in size, holds no plaintext, and Reset or account removal clears it (`preferences/DataTypePreferences.java:225-239`).

- **L3 (Low) - A BLOB in `date`, `address` or `body` of a window row would abort every SMS backup.** `preferences/SmsBackupWindow.java:107-115` calls `row.getString()` with no `SQLiteException` handling, whereas `mail/MessageConverter.getMessageMap` catches exactly that case and substitutes `"[BLOB]"`. The exception would leave `getSmsItemsWithLookBack` (`service/BackupItemsFetcher.java:84-97`, which closes the cursor and rethrows) and is not caught in `BackupWorker.fetchAndBackupItems`. The window is fixed by the watermark, so the failure would repeat until Reset or Skip moved past the row; Skip reads the same columns through the same function (`service/BackupItemsFetcher.java:161-167`). A remote sender cannot store a BLOB in these columns; it needs a local app with SMS provider write access, or a corrupted row. Not probed. Classification: defer-justified — it depends on runtime provider behaviour and needs a local actor that could already delete or alter the messages.

- **L4 (Low) - A flood of SMS inside the window costs quadratic CPU and write volume per run.** `preferences/DataTypePreferences.java:106-132` parses, sorts, prunes and rewrites the whole record for every uploaded row; `preferences/SmsBackupWindow.java:66-72,142-159` parses two longs per comparison. The window query has no LIMIT (`service/BackupQueryBuilder.java:188-199`) and `service/BackupItemsFetcher.java:85-108` hashes every window row twice per fetch. The plan states about 388 MB of added writes for 5,000 messages in 6 hours with no per-run limit (section 2.6), and that the stress case was not measured. A remote attacker must pay for and deliver thousands of SMS within 6 hours to reach it. The per-run limit bounds the uploads per run but not the window rows read and hashed. No message is lost by the flood alone: late rows are taken before forward rows, and late uploads do not move the watermark. Classification: defer-justified — the cost is stated and accepted in the plan and needs an improbable delivery volume.

### Info (no action required, no classification)

- **I1 - A transient provider error is treated as "no rows".** `service/BackupItemsFetcher.java:203-221` returns an empty cursor on `SQLiteException` or `NullPointerException`. For the upgrade or Skip seed this writes the marker over an empty seed (effect: duplicates within the window). For the window query the forward query still runs and can move the watermark, so a late row near the lower edge could drop out. This is an availability and integrity matter for code review, not an attacker path. The two existing `Log.w` calls it reaches log the platform exception; the new selections contain only `?` placeholders.
- **I2 - A failing restore insert leaves write-ahead entries.** `service/RestoreWorker.kt:464-465`: if inserts keep returning null, entries dated above the watermark are never pruned, so the record grows with the size of the restore (about 31 bytes each). No content is exposed and nothing on the phone is suppressed.
- **I3 - Story artifacts and code differ on the record's text form.** The plan's assumption ledger says one `date:digest` per line; the code (`preferences/SmsBackupWindow.java:151-159`) and plan section 2.3 use commas.

## Assessment by review question

### 1. The record as stored personal data
- **Written:** `sms_backup_record` = comma-separated `<date in ms, in clear>:<16 hex chars>`; `sms_backup_record_version` = 1. The digest is one unsalted, unkeyed SHA-256, truncated to 64 bits, over `millis|len(address)|address|len(body)|body` as UTF-16 code units, big-endian. No address or text is stored.
- **Where:** the default `SharedPreferences` file (`Preferences.java:67`, private mode), plain XML, not the encrypted credential store. It sits next to `max_synced_date`.
- **Lifetime and bound:** entries dated above `watermark - 6 h`; no count cap; removed by Reset and account removal (`clearLastSyncData`), app data clear or uninstall. See L2.
- **Android backup:** `app/src/main/AndroidManifest.xml:81-82` sets `allowBackup="true"` and `fullBackupContent="@xml/backup_descriptor"`; `app/src/main/res/xml/backup_descriptor.xml` excludes only `credentials.xml` and `pinned_certs.xml`. There is no `dataExtractionRules`, and `targetSdkVersion` is 35. The record is therefore included in Android's backup and device transfer, as the plan says. That `fullBackupContent` also governs on Android 12+ when `dataExtractionRules` is absent rests on platform behaviour I did not probe.
- **Keyed or slower digest:** not warranted as blocking. A key kept with the file protects nothing; a non-exportable Keystore key would break AC-17 on a new phone. PBKDF2 raises the cost by about 10^4, which does not protect a single 6-digit code but would matter more for the search in L1 than the plan suggests. The decision (one SHA-256, no key, no stretching) is implemented as written.

### 2. Digest construction and crafted collisions
- **Encoding:** total and one-to-one over (parsed date, address, body) for Java strings. The decimal date ends at the first `|`, and each variable field is preceded by its length, so delimiters inside a field cannot shift boundaries. Code units are written by hand, so no charset substitutes unpaired surrogates (`SmsBackupWindow.java:195-214`; vectors in `SmsBackupWindowTest`). `null` and `""` are conflated by design. The ruling is met.
- **Remote suppression:** the match is on the whole `date:digest` string. The sender controls the body and, subject to the carrier, the originating address. The sender does not control the inbox `date`, which the phone assigns at receipt (platform behaviour, not probed). To suppress a victim message the attacker needs an entry with the same millisecond and the same 64-bit prefix for a different (address, body): a second preimage of about 2^64 work per target, against a message and a millisecond the attacker does not know in advance. A birthday collision between two of the attacker's own messages only loses the attacker's message. Not a practical data-loss attack. Messages identical in date, address and body share a key (accepted case SC-6); no content is lost by that.

### 3. Injection
- `buildSmsWindowQuery` and `buildSmsSeedQuery` bind the lower bound, the watermark and the draft type as `selectionArgs`; `String.format` inserts only column-name constants.
- The contact-group clause (`BackupQueryBuilder.java:150-164`, unchanged) concatenates an integer constant and `Long` ids from the contacts provider. It is not injectable.
- The sort order is a column constant. The `LIMIT` is an `int` computed from the preference and a count. An overflow of `remaining + countAbove` would need a limit near `Integer.MAX_VALUE` and would only remove the limit.

### 4. Logging
- The commit adds three `Log.i` calls in `BackupItemsFetcher.java`: the seed line for upgrade (`:79`) and for Skip (`:156`), and the selection line (`:117`). All format integers only.
- No other `Log.` call is added or changed. `MailTransport.java` changes a comment only. `SmsBackupWindow`, `DataTypePreferences`, `LateVisibleSmsCursor` and `RestoreWorker` add no logging. The one exception message added (`IllegalStateException("SHA-256 unavailable")`) has no row data.

### 5. Resource use and malformed rows
- Flood: see L4. Late rows count against the per-run limit; the plan's stated limitation (a concurrent prune between the two record reads) costs duplicates, not loss.
- Null date: excluded by the SQL range and `entryOf` returns null. Non-numeric date: `NumberFormatException` is caught. Negative or very large `long` dates round-trip through `parse`; a date outside `long` returns null. Null address or body: treated as empty. Watermark at or below 0: no look-back and no pruning. A corrupt record entry is skipped by `isEntry`. BLOB columns: see L3.
- A far-future date raises the watermark and empties the window. The forward query already behaved this way, and the new `max(stored, confirmed)` only keeps that value from being lowered.

### 6. Restore path
- **Records:** the digest of the SMS about to be inserted (inbox or sent, not already present per `smsExists`), before the insert. It writes neither watermark nor marker.
- **Trust assumption:** items in the user's own mail account under the SMS folder are trusted. Anyone who can write there can already inject messages into the phone through a restore.
- **Poisoning:** a crafted item suppresses only a phone row with exactly the same millisecond, address and body. Such a row's content is then already in the mailbox item, so no information is lost. A crafted future date can raise the watermark and stop later SMS backups; restore did that before this change (the raise is unchanged), so it is not this story's defect.

### 7. Tests and evidence hygiene
`git grep` on the commit over the U-070 sprint folder, the seven new test files and (for the mail pattern) `MailTransport.java`:

| Pattern | Matching lines | Where | Assessment |
|---|---|---|---|
| `@[A-Za-z0-9-]+\.[a-z]{2,}` | 2 | `MailTransport.java:2`; `plan.md:623` | Upstream licence header; a Kotlin annotation. Benign |
| `Users[/\\]` | 0 | - | - |
| Application-data folder name | 0 | - | - |
| Current Windows user name, host name, git e-mail address (literal) | 0, 0, 0 | - | - |
| Drive or profile path forms, `hostname` | 1 | `plan.md:3758` | The scan script's own pattern text. Benign |
| `DESKTOP-`, `LAPTOP-` | 0 | - | - |
| `.local` | 23 | `LateVisibleSmsRegressionTest.kt:121,122,124,126,127`; `evidence/I1-ac6-capture.txt:1,2,4,6,7`; `evidence/I1-red-message.txt:9,10,12,14,15,23`; `evidence/mutations/M-L5-message.txt:85,86,88,89,90,92`; `plan.md:163` | Synthetic Message-IDs on the app's own `sms-backup-plus.local` domain and the captured fixture mail (fictional numbers). Benign |

Phone-number-shaped strings are fictional `+1555...` numbers and the test placeholder `+44 PRIVATE ADDRESS`; other long digit runs are epoch timestamps, parts of git hashes and a fixed test reference id. No real personal data found.

### 8. Build and manifest
`git show --name-only 20035bfb` lists only `README.md`, `app/src/main/java/`, `app/src/test/` and `sdlc/`. No Gradle file, properties file, dependency verification file, resource, manifest, permission, repository or signing change. No new dependency.

### Known defects
I saw nothing in this change that makes BUG-024, 025, 026, 027, 029 or 030 worse in a security sense. The change adds no verbose or debug line that writes an address.

### Security requirements
REQ-MODERNIZATION-020 (approved) and the story's AC-22 are the governing privacy statements; the record holds a date and a truncated digest per row and nothing else, as AC-22 requires. No finding contradicts the transport-security or credential-encryption requirements (REQ-MODERNIZATION-002, 004): the commit touches neither path.

### Security Checklist

- [x] Input validation (malformed rows handled; one Low gap for BLOB columns, L3)
- [x] Path traversal prevention (no file path is built from input)
- [x] Authentication/authorization (no change)
- [x] Data exposure (digest only; Low findings L1, L2)
- [x] Error handling (no information leakage)
- [x] No hardcoded credentials or secrets
- [x] Injection: all new query values bound
- [x] Sensitive data at rest: app-private; not encrypted, as decided in the plan and accepted here
- [x] Dependencies: unchanged

### Runtime Claims Verified

- [x] `## Runtime Claims` inventory read in `implementation-log.md` (seven claims)
- [x] Every declared claim has a probe or an escape-hatch justification. Claims 1-5 name a test and its mutations; AC-22 has `ac22_logLinesCarryCountsOnly_noAddressOrBodyAnywhere` (`LateVisibleSmsBackupTest.kt:458`), recorded PASS in `evidence/I9-story-cases.txt:21`. I read the tests and evidence lines and did not re-run them.
- [x] Probe design adequacy: adequate for what each claims. Limits, as disclosed in the log: one JVM, a thrown exception stands for process death, and the restore race is fixed on one thread. The AC-22 test is falsifiable (distinctive strings, expected lines asserted); it does not assert that logs omit the digest or account name, which I confirmed by reading the code.
- [x] Escape hatches: claims 6 and 7 are not verified (below). I judge neither security-relevant: no confidentiality, authorization or remote-attacker boundary depends on them. Claim 6's justification itself says a narrower probe looks feasible, so it would not meet the adequacy bar if it were classed as security-relevant; the orchestrator may want that test added later.
- [x] Inventory completeness against security-relevant runtime ACs: AC-22 is covered by a test but is not listed as a claim; the evidence exists, so this is not a gap in proof.
- [x] No probe wrote into `../amp`: the probe command and artifacts reference only this repository.
- [x] UNVERIFIED (escape-hatch) claims: **claim 6** (overlapping backups, or a backup and a pruning restore, lose no SMS and cost at most one duplicate per row) and **claim 7** (a process kill during `commit()` leaves the old or the new file, never a mix). Both remain UNVERIFIED.

## Phase Completion Report
---
story_id: "U-070"
phase: "security-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-024/U-070/review-security.md"
story_status: "review"
current_build_phase: "validation"
blockers: 0
warnings: 4
errors: []
---
