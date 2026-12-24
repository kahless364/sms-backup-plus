---
artifact_type: plan-review
story_id: "U-087"
gate_id: "plan-review"
checkpoint: "plan-gate"
verdict: "PASS"
agent: "Solution Architect (separate reviewer instance)"
timestamp: "2026-12-24T05:37:29Z"
iteration: 1
reviewed_artifact: "sdlc/artifacts/build/sprints/sprint-025/U-087/plan.md (blob 4f63cb47230f7f515e7357db5b50c03d0fe6b381, iteration 1, working tree)"
base_commit: "c0c27c61"
blockers: 0
observations: 4
---

# Plan Review: U-087 (plan iteration 1)

## Verdict: PASS

No blocker. Three Should (F-1 to F-3), five Could, four observations.
Every criterion has a check that tests what the criterion says, and the reading and its proof are sound.
The three Should are places where a correct run could be judged wrongly: an unusable reading taken for a refuted cause, a coverage value that ruling 179 accepts but the tool refuses, and a device log that has already lost its beginning.
I find none of the five accepted scope concerns (ruling 179) wrong on the facts.

**How it was checked.**
- I read the story, the plan, and the reused tools as far as this plan calls them, and extracted the three new files from the plan in a scratch folder outside the repository. Their blobs are those of section 3.2, and `bash -n` passes.
- I applied the edit to a copy of `app/build.gradle` and ran `comp`, `form`, `dex` and `apk` on the build output already in the checkout, and `args` and `cov` on made-up inputs.
- I read the class files of Gradle 9.9.2 and of the Android plugin 9.5.2, and the sources and class files of the Hilt plugin 2.60.1.
- I ran no Gradle, test, device or network command. I did not repeat the plan's full replay (its section 10, T4 to T10); that part rests on the plan's own record.

## Findings

| # | Severity | Where | Finding | Suggested correction |
|---|----------|-------|---------|----------------------|
| F-1 | **Should** | I2 step 4 (line 609) and step 2 (line 606), against D4, D6, D7, D8a (lines 750 to 755) | Step 4 says AC-2 is met when both tools end with exit 0, "otherwise D7": roll back, story stopped, cause refuted. But the tools exit 1 for other reasons too. `args … after` stops when a task is not `UP-TO-DATE` although both Hilt tasks have the option (reproduced: `fast-init=1` five times, `args-exit=1`). `comp … after` stops when debug and release differ, a scoped binding differs or a worker is missing from the map. The first is D4's case ("does not count"), the others are AC-3's or IC-2's stop. D6 (`ev87` prints another exit than 0: stop, tree left as it is) also matches when the form is missing, which is D7's case. In step 2, "If Gradle fails: D7" is wider than D7, which names a failed compile at a Hilt task. A wrong choice here records a sound cause as refuted, or leaves the edit in place when it must go back | Step 4: "**D7 applies only if** a Hilt task shows `fast-init=0` in a complete reading, or a component shows `SwitchingProvider=0`. Any other `STOP` line goes to its own row (D4 for the reading, D8a for the component); the edit then stays." Step 2: "If a Hilt task fails to compile: D7; any other failure: its own row (D19 to D22, D26)." D6: "except where D3, D7 or D8a applies" |
| F-2 | **Should** | `u087_check.py`, mode `cov` (line 428); D15 (line 762); SC-2 (line 811) | Ruling 179 accepts every `activity` value from 188 to 198 if only the ten named lines differ. The tool still accepts 188, 197 and 198 only. Reproduced with one ruled line and 196 of 1008: `STOP package activity reads 196/1008`, `cov-exit=1`. `cmp87` then ends `bad=1 good=33`, and D15 sends the developer back to the open SC-2: a stop the orchestrator has already ruled out | Change the tool: for `activity`, accept `n/1008` with `188 <= n <= 198` (the lines themselves are judged above it already), and print the value. New blob in 3.2 and in I0 step 1; D15 and SC-2 name ruling 179. Without a tool change: D15 says that this one `STOP` line, with no `NOT RULED` line, is accepted and `bad=1 good=33` is then the good result |
| F-3 | **Should** | 9a, step 5 (line 852) | The log is read once, after four installations and at least 46 starts. U-071's launch check counted 3,253 lines for one installation and one start, so the device's log buffer has very likely dropped the first series by then (an inference from that figure). The step expects only `crash=0`; `log` also prints `mark=`, and `mark=0` means that the beginning is gone and `crash=0` proves nothing. U-083's rule "When a reading counts" is not part of the shell block this section takes over. The counts of `Hilt`, `dagger` and the rest "on the app's lines" have neither a command nor an expected value, and the process id changes with every start. AC-9 asks for "no crash and no Hilt error" | Take the log per start or per series, not at the end: for example in `start1`, `t=$(dt)` before the start and `logcat -d -v threadtime -T "$t"` appended to one file in `OW` after it. State that a reading counts only with its mark in it; else "not conclusive". Give the count command (the app's lines found through the process id noted at each start) and the expected `0` for the five error words; `StrictMode` is a number only |
| F-4 | Could | 9a, `series` (line 841) and step 2 | `put` waits 15 s after the installation without a touch. If the emulator's screen has gone off, `am start` does not wake it; the start may give no figure, or one of another kind. Never a false pass, but a lost series (the same point as F-3 of U-083's review) | `"$ADB" -s $SER shell input keyevent KEYCODE_WAKEUP` at the start of `series`, and before the screen is opened in steps 2 and 6. A key press, no system setting |
| F-5 | Could | Section 5, R7 (line 667), "Not claimed" (line 678); 4.0 (line 542) | The dex comparison leaves out more than debug information. `dexdump -d` prints no annotations and shows switch tables and array contents only as "packed-switch-data (6 units)" (seen in the present debug APK). A class that differed only there would be called equal. With unchanged sources this is not expected, but "every other class is equal method by method" says more than the probe observes | Name the three in "Not claimed", in R7's **Limits** and in 4.0: annotations, and the contents of switch tables and array data, are not compared |
| F-6 | Could | 2.3 (line 100) | "Gradle itself compares every input of the task, its arguments and those of its providers included" is not exact. `getAllCompilerArgs()` is `@Internal`. Tracked are `compilerArgs` (`@Input`) and the providers (`@Nested`) through their own annotated properties. For the five tasks this is enough (section 2 below); only the **path** after `--system` is not tracked | Replace the sentence by what is tracked, with the three provider classes, and say that the `--system` path is covered by `argdiff` and not by the up-to-date check |
| F-7 | Could | `read87` (line 470), and `gate` followed by `ev87` | If `grun` refuses because the log exists, `read87` goes on, reads the **old** log and can end `args-exit=0`; only the line `grun=STOP` above it shows that no run took place | In `read87`: `[ -e "$WORK/logs/$k-args.log" ] && { echo "read87=STOP log exists"; return 1; }` as its first line. In I0 and I2: `ev87` only after a line `net=ok exit=0` of this very run |
| F-8 | Could | Section 6, resume table (line 734); section 8 (line 777); 9.2 and Verdict (lines 811, 941) | (a) The files a later session needs omit `logs/I0-gates.log`, which `ev87 I2` reads for the warning comparison. (b) The commit list does not name `plan.md` and `plan-review.md`. (c) SC-1 to SC-5 still read as open | (a) Add it. (b) Add both, or say that they are committed with the gate. (c) Name ruling 179 |
| F-9 | Observation | Comment text, 3.1 | The comment states the mechanism as fact. Two builds will show that the edit brings the option and the form back; the order of the two callbacks (C-5) stays a reading. The log says so (line 670), and the comment goes if I2 refutes it. Acceptable | None needed. If wished: "by reading the plugin's sources" |
| F-10 | Observation | AC-5, `judge` (lines 198 to 204) | The tool lists differences class by class, with the number of lines gone and new, not line by line. The rule "belongs to an allowed class" is fully tested; "each difference is listed with its cause" is met at class level | None needed; the log says "by class" |
| F-11 | Observation | D7, roll-back (line 613) | After it the tracked tree is provably at the start state (`rs` compares the blob, `state87` shows an empty numstat and porcelain). The build folder is not, and the plan says so | None |
| F-12 | Observation | Section 4.0 | `gradle.properties` has the configuration cache off by default, and the plan's runs pass the switch explicitly. With the cache on, the listeners would be reported as a problem. A later user of the init script needs the switch too | One line in the init script's header |

## 1. Completeness against the story

| Criterion | Planned at | Judgement |
|-----------|------------|-----------|
| SC-1 to SC-4 | I0 step 3 | Met. The values I could read at HEAD agree: three stories `done`, the blob, one old line at `:190`, five Hilt lines, no `fastInit`, 1017 tests, LF |
| SC-5, SC-6 | Rulings 178, 179; 9a | Met |
| AC-1 | I0 steps 4 and 5, I1 | Met; see 2 |
| AC-2 | I2 | Met, with F-1. "One cure only" holds: no row offers a second one |
| AC-3 | `comp`, `i3form`, D8a | Met. Counts, scoped names and the eleven recorded lines of I3 are compared, and an unexplained line stops the story |
| AC-4 (a), (b), (c) | `argdiff`; `inject87`; `kwarn`, `javac` | Met. `argdiff` compares order and content; both warning tools stop as `BLIND` on a log without warnings; new notes are counted by `cmp87` |
| AC-5, AC-6 | `cmp87` | Met, with F-5 and F-10 |
| AC-7 | `cmp_t`, `cov`, `bound`, floors | Met, with F-2 |
| AC-8, IC-3 | I2 step 1, I4 step 1, section 8 | Met. `7 1` as ruling 178 has it |
| AC-9 | 9a | Met, with F-3 and F-4 |
| IC-1, IC-2 | `form`, `comp`, `workers` | Met. On the present build `form … before` reads 0 nested classes and each worker name once dotted and once slashed |

The map in section 12 is correct.

## 2. The reading

- **It configures nothing early.** The script calls no task container. `beforeTask(Closure)` and `afterTask(Closure)` are present in Gradle 9.9.2, deprecated, and not marked for removal. In the byte code they add the closure to a listener list and notify a registration listener. What that listener can do outside the configuration cache is to print a deprecation line, not to fail. A closure with one parameter gets only the task: the dispatcher cuts the argument list.
- **The argument list is complete when it is read.** `getAllCompilerArgs()` joins `compilerArgs` and every provider's `asArguments()`. The listener runs directly before the task, after its dependencies.
- **The proof "does not disturb" is sound.** The question was whether a changed provider argument could leave a task up to date:

| Provider | What Gradle tracks |
|----------|--------------------|
| `HiltCommandLineArgumentProvider` 2.60.1 | All five constructor values are `@Input`, `enableFastInit` among them; the arguments depend on nothing else |
| `CommandLineArgumentProviderAdapter` (Android plugin 9.5.2) | Class names and arguments, both `@Input` |
| `JdkImageInput` (sources of 9.5.1) | The two files of the image as `@Classpath`; not the path that is printed (F-6) |

  A provider that is added or missing changes the nested inputs as well. Run 3 shows the other result.
- **The control is sound.** `-Werror` and `-Xlint:unchecked` must be there for `compileDebugJavaWithJavac`, and the three other tasks must show the fast-init option at I0. U-072's evidence shows that option at the unit-test compile.
- **Outcome words.** The script prints Gradle's skip message (`UP-TO-DATE`, `FROM-CACHE`) or `EXECUTED`. The build cache is off in every run (`--no-build-cache` in `grun`), and the tool accepts only `UP-TO-DATE` in runs 2 and 5.

## 3. The edit and the roll-back

The old line occurs once, at `:190`. The edit gives blob `82cc027eb313c39f774b33c440972c0ef26ecd74` and numstat `7 1` from `c017a4d9…`; a second call refuses. The block's body, condition and comments are byte-equal. `rs` restores this one file from HEAD, compares the blob and checks the porcelain.

## 4. The comparisons

- **No APK hash is compared across builds.** The hashes only identify the two files for the device step.
- **Blind passes.** `eqf` refuses missing or empty files. `r8` and `dex` need at least 100 classes, `dex` also needs the component among the differences: the same APK twice gives `BLIND`, reproduced. `apk` refuses an empty archive and `cov` an incomplete input. The count `good=34` catches a check that did not run; I counted the 34 lines from the text of `cmp87`.
- **AC-4 (b).** The copy comes from `git archive` without build output, in the work folder, which the shell block refuses inside a repository. The call on a raw `List` is on line 3, both messages are searched at the start of a line, and the checkout's fingerprint is compared.

## 5. Decision table, runtime claims, counts

- Every case the brief names has a row: refusal (D21), forced refresh (4.0, D21, D22), Robolectric lock (D19), busy daemon (D23), cut-off run (D20), vanished tool (D24). D7 has the right order: readings, roll-back, report, stop. The overlap is F-1.
- Each of R1 to R8 has a probe and names where the other result is seen. Only R7 says more than its probe observes (F-5). Nothing the criteria claim at run time is missing.
- Six runs with two gates of about three minutes are realistic for one session. The hand-over works, with F-8 (a). The 77 evidence files agree with the functions that write them.

## 6. The device step

- **Installing the baseline over the changed build** works with `install -r`: same version code, same debug key when both are built on this machine, and the data stay. A lower version code would be refused, an equal one is not.
- **Ending the process.** HOME, a wait, `am kill`, then an empty `pidof` and `LaunchState: COLD` are the right signs. `first` is excluded by the summary script. The fall-back through `run-as` needs a debuggable build, which both are.
- **The settings** are read, switched, put back and read back. No password and no system setting is needed. `put` flushes and waits after every installation; step 7 does so before a shutdown.
- "Not run" is defined and leaves BUG-037's AC-5 open.

## 7. Consistency

Blobs, numstat, 1017 tests, 614 and 722 lines, and the run numbers agree wherever they are stated twice. The commands after the commit give AC-8's check in its commit form.

## Artifacts Consulted

| Artifact | Path | Purpose |
|----------|------|---------|
| Story, plan | `sdlc/artifacts/build/sprints/sprint-025/U-087-hilt-component-back-in-its-fast-init-form.md`, `…/U-087/plan.md` | In full |
| BUG-037 | `sdlc/artifacts/stories/BUG-037-hilt-component-lost-its-fast-init-form-since-hilt-2-60-1.md` | Description and criteria |
| Tools | `…/U-072/evidence/tools/` (`s72.sh`, `check72.py`), `…/U-071/evidence/tools/` (`r8_check.py`, `inv_check.py`, `scan.py`), `…/sprint-020/U-063/evidence/tools/sanitize.py` | The functions and modes the plan calls |
| Evidence | `…/U-071/evidence/I14-fix-extracts.txt`, `…/IC4-launch.txt`; `…/U-072/evidence/I0-javac.txt` | Record of I3 and I4; launch record; the option in the variant's list |
| Plan of U-083, section 9a; plan of U-071, section 10.1 | `sdlc/artifacts/build/sprints/sprint-025/` | Shell block and pre-check |
| Build files | `app/build.gradle` (lines 180 to 262), `gradle.properties`, the wrapper properties | The block; settings |
| Gradle 9.9.2, Hilt plugin 2.60.1, Android plugin 9.5.1 and 9.5.2 | Read only, from the local cache | Section 2 |

The approved requirements and designs were not read again. For them this review relies on the plan's section 11.
