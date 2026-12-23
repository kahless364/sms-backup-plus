---
artifact_type: review-code
story_id: "U-078"
verdict: "PASS"
agent: "Code Reviewer"
timestamp: "2026-12-23T21:10:23Z"
blockers: 0
warnings: 4
---

# Code Review: U-078

Scope: the uncommitted working tree on `f5318efc`. `$S` is `app/src/main/java/com/zegoggles/smssync/scheduler/WorkManagerScheduler.kt`, `$T` is `app/src/main/java/com/zegoggles/smssync/worker/BackupTriggerWorker.kt`.

## Verdict: PASS WITH FINDINGS

Nothing Critical, High or Medium is open. Four findings are Low and four are Informational. None needs a change before the commit.

- **No sentence of the two new texts is false against the code.** Two README sentences are true but leave something out (R-1, R-2). Both go to the owner as proposed wording.
- **"Up to about 15 minutes" is right as an upper limit.** An SMS that arrives when the trigger has not run for 15 minutes is noticed within seconds. An SMS that arrives soon after a trigger run waits for the rest of the 15 minutes.
- **The change is exactly the 26 planned files.** Nothing else that Git tracks differs from HEAD, and nothing is staged.
- **Still open:** the device check AC-10 (orchestrator). It should also record whether the end of the help text is visible (R-4).

## Findings

No blockers.

| Id | Severity | File:line | Finding | Why it matters | Suggested fix or owner |
|----|----------|-----------|---------|----------------|------------------------|
| R-1 | Low | `README.md:315-316`; `$S:218`, `:220-223`; `Consts.java:33` | "A further message noticed during the wait starts the wait again" is true but too narrow. The trigger watches the whole SMS store (`content://sms` with descendants), so a sent message counts too. With "Backup after call" on, a call also counts. Marking a message as read or deleting one probably counts as well (platform knowledge, not checked) | With a 1-hour schedule, normal phone use can restart the wait again and again. The reader would blame only new messages | Owner, optional: "a further message (received or sent), or any other change to your messages, noticed during the wait starts the wait again". Classification: defer-justified — the wording is the owner's and the present sentence is not false |
| R-2 | Low | `README.md:318-319`; `$S:155`, `:301`, `:553-563` | The README names the Wi-Fi condition but not the general one. With "Require Wifi" off, a scheduled backup still waits for a network connection (`CONNECTED`) | A phone without a connection is a common reason for a late backup, and the README does not name it. The help text is covered by "or longer, for example" | Owner, optional: "A scheduled backup also waits for a network connection, or for Wi-Fi if "Require Wifi" is on." Classification: defer-justified — the wording is the owner's and the present sentence is not false |
| R-3 | Low | `implementation-log.md`, "Beyond the plan" and the `:app:lintDebug` row of the I2 table | Three claims have no saved evidence: only `resources.arsc` differs between the APKs; the lint XML report equals I0's; package `activity` covers 198 lines at I0 and 188 at I2. The `evidence/` folder has no entry list, no lint comparison and no coverage file | These claims cannot be checked from the repository. No criterion rests on them: AC-8 rests on the saved gate and lint results | Orchestrator or QA: save the comparisons, or mark the three claims "not saved as evidence" in the log. Classification: defer-justified — it needs the build outputs, which this review may not read |
| R-4 | Low | `app/src/main/res/values/strings.xml:170` | The help text has 225 characters; the old one had 43. The plan estimates 5 to 6 lines at normal text size and a limit of 10 lines in the settings library (plan L9). With very large text the end is cut off | The cut part is the advice: open the app, or tap Backup | Orchestrator, in AC-10: record whether "to back up now." is visible, as the plan's device check says. Classification: defer-justified — it can only be seen on a device; the plan accepted the risk (SC-3) |
| R-5 | Informational | `strings.xml:170`; `README.md:313-315` | The texts do not say that a single SMS is usually noticed within seconds. They give only the limit | None for correctness. "Can" and "up to" are right | No change. Classification: defer-justified — informational, no defect |
| R-6 | Informational | `strings.xml:170`, `:172-173`; `README.md:319` | (a) The Backup button is on the main screen, not on the settings screen that shows this text. (b) In other languages the button has a translated name, but the text says "Backup". (c) The README writes "Wi-Fi" beside the app's label "Wifi". (d) The code asks for an unmetered network, so a Wi-Fi marked as metered does not count | Small wording points. (b) was accepted by the owner. (d) is the same simplification the app's own label makes | No change. Classification: defer-justified — informational, wording approved by the owner |
| R-7 | Informational | `evidence/tools/u078_text.py`, functions `start`, `end`, `apk`, `ui` | Limits of the tool's checks; see "The tool" below | None changes a result here | No change; the tool is for this story only. Classification: defer-justified — informational, no defect |
| R-8 | Informational | Brief for this review; `U-071/evidence/IC5-devices.txt:33-40` | The brief says the trigger fired 5 seconds after the SMS in the U-071 check. The record shows 10 seconds: SMS at 10:21:02, trigger at 10:21:12. Five seconds is the time from pressing Backup | Only the figure changes; the conclusion is the same | Use 10 seconds if the figure is quoted. Classification: defer-justified — informational, outside this story |

## Sentence by Sentence

### What delays what

1. **Noticing the SMS.** The trigger is periodic work with the minimum period of 15 minutes and only content conditions (`$S:125`, `:217-232`). After each run, the next one gets the period as a minimum wait (BUG-025, facts table; the measurement shows "Minimum latency: +14m59s993ms").
   - No run in the last 15 minutes, or newly registered: it fires on the change itself. Seen after 10 s (U-071) and 11 s (U-077; BUG-025 record).
   - A run less than 15 minutes ago: the SMS waits for the rest of the period. Seen: 14 min 22 s and 9 min 37 s (U-075).
   - The app's process being alive does not change this. WorkManager's in-process scheduler ignores work with content triggers (BUG-025, read in 2.12.0, not in the 2.9.1 in use).
2. **The chosen wait.** `$T:68` calls `scheduleIncoming()`, which enqueues the backup with the full delay and replaces a waiting one (`$S:154-162`).
3. **Android's hold.** Both jobs can be held when the app has no job quota.

The text can overstate the delay for an SMS that arrives while an earlier incoming backup is still waiting: that backup takes it along. "Can" and "up to" cover this. For the long schedules the limit alone would understate it, which is why the restart sentence is needed.

### Help text (`strings.xml:170`)

| Sentence | Result | Source |
|----------|--------|--------|
| "Wait after an SMS arrives before backing up." | True, when auto backup is on and the schedule is not "Never" | `$S:147-152`, `:157`; `arrays.xml` 60, 180, 1800, 3600, -1; `Defaults.java:15` |
| "The backup can start up to about 15 minutes later than this, …" | True for 1 and 3 minutes. For 30 minutes and 1 hour a restart can make it longer, which the next part allows | `$S:125`, `:225-232`; U-075 device record |
| "… or longer, for example if you rarely open the app." | True; it gives no upper limit. Rests on device records | Measurement of 2026-11-21; U-075 evidence, step (ii) |
| "Open the app to let a held backup run, …" | True for a backup Android holds. Rests on device records from one emulator. It does not end the 15 minutes, the chosen wait or a wait for a network | Measurement, 07:42:50; observation, run 2, 09:46:36 |
| "… or tap Backup to back up now." | True. No delay, no network condition. The app is on screen, so the hold does not apply in practice. A failed credential encryption blocks it and shows an error | `MainViewModel.kt:128-153`; `$S:431-452` |

### README answer (`README.md:307-319`)

| Sentence | Result | Source |
|----------|--------|--------|
| "Incoming backup schedule is used for incoming messages." | True; unchanged text. It also serves sent messages, and calls if that setting is on | `$S:217-223` |
| "3 minutes here means that SMS Backup+ waits about 3 minutes after an incoming SMS before it starts a backup." | True together with the second paragraph | `$S:157` |
| "It is a full backup (including any sent messages)." | True for the enabled message types; unchanged text | `BackupWorker.kt`, `getEnabledBackupTypes` |
| "Set the incoming schedule to a low value if you want new messages backed up soon after they arrive." | True as advice; it promises no time | - |
| "The backup does not always start on time." | True | Device records |
| "SMS Backup+ notices new messages at most about once every 15 minutes, so a backup can start up to about 15 minutes later than the incoming schedule." | True as a limit. For 30 minutes and 1 hour only together with the next sentence. A settings change registers the trigger anew and can make it fire sooner | `$S:125`, `:225-239`; `App.java:371-383` |
| "With a schedule of 30 minutes or 1 hour, a further message noticed during the wait starts the wait again." | True, but incomplete (R-1). **Why these two:** the trigger can fire again after 15 minutes at the earliest, and only these waits are longer than that. With 1 or 3 minutes a restart needs a backup that is held or waits for a network; it then adds 1 or 3 minutes | `$T:68`; `$S:157`, `:162` (`REPLACE`). Read in the code, not seen on a device with these schedules |
| "If you rarely open SMS Backup+, Android can hold the app's background work for longer." | True. Rests on device records | As above |
| "Opening the app lets a held backup run; …" | True for a held backup. Rests on device records | As above |
| "… tap Backup to back up at once." | True | As above |
| "With "Require Wifi" on, a scheduled backup also waits for a Wi-Fi connection." | True for the incoming, the regular and the boot backup. Not for the button, nor for a backup started by another app; the sentence claims neither. See R-2 for "Require Wifi" off | `$S:155`, `:301` (regular `:194` and boot `:273` both go through `registerRegular`), `:441` and `:400` (`Constraints.NONE`), `:553-563` |

Both texts are the owner's wording word for word: the help text equals AC-1, and the README equals AC-2 with rulings 112 and 114. I compared them by script.

## The Deleted Translations

- **Is this what was decided?** Yes: story AC-4, plan D-1 and 3.3, ruling 54, and the owner's answer PO-M.
- **Is the string still used correctly?** Yes: `preferences.xml:198` is unchanged. The translated title stays in all 24 files.
- **Does a language now lack a string without a default?** No. Every string defined in a locale file also has a default. The one missing in the 24 files is `ui_auto_backup_incoming_schedule_desc`, and its default exists.
- **Lint.** `MissingTranslation` is set to `ignore` (`app/lint.xml:8`). `ExtraTranslation` cannot arise, because it reports a translation without a default. `I2-lint.txt` shows no new issue and 51 filtered. The baseline has 51 entries, 18 of them in a `strings.xml`; none names this string.
- **Does another string repeat the old claim?** No. In all 24 files I listed the auto-backup, schedule and after-call strings, and every line that names minutes in the languages that spell them. Minutes appear only in the list entries (1, 3 and 30 minutes). The after-call texts promise no time.
- **Elsewhere outside `sdlc/`?** No. I searched the README, `CHANGES`, `DEVELOPMENT.md`, `metadata/`, the assets and the default strings. The plan's search used English words only, so on its own it did not cover the locale files; my listing closes that gap.

## The Tool

`u078_text.py` has the planned blob `84e23b34…`. It applies only the planned edits, and it refuses a file whose old text is not there exactly once.

**Bytes kept.** For all 24 locale files, the working file equals HEAD's file minus the one line, byte for byte after line endings are normalised. All use CRLF throughout, as the checkout does. I read the bytes around the deleted line in `values-ru`, `values-ko` and `values-zh-rTW`; the last keeps its byte-order mark.

**Can a check pass blindly?**

| Mode | Limit |
|------|-------|
| `start`, `end` | A file that differs from the planned blob gives only a `NOTE`, by design. No `NOTE` was printed. `end` looks at the 26 files only; the separate `git status` check covers the rest, and I repeated it |
| `apk` | It stops reading a string's values at the first line it cannot parse, so a translation with a line break could hide. The old translations had none, and the title was found in all 25 configurations |
| `ui` | It cannot tell how old a dump is or which app it shows. It also passes when the text is cut off on screen. The plan's steps handle the first point; the person at the emulator handles the last |

## Evidence Checked

| Claim of the log | Result |
|------------------|--------|
| 909 tests in the count | Confirmed: I ran the count at HEAD and over the working tree, 909 both times. The JUnit totals say 909, 0 failures, 2 skipped |
| Numstat and end blobs | Confirmed: 26 files, 13 insertions, 29 deletions; `e8204ff7` and `47781ae9` as planned |
| Lint: no new issue, 51 filtered, before and after | Confirmed in `I0-lint.txt` and `I2-lint.txt`. "The XML report equals I0's" has no saved evidence (R-3) |
| Only `resources.arsc` differs between the APKs | **Not confirmed**: no saved evidence (R-3). `I2-apk.txt` does show the new text in the default configuration only, in both APKs |
| `BackupTriggerWorkerTest`: 15 tests | The class has 15 `@Test` methods, and the two named tests exist and test what the log says |

**Runtime claim (the wait starts again).** The probe is adequate for the code: one test shows the replacement and one shows the full delay, and both would fail if the first request were kept. The tests use 60 seconds; the delay is passed through as a plain number, so 1800 and 3600 take the same path. The real wait on a device is **not verified**, and the log says so. No other new runtime claim is undeclared; the hold and its release are cited from earlier device records.

## Hand-overs

| Item | Sentence it could make untrue |
|------|-------------------------------|
| **U-086** (backups wait for one another) | "Tap Backup to back up now / at once": a manual backup would wait behind a running one, in order of arrival (its B-1, B-3). Also "up to about 15 minutes later": an incoming backup could wait behind a long one. The story does not mention these texts; it should |
| **BUG-043** (nothing registered after a move to a new phone) | "SMS Backup+ notices new messages at most about once every 15 minutes": without the trigger it never does. "Opening the app lets a held backup run": opening registers nothing, so nothing is held |
| **PO-E** (open: should incoming backups need a login and a first backup?) | "Waits about 3 minutes after an incoming SMS before it starts a backup": untrue until both conditions are met |
| **BUG-025**, the re-armed one-time trigger (on file) | Every "15 minutes" sentence would go, and "with a schedule of 30 minutes or 1 hour" too, because every setting could then restart |
| **U-073** (WorkManager 2.12.0) | The 15-minute period and the content trigger must be checked again on the new version |
| **BUG-032**, question Q-1 (backups started by another app) | "A scheduled backup also waits for a Wi-Fi connection" stays true, but would be incomplete if that backup gets the condition too |
| **U-083** (switching auto backup off) | None becomes untrue. A waiting backup is then cancelled, so opening the app no longer runs it |

## Criteria

| Criterion | State |
|-----------|-------|
| AC-1 to AC-7, AC-9 | Met; checked by reading |
| AC-8 | Met by the saved evidence; QA runs the gate again |
| AC-10 | Open (orchestrator) |

No registration, call site, contract or code changed, so there is nothing to trace beyond `preferences.xml:198`. A capabilities inventory does not apply. CNTR-MODERNIZATION-004 INV-1 requires the replacement that the restart sentence describes; it is not contradicted.

## How I Checked, and What I Did Not

**Checked:** the full diff; the story; the plan's amendments and its sections 1a, 2, 3, 5, 8 and 11 and device check; the log; all evidence files and the tool; the scheduler, trigger worker, backup worker, `App.java` and `MainViewModel.kt` where they apply; the resources; the device records of BUG-025, U-071, U-075 and U-077. Two read-only scripts ran from a folder outside the repository.

**Not checked:**
- Anything that needs Gradle, a device or `app/build`: the gate, lint, the APK contents and the coverage.
- The text on a screen, and the fallback on a phone set to another language.
- WorkManager's and Android's own code. The period, the job quota and the 10-line limit rest on the records and the plan.
- The developer's work folder.

## Phase Completion Report
---
story_id: "U-078"
phase: "review/code-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-078/review-code.md"
story_status: "in-progress"
current_build_phase: "review"
blockers: 0
warnings: 4
errors: []
notes: "No sentence of the new texts is false against the code; four Low and four Informational findings, none needed before the commit. AC-10 is still open."
---
