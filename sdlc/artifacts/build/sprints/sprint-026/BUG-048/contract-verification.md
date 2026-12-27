---
artifact_type: gate-result
gate: contract-verification
gate_id: "contract-verification"
checkpoint: plan-gate
story_id: "BUG-048"
verdict: PASS
severity: blocking
iteration: 2
agent: "Solution Architect (separate instance)"
timestamp: "2026-12-27T14:52:27Z"
artifact_reviewed: "sdlc/artifacts/build/sprints/sprint-026/BUG-048/plan.md (uncommitted, blob c59398e3d9ce2c3daa4b39ec9e3b0270ac88a980)"
base_commit: "23431bf9"
contracts_checked:
  - CNTR-MODERNIZATION-003 (version 1 with CR-028 and CR-029, blob 2dba3e03; the change since iteration 1 in full)
  - CNTR-MODERNIZATION-004 (version 9; Rules 4, 4a, 4b, 7, 9; searched for the screen's state)
  - CNTR-MODERNIZATION-005 (version 1 with CR-029, blob 3f63ca50)
  - CNTR-MODERNIZATION-006 (version 1, blob a89a49cf, and its text after the close, blob c3b95acf)
designs_checked:
  - DES-MODERNIZATION-004 (blob 29b0a618, unchanged since iteration 1)
  - DES-MODERNIZATION-005, -007, -012 (searched for the screen's state and its publishers)
change_records_checked:
  - CR-029 (implemented, Part 2 pending; this gate is its review; all 17 edits)
  - CR-028 (unchanged since iteration 1)
blockers: 0
recommendations: 4
---

# Gate Report: contract-verification (BUG-048), iteration 2

## Verdict: PASS

**The Blocker of iteration 1 is cured, and CR-029 is right in all 17 edits.** After the build and the close, no sentence that CR-028 or CR-029 wrote is untrue. The plan breaks no contract rule.

**Four small points are open; none has to be settled before the build.** Two are words for the hand edit of CNTR-MODERNIZATION-006 at the close (S-6, S-7), one is a note for BUG-042 (C-4), one corrects two statements in the plan about a rotation (C-6).

**I made an error in iteration 1.** I called it true that the status row shows the published `BackupState()` as idle, and my words for CNTR-MODERNIZATION-006 said the same. The row passes over it (`StatusPreference.java:236`; `BackupType.java:37-39`). The depth check found it (M-1). The plan and Z-5 have it right: type `MANUAL`.

**How checked.** Contracts, CR-029, the plan and the code were read at `23431bf9`. The script of CR-029 was taken out of the record and run on copies outside the repository. Of `androidx.preference` 1.2.1 one method was read in the compiled class (C-6). **Nothing was compiled or tested; statements about behaviour are by reading.**

`C3` to `C6` = CNTR-MODERNIZATION-003 to -006. `…` = `app/src/main/java/com/zegoggles/smssync`.

## 1. The first round, finding by finding

| Finding | State |
|---|---|
| **B-1** (Blocker): with a settings event in the same start the id is not kept | **cured** by A-7. The plan has it in section 10 |
| S-1: "no later start migrates it" is true beside the marker only | cured by A-5 |
| S-2: the app's start reads the mark too | cured by A-2 |
| S-3: the test double follows three rules not | cured by A-4 |
| S-4: `close` of CR-028 stops at the changed blob | cured: CR-029 has its own `close`; the plan names it (section 10) |
| S-5: `C5` says that a broadcast always enqueues | cured by A-11 |
| C-1: a mark left after step 4 | cured by A-8 |
| C-2, C-3: comments in N-1, `MainViewModel.kt`, `CredentialMigrationGate.java` | cured in the plan (N-1, E-6, E-4) |
| **C-4**: `clear()` throws while a readable entry is left | **open**: neither the plan, nor the bug record, nor BUG-042 has it. Section 3 |
| C-5: a mark can come from another phone | cured by A-6 |

## 2. CR-029, edit by edit

**The script, on copies:** `applied` gave `bad 0`; `close` gave `bad 0` and the blobs `14d0a899…` (`C3`) and `c3b95acf…` (`C6`), as the record says; `closed` gave `bad 0`. In the repository the commit changed `C3`, `C5` and the record only.

| Edit | Against code and plan | Result |
|---|---|---|
| A-1, A-3, A-9, A-10: front matter, version line, notes | match the other edits | right |
| A-2: readers of the mark | `WorkManagerScheduler`, `MainViewModel`; N-1 through E-5 | right |
| A-4: the double | `InMemorySecretStore` lets an old value win, does not tidy up, has no mark | right |
| A-5: a leftover the store lacks | E-1: beside the marker it stays; without it the migration takes it | right |
| A-6: the mark after a cloud backup | the descriptor does not leave `credentials_meta` out; `removeTheMark()` does not ask where a mark is from | right |
| A-7: registration with a settings event | `App.rescheduleJobs()` cancels both first if auto backup is on; the step registers with `UPDATE` | right in both orders |
| A-8: crash table | E-1, the branch with the marker | right |
| A-11: `C5`, a broadcast while the mark is set | `scheduleImmediate()` returns before it enqueues; the receiver gets no answer and tells its sender nothing | right, today and after the build |
| Z-1, Z-2: the note of open code goes | E-1 and N-1 cure all three points of the note | right after the build |
| Z-3: "not finalized" goes | `C3` says `approved` in its first commit (`09e553dd`, 2026-06-02) | right |
| Z-4, Z-6: front matter and version line of `C6` | no type, field, signature or value changes | right |
| Z-5: who publishes a state | below | right |

**Version 1, in place, for all three: right.** No signature, key, type or value changes.

**Z-5, clause by clause.**

- *"by two components":* `emitState` is called in seven places, all in `MainViewModel` (`:110`, `:134`, `:152`, `:170`, `:190`, `:209`, `:233`), and after the build in `CredentialStoreStart`. True.
- *"an error if none was started":* `:152`, `:190`. True.
- *"replaces the encryption error, and no other state":* N-1 asks for `EncryptionDegradedException` first. True.
- *"`INITIAL` and the type `MANUAL`. Not `BackupState()`":* the filter at `StatusPreference.java:236` returns for a background type unless the state is `ERROR`; `UNKNOWN` counts as background. True. The type does no harm elsewhere: `MainActivity.onBackupStateChanged` acts on `MANUAL` only with a permission error.
- *"The workers publish no state here":* true. They publish no event here either (searched).

**The author's own words: right in every place.** A-2: the start also runs the migration, so "and nothing else" would have been wrong. A-11: that the next start ends the refusal is untrue until BUG-048 is in, and `C5` has no note of open code. A-4, A-6, A-7 and Z-3 lose nothing. Z-5 corrects my error.

**Does another sentence contradict Z-5?** Searched in all contracts and in DES-MODERNIZATION-005, -007 and -012 for the idle state, `INITIAL`, `BackupState()`, the background types and publishers.

| Place | Result |
|---|---|
| **`C6:47`, the start of the same cell:** the producer is `BackupWorker`/`RestoreWorker` "once MU-005 lands" | **contradicts the last sentence of Z-5: S-6** |
| `C6:84`, Rule 2 (`:302-305`): seeded with `BackupState()` | no contradiction: it speaks of the seed. The row shows idle by itself when it is bound |
| `C6:163`: `BackupState()` has the type `UNKNOWN` | agrees |
| `C6:182`: `BackupWorker` "publishes a progress state", `MainViewModel` maps it | agrees: that is WorkManager's progress |
| `C6`, Rule 4: emission "may" occur in a worker; the example at `:377-393` | a permission and an illustration; S-6 covers them |
| `C4:157-167`: `isBackground()` is false for `MANUAL` and `SKIP` only | agrees |
| DES-MODERNIZATION-007, `:274`: the workers "will publish state" | a design from before the work; DES-MODERNIZATION-012, `:945`, says that they never do |

## 3. Open

**S-6 (Should). `C6:47` after the close names the workers as publishers at its start and denies it at its end.** The start was untrue before this story; so this is no Blocker. But the close would put both into one cell. *Expected words,* in place of "The workers publish no state here.":

~~~text
The workers, which this row names first as the design meant it, publish neither a state nor an event here: they report to WorkManager, and `MainViewModel` maps the report.
~~~

**S-7 (Should). The last note of `C6` has no words yet.** Ruling 259 (1) and the plan (section 10, point 2) order the edit without a text. *Expected words,* in place of the whole note in italics:

~~~text
*Body authored against verified source and DES-MODERNIZATION-007; frontmatter left Artifact-Librarian-owned and unmodified. This contract is approved, as its frontmatter says; the words "Draft — not finalized" that stood here were wrong (CR-029, ruling 259).*
~~~

Both edits are made by hand in one step, **after** `close` and `closed`: either one changes the blob that the script compares. CR-029 itself does not have to change.

**C-4 (Could, from iteration 1). To BUG-042, item 2,** with the addendum the plan already has for it. *Expected words:*

~~~text
`SecretStore.clear()` throws while a readable old entry stands in `credentials.xml`: the library decrypts the name of every entry (security-crypto 1.1.0, read in the compiled classes). BUG-048 leaves such an entry if the store does not hold its secret. Nothing calls `clear()` today; whoever clears the file for item 2 must remove the readable entries first, or the file itself.
~~~

**C-6 (Could). R7 and the row "Status row after a rotation" (`plan.md:87`, `:1310`) describe something the app does not do.** They say that the status row first draws a saved picture. The library saves the state of a preference only if it has a key (`Preference.dispatchSaveInstanceState`, first instruction: `hasKey()`). The status row has none (`app/src/main/res/xml/preferences.xml:4-13`; no `setKey` in the app). So after a rotation the row starts at idle and then draws the current state. The planner's probe can only have shown the picture by handing it over itself (inferred). *Consequences:*

- R7 is no new risk: a text about a missing permission is lost at every rotation already today.
- The type `MANUAL` is still needed, for the row that is on the screen while the step runs.
- No code, test, fault or contract sentence depends on it.

*Expected words for R7:* "None: the row has no key, so its saved picture is never kept, and such a text is lost at every rotation already today." *For the row in the table:* "It starts at idle and then draws the current state. It has no key, so the library keeps no picture of it." That the picture made by story U-018 never works in the app is a small defect of its own, older than this story; it belongs on the list of small points, not here.

## 4. Rules, and the plan's close-out

| Rule | Planned code | Result |
|---|---|---|
| `C4`, Rule 4b: starting the process emits no settings event | N-1 calls the scheduler only; F-12 guards it | kept |
| `C4`, Rules 4 and 4a, INV-1 | the same operations as today; no `cancelAll()` | kept |
| `C3`, clauses 1 to 4, and the mark | E-1; judged sentence by sentence in iteration 1, and its text still does what was judged there | kept |
| `C5`, post-condition with its exception | unchanged code | kept |
| `C6`, Rule 2 and no swallowed failure | the seed is unchanged; the step publishes one new state on the main thread | kept |

**The close-out (plan, section 10) is right in order and conditions:** `close`, `closed`, then the hand edit of `C6`. It takes the place of `close` of CR-028. The condition covers AC-1 to AC-9, the class name, and the state with its type; a search for `emitState` proves "two components". To add: the words of S-6 and S-7 in point 2, and C-4 in point 4.

**The table of contract sentences in section 10** is complete for this change, and each entry is true.

## 5. Not checked

- No compile, test, Gradle run, device or fault. The counts (29 tests, 30 faults, 1254 cases) are the planner's.
- C-6 was read, not run; the planner's probe itself was not looked at.
- WorkManager's order inside its executor (the plan's fact 8) was taken from the plan.
- The real key store and a real failed opening.
- The plan's tests, faults and tool in themselves; other gates have them.
- CNTR-MODERNIZATION-001, -002, -007 and -008 were searched in iteration 1, not read in full.
