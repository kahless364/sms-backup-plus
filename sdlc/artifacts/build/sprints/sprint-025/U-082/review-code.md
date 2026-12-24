---
artifact_type: review-code
story_id: "U-082"
verdict: "PASS"
agent: "Code Reviewer"
timestamp: "2026-12-24T02:03:09Z"
blockers: 0
warnings: 4
---

# Code Review: U-082

## Verdict: PASS WITH FINDINGS

The production change does what the story asks, on every path I could follow by reading. No production line has to change before the commit. Nothing Critical, High or Medium is open. The four warnings are Low: one asks for a more exact sentence in the implementation log, the others go to later stories.

**Loss of an SMS.** One path can lose an SMS that the old code would have uploaded: after a failed seeding, an SMS that becomes visible before the next run that seeds. The old code wrote an empty record with the marker, so it uploaded such an SMS (and repeated six hours of others). The story says this in so many words (note of 2026-12-22, "Known and accepted"), and so does the plan (R3). It is therefore not a FAIL by the review's rule. I found no other such path.

| Aspect | Status |
|--------|--------|
| AC-1 to AC-7, IC-1, IC-2 | Met |
| AC-8 to AC-14 | Met on the working tree; AC-11 with ruling 173, AC-12 with ruling 132 |
| AC-15 (device) | Not run: not reachable, as the story says |
| Production code | Sound |
| Tests | Real path, can fail for the stated reasons; gaps in W-2 and "Faults that would survive" |
| Runtime claims | Seven, each with an adequate probe; the wording of two is too wide (W-1) |

**Reviewed state.** HEAD `91faada1`. All six files had the stated blobs at the start and again at 02:03Z, `BackupWorker.kt` is at `ced4ea53…`. `git status` lists exactly these six files under `app/`; no build, lint, manifest, resource, wrapper or verification file differs from HEAD. `sdlc/.skill-context.json` is untracked and belongs to the framework.

## Findings

Short names: `Fetcher` = `app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java`; `Prefs` = `app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java`; `BW` = `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt`; `FaultsTest` = `app/src/test/java/com/zegoggles/smssync/service/SmsProviderFaultsTest.kt`; `LockTest` = `UpgradeSeedLockTest.kt` and `IntegrationTest` = `BackupWorkerIntegrationTest.kt` in the same folder.

| Id | Severity | Place | Finding | Why it matters | Fix, owner |
|----|----------|-------|---------|----------------|------------|
| W-1 | Low | implementation log, "Runtime Claims", second and third claim | **Two claims say more than their probes observe.** Second: "A Skip that cannot read the newest date or the seed … writes one warning without address or text." The probes cover a *query* that fails and a binary newest date. If the seed query answers and a *row* then cannot be read, Skip fails and changes nothing, but writes no Skip warning, and the provider's text reaches the log and the reason (`Fetcher:186-193`, `BW:170-171`). Third: a binary date "sorts above every number"; the probe has one number | The log is the record later stories trust. The plan (2.1) and story U-085 (AC-4) state the row case correctly; the log does not | **Fix now, text only:** "A Skip whose newest-date or seed *query* fails, or whose newest date is binary, …"; "above the number in the table". Add the row case to "Not claimed". Developer or orchestrator |
| W-2 | Low | `Fetcher:88`, `:101`; `FaultsTest:77-93`, `:218-236` | **No test reads the two backup warnings.** Both lines could be deleted, or could log the exception itself (its text may quote a message), and all 995 tests would pass. Only Skip's warning is checked | After a failed window query this line is the only trace that SMS were left out. Correction H-2 will make both phrases part of D14's stop rule | Story U-085: check wording and absence of sender and text in its upgrade and window tests |
| W-3 | Low | `Fetcher:288` | **No test sends a `SecurityException` through an SMS query.** If the `catch` were widened to `RuntimeException`, a revoked permission would become "nothing found" for a first run and "SMS are left to the next backup" with success above a watermark, instead of `missing_permission`; all tests would pass | The code is right today. U-085 edits these catches next | Story U-085: one guard for a backup and one for Skip |
| W-4 | Low | `sdlc/artifacts/build/sprints/sprint-025/U-084/plan.md:1949` | `REG` does not name `UpgradeSeedLockTest`; only the end gate would run it | U-084 changes `Prefs`, 81 lines added, around this lock | Orchestrator: add it to `REG` before U-084 starts |
| O-1 | Informational | `Fetcher:179` | The comment "the message carries no provider text" holds for the exception Skip builds. An `IllegalStateException` from a seed row has the same type and does carry the provider's text | A reader could rely on the type | True once U-085's AC-4 is built; check the comment there |
| O-2 | Informational | `IntegrationTest:295` | "SKIP path always succeeds" is no longer true in general; it is true with the provider now registered | Contradicts the corrected comment above it | U-085, whose AC-9 edits comments in this file |
| O-3 | Informational | `contract-verification.md`, section 4, H-1 | The proposed note reads "the first backup after the upgrade" as the first with an answered seeding query. It does not say that the failed run may raise the watermark, so an SMS dated *above the old* watermark can be missed too (plan, R3) | The requirement would understate the accepted loss | Orchestrator: add one sentence when H-1 is applied |
| O-4 | Informational | `Prefs:176`, `Fetcher:81-84` | `false` also means that `commit()` could not write to disk. The values are then in memory, the run goes on correctly, only the "seeded" line is missing; after a process death the next run seeds again | Harmless; the comment names only the other cause | None |
| O-5 | Informational | `MainViewModel.kt:247-248`, `StatusPreference.java:338-347` | By reading, *every* finished backup ends on a state with 0 items, so "There were no items to backup." is not special to a failed window query. Older than this story | BUG-032 item 4 describes the message as one case | Orchestrator: check on a device when BUG-032 is planned |

Framework tags of the non-blocking findings. None is of an allowlisted type:

- W-1 — Classification: defer-justified — a change of meaning in a log sentence is outside the closed allowlist; it is recommended before the commit as a text-only correction.
- W-2 — Classification: defer-justified — a missing assertion, not a defect; U-085 builds tests on these same two paths.
- W-3 — Classification: defer-justified — the code is right, and the guard belongs with U-085's edit of the catches.
- W-4 — Classification: defer-justified — the file belongs to story U-084, outside this story's change.
- O-1 — Classification: defer-justified — U-085's AC-4 removes the case.
- O-2 — Classification: defer-justified — the judgement depends on behaviour, and ruling 173 limits the edit of this file.
- O-3 — Classification: defer-justified — the note is applied only after this story's commit.
- O-4 — Classification: defer-justified — no effect on what is stored or uploaded.
- O-5 — Classification: defer-justified — older behaviour in files this story does not touch.

## 1. The queries

`performQuery(` stands on four lines and `queryOrFail(` on six, as the plan expects.

| `Fetcher` line | Query | Form | Right by the story? |
|------|-------|------|------|
| 79 | seed at the upgrade | strict | Yes: no marker, no look-back in this run |
| 97 | window | strict | Yes: no SMS, watermark kept, MMS and calls go on (ruling 92) |
| 187 | seed in Skip | strict | Yes: failure, nothing written |
| 202 | newest SMS date in Skip | strict | Yes: the same |
| 57 | first run without a watermark; MMS; call log | tolerant | Yes, unchanged |
| 114 | forward | tolerant | Yes, unchanged: what is not read stays above the watermark |
| 242 | `getMostRecentTimestamp` | tolerant | Yes, still -1 (IC-1); production uses it for MMS and calls only (`BW:216`) |
| 268 | inside `performQuery` | strict, turned into "empty" | Yes |

Lines 265 and 277 are the declarations.

| What the provider does | At the query | Result |
|------|------|------|
| `null` (no provider, or its process died) | caught, `:291` | the reaction of the caller above |
| `SQLiteException`, `NullPointerException` | caught, `:288` | the same |
| `SecurityException` | passes | `missing_permission` (`BW:219`, `:284`) |
| `IllegalArgumentException`, other `RuntimeException` | passes | `Result.failure` through `BW:168-171`; nothing written, nothing uploaded; no crash |
| `SQLiteException` from `getLong` on the newest date | caught, `:206` | Skip fails cleanly |

- **Swallowed or propagated wrongly:** nothing. The caught classes are exactly those the old code took for "empty". The fetch does not suspend, so no `CancellationException` can arise in it, and `BW:169` rethrows one from elsewhere.
- **Logs.** The three new warnings hold the query's name and the exception's class only. Skip's exception has no cause, so the worker's stack trace cannot print the provider's text. `:270` still logs the provider's exception for the tolerant queries, as before.

## 2. Failure paths

"Kept" means as before the run.

| Path | Before this story | Stored now | Uploaded now | What the user sees |
|------|------|------|------|------|
| Seed query fails at the upgrade | Marker with an empty record; six hours of SMS uploaded again | No marker. Each SMS above the watermark raises it and joins the record; `Prefs:125` cannot write the marker here | SMS above the watermark, MMS, calls | Success |
| Window query fails | Newer SMS raised the watermark; a late one could be lost | SMS watermark, record and marker kept | MMS and calls, with the full per-run limit (`BulkFetcher.java:29-31`) | Success; a manual run ends on "Done" and "There were no items to backup." Confirmed by reading |
| Newest-date query fails in Skip | -1 stored; the next backup uploaded everything | All kept, "first backup" included | Nothing | "Error", "BackupWorker failed". The next tap on Backup asks the first-backup question again |
| Seed query fails in Skip | Watermark set, nothing recorded; skipped SMS uploaded later | All kept | Nothing | The same |
| Binary newest date in Skip | Failure, general error line only | All kept | Nothing | The same |
| A row read throws after the window or forward cursor was opened | Failure; forward cursor never closed | Watermark and record kept; a seeding finished earlier in the run stays and is true | Nothing, MMS and calls included | Failure, as before |

The reason text of a failed Skip is in the worker's result and the log; the screen does not show it (`MainViewModel.kt:249-251`).

- **Empty seed with the marker set.** Not possible any more through a failed query. It is still written, rightly, when the query answers with no rows. Two cases look like that and are not cured here: a provider that dies between two pages of rows (BUG-031 item 11, story U-085), and a phone that withholds messages behind an empty answer (plan 10.4).
- **Uploaded twice.** No new path. The run without look-back still compares forward rows with the record, so a restored SMS is not uploaded; the guard test shows it.
- **"First backup".** A failed query above a watermark cannot change it, because a watermark exists. A failed query in a first run without one is still "nothing found" and writes -1 (`BW:266-268`), as before.
- **AC-7's side effect.** Forward rows are no longer read ahead, so an unreadable row fails when the upload reaches it. The rows before it are then uploaded and recorded one by one, so none is lost or repeated.

## 3. The lock

**The second look and the seeding's write are under one hold.** `seedSmsBackupRecordUnlessMarked` (`Prefs:174-178`) has one `synchronized (SMS_RECORD_LOCK)` block with one statement: `return !hasSmsBackupRecordMarker() && seedSmsBackupRecord(entries);`. The inner method takes the same monitor again (`:155`), which only raises the hold count; leaving it does not release the lock. Nothing between look and commit calls `wait()`. An exception releases the lock only when it leaves the outer block, and by then either nothing or the whole commit was made.

| Access | Place | Under the lock? |
|--------|-------|-----------------|
| Write after an upload | `Prefs:111` | Yes |
| Examined row | `:139` | Yes |
| Seeding; the new method | `:155`; `:175` | Yes |
| Skip | `:186` | Yes |
| Restore's entry | `:208` | Yes |
| Reset, account removal | `:240` | Yes |
| First look for the marker; both reads of the record | `Fetcher:74`; `:93`, `:120` | No. One key each, so never torn; the second look covers the first |
| Plain write of the watermark | `Prefs:75`, used by `RestoreWorker.kt:467` and `BW:267` | No. Known: stories U-084 and U-085 |

- **Lock order.** Under the record's lock the code enters only the preferences' own monitors, by `contains`, `getString`, `edit` and `commit`. `Prefs:125` did that before, so no new order appears. The app's change listener takes no lock of the app, and nothing enters this lock from inside the preferences.
- **`commit()`, not `apply()`.** All writes of the record and the marker use `commit()`. Either call changes the values in memory before it returns, so a second reader in the process sees them at once; `apply()` would only leave the disk write for later. The cost is a disk write under the lock, as before.
- **Not protected:** a second process (the manifest declares none); another preferences object over the same file (the platform gives one per file and process, and every `Preferences` uses the default file); the time between the seed query and the second look, where a marker written by another backup makes this run write nothing, as intended; and a Reset in that time, after which entries without a watermark are stored. That last case is older and harmless, because the first run does not consult the record.

## 4. Cursors

| Cursor | Normal path | Exception before hand-over | After hand-over |
|--------|------|------|------|
| Seed | `finally`, `Fetcher:222` | the same | not handed over |
| Newest date | `finally`, `:209` | the same | not handed over |
| Window | `:161` when nothing is late; else through the merged cursor | `:124` | the worker's `finally` (`BW:288`) |
| Forward | the worker | `:125` | the same |
| Merged | the worker; its `close()` closes the wrapped cursors, and those close both sources | `:124-125` close the sources | the same |

- A double close is possible only if moving the forward cursor back (`:162`) throws after `:161`; closing twice is harmless. No cursor is used after closing.
- An `Error`, or a `close()` that itself throws, would leave a cursor open. I would not guard against either.
- Outside this story: cursors already fetched when a later type throws in `BulkFetcher`, and those of the second fetch after a token refresh (BUG-035 item 2).

## 5. The tests

- **Real path.** Thirteen of the 17 tests in `FaultsTest` drive `BackupWorker.doWork`; the four cursor tests call the real fetcher. Preferences and query texts are real; only the provider is a double, and it fails in the stated way. `realBinaryNewestDate_skip` uses a real in-memory database and checks type, exception and order before it runs Skip.
- **They can fail for their reasons.** The red run shows the stated reason for all 16, and each test fails under at least one injection.
- **Skip's fixture is strong.** It has newer SMS, MMS and call entries and starts without a marker, so a half-done Skip would show.
- **The lock test is sound.** "Waits" needs 50 looks in a row at a `BLOCKED` thread, about half a second. The wait ends after about 10 s and the other two outcomes fail. `BLOCKED` does not name the monitor, but M-F13 shows the difference: without the lock the writer finishes. The test uses no latch. The second thread is a daemon and needs only the lock, which the first thread always releases, so it ends on every path; if the first assertion fails, it is simply not joined.
- **The edited test.** Set-up and comment only: one line registers an empty `sms` provider, no assertion changes. The provider is registered inside that one test. Its neighbours do not rely on it, and the class passed in the whole-suite run.
- **Ruling 173 is right on the facts.** The comment spoke of an empty provider, but none was registered, so the query gave no cursor. AC-2 requires exactly that case to fail. Keeping the test unedited would have meant giving up AC-2.

## 6. The injections

I rebuilt all 22 injected texts from the tool's own table and the orchestrator's copies: each old text occurs once, and all 22 blobs equal the recorded ones. The mutation log and the result files agree on every count, with a `restored` line for each. The failing sets support the claims.

The nine re-runs of story U-070's injections are the right ones: each changes a line in the look-back method or in Skip, both rebuilt here, or the marker's reader.

**Faults that all 995 tests would still pass:**

1. Either backup warning deleted, or logging the provider's exception (W-2).
2. The `catch` at `Fetcher:288` widened to `RuntimeException` (W-3).
3. The look and the write under two separate holds of the lock (known; section 3).
4. The `finally` of the seed cursor removed (`:222`): no test asks whether that cursor is closed.
5. `window.close()` on the normal path removed (`:161`): the same.
6. A different reaction to a failed *forward* query above a watermark, for example dropping the late SMS as well: no test makes that query fail there.
7. The "seeded" line written also when another backup had seeded (`:81`).
8. Another text in the exception Skip throws (`:192`), which becomes the failure reason: the tests compare the warning's text, but of the reason they ask only that it holds no sender and no message text.

Faults I looked for and that *are* caught: any of the four strict queries made tolerant; the window failure stopping MMS and calls; the marker written after a failed seeding; the lock taken on the instance instead of the shared object (the test uses two instances); the query's name or the cause wrong in Skip's warning.

## 7. Runtime claims

| Claim | Probe adequate? | Wording |
|-------|------|------|
| 1, failed seed or window query | Yes | Right |
| 2, failed Skip | Yes, for failed queries | Too wide (W-1) |
| 3, binary date | Yes, on the real database library | "every number" is too wide (W-1) |
| 4, cursors closed | Yes | Right |
| 5, overlapping first runs | Yes; the claim is about one fixed order, so one thread is a true picture | Right |
| 6, the lock (C6) | Yes, two real threads and real contention | Right: it says what is observed and leaves "one hold" to reading |
| 7, moves | Yes | Right; a count, not a time |

All probes run in the unit-test environment, and their limits are stated. Every criterion with runtime behaviour (AC-1 to AC-7) has an entry. No escape-hatch entry, so nothing is UNVERIFIED on that ground. No probe wrote outside this project. W-1 is not a blocker: both claims have probes that were seen failing, and only their sentences reach too far.

## 8. Scope

- Signatures of `getMostRecentTimestamp`, `skipSms`, `getItemsForDataType` and `seedSmsBackupRecord` are unchanged; the last is unchanged in every byte.
- MMS and call-log paths behave as before. No query text and no preference key changed.
- `@Test` count in the working tree: 995, which is 977 and this story's 18.
- **Capabilities inventory:** I read every RETAINED line at its place; all are present and called. The one removal (reading all forward rows) cites AC-7.

## 9. What the next stories inherit

**U-084**
- Its two start blobs are met.
- Add `UpgradeSeedLockTest` to `REG` (W-4).
- `:120` now stands inside the `try`, and `selectRows` receives the record as a parameter: pass the union of both reads there, and take the count of entries above the watermark from the same set, or AC-7's saving and the filter drift apart.
- Keep look and write in one block at `Prefs:175-177`; no test would notice two.
- Any new test that runs Skip, or a backup above a watermark, needs a registered `sms` provider.

**U-085**
- *Death between two pages:* easier. The reactions exist; `entriesOf` and the first window loop need only a cause, a comparison of rows read with `getCount()`. One thing moved: with no entry above the watermark the forward rows are no longer read ahead, so an early end shows during the upload.
- *Read error in the seed's rows:* easier, not done. `entriesOf` closes the cursor and lets the error through.
- *Marker after a failed seeding:* not done. The place is the `catch` at `Fetcher:85-90`.
- Take W-2, W-3, O-1 and O-2 there.

**Bugs.** BUG-036 and BUG-040 are not touched. BUG-032 item 4 is not changed, but gains the case of the failed window query, as already noted in it. BUG-031 stays open.

## Checklists

- [x] Follows existing patterns; error handling fits; no needless complexity
- [x] New code is reached from production: `BW:259` and `:474` through `BulkFetcher`, and `BW:212`
- [x] No caller has to change; no dead code; nothing to register
- [x] Consumers of the changed outcome read: `MainViewModel.kt`, `StatusPreference.java`, the first-backup question in `MainActivity.java:395`
- [x] Runtime claims inventory read; probes adequate; inventory complete; UNVERIFIED claims: none

## What I checked, and how

- Read in full: both production files, the three new test files, the diff of all six, `BackupWorker.kt` from line 90, `BulkFetcher`, `BackupCursors`, `BackupQueryBuilder`, `SmsBackupWindow`, `LateVisibleSmsCursor`, the story and the implementation log.
- Read in part: the plan (Amendments, 1, 2, the injection table, 5.2 to 9, 10, 10a), the plan review, the contract check, BUG-031 and BUG-032, the requirement (AC-17, AC-18), the plan of U-084 and story U-085, the shared fixtures, the reviews of U-070 by search.
- One read-only script outside the repository rebuilt the 22 injected texts and compared blobs.

## What I did not check

- Nothing was compiled or run: no Gradle, no test, no device. Test results are taken from the evidence files.
- How the platform's query, cursor and preferences classes behave is from knowledge and from the plan's reading of the SDK source; I did not open that source.
- The design document beyond a search for the stop rule, and the decision appendix (rulings as quoted in the story and the plan).
- The two evidence tools were not reviewed line by line, only the injection table and the blob of `u082.py`.

## Phase Completion Report
---
story_id: "U-082"
phase: "review/code-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-082/review-code.md"
story_status: "in-progress"
current_build_phase: "review"
errors: []
notes: "No blocker. Four Low warnings: two runtime claims worded too widely (text-only fix advised before the commit), two test gaps for U-085, and one missing test class in U-084's regression set."
---
