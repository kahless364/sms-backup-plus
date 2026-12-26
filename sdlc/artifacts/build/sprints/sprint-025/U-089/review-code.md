---
artifact_type: review-code
story_id: "U-089"
verdict: "PASS"
agent: "Code Reviewer"
timestamp: "2026-12-26T20:27:26Z"
blockers: 0
warnings: 3
---

# Code Review: U-089

## Verdict: PASS

No blocker. The rule, the store, the place in `doWork` and the notification do what CNTR-MODERNIZATION-004 v9 says, apart from its two ruled wordings (limit (3), ruling 235; "alert once", ruling 234). I found no path on which the change alters, delays for long, or loses an attempt's result; none that posts before 24 hours, posts at a retry, or posts twice beyond the contract's two exceptions; and none on which a complete backup leaves a stretch behind.

**One classing the orchestrator should look at: W-1.** Several comments and one log text are untrue or say too much. By the letter of this review's brief an untrue comment is a blocker. Ruling 235 (4) decided before the build that these texts stay, and none of them hides a behaviour, so I class them as one warning. If that ruling is not meant to reach the commit, W-1 is a blocker and the cure is an edit of comments and one log text.

**Basis.** Working tree on `b0105ea6`, uncommitted. I read the five changed or new production files (`BackupFailureNotice.kt` and `BackupWorker.kt` in full, `DataTypePreferences.java` in full, `App.java` from its class head, the strings), the four new test files in full, the code and fixtures they rest on, the story, the build's log, and the contract's bullet. **I ran no build, no test and no probe.** Computed myself:

- The tool's `state final`: nine lines `ok`, so the tree is that of the end gate.
- The `@Test` count: 1164 at HEAD, 1220 in the tree (2 + 36 + 18).
- A script over the evidence files: each of the 56 new tests failed in at least one injection.
- The 41 `RESULT` lines: all `matches`, each with `RESTORED` and `restore-exit=0`.
- The coverage report that the end gate left in the build folder (package `service`: 1688 covered, 157 missed).
- Class files of androidx.core 1.9.0 and work-runtime 2.9.1, disassembled for the checks named below.

Short names: "notice" is `app/src/main/java/com/zegoggles/smssync/service/BackupFailureNotice.kt`; "worker" is `BackupWorker.kt` beside it; "store" is `app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java`; "app" is `app/src/main/java/com/zegoggles/smssync/App.java`; "bench", "count tests" and "notification tests" are `BackupFailureTestBench.kt`, `BackupFailureCountTest.kt` and `BackupFailureNotificationTest.kt` under `app/src/test/java/com/zegoggles/smssync/service/`; "log" is the story's `implementation-log.md`. The tests' ids (C1, N1, A1) are the log's.

| Aspect | Status |
|--------|--------|
| Contract compliance | Conforms. I found no sentence that the code breaks beyond the two ruled ones |
| Test coverage | 56 new tests, 45 red first and 11 guards, each seen failing under an injection. One contract clause and five of the privacy pieces were never seen failing (W-2) |
| Code quality | Good. One class holds the rule and the notification, one place calls it, the store only stores |

## Findings

### Blockers

None.

### Warnings

- **W-1. Texts that are untrue or say more than the code does.** The plan lists them in its hand-over 10; I read each one against the code and agree. In production code:
  - Notice `:121`, a log text: "the day after which the owner is told begins now". It is also written when a stored time lay in the future while the note is stored (`:115-122`). Then nobody is told, because `:123` returns on the note.
  - Store `:422-423`: a process that ends before the write "keeps both in the file". Both only if the note was stored. Notice `:74` says it correctly.
  - Notice `:152-153`: a public version "that has the title and the icon alone". By the plan's reading of the builder's constructor it also carries the time it was made. The contract has the same words.

  In test code:
  - Count tests `:30`: "Only one test gives up at exactly 24 hours; the others take 25." C3 takes 26 (`:71`), and C7's second stretch takes 26 (`:112-113`).
  - Bench `:38-39` ("no test can hang") and `:228-229` ("ends within six times TURN_LIMIT_MS or fails the test by name"). The limit ends an attempt only where it suspends. The depth check ran an attempt that blocked for 75 s past the limit of 60 s. No test of this story blocks.
  - Count tests `:269`: a run cancelled in its last upload "meets no further check and returns its success". That holds only if the progress update behind the upload is stored by then (the plan's reading of the library; I did not repeat it).
  - Notification tests `:200`: the manager refuses "as the platform does". The platform can also drop a post without an exception (general knowledge).
  - Bench `:155` and notification tests `:158`: "whether a tap removes" it. What is read is the auto-cancel flag.

  **Evidence:** read, but for the parts marked otherwise. **What to do:** either one pass over comments and the log text before QA's gate run, which would then cover it, or a line in the story's closing note that they stay by ruling 235 (4). — Classification: defer-justified — ruled before the build; each rewording is a comparison of meaning and parts the files from the blobs the 46 runs name.

- **W-2. Two things that no failing test shows, and that the log does not list as unproven.**
  - **(a) A complete backup removes a notification that has no stretch.** The contract says "whether a stretch was stored or not", the story's AC-3 (d) relies on it after a Reset, and notice `:98-99` gives it as the reason for the unconditional `cancel` at `:106`. In all 56 tests a complete backup that removes a notification also has a stretch: C36 stops after the Reset. If `:106` moved inside the `if` at `:102`, no test of this story would fail (reasoned from the tests' text). The code is right, and the depth check's state probe had Reset and complete backups among its events and found no notification left (`expert-depth-check.md`, section 2, outside the build).
  - **(b) Five of the six pieces in N9** (notification tests `:139`): the phone number, the message text, the server's words, the account and the refusal's reason. M-38 puts only the folder into the text. For the other five the assertion has only ever passed. N1 to N4 compare title and text whole, so the text itself is held; the other extras rest on N9 alone.

  **What to do:** name both in the closing note and the QA record. At the next edit of the tests, let C36 go on with a complete backup and expect "shown=none". — Classification: defer-justified — a missing test's worth is shown only by running it; the code itself is correct by reading.

- **W-3. The log's reason for not probing "two attempts that end at the same moment post once" is one of process, not of feasibility.** Log, "Runtime Claims", fourth entry: the plan has no test with two threads and the developer may add none, "so no narrower probe exists in it". A probe was feasible: the plan's depth check ran one on the same classes (its thread probe: 1,750 rounds, one noted post in each). By the framework's checklist an escape hatch must name missing infrastructure. I do not class it as a blocker, because the entry is specific, says UNVERIFIED and names that run, and the run was made on the code of the same tool blob. What that probe does not have is a run without the lock, so nobody has seen it fail. **What to do:** in the QA record cite the depth check's run as the evidence and keep the claim marked as not verified by the build. — Classification: defer-justified — concerns a runtime claim; nothing in a source file.

### Observations (the brief's "Notes")

- **O-1. The coverage difference is `LateVisibleSmsFixtures.kt`, line 382.** See section 6. — Classification: defer-justified — information; nothing to change.

- **O-2. The main thread can wait for the notice's lock, and the switch-off has no `try`.** Notice `:77-81` runs on the main thread (app `:388`) and takes the lock that a worker holds during its commits and its post (`:65`). The depth check measured 35 ms at the median and 325 ms at most in a run that did nothing else. A `RuntimeException` of the `cancel` at `:80` would leave the settings handler; I know of none but a dead system server. Both were known to the plan (R9). — Classification: defer-justified — a matter of timing at run time.

- **O-3. Four older comments still place in `doWork` what now stands in `resultOf`.** `WorkerCancellation.kt:38-39` ("the two doWork sites"; one is now worker `:194`), `BackupTurn.kt:25`, `BackupWorkerRetryCapTest.kt:27`, and the new count tests `:239`. `resultOf` is private and called by `doWork` alone, so they are true of the run and loose about the function. IC-3 forbids an edit of `BackupTurn.kt` in this story. — Classification: defer-justified — no named symbol is gone; a wording for the next edit.

- **O-4. Two small redundancies.** (a) `!attempt.failedOtherwise` at notice `:88` can never decide: `goneThrough` is filled only in `endPass`, which clears that flag in the same call, and `beginPass` empties it (worker `:896-910`). It states the rule and does no harm. (b) `setFailingSince` and `setFailureNotified` return whether the commit succeeded, and nobody reads it; a failed write leaves no line in the log. The older setters do the same. — Classification: defer-justified — neither matches an allowed type.

- **O-5. C10's last statement asserts nothing about the notification.** Count tests `:148` runs the complete backup of AC-1 (h) after the last assertion; only the fixture's own check of the end follows. The case is covered in substance by the assertion before it. — Classification: defer-justified — a change of a test.

- **O-6. "A time in the future" can also be two attempts that end together.** The clock is read at worker `:145`, before the lock. If the later reader gets the lock first, the other one finds a stored time a few milliseconds ahead and stores its own. Nothing follows but a second information line. — Classification: defer-justified — a race without effect, reasoned.

- **O-7. The text may read poorly in an English locale.** Kinds are joined by ", " (notice `:192`), and the medium date with a time has commas of its own (general knowledge of the format): "SMS Jan 15, 2027, 8:00 AM, MMS Jan 16, 2027, …". The form is the story's (AC-4 (a), WA-1), so this is for the owner's answer to WA-1. — Classification: defer-justified — the wording is an open question of the product owner.

- **O-8. `sdlc/.skill-context.json` is untracked in the tree** and is no part of this story. Leave it out of the commit. — Classification: defer-justified — a matter for the commit.

## What I Checked, by the Brief's Seven Points

### 1. The place in `doWork`

- **Every returned result passes it.** `doWork` has one source of a result (worker `:137`); every `return` of the old body is one of `resultOf` (`:167`, `:176-197`). A thrown cancellation leaves both functions; there is no `finally` and no catch (C22, seen failing under M-34).
- **A result returned in a cancelled run** is not handed on (`:144`; C23 and C24, seen failing under M-14). The job is asked once; the plan names the window after it.
- **The result cannot change.** It is held in a value and returned at `:147`. A `RuntimeException` ends at notice `:66`. `now()` and the constructor stand outside that catch, and neither does anything that can throw in production. An `Error` leaves, as the contract says. The place does not suspend, so no cancellation arises in it.
- **Blocking:** at most two commits and three questions or posts to the notification manager, under a lock taken after the turn was given back. Lock order is always the notice's, then the store's (notice `:137`, store `:404`); `clearLastSyncData` takes the store's alone. I see no deadlock.
- **`BackupTurn` and `closingTransport`** are not touched: neither file is in the diff, and their call sites are unchanged.
- **`result == Result.retry()`** compares classes (read: `Result.Retry.equals` in work-runtime 2.9.1).

### 2. The rule

| Question | Code | Judged |
|---|---|---|
| What starts a stretch | Notice `:92`, `:114-122`: `didBackup`, `INCOMING` or `REGULAR`, not `successful`, auto backup on now | As the contract, (2) |
| What ends it | `:90`, `:101-107`, any type; store `:415-419` removes both keys in one commit | As (1); see W-2 (a) |
| When it posts | `:123`: gives up, at least 24 hours, no note | As (3); exactly 24 hours posts (C2) |
| Post, then note | `:130`, `:137`; a throw at the post skips the note | One post too many at worst, none lost |
| Clock in the future | `:115`: becomes now, the note stays, and `now - since` is 0, so nothing is posted | As "The clock" |
| Each kind's time | `:88`; `goneThrough` is empty after another failure, a Skip or an early end | As the contract |
| `commit()` and `apply()` | `commit()` on the worker's thread; `apply()` only at the switch-off on the main thread | Fits; limit (11) names what follows |
| Two attempts at once | `:65`: read, write, post and note under one lock of the process | One post (reasoned; W-3) |
| Reset against an ending attempt | Store `:403-408` writes the note only while the time is stored, under the lock `clearLastSyncData` holds | No note without a stretch; the post can still happen: limit (4) |
| The settings event against an ending attempt | Same lock; the setting is read inside it (`:92`) | Either order leaves nothing stored |

`successful`, `didBackup` and `goneThrough` are used as story U-088 defines them (worker `:864-911`). `attempt.begin` stands before the transport is made and the kinds are read (`:229-239`), so "no kind switched on" is a failure too (N4).

### 3. The notification code

- **"May not post"** (notice `:146-148`), read in the class file of androidx.core 1.9.0: from API 24 on the first question is the platform's own; `getNotificationChannelCompat` answers null below API 26 and for an unknown channel, and null counts as not blocked. The resolved version is 1.9.0 (the build's own outputs).
- **`SecurityException`** has its own catch around the post, with one warning and no note. Lint found nothing (`evidence/lint.txt`).
- **Id 3** is used by nothing else in `app/src/main` (searched). The channel is created at each start of the process (app `:246-248`).
- **`PendingIntent`:** explicit, immutable, no action, no extras; the same call as the backup's progress notification (worker `:727-731`).
- **Date format:** a new `DateFormat` for each text, so thread safety does not arise; default locale, as the idle row does.
- **Resources:** four English strings; the kinds' names are the existing ones.

### 4. Comments and javadoc

I held each new or changed comment against the code. What I found is W-1 and O-3. **The loop's comment that story U-088 handed over (its ruling 228 (1)) is right now:** worker `:385-388` says that the watermark is not written after a throw and leaves "whether the exception then leaves the loop" to the paragraph below, which says it.

### 5. The tests

- **Do they assert what their names say?** Yes, with O-5. N12's name does not mention "alert once", its comment does.
- **Could one pass for a wrong reason?** Looked for in each. The title carries the attempt's time (`@T+25h`), so a second post is told from the first. C11 counts applies as well as commits. `ended` stops a test whose fixture ends another way. N16 and N17 count different warnings, so one catch cannot stand for the other.
- **Flaking or hanging:** no sleep, socket or second thread in the new files. The 60 s limit was far away in the end gate (the notification tests took 10.4 s together).
- **The mock** answers yes to the first question and null for the channel, so the check says yes and the post throws, which is what both tests need.
- **Only ever passed:** none of the 56 tests as a whole; the parts in W-2 (b), and those the log lists under "Proven only as a whole".
- **Helper names:** `FailureTestBench`, `FailureTestAttempt` and `PostingFailsTestContext` hold "Test"; none is in the coverage report.
- **Existing tests:** none is changed (`git status`, and no test file in the diff).

### 6. Coverage: 157 instead of 158

**The file is settled by evidence, the line by reading.** Story U-088's `review-code.md`, section 6, lists missed lines from the report of the same code that this story starts from: `LateVisibleSmsFixtures.kt` 19, `RestoreWorker.kt` 42, `BackupType.java` 4, `SmsBinaryColumnFixtures.kt` 9. The report of this story's end gate has 18, 42, 4 and 9. So the one line is in `app/src/test/java/com/zegoggles/smssync/service/LateVisibleSmsFixtures.kt`, a test fixture that the gate counts because its name lacks "Test".

It is line 382, `putBoolean` of the editor that counts commits. The two older users of that class never store a boolean (read: `LateVisibleSmsBackupTest`, `SmsBackupWindowTest`). C11 is the first to run a refused attempt through it, and the refusal's mark is a `putBoolean` (store `:343`). The line is not among the file's missed lines at the end. No production line is meant.

### 7. Anything else

- **Java and Kotlin:** the store's getters return primitives; the sets handed over are never null; `enabled()` returns an empty set and not null.
- **Naming and duplication:** the two clearing functions differ only in `commit()` and `apply()`, which their comments explain.
- **Scope:** four changed and one new production file, all in "Affected Code". No permission, dependency, work name or setting is added. `RestoreWorker.kt`, `WorkerRetry.kt`, `BackupTurn.kt`, `BackupItemsFetcher.java`, `MainViewModel.kt`, `StatusPreference.java`, `mail/transport/` and `scheduler/` are unchanged (IC-3).

## Review Checklists

### Patterns Verified
- [x] Follows existing code patterns (one commit for each write; the store's lock; the progress notification's intent)
- [x] Error handling is appropriate
- [x] Tests cover new functionality, but for W-2
- [x] No hardcoded values that should be configurable (the 24 hours are a constant by IC-4)
- [x] No unnecessary complexity

### Integration Verified
- [x] Reachable from production: `doWork` (worker `:145`) → `attemptEnded` → `count` → `completed` or `failed`; the settings event (app `:290`) → `rescheduleJobs` (`:388`) → `autoBackupSwitchedOff`; Reset and account removal (`MainSettings.java:82`, `:94`) → `clearLastSyncData` (store `:472-489`)
- [x] Registries and dispatch maps: none involved
- [x] No existing signature changed; the worker's constructor has its seven arguments
- [x] No dead code introduced
- [x] Integration path documented in the log

### Regression Check
- [x] Capabilities Inventory present (modified code, not a replacement)
- [x] RETAINED items verified: the old body of `doWork` (worker `:151-198`); the constructor and `attempt` (`:108-126`); `clearLastSyncData` with watermarks, marks and SMS record (store `:472-489`); both branches of `rescheduleJobs` (app `:372-390`)
- [x] Nothing removed

### Contract Verification
- [x] CNTR-MODERNIZATION-004 v9, the bullet and Rule 4b: held sentence by sentence against the code
- [x] CNTR-MODERNIZATION-005, the bracket in Error Handling: agrees (notice `:89-92`)
- [x] The five stored keys have the contract's names (store `:373-379`)

### Runtime Claims Verified
- [x] Inventory read: five claims
- [x] Three have embedded probes with output and design (C11; C1, C2 and C12; C22 to C24). I opened the parts of `evidence/M-9.txt`, `M-14.txt` and `M-34.txt` that they cite; they show what is claimed. Each states what it does not reproduce
- [x] Two are resolved by escape hatch: W-3 for the first; the second (a process that ends) names what is missing and is adequate
- [x] Completeness: AC-1 (b), (i), (j), AC-2 (b) and P-1, P-2 have entries. AC-6 "no exception leaves the worker" has none; N16 and N17 show it, seen failing under M-40 and M-21
- [x] No probe wrote outside this repository's working tree, by the log's statement
- [x] **UNVERIFIED, disclosed:** two attempts that end at the same moment; a process that ends between the post and the note, or before the switch-off's write

## What I Did Not Examine

- I ran nothing. Behaviour at run time is from reading or from the evidence I name. Nothing was seen on a device.
- The plan beyond its section 3, most of section 6, the injections' definitions and hand-over 10. Of the other gates' artifacts, only parts. CR-026 itself not at all; of DES-MODERNIZATION-005 only the rows that name this story, not to their end. No REQ-\* artifact: the story names none.
- The other 38 injection files beyond their result lines, the failing tests' names and a few found values.
- The raw Gradle logs, which are outside the repository.
- `review-security.md`, and what the notification reveals, the intent and the stored data as security questions.
- The sources of Android, Robolectric and kotlinx-coroutines. What I say of the platform and is not marked "read" is general knowledge or the depth check's.

## Phase Completion Report
---
story_id: "U-089"
phase: "code-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-089/review-code.md"
story_status: "in-progress"
current_build_phase: "review"
blockers: 0
warnings: 3
errors: []
notes: "No blocker. W-1: eight or so comments and one log text are untrue or say too much (the plan's hand-over 10); ruling 235 (4) let them stay, so they are a warning; without that ruling they would be a blocker by the brief's letter. W-2: no test shows that a complete backup removes a notification left without a stretch, and five of N9's six pieces were never seen failing; the log lists neither. W-3: the escape hatch for two simultaneous attempts gives a reason of process; the depth check ran that probe. Coverage: the one line is LateVisibleSmsFixtures.kt:382. Nothing was run by this review."
---
