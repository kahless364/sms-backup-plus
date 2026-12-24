---
artifact_type: gate-result
gate: contract-verification
gate_id: "contract-verification"
checkpoint: plan-gate
story_id: "U-087"
verdict: PASS
severity: blocking
iteration: 1
agent: "Solution Architect (separate instance)"
timestamp: "2026-12-24T05:45:00Z"
artifact_reviewed: "sdlc/artifacts/build/sprints/sprint-025/U-087/plan.md (iteration 1, blob 4f63cb47230f7f515e7357db5b50c03d0fe6b381)"
base_commit: "c0c27c61"
contracts_checked:
  - CNTR-MODERNIZATION-001 (TLS socket factory)
  - CNTR-MODERNIZATION-002 (pinned certificate)
  - CNTR-MODERNIZATION-003 (secret store)
  - CNTR-MODERNIZATION-004 (scheduler, version 5, approved)
  - CNTR-MODERNIZATION-005 (the broadcast)
  - CNTR-MODERNIZATION-006 (state repository)
  - CNTR-MODERNIZATION-007 (mail transport)
  - CNTR-MODERNIZATION-008 (contacts port)
designs_checked:
  - DES-MODERNIZATION-005 (worker construction)
  - DES-MODERNIZATION-008 (Hilt)
  - DES-MODERNIZATION-014 (toolchain; D2, D3, D18)
requirements_checked:
  - REQ-MODERNIZATION-008
  - REQ-MODERNIZATION-014
  - REQ-MODERNIZATION-015
  - REQ-MODERNIZATION-016 and -017 (constraints)
blockers: 0
recommendations: 5
---

# Gate Report: contract-verification — U-087

## Verdict: PASS

- **Blockers:** none. No approved sentence is contradicted, and each binding one has a check in the plan or is kept by construction.
- **No object the app needs at its start is created later or never.** The four objects `App` injects are asked for in `Hilt_App.onCreate()` in both forms, and no injected constructor has a side effect (section 2).
- **The plan's comparisons do not show the wiring.** They show scopes, worker names and that nothing outside the component moved, but not which dependency goes where inside it. I gave the plan's tool a component with
  two workers' factories swapped, and it passed. Dagger's own check covers this, so it does not block; a reading of files the plan already saves closes it (**R-1**).
- **One statement of the plan is wrong:** two approved designs do speak about the block (**R-2**).
- **After the story no approved artifact needs a change record** (section 6).

**How this was checked.** Contracts, designs and requirements were searched for the terms of the brief; the passages found were read, not every document in full. `App.java`, the eight Hilt modules and the injected
constructors were read at `c0c27c61`. The generated component in the build folder was read; it has the hash U-071 recorded for I4 (`b3a885bd…`). The plan's three tools and its edit were taken from the plan into a scratch
folder: all four blobs equal the plan's. The mode `comp` was run there. No Gradle, build, test or device.

## 1. The sentences that bind this story

| # | Where | Sentence | Plan |
|---|-------|----------|------|
| 1 | DES-014 D3, `:768-774` | "`:app` compiles Java with `-Werror -Xlint:unchecked`"; "never remove `-Werror`, and never add an `-Xlint:-...` suppression" | **Kept:** 3.1 leaves the body as it is; I3 step 1 (`argdiff`), step 3 (failing compile). Not cited: R-2 |
| 2 | DES-014 D3, `:754-759` | "a JaCoCo class inventory at or above the baseline for every package"; "C-1 manifests equal and the C-2 R8 keep set equal"; "a complete KSP file list" | Kept: I3 step 1, rows AC-5 to AC-7 (`ksp-files` included). Written for the toolchain stories; used here as the method |
| 3 | DES-014 D18, `:1690-1702` | Gates G1 to G4, test count, manifests, "`.so` count = 0; entry-list diff explained" | Kept: I0 step 4, I2 step 3, I3 step 1 |
| 4 | DES-014, `:386-388`; REQ-015, `:63-64` | Hilt 2.60.1 at all five coordinates, androidx.hilt 1.4.0 | Kept: no version changes (L3, AC-8 check) |
| 5 | REQ-015 AC-13 (CR-016), `:165` | "zero failures and no more than 2 skipped tests"; the end count equals the start count plus added, minus deleted tests | Kept: I0 step 3, I4 step 1 (working tree, `--untracked`), section 8 on the commit: 1017 |
| 6 | REQ-015 AC-14 and Constraints, `:181`, `:218-221` | No floor lowered; JDK 25 stays; verification enforced | Kept: numstat `7 1` on one file; D5, D22 |
| 7 | REQ-015 Constraints, `:216-217`; REQ-014 `:228`; REQ-017 `:185`; REQ-016 `:142` | Backup, restore and scheduling behaviour "identical before and after" | Kept by construction (no source changes) and by the 1017 tests; see section 2 |
| 8 | DES-008, `:113` | `@Singleton`: "One instance, injected everywhere" | Kept: `comp` compares the names of the scoped bindings and their number |
| 9 | DES-008, `:115`, `:409-414` | Unscoped types: "new instance per request"; "the retry path still obtains a *fresh* store" | Kept by Dagger. `comp` would show an added `DoubleCheck`; it does not look for `SingleCheck`: R-1 |
| 10 | DES-008, `:207-218`; DES-005, `:362-368` | Workers get their dependencies through `@AssistedInject` and `HiltWorkerFactory`, configured by `Configuration.Provider` | Kept: no source changes; the worker map by IC-2 |
| 11 | DES-008, `:229-231`; REQ-008 AC-5 | "The dependency graph becomes **compile-time verified** by Dagger's annotation processor" | Kept: both variants are compiled from `clean` in run 4 |

**No sentence found** on start-up time, on the fast-init form, on `SwitchingProvider` or on eager creation of factories. DES-014 `:1761` says of performance only "Runtime: no expected change". The story therefore meets no
requirement on speed, and the plan claims none (section 5, "Not claimed").

## 2. The scheduler contract, and what is created when

**What CNTR-MODERNIZATION-004 says about creating workers.** Little: `:188-193` names the worker of each unique name, and `:470` hands the rest over: "Owns the `@HiltWorker`/`HiltWorkerFactory` wiring and the
`BackupScheduler` binding … This contract states only the injection points it requires." **It does not say that class names are persisted.** That stands in the source (`BackupTriggerWorker.kt:48-49`) and in the test
`ic1_hiltWiring_…`. The story and the plan (section 11) credit the contract with it: R-3. The constraint itself is right.

**Is IC-2 enough?** For finding a worker, yes: `HiltWorkerFactory` looks up the stored class name in the map, and the plan checks the key in the generated text, the name in the release dex and the name in `mapping.txt`.
For creating the right worker, no: the tool reads the key, not the factory beside it (R-1).

**The brief's statement on scoping is confirmed, with one addition.**
- *From U-071's saved lines* (`I14-fix-extracts.txt`; I3 `:503`, `:616-626`, I4 `:479`, `:567-581`): the same eight fields are wrapped in `DoubleCheck.provider(…)` in both forms. `DoubleCheck` makes the instance at the first `get()`.
  The difference is what it wraps: a factory object, or a `SwitchingProvider` that makes the instance when asked.
- *From I3's full component* (722 lines, hash `2d437f00…` as recorded; kept in U-071's work folder, not in the evidence): unscoped bindings give a new instance at each request, as in the eager form. The three assisted factories
  stand in a `SingleCheck`; that keeps the small factory object, not the worker. Each `create(…)` makes a new worker.
- *The wiring of I3 and of the present component, read side by side, is the same:* the three workers, `WorkManagerScheduler`, `WorkerEngineFactory`, `MainViewModel`, the transport factory, both maps and the four injections of `App` get
  the same dependencies in the same order. `App_HiltComponents.java` (the entry points) is equal between I3 and I4.
- *Counted in the source:* seven of the eight are app singletons, the eighth is Hilt's `ActivityRetainedLifecycle`. The sources declare ten `@Singleton` bindings. Nobody asks for `ContactsPort`, `IoDispatcher` or `DataTypePreferences`, so
  Dagger leaves them out, in both forms.

**What `App` expects from its start.** `injectApp2` calls `get()` for the state repository, `Preferences` and the scheduler and builds the `HiltWorkerFactory`. This happens in `super.onCreate()`, before `App`'s own code. The scheduler brings the
`SecretStore` with it. These requests are entry-point calls and do not depend on the form.

| Object | Constructor does | First made (both forms) |
|--------|------------------|--------------------------|
| `FlowSyncStateRepository` | creates two flows | at start |
| `Preferences`, `EncryptedPrefsSecretStore`, `WorkManagerScheduler` | store references; the encrypted file opens at first use | at start |
| `AuthPreferences`, `WorkerEngineFactory`, `SharedPreferencesCheckpointStore` | store references; the checkpoint file opens lazily | at the first worker that needs them |
| `ContactAccessor`, `MailTransportFactory` | nothing; the factory opens a transport per `create()` | per worker |

No constructor registers a listener, calls the scheduler or observes a setting. Those acts stand in `App.onCreate()` itself: the credential migration, `WorkManager.initialize`, the settings collector, the content observers. There is no
`@EntryPoint`, `Lazy<>` or injected `Provider<>` in the app. What the eager form does at start in addition is to create the generated factory objects, which run no code of the app.

**Run start, cancellation, Rule 4b.** Not affected: the check "auto backup is off" is the worker's own first step in `doWork()`, on the same `Preferences` singleton; cancellation is decided by the worker's job. The step 9a switch-off uses
`cancelWaitingAutomatic()` through the settings event, as Rule 4b says.

**Limit.** No unit test creates a worker through `HiltWorkerFactory`: every `setWorkerFactory` found in the tests names a test factory. The app's component itself does run in the tests: the three `$InstanceHolder` lines became covered at I4, and
`initialize` calls them. So the tests exercise the start, not the three workers or `MainViewModel`. The plan says so openly (section 5, second "not claimed" line); step 6 of 9a can show `BackupWorker` only.

## 3. The other contracts

| Contract | Touched? |
|----------|----------|
| 001 TLS socket factory | No. The factory is built inside the transport, not by Hilt |
| 002 pinned certificate | No. `MailModule` creates `PinnedCertStore` by hand per transport |
| 003 secret store | Wired: "`@Binds @Singleton SecretStore`" (`:50`). One of the eight scoped names |
| 005 broadcast | Receiver resolves the scheduler through `App.getScheduler`. Manifest compared |
| 006 state repository | Wired: "**application-scoped (`@Singleton`)**. There is exactly one instance per process" (`:48-49`). One of the eight |
| 007 mail transport | Wired as `MailTransportFactory`, unscoped, a fresh transport per run. Not among the eight: R-1 |
| 008 contacts port | Bound, but nobody requests it, so it is not in the component |
| Settings, restore checkpoint | No contract of their own. `Preferences`, `AuthPreferences` and the checkpoint store are among the eight |

**What the comparison can miss.** The dex comparison allows every difference inside the component, and the wiring lies only there. The class inventory does not hold the component at all. By binding kind:

| Kind | In this app | Seen by the plan's tools |
|------|-------------|---------------------------|
| Scoped | eight | yes, by name |
| Unscoped `@Provides` / `@Inject` | `MailTransportFactory`, `RestoreInsertInterceptor`, `ContactAccessor`, `MainViewModel` | **no** |
| Multibinding, workers | three keys | keys yes, factories **no** |
| Multibinding, view models | one key | **no** (the two `LazyMapKey` classes are compared, the map is not) |
| Assisted factories | three | **no**; at I3 they were nested classes of the `SwitchingProvider` |
| Entry points | `App_HiltComponents` and its interfaces | only as a line of kind `component`: allowed, never a stop |

**The trial.** In a scratch copy of the present component, the map entry of `BackupTriggerWorker` got the assisted factory of `RestoreWorker`. The cast there is unchecked, so javac would accept it. `comp … before <baseline>` printed
"scoped bindings equal the baseline's: 8" and `comp-exit=0`.

**Why this does not block.** The option changes how Dagger writes the code, not which binding it resolves, and the sources and Dagger's version are equal in both builds. A wrong wiring would be a fault in Dagger. The only earlier pair of both
forms, I3 and I4, has the same wiring (section 2). The plan's sentence "Same bindings, same scopes; shown by the scoped names, the dex comparison and the 1017 tests" (section 11) says more than those three show.

## 4. The build's own rules

- **Which sentence demands the flags:** DES-014 D3, row 1 above. It is the only approved text that names `-Xlint:unchecked`.
- **Does the plan test exactly that?** Yes, both halves. "Never remove": the three app tasks' argument lists must be equal, order included, and the failing compile shows that both flags act; the tag `[unchecked]` appears only with the lint option on.
  "Never add a suppression": the same equality shows it.
- **One small gap:** the tool's control asserts the two flags for `compileDebugJavaWithJavac` only. For the release task it shows "equal to before", not "contains them". The line is in `I0-args.txt` and only has to be read (R-4).
- **DES-008 `:240-243` is already out of date:** "`-Werror -Xlint:deprecation` fitness function … is preserved". Story U-003 removed `-Xlint:deprecation`; the comment in the block says so. Not this story's doing.

## 5. The front matter

`integration_contracts: []` is right. The framework's contract gate asks for an entry when a story consumes or produces an interface across a boundary; this story changes no interface and creates no component. U-071, U-072 and U-084 also have
an empty list. The field is read at planning (each listed contract must be approved) and by QA (the implementation honours the listed ones); listing CNTR-MODERNIZATION-004 would pass both and change nothing.
**Observation only: leave it.** The plan's own `contracts_verified` names the contract although section 13 says "status only"; this report supplies the reading.

## 6. At the close

**No change record is needed.** No design, requirement or contract says that the component is eager or records the loss; the search over both folders finds no mention of the form. Texts for the orchestrator:

| Text | Where | What |
|------|-------|------|
| BUG-037 | `sdlc/artifacts/stories/` | Close. "Inferred, not confirmed by any build" and "Root Cause Analysis" get a dated note with the two readings; AC-5 by 9a, or noted as open |
| Story U-073, AC-16 and AC-18 | its file, `:192`, `:194` | Line pointers move by six: `app/build.gradle:203` to `:209`, `:217-229` to `:223-235`. To be corrected with the hand-over of plan 9.4 |
| DES-014 | `:140`, `:583`, `:769`, `:1036`, `:1070`, `:1183`, `:2010`, `:2241` | Pointers into the same file from line 190 on. Dated readings, already off in part; no edit needed |
| DES-008 | `:240-243` | The `-Xlint:deprecation` sentence, false since U-003. Candidate for BUG-038 |
| DES-008 AC-4 | `:373` | "a worker test resolves dependencies through the factory": no such test was found. Older than this story; candidate for BUG-039 |
| CNTR-MODERNIZATION-004 | version 6, needed by U-086 | Optional: one sentence that WorkManager stores the worker's class name and that the three names stay |
| H-17, R27, H-12 | U-071's plan and log | History; not edited. The closing note stands in BUG-037 |

## 7. Recommendations (none blocks)

| Id | Place in the plan | Point |
|----|-------------------|-------|
| **R-1** | I3 step 2; claim R3; section 11 | Read the wiring once, without a run. From `I0-component-debug.java` and `I2-component-debug.java`, write a table into the log: each provider of the singleton component, the three assisted factories, the worker map (key **and** factory) and the view model map, with the type made and its dependencies in order, before and after. Note any `SingleCheck` and what it holds. The code reviewer can do it instead. The expected text exists: I3's component in U-071's work folder; if I2's equals it but for the `…OfListenableWorker` names, one line in the log is enough. Otherwise word section 11 as "same scopes; the wiring rests on Dagger's resolution of unchanged sources" |
| **R-2** | Section 11 | "No approved requirement, design or contract names … this block" is not true: DES-014 D3 (`:768-774`, also `:1183`) cites the block's line and gives the rule that AC-4 tests. Name it there and in the log's AC-4 entry. The part on the fast-init form is true |
| **R-3** | Section 11 | Give the source comment `BackupTriggerWorker.kt:48-49` and DES-008 `:114` as the source of the class-name constraint, not CNTR-MODERNIZATION-004 |
| **R-4** | I1 | Also read `-Werror` and `-Xlint:unchecked` for `compileReleaseJavaWithJavac` in `I0-args.txt` and log the two lines |
| **R-5** | I3, "Into the log" | List any `App_HiltComponents` class among the differing ones separately. The file was equal between I3 and I4, so none is expected in the debug dex; one that appears needs its own cause |

R-2 to R-5 are wording or reading and need no new run or tool. If the plan is not amended, the orchestrator can pass R-1 to R-5 to the developer and the code reviewer in the brief.

## 8. Not verified

- That the edit brings the form back, and what the new component looks like: the build shows it.
- The plan's reading of Gradle's and Hilt's plugin code (1.3), its tools beyond the blobs and `comp`, and section 9a apart from Rule 4b: for the plan review.
- That Hilt 2.60.1 writes the fast-init form as 2.59.2 did: I3's component is from 2.59.2.
