---
artifact_type: gate-result
gate: contract-verification
gate_id: "contract-verification"
checkpoint: plan-gate
story_id: "U-083"
verdict: PASS
severity: blocking
iteration: 2
agent: "Solution Architect (separate instance)"
timestamp: "2026-12-23T22:45:00Z"
artifact_reviewed: "sdlc/artifacts/build/sprints/sprint-025/U-083/plan.md (iteration 1 with Amendment A2, blob 9a62a5b28f7973cac848581ec0310d5467675ace)"
base_commit: "addddad1"
contracts_checked:
  - CNTR-MODERNIZATION-004 (version 5, approved)
  - CNTR-MODERNIZATION-005 (the broadcast)
  - CNTR-MODERNIZATION-006 (the settings event)
designs_checked:
  - DES-MODERNIZATION-005 (every line on switching off, cancelling, "Never" and the port)
requirements_checked:
  - REQ-MODERNIZATION-005
  - REQ-MODERNIZATION-020 (its lines on auto backup)
blockers: 0
---

# Gate Report: contract-verification — U-083, second pass (Amendment A2)

## Verdict: PASS

- **Blockers:** none. The plan realises every sentence of Rule 4b that the switch-off and the start of a run can realise. A2 changes no production statement.
- **No new test pins a behaviour the contract forbids.** Some pin behaviour the contract does not mention (section 1).
- **One contract sentence is broken by the remaining race:** Rule 4a, "MUST register no regular backup" under "Never". The fault is in story U-076's code, not in this
  story's change. The plan states the window, but not that it breaks Rule 4a or that the contract needs a sentence. **R-1, to be done at this story's close.**
- **BUG-043 does not carry the race yet:** it lists SR-2 under "not items here", without a criterion. **R-2.**
- **The close-out edits fit,** in the plan's order. One stale pointer stays that the plan says does not exist (R-3).

**How this was checked.** A script in a scratch folder outside the repository took the new files and edits from the plan and applied them to the files of `HEAD`, then
applied the close-out edits to the contract in memory. All 11 old texts occur once. All nine end blobs equal the plan's. Nothing was compiled or run with Gradle.

## 1. Rule 4b and the operation

### Rule 4b, sentence by sentence

| Sentence | Plan | Test |
|----------|------|------|
| Waiting `INCOMING` and `REGULAR` "MUST be cancelled" | E-7: `ENQUEUED` and `BLOCKED`, by id | S1 to S4, S7 |
| "a wait after a retry … included" | E-7 decides by state only | S2, for `INCOMING`; **none for `REGULAR`** |
| "or after a stop by the system included" | The same | **None** |
| "the content trigger MUST be cancelled" | E-7, by name, first | S3, S11, S12 |
| A running one "MUST NOT be stopped by the switch" | E-7 leaves `RUNNING` | S5, S6, S7; R5, R6 |
| A start while off "MUST end at once with `Result.success()`, without reading messages or connecting" | E-8 | R1 to R4, R13, R14 |
| `BROADCAST_INTENT`, `MANUAL`, `SKIP` and restore "are not affected" | Never named in E-7 or E-8 | S9, S10, R7 to R10, R17. The start of a restore: none; its worker is not changed |
| Another app's backup "is neither cancelled nor refused" | The same | S9, R7 |
| `isBackground()` "is not the test for this rule" | Not used | R7 fails if it is used |
| "Switched off" = `App` handles the event while the setting is false | E-1, E-2 | A1 |
| "whatever emitted the event" (a settings screen, or `PackageReplacedReceiver`) | One handler for all emitters | **None for the receiver**; A1 emits the event itself. Not changed here |
| "The operation is then `cancelWaitingAutomatic()`" | E-2 | A1 |
| "Starting the process or opening the main screen does not emit the event" | Nothing changes | **None** |
| Known limit (1), the race | 2.2 | **None possible in the harness;** the plan says so |
| Known limit (2), the leftover | 2.3 | In parts: S5 (waits again), R4 (the next start ends), S3 (a later call cancels) |
| Known limit (3), disconnecting | 8.5 (BUG-033) | **None** |

None of these gaps blocks. A wait after a stop has the state `ENQUEUED`, like one after a retry, and the validation row of DES-MODERNIZATION-005 asks only for the delay and the retry.

### The operation's entry and the sentences around it

| Sentence | Plan and test |
|----------|---------------|
| "cancels the content trigger and every INCOMING and REGULAR entry that is waiting; leaves running entries" | E-5, E-7; S1 to S7 |
| "Used when auto backup is switched off" | A1; A2 to A4 show that it is not used while it is on |
| "Cancelling": trigger "by name", entries "by its id" | E-7; S7 with M-A14, S11 |
| Rule 7: "it never stops a run it has read as running" | S5 to S7 with M-A4 |
| `cancelAll()`: "It also stops a running regular backup" | Seen in the red run of S5 only; no test at the end state |
| `cancelAll()`: "It does not touch INCOMING" | Seen in the red run of S1 only; no test at the end state |
| Rule 1 | No parameter, no scheduler type |

**One case where waiting work is not cancelled:** if the state cannot be read, nothing is cancelled by state. Rule 4b names no such exception. The plan says it openly (2.1), the reason is sound
(a cancel by name could stop a running backup), and the start rule still holds. See R-4.

### Tests that assert something the contract does not say

| Test | Asserts | Where it comes from |
|------|---------|---------------------|
| R1 to R4, R13, R14 | One INFO line with a fixed beginning; watermark, record and marker unchanged | The story's Terms; for the watermark also DES-MODERNIZATION-005 |
| S11 | Two warnings, the failure's class but not its text; nothing cancelled by state | The plan, 2.1 |
| S12, G7, G8 | The caller does not wait | AC-5; ruling 169 |
| A1, A2 | `BootReceiver` disabled or enabled | Existing code |
| A2, A3, A4 | The calls and their order with auto backup on | AC-7 (b); the caller note only lists names |
| A2, A3 | No content trigger with an incoming delay of 0 or -1 | REQ-MODERNIZATION-020, fact 12: "above zero" |
| G1 | Generation raised by one | DES-MODERNIZATION-005, the INV-1 row |
| G8 | One warning when the fallback fails | Story U-076 |

None contradicts the contract.

## 2. The start rule and the matrix of attempts

- **Realised sentence:** Rule 4b, "An `INCOMING` or `REGULAR` run that starts while auto backup is off MUST end at once with `Result.success()`".
- **Against INV-3** ("The cap never refuses a start") **and Error Handling** ("no number of stops refuses a start"): consistent. X-4 only deleted item K-3; these sentences did not change.

| Tests | Consistent because |
|-------|--------------------|
| R15, R16 (on, attempts 4 and 10) | An automatic run starts and backs up: exactly INV-3 |
| R17, R18 (manual; off and on) | The same; the type is not subject to Rule 4b |
| R13, R14 (off, attempts 4 and 10) | The setting ends the run, not the attempt number, and with success, not with the cap's failure |
| R3, R4 (a mail error at attempt 0 after the switch) | The run in progress still gets its retry: "A failed `doWork()` returns `Result.retry()`". The next start ends under Rule 4b |

No test makes a run fail at attempt 4 or later, so none touches the cap itself; story U-081's tests do. No new test pins anything the contract forbids or leaves open here.

## 3. The port's javadoc

### E-11, sentence by sentence

| New text | Contract, version 5 | Code at `HEAD` |
|----------|---------------------|----------------|
| "A registration that has not run yet gets a new first run, 60 seconds after it was first registered" | "its first run at its original enqueue time plus the delay of the latest call (60s from the boot path …)": **true** | `scheduleBootup` passes 60 s; `UPDATE`: true |
| "When WorkManager reports a storage or scheduling error, the registration is replaced as a one-off left by an earlier build is" | Rule 4: "That fallback replaces whatever is under `REGULAR`": **true** | `onRegularUpdateResult`: any failed `UPDATE`. It reads the three gates again first; the javadoc leaves that out |
| "also a healthy or a running one, and its period starts again" | Rule 4: "MUST NOT cancel or reset a registered or running regular backup, except through the … fallback"; "whose period then starts again": **true** | `CANCEL_AND_REENQUEUE`: true |
| "(CNTR-MODERNIZATION-004 v5, Rule 4)" | True | - |

**"v4" after all edits:** once, in the javadoc of `scheduleRegular()`: "(CNTR-MODERNIZATION-004 v4, Rule 4a)". It names the version that brought the rule, and Rule 4a itself is marked "(v4, CR-017)".
It is not wrong. The marks "v3, INV-4" and "v2 (Validation Rule 8)" are of the same kind. X-8's sentence speaks of the class javadoc, which will say v5.

### The operations the story touches

| Operation | Javadoc after E-3 to E-5 and E-11 | Agrees? |
|-----------|-----------------------------------|---------|
| Count and version | Eleven, v5; counted: eleven besides `observe` | Yes |
| `cancelAll()` | Stops a running regular backup; leaves a waiting incoming one; not used for the switch-off | Yes |
| `cancelWaitingAutomatic()` | As the contract. "This method does not block" is an addition | Yes |
| `scheduleBootup()` | See above | Yes |
| `cancelRegular()` (not edited) | "the periodic backup job only"; the contract adds "waiting or running" | Yes, less complete |
| `scheduleRegular()` (not edited) | Leaves out that the fallback "then replaces a healthy registration" | Not contradicted; incomplete (R-5) |

## 4. The new tests of story U-076's behaviour

| Tests | Sentences verified | Value in the contract? |
|-------|--------------------|------------------------|
| G1 | `scheduleBootup()`: "UPDATE does not cancel a running regular backup", "keeps an existing registration: its id"; Rule 4: "MUST NOT cancel or reset a registered or running regular backup"; INV-1: one entry per name | Id and state: yes. Generation: design only |
| G2 | `scheduleBootup()` block: delay "none from scheduleRegular()"; the regular example: `initialDelaySecs = null` | **0: yes,** as "none" |
| G3 | The same, after "it re-registers with CANCEL_AND_REENQUEUE" | 0: yes, by reading: the fallback is given no other delay |
| G4 to G6 | "exactly as scheduleRegular() does (… the CANCEL_AND_REENQUEUE fallback …), with BOOT_BACKUP_DELAY = 60s as the first-run delay of a new registration"; Rule 4 | **60 s: yes,** the fallback included, because it makes a new registration |
| G7, G8 | **None.** The contract has no sentence that a call must not block | In the code's comments, AC-5 and ruling 169 only |

- INV-2 is not verified by these tests; U-076's own tests do that.
- G8 also fits "`CANCEL_AND_REENQUEUE` only when `UPDATE` fails": exactly two enqueues, in that order.
- The non-blocking behaviour is worth a sentence in the contract when it is next changed (R-4). Until then the tests pin an implementation property, not a contract clause.

## 5. The race SR-2 and concern SC-8

**With auto backup off: closed.** Each start ends at once (E-8), so no backup runs. The registration stays. Rule 4b demands the cancellation of what "is waiting" at the switch, and this entry comes
later, so no sentence is broken. Known limit (2) names only a run that was running at the switch; it does not name this leftover.

**Under "Never": yes, the window breaks a guarantee.** The sentences:

- Rule 4a: "`scheduleRegular()` (and the boot path) MUST register no regular backup when `getRegularTimeoutSecs() <= 0`, MUST cancel an existing `REGULAR` work, and returns no job."
- Unique-name table, `REGULAR`: "nothing is registered, and an existing entry is cancelled, when `getRegularTimeoutSecs() <= 0` (Rule 4a)".
- Rule 4, for the boot path: under "Never" it "registers nothing and cancels an existing `REGULAR` work".

The repair of a failed `UPDATE` belongs to `scheduleRegular()`. In the window its enqueue comes after the value has become -1 and after the cancels of the new call. The contract states no exception,
and item K-1, which once covered this code, is deleted. After X-5b the contract would claim that the code meets version 5, which is then not true in this one case.

**What the plan says:** 2.2 (Q6 and the paragraph on SR-2), R13 and SC-8 state the window, its effect and the fix. Not said: that Rule 4a is broken. The table in 8.1 does not list Rule 4a, and 8.1 ends
"No conflict with an approved artifact was found". SC-8 offers a contract edit only for known limit (2), the "off" case, and only "if the contract is next edited". Section 8.2 has nothing on it.

**This is no blocker:** the window is in committed code, AC-14 forbids changing it here, ruling 171 accepts it, and the plan does not hide it.

**R-1, at this story's close: a known-limit sentence, not an item in the list.** An item K-5 would keep the list alive: X-5b could not be applied, and story U-073 (start condition SC-5a, and its check that
"Code not yet at v5 (" counts 0) would stop. Proposed for Rule 4a, before "(v4, CR-017; …":

> Known limit: when an `UPDATE` has failed, the gates are read again before the `CANCEL_AND_REENQUEUE` fallback. If the schedule is set to "Never" between that reading and the fallback's enqueue, the regular
> backup is registered at the old interval; the next restart, app update or settings event cancels it (BUG-043).

And for known limit (2) of Rule 4b, at its end:

> The same holds for an entry that is enqueued just after the switch by a call that had still read "on".

Both change an approved text and are not among the 18 close-out edits of CR-018. They need a dated addition to CR-018 or a small change record.

**R-2, BUG-043 as it stands.** Under "Two other findings of the security review: not items here" it says of SR-2: "The case "Never" stays open until the next restart or settings event, as the review says." It has no
item, no acceptance criterion and no mention in "Suggested Approach". Its fix could close with the window still open. Add an item with SC-8's change and its test (a gate closed after the fallback's reading), and the
removal of the known-limit sentence to IC-1. Ruling 171 itself is not in the decision appendix yet; its last entry is Record 65.

## 6. Close-out edits

**State now:** the 13 edits X-1a to X-2i, X-9 and X-4 are applied (old text 0 times). The list holds only K-4.

| Edit | Old text now | At its turn | Condition: plan against CR-018 |
|------|--------------|-------------|--------------------------------|
| X-5a (restated in Amendment 1) | 1; the superseded first form 0 | 1 | CR-018: when U-083 closes. The plan adds a check of the code. Agrees |
| X-7 | 1 | 1 | The same |
| X-8 | 1 | 1 | The same |
| X-5b | 0 | **1 after X-5a** | CR-018: when no item is left. Agrees |
| Changelog, item 9 (the plan's own) | 1 | 1 | Not in CR-018; see R-3 |

- **Order:** the plan's X-5a, X-7, X-8, X-5b is CR-018's order. Its rule to run the `git diff` of AC-14 first is right, because these edits change a file under `sdlc/artifacts/design`. CR-018 does not state that rule; it does not conflict.
- **The list afterwards:** empty after X-5a. X-5b then deletes its first line, which is its heading; "### Changelog" follows directly.
- **The contract's status:** CR-018 plans no change: "none needs a version step". It stays `approved` at version 5. CR-018 keeps one open edit, X-6 (story U-073).
- **R-3, a pointer that stays.** The plan says "with all of them applied nothing points to the removed list" (8.2; S27: "no pointer left"). That is not so: the changelog entry for **v4**, item 7, still ends "until then see
  "Code not yet at v4"", the list's former name. Correct it together with item 9. Old: `; until then see "Code not yet at v4".` New: `; both are done (stories U-076 and U-077).` Record both changelog corrections in CR-018.

## 7. Other contracts, designs and requirements

| Artifact | Finding |
|----------|---------|
| "Settings contract" | There is none among the eight contracts. The setting is only read; no key is added |
| CNTR-MODERNIZATION-006 | Names the event `AutoBackupSettingsChanged`. No event, emitter or collector changes; A1 to A4 only emit it |
| CNTR-MODERNIZATION-005 | "This will work even when Auto Backup is disabled" stays true: S9, R7 |
| Worker result data | A skipped run returns success without data. No contract fixes output keys for such a run, and only runs started on the screen are observed |
| Notification | Unchanged. The rule stands after the foreground request, which automatic types never make; M-A17 watches it |
| DES-MODERNIZATION-005 | No contradiction. Port block, operations table, cancellation paragraph and risk row describe the plan. Its validation row "Auto backup switched off" is covered in full. Its row on "Never" has the gap of section 5 |
| REQ-MODERNIZATION-005 | No contradiction. Its note of CR-018 states the switch-off as a deliberate change and keeps AC-4, the broadcast, out of it |
| REQ-MODERNIZATION-020 | Fact 12 agrees with A2 and A3 |

## 8. The story's front matter

**Observation O-1 (open since the first pass).** The story still has `integration_contracts: []`, although ruling 137 accepted adding CNTR-MODERNIZATION-004 (SC-6).

**Do the gate's rules require the field?**
- This gate has no rubric of its own in the pipeline. The framework's contract gate blocks a story with "cross-boundary scope" and an empty list; the reviewer's role definition asks for a filled list when a story crosses a component boundary.
- The sprint plan (Revision 4) ruled that U-083 "does not cross a component boundary in the sense of the gate". The contract, however, calls itself a contract "across one internal boundary (core ↔ app)", and this story adds an operation to it. By that reading the field is required.
- What the rule protects is given: the contract exists, is approved, covers the operation by name, and story and plan both name it. So this is not a FAIL. **Fill the field before the build;** stories U-076 and U-077 have it.

## 9. Recommendations

| # | What | Place in the plan | When |
|---|------|-------------------|------|
| R-1 | Known-limit sentence in Rule 4a, and the half-sentence in limit (2) of Rule 4b; name the break of Rule 4a | 8.1 (add Rule 4a), 8.2, SC-8 | At the close, with the close-out edits |
| R-2 | BUG-043: an item and a criterion for SR-2 under "Never"; ruling 171 into the appendix | SC-8; section 9, "Hand-over" | At the close at the latest |
| R-3 | The pointer in the v4 changelog, item 7; both changelog corrections recorded in CR-018 | 8.2, "Together with X-5b"; S27 | With X-5b |
| R-4 | When the contract is next changed: a call of the port does not wait for WorkManager; an unreadable state cancels nothing by state | 2.1; 8.1 | Optional |
| R-5 | `scheduleRegular()`'s javadoc: the condition on the fallback, as E-11 gives it for the boot path | 3.1, E-11 | With the next edit of the port; not now, it would change a checked blob |
| O-1 | `integration_contracts: [CNTR-MODERNIZATION-004]` | SC-6 | Before the build |

None changes a step, a blob or a count of the build.

## Not verified

- That the code compiles and the tests give the stated results; the failing sets were not derived again.
- The WorkManager facts L1 to L18: taken from the plan, not read again in the library.
- Sections 9a and 10 of the plan: not part of this check.

## Phase Completion Report
---
story_id: "U-083"
phase: "plan-gate/contract-verification"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-083/contract-verification.md"
story_status: "in-progress"
current_build_phase: "plan-gate"
errors: []
---

## First pass

Iteration 1 (2026-12-23T03:45:00Z, plan blob `dd022b70b23f2d5874523ea95cc2a6769aa28518`, base `df94dd41`): **PASS**, no blockers, four observations.
O-2 and O-4 were taken up by Amendment A1 and O-3 by ruling 137; O-1 (the story's front matter) is still open. This report replaces that one, which stays in the history of this file.
