---
artifact_type: review-security
story_id: "U-078"
verdict: "PASS"
agent: "Security Reviewer"
timestamp: "2026-12-23T21:09:45Z"
blockers: 0
warnings: 0
---

# Security Review: U-078

## Review Summary

This is a text-only change in the working tree over `f5318efc`. It adds no security risk: no code, manifest, permission, build, lint, dependency or verification file differs. Neither new text reveals anything or claims that a backup has happened. There are no Critical, High, Medium or Low findings.

## Verdict: PASS WITH FINDINGS (Informational only)

## Findings

### Blockers

None.

### Warnings

None.

### Informational

| Id | Severity | File:line | Finding | Why it matters | Introduced or pre-existing | Suggested fix or owner |
|----|----------|-----------|---------|----------------|----------------------------|------------------------|
| F-1 | Informational | `app/src/main/res/values/strings.xml:170`, `README.md:318-319`; behaviour at `app/src/main/java/com/zegoggles/smssync/scheduler/WorkManagerScheduler.kt:441` | "Tap Backup to back up now" starts a backup with `Constraints.NONE`, so it can use mobile data with "Require Wifi" on. The help text does not say so. The README implies it only by the word "scheduled". | Data cost and network choice, not exposure by itself. The unchanged description at `strings.xml:173`, "Only backup when connected to Wifi", promises more than the button does. | The behaviour and line 173 are pre-existing. The new text invites the tap. | No change in this story (ruling 112 fixed the wording). Orchestrator: consider line 173 in a later text pass. |
| F-2 | Informational | `README.md:316-317`; `WorkManagerScheduler.kt:162` | With a 30-minute or 1-hour schedule, the wait restarts each time a further message is noticed. Messages that keep arriving can therefore postpone the incoming backup repeatedly, with no stated limit. | A user must not delete an SMS on the assumption that time alone has put it in the mail account. Neither text says that it has, and `strings.xml:170` says "or longer". | The behaviour is pre-existing. The text now discloses it. | None required. |
| F-3 | Informational | `evidence/tools/u078_text.py:172` (also `:79`); `plan.md` device steps 5 and 6 | An uncaught exception (bad or missing dump) prints a traceback to stderr, which can hold absolute paths (not the dump's content). The plan's hygiene scan (I2 step 6) runs before `evidence/AC10-emulator.txt` exists. | A profile path could be copied into that evidence file unscanned. | Introduced (plan). | Orchestrator: record only the printed result lines, then run the same scan over `AC10-emulator.txt` before committing. |
| F-4 | Informational | `implementation-log.md:130` | The one Runtime Claim gives a summary of the test class result, not the command and raw output. | The probe record is thinner than the checklist asks. The claim is not a security claim. The two cited tests exist and can fail (`app/src/test/java/com/zegoggles/smssync/worker/BackupTriggerWorkerTest.kt:196-223`), and `evidence/I2-gate.txt` shows the unit-test task and `exit=0`. | Introduced. | None required for this gate. |

## The Questions Asked

1. **Scope: confirmed.**
   - `git diff --stat f5318efc` lists exactly the 26 files. `git diff --name-only` outside `README.md` and `app/src/main/res` prints nothing.
   - Nothing is staged, no file mode changes, and no index entry is hidden by a skip or assume-unchanged flag.
   - I compared all 25 `strings.xml` files with `f5318efc` in my own script. Each locale file is the old file minus exactly the one line, and the default file differs in that one line only (line endings normalised; all 25 parse).
2. **New texts: no unsafe claim found.**
   - Neither says a message is already backed up. Both say a backup can be late, and the help text gives no upper bound. F-1 and F-2 are the limits.
   - With degraded credential encryption the Backup button enqueues nothing but shows an error (`MainViewModel.kt:130-136`), so it does not fail silently.
   - The string is 225 ASCII characters with no child element, `%`, `&`, `<`, quote, apostrophe, backslash, `@`, `?` or URL. It is defined once and used once (`xml/preferences.xml:198`).
   - The 13 added lines hold no non-ASCII or control character, link or HTML. Nothing reveals anything sensitive.
3. **Tool: safe for its purpose.**
   - Only `apply` writes (`u078_text.py:120-122`). It writes only the 26 fixed relative paths, and only when all old texts match. `start`, `end`, `apk` and `ui` write no file.
   - Subprocesses take argument lists with no shell. `apk` prints configuration names, not string values.
   - `ui` prints only the two constant texts, their `bounds` attributes and counts (`:171-176`). No dump text reaches its normal output, even if the dump is of the wrong screen.
   - The "Auto backup settings" restriction is sufficient. That screen (`preferences.xml:181-220`, `AutoBackupSettings.java`) sets no summary from account or message data. The dump stays outside the repository and is deleted.
   - The device step's `logcat` filter emits only matched times and event names (`grep -o`).
   - F-3 covers tracebacks.
4. **Evidence: clean.**
   - I read `I0-start.txt`, `I0-claims.txt`, `I1-edits.txt`, `I2-apk.txt`, `I2-final-checks.txt` and `I2-gate.txt`.
   - I searched the implementation log and all of `evidence/` for mail addresses, profile and drive paths, and the current user and host names. The only hit is a public documentation URL (`I0-start.txt:41`), a false positive of the drive-letter pattern.
   - The gate log's repository path is replaced by `<repo>`.
5. **Anything else in the diff:** nothing with a security bearing.

## Security Checklist

- [x] Input validation: no input handling changes
- [x] Path traversal prevention: the tool uses fixed paths; its arguments come from the developer and orchestrator
- [x] Authentication/authorization: unchanged
- [x] Data exposure: none in the texts, tool output or evidence read
- [x] Error handling (no information leakage): app unchanged; see F-3 for the tool
- [x] No hardcoded credentials or secrets in the diff or the tool
- [x] Dependencies: unchanged (no new vulnerability assessment made)

## Runtime Claims Verified

- [x] `## Runtime Claims` inventory read: one entry (timing)
- [x] The entry has a probe with a stated design; its output is summarised (F-4)
- [x] Design judged adequate for the mechanism: a second trigger replaces the waiting work, and a new request carries the configured delay. The real 30-minute and 1-hour waits were not observed, as the log discloses
- [x] No escape-hatch entry. UNVERIFIED (escape-hatch) claims: none
- [x] No security-relevant runtime-behavior criterion, so no under-declaration for this review. AC-10 (on the device) is still to be run by the orchestrator
- [x] The declared probe is the in-repository test run; nothing in it writes to a sibling repository

## Not Checked

- No Gradle, build, test, lint, APK inspection, device or network run. The gate, lint and APK results are read from the evidence, not reproduced.
- `app/build` was not read.
- The unchanged platform and library behaviour behind the texts (standby buckets, the 15-minute trigger period, `ListPreference` summary formatting).
- Whether the last words of the summary are visible on screen (device step).
- `sdlc/.skill-context.json` (untracked, not part of this story).

## Phase Completion Report
---
story_id: "U-078"
phase: "review/security-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-078/review-security.md"
story_status: "in-progress"
current_build_phase: "review"
blockers: 0
warnings: 0
errors: []
notes: "Text-only change with scope confirmed at 26 files. Four Informational notes; the one to act on is scanning AC10-emulator.txt after the device check."
---
