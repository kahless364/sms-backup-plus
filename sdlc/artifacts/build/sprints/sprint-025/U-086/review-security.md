---
artifact_type: review-security
story_id: "U-086"
verdict: "PASS"
agent: "Security Reviewer"
timestamp: "2026-12-24T18:09:03Z"
blockers: 0
warnings: 4
---

# Security Review: U-086

## Review Summary

Reviewed the uncommitted change on `e4200ee4`: seven production files, `README.md`, the tests and fixtures, the tools and the evidence. Nothing was run.

The lock is taken and given back correctly on every path I read. Another app cannot use the broadcast to starve the owner's backups. The change adds no entry point, permission, dependency, private log content or stored data.

The one Medium finding is the price of a single lock. A backup that hangs in a network call now blocks every later backup until the app's process ends, and nothing tells the owner. The story accepts this for writes; reading the mail library shows that reads have no total limit either.

Short names, under `app/src/main/java/com/zegoggles/smssync/`: `Turn` = `service/BackupTurn.kt`, `BW` = `service/BackupWorker.kt`, `Sched` = `scheduler/WorkManagerScheduler.kt`, `VM` = `activity/MainViewModel.kt`, `Row` = `activity/StatusPreference.java`, `Main` = `activity/MainActivity.java`. `Imap` = `k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/`.

## Verdict: PASS

No Critical or High finding. Nothing here has to change before the commit.

## Findings

### Critical

None.

### High

None.

### Medium

**S-1. One hung network call stops all later backups until the process ends.** `BW:154`, `Turn:44-55`; `Imap/ImapConnection.java:229`, `:744-763`; `Imap/ImapFolder.java:1181-1194`.

- **Cause.** The turn is given back only when the holder's call returns. A cancel does not interrupt a thread that is blocked in a socket.
- **Writes** have no limit, as the story says.
- **Reads have no total limit either.** The 120 s apply to each read from the socket. A server that sends one byte, or one untagged response, before each 120 s is up keeps the read loops going without end. "Reads end after 120 s" holds only for a silent server, so limit 1 of the story is worded too favourably.
- **Who can cause it.** The mail server; or someone on the network path, who can hold a TCP connection open without breaking TLS (general knowledge, not tested). A plain network fault normally ends after roughly 15 minutes (general knowledge).
- **What is new.** Before, each type could hang separately, and a new start of the same type ran beside the hung one. So the app recovered at the next trigger once the server or network was sound again. Now it does not.
- **What bounds it:**

| Case | Effect |
|------|--------|
| Automatic or broadcast run | Android's limit of about ten minutes cancels the job, but the blocked thread keeps the turn |
| Manual run with an accepted foreground request | WorkManager ignores the system's stop, and the foreground service keeps the process alive |
| "Stop" on the screen | The screen says "Canceled", but the turn stays taken; the next manual backup shows "Waiting for another backup to finish…" |
| End of the process (force stop, restart, Android) | Always frees the turn |

- **Damage.** Availability only. The messages stay on the phone and the watermark does not move. The failure is silent for automatic backups.
- **Recommendation: a bug record.** Close the connection when the run is cancelled, and set a total time limit for each server command. Until then, tell the owner the remedy: force-stop the app, then back up.
- Classification: defer-justified — ruling 182 (SC-6) accepts the limit, and the cure is a change to the mail transport, outside this story's files.

### Low

**S-2. Broadcasts can delay the owner's backups, but not stop them.** `receiver/BackupBroadcastReceiver.java:50-54`; `Sched:407`; `AndroidManifest.xml:148-155`.

- The receiver is exported without a permission. Its only guard is the setting, which is off by default in the code and on the settings screen. Contract CNTR-MODERNIZATION-005 fixes both.
- A loop of broadcasts does not starve anyone; see question 1. The residual risk is one broadcast turn ahead of the owner's backup. That turn can be long only while many messages are still waiting.
- **Recommendation: accepted.** Nothing beyond the existing setting is needed. The rest is BUG-032 (item 1, mobile data).
- Classification: defer-justified — the entry point is older, frozen by contract, off by default, and safer after this story than before.

**S-3. Through the main screen, another app can keep the owner's manual backup at the end of the line.** `Main:526-533`, `:554-557`; `Sched:448`.

- This is BUG-035, item 1, and does not need the "3rd party integration" setting. Each such start replaces the `MANUAL` work. If that work is waiting, its replacement joins the end of the line.
- Before, a replaced manual backup had usually uploaded something. One that is replaced while it waits has uploaded nothing.
- The attack is visible, because the app comes to the front each time. Automatic backups go on.
- **Recommendation: add this effect to BUG-035, item 1.** No new record.
- Classification: defer-justified — the entry point is older and lies outside the files this story may change.

**S-4. The waiting state can stick on a reopened screen.** `VM:341-347`; `Row:242-247`, `:271-298`.

- If the screen is closed while a manual backup waits and the process lives on, the reopened row shows "Waiting…" until the process ends. "Stop" cancels nothing, and Restore stays disabled.
- This is a usability limit, not a security hole. Its one relevant side: the owner believes the backup was stopped, and it still uploads, to the owner's own mailbox. Ending the process clears it.
- **Recommendation: accepted here; to the later screen story (PO-P).** That story should make "Stop" cancel the `MANUAL` work even when no observer is alive.
- Classification: defer-justified — the same trap exists today with the state `BACKUP`, and the owner has placed the screen's rework in a later story.

### Informational

- **I-1. The encryption gate is read when work is queued, not at the turn.** A wait widens the gap that BUG-032, item 3 describes. Recommendation: name the second place there; the natural spot for the check is `backUpAtItsTurn` (`BW:186`).
- **I-2. `sdlc/.skill-context.json` is untracked and not ignored.** It holds only framework state, no private data. Recommendation: leave it out of the commit.
- **I-3. The init script is in the repository,** at `evidence/tools/u086_limit.init.gradle`, not outside it as the brief says. It only sets a six-minute limit on test tasks and works only when named with `-I`. Harmless.
- **I-4. `u086.py inject <id>` can be run by hand.** It then writes a fault into production files without a log entry; the shell script is the guarded way. It refuses unless the files are exactly this story's end state, and `git status` shows the edit. Accepted.

## Assessment by Review Question

### 1. Denial of service through the lock

- **Order.** The lock serves waiting runs in order of arrival, and a newcomer cannot overtake. The planner and two gates read this in the library's class files; I did not repeat that. The tests show it for three waiting runs.
- **A stream of broadcasts.** Each new one cancels the waiting one, which leaves the line, and joins the end. A manual run that already waits keeps its place.
- **Most that can stand ahead of a new manual run:** the holder and one waiting run each of `INCOMING`, `REGULAR` and `BROADCAST_INTENT`.
- **A replaced broadcast that is running** keeps the turn only until its current message is uploaded, because the loop checks for a cancel before each message (`BW:383`). The next in line then gets the turn, not the new broadcast.
- **With nothing to back up,** a broadcast run only queries the phone and does not log in (`BW:305-314`).
- **Compared with before:** such an app could already start backups at will and make them overlap the owner's, which could lose or double an SMS. That is gone. In exchange it can delay the owner by one turn.
- **With S-1:** a broadcast backup ignores "Require Wifi", so it can be started on a network the owner would not have used. A hang there now also blocks the other types.

### 2. A turn that is never given back

No path found where a bug keeps it:

| Path | Reading |
|------|---------|
| Between taking and the `try` | No statement that can throw or suspend (`Turn:45-50`) |
| `ifBusy` throws | It runs only after a failed `tryLock()`, so nothing is held yet |
| The work throws, errors included | `finally` gives the turn back |
| Cancel while waiting, or at the hand-over | The library passes the lock on; both cases tested |
| Refused login and second attempt | Inside the same turn; not taken twice (`BW:500-549`) |

What remains is a blocked call: S-1.

### 3. Logs and state

- New line: `waiting for another backup to finish (type=…)` at `BW:181`. It holds the type's name only. The "skipped" line keeps its wording and can now also appear at the turn.
- No other log line was added or changed. I found no caller in `app/src/main` that writes to the app's log file, so the new lines go to the system log.
- WorkManager stores one pair for the wait: `state` = `WAITING_BACKUP` (`BW:182`).
- The new string and the README sentence contain nothing sensitive.

### 4. New surface

None. The manifest, receivers, network code and credential handling are unchanged. `BackupTurn` is `internal`, its lock is private, and it is used in one place. No other process can reach it.

### 5. Skipping a backup

- The second check covers only `INCOMING` and `REGULAR`, only after a wait, and reads the setting fresh (`BW:168-173`, `:188`). Off and on again during the wait still backs up; tested.
- A skipped run changes no watermark or record. The next backup takes the messages. Until then nothing says that they wait, which is what the owner chose by switching off.
- The transport, account and limit are also read at the turn (`BW:198-213`). A backup that waited uses the account as it is then, not an old one.

### 6. The screen

See S-4. In the normal case "Stop" cancels the waiting backup and Restore is disabled, which also avoids the overlap with a restore.

### 7. Tests, evidence and tools

- I searched the new test files, the story, plan, gate reports, log and evidence. I found no user name, host name, owner's name, profile path, drive path, e-mail address, IP address or credential. The one hit for the application-data folder is a search pattern in the plan (`plan.md:2635`).
- The numbers are of the form `+1555…` and fictional. "Token" and "password" appear only as class names and prose.
- `u086_inject.sh` overwrites seven production files from the copies in the work folder and deletes only `app/build/test-results/testDebugUnitTest`. It checks hashes and status first. Run again today it does nothing: every id has an entry, and `restore` needs an open one.
- `u086.py` writes only if every result has the expected hash. Neither tool calls `diff` or `cmp`, or uses the network itself; Gradle may, if its cache lacks something.
- "Work folder" is mentioned, but no path of it is given.

### 8. Dependencies and build

- `git diff` and `git status` show nothing for the build files, `gradle/` (verification metadata included) and `k9mail-vendored`.
- `kotlinx-coroutines-core` 1.7.3 is a direct dependency (`app/build.gradle:118`). The recorded debug runtime tree resolves to 1.7.3 (`sdlc/artifacts/build/sprints/sprint-017/U-060/evidence/after-deps-debugRuntime.txt:17`). That record is from sprint 017; the declaration is current.

### Security Checklist

- [x] No hardcoded credentials or secrets
- [x] Input validation (no new input; the broadcast carries none that is read)
- [x] Output encoding and injection (no query or command text changed)
- [x] Authentication tokens (handling unchanged; the second attempt stays inside the turn)
- [x] Authorization (the broadcast's setting is unchanged; S-3 is older)
- [x] Sensitive data at rest and in transit (unchanged)
- [x] Error messages and logs (type names only)
- [x] Dependencies (unchanged)

### Runtime Claims Verified

- [x] `## Runtime Claims` read: twelve claims, each with a probe, its design and raw output.
- [x] The design is adequate for each claim as worded. The busy run stands on its own thread at a gate, and "waits" needs the worker's own log line. Each claim's probes were seen failing under a matching fault.
- [x] Escape-hatch entries: none.
- [x] Completeness: the security-relevant criteria (AC-1, AC-3 to AC-6, AC-9) are covered. A broadcast replacing a waiting broadcast is tested in its parts and disclosed as untested in sequence; no criterion asks for the sequence.
- [x] The tools and commands name only this repository; none wrote into `../amp`.
- [x] UNVERIFIED (escape-hatch) claims: None.

## What Was Not Checked

- Nothing was run: no build, test, device or network. Test results are the developer's evidence.
- The hang of S-1 is read from the code, not reproduced. The behaviour of TCP, Android's job limits and WorkManager's stop come from the gate reports or general knowledge.
- The plan was searched and read in part, not in full. Of the evidence I read the start checks, the red run, the end gate, part of the mutation log and two of the 29 injection results; the rest was searched by pattern.

## Phase Completion Report
---
story_id: "U-086"
phase: "security-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-086/review-security.md"
story_status: "in-progress"
current_build_phase: "review"
blockers: 0
warnings: 4
errors: []
notes: "Critical 0, High 0, Medium 1, Low 3, Informational 4. Medium S-1: a hung network call holds the one lock until the process ends, and reads have no total limit either; new bug record. No change needed before the commit."
---
