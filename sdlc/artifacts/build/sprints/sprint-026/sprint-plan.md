---
status: active
artifact_type: sprint-plan
execution_mode: parallel
id: sprint-026
sprint: '026'
updated_at: '2026-12-27T13:24:53.758Z'
---

# Sprint Plan: Sprint 026

## Goals
- End the block that one failed opening of the credential store puts on backups and restores for good, and remove a password that an interrupted migration left readable (BUG-048).
- Make a restore look at every message of the backup, and say truthfully how many it restored, found already there, could not restore and did not look at (U-090; BUG-018, BUG-036, BUG-040 item 2).
- Give the SMS role back as soon as a restore has really ended, also when the app is not on the screen, and leave a notification of the result (U-091; BUG-040 item 1, BUG-058 AC-1).
- Make the app look at each start for messages that no backup has taken, and plan the usual delayed backup for them (U-092; BUG-062, direction 1).
- Clear the small debts of the build and its tests, and start the shrunk release build once on the virtual device (U-093; BUG-039).

The content and the order are the product owner's decisions of 2026-12-27 and the orchestrator's rulings 253 to 257 (Records 110 and 111 of the decision appendix `sdlc/artifacts/build/feasibility/U-062/thunderbird-mail-libraries-feasibility-analysis.md`; CR-028; the items' Implementation Notes).

## Start condition

Met: sprint 025 is complete at `7c0f15c2`, U-073 its last item.

## Stories

| Story ID | Title | Platforms | Dev Agent | Model | Assigned To | Depends On | Status | Priority |
|----------|-------|-----------|-----------|-------|-------------|------------|--------|----------|
| BUG-048 | One failed opening of the credential store blocks manual, incoming and broadcast backups and every restore for good; a password left readable by an interrupted migration is never removed | - | developer | sonnet | (unassigned) | U-073 (order) | in-progress | high |
| U-090 | A restore examines every message and ends with its true result | - | developer | sonnet | (unassigned) | BUG-048 (order) | planned | high |
| U-091 | A restore ends with a notification of its result, and the SMS role goes back as soon as the restore has really ended | - | developer | sonnet | (unassigned) | U-090, BUG-048 (order) | planned | medium |
| U-092 | At its start the app plans a backup for messages not yet backed up | - | developer | sonnet | (unassigned) | BUG-048, U-090, U-091 (order) | planned | medium |
| U-093 | The small debts of the build and its tests are cleared, and the shrunk release build is started once on the virtual device | - | developer | sonnet | (unassigned) | U-073, BUG-048, U-090, U-091, U-092 (order) | planned | medium |

## Execution Waves

| Wave | Stories | Dev Agent(s) | Can Parallel? | Gate |
|------|---------|--------------|---------------|------|
| 1 | BUG-048 | developer | No (single story) | wave-gate |
| 2 | U-090 | developer | No (single story) | wave-gate |
| 3 | U-091 | developer | No (single story) | wave-gate |
| 4 | U-092 | developer | No (single story) | wave-gate |
| 5 | U-093 | developer | No (single story) | wave-gate |

## Dependency Graph & Wave Assignment

- **Order:** BUG-048 (wave 1) -> U-090 (2) -> U-091 (3) -> U-092 (4) -> U-093 (5), strictly serial. In the execution plan each item depends on the one before it. The order is ruled (ruling 254), not only derived: in the front matter U-091 depends on U-090; U-092 on BUG-048, U-090 and U-091; U-093 on U-073 (done), U-090, U-091 and U-092; BUG-048 and U-090 name no dependency.
- **No circular dependencies:** every dependency points to an earlier wave or to sprint 025.
- **`parallel_eligible`** is `true` in BUG-048, U-091 and U-092. It is left as it is; the waves of this plan carry the order.
- **What a later wave takes from an earlier one:** U-091 takes the states, counts, reasons and the checkpoint of U-090 (its IC-4); U-092 stands beside BUG-048's step at the start (its AC-10) and U-091's end part (its AC-12); U-093 checks on the device what the four items before it leave.

### Contract gate

All contracts named below are `approved`. No CONTRACT GATE BLOCK. **Each item that changes what a contract says gets its change record before the code** (ruling 253); no build starts until that record is `implemented`.

| Item | Contracts | Change record |
|------|-----------|---------------|
| BUG-048 | CNTR-MODERNIZATION-003 (changed), CNTR-MODERNIZATION-004 (no sentence changes) | CR-028, `implemented`. At the close, by ruling 256: the last note of CNTR-MODERNIZATION-003 and one clause in CNTR-MODERNIZATION-006 |
| U-090 | CNTR-MODERNIZATION-004, CNTR-MODERNIZATION-007; CNTR-MODERNIZATION-006 only if its plan adds fields | Still to be raised; also a dated note in DES-MODERNIZATION-005 |
| U-091 | CNTR-MODERNIZATION-004, CNTR-MODERNIZATION-006, CNTR-MODERNIZATION-007 | Still to be raised, on the text that U-090's record leaves |
| U-092 | CNTR-MODERNIZATION-004 | Still to be raised; DES-MODERNIZATION-005 follows |
| U-093 | CNTR-MODERNIZATION-003, CNTR-MODERNIZATION-004: checked on the device, not changed | None needed, by the story's own search |

### Coverage and completeness

- The requirements (REQ-MODERNIZATION-004, -005, -013, -015, -016, -017, -020) and designs (DES-MODERNIZATION-004, -005, -007) that the items name are `approved` (each file's status read).
- The four stories were reviewed before this plan; the findings are taken in (ruling 255). The Solution Architect completeness check was not run as a separate delegation, and no alignment audit is recorded in the items; both are left to the plan gates of each item, as in sprint 025.
- **Between wave 2 and wave 3** the tree is valid, but "Stop" can still leave a restore in a call for minutes, and after Home the role stays until the app is opened (U-090, Scope Concern 2; Record 111). U-091 ends both.

### File-Overlap Advisories

None within a wave: each wave holds one item (`metadata.file_overlap_flags` is `[]`; the `detectFileOverlaps` module was run over the five items). Files that several waves change, from the items' "Affected Code"; each planner reads the line references again at the start:

| File | Items, in order |
|------|-----------------|
| `App.java` | BUG-048, U-091, U-092 |
| `service/RestoreWorker.kt` | U-090, U-091 |
| `activity/MainViewModel.kt` | U-090, U-091, U-093 |
| `activity/StatusPreference.java`, `res/values/strings.xml` | U-090, U-091 |
| `mail/transport/MailTransport.java` | U-090, U-091 (comment) |
| `scheduler/WorkManagerScheduler.kt` | U-090 (comment), U-092, U-093 (comment) |

## Notes

- **Serial, one checkout.** One Gradle at a time; each item is committed before the next starts.
- **Device checks** are run by the orchestrator only, on `Pixel_9_Pro` (Android 16), after the reviews. No system setting is changed and no password is typed.
- **Trial app (U-093):** the product owner allows the shrunk release build with an id of its own to be installed on `Pixel_9_Pro`; it is removed afterwards (Record 111). Nothing goes on the owner's phone in this sprint; which build does, and with which key, is put to the owner when DC-7 has passed.
- **Open to the product owner, not blocking:** an overall limit for the time a restore may hold the SMS role after a lost connection (proposed: about 10 minutes without progress; ruling 257). Until there is an answer U-091 is built without it. It is needed before U-090 is planned (Record 112).
- **Working assumptions** of the items stand and are named to the owner at each close (ruling 254).
- **Lint:** U-093's AC-4 may be taken forward by a ruling if lint turns red earlier only because a tool has a new release.
- **Outside this sprint:** BUG-043; the rest of BUG-058 (only its AC-1 is in U-091; what a lost connection does to a restore is in U-090); BUG-042, item 2 (the way out when the store can never be opened again); targetSdk 37; the newer mail library.
- **Assignment:** `sdlc/config.yaml` names no team members, so Assigned To is `(unassigned)`. The items carry no point estimate.

## Audit: Agent Resolution Log

| Artifact | Field | Priority | Source | Value |
|----------|-------|----------|--------|-------|
| BUG-048 | agent | 3 | {plugin_cache}/registries/pipelines/story-build/process.yaml | amp/agents/developer |
| BUG-048 | model | 2 | sdlc/config.yaml | sonnet |
| U-090 | agent | 3 | {plugin_cache}/registries/pipelines/story-build/process.yaml | amp/agents/developer |
| U-090 | model | 2 | sdlc/config.yaml | sonnet |
| U-091 | agent | 3 | {plugin_cache}/registries/pipelines/story-build/process.yaml | amp/agents/developer |
| U-091 | model | 2 | sdlc/config.yaml | sonnet |
| U-092 | agent | 3 | {plugin_cache}/registries/pipelines/story-build/process.yaml | amp/agents/developer |
| U-092 | model | 2 | sdlc/config.yaml | sonnet |
| U-093 | agent | 3 | {plugin_cache}/registries/pipelines/story-build/process.yaml | amp/agents/developer |
| U-093 | model | 2 | sdlc/config.yaml | sonnet |
