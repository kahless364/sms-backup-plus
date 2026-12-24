---
artifact_type: review-security
story_id: "BUG-045"
verdict: "PASS"
agent: "Security Reviewer"
timestamp: "2026-12-24T20:05:00Z"
blockers: 0
warnings: 4
---

# Security Review: BUG-045

## Review Summary

Reviewed the uncommitted change on `a569a1e4`: `MainViewModel.kt` (blob `b70e0d00`), the new `FinishedRunScreenTest.kt` (blob `aaccd8d4`), the workers, the status row, the IMAP append path, the evidence and its tool. Nothing was built or run.

The change is safe: it reads integers the app's own workers wrote, shows them as text, and adds no surface, log line or stored content. The nine-test probe output in the evidence matches what the log says.

The line it now fills has one weakness that lies outside the diff. **The IMAP library does not check whether the server accepted an upload (SR-1).** A refused message is counted, the watermark moves past it, and the screen now says it was backed up. It is old, it is rated Medium (reason below), and it deserves a high-priority bug record.

Short names: `…` = `app/src/main/java/com/zegoggles/smssync`; `VM` = `…/activity/MainViewModel.kt`; `Row` = `…/activity/StatusPreference.java`; `Imap` = `k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap`.

## Verdict: PASS

**PASS WITH FINDINGS.** No Critical or High finding. One Medium, three Low, five Informational.

## Findings

### Blockers

None (no Critical, no High).

### Warnings

| Id | Severity | Place | Finding | Origin | Recommendation |
|----|----------|-------|---------|--------|----------------|
| SR-1 | Medium | `Imap/ImapFolder.java:1179-1233`; `…/mail/transport/K9MailTransport.java:197-207`; `…/service/BackupWorker.kt:474-483`, `:405`; shown by `VM:249`, `Row:349-350` | A refused `APPEND` is treated as a success. The loop reads until the tagged reply (`:1181-1194`) and never tests it for `OK`. A `NO` or `BAD` (for example over quota, or message too large) falls through to a `UID SEARCH` (`:1225`), which finds nothing and returns null. Nothing throws. The only `OK` test is in `ImapResponseParser.java:119-123` (`readStatusResponse`), which `APPEND` does not use. The worker then advances the watermark and counts the message, so it is **not tried again**, and the screen says "Successfully backed up N item(s)" | **Pre-existing**, in unchanged code. Before this change the row said "Done" and "There were no items to backup.", which also read as "all is saved". The change makes the false statement explicit. Read, **not reproduced** | **New bug record, priority high**: throw on a tagged reply that is not `OK`, with a test on the real adapter. Not a fix for this work item |
| SR-2 | Low | `VM:293-297`; `Row:368-372`; `…/service/RestoreWorker.kt:522-525`, `:330-341` | A restore that loses its connection part-way ends as a success. The number is truthful (rows inserted), but "Successfully restored k items" says nothing about the rest. Before, it said 0 | **Pre-existing**: BUG-036 | Bug record BUG-036; add that the row now shows a positive number with "Successfully" |
| SR-3 | Low | `VM:297`; `Row:372` | "(0 dups)" is stated whatever was skipped. A wrong number that reads as a fact | **Pre-existing**, kept on purpose (ruling 188) | Bug record, the one ruling 188 raises at the close |
| SR-4 | Low | `VM:248-251`; `Row:344-354`; `…/service/BackupWorker.kt:406-414` | "Successfully backed up N item(s)" is true for N but not for "everything". (a) With a limit per backup, rows that convert to nothing lower N below the limit, so no "restart to continue" hint appears although messages remain. (b) A run whose SMS look-back got no answer takes no SMS (ruling 92) and still reports the MMS or calls it uploaded. (c) The line has no time and no automatic run updates it, so it can stand while later automatic backups fail (BUG-032 item 4) | (a) to (c) **pre-existing** behaviour, newly worded with a number | Accepted for this item: each needs a decision on what the screen shows. Add (b) and (c) to BUG-032 item 4 |

- SR-1 — Classification: defer-justified — it is in the vendored IMAP library, outside the diff, and needs a behaviour change with its own test.
- SR-2 — Classification: defer-justified — BUG-036 already records it.
- SR-3 — Classification: defer-justified — the worker would have to report a new value, which IC-1 rules out here.
- SR-4 — Classification: defer-justified — it needs a design decision on the status line.

**Why SR-1 is Medium, and the judgement in it.** No attacker gains anything: TLS keeps outsiders from injecting a reply, and a hostile server could drop mail after an `OK` anyway. It needs a server refusal, the originals stay on the phone, and this change alters nothing that is stored or marked. As a product defect it is serious: messages can be left out of the backup for good. If the project rates silent backup loss as High in its own right, it is still not caused by this work item.

### Informational

| Id | Place | Note | Recommendation |
|----|-------|------|----------------|
| I-1 | `VM:293-297`, `:248-251` | Forging a count: no path from outside was found (question 1) | Accepted |
| I-2 | `…/activity/MainActivity.java:526-532`, `:550-558` | The exported main activity reads the extra `permissions` from any intent; granted results start a manual backup. Another app can so choose *when* a run happens, not what its counts are | Already BUG-035 item 1 |
| I-3 | `VM:143-147`, `:203-212` | That a second tap cannot deliver the last run's count is **inferred** from WorkManager's executor order (depth check, point 2) and not tested. If it were wrong, the old count would show as the new run's result and observation would stop | Accepted; named as inferred |
| I-4 | `evidence/tools/bug045.py:174-177` | `restore <WORK>` checks the saved copy but not the file it overwrites. Run again later with the old work folder, it would replace later uncommitted edits of `VM`. After a commit that changes `VM`, `fix` and `inject` refuse, but `restore` does not | Accepted: a one-off evidence tool |
| I-5 | `sdlc/.skill-context.json` | Untracked, not part of the work item (times and step names only) | Leave it out of the commit |

## The Five Questions

### 1. Can the counts be forged? Not from outside the app, as far as read

| Route | Result |
|-------|--------|
| Another app, WorkManager components | The merged manifest (saved by U-087, unchanged since in the sources) exports `SystemJobService` (needs `BIND_JOB_SERVICE`) and `DiagnosticsReceiver` (needs `DUMP`). Neither writes output data |
| Exported `BACKUP` receiver (`…/receiver/BackupBroadcastReceiver.java`) | Ignored unless third-party integration is on. It enqueues `BROADCAST_INTENT`, which the screen does not observe (only `MANUAL`, `SKIP`, `RESTORE`). It passes no data from the intent |
| Intent extra to the main activity | Only the permission request (I-2). No extra reaches a worker's result |
| Cloud backup or device transfer | `res/xml/backup_descriptor.xml` excludes only `credentials.xml` and `pinned_certs.xml`, and on Android 12+ a transfer skips it (BUG-042). WorkManager keeps its database in the no-backup folder, which is never copied (WorkManager behaviour recalled, not read; the platform rule is recorded in BUG-042) |

Someone with root or debug access to the app's data could write anything, and could then do far worse.

**Worst effect of a bad value:** a wrong number on the owner's own screen. The finished branches use a count only as text: an equality test with the limit and two sign tests (`Row:347-353`), a plural lookup (`Row:350`, `:368-372`) and `%d` arguments. No allocation, no index, no write, no progress bar (it is reset to 0, `Row:455`). The format strings are resources, the values are `Int` arguments, and `getInt` gives the default for a missing key or another type.

- Negative backed-up count: the second line is empty (`setText(null)`); -1 with no limit set gives "Maximum of -1 items …" (seen in `evidence/M-4.txt`'s injection).
- Negative restored count: "-2 items" (`M-7`). Huge values: a large number. Nothing crashes.

### 2. Information shown or logged: nothing new

- The diff adds no log line, string, notification or field. Only integers reach the state.
- Memory: the state in `SyncStateRepository` now holds real counts instead of zeros. Disk: the row's saved instance state already held the detail text; it now holds a count.
- The existing verbose line `backupStateChanged:` (`Row:229`) and its restore twin print the state, now with real counts. The worker already logs `backedUp=N`. Counts only.

### 3. Does the screen claim more than happened?

| Case | What the worker does | What the screen says | Judgement |
|------|----------------------|----------------------|-----------|
| Upload accepted | Counts after the append returns (`BackupWorker.kt:398`, `:405`) | "backed up N" | Correct |
| Upload refused by a tagged `NO`/`BAD` | Counts it all the same | "backed up N" | **Overstates: SR-1** |
| Connection lost during an append | Throws; the batch is not counted; retry | See next row | Correct |
| Run fails after some uploads, retry pending | `Result.retry`: state `ENQUEUED`, mapped to nothing | The last running text stays | Not a success claim; unchanged |
| The retry succeeds | Counts this attempt only | N lower than the total, or "no items" | Understates |
| Retry refused (backoff limit), or login failure | `Result.failure` | "Error" or the login text; no count | Correct |
| Token refresh mid-run | The count starts again at 0 | N lower than the total | Understates |
| Cancelled after some uploads | `CANCELLED` | "Canceled", "0/0 items successfully backed up." | Understates (ruling 188) |
| Stopped at the limit | N equals the limit | Limit hint | Correct; see SR-4 (a) |
| Some rows convert to nothing | Not counted | N | Correct for N; SR-4 (a) |
| SMS could not be read | Takes no SMS, succeeds | "no items", or N of other types | SR-4 (b) |
| Skip | 0 and 0 | "There were no items to backup." | Says nothing was saved; ruled |
| Nothing new | 0 and 0 | "There were no items to backup." | Correct |
| Success without data | Default 0 | The same | Understates at worst |
| Restore, connection lost | Success with rows inserted | "restored k" | SR-2 |
| Restore retried in a new worker | Counts this attempt's inserts | k lower than the total | Understates |
| Restore with duplicates | Does not report them | "(0 dups)" | SR-3 |
| Restore failed or cancelled | Unchanged branches | "Error", or "0/0" | As before |

The only route found to "stored on the server" being false is SR-1.

### 4. No new surface: confirmed

`git status` and `git diff --stat` show one changed production file (12 insertions, 4 deletions) and one new test file, plus records under `sdlc/`. Manifest, resources, permissions, exported components, network code, credential handling, Gradle files, verification metadata and the vendored module have no change. Neither worker changes.

### 5. Test file, tool and evidence: clean

- Searched the test file, `evidence/` with `tools/`, the log, the plan and the gate reports for the user and host names, profile and drive paths, mail addresses, addresses of hosts, and key or credential words. Hits are code names (`SecretStore`), the scan command in the plan, `\n` in strings, and a public Gradle documentation address. No private value.
- The one phone number is in the 555 form and obviously fake. The message bodies are dummies. The test's transport is a recording double; no network.
- The tool writes only `VM` (`fix`, `inject`, `restore`) and `<WORK>/MainViewModel.kt.fixed` (`fix`). `state`, `judge` and `cover` write nothing. It deletes nothing, starts no process and uses no network. `fix` and `inject` check blobs first and refuse on a mismatch. See I-4. Its blob is the one the log names (`ad2b1ddd`).
- No `__pycache__` or `.pyc` under `evidence/`.

## Security Checklist

- [x] No hardcoded credentials or secrets
- [x] Input validation on all user inputs: no new input; output data is typed with defaults
- [x] Output encoding prevents injection attacks: integers into resource formats
- [x] Authentication tokens handled securely: not touched
- [x] Authorization checks on all protected resources: not touched (I-2 is old)
- [x] Sensitive data encrypted at rest and in transit: not touched
- [x] Error messages do not leak internal details: unchanged
- [x] Dependencies: unchanged; no new one (no vulnerability database was consulted)

## Runtime Claims Verified

- [x] `## Runtime Claims` read: two claims, each with a design, a command and raw output
- [x] Every declared claim has an embedded probe; no escape hatch
- [x] Probe design adequate. Claim 1 runs the app's own path with the real workers and has controls that fail (`I1`, `M-2`). Its limit is stated: the test library with an in-memory database, no device. Claim 2 was never seen failing, as stated; the running branch is unchanged
- [x] Completeness: no security-relevant runtime criterion is missing. The second tap is declared as inferred and not claimed (I-3)
- [x] No probe wrote into `../amp`: the tool names only this repository and the work folder
- [x] UNVERIFIED: no escape-hatch claim. **AC-6 (device) was not run** and is not reported as verified

## What Was Not Checked

- Nothing was run: no Gradle, build, test, device or network. SR-1 rests on reading the code.
- WorkManager's byte code was not read by this review; statements about it rest on the plan, the depth check or memory, as marked.
- The plan and the gate reports were searched and read in part, not judged.

## For the Owner

This change is safe, and after it the screen tells you how many items a backup took. One old weakness matters to you: if your mail account refuses a message, for example because it is full, the app does not notice, counts it as saved and never sends it again. It should get its own bug record soon.

## Phase Completion Report
---
story_id: "BUG-045"
phase: "security-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/BUG-045/review-security.md"
story_status: "in-progress"
current_build_phase: "review"
blockers: 0
warnings: 4
errors: []
notes: "No Critical or High finding. Medium: a refused IMAP APPEND is counted as backed up (pre-existing, read only; raise a high-priority bug record). Three Low, five Informational. AC-6 (device) not run."
---
