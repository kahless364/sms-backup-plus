---
artifact_type: gate-result
gate: contract-verification
gate_id: "contract-verification"
checkpoint: plan-gate
story_id: "U-072"
verdict: PASS
iteration: 2
amendment_reviewed: "A1 (2026-12-23)"
agent: "Solution Architect (separate instance)"
timestamp: "2026-12-23T08:56:13Z"
artifact_reviewed: "sdlc/artifacts/build/sprints/sprint-025/U-072/plan.md"
base_commit: "abddef522ec8ac4337e6485c4561548dc291ffee"
blockers: 0
warnings: 3
---

# Gate Report: contract-verification — U-072

## Verdict after Amendment A1: PASS (no blocker; three recommendations)

Delta re-check of Amendment A1. Both blockers and all seven warnings are closed. The first report stands below, unchanged; its verdict is replaced by this one.

### The two blockers

| Id | Result | How checked |
|----|--------|-------------|
| B-1 | **Closed** | In a scratch clone I applied U-071's four edits (its A10.2) and then this plan's edits from the text of section 5. Blobs: `38384de4…`, then `c017a4d9…`, as the plan states. U-071's Amendment A11 keeps the same "after" blob for `app/build.gradle`. |
| B-2 | **Closed** | E3b gives `92250f5c…`, numstat `2 2`. E3a, E3c and E4 give the stated blobs too. Section 1, S3-I3 steps 7 and 9, "Must hold" and sections 13, 14 and 18 follow |

**The new line 82.** It is inside AC-12 as ruling 159 widened it: one line, in the file and place ruled. It is true from S3-I2 on, because it says when lint passed and why that can change. S3-I3 step 7 stops if the baseline
holds no `AndroidGradlePluginVersion` entry, so the second sentence cannot be false at its commit. It becomes false later, when U-073 removes that entry: R-1.

### The seven warnings

| Id | Result |
|----|--------|
| W-1 CI commands | Closed by S3-I4 step 3 and ruling 163: both commands from a clean tree, without `--continue`; one more run with it only if something is red (D27) |
| W-2 false stop on the commit id | Closed: the entry may differ in `cmp_b` and `cmp_a`, and `vcs` shows that only the id differs and that each id is its gate's commit |
| W-3 rollback | Closed: all commits by subject, fixes included, and the loss of log and evidence is stated |
| W-4 contracts | Closed, see below |
| W-5 `DEVELOPMENT.md` | Closed: section 14 and A1.4 |
| W-6 session B into C | Closed: S3-I2 step 8 ends session B on an `ONLY AT 37` line, a higher count or a changed entry in a forbidden category |
| W-7 commit id of S3-I4 | Closed: hand-off message and close-out |

### Criteria that were weak the first time

| Criterion | Now proven by |
|-----------|---------------|
| AC-7 (f), AC-12 | S3-I3 steps 7 and 9; S3-I4 step 5 |
| AC-9 | S3-I4 steps 1 to 3, read with ruling 163. Stronger than the text: both commands of the workflow, and each from the state the hosted job has |
| AC-13 | section 8, S3-I4 steps 5 to 7 |
| AC-6 (a), (b) | also finding by finding and attribute by attribute (`findings`, `baseline`); beyond the text |

No criterion is weaker than its text with the rulings, and none is without evidence.

### Contracts, rollback, start state

- **Section 15: "no clause touched" is now shown.** It names all eight contracts and gives three checkable facts: no platform constant changed value, the TLS factory's module stays at 35, and every other effect must appear in a dex file, which is compared. The plan credits the first two to this gate; I established them in the first round.
- **Rollback: works.** In the clone, five commits named in the plan's form were reverted with the plan's own command; the tree was then equal to the start commit. The lint baseline was not among them, because its new text does not exist yet. A revert restores it in the same way.
- **The plan fixes nothing about U-071's end state that it should read.** The number of commits, the test count, the `@Config` lines and the verification counts are recorded at S3-I0 and are no condition. The comment changes in the test files therefore cannot stop this story.
  Deliberately fixed are the six "before" blobs and the blobs of the reused tools; a difference there is a safe stop (D2, D3).

### Recommendations (none blocks)

| Id | Point |
|----|-------|
| R-1 | The hand-over to U-073 (A1.4) should name `code-location.md:82`. Once the two version checks are `informational` and their entries are removed, "one baselined finding names the newest release" is no longer true. Without this line the story hands on the kind of stale text that B-2 was about |
| R-2 | Rulings 161 and 163 are not yet in the story's notes or in the decision appendix. QA reads AC-9 there, and AC-9 still says `--continue`. This is the orchestrator's edit |
| R-3 | Wording left from before the rulings: A1.5 ("To rule"), the verdict ("one reading is open"), section 16 item 2 ("except D20 if ruled"), Scope Concern 10 ("from general knowledge, not tested"; the plugin's byte code shows it) |

### Not verified in this round

- No Gradle, lint, R8, test or network. The new `s72.sh` functions were read, not run, apart from the extraction, which gives the two stated blobs.
- `plan-review.md`'s own re-check, and U-071's fix commit, which does not exist yet.

## Phase Completion Report (after Amendment A1)
---
story_id: "U-072"
phase: "plan-gate/contract-verification"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-072/contract-verification.md"
story_status: "in-progress"
current_build_phase: "plan-gate"
errors: []
notes: "Both blockers and seven warnings closed; blobs and rollback confirmed in a scratch clone. Three recommendations, the main one: U-073's hand-over must also name code-location.md:82."
---

---

# First report (iteration 1, before Amendment A1; verdict then: FAIL)

# Gate Report: contract-verification — U-072

## Verdict: FAIL (two blockers, both small and answered by one text amendment)

The method, the order of the increments and the proofs satisfy the story, the requirement, the design and the contracts. Executed literally, however, the plan
stops before its first edit, because the state it is written against will no longer exist (B-1), and if it did not stop it would leave out an edit that ruling 159
orders (B-2). Neither blocker needs a new design decision. No contract clause is touched; no step can raise `targetSdkVersion`.

## 1. Blockers

### B-1 The plan's start state is overtaken by the commits story U-071 still owes

Ruling 158 and Amendment A10 of the U-071 plan put a comment-only commit ("S2-I14 fix") on `app/build.gradle` before U-072 starts. The U-072 plan knows only of I14b.

| Place in the plan | What it says | What will be true |
|-------------------|--------------|-------------------|
| Section 5, E1 "before" | `5ec57e15…` | `38384de434ed5958e4ac6425f44134cd1106d205` |
| Section 5, E1 "after" | `dccaa0c1…` | `c017a4d9b47745f1377db91ea7f61d831743c639` |
| S3-I0 step 3, expected U-071 commits | two (I14, I14b) | three: I14, I14 fix, I14b; all match the plan's search `^U-071 S2-I14` |
| Header `base_commit`, section 1, F19, R9 | only I14b is still to come, and it changes the verification file | two commits are to come; one changes `app/build.gradle` |

Effect: S3-I0 step 3 compares the "before" blobs and stops at D2 ("no edit is adapted; the planner re-derives it"). It is a safe stop, but a certain one.

*How established:* I applied A10.2's four hunks to HEAD's file in a scratch folder. The result has exactly the blob A10 states; E1 applied to it gives the "after" blob above. Line 21 does not move and the
numstat stays `1 1`. Lines up to `:469` do not move, so the hand-over of `app/build.gradle:153` stays right.

*Needed:* the four corrections above. The planner confirms the two blobs again once "I14 fix" is committed.

### B-2 The edit of `code-location.md:82` ordered by ruling 159 is not in the plan

Known to the orchestrator; it stays a blocker until the amendment is written, because AC-12's list and the plan's checks would both be wrong without it. The plan still proposes that the orchestrator
makes this edit at the close (Scope Concern 4). The amendment has to change:

1. Section 5, E3b: the exact new text of line 82, a new "after" blob, numstat `2 2`.
2. S3-I3 step 7 (blob and numstat), step 9 (two changed lines in `code-location.md`, one in `DEVELOPMENT.md`), and "Must hold".
3. Section 1 (row S3-I3, "one line each"), Scope Concern 4, the code-review line of section 14.

The new sentence must be true at the S3-I3 commit and stay true when a newer Android Gradle Plugin appears (Scope Concern 3). "Lint is green" without a condition would be the next false text.
Proposed content: since U-072 `:app:lintDebug` passes with the refreshed baseline; a new release of the plugin can turn it red without a change here.

## 2. Warnings (to be taken into the same amendment; none blocks alone)

| Id | Finding | What to change |
|----|---------|----------------|
| W-1 | **The CI hand-over H-6 is neither taken nor answered.** U-071 asks that after the refresh *both* CI commands are run once from a clean tree *without* `--continue`. S3-I4 step 3 runs the first command only, with `--continue`, as the story's AC-9 words it. The second (`:app:jacocoTestCoverageVerification` alone) is not run in the parity step; its task runs in every gate. The plan does not mention H-6's request | An `exit=0` with `--continue` means that no task failed, so the same command without the flag would pass too. Either say this in the step and the log, or drop the flag with the orchestrator's word (AC-9 names it). State that the gate covers the second command, or run it after the parity run (about 12 s in U-071) |
| W-2 | **A false stop is built into the S3-I1 comparison.** The release APK holds `META-INF/version-control-info.textproto`, which carries the commit id (`I14-apk-entries-release.txt:65`; the plan's own note at `cmp_a`). `cmp_a` allows that entry to differ; `cmp_b`, used at S3-I1, does not. If the orchestrator commits a document between the S3-I0 gate and the S3-I1 gate, which section 9 calls normal, `content-release` fails and D8 stops | Allow the entry in `cmp_b` too when `HEAD` differs from the one at S3-I0, and record both ids. Or require an unchanged `HEAD` between the two gates |
| W-3 | **The rollback names four commits, but section 8 allows further "fix" commits.** Reverting only the four would then not restore the start state. The four commits also carry the evidence and the log, so the revert deletes the record of why it was made | Define the set as every commit found by `^U-072 S3-` from `<start>`, newest first, and say that log and evidence are read from history afterwards |
| W-4 | **Contracts: "no changed source" is the argument for CNTR-001 to -004; -006, -007 and -008 are not named at all.** The result is right (section 5 below), but the plan asserts it, and says itself that it read only the status of -001 to -004 | Take over the three facts of section 5 and name all eight contracts |
| W-5 | **The hand-over of the stale `DEVELOPMENT.md` lines is missing from section 14.** `:57` and `:60` to `:62` appear only in Scope Concern 4, "with the follow-up". Ruling 159 gives them to the documentation item | One line in section 14. `app/build.gradle:153` to U-073 is there |
| W-6 | **Session B may flow into C.** Section 9 says that B and C can be one session, while R4 rests on the orchestrator reading the baseline account between them. AC-6 (h) wants other categories raised to the orchestrator | Make the end of session B fixed whenever the account shows an id marked `ONLY AT 37` or a higher count |
| W-7 | **The commit id of S3-I4 never reaches the log.** Each id is written in the next entry, and S3-I4 has none; AC-13 wants each recorded | Say that the hand-off message or the orchestrator's close-out carries it |

## 3. Criteria against steps and evidence

"Full" means as strong as the criterion's text with ruling 159's readings.

| Criterion | Step and evidence | Result |
|-----------|-------------------|--------|
| SC-1 to SC-7 | S3-I0 steps 3 and 8; `I0-start.txt`, `I0-sdk.txt` | Full, after B-1. F2 cites 2026-11-21 as ruled |
| AC-1 (a) to (l) | S3-I0 steps 3 to 7; `I0-*` | Full. (g): the ids are read from the XML report by design, while the story reads the text report first; the log says so. Equivalent: the XML holds the same findings with more detail |
| AC-2 | S3-I1 steps 1, 5, 7; `I1-checks.txt`, `I1-manifest-*` | Full, after B-1. The unchanged SDK listing plus the switched-off download show that nothing was fetched |
| AC-3 | S3-I1 steps 2, 4, 6; `I1-javac.txt`, `I1-kotlin-warnings.txt`, `I1-inject.txt` | Full; stronger than the text (`BLIND` rule, injected warning) |
| AC-4 | S3-I1 step 3; `I1-compare.txt` | Full as ruled: exactly four values, each once, targetSdk 35 and minSdk 24 asserted by the tool |
| AC-5 | S3-I1 steps 2, 3 | Full; stronger (every entry by checksum). W-2 |
| AC-6 (a) to (h) | S3-I2 steps 1 to 8; `I2-baseline-account.txt`, `I2-lint-ids.txt` | Full against the text, which counts by rule id. The depth report asks for a comparison finding by finding |
| AC-7 (a) to (e) | S3-I3 steps 7 to 9; `I3-checks.txt` | Full as ruled. I count the same 35 `@Config` lines |
| AC-7 (f) | S3-I3 step 9 | **Incomplete: B-2** |
| AC-8 | S3-I3 steps 1 to 6; `I3-probe.txt`, `I3-probe-cases.txt` | Full as ruled (fingerprint) |
| AC-9 | S3-I4 steps 1 to 3; `I4-yaml.txt`, `I4-ci-parity.txt` | Full; W-1 |
| AC-10 (a) to (e) | every gate; `I<k>-*`, `I4-checks.txt` | Full. No count is a condition |
| AC-11 | section 4.5, D13, S3-I4 step 6 | Full; the writer pass is conditional and is not forced |
| AC-12 | S3-I4 step 5; `I4-checks.txt` | **Allowed lines incomplete: B-2** |
| AC-13 | section 8; S3-I4 steps 5, 6 | Order and explicit paths full; W-3, W-7 |
| IC-1, IC-2 | S3-I4 step 5; S3-I2 step 6 | Full. IC-2 ties the filtered count to the entry count |
| IC-3 | orchestrator, optional | As written |

No criterion is left without evidence.

## 4. Requirement and design

| Clause | Result |
|--------|--------|
| REQ-017 AC-2 (compile half) | Met by S3-I1; the target half is stated as open |
| REQ-017 AC-5 (co-landing) | **No step can raise `targetSdkVersion`.** The only edit of `app/build.gradle` is E1, by blob. No `lintFix` task runs; `updateLintBaseline` writes the baseline only. `greps` reads the level at S3-I1 and S3-I4; the numstat at S3-I2 and S3-I3 shows no change of the build file; `check72.py manifest` demands 35 in both APKs; `merged-target=1` checks the merged manifests. The copies have no `.git`, change `sdk=` or a throwaway class, and never the target level |
| REQ-017 AC-13 | Met: supported range, default kept at 29 with design D6's three reasons and two rejected options, probe |
| REQ-017 AC-14 (a) | Met: lint at 37 first, categories listed, three forbidden ids searched before and after, no silent change |
| REQ-017 AC-15, REQ-015 AC-13 | Met: no fixed number; 881, 26 and 995 are marked as orientation |
| REQ-017 AC-16, "behaviour preserved" | Met. "Release manifest diffed" is exceeded by the comparison of all entries |
| REQ-015 AC-16 and AC-18 (CI) | Build Tools stay 36.0.0. The hosted run is "not reached" and nothing is claimed |
| Design D2, order S3-I0 to S3-I4 | Equal. The probe comes before the edits of S3-I3, which is inside the increment and makes the fingerprint sharper |
| Design D19 and AC-13 | The reverts, newest first, restore `app/build.gradle`, the baseline, the comment, both documents and the workflow, because each file is changed by one planned increment only. W-3 is the exception |
| D5, D6, D12, D17, D18; A8, A13, A21, A22 | Followed. A8 is out of date on the command-line tools (Scope Concern 9); A13 is settled in planning for the platform name. A21 no longer matters for the compile level, which only rises |

## 5. Contracts: does compile level 37 touch a clause?

No. This is what shows it.

1. **No constant the app could have compiled in has a new value.** The compiler copies public constants into the app, so a changed one would change behaviour without a source edit. I compared every
   field constant of `android.jar` 35 and 37: the only differences reported are three not-a-number values, which never compare equal to themselves. Foreground-service types, job and notification flags, `SDK_INT` codes and permission strings are therefore the same.
2. **The TLS factory is not recompiled against 37.** `DefaultTrustedSocketFactory` (CNTR-001) is in `k9mail-vendored`, which stays at compileSdk 35.
3. **Any other effect must appear in a dex file**, and S3-I1 compares all of them by checksum. A difference stops at D8. That is the detection, and it covers all eight contracts.

| Contract (all `approved`) | Clause that could depend on the compile level | Finding |
|---------------------------|-----------------------------------------------|---------|
| 001 TLS factories | producer code, platform TLS classes | fact 2 |
| 002 pinned certificates, 003 secret store | Keystore and preference calls; backup exclusion | facts 1 and 3; the backup descriptor is compared separately |
| 004 scheduler, v5 | INV-2 network types, INV-3 back-off, INV-4 content triggers; foreground type | these reach the platform through WorkManager 2.9.1, a compiled library this story does not change; fact 1; `fgs=1` in the packaged manifest |
| 005 `BACKUP` broadcast | exported state and action | manifest invariants at S3-I0 and S3-I1, for both variants |
| 006, 007, 008 | none: they are app-internal ports | fact 3 |

**Default behaviours gated by the compile level.** I know of none in Android 11 to 17 that depends on `compileSdkVersion` and not on `targetSdkVersion`. This is general knowledge, not checked against platform sources. The platform's
compatibility switches are declared by target level. The optional smoke IC-3 (API 36) is the only run-time look the story allows.

`integration_contracts: []` is right: the story creates and changes no boundary.

## 6. Allowed files and commits

The plan's edits are the six files of section 5 plus records and evidence. Apart from B-2 nothing is outside AC-12 and nothing is missing. `stage72` stages by explicit list and compares the staged set. The numbers `good=29` and `good=12`
follow from the functions as written; I counted them in the text.

## 7. Not verified

- Nothing of the plan was run: no Gradle, lint, R8 or test. The plan's self-test was not repeated; the plan-review gate owns it.
- Whether "I14 fix" and I14b will be committed exactly as planned.
- Design sections outside those the story cites, and the contracts beyond their status, invariants, validation rules and mentions of platform levels.
- `app/build` was not read, so the plan's statements about present APKs rest on U-071's committed evidence.

## Phase Completion Report
---
story_id: "U-072"
phase: "plan-gate/contract-verification"
verdict: "FAIL"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-072/contract-verification.md"
story_status: "in-progress"
current_build_phase: "plan-gate"
errors: []
notes: "Two blockers, one text amendment: E1's blobs and the expected U-071 commits are overtaken by U-071's comment fix; the code-location.md:82 edit of ruling 159 is missing. No contract clause touched."
---
