---
artifact_type: review-security
story_id: "U-080"
verdict: "PASS"
agent: "Security Reviewer"
timestamp: "2026-12-23T00:00:47Z"
blockers: 0
warnings: 0
---

# Security Review: U-080

## Review Summary

Commit `818ebb06` (start `aaefb4e8`) is test-only. No production code, manifest, build file, dependency, verification metadata or proguard rule changes. Moving one test to in-memory preferences removes no security check that only that test made. The two evidence tools are read-only, and no personal or machine identifier was found in the story's committed folder.

## Verdict: PASS

Verdict: PASS

## Findings

### Blockers (Critical / High)

None.

### Warnings (Medium / Low)

None.

### Info

- **I-1. Scope confirmed.** `git diff --name-only aaefb4e8 818ebb06 -- . ':!sdlc'` lists only `LateVisibleSmsOverlapAndGuardsTest.kt` and `SmsBackupRecordSizeTest.kt` (both under `app/src/test/java/com/zegoggles/smssync/service/`). `aaefb4e8` is the direct parent. `InMemorySharedPreferences` goes from `private` to `internal` inside the test source set, so it is not shipped. Its body is unchanged in the diff.
- **I-2. No unique security check removed.** Details are in the next section.
- **I-3. Evidence tools are confined.** Details are under "Evidence tools".
- **I-4. Evidence hygiene is clean.** Details are under "Evidence hygiene".
- **I-5. Observation outside this diff (no action needed for U-080).** The final loop of `ac22_logLinesCarryCountsOnly_noAddressOrBodyAnywhere` in `LateVisibleSmsBackupTest.kt` checks that each record entry is a date and a 16-hex digest. It does not first assert that the record is non-empty, so it would pass on an empty record. Other tests assert real-file record contents (B22, for example), and U-080 does not change this.

## The record and the real storage path

**What the record is** (`preferences/SmsBackupWindow.java`): one string preference, `sms_backup_record`, holding comma-separated `<date>:<digest>` entries. The digest is the first 16 hex characters of SHA-256 over the length-prefixed date, address and body. It holds no address and no text. It is meant to live in the default preferences file, next to the SMS watermark, so that Android's app backup copies both together.

**What the test sees:** after each of the 200 backups, exactly 50 entries built from synthetic rows (generated `+1555...` numbers and `run N message M` bodies) in the in-memory object. It reads only the entry count and the serialised length. It asserts nothing about entry format, content, file name, file mode or backup inclusion. The old version did not either. Its only implicit location check was that 50 entries could be read back through the default-file accessor.

**The real storage path is still covered** by unchanged tests:

| Property | Test still using the real default file |
|----------|----------------------------------------|
| The record is written there and read back, pruned at the boundary | `LateVisibleSmsBackupTest.ac20_pruning_entryWMinus1msBelowKeptAndSuppresses_entryExactlyWBelowRemoved` (B22) |
| Watermark and record are written in one `commit()`, with no `apply()` | `ac10_deathAfterTheServerConfirmed_...` (a counting decorator over the default preferences) |
| No address or body in any default-preferences value or in DEBUG-and-above log lines; entries are date plus digest | `ac22_logLinesCarryCountsOnly_noAddressOrBodyAnywhere` |
| The record is in a preferences file that `backup_descriptor.xml` does not exclude | the `moveToAnotherPhone` helper in `LateVisibleSmsSkipResetRestoreTest.kt`, which asserts the default file is not excluded and that a copied file holds `RECORD_KEY` |

The new test cannot pass by reading the wrong store: the exactly-50 assertion fails on an empty record. The committed mutation log records both injections failing this test at backup 2 (100 entries instead of 50). I read that record; I did not re-run it.

## Evidence tools

| Tool | Reads | Writes | External programs / network |
|------|-------|--------|-----------------------------|
| `evidence/tools/anchor_check.py` | four fixed repository-relative source files; takes no arguments | standard output only | none (imports `sys` only) |
| `evidence/tools/case_time.py` | one JUnit XML, `TEST-<fqcn>.xml` in the results directory given on the command line | standard output only | none (imports `os`, `sys`, `xml.etree.ElementTree`) |

Neither uses `eval`, `exec`, `subprocess`, sockets or a file opened for writing. `case_time.py` prints case names, times, the suite name and the timestamp, and never reads the XML's host-name attribute. Both are documented to run with `-I`.

## Evidence hygiene

`git grep` on `818ebb06` over `sdlc/artifacts/build/sprints/sprint-024/U-080/`. The scan covers the whole folder at that commit, including the earlier-committed plan and gate documents.

| Pattern | Hits | Assessment |
|---------|------|------------|
| e-mail shape `@name.tld` | 0 | |
| `Users/` or `Users\` | 0 | |
| `hostname=` | 0 | |
| application-data folder names | 1: `plan.md:593` | benign: the hygiene command's own pattern text |
| drive-letter paths; `/c/` or `/home/` paths | 0 | |
| `DESKTOP-`, `LAPTOP-`, `.local` | 0 | |
| user's name or employer (case-insensitive) | 0 | |
| this machine's host name and user name, taken from the environment and never printed | 0 | also 0 in `app/src/test` and in the commit's added lines |
| broad phone-number shape (long digit runs) | 25 lines, none a phone number | see below |
| credential words or key headers | 1: `contract-verification.md:109` | benign: the word "secrets" in a contract's title |

The 25 digit-run hits:

- **Timestamps and dates:** `contract-verification.md:10,22`; `evidence/I0-start.txt:1`; `evidence/I0-time.txt:2`, `I1-time.txt:2`, `I2-time.txt:2`, `I4-time.txt:2`; `evidence/mutation-log.md:7,18,33,35,48`; `expert-depth-check.md:17,18,49`; `implementation-log.md:6`; `plan-review.md:10`; `plan.md:8,10`.
- **Git blob ids:** `evidence/I0-start.txt:5`; `plan.md:569`.
- **Synthetic epoch-millisecond values in assertion messages:** `evidence/M-L13a-messages.txt:1,2,3`; `evidence/M-U80-messages.txt:1`.

No JUnit XML file is in the folder.

## Basis and limits

- **Read:** the diff; the changed size test; the in-memory class; the harness, transport double and counting decorator in `LateVisibleSmsFixtures.kt`; `SmsBackupWindow.java`; the real-path tests named above; both tools; the implementation log and mutation log.
- **Requirement:** REQ-MODERNIZATION-020 (approved), AC-23 only, for the size bound. I did not re-review the other approved requirements, because no production behaviour changes.
- **Not run:** Gradle, builds, tests and device commands, as instructed. Test results and run times are the developer's record.
- **Dependencies:** none added or changed, so no new dependency risk. No audit of existing dependencies was done.

### Security Checklist

- [x] Input validation: not affected (no production change)
- [x] Path traversal prevention: the tools take only developer-supplied paths and write nothing
- [x] Authentication/authorization: not affected
- [x] Data exposure: synthetic data only; no identifier in committed evidence
- [x] Error handling (no information leakage): not affected

### Runtime Claims Verified

- [x] `## Runtime Claims` is declared as "None" in `implementation-log.md`
- [x] The story has no security-relevant runtime-behaviour criterion, so no probe or escape hatch is required
- [x] No probe design writes into the sibling plugin-source repository; the recorded work folder was the session scratch folder
- [x] UNVERIFIED (escape-hatch) claims: None

## Phase Completion Report
---
story_id: "U-080"
phase: "security-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-024/U-080/review-security.md"
story_status: "in-progress"
current_build_phase: "review"
blockers: []
warnings: []
errors: []
---
