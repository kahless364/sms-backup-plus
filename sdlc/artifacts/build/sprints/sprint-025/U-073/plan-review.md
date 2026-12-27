---
artifact_type: plan-review
story_id: "U-073"
gate_id: "plan-review"
checkpoint: "plan-gate"
verdict: "PASS"
agent: "Solution Architect (separate reviewer instance)"
timestamp: "2026-12-27T01:00:00Z"
iteration: 3
reviewed_artifact: "sdlc/artifacts/build/sprints/sprint-025/U-073/plan.md (blob 46d399f7451043f41fd666b5062c6f240113596b, 1843 lines, iteration 3 with Amendments A1 and A2, working tree; tools u073.py e57468a3eac55df8c5be7166f916ccddde50460a, s73.sh 459a60eef4680124f49416b5752b2026ae9739b0)"
base_commit: "0c31586c"
blockers: 0
shoulds: 3
coulds: 0
observations: 2
---

# Plan Review: U-073 (pass 3, limited to Amendment A2)

## Verdict: PASS

**The Blocker of pass 2 is cured, and so are its four Shoulds, but for the two rests in S3-2 and S3-3.** I found no way to commit an added checksum that was not compared, and no good increment that is refused. Three Shoulds remain. None needs another round: each is a line in the developer's brief.

## For the developer's brief

**S3-1. Before every `commit73` that names the verification file, the proof record is good.** `commit73` asks for the comparison of what was **added**. It does not ask for the additions-only proof. With one of these in the file before `pub` runs, `pub` ends well and the commit is made (run): a second, uncompared checksum for a listed file (`also-trust`), a `<trust>` entry, a removed component. `proof` shows all three (run) and row D6 stops on them, so only an overlooked line lets them through. In the brief, before each of the six commits:

```bash
[ "$(grep -cxE 'vm-proof-exit=0|also-trust=0' $E/$K-vm-proof.txt)" = 2 ] && echo "proof good" || echo "STOP: row D6"
```

`proof $K` is repeated after every writer pass, as 7.0 has it. (For W, `K=W`.)

**S3-2. A lost rule that names the app, the mail library or a component is a stop, although the tool says only `[NOT-FORECAST]`.** Section 3.7 says that the tool marks "a rule that names a package of the app" `[STOP]` itself. That is so for new rules; for lost ones it is not (run: `- -keep class androidx.work.impl.foreground.SystemForegroundService …`, and the app's whole rules file gone: every line `[NOT-FORECAST]`). Nothing is hidden, but the first row of 3.7 could be read as "recorded". In the brief: every `[NOT-FORECAST]` line that begins with `- ` and names `com.zegoggles`, `com.fsck` or a component of the manifest is row D8, stop.

**S3-3. The block of L0 is run as three calls.** Section 5 says that a call holds one long step "and no more" and that the blocks "are cut so". The blocks of I0, L0 and W.5 are not. I0 and W.5 stay near seven minutes. L0 holds the gates with their reports, two fault runs and a lint run, eight to nine minutes by the logs' times. In the brief: `u tests`, `u edit` and the gates line; the two `inj`, one call each; `lint L0`.

## 1. `pub` and `commit73` (B2-1)

A fresh clone, the tools taken out of the amended text, the real `commit73`, a local server in place of the repositories. A commit that was made was taken back before the next case.

| Case | Result |
|---|---|
| Whole and clean; the same with the verification file in the other line ending; a report with CRLF; one `equal` and one `not-published` | Committed, as it should be |
| **Pass 2's case:** cut off, a wrong checksum among the rest | **Refused** |
| **Stale:** another file added after `pub` | **Refused** |
| `DIFFERENT` changed to `equal` by hand; the same with a `COMPLETE` line written by hand | Refused, both (the second by `pub`'s own last line) |
| A new component removed after `pub`; an old one removed after `pub` | Refused, both |
| The report of another set of files put in place | Refused |
| The increment named wrongly | Refused |
| `pub` twice at once, all good | Committed; the report was whole |
| `pub` twice at once, one file wrong | Refused |
| A file added while `pub` runs; an old entry altered while it runs | Refused, both |
| An added file with a SHA-512 only; nothing published at all | Refused, both |
| L0 with the verification file changed: not named; named | Refused, both |
| L0 as planned, without a report | Committed |
| A second writer pass that gives the same file, after a whole `pub` | Committed, rightly: the comparison belongs to this content |
| `also-trust`, `<trust>` or a removed old component **before** `pub` | **Committed: S3-1** |

Somebody who writes both the report and `pub`'s own output by hand can pass. No guard in the same folder can prevent that.

**S2-1** (a comparison that dies): with an empty resource table `broken=3 parts=11/12` for the previous increment's comparison, with the mapping missing as well `10/12`; exit 1 and "row D11", for both comparisons. Cured.

## 2. Kept names and rules (S2-2)

| Planted | Mark |
|---|---|
| L with the 30 names of section 3.5 gone | All `[as forecast]` |
| L, 30 gone, but two others among them: `SystemForegroundService`, `CoroutineWorker` | `[STOP]`, `[NOT-FORECAST]` |
| `BackupWorker` gone; `SystemJobService` gone | `[STOP]`, both |
| `WorkerParameters` or `WorkDatabase_Impl` gone; a new kept name | `[NOT-FORECAST]` |
| New lines in the section of `work-runtime`: `-dontobfuscate`, `-dontshrink`, a `-dontwarn` for `com.fsck`, a keep rule for every class (two forms) | `[STOP]`, each |
| `-ignorewarnings`, `-dontwarn foo.bar` | `[NOT-FORECAST]` |
| A lost rule of the app or of a component; the app's rules file gone | `[NOT-FORECAST]`: S3-2 |

Every component of today's release manifest is on the list of names that must stay, but the six that WorkManager 2.12.0 no longer has. **So a lost name of the app or of a component cannot pass, and a lost rule cannot pass unmarked.**

## 3. The decision table (S2-3)

I read the rows in order against the runs of this pass and of pass 2 and found **no run that two rows answer differently.** The verification failure prints `deps=FAILED: row D1a` and leaves no results (run); D1a stands above every row with a repeat. A run whose test task did not run is no longer D3. A killed run is D12, a compile failure D4, a coverage breach D9 (its results are there, so D3 does not fit), a broken comparison D11, and `commit=STOP` over the checksums D15.

## 4. The calls (S2-4)

Each code block was run in a shell of its own, with the head and `K=…; PREV=…` as the text asks. **Nothing is lost between them:** what the next one needs is in the work folder.

- **A cut off between the writer pass and `pub`:** `resume73 R` shows the changed files and `BAD` for these only, `u edit A` says "is there already", a commit is refused, and `pub`, the gates and the commit follow.
- **P cut off between `pub` and the gates,** redone from the writer pass under a second name: to the commit.

By the logs' times each call of an increment stays under ten minutes: the writer pass up to about 5:30 with `proof` and `lintev`, `pub` up to about three, the gates with reports and `rec` up to about 6. For the blocks that hold more: S3-3.

## 5. The two extra fixes

- **The second `u edit`:** L0, A, P, W and W-comment tried twice, "is there already" each time, W also after W-comment; `u tests L0` too.
- **The scan is unchanged** (same blob as in U-071). What changed is the evidence: a sign and a space now stand before the rule, so `+ @androidx…` no longer looks like an address. A real address in a file is still found (run), and both tool files pass.

**Commits:** seven, in order, with the named paths and the story's evidence only; `sdlc/.skill-context.json` was present and stayed out; each has the ordered attribution line. **The two test files** have the blobs of A1; their results of pass 2 stand.

## Observations

- **O3-1.** `commit73` does not ask whether the gates have passed. The order of the steps does.
- **O3-2.** My stand-in served the same outputs at every increment, so most forecasts showed as "not seen". The planner's run with changed outputs was not repeated.

## Not verified in this pass

- No Gradle build, lint, R8, manifest merge, resolution, or device. `pub` was not run against the real repositories again.
- The forecast's rule lines against the libraries' files, but for those of WorkManager, which I had read in pass 1 and which agree.
- Sections 9 and 10: the device helpers, the wording for CR-027 and the list for the close.
- No test of the app was run again.

## Phase Completion Report
---
story_id: "U-073"
phase: "plan-gate/plan-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-073/plan-review.md"
story_status: "in-progress"
current_build_phase: "implementation"
blockers: 0
warnings: 3
errors: []
notes: "Pass 3, limited to Amendment A2. B2-1 cured: every incomplete, stale or unclean comparison of added checksums was refused, every good one accepted. Three Shoulds go into the developer's brief: the proof record good before each commit (S3-1), a lost rule of the app or of a component is a stop (S3-2), the block of L0 in calls of its own (S3-3)."
---

---

**Below: pass 2 (plan blob `c7c1fbfff339cfe537252399e6dfe6742f5fc2de`, verdict FAIL, 1 Blocker, 4 Shoulds, 4 Coulds, 2 Observations) and pass 1, unchanged but for the front matter.**

# Plan Review: U-073 (pass 2, limited to Amendment A1)

## Verdict: FAIL

**All nine findings of pass 1 are cured, each shown by running it.** One new Blocker, in the new checksum guard: the commit accepts a comparison that was cut off. I ran it: two of five added files compared, the fifth with a wrong checksum, and the commit was made. The cure is two short changes in `s73.sh`, tried here. Everything else can go ahead as planned.

**If the cure is taken as written in B2-1, a third pass needs to look at `pub` and `commit73` only.**

## Blocker

### B2-1. `commit73` accepts an increment whose checksums were not all compared

**Place:** T-2, `commit73`: `[ -s $E/$k-published.txt ] && ! grep -vqE '(equal|not-published)$' …`; section 5: "It refuses … if a checksum was not compared"; ruling 241 (6).

**Why (run).** `published` writes its report after each file, so that an interrupted call loses nothing. The guard asks only whether the lines that are there are good. It does not ask whether every added file has one.

| Case | Guard |
|---|---|
| `pub` cut off after two of five files; the published checksum of one of the other three differs | **Commit made** |
| `pub` complete, then another writer pass adds more entries (the Repeat of 7.0), `pub` not run again | **Accepted** (the same condition; seen with my cured version, which refuses) |
| No report; `DIFFERENT`; refused; failed request; no cached file | Refused, as it should be |

A cut-off call is a case the plan itself foresees. This comparison is the only defence against a wrong file that already stands in the machine's cache.

**Amendment.** The result is tied to the verification file it was made for:

```bash
pub() { local o="$WORK/out/$1-pub"; if u published "$WORK/$1-vm-old.xml" $VM $E/$1-published.txt > "$o"; then git hash-object $VM > "$WORK/$1-pub-ok"; fi; cat "$o"; }
```

and in `commit73`, before the present condition: `[ "$(cat "$WORK/$k-pub-ok" 2>/dev/null)" = "$(git hash-object $VM)" ] &&`. Run: refuses when cut off, when stale and when `DIFFERENT`; accepts the complete run.

## Shoulds

**S2-1. A comparison that dies is counted as clean.** `verdict` counts only lines that end in a marker. With one resource table missing, `u packaged` ended in a traceback and the result was `VERDICT … stop=0`; with an empty table the line `STOP an input is empty` was not counted by itself either (run). Two of the four manifest comparisons can so be missing under a clean verdict. *Amendment:* `verdict` also counts `Traceback`, lines that begin with `STOP `, and every `…-exit=` other than 0 but `cov-diff-exit`; any of them is row D11.

**S2-2. `[as forecast]` hides a surprise in two places** (run).
- **Kept names are judged by their number.** At L, 30 names gone is "as forecast" whichever they are; I removed `SystemForegroundService`, `SystemJobService` and the library's workers, and it said so. Section 3.5 knows the names. *Amendment:* patterns, as `MANI` has: at L the four packages and Hilt's one class, at W the nine names.
- **A rules section that is expected to change is not read.** `-dontobfuscate` in the section of `lifecycle-runtime` gives `CHANGED +1 -1 … [as forecast]`. Section 3.7 stops on such a rule, but only `NOT-FORECAST` lines reach 3.7. *Amendment:* `rec` searches the new lines of every changed or added section for `-dontshrink`, `-dontobfuscate`, `com.zegoggles` and `com.fsck`, and marks a hit `[STOP]`.

**S2-3. Row D3 catches what D5a and D4 are for.** `run` deletes the old results first. If the enforced run fails its dependency verification, or the code does not compile, there is no result at all (run for the verification), and D3, "a class without a result", stands above D4 and D5a. The first row that fits decides, so a verification failure is repeated instead of stopped. *Amendment:* D3 says "in a run whose test task has run", or D5a moves above it.

**S2-4. Three code blocks are longer than ten minutes as one call.** Section 12.4 took "each code block of section 7 as one shell call". The block of a dependency increment holds a writer pass (up to 5:02), `pub` (70 files at L, a second and more for each), the gates (up to 3:45), three reports (up to 18 s each) and `rec`: about 11 to 13 minutes at L, about 12 for W.2, near ten at C. "No step comes near ten minutes" is true of each function only. *Amendment:* one sentence in section 5: the writer line, `pub` and the gates line are three calls; `inj`, `lint` and `gates` are one call each.

## Coulds

- **C2-1.** A run in which every file is `not-published` passes with exit 0 and is committed: nothing was compared (run). The plan expects none. `equal=0` should be a stop.
- **C2-2.** A manifest forecast that does not come true is not reported: at W with nothing removed `u manifest` prints no line (run). Coordinates and rules have `FORECAST-NOT-SEEN`. The element counts of 3.3 (119, 98) are the only sign; the log should name them.
- **C2-3.** The Repeat of the gates at W makes a new debug APK. `WORK/end-app-debug.apk` must be copied again after it.
- **C2-4.** An answer that is no checksum (a sign-in page with status 200) is reported as `DIFFERENT`, and D15 then says that the cached file is not the published one. Safe, but the wrong finding; a value that is not hexadecimal belongs to `FAULT`.

## The findings of pass 1

| Finding | How tried | Result |
|---|---|---|
| B-1 fault runs | `inj` and `W-again` as written, against a stand-in that refuses unknown tasks and arguments with white space at the end; the arguments printed | **Cured.** M-1a to M-3b 57 cases each, M-L0 2, M-VM 10, M-A31 3, all `matches`; `W-again` 377 |
| B-2 differences | The tool's forecast on a manifest of W made from today's: 21 lines `[as forecast]`, none else; section 3 read | **Cured** for what I had named; its versions are the contract verification's to judge |
| B-3 `db` | U-083's `db` with the ordered substitution, a made-up `adb` and database | **Cured:** `agree=yes`, `SUMMARY user_version=24 entries=1` |
| S-1 `resume73 L0` | After the commit of L0 | **Cured:** `state-exit=0`. After P clean too |
| S-2 redo | L cut off in its writer pass, then 7.0 line by line to the commit; every line of the Repeat table | **Cured.** `BAD` for the broken file only, "is there already", the commit |
| S-3 rows | Verification failure, coverage breach, killed run, a run name used twice | **Cured,** but for S2-3 |
| S-4 reports | Three runs with `--configuration` after the gates | **Cured** |
| S-5 rulings, CR-027 | Session 3's block before the record exists: `old-limit-10 1 limit-11 0` | **Cured** |
| S-6 `am start` | Read | **Cured** |

A second `inj M-1a` ends with "no run; the fault was taken out again" and judges nothing. A fault left in place blocks the next `inj` and the commit, and `resume73` shows it.

## What is new

**`pub`, against a local server and once against the real repositories** (four files of entries that stand in the file today, all `equal`):

| Asked | Answer |
|---|---|
| Order | `androidx` and Android tools: Google first; the rest: Maven Central first. For each host `.sha256`, `.sha512`, `.sha1`, and only then the other host |
| Pause, name | A second before each request; the client name is `checksum-check`, nothing personal |
| 403 or 429 | The host is not asked again in that call; files that only it could answer stay `not-asked`; exit 1. The other host goes on |
| 5xx, no answer, empty answer | `not-asked`, exit 1 |
| Only another digest is published | Compared with the digest of the cached file **whose SHA-256 is the entry;** without such a file `no-cached-file`, and the commit is refused |
| "Equal" | The published SHA-256 is the entry itself, or the published SHA-512 or SHA-1 is that of a file with the entry's SHA-256. It shows that the repository offers this file, not who made it |
| Can it pass without having compared? | **Yes:** B2-1 and C2-1 |

**The markers.** `[STOP]` came for a lost action of the app's own receiver and for a new permission. Missed or hidden: S2-1, S2-2. In the packaged manifest a lost filter of any receiver reads as forecast at W (read), but the merged manifest names the receiver and stops.

**Row D8 and the new rows.** The split is right and follows AC-11 (b). Two rows for one run: only S2-3.

**The two test files** (compiled and run on today's versions, on Lifecycle 2.11.1 and on WorkManager 2.12.0, together with the edited `MainViewModelTest`): 15 cases, 0 failed, each time. M-L0 still fails at assertion (2), on both Lifecycle versions. The changes touch two messages and add one assertion, so no other expected set is affected. The new assertion closes C-4 of pass 1.

**The commits.** Seven, in order, with exactly the named paths and the story's evidence. With `sprint-plan.md` changed and `sdlc/.skill-context.json` present, neither got in. Each message ends with the ordered attribution line (Claude Opus 5.6, the no-reply address), compared with the brief.

**Sessions.** By the logs' times the tools need about 40, 40 and 35 minutes; 60, 70 and 65 leave room for the log and the reading. Each session opens and ends on a commit. Calls: S2-4.

## Observations

- **O2-1.** A second `pub` after a refusal asks the refusing host again. D15 rules it out in words; the tool does not.
- **O2-2.** My stand-in served the same outputs at every increment, so the forecast showed as "not seen" there. The planner's run with changed outputs was not repeated.

## Not verified in this pass

- No Gradle build, lint, R8, manifest merge or resolution, no device.
- The forecast's versions, entries, rules and numbers in section 3; the R8 runs behind the 105 and 96 names; sections 9 and 10 beyond the points above (the other two gates).
- `pub` on the new versions; I asked the real repositories for four files only.
- The faults M-1 to M-3, M-VM and M-A31 with real classes: run in pass 1, their files are unchanged.
- The tests ran with the stand-in libraries of pass 1.

## Phase Completion Report
---
story_id: "U-073"
phase: "plan-gate/plan-review"
verdict: "FAIL"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-073/plan-review.md"
story_status: "in-progress"
current_build_phase: "plan-gate"
blockers: 1
warnings: 4
errors:
  - "B2-1: commit73 accepts an increment whose checksum comparison was cut off or is stale; run with two of five files compared, one of the rest wrong (ruling 241 (6))"
notes: "Pass 2, limited to Amendment A1. All nine findings of pass 1 are cured, shown by running them. The cure of B2-1 is given and was tried; a third pass needs to look at pub and commit73 only."
---

---

**Below: pass 1 (plan blob `fcd74d1a2de2a019938be8a399bc5a0a000ca758`, verdict FAIL, 3 Blockers, 6 Shoulds, 8 Coulds, 4 Observations), unchanged but for its front matter.**

# Plan Review: U-073 (pass 1)

## Verdict: FAIL

Three Blockers, six Shoulds, eight Coulds, four Observations. The order, the targets, the edits, the new tests and the expected failing sets are sound. What fails is in the tools and in one table; each cure is small.

- **B-1. No fault run can start.** `inj` hands Gradle a class name with a carriage return at its end and the word `classes-exit=0` as a task. All 15 fault runs and `W-again` fail before a test runs. AC-8 (d), AC-9 (g) and AC-11 (e) cannot be met, and increment C stops.
- **B-2. Section 3 leaves out differences that are certain to come, and row D8 stops on every one it does not name.** Certain at L and at W, near certain at P.
- **B-3. The device step's database helper can never report `agree=yes`** with the substitution section 9 orders. IC-7 and IC-8 would end "not conclusive" whatever the device does.

**With B-1 repaired, the whole of section 7 ran through** from I0 to the commit of W in a clone, with a stand-in for Gradle. No Gradle build was run.

## How it was checked

**Read in full:** the plan, the story with rulings 239 and 240, the common ground, the thirteen reused tools, story U-089's plan review as the form. **Read in part:** U-071's plan and log (writer passes, dependency reports, HTTP 429), U-083's device block, the code at every fault's place, `MainActivity.java`, `BackupTurnFixtures.kt`, `app/build.gradle`.

**Run, outside the repository:**

| What | Result |
|---|---|
| Both tools taken out by I0's own block; every edit in the plan's order; both test files | All blobs as stated; `state` agrees after each step but one (S-1) |
| The plan's shell blocks 1 to 15, cut out by a script, with a stand-in for `./gradlew` that serves the last build's real outputs (manifests, APKs, mapping, coverage, 121 result files) | Seven commits with exactly the named files; every record filled; B-1 found |
| The arguments of a fault run, sent through the repository's real `gradlew` to a stand-in `java` that prints them | B-1 |
| The end state's sources and tests, compiled with Kotlin 2.4.21 (main Java with `-Werror -Xlint:unchecked`) on the Lifecycle state and on the WorkManager state; Kotlin main and tests also on today's versions | No error. New Kotlin warnings: only `MainViewModel.kt:206` and `:230`, at W, as the plan says |
| The whole suite on the WorkManager state | **1225, 0 failed, 2 skipped** |
| The two new classes and `MainViewModelTest` on today's versions; four classes on the Lifecycle state | 15 and 44, 0 failed |
| `RecordedWorkStateTest` eight times on each WorkManager version | 48 cases, 0 failed; always the states of the plan's step W.1 |
| M-L0, M-VM, M-1a, M-2b, M-A31 on today's versions; M-1b, M-2a, M-3b, M-A31 on WorkManager 2.12.0 | Each fails as expected; the results of M-L0, M-VM, M-1b, M-2a, M-2b and M-3b were also given to the plan's own `judge`: `matches` |
| Failure paths of the shell functions: HTTP 403 and 429, a time-out, a killed run, a coverage breach, an edit made twice, changed hook files | S-1 to S-3, C-3 |

The runner for tests outside Gradle is the planner's, copied and read first, so its stand-ins hold here too: `work-testing` 2.12.0 compiled from source, Room 2.8.5 for 2.7.0, sqlite 2.6.2, core 1.9.0 for 1.12.0. The compiled classes and the results are mine.

## Blockers

### B-1. `inj` and `W-again` give Gradle two broken arguments

**Place:** T-2, `inj()`: `run $n $OFF $TEST $(u classes $i)`; step W.4: `run W-again $OFF $TEST $(u classes INTERNALS)`.

**Why (run).** `u073.py classes` prints two lines, the arguments and then `classes-exit=0`, and Python ends lines with CR LF here. What reaches Gradle for M-VM, printed behind the repository's own `gradlew`:

```text
--tests
$'com.zegoggles.smssync.activity.MainViewModelTest\r'
classes-exit=0
```

`classes-exit=0` is read as a task name that does not exist, so the build fails at once (general knowledge of Gradle, not run). If only that were cured, the last class would still not be found: M-L0, M-VM and M-A31 have one class and would run nothing; M-2a and M-2b would miss `RestoreWorkerRetryCapTest` and report "PASSED … DOES NOT MATCH", a false "AC-6 unmet"; `W-again` would leave out `RecordedWorkStateTest`.

`judge` answers `cases=0 … DOES NOT MATCH`. By the table's order that is row D3 ("a class without a result"), one repeat, stop.

**Amendment.** One helper, used in both places, and the new blob of `s73.sh`:

```bash
cls() { u classes "$1" | sed -n 1p | tr -d '\r'; }     # the arguments only: not the tool's exit line, no carriage return
```

I ran this form (with `head -n 1`): all eight faults of C and L0 give `matches` with 57, 57, 57, 57, 57, 57, 2 and 10 cases; `W-again` gives 377 cases. Section 12.3 says that `inj` was checked "by syntax and by parts only"; after the cure it is run once against a stand-in.

### B-2. Section 3 misses differences that will come, and D8 makes each of them a stop

**Place:** section 3, "A difference that is in this table is justified by it; any other is row D8"; row D8, "A manifest, APK, classpath or R8 difference that section 3 does not hold … Stop"; section 2.6, item 4.

| Increment | Difference that `rec` will print | Known from | In section 3 |
|---|---|---|---|
| W | `RescheduleReceiver` **stays but loses two actions,** `TIME_SET` and `TIMEZONE_CHANGED`: two `GONE` lines in each merged manifest, and changed rows in the packaged ones | Both AAR manifests compared; today's merged manifest has them; `u manifest` run on the changed file prints them | No: "six components gone" |
| P, C, L, W | **APK entries.** Today's APK has 55 `META-INF/*.version` marker files, 438 files under `res/`, and service files with R8's short names (`META-INF/services/xh`, `z20`) | The last build's entry lists; `core-viewtree` 1.0.0 brings `META-INF/androidx.core_core-viewtree.version`, which is not in the APK today (L) | **No column at all.** Every changed entry is a stop |
| W | The R8 section `aapt:aapt_rules.txt` loses six `-keep` lines; the kept names lose seven classes under `systemalarm` (the six components and `ConstraintProxy`) | Today's configuration, lines 5 to 11; today's kept names | No |
| W | The section of `room-runtime` | 2.5.0 and 2.8.5 compared: another rule for `RoomDatabase`, one more `-dontwarn`; 2.7.0 not read | No |
| L | New sections of `kotlinx-serialization-core` | 1.8.1, 1.11.0 and 1.13.0 each ship three rule files; 1.7.3 not read | No |
| L | Classpath: `lifecycle-livedata-core-ktx`, if P has not brought it; the `-jvm` part (and perhaps the BOM) of `kotlinx-serialization-core` | The `.module` files; my model of the resolution, incomplete where metadata is not cached | In part |
| W | Classpath: `annotation-experimental` 1.3.1 to 1.4.1 | WorkManager's POM; today's classpath | No |

The story does not ask for these stops. AC-11 (b): "every other transitive change is listed … any difference is recorded, none overridden"; AC-17: the entry list differs "only by what the library raise explains".

**Amendment.**
1. Section 2.6 item 4 and the row of W name the two lost actions. Their effect is stated: the receiver no longer wakes for a changed clock or time zone.
2. A column "APK entries", with the kinds: marker files of new or gone libraries, `res/` files of raised libraries, short names under `META-INF/services/` in the release, and the number of `classes*.dex` in the debug APK. Whether R, A and L0 change nothing is said there too.
3. The R8 column gets the four sections above, `aapt_rules` at P as well (new layouts of `preference`).
4. D8 is split. **Stop:** a changed invariant, `so` above 0, a component, permission or provider not in section 3, `GONE`/`NEW`/`KEPT-NAME-LOST` for the app or the mail library, R8 stopping. **Recorded with its cause, no stop:** a classpath, APK-entry or R8 difference that the dependency tree traces to the raised family. **No cause found:** stop.

### B-3. Section 9's `db` cannot say `agree=yes`

**Place:** section 9, "for the database its `db` with the last line of each copy read by `u db "$d"` in place of `workdb_rows.py`".

**Why (`u db` run on a made-up database; the block read).** U-083's `db` prints `agree=yes` only if each copy's text holds exactly one line that begins with `SUMMARY`. `workdb_rows.py` writes one; `u db` writes `user_version …`, `ENTRY …` and `db-exit=…`, so the count is 0 and the answer is always `agree=NO`. By that block's rule such a reading does not count, and the story makes "the two copies of the database do not agree" a "not conclusive" for IC-7 and IC-8. The last line of `db` also prints only `ENTRY` and `SUMMARY` lines, so `user_version 20` and `24` of steps 1 and 2 would never be seen.

**Amendment.** `u db` ends with one line, for example `SUMMARY user_version=24 entries=5`. That cures both. The blob of `u073.py` changes with it.

## Shoulds

**S-1. The session check after L0 reports a fault that is none.** `resume73 L0` prints `BAD … MainViewModelTest.kt` and `state-exit=1` (run), because the commit of L0 contains the edit `L0-vm` and `state L0` expects the file without it. `resume73 L0-vm` finds no work files. An end after any commit is allowed, so this will be met. *Amendment:* the row of `MainViewModelTest.kt` in `BLOBS` carries the step `L0`; the step `L0-vm` goes from `ORDER`.

**S-2. An increment that was interrupted cannot be "done again from its `edit` step".** Rows D1 and D12 say so, but `u edit` answers "an old text does not occur exactly once; nothing was written", exit 1, and `u tests` "is there already", exit 1 (run). Repeats are missing as commands for `lint L0`, `lint W`, `gates W0`, `W-again`, and for `AC24-291`, whose block names the first log. *Amendment:* (a) D1 and D12: `u state <increment>` first; if it shows the edited files, go on at the writer pass with `writer K K-r2`; otherwise restore the increment's files to HEAD, by name, and edit. (b) The five repeats as commands.

**S-3. Runs the decision table does not answer.** There is no last row "anything else: stop", and these have none:
- **The enforced run fails dependency verification,** or misses an artifact offline. This is what AC-14 (f) exists to find.
- **A coverage breach.** D9 waits for `floors-exit=1`, but `GATES` contains the verification task: the build fails, `rec` stops with "the run … did not pass", and the floors are never printed (run).
- `run=STOP Gradle is in use` (SC-8: wait, or ask).
- An `inj` run without a result fits D3 and D5; the order gives D3, but D5's words "`DOES NOT MATCH`" name the same line.

*Amendment:* a row for each, D5 limited to "with `cases` above 0", and the last row.

**S-4. The plain `:app:dependencies` report is part of the gates' run, though this sprint decided against it.** U-071's plan (line 2417) chose one report for each `--configuration`: the plain form "may fail verification on androidTest or lint classpaths the gates never resolve". Here it also takes the gates down with it, from run 1 on. A case at hand: the test-platform artifacts of the present Android plugin (32.5.2) are not in the cache, which holds 32.0.1. Offline I expect "FAILED" lines and a green build (general knowledge); nobody has run it, and section 12.3 does not say so. The dry-run log was put together from single-configuration reports. *Amendment:* three short runs with `--configuration` after the gates, or the plain report as a run of its own; the number of runs follows.

**S-5. The plan does not know its rulings.** Ruling 240 has decided SC-1 to SC-6. The plan still says "both need a ruling", "Only with the ruling on SC-1", "L0 waits". Ruling 240 (2) also asks that **session 3's opening check names the change record CR-027;** `resume73 L` does not look for it. *Amendment:* the rulings where the open questions stand, and in session 3 two commands: CR-027 is `implemented`, and limit (10) of CNTR-MODERNIZATION-004 has its new text.

**S-6. IC-7 (b) can start nothing.** `MainActivity` has the standard launch mode, no `onNewIntent`, and asks for the permission in `onCreate` only (read, `:161`, `:526`). If the app was opened with `am start -n …/.activity.MainActivity`, as the reused block does, the second `am start` differs only in its extra. Android then brings the task forward and creates nothing (general knowledge, not run): "one `id8` only". *Amendment:* the command gets `-a android.intent.action.MAIN`, and the step looks for the app's line `requesting permissions` before it judges.

## Coulds

- **C-1. The mutation log lacks two things the story asks for.** AC-8 (d) and AC-9 (g): the empty `git diff -- app/src/main` is printed on the screen, not logged. Verification step 6 also wants the passing set; the log has a count.
- **C-2. AC-1 (l) has no command at I0.** "Component count: 995" stands under "Expected", nothing prints it; the first record is R's proof. `grep -c '<component ' $VM` belongs in the start block, with SC-5a's search of CNTR-MODERNIZATION-006.
- **C-3. The commit's private-name scan fails open.** If `scan.py` ends with an error, `grep -v '^OK'` finds nothing and the commit goes on (run). Ask for its exit code.
- **C-4. AC-24 (ii) does not assert that the new run waited.** `waitUntil { …"waiting for another backup to finish"… }` returns silently after 30 s, and "one transport" would then hold too. One assertion on the line closes it. It was there in all runs, or each would have lasted 30 s longer.
- **C-5. Section 4.2: "run outside the build on the whole suite with today's versions"** is not so for M-A31 and M-L0; the planner's results hold two classes and one. M-A31 also fails nine tests of `AutoBackupOffSwitchTest` (run, both versions). The tool's set is one class, so its judgement stands; the sentence should say it.
- **C-6. "The longest is the writer pass (2:44 to 4:20 in story U-071)":** its evidence has passes of 4:39 and 5:02, with 881 tests; there are 1220 now. Still well under ten minutes.
- **C-7. Two checks without a command:** `MainActivityRestoreTest` "5 passed" (R), and the copy of the debug APK to `WORK/end-app-debug.apk`, which the device step installs.
- **C-8. A second call of `inj` with a used name judges the results of the run before it** (run): `run` stops, `judge` goes on. It showed "DOES NOT MATCH" for a fault that had matched. `inj` should end when `run` has stopped, after the restore.

## Observations

- **O-1.** The enforced run covers no lint classpath. The next enforced one is `lint L0` for R to C and `lint W` for L. AC-14 (f) does not ask for more.
- **O-2.** `UNREAD-NEW` lines of `cold_meta.py` have no row; with a real writer pass I expect none.
- **O-3.** The hosting tool moved my own commands to the background after two to three minutes. The plan's rule (wait for the notice) covers it; almost every gates run will meet it.
- **O-4.** SC-3 leaves files a cold cache would miss for a follow-up. The build server starts cold, so it may fail until then.

## The questions of the brief

**Does the writer pass destroy what a later capture needs?** No. `clean` removes the build folder, but `mapping.txt`, the coverage report, the lint report and the raw log were copied to the work folder before, and every record of an increment is taken from the enforced run after it.

**Does the enforced run prove what AC-14 (f) asks?** Yes for what it resolves: verification on, no writer option, offline, `clean` first, `:app:assembleDebug` as first build task (ruling 240 (6)). See S-3 for its failure, O-1 for lint.

**Do the hooks' changes get into a commit?** No (run): with the story file changed and `sdlc/.skill-context.json` present, the commit held the named files and the evidence only. A hook that stages something stops it at "the index is not clean".

**The criteria**

| Criteria | Result |
|---|---|
| AC-1 | Met but for (l) (C-2) |
| AC-2, AC-3, AC-4 | Met. The search after R shows three comment lines (run). The listings were not read again |
| AC-5, AC-6, AC-7 | Met by the steps; C-7. Both searches of AC-7 answer as stated (run) |
| AC-8, AC-11 | **Not met as written: B-1.** The rest is met |
| AC-9, IC-2 | The test is right on both versions and fails at assertion (2) under M-L0 (run). **Its proof (g): B-1** |
| AC-10 | Met by ruling 240 (1). The edited test passes on 2.6.2 and 2.11.1 and fails under M-VM (run) |
| AC-12, AC-17 | The records are right; **what is expected of them: B-2** |
| AC-13, AC-23 | Met; one existing test file changed, as ruled. 32 classes each have a line |
| AC-14 | Met; S-3, S-4 |
| AC-15 | 1220, 1222, 1225 by the count command and by the result files (stand-in run) |
| AC-16, AC-18, AC-19 | Met; S-3 on coverage. Lint follows ruling 239 (5) |
| AC-20 | Met by the planning reading. Step W.3 ran on the cached library and prints what is expected |
| AC-21, AC-22 | Seven commits in order, exactly the allowed files; 13 changed lines in the build files, one in the manifest (run) |
| AC-24 | Met (run on both versions); C-4 |
| IC-1, IC-3 to IC-6 | Met on paper |
| IC-7, IC-8 | **B-3**; S-6 |

**Durations.** Realistic: writer 3 to 5 minutes, gates 2 to 3:45 in the logs. The three sessions fit. No foreground command comes near ten minutes.

**Of the plan's "Not verified", closed here:** `run`, `writer`, `lint`, `inj`, `commit73` and `resume73` work as control flow (with B-1 cured). `u db`'s columns exist in the tables of both WorkManager versions (read in the class files).

## Not verified

- No Gradle build, lint, R8, manifest merge or resolution was run. That Gradle rejects `classes-exit=0`, and how the plain report ends offline, is general knowledge.
- P's closure: neither `preference` 1.2.1 nor `window` 1.0.0 is in the cache. I read the rules file the planner had fetched, not the artifacts; the lists of B-2 are not complete for P.
- Room 2.7.0, sqlite 2.5.x, core 1.12.0 and `kotlinx-serialization-core` 1.7.3 themselves.
- The version listings, release notes and the library readings of section 2.4 to 2.7, beyond the two WorkManager manifests, rule files and tables. M-3a, and the faults on the coroutines state, were not run again.
- Every device step. S-6 rests on general knowledge of Android.
- Contract wording and CR texts (section 10): the other gate's.

## Phase Completion Report
---
story_id: "U-073"
phase: "plan-gate/plan-review"
verdict: "FAIL"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-073/plan-review.md"
story_status: "in-progress"
current_build_phase: "plan-gate"
blockers: 3
warnings: 6
errors:
  - "B-1: inj and W-again pass a carriage return and the word classes-exit=0 to Gradle; no fault run can start (AC-8 (d), AC-9 (g), AC-11 (e))"
  - "B-2: section 3 leaves out certain differences (two actions of RescheduleReceiver, APK entries, R8 sections, classpath parts) and row D8 stops on each"
  - "B-3: the device step's db helper needs a SUMMARY line that u db does not print; it always says agree=NO (IC-7, IC-8)"
notes: "Edits, blobs, new tests and expected failing sets hold: 1225 tests, 0 failed, on WorkManager 2.12.0 outside Gradle, with the planner's stand-in libraries. With B-1 cured, section 7 ran to the commit of W with a stand-in for Gradle. The amendment changes both tools and their blobs."
---
