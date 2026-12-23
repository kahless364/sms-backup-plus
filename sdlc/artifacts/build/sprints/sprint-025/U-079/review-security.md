---
artifact_type: review-security
story_id: "U-079"
verdict: "PASS"                        # PASS / FAIL
agent: "Security Reviewer"
timestamp: "2026-12-23T01:30:00Z"
blockers: 0
warnings: 0
---

# Security Review: U-079

## Review Summary

Reviewed commit `9d4e48bf` (start `50480439`). The production change is a narrow `catch (SQLiteException)` in the cursor reader of
`SmsBackupWindow.entryOf(Cursor)` that returns the constant `[BLOB]`. It removes a data-driven denial of backup and opens no
practical new lever. No Critical, High, Medium or Low finding; five Info notes.

Read at the commit: `SmsBackupWindow.java`, `MessageConverter.java`, `BackupItemsFetcher.java`, `LateVisibleSmsCursor.java`, the
record writes of `DataTypePreferences.java`, `BackupQueryBuilder.java` (queries), `MessageGenerator.java`, `PersonLookup.java`,
`PersonRecord.java`, `HeaderGenerator.java`, `Sanitizer.java`, the conversion loop of `BackupWorker.kt`, the two test files and the
check tool. No Gradle, test or device command was run. Test and injection results quoted below are the story's recorded evidence.

## Verdict: PASS

Verdict: PASS

## Findings

Paths are under `app/src/main/java/com/zegoggles/smssync/`; line numbers are at `9d4e48bf`.

### Blockers

None (Critical: 0, High: 0).

### Warnings

None (Medium: 0, Low: 0).

### Info

**I-1. Shared key for rows that differ only in binary content (accepted limitation).**
`preferences/SmsBackupWindow.java:111-121`, key text built in the three-argument `entryOf`.

A second row is not uploaded only if all of these hold:
1. its date is the same millisecond as that of an earlier row;
2. its address and body are equal to the earlier row's after the mapping "binary value becomes `[BLOB]`" (so the rows differ only in
   the bytes of a binary value, or one holds a binary value and the other the literal text `[BLOB]` in that column);
3. the earlier row's key is already in the record when the second is selected: from an upload in an earlier run (including a split by
   the per-run limit), Skip, the upgrade seeding, a restore's write-ahead entry or a rejected-row entry. If both rows are selected in
   the same run, both are uploaded, because the late list is not de-duplicated (`service/BackupItemsFetcher.java:109-115`);
4. the second row is within the six hours below the watermark (or above it while the record holds an entry above it).

Who can create this: only a writer of the SMS provider (the default SMS app, a holder of the write app-op, system, root or shell).
An app without the SMS role cannot. A remote sender cannot store a binary value and does not choose the row's date.

What can be lost: nothing readable that the mail would have carried. A readable message can share a key with a binary row only if its
own text is literally `[BLOB]`. The row type and other columns are not in the key (U-070 design), so those of the second row are not
backed up. The same writer can already delete or rewrite any message directly. No action.

**I-2. A repeat upload on every run is not possible through address or body; the binary date case is unchanged.**
For a binary address or body the key from the cursor and the key from the converted row are equal: both take the text from
`getString` with the same fallback (`mail/MessageConverter.java:226-233`), a null gives null on both paths, and the merged look-back
cursor delegates `getString`, `isNull` and `getType` to the provider's cursor (`service/LateVisibleSmsCursor.java`). Rows the
converter rejects are recorded with the same key (`preferences/DataTypePreferences.java:137`).
A binary **date** gives no key, so such a row can be selected on every run. This is the known, older behaviour that the story excludes
(BUG-031, observations) and that AC-6 pins. It is not a finding of this story.

**I-3. The stored record is not weakened in any way that matters.**
The key of a binary row digests the date, the lengths, the other column and the constant `[BLOB]`. A holder of the preference file who
tries the constant learns that a row at that date had an unreadable column, and can then try candidate values for the other column, as
U-070's review already noted for guessable texts. The binary bytes are not in the digest at all, so the record reveals less about
that column than it does for a normal row. No address or text is stored; the entry format is unchanged. Growth is not affected: at
most one fixed-length entry per row, colliding rows give one entry, and pruning to the look-back window still applies. The constant
contains no separator character, and it is only digested, so it cannot corrupt the stored string.

**I-4. The fix is checked against a real binary value only under Robolectric.**
`p1` shows `SQLiteException` from a real BLOB in an in-memory database. Behaviour on a phone, across the provider's process boundary
and with a vendor's provider is UNVERIFIED (the implementation log says so; AC-16 records "not run"). The reason given, that a second
app writing to the SMS store would be needed, may be stronger than necessary: a root shell on a rootable emulator image might write
the value into the provider's database. I have not tried this. It does not affect the verdict.

**I-5. Nothing to report on the lever of attacker-chosen bytes.**
The bytes of a binary value never leave the database through this path. What reaches the mail is the constant `[BLOB]`: as the body,
or as the address in `X-smssync-address`, the synthesised unknown-sender address (local part encoded by `utils/Sanitizer.encodeLocal`),
the subject and the input of the Message-ID. Verbose logging of an address can print `[BLOB]` only. A restore of such a mail would
write the literal text, as the converter has done since before U-070; this is a fidelity limit, not an injection path.

## Questions from the review request

| # | Question | Answer |
|---|----------|--------|
| 1a | Can a crafted row hide another message? | Only under the four conditions of I-1; needs SMS provider write access; no readable text is lost |
| 1b | Upload on every run? | Not through address or body (I-2); binary date is known and unchanged |
| 1c | Corrupt or grow the record? | No (I-3) |
| 1d | Attacker bytes in mail, header or log? | No, constant only (I-5) |
| 2 | What does the catch swallow? | See below |
| 3 | Record content | I-3 |
| 4 | Scope | Confirmed, see below |
| 5 | Check tool | Confirmed, see below |
| 6 | Evidence hygiene | Clean, see below |

### The catch (`preferences/SmsBackupWindow.java:113-120`)

- It covers `isNull` and `getString` for one cell. `getColumnIndex`, cursor movement and window filling are outside it. Query errors
  and errors while filling a window, which are where a truncated or inconsistent read would show, therefore still propagate as before.
- `IllegalStateException` (unreadable row, closed or stale cursor) is not a `SQLiteException` and still stops the run (AC-7, injection
  M-B5).
- A subclass of `SQLiteException` raised by a cell read would also be absorbed. The converter already absorbs exactly the same at the
  same cells. In the key reader the result errs toward uploading: a key that does not match leaves the row selected.
- Nothing is logged in the catch: no content, address or exception message.

### Scope

`git diff --name-only 50480439 9d4e48bf -- . ':!sdlc'` lists only `SmsBackupWindow.java`, `SmsBinaryColumnFixtures.kt` and
`SmsBinaryColumnTest.kt`. No manifest, permission, build, dependency or shrinker change. No new log line or preference key.

### Check tool (`evidence/tools/u079_check.py`)

Imports only `os`, `sys` and `xml.etree.ElementTree`. It reads repository files by relative path and one JUnit XML file from the
directory given as an argument, and prints to standard output. It writes no file, starts no program and makes no network call. The XML
it parses is the project's own test output.

### Evidence hygiene (workspace and the two test files, `git grep` on the commit)

| Pattern searched | Hits | Where | Judgement |
|------------------|------|-------|-----------|
| E-mail address shape (dot and top-level domain) | 1 | `plan.md:105` | Benign: the app's fixed placeholder domain for unknown senders |
| User-profile folder followed by a separator | 0 | - | - |
| Host-name assignment | 0 | - | - |
| Application-data folder name | 1 | `plan.md:890` | Benign: the text of the hygiene scan pattern itself |
| Drive-letter paths, computer-name prefixes, the developer's name, Unix home paths | 0 | - | - |
| At-sign followed by a word (wider check) | many | both test files, `implementation-log.md`, `plan.md`, `plan-review.md` | Benign: annotation names; apart from `plan.md:105` above |
| Runs of ten or more digits (phone numbers) | many | test file, plan, plan review, depth check, mutation evidence | Benign: fictional 555 numbers, epoch-millisecond fixture dates and fragments of hashes and keys; no real number |

## Security Checklist

- [x] Input validation (unreadable provider values are handled; only `SQLiteException` is absorbed)
- [x] Path traversal prevention (no path handling changed)
- [x] Authentication/authorization (not touched; no manifest or permission change)
- [x] Data exposure (no new data stored, sent or logged)
- [x] Error handling (no information leakage)
- [x] No hardcoded credentials or secrets
- [x] Output encoding (the only new value on this path is a constant)
- [x] Dependencies unchanged
- [x] Approved security requirements (REQ-MODERNIZATION-002 transport, -004 credentials at rest) are not touched by this change

## Runtime Claims Verified

- [x] `## Runtime Claims` inventory read; declared empty with a reason (not omitted)
- [x] The security-relevant runtime claim (a binary value no longer stops a backup) has tests with recorded output: red at the start
      (`evidence/I1-red.txt`, 13 of 13 expected), green after the fix (`evidence/I2-green.txt`)
- [x] Probe design adequate within its stated limits: real exception from a real BLOB (`p1`); the other tests use a fixture that
      throws the same type, drive `BackupWorker.doWork`, and are shown falsifiable by seven injections
- [x] The one unrun check (device) names what is missing and has the narrower check `p1` (see I-4)
- [x] Inventory completeness: no security-relevant gap found
- [x] The committed tool and recorded steps show no write into the sibling plugin repository (helper scripts kept outside this
      repository were not read)
- [x] UNVERIFIED (escape-hatch) claims: behaviour of a binary value on a real phone or vendor SMS provider

## Phase Completion Report
---
story_id: "U-079"
phase: "security-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-079/review-security.md"
story_status: "in-progress"
current_build_phase: "security-review"
blockers: 0
warnings: 0
errors: []
---
