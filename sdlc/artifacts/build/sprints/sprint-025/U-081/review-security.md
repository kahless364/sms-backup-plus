---
artifact_type: review-security
story_id: "U-081"
verdict: "PASS"
agent: "Security Reviewer"
timestamp: "2026-12-23T21:57:42Z"
blockers: 0
warnings: 4
---

# Security Review: U-081

## Review Summary

**For the owner:** the change is safe to keep. When the mail server keeps failing, the app now makes one more real attempt per series (five instead of four, the last after the same wait as before) and then gives up as before. A backup the system interrupts is no longer thrown away.

No Critical or High finding. One Low finding is introduced by the story and already accepted by ruling; three weaknesses are older. **None should stop the story.**

Short names: `BW`, `RW`, `WR` = `BackupWorker.kt`, `RestoreWorker.kt`, `WorkerRetry.kt` in `app/src/main/java/com/zegoggles/smssync/service/`; `WMS` = `scheduler/WorkManagerScheduler.kt`; `IC`, `IS` = `ImapConnection.java`, `ImapStore.java` in `k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/`.

## Verdict: PASS WITH FINDINGS

## Findings

### Blockers

None.

### Warnings

| Id | Severity | File:line | Finding | Why it matters | Origin | Fix or owner |
|----|----------|-----------|---------|----------------|--------|--------------|
| S-1 | Low | `BW:129`, `RW:150` (check removed) | Nothing limits the number of starts after stops or process deaths. WorkManager's wait is counted from the last enqueue, which a stop does not move, and is at most 5 h. So once 5 h have passed since that enqueue, WorkManager's own wait no longer spaces the starts; only the system's job scheduler does | Work that never gets further would connect and log in again without end. Before, the fifth start ended it. No such case is known: each message is recorded as soon as it is confirmed, so a stopped backup normally moves forward | **Introduced**, accepted (BUG-030, consequence 2; rulings 93, 119) | Story U-073 observes stops. If a run without progress is ever seen: new bug to raise, "stop after several starts without progress" |
| S-2 | Medium | `BW:157`, `RW:188`; cause `di/MailModule.kt:81` and `mail/transport/K9MailTransport.java:120-125` | For an unusable server address, the exception logged at these two catches holds the connection string with the login. The log lines are unchanged. The story adds one copy per series (five instead of four), because the fifth start now works and fails | The password is in the device log, readable by USB debugging, system apps and bug reports, not by ordinary apps. One more copy gives no new reader | **Pre-existing**; slightly more frequent | BUG-041, item 2 (its AC-9). Worth fixing soon |
| S-3 | Low | `IC:428-434`, `IS:313-315`, `K9MailTransport.java:161-168`, then `BW:271-274`, `RW:260-264` | A refused login is final, with one gap: after a refused `AUTHENTICATE PLAIN` the library tries `LOGIN` on the same connection. If the server has closed the connection by then, the result is an I/O error, which counts as a retryable mail error | With such a server a wrong password is sent again at every retry: up to five runs per series, four before. A provider may lock the account | **Pre-existing**; one more run. Derived by reading, not run | New bug to raise: "a refused login followed by a closed connection is retried as a mail error" |
| S-4 | Low | `receiver/BackupBroadcastReceiver.java:51-54`, `WMS:393-406`; `activity/MainActivity.java:526-532`, `:555-557`, `WMS:447` | Another app can start backups at will, with no limit on how often: by the broadcast (only with "3rd party integration" on; off by default) or by the main activity's extra (screen comes to the front). Each start replaces the last one and begins at attempt 0 | Battery and data use; repeated logins, and with a wrong password repeated refusals | **Pre-existing, unchanged**: a count that restarts at 0 never met the old check either | BUG-032 item 1 and BUG-035 item 1. Neither names the missing frequency limit: add a line |

Classification (required for Medium and Low):

- S-1 — Classification: defer-justified — accepted by ruling; whether it ever happens can only be seen at run time.
- S-2 — Classification: defer-justified — older than the story, in files outside its scope, and recorded as BUG-041.
- S-3 — Classification: defer-justified — older than the story, in the vendored mail library and its adapter, and dependent on server behaviour.
- S-4 — Classification: defer-justified — older than the story, and it needs the owner's decision in BUG-032.

### Informational

| Id | File:line | Note | Home |
|----|-----------|------|------|
| I-1 | `BW:421-430` | If the server stores a message but its confirmation is lost, the next run uploads it again. Each run can add one such copy, and there can now be one more run per series, and more after stops. Not a new fault: delivery is "at least once" | Contract behaviour; none needed |
| I-2 | `BW:267-270` | A plainly refused password is not retried, but it is tried again at each period and each incoming backup, for ever, and nobody is told. Unchanged | BUG-032, item 4 |
| I-3 | `WR:26` | A negative attempt number would not be limited; it cannot occur (question 2) | None needed |

## How Often a Failing Backup Connects to the Mail Server

Waits are counted from the end of the previous run; run times are left out. "Run" means a run that really tries.

| Case | Before | After |
|------|--------|-------|
| Server keeps failing, one-time work (manual, incoming, broadcast, restore) | 4 runs, at 0, 30, 90 and 210 s; refused at 450 s without connecting; ends failed | **5 runs**, the fifth at 450 s; ends failed |
| The same, regular backup | 4 runs per period, then it waits one interval | **5 runs** per period, then it waits one interval |
| Regular backup per day, server down all day, interval 2 h (default) | about 45 runs | about 56 runs |
| The same, interval 30 min (shortest offered) | about 154 runs | about 192 runs |
| Login plainly refused | 1 run, no retry; again at the next period or trigger | the same |
| Login refused and connection closed at once (S-3) | up to 4 runs per series | up to 5 runs per series |
| Server address unusable, or no backup type enabled | 4 runs without a connection | 5 runs without a connection |
| Stopped by the system | at most 4 working starts, then given up | no limit on starts (S-1) |
| Four stops, then a mail error | the fifth start is refused | the fifth start works; its mail error ends the work without a retry |

**Connections per run:** one if the settings check fails (an unreachable address is tried up to three times); after a successful check, further ones for the folders. A refused password is sent up to twice in one run (`AUTHENTICATE PLAIN`, then `LOGIN`), before and after.

## Answers to the Six Questions

**1. Retry as a resource and abuse question.**
- *(a) Failing server:* bounded. `WR:27` is the only `Result.retry()` in `app/src/main`, and it is reached only for attempts 0 to 3. Each period starts a new series, because WorkManager resets the count and sets the enqueue time to now when a period ends. A series waits 450 s in total, less than the shortest interval, and periods of the same work follow one another. A new incoming backup also starts a new series; the content trigger's period (at least 15 min) limits how often.
- *(b) Stops:* unbounded by design (S-1). Starts forced by another app are S-4: the story makes them neither easier nor harder. I found no way in the app for another app to *stop* a run and keep its count; both entry points replace the work. On older Android versions an app may be able to kill background processes (recalled, not checked); such work would now keep restarting.
- *(c) Wrong credentials:* not retried, before or after (`BW:267-270`, `RW:257-259`), except for S-3. An expired OAuth token is refreshed at most once per run; a mail error after that is a failure, not a retry (`BW:474-477`, `RW:665-668`).

**2. `WorkerRetry.kt`.** The shift is limited to 32, and 30 × 2^32 fits a `Long`. Attempts from 4 up to the largest `Int` all give the failure. The old formula let some high numbers through (64, for example); that gap is closed. A negative number would give a retry or a failure, never an exception. The count comes from WorkManager's private database; the app's code never sets it. Nothing in the helper can throw on any number: a shift, a comparison, a log call and a result with one short constant.

**3. Logs and result data.** The one changed line (`WR:28-29`) holds the worker's name, the attempt number and the constant 300. The result holds only `failure_reason = backoff_cap_exceeded` (`WR:31`). The catches log the same text and exception as before (`BW:157`, `:273`; `RW:188`, `:262`): S-2 concerns `BW:157` and `RW:188`. `BW:273` and `RW:262` can log the server's name or its answer, as before. The broad catches still put an exception's message into the result (`BW:162`, `RW:193`); unchanged.

**4. Data integrity.**
- *Backup:* the watermark is written only after `appendMessages` has returned (`BW:421-430`). A failure at the cap comes after that and touches nothing, so confirmed messages stay recorded and the rest is selected next time. No message is lost. For double uploads see I-1.
- *Restore:* the checkpoint is written after each insert (`RW:472`, `:556`) and cleared only on success (`RW:334`, `:420`). Giving up at `RW:264` leaves it, as the refused start did. The thread refresh still comes first (`RW:263`).
- *Cancellation:* all five `rethrowIfCancelled` calls are still the first statement of their catch (`BW:160`; `RW:191`, `:266`, `:343`, `:429`), and none of those catches calls the helper. The four typed `MailException` catches never had the call: a stop that shows up as a mail error can write the cap line, and WorkManager ignores the result if the stop came first (contract, Error Handling).

**5. Tests and evidence.** The tests use recording transports and in-memory providers, with made-up numbers and texts; no account data. A search of the whole evidence folder found no user name, computer name, mail address or machine path (a control search confirmed that the user-name pattern works); I also read more than ten of its files. `u081_check.py` opens files for reading only: the named source files and the test reports.

**6. Known records.**

| Record | Effect of this story |
|--------|----------------------|
| BUG-030 | **Fixed** as ruled: no start is refused, and the cap stands at all four retry places. The accepted limit remains (four stops, then the first mail error ends one-time work) |
| BUG-032 | Item 1 unchanged. Items 2 and 3 slightly more reachable, because stopped work lives longer. Item 4 unchanged |
| BUG-033 | Slightly worse until story U-083: stopped automatic work no longer dies at the fifth start after auto backup was switched off |
| BUG-034 | Not touched (a translation) |
| BUG-035 | Unchanged, both items |
| BUG-036 | Unchanged: that path asks for no retry. Its fix can use the new helper |
| BUG-040 | Item 1 unchanged. Item 2 slightly better: a restore stopped four times now goes on and clears its checkpoint. A restore that gives up at the cap still leaves one |
| BUG-041 | Item 1 unchanged. Item 2: one more copy per series (S-2) |
| BUG-043 | Unchanged: a failure at the cap does not put the regular backup into the state `FAILED` |

## What Did Not Change

`git diff --name-only HEAD` lists the two workers and one test; the untracked files under `app/` are the helper and three test files. **No manifest, permission, resource, build, lint or dependency file and no `gradle/verification-metadata.xml` changed.** The vendored mail library is untouched.

### Security Checklist

- [x] No hardcoded credentials or secrets
- [x] Input validation: no new input; the attempt number is handled over its whole range
- [x] Path traversal prevention: no file access in the change
- [x] Authentication/authorization: unchanged; S-3 and S-4 are older
- [x] Data exposure: nothing new exposed; S-2 is older
- [x] Error handling: the new line and reason hold constants and a number only
- [x] Dependencies: none added or changed

### Runtime Claims Verified

- [x] The inventory in `implementation-log.md` was read: two claims, both with a probe, its design and its output.
- [x] The probes are adequate for the claims as worded (what the worker does). They run the real `doWork`, really cancel its job in the middle of the work, and can fail: each fails under several injections (M-R1, M-R10, M-R11 among them).
- [x] Their limit is stated in the log: the test cancels the job, not WorkManager, and no process dies. What WorkManager does with a stop is not claimed there.
- [x] No security-relevant criterion about run-time behaviour lacks a test (AC-1 to AC-5).
- [x] No escape hatch was used. No probe wrote into a sibling repository.
- [x] UNVERIFIED (escape-hatch) claims: none.

## What I Checked and How

- The three production files in full, the four test files and the working-tree diff. The blobs equalled the given ones at the start and again near the end; I read the workers from the orchestrator's copy, whose blobs are the same.
- The story, plan sections 1.2, 2, 3.1 and 8, the log, the contract (INV-3, Error Handling, K-3), and the bug records named above, some only in the parts that matter here.
- The scheduler, the exported receiver, the manifest, the main activity's intent path, the mail transport, the transport factory, and the login code of the vendored library.
- WorkManager: the 2.9.1 classes for the retry, the end of a period, the stop and the delay formula; the 2.12.0 sources for the delay formula and the job set-up. The app uses 2.9.1.

## What I Did Not Check

- Nothing was run: no build, test, device or network. The test results are the developer's.
- The run counts are calculated from the code, not measured.
- How Android's job scheduler spaces restarts after stops or process deaths, and how often it stops a run.
- How a real mail server behaves after refused logins (S-3), and any provider's lockout rules.
- The final commit: this review covers the uncommitted working tree with the three blobs named in the task.

## Phase Completion Report
---
story_id: "U-081"
phase: "review/security-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-081/review-security.md"
story_status: "in-progress"
current_build_phase: "review"
blockers: 0
warnings: 4
errors: []
notes: "No Critical or High finding. S-1 (Low) is introduced and accepted by ruling; S-2 (Medium), S-3 and S-4 (Low) are older. S-3 needs a new bug record."
---
