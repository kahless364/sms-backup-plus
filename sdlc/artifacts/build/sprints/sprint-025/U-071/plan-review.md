---
artifact_type: gate-result
story_id: "U-071"
gate: plan-review
gate_id: "plan-review"
checkpoint: plan-gate
verdict: PASS
iteration: 3
amendment: "A11, correction 1 (re-check, 2026-12-23 UTC, before the fix commit)"
agent: "Solution Architect (separate instance, plan-review)"
timestamp: "2026-12-23T09:00:24Z"
artifact_reviewed: "sdlc/artifacts/build/sprints/sprint-025/U-071/plan.md"
base_commit: "abddef52"
blockers: 0
observations: 1
---

# Gate Report: gate-result — U-071

## Gate: plan-review @ plan-gate

## Verdict: PASS (iteration 3, A11 correction 1 re-check)

## Summary (A11 correction 1)

I reviewed what changed in the uncommitted plan (SHA-256 prefix `a09f0521e89b1a98`) since my A11 record; HEAD is `abddef52`.

**Result.** B-15 is resolved, and O-62 to O-66 are taken. I repeated the planner's search with my own script, added nine patterns, and found no further comment that this story made untrue. The fix commit can be made. No blocker; one low observation.

### Checks

**1. The new edits.**
- **C9 and C10** are true: only the `start` methods lead to `serve`, which wraps the accepted socket in both modes and passes the loopback address. `startSelecting` wraps nothing.
- **C11** is true: `ThemeActivity.onCreate()` reads `getAppTheme()` and calls `setTheme`, and `HostActivity` only extends it. The text no longer says anything about the manifest's contents.
- **The patch**, taken from the plan's text, applies to HEAD. All seven source files have the stated end blobs and numstat; `comments_only.py` (blob unchanged) gives seven `OK` with the stated line counts.
- **The `\u` search** is in step 3 and prints 0 and 0. With an escape planted in the theme test, the tool still passes the file, as expected, and the search prints 1 and 1.

**2. The search (A11.9).** My script gives the same base, 254 files and 2,539 comment blocks, and the same hits per pattern:

| | P1 | P2 | P3 | P4 | P5 | P6 | P7 |
|---|---|---|---|---|---|---|---|
| lines / files | 11 / 7 | 47 / 7 | 136 / 20 | 17 / 12 | 12 / 5 | 2 / 2 | 8 / 7 |

I read all hits of P1, P4, P5, P6 and P7 and more than forty of P3, and agree with every judgement.

**Premises no pattern covers.** I searched for nine more: key store and cipher, Mockito, GreenMail, coroutine checks, Robolectric's behaviour, platform and JDK levels, coverage, compiler, build tools. The version of a tool written as a fact is covered by P4. Four comments describe a raised tool's behaviour without its version, so I tested them against the cached libraries:

| Comment | Before | Now | Finding |
|---------|--------|-----|---------|
| `BackupImapStoreDelegateIntegrationTest`: GreenMail does not support `UID SEARCH` with `HEADER` | 2.1.3 answers the app's own query with `BAD Search command not supported` | 2.1.15 gives the same answer | still true |
| `AuthPreferences`, `AuthPreferencesTest` and others: Robolectric has no AndroidKeyStore | the name is in no class of 4.15.1 | nor in any class of 4.18.1 | still true; only "4.12.x" is out of date (H-16) |
| `MessageGeneratorTest:200`: Mockito's `MissingInvocationChecker` calls `hashCode()` | 5.18.0 | the class is byte-identical in 5.24.0 | nothing changed |
| `…JdkProviderTest:64`: the looper annotation is deprecated | 4.15.1: yes | 4.18.1: yes | still true |

The fixture's key store comments are A8's own and true; those on how the test keys were generated are history. The cooperative-cancellation comments name no form that I5 changed.

**3. The commit and step 7.** The list expands to 19 files. I made the commit on a scratch clone with the planned subject and ran step 7's searches: 16 subjects; two commits under the forbidden paths, the fix and I7a; eight test files, each at the stated blob. The path filter is `app/src/test`, so the theme test is not missed. The sentences for AC-23 and AC-24 say what the diff shows. 17 commits and 101 runs; 102 over thirteen sessions with the fix and I14b apart.

**4. O-62 to O-66** are in A11.2, step 3, D119's reading, H-17 and A11.7. I0 to I14 and 4.M are unchanged, no text of the old numbers is left, and the hygiene scan of the plan is clean. The correction adds no command with a forced refresh, and `wpfgo`, WPF and D114 are unchanged.

### Blockers

None.

### Observations

- **O-67 (record of the search).** A11.9 says that a tool's behaviour described without a version number would not be found. The table above closes that for the four comments I found; the log entry of the fix may cite it. No change to the plan is needed.

### Not checked

The fix commit's gate; `k9mail-vendored/`, resources and text inside code strings, as A11.9 also says; the Robolectric behaviour described in the ten "4.12" comments, beyond the key store; `app/build`; any device.

## Phase Completion Report (A11 correction 1)

---
story_id: "U-071"
phase: "plan-gate/plan-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-071/plan-review.md"
story_status: "in-progress"
current_build_phase: "implementation"
errors: []
---

# Amendment A11 record (superseded by the A11 correction 1 re-check above)

## Verdict: FAIL (iteration 3, Amendment A11 re-check, superseded)

## Summary (Amendment A11)

I reviewed Amendment A11 and every other change of the uncommitted plan (SHA-256 prefix `0488a710eb693649`) against HEAD `abddef52`.

**Result.** The eight new comment texts are true, the proof tool and the full gate are sound, and no path leads to a forced refresh. **One blocker, small:** A11.1 says that nothing else in the walked files is untrue, but two more test comments are, both made so by this story. The commit exists to remove such comments, so they belong in it. The fix is comment text only.

### Blocker

**B-15. Two test comments that this story made untrue are missing from the commit.**

| Place | What it says | Why it is untrue |
|-------|--------------|------------------|
| (a) `LoopbackTlsTestServer.java:30` and `:56` | "in both modes, wraps the accepted plain socket in a server-side TLS socket and handshakes"; "The server **always** wraps an accepted plain socket" | True until I7a. `startSelecting`, added by I7a, wraps nothing and runs no TLS provider; the class says so itself at `:51-54`. Ruling 160 covers it word for word (made untrue by Amendment A8), in a file the commit already edits |
| (b) `EnrollmentDialogThemeTest.java:116-117` | "the AGP 9 unit-test manifest declares no app components and no application theme" | The same premise as the four coverage notes of ruling 158. Since I3 that manifest holds the app's six receivers (`I3-unit-test-manifest.txt`). The build file would be corrected and this file would still say the opposite |

*What must change:*
1. **(a)** Add an edit to `a11.patch`. Suggested: at `:30` "and then, in both modes of the {@code start} methods, wraps …"; at `:56` "Except after {@link #startSelecting}, which uses no TLS socket, the server wraps an accepted plain socket …".
2. **(b)** Ruling 160 names Amendment A8 and the provider's raise, not the plugin's. The coordinator says whether it covers this one. I recommend yes. Suggested text: "…, not from the manifest." with the rest of the sentence dropped: the test does not need it, and whether the manifest names an application theme today was not measured.
3. Follow-up numbers: the blob, numstat and code-line count of `LoopbackTlsTestServer.java` (code lines stay 211). With (b) also: a seventh file in the proof, 19 files in the commit, eight test files and one blob more in I14b step i, and the texts for AC-23 and AC-24.
4. A11.1's sentence "Nothing else is untrue" is limited to what was walked.

I found (b) by searching all test sources for the premises this story changed (manifest, provider, tool versions). Other hits, such as "Robolectric 4.12.x", were untrue before the story.

### Checks

**1. The eight texts.** I compiled the edited tests in my own plain-JVM harness (59 cases of the four TLS classes) and ran the injections again:

| Run | Result |
|-----|--------|
| edited tests, Conscrypt 2.5.2 and 2.8.0 | 0 failures each |
| T-1 (floor removed), 2.8.0 | 18 failures, as before |
| T-1, 2.8.0, **the helper's last assertion taken out** | 6 failures; **none** of the eight refusals fails |
| T-1, 2.5.2, the same assertion taken out | 18; all eight refusals fail |
| T-2 (pinned handling), 2.8.0, the same assertion taken out | 7; the four pinned refusals still fail |

- **C6** is therefore exactly right: on 2.8.0 that assertion is the only check in the helper that notices a removed floor.
- **C2 and C4** are right: the check on the enabled lists runs first and is what fails; the server completes no handshake; the alert under 2.8.0 is the provider's own. This is the standard of my A8 record.
- **C1 and C3** are right: four tests in one class, six in the other; insertion and removal both happen before the test's server starts, and the removal is in a `finally` block on every path.
- **C5** is right: 2.5.2 enabled both old versions, 2.8.0 supports neither, and the JDK provider lists them and leaves them off.
- **C7 and C8** are right: after `startSelecting` the result is `ALERT:` and the number, or `FAILED:`, `TIMEOUT`, `INTERRUPTED`.

**2. `comments_only.py`.** Blob `d51a18058b06439f531703b6a71fd1697d8d3008`. On the six files, edited from the plan's text: six `OK` with the stated line counts, blobs and numstat.

| Attack | Result |
|--------|--------|
| changed string, number, annotation; annotation removed; `//` or `/*` put into a string | stop |
| assertion commented out by `//` or by a block comment; a statement pulled up behind `//` | stop |
| a Javadoc closed early so that code appears; two statements joined | stop |
| changed indentation or inner spaces | stop |
| a blank line or trailing spaces, added or removed | passes; harmless, but the plan does not say so |
| a Javadoc `{@code}` edit | passes, as it must |
| Gradle: floor changed; block comment around a floor; triple-quoted string | stop |
| **a Unicode escape in a comment** (backslash-u000a, or one that closes the comment) that makes code appear | **passes** (O-62) |

The new texts hold no such escape, and no text block occurs in the six files.

**3. The proof and the run (A11.3).** One full gate from `clean` is right and sufficient: it compiles and runs the edited tests, so the commit stands alone if the pass is refused. The commit list expands to 18 files.
- **Debug APK expected byte-identical:** supported. The hash is the same at I6, I7, I12 and I14, across the test-only commit I7a and the comment-only edits of I14.
- **Release APK's hash:** I can neither prove nor refute the cause. The size is equal from I6 to I14, the hash differs each time, and `META-INF/version-control-info.textproto` is in the release entry list only. No APK is kept in the work folder. "Not proven" is the right wording.
- **The extracts of step 5**, run into my own folder: 81 lines as stated, and the hygiene scan is clean.

**4. I14b's step 7 (A11.4).** 16 subjects, seven test files, two commit ids and the four floor lines are right for the commit as planned; see B-15 for what changes. `vm_proof.py` still refuses any removal or alteration.

**5. The hand-overs.**
- **H-6:** right. The verification file lists `aapt2` 9.5.2 for Windows only, as it did for 9.0.1 and 8.7.3. The cache keys leave out the verification file, and the workflow sets no `permissions`. The "must not" list is right.
- **H-14:** right. It reads the list the app sets, which a refused handshake cannot show, and its control is on the same device in the same run. The Android 11 system images are installed (`google_apis` and `google_apis_playstore`, x86).
- **H-17, the established part, checked in both plugin jars:** 2.59.2 writes `-Adagger.fastInit=enabled` into the task's own action; 2.60.1 does not. 2.60.1 copies the option from the variant's list when the task is configured, and calls `configureAggregatingTask` (line 107) before `configureProcessorFlags` (line 108), which fills that list. The option is on by default in 2.60.1, so a changed default is ruled out.
- **H-17, the inference:** the most likely reading. An eager `withType(JavaCompile) { … }` configures every matching task as it is registered, and this one is registered before the list is filled. Another cause fits as well: anything else that configures the task that early, in the Android plugin or another plugin. H-17's "if the form does not come back, stop and look again" covers it.
- **H-18 to H-21, R27 and H-12:** consistent with the reviews.

**6. The checksum comparison (A11.7).**
- **The list:** the script gives 346 added, none gone or changed, each with a matching file in the cache; 104 `google` and 242 `central`.
- **Repositories:** the order stated is what the build files declare. Asking the other repository after a 404 is sound: if only one has the file, that one served it. Two repositories can hold different bytes under the same name, so a **mismatch** also needs the second look (O-63).
- **SHA-1 where no SHA-256 is published:** acceptable. The published value is compared with a file already on disk, so an attacker would need a second file for a given SHA-1, which is not known to be possible. Collisions, SHA-1's known weakness, do not help here. The record should count these files, as planned.
- **When:** after I14b and **not on the same day**. Before it, 242 requests to Central could bring a refusal and move the twelve hours. The 104 files at Google are on another host and can be done at any time.

**7. Consistency.** I0 to I14 and 4.M are unchanged; 96 runs made, 5 to come, 101; 102 over thirteen sessions with the fix apart, as intended; 17 commits. The hygiene scan of the plan is clean. The fix's gate carries no refresh flag, and `wpfgo`, WPF and D114 are unchanged.

### Observations

- **O-62 (`comments_only.py`).** Java reads Unicode escapes before comments, the tool does not. Add to step 3: `git diff HEAD -- $F | grep -cF '\u'` → `0`. The compile and the case list of the gate would catch most such cases anyway.
- **O-63 (A11.7 step 2).** Say that a mismatch in the inferred repository is also checked against the other one before it is reported, and that the record names the repository that matched.
- **O-64 (D119's reading).** "Step e names the component that asks for it" can be made checkable: name the cached POM and quote the parent or import line that holds the file's coordinates. If no such line is found, report before the commit, as step e says for unexplained entries.
- **O-65 (H-17, a trap for its story).** In 2.60.1 the project property is read with `Boolean.parseBoolean`, so `-Pdagger.hilt.fastInit=enabled`, the form the plugin's own message gives, switches the option **off**; only `true` keeps it on.
- **O-66 (A11.7 step 6).** Record 26 asks for the comparison before an entry is added. The note says openly that it was done after. That is a deviation from the owner's rule, so the owner should be told, not only the story's note.

### Not checked

The fix commit's gate; `PinnedCertificateSocketFactoryExpiryTest` in my harness; any published checksum; Hilt's behaviour in a build; whether today's unit-test manifest names activities or an application theme; `app/build`; any device.

## Phase Completion Report (Amendment A11, superseded)

---
story_id: "U-071"
phase: "plan-gate/plan-review"
verdict: "FAIL"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-071/plan-review.md"
story_status: "in-progress"
current_build_phase: "implementation"
errors: []
---

# Amendment A10 record (superseded by the Amendment A11 re-check above)

## Verdict: PASS (iteration 3, Amendment A10 re-check, superseded)

## Summary (Amendment A10)

I reviewed Amendment A10 and every other change of the uncommitted plan (SHA-256 prefix `9e9be0d1afef24e5`) against HEAD `abddef52`.

**Result.** The four new comments are true, the edit changes comments only, and I found no fifth comment that this story made false. A10 opens no path to a forced-refresh run. No blocker is open; three low observations.

**Correction to my A9 record.** There I called the notes beside the coverage floors dated history. That was wrong for the two notes A10 corrects: they state in the present tense that Robolectric gets a manifest without the app's components, which stopped being true at I3.

### Checks

**1. The new texts against their sources.**

| Statement | Source | Finding |
|-----------|--------|---------|
| U-060: `compat` 16/73, `receiver` 29/58, no line to spare; three class-declaration lines not run (`:38`, `:15`, `:7`) | U-060 log `:185-186` | right |
| The cause at U-060: a unit-test manifest without the app's components | the same, after QA compared the line data of both builds; the log states it as the cause | as the source has it |
| U-068 brought `compat` to 18/71 | U-068 log `:122`, `:152` | right |
| U-068 added `BackupBroadcastReceiverTest`: `receiver` 39/58, 67.2 % | the same, `:70`, `:152` | right |
| `compat` 19/71, 26.8 %, 4 to spare | `I3-` and `I14-coverage.txt` | right |
| `receiver` 40/58, 69.0 %, 11 to spare | the same | right |
| The two lines run again since AGP 9.5.2 | 18/71 and 39/58 at I2; `LINE-GAINED` for both lines in `I3-compare.txt` | right |
| That manifest holds the app's six receivers | `I3-unit-test-manifest.txt` names six; the app's manifest declares six | right |
| The manifest is the reason | not established | marked as inferred in the comment |

The history is in the past tense and stays true.

**2. Comments only.** Applied to HEAD's file: each old text occurs once, blob `38384de434ed5958e4ac6425f44134cd1106d205`, numstat `12 9`, 330 code lines on both sides, equal. `cov_floors.py` on the new file and I14's report gives `I14-coverage.txt` exactly.

I tried to defeat the comparison:

| Change | Result |
|--------|--------|
| a floor set to 0.19; the floors 0.20 and 0.50 swapped | refused |
| a new line without its `//` | refused |
| a floor commented out, or pulled up into the comment above it | refused |
| `//` inside a string, or a changed string that begins with `//` | refused |
| a block comment around a floor, or in place of the new comment lines | refused |
| no change at all | refused |
| the planned edit, also with CRLF line ends | accepted |

**3. The short run.** `UP-TO-DATE` is possible: at I13 the task printed exactly that. The commit is still proven, because the floors do not rest on this run: `cov_floors.py` in step 3 evaluates the 18 rules of the changed file against I14's report. What only the run can show is that Gradle still reads the script. See O-59 for what the log should show. **"If the pass is refused, the commit stands" is sound:** the code equals I14's line for line, and G(14) ran on it.

**4. Every comment of both build files, read for premises.** No further one that this story made false. The ones I looked at most closely:
- `:51` (AGP 9 refuses `proguard-android.txt`): a statement about AGP 9, not checked again for 9.5.2; the planner says so.
- `:170-171` (GreenMail brings Angus Mail): still so with 2.1.15.
- `:220`, `:273` (class folder and task names): both still in use; the guard and the gate log show it.
- `:398` (Kotlin 2.3 no longer emits some lines): dated; the package is still 17 of 29.
- `:494-498` (`di`): I4 moved the package from 2 to 3 of 29 lines, but "only a single provider line is covered" was untrue at 2 already. H-16 has it.
- `:579` (`BackupTriggerWorker`): its generated classes still have no counter.

**5. I14b as changed.**
- **Subjects:** 15 today, so 16 at step i and 17 in the hand-off list. The fix's subject is found by the same search.
- **Step 7 (vii):** on the new file the command prints the four lines, and the second one `2 minimum = 0.20`, `2 minimum = 0.50`. A single changed floor breaks these counts. Swapped floors would not, but step 3 refuses a swap and I14b edits no build file.
- **Lists and numbers:** 4 files for the fix, 21 for I14b as before; 96 made and 5 to come make 101, or 102 with a session more.
- **No path to a forced refresh:** the short run carries no such flag, and the WPF command, `wpfgo`, `quiet12` and row D114 are unchanged. A brief and the time are still needed.
- **The note's sentences** on AC-16 (b), AC-20 (a) and AC-24 say what the diff shows. AC-20 (a) asks that no value changes, and none does.

**6. H-16** has everything of O-57 and O-58. Its line numbers are right. O-61 names what I would add.

**7.** I0 to I14 and 4.M are unchanged. The hygiene scan of the plan is clean.

### Blockers

None.

### Observations

- **O-59 (the short run).** Step 4 asks only for `exit=0`. Add `--rerun` after the task name, which repeats this one task without the tests, and expect a line `> Task :app:jacocoTestCoverageVerification` with nothing behind it. If the plan's command is kept and the line says `UP-TO-DATE`, the log should say that the run shows only that the script is read, and that the floors are proven by step 3.
- **O-60 (IC-4 if the pass stays open).** Section 10.1 still says "I14 if the complete pass is still open". The last commit is then I14-fix. The APK is I14's, since the short run builds none; the launch check should say that the two commits differ in comments only.
- **O-61 (H-16, more places untrue before this story).** `systems.md:53` still names the JitPack k-9 library. In `app/build.gradle`: `:73-75` (`MmsReceiver` and `SmsReceiver` "are removed by MU-005"; both still exist) and `:298-299` ("three gated packages"; there are 18 rules). H-16's row for `:271-276` also applies to `:321-323`, in part.

### Not checked

The short Gradle run and its real output; `proguard-android.txt` under AGP 9.5.2; `app/build`; any device.

## Phase Completion Report (Amendment A10, superseded)

---
story_id: "U-071"
phase: "plan-gate/plan-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-071/plan-review.md"
story_status: "in-progress"
current_build_phase: "implementation"
errors: []
---

# Amendment A9 record (superseded by the Amendment A10 re-check above)

## Verdict: PASS (iteration 3, Amendment A9 re-check, superseded)

## Summary (Amendment A9)

I reviewed Amendment A9 and every other change of the uncommitted plan (SHA-256 prefix `87b4490a4e1b9d8c`) against HEAD `82d65b4e`. Scope is ruling 73 with the coordinator's additions.

**Result.** I14 can start now; it needs neither the network nor the waiting time. I14b can follow from 2026-12-23T15:08:35Z, when the session's brief names it. I found no path to a second forced-refresh run or to repeating a refused run without the orchestrator's decision, and no final check that passes blindly or stops on something a ruling accepted. No blocker is open; four low observations.

**How I checked.** The tool and the shell functions were extracted from the plan's text. I14's edits and searches ran on a scratch clone of HEAD, the modes of `final_check.py` on the committed evidence and on altered copies. In the work folder I read I12's and the first I7 attempt's reports, and raw logs. No Gradle, no network.

### Checks

**1. The order.**
- **I14 reads nothing that only the pass produces.** The compiler-warning check was the one such step and is now in I14b. The end proof in step 4 works on I12's file.
- **I14b is executable in order:** brief line, guard, state before, pass, proof, attribution, state after, enforced run, gate, warnings, final checks, commit.
- **The guard, on copies of the real log:**

| Log | Result |
|-----|--------|
| as it is | refused: no brief line of today |
| a brief line of today, at 07:47Z | `quiet-NOT-YET earliest=2026-12-23T15:08:35Z` |
| yesterday's brief line | refused |
| a start without an end, then a new brief | refused (D114) |
| a start and an end, brief older than both | refused |
| the raw log of a pass still there | refused; `again` on that log refuses too |

- **The time limit** opens exactly at 15:08:35Z (15:08:34Z is refused).
- **After a refusal:** the verification file is restored, the log keeps start, end and contact time, and the session ends. A new attempt needs a new brief. I agree with the planner on what stays open: AC-17 (b) and with it the cold-cache proof (R25). The compiler warnings are then not read again, which is sound: after I12 only comments, documents and the CI file change.

**2. `final_check.py`.** Blob `868d904b0339c7ba3ae607224ea9c283ff282386`; it only reads.

| Mode | Accepted | Stopped (exit 1) |
|------|----------|------------------|
| `inventory` | I0 against I12: 5 classes of ruling 140 and 15 of ruling 154, 432 to 452, counters 331 to 331 | a new class with a counter; a 21st without a ruling; a class gone, with or without a counter; a ruled class with a counter, or gone; a changed line total; a counter lost or gained; an empty list |
| `mockito` | the real 94 reports: 4 with the text; none found beside a control that has it | no text in the control (`BLIND`), also when the text was found; an empty folder |
| `added` | both known gaps; the same with a further `.pom` or `.module` (`ATTRIBUTE`) | nothing added; one gap left; a `.jar`, `.aar` or `.klib`; a changed checksum; a second checksum; a dropped component; a dropped entry |

- A lost covered line is not this tool's task: `cov-diff` against I12 finds it.
- **The two known gaps** are exactly the `MISSING` lines of `I12-cold-meta.txt`. `cold_meta.py` against the start commit's file gives the expected `missing=2`, `new-components=185 unread-new=0`; with both entries added, 995 components and `missing=0`.
- **"More metadata allowed" is tight enough.** It covers new `.pom` and `.module` entries only. A changed or dropped entry is stopped by this tool and by `vm_proof.py`. An added trust rule passes this tool but not `vm_proof.py`, and I14b step d requires both. A second checksum passes `vm_proof.py` but not this tool, nor the `also-trust=0` count.

**3. The expected values, against HEAD.**

| Step | Found |
|------|-------|
| 2 a | I12 against itself with the committed tools: `new 0, gone 0`, `inventory-exit=0`, no coverage difference |
| 2 b | `I12-compare.txt` has eight `vs I0 exit=1` lines: both merged manifests (text equal), `seeds-core`, `usage-core`, both `apk-entries`, `jacoco-inventory.json`, `jacoco-classes.txt` |
| 2, `activity` | 198 is read from `I0-coverage.txt`; the bound gives 188 |
| 5 | the sweep on the edited clone gives the seven lines named, with `OldVersionTestTlsProvider.java:34`; AC-22 (a) gives 1, 4, 14, 5; no `org.gradle.java.home` outside documents |
| 6 | 881 |
| 7 | 14 subjects; no foreign commit; under (v) `b5bfe97d` alone; the other searches as expected |
| 7, tests | I7a's six files, each at A8.3's blob, are the only difference under `app/src/test` since the start commit |
| 8 | 518 files, 518 `OK`, exit 0; one planted path: exit 123 and one line that is not `OK` |
| I14b h | `coroutineContext` 0 beside 31 warnings (2, 2 and 27) |

- `lastrun` with the corrected pattern finds a `T-4.log`; on the real folder it names `I13-ci-coverage.log`, with `net=ok`. O-50, O-51, O-52 and O-54 are taken.

**4. The edits E14.1 to E14.15.** Every old text occurs exactly once; numstat `9 9`, `8 8`, `3 3`; every changed line of the build files holds a comment. The new texts agree with the build files, with the resolved versions (ASM 9.11.1, Byte Buddy 1.17.7) and with the statements quoted in the compatibility record. No comment that names a replaced toolchain version is left; the measured notes of U-060 and U-061 beside the coverage floors are dated history. Nothing claims that CI has run.

**5. Lists and numbers.**
- I expanded the file lists: 43 for I14, 21 for I14b.
- 57 + 14 + 13 + 7 = 91 runs made; 5 for I14 and 3 for I14b make 99, or 100 with a session of its own.
- D118 and D119 can be reached and end in a stop.
- H-6 is right about `lint` failing first without `--continue` (see O-55). H-15's four reports are in the log for Mockito 5.24.0 too. H-14 is as reviewed.
- The hand-off names the last commit, and the APK's hash comes from the last gate, after which nothing is built.

**6. The readings.** None weakens a criterion beyond the rulings.

| Reading | Basis |
|---------|-------|
| AC-14 | ruling 154, same conditions |
| AC-16 (c) | the criterion itself allows "any other hit is explained" |
| AC-17 (b) | ruling 156; the pass still has to run before the story closes, or the orchestrator rules on the gap (D114) |
| AC-20 (b) | the criterion asks for the comparison with the previous increment; the bound is ruling 142's and holds for `activity` only |
| AC-20 (d) | "classes the toolchain itself explains" is the criterion's own exception; rulings 140 and 154 name them |
| AC-24 | ruling 156 |

Drop the words "(needs A9-R1)" when the texts are copied into the story.

**7.** I0 to I13, 4.M, 4.P and 4.R are unchanged against HEAD's plan. The hygiene scan of the plan is clean.

### Blockers

None.

### Observations

- **O-55 (H-6, until I14b is committed).** A hosted run on a cold cache would stop earlier than `lint`: at dependency verification, for the two missing `guava-parent` files. If I14b stays open, add that sentence to H-6. After I14b the text is right as it stands.
- **O-56 (two small gaps in I14b's stops).** D119 does not say what happens to the verification file in the tree; D114 does. Add: copy it to the work folder, then `rs gradle/verification-metadata.xml`. Step h expects no `NEW-WARNING`, while CMX's text records one as debt. Since no source changes after I12, treat a new warning there as a stop and report.
- **O-57 (`DEVELOPMENT.md` is out of date, and H-8 names only part of it).** Besides `:25-30` and `:49`, these are untrue at HEAD: `:5-17` (JDK 17, AGP 8.x), `:19-45` (installing JDK 17), `:56-57` and `:60-63` (SDK 29, Build Tools 29.0.2), and the upgrade history that ends at AGP 8.7.3. This is older than U-071 and outside AC-16, so it does not hold up I14, but it needs an owner. Neither the README, `DEVELOPMENT.md`, `CLAUDE.md` nor the engagement documents say anything about dependency verification or how to add a dependency without a forced refresh.
- **O-58 (for U-072).** `code-location.md:82` says that `:app:lintDebug` fails. It becomes untrue once U-072 refreshes the baseline, and U-072's AC-12 allows only the `compileSdk / targetSdk` row in that file. U-072's plan should ask for that line as well.

### Lines story U-072 must expect after I14

I14 changes no line number in these files.

| File | Line | Text after I14 |
|------|------|----------------|
| `code-location.md` | `:27` | `\| compileSdk / targetSdk \| 35 \|` (unchanged; U-072's row) |
| | `:25`, `:26`, `:29` | new texts of E14.13 to E14.15; `:29` reads "36.0.0 (AGP 9.5's minimum and default; no `buildToolsVersion` is declared)" |
| | `:82` | "Known baseline state (U-060): `:app:lintDebug` fails …" (O-58) |
| `DEVELOPMENT.md` | `:56`, `:57` | `compileSdkVersion` 29 and `targetSdkVersion` 29, untouched by U-071 |
| `app/build.gradle` | `:21`, `:24`, `:25`, `:26` | `compileSdkVersion 35`, `minSdkVersion 24`, `targetSdkVersion 35`, `versionCode 1602` |
| | `:153` | comment "2.9.1 is compatible with compileSdk 35 + minSdk 24" |
| `.github/workflows/ci.yml` | `:28`, `:29`, `:31` | comment "AGP 9.5 needs Build Tools 36.0.0 …", the step's name, the `sdkmanager` command; one line later than U-072's story says, since I13 |
| `robolectric.properties` | `:1-8` | unchanged: the comment still says that `sdk=29` matches `compileSdkVersion` |

### Not checked

I14 and I14b themselves; whether the pass adds exactly the two files (derived from cached POMs, as the plan says); the Gradle and AGP statements on the vendors' pages (taken from the compatibility record); `app/build`; any device.

## Phase Completion Report (Amendment A9, superseded)

---
story_id: "U-071"
phase: "plan-gate/plan-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-071/plan-review.md"
story_status: "in-progress"
current_build_phase: "implementation"
errors: []
---

# Amendment A8 record (superseded by the Amendment A9 re-check above)

## Verdict: PASS (iteration 3, Amendment A8 re-check, superseded)

## Summary (Amendment A8)

I reviewed Amendment A8 and every other change of the uncommitted plan (SHA-256 prefix `64cfc722000cb4a6`) against HEAD `2fe16ee2`. Scope is ruling 73 with ruling 147's bound.

**Result.** No assertion about the app is lost, each of the 12 changed cases is made to fail by at least one injection, and the helper provider is removed on every path. Session D2 (I7a, then I7) can start. No blocker is open. There are two observations; O-53 changes the wording of the note for CR-014.

**How I checked.** I built my own harness outside the repository and did not use the planner's: the two app factories and the four TLS test classes from HEAD, small stand-ins for Android and the Robolectric runner, and JUnit, Truth, Mockito and both Conscrypt versions read from the Gradle cache. Each class ran in its own JVM on Oracle JDK 25.0.5.1. No Gradle, no network. The harness reproduces the logged failure: HEAD's tests give 35 failures on 2.8.0 in these four classes, and the 36th logged one is in `PinnedCertificateSocketFactoryExpiryTest`, which I did not run.

### CR-014 applier check: confirmation by the plan-review gate (point 1 of A8.6)

**Confirmed for Robolectric 4.18.1 (Conscrypt 2.8.0), with one sentence of the planner's text corrected.** I read CR-014's Evidence, Amendment 1 with part H, and the Traceability table, and measured both Conscrypt versions directly.

| Statement of the planner's text | Finding |
|---|---|
| The 18 cipher suites enabled by default are unchanged | **Confirmed.** Same 18 names in the same order in my run on each version and in `I0-probe.txt` and `I7-probe.txt`. The supported list goes from 25 to 24; the one gone is `SSL_RSA_WITH_3DES_EDE_CBC_SHA`, which was never enabled by default |
| U-066's exact-list tests pass unedited | **Confirmed.** The four methods are byte-identical and pass on both versions |
| Part H, checks 1, 2 and 4 stand | **Confirmed.** U-066 is done and its tests pass; the allowed list holds the ten ruled names and none of the other 8 defaults; three of the ten are TLS 1.3 suites. Checks 3 and 5 concern C4 and versioning and do not depend on the provider |
| The provider no longer supports TLS 1.0 and 1.1 | **Confirmed.** Supported and enabled are TLS 1.2 and 1.3 only. Asked to enable only `TLSv1.1`, a 2.8.0 socket raises no error and enables nothing |
| A client with the provider's defaults completes TLS 1.1 and 1.0: Conscrypt 2.5.2 only | **Confirmed.** 2.5.2 completed both against a real server; on 2.8.0 both fail |
| V1 is now shown on a test provider that has the two enabled, and by the alert `protocol_version` | **Corrected.** Under 2.8.0 the alert comes whatever the app does: with the floor removed (T-1) and the helper's check taken out, all eight refusal cases still pass. The alert depends on the app only under 2.5.2. The planner's text also leaves out the JDK-provider tests, which still show V1 on a real provider that supports both versions |
| The line numbers of the test traces have moved | **Confirmed**; the applier refreshes them |

**Also still true on 2.8.0, not in the planner's text:** the provider accepts an empty protocol list when it is set; the pruned-suite refusals (AC-6) remain meaningful, because the server still completes with those suites once the app's hardening is removed (T-4).

**Text to use for the change record:** "Confirmed against Robolectric 4.18.1 (Conscrypt 2.8.0), story U-071: the 18 cipher suites the provider enables by default are unchanged, and U-066's exact-list tests pass unedited, so part H, checks 1, 2 and 4 stand. The provider no longer supports TLS 1.0 and 1.1. The statement that a client with the provider's defaults completes a handshake at TLS 1.1 and 1.0 under the test provider holds for Conscrypt 2.5.2 only. V1 is now shown on the enabled lists: on a test-only provider that has the two versions enabled by default, and on the JDK provider, which supports them. A server that selects an old version is answered with the alert protocol_version; under Conscrypt 2.8.0 that alert is the provider's own and does not show the app's part. The line numbers of the test traces have moved."

This confirmation rests on a plain JVM, not on the Robolectric runner. The security review confirms it on the build's results after I7.

### Checks

**1. The patch and the helper.** Taken from the plan's text and applied to HEAD's files, they give the six blobs of A8.3. 59 `@Test` cases before and after in the four classes, same names, same order; the helper holds none.

| Removed line | What takes its place | Weaker? |
|---|---|---|
| The precondition "the provider's default socket enables TLS 1.0 and 1.1" (one Hardening case, two Pinned cases) | The same precondition on the helper's own default socket, then the app's `createSocket` must leave exactly TLS 1.2 and 1.3 on | No. It is a statement about the provider; the app's part is asserted next to it |
| Server outcome `isNotEqualTo("OK")` in the old-version refusals (8 cases) | `isEqualTo("ALERT:70")` | No, stricter: any other alert, a timeout or a closed connection now fails |
| A server limited to an old version | A server that answers with an old-version ServerHello | No for the refusal. A completed old handshake cannot be shown any more (accepted by ruling 148, H-14) |
| The default key store type | JKS | No assertion involved |

- Every assertion on the real provider's sockets is still in place. No `assume`, no `@Ignore`, no wider `catch`; the refusals still require an `SSLException` that is not a certificate rejection.
- **The helper does not assert on itself.** The socket starts with four versions on; only the app's factory can reduce them. T-2 and T-4 show it.
- Strict compile (`--release 17 -Xlint:unchecked -Werror`): exit 0.

**2. The injections**, each edit applied from A8.4's text; each `old` text occurs exactly once:

| Run | 2.5.2 | 2.8.0 | Same names as A8.4 |
|---|---|---|---|
| No injection, HEAD's tests | 0 | 35 | |
| No injection, edited tests | 0 (twice) | 0 (three times) | |
| `T-1-before` (HEAD's tests) | 10 | | yes, the ten listed |
| T-1, edited tests | 18 | 18 | yes |
| T-2 | 7 | 7 | yes |
| T-3 | 8 | 8 | yes |
| T-4 | 17 | 17 | yes |

I compared names on 2.8.0 for all four and on 2.5.2 for T-1; for T-2 to T-4 on 2.5.2 I compared the counts. Every failure was an assertion, none an error.

| Changed case (12) | Made to fail by |
|---|---|
| Handshake: the 4 old-version refusals | T-1, T-4 |
| Hardening: `createSocket_enabledProtocols_…`, `createSocket_legacyProtocols_…` | T-1, T-4 |
| Pinned: the 2 implicit-TLS old-version refusals | T-1, T-2 |
| Pinned: the 2 STARTTLS old-version refusals | T-1, T-2, T-3 |
| Pinned: `createSocket_implicit_…` | T-1, T-2, T-4 |
| Pinned: `createSocket_layered_…` | T-1, T-2, T-3, T-4 |

**3. The helper as a risk.**
- **Removal.** Nothing stands between `insertProviderAt` and the `try`; both sockets are created inside it, so an exception from the factory also reaches `finally`. My harness read the provider list after every case, failing ones included: the helper was never left installed.
- **The app cannot use it.** It lies under `app/src/test`, is created only by its own private constructor, and app code does not name it.
- **The coverage report leaves it out.** All five class files have "Test" in the name; `jacocoFileFilter` holds `**/*Test*.*`. The five edited files are left out for the same reason, so `new 0`, `gone 0` is the right expectation.

**4. The steps.**
- **Step 0:** `rs` accepts the two files and restores only them. The code at HEAD equals I6's. The five `I7-` evidence files are the only untracked ones, and no step writes an `-attempt1` name.
- **I7a:** the eight EV-T files, `I7a-checks.txt` and the two T-1 case files make the eleven listed; with six test files, the log and the injection log, 19. `base I6` and `cov-diff` read files that I6 left.
- **I7:** `<p>` = I6 works for every comparison. The scans of test reports (step 2) come before the injections, which delete those reports. Commit list: 53 files.
- **Rows:** D72, D116 and D117 can each be reached and end in a stop. A helper class in the coverage report stops at D39 and D40, since exception (3) covers I5 and I6 only.
- **Runs:** 1 + 3 + 6 + 4 = 14 for D2; 57 + 14 + 13 + 13 = 97.

**5. Consistency.** Outside A8 the plan changes only the frontmatter, I7's opening paragraph, I14 step 7, 4.9, sections 6 to 10 and the closing notes; I0 to I6 and 4.M are unchanged. I14 step 7 (v) expects exactly I7a's commit. H-14 names a control (the same server must complete TLS 1.1 with a default client), so its refusal proves something. R28's claim holds: no other test source calls `Cipher.getInstance`. The story notes for Scope Concern 4, AC-12, AC-19 and AC-23 match what the patch does.

**6. Not shown before the build**, and stated in the plan: the real Robolectric runner and its class loaders (G(7a) first on 4.15.1, WP(7) first on 4.18.1); Temurin 25 (first hosted CI run).

### Blockers

None.

### Observations

- **O-53 (CR-014 note).** Use the corrected text above in place of the one in A8.6. The planner's sentence would let a reader take the alert under Conscrypt 2.8.0 as evidence about the app. The tests are not affected: the helper's check runs first in each of the eight cases.
- **O-54 (injection logs at a resume).** `lastrun` (4.0) does not match `T-….log`, so at the start of a session it reads an older log when the last run was an injection. 4.R also counts only the `M-` entries of `mutation-log.md`, not `T-` entries. Neither can hide a mutated app file: 4.R's `git status` on `app` and `k9mail-vendored` shows it (D90). Fix: in `lastrun`, replace `^M-[123][ab].*` with `^(M-[123][ab]|T-[1-4]).*`; until then the resuming session names the injection log to `net` itself.

### Not checked

The Robolectric runner; Temurin; the case `PinnedCertificateSocketFactoryExpiryTest` with the edited fixture; the planner's four further mutations (I ran one of them, the default handling on the direct shape only: 10 failures, as stated); any device; `app/build`; the raw logs in the work folder.

## Phase Completion Report (Amendment A8, superseded)

---
story_id: "U-071"
phase: "plan-gate/plan-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-071/plan-review.md"
story_status: "in-progress"
current_build_phase: "implementation"
errors: []
---

# A6 correction 3 and Amendment A7 record (superseded by the Amendment A8 re-check above)

## Verdict: PASS (iteration 3, A6 correction 3 and Amendment A7 re-check, superseded)

## Summary (A6 correction 3 and Amendment A7)

I reviewed what changed since the second A6 correction. The plan is uncommitted, SHA-256 prefix `bc9f0f9df884c18e`; HEAD is `4a465645`. Scope is ruling 73 with the coordinator's additions for A6 and A7.

**Result.** B-14 is resolved, and O-46 to O-49 are taken. The new checks accept the real I5 state and refused everything I built to slip through. Session D can start: I6 and I7 can be carried out in the order written. No blocker is open; three low observations.

**What I read outside the plan and the evidence:** in the story's work folder, the raw logs of I4 and I5 and of the newest run, the Kotlin class folders `i4-cls` and `i5-cls` (names only), and I5's JaCoCo report. I did not read `app/build`.

### Checks

**1 to 3. A6 correction 3** (functions and command from the plan text, with a stand-in for `./gradlew` that counts calls):

| Case | Result | Calls |
|------|--------|-------|
| brief line without a newline, first start | runs; the start stands on its own line | 1 |
| start glued to the brief line, 20 hours old, work folder new; the same with a new brief | `wpf=no` each | 0 |
| glued start, closed; the same with a new brief | `wpf=no`; runs | 0; 1 |
| start glued to an end line, with a new brief | `wpf=no` | 0 |
| a brief cancelled by `wpf-void`; then a new brief; then the same brief again | `wpf=no`; runs; `wpf=no` | 0; 1; 0 more |
| a brief whose session was killed before the start | `wpf=yes` | 1 |

- **The last case is the one the planner names.** The plan states it in "What the lines cannot stop", with ruling 138 as the barrier. I found no other case of an unused brief.
- **O-48:** 10.1 step 6 and R27 say that the debug component changed as the release one did, and that the figure says nothing about the release build's start.
- **O-49:** the three rare wordings give `REFUSED` again; `RateLimiter`, `RateLimitTest.kt` and `rateLimitedDispatcher` give `ok`. On the raw logs I ran it on (three of I5, two of I4), only I4's refused pass is `REFUSED`.

**4. `inv_check.py inventory`.** Blob `522ea48bfc0a0d8cdf9f4b6edbbc95ce39345cc4`; it only reads files.
- **Real I4 and I5:** five `NEW-CLASS accepted`, 432 to 437 classes, 120 to 125 compiled, exit 0. I4 against itself: exit 0.
- **Refused with exit 1, each for its own reason:** a new class with a line counter; a class gone; a new outer class; an ordinary name; a new Hilt factory, with and without line counters; a changed `app/src/main`, also when the number is empty; a `LINE-LOST` and a `FELL` beside the new classes; an empty class list; a compiled class gone; a compare file without `cov-diff`'s output.
- **The previous class set:** I6 takes it from `i5-cls` in the work folder and expects 125 names, which is what I counted. A missing list ends in a Python error with exit 1. A stale list (I5's in place of I4's) refuses the five classes. Neither leads to an accept.
- **From I7 on** 2.9 says "=" and `cov-diff-exit=1` stops on any new class (see O-50).

**5. Compiler warnings.**
- **The writer pass is the right source.** Its command starts with `clean` and names `test`, `assembleRelease`, `:app:assembleDebug` and `:app:testDebugUnitTest`. I5's log shows the clean tasks and all three Kotlin compile tasks executed. The caches are off, and the tool stops if one of the three did not run.
- **Real logs:** I4 39 warnings; I5 31 (2, 2 and 27), 20 new and 28 gone; exit 0. All 31 `w:` lines of the raw log are counted.
- **Stops:** I5's gate log gives `BLIND`; the log of KC(5), a compile task `UP-TO-DATE` and one `FROM-CACHE` give `did not compile`; a missing previous log gives a Python error; each exit 1. One added warning is shown as `NEW-WARNING`.
- The result passes the hygiene scan: the repository's path is removed from the lines.
- **I14:** CMX reads the complete pass's log. If that pass is refused or postponed, D114 ends the session before G(14), so CMX(14) waits with it. See O-51 for the remaining case.

**6. `bound`.** I1 to I5 give 198, 198, 198, 188, 198 and no stop. 188 passes; 187, a missing figure now and a missing figure at I0 stop.

**7. Breakage.**
- `### I5` and `### 4.M` equal the committed plan. All twelve tool blobs equal the plan's list, and the eleven older ones equal the committed files.
- Files per commit: I6 40, I7 43, I8 to I11 37 each, I12 39, I14 49. The new evidence file is in `VM(k)` from I6 on and in I14's own list; the new tool is in I6's list.
- Runs: 86 planned, 87 with the repeat at I5; A7 adds none. Every two- and three-digit decision row that is referenced is defined, D115 included.

**I6, read as a developer will run it.** 4.R first: `net` on the newest log (`M-3b.log`) gives 0 today, and `base I5` prints `base-ok I5`. Step 1 writes the tool and the class list before the edit; what CMX(6) needs (`I5-writer.log`, `I5-kclasses.txt`, I5's report) is there or written by then. The mutated output in `app/build` does no harm, because VMP(6) and G(6) both start with `clean`, and the sources equal HEAD. Steps 2 to 4 are in order.

**I7, the same.**
- Step 2 reads the test results of G(7) before DEP(7) and the probe run; the probe run deletes them. E7.2 is applied after the scan.
- If a flag is needed (D69), G(7) is repeated with EV-T, EV-B and CMP, and by CMX's own rule CMX too.
- Step 6 uses step 5's class path. The probe is last before CK(7).
- The first `android-all` download can come in WP(7). `net` reads the wording of Robolectric's resolver as a refusal (D110), and D73 comes before D27 and D37.

**8. Self-test rows.** A6 rows 25 to 29 and A7 rows 1 to 9 were re-run in the cases named above and match. Row 10 (the CMX block as a whole) was not run; its three parts were.

### Observations (non-blocking)

**O-50 (low): from I7 on the tool can still print `NEW-CLASS accepted` and `inventory-exit=0`.** The tool does not know the increment. The stop comes from `cov-diff-exit=1` and the text in CMX and 2.9, which are clear. Fix, if the tool is touched again: pass the increment and refuse from I7 on.

**O-51 (low): CMX(14) has no log if the complete pass is waived.** D114 lets the orchestrator close the story by a ruling without that pass. Then `I14-final-writer.log` does not exist and `kwarn` ends in an error, a false stop. Fix: say that in this case CMX(14) is left out with the ruling quoted, because I14 changes comments only.

**O-52 (low): no command looks for `coroutineContext` in the new warnings.** D115 makes such a line D61 at any increment, but the developer has to notice it. The line is not hidden: it is in the evidence file and, if new, under `NEW-WARNING`. Fix: add `grep -c 'coroutineContext' $E/I<k>-kotlin-warnings.txt` to CMX, expected `0`.

## Phase Completion Report (A6 correction 3 and Amendment A7, superseded)
---
story_id: "U-071"
phase: "plan-gate/plan-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-071/plan-review.md"
story_status: "in-progress"
current_build_phase: "implementation"
errors: []
---

---

# A6 correction 2 record (superseded by the re-check above)

## Verdict: FAIL (iteration 3, A6 correction 2 re-check, superseded)

## Summary (A6 correction 2)

I reviewed what changed since the first A6 correction. The plan has SHA-256 prefix `9728bfc8def9df3d`. HEAD moved from `eddb0982` to `f4af1f12` while I worked (documents for U-083 and U-084); the plan did not change.

**Result.** Both reproductions of B-13 are closed, and so is every other route the coordinator named. One small gap is left in how the start line is written (B-14). **It concerns I14 only** and holds nothing in I5 to I13. The fix is one newline.

I took the functions and the pass's command from the plan text and ran them with a stand-in for `./gradlew` that counts calls. In the story's work folder I read raw logs only; in the evidence folder, committed files and the implementation log.

### Blocker

**B-14: the start line can be glued to the brief line, and the guard then does not see it.**
- **Where:** WPF, `echo "- wpf-started …" >> "$W/implementation-log.md"`. The guard looks for `^- wpf-started`.
- **What:** if the log's last line has no newline at its end, `echo` continues that line. I14 step 0 a has the brief line written just before, with an editing tool, as the log's last line; such tools do not add a newline by themselves. The result is `- wpf-brief 2026-… "…"- wpf-started …`, and the guard finds 0 start lines.
- **Effect:** conditions (1) and (2) no longer hold anything back: a killed pass looks as if it never started, and the used brief still counts. What is left is the raw log in the work folder and the twelve hours.
- **Reproduced:** a glued start line of 20 hours ago, the work folder lost and made again, no new brief: `wpf=yes`, and a second call.
- **How likely:** low. It needs a killed pass, a lost folder, and more than twelve hours on the same UTC day, because the brief line must carry today's date. The real log ends with a newline today. It is a blocker by the rule for this amendment, because it is none of the three routes the plan names.
- **Fix:** write a newline first: `wpfgo && printf '\n- wpf-started %s\n' "$(date -u +%Y-%m-%dT%H:%M:%SZ)" >> "$W/implementation-log.md" && …`, and the same for `wpf-ended`. With the newline the guard refuses the case above.

### Observations (non-blocking)

**O-46 (low): the list of what the guard cannot stop is not complete.** It names lines edited out, two sessions at the same moment, and a lost working tree. One more belongs there: a brief line that was written but not used. If a session quotes the brief, gets `quiet-NOT-YET` and ends, a later session of the same UTC day gets `wpf=yes` even if its own brief does not name the pass. Ruling 138 covers it in words. Otherwise the plan is honest about the limits.

**O-47 (medium): a slow slide of `activity` is visible, but should stop at a bound.** `cov-diff` compares with the previous increment, so 198, 188, 178, 168 would be accepted step by step. The plan now has a count below 188 reported. I recommend a stop: a total more than 10 below I0's 198, that is below 188, ends the increment before its commit until the orchestrator has decided. Both known values (198 and 188) pass, and a third value has no known explanation.

**O-48 (low): the start time in 10.1 step 6 is taken from a debug build.** R27 speaks of the release component. The debug figure shows a gross change only if the debug component changed too, which the plan does not say. Fix: state whether the debug component changed form as well.

**O-49 (info): `net` now misses three wordings the old pattern caught.** `RateLimitExceededException`, `rateLimitError` and "rate limiter rejected the request" give `ok`. I know no component of this build that prints them without a status code. If one did, the run would fail, and other rows stop it. No change needed.

### Checks

**1. The guard, with the calls counted:**

| Case | Result | Calls |
|------|--------|-------|
| no brief line; an empty one; one of yesterday | `wpf=no` each | 0 |
| the story's log read-only; missing | nothing runs | 0 |
| all conditions met | runs; start and end lines written | 1 |
| again directly, with the used brief | `wpf=no` | 0 more |
| killed; folder missing; folder made again; the same with a new brief | `wpf=no` each | 0 more |
| killed, closed just now, new brief | `quiet-NOT-YET` | 0 more |
| killed, closed long ago, no new brief | `wpf=no` | 0 more |
| killed, closed long ago, new brief | runs, as decided by the orchestrator | 1 more |
| log renamed, only an old `last-contact`; the same with a new brief | `wpf=no`; `quiet-NOT-YET` | 0 more |
| a second session during the first, without and with a new brief | `wpf=no` each | 0 more |
| a story log with CRLF line ends | works; the second start is refused | 1 |
| **a glued start line (B-14)** | **`wpf=yes`** | **1 more** |

**2. Lines written into the implementation log.**
- They pass the plan's `scan.py`, contain no path, and belong to I14, whose commit list has the log. No check of the plan counts log entries.
- The function appends LF. The real log is LF throughout (718 lines), so nothing is mixed; a CRLF log would work too.
- 4.R reads the log's last line as "Next: …". After WPF the last line is `wpf-ended`, so the developer must still write the "Next" line, as at every session's end.

**3. `net` and `keeplog`.**
- All refusal wordings I used before still give `REFUSED`, also `X-RateLimit-Remaining` and "rate limitation". `RateLimiter`, `RateLimitTest.kt` and `rateLimitedDispatcher` now give `ok`.
- On 33 raw Gradle logs in the work folder: two refusals, I4's two failed attempts, and nothing else. The old and the new pattern agree on all of them.
- `keeplog` took `attempt2` with one existing target and `attempt3` with two, and no file was overwritten. Without a log it gives 1.

**4. Text from I4's findings.**
- **`fastInit`:** step 6 can still be carried out, and the figure is marked "not a criterion". The earlier build's start is measured before step 5, after the check that no backup can start. I did not re-check the statements about the Hilt plugin's and compiler's code. See O-48.
- **Service names:** CMP, 2.9, D44 and D101 agree: a rename at I3 to I6 is recorded if `services-pairs` is equal, and a pair difference stops. The evidence fits: `p20` to `x20` and `rh` to `wh` at I4, pairs equal against I0 and I3.
- **`activity`:** the evidence fits: 198 at I0 and I3, 188 at I4, ten `LINE-NOISE` lines in `MainViewModel.kt`. See O-47.

**5. Breakage.** `cold_meta.py`, `r8_check.py` and `scan.py` have the stated blobs. The sections `### I5` and `### 4.M` are identical to the committed plan's. The total is still 86 runs. Every two- and three-digit decision row that is referenced is defined, and R27 is there. Self-test rows 19, 20, 21 and 23 were re-run in the cases named above and match; so does 24.

## Phase Completion Report (A6 correction 2, superseded)
---
story_id: "U-071"
phase: "plan-gate/plan-review"
verdict: "FAIL"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-071/plan-review.md"
story_status: "in-progress"
current_build_phase: "implementation"
errors: []
---

---

# A6 correction record (superseded by the A6 correction 2 re-check above)

## Verdict: FAIL (iteration 3, A6 correction re-check, superseded)

## Summary (A6 correction)

I reviewed what changed between the plan I failed (`876c1fa94bd8a649`) and the corrected one (SHA-256 prefix `9f836eeae568e1b3`, uncommitted; HEAD `6df7393f`). Scope is ruling 73 with the addition for this amendment.

**Result.** B-12 is resolved, O-41 to O-43 are taken, and B-11 is closed for every ordinary path. One gap is left: the guard of the complete pass rests only on files in the work folder and on a line somebody must remember to write. With the folder lost and made again, a second forced refresh starts (B-13). **It concerns I14 only.** Nothing in I4 to I13 carries the refresh or depends on this guard, so I see no reason in this finding to hold session B3.

I took the functions and the pass's command from the plan text and ran them with a stand-in for `./gradlew` that counts its calls. In the story's work folder I read the raw Gradle logs only.

### Blocker

**B-13: a lost work folder, or a forgotten line, opens the way to a second forced refresh.**
- **Where:** `wpfgo` (4.0) looks for `I14-final-writer*` in `$WORK/logs` and takes the time from `lastcontact`. Neither the start of the pass nor its time is recorded anywhere else before the pass runs.
- **Case 1, the folder is lost.** While it is missing, `wpfgo` refuses, and 4.R reports the loss. Work can only go on once a folder exists again. With an empty one, `wpfgo` printed `quiet-ok hours=20`, `wpf=yes`, and the stand-in was called again. If the session that started the pass was killed, nothing in the story's log says that a pass was ever started, so the orchestrator, asked about the folder, would not know either.
- **Case 2, the line is forgotten.** A cut-off pass whose log was renamed on the orchestrator's decision, without a new `last-contact` line: the older line (I4's refusal, 2026-12-23) is used, and the pass started at once instead of twelve hours later. The planner's row 13 tested the case with no line at all, not the case with an old one. After B3 there is always an old one.
- **Fix, for both:** let the command write the record itself, in the story's log, before the pass starts:
  - in WPF, as the first command inside the braces: `echo "- wpf-started $(date -u +%Y-%m-%dT%H:%M:%SZ)" >> "$W/implementation-log.md"`;
  - in `wpfgo`: refuse if the log holds more `- wpf-started 20…` lines than `- wpf-allowed 20…` lines; the orchestrator's decision for a further attempt is written as the latter;
  - in `lastcontact`: also read the `wpf-started` times, and take the latest of all.

### Observations (non-blocking)

**O-44 (low): `net` reads "rate limit" inside names as a refusal.** `com.google.common.util.concurrent.RateLimiter` and `RateLimitTest.kt` give `REFUSED`. This can only end a session without need; the 22 real logs have no such line. "HTTP 429" and "error 429" without more words give `ok`; I know no component of this build that writes them so. Fix: end the pattern with `rate[ -]?limit(ed|ing)?([^a-z]|$)` and do not match directly after a dot.

**O-45 (low): the repeat form can overwrite a log.** `mv -n` returns 0 when `…-attempt<n>.log` exists and moves nothing, so the repeated run then writes over the earlier log. `again` has already read that log, so no refusal is missed; only the record is lost. Fix: `[ ! -e <target> ] &&` before the `mv`.

### Checks

**1. Repeats, with the calls counted:**

| Case | Result | Calls |
|------|--------|-------|
| cut-off writer pass with a 429, in the same session and as the newest log of a new one | `again=no REFUSED`; the new session's check gives 1 | 0 |
| cut-off without a sign; a timeout | `again=yes` each | 1 each |
| a TLS error; no log | `again=no OTHER`; `again=no NO-LOG` | 0 |
| the complete pass without any contact line | `quiet-NO-TIME` | 0 |
| the complete pass, first start with an old contact time | `wpf=yes` | 1 |
| cut off, then started directly; through `again`; under another log name; from a new session | refused each time | 0 more |
| log renamed by a decision, contact a moment ago; no contact line; a malformed one | `quiet-NOT-YET`; `quiet-NO-TIME`; `quiet-NO-TIME` | 0 more |
| **log renamed by a decision, only the old contact line** | **`wpf=yes`** | **1 more** |
| work folder missing | `wpf=no`; the new session's check gives 1 | 0 more |
| **work folder made again, empty** | **`wpf=yes`** | **1 more** |

- **Places that repeat or resume a run:** I searched the plan for them and compared with the planner's list. Every repeat of the same run goes through `again`. The rows called "already safe" are: runs after an edit (D25, D58, D69, F1 to F5, D54, D74), where the earlier run was read with `net` first; D53, which is no repeat; past steps; and rows that repeat nothing. I agree with each.
- **D93, 4.L, 4.R, D110, D111 and D114** say the same thing. Only WPF carries the refresh.

**2. `quiet12`.** With "now" at 00:30, 03:00, 15:30 and 23:59 UTC:
- nine wrong inputs (empty, a time only, a date only, no `T` and `Z`, month 13, 30 February, hour 25, "yesterday", no `Z`) give `quiet-NO-TIME` every time, and so does no argument;
- a time tomorrow gives `quiet-FUTURE`; three days ago gives `quiet-ok`;
- the last refusal's time gives future, future, ok, ok; at 15:08:34 not yet, at 15:08:35 ok.
- **The second argument:** `wpfgo` is the only caller and passes one quoted argument. A variable named `now` in the shell has no effect. I found no way to a false "ok" here.

**3. `net` and `lintnew`.** `response code: 429`, `403` and `502`, `HTTP/1.1 429`, `HTTP/2 503`, "rate-limited.", "Rate limit." and "Quota exceeded" give `REFUSED`. A version `4.29.503`, a file size, a class name with 429, code 4290, "generate limits" and "separate limit of 429 tests" give `ok`. A missing log, an empty one, no argument and a folder give `NO-LOG` and 1. On the 22 real logs: 2 refusals, 20 `ok`. `lintnew` no longer lists a changed total, and it still lists a new id.

**4. Breakage.** `cold_meta.py`, `r8_check.py` and `vm_proof.py` have the stated blobs (`dce2a406…`, `e51fd0a2…`, `4af9b32a…`), and no hunk of the correction touches an embedded file. The counts (86 runs, nine sessions) and the commit lists (42 and 48 files) are unchanged. Every two- and three-digit decision row that is referenced is defined. Self-test rows 12, 13, 14 and 16 were re-run and match in the cases they list.

## Phase Completion Report (A6 correction, superseded)
---
story_id: "U-071"
phase: "plan-gate/plan-review"
verdict: "FAIL"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-071/plan-review.md"
story_status: "in-progress"
current_build_phase: "implementation"
errors: []
---

---

# Amendment A6 record (superseded by the A6 correction re-check above)

## Verdict: FAIL (iteration 3, Amendment A6 delta re-check, superseded)

## Summary (Amendment A6)

I reviewed what changed since the plan I passed with the A5 correction. The plan is uncommitted, SHA-256 prefix `876c1fa94bd8a649`; HEAD is `6df7393f`. Scope is ruling 73 with ruling 136 and the coordinator's addition: a path that sends a further forced-refresh run, or repeats a refused run, without the orchestrator's decision is a blocker.

**Result.** The design follows ruling 136, the tools do what the plan says on the real logs and files, and ruling 136 hides no defect that I found. Two gaps let a run go out that the ruling forbids: the older rule for cut-off runs (B-11), and `quiet12` without a time (B-12). Both need a line or two. Neither is reached by I4's normal path.

**What I read outside the plan and the evidence:** in the story's work folder, the raw Gradle logs (searched by `net`) and the four JaCoCo reports (by `base`); in the Gradle module cache, POMs (by `cold_meta.py`) and folder listings. Nothing was written there. No repository was contacted.

### Blockers

**B-11: a cut-off run is repeated by standing rule, without looking for a refusal and with the refresh included.**
- **Where:** 4.L item 4 (`plan.md:2303-2306`), D93 (`:3238`) and 4.R (`:2511-2513`): a run whose log has no `exit=` line stops the session, and "a later session re-runs that step once from its start (a writer pass from VMP step 1)". A6 did not change these rows.
- **Gap 1, a refused run:** a writer pass can print the 429 and then be cut off. The cut-off branch records `gstate` and never runs `net`, so D110 is not reached and the next session repeats the refused run. `net` would find it: a log with the 429 line and no `exit=` line gives `REFUSED`.
- **Gap 2, the refreshed pass:** if WPF is cut off, the same rule sends a second forced-refresh run. "From VMP step 1" is step c of I14 step 0, after `quiet12`. D114 lists D102, D110 and D111, but not D93, and "never twice in a session" does not cover a later session.
- **How likely:** low. Passes now take 4 to 5 minutes, below the tool's limit. It is still exactly the path the addition names.
- **Fix:** in 4.L item 4 and D93: "First `net` on the cut-off log; `REFUSED` is D110." In D93 and 4.R: "WPF is never repeated by this rule: D114." In D114: add D93 to its list.

**B-12: `quiet12` without a time says `quiet-ok` in the afternoon.**
- **Where:** 4.0, `quiet12() { s=$(date -u -d "$1" +%s) || return 1; …`.
- **What:** GNU `date` reads an empty string as today's midnight. Self-test row 4 ("no time": failure) passed only because it ran at about 03:00 UTC. With the clock set to 15:30 UTC, `quiet12 ""` and `quiet12` both print `quiet-ok hours=15` and return 0.
- **Effect:** an unset variable or a time that was not found in the log opens the refreshed pass, which is due after 15:08 UTC at the earliest.
- **Fix:** `quiet12() { case "$1" in 20??-??-??T??:??:??Z) ;; *) echo "quiet-NO-TIME"; return 1 ;; esac; …`.

### Observations (non-blocking)

**O-41 (medium): `net` misses some wordings of a refusal.**
- `Server returned HTTP response code: 429 for URL …` (Java's own form, which Robolectric's resolver uses), `HTTP/1.1 429`, "Rate limit.", "rate-limited." and "Quota exceeded" all give `net=ok`. Gradle's own wording is always found.
- I do not count this as a blocker, because I found no step that goes on after such a line: a refused fetch fails the run, the failure is a stop row, and D73 searches for the Java form before its one retry. I checked that search: it finds the line. At I7 the first download can already happen in WP(7), which runs the tests; there the stop comes from D27 and D37.
- **Fix:** use `(status code|response code:?|HTTP/[0-9.]+) *(401|403|429|5[0-9][0-9])` and drop the space at the end of the rate-limit pattern. In WP(7), look at D73 first when a test fails.

**O-42 (low): `net` says `ok` for a log that does not exist.** It prints `net=ok` with nothing after it and returns 0. 4.L reads the `exit=` line first, which catches it. Fix: `[ -s "$1" ] || { echo "net=NO-LOG"; return 1; }`.

**O-43 (low): `lintnew` prints the total line as a new id when the total changes.** `lint-new-id TOTAL issues=34 ids=12` appears if a count falls. It carries no "Error", so D113 does not stop on it. Fix: skip lines that start with `TOTAL`.

### Checks

**1. `net`.**
- **The refusal in the developer's log** gives `REFUSED` with host and file name. So do 401, 403, 429, 503, `Retry-After`, "rate limit exceeded", and a timeout together with a 429.
- **Other faults:** a timeout, a reset and an unknown host give `FAULT`; a TLS error, a refused connection, 404, 407 and 408 give `OTHER`, which stops.
- **False alarms:** none for library names and test counts containing 429 or 503, and none in the 20 other raw Gradle logs in the work folder. Both failed passes give `REFUSED`.
- **Coverage:** 4.0 and 4.L item 3 require it after every Gradle run, and every call in 4.0 runs by 4.L. The exception is the cut-off branch (B-11).

**2. `cold_meta.py`.** Blob `dce2a40667c577acb946ed98022de04cd7acf554`; the ten others equal the plan's list and the committed files.
- **Read-only:** it imports `os`, `re`, `sys` and the XML parser. Its only file access is reading, it opens no connection and starts no process. The listings of the cache's top folders were equal before and after.
- **Key test:** on the file before `6739a619` it names exactly the eight files that commit added. On that commit and on I2, I3 and HEAD: `missing=0`; 8 and 61 new components at I2 and I3, `unread-new=0`. Without a cache folder it exits with 2.
- **Use at I4 to I12:** a gap is recorded for the final pass and is not a stop (VMP step 4a, D112). That can be carried out and fits "known and accepted".
- **Silence is not taken for completeness:** the tool's text, step 4a ("no gap of the known kind was found") and the A6 table state the limits. 282 listed components have no POM in the cache; the tool prints that number each time.

**3. The writer pass without the refresh.**
- The command equals the design's D5 step 3 word for word. The proof, `also-trust=0`, the attribution and ENF are unchanged.
- **Does ENF pass when a parent or BOM is missing from the file?** Yes, by the research record of 2026-12-22 (`:17-18`): Gradle does not read a raw metadata file again while its parsed form is in the cache, so a warm cache cannot show the gap. The eight missing entries went unnoticed that way.
- The plan does not claim more than that: R25 says a cold build of an intermediate commit may fail.

**4. I14 step 0.**
- It stands before I14's edits, and G(14) runs with the final file.
- `quiet12`: the last refusal gives `quiet-NOT-YET earliest=2026-12-23T15:08:35Z`; 13 hours ago gives `quiet-ok`; an invalid time fails. Without a time: B-12.
- `--max-workers=2` can only make the run slower. No comparison reads its outputs. Whether it limits downloads is not tested, and the plan says so.
- **If the pass is refused:** D110 restores the verification file and ends the session; D114 keeps I1 to I13 and leaves the close to a later pass or a ruling. I found no path that commits a partial file.
- **"Nothing added" (exit 1)** is accepted in step 0 d only, and only if the first two proof lines and both trust counts are right. D29 still stops the increments.

**5. Rulings 133 and 134.**
- 4.0 and 4.R now name one work folder. `base` gives `base-ok` for I0 to I3 and `base-MISSING` for I4 (absent) and for I2's report under I3's name. D109 makes the report again before the first edit, without EV-T.
- `lintnew` reads the severity from the id list. The only id accepted beyond I0's is `ObsoleteLintCustomCheck`. A new id with severity Error is printed as such, 35 errors against 33 are shown, and a missing file gives `now=?`, which D113 stops on.

**6. The resumption in I4.** It can be carried out: the build files and the verification file equal HEAD, I3's report is in the work folder and passes `base`, and `I4-writer-attempt1.log` and `I4-writer.log` both exist for the renaming.

**7. Counts and breakage.**
- 8 + 10 + 3 + 3 + 6 + 13 + 11 + 12 + 12 = 78 runs, plus 8 resume checks = 86, in nine sessions; 27 done, 59 to come. One command with the refresh is left in the steps, WPF.
- The I4 list holds 42 files and the I14 list 48, each with a writing step.
- Every two- and three-digit decision row that is referenced is defined, D110 to D114 included.
- Self-test rows 1, 3, 5, 6 and 8 (I2 to I3: 121 added, 0 removed) were re-run and match, as do 9 and 10. Row 4 matches only in the morning (B-12).

### Not reached

- The effect of a warm cache on ENF was not tested; it rests on the research record.
- `--max-workers=2`, which needs Gradle.

## Phase Completion Report (Amendment A6, superseded)
---
story_id: "U-071"
phase: "plan-gate/plan-review"
verdict: "FAIL"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-071/plan-review.md"
story_status: "in-progress"
current_build_phase: "implementation"
errors: []
---

---

# A5 correction record (superseded by the Amendment A6 re-check above)

## Verdict: PASS (iteration 3, A5 correction re-check, superseded)

## Summary (A5 correction)

I reviewed what changed between the plan I failed (`ce07c3231a7edbf6`) and the corrected one (SHA-256 prefix `6252087748286ff5`, uncommitted; HEAD `9a455b6b`). Scope is ruling 73.

**Result.** B-10 is resolved, O-34 to O-38 are taken, and nothing the correction touched is broken. No blocker is open. O-39 should be corrected before the next session starts, because the plan gives two different instructions about the work folder.

**What I read outside the plan and the evidence:** I2's and I3's JaCoCo reports in session B's work folder; in `app/build`, the two APKs and `mapping.txt`, hashed by the plan's own state check. Nothing was written there.

### Checks

**1 and 2. `cov-diff`.** The extracted tool has blob `e51fd0a265e60b93a008665d045081c5573361cd`; the other nine equal the committed files.

| Case | Result |
|------|--------|
| real I2 and I3 | 2 `ROSE`, 2 `LINE-GAINED`, exit 0 |
| B-10: `MainViewModel` 52 to 0, `StatusPreference` 45 to 97 | `FELL`, exit 1 |
| two `activity` classes down 9 each, a third up 18 | 2 `FELL`, exit 1 |
| one `activity` class down 3, another up 3 | `NOISE`, exit 0 |
| one `activity` class down 10; down 11 | exit 0; exit 1 |
| a `mail` class down 1 | `FELL`, exit 1 |
| one line lost and one gained in `BackupWorker.kt`, counts equal | `LINE-LOST`, exit 1 |
| a covered line missing from the new report | `LINE-GONE`, exit 1 |
| a changed total together with five lines no longer run | `TOTAL`, `LINE-GONE` and five `LINE-LOST`, exit 1 |
| no reports given; one missing | `LINES-NOT-COMPARED`, exit 1 each |

**The exception in D39.**
- **Does the tool tell the cases apart?** Yes, from the reports alone. A line still in the report but with no covered instruction is `LINE-LOST`; a line that is no longer in the report is `LINE-GONE`.
- **Can a lost test pass as "no longer counted"?** No. A test that stops running a line leaves the line in the report. The table's case with a changed total shows it: the lost lines are printed beside the line that is gone, and they stay a stop.
- **What the reports do not show** is why a line is gone: the compiler, a JaCoCo filter or a missing class folder. A missing class is `GONE`, which the exception does not cover. For single lines, D39 asks for an explanation by the raised component, line by line.
- **Scope:** the exception applies where 2.9 allows a changed total "explained by" the component, that is I3 to I6 and I12. The limit to `.kt` files is written for I5. I judge it narrow enough.

**3. `normalize`.** The real I0, I2 and I3 files pass with 28 sections, and I2 against I3 still ends `ALL EQUAL`. A rule between two sections, a missing end line, a header inside a section and a last section without its end line each give exit 1, and no file is written.

**4. O-36 to O-38.** I3 step 1a records new I3 hashes after a repeated gate run, and D108 says so. The plan's state check, run from its text, prints nine `OK`, `committed-evidence` included. Rulings 130 and 131 are cited as made. Record 37 is not in the decision appendix yet, as you said.

**5. The work folder across sessions.**
- **If a report is missing, the plan stops** (D109). It never falls back to the class counts alone.
- **Rebuilding it:** D109 says that a gate run at the previous commit would be needed and leaves the decision to the orchestrator. It gives no procedure. It can be done without a checkout: before the increment's edit the tree is the previous commit's; after it, `rs` on the increment's files gives that state back. EV-T must not be run for it, because it would overwrite committed evidence; only the report is copied to the work folder.
- **The kept reports are the right ones today:** `jacoco_class_lines.py` on I2's and I3's kept reports gives the two class files in the evidence byte for byte.
- The plan's text on this is not consistent, see O-39.

**6. Breakage.** The new blob is stated in 4.0's table, in 4.0's list and in the A5 table, and in short form in I0 step 2 and 4.R; the old one appears nowhere. The I3 list says 41 files and the totals say 81 runs. Every two- and three-digit decision row that is referenced is defined, D109 included. Self-test rows 16 to 21 and, in part, 23 and 24 were re-run and match; the old modes `seeds-diff` (9 refused at I3) and `rules` (ten `OK`) behave as before.

### Observations (non-blocking)

**O-39 (medium): the plan gives two instructions about the work folder.**
- **Where:** CMP (`plan.md:2247-2248`) says every later session uses the same `WORK` folder. 4.R (`:2306-2308`) still says "A new session has a new scratch folder" and that no later step reads the old one, naming CMP. 4.0 (`:1240`) places `WORK` in "the developer's own session scratch folder".
- **Effect:** a developer who follows 4.R would stop at the first CMP on D109. That is a false stop, but it would come after a writer pass and a gate run.
- **Fix:** in 4.0 and 4.R, say that `WORK` is the one folder used since session A, and that `<p>-jacoco.xml` in it is read by CMP. Add a check to 4.R, before any edit: the file exists, and `jacoco_class_lines.py` on it gives `$E/<p>-jacoco-classes.txt`. If not, the tree is still the previous commit's, so one gate run there makes the report again (`cp $JX $WORK/<p>-jacoco.xml`, no EV-T).

**O-40 (low): `cov-diff` does not check that a report belongs to its class file.** It takes any two readable reports. The check proposed in O-39 closes this for the previous increment; EV-T writes both files of the current one together.

### Not reached

- Self-test rows 22 and 25 (the altered and deleted evidence file), and a full CMP(3).

## Phase Completion Report (A5 correction, superseded)
---
story_id: "U-071"
phase: "plan-gate/plan-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-071/plan-review.md"
story_status: "in-progress"
current_build_phase: "implementation"
errors: []
---

---

# Amendment A5 record (superseded by the A5 correction re-check above)

## Verdict: FAIL (iteration 3, Amendment A5 delta re-check, superseded)

## Summary (Amendment A5)

I reviewed what changed since the plan committed with Amendment A4. The plan is uncommitted, SHA-256 prefix `ce07c3231a7edbf6`; HEAD is `9a455b6b`. Scope is ruling 73, read with rulings 130 and 131.

**Result.** The analysis of I3's four stops is right: I reproduced it on the real files. Ruling 130's evidence is confirmed, and ruling 131's ground holds. One blocker: the new `cov-diff` accepts a large fall in an `activity` class when another class of that package rises. I3 itself is not affected, because no `activity` class moved, but the tool is about to be written into the evidence folder and used for every later increment.

**What I read outside the plan and the evidence:** session B's work folder (I2's R8 output folder, both release dex files, both JaCoCo reports); in `app/build`, `mapping.txt`, the two APKs (hashed only) and the unit-test manifest; the cached Dagger jar. Nothing there was written. My scratch files are in my own folder.

### Blocker

**B-10: `cov-diff` calls a fall of any size in `activity` noise if the package's sum stays within 10.**
- **Where:** `r8_check.py cov-diff`, `inside = abs(total(new) - total(old)) <= 10` and `elif n.startswith(act) and inside: verdict = 'NOISE'`; used by CMP for every increment (D39).
- **Reproduced:** I2's class file with `MainViewModel` changed from 52 covered lines to 0 and `StatusPreference` from 45 to 97: both lines `NOISE`, `coverage-not-accepted=0`, exit 0.
- **Why it blocks:** ruling 131 makes a falling covered count a stop and allows `activity` only a move of up to 10 lines. Here a class loses all its coverage and the check passes. It is a possible false pass under ruling 73.
- **How likely:** low. I0 to I3 show no `activity` class moving at all. Outside `activity` the tool judges each class, and it is right there: a fall of 3 in one `mail` class with a rise of 3 in another gives `FELL`, exit 1.
- **Fix:** call a class `NOISE` only if its own covered count also moved by at most 10: `elif n.startswith(act) and inside and abs(new[n][0] - old[n][0]) <= 10`. This changes the tool's blob, which the plan states in 4.0's table, 4.0's list and 4.R step 3. It should land before session B2 writes the tool.

### Observations (non-blocking)

**O-34 (medium): `cov-diff` does not judge an exchange of lines inside one class.** With one line of `BackupWorker.kt` lost and another gained, the class counts are equal, so nothing is counted; the two `LINE` entries are printed and the exit code is 0. The ruling speaks of counts, so this is not a blocker. The lines are printed only when both reports are in the work folder. Fix, best made together with B-10: count a `LINE … True -> False` outside `activity` as not accepted.

**O-35 (low): `normalize` drops text outside a section without a word.** A rule placed between two sections, or in a section without its end line, gave `ALL EQUAL`. This is older than A5; I had not tested it before. The real I2 and I3 files have 28 headers, 28 end lines and no text outside a section, so ruling 130 (b) stands on complete files. Fix: print the number of such lines and exit 1 if it is not 0.

**O-36 (low): D108's repeat of G(3) conflicts with hashes stated elsewhere.** After a new gate run, I3 step 1a still expects `f3ea219f…` and `d9276032…`, and D107 speaks only of the I2 files. Fix: say that after a repeat the two I3 hashes are recorded anew.

**O-37 (low): 4.R does not check that committed evidence is unchanged.** CMP reads the `I2-*` and `I0-*` files from the working tree, but no check covers a changed one. Today `git status` shows none. Fix: add `git status --porcelain -- $E` and expect only the story's new files.

**O-38 (info): rulings 130 and 131 are made.** The plan still says "proposed" or "needs the orchestrator's ruling" in 2.9 (`:888`), D39, D42, the A5 table and the Verdict. The conditions in D42 and D39 match the rulings.

### Checks

**1. The tool.** Extracted blob `e40f5f9bef4f33560d206510310641bcd5ed3026`, as stated; the other nine equal the plan's list and the committed files.
- **Real files:** I2 against I3 and I0 against I3 give 28 sections, four `TRAILING-BLANKS` (appcompat, hilt-android, hilt-work, lifecycle-runtime), `ALL EQUAL`. The new tool rebuilds the committed I0 and I2 normalised files byte for byte.
- **Is ignoring a trailing blank line safe?** Yes. Only lines without any visible character at the end of a section are left out, and no rule can be in one. What the tool does lose is O-35.

| Attempt | Result |
|---------|--------|
| a rule added in the AGP default section | `CHANGED +1 -0`, exit 1 |
| a rule reworded in `work-runtime` | `CHANGED +1 -1`, exit 1 |
| a section removed | `REMOVED`, exit 1 |
| a second section with the same key and one more rule | `ADDED … #2`, exit 1: two sections do not collapse |
| manifest: one attribute, a byte-order mark, a space inside a tag, a lone CR, UTF-16 | each `text=different`, exit 1 |
| seeds: an app class, a Tink class, a constructor, a method missing from the mappings, a removed line, an empty new file | each refused, exit 1 |
| seeds: a missing dex file, a missing mapping | Python error, exit 1 |
| seeds: I3's dex given for both builds | 8 of 9 refused, exit 1 |

`same-text` reads only CR LF as LF. `seeds-listed` reads access flags and code offsets from the two `classes.dex` files named on the command line, and any error ends in exit 1.

**2. Ruling 130's evidence, confirmed by me.**
- I2's kept output gives back the committed `I2-seeds-core`, `I2-usage-core` and `I2-kept-names-all` byte for byte, and I2's dex has the class and method counts of `I2-r8.txt` (3,498 and 23,027).
- The tool prints nine `LISTED` lines, `refused=0`, with the four hashes the plan states.
- Independently of the tool, the SDK's `dexdump` shows the methods without code in the three classes: the same nine in both files (`u`, `t`, `B` to `H`), all `0x0401`.
- I did not look into why R8 9.5 lists them.

**3. The resumption.** I ran the state check from the plan text: eight `OK`.
- CMP(3) reads evidence files only, and `evidence` covers all 32 of them. L(3) runs Gradle itself.
- From `app/build` the plan still needs the mapping (hashed), the class folders and the unit-test manifest. Those two are not hashed. They are covered indirectly: sources and build files are unchanged and both APKs are still G(3)'s, so another run on this tree would produce the same content. I judge that sufficient.
- If a check fails, D108 separates a changed tree (stop) from changed outputs (one gate run with EV-T and EV-B, then on). See O-36.
- The verification file's difference from HEAD is an exception named for this one resumption. The general check in 4.R is unchanged.

**4. I3 step 1a.** Both parts can run as written.
- On the real unit-test manifest all six receivers count `1`, and the broadcast search at HEAD gives `sends-exit=1`. The new task `mergeDebugUnitTestManifest` is in `I3-gates.txt` and not in `I2-gates.txt`.
- **Proves:** the app's receivers are in I3's unit-test manifest, and neither the app nor its tests send a broadcast.
- **Does not prove:** that they were absent at I2, that Robolectric creates them from the manifest, or that no library sends one. The plan says so.
- **Weight:** "recorded" is right. With an equal case list and equal results, no broadcast sent, and only two implicit constructors newly run, no test result changed. A test that passes for another reason is possible in theory, and R24 names it.

**5. Commit list and counts.** The I3 list expands to 41 different files; the ones not yet there are the six that B2 writes. 8 + 10 + 3 + 7 + 13 + 11 + 12 + 10 = 74 runs, plus 7 resume checks = 81, in eight sessions.

**6. Breakage.** Every two- and three-digit decision row that is referenced is defined, D107 and D108 included. Old modes work as before: `rules` ten `OK`, `closure` 27 and 0, `seeds-diff` 9 refused at I3, and the section-against-jar comparison gives 0 with both header forms. Self-test rows 2, 7, 8, 9 and 13 were re-run in the parts named above and match, apart from B-10, which row 8 did not cover.

### Not reached

- `services` with the new tool, and a full CMP(3).

## Phase Completion Report (Amendment A5, superseded)
---
story_id: "U-071"
phase: "plan-gate/plan-review"
verdict: "FAIL"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-071/plan-review.md"
story_status: "in-progress"
current_build_phase: "implementation"
errors: []
---

---

# Amendment A4 record (superseded by the Amendment A5 re-check above)

## Verdict: PASS (iteration 3, Amendment A4 delta re-check, superseded)

## Summary (Amendment A4)

I reviewed what changed since the A3 correction I passed. The plan is uncommitted, SHA-256 prefix `783b148583b50c4b`; HEAD is `9bd8f37e`. Scope is ruling 73. Scratch work ran in my own folder outside the repository; the clone used for the restore tests was a scratch clone.

**Result.** The four points hold when run. I could not make the new distribution check pass falsely, and it changes nothing in the Gradle user home. No blocker is open; three low observations.

**My own miss.** The check that stopped session A was in the plan I passed. In iteration 1 I accepted that the wrapper keeps the archive after unpacking and did not verify it, although other distributions were on this machine to look at.

### Checks

**1. `dist_proof.py`.** I extracted it (blob `9948d20580ff7729145509bc74f22dba3424ce46`, as stated), read it completely, and ran it with HEAD's wrapper jar, a properties file with the 9.9.2 lines, the developer's log and the installed 9.9.2:

| Case | Result |
|------|--------|
| as in I1 step 4 (self-test row 1) | eight `OK`, `ALL OK`, exit 0; marker 01:45:55Z |
| the work folder of an earlier run given again | `STOP: the work folder exists`, exit 1 |
| properties file with another checksum and address | 2 `FAIL`, exit 1 |
| log without the download line | 1 `FAIL`, exit 1 |
| run times of another day | 1 `FAIL` on the marker, exit 1 |
| no distribution folder | Python error, exit 1 |
| a jar altered so that it ignores the checksum | 2 `FAIL`, exit 1 |
| the same altered jar with its own hash given as the expected one | 1 `FAIL` (wrong sum accepted), exit 1 |

- **Gradle user home:** the code writes only below its work folder and passes `-g <work>/…/home` to the wrapper. Listings of the 9.9.2 folder, of `dists` and of the home's top level were equal before and after all runs.
- **D18** fires on the wrapper's own refusal, on any `FAIL` or `STOP`, and on any `proof-exit` other than 0. That includes a Python error or a timeout, so every other outcome is a stop. A missing archive is no longer a stop.
- **Honesty:** the plan states that the archive's hash is not recomputed, that the pinned value at the time of the download rests on the log, that the marker alone proves nothing, and that Q-1's own source is not re-proven. My "no sum" run confirms the third point. Two smaller limits are not named (O-32).

**2. The first attempt's evidence.**
- The rename block gives `attempt1-kept-exit` 0 on the first run, 0 when repeated after a new file was written, and 1 when a file had been overwritten first.
- No later step writes a `-attempt1` name.
- AC-6 (g) is shown from the kept download log and `I1-dist-proof.txt`.
- The I1 list expands to 93 different files, so 92 are staged if `gradlew` is unchanged.

**3. `rs`.** Run on a scratch clone with all eight files:
- Altered and restored: `rs-ok 8`, all hashes equal HEAD's, porcelain empty, the index clean, `gradlew` still 100755. `gradlew.bat`, `build.gradle` and the verification file come back CRLF, the others as HEAD's bytes.
- The old command form left `app/build.gradle` listed as modified, as the plan says. `rs` also repairs a file that has HEAD's content with CRLF.
- An unknown file and a file with a staged change are refused with 1, and the staged change is kept.
- **The git command:** `git restore --staged --worktree` renews the index entry to HEAD's and stages nothing. Constraint 7 forbids other commands, 4.M rules out `git checkout`, and AC-17 (a) prescribes `git restore`. I judge the choice sound.
- **A restore at the wrong moment:** `rs` cannot tell a wanted edit from an unwanted one, and it prints `rs-ok` either way. I checked every place that calls it: each is a stop row, a step that re-applies the edit afterwards, or VMP step 1, which names only the verification file. A lost edit would also show in CK's numstat. No finding.
- **4.M** (self-test row 10): both restore forms give HEAD's hash and an empty porcelain line.

**4. The probe.**
- The android-35 `Provider` class has `getName()`, `double getVersion()`, `getInfo()` and `toString()`, and no `getVersionStr()`.
- Compiled against that jar, the old text gives the log's two errors at lines 32 and 37, and the new text compiles.
- On JDK 25, `Provider.toString()` uses the fields `name` and `versionStr` (read with `javap`). That Robolectric takes `java.*` classes from the running JDK is recalled, not tested. What it means for a changed library is O-31.
- The probe is repeated in 4.R step 4, before any wrapper change.
- All ten blobs equal the plan's list. The developer's folder holds the eight unchanged ones and the old probe text.

**5. Counts and sessions.**
- 8 + 10 + 10 + 13 + 11 + 12 + 10 = 74 runs, plus 6 resume checks = 80.
- 4.R's checks hold today: no `U-071 S2-` commit, nothing before `foreign-on-paths-end`, porcelain empty on the story's paths, and `2893e6a0..HEAD` changes files under `sdlc/` only.
- The order of the resumption can be carried out as written: checks, keep the files, write the two tool files, repeat the probe, I1 from step 1.

**6. Breakage.** Every two- and three-digit decision row that is referenced is defined, D105 and D106 included. The two new tool texts and the three attempt files pass the plan's `scan.py`. Self-test rows 1, 2, 7 and 11 were re-run and match; so do 3, 9, 10, 12 and 13.

### Observations (non-blocking)

**O-31 (low): the probe will not show a changed Conscrypt version.** The cached `conscrypt-openjdk-uber` 2.5.2 passes the fixed number 1.0 to `Provider`, so its `toString()` says "version 1.0" whatever the library version is. The old probe text had the same limit. The probe still shows a changed provider, order, protocol list or suite list, and I7 step 5 shows the library version. Fix: say in I7 step 8 and D96 that the Conscrypt version is read from step 5's classpath, not from the probe.

**O-32 (low): two limits of the distribution check are not listed.** (a) The tool tests the jar of `$START`. That this was the jar in use at the download rests on the log of the first attempt, as point (ii) says for the properties file. (b) The tool looks at the marker's time, not at the unpacked files, so a change to them after the download would not be seen. Fix: add both to "What it does not prove".

**O-33 (info): one stale figure.** `plan.md:719` still says "71 Gradle runs, six sessions". A4 says its own counts are in force.

### Not reached

- The probe under Robolectric, which needs Gradle.
- Self-test rows 4, 5 (the planner's own listing) and 8 as the planner ran them. I made my own listing, and tested a verification file with LF line ends through `rs`: `rs-ok 1`.

## Phase Completion Report (Amendment A4, superseded)
---
story_id: "U-071"
phase: "plan-gate/plan-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-071/plan-review.md"
story_status: "in-progress"
current_build_phase: "implementation"
errors: []
---

---

# A3 correction record (superseded by the Amendment A4 re-check above)

## Verdict: PASS (iteration 3, A3 correction re-check, superseded)

## Summary (A3 correction)

I reviewed what changed between the plan I failed (`506ed97442b832c1`) and the corrected one (SHA-256 prefix `0fea3a24ceceb931`, uncommitted; HEAD `e38da720`). Scope is ruling 73.

**Result.** B-9 is resolved, O-26 to O-29 are taken, and nothing the correction touched is broken. No blocker is open. One low observation is new (O-30).

### Checks

**1. B-9 resolved.** I took both commands from the plan text (`plan.md:868`, `:870`) and ran them in one sequence without cleaning up in between:

| Input | `in-jar-exit` | `section-equals-jar-exit` |
|-------|---------------|---------------------------|
| cached `dagger-2.59.2.jar` | 0 | 0 |
| a path that does not exist | 2 | 1 |
| a jar without the entry | 1 | 1 |
| the real jar again | 0 | 0 |
| one word changed | 0 | 1 |

**2. The same defect class elsewhere.** Changed places I ran, with the commands taken from the plan:
- **Blank-line fallback (`:874`):** extra blank lines `0` (raw comparison `1`), a changed word `1`, both inputs missing `2`.
- **I7 step 6 (`:2215`):** the cached `monitor-1.8.0.aar` gives metadata `1` with `entries-read=0` and manifest `0`; a missing AAR after it gives `1` and `1` and leaves no file; the real one again gives `1` and `0`.

I read, but did not run, the `rm -f` lines of EV-T (`:1744`) and EV-B (`:1759`). They cover every file those blocks write by path, except `entry.bin`, which is hashed only after a successful read. I agree with the planner that `entry.bin`, VMP step 3, I14 step 4 and files written with `>` are safe. One remaining place is O-30.

**3. My observations.**
- **O-26:** `gstate` prints `jps-failed stop (row D52)` and returns 1, both with `jps` missing and with a `jps` that prints a line and exits 3. The normal states are unchanged on my simulated list.
- **O-27:** the comment names SDK 24, 29 and 35 (`:981`) and is still three lines.
- **O-28:** D104 names D33 for a mismatch, at I1 too, and D25 only for a missing entry.
- **O-29:** SC-P7 and SC-P8 are marked ruled, H-11 is settled, and the Verdict says no scope concern is open.
- **Blob:** the tool I extract has blob `dd7f88787e3694f22d730f37f4d41f72e4d26a8b`, equal to the value stated in 4.0 and I0 step 2.

**4. Breakage.** Every two- and three-digit decision row that is referenced is defined. The run counts are unchanged (71 and 76). Self-test rows 18, 20, 21, 24 and the simulated half of 25 were re-run and match the table.

### Observation (non-blocking)

**O-30 (low): `sanitize.py` keeps an older output when it refuses or cannot read its input.**
- **What:** it writes by path and exits 1 without touching the old file. I confirmed this for a refused line and for a missing input. EV-T and EV-B are now protected; the single calls elsewhere are not, for example `I<k>-kotlinc.txt`, `-vm-proof.txt`, `-writer.txt`, `-probe.txt` and the mutation files.
- **Where it would matter most:** I5 step 3 counts `coroutineContext` in the sanitised `I5-kotlinc.txt`, so a stale file could supply the `0`.
- **Why it is not a blocker:** the step must be repeated for the same increment after a complete first run, and the tool must then refuse a log of the same shape that it accepted before. It prints `REFUSED`, or a Python error, when that happens. I found no path in the plan that leads there.
- **Fix:** one sentence in 4.0: "Before every single `sanitize.py` call, `rm -f` its output; a call that does not print `written <n> lines` stops the step."

### Not reached

- The EV-B block on synthetic APKs (row 22), and `gstate` on this machine's own process list.
- A writer pass with the forced refresh, which needs Gradle and the network.

## Phase Completion Report (A3 correction, superseded)
---
story_id: "U-071"
phase: "plan-gate/plan-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-071/plan-review.md"
story_status: "in-progress"
current_build_phase: "planning"
errors: []
---

---

# Amendment A3 record (superseded by the A3 correction re-check above)

## Verdict: FAIL (iteration 3, Amendment A3 delta re-check, superseded)

## Summary (Amendment A3)

I reviewed what Amendment A3 changed (`plan.md:231-301` and every hunk of `git diff HEAD -- plan.md`) and what those changes touch. The plan is uncommitted, SHA-256 prefix `506ed97442b832c1`; HEAD is `e38da720`. Scope is ruling 73: a finding that can only cause a false stop is an observation; a possible false pass is a blocker.

**Result.** The facts and rulings are carried correctly. There is one blocker, B-9: the new jar proof can print `0` twice without having read the jar. It takes a wrong jar path after an earlier successful proof, so it is unlikely and noisy, but it is a false pass that the `unzip` form did not have. The fix is one `rm -f`.

### Blocker

**B-9: the jar proof of 2.10 reads files left over from an earlier proof.**
- **Where:** `plan.md:833` (`zip-list … $WORK/jar-list.txt; grep …; echo "in-jar-exit=$?"`) and `:835` (`zip-read … $WORK/jar.raw; tr … < $WORK/jar.raw > $WORK/jar.txt; git diff …; echo "section-equals-jar-exit=$?"`).
- **What:** when the archive cannot be opened, both modes fail before they write their output. The commands are joined with `;` and use fixed file names, so `grep`, `tr` and `git diff` then read the previous proof's files. The exit codes of `zip-list` and `zip-read` are not printed.
- **Reproduced:** a correct proof on `dagger-2.59.2.jar`, then the same commands with a path that does not exist: `in-jar-exit=0` and `section-equals-jar-exit=0`. The only sign is a Python traceback on the terminal.
- **Half of it is already caught:** with an existing jar that lacks the entry, `section-equals-jar-exit` is also a stale `0`, but `in-jar-exit=1` stops the developer.
- **Effect:** a rule section could be recorded as shown inside the raised component's jar when that jar was never read. Under ruling SC-P1 that is the evidence for accepting the section.
- **New in A3:** the old `unzip -p … | tr … > $WORK/jar.txt` emptied the file on failure and so gave `1`.
- **Fix:** begin `:833` with `rm -f $WORK/jar-list.txt;` and put `rm -f $WORK/sec.txt $WORK/jar.raw $WORK/jar.txt;` before the `section` call in `:835`. I tested the removal of the three jar files: a real jar gives `0` and `0`, a missing jar `2` and `1`, a jar without the entry `1` and `1`.

### Observations

**O-26 (medium): `gstate` prints only `gstate-end` when `jps` cannot run.**
- With `JDKBIN` pointing nowhere, the output looks like "no build in progress". The error goes to stderr, and D52 (a vanished tool) covers it, so I do not count it as a false "go". The earlier process listing had the same weakness.
- **Fix:** test first: `[ -x "$JDKBIN/jps.exe" ] || { echo "gradle-daemon unknown"; echo gstate-end; return; }`.

**O-27 (low): E7.2's comment omits SDK 35.** `plan.md:944` will write "runs this suite at SDK 24 and 29 on JDK 25". U-075 added tests at SDK 35 (`sdk = [35]` twice at HEAD). The sentence is true but incomplete. Fix: "at SDK 24, 29 and 35".

**O-28 (low): D104's list of stops names D25.** D25 handles a missing entry at I1 by a writer pass; it is not a stop. A mismatch there is D33. Fix: remove "D25 at I1" from "is always a stop", or write "a missing entry at I1 is D25".

**O-29 (info): SC-P7 and SC-P8 are now ruled.** Mark `:2605` "Ruled: targets stay as resolved on 2026-11-21; newer releases belong to a later refresh story" and `:2606` "Confirmed". H-11 and the Verdict's "SC-P7 is open" follow.

### Checks

**1. Archive modes.**
- I extracted `r8_check.py` from the first fenced block after its marker, with LF. Its blob is `dd7f88787e3694f22d730f37f4d41f72e4d26a8b`. The plan states no blob for it, so there was nothing to compare with. Against the A2 version the change is 21 added lines and none removed.
- B-8 reproduction, U-068's `I5-configuration.txt` against the cached `dagger-2.59.2.jar`:

  | Case | Result |
  |------|--------|
  | identical text | `0`, with 0 CR in both files |
  | one changed word | `1` |
  | jar entry with CRLF | `0` |
  | trailing blank lines | `1`, as the plan says before its fallback |

- No operative step calls `unzip`, `zipinfo`, `diff` or `cmp`. The remaining mentions are in the history sections, which A3 declares superseded, or say that the tools are not used.

**2. Dependency verification.**
- Baseline at HEAD: 808 components, 1,468 artifacts, 3 `<trust`, 0 `<also-trust`. Only `6739a619` changed the file since U-068's start (`34 0`), and `vm-since-base-exit=0`.
- The `also-trust` check is correct and needed:

  | Synthetic file | `proof-exit` | `also-trust` |
  |----------------|--------------|--------------|
  | one entry added | 0 | 0 |
  | a second value nested under an existing checksum | 1 (nothing added) | 1 |
  | both | **0** | 1 |
  | a checksum replaced, one entry added | 1 | 0 |

- The proof script alone does not see a nested second value, so my iteration-1 statement that the set comparison proves "no trust added" was too wide. With `also-trust=0` and `trust=3` the additions-only proof is sound. D103 and I14 step 4 carry it.
- That Gradle nests the element under a forced refresh was not tested here either; it needs Gradle.

**3. `gstate`.** Run on a simulated `jps` list with CRLF line ends:
- an idle daemon gives `idle`; a daemon last marked busy gives `busy`; a daemon with no marking gives `unknown`;
- a wrapper client, a wrapper jar in a path with a space, and a Gradle worker each give `build`; a Kotlin daemon is `recorded`;
- a reused process id with an old idle log and a newer busy log gives `busy`.

No listed build was read as idle. See O-26 for the case where `jps` itself is missing.

**4. Start state.** I ran the plan's `oldtext_check.py` on `e38da720`'s production files and HEAD's build files, workflow and `code-location.md`: all 46 entries `OK`. The anchors are at `BackupWorker.kt:343` and `RestoreWorker.kt:311`, `:399`, as A3 says for this stage. A mismatch at I0 stops through D6. I did not re-derive the predicted texts after U-074 and U-079.

**5. Breakage.**
- The run counts add up: 6+5+4+4+6+13+5+6+12+4+2+4 = 71, plus five resumptions = 76.
- Every two- and three-digit decision row that is referenced is defined, D102 to D104 included.
- The start-state drift is as I0 expects: `2 2 app/build.gradle` and `34 0 gradle/verification-metadata.xml`.
- Self-test rows re-run: 1, 3, 4, 10 and 14 in full, and the counts of 12. All match the table.

### Not reached

- The EV-B lines on real APKs, `dexdump`, and I7 step 6 on the cached AAR (rows 6 to 9 and 11).
- A writer pass with the forced refresh, which needs Gradle and the network.

## Phase Completion Report (Amendment A3, superseded)
---
story_id: "U-071"
phase: "plan-gate/plan-review"
verdict: "FAIL"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-071/plan-review.md"
story_status: "in-progress"
current_build_phase: "planning"
errors: []
---

---

# Amendment A2 record (superseded by the Amendment A3 re-check above)

## Verdict: PASS (iteration 3, Amendment A2 re-check, superseded)

## Summary (Amendment A2)

Ruling 65 sets the scope: B-8 and the self-test table only. The plan is uncommitted, with SHA-256 prefix `eb3c19ed51119212`; HEAD is `fd70325a`. I read nothing under `app/`.

**Result.** B-8 is resolved, and the self-test claims I spot-checked hold. Nothing outside A2's stated change moved. There are no open blockers.

### Checks

**1. B-8 resolved.**
- **The tool change.** I extracted `r8_check.py` from the plan as it now stands. `git diff --no-index` against my A1 extraction shows exactly one changed line: the `section` mode's `open(…, 'w', encoding='utf-8', newline='\n')`.
- **The 2.10 command** (`plan.md:752`) still strips CR from the jar copy.
- **My reproduction, re-run:** U-068's committed `I5-configuration.txt` was normalised, and section `jar-rules:lib/META-INF/com.android.tools/r8/r8.pro` was compared with `META-INF/com.android.tools/r8/r8.pro` from the cached `dagger-2.59.2.jar`.
  - Identical text: `section-equals-jar-exit=0`, with 0 CR bytes in both files.
  - One word changed in the jar copy: `exit=1`.

**2. The self-test tables. I ran the following myself:**

| Row | What I ran | Result |
|-----|------------|--------|
| 2, 3 | the B-8 comparison above (identical; changed word) | `0` and `1`, as the table states |
| 4 | blank-line fallback: jar copy plus two trailing blank lines, raw comparison, then `grep -v '^[[:space:]]*$'` copies | raw `1`, fallback `0`, as stated |
| 5, 6 | `services` on my A1 test APKs (I2, renamed I3, changed-implementation I3), then CMP's `grep '^PAIR '` plus `git diff --no-index --quiet` | renamed `0`, changed `1`, as stated |
| 7, 9 | `seeds-diff` on `seeds-core` files written by `r8_check.py core` (CRLF) with an LF `--prev-ksp` file and fake generated roots at the plan's relative paths; a `Hilt_App` member at I4, then the same line at I3 | `MATCH Hilt_*`, exit 0; at I3 `NO MATCH`, exit 1, as stated |
| Table 2, "same producer" | CMP's byte comparison of `seeds-core.txt` written twice by `core` from the same input | both CRLF (2 CR in 2 lines), `exit=0`. So the "same producer, same line endings" claim holds |
| Machine fact | `python -c "print('a')" > f` | `b'a\r\n'`. Python's redirected stdout is CRLF here, as A2 says |
| 13 | CMP's `$(grep …)` lines over a mixed CRLF/LF `r8.txt` | no CR in the resulting line |

**3. Nothing else moved.**
- Apart from the one `section` line, the tool is byte-equal to my A1 extraction.
- `services` (rows 5 and 6) and `seeds-diff` (rows 7 and 9) behave as they did in the A1 re-check.

### Observations (ruling 65 item 3: can only cause a false stop)

**O-25 (low): a fresh checkout of committed evidence can give a false stop.**
- **Where:** A2's own carried note (`plan.md:~222`).
- **What:** same-producer comparisons of CRLF evidence files written in an earlier session (for example `<p>-seeds-core.txt`, `<p>-jacoco-classes.txt`) rely on the working-tree copy keeping its CRLF. A fresh checkout or a `git restore` of those files would rewrite them under `core.autocrlf=true`. A byte comparison could then differ by line endings only.
- **Why it is not a blocker:** it can only make a comparison report "different", so the developer stops and reports. It can never pass a real difference, and no step of the plan restores evidence files.
- **Fix:** recorded only; the build's stop-and-amend route handles it if it occurs.

### Open blockers

None.

## Phase Completion Report (Amendment A2, superseded)
---
story_id: "U-071"
phase: "plan-gate/plan-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-071/plan-review.md"
story_status: "in-progress"
current_build_phase: "planning"
errors: []
---

---

# Amendment A1 record (superseded by the Amendment A2 re-check above)

## Verdict: FAIL (iteration 3, Amendment A1 delta re-check, superseded)

## Summary (Amendment A1)

I reviewed only what Amendment A1 changed (`plan.md:139-165`) and what those changes touch. The plan is uncommitted, with SHA-256 prefix `d96504d043853c39`; HEAD is `fd70325a`. I read nothing under `app/`.

**Result.** B-7 is resolved, and the other amended items are consistent. The amendment introduces one new blocker, B-8: the new section-versus-jar comparison (`plan.md:691`) cannot pass in Windows Git Bash. It is a one-word fix.

### Checks

**1. B-7 resolved.**
- **The data is written before it is read, at every increment.** EV-B writes `$E/I<k>-services.txt` (`:1573`) from that increment's own release APK and `mapping.txt`, and EV-B runs before CMP. CMP (`:1601-1603`) reads I0's, `<p>`'s and its own `PAIR` lines, all of which are in STD or I0SET. So I3's `clean` no longer matters.
- **2.11 is now mechanical.** The Q-13 row (`:725`) pairs I2's and I3's `ENTRY` lines by original name and names the stops. D101 (`:2304`) and D44 carry them.
- **Test of the tool.** I extracted `r8_check.py` verbatim (`:1219-1428`; `zipfile` imported) and built zips and mappings in scratch:
  - an I2 APK with `q4.b0`, `v4.t` and an unmapped `CharsetProvider` entry, against an I3 APK where the same services are renamed `b0`, `t` and the implementations `c`, `d`: the `PAIR` lines are equal (`services-pairs exit=0`), and the `ENTRY` lines show the renames;
  - a changed implementation: `exit=1`;
  - an unmapped (non-obfuscated) entry whose APK name changed: shown as `(unmapped)`, and its `PAIR` line differs, so `exit=1`, the stop 2.11 names;
  - `#` comments and blank lines in a services file are ignored.

**2. Other amended items.**
- **O-21 (`--prev-ksp`).** A removed `RestoreWorker_HiltModule` gives `MATCH … (generated at the previous increment)` with the previous KSP list, and `NOT-GENERATED` without it.
- **Tightened refusals.** `androidx.work.impl.WorkDatabase_Factory` at I4 gives `NO MATCH`. Lines under `androidx.work.`, `androidx.core.app.`, `androidx.profileinstaller.` and `androidx.room.`, and non-`smssync` lines at I5, are refused. All of this is stricter than ruling 58, only in the safe direction, and D42 states it (`:2245`). D43 is unchanged.
- **O-22.** The "after dropping the leading `lib/`" wording is at `:689`.
- **O-23.** `B29_ID=U-075` and its path are at `:1738`; `WorkerForeground.kt` is named at `:46` and `:1745`, and is added to the I5 F-1 grep at `:1931`.
- **O-24.** U-069's expected drift is `worker/BackupTriggerWorker.kt` only (`:1744`), matching `git diff --stat 7c5e6073 HEAD -- app/src/main`.
- **Counts.** The brace lists hold 28 entries (STD), 40 (I0SET) and 9 (TOOLS), equal to the stated counts. The Writers list names `services` under EV-B.

**3. Breakage check.**
- Every `D` row reference resolves.
- The `services`, `seeds-diff` and CMP commands work in Git Bash.
- One new command does not (B-8).

### Blocker

**B-8: the section-versus-jar comparison always fails on Windows.**
- **Where:** 2.10, `plan.md:691` (ruling 48 evidence, contract-verification O-15):

  `r8_check.py section … $WORK/sec.txt; unzip -p <jar> <path> | tr -d '\r' > $WORK/jar.txt; git -c core.autocrlf=false diff --no-index --quiet -- $WORK/sec.txt $WORK/jar.txt` → `0` expected.
- **Why it fails:**
  - `r8_check.py` writes its outputs in Python text mode with no `newline=` argument. On Windows that writes CRLF, so `sec.txt` has CRLF line ends.
  - The jar side is stripped of CR, so it has LF.
  - `core.autocrlf=false` compares bytes, so the two files never compare equal.
- **What I ran:** U-068's normalised `I5-configuration.txt`, section `jar-rules:lib/META-INF/com.android.tools/r8/r8.pro`, against `META-INF/com.android.tools/r8/r8.pro` from the cached `dagger-2.59.2.jar`. That is the jar U-068 built with, read from the Gradle cache only.
  - `section-equals-jar-exit=1`, with identical text: `cat -A` shows `^M$` on every section line.
  - The fallback the plan gives (repeating on `grep -v '^[[:space:]]*$'` copies) removes blank lines only, so it fails the same way.
  - With CR stripped from the section side too, the comparison passes (`exit=0`).
- **Effect:** every section that ruling 48 should accept at I4, I5 or I6 (Dagger's `r8.pro`, a Kotlin stdlib section, an androidx.hilt section) would fail its proof and stop the story. It is a false stop, not a false pass. The planner's test covered only the `section` output, not this comparison.
- **Fix:** in `:691`, replace `$WORK/sec.txt` in the comparison with a CR-stripped copy:

  `…; tr -d '\r' < $WORK/sec.txt > $WORK/sec-lf.txt; unzip -p <jar> <path in jar> | tr -d '\r' > $WORK/jar.txt; git -c core.autocrlf=false diff --no-index --quiet -- $WORK/sec-lf.txt $WORK/jar.txt; …`

  Alternatively, open the output with `newline='\n'` in the `section` mode. Apply the same `tr -d '\r'` to both copies in the blank-line fallback.
- **The tool's other CRLF outputs are harmless.** `normalize`, `core` and `services` also write CRLF, but every comparison of them is tool-to-tool (both sides CRLF) or reads with universal newlines.

## Phase Completion Report (Amendment A1, superseded)
---
story_id: "U-071"
phase: "plan-gate/plan-review"
verdict: "FAIL"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-071/plan-review.md"
story_status: "in-progress"
current_build_phase: "planning"
errors: []
---

---

# Iteration 3 record (superseded by the Amendment A1 re-check above)

## Verdict: FAIL (iteration 3, superseded)

## Summary (iteration 3)

I reviewed iteration 3 of the plan: 2,566 lines, uncommitted in the working tree, SHA-256 prefix `f403d474b59dd48d`. The hash was the same at the start and the end of the review.

**Base.** HEAD is `e40a8f80`. U-069's code commit (`d7a69974`) has landed. Since PLAN_HEAD the build-path drift is exactly `2 2 app/build.gradle` at `@@ -579` and `@@ -586`, as the plan predicts. The only `app/src/main` drift is `worker/BackupTriggerWorker.kt`. Nothing under `app/build` was read.

**Result.**
- B-6 is resolved. The rows and the checker carry ruling 58 consistently.
- Ruling 48 is carried for Dagger's jar rule at I4, a Kotlin stdlib section at I5 and androidx.hilt sections at I6.
- The U-075 (BUG-029 fix) placement is handled by D2, D5, D6, D41 and I0 step 1.
- O-12, O-13, O-15, O-17 and O-18 are resolved.
- Every `D` and `R` cross-reference resolves: D1 to D101 and R1 to R22 are all defined.

**Open blocker:** one, new in the iteration-3 text, B-7. 2.11's "recorded" rule for repackaging at I3 asks for old-to-new pairs that no step keeps the data for.

## Iteration-2 findings, re-checked in the plan text

| Finding | Status | Line checked |
|---------|--------|--------------|
| B-6 ruling 58 | **Resolved** | D42 `plan.md:2151` (conditions (a) to (d), I3 outside the ruling); 2.9 `:561`; 2.10 R8-3 `:598-627` (including the `usage-core` exemption); SC-P6 `:2304` "Ruled"; R20 `:2329`; CMP `:1516`, `:1526-1527`. All agree with each other and with the ruling's final form |
| O-12 stale 2.5 row | **Resolved** | `:463` |
| O-13 D18 restore form | **Resolved** | `:2127`: "as D15 (`gradlew` with `core.autocrlf=false`)" |
| O-14 / ruling 48 | **Resolved** | R8-5 `:644-646`; D43 `:2152`; `:650-652`; condition `kept-names.txt vs <p>` `exit=0` |
| O-15 closure count | **Resolved** | `r8_check.py` closure now prints `NOT-IN-MAPPING`; CMP `:1517` compares `manifest-classes-in-mapping` with `<p>`; D42 stops on a lower count |
| O-16 seeds at I3 | **Resolved** | D42, 2.10 `:621-623`, R20 |
| O-17 no `LAST` | **Resolved** | 4.R `:1593-1594` |
| O-18 IC-5 foreground | **Resolved** | `:2379-2382`. Both the backup and the restore are started from `MainActivity`, which stays on screen; no setting that schedules a backup is toggled. IC-5 does not depend on a background start |

## Checks requested for iteration 3

**1. `seeds-diff` (ruling 58).** I extracted `r8_check.py` verbatim (`plan.md:1177-1345`, imports `fnmatch, os, re, sys` present) and ran `seeds-diff` in scratch on inputs I made:

| Case | Result |
|------|--------|
| `+ …service.BackupWorker_HiltModule: BackupWorker_HiltModule()` at I4, source present under the generated root | `MATCH *_HiltModule`, exit 0 |
| the same line at I5 | `NO MATCH`, exit 1 |
| `+ com.google.crypto.tink.proto.HmacKey: int version_` at I4 | `FORBIDDEN`, exit 1 |
| `+ …BackupWorker: BackupWorker(…,int,kotlin.jvm.internal.DefaultConstructorMarker)` at I5 | `FORBIDDEN`, exit 1 |
| identical inputs | `changed=0`, exit 0 |
| `run$default(` member at I5 | `MATCH \$default\(`, exit 0 |
| app-package `*_Factory` with no generated source at I4 | `NOT-GENERATED`, exit 1 |
| the Hilt line at I3 | `NO MATCH`, exit 1 |
| `androidx.work.impl.Foo_Factory` at I4 | `MATCH` on the name alone, which the ruling permits outside the app's package |

The tool, D42, 2.9, 2.10, SC-P6 and R20 agree with each other and with the ruling's final form. See O-21 for one case where the tool is stricter than the ruling.

**2. Ruling 48.** R8-5 and D43 accept a section that is new or changed and comes from the raised component's own jar, when the developer shows it inside that jar and the kept-name set is unchanged. This covers Dagger's `r8.pro` at I4, a Kotlin stdlib section at I5 and `hilt-work`/`hilt-common` at I6. See O-22 for one wording point.

**3. Section 2.11 and D101.**
- The facts match the supplement (`:180-227`):
  - Q-13 (9.1) repackaging into the unnamed package by default;
  - Q-14 (9.2) wildcard `-keepattributes` no longer keeps the `RuntimeInvisible…` attributes;
  - nothing else bears on this build.
- The plan's reading of U-068's files is correct:
  - `-keepattributes *Annotation*` is the only wildcard (`I5-configuration.txt:452`), and the AGP default names its attributes in full (`:108`);
  - the release APK has `META-INF/services/q4.b0` and `v4.t` (obfuscated) and `java.nio.charset.spi.CharsetProvider` (`I5-apk-entries-release.txt:61-63`).
- What each check will see at I3 is stated correctly. Identity lines, seeds, usage and the closure use original names and are unaffected by repackaging; the configuration sections are unaffected, because repackaging is a default, not a rule.
- The Q-14 line is sharp enough to apply. The Q-13 line is not (B-7).

**4. U-075 (BUG-029 fix), now in `sprint-024`.**
- **D2** (`:2111`) requires it to be `done`. Bug records do reach `status: done` (BUG-022).
- **I0 step 1** (`:1631-1656`) expects its commits through `$B29_ID`, records the `app/src/main` drift by story, and greps its status through `$B29_STORY`.
- **D5** (`:2114`) stops on unexplained `app/src/main` drift.
- **D6** (`:2115`) stops a moved anchor for an SA re-anchoring amendment and never adapts it.
- **D41** (`:2150`) stops at I0 if the manifest invariants have moved.
- U-075's own AC-8 rules out manifest and build changes (`U-075-…md:119`), and its new tests are not in the NEW3 classes. So nothing in this plan's lists changes. See O-23.

**5. Breakage check.**
- The new EV-B commands work in Git Bash: `unzip -p` with a quoted `classes*.dex`, `grep -a -o`, `dexdump -f` on a work-folder copy, and `unzip -p … | sha256sum` for the baseline profiles.
- No new evidence file is listed without a writer; the new lines go into the existing `I<k>-r8.txt`.
- Cross-references resolve.

## Findings (iteration 3)

### Blockers

**B-7: the Q-13 "old-to-new pairs" at I3 need data that no step keeps.**
- **Where:** 2.11 (`plan.md:683`, "Recorded" column): "each `META-INF/services/<name>` entry whose name changed from one obfuscated name to another (U-068's `q4.b0`, `v4.t`), listed old-to-new in pairs with Q-13". The "A stop" column: "a `META-INF/services` entry named after a non-obfuscated class changes". D44 and D101 (`:2153`, `:2210`) rest on that column.
- **What:** a pair can be matched only through the original interface name behind each obfuscated name. That name is in `<p>`'s `mapping.txt`, and no step keeps it:
  - EV-B records only `mapping-lines`, the identity lines and the header lines (`:1463-1483`);
  - G(3) runs `clean`, so I2's `mapping.txt` is gone at I3.
- **What happens:** the developer can neither pair `q4.b0` and `v4.t` with their new names, nor show mechanically that an old name was obfuscated, without judgment. That is wrong evidence, or a stop the plan did not intend.
- **Fix:** add one line to EV-B's `I<k>-r8.txt` block:

  `unzip -Z1 $RA | grep '^META-INF/services/' | while read -r e; do n=${e#META-INF/services/}; echo "service $n <- $(grep -F " -> $n:" $MAP/mapping.txt | grep -v '^ ' | cut -d' ' -f1)"; done`

  Then reword 2.11's Q-13 row:
  - **Recorded:** each `service` line whose original name (after `<-`) is equal to a line in `<p>`'s `I<p>-r8.txt` while the entry's name changed, listed as a pair by that original name; the number of `service` lines is equal.
  - **A stop:** a `service` line with an empty original name (a non-obfuscated entry) whose name changed, or an original name present at `<p>` and missing at I3.

### Observations (non-blocking)

**O-21 (medium): `seeds-diff` refuses a removed generated class.**
- **Where:** `r8_check.py seeds-diff` (`plan.md:1300-1312`).
- **What:** for an app-package class, the tool checks for the source only under the **current** generated roots. A `-` line for a generated class that Hilt 2.60.1 or androidx.hilt 1.4.0 no longer generates therefore prints `NOT-GENERATED` and stops. I confirmed this with an empty root: `NOT-GENERATED *_HiltModule - …`, exit 1. The ruling's "its source is shown to be under the generated-sources folder" can be met for such a class from `<p>`'s `I<p>-ksp-files.txt`.
- **Effect:** the tool is stricter than the ruling, in the safe direction. The orchestrator decides at the stop.
- **Fix, if wanted:** for `-` lines also accept `release/java/<path>/<Top>.java` listed in `$E/<p>-ksp-files.txt` (pass it as an extra argument).

**O-22 (low): the jar path does not literally equal the section key.**
- **Where:** `:650-652`: "the path in the jar equal to the section key's path".
- **What:** the `jar-rules:` keys carry the transform's `lib/` prefix (`jar-rules:lib/META-INF/com.android.tools/r8/r8.pro`), but inside the jar the entry is `META-INF/com.android.tools/r8/r8.pro`.
- **Fix:** "equal after dropping the leading `lib/`".

**O-23 (low): name U-075 in the planning state.**
- **Where:** the planning-state paragraph (`:38-42`) and I0 step 1 (`:1649-1650`) call it "the BUG-029 fix story". `$B29_ID` and `$B29_STORY` are taken from the sprint plan.
- **What:** the story now exists as U-075 at `sdlc/artifacts/build/sprints/sprint-024/U-075-automatic-backup-runs-when-the-app-is-off-screen.md` (sprint 024, wave 4, `e40a8f80`).
- **Fix:** write that id and path in the planning state, so that the developer does not have to resolve the placeholders.

**O-24 (info): I0's expected `app/src/main` drift for U-069.**
- **Where:** I0 step 1's expected list (`:1653`) names "U-069's `BackupTriggerWorker.kt` and its scheduler file".
- **What:** U-069's commit changed only `worker/BackupTriggerWorker.kt` (`git diff --stat 7c5e6073 HEAD -- app/src/main`).
- **Effect:** none. The developer records what is there, and nothing extra appears.

### Not reached (iteration 3)

- I did not read the release APK's dex for the worker-name counts. They are record-only, and `app/build` was not read.
- I did not run `closure` on a live mapping.

## Phase Completion Report (iteration 3, superseded)
---
story_id: "U-071"
phase: "plan-gate/plan-review"
verdict: "FAIL"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-071/plan-review.md"
story_status: "in-progress"
current_build_phase: "planning"
errors: []
---

---

# Iteration 2 record (superseded by iteration 3 above)

Iteration 2: verdict FAIL, 1 blocker (B-6), 9 observations. Timestamp 2026-11-21T15:59:30Z, base `0c99149e7e1e10027cdb2a5a2417e40f4fef83e0`.

## Verdict: FAIL (iteration 2, superseded)

## Summary (iteration 2)

I reviewed iteration 2 of the plan: 2,390 lines, uncommitted in the working tree, SHA-256 prefix `0668ef8bbc61640d`. The hash was the same at the start and the end of the review.

**Base.** HEAD is `0c99149e`. `git diff --quiet 9aa6b76c HEAD` gives 0 over the build files, the wrapper files, `.github` and `code-location.md`. So the iteration-1 simulation (39 edits applied in increment order, every count) still applies to the same blobs. The only section-3 text that changed is E14.1's new text (`plan.md:728`). It is still three comment lines, with no sweep or pre-release hit, so the I14 numstat `9 9`, the 34-line `//` check and the AC-22 (a) counts stand. The U-069 working-tree changes under `app/` were not touched.

**Result.**
- **Iteration-1 findings:** all five blockers and all eleven observations are resolved in the plan text itself. The lines I checked are in the table below.
- **New in iteration 2:**
  - I extracted `r8_check.py` verbatim (`plan.md:1082-1207`) and ran it on U-068's committed evidence. It reproduces the plan's L26 result: 28 sections, 28 keys, `ALL EQUAL`, and every `rules` check `OK`. It fails correctly when the Tink rule is removed.
  - The new CM step 4 listing behaves as stated. I tested it read-only on files in this checkout: it lists modified and untracked files and omits unchanged tracked ones.
  - The backup-descriptor commands work in Git Bash on the APKs now in `app/build/outputs`. `aapt2` prints LF, the paths resolve to `res/xml/backup_descriptor.xml` and `res/mt.xml`, and each gives the 4 lines L27 states.
  - I checked every name in the Writers list against the step that writes it, and every new step's inputs against the step that writes them.
- **Open blocker:** one, B-6. Ruling 58 contradicts row D42, so the plan stops at I4 to I6 where the ruling says accept and record.

## Iteration-1 findings, re-checked in the plan text

| Finding | Status | Line checked |
|---------|--------|--------------|
| B-1 `I1-gradle-version.txt` written by no step | **Resolved** | `plan.md:1600-1602`: "Sanitised (whole file) to `$E/I1-gradle-version.txt`" |
| B-2 `gradlew` stages nothing | **Resolved** | `:1594-1599`: `gradlew-unchanged-exit` expects `0`. `:1410-1416` CM steps 4 and 5: the expected set comes from `git status --porcelain --untracked-files=all`; I tested this read-only. `:1895`: I1 row. `:2049`: D99 |
| B-3 SC-P1 not carried | **Resolved** | D43 `:1993` carries ruling 48 and the carry-forward against I0. 2.9 `:515-517`, `:526`. 2.10 `:573-593`. CMP expected `:1375-1379`. 2.5 `:418` |
| B-4 `worker` 0.90 | **Resolved** | D60 `:2010` (breach goes to D38; a one-line drop is recorded). 2.6 `:435`. L17 `:139`. H-9 is gone. No "zero spare" text is left (grep) |
| B-5 supplement form | **Resolved** | 2.2 `:280-284` ("table value", "checksum", "stated fact"). 2.3 `:335-368`. D1 `:1951`. D13 `:1963`. I8 `:1739-1742` |
| O-1 resume compares HEAD | **Resolved** | 4.R `:1445-1456`: newest `U-071 S2-` commit = `LAST`, and no foreign commit on the story's paths |
| O-2 no work folder | **Resolved** | `:1438-1442`: `mkdir -p`; what is lost is stated; the two `$WORK` copies are recreated |
| O-3 plain `:app:dependencies` | **Resolved** in the steps (`:1271`, D97 `:2047`). See O-12: the 2.5 row was not updated |
| O-4 I7 step order | **Resolved** | `:1717-1724`: DEP(7) is step 5, A21 is step 6 and reads "step 5's test classpath" |
| O-5 later cases keyed on names | **Resolved** | I0 step 13 `:1560-1566` (classification by fixture and log, "never from its name alone"); I5 step 5 `:1684-1685`; D64 `:2014` |
| O-6 CRLF `gradlew` on restore | **Resolved** in D15, D17 and 4.R (`:1965`, `:1967`, `:1466-1468`). See O-13 for D18 |
| O-7 D7 baseline | **Resolved** | I0 step 6 `:1536-1539` (`$E/I0-d7.txt`, in I0SET `:1889`); I7 step 2 `:1709-1711` compares counts with I0 |
| O-8 SC-2 merged-manifest check | **Resolved** | `:1539-1540` |
| O-9 E14.1 KGP minimum | **Resolved** | `:728`: "AGP 9 built-in Kotlin needs KGP >= 2.2.10 (…agp-9-0-0-release-notes)" |
| O-10 checksum host | **Resolved** | `:1571-1577` |
| O-11 Robolectric content providers | **Resolved** | D37 `:1987`; 2.8 `:503-504` |

## Findings (iteration 2)

### Blockers

**B-6: ruling 58 (SC-P6) is contradicted by D42.**
- **Where the plan contradicts it:**
  - D42 (`plan.md:1992`) ends: "A `seeds-core` difference that consists only of members of regenerated Hilt or Kotlin code is still a stop: the orchestrator decides (R20)."
  - 2.9 (`:524`) makes R8-3 `=` at every increment.
  - 2.10 R8-3 (`:557-559`) calls it a "hard stop".
  - 9.2 SC-P6 (`:2137`) still says "Ruling asked".
- **What ruling 58 says:** such a difference is accepted and recorded when all of these hold:
  - every changed line names a class generated by the component raised in that increment: the Hilt/Dagger patterns at I4 and I6, and the Kotlin compiler-generated members at I5 only;
  - each line is listed with the pattern it matched;
  - R8-1, R8-2 and R8-4 hold;
  - no `com.google.crypto.tink.` line and no worker-constructor line changes.
- **What happens:** the rows stop the developer where the ruling says continue.
- **The plan's own proposal does not match the ruling either.** The SC-P6 text (`:2137`) allows the Hilt and Kotlin patterns together at I4 to I6. The ruling splits them by increment, and requires each changed line to be listed with its matched pattern.
- **Fix:**
  - Replace D42's last sentence with: "**Ruling 58 (SC-P6):** a `seeds-core.txt vs <p>` difference is accepted and recorded when every added or removed line names a class generated by this increment's raised component — at I4 and I6 the Hilt/Dagger patterns `Hilt_*`, `*_Factory`, `*_HiltModule`, `*_AssistedFactory*`, `*_MembersInjector`, `hilt_aggregated_deps.*`; at I5 only the Kotlin compiler-generated members `$default`, `access$…`, `Companion` — each line written into the log with the pattern it matched, R8-1 (four prefixes), R8-2 and R8-4 hold, and no line of the `com.google.crypto.tink.` prefix or of a `@HiltWorker` class's constructor changes. Any other `seeds-core` difference, or any at another increment, stops."
  - In 2.9 `:524`, write "= `<p>`, or accepted under ruling 58" in the I4, I5 and I6 cells.
  - In 2.10 `:559`, add "(except as D42 records under ruling 58)".
  - Mark 9.2 `:2137` "Ruled (ruling 58)", and reword H-2 (`:2079-2082`), R20 (`:2162`) and the Verdict (`:2377`).
  - The evidence goes into LOG, which every commit lists, so no commit list changes.

### Observations (non-blocking)

**O-12 (low): the 2.5 row on the dependency report is stale.**
- **Where:** 2.5 (`plan.md:426`): "One `:app:dependencies` report per DEP step … Not chosen: Two `--configuration` runs … Half the runs".
- **What:** this contradicts DEP (`:1271`) and the Iteration 2 table (`:79`).
- **Fix:** "Two `--configuration` reports per DEP step (U-060's form) | no run resolves configurations the writer pass never covers | one more short run per DEP | one plain `:app:dependencies` | it may fail verification on androidTest or lint classpaths (D97)".

**O-13 (low): D18 restores the wrapper without the LF form.**
- **Where:** D18 (`:1968`), "restore the wrapper files".
- **What:** it does not say "as D15". D16 and D17 do.
- **Fix:** "restore the wrapper files as D15 (`gradlew` with `core.autocrlf=false`)".

**O-14 (medium): R8-5's allowed sections do not match where Dagger's and Kotlin's rules sit, so I4 and I5 can stop where ruling SC-P1 would accept.**
- **Dagger at I4:** in U-068's `I5-configuration.txt:623-628`, `jar-rules:lib/META-INF/com.android.tools/r8/r8.pro` is Dagger's jar rule (`-identifiernamestring @dagger.internal.IdentifierNameString`). Dagger is the component raised at I4. R8-5 (`:579`) and D43 (`:1993`) allow only `lib:hilt-android/proguard.txt` at I4. The `jar-rules:` key drops the source jar's name (`:1108-1110`), so the developer must name the jar.
- **Kotlin at I5:** no `jar-rules:` section comes from `kotlin-stdlib` at the start. The 28 keys hold only coroutines, androidx-annotations, protobuf and Dagger. So at I5 the only possible case is an `ADDED` section, and D43 stops on any added section.
- **Fix:**
  - R8-5 and D43 at I4: add "`jar-rules:lib/META-INF/com.android.tools/r8/r8.pro`, shown by `unzip -l` of the resolved `dagger-2.60.1.jar`".
  - At I5: "a `jar-rules:` section CHANGED or ADDED, shown inside the resolved `kotlin-stdlib-2.4.21.jar`".

**O-15 (low): the closure check can pass without checking its count.**
- **Where:** `r8_check.py closure` (`:1181-1193`) and the EV-B expected result (`:1353`).
- **What:** the tool ignores a manifest class that is absent from `mapping.txt`, which is what R8 does with a class it removes. If nothing matches, it still exits 0. The expectation checks `not-identity=0` but not `manifest-classes-in-mapping`. A removed class in the contract prefixes is still caught by R8-3's `usage-core` rule (`:560-562`), so this is not a blocker.
- **Fix:** add to CMP "`manifest-classes-in-mapping` equal to `<p>`'s (27 at U-068)", and print the manifest names missing from the mapping.

**O-16 (low): R8-3 is a hard stop at I3, where AGP 9.5.2 brings a new R8.**
- **What:** a member-level `seeds.txt` difference caused by R8 itself stops at I3. R20 and ruling 58 cover only I4 to I6.
- **Fix:** none needed, because the stricter reading is safe. Name it in R20 and H-2, so that the orchestrator expects a possible decision at I3.

**O-17 (low): a resume after an I0-only session has no `LAST`.**
- **Where:** 4.R (`:1443`, `:1455`). `LAST` is "the last commit id the log names". After a session that ends at I0, which makes no commit, there is no `U-071 S2-` commit, and the first check differs. The session plan (`:2059`) ends session A after I2, so this happens only if a session stops early.
- **Fix:** "`LAST` is `START` when no `U-071 S2-` commit exists yet; then the first command prints nothing and that is expected".

**O-18 (low): IC-5 relies on the app staying on screen without saying so.**
- **Where:** IC-5 (`:2208-2220`).
- **What:** the backup and the restore are both started from `MainActivity` (steps 2 and 3), with the app on screen. So IC-5 does not depend on a background start, and BUG-029 does not affect it as written. But step 4 lets a setting be toggled.
- **Fix:** state it in steps 2 to 4: "the app stays in the foreground until the worker's result line (no Home, no app switch); `third_party_integration` stays off and no setting that schedules a backup is toggled, so no backup starts in the background (BUG-029)".

**O-19 (info): the ordering-constraint table is consistent.**
- I checked the 2.2 item 6 table (`:318-328`) against the design's S2 table (`:564-572`) and against rows D13, D26, D54, D59, D35 and F4. Each edge has the order the design gives and a detector. There is no change.

**O-20 (info): Q-13 to Q-17 are still absent.**
- They are not in the supplement yet, which the brief rules is not a blocker.
- D1 (`:1951`) and D44 (`:1994`) handle the gap: a difference at I3 that only those items could explain stops the run.

### New parts checked and sound (no finding)

- **4.L (long runs).** It runs in the foreground and, if the harness moves the run to the background, the developer waits for the notice and starts nothing else, with no polling. The result is read from the log's own `exit=` line. A cut-off run is D93: one re-run in a later session, a second cut-off stops. This matches how the harness behaved during this review.
- **D92 to D99.** Each row has a trigger that a step can produce and a decision that ends in record, stop or a named recovery. None asks for a forbidden action: D92 never kills a process, D97 never writes metadata, D98 stops for the SA.
- **CM steps 4 and 5 (D99).** I verified the semantics read-only, as stated above. `comm -23` over two `LC_ALL=C`-sorted lists gives the unchanged files, which are recorded. The staged list is compared only with the changed or untracked rest.
- **Writers (4.9, `:1911-1927`).** Every STD (27), VM (4), I0SET (39) and TOOLS (9) entry, and every per-increment name, has a writing step. New reads have earlier writers:
  - `I0-configuration-norm.txt` and `I0-d7.txt` are read by CMP and I7 and written by EV-B(0) and I0 step 6;
  - `I<k>-uptodate.txt` is written by UTD and listed at I2 and I5;
  - the later-case table is written at I0 step 13 and read at I5 step 5.

### Not reached (iteration 2)

- I did not run `r8_check.py closure` or `core` on live `mapping.txt`, `seeds.txt` or `usage.txt`. Those files belong to the U-069 developer's current build, and I limited myself to committed evidence plus the APK reads above.
- I did not re-run the 39-edit simulation. Its inputs are unchanged, and only E14.1's new text was re-checked.
- I did not check 2.1's new "D1a resolution" text in detail beyond its conclusion (9.5.2 stays the target; F1 9.5.1).

## Phase Completion Report (iteration 2, superseded)
---
story_id: "U-071"
phase: "plan-gate/plan-review"
verdict: "FAIL"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-071/plan-review.md"
story_status: "in-progress"
current_build_phase: "planning"
errors: []
---

---

# Iteration 1 record (superseded by iteration 2 above)

Iteration 1: verdict FAIL, 5 blockers, 11 observations. Timestamp 2026-11-21T14:32:47Z, base `9aa6b76c5752c4d9641392e3a91d08102c13f777`.

## Summary (iteration 1)

I reviewed iteration 1 of the plan (1,846 lines) against the story, design DES-MODERNIZATION-014 (S2 table, D1, D3, D5, D7, N-6, D19), U-067's mutation log, U-060's proof script, the research, and the orchestrator's supplement (committed during that review, `c9b3954d`).

**What I re-derived, all by script on `git show HEAD:` copies in scratch (U-069's two lines stood in for):**
- **Old texts:** all 39 edits applied in increment order, each old text occurring exactly once (`cache@v4` twice).
- **Counts:** every numstat and the six `ci.yml` hunks are right.
- **Versions:** all 19 equal the design's D1 table and the story's.
- **End state:** the sweep, AC-22 (a) `1/4/14/5`, AC-22 (b) and final checks (vii) to (ix) are as expected.
- **CI YAML:** the PyYAML parse equals I13 step 5.
- **Wrapper block:** `gradlew_block.py` passes a correct result and fails a one-byte change.
- **Mutations:** equal U-067's log.
- **`vm_proof.py`:** equals U-060's script.
- **`cov_floors.py`:** reads 18 rules, `worker` 0.90 on the stand-in.

## Blockers (iteration 1; all resolved in iteration 2)

- **B-1:** `I1-gradle-version.txt` was in the I1 list (`:1436`), but I1 step 7 (`:1157`) wrote only the raw log.
- **B-2:** the cached 9.5.1 and 9.9.1 `unixStartScript.txt` templates are byte-identical (SHA-256 prefix `81a2c1ec4cad61c1`). So `gradlew` would likely be unchanged and stage nothing, and CM step 5 would fail.
- **B-3:** ruling SC-P1 was not carried. D43 stopped on any `configuration.txt` difference, and the comparison against I0 re-stopped at every later increment.
- **B-4:** ruling 47 was not carried. D60 stopped below 0.95 while the gate passes at 0.90.
- **B-5:** the supplement's ruled form was not carried. 2.2, 2.3 and D1 demanded verbatim quotations.

## Observations (iteration 1; all resolved in iteration 2)

- **O-1:** 4.R compared HEAD instead of the newest story commit.
- **O-2:** no `mkdir` of the work folder in a new session.
- **O-3:** plain `:app:dependencies` had not been tried before.
- **O-4:** I7 steps 5 and 6 were swapped.
- **O-5:** later cases were keyed on name prefixes.
- **O-6:** `git restore` writes a CRLF `gradlew` (260 CRLF). Git for Windows' `sh` ignored CR in a test.
- **O-7:** the D7 scan had no I0 baseline.
- **O-8:** no command for the SC-2 merged-manifest check.
- **O-9:** E14.1 stated an AGP 9.5 KGP minimum without a source.
- **O-10:** the checksum host is `downloads.gradle.org`.
- **O-11:** Robolectric 4.18.1 installs content providers for lazily created applications.

## Phase Completion Report (iteration 1, superseded)
---
story_id: "U-071"
phase: "plan-gate/plan-review"
verdict: "FAIL"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-071/plan-review.md"
story_status: "in-progress"
current_build_phase: "planning"
errors: []
---
