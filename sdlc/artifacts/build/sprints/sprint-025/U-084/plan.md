---
artifact_type: plan
story_id: "U-084"
gate_id: "planning"
checkpoint: "planning"
verdict: "PASS"
agent: "Solution Architect"
timestamp: "2026-12-24T03:07:32Z"
iteration: 1
amendment: "A8"
base_commit: "6df7393f"   # PLAN_HEAD of iteration 1; Amendment A7 was written at 1c35323b, where every start blob is met; the start commit is read at I0
contracts_verified: []    # the story crosses no contract boundary (section 12)
risks_identified: 10
---

# Implementation Plan: U-084 — A Restore or a Reset That Overlaps a Backup Loses No Late SMS, Lowers No Watermark and Causes No Second Upload; the Look-Back's Log Line and Comments Are True (BUG-031, items 4, 5, 6, 7, 8 and 10)

**The fix in short.** A backup reads the watermark, the marker and the record once, together, under the record's lock, and uses that watermark for both of its
queries. While it chooses its SMS it also hears of every entry anybody writes to the record, even one that is pruned again at once, and passes over the SMS these entries stand for. The restore's raise of the watermark is compared and written
under the same lock. While an entry above the watermark is known, the forward query has no `LIMIT`, and the per-run limit is applied to the rows that are left. If the watermark has been raised meanwhile, the SMS today's code would have taken go first, in the choice for the limit's places and in the order of upload. The log line tells an advanced watermark from one that stays.

**The story is split (ruling 139).** This plan covers the story's own 13 criteria and **item 10** of BUG-031: 22 tests (17 red, 5 guards), 20 injections, 8 re-runs, **33 Gradle runs in two sessions** (since Amendment A7). Story U-085 takes the rest; section 10 was its brief.

**Planning state.** Code was read with `git show HEAD:<path>` at `6df7393f`. The working tree under `app/`, `app/build`, `gradle/` and the build files were not read. Nothing
was run with Gradle. Line numbers are those of `6df7393f` unless stated otherwise; the tools locate places by text.
**Amended (A7) at `1c35323b`,** the documentation commit on top of the one that closes story U-082: the seven production files are the predicted start texts, blob for blob. `app/build` was read for class files and the last coverage report only.

Short names, under `app/src/main/java/com/zegoggles/smssync/`: `Fetcher` = `service/BackupItemsFetcher.java`, `Builder` = `service/BackupQueryBuilder.java`, `Prefs` =
`preferences/DataTypePreferences.java`, `Window` = `preferences/SmsBackupWindow.java`, `BW` = `service/BackupWorker.kt`, `RW` = `service/RestoreWorker.kt`. W is the six-hour
look-back, D the fixtures' base date.

## Amendment A8 (2026-12-24, after the plan review of A7; ruling 174; before the build)

Plan review of A7 (blob `b0d21d2c…`): **PASS**, no blocker, three "should", seven "could", four observations. **Ruling 174** accepts SC-12 and SC-13; SC-14 is on the owner's list and is decided with story U-086. The changes are worked into the sections, whose text governs.
**No file text of the build has changed.** F-1 `9e40da70…`, T-1 `47c9c9ec…`, T-2 `12173e4a…`, E-1 to E-32, the seven production end blobs, all 28 injections with their blobs and failing sets: byte for byte those of A7. The damaged characters of C-1 stood in one sentence of 10.1 and in no text the tools read. **The counts are unchanged:** 22 tests (17 red, 5 guards), 20 injections, 8 re-runs, 33 Gradle runs (4 and 29), 1017 tests at the end.
What did change besides this plan's own wording: two of the twelve new texts for the design (C-6, C-9), so its blob after the change record is `d8200810…` (was `b3657378…`).

(C-1 to C-7 in the first column are the review's findings, not the edits of 10.2.)

| Finding | Taken? | Change, and where |
|---------|--------|-------------------|
| S-1: two sentences on failed queries contradict the code | Taken, in the review's words | Edits C-6 and C-9, the sentence on the merge and the table in 10.2; SC-13. Read again in `BackupItemsFetcher.java` at `1c35323b`: `error querying DB` stands once, in `performQuery` (`:270`), which serves the first-run SMS, MMS and call-log queries (`:57`), the forward SMS query (`:114`) and the newest date of any type (`:242`); it is written only if the failure has an exception as its cause, so a query that returns no cursor leaves no line. The seed and window queries go through `queryOrFail` and always leave their own warning |
| S-2: claim C8 is wider than its test | Taken | 11a, table and skeleton |
| S-3, O-3: the owner's advice | Taken | 10.4: a restore beside an unseen backup can also cost an SMS; what "Done" and the line about no items are worth (BUG-045); the warning at "Reset"; a backup that another app starts |
| O-1: ruled concerns read as open | Taken | Section 9, SC-12 to SC-14; Verdict; the line under A7's table |
| O-2: the story's note counts eight corrections and one note | The orchestrator's file; the sentence for it is in 10.4 | Design: ten edits. Requirement: two notes |
| O-4: nothing has run on Robolectric | No change asked | D6, D7 |
| C-1: damaged characters | Taken | 10.1 |
| C-2: I2 could pass without the regression set | Taken, text only | I2; D7 |
| C-3: a misleading reason in T-2 | Taken, text only | D10 |
| C-4: old texts that end in the middle of a line | Taken | 10.1 |
| C-5: the rule for the documents | Taken | Section 11, Constraints |
| C-6: the lock test of U-070; no deadlock | Taken | 11a, "Not claimed" |
| C-7: claim C11 | Taken | 11a, table and skeleton |

## Amendment A7 (2026-12-24, before the build, after stories U-081, U-083 and U-082)

Written at `1c35323b`. **None of the three stories made a production edit, a planned test or an injection of this plan wrong:** the seven start blobs are met (`BW`'s, until now only predicted, included), each of the 32 old texts stands exactly once, and the edits give the same seven end blobs. The changes are worked into the sections; the text there governs. A1 to A6 below keep their words, counts and run figures of their time.
**Unchanged, byte for byte:** E-1 to E-32, all seven end blobs, the 18 injections M-G1 to M-G18 and the eight re-runs with their blobs and failing sets, the selection rule (ruling 153), the figures of 2.5.
**Changed blobs:** F-1 (`9e40da70…`, was `de3c63c8…`: two tests added, one helper moved), T-1 (`47c9c9ec…`, was `9d020c90…`), T-2 (`12173e4a…`, was `fa77a8f6…`). **Added:** M-G19 `95080bae…`, M-G20 `acfcbe64…`.
**Counts now:** 22 tests (17 red, 5 guards), 20 injections, 8 re-runs, **33 Gradle runs in two sessions (4 and 29)**, 1017 tests at the end (995 + 22).

| # | Point | Change | Place |
|---|-------|--------|-------|
| 1 | Start state | `START` must descend from `1c35323b`; ten stories are read as `done` from the commit; `C0` 995 is a condition; `BW`'s start and end blob are fixed values; the tool also checks the four fixture files F-1 uses. No absolute count stated against an old base is left outside A1 to A6 and section 13 | L1, L2, L11; 3; I0; D1, D2 |
| 2 | Existing tests that could turn red | Searched, class by class: **none is affected** by reading. Proved early: the **whole suite** runs at I3 on the complete change, before pristine copies and injections (1017, 2 skipped). It replaces I3's targeted run, so it costs no run more | 5.2; I3; D7 |
| 3 | Regression set | `UpgradeSeedLockTest` and `AutoBackupOffRunTest` added (`SmsProviderFaultsTest` was in it). It runs at I2, where every change of behaviour is made. **No injection run uses it,** so none becomes longer | 4.0; I2; I5 |
| 4 | U-082's QA, F-1 | The edits keep the method right: the query stays inside the `try` whose `catch` closes the window cursor. Guard `forwardQueryThrows_windowCursorClosed` in F-1, green at the start; M-G19 is QA's own fault QA-1 | F-1; 5.1; I5 |
| 5a | Refresh, refusal, work folder, hooks | As in U-082: `ref` after every run, also in the injection script and in `judge`; the folder is named by the brief; the hooks' files are nobody's. Every `git status` names paths under `app` or the build files. D12 now names the two forbidden options and tells a refusal from a stack-trace line; D15 (hooks) and D16 (no work folder) are new, and the old D15 (a flicker) is now D17 | 4.0; T-2; section 7 |
| 5b | Verdicts, reasons, the blind spot | **This plan's tool had it in every mode:** `check` looked only at the classes it expected, so a failure in another class of I3's run would have ended in "matches"; nothing compared Gradle's exit code; reasons were checked in the red run only; a skipped test counted as a failure. Now every class that ran is judged, `judge` wants the right exit code and no refusal, each expected failure has its reason, and an injection ends `detected`, `survived` or `not conclusive`. New: `red`, `SUITE`, `next`, `r2` | T-1, T-2; 4.0; I5; D10, D10a, D11 |
| 5c | Truth 1.4.5 (ruling 168) | **Neither the old nor the new tool judges by the class name;** the new one prints it for the reader | L14 |
| 5d | Coverage | `preferences` 451 or 446 of 549 at the start, 476 or 471 of 574 at the end; the story's own effect is read from the class rows, which do not flicker | L16; I0; I6 step 2; D5 |
| 5e | APK, device | No step compares APK hashes. The device criterion AC-13 is "not run: not reachable"; nobody runs a device step, and the orchestrator needs none | 4.0; 6.1 |
| 6 | Sessions | Two, each with a fixed end; the log begun at I0 with "Hand-over"; what the next session runs first; `u84 next`; the safe points | I0 step 4; I4, I5; 11.1 |
| 7 | Runtime claims | Eleven claims, each with its probe, the list of what is not claimed, and the skeleton. **One claim of 2.2 had neither a probe nor a true reason:** that a look at the known entries and a write from another thread exclude each other. Without the lock all 21 other tests pass, and a probe is possible: `lookDuringAWrite_waitsForItsEntry` with M-G20. What each figure and claim rests on is said there | 11a; 2.2; F-1; 5.1; SC-12 |
| 8 | The owner's advice | Corrected: a running automatic backup goes on unseen after the switch-off. Of this plan's own statements three needed the exception (2.5, 10.5, 10.6); none of the figures does | 10.4; 2.5 |
| 9 | One change record | Every old and new text of design D14 and REQ-MODERNIZATION-020, U-082's H-1 and H-2 merged in: twelve edits, tried together in a scratch copy | 10.1 to 10.3 |
| 10 | Hand-overs | U-085 and U-086 have story files since; those govern. Section 10 says what was decided there and what U-082 and U-083 added | 10, 10.6 |
| 11 | Found on re-reading | `git diff --name-only` checks and the AC-9 lines hold. `UpgradeSeedLockTest` stays true: the added reading of the marker comes before its seed query. U-082's thirteen injections are still detected on this story's end text (simulation). The two workers now compile for real with this plan's edits (S38); until now stand-ins were used | 5.2; section 13 |

**For the orchestrator:** no finding on a production edit. Three scope concerns, SC-12 to SC-14 (section 9). *(Since then ruling 174 has accepted SC-12 and SC-13; A8.)*

## Amendment A6 (after the re-check of A5; rulings 153, 157 and 162)

Reports on A5 (blob `bdcf242a…`): plan-review FAIL (B-7), expert-depth-check PASS with recommendations, contract-verification PASS. **Text only: no edit, test, tool, blob or run count changes.** Kinds A to D and the sentence of 2.5 are confirmed by the gates' own generators and stay.

**B-7 is right.** "Without a restore only late SMS are lost" overlooked two SMS with exactly the same date; my orders gave every SMS a date of its own. With equal dates added (2.5, "Equal dates"):

> Without a restore an SMS is lost only if it became visible late, **or if another backup uploads an SMS with exactly the same date while a backup chooses; and then only with a per-run limit, or if an upload ends early.**

**The question on the code: plan and code say the same, "above" means a later date.** `chooseBesideARaise` counts a row as above the raise by `countAbove`, which compares with `>`; its comment and 2.3 say "above". An SMS dated exactly at the raised watermark is therefore one of "the others": after those above it, oldest first. Only when a run *begins* with that watermark is such an SMS late-visible (`date <= ?` in the window query), and then it goes first. It is a property, now stated in 2.3, not a difference.

| Finding | Change, and where |
|---------|-------------------|
| B-7 | The sentence stood in: A5's third bullet; 2.5, "When two backups can overlap" (with a wrong reason for O-D3); 10.4, the owner's text and the note on the rulings; the verdict. All corrected. Checked and still right: 2.5 and 10.6 on what the next story takes away, SC-11 |
| The review's T1 | It loses b as stated, but only if a is stored between today's two first readings of the second backup, or if a third backup chooses: kinds A and D, or D alone. Without either, today's code loses b too. T2 is kinds B and D, as stated |
| O-E1; depth S-11 | 10.4, the owner's text |
| O-E2 to O-E4; depth S-12, S-13, C-11, C-12, C-14; contract, section 3 | 10.6 |
| O-E5 | A5's second bullet |
| O-E6 | No change asked |
| Depth C-13; contract on AC-19 | 10.5 |
| Declined | Nothing |

## Amendment A5 (after the re-check of A4; rulings 153, 155 and 157; its sentence on losses without a restore is corrected by A6)

Reports on A4 (blob `0504f5f0…`): plan-review FAIL (B-6), expert-depth-check FAIL (M-6), contract-verification PASS. **Text only: no edit, test, tool, blob or run count changes**; every embedded block is byte-equal to A3's and A4's. Where the amendments differ from the sections, the sections govern.

**Both gates are right, and it is one cause.** My second backups took fixed steps after they had chosen. Now every backup of an order runs the real fetch and upload path in a thread of its own on one common clock, and each upload takes time, so another backup can choose before, inside and between the steps of this one. All fixed cases of both gates come out as the gates say. New in 2,280,000 orders:

- **B-6 and M-6 are one kind:** another backup chooses its SMS while this one is choosing or uploading. It is wider than either wording: **it also happens one after the other,** when both choose beside the same restore. There are four kinds again, now lettered, because 2 and 4 of A4 were one circumstance with and without a limit:

| A5 | A4 | |
|---|---|---|
| **A** | 1 | a write inside today's first reading |
| **B** | 2 and 4 | the upload ends early |
| **C** | 3 | an SMS becomes visible after **a** backup has asked |
| **D** | - | another backup chooses (B-6, M-6) |

- **The sentence that was not true** ("If the upload does not stop, then without a limit and without a Reset nothing is lost that today's code keeps") now reads: *Without a limit and without a Reset nothing is lost that today's code keeps, if no upload ends early and no SMS becomes visible after a backup has asked.* 0 of 526,441 orders, 346,922 of them with another backup that chooses meanwhile or afterwards. A second backup alone does no harm without a limit if no upload ends early; it does so together with a late SMS (B-6's case X2).
- **Without a restore every SMS lost had become visible late** (165 of 165), in orders in which no two SMS share a date; without a late one 0 of 533,675 such orders lose more or another SMS. For equal dates see A6.

| Finding | Change, and where |
|---------|-------------------|
| Plan review B-6; depth M-6 | 2.5, SC-10, SC-11, 10.4; fixed cases X1, X2, M-6 |
| Plan review, point 3; O-D2, O-D3, O-D4 | 2.5, "When two backups can overlap" and "A backup that is stopped" |
| O-D1 | 2.5, kind B: "or a later write does it" |
| O-D5, O-D6; depth S-9 | 10.4, the text for the owner and the note |
| Depth S-8 | 2.6 and SC-11: the true reasons for not taking the cure |
| Depth S-10, C-9, C-10; contract, section 3 | 10.5 |
| Contract: weak pointer "next note but one" | 10.4 |
| Ruling 157 | 10.6, the brief for "backups wait for one another" |
| Declined | Nothing |

## Amendment A4 (after the re-check of A3; ruling 153; its kinds, its answer to ruling 150 (a) and its reason against the cure are corrected by A5)

Reports on A3 (blob `0c66fb3e…`): plan-review FAIL (B-5), expert-depth-check FAIL (M-4, M-5), contract-verification PASS (two texts). **Text only: no edit, test, tool, blob or run count changes.** After this amendment the selection rule is frozen (ruling 153). Where A1 to A3 below differ from the sections, the sections govern.

**How a stop is counted.** *In the code* (`BW`, `backupCursors`, read at HEAD): the loop takes one row at a time, converts it, opens the folder, makes one `appendMessages` call and stores the watermark. A lost connection ends the call in flight with a `MailException`; a stopped job ends at the next `ensureActive()`; a dead process ends anywhere. What counts is therefore the number of uploads, whatever they carry. An old SMS that the start text uploads again is a full append like any other. *In the generator,* two modes:
"after k new SMS" (A3's only mode; the start text's repeated uploads cost nothing there) and, new, **"after k uploads of any kind"**, the one that matches the code.

| Ruling 150 (a): no limit, no Reset | Orders | More lost / another |
|---|---|---|
| The upload does not stop | 139,967 | **0 / 0** |
| It stops after k uploads of any kind (the code) | 90,220 | **46 / 6: (a) does not hold** |
| It stops after k new SMS | 59,903 | 1 / 0; the one is a fault of that mode: it counts an SMS as new that the seeding declares backed up |

**M-4 is confirmed** with the real classes, and with two backups alone as well (2 of 10,065 orders). **Its cure is not taken,** by the condition set: it must hold in both modes. The two modes contradict each other. After one upload, the first asks for the oldest waiting SMS where today's run uploads an old one again, the second for the one above the raise. No order of upload can do both. What remains is stated as kind 4 (2.5), and SC-11 asks for the ruling. The figures:

| More / another | A3 | Depth check's cure, corrected (see 2.6) |
|---|---|---|
| No limit, stops after k uploads of any kind | 46 / 6 | 14 / 0, all kind 3; without arrivals 23 / 2 → **0 / 0** of 60,327 |
| With a limit, the same | 82 / 6 | 66 / 5 |
| No limit, stops after k new SMS | 1 / 0 | 3 / **381** |
| With a limit, the same | 11 / 30 | 16 / 198 |
| Ordinary runs, seeding, kinds 1 and 3 without a stop | | the same as A3 |

| Finding | Change, and where |
|---------|-------------------|
| Depth M-4 | Above; 2.5 kind 4, 2.6, SC-11; fixed case |
| Depth M-5; plan review B-5 | The four kinds of 2.5, SC-10, 10.3, 10.4 reworded. *The disagreement on kind 2 is the stop mode:* "always another SMS" was true of the old mode only |
| Two backups without the owner | 2.5, "When two backups can overlap" |
| Contract: AC-9, AC-11, late SMS first; (d) | 10.3, 10.4 |
| Plan review O-C1 | 2.3: the reason is corrected |
| O-C2 | 2.5, "What lost means": an SMS that a seeding declares backed up does not count, the seeding of a second backup included |
| O-C3 | The generator puts a restore and a second backup inside the first reading |
| O-C4 | No change asked; the same picture here |
| O-C5 | SC-10 |
| Depth C-8 | 2.5, "The seeding run" |
| Depth, section 3 (seeding counts SMS nobody backed up) | Section 10, item 14 |
| Depth, section 4 (the price of the upload order) | 2.3 |
| Depth, section 5; ruling 153 | 10.5, the brief for the root cure |
| Declined | Nothing, except the cure of M-4, by its condition |

## Amendment A3 (after the re-check of A2; ruling 150; its answer to (a) and its kinds are corrected by A4)

Reports on A2 (blob `977d0162…`): plan-review FAIL (B-2 to B-4), expert-depth-check FAIL (M-2, M-3), contract-verification PASS (three texts). **Where A1 and A2 below differ from the sections, the sections govern.** The generator now has the four situations it lacked: the seeding run, a restore inside the first reading, an upload that stops after any number of new SMS, an SMS that arrives after the query with any date; and all of them together with a second backup.

| Ruling 150 | Answer |
|------------|--------|
| **(a)** Without a limit and without a Reset, no order loses more | **Yes.** 173,790 orders: 0 lose more, and 0 lose another one. A2 did not meet it: 12 orders lost more and 261 another one, all with an upload that stopped. The cure is the order of upload: SMS above the raise first |
| **(b)** With a limit, exactly | Three kinds, 2.5: 2,355 orders of 346,210 lose more, 216 another one; 62,744 lose fewer. The predicate gives each of the 2,715 SMS and none besides |
| **(c)** The seeding run | **Cured,** with the depth check's rule: 53,205 orders with a limit, 0 and 0 (A2: 107 and 9) |
| **(d)** Beside a Reset | Three kinds, 2.5, SC-9, 10.4; the later story: section 10, item 12 |

| Finding | Change, and where |
|---------|-------------------|
| Depth M-2; plan review B-2, second row (P3) | E-7, E-10, E-27 to E-29, new E-31; guard `raiseDuringTheSeedQuery_…`; M-G17; 2.3 |
| B-2, first form (P1) | Kind 1 of 2.5; SC-10 for the ruling |
| B-3 | Cured, not only stated, because with a second backup beside it A2 lost **more** without a limit: E-28, E-29, new E-32; guard `uploadStops_…`; M-G18. With a limit kind 2 of 2.5 is left |
| B-4; depth M-3 | 2.5, SC-9, 10.4 (d) |
| O-B1 | Needs a limit: kind 3 of 2.5 |
| O-B2 | The comment above `chooseBesideARaise` is rewritten (E-29) |
| O-B3, O-B4 | SC-4, SC-9; 2.5, kind 1, and "The seeding run" |
| O-B5 | No change asked |
| O-B6 | The sentences of 10.4 name their scope |
| Depth S-6 | 2.5, "What remains" |
| Depth C-7 | 2.2, table |
| Depth on Skip and on two second backups | 2.5 says how the generator cuts them |
| Contract: 10.3 with AC-6, "What stays possible", (d), "new methods", the line number | 10.3, 10.4, section 10 |
| Declined | Nothing. One further improvement was tried and is **offered, not built** (SC-10) |

## Amendment A2 (after the re-check of A1; ruling 146; its bound is restated by A3)

Reports on A1 (blob `5341de2f…`): plan-review FAIL (B-1), expert-depth-check FAIL (M-1), contract-verification PASS (two texts). All say the same: the loss A1 leaves is wider than its SC-8. Ruling 146 withdraws ruling 145. **Where the text of A1 below differs from the sections, the sections govern.**

**What my first enumeration lacked:** more than one waiting new SMS, so no genuine SMS could take a place of the limit; a second backup and Skip; SMS that arrive during the run; limits above 2; first raises below six hours beside a second waiting SMS. It had one restore against one backup, and only restored rows took places. "All of the kind above" was true of its sets of dates, not of the code.

**What is built.** The depth report's third way (R-1), and one rule more, because the third way alone does not meet the bound of ruling 146:

| Text (real `Fetcher`, `Prefs`, `Builder`, `Window`, cursors; 500,000 random and 180,180 exhaustive orders without a Reset, the same for every text) | **More** SMS lost than on the start text | **Another** SMS lost, same number | Fewer lost | Restored SMS uploaded in | Limit exceeded in |
|---|---|---|---|---|---|
| A1 | 6,764 orders | 12,536 | 98,252 | 34,277 | 0 |
| the third way alone | **212** | 14,348 | 106,872 | 0 | 0 |
| **A2** | **0** | **0** | 100,121 | **0** | **0** |

The 212: the run gives a place to an older SMS that somebody else takes care of anyway, a second backup that had already chosen it, or Skip; the newer SMS waits and is lost. So A2 gives the places **first to the SMS above the raise, as today's code does, and what is left to the oldest of the others.** Then no SMS waits that did not wait before. **The bound holds, and more: in none of these orders is any single SMS lost that the start text keeps.** Price against the third way alone: it saves somewhat fewer SMS (100,121 instead of 106,872 orders better than today).

| Finding | Change, and where |
|---------|-------------------|
| Plan review B-1; depth M-1, R-1 | The mechanism: E-1, E-5 to E-10, E-21 to E-30; 2.1 rows 12 to 14, 16; 2.2, 2.3, 2.5, 2.6; seven tests; injections M-G12 to M-G16; SC-8 is no longer a request |
| The cases of both gates | Fixed rows of 2.5; four of them are tests |
| Plan review O-A1, O-A2 | SC-8, 10.3, 10.4, the verdict |
| O-A3 (no test for F2) | One was added all the same: the order of the places is now a rule (`raiseDuringWindowQuery_…`) |
| O-A4 (Reset) | 2.5, SC-9, 10.4 |
| O-A5; "the added reading does not take the lock" | 2.2 says for each reading what it locks |
| Depth D-1, D-2 | Section 10, row 11, and 2.5; 2.6 |
| Contract: two texts | 10.3 and 10.4, rewritten for what is true now |
| Declined | Nothing |

## Amendment A1 (after the plan gates; its figures and SC-8 are superseded by A2)

Gates on iteration 1 (blob `44952ba4…`): plan-review PASS (O-1 to O-7), contract-verification PASS (its sections 3, 5 to 8), expert-depth-check PASS (S-1 to S-4, C-1 to C-6). Ruling 139 accepts the scope concerns. The changes are worked into the sections, whose text governs.

**Depth S-1 is real, reproduced with the production classes.** Limit 2, watermark D, a new SMS at D + 2 h. During the window query a restore inserts D + 1 h and D + 1 h 30; after the run it raises the watermark to D + 10 h.

| Text | First backup uploads | Later backups | The new SMS |
|------|----------------------|---------------|-------------|
| start | the new SMS (its forward query starts at the raised watermark) | nothing | uploaded |
| iteration 1 | **nothing:** `LIMIT 2` returns the two restored rows, both are dropped | nothing | **lost** |
| this amendment | the new SMS | nothing | uploaded |

Cure (E-9): the record is read again just before the forward query and joined to the first reading. What is left, compared with the start text in 490,776 orders: 2.5 and SC-8 (superseded).

| Finding on iteration 1 | Change of A1 |
|---------|-------------------|
| Depth S-1; contract 5, outcome 2 | E-9 changed. Not the report's exact line: its reading decides about the `LIMIT` only, this one is also part of the comparison, which leaves 2,948 instead of 9,512 orders that lose an SMS the start text keeps. Guard `restoredRowsAboveTheWatermark_duringWindowQuery_newSmsUploaded`; injection M-G11; 2.1 row 16, 2.2, 2.3, 2.5, 2.6 |
| Depth S-2; plan review O-1; contract 5, outcome 1 ("no worse than today") | 2.1 rows 12, 13; 2.5; R1; sentence for the story in 10.4 |
| Depth S-3 (positions over several pages) | 2.1 row 11, 2.5; handed over in section 10 |
| Depth S-4; plan review O-2 (inexact comments) | E-5, E-6, taken now because the blob changes anyway |
| Depth C-1 (name of the design, ABA, the shared preferences object) | 2.2 |
| C-2 (reason for row 13) | 2.1 row 13, 2.2 |
| C-3 (the helper gives up silently) | F-1: `startAndWait` fails |
| C-4 (cost without `LIMIT`; a stopped job) | R3 |
| C-5 (source for the lock) | 2a |
| C-6 (M-L8a first) | I5 |
| Plan review O-3 (`RestoreWorker.kt` comment) | Section 10. Not here: AC-10 |
| Plan review O-4 (U-083 is gated) | L2, R6, SC-6 |
| Plan review O-5 (second thread under Robolectric) | R2, unchanged: it was named there |
| Plan review O-6 (the unlocked -1 marker and the comment on `getSmsBackupState`) | E-1's comment names the exception; the write itself: section 10 |
| Plan review O-7 (a mismatch of M-L8a) | D10 |
| Contract 6 (REQ-020), 7 (D14), timing | 10.1, 10.2, 10.3; section 12 on AC-21 |
| Contract 3 (SC-7, third remark) | 2.5, 10.4 |
| Contract O-1 (Record 41), O-2 (BUG-031 cites section 10 for item 12), O-3 (pointers) | The orchestrator's files. Item 12 now stands in section 10, so the citation is right |
| Contract O-4 (the -1 marker is in no story) | Section 10 |

**Declined: nothing.** Changed with the texts: `Prefs`, `Fetcher`, F-1, T-1, thirteen injection blobs, two failing sets (M-G4 smaller, M-G11 new). T-2 and the other five files keep their blobs.

## 0. Binding Inputs

- Story `sdlc/artifacts/build/sprints/sprint-025/U-084-late-visible-sms-look-back-robustness-part-2.md`: AC-1 to AC-13, IC-1 to IC-3, P-1 to P-5, "Changed on purpose", and the dated notes on rulings 124 and 135.
- BUG-031, items 4 to 8, 10 and 11, rulings 89, 91, 92, 95; rulings 119 (compare with both reads; Q-3: the changed Reset), 139 (split, scope concerns), 143 (a fix for loss ships with no unstated new loss) and 146 (no order may lose more SMS than the start text); ruling 103 (comment in the converter).
- Conduct: rulings 18, 73, 81, 100, 104, 116, 118 and 122 (lock-file rule), 120 and 121 (coverage).
- REQ-MODERNIZATION-020 (AC-1, 7, 12, 15 to 18, 20 to 22), REQ-MODERNIZATION-015 AC-13 with CR-016.
- Plans U-081, U-082 (with Amendments A1 to A4), U-083: the start texts, built and committed.
- Since Amendment A7: the hand-over notes of 2026-12-24 in the story (from U-083 and U-082); rulings 133 (work folder), 136 and 138 (no refresh, a refusal ends the session), 168 (Truth's nested failure class), 173 (an existing test is not edited without a ruling), 174 (SC-12 and SC-13 accepted); the framework's checklist for runtime claims (11a).

## 1. Assumption Ledger

| # | Statement | How it is known |
|---|-----------|-----------------|
| L1 | Start texts: `Fetcher` `10f5afba…`, `Prefs` `59575cd3…` (U-082's end blobs); `RW` `e8559614…` (U-081's); `Builder` `43a23c4b…`, `K9MailTransport.java` `54400276…`, `MessageConverter.java` `b5c6a75b…` (unchanged) | built in a scratch clone at iteration 1; **read at `1c35323b`: all met** (A7) |
| L2 | `BW` at the start: `ced4ea5341d4608f2ab945f770ec76e10c553c28` (U-081, then U-083), as predicted; its end blob is `30479589add1695a439adfcf3de5407beefe9b6f`. Since A7 both are conditions of the tool | read at `1c35323b`; the edits applied in a scratch clone |
| L3 | U-071, U-072, U-076, U-077 and U-078 have edited none of the seven files | `git diff --stat 6df7393f 1c35323b -- app/src/main`; the blobs |
| L4 | `SMS_RECORD_LOCK` is one `static final Object` in `Prefs` (`:86`), so all `DataTypePreferences` instances of a process share it. The app's manifest names no `android:process`: backup, restore and the screen that resets run in one process | `git grep "android:process"` over `app/src` finds nothing. That WorkManager starts its workers in the app's process unless told otherwise is recalled |
| L5 | Every write of the record, the marker and, after this story, every raise of the SMS watermark takes that lock. Outside it stays only the first-run marker of -1 (`BW:271`; `:267-268` at `1c35323b`), as the story wants | read; IC-2 |
| L6 | A thread that waits to enter a `synchronized` block is in state `BLOCKED` (Java API). The tests use that to see that the lock holds | recalled; it worked so in the simulation (S6) |
| L7 | The backup's first read of `max_synced_date` in a run is the one in the fetch; the restore reads it twice per row: for the entry, and after the insert for the raise | read |
| L8 | `ConversionResult.maxDate` is the row's own `date`: milliseconds for SMS and calls, seconds for MMS | read |
| L9 | No test asserts the watermark log line, or a `LIMIT` of a forward SMS query with an entry above the watermark. `BackupItemsFetcherTest` mocks the builder, so the fetch takes the plain path; no test mocks `Prefs` under the fetch or the restore | `git grep`, again at `1c35323b`; 5.2 |
| L10 | Tests run as `MANUAL` or `SKIP`, so U-083's check never applies | read |
| L12 | Entries are added to the record in five methods of `Prefs` and nowhere else (append, examined row, seeding, Skip, restore), each inside `synchronized (SMS_RECORD_LOCK)`; U-082's `seedSmsBackupRecordUnlessMarked` calls the third | read; `u084.py text … fixed` checks that `SmsBackupWindow.prune(` stands once in the file, in the method they all go through |
| L13 | Skip is started only from the first-run dialog (`MainActivity.java:395`, `isFirstBackup()`), so beside a run that looks back it needs a Reset first | read |
| L11 | Test count: **995** at `1c35323b`, 2 skipped in the last gate (881 at `6df7393f`). Recorded at I0 as `C0`, `T0`, `S0` | `git grep`; U-082, `qa-results.md` |
| L14 | Gradle's result files put the exception's class in front of the message (`com.google.common.truth.Platform$ComparisonFailureWithFacts: …` for a failed comparison under Truth 1.4.5). The tool looks for words inside the message and cuts a class name in front of it, nested or not | U-082's evidence; S37, S40 |
| L15 | A provider that is not registered gives no cursor, and since U-082 that is a failed query for a backup above a watermark and for Skip. All tests of F-1 use `LateSmsHarness`, which registers `sms`; the cursor test registers a wrapper around the same double | read; U-082's plan, L15 |
| L16 | At the start `preferences` covers 451 or 446 of 549 lines, `activity` 188, 197 or 198 of 1008 (BUG-039, items 3 and 4: known, ruled, not acted on). JaCoCo will count 132 lines in `Fetcher` (110), 125 in `Prefs` (111) and 11 in `SmsSelection`, so 574 in `preferences` | the reports of 2026-12-24; S39 |
| L17 | Toolchain at the start: Gradle 9.9.2, Android Gradle Plugin 9.5.2, Kotlin 2.4.21, compileSdk 37, Robolectric 4.18.1 (tests at SDK 29), Mockito 5.24.0, Truth 1.4.5, JaCoCo 0.8.16, WorkManager 2.9.1 | the build files at `1c35323b`; U-082's plan, L13 |

## 2. Design

### 2.1 The interleavings

A backup does, in this order: **B1** reads watermark, marker, record; (**S** after an upgrade: seed query, seed write); **Qw** window query; (**L**, new: looks again just before the next query); **Qf** forward query; **B2** reads the
record again (new: takes what the run has heard); **U** uploads, and per message writes watermark, record and marker in one commit. A restore does per row: **P** writes the entry and prunes the record against the
stored watermark; **I** inserts; **R** raises the watermark. A Reset clears all three. P, U, S's write and the Reset take the lock. At the start text B1 is three separate reads without the lock, `Builder` reads the
watermark again for Qf, only B2 filters the rows, and R is a read and a write without the lock.

| # | What falls where | Today | After the fix | Test |
|---|------------------|-------|---------------|------|
| 1 | U between R's read and its write | **Defect:** the watermark is lowered; rows whose entries U pruned are uploaded again | The higher value stays | `restoreRaise_overlappingBackup` |
| 2 | Reset between R's read and its write | The raise restores a watermark after the Reset | One before the other. If the Reset is first, the raise still stores the row's date, as every later row of that restore does: unchanged | - |
| 3 | Reset inside B1 | **Defect:** marker gone, so the run seeds (a late SMS counts as backed up), then uploads every SMS | The Reset waits; the run works from what it read | `resetBetweenWatermarkAndRecord` |
| 4 | Reset after B1, before Qf is built | **Defect:** Qf starts from -1: every SMS is uploaded, those of the window twice | The late and the new SMS, once | `resetBetweenTheQueries` (AC-2) |
| 5 | Reset between Qf and B2 | **Defect:** B2 is empty, so the recorded window rows look late and are uploaded again | As row 4 | `resetDuringTheForwardQuery` |
| 6 | Reset after B2 | What was selected is uploaded | The same ("Changed on purpose") | - |
| 7 | Restore inside B1 | **Defect:** recorded rows look late: duplicates, and with a limit **the loss of ruling 91** | The restore waits | `restorePrunes_betweenWatermarkAndRecord_…` (P-4) |
| 8 | Restore during the seed query (upgrade) | **Defect:** the seed write prunes against the raised watermark; rows that were on the phone are uploaded | The seeded rows count as recorded for this run | `upgradeSeeding_restorePrunesDuringTheSeedQuery_…` |
| 9 | Restore after B1, at Qw | **Defect:** as row 7 | Loss and duplicates gone | `restorePrunes_duringWindowQuery_…` (AC-3) |
| 10 | Restore at Qf, or between Qf and B2 | **Defect:** as row 7 | The same | `restorePrunes_duringForwardQuery_…` (AC-3) |
| 11 | Restore after B2 | Correct while the result fits into one cursor window; U keeps the higher watermark. Otherwise see 2.5 | The same | U-070's tests |
| 12 | Restore between B1 and B2, and one of its rows is so old that its entry is pruned as soon as it is written (the watermark has been raised to W or more above it) | At or below the run's watermark: that row looks late and is uploaded; with a limit it can displace an SMS. Above it: not selected, because Qf starts at the raised watermark | Heard, so passed over: not uploaded, takes no place | `restoredRowPrunedAtOnce_…`, `everyWayIntoTheRecord_isHeard` |
| 13 | A second backup anywhere (`INCOMING`, `REGULAR` and a broadcast are not kept apart; BUG-032, item 2) | Each SMS at most once per run. **Defect:** a second backup that prunes makes the first upload old, recorded SMS again | What the second uploads before the first has chosen is heard. If both had chosen, each uploads it once, as today | `otherBackupsUploadAndPrune_…`, `twoBackupsChooseAtOnce_bothHear`; U-070's overlap test |
| 14 | Skip between B1 and Qf (L13) | Qf starts from Skip's watermark | Skipped SMS of the last six hours are heard and passed over. An older one above the run's watermark is uploaded only if a place is left, as when Skip is pressed a moment later | - |
| 15 | A first run (no watermark), restore between B1 and the query | The query may start above the restored date | Unchanged: the first run is outside this story | - |
| 16 | Restore between B1 and Qf, limit set, restored rows above D | At Qw: correct, Qf starts at the raised watermark. After Qf has its arguments: the rows fill the `LIMIT` and are dropped, and a large raise can then lose the new SMS behind them | At Qw: correct, because L sees the entries and Qf has no `LIMIT`. After L: as today | `restoredRowsAboveTheWatermark_duringWindowQuery_…` (guard) |
| 17 | Any raise between B1 and L, limit set, more SMS waiting than places | The SMS above the raise are taken; those below it wait, or are lost if they are W or more below | The same SMS first, in the choice and in the upload, then the oldest of the others. Exceptions: 2.5, kinds A to D | `raiseDuringWindowQuery_smsAboveItFirst_thenTheOldest`, `recordedRowAboveARaise_…` (guard) |

**17 cases, 10 defects today (1, 3 to 5, 7 to 10, 12, 13), each with a test that fails on the start text** (that of row 12 fails there for the reason of row 9; that today uploads restored SMS was seen in 19,689 orders of 2.5). What today's text gets wrong in row 16 stays.

### 2.2 What a running backup knows

1. **B1** is `Prefs.beginSmsSelection()`: the three values under one hold of the lock, and from the same moment the run stands on a list, `SMS_SELECTIONS`. Closing takes it off.
2. **Hearing.** Every method that adds to the record goes through one private method, `tellSelectionsAndPrune`: it adds the record, new entry included, to each running selection and only then prunes. So a run knows the record of its start and everything written since, whether it stayed or not.
3. **Both queries** take `run.watermark`. `Builder.getQueryForSMS` gets it as a parameter; `buildQueryForDataType` keeps its signature and passes the stored one (first run).
4. **Three looks** at what is known, `run.entries()`: after a seeding, to count the late rows (just before it the record is also read as it is stored: 2.3); **L**, for the `LIMIT`; **B2**, to choose the rows. Each takes the lock for the time of a copy. A row is skipped when its key is known. A difference between two looks causes no re-read and no end of the run.
5. **The raised watermark** is read once, just before L, where today's code reads it for its query: one read of one preference, atomic, without the lock. If a limit is set and it is higher than the run's own, `chooseBesideARaise` gives out the places (2.3).

**The design by its name.** A snapshot and slow work outside the lock, as in optimistic concurrency control, with a subscription in place of the last step, "has it changed? then start again". **The ABA case is closed:** an entry added and removed between two looks is heard at the moment it is added, and a row is visible only after its entry has been written. An entry removed and
added again is known from the start. The lock works across objects because all `Preferences` of the process share one `SharedPreferences` per file (`ContextImpl`, read by the depth gate); the list is static for the same reason.

**The risks of the mechanism.**

| Question | Answer |
|----------|--------|
| How long does a run stand on the list? | For the fetch only: three queries at most, no upload. `try`-with-resources in `getItemsForDataType` ends it on return and on every exception (`selectionEndsWithTheFetch_alsoWhenItFails`: first run, look-back, exception in either query, failed window query; M-G13) |
| Cancelled | The fetch does not suspend, so a cancellation takes effect before or after it, never inside |
| Killed | The list is a static field and goes with the process. Nothing of it is stored |
| Leak from run to run in one process | Impossible by the block above; there is no other caller. If one happened, a set would grow and nobody would read it: no wrong backup, only memory |
| An entry is told before `commit()`, a restore's even before the insert. If that fails? | Harmless: the run passes over one SMS, and after an upload the server has it, and what a restore was about to insert came from the server |
| Two runs at once | Each has its own set; both are told; the end of one leaves the other (`twoBackupsChooseAtOnce_bothHear`; M-G14) |
| What the lock covers now | In addition: adding strings to the sets, and copying one. Still no provider query, network call or suspension point, and no second lock. All five adding methods hold it (L12), so a set is written and read only under it. That a look waits for such a write is shown by `lookDuringAWrite_waitsForItsEntry` (M-G20; A7): a copy without the lock could miss the entry, or meet a set that is just being changed and end the backup |
| Memory | The record of the start plus what is written during the fetch: a restore writes one entry of about 30 characters per SMS it inserts in that time. The upload, which can take hours, is not covered |
| MMS and calls | They have no record and their path is not touched; no restore raises their watermarks |
| Another process | Neither the lock nor the list reaches one. The manifest names none (L4) |

**Two backups at once.** With the same limit, a run raises the watermark only after it has taken every late SMS it saw, so neither passes over what the other has not seen.

**Why nothing is lost by skipping.** An entry is only ever written for an SMS that was confirmed by the server, examined and rejected, seeded, skipped or restored. The union
holds nothing else.

**Why the watermark never passes a late SMS the run has seen.** The rows late in the end are a subset of those counted late before Qf, because the entries a run knows only grow. Qf runs only
if that count is below the limit. So whenever a forward row is taken, **every** late row is taken, and the late ones are uploaded first. At the start text this did not hold: B2 could turn
recorded rows into late ones after the count, which cut the list. That is the loss of ruling 91.

**Deadlock.** One lock. Inside it: only `SharedPreferences` calls and set arithmetic, no query, no upload, no suspension, no other lock of the app. `SharedPreferences` has its own inner
locks, always taken inside ours. A commit on the main thread (Reset) calls the preference listener under the lock, as today. *Cost:* a backup's start may wait for one commit of another operation (a file write);
no added query, one added reading of a preference held in memory. A write of the record additionally costs one pass over it for each backup that is choosing at that moment, normally none. The raise holds the lock for one read and at most one commit.

### 2.3 Item 10: recorded rows above the watermark

`LIMIT` was `remaining + countAbove(record)`. The count is one of **keys**, the query returns **rows**. Two rows with one key (same date, address and text; or both binary, U-079) and a limit of 1: `LIMIT 2` returns the two, both are
dropped, and every later run does the same. The test shows it: four backups upload nothing. Such keys are above the watermark after the converter has rejected a row, or after a restore was cut off between insert and raise.

| Option | Decision |
|--------|----------|
| **No `LIMIT` while the record holds an entry above the watermark; stop at the limit after filtering** | **Chosen.** One condition. The loop already stops at the limit (`:155` of the start text), so on the phone at most the pages up to there are read. The text without `LIMIT` is the one a phone without a per-run limit always sends. The state ends with the next upload above the entry |
| A larger `LIMIT`, or a second query when too few rows are left | No bound is known in advance; a loop of queries changes "the number of queries" |
| Count rows per key with a query | A further query for the same knowledge |
| Move the watermark past rejected rows | Safe only if every row at or below the new value is uploaded, recorded or beyond W. It changes the meaning of a stored value, breaks U-070's AC-21 and its test (`rejectedRowAboveTheWatermark_…` asserts the watermark stays), and an SMS hidden at that moment and dated just above the old watermark would lose part of its six hours |
| Remember a cursor position | Rows can be deleted or released between runs; a second stored state beside the watermark |

**It cannot skip an SMS that is not backed up:** the watermark is not touched, and a row is passed over only for a recorded key. Rows are taken in date order. Without an overlap each run either uploads up to `remaining` unrecorded rows or records those the
converter rejects, so it makes progress; rows recorded *during* a run are row 16. *Look-back:* window rows never had a `LIMIT`. *Same millisecond, different key:* if the limit splits them, the second is below the new watermark's edge and comes as a late row (test of U-070). *Same key:* one
of them is uploaded, the accepted limitation of U-079.

**Who goes first when the watermark has been raised meanwhile (row 17).** Today's forward query starts at the raised watermark, the new one at the run's own, so SMS between the two come into play. If the watermark rises further, whoever waits can be lost: for want of a place, or because the upload stops. `chooseBesideARaise` therefore puts first what today's run would have taken, and then the oldest of all others while there are places. It
works with and without a limit, and gives the order of upload too.

- *What today's run would have taken* follows from the record **as it is stored** when the rows are counted, not from what the run has heard: `first = limit - late rows not in the stored record`, and `asked = first + stored entries above the watermark`, which was its `LIMIT`. Its SMS are the unrecorded ones among the first `asked` rows above the raise, `first` at most. In a run that seeds, entries can be missing from the stored record; then `first` is smaller, and the run
  is not drawn ahead by an SMS today's run would not have taken (M-2).
- *Never more than the places:* a late row that is left at the end is not in the stored record either, so late rows and `first` together never exceed the limit, whichever of the two readings comes first (plan review, O-C1). The stored record is read just **before** the look so that everything in it is also known to the look, and `first` is never above `remaining`; that keeps the two counts comparable, not the limit safe.
- *The price of the order:* during such a run the stored watermark can stand far above SMS that are chosen and not yet uploaded. If the run ends then, the next backup looks only six hours down (2.5, kind B), and so does another backup that chooses meanwhile (kind D). Today's run has the same gap, because it does not choose those SMS at all.
- *"Above" means a later date, not an equal one,* as in today's forward query (`date > ?`). An SMS dated exactly at the raised watermark is one of the others (2.5, "Equal dates").
- *Without a raise* the two watermarks are equal and the ordinary loop runs, unchanged.
- *Cost:* beside a raise, a run without a limit reads all forward rows once while it chooses.

### 2.4 Items 4 (raise), 5, 6, 7

- **Raise:** `Prefs.raiseSmsWatermark(date)`; same value, same condition ("only higher"), same place after the insert.
- **Item 5:** stays a documented limitation (ruling 89): the comment of E-5, nothing else.
- **Log line:** after the commit the stored SMS date is read and compared. A restore or Reset in that instant can make the line say "stays at" the other operation's value; it is a debug line with dates only.
- **Item 7:** two comments (E-19, E-20).

### 2.5 What remains possible

**What "lost" means here.** No later backup will upload the SMS, because the stored watermark is W or more above it. *Start text* and *new text* are compared on the same order and the same clock. *The orders:* one backup, with none, one or two others that begin at any moment before, during or after it; a restore of 1 to 4 SMS cut into its steps, near the choice or spread over the whole time; one or two SMS that become visible at any moment, with any date; an upload of the first backup, or of another one, that is cut off at any moment; time that passes inside today's first reading; a run that seeds; 1 or 3 old SMS;
1 to 4 new and up to 2 late SMS waiting; no limit, 1, 2 or 3. Each query and each upload takes a time of its own; an old SMS that is uploaded again takes as long as a new one. Counted by orders **that were built to provoke losses; they say nothing about how often anything happens on a phone.** SMS that a seeding declares backed up do not count as lost. Skip runs only on a phone without a watermark and is not in these orders (A3's orders had it: no loss).

| What the order contains | No limit: more / another | Limit: more / another |
|---|---|---|
| No stop, no late SMS; no other backup | **0 / 0** of 179,519 | 376 / 21 of 234,974 (all kind A) |
| No stop, no late SMS; **another backup chooses** | **0 / 0** of 346,922 | 524 / 26 of 373,487 |
| No stop, late SMS; no other backup | **0 / 0** of 89,269 | 209 / 12 of 118,293 |
| No stop, late SMS; another backup chooses | 45 / 5 of 183,635 | 377 / 33 of 211,213 |
| The upload stops, no late SMS; no other backup | 101 / 24 of 71,440 | 62 / 4 of 42,776 |
| The upload stops, no late SMS; another backup chooses | 51 / 23 of 124,431 | 63 / 17 of 71,667 |
| The upload stops, late SMS; no other backup | 36 / 10 of 34,486 | 16 / 2 of 20,066 |
| The upload stops, late SMS; another backup chooses | 174 / 37 of 109,715 | 285 / 47 of 68,107 |
| **All 2,280,000** | **407 / 99** of 1,139,417 | **1,912 / 162** of 1,140,583 |
| *Of these without a restore:* no late SMS | 0 / 0 of 267,017 | 0 / 0 of 266,658 |
| *Of these without a restore:* a late SMS | 25 / 0 of 172,982 | 129 / 2 of 173,343 |

The new text loses fewer SMS in 90,606 orders without a limit and in 81,374 with one. It never uploads a restored SMS (today's does 101,559 times) and never exceeds the limit.

**Exactly when is an SMS lost that the start text keeps?** Exactly if, when the backups and everything beside them are over, (1) no backup has uploaded it on the new text; (2) the stored watermark is W or more above it; and (3) on the start text it has been uploaded by then, or the stored watermark is less than W above it. That is so for 2,780 SMS (599 without a limit); each of them is lost, and no other. **The root is one:** where today's code spends a place or an upload on an old SMS once more, the new code is already one SMS further, and the watermark with it. Whatever looks at the watermark then sees another date. Four things can look:

| Kind | What it is | Needs | SMS with a limit (alone / with others) | SMS without a limit |
|------|------------|-------|---|---|
| **A. A write inside today's first reading** | A restore or another backup writes to the record between today's reading of the watermark and its reading of the record. Under the new text's lock that write comes after the reading and cannot be told from one during the window query | A limit | 546 / 1,058 | never alone |
| **B. The upload ends early** | The connection breaks, Android stops the job, or the process dies, when the new run has uploaded an SMS six hours or more above one that waits, and today's was still uploading old SMS again. The next backup no longer finds the one that waits. One SMS more is lost, or another one | Nothing else | 75 / 477 | 178 / 371 |
| **C. An SMS becomes visible after a backup has asked** | It is dated six hours or more below a newer SMS, which this or another backup uploads sooner than today's code would | A limit; without one B or D as well | 70 / 441 | 0 / 188 |
| **D. Another backup chooses its SMS** while this one is choosing or uploading, or after it while a restore is still at work | It no longer finds, or passes over for a newer one, an SMS that today's code would still have given it | A limit; without one B or C as well | 105 / 1,336 | 0 / 375 |

No SMS is lost where none of the four is present (0 of 391,231 orders). In all but 12 of the 2,780 a restore or another backup had raised the watermark or written to the record while a backup was choosing, which takes milliseconds; in the one of the 12 that I followed, a query more or less beside a seeding run shifted the clock.

**In one sentence:** without a limit and without a Reset nothing is lost that today's code keeps, **if no upload ends early and no SMS becomes visible after a backup has asked**; and a late SMS alone does no harm there unless another backup chooses as well (together 0 of 615,710 orders). *How narrow:* A hits microseconds, at the start of a backup. B needs the end within the first few uploads. C needs an SMS held back for about six hours or more, which is outside what the look-back promises (REQ-020, AC-5). D has the time of one upload, that is seconds, not milliseconds.

**When two backups can overlap.** *A restore overlaps a backup only if the owner starts one* (or it resumes after he has). *Two backups can overlap without him.* WorkManager keeps one unfinished work item for each unique name, and the names differ: `INCOMING` (some time after a message), `REGULAR` (on schedule), `MANUAL`, `SKIP` and `BROADCAST_INTENT`; no lock keeps two runs apart (read: `WorkManagerScheduler.kt:153`, `:194`, `:316`, `:357`; BUG-032, item 2). With auto backup on and the owner doing nothing, `INCOMING` and `REGULAR` can run together, and either with `BROADCAST_INTENT` if another app sends it. `MANUAL` and `SKIP` need him.
Two *scheduled* or two *triggered* backups cannot run side by side, with one exception for both: a run that was stopped or replaced may still be inside a blocking call when the next one starts, and then stores the upload in flight. (I read this in the class files of WorkManager **2.9.1**, which the app uses: `Processor.stopAndCancelWork` takes the run off its list and calls `WorkerWrapper.interrupt`, which cancels and returns; nothing waits for the worker's thread. The plan review read 2.12.0.) The later stories change little: U-076 makes the run after a phone restart periodic under the same name `REGULAR`,
U-077 removes a receiver that is not delivered, U-081 changes only when a retry is asked for, and U-083 lets no automatic backup start while auto backup is off (read in their plans and stories; all four are built now).
**Since U-083 a run can also go on unseen after auto backup was switched off** (A7): the switch cancels what waits and leaves an `INCOMING` or `REGULAR` run that is already at work, and nothing on the screen shows or stops it. So with auto backup off a manual backup can still have another one beside it, and a restore can run beside a backup the owner neither started nor sees. The kinds and the figures of this section do not change: the orders have other backups that begin at any moment, whoever starts them. What changes is only when the owner can count on having none: not from the switch-off, but from the end of that run.
**So all four can come about without the owner doing anything. But without a restore an SMS is lost only if it became visible late, or if another backup uploads an SMS with exactly the same date while a backup chooses.** A real backup takes the oldest first, so an *older* SMS is passed over only if it appeared after that backup had asked. (A4's second backup could leave an older one waiting; that made its losses without a restore. The plan review's earlier ones, O-D3, were SMS with equal dates.)

**Equal dates.** a and b have the same date, c is dated six hours or more later. Another backup stores a: the watermark now stands *at* b's date. Today's backup that chooses at that moment does not see b at all, because its query asks for later dates; the new one knows b, but c goes first. Today's code is meanwhile uploading an old SMS once more, so the next backup finds b; on the new code c has been stored and b is out of reach. *With a limit* that costs b together with kind A or B or a further backup; *without a limit* only if an upload ends early, for b has been chosen and follows. The start text loses such an SMS too when its own c is stored.
*Orders:* the generator again, but each further waiting SMS takes the date of another one in half of the cases, an arriving or restored one in a third; new also: the process dies, and every backup with it. 1,160,000 orders without a Reset, 937,299 of them with equal dates:

| | No limit | Limit |
|---|---|---|
| Without a restore, all | 36 / 0 of 359,962 | 108 / 0 of 360,038 |
| - SMS lost that had become visible late / that share the date as described / **neither** | 33 / 6 / **0** | 61 / 78 / **0** |
| - no late SMS, and no backup uploads an SMS of equal date while another chooses | **0 / 0** of 154,535 | **0 / 0** of 176,962 |
| - no late SMS, such an equal date; no upload ends early | **0 / 0** of 52,001 | 20 / 0 of 45,936 |
| - the same; an upload ends early | 3 / 0 of 28,243 | 14 / 0 of 11,941 |
| Beside a restore | 101 / 17 of 220,109 | 286 / 46 of 219,891 |
| **The sentence above** (no upload ends early, no SMS becomes visible after a backup has asked) | **0 / 0** of 277,224, of these 212,258 with equal dates | - |

No loss lies outside A to D, and the predicate names each lost SMS and none besides. The new text loses fewer SMS in 19,676 orders without a limit and 21,477 with one.
*Can a phone give two SMS the same date?* `date` is in milliseconds and usually the time at which the phone stores the message. A message in several parts is one row. One text sent to several people, or a burst delivered at once, can well give equal values, and so can an app that writes its own dates. General knowledge; not checked on a phone. U-070 has a test for equal dates.

**A backup that is stopped is not only a failure.** Android stops it when Wi-Fi or the network goes, or when its time is up. And when the trigger for new messages fires while an `INCOMING` backup uploads, `REPLACE` stops that backup. How much must coincide (`BackupTriggerWorker.kt`, `scheduleIncoming()`, `scheduleContentTrigger()` at HEAD): the trigger is periodic work of 15 minutes, so after it has run it cannot run again for 15 minutes (`calculateNextRunTime` in 2.9.1). The backup is due one minute after it by default (`Defaults.java:15`; also 3 minutes, 30 minutes, 1 hour or never). The stop therefore hits the first uploads only
if the backup itself began about a quarter of an hour late, because it had waited for the network or Wi-Fi, for a retry or for Android, *and* a further message is noticed within the seconds of those uploads. With 30 minutes or 1 hour the waiting backup is replaced before it begins. U-077 and U-081 do not change this. A stop alone costs nothing: B also needs the write during the choice.

**What the announced next story takes away (10.6, backups that wait for one another).** Without a restore, everything: 0 of 200,000 orders. Beside a restore, which only the owner starts, A, B and C stay, and D in its form "one after the other". Without a limit that leaves B, and C beside two backups that follow one another.

**The seeding run** is not only the first backup after the upgrade to U-070. The marker is missing whenever a watermark was stored without a backup: also when a restore raises it on a phone without a watermark (a new phone, or after a Reset), because a restore never writes the marker (read: `setMaxSyncedDateAfterAppend`, `raiseSmsWatermark`). A phone that has uploaded an SMS, skipped or seeded with a build containing U-070 has the marker and keeps it until a Reset; a first backup that finds no SMS writes -1 and no marker (depth check, C-8). With the cure this no longer matters for the comparison.

**Beside a Reset** (restore, Reset, 40,000 orders): 0 and 0 without a limit, 275 and 129 with one, 555 SMS, given exactly by the predicate if (2) reads: "or a watermark is stored without the marker and the SMS is not above it". With second backups, arrivals and stops as well, orders without a limit show it too (494 and 125 of 13,498), and the predicate misses 94 of 1,799 SMS and names 4 too many: a second backup that seeds after the Reset does different work on the two texts. The cause is always the same accident:
after the Reset today's run uploads SMS it has already uploaded, or everything on the phone. The SMS it saves are of three kinds: one that becomes visible at that moment; one already out of reach; and one that was waiting and within reach, for a place of the limit, or because the next backup counts it as backed up. SC-9.

**The fixed cases** (watermark D, hours after D; SMS lost):

| Case | Start | A1 | A2 | A3 = A4 = A5 = A6 |
|------|-------|----|----|----|
| S-1, F1, F5, (a), (b) of the earlier re-checks | - | F1: + 9; F5: + 9; (a), (b): + 10 | - | - |
| F2 / F3 / F7 / (c) | + 1 / + 1, + 2 / + 1 / + 5 | + 9 / + 9 / + 4 / + 9.6 | + 1 / + 2 / + 1 / + 5 | as A2 |
| Row 16 | + 2 | + 2 | + 2 | + 2 |
| **P1** (B-2): limit 1; new + 2, + 9; restored + 7, + 6.5 inside the first reading | - | - | + 2 | **+ 2** (kind A) |
| P2: the same during the window query | + 2 | - | + 2 | + 2 |
| **P3** (B-2): the same during the seed query | - | - | + 2 | - |
| **M-2:** limit 1; new + 2, + 11; restored + 7 during the seed query | - | - | + 2 | - |
| **M-4** (A4): no limit; new + 1.8, + 10.9; restored + 6.5, + 6.6 at the window query; stop after one upload | - | - | - | **+ 1.8** (kind B; with the corrected cure: none) |
| **B-5** (A4): limit 1; new + 7, + 12; + 5 becomes visible; another backup stores its upload of + 7 inside the first reading | - | - | + 5 | **+ 5** (kind A) |
| B-5, the same during the window query | + 5 | - | + 5 | + 5 |
| The depth check's example for kind B (A4): limit 2, seeding; new + 7.7, + 18.1; restored + 5.3, - 1.1 at the seed query; stop after one upload | - | - | - | - (A3 uploads + 7.7 first; the *uncorrected* cure loses it) |
| **X1** (B-6): limit 1; + 2, + 9 wait; restored + 7, + 6.5 at the window query; another backup begins after the first upload; nothing stops | - | - | + 2 | **+ 2** (kind D) |
| X1 without the other backup | + 2 | - | + 2 | + 2 |
| **X2** (B-6): no limit; + 12 waits, + 5 becomes visible after the forward query; the rest as X1 | - | + 5 | + 5 | **+ 5** (kinds C and D) |
| X2 without the other backup | + 5 | + 5 | + 5 | + 5 |
| Control: no limit; + 2, + 9 wait; the rest as X1 | - | - | - | - |
| **M-6**: limit 1; + 7, + 11, + 19 wait; restored + 9, + 8; two backups have asked for the window, one uploads, then the other chooses | - | - | + 7 | **+ 7** (kind D) |
| M-6 without the other backup | - | - | - | - |
| One after the other (A5): limit 1; + 3.2, + 10, + 19.2 wait; a restore raises to + 2.1, + 7.3 and, while a second backup chooses, to + 14.4; the first has ended before that one begins | - | not run | not run | **+ 10** (kind D) |
| **T1** (B-7): limit 1; a and b + 4, c + 12 wait, one old SMS; no restore; a second backup begins just before the first stores a, which falls between today's two first readings of it | - | not run | not run | **b** (kinds A and D) |
| The same without that gap: a is stored before the forward query | b | not run | not run | b |
| The same, and a third backup chooses while the second uploads | - | not run | not run | **b** (kind D) |
| **T2** (B-7): no limit; the process dies after the second backup's first upload | - | not run | not run | **b** (kinds B and D) |
| T2, the process does not die | - | not run | not run | - |
| T1 in all three forms, and T2, with b one minute later | - | not run | not run | - |
| **B-3:** new + 1, + 4; restored + 3; the upload stops after one; later + 10.5. No limit, and limit 2 | + 1 | + 4 | + 4 | + 1 |
| B-3 without a limit, and a second backup that had chosen + 1 uploads it later | - | + 4 | + 4 | - |
| **B-4:** limit 1; new + 5, + 6; at the window query a Reset, then restored - 4 (only the SMS at D is old). As it stands / with a restore of + 14 after the next backup | - / + 6 | - / + 5, + 6 | - / + 5, + 6 | - / + 5, + 6 |
| **O-B1:** limit 1; new + 12; restored + 3 and the entry of + 4 at the window query; + 5 arrives after the forward query | - | + 5 | + 5 | **+ 5** (kind C) |
| **S-6:** limit 1; new + 1.8, + 10.9; restored + 6.5 at the window query | + 1.8 | - | + 1.8 | + 1.8 |

**What remains, today as before:**

- **More SMS waiting than the limit has places,** and before its turn comes the watermark is put six hours or more above one that waits: by a restore, by another backup, **or by this run itself, when it takes an SMS six hours or more above it** (S-6; today's run takes the same one). That SMS is lost (ruling 91).
- **Row 16.** A row the restore records after L and inserts before the provider evaluates Qf fills the `LIMIT`; the SMS behind it waits.
- **An SMS that becomes visible after the forward query** is left to the next backup, and is lost if by then the watermark is six hours or more above it.
- **Two backups that have chosen the same SMS** upload it once each.
- **A result of several pages.** `SQLiteCursor` runs the query again for each further cursor window, and rows are addressed by position. If a row dated earlier than the current one is inserted or deleted during a long upload, all later ones move by one: one SMS is uploaded again, or one is skipped and, if older than six hours, lost. After a deletion the run ends as failed when it asks for its last row, which no longer exists (derived), unless the limit ends it before. It needs more rows than one window holds.
  Older than U-070 and not cured here; in item 10's state the query without `LIMIT` makes a second page more likely. Section 10.
- **A crash between commit and prune does not exist:** one commit.

**The table "Changed on purpose" is right,** with three remarks for QA (sentence: 10.4). (a) "Later in the run … unchanged" is not exact for the instant between Qf and B2 (row 5): there the run uploaded recorded rows again, and no longer does. (b) In the one run that seeds after an
upgrade, a Reset during the seed query is followed by the seed write; the next backup then does not repeat the six hours. (c) If the running backup uploads only late SMS after the Reset, the watermark is the date of the last of them, and the next backup repeats the SMS above it too. None with a loss.

### 2.6 Alternatives not chosen

| Alternative | Why not |
|-------------|---------|
| No backup while a restore runs, and the reverse | Ruling 119 |
| Hold the lock over the queries and the selection | A provider call under a lock that the screen's Reset needs on the main thread; hours if a provider hangs |
| End the run, or select again, when the watermark has moved | A long restore moves it at every row: the backup would never select. Selecting again from the raised watermark would lose the late SMS outside the new window |
| Three readings of the preference instead of hearing (A1) | Does not see an entry that is pruned at once: 6,764 orders lose more SMS than today |
| A2: what today's run would have taken computed from the heard entries, and the upload in date order | Loses more in a run that seeds, and another SMS (beside a second backup one more) when the upload stops, also without a limit |
| Use the uploads that today's run spends on old SMS for the oldest waiting ones (depth check on A3, M-4) | **It would cure kind B without a limit where no SMS arrives late** (0 of 60,327 orders with a stop, against 25 here). *The true reasons for not taking it:* the rule is frozen (ruling 153); it trades one loss for another: in the realistic mode it keeps an SMS that this plan loses in 783 orders and loses one that this plan keeps in 437; kind C stays in any case; and it costs a further round of code, guard, injection and gates. *Not a reason:* A4 also named 381 orders of the old mode "stops after k new SMS". No real stop knows which SMS is new, so they are weak evidence. *As worded the cure needs a correction:* "the first `wasted` of the others" can be an SMS **above** the raise; only those at or below it may go first. The figures are those of the corrected rule. SC-11 |
| Count the late rows with what is known after the window query | One line. Kind A falls from 1,162 and 81 orders to 11 and 69 (40,000 orders), and 4 % fewer SMS are lost in all; but kind C rises from 24 to 58, so it is not free. SC-10 |
| The third way alone: hear, and give the places to the oldest | Loses more than today in 212 orders (second backup, Skip) and another SMS in 14,348 |
| Hear, and give the places to all SMS above the raise before any older one, without `asked` | Loses more in 5 of 150,000 orders: a recorded row above the raise holds today's query back, and without that the run's own upload can put an older SMS out of reach (`recordedRowAboveARaise_…`, M-G16) |
| Rows that no later run can reach do not count against the limit | No order tried lost more SMS than the start text when one restore ran against one backup; plan review F7 shows another SMS lost. The limit is exceeded by the phone's own waiting SMS that would otherwise never be backed up, only in a run during which the watermark is raised, but up to all of them. REQ-020 AC-22 would need a note |
| Send Qf again without `LIMIT` when B2 shows new entries above the watermark | Would close row 16, with an added query |
| Compare with the record of the start only | Restored rows would be uploaded (M-G4) |
| A version number for the record, checked at B2 | Says *that* something changed, not which rows |
| Compare-and-set loop for the raise | `SharedPreferences` has none; the lock exists |
| Let the restore not prune | U-070's test W6 fixes the pruning, and the record would grow with the restore |

### 2.7 The plan obligations of the story

- **P-1:** `LateVisibleSmsOverlapAndGuardsTest` passes unedited (S7). The comment of its restore test ("the one whose entry was pruned may be: accepted limitation") now describes a case that no longer occurs. Recorded, not edited (U-085's SC-8 proposes story U-086, which edits that file).
- **P-2:** the hook starts the second thread after the restore has read the watermark for its raise, and waits until that thread has *ended* or has been `BLOCKED` 50 times in a row. On the unlocked code nothing the
  thread needs is held, so it ends first in every run. In-memory preferences are not needed, because the order is forced and not hit by chance.
- **P-3:** both cases are red, derived by hand and seen in the simulation: "missing (1)", the late SMS; "unexpected (2)", the two old ones.
- **P-4:** reachable: `restorePrunes_betweenWatermarkAndRecord_lateSmsUploaded`, and the same for a Reset.
- **P-5:** holds: without a known entry above the watermark and without a raise no forward row is read (S7).

## 2a. Patterns, Anti-Patterns and Sources

Books are recalled, not opened; SDK sources were read.

- **Snapshot of related state under one lock** (Goetz et al., *Java Concurrency in Practice*, 2.4 "Guarding state with locks"; recalled). Watermark, marker and record are one invariant; three reads were three states.
- **Check-then-act must be atomic** (the same, 2.2; recalled): the raise.
- **Observer** (Gamma et al.; recalled), registered in the same critical section as the snapshot, so that no change falls between the two ("snapshot, then follow the changes", as in change-data capture; recalled).
- **Optimistic concurrency control** (Kung and Robinson 1981; recalled) as the contrast: here nothing is validated and nothing repeated.
- **Execute-around for the subscription** (`AutoCloseable`, Bloch, *Effective Java*, item 9; recalled): the usual fault of observers, a listener that is never removed, cannot occur.
- **Repeatable read** (Kleppmann, *Designing Data-Intensive Applications*, ch. 7; recalled): one run sees one watermark.
- **Grow-only union** (the idea behind grow-only sets, Shapiro et al. 2011; recalled): merging what is heard needs no order and no conflict rule, because an entry is never a false statement for the run that read it.
- **Filter before limiting** (recalled): a limit in the query counts rows the application then drops.
- **Test hook that forces one interleaving** (test hooks in test doubles: Meszaros, *xUnit Test Patterns*; recalled).
- *Anti-patterns avoided:* a sleep that hopes for an interleaving; a hook on the same thread, which a re-entrant lock lets through; a retry loop against a moving value; a second source of truth for the position.
- *Sources read, SDK 36:* `AbstractCursor`, `BulkCursorToCursorAdaptor`, `CursorToBulkCursorAdaptor`, `SQLiteCursor` (section 10).

## 3. Exact Changes

Each old text occurs exactly once in the start text (read again at `1c35323b`). The tool of 3.3 reads the edits from this file and applies them; it writes nothing unless every old text is found once and every known blob comes out. Line endings are kept.

| File | Part | Start blob | End blob | numstat |
|------|------|-----------|----------|---------|
| `Prefs` | 1 | `59575cd3494a4d7ad258f5808a8bdb47a1132068` | `4c62b6bca1bfde464480518b0ce38ad82790df3c` | `81 5` |
| `Builder` | 1 | `43a23c4b0f2360451f73958bfd3fea4f015976a7` | `682c78fa651ff79f48e03acdfc6366d11a08dc58` | `8 3` |
| `Fetcher` | 1 | `10f5afbab75dddf79ad682bba122b7d337624ba4` | `a48a5138f3e26e44398e86c53e6480af7fbf8372` | `82 22` |
| `RW` | 1 | `e85596146031b02dabf471fa76d075821ace3616` | `f5b9c5e5c2a7f12dc30c51dba15560a86c653d09` | `3 3` |
| `BW` | 2 | `ced4ea5341d4608f2ab945f770ec76e10c553c28` | `30479589add1695a439adfcf3de5407beefe9b6f` | `17 9` |
| `mail/transport/K9MailTransport.java` | 2 | `54400276f0bc49ba7b44833f3c194dcfcb3a9447` | `1c13c3513bc76f15a6b4cbc653004565a5eb219b` | `4 3` |
| `mail/MessageConverter.java` | 2 | `b5c6a75bf213483036e82e71c2a112f551d0bbb9` | `0458602b33f1ff87195db24a2852bd9a969fb110` | `3 0` |

### 3.1 Edits

#### E-1 Prefs part 1 (the selection of a run, the locked raise)

old:
```java
    /**
     * The write after a confirmed append (BUG-010 order: open the folder, append, then this).
```
new:
```java
    /** U-084: the backups that are choosing their SMS at this moment. Guarded by SMS_RECORD_LOCK. */
    private static final List<SmsSelection> SMS_SELECTIONS = new ArrayList<SmsSelection>();

    /**
     * U-084 (BUG-031, items 4 and 8): what a backup knows while it chooses its SMS. The watermark and
     * the marker are those of the start. The entries are the record of the start and every entry that
     * anybody has written since, also one that was pruned again at once: each of them stands for an
     * SMS that needs no upload by this run. Close it when the rows are chosen.
     */
    public static final class SmsSelection implements AutoCloseable {
        /** In milliseconds; 0 or below when there is none. */
        public final long watermark;
        /** {@link #hasSmsBackupRecordMarker()} */
        public final boolean marked;
        private final Set<String> entries;

        private SmsSelection(long watermark, boolean marked, @NonNull Set<String> entries) {
            this.watermark = watermark;
            this.marked = marked;
            this.entries = entries;
        }

        /** @return the entries known by now, as a copy: other threads may add to the original */
        public @NonNull Set<String> entries() {
            synchronized (SMS_RECORD_LOCK) {
                return new HashSet<String>(entries);
            }
        }

        @Override public void close() {
            synchronized (SMS_RECORD_LOCK) {
                SMS_SELECTIONS.remove(this);
            }
        }
    }

    /**
     * U-084: begins the selection of a backup. Read under the record's lock, so that no write of a
     * restore, a Reset, Skip or another backup's upload falls between the three values. Only the
     * first-run marker of -1 (BackupWorker, nothing to back up) is written without it.
     */
    public @NonNull SmsSelection beginSmsSelection() {
        synchronized (SMS_RECORD_LOCK) {
            final SmsSelection selection =
                new SmsSelection(storedSmsWatermark(), hasSmsBackupRecordMarker(), getSmsBackupRecord());
            SMS_SELECTIONS.add(selection);
            return selection;
        }
    }

    /**
     * U-084: every write that adds entries comes through here, holding the lock: the running
     * selections are told before the entries no window can reach any more are pruned.
     */
    private static void tellSelectionsAndPrune(@NonNull Set<String> record, long watermark) {
        for (SmsSelection selection : SMS_SELECTIONS) {
            selection.entries.addAll(record);
        }
        SmsBackupWindow.prune(record, watermark);
    }

    /**
     * U-084 (BUG-031, item 4): the restore's raise of the SMS watermark after an insert. It is
     * compared and written under the record's lock, so a higher watermark that a backup commits at
     * the same time is never replaced by a lower one.
     *
     * @return true when {@code date} was higher than the stored watermark and has been stored
     */
    public boolean raiseSmsWatermark(long date) {
        synchronized (SMS_RECORD_LOCK) {
            return date > storedSmsWatermark()
                && sharedPreferences.edit().putLong(DataType.SMS.maxSyncedPreference, date).commit();
        }
    }

    /**
     * The write after a confirmed append (BUG-010 order: open the folder, append, then this).
```

#### E-2 Builder part 1 (the forward query of a run that has a watermark)

old:
```java
            case SMS:     return getQueryForSMS(groupIds, max);
```
new:
```java
            case SMS:     return getQueryForSMS(groupIds, preferences.getMaxSyncedDate(SMS), max);
```

#### E-3 Builder part 1 (the watermark is a parameter)

old:
```java
    private Query getQueryForSMS(@Nullable ContactGroupIds groupIds, int max) {
```
new:
```java
    /**
     * The forward query: the SMS above {@code watermark}. U-084: the look-back passes the watermark
     * it has read at the start of the run, so that both queries of a run use the same one; a first
     * run comes through buildQueryForDataType, which reads the stored one.
     */
    Query getQueryForSMS(@Nullable ContactGroupIds groupIds, long watermark, int max) {
```

#### E-4 Builder part 1 (the argument)

old:
```java
                String.valueOf(preferences.getMaxSyncedDate(SMS)),
```
new:
```java
                String.valueOf(watermark),
```

#### E-5 Fetcher part 1 (one reading at the start; the comment of item 5)

old:
```java
                final long watermark = preferences.getMaxSyncedDate(DataType.SMS);
                if (watermark > 0) {
                    return getSmsItemsWithLookBack(preferences, watermark, group, max);
                }
```
new:
```java
                // U-084: one consistent reading; a run that looks back works from this watermark
                // throughout, and until its rows are chosen it hears of every entry written meanwhile.
                try (DataTypePreferences.SmsSelection run = preferences.beginSmsSelection()) {
                    if (run.watermark > 0) {
                        return getSmsItemsWithLookBack(preferences, run, group, max);
                    }
                }
                // Without a watermark the record is not consulted (BUG-031, item 5). A restore on a new
                // phone that was cut off between its first insert and the raise of the watermark can
                // therefore cause one duplicate. Kept for two reasons. Rows dropped after the query's
                // LIMIT could leave a phone with a per-run limit with nothing to upload in every run.
                // And the record also holds rows the converter rejected: a first run would no longer try
                // them, and could end without an upload.
```

#### E-6 Fetcher part 1 (the method's comment, its parameter)

old:
```java
     * not counted. The forward query (unchanged text) takes the remaining budget; its LIMIT is
     * widened only by the record entries above the watermark (normally none), whose rows are
     * dropped. The record is read a second time after both queries have returned, and the rows
     * are filtered against that read: a restore writes a row's entry before it inserts the row,
     * so a row a concurrent restore inserted is never mistaken for a late one (plan 2.4).
     * With nothing late and nothing dropped, the forward cursor is returned as it is.
     */
    private @NonNull Cursor getSmsItemsWithLookBack(@NonNull DataTypePreferences preferences, long watermark,
                                                    @Nullable ContactGroupIds group, int max) {
        boolean lookBack = true;
        if (!preferences.hasSmsBackupRecordMarker()) {
```
new:
```java
     * not counted. The forward query (unchanged text) takes the remaining budget. While the record
     * holds an entry above the watermark (normally none) it has no LIMIT, because several rows can
     * share that entry and all of them are dropped; the limit is then applied to the rows that are left.
     *
     * <p>U-084: a restore, a Reset or another backup may run at the same time. The rows are compared
     * with the record of the start of the run and with every entry written since ({@link
     * DataTypePreferences.SmsSelection}). So no row that was backed up before the run looks late when
     * its entry is pruned or cleared meanwhile, and no row that a restore has inserted meanwhile looks
     * new, because the restore writes a row's entry before it inserts the row.
     * With nothing late and nothing dropped, the forward cursor is returned as it is.
     */
    private @NonNull Cursor getSmsItemsWithLookBack(@NonNull DataTypePreferences preferences,
                                                    @NonNull DataTypePreferences.SmsSelection run,
                                                    @Nullable ContactGroupIds group, int max) {
        final long watermark = run.watermark;
        boolean lookBack = true;
        if (!run.marked) {
```

#### E-7 Fetcher part 1 (the count of the late rows)

old:
```java
        // First read: only to size the forward query's LIMIT.
        final Set<String> before = preferences.getSmsBackupRecord();
```
new:
```java
        // The record as it is stored now: what a run before U-084 went by. Read before the look, so that the
        // look knows every entry it has.
        final Set<String> stored = preferences.getSmsBackupRecord();
        // First look, to count the late rows (after an upgrade with this run's seed or another backup's).
        final Set<String> before = run.entries();
```

#### E-8 Prefs part 1 (the append tells the selections)

old:
```java
            }
            SmsBackupWindow.prune(record, watermark);
```
new:
```java
            }
            tellSelectionsAndPrune(record, watermark);
```

#### E-9 Fetcher part 1 (item 10: the LIMIT; one watermark)

old:
```java
                forward = performQuery(queryBuilder.buildQueryForDataType(DataType.SMS, group,
                        max > 0 ? remaining + SmsBackupWindow.countAbove(before, watermark) : max));
            }
```
new:
```java
                // U-084 (BUG-031, item 10): recorded rows above the watermark are returned by the query and
                // would fill a LIMIT. How many there are is not known, so then there is none. Looked up
                // again here, because a restore may have written such entries since the run began.
                raised = Math.max(watermark, preferences.getMaxSyncedDate(DataType.SMS));
                final boolean recordedAbove = SmsBackupWindow.countAbove(run.entries(), watermark) > 0;
                forward = performQuery(queryBuilder.getQueryForSMS(group, watermark, recordedAbove ? -1 : remaining));
            }
```

#### E-10 Fetcher part 1 (item 8: the record of the start and all that came since)

old:
```java
            // Second read, after both queries have returned (REQ-MODERNIZATION-020 AC-16 with a restore
            // running at the same time): every restored row these queries returned is in this read.
            final Set<String> record = preferences.getSmsBackupRecord();
            return selectRows(record, watermark, max, remaining, window, forward);
```
new:
```java
            // Last look, after both queries have returned (REQ-MODERNIZATION-020 AC-16 with a restore
            // running at the same time): every restored row these queries returned is known by now. A row
            // is late here only if it was counted as late above, because the known entries only grow: so
            // forward rows are taken only when all late ones are.
            final Set<String> record = run.entries();
            final int first = max > 0 ? max - Math.min(lateStored, max) : Integer.MAX_VALUE;
            final int asked = max > 0 && first > 0 ? first + SmsBackupWindow.countAbove(stored, watermark) : first;
            return selectRows(record, watermark, raised, max, remaining, first, asked, window, forward);
```

#### E-11 RW part 1 (the raise under the lock)

old:
```kotlin
                if (timestamp != null &&
                    preferences.dataTypePreferences.getMaxSyncedDate(DataType.SMS) < timestamp) {
                    preferences.dataTypePreferences.setMaxSyncedDate(DataType.SMS, timestamp)
                }
```
new:
```kotlin
                if (timestamp != null) {
                    // U-084 (BUG-031, item 4): only to a higher date, compared under the record's lock.
                    preferences.dataTypePreferences.raiseSmsWatermark(timestamp)
                }
```

#### E-12 BW part 2 (comment)

old:
```kotlin
 *   - setMaxSyncedDate per type after append (AC-10d / BackupTask.java:285)
```
new:
```kotlin
 *   - setMaxSyncedDateAfterAppend per type after append (AC-10d / BackupTask.java:285)
```

#### E-13 BW part 2 (comment)

old:
```kotlin
     * BUG-010 fix (U-042): the watermark ([DataTypePreferences.setMaxSyncedDate]) is advanced
```
new:
```kotlin
     * BUG-010 fix (U-042): the watermark ([DataTypePreferences.setMaxSyncedDateAfterAppend]) is advanced
```

#### E-14 BW part 2 (comment)

old:
```kotlin
     * the loop before [setMaxSyncedDate] can be called, so the watermark is never updated for
```
new:
```kotlin
     * the loop before [setMaxSyncedDateAfterAppend] can be called, so the watermark is never updated for
```

#### E-15 BW part 2 (comment)

old:
```kotlin
     *   3. [DataTypePreferences.setMaxSyncedDate] — reached ONLY after a confirmed append
```
new:
```kotlin
     *   3. [DataTypePreferences.setMaxSyncedDateAfterAppend] — reached ONLY after a confirmed append
```

#### E-16 BW part 2 (comments)

old:
```kotlin
        // The watermark is advanced to EXACTLY this value — never to a separately-computed
        // date and never ahead of unconfirmed messages.
        // If openFolder or appendMessages throws, confirmedMaxDate is never assigned
        // and setMaxSyncedDate is never called for this batch.
```
new:
```kotlin
        // The watermark is advanced from this value only — never from a separately-computed
        // date and never ahead of unconfirmed messages. For MMS and call log it becomes this
        // value, for SMS the higher of the stored date and this value.
        // If openFolder or appendMessages throws, confirmedMaxDate is never assigned
        // and setMaxSyncedDateAfterAppend is never called for this batch.
```

#### E-17 BW part 2 (comment)

old:
```kotlin
        // BUG-010 fix: watermark advances ONLY to confirmedMaxDate (the value
        // returned by appendMessages, not wall-clock time and not a pre-computed
        // result field). Per-batch write for durable checkpoint behavior (U-016).
```
new:
```kotlin
        // BUG-010 fix: the watermark is written ONLY from confirmedMaxDate (the value
        // returned by appendMessages, not wall-clock time and not a pre-computed
        // result field). Per-batch write for durable checkpoint behavior (U-016).
```

#### E-18 BW part 2 (the log line)

old:
```kotlin
        Log.d(TAG, "BackupWorker: watermark advanced for $type to $confirmedMaxDate")
```
new:
```kotlin
        // U-084 (BUG-031, item 6): a late SMS leaves the watermark where it is, and the log says so.
        // Compared for SMS only: the stored MMS date is in seconds.
        val stored = if (type == DataType.SMS) dataTypePreferences.getMaxSyncedDate(type) else confirmedMaxDate
        if (stored == confirmedMaxDate) {
            Log.d(TAG, "BackupWorker: watermark advanced for $type to $confirmedMaxDate")
        } else {
            Log.d(TAG, "BackupWorker: append confirmed for $type dated $confirmedMaxDate, watermark stays at $stored")
        }
```

#### E-19 K9 part 2 (comment)

old:
```java
            // set during conversion — never from wall-clock time. Callers use this return
            // value (not a separately-computed date) as the watermark, making
            // "watermark = confirmed-append date" compiler-enforced.
```
new:
```java
            // set during conversion — never from wall-clock time. The caller writes the watermark
            // from this return value only, not from a separately-computed date. For MMS and call log
            // the watermark becomes this date; for SMS this date is the lower bound of the new
            // watermark, which never moves down.
```

#### E-20 Conv part 2 (comment)

old:
```java
                // column type checking is API level >= 11
```
new:
```java
                // column type checking is API level >= 11
                // U-084: SmsBackupWindow.entryOf uses the same text for such a value. The two must stay
                // equal: otherwise the entry stored after the upload does not match the SMS on the
                // phone, and the next backup uploads it again.
```

#### E-21 Prefs part 1 (an examined row)

old:
```java
            record.add(entry);
            SmsBackupWindow.prune(record, storedSmsWatermark());
```
new:
```java
            record.add(entry);
            tellSelectionsAndPrune(record, storedSmsWatermark());
```

#### E-22 Prefs part 1 (the seeding)

old:
```java
            record.addAll(entries);
            SmsBackupWindow.prune(record, storedSmsWatermark());
```
new:
```java
            record.addAll(entries);
            tellSelectionsAndPrune(record, storedSmsWatermark());
```

#### E-23 Prefs part 1 (Skip)

old:
```java
            record.addAll(entries);
            SmsBackupWindow.prune(record, watermark);
```
new:
```java
            record.addAll(entries);
            tellSelectionsAndPrune(record, watermark);
```

#### E-24 Prefs part 1 (the restore)

old:
```java
            SmsBackupWindow.prune(record, stored);
```
new:
```java
            tellSelectionsAndPrune(record, stored);
```

#### E-25 Prefs part 1 (an import)

old:
```java
import java.util.EnumSet;
import java.util.List;
```
new:
```java
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
```

#### E-26 Fetcher part 1 (the watermark somebody else has raised)

old:
```java
        Cursor forward = null;
        final int remaining;
```
new:
```java
        Cursor forward = null;
        // U-084: the stored watermark just before the forward query, when somebody has raised it meanwhile.
        long raised = watermark;
        final int remaining;
```

#### E-27 Fetcher part 1 (the choice beside a raise)

old:
```java
    private static @NonNull Cursor selectRows(@NonNull Set<String> record, long watermark, int max, int remaining,
                                              @NonNull Cursor window, @Nullable Cursor forward) {
```
new:
```java
    private static @NonNull Cursor selectRows(@NonNull Set<String> record, long watermark, long raised, int max,
                                              int remaining, int first, int asked,
                                              @NonNull Cursor window, @Nullable Cursor forward) {
```

#### E-28 Fetcher part 1 (the same)

old:
```java
        if (forward != null) {
            final int entriesAbove = SmsBackupWindow.countAbove(record, watermark);
```
new:
```java
        if (forward != null && raised > watermark) {
            accepted.addAll(chooseBesideARaise(record, raised, max > 0 ? remaining : Integer.MAX_VALUE, first, asked, forward));
        } else if (forward != null) {
            final int entriesAbove = SmsBackupWindow.countAbove(record, watermark);
```

#### E-29 Fetcher part 1 (the method)

old:
```java
    /** The rows of both queries that the record does not hold. If it throws, the caller closes both cursors. */
```
new:
```java
    /**
     * U-084: the forward rows, in the order of upload, of a run during which a restore or another backup
     * has raised the watermark. If it is raised further, a later run looks only at SMS less than W below
     * it, so it matters which ones wait, for a place of the per-run limit or because the upload stops.
     * First come the rows a run before U-084 would have taken: at most {@code first} of the {@code asked}
     * first rows above the raise. Then the oldest of the others, as long as there are places.
     *
     * @return at most {@code places} positions of rows the record does not hold; date order holds within
     *         each of the two groups only
     */
    private static @NonNull List<Integer> chooseBesideARaise(@NonNull Set<String> record, long raised, int places,
                                                             int first, int asked, @NonNull Cursor forward) {
        final List<Integer> chosen = new ArrayList<Integer>();
        final List<Integer> others = new ArrayList<Integer>();
        int above = 0;
        for (int i = 0; (above < asked || chosen.size() + others.size() < places) && forward.moveToPosition(i); i++) {
            final String entry = SmsBackupWindow.entryOf(forward);
            if (entry == null || SmsBackupWindow.countAbove(Collections.singleton(entry), raised) > 0) above++;
            if (isRecorded(record, entry)) continue;
            (above > 0 && above <= asked && chosen.size() < first ? chosen : others).add(i);
        }
        for (int i = 0; i < others.size() && chosen.size() < places; i++) chosen.add(others.get(i));
        return chosen;
    }

    /** The rows of both queries that the record does not hold. If it throws, the caller closes both cursors. */
```

#### E-30 Fetcher part 1 (an import)

old:
```java
import java.util.ArrayList;
import java.util.HashSet;
```
new:
```java
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
```

#### E-31 Fetcher part 1 (the late rows, counted twice)

old:
```java
            int lateBefore = 0;
            for (int i = 0; window.moveToPosition(i); i++) {
                if (!isRecorded(before, SmsBackupWindow.entryOf(window))) lateBefore++;
            }
```
new:
```java
            int lateBefore = 0;
            int lateStored = 0;
            for (int i = 0; window.moveToPosition(i); i++) {
                final String entry = SmsBackupWindow.entryOf(window);
                if (!isRecorded(before, entry)) lateBefore++;
                if (!isRecorded(stored, entry)) lateStored++;
            }
```

#### E-32 Fetcher part 1 (the order beside a raise is kept)

old:
```java
        if (late.isEmpty() && forward != null && accepted.size() == forward.getCount()) {
```
new:
```java
        if (late.isEmpty() && forward != null && raised == watermark && accepted.size() == forward.getCount()) {
```

### 3.2 New file

Written by the tool (LF). Blob `9e40da701107f74b67330b289f2b4c557b7a35dc` (A7; before: `de3c63c8…`). It uses `LateVisibleSmsFixtures.kt`, `SmsBinaryColumnFixtures.kt`, `WorkerLogs.kt`, `SmsProviderFaults.kt` (U-082) and `InMemoryCheckpointStore` unedited. **No production seam is needed:** the hooks are `ProviderDouble.beforeQuery`
and a `SharedPreferences` handed to the existing constructor `Preferences(Context, SharedPreferences)`.

#### F-1 `app/src/test/java/com/zegoggles/smssync/service/SmsRecordOverlapTest.kt`

```kotlin
package com.zegoggles.smssync.service

import android.content.ContentValues
import android.content.SharedPreferences
import android.database.sqlite.SQLiteException
import android.provider.CallLog
import android.util.Log
import androidx.preference.PreferenceManager
import androidx.work.ListenableWorker
import androidx.work.testing.TestListenableWorkerBuilder
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.mail.DataType
import com.zegoggles.smssync.preferences.DataTypePreferences
import com.zegoggles.smssync.preferences.Preferences
import com.zegoggles.smssync.preferences.SmsBackupWindow
import com.zegoggles.smssync.service.SmsFixture.D
import com.zegoggles.smssync.service.SmsFixture.HOUR
import com.zegoggles.smssync.service.SmsFixture.INBOX
import com.zegoggles.smssync.service.SmsFixture.SENT
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLog

/**
 * U-084 (BUG-031, items 4, 6, 8 and 10): a restore or a Reset that overlaps a backup loses no late
 * SMS, lowers no watermark and causes no second upload; a second backup causes none that the first
 * could have known of; recorded rows do not use up the per-run limit; the log says what happened to
 * the watermark; and the window cursor is closed when the forward query fails. Backups run through
 * BackupWorker.doWork, restores through RestoreWorker's insert loop, three tests call the fetch or
 * the preferences directly.
 *
 * Every overlap is one fixed interleaving. Between two queries the other operation runs on the same
 * thread, from the provider double's hook. Between two reads of the preferences it runs on a thread
 * of its own ([OtherOperation]): a lock does not hold up the thread that has it, so an operation on
 * the same thread would show nothing.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class SmsRecordOverlapTest {

    private lateinit var h: LateSmsHarness

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        h = LateSmsHarness(RuntimeEnvironment.application)
    }

    /** One backup, which must succeed. */
    private fun backup(sharedPreferences: SharedPreferences? = null): RecordingTransport {
        val transport = RecordingTransport()
        assertThat(h.backup(transport, sharedPreferences = sharedPreferences))
            .isInstanceOf(ListenableWorker.Result.Success::class.java)
        return transport
    }

    private fun ids(t: RecordingTransport) = t.appended.map { it.smsId!!.toLong() }

    private fun restored(date: Long) = ContentValues().apply {
        put("date", date); put("address", "+15550300001"); put("body", "restored $date"); put("type", INBOX); put("read", 1)
    }

    /** One restore of [items], which must succeed. */
    private fun restore(preferences: Preferences, vararg items: ContentValues) {
        val worker = TestListenableWorkerBuilder<RestoreWorker>(h.context)
            .setWorkerFactory(RestoreWorker.TestableRestoreWorkerFactory(InMemoryCheckpointStore(), RestoreInsertInterceptor.NoOp))
            .setRunAttemptCount(0)
            .setTags(emptyList())
            .build() as RestoreWorker
        val result = runBlocking { worker.executeRestoreWithValues(items.toList(), 0, preferences, h.context, "u084_overlap") }
        assertThat(result).isInstanceOf(ListenableWorker.Result.Success::class.java)
    }

    /** The first row raises the watermark to D + 3 h; the entry of the second prunes the record up to D - 3 h. */
    private fun restoreThatPrunes() = restore(h.preferences, restored(D + 3 * HOUR), restored(D + 2 * HOUR))

    /** Runs [action] once, at the start of the next query whose selection begins with [selection]. */
    private fun atTheNextQuery(selection: String, action: () -> Unit) {
        h.sms.beforeQuery = {
            if (it.startsWith(selection)) {
                h.sms.beforeQuery = null
                action()
            }
        }
    }

    // ---- AC-1 ------------------------------------------------------------------------------------

    /** AC-1: a backup commits D + 2 h after the restore has read the watermark for its raise to D + 1 h. */
    @Test
    fun restoreRaise_overlappingBackup() {
        h.dataTypePreferences.setMaxSyncedDate(DataType.SMS, D)
        val backupPreferences = Preferences(h.context).dataTypePreferences
        val row = mapOf("date" to (D + 2 * HOUR).toString(), "address" to PHONE, "body" to "uploaded meanwhile")
        val commit = OtherOperation { backupPreferences.setMaxSyncedDateAfterAppend(DataType.SMS, D + 2 * HOUR, listOf(row)) }
        val watched = WatchedPreferences(h) {
            // The restore also reads the watermark before the insert, for the row's entry. That is not the raise.
            if (!commit.started && h.sms.rows.isNotEmpty()) commit.startAndWait()
        }
        restore(Preferences(h.context, watched), restored(D + HOUR))
        assertWithMessage("the commit began during the raise").that(commit.started).isTrue()
        commit.finish()
        assertWithMessage("watermark after both").that(h.watermark()).isEqualTo(D + 2 * HOUR)
    }

    // ---- AC-2: a Reset during a backup --------------------------------------------------------------

    /**
     * Two uploaded SMS, one late SMS and one new one. The backup with the Reset uploads the late and the
     * new SMS and nothing else, whenever the Reset lands ([arrange] prepares it; null is the app's own
     * preferences). The next backup uploads the two others, because the Reset has emptied the record.
     */
    private fun resetDuringABackup(arrange: () -> SharedPreferences?) {
        val recorded = listOf(h.sms.add(D - HOUR, PHONE, "backed up"), h.sms.add(D, PHONE, "watermark row"))
        assertThat(ids(backup())).isEqualTo(recorded)
        val late = h.sms.add(D - 2 * HOUR, PHONE, "late")
        val new = h.sms.add(D + MINUTE, PHONE, "new")
        val preferences = arrange()
        assertWithMessage("uploads of the backup with the Reset").that(ids(backup(preferences))).containsExactly(late, new).inOrder()
        assertThat(h.sms.beforeQuery).isNull()
        assertWithMessage("uploads of the next backup").that(ids(backup())).isEqualTo(recorded)
        assertThat(backup().calls).isEmpty()
    }

    private fun reset() = h.dataTypePreferences.clearLastSyncData()

    /** AC-2: at the start of the window query, between the run's two uses of the watermark. */
    @Test
    fun resetBetweenTheQueries() = resetDuringABackup {
        atTheNextQuery(WINDOW) { reset() }
        null
    }

    /** At the start of the forward query, before the record is read again. */
    @Test
    fun resetDuringTheForwardQuery() = resetDuringABackup {
        atTheNextQuery(FORWARD) { reset() }
        null
    }

    /** After the backup has read the watermark and before it reads the marker and the record. */
    @Test
    fun resetBetweenWatermarkAndRecord() = resetDuringABackup {
        val reset = OtherOperation { reset() }
        atTheNextQuery(WINDOW) {
            check(reset.started) { "the Reset has not begun" }
            reset.finish()
        }
        WatchedPreferences(h) { if (!reset.started) reset.startAndWait() }
    }

    // ---- AC-3, P-4: a restore during a backup with a per-run limit ----------------------------------

    /** Limit 2, watermark D, two uploaded SMS about five hours below it, and one late SMS at D - 4 h. */
    private fun oneLateSmsAndLimitTwo(): Long {
        h.sms.add(D - 5 * HOUR, PHONE, "uploaded 1")
        h.sms.add(D - 5 * HOUR + MINUTE, PHONE, "uploaded 2")
        h.sms.add(D, PHONE, "watermark row")
        assertThat(ids(backup())).hasSize(3)
        assertThat(h.watermark()).isEqualTo(D)
        h.setMaxItemsPerSync(2)
        return h.sms.add(D - 4 * HOUR, PHONE, "late")
    }

    private fun assertUploadedOnce(late: Long, overlapped: RecordingTransport) {
        assertThat(h.sms.beforeQuery).isNull()
        assertThat(h.sms.rows).hasSize(6)
        assertThat(h.watermark()).isEqualTo(D + 3 * HOUR)
        assertWithMessage("uploads of this backup and the next").that(ids(overlapped) + ids(backup())).containsExactly(late)
        assertWithMessage("transport calls of a further backup").that(backup().calls).isEmpty()
    }

    /** AC-3, first case: the restore runs at the start of the forward query. */
    @Test
    fun restorePrunes_duringForwardQuery_lateSmsUploaded() {
        val late = oneLateSmsAndLimitTwo()
        atTheNextQuery(FORWARD) { restoreThatPrunes() }
        assertUploadedOnce(late, backup())
    }

    /** AC-3, second case: the restore runs at the start of the window query. */
    @Test
    fun restorePrunes_duringWindowQuery_lateSmsUploaded() {
        val late = oneLateSmsAndLimitTwo()
        atTheNextQuery(WINDOW) { restoreThatPrunes() }
        assertUploadedOnce(late, backup())
    }

    /** P-4: the restore begins after the backup has read the watermark and before it reads the record. */
    @Test
    fun restorePrunes_betweenWatermarkAndRecord_lateSmsUploaded() {
        val late = oneLateSmsAndLimitTwo()
        val restore = OtherOperation { restoreThatPrunes() }
        val watched = WatchedPreferences(h) { if (!restore.started) restore.startAndWait() }
        atTheNextQuery(WINDOW) { restore.finish() }
        val overlapped = backup(watched)
        assertWithMessage("the restore began during the reading").that(restore.started).isTrue()
        assertUploadedOnce(late, overlapped)
    }

    /** An upgrade (a watermark, no marker): the restore prunes the entries the seeding is about to write. */
    @Test
    fun upgradeSeeding_restorePrunesDuringTheSeedQuery_nothingUploaded() {
        h.dataTypePreferences.setMaxSyncedDate(DataType.SMS, D)
        h.sms.add(D - 5 * HOUR, PHONE, "on the phone 1")
        h.sms.add(D - 4 * HOUR, PHONE, "on the phone 2")
        // The seed query is the first query of the run; its selection is the window query's.
        atTheNextQuery(WINDOW) { restoreThatPrunes() }
        assertWithMessage("uploads after the upgrade").that(ids(backup())).isEmpty()
        assertThat(h.sms.rows).hasSize(4)
        assertThat(backup().calls).isEmpty()
    }

    /**
     * Guard: two SMS restored above the watermark after the backup began must not use up its limit of 2.
     * The new SMS behind them would wait for the next backup, and by then the restore has raised the
     * watermark by ten hours, so that no later backup looks for it.
     */
    @Test
    fun restoredRowsAboveTheWatermark_duringWindowQuery_newSmsUploaded() {
        h.sms.add(D, PHONE, "watermark row")
        assertThat(ids(backup())).hasSize(1)
        h.setMaxItemsPerSync(2)
        val new = h.sms.add(D + 2 * HOUR, PHONE, "new")
        atTheNextQuery(WINDOW) { restore(h.preferences, restored(D + HOUR), restored(D + 90 * MINUTE)) }
        val overlapped = backup()
        assertThat(h.sms.beforeQuery).isNull()
        restore(h.preferences, restored(D + 10 * HOUR))
        assertWithMessage("uploads of the new SMS").that(ids(overlapped) + ids(backup())).containsExactly(new)
        assertThat(backup().calls).isEmpty()
        assertThat(h.watermark()).isEqualTo(D + 10 * HOUR)
    }

    private fun later(vararg hours: Double) = hours.map { h.sms.add(D + (it * HOUR).toLong(), PHONE, "waiting $it") }

    private fun watermarkAtDAndLimit(limit: Int) {
        h.sms.add(D, PHONE, "watermark row")
        assertThat(ids(backup())).hasSize(1)
        h.setMaxItemsPerSync(limit)
    }

    /** A restored SMS whose entry is pruned as soon as it is written takes no place of the limit. */
    @Test
    fun restoredRowPrunedAtOnce_newSmsUploaded() {
        watermarkAtDAndLimit(1)
        val new = later(9.0)
        // D + 8 h raises the watermark, so that the entry of D + 1 h is W or more below it.
        atTheNextQuery(WINDOW) { restore(h.preferences, restored(D + 8 * HOUR), restored(D + HOUR)) }
        val overlapped = backup()
        restore(h.preferences, restored(D + 16 * HOUR))
        assertWithMessage("uploads of the new SMS").that(ids(overlapped) + ids(backup())).isEqualTo(new)
        assertThat(backup().calls).isEmpty()
    }

    /** Nor does an SMS that other backups have uploaded, and pruned, since this one began. */
    @Test
    fun otherBackupsUploadAndPrune_newSmsUploaded() {
        watermarkAtDAndLimit(1)
        val before = later(1.0, 8.0)
        var new = emptyList<Long>()
        atTheNextQuery(WINDOW) {
            assertThat(ids(backup()) + ids(backup())).isEqualTo(before)
            new = later(9.0)
        }
        val overlapped = backup()
        restore(h.preferences, restored(D + 16 * HOUR))
        assertWithMessage("uploads after the other backups").that(ids(overlapped) + ids(backup())).isEqualTo(new)
        assertThat(backup().calls).isEmpty()
    }

    /** SMS above a raise come first, as if the run had begun there; the place left goes to the oldest of the others. */
    @Test
    fun raiseDuringWindowQuery_smsAboveItFirst_thenTheOldest() {
        watermarkAtDAndLimit(2)
        val (plus1, plus2, plus4) = later(1.0, 2.0, 4.0)
        atTheNextQuery(WINDOW) { restore(h.preferences, restored(D + 3 * HOUR)) }
        assertWithMessage("uploads of three backups").that((1..3).map { ids(backup()) })
            .containsExactly(listOf(plus4, plus1), listOf(plus2), emptyList<Long>()).inOrder()
    }

    /**
     * Guard: the first backup after an upgrade, and a restore raises the watermark during the seed query.
     * A run before U-084 spent its place on the SMS at D, whose entry was pruned. So D + 11 h does not
     * come first: its upload would put D + 2 h out of the reach of every later backup.
     */
    @Test
    fun raiseDuringTheSeedQuery_olderSmsIsNotPassedOver() {
        h.dataTypePreferences.setMaxSyncedDate(DataType.SMS, D)
        h.sms.add(D, PHONE, "uploaded by the old version")
        h.setMaxItemsPerSync(1)
        val waiting = later(2.0, 11.0)
        atTheNextQuery(WINDOW) { restore(h.preferences, restored(D + 7 * HOUR)) }
        assertWithMessage("uploads of four backups").that((1..4).flatMap { ids(backup()) }).containsAtLeastElementsIn(waiting)
    }

    /** Guard, without a limit: the upload stops after one SMS, and it was the one above the raise, as before U-084. */
    @Test
    fun uploadStops_smsAboveTheRaiseWentFirst() {
        watermarkAtDAndLimit(-1)
        val (plus1, plus4) = later(1.0, 4.0)
        atTheNextQuery(WINDOW) { restore(h.preferences, restored(D + 3 * HOUR)) }
        val stopped = RecordingTransport().apply { beforeAppend = { check(appended.isEmpty()) { "fixture: the upload stops" } } }
        h.backup(stopped)
        assertWithMessage("uploads before the stop").that(ids(stopped)).containsExactly(plus4)
        assertWithMessage("uploads of the next backup").that(ids(backup())).containsExactly(plus1)
    }

    /**
     * Guard: a recorded row above the raise stands for the place it had in a query with a LIMIT. Without
     * that, D + 9 h would be uploaded first and put D + 1 h out of the reach of every later backup.
     */
    @Test
    fun recordedRowAboveARaise_olderSmsIsNotPassedOver() {
        watermarkAtDAndLimit(1)
        val waiting = later(1.0, 9.0)
        atTheNextQuery(WINDOW) {
            restore(h.preferences, restored(D + 3 * HOUR))
            // A restore that is between the insert of D + 4 h and its raise.
            h.dataTypePreferences.recordRestoredSms(restored(D + 4 * HOUR))
            h.sms.add(D + 4 * HOUR, "+15550300001", "restored ${D + 4 * HOUR}")
        }
        assertWithMessage("uploads of four backups").that((1..4).flatMap { ids(backup()) }).isEqualTo(waiting)
    }

    // ---- What a running backup hears --------------------------------------------------------------

    /** Every method that adds an entry tells the running backup, also when the entry does not stay. */
    @Test
    fun everyWayIntoTheRecord_isHeard() {
        watermarkAtDAndLimit(-1)
        later(1.0, 2.0, 3.0, 4.0, 5.0)
        fun text(hours: Int) = "waiting $hours.0"
        fun entry(hours: Int) = SmsBackupWindow.entryOf("${D + hours * HOUR}", PHONE, text(hours))!!
        atTheNextQuery(WINDOW) {
            val preferences = Preferences(h.context).dataTypePreferences
            preferences.raise(D + 12 * HOUR) // from here on each of these entries is pruned when it is written
            preferences.setMaxSyncedDateAfterAppend(DataType.SMS, D + HOUR,
                listOf(mapOf("date" to "${D + HOUR}", "address" to PHONE, "body" to text(1))))
            preferences.recordExaminedSms(smsRow(D + 2 * HOUR, PHONE, text(2)))
            preferences.seedSmsBackupRecord(listOf(entry(3)))
            preferences.setSmsWatermarkAndSeed(D + 12 * HOUR, listOf(entry(4)))
            preferences.recordRestoredSms(ContentValues().apply { put("date", D + 5 * HOUR); put("address", PHONE); put("body", text(5)) })
            assertWithMessage("entries that stayed").that(preferences.getSmsBackupRecord()).isEmpty()
        }
        assertWithMessage("uploads of SMS that were recorded meanwhile").that(ids(backup())).isEmpty()
    }

    private fun DataTypePreferences.raise(date: Long) = setMaxSyncedDate(DataType.SMS, date)

    /** Two backups choose at the same time. Both hear of the first row; the outer one still hears after the inner one has ended. */
    @Test
    fun twoBackupsChooseAtOnce_bothHear() {
        watermarkAtDAndLimit(-1)
        val inner = RecordingTransport()
        atTheNextQuery(WINDOW) {
            atTheNextQuery(WINDOW) { restore(h.preferences, restored(D + 8 * HOUR), restored(D + HOUR)) }
            h.backup(inner)
            restore(h.preferences, restored(D + 90 * MINUTE))
        }
        val outer = backup()
        assertThat(h.sms.beforeQuery).isNull()
        assertThat(h.sms.rows).hasSize(4)
        assertWithMessage("uploads of restored SMS").that(ids(inner) + ids(outer)).isEmpty()
        assertThat(backup().calls).isEmpty()
    }

    /** One fetch without a backup around it. */
    private fun fetch() =
        BackupItemsFetcher(h.context.contentResolver, BackupQueryBuilder(h.dataTypePreferences)).getItemsForDataType(DataType.SMS, null, -1).close()

    /** A backup is told only while it chooses. The list is private, so the test reads it by reflection. */
    @Test
    fun selectionEndsWithTheFetch_alsoWhenItFails() {
        val list = DataTypePreferences::class.java.getDeclaredField("SMS_SELECTIONS").apply { isAccessible = true }.get(null) as List<*>
        val during = mutableListOf<Int>()
        fun check(case: String) = assertWithMessage("selections after $case").that(list).isEmpty()
        h.sms.beforeQuery = { during += list.size }
        fetch()
        check("a first run")
        assertThat(during).containsExactly(0)
        h.dataTypePreferences.setMaxSyncedDate(DataType.SMS, D)
        fetch()
        check("a look-back")
        assertWithMessage("selections during the seed, window and forward query").that(during.drop(1)).containsExactly(1, 1, 1)
        for (query in listOf(WINDOW, FORWARD)) {
            h.sms.beforeQuery = { if (it.startsWith(query)) throw SecurityException("fixture") }
            assertThrows(SecurityException::class.java) { fetch() }
            check("an exception at [$query]")
        }
        h.sms.beforeQuery = { if (it.startsWith(WINDOW)) throw SQLiteException("fixture") }
        fetch()
        check("a failed window query")
    }

    /**
     * A look at what a backup knows waits for a write that another thread has begun, and then knows its
     * entry. The restore reads the watermark while it holds the record's lock, before it tells anybody.
     * The two methods are called by reflection, because they do not exist before the change.
     */
    @Test
    fun lookDuringAWrite_waitsForItsEntry() {
        h.dataTypePreferences.setMaxSyncedDate(DataType.SMS, D)
        val run = DataTypePreferences::class.java.getMethod("beginSmsSelection").invoke(h.dataTypePreferences) as AutoCloseable
        run.use {
            var seen: Set<*> = emptySet<String>()
            val look = OtherOperation { seen = run.javaClass.getMethod("entries").invoke(run) as Set<*> }
            val restoring = Preferences(h.context, WatchedPreferences(h) { if (!look.started) look.startAndWait() }).dataTypePreferences
            restoring.recordRestoredSms(restored(D + HOUR))
            look.finish()
            assertWithMessage("entries seen by a look during the write").that(seen).hasSize(1)
        }
    }

    // ---- A cursor (QA of story U-082, F-1) -----------------------------------------------------------

    /** Guard: when the forward query throws there is no forward cursor yet. The window cursor is closed all the same. */
    @Test
    fun forwardQueryThrows_windowCursorClosed() {
        h.dataTypePreferences.setMaxSyncedDate(DataType.SMS, D)
        val faults = SmsProviderFaults(h.sms)
        registerProvider(h.context, "sms", faults)
        faults.answer(SmsQuery.FORWARD) { throw IllegalStateException("fixture: no answer") }
        val thrown = assertThrows(IllegalStateException::class.java) { fetch() }
        assertThat(thrown).hasMessageThat().isEqualTo("fixture: no answer")
        assertWithMessage("window cursor closed").that(faults.lastCursor(SmsQuery.WINDOW).isClosed).isTrue()
    }

    // ---- BUG-031, item 10 -------------------------------------------------------------------------

    /**
     * Limit 1 and two rows above the watermark that share one recorded key: same date, no address (so
     * the converter rejects them and the watermark stays below them), same text. The first backup
     * records the key. The later SMS follow, one per backup.
     */
    @Test
    fun limitOne_twoRowsShareARecordedKey_laterSmsUploaded() {
        h.sms.add(D, PHONE, "watermark row")
        assertThat(ids(backup())).hasSize(1)
        h.setMaxItemsPerSync(1)
        repeat(2) { h.sms.add(D + 1000, "", "no address") }
        val later1 = h.sms.add(D + 2000, PHONE, "later 1")
        val later2 = h.sms.add(D + 3000, PHONE, "later 2")
        assertWithMessage("uploads of four backups").that((1..4).map { ids(backup()) })
            .containsExactly(emptyList<Long>(), listOf(later1), listOf(later2), emptyList<Long>()).inOrder()
        assertThat(h.watermark()).isEqualTo(D + 3000)
    }

    // ---- AC-4 ------------------------------------------------------------------------------------

    /** AC-4: a late SMS, an SMS that advances the watermark, an MMS (its date is in seconds) and a call. */
    @Test
    fun logLine_lateSms() {
        h.sms.add(D, PHONE, "watermark row")
        assertThat(ids(backup())).hasSize(1)
        val mms = h.registerMms()
        registerProvider(h.context, "mms", MmsWithAddressAndText(mms, PHONE))
        h.dataTypePreferences.setBackupEnabled(true, DataType.MMS)
        h.dataTypePreferences.setBackupEnabled(true, DataType.CALLLOG)
        h.sms.add(D - HOUR, PHONE, "late")
        h.sms.add(D + MINUTE, PHONE, "new")
        mms.add(D / 1000 + 120, null, null, type = SENT)
        h.registerCallLog().add(D + 3 * MINUTE, PHONE, null, type = CallLog.Calls.INCOMING_TYPE)
        ShadowLog.clear()
        assertThat(backup().appended).hasSize(4)
        assertWithMessage("lines about the watermark").that(workerLogs(Log.DEBUG).map { it.msg }.filter { "watermark" in it })
            .containsExactly(
                "BackupWorker: append confirmed for SMS dated ${D - HOUR}, watermark stays at $D",
                "BackupWorker: watermark advanced for SMS to ${D + MINUTE}",
                "BackupWorker: watermark advanced for MMS to ${D / 1000 + 120}",
                "BackupWorker: watermark advanced for CALLLOG to ${D + 3 * MINUTE}").inOrder()
    }

    private companion object {
        const val MINUTE = 60_000L
        const val PHONE = "+15550100001"
        /** How the selections of the window query (and the seed query) and of the forward query begin. */
        const val WINDOW = "date > ? AND date <= ?"
        const val FORWARD = "date > ? AND type <> ?"
    }
}

/** The app's preferences; [afterRead] is called each time the SMS watermark has been read, before the reader has the value. */
private class WatchedPreferences(h: LateSmsHarness, private val afterRead: () -> Unit) :
    SharedPreferences by PreferenceManager.getDefaultSharedPreferences(h.context) {
    private val delegate = PreferenceManager.getDefaultSharedPreferences(h.context)

    override fun getLong(key: String?, defValue: Long): Long {
        val value = delegate.getLong(key, defValue)
        if (key == DataType.SMS.maxSyncedPreference) afterRead()
        return value
    }
}

/** Another operation of the app, on a thread of its own, begun while the calling thread stands between two reads. */
private class OtherOperation(private val action: () -> Unit) {
    var started = false
        private set
    private var failure: Throwable? = null
    private val thread = Thread { try { action() } catch (t: Throwable) { failure = t } }.apply { isDaemon = true }

    /**
     * Returns when the operation is finished. Or when it has been waiting for a lock for half a second
     * (50 looks in a row, 10 ms apart): the calling thread holds that lock, and the operation goes on
     * once it is released. After 3000 looks without either the test fails: no order was forced.
     */
    fun startAndWait() {
        started = true
        thread.start()
        var looks = 0
        var blocked = 0
        while (thread.isAlive && blocked < 50 && looks++ < 3000) {
            thread.join(10)
            blocked = if (thread.state == Thread.State.BLOCKED) blocked + 1 else 0
        }
        check(!thread.isAlive || blocked >= 50) { "the other operation neither finished nor waited for the lock" }
    }

    /** Waits for the end of the operation and passes on its failure. */
    fun finish() {
        thread.join(60_000)
        failure?.let { throw it }
        check(!thread.isAlive) { "the other operation did not finish" }
    }
}
```

### 3.3 Tools

Blobs (both of Amendment A7): T-1 `47c9c9ece01cb12a192ead4c6554bf30478ddd64`, T-2 `12173e4a0a901887a9293cdc9e931018a5e54740`. T-1 writes F-1 and the edits, checks texts, applies an injection, compares failing sets with the reason of each failure, judges every other class that ran, and names the next injection. T-2 runs one injection: clean check, write-ahead entry
with the expected set, one edit, one Gradle run, restore by copy, proof (sha256 of all seven files and the exact porcelain lines), `- restored:` line, search for a refusal, comparison, `- verdict:` line. It refuses to start while an entry is open or when the run has an entry already.

#### T-1 `sdlc/artifacts/build/sprints/sprint-025/U-084/evidence/tools/u084.py`

```python
"""U-084 tool. From the repository root, always: python -I -X utf8 u084.py <command> ...
  files <plan.md>              write F-1 (LF); refuses if it exists
  apply <plan.md> 1|2          apply the edits of a part; all or none; part 2 only after part 1
  text <plan.md> start|red|part1|fixed   blobs, and every old text (before) or new text (after) exactly once
                               (red: the start plus the new test file); the four fixture files F-1 uses are unedited
  inject <id>                  apply one injection and compare the blob; refuses unless the file is the fixed one
  expect <id>                  print the expected failing sets
  classes <id>                 print the --tests arguments of an injection run
  check <run> <results>        failing set and reasons of RED, PART1, GREEN, SUITE or an injection; every other class
                               that ran must have no failure; SUITE: also the totals of the whole suite
  next                         counts of the mutation log, and the next injection without the verdict "detected"
Exit 0 only when everything matches. Files keep their line endings (CRLF or LF). A failure is judged by the
test's name and the message, never by the exception's class. SURVIVED: the run is sound, but a test that
should have failed passed; DOES NOT MATCH: anything else, so the run shows nothing."""
import hashlib, os, re, sys
import xml.etree.ElementTree as ET

S = 'app/src/main/java/com/zegoggles/smssync/'
NEW = ('app/src/test/java/com/zegoggles/smssync/service/SmsRecordOverlapTest.kt', '9e40da701107f74b67330b289f2b4c557b7a35dc')
TS = 'app/src/test/java/com/zegoggles/smssync/service/'
FIXTURES = {TS + 'LateVisibleSmsFixtures.kt': 'e00ce4bb75d20e9b36d0c8c0b8abc03e668b91b0', TS + 'SmsBinaryColumnFixtures.kt': 'a9c0c6285883d30a8ae4c8f24753bf7dea496225',
            TS + 'WorkerLogs.kt': 'cfe7f9334f148ae34557ab8b8ca6b14c562fc836', TS + 'SmsProviderFaults.kt': '81bc44588cce30dc3fe4b0ac58f65f65324d132c'}
MUTATIONS = 'sdlc/artifacts/build/sprints/sprint-025/U-084/evidence/mutation-log.md'
REC = 'sdlc/artifacts/build/sprints/sprint-024/U-070/evidence/mutations/'
P = 'com.zegoggles.smssync.'
FE, PR, QB = S + 'service/BackupItemsFetcher.java', S + 'preferences/DataTypePreferences.java', S + 'service/BackupQueryBuilder.java'
RW, BW = S + 'service/RestoreWorker.kt', S + 'service/BackupWorker.kt'
FILES = {  # name in the edits -> (path, part, blob at the start, blob after its part)
    'Prefs': (PR, 1, '59575cd3494a4d7ad258f5808a8bdb47a1132068', '4c62b6bca1bfde464480518b0ce38ad82790df3c'),
    'Builder': (QB, 1, '43a23c4b0f2360451f73958bfd3fea4f015976a7', '682c78fa651ff79f48e03acdfc6366d11a08dc58'),
    'Fetcher': (FE, 1, '10f5afbab75dddf79ad682bba122b7d337624ba4', 'a48a5138f3e26e44398e86c53e6480af7fbf8372'),
    'RW': (RW, 1, 'e85596146031b02dabf471fa76d075821ace3616', 'f5b9c5e5c2a7f12dc30c51dba15560a86c653d09'),
    'BW': (BW, 2, 'ced4ea5341d4608f2ab945f770ec76e10c553c28', '30479589add1695a439adfcf3de5407beefe9b6f'),
    'K9': (S + 'mail/transport/K9MailTransport.java', 2, '54400276f0bc49ba7b44833f3c194dcfcb3a9447', '1c13c3513bc76f15a6b4cbc653004565a5eb219b'),
    'Conv': (S + 'mail/MessageConverter.java', 2, 'b5c6a75bf213483036e82e71c2a112f551d0bbb9', '0458602b33f1ff87195db24a2852bd9a969fb110'),
}
EDITS = [f'E-{i}' for i in range(1, 33)]
STATE = {'start': 0, 'red': 0, 'part1': 1, 'fixed': 2}
UNDER = '        synchronized (SMS_RECORD_LOCK) {\n            return '
OPEN = '        {\n            return '
READ2 = '            final Set<String> record = run.entries();\n'
LIMIT = 'queryBuilder.getQueryForSMS(group, watermark, recordedAbove ? -1 : remaining)'
SAID = '        if (stored == confirmedMaxDate) {\n'
TELL = '        for (SmsSelection selection : SMS_SELECTIONS) {\n            selection.entries.addAll(record);\n        }\n'
PRUNE = '        SmsBackupWindow.prune(record, watermark);\n'
BESIDE = '        if (forward != null && raised > watermark) {\n'
CLOSE = '            window.close();\n            if (forward != null) forward.close();\n'
COPY = 'synchronized (SMS_RECORD_LOCK) {\n                return new HashSet<String>(entries);\n'
SEEDS = '            record.addAll(entries);\n            %s(record, storedSmsWatermark());\n'
# id -> (file, old, new), in the order of the runs; M-L are U-070's, re-anchored where the plan says so
INJ = {
    'M-G1': (PR, UNDER + 'date > storedSmsWatermark()', OPEN + 'date > storedSmsWatermark()'),
    'M-G2': (FE, LIMIT, 'queryBuilder.buildQueryForDataType(DataType.SMS, group, recordedAbove ? -1 : remaining)'),
    'M-G3': (FE, READ2, '            final Set<String> record = preferences.getSmsBackupRecord();\n'),
    'M-G4': (FE, READ2, '            final Set<String> record = before;\n'),
    'M-G5': (BW, SAID, '        if (true) {\n'),
    'M-G6': (BW, SAID, '        if (type != DataType.SMS) {\n'),
    'M-G7': (FE, LIMIT, 'queryBuilder.getQueryForSMS(group, watermark, max > 0 ? remaining + SmsBackupWindow.countAbove(before, watermark) : max)'),
    'M-G8': (FE, '                if (max > 0 && accepted.size() >= remaining) break;\n', ''),
    'M-G9': (PR, '        synchronized (SMS_RECORD_LOCK) {\n            final SmsSelection selection =\n', '        {\n            final SmsSelection selection =\n'),
    'M-G10': (PR, SEEDS % 'tellSelectionsAndPrune', SEEDS % 'SmsBackupWindow.prune'),
    'M-G11': (FE, 'SmsBackupWindow.countAbove(run.entries(), watermark) > 0', 'SmsBackupWindow.countAbove(before, watermark) > 0'),
    'M-G12': (PR, TELL + PRUNE, PRUNE + TELL),
    'M-G13': (PR, '                SMS_SELECTIONS.remove(this);\n', ''),
    'M-G14': (PR, '                SMS_SELECTIONS.remove(this);\n', '                SMS_SELECTIONS.clear();\n'),
    'M-G15': (FE, BESIDE, '        if (false) {\n'),
    'M-G16': (FE, 'max > 0 && first > 0 ? first + SmsBackupWindow.countAbove(stored, watermark) : first;', 'Integer.MAX_VALUE;'),
    'M-G17': (FE, 'if (!isRecorded(stored, entry)) lateStored++;', 'if (!isRecorded(before, entry)) lateStored++;'),
    'M-G18': (FE, '        return chosen;\n', '        Collections.sort(chosen);\n        return chosen;\n'),
    'M-G19': (FE, CLOSE, '            if (forward != null) {\n                window.close();\n                forward.close();\n            }\n'),
    'M-G20': (PR, COPY, COPY.replace('synchronized (SMS_RECORD_LOCK) ', '')),
    'M-L8a': (FE, '        if (dataType == DataType.SMS) {\n', '        if (dataType == DataType.SMS || dataType == DataType.MMS) {\n'),
    'M-L17': (FE, '                if (entriesAbove > 0 && isRecorded(record, SmsBackupWindow.entryOf(forward))) continue;\n', '                if (false) continue;\n'),
    'M-L18a': (FE, '        if (!run.marked) {\n', '        if (false) {\n'),
    'M-L18b': (PR, '        return sharedPreferences.contains(SmsBackupWindow.MARKER_KEY);\n', '        return false;\n'),
    'M-L19i': (FE, '            remaining = max > 0 ? max - Math.min(lateBefore, max) : max;\n', '            remaining = max;\n'),
    'M-L19ii': (FE, '                if (!isRecorded(before, entry)) lateBefore++;\n', '                lateBefore++;\n'),
    'M-L21': (FE, '                    if (run.watermark > 0) {\n', '                    if (run.watermark != 0) {\n'),
    'M-L25': (PR, '            tellSelectionsAndPrune(record, stored);\n', '            for (SmsSelection s : SMS_SELECTIONS) s.entries.addAll(record);\n'),
}
INJ_BLOBS = {
    'M-G1': 'bc504c0fe91c', 'M-G2': '374227704b0b', 'M-G3': '3643b97a79dd', 'M-G4': '876611a88cf9', 'M-G5': 'bf8854c2cfc9',
    'M-G6': '52008fb6b332', 'M-G7': '0523b050bbf1', 'M-G8': '7da737c4ce58', 'M-G9': '8f6c2d712701', 'M-G10': '99663c76530f',
    'M-G11': 'f627baacc3e1', 'M-G12': 'a018bcf5cf27', 'M-G13': 'c63a294eb895', 'M-G14': '6459f013cdd0', 'M-G15': '82c480406f50',
    'M-G16': 'd8b8091ac929', 'M-G17': '4a64c9a1e1cb', 'M-G18': '02ef22f14f83', 'M-G19': '95080bae8c9d', 'M-G20': 'acfcbe644372',
    'M-L8a': '9affcd4dee4d', 'M-L17': '774cf2490bd5', 'M-L18a': 'bff9b0d3e0fc', 'M-L18b': '20f120867c75', 'M-L19i': '846c969ad1f3',
    'M-L19ii': '56f8db513d47', 'M-L21': 'e42eb8dffb62', 'M-L25': '8af040728329',
}
RECORDED = {'M-G4': 'M-L26', **{i: i for i in INJ if i.startswith('M-L')}}  # id -> U-070's recorded run
FIVE = [P + 'service.' + c for c in ('LateVisibleSmsRegressionTest', 'LateVisibleSmsBackupTest', 'LateVisibleSmsSkipResetRestoreTest',
                                     'BackupQueryBuilderWindowTest')] + [P + 'preferences.SmsBackupWindowTest']
OWN = P + 'service.SmsRecordOverlapTest'
RAISE, RESET = 'restoreRaise_overlappingBackup', 'resetBetweenTheQueries'
RESET2, RESET0 = 'resetDuringTheForwardQuery', 'resetBetweenWatermarkAndRecord'
FWD, WIN = 'restorePrunes_duringForwardQuery_lateSmsUploaded', 'restorePrunes_duringWindowQuery_lateSmsUploaded'
READING, SEED = 'restorePrunes_betweenWatermarkAndRecord_lateSmsUploaded', 'upgradeSeeding_restorePrunesDuringTheSeedQuery_nothingUploaded'
SHARED, LOG = 'limitOne_twoRowsShareARecordedKey_laterSmsUploaded', 'logLine_lateSms'
FILL, STANDS = 'restoredRowsAboveTheWatermark_duringWindowQuery_newSmsUploaded', 'recordedRowAboveARaise_olderSmsIsNotPassedOver'
SEEDING, STOPS = 'raiseDuringTheSeedQuery_olderSmsIsNotPassedOver', 'uploadStops_smsAboveTheRaiseWentFirst'
CLOSED, LOOK = 'forwardQueryThrows_windowCursorClosed', 'lookDuringAWrite_waitsForItsEntry'
GUARDS = (FILL, STANDS, SEEDING, STOPS, CLOSED)  # green at the start
PRUNED, OTHERS = 'restoredRowPrunedAtOnce_newSmsUploaded', 'otherBackupsUploadAndPrune_newSmsUploaded'
FIRST, EVERY = 'raiseDuringWindowQuery_smsAboveItFirst_thenTheOldest', 'everyWayIntoTheRecord_isHeard'
TWO, ENDS = 'twoBackupsChooseAtOnce_bothHear', 'selectionEndsWithTheFetch_alsoWhenItFails'
SUITE = (1017, 2)   # tests and skipped tests of the whole suite: 995 + 22
# what the message of a failure must contain, so that a test does not fail for another reason: the label of its assertion
WHY = {RAISE: 'watermark after both', **dict.fromkeys((RESET, RESET2, RESET0), 'uploads of the backup with the Reset'),
       **dict.fromkeys((FWD, WIN, READING), 'uploads of this backup and the next'), SEED: 'uploads after the upgrade',
       SHARED: 'uploads of four backups', LOG: 'lines about the watermark', PRUNED: 'uploads of the new SMS',
       OTHERS: 'uploads after the other backups', FIRST: 'uploads of three backups', EVERY: 'recorded meanwhile',
       TWO: 'uploads of restored SMS', ENDS: 'selections after', LOOK: 'entries seen by a look', FILL: 'uploads of the new SMS',
       STANDS: 'uploads of four backups', SEEDING: 'uploads of four backups', STOPS: 'uploads before the stop', CLOSED: 'window cursor closed'}
WHY_AT_START = {ENDS: 'SMS_SELECTIONS', LOOK: 'beginSmsSelection'}   # neither exists before part 1
SETS = {'RED': set(WHY) - set(GUARDS), 'PART1': {LOG}, 'GREEN': set(), 'SUITE': set(), 'M-G1': {RAISE},
        'M-G2': {RESET, RESET0, FIRST, STANDS, SEEDING},
        'M-G3': {RESET, RESET2, RESET0, FWD, WIN, READING, SEED, PRUNED, OTHERS, EVERY, TWO},
        'M-G4': {FWD, WIN, READING, EVERY, TWO, FILL, STANDS}, 'M-G5': {LOG}, 'M-G6': {LOG},
        'M-G7': {SHARED, FILL, PRUNED, OTHERS, FIRST}, 'M-G8': {SHARED}, 'M-G9': {READING, RESET0},
        'M-G10': {SEED, EVERY}, 'M-G11': {FILL, PRUNED, OTHERS, FIRST}, 'M-G12': {SEED, EVERY, TWO},
        'M-G13': {ENDS}, 'M-G14': {OTHERS, TWO}, 'M-G15': {FIRST, STOPS}, 'M-G16': {STANDS},
        'M-G17': {SEEDING}, 'M-G18': {FIRST, STOPS}, 'M-G19': {CLOSED}, 'M-G20': {LOOK}}


def load(path):
    """-> (text with LF, True if the file has CRLF); a missing file ends the tool."""
    if not os.path.isfile(path):
        sys.exit(f'BAD no such file: {path}; nothing written')
    raw = open(path, 'rb').read()
    crlf = b'\r\n' in raw
    if crlf and raw.count(b'\n') != raw.count(b'\r\n'):
        sys.exit(f'BAD mixed line endings: {path}; nothing written')
    return raw.decode('utf-8').replace('\r\n', '\n'), crlf


def blob(text):
    b = text.encode('utf-8')
    return hashlib.sha1(b'blob %d\0' % len(b) + b).hexdigest()


def write(results):
    """Writes (path, text, crlf, expected blob or '') only if every blob is the expected one."""
    ok = all(blob(t).startswith(want) for _, t, _, want in results)
    for path, t, crlf, want in results:
        if ok:
            with open(path, 'wb') as f:
                f.write((t.replace('\n', '\r\n') if crlf else t).encode('utf-8'))
        state = 'BAD' if not blob(t).startswith(want) else 'ok '
        print(f"{state} {blob(t)} {'' if ok else 'NOT WRITTEN '}{path}")
    return ok


def swap(path, pairs):
    t, crlf = load(path)
    for name, old, new in pairs:
        if t.count(old) != 1:
            sys.exit(f'BAD {name}: old text found {t.count(old)} times in {path}; nothing written')
        t = t.replace(old, new)
    return t, crlf


def edits(plan):
    found = re.findall(r'^#### (E-\d+) (\w+) part (\d)[^\n]*\n+old:\n```\w+\n(.*?)^```\nnew:\n```\w+\n(.*?)^```$', load(plan)[0], re.S | re.M)
    if [e[0] for e in found] != EDITS or any(e[1] not in FILES or FILES[e[1]][1] != int(e[2]) for e in found):
        sys.exit('BAD the plan does not hold exactly E-1 to E-32; nothing written')
    return found


def files(plan):
    found = re.findall(r'^#### F-1 `([^`]+)`\n+```kotlin\n(.*?)^```$', load(plan)[0], re.S | re.M)
    if [p for p, _ in found] != [NEW[0]] or os.path.exists(NEW[0]) or not os.path.isdir(os.path.dirname(NEW[0])):
        sys.exit('BAD the plan does not hold exactly F-1, or the file exists already, or this is not the repository root; nothing written')
    return write([(NEW[0], found[0][1], False, NEW[1])])


def apply(plan, part):
    found, done = edits(plan), []
    for name, (path, p, start, end) in FILES.items():
        got = blob(load(path)[0])
        if p == int(part) and not got.startswith(start) or p < int(part) and not got.startswith(end):
            sys.exit(f'BAD {path} is not in the state before part {part}; nothing written')
    for name, (path, p, start, end) in FILES.items():
        if p == int(part):
            done.append((path, *swap(path, [(i, old, new) for i, f, _, old, new in found if f == name]), end))
    return write(done)


def text(plan, mode):
    bad = 0

    def say(fine, line):
        nonlocal bad
        bad += not fine
        print(('ok  ' if fine else 'BAD ') + line)
    for name, (path, part, start, end) in FILES.items():
        want, got = end if STATE[mode] >= part else start, blob(load(path)[0])
        say(got.startswith(want), f"blob={got} expected={want} {path}")
    for i, name, part, old, new in edits(plan):
        after = STATE[mode] >= int(part)
        n = load(FILES[name][0])[0].count(new if after else old)
        say(n == 1, f"{i} {'new' if after else 'old'} text found={n} {FILES[name][0]}")
    if mode == 'fixed':
        for i, (path, old, _) in INJ.items():
            n = load(path)[0].count(old)
            say(n == 1, f'{i} old text found={n} {path}')
    if STATE[mode]:
        n = load(PR)[0].count('SmsBackupWindow.prune(')
        say(n == 1, f'one place prunes the record, found={n} {PR}')
    for path, want in FIXTURES.items():
        got = blob(load(path)[0])
        say(got == want, f'blob={got} expected={want} {path}')
    got = blob(load(NEW[0])[0]) if os.path.isfile(NEW[0]) else 'absent'
    say(got == ('absent' if mode == 'start' else NEW[1]), f'{got} {NEW[0]}')
    print(f'RESULT mode={mode} mismatches={bad}')
    return bad == 0


def inject(name):
    path, old, new = INJ[name]
    end = next(f[3] for f in FILES.values() if f[0] == path)
    if blob(load(path)[0]) != end:
        sys.exit(f'BAD {path} is not the fixed file; nothing written')
    return write([(path, *swap(path, [(name, old, new)]), INJ_BLOBS[name])])


def kind(message):
    """The leading words of a failure: 'missing', 'unexpected', 'expected to be empty', 'SMS queries', ..."""
    first = re.sub(r'^[\w$]+(\.[\w$]+)+: ', '', message).split(' / ')[0]
    return re.split(r'[(:\[]', first)[0].strip()


def recording(name):
    """-> (every case, {failing case: leading words of the message U-070 recorded})"""
    rows = [l.split() for l in load(f'{REC}{RECORDED[name]}-cases.txt')[0].split('\n') if l.startswith('com.') and '#' in l]
    said = dict(l.split(' :: ', 1) for l in load(f'{REC}{RECORDED[name]}-message.txt')[0].split('\n') if ' :: ' in l)
    return {r[0] for r in rows}, {r[0]: kind(said[r[0].split('#')[1]]) for r in rows if r[1] in ('FAIL', 'ERROR')}


def expected(run):
    """-> (all test cases of the run's own classes, {case that must fail: a check of its message})"""
    every, want = set(), {}
    if run in RECORDED:
        every, words = recording(run)
        want = {k: (lambda m, w=w: kind(m) == w) for k, w in words.items()}
    if run in SETS:
        every = every | {f'{OWN}#{n}' for n in WHY}
        label = {**WHY, **(WHY_AT_START if run == 'RED' else {})}
        want.update({f'{OWN}#{n}': (lambda m, w=label[n]: w in m) for n in SETS[run]})
    return every, want


def expect(run):
    want = expected(run)[1]
    print(f'expected failing set ({len(want)}): ' + ', '.join(sorted(n.rsplit('.', 1)[-1] for n in want)))
    return True


def classes(run):
    print(' '.join(f'--tests {c}' for c in ([OWN] if run in SETS else []) + (FIVE if run in RECORDED else [])))
    return True


def failing(results, classes):
    """-> ({failed case: message}, every case, disturbances)"""
    failed, seen, odd = {}, set(), set()
    for cls in classes:
        path = os.path.join(results, f'TEST-{cls}.xml')
        if not os.path.isfile(path):
            odd.add(f'no result file: {cls}')
            continue
        for tc in ET.parse(path).getroot().iter('testcase'):
            key = f"{cls}#{tc.get('name')}"
            seen.add(key)
            if tc.find('skipped') is not None:
                odd.add(f'skipped: {key}')
            el = next((e for e in (tc.find('failure'), tc.find('error')) if e is not None), None)
            if el is not None:
                failed[key] = ' / '.join((el.get('message') or '').split('\n'))
                print(f"FAIL {key} [{el.get('type')}] {failed[key][:400]}")
    return failed, seen, odd


def check(run, results):
    every, want = expected(run)
    classes = sorted({k.split('#')[0] for k in every})
    failed, seen, odd = failing(results, classes)
    # every other class that ran: none may have a failing test
    rest = sorted({f[5:-4] for f in os.listdir(results) if re.fullmatch(r'TEST-.*\.xml', f)} - set(classes)) if os.path.isdir(results) else []
    failed2, seen2, odd2 = failing(results, rest)
    skips = sum(o.startswith('skipped: ') for o in odd2)
    print(f"{'BAD' if failed2 else 'ok '} other classes={len(rest)} tests={len(seen2)} failed={len(failed2)} skipped={skips}")
    odd |= {f'failed in another class: {k}' for k in failed2}
    if run == 'SUITE' and (len(seen) + len(seen2), skips) != SUITE:
        odd.add(f'the whole suite has {len(seen) + len(seen2)} tests, {skips} skipped, not {SUITE[0]} and {SUITE[1]}')
    passed = set(want) - set(failed)
    other = (('disturbed', odd), ('not run', every - seen), ('unknown', seen - every), ('failed, not expected', set(failed) - set(want)),
             ('failed for another reason', {k for k, m in failed.items() if k in want and not want[k](m)}))
    for label, names in other + (('expected to fail, passed', passed),):
        for n in sorted(names):
            print(f'BAD {label}: {n}')
    sound = not any(names for _, names in other)
    end = 'matches' if sound and not passed else 'SURVIVED' if sound and run in INJ else 'DOES NOT MATCH'
    print(f'RESULT run={run} cases={len(seen)} failed={len(failed)} expected={len(want)} {end}')
    return end == 'matches'


def following():
    log = load(MUTATIONS)[0]
    verdict = {}
    for part in re.split(r'^### ', log, flags=re.M)[1:]:
        found = re.search(r'^- verdict: (detected|survived|not conclusive)', part, re.M)
        verdict[part.split(' APPLYING ')[0]] = found.group(1) if found else 'none'
    count = lambda v: sum(x == v for x in verdict.values())
    print(f"applied={len(verdict)} restored={len(re.findall('^- restored: ', log, re.M))} detected={count('detected')} "
          f"survived={count('survived')} not-conclusive={count('not conclusive')} no-verdict={count('none')}")
    due = [i for i in INJ if 'detected' not in (verdict.get(i), verdict.get(i + '-r2'))]
    print(f"next={due[0] if due else 'none: go to I6'}")
    return True


if __name__ == '__main__':
    a = sys.argv[1:]
    usage = {'files': lambda: len(a) == 2, 'apply': lambda: len(a) == 3 and a[2] in ('1', '2'), 'text': lambda: len(a) == 3 and a[2] in STATE,
             'inject': lambda: len(a) == 2 and a[1] in INJ, 'expect': lambda: len(a) == 2 and a[1] in INJ,
             'classes': lambda: len(a) == 2 and a[1] in INJ, 'check': lambda: len(a) == 3 and (a[1] in SETS or a[1] in INJ),
             'next': lambda: len(a) == 1}
    if not a or a[0] not in usage or not usage[a[0]]():
        sys.exit(__doc__)
    sys.exit(0 if {'next': following}.get(a[0], globals().get(a[0]))(*a[1:]) else 1)
```

#### T-2 `sdlc/artifacts/build/sprints/sprint-025/U-084/evidence/tools/u084_inject.sh`

```bash
#!/usr/bin/env bash
# U-084: one failure injection, start to end. From the repository root, one id per call:
#   WORK=<work folder> bash sdlc/artifacts/build/sprints/sprint-025/U-084/evidence/tools/u084_inject.sh <id> [r2]
# Order: clean check, write-ahead entry, edit, one Gradle run, restore at once, proof, comparison, verdict.
# "r2" after the id: the one repeat the decision table allows, as its own entry <id>-r2.
# "restore" as the only argument puts the fixed files back (after an interrupted call) and proves it.
set -u
unset MSYS_NO_PATHCONV
id=${1:?id or restore}; run=$id${2:+-$2}; : "${WORK:?}"
U=sdlc/artifacts/build/sprints/sprint-025/U-084/evidence
LOG=$U/mutation-log.md; TOOL=$U/tools/u084.py
SAN=sdlc/artifacts/build/sprints/sprint-020/U-063/evidence/tools/sanitize.py
R=app/build/test-results/testDebugUnitTest
S=app/src/main/java/com/zegoggles/smssync
FILES="$S/mail/MessageConverter.java $S/mail/transport/K9MailTransport.java $S/preferences/DataTypePreferences.java $S/service/BackupItemsFetcher.java $S/service/BackupQueryBuilder.java $S/service/BackupWorker.kt $S/service/RestoreWorker.kt"
now() { date -u +%Y-%m-%dT%H:%M:%SZ; }
stop() { echo "STOP $run: $*"; exit 1; }
# shellcheck disable=SC2086
clean() { sha256sum -c --quiet "$WORK/pristine.sha256" && [ "$(git status --porcelain -- app/src/main)" = "$(printf ' M %s\n' $FILES)" ]; }
restore() {
  for f in $FILES; do cp "$WORK/pristine/${f##*/}" "$f" || return 1; done
  clean || return 1
  echo "- restored: $(now) sha-exit=0, porcelain as before" >> "$LOG"
}
refused() { grep -nE 'HTTP[^ ]* (403|429)|status code (403|429)|Too Many Requests|Could not (GET|HEAD)|[Rr]ate.?limit' "$1"; }
[ -f "$TOOL" ] && [ -f "$LOG" ] && [ -f "$WORK/pristine.sha256" ] || stop "not the repository root, or no log or pristine copies (step I4)"
applied=$(grep -c '^### .* APPLYING ' "$LOG"); restored=$(grep -c '^- restored: ' "$LOG")
if [ "$id" = restore ]; then
  [ "$applied" -eq $((restored + 1)) ] || stop "no open entry ($applied applied, $restored restored)"
  restore || stop "RESTORE FAILED: recovery note of the log"
  echo "restored"; exit 0
fi
case ${2:-} in ''|r2) ;; *) stop "the second argument can only be r2" ;; esac
expected=$(python -I -X utf8 "$TOOL" expect "$id" 2>/dev/null) && tests=$(python -I -X utf8 "$TOOL" classes "$id" | tr -d '\r') || stop "unknown id; nothing done"
[ "$applied" -eq "$restored" ] || stop "an entry is open ($applied applied, $restored restored)"
! grep -q "^### $run APPLYING " "$LOG" || stop "$run has an entry already; nothing done"
clean || stop "not clean before the injection; nothing done"
{ echo; echo "### $run APPLYING $(now)"; echo "- $expected"; } | tr -d '\r' >> "$LOG" || stop "the log cannot be written; nothing done"
if python -I -X utf8 "$TOOL" inject "$id" > "$WORK/logs/$run-edit.log" 2>&1; then
  rm -rf app/build/test-results/testDebugUnitTest
  # shellcheck disable=SC2086
  ./gradlew --console=plain :app:testDebugUnitTest $tests > "$WORK/logs/$run.log" 2>&1; g=$?
  echo "exit=$g" >> "$WORK/logs/$run.log"
else
  g=none
fi
restore || stop "RESTORE FAILED: recovery note of the log; nothing else runs"
cat "$WORK/logs/$run-edit.log"
echo "- edit: $(tail -n 1 "$WORK/logs/$run-edit.log" | tr -d '\r'); Gradle exit=$g" >> "$LOG"
v="not conclusive"; reason="the failing set or a reason does not match"
if [ "$g" = none ]; then
  reason="the edit was refused or gave another blob"
elif refused "$WORK/logs/$run.log"; then
  reason="refusal=YES, a repository refused: row D12, the session ends"
else
  python -I -X utf8 "$TOOL" check "$id" "$R" > "$WORK/logs/$run-cases.log" 2>&1
  last=$(tail -n 1 "$WORK/logs/$run-cases.log" | tr -d '\r')
  echo "- $last" >> "$LOG"; echo "$last"
  mkdir -p "$U/mutations"
  if ! python -I -X utf8 "$SAN" "$WORK/logs/$run-cases.log" "$U/mutations/$run.txt"; then reason="sanitize refused: row D14"
  else
    case "$g $last" in
      "1 RESULT "*" matches") v=detected ;;
      "1 RESULT "*" SURVIVED"|"0 RESULT "*" SURVIVED") v=survived; reason="the run is sound and a test that should have failed passed: row D10a" ;;
    esac
  fi
fi
echo "- verdict: $v" >> "$LOG"; echo "verdict: $v"
[ "$v" = detected ] || stop "$reason"
```

## 4. Steps

### 4.0 Conventions: this block opens every shell call

```bash
unset MSYS_NO_PATHCONV          # from the repository root, in every call; shell state does not persist
W=sdlc/artifacts/build/sprints/sprint-025/U-084; E=$W/evidence; TL=$E/tools; ML=$E/mutation-log.md
T=sdlc/artifacts/build/sprints/sprint-020/U-063/evidence/tools          # read-only: sanitize.py, junit_totals.py, jacoco_pkgs.py
U69T=sdlc/artifacts/build/sprints/sprint-024/U-069/evidence/tools       # read-only: jacoco_classes.py
R=app/build/test-results/testDebugUnitTest; JX=app/build/reports/jacoco/jacocoTestReport/jacocoTestReport.xml
MS=app/src/main/java/com/zegoggles/smssync
SEVEN="$MS/mail/MessageConverter.java $MS/mail/transport/K9MailTransport.java $MS/preferences/DataTypePreferences.java $MS/service/BackupItemsFetcher.java $MS/service/BackupQueryBuilder.java $MS/service/BackupWorker.kt $MS/service/RestoreWorker.kt"
P=com.zegoggles.smssync.service; NEW="--tests $P.SmsRecordOverlapTest"
REG="--tests $P.LateVisibleSms*Test --tests $P.SmsProviderFaultsTest --tests $P.UpgradeSeedLockTest --tests $P.SmsBinaryColumnTest --tests $P.SmsBackupRecordSizeTest --tests $P.BackupItemsFetcherTest --tests $P.BackupQueryBuilder*Test --tests $P.BulkFetcherTest --tests $P.BackupCursorsTest --tests $P.BackupWorker*Test --tests $P.RestoreWorker*Test --tests $P.AutoBackupOffRunTest --tests com.zegoggles.smssync.preferences.SmsBackupWindowTest --tests com.zegoggles.smssync.mail.*Test"   # used at I2 only
WORK="<the work folder the orchestrator's brief names>"   # one folder for all sessions: raw logs, pristine copies, start.txt; never chosen by the developer, never named in a repository file
L=$WORK/logs; START=$(cat "$WORK/start.txt" 2>/dev/null)   # written at I0 step 2
u84() { python -I -X utf8 $TL/u084.py "$@"; }
ref() { if grep -nE 'HTTP[^ ]* (403|429)|status code (403|429)|Too Many Requests|Could not (GET|HEAD)|[Rr]ate.?limit' "$1"; then echo "refusal=YES: row D12, the session ends"; return 1; else echo "refusal=none"; fi; }
gate() { rm -rf app/build/test-results/testDebugUnitTest app/build/reports/jacoco/jacocoTestReport/jacocoTestReport.xml; ./gradlew --console=plain :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification :app:assembleRelease :app:jacocoTestReport > "$L/$1.log" 2>&1; echo "exit=$?" >> "$L/$1.log"; tail -n 1 "$L/$1.log"; ref "$L/$1.log"; }
tests() { local n=$1; shift; rm -rf app/build/test-results/testDebugUnitTest; ./gradlew --console=plain :app:testDebugUnitTest "$@" > "$L/$n.log" 2>&1; echo "exit=$?" >> "$L/$n.log"; tail -n 1 "$L/$n.log"; ref "$L/$n.log"; }
san() { [ -s "$1" ] || { echo "san: no input $1"; return 1; }; rm -f "$2"; python -I -X utf8 $T/sanitize.py "$@"; echo "san-exit=$?"; }
judge() { local w=exit=1 g; case $1 in GREEN|SUITE) w=exit=0;; esac; g=$(tail -n 1 "$L/$2.log"); u84 check "$1" $R > "$L/$2-cases.log"; echo "cases-exit=$?" >> "$L/$2-cases.log"
  if [ "$g" = "$w" ] && grep -q '^cases-exit=0$' "$L/$2-cases.log" && ref "$L/$2.log" > /dev/null; then echo "judged: OK (Gradle $g)"; else echo "judged: NOT OK (Gradle $g, wanted $w)"; fi >> "$L/$2-cases.log"; san "$L/$2-cases.log" "$E/$2.txt"; grep -E '^(BAD|ok  other|RESULT|judged)' "$L/$2-cases.log"; }
classes() { for k in service preferences; do python -I -X utf8 $U69T/jacoco_classes.py $JX com/zegoggles/smssync/$k; done > "$L/$1-classes.log"; grep -E 'service\.(BackupItemsFetcher|BackupQueryBuilder|BackupWorker|RestoreWorker)[ $]|preferences\.(DataTypePreferences|CredentialMigrationGate)[ $]|^PACKAGE' "$L/$1-classes.log" | grep -v ' covered=0 missed=0$' > $E/$1-classes.txt; cat $E/$1-classes.txt; }
GF='^(BUILD |FAILURE|> Task :app:(assemble|test|jacoco|lintVital|compile)|exit=)|tests completed|FAILED$|^e: |error:'
```

- **Only `judged: OK` is a good end of `judge`.** The tool looks at every class that ran: a failure outside this story's classes gives a line `BAD failed in another class`, the end `DOES NOT MATCH` and `judged: NOT OK`; so does another exit code of Gradle than the run must have. "matches" alone speaks of the tests, not of Gradle's exit code.
- `tests <name>` without classes runs the whole unit-test suite. `$NEW` and `$REG` are written without quotes; the `*` in them is for Gradle, and no file has such a name, so the shell leaves it. `gate` runs at I0 and I6 only; its log goes through `san` with `--grep "$GF"`. `gate` and `tests` delete the old results first, so a result file is always from that run. The removed paths are written out: a harness may refuse a removal whose target is a variable.
- **No Gradle command with `--refresh-dependencies` or `--write-verification-metadata`, ever** (rulings 136 and 138). After every run `ref` searches the log for a repository's refusal, and the injection script does the same; anything but `refusal=none` ends the session at once (D12).
  A bare `403` is no refusal: a stack trace holds lines such as `SandboxTestRunner.java:403`, and `ref` does not match them.
- **The work folder is the one the orchestrator's brief names** (ruling 133), the same for all sessions. A brief without one: ask, start nothing (D16).
- **The framework's hooks change files while the session runs:** the front matter of the story file, this story's row in the sprint plan, `sdlc/.skill-context.json`. They are not the developer's, are never edited back or staged, and are no unclean tree. Every `git status` of this plan names `app`, `app/src/main`, `k9mail-vendored`, `gradle` or the build files, so none trips on them (D15).
- **No step compares APK hashes:** the debug APK is not byte-reproducible since U-076, and this plan never reads one. **There is no device step** (AC-13: "not run: not reachable"; 6.1).
- One Gradle run at a time, in the foreground, tool timeout 600000 ms. If the harness moves it to the background, wait for the notice and start nothing else. A log whose last line is not `exit=<n>` is a cut-off run (D9).
- Git's warning "LF will be replaced by CRLF" is expected and harmless.

### I0 — Start state and baseline (1 Gradle run)

1. `mkdir -p "$L" "$WORK/pristine" $E/mutations $TL`, then write the two tools from this plan:
```bash
python -I -X utf8 -c "
import re, sys
t = open(sys.argv[1], encoding='utf-8', newline='').read().replace('\r\n', '\n')
for p, b in re.findall(r'^#### T-\d \x60([^\x60]+)\x60\n+\x60{3}\w+\n(.*?)^\x60{3}$', t, re.S | re.M):
    open(p, 'wb').write(b.encode()); print(p)
" $W/plan.md
git hash-object --no-filters $TL/u084.py $TL/u084_inject.sh; bash -n $TL/u084_inject.sh; echo "syntax-exit=$?"
```
   Expected: two paths, the two blobs of 3.3, `syntax-exit=0` (D4).
2. Run, then `san "$L/I0-start.log" $E/I0-start.txt; cat $E/I0-start.txt`:
```bash
git rev-parse HEAD > "$WORK/start.txt"
{ date -u +%Y-%m-%dT%H:%M:%SZ; git rev-parse HEAD; git merge-base --is-ancestor 1c35323b HEAD; echo "plan-head-ancestor-exit=$?"
for s in 071 072 074 076 077 078 079 081 082 083; do for g in $(git ls-files "sdlc/artifacts/build/sprints/sprint-025/U-$s-*.md"); do echo "U-$s $(git show "HEAD:$g" | grep -m1 '^status')"; done; done
git status --porcelain --untracked-files=all -- app k9mail-vendored build.gradle settings.gradle gradle; echo "porcelain-end"
u84 text $W/plan.md start; echo "text-exit=$?"
n() { git show HEAD:$MS/service/$1 | grep -c -x -F -- "$2"; }        # AC-9: whole lines with their indentation, 1 each
n BackupWorker.kt '        val confirmedMaxDate: Long = transport.appendMessages(folder, result)'
n BackupWorker.kt '                    if (cursor.type == DataType.SMS) {'
n BackupWorker.kt '                if (type == DataType.SMS) {'
n RestoreWorker.kt '            preferences.dataTypePreferences.recordRestoredSms(values)'
n RestoreWorker.kt '            val uri = ctx.contentResolver.insert(Consts.SMS_PROVIDER, values)'
git grep -h "@Test" HEAD -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"
./gradlew --status; } > "$L/I0-start.log" 2>&1
```
   Expected: `plan-head-ancestor-exit=0`; ten times `status: done`, read from the commit and not from the working tree; nothing before `porcelain-end`; `RESULT mode=start mismatches=0`, `text-exit=0` (it prints **every** mismatch; seven start blobs, 32 old texts once each, four fixture files, the new test file absent);
   five times `1`; the count, recorded as `C0` (**995** at `1c35323b`; another number means a commit under `app` this plan does not know: D1); no daemon `BUSY` (`IDLE` is normal). `START` is the printed commit. Rows D1 to D3. `--status` is not counted as a run.
3. `gate I0-gate`, then
```bash
san "$L/I0-gate.log" $E/I0-gate.txt --grep "$GF"
python -I -X utf8 $T/junit_totals.py $R > $E/I0-junit-totals.txt; python -I -X utf8 $T/jacoco_pkgs.py $JX > $E/I0-jacoco-packages.txt
classes I0; cat $E/I0-junit-totals.txt
```
   Expected `exit=0`, `refusal=none`, `failures=0 errors=0`; record `T0` and `S0` (995 and 2 in U-082's last gates) and the missed lines of the five classes (0 for `BackupItemsFetcher`, 2 `BackupQueryBuilder`, 16 `BackupWorker`, 42 `RestoreWorker`, 13 `DataTypePreferences` in the report of 2026-12-24). Row D5.
4. **Begin `$W/implementation-log.md` now, not at the end:** `START`, `C0`, `T0`, `S0`, the missed lines, and a section "Hand-over" (11.1), which is brought up to date after every finished step.

### I1 — Failing first (1 run)

`u84 files $W/plan.md` → one `ok` line; `u84 text $W/plan.md red | tail -n 1` → `RESULT mode=red mismatches=0` (D4). `git status --porcelain --untracked-files=all -- app` lists exactly the new file as `??`. `tests I1-red $NEW`, expected `exit=1`; `judge RED I1-red`.
Expected `RESULT run=RED cases=22 failed=17 expected=17 matches`, `judged: OK (Gradle exit=1)`: 17 red, the five guards pass. The tool also checks that each red test fails at the assertion named in 5.1. Row D6. No production file has been edited.

### I2 — Part 1: overlaps and the limit, with the regression set (1 run)

`u84 apply $W/plan.md 1` → four `ok` lines; `u84 text $W/plan.md part1 | tail -n 1` → `mismatches=0` (D4). `tests I2-part1 $NEW $REG`, expected `exit=1`; `judge PART1 I2-part1` →
`ok  other classes=54 tests=578 failed=0 skipped=0`, `RESULT run=PART1 cases=22 failed=1 expected=1 matches`, `judged: OK (Gradle exit=1)`: only `logLine_lateSms` still fails. The tool does not judge the two numbers of the other classes, so read them: **fewer than 578 tests is row D7,** because then the regression set did not run in full. Row D7. The regression set runs here because part 1 holds every change of behaviour; an existing test that turns red shows before part 2.

### I3 — Part 2: log and comments; then the whole suite on the complete change (1 run)

`u84 apply $W/plan.md 2` → three `ok` lines. Then, and `san "$L/I3-checks.log" $E/I3-checks.txt; tail -n 20 $E/I3-checks.txt`:
```bash
{ u84 text $W/plan.md fixed; echo "text-exit=$?"
git diff --numstat HEAD -- app/src/main; git status --porcelain --untracked-files=all -- app
git diff -U0 HEAD -- $MS/mail | grep -E '^[+-]' | grep -vE '^(\+\+\+|---) ' | grep -vE '^[+-] *//'; echo "mail-non-comment-end"; } > "$L/I3-checks.log" 2>&1
```
Expected `mismatches=0`; the numstat of section 3; seven ` M` and one `??`; nothing before `mail-non-comment-end`.

**The whole unit-test suite, before any pristine copy is taken and any injection is spent** (the lesson of U-082, Record 69): `tests I3-suite`, expected `exit=0`; `judge SUITE I3-suite`. Expected `ok  other classes=103 tests=995 failed=0 skipped=2`, `RESULT run=SUITE cases=22 failed=0 expected=0 matches`, `judged: OK (Gradle exit=0)`; then
`python -I -X utf8 $T/junit_totals.py $R >> $E/I3-suite.txt; tail -n 1 $E/I3-suite.txt` → `files=104 tests=1017 failures=0 errors=0 skipped=2`. Row D7: **an existing test that fails here is a stop for the orchestrator.** By reading there is none (5.2); this run is the proof.

### I4 — Pristine copies and the log's header (0 runs); end of session 1

```bash
cp $SEVEN "$WORK/pristine/" && sha256sum $SEVEN > "$WORK/pristine.sha256"; echo "copy-exit=$?"
git hash-object -w $SEVEN; git ls-files --eol $SEVEN
```
Write `$ML` with: the protocol in one sentence (3.3, T-2), the seven blobs, the line endings, and the recovery note: "An entry with `APPLYING` and without `- restored:` means nothing else runs until
`WORK=… bash $TL/u084_inject.sh restore` prints `restored`. If the copies are lost: `git cat-file --filters --path=<file> <blob> > <file>` (for a file shown as `w/lf`: `git cat-file blob <blob> > <file>`), then `sha256sum -c`. Never
`git checkout` or `git restore`: they would remove the fix." Neither `### ` nor a line starting `- restored: ` may occur in the header. Then add `START` and the seven sha256 lines as they are, because the resume check reads them from there:
```bash
{ echo; echo "START=$START"; cat "$WORK/pristine.sha256"; } >> $ML; grep -cE '^START=[0-9a-f]{40}$|^[0-9a-f]{64} [ *]app/src/main/' $ML      # 8
u84 next                                                                                       # applied=0 restored=0 …, next=M-G1
```

**Hand-over point.** Session 1 ends here, always, with the fix in the working tree, the whole suite green, no injection applied, and the section "Hand-over" written (11.1).

### I5 — Injections (28 runs)

**Resume check**, at the start of session 2 and of every later one (4.0 first):
```bash
resume() {
  [ -d "${WORK:?}" ] || echo "work folder lost: made again"
  mkdir -p "$WORK/logs" "$WORK/pristine" || return 1
  [ -w "$ML" ] || { echo "STOP: the log is missing or not writable"; return 1; }
  grep -E '^[0-9a-f]{64} [ *]app/src/main/' "$ML" > "$WORK/pristine.sha256"
  [ "$(wc -l < "$WORK/pristine.sha256")" -eq 7 ] || { echo "STOP: the log does not hold the seven sha256 lines"; return 1; }
  sed -n 's/^START=//p' "$ML" > "$WORK/start.txt"; START=$(cat "$WORK/start.txt")
  [ "${#START}" -eq 40 ] || { echo "STOP: the log does not hold START"; return 1; }
  sha256sum -c --quiet "$WORK/pristine.sha256" || { echo "STOP: the tree is not the fixed one"; return 1; }
  cp $SEVEN "$WORK/pristine/" || return 1
  echo "resume-ok applied=$(grep -c '^### .* APPLYING ' "$ML") restored=$(grep -c '^- restored: ' "$ML")"
}
resume; u84 text $W/plan.md fixed | tail -n 1; u84 next
git log --oneline $START..HEAD -- app k9mail-vendored build.gradle settings.gradle gradle; echo "commits-end"
```
Expected: `resume-ok` with two equal numbers (0 and 0 before the first injection), `mismatches=0`, the next id, nothing before `commits-end`; `$START` is the one of the implementation log. The copies are taken from the tree only after the tree has passed the recorded sha256 values. Otherwise:
- **The work folder is lost:** `resume` makes it again, under the same name, from the log and the proven tree, and the work goes on. The raw logs are gone; the evidence is the sanitised files in `$E`, and no run is repeated for them. The implementation log says so.
- **`STOP: the tree is not the fixed one`:** an injection is still in place. If the pristine copies exist: `WORK=$WORK bash $TL/u084_inject.sh restore`. If they are lost: the recovery note's `git cat-file` commands with the blobs in the log. Then `resume` again.
- **`resume-ok` with unequal numbers:** the files are right but an entry is open: `WORK=$WORK bash $TL/u084_inject.sh restore` closes it. That entry has no verdict, so `u84 next` names the id again: its new run is `… <id> r2`, after the report of D9.
- Any other `STOP`, or a commit listed: stop and report (D9, D13).

Then, one call per id: `WORK=$WORK bash $TL/u084_inject.sh M-G1` and so on, in table order; **`u84 next` always names the next one.** Expected: an `ok` line with the blob, `RESULT run=<id> … matches`, `written <n> lines`, `verdict: detected`, exit 0. The script writes the entry before the edit, runs Gradle once, restores directly afterwards and proves it, then searches for a refusal and compares. Verdicts:
- `detected`: Gradle ended with 1, exactly the tests of the table failed, each for its reason. For this story's tests the reason is the label of the assertion (`WHY` in T-1), for U-070's cases the leading words of the message U-070 recorded.
- `survived`: the run was sound, and a test that should have failed passed. A finding about the tests: recorded, nothing is adjusted (D10a).
- `not conclusive`: anything else (another test failed, another reason, a class did not run, a skip, a refusal). The run shows nothing (D10 to D12).

| Id | The one change (exact text: `INJ` in T-1) | Blob while applied | Failing set in the new class (exact) |
|----|-------------------------------------------|--------------------|--------------------------------------|
| M-G1 | the restore's raise out of the lock | `bc504c0f…` | `restoreRaise_overlappingBackup` |
| M-G2 | the forward query reads the watermark again | `37422770…` | `resetBetweenTheQueries`, `resetBetweenWatermarkAndRecord`, `raiseDuringWindowQuery_…`, `recordedRowAboveARaise_…`, `raiseDuringTheSeedQuery_…` |
| M-G3 | the rows are compared with the record as it stands at the end only | `3643b97a…` | the three `reset…`, the three `restorePrunes_…`, `upgradeSeeding_…`, `restoredRowPrunedAtOnce_…`, `otherBackupsUploadAndPrune_…`, `everyWayIntoTheRecord_…`, `twoBackupsChooseAtOnce_…` |
| M-G4 = U-070's M-L26 | with the record of the start only | `876611a8…` | the three `restorePrunes_…` (a restored SMS is uploaded), `everyWay…`, `twoBackups…`, the guards `restoredRowsAboveTheWatermark_…` and `recordedRowAboveARaise_…`; **and** U-070's recorded one, `race_restoreRecordsAndInserts…` |
| M-G5 | today's log line in every case | `bf8854c2…` | `logLine_lateSms` |
| M-G6 | the new log line for every SMS | `52008fb6…` | `logLine_lateSms` |
| M-G7 (added) | the widened `LIMIT` again | `0523b050…` | `limitOne_…`, `restoredRowsAboveTheWatermark_…`, `restoredRowPrunedAtOnce_…`, `otherBackups…`, `raiseDuringWindowQuery_…` |
| M-G8 (added) | no stop at the limit after filtering | `7da737c4…` | `limitOne_…` |
| M-G9 (added) | the start without the lock | `8f6c2d71…` | `restorePrunes_betweenWatermarkAndRecord_…`, `resetBetweenWatermarkAndRecord` |
| M-G10 (changed) | the seeding does not tell | `99663c76…` | `upgradeSeeding_…`, `everyWay…` |
| M-G11 | the look before the forward query left out | `f627baac…` | `restoredRowsAboveTheWatermark_…`, `restoredRowPrunedAtOnce_…`, `otherBackups…`, `raiseDuringWindowQuery_…` |
| M-G12 (A2) | told after pruning (what A1 amounts to) | `a018bcf5…` | `everyWay…`, `twoBackups…`, `upgradeSeeding_…` |
| M-G13 (A2) | the end of a selection leaves it on the list | `c63a294e…` | `selectionEndsWithTheFetch_…` |
| M-G14 (A2) | the end of one selection ends all | `6459f013…` | `twoBackups…`, `otherBackups…` |
| M-G15 (A2) | no order beside a raise (the third way alone) | `82c48040…` | `raiseDuringWindowQuery_…`, `uploadStops_…` |
| M-G16 (changed in A3) | the `LIMIT` of today's query is ignored | `d8b8091a…` | `recordedRowAboveARaise_…` |
| M-G17 (A3) | today's places counted from the heard entries (A2) | `4a64c9a1…` | `raiseDuringTheSeedQuery_…` |
| M-G18 (A3) | the upload in date order (A2) | `02ef22f1…` | `uploadStops_…`, `raiseDuringWindowQuery_…` |
| **M-G19 (A7)** | on an exception the window cursor is closed only if there is a forward cursor (U-082's QA, F-1) | `95080bae…` | `forwardQueryThrows_windowCursorClosed` |
| **M-G20 (A7)** | a look copies the known entries without the lock | `acfcbe64…` | `lookDuringAWrite_waitsForItsEntry` |

Each of the 22 tests fails under at least one. That *every* adding method tells is not shown by one injection each: `text … fixed` checks that they all go through the one place, and `everyWayIntoTheRecord_isHeard` calls each.

**Eight of story U-070's mutations again,** same script, **M-L8a first:** it is the one set the simulation could not confirm, so a difference shows before seven other runs. Each run covers U-070's 49 cases, and the failing set must equal the one U-070 recorded in `sprint-024/U-070/evidence/mutations/<id>-cases.txt`, with the leading words of `<id>-message.txt`:

| Id | Why again | Blob while applied | Cases that fail |
|----|-----------|--------------------|-----------------|
| M-L8a (look-back for MMS) | the statement inside its condition is rewritten | `9affcd4d…` | 6 |
| M-L17 (forward rows not filtered; new in A2) | its loop now stands in an `else` | `774cf249…` | 2 |
| M-L18a (no upgrade seeding) | its line is rewritten; **re-anchored** to `if (!run.marked) {` | `bff9b0d3…` | 3 |
| M-L18b (marker never seen) | the new reading goes through the mutated line | `20f12086…` | 25 |
| M-L19i, M-L19ii (the limit) | what they compute now sizes the `LIMIT` in another way; the line of M-L19ii is rewritten, **re-anchored** | `846c969a…`, `56f8db51…` | 1, 3 |
| M-L21 (look-back at -1) | its line is rewritten; **re-anchored** to `if (run.watermark != 0) {` | `e42eb8df…` | 1 |
| M-L25 (the restore does not prune; new in A2) | its line is rewritten; **re-anchored:** the restore tells and does not prune | `8af04072…` | 1 |

U-082 ran M-L17, M-L18a, M-L18b, M-L19i, M-L19ii and M-L26 on 2026-12-24 on today's libraries, each with the recorded set and words; so the recordings still hold there. M-L8a, M-L21 and M-L25 have not run since U-070.

**No injection run uses `$REG`:** M-G runs the new class (22 tests; M-G4 also U-070's five classes), M-L U-070's five classes (49 cases). So the two classes added to `$REG` make none of them longer.

**Not repeated, with the reason.** *U-070, `Fetcher`:* M-L1, M-L15 (as U-082 re-anchored them), M-L5: their lines and the statements they control are not edited. *`Prefs`:* M-L8b, M-L14a/b: the methods are not edited. M-L10, M-L12a/b, M-L23: each stands in a method in which only the call that prunes has another name; the pruning and the written values are the same, and U-070's tests of these methods run in I2 and I3.
*`Builder`:* M-L2, M-L4, M-L9: the window and seed queries are not edited. *`Window`:* not edited. *`BW`, `RW`:* M-L11, M-L16a/b, M-L20, M-L22: whole lines kept (AC-9); no test reads the changed log line, and the raise keeps value and place.
*U-079, M-B1 to M-B7:* `Window` is not edited, and `MessageConverter.java` only in a comment. *U-082, M-F1 to M-F13:* every old text still stands once and none is on an edited line, and in the simulation each is still detected on this story's end text with U-082's set (S37); its 18 tests run in I2 and I3. *U-081, U-083:* other lines of the workers.

### I6 — End (1 run)

1. `u84 next`: `applied` and `restored` equal, 28 plus one for each `r2` entry (each named in the implementation log); `detected=28`; `next=none: go to I6`. D8.
2. `gate I6-gate`; evidence as in I0 step 3 (`I6-…`). Expected `exit=0`, `refusal=none`; tests `T0 + 22` (**1017**), failures 0, skipped not above `S0`; and, from `$E/I6-classes.txt`:

   | Coverage | Expected | Judged? |
   |----------|----------|---------|
   | class `BackupItemsFetcher` | 132 lines (110 at the start), 0 missed | yes, D5. One line may be reported as missed although it runs, when a call on it always throws (ruling 120) |
   | class `BackupQueryBuilder` | 50 lines (50), 2 missed as at I0 | yes, D5 |
   | class `DataTypePreferences` | 125 lines (111), 13 missed as at I0 | yes, D5 |
   | class `DataTypePreferences$SmsSelection` | 11 lines, 0 missed | yes, D5 |
   | class `BackupWorker` | 188 lines (185), missed as at I0 | yes, D5 |
   | class `RestoreWorker` | 258 lines (259), missed as at I0 | yes, D5 |
   | package `preferences` | total 574 (549); covered 476 **or** 471 (451 or 446 at the start) | reported. The five lines that come and go are those of `CredentialMigrationGate` (24 or 19 covered), a migration that `App` starts on a background thread (BUG-039, item 3). **How to tell it from this story's effect:** the story's own lines stand in the rows of `DataTypePreferences` and `…$SmsSelection`, which do not flicker; a difference of 5 that shows in the gate class's row is the flicker |
   | package `service` | grows with the classes above and the helper classes of F-1 (it counts test helpers in the package) | reported |
   | package `activity` | 188, 197 or 198 of 1008 | reported (BUG-039, item 4); no class of this story is in it |
3. Run, then `san "$L/I6-final.log" $E/I6-final-checks.txt; cat $E/I6-final-checks.txt`:
```bash
{ u84 text $W/plan.md fixed; echo "text-exit=$?"; sha256sum -c --quiet "$WORK/pristine.sha256"; echo "sha-exit=$?"
git status --porcelain --untracked-files=all -- app; git diff --name-only $START -- app/src/main
git diff --quiet $START -- app/src/test; echo "tests-unchanged-exit=$?"
git diff --name-only $START -- build.gradle app/build.gradle k9mail-vendored settings.gradle gradle sdlc/artifacts/design sdlc/artifacts/requirements; echo "build-end"
git log --oneline $START..HEAD -- app k9mail-vendored build.gradle settings.gradle gradle; echo "commits-end"
git grep --untracked -h "@Test" -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"
git grep -n "setMaxSyncedDate(DataType.SMS" -- app/src/main; git grep -n "raiseSmsWatermark(" -- app/src/main
n() { tr -d '\r' < $MS/service/$1 | grep -c -x -F -- "$2"; }        # working-tree form of AC-9
n BackupWorker.kt '        val confirmedMaxDate: Long = transport.appendMessages(folder, result)'
n BackupWorker.kt '                    if (cursor.type == DataType.SMS) {'
n BackupWorker.kt '                if (type == DataType.SMS) {'
grep -nE 'recordRestoredSms\(values\)|insert\(Consts.SMS_PROVIDER, values\)' $MS/service/RestoreWorker.kt; } > "$L/I6-final.log" 2>&1
```
   Expected: `mismatches=0`; `sha-exit=0`; seven ` M`, one `??`; the seven files; `tests-unchanged-exit=0`; nothing before `build-end` and `commits-end`; `C0 + 22` (1017); one line in `BackupWorker.kt` (the first-run marker); two lines (`Prefs`, `RW`); `1 1 1`; the record line directly before the insert line. Row D8.
4. Read the production diff against AC-5's table and tick each row. Finish the implementation log (begun at I0): the 22 tests with label and criterion; the counts; the list of IC-3 (section 6); the remark of P-1; **the section "Runtime Claims" from 11a**; and for AC-13: "**not run: not reachable**" with the reason of 6.1.
5. Hygiene, last: `grep -rnE '[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+\.[A-Za-z]{2,}|Users[/\\]|AppData' $W/implementation-log.md $E --include='*.txt' --include='*.md'; echo "scan-exit=$?"` → `scan-exit=1`.

**Gradle runs: 33.** Session 1: I0, I1, I2, I3 (4). Session 2: M-G1 to M-G20, eight re-runs, I6 (29). Repeats (`r2`) come on top. In U-082's QA a targeted run took 54 to 73 seconds and the gate about three minutes on this machine, so session 2 has about half an hour of Gradle time. Any point after a finished injection is a safe stop, best after M-G20; a third session then needs no change here (11.1).

## 5. Tests

### 5.1 The 22 tests (17 red at the start, 5 guards)

| Test | Criterion | Reason of the failure at the start, seen in the simulation |
|------|-----------|-------------------------------------------------------------|
| `restoreRaise_overlappingBackup` | AC-1 | the watermark ends at D + 1 h, expected D + 2 h |
| `resetBetweenTheQueries` | AC-2 | "unexpected (5)": every SMS, the window's twice |
| `resetDuringTheForwardQuery` | added (2.1, row 5) | "unexpected (2)": the two recorded SMS |
| `resetBetweenWatermarkAndRecord` | added (row 3) | "unexpected (2)": every SMS |
| `restorePrunes_duringForwardQuery_lateSmsUploaded`, `…duringWindowQuery…` | AC-3 | "missing (1)", the late SMS; "unexpected (2)", the old ones |
| `restorePrunes_betweenWatermarkAndRecord_lateSmsUploaded` | P-4 | the same |
| `upgradeSeeding_restorePrunesDuringTheSeedQuery_nothingUploaded` | added (row 8) | both SMS of the old version are uploaded |
| `limitOne_twoRowsShareARecordedKey_laterSmsUploaded` | item 10, ruling 124 | four backups upload nothing |
| `logLine_lateSms` | AC-4 | "watermark advanced" for the late SMS |
| `restoredRowPrunedAtOnce_newSmsUploaded` (F1) | A2, row 12 | "unexpected (1)": the recorded SMS at D again. On A1: a restored SMS instead of the new one |
| `otherBackupsUploadAndPrune_newSmsUploaded` (F5) | A2, row 13 | the same; on A1: the new SMS lost |
| `raiseDuringWindowQuery_smsAboveItFirst_thenTheOldest` (F7 with limit 2) | A2, row 17 | the first backup leaves a place free |
| `everyWayIntoTheRecord_isHeard` | A2, 2.2 | the recorded SMS at D again; on A1 five uploads |
| `twoBackupsChooseAtOnce_bothHear` | A2, 2.2 | the recorded SMS at D by both; on A1 also restored ones |
| `selectionEndsWithTheFetch_alsoWhenItFails` | A2, 2.2 | there is no list (`NoSuchFieldException: SMS_SELECTIONS`) |
| `restoredRowsAboveTheWatermark_duringWindowQuery_newSmsUploaded` (S-1) | A1, row 16 | **guard:** green at the start, red under M-G11 |
| `recordedRowAboveARaise_olderSmsIsNotPassedOver` | A2, row 17 | **guard:** green at the start, red under M-G16 |
| `raiseDuringTheSeedQuery_olderSmsIsNotPassedOver` (M-2) | A3 | **guard:** green at the start, red on A2 and under M-G17 |
| `uploadStops_smsAboveTheRaiseWentFirst` (B-3) | A3 | **guard:** green at the start, red on A2 and under M-G18 |
| `lookDuringAWrite_waitsForItsEntry` | A7, 2.2 (claim C6) | there is no such method (`NoSuchMethodException: …beginSmsSelection()`) |
| `forwardQueryThrows_windowCursorClosed` | A7: U-082's QA, F-1 | **guard:** green at the start, red under M-G19 |

**How an overlap is forced.** Between queries: the provider double's hook, on the same thread, where no lock is held. Between reads of the preferences: `WatchedPreferences` lets the reader have its value only after `OtherOperation` has run on a second thread, or is
seen waiting for the lock; then the first thread goes on, and the second one is joined at the next fixed point (the window query, or the end of the restore). No sleep decides a result: the 10 ms are the interval of looking, the bounds end a hung test, and a wait that ends without a result fails the test.

**The cursor test (A7).** U-082's fixture answers the window query and throws an `IllegalStateException` at the forward query, which is not one of the three failures that count as "nothing found". So the exception leaves the fetch before a forward cursor exists. The tolerant handling of the other failures is unchanged. QA's second way to the same state, a read error in the first pass over the window rows, runs through the same `catch`; story U-085 edits that pass and is the place for it.
**The look test (A7)** calls the two new methods by reflection, as `selectionEndsWithTheFetch_…` reads the list: otherwise the file would not compile at I1 and no test could be seen failing.

**Toolchain.** The file compiles with Kotlin 2.4.21 against API 37, Robolectric 4.18.1, Truth 1.4.5 and WorkManager 2.9.1, on the start text and on the end text (S34); its first version also with Kotlin 2.3.21 and API 36 (S5). It states the restore worker's attempt number and tags itself; `LateSmsHarness` states the backup's tags. No Mockito. It relies on `RuntimeEnvironment.application`, `ShadowLog` and
`ShadowContentResolver` as the existing tests do. Truth's own words are not checked, only the tests' labels. `selectionEndsWithTheFetch_…` reads a private field by reflection, so that no production seam is added for it; if the field is renamed it fails.

### 5.2 Existing tests, searched at `1c35323b` (Amendment A7)

Searched in `app/src/test`: every use of the fetch, of the query builder, of `DataTypePreferences` or a double of it, of a backup or restore worker, of a preferences wrapper, every reading of log text, and every assertion on a query, a sort order or a commit. What this story changes: (a) what a restore, a Reset, Skip or a second backup **during** a backup does to it; (b) the raise is compared under the lock; (c) no `LIMIT` while an entry above the watermark is known; (d) the log line after a **late** SMS; (e) one more reading of the stored watermark, record and marker in a fetch. No tolerated state becomes an error. "Model" = passes on the end text in the planner's simulation (S36); the rest is reading.

| Test class | What of it is reached | Affected? |
|------------|-----------------------|-----------|
| `LateVisibleSmsOverlapAndGuardsTest` (6) | (a) a second backup and a restore inside a backup; (c) recorded rows above the watermark; the lock test on `Prefs` | No. Uploads "once or twice" stay in that range, no restored row is uploaded, the watermarks end where they did. The added notice changes no stored value. Model. One comment describes a case that no longer occurs (P-1) |
| `LateVisibleSmsBackupTest`, `…SkipResetRestoreTest`, `…RegressionTest` | (a) `race_restoreRecordsAndInserts…`; (c) `ac14b_…`; (d) many late SMS; numbers of queries (`ac19_…`), commits (`ac10`), all log lines (`ac22_…`: only that no address or text is in them) | No. The number of queries and commits is the same; the new line has dates only; `ac11_confirmedDateMinusOne_…` now writes "dated -1, watermark stays at 5000" and asserts the watermark only. 25 in the model, the others by reading |
| `SmsProviderFaultsTest` (17) | (a) a complete second backup at the seed query; (e) moves and reads of cells are counted | No. The first pass still reads each text once (E-31 reads the entry once and asks twice), and without an entry above the watermark or a raise no forward row is read. Model, but for `realBinaryNewestDate_skip`, which needs the real database and does not reach the change |
| `UpgradeSeedLockTest` (1) | (e) the marker is now read once more, at the start | No. It acts only at a look **after** the seed query, and the new look comes before it. Model |
| `AutoBackupOffRunTest` (20), `BackupWorkerRetryCapTest` (11), `BackupWorkerCancelledRunTest` (7), `BackupWorkerForegroundTest` (13) | Whole backups and Skip, one after another; log lines | No. None overlaps two operations, none has a late SMS; the log assertions are on other lines or on `WARN` and `ERROR`, and the changed line is `DEBUG` |
| `BackupWorkerWatermarkTest`, `BackupWorkerLoopCancellationTest` | `appendBatchAndUpdateWatermark` | No. Real preferences and rising dates: "advanced", as before; no log text is read |
| `BackupWorkerIntegrationTest` (blob `2572525b…`), `BackupWorkerTest` | Backups and Skip; a run without a watermark and without a provider | No. Without a watermark the plain path stays; Skip is not edited |
| `RestoreWorkerRetryCapTest`, `RestoreWorkerCheckpointTest`, `RestoreWorkerIntegrationTest`, `RestoreWorkerForegroundTest`, `RestoreWorkerTest` | (b) | No. Real preferences, no backup beside the restore: same value, same condition, same place. They assert rows, checkpoints and results |
| `SmsBackupWindowTest`, `SmsBackupRecordSizeTest`, `SmsBinaryColumnTest` | Each writing method alone; the size of the record; binary cells | No. With no backup choosing, the list is empty and the methods write what they wrote |
| `BackupItemsFetcherTest` | The builder is a mock without preferences | No: the plain path |
| `BackupQueryBuilderTest`, `BackupQueryBuilderWindowTest` | Query texts and arguments, over a mock of `Prefs` | No. `buildQueryForDataType` keeps signature, text and its one reading of the stored watermark |
| `BulkFetcherTest`, `BackupCursorsTest`, the classes under `mail/`, `PreferencesTest`, `EncryptionDegradedGateTest` | A mocked fetcher, cursors; mocks of `DataTypePreferences` for folders; plain watermarks | No |
| `AutoBackupOffOrderTest`, `AutoBackupOffSwitchTest`, `RegularRegistrationTest`, `WorkManagerScheduler…Test`, `BackupTriggerWorkerTest` | The scheduler, with mocks or stand-in workers | No: no fetch, no restore |

**Result: none is affected.** This is reading and a model, and reading missed one test in U-082. The whole suite at I3 is the proof, before any injection (D7).

## 6. Criterion-to-Step Map

| Criterion | Met by |
|-----------|--------|
| AC-1 to AC-4 | tests of 5.1: I1 red (the guards green), I2 and I3 green |
| AC-5 | E-1, E-5, E-6, E-9, E-10, E-12 to E-17, E-19, E-20, E-29, E-31; read at I6 step 4 |
| AC-6 | I1, `I1-red.txt` with the reason check |
| AC-7 | I5, `mutation-log.md` |
| AC-8 | I2 (`$REG`), I3 (the whole suite), I6 (gate, `tests-unchanged-exit`); 5.2 |
| AC-9 | I0 step 2, I6 step 3; after the commit, section 11 |
| AC-10, IC-2 | I6 step 3 |
| AC-11, AC-12 | I0, I6 |
| AC-13 | 6.1 |
| The story's hand-over notes of 2026-12-24 | U-083's: 10.4, 2.5. U-082's 1: I0; 2: 4.0, I2; 3: `forwardQueryThrows_windowCursorClosed`, M-G19; 4: 10.1 to 10.3; 5: Amendment A7, 5.2, I3, 11a |
| The checklist for runtime claims | 11a; I6 step 4 |
| IC-1 | E-1 to E-4: `getQueryForSMS` was private and has no other caller; the gate |
| IC-3 | Item 1: U-079 (AC-1 to AC-7). 2, 3, 9 and I-6 of 7: U-082 (AC-1 to AC-8). 4: AC-1, AC-2. 5: AC-5. 6: AC-4, AC-5. 7: AC-5; I-7. 8: AC-3. 10: `limitOne_…`. **11, 12: story U-085, with which BUG-031 closes (ruling 139)** |
| Start conditions 1 to 3 | I0 |
| P-1 to P-5 | 2.7 |

### 6.1 Device: not run (AC-13)

"Not run: not reachable." An overlap needs a restore's or a Reset's write within milliseconds between two reads of a backup; nothing on the emulator can hold a backup there. A Reset pressed *during* a running backup and a per-run limit set in the app can be reached, but they land in row 6
of 2.1, whose outcome does not change, so they would show nothing. A late SMS and a rejected row cannot be made with the app's own state. The new log line would be seen only with a late SMS; it is part of Run A of design D14.

## 7. Decision Table

| Row | Observation | What the developer does |
|-----|-------------|-------------------------|
| D1 | An earlier story not `done`; HEAD not a descendant of `1c35323b`; another `C0` than 995; an uncommitted change under the checked paths; an AC-9 count that is not 1 | Stop and report. Never stash or restore someone else's change |
| D2 | `text start` reports a mismatch, a blob included (since Amendment A7 also `BW`'s, and the four fixture files') | Stop and report the whole output: the planner writes a re-anchoring amendment. The developer adapts nothing |
| D3 | A Gradle daemon is `BUSY` | Start nothing and report. An `IDLE` daemon is not a build in progress |
| D4 | A blob, or a check after `apply` or `files`, differs | Stop and report. The tool writes nothing when a text or file is not as expected |
| D5 | A gate fails; failures above 0; `S0` above 2; another count than `T0 + 22`; more missed lines in one of the classes of I6 step 2 than stated there | Except in row D11: stop and report. No floor is lowered. A package figure is reported and never a stop while the gate is green |
| D6 | The red run does not match | Except in row D11: stop and report: a red test that passes, or a guard that fails, means the analysis is wrong. "neither finished nor waited for the lock" means that no order was forced. `restoreRaise_…` or `…betweenWatermarkAndRecord` failing at "began during" means the hook was not reached (L7). **This is the first run of all 22 tests on Robolectric:** whatever differs is a stop, never an adjustment. If **only** `failed for another reason` lines appear and each printed failure states the reason of 5.1 in other words, record it and go on |
| D7 | I2 or I3 does not match: `judged: NOT OK`, fewer than 578 tests in the other classes at I2, or another total than 1017 with 2 skipped at I3 | Except in row D11: stop and report. **An existing test that fails is a stop for the orchestrator;** it is not edited, and no exception is made here (ruling 173 covers one test of U-082). Never change an assertion. A new test that was red for its reason at I1 and does not turn green here is the same stop; `lookDuringAWrite_…` runs its steps for the first time at I2 |
| D8 | A final check, a hash or the porcelain differs | Stop; `restore` if an entry is open; a gate that ran on that tree is void; report |
| D9 | A log without `exit=`; a killed process; a missing tool | With an open entry first `restore` (after `./gradlew --status` shows no `BUSY` daemon). Then stop and report. No rerun on a guess. A call that was cut off by the 600000 ms limit is this row, and so is a kill during `apply`: files are written one after the other, `u84 text` then reports mismatches in every mode |
| D10 | An injection ends `not conclusive`, or `STOP` is printed | If `RESTORE FAILED`: first `sha256sum -c $WORK/pristine.sha256`; if all files are right, only the log could not be written; otherwise the recovery note. Nothing else runs. Then, except in row D11, stop and report with the `BAD` and `FAIL` lines of `$E/mutations/<id>.txt`. For M-L8a the expected set is U-070's recorded **six**, not the 19 of the simulation; with another set, name the extra or missing cases: U-079 and U-082 changed the reader and the loops since the recording. The same holds if one of the three ids that have not run since U-070 fails with other words If the `RESULT` line ends in `matches` and the entry says `Gradle exit=0`, the reason the script prints ("the failing set or a reason does not match") is not the right one: the set is right and Gradle did not report the failures. It is `not conclusive` all the same: stop and report |
| D10a | An injection ends `survived` | It is already restored. A finding about the tests, not a disturbance: no repeat, no change to a test. Stop and report the injection and the tests that passed; the planner amends |
| D11 | The only extra failures are class-level ones with "Couldn't create lock file" (Robolectric; rulings 118, 122) | The run is not conclusive; run the same step **once** more as its own run and entry: `… u084_inject.sh <id> r2`, or `tests <name>-r2` with `judge <RUN> <name>-r2`, or `gate <name>-r2` with its evidence under that name. A second occurrence on the same step: stop. No setting is changed. The final gate must have every class run |
| D12 | Gradle downloads a dependency | Not a stop if verification accepts it. A verification failure is always a stop (ruling 81). **`refusal=YES`** (HTTP 403 or 429 on a request, "Too Many Requests", "Could not GET" or "HEAD", "rate limit"; rulings 136 and 138): the session ends at once. No second run, no other mirror, order, download or proxy, and never `--refresh-dependencies` or `--write-verification-metadata`. The injection script has already restored the files; report the matched lines. A bare `403` in a stack-trace line is no refusal |
| D13 | A code or build commit after `START` | Stop and report. Commits of documents are no matter |
| D14 | `sanitize.py` refuses, or the scan finds a line | Correct the input file's machine details and repeat; never edit a result by hand |
| D15 | The front matter of the story file, this story's row in the sprint plan or `sdlc/.skill-context.json` changes during the session | The framework's hooks did it (writing the implementation log is one trigger). Leave it, do not stage it, go on; name it in the log |
| D16 | The brief names no work folder | Ask the orchestrator; start nothing |
| D17 | A test of the new class fails once and passes on another run | Stop and report: every interleaving is forced, so a flicker is a finding |

## 8. Risks

| # | Risk | Likelihood / impact | Mitigation |
|---|------|---------------------|------------|
| R1 | A backup that hears wrongly passes over an SMS nobody has | Very low / one SMS | An entry is written only for an SMS that is uploaded, rejected, seeded, skipped or restored (2.2); the same statement the record has rested on since U-070 |
| R9 | A new way to write the record that does not tell | Low, later / a restored SMS uploaded | One private method; the check of `u084.py text`; `everyWayIntoTheRecord_isHeard` |
| R2 | The second thread behaves otherwise under Robolectric (the restore worker's loop on a thread that is not the main one) | Low / the two "between watermark and record" tests | The simulation runs them with stand-ins; I1 shows it before any edit; D6 |
| R3 | The query without `LIMIT` on a large backlog takes the provider longer | Low / low | Only while a recorded entry lies above the watermark. The provider sorts and counts the rows above the watermark once; the app holds one window of them and stops at the limit, so a job has no more uploads than before. Progress is saved per message: a stopped run loses at most the one in flight, and late SMS come first. An entry dated far in the future keeps the state for good; that costs time only |
| R4 | An injected fault makes a test hang | Very low / one run | Bounded waits, daemon thread |
| R5 | Failing sets derived wrongly | Low / low | Derived and simulated, since A7 with the reasons (S37); D10 |
| R6 | A story before this one changes a text this plan anchors on | Did not happen: checked at `1c35323b` | D2 |
| R7 | The build toolchain changes something the tests use | Low / medium | Compiled against today's libraries (S34, S38); the red run comes first |
| R8 | An injection stays in the tree | Low / high | Write-ahead entry, `restore`, final hashes; tested (S9 to S11, S42) |
| R10 | An existing test reaches a state this story changes, and reading missed it, as in U-082 | Low / one stop | 5.2; the whole suite at I3, before any injection; D7 |

## 9. Scope Concerns for the Orchestrator

| # | Concern | State |
|---|---------|-------|
| SC-1 | Split: this story keeps its 13 criteria and item 10, story U-085 takes section 10 | **Accepted** (ruling 139) |
| SC-2 | The comments and the log line stay here (AC-4, AC-5) | Accepted |
| SC-3 | Item 10 drops the `LIMIT` of one query in one state, while the story preserves "the text of every query" | Accepted. The state includes entries written since the run began |
| SC-4 | More tests and runs than the story's estimate; the re-runs | Accepted (rulings 139, 149) for 18 tests and 29 runs. A3 adds two tests, two injections, two runs: 20, 18, 31. A7: 22, 20, 33 (SC-12) |
| SC-5 | `getQueryForSMS` becomes package-private and gets a parameter | Accepted |
| SC-6 | `BW`'s start blob | Settled: met at `1c35323b` |
| SC-7 | Remarks (a) to (c) of 2.5 on "Changed on purpose" | Accepted; sentence in 10.4 |
| SC-8 | The loss that A1 left | Replaced by SC-10 and SC-11 |
| SC-9 | Beside a Reset the new text can miss an SMS today's code saves by accident | Accepted (ruling 149). A3 states all three kinds: 2.5, 10.4 (d). A later story can end the accident and the storing after a Reset: section 10, item 12 |
| SC-10 | With a per-run limit the kinds A, B, C and D of 2.5 lose an SMS the start text keeps | Accepted by rulings 151 and 155 in the wording of A4. **To be confirmed on this wording:** D is new (another backup chooses meanwhile, or afterwards beside a restore), and C counts from the question of *any* backup. Ruling 162 confirms this, subject to the last re-check; two SMS with exactly the same date (2.5) fall under A, B and D. 1,912 orders lose more and 162 another SMS, 81,374 lose fewer, of 1,140,583. Recommended: confirm |
| **SC-11** | **Without a limit, that is with the default settings: kind B; and kind C if another backup chooses as well** | Accepted by ruling 155 in the wording of A4 and put to the owner. **To be confirmed on this wording:** the second half needs no stop. 407 orders lose more and 99 another SMS, 90,606 lose fewer, of 1,139,417. *That the depth check's cure is not taken* rests on the freeze, on the loss it trades (783 against 437 orders) and on the cost of another round, not on the old stop mode (2.6): an order of upload that cures kind B without a late SMS does exist. Recommended: confirm; the next story (10.6) takes away every case without a restore, equal dates included. Ruling 162 confirms this, subject to the last re-check; with equal dates kind B also occurs without a restore and without a late SMS |
| SC-12 (A7) | One test and one injection more than the hand-overs ask for: `lookDuringAWrite_waitsForItsEntry`, M-G20. No production text changes | **Accepted** (ruling 174). Without the test a version without that lock passes everything, and its harm would be a backup that misses an entry or ends in an error beside a restore. It costs one Gradle run |
| SC-13 (A7) | The document corrections of U-084 and U-082 are merged into one change record; the merge changes the meaning of one sentence (C-9: a run that logs a failed query is excluded by the new condition (iv) and no longer listed as a reason) | **Accepted** (ruling 174), with the wording of A8: (iv) sees only a failure that is logged |
| **SC-14** (A7) | The owner's advice says that Backup and restore can run beside an unseen automatic backup. A restore beside a running backup has no story (U-086's B-4 leaves it out; Record 67 has the question for the owner) | On the owner's list, to be decided with story U-086; not for this build. A small cure without a lock: the restore screen shows that a backup is running, or offers a backup first |

## 10. Brief for Story U-085, and Hand-Overs

**Since this table was written, stories U-085 and U-086 have files of their own under `sdlc/artifacts/stories/`, and those govern** (A7). The table stays as the source they cite ("P-n" there is row n here). What they decided or raised beyond it, so that it is not said here in other words:

| Row | Where it stands now |
|-----|---------------------|
| 1, 2, 3, 5, 7, 8, 10, 13 | U-085, AC-1 to AC-5, AC-7 to AC-9. Row 5 may fall away, because U-086 is built first (its SC-3) |
| 4 | The seed half: U-085, AC-4. The window half is left out there (its SC-2) |
| 6 | U-085, AC-6; needs the ruling on its SC-1 |
| 9 | The first three places: U-085, AC-9. The fourth: BUG-038, item 13 |
| 11 | A bug of its own (U-085, SC-6) |
| 12, 14 | For the owner (U-085, SC-5 and SC-4); of row 14 only the comment is taken there |

*Added by U-082 at its close, in U-085's notes:* tests that read the two backup warnings; a `SecurityException` through an SMS query; the row case of Skip. *Added by this plan (A7):* the window cursor after a read error in the **first** window pass (QA of U-082, F-1, second case) has no test of its own; U-085 edits that pass. *Order:* U-084, then U-086, then U-085.

**Subject:** reads that end early, a first run that never gets going, and what this story may not touch. **Start text:** the end blobs of section 3 (line numbers below are those of that text, checked again for A7; `Fetcher` `a48a5138…`, `BW` `30479589…`, `RW` `f5b9c5e5…`; U-086 moves those of `BW`). BUG-031 closes with it. "Read" = read in the SDK 36 source or the app's code; "recalled" = from memory.

| # | Subject, place | What to do and what is known | What a test would show |
|---|----------------|------------------------------|------------------------|
| 1 | **Item 11, a short read, in the seed.** `Fetcher:277` (`while (cursor.moveToNext())` in `entriesOf`) | Count the rows read; if they are not `getCount()`, throw U-082's `QueryFailedException`. Callers keep their reactions: `:95` no marker and no look-back, `:247` Skip fails, nothing written. **Read:** `CursorToBulkCursorAdaptor` sends `mCursor.getCount()` with the first reply; `SQLiteCursor` counts *all* rows in its first window fill; `BulkCursorToCursorAdaptor.getCount()` returns the stored number and changes it only in `requery()`, which the app never calls. So the count is the full one also when the provider dies after the first window. `onMove` then answers false and the position becomes -1. **Recalled:** that the wrapper `ContentResolver` returns passes `getCount` through | Five rows announced, two readable: upgrade: no marker, forward SMS uploaded, the next run seeds; Skip: `Failure`, state unchanged. Red: the marker is written, three SMS are uploaded later |
| 2 | **The same in the window,** first pass `Fetcher:130`, second pass `:193` | A mismatch in either: "SMS are left to the next backup", an empty cursor, both cursors closed | A late SMS behind the break and a new one: nothing uploaded, watermark unchanged; next run both once. Red: the new one is uploaded and a late SMS at the edge can be lost. One case per pass |
| 3 | **The same in Skip's newest date,** `Fetcher:264` | `moveToFirst()` false with a count above 0 is a failure, not "no SMS". That a cursor arrives with its first page is recalled, so practically excluded | Skip fails instead of storing -1 |
| 4 | **Read error in the seed's rows** (U-082, C-1), `Fetcher:277`, and in the first window pass `:130` | `SQLiteException` and `IllegalStateException` from a move or a read become the same exception. **Constraint:** U-082's `lateException_window` asserts that an `IllegalStateException` in the *second* pass leaves the method; there it must still pass (the run fails, nothing is stored), and the first pass must keep reading each text once. `CancellationException` is an `IllegalStateException`; the fetch does not suspend, so none can arise there | Skip: warning and `Failure`, no provider text in the log. Red: failure without the warning, the provider's text in the log |
| 5 | **The marker after a failed seeding** (U-082, C-5), `Fetcher:105` (`lookBack = false;`) | **Take it:** `lookBack = preferences.hasSmsBackupRecordMarker();`. The next look (`:112`) already knows the seed of the backup that has seeded meanwhile, because the run has heard it. Without it that run raises the watermark without looking back although a record exists | The seed query runs a complete second backup, releases a hidden SMS and answers null: the SMS is uploaded in this run. Red: only by the next run, or never after a large raise |
| 6 | **Item 12, a first run with a per-run limit that never begins.** `Fetcher:67` (first-run query), `BW:368` (`recordExaminedSms` on a rejected row) | Without a watermark the record is not consulted and the `LIMIT` applies, so as many rejected rows (no address, or outside the contact group) as the limit, dated before all others, are selected in every run. Read, and seen in the simulation (limit 1, five backups, nothing uploaded). **To assess first:** what item 10 does above a watermark: with a non-empty record no `LIMIT`, skip recorded rows, stop at the limit. It would also end item 5's duplicate, and it answers item 5's first reason (E-5's comment then changes), but not the second: a phone whose only SMS are rejected would count as "nothing to back up" and get the -1 marker. **Needs a ruling:** REQ-020 AC-17 and ruling 89 keep the first run as it is. "Selects the rejected rows again without the limit" keeps more of it | Limit 1, a rejected SMS before a normal one: the normal one is uploaded by the second backup. Guards: a first run without a limit; the -1 marker on an empty phone |
| 7 | **The first-run marker of -1 is written without the lock.** `BW:266-268` (`if (preferences.isFirstBackup)`, then two `setMaxSyncedDate(…, MAX_SYNCED_DATE)`; `:271-272` at `6df7393f`) | Check-then-act: a restore's raise or another backup's first watermark between check and write is overwritten with -1; the next backup is a first run and uploads everything again, restored SMS included. A duplicate, no loss. A method in `Prefs` that checks and writes under the lock. IC-2 of U-084 then finds no line in `BW` | As `restoreRaise_overlappingBackup`: a second thread raises after the check |
| 8 | **The converter on a real binary cell** (rulings 103, 124) | In-memory SQLite as in U-079's `p1` test (`SmsBinaryColumnTest.kt`); `MessageConverter.convertMessages(row, SMS)` | `mapList[0]["body"]` is `[BLOB]`, and `entryOf` of the converted row equals `entryOf` of the cursor. A guard: green at the start; injection: another text in the converter |
| 9 | **Comments in tests** (U-081, SC-2) | `BackupWorkerIntegrationTest.kt:166` ("covers the cap-exceeded early-return branch"); `RestoreWorkerIntegrationTest.kt:110` ("doWork early-exit branch"), `:115-116` ("before calling any transport methods"): since U-081 the cap is applied where a run asks for a retry. Also `RestoreWorkerCheckpointTest.kt:55` ("Robolectric 4.12 does not include"): the version. Comment lines only | Reading |
| 10 | **Comment in `RW:459`:** "The watermark raise below is unchanged." | Untrue after this story (U-084's AC-10 forbade it). Instead: "The watermark is raised below, after the insert." | Reading |
| 11 | **Skipped or repeated row when a result has several pages** (depth S-3): place it here or as a bug of its own | *Mechanism:* When the upload passes the end of a cursor window, the provider's `SQLiteCursor.onMove` calls `fillWindow`, which executes the query again and takes rows by their number. If an SMS dated before the current position has been deleted since, every later row has moved up by one, so the next position holds the row after the next, and one SMS is never uploaded. Its successors raise the watermark, so the look-back finds it only within six hours; an inserted SMS moves the rows down, and one is uploaded twice. **Read** (`SQLiteCursor`, `CursorToBulkCursorAdaptor.getWindow`); not run. `SQLiteCursor` counts once, so after a deletion the read of the last position throws and the run ends as failed (derived), unless the limit ends it before: an indirect trace. Needs more rows than one window holds (some thousands, estimated); older than U-070. **The count check of 1 and 2 does not see it.** Places: `LateVisibleSmsCursor.java:43` and the plain forward cursor that `BackupCursors` moves. Cure to assess: remember date and `_id` of the last row and compare on every move, or read positions and ids first | A cursor whose second page comes from changed rows. **My advice: a bug of its own.** It concerns MMS and calls too, and its cure is another one |

| 12 | **A backup that notices a Reset** (depth check on A2; not for U-085 unless the orchestrator puts it there: it changes what a Reset does) | `clearLastSyncData()` counts up a number under the lock; a run remembers the number of its start; after each upload `setMaxSyncedDateAfterAppend` compares it under the same lock, and if it has changed stores nothing and the run ends. The Reset then has its full effect, at the price of one duplicate for the upload in flight. *Stopping the backup from the screen is not enough:* the upload in flight can still store its result after the Reset. *To answer there:* a restore that goes on after the Reset stores a watermark again, without a marker, so the next backup seeds and counts waiting SMS as backed up. It ends the losses of SC-9 because the next backup is then a first run | Reset during the upload: watermark, record and marker stay empty, the next backup uploads every SMS |
| 13 | **Comment in `LateVisibleSmsCursor.java:13-14`:** "each group in the provider's ascending date order" | Beside a raise the forward group now has two parts, each in date order (E-29). AC-10 does not allow that file here. Instead: "the rows of each group in the order the fetch chose, normally the provider's date order" | Reading |
| 14 | **A seeding run counts SMS as backed up that never were** (depth check on A3; older than this story; for the owner's list) | `Fetcher:90` (`if (!run.marked)`), whose comment calls the branch "Upgrade" only. Without a marker every SMS up to six hours below the stored watermark is recorded as backed up. After an upgrade REQ-020 AC-18 accepts that. But the marker is also missing when a restore has raised the watermark on a phone without one: a new phone that restores before its first backup, or a restore after a Reset. Then the phone's own SMS of those six hours are never uploaded, and the older ones are below the watermark anyway. *To decide:* whether a restore may raise the watermark on such a phone at all (10.5 would end it) | Restore on a phone with one own SMS an hour below the restored one, then a backup: the own SMS is uploaded. Red today |

**Fixture:** extend U-082's `SmsProviderFaults.kt`: a cursor whose move answers false, or throws, from a given row on while `getCount` stays. **Size** without 11: about 11 tests, 9 injections, 18 to 20 Gradle runs, two sessions.

**Observation for whoever takes 6 or 11:** the rows are chosen in `selectRows` (`Fetcher:188` ff.) and `chooseBesideARaise` (`:172` ff.). A short read is also possible in the loop `:177`: a row it does not see waits for the next backup, as a forward row does today.

### 10.1 When the hand-overs may be applied

I6 step 3 and AC-10 expect **no change under `sdlc/artifacts/design` and `sdlc/artifacts/requirements` between `$START` and `$END`**. So 10.2 and 10.3 are applied by **one change record after this story's commit**, and are neither committed nor left in the working tree before it. The sentences of 10.4 go into the story file, which no check covers.

**The same change record carries U-082's two corrections,** H-1 (requirement) and H-2 (design), which waited for this commit (decision appendix, Record 69). They are merged into 10.2 and 10.3, with the three corrections made after U-082's reviews: H-1 quotes the longer phrase of AC-1, the one that ends in "uploads it" (the shorter one stands twice); H-1 names the SMS a failed seeding can cost; and the three outcome rows read "(i) to (iv)". **The change record needs no other source than these two sections.**

*How to apply:* C-1 to C-10 in the design, C-11 and C-12 in the requirement, in this order or any other; no old text lies inside another edit's old or new text. **The last line end of each `old:` and `new:` block belongs to the block and not to the text: leave it off.** The old texts of C-2, C-6, C-7, C-8 and C-9 end in the middle of a line and are found only that way. Each old text occurs exactly once in the two documents as they are at `1c35323b` (blobs `24f280d0…` and `12b5ce37…`); applied all together in a scratch copy they give `d8200810…` and `498d1450…` (S41). Both documents are LF in the repository. "By" says whose correction it is.

### 10.2 DES-MODERNIZATION-014, D14 (C-1 to C-10)

| Edit | What it corrects | By |
|------|------------------|----|
| C-1 | "skipped for ever": before U-070 | false since U-070 |
| C-2 | row A5, "never selected again" | false since U-070 |
| C-3 | "What the code does, verified": the date of the reading. It covers the four paragraphs below it: the watermark after an append, Skip, "There is no look-back window and no record", and the "**Answer.**" | false since U-070 |
| C-4 | the query's argument and `LIMIT` | U-084 |
| C-5 | the restore's raise | U-084 |
| C-6 | stop rule, new condition (iv): a run that logs a failed query does not count | U-082, H-2 |
| C-7 | "Measured not affected": two log lines, and "(i) to (iv)" | U-084 and H-2 |
| C-8 | "Gap confirmed": which build, and "(i) to (iv)" | U-084 and H-2 |
| C-9 | "Gap not ruled out": what `nothing to backup` means now, and "(i) to (iv)" | U-070 and H-2 |
| C-10 | "After the fix": the line that shows the look-back at work | U-084 |

**One sentence changed by the merge:** this plan's text for C-9 said that `nothing to backup` can also mean a failed query. With condition (iv) a run that **logs** a failed query no longer counts, so C-9 says that instead. It also names what (iv) cannot see: a forward query that returns no cursor leaves no line and looks the same as nothing found.
**Unchanged:** M3 and condition (iii) apart from its last character: SMS B is newer than the watermark, so its line is still "watermark advanced". The line numbers of `BackupWorker.kt` cited in D14 have moved; the log text alone is enough.

#### C-1 DES (lines 89-91)

old:
```text
original date is therefore skipped for ever once any later message has been backed up (D14).
```
new:
```text
original date is therefore skipped for ever (before story U-070) once any later message has been backed up (D14).
```

#### C-2 DES (row A5)

old:
```text
is at or below the SMS watermark is never selected again |
```
new:
```text
is at or below the SMS watermark is never selected again (before story U-070; since then it is selected if it is less than six hours below the watermark and not in the record) |
```

#### C-3 DES (above the reading of the code)

old:
```text
**What the code does, verified.**
```
new:
```text
**What the code does, verified.** This describes the code before story U-070 (commit `20035bfb`).
Since then there are a look-back of six hours and a record of the SMS already backed up; for SMS the
watermark becomes the higher of the stored date and the batch's maximum; and Skip can also set a lower
date than the stored one.
```

#### C-4 DES (the query)

old:
```text
  by `date` with an optional `LIMIT` (`BackupQueryBuilder.java:60-63`, `:103-116`).
```
new:
```text
  by `date` with an optional `LIMIT` (`BackupQueryBuilder.java:60-63`, `:103-116`). From story U-084
  on, a run reads the watermark, the marker and the record once, together, under the record's lock,
  and both SMS queries of the run use that watermark. While the record holds an entry above it, the
  forward query has no `LIMIT`; the per-run limit is applied to the rows left after filtering, and
  those above a raise that came meanwhile go first.
```

#### C-5 DES (the restore)

old:
```text
    higher (`RestoreWorker.kt:463-467`).
```
new:
```text
    higher (`RestoreWorker.kt:463-467`). From story U-084 on the comparison and the write are one step
    under the record's lock; before, a restore beside a backup could lower the watermark.
```

#### C-6 DES (the stop rule)

old:
```text
  shows t = date(B), later than the code message's date at T0.

A run also needs
```
new:
```text
  shows t = date(B), later than the code message's date at T0;
- (iv) none of the backups of the run logs `SMS are left to the next backup`, `this backup does not
  look back` or `error querying DB`: such a line means that a query failed (the last one also for MMS
  or the call log), and that run can also end in `nothing to backup` (story U-082).

A run also needs
```

#### C-7 DES (outcome "Measured not affected")

old:
```text
| **Measured not affected** | (i) to (iii) hold, and at M5 the app logs `starting backup (1 messages)` and `BackupWorker: watermark advanced for SMS to <t>` (`BackupWorker.kt:423`), with t equal to the code row's `date` as the shell lists it at M4. If the shell does not list the row, t is later than date(B), and every code message from an earlier run or case is accounted for (backed up, or recorded as not visible by T0 + 6 h). |
```
new:
```text
| **Measured not affected** | (i) to (iv) hold, and at M5 the app logs `starting backup (1 messages)` and one of two lines. `BackupWorker: watermark advanced for SMS to <t>`, with t later than date(B): the released message carries a later date, and a build without the look-back would have picked it up too: **measured not affected**. `BackupWorker: append confirmed for SMS dated <t>, watermark stays at <date(B)>`: the message kept its date and the watermark had passed it; only the look-back (U-070) picked it up. That is **gap confirmed, closed by the look-back**, not this row. The second line exists from story U-084 on. The record names the commit of the build used for Run A; on a build with U-070 but without U-084 the first line appears in both cases, and t must be compared with date(B). In both cases every code message from an earlier run or case is accounted for (backed up, or recorded as not visible by T0 + 6 h), and t is compared with the code row's `date` where the shell lists the row at M4. |
```

#### C-8 DES (outcome "Gap confirmed")

old:
```text
| **Gap confirmed** | (i) to (iii) hold, M5 logs `nothing to backup`, and
```
new:
```text
| **Gap confirmed** | (i) to (iv) hold, M5 logs `nothing to backup` (on a build without U-070; on a build with it, see the second line of the row above), and
```

#### C-9 DES (outcome "Gap not ruled out")

old:
```text
| **Gap not ruled out** | (i) to (iii) hold, M5 logs `nothing to backup`, and Run T shows it later than M5's time, never by T0 + 6 h, or was not run |
```
new:
```text
| **Gap not ruled out** | (i) to (iv) hold, M5 logs `nothing to backup`, and Run T shows it later than M5's time, never by T0 + 6 h, or was not run. On a build with U-070, `nothing to backup` at M5 means that the app did not see the message yet; a run that logs a failed query is excluded by (iv); a forward query that returns no cursor leaves no line and looks the same as nothing found |
```

#### C-10 DES (after the fix)

old:
```text
- the next two manual backups log `nothing to backup` or `backup complete, backedUp=0`.
```
new:
```text
- the next two manual backups log `nothing to backup` or `backup complete, backedUp=0`;
- from story U-084 on, `BackupWorker: append confirmed for SMS dated <t>, watermark stays at <w>` shows
  that the look-back found the message.
```

### 10.3 REQ-MODERNIZATION-020, two dated notes (C-11, C-12)

`<date>` is the date of the change record.

#### C-11 REQ (after the Description's sentence on the two duplicates; U-084)

old:
```text
(AC-10), and the one after Android's own app backup when the platform changed a row (AC-19).
```
new:
```text
(AC-10), and the one after Android's own app backup when the platform changed a row (AC-19).

> **Note (<date>): overlapping operations (rulings 89, 119, 139, 146, 150, 153, 155 and 162).** Besides the two duplicates named above, these are accepted, once per SMS and run: an SMS that two backups running at the same time have both selected; and a restored SMS when a first restore on a phone without a watermark was cut off before it raised the watermark. AC-15 describes a Reset while no backup is running; a backup that is running may still store a watermark afterwards. In AC-21, rows above the watermark that are already recorded, and further rows the provider returns while such an entry is known to the run, are not counted: the app stops reading when its per-run limit is filled. No row dated W or more below the watermark is requested. When a restore or another backup raises the watermark while a backup is choosing its SMS, the late-visible SMS are uploaded first, then those above the raise, then the others, oldest first. AC-6's date order holds within each of these groups and not between them, nor, with a per-run limit, between that run and the next. An SMS that has to wait, for a place of the per-run limit or because the upload stops, can be left without a backup if a restore, another backup or that run itself puts the watermark six hours or more above it before the next backup; to that extent AC-9 and AC-11 do not hold beside such a raise. No SMS is ever recorded as backed up because of it.
```

#### C-12 REQ (under "Completeness of the SMS backup"; U-082, H-1)

old:
```text
### Completeness of the SMS backup

```
new:
```text
### Completeness of the SMS backup

> **Note (<date>): a query that gets no answer (rulings 92 and 132; story U-082).** A backup whose look-back query got no answer from the phone takes no SMS, leaves the SMS watermark, backs up MMS and the call log and ends without an error. In AC-1 ("the first backup that completes without error after it became visible uploads it"), AC-4 and AC-14 "the first backup" is the first one whose SMS queries were answered. In AC-18 "the first backup after the upgrade" is the first one whose seeding query was answered. The backup whose seeding failed may already have raised the watermark. So an SMS that becomes visible before the backup that seeds, and is dated at or below the watermark of that backup, counts as backed up and can be missed, also when its date is above the old watermark; this is accepted. A Skip that cannot read the phone's SMS fails and changes nothing.

```
### 10.4 Sentences for the story's Implementation Notes

**New, in front of all other notes** (replaces the text "For the owner, in short" of 2026-12-23; the last three paragraphs are those of Amendment A8):

> **For the owner, in short.** With your settings (no limit per backup) the new code misses an SMS that today's code would have saved only if all this meets: a restore, or a second backup, writes in the very moments in which a backup picks its SMS; one of the backups is then cut off within its first few uploads, or the SMS appears on the phone late while another backup starts; and the SMS is dated six hours or more before one that was backed up or restored ahead of it. Without a restore this concerns only SMS that the phone itself held back for about six hours or more, or, more rarely still, one of two SMS with exactly the same time.
> Today's code loses SMS in the same situations, and more often: in 1,139,417 cases in a model on a computer, built to provoke losses, the new code did worse in 506 and better in 90,606. That is no forecast for your phone. A missed SMS stays on the phone, but nothing tells you that it is not in the backup.
> **What to do: back up before you restore.** Switch auto backup off; press Backup and wait until the screen says "Done"; restore; switch auto backup on again. Then no SMS that this backup could read is still waiting for the restore to pass over it. Do it when no automatic backup is due, some time after the last one.
> **What you cannot see.** (1) What the backup did: after every successful backup the screen says "There were no items to backup", also when messages were uploaded. That line is wrong at present (BUG-045). A backup that could not read the phone's SMS ends as "Done" too. Only the mailbox shows what arrived. (2) An automatic backup that was already running when you switched auto backup off: it goes on to its end, normally within seconds to minutes, a first backup much longer, and the screen neither shows it nor stops it. (3) A backup that another app starts: it runs although auto backup is off, if you have switched on "3rd party integration".
> **The worst case.** Your Backup, or the restore, runs beside such an unseen backup. Then a message can land in the mailbox twice or, very rarely, be missed as described above. Once "backups wait for one another" is built (the next planned change), your Backup waits for the one that is running; a restore still does not.
> **If you think an SMS is missing,** press "Reset" while no backup runs, and mind the unseen ones here too: switch auto backup off and wait a while first, because a backup that is still running takes away part of the Reset's effect. The next backup then saves everything on the phone once more. That puts a second copy of every message into the mailbox, MMS and calls included if you back them up, and can take hours; a later restore is not harmed by it.

*What that rests on:* the switch-off: story U-083, its QA (Q-2), and the orchestrator's note of 2026-12-24 in the story. "Done" and the line about no items: BUG-045, seen on a virtual device on 2026-12-23; ruling 92 for the backup that could not read. The missed SMS beside a restore: 2.5, kind B, and C together with D. The other app: `BackupBroadcastReceiver` asks only for the setting `third_party_integration`, off by default, and U-083's rule covers `INCOMING` and `REGULAR` only (read). The Reset: the story's "Changed on purpose". The waiting: story U-086's file (B-1, B-4), not built yet.

**Replaces the words "eight corrections of design D14 and a dated note on REQ-MODERNIZATION-020 (the plan's sections 10.2 and 10.3)" in the note on hand-overs after the commit:**

> ten corrections of design D14 and two dated notes on REQ-MODERNIZATION-020, story U-082's two corrections H-1 and H-2 among them (the plan's sections 10.1 to 10.3)

**Replaces the bullet "What stays possible after this story" of the note on ruling 139:**

> **What stays possible after this story.** With a per-run limit (the default is none), an SMS that has to wait because other SMS took the places of the limit is lost if a restore raises the watermark by six hours or more past it before the next backup, or if the running backup itself uploads an SMS six hours or more above it (the accepted limit of the look-back, ruling 91). Without a limit the same can happen to SMS that are left when an upload stops. Two backups that run at the same time can each
> upload an SMS that both had already chosen. A restored SMS is no longer uploaded when a restore overlaps a backup that looks back. What is lost that today's code keeps: see the note on rulings 145 to 162.

**Replaces the note on ruling 143:**

> **The loss the depth check found is cured (rulings 143, 146 and 150; the plan's Amendments A2 and A3).** The plan's first text would have lost an SMS that today's code uploads (a per-run limit; restored rows arriving during the window query). Now a running backup hears of every entry written to the record while it chooses its SMS, also of one that is pruned at once, and if the watermark is raised meanwhile it takes and uploads first the SMS today's code would have taken. The cases the gates named are fixed cases of the plan, and
> six of them are tests.

**Replaces the note on ruling 145:**

> **Rulings 145, 146, 150, 151, 153, 155, 157 and 162: what is lost that today's code keeps.** An absolute bound cannot be met (ruling 150), and the selection rule is frozen (ruling 153). The planner compared today's code and the new code in 2,280,000 orders of events without a Reset, with the real fetch, preference, query, record and cursor classes. They were built to provoke losses; their numbers are not probabilities. *Without a per-run limit (the default):* 407 of 1,139,417 lose more and 99 another SMS, 90,606 lose fewer. *With a limit:* 1,912 of 1,140,583 lose more and 162 another SMS, 81,374 lose fewer. The root is one: where today's code uploads an old SMS once more,
> the new code has already uploaded a newer one, and the watermark stands higher. This begins, in all but a few of the orders, with a restore or **another backup** that writes within the milliseconds in which a backup chooses its SMS. The SMS is then lost in one of four ways, always because it lies six hours or more below the watermark. (A) Only with a limit: the other operation writes in the microseconds in which today's backup reads the watermark and the record at its start. (B) The upload ends early: the connection breaks, Android stops the backup, or its process dies.
> (C) The SMS becomes visible after a backup has asked; with a limit, or without one if (B) or (D) comes in addition. (D) Another backup chooses its SMS while this one is choosing or uploading, or after it while a restore is still at work; with a limit, or without one if (B) or (C) comes in addition. **Without a limit and without a Reset nothing is lost that today's code keeps if no upload ends early and no SMS becomes visible after a backup has asked** (0 of 526,441 orders, whatever other backups did).
>
> **Two backups can overlap without the owner doing anything:** with auto backup on, a scheduled one beside one triggered by a message, and either beside one that another app starts, because each has its own name in WorkManager and nothing keeps them apart (BUG-032, item 2). A restore runs only when the owner starts it; without one, an SMS was lost only if it had become visible late, or if another backup uploaded an SMS with exactly the same date while a backup was choosing (the latter only with a limit, or if an upload ended early). An early end is not only a failure: a further message can replace a backup that is uploading, if that backup began about a quarter of an hour late. The next story, "backups wait for one another" (ruling 157), leaves only the cases beside a restore.

**SC-7, for QA:**

> **For QA: the table "Changed on purpose" is read with four additions (the plan's SC-7 and SC-9).** (a) A Reset between the forward query and the last reading of the record behaves as the first row: recorded SMS are no longer uploaded again (`resetDuringTheForwardQuery`). (b) In the one backup that seeds after an upgrade, a Reset during the seeding is followed by the seed's write, so the next backup does not repeat the last six hours. (c) If
> the running backup uploads only late SMS after the Reset, the watermark is the date of the last of them; the next backup repeats the SMS above that date and those of the six hours below it. In these three nothing is lost. (d) After a Reset in the middle of a backup, today's code often uploads every SMS on the phone again, and so also catches SMS that would otherwise be missed: one that becomes visible at that moment, one already out of reach, or one that was still waiting (because of a per-run limit, or because the next backup counts it as backed up). The new code can miss such an SMS (ruling 149). With a per-run limit it can also back up an SMS one backup later than today; if a restore raises the watermark by six hours or more past that SMS before then, it is lost.

**Half a sentence for the words "new methods" (IC-1 and the table "Affected Code"):**

> In `DataTypePreferences` new methods stand beside the old ones, and five existing methods that add to the record now prune it through a new private method that first tells the running backups; their signatures and the values they store are unchanged.

**Planned size after Amendment A7:** 32 edits in seven files, 22 tests (17 failing first, 5 guards), 20 injections, eight re-runs, 33 Gradle runs in two sessions (4 and 29); 1017 tests at the end.

### 10.5 Brief for a later story: a waiting SMS is never put out of reach (the root cure)

**The root.** One stored date, the SMS watermark, does two jobs: how far the *backup* has come, and the newest date *anybody* has written, a restore included. Whatever raises it can leave an SMS behind that a backup has not taken, and later backups look only six hours down. Every kind of 2.5 is a case of that; rules for who goes first only choose which SMS it hits.

**What changes.** A second stored date, "settled up to here": every SMS visible at or below it has been uploaded, rejected, skipped or seeded. Only a backup moves it, up to just below the oldest SMS it leaves waiting; Skip sets it, a Reset removes it, a restore never touches it. The queries start from it, and the look-back of six hours is measured from it. The watermark stays for the display ("last sync"). `chooseBesideARaise` and the raise in `RestoreWorker` lose their purpose.

| Question | Full form (settled date) | Cheap form (date of the oldest SMS a run left waiting) |
|---|---|---|
| Storage | One more `long`. The record must keep **everything** above the settled date, also what a restore writes: thousands of entries after a large restore. As one string preference it is rewritten at every upload, so it needs a file or a small database. It shrinks again as soon as a complete backup leaves nothing waiting; it stays large only if every backup leaves something, for example with a small limit | One more `long`, normally absent. The record is pruned only below it while it is set, otherwise as today |
| Protects | Every visible SMS, also one no backup has seen yet | Only SMS a run has already *seen* |
| Kinds of 2.5 | A, B and D cannot occur, because nobody else's write moves the start of the query. Of C: an SMS above the settled date is found whatever the watermark says; one at or below it is found within six hours | B and D once the run has stored the date **before** its first upload; A likewise, if the date is written when the run chooses. Of C nothing |
| Two backups at once | The date moves under the record's lock and only upwards, and never past an SMS the other run has chosen and not yet uploaded. With 10.6 built, only one run moves it | Also: a run must not clear a date that another one has set |
| Reset (SC-9), item 14 | A restore without a settled date leaves the phone in its first run, so its own SMS are uploaded; item 14 ends | Unchanged |
| Missing value (first start after the update) | The watermark counts, as today | The same |

The table is reasoning from the code; nothing of it has been built or run.

**Not cured by either:** an SMS that becomes visible more than six hours below the settled date. **Ruling 91's accepted limit** becomes narrower: it falls away for SMS that were visible and waiting, and stays for SMS that become visible late.

**The duplicate rule must hold without a gap:** an SMS between the queries' start and the watermark is uploaded again unless its entry is still there. So the date and the pruning go into one commit. What happens when the record is cut or lost is question (e).

**Texts that change** (completed from the contract gate). *REQ-MODERNIZATION-020:* Description; the terms "Watermark" and "Late-visible message"; AC-1, AC-3 to AC-6; AC-9 to AC-11 (one stored value more; their restriction in the note of 10.3 could go); AC-12 to AC-18; AC-21 to AC-23; "Why W is 6 hours"; the note of 10.3. AC-19: record and date must travel to a new phone together; its unit test changes if the record becomes a file or a database. *DES-MODERNIZATION-014:* D14, row A5 (line 251) and lines 89 to 91; a design of its own if a database is chosen. *The backup descriptor:* to be checked, probably unchanged, since it only excludes files.
*Tests:* U-070's test of the pruning by a restore, and this story's tests of `chooseBesideARaise`, change on purpose. No contract speaks of the watermark.

**The owner decides:** (a) whether the cases left after U-084 and 10.6 are worth a story at all, when a backup before each restore already closes most of them (10.4); (b) full or cheap form, that is whether an SMS that arrived after the last backup must also survive a restore; (c) what "last sync" shows; (d) whether a phone that restores first then uploads its own SMS; (e) what a cut or lost record does: *lowering* the date uploads perhaps thousands of SMS again, *raising* it passes over every SMS that waits. The requirement says "a duplicate is preferred to a lost message", which speaks for lowering. *My advice:* first 10.6 and U-085, then decide on (a) again, because with auto backup off during a restore, and no automatic backup still running from before (2.5), little is left for the default settings. If it is built, the full form; the cheap form only if storage must not change. Size: one story of two to three sessions, with a requirement change first.

### 10.6 Brief for the next story: backups wait for one another (ruling 157; BUG-032, item 2)

**Story U-086 is written from this brief, and its file governs** (A7): its bound decisions B-1 to B-4, its scope concerns (SC-4 on `SKIP` speaks against the brief), and the additions of U-083 and U-082 in its notes (a regular backup left running after the switch-off; a test from the switch to the event; two tests of the start rule with a schedule of "Never"; BUG-035, item 2). For it from this plan: of this story's 22 tests still only the two named below start a second backup inside the first; `lookDuringAWrite_…`, `forwardQueryThrows_…` and U-082's `UpgradeSeedLockTest` start none and do not hang. This story's hearing must still be shown when they are rewritten: M-G11, M-G12 and M-G14 again.

**What changes.** One process-wide lock around a whole backup run, so that at most one backup reads, chooses and uploads at a time. `service/BackupWorker.kt`, `doWork()`: a `kotlinx.coroutines` `Mutex` held by the process (all workers run in the app's process), taken once around everything from `mailTransportFactory.create()` to the result, `SKIP` included. That is before the first reading of the watermark, the record, the limit or the account. After the foreground request, so that a waiting manual backup has its notification; and the check of U-083 (auto backup off) comes, or comes again, **after** the wait.
Not further in: after a refused login `handleAuthError` fetches and uploads a second time, still inside the same run, and a `Mutex` cannot be entered twice. `BackupTriggerWorker` does not take it. No change to the scheduler or to stored data. **Inside the `try` of `doWork()`:** a cancelled wait throws a `CancellationException`, and the broad `catch` there passes it on through `rethrowIfCancelled` (U-074), so that it is not reported as a failure. Waiting runs go in order of arrival, as `Mutex` serves them (ruling 162, as advice).

| Must not break | How |
|---|---|
| Unique names and policies (CNTR-MODERNIZATION-004 v5, INV-1) | Untouched. *Not one chain of work:* periodic work cannot join one |
| No backup gives up because another is busy | It waits. A run that ended instead would drop an SMS that arrived after the busy one had asked, until the next message or schedule. |
| Cancellation | `Mutex.lock()` is a suspension: a waiting run that is cancelled or replaced leaves at once, having read nothing, and blocks no thread |
| Android's time limit for ordinary jobs (about ten minutes, general knowledge, to be checked) | Waiting uses it up. A stopped waiter goes back to `ENQUEUED` and starts again; since U-081 a stop alone never ends it. **The price:** each such stop counts as a run attempt, and after four the first real mail failure of one-time work gets no retry. Waiting also uses up the app's quota of run time. Behind a first backup of some hours an automatic one would start, wait and be stopped several times (general knowledge of Android, not tested). *Cheaper there:* an automatic run that finds the lock taken leaves a **stored** mark and ends, and the holder looks once more before it lets go |
| A blocked upload | The lock is released only when the run has really returned, also after a cancel. That closes the exception of 2.5 (a stopped run that still stores one upload); the price is the wait. 30 s to connect and 120 s to read (`RemoteStore`) hold for each call, and nothing in the code limits a *write* into a dead connection, so the lock can be held for many minutes (general knowledge, not tested). The token refresh, the calendar, the contacts and the provider also block inside it |
| A manual backup | Keeps its foreground notification, and the screen should say that it waits |

**Existing tests would hang.** Five places start a second backup inside the first on the same thread; the inner one would wait for ever: `overlap_secondBackupInsideTheFirst_…` (`LateVisibleSmsOverlapAndGuardsTest.kt:107` and `:123`, two places), `overlappingUpgradeSeeding_lateSmsUploaded` (`SmsProviderFaultsTest.kt`, U-082), and in this story's `SmsRecordOverlapTest.kt` `otherBackupsUploadAndPrune_newSmsUploaded` and `twoBackupsChooseAtOnce_bothHear`. They are rewritten on purpose: they expect the second to wait, or, where they guard the record's lock and the hearing, they start below the lock, at the fetch. The hearing stays needed, because a restore still overlaps. Every test gets a time limit or a `Mutex` of its own, so that one that hangs does not hold the lock for the rest.

**The change record for CNTR-MODERNIZATION-004 (v6, additive).** (1) New rule: at most one backup reads, chooses and uploads at a time in the process; the others wait, in order of arrival; a restore is not included. (2) **Rule 4b:** a run that waits already counts as running, and an automatic backup that is running "MUST NOT be stopped by the switch"; the check after the wait would end it. The story decides, and the contract says which; *advice:* a run still waiting for its turn counts as one that starts while auto backup is off, and ends with success without reading. (3) Stops while waiting count towards the limit of four. (4) "Immediate" (`scheduleImmediate`, `scheduleManual`, and CNTR-MODERNIZATION-005) means the enqueueing, not the start of the upload. The clause of 10.3 on "an SMS that two backups running at the same time have both selected" then describes no case any more and goes, by change record.

**What it removes and what it leaves** (the same generator, the backups one after another, 640,000 orders):

| | No limit: more / another | Limit: more / another |
|---|---|---|
| Without a restore | **0 / 0** of 99,738 | **0 / 0** of 100,262 |
| Beside a restore | 45 / 17 of 219,770 | 173 / 80 of 220,230 |

**Equal dates (B-7) are covered:** 0 / 0 of 200,000 further orders without a restore, 159,583 of them with equal dates; the plan review has 0 of 500,000 in its own model. In one order of its 1,000,000 a late SMS was lost because the second backup began later (O-E4); two of mine beside a restore are of that sort (S25). It removes "another backup" as the cause of A, B and C, the overlapping half of D, and the duplicates of two backups that chose the same SMS. It leaves what a restore causes: A, B, C, **and D one after the other**, because the second backup still chooses beside the same restore. I see no new way in which it loses an SMS; but it can delay one, and one that waits longer can be passed by a restore.

**What a test would show** (red today unless noted): a second worker started while the first is blocked in an upload asks the provider nothing until the first has ended, and an SMS both would have chosen is uploaded once; a waiting run that is cancelled ends without a query; a run that fails, is stopped or repeats after a refused login frees the lock (guards).

**To decide.** *(a) Does a restore take the same lock?* Appendix row 119 does not state the reason; the story does ("Assessed and not chosen", item 8): "One of the two would have to wait or give up. A restore can run for hours, and a first backup too. A backup that asks for a retry instead would run into the retry cap of story U-081. It would also need a rule in the scheduler contract. It can still be decided with BUG-032, item 2." The first reason still holds for a lock that waits: either side could wait for hours. The one about the retry cap does not, since a waiting run asks for no retry. And the lock would not save SMS that wait: a restore that raises the watermark by six hours passes them beside a backup or after it; only 10.5 cures that. *Advice (ruling 162), to be decided with the story: no.* Auto backup off during a restore does the same, except for a backup started by hand or by another app, and for an automatic one that was already running at the switch-off (U-083); and what helps the SMS that wait is a backup before the restore, which the restore screen could offer. *(b)* The words a waiting manual backup shows; the worker needs a progress value for it. *(c)* A manual backup ahead of automatic ones that wait: *advice (ruling 162): no, order of arrival.* *(d) For whoever touches the choice again:* counting an SMS dated exactly at the raise as "above" cures B-7 without a restore, but beside one the restored SMS that raised the watermark then takes a place. In 440,000 orders beside a restore the losses against today go from 286 / 46 to 683 / 725 with a limit, and from 101 / 17 to 89 / 56 without. It would lose elsewhere.

## 11. Files, Sessions, Hand-over, Constraints

**For the orchestrator's commit** (the developer commits nothing): `$SEVEN`, the new test file; `$W/implementation-log.md`; `$E/tools/` (2); `$E/I0-{start,gate,junit-totals,jacoco-packages,classes}.txt`, `I1-red`, `I2-part1`, `I3-checks`, `I3-suite`, `I6-{gate,junit-totals,jacoco-packages,classes,final-checks}`; `$ML`; `$E/mutations/` (28, plus one per repeat).
Not in it: `sdlc/.skill-context.json`, and what the framework's hooks write into the story's front matter and the sprint plan, unless the orchestrator wants it.

**After the commit** (`END` = that commit; 4.0 first; orchestrator or QA):
```bash
git diff --name-status $START $END -- app/src/test        # one line, A
git diff --name-only $START $END -- app/src/main          # the seven files
git diff --name-only $START $END -- build.gradle app/build.gradle k9mail-vendored settings.gradle gradle sdlc/artifacts/design sdlc/artifacts/requirements   # nothing
git grep -h "@Test" $END -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"     # C0 + 22 = 1017
git grep -n "setMaxSyncedDate(DataType.SMS" $END -- app/src/main                                  # one line, BackupWorker.kt
for l in '        val confirmedMaxDate: Long = transport.appendMessages(folder, result)' '                    if (cursor.type == DataType.SMS) {' '                if (type == DataType.SMS) {'; do git show $END:$MS/service/BackupWorker.kt | grep -c -x -F -- "$l"; done   # 1 1 1
for l in '            preferences.dataTypePreferences.recordRestoredSms(values)' '            val uri = ctx.contentResolver.insert(Consts.SMS_PROVIDER, values)'; do git show $END:$MS/service/RestoreWorker.kt | grep -c -x -F -- "$l"; done   # 1 1
```
Then the change record (10.1 to 10.3) and the story's texts (10.4).

### 11.1 Two developer sessions

| Session | Steps | Gradle runs | Ends with |
|---------|-------|-------------|-----------|
| **1** | I0 to I4 | 4 | the fix in the tree, the whole suite green, the pristine copies and the mutation log's header made. It **always** ends there |
| **2**, a fresh one | I5 and I6 | 29 | the end gate and the finished log |

A session that has to stop earlier (a stop row, or it knows part of its own work only from a summary because its context was shortened) stops at a safe point: after I0, I1, I2, I3 or I4, or after a finished injection (its `- verdict:` line is written). **Never while Gradle runs, never between `APPLYING` and `- restored:`.** The best place to divide session 2 is after M-G20: the eight re-runs and I6 (9 runs) are then a third session.

*What the implementation log holds at any time,* section "Hand-over", brought up to date after every finished step:

| Item | Value |
|------|-------|
| Last finished step; next step | `I…` or an injection's id; what comes next |
| The plan's blob the session worked from | `git hash-object $W/plan.md` |
| `START`; `C0`, `T0`, `S0`; the missed lines of the five classes | from I0 |
| State of the tree | what `u84 text … <mode>` prints; "no injection applied" |
| Repeats (`r2`) and rows of section 7 that fired | each with its step, or "none" |
| Gradle runs so far; `refusal=none` after each | number |

*What the next session runs first,* after block 4.0, by the last finished step; `$START` must be the log's, and `git log --oneline $START..HEAD -- app k9mail-vendored build.gradle settings.gradle gradle` must print nothing (D13):

| Stopped after | Command | Must print | Next step |
|---------------|---------|------------|-----------|
| I0 | `u84 text $W/plan.md start \| tail -n 1` | `RESULT mode=start mismatches=0` | I1 |
| I1 | `u84 text $W/plan.md red \| tail -n 1` | `RESULT mode=red mismatches=0` | I2 |
| I2 | `u84 text $W/plan.md part1 \| tail -n 1` | `RESULT mode=part1 mismatches=0` | I3 |
| I3 | `u84 text $W/plan.md fixed \| tail -n 1`; `tail -n 2 $E/I3-suite.txt` | `RESULT mode=fixed mismatches=0`; the totals of I3 (without them the suite run of I3 is still to do) | I4 |
| I4, or an injection | the resume check of I5 | `resume-ok` with equal numbers, `mismatches=0`, `next=<id>` | that id; at `next=none: go to I6` step I6 |

Another result: D8; nothing is repaired by hand. If the work folder is lost before I4, make it, `$L` and `$WORK/pristine` again (`mkdir -p "$L" "$WORK/pristine"`) and write `start.txt` from the log.

**Constraints.** No external `diff` or `cmp`, no `unzip` or `zipinfo`. No adb, no device. Gradle one run at a time, never with `--refresh-dependencies` or `--write-verification-metadata`; a refusal ends the session (D12). No commit, stash, reset, checkout or restore by Git. No change to an existing test, a build file, the verification file or a floor. No change under `sdlc/artifacts/design` or `sdlc/artifacts/requirements` (10.1). No `@Ignore`. No e-mail address, host
name, user name or profile path in a repository file; raw logs stay in `$WORK`. Scratch work outside the repository behind a guard (ruling 116). Stop and report when a tool disappears or a process is killed.

## 11a. Runtime Claims of the Implementation Log

The framework's checklist (`knowledge/checklists/live-verification-checklist.md` of the plugin) asks for a probe, or a true reason, for every claim that no reading can settle, and it rejects a probe that could not fail. **The log makes these eleven claims and no others.** Each has a probe that is seen failing; **no escape-hatch entry is planned.** A claim says what its probe observes: one order of events, forced.

| # | Claim | Probe: tests | Seen failing |
|---|-------|--------------|--------------|
| C1 | If another thread commits a higher SMS watermark after a restore has read it for its raise, the higher value stays | `restoreRaise_overlappingBackup` (two threads) | I1; M-G1 |
| C2 | A Reset or a restore that another thread begins after a backup has read the watermark has to wait until the backup has read the marker and the record too; the late SMS is uploaded and no recorded one again | `resetBetweenWatermarkAndRecord`, `restorePrunes_betweenWatermarkAndRecord_lateSmsUploaded` (two threads) | I1; M-G9 |
| C3 | A Reset at the window query or at the forward query of a backup: this backup uploads the late and the new SMS once each and nothing else, the next one the two others | `resetBetweenTheQueries`, `resetDuringTheForwardQuery` | I1; M-G2, M-G3 |
| C4 | A restore at the window or the forward query of a backup with limit 2 that raises the watermark and prunes the record: over this and the next backup the late SMS is uploaded once, no old and no restored one. In the first backup after an upgrade, at the seed query: nothing is uploaded | `restorePrunes_duringForwardQuery_…`, `…duringWindowQuery_…`, `upgradeSeeding_…` | I1; M-G3, M-G4 (the first two), M-G10 (the last) |
| C5 | A backup that is choosing knows every entry written meanwhile, by each of the five writing methods, also one that is pruned at once; two backups choosing at the same time both do | `everyWayIntoTheRecord_isHeard`, `restoredRowPrunedAtOnce_…`, `otherBackupsUploadAndPrune_…`, `twoBackupsChooseAtOnce_bothHear` | I1; M-G10, M-G11, M-G12, M-G14 |
| C6 | A look at these entries that begins while another thread is writing one, and holds the record's lock, waits for it and then has the entry | `lookDuringAWrite_waitsForItsEntry` (two threads) | M-G20, and only M-G20, shows the lock. (I1 fails because the methods do not exist) |
| C7 | A backup is told only while it chooses: the list is empty after a first run, a look-back, an exception from either query and a failed window query | `selectionEndsWithTheFetch_alsoWhenItFails` | M-G13. (I1 fails because there is no list) |
| C8 | When a restore raises the watermark while a backup chooses: with a limit of 2 the SMS above the raise is uploaded first and then the oldest of the others; without a limit the SMS above the raise is uploaded first, and when the upload stops after it, the next backup uploads the other one. In the two orders of the other guards (limit 1) the older SMS is not passed over | `raiseDuringWindowQuery_…`, `uploadStops_…`, `recordedRowAboveARaise_…`, `raiseDuringTheSeedQuery_…` | I1 (the first); M-G15, M-G16, M-G17, M-G18 |
| C9 | Recorded rows above the watermark take no place of the per-run limit, also when two rows share one entry or a restore adds them during the window query; with a limit of 1 a backup uploads one SMS | `limitOne_twoRowsShareARecordedKey_…`, `restoredRowsAboveTheWatermark_…` | I1 (the first); M-G7, M-G8, M-G11 |
| C10 | After a late SMS the log says that the watermark stays, and at which date; for an SMS that advances it, an MMS and a call it is the line of before | `logLine_lateSms` | I1; M-G5, M-G6 |
| C11 | When the forward query fails with an exception the fetch does not tolerate, so that there is no forward cursor, the window cursor is closed | `forwardQueryThrows_windowCursorClosed` | M-G19 (green at the start: a guard) |

*One thread or two.* C3, C4, C5 and C8 let the other operation run on the same thread, from the provider's hook, between two queries. That is a true picture there: the backup holds no lock at that point, and the claim is about this one order. Where the backup is between two reads of the preferences, or a write is under way (C1, C2, C6), a lock decides, and there the other operation has a thread of its own and is seen `BLOCKED`, the state of a thread that waits for a `synchronized` block.

**Not claimed, so that nobody has to prove it** (the log repeats these lines):
- *One hold of the lock, not two,* in `beginSmsSelection` (three readings and the entry on the list) and in `raiseSmsWatermark` (comparison and write): read, not observed. With two holds one after the other the tests can pass, because the other thread gets the lock only by chance in between, and no test can force that moment without a hook in the production code. **The code review has to read these two methods for this, and so does whoever edits them later.**
- *That the five writing methods and the end of a selection hold the lock when they touch the list and the sets:* read (L12; one `synchronized` block each). For four of the five methods (all but Skip) U-070's `recordLock_twoThreadsWithSeparatePreferences_everyEntryIsKept` shows with two threads that no entry of the **stored** record is lost; it passes unedited in I2 and I3. For Skip, the list and the sets it is reading alone. The code review reads `tellSelectionsAndPrune`, its five callers and `close()`.
- *That no deadlock is possible* (2.2): read. There is one lock of the app; inside it stand no query, upload or suspension and no other lock of the app, and the preferences' own locks are always taken inside it.
- *Which SMS are lost or saved over all possible orders* (section 2.5: 2,280,000 orders, among them 1,139,417 without a limit; Amendment A6's 1,160,000 with equal dates). These figures come from **a model the planner ran outside the build,** with the production classes for the fetch, the preferences, the queries, the record and the cursors, and stand-ins for the worker's loop, the converter, the provider and the storage. They were not run again for Amendment A7, because no production text has changed, and the build does not repeat them. The log may cite them as that and as nothing else. They are no frequencies.
- *Two workers at once on WorkManager's own threads,* on a phone or in the test library: the tests force single orders. That WorkManager runs all workers in the app's process is recalled (L4).
- *An SMS that two backups have both chosen* is uploaded by each: stated in 2.5, not cured, not probed here (`overlap_secondBackupInsideTheFirst_…` of U-070 shows it).
- *How long an operation waits for the lock,* and what a query without `LIMIT` costs on a phone.
- *Process death and cancellation while a backup chooses:* the list is a static field, the fetch does not suspend: read.
- *The second way to C11's state,* a read error in the first pass over the window rows: it goes through the same `catch` with no forward cursor; read. Story U-085 edits that pass.
- *Anything on a device:* AC-13.

**Skeleton for the log** (`<…>` from the evidence, message lines without the test's name; nothing else is changed). A probe that did not behave as stated is a stop (D6, D7, D10, D10a) and is never rewritten as an escape hatch. In each entry the probe command is a function or script of the plan (3.3, 4.0), and `<suite>` is the `RESULT` line of `I3-suite`:

~~~markdown
## Runtime Claims

Eleven claims, each with a probe that was seen failing; no escape-hatch entry. Raw output stands in `evidence/` under the name of the run.

- **Claim:** If another thread commits a higher SMS watermark after a restore has read the watermark for its raise, the higher value stays.
  **Class:** concurrency/races
  **Probe design:** `RestoreWorker`'s insert loop over preferences that, when the raise has read the watermark, start a backup's commit on a second thread and go on only when that thread has ended or is `BLOCKED` at 50 looks in a row. It can fail: at the start commit and under M-G1 the watermark ends at the lower date.
  **Probe command + raw output:** `tests I1-red $NEW`: `<FAIL line>`; `tests I3-suite`: `<suite>`; `u084_inject.sh M-G1`: `<FAIL and RESULT line>`
  **Limits:** this one order. That comparison and write are one hold of the lock is read.
- **Claim:** A Reset or a restore that another thread begins after a backup has read the SMS watermark waits until the backup has read the marker and the record as well; the late SMS is uploaded, and no recorded one again.
  **Class:** concurrency/races
  **Probe design:** The whole worker over the same kind of preferences; the second thread runs a Reset, or a restore that raises the watermark by three hours and prunes. It can fail: at the start commit and under M-G9 (the lock taken away).
  **Probe command + raw output:** `<two FAIL lines of I1-red>`; `<suite>`; `<RESULT line of M-G9>`
  **Limits:** that the three readings and the entry on the list are one hold of the lock is read.
- **Claim:** After a Reset at the start of a backup's window query, or of its forward query, this backup uploads the late and the new SMS once each and nothing else; the next one uploads the two recorded SMS.
  **Class:** concurrency/races
  **Probe design:** The whole worker; the Reset runs from the provider's hook, where the backup holds no lock. It can fail: at the start commit, and under M-G2 and M-G3.
  **Probe command + raw output:** `<two FAIL lines of I1-red>`; `<suite>`; `<RESULT lines of M-G2, M-G3>`
  **Limits:** these two points. What else a Reset beside a backup changes is accepted by rulings 119 and 149.
- **Claim:** A restore at the window or the forward query of a backup with a per-run limit of 2, which raises the watermark by three hours and prunes the record, causes no second upload: over this and the next backup the late SMS is uploaded once, no old and no restored SMS. At the seed query of the first backup after an upgrade: nothing is uploaded.
  **Class:** concurrency/races
  **Probe design:** `BackupWorker` with `RestoreWorker`'s insert loop inside it, at the provider's hook. It can fail: at the start commit the late SMS is missing and two old ones are uploaded; under M-G3, M-G4 (a restored one is uploaded) and M-G10 (upgrade).
  **Probe command + raw output:** `<three FAIL lines of I1-red>`; `<suite>`; `<RESULT lines of M-G3, M-G4, M-G10>`
  **Limits:** these points in time.
- **Claim:** A backup that is choosing its SMS knows every entry written to the record meanwhile, by each of the five methods that write one, also an entry that is pruned at once; two backups that choose at the same time both do, and the end of one does not end the other's.
  **Class:** concurrency/races
  **Probe design:** At the window query the five methods write entries that do not stay, or a restore or other backups run; the backup must upload none of these SMS. It can fail: at the start commit, and under M-G10, M-G11, M-G12 (told after pruning) and M-G14.
  **Probe command + raw output:** `<four FAIL lines of I1-red>`; `<suite>`; `<RESULT lines of M-G10, M-G11, M-G12, M-G14>`
  **Limits:** the writes run between two queries, on the same thread. A write during a look is the next claim.
- **Claim:** A look at the known entries that begins while another write holds the record's lock waits for it and then has its entry.
  **Class:** concurrency/races
  **Probe design:** `lookDuringAWrite_waitsForItsEntry`: a restore's write-ahead entry is held at its reading of the watermark, inside the lock; a second thread looks, must be `BLOCKED` at 50 looks in a row or end, and must have seen one entry. It can fail: without the lock around the copy (M-G20) it has seen none.
  **Probe command + raw output:** `<suite>`; `<FAIL and RESULT line of M-G20>`. At the start commit it fails for another reason, the methods do not exist: `<FAIL line of I1-red>`
  **Limits:** this one order; that writers and the end of a selection hold the lock is read.
- **Claim:** A backup is told only while it chooses: afterwards it is off the list, also after an exception from the window or the forward query and after a failed window query.
  **Class:** other: resource
  **Probe design:** The fetch itself, with the list read by reflection during and after it. It can fail: under M-G13 the list is not empty after the first run.
  **Probe command + raw output:** `<suite>`; `<FAIL and RESULT line of M-G13>`. At the start commit there is no list: `<FAIL line of I1-red>`
- **Claim:** If a restore raises the watermark while a backup chooses, then with a limit of 2 the SMS above the raise is uploaded first and then the oldest of the others; without a limit the SMS above the raise is uploaded first, and when the upload stops after it, the next backup uploads the other one; and in two orders with a limit of 1 (a recorded row above the raise; the first backup after an upgrade) the older SMS is not passed over.
  **Class:** concurrency/races
  **Probe design:** Whole backups with a restore at the window or seed query, one with an upload that stops after one SMS. The first can fail at the start commit; the three guards fail under M-G16, M-G17 and M-G18, two of the four under M-G15.
  **Probe command + raw output:** `<FAIL line of raiseDuringWindowQuery in I1-red>`; `<suite>`; `<RESULT lines of M-G15 to M-G18>`
  **Limits:** four orders. Without a limit there is one other SMS, so no order among several others is shown. Which SMS are lost or saved over all orders is not claimed (plan 2.5: a model outside the build).
- **Claim:** Recorded rows above the watermark take no place of the per-run limit, also when two rows share one entry or a restore adds them during the window query; with a limit of 1 a backup uploads one SMS.
  **Class:** other: selection against the provider's rows
  **Probe design:** Four backups with a limit of 1 over two rejected rows with one key and two later SMS; and a backup with a limit of 2 beside a restore of two rows. It can fail: at the start commit the four backups upload nothing; under M-G7, M-G8 (no stop at the limit) and M-G11.
  **Probe command + raw output:** `<FAIL line of limitOne in I1-red>`; `<suite>`; `<RESULT lines of M-G7, M-G8, M-G11>`
- **Claim:** After the upload of a late SMS the log says "append confirmed for SMS dated <t>, watermark stays at <w>"; after an SMS that advances the watermark, an MMS and a call it says "watermark advanced for …", as before.
  **Class:** other: log output
  **Probe design:** One backup with one of each; all lines about the watermark, in order. It can fail: at the start commit, and under M-G5 and M-G6.
  **Probe command + raw output:** `<FAIL line of I1-red>`; `<suite>`; `<RESULT lines of M-G5, M-G6>`
- **Claim:** When the forward query fails with an exception the fetch does not tolerate, so that there is no forward cursor yet, the window cursor is closed.
  **Class:** other: resource
  **Probe design:** The fetch over a provider that answers the window query and throws at the forward query. A guard: it passes at the start commit. It can fail: under M-G19.
  **Probe command + raw output:** `<suite>`; `<FAIL and RESULT line of M-G19>`

**Not claimed:** <the ten lines of plan 11a>
~~~

## 12. Contracts and Quality Attributes

**Contracts.** No port, scheduler, preference key, stored format or signature used from outside changes, so `integration_contracts: []` is right and no `CNTR-*` is needed. **Integration points:** `BackupItemsFetcher.getItemsForDataType` (called by `BulkFetcher`) reaches the new reading and the query with a watermark;
`RestoreWorker.insertSmsValues` reaches the raise. Both are wired here, none is left to another story. **REQ-MODERNIZATION-020:** AC-1 and AC-16 now also hold with a restore during a limited backup; AC-12, 17, 18, 20 and 22 kept; AC-15 for a Reset while no backup runs; of AC-21 the evidence clause (no row at or beyond W is requested), while in item 10's state more rows *above* the watermark can be returned: note in 10.3. The restore's watermark update keeps value and condition. No approved requirement has `type: standard`. DES-MODERNIZATION-014: 10.2.

| Characteristic (ISO/IEC 25010) | Finding |
|--------------------------------|---------|
| Functional suitability | Ten overlap defects (four of them can lose an SMS under a per-run limit) and one permanent stall removed; each has a failing test. U-082's closed cursors stay closed (guard, M-G19). Against today: four rare kinds in which an SMS is lost that is kept now (2.5, A to D; SC-10, SC-11) |
| Performance efficiency | No added query. One query without `LIMIT` in a rare state. The lock is held for a read, never over a query |
| Compatibility | Preference keys, record format unchanged; an older build can read what this one writes |
| Usability | No screen changes. A Reset during a running backup has the outcome the story states |
| Reliability | One run works from one state. What can still go wrong is named (2.5, SC-9 to SC-11, section 10) |
| Security | The new line and the comments carry dates only; no new stored data |
| Maintainability | One method through which the record grows; a subscription that cannot be left open. About 80 lines more than A1 in two files, the price of the bound. The invariant "forward rows only if all late rows" is stated at the place that keeps it; the reason for each reading is in the method's comment |
| Portability | Only API available at the minimum level 24 |

## 13. Self-Test of the Plan's Commands (ruling 73)

Run in Git Bash on this machine, in the planner's scratch folder outside the repository, behind the guard of ruling 116. **S1 to S32 belong to iteration 1 and Amendments A1 to A6 (old tools, 20 tests, 18 injections, the predicted start text); S33 to S43 to Amendment A7, S44 and S45 to Amendment A8.** For S1 to S32 the scratch repository holds `git archive HEAD`, U-081's edits and new files, U-082's by its own tool, and U-083's edit of `BW`, cloned with `core.autocrlf=true` (production files CRLF).

| # | Command as it stands in the plan | Input | Expected | Observed |
|---|----------------------------------|-------|----------|----------|
| S1 | (A3 again) the extraction of I0 step 1, `git hash-object --no-filters`, `bash -n` | this plan | two paths; the blobs of 3.3; `syntax-exit=0` | as expected |
| S2 | (A3 again) `u84 text … start`, `part1`, `fixed` | the right state; another state | `mismatches=0`, exit 0; otherwise every mismatch listed, exit 1 | as expected  |
| S3 | (A3 again) `u84 files`; `u84 apply … 1`, `… 2` | the start state; a second time; part 2 before part 1; from another folder | `ok` and the blobs of section 3, CRLF kept; refused, nothing written (four cases) | as expected |
| S4 | (A3 again) numstat, porcelain, comment filter, the greps and counts of I0, I3, I6 | the fixed tree | section 3; seven ` M`, one `??`; nothing before `mail-non-comment-end`; `1` for each AC-9 line; one line for IC-2; 917 → 937 tests | as expected |
| S5 | (A3 again) Compile: the Java files with `javac --release 17 -Werror -Xlint:unchecked`, also under each injection; F-1 with Kotlin 2.3.21 and 2.4.21 | real: API 36 (F-1 also 37), WorkManager and its test library 2.9.1, Robolectric 4.15.1, Truth 1.4.4, JUnit 4.13.2; stand-ins: the harness and the app classes F-1 calls. The two changed Kotlin functions: with stand-ins | no error | no error; one warning, "no cast needed", as the same line gives in the existing tests |
| S6 | (A3 again) The 20 tests by simulation ("Not verified", 1) | start; after part 1; fixed | 16 red with the labels of 5.1 and the four guards green; 1; 0 | as expected. On the text of A2 three of the 20 fail: the two new guards and the changed `raiseDuringWindowQuery_…` |
| S7 | (A3 again) Existing tests in the simulation | start; fixed | green | 16 of U-082's 17 (`realBinaryNewestDate_skip` needs the real database), 6 of `LateVisibleSmsOverlapAndGuardsTest`, 25 of `LateVisibleSmsBackupTest` and `…SkipResetRestoreTest`: green on both |
| S8 | (A3 again) `u084_inject.sh` for all 26 ids | a stand-in `gradlew` that runs the simulation; the rest of U-070's 49 cases replayed from its records | `matches`, exit 0, one entry, one `restored`, one evidence file each | as expected for 25. **M-L8a: 19 instead of 6,** because of the stand-in converter; the script stopped as it should. The same mutation on the start text and on the fixed text gives the same failing set, so this story does not change its effect |
| S9 | `u084_inject.sh` before I4; an unknown id; a damaged file; `WORK` unset | - | refused, nothing done | as expected |
| S10 | the script killed during Gradle; the next id; `resume`; `restore` twice | M-G3 | entry open; refused; `STOP: the tree is not the fixed one`; `restored`; refused | as expected |
| S11 | the same, and the work folder lost; `git cat-file --filters --path=<file> <blob> > <file>` | M-G1 | `resume` stops; after `cat-file`: `resume-ok applied=2 restored=1`; `restore`; equal numbers | as expected |
| S12 | `resume` | everything there; log missing; `WORK` unset | `resume-ok`; `STOP` twice | as expected |
| S13 | `u84 check` | right results; no result files | `matches`, exit 0; `DOES NOT MATCH`, exit 1 | as expected |
| S14 | the filter on `jacoco_classes.py` of I0 step 3 | a small hand-written report | the lines of the named classes and packages | as expected |
| S15 | the commands of section 11 "After the commit"; the hygiene scan | the scratch commit | as stated there; `scan-exit=1` | as expected |
| S16 | (A3) The fixed cases of 2.5 on the start text, A1, A2 and A3 | real `Fetcher`, `Prefs`, `Builder`, `Window`, cursors; stand-ins for the rest ("Not verified", 1) | the gates' outcomes on the start text and on A2 | the table in 2.5; every outcome the gates give was met |
| S17 | (A4) The generator with both stop modes, second backups inside the first reading, 1 or 3 old SMS: 29 combinations of 30,000 orders, the same for the start text, A3 and two forms of the cure | the same | ruling 150 (a); the kinds | the tables in the amendment and in 2.5 |
| S18 | (A4) The predicate of 2.5, and each SMS assigned to its circumstances | all these orders on A3 | every loss named, none too many; none without a circumstance | 2,560 of 2,560, none too many, none without. With a Reset (A3's orders): 555 of 555 for restore and Reset; 1,705 of 1,799 and 4 too many for everything together |
| S21 | (A5) The gates' fixed cases X1, X2, the control and M-6 on the start text, A1, A2 and A3 = A5; M-4 again | the timed generator, real classes as S16 | as the gates state | all as stated; the table in 2.5 |
| S22 | (A5) The timed generator: 57 combinations of 40,000 orders, start text and A3 = A5 | the same | split by limit, stop, late SMS and other backup | the table in 2.5. Lost SMS in all: 1,729,569 on the start text, 1,467,947 on the new one |
| S23 | (A5) The outcome predicate, and a predicate for each kind, on these orders | the same | every loss named, none too many; none outside A to D; without a limit none without B or C with D | 2,780 of 2,780; 0 too many; 0 outside; 0 |
| S24 | (A5) The corrected sentence as a predicate: no limit, no Reset, no upload that ends early, no SMS visible after a backup has asked | the same | 0 more, 0 another | 0 / 0 of 526,441, 346,922 of them with another backup |
| S25 | (A5) Backups one after another (for 10.6), 16 combinations of 40,000 orders | the same | - | the table in 10.6. Two losses there have none of the four circumstances: the second backup began later because the first had one upload more |
| S26 | (A5) Every embedded code block against A4's plan; the ten blobs | `plan.md` | equal | equal; section 11 has the list |
| S27 | (A6) T1 (three forms), T2, T2 without the process dying, and T1 and T2 with b one minute later, on the start text and the new one | the timed generator, real classes as S16 | as the plan review states | T2 as stated; T1 as stated in the form with the gap; without it the start text loses b as well |
| S28 | (A6) The generator with equal dates and a dying process: 34 combinations of 40,000 orders, five of them with backups one after another | the same | every loss named, none too many; none outside A to D | 0 not named, 0 too many, 0 outside; no restored SMS uploaded, no limit exceeded |
| S29 | (A6) The corrected statement as a predicate over the orders without a restore: no late SMS, and no backup uploads an SMS of equal date while another chooses | the same | 0 more, 0 another | 0 / 0 of 331,497, 197,468 of them with equal dates. Of the 178 SMS lost without a restore 94 were late, 84 shared the date as described, 0 neither |
| S30 | (A6) The sentence of 2.5 with equal dates | the same | 0 more, 0 another | 0 / 0 of 277,224 |
| S31 | (A6) `> raised` changed to `>= raised` in a scratch copy, the same orders | the same | - | cures B-7 without a restore, loses elsewhere beside one: 10.6, (d) |
| S32 | (A6) Every embedded code block against A5's plan; the ten blobs | `plan.md` | equal | equal |
| S33 | (A7) The old tools as they stood in this plan at `1c35323b`: `text start`, `files`, `apply 1`, `2`, `text fixed` | a fresh clone of the repository at `1c35323b` | `mismatches=0`; the end blobs of section 3 | as expected; `BW` `ced4ea53…` → `30479589…`, as predicted. The numstat of section 3 |
| S34 | (A7) Compile F-1 | Kotlin 2.4.21, API 37, Robolectric 4.18.1, Truth 1.4.5, WorkManager 2.9.1 with its testing artifact, coroutines 1.7.3, the app's and the tests' own classes as last built; once with the start text and once with the end text of `Prefs`, `Fetcher`, `Builder` | no error | no error; the one warning of S5, "cast is redundant" |
| S35 | (A7) The 22 tests by simulation | as S6, now with Kotlin 2.4.21 and Truth 1.4.5: start; part 1; fixed | 17 red with the reasons of `WHY`, five guards green; 1; 0 | as expected |
| S36 | (A7) Existing tests in the same simulation | start; part 1; fixed | green | `LateVisibleSmsOverlapAndGuardsTest` (6), 16 of `SmsProviderFaultsTest`'s 17, `UpgradeSeedLockTest`, 25 of `LateVisibleSmsBackupTest` and `…SkipResetRestoreTest`: green on all three |
| S37 | (A7) M-G1 to M-G20 in the simulation, judged by the new `check` with the reasons; U-082's M-F1 to M-F13 on this story's end text | the same | the sets of I5; U-082's sets | as expected, 20 of 20 and 13 of 13 (but for `realBinaryNewestDate_skip`, which the simulation cannot run) |
| S38 | (A7) Compile all 28 injected states of the Java files (`javac --release 17 -Werror -Xlint:unchecked`, API 37); `BackupWorker.kt` and `RestoreWorker.kt` with this plan's edits, Kotlin 2.4.21 | the real libraries; one stand-in, the annotation `HiltWorker` | no error | no error |
| S39 | (A7) Measured lines | JaCoCo 0.8.16's own analysis of the compiled classes, start and end text | the start figures of the report of 2026-12-24 | 110, 50, 111 as in the report; at the end 132, 50, 125 and 11 for `SmsSelection`; `BackupWorker` 188, `RestoreWorker` 258 |
| S40 | (A7) I0 to I6, "After the commit" and the resume check, every command taken from this text by script | a clone with CRLF files; a stand-in `gradlew` that recognises the tree by its blobs and writes result files in Gradle's form: the new class with the simulation's messages, U-070's cases with its recorded ones, every other class with its real number of tests | the figures of section 4 | as expected: ten `done`, `C0` 995; red 17 of 22; part 1: 1, 54 other classes with 578 tests and no failure; the suite `files=104 tests=1017`, `judged: OK`; 28 injections, each id from `u84 next`, all `detected`, then `next=none: go to I6`; 476 and 471 of 574; `scan-exit=1`; after a commit in the clone one `A`, 1017, the lines of section 11. A first version of the new tool gave its path of the mutation log and a test's name the same variable, so that `next` found no log, and counted the pruning place in mode `red`; both corrected. This tests the tools and the text; for the tests' behaviour see S35 to S37 |
| S41 | (A7) The twelve edits of 10.2 and 10.3 | the two documents at `1c35323b`, in a scratch copy | each old text once; all twelve apply, in this order and in the reverse one, with the same result | as expected; the blobs of 10.1. AC-1's phrase that ends in "uploads it" stands once, the shorter one twice |
| S42 | (A7) Verdicts and refusals | an expected failure missing; another reason; a skipped test; an extra failure in U-070's cases; the lock-file error, then `r2`; the same id again; another second argument; status code 429; the script killed during the run, the next id, `resume`, `restore` twice; the work folder lost; the log without `START`; an existing test that fails at I2 and at I3; one test less; a third skipped test; a green result with `exit=1`; an old `check` on the same failed run | `survived`; `not conclusive` each time (429 with `refusal=YES`); `r2`: `detected`; refused; `judged: NOT OK` each time | as expected; the files restored each time; `resume` made the lost folder again. The old `check` says "matches" for a run in which another class failed, the new one `DOES NOT MATCH` |
| S43 | (A7) Every embedded code block against A6's plan | `plan.md` | E-1 to E-32 equal; F-1, T-1 and T-2 as listed in A7 | as expected |
| S44 | (A8) The twelve edits of 10.2 and 10.3, C-6 and C-9 as reworded | as S41 | as S41, another blob for the design | each old text once; both orders give `d8200810…` and `498d1450…` |
| S45 | (A8) Every embedded code block against A7's plan: E-1 to E-32, F-1, T-1, T-2, every shell block of section 4; the seven end blobs and all 28 injections by the tools | `plan.md`; a clone at `1c35323b` | equal; the blobs of A7; `mismatches=0` in all four modes | as expected. The replay of S40 and S42 was not repeated, because no tool and no command has changed |
| S19 | (A2) Every old text of U-082's injections M-F1 to M-F12 on the end text | U-082's own tool | once each | once each |
| S20 | (A2) `resume`; the script killed during the stand-in Gradle run; the next id; `restore` | the new tree | as S10 | as expected |

**Not verified**
1. Nothing ran on Robolectric or with Gradle, `--status` included, neither for A7. **All 22 tests run on Robolectric for the first time at I1; a difference is a stop by D6,** at I2 and I3 by D7. The two tests of A7 rest on the same means as the others: the state `BLOCKED` of a second thread, which U-082's lock test has shown on Robolectric, and U-082's fixture. The simulation uses the real text of `Fetcher`, `Prefs`, `Builder`, `Window`, `LateVisibleSmsCursor`, `BulkFetcher`, `BackupCursors`, of the changed functions of `BW` and `RW`, of the provider double and of the tests; Android's `MatrixCursor` and `MergeCursor` come from an old platform jar; the worker's loop, the converter, the content resolver and the preferences' storage are stand-ins.
2. The set of M-L8a (and that M-L21 and M-L25 still give the words U-070 recorded; six others did in U-082), which the build therefore checks first among the re-runs: the stand-in converter does not treat an SMS row as an MMS as the real one does. Shown instead: the mutation has the same effect on the start and on the fixed text (S8).
3. The missed lines at the end; the numbers of lines are measured (S39).
4. (Settled by A7: those stories are built; the start state was read at `1c35323b`.) Open instead: that no existing test is affected (5.2) is reading and a model until the suite run of I3. The model figures of 2.5 were not run again.
5. That WorkManager runs all workers in the app's process (L4), and how long the lock is waited for on a phone.
6. The statements on the cursor's count (section 10) are read in the source, not observed.

## 14. Artifacts Consulted

| Artifact | Path | Purpose |
|----------|------|---------|
| Story U-084; stories U-083, U-082 | `sdlc/artifacts/build/sprints/sprint-025/` | U-084 in full; the others' scope |
| BUG-031 | `sdlc/artifacts/stories/BUG-031-late-visible-sms-robustness-findings-of-the-u-070-reviews.md` | In full |
| Plan U-082 with A1; its depth check | `sdlc/artifacts/build/sprints/sprint-025/U-082/` | In full; start text, form, tools, hand-overs |
| Plan U-081; plan U-083 (iteration 1, ungated) | `sdlc/artifacts/build/sprints/sprint-025/` | Edits, blobs, scope concerns |
| Plans U-071, U-076 to U-078; story U-072 | `sdlc/artifacts/build/sprints/sprint-025/` | Searched for the seven files |
| Story U-070: plan, recorded mutations, follow-up log | `sdlc/artifacts/build/sprints/sprint-024/U-070/` | I8 in full, 2.x by search; the seven recorded sets |
| Gate reports on iteration 1 | `sdlc/artifacts/build/sprints/sprint-025/U-084/plan-review.md`, `contract-verification.md`, `expert-depth-check.md` | In full, with their re-checks of A1 to A5 |
| Decision appendix | `sdlc/artifacts/build/feasibility/U-062/thunderbird-mail-libraries-feasibility-analysis.md` | Records 28, 33, 35, 37 to 39 |
| REQ-MODERNIZATION-020, -015 | `sdlc/artifacts/requirements/modernization/` | 020: AC-7 to AC-23 and the derivation of W; 015: AC-13 as cited |
| DES-MODERNIZATION-014, D14 | `sdlc/artifacts/design/modernization/DES-MODERNIZATION-014-toolchain-runtime-libraries-platform-level-design.md` | Lines 1316-1500 |
| Other approved requirements and designs | `sdlc/artifacts/requirements/`, `sdlc/artifacts/design/` | Searched for the look-back and for `type: standard`; not read in full |
| Production code at HEAD | `Fetcher`, `Prefs`, `Builder`, `Window`, `LateVisibleSmsCursor.java`, `BulkFetcher.java`, `BackupCursors.java`, `mail/DataType.java`, `mail/ConversionResult.java` (full); `BW`, `RW`, `mail/MessageConverter.java`, `mail/HeaderGenerator.java`, `mail/transport/K9MailTransport.java`, `MailTransport.java`, `preferences/Preferences.java` (parts) | Sections 1 to 3 |
| Tests at HEAD | `LateVisibleSmsFixtures.kt`, `LateVisibleSmsOverlapAndGuardsTest.kt`, `SmsBinaryColumnTest.kt`, `SmsBinaryColumnFixtures.kt`, `WorkerLogs.kt` (full); `LateVisibleSmsBackupTest.kt`, `LateVisibleSmsSkipResetRestoreTest.kt`, `RestoreWorkerCheckpointTest.kt`, `RestoreWorkerIntegrationTest.kt`, `BackupWorkerWatermarkTest.kt` (parts) | Fixtures, P-1, L9 |
| **For Amendment A7:** plan U-082 (Amendments A1 to A4, sections 3.3, 4, 5.3, 7, 10, 10a), its `implementation-log.md`, `review-code.md`, `qa-results.md`, `contract-verification.md`; `review-security.md` by search; U-083's `review-code.md` and `qa-results.md` by search | `sdlc/artifacts/build/sprints/sprint-025/U-082/`, `U-083/` | Rules, tools, hand-overs, F-1, B-1, Q-2, H-1, H-2 |
| Decision appendix, Records 66 to 69 | as above | In full |
| Stories U-085, U-086 | `sdlc/artifacts/stories/` | U-085 in full; U-086 from its scope to its notes |
| REQ-MODERNIZATION-020; DES-MODERNIZATION-014 at `1c35323b` | as above | Every passage the change record touches |
| At `1c35323b`: `Fetcher`, `Prefs` (from the look-back on), `SmsProviderFaults.kt`, `SmsProviderFaultsTest.kt`, `UpgradeSeedLockTest.kt`, `LateVisibleSmsFixtures.kt`, `LateVisibleSmsOverlapAndGuardsTest.kt`; the other test classes of 5.2 by search and in parts | `app/` | Start state, 5.2, the two new tests |
| SDK sources, API 36 | `AbstractCursor`, `BulkCursorToCursorAdaptor`, `CursorToBulkCursorAdaptor`, `SQLiteCursor` (parts) | 2.5, section 10 |

## Verdict

**PASS.** The story can be built as planned. Each of the ten defects in the table of interleavings, the stall of item 10 and the false log line has a test that fails on the predicted start text for the stated reason; all pass on the fixed text. Every injection is detected with exactly the planned set in the simulation, except that M-L8a could only be shown by comparison. What the new text loses that today's keeps is stated exactly in four kinds (2.5). **Ruling 150 (a) holds if no upload ends early and no SMS becomes visible after a backup has asked.**
**Before the build the owner has seen the text of 10.4 (SC-10 and SC-11 are confirmed by ruling 162, subject to the last re-check).** Open until the build: the tests have not run on Robolectric (D6, D7).
**Amendment A7** finds the start state as predicted at `1c35323b` and changes no production edit. It brings the start checks, rules, sessions, tools and claims to the present standard, adds the test U-082's QA asked for and one for the only claim without a proof, and runs the whole suite before the injections. By reading no existing test is affected. SC-12 and SC-13 are accepted by ruling 174; SC-14 is on the owner's list.
**Amendment A8** takes the findings of the plan review of A7. It is wording only: no file text of the build and no count has changed. No condition for the build is open.

**What changed since the plan review of A7:** the texts named in A8's table, above all the edits C-6 and C-9 of 10.2, claim C8 and the owner's text of 10.4.

## Phase Completion Report
---
story_id: "U-084"
phase: "planning"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-084/plan.md"
story_status: "in-progress"
current_build_phase: "planning"
errors: []
notes: "Amendment A8 after the plan review of A7 (PASS); ruling 174 accepts SC-12 and SC-13. Wording only: test file, both tools, 28 injections and seven end blobs unchanged. 22 tests (17 red, 5 guards), 20 injections, 8 re-runs, 33 Gradle runs (4 and 29), 1017 tests at the end. Corrected: design edits C-6 and C-9, claims C8 and C11, the advice to the owner. Document corrections: ten in the design, two in the requirement. Nothing was run with Gradle."
---
