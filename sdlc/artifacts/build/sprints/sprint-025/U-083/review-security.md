---
artifact_type: review-security
story_id: "U-083"
verdict: "PASS"
agent: "Security Reviewer"
timestamp: "2026-12-23T23:52:16Z"
blockers: 0
warnings: 5
---

# Security Review: U-083

## Review Summary

**For the owner:** After you switch auto backup off, no scheduled backup sends anything any more, except one that is already running at that moment: it finishes, and the app has no button to stop it. If "3rd party integration" is on, other apps on the phone can still start backups; switch that off too if you want them to stop.

No Critical or High finding. Two Low findings come with the story: S-1 follows from the owner's own decision (PO-D), and S-5 is a wrong reason in the log. Three Low findings are older. **None should stop the story.** The change closes security finding SR-2 of U-076 for "auto backup off", and it ends the temporary worsening that U-081's review noted.

BUG-033 is **not** fixed by this story. That record is about disconnecting the account, and its registrations still stay (S-4).

Short names: `APP` = `App.java`, `WMS` = `scheduler/WorkManagerScheduler.kt`, `BW` = `service/BackupWorker.kt`, `MA` = `activity/MainActivity.java`, `MS` = `activity/fragments/MainSettings.java`, `BBR` = `receiver/BackupBroadcastReceiver.java`, all under `app/src/main/java/com/zegoggles/smssync/`.

## Verdict: PASS WITH FINDINGS

## Findings

### Blockers

None.

### Warnings

| Id | Severity | File:line | Finding | Why it matters | Origin | Fix or owner |
|----|----------|-----------|---------|----------------|--------|--------------|
| S-1 | Low | `WMS:538-540`; `BW:133`, `:338-381`; `activity/MainViewModel.kt:143-147` | A regular or incoming backup that is running at the switch goes on, and nothing in the app can stop it. By default there is no limit on the number of messages (`preferences/Defaults.java:23`) | The owner may switch off exactly to stop an upload. Before, the switch stopped a running regular backup | **Introduced** for regular backups, on purpose (PO-D, Rule 4b); already so for incoming ones | Accepted. Tell the owner; add a line to BUG-032 item 4 (automatic backups are not visible) |
| S-2 | Low | `BBR:51-54`; `WMS:394-411`; `BW:133` | With "3rd party integration" on, any app on the phone can start a backup while auto backup is off. A waiting retry of such a backup also survives switching "3rd party integration" off, because the worker does not read that setting | "Off" does not cover this route. It has its own setting, which is off by default | Pre-existing, unchanged; intended (ruling 119) | BUG-032 item 1: add the leftover retry |
| S-3 | Low | `WMS:335-355` | With the regular schedule "Never", a regular backup can stay registered after a failed in-place update | Messages are uploaded on a schedule the owner has set to "Never" | Pre-existing (U-076); accepted by ruling 171 | BUG-043 Item 3, AC-16 |
| S-4 | Low | `MS:80-85`; `BW:439`; `preferences/DataTypePreferences.java:111-128` | Disconnecting the account stores "off" without the settings event, so the entries stay registered. A backup running at that moment also goes on, and can write the "last backup" position again after the disconnect has cleared it | Uploads can continue to the account just disconnected. The first backup to a new account could then skip older messages | Pre-existing, unchanged | BUG-033: add the running backup and the rewritten position to its AC-2 |
| S-5 | Low | `implementation-log.md:224` | The reason given for the unverified claim is not right. It says the test helper always runs tasks at once. work-testing 2.9.1 also has the mode `PRESERVE_EXECUTORS`, so a narrower test looks possible | A reader would think the order cannot be tested | **Introduced** (documentation) | Orchestrator: correct the sentence; U-073 can try the test when it carries these tests over |

Classification (required for Medium and Low):

- S-1 — Classification: defer-justified — it is the product owner's decision and the contract's rule, not a defect of the code.
- S-2 — Classification: defer-justified — older than the story, protected by its AC-6 and AC-10, and it needs the owner's decision in BUG-032.
- S-3 — Classification: defer-justified — the fix lies in a registration path that AC-14 forbids this story to change.
- S-4 — Classification: defer-justified — older than the story, in a file outside its scope, and recorded as BUG-033.
- S-5 — Classification: defer-justified — whether the narrower test works can only be settled by running it.

**S-1, detail.** The run uploads the messages it selected at its start. If the login token expires midway it selects once more (`BW:463-479`).
- *It cannot be cancelled from the screen; confirmed.* The cancel button reaches only the work the screen itself started (`MainViewModel.kt:147`).
- *Ticking auto backup on again is not a way to stop it.* That stops a regular run but registers a new one without delay, and it leaves an incoming run alone.
- *What does stop it:* taking the network away, or Android's "Force stop". Android also normally ends background work after about ten minutes (both recalled, not checked). Every later start ends at once.
- The data goes only to the owner's own mail account.

**S-5, detail.** I do not treat this as a missing proof. The privacy promise does not rest on that order: whichever comes first, the rule at the start ends the run, and tests R1 to R4, R13 and R14 show that. The order only decides whether a run that would end at once is stopped instead.

### Informational

| Id | File:line | Finding | Origin | Owner |
|----|-----------|---------|--------|-------|
| S-6 | `WMS:522`, `:539-541` | The results of the cancels are not read. WorkManager 2.9.1 records a failed cancel only in that result and writes no line. "cancelled N waiting" therefore means "asked to cancel". A backup that stays is ended by the start rule; a content trigger that stays enqueues nothing | Introduced | None needed. The device check must judge by the database, as planned |
| S-7 | `WMS:346-347`; `plan.md:2852` | The older fallback warning prints the library's exception text (U-076's SR-6). The device check's `KEEP` filter lets every `WorkManagerScheduler` line through, this one included | Pre-existing | BUG-043 Item 3; see the device advice below |
| S-8 | `sdlc/.skill-context.json` | An untracked framework file, not part of the story. It holds no machine path | Not the story's | Leave it out of the commit |

## What Can Still Upload After Auto Backup Is Switched Off

| Work | Before | After |
|------|--------|-------|
| Incoming backup, waiting | **Uploaded**, up to an hour later or on the next network | Cancelled. If the cancel fails or comes late, the start ends at once |
| Regular backup, waiting | Cancelled | Cancelled, with the same safety net |
| Regular backup, running | Stopped | **Finishes** (S-1); its next period or retry ends at once |
| Incoming backup, running | Finished; a retry uploaded too | **Finishes** (S-1); a retry ends at once |
| Read as waiting, started before its cancel arrives | Not applicable | Ends at once, or is stopped; uploads nothing |
| Enqueued just after the switch by a call that had read "on" (U-076's SR-2) | **Uploaded** | Ends at once; a regular entry stays registered without uploading |
| Any automatic entry after a disconnect | Started and tried to back up | Ends at once; the entry stays (S-4) |
| Started by another app's broadcast | **Uploads** if "3rd party integration" is on | The same (S-2) |
| Started through the main screen's extra | **Uploads** as a manual backup; the screen comes to the front | The same (BUG-035 item 1) |
| Manual backup | Uploads, asked for by the user | The same |

*Exception:* if auto backup is switched on again before a late entry starts, that entry runs as a normal backup.

## Answers to the Seven Questions

**1. Does "off" mean off?** Yes for everything the app schedules itself, apart from S-1.
- *Every automatic start passes the rule.* `BackupWorker` is the only class that backs up. Its rule (`BW:133-136`) stands before the transport is created (`BW:150`) and before any message is read. Before it come only the type check and the foreground request, which automatic types skip.
- *The type cannot be lost.* A run without a type tag counts as a broadcast and would pass the rule. I counted request builders and tags in every committed version of the scheduler and the trigger worker: each builder sets a tag.
- *Other apps:* the broadcast has type `BROADCAST_INTENT` and the main screen's extra type `MANUAL`; the rule covers neither. That is what the contract and the story intend, and this story did not change it.
- *Ruling 171 ("Never"):* the weight is Low. It needs a failed update and a changed setting in the same instant. From then on, every enabled message type newer than the last backup goes to the owner's own account at the old interval, with no time limit, until a restart, an app update or a changed automatic-backup setting. BUG-043 Item 3 describes this rightly. I would add one sentence: if the incoming schedule is "Never" too, messages are uploaded although both schedules say "Never".

**2. The new operation.**
- *Blocking:* none. It only posts tasks. `get()` runs in the listener on a completed future (`WMS:531`, `:537`), and the cancels are not waited for.
- *Crash:* none found. A failed read is caught, and WorkManager's future catches a `RuntimeException` from a listener.
- *Reach:* it touches `CONTENT_TRIGGER` by name, and `REGULAR` and `INCOMING` entries in state `ENQUEUED` or `BLOCKED` by id. Restore, manual, skip and broadcast work are not read or cancelled. The trigger worker is cancelled in every state, as before.
- *Other apps:* I found no way for another app to send the settings event. It comes from the settings screens and from `PackageReplacedReceiver`, which is not exported.
- *Failed query:* not silent, one warning per name. Waiting backups then stay, and the start rule ends them.

**3. Data integrity.** The rule returns `Result.success()` before any write, so the watermark, the look-back record and the first-backup marker stay as they were. It does not touch the restore position. A cancelled waiting backup has read nothing, so the next backup takes its messages. The path of a running backup is unchanged.

**4. Logs and results.** The new lines hold the backup type, the unique name, two counts and an exception's class name. There is no account, server, number, message, token or exception text, and the result carries no data. A test checks that the exception's text is left out.

**5. The gates at start.** The setting is read through the app's default preferences, the same store the settings screen writes, in the same process, so there is no stale copy. The "encryption failed" flag is still not read at the start (BUG-032 item 3). The story improves this slightly: with auto backup off such a run now ends, and the switch-off cancels waiting work even while the flag is set.

**6. Tests and evidence.** The tests use a fake message store, a recording transport, made-up numbers and no account. A search of all 46 evidence files, the log and the four new test files found no user name, host name, machine path or mail address; I also read parts of more than ten evidence files, six of them injection results. `u083_tool.py` writes only to a fixed list of files in the source tree. Its plan and results paths come from the command line unchecked, but it only reads them. It writes the texts the plan contains, so the plan must be trusted, and it checks blobs before and after an injection.

**7. Known records.**

| Record | Effect | What is left |
|--------|--------|--------------|
| BUG-033 | Better | Still open: the entries stay after a disconnect. Its "not verified" sentence can now say that such a run ends at once. Add S-4 |
| BUG-032 | Item 3 slightly better; item 1 unchanged | Items 1 and 3; add S-1 to item 4 and S-2 to item 1 |
| BUG-035 | Unchanged | Item 1 (the main screen's extra) |
| BUG-043 | Item 3 closed for "off" | "Never" (S-3) |
| BUG-040, BUG-041, BUG-044 | Unchanged | The story touches neither restore, certificate pins nor sign-in |
| U-081's S-1 (no limit on starts) | Better for automatic backups while off | Unchanged while auto backup is on |

No new bug record is needed.

### Security Checklist

- [x] Input validation: no new input from outside the app
- [x] Path traversal prevention: no file path in the change; the tool writes to fixed paths only
- [x] Authentication/authorization: unchanged; S-2 is older
- [x] Data exposure: less than before, except S-1
- [x] Error handling (no information leakage): class names only in the new lines
- [x] No hardcoded credentials or secrets
- [x] Dependencies: none changed

### Runtime Claims Verified

- [x] The inventory was read: four claims, three with probes and one with a stated reason
- [x] "A running backup is left alone": adequate. The test holds a real worker in WorkManager's own processor, and it failed on the old code
- [x] "A restart does not stop a running regular backup": adequate for the registration. No process ends in it, and the log says so. This answers SR-5 of U-076
- [x] "The caller never waits": adequate. Injections M-A27 to M-A30 make the tests fail
- [x] The start rule has its own tests (R1 to R4, R13, R14). They failed before the change and fail under M-A8
- [x] No probe wrote into the sibling plugin repository, going by the stated designs and commands
- [x] UNVERIFIED (escape hatch): the order of the reading, the cancels and a starting run on a phone. Its reason is incomplete (S-5); not blocking, because no privacy promise depends on it

## Advice for the Device Check

**The extract may contain:** the fixed scheduler, trigger and "skipped, auto backup is off" lines, backup types, counts, delays, times, and WorkManager's result lines with work ids and class names.

**It must not contain:** a mail address, server or folder name, phone number, message text, token, exception text or stack trace, or raw `dumpsys`, database or screen dumps.

- Read the extract before copying it. Remove everything after the class name in any line with "UPDATE failed on REGULAR" (S-7). The plan's check for `Exception`, `@` and long numbers would not find a plain server name.
- Judge "cancelled" by the database, not by the log line (S-6).
- Send no `BACKUP` broadcast during the check: "3rd party integration" is on there, so a backup would start although auto backup is off.

## What I Checked and How

- The working-tree diff against `162bdb11` and the four production files. Their blobs equalled the given ones at the start and again near the end, so I did not need the orchestrator's copy.
- By `git diff` and `git status`: exactly the four production files, one changed test and four new tests differ under `app/`. No manifest, permission, resource, build file, lint file, dependency or `gradle/verification-metadata.xml` changed.
- The story, the implementation log and the tool in full. Of the plan, the amendments and sections 1, 2, 8.2 to 8.5 and 9a. The contract's rules, BUG-032, BUG-033, BUG-035 and BUG-043, and the named findings of the two earlier reviews. BUG-040, BUG-041 and BUG-044 only by a search for auto backup.
- The receivers, the trigger worker, the settings screens, the main screen's intent path, the view model and the manifest.
- WorkManager 2.9.1 bytecode from the Gradle cache: the cancel and query calls, `CancelWorkRunnable`, the future's listener handling, and the modes of the test helper.

## What I Did Not Check

- Nothing was run: no build, test, device or network. The test results are the developer's.
- The order of tasks on a real phone, and how long Android lets a left backup run.
- S-4 is read from the code, not observed. That a tapped setting is stored before the event is handled rests on the story's reading of the preference library.
- Whether a test with `PRESERVE_EXECUTORS` would work (S-5); I only saw that the mode exists.
- The final commit: this review covers the uncommitted working tree with the blobs named in the task.

## Phase Completion Report
---
story_id: "U-083"
phase: "review/security-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-083/review-security.md"
story_status: "in-progress"
current_build_phase: "review"
blockers: 0
warnings: 5
errors: []
notes: "No Critical or High finding. Five Low: S-1 (a running backup finishes and cannot be stopped in the app; the owner's decision) and S-5 (a wrong reason in the log) are introduced; S-2 to S-4 are older and belong to BUG-032, BUG-043 and BUG-033. BUG-033 stays open."
---
