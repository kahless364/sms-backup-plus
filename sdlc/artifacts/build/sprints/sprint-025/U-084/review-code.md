---
artifact_type: review-code
story_id: "U-084"
verdict: "PASS"
agent: "Code Reviewer"
timestamp: "2026-12-24T03:58:41Z"
blockers: 0
warnings: 3
---

# Code Review: U-084

## Verdict: PASS WITH FINDINGS

The production change does what the story asks on every path I followed, and no production line has to change before the commit. Nothing Critical, High or Medium is open.

- **The two methods left to this review hold the lock rightly.** `beginSmsSelection` and `raiseSmsWatermark` each take it once, for all their steps, on every path (section 2).
- **No new loss outside what was accepted.** I found no case that ends worse than at HEAD outside kinds A to D (ruling 162) and the Reset case, which ruling 149 accepted separately (section 3).
- **One thing to correct before the document change record, not before the commit:** two of the twelve waiting corrections (C-4, C-11) state the order of upload more simply than the code has it (W-1).

| Aspect | Status |
|--------|--------|
| AC-1 to AC-7, IC-1 to IC-3 | Met |
| AC-8 to AC-12 | Met on the working tree; the forms that name `<end>` follow the commit |
| AC-13 (device) | Not run: not reachable, as the story says |
| Production code | Sound |
| Tests | Real path, forced order, able to fail; gaps in W-2, W-3 and section 5 |
| Runtime claims | Eleven, each with an adequate probe; none wider than its probe once its "Limits" line is read |

**Reviewed state.** HEAD `7f1dbd1d`. All eight files had the stated blobs at the start, and the seven production files again at 03:58Z. `git status` lists exactly these eight under `app/`. Nothing under `sdlc/artifacts/design`, `sdlc/artifacts/requirements`, `gradle` or `k9mail-vendored`, no build file and no existing test differs from HEAD. In the story file only `updated_at` and `current_build_phase` differ (the framework's hook). `sdlc/.skill-context.json` is untracked and belongs to the framework.

## Findings

Short names: `Fetcher` = `app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java`; `Builder` = `BackupQueryBuilder.java`, `BW` = `BackupWorker.kt`, `RW` = `RestoreWorker.kt` in the same folder; `Prefs` = `app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java`; `Test` = `app/src/test/java/com/zegoggles/smssync/service/SmsRecordOverlapTest.kt`; `plan` = `sdlc/artifacts/build/sprints/sprint-025/U-084/plan.md`.

### Blockers

None.

### Warnings and observations

| Id | Severity | Place | Finding | Why it matters | Fix, owner |
|----|----------|-------|---------|----------------|------------|
| W-1 | Low | `plan` 10.2 C-4, 10.3 C-11, against `Fetcher:151-152`, `:172-185` | **Two waiting corrections say that the SMS above a raise go first. With a per-run limit that is not always so.** Only those the run before U-084 would have taken go first. The guard `raiseDuringTheSeedQuery_olderSmsIsNotPassedOver` (`Test:294`) exists to show the opposite: `first` is 0 there, and D + 2 h goes before D + 11 h although D + 11 h is above the raise. `recordedRowAboveARaise_…` (`:320`) is a second such order. C-4 also says a run reads watermark and record "once"; it reads both again (`Fetcher:110`, `:141`), only for the `LIMIT` and the order | C-11 would put an untrue rule into the requirement, and a later reader could "correct" the code to it | Before the change record is applied: "…then those above the raise that a run before story U-084 would have taken, then the others, oldest first"; in C-4 "chooses from one reading of …". Orchestrator |
| W-2 | Low | `Fetcher:220`, `raised == watermark` (edit E-32) | **No test fails if this condition is removed.** The shortcut would then return the forward cursor in date order beside a raise. In every test with a raise the forward result also holds a recorded row, so the counts differ and the shortcut is not taken anyway. With a contact group set, the restored row is not in the forward result, and the condition is the only protection | The fault would reopen kind B, for a phone with a contact group. The code is right today | One guard: `uploadStops_smsAboveTheRaiseWentFirst` with a contact group that leaves the restored SMS out. Story U-086, which edits this test file |
| W-3 | Low | `Prefs:262` (Skip), `:129` (`close()`) | **No test fails if either `synchronized` is removed.** U-070's two-thread test covers the append, the examined row, the seeding and the restore's entry, not these two. The plan says so ("Not claimed"); I have read both and they are right | Without it, a list changed during `tellSelectionsAndPrune` can throw and end a backup or a restore | Story U-086: a second thread that must wait, as `lookDuringAWrite_waitsForItsEntry` does |
| O-1 | Informational | `BW:266-268` | The -1 marker is still a check and a plain write without the lock. It is the one remaining caller that can lower the SMS watermark. The story excludes it. This story adds one way to reach it: a Reset between the start and the forward query of a run that then finds nothing (at HEAD that run uploaded every SMS). The next backup still uploads everything, but the screen no longer asks its first-backup question (`MainActivity.java:395`) | Duplicates at most, no loss | Story U-085, AC-7: compare and write under the lock |
| O-2 | Informational | `BW:444` | A late SMS dated exactly at the watermark is logged as "watermark advanced", although it did not move. AC-4 asks for this text. In C-7, t equal to date(B) then falls under neither outcome | Run A cannot be judged in that one case | C-7: "t equal to date(B) decides nothing". Orchestrator |
| O-3 | Informational | `Builder:172-173`; `Fetcher:83` | "The forward SMS query (getQueryForSMS) … unchanged" is true of its text only: it now takes the watermark. "With nothing late and nothing dropped, the forward cursor is returned as it is" leaves out "and no raise" | Comments only | Story U-085, beside its other comment rows |
| O-4 | Informational | `RW:459`; `LateVisibleSmsCursor.java:13-14`; `LateVisibleSmsOverlapAndGuardsTest.kt:138-139` | Untrue since this change, and known: AC-10 forbade editing them here | - | U-085 AC-9 (first two), U-085 SC-8 (third) |
| O-5 | Informational | `Test:501-531` | If an assertion throws between `startAndWait` and `finish`, the second thread is not joined. It is a daemon and ends once the lock is free | A failing test could be followed by a late write; a green run is not affected | None needed |
| O-6 | Informational | story, "For the owner, in short" | The present text says that after a backup "no SMS is waiting that the restore could pass over". That is too strong beside an unseen automatic backup | The replacement in `plan` 10.4 says it rightly | Orchestrator, at the close, as planned |

Framework tags. None is of an allowlisted type:

- W-1 — Classification: defer-justified — the texts are applied only by the change record after the commit, and the correction changes a meaning.
- W-2 — Classification: defer-justified — a missing guard, not a defect; story U-086 rewrites tests in this file.
- W-3 — Classification: defer-justified — the code is right by reading, and the plan discloses the gap.
- O-1 — Classification: defer-justified — story U-085, AC-7, carries it.
- O-2 — Classification: defer-justified — AC-4 fixes the text; the note belongs to the design.
- O-3 — Classification: defer-justified — a change of meaning in comments is outside the allowlist.
- O-4 — Classification: defer-justified — AC-10 excludes these places here.
- O-5 — Classification: defer-justified — depends on how a failing run ends.
- O-6 — Classification: defer-justified — replaced at the close.

## 1. The change, edit by edit

| Place | What it does | Item | Right? |
|-------|--------------|------|--------|
| `Prefs:99-147` | The selection: watermark, marker and record of the start, and a set that every writer adds to | 4, 8 | Yes |
| `Prefs:153-158`, five callers `:197`, `:218`, `:234`, `:265`, `:288` | Tells the running selections, then prunes. What is stored is as before | 8 | Yes. The only call of `prune` is here |
| `Prefs:167-172`; `RW:464-467` | The restore's raise, compared and written under the lock | 4 | Yes. Same value, condition and place after the insert |
| `Fetcher:54-58` | One reading at the start; `try`-with-resources ends the selection | 4, 8 | Yes |
| `Fetcher:59-64` | Comment on a run without a watermark | 5 | True |
| `Fetcher:110-136` | Late rows counted against what the run knows, and against the stored record | 8 | Yes. Whatever is stored has been told first, so `lateBefore` ≤ `lateStored` and `first` ≤ `remaining` |
| `Fetcher:141-143` | The run's own watermark for the forward query; no `LIMIT` while an entry lies above it | 4, 10 | Yes |
| `Fetcher:172-185`, `:207-218` | Order beside a raise; otherwise the old loop, which stops at the limit after the recorded rows are dropped | 8, 10 | Yes. Late and forward rows together never exceed the limit |
| `Builder:69`, `:109-122` | The watermark is a parameter; the query text is unchanged | 4 | Yes |
| `BW:440-448` | The new log line; dates only, no number and no text | 6 | Yes |
| `BW` comments; `K9MailTransport.java`; `MessageConverter.java` | Comments of AC-5 | 6, 7 | True. **In the two `mail/` files no statement changed** |

**No row twice.** Both queries of a run use `run.watermark`: the window ends at it (`<=`), the forward query begins above it (`>`).

**U-082's work is intact.** The seed and window queries are still strict. The window cursor is opened at `:116`, and the `try` that guards it begins at `:127` with nothing between that can throw. A forward query that throws leaves `forward` null, and the `catch` (`:154-158`) closes the window cursor: QA's F-1 order. A read error in either pass over the window rows goes the same way.

**Must not change, confirmed from the diff.** U-081's retry helper and U-083's start rule are untouched; the only changed statements in `BW` are the log line's. The MMS and call-log queries, watermarks and paths are unchanged. `buildQueryForDataType` keeps its signature; `getQueryForSMS` was private. No existing test is edited.

## 2. The lock

**`beginSmsSelection` (`Prefs:140-147`): one hold.** One `synchronized` block holds the three readings, the constructor and `add`. If a reading throws, nothing is on the list and the lock is released. No statement lies outside the block.

**`raiseSmsWatermark` (`Prefs:167-172`): one hold.** The block holds one `return` with the comparison and the `commit()`. Nothing in it waits or releases the monitor, so no other holder can write between the two.

| Reader or writer of watermark, record, marker | Under the lock? | Judgement |
|---|---|---|
| Append `Prefs:187`, examined row `:215`, seeding `:231` and `:251`, Skip `:262`, restore's entry `:284`, Reset and account removal `:316` | Yes, one hold each | Right |
| Selection: start `:141`, copy `:123`, end `:129`; raise `:168` | Yes | Right |
| `Fetcher:110`, stored record | No | One key, never torn; read before the look, so the look knows all it holds |
| `Fetcher:141`, `Builder:69`, `BW:443`, `getMostRecentSyncedDate`, `Preferences.isFirstBackup` | No | Single reads that nothing writes back, except the check at `BW:266` (O-1) |

**Callers of `setMaxSyncedDate` for the SMS type:** `BW:267` only (O-1). `BW:214` and `Prefs:185` serve MMS and calls. Skip can still set a lower watermark (`Prefs:267`); that is its purpose, and it holds the lock.

- **Can an entry be missed?** Not at the start: the record is read and the run put on the list in one hold. Not later: every method that adds an entry tells the list in the hold in which it stores. After the selection ends the run no longer needs to hear, because its rows are chosen.
- **Is the registration always removed?** Yes, on return and on every exception. The fetch does not suspend, so cancellation cannot fall inside it. A provider that hangs leaves the run on the list for that time: its set grows by one entry per restored SMS, and nobody is blocked.
- **How long can the lock be held?** For reads in memory, set arithmetic and one `commit()` (a file write). **No provider query, network call or suspension stands inside it, so a hung provider cannot freeze a restore or a Reset.** The Reset waits on the main thread for at most the holder's commit, or a few if other threads get the lock first. It took the lock at HEAD too; new is one short hold per restored row.
- **Lock order.** Only the preferences' own monitors are taken inside. On the main thread `commit()` calls the preference listeners under the lock, as at HEAD; the app's listener reacts to the "backup enabled" keys only and takes no lock.

## 3. The six cases

"Late" is an SMS less than six hours below the watermark that no backup has uploaded.

| Case | HEAD | Now | Outcome | Accepted kind? |
|------|------|-----|---------|----------------|
| (a) Restore between a backup's reading of the watermark and of the record | Recorded rows look late and are uploaded again; with a limit the late SMS is lost | The restore waits. Late and new SMS once. Watermark: the higher of both; the record is pruned to it and holds this run's uploads | **Better.** With a limit and more SMS waiting than places, one can be lost that HEAD kept | Kind A |
| (b) Reset at the same point | Marker gone, so the run seeds and then uploads every SMS | The Reset waits, then clears all three. The run uploads the late and the new SMS, which stores watermark, record and marker again; the next backup repeats the last six hours | **Better** for duplicates; **worse** for an SMS HEAD caught only by uploading everything | Not A to D. **Accepted by ruling 149** (`plan` SC-9) |
| (c) Restore raises while a backup with a limit has uploaded part of its rows | Chosen rows follow; the watermark stays at the higher date. SMS left waiting six hours or more below it are lost | The same | **Same** | Ruling 91 |
| (d) Two backups overlap, each choosing while the other commits | An SMS both chose is uploaded twice. If one prunes, the other uploads recorded SMS again | An SMS both chose is still uploaded twice. Recorded SMS are not; each hears the other | **Better.** Rarely worse with a limit, or if an upload ends early or an SMS appears late | Kind D, with B or C |
| (e) First backup after the upgrade seeds while a restore writes | The seeding is pruned against the raised watermark; seeded SMS are uploaded | They count as known; nothing is uploaded again. Marker written, record pruned | **Better** | - |
| (f) An SMS dated six hours or more below the newest backed-up one appears meanwhile | Lost, unless its date is above the watermark HEAD still had | The same; lost more often where the new code is already one newer SMS further | **Same**, rarely worse | Kind C |

**No High finding follows.** Case (b) is the only worse outcome outside the four kinds. It was accepted by its own ruling before the build and is described in the story's note for QA, addition (d).

**Are the kinds described rightly to the owner?** Yes, for his settings. Without a limit only B, and C together with D, can occur, and both texts describe exactly these. Kinds A and D on their own need a limit, which "with your settings" covers. The advice to press Reset only while no backup runs covers case (b). `plan` 10.4 is the better text (O-6).

## 4. The tests

**They drive the real code.** Backups run through `BackupWorker.doWork()`, restores through `RestoreWorker`'s insert loop, over the real preferences, fetcher, builder and merged cursor. The provider and the transport are doubles. Expected values are uploads and watermarks, not internals, except in the two tests that need reflection.

**The four tests with a second thread.** The order is forced by a hook on the reading of the watermark. `startAndWait` goes on only if the other thread has ended, or was `BLOCKED` 50 times in a row; otherwise the test fails. It accepts either, and the outcome tells them apart: under M-G9 the thread ends early and both tests fail. Waits are bounded (3000 looks, 60 s). See O-5 for a failing run.

**Shared state.** `SMS_SELECTIONS` is static, but a leftover entry would only be written to, and `selectionEndsWithTheFetch_…` would report it. The two added tests are sound: `forwardQueryThrows_windowCursorClosed` checks both the exception that leaves and the closed cursor, and `lookDuringAWrite_waitsForItsEntry` holds a real write inside the lock.

## 5. The injections, and what no test would catch

I recomputed all 28 injected texts from the orchestrator's copies: each old text stands once, each result has the logged blob, and each run's failing set equals the set written before the edit. All restores are logged.

**The gaps the developer names:**

| Gap | Does a fault that matters stay undetected? |
|-----|--------------------------------------------|
| Claim 7: four of five checks never seen failing | No. A `close()` only on the normal path would fail the checks after the exceptions |
| Claims 3 and 8: what the next backup uploads | No. The assertions are exact lists; only their failure was not observed |
| Claim 10: the MMS and call lines | No. Comparing the MMS date without the exception for its unit changes the line, and the list is exact |
| Claim 5: four writers not switched off singly | No. Each writer has an SMS of its own, and nothing stays in the record that could carry it along |

**Faults that all 1017 tests would still pass, by my reading:**

1. The condition `raised == watermark` removed from the shortcut (W-2).
2. The lock removed from Skip, or from the end of a selection (W-3); or taken on the instance in Skip.
3. The start or the raise split into two holds. No test can force that moment without a hook in production code.
4. Another plain `setMaxSyncedDate` for SMS that lowers the watermark. `BW:267` is one today (O-1).
5. `Fetcher:141` and `:142` swapped: a restore between them would be seen as a raise but not in the entries, so its rows could fill the `LIMIT`.
6. `apply()` instead of `commit()` in the raise. After a process death the watermark could be older than the restore's checkpoint; the entry written before the insert still prevents a second upload.
7. The two backup warnings reworded or deleted (known, U-085). C-6 will rely on their wording.

**These would be caught:** one writer that does not tell; a selection ended too early or never; the limit counted before the recorded rows are dropped; the lock taken on the instance in the start, the raise, the append, the examined row, the seeding or the restore's entry (those tests use separate preferences objects).

## 6. The runtime claims

All eleven have a design, a command and raw output that matches the evidence files, and each probe can fail. The two-thread claims (1, 2, 6) use a second thread where a lock decides. The others run the second operation at a point where the backup holds no lock, which is the true situation there. AC-1 to AC-4 and item 10 each have an entry; no runtime criterion is missing. There is no escape-hatch entry, so no claim is unverified. No probe writes outside this repository and its work folder.

**The figure 1,139,417.** The log cites it once, under "Not claimed", as the planner's model outside the build. The story and the plan call it orders built to provoke losses, not probabilities. The story's present owner text says "on a computer"; the replacement says "in a model on a computer", which is better.

## 7. What follows

- **Story U-086** removes D in its overlapping form, the double upload, and every kind where no restore runs. Beside a restore A, B, C and "one after the other" stay, as its table says. It relies on the selection and the lock staying, which is right. Its two tests to rewrite in this file exist under the names it gives; M-G11, M-G12 and M-G14 must run again.
- **Story U-085.** The places it cites in `Fetcher`, `BW:266-268`, `BW:368` and `RW:459` are at those lines in the built text. Its check on `chooseBesideARaise` matches the method.
- **The twelve corrections.** Each old text stands exactly once in its document. C-6, C-9 and C-10 are true to the code: the three phrases are at `Fetcher:120`, `:104` and `:330`, and a query without a cursor leaves no line only in the tolerant form. C-4 and C-11 need W-1; C-7 has the gap of O-2.
- **BUG-036, BUG-040, BUG-045:** not touched. A restore resuming from a leftover checkpoint behaves as before; its raise can now not lower a watermark a backup stored meanwhile. The new log line does not reach the screen.

## 8. What I checked, and what I did not

**Checked by reading:** the eight files, the seven production diffs against HEAD, the merged cursor, the record class, the restore loop, the bulk fetcher, the fixtures, the log, the evidence, the plan sections named in the task, the bug, the two follow-up stories. **Checked by script, outside the repository:** the 28 injected texts, their failing sets, the twelve document anchors. **Counted:** 1017 `@Test` in the working tree.

**Not checked:** nothing was built or run, so the survivors in section 5 are derived. The planner's model was not repeated. That WorkManager runs all workers in one process, how a real provider pages its rows and how long a commit takes on a phone are not verified here. Of U-070's and U-082's reports I read only the parts on this mechanism, and of the plan's older amendments mainly the tables.

## Phase Completion Report
---
story_id: "U-084"
phase: "review/code-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-084/review-code.md"
story_status: "in-progress"
current_build_phase: "review"
errors: []
notes: "No blocker; three Low findings: two waiting document corrections (C-4, C-11) misstate the upload order, and two test gaps go to story U-086. The lock was read and is right in both methods the plan left to this review."
---
