---
artifact_type: gate-result
gate: contract-verification
gate_id: "contract-verification"
checkpoint: plan-gate
pipeline: story-build
story_id: "U-077"
verdict: PASS
severity: blocking
iteration: 1
agent: "Solution Architect (separate instance)"
reviewer_mode: separate_instance
timestamp: "2026-12-23T00:12:43Z"
artifact_reviewed: "sdlc/artifacts/build/sprints/sprint-025/U-077/plan.md (iteration 1, blob b82604450f585e72e0ef88536ab7a2ccb0331f51)"
base_commit: "818ebb06"
blockers_count: 0
observations_count: 7
contracts_checked:
  - CNTR-MODERNIZATION-004 (v4, approved)
  - CNTR-MODERNIZATION-005 (approved)
  - CNTR-MODERNIZATION-006 (line 44 only)
---

# Gate Report: contract-verification — U-077

Verdict: **PASS**, no blocker, seven observations. Every criterion has a step whose evidence can show it. After the story
the code meets contract v4 for everything K-2 covers, and no contract or design requires the removed receiver.

## 1. Criteria against steps

| Criterion | Step in the plan | Can the evidence show it? |
|-----------|------------------|---------------------------|
| AC-1 class deleted | I1; I3 step 5; section 9 | Yes. Section 9 adds `--no-renames` to the story's command (O-5) |
| AC-2 manifest | E-1; I1 step 2 (hunk, `0 9`, counts 5 and 20) | Yes. Repeated in scratch: the edit gives the plan's blob `c1f18f62` |
| AC-3 `App` | E-2 to E-4; numstat `1 3` | Yes. Repeated: blob `474f54a6`. Both callers and `BootReceiver`'s toggle are anchored |
| AC-4 port javadoc | E-5; `1 1` | Yes. U-076 leaves `:32-33` unchanged (its plan, section 10 item 5) |
| AC-5 no reference left | I3 step 5, section 9 (`exit=1`) | Yes. The 17 start lines were confirmed by the tool's start check |
| AC-6 tests | I3 step 5 (`test-end`); section 5 | Yes |
| AC-7 what must not change | I3 step 5: all paths of the criterion, plus `app/build.gradle` | Yes, on the working tree before the commit (O-5) |
| AC-8 coverage | 2.5; I0 step 3 before the first edit; I3 step 2 | Yes. The package figure 39/58 is in U-075's evidence; 18/32 follows from the class figures, which I0 reads from the report |
| AC-9 merged and packaged manifests | EV(0), EV(3), I0 step 4, I3 step 3 | Yes, both variants, failing first |
| AC-10 stored state | 2.4; IC-3 steps 1 and 5 | Yes: stated before the build and labelled. The source is named by class and method, because bytecode has no source lines |
| AC-11 contract and design true | 8.1; I3 step 5 (`documents-end`, `incoming-end`) | Yes. 8.1 omits one text the criterion names (O-1) |
| AC-12 gate, lint, counts | I0, I3; section 5 | Yes. Lint at the start depends on U-072; D6 stops if it is red |
| IC-1 registrations | I0 step 2, I3 step 5 (`registrations-end`) | Yes |
| IC-2 one path | I3 step 5 (`incoming-end`); IC-3 step 4 | Yes |
| IC-3 device | Section 10 | Yes, with the ruled departure in step 4; the installed version is not recorded (O-4) |

## 2. CNTR-MODERNIZATION-004 v4

| Text | At the plan's end state |
|------|-------------------------|
| Consumers `:44`; INV-4 `:281`, note `:283`; the example's last lines ("There is no second incoming path") | True. `scheduleIncoming()` keeps one production caller, `BackupTriggerWorker.kt:68` |
| `:283`, "`RECEIVE_SMS` stays ... removes no permission" | True: the permission is anchored in the source and asserted in the merged and packaged manifests |
| K-2 `:293`: class, manifest entry, enable/disable in `App` | All three gone; K-2 is false once the story's commit exists |
| Port signatures, `BackupType`, `SchedulerState`, INV-1 to INV-3 | Untouched; not a break (CR-017, Part 4) |

**X-2.** CR-017's condition is "the story closes". The plan's reading (commit exists, section 9 gives its output, reviews and
QA passed) is right and usable. One phrase is loose: K-2 becomes false with the commit, not with the reviews; the reviews
only confirm it. The reading that K-2 is then the last item is right: U-076 is a dependency and I0 requires it `done`, and
X-1 removes K-1 at that close. CR-017 then deletes the whole blockquote, first line included. See O-2 for the check to make.

## 3. Texts that go stale and who carries them

| Place | After the story and X-2 | Covered? |
|-------|-------------------------|----------|
| CNTR-004 `:283`, "until then the class is in the code ... (see "Code not yet at v4")" | Points at nothing | Yes, plan SC-7 |
| CNTR-004 `:181`, second sentence | Points at nothing | Yes, deleted with X-1 (ruling 88) |
| CNTR-004 `:461`, "The code follows in two stories; see "Code not yet at v4"" | Points at nothing | **No** (O-3) |
| DES-005 `:517`, "until then see the contract's "Code not yet at v4"" | Points at nothing | **No** (O-3) |
| DES-014 `:56`, `:1339`, `:1423`; REQ-005 `:90`: the receiver "is to be removed by its own story" | Overtaken, not contradictory | **No** (O-3) |
| CNTR-004 `:297-298` (changelog); DES-014 `:1294`, `:1829-1844`, `:2176`; DES-007 `:325`; DES-012 `:183` | History, by CR-017 or the note at DES-014 `:55-59` | Nothing to do |
| CNTR-006 `:44`, names the receiver as an event publisher | False today and after | Yes, CR-017 ruling 8 |
| REQ-001 `:95`, `:109` (AC-16); DES-001 `:82`, `:89`, `:245` | The notes at REQ-001 `:104` and DES-001 `:308` say the clause has no case after removal | Yes |

None contradicts the end state in a way that blocks the plan.

## 4. Manifest components and permissions in other contracts

- **CNTR-MODERNIZATION-005** names only `BackupBroadcastReceiver`: action, `exported="true"`, no permission. The plan does not
  touch it, and the `merged` check asserts all three.
- No contract requires `SmsBroadcastReceiver` or `SMS_RECEIVED`. Only REQ-001 AC-16 and DES-001 gave it a value, and both
  carry CR-017's note.
- **`RECEIVE_SMS`:** the plan's reason is the one in CNTR-004 `:283`, DES-005 `:323` and CR-017 ruling 3. The platform rule is
  marked as recalled in all of them. The code agrees: `SmsDefaultRoleHelper.kt:109` and `:131` switch `compat/SmsReceiver`.

## 5. The count rule

REQ-MODERNIZATION-015 AC-13: "... gives a count equal to that start count, plus the tests added, **minus only the tests
deleted under AC-7**; each added and each deleted test is listed by name."

CR-016 D-1: "the count at the start of the story, plus tests added, minus deleted tests, each named." D-1 also says "AC-13
allows only AC-7 deletions", and D-2 that AC-13 "keeps its own narrower clause".

- AC-13's own words do **not** allow the four deletions, and CR-016 kept that on purpose.
- They need not. AC-13 binds the stories of its requirement. U-077 comes from CR-017 (`requirements: []`), and its binding
  text is its own AC-12, which is the general rule.
- **Ruling 113 therefore holds**, on this ground: AC-13 does not govern this story. The plan's SC-2 ("reads it by the general
  rule") reaches the right result by a weaker route.
- The record is complete: four names, one reason each, `C0 - 4 + 0`. The reason for the auto-backup case is confirmed by
  `ac5_scheduleIncoming_autoBackupDisabled_returnsNull`. The count at HEAD is 845, as the plan says.

## 6. The seven rulings (ruling 113)

| Concern | Departs from a criterion's words? | Dated note in the story? |
|---------|-----------------------------------|--------------------------|
| SC-1 two waits of 450 s | **Yes, IC-3 step 4**: "within five minutes" | **Needed** |
| SC-2 count rule | No, AC-12 is met as worded | Useful: the ground in section 5 |
| SC-3 `ComponentName` in `compat/SmsReceiver` | **Yes, IC-1**: "appears only in `enableOrDisableComponent` ... and in the deleted class". Its operative part ("every hit accounted for") is met | **Needed** |
| SC-4 `App` is not measured | **Yes, AC-8**, last sentence: "the root package also loses one line of `App.java`". The floor check itself is unaffected | **Needed** |
| SC-5 no manifest unit test | No. AC-6 (b) allows new tests only if AC-8 requires them, and 18/32 does not | No |
| SC-6 stale comments stay | No. AC-3 and AC-4 forbid touching them | No |
| SC-7 half-sentence to v5 | No. AC-11 forbids contract edits in the story | No |

No ruling makes a criterion unreachable.

## 7. Observations (none blocks)

- **O-1 (planner or QA).** AC-11 also names the content-trigger example (C-19); plan 8.1 does not list it. It is true at the
  end state (section 2). Add "and the content-trigger example" after "contract `:44`, `:283`".
- **O-2 (orchestrator, X-2).** Before deleting the whole blockquote, read it: K-1 must be gone, and no later record may have
  added an item (the v5 record of ruling 87 may be applied first). Otherwise delete only the K-2 line.
- **O-3 (orchestrator, v5 record).** Add to SC-7's hand-over: CNTR-004 `:461`, last sentence, becomes "The code followed in
  stories U-076 and U-077."; DES-005 `:517`, "until then see the contract's "Code not yet at v4"" becomes "both are done
  (U-076, U-077)"; in DES-014 `:56`, `:1339`, `:1423` and REQ-005 `:90`, "is to be removed by its own story" becomes "was
  removed by story U-077".
- **O-4 (IC-3 steps 1 and 5).** Step 1 asks for the installed version, and `pkg` does not print it. Add after each dump:
  `grep -m3 -E 'versionCode=|versionName=|lastUpdateTime=' "$OW/before.txt"` (and `after.txt`).
- **O-5 (section 9).** Also run AC-1's command as worded, without `--no-renames`, and repeat the AC-7 `git diff --stat` list
  over `$START..$END`, because both criteria are stated for the commit.
- **O-6 (story notes).** Proposed text: "Correction (ruling 113): IC-3 step 4 waits twice 450 s with one SMS before 'not
  conclusive'; the app may be opened by `am start` on its main activity. IC-1: `ComponentName` also appears in
  `compat/SmsReceiver.java`, for itself. AC-8: `App` is not in the measured classes, so the root package's figure does not
  change. AC-12: REQ-MODERNIZATION-015 AC-13 does not govern this story; the general rule of CR-016 D-1 does."
- **O-7.** Rulings 112 and 113 are not in the decision appendix yet (it ends at 111).

## 8. How this was checked, and an error made while checking

Read: the plan, the story, CR-017, CNTR-004 (boundary, interface, invariants, versioning, rules, notes), CNTR-005 to its
validation rules, every line in the designs and requirements that names the receiver, its broadcast or the permission, CR-016
D-1 and D-2, and the code and manifest at HEAD. The plan's tool was extracted (blob equal) and run in a scratch copy:
start 0 mismatches, `fixed` on the start tree 18, after the edits 0, ten slips found.

**Error.** A first scratch script ran in the repository instead of the scratch folder. From 2026-12-23T00:10:10Z to 00:10:47Z
the working-tree `AndroidManifest.xml` lacked the receiver's element. It was put back byte for byte (blob `4d7576f6`, equal to
HEAD; `git status` clean under `app`). No other repository file changed. **Story U-074's start gate was running then:** its
release merged manifest (00:10:19Z) has no receiver, and its release APK (00:10:44Z) was built from it. That run's release
output is not a valid baseline and should be repeated. To establish this, timestamps and one count were read under `app/build`.

**Not verified:** any Gradle, lint, coverage or device result; the start state after the five earlier stories; the per-class
coverage figures; the plan's `merged`, `packaged`, `apk`, `floor`, `pkg` and `log` modes; the recalled `SMS_DELIVER` rule.
