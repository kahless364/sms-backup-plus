---
artifact_type: review-security
story_id: "U-077"
verdict: "PASS"
agent: "Security Reviewer"
timestamp: "2026-12-23T20:44:00Z"
blockers: 0
warnings: 3
---

# Security Review: U-077

## Review Summary

**Verdict line: PASS WITH FINDINGS.** Nothing Critical, High or Medium. There are three Low findings: one concerns a planned evidence step of this story, two are older than the story. None stops it. The device check IC-3 has not been run and is not covered by this verdict.

**For the owner:** Removing this receiver takes away code that never ran, and it changes nothing about who can reach the app: no other app could use it before either. The permission to receive SMS is rightly kept, because Android delivers messages that arrive during a restore only to an app that holds it.

## Verdict: PASS

`$S` = `app/src/main/java/com/zegoggles/smssync`. Line numbers are those of the working tree, unless "HEAD" (`8dd46174`) is named. "Read" means read in code or in the platform source of the installed SDK (API 34 and 36.1). "Recalled" means platform knowledge that was not looked up. "Inferred" means derived and not run.

## Findings

### Blockers

None (no Critical, no High).

### Warnings

| Id | Severity | File:line | Finding | Why it matters | Origin | Fix or owner |
|----|----------|-----------|---------|----------------|--------|--------------|
| SR-1 | Low | `sdlc/artifacts/build/sprints/sprint-025/U-077/plan.md:1068-1069` | The planned log extract `IC3-log.txt` keeps every line with the app's tag, and the sanitiser does not recognise phone numbers or mail server names | A real number or the server name could enter the repository | Introduced (planned step, not yet run) | Orchestrator, in IC-3, before the extract is written |
| SR-2 | Low | `$S/activity/MainActivity.java:526-532`, `:555-557` | Another app can open the main screen with an extra that starts a manual backup, or makes the system ask for any permission the app declares, `RECEIVE_SMS` included | A second, unintended way for another app to trigger a backup | Pre-existing, unchanged | BUG-035 item 1; add the `RECEIVE_SMS` point there |
| SR-3 | Low | `$S/auth/OAuth2Client.java:164-170`; `$S/activity/auth/RedirectReceiverActivity.java:31-47` | The browser sign-in sends no `state` value and no PKCE challenge, and the exported redirect screen accepts a code from any sender | A forged code could, in a narrow window, link the app to someone else's account | Pre-existing, unchanged | New bug to raise |

**SR-1, detail.** The filter is `SMSBackup\+|WM-WorkerWrapper`.
- IC-3 installs a debug build, where verbose lines are on. `$S/mail/PersonLookup.java:76` then writes "Looked up unknown address: " with the number. `$S/mail/MessageGenerator.java:195` writes a whole call-log entry when its call type is switched off.
- The backup in step 4 covers everything not yet backed up, not only the test SMS.
- `$S/service/BackupWorker.kt:170` and `:174` log whole exceptions, which can name the mail server.
- I ran the sanitiser on a constructed line holding a server name, a phone number and message text. It passed all three through.
- Story U-076 had the same finding (its SR-4), and its device check used a narrow filter. This plan was written earlier and still has the wide one.
- **Suggested filter:** `enableOrDisableComponent\(|bootup|now installed version|WorkManagerScheduler\.|BackupTriggerWorker\.doWork|BackupWorker\.doWork: starting backup|BackupWorker: starting backup|BackupWorker: backup complete|Worker result|was cancelled`. Read the extract before committing it.
- SR-1 — Classification: defer-justified — it concerns a device step that has not been run, and the orchestrator applies the narrower filter when running it.

**SR-2, detail.** BUG-035 item 1 describes the forged start. New here: the same extra can name `RECEIVE_SMS`, which no screen of the app asks for. The user would still have to agree. A grant would have little effect, because the only remaining SMS receiver also checks that the app is the default SMS app (`$S/compat/SmsReceiver.java:35`).
- SR-2 — Classification: defer-justified — it is older than this story, lies in a file the story must not change, and is recorded as BUG-035 item 1.

**SR-3, detail.** The constant `STATE` (`OAuth2Client.java:83`) is never used. The accepted code is exchanged for a token (`MainActivity.java:255-258`).
- The event has no replay (`$S/service/state/FlowSyncStateRepository.kt:39-43`) and is collected only while the sign-in screen is started. A forged code therefore lands only during a sign-in with that screen visible (inferred).
- The owner signs in with an app password, so this path is not in use.
- The review of June 2026 judged this redirect acceptable because the code is short-lived. That covers theft of a code, not a forged one.
- For the same reason a genuine browser sign-in may lose its code. That is inferred, and worth checking in the same bug.
- SR-3 — Classification: defer-justified — it is older than this story, in files the story must not change, and needs its own bug.

### Informational

| Id | File:line | Note |
|----|-----------|------|
| I-1 | `plan.md:115`, `:918`; story, Technical Context | "`SMS_DELIVER` needs `RECEIVE_SMS`" is marked "recalled". It is now read in the platform source (answer 2). U-073's device reading remains useful as confirmation |
| I-2 | `evidence/tools/u077_check.py`, `read()` and `main()` | A log with bytes that are not valid UTF-8 ends in a Python traceback and exit code 1, the code for a mismatch. No log content is printed, but the traceback shows the script's path. It fails closed. If it happens in IC-3, it is a reading error, not a failed check |

## Answers to the Six Questions

### 1. Attack surface before and after

**The removed element was not reachable by another app.** At HEAD (`AndroidManifest.xml:132-139`) it was `exported="false"`, required `BROADCAST_SMS`, and filtered on `SMS_RECEIVED`.
- For a component that is not exported, the platform refuses every sender except root, the system server and the app itself (`ActivityManager.checkComponentPermission`, read). An explicit intent or a forged `SMS_RECEIVED` from another app was therefore refused.
- The phone process is refused by the same rule. That is why the receiver never ran.
- If it had been reachable, a sender could at most have postponed the waiting incoming backup: `scheduleIncoming()` replaces it and restarts the delay. The guards were auto backup on, login set and first backup done. It read no data from the intent.

**So the removal closes no way in that was open.** It removes a component that would have become a risk if someone had later exported it without its permission.

**Ways for another app to trigger a backup, after the story:**
- `BackupBroadcastReceiver`, by design. Its file is unchanged, and so are its export flag, its action and its check of the setting (`$S/receiver/BackupBroadcastReceiver.java:51`). `CNTR-MODERNIZATION-005` is met; the setting is off by default.
- The main screen's extra (SR-2), not by design.
- An app that may write to the SMS store can fire the content trigger. That needs the default-SMS role (recalled).

### 2. `RECEIVE_SMS` is still needed

**Yes, the reason given is right.** Both sides are checked:
- **The receiving app must hold `RECEIVE_SMS`.** `InboundSmsHandler.dispatchSmsDeliveryIntent` sends `SMS_DELIVER` to the default SMS app with `RECEIVE_SMS` as the required receiver permission, plus the matching app-op (read, API 36.1 `:1831-1832`, API 34 `:1475-1476`). The documentation of `SMS_DELIVER_ACTION` says "Requires RECEIVE_SMS to receive".
- **The sender must hold `BROADCAST_SMS`**, because the app's receiver demands it (`AndroidManifest.xml:160`).
- **The role's requirements** in `SmsApplication` name four components: the SMS and MMS receivers, the respond-via-message service and the `SENDTO` screen. They do not name `RECEIVE_SMS`. All four are still present.
- Taking the role grants the SMS permissions the app declares (recalled). BUG-040's "permissions revoked" on giving it back fits that.

**What it is needed for, exactly:** storing SMS that arrive while the app is the default SMS app during a restore. Without the declaration the app could still take the role, but those messages would not reach it and could be lost. Dropping it would be the worse choice, so keeping it is not a finding.

**No screen requests it at run time.** The app's own requests cover reading SMS, call log and contacts, notifications, accounts and calendar. The only other route is SR-2. "Declared and not granted" on the test device is the expected state outside a restore.

### 3. Information handling

- The deleted class logged the intent (verbose, debug builds only), an "unhandled intent" warning and three yes/no states. The states could also go to the app's own log file. It logged no message text or number, and sent no broadcast.
- Nothing relied on it: no reference is left under `app` or in `README.md`.
- The three edited files add no log line. One existing verbose line, the receiver's toggle, no longer appears.

### 4. Stored component state after an update

**No security meaning.** The record is a name in the package manager's list for this app. It creates no component and grants nothing.
- No remaining call can name the removed class. The two places that build a `ComponentName` use `BootReceiver` (`$S/App.java:358`, `:366`) and `SmsReceiver` (`$S/compat/SmsReceiver.java:94`, `:101`), and both are declared.
- I did not repeat the plan's bytecode reading of how each Android version treats the record. My conclusion does not depend on it.

### 5. The tool and the device check

- **The tool is safe.** Its device modes print counts, yes/no values, fixed names and the word after `granted=`. I ran a copy on constructed files holding an e-mail address, a phone number and message text: none appeared in the output. It writes no file.
- **The risk is in the log extract, not in the tool** (SR-1).
- **The test SMS is fine.** `5550100` is in the range reserved for fictional use, and the text is harmless. It will be uploaded to the owner's mail account, which Record 14 allows.

### 6. Known open records

| Record | Effect of this story |
|--------|----------------------|
| BUG-040 | None. The role hand-over code and `SmsReceiver` are unchanged |
| BUG-042 | None. The backup rules are unchanged, and component state is not an app file |
| BUG-043 | None. The receiver could only queue a one-time incoming backup and never registered the regular backup or the trigger. It was not delivered on any supported level: Android 7 may have granted `RECEIVE_SMS` together with `READ_SMS` (recalled), but the export rule still blocked it |
| BUG-035 | Unchanged; one addition (SR-2) |
| Lint baseline, `ExportedReceiver` | Still exactly one entry, for `BackupBroadcastReceiver` (`app/lint-baseline.xml:241-249`). Its recorded line (157) is now 148; lint at the end of the story still matched all 51 entries |

`REQ-MODERNIZATION-001` AC-16 still names the removed receiver. Its CR-017 note says the clause has no case once this story is done, so no approved requirement is violated.

## Exported Components After the Story

From `evidence/I3-merged-release.xml`. There are ten, the same ten as before; the removed receiver was not one of them.

| Component | Line | Permission required | Who can reach it | Needed |
|-----------|------|---------------------|------------------|--------|
| `activity.MainActivity` | 116 | none | Any app | Yes, launcher; see SR-2 |
| `activity.auth.RedirectReceiverActivity` | 134 | none | Any app or web page | Only for browser sign-in; see SR-3 |
| `receiver.BackupBroadcastReceiver` | 190 | none | Any app; acts only when the setting is on | Yes, `CNTR-MODERNIZATION-005` |
| `compat.SmsReceiver` | 202 | `BROADCAST_SMS` | The system's phone service | Yes, SMS role |
| `compat.MmsReceiver` | 212 | `BROADCAST_WAP_PUSH` | The system's phone service | Yes, SMS role; empty |
| `compat.ComposeSmsActivity` | 224 | none | Any app or web page | Yes, SMS role; empty, reads no input |
| `compat.HeadlessSmsSendService` | 242 | `SEND_RESPOND_VIA_MESSAGE` | System apps | Yes, SMS role; does nothing |
| WorkManager `SystemJobService` | 267 | `BIND_JOB_SERVICE` | The system | Yes |
| WorkManager `DiagnosticsReceiver` | 338 | `DUMP` | System and `adb` | Library default; harmless |
| `ProfileInstallReceiver` | 354 | `DUMP` | System and `adb` | Library default; harmless |

Who holds each system permission is recalled. Nothing is exported without a purpose.

## What I Checked and How

- **The change is only what the story says.** `git diff` and `git status` show five files. In the source manifest nine lines are deleted and none added. No permission line, other component, `exported` flag, build file, lint file or resource changed, nor did `gradle/verification-metadata.xml`.
- **The merged manifests** of both variants lose exactly the receiver's nine lines. The release variant has 21 permission lines and 10 exported components before and after. The packaged release manifest loses the same element; its other differences are line numbers.
- **Read in full:** the story, plan, implementation log, deleted class and test, both versions of the manifest, the five remaining receivers, the role helper and the check tool (its hash equals the plan's).
- **Read in part:** the two contracts, `App`, the scheduler, the main screen, the sign-in classes and the bug records above.
- **Secrets and personal data:** no e-mail address, profile path or user name in the log or the evidence. The workspace's `compiled-pipeline.json` does contain profile paths, but Git ignores it here and it is not in the commit list.
- **Run:** copies of the check tool and the sanitiser on constructed data, in a scratch folder outside the repository.

## What I Did Not Check

- Anything on a device: IC-3, the grant of `RECEIVE_SMS` during a restore, and the stored state after an update.
- The build, lint and test results, which I took from the evidence.
- Platform source other than API 34 and 36.1, and phone makers' own changes.
- SR-2 and SR-3 by execution; both are readings of the code.

### Security Checklist

- [x] No hardcoded credentials or secrets in the change
- [x] Input validation: no new input; one unused intent handler removed
- [x] Path traversal prevention: not applicable
- [x] Authentication and authorization: component permissions unchanged (SR-2 and SR-3 are older)
- [x] Data exposure: none in the change or the committed evidence (SR-1 concerns a later step)
- [x] Error handling: no new message or log line
- [x] Dependencies: none changed

### Runtime Claims Verified

- [x] The `## Runtime Claims` inventory was read; it has two entries
- [x] Lint claim: the embedded probe is adequate. The real entry was put back in the real manifest, and lint passes on the same tree without it
- [x] Update and restart claim: the escape-hatch justification names what is missing (an older installed build, the device's package manager, a mail account) and says why no narrower probe reaches it. It is specific enough
- [x] Completeness: no security-relevant criterion of this story makes a runtime claim that is missing from the inventory
- [x] No probe wrote into the sibling plugin repository
- [x] UNVERIFIED (escape hatch): after an update the app starts, a restart is clean, and incoming SMS are still backed up. IC-3 is the probe

## Phase Completion Report
---
story_id: "U-077"
phase: "review/security-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-077/review-security.md"
story_status: "in-progress"
current_build_phase: "review"
blockers: 0
warnings: 3
errors: []
notes: "No Critical, High or Medium finding. Three Low: narrow the IC-3 log filter before the extract is written (SR-1); two older ones go to BUG-035 (SR-2) and a new bug (SR-3)."
---
