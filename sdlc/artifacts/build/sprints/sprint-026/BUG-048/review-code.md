---
artifact_type: review-code
story_id: "BUG-048"
verdict: "PASS"
agent: "Code Reviewer"
timestamp: "2026-12-27T15:40:00Z"
blockers: 0
warnings: 5
---

# Code Review: BUG-048

## Verdict: PASS

No Critical, no High, no Medium finding; five Low ones, none of which needs a change before the device check. The code does what CNTR-MODERNIZATION-003 and CNTR-MODERNIZATION-004 (Rules 4, 4a, 4b) ask. I found no order of threads in which the mark goes and the automatic backups stay unregistered, other than the known limit (the process ends in between).

**Basis.** `git diff f909de9e HEAD -- app` at `9099daef`: six changed and four new files, read as they stand, with their callers and callees. Read and traced by hand; **no build, no test and no device run by this review.** Recomputed: the `@Test` count, the comparison of the tree with the plan, figures of the log (below). Read in compiled code: how `security-crypto` 1.1.0 opens its file, `contains`, `getAll` and the reading of a value.

Short names: "store" is `app/src/main/java/com/zegoggles/smssync/preferences/EncryptedPrefsSecretStore.java`; "start" is `app/src/main/java/com/zegoggles/smssync/CredentialStoreStart.kt`; "App" is `app/src/main/java/com/zegoggles/smssync/App.java`; "gate" is `app/src/main/java/com/zegoggles/smssync/preferences/CredentialMigrationGate.java`; "log" is the implementation log beside this file.

| Aspect | Status |
|--------|--------|
| Contract compliance | Conforms |
| Test coverage | 29 new tests, each seen failing under at least one fault; the start class is covered 20 of 20 lines |
| Code quality | Good. One early return instead of two, one class of 62 lines with one public method |

## Findings

### Critical

None.

### High

None.

### Medium

None.

### Low

- **L-1. The step's log line says "registered again" also when nothing was registered.** Start, `:60`. The line stands after the `if (preferences.isAutoBackupEnabled)` block, so it is written with auto backup off too, and with both schedules at "Never". The plan review saw it (its O-3); no ruling names it. No test reads this line. The device check only asks that the line is absent, so it is not misled. **Expected:** when the file is next touched, a text that is true in every case, for example "the store opens again; asked for the automatic backups as the settings say". — Classification: defer-justified — a log text, not one of the four allowed types; the plan was built as ruled.

- **L-2. Two comments in the store's class that this change left are untrue.**
  - `:28-31`: the old values must be buffered before the encrypted store is created, "otherwise the library would attempt to decrypt pre-existing plaintext entries and throw". In the compiled library `create()` reads only its two key sets, and `contains()` and a read look up one encrypted name. Only `getAll()` decrypts every entry. The sentence also contradicts the new comment at `:213-214` and the marker branch, which works on exactly such a file. A developer who believes it will think the tidying up cannot work.
  - `:329-331`: "Callers (e.g., `SmsBackupService`) may gate backup operations ... Future UI layers may surface a user-visible warning". That class no longer exists, and scheduler, view model and `App` do this today.

  **Expected:** the first says that `getAll()` (and so `clear()`) is what fails beside a readable entry; the second names the three readers, as the contract does. BUG-042 opens this file again. — Classification: defer-justified — neither reference was orphaned by this diff, and the cure rewrites what the comments say about behaviour.

- **L-3. The sketch in the gate's javadoc shows the old call.** Gate, `:32`: `preferences.migrate();` inside `executor.submit`. `App` now calls `credentialStoreStart.run()` (App, `:218`), which calls `migrate()` and may post the step before the gate is signalled. The plan corrected `:50-53` and `:118-119` of this file and not the sketch. **Expected:** `credentialStoreStart.run();   // the migration, off the main thread`. — Classification: defer-justified — the named method still exists and is still called, one level deeper, so it is no dangling reference.

- **L-4. An exception of the migration leaves no trace.** App, `:212-227`. `submit()` keeps the exception in the `Future`, and in the app nobody asks that `Future`; only tests do. **This is as before the change:** the old code dropped the `Future`. It matters a little more now, because the start is what lifts a block: if something throws before the mark is removed (for example `contains` at store `:257`, which throws if the name cannot be encrypted), the mark stays and the log says nothing. How likely that is after a successful opening I cannot say; I know of no such case. **Expected:** a `catch (RuntimeException e)` in the runnable that logs the exception's class name, not its text. A candidate for BUG-042. — Classification: defer-justified — behaviour of earlier code, and a new catch needs a test of its own.

- **L-5. The numbered steps in `migrateFromPlaintext()` stand in the order 2, 1, 3, 4.** Store, `:220`, `:256`, `:263`, `:274`. The numbers follow the contract, where the marker comes first; the code must read the old values first. With the former first early return gone, nothing at the top explains it. **Expected:** one half-sentence at `:220`, "before step 1, which needs the open store". — Classification: defer-justified — a matter of readability, not of a false reference.

## What I Checked

### The start, its threads and exceptions

- **`App.onCreate` itself gains nothing that can throw or wait.** The constructor of the start stores five references; Hilt has filled all of them before the body runs (`secretStore` by the binding in `SecretModule`, which `MainViewModel` uses already). No file is read on the main thread.
- **The mark before and after** is read through the injected store object and written by another one. Both go through the application context to the same preferences object, so a `commit()` that has returned is seen.
- **The migration throws:** the `finally` in the start posts the step if the mark has gone; the `finally` in `App` signals the gate and shuts the executor down. Both hold for an `Error` too. The exception is then lost (L-4).
- **The step is posted before the gate opens.** It reads settings and the mark, no credential, so it cannot wait for the gate.
- **WorkManager is ready when the step runs:** it is initialised further down in the same `onCreate`, on the main thread, and the step can run only after `onCreate` has returned.
- **The step throws:** an exception there ends the app, as it would in the settings event, which makes the same calls. I found none that is to be expected: the settings getters fall back to defaults on an unreadable number, and WorkManager reports a failed registration in its result and not by throwing. If it did happen, **there is no crash loop:** the mark has gone, so the next start posts nothing. The registrations would then be missing as in the known limit.
- **No leak.** The executor's one thread ends after `shutdown()`. The finished `Future` stays in a field of `App` for the life of the process and no longer holds its task. No listener or collector is added in the app.

### The order of the events

The settings event, the screen's check and the step run on the main thread (`FlowCollectHelper.kt`, `Dispatchers.Main.immediate`; `MainActivity.onCreate`). The step is posted only after the mark has gone. So the last of event and step always registers without being refused. All callers of `emitState` are in `MainViewModel`, on the main thread, and in the step; so reading the state and then writing it cannot overwrite a newer one.

A regular backup that is running is not stopped: the step uses `UPDATE`. At "Never" the step cancels a leftover regular backup, by Rule 4a.

### The store

- Reading a missing or undecryptable value gives null, so the marker branch keeps an old entry in both cases, and the migration branch writes the old value in both.
- "Nothing writes the readable entries any more" (`:265`) is true: the only other class with a plain file uses another file name and is created nowhere, and the password field of the settings screen is not persistent.
- The migration looks at the store and then commits. A password saved by hand between the two would be replaced by the old one. The window is the length of that one method at the start; I count it as theory.
- The commits' answers are not looked at: settled (SC-2 of the bug record).

### Against the plan

`bug048.py check` says `ok` for all ten blocks. A comparison of my own finds no added or removed line of the production files that is not in section 3 of the plan. Nothing ordered is missing, and nothing is there beyond it. No existing test, build file or coverage floor is in the diff.

### The tests

- **Do they prove what their names say?** Yes. The four orders of the settings event are forced through the main looper. The screen test looks at the text of the real status row. The test of the real `App.onCreate` shows thread, order and the call itself.
- **The guards** are marked as such, and each was seen failing under a fault (log and `mutation-log.md`).
- **Stability.** No sleep and no race of their own: `setUp` waits for the end of the migration that Robolectric's `App` starts, the store's files have names of their own, no worker starts, and every wait on the migration ends after 30 s. The one assertion that goes blind if a log text is reworded is known (ruling 260 (3), BUG-038).
- **The limit that remains:** the double keeps readable and encrypted entries in one file, as the library does. It does not copy the library's `clear()`, which fails beside a readable entry (known, to BUG-042).

### Comments and readability

Apart from L-1 to L-3 and what is settled (the lines that say "credentials in plaintext", `strings.xml:85`), I found no untrue comment among the new and changed ones. The names say what the methods do. The class comment of the start is long for 25 lines of code, but the order of the threads is not visible in the code and belongs there.

### Two figures of the log, and more

| Figure in the log | Evidence | Result |
|---|---|---|
| `com.zegoggles.smssync` 42 of 49; `CredentialStoreStart.kt` 20 of 20; `preferences` 534 of 617 without test helpers | `I1-coverage.txt`, `I1-floors.txt` | Right |
| 30 of 30 faults match, 29 s to 55 s each | the thirty `F-*.txt` files, counted | Right |
| "two of them also under F-3" (Runtime Claims, 1) | `mutation-log.md`, row F-3 | Right |
| `@Test` count 1225, then 1254 | counted at `f909de9e` and `HEAD` | Right |

### The lint baseline entry that no longer occurs

**It does not matter, and this story did not cause it.** `ObsoleteLintCustomCheck` (`app/lint-baseline.xml:5`) names the lint checks of `lifecycle-runtime-ktx` 2.6.2, which the newer lint could not load. Story U-073 raised that library to 2.11.1, and the finding has been gone since then (`sdlc/artifacts/build/sprints/sprint-025/U-073/evidence/W-lint.txt` has the same hint). That is an improvement: the two checks run again. An entry that matches nothing hides nothing and is only a hint, although warnings are errors here. The figures agree: 51 entries, 50 filtered. Story U-093 removes the entry (its AC-4). Nothing to do here.

## Checklists

### Patterns Verified
- [x] Follows existing code patterns
- [x] Error handling is appropriate (L-4 for what was there before)
- [x] Tests cover new functionality
- [x] No hardcoded values that should be configurable
- [x] No unnecessary complexity

### Integration Verified
- [x] New code is reachable: `App.onCreate` makes the start (App, `:208`) and calls `run()` on the migration's thread (`:218`); `run()` posts `storeOpensAgain()`
- [x] Registries: none needed; the `SecretStore` binding exists
- [x] No signature of an existing function changed
- [x] No dead code introduced
- [x] Integration path documented in the log

### Regression Check
- [x] Capabilities Inventory present; each RETAINED item found at the cited lines
- [x] Both INTENTIONALLY REMOVED items cite a criterion (AC-1; AC-4 (b))
- [x] Nothing missing from the inventory, compared with the removed lines of the diff

### Contract Verification
- [x] Readers of the mark: scheduler, view model, start; key and file unchanged
- [x] Readers of the published state: the status row draws `INITIAL` of type `MANUAL`; `MainActivity.onBackupStateChanged` does nothing with it
- [x] No mismatch found

### Runtime Claims Verified
- [x] Inventory read: four claims
- [x] Claims 1 to 3 have a probe with raw output, and each was seen failing. Their design is adequate for what they claim: forced orders on the thread the app uses, the real `App.onCreate`, and the state after an interruption. Claim 3 kills no process, and says so
- [x] Claim 4 is resolved by the escape hatch. The reason is specific: no key store in the unit tests, and no permitted way to bring about the failure on a device. It names the narrower probe that exists
- [x] Complete against the runtime criteria: AC-2 and AC-3 (claims 1, 2), AC-6 and AC-7 (claim 3), AC-1 on a phone (claim 4)
- [x] No probe wrote outside this repository, by the log and the tool's text
- [x] **UNVERIFIED, disclosed:** that after a failed opening of the real key store the next start lifts the block (claim 4)

## What I Did Not Examine

- I ran no build, test, fault or device check. Statements about run time are from reading or from the evidence files named.
- WorkManager's own code: that a failed registration does not throw, and that its cancels and registrations take effect in the order of the calls, I take from the plan (its fact 8) and from the scheduler's code.
- Hilt's generated code; that the new field is filled rests on the gate's build and on the test of `App.onCreate`.
- `tink-android`; the class files of the encryption library beyond the methods named above.
- The texts of `faults.md`; I read what the faults do, not each hunk. Of the evidence files I read the figures, not raw Gradle logs, which are not kept in the repository.
- The merits of rulings 256, 258, 259 and 260, and security questions as such.

## Phase Completion Report
---
story_id: "BUG-048"
phase: "code-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-026/BUG-048/review-code.md"
story_status: "in-progress"
current_build_phase: "review"
blockers: 0
warnings: 5
errors: []
notes: "No Critical, High or Medium. Low: L-1 the step's log line says 'registered again' also with auto backup off (CredentialStoreStart.kt:60); L-2 two untrue comments left in EncryptedPrefsSecretStore.java (:28-31, :329-331); L-3 the sketch in CredentialMigrationGate.java:32 shows the old call; L-4 an exception of the migration leaves no trace (App.java:212-227, as before the change; candidate for BUG-042); L-5 step numbers out of order in migrateFromPlaintext(). Tree equals the plan. The unmatched lint baseline entry does not matter: gone since U-073, removed by U-093 AC-4. UNVERIFIED, disclosed: the real key store. Nothing was built or run by this review."
---
