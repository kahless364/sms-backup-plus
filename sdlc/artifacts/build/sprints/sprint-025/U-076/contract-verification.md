---
artifact_type: gate-result
gate: contract-verification
gate_id: "contract-verification"
checkpoint: plan-gate
story_id: "U-076"
verdict: PASS
iteration: 1
agent: "Solution Architect (separate instance)"
timestamp: "2026-12-22T21:15:00Z"
artifact_reviewed: "sdlc/artifacts/build/sprints/sprint-025/U-076/plan.md (iteration 1, blob 92fc7d4ce71ef5219fa0de70fcb57a69220ed4f6)"
base_commit: "708c0c40"
contracts_checked:
  - CNTR-MODERNIZATION-004 (v4; read in full)
  - CNTR-MODERNIZATION-005, -006 (searched for boot, periodic, REGULAR, the settings event)
designs_checked:
  - DES-MODERNIZATION-005 (rows for the regular schedule, the boot path and "Never")
---

# Gate Report: contract-verification — U-076

Verdict: PASS

- **Blockers for the planner:** none.
- **Blockers for the orchestrator:** none. Close-out edit X-1 can be applied when the story closes.
- **For the v5 change record:** two sentences are true only under a condition (contract `:80-82` and `:319`). The
  replacement texts are in section 2. They can ride with v5 and need not change before the build (O-1, O-2).
- **For the X-1 edit itself:** contract `:181` points at "Code not yet at v4" for table rows. After X-1 no such row is
  left (O-3).

**How this was checked.** The plan's tool `u076_edits.py` was extracted from the plan text and run (`apply`, `fixed`) on a
scratch copy of the two `HEAD` files outside the repository. Both results have the plan's blobs (`3d4fe760…`,
`bbb2945f…`). Lines marked F are lines of that fixed `WorkManagerScheduler.kt`. The library facts were read again by me,
not taken from the plan: WorkManager 2.9.1 bytecode (`WorkerUpdater`, `WorkerWrapper`, `EnqueueRunnable`,
`CancelWorkRunnable`, `WorkSpec`, `SystemJobScheduler`) and 2.12.0 sources (`WorkerUpdater.kt`, `Operation.kt`,
`WorkSpec.kt`), both in the local Gradle cache. No test was run.

## 1. Clause table

"C" is a line of CNTR-MODERNIZATION-004.

| Clause | What the fixed code does | Result |
|--------|--------------------------|--------|
| **K-1** C`:292`, "raises a non-positive interval to 15 minutes and registers" | F`:287-292` returns before the floor at F`:294` (plan 2.1) | No longer happens |
| **K-1**, "enqueues a one-time `BackupWorker` under `REGULAR` with `REPLACE`" | F`:273` calls `registerRegular`; no one-time request there | No longer happens |
| **K-1**, "the next `scheduleRegular()` then fails silently" | F`:320` listens to the result; F`:351-358` warns and re-registers | No longer happens |
| `scheduleRegular()` C`:64`: network per Wi-Fi only; `EXPONENTIAL` 30 s, cap 300 s | F`:301-302`; the cap stays in `BackupWorker` | True |
| C`:65-67`: `UPDATE`; if it fails, `CANCEL_AND_REENQUEUE` | F`:310-314`, F`:353-358` | True while the three gates are still open at the re-read (story AC-6) |
| C`:68-69`: interval; positive value below 15 min raised | F`:294` | True |
| C`:69-71`: non-positive registers nothing, cancels, returns no job | F`:287-292` | True |
| `scheduleBootup()` C`:77`: auto backup off cancels all | F`:268-272`, unchanged | True |
| C`:77-79`: registers exactly as `scheduleRegular()` does | F`:273`, same private function | True |
| C`:79-80`: 60 s as the first-run delay of a new registration | F`:304-306` | True; it also applies to a registration that has never run (O-1) |
| C`:80-82`: "`UPDATE` keeps an existing registration (its id and schedule; a running regular backup is not cancelled)" | `UPDATE` in place | **True under a condition:** the id always; the schedule once it has run (O-1) |
| C`:82-83`: never a one-time `REGULAR`, no separate boot backup | F`:263-274`, F`:285-322` | True |
| Boot bullet C`:162-163`: no unique name of its own | Only `REGULAR` is used | True |
| `REGULAR` row C`:174` | F`:294-314`, F`:287-292`, F`:356` | True; first-run delay as above |
| C`:181`: "No `BOOT` unique name is used" | No such name in the code | True; the next sentence goes stale (O-3) |
| `initialDelaySecs` C`:202-203` | F`:304-306` | True; same remark as C`:79-80` |
| `ExistingPolicy` note C`:221-224` | F`:312`, F`:356` | True |
| INV-1 realization C`:278` | F`:312`; F`:356` only from the failure listener; one work kind per name | True |
| Rule 4 C`:319`, same request and policy; no one-time work; no separate boot backup | F`:273` | True |
| Rule 4, "With a positive regular interval it MUST NOT cancel or reset a registered or running regular backup" | `UPDATE` does neither | **True under a condition:** the `UPDATE` does not fail (O-2) |
| Rule 4, "Never" registers nothing and cancels, also an entry from an earlier build | F`:287-292` | True |
| Rules 4 and 4a, the encryption check comes first and changes nothing | F`:186-189`, F`:264-267`; the fallback re-reads it at F`:342` and then changes nothing | True |
| Rule 4a C`:320` | F`:287-294` | True |
| Regular example C`:397-411` | F`:294-314` | True |

No clause is left false.

## 2. Observations

### For the orchestrator

**O-1. H-2: the sentence at C`:80-82` is loosely true.** Confirmed in both versions: `UPDATE` keeps the id,
`lastEnqueueTime`, `periodCount` and the retry count, and stores the new request's initial delay. The next run is
`lastEnqueueTime` + delay when `periodCount` is 0, and `lastEnqueueTime` + interval afterwards.
- A registration that has run keeps its schedule. One that has never run gets its first run at its original enqueue time
  plus 60 s.
- The shift is bounded. `lastEnqueueTime` does not move, so repeated restarts cannot push the run further.
- **It can ride with v5.** The story rules it not a stop, the effect is at most 60 s, and the fixed javadoc already says
  "its schedule once it has run".

Replace "UPDATE keeps an existing registration (its id and schedule; a running regular backup is not cancelled)." with:

> UPDATE keeps an existing registration: its id, and its schedule once it has run. A registration that has not run yet
> gets its first run at its original enqueue time plus the delay of the latest call (60s from the boot path, none from
> scheduleRegular()). A running regular backup is not cancelled.

DES-MODERNIZATION-005 `:440` and `:460` ("a new registration") can take "or one that has not run yet" in the same record.

**O-2. The fallback can reach a periodic `REGULAR` entry, in rare cases.** Ruling 78 accepted only the one-time case.

| Cause, with a periodic entry under `REGULAR` | 2.9.1 result | Fallback runs? |
|----------------------------------------------|--------------|----------------|
| Cancelled entry, or a `cancelUniqueWork` queued before it | Deleted and enqueued anew; cancels run on the same serial executor | No, unless that enqueue itself fails |
| Entry removed or pruned | Enqueued anew | Same |
| Name row without its work row | `IllegalStateException` | Yes; it repairs this |
| Database error in the first two reads | Outside the library's `try`; the result is never completed | No |
| Database error inside the update | Failure | **Yes** |
| Error while handing the job to the system after the update is stored (for example the 100-job limit) | Failure, although the entry is already updated | **Yes** |

In the last two rows the fallback deletes a healthy registration and inserts a new one: new id, period restarted, first
run at once or after 60 s, and a running backup is stopped. No message is lost. This follows the contract's own
instruction (C`:65-67`) and BUG-027's decision that any failure takes the fallback, so it is a conflict between two
sentences of the contract and not a defect of the plan. In v5, replace the Rule 4 sentence with:

> With a positive regular interval it MUST NOT cancel or reset a registered or running regular backup, except through the
> CANCEL_AND_REENQUEUE fallback after a failed UPDATE. That fallback replaces whatever is under REGULAR: normally the
> one-off an earlier build left there; after a storage or scheduling error inside WorkManager, the periodic registration,
> whose period then starts again.

The alternative is to run the fallback only for the type-change and missing-row failures. That needs a plan change and a
change to C`:65-67`; I do not recommend it.

**O-3. C`:181`, second sentence.** "See "Code not yet at v4" for the rows the code reaches only with a later story." Only
the `REGULAR` row was meant. After X-1 it points at nothing, and after X-2 the blockquote itself is gone. CR-017 says no
second edit is needed; this one is. Delete the sentence with X-1.

**O-4. U-073 does not know this story.** Its text never names U-076 and cites the contract at v3 (`:322`). Its planner
needs the plan's H-1 and O-8 below.

### For the planner or the developer (no re-plan needed)

**O-5. A `FAILED` periodic entry is not repaired.** For a finished entry the library returns `NOT_APPLIED`, and the
operation still reports success. The code then logs "registered REGULAR" although nothing is scheduled, until WorkManager
prunes the entry (after a day). A failed backup does not cause this, because periodic work is reset. It needs a worker
that cannot be created. The behaviour exists today and in 2.12.0. Add it to the limitations in 8.5.

**O-6. Risk R4 is described too kindly.** It says a periodic backup left by the race lasts "until the next settings event
or boot". With auto backup off, `App` disables `BootReceiver` (`App.java:358-361`), so a boot does not repair it; only a
settings event or an app update does. The same race exists for "Never", where a boot does repair it. The likelihood stays
very low.

**O-7. SC-4 is narrower than stated.** After an app update, `rescheduleJobs()` calls `cancelAll()` first, which already
stops a running one-time entry. The fallback itself stops one only on the boot path, when the package-replaced event was
lost.

**O-8. Additions to hand-over H-1.** In 2.12.0 the whole `UPDATE` body, including its first database reads, reports errors
through the `Operation`. The fallback therefore covers more failures than in 2.9.1. `NOT_APPLIED` is still reported as
success (O-5).

## 3. Test obligations

All tests are in `WorkManagerSchedulerRegularBootTest`.

| Obligation | Tests | Finding |
|------------|-------|---------|
| D-23 (1): same id, interval, generation + 1 | T1 | Met; compares the recorded id and generation |
| D-23 (2): nothing registered, both Wi-Fi values | T2, T3 | Met; also delay, tag, charging and backoff from the `WorkSpec` |
| D-23 (3): one-time entry, `ENQUEUED` and `CANCELLED`, both methods | T4, T5, T7, T8; T6 and T9 add `SUCCEEDED` | Met; the seed is made through WorkManager and its type and state are asserted first |
| D-23 (4): three sequences, one periodic item, no other name | T10 to T12 | Met; the item must be periodic and under `REGULAR` |
| D-24 (1): −1, 0, and after 3600 | T16 to T18 | Met |
| D-24 (2): the same at boot | T19 to T21 | Met; also no `REGULAR`-tagged item under any name |
| D-24 (3): the upgrade case, both methods | T22, T23 | Met; the 900 s seed is asserted first |
| (1) to (4) and (1) to (3) fail at `fd70325a`, run recorded | Plan step I2 | Met; I traced each to its named assertion on the old code |
| D-24 interval guards | T24, T25 | Met; labelled as guards |
| CR-017 item 3: existing tests unedited | Plan I6 | Met; the three boot tests also hold on the fixed code |

T11 and T12 are caught by no injection. The plan says so, and their red run is their evidence. The gate re-check (T13 to
T15) is tested from `scheduleRegular()` only; the boot path uses the same listener.

## 4. Callers and other contracts

- **Port:** both signatures and `@Nullable` are unchanged, and so are the callers (`BootReceiver.java:33`,
  `App.java:377`). While a fallback is pending, both methods return the job, as they do today for an unread result. The
  contract makes no promise about the outcome of the enqueue, so this is within it.
- **INV-2 and INV-3:** one request serves both paths and the fallback, so network and backoff cannot differ.
- **Gates:** encryption, then auto backup, then the interval, on both paths. The fallback re-reads all three.
- **CNTR-MODERNIZATION-005 and -006:** neither mentions boot, periodic work or `REGULAR`. Nothing depends on a boot backup.

## 5. Device check (plan section 9)

- **Restart (i):** the evidence shows the clause. In 2.9.1 no library code calls the method that raises the generation
  by itself; only `UPDATE` does. The same id with generation + 1 therefore means exactly one update in place.
- **"Never" (iii):** it shows that nothing is registered on either path. It does not show the cancel in Rule 4a, because
  the settings path calls `cancelAll()` first. T18 and T21 to T23 carry that part.
- **Ruling 78:** honoured. The database decides; the job list and diagnostics are only recorded. The content trigger is
  the positive control of every reading.
- **Suggestion:** record `initial_delay_ms` and `period_count` from (i). They show O-1 on a device at no extra cost.

## 6. Next stories

- **U-077:** no conflict. This story leaves `BackupScheduler.java:32-33` at the same lines with the same text, and U-077
  locates its sentence by text. U-077 requires an empty diff of `WorkManagerScheduler.kt`, which fits.
- **U-073:** the clauses made true here hold in 2.12.0 as far as read: the order of the checks, the kept fields and the
  next-run formula are the same. Two things to carry over are in O-8; the test-helper points are in the plan's H-1.
- **v5:** `BackupScheduler.java:36` will say v4 after this story. The story that brings v5 updates it.

## 7. Not verified

- Any run-time behaviour: no Gradle, test or device was used. The probe at I2 confirms the library reading before the fix.
- The test-helper facts (plan L8 to L13, `work-testing` 2.9.1) and the test helper of 2.12.0.
- `CANCEL_AND_REENQUEUE`: I saw the cancel and delete calls in the 2.9.1 enqueue code. That the policy maps to that branch
  (plan L1), and its 2.12.0 form, are taken from the plan and BUG-027.
- How often the failures in O-2 occur on a real phone.
