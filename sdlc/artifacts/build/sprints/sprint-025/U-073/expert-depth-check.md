---
artifact_type: gate-result
gate: expert-depth-check
gate_id: "expert-depth-check"
checkpoint: plan-gate
story_id: "U-073"
verdict: PASS
verdict_detail: "PASS on the second, limited pass (0 Blockers, 2 Shoulds, 3 Coulds). B-1 and B-2 are resolved. On the system's stop after a refused foreground the plan's author is right and pass 1 was wrong (run on both versions). P2-1: the log search bad73 misses a worker that cannot be created and counts other apps' crashes. P2-2: step 2 can call a late backup a lost message"
severity: warning
iteration: 2
agent: "Solution Architect (separate instance)"
timestamp: "2026-12-26T23:57:32Z"
artifact_reviewed: "sdlc/artifacts/build/sprints/sprint-025/U-073/plan.md (iteration 1 with Amendment A1, working tree, blob c7c1fbfff339cfe537252399e6dfe6742f5fc2de)"
base_commit: "0c31586c"
blockers: 0
---

# Gate Report: expert-depth-check — U-073

## Pass 2: PASS

**Both Blockers are resolved, and the build can start.** Two Shoulds are left, both in the device step, which comes after the build. They are corrections of text and of one helper; neither needs another round of this gate.

**Scope:** what Amendment A1 changed in my five points. The tools taken out of the plan have the blobs `d484be8a…` and `8c51168d…`, as stated. Pass 1 stands below, with a mark where it was wrong.

### 1. The device step

| Point | Judged |
|---|---|
| **B-1 (a),** the helper `db` | **Resolved.** Run with U-083's helper, the new `u db` and a stand-in for `adb`: `agree=yes`, `SUMMARY user_version=24 entries=4` |
| **B-1 (b),** IC-7 (c) | **Resolved.** It is ruling 241 (2) word for word, and close-out edit X-6 says "concluded … and not read" |
| **S-1,** `jobs73` | Resolved. Run on lines made from Android 16's source: `old=1 new=2`, as it should be |
| **S-1,** the steps | Right, but for P2-2. The minute is enough if nothing else is done in it: in U-089's check the trigger fired about 13 s after the SMS, and the backup started 62 s after the trigger |
| **S-4,** the wait after a changed schedule | Resolved, in both places it is needed |
| Order | Right for one emulator start with one restart at the end. Case (c) registers `REGULAR` anew and waits for its run, so step 8 finds the finished period it needs |
| Inside the rulings | Yes. Test SMS, the install-over, app settings put back, the restore: ruling 239 (3). The two extra commands: ruling 240 (5) |
| **The new `bad73`** | **Three of twelve made-up logs are answered wrongly: P2-1** |

#### P2-1 (Should). `bad73` misses a worker that cannot be created, and counts the crashes of other apps

**Run,** the plan's function on made-up log text:

| Log text | Wanted | `bad73` says |
|---|---|---|
| Crash of the app; `IllegalArgumentException`, `SecurityException` or the foreground refusal from `WM-WorkerWrapper`; "Unable to start foreground service" | 1 | 1 |
| The app's own warning about the refused foreground; an ordinary cancel; an ordinary success; another app's `SecurityException` | 0 | 0 |
| **`WM-WorkerWrapper: Could not create Worker …`** | 1 | **0** |
| **`WM-WorkerFactory: Could not instantiate …`** | 1 | **0** |
| **`FATAL EXCEPTION` of another app** | 0 | **1** |

The first two are what a fault in Hilt's worker factory looks like with 2.12.0. The plan's own row BUG-043 says that this one line is all that is left of it. So "`bad=0`, no Hilt error" in step 2 would not show it. The steps that wait for a backup's success line still would, which is why this is no Blocker.

**The amendment takes this function.** Run on the same twelve texts, all twelve right:

```bash
bad73() { { grep -E "E AndroidRuntime *: Process: $PK[,:]" "$1"; grep -E ' WM-[A-Za-z]+ *: ' "$1" | grep -E 'IllegalArgumentException|SecurityException|ForegroundServiceStartNotAllowedException|Unable to start foreground|Could not (create|instantiate)|Invalid class'; } > "$OW/bad.txt"; echo "bad=$(wc -l < "$OW/bad.txt" | tr -d ' ')"; }
```

#### P2-2 (Should). Step 2 can call a late backup a lost message

**Place:** step 2, item 3: "Three minutes … 0 is a lost message …: fail". If the network or the mail server holds the backup back, it is retried after 30, 60, 120 and 240 s, and after three minutes the sum is 0 with nothing lost. Item 2 has a like gap: Android may deliver the package-replaced event later than 10 s after the install, and then the database is still at version 20. This check can be made only once.

**The amendment says:**
- *Before item 1,* still on the old build: one "Backup" by hand until the log says `nothing to backup`, so that no older message counts in the sum.
- *Item 2:* the readings are taken when the log has `now installed version`; if it does not come within two minutes, that is recorded, and the readings are taken all the same.
- *Item 3:* the sum is judged when `INCOMING` has ended (`SUCCEEDED` in the database). While it waits or is retried, wait on, at most 15 minutes after it was due; then "not conclusive", with the job list. **0 is a failure only after `INCOMING` has ended.**

### 2. Limit (10): the plan's author is right, I was wrong

**Run on both versions:** a run asks for the foreground, Android refuses (the exception it throws from the background), the run goes on; then its job is stopped as Android does it. Control: a run that never asked.

| | 2.12.0 | 2.9.1 |
|---|---|---|
| Never asked | stopped at once, started again | the same |
| Asked and refused | **"Ignored stopWork … is in foreground"**; went on to its end at attempt 1 | **the same** |

The source agrees: `Processor.startForeground` puts the run into its foreground list before it calls Android. So "as ordinary work …, which the system can stop" in my pass 1 was untrue, and the author did well not to take it over. It is not new with 2.12.0.

**The sentence for limit (10) is true as it stands,** and its basis can now cite a run for both versions. Limit (11) is true too; one clause each could be better (P2-3).

### 3. The other points

- **S-2, the blocked network:** resolved. The row in 2.6, the line in the log and the clause in step 5 say what I ran.
- **S-3, `also-trust`:** resolved. The count is run in `proof`, expected 0, and D6 fires on more; on my altered file it counts 1.
- **`androidx.core` 1.13.1 instead of 1.12.0:** changes nothing in my areas 6 and 7. The release notes from 1.10 to 1.13 only add to the notification classes, or deprecate one that the app does not use (read). The app asks for `POST_NOTIFICATIONS` only from Android 13 on (`MainActivity.java:516`), where the library's check goes straight to Android (reasoned). The two raises of `androidx.window` and `core` do not meet: `window` comes at P, `core` at L. The tests of the notification passed with 1.9.0 and 1.16.0 (the plan's run), and my link check with 1.16.0 found every member; 1.13.1 lies between. **That it will be 1.13.1 I could not check:** the file that says so is not in the cache. The increment's own record shows it.
- **C-1, no second fault for the state block:** acceptable. No raise touches that line, and the log will say that no test covers it.

### 4. Coulds

- **P2-3.** Limit (10): Android counts the six hours within a day; a new count also begins 24 hours after the first start (read in Android 15's source, pass 1). "For six hours in all" could say "in 24 hours". Limit (11): "at the latest by the time limits above" does not hold for limits (1) and (6), which have none. Add "where they have one".
- **P2-4.** The comment in `WorkerForeground.kt:31` ("the run continues as ordinary background work") has the same mistake as my pass 1. It is not this story's to edit (AC-22); it belongs on the list of comments in section 10.
- **P2-5.** Step 2: do the APK's hash and a first `jobs73 before` ahead of the SMS, so that the minute holds only `db before` and the install.

### 5. Not verified in this pass

- Nothing on a device. `bad73`, `jobs73` and `db` were run on made-up text or with a stand-in for `adb`; the wording of Android's own lines is general knowledge.
- Not read or not judged: `pub`, the forecast of section 3, sections 7 and 8, the stand-in run of 12.4. They are the other two gates'.
- Not repeated: the plan's own runs. Room 2.8.5 stood for 2.7.0 again.

---

## Pass 1: FAIL (plan blob `fcd74d1a…`, iteration 1)

### 1. Result of pass 1

**FAIL, for two places of text. No raise was found that would harm the owner's backups.** The largest open question was the update on a phone whose backups are already scheduled. I ran it: a database written by WorkManager 2.9.1, opened by 2.12.0. Nothing was lost, nothing was doubled, every start time was kept, and the jobs moved to the new place.

- **B-1:** in the device step, the database helper reports "the two copies do not agree" every time, and the state that IC-7 (c) waits for lasts about a tenth of a second.
- **B-2:** the new sentence for CNTR-MODERNIZATION-004, limit (10), says that a run stopped by Android's time limit "starts again when Android lets it". It starts again at once, and the same happens to a restore, which the sentence does not name.

**Increments R, A, P, C, L0 and L do not depend on either.** B-2 has to be right before CR-027, B-1 before the device step.

Words used: **run** (by me, outside Gradle), **read** (where), **reasoned**. My runs used the last build's class files and the jars in the local cache, on Robolectric's Android 10 and Android 15. As in the plan, Room 2.8.5 stood for 2.7.0.

---

### 2. Blockers

#### B-1. Two readings of the device step cannot succeed as written

**Place:** section 9, "Helpers", and step 6, case (c).

**(a) The helper `db` says `agree=NO` for every reading.** The plan takes `db` from U-083's plan (9a) and replaces only the line that calls `workdb_rows.py` by `u db "$d"`. The helper then needs exactly one line that begins with `SUMMARY` in each copy, and `u db` prints none. **Run,** with the plan's tool and a stand-in for `adb`:

```text
copy=1 listed=1 size-ok=1 summary=0
copy=2 listed=1 size-ok=1 summary=0
agree=NO
```

IC-7 and IC-8 say "not conclusive" when the two copies do not agree, so no case could pass. The helper also shows only `ENTRY` and `SUMMARY` lines, so the `user_version` of steps 1 and 2 never appears.

**Amendment:** in mode `db` of T-1, in place of the line `user_version …`, print as the last line `SUMMARY user_version=<n> entries=<n>`. Then the helper works unchanged and shows the version. T-1's blob in step I0 changes with it.

**(b) Case (c) waits for `ENQUEUED` with a stop reason, and that state is gone before it can be copied.** I ran a backup-like work with WorkManager 2.12.0, started and then stopped through its job service with the reason "timeout", as `cmd jobscheduler timeout` does:

| After the stop | Entry |
|---|---|
| 25 ms | `ENQUEUED`, attempts 1, stop reason 3 |
| 106 ms | `RUNNING`, attempts 2, **stop reason -256** |

The work is due already, so WorkManager starts it again in the same process; the start sets the stop reason back (read: `trySetRunning`). The state stayed `ENQUEUED` only in the run in which the network was blocked for the app after the stop. IC-7 asks for the app on the screen, where it is not blocked. The plan's reading would show `RUNNING`, and its rule "**Fail** in any case: another state" would record a failure that is none.

**Amendment, for case (c):**

> Pass: the same `id8` before and after; `run_attempts` higher by one; in the log `BackupWorker: run cancelled` and then a new start of `type=INCOMING` with the next attempt number (its first line can be `waiting for another backup to finish`); no `FAILED`, no `CANCELLED`, no error line. `ENQUEUED` with a stop reason is recorded if a copy happens to catch it. WorkManager starts a run only from `ENQUEUED` (read in 2.12.0, `trySetRunning`), so the higher attempt number under the same id shows that the entry was in that state.

**A ruling is needed:** the story's IC-7 (c) names `ENQUEUED` as the state that is read, and close-out edit X-6 of CR-018 rests on "all three states observed". The orchestrator decides whether this conclusion is enough; X-6 then says "concluded from the attempt number" for this case.

#### B-2. The sentence proposed for limit (10) is untrue at its end and too narrow

**Place:** section 10, and SC-2. Words: "which ends as a cancellation, goes back to `ENQUEUED` and **starts again when Android lets it**".

**Run:** a manual backup and a restore in WorkManager's own foreground service, the clock set six hours ahead, then `onTimeout` for `dataSync`:

- Both were stopped within 8 ms. **Both started again 23 ms after that, in the same process,** as attempt 1, and asked for the foreground again. Nobody asks Android first.
- On 2.9.1 the service has no such method. Android then ends the app 10 s later (read: Android 15, `ActiveServices.onFgsTimeout` and `onFgsCrashTimeout`; `DEFAULT_FGS_CRASH_EXTRA_WAIT_DURATION`). So today's build does not merely ignore the limit; it crashes at it.

**Read in Android 15's source:** the limit applies to apps with targetSdk 35 or higher, on Android 15 and later; its default is 6 hours; the time is counted again from the moment the app was last on the screen; after it is used up, a new foreground request from the background is refused.

**Is it repeated without end?** No (reasoned). The second start is refused the foreground, the app catches that (`WorkerForeground.kt`), and the run goes on as ordinary work from the last recorded message. **[Wrong in part, pass 2: the run does go on, but WorkManager keeps it in its foreground list, so a stop by the system is ignored.]**

**Amendment, the sentence for CR-027. [Wrong in pass 1: "as ordinary work …, which the system can stop". The amended plan has it right; see pass 2, section 2.]**

> (10) A stop by the system does not reach a `MANUAL` run in the foreground: WorkManager ignores it (read in 2.12.0). One stop does: on Android 15 and later Android allows an app a limited time in the foreground service of the kind `dataSync` (six hours by default, counted again from when the app was last on the screen; read in Android 15's source, not observed). When it is used up, WorkManager stops every run in the foreground, a restore and a Skip included. Each ends as a cancellation, goes back to `ENQUEUED` and is started again at once (run in a probe outside the app). If the app is off the screen, Android refuses the foreground to that new start, and the run goes on as ordinary work without its notification, which the system can stop. Otherwise such a run is cancelled only by "Stop" on the screen or by a `REPLACE`.

---

### 3. Shoulds

**S-1. The device step does not show the update over a waiting backup.** Step 2 installs, opens the app and reads the database. It never looks at the system's job list, no backup is waiting when the update comes, and opening the app hides whether backups go on by themselves. My probe says they do; only the device can show it with Android's own job scheduler. Everything below is inside ruling 239 (3): one or two test SMS, the install-over, readings. **Amendment, in place of step 2's first sentence:**

1. Add a helper. U-083's `jobs` does not serve: it searches for `JOB #`, and with a namespace Android 16 prints `JOB androidx.work.systemjobscheduler:…` (read: `JobStatus.printUniqueId`; the pattern was tried on lines made from that source).
   ```bash
   jobs73() { "$ADB" -s $SER shell dumpsys jobscheduler | tr -d '\r' | grep -E "^ *JOB .*$PK/" > "$OW/jobs-$1.txt"; echo "jobs-$1 old=$(grep -cE '^ *JOB #' "$OW/jobs-$1.txt") new=$(grep -c 'JOB androidx.work.systemjobscheduler:' "$OW/jobs-$1.txt")"; }
   ```
2. No backup running. Send one SMS. Repeat `db before` until `INCOMING` is `ENQUEUED`; then `jobs73 before`. Expected: version 20, `old` above 0, `new=0`.
3. **Inside that minute** `install -r`. **Do not open the app.** Not conclusive if `INCOMING` had started before the install.
4. After 10 s `db installed` and `jobs73 installed`. Pass: version 24; one entry each of `REGULAR`, `CONTENT_TRIGGER` and `INCOMING`; `INCOMING` with the `id8` of before, unless it has run since; `old=0`, `new` above 0.
5. Wait three minutes, the app still closed. A `REGULAR` backup starts at once, because the package-replaced event registers it anew, as at every update; `INCOMING` follows at its time. **Pass: the `backedUp=` figures of all runs add up to 1.** 0 is a lost message, 2 a doubled one.
6. Send a second SMS, the app still closed. Pass: an `INCOMING` run backs it up. This shows the content trigger in its new place. Then open the app and go on with step 3.

**S-2. A change that touches every automatic backup is missing from section 2.6: a blocked network now counts as no network.** Read: 2.9.1's `NetworkState` has no field for it; 2.12.0 watches `onBlockedStatusChanged` from Android 11 on; the release notes name it under 2.11.1 and 2.11.2 ("Fix network state constraint from passing while connectivity is blocked on Android 15 and above"). **Run:** a `REGULAR` work that WorkManager had started itself was stopped as soon as the network was reported blocked, went back to `ENQUEUED`, and a new job was registered.
- *For the owner this is mostly a gain:* on 2.9.1 such a run goes on and fails at the server.
- The contract stays true: it names "constraints lost" as a stop. But a "run cancelled" line can now appear where a mail error stood before, and each such stop counts as an attempt (INV-3's known limit).
- **Amendment:** one row in 2.6, one line in the log's "what is not shown", and in step 5 of section 9: a stop with reason 7 (connectivity) followed by a new start is no failure.

**S-3. The additions-only proof has a hole.** `vm_proof.py` reads the `sha256` elements and not what stands inside them. If a file that is already listed arrives with other content, Gradle's writer accepts it and adds the second checksum as `<also-trust>` inside the old entry (read: `DependencyVerifierBuilder`, `alternatives`). **Run:** I added such a line for `activity-1.5.1.aar`, plus one ordinary new component:

```text
configuration block unchanged: True
removed-or-altered entries: 0
added entries: 1          (exit 0)
```

This is the one case the proof exists for, and this machine's cache was filled by other builds too. The file holds no `also-trust` today. **Amendment:** in `proof`, after `vm_proof.py`: `echo "also-trust=$(grep -c 'also-trust' $VM)"`, expected 0; row D6 fires on any other number.

**S-4. In step 6, changing the incoming schedule starts a backup at once.** The setting raises the settings event (`AutoBackupSettings.java:19-24`); `App.rescheduleJobs` cancels `REGULAR` and registers it anew without a delay (`App.java`; run in the probe: next start "now"). If the fifteen SMS are there already, that `REGULAR` run uploads them, and cases (a) and (b) find nothing to do. **Amendment:** "after each change of the schedule wait for the end of the `REGULAR` run (`Worker result SUCCESS`), then send the SMS", before (a) and again before (c).

---

### 4. Coulds and Observations

- **C-1.** F-1's second test counts two "collections under way while the screen is started". Both coroutines also exist while the screen is only created, because `repeatOnLifecycle` waits inside them, so the count shows two coroutines, not two collections. Reword the message. No assertion covers the state block (`viewModel.state`): with `CREATED` there, both tests would pass (reasoned). A second fault, or one line in the log, would say so.
- **C-2.** Three statements can now cite a run. *Going back (2.7, "Read, not run"):* I opened a version 24 database with 2.9.1. It was emptied and set to version 20 without a crash, and the app's own registration then made `REGULAR` and `CONTENT_TRIGGER` anew; a waiting `INCOMING` is lost. *R8 (12.2, "No R8")* and *SC-4:* section 5.
- **C-3.** 12.3 lists the options of `cmd jobscheduler` as general knowledge. `-n` exists for both `run` and `timeout` (read: Android 16, `JobSchedulerShellCommand`).
- **O-1.** If the owner has exempted the app from battery limits, Android may let the service of B-2's second start begin and refuse only `startForeground`. WorkManager logs that and goes on (read: `Api31Impl.startForeground`), but still counts the run as one in the foreground. Six hours of one manual backup or restore are needed first.
- **O-2.** Both repositories are asked in order, Maven Central first, for `androidx.*` too, with no content filter. This is so today and not this story's; each writer pass therefore sends Maven Central requests that can only miss.
- **O-3.** I saw the headings of the contract verification's report after my runs. It reaches B-2's point by reading and grades it lower. My grade follows the common definition: a contract would rely on the sentence.
- **O-4.** The scheduler's comment on 2.9.1 (`logFailedReRegistration`) and the other comments the plan lists stay historical; I found none that a raise makes harmful.

---

### 5. The Ten Areas

| Area | Finding | How known |
|---|---|---|
| **1. Update over scheduled work** | **Holds.** See 5.1 | Run on Android 10 and 15; read in 2.12.0 |
| **2. Shared threads** | **Holds from four threads up.** With two blocked runs a cancel was recorded after 14 ms on four threads. On two threads it took 5.4 s, until one run ended by itself; 2.9.1 needed 28 ms there. A backup that waits for its turn is suspended and holds no thread. SC-4 is right, and ruling 240 (4) stands | Run; `BackupTurn` read. On three threads my runs did not start in time and count for nothing |
| **3. Time limit** | Better than today; **B-2** | Run; Android 15 read |
| **4. Coroutines, R8** | **R8 passes** on C, L and W together: no missing class, 520 classes of the app and the mail library before and after, no kept name lost. The three workers, `OverwritingInputMerger` and `WorkDatabase_Impl` keep their names; `Dispatchers.Main`'s factory is there. Code size 2.49 to 2.66 MB | Run with the build's own R8 and the last build's rules, the raised libraries' rules in place of the old |
| **5. Lifecycle** | Every member that the 8542 classes of the release classpath name in the raised libraries exists there; only generated `R` classes are absent, as today. The mocked activity can fail for the right reason (M-L0); C-1 | Run; plan's M-L0 not repeated |
| **6. preference** | The lookup and the two lines with `required="false"` are as the plan says; no permission or component comes with `androidx.window` | Read in the release source; **not run,** 1.2.1 is not in the cache |
| **7. Password, notification** | No raised library brings Tink or `security-crypto`; both stay at 1.8.0 and 1.1.0, so the stored password is read by the same code. The notification code links against the newer `androidx.core` | Reasoned from the resolved state; link check run with core 1.16.0 |
| **8. Verification file** | **S-3.** The cached Lifecycle files agree with the checksums in their own `.module` files. For WorkManager and coroutines no `.module` file is cached, so nothing could be compared | Run |
| **9. Device step** | **B-1, S-1, S-4** | Run and read |
| **10. Stand-ins** | They hide Room 2.7.0's own behaviour, core 1.12.0's resources [pass 2: 1.13.1 by the amended forecast] and all of `preference` 1.2.1. The full gates of P and W and the device step meet the real ones | Reasoned |

#### 5.1 The update, as it was run

WorkManager 2.9.1 registered the work through the app's own `WorkManagerScheduler`. I then aged the entries: `REGULAR` in its sixth period, `INCOMING` waiting for its second retry, `MANUAL` still `RUNNING`, as after an install in the middle of a run. 2.12.0 opened that file, with the four old jobs in Android's default place.

| Entry | After 2.12.0 has opened it | Android's jobs (Android 15) |
|---|---|---|
| `REGULAR` | same id, next start in 3585 s, as before | cancelled in the old place, once in the new |
| `CONTENT_TRIGGER` | same id, same time | the same |
| `INCOMING` | same id, attempts 2, same time | the same |
| `MANUAL`, interrupted | started again at once, ended `SUCCEEDED` | the same, then removed |

- Then the calls of the package-replaced event: `REGULAR` and `CONTENT_TRIGGER` are cancelled and registered once each, `INCOMING` stays. `REGULAR` is due at once, as after every update today.
- On Android 10 the result was the same, in the one place there is. Android 11 to 13 have no second place either.
- **Can an old job start before the move?** WorkManager puts the move on its serial queue when it is created, before any start of a job can get there (read: `WorkManagerImpl`, `ForceStopRunnable`). A start that comes later finds the same entry, and an entry runs once at a time (`Processor.startWork`).
- **If the package-replaced event were lost,** the schedule would still stand: the table's first state is without it.

---

### 6. Not Verified

- Anything on a device or with Android's real job scheduler. In the probes a stand-in for it kept one list for each namespace.
- Room 2.7.0, sqlite 2.5.x and `androidx.core` 1.12.0 [pass 2: 1.13.1]; preference 1.2.1, core-role 1.1.0 and annotation 1.11.0 in any run; R8 with `androidx.window`.
- The probes used a recording worker in place of `BackupWorker`. That the real worker keeps "one backup at a time" on the new versions rests on the plan's runs of `BackupsWaitTest`, which I did not repeat; nor did I repeat its other suite runs and mutations.
- When Android blocks a background app's network, and for how long: general knowledge; the probe reported it by hand.
- The tools of section 6 except mode `db`, mode `names` and `vm_proof.py`; the decision table; the counts of runs. They belong to the plan review.
- What a fresh clone would lack: SC-3 is ruled, and nothing was resolved here.
- No Gradle was run, no artifact was fetched, no device was used. Read on the web: WorkManager's release notes, Android's sources at the tags of Android 15 and 16, one source file of Gradle 9.4.0 (the build uses 9.9.2).

---

## Phase Completion Report
---
story_id: "U-073"
phase: "plan-gate/expert-depth-check"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-073/expert-depth-check.md"
story_status: "in-progress"
current_build_phase: "plan-gate"
errors: []
notes: "Iteration 2, limited to Amendment A1, plan blob c7c1fbff. No Blocker open. Two Shoulds for the device step: P2-1 the log search bad73 (a corrected function is given and run), P2-2 when step 2 may call a message lost. The plan's author is right about the system's stop after a refused foreground; pass 1 was wrong there."
---
