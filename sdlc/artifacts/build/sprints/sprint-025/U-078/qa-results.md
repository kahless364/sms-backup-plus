---
artifact_type: qa-results
story_id: "U-078"
verdict: "PASS"
agent: "QA Analyst"
timestamp: "2026-12-23T21:18:56Z"
ac_total: 10
ac_passed: 10
ac_failed: 0
tests_run: 909
tests_passed: 907
---

# QA Validation: U-078

## Verdict: PASS

All ten criteria are met. Both new texts equal the approved wording byte for byte, the 24 translations are gone from the sources and from both APKs, and no sentence is false against the code. AC-10 and two claims about Android's behaviour rest on the orchestrator's device records; I observed neither. No finding blocks the commit.

**State tested:** the uncommitted working tree on `f5318efca61e710c2c7b8fb23ed64e5434e5b6ed`. `README.md` is blob `e8204ff7…` and `app/src/main/res/values/strings.xml` is blob `47781ae9…`. Before my first run and after my last, exactly the 26 expected tracked files differed from HEAD, nothing else under `app/` did, and nothing was staged.

**Commit-range commands:** where a criterion names `<start>..<end>`, I ran the working-tree form. The orchestrator repeats the plan's "After the commit" commands on the commit.

In this file `S` is `app/src/main/java/com/zegoggles/smssync/scheduler/WorkManagerScheduler.kt` and `T` is `app/src/main/java/com/zegoggles/smssync/worker/BackupTriggerWorker.kt`.

## Acceptance Criteria Results

| AC | Status | Evidence |
|----|--------|----------|
| AC-1 default string | PASS (met) | `app/src/main/res/values/strings.xml:170`: defined once; value equals the story's text byte for byte (225 characters, no child element). Numstat `1	1`, that line only. `app/src/main/res/values/arrays.xml` and `app/src/main/res/xml/preferences.xml` unchanged |
| AC-2 README answer | PASS (met, read with the two dated corrections) | `README.md:307-319`: two paragraphs, equal in words, punctuation and split to AC-2 with rulings 112 and 114. One hunk, numstat `12	4`; the rest of the README is identical to HEAD |
| AC-3 other promising texts | PASS (met) | The first search at `74b31759` gives exactly the seven listed hits. Now: `CHANGES:21`, `README.md:315` (new text), `strings.xml:144`, `:169`. No unlisted promise; see "Old Claim Elsewhere" |
| AC-4 translations deleted | PASS (met) | The name is left in two places: `strings.xml:170` and `app/src/main/res/xml/preferences.xml:198`. 24 files with `0	1` each; the removed line is the string's in each; the translated title stays in all 24 |
| AC-5 texts are true | PASS (met, with a stated reading) | Claim table below. Claims (c) and (d) are judged from device records, not observed by me. Q-1 to Q-3 are omissions, not false statements |
| AC-6 fits U-070 and U-075 | PASS (met) | (a) U-070's additions (`README.md:87-90`, `:280-284`) are unchanged and are about when a hidden message is backed up, not when a backup starts. (b) `README.md:307-319` and `strings.xml:170` mention neither staying on screen nor a notification |
| AC-7 no code or build change | PASS (met) | `git diff --stat` against HEAD is empty for `app/src/main/java`, the manifest, `app/build.gradle`, both lint files, `res/xml`, `arrays.xml`, the tests, `gradle/`, `build.gradle` and `settings.gradle`. The changed files are the 26 |
| AC-8 gate and lint | PASS (met) | My gate and lint both ended `exit=0`; see "Runs". Start state: read from `evidence/I0-gate.txt`, `I0-junit-totals.txt` and `I0-lint.txt`, not repeated. `app/lint.xml:8` still ignores `MissingTranslation` |
| AC-9 test count | PASS (met) | 909 at HEAD and 909 over the working tree. No test names the string or the old text (search exit 1). The two tests that support claim (b2) are at `app/src/test/java/com/zegoggles/smssync/worker/BackupTriggerWorkerTest.kt:196` and `:215` |
| AC-10 seen on the device | PASS (met; rests on the orchestrator's record) | `evidence/AC10-emulator.txt:21-29` against `strings.xml:170`; see "Device Check" |
| Integration criteria | Not applicable | The story declares none; the one resource reference is checked below |

## Runs

Four Gradle runs, one at a time, all in the foreground. No log shows a download or a refusal by a repository. I stopped the idle daemon at the end with `--stop`.

| # | Command | Duration | Result |
|---|---------|----------|--------|
| 1 | `./gradlew --version` | seconds | `exit=0`; Gradle 9.9.2, JDK 25 |
| 2 | `./gradlew --console=plain clean :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification :app:assembleRelease` | 2 min 17 s | `exit=0`; 94 result files, 909 tests, 0 failures, 0 errors, 2 skipped; every coverage floor held |
| 3 | `./gradlew --console=plain :app:lintDebug` | 42 s | `exit=0`; "no new issues (and 51 errors filtered by baseline …)" |
| 4 | `./gradlew --console=plain :app:jacocoTestReport` (the reserve, to read the figures; the tests were up to date and did not run again) | 13 s | `exit=0` |

**Coverage:** `activity` 198 of 1,008 lines and `preferences` 448 of 547, both known readings (BUG-039, items 3 and 4). `receiver` 19 of 32, as ruling 170 expects. `scheduler` 170 of 219, `worker` 10 of 10. The report's note that `MainActivity` does not match its execution data is known (U-072 QA, F-4).

## Text Comparison

Done by my own script. It takes the expected texts from the story file, not from the developer's tool.

| Check | Result |
|-------|--------|
| Default string after XML parsing against AC-1 | Equal, byte for byte |
| README paragraphs against AC-2 | Equal. AC-2's original text plus the two corrections gives the story's "as built" quote |
| XML parsing | All 25 `strings.xml` files parse |
| Bytes of the 24 locale files | Each equals HEAD's blob minus the one line, after CRLF is normalised to Git's LF |
| Bytes of the default file | Equals HEAD's blob with that one line replaced |
| Encoding and line endings | All UTF-8 and CRLF throughout, as `core.autocrlf` checks them out; no mixed file; final newlines kept |
| Byte-order mark | Only `values-zh-rTW/strings.xml` has one, at HEAD and now |

The working files' line endings before the edit cannot be read any more. HEAD's blobs hold LF, so Git sees no line-ending change.

## Claims Against the Code

| Claim | My reading | Result |
|-------|------------|--------|
| (a) Waits the chosen time after an SMS | `T:68` calls `scheduleIncoming()`, which sets the full delay (`S:157`). Choices 60, 180, 1800, 3600 seconds and -1 (`arrays.xml:100-106`); default 60 (`app/src/main/java/com/zegoggles/smssync/preferences/Defaults.java:15`) | True |
| (b) Notices messages at most about once every 15 minutes, so up to about 15 minutes later | The trigger is periodic work with a 15-minute interval (`S:125`, `S:225-232`) whose only condition is a content change (`S:217-223`) | True as an upper limit; see point (a) below |
| (b2) With 30 minutes or 1 hour, a further message restarts the wait | Each trigger run replaces the waiting `INCOMING` work (`S:162`, `REPLACE`) with a new full delay (`S:157`). Only these two waits exceed the 15-minute period | True. Both supporting tests passed in my gate, with the 1-minute delay. **UNVERIFIED in real time** for 30 minutes and 1 hour |
| (c) Android can hold the work for longer | Record of 2026-11-21: bucket 50, three jobs held with `WITHIN_QUOTA` unsatisfied; backups 17 min 50 s and 11 min 56 s after arrival. U-075 record: nothing ran for about 15 minutes after a boot | Supported by the records; not observed by me |
| (d) Opening the app lets a held backup run | Records: held jobs ran at 07:42:50, and at 09:46:36 on the second occasion, as the app was opened. One emulator only; the first time an installation came seconds earlier | Supported by the records; not observed by me |
| (e) "Backup" backs up at once | `strings.xml:11`; `app/src/main/java/com/zegoggles/smssync/activity/MainViewModel.kt:143`; `S:440-447`: no delay, `Constraints.NONE` | True. With degraded credential storage it shows an error instead |
| (f) With "Require Wifi" on, a scheduled backup also waits for Wi-Fi | `S:553-563` asks for `UNMETERED`; used by the incoming (`S:155`) and the regular backup (`S:301`), the latter also after a boot (`S:273`) | True. A Wi-Fi marked as metered does not count |
| (g) What is not claimed | No mention of the regular schedule as a fallback, a notification or a battery exemption | Correct |

### The two points raised

**(a) Is "up to about 15 minutes later" still fair? Yes.** The 15 minutes come from `PERIODIC_MIN_INTERVAL_SECS` (`S:125`), the shortest interval WorkManager allows.
- If the trigger has not run in the last 15 minutes, or was just registered, it fires within seconds. That is the fast case seen today.
- If it ran recently, the next message waits for the rest of the period. U-075's record shows 14 min 22 s and 9 min 37 s. Its two trigger runs were 15 min 58 s apart, which "about" covers.
- Whether the app's process is alive does not explain the fast firing; the time since the last trigger run does.
- **The figure of 5 seconds is not in the record.** `sdlc/artifacts/build/sprints/sprint-025/U-071/evidence/IC5-devices.txt:33-40` has the SMS at 10:21:02 and the trigger at 10:21:12, so 10 seconds. The 11 seconds are confirmed (`sdlc/artifacts/build/sprints/sprint-025/U-077/evidence/IC3-emulator.txt:30`).

**(b) Is the new text wrong about "Require Wifi"? No.** The README limits the condition to a scheduled backup, which is right. The help text does not mention Wi-Fi. Only the old, unchanged string "Only backup when connected to Wifi" (`strings.xml:173`) says too much, and so do its 24 translations. That is a hand-over, not a finding against this story.

## Findings

All are low or informational. None fails a criterion. The wording is the owner's, so Q-1 to Q-3 are proposals.

| # | Severity | Finding | Proposal |
|---|----------|---------|----------|
| Q-1 | Low | `README.md:315-316` names only "a further message". The trigger watches the whole SMS store (`S:218`), so a sent message restarts the wait too, and so does a call when "Backup after call" is on (`S:220-223`). The code review has the same point (R-1) | "a further message (received or sent) noticed during the wait starts the wait again" |
| Q-2 | Low | `README.md:318-319` names only the Wi-Fi condition. With "Require Wifi" off, a scheduled backup still waits for a network connection (`S:558-559`). Same as R-2 | "A scheduled backup also waits for a network connection, or for Wi-Fi if "Require Wifi" is on." |
| Q-3 | Informational | `strings.xml:170`, "Open the app to let a held backup run": opening the app does not end the 15-minute period, the chosen wait, or a wait for a network or Wi-Fi | None needed; "held" carries it, and the plan (section 11) states the first case |
| Q-4 | Informational | The log's Runtime Claim summarises its probe and embeds no raw output (security review, F-4). My gate ran both tests itself and both passed, so the gap changes nothing here | None |

## APK and Lint Checks

Read from the APKs of my own gate with `aapt2` from `build-tools/36.0.0` and Python's `zipfile`.

| Check | Debug | Release |
|-------|-------|---------|
| SHA-256 | `ed9c3ad0039747eea128c9545dc0a546437daf1364d2dbd9f80e1a35913cd580` | `0d0e3593df31a1dbbe25edaf867088605e2e7831865ef4a914de8eb09178dc62` (equal to the developer's) |
| New description | One value, default configuration only, equal to AC-1 | Same |
| New text in `resources.arsc` | Once | Once |
| The 25 old descriptions in `resources.arsc` | None found | None found |
| Title | Default and all 24 locales | Same |

The debug hash differs from the developer's, as expected since U-076.

**Lint:** the XML report holds one entry, the baseline hint. There is no error and no `MissingTranslation`, `ExtraTranslation` or `UnusedResources` finding. The baseline has 51 entries, none of which names this string. `app/lint-baseline.xml` and `app/lint.xml` equal HEAD.

## Device Check (AC-10)

I ran no device step.

| Pass condition | Record | Judged |
|----------------|--------|--------|
| `RESULT mode=ui mismatches=0` and `ui-exit=0` | `evidence/AC10-emulator.txt:26-27` | Met |
| Text shown equals the new string | `:23-25` | Equal by my script, after joining the evidence file's wrapped lines |
| Unchanged title | `:22` | Met |
| End of the text visible | `:28-29`: five lines, last words on screen, font scale 1.0 | Met |
| Right device and build | `:7-12`: `Pixel_9_Pro`, SDK 36, debug hash equal to `evidence/I2-apk.txt` | Met |

**Rests on the orchestrator's record alone:** that the dump came from this device and build, the tool's output, the visibility of the last words, and that no setting changed. The dump and the screenshot were deleted. The check is tied to the text to be committed by the APK hash in the developer's evidence and by the resource value I read in my own build of the same blobs.

## Old Claim Elsewhere

**None** outside `sdlc/`. I searched the README, `CHANGES`, `DEVELOPMENT.md`, `BUGS.md`, `metadata/`, the default strings and code comments for the old key phrases.

In the 24 locale files I read the title, the after-call text, the regular-schedule text, the auto-backup text and the Wi-Fi text. None states a time. Two are close, and neither is a finding:
- `values-tr`: the title of "Incoming schedule" reads "Mesaj geldiğinde" ("when a message arrives"). It is a title, and AC-4 keeps it.
- `strings.xml:144` and its translations say "after incoming/outgoing call". They promise no time.

## Integration Path Verification

| Component | Entry Point | Call Path | Verified |
|-----------|-------------|-----------|----------|
| `ui_auto_backup_incoming_schedule_desc` | Main screen, "Auto backup settings" | `app/src/main/res/xml/preferences.xml:181-185` opens `AutoBackupSettings`; `:195-201` shows the string as the summary (`:198`); value at `strings.xml:170` | Yes: resource table of both APKs, and the device record |
| README answer | Table of contents | `README.md:180` links to `README.md:305` | Yes |

No component was created and no code path changed.

## Behavioral Contract Verification

The story references no contract. I checked the one that covers the described behaviour, CNTR-MODERNIZATION-004.

| Contract | Clause | Implementation | Match |
|----------|--------|----------------|-------|
| CNTR-MODERNIZATION-004 | INV-1: one waiting incoming backup, replaced by a new one | `S:162`; unchanged; described by `README.md:315-316` | Yes |
| CNTR-MODERNIZATION-004 | INV-2: Wi-Fi or any network for scheduled backups | `S:553-563`; unchanged; described by `README.md:318-319` | Yes |
| CNTR-MODERNIZATION-004 | INV-4: trigger, then a delayed backup | `S:217-232`, `T:68`; unchanged; described by both texts | Yes |

## Requirement Scope Coverage

The story's `requirements` and `design_docs` lists are empty. Its source is BUG-025.

| Source | Scope Item | Covered | Evidence |
|--------|------------|---------|----------|
| BUG-025 AC-4, Option S | State the limit; add no code path | Yes | `strings.xml:170`, `README.md:313-319` |
| BUG-025 AC-5 | Correct the help text, translations and README; claim no delay the measurements do not show | Yes | AC-1, AC-2, AC-4, AC-5 above. AC-5's example that the regular backup is the safety net is left out on purpose (story AC-5 (g)) |
| BUG-025 AC-11 | Gate passes; count explained; no floor lowered | Yes | Run 2; 909 tests at both ends; `app/build.gradle` unchanged |
| BUG-025 AC-1, AC-12, parts of AC-6, AC-8, AC-9 | A changed trigger | Withdrawn by the owner's decision (ruling 54) | Dated note in the bug record |
| REQ-MODERNIZATION-015 AC-13 (count rule) | Same count, at most 2 skipped | Yes | 909 and 909; 2 skipped |

## Regression Results

- **Code and settings:** no production, test or build file changed, so keys, choices, defaults and scheduling are as at HEAD.
- **Other strings:** all 25 files are otherwise byte-identical.
- **Tests:** 909 run, 0 failures, 2 skipped, as at the start.

## Open Items and Hand-overs

| # | Item | To |
|---|------|----|
| H-1 | Security review F-1: `strings.xml:173` and its 24 translations say "Only backup when connected to Wifi", but the Backup button (`S:441`) and another app's broadcast (`S:400`) have no network condition | A later text pass; the broadcast part is BUG-032, question Q-1 |
| H-2 | Security review F-2: with 30 minutes or 1 hour, messages that keep coming can postpone the incoming backup without a stated limit. Disclosed in the README; the regular backup still runs unless it is "Never" | The owner, for information |
| H-3 | Wording proposals Q-1 and Q-2 | The owner |
| H-4 | When backups wait for one another, "tap Backup to back up now" (`strings.xml:170`) and "to back up at once" (`README.md:318`) become untrue while another backup runs | U-086 |
| H-5 | After a move to a new phone, or with a failed trigger entry, no trigger is registered. Then "notices new messages at most about once every 15 minutes" does not hold, and opening the app does not help | BUG-043 |
| H-6 | If an incoming SMS may start a backup only after a login is set or a first backup has run, the first sentence of each text needs that condition | The owner's open item PO-E (BUG-023) |
| H-7 | The 15 minutes and the restart rest on WorkManager's behaviour; read it again at the new version | U-073 |
| H-8 | **Not listed before:** Android 17 can hide a message with a one-time code for three hours. It is then noticed hours later, not within 15 minutes. The README says so in two other answers (`README.md:87-90`, `:280-284`), not in this one | The targetSdk 37 story |
| H-9 | If the one-time re-armed trigger kept in BUG-025 is ever built, the 15-minute sentences and the restart sentence must change | BUG-025's Suggested Approach, on file |
| H-10 | Limits from plan section 11: opening the app does not end the 15-minute wait; how long Android holds work is not known; a screen reader may read the English text with another language's voice | Close-out record |
| H-11 | `values-gr` is not the code for Greek, so 23 languages and not 24 lose a translation | BUG-034 |
| H-12 | The brief's "5 seconds" should read 10 if it is quoted | Orchestrator |
| H-13 | Not listed before, older than this story: `README.md:280` has a slip of grammar, "a message that Android shows it late" (should be "that Android shows late") | A later text pass, with H-1 |

**At the close:** repeat the plan's "After the commit" commands; close BUG-025 (ruling 54). My scan of the evidence folder and the log, `AC10-emulator.txt` included, found no mail address or profile path (security review F-3).

## Not Verified

- Anything on a device: the text on screen, Android's hold, its release by opening the app, and the trigger's timing.
- The restart of the wait in real time with 30 minutes or 1 hour.
- The English fallback on a phone set to another language. The APKs show that the default is the only value left.
- The end of the text at larger font sizes or on other screens.
- The gate and lint at the start commit; I read the developer's evidence.
- The committed state; nothing was committed when I finished.

## Phase Completion Report
---
story_id: "U-078"
phase: "validation"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-078/qa-results.md"
story_status: "in-progress"
current_build_phase: "validation"
ac_passed: 10
ac_total: 10
tests_run: 909
tests_passed: 907
errors: []
notes: "All ten criteria met on the uncommitted tree; 2 tests skipped as at the start. AC-10 and the claims about Android holding work rest on the orchestrator's device records; two optional README wording proposals go to the owner."
---
