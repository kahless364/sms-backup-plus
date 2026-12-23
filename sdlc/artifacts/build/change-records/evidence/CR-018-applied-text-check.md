# CR-018 applied-text check

## Re-check after Amendment 1 (2026-12-22)

| Field | Value |
|-------|-------|
| Scope | The record's section "Amendment 1 (2026-12-22)", its 30 edits in five files, the 93 original edits and the 18 close-out edits |
| Compared | `2893e6a0` (`HEAD`) against the working tree. Nothing under `app/src/main` differs between `9d4e48bf` and `HEAD` |
| Method | Read-only, except this report. No Gradle, build, test, device or network. No working-tree file under `app/` or `gradle/` was read |
| Who ran what | The checker had no shell. A delegated agent ran git, the record's scripts and an independent checker from a scratch folder outside the repository, behind the directory guard. The checker read the independent checker's saved output, and took the results of the record's own scripts from the agent's report. The amendment, the story, the exported code and the searches were read by the checker |

Verdict of the re-check: PASS

M-1 and M-2 are closed. The amendment creates no new must-fix item. Four should-fix items remain (T-1 to T-4). None holds the
commit. Line numbers are those of the working tree after the amendment.

### 1. Mechanical

| Check | Result |
|-------|--------|
| Record's extended script | `edits 93 (amended 8) amendment 30 close-out 18 bad 0`, exit 0 |
| Record's first script, mode `head` | `edits 93 close-out 15 bad 0`, exit 0 |
| Independent count of the 30 edits | At `2893e6a0`: old 1, new 0. Working tree: old 0, new 1. No deviation |
| Reconstruction | `2893e6a0` with the 30 edits applied in memory is byte-equal to each of the five files after CRLF normalisation. CNTR-005 and CNTR-006 are unchanged |
| Hunks | 22 hunks without context lines, each mapped to an edit; none unexplained |
| The 93 original edits | Every old text 0 times. 85 new texts occur verbatim; the other eight occur once in the form the amendment gives: C-5 (by C-46), C-30 (C-49), D-17 (D-20), E-1 (E-3), E-2 (E-4), R-1 (R-2, R-3), S-10 (S-23 to S-25), S-11 (S-26). The record gives the number, not the ids |
| Close-out edits | 18. In the record's order, which is also the order in which the stories close, each old text occurs once at its step. Afterwards `Code not yet at v5 (` occurs 0 times in CNTR-004, as U-073's step 1 asks |
| Structure | Frontmatter identical in all five files; no new table mismatch; fences unchanged. One heading changed, C-48. Line endings not mixed: CNTR-004 489 and DES-005 536 CRLF; DES-014 2288, REQ-005 93 and U-073 401 LF |

First changed line of each edit:

| File | Edits and lines |
|------|-----------------|
| CNTR-004 | C-46 `:48`, C-47 `:45`, C-48 `:184`, C-49 `:315` |
| DES-005 | D-19 `:254`, D-20 `:536` |
| DES-014 | E-3 `:63`, E-4 `:1484` |
| REQ-005 | R-2 and R-3 `:93` |
| U-073 | S-19 `:141`, S-20 `:204`, S-21 `:207`, S-22 `:211`, S-23 and S-24 `:212`, S-25 `:213`, S-26 `:227-228`, S-27 and S-28 `:248`, S-29 to S-31 `:265`, S-32 `:268`, S-33 `:283`, S-34 `:285`, S-35 `:286`, S-36 `:340`, S-37 `:369`, S-38 `:392` |

### 2. The must-fix items

| Item | Status |
|------|--------|
| M-1 | **Closed.** CNTR-004 `:45`, `:48` and `:50` now agree with each other and with the code. The port is called by `App`, `BackupBroadcastReceiver`, `BootReceiver`, `BackupTriggerWorker` and `MainViewModel`, and, until U-077, by `SmsBroadcastReceiver`. The settings fragments and `PackageReplacedReceiver` only emit `AutoBackupSettingsChanged`, which `App.java:281-292` handles |
| M-2 | **Closed.** Step 6 (`:265`) allows AC-24's file at W and names AC-9's at L0 |

Every list in story U-073 was read again:

- **New test files:** `:141`, `:191`, `:198`, `:200`, `:204`, `:207`, `:227-228`, `:265`, `:268`, `:283`, `:286` and `:340` agree on
  two files, AC-9's at L0 and AC-24's at W.
- **The four further places** the analyst found (`:141`, `:207`, `:227`, now `:286`) were real gaps and are corrected.
- **Stop rule at C and W:** AC-23 and step 6 agree on the 19 tests of U-074.
- **Device criteria:** `:204`, `:276`, `:277`, `:285` and `:369` agree. SC-9 (`:135`) does not: T-2.

### 3. The should-fix items

| Item | Status |
|------|--------|
| S-1, S-2, S-5, S-6 | **Closed** as asked (C-48, C-49, D-19, E-3) |
| S-3 | **Closed** by X-7, X-8 and X-9. Each new text is what U-077 and U-083 will make true (U-083, P-5, for the javadoc) |
| S-4, S-13 | **Closed. "History" is the right reading of all three.** `:110-115` says each call site "must be migrated" and defers its check to planning. `:333-342` contrasts what the receiver "currently constructs" with what it does "instead": the migration. `:528-530` lists items "deferred to implementation planning". None describes the code after the cutover, and D-20 (`:536`) says so where a reader looks. The section's rule that the public contract may not drift is not weakened, because CNTR-005 carries it |
| S-7 | **Closed.** DES-014 `:1484` names U-083. REQ-005 `:93` names U-081 and U-083, each at its own sentence |
| S-8 | **Closed.** `:211` and `:248` agree with `BackupWorker.kt:125-128` and `RestoreWorker.kt:148`: only `MANUAL`, `SKIP` and a restore ask for the foreground |
| S-9, IC-7 (b) | **Closed, with T-1.** The way is right by the code: `StatusPreference.onBackup()` (`:265-290`) sends a new request until the repository's state is a running backup, and the worker reports its first state only after the fetch. A press that comes too early, before the worker runs, is caught as well: WorkManager's line "was cancelled" is then missing, which counts as not conclusive. A confirmation dialog is covered |
| S-9, IC-8 (a) | **Closed.** The first part has its own rule |
| S-10 | **Acceptable.** A frontmatter value cannot hold the sentence. "Alignment audit" (`:392`) is where the audit is described, and the sentence names the value it limits. It agrees with ruling 125 |
| S-11 | **Closed.** Status, Fix Order, Execution, Commit Traceability and "Applied 2026-12-22" are up to date. The amendment's commit row waits for the orchestrator |
| S-12 | **Closed.** Record 35 is in the appendix (`:2777`), with rulings 122 to 126. Ruling 123 agrees with the record's five answers |

### 4. New contradictions

Searched in the five files: the settings event and who raises it, `cancelWaitingAutomatic`, the new test files and increments,
the foreground, the device criteria and PO-3, and the history notes. No untouched sentence of the contract, the designs or the
requirement disagrees with the amendment. In story U-073 one does (T-2), and one new sentence claims too much (T-1).

### 5. Remaining should-fix items

- **T-1.** U-073 `:212` (S-24): "no other way lies inside the authorisation" is too absolute. BUG-035, item 1, describes another
  way that needs no third-party setting: opening the main activity with its permissions extra (`adb shell am start`), which
  starts a manual backup and, in the bug's words, "replaces a manual backup that is already running". It does not depend on
  pressing within a short window. Replace the bracket with: "(the broadcast needs the third-party setting, which is PO-3; the
  orchestrator may use the way of BUG-035, item 1, instead, if that bug is still open)". The way was read, not run.
- **T-2.** U-073 `:135` (SC-9) says "Each device criterion is split in two", while `:369` says IC-7 and IC-8 have no PO-3 part.
  Change it to "Each of the device criteria IC-3 to IC-6 is split in two".
- **T-3.** The record has no check that works during the close-outs. The extended script "expects the state before the first
  close-out edit". The bullet at `:2348` still sends the reader to mode `closeout` of the first script, which reads the
  superseded X-5a and does not know X-7 to X-9. Say so there, or let the new script print the counts of the 18 edits.
- **T-4.** The record's disposition of S-12 (`:1782`) says the orchestrator "writes Record 35 with rulings 122 to 125". It is
  written, with rulings 122 to 126.

### 6. Not checked

- WorkManager's behaviour, and whether the second press can be made in time on the emulator: read, not observed.
- The way of T-1 on a device, or whether it works while the app is already open.
- The plans of U-076, U-077 and U-083 against X-7 to X-9, beyond the stories' own words.
- The delegated agent's runs were not repeated.

---

## First check (2026-12-22)

| Field | Value |
|-------|-------|
| Record | `sdlc/artifacts/build/change-records/CR-018-cntr-004-v5-cancellation-waiting-backups-retry-cap.md` (approved) |
| Files checked | CNTR-MODERNIZATION-004, -005, -006; DES-MODERNIZATION-005, -014; REQ-MODERNIZATION-005; story U-073 (the seven files of the record) |
| Compared | `9d4e48bf` against the working tree. The applied text was committed during the check as `2893e6a0` (parent `42595c2b`, which touches none of the seven files). The diff `9d4e48bf..2893e6a0` of the seven files is identical to the one checked |
| Code read (at `9d4e48bf`, `git show`) | `service/WorkerCancellation.kt`, `BackupWorker.kt`, `RestoreWorker.kt`, `WorkManagerCancelCollector.kt`, `WorkerForeground.kt`; `scheduler/WorkManagerScheduler.kt`, `BackupScheduler.java`, `SchedulerState.java`; `worker/BackupTriggerWorker.kt`; `receiver/BootReceiver.java`, `BackupBroadcastReceiver.java`, `PackageReplacedReceiver.java`; `App.java`; `activity/MainViewModel.kt`; every publisher of a `SyncEvent` (`git grep`) |
| Other sources read | Decision appendix (Record 26; rulings 77, 82, 87, 93, 119); `U-074/contract-verification.md`; stories U-081 and U-083; BUG-030 (search hits), BUG-032 and BUG-033 (search hits); the sprint plan, Revision 4; U-074's and U-076's plans (headings and search hits) |
| Date | 2026-12-22 |
| Method | Read-only, except this report. No Gradle, test, device or network. No working-tree file under `app/` was read |
| Who ran what | The checker had no shell. A delegated agent ran the git commands and scripts of section 1 and exported the committed code to a scratch folder outside the repository, behind the directory guard. The checker read those outputs, and did sections 2 to 6 by reading and searching |

Verdict: FAIL

The application itself is clean. All 93 edits are in the files word for word, and nothing else changed. The three rulings
(cancellation, waiting backups, retry cap) are carried faithfully, and the K-list covers every contract statement about
U-076, U-077, U-081 and U-083 that is not yet true.

The verdict is FAIL because of two sentences:

- **M-1:** contract `:48` (new text, C-5) says that every component of the Consumers row uses `BackupScheduler`. Two of them
  do not, and the caller note two lines below (C-6) says who does.
- **M-2:** story U-073 `:264` (Verification step 6, not edited) does not allow AC-24's new test file in increment W, where
  AC-24 requires it to be written. A correct build would fail that step.

Both are text corrections of one passage. There are 13 should-fix items (S-1 to S-13); S-11 to S-13 are for the
orchestrator. Line numbers are those of the applied text.

---

## 1. Mechanical check

### 1.1 The edits

| Check | Result |
|-------|--------|
| Record's own script (read first; it only reads), mode `head` | `edits 93 close-out 15 bad 0`, exit 0 |
| Record's own script, mode `applied` | `edits 93 close-out 15 bad 0`, exit 0 |
| Independent parser | 108 headers, 93 edits and 15 close-out edits, no duplicate id |
| Independent count per edit | Before: old 1, new 0. After: old 0, new 1. All 93; 0 deviations |
| Reconstruction | All 93 edits applied in order, in memory, to the text at `9d4e48bf`: byte-equal to each applied file after CRLF normalisation (63719, 17076, 23225, 51406, 185779, 6365 and 110661 bytes) |
| Hunks | 83 hunks without context lines, each mapped to an edit; no hunk without an edit, no edit without a hunk |

Where each new text starts. Many blocks begin with unchanged context.

| File | Edits | Lines, in order |
|------|-------|-----------------|
| CNTR-004 | C-0 to C-9 | 15, 26, 34, 44, 45, 48, 50, 60, 66, 70 |
| CNTR-004 | C-10 to C-19 | 77, 81, 85, 92, 97, 109, 115, 128, 134, 188 |
| CNTR-004 | C-20 to C-29 | 195, 219, 251, 286, 293, 299, 299, 302, 308, 311 |
| CNTR-004 | C-30 to C-39 | 313, 317, 333, 342, 343, 347, 352, 352, 353, 355 |
| CNTR-004 | C-40 to C-45 | 434, 476, 484, 485, 486, 488 |
| CNTR-005 | B-0, B-1 | 8, 215 |
| CNTR-006 | N-0, N-1 | 8, 45 |
| DES-005 | D-0 to D-9 | 17, 95, 99, 287, 291, 382, 384, 423, 447, 450 |
| DES-005 | D-10 to D-18 | 451, 454, 464, 468, 472, 493, 513, 533, 300 |
| DES-014 | E-0 to E-2 | 35, 60, 1481 |
| REQ-005 | R-0, R-1 | 19, 91 |
| U-073 | S-0 to S-9 | 20, 37, 46, 63, 130, 132, 189, 191, 198, 198 |
| U-073 | S-10 to S-18 | 211, 227, 247, 259, 259, 275, 311, 357, 378 |

### 1.2 Structure

| File | Lines before, after | Line endings after | Fences | Headings |
|------|---------------------|--------------------|--------|----------|
| CNTR-004 | 461, 489 | 489 CRLF, 0 bare LF | 22, 22 | 19, unchanged |
| CNTR-005 | 278, 282 | 282 CRLF, 0 bare LF | 14, 14 | 12, unchanged |
| CNTR-006 | 410, 411 | 411 CRLF, 0 bare LF | 12, 12 | 13, unchanged |
| DES-005 | 517, 535 | 535 CRLF, 0 bare LF | 4, 4 | 35, unchanged |
| DES-014 | 2281, 2287 | 0 CRLF, 2287 LF | 4, 4 | 59, unchanged |
| REQ-005 | 90, 93 | 0 CRLF, 93 LF | 0, 0 | 7, unchanged |
| U-073 | 354, 400 | 0 CRLF, 400 LF | 0, 0 | 21, unchanged |

- `git diff --stat`: 7 files, 185 insertions, 79 deletions.
- Frontmatter loads as YAML in all seven. `id`, `status` and `artifact_type` are unchanged. `change_records` gains `CR-018`;
  U-073 also gains entries in `dependencies` and `related_items`.
- Tables: no new column mismatch. DES-014 `:1945-1947` has three that are older than the record.
- No absolute path or e-mail address in the diff.

### 1.3 Close-out edits

- The old text of 14 of the 15 occurs once. X-5b's occurs 0 times, as the record says.
- Applied in order in memory, each old text occurs once at its step. X-5b's appears directly after X-5a and not before.
- The new texts of X-1b and X-5b already count 1, because each is part of its own old text. This is not a deviation.

---

## 2. Truth against the code

| Version-5 statement | Code | Status |
|---------------------|------|--------|
| `:356` The job's state decides; a cancelled run throws and returns no `Result`; one warning for another exception | `WorkerCancellation.kt:45-54`; first statement of the catches at `BackupWorker.kt:173`, `RestoreWorker.kt:199`, `:274`, `:351`, `:437`, `WorkManagerCancelCollector.kt:54` | **True.** An inner restore catch throws the job's own cancellation, so the outer catch writes no second warning |
| `:356` Broad catches: `Exception`; in a restore also `IllegalStateException`; typed `SecurityException` in a backup only | `BackupWorker.kt:223`, `:288`; `RestoreWorker.kt` has no `SecurityException` catch | **True** |
| `:356` A `CancellationException` while the job is active is a failure | `WorkerCancellation.kt:47` returns; the caller returns `failure()` | **True** |
| `:357` What WorkManager records | Library; not in the repository | Agrees with U-074's gate; marked "read in the library, not observed" |
| `:358`, `:131`, `:287` Known gap | `WorkManagerScheduler.kt:448-450`; `SchedulerState.java:30-43`; `MainViewModel.kt:245-305` | **True** |
| `:63-128` Return types | `BackupScheduler.java:55-183` | **True** |
| `:116-119`, `:195` `cancelAll()` and `cancelRegular()` stop a running regular backup and do not touch `INCOMING` | `WorkManagerScheduler.kt:403-413` | **True**; "the switch-off does not use it" is in K-4 |
| `:188-193` Names, policies, constraints | `WorkManagerScheduler.kt:145-153`, `:182-197`, `:224-246`, `:309-316`, `:350-357`, `:385-392` | **True**; the `REGULAR` row's boot and "Never" parts are in K-1 |
| `:44`, `:293`, `:333`, `:476` No `LegacyScheduler` or `CompositeScheduler` | Comments only | **True** |
| `:50` Caller note | `App.java:374-382`; `BackupBroadcastReceiver.java:54`; `BootReceiver.java:33`; `BackupTriggerWorker.kt:68`; `MainViewModel.kt:143`, `:179`; `SmsBroadcastReceiver.java:60` | **True** |
| `:48` "each uses the Hilt-provided `BackupScheduler`" | `PackageReplacedReceiver.java:24` and the settings fragments only emit an event | **False: M-1** |
| `:344` What emits the settings event | `SMSBackupPreferenceFragment.java:45` (on a change by the user), `AdvancedSettings.java:205`, `PackageReplacedReceiver.java:24`; nothing at process start or in `MainActivity` | **True** |
| `:344` limit 3, disconnecting the account | `MainSettings.java:80-85`: `setChecked(false)`, no event | **True**; "each start ends at once" is in K-4 |
| `:299`, `:352`, `:357` The cap at the retry | `BackupWorker.kt:133-142`, `RestoreWorker.kt:151-158`; plain retries at `:171`, `:287`, `:197`, `:272` | **Not yet true; K-3** |
| `:120-122`, `:195`, `:344`, `:347` Rule 4b and the operation | No such operation; no check of the setting in `doWork` | **Not yet true; K-4** |
| `:66-91`, `:342-343` The regular schedule and the boot path | `WorkManagerScheduler.kt:180`, `:273-281` | **Not yet true; K-1** |
| `:302` The receiver | Class, manifest entry and toggle still there | **Named in K-2** |
| `:486` The javadoc names ten operations | `BackupScheduler.java:36` | **True** |
| CNTR-006 `:45` Who publishes one-shot events | 19 call sites: `Dialogs`, `StatusPreference`, `MainActivity`, the settings fragments, the sign-in flow, `PackageReplacedReceiver` | **True** |
| CNTR-005 `:216-219` | Nobody observes a `BROADCAST_INTENT` run; BUG-032 item 4 is open (its Q-2) | **True** |
| DES-005 `:386` The tests of U-074 | Commit `fa01fd7a` adds 19 `@Test` in the four classes named | **True** |

---

## 3. Consistency inside and across the documents

Searched: the seven files, and all contracts, designs and requirements, for cancellation and failure, the cap and backoff,
auto backup, the version, the policies, and the broadcast path.

| Hit | Disposition |
|-----|-------------|
| CNTR-004 `:48` against `:45` and `:50` | **M-1** |
| CNTR-004 `:184`, heading "(v4)" | **S-1** |
| CNTR-004 `:134`, `:308`, `:333` name `cancelWaitingAutomatic()` as existing | **S-2** (K-4's list) |
| CNTR-004 `:50`, `:486` after U-083 closes | **S-3** (no close-out edit) |
| CNTR-004 `:43`, `:302` (S1 sentences), `:309`, `:320-328`, `:394-401`, `:479` | True, history, or in "Not edited" with a reason that holds |
| CNTR-004 `:342` (`cancelAll()` at boot with auto backup off) against Rule 4b | No conflict: Rule 4b covers the settings event, and U-083 keeps the boot path |
| CNTR-004 `:355` "emits `SchedulerState.Cancelled`" | Covered by `:358` |
| DES-005 `:110-115`, `:333-341`, `:527-529` | **S-4** |
| DES-005 `:253-254` "progress surfaced via … `SchedulerState` flow" | **S-5** |
| DES-005 `:143-158`, `:262-263`, `:368`, `:411-416`, `:437-438`, `:479-485` | In "Not edited"; D-17 (`:535`) says both classes are gone |
| DES-014 `:63` | **S-6** |
| DES-014 `:1482-1484`; REQ-005 `:93` | **S-7** |
| DES-014 `:1373-1374`, `:1495` | In "Not edited"; the reason holds. The broadcast runs are started by the procedure |
| DES-014 `:1298`, `:1836-1842`, `:2182` | History by the design's top note |
| DES-003, DES-007 `:325`, DES-012 `:430-446`, `:824-838`, `:996` | Completed designs |
| CNTR-006 `:299-301`, `:356` | In "Not edited"; another contract's matter |
| CNTR-005 `:29-31`, `:199`, `:268-271` | Agree with Rule 4b and the name table |
| REQ-003, REQ-012, REQ-016, REQ-017 AC-11, the epics | No contradiction |
| REQ-020 `:94` "exists only when auto backup is on" | Observation N-3 |

The record's own searches after applying hold: "Code not yet at v4" stands in CNTR-004 only at `:311` and `:320`;
`CompositeScheduler` and `LegacyScheduler` only at `:44` and `:293`; `Flow<`, "capping retry scheduling" and "Draft; not
finalized" nowhere in CNTR-004.

---

## 4. The rulings

| Subject | Source | Result |
|---------|--------|--------|
| Switching auto backup off | Record 26, PO-D; rulings 82, 87, 119 | **Carried.** Waiting is cancelled, running finishes, a broadcast backup is not automatic. The rule that a run started while the setting is off ends at once goes beyond the owner's words. It comes from U-083's hand-over and is what keeps the decision true after a retry |
| Rule 4b against U-083 | Hand-over items 1 to 5 | **Word for word**, plus a definition of "switched off" and three limits, each in the story or the code. It promises no more than U-083 builds |
| Cancellation | U-074 gate, section 3 | **Carried.** The six departures listed in E-2 are each justified: the catches (code), `SecurityException` (code), the defect sentence (ruling 93), the accepted limit (ruling 119), "any other run" (`MainViewModel`), "not observed on a device" (U-074) |
| Retry cap | U-081's hand-over; BUG-030, Contract impact | **Word for word** in all four places |
| Two conditions | Ruling 87 | **Carried** (`:70-72`, `:85-91`, `:188`, `:220`, `:342`, `:434`) |

---

## 5. Story U-073

- **Dependencies:** they agree with Revision 4. The order in SC-5a is the plan's, word for word. The plan's own row names
  fewer stories "(order)"; the rest are met through U-084 and sprint 024.
- **AC-23, AC-24, IC-7, IC-8:** each names its evidence file, has pass conditions and a "not conclusive" rule, and requires
  no device setting, permission or standby-bucket command. IC-7 (b) and IC-8 (a) have one gap each (S-9).
- **Contract version:** v5 everywhere it is named (`:247`, `:357`).
- **Contradictions left:** **M-2**, and S-8.

---

## 6. Findings

### M-1 (must-fix): the Consumers line claims that every component uses the port

- **File, line:** `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md:48` (C-5).
- **Present text:** "**Consumers:** the components of the Consumers row. None constructs `BackupJobs` any more; each uses the
  Hilt-provided `BackupScheduler` (DES-008), by injection or, in the receivers, through `App.getScheduler(context)`."
- **Why it is wrong:** the row (`:45`) names the package-replaced receiver and the settings UI. Neither has the port: both
  only emit `AutoBackupSettingsChanged`, as C-4 itself says in the same row. The caller note (`:50`) lists the callers and
  names neither. No K-item or close-out edit covers it.
- **Replacement:** "**Consumers:** the components of the Consumers row. None constructs `BackupJobs` any more. Those that call
  the port (caller note below) use the Hilt-provided `BackupScheduler` (DES-008), by injection or, in the receivers, through
  `App.getScheduler(context)`. The settings UI and the package-replaced receiver only raise the settings event, which `App`
  handles."
- **With it:** the last cell of `:45` has the same flaw in older text ("Resolve the **injected** `BackupScheduler` … and call
  its operations"). Insert at its start: "Except the settings UI and the package-replaced receiver, which only raise the
  settings event:".
- **How found:** reading `:45`, `:48` and `:50` together, then `PackageReplacedReceiver.java` and the list of emitters.

### M-2 (must-fix): Verification step 6 of U-073 rejects the test file AC-24 requires

- **File, line:** `sdlc/artifacts/build/sprints/sprint-025/U-073-runtime-libraries-latest-stable.md:264`.
- **Present text:** "`git show <commit> --stat` lists only the allowed files of that increment: … W: `app/build.gradle` (the
  two dependency lines and the two comment version tokens), `app/src/main/AndroidManifest.xml` (the one comment line) and
  `gradle/verification-metadata.xml`".
- **Why it is wrong:** AC-24 (`:200`) says "The test is one new class, written inside increment W", and AC-21 allows one
  commit per increment. S-8 and S-11 corrected AC-22 and the Affected Code table, but not this step.
- **Replacement of the W part:** "W: `app/build.gradle` (the two dependency lines and the two comment version tokens),
  `app/src/main/AndroidManifest.xml` (the one comment line), `gradle/verification-metadata.xml` and the new test file of
  AC-24 (absent if AC-24's probe shows that the test cannot be built)".
- **How found:** following AC-24's file through every list of allowed files in the story.

### Should-fix: the applied documents (for an amendment)

- **S-1.** CNTR-004 `:184`: "### Unique work names and policies (v4)" now holds a v5 row text (C-19) and a v5 paragraph
  (C-20). Change "(v4)" to "(v4, v5)".
- **S-2.** CNTR-004 `:315`, K-4's "Affected here" omits three places that name the operation as existing: the surface
  provenance sentence (`:134`), "Current version" (`:308`) and Backward compatibility (`:333`). Add them.
- **S-3.** CNTR-004 `:50` and `:486` become stale when U-083 closes: `App`'s calls then include `cancelWaitingAutomatic`, and
  the javadoc names eleven operations. `:50` also says "until story U-077 deletes it". Add close-out edits for U-077 and
  U-083 to the record.
- **S-4.** DES-005 `:110-115` "the only constructor call sites of `BackupJobs` are …" is the twin of the note C-6 corrected
  in the contract; `:333-341` ("currently constructs `new BackupJobs(context)`") and `:527-529` are of the same kind. None is
  edited or listed under "Not edited". Add to D-17's paragraph (`:535`): "The caller notes on `BackupJobs`, the text of
  'Public broadcast contract preservation' and the open verification items describe the state before the cutover; the
  current callers are in the contract's caller note."
- **S-5.** DES-005 `:253-254` "with progress surfaced via WorkManager `WorkInfo` → `SchedulerState` flow" contradicts the
  recorded gap. Append "(target; today through `MainViewModel` only, see Observability validation, CR-018)".
- **S-6.** DES-014 `:63` quotes "The scheduler contract" in story S4. The phrase occurs nowhere else in the design. Replace
  with: "Where story S4 relies on CNTR-MODERNIZATION-004, v5 is meant."
- **S-7.** Two sentences state behaviour that is not built and name no story: DES-014 `:1482-1484` (the auto-backup check)
  and REQ-005 `:93` ("no start is refused"; "switching auto backup off cancels"). They cite the clauses that K-3 and K-4
  cover, so this is not a must-fix. Add "(from story U-083)", and "(from stories U-081 and U-083)".
- **S-8.** U-073, sentences the edits overtook:
  - `:204` "The one new class is a test class (IC-2)", `:282` "one new Robolectric test", `:339` "one new test class": there
    are two;
  - `:204`, `:284` and `:368` name IC-3 to IC-6 as the device criteria: add IC-7 and IC-8;
  - `:211` and `:247`: a scheduled run in IC-6 no longer starts in the foreground (U-075), so "the foreground worker starts
    with `FOREGROUND_SERVICE_TYPE_DATA_SYNC`" holds for the manual backup and the restore only.
- **S-9.** U-073, two gaps in the device criteria:
  - IC-7 (b) (`:212`) does not say how new work is started under the same name while a run is active. On the screen the
    button then cancels, and the broadcast needs the third-party setting, which is PO-3 (IC-4). Name the way, or add "no way
    inside the authorisation" to "Not conclusive".
  - IC-8 (a) (`:213`) has no "not conclusive" rule for its first part. Add: "the two copies of the database do not agree".
- **S-10.** U-073 `:99` still says `alignment_audit: passed`, but that audit predates four new criteria. Re-audit the changed
  criteria before planning, or record why it is not needed.

### Should-fix: the record itself (for the orchestrator)

- **S-11.** Stale passages next to "Applied 2026-12-22" (`:2097`):
  - `:47`, Status: "Not approved, nothing applied";
  - `:1802-1806`, Fix Order: approval and steps 2 to 5 unticked;
  - `:2026` "None yet. The record is not approved." and `:2030` "To be added by the applier.";
  - `:2036`, Commit Traceability is empty; the commit is `2893e6a0`;
  - `:2099-2100` "Nothing was committed or staged" was overtaken by that commit.
- **S-12.** The record cites "ruling 123, Record 35" (for example `:47`, `:1770`), but the decision appendix ends with Record
  34 and ruling 121. Write Record 35, or the source of Q-1 to Q-5 cannot be checked.
- **S-13.** "Not edited, on purpose" (`:1745`) does not list DES-005's caller note and broadcast section (S-4). Add them, or
  apply S-4.

---

## 7. Observations (no action required)

- **N-1.** K-3 (`:314`) says "before any work". A restore and a manual backup ask for the foreground first. The check also
  lets attempt 64 through, because the shift overflows (U-081, AC-1). Both disappear with U-081.
- **N-2.** `:358` does not say that `MainViewModel` maps the state only while it is alive (U-074's gate says so).
- **N-3.** REQ-020 `:94` says the content trigger exists only when auto backup is on. After the account is disconnected it
  stays registered (Rule 4b, limit 3; BUG-033). This is a dated fact table.
- **N-4.** CNTR-005 `:107-109`, `:264` ("today `new BackupJobs(context)`", "CNTR-MODERNIZATION-005-scheduler") are older than
  this record. For the next revision of that contract.

---

## Could not verify

- **Library behaviour:** what WorkManager records after a cancel, a `REPLACE` or a stop; the conditions of `UPDATE`; the 5 h
  limit. Compared with the reports of U-074, U-076, U-083 and BUG-030 only.
- **`setChecked` in the preference library** calls no change listener (limit 3). Taken from U-083.
- **Section 1** was run by the delegated agent; the checker read its saved outputs and did not repeat the runs.
- **Read in part only:** U-074's and U-076's plans, BUG-030, BUG-032, BUG-033, and the other designs and requirements (search
  hits).
- **Nothing was built, tested or observed on a device.**

---

## Rework

1. Amend CR-018 with M-1 and M-2 and apply them. S-1 to S-9 fit the same amendment.
2. The orchestrator settles S-10 to S-13.
3. Re-check the amended passages only, plus the close-out edits' old texts. No replacement proposed here touches one, except
   S-2, which changes K-4 and therefore the old text of X-5a.
