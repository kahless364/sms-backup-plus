---
artifact_type: review-security
story_id: "U-075"
verdict: "PASS"
agent: "Security Reviewer"
timestamp: "2026-12-22T23:05:00Z"
blockers: 0
warnings: 1
---

# Security Review: U-075

## Review Summary

Commit `e38da720` (story start `806b0f99`) introduces no Critical or High security defect. The exception helper absorbs only the API 31+ foreground-start refusal, the one new log line carries no personal data, and no manifest, permission, scheduler, receiver or dependency file changes.

One Low finding: a third-party `BACKUP` broadcast can now complete an off-screen backup on Android 12+, including over mobile data when "Require Wifi" is on. The missing Wi-Fi check is older than this commit; the commit makes it reachable in one more state.

All line numbers are those of commit `e38da720`. This was a read-only review: no Gradle, build, test or device command was run.

## Verdict: PASS

Verdict: PASS

## Findings

### Blockers

None (no Critical or High findings).

### Warnings

#### Low

- **L-1: A broadcast-triggered backup ignores "Require Wifi", and now also completes off screen on Android 12+** (OWASP Mobile M6 Inadequate Privacy Controls / M8 Security Misconfiguration) — Classification: defer-justified — the fix is a product decision in the scheduler or worker, which story AC-6 leaves unchanged, and both settings involved are under the single user's control.

  **Path**
  - `app/src/main/AndroidManifest.xml:157-164`: `BackupBroadcastReceiver` is `exported="true"` with no `android:permission`.
  - `receiver/BackupBroadcastReceiver.java:51-54`: the only receiver gate is `isAllow3rdPartyIntegration()` (default `false`, `preferences/Preferences.java:177-178`). No sender identity, extras or rate limit is checked. Extras are not read, so a sender cannot choose the account, server, data types or backup type.
  - `scheduler/WorkManagerScheduler.kt:303-316`: the only scheduler gate is `isEncryptionDegraded()`. There is no auto-backup check, `Constraints.NONE` (`:310`), and `REPLACE` on the name `BROADCAST_INTENT` (`:316`).
  - `service/BackupWorker.kt:118-180`: the worker makes no Wi-Fi or connectivity check. `git grep isWifiOnly` finds no use under `service/` or `mail/`.
  - `service/BackupWorker.kt:125-128`: `BROADCAST_INTENT` no longer asks for the foreground, so the run is no longer refused at its first statement.

  **What applies and what does not**

  | Gate | Applies to the broadcast path? |
  |---|---|
  | "3rd party integration" preference | Yes (opt-in, off by default) |
  | Encryption-degraded | Yes, at enqueue (see I-3) |
  | Auto-backup enabled | No |
  | Network present / "Require Wifi" | No |
  | Sender permission or signature | No |

  **Can another app cause more than before?**
  - **Compared with the previous commit on Android 12+, off screen:** yes, where the foreground start was refused. Those runs failed before reading any message. They now read the providers and upload.
  - **Compared with Android 11 and earlier, or with the app on screen:** no. The run already went through there.
  - **Data volume:** bounded by what is not yet backed up. With nothing new, `fetchAndBackupItems` returns without calling `checkSettings` or opening a folder. Repeating the broadcast does not re-upload confirmed messages, apart from the overlap in I-2.
  - **Worst case:** no first backup has been made and an account is configured. One broadcast then starts an upload of the whole history (subject to the per-run item limit), silently, possibly on mobile data.
  - **Destination:** only the user's own configured mail account. No data reaches the sending app.
  - **Battery:** each accepted broadcast now runs the provider queries (and a login when there are items) instead of failing early. Android's job quotas for non-foreground work limit the rate. Quota behaviour was not measured.

  **Is it within what the settings promise?**
  - "3rd party integration" says external apps may trigger backups, and that any app on the device can do so when enabled (`res/values/strings.xml:269`). Running the backup is within that promise, also with auto-backup off.
  - "Require Wifi" says "Only backup when connected to Wifi" (`res/values/strings.xml:173`, `res/xml/preferences.xml:204-206`). A broadcast run does not keep that promise. `Constraints.NONE` here is deliberate and documented (`WorkManagerScheduler.kt:290-295`, CNTR-MODERNIZATION-004 INV-2).

  **Why Low, not higher:** no confidentiality or integrity loss; it needs the opt-in plus another installed app that sends the broadcast; the harm is mobile data and battery on the user's own device.

  **Possible remediation (later story):** have `scheduleImmediate` apply `UNMETERED` when `isWifiOnly()` is on, or state in the "3rd party integration" description that triggered backups may use mobile data.

#### Informational (not counted as warnings)

- **I-1: Nothing tells the user about an automatic run while it happens or when it fails.**
  - The workers post no end-of-run or error notification. Their only notification is the foreground one.
  - `activity/MainViewModel.kt:146` observes only work started from the screen. `activity/StatusPreference.java:234` also drops non-error states of background types. So an automatic `Result.failure` (`auth_failed`, `token_refresh_failed`, `missing_permission`) reaches no screen.
  - The only trace is "last backup" on the status screen and in the advanced settings. It is the date of the newest backed-up message (`preferences/DataTypePreferences.java`, `getMostRecentSyncedDate`), not the time or outcome of the last run. The mail account is the other place to check.
  - No platform protection is weakened: Android requires a notification for a foreground service, not for ordinary JobScheduler work. The data goes to the account the user configured, on the schedule the user chose, and the product owner decided on 2026-12-22 that automatic backups run quietly.
  - The one concrete loss is a progress notification on runs that happened to start on screen. Silent failure is older than this commit. A failure notification would be a sensible later improvement.
- **I-2: Automatic runs that used to fail off screen can now overlap.**
  - `INCOMING`, `REGULAR` and `BROADCAST_INTENT` use different unique names, and no lock was found under `service/`. `REPLACE` can also start a new `BROADCAST_INTENT` run while the cancelled one is still inside a blocking append.
  - The possible effect is duplicate copies in the user's own mail folders; a looped broadcast makes it more likely. This is read from code, not observed, and is a reliability matter rather than a security defect. It was already possible on Android 11 and earlier. BUG-024/U-074 covers the cancellation side.
- **I-3: The encryption-degraded gate is checked when work is enqueued, not when it runs.**
  - `BackupWorker.doWork` does not call `isEncryptionDegraded()`. Periodic or pending work enqueued before a device became degraded could, on Android 12+, now run off screen where it used to fail.
  - This is a narrow, older gap (REQ-MODERNIZATION-004 area). Whether such a run can actually read the credentials was not verified. A worker-side check would close it.
- **I-4: A refused manual backup, Skip or restore continues without a notification.**
  - These were started by the user from the screen, so this is not covert activity.
  - The story already records that WorkManager 2.9.1 ignores a system stop for such a run. The app's own cancel still applies.
- **I-5: Release dex (log row D25).** R8 moved the `instance-of` test into `ForegroundRefusal$$ExternalSyntheticApiModelOutline0` (`evidence/I6-release.txt:79-82`), its usual API-level outlining. The `SDK_INT` guard at `WorkerForeground.kt:49` still precedes the only route to it. **No security bearing.** Loading on a real runtime below API 31 remains unverified (compatibility, not security). I relied on the recorded evidence and did not inspect the APK.

## Analysis by Review Item

### Exception handling (`service/WorkerForeground.kt:39-55`)

| Thrown by `setForeground` | Outcome | Basis |
|---|---|---|
| `CancellationException` (an `IllegalStateException`) | rethrown first | `:48` |
| `ForegroundServiceStartNotAllowedException`, API 31+ | logged, run continues | `:49-51` |
| `InvalidForegroundServiceTypeException`, `MissingForegroundServiceTypeException` | rethrown (siblings, not subclasses) | `:53` |
| Other `IllegalStateException` | rethrown | `:53` |
| `SecurityException`, any `Error` | never caught | `catch` type at `:47` |

Nothing security-relevant is swallowed. On API 24 to 30 the `&&` at `:49` short-circuits before the API 31 class is referenced.

### Log calls

- **Added:** one, `WorkerForeground.kt:50`, `Log.w`. It holds the fixed site name ("BackupWorker" or "RestoreWorker"), fixed text and `e.javaClass.simpleName`. The throwable is not passed, so there is no message or stack trace, and no message content, address or account name.
- **Changed:** none. The diff of `app/src/main` adds or removes no other `Log.` line. In `BackupWorker` the `inferBackupType()` call moved; its value is an enum name.
- **Note:** WorkManager's own log lines are outside this commit.

### Manifest and permissions

`git show --stat e38da720` lists no manifest, Gradle or resource file. None of these is now unused:

| Declaration | Still needed by |
|---|---|
| `FOREGROUND_SERVICE` (`:65`) | manual backup, Skip, restore |
| `FOREGROUND_SERVICE_DATA_SYNC` (`:67`) | the same, `dataSync` type on API 34+ |
| `POST_NOTIFICATIONS` (`:69`) | the same notifications |
| `SystemForegroundService` `dataSync` (`:127-129`) | the same (BUG-016 fix) |

No dependency changes, so no new dependency risk. The change touches no TLS, credential-storage, authentication or authorization code.

### Tests and evidence hygiene

Scope: all 64 files of commit `e38da720` (`git grep` on the commit).

| Check | Hits | Assessment |
|---|---|---|
| `@[A-Za-z0-9-]+\.[a-z]{2,}` | 2 lines: `service/BackupWorker.kt:316`, `:420` | Benign: `@androidx.annotation.VisibleForTesting` |
| Full e-mail form (local part optional) over the two new tests and `U-075/` | 0 | Clean |
| `Users[/\\]` or `appdata` | 1 line: `sprint-024/U-075/plan.md:1870` | Benign: the text of the scan command itself |
| Drive-letter paths | 0 | Clean |
| Owner name, organisation, `DESKTOP-`/`LAPTOP-` | 0 | Clean |
| Current Windows user name and host name | 0 (two new tests and `U-075/`) | Clean |
| Phone-like numbers (two new tests and `U-075/`) | 2 lines: `plan.md:2220`, `:2256` (`5550100`) | Benign: fictional 555-01xx number |

- **Test fixtures:** all are obviously fictional (`U075SENDER`, `u075 body kiwi`, `u075-sms-folder`, `u075-call-folder`, `backup-owner`).
- **Empty file:** `evidence/mutations/M-X1-message.txt` is 0 bytes.
- **Not yet covered:** the AC-12 device logs and screenshots do not exist in this commit. They need the same scan, and screenshots need a visual check, before they are committed.

### Security Checklist

- [x] Input validation: no new input. The broadcast's extras are not read.
- [x] Path traversal prevention: no file or path handling is changed.
- [x] Authentication/authorization: no change. The exported receiver keeps its preference gate (limits in L-1).
- [x] Data exposure: the new log line has no personal data; tests and evidence are clean.
- [x] Error handling (no information leakage): only the refusal is absorbed; the class name alone is logged.
- [x] No hardcoded credentials or secrets in the diff.
- [x] Sensitive data at rest and in transit: unaffected.
- [x] Dependencies: unchanged.

Security requirements: I read REQ-MODERNIZATION-002 and -004 only through targeted searches, not in full. The diff touches neither TLS nor credential storage, and I found no violation.

### Runtime Claims Verified

- [x] `## Runtime Claims` inventory read in `implementation-log.md` (one entry).
- [x] Every declared claim and security-relevant runtime-behavior AC has evidence or an escape-hatch justification. The security-relevant behaviors (nothing else swallowed, no personal data logged) are covered by the committed tests with recorded red, green and failure-injection runs under `evidence/`. I read these as records and did not re-run them.
- [x] Probe design adequacy: the test updater proves how the code handles the exception. It does not prove that Android refuses or accepts a start, and is not offered as proof of that.
- [x] Escape-hatch justification: it names the missing infrastructure (emulator and configured mail account). It is a functional claim, not a security one.
- [x] Inventory completeness against security-relevant runtime ACs: no gap found.
- [x] No probe or evidence record I read writes into `../amp`.
- [x] UNVERIFIED (escape-hatch) claims: **"an automatic backup started while the app is off screen succeeds on Android 16"** (AC-12, orchestrator device run). Not verified by this review.

## Phase Completion Report
---
story_id: "U-075"
phase: "security-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-024/U-075/review-security.md"
story_status: "in-progress"
current_build_phase: "validation"
blockers: 0
warnings: 1
errors: []
notes: "One Low finding (broadcast-triggered backup ignores Require Wifi, now reachable off screen on Android 12+), deferred. AC-12 device behavior remains unverified."
---
