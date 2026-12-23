---
artifact_type: plan-review
story_id: "U-072"
gate_id: "plan-gate/plan-review"
verdict: "PASS"   # re-check after Amendment A1; iteration 1 before it: FAIL
agent: "Solution Architect (plan-review gate)"
plan: "sdlc/artifacts/build/sprints/sprint-025/U-072/plan.md"
plan_iteration: 1
reviewed_at_head: "abddef52"
date: "2026-12-23"
amendment_rechecked: "A1"
blockers_open: 0
---

# Re-check after Amendment A1: PASS

Date 2026-12-23. Plan read at blob `43bee8a8…`. The report on iteration 1 stands unchanged below.

**No blocker is open.** B-1 to B-6 and O-1 are cured, each shown with my original reproduction. Both tools extract to the stated blobs. Seven observations; **A1-O1 matters most**: the diagnosis of a changed dex can call a real code change "only the file layout".

## The seven points

| Point | Result | What I ran |
|-------|--------|------------|
| **B-1** | cured | U-071's four edits on HEAD's file give `38384de4…`, E1 then `c017a4d9…`, numstat `1 1`. With a third commit, test comments in eight files and an added metadata entry, nothing in S3-I0 stops. The plan fixes no blob, count or list under `app/src/test`, and not the number of U-071's commits; 881 appears as orientation only |
| **B-2** | cured | both old lines occur once; end blob `92250f5c…`, `2 2`. The sentence says lint "passed when U-072 refreshed" the baseline, so it stays true when lint later turns red. Step 7 stops if no baselined finding names the newest release. Steps 7 and 9, "Must hold", section 18 and the commit list agree |
| **B-3** | cured | Robolectric's real download class with the copy's setting, offline stand-in, 429 for the large jar only: one host asked, the fetch fails, nothing is stored, `response code: 429` is in the trace |
| **B-4** | cured | `not-run refused` and `not-run timeout` write both files with the reason; `stage=ok listed=19`. Refused: `run` without a case list, an unknown reason, no argument |
| **B-5** | cured | the three entries I named are listed as `CHANGED` with old and new values and the source line |
| **B-6** | cured | a new file and a rewritten report under `app/build`, a changed release APK, a copy in `app/`, `sdlc/`, `app/build` or a new top folder: all found. No change: equal |
| **O-1** | cured | a document commit between S3-I0 and S3-I1: `bad=0 good=31`. An older id, extra text, a second id or no id: all stop |

**The rule for the `ExportedReceiver` entry.** It passes when four things hold: its file is the main manifest; its message is unchanged; the manifest line it names holds both `<receiver` and `android:name=".receiver.BackupBroadcastReceiver"`; and its quoted line, if it has one, names that receiver.
- **Stops:** another line, message, quoted receiver or file; a second entry; any `NewApi` or `ForegroundServiceType` entry.
- **Passes besides a move:** another column, no quoted text, or a quoted line with more text after the receiver's name. All are printed. The first two are harmless; the last cannot come from lint while the source line reads as it does.

**The cut of ruling 161.** Exactly one attribute changes; the account then passes; a second call finds nothing and exits 1. The folder form it expects (`transforms/<hash>/transformed/…`) is the one in the Gradle cache. "Lint's own comparison still matches" is decided by a command: S3-I2 step 6 must exit 0 with as many filtered findings as the file has entries. Otherwise D20 restores the file and stops.

## New tool modes

- **Levels: 610, 252 and 19 confirmed.** I derived them with a parser of my own (comments and strings removed, classes matched by braces, pins read per method) from the sources at HEAD and U-071's I14 case list. The 19 are three classes without Robolectric: 3, 8 and 8 cases. An unknown class and an empty list stop; missing cases are listed.
- **`code`: finds what it must in instructions.** With real dex files and `dexdump` from Build Tools 36.0.0 it names a changed number, floating-point number, switch case, access flag and caught exception. It misses three kinds: A1-O1.
- **`findings`:** one finding exchanged for another of the same id gives one `NEW` and one `GONE`.
- **`NewApi` control run: it does prove the search.** `NotificationChannel` is marked as added in level 26 in the platform's own data, and minSdk is 24. The run uses the same lint task, settings and search as the real one. The proof is the line `STOP NewApi U072Inject.java:3`. The run's `exit=1` proves nothing, because lint is red there anyway; the plan asks for the line.

## Steps, sessions, parity run, commits

- **S3-I3 steps 2 to 6** ran as written in my clone, with made-up reports: refused, timeout, good run. After a refusal the next `grun` is refused. Method pins now count as pinned.
- **Session boundaries.** Documents may have moved `HEAD`. `resume72` lists every foreign commit that touches a build path, the log or the evidence; everything else counts as a document. That is enough, because no other path enters the build.
- **Ruling 163: followed.** Both workflow commands run in the workflow's order, the first with `clean` in front, neither with `--continue`. Both are counted. The extra run with the flag is conditional, in D27, and also counted.
- **Counts.** 8 + 4 + 6 = 18 matches the steps; the conditional runs add up to 8. Lists: 70, 22, 19, 19. `good=31` and `good=14` reproduced.
- **Rollback.** Five commits, a later fix included, with documents in between: the reverts ran without conflict, the build paths equal `<start>`, the baseline has 26 entries again, and the document commits stayed.

## Observations

- **A1-O1: `code` reports no change for three real ones.** A changed value of a static constant, changed contents of an array, and a changed text that contains ` // ` all gave `code-exit=0`; for the static constant I also checked that the references are equal. Section 4.1 then names the outcome "neither (only the file layout)", which would be false.
  - *Why not a blocker:* D8 stops for every changed dex, whatever the outcome.
  - *Until it is fixed:* read "neither" as **"not explained"**, never as harmless.
  - *Fix:* compare the `value` lines of fields and the raw bytes of `array-data` and of the other data tables; cut only the last ` // `; and word the third outcome "no difference found by this tool".
- **A1-O2: `GO_AFTER=probe` is needed in every later call.** The marker of a refused probe is never removed, and shell state does not last. D31 says "before the first run". Say "in every call", or let the orchestrator's decision remove the marker.
- **A1-O3: no commit or push while a copy exists.** `HEAD` and the refs are in the fingerprint, as ruling 159 asks. A document commit during S3-I1 step 6 or during the probe therefore stops the story at D17 (reproduced). `HEAD` did move while I was checking. The orchestrator should hold commits and pushes during these two steps.
- **A1-O4: session B will end after S3-I2 in any case.** The receiver entry changes for certain, and a changed entry in a forbidden category ends the session. "B and C can be one session" no longer applies.
- **A1-O5: a missing file (404) has no reason of its own.** `probe_rec` knows `refused`, `timeout` and `level`. Add `missing`, or say which one to use.
- **A1-O6: no row names a `NewApi` control that finds nothing.** D6 covers only the javac call. D35 stops it, so nothing passes. Add it to D6.
- **A1-O7: leftovers.** Section 16 item 2 still says "if ruled". A1.5 and the closing verdict call the parity reading open; ruling 163 settled it.

## Not checked

- Everything that needs Gradle, R8 on the app, lint, Robolectric tests, a device or the network. So these are open: that Central serves the jar at the address, the real form of the version-control entry, and lint's own match of a cut entry. The plan names the step that first shows each.
- U-071's real fix commit, which does not exist yet. I used the text of its plan and added comment lines to eight test files myself.
- The planner's hand-over texts in A1.4 (the `informational` setting, the Linux `aapt2` route).

**Conduct.** All work in my own scratch clones. One of my scratch commands was refused by a safety check because it deleted files through a variable path; it did not run, and I did the test without that deletion. My only write in the checkout is this report.

---

# Plan Review: U-072, compileSdkVersion 35 to 37 (iteration 1)

## Verdict: FAIL

The design is sound. The central facts hold, the edits give the stated blobs, and most checks stop on the wrong inputs I built. Six points must be corrected before a developer runs the plan. Each is a small text or tool edit; none changes the design or the increments.

| Blocker | Kind | In one line |
|---------|------|-------------|
| B-1 | certain false stop | the "before" and "after" blobs of `app/build.gradle` are fixed, and U-071 still has a commit to make in that file |
| B-2 | known gap | the edit of `code-location.md:82` that ruling 159 orders is missing |
| B-3 | rule broken without a sign | if Maven Central refuses the probe's jar, Robolectric itself fetches it from a second host; the plan cannot see it |
| B-4 | false stop | "probe not run, the story goes on" cannot be committed |
| B-5 | passes falsely | the baseline account is silent about changed entries; three will change |
| B-6 | passes falsely | the checkout's fingerprint misses most of the build outputs and a copy left inside the repository |

## Blockers

### B-1: E1 stops on the right file (section 5, S3-I0 step 3, D1, D2)

The plan expects `app/build.gradle` at blob `5ec57e15…` and says only I14b is still to come. U-071 also has a comment-only commit in that file (ruling 158; its plan names it `U-071 S2-I14 fix: …`).

- **Reproduction.** In a clone I changed one coverage comment, as that commit will. The blob became `18fec91f…`. S3-I0 step 3 then fails on the "before" blob, and D2 stops the story before its first Gradle run. The "after" blob `dccaa0c1…` is wrong as well.
- **Same cause.** Step 3 expects "two U-071 commits (I14, I14b)". Its search `^U-071 S2-I14` will find three.
- **Not affected.** Line 21 does not shift; the comments are at 470 and below. No other line the plan cites in that file moves.
- **Fix.** For E1, drop the fixed blobs. Check instead: the working file's hash equals `HEAD:app/build.gradle`; `    compileSdkVersion 35` occurs exactly once; after the edit the numstat is `1 1` and `git diff -U0` shows exactly the two lines. Record both blobs. Expect three U-071 commits. The other five files can keep their blobs. Correct sections 1, 3.1 (F19), 5 and the header comment.

### B-2: the edit of `code-location.md:82` is missing (ruling 159, concern 4)

This is the gap the brief named. The line reads: `> Known baseline state (U-060): `:app:lintDebug` fails both before and after the JDK 25 upgrade.` S3-I2 makes it false.

- **What the edit must say.** One line, still inside the quote block, true at S3-I3: that `:app:lintDebug` passes since U-072 against the refreshed `app/lint-baseline.xml`, and that it can turn red without a change here when a newer Android Gradle Plugin is released, because one baselined finding names the newest version (ruling 159, concern 3). For example:
  `> Lint state (U-072): `:app:lintDebug` passes against `app/lint-baseline.xml`; a new Android Gradle Plugin release can turn it red again, because one baselined finding names the newest version.`
- **What changes with it.** The "after" blob and numstat (`2 2`) of E3b; S3-I3 steps 7 and 9 and its "Must hold"; the wording of AC-12's allowed lines in section 18; section 13, concern 4.

### B-3: a refusal by Maven Central is answered with another mirror, unseen (4.4, S3-I3 step 3, D22, D31)

Ruling 136 says a refusal ends the session: no second attempt, no other mirror. Robolectric 4.18.1 does the opposite by itself. With its default settings its resolver has two addresses, Maven Central and a Google-hosted mirror (`maven-central.storage-download.googleapis.com`), and goes to the second when the first fails.

- **Reproduction.** I ran the real `MavenArtifactFetcher` from the resolved jar, with the download method replaced by a stand-in (no network).
  - `repositoryUrls` returns both addresses for the default setting.
  - Central answers 429 for the large jar only, the case U-071 met: all four files are fetched from the mirror, the artifact lands in the local Maven folder, and the output contains "429" **zero** times.
  - Central answers 429 for all four files: the mirror is used as well. Guava logs the later failures, so a trace may exist, but only after the mirror was contacted.
- **Effect.** The probe test passes, `refusal-files=0`, `net=ok`. The developer goes on, and the log says nothing of a refusal or of the second host.
- **Also missing from the plan.** It does not name the host, and it speaks of one jar. The resolver requests four files (`.pom`, `.jar` and the `.sha512` of each).
- **Fix.** In the copy's `app/build.gradle`, before the first probe run, add to `unitTests`:
  `all { systemProperty 'robolectric.dependency.repo.url', 'https://repo.maven.apache.org/maven2'; systemProperty 'robolectric.logging.enabled', 'true' }`.
  I confirmed that this address gives a list of one. The default address, also with a trailing slash, gives two. The logging switch makes Robolectric print its transfers. State host, file count and size in 4.4. Add to step 3 the check that no test report names the mirror host.

### B-4: the pre-decided outcome "probe not run" stops at the commit (D22, D23, step 6, `files72 I3`)

The plan rightly lets the story finish without the probe. But `files72 I3` always lists `I3-probe.txt`, and `stage72` refuses an empty file.

- **Reproduction.** I put the outputs in the state a failed download leaves after step 3 (empty `p1.raw`, no `I3-probe.raw`) and ran step 6 and `stage72 I3`: `written 0 lines`, `missing or empty …/I3-probe.txt`, `stage=STOP files are missing`. D29 then sends the developer to look for a step that was never to run.
- **Fix.** Make the record unconditional. The first line of `I3-probe.txt` is `result=run`, or `result=not-run reason=<refused|timeout|level not 37> at <UTC time>`, followed by the output of step 3's `probe_ev`, which is only printed today. Say in D22 and D23 that step 6 is still run.

### B-5: changed baseline entries are not reported (6.2 `check72.py baseline`, S3-I2 step 4, AC-6 (b))

AC-6 (b) asks for an account "so that no change of baseline content is silent". The tool matches entries by id, file and message, and counts everything else as `kept`.

- **Reproduction.** In a passing input I changed the lines of two existing entries (`Range` 102 to 999, `ExportedReceiver` 167 to 1). Result: `kept 18 … baseline-exit=0`, no line about either.
- **It will happen.** I compared the 18 entries that stay with the sources at HEAD. Three no longer match: `RedundantLabel` (manifest line 99, now 86), `ExportedReceiver` (167, now 157) and `DataExtractionRules` (line 96, quoted text gone). The refresh rewrites them, and the evidence would say only "kept 18". One of them is the contract-bound receiver entry.
- **Fix.** For each kept pair whose line, column or quoted text differs, print `MOVED <id> <file>:<old> -> <new>` with both quoted lines if they differ, and add the number to the summary. This is not a stop. Step 4 puts the lines into the log. The tool's blob in 6.2 and self-test row 7 change with it.

### B-6: the fingerprint does not cover what AC-8 and ruling 159 ask for (6.2 `tstate`)

Ruling 159 (concern 5) accepts a fingerprint of HEAD, refs, index, files, ignored folders **and the build outputs**. AC-8 also wants proof that no path of the copy is left inside the repository. `tstate` hashes two output files and lists ignored folders by name only.

| Change made between two calls | `tstate` | With the fix |
|-------------------------------|----------|--------------|
| none | equal | equal |
| new file under `app/build` | **equal** | differs |
| a test report rewritten | **equal** | differs |
| `mapping.txt` changed; release APK changed | **equal** | not run |
| a folder with a copy inside the repository | **equal** | differs |
| new tag; staged file; edited `app/lint.xml`; debug APK touched | differs | not run |

- **Why it matters.** The likeliest slip is a probe run without `GDIR`, which writes test reports into the checkout. The proof would then still say "untouched".
- **Fix.** Add two lines to `tstate`:
  `find app/build k9mail-vendored/build metadata/build -type f -printf '%p %s %T@\n' 2>/dev/null | LC_ALL=C sort | sha256sum`, and
  `git status --porcelain --untracked-files=all -- . ':!sdlc'`.
  Leaving out `sdlc` avoids false stops from documents written meanwhile.

## Observations

- **O-1: false stop if HEAD moves between S3-I0 and S3-I1.** `cmp_b` allows only `AndroidManifest.xml` to differ. The release APK also holds `META-INF/version-control-info.textproto` with the commit id (U-071's `I12-apk-entries-release.txt:65`). One document commit by the orchestrator in between gives `STOP content changed` and D8 (reproduced). Allow that entry in `cmp_b`, as `cmp_a` does. I recommend fixing this with the blockers.
- **O-2: D31 says `grun` refuses after a refusal; after a refused probe it does not.** The refusal stands only in the test report. `net` says `ok` on Gradle's log, and the next `grun` started (reproduced). The row still tells the developer to stop, so this is not a blocker. Let `probe_ev` write a marker file that `grun` honours until `GO_AFTER`.
- **O-3: `probe_ev` marks only class-level pins.** `MainActivityRestoreTest` pins single methods, so its failure is listed as `default-level` (reproduced). D24 would not fire. Label a class with method pins `MIXED`.
- **O-4: later probe runs overwrite `I3-probe-cases.raw`.** After the run with the flag or the control run, the committed case list is no longer that of the plain SDK 37 run. Give each run its own file.
- **O-5: two ways past `grun`.** `-M sha256`, Gradle's short form of writer mode, and `--dependency-verification=off` both went through. No step uses them. Add both to the refused patterns.
- **O-6: `outside` never ends for a path that starts with `//`.** `dirname //` is `//`. The start check rejects `WORK=/`, so the plan's steps do not reach it. End the loop when `dirname` returns its input.
- **O-7: `javac-exit=1` at S3-I1 step 6 proves nothing by itself.** That run never compiles the release variant, so the tool returns 1 in any case. The evidence is the `RAN`, `[unchecked]` and `-Werror` lines; say so.
- **O-8: one more text goes stale.** `k9mail-vendored/build.gradle:20` says its level 35 "matches host project". AC-12 forbids the edit. Add it to the hand-overs in section 14.
- **O-9: bring the plan up to the rulings.** Section 13, D20 ("if ruled") and the closing verdict still wait for rulings that Record 52 has given.

## Facts re-established

| Fact | How | Result |
|------|-----|--------|
| F3 | AGP 9.5.2's `CompileSdkVersionImpl` run on 35, 36, 37 and 37.1 | 37 gives `android-37.0`; 37 with minor level 1 gives `android-37.1` |
| F5 | constant read from AGP's `BooleanOption` | the name is exactly `android.builder.sdkDownload` |
| F6 | an APK linked with the real `aapt2` at 35 and at 37 | exactly the four values differ |
| F8 | all class files of both platform jars searched | `forRemoval` occurs only in `java.lang.Deprecated` itself, at both levels |
| F9 | class lists compared; sources searched | the four `FingerprintManager` classes are gone; the app and the vendored module do not use them |
| F10 | AGP's own R8 on `androidx.core` 1.9.0 | see below |
| F14, D20 | lint's `LintBaseline` byte code read | lint knows `$GRADLE_USER_HOME` and tolerates one differing folder below the Gradle cache, so another machine's transform folder should still match |
| F15 | class `DefaultSdkProvider` read | SDK 37 is Android 17, build 16653203; the jar is not on this machine |

**On F10: is "the app does not use it" enough?** For R8, yes. Keeping an unrelated class of the library builds at 37 without an error. Keeping `FingerprintManagerCompat` fails with "Missing class". So R8 complains only when the class is reached. D8 on the whole library at 37 (minimum level 24) gives no message. That nothing in the app or another library reaches it rests on the source search and the planner's artifact search; D9 catches the rest.

**On 4.5, no writer pass.** I found no reason against the prediction. No Maven coordinate in AGP's classes is formed from the compile level; `aapt2`, lint and R8 follow AGP's version. The platform folder holds its own `api-versions.xml`. If it fails, D13 fires with the protocol and no forced refresh.

**Lint numbers.** Derived from the baseline at HEAD and `I12-lint-ids.txt`: 26 entries, 8 not found, 18 kept, 33 reported, so 51. An earlier regeneration in a scratch copy (U-068's log, I6) also gave 51.

## What I ran

All in my own scratch clone and work folder. "Stops" means exit 1 with a `STOP` line.

| Check | Right input | Wrong inputs |
|-------|-------------|--------------|
| Extraction (S3-I0 step 1) | both blobs as in 6.2 | not run |
| Edits of section 5 | each old text once; all five blobs and numstats as stated | old text doubled: another blob, so D2 |
| CI parse | 7 steps, new name, both packages; the package name matches the installed folder | not run |
| `manifest` | U-071's manifests raised by hand, and real `aapt2` output: exit 0 | changed `exported`, target 37, other permission, missing line, no change, three of four values, `371`, empty file: all stop |
| `crc`, `crcdiff` | only the manifest changed: exit 0 | one dex byte, missing entry, added `.so`, changed resources: all stop |
| `javac`, `kwarn` | same log: exit 0 | `UP-TO-DATE`, `FROM-CACHE`, no warnings (`BLIND`), new `[unchecked]`, `[removal]`: all stop. A new Kotlin warning is listed, exit 0, as AC-3 and ruling 141 allow |
| `three`, `baseline` | 26 to 51: exit 0 | `NewApi`, unreported entry, missing entry, receiver entry gone, machine path, duplicate: all stop. **Moved lines: silent (B-5)** |
| `eqf` | equal files, other date: 0 | same size with other bytes, CRLF, missing last newline, trailing blank, binary: 1. Empty or missing file: `missing`. The repaired comparison holds |
| `grun`, `net`, `again`, `keeplog` | normal run; repeat after a timeout | existing log, refresh, writer mode, after a 429, after renaming its log, wrong `GO_AFTER`: all refused. **Gaps: O-2, O-5** |
| `WORK` guard | outside folder | unset, relative, inside the repository: refused, nothing created |
| `ev_t`, `ev_b`, `cmp_t`, `cmp_b`, `invariants` | made-up outputs from U-071's evidence: `bad=0 good=29` | lost class, failed test, missing evidence file: `bad` above 0 |
| `mkcopy`, `rmcopy` | 513 of 513 files, no `.git`, no outputs, LF `gradlew` | existing copy, empty name, `a/b`, `..`, unset `WORK`, `WORK` inside the repository: refused; the copy stayed |
| `tstate` | equal | see B-6 |
| `lintcmp`, `wm_ev` | one `NEW`, one `COUNT`, as ruling 134 says | empty id file stops; log without Gradle's warnings: `BLIND` |
| `files72`, `stage72`, `resume72`, `rs`, `tools72` | 70, 21, 19 and 18 files; `staged=70`; `tools=ok` | address in a file, unclean index, missing file: stop |
| Check blocks of S3-I0 step 3, S3-I3 step 9, S3-I4 step 5 | outputs as the steps name; 35 `@Config` lines, all 24, 29, 35, `N` or `Q` | foreign commit on a build path is listed |

**Other points of the brief:**
- **Evidence and paths:** `aapt2` comes from the SDK folder in `local.properties`, Build Tools 36.0.0. No path of it reached the evidence.
- **The copy's isolation:** it has its own project cache; the Gradle user home is shared. `org.gradle.daemon=false` is set in the repository, so a finished run should not hold the copy's files.
- **Run counts:** 7 + 4 + 5 = 16 matches the steps. The conditions for the extra runs are exact.

## Criteria coverage

Every criterion is mapped to a step. Three are met more weakly than their text and ruling 159 allow: AC-6 (b) (B-5), AC-8 (B-3, B-4, B-6) and AC-7 (f) with AC-12 as ruling 159 extended them (B-2). For the others I found no weaker reading.

## Not checked

- Any Gradle command, real gate log, real lint report, R8 on the app, or Robolectric test. No device, no network.
- Whether the sources compile at 37, and which lint ids appear there. The plan says both are unknown.
- That Maven Central serves the jar under the address proposed in B-3, and what Gradle's test worker does with Guava's log lines.
- F2 against Google's package list; F4, F11 and F13; the eleven removed members of F9.
- `coverage` falls through a changed line counter, and a changed R8 mapping, as inputs of the comparison.

**Conduct.** One of my own tests, `rmcopy` with `WORK=/`, ran into the endless loop of O-6; I ended that one process of mine. The checkout's refs were unchanged at my last check. Story and review files of U-071 and U-072 and the sprint plan changed there while I worked, none by me. My only write in the checkout is this report.
