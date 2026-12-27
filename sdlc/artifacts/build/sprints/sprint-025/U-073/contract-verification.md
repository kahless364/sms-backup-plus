---
artifact_type: gate-result
gate: contract-verification
gate_id: "contract-verification"
checkpoint: plan-gate
story_id: "U-073"
verdict: PASS
severity: blocking
iteration: 2
agent: "Solution Architect (separate instance)"
timestamp: "2026-12-26T23:58:37Z"
artifact_reviewed: "sdlc/artifacts/build/sprints/sprint-025/U-073/plan.md (Amendment A1, uncommitted, blob c7c1fbfff339cfe537252399e6dfe6742f5fc2de; tools d484be8a, 8c51168d)"
base_commit: "0c31586c"
contracts_checked:
  - CNTR-MODERNIZATION-004 (scheduler, version 9; pass 1 in full, pass 2 Rule 9 with the two sentences for CR-027 and the sentences that name androidx.core)
  - CNTR-MODERNIZATION-003, -005, -006, -007 (pass 1)
designs_checked:
  - DES-MODERNIZATION-014 (pass 2: D1, D5; the rest in pass 1)
requirements_checked:
  - REQ-MODERNIZATION-016 (pass 1)
blockers: 0
recommendations: 5
---

# Gate Report: contract-verification (U-073), pass 2 (Amendment A1)

## Verdict: PASS

**The Blocker of pass 1 is cured.** Section 3 now holds every difference that I could derive on my own, and nothing certain is left that the tool would turn into a stop. **The move of `androidx.core` to 1.13.1 at L is right; pass 1 was wrong** where it said 1.12.0 at W.

**No Blocker. Five Shoulds, four Coulds.** Three Shoulds are words of the two sentences for CR-027, one is a line missing in section 10, one is a gap in `commit73`. The first four need no change of a tool. The sentences as I would approve them are in section 2.

**How it was checked.** *Run, outside the repository:* a resolver of my own (highest version wins, constraints of the chosen nodes count) over the published `.module` files and POMs, for the release classpath of every increment; the amended tool, taken out of the plan (blobs as stated), on manifests built from the libraries' own files; the two sentences put into a copy of the contract. *Read:* `androidx.core` 1.13.1 at its release commit, against 1.12.0 and the class files of 1.9.0; the manifests of `profileinstaller` 1.4.0, `savedstate` 1.4.0, `room` 2.7.0, `sqlite` 2.5.0, `tracing` 1.2.0, `transition` 1.4.1 at theirs; rule files and entries of the AARs and jars in the cache. *Not done:* no Gradle, no test of the app, no device. Pass 1 stands below, unchanged but for two headings.

## 1. Section 3 against the libraries' own files

| Record | Result |
|---|---|
| **3.1, coordinates** | **Agrees in every line, for all seven states of the release classpath:** 83, 83, 83, 90, 89, 99, 102, each move, each new and each gone coordinate. For today's state my resolver gives the 83 coordinates of story U-071's report. The unit-test classpath was not modelled |
| **`androidx.core` at L** | **Confirmed.** `fragment` and `activity` hold `lifecycle-viewmodel-savedstate`; Lifecycle's constraints raise it to 2.11.1; its `-android` part asks for `savedstate` 1.4.0; `savedstate-android` 1.4.0 asks for `core-ktx` 1.13.1 at run time, and that for `core` 1.13.1. WorkManager's 1.12.0 loses at W |
| **3.2, components** | The sums hold: 1, 2, 11, 6, 29 and 16 make 65, and 995 becomes 1060 (counted from my own lists and the file) |
| **3.3, merged manifests** | **Run:** P gives two lines `[as forecast]`, 117 to 119. W gives 21 lines, all `[as forecast]`, 119 to 98; `RescheduleReceiver` loses two actions and stays. R, A, C, L: none of the raised libraries declares anything new (read) |
| **3.3, packaged manifests** | **Run:** the W form of today's dump gives 21 lines, all as forecast. The icon's new number at L gives "1 by number, 0 by name" and no line: the cure works |
| **3.4, APK entries** | Agrees with the files read: the nine files that `core` brings (six `ic_call_…`, one icon background, two `ime_…` layouts), 438 to 447; `preference` 1.2.1 has the same files as 1.1.0; licence files of `annotation`, `lifecycle-common`, `collection`, `room-common`; markers of `core-viewtree` and the parts of P. `uses-library` is a manifest line only |
| **3.5, R8 sections** | Compared where cached: `lifecycle-runtime`, `work-runtime`, `room-runtime`, `core-jvm` of coroutines change; `lifecycle-viewmodel`, `-savedstate`, `savedstate`, `core`, coroutines `android` do not. As the plan says. The kept-name counts were not repeated |
| **3.7 and D8** | Sound. A line without a forecast is recorded only with a cause in the raised family. What still stops at once: any other manifest line, a new entry under `lib/`, `assets/`, `kotlin/` or at the top, a class of the app gone, new or renamed from a kept name |

### 1.1 What 1.13.1 changes for the app

| Point | 1.9.0 against 1.13.1 |
|---|---|
| Story U-089's calls: `from(context)`, `areNotificationsEnabled`, `getNotificationChannelCompat`, `notify`, `cancel`, the builder | The same on every level the app supports. From 1.12.0 to 1.13.1 only branches for levels below 19 went (compared). The builder still sets its own time |
| `POST_NOTIFICATIONS` | `checkSelfPermission` answers as before: below Android 13 it asks whether notifications are enabled, from 13 on it asks for the permission (1.9.0 by its class file, 1.13.1 by its source). No permission comes with the library's manifest |
| CNTR-MODERNIZATION-004, "One notification after a day", the sentences that name the library | All stay true. The line for the close ("1.13.1 at run time") is right |
| WorkManager's start of the foreground service | `ContextCompat.startForegroundService`: unchanged |

## 2. Section 10: the two sentences for CR-027

**The half-sentence of the depth check was rightly left out.** `Processor.startForeground` takes the run out of the ordinary map and puts it into the foreground map *before* it calls `startForegroundService`, where Android refuses. The entry stays. `Processor.stopWork` returns at once for every run in that map. So the system's stop does not reach the new run either; nor does a second time-out, because the service never learned of it. The first sentence of (10) says this already.

| Words | Verdict |
|---|---|
| (10) "does not reach a `MANUAL` run that has asked for the foreground, also when Android refused the request" | True, for 2.9.1 too (order read in its class file) |
| "One stop does, with WorkManager 2.12.0. On Android 15 and later, for an app that targets that level" | True |
| "may run for six hours in all while the app is off the screen" | **S2-1:** the documentation says six hours in total *within 24 hours* |
| "opening the app sets the time back" | True |
| "WorkManager stops every run in the foreground, a restore and a Skip included" … "counted as an attempt" | True |
| "started again at once (run in a probe outside the app)" | True after a long run. A run that had begun only seconds before the shared time was used up first waits for the rest of 30 s, doubled for each attempt, from its last enqueue (read) |
| "While the app is off the screen Android refuses the foreground to that new start …" | True. It is the one fact without its basis: read, run by nobody |
| "(WorkManager 2.9.1 did not answer …; read.)", "Otherwise … only by …" | True |
| (11) "share their threads with the workers, one thread for each processor core and at least two" … "hold both" | True |
| "at the latest by the time limits above" | **S2-2:** not for calls that have none. (Pass 1 proposed these words; the error is mine) |
| "the 5 s count from then"; the probe's 5.4 s | True; the depth check's run |

**The sentences as I would approve them:**

> (10) A stop by the system does not reach a `MANUAL` run that has asked for the foreground, also when Android refused the request: WorkManager ignores it (read in 2.9.1 and 2.12.0). One stop does, with WorkManager 2.12.0. On Android 15 and later, for an app that targets that level, as this one does, the foreground services of the type `dataSync` may run for six hours in total within 24 hours while the app is off the screen; opening the app sets the time back (read in Android 15's source and documentation, not observed). When the time is used up, WorkManager stops every run in the foreground, a restore and a Skip included: the run's job is cancelled, it ends as a cancellation, the work goes back to `ENQUEUED`, the start has counted as an attempt, and the work is started again at once (run in a probe outside the app), or, if its last enqueue was only moments ago, when WorkManager's wait after that enqueue is over (read). While the app is off the screen Android refuses the foreground to that new start, and the run goes on without its notification and without the protection of a foreground service (read; run by nobody). (WorkManager 2.9.1 did not answer Android at all, and Android then ended the app; read.) Otherwise such a run is cancelled only by "Stop" on the screen, by `cancel(jobKind)` or by a `REPLACE`.

> (11) With WorkManager 2.12.0 its own tasks share their threads with the workers, one thread for each processor core and at least two. On a phone with two cores a backup and a restore that both wait for the mail server hold both: a cancel, a stop or a new start is carried out only when one of the calls returns, and the 5 s count from then. A connect or a read ends at the latest by the time limits above; a call that has none can hold the cancel up for as long as it lasts (read; on two threads a probe outside the app saw a cancel wait for 5.4 s; not observed on a phone).

## 3. Findings of pass 2

### Shoulds

- **S2-1. Limit (10) leaves out the 24 hours.** Read as it stands, six hours are allowed once until the app is opened. The words are in section 2.
- **S2-2. Limit (11) promises a bound that some calls do not have:** limits (1) case (a), (3) and (6) to (9) name none, or another. The words are in section 2.
- **S2-3. Where (11) goes, and the count.** *Place:* section 10, "And after it, new", and "Ten accepted limits" becomes eleven in both places that count them. (a) Limit (10) is followed by "Every other run is an ordinary job; a stop by the system, when it comes, cancels it and so closes its transports." Put directly after (10), limit (11) would cut this sentence off from the run it speaks of. **(11) goes behind that sentence,** before "**The owner's remedy:**". (b) Rule 9 itself states no count. "Ten" stands three times, twice in the changelog entry v7 and once in the dated note "Amended 2026-12-25 by CR-023 (v7)": all history, all stay. CR-027's own entry says that there are eleven now.
- **S2-4. One line is missing in the list for the close:** DES-MODERNIZATION-014, D1, second table (transitive libraries), "`androidx.core:core` | 1.12.0 | WorkManager 2.12.0". What is resolved is 1.13.1, from L on, through `savedstate`. A dated note, as for D10. With it the list is complete.
- **S2-5. `commit73` accepts a checksum comparison that was cut off.** `pub` writes its report after each file; a call that ends early (at L about 70 files, over a minute; a tool's time limit) leaves a report with `equal` lines only, and the test in `commit73` looks at nothing but the lines. **Run:** a report of one line passes it. So the sentence "`commit73` refuses while a line is neither `equal` nor `not-published`" is true, and the increment could still be committed with files that nobody compared. Section 7 expects `published-exit=0`, so a careful developer sees it; the gate that ruling 241 (6) wants does not. *Cure:* `commit73` also asks for `published-exit=0` as the last line of `$WORK/out/$k-pub`, and the step names a tool time limit for `pub`. Whoever changes it states the blob of `s73.sh` anew.

### Coulds

- **C2-1.** Session 3 expects `limit-11 1`, a count of lines. If CR-027's changelog entry repeats the words "its own tasks share their threads with the workers", it prints 2 and row D13 stops. "At least 1", or the entry uses other words.
- **C2-2.** Section 2.6, "1.13.1 lies between" (of 1.9.0 and 1.16.0): it can say what was read (1.1 above).
- **C2-3.** `androidx.core` also draws the edges of every screen (`WindowInsetsUtil`). The notes from 1.10 to 1.13 name no change there. Step 3 of the device step could look that the title is not under the status bar and that the last entry of a list can be reached.
- **C2-4.** 3.1 gives the way of `core` only in the Amendment's table; the log at L should name it.

## 4. Pass 1's findings

| Finding | State |
|---|---|
| B-1 | Cured (section 1) |
| S-1 | Cured but for S2-1 |
| S-2 | Taken over as limit (11); S2-2, S2-3 |
| S-3 | **Cured.** Run on a copy of the contract with the two sentences in it: `old-limit-10 0`, `limit-11 1`; today 1 and 0; the old text occurs once. C2-1 |
| S-4 | **Cured.** One search, the same after steps 4, 5 and 7, with `WM-SystemFgService`; the app's own warning is excepted |
| S-5 | Cured; the list is complete with S2-4 |
| C-1 to C-5 | Taken over; C-2 by ruling 241 (4) |

## 5. `pub` against AC-14 and design D5

**It adds to the protocol and breaks nothing.** It runs after the one writer pass and the proof and before the enforced run; it reads the file and writes only its own report, so there is no second pass, no removal, no hand edit, no `<trust>`. It fetches text files with checksums, no artifact. The story's network rule ("no … checksum is fetched … by hand") is the older text; ruling 241 (6) asks for exactly this and governs. A refused host ends the comparison and holds the commit back, as ruled. The comparison by SHA-1 is of the cached file whose SHA-256 is the entry, so it is of the right file. Open: S2-5.

## 6. Not verified in pass 2

- The unit-test and compile classpaths; the kept-name counts of 3.5; what 3.6 says of lint at P and L.
- `window`'s, `transition`'s and 1.7.3 serialization's files beyond their manifests, and `annotation` 1.11.0's rule file; `preference`'s layouts were compared by name only.
- The shell functions and section 7 were read where they touch my findings and not run; that is the plan review's part. `pub` was not called.
- Android's source on the time limit: read by the depth check, not by me; I read the documentation and WorkManager.

## Phase Completion Report
---
story_id: "U-073"
phase: "plan-gate/contract-verification"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-073/contract-verification.md"
story_status: "in-progress"
current_build_phase: "planning"
errors: []
notes: "Iteration 2 on plan blob c7c1fbff (Amendment A1). B-1 cured: an independent resolution of all seven release states agrees with section 3.1 in every line, androidx.core 1.13.1 at L included; the tool judges manifests built from the libraries' files as forecast. No Blocker. Five Shoulds: S2-1 'within 24 hours' in limit (10); S2-2 calls without a time limit in limit (11); S2-3 the place of (11) and the count of limits; S2-4 DES-014 D1 names androidx.core 1.12.0; S2-5 commit73 accepts a cut-off checksum report. The two approved sentences for CR-027 are in section 2."
---

---

# Pass 1 (iteration 1, plan blob fcd74d1a, verdict FAIL), as written

## Verdict: FAIL

**The libraries do what the contracts say; one Blocker is in the plan's own stop rule, and it needs text, no new tool.** Section 3 leaves out differences that the raises are certain to produce, and row D8 orders a stop for each of them. The first would come at increment P, two more at W.

**The contracts.** 48 sentences or groups of sentences were checked (section 2). 44 stay true with the target versions. Two need a change record before W is committed: limit (10), known and ruled, and the bound of 5 s in Rule 9 on a phone with two processor cores (S-2). Two need a word at the close (S-5, C-1). Nothing in CNTR-MODERNIZATION-003, -005, -006 or -007 becomes untrue.

**The proposed text for limit (10) is not right as it stands** ("starts again when Android lets it"); the correct sentence is in S-1.

**Confirmed:** every target version at its source; no pre-release and no release marked defective; rollback cost "none" (AC-20); all fifteen points of the hand-overs that were read again.

**How it was checked.**

- **Read:** the story with rulings 239 and 240, the plan, CNTR-MODERNIZATION-004 in full; the published sources of `work-runtime` 2.12.0 (local cache); class files of `work-runtime` 2.9.1, `room-runtime` 2.5.0; the sources of coroutines 1.7.3 and 1.11.0 (`Mutex.kt`, `Semaphore.kt`, `JobSupport.kt`, `SharedFlow.kt`); `androidx.core` 1.12.0, `preference` 1.2.1, `window` 1.0.0 and `slidingpanelayout` 1.2.0 at their release commits; the version listings, the release notes and Android's page on foreground service timeouts, all on 2026-12-26.
- **Run, outside the repository:** the plan's tool (blobs as stated), modes `manifest` and `packaged`, on today's debug manifest and one changed as WorkManager's 2.12.0 AAR changes it; a comparison of the lock's source in both versions; the size of a stored result in both WorkManager versions; the commands of step W.3.
- **Not done:** no Gradle, no test of the app, no device, no commit.

`C4` to `C7` = CNTR-MODERNIZATION-004 to -007. `WM` = WorkManager.

## 1. Findings

### Blocker

**B-1. Row D8 stops the build at P and at W for differences that are certain and that section 3 does not name.**

- **Place:** section 3, "**A difference that is in this table is justified by it; any other is row D8**"; its rows P, L, W; section 2.6, item 4, "The merged manifest loses six components"; row D8, "A manifest, APK, classpath or R8 difference that section 3 does not hold … Stop."
- **What is missing:**

| | Difference | Increment | Basis |
|---|---|---|---|
| (a) | `RescheduleReceiver` stays but loses two of its three actions: `android.intent.action.TIME_SET` and `android.intent.action.TIMEZONE_CHANGED` | W, merged and packaged | Read in both AARs and in today's merged manifest. **Run:** the plan's tool prints two `GONE …RescheduleReceiver]/intent-filter/action[…]` lines beside those of the six components (117 to 96 elements) |
| (b) | The app's icon gets another number in the packaged manifest: `icon=@0x7f080062` becomes `@0x7f080068`. `androidx.core` 1.12.0 brings six drawables `ic_call_…`, which sort before `ic_sms_backup`; the packaged manifest holds the number, not the name | W, packaged, debug and release | Read: the drawable folder of 1.12.0 at its release commit; 1.9.0 has none of the six; today's resource table is in alphabetical order. **Run:** with that one number changed, `u packaged` prints a `-` and a `+` line for the whole `application` element. The new number is derived |
| (c) | **APK entries.** `rec` compares them at every increment, D8 names them, and section 3 has no column for them. Every library with a `META-INF/<group>_<artifact>.version` file adds one (today's APKs hold 55), and libraries with resources add `res/` files | P for certain (`window`, `transition`, the `-ktx` parts), L and W | Read: the entries of today's APKs; the class files of the AARs; the resources above |

- **Why it blocks:** the row is binding ("No row is a repair") and leaves the developer no choice: at P the first session ends without its third commit, at W the third session ends after the writer pass.
- **The amendment should say:**
  1. Section 3, row W, and 2.6 item 4: "six components gone; **`RescheduleReceiver` keeps `BOOT_COMPLETED` and loses `TIME_SET` and `TIMEZONE_CHANGED`**".
  2. Section 3, a rule for the packaged manifest: "A changed resource number (`@0x7f…`) is no difference if `aapt2 dump resources` of the two APKs gives the same name for the old and the new number; the log names both. Expected at W: the icon, `drawable/ic_sms_backup`. Twelve other places hold such a number (two labels, two descriptions, the theme, four `enabled`, two `xml` files, one value)." The two APKs must then be kept: `rec` copies neither today, so each increment's debug APK, or its resource dump, goes to `WORK`.
  3. Section 3, a column "APK entries": "`META-INF/…version` files of the coordinates that came or went; `res/` files of the raised closure (in the release APK their names are shortened, `res/-B.png`, so there only the number counts). A new entry under `lib/` or `assets/`, or another `.dex` count: D8."

### Shoulds

**S-1. The proposed sentence for limit (10): its facts are right in part, and its end is not.** (Read; run by nobody.) Checked word by word:

| Words of section 10 | Verdict |
|---|---|
| "A stop by the system does not reach a `MANUAL` run in the foreground: WorkManager ignores it (read in 2.12.0)" | True (`Processor.stopWork`, "Ignored stopWork"). It also holds for a run whose request Android **refused**: `Processor.startForeground` puts the run into the foreground map before it asks Android |
| "when Android ends the time it allows a foreground service of the kind `dataSync`" | True. The way: `SystemForegroundService.onTimeout(int, int)`, `SystemForegroundDispatcher.onTimeout`, `WorkManagerImpl.stopForegroundWork`, `Processor.stopForegroundWork`, `WorkerWrapper.interrupt`. 2.9.1 has neither of the first two steps |
| "Android 15 and later" | True, and only for an app that targets Android 15 or higher; this one does (35). On Android 14 the older call goes to `shortService` alone |
| "six hours in a day by Android's documentation" | The documentation: six hours **in total** within 24 hours, **while the app is in the background**, shared by all `dataSync` services of the app; opening the app sets the time back |
| "the run … ends as a cancellation, goes back to `ENQUEUED`" | True (`resetWorkerStatus`; stop reason -128; the start stays counted as an attempt) |
| "and starts again when Android lets it" | **Not so.** Nothing waits for Android. WorkManager reckons the wait from the last enqueue (30 s, doubled for each attempt), which is long past, so its in-process scheduler starts the work **at once**. Android refuses only the new request for the foreground; the app takes that refusal and goes on without the notification (`WorkerForeground.kt`) |
| "Otherwise such a run is cancelled only by "Stop" on the screen or by a `REPLACE`" | True |
| Not said | Which runs: a Skip and a restore ask for the same foreground and are stopped the same way. And that the old sentence was incomplete already: with 2.9.1 nothing answers Android's call, and Android then ends the process with an error (its documentation; WM's own note on 2.10.0-alpha03 says so too) |

**The correct sentence, for CR-027:**

> (10) A stop by the system does not reach a `MANUAL` run that has asked for the foreground, also when Android refused the request: WorkManager ignores it (read in 2.9.1 and 2.12.0). One stop does reach a run in the foreground (read in WorkManager 2.12.0 and in Android's documentation; run by nobody). On Android 15 and later the foreground services of the type `dataSync` of an app that targets that level may run for six hours in total within 24 hours while the app is in the background; opening the app sets the time back. When the time is used up, WorkManager stops the run: its job is cancelled, it ends as a cancellation, the work goes back to `ENQUEUED`, and the start has counted as an attempt. WorkManager then starts the work again at once, or when the wait of INV-3's strategy since its last enqueue is over; Android refuses the new request for the foreground, and the run goes on as ordinary work without the notification. The six hours are shared with a Skip and a restore, which are stopped in the same way. Otherwise such a run is cancelled only by "Stop" on the screen, by `cancel(jobKind)` or by a `REPLACE`.

Not known, and to be said in the record: what follows if Android still takes the start of the service and refuses only its type (WM logs "Unable to start foreground service" and goes on; the app is not told).

**S-2. SC-4 touches a sentence of Rule 9, and section 10 does not list it.** (Read; run by nobody.)

- **Place:** SC-4 and ruling 240 (4) ("no change; stated in the log and handed on"); section 10. `C4`, Rule 9: when a run's job is cancelled by "Stop", the worker MUST close the transports, "and its turn is free within 5 s of the cancel".
- **Why:** in 2.12.0 WM's task executor is `Dispatchers.Default`, where the workers run too (2.9.1: a pool of its own, `newFixedThreadPool`). A cancel, a stop and a new start all pass through it. With as many threads blocked in calls as the phone has cores (two at least), none of them happens until a call returns: for a read, up to 120 s. A backup and a restore that both wait for the server are two such threads. Then "Stop" cancels no job, and the 5 s do not begin. The app's minimum level admits phones with two cores. Ruling 239 (9) asks for a change record before the commit when a stated behaviour changes.
- **The amendment should say,** in section 10 under "Before W is committed", for CR-027, a further limit: "(11) With WorkManager 2.12.0 its own tasks share their threads with the workers, one thread for each processor core and at least two. On a phone with two cores a backup and a restore that both wait for the mail server hold both: a cancel, a stop or a new start is carried out only when one of the calls returns (at the latest by the time limits above). The 5 s count from then (read; run by nobody)." The count "ten accepted limits" in `C4` moves with it, or the sentence stands beside them without a number.

**S-3. Session 3's opening check does not look for CR-027.** Ruling 240 (2): "session 3's opening check names it". **Place:** step "Session 3", `resume73 L` and the sentence after it; `commit73 W` looks at code paths only. **The amendment should give a command and its result:** `grep -m1 '^status:' sdlc/artifacts/build/change-records/CR-027-*.md` shows `implemented`; `grep -c "WorkManager ignores it (read in 2.9.1)\." sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md` prints 0 (today 1); otherwise row D13.

**S-4. The device step does not ask IC-6's question of every run.** REQ-MODERNIZATION-016 AC-13 and IC-6: none of `FATAL EXCEPTION`, `IllegalArgumentException`, `SecurityException`, `ForegroundServiceStartNotAllowedException` and no Hilt error in **each** of the three runs. **Place:** section 9: step 4 asks it, and for the last three only "from `WM-WorkerWrapper`"; step 5 (the scheduled run) asks nothing of the kind; step 7 asks "no crash or service error". Also, WM catches a refused type or a missing permission inside its service and logs it under another tag, `WM-SystemFgService: Unable to start foreground service` (read; so in 2.9.1 too), which step 4 would pass over. **The amendment should say:** one search, the same for steps 4, 5 and 7, over the tags `WM-WorkerWrapper` and `WM-SystemFgService`, with the app's own warning about a refusal excepted.

**S-5. Section 10 leaves out three places.** (Searched: all designs, requirements and contracts for the old versions.)

| Place | Today | What becomes of it |
|---|---|---|
| DES-MODERNIZATION-014, D10, row WorkManager | "**Nothing stated** about the `SystemForegroundService` manifest entry, … `ForegroundInfo` …" | Untrue: the notes of 2.10.0-alpha03 say "Fix foreground workers of type 'short service' and 'data sync' timing out and causing an ANR when WorkManager didn't call stopSelf()". This is the note behind SC-2. A dated note, as for A16 |
| `C4`, "A message the mail server refuses", the probe of the data class | 79, 298, 698 and 696 bytes with 2.9.1; "that 698 is the most for any text of 200 units is reckoned from the encoding" | WM 2.10 and later store the values in another encoding. **Run:** 2.9.1 gives 79, 298, 698, 698 for no text, ASCII, characters of three bytes and surrogate pairs; 2.12.0 gives 75, 292, 692, 692. The limit of 10,240 bytes is the same. The plan's "the figures stay" is right for the past; the sentence should add "with 2.12.0 at most 692" |
| `C4`, changelog v7, "a stop by the system that does not reach a `MANUAL` run in the foreground" | restates limit (10) | History; stands. The plan should say so, so that nobody takes it for an omission |

The remaining hits are history or snapshots and stay: `C4`, Dependencies ("WorkManager 2.9.x+"); DES-MODERNIZATION-005 (three times "2.9.x+"); REQ-MODERNIZATION-005; EPIC-MODERNIZATION-006; REQ-MODERNIZATION-016's tables; the "today" column of DES-MODERNIZATION-014, D1. One sentence in section 10 should name them.

### Coulds

**C-1. An error while a worker is created becomes silent.** With 2.9.1 it leaves the library and ends the process (the plan's probe); with 2.12.0 an `INCOMING` backup is recorded `FAILED` and a `REGULAR` one waits for its next period, with one line in the log. `doWork()` never runs, so the count of failed backups does not see it either. `C4`, "One notification after a day", limit (1), lists what never starts and is not reported; at the close the list should take "a worker that cannot be created (WorkManager 2.12.0)". Section 2.6, row BUG-043, says only the good half ("do not get stuck").

**C-2. A changed reading of the network condition is not in 2.6.** From API 28 on 2.12.0 follows the network by a callback and counts a network that Android **blocks** for the app as lost (from API 30; notes of 2.11.1). A running `INCOMING` or `REGULAR` backup can then be stopped where 2.9.1 let it run. INV-2 and "constraints lost" stay true; stops, and with them attempts and cut uploads, can become more frequent. One line in 2.6 and in the log.

**C-3. What the two lost actions of B-1 (a) mean:** a change of the clock or of the time zone no longer starts the app's process (that Android delivers these two to a manifest receiver is general knowledge). No contract sentence rests on it. One clause in 2.6.

**C-4. AC-20's "what is lost" could be complete:** also a restore that was interrupted (its checkpoint stays, the entry that would resume it does not), and `REGULAR` begins anew, so a backup comes soon after going back.

**C-5. `security-crypto` is unchanged, but the library it runs with is not:** `androidx.collection` goes from 1.4.2 to 1.5.0 at L and `annotation` to 1.11.0 at A (read in its POM). Tink stays at 1.8.0. No cipher code moves. One sentence in section 1, because IC-5 is the evidence for it.

### Observations

- **O-1.** Two cached files that the plan calls stand-ins are not needed for the readings here: `androidx.core` 1.12.0 was read at its release commit. `NotificationManagerCompat.from`, `areNotificationsEnabled`, `getNotificationChannelCompat`, `notify` and the builder's `when` are as `C4` and story U-089's hand-over say.
- **O-2.** `Dispatchers.Default` as WM's default executor is in the vendor's notes (2.12.0-alpha01). The plan has it from the source alone.
- **O-3.** WM 2.12.0 does not reschedule a work that is already scheduled when a run ends (`Schedulers.registerRescheduling`). A stopped run is marked "not scheduled" first, so S-1's "at once" holds.

## 2. The contracts, sentence by sentence

"True" = read in 2.12.0 (or the target named) unless the row says otherwise. "Plan" = where the plan shows it in the build.

### 2.1 CNTR-MODERNIZATION-004

| # | Sentence | Verdict | Basis; plan |
|---|---|---|---|
| 1 | INV-1: at most one open entry for each name; `REPLACE` | True | `EnqueueRunnable`: cancels all under the name, deletes the records, inserts, in one transaction; AC-24 (ii) |
| 2 | INV-1: `UPDATE` for the periodic works | True | `enqueueUniquelyNamedPeriodic` |
| 3 | `UPDATE` fails for a one-time entry under `REGULAR`; the fallback re-registers | True | `UnsupportedOperationException` inside `launchOperation`, reported by the `Operation`; boot tests |
| 4 | "A storage or scheduling error inside WorkManager also makes UPDATE fail" | True, for more errors than before | `launchOperation` catches every `Throwable` |
| 5 | `UPDATE` keeps id and schedule; does not cancel a running backup | True | `updateWorkImpl`: state, attempts, enqueue time and period count kept, generation + 1; schedulers cancelled only if it does not run |
| 6 | First run of one that has not run: original enqueue time plus the latest delay | True | `calculateNextRunTime`, `periodCount == 0` |
| 7 | 15 minutes are the minimum of an interval | True | `MIN_PERIODIC_INTERVAL_MILLIS` |
| 8 | INV-2: `UNMETERED`, `CONNECTED`, none | True; C-2 | `SystemJobInfoConverter`, `NetworkRequestConstraintController` |
| 9 | INV-3: 30 s doubled; WM's ceiling about 5 h | True | `Math.scalb(delay, attempts - 1)`, `MAX_BACKOFF_MILLIS` = 5 h |
| 10 | INV-3: a start after a stop or a dead process waits by WM's rule, at most 5 h after the last enqueue | True | `resetWorkerStatus` keeps the enqueue time; backoff on interruptions is off by default |
| 11 | INV-4: content-URI trigger with descendants | True | `SystemJobInfoConverter`; IC-6 |
| 12 | INV-4: two stages; Rule 5 | True | The app's code; `BackupTriggerWorkerTest` |
| 13 | Rule 4: `CANCEL_AND_REENQUEUE` replaces what is there | True | `forNameInline`, delete, insert |
| 14 | Rule 4a, known limit (BUG-043) | True | The app's order of statements |
| 15 | Rule 4b: waiting entries are cancelled by id, a running one is left | True | `CancelWorkRunnable.forId`; `RUNNING` is written before `doWork`; M-A31 |
| 16 | Rule 4b (1): no atomic form | True | No such call in 2.12.0 |
| 17 | Rule 4b (2): a running `REGULAR` stays registered | True | `resetPeriodic` |
| 18 | Rule 6: a restore resumes | True | Process start sets `RUNNING` back to `ENQUEUED` (`ForceStopRunnable.cleanUp`) |
| 19 | Rule 7: a cancel reaches the coroutine and clears a retry | True; S-2 | `WorkerWrapper.interrupt`, `awaitWithin`, `startWork`'s own job; `HungConnectionTest`, six mutations |
| 20 | Rule 8: the type travels as a tag | True | tags in `WorkerParameters` |
| 21 | Rule 9: turns in order of arrival | True, now documented | **Run:** comparison of `Mutex.kt` and `Semaphore.kt` 1.7.3 and 1.11.0: names and callback signatures differ, the algorithm does not; `BackupsWaitTest` |
| 22 | Rule 9: a cancelled waiter loses no turn | True | The same: the cancel handler releases |
| 23 | Rule 9: the helper's job is cancelled with its parent and ends without a cause at `complete()` | True | `JobImpl`, `cancelImpl`, `cancelMakeCompleting`: the same statements in both versions |
| 24 | Rule 9: the thread that cancels is not made to wait; it is not the main thread | True | Cancel, stop and the new time-out stop all go through the serial task executor |
| 25 | Rule 9: turn free within 5 s of the cancel | True once the job is cancelled; **S-2** | `Configuration.kt`; to be recorded |
| 26 | Rule 9: a stop leaves no wake lock | True for ordinary jobs | A foreground run holds one until it ends |
| 27 | Limits (1) to (8) | True | Mail library and sockets; no library of this story |
| 28 | Limit (9) | True | The app |
| 29 | Limit (10) | **Untrue; S-1** | CR-027 before W |
| 30 | "Every other run is an ordinary job; a stop cancels it" | True | `Processor.stopWork` |
| 31 | A failed periodic work is not recorded `FAILED` | True | `handleResult`, `onWorkFailed`: `resetPeriodic` |
| 32 | Periodic work keeps no data of a failure; one-time work does | True | `resetPeriodic` writes no output, `setFailed` does |
| 33 | The size of a refusal's data | True of 2.9.1; **S-5** | Run |
| 34 | "Process death is not an error" | True | As row 18 |
| 35 | "Cancellation is terminal" | True | `setCancelledState`; a finished state is not reset; AC-24 (i) |
| 36 | WM does not apply the result of a stopped run | True | `withContext(workerJob)` throws; `Resolution.Stopped` |
| 37 | A `CancellationException` while the job is active is a failure | True | `Resolution.Failed` |
| 38 | `CANCELLED` is set before the run is stopped | True | `CancelWorkRunnable.cancel`, one transaction |
| 39 | After a `REPLACE` an observer sees only the new work | True | One transaction; the flow's query is one transaction |
| 40 | A system stop gives `ENQUEUED` and a new run; it counts as an attempt | True | `resetWorkerStatus`, `trySetRunning`; IC-7 (c) |
| 41 | After four stops the first mail failure ends one-time work | True | Rows 9 and 40 |
| 42 | Two retries are equal | True | `Retry.equals` |
| 43 | Notification, limit (3): 8.5 and 10.5 minutes, 78 s and 54 s | True | The same formula, the same 15 minutes |
| 44 | Notification, limit (1): what never starts | True, list incomplete: **C-1** | `runWorker`, the catch around the factory |
| 45 | The two questions about notifications; a `null` channel below API 26; the public version's own time | True in 1.12.0 | Read at the release commit; `BackupFailureNotificationTest` |
| 46 | Known gap: a waiting run is `RUNNING`; progress of a waiting `MANUAL` run | True | Progress is stored only while `RUNNING`, kept at a stop, cleared at process start |
| 47 | State and output appear together (BUG-045) | True | Written in the one transaction of `launch`; read by a `@Transaction` query; `FinishedRunScreenTest` |
| 48 | Breaking change policy: a library raise is adapter-internal while INV-1 to INV-4 hold | True | Rows 1 to 12 |

### 2.2 The other contracts

| Contract | Checked | Verdict |
|---|---|---|
| CNTR-MODERNIZATION-003 | AES-256-SIV for keys; `security-crypto` 1.1.0; its POM: `tink-android` 1.8.0, `annotation` 1.8.1, `collection` 1.4.2, `jspecify` | True. No cipher library moves; C-5. IC-5 shows the data at rest |
| CNTR-MODERNIZATION-005 | Action, `exported="true"`, no permission, filter, "an immediate backup is enqueued", `REPLACE` | True. No library's manifest touches the app's receiver; none of the six components is named there. A new permission on it would show in the comparison by element, though not in `INV` |
| CNTR-MODERNIZATION-006 | `StateFlow` replays, `SharedFlow` with `replay = 0`, buffer and `SUSPEND`, `tryEmit`'s answer; collecting under `repeatOnLifecycle(STARTED)`; the waiting state; the refusal's error state | True. `SharedFlow.kt` compared: one correction of the buffer's index after a double cancel, nothing for one collector. `StateFlow.kt` was not compared (the plan's test runs cover it). L0's test shows the lifecycle part |
| CNTR-MODERNIZATION-007 | Searched for WM, coroutines, `androidx` | Names no version of this story. The vendored module changes by one annotation jar without code that runs |

## 3. REQ-MODERNIZATION-016 and the design

| Criterion | The plan | Verdict |
|---|---|---|
| AC-1, AC-2 | Section 1; steps R and W.6 | Held |
| AC-3 | Section 1 | Held; C-5 |
| AC-4 | `writer`, `proof`, `gates` | Held (SC-6 as ruled) |
| AC-5, AC-6, AC-8 | `rec`, `judge`, `AC23-tests.txt` | Held; one test file changes by ruling 240 (1) |
| AC-7 | Comparison by element, table of section 3 | **B-1**: the list of expected differences is incomplete |
| AC-9, AC-11, AC-12 | Section 9, steps 3, 4, 7 | Held |
| AC-10 | L0, L | Held as ruled |
| AC-13 | Section 9 | **S-4** |

| Design | Verdict |
|---|---|
| S4, order and three records | Held; the test classpath at every increment is more than asked |
| D1, D1a | Held (3.1) |
| D5 | Held: single restore, one writer pass, additions-only proof, enforced run |
| D8, D18 | Held: floors, warnings, lint, majors, `.so` count |
| D10 | Held; one sentence of its own is untrue (S-5) |
| D11 | Held |
| D16 | Held within ruling 239 (3) and 240 (5) |
| D19, A16 | Answered (section 4) |

### 3.1 The version record

Read again on 2026-12-26 at the listings the plan names. All thirteen listings agree, with the dates the plan gives: core-role 1.1.0; annotation 1.11.0; preference 1.2.1 (newer: 1.3.0-rc01); coroutines 1.11.0 for all three artifacts (newer: 1.12.0-rc01); Lifecycle 2.11.1 for both (newer: 2.12.0-rc01); `work-runtime-ktx` and `work-testing` 2.12.0; `security-crypto` 1.1.0; JUnit 4.13.2; jutf7 1.0.0. The field `release` does name the release candidates, as the plan warns. **No pre-release is taken.** The notes of the six targets contain no withdrawal and no known issue.

Vendor statements: "Kotlin was updated to 2.2.20" stands in `CHANGES.md` at the tag 1.11.0; the AAR metadata say minCompileSdk 35 and AGP 8.6.0 (WM), 34 and 8.1.1 (Lifecycle); WM's manifest says minSdk 24, Lifecycle's 23. All as in the plan.

## 4. AC-20: going back

| Point | Result |
|---|---|
| 2.9.1's database version | 20 (class file) |
| 2.12.0's | 24 (source; the plan's W.3 commands print the expected lines) |
| 2.9.1 opens version 24 | Yes. `fallbackToDestructiveMigration()` of Room 2.5.0 sets `allowDestructiveMigrationOnDowngrade`; `onDowngrade` calls `onUpgrade`; no path 24 to 20; `isMigrationRequired(24, 20)` is false; all tables are dropped and made anew (class files) |
| What is lost | WM's entries only. Settings, watermarks, marks, the failure count and the credentials are in other files. C-4 |
| Who registers again | `PackageReplacedReceiver`, through the settings event: `cancelAll()`, `scheduleRegular()`, the content trigger, if auto backup is on |

**"None" is the right word.** Read, not run, as the plan says.

## 5. The hand-overs, read again at their source

| From | Point | Plan | Here |
|---|---|---|---|
| U-086 | The lock's order | same algorithm | Agrees (row 21) |
| U-086 | Hand-over to a cancelled waiter | passed on | Agrees (row 22) |
| U-086 | Progress kept across a stop | kept | Agrees; cleared at a process start |
| BUG-049 | `Job(parent)`, `complete()` | unchanged | Agrees (row 23) |
| BUG-049 | The thread of `invokeOnCompletion` | the cancelling thread | Agrees (row 24) |
| BUG-045 | State and output in one transaction | yes | Agrees (row 47) |
| BUG-045 | The old record after `REPLACE` | gone | Agrees (row 39) |
| U-075 | Stop of a foreground worker | ignored, one exception | Agrees; S-1 |
| U-089 | `Result.retry()` equality | equal | Agrees (row 42) |
| U-089 | `androidx.core`'s calls | read in 1.16.0 | Agrees, in 1.12.0 |
| U-074 | Result of a stopped run | not applied | Agrees (row 36) |
| U-088, BUG-043 | Failed periodic work; an error in the factory | next period | Agrees; C-1 |
| U-081 | Attempts after a stop; backoff | same reckoning | Agrees (rows 9, 40) |
| U-076 | `UPDATE` | keeps all, generation + 1 | Agrees (row 5) |
| U-083 | `RUNNING` before `doWork`; a finished period | unchanged | Agrees (rows 15, 17) |

U-087's point is a count in `apk.txt` and stands in the plan. Not read again: the names read by reflection and the test driver of `work-testing` 2.12.0.

## 6. The manifest expectations

- **Six components leave:** confirmed (`SystemAlarmService`, `ConstraintProxyUpdateReceiver`, four `ConstraintProxy$…`). **Not complete:** B-1 (a).
- **Two `uses-library` lines come at P:** confirmed at the release commit of `window` 1.0.0, both `required="false"`; `preference` 1.2.1 and `slidingpanelayout` 1.2.0 declare nothing. `androidx.core` 1.12.0 declares the same permission as 1.9.0.
- **BUG-016's override:** WM 2.12.0 still declares `SystemForegroundService` without a type; the app's `dataSync` and `tools:replace` still apply. **`InitializationProvider`** is still WM's own entry, so the removal is still needed and the comment's "Verified" is backed.
- **CNTR-MODERNIZATION-005:** untouched. **AC-12's invariants:** hold by reading; the build decides.

## 7. Not verified

- Nothing was built; no test of the app was run; the plan's own test runs were not repeated.
- Android's behaviour at the time limit, the start after it, and a phone with two cores: read or reasoned, run by nobody.
- B-1 (b): the new number of the icon is derived; other numbers can move at P or L (the resources of `transition`, `savedstate` and `profileinstaller` 1.4.0 were not read). The amendment's rule covers them.
- `work-testing` 2.12.0, Room 2.7.0 and `profileinstaller` 1.4.0 were not read. That Lifecycle 2.6.2 to 2.11.1 leaves `repeatOnLifecycle` as it was rests on the plan's test runs.
- CNTR-MODERNIZATION-007 and DES-MODERNIZATION-005 were searched, not read in full; so was DES-MODERNIZATION-014 outside S4, D1a, D10 and D11.
- Section 6's tools were used for two modes only; the plan's shell functions were read, not run.

## Artifacts Consulted

| Artifact | Path | Purpose |
|---|---|---|
| Plan U-073 | `sdlc/artifacts/build/sprints/sprint-025/U-073/plan.md` | Under review, in full |
| Story U-073 | `sdlc/artifacts/build/sprints/sprint-025/U-073-runtime-libraries-latest-stable.md` | Criteria, hand-overs, rulings 239 and 240 |
| REQ-MODERNIZATION-016 | `sdlc/artifacts/requirements/modernization/REQ-MODERNIZATION-016-runtime-libraries-latest-stable.md` | In full |
| DES-MODERNIZATION-014, -005 | `sdlc/artifacts/design/modernization/` | The parts named above |
| CNTR-MODERNIZATION-003 to -007 | `sdlc/artifacts/design/contracts/` | -004 in full, -005 and -006 in the main, -003 and -007 by search |
| CR-018, CR-023 | `sdlc/artifacts/build/change-records/` | X-6; the origin of limit (10) |
| `BackupWorker.kt` (in part), `WorkerForeground.kt`, `WorkerCancellation.kt`, `BackupTurn.kt`, `WorkerRetry.kt`, `WorkManagerScheduler.kt` (in part), `MainViewModel.kt` (in part), `App.java` (in part), `AndroidManifest.xml` | `app/src/main/` | What the app relies on |
| Merged manifests and APKs of the last build | `app/build/` | B-1 |
| Libraries and published pages | see "How it was checked" | Sections 1 to 6 |

## Phase Completion Report of pass 1
---
story_id: "U-073"
phase: "plan-gate/contract-verification"
verdict: "FAIL"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-073/contract-verification.md"
story_status: "in-progress"
current_build_phase: "planning"
errors:
  - "B-1: section 3 omits certain differences (RescheduleReceiver loses TIME_SET and TIMEZONE_CHANGED at W; the icon's resource number changes in the packaged manifest at W; APK entries have no column, from P on), and row D8 stops the build for each."
notes: "Iteration 1 on plan blob fcd74d1a. The cure is text in sections 2.6 and 3 and one kept file for each increment. Five Shoulds: S-1 the corrected sentence for limit (10); S-2 Rule 9's 5 s on a phone with two cores belongs in CR-027; S-3 session 3's opening check must name CR-027; S-4 IC-6's search in every device run; S-5 three places missing in section 10. Five Coulds. 48 contract sentences checked. All target versions confirmed at their sources; rollback cost 'none' confirmed. No Gradle, no test, no device."
---
