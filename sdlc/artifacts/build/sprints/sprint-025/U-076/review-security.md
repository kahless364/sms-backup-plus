---
artifact_type: review-security
story_id: "U-076"
verdict: "PASS"
agent: "Security Reviewer"
timestamp: "2026-12-23T19:55:00Z"
blockers: 0
warnings: 5
---

# Security Review: U-076

## Review Summary

**Verdict line: PASS WITH FINDINGS.** Nothing Critical or High is open, introduced or made worse. Five Low or Medium findings and three informational ones, none of which stops the story. The device check AC-21 has not been run and is not covered by this verdict.

**For the owner:** After a restart your regular backup now stays scheduled, "Never" really stops it, and no other app on the phone gains any way to start, stop or delay it. One older gap remains: on a new phone with your settings carried over, automatic backups do not start by themselves until you restart that phone or change a backup setting.

## Verdict: PASS

`$WMS` = `app/src/main/java/com/zegoggles/smssync/scheduler/WorkManagerScheduler.kt`. `$S` = `app/src/main/java/com/zegoggles/smssync`. Line numbers are those of the working tree reviewed. "Read" means read in code or library bytecode; "inferred" means it follows from that and was not run.

## Findings

### Blockers

None (no Critical, no High).

### Warnings

| Id | Severity | File:line | Finding | Why it matters | Origin | Fix or owner |
|----|----------|-----------|---------|----------------|--------|--------------|
| SR-1 | Medium | `$S/App.java:281-293`, `:373-385` | The first start of the app registers no automatic backup; only a settings event, an app update or a restart does | On a phone set up from a backup or transfer, the settings say "on" and nothing runs | Pre-existing; improved | New bug to raise, linked to BUG-042 |
| SR-2 | Low | `$WMS:336-352` | A "cancel" posted between the fallback's gate check and its enqueue is overtaken; the regular backup is then registered although switched off | A backup the owner has switched off could run | Introduced | U-083 (auto backup off) |
| SR-3 | Low | `$S/service/BackupWorker.kt:118-176`; `$WMS:186`, `:264`, `:336` | The degraded credential store is checked when work is registered, not when it runs | A registration made while healthy still runs after the store degrades; it now also survives restarts | Pre-existing; slightly more reachable | BUG-032, item 3 |
| SR-4 | Low | `sdlc/artifacts/build/sprints/sprint-025/U-076/plan.md`, section 9, "Record" | The device log extract keeps every app line, and the sanitiser does not recognise a mail server name | An error line could carry the server name into the repository | Introduced (planned step, not yet run) | Orchestrator, before AC-21 |
| SR-5 | Low | `sdlc/artifacts/build/sprints/sprint-025/U-076/implementation-log.md:333-337` | "`UPDATE` does not stop a running backup" is unverified at run time, and the log says a narrower probe was possible but not tried | The claim rests on reading only | Introduced | U-073 (its plan re-reads these facts) |

**SR-1, detail.** `rescheduleJobs()` has one caller, the settings event (`App.java:290`). `App.onCreate` only switches the receivers on (`:258`) and starts listening. Adding an account sends `AccountAdded`, which refreshes the screen and schedules nothing (`$S/activity/fragments/MainSettings.java:75-77`). WorkManager's database never travels (BUG-042). After a restart the changed code registers the periodic backup; the old code gave one single backup per restart. The incoming-message trigger is not registered by a restart either, so under "Never" nothing at all runs until a setting is changed. On Android 12 and later after a direct transfer, BUG-042 item 2 blocks scheduling first.
- SR-1 — Classification: defer-justified — the weakness is older than this story, lies in a file the story must not change, and needs its own bug.

**SR-2, detail.** The window is two statements long and exists only when an `UPDATE` has failed, normally once per upgraded phone. The plan names it (R4, section 2.4 item 9).
- With auto backup off, a restart does not repair it, because the boot receiver is disabled. U-083's check at the start of a run ends such a run.
- With "Never", U-083 does not help, but the next restart or settings change cancels the registration.
- A changed "Wi-Fi only" setting is not lost this way. The fallback reuses the old request, but the newer registration is queued after it or repairs it in turn (inferred from the serial order).
- SR-2 — Classification: defer-justified — whether the race occurs depends on run-time order, and closing it needs the run-start check that U-083 owns.

**SR-3, detail.** No run-time check exists in `BackupWorker`. Whether a run can read credentials in that state is not established (BUG-032 says the same).
- SR-3 — Classification: defer-justified — the missing check is in a worker this story must not edit and is already recorded as BUG-032 item 3.

**SR-4, detail.** The extract uses `--grep 'SMSBackup\+|WM-WorkerWrapper|WM-DiagnosticsWrkr'`. `BackupWorker.kt:170` and `:174` log whole exceptions, which can name the mail server. The sanitiser refuses e-mail-like text and profile paths only. BUG-041 item 2 records that a mistyped address can put the connection string into the log, so the filter should not depend on the sanitiser. **Suggested:** keep only lines matching `WorkManagerScheduler\.|bootup|now installed version|BackupWorker\.doWork: starting backup|WM-DiagnosticsWrkr`, plus the `Worker result` and `was cancelled` lines, and read the extract before committing it.
- SR-4 — Classification: defer-justified — it concerns a device step not yet run, and what the log will hold is only known at run time.

**SR-5, detail.** I judged this non-blocking for security, for three reasons:
- The claim is about robustness, not an exploit path, and AC-5 of the story accepts the reading.
- I read the 2.9.1 bytecode myself. `WorkerUpdater` contains no call that stops a worker, and it skips cancelling the system job when the work is already running.
- If the claim were false, the result would be no worse than before: the old boot path always cancelled whatever ran under `REGULAR`.

The framework's rule asks why no narrower probe is feasible, and the log does not answer that. The code reviewer and QA apply that rule to all claims and should rule on it separately.
- SR-5 — Classification: defer-justified — settling it needs an execution, which this review may not start.

### Informational

| Id | File:line | Finding | Origin | Fix or owner |
|----|-----------|---------|--------|--------------|
| SR-6 | `$WMS:346` | The fallback warning prints the library's exception text; the two sibling lines (`:341`, `:365`) print the class name only. After a database error the text could hold SQL or the app's own database path, not account or message data | Introduced | Optional: class name only. If wanted, take it with U-083, which edits this file |
| SR-7 | `$WMS:345-353` | An error inside WorkManager makes the fallback replace a healthy registration and stop a running backup. A lasting fault repeats this at each restart, settings event or app update, never at an ordinary app start | Introduced; accepted by contract Rule 4 (v5) | None needed; U-073 re-reads the library behaviour |
| SR-8 | `sdlc/.skill-context.json` | Untracked framework state file; it holds no personal data and is not part of this story | Not this story | Orchestrator: leave it out of the commit |

- SR-6 — Classification: defer-justified — the text is not sensitive, and the wording follows the plan and the story's binding log terms.
- SR-7 — Classification: defer-justified — the contract asks for this fallback, and its effect is bounded.
- SR-8 — Classification: defer-justified — it is commit hygiene, not a code change.

## Answers to the six questions

### 1. Backing up against the owner's wish, or stopping silently

| Case | Result |
|------|--------|
| Auto backup off | `scheduleRegular` returns without registering (`$WMS:190-193`); `scheduleBootup` cancels all (`:268-272`). The settings event calls `cancelAll()` first |
| "Never" (−1 or 0) | One shared rule for both methods: nothing registered, `REGULAR` cancelled (`:286-292`). Before, this gave a backup every 15 minutes |
| "Wi-Fi only" | The request carries `UNMETERED` (`:301`, `:553-563`), and a restart refreshes it |
| Degraded store | First check on both methods (`:186`, `:264`), before anything is cancelled |
| The fallback | Reads all three gates again when it acts (`:336-339`), not only when the call started. The remaining window is SR-2 |
| A failed fallback | One warning, no loop (`:362-366`). The next restart or settings event tries again |

**Other apps cannot reach the regular registration.**
- `BackupBroadcastReceiver` is exported and gated by the third-party setting, off by default. It calls `scheduleImmediate()` only, which uses the separate name `BROADCAST_INTENT` (`$WMS:405-406`). This story changes none of that. Its known weaknesses are BUG-032 items 1 and 2.
- `BootReceiver` and `PackageReplacedReceiver` are not exported, and both check the action themselves. `BOOT_COMPLETED` and `MY_PACKAGE_REPLACED` can be sent by the system only.
- The other exported components (main screen, sign-in redirect, message screens and receivers) can at most start the process. A start registers and cancels nothing.
- WorkManager's own exported parts require system or debugging permissions (`BIND_JOB_SERVICE`, `DUMP`).
- **No indefinite delay:** a repeated `UPDATE` keeps the original enqueue time, so restarts cannot push the first run further than 60 s after it. The probe output `P-1a` and `P-1d` shows this.

### 2. The fallback's failure handling

- **When it can cancel a running backup:** SR-7. An ordinary app start does not call the scheduler.
- **A cut-off upload loses no message.** The watermark moves only after the server confirms the append (`BackupWorker.kt:434-443`). If the process stops between the two, one item can be uploaded twice, because each step handles one row. This is as before. The old boot path cancelled `REGULAR` at every restart, so the exposure is now smaller.
- **Threads:** the listeners run inline on the thread that completes the result. That is WorkManager's serial thread, or the caller's thread if the result is already there. No new executor exists, and `get()` runs only on a completed result.
- **Boot receiver:** the main thread reads preferences and posts one task, as before. No wait was added, so there is no new ANR risk. The database write can finish after the receiver returns, also as before. A process killed at that moment keeps its existing registration.

### 3. Information in logs and evidence

- The new log lines (`$WMS:288`, `:317`, `:340`, `:345`, `:364`) hold the caller, interval, delay, network type, gate values and failure class or text. They hold no account, server, message, token or work id. The one free text is SR-6.
- The test file uses mocks and a transport that throws; it holds no account data.
- I searched the whole evidence folder, the log and the test file for user names, host name, profile paths, mail addresses, passwords, tokens and server names: **no hit**. I opened more than ten evidence files; all are clean. The work ids in `I2-probe-lines.txt` are random test values.

### 4. The persisted state

- **Names, tag, worker class and input are unchanged:** `REGULAR`, tag `REGULAR`, `BackupWorker`, no input data.
- **Downgrade:** the older build reads the entry normally, and its next restart brings BUG-027 back. A later upgrade repairs it.
- **No false repair:** a healthy periodic entry passes the type check, and `UPDATE` succeeds. Only a one-time entry or a library error leads to the fallback (read in `WorkerUpdater`, 2.9.1; tests T1 and T31).
- **`workdb_rows.py`** selects named columns only, never input or output data. It opens the copy writable, so SQLite may tidy the copy; the device is not touched.
- **`ui_find.py`** only reads, and prints coordinates or one label. Neither tool writes a file. The plan keeps dumps and database copies outside the repository.
- **`u076_edits.py`** writes only the two scheduler files under the given root, after every anchor matched once. `mutate` writes the scheduler only. The three reviewed files have exactly the recorded blobs, so no injection is left behind.

### 5. Dependencies and scope

- `git diff` against `ed66d4b4` lists exactly the two scheduler files. The new test is the only untracked file under `app/`.
- The manifest, permissions, receiver declarations, build files, lint files and `gradle/verification-metadata.xml` are unchanged. The port's change is javadoc only.
- The mock and the reflection on WorkManager's classes are absent from `app/src/main`. The one reflection found there (`$S/utils/ThreadHelper.java`) is older and unrelated.

### 6. Open records

| Record | Effect | Reason |
|--------|--------|--------|
| BUG-040 | Slightly better | The registration is in WorkManager's database and the replacement is one transaction. A kill leaves either the old or the new entry, and the next restart repairs a leftover one-time entry |
| BUG-042 | Better, not solved | The first start does **not** register the regular backup; a restart now does so lastingly (SR-1) |
| BUG-041 | Unchanged | No connection or certificate code is touched; it matters for SR-4 |
| BUG-029 / U-075 | Unchanged | The boot path starts no service, and a `REGULAR` run does not ask for the foreground (`BackupWorker.kt:125-128`) |
| BUG-030 / U-081 | Slightly worse, known | The attempt count now survives a restart. A refused run costs one interval, not the registration |
| BUG-033 | Slightly more reachable | After an account is disconnected, a registration that now survives restarts can still start. The sign-in data is cleared, and U-083 ends such runs |

## Security Checklist

- [x] No hardcoded credentials or secrets
- [x] Input validation: a non-numeric interval falls back to the default; non-positive means "Never"
- [x] Path traversal prevention: not applicable, no file path is taken from input
- [x] Authentication/authorization: no new entry point; the third-party gate is unchanged
- [x] Data exposure: no sensitive data in new log lines or evidence (SR-4 concerns a later step)
- [x] Error handling: failures are logged once, without personal data (SR-6)
- [x] Sensitive data at rest and in transit: not touched; REQ-MODERNIZATION-002 and REQ-MODERNIZATION-004 are not affected
- [x] Dependencies: none changed (known vulnerabilities of existing ones were not looked up)

## Runtime Claims Verified

- [x] The inventory was read: four claims.
- [x] "The boot path keeps the entry and its next run": the probe is adequate. It uses the library's own database, and it fails on the old code and under M-1 and M-3.
- [x] "A failed `UPDATE` is repaired once, only while the gates are open": adequate for the logic (M-2, M-7 and M-9 falsify it). It does not show production's thread order; see SR-2.
- [x] No gap found against the security-relevant criteria.
- [x] No probe wrote into the sibling plugin repository.
- **UNVERIFIED (escape hatch):**
  - "The registration survives a real restart, and an affected phone recovers." The justification is specific, and AC-21 will test it.
  - "`UPDATE` does not stop a running backup." The justification is incomplete; see SR-5.

## What I checked and how

- **Read in full:** the production diff and the scheduler file, the story, the implementation log, contract CNTR-MODERNIZATION-005, `App.java`, the three receivers, the manifest, and the two device-check tools.
- **Read in part:** plan sections 0 to 3 and 7 to 10; CNTR-MODERNIZATION-004 (interface, names, invariants, rules); `BackupWorker.kt`; `Preferences.java`; the settings screens that send events; the degraded flag; the edit tool's logic; the related bugs and U-083.
- **Library:** `WorkerUpdater`, `EnqueueRunnable`, the result future and the manifest of WorkManager 2.9.1, taken read-only from the Gradle cache and disassembled in a folder outside the repository.
- **Commands:** `git status`, `git diff`, `git hash-object` and text searches.

## What I did not check

- No build, test, device or network was used; test results are the developer's records.
- The device check AC-21 is open.
- WorkManager 2.12.0 was not read (U-073).
- Phone makers' restrictions on starting apps at boot were not considered.
- That the two boot and update broadcasts are reserved for the system is platform knowledge, not read here.

## Phase Completion Report
---
story_id: "U-076"
phase: "review/security-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-076/review-security.md"
story_status: "in-progress"
current_build_phase: "review"
blockers: 0
warnings: 5
errors: []
notes: "No Critical or High finding; one Medium (pre-existing: the first app start registers no automatic backup) and four Low, each with an owner. Before AC-21 the device log filter should be narrowed (SR-4)."
---
