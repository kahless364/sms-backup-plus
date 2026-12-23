---
artifact_type: gate-result
gate: expert-depth-check
gate_id: "expert-depth-check"
checkpoint: plan-gate
pipeline: story-build
story_id: "U-077"
verdict: PASS with recommendations
severity: warning
iteration: 1
agent: "Solution Architect (separate instance)"
reviewer_mode: separate_instance
timestamp: "2026-12-23T00:12:43Z"
artifact_reviewed: "sdlc/artifacts/build/sprints/sprint-025/U-077/plan.md (iteration 1, blob b82604450f585e72e0ef88536ab7a2ccb0331f51)"
recommendations_count: 5
---

# Gate Report: expert-depth-check — U-077

Verdict: **PASS with recommendations** (2 should, 3 could).

## 1. The eight criteria

| # | Criterion | Finding |
|---|-----------|---------|
| 1 | Pattern grounding | Met. Section 2a names Remove Dead Code, Ports and Adapters, Chesterton's fence and the negative control, each tied to a decision or step |
| 2 | Anti-pattern recognition | Met. Lava Flow is the state being ended; the scope creep it avoids is listed in 8.3 |
| 3 | Trade-off articulation | Met. Parallel Change and least privilege are weighed and rejected with reasons specific to this change |
| 4 | Citation depth | Met. Chapters are given and marked as recalled; they agree with this reviewer's recollection. Platform claims name class and method |
| 5 | Quality attributes | Met. All eight have a finding. Portability says "every supported level", but 2.4 omits Android 7 to 9 (R-1) |
| 6 | Tooling evidence | Met. Coverage is computed per class, and blobs, numstat and slips are predicted. This gate repeated the text and slip checks with the same results |
| 7 | Sequencing rigour | Met. One commit, with the reason; failing-first readings; recovery for J-1; stop table; order against five earlier stories |
| 8 | Anti-slop check | Met. The crash hazard and the state record are findings a routine removal plan would miss |

## 2. What an Android platform expert would raise

| Subject | Assessment | In the plan |
|---------|------------|-------------|
| Stored state, Android 10 and 13 to 16 | The split at Android 15 is supported: `restoreComponentSettings` is in the class files of the 15 and 16 images and not in those of 10 and 14 (names searched, bytecode not read) | Yes, labelled |
| Stored state, Android 11 and 12 | No image on the machine; the gap is stated | Yes |
| Stored state, Android 7 to 9 | In range (`minSdk` 24), and images for 7.0, 8.0 and 9 are in the same cache. Their class files lack `restoreComponentSettings` and contain the message "does not exist in", so both the harmless left-over and the crash hazard are expected there too | **Missing: R-1** |
| Backup, restore, device transfer | `allowBackup` is true and the descriptor excludes only two preference files, so settings move to a new phone. Component state belongs to the package manager, not to the app's files (recalled). The new build then stores state only for `BootReceiver` | **Missing: R-2** |
| Explicit intents from a launcher or automation app | Not possible: the receiver was not exported and required `BROADCAST_SMS`; the public entry is `BackupBroadcastReceiver` | **Missing: R-2** |
| `SMS_RECEIVED` and the SMS role | The role needs the `SMS_DELIVER` and MMS components, which stay. `SMS_RECEIVED` is no part of it (recalled) | Yes (2.2) |
| `RECEIVE_SMS` without an `SMS_RECEIVED` receiver | No lint check is known for a declared but unused permission. The store's SMS policy is information only: the app is private | Reason stated; lint not mentioned: R-5 |
| Going back to an older APK | Safe | Yes (2.4) |

## 3. The half-state hazard

**Protection is enough; no further scripted check is needed.** With the class deleted, a toggle left behind does not compile.
`text` finds it (S-2), and IC-3 step 3 starts the updated app and looks for the exact exception.

The general form, "every class passed to `setComponentEnabledSetting` is declared", is in fact already checked for this story.
After it the source has two such classes: `BootReceiver` (through `App.enableOrDisableComponent`) and `compat.SmsReceiver`
(twice, for itself). The `merged` and `packaged` checks require both. The plan does not say so (R-3). A lasting test of the
rule would be worthwhile, but AC-6 forbids one here and the unit-test manifest has no components.

## 4. Proportion and honesty

- **Tool.** Over 300 lines for five edits is heavy. It is accepted because it produces the evidence of AC-2, AC-5, AC-8, AC-9 and
  IC-3 and shows each check failing first.
- **Gradle.** Four of the five runs are required by AC-8, AC-9 and AC-12. J-1 is the plan's own; it is worth its cost because
  SC-5 names lint as the lasting guard, and that would otherwise be only recalled.
- **Honesty.** Good. Read, derived, recalled and not verified are kept apart; the untried `rm` lines and the simulated Gradle
  and `adb` are declared; "not conclusive" is never a pass.

## 5. Recommendations

**R-1 (should).** Section 2.4, add a row after "10, 13, 14", and read the bytecode as was done for the others:

> | 7, 8, 9 | As 10: no `restoreComponentSettings`; the name stays in the lists. The refusal of L4 exists there too | read in the 7.0, 8.0 and 9 images of the same cache (7.1 and 8.1 not read) |

If it is not read, label the row "not read; names searched by the depth gate". In L5 and section 8.4 name the levels to match.
The owner's phones run Android 11 or later, so this completes the statement and changes no step.

**R-2 (should).** Section 2.4, add at the end:

> **New phone, restore, other apps.** Android's backup copies the app's files, not the package manager's component state
> (recalled), so a restored or transferred installation starts without a record for the receiver, and `App` then stores one
> for `BootReceiver` only. No other app can hold a working explicit intent to the receiver: it was not exported and required
> `BROADCAST_SMS`. The app itself builds no intent or `PendingIntent` for it (2.3).

**R-3 (could).** Section 4.7, add below the table:

> After the change two classes are passed to `setComponentEnabledSetting`: `BootReceiver` and `compat.SmsReceiver`. The `merged`
> and `packaged` checks require both, so no toggle names an undeclared component.

**R-4 (could).** Section 10 step 4: two waits of 450 s equal the trigger's 15-minute period exactly, with no margin if it ran
just before the SMS. After "once more" add:

> If `$OW/start.txt` or the log since `$D1` shows a trigger line before `$H`, wait a third 450 s before "not conclusive".

**R-5 (could).** Section 2.2, `RECEIVE_SMS` row, add:

> No lint check is known to flag it (recalled; the I3 lint shows it). A store's SMS policy does not apply: the app is not published.

## 6. Not verified

The images were searched for names only, not decompiled. Backup content, the SMS role's requirements and the lint statement are
recalled. No Gradle, device or network. The error made during this review is recorded in `contract-verification.md`, section 8.
