---
artifact_type: plan
story_id: "U-071"
gate_id: "planning"
checkpoint: "planning"
verdict: "PASS"
agent: "Solution Architect"
timestamp: "2026-11-21T16:01:49Z"   # iteration 3; Amendment A1 written 2026-11-21 (ruling 64)
iteration: 3
amendment: "A11"   # A11 (2026-12-23, after the reviews, before the fix commit; with correction 1); A10 (2026-12-23, before I14b); A1 (ruling 64), A2 (ruling 65), A3 (2026-12-22, after the pause), A4 to A8 (2026-12-22, during implementation), A9 (2026-12-23, before I14)
base_commit: "7c5e6073ebd4ddd2d9e737ded20e7c134b2fb97f"   # PLAN_HEAD of iteration 1 (U-068 S1-I6); iterations 2 and 3 re-read at 9aa6b76c and 0c99149e (build paths unchanged); the start commit is read at I0, after U-068, U-069, U-070, U-074 and the BUG-029 fix story are done
contracts_verified:
  - CNTR-MODERNIZATION-001
  - CNTR-MODERNIZATION-002
  - CNTR-MODERNIZATION-003
  - CNTR-MODERNIZATION-004
  - CNTR-MODERNIZATION-005
risks_identified: 28
---

# Implementation Plan: U-071 — Build Toolchain and Test Tooling to the Latest Stable Release, One Component per Verified Increment

Story: `sdlc/artifacts/build/sprints/sprint-025/U-071-build-toolchain-and-test-tooling-latest-stable.md` (story S2 of
DES-MODERNIZATION-014). Model for structure, tools and conventions: `sdlc/artifacts/build/sprints/sprint-024/U-068/plan.md`
(iteration 2) and its plan review; toolchain method and traps: `sdlc/artifacts/build/sprints/sprint-017/U-060/plan.md`
(Steps 5 to 8), its implementation log and `sprint-017/retro.md`; mutation protocol: `sdlc/artifacts/build/sprints/sprint-023/U-067/plan.md`
section I6 and `.../U-067/evidence/mutation-log.md`.

**Planning state.** Planned at HEAD `7c5e6073` (U-068 S1-I6) on `sdlc/modernization-plan`, with U-068's developer still
running (I7, documents only, is left). No Gradle was run, no build, test or device step was taken, nothing was fetched.
Every build file was read from the committed blob (`git show`), never from the working tree. Between `c8e98a7f` (U-068
S1-I4) and HEAD no build file changed: the blobs of `build.gradle`, `app/build.gradle`, the wrapper files, `gradlew`,
`gradlew.bat`, the daemon criteria, `ci.yml`, `verification-metadata.xml`, `gradle.properties`, `settings.gradle`,
`k9mail-vendored/build.gradle` and `code-location.md` are identical at both (L1). **What still lands before `<start>`:**
U-068 I7 (`CHANGES`, `DEVELOPMENT.md`, `code-location.md:28`, the bug-report template; no build file), U-069 (two lines of
`app/build.gradle`, Rule 15, `:579` and `:586`, plus its worker and test), U-070 and U-074 (service, preferences and mail
sources and tests; no build file). I0 re-reads this start state with decision rows (I0 step 1, rows D2 to D7).
The fixes of BUG-025, BUG-026 and BUG-027 (raised 2026-11-21) are placed after story U-072, so no scheduler code changes
before `<start>`; the I0 drift check would show such a change. **The BUG-029 fix story** (a backup started while the
app is off screen fails at `setForeground`, `BackupWorker.kt:123`, on Android 12 and later; `sdlc/artifacts/stories/BUG-029-background-backup-fails-at-foreground-start.md`)
runs after U-069 and U-070 and **before this story**: it will change `BackupWorker.kt` (where mutation anchor M-1
sits), probably `RestoreWorker.kt`, and adds tests. Its commits are part of `<start>`; its tests are inside `C0`; I0
records its commit ids, the `app/src/main` drift it brings, and re-checks every anchor by exact text (row D6).
**The fix story is U-075** (`sdlc/artifacts/build/sprints/sprint-024/U-075-automatic-backup-runs-when-the-app-is-off-screen.md`,
sprint 024 wave 4 after U-070, `e40a8f80`); by its text it changes `BackupWorker.kt` and `RestoreWorker.kt` and adds
`app/src/main/java/com/zegoggles/smssync/service/WorkerForeground.kt` (plan-review O-23).
**State at Amendment A1 (2026-11-21):** U-069 is done (implementation `d7a69974`, closed at `fd70325a`; 771 tests;
its two predicted `app/build.gradle` lines are the only build-file drift); U-075 is being planned; U-070 is being built.
**State at Amendment A3 (2026-12-22, HEAD `9e9c700e`; replaces the two states above where they differ):** U-070 is
committed (`20035bfb`, follow-up tests `9d33d826`; 827 tests); the maintenance commit `6739a619` added eight entries to
the verification file. The order is now: sprint 024 U-075 (code committed as `e38da720`, not yet closed), U-080 (two test files of U-070, no production
file); sprint 025 U-074, U-079 (one production file, `preferences/SmsBackupWindow.java`), then this story.

**The start commit is not fixed by this plan.** `<start>` is `HEAD` when I0 runs, after U-079 is done.
The start count `C0`, every coverage figure, the KSP list, the lint figures and the verification counts are measured
there; no step depends on a fixed count. For orientation only: the authoritative count is 756 at PLAN_HEAD and 827 at `9e9c700e`; about 881 is expected
at I0 (I0 step 1).

**Size.** Tracked files changed: `gradle/wrapper/gradle-wrapper.properties`, `gradle/wrapper/gradle-wrapper.jar`,
`gradlew`, `gradlew.bat`, `build.gradle`, `app/build.gradle`, `gradle/verification-metadata.xml`, `.github/workflows/ci.yml`,
`sdlc/artifacts/engagement/code-location.md`, plus this story's log and evidence. Production code: **none expected**
(four pre-specified `@param:` edits only if Risk 9 fires, row D58). Tests: **none added, none changed** (one throwaway
probe is copied in and deleted twice, never committed, 4.P). **63 Gradle runs planned** (I0 5, I1 5, I2 3, I3 4, I4 5,
I5 11, I6 4, I7 5, I8 to I11 3 each, I12 4, I13 2, I14 3), plus up to about 12 conditional ones (VMP at I1 under
row D25; the re-runs after a forced edit under D55, D56, D58 or the flags of D69; one retry each under D20 and D73). **14 local commits**, one per increment I1 to I14 (13 if the KSP reorder fires), plus fix commits only if a
later check fails because of an earlier, committed increment. Six developer sessions (section 7).

**Iteration 2 count:** **71 Gradle runs planned** (I0 6, I1 5, I2 4, I3 4, I4 6, I5 13, I6 5, I7 6, I8 to I11 3 each,
I12 4, I13 2, I14 4): the dependency report now runs once per configuration (two runs per DEP, plan-review O-3) and one
up-to-date run follows G(2) and G(5) (depth check). The figures 63 and "I0 5 … I14 3" above are iteration 1's.

## Iteration 2 (after the plan gates, 2026-11-21)

Iteration 1's gates: plan-review FAIL (B-1 to B-5, O-1 to O-11), contract-verification FAIL (B-1, B-2, O-1 to O-5),
expert-depth-check PASS with two recommendations (`plan-review.md`, `contract-verification.md`, `expert-depth-check.md`
in this workspace). Rulings since then: Record 19 (rulings 47 to 51: SC-P1 to SC-P5, the `worker` floor 0.90), the
supplement `sdlc/artifacts/build/research/2026-11-21-u071-quote-supplement.md` with its ruling on AC-3's form, Record 20
(the product owner's device decisions, ruling 57). Re-read in this session at HEAD `e130182e`: the build paths and
`app/src/main` are unchanged since PLAN_HEAD (`git diff --stat 7c5e6073 HEAD` empty), `code-location.md` differs only at
`@@ -28 +28 @@` (U-068 I7). Every change is made in place; the table says where. No finding is declined.

| Finding | Change, and where |
|---------|-------------------|
| plan-review B-1 (`I1-gradle-version.txt` written by no step) | I1 step 7 now sanitises it to `$E/I1-gradle-version.txt`. Every commit list re-checked against the steps that write it: 4.9 note "Writers" names, for each list entry, the step that writes it |
| plan-review B-2 (`gradlew` may stage nothing) | I1 step 6 records `gradlew-unchanged-exit` (expected `0`: the 9.5.1 and 9.9.1 Unix templates are byte-identical); I1 step 8 expects an empty `gradlew` numstat in that case; CM step 5 now builds the expected staged list from the listed files that are changed or untracked (`git status --porcelain --untracked-files=all`), records every listed file that is unchanged, and compares only the rest; 4.9's I1 row says "`gradlew` (staged only if changed)". The rule applies to every increment |
| plan-review B-3, contract-verification B-1 and B-2 (SC-P1 not carried; R8 comparison too narrow; headers make `configuration.txt` differ) | New R8 evidence R8-1 to R8-6 (tool `r8_check.py`, tested on U-068's files: header normalisation makes U-068 I0 and I5 equal section by section; the seven contract-bearing rules found; 27 manifest classes identity-mapped; 482 seeds and 1,775 usage entries in the contract prefixes): EV-B and CMP rewritten; new 2.10 "R8 checks and the allowed-section table"; D42 and D43 rewritten to ruling SC-P1 (Record 19 ruling 48) plus R8-4 and R8-5; 2.9 cells "= `<p>`, or accepted under SC-P1"; CMP's comparison against `<p>` decides, I0 is recorded; STD gains six files; 2.5, N7, 9.2, R2, H-2 and session B reworded |
| plan-review B-4 (ruling 47: `worker` 0.90) | L17, 2.6, D60, R3, H-7, Verdict: floor 0.90, U-069 expects 10 of 10 counted lines, `⌈0.90·10⌉ = 9`, one spare line (also one at 16 lines); D60 now routes a breach to D38 and records a one-line drop within the floor; H-9 deleted (settled by ruling 47) |
| plan-review B-5 (supplement form) | 2.2, 2.3, D1 and the compatibility record take the supplement's form: exact for table values and checksums, stated fact with address and fetch date for prose, each labelled so; nothing is called "verbatim" that is not; D1 stops only if an item is missing. Q-4 (no Android page names 9.5.2), Q-9 (Byte Buddy 1.17.5 notes carry Java 25; Mockito's are silent: D76 satisfied) and Q-12 (P1 now verified) recorded; the checksums carried into I1 and F2 |
| Coordinator: resolve AGP 9.5.2 against the Android pages under D1a | 2.1 new "D1a resolution of the two supplement facts": D1a rules 1, 4 and 5 quoted; 9.5.2 is the newest non-pre-release artifact on Google Maven and no rule excludes a release whose notes are not yet published, so **9.5.2 stays the target** and F1 stays 9.5.1 (the version the notes describe). D1a decides it; no question is open |
| Coordinator: Kotlin 2.4.21's documented maxima | 2.2: G2 carries Q-5's exact table cell `2.4.20–2.4.21 \| 7.6.3–9.7.0 \| 8.5.2–9.3.1` and the page's caution, as the known gap F2 exists for |
| Coordinator: the tool timeout | New 4.L "Long runs": start in the foreground; if the harness backgrounds the run, wait for its completion notice, start nothing else, never poll, read the result from the log's `exit=` line; a log without `exit=` is a cut-off run (row D93: stop, never repeated at once); 4.R: a cut-off writer pass or gate is re-run once in a new session after the checks, a second cut-off stops |
| plan-review O-1 (resume compares HEAD) | 4.R compares the newest `U-071 S2-` commit with the log and checks that no foreign commit touched the story's paths; other commits recorded |
| plan-review O-2 (no work folder in a new session) | 4.R starts with `mkdir -p`; what is lost is stated (raw logs only; `gradlew-start` and the block are recreated from `git show $START:gradlew`) |
| plan-review O-3 (plain `:app:dependencies`) | DEP runs two reports, `--configuration releaseRuntimeClasspath` and `--configuration debugUnitTestRuntimeClasspath`, as U-060 did; row D97 for a failing report |
| plan-review O-4 (I7 steps 5, 6 order) | Swapped: DEP(7) is step 5, A21 step 6 |
| plan-review O-5 (later cases keyed on names) | I0 step 13 classifies each later case of the NEW3 classes by the loop it drives (from U-070's and U-074's logs and the fixture it calls); I5 copies that table into `mutation-log.md` before M-1a; D64 applies to it |
| plan-review O-6 (`git restore` writes CRLF `gradlew`) | D15, D17, 4.R use `git -c core.autocrlf=false restore --source=HEAD --worktree -- gradlew` and a normal restore for `gradle/wrapper` and `gradlew.bat` |
| plan-review O-7 (D7 scan without baseline) | I0 step 6 runs the D7 scan on G(0)'s log and XML into `$E/I0-d7.txt` (I0SET) |
| plan-review O-8 (SC-2 merged-manifest check) | I0 step 6 adds `grep -c 'android:minSdkVersion="24"' $E/I0-merged-debug.xml` → `1` |
| plan-review O-9 (E14.1 KGP minimum) | E14.1's second and third lines reworded: AGP 9.5 needs Gradle 9.6.0 and JDK 17; "AGP 9 built-in Kotlin needs KGP >= 2.2.10" (still three comment lines: numstat and the `//` check unchanged); `oldtext_check.py` unchanged (old text) |
| plan-review O-10 (checksum host) | I1 step 2 cites the supplement's `downloads.gradle.org` URLs and the redirect note |
| plan-review O-11 (Robolectric content providers) | D37 names "content providers are now installed for lazily created applications" (Q-8) as a candidate cause for an application-context test change at I7 |
| contract-verification O-1 (packaged backup descriptor) | EV-B dumps `xml/backup_descriptor` from both APKs (path resolved with `aapt2 dump resources`; release path is shortened, e.g. `res/mt.xml`); CMP expects 2 `exclude`, `credentials.xml`, `pinned_certs.xml` per APK (derived on the current APKs); `aapt2` verified present under the SDK's `build-tools/36.0.0` |
| contract-verification O-2 (forced manifest or keep-rule edit) | New row D95: stop; the SA reads CNTR-005 `:158-165` and CNTR-004 `:266` and decides whether a change record and a contract version step are needed before any edit |
| contract-verification O-3 (frontmatter, sources) | `contracts_verified` now equals 9.1 (001, 003, 004, 005, 006); 9.1 names CR-014 Amendment 1 as the source of the Robolectric/provider statement |
| contract-verification O-4 (probe diff row) | New row D96: a changed `tls_provider`, provider list or default-enabled suite set with passing tests is classified in the log and reported in the session hand-off |
| contract-verification O-5 (stale contract citations) | Hand-over H-8 adds CNTR-003 `:260` and CNTR-005 `:65` for the next contract amendment; not edited |
| depth check, criterion 3 (four trade-offs) | 2.5 gains four rows: increments not one raise; versions inline, no catalog; what additions-only verification does and does not protect (signatures off, the two `<trust regex>` lines, same-host checksum files); caches off for comparison runs |
| depth check, caches | G, ENF, TR, L, DEP and the up-to-date run pass `--no-build-cache --no-configuration-cache`; WP stays the design's exact command, and I0 step 1 proves without printing a path that no project or user-wide `gradle.properties` turns either cache on (row D94 adds the flags to WP if one does) |
| depth check, criterion 8 (edge cases) | Kotlin daemon: the process checks match `gradle\|KotlinCompileDaemon` (Kotlin daemons recorded, not stopped), new row D92 for a failed delete (stop; never kill a process); incremental check after G(2) and G(5) (`I2-uptodate.txt`, `I5-uptodate.txt`; a re-run task is debt); AGP 9.1 to 9.5 behaviour changes: Q-13 to Q-17 asked of the orchestrator before I3, and 2.8 states which defaults the build sets explicitly; JaCoCo filters: risk R19 and the I12 reading in 2.9 and D40; the ordering-constraint table in 2.2; the timeout (4.L, D93) |
| Coordinator: Record 20 (devices) | 10.2 rewritten: IC-5 is the orchestrator's procedure on `Pixel_9_Pro` (launch, manual backup, manual restore with the role hand-over and back, settings restored) and, if created by then, launch only on the new API 24 device unless the owner has configured an account there; IC-6 stays "not reached" |
| Coordinator: U-069 Amendment A4 | L17 and the I0 drift check re-derived: U-069 still replaces `app/build.gradle:579` and `:586` in place (E-G1, E-G2; floor `0.90`, note "floor is the highest 0.05 step that leaves one spare line at this size"); no anchor of this plan sits on those lines; `ic1_…` still reads androidx.hilt's generated names (D66 unchanged) |
| Coordinator: BUG-025 to BUG-027 | Planning state: their fixes come after U-072; no scheduler code changes before `<start>`; the I0 drift check would show one |

## Iteration 3 (after the plan gates, 2026-11-21)

Iteration 2's gates: plan-review FAIL (one blocker, B-6; O-12 to O-20), contract-verification PASS (O-6 to O-12),
expert-depth-check PASS with two recommendations (should and could items). New binding inputs: ruling 58 (the
orchestrator's answer to SC-P6), ruling 48 restated for plan-review O-14, the supplement's items Q-13 to Q-17 (commit
`0c99149e`), and the BUG-029 fix story placed before this story. Re-read at HEAD `0c99149e`: build paths and
`app/src/main` unchanged since PLAN_HEAD (`git diff --stat 7c5e6073 HEAD` empty). A Gradle daemon of another agent was
live during this iteration, so no build output under `app/build` was read in iteration 3; the checker was re-tested on
committed evidence and on synthetic inputs in the session scratch folder only. Every change is made in place.

| Finding | Change, and where |
|---------|-------------------|
| plan-review B-6, contract-verification O-11, depth check (should): ruling 58 | D42's last sentence replaced by ruling 58's conditions (a) to (d); 2.9's R8-3 cells at I4, I5, I6 "= `<p>`, or accepted under ruling 58"; 2.10 R8-3 rewritten (hard stop except as ruling 58 accepts; the `usage-core` rule exempts lines accepted under ruling 58; "worker constructor line" defined, including the synthetic constructor with `DefaultConstructorMarker`); new `r8_check.py seeds-diff` mode run by CMP at every increment ≥ 1; SC-P6 marked ruled; R20, H-2 and the Verdict reworded. **Tests run (scratch only):** `normalize`/`compare`/`rules` on U-068's committed `I0-` and `I5-configuration.txt` (28 sections, `ALL EQUAL`, 10 `OK` lines, exit 0, as before); `seeds-diff` on synthetic variants of a 482-line `seeds-core` copy made earlier in this session: three Hilt lines at I4 → `MATCH Hilt_*`, `MATCH *_GeneratedInjector`, and `NOT-GENERATED *_HiltComponents*` for an app-package class without a generated source (exit 1); the same lines at I5 → 3 not accepted; at I5 a `$default(` member → `MATCH`, a Tink line and a worker synthetic constructor (`…DefaultConstructorMarker)`) → `FORBIDDEN` (exit 1); an equal pair → `changed=0`, exit 0 |
| plan-review O-16 (seeds at I3) | D42 and 2.10: a `seeds-core` difference at I3 is outside ruling 58: stop and report with the changed lines; the orchestrator decides; named in R20 and H-2 |
| Ruling 48 for plan-review O-14 | R8-5's table and D43: at I4 also `jar-rules:lib/META-INF/com.android.tools/r8/r8.pro` (Dagger's own jar rule; shown by `unzip -l` of the resolved `dagger-2.60.1.jar`), changed or added; at I5 a `jar-rules:` section changed **or added**, shown inside the resolved `kotlin-stdlib-2.4.21.jar`; at I6 `lib:hilt-work/proguard.txt` and any section shown inside an `androidx.hilt` 1.4.0 artifact |
| Coordinator: Q-13 to Q-17 supplied | 2.3 rows; new 2.11 "What AGP 9.1 to 9.5 change at I3, and what the checks will see": repackaging (Q-13) and the `-keepattributes` wildcard change (Q-14) each with the expected effect on every check and the developer's action; no `-dontrepackage` and no keep rule is added (none is shown to be needed); D44 cites 2.11 |
| Coordinator: BUG-029 fix story before this story | Planning state; D2 (the fix story `done`); I0 step 1's expected commits and its new `app/src/main` drift record (contract-verification O-12); I0 step 13's later-case classification includes its tests; D6 now says a moved anchor stops for an SA re-anchoring amendment; D41 note on a changed manifest |
| plan-review O-12 (stale 2.5 row) | Replaced by the two-report row |
| plan-review O-13 (D18 restore form) | D18 restores as D15 (`gradlew` with `core.autocrlf=false`) |
| plan-review O-15, contract-verification O-7 (closure count) | `closure` prints every manifest class missing from `mapping.txt` (`NOT-IN-MAPPING`); CMP compares `manifest-classes-in-mapping` with `<p>`'s (row D42) |
| plan-review O-17 (no `LAST` after an I0-only session) | 4.R: `LAST` is `START` when no `U-071 S2-` commit exists; the first command then prints nothing, as expected |
| plan-review O-18 (IC-5 in the foreground) | IC-5 steps 2 to 4: the app stays in the foreground until the worker's result line; `third_party_integration` stays off and no setting that schedules a backup is toggled (BUG-029) |
| contract-verification O-6 (worker map in the release dex) | EV-B records, per persisted worker name, the count of its dotted string in the release dex files, compared with `<p>` in CMP; **not verified** in planning (a Gradle run of another agent was live, so the release APK was not read): record-only, a difference is classified and reported, not a stop |
| contract-verification O-8 (backup-descriptor stop row) | New D100 |
| contract-verification O-9 (`contracts_verified`) | 001, 002, 003, 004, 005; 006 moved to "considered, no obligation" in 9.1 |
| contract-verification O-10 (cite by heading) | D95 and 9.1 cite "CNTR-004, Breaking change policy" and "CNTR-005, Validation Rules", lines as hints |
| depth check (should): `mapping.txt` header lines; no resource shrinker | EV-B records `# compiler`, `# compiler_version`, `# min_api` in `I<k>-r8.txt`; 2.9 row (`min_api: 24` everywhere; `compiler_version` changes at I3 only, recorded); 2.10 states that `app/build.gradle` has no `shrinkResources` (`git grep` at HEAD: none), so no resource-shrinker output exists |
| depth check (could) | Taken: `dexdump -f` header counts of the release `classes.dex` (`dexdump.exe` verified present under the SDK's `build-tools/36.0.0`) and the SHA-256 of `assets/dexopt/baseline.prof` and `.profm` (both present in U-068's release entry list), all record-only in `I<k>-r8.txt`; D75's detector named (VMP step 4's groups at I8 to I12, and I14's test-classpath report); 4.R finds a cut-off through the D93 entry in the implementation log. **Declined:** dropping ENF — design D5 step 6 binds "Enforced re-run without writer mode: `./gradlew :app:assembleDebug`, then the full gates" (DES-014 `:910`) as its own run; it is also the first run with verification enforced after the writer pass, so a missing entry fails a 2-minute run rather than a 10-minute gate |

## Amendment A1 to iteration 3 (ruling 64, 2026-11-21)

One targeted amendment after plan-review iteration 3 (B-7); contract-verification passed. No other part is rewritten.
Nothing under `app/build` or the working tree under `app/` was read (another build is live; U-070's developer has
uncommitted edits). **Tests run (scratch only):** `r8_check.py services` on two fake release APKs built with Python's
`zipfile` (I2 with `META-INF/services/q4.b0`, `v4.t` and a `CharsetProvider` entry; I3 with the same services renamed
`b0`, `t` and the implementation renamed `x2.a` → `c`) and their mappings: the `PAIR` lines in original names are equal
(`exit=0`), the `ENTRY` lines show the renames; a third APK whose implementation changed gives `exit=1`.
`seeds-diff`: the five iteration-3 cases unchanged (I4 Hilt lines `MATCH`/`NOT-GENERATED`, exit 1; the same at I5,
3 refused; the Tink line and the worker synthetic constructor `FORBIDDEN`, the `$default(` member `MATCH`; no generated
root `NOT-GENERATED`; equal inputs exit 0), plus `androidx.work.impl.WorkDatabase_Factory` at I4 → `NO MATCH` (exit 1),
`androidx.work.impl.Foo: … run$default(int)` at I5 → `NO MATCH` (exit 1), a removed `RestoreWorker_HiltModule` with no
generated root → `NOT-GENERATED`, and with `--prev-ksp` listing `release/java/…/RestoreWorker_HiltModule.java` →
`MATCH … (generated at the previous increment)`, exit 0. `section` writes the three-line Dagger `r8.pro` body from
U-068's normalised `I5-configuration.txt`. The embedded tool is byte-equal to the tested copy.

| Finding | Change, and where |
|---------|-------------------|
| plan-review B-7, contract-verification O-13 | New `r8_check.py services` mode; EV-B writes `$E/I<k>-services.txt` at every increment from that increment's own `mapping.txt` (`ENTRY <apk name> = <original>`; `PAIR <original interface> -> <implementations in original names>`); STD now 28 files, I0SET 40, Writers updated; CMP compares the `PAIR` lines with I0 and `<p>` (`services-pairs … exit=0` required at every increment, I3 included); 2.11's Q-13 row pairs by original name and names the stops; D101 |
| plan-review O-21 | Taken: `seeds-diff --prev-ksp=<p>'s ksp-files.txt` accepts a removed generated class whose source `<p>` had; a Hilt component-source class (not in that list) still stops, stated in D42 as accepted strictness |
| plan-review O-22 | Taken: "equal after dropping the leading `lib/`" (2.10) |
| plan-review O-23 | Taken: U-075 and its file named in the planning state and I0 step 1 (`B29_ID=U-075`, `B29_STORY=…`); `WorkerForeground.kt` named |
| contract-verification O-14 | Taken: the I5 F-1 grep is also run with `WorkerForeground.kt` (the story's own form is kept beside it); the I0 status line expects U-075 `done` and records the bug file's status |
| contract-verification O-15 | Taken: `r8_check.py section` plus `unzip -p` of the jar file, compared with `git diff --no-index --quiet` (2.10) |
| contract-verification O-16 | Taken: `seeds-diff` refuses lines under the four library prefixes at I4 to I6 and non-`smssync` lines at I5; re-tested (above) |
| plan-review O-24 (info) | Taken: I0's expected drift for U-069 is `worker/BackupTriggerWorker.kt` only |
| State changes | U-069 done (`d7a69974`, closed `fd70325a`, 771 tests; only the two predicted `app/build.gradle` lines); U-075 in sprint 024 wave 4, being planned; U-070 being built (planning state) |

## Amendment A2 to iteration 3 (ruling 65, 2026-11-21)

**B-8 fixed.** `r8_check.py section` now writes its output with `newline='\n'` (LF on every OS); the 2.10 command keeps
`tr -d '\r'` on the jar side, so both sides are LF. One form, one place: no other A1 command compares a Python-written
file with shell output byte for byte. Nothing else in the plan is changed. **Machine fact behind B-8, measured:** on
this machine Python writes CRLF both in text mode and to redirected standard output (`print('a') > f` gives
`a \r \n`), while the shell tools (`grep`, `sed`, `sort`, `unzip`, `git`) write LF; MSYS command substitution `$(…)`
drops CR. So a Python-written file compares equal only with another file written the same way, which is the
condition checked in table 2 below.

**Self-test 1: every command and tool mode A1 and A2 added or changed** (Git Bash on this machine; inputs: committed
evidence, the cached Dagger jar, synthetic files in the session scratch folder; no `app/build`, no working-tree file
under `app/`; the plan's commands run as written, with `$E`, `$WORK`, `$TL` pointing at scratch folders and `<p>`, `<k>`
replaced by increment numbers):

| # | Command or mode (as in the plan) | Input | Expected | Observed |
|---|-----------------------------------|-------|----------|----------|
| 1 | B-8 reproduction with the **A1** tool: `r8_check.py section $E/I5-configuration-norm.txt 'jar-rules:lib/META-INF/com.android.tools/r8/r8.pro' $WORK/sec.txt; unzip -p <jar> META-INF/com.android.tools/r8/r8.pro \| tr -d '\r' > $WORK/jar.txt; git -c core.autocrlf=false diff --no-index --quiet -- $WORK/sec.txt $WORK/jar.txt; echo "section-equals-jar-exit=$?"` | U-068's committed `I5-configuration.txt` (normalised by `r8_check.py normalize`); the cached `dagger-2.59.2.jar` | `exit=1` (the defect) | `section-equals-jar-exit=1` |
| 2 | The same command with the **A2** tool (the plan's command, unchanged) | the same | `exit=0`; 0 CR bytes in both files | `section-equals-jar-exit=0`; CR bytes `sec.txt` 0, `jar.txt` 0 |
| 3 | Negative: the same comparison against a jar copy with one word changed (`static` → `STATIC`) | the same, altered | `exit=1` | `exit=1` |
| 4 | Blank-line fallback of 2.10: jar copy with two trailing blank lines; raw comparison, then `grep -v '^[[:space:]]*$'` copies of both | the same | raw `1`, fallback `0` | raw `exit=1`, fallback `exit=0` |
| 5 | EV-B line `r8_check.py services <release apk> $MAP/mapping.txt $E/I<k>-services.txt`, then CMP's `for b in I0 <p> I<k>; do grep '^PAIR ' $E/$b-services.txt > $WORK/svc-$b.txt; done` and `git -c core.autocrlf=false diff --no-index --quiet -- $WORK/svc-$b.txt $WORK/svc-I<k>.txt; echo "services-pairs vs $b exit=$?"` (k = 3, p = 2) | synthetic APKs (`zipfile`): I0 = I2 with `META-INF/services/q4.b0`, `v4.t`, `java.nio.charset.spi.CharsetProvider`; I3 with the services renamed `b0`, `t` and one implementation `x2.a` → `c`; their mappings | `services=3`; both comparisons `exit=0`; `ENTRY` lines show the new APK names | `services=3 unmapped=2` each; `services-pairs vs I0 exit=0`, `vs I2 exit=0`; `ENTRY b0 = kotlinx.coroutines.CoroutineExceptionHandler`, `ENTRY t = …MainDispatcherFactory` |
| 6 | The same CMP lines with an APK whose implementation changed | synthetic `i3bad.apk` | both `exit=1` (a stop, D44/D101) | `services-pairs vs I0 exit=1`, `vs I2 exit=1` |
| 7 | CMP line `r8_check.py seeds-diff $E/<p>-seeds-core.txt $E/I<k>-seeds-core.txt I<k> --prev-ksp=$E/<p>-ksp-files.txt app/build/generated/ksp/release/java app/build/generated/hilt/component_sources/release; echo "seeds-diff-exit=$?"` (k = 4, run from a scratch folder holding fake generated roots at those relative paths) | `seeds-core` files written by `r8_check.py core` (CRLF, 482 and 484 entries) from synthetic seeds; `--prev-ksp` file written by `printf` (LF) | two `MATCH` lines (`Hilt_*`, `*_HiltComponents*`), `changed=2 not-accepted=0`, exit 0 | as expected; `seeds-diff-exit=0` |
| 8 | The same line at k = 6 for a removed `RestoreWorker_HiltModule`, its source only in the previous KSP list | the same, `I5-ksp-files.txt` listing `release/java/…/RestoreWorker_HiltModule.java` | `MATCH *_HiltModule (generated at the previous increment)`, exit 0 | as expected; `seeds-diff-exit=0` |
| 9 | The same line at I3 | the I4 inputs | every line refused, exit 1 | `changed=2 not-accepted=2`, exit 1 |
| 10 | `seeds-diff` refusals of contract-verification O-16 and the A1 cases (iteration-3 set) | synthetic lines | `androidx.work.impl.WorkDatabase_Factory` at I4 and `androidx.work.impl.Foo: … run$default(int)` at I5 → `NO MATCH`, exit 1; Tink line and worker synthetic constructor → `FORBIDDEN`; `$default(` in `smssync` at I5 → `MATCH` | as expected (run in A1 and repeated here on the same files) |
| 11 | I5 step 3, both F-1 greps (`(BackupWorker\|RestoreWorker)\.kt` and `(BackupWorker\|RestoreWorker\|WorkerForeground)\.kt` … `\| grep -c 'coroutineContext'`) | U-067's committed `I7-kotlinc.txt` (6 `w:` lines) | `0` and `0` | `0` and `0` |
| 12 | I0 step 1 U-075 lines (`git log … --grep="^$B29_ID"` with `B29_ID=U-075`; `grep -n '^status' "$B29_STORY" sdlc/artifacts/stories/BUG-029-*.md`) | HEAD (`fd70325a`), committed story files | the U-075 commits listed; both status lines printed (quoting of the path variable holds) | `d70afb52 U-075 written …` listed; `U-075-…md:3:status: in-progress`, `BUG-029-…md:3:status: ready` (at start U-075 must read `done`, D2) |
| 13 | CMP line `for b in <p> I<k>; do echo "$b $(grep -E '^manifest-classes-in-mapping=' $E/$b-r8.txt) $(grep -E '^# min_api:' $E/$b-r8.txt)"; done` | `I<k>-r8.txt` built as in EV-B (a `{ …; python … closure …; …; } >` group) | one clean line per increment | `I3 manifest-classes-in-mapping=24 not-identity=0 # min_api: 24` (and I4); 0 CR bytes in the output (command substitution drops them) |

**Self-test 2: every other place where a Python-written file is compared with, or hashed against, other output.**
"Same producer" means both sides come from the same tool on this machine, so both carry the same line endings.

| Place | The two sides | Both sides LF? | Same line endings? | Tested |
|-------|---------------|----------------|--------------------|--------|
| CMP loop, `seeds-core.txt`, `usage-core.txt` (`r8_check.py core`) | I<k> vs `<p>`/I0, both from `core` | no (CRLF both) | yes | yes: two runs equal (`exit=0`) |
| CMP loop, `jacoco-inventory.json` (U-068 `jacoco_inventory.py`), `jacoco-classes.txt` (`jacoco_class_lines.py` to stdout) | same producers | no (CRLF both) | yes | yes: two runs on a synthetic JaCoCo XML equal |
| CMP loop, `cases.txt` (`junit_cases.py` → `sanitize.py`) | same producers | yes (`sanitize.py` writes LF) | yes | yes: two runs on synthetic JUnit XML equal |
| CMP totals (`junit_totals.py` stdout → `sed`) | same producers | no (CRLF both) | yes | yes: `totals sed exit=0` |
| CMP, `configuration-norm.txt` via `r8_check.py compare` | Python reads both (universal newlines) | n/a (not a byte comparison) | n/a | yes: U-068 I0 vs I5 `ALL EQUAL` (iteration 2) and two runs equal |
| CMP, `services` PAIR lines (`grep` of Python-written files) | same producer | no (CRLF both; `grep` keeps CR) | yes | yes: #5, #6 above |
| CMP, `seeds-diff` reading `seeds-core` (CRLF) and `--prev-ksp` `ksp-files.txt` (LF, `find \| sed`) | Python reads both with `splitlines()`/`strip()` | n/a | n/a (CR removed on read) | yes: #7, #8 |
| CMP loop, `kept-names*.txt`, `apk-entries-*.txt`, `javap.txt`, `ksp-files.txt`, merged manifests, normalised packaged manifests | shell on both sides | yes | yes | not re-run (no Python involved) |
| I4/I5/I6 DEP comparison (`deps_resolved.py` coordinates, I<k> vs `<p>`/I0) | same producer | no (CRLF both) | yes | yes: two runs on U-060's report equal |
| I5 step 2, `w:` lines (`sanitize.py` output → `grep \| sed \| sort`) | same producers | yes | yes | yes (sanitize writes LF) |
| I12 inventory (`python -c` over two JSON files) and class names (`cut` of `jacoco-classes.txt`) | same producers | no (CRLF both) | yes | yes: `class-counts-equal True`, `class-names cut exit=0` |
| 2.10 section vs jar | Python `section` vs `unzip \| tr -d '\r'` | **yes (after A2)** | yes | yes: #1 to #4 |
| I0 step 2 block hash `sed -n 117,127p \| sha256sum` vs `45364f3d…` | shell vs a value derived by the same shell form | yes | yes | yes (iteration 1, L4) |
| I1 `gradlew_block.py` (bytes of `git show` output, the generated copy, the final file) | git and generator output, read as bytes | yes (all LF; the tool fails on a CR) | yes | yes (iteration 1, L11) |
| CM step 4, `comm` of `printf` list vs `git status --porcelain` | shell vs git | yes | yes | yes: on three real paths read-only (one unchanged tracked file listed by `comm`, one untracked and one modified file expected) |
| VMP and I14 proofs (`vm_proof.py` parses both XML files) | Python reads both | n/a | n/a | yes (iteration 1) |

No other place mixes a Python-written file with shell output in a byte comparison, so no further change is needed. One
carried note (record, not a change): evidence written in an earlier session is compared from the working tree, where
`git add` leaves its line endings as written; a fresh checkout of those files would turn them LF in the index and CRLF
in the working tree (`core.autocrlf=true`) and could make a same-producer comparison differ only by line endings. That
can only cause a false stop (ruling 65 item 3); the stop-and-amend route covers it.

## Amendment A3 (2026-12-22)

The work was paused from 2026-11-21 to 2026-12-22. This amendment changes only what the facts and rulings since then
need. The Iteration 2, Iteration 3, A1 and A2 sections above are history: where they name `unzip`, the forms below are in force.

| Fact or ruling | Change, and where |
|----------------|-------------------|
| Ruling 100: `unzip` and `zipinfo` are absent (Git update, not endpoint security) | Two new modes of `r8_check.py`, `zip-list` and `zip-read` (4.0), which write bytes, never text mode. Used in 2.10 (R8-5 table, jar proof, section comparison), EV-B (entry lists, counts, dex strings, `dexdump` input, baseline profiles) and I7 step 6. L13, L21, 2.8 and D52 corrected: this absence is not the D52 stop |
| Product owner's decision of 2026-11-21, confirmed by ruling 100 | `diff` and `cmp` are present again and still never called (L21, 11 item 4) |
| Commit `6739a619` (ruling 80): eight entries added to the verification file | Baseline 808 components, 1,468 artifacts, 3 `<trust`, 0 `<also-trust` (L8, I0 steps 1 and 5, D3, D5, D11). I0 expects exactly this one commit on the file since U-068's start (SC-P8) |
| Ruling 84: a complete writer pass uses a forced refresh | WP carries `--refresh-dependencies` (4.0). Run counts unchanged (71 and 76); WP estimate 13 to 18 min (4.L, 7). Cold-cache `.pom` and `.module` additions are recorded and flagged as metadata-only additions outside the increment (VMP step 4, D30). Network failure: D102 |
| Found while checking ruling 84 | The refresh fetches artifacts already on file again. If a repository served other bytes, Gradle's writer is documented to nest a second trusted value (`<also-trust>`) under the old one, which the U-060 proof script does not see (row 10 below). VMP step 3 and I14 step 4 now require `also-trust=0`; D103, R23 |
| The refresh and the "caches off" rule | No effect on it or on the R8 comparisons: the refresh concerns the dependency cache only, is on WP only, and every compared file comes from G(k), which runs `clean` after WP (2.5, D94) |
| Ruling 81: re-downloads | An accepted re-download is not a stop, a verification failure is (D104, 11 item 11). The cache was partly cleaned; what is left is listed in L12, and no step depends on it |
| Ruling 96: idle daemons | New shell function `gstate` (4.0) replaces the process listing in 4.L, 4.R, I0 step 1 and I1 step 1; only `build` or `busy` stops (D7, L23, 7, 11 items 1 and 2) |
| Rulings 92, 97 to 99: the stories before this one | Planning state, I0 step 1 (status lines, commit search, 12 expected production files, about 881 tests as an expectation only), I0 steps 4 and 13 (ten later cases, all U-074's), I5 step 3 (F-1 grep also covers U-074's two files), 4.M, 5, D2, D5, L16 |
| U-075's tests run at SDK 35 | I7 step 7: that Android image is fetched again under Robolectric 4.18.1's name if it differs |
| U-074's hand-over item 4 | 10.2 step 2: how a stopped run is read |
| Gate duration (U-070's slow test, U-080) | 4.L: no step depends on a duration; the rules for long runs stand |
| Record 26: no pull request yet; Android 17 device when needed | IC-6 "not reached (not run: the product owner decided not to open a pull request yet)" (10.3, I14 step 8, H-5, 14); the Android 17 device is not this story's |
| Ruling 104: patterns and sources | No change: 2.0 names them |
| Newer releases seen in the local cache | Targets unchanged (SC-P7, ruled); an unchecked follow-up (H-11) |
| **A3 correction, 2026-12-22:** plan-review B-9 (a failed read left an earlier proof's files to be compared) | 2.10: both jar commands and the blank-line fallback, now written out, remove their output files first. EV-B: one `rm -f` removes every file its tools write by path, and `dex-read-exit` is printed and must be `0`. EV-T: the same for its four tool-written files and the JaCoCo copy (older than A3, same defect class on a repeated run). I7 step 6: both files removed first, and `aar-manifest-exit=0` is required before "absent" is believed. Places table below |
| **A3 correction, 2026-12-22:** O-26 | `gstate` prints `jps-failed` and returns 1 when `jps` is missing or fails; that is D52 (4.0, D7) |
| **A3 correction, 2026-12-22:** O-27 | E7.2's new comment and N14 name SDK 24, 29 and 35. Still three lines, so I7's numstat `4 4` stands; no predicted blob or old text changes. AC-12 (a) names 24 and 29; the comment adds 35 |
| **A3 correction, 2026-12-22:** O-28 | D104: a mismatch at I1 is D33 (stop); D25 is only the missing entry |
| **A3 correction, 2026-12-22:** O-29 | SC-P7 and SC-P8 marked ruled; H-11 settled; Verdict |
| **A3 correction, 2026-12-22:** contract O-17, O-19, O-21; the tool's blob | Metadata-only additions are flagged (VMP step 4, D30); IC-6's words; D103 says the writer's behaviour is untested and what each check catches; the blob of `r8_check.py` is stated in 4.0 and checked in I0 step 2 (tool text unchanged by this correction) |

**B-9, place by place.** "Safe" means that a failed tool call cannot leave an older file to be read as its result.

| Place | Before | Now |
|-------|--------|-----|
| 2.10 path-in-jar proof (`jar-list.txt`) | stale file read | removed first; `grep` on a missing file gives 2 |
| 2.10 section comparison (`sec.txt`, `jar.raw`, `jar.txt`) | stale files read | removed first; `git diff --no-index` gives 1 |
| 2.10 blank-line fallback (`sec.nb`, `jar.nb`) | two empty copies of missing files would have compared equal | removed first and chained with `&&`; 2 |
| EV-B entry lists, `services`, `seeds-core`, `usage-core`, `configuration*`, the two copied manifests | file names carry `I<k>`, so stale only when the same increment's gate is repeated (D55, D56, D58, D69) | removed at the start of EV-B; CMP reports a missing file as a difference |
| EV-B `I<k>-all.dex`, `I<k>-classes.dex` | the same | removed at the start; `dex-read-exit` |
| EV-B `entry.bin` | **already safe**: hashed only after `zip-read … &&` succeeded | unchanged; an unreadable APK also prints `absent`, but then `dex-read-exit` is not `0` |
| I7 step 6 `aar-md.txt`, `aar-mf.xml` | stale manifest possible; an unreadable AAR looked like an absent metadata file | removed first; the manifest's exit code decides |
| EV-T `gates`, `warnings`, `cases`, `jacoco-inventory`, `jacoco.xml` | stale only when the same increment is repeated | removed at the start of EV-T |
| VMP step 3 and I14 step 4 (`vm-added`) | **already safe**: `proof-exit` is part of the pass condition | unchanged |
| Files written with `>` | **already safe**: the shell empties the file before the command runs | unchanged |

**Anchors.** `oldtext_check.py` (unchanged, 46 entries) was run on committed files and on the text the predecessor plans
predict. The U-075 text is the two blobs themselves; the U-074 and U-079 edits were extracted from their plans and
applied, and the results equal the blobs those plans state (`523c77a1…`, `1a6a6209…`, `a3b5a601…`, `5b2679bf…`).

| Start text | Result | M-1 `BackupWorker.kt` | M-2, M-3 `RestoreWorker.kt` |
|------------|--------|------|-----------|
| `9e9c700e` (after U-070) | `ALL OK` | `:339` | `:311`, `:399` |
| after U-075 (and U-080, which changes no file read here) | `ALL OK` | `:343` | `:311`, `:399` |
| after U-074 | `ALL OK` | `:344` | `:313`, `:402` |
| after U-079 | `ALL OK` | `:344` | `:313`, `:402` |

U-075's code was committed while this amendment was being written (`e38da720`): the check was repeated on that commit,
its two worker blobs are the ones used above, and the test count there is 845 = 827 + 18.

So the three mutation anchors, the four Risk 9 lines and every old text of section 3 match the expected number of times.
A mismatch at I0 is still D6: stop for a re-anchoring amendment.

**Self-test (ruling 73).** Git Bash on this machine, 2026-12-22; inputs are committed evidence, cached archives, the
orchestrator's debug APK in the session scratch folder and synthetic files. No Gradle, network, `app/build` or
working-tree file under `app/`. `<k>` was replaced by 3.

| # | Command (as in the plan) | Input | Expected | Observed |
|---|--------------------------|-------|----------|----------|
| 1 | 2.10 comparison: `section`, `zip-read`, `tr -d '\r'`, `git diff --no-index --quiet` | U-068's `I5-configuration.txt` (normalised); cached `dagger-2.59.2.jar` | `0`, no CR | `section-equals-jar-exit=0`; CR bytes 0 and 0 |
| 2 | The same with the A1 tool's `section` (the B-8 defect) | the same | `1` | `1` |
| 3 | The same, one word changed in the jar text | the same, altered | `1` | `1` |
| 4 | The same, jar entry with CRLF; then with trailing blank lines, raw and with the `grep -v` fallback | synthetic jar | `0`; `1`, `0` | `0`; `1`, `0` |
| 5 | 2.10 jar proof: `zip-list`, `grep -n -x -F` | cached `dagger-2.59.2.jar` and `dagger-2.60.1.jar`; a path in neither | `0`, `0`; `1` | `0`, `0` (`META-INF/com.android.tools/r8/r8.pro` in both); `1` |
| 6 | `zip-list` against the JDK's `jar tf`, sorted | debug APK, 600 entries | equal | `exit=0`, 600 lines, 0 CR |
| 7 | EV-B `I<k>-apk.txt` loop, then CMP's `grep -oE '(entries\|so\|dex)=[0-9]+' … \| paste` | two synthetic APKs at the build's relative paths | `5 0 2` and `7 1 2`; clean lines | as expected; 0 CR in the three files |
| 8 | EV-B dex-string and baseline-profile lines | synthetic release APK (name 3 times over two dex files; one profile present, one absent) | counts 3, 0, 0; the profile's true hash; `absent` | as expected |
| 9 | EV-B `zip-read … classes.dex`, `dexdump -f` | debug APK | bytes equal to the entry; four header lines | `bytes-equal True`; four lines |
| 10 | VMP step 3: `vm_proof.py` and the `also-trust` count | HEAD's file with a nested second value; with one added entry; with both | proof alone passes "both"; the count shows it | `proof-exit` 1, 0, 0; `also-trust` 1, 0, 1; `trust=3` each |
| 11 | I7 step 6: `zip-read` of `aar-metadata.properties` and `AndroidManifest.xml` | cached `monitor-1.8.0.aar` | absent, exit 1; `minSdkVersion="21"` | as expected |
| 12 | I0 step 1 verification lines; I0 step 5 counts | HEAD `9e9c700e` | one commit, `0`; `808`, `1468`, `3`, `0` | as expected |
| 13 | I0 step 1 status lines and commit search with U-075, U-080, U-074, U-079 | HEAD, committed and working-tree story files | four status lines; the stories' commits | four lines, all `in-progress` today (`done` required at I0); commits listed |
| 14 | `gstate` | this machine's process list; a simulated `jps` with six Gradle and Kotlin lines | idle, busy, unknown, build, build, recorded | real: one `gradle-daemon idle`; simulated: as expected |
| 15 | VMP step 4 listing `git diff -U0 … \| grep '^+.*<artifact '` | the change of `6739a619` | 8 lines | 8 |
| 16 | I5 step 3, wider F-1 grep | U-067's committed `I7-kotlinc.txt`; one synthetic warning line | `0`; `1` | `0`; `1` |
| 17 | `services` mode of the changed tool | A1's synthetic APKs | `PAIR` lines equal | `exit=0` |

Rows 18 to 25 belong to the A3 correction. A script took the commands out of this plan's text and ran them, so the text
itself was tested. "2.10 pair" is the path proof and the section comparison.

| # | Command (as in the plan) | Input | Expected | Observed |
|---|--------------------------|-------|----------|----------|
| 18 | 2.10 pair, in one sequence without cleaning up between | (a) cached `dagger-2.59.2.jar`; (b) a jar path that does not exist; (c) a jar without the entry; (d) the real jar again | `0`, `0`; non-zero; non-zero; `0`, `0` | (a) `0`, `0`; (b) `2`, `1`; (c) `1`, `1`; (d) `0`, `0` |
| 19 | 2.10 section comparison with a wrong section key, after a correct proof | real jar; missing jar | non-zero; non-zero | `1`; `1` |
| 20 | 2.10 blank-line fallback | both inputs missing; the real jar; a jar text with extra blank lines (raw comparison `1`) | non-zero; `0`; `0` | `2`; `0`; `0` |
| 21 | I7 step 6 | cached `monitor-1.8.0.aar`; a missing AAR after it; the real one again | metadata/manifest `1`/`0`; `1`/`1`, no file left; `1`/`0` | as expected; `minSdkVersion="21"` for the real one |
| 22 | EV-B `rm -f`, `I<k>-apk.txt` loop, dex and profile lines | the synthetic APKs; then the release APK moved away and the step repeated for the same increment | counts, `dex-read-exit=0`; then no counts, `dex-read-exit=1`, no release entry list | as expected (one entry list left, the debug one) |
| 23 | EV-T and EV-B `rm -f` lines | empty files with their names, and `I3-junit-totals.txt` | only `I3-junit-totals.txt` stays | as expected |
| 24 | `gstate` with the guard | `JDKBIN` pointing nowhere; a `jps` that exits 3 | `jps-failed`, return 1 | `jps-failed stop (row D52)` both times; return 1 |
| 25 | `gstate` with the guard, normal case | this machine; the simulated list of row 14 | as row 14 | one `gradle-daemon idle`; the six simulated states as in row 14 |

**Not run:** WP with the refresh (Gradle); that Gradle nests `<also-trust>` is from its documentation as I know it, not
tested. All cached archives these rows need survived the clean-up; the POMs of `mockito-core` 5.24.0 and `hilt-android`
2.60.1, read for L13 in November, did not and are not needed again.

**Python and shell bytes.** `zip-list` and `zip-read` write bytes; their files hold LF or the entry's own bytes. The
printed lines they add to `I<k>-r8.txt` are Python output (CRLF) in a file that is never compared as a whole. The
entry lists are compared only with entry lists of the same tool. No comparison gained a Python side with other line endings.

## Amendment A4 (2026-12-22, during implementation)

Session A finished I0 and stopped at I1 step 4 on row D18 (`implementation-log.md`, "S2-I1 … STOPPED"). Nothing is
committed and the wrapper files are HEAD's. This amendment changes only what the four points below need. Where the sections
above name another restore command or 71 and 76 runs, this one is in force.

| Finding | Change, and where |
|---------|-------------------|
| **1. The checksum check looked for an archive that is never there.** Read in the committed wrapper jar (9.5.1, SHA-256 `497c8c2a…`, `javap -c -p`): `WrapperExecutor` reads the property `distributionSha256Sum`; `Install.lambda$createDist$0` calls `forceFetch`, then `verifyDownloadChecksum` (offset 305), then `unzipLocal` (309), then writes `<archive>.ok` (844) and deletes the archive (848). `verifyDownloadChecksum` hashes the file with SHA-256, compares with `String.equals` (153) and otherwise deletes the file and throws "Verification of Gradle distribution failed!" (207). With no property it returns at once (1 to 4) | New tool `dist_proof.py` (4.0): it runs the same jar offline on a small local archive with a right, a wrong and no checksum, and ties the recorded download to the installed copy. I1 step 4 rewritten with what it proves and does not prove; D18 fires on its `FAIL` or `STOP` lines; a missing archive is normal |
| Alternatives weighed for point 1 | *(a) reading the wrapper's code* explains the order but shows no behaviour: used as the reason, not as the proof. *(b) a hash of what is on disk*: the unpacked folder has no published hash; `.ok` is an empty file that is also written without a checksum; `.lck` is only a lock: used for the time only. *(c) a negative run in a scratch user home*: **chosen**, because a `file:` address needs no network and no Gradle. *(d) downloading 9.9.2 again into a scratch home*: not chosen; it would fetch the archive a second time, and the first download is recorded and succeeded. It would close gap (ii) of step 4 and stays open to the orchestrator |
| **2. The only record of the download would be overwritten** | 4.R "Resuming session A": three files are renamed to `…-attempt1.txt` and checked by hash before any run (D105); steps 2 to 4 are repeated; the log gets a second heading; AC-6 (g) is shown by the attempt-1 file and `I1-dist-proof.txt`. 4.9: I1 list and Writers |
| **3. A restored file was listed as modified** | Cause, reproduced on a clone: a normal restore writes CRLF, git compares the file's size with the size in its index, and a difference counts as modified without looking at the content. `app/build.gradle` (2.4) and `ci.yml` (D82) had the same defect, and the verification file has it once a writer pass has left LF bytes. New function `rs` (4.0) for every restore from HEAD: 2.4, VMP step 1, 4.R, I2 step 3, D15 to D18, D28, D82, D102, D103; D106. Places table below |
| Why `git restore` and not `git checkout HEAD -- <path>` | Constraint 7 (section 11) names neither, but 4.M rules `git checkout` out for recoveries, and AC-17 (a) prescribes `git restore`. `--staged` stages nothing: `rs` refuses if the index holds a change to the file, and the index entry stays HEAD's |
| **4. The probe did not compile** | `Provider.getVersionStr()` is not in `platforms/android-35/android.jar` (class file taken out of the jar and listed with `javap`): the class has `getName()`, `double getVersion()`, `getInfo()`, `toString()`. The probe now prints `Provider.toString()`, "name version x" with the full version text (`getVersion()` is a double and would lose "1.2.3"). Its run at I0 is repeated at the resumption **before** the wrapper changes, on the unchanged start tree, so no argument about the Gradle version is needed (4.R, I0 step 10, D12) |
| What the comparison at I7 can say | I1 to I6 lie between the two probes. A difference is put down to Robolectric only if step 5's test classpath shows the provider's library (Conscrypt, BouncyCastle) changed at I7; otherwise it is recorded as "since the start" (I7 step 8, D96) |
| Baseline figures of I0 | They agree with the plan (881 tests, 0 failures, 2 skipped; 18 floors hold; lint exit 1 with 33 errors and U-068's rule ids; 808, 1,468, 3 and 0 in the verification file) except: `activity` covers 198 lines, a third value beside 189 and 199 (L14, 2.6: the band is 189 to 199, still noise); `usage-core` has 1,780 entries, not 1,775 (L26 was U-068's state); a G run took 166 s, not 9 to 11 min (section 7) |
| Commits by the orchestrator | 4.R: documents only, between sessions, never during one. `START` stays `2893e6a0…` |
| Sessions and runs | 80 Gradle runs in seven sessions (74 + 6); section 7 |

**Restores, place by place.**

| Place | Before | Now |
|-------|--------|-----|
| D15, D16, D17, D18, 4.R (wrapper files) | `gradle-wrapper.properties` came back CRLF and was listed; `gradlew`, the jar and `gradlew.bat` were right | `rs`; the first three are HEAD's bytes, `gradlew.bat` is CRLF as at the start |
| 2.4 (fallbacks), with `app/build.gradle` | the same defect | `rs`, HEAD's bytes |
| D82 (`ci.yml`) | the same defect | `rs`, HEAD's bytes (the start's working copy had mixed line ends) |
| VMP step 1, D28, D102, D103, I2 step 3 (`build.gradle`, verification file) | right at the start state; listed as modified after a pass that wrote LF | `rs`, CRLF form, index entry renewed |
| 4.M step 5 (`cp` from the pristine copy) and its recovery (`git cat-file --filters`) | **already exact**: both give the working copy's own bytes, porcelain empty (tested) | unchanged |
| Probe removal (4.P) | **not a restore**: an untracked file is deleted | unchanged |
| `git show … > $WORK/…` (`gradlew-start`, the block, the old verification file, the start jar) | **already exact**: HEAD's bytes, used in the work folder only, never copied back | unchanged |

**Self-test (ruling 73).** Git Bash on this machine; scripts run in a scratch folder behind a guard that stops inside a
repository. No Gradle, network, `app/build`; the Gradle user home was read only.

| # | Command | Input | Expected | Observed |
|---|---------|-------|----------|----------|
| 1 | I1 step 4, as in this text | the committed 9.5.1 jar, HEAD's properties file with the 9.9.2 lines, session A's log, the installed 9.9.2 | `ALL OK`, 0 | eight `OK`, `ALL OK`, `proof-exit=0`; marker 01:45:55Z |
| 2 | the same tool, wrong inputs | (a) another checksum pinned; (b) none pinned; (c) a log without the download line; (d) an empty distribution folder; (e) other run times | `FAIL`, 1 each | one matching `FAIL` each, `proof-exit=1` |
| 3 | the same tool, a jar made to ignore the property | altered copy of the jar | `FAIL` | two `FAIL`: not the expected jar; wrong sum accepted and unpacked |
| 4 | the same tool, work folder inside a repository | a scratch clone | `STOP` | `STOP`, exit 1 |
| 5 | the user home | listing of the 9.9.2 folder before and after rows 1 to 4 | equal | equal |
| 6 | old restore forms | scratch clone in this checkout's line-end state, all eight files altered | the defect | properties file, `app/build.gradle` and `ci.yml` CRLF and ` M`; the other five clean |
| 7 | `rs` | the same eight files | `rs-ok 8`; hashes HEAD's; porcelain empty | as expected; five files byte-equal to HEAD, three CRLF; mode 100755 kept; index clean |
| 8 | VMP step 1, old and new | verification file committed with LF, then altered | old ` M`, new clean | old: ` M` with `vm-pristine-exit=0`; new: `rs-ok 1`, empty |
| 9 | `rs`, refusals | an unknown file; a file with staged changes | non-zero | 1 and 1 (`rs-refused`) |
| 10 | 4.M restores | `BackupWorker.kt` altered in the clone | HEAD's hash, porcelain empty | both ways as expected |
| 11 | 4.R step 2 | copies of session A's three files; the same after a new file was written; files overwritten before | 0; 0; non-zero | `attempt1-kept-exit` 0; 0; 1 |
| 12 | provider methods | `Provider.class` from the android-35 jar | no `getVersionStr` | absent. (`javap` with only a boot class path shows the JDK's own class, which has it) |
| 13 | probe, old and new text | `javac` against the android-35 jar with JUnit and Robolectric 4.15.1 | old: the log's two errors; new: compiles | lines 32 and 37 `cannot find symbol … getVersionStr()`; new: one class, no error |

**Not run:** the probe under Robolectric (needs Gradle); D12 covers a failure.

## Amendment A5 (2026-12-22, during implementation)

Session B raised AGP to 9.5.2. The writer pass, its proof and G(3) passed; the comparison CMP(3) stopped on D41, D42, D43
and D44. I1 and I2 are committed (`133f4eea`, `7e4c3e8c`); I3 is in the working tree, uncommitted. Read for this
amendment: the log, the `I2-` and `I3-` evidence, and, read only, files session B kept in its work folder (I2's and I3's
release dex, I2's R8 output folder, both JaCoCo reports).

| Finding | Analysis | Change and where |
|---------|----------|------------------|
| **D42: nine new `seeds-core` lines** | **Newly listed, not newly kept.** The log says I2's dex was gone; the work folder still has it, with I2's `mapping.txt`. The kept I2 output gives back the committed `I2-seeds-core`, `I2-usage-core` and `I2-kept-names-all` byte for byte. All nine methods are in **both** release dex files with the same short names (`doWork` `u` and `t`; the seven getters `B` to `H`), the same flags (`0x401`, public abstract) and no code. **No keep rule names any of them**, before or after: their classes are kept by `-keep public class * extends androidx.work.ListenableWorker` (`Worker`, `CoroutineWorker`; its member part names constructors only) and `-keep class * extends androidx.room.RoomDatabase` (`WorkDatabase`). These rules are word for word those of I2 (all 28 sections equal). So the list changed with R8 (9.0.32 to 9.5.29), not with the rules or the app. **Not established:** why R8 9.5 lists them. The other nine new lines of the full list are outside the contract prefixes and were not examined | D42: an I3 condition, (a) to (d), **adopted by ruling 130 (decision appendix, Record 37)**; tool mode `seeds-listed`; I3 step 1a; D107; 2.9 |
| **D41: merged manifests** | Line endings only: 382 and 381 CR bytes at I2, none at I3; the text is equal | `same-text` reads CRLF as LF in memory and decides; the byte result stays in the record; no evidence file is rewritten (CMP, D41, 2.9) |
| **D43: R8 configuration** | A new header form, and one blank line at the end of four sections. No rule was added, removed or changed. The rule sections' order also changed, which the comparison never looked at | `normalize` reads both header forms; `compare` prints `TRAILING-BLANKS` (2.10, R8-6). The I3 files read `ALL EQUAL`, so ruling SC-P1 is not needed at I3 |
| **D44 and D39: coverage rose by two lines** | `compat/MmsReceiver.java:7` and `receiver/PackageReplacedReceiver.java:15`, both class-declaration lines (the implicit constructor). No other line of 5,615 changed state, and every total is equal. U-060 recorded the same two lines being **lost** when AGP 9.0 gave Robolectric a unit-test manifest without the app's components (its log, "Exactly three lines flipped"; the third, `BackupBroadcastReceiver`, has had its own test since U-068). At I3 there is a new task `mergeDebugUnitTestManifest` (`I3-gates.txt`, not in `I2-gates.txt`), and the log read the app's six receivers in this build's unit-test manifest. **Established:** the lines, the new task, the U-060 record. **Inferred:** that Robolectric creates the receivers from the manifest again; I2's own unit-test manifest is gone | D39: a rise with equal totals is recorded, a fall or a changed total stops, **adopted by ruling 131 (Record 37) with the correction below**; tool mode `cov-diff`; D44 no longer judges coverage; I3 step 1a records the six receivers |
| Could the rise hide a change in the tests? | The receivers now exist in Robolectric's application, so a broadcast sent in a test could reach them. Coverage would show it only for lines not run before; it cannot show a second run of a covered line. But neither the app nor its tests send a broadcast (`git grep`, exit 1), the case list and all results are equal, and no line inside a receiver method became covered. What libraries send was not searched. The new state is closer to a phone, and it is the state U-060 found before AGP 9 | R24; I3 step 1a's `sends-exit=1`; D37 for later increments |
| Resumption | The tree is what WP(3) and G(3) ran on, so they are not repeated | 4.R "Resuming session B": nine checks, the planned exception, the tool's replacement; D108 |
| Lint at I3 | No gap: L(3) is still to run, and I3 step 3 compares the rule ids with I0's | none |
| Commit trailer (ruling 128) | CM step 6 stands: each session uses the trailer its own environment prescribes; the two commits of session A stay | CM step 6 |
| Counts | 74 runs in the increments, seven resumptions: 81 runs, eight sessions (`B2` is new) | section 7 |
| **A5 correction, 2026-12-22:** plan-review B-10 | `cov-diff` measured the 10 lines of noise on the package's sum, so a class of `activity` could lose everything if another gained | It adds up the falls only: together at most 10 lines, whatever is gained elsewhere. This is stricter than a limit per class, which would still let several classes fall by 10 each behind one rise (row 18) (4.0, D39) |
| **A5 correction, 2026-12-22:** O-34 | Lines exchanged inside one class were printed and not judged | A covered line that turns uncovered (`LINE-LOST`) or is no longer counted (`LINE-GONE`) fails; the two reports are now required (CMP, D39, D109). Not too strict for a toolchain change, with one exception: a line the compiler no longer emits code for is accepted where 2.9 already allows a changed total, I5 above all (D39) |
| **A5 correction, 2026-12-22:** O-35 | `normalize` dropped text outside a section without a word | It prints `OUTSIDE …`, exits 1 and writes nothing; the real I0, I2 and I3 files have no such text (2.10, D43) |
| **A5 correction, 2026-12-22:** O-36, O-37, O-38 | Hashes after a repeated gate run; committed evidence not checked; "proposed" wording | I3 step 1a; a ninth state check, `committed-evidence` (4.R, D108); rulings 130 and 131 named as made (2.9, D39, D42, Verdict) |
| **A5 correction, 2026-12-22:** the tool's blob | `r8_check.py` is now `e51fd0a265e60b93a008665d045081c5573361cd`; the other nine keep theirs | 4.0 (table and list), I0 step 2, 4.R step 3; I3's commit list names the same file and still has 41 files |

**R8 configuration, I2 against I3, per section** (real files, the new tool): 24 `EQUAL`: `aapt:aapt_rules.txt`,
`agp-default:proguard-android-optimize.txt`, `app:proguard-rules.pro`, `generated:proguard.txt`, the five `jar-rules:` sections
(both `coroutines.pro`, `r8.pro`, `androidx-annotations.pro`, `protobuf.pro`), `unknown`, and `lib:` coordinatorlayout, core,
fragment, lifecycle-viewmodel-savedstate, lifecycle-viewmodel, preference, recyclerview, room-runtime, savedstate,
security-crypto, startup-runtime, vectordrawable-animated, versionedparcelable, work-runtime. 4 `TRAILING-BLANKS` 0 to 1:
`lib:` appcompat, hilt-android, hilt-work, lifecycle-runtime. `ALL EQUAL`, also against I0; the ten `rules` lines `OK`.
Rule lines that differ: none, so not even the one section allowed at I3 (`agp-default`) changed.

**Other files AGP writes.** Only the merged manifests were compared as raw bytes.

| File | How it reaches a comparison | Line endings matter? |
|------|-----------------------------|----------------------|
| `configuration.txt` | `sanitize.py` (writes LF), then `normalize` | no |
| `mapping.txt` | `grep -o` of the names; `closure`, `services`, `seeds-listed` strip CR | no; its three header lines are only recorded |
| `seeds.txt`, `usage.txt` | `core` strips CR | no |
| lint report, JaCoCo and JUnit XML | parsed as XML | no |
| packaged manifests, backup descriptor | text printed by the SDK's `aapt2` 36.0.0, which AGP does not change | no |
| KSP file list, entry lists | names only | no |

**Self-test (ruling 73).** Git Bash; scripts in a scratch folder behind the directory guard. "Real" is the evidence in the
repository and the files kept in session B's work folder.

| # | Command | Input | Expected | Observed |
|---|---------|-------|----------|----------|
| 1 | `normalize`, old header form | real I2 | the committed file | byte-equal |
| 2 | `normalize`, `compare` | real I2, I3 (and I0, I3) | no rule differs | 28 keys; 24 `EQUAL`, 4 `TRAILING-BLANKS`, `ALL EQUAL`, exit 0; the same against I0 |
| 3 | `compare`, one rule line added in the allowed section | altered I3 | `CHANGED`, only `agp-default` | `CHANGED +1 -0`, exit 1; D43 then judges the section |
| 4 | the same, a rule reworded in `lib:work-runtime` | altered I3 | `CHANGED` there | `CHANGED +1 -1` |
| 5 | the same, a section removed; a blank line inside a section | altered I3 | `REMOVED`; `CHANGED` | `REMOVED lib:room-runtime…`; `CHANGED +0 -0` |
| 6 | the same, both header forms in one file | I3 with one section in I2's form | `ALL EQUAL` | `ALL EQUAL` |
| 7 | `same-text` | real I2 and I3, both types; I0 and I2; one attribute changed; two empty files | 0, 0; 0; 1; 1 | as expected; `bytes=different text=equal` for I3 |
| 8 | `cov-diff` | real I2 and I3; the two exchanged; a total changed; a class removed; `activity` down 9, down 14 | 2 `ROSE`, 0; 2 `FELL`, 1; `TOTAL`; `GONE`; `NOISE`; `FELL` | as expected; two `LINE` entries |
| 9 | `seeds-listed` | real I2 and I3 (`I2 mapping 189d9a3a…`, `I2 dex 888414dd…`, `I3 mapping f3ea219f…`, `I3 dex d9276032…`) | exactly the nine | nine `LISTED`, `refused=0`, exit 0 |
| 10 | the same | no change; a line removed; added lines: an app class, a Tink class, a method that is not abstract, a constructor, a class line, an unknown method, an abstract method that R8 removed | 0; refused each | 0; each `REFUSED` with its reason, exit 1 |
| 11 | how it tells abstract | access flags and code offset read from the dex | | `getForegroundInfo` (0x1, code) refused as "not abstract" |
| 12 | `rules`, `closure`, `services`, `seeds-diff`, `core`, `section`, `zip-read` | real or earlier inputs | as before | ten `OK`; 27 and 0; as before; `section-equals-jar-exit=0` |
| 13 | 4.R state check, from this text | scratch clone with the two changed files and the 32 evidence files; then one thing altered at a time (`build.gradle`, `app/build.gradle`, an evidence file, an extra evidence file, a staged file, the mapping) | `OK`; the matching `FAIL` | six `OK`; each change found. The two APK lines were tested with stand-in files only (equal: `OK`; different: `FAIL`), because G(3)'s own APKs were not read |
| 14 | I3 step 1a, from this text | the real files, with a constructed unit-test manifest | nine `LISTED`; six `=1`; `sends-exit=1` | as expected; the real unit-test manifest was not read |
| 15 | the two CMP additions, from this text | the same clone, where git had turned I2's files fully to CRLF | text equal; `cov-diff-exit=0` | as expected: a fresh checkout cannot make `same-text` stop falsely |

Rows 16 to 25: the A5 correction, with the corrected tool. "Real" as above; the constructed cases are altered copies of I2's
class file and JaCoCo report. Rows 2, 8 and 9 were run again with it and give the same results (in row 8 the `LINE` entries are
now called `LINE-GAINED`; the exchanged pair adds two `LINE-LOST`).

| # | Command | Input | Expected | Observed |
|---|---------|-------|----------|----------|
| 16 | `cov-diff` | real I2 and I3 | the two rises accepted | 2 `ROSE`, 2 `LINE-GAINED`, exit 0 |
| 17 | the reviewer's B-10 case | `MainViewModel` 52 to 0, `StatusPreference` 45 to 97 | stop | `FELL` and `ROSE`, exit 1 |
| 18 | falls hidden by a rise | two `activity` classes down 9 each, a third up 18 | stop | two `FELL`, exit 1 |
| 19 | a small fall, equal sum | `MainViewModel` down 3, `StatusPreference` up 3 | noise, recorded | `NOISE` and `ROSE`, exit 0 |
| 20 | a fall outside `activity` | `BootReceiver` 8 to 5 | stop | `FELL`, exit 1 |
| 21 | O-34: a rise and a fall in one class | `BackupWorker.kt`, one line lost, one gained; a covered line removed from the report | stop; stop | `LINE-LOST` and `LINE-GAINED`, exit 1; `LINE-GONE`, exit 1 |
| 22 | the same in `activity` | 3 lost and 3 gained; 11 lost and 11 gained | noise; stop | 3 `LINE-NOISE`, exit 0; 11 `LINE-LOST`, exit 1 |
| 23 | reports missing | none given; a missing file; an empty report | stop | `LINES-NOT-COMPARED`, exit 1, twice; exit 1 |
| 24 | `normalize`, text outside | real I0, I2, I3; a rule between two sections; a rule before the first; blank lines between; no end line; a header inside a section | 0, 0, 0; 1; 1; 0; 1; 1 | as expected; I0 and I2 byte-equal to the committed files; no file written in the four failing cases |
| 25 | 4.R state check, from this text | scratch clone; then a committed `I2-` file altered; one deleted | `OK`; `FAIL` | `committed-evidence` `OK`; `FAIL` both times |

Listed under `app/build`: the folders `mapping/release`, `apk/release`, `intermediates`, `packaged_manifests` and
`unit_test_config_directory`. Beyond listing, four R8 output files there were hashed once (not opened otherwise): they equal the
copies in the work folder.

## Amendment A6 (2026-12-22, during implementation)

I3 is committed (`077f03d5`, 41 files). I4 stopped: in both writer passes Maven Central answered 429 (Too Many Requests) for
`nativeruntime-dist-compat-1.0.17.jar`, an unchanged file that was asked for again only because of the forced refresh. The
last refusal is in the pass that ended at **2026-12-23T03:08:35Z**, so no refreshed run may start before
**2026-12-23T15:08:35Z**. The tree is I3's commit. Where older sections say that WP carries a forced refresh, that D102 allows
a second pass after a refusal, or that a session has a new work folder, this amendment is in force.

| Finding or ruling | Change, and where |
|-------------------|-------------------|
| Ruling 136, point 1: a refusal ends the session | `net` after every Gradle run (4.0, 4.L); D110: no second run, `rs`, the time, host and file name in the log, no workaround. D102 now covers only a plain timeout, a reset connection or an unknown host: one repeat, not within the same minute. All 5xx answers count as refusals, because a server in trouble is not helped by a repeat. `net=OTHER`: D111 |
| Point 2: increments write without a forced refresh | WP(k) is the design's command word for word (4.0, D94); proof, `also-trust=0`, attribution and ENF unchanged (VMP) |
| **Where point 2 does not hold in full** | A warm pass records what Gradle *reads*. Metadata already parsed in the cache is not read again, and the cache holds components this story still raises: Hilt 2.60.1 from the two failed passes, and Kotlin 2.4.21, Mockito 5.24.0 and auto-service 1.1.1 from other projects. For these, even the raised component's own parents or BOMs can be missed. The final pass may therefore add more than stray parent POMs. VMP step 4a shows it increment by increment, before the commit |
| Point 3: one complete pass at the end | I14 step 0, before I14's edits, so that G(14) runs with the final file; `quiet12`; D112, D114; I14's commit list; R25 for QA |
| Point 4: a cheaper proof | New tool `cold_meta.py`, offline, at every increment and around the final pass; answer below |
| Point 5: what else asks the network | Table below; no other step forces a new check |
| Point 6, ruling 133 (O-39, O-40) | One `WORK` folder (4.0, 4.R); `base <p>` before each increment's first edit; D109 with the gate run that makes the report again |
| Ruling 134: lint rule ids | I3 steps 3 and 5, I12 step 3, I13 step 3, `lintnew` (4.0), D113. Note: the build sets `warningsAsErrors true`, so every new id has severity Error and stops; `ObsoleteLintCustomCheck` is accepted since I3 |
| Resumption, sessions, counts | 4.R "Resuming in I4 (session B3)"; section 7: 86 runs, nine sessions |
| **A6 correction, 2026-12-22:** plan-review B-11 | One gate for every repeat: `again` on the earlier run's log (4.0). A cut-off run goes through `net` first (4.L, D93, 4.R). The complete pass has its own guard, `wpfgo`: it does not start while any log of an earlier one exists, and it checks the twelve hours in the command itself (4.0, I14 step 0, D114). 4.R looks at the newest raw log before a session's first run, even if nobody recorded a cut-off |
| **A6 correction, 2026-12-22:** plan-review B-12 | `quiet12` takes only a full UTC time in the log's format; a missing, empty, malformed or impossible time and a time in the future fail with the reason. "Now" is the clock; a second argument replaces it in the self-test only, and no step passes one |
| **A6 correction, 2026-12-22:** O-41, O-42, O-43 | `net` also reads Java's and plain HTTP wordings and "quota exceeded", and fails on a missing or empty log; in WP(7) D73 comes first; `lintnew` reads only lines that start with a count |
| **A6 correction, 2026-12-22:** tools | No embedded tool file changes; all eleven keep their blobs. Only shell functions of 4.0 changed |
| **A6 correction 2, 2026-12-22:** plan-review B-13, ruling 138 | WPF writes `wpf-started` into the story's log in the repository before Gradle runs, and `wpf-ended` after. `wpfgo` needs every start closed, a quoted brief line of today after the last start, no raw log of a complete pass, and twelve hours since the latest recorded time (4.0, WPF, I14 step 0, D114) |
| **A6 correction 2, 2026-12-22:** O-44, O-45 | `net` no longer takes names such as `RateLimiter` for a refusal; `keeplog` replaces `mv -n` in the repeat form and never overwrites a log (4.0) |
| **A6 correction 2, 2026-12-22:** I4's findings | `fastInit`: R27, H-12, 10.1 step 6, and the paragraph below. Renamed service entries: CMP, 2.9, D44, D101. `activity`: 2.6 |
| **A6 correction 3, 2026-12-22:** plan-review B-14, O-46 | WPF's two lines begin with a line break; `wpfgo` finds a `wpf-started` mark anywhere in a line, compares positions instead of line numbers, and needs the brief line to be the newest `wpf-` line; an unused brief line is cancelled with `wpf-void` (4.0, WPF, I14 step 0 a) |
| **A6 correction 3, 2026-12-22:** O-48, O-49 | The debug component changed exactly as the release one did (R27, 10.1 step 6). `net` reads `RateLimitExceededException`, `rateLimitError` and "rate limiter rejected" as refusals again; `RateLimiter` alone is none |

**`fastInit`, what the cached artifacts show (read only, A6 correction 2).** Hilt's Gradle plugin passes `dagger.fastInit=enabled`
in both versions: 2.59.2 always, 2.60.1 unless the project property `dagger.hilt.fastInit` is set, which it is not here. Both hand
their options to `hiltJavaCompile<Variant>` by the same filter. In `dagger-compiler` the reading of the option is unchanged; the
option classes gain two unrelated options. The generated component is compiled by that Java task, so nothing found ties the form to
Kotlin or to KSP's mode. **So the default did not change, and why the form did is not established.** Not examined: whether the task
received the option at I4, and most of the 52 classes that differ in the three generator packages compared. The supplement's Q-7 (issue 5203)
speaks of a regression in 2.60 fixed in 2.60.1. No acceptance criterion, requirement, design or contract names the form.
**Corrected on 2026-12-23 (A11.6):** "by the same filter" is wrong. 2.59.2 also writes the option into the task itself; 2.60.1 does not. That is the likely cause (H-17).

**Every place that repeats or resumes a Gradle run** (A6 correction). Only WPF carries the refresh, so none of the others can
send it.

| Place | Before | Now |
|-------|--------|-----|
| 4.L item 4, D93, 4.R (cut-off run) | repeated without `net`; the complete pass included | changed: `net` first, then `again`; the complete pass is D114 |
| 4.R, first run of a session | relied on the log's entry | changed: `net "$(lastrun)"` |
| D102 (timeout, reset) | after `net=FAULT`, but no check of the complete pass by command | changed: `again` |
| D73 (`android-all`), D20 (wrapper distribution; reached again only through F2) | D73 had its own search, D20 none | changed: `again` |
| D109 (`base`), D108 (session B; past) | none | changed: `again` where an earlier log of that run exists |
| Mutation runs of 4.M, ruling 118 | none | changed: `again` |
| D53 (moved to the background) | not a repeat; 4.L item 3 runs `net` when it has ended | already safe |
| D25, D58, D69, F1 to F5, D54, D74 (a run after an edit) | a new run on a changed tree; the run before it was read with `net` (4.L item 3), so a refusal has ended the session | already safe |
| D12 (probe), 4.R for session A, I1 | done | already safe: past |
| D32, D92, D110, D111, D114 | no repeat | already safe |

**Point 4: is there a cheaper proof of completeness?**

| Way | What it proves | Requests | Decision |
|-----|----------------|----------|----------|
| Refresh limited to some tasks | Nothing less is asked: writer mode resolves every resolvable configuration whatever the task (as I know Gradle; the research record's run with only `help` did so) | about as many as a full pass | no |
| Dry run with a refresh | It found the eight entries on 2026-12-22 in 1 min 48 s, but it checks the same files in less time: the same load at a higher rate. It also does not run tasks that resolve on their own | order of a thousand | no |
| `--offline` enforced run | The warm cache and the file fit together. ENF and G prove that already. It cannot see a file the cache does not read | none | no gain |
| `cold_meta.py` | Which own metadata files, parent POMs and imported BOMs of the listed components are not listed, as far as their POMs are in the cache. On the file before `6739a619` it names exactly the eight that were missing; on the four later files, none; under a second | **none** | **chosen, at every increment and before and after the final pass** |
| One complete pass with the refresh | Every file Gradle reads for all configurations and tasks is listed, by Gradle's own writer | order of a thousand checks (877 components, 1,603 files at I3, of which the 282 components that are no longer in the cache are probably not asked for) and few downloads | **chosen, once** (I14 step 0) |

`cold_meta.py` cannot replace the complete pass: it adds nothing to the file (only Gradle's writer may), it does not follow
versions Gradle looked at and rejected, nor `.module` files that point to another module, and it cannot read a POM that is not
in the cache. It makes the complete pass predictable: the expected additions are known beforehand and attributed.
**Why the one pass is polite:** one instead of nine more, after at least twelve quiet hours, with `--max-workers=2` so that
few requests run at once (that this limits downloads is how I know Gradle; not tested), never repeated in a session, and
ended by the first refusal. If on the day `before` shows `missing=0` with `unread-new=0`, the orchestrator may also rule that
the pass is not needed; the plan does not assume it.

**What the runs ask of the network from now on.**

| Run | What it fetches |
|-----|-----------------|
| ENF, G, KC, TR, L, DEP, UTD, VER, the parity run | nothing for files already cached and verified |
| WP at I4 to I12 | the raised component and its new dependencies, once: I4 (Hilt; mostly cached by the failed passes), I5 (Kotlin; partly cached), I6 (androidx.hilt), I7 (Robolectric, with a large native-runtime jar **from the host that refused**), I8 to I12 (small) |
| I7, first test run | Robolectric's own resolver: the `android-all` images of the levels in use under their new names, once; these are not in Gradle's log format, so a refusal shows as a failed test download (D73): treat a 429 there as D110 |
| I14 step 0 | the complete pass: every file is checked again |
| Lint | its version checks may read Google's version index (not verified; a few requests if so) |

`--rerun`, `clean`, `--no-build-cache` and writer mode alone force no new check. I7 is the next increment with large downloads;
I advise not to start it on the day of a refusal.

**Self-test (ruling 73).** Git Bash, scratch folder behind the directory guard; no Gradle, no network.

| # | Command | Input | Expected | Observed |
|---|---------|-------|----------|----------|
| 1 | `net` | the raw logs of both failed passes | `REFUSED`, host and file | both: `net=REFUSED exit=1`, `net-file repo.maven.apache.org nativeruntime-dist-compat-1.0.17.jar` |
| 2 | `net` | the other 20 raw Gradle logs of sessions A and B | `ok` | 20 times `net=ok`, no false alarm |
| 3 | `net` | constructed: 403, 503, `Retry-After`, a rate-limit text; a timeout; a reset; a timeout and a 429; a TLS error; a clean log | `REFUSED` four times; `FAULT`, `FAULT`; `REFUSED`; `OTHER`; `ok` | as expected |
| 4 | `quiet12` | the last refusal; a time 13 hours ago; no time | not yet, with the earliest time; ok; failure | `earliest=2026-12-23T15:08:35Z`; `quiet-ok hours=13`; exit 1 (the last only because of the hour: B-12; replaced by row 14) |
| 5 | `base` | I0 to I3 in the work folder; I4 (absent); I2's report under I3's name | `base-ok` four times; `base-MISSING` twice | as expected |
| 6 | `cold_meta.py` | the verification file before `6739a619`; at `6739a619`, I1, I2, I3 | the eight; none | exactly the eight; `missing=0` four times; new components at I2 8 and at I3 61, `unread-new=0` |
| 7 | `cold_meta.py` | I3's file without one parent POM; without one component's own `.pom`; no cache folder | one `MISSING` each; exit 2 | as expected |
| 8 | VMP step 3 (proof, trust counts) | I1 to I2, I2 to I3 | additions only | 14 and 121 added, 0 removed or altered, `trust=3`, `also-trust=0`; exit 0 |
| 9 | the same, nothing added (I14 step 0 d) | I3 against itself | `proof-exit=1`, 0 removed | as expected |
| 11 | D73's search | constructed: `Server returned HTTP response code: 429 for URL`, `Too Many Requests`, a timeout | hit, hit, none | as expected |
| 10 | `lintnew` | I3's files; a constructed new id and 35 errors; a missing file | nothing new, 33 and 33; both shown; `now=?` | as expected |

Rows 12 to 18: the A6 correction. The functions and WPF's command were taken from this text and run; `./gradlew` was a stand-in
that only counts its calls. Rows 1 to 3 and 10 were run again with the changed functions and give the same results.

| # | Case | Input | Expected | Observed |
|---|------|-------|----------|----------|
| 12 | B-11, a cut-off writer pass that was refused | a log with a 429 and no `exit=` line; 4.0's repeat form; 4.R's check in a later session | nothing run | `again=no REFUSED`, no run; `last-run-net-exit=1` |
| 13 | B-11, a cut-off complete pass | WPF started, its `exit=` line removed; then WPF again, `again` on its log, `again` on the log under another name; then allowed by a rename with the last contact a moment ago; then without a `last-contact` line | one call in all | first start: 1 call; `wpf=no`, `again=no`, `again=no`, `quiet-NOT-YET`, `quiet-NO-TIME`: still 1 call |
| 14 | `quiet12` with now = 00:30, 03:00, 15:30, 23:59 UTC on 2026-12-23 (second argument) | no time; empty; `15:30`; a date; no `T` and `Z`; month 13; "yesterday"; tomorrow; three days ago; the last refusal | the same at every hour for all but the last | `quiet-NO-TIME` for the first seven, `quiet-FUTURE`, `quiet-ok`, exit 1 except the last; the last refusal: future, future, ok, ok; at 15:08:34 not yet, at 15:08:35 ok |
| 15 | other cut-off or failed runs | no sign; a timeout; a TLS error; no log | one repeat; one repeat; none; none | `again=yes`, old log renamed; `again=yes`; `again=no OTHER`; `again=no NO-LOG` |
| 16 | `net`, wordings | `HTTP response code: 429`, `403`, `503`; `HTTP/1.1 429`; `HTTP/2 503`; "Rate limit."; "rate-limited."; "Quota exceeded"; Gradle's 403 and 503; `Retry-After`; a timeout with a 429 / not a refusal: 404, "separate limit of 429 tests", code 4290, a clean log | `REFUSED` twelve times; `ok` four times | as expected |
| 17 | `net`, no log; real logs | missing, empty, no argument; the 22 raw logs in the work folder | `NO-LOG`, not 0; 2 refusals, no false alarm | as expected; 20 `ok`; `lastrun` names `I4-writer.log` |
| 18 | `lintnew` | I3's files; a changed `TOTAL` line; a new id and 35 errors; no lint text | nothing; nothing; both shown; `now=?` | as expected |
| 19 | Correction 2, B-13: before the first start | no brief line; an empty one; one of another day; all conditions met; the story's log read-only; no story log | 0, 0, 0, 1, 0, 0 calls | as expected; the start and end lines are written |
| 20 | B-13: after a start | again at once; a new brief with the raw log there; log moved, no new time written; the same with the times twelve hours old | no further call, then one | as expected |
| 21 | B-13: lost work folder; killed session; second session during the first; log renamed with only an old `last-contact` line | folder missing, made again, with a new brief; start line without end line, with a new brief, closed just now, closed long ago with a new brief | no further call until all conditions hold | as expected |
| 22 | B-13: the lines edited out of the log and the raw log removed | with the brief line of the day still there | not stopped by the guard | one further call: only ruling 138 stands against this |
| 23 | O-44, `net` old and new | 22 refusal wordings, two faults, three harmless texts; `RateLimiter`, `RateLimitTest.kt`, `rateLimitedDispatcher`; 30 raw logs | equal; the three names now `ok`; equal | as expected |
| 24 | O-45, `keeplog` | `…-attempt1.log` exists; no log; for comparison `mv -n` | `attempt2`, both texts kept; exit 1; exit 0 and nothing moved | as expected |
| 25 | Correction 3, B-14 | brief line without a line end, then the first start; then the work folder lost and made again, times twelve hours old, the used brief | one call, the start on a line of its own; no further call | as expected |
| 26 | B-14, marks glued by hand | start glued to the brief line, folder empty; the same with a new brief; closed; closed with a new brief; start glued to an end line, with a new brief | no call, none, none, one, none | as expected |
| 27 | O-46 | a brief used the same day; one cancelled by `wpf-void` after `quiet-NOT-YET`, tried again later that day; then a new brief | no call; none; one | as expected |
| 28 | O-46, the rest | brief line written, session killed before the start, a later session the same day | not stopped by the guard | one call: ruling 138 stands against this |
| 29 | O-49, `net` | the three wordings of the review, `RateLimiterException`, seven earlier refusal wordings; `RateLimiter`, `RateLimitTest.kt`, `rateLimitedDispatcher`, `RateLimiterTest`, `RateLimiterErrorTest`, "separate limit of 429 tests"; the raw logs of the work folder | eleven `REFUSED`; six `ok`; two refusals (I4) | as expected |

**Not run:** the new WP and WPF (Gradle), and the effect of `--max-workers=2`.

**For the story's note on AC-17 (b)** (replaces the Amendment A3 reading): "AC-17 (b) is read as written: at each of I4 to I12
the one writer pass runs without `--refresh-dependencies` (I2 and I3 ran it with the flag, under ruling 84); one further,
complete writer pass with `--refresh-dependencies` runs once, in I14, and its additions are committed with I14 (ruling 136)."

## Amendment A7 (2026-12-22, during implementation)

Session C found at I5 (Kotlin 2.4.21) that the plan stops on classes the compiler generates, and that the gate log no longer shows
compiler warnings in the form the plan searches for. The sections `### I5` and `### 4.M` are unchanged; every new step begins at I6.

| Point | Decision | Where |
|-------|----------|-------|
| Ruling 140: new compiler-generated classes | Accepted under five conditions at I5 and I6; everything else about the inventory stays a stop | D39 (3), D40, 2.9; `inv_check.py inventory` in CMX |
| Ruling 141: compiler warnings | Read from the **writer pass** of each increment, which prints them all; blind check = stop | `inv_check.py kwarn` in CMX, D115; table below |
| Ruling 142: `activity` | Below 188 (more than 10 under I0) the increment stops | D39, 2.6; `inv_check.py bound` in CMX |
| Tool | One new file, `inv_check.py`; the eleven others keep their blobs | 4.0; written at I6 step 1, committed with I6 |
| Evidence | One new file per increment, `I<k>-kotlin-warnings.txt`, I6 to I12 and I14 | 4.9 |
| Gradle runs | **None added** by A7. 86 were planned; one repeat at I5 (ruling 118) makes 87, nine sessions | section 7 |

**Generated classes at the later increments.** Kotlin's compiler does not change after I5, so at I6 no new class is expected; the
exception is there because 2.9 lets I6 differ. At I4 the class list was equal (432) although Hilt changed. A factory that Hilt or
androidx.hilt newly generates is a Java class with line counters: at I6 it is a stop by ruling 140, and it would also change the KSP
list, which must equal I4's. From I7 on, 2.9 says "=".

**Why the gate log is blind.** With `--warning-mode all` the Kotlin 2.4.21 plugin prints each warning as a block: `Problem found: Kotlin
compiler: <ID> (id: …)`, two text lines, then `Location: <file>:<line>`. I5's gate log has no `w:` line and 26 blocks; the writer pass
of the same tree has 31 `w:` lines. The five missing are the **last five "Cast is redundant" warnings in the writer pass's order**, and
exactly 15 are shown; the other kinds, 11 blocks, are complete. So it is a cap of 15 per kind, not the removal of duplicates
(inferred from this one log). A block has no column either.

**Where the plan reads warnings, and from which run.**

| Place | Run and log | `--warning-mode all`? | From I6 on |
|-------|-------------|-----------------------|------------|
| EV-T `I<k>-warnings.txt`, every increment (AC-18 (c), AC-5) | G, `I<k>-gates.log` | **yes** | Stays, for Gradle, the plugins, javac and R8. Not a check of compiler warnings |
| CMP; the comparison of `I<k>-warnings.txt` with `<p>`'s that the developer writes into the log | CMP reads none; the log's comparison reads G's | yes | CMX compares the compiler's; the log's comparison is about Gradle, the plugins and javac only |
| KC(4), KC(5); AC-9, AC-10 (b); F-1 rule, AC-10 (c) | KC, `I<k>-kotlinc.log` | no | Past; not blind: 6 and 2 `w:` lines. It covers `app/src/main` in the debug build only |
| Error-class items, `^e: ` (AC-18 (c)) | G | **yes** | `^e: ` is probably blind too; a compile error still shows as `FAILED`, `BUILD FAILED` and exit 1 |
| I3 step 4 (AC-8 (f)) | G(3) | yes | Past; Kotlin 2.3 printed `w:` lines then (39) |
| I8 `Mockito is currently self-attaching`, I12 `Unsupported class file major version` | G | yes | Unchanged: output of the test JVM and of JaCoCo, not of the compiler |
| I13 `I13-warnings.txt` | CIP step 1 | **yes** | Gradle and plugins only; no component is raised (I13 step 3) |
| I14 G(14); compatibility record (step 8) | G(14); WPF | yes; no | Compiler warnings from the complete pass's log |
| AC-20 | none: it speaks of coverage, not of warnings | | |

**Choice.** Neither a further compile run (a) nor the blocks (b): the writer pass WP(k) already runs at each of I6 to I12, begins with
`clean`, compiles the debug, release and unit-test sources, carries no `--warning-mode all`, and prints every warning with file, line
and column. (a) would add eight runs (I6 to I12 and I14) and see the debug main sources only. (b) is incomplete because of the cap.
`kwarn` checks that the three compile tasks really ran, lists new and gone warnings against `<p>`'s writer pass, and stops as `BLIND`
at 0. A new warning is debt, not a stop (AC-18 (c)).

**Deprecations of Gradle and the plugins** stay read from the gate log: their lines have the same form and the same number at I3, I4
and I5 (16 messages with the `--stacktrace` hint, two about Java 8 as source level, five javac notes).

**Recorded for I5 (facts, from session C's log):**
- The verification file after I5's writer pass has 926 components and 1,698 artifacts. All 33 added components are
  `org.jetbrains.kotlin`; eight of them are at 2.4.0, which the 2.4.21 plugin's own source pins for its ABI-validation tooling.
- `cold_meta.py` still lists one gap, I4's (`guava-parent-33.6.0-jre.pom`), for the complete pass.
- Five new classes, all `…$$inlined$filterIsInstance$1$1` without a line counter; compiled Kotlin classes 120 to 125, none gone.
  Why Kotlin 2.4 generates them is not established.
- The four Risk 9 warnings are gone. The unit tests' 20 "No cast needed" warnings now read "Cast is redundant".

**Self-test (ruling 73).** Read-only copies of the real files; the constructed cases change one thing each.

| # | Case | Input | Expected | Observed |
|---|------|-------|----------|----------|
| 1 | `inventory`, real | I4 and I5: class lines, class lists, I5's compare file | five accepted | five `NEW-CLASS accepted`; 432 to 437, 120 to 125; exit 0 |
| 2 | nothing new | I4 against itself | accepted | `new 0, gone 0`, exit 0 |
| 3 | constructed from I5 | one new class with a line counter; a class gone; a new outer class; an ordinary name; a Hilt factory with lines | stop, five times | exit 1 each, with the reason |
| 4 | the other conditions | `app/src/main` changed; a `LINE-LOST` beside the new classes; an empty class list; a class list that did not grow | stop, four times | exit 1 each |
| 5 | `bound`, real | I1 to I5 against I0 | no stop | 198, 198, 198, 188, 198; exit 0 |
| 6 | `bound`, constructed | 188; 187; no figure | no stop; stop; stop | exit 0; 1; 1 |
| 7 | `kwarn`, real writer passes | I4; I5 against I4 | above 0 in both | 39; 31 (2, 2 and 27); 20 new and 28 gone; exit 0 |
| 8 | `kwarn`, blind | I5's gate log; I5's writer log without its `w:` lines | stop as blind | `BLIND`, exit 1, twice |
| 9 | `kwarn`, not compiled | one compile task `UP-TO-DATE`; the log of KC(5) | stop | `did not compile`, exit 1, twice |
| 10 | CMX, from this text | the block with k = 5 and `<p>` = I4 in a scratch folder, `git` replaced by a stand-in without output | the three results of rows 1, 5 and 7 | as expected |

**Not run:** CMX in a real increment, and WP with Kotlin 2.4.21 at I6 or later.

## Amendment A8 (2026-12-22, during implementation; ruling 148)

I7 stopped at row D72: 36 TLS cases fail under Robolectric 4.18.1 (implementation log, session D; ruling 147). Ruling 148 decided
the five open points (A8.9). This amendment governs where it differs from I7, 4.9, 6 and 7. **I7a is built only after the plan-review
gate has passed A8 and confirmed CR-014's applier check (A8.6).**

### A8.1 The causes

**Both are Conscrypt 2.8.0, established by exchanging that library alone.** HEAD's five test classes and HEAD's two factories were
run outside Gradle (A8.8) with the providers in Robolectric's order. That order was read from Robolectric's `AndroidTestEnvironment`
in both versions: Conscrypt is inserted at position 1, BouncyCastle is added last. It did not change.

| Conscrypt | BouncyCastle | 60 cases of the five classes |
|-----------|--------------|------------------------------|
| 2.5.2 | 1.80 | 0 fail |
| 2.5.2 | 1.86 | 0 fail |
| 2.8.0 | 1.80 | **36 fail** |
| 2.8.0 | 1.86 | **36 fail**: the same 19, 1, 15 and 1 as in WP(7) |

1. **The 33: Oracle's JDK, not our certificate, is refused.** `TlsTestFixtures.serverContext` (`:358`) puts the server key into a
   key store of the default type, PKCS12. PKCS12 encrypts the key with a `Cipher`; Oracle's JDK then checks who signed the security
   provider (`javax.crypto.JarVerifier`). That class first tests itself on certificates built into it. Two of them are signed with
   **MD5withRSA** (OID 1.2.840.113549.1.1.4). With Conscrypt first in the list, that check runs in Conscrypt: 2.5.2 answers it,
   2.8.0 refuses it with `DIGEST_AND_KEY_TYPE_NOT_SUPPORTED`. The other built-in certificates (SHA1withDSA, SHA256withRSA) pass, and so
   do our fixtures (SHA256withRSA, RSA 2048). The JDK class cannot be used again in that JVM, so all later cases fail too.
   **Only Oracle's JDK does this:** Temurin 21 has no `JarVerifier`, and there `serverContext` works with 2.8.0. CI uses Temurin 25
   (`ci.yml:24-25`; Temurin 25 was not run). **After T1 the vendor should no longer matter:** a JKS store needs no `Cipher`, so
   `JarVerifier` is never reached, and the edited tests pass on Oracle 25 and on Temurin 21 with 2.8.0. If that were wrong for Temurin 25,
   the same 33 cases would fail there with `serverContext` in the stack. This would be seen only at the first hosted CI run, which needs
   a pull request from the owner, or if someone runs the suite on Temurin 25 before.
2. **The 3: the starting point is gone.** They assert that a factory's socket has TLS 1.0 and 1.1 off, and first require that the
   provider has them **on**, so that their absence is the factory's doing. Conscrypt 2.8.0 supports only TLS 1.2 and 1.3.
3. **Hidden behind the 33: eight more cases, and they are unstable.** The tests against a server "limited to TLS 1.1" or "to TLS 1.0"
   (four per factory) cannot have such a server: under 2.8.0 `setEnabledProtocols` with only an old version leaves an **empty** list,
   without an exception. With the fixture alone repaired, some of the 8 then fail with an aborted connection: 7, 6 and 4 in three
   runs, and when one passes it shows nothing. **So a repair of the 33 and the 3 only would have stopped I7 again.**
4. **A test that still passes became weaker.** `createSocket_enabledProtocols_areProviderSupportedTls12AndNewer_inRecordedOrder` no
   longer fails under 2.8.0 when the protocol floor is taken out.
5. **Older, not from this story:** since U-066 the eight refusal tests do not fail either when only the floor is taken out, although
   their description says so. TLS 1.0 and 1.1 need a cipher suite that U-066 removed, so the handshake fails anyway. **How established:**
   - U-065's mutation log, entry `M-P1-P8`: `return enabled.toArray(…)` becomes `return ordered;` in `protocolsToEnable`; 18 cases fail.
   - The same edit in HEAD's factory with HEAD's tests on Conscrypt 2.5.2 (A8.8, row 7): 10 fail, none of the eight among them.
   - The reason: a client with the provider's defaults completes TLS 1.1 and 1.0 on 2.5.2, with `TLS_ECDHE_RSA_WITH_AES_128_CBC_SHA`,
     which the allowed list no longer holds. U-066's mutation log has no entry that removes the floor alone.
   - The edits below bring back all 18. **Proof at the build:** I7a runs T-1 before the test edits (10) and after them (18), on 4.15.1.

### A8.2 The options (ruled: (a); (b) to (e) are declined)

| Option | Changes | Costs | Leaves unshown |
|--------|---------|-------|----------------|
| **(a) Repair fixture and tests (accepted)** | Five test files and one new test helper; no app source, no build file | One commit before I7; a ruling on AC-12 (c), (d), AC-19, AC-23, Scope Concern 4; CR-014's check | A real handshake at TLS 1.0 or 1.1 that would succeed without the app's hardening |
| (b) Hold Conscrypt at 2.5.2 | A `strictly '2.5.2'` constraint on `testImplementation`; the verification file keeps 2.5.2; DEP shows 2.8.0 forced down | Small now; a pin somebody has to remember | That the app's TLS code works on the provider Robolectric 4.18.1 was built with. Its POM names 2.8.0; no source says that 2.5.2 is supported. Nothing would warn of a break except a failing test |
| (c) F5, Robolectric 4.17 | F5's edits | AC-2 and AC-12 ("latest stable") fail; F5's trigger is not met | **Unknown whether it helps:** 4.17 is not in the cache, so which Conscrypt it names cannot be read without the network |
| (d) Stay on 4.15.1, raise in a story of its own | E7.1 and E7.2 dropped; AC-12 not met | The same work later; every story until then is tested on the old provider | Everything (a) would show |
| (e) Another JDK vendor | `gradle/gradle-daemon-jvm.properties`, which AC-23 forbids; an installation | | It removes the 33 only; the other 11 stay (10 of 60 failed on Temurin 21 in one run) |

**Why (a).** The cause lies in how the tests build their server and in what they take for granted about the provider; no app class is
involved. (b) and (c) keep the tests green by keeping the old provider. With (a) the tests no longer depend on the provider's
defaults at all.

**The hardening is live code on real devices.** The replaced precondition, a provider with the old versions on, is the case of these
Android versions:

| Android | TLS 1.0 and 1.1 enabled by default? | Source |
|---------|--------------------------------------|--------|
| 11 (API 30) | yes | Measured on an emulator, BUG-019, "Measurements on two emulators (2026-11-20)" |
| 12, 13 | yes, **as far as known** | Not measured, no source here; 11 and 14 on both sides have them on |
| 14 (API 34) | yes | Conscrypt's source in the installed SDK sources: `NativeCrypto.DEFAULT_PROTOCOLS` lists TLS 1.0 to 1.3 |
| 16 (API 36) | no | Measured, the same table |

The platform's own documentation (`SSLSocket`, SDK sources 36) names TLS 1.0 and 1.1 as enabled by default from API 1 and API 20 on. The
measurements are emulators', not the owner's phones'.

### A8.3 The edits

| Id | File (below `app/src/test/java/com/zegoggles/smssync/mail/`) | Blob before | Blob after |
|----|------|-------------|------------|
| T1 | `ssl/TlsTestFixtures.java` | `4e013b43d6384048126e6ff6c580e5da5cd90d4d` | `42d7dcc3b5f4f24f088b13a06e2df7376a173a40` |
| T2 | `ssl/LoopbackTlsTestServer.java` | `7f5ee70147936d895339d84936909e5cd56a2b78` | `f1b24b0d4ec7502b28ab9964b359aa96e6adc9a2` |
| T3 | `ssl/DefaultTrustedSocketFactoryHandshakeTest.java` | `64b8827a26bf50b847dc531b072da44df87c3f4c` | `a2f2662cd124ba0b43ebad4af17ed203b89e6d47` |
| T4 | `ssl/DefaultTrustedSocketFactoryHardeningTest.java` | `c5a37a932a5f0d0f517bc07726a7f8936f19e34c` | `3886f8fbf3b2409e1efaf0a1058d40f6a547f552` |
| T5 | `PinnedCertificateSocketFactoryCreateSocketTest.java` | `393a9c3a1b1e8ffb50785ad371aa08908dfa27f9` | `2b205a89643861c1343418f93c0e93e6acbf63e4` |
| T6 | `ssl/OldVersionTestTlsProvider.java` (new; no test case in it) | | `76a23e454cf7080b207440ee5631b88ee2103c6a` |

- **T1:** the in-memory key store is of type JKS, which needs no `Cipher`. One line of code.
- **T6 and its use in T3, T4, T5:** a test provider whose sockets support TLS 1.0 to 1.3 and have all of them **on**. Each of the 12
  cases (the 3, the 8 and the one of point 4) creates a socket through the factory's whole `createSocket` on that provider, in its own
  call shape, and requires exactly TLS 1.2 and 1.3. The precondition is checked on the spot. A suitable seam did not exist: the
  stand-in sockets of the hardening class reach single steps only, not `createSocket`.
- **T2 and T3, T5:** the server for the old versions no longer needs a provider that speaks them. It answers the client's first message
  with a ServerHello that selects TLS 1.1 or 1.0, and requires the alert `protocol_version` (70) in return.
- **No assertion about the app is removed or weakened.** Every assertion on the real provider's sockets stays word for word. Only
  the two preconditions about the provider's defaults go, replaced by a stricter one. "The server does not report OK" becomes "the
  client answered with protocol_version". Case names and their number are unchanged, so rows D48 and D49 stand.
- **The helper's name carries "Test" on purpose** (corrected when A8 was put into force; the proposal called it `OldVersionTlsProvider`).
  The coverage report reads test classes too (ruling 121), through the class root `asm`, and `jacocoFileFilter` leaves out only names with
  "Test". Four helper files of the unit tests without it are counted today, for example `LateVisibleSmsFixtures`. Under the old name the
  helper would have been five new classes with line counters (a stop by D39) and a new package `mail.ssl` under the 0.70 floor of `mail*`.

`a8.patch` (written into `$WORK/` with the Write tool, then `git apply --check $WORK/a8.patch && git apply $WORK/a8.patch`):
```diff
diff --git a/app/src/test/java/com/zegoggles/smssync/mail/PinnedCertificateSocketFactoryCreateSocketTest.java b/app/src/test/java/com/zegoggles/smssync/mail/PinnedCertificateSocketFactoryCreateSocketTest.java
--- a/app/src/test/java/com/zegoggles/smssync/mail/PinnedCertificateSocketFactoryCreateSocketTest.java
+++ b/app/src/test/java/com/zegoggles/smssync/mail/PinnedCertificateSocketFactoryCreateSocketTest.java
@@ -4,2 +4,3 @@ import com.fsck.k9.mail.ssl.DefaultTrustedSocketFactory;
 import com.zegoggles.smssync.mail.ssl.LoopbackTlsTestServer;
+import com.zegoggles.smssync.mail.ssl.OldVersionTestTlsProvider;
 
@@ -64,5 +65,6 @@ import static org.junit.Assert.fail;
  *       and only if the provider supports them, and the enabled protocols and cipher suites equal, in order,
- *       those of the default factory's socket of the same shape. Preconditions: the provider's own default
- *       socket enables TLS 1.0 and 1.1, and its cipher order is not the default factory's, so neither
- *       assertion can be met by the provider's defaults.</li>
+ *       those of the default factory's socket of the same shape. Preconditions: a provider whose default
+ *       socket enables TLS 1.0 and 1.1 (since U-071, Amendment A8, a test provider: Conscrypt 2.8.0 no longer
+ *       knows the two), and a cipher order that is not the default factory's, so neither assertion can be met
+ *       by the provider's defaults.</li>
  *   <li>AC-20: a handshake against a server presenting the enrolled certificate is accepted although the
@@ -76,5 +78,6 @@ import static org.junit.Assert.fail;
  *   <li>U-065 AC-8: against a server limited to TLS 1.2 the handshake completes at TLS 1.2 on both shapes;
- *       against a server limited to TLS 1.1 or to TLS 1.0 the client refuses with an {@link SSLException}
- *       that is not a certificate rejection, and the server does not report {@code OK}. The server presents
- *       the enrolled certificate in all of them, so only the protocol can stop them.</li>
+ *       against a server that selects TLS 1.1 or TLS 1.0 the client refuses with an {@link SSLException}
+ *       that is not a certificate rejection, and answers with the alert protocol_version. Since U-071
+ *       (Amendment A8) each of these tests first shows, on a test provider that switches the two on by
+ *       default, that the pinned factory's socket of the same shape has them off.</li>
  *   <li>U-066 AC-5, AC-6: the TLS 1.2 handshakes negotiate an allowed TLS 1.2 suite; against a server that
@@ -162,3 +165,5 @@ public class PinnedCertificateSocketFactoryCreateSocketTest {
             List<String> supported = Arrays.asList(reference.getSupportedProtocols());
-            assertProviderDefaultsEnableTls10AndTls11(reference);
+            OldVersionTestTlsProvider.assertTurnsOldVersionsOff("pinned implicit socket", factory(), RIGHT_HOST_NAME, false);
+            OldVersionTestTlsProvider.assertTurnsOldVersionsOff("default implicit socket", defaultFactory(), RIGHT_HOST_NAME,
+                    false);
             client = (SSLSocket) factory().createSocket(null, RIGHT_HOST_NAME, 993, null);
@@ -189,3 +194,5 @@ public class PinnedCertificateSocketFactoryCreateSocketTest {
             List<String> supported = Arrays.asList(reference.getSupportedProtocols());
-            assertProviderDefaultsEnableTls10AndTls11(reference);
+            OldVersionTestTlsProvider.assertTurnsOldVersionsOff("pinned layered socket", factory(), RIGHT_HOST_NAME, true);
+            OldVersionTestTlsProvider.assertTurnsOldVersionsOff("default layered socket", defaultFactory(), RIGHT_HOST_NAME,
+                    true);
             listener = LoopbackTlsTestServer.bindPlainLoopback();
@@ -404,4 +411,5 @@ public class PinnedCertificateSocketFactoryCreateSocketTest {
             throws Exception {
-        server = LoopbackTlsTestServer.start(mode,
-                serverContext(OTHER_HOST_CERT, OTHER_HOST_KEY_PKCS8, TRUSTED_CA_CERT), new String[] {protocol});
+        OldVersionTestTlsProvider.assertTurnsOldVersionsOff("pinned factory, " + mode, factory(), RIGHT_HOST_NAME,
+                mode == LoopbackTlsTestServer.Mode.STARTTLS);
+        server = LoopbackTlsTestServer.startSelecting(mode, protocol);
         SSLSocket ssl = connectPinned(mode);
@@ -410,3 +418,3 @@ public class PinnedCertificateSocketFactoryCreateSocketTest {
             ssl.startHandshake();
-            fail("the handshake against a server limited to " + protocol + " must be refused, but it"
+            fail("the handshake against a server that selects " + protocol + " must be refused, but it"
                     + " completed at " + ssl.getSession().getProtocol());
@@ -416,3 +424,3 @@ public class PinnedCertificateSocketFactoryCreateSocketTest {
             assertWithMessage("server outcome against a client that refused " + protocol)
-                    .that(server.awaitOutcome()).isNotEqualTo("OK");
+                    .that(server.awaitOutcome()).isEqualTo(LoopbackTlsTestServer.REFUSED_VERSION);
         }
@@ -440,11 +448,2 @@ public class PinnedCertificateSocketFactoryCreateSocketTest {
 
-    private static void assertProviderDefaultsEnableTls10AndTls11(SSLSocket reference) {
-        List<String> enabled = Arrays.asList(reference.getEnabledProtocols());
-        for (String name : Arrays.asList("TLSv1", "TLSv1.1")) {
-            assertWithMessage("precondition AC-2 (b): the provider's default socket must enable " + name
-                    + ", so that its absence on the pinned socket is the factory's doing; default enabled="
-                    + enabled).that(enabled).contains(name);
-        }
-    }
-
     private static void assertCipherOrderIsNotTheProviders(SSLSocket reference, SSLSocket defaultFactorySocket) {
diff --git a/app/src/test/java/com/zegoggles/smssync/mail/ssl/DefaultTrustedSocketFactoryHandshakeTest.java b/app/src/test/java/com/zegoggles/smssync/mail/ssl/DefaultTrustedSocketFactoryHandshakeTest.java
--- a/app/src/test/java/com/zegoggles/smssync/mail/ssl/DefaultTrustedSocketFactoryHandshakeTest.java
+++ b/app/src/test/java/com/zegoggles/smssync/mail/ssl/DefaultTrustedSocketFactoryHandshakeTest.java
@@ -75,6 +75,7 @@ import static org.junit.Assert.fail;
  *       the handshake completes at TLS 1.2 on both call shapes (the first handshakes below TLS 1.3 in these
- *       tests); against a server limited to TLS 1.1 or to TLS 1.0 the client refuses with an
- *       {@link SSLException} that is not a certificate rejection, and the server does not report
- *       {@code OK}. The server presents the right-host chain in all of them, so only the protocol can stop
- *       them.</li>
+ *       tests); against a server that selects TLS 1.1 or TLS 1.0 the client refuses with an
+ *       {@link SSLException} that is not a certificate rejection, and answers with the alert protocol_version.
+ *       Since U-071 (Amendment A8) that server needs no provider that speaks the old versions, and each of
+ *       these tests first shows, on a test provider that switches TLS 1.0 and 1.1 on by default, that the
+ *       factory's socket of the same call shape has them off: the refusal alone could be the provider's.</li>
  *   <li>Cipher suites (U-066; F-1 of the U-065 security review; Record 11): the TLS 1.2 handshakes negotiate a
@@ -413,7 +414,8 @@ public class DefaultTrustedSocketFactoryHandshakeTest {
 
-    /** The right-host chain, a server limited to one old protocol; the client must refuse the handshake. */
+    /** The factory switches the old versions off; a server that selects one is refused with protocol_version. */
     private void assertRefusedByProtocolFloor(LoopbackTlsTestServer.Mode mode, String protocol)
             throws Exception {
-        server = LoopbackTlsTestServer.start(mode,
-                serverContext(RIGHT_HOST_CERT, RIGHT_HOST_KEY_PKCS8, TRUSTED_CA_CERT), new String[] {protocol});
+        OldVersionTestTlsProvider.assertTurnsOldVersionsOff("default factory, " + mode,
+                new DefaultTrustedSocketFactory(RuntimeEnvironment.getApplication()), RIGHT_HOST_NAME, mode == STARTTLS);
+        server = LoopbackTlsTestServer.startSelecting(mode, protocol);
         SSLSocket ssl = connectClient(mode);
@@ -422,3 +424,3 @@ public class DefaultTrustedSocketFactoryHandshakeTest {
             ssl.startHandshake();
-            fail("the handshake against a server limited to " + protocol + " must be refused, but it"
+            fail("the handshake against a server that selects " + protocol + " must be refused, but it"
                     + " completed at " + ssl.getSession().getProtocol());
@@ -428,3 +430,3 @@ public class DefaultTrustedSocketFactoryHandshakeTest {
             assertWithMessage("server outcome against a client that refused " + protocol)
-                    .that(server.awaitOutcome()).isNotEqualTo("OK");
+                    .that(server.awaitOutcome()).isEqualTo(LoopbackTlsTestServer.REFUSED_VERSION);
         }
diff --git a/app/src/test/java/com/zegoggles/smssync/mail/ssl/DefaultTrustedSocketFactoryHardeningTest.java b/app/src/test/java/com/zegoggles/smssync/mail/ssl/DefaultTrustedSocketFactoryHardeningTest.java
--- a/app/src/test/java/com/zegoggles/smssync/mail/ssl/DefaultTrustedSocketFactoryHardeningTest.java
+++ b/app/src/test/java/com/zegoggles/smssync/mail/ssl/DefaultTrustedSocketFactoryHardeningTest.java
@@ -481,3 +481,4 @@ public class DefaultTrustedSocketFactoryHardeningTest {
      * TLS 1.2 comes before every other enabled protocol (SC-5: an order of the array, not a
-     * preference). Implicit shape; the layered shape is in the second test.
+     * preference). Implicit shape; the layered shape is in the second test. Since U-071 (Amendment A8) the
+     * same is also checked where the provider enables TLS 1.0 and 1.1, which Conscrypt 2.8.0 no longer does.
      */
@@ -495,2 +496,4 @@ public class DefaultTrustedSocketFactoryHardeningTest {
                 .that(supported).contains("TLSv1.2");
+        OldVersionTestTlsProvider.assertTurnsOldVersionsOff("default factory, implicit socket",
+                new DefaultTrustedSocketFactory(RuntimeEnvironment.getApplication()), HOST, false);
         SSLSocket socket = hardenedSocket();
@@ -521,5 +524,6 @@ public class DefaultTrustedSocketFactoryHardeningTest {
      *
-     * <p>Precondition (AC-1 (c)): this provider (Conscrypt) enables TLS 1.0 and 1.1 on its own default
-     * socket, so their absence on the factory's sockets can only be the factory's doing. "Enabled" is
-     * not "negotiable"; the handshake class shows what is negotiated.
+     * <p>Precondition (AC-1 (c)): the provider enables TLS 1.0 and 1.1 on its own default socket, so their
+     * absence on the factory's sockets can only be the factory's doing. Since U-071 (Amendment A8) a test
+     * provider meets it, because Conscrypt 2.8.0 no longer knows the two; the real provider's sockets are
+     * checked as before. "Enabled" is not "negotiable"; the handshake class shows what is negotiated.
      */
@@ -529,6 +533,4 @@ public class DefaultTrustedSocketFactoryHardeningTest {
         List<String> supported;
-        List<String> providerEnabled;
         try {
             supported = Arrays.asList(plain.getSupportedProtocols());
-            providerEnabled = Arrays.asList(plain.getEnabledProtocols());
         } finally {
@@ -536,7 +538,5 @@ public class DefaultTrustedSocketFactoryHardeningTest {
         }
-        for (String name : Arrays.asList("TLSv1", "TLSv1.1")) {
-            assertWithMessage("precondition AC-1 (c): the provider's default socket must enable " + name
-                    + ", so that its absence is the factory's doing; default enabled=" + providerEnabled)
-                    .that(providerEnabled).contains(name);
-        }
+        DefaultTrustedSocketFactory factory = new DefaultTrustedSocketFactory(RuntimeEnvironment.getApplication());
+        OldVersionTestTlsProvider.assertTurnsOldVersionsOff("default factory, direct socket", factory, HOST, false);
+        OldVersionTestTlsProvider.assertTurnsOldVersionsOff("default factory, layered socket", factory, HOST, true);
 
diff --git a/app/src/test/java/com/zegoggles/smssync/mail/ssl/LoopbackTlsTestServer.java b/app/src/test/java/com/zegoggles/smssync/mail/ssl/LoopbackTlsTestServer.java
--- a/app/src/test/java/com/zegoggles/smssync/mail/ssl/LoopbackTlsTestServer.java
+++ b/app/src/test/java/com/zegoggles/smssync/mail/ssl/LoopbackTlsTestServer.java
@@ -2,2 +2,3 @@ package com.zegoggles.smssync.mail.ssl;
 
+import java.io.DataInputStream;
 import java.io.EOFException;
@@ -17,2 +18,3 @@ import java.util.concurrent.TimeUnit;
 import java.util.concurrent.TimeoutException;
+import java.util.function.Function;
 
@@ -48,2 +50,7 @@ import javax.net.ssl.SSLSocket;
  *
+ * <p><b>Selected version (U-071, Amendment A8).</b> {@link #startSelecting(Mode, String)} runs no TLS provider: it
+ * reads the client's first message and answers with a ServerHello that selects the given old version, as a server
+ * that speaks nothing newer does. It then reports the client's answer, {@link #REFUSED_VERSION} for the alert
+ * "protocol_version". It replaces a provider's server limited to TLS 1.0 or 1.1, which Conscrypt 2.8.0 cannot be.
+ *
  * <p><b>Why it always wraps a plain socket.</b> The server always wraps an accepted plain socket and passes
@@ -80,2 +87,5 @@ public final class LoopbackTlsTestServer implements AutoCloseable {
 
+    /** The outcome of {@link #startSelecting}: the client sent the alert protocol_version (70). */
+    public static final String REFUSED_VERSION = "ALERT:70";
+
     /** The greeting line (without its line end) written in {@link Mode#STARTTLS}. */
@@ -91,2 +101,6 @@ public final class LoopbackTlsTestServer implements AutoCloseable {
             throws IOException {
+        this(server -> server.serve(mode, serverContext, serverProtocols, serverSuites));
+    }
+
+    private LoopbackTlsTestServer(final Function<LoopbackTlsTestServer, String> task) throws IOException {
         this.serverSocket = bindPlainLoopback();
@@ -97,3 +111,3 @@ public final class LoopbackTlsTestServer implements AutoCloseable {
         });
-        this.outcome = executor.submit(() -> serve(mode, serverContext, serverProtocols, serverSuites));
+        this.outcome = executor.submit(() -> task.apply(this));
     }
@@ -137,2 +151,58 @@ public final class LoopbackTlsTestServer implements AutoCloseable {
 
+    /**
+     * Starts a server that selects {@code protocol} ({@code TLSv1} or {@code TLSv1.1}) whatever the client offers,
+     * and reports how the client answers. The caller must {@link #close()} it.
+     */
+    public static LoopbackTlsTestServer startSelecting(Mode mode, String protocol) throws IOException {
+        if (!"TLSv1".equals(protocol) && !"TLSv1.1".equals(protocol)) {
+            throw new IllegalArgumentException("only TLSv1 and TLSv1.1: " + protocol);
+        }
+        return new LoopbackTlsTestServer(server -> server.selectVersion(mode, "TLSv1".equals(protocol) ? 1 : 2));
+    }
+
+    /** One ServerHello with version 3.{@code minor} (RFC 4346 section 7.4.1.3); then the type of the answer. */
+    private String selectVersion(Mode mode, int minor) {
+        try {
+            Socket plain = serverSocket.accept();
+            accepted = plain;
+            plain.setSoTimeout(TIMEOUT_MILLIS / 2);
+            OutputStream out = plain.getOutputStream();
+            if (mode == Mode.STARTTLS) {
+                out.write((GREETING + "\r\n").getBytes(StandardCharsets.US_ASCII));
+                out.flush();
+            }
+            DataInputStream in = new DataInputStream(plain.getInputStream());
+            byte[] hello = readRecord(in, 22);
+            int suites = 39 + (hello[38] & 0xff);   // type, length, version, random, session id
+            int length = (hello[suites] & 0xff) << 8 | hello[suites + 1] & 0xff;
+            byte[] answer = new byte[47];
+            byte[] head = {22, 3, (byte) minor, 0, 42, 2, 0, 0, 38, 3, (byte) minor};
+            System.arraycopy(head, 0, answer, 0, head.length);
+            for (int i = suites + 2; i < suites + 2 + length; i += 2) {
+                if ((hello[i] & 0xff) == 0xc0) {    // the last ECDHE suite the client offered
+                    answer[44] = hello[i];
+                    answer[45] = hello[i + 1];
+                }
+            }
+            out.write(answer);
+            out.flush();
+            byte[] alert = readRecord(in, 21);
+            return "ALERT:" + (alert[1] & 0xff);
+        } catch (Throwable e) {
+            return "FAILED:" + e.getClass().getName();
+        }
+    }
+
+    /** Reads one TLS record and requires its content type. */
+    private static byte[] readRecord(DataInputStream in, int type) throws IOException {
+        int actual = in.readUnsignedByte();
+        in.readUnsignedShort();
+        byte[] body = new byte[in.readUnsignedShort()];
+        in.readFully(body);
+        if (actual != type) {
+            throw new IOException("record type " + actual + " instead of " + type);
+        }
+        return body;
+    }
+
     private String serve(Mode mode, SSLContext serverContext, String[] serverProtocols, String[] serverSuites) {
diff --git a/app/src/test/java/com/zegoggles/smssync/mail/ssl/TlsTestFixtures.java b/app/src/test/java/com/zegoggles/smssync/mail/ssl/TlsTestFixtures.java
--- a/app/src/test/java/com/zegoggles/smssync/mail/ssl/TlsTestFixtures.java
+++ b/app/src/test/java/com/zegoggles/smssync/mail/ssl/TlsTestFixtures.java
@@ -351,3 +351,7 @@ public final class TlsTestFixtures {
      * Builds a server-side TLS context that presents the chain [leaf, issuer] with the leaf's private key.
-     * The key store is in memory and of the default type; the key manager uses the default algorithm.
+     * The key store is in memory; the key manager uses the default algorithm. The store is of type JKS, not of
+     * the default type PKCS12 (U-071, Amendment A8): PKCS12 encrypts the key with a {@code Cipher}, and
+     * Oracle's JDK then checks its own provider signing, starting with a self-test on two built-in MD5withRSA
+     * certificates. With Conscrypt first in the provider list that self-test runs in Conscrypt, which refuses
+     * MD5 since the version Robolectric 4.18.1 brings (2.8.0). JKS needs no {@code Cipher}.
      */
@@ -355,3 +359,3 @@ public final class TlsTestFixtures {
             throws GeneralSecurityException, IOException {
-        KeyStore ks = KeyStore.getInstance(KeyStore.getDefaultType());
+        KeyStore ks = KeyStore.getInstance("JKS");
         ks.load(null, null);
```

`OldVersionTestTlsProvider.java` (T6, new, written with the Write tool):
```java
package com.zegoggles.smssync.mail.ssl;

import com.fsck.k9.mail.ssl.DefaultTrustedSocketFactory;
import com.fsck.k9.mail.ssl.TrustedSocketFactory;

import java.io.IOException;
import java.lang.reflect.Method;
import java.net.Socket;
import java.security.Provider;
import java.security.SecureRandom;
import java.security.Security;
import java.util.Arrays;
import java.util.List;

import javax.net.ssl.HandshakeCompletedListener;
import javax.net.ssl.KeyManager;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLContextSpi;
import javax.net.ssl.SSLEngine;
import javax.net.ssl.SSLServerSocketFactory;
import javax.net.ssl.SSLSession;
import javax.net.ssl.SSLSessionContext;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;

import static com.google.common.truth.Truth.assertWithMessage;

/**
 * TEST-ONLY TLS provider whose sockets support TLS 1.0 and 1.1 and have them switched on by default (story U-071,
 * Amendment A8). It is not production code and must not be used outside tests.
 *
 * <p><b>Why it exists.</b> A test that says "the factory turns the old versions off" needs a socket on which they
 * are on. Until Robolectric 4.15.1 the default test provider (Conscrypt 2.5.2) gave one; Conscrypt 2.8.0, which
 * Robolectric 4.18.1 brings, supports only TLS 1.2 and 1.3. This provider gives the same starting point under any
 * version: while it is installed, {@code SSLContext.getInstance("TLS")} returns sockets that support and enable
 * {@link #PROTOCOLS}, with the cipher suites the real provider enables by default.
 *
 * <p><b>What it shows and does not show.</b> The sockets only hold the lists that are set on them, so a check says
 * what a factory's whole {@code createSocket} leaves enabled, in either call shape. They cannot connect or
 * handshake, and nothing is shown about a real provider or a device.
 *
 * <p><b>Global state.</b> The provider is installed first in the JVM's list only inside
 * {@link #assertTurnsOldVersionsOff} and removed in its finally block. The default factory's static lists are
 * computed at its class initialisation, so the check initialises that class before it installs the provider.
 *
 * <p><b>Its name</b> contains "Test" on purpose: the coverage report reads the test classes too and leaves out only
 * names with "Test" in them ({@code jacocoFileFilter} in {@code app/build.gradle}).
 */
public final class OldVersionTestTlsProvider extends Provider {
    private static final long serialVersionUID = 1L;
    private static final String NAME = "U071OldVersionTls";

    /** Supported and enabled by default, as Conscrypt 2.5.2 has them. */
    private static final String[] PROTOCOLS = {"TLSv1", "TLSv1.1", "TLSv1.2", "TLSv1.3"};

    private OldVersionTestTlsProvider(final String[] suites) {
        super(NAME, 1.0, "test only");
        putService(new Service(this, "SSLContext", "TLS", Context.class.getName(), null, null) {
            @Override
            public Object newInstance(Object parameter) {
                return new Context(suites);
            }
        });
    }

    /**
     * Creates a socket through {@code factory} while the provider is installed, in the direct shape or layered
     * over a plain socket, and asserts that exactly TLS 1.2 and TLS 1.3 are enabled on it. The precondition, that
     * the provider's own default socket enables every version of {@link #PROTOCOLS}, is checked on the spot, so
     * the absence of the old ones can only be the factory's doing. The list the default factory works out for
     * such a socket is checked too, because its static list comes from the provider present when its class was
     * initialised, which may not know the old versions at all.
     */
    public static void assertTurnsOldVersionsOff(String label, TrustedSocketFactory factory, String host, boolean layered)
            throws Exception {
        Method listStep = DefaultTrustedSocketFactory.class.getDeclaredMethod("protocolsToEnable", SSLSocket.class);
        listStep.setAccessible(true);
        Class.forName(DefaultTrustedSocketFactory.class.getName());
        String[] suites;
        try (SSLSocket real = defaultSocket()) {
            suites = real.getEnabledCipherSuites();
        }

        Provider provider = new OldVersionTestTlsProvider(suites);
        Security.insertProviderAt(provider, 1);
        try (SSLSocket untouched = defaultSocket();
             Socket plain = layered ? new Socket() : null;
             SSLSocket created = (SSLSocket) factory.createSocket(plain, host, 993, null)) {
            assertWithMessage(label + ": precondition: a default socket of the test provider enables the old versions")
                    .that(Arrays.asList(untouched.getEnabledProtocols())).containsExactlyElementsIn(PROTOCOLS);
            assertWithMessage(label + ": precondition: the factory's socket comes from the test provider")
                    .that(created).isInstanceOf(ListSocket.class);
            assertWithMessage(label + ": enabled protocols where the provider enables TLS 1.0 and 1.1 by default")
                    .that(Arrays.asList(created.getEnabledProtocols())).containsExactly("TLSv1.2", "TLSv1.3");
            List<String> computed = Arrays.asList((String[]) listStep.invoke(null, untouched));
            assertWithMessage(label + ": the list the default factory works out for such a provider")
                    .that(computed).containsExactly("TLSv1.2", "TLSv1.3").inOrder();
        } finally {
            Security.removeProvider(NAME);
        }
    }

    private static SSLSocket defaultSocket() throws Exception {
        SSLContext context = SSLContext.getInstance("TLS");
        context.init(null, null, null);
        return (SSLSocket) context.getSocketFactory().createSocket();
    }

    private static final class Context extends SSLContextSpi {
        private final String[] suites;

        Context(String[] suites) {
            this.suites = suites;
        }

        @Override
        protected void engineInit(KeyManager[] keys, TrustManager[] trust, SecureRandom random) {
            // no handshake is ever made, so nothing is kept
        }

        @Override
        protected SSLSocketFactory engineGetSocketFactory() {
            return new ListSocketFactory(suites);
        }

        @Override
        protected SSLServerSocketFactory engineGetServerSocketFactory() {
            throw new UnsupportedOperationException();
        }

        @Override
        protected SSLEngine engineCreateSSLEngine() {
            throw new UnsupportedOperationException();
        }

        @Override
        protected SSLEngine engineCreateSSLEngine(String host, int port) {
            throw new UnsupportedOperationException();
        }

        @Override
        protected SSLSessionContext engineGetServerSessionContext() {
            throw new UnsupportedOperationException();
        }

        @Override
        protected SSLSessionContext engineGetClientSessionContext() {
            throw new UnsupportedOperationException();
        }
    }

    private static final class ListSocketFactory extends SSLSocketFactory {
        private final String[] suites;

        ListSocketFactory(String[] suites) {
            this.suites = suites;
        }

        @Override
        public Socket createSocket() {
            return new ListSocket(suites);
        }

        @Override
        public Socket createSocket(Socket socket, String host, int port, boolean autoClose) {
            return new ListSocket(suites);
        }

        @Override
        public String[] getDefaultCipherSuites() {
            return suites.clone();
        }

        @Override
        public String[] getSupportedCipherSuites() {
            return suites.clone();
        }

        @Override
        public Socket createSocket(String host, int port) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Socket createSocket(String host, int port, java.net.InetAddress local, int localPort) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Socket createSocket(java.net.InetAddress host, int port) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Socket createSocket(java.net.InetAddress host, int port, java.net.InetAddress local, int localPort) {
            throw new UnsupportedOperationException();
        }
    }

    /** Holds the enabled lists; never connected. */
    private static final class ListSocket extends SSLSocket {
        private final String[] supportedSuites;
        private String[] suites;
        private String[] protocols = PROTOCOLS.clone();

        ListSocket(String[] suites) {
            this.supportedSuites = suites.clone();
            this.suites = suites.clone();
        }

        @Override
        public String[] getSupportedCipherSuites() {
            return supportedSuites.clone();
        }

        @Override
        public String[] getEnabledCipherSuites() {
            return suites.clone();
        }

        @Override
        public void setEnabledCipherSuites(String[] enabled) {
            suites = enabled.clone();
        }

        @Override
        public String[] getSupportedProtocols() {
            return PROTOCOLS.clone();
        }

        @Override
        public String[] getEnabledProtocols() {
            return protocols.clone();
        }

        @Override
        public void setEnabledProtocols(String[] enabled) {
            protocols = enabled.clone();
        }

        @Override
        public void startHandshake() throws IOException {
            throw new IOException("test-only socket: no handshake");
        }

        @Override
        public SSLSession getSession() {
            throw new UnsupportedOperationException();
        }

        @Override
        public void addHandshakeCompletedListener(HandshakeCompletedListener listener) {
        }

        @Override
        public void removeHandshakeCompletedListener(HandshakeCompletedListener listener) {
        }

        @Override
        public void setUseClientMode(boolean mode) {
        }

        @Override
        public boolean getUseClientMode() {
            return true;
        }

        @Override
        public void setNeedClientAuth(boolean need) {
        }

        @Override
        public boolean getNeedClientAuth() {
            return false;
        }

        @Override
        public void setWantClientAuth(boolean want) {
        }

        @Override
        public boolean getWantClientAuth() {
            return false;
        }

        @Override
        public void setEnableSessionCreation(boolean flag) {
        }

        @Override
        public boolean getEnableSessionCreation() {
            return true;
        }
    }
}
```

### A8.4 The failure injections

Each takes one piece of the app's hardening out. They are run at the build on Robolectric 4.18.1, one at a time, by 4.M's
write-ahead form with `$E/tls-injection-log.md` (headings `### T-<id> APPLYING`), the pristine copies in `$WORK/pristine/`, and TR over
the classes `…ssl.DefaultTrustedSocketFactoryHandshakeTest`, `…HardeningTest`, `…JdkProviderTest` and
`…PinnedCertificateSocketFactoryCreateSocketTest` (59 cases). `KF` is
`k9mail-vendored/src/main/java/com/fsck/k9/mail/ssl/DefaultTrustedSocketFactory.java` (blob `2be4e4a21f6b0aa47cb9ad67d64270f6ba3ee8ca`),
`PF` is `app/src/main/java/com/zegoggles/smssync/mail/PinnedCertificateSocketFactory.java` (blob `1448bb7d3a9a4544fe1e4df0b526d83aa3befea3`).

| Id | Edit | Must fail | Handshake | Hardening | JDK provider | Pinned |
|----|------|-----------|-----------|-----------|--------------|--------|
| T-1 the floor removed for both factories (U-065's M-P1) | `KF`: `return enabled.toArray(new String[enabled.size()]);` → `return ordered;` | **18** | the 4 old-version cases | 4: `createSocket_enabledProtocols_…`, `createSocket_legacyProtocols_…`, `protocolsToEnable_…`, `hardenSocket_withNullLists_…` | 4 | 6: the 4 old-version cases and both `createSocket_…_appliesDefaultFactoryProtocolAndCipherHandling` |
| T-2 the pinned factory's protocols left as the provider has them (M-P2) | `PF`: `DefaultTrustedSocketFactory.hardenSocket(sslSocket);` → `String[] m = sslSocket.getEnabledProtocols(); DefaultTrustedSocketFactory.hardenSocket(sslSocket); sslSocket.setEnabledProtocols(m);` | **7** | none | none | 1: `pinnedAndDefaultFactories_…` | the same 6 |
| T-3 the pinned handling on the direct shape only (M-P7) | `PF`: that line and the `DefaultTrustedSocketFactory.setSniHost(` line each get `if (socket == null) ` in front | **8** | none | 1: `pinnedFactory_createSocket_enabledCipherSuites_…` | 2 | 5: the layered `createSocket_…` case and the 4 STARTTLS refusals |
| T-4 the default factory's hardening step removed | `KF`: in `createSocket`, the line `        hardenSocket(sslSocket);` is deleted | **17** | 8: the 4 old-version and the 4 pruned-suite cases | 3 | 4 | both `createSocket_…` cases |

Together they make each of the 12 changed cases fail at least once, by an assertion. A set that differs by one case is row D117.

**T-1 is also run twice at I7a, on 4.15.1:** as `T-1-before` on HEAD's tests and as `T-1-after` on the edited ones. `T-1-after` must give the
18 of the table. `T-1-before` must give exactly these **10**, and none of the eight old-version refusals:
- Hardening: `createSocket_enabledProtocols_areProviderSupportedTls12AndNewer_inRecordedOrder`,
  `createSocket_legacyProtocols_notEnabled_althoughProviderEnablesThemByDefault`,
  `protocolsToEnable_givenSupportedList_keepsOnlySupportedTls12AndNewer`,
  `hardenSocket_withNullLists_appliesTheAllowedSuitesAndTheProtocolFloorFromTheSocket`;
- JDK provider: `createSocket_enabledProtocols_areProviderSupportedTls12AndNewer_inRecordedOrder_jdkProvider`,
  `createSocket_legacyProtocols_notEnabledByFactory_whereJdkProviderSupportsThem`,
  `pinnedFactory_createSocket_enablesExactlyTls12AndTls13_bothShapes_jdkProvider`,
  `pinnedFactory_createSocket_implicit_setsDnsHostAsOnlyServerName_jdkProvider`;
- Pinned: `createSocket_implicit_appliesDefaultFactoryProtocolAndCipherHandling`,
  `createSocket_layered_appliesDefaultFactoryProtocolAndCipherHandling`.

### A8.5 The steps

**Order: the test change first, on Robolectric 4.15.1, in a commit of its own; then the raise.** That is possible: the edited tests
pass under both versions. So I7 itself changes no test file, and I7's checks on `app/src/test` stand as written.

**Session D2.** It starts with 4.R, whose checks find what session D left: `app/build.gradle` with E7.1, the verification file with 60
added entries, the log, and five untracked `I7-` files. These four are expected; anything else is D90.
0. **Set the stopped attempt aside.** `base I6` → `base-ok I6`, then:
   - **Restored:** `rs app/build.gradle gradle/verification-metadata.xml` → `rs-ok 2`, and nothing else. `git diff --quiet HEAD -- app/build.gradle gradle/verification-metadata.xml`
     → exit 0. The 60 entries go: they come from a pass with failing tests, and I7 writes them again.
   - **The five evidence files stay, renamed** with `mv -n`, each after `test ! -e` on the new name: `I7-writer.txt`, `I7-vm-proof.txt`, `I7-vm-added.txt`,
     `I7-cold-meta.txt`, `I7-probe.txt` become `I7-writer-attempt1.txt`, `I7-vm-proof-attempt1.txt`, `I7-vm-added-attempt1.txt`, `I7-cold-meta-attempt1.txt`,
     `I7-probe-attempt1.txt`. No step writes a name with `-attempt1`. They are committed with I7.
   - **The log is not restored and not rewritten.** The part "S2-I7: Robolectric 4.18.1", with "I7 STOPPED", stays as it is and is committed
     with I7a. New headings: "S2-I7a: TLS tests" and "S2-I7, second attempt (Amendment A8)".
   - **Raw logs in the work folder:** `keeplog` on `I7-writer.log`, `I7-probe.log`, `I7-vm-proof.log`, `I7-wp-cases.log` and `I7-probe-lines.log`
     (after 4.R's `net "$(lastrun)"`). The folder `i7-wp-xml` stays.
1. **I7a, on 4.15.1:**
   a. `git hash-object` of the five test files equals "before"; `$E/tls-injection-log.md` begun. **`T-1-before`**: the 10 cases of A8.4; restored.
   b. `a8.patch`; T6; the six blobs "after"; `git status --porcelain -- app/src/test` shows exactly these six;
      `git diff --stat HEAD -- app/src/main k9mail-vendored build.gradle app/build.gradle gradle` is empty.
   c. **G(7a)**, EV-T(7a) with the prefix `I7a`: `exit=0`; **881 tests, 0 failures, 0 errors, 2 skipped**; the case list and the totals equal I6's; the
      authoritative count (with `--untracked`) equals `C0`. No WP and no EV-B: neither a dependency nor the app changes.
   d. **Coverage against I6** (`cov-diff`, `inv_check.py bound`, both into `$E/I7a-checks.txt`): **no counter of an app class may change**, but for the
      known noise in `activity` (D39, 2.6). Test-only edits could change the counters of test classes the report counts, but none of the six
      files is counted: all have "Test" in their names, and so have the helper's nested classes.
   e. **Class inventory: `new 0`, `gone 0`.** `cov-diff` compares the classes of the report, which leaves the helper out. `inv_check.py inventory` also compares
      `kcl`, which reads the app's compiled Kotlin classes (`compileDebugKotlin`) and never a test class; it is not run here. **If the helper does appear
      as `NEW`, D39 and D40 stop:** exception (3) is for compiler-generated classes at I5 and I6 only, and none is made for a test class.
   f. **`T-1-after`**: the 18 cases of A8.4; restored; `git status --porcelain -- app/src/main k9mail-vendored` empty. Commit I7a.
2. **I7 from its step 1**, with `<p>` = I6 for everything (I7a has no EV-B): E7.1, VMP(7) with a new WP(7), ENF, G(7), and on. WP(7)
   should need no download: the libraries and the Android image arrived on 2026-12-23. Step 4 (TLS classes "unchanged") is read
   against I7a. The probe is run again; its lists are expected to equal `I7-probe-attempt1.txt`.
3. **After CK(7) and before the commit: T-1 to T-4** on 4.18.1. Every entry `restored` with its hash; `git status --porcelain -- app/src/main k9mail-vendored`
   empty. The runs overwrite `$R` and `app/build`; everything I7 compares has been copied by then.
4. The log records: both provider lists (AC-12 (d)), the supported suite that is gone (`SSL_RSA_WITH_3DES_EDE_CBC_SHA`, 25 to 24; not among the
   18 enabled by default), and the text for CR-014 below. Commit I7.

**Commits.**
- **I7a**, subject `U-071 S2-I7a: TLS tests independent of the provider's old protocol versions`: the six files of A8.3; LOG;
  `$W/evidence/I7a-{gates.txt,warnings.txt,junit-totals.txt,cases.txt,jacoco-packages.txt,jacoco-inventory.json,jacoco-classes.txt,coverage.txt,checks.txt,T-1-before-cases.txt,T-1-after-cases.txt}`;
  `$W/evidence/tls-injection-log.md` (19 files).
- **I7** as in 4.9, plus the five `-attempt1` files, `$W/evidence/tls-injection-log.md` and `$W/evidence/I7-{T-1,T-2,T-3,T-4}-cases.txt`.
- I14 step 7: (ii) 15 subjects; (iv) the six test files join the allowed set; (v) prints I7a's commit id and nothing else.

**Runs.** Session D made 8. D2: one VER; for I7a T-1 twice and G; six for I7 (WP, ENF, G, DEP twice, the probe); four injections: **14**. The
expected total goes from 87 to **97**, over ten sessions (section 7).

**Rows:** D116, D117 and the addition to D72 (section 6). **Risk:** R28 (9.3).

### A8.6 The readings, who confirms, and the hand-overs

**Accepted by ruling 148. For the story's notes, word for word:**
- **Scope Concern 4:** "Amendment A8 of the plan is the Solution Architect's amendment that Scope Concern 4 requires for a forced test edit; no
  test is skipped, and no assertion about the app's behaviour is removed or weakened."
- **AC-12 (c):** "'Pass unchanged' is read against commit I7a: the TLS test classes pass on Robolectric 4.18.1 exactly as I7a left them on
  Robolectric 4.15.1."
- **AC-12 (d):** "U-066's four exact-list tests (the cases named `…_enabledCipherSuites_areExactlyTheAllowedList_…`) are not edited at all, neither in
  I7a nor in I7, and pass on Robolectric 4.18.1 as U-066 wrote them."
- **AC-19:** "The count is unchanged: I7a adds, deletes and renames no test case; the new file `OldVersionTestTlsProvider.java` holds none."
- **AC-23:** "The rule that existing files under `app/src/test` stay unchanged has one exception, commit I7a: the five files `TlsTestFixtures.java`,
  `LoopbackTlsTestServer.java`, `DefaultTrustedSocketFactoryHandshakeTest.java`, `DefaultTrustedSocketFactoryHardeningTest.java` and
  `PinnedCertificateSocketFactoryCreateSocketTest.java`, and the new test helper `OldVersionTestTlsProvider.java`, each with the blob stated in A8.3 of the plan."

"Never edited to pass", in the test files' own descriptions, means an assertion on the app. None is changed; the injections show it.

**CR-014, applier check, in this order (ruling 148):**
1. **Before I7a is built:** the plan-review gate, a Solution Architect other than this plan's author, confirms it in A8's re-check, on the text below
   and the self-test (A8.8).
2. **After I7:** the story's security review confirms it again on the build's results, I7's gate on 4.18.1 and the injections.
3. **At the story's close-out, after I7's commit:** the note is written into the change record.

Text: "Confirmed against Robolectric 4.18.1 (Conscrypt 2.8.0), story U-071: the 18 cipher suites the provider
enables by default are unchanged, and U-066's exact-list tests pass unedited, so part H, checks 1, 2 and 4 stand. The provider no longer supports
TLS 1.0 and 1.1. The statement that a client with the provider's defaults completes a handshake at TLS 1.1 and 1.0 under the test
provider holds for Conscrypt 2.5.2 only. V1 is now shown on a test provider that has the two enabled, and by the alert protocol_version
to a server that selects them. The line numbers of the test traces have moved."

**QA:** the six injection sets (two at I7a, four at I7) against A8.4; the six blobs; that no assertion on the app was removed (A8.3's patch); AC-12 read as above.
**Security review:** that `OldVersionTestTlsProvider` cannot reach the app (it lies under `app/src/test` only) and removes itself; that the exact-list tests
are untouched; CR-014's applier check on the build's results.
**What no unit test shows any more (accepted by ruling 148, with a hand-over):** a real TLS 1.0 or 1.1 handshake, that is, that a client without
the hardening *would* complete one. Only a device or the old provider can show that: **H-14** in section 8.

### A8.7 The order, and the fall-back

**Ruled: I7a, then I7, then I8 onward.** The rest of this part is the fall-back if I7 stops again.

I8 to I13 do not have to wait for I7. I8 to I11 (Mockito, Truth, GreenMail, auto-service), I12 (JaCoCo) and I13 (CI) do not depend on Robolectric's version. With E7.1 and the
verification file restored, the tree is I6's, whose gate was green. **I14 must come after I7:** its complete pass, version table and
documents need the final set.

The fall-back order needs a ruling when it is used, since AC-24 fixes the sequence. The table assumes that nothing of D2 has been committed;
if I7a has, D2 there is I7 alone (10 + 1):

| Session | Increments | Runs | Condition |
|---------|------------|------|-----------|
| E | I8, I9, I10, I11 | 12 + 1 | `rs` as in step 0 first; `<p>` of I8 is I6 |
| F1 | I12, I13 | 6 + 1 | `<p>` of I12 is I11 |
| D2 | I7a, I7 | 13 + 1 | `<p>` of both is I12; the class inventory and the runtime classpath are compared with it |
| F2 | I14 | 6 + 1 | after I7; `<p>` is I7 (the writer log for `kwarn` too) |

One more session and one more VER: 98, plus the runs of the attempt that stopped. Cost: the provider change would then be met by Mockito 5.24.0 and JaCoCo 0.8.16 for the first time, which
A8's self-test did not cover.

### A8.8 Self-test (ruling 73)

Run outside Gradle and outside the repository, on the build's JDK (Oracle 25.0.5.1): HEAD's and the edited test sources and the two real factories,
compiled with JUnit, Truth, Mockito and Conscrypt from the Gradle cache (read only). **Stand-ins:** the Robolectric runner (installs the
providers in Robolectric's order), `RuntimeEnvironment`, `Log`, `TextUtils`, `Build` and one library method. Host names are checked by a small verifier.

| # | Case | Result |
|---|------|--------|
| 1 | The fixture's call, HEAD's text | 2.5.2: works. 2.8.0: the build's exact message. 2.8.0 with Conscrypt not installed: works. 2.8.0 on Temurin 21: works |
| 2 | Conscrypt's answer to the JDK's six built-in certificates | 2.5.2 verifies all; 2.8.0 refuses the two MD5withRSA ones and verifies the others |
| 3 | HEAD's tests, 60 cases | 2.5.2: 0 fail; 2.8.0: 36 fail, the numbers per class as in WP(7) |
| 4 | Only the fixture repaired, 2.8.0 | 10 fail (the 3, and 7 of the 8); in two further runs with a mutation that does not touch them, 6 and 4 of the 8 |
| 5 | The edited tests, 60 cases | 2.5.2: 0 fail; 2.8.0: 0 fail; 2.8.0 on Temurin 21: 0 fail |
| 6 | The two handshake classes six times more on each version | 204 and 204 cases, 0 fail |
| 7 | Eight mutations: T-1 to T-4, the floor off in the default factory only, the default handling on the direct shape only, the allow filter removed, the pinned step removed | The same failing sets on 2.5.2 and 2.8.0: 18, 7, 8, 17, 11, 10, 18, 14. Every case that HEAD's tests caught on 2.5.2 is still caught |
| 8 | Compiled as the build does (Android's JDK image, source 17, `-Werror -Xlint:unchecked`) | exit 0 |
| 9 | `a8.patch` on a scratch repository, with and without line-end conversion | applies; the five blobs as stated |
| 10 | T-1 on 2.5.2 with HEAD's tests and with the edited ones (`T-1-before`, `T-1-after`) | 10 and 18, the cases of A8.4 |
| 11 | The helper's compiled classes against `**/*Test*.*` | five class files, all with "Test" in the name |

Rows 5 to 9 and T-1 to T-4 were run again after the helper was renamed: the same sets, case by case. The other four mutations of row 7 were not.

**Not shown before the build:** the same under the real Robolectric runner and its class loader. G(7a) shows it first on 4.15.1, WP(7) on 4.18.1.

### A8.9 Ruling 148

1. Option (a), with the edits of A8.3 in a commit of their own (I7a) on Robolectric 4.15.1. (b) to (e) are declined.
2. The readings of A8.6 are accepted and go into the story's notes.
3. The loss named in A8.6 is accepted, with H-14.
4. CR-014's applier check: plan-review gate, then security review, then the note at the close-out (A8.6).
5. The order stays; A8.7's table is the fall-back.
6. T-1 also runs before the test edits, so that the build records the older gap and its closing.

## Amendment A9 (2026-12-23, before I14)

I1 to I13 with I7a are committed (`93413222`; HEAD `2527c26f`). I14 was walked through step by step: its edits applied to a copy of HEAD, its searches and
proofs run on HEAD, its comparisons read against the evidence of I0 and I12. The sections of committed increments and 4.M are unchanged.

### A9.1 What would have stopped falsely, or passed blindly

| Place in I14 | As planned | What the increments made of it | Change |
|--------------|-----------|--------------------------------|--------|
| Resume, `lastrun` | newest raw log | **blind** after an injection run: it does not know `T-….log` (O-54). Today it is right: `I13-ci-coverage.log` | pattern in 4.0 |
| Step 0 first | documents and gates only after the pass | a refusal would have left the whole increment undone | the pass is last, I14b |
| Step 0 d | "0 added is a good result" | **blind**: two files are known to be missing | exact expectation, D119 |
| Step 2, CMP against I0 | read as "equal but for what was accepted" | nothing listed the lines | the I0 lines must be those of I12 |
| Step 2, coverage | "compared with I0" could be read as equality | `activity` alternates between 188 and 198 | the bound of ruling 142 is named |
| Step 2, CMX `inventory` | "accepted" gives exit 0 | **blind** for a class of the compiler's pattern (O-50) | `new 0` required, and the next row |
| Step 2, inventory against I0 (AC-20 (d)) | no command | **blind**: 20 more classes than at I0 | `final_check.py inventory`, D118 |
| Step 2, CMX `kwarn` | reads the complete pass's log | **false stop**: no such log if the pass comes later or is waived (O-51) | moved to I14b h |
| the same | new warnings listed | **blind**: no search for `coroutineContext` (O-52) | search in I14b h, with its control |
| Mockito's warning | gate log, 0 hits | **blind**: the text is in four test reports | `final_check.py mockito` with a control |
| Step 5, sweep | six known hits | **false stop**: I7a's helper names Robolectric 4.15.1 (`:34`) | listed with its disposition |
| Step 7 (ii) | 15 subjects | **false stop**: I14's own commit does not exist yet, so 14 | 14 here, 15 and 16 later |
| Step 8, hygiene scan | one call, no exit code read | **blind**: 518 file names are refused ("Argument list too long"), and the empty output has no hit | batches, exit code, count of files |

**Checked and right as planned:** every E14 edit matches HEAD exactly once; numstat `9 9`, `8 8`, `3 3`, and every changed line holds `//`; AC-22 (a) gives `1`, `4`, `14`, `5`; the
pre-release, `SNAPSHOT` and `org.gradle.java.home` searches; step 7 (iii) to (ix), with exactly I7a's commit under (v) and its six files at the blobs of A8.3; the count
881; the end proof; the totals and case list against I0; the twelve tool blobs. **Nothing in I14 reads branches:** the tools count lines, and a line counts as covered
as long as any of its instructions ran. So `WorkerLogsKt`'s 5 of 8 branches (7 before I12) change nothing.

### A9.2 The class inventory: what is compared with what

| Check | Against | Must show |
|-------|---------|-----------|
| `cov-diff`, `inv_check.py inventory` (CMP, CMX) | I12 | no class new, none gone (ruling 154: from I13 on I12's 452) |
| `final_check.py inventory` | I0 | 20 more, each with its ruling; none gone; the same 331 classes with a line counter; the same line total in each |
| `jacoco-inventory.json`, `jacoco-classes.txt` against I0 (CMP) | I0 | differ; recorded, as at I12 |
| D39 (3), D40, D79 | their own increments | not used at I14; D118 is |

### A9.3 Readings for the story's note

- **AC-14:** "'The JaCoCo class inventory equals the I11 inventory' is read as ruling 154 states it: the 331 classes that carry a line counter are the same, and the
  15 classes listed in addition are compiler-generated (synthetic), carry no counter and were in the build before."
- **AC-20 (b):** "At the end of the story the inventory and the coverage are compared with I12, the last increment that changed the build; for the package `activity` the
  comparison with I0 uses the bound of ruling 142 (not more than ten covered lines below I0's 198), not equality."
- **AC-20 (d):** "Against I0 the report lists 20 more classes and none fewer: five that the Kotlin 2.4.21 compiler generates (ruling 140) and 15 that JaCoCo 0.8.16
  no longer leaves out (ruling 154). They are the classes the toolchain itself explains; none has a line counter. `I14-checks.txt` names each with its ruling."
- **AC-16 (c):** "One hit is expected beyond the list of the criterion: `OldVersionTestTlsProvider.java:34`, the test helper of commit I7a, which says up to which
  Robolectric version the older provider was in use."
- **AC-17 (b), replacing the last part of the A6 note (needs A9-R1):** "The one complete writer pass with `--refresh-dependencies` runs after the I14 commit and is committed
  as I14b, with the full gates run again on its result."
- **AC-24 (needs A9-R1):** "I14 consists of two commits, I14 (documents, final gates and checks) and I14b (the complete verification pass), as I7 consists of I7a and I7."

AC-12 (c) and (d), AC-19 and AC-23 stay as the A8 note reads them.

### A9.4 Texts for the final documents (I14 step 8)

**`compatibility-record.md`, column "symptom seen":**

| Gap | Text |
|-----|------|
| G1 | None. No AGP-originated error at I3 to I13. Gradle's only deprecations are the `propName = value` assignments of the build files (debt) |
| G2 | No error of the Kotlin plugin; F2 not triggered. Two side effects of Kotlin 2.4.21: with `--warning-mode all` the compiler's warnings appear in another form and incompletely (ruling 141), and five generated classes are new (ruling 140) |
| G3 | None. The KSP file list equals I0's 116 files at every increment |
| G4 | The Hilt tasks, the ASM transform and the Hilt tests pass. The generated component is no longer in its `fastInit` form, in debug and release alike; cause not established; start time not measured (IC-4) |
| G5 | None. The new R8 lists nine more seeds, abstract methods of WorkManager classes (ruling 130) |
| G6 | None: no `--add-opens` flag is needed at SDK 24, 29 and 35. The provider that Robolectric 4.18.1 brings (Conscrypt 2.8.0) no longer supports TLS 1.0 and 1.1; the tests were repaired first (I7a) |

**The same file, closing statement of section 5:** "F1 to F5: not triggered. Evidence: `I<k>-warnings.txt`, and from I6 on `I<k>-kotlin-warnings.txt`. The first attempt at I7 stopped on the TLS
tests; F5 was considered and declined (ruling 148), because its trigger was not met."

**Log, final lists:**
- **Debts:** (1) 31 compiler warnings in a full build (2 in the app's debug and 2 in its release build, both `startActivityForResult`; 27 in the unit tests); (2) Gradle's
  `propName = value` deprecations; (3) Mockito's self-attach warning, in four test reports, at least since Mockito 5.18.0, not visible in the gate log (H-15); (4) lint.
- **Lint (AC-18 (e), ruling 134, row D113):** "33 errors, 18 filtered by the baseline, as at the start. Against I0: `ObsoleteLintCustomCheck` 0 to 1 (new, accepted by ruling 134), `UseKtx` 2 to
  1; every other rule id and count is equal. `app/lint.xml` and `app/lint-baseline.xml` are unchanged. Follow-up: U-072." I14b's pass gives the last figures.
- **CI (IC-3, IC-6):** 10.3's text with its limits. No sentence says that CI has run.
- **TLS:** the provider table of the I7 entry is the final statement: protocols TLS 1.0 to 1.3 before, 1.2 and 1.3 after; 25 supported suites before, 24 after; the 18
  enabled ones equal. H-14. CR-014's note is written at the close-out by the orchestrator's agent, with the text of the log's I7 entry (O-53), not A8.6's sentence.
- **Verification file:** 993 components and 1,814 artifacts after I14; 995 and 1,816 expected after I14b.
- **Left open for others:** "IC-4 has not run: it is the orchestrator's launch check after the last commit (I15). It records the start time as a figure, not as a criterion, because the
  generated component changed its form (R27). IC-5: the orchestrator's. IC-6: not reached. Nothing here claims that the build was started on a device." By AC-24 I15 is evidence only and
  makes no commit of the developer's; the hand-off names the last commit id and the APK's SHA-256 for it.

### A9.5 Can I14 be finished without the complete pass?

Yes, all of it but one point; the end of I14b says which. The pass needs three things: 2026-12-23T15:08:35Z has passed, the brief names it, and `wpfgo` says yes. On the real log today
`wpfgo` finds the last contact (03:08:35Z), and refuses for want of a brief line.

### A9.6 Self-test (ruling 73)

| # | Case | Result |
|---|------|--------|
| 1 | E14.1 to E14.15 and the searches of steps 1, 5, 6 on a copy of HEAD | as in A9.1; one sweep hit more than planned |
| 2 | Step 7, step 4 and the resume checks on HEAD (read only) | as in A9.1; 14 subjects |
| 3 | `inventory`, I0 against I12 | 5 and 15 `ACCEPTED`, 432 to 452, 331 to 331, exit 0 |
| 4 | the same with one change: a new class with a counter; a new one without; a ruled class that gets a counter; an I0 class and a ruled class gone; a changed line total | exit 1 each, with the name |
| 5 | `mockito` on a real run's 94 reports; on one with the text; on one without, with the control; without, no control; an empty folder | 4 files, exit 0; 1, exit 0; 0, exit 0; `BLIND`, exit 1; exit 1 |
| 6 | `added` on HEAD's file with constructed additions: both gaps; one; both and a `.pom`; both and a `.jar`; a changed checksum; nothing | exit 0; 1; 0 with `ATTRIBUTE`; 1; 1; 1 |
| 7 | `vm_proof.py` and `cold_meta.py` on "both gaps" | the numbers of I14b d; `missing=0` |
| 8 | `lastrun`, old and new, on the work folder's log names and times: today; as they were after session D2 | both `I13-ci-coverage.log`; old `I7-probe.log`, new `T-4.log` |
| 9 | `wpfgo` and `quiet12` on the real log | refused without a brief line; not yet at 15:08:34Z, ok at 15:08:35Z |
| 10 | The scan of step 8 on the committed files: one call; batches | refused by the system; 518 files, 518 `OK`, exit 0 |
| 11 | The I0 lines of the comparison, I11 against I12 | equal, exit 0 |
| 12 | `coroutineContext` in `I12-kotlin-warnings.txt`; the same file with one such line added | 0 beside 31 warnings; 1 |

**Not run:** I14 itself, and the pass. That the pass adds exactly two files is derived from `cold_meta.py`, which knows only gaps it can read from cached POMs.

### A9.7 To be ruled

- **A9-R1:** I14 as two commits, with the readings of AC-17 (b) and AC-24. It costs one more full gate. Without it: one commit at the very end, and a refused pass leaves the finished
  documents uncommitted.
- **A9-R2:** the owner of H-15. Proposed: U-073, as H-7 has it.

## Amendment A10 (2026-12-23, before I14b; ruling 158)

I14 is committed (`d39a5592`). Four coverage notes in `app/build.gradle` state a premise that this story's upgrade made false; ruling 158 puts them under
AC-16 (b). They are corrected by comments only, in a commit of their own, **I14-fix**, before I14b.

### A10.1 The facts

| Statement | Source |
|-----------|--------|
| At U-060 (AGP 9, first release) the unit-test manifest held none of the app's components, and three class-declaration lines were no longer run: `BackupBroadcastReceiver.java:38`, `PackageReplacedReceiver.java:15`, `MmsReceiver.java:7`. `receiver` 31 to 29 of 58, `compat` 17 to 16 of 73 | `sprint-017/U-060/implementation-log.md:185-186` |
| `receiver` 29 to 39 of 58: **the new test** `BackupBroadcastReceiverTest` of U-068, not the manifest | `sprint-024/U-068/implementation-log.md:50`, `:70` |
| `compat` 16 of 73 to 18 of 71: U-068 again (branches below API 24 removed, two lines more covered) | the same, `:122`, `:152` |
| At this story's start: `compat` 18/71, `receiver` 39/58 | `evidence/I0-coverage.txt` |
| At I3 (AGP 9.5.2), and not at I2: `MmsReceiver.java:7` and `PackageReplacedReceiver.java:15` run again; `compat` 19/71, `receiver` 40/58 | `evidence/I3-compare.txt:54-57`, `I2-coverage.txt`, `I3-coverage.txt` |
| Since I3's build the unit-test manifest holds the app's six receivers | `evidence/I3-unit-test-manifest.txt` |
| Now: `compat` 19/71 (0.2676, floor 0.20, 4 to spare), `receiver` 40/58 (0.6897, floor 0.50, 11 to spare) | `evidence/I14-coverage.txt` |

**Not established:** that the manifest is the reason for the two lines at I3. It is inferred (ruling 131): I2's manifest was gone and was not compared.

**Every comment of both build files was read again for premises, not for version strings.** No fifth place was found that this upgrade made false. Left as they are:
notes that are dated measurements (rule 4's "Kotlin 2.3 code generation", rule 9's "2/29", now 3/29 since I4), and three that were untrue before this story, listed in H-16.
That AGP 9.5 still refuses `proguard-android.txt` (the note above `minifyEnabled`) was not checked again.

### A10.2 The edit

`app/build.gradle` only; comments and trailing comments only; no floor, no `TODO` and no other line. Blob `5ec57e1554f6bc7bef52d196993fd1b4f17521f6` before,
`38384de434ed5958e4ac6425f44134cd1106d205` after; numstat `12	9`. E14.16 (`:470-471`), E14.17 (`:478`), E14.18 (`:523-527`), E14.19 (`:534`):
```diff
@@ -470,2 +470,3 @@
-        // U-060 re-measured: 21.9% (16/73) - MmsReceiver's class-declaration line is no longer executed because
-        // AGP 9 gives Robolectric a unit-test manifest without the app's components (see receiver rule below).
+        // U-060 measured 21.9% (16/73): MmsReceiver's class-declaration line was not executed, because Robolectric then got
+        // a unit-test manifest without the app's components (see receiver rule below). U-068 brought 18/71.
+        // U-071 measured 26.8% (19/71), 4 lines to spare: that line runs again since AGP 9.5.2 (see receiver rule below).
@@ -478 +479 @@
-                minimum = 0.20 // MEASURED 23.3%; U-060: 21.9% (16/73) — TODO: raise to 70%
+                minimum = 0.20 // MEASURED 23.3%; U-060: 21.9% (16/73); U-071: 26.8% (19/71) — TODO: raise to 70%
@@ -523,5 +524,7 @@
-        // U-060 re-measured: exactly 50.0% (29/58) = ZERO HEADROOM against the 0.50 floor. Cause (not JaCoCo counting):
-        // AGP 9 gives Robolectric the processDebugUnitTestManifest manifest, which has none of the app's components, so
-        // Robolectric no longer instantiates manifest receivers at test setup and the class-declaration lines of
-        // BackupBroadcastReceiver (:38) and PackageReplacedReceiver (:15) (and compat/MmsReceiver :7) are uncovered.
-        // Follow-up: add a BackupBroadcastReceiver test (also covers the opt-in gate) and/or fix the unit-test manifest.
+        // U-060 measured exactly 50.0% (29/58), no line to spare. Cause (not JaCoCo counting): the AGP 9 release of that
+        // story gave Robolectric a processDebugUnitTestManifest manifest without the app's components, so Robolectric did not
+        // instantiate manifest receivers at test setup, and the class-declaration lines of BackupBroadcastReceiver (:38),
+        // PackageReplacedReceiver (:15) and compat/MmsReceiver (:7) were uncovered.
+        // U-068 added BackupBroadcastReceiverTest (also covers the opt-in gate): 67.2% (39/58).
+        // U-071 measured 69.0% (40/58), 11 lines to spare: with AGP 9.5.2 that manifest holds the app's six receivers, and the
+        // lines of PackageReplacedReceiver and MmsReceiver run again (that the manifest is the reason is inferred).
@@ -534 +537 @@
-                minimum = 0.50 // MEASURED 53.4%; U-060: 50.0% (29/58), zero headroom — TODO: raise to 70%
+                minimum = 0.50 // MEASURED 53.4%; U-060: 50.0% (29/58); U-071: 69.0% (40/58) — TODO: raise to 70%
```

### A10.3 I14-fix, step by step (**replaced by A11.3**, 2026-12-23; not to be followed)

In the session of I14b, before its step a, or in one of its own; it needs neither the network nor 15:08:35Z.
1. 4.R; `net "$(lastrun)"` (`I14-deps-test.log`); `git hash-object app/build.gradle` equals "before".
2. The four edits with the Edit tool; the blob equals "after".
3. **Proof that only comments changed**, into `$E/I14-fix-checks.txt` (the script goes into `$WORK/strip.py`, run from the repository root):
   ```python
   import re, subprocess, sys
   strip = lambda t: [l.rstrip() for l in re.sub(r'''("(?:\\.|[^"\\\n])*"|'(?:\\.|[^'\\\n])*')|//[^\n]*''', lambda m: m[1] or '', t.replace('\r\n', '\n')).split('\n') if l.strip()]
   old = subprocess.run(['git', 'show', 'HEAD:app/build.gradle'], capture_output=True).stdout.decode('utf-8'); new = open('app/build.gradle', encoding='utf-8').read()
   a, b = strip(old), strip(new); print(f'code-lines {len(a)} {len(b)} equal-without-comments={a == b} text-changed={old != new}'); sys.exit(0 if a == b and old != new else 1)
   ```
   → `code-lines 330 330 equal-without-comments=True text-changed=True`, exit 0; `git diff --numstat HEAD -- app/build.gradle` → `12	9`; `git status --porcelain -- app k9mail-vendored build.gradle gradle` shows
   `app/build.gradle` alone; `cov_floors.py app/build.gradle $WORK/I14-jacoco.xml` equals `I14-coverage.txt` (18 rules).
4. **One short run:** `./gradlew --console=plain :app:jacocoTestCoverageVerification > $WORK/logs/I14-fix-ci-coverage.log 2>&1; echo "exit=$?" >> …` → `exit=0`, `net=ok`; sanitised with **G** to
   `$E/I14-fix-gate.txt`. It is the CI workflow's second command (12 s at I13). Gradle reads the changed script and the task that holds the changed rules; the tests may be
   up to date.
5. Log entry; the commit by CM's steps (names with `I14-fix`): `U-071 S2-I14 fix: coverage notes state what is true since AGP 9.5.2` (row D91's form); files: `app/build.gradle`; LOG;
   `$W/evidence/I14-fix-checks.txt`; `$W/evidence/I14-fix-gate.txt` (4 files).

A check that does not match: `rs app/build.gradle`, stop and report (D89).

**What proves this commit:** steps 3 and 4. The code is I14's, line for line, and G(14) proved that code. It does not depend on I14b: if the pass is refused, the commit
stands. If the pass runs, G(14b) runs the full gate on it again.

### A10.4 Consequences

- **Commits: 17, not 16.** 15 are on the branch today (I1 to I13, I7a, I14), I14-fix is the 16th, I14b the 17th. I14b step i therefore expects **16** subjects, the hand-off list
  after it 17.
- **I14b runs on the clean tree of I14-fix.** `LAST` in 4.R is its commit. IC-4's "last commit" stays I14b.
- **Step 7 (vii) in I14b step i would stop falsely:** it lists every changed line that begins with `minimum`, so it now prints four. Expected there: exactly the four lines of E14.17 and E14.19,
  and with the comments cut off
  `git diff $START -- app/build.gradle | grep -E '^[-+] *(minimum|limit|value|includes|excludes)' | sed -E 's#^[-+] *##; s# *//.*##' | LC_ALL=C sort | uniq -c`
  → `2 minimum = 0.20` and `2 minimum = 0.50`, nothing else: each value on both sides.
- **Nothing else changes:** `final_check.py` names no commit and no blob of a build file; AC-22's searches, the sweep and the list of allowed files give the same. The rules of `app/build.gradle`
  from `:478` on move by one line, from `:534` on by three.
- **AC-24, for the story's note** (in place of the A9 sentence): "I14 consists of three commits: I14 (documents, final gates and checks), I14 fix (four coverage notes, comments only, ruling 158) and I14b
  (the complete verification pass)."
- **AC-20 (a), for the story's note:** "No floor is changed. The diff shows two `minimum` lines (0.20 and 0.50) because their trailing comments were corrected; the values are the same on both sides."
- **AC-16 (b), for the story's note:** "Besides the comments the plan named, the notes on `compat` and `receiver` in the JaCoCo rules are corrected (ruling 158): what U-060 measured is kept as history, and what is
  true since AGP 9.5.2 is stated with its figures."
- **Runs:** 96 made. To come: a resume VER, the short run of I14-fix, three of I14b: **101** expected over twelve sessions; one VER and one session more if I14-fix and I14b are apart.

### A10.5 Self-test (ruling 73), on a copy of HEAD's file

| # | Case | Result |
|---|------|--------|
| 1 | The four old texts | once each |
| 2 | Blob after; numstat; the comparison without comments | `38384de4…`; `12 9`; 330 and 330 lines, equal, exit 0 |
| 3 | The same comparison with a floor changed to 0.19; with a line of new text left without its `//` | not equal, exit 1, twice |
| 4 | Step 7 (vii) against `<start>`, as planned and as changed | four lines where none was expected; `2 minimum = 0.20`, `2 minimum = 0.50` |
| 5 | The AC-16 sweep and the pre-release search on the new file | no hit; the four known lines |
| 6 | `cov_floors.py` with the new file and I14's report | equal to `I14-coverage.txt` |

**Not run:** the short Gradle run.

## Amendment A11 (2026-12-23, after the reviews, before the fix commit)

The code review (R-1 to R-12) and the security review (SR-1 to SR-11) are in. Ruling 160: comments in the test files that this story's own change (Amendment A8) made untrue are
corrected in I14-fix too; AC-23's exception gains these comment-only edits by blob. A11 extends I14-fix, **replaces A10.3**, and corrects hand-overs. A10.2's four edits
stand. I0 to I14 and 4.M are untouched.

**A11, correction 1 (2026-12-23, after the plan-review re-check: B-15, O-62 to O-66).** The first walk covered seven files and missed two comments. Ruling 160 is extended: a comment in **any** test file whose
premise this story made false is corrected in the fix commit, comment-only, by blob. All test and main sources are now searched (A11.9). C9 to C11 are new; the patch, blobs, file list, subject and sentences below are the corrected ones.

### A11.1 The test comments: eleven edits in six files

| Edit | File (line at HEAD) | Why | Finding |
|------|---------------------|-----|---------|
| C1 | `DefaultTrustedSocketFactoryHandshakeTest.java:127` | The class also installs the test provider JVM-wide for a moment | R-4 |
| C2 | the same, `:320-322` | "the same handshake completes" cannot happen since I7a | R-3 |
| C3 | `PinnedCertificateSocketFactoryCreateSocketTest.java:124` | "None is changed": as C1; here six tests do it | R-4 |
| C4 | the same, `:274` | as C2 | R-3 |
| C5 | `DefaultTrustedSocketFactoryJdkProviderTest.java:53-55` | Conscrypt 2.8.0 supports neither TLS 1.0 nor 1.1. **A seventh test file, comment-only** | R-5 |
| C6 | `OldVersionTestTlsProvider.java:73` | The last assertion looks redundant and is not | R-10, SR-6 |
| C7, C8 | `LoopbackTlsTestServer.java:38-39`, `:245-246` | Two places list the outcomes of `awaitOutcome()` without `ALERT:<number>`, which I7a added | found in the walk |
| C9, C10 | the same, `:30`, `:56` | "in both modes, wraps", "always wraps": `startSelecting` (I7a) wraps nothing | B-15 (a) |
| C11 | `EnrollmentDialogThemeTest.java:116-117` | "the AGP 9 unit-test manifest declares no app components and no application theme": since I3 it holds the six receivers. **The eighth test file, comment-only** | B-15 (b) |

**What the evidence shows for C11:** `I3-unit-test-manifest.txt` counts the six receivers, one each. It says nothing about activities or an application theme, and no other evidence file does; so the new text claims nothing about the
manifest's contents. The sentence that stays is true by the code: `ThemeActivity.onCreate()` calls `setTheme(new Preferences(this).getAppTheme())`, and `HostActivity` is a class of the test, named in no manifest of the sources.

**The first walk** went through the six files of I7a and the JDK-provider class; what was searched since then, and how, is in A11.9. Checked and true: "18 default suites" holds (measured: 18 with Conscrypt 2.5.2 and with 2.8.0); "keys
sandboxes on looper mode but not on Conscrypt mode" holds for 4.18.1 as far as the names in its `SandboxManager` classes show, and `:60` keeps its version (Scope Concern 4).
`DefaultTrustedSocketFactoryHardeningTest.java` and `TlsTestFixtures.java` keep their blobs.

`a11.patch` (written into `$WORK/` with the Write tool, then `git apply --check $WORK/a11.patch && git apply $WORK/a11.patch`):
```diff
diff --git a/app/src/test/java/com/zegoggles/smssync/activity/fragments/EnrollmentDialogThemeTest.java b/app/src/test/java/com/zegoggles/smssync/activity/fragments/EnrollmentDialogThemeTest.java
index 7255151..e95edf8 100644
--- a/app/src/test/java/com/zegoggles/smssync/activity/fragments/EnrollmentDialogThemeTest.java
+++ b/app/src/test/java/com/zegoggles/smssync/activity/fragments/EnrollmentDialogThemeTest.java
@@ -115,4 +115,3 @@ public class EnrollmentDialogThemeTest {
         // The AppCompat theme comes from ThemeActivity.onCreate(), which calls
-        // setTheme(new Preferences(this).getAppTheme()), not from the manifest: the AGP 9
-        // unit-test manifest declares no app components and no application theme.
+        // setTheme(new Preferences(this).getAppTheme()), not from the manifest.
         HostActivity activity = Robolectric.buildActivity(HostActivity.class).create().get();
diff --git a/app/src/test/java/com/zegoggles/smssync/mail/PinnedCertificateSocketFactoryCreateSocketTest.java b/app/src/test/java/com/zegoggles/smssync/mail/PinnedCertificateSocketFactoryCreateSocketTest.java
index 2b205a8..1cea4c5 100644
--- a/app/src/test/java/com/zegoggles/smssync/mail/PinnedCertificateSocketFactoryCreateSocketTest.java
+++ b/app/src/test/java/com/zegoggles/smssync/mail/PinnedCertificateSocketFactoryCreateSocketTest.java
@@ -123,3 +123,5 @@ import static org.junit.Assert.fail;
  *
- * <p><b>Global state.</b> None is changed. The pinned factory builds its own trust manager, so the vendored
+ * <p><b>Global state.</b> In both AC-18 tests and the four old-version refusal tests
+ * {@link OldVersionTestTlsProvider} is the JVM's first security provider for a moment; it is removed in a finally
+ * block. Nothing else is changed. The pinned factory builds its own trust manager, so the vendored
  * default trust manager is neither read nor replaced here, and no host-name verifier is installed. The
@@ -273,3 +275,7 @@ public class PinnedCertificateSocketFactoryCreateSocketTest {
 
-    /** U-065 AC-8 (b), implicit TLS, TLS 1.1. Control: M-P1/M-P8 and M-P2 make it complete. */
+    /**
+     * U-065 AC-8 (b), implicit TLS, TLS 1.1. A removed floor (M-P1/M-P8) or pinned protocol handling (M-P2) is noticed
+     * by the check on the enabled lists, which runs first. The handshake cannot show it: since U-071 this server never
+     * completes one, and under Conscrypt 2.8.0 the alert protocol_version is the provider's own.
+     */
     @Test
diff --git a/app/src/test/java/com/zegoggles/smssync/mail/ssl/DefaultTrustedSocketFactoryHandshakeTest.java b/app/src/test/java/com/zegoggles/smssync/mail/ssl/DefaultTrustedSocketFactoryHandshakeTest.java
index a2f2662..74e2599 100644
--- a/app/src/test/java/com/zegoggles/smssync/mail/ssl/DefaultTrustedSocketFactoryHandshakeTest.java
+++ b/app/src/test/java/com/zegoggles/smssync/mail/ssl/DefaultTrustedSocketFactoryHandshakeTest.java
@@ -126,3 +126,5 @@ import static org.junit.Assert.fail;
  *
- * <p><b>Global state.</b> The only JVM-wide state this class touches is the private static default trust
+ * <p><b>Global state.</b> This class touches two pieces of JVM-wide state. In the four old-version refusal tests
+ * {@link OldVersionTestTlsProvider} is the JVM's first security provider for a moment; it is removed in a finally
+ * block before the test's server starts. The other piece is the private static default trust
  * manager of the vendored {@code TrustManagerFactory}. The before-method replaces it with a validating
@@ -319,5 +321,6 @@ public class DefaultTrustedSocketFactoryHandshakeTest {
     /**
-     * U-065 AC-8 (b), implicit TLS: against a server limited to TLS 1.1 the client's handshake throws an
-     * SSLException that is not a certificate rejection, and the server does not report OK. Control: with
-     * the floor removed (M-P1/M-P8) the same handshake completes (U-065 probe and mutation log).
+     * U-065 AC-8 (b), implicit TLS: against a server that selects TLS 1.1 the client's handshake throws an
+     * SSLException that is not a certificate rejection, and answers with the alert protocol_version. A removed floor
+     * (M-P1/M-P8) is noticed by the check on the enabled lists, which runs first. The handshake cannot show it: since
+     * U-071 this server never completes one, and under Conscrypt 2.8.0 the alert is the provider's own.
      */
diff --git a/app/src/test/java/com/zegoggles/smssync/mail/ssl/DefaultTrustedSocketFactoryJdkProviderTest.java b/app/src/test/java/com/zegoggles/smssync/mail/ssl/DefaultTrustedSocketFactoryJdkProviderTest.java
index f120808..5b578be 100644
--- a/app/src/test/java/com/zegoggles/smssync/mail/ssl/DefaultTrustedSocketFactoryJdkProviderTest.java
+++ b/app/src/test/java/com/zegoggles/smssync/mail/ssl/DefaultTrustedSocketFactoryJdkProviderTest.java
@@ -52,5 +52,7 @@ import static org.robolectric.annotation.LooperMode.Mode.LEGACY;
  * protocols equal its enabled protocols (so building the factory's protocol list from the
- * supported list instead of the enabled list changes nothing). TLS 1.0 and 1.1 are enabled by the
- * provider itself (so the factory's own part in enabling them cannot be told from the provider's).
- * The JDK provider reports the server names, lists SSLv3, TLS 1.0 and TLS 1.1 as supported but
+ * supported list instead of the enabled list changes nothing). TLS 1.0 and 1.1: until U-071 the
+ * provider (Conscrypt 2.5.2) enabled them itself (so the factory's own part in enabling them could not
+ * be told from the provider's); since then (Conscrypt 2.8.0, with Robolectric 4.18.1) it supports
+ * neither, so nothing about them can be seen there. The class is still needed:
+ * the JDK provider reports the server names, lists SSLv3, TLS 1.0 and TLS 1.1 as supported but
  * leaves the latter two off by default, so all three are observable. The product owner decided on
diff --git a/app/src/test/java/com/zegoggles/smssync/mail/ssl/LoopbackTlsTestServer.java b/app/src/test/java/com/zegoggles/smssync/mail/ssl/LoopbackTlsTestServer.java
index f1b24b0..5e42cb9 100644
--- a/app/src/test/java/com/zegoggles/smssync/mail/ssl/LoopbackTlsTestServer.java
+++ b/app/src/test/java/com/zegoggles/smssync/mail/ssl/LoopbackTlsTestServer.java
@@ -29,3 +29,4 @@ import javax.net.ssl.SSLSocket;
  * It binds a plain listening socket on the loopback address (port 0, backlog 1), accepts one connection,
- * and then, in both modes, wraps the accepted plain socket in a server-side TLS socket and handshakes:
+ * and then, in both modes of the {@code start} methods, wraps the accepted plain socket in a server-side TLS
+ * socket and handshakes ({@link #startSelecting} does not, see below):
  * <ul>
@@ -38,3 +39,4 @@ import javax.net.ssl.SSLSocket;
  * throws: {@link #awaitOutcome()} returns {@code OK} or {@code FAILED:} followed by the exception class
- * name, or {@code TIMEOUT} if the task did not finish within {@link #TIMEOUT_MILLIS}.
+ * name, or {@code TIMEOUT} if the task did not finish within {@link #TIMEOUT_MILLIS}; after
+ * {@link #startSelecting} it returns {@code ALERT:} followed by the alert's number instead of {@code OK}.
  *
@@ -55,3 +57,3 @@ import javax.net.ssl.SSLSocket;
  *
- * <p><b>Why it always wraps a plain socket.</b> The server always wraps an accepted plain socket and passes
+ * <p><b>Why {@code start} wraps a plain socket.</b> Its server always wraps an accepted plain socket and passes
  * the loopback address string as the peer host, because Conscrypt's server engine otherwise reflects into
@@ -245,3 +247,4 @@ public final class LoopbackTlsTestServer implements AutoCloseable {
      * {@code FAILED:<exception class>}, or {@code TIMEOUT} if the task did not finish in time, or
-     * {@code INTERRUPTED}. The value is meant to be asserted on, so a timeout is a visible failure.
+     * {@code INTERRUPTED}; after {@link #startSelecting}, {@code ALERT:<number>} instead of {@code OK}. The value
+     * is meant to be asserted on, so a timeout is a visible failure.
      */
diff --git a/app/src/test/java/com/zegoggles/smssync/mail/ssl/OldVersionTestTlsProvider.java b/app/src/test/java/com/zegoggles/smssync/mail/ssl/OldVersionTestTlsProvider.java
index 76a23e4..9622e23 100644
--- a/app/src/test/java/com/zegoggles/smssync/mail/ssl/OldVersionTestTlsProvider.java
+++ b/app/src/test/java/com/zegoggles/smssync/mail/ssl/OldVersionTestTlsProvider.java
@@ -72,3 +72,5 @@ public final class OldVersionTestTlsProvider extends Provider {
      * such a socket is checked too, because its static list comes from the provider present when its class was
-     * initialised, which may not know the old versions at all.
+     * initialised, which may not know the old versions at all. That last check must not be dropped as redundant:
+     * under Conscrypt 2.8.0 the static list holds no old version even with the TLS 1.2 floor removed, so it is the
+     * only check here that notices a removed floor.
      */
```

| File | Blob before | Blob after | Numstat |
|------|-------------|------------|---------|
| `app/build.gradle` (A10.2) | `5ec57e1554f6bc7bef52d196993fd1b4f17521f6` | `38384de434ed5958e4ac6425f44134cd1106d205` | `12 9` |
| `PinnedCertificateSocketFactoryCreateSocketTest.java` | `2b205a89643861c1343418f93c0e93e6acbf63e4` | `1cea4c571799005776f0ae7241d9f93bbdb7c052` | `8 2` |
| `DefaultTrustedSocketFactoryHandshakeTest.java` | `a2f2662cd124ba0b43ebad4af17ed203b89e6d47` | `74e25993a3d644613b034654da4f9494ab5575ca` | `7 4` |
| `DefaultTrustedSocketFactoryJdkProviderTest.java` | `f120808628f19100d95fbe8086e66cfd47aca22e` | `5b578be2cdfb4bb585650f6f5cfb0cfc3b29e54a` | `5 3` |
| `EnrollmentDialogThemeTest.java` | `7255151400f686ca8d69d3ba8fd9c0ab50566c17` | `e95edf88fd25cc83740dc62d6e0f64addc8eb835` | `1 2` |
| `LoopbackTlsTestServer.java` | `f1b24b0d4ec7502b28ab9964b359aa96e6adc9a2` | `5e42cb96d6ab36d8db499068287fd907263869c3` | `7 4` |
| `OldVersionTestTlsProvider.java` | `76a23e454cf7080b207440ee5631b88ee2103c6a` | `9622e2373e08714c0b72732a92a3eff6bef89b88` | `3 1` |

### A11.2 The proof that only comments change

`$TL/comments_only.py` (new, blob `d51a18058b06439f531703b6a71fd1697d8d3008`; replaces A10's `strip.py`). It cuts Java's three and Groovy's one comment form, leaves strings, text blocks and
character literals alone, and compares the rest with HEAD line by line. An unchanged file is a stop as well.
**What it lets through (O-62).** (1) *Blank lines and trailing spaces, added or removed.* Harmless: between Java or Groovy tokens they mean nothing, and none of the seven files has a text block, the one place where they would
count; only line numbers in stack traces move. (2) *A Java Unicode escape inside a comment* (backslash and `u` with four digits): Java reads it before it recognises comments, so it can end the comment and become code. The patch has none; step 3 searches for it.
```python
import re, subprocess, sys
def strip(t, java):
    parts = [r'"""(?:\\.|[^\\])*?"""', r'"(?:\\.|[^"\\\n])*"', r"'(?:\\.|[^'\\\n])*'"] if java else [r'"(?:\\.|[^"\\\n])*"', r"'(?:\\.|[^'\\\n])*'"]
    comment = r'//[^\n]*|/\*.*?\*/' if java else r'//[^\n]*'
    t = re.sub('(' + '|'.join(parts) + ')|' + comment, lambda m: m[1] or ' ', t.replace('\r\n', '\n'), flags=re.S)
    return [l.rstrip() for l in t.split('\n') if l.strip()]
bad = 0
for f in sys.argv[1:]:
    old = subprocess.run(['git', 'show', 'HEAD:' + f], capture_output=True, check=True).stdout.decode('utf-8'); new = open(f, encoding='utf-8', newline='').read()
    a, b = (strip(t, f.endswith('.java')) for t in (old, new)); ok = a == b and old.replace('\r\n', '\n') != new.replace('\r\n', '\n'); bad += not ok
    print('OK  ' if ok else 'STOP', f'code-lines {len(a)} {len(b)}', f.rsplit('/', 1)[-1])
print(f'comments-only-exit={1 if bad else 0}'); sys.exit(1 if bad else 0)
```

### A11.3 I14-fix, step by step (replaces A10.3)

In I14b's session before its step a, or in one of its own. It needs no network and does not wait for 15:08:35Z.
1. 4.R; `net "$(lastrun)"` (`I14-deps-test.log`); `base I14`; the seven blobs equal "before".
2. A10.2's four edits; `a11.patch`; `comments_only.py`. The seven blobs equal "after"; `git status --porcelain -- app k9mail-vendored build.gradle gradle` lists these seven files alone.
3. The proof:
   ```bash
   TP=app/src/test/java/com/zegoggles/smssync/mail
   F="app/build.gradle app/src/test/java/com/zegoggles/smssync/activity/fragments/EnrollmentDialogThemeTest.java $TP/PinnedCertificateSocketFactoryCreateSocketTest.java $TP/ssl/DefaultTrustedSocketFactoryHandshakeTest.java $TP/ssl/DefaultTrustedSocketFactoryJdkProviderTest.java $TP/ssl/LoopbackTlsTestServer.java $TP/ssl/OldVersionTestTlsProvider.java"
   { python -I -X utf8 $TL/comments_only.py $F; git diff --numstat HEAD -- $F; for f in $F; do echo "$(git hash-object $f) $f"; done
     echo "unicode-escapes in-diff=$(git diff HEAD -- $F | grep -cF '\u') in-files=$(cat $F | grep -cF '\u')"; } > $E/I14-fix-checks.txt; cat $E/I14-fix-checks.txt
   ```
   → seven `OK` lines with 330, 115, 308, 335, 520, 211 and 215 code lines, equal on both sides; `comments-only-exit=0`; numstat and blobs of A11.1; `unicode-escapes in-diff=0 in-files=0`.
4. **One run, the full gate:** G with the name `I14-fix` (`I14-fix-gates.log`), then EV-T with the prefix `I14-fix` (eight files), then
   ```bash
   { for f in cases.txt junit-totals.txt jacoco-classes.txt jacoco-packages.txt coverage.txt; do git -c core.autocrlf=false diff --no-index --quiet -- $E/I14-$f $E/I14-fix-$f; echo "$f vs I14 exit=$?"; done
     python -I -X utf8 $TL/r8_check.py cov-diff $E/I14-jacoco-classes.txt $E/I14-fix-jacoco-classes.txt $WORK/I14-jacoco.xml $WORK/I14-fix-jacoco.xml; echo "cov-diff-exit=$?"
     python -I -X utf8 $TL/inv_check.py bound $E/I0-coverage.txt $E/I14-fix-coverage.txt
     sha256sum app/build/outputs/apk/debug/app-debug.apk; } >> $E/I14-fix-checks.txt
   ```
   → `exit=0`, `net=ok`, 881 tests, 0 failures, 2 skipped, `cov-diff-exit=0`, `bound-exit=0`; the five files `exit=0`. **Decide:** the gate, the case list, the totals, `cov-diff`, `bound`. If only
   `activity`'s covered count moves inside ruling 142's bound, that is its known noise. The APK's hash is recorded (A11.4).
5. **The extracts of R-9** (read-only; nothing is built):
   ```bash
   JP="$(command ls -d "/c/Program Files/Java/"jdk-25* | tail -n 1)/bin/javap.exe"; M=$(cygpath -m "$HOME")/.gradle/caches/modules-2/files-2.1
   jar() { command ls $M/$1/$2/$3/*/$2-$3.jar | head -n 1; }
   { echo "Hilt's generated component (generated sources kept in the work folder)"
     for k in 3 4; do for v in debug release; do f=$WORK/i$k-out/hilt/component_sources/$v/com/zegoggles/smssync/DaggerApp_HiltComponents_SingletonC.java
       echo "I$k $v lines=$(wc -l < $f) SwitchingProvider=$(grep -c SwitchingProvider $f) DoubleCheck.provider=$(grep -c DoubleCheck.provider $f) sha256=$(sha256sum $f | cut -d' ' -f1)"; done
       grep -nE 'DoubleCheck\.provider|class SwitchingProvider' $f; done
     for v in 2.59.2 2.60.1; do echo "options written into hiltJavaCompile by hilt-android-gradle-plugin $v"
       c=$("$JP" -p -c -cp $(jar com.google.dagger hilt-android-gradle-plugin $v) dagger.hilt.android.plugin.HiltGradlePlugin 'dagger.hilt.android.plugin.HiltGradlePlugin$configureJavaCompileTask$1' 2>/dev/null)
       echo "$c" | grep -oE 'String -(A|X|p)[^ ]*'; done
     for v in 0.8.14 0.8.16; do echo "org.jacoco.core $v: start of Analyzer.analyzeClass; SyntheticClassFilter.class entries: $(python -I -m zipfile -l $(jar org.jacoco org.jacoco.core $v) | grep -c 'SyntheticClassFilter.class')"
       "$JP" -p -c -cp $(jar org.jacoco org.jacoco.core $v) org.jacoco.core.analysis.Analyzer | sed -n '/private void analyzeClass(byte/,/^$/p' | head -n 22; done
   } > $E/I14-fix-extracts.txt; echo "extracts=$(wc -l < $E/I14-fix-extracts.txt)"
   ```
   → `extracts=81`: `SwitchingProvider` 18 at I3 and 0 at I4, debug and release alike; `-Adagger.fastInit=enabled` in 2.59.2's list only; the `sipush 4096` test in 0.8.14 only,
   `SyntheticClassFilter` 0 and 1. If a file or a cached jar is gone: leave the extract out, write "the two diagnoses rest on files no longer kept" into the log, and commit 18 files. Not a stop.
6. Log entry, with A11.5's corrections word for word; step 8's scan on the new evidence; CM with the names `I14-fix`. **Subject:** `U-071 S2-I14 fix: coverage notes and test comments state what is true on the new toolchain`.
   **19 files:** the seven of A11.1; LOG; `evidence/tools/comments_only.py`; `evidence/I14-fix-{checks.txt,extracts.txt,gates.txt,warnings.txt,junit-totals.txt,cases.txt,jacoco-packages.txt,jacoco-inventory.json,jacoco-classes.txt,coverage.txt}`.

A blob, a proof line or a gate result that does not match: `rs` the seven files, stop and report (D89).

**Why the full gate and not A10's short run (O-59).** Test sources change, so the commit must show by itself that they compile and pass. G starts with `clean`: nothing can be `UP-TO-DATE`, and
`--rerun` is not needed. It is still one run, about 3.5 minutes. If the short command is ever used by itself, it needs `--rerun` after the task's name, and a log that says `UP-TO-DATE` shows only that the script was read.
**What proves the commit if the pass is refused:** steps 3 and 4. It stands alone.

### A11.4 Consequences

- **Counts:** 17 commits and **101** runs, as in A10: the gate takes the short run's place. 4.9, section 7.
- **Step 7 in I14b (step i):** (ii) 16 subjects, the fix's in the new form. (iv) under `app/src/test` **eight** files: I7a's six, `DefaultTrustedSocketFactoryJdkProviderTest.java` and `EnrollmentDialogThemeTest.java`. (v) prints **two** commit
  ids, the fix's and I7a's. The eight blobs: the six "after" of A11.1, and unchanged `3886f8fbf3b2409e1efaf0a1058d40f6a547f552` (Hardening) and `42d7dcc3b5f4f24f088b13a06e2df7376a173a40` (fixtures).
  (vii) as A10.4. D116 and the log's I7a blobs are history and stay.
- **I14b step g** compares with I14, as written; the fix's figures are the same.
- **IC-4 (O-60):** 10.1 is corrected. If the pass stays open, the last commit is I14-fix, and its own gate built the APK.
- **APKs of the fix commit, expected:** debug **byte-identical** to I14's, `69c5d65fee73a6f88518e05fe0f6f399027ca00b2530928cdb84eaebf4682b1f`: it was the same at I6, I7, I12 and I14, across a test-only
  commit too, and comments and tests are not packaged. Release: another hash each time at the same size. Likely cause, not proven: only the release APK holds `META-INF/version-control-info.textproto`, which names the commit (SR-11).
- **D119 (R-11): consistent as it stands.** It already allows further `.pom` and `.module` entries and asks for their origin. Read with it: an added metadata entry may belong to a component **older** than this
  story (282 POMs were not in the cache when `cold_meta.py` looked); that is no stop if step e names the component that asks for it. **To name it means to quote the line (O-64):** the cached POM (or `.module`) by its coordinates, and in it the parent, import or
  dependency line that holds the added file's group, name and version. If no such line is found, the entry counts as unexplained and is reported before the commit (step e). What stays a stop: a known gap left open, a code artifact, a changed or lost entry.
- **AC-23, for the story's note (ruling 160):** "Besides the six test files of Amendment A8, two more differ, each in one comment: `DefaultTrustedSocketFactoryJdkProviderTest.java` and `EnrollmentDialogThemeTest.java`. Six test files carry comment-only
  corrections in the commit 'I14 fix' (ruling 160): comments that Amendment A8, the new TLS provider or the new Android plugin had made untrue. No character of code changed; `I14-fix-checks.txt` shows it, and lists the blobs."
- **AC-24, for the story's note** (in place of A10.4's): "I14 consists of three commits: I14 (documents, final gates and checks), I14 fix (four coverage notes and eleven test comments, comments only, rulings 158 and 160) and
  I14b (the complete verification pass)."
- **CI, for the story's note** (in place of the A9 sentence): H-6's corrected text.

### A11.5 Corrections the developer appends to the log (in the fix commit's entry, dated)

> **Corrections to earlier entries, after the reviews (Amendment A11).**
> 1. *H-6 and "a cold hosted runner" (I14 entry).* The two `guava-parent` files are not the only reason. The verification file holds `aapt2` 9.5.2 for Windows only, and the runner is Linux, so the first hosted run stops at dependency verification also after I14b. H-6 of the plan has the corrected text.
> 2. *H-14 (I14 entry).* As worded it cannot show the app's TLS floor: a TLS 1.1 server is refused with the floor removed too, because the allowed cipher list has no suite for TLS 1.1. H-14 of the plan has the corrected check: read the enabled protocols on Android 11.
> 3. *Hilt's `fastInit` form (I4 entry, "why the form still changed is not established").* Likely cause, named by the code review and not confirmed by a build: Hilt's plugin 2.59.2 writes `-Adagger.fastInit=enabled` into `hiltJavaCompile<Variant>` itself; 2.60.1 does not, and only copies the option when the task is configured, which `tasks.withType(JavaCompile) { … }` in `app/build.gradle` causes before the option is added. `I14-fix-extracts.txt` shows the first half. H-17.
> 4. *Two diagnoses without evidence (I4 and I12 entries):* `I14-fix-extracts.txt`.

### A11.6 R-2: agreement with the reviewer's reading

Yes. Both plugin jars in the Gradle cache show the difference: 2.59.2 adds the literal `-Adagger.fastInit=enabled` to the Hilt compile task, 2.60.1 does not and only copies `HiltCommandLineArgumentProvider`s that the variant
already has at the moment the task is configured (`HiltGradlePlugin.kt:335-339`, inside the branch for Java 9 and later, which this app takes at Java 17). The plugin registers that task (`:107`) before it adds the provider (`:108`), so an eager
`withType` that configures it at registration loses the option; that this ordering is what happens here is an inference, and only a build with `.configureEach` can confirm it.
**My A6 note was wrong** where it says that both versions hand over the option "by the same filter": I had not printed the literal.

### A11.7 The independent comparison of the added checksums (SR-1; Record 26), done by the coordinator after I14b

1. **The list.** Save as a scratch script and run from the repository root: `python -I -X utf8 <script> 2893e6a097f705142a9fff664a53065e0b705970 HEAD > <scratch>/added.tsv`. It reads only. Columns: repository, component, file name,
   SHA-256 on file, SHA-1 of the cached file whose SHA-256 equals the entry (`-` if none), path below the repository's root.
   ```python
   import glob, hashlib, os, subprocess, sys, xml.etree.ElementTree as ET
   def entries(rev):
       root = ET.fromstring(subprocess.run(['git', 'show', rev + ':gradle/verification-metadata.xml'], capture_output=True, check=True).stdout); q = lambda e: e.tag.rsplit('}', 1)[-1]
       return {(c.get('group'), c.get('name'), c.get('version'), a.get('name')): sorted(h.get('value') for h in a if q(h) == 'sha256')
               for c in root.iter() if q(c) == 'component' for a in c if q(a) == 'artifact'}
   old, new = entries(sys.argv[1]), entries(sys.argv[2]); cache = os.path.expanduser('~/.gradle/caches/modules-2/files-2.1'); none = 0
   for k in sorted(set(new) - set(old)):
       g, n, v, f = k; sha1 = '-'
       for p in glob.glob('/'.join([cache, g, n, v, '*', glob.escape(f)])):
           b = open(p, 'rb').read()
           if [hashlib.sha256(b).hexdigest()] == new[k]: sha1 = hashlib.sha1(b).hexdigest()
       none += sha1 == '-'; repo = 'google' if g.startswith(('androidx.', 'com.android')) else 'central'
       print(repo, f'{g}:{n}:{v}', f, ','.join(new[k]), sha1, f"{g.replace('.', '/')}/{n}/{v}/{f}", sep='\t')
   print(f'added={len(set(new) - set(old))} gone={len(set(old) - set(new))} changed={sum(old[k] != new[k] for k in set(old) & set(new))} without-local-file={none}', file=sys.stderr)
   ```
   Today: `added=346 gone=0 changed=0 without-local-file=0`, 104 `google` and 242 `central`. After I14b as expected: 348, 104 and 244.
2. **Which repository.** `build.gradle` declares, for plugins, `google()` then `mavenCentral()`; for the projects, `mavenCentral()`, then Google's under its other address, then `google()`. No content filter, and `settings.gradle` declares
   none. So nothing in the build says which one served a file. The first column is **inferred from the group name** (`androidx.*` and `com.android*` are Google's). If the inferred repository answers 404, ask the other. **If its value differs, also ask the other before anything is
   reported (O-63):** two repositories can hold different files under one name. The record names the repository that matched.
3. **What is compared.** The published `.sha256` beside the file where there is one (path plus `.sha256`) with column 4; otherwise the published `.sha1` with column 5. Only these small files are fetched. Column 5 is tied to the entry, because
   it is computed from a file whose SHA-256 is the entry. This is the method of commit `6739a619`. SHA-1 is the weaker proof; the record says for how many files it was the only one.
4. **When and how fast.** The 104 files on Google's host: at any time. The 242 (244) on Maven Central, which refused this machine on 2026-12-22: **not before I14b**, because a refusal would move the pass's twelve hours. Better not on the
   same day as the pass; if it is the same day, with a pause after it. One request at a time, with a pause between them, and **stop at the first 429 or 403**; go on later from where it stopped. The safe rate is not known. The local files must still be in the cache, which Gradle clears after 30 unused days.
5. **Record:** `$W/evidence/I14b-published-checksums.txt`, committed by the coordinator in a documents commit after I14b: date; both commit ids; per file the component, name, repository, kind of checksum, `equal` or not; totals. A value that matches in neither repository, or
   a file that neither publishes, is reported to the owner at once and the story does not close on it (Record 26: "Anything that does not match is left out and reported").
6. **AC-17, for the story's note:** "The owner's rule of 2026-12-22 (Record 26) asks for an independent comparison of every added checksum before it is added. For this story it was made after the last increment, not before each one:
   `I14b-published-checksums.txt` compares every entry added since `2893e6a0` with the value its repository publishes." Written only when the file exists.
   **This deviates from the letter of the owner's rule (O-66):** the comparison comes after the entries were added, not before. The coordinator tells the owner so, in words; the story's note alone is not enough.

### A11.8 Self-test (ruling 73), on copies of HEAD's files

| # | Case | Result |
|---|------|--------|
| 1 | The eleven old texts; the four of A10.2 | once each; blobs and numstat as in A11.1 |
| 2 | `comments_only.py` on the seven files | seven `OK`, exit 0; the first six also with CRLF line ends |
| 3 | Attacks: a changed literal; a missing comment marker; a Javadoc closed early; a statement behind `//`; an assertion inside a block comment; `//` put into a string; a comment that swallows the next line; an import removed; an unchanged file | exit 1, nine times |
| 4 | The TLS test classes compiled from HEAD's text and from the new one, without debug information | 44 class files each, **byte-identical** |
| 5 | The five TLS classes with the new text, in a plain JVM (not Gradle, not Robolectric) | 60 cases, 0 failures, on Conscrypt 2.5.2 and on 2.8.0 |
| 6 | `@Test` in the seven changed files; the AC-16 sweep on the new lines | 48 before and after; no hit |
| 7 | A11.3 step 5 on the work folder; A11.7's script | `extracts=81` as stated; `added=346` |
| 8 | Patch and scripts taken back out of this plan, in fresh clones with and without line-end conversion | the patch applies and gives the six blobs, twice; the tool has the stated blob. `app/build.gradle` was edited with LF only, as it is in the working tree; left unedited, it is a `STOP` |
| 9 | Correction 1: the six Java files parsed by the JDK's own parser before and after, comments left out | the same syntax tree, six times. This is the proof for `EnrollmentDialogThemeTest.java`, which was **not compiled** (it needs the app and the Android libraries); the gate compiles and runs it |
| 10 | Correction 1: a Unicode escape that ends a comment and declares a variable, put into the theme test | `comments_only.py` passes it (O-62 confirmed); the `\u` search says 1; the parser sees another tree. In the real patch and the seven files: 0 |

**Not run:** any Gradle command.

### A11.9 The searches of correction 1

**What was searched:** at HEAD `abddef52`, every file under `app/src/test` and every Java and Kotlin file under `app/src/main`: 254 files. Comments only, 2,539 blocks; the lines of a block are joined first, so a phrase that wraps over two lines is
found. Resource files of the tests were searched as whole text. Case is ignored. Every hit was read.

| # | Premise | Pattern (Python) | Hits |
|---|---------|------------------|------|
| P1 | contents of the unit-test manifest | `manifest` | 11 lines, 7 files |
| P2 | old protocol versions, default and supported | `TLS ?v?1(\.[01])?(?![.\d])\|\bold(er)? (protocol\|version)\|SSLv3\|supported (protocols\|equal)\|enabled by (the provider\|default)` | 47, 7 |
| P3 | the provider; a handshake that completes | `conscrypt\|(default\|test\|this\|the) (test \|TLS )?provider\b\|handshake\w*\W+(?:\w+\W+){0,6}complet\|complet\w*\W+(?:\w+\W+){0,6}handshake` | 136, 20 |
| P4 | a raised tool with a version number | `(AGP\|Gradle\|Kotlin\|KSP2?\|Hilt\|Dagger\|Robolectric\|Mockito\|Truth\|GreenMail\|JaCoCo\|auto-?service\|BouncyCastle\|bcprov\|Build Tools) ?v?\d+(\.[\dx]+)*` | 17, 12 |
| P5 | "wraps", "always", "never" about the test server | `(LoopbackTlsTestServer\|the server\|test server\|both modes\|the task\|accepted)\W+(?:\w+\W+){0,12}(wraps?\|always\|never\|handshakes?)\|(always\|never)\W+(?:\w+\W+){0,3}wraps?` | 12, 5 |
| P6 | the form of Hilt's generated code | `fast-?init\|SwitchingProvider\|generated (component\|code)\|kapt\|Hilt (generates\|plugin)` | 2, 2 |
| P7 | JaCoCo and synthetic classes | `jacoco\|synthetic\|WhenMappings` | 8, 7 |

**Untrue because of this story, all in the patch:** P1 and P4 `EnrollmentDialogThemeTest.java:116-117` (C11); P2 and P3 `DefaultTrustedSocketFactoryHandshakeTest.java:320-322` (C2), `PinnedCertificateSocketFactoryCreateSocketTest.java:274` (C4),
`DefaultTrustedSocketFactoryJdkProviderTest.java:53-54` (C5); P5 `LoopbackTlsTestServer.java:30`, `:56` (C9, C10).

**Untrue before this story, left alone, added to H-16:**
- "Robolectric 4.12", "4.12.x" or "4.12.2" (4.15.1 was in use when the story began): `main` `AuthPreferences.java:97`, `PlaintextSharedPrefsSecretStore.java:11`; `test` `AppTest.java:18`, `EnrollmentDialogThemeTest.java:42`, `:93`, `:175`,
  `AuthPreferencesTest.java:620`, `:1066` (and the text of an `@Ignore` at `:1079`, which is code), `EncryptedPrefsSecretStoreDegradedTest.java:26`, `RestoreWorkerCheckpointTest.kt:55`. Only the version is known to be out of date; whether what they say
  about Robolectric's behaviour still holds was not tested.
- `EventModuleSingleInstanceTest.kt:111` "Hilt's kapt-generated code": KSP since U-057.
- `robolectric.properties:5` "Robolectric 4.12.x requires", and the compile level beside it: U-072 (H-6, S3-I3), and AC-23 forbids the file here.

**Checked and true (the rest), by group:**
- P1: `App.java:81`, `:222`, `WorkManagerScheduler.kt:73`, `BackupBroadcastReceiver.java:32`, `WorkerForeground.kt:36`, `NetworkSecurityConfigTest.java:19` speak of the app's manifest, not of the unit-test one; `EnrollmentDialogThemeTest.java:168` and
  `:300` stay true.
- P2, P3: statements about the JDK's provider, about TLS 1.2 and 1.3 handshakes, about U-063 to U-066 as dated history, and those A8 wrote for 2.8.0; "reports no server names" and the 18 default suites are as before. In `main` and in the service tests
  "the provider" is a content provider or a Dagger provider.
- P4: `DefaultTrustedSocketFactoryJdkProviderTest.java:60` (4.15.1; true of 4.18.1 too, A11.1), `MessageGeneratorTest.java:200` ("Mockito 5"), and A8's own version notes.
- P5: what the server writes "after its own handshake" is said of `start`; "never throws" holds for both kinds.
- P6: `App.java:70` (Hilt generates `Hilt_App`). **No comment names the lazy or fast-init form.**
- P7: file filters and coverage history. **No comment says that JaCoCo skips synthetic classes.**

**Result for `app/src/main`: no comment is untrue because of this story.** Nothing there needs a ruling.

**How far "nothing else is untrue" goes:** no other comment **that these seven patterns find** in those 254 files was judged untrue because of this story. The seven patterns do not find every kind: C1, C3 (global state), C6, C7 and C8 came from
reading the seven TLS files, and such reading was not done for the other files. Not searched: `k9mail-vendored/`, resources and XML under `app/src/main`, and text inside code strings. A tool's changed behaviour that a comment describes without a version number and
without a word of the patterns would not be found.

## 0. Binding Inputs

| Source | What binds this plan |
|--------|----------------------|
| Story, "Orchestrator rulings before planning" (Record 17) | Runs after U-069 and U-070 (SC-8, SC-9); one local commit per increment, explicit paths, the plan's subjects, no push, no amend, fixes are further commits; the orchestrator supplies a refreshed research file and nobody fetches pages; Scope Concerns 3, 4, 5, 7 to 10 acknowledged as written (a forced test edit stops the story for an SA amendment); IC-5, IC-6 recorded "not run: needs the product owner's decision" and judged "not applicable until decided" (for IC-5 superseded by Record 20, ruling 57: run by the orchestrator, 10.2); **a fallback that fires stops the developer at that increment, who reports** |
| Delegation of 2026-11-21 (orchestrator) | The planning date is 2026-11-21 and `sdlc/artifacts/build/research/2026-11-21-latest-stable-versions.md` is the supplied research (ruling 30); missing verbatim quotes and checksums go to the orchestrator as `needs_check` (2.3); the U-069 test `ic1_…` is never edited silently; `.claude/CLAUDE.md` only through the Engine Librarian; Record 18: no external `diff` or `cmp`, modest shell use, stop on a vanished tool or an unexplained kill |
| Story, Bound decisions | One component per increment in the design's order with the two pre-specified moves; D1 targets re-resolved by D1a; no triple is vendor-supported (A17 contradicted); warnings are debt, triggers are KGP/KSP/Hilt-plugin/AGP errors; F1 to F5 only; Build Tools 36.0.0; Truth in, JUnit unchanged; verification stays on, D5 per dependency increment; no floor lowered, no `@Ignore`, no loosened test; `-Werror` never removed; Robolectric default `sdk=29` and its comment unchanged; lint recorded, not gated |
| DES-MODERNIZATION-014 | S2 table (`:554-575`); D1 rows (`:364-383`) and D1a (`:435-460`); D2 N-6 (`:590-596`); D3 (`:701-793`: reading, G1 to G6, evidence that decides, triggers, javac rule, F1 to F5, who decides); D5 (`:882-936`); D6 (`:938-979`); D7 (`:981-1015`); D8 (`:1017-1066`); D9 (`:1068-1084`); D10 F-1 rule (`:1104-1138`); D16 (`:1543-1604`); D17 (`:1606-1648`); D18 (`:1650-1673`); D19 (`:1675-1692`); A13 to A22 (`:247-256`); INT-001 to INT-006 (`:1734-1766`); Risks 3, 5 to 10, 12, 13 (`:2035-2045`); PO-2 to PO-4 (`:2067-2093`) |
| REQ-MODERNIZATION-015 | AC-1 to AC-4, AC-11 to AC-18; AC-13 as amended by CR-016 Amendment 1 (start = HEAD before the first change, end = the last commit or the working tree with `--untracked`, foreign tests listed and not counted, no fixed baseline) |
| Story AC-1 to AC-24, IC-1 to IC-6 | As written; where this plan reads a criterion in one of two ways it says so in 9.2 (SC-P1 to SC-P5, now ruled) |
| Record 19, rulings 47 to 51 (story Implementation Notes, "Rulings on the plan's scope concerns") | SC-P1: a `configuration.txt` difference is accepted and recorded when the kept-name set equals the previous increment's and every changed rule comes from the raised component's own shipped rules, each source named; any other difference stops. SC-P2: the probe as planned. SC-P3 to SC-P5: as the plan states them. `worker` floor 0.90 (one spare line) |
| The supplement and its ruling (`$SUPP`, "How to read it") | Q-1 to Q-12 supplied; AC-3's "verbatim vendor quotes with URLs" is met with exact table values and checksums and, for prose, the stated fact with the address and fetch date |
| Ruling 58 (orchestrator, 2026-11-21; answers SC-P6) | A `seeds-core` difference at I4, I5 or I6 is accepted and recorded when (a) every changed line names a class generated by that increment's raised component (I4, I6: the Dagger/Hilt patterns of 2.10; I5: the Kotlin compiler-generated members only; matched on the simple class name; an app-package class also shown to have its source under the build's generated-sources folder), (b) each changed line is in the log with its pattern, (c) R8-1, R8-2 and R8-4 hold, (d) no `com.google.crypto.tink.` line and no worker-constructor line changes (Kotlin's synthetic constructor included). Anything else stops. At I3 a `seeds-core` difference is not covered: stop and report |
| Ruling 48 restated (Record 19; for plan-review O-14) | A rule section that is new or changed and comes from the jar of the component raised in that increment (Dagger's own jar at I4; a Kotlin section added at I5) is inside the ruling |
| Ruling 64 (orchestrator, 2026-11-21) | The gate's three iterations are used up; one amendment round (A1) for the single remaining blocker, then a delta re-check by plan-review |
| Ruling 65 (orchestrator, 2026-11-21) | Amendment A2 for B-8; before returning, every command and tool mode that A1 and A2 added or changed is self-tested end to end in Git Bash on inputs that need neither `app/build` nor the working tree under `app/`, with line endings, path separators and quoting checked; every other place where a file an embedded Python tool writes is compared with or hashed against shell output is listed as "both sides LF / tested". After A2, plan-review re-checks B-8 and the self-test table only; a later finding that can only cause a false stop, never a false pass, is an observation handled by the plan's stop-and-amend route during the build, not a blocker |
| Record 26 (product owner, 2026-12-22) | No pull request yet: IC-6 stays "not reached (not run: …)", 10.3; an Android 17 virtual device only for the target-level story |
| Rulings 80, 81, 84 (Records 26, 27) | The eight added checksum entries are a maintenance commit of no story; an accepted re-download is not a stop, a verification failure always is; a complete writer pass uses `--refresh-dependencies` (changed by ruling 136: once, in I14) |
| Rulings 133, 134, 136 (Records 38, 39 and later) | One work folder for the story; lint rule ids are recorded, with three stops (D113); at a refusal by a repository the session ends, increments write without a forced refresh, one complete pass closes the story |
| Rulings 92, 96, 97 to 99 (Records 28, 29) | The order of the stories before this one; an idle Gradle daemon is not a build in progress |
| Rulings 73, 100, 104 (Records 23, 30) | Self-test of every changed command; `unzip` and `zipinfo` are absent by a Git update, archives are read with Python's `zipfile`, `diff` and `cmp` stay unused; a plan names its patterns and sources (2.0 does) |
| Record 20 (product owner, 2026-11-21) and ruling 57 | An API 24 image and device may be created by the orchestrator; on `Pixel_9_Pro` restore with the role hand-over, setting toggles (restored) and backups to the other folders are allowed; a rollback that needs an app-data clear stops first; the device criteria of U-071 are run by the orchestrator; the hosted CI run (PO-B) stays open |

## 1. Assumption Ledger

`verified` = read or run read-only in this planning session, with its location. `needs_check` = a developer or
orchestrator step with a decision row for each outcome. `plausible, not verified` = believed from general knowledge or an
unread source; no step relies on it without a check. Line numbers are at PLAN_HEAD; U-069 edits `app/build.gradle:579`
and `:586` in place, so no line this plan names moves (L3).

| # | Claim | Status | Evidence |
|---|-------|--------|----------|
| L1 | HEAD `7c5e6073` (U-068 S1-I6). Blobs at `c8e98a7f` and HEAD are equal for: `build.gradle` `ee06fa7f`, `app/build.gradle` `f626cfab`, `gradle-wrapper.properties` `bd82f36b`, `gradle-wrapper.jar` `b1b8ef56`, `gradlew` `63901d88` (mode 100755), `gradlew.bat` `24c62d56`, `gradle-daemon-jvm.properties` `5a334ba9`, `ci.yml` `0f4f011a`, `verification-metadata.xml` `05490567`, `gradle.properties` `827a333c`, `settings.gradle` `b2723041`, `k9mail-vendored/build.gradle` `6eaf1978`, `code-location.md` `61b41765`, `.claude/CLAUDE.md` `e219559f`, `robolectric.properties` `ccf01406`. `git diff --stat c8e98a7f HEAD` on the build paths lists only `app/lint-baseline.xml` (I6) and `app/src/main`/`app/src/test` (I5) | verified | `git rev-parse c8e98a7f:<p> HEAD:<p>`, `git ls-files -s`, `git diff --stat` |
| L2 | Line endings (`core.autocrlf true`, no `.gitattributes`): `app/build.gradle`, `gradle-wrapper.properties`, `gradlew`, `code-location.md`, `gradle-daemon-jvm.properties` are LF in index and working tree; `build.gradle`, `verification-metadata.xml`, `gradlew.bat` and the two worker files are CRLF in the working tree; `ci.yml` is **mixed** in the working tree (LF in the index); the jar is `-text`. `git hash-object` normalises, so a working-tree hash compares with an index blob. The Edit tool keeps a file's line endings | verified | `git ls-files --eol`; `git config core.autocrlf` |
| L3 | `build.gradle`: AGP `:10`, KGP `:14`, KSP `:17`, Hilt plugin `:21`, comments `:7-9`, `:12-13`, `:15-16`, `:18-20`, `reports.junitXml.required = true` `:30`, `updateDaemonJvm { toolchainPlatforms = [] }` `:53`. `app/build.gradle` (594 lines): `compileSdkVersion 35` `:21`, `minSdkVersion 24` `:24`, `targetSdkVersion 35` `:25`, `versionCode 1602` `:26`, `testOptions.unitTests { includeAndroidResources = true }` `:94-101`, stdlib `:117`, JUnit `:159`, Robolectric `:160` (with a trailing comment), Truth `:161` (double quotes), Mockito `:163` (trailing comment), auto-service `:166`, GreenMail `:173`, Hilt comment `:176`, Hilt and androidx.hilt `:182-187`, `-Werror -Xlint:unchecked` `:203`, JaCoCo `:211-213`, class roots `:217-221`, guard `:222-229`, 18 rules `:340-589`, Rule 15 `:575-588` (note `:579`, floor `:586`), the Robolectric comment `:592-594` | verified | both files read in full from `c8e98a7f` |
| L4 | `gradlew` (260 lines, LF, 100755): `case "$( uname )"` block `:110-115`, line `:116` blank, LOCAL ADDITION block `:117-127` (exact text in 3.1), `:128-130` blank, `:131` `# Determine the Java command…`. SHA-256 of `sed -n 117,127p` = `45364f3dcdb5a4a12f728c90e42c3a4f28dd0c4511527c72746feee5880ea760`; 2 lines contain `LOCAL ADDITION` | verified | `git show HEAD:gradlew` |
| L5 | The tracked wrapper jar's SHA-256 is `497c8c2a7e5031f6aa847f88104aa80a93532ec32ee17bdb8d1d2f67a194a9c7`, the official 9.5.1 jar value U-060 recorded. So the `wrapper` task writes the **running** Gradle's jar: one run on 9.5.1 updates the properties but leaves a 9.5.1 jar, and only a second run on 9.9.2 writes 9.9.2's jar and scripts (procedure 3.1) | verified (hash); the Gradle-docs sentence is P1 | `git show HEAD:gradle/wrapper/gradle-wrapper.jar \| sha256sum`; `sprint-017/U-060/implementation-log.md:45` |
| L6 | `gradle-wrapper.properties`: `:3` `distributionSha256Sum=bafc141b…b031f`, `:4` `…gradle-9.5.1-bin.zip`, then `networkTimeout`, `retries=0`, `retryBackOffMs=500`, `validateDistributionUrl=true`, `zipStoreBase`, `zipStorePath` (10 lines) | verified | file read |
| L7 | `ci.yml` (57 lines): triggers `:3-9`, `ubuntu-22.04` `:13`, `checkout@v4` `:17`, comment `:19-20`, `setup-java@v4` `:22`, comment `:27`, `sdkmanager "build-tools;36.0.0"` `:28-30`, `cache@v4` `:33` and `:41`, commands `:49` and `:56` | verified | file read |
| L8 | **Superseded in its counts by Amendment A3** (re-derived at `9e9c700e`, 2026-12-22): blob `d0447c33…`, `<component ` 808, `<artifact ` 1468, `<trust` 3, `<also-trust` 0, 6,033 lines; since `$U068_START` only `6739a619` changed the file (`34	0`, eight added entries). At PLAN_HEAD: `verification-metadata.xml`: schema `dependency-verification-1.3.xsd`, namespace `https://schema.gradle.org/dependency-verification`; configuration `:3-10` (`verify-metadata` true, `verify-signatures` false, two `<trust file=… regex="true"/>`); `grep -c '<component '` 803, `'<artifact '` 1460, `'<trust'` **3** (the two trust lines and `<trusted-artifacts>`), 5999 lines; no `android-all` entry; no `<pgp`/`also-trust`/`ignored-keys` | verified | `git show HEAD:… \| grep -c` |
| L9 | The AC-16 (c) sweep at HEAD lists exactly the story's set: `ci.yml:17,22,33,41`; `CHANGES:141`; `app/build.gradle:2,5,6,116,117,160,161,163,173,176,182,183,186,187,212`; `DefaultTrustedSocketFactoryJdkProviderTest.java:60`; `build.gradle:7,10,12,13,14,16,17,21`; `gradle.properties:15`; `gradle-wrapper.properties:4`; `metadata/f-droid/com.zegoggles.smssync.txt:32,33,34` | verified | the AC-16 `git grep` run read-only on HEAD |
| L10 | AC-22 (b) at HEAD: `app/build.gradle:136` (`core-role:1.0.0-beta01`, S4's) and comments `:138`, `:140`, `:144`; no `SNAPSHOT` in the four build files | verified | `git grep` on HEAD |
| L11 | **Simulation of section 3** on `git show` copies of the start-state files: every `old_string` occurs exactly once at its increment (`cache@v4` twice, by design); `git diff --no-index --numstat` per increment is `build.gradle 1 1` (I2, I3, I4, I5), `app/build.gradle 4 4` (I4), `1 1` (I5), `2 2` (I6), `4 4` (I7), `1 1` (I8 to I12), `ci.yml 8 7` (I13, hunks `@@ -17 +17 @@`, `@@ -19,2 +19,3 @@`, `@@ -22 +23 @@`, `@@ -27 +28 @@`, `@@ -33 +34 @@`, `@@ -41 +42 @@`), I14 `build.gradle 9 9`, `app/build.gradle 8 8`, `code-location.md 3 3`; after I14 the AC-16 sweep finds **no** hit in the three build files and the AC-22 (b) grep only the four lines of L10; the YAML parse of the I13 file prints the values in I13 step 5; the 34 changed lines of I14 in the two build files all contain `//`. `oldtext_check.py` (4.0) run on a `git archive HEAD` copy prints `ALL OK`; `gradlew_block.py` run on a synthetic generated copy (the start `gradlew` without lines 116-127) prints all `OK` and the block SHA of L4, and `git diff --no-index --numstat` of that copy against the start file is `12	0`; the embedded tool texts of 4.0 are byte-equal to the tested copies | verified (simulation) | planner scripts in the session scratch folder |
| L12 | Local Gradle cache (informative): present KGP 2.4.21, Hilt plugin and `hilt-android` 2.60.1, Mockito 5.24.0, ByteBuddy 1.17.7, auto-service 1.1.1, `androidx.test:monitor` 1.8.0, AGP 9.5.1; absent AGP 9.5.2, KSP 2.3.14 (only the defective 2.3.13), androidx.hilt 1.4.0, Robolectric 4.18.1, Truth 1.4.5, GreenMail 2.1.15, JaCoCo 0.8.16; wrapper distributions 9.9.1 present, 9.9.2 absent. So I1, I2, I3, I6, I7, I9, I10, I12 download through the build's own path. **Amendment A3 (re-listed 2026-12-22, after Gradle's 30-day clean-up):** the jars or AARs of AGP 9.5.1 and 9.3.1 (F1, F2), KGP and stdlib 2.4.21, Dagger, `hilt-android` and the Hilt plugin 2.60.1, Mockito 5.24.0, ByteBuddy 1.17.7, auto-service 1.1.1 and monitor 1.8.0 are still there; the KSP plugin 2.3.14 and 2.3.12, `hilt-android-testing` 2.60.1, androidx.hilt 1.4.0, Robolectric 4.18.1, Truth 1.4.5, GreenMail 2.1.15, JaCoCo 0.8.16, AGP 9.5.2 and the 9.9.2 distribution are absent. No step depends on the cache: Gradle fetches what is missing and verifies it; an artifact without an entry is the writer pass's business | verified | listing of the cache folders (no path written here) |
| L13 | Cached `monitor-1.8.0.aar` has **no** `aar-metadata.properties` (so states no `minCompileSdk`) and manifest `minSdkVersion="21"`; cached `mockito-core-5.24.0.pom` depends on `byte-buddy` and `byte-buddy-agent` 1.17.7; `hilt-android-2.60.1.pom` on `kotlin-stdlib` 2.3.21 and `androidx.annotation:annotation` 1.7.1; `hilt-work-1.2.0.module` runtime deps `annotation:1.1.0`, `hilt-common:1.2.0`, `work-runtime:2.3.4`, `hilt-android:2.49` | verified (cached files; I7 re-reads the resolved artifact by checksum). Amendment A3: `monitor-1.8.0.aar` re-read on 2026-12-22 with `zip-read`, same result; the POMs of `mockito-core` 5.24.0 and `hilt-android` 2.60.1 are no longer listed in the cache (their jars are) | `zipfile`, `grep` of the cached POM/module files |
| L14 | U-068 measured: `C0`(U-068) 753, after I5 756; `receiver` 39/58 (spare 10), `compat` 18/71 (spare 3), `scheduler` 137/185; `activity` covered **alternates 199 / 189 between runs** (test-scheduling dependent); lint at I6 "33 errors (and 18 errors filtered by baseline)", baseline 26 entries; APKs `so=0`, debug 23 dex, release 1; 48 kept names, nine reflection-sensitive classes self-mapped; `extractNativeLibs` now `false` (declared); javap 61/61/52; the AC-21 invariant greps of 2.9 give 1/0/1/1/1/1 on its I5 files | verified (by reading evidence) | `sprint-024/U-068/implementation-log.md`; `…/evidence/I5-*` |
| L15 | The current `app/build/reports/jacoco/jacocoTestReport/jacocoTestReport.xml` (U-068 state): `cov_floors.py` reads **18 rules**; `compat` spare 3, `receiver` 10, `scheduler` 26, `worker` 0/16 | verified (tool run read-only) | 4.0 tools |
| L16 | (Line numbers and blobs at PLAN_HEAD; at `<start>` expected `BackupWorker.kt:344` and `RestoreWorker.kt:313`, `:402`, blobs `523c77a1…`, `1a6a6209…`, texts unchanged: Amendment A3.) U-067: check lines `BackupWorker.kt:332` (16 spaces) and `RestoreWorker.kt:311`, `:399` (20 spaces), each `currentCoroutineContext().ensureActive()`, with context lines `val item = msgs[currentRestoredItem]` (`:313`) and `val values = items[currentRestoredItem]` (`:401`); blobs `eb535f5c`, `ffa9c57e`; NEW3 = `BackupWorkerLoopCancellationTest`, `RestoreWorkerIntegrationTest`, `RestoreWorkerCheckpointTest` (31 cases at U-067); the six expected failing sets of `mutation-log.md:82-87` | verified | `git grep -A2`; U-067 plan `:298-305`, `:948-955`; mutation log |
| L17 | U-069 (plan iteration 3 with Amendment A4; Record 19 ruling 47): E-G1 replaces the note at `app/build.gradle:579` and E-G2 the floor line `:586` with `                minimum = <F> // MEASURED <P>% (<c>/<t> lines, <YYYY-MM-DD>, U-069); floor is the highest 0.05 step that leaves one spare line at this size`, expected `<F>` = `0.90`, `10/10` (the fixed worker's class has 10 line entries; U-069 iteration 2 wrote 0.95, corrected by ruling 47); both edits are in place, so no line this plan names moves. `worker` holds only `BackupTriggerWorker` plus generated classes JaCoCo filters (`@DaggerGenerated`). Test `ic1_hiltWiring_assistedFactoryIsBoundUnderThePersistedClassName` reads `<Name>_AssistedFactory`, `<Name>_HiltModule` and `bind`; U-069's AC-9 tests use `ShadowLog`; Amendment A4's test reaches WorkManager's work spec by reflection. **Derived:** at 10 lines, `⌈0.90·10⌉ = 9`, **one spare line** (also one at 16 lines, `⌈0.90·16⌉ = 15`): one more uncovered or newly counted uncovered line is absorbed, a second fails the gate | verified (plan read; arithmetic) | U-069 plan `:124`, `:1038-1056`, `:1572`, `:785-811`, `:1511-1516`; story Implementation Notes (ruling 47) |
| L18 | U-074 adds tests to `RestoreWorkerIntegrationTest` and `RestoreWorkerCheckpointTest` (R1 to R8, C1, C2) and leaves U-067's check lines alone ("The new call sits inside the catches, not on the check lines"); U-070 edits `service`, `preferences`, `mail`; neither edits a build file | verified (stories and plan read) | U-074 story AC-2, AC-3, AC-11, Affected Code; U-070 plan `:86-87`, `:3986` |
| L19 | Risk 9 sites (Kotlin "annotation is currently applied to the value parameter only"): `MainViewModel.kt:55`, `WorkManagerScheduler.kt:80` (`:81` before U-068 I5), `SharedPreferencesCheckpointStore.kt:49`, `WorkerEngineFactory.kt:61`, each `    @ApplicationContext private val context: Context` (once per file). U-067 I7 recorded 6 `w:` lines, 4 of them these | verified | `git grep` on HEAD; `sprint-023/U-067/evidence/I7-kotlinc.txt` |
| L20 | TLS: `DefaultTrustedSocketFactoryJdkProviderTest` has `@ConscryptMode(OFF)` `:140`, `@LooperMode(LEGACY)` `:141`, the `@Before checkIsolationGuards()` whose failure messages start `A1-G3`, `A1-G1`, `A1-G3 (via factory static init)`; the exact-list tests are in `DefaultTrustedSocketFactoryHardeningTest` (`containsExactlyElementsIn(ALLOWED_CIPHERS_…)`) and `…JdkProviderTest` (`…areExactlyTheAllowedList…`). No test uses `TextLayoutMode`, `shadows-httpclient` or `org.apache.http` (Robolectric 4.18 removes them); `ShadowLog` is used by nothing at HEAD (U-069 adds it) | verified | `git grep` on HEAD |
| L21 | Tools on PATH: `python` 3.13.17 with PyYAML 6.0.2 under `-I`; `sha256sum`, `sha512sum`, `awk`, `sed`, `comm`. **Amendment A3 (re-read 2026-12-22):** `unzip` and `zipinfo` are absent since Git for Windows was replaced on 2026-11-30 (ruling 100); archives are read with Python's `zipfile` (`r8_check.py zip-list`, `zip-read`). `diff` and `cmp` are both present again and still **not used** (the product owner's decision of 2026-11-21); `node` exists and is not used | verified | `python --version`, `python -I -c "import yaml"`, `command -v` |
| L22 | `org.gradle.java.home` occurs only in prose: `.claude/CLAUDE.md:31` and `DEVELOPMENT.md:25`, `:28`, `:30`, `:49` (the last says the project "pins JDK 17 via `org.gradle.java.home`", stale since U-060) | verified | `git grep` on HEAD |
| L23 | `gradle.properties`: `org.gradle.daemon=false` (`:21`): every Gradle call of this project starts a single-use daemon, so none of its own daemons outlives a run; an idle daemon of another Gradle version or project may still be listed and is not a stop (ruling 96, Amendment A3) (the Kotlin compile daemon is not covered by this and can outlive it, row D92); `org.gradle.jvmargs` (`:20`) carries the Windows NIO flags; neither `org.gradle.caching` nor `org.gradle.configuration-cache` is set, so both caches are off at project level. I0 step 1's cache check run read-only in planning printed `caches-on=0` twice and `gradle-opts-caches=0` (the user-wide file is checked without printing its path) | verified | file read; the check run |
| L26 | `configuration.txt` section headers embed the Gradle version, a transform hash and the artifact version (U-068 `I5-configuration.txt:252`: `…\caches\9.5.1\transforms\<hash>\transformed\hilt-work-1.2.0\proguard.txt`; `:95` `…proguard-android-optimize.txt-9.0.1`). `r8_check.py normalize` reduces each to `<kind>:<artifact>`: U-068's I0 and I5 files give 28 sections, 28 keys, and `compare` prints `ALL EQUAL` (Gradle 9.5.1, AGP 9.0.1 in both; minSdk 21 → 24 changed no rule). `rules` finds all seven contract-bearing rules, the AGP `-keepattributes` with `Signature` and `RuntimeVisibleAnnotations`, and the `app:proguard-rules.pro` section byte-equal to the committed file with `-dontoptimize`. The current release outputs (U-068 state) list `configuration.txt`, `mapping.prt`, `mapping.txt`, `seeds.txt` (1,634 lines), `usage.txt` (25,582); `closure` finds 27 manifest classes in `mapping.txt`, all identity-mapped; `core` keeps 482 seeds entries (274 Tink, the worker constructors) and 1,775 usage entries (6,479 lines) | verified (tool runs on committed evidence and on build outputs, read-only) | `r8_check.py` (4.0) |
| L27 | The packaged backup descriptor: `aapt2` exists under the SDK's `build-tools/36.0.0`; `aapt2 dump resources` maps `xml/backup_descriptor` to `res/xml/backup_descriptor.xml` (debug) and to a shortened path (release, `res/mt.xml` today); `aapt2 dump xmltree --file <path>` shows two `E: exclude` elements, `domain="sharedpref"` twice, `path="credentials.xml"` and `path="pinned_certs.xml"` once each, in both APKs, equal to `app/src/main/res/xml/backup_descriptor.xml` | verified (read-only on the current APKs; the SDK path is not written) | EV-B |
| L24 | The research of 2026-11-21 carries every S2 version of the design's D1 table, so on the planning date (the same day) **no row moved** (2.1); it does not carry the three GitHub action versions (the design's D1 rows `:375-377`, read the same day, do), the Gradle 9.9.2 checksums, or several verbatim quotations AC-3 needs (2.3) | verified | research §1, §2.1, §2.2, §3.1, §6 |
| L25 | Reused read-only tools exist and are tracked: `sprint-020/U-063/evidence/tools/{sanitize.py,junit_totals.py,junit_cases.py,jacoco_pkgs.py}`, `sprint-024/U-068/evidence/tools/{sdk_dir.py,jacoco_inventory.py,jacoco_lines.py,lint_ids.py}`; this workspace's `compiled-pipeline.json` is excluded in `.git/info/exclude` | verified | `git ls-files`; `.git/info/exclude:45` |
| N1 | The Gradle 9.9.2 distribution and wrapper-jar SHA-256 values (Q-1, Q-2) | supplied (supplement Q-1, Q-2: `971fcd7150ca4ba04852c0b2ca0d2d0ab9468e14b03473eab19528809914c76b` and `621008afc4f5d59357fcf06ffa644dd5aade5e091bdc363742710445f73cdaf8`, from `downloads.gradle.org` after the `services.gradle.org` redirect, equal to `gradle.org/release-checksums/`); the download's own check and D22 verify them at I1 | 2.3; rows D18, D22 |
| N2 | The 9.9.2 `gradlew` template keeps the `case "$( uname )"` block and the `cygwin`/`msys` variables the LOCAL ADDITION block tests | needs_check | I1 step 6 (`gradlew_block.py`); row D17 |
| N3 | `./gradlew wrapper` on 9.9.2 configures this build (the root `updateDaemonJvm { toolchainPlatforms = [] }` included) | needs_check | I1 step 5; row D21 |
| N4 | KSP 2.3.14 runs on KGP 2.3.21 (C9) | needs_check | I2; row D54 |
| N5 | A13: AGP 9.5.2 accepts `compileSdkVersion`/`minSdkVersion`/`targetSdkVersion` | needs_check | I3; row D56 |
| N6 | The JaCoCo class roots of `:217-221` exist after `clean` on AGP 9.5.2 | needs_check | I3; row D55 |
| N7 | `configuration.txt`, after R8-6 normalisation, is equal section by section at every increment except the sections 2.10 allows at I3 to I6 | needs_check (I3 to I6 likely to differ in their own section, P2) | 2.10; rows D42, D43 (ruling SC-P1) |
| N8 | G4: the Hilt plugin 2.60.1 transform and `hiltJavaCompileDebug` on AGP 9.5.2 / Gradle 9.9.2 | needs_check | I4; row D59 |
| N9 | JaCoCo still reports no lines for the Hilt/androidx.hilt generated classes in `worker` (L17) after I4, I6, I12 | needs_check | rows D38, D60 |
| N10 | Risk 9: Kotlin 2.4's annotation-target default does not turn the four sites into a Hilt or KSP error | needs_check | I5; row D58 |
| N11 | F-1 rule and the six mutations hold on Kotlin 2.4.21 | needs_check | I5; rows D61 to D64 |
| N12 | androidx.hilt 1.4.0 keeps the generated names `ic1_…` reads | needs_check | I6; row D66 |
| N13 | Hilt 2.60.1 and androidx.hilt 1.4.0 change no resolved version of an S4-owned runtime library (`androidx.annotation:annotation` resolved 1.8.1 at U-060, above both POMs' 1.7.1 and 1.1.0 for the parts read) | needs_check | I4, I6 step DEP; row D31 |
| N14 | A14, A15 (Robolectric 4.18.1 offers the two modes; no `--add-opens` needed at SDK 24 and 29, and 35 since U-075, on JDK 25) | needs_check | I7; rows D68 to D70 |
| N15 | A21 on the artifact Gradle resolves at I7 | needs_check | I7 step 6; row D74 |
| N16 | The Conscrypt that Robolectric 4.18.1 brings leaves U-066's exact-list results unchanged | needs_check | I7; row D72 |
| N17 | The `android-all` artifacts Robolectric 4.18.1 resolves (names, versions) | needs_check | I7 step 7; row D73 |
| N18 | ByteBuddy 1.17.7 Java 25 support statement (Q-9) | verified (supplement Q-9: Byte Buddy's release notes, 1.17.5, 30 March 2025, ASM 9.8 "to support Java 25"; the Mockito 5.24.0 entry is silent); the resolved Byte Buddy version is still read at I8 | I8; row D76 |
| N19 | JaCoCo 0.8.16 class inventory equals 0.8.14's | needs_check | I12; row D79 |
| N20 | A18 `ubuntu-22.04` still offered (Q-10) | needs_check (orchestrator) | I13; row D83 |
| N21 | `lintVitalRelease` (inside `assembleRelease`) on AGP 9.5.2 finds no new fatal issue | needs_check | I3; row D51 |
| N22 | Gradle 9.9.2's writer output parses as the same schema and the U-060 proof can compare it | needs_check | I2 onward; row D28 |
| P1 | Gradle's user guide says the `wrapper` task must run a second time to update the jar (Q-12) | verified (supplement Q-12: a single run updates `gradle-wrapper.properties` only) | L5 and the jar-checksum check (D22) still decide |
| P2 | AGP 9.5's `proguard-android-optimize.txt` and the bumped libraries' consumer rules differ textually from today's, so `configuration.txt` differs at I3 to I6 | plausible, not verified | N7; SC-P1 |
| P3 | Kotlin 2.4 changes the default use-site target of a constructor-parameter annotation (parameter plus property) | plausible, not verified | N10 |
| P4 | Robolectric 4.18 resolves new `android-all` artifact names at test time | plausible, not verified | N17 |
| P5 | androidx.hilt 1.4.0's POM adds no runtime dependency above today's resolved versions beyond research C14's two | plausible, not verified | N13 |
| P6 | JaCoCo compares `COVEREDRATIO` after rounding to the minimum's decimals | plausible, not verified | `cov_floors.py` uses the exact (conservative) ratio |

## 2. Design (decided)

### 2.0 Principles applied

Book chapters are cited as commonly given; I did not re-read them in this session.

- **One change per increment, each integrated and green** (Humble and Farley, *Continuous Delivery*, ch. 1 "deliver
  small changes" and ch. 3 on continuous integration). Every increment changes one component and is committed only with
  all four gates green, so `git bisect` over the story lands on one version bump and `git revert` newest-first is the
  rollback (D19). The known weakness of one-factor-at-a-time is that it hides interactions; the design's order handles
  the one interaction that matters (Kotlin 2.4 needs Hilt 2.60, not the reverse: I4 before I5).
- **Fitness functions as gates** (Ford, Parsons and Kua, *Building Evolutionary Architectures*, ch. 2). The four gates,
  the per-package floors, the manifest invariants, the R8 kept-name set, the `.so` count, the class-file majors, the KSP
  file list and the verification-metadata additions-only proof are executable checks run at every increment, each
  against the I0 record and the previous increment (2.7 says what each one can and cannot show).
- **Characterisation tests are the oracle, never the variable** (Feathers, *Working Effectively with Legacy Code*,
  ch. 13). No test is edited, loosened or skipped; a toolchain move that changes a test's result is either a regression
  or an environment difference, and is investigated as such (U-066's exact-list tests above all; Scope Concern 4).
- **Mutation analysis re-run, not only the tests** (DeMillo, Lipton and Sayward, "Hints on Test Data Selection", IEEE
  Computer, 1978). The Kotlin raise can change how the three cancellation checks bind; U-067's six mutants show the
  tests still tell the fixed code from the broken one under Kotlin 2.4 (I5).
- **Write-ahead logging for every temporary edit** (Mohan et al., "ARIES", ACM TODS 1992: log before you change,
  so recovery knows what to undo). Each mutation and each probe copy-in has an `APPLYING` line before the edit and a
  `restored`/`removed` line after the hash proof; recovery reads the log (4.M, 4.P).
- **Supply-chain pinning with a monotone ratchet** (Gradle user guide, "Verifying dependencies"; the additions-only
  rule of DES-013 D4). The verification file only grows, by Gradle's own writer, and the U-060 semantic proof is the
  arbiter; the wrapper distribution is pinned by `distributionSha256Sum` and the jar by its published hash.
- **Evidence hierarchy for compatibility** (the U-060 SC-5 method, design D3 step 2). Primary sources bind (the
  chosen Gradle's compatibility page, the AGP release notes); secondary sources are checks (Kotlin table, KSP and Dagger
  notes, Robolectric table). Where they disagree the gap is named (G1 to G6) with its detector, and the build decides.

### 2.1 Latest stable re-resolved on the planning date (AC-2; D1a)

Planning date 2026-11-21 (the date of the supplied research, ruling 30). "File:line" is the start state as read at
PLAN_HEAD; I0 re-reads each line (`oldtext_check.py`). Source abbreviations: MC = Maven Central `maven-metadata.xml`,
GM = Google Maven `maven-metadata.xml` (research header). **Result: no row moved**, so D1a rules 2 and 3 are not
applied; rule 4 (no pre-release) and rule 5 (no defective release) are applied where named; rule 6 has no case.

| # | Component | At `<start>` | Newest stable, 2026-11-21 (published) | Source | Target | D1a | Increment |
|---|-----------|--------------|---------------------------------------|--------|--------|-----|-----------|
| 1 | Gradle wrapper | 9.5.1 `gradle/wrapper/gradle-wrapper.properties:4` | 9.9.2 (2026-11-19) | https://services.gradle.org/versions/current ; https://docs.gradle.org/9.9.2/release-notes.html | 9.9.2 | none moved | I1 |
| 2 | AGP | 9.0.1 `build.gradle:10` | 9.5.2 (2026-11-20) | GM `com/android/tools/build/gradle` ; https://developer.android.com/build/releases/agp-9-5-0-release-notes | 9.5.2 | rule 4: 9.6.0-alpha05 excluded | I3 |
| 3 | Kotlin Gradle plugin | 2.3.21 `build.gradle:14` | 2.4.21 (2026-10-08) | MC `org/jetbrains/kotlin/kotlin-gradle-plugin` ; https://kotlinlang.org/docs/releases.html | 2.4.21 | rule 4: 2.5.0-RC excluded | I5 |
| 4 | `kotlin-stdlib` | 2.3.21 `app/build.gradle:117` | 2.4.21 | MC `org/jetbrains/kotlin/kotlin-stdlib` | 2.4.21 (= plugin) | — | I5 |
| 5 | KSP plugin | 2.3.6 `build.gradle:17` | 2.3.14 (2026-11-13) | MC `com/google/devtools/ksp/com.google.devtools.ksp.gradle.plugin` ; https://github.com/google/ksp/releases/tag/2.3.14 | 2.3.14 | rule 5: 2.3.13 "Defect in release" excluded | I2 |
| 6 | Hilt Gradle plugin | 2.59.2 `build.gradle:21` | 2.60.1 (2026-07-06) | MC `com/google/dagger/hilt-android-gradle-plugin` ; https://github.com/google/dagger/releases/tag/dagger-2.60.1 | 2.60.1 | — | I4 |
| 7 | `hilt-android`, `hilt-compiler` (ksp, kspTest), `hilt-android-testing` | 2.59.2 `app/build.gradle:182`, `:183`, `:187`, `:186` | 2.60.1 | MC `com/google/dagger/…` | 2.60.1, all five identical | — | I4 |
| 8 | `androidx.hilt:hilt-work`, `hilt-compiler` | 1.2.0 `app/build.gradle:184`, `:185` | 1.4.0 (2026-07-01) | GM `androidx/hilt/hilt-work` ; https://developer.android.com/jetpack/androidx/releases/hilt | 1.4.0 | — | I6 |
| 9 | JaCoCo | 0.8.14 `app/build.gradle:212` | 0.8.16 (change history 2026-10-24, pom 2026-10-26) | MC `org/jacoco/org.jacoco.core` ; https://www.jacoco.org/jacoco/trunk/doc/changes.html | 0.8.16 | rule 4: 0.8.17 snapshot excluded | I12 |
| 10 | SDK Build Tools | none declared; CI `ci.yml:30` 36.0.0 | 37.0.0 newest package; AGP 9.5 minimum and default 36.0.0 | https://dl.google.com/android/repository/repository2-3.xml ; agp-9-5-0 notes | 36.0.0, unchanged (D1 `:373`: REQ-015 asks for "the SDK Build Tools version that the chosen AGP requires") | — | I13 (comments) |
| 11 | `actions/checkout` | v4 `ci.yml:17` | v7 (7.0.1) | https://github.com/actions/checkout/releases (design D1 `:375`, read 2026-11-21) | v7 | major tag kept | I13 |
| 12 | `actions/setup-java` | v4 `ci.yml:22` | v6 (6.3.0) | https://github.com/actions/setup-java/releases (D1 `:376`) | v6 | — | I13 |
| 13 | `actions/cache` | v4 `ci.yml:33`, `:41` | v6 (6.1.0) | https://github.com/actions/cache/releases (D1 `:377`) | v6 | — | I13 |
| 14 | `junit:junit` | 4.13.2 `app/build.gradle:159` | 4.13.2 (2021-02-13) | MC `junit/junit` | unchanged | — | none (recorded) |
| 15 | Robolectric | 4.15.1 `app/build.gradle:160` | 4.18.1 (2026-11-18) | MC `org/robolectric/robolectric` ; https://robolectric.org/compatibility_table/ | 4.18.1 | — | I7 |
| 16 | `mockito-core` | 5.18.0 `app/build.gradle:163` | 5.24.0 (2026-09-23) | MC `org/mockito/mockito-core` | 5.24.0 (ByteBuddy 1.17.7, L13) | — | I8 |
| 17 | Truth | 1.4.4 `app/build.gradle:161` | 1.4.5 (2025-09-10) | MC `com/google/truth/truth` | 1.4.5 | — | I9 |
| 18 | `greenmail-junit4` | 2.1.3 `app/build.gradle:173` | 2.1.15 (2026-10-25) | MC `com/icegreen/greenmail-junit4` | 2.1.15 | — | I10 |
| 19 | auto-service | 1.0 `app/build.gradle:166` | 1.1.1 (2023-06-12) | MC `com/google/auto/service/auto-service` | 1.1.1 | — | I11 |

If the orchestrator's supplement (2.3) reports a newer non-pre-release for any row, row D14 applies: a newer patch is
taken by substituting only the version token in that increment's edit and in the I14 texts that name it, the
component's constraint rows are re-checked, and the substitution is recorded; a newer minor or major stops before I1
for an SA amendment (D1a rule 3 needs a re-read of every constraint it takes part in). The supplement reports no newer
version for any row (Q-10 re-confirms the three action versions).

**D1a resolution of the two facts the supplement adds (iteration 2).**

*(a) AGP 9.5.2, which no Android page yet describes.* Facts (supplement Q-3, Q-4, fetched 2026-11-21): the about-agp
table row reads `9.5 | 9.6.0`; the AGP 9.5 release notes' table gives Gradle `9.6.0 | 9.6.0`, SDK Build Tools
`36.0.0 | 36.0.0`, JDK `17 | 17`, and maximum API level 37; the notes have a heading for 9.5.1 and **no entry for 9.5.2**;
neither page names 9.5.2; Gradle 9.9.2's page says it is tested with AGP "9.0 through 9.5.0-alpha10". The version
research of the same day lists 9.5.2 as published on Google Maven on 2026-11-20 and newest non-pre-release (9.6.0-alpha05
is the newest pre-release). The design's rule D1a (`:439-453`), quoted:
> 1. Each story re-resolves only its own rows, from the same sources, on its planning date, and records date, version and URL (REQ-015 AC-1, REQ-016 AC-1).
> 4. Never a pre-release: […] AGP 9.6.0-alpha […]
> 5. Never a release its vendor marks defective. KSP 2.3.13 is the precedent.

and REQ-015's definition (`:95-96`): "'Latest stable' means the newest non-pre-release version on Maven Central, Google
Maven, or the Gradle plugin portal on the date the implementing story is planned." The source D1 names for this row is
"GM `com/android/tools/build/gradle`" (`:365`). 9.5.2 is a non-pre-release on that source and its vendor has not marked
it defective; D1a has no rule that excludes a release whose notes are not yet published, and the design already
foresees exactly this case as gap G5 ("AGP 9.5.2 has no release notes (§6.1) | Build; F1", `:734`) with F1 "AGP 9.5.2 →
9.5.1 | 9.5.1 has notes" (`:766`). **Decision: the target stays 9.5.2; D1a decides it, so no question is open.** The
record states that the release notes describe 9.5.1 and not 9.5.2 on the planning date, and that Gradle 9.9.2's tested
range ends at a 9.5.0 alpha (G1). **Consequence for F1:** F1 stays as the design words it, 9.5.2 → 9.5.1, taken (by
stop and report) on an AGP-originated error or a 9.5.2-only regression at I3 or later; 9.5.1 is the version the notes
describe and is in the local Gradle cache (L12). (Had 9.5.1 been the target, F1 would have had no lower patch inside
9.5 and would have become an SA amendment; that is one reason the design's value is kept.)

*(b) Kotlin 2.4.21's documented maxima.* Q-5's table cell, exact: `2.4.20–2.4.21 | 7.6.3–9.7.0 | 8.5.2–9.3.1` (columns
"KGP version | Gradle min and max versions | AGP min and max versions"); below it the page says that Gradle and AGP
versions up to the latest releases can also be used, with the caution that deprecation warnings may appear or some new
features might not work. Gradle 9.9.2 and AGP 9.5.2 are above both maxima. This does not move a row under D1a (it is a
compatibility statement, not a version); it is recorded in the compatibility reading as gap **G2**, the known gap
fallback **F2** exists for (Gradle 9.7.0 and AGP 9.3.1, both inside Kotlin's documented range), with its detector:
KGP-originated warnings are debt, a KGP-originated error naming a Gradle or AGP API, version or behaviour is F2's
trigger.

### 2.2 Compatibility reading (AC-3, AC-4; design D3 steps 1 and 2)

The developer writes `$E/compatibility-record.md` at I0 step 11 from this text, the research's §3.1 and the
orchestrator's supplement, giving table values and checksums exactly and prose as the supplement states it (the
orchestrator's ruling of 2026-11-21: the stated fact, the address and the fetch date), each labelled "table value",
"checksum" or "stated fact"; nothing is called verbatim that is not, and nothing is paraphrased beyond the supplement's
own wording. Its sections:

1. **Reading applied** (U-060 SC-5 method): primary and binding = the Gradle 9.9.2 compatibility page and the AGP 9.5
   release notes (minimum Gradle, minimum JDK, Build Tools, maximum API level); secondary checks = the Kotlin Gradle
   plugin table (`https://kotlinlang.org/docs/gradle-configure-project.html`), the KSP and Dagger release notes, the
   Robolectric compatibility table (`https://robolectric.org/compatibility_table/`).
2. **The research's "newest triple that sits inside every published range" (Gradle 9.7.0 + AGP 9.3.1 + KGP 2.4.21,
   research §3.2 point 2) is contradicted** (design A17, D3 Context): the Gradle 9.7.x page, as read for U-060, lists
   Kotlin only "through 2.4.20-Beta1" and AGP "9.0 through 9.4.0-alpha03". It is not used as evidence. **F2 is "inside
   Kotlin's range", never "inside every range"** (FD-VAL-004).
3. **Quotation table**: one row per C1 to C21 with the research's text and URL, a column "in the research: quoted /
   partly quoted / values read from a table or artifact", and, for each row the plan relies on, the supplement's item
   (Q-3 to Q-9: exact for table cells and checksums, stated fact with address and fetch date for prose), with its label.
   A citation that no longer says
   what the research says is recorded as such (row D13). The research rows the plan relies on: C1, C2 (Gradle); C3, C4,
   C5, C6, C20 (AGP); C7, C8 (Kotlin); C9, C12 (KSP); C10, C11, C13 (Dagger); C14 (androidx.hilt); C15, C16
   (Robolectric); C17 (JaCoCo).
4. **Residual gaps, verbatim from D3 (`:728-735`; the design's own text), with their detection and the planning-date
   re-read from the supplement:**

   | Gap | What the sources say | Detection | Re-read on 2026-11-21 |
   |-----|----------------------|-----------|-----------------------|
   | G1 | The Gradle 9.9 page tests AGP "9.0 through 9.5.0-alpha10" (C2); AGP 9.5.2 is beyond that pre-release bound | Build plus `--warning-mode all`; any AGP-originated error | Q-3, stated fact at the versioned URL: "tested with the Android Gradle Plugin 9.0 through 9.5.0-alpha10" — holds |
   | G2 | KGP 2.4.21 is fully supported only up to Gradle 9.7.0 and AGP 9.3.1 (C7) | KGP-originated warnings (debt) or errors (trigger) | Q-5, table value `2.4.20–2.4.21 \| 7.6.3–9.7.0 \| 8.5.2–9.3.1` and the page's caution — holds; F2 is the fallback for it (2.1 (b)) |
   | G3 | KSP 2.3.14 is tested against AGP base 9.3.0-alpha01 (C9) | KSP tasks pass, and the KSP generated-file list equals the S2-I0 list (U-060: 49 files plus the four Hilt LazyMapKey additions) | Q-6, stated fact: six KSP-internal fixes and additions, no AGP statement — holds |
   | G4 | The Hilt Gradle plugin 2.60.1 has no statement for AGP 9.5 or Gradle 9.9 (§3.2 point 4) | `hiltJavaCompileDebug`, the ASM transform, Hilt tests, R8 C-2 | Q-7, stated fact: two bug fixes (issues 5203, 5204), no AGP or Gradle statement — holds |
   | G5 | AGP 9.5.2 has no release notes (§6.1) | Build; F1 | Q-4, stated fact: the 9.5 notes have no entry for 9.5.2 and neither Android page names it — holds (2.1 (a)) |
   | G6 | Robolectric 4.18.1 on JDK 25 without flags is not re-tested (§6.7) | D7 | Q-8, table value `4.18 \| 24 → 37 \| 9.8.2 \| 9.5.0`; the 4.18.1 notes (stated fact) name no JDK flag change — holds |

   At I14 the record gains a column "symptom seen: none / <increment and evidence file>" per gap (AC-4, last sentence).
5. **Fallbacks** (2.4) and the statement "not triggered" with the `--warning-mode all` evidence if none fired (AC-5).
6. **Ordering constraints** (depth check, criterion 8): which component constrains which, the source, and what happens
   if a statement does not hold:

   | Edge | Source | Order it decides | If the statement does not hold |
   |------|--------|------------------|--------------------------------|
   | AGP 9.5 needs Gradle ≥ 9.6.0 | C3; Q-4 table value `9.5 \| 9.6.0` | I1 before I3 | D13: stop before I1 |
   | Gradle 9.9 tests AGP 9.0 | C2; Q-3 | I1 can build on AGP 9.0.1 | D26 detects it |
   | KSP is independent of the Kotlin version since 2.3.0 | C9 | I2 before I5 | D54: the pre-specified reorder |
   | An older KSP under a newer AGP is the riskier pairing (2.3.10 fixed R-class resolution with AGP 9 built-in Kotlin) | design S2 table (`:565`), C9 | I2 before I3 | — (an order choice; the build detects) |
   | Hilt 2.60 is built with Kotlin 2.3.21 | C11 | I4 before I5 | D59, D35 |
   | Kotlin 2.4 metadata needs Hilt 2.60 (Hilt 2.59.2 fails on it) | C10, C11 | I5 after I4 | F4 |
   | androidx.hilt 1.3 and newer need minSdk 23 | C14 | I6 after S1 | — (S1 is done) |
   | Robolectric 4.18 runs no test below SDK 24 | C15; Q-8 | I7 after S1 | — (S1 is done) |
   | JaCoCo last among build changes, so a coverage change from JaCoCo itself is isolated | design S2 table (`:572`) | I12 after I11 | — |

   Every edge has a build-time detector, so the supplement's items change the compatibility record and the D13 stop,
   never the order.

### 2.3 What the orchestrator supplied, and what is still needed (nobody here fetches)

`sdlc/artifacts/build/research/2026-11-21-u071-quote-supplement.md` (`$SUPP`, commit `c9b3954d`) supplies Q-1 to Q-12
in the orchestrator's ruled form: checksums and table cells exact, prose as the stated fact with the page's address and
the fetch date (2026-11-21). The table below keeps iteration 1's request columns and adds what was supplied. **Q-13 to
Q-17 are new (depth check): needed before I3** (row D44): without them an I3 difference that only those notes would
explain stops the story. Q-18 is optional. **Iteration 3:** Q-13 to Q-17 are now supplied (row below; commit
`0c99149e`); Q-18 was not fetched and stays optional.

| Id | Supplied (supplement) |
|----|-----------------------|
| Q-1, Q-2 | 9.9.2: `971fcd71…9914c76b` (bin.zip), `621008af…5f73cdaf8` (wrapper jar), in full in N1; URLs `https://downloads.gradle.org/distributions/gradle-9.9.2-bin.zip.sha256` and `…-wrapper.jar.sha256` (the `services.gradle.org` address redirects there); equal to `https://gradle.org/release-checksums/`. F2: 9.7.0 `84fbba45c7f4c64abc77460e1c00f541e9f960e3c7ed2538f1ede19eacd873ae` (bin.zip), `7a9ce74cff467ca1bf60a4fcd9f05185acceda4d0f382434d393e17864262c5d` (wrapper jar) |
| Q-3 | Table value `25 \| 9.1.0 \| 9.1.0 and after`; stated facts: JVM 17 to 27 to run Gradle; tested with Kotlin 2.0.0 through 2.5.0-Beta1; tested with AGP 9.0 through 9.5.0-alpha10 |
| Q-4 | Table values `9.5 \| 9.6.0`; Gradle `9.6.0 \| 9.6.0`, SDK Build Tools `36.0.0 \| 36.0.0`, JDK `17 \| 17`; stated facts: maximum API 37; a 9.5.1 heading, no 9.5.2 entry, no Android page names 9.5.2 |
| Q-5 | Table value `2.4.20–2.4.21 \| 7.6.3–9.7.0 \| 8.5.2–9.3.1`; stated fact: newer Gradle and AGP allowed with a caution |
| Q-6 | Stated facts: 2.3.14's six KSP-internal changes (incl. the fix for 2.3.13's concurrent-run regression and the incremental skip when no file is dirty); 2.3.13 carries "Defect in release" (issue 3286) |
| Q-7 | Stated facts: 2.60.1 fixes issues 5203 (compiler options such as `fastInit`) and 5204 (`@CanIgnoreReturnValue` import) |
| Q-8 | Table value `4.18 \| 24 → 37 \| 9.8.2 \| 9.5.0`; Java 21 for API 37; stated facts of 4.18.1, including "content providers are now installed for lazily created applications" |
| Q-9 | Stated facts: the Mockito 5.24.0 entry says nothing about Java 25 or Byte Buddy; Byte Buddy's notes, 1.17.5 (30 March 2025): ASM updated to 9.8 to support Java 25 |
| Q-10 | Stated fact: `ubuntu-22.04` listed without a deprecation note; latest checkout v7.0.1, setup-java v6.3.0, cache v6.1.0 (day and month shown, no year) |
| Q-11 | Stated facts: 0.8.16 (2026/10/24): Java 27, experimental Java 28, platform class loader instrumentation, ASM 9.11.1; no filter change listed |
| Q-12 | Stated fact: a single `wrapper` run updates only `gradle-wrapper.properties`; run it a second time for all files |
| Q-13 to Q-17 (iteration 3) | Table values: Gradle minimum and default 9.3.1 (9.1), 9.4.1 (9.2), 9.5.0 (9.3), 9.6.0 (9.4, 9.5); SDK Build Tools `36.0.0 / 36.0.0` and JDK `17 / 17` for all five; KGP row `2.2.10 / 2.2.10` on 9.1 and 9.2 only. Stated facts: no page has a "Behavior changes" or "Breaking changes" section; 9.1 R8 repackages classes it may rename into the unnamed package by default (`-dontrepackage` turns it off); 9.2 wildcard `-keepattributes` patterns no longer keep the three `RuntimeInvisible…Annotations` attributes; 9.3 a new `analyzeReleaseR8Config` task, an `optimization` block (the earlier DSL still supported) and `src/<variant>/keepRules/*.keep`; 9.4 `android.newDsl.optOut`, a dynamic-feature variant warning; 9.5 experimental backup tests (off by default); no item on lint, unit tests, KSP, built-in Kotlin, the manifest merger, BuildConfig or R generation. How each bears on I3: 2.11 |

New items, needed before I3:

| Id | What | URL | Why |
|----|------|-----|-----|
| Q-13 | AGP 9.1 release notes: the "Behavior changes" entries and every entry that changes a default value (DSL, `android.*` property, lint, unit-test option, packaging, R8) | https://developer.android.com/build/releases/agp-9-1-0-release-notes | I3 crosses four minor versions; an I3 difference in the APK entries, manifests, R8 sections, coverage or lint is classified against these entries (2.8, D44) |
| Q-14 | The same for AGP 9.2 | https://developer.android.com/build/releases/agp-9-2-0-release-notes | as Q-13 |
| Q-15 | The same for AGP 9.3 | https://developer.android.com/build/releases/agp-9-3-0-release-notes | as Q-13 |
| Q-16 | The same for AGP 9.4 | https://developer.android.com/build/releases/agp-9-4-0-release-notes | as Q-13 |
| Q-17 | The same for AGP 9.5 (9.5.0 and 9.5.1) | https://developer.android.com/build/releases/agp-9-5-0-release-notes | as Q-13 |
| Q-18 | (optional) Gradle's upgrade guide entries for 9.6 to 9.9 that change a default or a behaviour of tasks this build runs (test, JaCoCo, wrapper, dependency verification) | https://docs.gradle.org/9.9.2/userguide/upgrading_version_9.html | only if an I1 difference needs a source; without it an unexplained I1 difference stops (D26) |

The original request table of iteration 1 (what was asked and why the research did not suffice) follows for the record
only. Its word "verbatim" is superseded by the orchestrator's ruling: the answers are in the ruled form above, and the
record labels them so.

| Id | What | URL | Needed by | Why the research does not suffice |
|----|------|-----|-----------|-----------------------------------|
| Q-1 | SHA-256 of `gradle-9.9.2-bin.zip` | https://services.gradle.org/distributions/gradle-9.9.2-bin.zip.sha256 | I1 (`--gradle-distribution-sha256-sum`) | not in the research |
| Q-2 | SHA-256 of `gradle-9.9.2-wrapper.jar` | https://services.gradle.org/distributions/gradle-9.9.2-wrapper.jar.sha256 | I1 (AC-6 (c)) | not in the research |
| Q-3 | Gradle 9.9.2 compatibility page, versioned: verbatim the Java table row for Java 25, the sentence on the JVM range for running Gradle, the Kotlin "tested with" sentence, the AGP "tested with" sentence | https://docs.gradle.org/9.9.2/userguide/compatibility.html | I0 (AC-3) | C1 and C2 cite `/current/`; C1's Java 25 row is paraphrased |
| Q-4 | AGP: verbatim the about-agp table row giving AGP 9.5's minimum Gradle; the AGP 9.5 release notes' minimum JDK, SDK Build Tools minimum and default, and the maximum API level statement; whether 9.5.2 is now listed | https://developer.android.com/build/releases/about-agp ; https://developer.android.com/build/releases/agp-9-5-0-release-notes | I0 (AC-3), I13 (AC-15 (b), (c)) | C3 gives table values only; C4 quotes only the API sentence |
| Q-5 | Kotlin: verbatim the table row(s) for KGP 2.4.20 to 2.4.21 (Gradle and AGP ranges) and the full sentence "You can also use Gradle and AGP versions up to the latest releases …" without the ellipsis | https://kotlinlang.org/docs/gradle-configure-project.html | I0 | C7 gives values and an elided quote |
| Q-6 | KSP: verbatim the 2.3.14 release notes, and the "Defect in release" mark on 2.3.13 | https://github.com/google/ksp/releases/tag/2.3.14 ; …/tag/2.3.13 | I0 | C9 cites 2.3.0, 2.3.10, 2.3.12 and repository files of the 2.3.14 tag only |
| Q-7 | Dagger: verbatim the 2.60.1 release notes | https://github.com/google/dagger/releases/tag/dagger-2.60.1 | I0 | C10, C11, C13 quote 2.59, 2.59.1, 2.60 only |
| Q-8 | Robolectric: verbatim the compatibility-table row for 4.18 (SDK range, JDK notes) and the 4.18.1 release notes | https://robolectric.org/compatibility_table/ ; https://github.com/robolectric/robolectric/releases/tag/robolectric-4.18.1 | I0 | C15 paraphrases the table row; only 4.18's notes are quoted |
| Q-9 | ByteBuddy Java 25 support at 1.17.7 (Mockito 5.24.0): verbatim from the Mockito or ByteBuddy release notes | https://github.com/mockito/mockito/releases ; https://github.com/raphw/byte-buddy/releases | I0 (record), I8 (AC-13) | research §6.8: not re-checked |
| Q-10 | GitHub-hosted runners: verbatim that `ubuntu-22.04` is still offered (A18); optionally re-confirm checkout 7.0.1, setup-java 6.3.0, cache 6.1.0 as newest non-pre-release | https://github.com/actions/runner-images ; the three releases pages | I13 (AC-15 (d)) | not in the research (the design's D1 rows carry the versions) |
| Q-11 | (optional) JaCoCo 0.8.16 entry, verbatim, if the record wants more than C17's sentence | https://www.jacoco.org/jacoco/trunk/doc/changes.html | — | C17 is verbatim already |
| Q-12 | (optional) Gradle user guide, "Upgrading the Gradle Wrapper": the sentence on running the `wrapper` task a second time | https://docs.gradle.org/9.9.2/userguide/gradle_wrapper.html | — | P1; the procedure stands on L5 and D22 without it |

If F2 fires, the 9.7.0 checksums are already supplied (Q-1, Q-2 row above); the Gradle 9.7 compatibility page is read
by the orchestrator then (the supplement says so).

### 2.4 Fallbacks (AC-5; design D3 steps 3 to 5) — stop and report when one fires

**The binding rule** (orchestrator, Implementation Notes "Fallbacks", stricter than D3 step 5): when a fallback's trigger
is met, the developer records the error verbatim, restores the increment's working changes (`rs
<the increment's files> gradle/verification-metadata.xml`, 4.0), writes the log entry and
**stops**. The orchestrator records the flag for the product owner (F2 and F4 with their Part B consequence) and
authorises resumption; the developer then re-runs the increment in full, including D5, with the fallback edit below.
Never taken: a JDK change, a version below today's, a pre-release. A failure F1 to F5 do not cover stops the story for
an SA amendment (below today's version or the JDK: the product owner's decision). A checksum mismatch on an unchanged
artifact is a stop, never re-written (INT-001).

| Fallback | Trigger (verbatim error required) | Pre-specified edit on resumption | Re-run |
|----------|-----------------------------------|----------------------------------|--------|
| F1 | An AGP-originated error (`com.android.build.*`) or a 9.5.2-only regression at I3 or later | `build.gradle`: `'com.android.tools.build:gradle:9.5.2'` → `'com.android.tools.build:gradle:9.5.1'` | I3 in full |
| F2 | A KGP- or KSP-originated error that names a Gradle or AGP API, version or behaviour | Gradle 9.9.2 → 9.7.0 (the I1 procedure with `9.7.0` and the supplied 9.7.0 checksums) and AGP → `9.3.1` | I1, then I3, each in full |
| F3 | A KSP-originated error (`com.google.devtools.ksp.*`) not covered by the reorder (row D54) | `'…ksp.gradle.plugin:2.3.14'` → `'…ksp.gradle.plugin:2.3.12'` (never 2.3.13) | I2 (or I5 if reordered) |
| F4 | Hilt 2.60.1 or KSP rejects Kotlin 2.4 metadata at I5 | I5's two Kotlin edits are not made (Kotlin stays 2.3.21, Hilt 2.60.1 kept); I5 then commits nothing for Kotlin and its mutations are not run (no Kotlin change to guard) | — (the SA rewrites I14's Kotlin texts) |
| F5 | Robolectric 4.18.1 cannot run the suite on JDK 25 even with the D7 flags | `'org.robolectric:robolectric:4.18.1'` → `'org.robolectric:robolectric:4.17'`; E7.2's text names 4.17 | I7 in full |

After a fallback, every later text of section 3 that names the fallen-back version is adapted by substituting the
version token only; the orchestrator's resumption note lists the substitutions.

### 2.5 Decisions and trade-offs

| Decision | Gained | Gives way | Not chosen | Why |
|----------|--------|-----------|------------|-----|
| Run the `wrapper` task twice (on 9.5.1, then on 9.9.2), re-applying the block after each (I1) | The jar and scripts are 9.9.2's own, so AC-6 (c) can compare the jar with the published 9.9.2 hash | One more short Gradle run; the block is re-applied twice | (a) one run as the design writes it; (b) U-060's bootstrap: hand-edit the properties first | (a) leaves the 9.5.1 jar (L5) and AC-6 (c) fails; (b) is a hand edit of a generated file, which AC-6 (a) reviews against "only what the generator changes" |
| `clean` in every gate run, and the gate run carries `--warning-mode all` | Coverage after an AGP or Kotlin change is never measured on stale classes (U-060's stale Kotlin directory); one run gives both the gate and the warning record | About 3 extra minutes per gate | `clean` only after AGP/Kotlin; a separate warning-mode run | Uniform commands remove a class of mistakes; a separate run adds 11 Gradle runs for the same information |
| The same evidence set at every increment (STD, 4.0) | Every commit list is derivable from one rule; every comparison is available at every increment | About 27 small files per increment | Evidence only where an AC names it | Plan-review B-4 of U-068 (a list naming a file no step writes) cannot recur |
| A throwaway provider probe at I0 and I7 (4.P) | AC-12 (d)'s "both lists" exist whether or not a test fails; design D7 item 5's "environment probes" are run | A file copied into `app/src/test` twice for one targeted run each, under a write-ahead protocol | (a) no probe; (b) re-adding U-063's helper smoke test | (a) leaves only Truth's failure message, which shows the allow-list and the filtered result but not the provider's default-enabled set; (b) depends on fixtures whose API may have moved since U-063 (SC-P2) |
| R8 compared at six levels (R8-1 to R8-6, 2.10) with ruling SC-P1 applied per normalised section | A changed rule is accepted only in the raised component's own section, and only while the kept classes, the manifest closure, the member-level seeds and the contract-bearing rules all hold; path and version noise in section headers cannot stop the story (I1, I2) | Six more evidence files per increment and one tool; a seeds difference from regenerated code stops for a decision (R20) | (a) iteration 1's raw-text equality of `configuration.txt`; (b) class names in four prefixes only | (a) stops at I1 on the Gradle version in every header and cannot judge "every changed rule" (contract-verification B-2); (b) cannot see Tink's protobuf fields, worker constructors or manifest classes outside the prefixes (B-1) |
| Increments, not one raise | Every failure has one suspect; the verification additions can be attributed to one group (D5 step 5) | 14 commits, 71 Gradle runs, six sessions; two intermediate pairings no vendor table lists jointly (Gradle 9.9.2 with AGP 9.0.1 at I1; AGP 9.5.2 with Kotlin 2.3.21 at I3 and I4), each guarded by D26 and D35 | One raise of all versions in one commit | With twelve suspects per failure `git bisect` is useless and the group review cannot attribute an artifact; the design and REQ-015 "Increments" bind it anyway |
| Versions stay inline; no version catalog | The exact-text edits stay valid (L11, `oldtext_check.py`); the AC-16 sweep and AC-23's file set apply unchanged | Version tokens stay spread over two build files and their comments | Moving to `gradle/libs.versions.toml` (it does not exist, research §2.1) | A catalog is a refactoring with its own characterisation (resolved classpaths equal before and after); in this story it would be a second change in every increment. Suitable after S4, as its own story |
| Verification stays additions-only (D5) | No checksum can be removed or altered unseen: the set proof detects tampering with a recorded entry (INT-001) | The file keeps the old 9.0.1-era AGP and 2.3.x Kotlin entries and grows by several hundred; a clean-up needs its own story. **What it does not protect:** `verify-signatures` is `false` (L8), so the writer records whatever the repository serves during the pass (trust on first use: it protects against later substitution, not a bad first fetch; the trusted network and the group review are the only guard there); the two `<trust … regex="true"/>` lines exempt `-javadoc.jar` and `-sources.jar`; `android-all` jars are checked against `.sha512` files from the same host (integrity in transit only) | Wholesale regeneration; turning signature verification on | Regeneration makes a removed or altered checksum invisible to the proof; signatures would need a keyring for every group, which no requirement asks for (a recommendation for later) |
| Caches off on every comparison run | No comparison depends on a developer's user-wide settings (`clean` does not stop `FROM-CACHE` outputs) | Nothing: both caches are off at project level (L23) | Relying on the defaults | `.claude/CLAUDE.md` warns that a user-wide `gradle.properties` replaces project settings; G, ENF, TR, L, DEP and the up-to-date runs pass `--no-build-cache --no-configuration-cache`; WP carries only the design's flags (the one pass of I14 also the forced refresh and `--max-workers=2`, ruling 136), so I0 step 1 proves no `gradle.properties` turns a cache on (D94). **The forced refresh does not touch this rule** (Amendment A3): it concerns the dependency cache (which files are fetched and checked), not the build cache or the configuration cache (reused task outputs). No comparison reads WP's outputs: G(k) starts with `clean` and runs after WP and ENF, without the refresh, on the files WP just resolved, so the R8 and all other CMP inputs come from G(k) as before |
| Stop on a fallback (ruled) | The product owner sees every fallback before the next increment builds on it | A pause per fallback | D3 step 5's "take it and continue" | Ruled |
| Mutations before the I5 commit | The I5 commit carries its own mutation evidence (AC-24) | The protocol must prove the restore against the working tree, not only HEAD | Mutations after the commit | AC-24: each commit contains its increment's evidence |
| Forced production fixes: only the pre-specified `@param:` edits; any other forced fix stops for an SA-supplied exact edit (SC-P4) | Every production edit is exact text a reviewer can check | A stop for a javac `-Werror` warning that D3 lets the developer fix | Letting the developer write the call-site fix | The delegation asks for exact old/new text for every edit; no such warning is predicted |
| Two `--configuration` reports per DEP step (U-060's form; iteration 2) | No run resolves configurations the writer pass never covers; each report parses one configuration exactly | One more short run per DEP | One plain `:app:dependencies` report | It may fail verification on androidTest or lint classpaths the gates never resolve (plan-review O-3; D97) |

### 2.6 Coverage arithmetic (re-derived at I0; rows D38, D39, D60, D79)

For a package with `c` covered of `t` lines and floor `f`, the gate needs `c/t ≥ f`; spare lines = `c − ⌈f·t⌉`
(`cov_floors.py`, exact fractions). Known margins after U-068 and U-069 (L14, L15, L17; re-measured at I0):

| Package (floor) | Expected at I0 | Spare | What can move it in this story |
|-----------------|----------------|-------|--------------------------------|
| `worker` (0.90, U-069, ruling 47) | 10/10 = 100 % (U-069 Amendment A4; 16/16 in the ruling's example) | **1** (`⌈0.90·10⌉ = 9`; also 1 at 16 lines) | a generated class starting to report lines (Hilt 2.60.1 at I4, androidx.hilt 1.4.0 at I6, JaCoCo 0.8.16 filters at I12), or Kotlin 2.4 changing line attribution (I5): one more uncovered line is absorbed and recorded, a second fails the gate; rows D38, D60 |
| `compat` (0.20) | 18/71 = 25.4 % | 3 | AGP unit-test manifest (I3), Kotlin (none: Java package) |
| `receiver` (0.50) | 39/58 = 67.2 % | 10 | AGP 9.5's unit-test manifest (I3; AC-8 (d)) |
| `scheduler` (0.60) | measured (U-069 edits it) | measured | Kotlin 2.4 (I5) |
| `activity` (0.10) | 189 or 199 of about 1008 (alternates, L14) | about 90 | test scheduling: a covered-count change in `activity` alone within that band is known noise and is not investigated further. **The limit is "at most 10 lines", 10 included** (`cov-diff`). U-068 saw the package alternate 199, 189, 199, 189 over four runs without a change that explains it; here it read 198 at I0 to I3 and 188 at I4. The ten lines at I4 are in `MainViewModel.kt` (`:203` to `:213` and `:246` to `:266`): the body of the collector of WorkManager's `Flow` in `observeBackupWork` and the function it calls. **Inferred from the code, not tested:** they run only if WorkManager's update reaches the collector before the test ends. So 188 and 198 are the two expected values. `cov-diff` compares with `<p>` only and would accept a further fall of up to 10; a count below 188 is therefore a stop (ruling 142, D39, CMX) |
| every other package | measured | measured | — |

A breach is never fixed by a floor (AC-20 (c)); it stops the story (row D38), and a coverage-restoring test is an SA
amendment. "JaCoCo counting" is never given as a cause without the per-class and per-line evidence (`jacoco_class_lines.py`,
`jacoco_lines.py`; U-060's lesson).

### 2.7 What each before/after comparison can and cannot show

| Comparison | Can show | Cannot show |
|------------|----------|-------------|
| Four gates green | The build compiles, every test passes, every floor holds, R8 runs | That runtime behaviour on a device is unchanged (IC-4 to IC-6) |
| JUnit totals and the full case list equal to I0 | No test was lost, renamed or skipped by a toolchain change | That a test still detects what it was written to detect (only I5's mutations show that, for three loops) |
| Merged and packaged manifests equal, invariants hold | No component, permission or attribute moved; CNTR-005 and BUG-016 invariants intact | Whether the platform honours them at run time |
| R8-1 to R8-6 (2.10): kept classes, manifest closure, member seeds, contract-bearing rules, normalised sections | R8's keep input per source section, the classes and the members it keeps (Tink's protobuf fields, the worker constructors), and that every manifest class keeps its name | Whether R8's optimisation of non-kept code changed (`-dontoptimize` is set; mapping line counts and `usage-core` are recorded); behaviour of the kept code at run time (IC-4, IC-5) |
| Packaged backup descriptor | The two `sharedpref` exclusions (`credentials.xml`, `pinned_certs.xml`, CNTR-003, CNTR-002) survive resource processing in both APKs | That the platform honours them in a real backup |
| Clean gate runs, plus one up-to-date run after G(2) and G(5) | The full build from scratch; that KSP and Kotlin tasks are up to date on an unchanged tree (the Windows KSP2 recompilation the old KSP comment mentions) | Incremental correctness after a real source edit (no source is edited in this story) |
| APK entry lists, `.so` = 0, dex counts | Packaging is unchanged except what the toolchain explains | Byte-level equality (APK hashes always differ) |
| javap majors 61 / 52 | Bytecode targets unchanged (AC-15) | Anything about the bytecode beyond the version |
| KSP file list equal | Hilt code generation produced the same set of files | That the generated code is identical (only names are compared) |
| Per-package coverage and class inventory | A toolchain change did not drop classes or lines from measurement | Whether two different line sets of equal size are measured (per-class figures are recorded to narrow this) |
| Verification proof | Gradle's writer only added entries and the configuration is unchanged | That an added artifact is genuine (the group review and the trusted network do that, D5); anything outside Gradle's verification (`android-all`, the wrapper distribution, SDK packages, actions) |
| Mutations at I5 | The cancellation tests still distinguish the fixed check from the old binding and from a deleted check, under Kotlin 2.4 | Any WorkManager suspension behaviour (unchanged in S2) |
| Provider probe I0 vs I7 | The default provider, its version, default-enabled protocols and suites under Robolectric before and after | Platform TLS on a device |
| Local CI-parity run | The CI commands and tasks exist and run on this machine | That the Linux runner builds, or that the new action majors run (IC-6) |

### 2.8 Edge cases the steps handle

- **The generated `gradlew` changes shape** (template moved, no `uname` case): `gradlew_block.py` fails, row D17 stops.
- **The wrapper task drops `distributionSha256Sum`** or changes other keys: I1 step 8 and row D23.
- **The first 9.9.2 run cannot download** (network): retried once (row D20); a checksum failure is a stop (D18).
- **Gradle 9.9.2 rejects the `updateDaemonJvm` configuration** (`build.gradle:53`): a Gradle error outside F1 to F5 (D21).
- **The verification writer re-serialises the file** (whitespace, order): the semantic proof decides; a "configuration
  block unchanged: False" caused only by whitespace is still a stop for review (D28).
- **`lintVitalRelease` fails `assembleRelease` on AGP 9.5's lint**: the fix would touch `lint.xml`, the baseline or
  source; stop (D51).
- **AGP 9.5 moves the Kotlin class directory**: the JaCoCo guard fails; the path in `jacocoClassRootPaths` is updated
  as AC-8 (b) pre-specifies (D55); the EV-B javap paths follow (recorded).
- **A13 forces `compileSdk` and the like**: pre-specified edits for `:app` only; the same in `:k9mail-vendored` would
  need a forbidden edit, so it stops (D56).
- **Kotlin 2.4 qualifier targets** (Risk 9): pre-specified `@param:` edits (D58).
- **U-074's tests in the NEW3 classes fail under a mutation**: allowed only for a mutation of the loop the test drives (D64).
- **Robolectric 4.18 downloads new `android-all` jars**: recorded with coordinates and checksums against their
  `.sha512` files, as U-068 ruling P-1 did; a failed download is retried once (D73).
- **`androidx.test:monitor` or another AAR states a `minCompileSdk` above 35**: the N-6 move (D74).
- **A test-only bump shifts a test-classpath version of an S4 library** (Robolectric pulling a newer `androidx.*`
  onto `debugUnitTestRuntimeClasspath`): recorded at I7 and I14 (IC-1); only `releaseRuntimeClasspath` changes are
  AC-17 (e) stops.
- **The harness moves a long Gradle run to the background**: the expected case for WP (12 to 16 min) and many G runs
  (9 to 11 min, longer on the first run of a new Gradle version with cold caches), against the 600000 ms foreground
  limit; 4.L: wait for the completion notice, never poll, read the result from the log. A run cut off instead is D93.
- **A Kotlin compile daemon outlives the Gradle run** (`org.gradle.daemon=false` covers only Gradle's own daemon; at
  I5 a 2.3.21 daemon may stay beside the 2.4.21 one): the process checks match `gradle|KotlinCompileDaemon` and record
  Kotlin daemons without stopping; a Windows file lock that makes `clean` or `rm -rf $R` fail with "Unable to delete
  file" is D92 (stop; no process is killed, nothing deleted by other means, no retry loop).
- **Defaults AGP 9.1 to 9.5 change**: the build sets `buildFeatures { buildConfig true }` (`app/build.gradle:41-45`),
  `minifyEnabled true` with the optimize file and `-dontoptimize`, the `lint` block, `testOptions.unitTests.includeAndroidResources`,
  and in `gradle.properties` `android.nonTransitiveRClass=true` and `android.nonFinalResIds=true`; those cannot move.
  Any other I3 difference is classified against Q-13 to Q-17's entries; an entry they do not explain stops (D44).
- **JaCoCo 0.8.16 changes a Kotlin filter**: a package's `t` may change with the class inventory equal; Q-11 lists no
  filter change; recorded with the per-class lines, a stop only if a package goes `BELOW` or the inventory differs
  (2.9, D40, R19).
- **The developer's user-wide `gradle.properties` turns the build or configuration cache on**: I0 step 1 checks
  without printing a path; the comparison runs pass `--no-build-cache --no-configuration-cache` anyway (D94).
- **Robolectric 4.18.1 now installs content providers for lazily created applications** (Q-8): a candidate cause if
  an application-context test changes at I7 (D37); the manifest has no `InitializationProvider`, so nil effect expected.
- **Endpoint security removes another tool** (`python`, `sha256sum`, `git` parts): stop and report (D52). The absence
  of `unzip` and `zipinfo` is ruled (ruling 100: the Git update of 2026-11-30, not endpoint security) and is not that stop.
- **A session ends mid-increment**: the resume protocol (4.R) and the write-ahead lines decide what is undone.
- **The orchestrator commits documents while the developer runs**: every end check is scoped to this story's subjects
  and paths (I14 step 7).
- **`ci.yml` has mixed line endings in the working tree** (L2): edits are by exact text; `git` normalises on diff and
  commit; the YAML parse reads the edited file.
- **PyYAML reads `on:` as the boolean `True`** (YAML 1.1): expected in the parse output (I13 step 5).

### 2.9 Invariants per increment (AC-21) and what may legitimately change

"=" means equal to the previous increment `<p>` (which decides) and to I0 (recorded; after a difference accepted at an
earlier increment, the I0 comparison carries exactly the accepted differences, listed in the log); a difference is a
stop unless the cell names it.

| Check | I1 | I2 | I3 | I4 | I5 | I6 | I7 | I8–I11 | I12 | I14 |
|-------|----|----|----|----|----|----|----|--------|-----|-----|
| Merged manifests (as text, line endings aside: Amendment A5) and packaged manifests (normalised), invariants, backup descriptor | = | = | = | = | = | = | = | = | = | = |
| R8-1 kept names (4 prefixes) | = | = | = | = | = | = | = | = | = | = |
| R8-1 kept names (all); R8-2 closure (`not-identity=0`; `manifest-classes-in-mapping` = `<p>`) | = ; OK | = ; OK | = or traced (2.10); OK | = or traced; OK | = or traced; OK | = or traced; OK | = ; OK | = ; OK | = ; OK | = ; OK |
| R8-3 `seeds-core` (`usage-core` classified) | = | = | = `<p>`, or accepted under D42's I3 condition (Amendment A5, ruling 130; ruling 58 does not cover I3) | = `<p>`, or accepted under ruling 58 (Hilt/Dagger patterns) | = `<p>`, or accepted under ruling 58 (Kotlin compiler-generated members) | = `<p>`, or accepted under ruling 58 (Hilt/Dagger patterns) | = | = | = | = |
| R8-4 contract-bearing rules | OK | OK | OK | OK | OK | OK | OK | OK | OK | OK |
| R8-5/R8-6 normalised `configuration.txt` sections | = | = | = `<p>`, or accepted under SC-P1 in `agp-default:proguard-android-optimize.txt` only | … in `lib:hilt-android/proguard.txt` or Dagger's `jar-rules:…/r8/r8.pro` | … in a `jar-rules:` section changed or added from the Kotlin stdlib jar | … in `lib:hilt-work/proguard.txt` or a section from an androidx.hilt 1.4.0 artifact | = | = | = | = |
| `mapping.txt` header: `# min_api` / `# compiler_version` | 24 / = | 24 / = | 24 / changes (new R8 with AGP 9.5.2; recorded) | 24 / = | 24 / = | 24 / = | 24 / = | 24 / = | 24 / = | 24 / = |
| Record-only (2.10): release-dex worker-name counts, `dexdump -f` header counts, baseline-profile hashes | recorded | recorded | recorded (counts and hashes expected to change with the new R8 and Q-14) | recorded | recorded | recorded | recorded | recorded | recorded | recorded |
| APK entry lists | = | = | explained by AGP only (2.11: e.g. `META-INF/services/<obfuscated name>` entries renamed by repackaging) | explained by Hilt only (the same two entries renamed, `p20` to `x20`, `rh` to `wh`; `services-pairs` equal) | explained by Kotlin only (such a rename too, if the pairs are equal) | explained by androidx.hilt only (as at I5) | = | = | = | = |
| `.so` count | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| KSP file list | = | = (AC-7) | = | differences explained (AC-9) | = I4's list (SC-P3) | = I4's list | = | = | = | = I4's list |
| javap majors 61, 61, 52 | = | = | = | = | = | = | = | = | = | = |
| Case list, JUnit totals | = | = | = | = | = | = | = | = | = | = |
| Coverage `t` per package; class inventory | = | = | explained by AGP only | explained by Hilt only | `t` explained by Kotlin only; new classes only by D39 (3) | `t` explained by androidx.hilt only; new classes only by D39 (3) | = | = | inventory = I11 (AC-14); a `t` change with an equal inventory is recorded with the per-class lines and Q-11's change history, a stop only if a package goes `BELOW` (D38) | = |
| `releaseRuntimeClasspath` (S4-owned versions) | — | — | — | = | = | = | = | — | — | = |

The invariant greps run on the packaged manifests (`aapt2 dump xmltree`) and the merged ones, each expected `1` except
`InitializationProvider` `0` (values derived from U-068's I5 files, L14): `grep -A4
'android:name(0x01010003)="androidx.work.impl.foreground.SystemForegroundService"' F | grep -c
'foregroundServiceType(0x01010599)=0x00000001'`; `grep -c InitializationProvider F`; `grep -A2
'android:name(0x01010003)="com.zegoggles.smssync.receiver.BackupBroadcastReceiver"' F | grep -c
'exported(0x01010010)=true'`; the same `grep -A5 … | grep -c '"com.zegoggles.smssync.BACKUP"'`; `grep -c
'minSdkVersion(0x0101020c)=24' F`; and in the merged files `grep -c 'android:minSdkVersion="24"'`. The backup
descriptor dump (EV-B) per APK: `grep -c 'E: exclude'` → `2`, `grep -c 'domain="sharedpref"'` → `2`,
`grep -c 'path="credentials.xml"'` → `1`, `grep -c 'path="pinned_certs.xml"'` → `1` (L27).

### 2.10 R8 checks and the allowed-section table (contract-verification B-1, B-2; ruling SC-P1)

No contract mentions R8; the contract obligations live in keep rules shipped by libraries (CNTR-004 and DES-008: the
`@HiltWorker` class names WorkManager persists; CNTR-003: Tink's protobuf fields). So the comparison works at six levels,
all from the release build's own outputs (`app/build/outputs/mapping/release/`; I0 lists the folder, row D98), via
`r8_check.py` (4.0), at every increment k ≥ 1 against `<p>` (decides) and I0 (recorded):

- **R8-1 Kept classes.** `kept-names.txt` (four prefixes, as U-060 C-2) must equal `<p>`: hard stop. `kept-names-all.txt`
  (every identity line of `mapping.txt`): a difference outside the four prefixes is accepted only if traced to a changed
  rule of the raised component's own section (R8-5); otherwise stop.
- **R8-2 Manifest closure.** Every `android:name`/`appComponentFactory` value of the packaged release manifest that is a
  class in `mapping.txt` is identity-mapped (27 classes today, L26): hard stop. The tool also prints `NOT-IN-MAPPING`
  for each manifest class name absent from `mapping.txt` (actions and permissions are not listed), and CMP compares
  `manifest-classes-in-mapping` with `<p>`'s: a lower count is a stop (plan-review O-15, contract-verification O-7).
- **R8-3 Member seeds.** `seeds-core.txt` (`seeds.txt` restricted to `com.zegoggles.smssync.`, `androidx.work.`,
  `com.google.crypto.tink.`, `androidx.core.app.CoreComponentFactory`, `androidx.profileinstaller.`,
  `androidx.room.MultiInstance`) must equal `<p>` (it sees Tink's fields and the worker constructors): a hard stop,
  **except as ruling 58 accepts at I4, I5 and I6**, judged by `r8_check.py seeds-diff` (CMP), which prints every added
  (`+`) or removed (`-`) line with its verdict:
  - `MATCH <pattern>`: at I4 and I6 the class's simple name (or, for an inner class, its top-level simple name) matches
    one of the Dagger/Hilt patterns `Hilt_*`, `*_Factory`, `*_HiltModules*`, `*_HiltModule`, `*_AssistedFactory*`,
    `*_MembersInjector`, `*_GeneratedInjector`, `*_HiltComponents*`, `*_ComponentTreeDeps`, `Dagger*`, or the full
    name matches `hilt_aggregated_deps.*` or `dagger.hilt.internal.aggregatedroot.codegen.*`; and for a class in
    `com.zegoggles.smssync.` its source file `<package path>/<TopLevel>.java` exists under one of the generated roots
    passed to the tool (`app/build/generated/ksp/release/java`, `app/build/generated/hilt/component_sources/release`;
    if AGP 9.5.2 writes them elsewhere, the developer lists `app/build/generated` one level deep, passes the folders
    found and records it) — otherwise `NOT-GENERATED`. At I5 only the Kotlin compiler-generated members: the member
    (or, for a class-only line, the simple name) contains `$default(`, `access$`, the word `Companion`,
    `$WhenMappings`, `$EntriesMappings` or `$$delegatedProperties`; any other member is `NO MATCH` (a stop).
  - `FORBIDDEN`: a line under `com.google.crypto.tink.`, or a **worker-constructor line** — a line of the form
    `com.zegoggles.smssync.service.BackupWorker: BackupWorker(…`, `….service.RestoreWorker: RestoreWorker(…` or
    `….worker.BackupTriggerWorker: BackupTriggerWorker(…` (the form `seeds.txt` uses, read earlier in this session:
    `com.zegoggles.smssync.service.BackupWorker: BackupWorker(android.content.Context,androidx.work.WorkerParameters,…)`),
    which includes Kotlin's synthetic constructor ending in `kotlin.jvm.internal.DefaultConstructorMarker)`.
  - `NO MATCH` for anything else, for every changed line at an increment other than I4, I5, I6, for every line under
    `androidx.work.`, `androidx.core.app.`, `androidx.profileinstaller.` or `androidx.room.`, and at I5 for every line
    outside `com.zegoggles.smssync.` (Amendment A1, contract-verification O-16). A removed generated class may show its
    source in `<p>`'s KSP file list instead (`--prev-ksp`, plan-review O-21).

  The tool exits 0 only when every changed line is `MATCH`. Ruling 58 then also needs R8-1, R8-2 and R8-4 to hold and
  each changed line copied into the log with its pattern (D42). **At I3** (the new R8 that comes with AGP 9.5.2) a
  `seeds-core` difference is not covered by ruling 58: stop and report with the changed lines; the orchestrator decides
  (plan-review O-16).
  `usage-core.txt` (the same prefixes of `usage.txt`, class blocks with their removed members) is compared the same way
  and every difference is classified in the log; it stops only when a removed entry is a class or member listed in
  `<p>`'s `seeds-core.txt` or the closure (that would be a kept thing removed) — **except** a line that `seeds-diff`
  accepted under ruling 58 at the same increment, which is recorded with it.
- **R8-4 Contract-bearing rules present, whatever their source** (`r8_check.py rules`): (a) androidx.hilt's
  `-keepnames @androidx.hilt.work.HiltWorker class * extends androidx.work.ListenableWorker` or (b) work-runtime's
  `-keep public class * extends androidx.work.ListenableWorker {` with `public <init>(...);` — at least one, and the
  three `@HiltWorker` classes identity-mapped (R8-1); (c) `-keep class androidx.work.WorkerParameters`; (d) Tink's
  `-keepclassmembers class * extends com.google.crypto.tink.shaded.protobuf.GeneratedMessageLite {` with `<fields>;`;
  (e) `-keep class androidx.work.impl.foreground.SystemForegroundService { <init>(); }`; (f) hilt-android's
  `-keep,allowobfuscation,allowshrinking @dagger.hilt.EntryPoint class *`; (g) the `app:proguard-rules.pro` section
  equal to the committed file, with `-dontoptimize`; and the AGP default file's `-keepattributes` still naming
  `Signature` and `RuntimeVisibleAnnotations`. A missing or reworded rule among these stops the story even when it comes
  from the raised component (a contract depends on it); the SA decides (D95).
- **R8-5 Allowed sections** (ruling SC-P1's "the raised component's own shipped rules", made checkable):

  | Increment | Section whose body may change (after R8-6) | Condition |
  |-----------|--------------------------------------------|-----------|
  | I1, I2, I7 to I12, I14 | none | every key `EQUAL` |
  | I3 | `agp-default:proguard-android-optimize.txt` | its `-keepattributes` keeps `Signature` and `RuntimeVisibleAnnotations` (R8-4) |
  | I4 | `lib:hilt-android/proguard.txt`; `jar-rules:lib/META-INF/com.android.tools/r8/r8.pro` (Dagger's own jar rule, `-identifiernamestring @dagger.internal.IdentifierNameString`, U-068 `I5-configuration.txt:623-628`), changed or added, shown by `r8_check.py zip-list` of the resolved `dagger-2.60.1.jar` (ruling 48; plan-review O-14) | R8-4 (f) holds |
  | I5 | a `jar-rules:` section **changed or added** (none comes from `kotlin-stdlib` at the start, so `ADDED` is the likely form), only if the developer shows the same path inside the resolved `kotlin-stdlib-2.4.21.jar` (`r8_check.py zip-list` of the jar the build resolved; no path written) (ruling 48) | not a `coroutines.pro` section (coroutines are S4's) |
  | I6 | `lib:hilt-work/proguard.txt`, and any section changed or added that the developer shows inside a resolved androidx.hilt 1.4.0 artifact (`hilt-work`, `hilt-common`) (ruling 48) | R8-4 (a) or (b) holds |

  Every increment: the `aapt:aapt_rules.txt` section is manifest-derived, so any change there is a stop; a section
  `ADDED` or `REMOVED` that belongs to another library is a stop (and a changed resolved S4 library is also D31); the
  `generated:proguard.txt` and `unknown` sections must stay `EQUAL`. A section `ADDED` or `CHANGED` is inside ruling 48
  only when the developer names the raised component's jar it comes from (the path in the jar equal to the
  section key's path **after dropping the leading `lib/`** of `jar-rules:` keys, plan-review O-22; shown by
  `rm -f $WORK/jar-list.txt; python -I -X utf8 $TL/r8_check.py zip-list <jar> $WORK/jar-list.txt; grep -n -x -F '<path in jar>' $WORK/jar-list.txt; echo "in-jar-exit=$?"` → `0`) **and** shows that the
  section body is that file's content (contract-verification O-15; Amendment A3's form, ruling 100):
  `rm -f $WORK/sec.txt $WORK/jar.raw $WORK/jar.txt; python -I -X utf8 $TL/r8_check.py section $E/I<k>-configuration-norm.txt '<key>' $WORK/sec.txt; python -I -X utf8 $TL/r8_check.py zip-read <jar> <path in jar> $WORK/jar.raw; tr -d '\r' < $WORK/jar.raw > $WORK/jar.txt; git -c core.autocrlf=false diff --no-index --quiet -- $WORK/sec.txt $WORK/jar.txt; echo "section-equals-jar-exit=$?"`
  → `0`, recorded in the log (both sides LF: `section` writes LF on every OS and `tr -d '\r'` makes the jar copy LF,
  Amendment A2; `section` strips leading and trailing blank lines; if only blank lines differ, the
  comparison is repeated on copies of both files without blank lines and that is recorded:
  `rm -f $WORK/sec.nb $WORK/jar.nb; grep -v '^[[:space:]]*$' $WORK/sec.txt > $WORK/sec.nb && grep -v '^[[:space:]]*$' $WORK/jar.txt > $WORK/jar.nb && git -c core.autocrlf=false diff --no-index --quiet -- $WORK/sec.nb $WORK/jar.nb; echo "blank-fallback-exit=$?"`
  → `0`; the `rm -f` and `&&` keep a missing or empty input from passing, B-9). Tested in planning: `section`
  writes the three-line Dagger `r8.pro` body from U-068's normalised `I5-configuration.txt`.
- **Record-only R8 and dex characterisation** (depth check; contract-verification O-6), written to `I<k>-r8.txt`:
  the `mapping.txt` header lines `# compiler`, `# compiler_version`, `# min_api` (`min_api: 24` at every increment, a
  stop if not; `compiler_version` changes at I3 only, recorded); for each persisted worker name
  (`com.zegoggles.smssync.service.BackupWorker`, `…service.RestoreWorker`, `…worker.BackupTriggerWorker`) the count of
  its dotted string in the release dex files (the `@StringKey` value of the worker map, which only the generated
  component references) — **not verified in planning** (the release APK was not read while another agent's Gradle run
  was live), so the count is recorded and compared with `<p>`, and a difference is classified and reported, never a
  stop by itself; the `dexdump -f` header counts (`magic`, `class_defs_size`, `method_ids_size`, `field_ids_size`) of
  the release `classes.dex`; and the SHA-256 of `assets/dexopt/baseline.prof` and `baseline.profm` (both present in
  U-068's release entry list). **No resource shrinker:** `app/build.gradle` has no `shrinkResources` (`git grep` at
  HEAD: none), so no resource-shrinker output exists; resources are covered by the APK entry lists and the manifest and
  backup-descriptor dumps.
- **R8-6 Header normalisation.** `r8_check.py normalize` reduces each section header to `<kind>:<artifact without
  version>` (`aapt`, `agp-default`, `app`, `generated`, `lib:<artifact>/<file>`, `jar-rules:<path>`, `unknown`), dropping
  the Gradle version, the transform hash and the version; sections are sorted by key; the raw `configuration.txt` is
  kept as evidence. On U-068's I0 and I5 files the two normalised forms are equal (L26). **Amendment A5:** AGP 9.5.2 writes
  `<coordinate or label> (extracted file: <path>)` in place of the path, and its library paths no longer name the library;
  the tool takes the name from the coordinate and gives the same keys for both forms. Blank lines at the *end* of a section
  are separators, not rules: a section that differs only there is printed as `TRAILING-BLANKS` with both counts and is not
  counted. This is narrower than the blank-line fallback above (which serves the jar proof): a blank line that moves inside
  a section is still `CHANGED` and stops. The order of the sections differs too (the aapt rules moved to the end); it is not
  compared, before or now, because the keys are sorted. Text outside a section (not blank), a header inside a section and a section without its end
  line are printed as `OUTSIDE …`; `normalize` then exits 1 and writes no file, so every later comparison fails too (row D43).

**Ruling SC-P1 applied (D43):** a section difference is accepted and recorded when R8-1's four-prefix set equals `<p>`
and every added or removed rule lies in the section R8-5 allows for this increment (its source named in the log, rule
by rule), with R8-2, R8-3 (as ruling 58 reads it) and R8-4 holding; any other difference stops.

### 2.11 What AGP 9.1 to 9.5 change at I3, and what the checks will see (Q-13 to Q-17)

None of the five release-notes pages has a "Behavior changes" section (supplement). Two R8 changes bear on I3; the
rest (9.3's analyzer task, `optimization` block and `keepRules` folder; 9.4's `newDsl.optOut` and dynamic-feature
warning; 9.5's experimental backup tests, off by default) touch nothing this build uses: it keeps the earlier DSL
(`minifyEnabled`, `proguardFiles`), which 9.3's page says is still supported, and has no dynamic-feature module.

| Change | What each check sees at I3 | Recorded (explained by the item) | A stop |
|--------|----------------------------|----------------------------------|--------|
| **Q-13 (9.1): R8 repackages classes it may rename into the unnamed package by default** (as `-repackageclasses`; `-dontrepackage` turns it off) | `mapping.txt`: the obfuscated targets of renamed classes and the line count change; `kept-names*.txt` (identity lines) and `seeds-core`/`usage-core` (original names) do not; the R8 sections of `configuration.txt` do not (it is a default, not a rule); APK entries named after an obfuscated class change — U-068's release list has `META-INF/services/q4.b0` and `…/v4.t` (the two coroutines service interfaces), whose names will differ; the release-dex record-only counts change | the mapping-line count, and each `META-INF/services/<name>` entry whose APK name changed while its original name did not: `I<k>-services.txt` (Amendment A1; written at every increment from that increment's own `mapping.txt`, so no earlier `mapping.txt` is needed after I3's `clean`) gives each entry as `ENTRY <apk name> = <original name>`; the developer pairs I2's and I3's `ENTRY` lines **by original name** and lists each pair with Q-13 (for U-068's `q4.b0` and `v4.t` the originals are the two coroutines service interfaces); the number of `ENTRY` lines stays equal | a `PAIR` line (original interface → its implementations in original names, the same file) that differs from I0's or `<p>`'s (`services-pairs … exit=1`); an entry whose original name is `(unmapped)` (a non-obfuscated name) but whose APK name changed; an original name present at `<p>` and missing at I3; a kept class, a manifest class (R8-2), a `seeds-core` line or a `kept-names` line changing (D44, D101) |
| **Q-14 (9.2): wildcard `-keepattributes` no longer keeps the three `RuntimeInvisible…Annotations` attributes** | the merged configuration at the start has one wildcard, `-keepattributes *Annotation*` in `lib:coordinatorlayout/proguard.txt` (U-068 `I5-configuration.txt:452`); the AGP default file and lifecycle-runtime name their attributes in full and name no `RuntimeInvisible…` one; the rule text does not change, so R8-5/R8-6 see no difference; runtime-invisible annotations cannot be read by reflection at run time, so no kept name, seed or manifest entry depends on them; the release dex may lose annotation items: record-only dex counts and APK size change | the dex header counts and sizes, with Q-14 | any R8-1 to R8-4 check failing |

No `-dontrepackage` and no keep rule is added: no check is expected to fail from either change, and nothing in the
app reads an obfuscated class name or a runtime-invisible annotation. If a check does fail, the developer stops (D42,
D44, D95) and the SA decides with the evidence; adding a rule would be a `proguard-rules.pro` edit, outside AC-23.

## 3. Exact Changes

Every edit is one Edit-tool call whose `old_string` is the text given, copied from a Read of the file. Each occurs
exactly once at its increment (twice for `cache@v4`, replaced with `replace_all`) — verified by simulation (L11) and
re-checked at I0 by `oldtext_check.py` (row D6). Expected `git diff --numstat HEAD` of the file after the increment's
edits is given per row (L11). U-069's two Rule 15 lines are not touched by any edit.

### 3.1 S2-I1 — the wrapper (generator) and the `gradlew` block (hand, byte for byte)

Generated by `./gradlew wrapper --gradle-version 9.9.2 --distribution-type bin --gradle-distribution-sha256-sum 971fcd7150ca4ba04852c0b2ca0d2d0ab9468e14b03473eab19528809914c76b` (Q-1)
run twice (I1 steps 2 and 5). The LOCAL ADDITION block re-applied after each run is `<start>`'s `gradlew:117-127`,
verbatim:

```
# >>> LOCAL ADDITION to the generated script (U-002 / U-060, AC-18): Windows-only NIO workaround. <<<
# Under Git Bash/MSYS/Cygwin any JDK 17-25 JVM here fails Selector.open() with "Unable to establish loopback
# connection" unless the unix-domain tmpdir is overridden. JAVA_TOOL_OPTIONS is inherited by every forked JVM
# (launcher AND the Gradle daemon), which the org.gradle.jvmargs entries alone do not guarantee.
# NOT benign elsewhere: sun.nio.ch.WindowsSelectorProvider does not exist on Linux/macOS JDKs, and naming it makes
# the JVM throw ServiceConfigurationError, so this is exported only under Windows shells (cygwin/msys, detected above).
# Re-apply after every `./gradlew wrapper` regeneration.
if "$cygwin" || "$msys" ; then
    export JAVA_TOOL_OPTIONS="${JAVA_TOOL_OPTIONS} -Djava.nio.channels.spi.SelectorProvider=sun.nio.ch.WindowsSelectorProvider -Djdk.net.unixdomain.tmpdir=/nonexistent"
fi
# <<< END LOCAL ADDITION <<<
```

**E1 (Edit on the generated `gradlew`, after each run).** `old_string`: the two lines `  NONSTOP* )        nonstop=true ;;`
and `esac` (as read from the generated file). `new_string`: the same two lines, then one empty line, then the eleven
block lines above (taken from the Read of `$WORK/gradlew-block.txt`, I1 step 1). The generated file's own lines after
`esac` follow unchanged. Proof: `gradlew_block.py <start gradlew> <generated copy> gradlew` → all `OK`, and
`git diff --no-index --numstat <generated copy> gradlew` → `12	0` (one blank line and eleven block lines; derived on a
synthetic generated copy, L11). If the generated file's last case line is not `  NONSTOP* )        nonstop=true ;;`,
`old_string` is the line actually preceding the first `esac` after `case "$( uname )" in`, plus `esac` (the check
tool locates the insertion point independently, so the proof is the same). `gradlew.bat` is never edited.

### 3.2 S2-I2 to S2-I12 — version lines

| Id | Inc. | File | `old_string` → `new_string` | numstat |
|----|------|------|-----------------------------|---------|
| E2 | I2 | `build.gradle` | `        classpath 'com.google.devtools.ksp:com.google.devtools.ksp.gradle.plugin:2.3.6'` → `        classpath 'com.google.devtools.ksp:com.google.devtools.ksp.gradle.plugin:2.3.14'` | `1 1` |
| E3 | I3 | `build.gradle` | `        classpath 'com.android.tools.build:gradle:9.0.1'` → `        classpath 'com.android.tools.build:gradle:9.5.2'` | `1 1` |
| E4.1 | I4 | `build.gradle` | `        classpath 'com.google.dagger:hilt-android-gradle-plugin:2.59.2'` → `…:2.60.1'` | `1 1` |
| E4.2 | I4 | `app/build.gradle` | `    implementation 'com.google.dagger:hilt-android:2.59.2'` → `    implementation 'com.google.dagger:hilt-android:2.60.1'` | with E4.3 to E4.5: `4 4` |
| E4.3 | I4 | `app/build.gradle` | `    ksp 'com.google.dagger:hilt-compiler:2.59.2'` → `    ksp 'com.google.dagger:hilt-compiler:2.60.1'` (does not match the `kspTest` line) | |
| E4.4 | I4 | `app/build.gradle` | `    testImplementation 'com.google.dagger:hilt-android-testing:2.59.2'` → `…:2.60.1'` | |
| E4.5 | I4 | `app/build.gradle` | `    kspTest 'com.google.dagger:hilt-compiler:2.59.2'` → `    kspTest 'com.google.dagger:hilt-compiler:2.60.1'` | |
| E5.1 | I5 | `build.gradle` | `        classpath 'org.jetbrains.kotlin:kotlin-gradle-plugin:2.3.21'` → `…:2.4.21'` | `1 1` |
| E5.2 | I5 | `app/build.gradle` | `    implementation 'org.jetbrains.kotlin:kotlin-stdlib:2.3.21'` → `    implementation 'org.jetbrains.kotlin:kotlin-stdlib:2.4.21'` | `1 1` |
| E6.1 | I6 | `app/build.gradle` | `    implementation 'androidx.hilt:hilt-work:1.2.0'` → `    implementation 'androidx.hilt:hilt-work:1.4.0'` | with E6.2: `2 2` |
| E6.2 | I6 | `app/build.gradle` | `    ksp 'androidx.hilt:hilt-compiler:1.2.0'` → `    ksp 'androidx.hilt:hilt-compiler:1.4.0'` | |
| E7.1 | I7 | `app/build.gradle` | `'org.robolectric:robolectric:4.15.1'` → `'org.robolectric:robolectric:4.18.1'` (the trailing comment of `:160` stays until I14) | with E7.2: `4 4` |
| E7.2 | I7 | `app/build.gradle` | the three lines `:592-594` (below) → the three lines below (main path, row D69 not fired) | |
| E8 | I8 | `app/build.gradle` | `'org.mockito:mockito-core:5.18.0'` → `'org.mockito:mockito-core:5.24.0'` | `1 1` |
| E9 | I9 | `app/build.gradle` | `"com.google.truth:truth:1.4.4"` → `"com.google.truth:truth:1.4.5"` (double quotes kept) | `1 1` |
| E10 | I10 | `app/build.gradle` | `'com.icegreen:greenmail-junit4:2.1.3'` → `'com.icegreen:greenmail-junit4:2.1.15'` | `1 1` |
| E11 | I11 | `app/build.gradle` | `'com.google.auto.service:auto-service:1.0'` → `'com.google.auto.service:auto-service:1.1.1'` | `1 1` |
| E12 | I12 | `app/build.gradle` | `toolVersion = "0.8.14"` → `toolVersion = "0.8.16"` (the `:212` comment stays until I14) | `1 1` |

**E7.2** `old_string`:
```
// U-005: The --add-opens jvmArgs block that was added as a stopgap for Robolectric 4.3.1
// incompatibility with JDK 17 has been removed. Robolectric 4.15.x handles JDK 17-25
// natively and no longer requires these JVM flags (re-verified on JDK 25 in U-060).
```
`new_string` (main path, D7 zero hits; `<YYYY-MM-DD>` from `date -u +%F` at I7):
```
// U-071 (<YYYY-MM-DD>): no --add-opens JVM flag is set. Robolectric 4.18.1 runs this suite at SDK 24, 29 and 35 on JDK 25
// without one: the full run showed no InaccessibleObjectException, IllegalAccessError, 'does not "opens"' or
// 'module java.base' error (design D7). The U-005 stopgap flags for Robolectric 4.3.1 stay removed.
```
**E7.3 (only under row D69, D7 hits).** `old_string` `            includeAndroidResources = true` → `new_string`:
```
            includeAndroidResources = true
            // U-071 (<YYYY-MM-DD>): Robolectric 4.18.1 on JDK 25 names this module access (design D7):
            // "<the first error line naming it, verbatim>". robolectric.org: "When running tests on Java 17 or higher,
            // the JVM requires --add-opens flags".
            all {
                jvmArgs '<--add-opens=module/package=ALL-UNNAMED, exactly as the error names it>'
            }
```
one `jvmArgs` argument per distinct `module/package` the errors name, nothing else. Under D69, E7.2's `old_string`
(the same three lines) is replaced by this single line instead of the main-path text:
`// U-071 (<YYYY-MM-DD>): the --add-opens flags Robolectric 4.18.1 needs on JDK 25 are set in android.testOptions.unitTests.all above (design D7).`
The numstat of I7 is then recorded as measured (it is no longer `4 4`).

**Risk 9 forced edits (only under row D58).** In each of `activity/MainViewModel.kt`, `scheduler/WorkManagerScheduler.kt`,
`service/SharedPreferencesCheckpointStore.kt`, `service/WorkerEngineFactory.kt` (under `app/src/main/java/com/zegoggles/smssync/`):
`old_string` `    @ApplicationContext private val context: Context` → `new_string` `    @param:ApplicationContext private val context: Context`
(the rest of the line, a trailing comma or not, is outside `old_string` and stays). Recorded as forced changes with the
error verbatim.

**A13 forced edits (only under row D56).** `app/build.gradle`: `    compileSdkVersion 35` → `    compileSdk 35`;
`        minSdkVersion 24` → `        minSdk 24`; `        targetSdkVersion 35` → `        targetSdk 35`. Values unchanged.

**Class-root forced edit (only under row D55).** The one `jacocoClassRootPaths` line whose directory is missing, e.g.
`    kotlin: 'intermediates/built_in_kotlinc/debug/compileDebugKotlin/classes', // U-060: …` → the same line with the
directory AGP 9.5.2 writes (found by I3 step 9's `find`), comment `// U-071: AGP 9.5.2 output` appended; the guard
(`:222-229`) is not touched.

### 3.3 S2-I13 — `.github/workflows/ci.yml` (numstat `8 7`, six `-U0` hunks, L11)

| Id | `old_string` → `new_string` |
|----|-----------------------------|
| E13.1 | `        uses: actions/checkout@v4` → `        uses: actions/checkout@v7` |
| E13.2 | `        uses: actions/setup-java@v4` → `        uses: actions/setup-java@v6` |
| E13.3 | `        uses: actions/cache@v4` → `        uses: actions/cache@v6` (`replace_all`, two occurrences) |

**E13.4** `old_string`:
```
      # Gradle 9.5 / AGP 9.0 run on JDK 17+; this project builds and tests on JDK 25, declared in
      # gradle/gradle-daemon-jvm.properties. AGP 9.0 requires SDK Build Tools >= 36.0.0.
```
`new_string`:
```
      # Gradle 9.9 / AGP 9.5 run on JDK 17+; this project builds and tests on JDK 25, declared in
      # gradle/gradle-daemon-jvm.properties. AGP 9.5's SDK Build Tools minimum and default is 36.0.0
      # (developer.android.com/build/releases/agp-9-5-0-release-notes).
```
**E13.5** `      # AGP 9.0 needs Build Tools 36.0.0 (the runner image ships it today; this guards against image drift).` →
`      # AGP 9.5 needs Build Tools 36.0.0, its minimum and default (this step guards against runner-image drift).`

Nothing else in the workflow changes: `runs-on` (`:13`), triggers, cache keys and paths, the `sdkmanager` step and both
`./gradlew` commands keep their text (AC-15 (e), (h)). Q-4's table (Build Tools `36.0.0 | 36.0.0` under
"Minimum version | Default version") is what "minimum and default" restates; the log gives Q-4's table values and URL
beside it.

### 3.4 S2-I14 — comments and `code-location.md` (numstat `9 9`, `8 8`, `3 3`, L11)

`build.gradle`:

| Id | `old_string` | `new_string` |
|----|--------------|--------------|
| E14.1 | the three lines `:7-9`: `        // U-060: Gradle 9.5.1 / AGP 9.0.1 / KGP 2.3.21 run the build on JDK 25 (app bytecode stays 17).` / `        // AGP 9.0 needs Gradle >= 9.1.0, JDK >= 17, KGP >= 2.2.10, SDK Build Tools >= 36.0.0` / `        // (developer.android.com/build/releases/agp-9-0-0-release-notes).` | `        // U-071: Gradle 9.9.2 / AGP 9.5.2 / KGP 2.4.21 run the build on JDK 25 (app bytecode stays 17).` / `        // AGP 9.5 needs Gradle >= 9.6.0 and JDK >= 17, SDK Build Tools minimum and default 36.0.0 (agp-9-5-0 notes);` / `        // AGP 9 built-in Kotlin needs KGP >= 2.2.10 (developer.android.com/build/releases/agp-9-0-0-release-notes).` |
| E14.2 | `:12-13`: `        // U-060: KGP 2.3.21 (AGP 9 built-in Kotlin needs >= 2.2.10; declared here so a KGP newer than` / `        // AGP's runtime 2.2.10 is used). 2.4.x is excluded: Hilt 2.59.2 cannot read Kotlin 2.4 metadata.` | `        // U-060/U-071: KGP 2.4.21 (AGP 9 built-in Kotlin needs >= 2.2.10; declared here so a KGP newer than` / `        // AGP's runtime 2.2.10 is used). Kotlin 2.4 metadata needs Hilt 2.60 or newer (Dagger 2.60 release notes).` |
| E14.3 | `:15-16`: `        // U-057/U-060: KSP replaces kapt for Hilt. KSP 2.3.x is KSP2-only and the first line (2.3.1+)` / `        // with AGP 9 built-in Kotlin support; 2.3.6 includes the Windows KSP2 recompilation fix.` | `        // U-057/U-071: KSP replaces kapt for Hilt. KSP 2.3.x is KSP2-only and no longer tied to the Kotlin` / `        // version; never 2.3.13 (marked "Defect in release"). Dagger's KSP support is stable from KSP 2.3.9.` |
| E14.4 | `        // U-022/U-060: Hilt Gradle plugin (must precede app/build.gradle application of` | `        // U-022/U-071: Hilt Gradle plugin (must precede app/build.gradle application of` |
| E14.5 | `        // dependencies in app/build.gradle. 2.59.x is the first Hilt line with AGP 9 support.` | `        // dependencies in app/build.gradle. Hilt 2.59 and newer need AGP 9; 2.60 reads Kotlin 2.4 metadata.` |

`app/build.gradle`:

| Id | `old_string` | `new_string` |
|----|--------------|--------------|
| E14.6 | `// U-060: the standalone Kotlin Android plugin application was removed - AGP 9 provides built-in Kotlin (KGP 2.3.21 on the root classpath).` | `// U-060: the standalone Kotlin Android plugin application was removed - AGP 9 provides built-in Kotlin (KGP 2.4.21 on the root classpath, U-071).` |
| E14.7 | `:5-6`: `// U-060: KSP 2.3.6 (KSP2-only) matches the Kotlin 2.3.x line and supports AGP 9 built-in Kotlin.` / `// Hilt 2.59.2 supports KSP for mixed Java+Kotlin source modules and requires AGP 9.` | `// U-071: KSP 2.3.14 (KSP2-only; not tied to the Kotlin version since KSP 2.3.0) supports AGP 9 built-in Kotlin.` / `// Hilt 2.60.1 supports KSP for mixed Java+Kotlin source modules and requires AGP 9.` |
| E14.8 | `    // U-057/U-060: kotlin-stdlib matches the Kotlin Gradle plugin (2.3.21).` | `    // U-057/U-071: kotlin-stdlib matches the Kotlin Gradle plugin (2.4.21).` |
| E14.9 | `' // U-060: ASM 9.8 reads Java 25 class files. U-068: no test is configured below the minSdk of 24.` (end of `:160`) | `' // U-071: runs SDK 24 to 37 (sandbox ASM 9.11.1). U-068: no test is configured below the minSdk of 24.` |
| E14.10 | `' // U-060: bundles ByteBuddy 1.17.5 (Java 25)` (end of `:163`) | `' // U-071: bundles ByteBuddy 1.17.7 (Java 25)` |
| E14.11 | `    // U-060: Hilt 2.59.2 (plugin, runtime, compiler, testing all identical) - AGP 9 + Kotlin 2.3.x + KSP2.` | `    // U-071: Hilt 2.60.1 (plugin, runtime, compiler, testing all identical) - AGP 9 + Kotlin 2.4.x + KSP2.` |
| E14.12 | `" // U-060: first release with official Java 25 support` (end of `:212`) | `" // U-071: officially supports class files up to Java 27 (JaCoCo change history)` |

`sdlc/artifacts/engagement/code-location.md` (LF; rows `:25`, `:26`, `:29`; `:28` is U-068's):
```
E14.13  | Build system | Gradle 9.5.1 (wrapper: `./gradlew`), running on **JDK 25** (see Build Environment) |
     -> | Build system | Gradle 9.9.2 (wrapper: `./gradlew`), running on **JDK 25** (see Build Environment) |
E14.14  | Android Gradle Plugin | 9.0.1 (`com.android.application`, built-in Kotlin); Kotlin 2.3.21, KSP 2.3.6, Hilt 2.59.2 |
     -> | Android Gradle Plugin | 9.5.2 (`com.android.application`, built-in Kotlin); Kotlin 2.4.21, KSP 2.3.14, Hilt 2.60.1, androidx.hilt 1.4.0 |
E14.15  | Build tools | 36.0.0+ (AGP 9.0 minimum) |
     -> | Build tools | 36.0.0 (AGP 9.5's minimum and default; no `buildToolsVersion` is declared) |
```
Every new text avoids the AC-16 sweep strings and `alpha|beta|rc[0-9]` (L11). If ByteBuddy's resolved version at I8 is
not 1.17.7 (row D76), E14.10 names the resolved one. No new sentence claims that CI has run (AC-16 (e)).

## 4. Implementation Steps

### 4.0 Environment and conventions (every step)

```bash
# From the repository root. Never set MSYS_NO_PATHCONV for Gradle.
unset MSYS_NO_PATHCONV
W=sdlc/artifacts/build/sprints/sprint-025/U-071; E=$W/evidence; M=$E/mutations; TL=$E/tools
T=sdlc/artifacts/build/sprints/sprint-020/U-063/evidence/tools      # read-only: sanitize.py junit_totals.py junit_cases.py jacoco_pkgs.py
T68=sdlc/artifacts/build/sprints/sprint-024/U-068/evidence/tools   # read-only: sdk_dir.py jacoco_inventory.py jacoco_lines.py lint_ids.py
R=app/build/test-results/testDebugUnitTest
JX=app/build/reports/jacoco/jacocoTestReport/jacocoTestReport.xml
S=app/src/main/java/com/zegoggles/smssync; TS=app/src/test/java/com/zegoggles/smssync
BW=$S/service/BackupWorker.kt; RW=$S/service/RestoreWorker.kt
PROBE=$TS/mail/ssl/U071ProviderProbeTest.java
PLAN_HEAD=7c5e6073ebd4ddd2d9e737ded20e7c134b2fb97f; U068_START=4300ffa98370b77dcc4dd8d12142079aada8313a
SUPP=sdlc/artifacts/build/research/2026-11-21-u071-quote-supplement.md
SDK="$(python -I -X utf8 $T68/sdk_dir.py)"; AAPT2="$SDK/build-tools/36.0.0/aapt2"
JDKBIN="$(ls -d "/c/Program Files/Java/"jdk-25* | tail -1)/bin"
WORK=<the u071-work folder session A created>   # raw logs, copies, messages; one folder for the whole story (ruling 133)
START=<the commit recorded in I0 step 1>
VM_BASE=6739a619   # the maintenance commit of ruling 80 (Amendment A3)
gstate() { o=$("$JDKBIN/jps.exe" -l 2>/dev/null) || { echo "jps-failed stop (row D52)"; echo "gstate-end"; return 1; }
  printf '%s\n' "$o" | tr -d '\r' | grep -iE 'gradle|KotlinCompileDaemon' | while read -r pid cls; do
    case "$cls" in
      *KotlinCompileDaemon) echo "kotlin-daemon recorded" ;;
      *GradleDaemon) f=$(ls -t "$HOME"/.gradle/daemon/*/daemon-$pid.out.log 2>/dev/null | head -1)
        s=$(grep -oE 'Marking the daemon as (idle|busy)' "$f" 2>/dev/null | tail -n 1 | grep -oE 'idle|busy'); echo "gradle-daemon ${s:-unknown}" ;;
      *) echo "gradle-client-or-worker build" ;;
    esac; done; echo "gstate-end"; }
rs() { git diff --cached --quiet -- "$@" || { echo "rs-refused: staged changes"; return 1; }
  for f in "$@"; do
    case "$f" in gradlew.bat|build.gradle|gradle/verification-metadata.xml) c=true ;; *) c=false ;; esac
    git -c core.autocrlf=$c restore --source=HEAD --staged --worktree -- "$f" || return 1
    [ "$(git hash-object "$f")" = "$(git rev-parse "HEAD:$f")" ] || { echo "rs-hash-differs $f"; return 1; }
  done; p=$(git status --porcelain -- "$@"); [ -z "$p" ] || { echo "$p"; return 1; }; echo "rs-ok $#"; }
net() { r=NO-LOG; [ -s "$1" ] || { echo "net=NO-LOG"; return 1; }   # after every Gradle run, on its raw log; prints host and file name only (Amendment A6)
  r=ok
  if grep -qiE '(status code|response code:?|HTTP/[0-9.]+):? *(401|403|429|5[0-9][0-9])([^0-9]|$)|too many requests|retry-after|(^|[^a-z])rate[ -]?limit(s|ed|ing|ations?|[ -]?(exceeded|reached)|[a-z]*(exception|error)|er +(rejected|denied|refused))?([^a-z]|$)|quota exceeded' "$1"; then r=REFUSED
  elif grep -qE '(Connect|Read|Connection|connect) timed out|Connection reset|UnknownHostException|No such host' "$1"; then r=FAULT
  elif grep -qE 'Could not (GET|HEAD|download|get resource)' "$1"; then r=OTHER; fi
  echo "net=$r $(tail -n 1 "$1" | grep '^exit=' || echo no-exit-line)"; grep -E 'Could not (GET|HEAD|get resource)' "$1" | grep -oE "https?://[^' ]+" | sed -E 's#^https?://([^/]+)/.*/([^/]+)$#net-file \1 \2#' | LC_ALL=C sort -u
  [ $r = ok ]; }
again() { case "${1##*/}" in I14-final-writer*) echo "again=no complete pass (D114)"; return 1 ;; esac   # <raw log of the earlier run>: may that run be made once more?
  [ -s "$1" ] && grep -q '^wpf-started=' "$1" && { echo "again=no complete pass (D114)"; return 1; }
  net "$1"; case $r in ok|FAULT) echo "again=yes" ;; *) echo "again=no $r (D110, D111)"; return 1 ;; esac; }
lastrun() { echo "$WORK/logs/$(ls -t "$WORK/logs" | grep -E '(-writer.*|-(gates|enforced|uptodate|kotlinc|lint|probe|base|deps-release|deps-test|ci-parity|ci-coverage).*|wrapper-run.*|version.*|^(M-[123][ab]|T-[1-4]).*)\.log$' | grep -vE '(-cases|-msg|-lines|-ids)\.log$' | head -n 1)"; }   # newest raw Gradle log
keeplog() { [ -s "$1" ] || { echo "keep=no $1 is missing or empty"; return 1; }; n=1; while [ -e "${1%.log}-attempt$n.log" ]; do n=$((n + 1)); done; mv -- "$1" "${1%.log}-attempt$n.log" && echo "keep=ok attempt$n"; }
lastcontact() { grep -ohE '(last-contact|wpf-started|wpf-ended) 20[0-9-]{8}T[0-9:]{8}Z' "$W/implementation-log.md" | cut -d' ' -f2 | LC_ALL=C sort | tail -n 1; }
quiet12() { now=${2:-$(date -u +%Y-%m-%dT%H:%M:%SZ)}   # <last contact, UTC> [<now>: for the self-test only; no step passes it]
  for t in "$1" "$now"; do
    [[ $t =~ ^20[0-9]{2}-[0-9]{2}-[0-9]{2}T[0-9]{2}:[0-9]{2}:[0-9]{2}Z$ ]] && [ "$(date -u -d "$t" +%Y-%m-%dT%H:%M:%SZ 2>/dev/null)" = "$t" ] || { echo "quiet-NO-TIME [$t] is not a UTC time like 2026-12-23T03:08:35Z"; return 1; }; done
  s=$(date -u -d "$1" +%s); n=$(( $(date -u -d "$now" +%s) - s ))
  if [ $n -lt 0 ]; then echo "quiet-FUTURE $1 is after now"; return 1; elif [ $n -ge 43200 ]; then echo "quiet-ok hours=$(( n / 3600 ))"; else echo "quiet-NOT-YET earliest=$(date -u -d "@$(( s + 43200 ))" +%Y-%m-%dT%H:%M:%SZ)"; return 1; fi; }
wpfgo() { [ -s "$W/implementation-log.md" ] || { echo "wpf=no story log missing"; return 1; }   # may the complete pass start? reads the story's log in the repository
  at() { grep -obE "$1" "$W/implementation-log.md" | tail -n 1 | cut -d: -f1; }   # byte position of the last match: the order counts also within one line (B-14)
  st=$(at 'wpf-started 20[0-9]'); en=$(at '^- wpf-ended 20[0-9]'); vo=$(at 'wpf-(started|ended|void) 20[0-9]'); br=$(at "^- wpf-brief $(date -u +%Y-%m-%d) \"[^\"]{20,}\"")
  [ "${en:-0}" -ge "${st:-0}" ] || { echo "wpf=no a complete pass was started and has no wpf-ended line (D114)"; return 1; }
  [ "${br:-0}" -gt "${vo:-0}" ] || { echo "wpf=no the newest wpf- line is not a wpf-brief line of today (ruling 138, D114)"; return 1; }
  [ -d "$WORK/logs" ] || { echo "wpf=no work folder missing"; return 1; }
  if ls "$WORK/logs" | grep -q '^I14-final-writer'; then echo "wpf=no the raw log of a complete pass is still there (D114)"; return 1; fi
  quiet12 "$(lastcontact)" && echo "wpf=yes"; }
kcl() { (cd "$1" && find . -name '*.class' | LC_ALL=C sort); }   # compiled class set below a folder (Amendment A7, CMX)
base() { if [ -s "$WORK/$1-jacoco.xml" ] && [ "$(python -I -X utf8 $TL/jacoco_class_lines.py "$WORK/$1-jacoco.xml" | tr -d '\r' | sha256sum)" = "$(tr -d '\r' < $E/$1-jacoco-classes.txt | sha256sum)" ]; then echo "base-ok $1"; else echo "base-MISSING $1"; return 1; fi; }
lintnew() { E0="$E/I0-lint-ids.txt"; E3="$E/I3-lint-ids.txt"   # <ids file of this increment> <its lint text file>; ruling 134
  awk '$1 ~ /^[0-9]+$/{print $2}' "$1" | LC_ALL=C sort -u | while read -r id; do awk '$1 ~ /^[0-9]+$/{print $2}' "$E0" "$E3" | grep -qxF -- "$id" || echo "lint-new-id $(grep -F " $id " "$1" | tr -d '\r')"; done
  now=$(grep -oE 'Lint found [0-9]+ error' "$2" | grep -oE '[0-9]+' | sort -n | tail -1); was=$(grep -oE 'Lint found [0-9]+ error' "$E/I0-lint.txt" | grep -oE '[0-9]+' | sort -n | tail -1); echo "lint-errors was=${was:-?} now=${now:-?} $(grep -h '^exit=' "$2" | tr -d '\r')"; }
```
**The network (Amendment A6, ruling 136).** `net <raw log>` is run after **every** Gradle run, before its result is used.
`net=REFUSED` (429, 403, 401, any 5xx, "Too Many Requests", `Retry-After`, a rate-limit text) is D110: the session ends.
`net=FAULT` (a timeout, a reset connection, an unknown host) is D102, `net=OTHER` and `net=NO-LOG` (no log, or an empty one)
are D111. A refusal is never worked around: no other mirror, no changed repository order, no proxy, no download by hand.

**Running anything again (A6 correction).** Whatever row, protocol or ruling allows a Gradle run to be repeated (a list is in
the A6 section), the repeat is made only in this form, on the raw log of the earlier run:
`again <log> && keeplog <log> && <the run>`. `keeplog` renames the earlier log to the first free `…-attempt<n>.log`, so that no
record is overwritten (O-45). `again=no` ends the session: nothing is run, and
only the orchestrator's decision, quoted in the log, allows the run. `again` refuses a log with a sign of a refusal or
another fetch error, a missing log, and every log of the complete pass. It applies in the same session and in a later one,
to complete and to cut-off runs.
**`last-contact`.** After a refusal, and after a cut-off complete pass, the log gets a line `last-contact <time>`: `date -u
+%Y-%m-%dT%H:%M:%SZ`, taken once the run has ended and `gstate` shows no build. That moment is later than any request the
run made. The raw log's own time is not used, because Gradle need not have written a line for its last request.
`lastcontact` reads the latest of these lines and of the `wpf-started` and `wpf-ended` lines that WPF writes itself.

**One work folder (ruling 133).** `WORK` is the folder session A created, for the whole story; no session makes a new one.
Before the first edit of every increment from I4 on, `base <p>` must print `base-ok <p>`: the previous increment's coverage
report is there and gives back the committed class lines (plan-review O-39; this also ties the report to its class file,
O-40). `base-MISSING` is D109.
**`rs <file> …` is the only way a build file is restored from HEAD** (Amendment A4). It restores named files, proves each by
hash and by an empty porcelain line, and prints `rs-ok <n>`; anything else is a stop. It gives HEAD's exact bytes, except
for the three files whose working copy is CRLF in this checkout (`gradlew.bat`, `build.gradle`, the verification file;
L2), which get their CRLF form. `--staged` is there because git calls a file modified when its size differs from the size
in the index, without comparing content; it renews that entry and stages no change (`rs` refuses when something is staged).
**A build in progress** (ruling 96, Amendment A3) is a `gstate` line ending in `build` or `busy`: stop, start nothing.
`jps-failed` means `jps` is missing or did not run: nothing is known about running builds, so stop (row D52). A
`gradle-daemon idle` line is the normal state after any build and is not a stop (the orchestrator stops idle daemons
before a session); `kotlin-daemon recorded` is recorded only; `gradle-daemon unknown` (no log found) is reported before
any Gradle run. `gstate` prints no path and stops no process.

Shell state does not persist; every call sets what it needs. `WORK`, `SDK`, `JDKBIN` and the home folder are never
written into a repository file (evidence says "the work folder", "the SDK", "the JDK", "the Gradle cache").
`<p>` below is the evidence prefix of the previous increment that ran (I0 for I1; I1 for I3 if I2 moved).

**Helper tools** (I0 step 2, Write tool, into `$TL/`; QA re-runs them). Their text is fixed here.

| Tool | Source | Purpose |
|------|--------|---------|
| `oldtext_check.py` | this plan (tested on a `git archive HEAD` copy, L11) | every `old_string` of section 3 and the mutation and Risk 9 anchors occur the expected number of times |
| `gradlew_block.py` | this plan (tested on a synthetic generated file, L11) | AC-6 (b) proof: the block re-applied byte for byte, nothing else changed by hand |
| `vm_proof.py` | U-060 plan Step 6.3 script, verbatim lines marked `# U-060`, plus the added-component list | AC-17 (c), (d), (h) |
| `deps_resolved.py` | this plan (tested on U-060's `after-deps-releaseRuntime.txt`: 96 coordinates, `MULTI 0`) | AC-1 (k), AC-17 (e), IC-1 |
| `cov_floors.py` | this plan (tested on the current report: `RULES 18`) | per-package ratio against every floor, spare lines (AC-20 (b)) |
| `jacoco_class_lines.py` | this plan (tested on the current report) | per-class covered/total and classes without a counter (AC-14, AC-20 (d)) |
| `scan.py` | the detection rules of U-063's `sanitize.py` (IC-8), one process for many files (tested on U-067/U-068 evidence: no false hit) | hygiene check of every evidence file before `git add` |
| `r8_check.py` | this plan, iteration 2 (contract-verification R8-1 to R8-6; tested on U-068's `I0`/`I5-configuration.txt` and the current release outputs, L26) | header normalisation, section comparison, contract-bearing rules, manifest closure, contract-prefix seeds and usage; archive listing and reading (`zip-list`, `zip-read`, Amendment A3). AGP 9.5's section headers, `same-text`, `cov-diff`, `seeds-listed` (Amendment A5). Blob of the embedded text (LF, `git hash-object --no-filters`): `e51fd0a265e60b93a008665d045081c5573361cd`; checked when it is written (4.R, "Resuming session B") |
| `dist_proof.py` | this plan, Amendment A4 (tested on the committed jar and the installed 9.9.2) | I1 step 4: the wrapper jar refuses a wrong checksum before unpacking; the recorded download and its marker belong together |
| `cold_meta.py` | this plan, Amendment A6 (tested on five committed verification files: it names exactly the eight entries `6739a619` added) | offline list of parent POMs, BOMs and `.module` files a cold cache would read and the verification file does not list (VMP step 4a, I14 step 0) |
| `inv_check.py` | this plan, Amendment A7 (tested on the real I4 and I5 reports and logs) | CMX, from I6 on: `inventory` (ruling 140), `bound` (ruling 142), `kwarn` (compiler warnings from the writer pass, ruling 141) |
| `final_check.py` | this plan, Amendment A9 (tested on the committed evidence of I0 to I12 and a real set of test reports) | I14 and I14b only: `inventory` (I0 against now, by ruling), `mockito` (JEP 451 warning in the test reports, with a control), `added` (what the complete pass must add) |
| `U071ProviderProbeTest.java.txt` | this plan (U-063 IC-11 form; text corrected by Amendment A4) | the throwaway probe source (4.P); a `.txt` so it is never compiled where it is stored |
| `sanitize.py`, `junit_totals.py`, `junit_cases.py`, `jacoco_pkgs.py` | U-063 (`$T`, read-only) | log filtering with machine details replaced; XML totals; full case list; package ratios |
| `sdk_dir.py`, `jacoco_inventory.py`, `jacoco_lines.py`, `lint_ids.py` | U-068 (`$T68`, read-only) | SDK folder; U-060 class inventory; per-line coverage; lint rule IDs |

**Blobs of the ten files in `$TL`** (LF, `git hash-object --no-filters`; Amendment A4). Session A verified nine; eight keep
their blob, the probe changes, `dist_proof.py` is new:
`oldtext_check.py` `45d0b0b007b02705b65e9165e0abbdd9de7854ac`; `gradlew_block.py` `734258e33ceb7bceb9b13f948df307210eb2217c`;
`vm_proof.py` `4af9b32aa1c860a9d9706a2c3b6e8ed5eef05278`; `deps_resolved.py` `aa71a23d3aaa5d52e0d381cf7913666d93d31e25`;
`cov_floors.py` `7af8647c9bef62c1d6d5975c658a601d8aa77ee5`; `jacoco_class_lines.py` `6c8679cd79ce3129161da11e2aa15702236caa32`;
`scan.py` `e505d41313a5ef252a9ff004be4dc6d11abdf10c`; `r8_check.py` `e51fd0a265e60b93a008665d045081c5573361cd`
(Amendment A5, committed with I3; the I1 and I2 commits hold `dd7f88787e3694f22d730f37f4d41f72e4d26a8b`; the other nine keep theirs);
**new** `dist_proof.py` `9948d20580ff7729145509bc74f22dba3424ce46`; **changed** `U071ProviderProbeTest.java.txt`
`8e1c628f0ce9f0b0ed10c53ecb30d7e2a23824c4` (was `adfeb74285d2833a36ed3b62d0ad66fa093f2cfb`).
**Eleventh file, Amendment A6** (committed with I4; the ten above are unchanged by it): `cold_meta.py`
`dce2a40667c577acb946ed98022de04cd7acf554`.
**Twelfth file, Amendment A7** (written at I6 step 1, committed with I6; the eleven above are unchanged by it): `inv_check.py`
`522ea48bfc0a0d8cdf9f4b6edbbc95ce39345cc4`.
**Thirteenth file, Amendment A9** (written before I14 step 1, committed with I14; the twelve above are unchanged by it): `final_check.py`
`868d904b0339c7ba3ae607224ea9c283ff282386`.

`oldtext_check.py`:
```python
"""U-071 start-state text check (plan section 3, row D6): every old_string the plan edits or mutates must occur
exactly the expected number of times. usage (from the repository root): python -I -X utf8 oldtext_check.py [root]
Files are read with CRLF folded to LF (the working tree is CRLF for most files under core.autocrlf=true).
Prints 'OK|BAD <id> <file> count=<n> expected=<m>' per entry and 'ALL OK' or 'MISMATCH <k>'; exit 1 on any mismatch."""
import os, sys
root = sys.argv[1] if len(sys.argv) > 1 else '.'
B, A, C, L = 'build.gradle', 'app/build.gradle', '.github/workflows/ci.yml', 'sdlc/artifacts/engagement/code-location.md'
S = 'app/src/main/java/com/zegoggles/smssync/'
BW, RW = S + 'service/BackupWorker.kt', S + 'service/RestoreWorker.kt'
CHK = 'currentCoroutineContext().ensureActive()'
E = [
 ('E2', B, "        classpath 'com.google.devtools.ksp:com.google.devtools.ksp.gradle.plugin:2.3.6'\n", 1),
 ('E3', B, "        classpath 'com.android.tools.build:gradle:9.0.1'\n", 1),
 ('E4.1', B, "        classpath 'com.google.dagger:hilt-android-gradle-plugin:2.59.2'\n", 1),
 ('E4.2', A, "    implementation 'com.google.dagger:hilt-android:2.59.2'\n", 1),
 ('E4.3', A, "    ksp 'com.google.dagger:hilt-compiler:2.59.2'\n", 1),
 ('E4.4', A, "    testImplementation 'com.google.dagger:hilt-android-testing:2.59.2'\n", 1),
 ('E4.5', A, "    kspTest 'com.google.dagger:hilt-compiler:2.59.2'\n", 1),
 ('E5.1', B, "        classpath 'org.jetbrains.kotlin:kotlin-gradle-plugin:2.3.21'\n", 1),
 ('E5.2', A, "    implementation 'org.jetbrains.kotlin:kotlin-stdlib:2.3.21'\n", 1),
 ('E6.1', A, "    implementation 'androidx.hilt:hilt-work:1.2.0'\n", 1),
 ('E6.2', A, "    ksp 'androidx.hilt:hilt-compiler:1.2.0'\n", 1),
 ('E7.1', A, "'org.robolectric:robolectric:4.15.1'", 1),
 ('E7.2', A, "// U-005: The --add-opens jvmArgs block that was added as a stopgap for Robolectric 4.3.1\n"
             "// incompatibility with JDK 17 has been removed. Robolectric 4.15.x handles JDK 17-25\n"
             "// natively and no longer requires these JVM flags (re-verified on JDK 25 in U-060).\n", 1),
 ('E7.3-anchor', A, "            includeAndroidResources = true\n", 1),
 ('E8', A, "'org.mockito:mockito-core:5.18.0'", 1),
 ('E9', A, '"com.google.truth:truth:1.4.4"', 1),
 ('E10', A, "'com.icegreen:greenmail-junit4:2.1.3'", 1),
 ('E11', A, "'com.google.auto.service:auto-service:1.0'", 1),
 ('E12', A, 'toolVersion = "0.8.14"', 1),
 ('E13.1', C, "        uses: actions/checkout@v4\n", 1),
 ('E13.2', C, "        uses: actions/setup-java@v4\n", 1),
 ('E13.3', C, "        uses: actions/cache@v4\n", 2),
 ('E13.4', C, "      # Gradle 9.5 / AGP 9.0 run on JDK 17+; this project builds and tests on JDK 25, declared in\n"
              "      # gradle/gradle-daemon-jvm.properties. AGP 9.0 requires SDK Build Tools >= 36.0.0.\n", 1),
 ('E13.5', C, "      # AGP 9.0 needs Build Tools 36.0.0 (the runner image ships it today; this guards against image drift).\n", 1),
 ('E14.1', B, "        // U-060: Gradle 9.5.1 / AGP 9.0.1 / KGP 2.3.21 run the build on JDK 25 (app bytecode stays 17).\n"
              "        // AGP 9.0 needs Gradle >= 9.1.0, JDK >= 17, KGP >= 2.2.10, SDK Build Tools >= 36.0.0\n"
              "        // (developer.android.com/build/releases/agp-9-0-0-release-notes).\n", 1),
 ('E14.2', B, "        // U-060: KGP 2.3.21 (AGP 9 built-in Kotlin needs >= 2.2.10; declared here so a KGP newer than\n"
              "        // AGP's runtime 2.2.10 is used). 2.4.x is excluded: Hilt 2.59.2 cannot read Kotlin 2.4 metadata.\n", 1),
 ('E14.3', B, "        // U-057/U-060: KSP replaces kapt for Hilt. KSP 2.3.x is KSP2-only and the first line (2.3.1+)\n"
              "        // with AGP 9 built-in Kotlin support; 2.3.6 includes the Windows KSP2 recompilation fix.\n", 1),
 ('E14.4', B, "        // U-022/U-060: Hilt Gradle plugin (must precede app/build.gradle application of\n", 1),
 ('E14.5', B, "        // dependencies in app/build.gradle. 2.59.x is the first Hilt line with AGP 9 support.\n", 1),
 ('E14.6', A, "// U-060: the standalone Kotlin Android plugin application was removed - AGP 9 provides built-in Kotlin (KGP 2.3.21 on the root classpath).\n", 1),
 ('E14.7', A, "// U-060: KSP 2.3.6 (KSP2-only) matches the Kotlin 2.3.x line and supports AGP 9 built-in Kotlin.\n"
              "// Hilt 2.59.2 supports KSP for mixed Java+Kotlin source modules and requires AGP 9.\n", 1),
 ('E14.8', A, "    // U-057/U-060: kotlin-stdlib matches the Kotlin Gradle plugin (2.3.21).\n", 1),
 ('E14.9', A, "' // U-060: ASM 9.8 reads Java 25 class files. U-068: no test is configured below the minSdk of 24.\n", 1),
 ('E14.10', A, "' // U-060: bundles ByteBuddy 1.17.5 (Java 25)\n", 1),
 ('E14.11', A, "    // U-060: Hilt 2.59.2 (plugin, runtime, compiler, testing all identical) - AGP 9 + Kotlin 2.3.x + KSP2.\n", 1),
 ('E14.12', A, '" // U-060: first release with official Java 25 support\n', 1),
 ('E14.13', L, "| Build system | Gradle 9.5.1 (wrapper: `./gradlew`), running on **JDK 25** (see Build Environment) |\n", 1),
 ('E14.14', L, "| Android Gradle Plugin | 9.0.1 (`com.android.application`, built-in Kotlin); Kotlin 2.3.21, KSP 2.3.6, Hilt 2.59.2 |\n", 1),
 ('E14.15', L, "| Build tools | 36.0.0+ (AGP 9.0 minimum) |\n", 1),
 ('M-1', BW, "                " + CHK + "\n", 1),
 ('M-2', RW, "                    " + CHK + "\n\n                    val item = msgs[currentRestoredItem]\n", 1),
 ('M-3', RW, "                    " + CHK + "\n\n                    val values = items[currentRestoredItem]\n", 1),
 ('R9.1', S + 'activity/MainViewModel.kt', "    @ApplicationContext private val context: Context", 1),
 ('R9.2', S + 'scheduler/WorkManagerScheduler.kt', "    @ApplicationContext private val context: Context", 1),
 ('R9.3', S + 'service/SharedPreferencesCheckpointStore.kt', "    @ApplicationContext private val context: Context", 1),
 ('R9.4', S + 'service/WorkerEngineFactory.kt', "    @ApplicationContext private val context: Context", 1),
]
bad = 0
for i, f, old, want in E:
    text = open(os.path.join(root, f), encoding='utf-8', newline='').read().replace('\r\n', '\n')
    n = text.count(old)
    bad += n != want
    print(f"{'OK ' if n == want else 'BAD'} {i} {f} count={n} expected={want}")
print('ALL OK' if not bad else f'MISMATCH {bad}')
sys.exit(1 if bad else 0)
```

`gradlew_block.py`:
```python
"""Check the gradlew LOCAL ADDITION block after a wrapper regeneration (U-071 S2-I1, story AC-6 (b)).
usage: python -I -X utf8 gradlew_block.py <start gradlew> <generated gradlew> <final gradlew>
Passes (exit 0) only if: all three files are LF-only; the start file's lines 117-127 are the block (first line
starts '# >>> LOCAL ADDITION', last is '# <<< END LOCAL ADDITION <<<') with line 116 blank; the generated file
has no block and still defines cygwin=false and msys=false; and the final file equals the generated file
with one blank line and the block inserted directly after the first 'esac' line that follows the
'case "$( uname )" in' line. Prints the block's SHA-256 (equal to `sed -n 117,127p <start> | sha256sum`)."""
import hashlib, sys
def read(p):
    b = open(p, 'rb').read()
    return b, b.split(b'\n')
(sb, s), (gb, g), (fb, f) = read(sys.argv[1]), read(sys.argv[2]), read(sys.argv[3])
ok = True
def check(cond, msg):
    global ok
    ok = ok and bool(cond)
    print(('OK   ' if cond else 'FAIL ') + msg)
check(not any(b'\r' in x for x in (sb, gb, fb)), 'LF-only line endings in the three files')
block = s[116:127]
check(len(block) == 11 and block[0].startswith(b'# >>> LOCAL ADDITION') and block[-1] == b'# <<< END LOCAL ADDITION <<<',
      'start lines 117-127 are the LOCAL ADDITION block')
check(s[115] == b'', 'start line 116 is blank')
check(not any(x.startswith(b'# >>> LOCAL ADDITION') for x in g), 'generated file carries no block')
check(b'cygwin=false' in g and b'msys=false' in g, 'generated file defines cygwin=false and msys=false')
c = next((i for i, x in enumerate(g) if x.startswith(b'case "$( uname )" in')), None)
e = None if c is None else next((i for i in range(c, len(g)) if g[i] == b'esac'), None)
check(e is not None, 'generated file has the uname case block and its esac')
if e is not None:
    check(f == g[:e + 1] + [b''] + block + g[e + 1:],
          'final = generated + one blank line + the block after the esac at generated line %d' % (e + 1))
print('block sha256', hashlib.sha256(b'\n'.join(block) + b'\n').hexdigest())
sys.exit(0 if ok else 1)
```

`vm_proof.py`:
```python
"""Additions-only proof for gradle/verification-metadata.xml. Lines marked U-060 are the U-060 plan Step 6.3
script, unchanged; U-071 adds the list of added components and their groups (design D5 step 5).
usage: python -I -X utf8 vm_proof.py <old.xml> <new.xml> <added-components-out>
Exit 0 only if the configuration block is unchanged, 0 entries are removed or altered and more than 0 added."""
import collections, sys, xml.etree.ElementTree as ET
NS = '{https://schema.gradle.org/dependency-verification}'                                   # U-060
def load(p):                                                                                  # U-060
    r = ET.parse(p).getroot(); s = set()                                                      # U-060
    for c in r.iter(NS + 'component'):                                                        # U-060
        for a in c.findall(NS + 'artifact'):                                                  # U-060
            for h in a: s.add((c.get('group'), c.get('name'), c.get('version'), a.get('name'), h.tag[len(NS):], h.get('value')))  # U-060
    return s, ET.tostring(r.find(NS + 'configuration'))                                       # U-060
old, oc = load(sys.argv[1]); new, nc = load(sys.argv[2])                                      # U-060
print('configuration block unchanged:', oc == nc)                                             # U-060
print('removed-or-altered entries:', len(old - new)); [print('  -', e) for e in sorted(old - new)]  # U-060
print('added entries:', len(new - old))                                                       # U-060
comps = sorted({e[:3] for e in new - old})
open(sys.argv[3], 'w', encoding='utf-8').write(''.join(f'{g}:{n}:{v}\n' for g, n, v in comps))
print('added components:', len(comps))
for g, k in sorted(collections.Counter(c[0] for c in comps).items()):
    print(f'  group {g}: {k}')
sys.exit(0 if (oc == nc and not (old - new) and (new - old)) else 1)
```

`deps_resolved.py`:
```python
"""Resolved coordinates of one configuration from `gradlew :app:dependencies` text output (U-071, AC-17 (e), IC-1).
usage: python -I -X utf8 deps_resolved.py <dependencies.log> <configuration> <coords-out> <tree-out>
Writes the configuration's tree lines to <tree-out>, and to <coords-out> the sorted unique resolved
'group:artifact:version' (for 'a:b:1 -> 2' the 2; for 'a:b:1 -> c:d:3' the c:d:3; 'project :x' as is).
Constraint lines '(c)' and not-resolved lines '(n)' are skipped; '(*)' repeats count once.
Prints 'TOTAL <n> MULTI <k>' where MULTI counts group:artifact pairs resolved at more than one version.
Exit 1 if the configuration is not found or empty."""
import collections, re, sys
log, conf, coords_out, tree_out = sys.argv[1:5]
tree, coords, inside = [], set(), False
pat = re.compile(r'^[| ]*[+\\]--- (.+?)(?: \((c|n|\*)\))?$')
for raw in open(log, encoding='utf-8', errors='replace'):
    line = raw.rstrip('\r\n')
    if not inside:
        inside = line.startswith(conf + ' - ')
        if inside:
            tree.append(line)
        continue
    if line.strip() == '':
        break
    tree.append(line)
    m = pat.match(line)
    if not m or m.group(2) in ('c', 'n'):
        continue
    body = m.group(1)
    if body.startswith('project '):
        coords.add(body.split(' (')[0])
        continue
    left, _, right = body.partition(' -> ')
    g = left.split(':')
    if len(g) < 2:
        continue
    if right and ':' in right:
        r = right.split(' ')[0].split(':')
        coords.add(f'{r[0]}:{r[1]}:{r[2] if len(r) > 2 else "?"}')
    else:
        ver = right.split(' ')[0] if right else (g[2].split(' ')[0] if len(g) > 2 else '?')
        coords.add(f'{g[0]}:{g[1]}:{ver}')
open(tree_out, 'w', encoding='utf-8').write('\n'.join(tree) + '\n')
open(coords_out, 'w', encoding='utf-8').write(''.join(c + '\n' for c in sorted(coords)))
multi = [k for k, n in collections.Counter(c.rsplit(':', 1)[0] for c in coords if not c.startswith('project ')).items() if n > 1]
print(f'TOTAL {len(coords)} MULTI {len(multi)}' + ''.join(f'\nMULTI {k}' for k in sorted(multi)))
sys.exit(0 if coords else 1)
```

`cov_floors.py`:
```python
"""Per-package LINE coverage against the configured JaCoCo floors, with spare lines (U-071, design D8).
usage: python -I -X utf8 cov_floors.py <app/build.gradle> <jacocoTestReport.xml>
Floors are read from the violationRules block: each "includes = ['<pattern>']" with the next "minimum = <f>".
A package is checked against every rule whose pattern matches its dotted name ('*' matches any characters).
spare = covered - ceil(f * total), computed exactly (fractions); if JaCoCo rounds the ratio to the floor's
decimals, that can only make a pass easier, so 'spare' is the conservative margin. One line per (package,
rule), then 'RULES <n> MIN-SPARE <m>'. Exit 1 if a package is below a floor or no rule was read."""
import math, re, sys
import xml.etree.ElementTree as ET
from fractions import Fraction
text = open(sys.argv[1], encoding='utf-8').read()
block = text[text.index('violationRules'):]
found = re.findall(r"includes = \['([^']+)'\][\s\S]*?minimum = ([0-9.]+)", block)
rules = [(p, Fraction(f), re.compile('^' + re.escape(p).replace(r'\*', '.*') + '$')) for p, f in found]
root = ET.parse(sys.argv[2]).getroot()
bad, low = False, None
for pkg in sorted(root.findall('package'), key=lambda x: x.get('name')):
    name = pkg.get('name').replace('/', '.')
    line = next((c for c in pkg.findall('counter') if c.get('type') == 'LINE'), None)
    cov = int(line.get('covered')) if line is not None else 0
    tot = cov + (int(line.get('missed')) if line is not None else 0)
    for pat, floor, rx in rules:
        if not rx.match(name):
            continue
        spare = cov - math.ceil(floor * tot)
        ok = tot == 0 or Fraction(cov, tot) >= floor
        bad = bad or not ok
        low = spare if low is None else min(low, spare)
        print(f"{name} rule={pat} floor={float(floor):.2f} {cov}/{tot} "
              f"ratio={(cov / tot if tot else 0):.4f} spare={spare} {'OK' if ok else 'BELOW'}")
print(f'RULES {len(rules)} MIN-SPARE {low}')
sys.exit(1 if bad or not rules else 0)
```

`jacoco_class_lines.py`:
```python
"""Per-class LINE counters of a JaCoCo XML report (U-071; class-level companion of U-060's inventory).
usage: python -I -X utf8 jacoco_class_lines.py <jacocoTestReport.xml>
Prints '<package/Class> covered/total' for every class with a LINE counter, then 'NOCOUNTER <package/Class>'
for classes without one (interfaces, generated classes JaCoCo filters), each group sorted.
Exit 1 if the report lists no class."""
import sys
import xml.etree.ElementTree as ET
root = ET.parse(sys.argv[1]).getroot()
rows, none = [], []
for pkg in root.iter('package'):
    for cls in pkg.findall('class'):
        c = next((x for x in cls.findall('counter') if x.get('type') == 'LINE'), None)
        if c is None:
            none.append(f"NOCOUNTER {cls.get('name')}")
        else:
            cov, mis = int(c.get('covered')), int(c.get('missed'))
            rows.append(f"{cls.get('name')} {cov}/{cov + mis}")
for r in sorted(rows) + sorted(none):
    print(r)
sys.exit(0 if rows or none else 1)
```

`scan.py`:
```python
"""Fail-closed hygiene scan of evidence files before a commit (the detection rules of U-063's sanitize.py, IC-8),
one process for many files. usage (from the repository root): python -I -X utf8 scan.py <file> [<file> ...]
Flags the repository root, the home directory, the user name, the host name, a profile path, the
application-data folder name and e-mail-like tokens. Prints 'OK <file>' or 'HIT <file>:<line numbers>'
(never the text). Exit 1 on any hit. The folder-name pattern is assembled from parts so this file passes."""
import os, re, socket, sys
def forms(path):
    if not path:
        return []
    fwd = path.replace('\\', '/')
    out = {path, fwd, fwd.replace('/', '\\')}
    m = re.match(r'^([A-Za-z]):/(.*)$', fwd)
    if m:
        out.add('/' + m.group(1).lower() + '/' + m.group(2))
    return list(out)
tokens = forms(os.getcwd()) + forms(os.path.expanduser('~'))
tokens += [os.environ.get('USERNAME') or os.environ.get('USER') or '', socket.gethostname(), os.environ.get('COMPUTERNAME') or '']
tokens = [t.lower() for t in tokens if len(t) >= 3]
bad = re.compile('Users[/\\\\]|' + 'App' + 'Data' + r'|[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+\.[A-Za-z]{2,}', re.I)
rc = 0
for path in sys.argv[1:]:
    hits = [n for n, line in enumerate(open(path, encoding='utf-8', errors='replace'), 1)
            if bad.search(line) or any(t in line.lower() for t in tokens)]
    if hits:
        rc = 1
        print('HIT ' + path + ':' + ','.join(map(str, hits[:20])))
    else:
        print('OK ' + path)
sys.exit(rc)
```

`r8_check.py` (iteration 2; `seeds-diff` mode and the `closure` count lines added in iteration 3):
```python
"""R8 evidence for U-071 (contract-verification R8-1 to R8-6). usage (from the repository root):
  python -I -X utf8 r8_check.py normalize <configuration.txt> <out>     R8-6: one '=== <key>' line per section, then its
        body; key = kind:artifact without version, Gradle version or transform hash; sections sorted by key
  python -I -X utf8 r8_check.py compare <old normalized> <new normalized>   per key: EQUAL, CHANGED +a -r, ADDED, REMOVED
  python -I -X utf8 r8_check.py rules <normalized> <proguard-rules.pro>    R8-4: the contract-bearing rules are present
  python -I -X utf8 r8_check.py closure <packaged release manifest dump> <mapping.txt>   R8-2: manifest classes identity-mapped
  python -I -X utf8 r8_check.py core <seeds.txt|usage.txt> <out>        R8-3: entries of the contract prefixes only
  python -I -X utf8 r8_check.py seeds-diff <old seeds-core> <new seeds-core> <I4|I5|I6|other> [--prev-ksp=<file>] [<generated root> ...]
        ruling 58: every added (+) or removed (-) line printed with the pattern it matched, or FORBIDDEN / NO MATCH /
        NOT-GENERATED; a class of the app's own package must have its source under one of the generated roots (a
        removed line may instead be found as '.../java/<path>.java' in the previous increment's KSP file list)
  python -I -X utf8 r8_check.py services <release apk> <mapping.txt> <out>   Amendment A1: each META-INF/services entry
        with its name and implementation lines translated to original names through mapping.txt
  python -I -X utf8 r8_check.py section <normalized> <key> <out>        Amendment A1: the body of one section, to compare
        with the jar file's own content
  python -I -X utf8 r8_check.py zip-list <archive> <out>               Amendment A3: entry names, one per line, byte order, LF
  python -I -X utf8 r8_check.py zip-read <archive> <entry or pattern> <out>   Amendment A3: the entry's bytes unchanged; for
        a pattern ('*') all matching entries in archive order, one after the other; exit 1 and no output file if none matches
  python -I -X utf8 r8_check.py same-text <old> <new>                  Amendment A5: equal once CRLF is read as LF (in memory);
        the byte result is printed too
  python -I -X utf8 r8_check.py cov-diff <old jacoco-classes> <new jacoco-classes> <old jacoco.xml> <new jacoco.xml>
        Amendment A5: FELL, TOTAL, GONE, NEW, LINE-LOST and LINE-GONE fail, and so do missing reports; ROSE is recorded; in
        activity, falls (and lost lines) of together at most 10 are NOISE
  python -I -X utf8 r8_check.py seeds-listed <old seeds-core> <new seeds-core> <old mapping> <new mapping> <old dex> <new dex>
        Amendment A5, I3 only: every changed line must be an added abstract method that both release builds contain alike
Exit 1 when a check fails (compare: when any key is not EQUAL; seeds-diff: when any line is not MATCH)."""
import fnmatch, os, re, sys, zipfile
PREFIXES = ('com.zegoggles.smssync.', 'androidx.work.', 'com.google.crypto.tink.', 'androidx.core.app.CoreComponentFactory',
            'androidx.profileinstaller.', 'androidx.room.MultiInstance')
HEAD = '# The proguard configuration file for the following section is '
END = '# End of content from '
def key(path):
    p = path.strip().replace('\\', '/')
    m = re.match(r'^(.*?) \(extracted file: (.+)\)$', p)   # AGP 9.5's header: <coordinate or label> (extracted file: <path>)
    if m:
        lib = re.match(r'^[\w.\-]+:([\w.\-]+):[\w.\-]+$', m.group(1))
        if lib and m.group(2).split('/')[-2:-1] == ['transformed']:   # the path no longer names the library
            return 'lib:' + lib.group(1) + '/' + m.group(2).rsplit('/', 1)[-1]
        p = m.group(2)
    if p == '<unknown>':
        return 'unknown'
    name = p.rsplit('/', 1)[-1]
    if '/aapt_proguard_file/' in p:
        return 'aapt:' + name
    if '/default_proguard_files/' in p:
        return 'agp-default:' + re.sub(r'-\d[\w.\-]*$', '', name)
    if '/generated_proguard_file/' in p:
        return 'generated:' + name
    if p.endswith('/app/proguard-rules.pro'):
        return 'app:proguard-rules.pro'
    m = re.search(r'/transformed/shrink-rules/(.+)$', p)
    if m:
        return 'jar-rules:' + m.group(1)
    m = re.search(r'/transformed/([^/]+)/(.+)$', p)
    if m:
        return 'lib:' + re.sub(r'-\d[\w.\-]*$', '', m.group(1)) + '/' + m.group(2)
    return 'other:' + name
def sections(path):
    out, stray, cur, body = [], [], None, []
    for n, raw in enumerate(open(path, encoding='utf-8', errors='replace'), 1):
        line = raw.rstrip('\r\n')
        if line.startswith(HEAD):
            if cur is not None: stray.append(f'line {n}: a header inside {cur}')
            cur, body = key(line[len(HEAD):]), []
        elif line.startswith(END):
            if cur is None: stray.append(f'line {n}: an end line without a header')
            else: out.append((cur, body))
            cur = None
        elif cur is not None:
            body.append(line)
        elif line.strip():
            stray.append(f'line {n}: {line}')
    if cur is not None: stray.append(f'end of file: {cur} has no end line')
    return out, stray
def read_norm(path):
    d, cur = {}, None
    for raw in open(path, encoding='utf-8'):
        line = raw.rstrip('\n')
        if line.startswith('=== '):
            cur = line[4:]; d.setdefault(cur, [])
        elif cur is not None:
            d[cur].append(line)
    return d
def trim(lines):
    n = len(lines)
    while n and not lines[n - 1].strip(): n -= 1
    return lines[:n]
def read_map(path):
    cls, mem, cur = {}, {}, None
    for raw in open(path, encoding='utf-8', errors='replace'):
        line = raw.rstrip('\r\n')
        m = re.match(r'^(\S+) -> (\S+):$', line)
        if m:
            cur = m.group(1); cls[cur] = m.group(2); continue
        m = re.match(r'^\s+(?:\d+:\d+:)?(\S+ [^\s(]+\([^)]*\))(?::\d+){0,2} -> (\S+)$', line)
        if m and cur: mem.setdefault((cur, m.group(1)), set()).add(m.group(2))
    return cls, mem
def dex_methods(path):
    d = open(path, 'rb').read()
    u = lambda o: int.from_bytes(d[o:o + 4], 'little')
    h = lambda o: int.from_bytes(d[o:o + 2], 'little')
    def leb(o):
        r = s = 0
        while True:
            b = d[o]; o += 1; r |= (b & 127) << s; s += 7
            if b < 128: return r, o
    def string(i):
        o = u(u(60) + 4 * i); _, o = leb(o); return d[o:d.index(b'\0', o)].decode('utf-8', 'replace')
    typ = lambda i: string(u(u(68) + 4 * i))
    def proto(i):
        o = u(76) + 12 * i; par = u(o + 8)
        return '(' + ''.join(typ(h(par + 4 + 2 * k)) for k in range(u(par) if par else 0)) + ')' + typ(u(o + 4))
    out = {}
    for i in range(u(96)):
        base = u(100) + 32 * i; o = u(base + 24)
        if not o: continue
        n = []
        for _ in range(4):
            v, o = leb(o); n.append(v)
        for _ in range(n[0] + n[1]): _, o = leb(o); _, o = leb(o)
        for count in n[2:]:
            idx = 0
            for _ in range(count):
                diff, o = leb(o); acc, o = leb(o); code, o = leb(o); idx += diff
                q = u(92) + 8 * idx
                out[(typ(u(base)), string(u(q + 4)) + proto(h(q + 2)))] = (acc, code != 0)
    return out
mode = sys.argv[1]
if mode == 'normalize':
    secs, stray = sections(sys.argv[2])
    if stray:
        for s in stray: print('OUTSIDE', s)
        sys.exit(f'outside={len(stray)}: text outside a section; nothing written')
    seen = {}
    with open(sys.argv[3], 'w', encoding='utf-8') as f:
        for k, body in sorted(secs, key=lambda s: s[0]):
            n = seen[k] = seen.get(k, 0) + 1
            f.write(f'=== {k}' + (f' #{n}' if n > 1 else '') + '\n' + ''.join(b + '\n' for b in body))
    print(f'sections={len(secs)} keys={len(seen)}')
    sys.exit(0 if secs else 1)
if mode == 'compare':
    a, b = read_norm(sys.argv[2]), read_norm(sys.argv[3])
    bad = 0
    for k in sorted(set(a) | set(b)):
        if k not in b: print('REMOVED', k); bad += 1
        elif k not in a: print('ADDED', k); bad += 1
        elif a[k] == b[k]: print('EQUAL', k)
        elif trim(a[k]) == trim(b[k]): print('TRAILING-BLANKS', k, len(a[k]) - len(trim(a[k])), '->', len(b[k]) - len(trim(b[k])))
        else:
            add = sum(1 for x in b[k] if x not in a[k]); rem = sum(1 for x in a[k] if x not in b[k])
            print(f'CHANGED +{add} -{rem}', k); bad += 1
    print('ALL EQUAL' if not bad else f'DIFFERENT {bad}')
    sys.exit(1 if bad else 0)
if mode == 'rules':
    d = read_norm(sys.argv[2]); text = '\n'.join(l for v in d.values() for l in v)
    def has(s): return s in text
    checks = [
        ('a|b worker names or constructors', has('-keepnames @androidx.hilt.work.HiltWorker class * extends androidx.work.ListenableWorker')
             or ('-keep public class * extends androidx.work.ListenableWorker {' in text and 'public <init>(...);' in text)),
        ('a -keepnames @HiltWorker', has('-keepnames @androidx.hilt.work.HiltWorker class * extends androidx.work.ListenableWorker')),
        ('b -keep ListenableWorker constructors', has('-keep public class * extends androidx.work.ListenableWorker {') and has('public <init>(...);')),
        ('c -keep WorkerParameters', has('-keep class androidx.work.WorkerParameters')),
        ('d Tink protobuf fields', has('-keepclassmembers class * extends com.google.crypto.tink.shaded.protobuf.GeneratedMessageLite {') and has('<fields>;')),
        ('e SystemForegroundService <init>', has('-keep class androidx.work.impl.foreground.SystemForegroundService { <init>(); }')),
        ('f Hilt @EntryPoint', has('-keep,allowobfuscation,allowshrinking @dagger.hilt.EntryPoint class *')),
    ]
    agp = next((v for k, v in d.items() if k.startswith('agp-default:proguard-android-optimize.txt')), [])
    agptext = '\n'.join(agp)
    checks.append(('AGP default -keepattributes has Signature and RuntimeVisibleAnnotations',
                   '-keepattributes' in agptext and 'Signature' in agptext and 'RuntimeVisibleAnnotations' in agptext))
    strip = lambda ls: [x for x in '\n'.join(ls).rstrip('\n').split('\n')]
    app = strip(d.get('app:proguard-rules.pro', []))
    pro = strip([l.rstrip('\r') for l in open(sys.argv[3], encoding='utf-8').read().split('\n')])
    checks.append(('g app:proguard-rules.pro section equals the committed file', app == pro))
    checks.append(('g -dontoptimize present', '-dontoptimize' in app))
    for name, ok in checks: print(('OK   ' if ok else 'FAIL ') + name)
    sys.exit(0 if all(ok for name, ok in checks if not name.startswith(('a -', 'b -'))) else 1)
if mode == 'closure':
    names = set(re.findall(r':(?:name|appComponentFactory)\(0x[0-9a-f]+\)="([A-Za-z0-9_.$]+)"', open(sys.argv[2], encoding='utf-8').read()))
    mapped = {}
    for line in open(sys.argv[3], encoding='utf-8', errors='replace'):
        m = re.match(r'^([A-Za-z0-9_.$]+) -> ([A-Za-z0-9_.$]+):$', line.rstrip('\r\n'))
        if m: mapped[m.group(1)] = m.group(2)
    bad = 0
    for n in sorted(names):
        if n in mapped:
            ok = mapped[n] == n; bad += not ok
            print(('OK   ' if ok else 'FAIL ') + f'{n} -> {mapped[n]}')
        elif re.match(r'^[a-z][\w]*(\.[\w$]+)+$', n) and re.match(r'^[A-Z]\w*[a-z]', n[n.rfind('.') + 1:]):
            print(f'NOT-IN-MAPPING {n}')
    print(f'manifest-classes-in-mapping={sum(1 for n in names if n in mapped)} not-identity={bad}')
    sys.exit(1 if bad else 0)
if mode == 'seeds-diff':
    HILT = ['Hilt_*', '*_Factory', '*_HiltModules*', '*_HiltModule', '*_AssistedFactory*', '*_MembersInjector',
            '*_GeneratedInjector', '*_HiltComponents*', '*_ComponentTreeDeps', 'Dagger*']
    HILT_PKG = ['hilt_aggregated_deps.*', 'dagger.hilt.internal.aggregatedroot.codegen.*']
    KOTLIN = [r'\$default\(', r'access\$', r'\bCompanion\b', r'\$WhenMappings', r'\$EntriesMappings', r'\$\$delegatedProperties']
    WORKER = re.compile(r'^com\.zegoggles\.smssync\.(service\.BackupWorker|service\.RestoreWorker|worker\.BackupTriggerWorker): '
                        r'(BackupWorker|RestoreWorker|BackupTriggerWorker)\(')
    old = open(sys.argv[2], encoding='utf-8').read().splitlines()
    new = open(sys.argv[3], encoding='utf-8').read().splitlines()
    inc = sys.argv[4]
    prev_ksp = [a.split('=', 1)[1] for a in sys.argv[5:] if a.startswith('--prev-ksp=')]
    roots = [a for a in sys.argv[5:] if not a.startswith('--prev-ksp=')]
    prev = [l.strip() for p in prev_ksp for l in open(p, encoding='utf-8')]
    LIBRARY = ('androidx.work.', 'androidx.core.app.', 'androidx.profileinstaller.', 'androidx.room.')
    from collections import Counter
    co, cn = Counter(old), Counter(new)
    changed = [('-', l) for l in sorted((co - cn).elements())] + [('+', l) for l in sorted((cn - co).elements())]
    bad = 0
    for sign, line in changed:
        cls, _, member = line.partition(': ')
        simple = cls[cls.rfind('.') + 1:]
        top = simple.split('$')[0]
        if cls.startswith('com.google.crypto.tink.') or WORKER.match(line):
            verdict = 'FORBIDDEN'
        elif cls.startswith(LIBRARY) or (inc == 'I5' and not cls.startswith('com.zegoggles.smssync.')):
            verdict = 'NO MATCH'
        elif inc in ('I4', 'I6'):
            pat = next((p for p in HILT if fnmatch.fnmatchcase(simple, p) or fnmatch.fnmatchcase(top, p)), None) \
                or next((p for p in HILT_PKG if fnmatch.fnmatchcase(cls, p)), None)
            verdict = f'MATCH {pat}' if pat else 'NO MATCH'
            if pat and cls.startswith('com.zegoggles.smssync.'):
                rel = cls.split('$')[0].replace('.', '/') + '.java'
                found = any(os.path.isfile(os.path.join(r, rel)) for r in roots)
                if not found and sign == '-' and any(l.endswith('/java/' + rel) for l in prev):
                    found, verdict = True, f'MATCH {pat} (generated at the previous increment)'
                if not found:
                    verdict = f'NOT-GENERATED {pat}'
        elif inc == 'I5':
            text = member or simple
            pat = next((p for p in KOTLIN if re.search(p, text)), None)
            verdict = f'MATCH {pat}' if pat else 'NO MATCH'
        else:
            verdict = 'NO MATCH'
        bad += not verdict.startswith('MATCH')
        print(f'{verdict} {sign} {line}')
    print(f'changed={len(changed)} not-accepted={bad}')
    sys.exit(1 if bad else 0)
if mode == 'core':
    blocks = []
    for raw in open(sys.argv[2], encoding='utf-8', errors='replace'):
        line = raw.rstrip('\r\n')
        if line and not line[0].isspace():
            blocks.append([line])
        elif blocks and line:
            blocks[-1].append(line)
    keep = sorted([b[0]] + sorted(b[1:]) for b in blocks if b[0].startswith(PREFIXES))
    out = [l for b in keep for l in b]
    open(sys.argv[3], 'w', encoding='utf-8').write(''.join(l + '\n' for l in out))
    print(f'core-entries={len(keep)} core-lines={len(out)}')
    sys.exit(0 if out else 1)
if mode == 'services':
    orig = {}
    for line in open(sys.argv[3], encoding='utf-8', errors='replace'):
        m = re.match(r'^([A-Za-z0-9_.$]+) -> ([A-Za-z0-9_.$]+):$', line.rstrip('\r\n'))
        if m: orig[m.group(2)] = m.group(1)
    tr = lambda n: orig.get(n, n + ' (unmapped)')
    entries, pairs = [], []
    with zipfile.ZipFile(sys.argv[2]) as z:
        for name in sorted(z.namelist()):
            if not name.startswith('META-INF/services/') or name.endswith('/'):
                continue
            iface = name[len('META-INF/services/'):]
            impls = [l.split('#')[0].strip() for l in z.read(name).decode('utf-8', 'replace').splitlines()]
            impls = sorted(tr(i) for i in impls if i)
            entries.append(f'ENTRY {iface} = {tr(iface)}')
            pairs.append(f'PAIR {tr(iface)} -> ' + ', '.join(impls))
    open(sys.argv[4], 'w', encoding='utf-8').write(''.join(l + '\n' for l in sorted(pairs) + entries))
    print(f'services={len(entries)} unmapped={sum(l.count("(unmapped)") for l in pairs)}')
    sys.exit(0 if entries else 1)
if mode == 'section':
    d = read_norm(sys.argv[2])
    if sys.argv[3] not in d:
        sys.exit(f'no section {sys.argv[3]}')
    body = '\n'.join(d[sys.argv[3]]).strip('\n')
    open(sys.argv[4], 'w', encoding='utf-8', newline='\n').write(body + '\n')   # LF on every OS (Amendment A2, B-8)
    print(f'section {sys.argv[3]} lines={body.count(chr(10)) + 1}')
    sys.exit(0)
if mode == 'zip-list':
    with zipfile.ZipFile(sys.argv[2]) as z:
        names = sorted(z.namelist(), key=lambda n: n.encode('utf-8'))
    open(sys.argv[3], 'wb').write(''.join(n + '\n' for n in names).encode('utf-8'))
    print(f'entries={len(names)} so={sum(n.endswith(".so") for n in names)} '
          f'dex={sum(bool(re.match(r"classes[0-9]*[.]dex$", n)) for n in names)}')
    sys.exit(0 if names else 1)
if mode == 'zip-read':
    with zipfile.ZipFile(sys.argv[2]) as z:
        names = z.namelist()
        hit = [n for n in names if n == sys.argv[3]] or [n for n in names if fnmatch.fnmatchcase(n, sys.argv[3])]
        if not hit:
            print('entries-read=0')
            sys.exit(1)
        data = b''.join(z.read(n) for n in hit)
    open(sys.argv[4], 'wb').write(data)
    print(f'entries-read={len(hit)} bytes={len(data)}')
    sys.exit(0)
if mode == 'same-text':
    a, b = (open(p, 'rb').read() for p in sys.argv[2:4])
    x, y = a.replace(b'\r\n', b'\n'), b.replace(b'\r\n', b'\n')
    print(f"bytes={'equal' if a == b else 'different'} text={'equal' if x == y else 'different'} "
          f"cr={a.count(bytes([13]))}/{b.count(bytes([13]))} lines={x.count(bytes([10]))}/{y.count(bytes([10]))}")
    sys.exit(0 if x == y and x else 1)
if mode == 'cov-diff':
    def rows(path):
        r = {}
        for line in open(path, encoding='utf-8').read().splitlines():
            n, _, v = line.rpartition(' ')
            if line.startswith('NOCOUNTER '): r[line] = None
            else: r[n] = tuple(map(int, v.split('/')))
        return r
    old, new = rows(sys.argv[2]), rows(sys.argv[3])
    act = 'com/zegoggles/smssync/activity/'
    falls = sum(max(0, v[0] - new[n][0]) for n, v in old.items() if v and new.get(n) and n.startswith(act))
    bad = 0 if old and new else 1
    for n in sorted(set(old) | set(new)):
        if n not in new: verdict = 'GONE'
        elif n not in old: verdict = 'NEW'
        elif old[n] == new[n]: continue
        elif old[n][1] != new[n][1]: verdict = 'TOTAL'
        elif new[n][0] > old[n][0]: verdict = 'ROSE'
        else: verdict = 'NOISE' if n.startswith(act) and falls <= 10 else 'FELL'   # the known alternation (plan 2.6)
        bad += verdict not in ('ROSE', 'NOISE')
        show = lambda v: '-' if v is None else f'{v[0]}/{v[1]}'
        print(verdict, n, show(old.get(n)), '->', show(new.get(n)))
    if len(sys.argv) < 6 or not all(os.path.isfile(p) for p in sys.argv[4:6]):
        print('LINES-NOT-COMPARED: a jacoco.xml is missing'); bad += 1
    else:
        import xml.etree.ElementTree as ET
        def hit(path):
            return {(p.get('name'), s.get('name'), int(l.get('nr'))): int(l.get('ci')) > 0
                    for p in ET.parse(path).getroot().iter('package') for s in p.findall('sourcefile') for l in s.findall('line')}
        x, y = hit(sys.argv[4]), hit(sys.argv[5])
        bad += not x or not y
        inact = lambda k: k[0].startswith(act.rstrip('/'))
        lost = sum(1 for k in x if inact(k) and x[k] and y.get(k) is False)
        for k in sorted(set(x) | set(y)):
            o, w = x.get(k), y.get(k)
            if o == w: continue
            if o and w is False: verdict = 'LINE-NOISE' if inact(k) and lost <= 10 else 'LINE-LOST'
            elif o: verdict = 'LINE-GONE'                       # a covered line the report no longer counts
            else: verdict = 'LINE-GAINED' if w else 'LINE-UNCOVERED-MOVED'
            bad += verdict in ('LINE-LOST', 'LINE-GONE')
            print(verdict, f'{k[0]}/{k[1]}:{k[2]}')
    print(f'coverage-not-accepted={bad}')
    sys.exit(1 if bad else 0)
if mode == 'seeds-listed':
    from collections import Counter
    old, new = (open(p, encoding='utf-8').read().splitlines() for p in sys.argv[2:4])
    maps = [read_map(p) for p in sys.argv[4:6]]
    dexes = [dex_methods(p) for p in sys.argv[6:8]]
    PRIM = {'void': 'V', 'boolean': 'Z', 'byte': 'B', 'char': 'C', 'short': 'S', 'int': 'I', 'long': 'J', 'float': 'F', 'double': 'D'}
    def desc(name, cls):
        dims = name.count('[]'); name = name.replace('[]', '')
        return '[' * dims + (PRIM.get(name) or 'L' + cls.get(name, name).replace('.', '/') + ';')
    def judge(sign, line):
        if sign == '-': return 'removed'
        cls, _, member = line.partition(': ')
        if cls.startswith(('com.zegoggles.', 'com.google.crypto.tink.')): return 'app or Tink class'
        m = re.match(r'^(\S+) ([^\s(]+)\(([^)]*)\)$', member)
        if not m: return 'not a method'
        if cls not in old or cls not in new: return 'its class is not a seed in both'
        found = []
        for (names, members), dex in zip(maps, dexes):
            if names.get(cls) != cls: return 'its class is not kept by name'
            short = members.get((cls, member), set())
            if len(short) != 1: return 'not in both mappings'
            sig = '(' + ''.join(desc(a, names) for a in m.group(3).split(',') if a) + ')' + desc(m.group(1), names)
            got = dex.get((desc(cls, names), min(short) + sig))
            if got is None: return 'not in both release dex files'
            found.append((min(short), *got))
        if found[0] != found[1]: return f'differs between the builds {found[0]} {found[1]}'
        if not found[0][1] & 0x400 or found[0][2]: return 'not abstract'
        return f'LISTED name={found[0][0]} flags={found[0][1]:#x} abstract'
    changed = [('-', l) for l in sorted((Counter(old) - Counter(new)).elements())] + [('+', l) for l in sorted((Counter(new) - Counter(old)).elements())]
    bad = 0
    for sign, line in changed:
        verdict = judge(sign, line); ok = verdict.startswith('LISTED'); bad += not ok
        print((verdict if ok else 'REFUSED (' + verdict + ')') + f' {sign} {line}')
    print(f'changed={len(changed)} refused={bad}')
    sys.exit(1 if bad else 0)
sys.exit('unknown mode')
```

`dist_proof.py` (Amendment A4; I1 step 4):
```python
"""U-071 Amendment A4: does this wrapper jar verify distributionSha256Sum before it unpacks, and what did it install?
usage: python -I -X utf8 dist_proof.py <java> <wrapper.jar> <jar sha256> <gradle-wrapper.properties> <pinned sha256>
         <attempt log> <distribution folder> <run start UTC> <run end UTC> <new work folder outside any repository>
Part 1 runs the jar offline: a small local archive (file: URL), a Gradle user home inside the work folder and the given
properties file with only distributionUrl and distributionSha256Sum replaced; once each with the right sum, a wrong sum
and no sum. No Gradle is started: the archive holds an empty launcher jar. Part 2 reads the recorded run and the
installed distribution (nothing there is changed). Prints OK/FAIL lines without paths; exit 1 on any FAIL."""
import hashlib, os, re, subprocess, sys, zipfile
from datetime import datetime, timezone
java, jar, jar_sha, props, pin, log, dist, t0, t1, work = sys.argv[1:11]
work = os.path.abspath(work)
d = work
while True:
    if os.path.exists(os.path.join(d, '.git')):
        sys.exit('STOP: the work folder is inside a repository')
    if os.path.dirname(d) == d:
        break
    d = os.path.dirname(d)
if os.path.exists(work):
    sys.exit('STOP: the work folder exists; give a new one')
bad = 0
def check(name, ok, note=''):
    global bad
    bad += not ok
    print(('OK   ' if ok else 'FAIL ') + name + (f' [{note}]' if note else ''))
sha = lambda b: hashlib.sha256(b).hexdigest()
jar_bytes = open(jar, 'rb').read()
check('the jar is the expected one', sha(jar_bytes) == jar_sha, sha(jar_bytes)[:12])
text = open(props, encoding='latin-1').read().replace('\r\n', '\n')
def value(key):
    found = re.findall(rf'(?m)^{key}=(.*)$', text)
    return found[0] if len(found) == 1 else None
check('the properties file pins the published sum', value('distributionSha256Sum') == pin)
check('the properties file names the 9.9.2 archive', (value('distributionUrl') or '').endswith('/gradle-9.9.2-bin.zip'))
os.makedirs(work)
archive = os.path.join(work, 'fake-0.0-bin.zip')
with zipfile.ZipFile(archive, 'w') as z:
    launcher = os.path.join(work, 'empty.jar')
    zipfile.ZipFile(launcher, 'w').close()
    for folder in ('fake-0.0/', 'fake-0.0/lib/', 'fake-0.0/bin/'):   # the wrapper creates folders from their own entries
        z.writestr(folder, '')
    z.write(launcher, 'fake-0.0/lib/gradle-launcher-0.0.jar')
    z.writestr('fake-0.0/bin/gradle', '')
good = sha(open(archive, 'rb').read())
url = 'file:///' + archive.replace('\\', '/').lstrip('/').replace(' ', '%20')
def case(name, total):
    root = os.path.join(work, name)
    os.makedirs(os.path.join(root, 'gradle', 'wrapper'))
    lines = [l for l in text.split('\n') if not l.startswith(('distributionUrl=', 'distributionSha256Sum='))]
    lines = [l for l in lines if l] + ['distributionUrl=' + url.replace(':', '\\:')] + ([f'distributionSha256Sum={total}'] if total else [])
    open(os.path.join(root, 'gradle', 'wrapper', 'gradle-wrapper.properties'), 'w', encoding='latin-1', newline='\n').write('\n'.join(lines) + '\n')
    copy = os.path.join(root, 'gradle', 'wrapper', 'gradle-wrapper.jar')
    open(copy, 'wb').write(jar_bytes)
    home = os.path.join(root, 'home')
    env = {k: v for k, v in os.environ.items() if k.upper() not in ('GRADLE_USER_HOME', 'GRADLE_OPTS', 'JAVA_OPTS')}
    run = subprocess.run([java, '-jar', copy, '-g', home, '--version'], cwd=root, env=env, capture_output=True, text=True, timeout=120)
    names = [os.path.join(p, n) for p, ds, fs in os.walk(home) for n in ds + fs]
    has = lambda end: any(n.replace('\\', '/').endswith(end) for n in names)
    refused = 'Verification of Gradle distribution failed' in run.stdout + run.stderr
    return refused, run.returncode, has('/fake-0.0'), has('.zip.ok'), has('.zip')
state = lambda r: f'refused={r[0]} exit={r[1]} unpacked={r[2]} marker={r[3]} archive-kept={r[4]}'
right, wrong, none = case('right', good), case('wrong', '0' * 64), case('none', None)
check('right sum: accepted, unpacked, marker written, archive deleted', not right[0] and right[2:] == (True, True, False), state(right))
check('wrong sum: refused, run fails, nothing unpacked, no marker', wrong[0] and wrong[1] != 0 and wrong[2:4] == (False, False), state(wrong))
print('NOTE no sum: ' + state(none) + ' (a marker alone does not prove a check)')
seen = open(log, encoding='utf-8', errors='replace').read()
check('the recorded run downloaded the archive and ended with exit=0',
      re.search(r'(?m)^Downloading https://(services|downloads)\.gradle\.org/distributions/gradle-9\.9\.2-bin\.zip\s*$', seen) is not None
      and seen.strip().endswith('exit=0') and 'Verification of Gradle distribution failed' not in seen)
marks = [os.path.join(dist, h, 'gradle-9.9.2-bin.zip.ok') for h in os.listdir(dist)]
marks = [m for m in marks if os.path.isfile(m)]
check('exactly one installed 9.9.2 with a marker, its folder present', len(marks) == 1 and os.path.isdir(os.path.join(os.path.dirname(marks[0]), 'gradle-9.9.2')))
if marks:
    utc = datetime.fromtimestamp(os.path.getmtime(marks[0]), timezone.utc)
    parse = lambda s: datetime.strptime(s, '%Y-%m-%dT%H:%M:%SZ').replace(tzinfo=timezone.utc)
    check('the marker was written during the recorded run', parse(t0) <= utc <= parse(t1), utc.strftime('%Y-%m-%dT%H:%M:%SZ'))
    print('NOTE archive kept beside the marker: ' + str(os.path.exists(marks[0][:-3])))
print('ALL OK' if not bad else f'FAILED {bad}')
sys.exit(1 if bad else 0)
```

`cold_meta.py` (Amendment A6; VMP step 4a, I14 step 0):
```python
"""U-071 Amendment A6: which metadata files would a cold cache read that verification-metadata.xml does not list? Offline.
usage: python -I -X utf8 cold_meta.py <verification-metadata.xml> <Gradle files-2.1 folder> [<older verification-metadata.xml>]
For every listed component whose .pom is in the local cache: its own .pom (or its .module, if the POM says it was published
with Gradle metadata), its parent POM and the BOMs it imports (and theirs) must be listed. Reads named files only, writes nothing.
Prints 'MISSING <file> of <g:n:v> (named by <g:n:v>)' and a summary with what could not be read. It reports; it proves no
completeness: a POM that is not in the cache cannot be read. With an older file, the components added since then whose POM
could not be read are printed as UNREAD-NEW. Exit 0, or 2 when the inputs cannot be read."""
import os, re, sys
import xml.etree.ElementTree as ET
NS = '{https://schema.gradle.org/dependency-verification}'
MARK = 'published-with-gradle-metadata'
def load(path):
    d = {}
    for c in ET.parse(path).getroot().iter(NS + 'component'):
        d.setdefault((c.get('group'), c.get('name'), c.get('version')), set()).update(a.get('name') for a in c.findall(NS + 'artifact'))
    return d
listed = load(sys.argv[1])
cache = sys.argv[2]
if not listed or not os.path.isdir(cache):
    print('unusable input'); sys.exit(2)
poms = {}
def pom(gav):
    if gav not in poms:
        base, found = os.path.join(cache, *gav), None
        name = f'{gav[1]}-{gav[2]}.pom'
        for h in (os.listdir(base) if os.path.isdir(base) else []):
            p = os.path.join(base, h, name)
            if os.path.isfile(p):
                text = open(p, encoding='utf-8', errors='replace').read()
                try: found = (text, ET.fromstring(re.sub(r'\sxmlns(:\w+)?="[^"]*"', '', re.sub(r'\s\w+:schemaLocation="[^"]*"', '', text)).encode('utf-8')))
                except ET.ParseError: found = None
        poms[gav] = found
    return poms[gav]
val = lambda e, tag: (e.findtext(tag) or '').strip()
def parent(root):
    e = root.find('parent')
    return None if e is None else (val(e, 'groupId'), val(e, 'artifactId'), val(e, 'version'))
def props(gav, depth=0):
    got = pom(gav)
    if not got or depth > 12: return {}
    up = parent(got[1])
    p = props(up, depth + 1) if up else {}
    for e in got[1].findall('properties/*'): p[e.tag] = (e.text or '').strip()
    for k, v in zip(('groupId', 'artifactId', 'version'), gav): p['project.' + k] = p['pom.' + k] = v
    return p
def fill(s, p):
    for _ in range(8):
        n = re.sub(r'\$\{([^}]+)\}', lambda m: p.get(m[1], m[0]), s)
        if n == s: break
        s = n
    return s
missing, unread, seen, todo = {}, set(), set(), [(g, g) for g in sorted(listed)]
while todo:
    gav, by = todo.pop()
    if gav in seen: continue
    seen.add(gav)
    got = pom(gav)
    if not got: unread.add(gav); continue
    have = listed.get(gav, set())
    own = f'{gav[1]}-{gav[2]}' + ('.module' if MARK in got[0] else '.pom')
    if own not in have: missing.setdefault((gav, own), by)
    p = props(gav); needs = [parent(got[1])] if parent(got[1]) else []
    for d in got[1].findall('dependencyManagement/dependencies/dependency'):
        if val(d, 'scope') == 'import': needs.append(tuple(fill(val(d, t), p) for t in ('groupId', 'artifactId', 'version')))
    for n in needs:
        if '${' in ''.join(n) or not all(n): unread.add(n); continue
        if f'{n[1]}-{n[2]}.pom' not in listed.get(n, set()): missing.setdefault((n, f'{n[1]}-{n[2]}.pom'), gav)
        todo.append((n, gav))
for (gav, name), by in sorted(missing.items()): print(f"MISSING {name} of {':'.join(gav)} (named by {':'.join(by)})")
if len(sys.argv) > 3:
    new = set(listed) - set(load(sys.argv[3]))
    for gav in sorted(new & unread): print('UNREAD-NEW', ':'.join(gav))
    print(f'new-components={len(new)} unread-new={len(new & unread)}')
print(f'components={len(listed)} poms-read={len(seen) - len(unread & seen)} poms-not-in-cache={len(unread)} missing={len(missing)}')
```

`inv_check.py` (Amendment A7; CMX, from I6 on):
```python
"""U-071 Amendment A7: three checks beside r8_check.py cov-diff (rulings 140, 141, 142). Reads only.
usage: python -I -X utf8 inv_check.py inventory <old jacoco-classes> <new jacoco-classes> <old class list> <new class list>
                                                <compare.txt with cov-diff's output> <lines of git diff on app/src/main>
       python -I -X utf8 inv_check.py bound <I0-coverage.txt> <I<k>-coverage.txt>
       python -I -X utf8 inv_check.py kwarn <raw log> [<raw log of the previous increment>]
exit 0: accepted; 1: stop"""
import re, sys

def lines(path): return open(path, encoding='utf-8', errors='replace').read().splitlines()
mode, a = sys.argv[1], sys.argv[2:]
bad = []

if mode == 'inventory':
    def report(path):
        r = {}
        for l in lines(path):
            if l.startswith('NOCOUNTER '): r[l[10:]] = None
            elif re.search(r' \d+/\d+$', l): r[l.rpartition(' ')[0]] = l.rpartition(' ')[2]
        return r
    def compiled(path): return {re.sub(r'^\./', '', l)[:-6] for l in lines(path) if l.endswith('.class')}
    old, new, cold, cnew = report(a[0]), report(a[1]), compiled(a[2]), compiled(a[3])
    if not (old and new and cold and cnew): bad.append('an input is empty')
    text = lines(a[4])
    ends = [i for i, l in enumerate(text) if l.startswith('coverage-not-accepted=')]
    starts = [i for i, l in enumerate(text) if l.startswith('coverage vs ')]
    if len(ends) != 1 or len(starts) != 1: bad.append("cov-diff's output is not in the compare file exactly once")
    cov = text[starts[0]:ends[0]] if not bad else []
    fresh, gone = sorted(set(new) - set(old)), sorted(set(old) - set(new))
    for n in gone: bad.append('class gone: ' + n)
    for n in sorted(cold - cnew): bad.append('compiled class gone: ' + n)
    for n in fresh:
        why = [] if new[n] is None else ['has a line counter ' + new[n]]
        if not re.search(r'\$\$inlined\$\w+(\$\d+)+$', n): why.append('not a name of the compiler pattern')
        if n.split('$')[0] not in old: why.append('its outer class is new')
        if n not in cnew - cold: why.append('not among the new compiled Kotlin classes')
        print('NEW-CLASS', 'accepted' if not why else 'REFUSED (' + '; '.join(why) + ')', n)
        bad += ['new class: ' + n] if why else []
    for n in sorted((cnew - cold) - set(fresh)): bad.append('compiled class new, not in the report as new: ' + n)
    if fresh:
        shown = sum(l.startswith('NEW ') for l in cov)
        if shown != len(fresh): bad.append(f'cov-diff shows {shown} NEW, the class lists {len(fresh)}')
        for l in cov:
            if l.startswith(('FELL', 'TOTAL', 'GONE', 'LINE-LOST', 'LINE-GONE', 'LINES-NOT')): bad.append('cov-diff also stops on: ' + l)
        if a[5] != '0': bad.append('app/src/main differs from HEAD')
    print(f'classes {len(old)} -> {len(new)}, compiled Kotlin classes {len(cold)} -> {len(cnew)}, new {len(fresh)}, gone {len(gone)}')
elif mode == 'bound':
    def covered(path):
        m = [re.search(r' (\d+)/(\d+) ', l) for l in lines(path) if l.startswith('com.zegoggles.smssync.activity ')]
        return int(m[0][1]) if len(m) == 1 and m[0] else None
    first, now = covered(a[0]), covered(a[1])
    print(f'activity covered: I0={first} now={now} lowest={None if first is None else first - 10}')
    if first is None or now is None: bad.append('a figure is missing')
    elif now < first - 10: bad.append('more than 10 lines below I0 (ruling 142)')
elif mode == 'kwarn':
    def read(path):
        found, ran, task = [], set(), '?'
        for l in lines(path):
            m = re.match(r'> Task (\S+)(.*)', l)
            if m:
                task = m[1]
                if re.search(r':compile\w*Kotlin$', task) and not re.search(r'UP-TO-DATE|FROM-CACHE|NO-SOURCE|SKIPPED', m[2]): ran.add(task)
            elif re.match(r'[we]: ', l): found.append(l[:3] + task + ' ' + re.sub(r'^file:/+\S*?/(?=(app|k9mail-vendored)/src/)', '', l[3:]))
        return found, ran
    now, ran = read(a[0])
    before = read(a[1])[0] if len(a) > 1 else None
    for t in sorted(ran): print(f'TASK {t} warnings={sum(l.startswith("w: " + t + " ") for l in now)}')
    for l in now: print(l)
    if before is not None:
        for l in sorted(set(now) - set(before)): print('NEW-WARNING', l[3:])
        for l in sorted(set(before) - set(now)): print('GONE-WARNING', l[3:])
        if not before: bad.append('BLIND: the previous log shows no compiler warning')
    print(f'kotlin-warnings={sum(l.startswith("w: ") for l in now)} errors={sum(l.startswith("e: ") for l in now)}')
    want = {':app:compileDebugKotlin', ':app:compileReleaseKotlin', ':app:compileDebugUnitTestKotlin'}
    if want - ran: bad.append('did not compile: ' + ' '.join(sorted(want - ran)))
    if not any(l.startswith('w: ') for l in now): bad.append('BLIND: no compiler warning of any kind in this log (ruling 141)')
else: sys.exit('unknown mode')
for b in bad: print('STOP', b)
print(f'{mode}-exit={1 if bad else 0}')
sys.exit(1 if bad else 0)
```

`final_check.py` (Amendment A9; I14 and I14b):
```python
"""U-071 Amendment A9: the checks only I14 needs. Reads only.
usage: python -I -X utf8 final_check.py inventory <evidence folder> <I0-style prefix now, e.g. I14>
       python -I -X utf8 final_check.py mockito <folder with TEST-*.xml> <control folder known to hold the text>
       python -I -X utf8 final_check.py added <verification file before> <verification file after>
exit 0: as expected; 1: stop"""
import glob, os, re, sys
import xml.etree.ElementTree as ET

mode, a = sys.argv[1], sys.argv[2:]
bad = []

if mode == 'inventory':
    def report(prefix):
        r = {}
        for l in open(os.path.join(a[0], prefix + '-jacoco-classes.txt'), encoding='utf-8').read().splitlines():
            if l.startswith('NOCOUNTER '): r[l[10:]] = None
            elif re.search(r' \d+/\d+$', l): r[l.rpartition(' ')[0]] = int(l.rpartition('/')[2])
        if not r: sys.exit('empty: ' + prefix)
        return r
    first, now = report('I0'), report(a[1])
    ruled = {}
    for ruling, old, new, count in ((140, 'I4', 'I5', 5), (154, 'I11', 'I12', 15)):   # where each ruling accepted its classes
        names = set(report(new)) - set(report(old))
        if len(names) != count: bad.append(f'ruling {ruling}: the evidence shows {len(names)} classes, not {count}')
        ruled.update({n: ruling for n in names})
    for n in sorted(set(now) - set(first)):
        if n not in ruled: bad.append('listed now, not at I0, no ruling: ' + n)
        elif now[n] is not None: bad.append(f'ruling {ruled[n]} accepts it without a line counter only: ' + n)
        else: print(f'ACCEPTED ruling-{ruled[n]} {n}')
    for n in sorted(set(first) - set(now)): bad.append('listed at I0, gone now: ' + n)
    for n in sorted(set(ruled) - set(now)): bad.append(f'accepted by ruling {ruled[n]}, not listed any more: ' + n)
    for n in sorted(set(first) & set(now)):
        if first[n] != now[n]: bad.append(f'line total {first[n]} at I0, {now[n]} now: ' + n)
    counted = [sum(v is not None for v in r.values()) for r in (first, now)]
    print(f'classes {len(first)} -> {len(now)}, with a line counter {counted[0]} -> {counted[1]}')
elif mode == 'mockito':
    def holders(folder):
        files = sorted(glob.glob(os.path.join(folder, 'TEST-*.xml')))
        return files, [f for f in files if 'Mockito is currently self-attaching' in open(f, encoding='utf-8', errors='replace').read()]
    files, hits = holders(a[0]); _, control = holders(a[1])
    print(f'xml-files={len(files)} with-the-warning={len(hits)} control={len(control)}')
    for f in hits: print('  ' + os.path.basename(f))
    if not files: bad.append('no TEST-*.xml file read')
    if not control: bad.append('BLIND: the search does not find the text in the control folder')
elif mode == 'added':
    def entries(path):
        r = {}
        for c in ET.parse(path).getroot().iter():
            if c.tag.endswith('}component'):
                for x in c:
                    if x.tag.endswith('}artifact'): r[':'.join(c.get(k) for k in ('group', 'name', 'version')), x.get('name')] = [s.get('value') for s in x]
        return r
    old, new = entries(a[0]), entries(a[1])
    if len(old) < 1000: sys.exit('the file before was not read')
    known = {('com.google.guava:guava-parent:' + v, f'guava-parent-{v}.pom') for v in ('33.6.0-jre', '33.7.2-jre')}
    fresh = set(new) - set(old)
    for e in sorted(known & fresh): print('KNOWN-GAP', *e)
    for e in sorted(known - fresh): bad.append('known gap not closed by this pass: ' + ' '.join(e))
    for e in sorted(fresh - known):
        if e[1].endswith(('.pom', '.module')): print('ATTRIBUTE', *e)
        else: bad.append('a code artifact was added: ' + ' '.join(e))
    for e in sorted(set(old) - set(new)): bad.append('entry gone: ' + ' '.join(e))
    for e in sorted(set(old) & set(new)):
        if old[e] != new[e]: bad.append('checksum changed: ' + ' '.join(e))
    print(f'entries {len(old)} -> {len(new)}, added {len(fresh)}')
else: sys.exit('unknown mode')
for b in bad: print('STOP', b)
print(f'final-{mode}-exit={1 if bad else 0}')
sys.exit(1 if bad else 0)
```

`U071ProviderProbeTest.java.txt` (copied to `$PROBE` only under 4.P):
```java
package com.zegoggles.smssync.mail.ssl;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.security.Provider;
import java.security.Security;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocket;

/**
 * U-071 THROWAWAY environment probe (the U-063 IC-11 form): prints U071-PROBE lines, never fails.
 * Copied in for one targeted run at S2-I0 and one at S2-I7, deleted right after each; never committed.
 * Provider.toString() gives name and version; getVersionStr() is not in the platform jar tests compile against.
 */
@RunWith(RobolectricTestRunner.class)
public class U071ProviderProbeTest {

    private static void print(String key, Object value) {
        System.out.println("U071-PROBE " + key + "=" + value);
    }

    @Test
    public void probe() throws Exception {
        print("sdk_int", android.os.Build.VERSION.SDK_INT);
        List<String> providers = new ArrayList<>();
        for (Provider p : Security.getProviders()) {
            providers.add(p.toString());
        }
        print("providers", providers);
        SSLContext context = SSLContext.getInstance("TLS");
        context.init(null, null, null);
        print("tls_provider", context.getProvider().toString());
        print("default_protocols", Arrays.toString(context.getDefaultSSLParameters().getProtocols()));
        print("supported_protocols", Arrays.toString(context.getSupportedSSLParameters().getProtocols()));
        try (SSLSocket socket = (SSLSocket) context.getSocketFactory().createSocket()) {
            print("socket_enabled_protocols", Arrays.toString(socket.getEnabledProtocols()));
            print("socket_enabled_cipher_suites", Arrays.toString(socket.getEnabledCipherSuites()));
        }
        print("supported_cipher_suites_count", context.getSupportedSSLParameters().getCipherSuites().length);
    }
}
```

**Gradle calls.** Foreground, tool timeout 600000 ms, output to the work folder, exit appended, run by 4.L. Never two
at once. `NC='--no-build-cache --no-configuration-cache'` (depth check; both caches are off at project level, L23, and
these flags keep a user-wide setting from changing that).
- **G(k)** gate: `rm -rf $R; ./gradlew --console=plain $NC --warning-mode all clean :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestReport :app:jacocoTestCoverageVerification :app:assembleRelease > $WORK/logs/I<k>-gates.log 2>&1; echo "exit=$?" >> $WORK/logs/I<k>-gates.log`
  (the four gates plus `clean` and the report task that writes the XML; `--warning-mode all` is AC-18 (c)'s record).
- **WPF** the one complete pass, only in I14 step 0 (ruling 136, Amendment A6): `wpfgo && printf '\n- wpf-started %s\n' "$(date -u +%Y-%m-%dT%H:%M:%SZ)" >> "$W/implementation-log.md" && { { echo "wpf-started=$(date -u +%Y-%m-%dT%H:%M:%SZ)"; ./gradlew --refresh-dependencies --max-workers=2 --write-verification-metadata sha256 --continue clean help test lint jacocoTestReport assembleRelease :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification; echo "exit=$?"; } > $WORK/logs/I14-final-writer.log 2>&1; net $WORK/logs/I14-final-writer.log; printf '\n- wpf-ended %s exit=%s net=%s\n' "$(date -u +%Y-%m-%dT%H:%M:%SZ)" "$(sed -n 's/^exit=//p' $WORK/logs/I14-final-writer.log | tail -n 1)" "$r" >> "$W/implementation-log.md"; }`. No other command carries the refresh. The command records its own start in the story's log in the repository before Gradle runs, and its end after; if the start cannot be written, nothing runs (A6 correction 2, B-13). Each of its two lines begins with a line break, so it is never glued to a last line without one (B-14).
  **`wpfgo` says yes only if all of these hold:** (1) every `wpf-started` mark, also one glued to another line, is followed by a `wpf-ended` line; (2) the newest `wpf-` line is one of today (UTC) `- wpf-brief <YYYY-MM-DD> "<the sentence of the orchestrator's brief that names the complete pass>"` (ruling 138), so a brief line serves one start only, and a `wpf-void` line cancels one that was not used (I14 step 0 a, O-46); (3) no raw log `I14-final-writer*` is in the work folder; (4) twelve hours since the latest `last-contact`, `wpf-started` or `wpf-ended` time.
  **After a killed session** the start line has no end line. Only on the orchestrator's decision, and once `gstate` shows no build, the next session writes `- wpf-ended <time now> exit=killed net=unknown`, runs `keeplog` on the raw log if it is there and moves the result to `$WORK/wpf-attempt<n>.log`; the twelve hours then run from that moment, and a new brief must name the pass.
  **What the lines cannot stop:** someone who edits them out of the log, a session killed between its brief line and the start, whose unused line counts for the rest of that UTC day, two sessions that start at practically the same moment, or a lost working tree with an uncommitted log. Ruling 138 is the barrier for these: a session whose brief does not name the pass never runs it, whatever the guard prints
- **WP(k)** writer pass, the design's command (D5 step 3) word for word, without a forced refresh (Amendment A6; I2 and I3 ran it with one, ruling 84; row D94): `./gradlew --write-verification-metadata sha256 --continue clean help test lint jacocoTestReport assembleRelease :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification > $WORK/logs/I<k>-writer.log 2>&1; echo "exit=$?" >> $WORK/logs/I<k>-writer.log`
- **ENF(k)** enforced re-run: `./gradlew --console=plain $NC :app:assembleDebug > $WORK/logs/I<k>-enforced.log 2>&1; echo "exit=$?" >> …`
- **UTD(k)** up-to-date check (I2, I5; depth check): right after EV-B(k), `./gradlew --console=plain $NC :app:assembleDebug > $WORK/logs/I<k>-uptodate.log 2>&1; echo "exit=$?" >> …` (no `clean`), sanitised with `'^> Task :app:(kspDebugKotlin|compileDebugKotlin|compileDebugJavaWithJavac|hiltJavaCompileDebug)|^BUILD |exit='` to `$E/I<k>-uptodate.txt`. Expected `exit=0` and those four tasks `UP-TO-DATE`; a task that re-runs is recorded as debt (KSP2 recompilation on Windows), not a stop
- **KC(k)** forced full Kotlin compile (U-067 form, no init script): `./gradlew --console=plain $NC :app:compileDebugKotlin --rerun > $WORK/logs/I<k>-kotlinc.log 2>&1; echo "exit=$?" >> …`
- **TR(name, fqcn…)** targeted: `rm -rf $R; ./gradlew --console=plain $NC :app:testDebugUnitTest --tests "<fqcn>" [--tests …] > $WORK/logs/<name>.log 2>&1; echo "exit=$?" >> …`
- **L(k)** lint: `./gradlew --console=plain $NC :app:lintDebug > $WORK/logs/I<k>-lint.log 2>&1; echo "exit=$?" >> …` (expected `exit=1`, pre-existing, D17)
- **DEP(k)** (two runs, as U-060; plan-review O-3): `./gradlew --console=plain $NC :app:dependencies --configuration releaseRuntimeClasspath > $WORK/logs/I<k>-deps-release.log 2>&1; echo "exit=$?" >> …` and the same with `--configuration debugUnitTestRuntimeClasspath` into `$WORK/logs/I<k>-deps-test.log`; `deps_resolved.py` then reads `$WORK/logs/I<k>-deps-release.log` for `releaseRuntimeClasspath` and `…-deps-test.log` for `debugUnitTestRuntimeClasspath` (row D97)
- **VER(name)**: `./gradlew --version > $WORK/logs/<name>.log 2>&1; echo "exit=$?" >> …`

### 4.L Long runs and the 600000 ms tool limit (every Gradle call)

WP took 219 and 281 s at I2 and I3 and G 144 to 213 s (the older estimates of 13 to 18 and 9 to 11 minutes were from before
U-080; more on the first run of a new Gradle version, whose caches are cold; less for both once U-080 has made its test cheaper; no step depends on a duration, and
none is a condition), above the tool's 10-minute foreground limit. On this machine the harness then moves the run to the background
and notifies when it ends (every long Gradle run of U-066 to U-069 went that way). The procedure:
1. Start the command in the foreground with the 600000 ms timeout. The command itself writes the log and appends
   `exit=$?`, so the result never depends on the tool's own output.
2. If the harness reports that the run continues in the background: wait for its completion notice; start no other
   command meanwhile (no Gradle, no git, no edit); never poll the log or the process list.
3. After the notice (or the foreground end): read the last line of the log (`tail -n 1 $WORK/logs/<name>.log`) — it
   must be `exit=<n>` — then run `net` on the log (4.0, Amendment A6), and proceed by both as the step says.
4. **A cut-off run**: the log has no `exit=` line, or the harness reports that the command was terminated rather than
   moved to the background. Row D93: **first `net` on the cut-off log** (A6 correction); `REFUSED` is D110, `OTHER` or
   `NO-LOG` is D111, and neither is ever repeated by this rule. Record it and the output of `gstate` (4.0), stop and report. The run is not repeated in the same session. In a later session
   4.R allows one re-run of that step from its start (a writer pass from VMP step 1), and only through `again` (4.0); a second cut-off of the same step
   stops the story for the orchestrator. **The complete pass is never repeated by this rule:** D114.

**Filters for `sanitize.py`** (`python -I -X utf8 $T/sanitize.py <in> <out> --grep '<regex>'`):
- gate **G**: `'^(BUILD |FAILURE|> Task :app:|exit=)|tests completed|FAILED$'`
- warnings **WR**: `'^w: |^e: |[Ww]arning|WARNING|[Dd]eprecat|scheduled to be removed|will fail with an error|is not supported|error:'`
- writer **WF**: `'^(BUILD |FAILURE|exit=)|> Task .*FAILED|[Vv]erification'`
- lint **LF**: `'^(BUILD |FAILURE|exit=)|Lint found|listed in the baseline file|First failure|Wrote .*report'`
- Kotlin **KF**: `'^(w|e): |> Task :app:compileDebugKotlin|^BUILD |exit='`
- version **VF**: none (whole file)

**Error-class items** (AC-18 (c), D3 "no error-class item"): a line matching `^e: `, `error:`, `FAILURE:`, `BUILD FAILED`
or `> Task .* FAILED` in a gate log. Gradle's "This will fail with an error in Gradle 10" lines are deprecations (debt),
counted separately.

**EV-T(k)** after a G(k) that exited 0:
```bash
rm -f $E/I<k>-{gates.txt,warnings.txt,cases.txt,jacoco-inventory.json} $WORK/I<k>-jacoco.xml   # B-9, as in EV-B
python -I -X utf8 $T/sanitize.py $WORK/logs/I<k>-gates.log $E/I<k>-gates.txt --grep '<G>'
python -I -X utf8 $T/sanitize.py $WORK/logs/I<k>-gates.log $E/I<k>-warnings.txt --grep '<WR>'
python -I -X utf8 $T/junit_totals.py $R > $E/I<k>-junit-totals.txt
python -I -X utf8 $T/junit_cases.py $R > $WORK/logs/I<k>-cases.log; python -I -X utf8 $T/sanitize.py $WORK/logs/I<k>-cases.log $E/I<k>-cases.txt
cp $JX $WORK/I<k>-jacoco.xml
python -I -X utf8 $T/jacoco_pkgs.py $JX > $E/I<k>-jacoco-packages.txt
python -I -X utf8 $T68/jacoco_inventory.py $JX $E/I<k>-jacoco-inventory.json
python -I -X utf8 $TL/jacoco_class_lines.py $JX > $E/I<k>-jacoco-classes.txt
python -I -X utf8 $TL/cov_floors.py app/build.gradle $JX > $E/I<k>-coverage.txt; echo "cov-floors-exit=$?"
```

**EV-B(k)** (U-068 recipe plus the KSP list, the R8 files of 2.10 and the packaged backup descriptor):
```bash
# B-9: files the tools write by path; a failed tool must leave no file of an earlier attempt at this increment
rm -f $E/I<k>-{merged-debug.xml,merged-release.xml,configuration.txt,configuration-norm.txt,seeds-core.txt,usage-core.txt,services.txt,apk-entries-debug.txt,apk-entries-release.txt} $WORK/I<k>-{all,classes}.dex
find app/build/generated/ksp -type f | sed 's#.*/generated/ksp/##' | LC_ALL=C sort > $E/I<k>-ksp-files.txt
MD=app/build/intermediates/merged_manifests
cp $MD/debug/processDebugManifest/AndroidManifest.xml $E/I<k>-merged-debug.xml
cp $MD/release/processReleaseManifest/AndroidManifest.xml $E/I<k>-merged-release.xml
"$AAPT2" dump xmltree --file AndroidManifest.xml app/build/outputs/apk/debug/app-debug.apk > $E/I<k>-manifest-debug.txt
"$AAPT2" dump xmltree --file AndroidManifest.xml app/build/outputs/apk/release/app-release-unsigned.apk > $E/I<k>-manifest-release.txt
MAP=app/build/outputs/mapping/release
grep -oE '^([A-Za-z0-9_.$]+) -> \1:' $MAP/mapping.txt | sed 's/ -> .*//' | grep -E '^(com\.zegoggles\.smssync|com\.fsck\.k9|com\.google\.crypto\.tink|androidx\.work)\.' | LC_ALL=C sort > $E/I<k>-kept-names.txt
python -I -X utf8 $T/sanitize.py $MAP/configuration.txt $E/I<k>-configuration.txt
{ for a in debug/app-debug release/app-release-unsigned; do f=app/build/outputs/apk/$a.apk
    echo "$a $(python -I -X utf8 $TL/r8_check.py zip-list $f $E/I<k>-apk-entries-${a%%/*}.txt) size=$(stat -c %s $f) sha256=$(sha256sum $f | cut -d' ' -f1)"; done
  echo "mapping-lines=$(wc -l < $MAP/mapping.txt) kept-names=$(wc -l < $E/I<k>-kept-names.txt)"
  for c in App activity.MainActivity receiver.SmsBroadcastReceiver receiver.BootReceiver receiver.PackageReplacedReceiver receiver.BackupBroadcastReceiver service.BackupWorker service.RestoreWorker worker.BackupTriggerWorker; do
    echo "self-mapped com.zegoggles.smssync.$c=$(grep -c "^com\.zegoggles\.smssync\.${c//./\\.} -> com\.zegoggles\.smssync\.${c//./\\.}:" $MAP/mapping.txt)"; done
} > $E/I<k>-apk.txt
{ for c in "app/build/intermediates/javac/debug/compileDebugJavaWithJavac/classes/com/zegoggles/smssync/App.class" \
           "app/build/intermediates/built_in_kotlinc/debug/compileDebugKotlin/classes/com/zegoggles/smssync/service/BackupWorker.class" \
           "k9mail-vendored/build/intermediates/javac/debug/compileDebugJavaWithJavac/classes/com/fsck/k9/mail/Address.class"; do
    echo "$c $("$JDKBIN/javap.exe" -v "$c" | grep 'major version')"; done } > $E/I<k>-javap.txt
grep -oE '^([A-Za-z0-9_.$]+) -> \1:' $MAP/mapping.txt | sed 's/ -> .*//' | LC_ALL=C sort > $E/I<k>-kept-names-all.txt
python -I -X utf8 $TL/r8_check.py normalize $E/I<k>-configuration.txt $E/I<k>-configuration-norm.txt
python -I -X utf8 $TL/r8_check.py core $MAP/seeds.txt $E/I<k>-seeds-core.txt
python -I -X utf8 $TL/r8_check.py core $MAP/usage.txt $E/I<k>-usage-core.txt
{ ls $MAP
  python -I -X utf8 $TL/r8_check.py rules $E/I<k>-configuration-norm.txt app/proguard-rules.pro; echo "rules-exit=$?"
  python -I -X utf8 $TL/r8_check.py closure $E/I<k>-manifest-release.txt $MAP/mapping.txt; echo "closure-exit=$?"
  grep -E '^# (compiler|compiler_version|min_api):' $MAP/mapping.txt
  RA=app/build/outputs/apk/release/app-release-unsigned.apk
  python -I -X utf8 $TL/r8_check.py zip-read $RA 'classes*.dex' $WORK/I<k>-all.dex; echo "dex-read-exit=$?"
  for n in service.BackupWorker service.RestoreWorker worker.BackupTriggerWorker; do
    echo "dex-string com.zegoggles.smssync.$n=$(grep -a -o "com\.zegoggles\.smssync\.${n//./\\.}" $WORK/I<k>-all.dex | wc -l)"; done
  python -I -X utf8 $TL/r8_check.py zip-read $RA classes.dex $WORK/I<k>-classes.dex; "$SDK/build-tools/36.0.0/dexdump" -f $WORK/I<k>-classes.dex | grep -E '^(magic|class_defs_size|method_ids_size|field_ids_size)'
  for p in assets/dexopt/baseline.prof assets/dexopt/baseline.profm; do
    python -I -X utf8 $TL/r8_check.py zip-read $RA $p $WORK/entry.bin && echo "$p sha256=$(sha256sum $WORK/entry.bin | cut -d' ' -f1)" || echo "$p absent"; done
} > $E/I<k>-r8.txt
python -I -X utf8 $TL/r8_check.py services app/build/outputs/apk/release/app-release-unsigned.apk $MAP/mapping.txt $E/I<k>-services.txt   # Amendment A1 (B-7, contract O-13)
{ for a in debug/app-debug release/app-release-unsigned; do f=app/build/outputs/apk/$a.apk
    p=$("$AAPT2" dump resources $f | grep -A1 'xml/backup_descriptor$' | grep -o '(file) [^ ]*' | cut -d' ' -f2)
    echo "== $a (descriptor entry ${p##*/})"; "$AAPT2" dump xmltree --file "$p" $f | sed 's/^ *//'; done
} > $E/I<k>-backup-descriptor.txt
```
Expected: `so=0` for both APKs; nine `self-mapped …=1`; `major version: 61`, `61`, `52`; in `I<k>-r8.txt` the folder
lists `configuration.txt`, `mapping.txt`, `seeds.txt`, `usage.txt` (row D98 if `seeds.txt` or `usage.txt` is missing),
every `rules` line `OK` with `rules-exit=0`, `not-identity=0` with `closure-exit=0` (each `NOT-IN-MAPPING` line
recorded), `# min_api: 24`, `dex-read-exit=0` (any other value: the dex-string counts are not evidence; stop and find the cause), the record-only dex, `dexdump` and baseline-profile lines (2.10); in `I<k>-backup-descriptor.txt` per
APK two `E: exclude`, two `domain="sharedpref"`, one `path="credentials.xml"`, one `path="pinned_certs.xml"` (L27). If
AGP 9.5.2 moves a class directory (row D55), the javap path follows and the log says so.

**CMP(k)** (k ≥ 1, one call, into `$E/I<k>-compare.txt`; `norm` is U-061's packaged-manifest normaliser):
```bash
norm() { sed -E 's/ ?\(line=[0-9]+\)//g; s/@0x7f[0-9a-f]{6}/@0x7fRESID/g' "$1"; }
{ for f in merged-debug.xml merged-release.xml kept-names.txt kept-names-all.txt seeds-core.txt usage-core.txt apk-entries-debug.txt apk-entries-release.txt javap.txt ksp-files.txt cases.txt jacoco-inventory.json jacoco-classes.txt; do
    for b in I0 <p>; do git -c core.autocrlf=false diff --no-index --quiet -- $E/$b-$f $E/I<k>-$f; r=$?; echo "$f vs $b exit=$r"
      [ $r -ne 0 ] && git -c core.autocrlf=false diff --no-index --numstat -- $E/$b-$f $E/I<k>-$f | cut -f1,2; done; done
  for a in debug release; do norm $E/I<k>-manifest-$a.txt > $WORK/n-I<k>-$a.txt
    for b in I0 <p>; do norm $E/$b-manifest-$a.txt > $WORK/n-$b-$a.txt
      git -c core.autocrlf=false diff --no-index --quiet -- $WORK/n-$b-$a.txt $WORK/n-I<k>-$a.txt; echo "manifest-$a(norm) vs $b exit=$?"; done; done
  for a in debug release; do for b in I0 <p>; do python -I -X utf8 $TL/r8_check.py same-text $E/$b-merged-$a.xml $E/I<k>-merged-$a.xml; echo "merged-$a(text) vs $b exit=$?"; done; done   # A5: decides
  echo "coverage vs <p>:"; python -I -X utf8 $TL/r8_check.py cov-diff $E/<p>-jacoco-classes.txt $E/I<k>-jacoco-classes.txt $WORK/<p>-jacoco.xml $WORK/I<k>-jacoco.xml; echo "cov-diff-exit=$?"   # A5: decides
  for b in I0 <p> I<k>; do sed 's/^files=[0-9]* //' $E/$b-junit-totals.txt > $WORK/t-$b.txt; done
  for b in I0 <p>; do git -c core.autocrlf=false diff --no-index --quiet -- $WORK/t-$b.txt $WORK/t-I<k>.txt; echo "totals vs $b exit=$?"; done
  for a in debug release; do F=$E/I<k>-manifest-$a.txt
    echo "$a fgs=$(grep -A4 'android:name(0x01010003)="androidx.work.impl.foreground.SystemForegroundService"' $F | grep -c 'foregroundServiceType(0x01010599)=0x00000001') init=$(grep -c InitializationProvider $F) bbr-exported=$(grep -A2 'android:name(0x01010003)="com.zegoggles.smssync.receiver.BackupBroadcastReceiver"' $F | grep -c 'exported(0x01010010)=true') bbr-action=$(grep -A5 'android:name(0x01010003)="com.zegoggles.smssync.receiver.BackupBroadcastReceiver"' $F | grep -c '"com.zegoggles.smssync.BACKUP"') minsdk=$(grep -c 'minSdkVersion(0x0101020c)=24' $F) merged-minsdk=$(grep -c 'android:minSdkVersion="24"' $E/I<k>-merged-$a.xml)"; done
  grep -oE '(entries|so|dex)=[0-9]+' $E/I<k>-apk.txt | paste -sd' '; grep -c 'self-mapped .*=1$' $E/I<k>-apk.txt
  echo "seeds-diff vs <p>:"; python -I -X utf8 $TL/r8_check.py seeds-diff $E/<p>-seeds-core.txt $E/I<k>-seeds-core.txt I<k> --prev-ksp=$E/<p>-ksp-files.txt app/build/generated/ksp/release/java app/build/generated/hilt/component_sources/release; echo "seeds-diff-exit=$?"
  for b in I0 <p> I<k>; do grep '^PAIR ' $E/$b-services.txt > $WORK/svc-$b.txt; done
  for b in I0 <p>; do git -c core.autocrlf=false diff --no-index --quiet -- $WORK/svc-$b.txt $WORK/svc-I<k>.txt; echo "services-pairs vs $b exit=$?"; done
  grep '^ENTRY ' $E/I<k>-services.txt
  for b in <p> I<k>; do echo "$b $(grep -E '^manifest-classes-in-mapping=' $E/$b-r8.txt) $(grep -E '^# min_api:' $E/$b-r8.txt)"; done
  for b in <p> I0; do echo "configuration-norm vs $b:"; python -I -X utf8 $TL/r8_check.py compare $E/$b-configuration-norm.txt $E/I<k>-configuration-norm.txt | grep -v '^EQUAL'; done
  F=$E/I<k>-backup-descriptor.txt; echo "backup exclude=$(grep -c 'E: exclude' $F) sharedpref=$(grep -c 'domain="sharedpref"' $F) credentials=$(grep -c 'path="credentials.xml"' $F) pinned=$(grep -c 'path="pinned_certs.xml"' $F)"
} > $E/I<k>-compare.txt
```
Expected (2.9, 2.10): every `exit=0` except the cells 2.9 allows; **the comparison against `<p>` decides; the one
against I0 is recorded** and may differ only by differences already accepted at earlier increments (each listed in the
log with its increment); the invariant line `fgs=1 init=0 bbr-exported=1 bbr-action=1 minsdk=1 merged-minsdk=1` for both
APKs; `so=0` twice; `9` self-mapped; `configuration-norm vs <p>:` followed by `ALL EQUAL`, or only by the `CHANGED`
section R8-5 allows at this increment; `seeds-diff` with `changed=0` and `seeds-diff-exit=0`, or at I4, I5, I6 every
changed line `MATCH` (ruling 58: each copied into the log with its pattern, D42); `manifest-classes-in-mapping` of
I<k> not below `<p>`'s and `# min_api: 24` on both lines; `services-pairs vs I0 exit=0` and `services-pairs vs <p> exit=0`
at every increment, I3 included (the (interface, implementations) pairs in original names are equal; the `ENTRY` lines
record the APK names, which are R8's short names and can shift whenever the set of classes in the release build changes: expected at I3 to I6 (D101 at I3, 2.9 and D44 after it), not at I7 to I14, where 2.9 says "="; the pairs in original names are the check, and a pair difference is D44/D101, a stop); `backup exclude=4 sharedpref=4 credentials=2 pinned=2` (two
APKs; D100). For each
`exit=1` the developer saves the full `git diff --no-index` into the work folder and writes each differing line,
classified, into the log (sanitised). **Amendment A5:** the raw `merged-*.xml vs …` lines record bytes only; the
`merged-*(text)` lines decide (`exit=0`, D41). The raw `jacoco-*` lines record; `cov-diff-exit=0` decides, with every
`ROSE`, `NOISE` and `LINE-…` entry written into the log (D39). It needs both `jacoco.xml` copies of the work folder (EV-T
writes `I<k>-jacoco.xml`), so every later session uses the same `WORK` folder; a missing copy fails the check (D109). A `TRAILING-BLANKS` line under `configuration-norm` is
recorded and is not a difference (2.10, R8-6). The `jacoco-inventory.json` and `jacoco-classes` comparisons may differ in
`activity` covered counts (the known alternation, 2.6) without further investigation; any other difference in them is
classified by 2.9. `usage-core` differences are classified (2.10 R8-3), the raw `configuration.txt` is not compared.

**CK(k)** increment checks, one call into `$E/I<k>-checks.txt` (k = 1 … 14; the increment adds its own lines):
```bash
git diff --numstat HEAD -- build.gradle app/build.gradle .github/workflows/ci.yml gradle/wrapper gradlew gradlew.bat sdlc/artifacts/engagement/code-location.md
git diff -U0 HEAD -- build.gradle app/build.gradle | grep -E '^[-+][^-+]'
git diff --stat HEAD -- app/src/main app/src/test k9mail-vendored gradle/gradle-daemon-jvm.properties gradle.properties settings.gradle app/lint.xml app/lint-baseline.xml app/proguard-rules.pro app/src/test/resources/robolectric.properties; echo "must-not-change-end"
git status --porcelain -- app/src/test; echo "test-porcelain-end"
test -e $PROBE; echo "probe-present-exit=$?"
```
Expected: the numstat of section 3 for this increment; the `-`/`+` lines are exactly the increment's edits; nothing
before `must-not-change-end` (a forced, pre-specified `app/src/main` edit is the only exception, rows D55 to D58);
nothing before `test-porcelain-end`; `probe-present-exit=1`.

**CMX(k)** — Amendment A7, from I6 on (k = 6 to 12, and 14), right after CMP(k); if CMP(k) is made again, so is CMX(k):
```bash
kcl app/build/intermediates/built_in_kotlinc/debug/compileDebugKotlin/classes > $WORK/I<k>-kclasses.txt
{ echo "A7 checks vs <p>:"
  python -I -X utf8 $TL/inv_check.py inventory $E/<p>-jacoco-classes.txt $E/I<k>-jacoco-classes.txt $WORK/<p>-kclasses.txt $WORK/I<k>-kclasses.txt $E/I<k>-compare.txt "$(git diff --stat HEAD -- app/src/main | wc -l | tr -d ' ')"
  python -I -X utf8 $TL/inv_check.py bound $E/I0-coverage.txt $E/I<k>-coverage.txt
} > $WORK/I<k>-cmx.txt 2>&1; cat $WORK/I<k>-cmx.txt >> $E/I<k>-compare.txt
rm -f $E/I<k>-kotlin-warnings.txt; python -I -X utf8 $TL/inv_check.py kwarn $WORK/logs/I<k>-writer.log $WORK/logs/<p>-writer.log > $E/I<k>-kotlin-warnings.txt; tail -n 3 $E/I<k>-kotlin-warnings.txt
```
At I14 the block runs without its last line; that line runs in I14b, step h, on `$WORK/logs/I14-final-writer.log` (Amendment A9). `<p>` is I12.
Expected: `inventory-exit=0` with `new 0, gone 0`; `bound-exit=0`; `kwarn-exit=0`, every `NEW-WARNING` recorded in the log as debt
with its component. `inventory-exit=1`: D39, D40. `bound-exit=1`: D39 (ruling 142). `kwarn-exit=1`: D115. An `inventory-exit=0` with
`NEW-CLASS accepted` lines replaces `cov-diff-exit=1` at I6 only (2.9); from I7 on 2.9 says "=", and any new class stops.

**VMP(k)** — the D5 protocol, for every increment I2 to I12 (and I1 only under row D25):
1. `git show HEAD:gradle/verification-metadata.xml > $WORK/vm-I<k>-old.xml; rs gradle/verification-metadata.xml; git diff --quiet HEAD -- gradle/verification-metadata.xml; echo "vm-pristine-exit=$?"` → `0`. HEAD is the previous increment's commit; exploratory writer output is gone.
2. **WP(k)**. Expected `exit=1` with exactly one failed task: `grep -E '^> Task .* FAILED$' $WORK/logs/I<k>-writer.log` → `> Task :app:lintDebug FAILED` (pre-existing, `--continue` covers it, D5 step 3). Sanitise with **WF** to `$E/I<k>-writer.txt`.
3. **Proof**: `python -I -X utf8 $TL/vm_proof.py $WORK/vm-I<k>-old.xml gradle/verification-metadata.xml $E/I<k>-vm-added.txt > $WORK/logs/I<k>-vm-proof.log; echo "proof-exit=$?" >> $WORK/logs/I<k>-vm-proof.log; { git diff --numstat HEAD -- gradle/verification-metadata.xml; echo "components=$(grep -c '<component ' gradle/verification-metadata.xml) artifacts=$(grep -c '<artifact ' gradle/verification-metadata.xml) trust=$(grep -c '<trust' gradle/verification-metadata.xml) also-trust=$(grep -c '<also-trust' gradle/verification-metadata.xml)"; } >> $WORK/logs/I<k>-vm-proof.log`, sanitised to `$E/I<k>-vm-proof.txt`. Pass: `configuration block unchanged: True`, `removed-or-altered entries: 0`, `added entries:` above 0, `proof-exit=0`, `trust=3`, `also-trust=0` (Amendment A3: a second trusted value nested under an existing checksum is invisible to the proof script; row D103; since Amendment A6 only the pass of I14 fetches existing artifacts again); "additions only" is proven by the set comparison, **not** by a text diff; the numstat (expected `<n>	0`) is the text review: a non-zero deletion count can only come from re-serialisation and the proof arbitrates (D5 "The arbiter").
4. **Group review**: read `$E/I<k>-vm-added.txt` and the group counts; write into the log, per group, the version change or transitive closure it belongs to, against the expected groups: I2 `com.google.devtools.ksp` (and any `org.jetbrains.kotlin` buildscript artifacts KSP 2.3.14 pulls); I3 `com.android.tools*` (build, lint, ddms, layoutlib, analytics, utp, `aapt2` with its Windows classifier, `r8`), `com.google.protobuf`, `io.grpc`, `io.netty`, `com.google.guava`, `org.bouncycastle`, `org.jetbrains.kotlin` POMs AGP declares; I4 `com.google.dagger` and its `kotlin-metadata`/`javapoet`/`kotlinpoet` closure; I5 `org.jetbrains.kotlin` (plugin, compiler, build tools, stdlib 2.4.21), `org.jetbrains.kotlinx` artifacts of the compiler classpath; I6 `androidx.hilt`, `androidx.room` (`room-compiler-processing`) and its closure; I7 `org.robolectric`, `org.ow2.asm`, `androidx.test`, `org.conscrypt`, `org.bouncycastle`; I8 `org.mockito`, `net.bytebuddy`, `org.objenesis`; I9 `com.google.truth` and its `guava`/`checker-qual`/`error_prone` closure; I10 `com.icegreen`, `org.eclipse.angus`, `jakarta.*`, `org.slf4j`; I11 `com.google.auto.service`, `com.google.auto`; I12 `org.jacoco`, `org.ow2.asm`. **Metadata a cold cache reads** (Amendments A3 and A6): a pass, above all the complete one in I14, may also add `.pom` or `.module` entries (parent POMs, BOMs) of components outside the group; list them with `git diff -U0 HEAD -- gradle/verification-metadata.xml | grep '^+.*<artifact '`, and list each under the log's flagged additions as "recorded and flagged as metadata-only additions outside the increment", with the library that names it (AC-17 (d)); they do not stop the increment. A code artifact (`.jar`, `.aar`, `.klib`, `.exe`) outside the group is not such a case. Anything else is flagged in the log (row D30), not deleted.
   **4a. What a cold cache would still miss** (Amendment A6; from I4 on; offline, no Gradle): `rm -f $E/I<k>-cold-meta.txt; python -I -X utf8 $TL/cold_meta.py gradle/verification-metadata.xml "$HOME/.gradle/caches/modules-2/files-2.1" $WORK/vm-I<k>-old.xml > $E/I<k>-cold-meta.txt; echo "cold-meta-exit=$?"` → `0`. `MISSING` and `UNREAD-NEW` lines are not a stop: they go into the log as "for the final pass", with the component that names the file and this increment (row D112). `missing=0` and `unread-new=0` mean that no gap of the known kind was found.
5. **ENF(k)**: `exit=0`; sanitised with **G** to `$E/I<k>-enforced.txt`. Then G(k) (the "full gates" of D5 step 6).

Stale entries are kept; nothing is hand-edited or regenerated wholesale; writer mode is never left on in a commit.

**Commit procedure CM(k)** (the ruled exception to "the developer commits nothing"):
1. `git diff --cached --quiet; echo "index-clean-exit=$?"` → `0` (row D86).
2. `ls -- <the list of 4.9> > /dev/null; echo "files-exist-exit=$?"` → `0` (row D87).
3. `python -I -X utf8 $TL/scan.py <every file of the list under $W>; echo "scan-exit=$?"` → `0`, output saved to `$WORK/logs/I<k>-scan.log` (row D88).
4. Before staging, the expected set (plan-review B-2): `git status --porcelain --untracked-files=all -- <the same list> | cut -c4- | LC_ALL=C sort > $WORK/logs/I<k>-expected.txt; printf '%s\n' <the same list> | LC_ALL=C sort > $WORK/logs/I<k>-list.txt; LC_ALL=C comm -23 $WORK/logs/I<k>-list.txt $WORK/logs/I<k>-expected.txt > $WORK/logs/I<k>-unchanged.txt`
   (verified read-only: the porcelain form with `--untracked-files=all` lists an explicitly named untracked file and
   omits an unchanged tracked one).
   Every line of `I<k>-unchanged.txt` is a listed file equal to HEAD (for example `gradlew` at I1, row D99); each is
   recorded in the log as "listed, unchanged, not staged", and the list's other files are the expected staged set.
   Then `git add -- <the same list>` (every path written out or brace-expanded by bash to explicit paths; never `-A`, `.`, `-u` or a bare directory; an unchanged tracked file stages nothing).
5. `git diff --cached --name-only | LC_ALL=C sort > $WORK/logs/I<k>-staged.txt; git -c core.autocrlf=false diff --no-index --quiet -- $WORK/logs/I<k>-expected.txt $WORK/logs/I<k>-staged.txt; echo "staged-equal-exit=$?"` → `0`. For I1 also `git diff --cached --summary -- gradlew gradlew.bat` → no `mode change` line.
6. Message with the Write tool into `$WORK/msg-I<k>.txt`: the subject of 4.9, a blank line, two to four body lines (the change, the "must hold" result, "Plan: sdlc/artifacts/build/sprints/sprint-025/U-071/plan.md, S2-I<k>"), a blank line, and the attribution trailer the developer's environment prescribes (ruling 128: this sentence stands over any trailer a session brief names; the two commits of session A stay as they are). Then `git commit -F "$WORK/msg-I<k>.txt"`. Never `--amend`, `-a`, `--no-verify`, `push`, `rebase`, `reset`, `revert`.
7. `git rev-parse HEAD` → recorded at the top of the next increment's log entry ("I<k> commit: <id>").

**Timestamps** come from `date -u +%Y-%m-%dT%H:%M:%SZ` (dates `date -u +%F`), run at that moment, never typed.

### 4.P Probe protocol (throwaway provider probe; I0 step 10 and I7 step 8)

1. `test -e $PROBE; echo "probe-absent-exit=$?"` → `1`; `git status --porcelain -- app/src/test` → empty.
2. Write-ahead line in the log: `PROBE APPLYING <timestamp> (copy of $TL/U071ProviderProbeTest.java.txt to $PROBE)`.
3. `cp $TL/U071ProviderProbeTest.java.txt $PROBE`.
4. TR(`I<k>-probe`, `com.zegoggles.smssync.mail.ssl.U071ProviderProbeTest`); then
   `grep -ho 'U071-PROBE [^<]*' $R/TEST-com.zegoggles.smssync.mail.ssl.U071ProviderProbeTest.xml > $WORK/logs/I<k>-probe-lines.log; python -I -X utf8 $T/sanitize.py $WORK/logs/I<k>-probe-lines.log $E/I<k>-probe.txt`.
5. `rm -- $PROBE`, whatever the result; `test -e $PROBE; echo "probe-absent-exit=$?"` → `1`; `git status --porcelain -- app/src/test` → empty; log line `PROBE removed <timestamp> absent-ok test-porcelain-ok`.

No gate, writer pass, commit or count runs while the probe is present. Recovery: a session that finds `$PROBE` present
deletes it first and records that. The probe runs after the increment's EV-T and EV-B (its targeted run deletes `$R`).
Expected lines: `sdk_int`, `providers`, `tls_provider`, `default_protocols`, `supported_protocols`,
`socket_enabled_protocols`, `socket_enabled_cipher_suites`, `supported_cipher_suites_count` (8 lines; row D12).

### 4.R Resume protocol (start of every developer session after the first)

**Every session uses the same `WORK` folder, the one session A created** (ruling 133; this replaces the earlier text, which
gave each session a new one). First `ls "$WORK/logs" > /dev/null; echo "work-exit=$?"` → `0`; a missing folder is reported
before anything else. What later steps read there: the previous increment's `I<p>-jacoco.xml` (CMP's `cov-diff`; checked by
`base <p>` right after the checks below, row D109). Everything else they compare is in `$E/` or comes from `git show`.
`$WORK/gradlew-start` and `$WORK/gradlew-block.txt` are needed only inside I1 and are recreated with
`git show $START:gradlew > $WORK/gradlew-start; git show $START:gradlew | sed -n 117,127p > $WORK/gradlew-block.txt`.
`LAST` is the last commit id the log names; when no `U-071 S2-` commit exists yet (a session that ended at I0),
`LAST` is `START`, and the second command below then prints nothing, as expected (plan-review O-17). Then one call, into `$WORK/logs/resume-<timestamp>.log` (not evidence):
```bash
git rev-parse HEAD; git log --format='%h %s' --grep='^U-071 S2-' $START..HEAD | head -1
git log --format='%h %s' $LAST..HEAD; git log --format=%h $LAST..HEAD -- app k9mail-vendored build.gradle settings.gradle gradle gradle.properties gradlew gradlew.bat .github/workflows sdlc/artifacts/engagement/code-location.md $W/implementation-log.md $W/evidence; echo "foreign-on-paths-end"
git status --porcelain -- app k9mail-vendored build.gradle settings.gradle gradle gradle.properties gradlew gradlew.bat .github/workflows sdlc/artifacts/engagement/code-location.md; echo "porcelain-end"
git diff --quiet HEAD -- gradle/verification-metadata.xml; echo "vm-clean-exit=$?"
grep -c 'LOCAL ADDITION' gradlew
test -e $PROBE; echo "probe-present-exit=$?"
grep -c '^### M-.* APPLYING' $E/mutation-log.md 2>/dev/null; grep -c '^- restored:' $E/mutation-log.md 2>/dev/null
tail -n 1 $E/../implementation-log.md
gstate
```
Expected at a clean hand-over (plan-review O-1): the newest `U-071 S2-` commit equals `LAST`; the commits after `LAST`
are recorded (orchestrator documents are normal and not a reason to stop) and nothing precedes `foreign-on-paths-end`;
nothing before `porcelain-end`; `vm-clean-exit=0`; `2`; `probe-present-exit=1`; the two mutation counts equal (or the
file absent); the log's last line names the next step; no build in progress (4.0; an idle daemon is not a
stop). **Before the first Gradle run of the session** (A6 correction): `net "$(lastrun)"; echo "last-run-net-exit=$?"`, on the newest raw
Gradle log of the story, whatever the log says about it. `0` → go on. Otherwise nothing is run unless the orchestrator's decision
that came after that run is quoted in the session's first log entry (D110). Then VER(`resume-version`) shows the wrapper version the log expects and the Daemon JVM line. Any difference:
stop and report (row D90), except the documented recoveries:
- a present probe is deleted (4.P);
- an `APPLYING` mutation without `restored` is recovered by 4.M's recovery note;
- **a cut-off run**, found through the D93 entry in `implementation-log.md` and its raw log without an `exit=` line (4.L): only if `again <that log>`
  prints `again=yes` (4.0, A6 correction; a refusal is D110, the complete pass D114). A writer pass is never continued — VMP step 1 restores the
  file and the pass runs once more from the start; a gate or any other step runs once more from its start; a second
  cut-off of the same step is D93 (stop for the orchestrator);
- an interrupted wrapper step restores the wrapper files from HEAD — `rs gradle/wrapper/gradle-wrapper.properties gradle/wrapper/gradle-wrapper.jar gradlew gradlew.bat`
  → `rs-ok 4` (4.0) — recreates the two `$WORK` copies above and restarts I1 at step 2.

**Commits by the orchestrator.** They contain documents only, are made between sessions and never during one. `START` stays
`2893e6a097f705142a9fff664a53065e0b705970`, the commit I0 measured, whatever `HEAD` is; I0 is not repeated. That is sound
while nothing precedes `foreign-on-paths-end`: then every build path and `app/` are the same at `HEAD` and at `START`, so
commands that read `HEAD` (`rs`, CK, the hash checks) see I0's files. A line there is D90. Read on 2026-12-23: `HEAD` was
`9bd8f37e`, documents only.

**Resuming session A (Amendment A4), once, in this order.** State: no commit, `LAST` = `START`, I0 complete, stopped at I1
step 4.
1. The checks above, with VER(`resume-version`) → Gradle 9.5.1.
2. **Keep the first attempt's files.** A repeated step would overwrite them, and one of them is the only record of the
   distribution download:
   ```bash
   for f in I0-probe I1-wrapper-run1 I1-gradle-version-run1; do [ -e $E/$f-attempt1.txt ] || mv -- $E/$f.txt $E/$f-attempt1.txt; done
   printf '%s\n' "6cd751bc8f76765f253de59c31f8f78415eb1be6d1fe0fca16cb33cca7c0d907 *$E/I0-probe-attempt1.txt" "04ccdd75a409a017b4bf51d3d21eb5fd844760ecf545e69eb42c6e0a4ca13547 *$E/I1-wrapper-run1-attempt1.txt" "e6c6d394650faa84c7f026b53da4d8cc0676675a19c38528447ffa905c9c202b *$E/I1-gradle-version-run1-attempt1.txt" | sha256sum -c -; echo "attempt1-kept-exit=$?"
   ```
   → three `OK`, `attempt1-kept-exit=0` (row D105). The `*-attempt1.txt` files are never written again.
3. Write `dist_proof.py` and the new `U071ProviderProbeTest.java.txt` into `$TL/`; all ten blobs as in 4.0.
4. **I0 step 10 again** (4.P, k = 0) with the corrected probe, before any wrapper file changes. The tree is then the start
   state, Gradle 9.5.1 included, so this is a true "before". **Row:** D12.
5. I1 from step 1: pre-check, then steps 2 to 10 in full. Steps 2 to 4 are repeated because the wrapper files were
   restored; step 4 now downloads nothing.
6. The log gets a new heading "S2-I1, second attempt" and states: the first attempt stopped on D18 because its check
   looked for an archive that the wrapper deletes after unpacking, and no differing hash was seen; the files of that attempt
   are the `-attempt1` ones; which steps were repeated. The entries of the first attempt stay as they are.

**Resuming session B (Amendment A5), once, in this order.** State: I2 committed (`7e4c3e8c`), I3's edit and its verification
additions in the tree and **not** committed, stopped at CMP(3). WP(3), ENF(3) and G(3) are not repeated: they ran on exactly
this tree. This is the one planned exception to the checks above: the porcelain list shows two files and
`vm-clean-exit=1`. `rs` is not run on them. `WORK` must be the folder session B used (it holds the kept I2 files; row D107).
1. **State check**, before anything is written (no Gradle):
   ```bash
   chk() { [ "$2" = "$3" ] && echo "OK   $1" || echo "FAIL $1 [$2]"; }
   chk build.gradle "$(git hash-object build.gradle)" faec6db73ca0f71d53f7dab80f6a00d3990017a4
   chk verification "$(git hash-object gradle/verification-metadata.xml)" 3406c8297482d51579d5d89108e779190cef6da6
   chk porcelain "$(git status --porcelain -- app k9mail-vendored build.gradle settings.gradle gradle gradle.properties gradlew gradlew.bat .github/workflows sdlc/artifacts/engagement/code-location.md | tr '\n' ';')" " M build.gradle; M gradle/verification-metadata.xml;"
   chk index "$(git diff --cached --name-only | wc -l | tr -d ' ')" 0
   chk committed-evidence "$(git status --porcelain --untracked-files=no -- $E | tr '\n' ';')" ""
   chk evidence "$( (cd $E && LC_ALL=C sha256sum $(LC_ALL=C ls I3-*)) | sha256sum | cut -c1-64)" 4b6540397f86379095007406782bbec6ee37f58262974ba6a272cae3262b0d43
   for a in debug/app-debug release/app-release-unsigned; do chk "app/build $a" "$(sha256sum app/build/outputs/apk/$a.apk | cut -c1-64)" "$(grep "^$a " $E/I3-apk.txt | grep -oE 'sha256=[0-9a-f]+' | cut -c8-)"; done
   chk "app/build mapping" "$(sha256sum app/build/outputs/mapping/release/mapping.txt | cut -c1-64)" f3ea219fb171866132b3dcc5af365d48532b78f1340f532e4cbb8cce0a04f04d
   ```
   → nine `OK` (row D108). `evidence` covers the 32 `I3-` files by name and content; `committed-evidence` shows that no
   file of an earlier increment, which CMP reads, was changed or deleted. The APK hashes differ from one build to
   the next (I0, I1 and I2 each have their own), so equal ones show that `app/build` is still G(3)'s.
2. The checks above with their two exceptions; VER(`resume-version`) → Gradle 9.9.2.
3. **Replace the tool:** write 4.0's `r8_check.py` over `$TL/r8_check.py` with the Write tool; `git hash-object` →
   `e51fd0a2…`. The committed old one stays in the I1 commit; the new one is committed with I3 (4.9).
4. `mv -- $E/I3-compare.txt $E/I3-compare-attempt1.txt` (the comparison that stopped, kept);
   `rm -f $E/I3-configuration-norm.txt; python -I -X utf8 $TL/r8_check.py normalize $E/I3-configuration.txt $E/I3-configuration-norm.txt`
   → `sections=28 keys=28`. No other evidence file is written again: all of them came from G(3)'s outputs.
5. I3 from CMP(3), CK(3), then step 2 on. `app/build` is needed only for step 1's checks, the unit-test manifest and the
   mapping (I3 step 1a) and the class folders (I3 step 2); CMP reads the evidence files.

**Resuming in I4 (session B3, Amendment A6).** State: I3 committed (`077f03d5`, `LAST`), I4 stopped by a 429 in both writer
passes, build files and verification file equal to HEAD; the log is the only changed file of the story.
1. The orchestrator has said that the session may start (D110); the decision is quoted in the first log entry, with the line
   `last-contact 2026-12-23T03:08:35Z` (the end of the second refused pass, from its raw log's time; from now on the time
   is taken as 4.0 says). No step of B3 needs `quiet12`, because none refreshes.
2. The checks above; `net "$(lastrun)"` is expected to print `REFUSED` for `I4-writer.log`: that is the refusal decided on in step 1; VER(`resume-version`) → Gradle 9.9.2; `net` on its log; `base I3` → `base-ok I3`.
3. Write `cold_meta.py` into `$TL/` (blob as in 4.0; the other ten are unchanged).
4. I4 from step 1. The raw logs of the two failed passes are renamed first, so that WP(4) cannot overwrite the record:
   `mv -n -- $WORK/logs/I4-writer.log $WORK/logs/I4-writer-attempt2.log` (`I4-writer-attempt1.log` exists already). What those
   passes added is not reused. They have probably filled the cache with Hilt 2.60.1's metadata, so WP(4) may add fewer
   metadata entries than a first pass would; VMP step 4a shows it.

### I0 — Baseline at the start commit (no tracked file changes; AC-1 to AC-4; SC-1 to SC-9)

1. **Start state** (one call into `$WORK/logs/I0-start.log`, sanitised to `$E/I0-start.txt`):
   ```bash
   date -u +%Y-%m-%dT%H:%M:%SZ; git rev-parse HEAD; git rev-parse --abbrev-ref HEAD
   git merge-base --is-ancestor $PLAN_HEAD HEAD; echo "plan-head-ancestor-exit=$?"
   git log --oneline $PLAN_HEAD..HEAD
   git diff --numstat $PLAN_HEAD HEAD -- build.gradle app/build.gradle gradle gradlew gradlew.bat settings.gradle gradle.properties k9mail-vendored .github/workflows; echo "build-drift-end"
   git diff -U0 $PLAN_HEAD HEAD -- app/build.gradle | grep '^@@'; echo "app-hunks-end"
   git diff -U0 $PLAN_HEAD HEAD -- sdlc/artifacts/engagement/code-location.md | grep '^@@'; echo "codeloc-hunks-end"
   git status --porcelain -- app k9mail-vendored build.gradle settings.gradle gradle gradle.properties gradlew gradlew.bat .github/workflows sdlc/artifacts/engagement/code-location.md; echo "porcelain-end"
   for p in build.gradle app/build.gradle gradle/wrapper/gradle-wrapper.properties gradle/wrapper/gradle-wrapper.jar gradlew gradlew.bat gradle/gradle-daemon-jvm.properties .github/workflows/ci.yml gradle/verification-metadata.xml sdlc/artifacts/engagement/code-location.md $BW $RW; do echo "$(git rev-parse HEAD:$p) $(git hash-object $p) $p"; done
   git ls-files -s -- gradlew
   grep -n '^status' sdlc/artifacts/build/sprints/sprint-023/U-067-*.md sdlc/artifacts/build/sprints/sprint-024/U-068-*.md sdlc/artifacts/build/sprints/sprint-024/U-069-*.md sdlc/artifacts/build/sprints/sprint-024/U-070-*.md sdlc/artifacts/build/sprints/sprint-024/U-080-*.md sdlc/artifacts/build/sprints/sprint-025/U-074-*.md sdlc/artifacts/build/sprints/sprint-025/U-079-*.md sdlc/artifacts/build/change-records/CR-015-*.md sdlc/artifacts/build/change-records/CR-016-*.md
   git merge-base --is-ancestor c12a2788 HEAD; echo "u067-fix-ancestor-exit=$?"
   git log --format='%h %s' --grep='^U-068 S1-' --grep='^U-069' --grep='^U-070' --grep='^U-074' --grep='^U-079' --grep='^U-080' --grep="^$B29_ID" $U068_START..HEAD
   grep -n '^status' "$B29_STORY" sdlc/artifacts/stories/BUG-029-*.md
   git diff --stat $PLAN_HEAD HEAD -- app/src/main; echo "main-drift-end"
   git log --format='%h %s' $U068_START..HEAD -- gradle/verification-metadata.xml; echo "vm-commits-end"
   git diff --quiet $VM_BASE HEAD -- gradle/verification-metadata.xml; echo "vm-since-base-exit=$?"
   git grep -h "@Test" HEAD -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"
   git grep -nE '^\s*@Ignore(\s|\(|$)' HEAD -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt'
   grep -v '^#' gradle/gradle-daemon-jvm.properties
   gstate
   test -s $SUPP; echo "supplement-exit=$?"
   for f in gradle.properties "$HOME/.gradle/gradle.properties"; do c=0; [ -f "$f" ] && c=$(grep -cE '^[[:space:]]*org\.gradle\.(caching|configuration-cache)[[:space:]]*=[[:space:]]*true' "$f"); echo "caches-on=$c"; done
   echo "gradle-opts-caches=$(printf '%s' "$GRADLE_OPTS $JAVA_OPTS" | grep -cE 'org\.gradle\.(caching|configuration-cache)=true')"
   ```
   `B29_ID=U-075` and `B29_STORY=sdlc/artifacts/build/sprints/sprint-024/U-075-automatic-backup-runs-when-the-app-is-off-screen.md`
   (the BUG-029 fix story; plan-review O-23). In the status lines `U-075`'s story file must read `status: done`;
   the bug file `BUG-029-*.md` may still read `ready` (a bug closes after its fix story) and is recorded, not a
   condition (contract-verification note on this line).
   Expected: `plan-head-ancestor-exit=0`; the commits after PLAN_HEAD are U-068 I7, U-069's, U-070's, U-074's, the
   U-075's (the BUG-029 fix), U-079's, U-080's, the maintenance commit `6739a619` (ruling 80; belongs to no story) and
   orchestrator documents; before `main-drift-end` the files those stories changed, expected 12:
   U-069's `worker/BackupTriggerWorker.kt` only (its commit `d7a69974`, plan-review O-24); U-070's (`20035bfb`; its
   follow-up `9d33d826` is test-only) `mail/transport/MailTransport.java`, `preferences/DataTypePreferences.java`, new
   `preferences/SmsBackupWindow.java`, `service/BackupItemsFetcher.java`, `service/BackupQueryBuilder.java`, new
   `service/LateVisibleSmsCursor.java`, `BackupWorker.kt` and `RestoreWorker.kt`; U-075's `BackupWorker.kt`,
   `RestoreWorker.kt` and new `service/WorkerForeground.kt`; U-074's `BackupWorker.kt`, `RestoreWorker.kt`,
   `service/WorkManagerCancelCollector.kt` and new `service/WorkerCancellation.kt`; U-079's `SmsBackupWindow.java`;
   none for U-080. Each is recorded with its story (contract-verification O-12; a file no listed story
   names is D5); before `build-drift-end` exactly `2	2	app/build.gradle` and `34	0	gradle/verification-metadata.xml`; app hunks `@@ -579 +579 @@` and
   `@@ -586 +586 @@`; code-location hunk `@@ -28 +28 @@` (U-068 E7.3); nothing before `porcelain-end`; each line's two
   hashes equal; `100755` for `gradlew`; every story `status: done`, both CRs `status: implemented`;
   `u067-fix-ancestor-exit=0`; before `vm-commits-end` exactly the one line of `6739a619` and `vm-since-base-exit=0`
   (SC-2 as read by ruling 80: no story, and U-068 least of all, changed the file; 9.2 SC-P8); the count `C0` as printed,
   recorded at I0 and expected to be about 827 + 18 (U-075) + 0 (U-080) + 19 (U-074) + 17 (U-079) = 881, never a condition;
   the two worker blobs expected `523c77a1…` and `1a6a6209…` (U-074's plan; other blobs are recorded, D6 decides); the `@Ignore`
   lines (2 expected: `AppTest.java:13`, `AuthPreferencesTest.java:1079`); `toolchainVersion=25`; no build in progress
   (`gstate`, 4.0; an idle daemon is not a stop, ruling 96); `supplement-exit=0`; `caches-on=0` twice and
   `gradle-opts-caches=0` (the file names are not printed; a missing user-wide file prints `0`; row D94).
   Record `START=$(git rev-parse HEAD)`, `C0`, the skipped baseline (from step 6) and the
   commit ids of U-067 (`c12a2788`), U-068, U-069, U-070, U-075, U-080, U-074 and U-079 with the tests each added (from their logs) at the
   top of the log (SC-1, SC-9). **Rows:** D1 to D8.
2. `mkdir -p "$WORK/logs" "$WORK/pristine" "$M" "$TL"`; write the ten tools of 4.0 with the Write tool into `$TL/` and compare their blobs with 4.0's list (after session A only `dist_proof.py` and the probe text are written, 4.R);
   `git hash-object $TL/r8_check.py` → the blob of 4.0's list (I0 to I2 ran with `dd7f8878…`; from I3 on `e51fd0a2…`, Amendment A5; otherwise the text was not copied exactly: write it again);
   copy `<start>`'s block: `git show HEAD:gradlew | sed -n 117,127p > $WORK/gradlew-block.txt; sha256sum < $WORK/gradlew-block.txt`
   → `45364f3d…ea760` (L4); `git show HEAD:gradlew > $WORK/gradlew-start`.
3. `python -I -X utf8 $TL/oldtext_check.py > $WORK/logs/I0-oldtext.log; echo "exit=$?" >> $WORK/logs/I0-oldtext.log`,
   sanitised to `$E/I0-oldtext.txt`. Expected `ALL OK`, `exit=0`. **Row:** D6.
4. **Greps at `<start>`** (one call into `$E/I0-greps.txt`):
   ```bash
   grep -rn "LOLLIPOP\|sdk = \[\?2[0-3]" app/src/test; echo "sc2-grep-exit=$?"
   grep -n "minSdkVersion" app/build.gradle; grep -n "reports.junitXml.required = true" build.gradle
   test -e $TS/receiver/BackupBroadcastReceiverTest.java; echo "bbr-test-exit=$?"
   git grep -nE "9\.5\.1|9\.0\.1|2\.3\.21|2\.3\.6\b|2\.59\.2|4\.15\.1|0\.8\.14|5\.18\.0|1\.4\.4|2\.1\.3|checkout@v4|setup-java@v4|cache@v4" -- . ':!sdlc' ':!gradle/verification-metadata.xml'; echo "sweep-end"
   grep -nE "alpha|beta|rc[0-9]" build.gradle app/build.gradle k9mail-vendored/build.gradle; echo "prerelease-end"
   grep -n SNAPSHOT build.gradle app/build.gradle k9mail-vendored/build.gradle settings.gradle; echo "snapshot-exit=$?"
   git grep -n "TextLayoutMode\|shadows-httpclient\|org\.apache\.http" -- app/src/test app/build.gradle; echo "robo418-removed-api-exit=$?"
   git grep -c "ShadowLog" -- app/src/test; echo "shadowlog-end"
   git grep -nE "^[[:space:]]*org\.gradle\.java\.home[[:space:]]*=" -- '*.properties' '*.gradle' gradlew gradlew.bat .github; echo "java-home-set-exit=$?"
   grep -c '^ *<issue *$' app/lint-baseline.xml
   ```
   Expected: `sc2-grep-exit=1`; `:24 minSdkVersion 24`; `:30`; `bbr-test-exit=0`; the sweep equals L9 (with whatever
   the stories before this one add, each explained; at `9e9c700e` it is exactly L9's set); `prerelease-end` preceded by L10's four lines; `snapshot-exit=1`;
   `robo418-removed-api-exit=1`; the `ShadowLog` users (tests of U-069, U-070, U-075 and U-074 expected) recorded; `java-home-set-exit=1` (the
   prose hits of L22 are not settings; SC-P5); the baseline count (26 expected after U-068 I6, measured). **Rows:** D3
   (the SC-2 checks), D10 (the baseline count is recorded, not gated).
5. **Verification counts** into `$E/I0-vm-counts.txt`: `git rev-parse HEAD:gradle/verification-metadata.xml`;
   `git show HEAD:gradle/verification-metadata.xml | sha256sum`; the three `grep -c` counts of VMP step 3 on the same
   `git show` output, and `grep -c '<also-trust'`. Expected `808`, `1468`, `3`, `0` (L8 as corrected by Amendment A3; the
   blob is `d0447c33…`). **Row:** D11.
6. VER(`I0-gradle-version`) → `$E/I0-gradle-version.txt` (Gradle 9.5.1; "Daemon JVM: … (from
   gradle/gradle-daemon-jvm.properties)"). Then **G(0)**, EV-T(0), EV-B(0). Expected `exit=0`; `failures=0 errors=0`;
   the skipped count recorded as "the start" (2 expected); `cov-floors-exit=0` (with `worker` at `floor=0.90`, L17);
   the I0 coverage table of 2.6 filled from `I0-coverage.txt`; in `I0-r8.txt` `rules-exit=0` and `closure-exit=0`, and
   the folder listing (row D98); in `I0-backup-descriptor.txt` the L27 counts. Then, before any other Gradle run (the
   next `rm -rf $R` deletes the XML), the **D7 baseline** (plan-review O-7) into `$E/I0-d7.txt` with I7 step 2's loop
   run on `$WORK/logs/I0-gates.log` and `$R` (expected all `0`; a non-zero count is the "before" that I7 compares with),
   and the **SC-2 merged-manifest check** (plan-review O-8): `grep -c 'android:minSdkVersion="24"' $E/I0-merged-debug.xml`
   → `1`, appended to `$E/I0-greps.txt`. **Rows:** D9, D3.
7. **L(0)**; sanitise with **LF** into `$E/I0-lint.txt`; `python -I -X utf8 $T68/lint_ids.py app/build/reports/lint-results-debug.xml > $WORK/logs/I0-lint-ids.log`,
   sanitised to `$E/I0-lint-ids.txt`; `grep -c '^ *<issue *$' app/lint-baseline.xml` and the "listed in the baseline
   file but not found" count into `$E/I0-lint-baseline-count.txt`. Expected `exit=1`, the rule-ID table (U-068 I6's
   33 errors expected, re-measured: AC-1 (h)'s "before" figure). **Row:** D10.
8. **DEP(0)** (two runs); then `python -I -X utf8 $TL/deps_resolved.py $WORK/logs/I0-deps-release.log releaseRuntimeClasspath $WORK/I0-rel.txt $WORK/I0-rel-tree.txt`
   and `python -I -X utf8 $TL/deps_resolved.py $WORK/logs/I0-deps-test.log debugUnitTestRuntimeClasspath $WORK/I0-test.txt $WORK/I0-test-tree.txt`; sanitise `$WORK/I0-rel.txt` →
   `$E/I0-deps-releaseRuntime.txt`, `$WORK/I0-rel-tree.txt` → `$E/I0-deps-releaseRuntime-tree.txt`, `$WORK/I0-test.txt`
   → `$E/I0-deps-debugUnitTestRuntime.txt`. Expected `MULTI 0` for both (AC-1 (k)).
9. `ls "$HOME/.m2/repository/org/robolectric/android-all-instrumented" > $WORK/logs/I0-android-all.log 2>&1`, sanitised
   to `$E/I0-android-all.txt` (folder names only; the "before" of AC-12 (f)).
10. **Probe (before)** by 4.P with k = 0 → `$E/I0-probe.txt`. **Row:** D12. (Session A's run did not compile; it is
    repeated with the corrected text at the resumption, 4.R, while the tree is still the start state.)
11. **Records.** Create `$W/implementation-log.md`: header; SC-1 to SC-9 each with check and result; `<start>`, `C0`,
    the `@Ignore` lines, the skipped baseline; the **D1a table** (2.1, rows checked against `I0-oldtext.txt` and
    `$SUPP`: the "at `<start>`" column must equal the build files); the I0 results by reference to the evidence
    files. Create `$E/compatibility-record.md` from 2.1 (the D1a resolution of (a) and (b)) and 2.2, with the
    supplement's items in their labelled form. **Rows:** D13, D14.
12. `git status --porcelain` lists only `?? $W/implementation-log.md` and `?? $E/` (AC-1, last sentence) besides the
    checkout's other untracked orchestrator files, which are left alone. I0 makes no commit; its evidence goes into the
    I1 commit.
13. **Later cases of the NEW3 classes** (plan-review O-5): from `I0-cases.txt` list every case of
    `BackupWorkerLoopCancellationTest`, `RestoreWorkerIntegrationTest` and `RestoreWorkerCheckpointTest` that is not one
    of U-067's 31 (names in U-067's mutation log and plan test table); for each, record in the log the loop it drives —
    `backupCursors` (site 1), `runImapRestoreLoop` via `doWork` (site 2) or `executeRestoreWithValues` (site 3), or none
    — read from U-070's, U-074's and the BUG-029 fix story's implementation logs and from the fixture it calls (`cancellableImapRun` → site 2,
    `CancellingInterceptor` on `executeRestoreWithValues` → site 3, the backup-loop fixture → site 1), never from its
    name alone. **Expected (Amendment A3):** ten later cases, all from U-074 (its plan, section 10 item 3 and table 5.1;
    U-070, U-075, U-079 and U-080 add none to these classes): in `RestoreWorkerIntegrationTest` R1
    `doWork_imapRestore_cancelledDuringSecondImport_endsCancelledWithoutErrorLine` (site 2, fails under M-2a and M-2b);
    R3, R5, R7, R8 (site 2, the callback throws, so no U-067 mutation fails them); R2, R4, R6 (none: before the loop);
    in `RestoreWorkerCheckpointTest` C1 `executeRestoreWithValues_cancelledAfterThirdInsert_endsCancelledWithoutErrorLine`
    (site 3, fails under M-3a and M-3b) and C2 (site 3, throws, fails under none). U-074's B1 (site 1) is in
    `BackupWorkerCancelledRunTest`, outside NEW3. The implementation logs decide if they say otherwise. I5 copies this table into `mutation-log.md` before M-1a; D64 applies to it.

### I1 — Gradle wrapper 9.9.2 (AC-6; AC-17 by Scope Concern 3)

1. Pre-check: `git status --porcelain -- gradle gradlew gradlew.bat build.gradle app/build.gradle` empty; no build in progress (`gstate`, 4.0).
   Set `Q1=971fcd7150ca4ba04852c0b2ca0d2d0ab9468e14b03473eab19528809914c76b` and
   `Q2=621008afc4f5d59357fcf06ffa644dd5aade5e091bdc363742710445f73cdaf8` (supplement Q-1, Q-2; fetched 2026-11-21 from
   `https://downloads.gradle.org/distributions/gradle-9.9.2-bin.zip.sha256` and `…/gradle-9.9.2-wrapper.jar.sha256`,
   the address `services.gradle.org/distributions/…` redirecting there; both equal to `https://gradle.org/release-checksums/`).
   The log cites these URLs and the redirect note (plan-review O-10). Shell state does not persist, so every later call
   of I1 that uses `$Q1` or `$Q2` sets them first (same two assignments). The download line of step 4 may name either
   host.
2. **W1** (on 9.5.1): `./gradlew --console=plain wrapper --gradle-version 9.9.2 --distribution-type bin --gradle-distribution-sha256-sum $Q1 > $WORK/logs/I1-wrapper-run1.log 2>&1; echo "exit=$?" >> $WORK/logs/I1-wrapper-run1.log`
   → `exit=0`; sanitised to `$E/I1-wrapper-run1.txt`. **Row:** D15.
3. At once, before any other Gradle call: `grep -c 'LOCAL ADDITION' gradlew` → `0` (the block is lost, Risk 8);
   `cp gradlew $WORK/gradlew-gen1`; apply **E1** (3.1); `python -I -X utf8 $TL/gradlew_block.py $WORK/gradlew-start $WORK/gradlew-gen1 gradlew`
   → all `OK` and the block SHA `45364f3d…ea760`; `git hash-object gradlew` (expected equal to `git rev-parse HEAD:gradlew`,
   because run 1 used 9.5.1's template; a difference is recorded, not a stop, as run 2 regenerates). **Rows:** D16, D17.
4. **VER(`I1-gradle-version-run1`)** on the new distribution. The download took place in the first attempt (2026-12-23,
   01:45:49Z, 7 s; `I1-gradle-version-run1-attempt1.txt`), so this run is expected to print **no** `Downloading` line.
   Expected `exit=0`, "Gradle 9.9.2", the Daemon JVM line, no "Unable to establish loopback connection". Sanitised to
   `$E/I1-gradle-version-run1.txt`. Then the **distribution check** (Amendment A4), on the properties file step 2 generated:
   ```bash
   git diff --quiet $START -- gradle/wrapper/gradle-wrapper.jar; echo "wrapper-jar-unchanged-exit=$?"
   git show $START:gradle/wrapper/gradle-wrapper.jar > $WORK/wrapper-start.jar
   python -I -X utf8 $TL/dist_proof.py "$JDKBIN/java.exe" $WORK/wrapper-start.jar 497c8c2a7e5031f6aa847f88104aa80a93532ec32ee17bdb8d1d2f67a194a9c7 gradle/wrapper/gradle-wrapper.properties $Q1 $E/I1-gradle-version-run1-attempt1.txt "$HOME/.gradle/wrapper/dists/gradle-9.9.2-bin" 2026-12-23T01:45:49Z 2026-12-23T01:45:57Z $WORK/dist-proof-$(date -u +%H%M%S) > $WORK/logs/I1-dist-proof.log 2>&1; echo "proof-exit=$?" >> $WORK/logs/I1-dist-proof.log
   ```
   → `wrapper-jar-unchanged-exit=0` (run 1 writes 9.5.1's own jar, L5), eight `OK` lines, `ALL OK`, `proof-exit=0`;
   `rm -f $E/I1-dist-proof.txt`, then sanitised to it. It starts no Gradle and uses no network. If the repeated VER **does** print
   a `Downloading` line, the installed copy was gone: the check then takes that run's log and times instead, and the log
   says so. **Rows:** D18 to D20.
   **AC-6 (g) is shown by** the attempt-1 file (the first run on the new wrapper downloaded the archive by the wrapper's own
   path and succeeded) and `I1-dist-proof.txt`. The log says: "verified against `distributionSha256Sum` by the wrapper
   itself; proven by the behaviour of the same jar and the state it left, not by a second hash of the archive".
   **What the check proves:** the jar that downloaded 9.9.2 refuses an archive with another SHA-256 before unpacking it,
   and accepts the right one; the generated file pins Q-1; the recorded run downloaded the archive and ended well; the one
   installed 9.9.2 was completed inside that run's seconds. **What it does not prove:** (i) the archive's hash is not
   recomputed: the archive is deleted, and nothing published can be compared with the unpacked folder; (ii) that the file
   held Q-1 at 01:45:49Z rests on the log entry of that attempt (properties changed at `:3` and `:4` only, to the 9.9.2 sum and
   URL) and on step 2 producing the same line from the same command; no copy of that file was kept; (iii) the marker alone
   proves nothing: it is written without a checksum too (the tool's `NOTE no sum` line); (iv) that the published value is itself
   genuine (Q-1's source). A separate sign for the content: the wrapper jar that this distribution generates in step 5
   must have the published hash Q-2 (step 8, D22).
5. **W2** (on 9.9.2): the same command into `$WORK/logs/I1-wrapper-run2.log` → `exit=0`; `$E/I1-wrapper-run2.txt`. **Row:** D21.
6. At once: `grep -c 'LOCAL ADDITION' gradlew` → `0`; `cp gradlew $WORK/gradlew-gen2`; apply **E1** again;
   `gradlew_block.py $WORK/gradlew-start $WORK/gradlew-gen2 gradlew` → all `OK`;
   `git -c core.autocrlf=false diff --no-index --numstat -- $WORK/gradlew-gen2 gradlew | cut -f1,2` → `12	0`;
   `git diff --quiet HEAD -- gradlew; echo "gradlew-unchanged-exit=$?"` → `0` expected (plan-review B-2: the Unix
   start-script template `unixStartScript.txt` is byte-identical in the cached 9.5.1 and 9.9.1 distributions, so after
   E1 the file equals `<start>`'s; the log then says "the 9.9.2 generator writes the same `gradlew` as 9.5.1; block
   present, file equal to `<start>`", and the block proof is AC-6 (b)'s evidence); `1` is also acceptable (template
   changed; the block proof decides). Record `sha256sum gradlew.bat` now (the generator's output; never opened
   afterwards; it is expected to change, the Windows template differs). **Rows:** D17, D99.
7. **VER(`I1-gradle-version`)** at once, before any other step (AC-6 (f)): "Gradle 9.9.2", the Daemon JVM line citing
   `gradle/gradle-daemon-jvm.properties`, no loopback error. Sanitised (whole file) to `$E/I1-gradle-version.txt`
   (plan-review B-1). **Row:** D19.
8. **Wrapper checks** (one call into `$E/I1-wrapper.txt`):
   ```bash
   sha256sum gradle/wrapper/gradle-wrapper.jar | cut -d' ' -f1; echo "official=$Q2"
   git diff -U0 HEAD -- gradle/wrapper/gradle-wrapper.properties | grep -E '^(@@|[-+][^-+])'
   grep -c "^distributionSha256Sum=$Q1\$" gradle/wrapper/gradle-wrapper.properties; grep -c '^validateDistributionUrl=true$' gradle/wrapper/gradle-wrapper.properties
   git diff --numstat HEAD -- gradlew gradlew.bat gradle/wrapper/gradle-wrapper.jar
   sha256sum gradlew.bat
   python -I -X utf8 $TL/gradlew_block.py $WORK/gradlew-start $WORK/gradlew-gen2 gradlew
   git diff --stat HEAD -- gradle/gradle-daemon-jvm.properties; echo "daemon-criteria-end"
   git grep -nE "^[[:space:]]*org\.gradle\.java\.home[[:space:]]*=" -- '*.properties' '*.gradle' gradlew gradlew.bat .github; echo "java-home-set-exit=$?"
   ```
   Expected: the jar SHA equals Q-2; the properties hunk `@@ -3,2 +3,2 @@` with the old and new `:3` and `:4` lines
   (`gradle-9.9.2-bin.zip`) and nothing else if the 9.9.2 generator keeps L6's keys and order (not derivable here
   without running it), otherwise each further generated line listed (row D23); `1` and `1`; the `gradlew` numstat
   empty if the 9.9.2 template is unchanged (step 6), otherwise template changes only (the block proof is the arbiter); the
   `gradlew.bat` SHA equal to step 6's; all `OK`; nothing before `daemon-criteria-end`; `java-home-set-exit=1`.
   **Rows:** D22 to D24.
9. **G(1)**, EV-T(1), EV-B(1), CMP(1), CK(1). AGP is still 9.0.1 (C2: Gradle 9.9 tests AGP 9.0). Expected `exit=0` and
   every CMP cell `=` (2.9). If the gate fails for a missing verification entry, VMP(1) runs (Scope Concern 3) and then
   G(1) again. **Rows:** D25, D26. **Must hold (S2-I1, AC-6):** gates green on Gradle 9.9.2 with AGP 9.0.1; the block
   present and proven; the jar official; the daemon criteria unchanged.
10. Log entry; CM(1).

### I2 — KSP 2.3.14 on Kotlin 2.3.21 (AC-7; G3)

1. CK pre-check: the build files equal HEAD. Apply **E2**. VMP(2), G(2), EV-T(2), EV-B(2), UTD(2), CMP(2), CK(2).
2. Expected: `build.gradle` numstat `1	1`; Kotlin lines unchanged; `ksp-files.txt vs I0 exit=0` (G3); every other CMP cell
   `=`; `I2-uptodate.txt` with the four tasks `UP-TO-DATE` (a re-run task is debt, recorded).
   **Rows:** D54 (the pre-specified reorder), D27 to D53. **Must hold:** KSP tasks pass and the KSP list equals I0.
3. Log entry; CM(2). **Reorder case** (row D54): no commit; `rs build.gradle gradle/verification-metadata.xml`;
   the failing error verbatim into `$E/I2-moved.txt` (sanitised) and the log ("I2 moved to I5"); E2 is applied in I5.

### I3 — AGP 9.5.2 (AC-8; G1, G5, A13, D8 item 3)

1. Apply **E3**. VMP(3), G(3), EV-T(3), EV-B(3), CMP(3), CK(3).
1a. **Two records for D42 and D39** (Amendment A5). The I2 files are the ones session B kept in the work folder:
   ```bash
   OM=$WORK/i2-out/release/mapping.txt; OD=$WORK/I2-classes.dex; NM=app/build/outputs/mapping/release/mapping.txt; ND=$WORK/I3-classes.dex
   rm -f $E/I3-seeds-listed.txt $E/I3-unit-test-manifest.txt
   { sha256sum $OM $OD $NM $ND | cut -c1-64
     python -I -X utf8 $TL/r8_check.py seeds-listed $E/I2-seeds-core.txt $E/I3-seeds-core.txt $OM $NM $OD $ND; echo "seeds-listed-exit=$?"; } > $E/I3-seeds-listed.txt
   F=app/build/intermediates/packaged_manifests/debugUnitTest/processDebugUnitTestManifest/AndroidManifest.xml
   { for c in receiver.SmsBroadcastReceiver receiver.BootReceiver receiver.PackageReplacedReceiver receiver.BackupBroadcastReceiver compat.SmsReceiver compat.MmsReceiver; do echo "$c=$(grep -c "android:name=\"com.zegoggles.smssync.$c\"" $F)"; done
     git grep -nE 'sendBroadcast|sendOrderedBroadcast|sendStickyBroadcast|PendingIntent.getBroadcast|LocalBroadcast' HEAD -- app/src; echo "sends-exit=$?"; } > $E/I3-unit-test-manifest.txt
   ```
   → the hashes `189d9a3a…`, `888414dd…` (I2's, always; row D107), `f3ea219f…`, `d9276032…` (I3's; if D108 repeated G(3),
   the two new values are recorded instead and are not compared with these: EV-B has then written `I3-classes.dex` anew); nine `LISTED` lines, `changed=9 refused=0`,
   `seeds-listed-exit=0` (row D42); six `=1` and `sends-exit=1`. A receiver count other than 1 is recorded: the cause named in
   A5 is then not confirmed. A send that is found is reported before CM(3).
2. Checks into `$E/I3-checks.txt` (appended to CK): `grep -n "classpath 'com.android.tools.build:gradle:" build.gradle`;
   for each of the three `jacocoClassRootPaths` directories, `find app/build/<dir> -name '*.class' | wc -l` (each above
   0, AC-8 (b)); `grep -E "^com\.zegoggles\.smssync\.receiver " $E/I3-coverage.txt` (ratio above 0.50, AC-8 (d)); the
   `compileSdkVersion`/`minSdkVersion`/`targetSdkVersion` lines with their values 35, 24, 35 (A13, AC-8 (e)).
3. **L(3)**; `$E/I3-lint.txt`, `$E/I3-lint-ids.txt`; compare with I0: `git -c core.autocrlf=false diff --no-index -- $E/I0-lint-ids.txt $E/I3-lint-ids.txt`
   lines into the log, each new rule ID named (AC-8 (g), AC-18 (e)); judged by D113 (ruling 134), not by step 5.
4. Every AGP-originated line of `I3-warnings.txt` is listed in the log as debt (AC-8 (f)).
5. Every I3 difference in CMP (APK entries, `t` per package, the `agp-default` R8 section; not lint rule ids: ruling 134, D113) is classified
   in the log against Q-13 to Q-17's behaviour-change and default-value entries, entry by entry; a difference no entry
   explains stops (D44), except where D39, D41, D42 or D43 as amended by A5 decides. The defaults the build sets explicitly cannot move (2.8).
   **Rows:** D51, D55 to D57, D27 to D53 (F1 by D35), D42, D43. **Must hold:** gates green; class roots non-empty after
   `clean`; manifests equal `<p>`; R8-1 to R8-4 hold and only the `agp-default` section changed (2.10, ruling SC-P1);
   `receiver` above 0.50; every package at or above its floor.
6. Log entry; CM(3).

### I4 — Hilt 2.60.1, all five coordinates (AC-9; G4)

1. Apply **E4.1** to **E4.5**. VMP(4), G(4), EV-T(4), EV-B(4), CMP(4), CK(4).
2. **KC(4)**: sanitise with **KF** into `$E/I4-kotlinc.txt`; summary into `$E/I4-kotlinc-summary.txt`:
   `{ echo "task-line=$(grep -c '^> Task :app:compileDebugKotlin$' $E/I4-kotlinc.txt)"; echo "task-skipped=$(grep -cE '^> Task :app:compileDebugKotlin (UP-TO-DATE|FROM-CACHE|NO-SOURCE|SKIPPED)' $E/I4-kotlinc.txt)"; echo "warnings=$(grep -c '^w: ' $E/I4-kotlinc.txt)"; echo "worker-coroutineContext=$(grep -E '^w: .*(BackupWorker|RestoreWorker)\.kt' $E/I4-kotlinc.txt | grep -c 'coroutineContext')"; }`.
   Expected `task-line=1 task-skipped=0`, `warnings` recorded (the I5 baseline), `worker-coroutineContext=0`.
3. **DEP(4)** → `$E/I4-deps-releaseRuntime.txt`, `$E/I4-deps-releaseRuntime-tree.txt` (as I0 step 8); compare with
   I0 by `git diff --no-index`: expected changed lines only for `com.google.dagger:*` (2.60.1) and closure artifacts
   below S4 ownership; `grep -E '^(androidx\.work|androidx\.lifecycle|org\.jetbrains\.kotlinx:kotlinx-coroutines|androidx\.preference|androidx\.annotation:annotation:|androidx\.core:core-role|androidx\.security:security-crypto)' `
   on both files compared equal (AC-17 (e)).
4. Checks appended to CK: all five Hilt lines carry `2.60.1` (`grep -c "2\.60\.1" build.gradle app/build.gradle` →
   `1` and `4`); `androidx.hilt` lines unchanged; the KSP list difference against I0, each line explained (Hilt
   2.60.1's generated names) or none; `hiltJavaCompileDebug` and `transformDebugClassesWithAsm` present in
   `I4-gates.txt` without `FAILED`; the `worker` line of `I4-coverage.txt`.
   **Rows:** D59, D60, D31, D27 to D53, D42, D43. **Must hold:** G4 (Hilt tasks, ASM transform, Hilt tests) green; R8-1
   to R8-4 hold and only `lib:hilt-android/proguard.txt` changed, if anything (2.10, ruling SC-P1); five identical
   versions; KSP differences explained.
5. Log entry; CM(4).

### I5 — Kotlin 2.4.21 (AC-10; F-1 stop rule; Risk 9; U-067's six mutations)

1. Apply **E5.1**, **E5.2** (and **E2** if I2 moved). VMP(5), G(5), EV-T(5), EV-B(5), UTD(5), CMP(5), CK(5).
   `I5-uptodate.txt` as at I2 (the first check if I2 moved).
2. **KC(5)** → `$E/I5-kotlinc.txt`, `$E/I5-kotlinc-summary.txt` (as I4). Compare the `w:` lines: `grep '^w: ' $E/I4-kotlinc.txt | sed 's#^w: file:///<repo>/##' | LC_ALL=C sort > $WORK/w4.txt`
   (likewise `w5.txt`), `git -c core.autocrlf=false diff --no-index -- $WORK/w4.txt $WORK/w5.txt` → every `+` line is
   a new warning, recorded as debt in the log (AC-10 (b)).
3. **F-1 stop rule** (AC-10 (c)) into CK: `git diff --stat HEAD -- app/src/test; echo "test-diff-end"` (nothing);
   `grep -E '^w: .*(BackupWorker|RestoreWorker)\.kt' $E/I5-kotlinc.txt | grep -c 'coroutineContext'` → `0` (the story's
   form), and the same with `(BackupWorker|RestoreWorker|WorkerForeground|WorkerCancellation|WorkManagerCancelCollector)\.kt`
   → `0` (U-075's helper file, contract-verification O-14; U-074's helper and the collector, Amendment A3); and in
   `I5-cases.txt` every case of the NEW3 classes `PASS`. **Row:** D61.
4. **DEP(5)** → `$E/I5-deps-releaseRuntime.txt`, `…-tree.txt`; compared with I4: expected changes only
   `org.jetbrains.kotlin:kotlin-stdlib*` (2.4.21) and Kotlin artifacts; S4-owned lines equal (row D31).
5. **Mutations** by 4.M (M-1a to M-3b) on this uncommitted tree, after copying I0 step 13's later-case table into the
   header of `mutation-log.md`. **Rows:** D62 to D64.
6. Risk 9 and fallbacks: rows D58, D65 (F2, F4). KSP list equals I4's (AC-10 (g), SC-P3). **Must hold:** gates green;
   F-1 rule; six mutations detected by the same named tests; KSP list as I4.
7. Log entry; CM(5).

### I6 — androidx.hilt 1.4.0 (AC-11)

1. Before the edit (Amendment A7): write `inv_check.py` into `$TL/` (blob as in 4.0; the other eleven are unchanged);
   `kcl $WORK/i5-cls/classes > $WORK/I5-kclasses.txt; wc -l < $WORK/I5-kclasses.txt` → `125` (session C's copy of I5's Kotlin
   classes; if it is missing or gives another number, D109's gate run on the unchanged tree makes them again: `kcl` on `app/build` as in CMX).
   Apply **E6.1**, **E6.2**. VMP(6), G(6), EV-T(6), EV-B(6), CMP(6), CMX(6), CK(6).
2. **DEP(6)** → `$E/I6-deps-releaseRuntime.txt`, `…-tree.txt`; compared with I5: expected changes only `androidx.hilt:*`
   (1.4.0); S4-owned lines equal (row D31; N13).
3. Checks appended to CK: both lines `1.4.0`; `WorkManagerSchedulerTest`, the worker tests and `BackupTriggerWorkerTest`
   (including `ic1_hiltWiring_assistedFactoryIsBoundUnderThePersistedClassName`) `PASS` in `I6-cases.txt`; KSP list
   equals I4's; the `worker` coverage line. **Rows:** D66, D67, D60, D31. **Must hold:** gates green; the factory path
   tests pass unmodified; KSP list as I4.
4. Log entry; CM(6).

### I7 — Robolectric 4.18.1 (AC-12; D7; A14, A15, A21; In-flight work)

**Amendment A8 governs.** The first attempt stopped at D72 on 2026-12-23. The order is A8.5: set the attempt aside, **I7a** (its own commit, on
4.15.1), then the steps below from step 1 with `<p>` = I6, then the injections T-1 to T-4 before step 10. "Unchanged" in step 4 is read against I7a.

1. Apply **E7.1** only (E7.2 waits for the D7 result). VMP(7), G(7), EV-T(7), EV-B(7), CMP(7), CMX(7).
2. **D7 scan, no flags** (into `$E/I7-d7.txt`):
   ```bash
   for p in 'InaccessibleObjectException' 'does not "opens"' 'IllegalAccessError' 'module java.base' 'A1-G1' 'A1-G3'; do
     echo "$p log=$(grep -c -F "$p" $WORK/logs/I7-gates.log) xml=$(grep -o -F "$p" $R/TEST-*.xml | wc -l)"; done
   ```
   Expected all `0`, and in any case each count compared with `I0-d7.txt` (plan-review O-7): only a count above I0's
   is a D7 hit. Zero new hits → apply **E7.2** (main path; numstat then `4 4` with E7.1). Any new hit → row D69 (E7.3,
   the exact flags the error names, then G(7) again with EV-T/EV-B/CMP re-run).
3. **A14** (AC-12 (b)): `grep -n "@ConscryptMode(OFF)\|@LooperMode(LEGACY)" $TS/mail/ssl/DefaultTrustedSocketFactoryJdkProviderTest.java`
   (two lines) and every case of that class `PASS` (its `@Before` guards ran). **Row:** D68.
4. **TLS classes** (AC-12 (c), (d)): in `I7-cases.txt` every case of `DefaultTrustedSocketFactoryHandshakeTest`,
   `…HardeningTest`, `…JdkProviderTest`, `…SniTest` and `PinnedCertificateSocketFactory*Test` `PASS`, and
   `git diff --stat HEAD -- app/src/test` empty. **Row:** D72.
5. **DEP(7)** (two runs) → `$E/I7-deps-releaseRuntime.txt` (equal to I6: a test-only bump) and
   `$E/I7-deps-debugUnitTestRuntime.txt` (changes recorded: Robolectric, `androidx.test`, Conscrypt, BouncyCastle, ASM;
   any `androidx.*` S4 library version moved on the test classpath is recorded and handed over, 2.8).
6. **A21** (AC-12 (e)) into `$E/I7-monitor.txt`: from step 5's test classpath the resolved `androidx.test:monitor`
   version; the AAR Gradle resolved, located by coordinate in the Gradle cache (`ls "$HOME"/.gradle/caches/modules-2/files-2.1/androidx.test/monitor/<v>/*/monitor-<v>.aar`),
   its SHA-256 compared with the `<sha256>` of `monitor-<v>.aar` in `gradle/verification-metadata.xml` (`match` expected),
   `rm -f $WORK/aar-md.txt $WORK/aar-mf.xml; python -I -X utf8 $TL/r8_check.py zip-read <aar> META-INF/com/android/build/gradle/aar-metadata.properties $WORK/aar-md.txt; echo "aar-metadata-exit=$?"; python -I -X utf8 $TL/r8_check.py zip-read <aar> AndroidManifest.xml $WORK/aar-mf.xml; echo "aar-manifest-exit=$?"`
   (B-9). `aar-manifest-exit` must be `0`, which shows that the AAR was read; otherwise nothing is concluded: find the
   right file or stop. With it, `aar-metadata-exit=1` and `entries-read=0` mean the metadata file is absent, as at 1.8.0
   (L13); on `0`, `grep minCompileSdk $WORK/aar-md.txt`. The manifest's level: `grep -o 'minSdkVersion="[0-9]*"' $WORK/aar-mf.xml`
   (an AAR's manifest is plain text). Nothing downloaded by hand; the path is not printed. **Row:** D74.
7. **android-all** (AC-12 (f)) into `$E/I7-android-all.txt`: the folder listing as I0 step 9, the new folders named (SDK 35's among them if its name changed: U-075's tests run at that level),
   and for each new jar and POM its size and SHA-512 compared with its `.sha512` file (U-068 ruling P-1 method). A
   failed download was retried once (row D73).
8. **Probe (after)** by 4.P with k = 7 → `$E/I7-probe.txt` (not run if D12 fired twice; a difference is put down to
   Robolectric only when step 5 shows the provider's library changed at I7, otherwise it is "since the start"); `git -c core.autocrlf=false diff --no-index -- $E/I0-probe.txt $E/I7-probe.txt`
   lines into the log (provider version, default-enabled suites before and after; AC-12 (d)'s "both lists"); a
   difference with every test passing is classified and reported (row D96).
9. CK(7) with: `git diff --stat HEAD -- app/src/test/resources/robolectric.properties` empty (AC-12 (g)).
   **Rows:** D68 to D74, D27 to D53 (F5 by D69). **Must hold:** gates green with no flags (or exactly the named flags);
   both modes offered; guards pass; TLS classes and U-066's exact-list tests unchanged and passing.
10. Log entry; CM(7).

### I8 to I11 — Mockito, Truth, GreenMail, auto-service (AC-13), one commit each

For k = 8, 9, 10, 11 in that order: apply E<k>; VMP(k), G(k), EV-T(k), EV-B(k), CMP(k), CMX(k), CK(k); log entry; CM(k).
- **I8:** `I8-checks.txt` adds the resolved `net.bytebuddy:byte-buddy` version from `I8-vm-added.txt` (1.17.7 expected,
  L13), the supplement's Q-9 item in the log as a stated fact (Byte Buddy's release notes, version 1.17.5 of 30 March
  2025: ASM updated to 9.8 to support Java 25, `https://github.com/raphw/byte-buddy/blob/master/release-notes.md`,
  fetched 2026-11-21; the Mockito 5.24.0 entry is silent on Java 25), and `grep -c "Mockito is currently self-attaching\|A Java agent has been loaded dynamically" $WORK/logs/I8-gates.log`
  recorded as JEP 451 debt with nothing changed (D7). **Row:** D76.
- **I9:** the line keeps its double quotes. **I10:** `BackupImapStoreDelegateIntegrationTest` cases `PASS` (row D77).
  **I11:** `testAnnotationProcessor` compiles (row D78).
**Must hold (each):** gates green; one component changed; all CMP cells `=`.

### I12 — JaCoCo 0.8.16 (AC-14; D8)

1. Apply **E12**. VMP(12), G(12), EV-T(12), EV-B(12), CMP(12) with `<p>` = I11, CMX(12), CK(12).
2. Checks appended: `python -I -c "import json, sys; a, b = (json.load(open(p)) for p in sys.argv[1:3]); print('class-counts-equal', {k: v['classes'] for k, v in a.items()} == {k: v['classes'] for k, v in b.items()})" $E/I11-jacoco-inventory.json $E/I12-jacoco-inventory.json`
   → `class-counts-equal True` (the inventory is the per-package class count; covered lines are compared separately,
   because `activity`'s alternate, 2.6); `cut -d' ' -f1 $E/I11-jacoco-classes.txt > $WORK/c11.txt; cut -d' ' -f1 $E/I12-jacoco-classes.txt > $WORK/c12.txt; git -c core.autocrlf=false diff --no-index --quiet -- $WORK/c11.txt $WORK/c12.txt; echo "class-names-equal-exit=$?"`
   → `0`; `I12-coverage.txt` against `I11-coverage.txt` per package (ratio and spare, stated in the log, `worker` and
   `compat` named); `grep -c "Unsupported class file major version" $WORK/logs/I12-gates.log` → `0`. A package whose
   `t` changed while the inventory is equal (a JaCoCo Kotlin filter, R19) is recorded with the per-class lines of
   `I11-`/`I12-jacoco-classes.txt` and Q-11's change history (which lists no filter change for 0.8.16); it stops only
   if a package goes `BELOW` (D38) or the inventory differs (D79).
3. **L(12)** → `$E/I12-lint.txt`, `$E/I12-lint-ids.txt`; new rule IDs against I0 named (AC-18 (e));
   `lintnew $E/I12-lint-ids.txt $E/I12-lint.txt` (4.0) judged by D113.
   **Rows:** D79 to D81, D113. **Must hold:** inventory equal to I11; every package at or above its floor.
4. Log entry; CM(12).

### I13 — CI workflow (AC-15; IC-3)

1. Pre: Q-10 present in `$SUPP` (row D83). Apply **E13.1** to **E13.5**.
2. CK(13) with `git diff -U0 HEAD -- .github/workflows/ci.yml | grep '^@@'` → the six hunks of L11 and
   `git diff --numstat HEAD -- .github/workflows/ci.yml` → `8	7`.
3. **CIP, step 1**: `./gradlew --console=plain --warning-mode all test lint jacocoTestReport assembleRelease --continue > $WORK/logs/I13-ci-parity.log 2>&1; echo "exit=$?" >> …`
   → expected `exit=1` with only lint tasks failed (`> Task :app:lintDebug FAILED`); sanitised with **G** plus
   `'Lint found'` into `$E/I13-ci-parity.txt` and with **WR** into `$E/I13-warnings.txt`; the lint rule IDs from the
   report into `$E/I13-lint-ids.txt` (the follow-up is S3, D17; the step is not removed from the workflow);
   `lintnew $E/I13-lint-ids.txt $E/I13-ci-parity.txt` judged by D113. `I13-warnings.txt` holds Gradle's and the plugins'
   messages only: this run carries `--warning-mode all` and I13 raises no component, so nothing about compiler warnings is read
   from it (Amendment A7).
4. **CIP, step 2**: `./gradlew --console=plain :app:jacocoTestCoverageVerification > $WORK/logs/I13-ci-coverage.log 2>&1; echo "exit=$?" >> …`
   → `exit=0`; `$E/I13-ci-coverage.txt`.
5. **YAML parse** into `$E/I13-yaml.txt`:
   `python -I -c "import sys, yaml; d = yaml.safe_load(open(sys.argv[1], encoding='utf-8')); j = d['jobs']['build']; print('parser: PyYAML', yaml.__version__); print('top-level keys:', sorted(map(str, d))); print('runs-on:', j['runs-on']); print('uses:', [s['uses'] for s in j['steps'] if 'uses' in s]); print('run:', [s['run'].strip() for s in j['steps'] if 'run' in s]); print('steps:', len(j['steps']))" .github/workflows/ci.yml`
   → `parser: PyYAML 6.0.2`; `top-level keys: ['True', 'jobs', 'name']` (`on:` read as YAML 1.1 boolean); `runs-on:
   ubuntu-22.04`; `uses: ['actions/checkout@v7', 'actions/setup-java@v6', 'actions/cache@v6', 'actions/cache@v6']`;
   `run:` the `sdkmanager` line and the two `./gradlew` commands unchanged; `steps: 7` (derived on the simulated file, L11).
6. Log: the AGP minimum Build Tools value relied on (36.0.0) with the AGP release-notes URL and Q-4's quotation
   (AC-15 (c), REQ-015 AC-16); A18 from Q-10 (AC-15 (d)); "what IC-3 proves and does not" (story IC-3).
   **Rows:** D82 to D85. **Must hold:** YAML parses; the three commands and the triggers unchanged; the parity run
   reaches every step.
7. CM(13).

### I14 — Documentation, final gates and hand-off (AC-16, AC-18 to AC-24, IC-1, IC-2)

**Order (Amendment A9): steps 1 to 9 first, committed as I14; the complete pass last, committed as I14b.** Steps 1 to 9 need no network and no
waiting time. "I14 step 0" in other sections means the complete pass, now step 0 of **I14b** below. If ruling A9-R1 is not given, everything
stays one commit: the same order, with CM(14) after I14b's last step and both file lists together.

**Before step 1:** 4.R with `lastrun` (expected `I13-ci-coverage.log`), the twelve tool blobs, `base I12`, and
`grep -c '^### T-.* APPLYING' $E/tls-injection-log.md; grep -c '^- restored:' $E/tls-injection-log.md` → `6`, `6`. Then write `final_check.py` into `$TL/`
(blob as in 4.0). The log's last line says "Next: I14 step 0"; A9 changes that to step 1, which is not D90.

1. Apply **E14.1** to **E14.15**. CK(14) with the numstat `9	9` (`build.gradle`), `8	8` (`app/build.gradle`), `3	3`
   (`code-location.md`), and `git diff -U0 HEAD -- build.gradle app/build.gradle | grep -E '^[-+]' | grep -vE '^(\+\+\+|---) ' | grep -vc '//'`
   → `0` (every changed line is a comment line or keeps its code and changes only its trailing comment; derived on the
   simulated I14 files: the 34 changed lines all contain `//`).
2. **G(14)**, EV-T(14), EV-B(14), CMP(14) (`<p>` = I12: I13 made no gate run), CMX(14) without its `kwarn` line (no writer pass has run
   yet; I14b makes it), VER(`I14-gradle-version`) → `$E/I14-gradle-version.txt`. **Expected (Amendment A9):**
   a. **Against I12, which decides:** every `vs I12` line `exit=0`; only `jacoco-inventory.json` and `jacoco-classes.txt` may differ, and only in
      `activity`'s covered lines. `cov-diff-exit=0`; `inventory-exit=0` with `new 0, gone 0` (an "accepted" line is a stop here, O-50); `bound-exit=0`:
      `activity` at 188 or more (ruling 142), **not** equal to I0's 198.
   b. **Against I0, recorded:** the same lines differ as at I12, which the next command shows. They are `merged-debug.xml` and `merged-release.xml` (bytes
      only; the text is equal), `seeds-core`, `usage-core`, both `apk-entries`, `jacoco-inventory.json` and `jacoco-classes.txt`, all accepted at I3 to I12.
      `for i in I12 I14; do grep -E ' vs I0 exit=' $E/$i-compare.txt > $WORK/$i-vs0.txt; done; git -c core.autocrlf=false diff --no-index --quiet -- $WORK/I12-vs0.txt $WORK/I14-vs0.txt; echo "vs-I0-as-at-I12-exit=$?"` → `0`.
   c. **The class inventory against I0** (AC-20 (d), rulings 140 and 154): `python -I -X utf8 $TL/final_check.py inventory $E I14 >> $E/I14-checks.txt` → 20 lines
      `ACCEPTED ruling-…` (5 of ruling 140, 15 of ruling 154), `classes 432 -> 452, with a line counter 331 -> 331`, `final-inventory-exit=0`. Else D118.
   d. **Mockito's warning (JEP 451)**, right after G(14), while `$R` is its output:
      `python -I -X utf8 $TL/final_check.py mockito $R $WORK/i7-wp-xml >> $E/I14-checks.txt` → `xml-files=94`, `control=4`, `final-mockito-exit=0`. The number of
      files with the warning is recorded (4 so far), not required. **A 0 counts only beside a control above 0:** the control folder holds a real
      run with the text (the first attempt at I7). `BLIND` stops the check, not the increment: state "not checked".
3. **DEP(14)** → `$E/I14-deps-releaseRuntime.txt`, `$E/I14-deps-releaseRuntime-tree.txt`, `$E/I14-deps-debugUnitTestRuntime.txt`;
   IC-1: `MULTI 0` in both summaries; each S2 coordinate resolves at one version (`kotlin-stdlib:2.4.21`,
   `hilt-android:2.60.1`, `hilt-work:1.4.0` in release; `robolectric:4.18.1`, `mockito-core:5.24.0`, `truth:1.4.5`,
   `greenmail-junit4:2.1.15`, `hilt-android-testing:2.60.1` in the test file); S4-owned lines equal I0 (AC-17 (e)).
   **Expected (A9):** both release files equal I7's (I6's for the tree): I8 to I12 changed nothing in the app. Against I0 they differ by
   `kotlin-stdlib`, `kotlin-stdlib-common`, `com.google.dagger:*`, `androidx.hilt:*` and the quotes around `:k9mail-vendored` (Gradle's notation).
   The test file against I7's: Mockito, Byte Buddy, Truth, GreenMail and its closure.
4. **End proof** (AC-17 (h)): `git show $START:gradle/verification-metadata.xml > $WORK/vm-start.xml; python -I -X utf8 $TL/vm_proof.py $WORK/vm-start.xml gradle/verification-metadata.xml $E/I14-vm-added.txt > $WORK/logs/I14-vm-proof.log; echo "proof-exit=$?" >> …`
   with VMP step 3's four counts appended → `$E/I14-vm-proof.txt`: unchanged configuration, 0 removed, added above 0, `trust=3`,
   `also-trust=0` (the same as at `<start>`). Here `components=993 artifacts=1814`, I12's file; I14b repeats the proof on its own result.
5. **Sweep** (AC-16 (c)) into `$E/I14-sweep.txt`: the I0 step 4 sweep command. Expected after I14: only
   `CHANGES:141`, `gradle.properties:15`, `metadata/f-droid/com.zegoggles.smssync.txt:32`, `:33`, `:34`,
   `DefaultTrustedSocketFactoryJdkProviderTest.java:60` (L11) and **`OldVersionTestTlsProvider.java:34`** (I7a's helper says which Robolectric
   had the older provider: history, true, and its blob is fixed by AC-23's reading), each dispositioned in the log; also the AC-22 (b)
   pre-release grep (L10's four lines), the `SNAPSHOT` grep (`exit=1`) and the IC-2 `org.gradle.java.home` grep
   (`exit=1`). **AC-22 (a)** (the 2.1 table equals the build files):
   `grep -cE "gradle-9\.9\.2-bin|gradle:9\.5\.2|kotlin-gradle-plugin:2\.4\.21|kotlin-stdlib:2\.4\.21|ksp\.gradle\.plugin:2\.3\.14|hilt-android-gradle-plugin:2\.60\.1|hilt-android:2\.60\.1|hilt-compiler:2\.60\.1|hilt-android-testing:2\.60\.1|hilt-work:1\.4\.0|hilt-compiler:1\.4\.0|toolVersion = \"0\.8\.16\"|junit:4\.13\.2|robolectric:4\.18\.1|mockito-core:5\.24\.0|truth:1\.4\.5|greenmail-junit4:2\.1\.15|auto-service:1\.1\.1|checkout@v7|setup-java@v6|cache@v6|build-tools;36\.0\.0" gradle/wrapper/gradle-wrapper.properties build.gradle app/build.gradle .github/workflows/ci.yml`
   → `1`, `4`, `14`, `5` (24 lines; derived on the simulated I14 files, L11), with no `buildToolsVersion` line in
   `app/build.gradle` (`grep -c buildToolsVersion` → `0`).
6. **Counts** (AC-19): `git grep --untracked -h "@Test" -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"`
   (the working tree before the I14 commit; the log says so) → `C0`; `I14-junit-totals.txt` against `I0-junit-totals.txt`
   (tests, failures 0, errors 0, skipped equal, row D48); the Gradle total equals `C0`.
7. **Final checks** (one call into `$E/I14-final-checks.txt`; scoped to this story while the orchestrator commits documents):
   ```bash
   git log --format='%h %s' $START..HEAD                                             # every commit since START, recorded
   git log --reverse --format='%s' --grep='^U-071 S2-' $START..HEAD                  # this story's, in order (AC-24)
   git log --format='%h %s' --invert-grep --grep='^U-071 S2-' $START..HEAD -- app k9mail-vendored build.gradle settings.gradle gradle gradle.properties gradlew gradlew.bat .github/workflows sdlc/artifacts/engagement/code-location.md; echo "foreign-code-end"
   { git log --format= --name-only --grep='^U-071 S2-' $START..HEAD; git diff --name-only HEAD -- app k9mail-vendored build.gradle settings.gradle gradle gradle.properties gradlew gradlew.bat .github sdlc/artifacts/engagement/code-location.md $W; } | LC_ALL=C sort -u
   git log --format=%h --grep='^U-071 S2-' $START..HEAD -- gradle/gradle-daemon-jvm.properties settings.gradle gradle.properties k9mail-vendored app/lint.xml app/lint-baseline.xml app/proguard-rules.pro app/src/main/AndroidManifest.xml app/src/test; echo "forbidden-paths-end"
   git diff --stat $START -- app/src/main; echo "main-diff-end"
   git diff $START -- app/build.gradle | grep -E '^[-+] *(minimum|limit|value|includes|excludes)'; echo "floor-lines-end"
   grep -n "compileSdkVersion\|minSdkVersion\|targetSdkVersion\|versionCode" app/build.gradle
   git diff $START -- app/build.gradle | grep -E "^[-+] +(implementation|testImplementation|ksp|kspTest|testAnnotationProcessor) '(org\.jetbrains\.kotlinx|androidx\.(lifecycle|annotation|preference|core|security|work))"; echo "runtime-libs-end"
   ```
   Expected: (i) recorded; (ii) **14** subjects of 4.9 in order, I1 to I13 with I7a before I7 (this step runs before I14's own commit; the
   hand-off list after it shows 15, and 16 with I14b; fix commits interleaved, recorded); (iii) nothing
   before `foreign-code-end` (except U-072's commits under N-6, listed); (iv) a list inside AC-23's allowed set
   (`gradle/wrapper/gradle-wrapper.properties`, `gradle/wrapper/gradle-wrapper.jar`, `gradlew`, `gradlew.bat`,
   `build.gradle`, `app/build.gradle`, `gradle/verification-metadata.xml`, `.github/workflows/ci.yml`,
   `sdlc/artifacts/engagement/code-location.md`, files under `$W`, I7a's six test files, and forced pre-specified edits only); (v) I7a's
   commit id and nothing else before `forbidden-paths-end` (AC-23 as read in A8.6; the six blobs equal A8.3's); (vi) nothing before `main-diff-end` (or only pre-specified forced edits); (vii) nothing
   before `floor-lines-end`; (viii) `35`, `24`, `35`, `1602` (A13 names may differ only under D56); (ix) nothing before
   `runtime-libs-end` (AC-22 (d)). **Row:** D89.
8. **Records**: complete `$E/compatibility-record.md` (gap symptoms column; "fallback: not triggered" with
   `I<k>-warnings.txt` and, from I6 on, `I<k>-kotlin-warnings.txt` as evidence, or each fallback with its flag); the log's Contract Adherence, Capabilities
   Inventory (the `gradlew` block, the daemon criteria, `-Werror`, R8 posture, JaCoCo floors and guard, verification
   configuration: each kept) and "Runtime claims" (none: no device run by the developer); IC-5 named as the
   orchestrator's (10.2) and IC-6 recorded "not reached (not run: the product owner decided not to open a pull request yet)" with 10.3's text.
   **The texts of A9.4** go into the record (symptom column, closing statement) and into the log (final lists: debts, lint, CI, TLS, open points).
   Then the hygiene scan of every evidence file of the story, **in batches** (one call with some 500 names is refused by Windows, "Argument list too
   long", and its empty output would look clean):
   ```bash
   ls $W/implementation-log.md $E/*.txt $E/*.json $E/*.xml $E/*.md $M/*.txt > $WORK/I14-scan-files.txt
   xargs -n 100 python -I -X utf8 $TL/scan.py < $WORK/I14-scan-files.txt > $WORK/logs/I14-scan.log; echo "scan-exit=$?"
   echo "files=$(wc -l < $WORK/I14-scan-files.txt) ok=$(grep -c '^OK ' $WORK/logs/I14-scan.log) other=$(grep -vc '^OK ' $WORK/logs/I14-scan.log)"
   ```
   → `scan-exit=0`, `files` and `ok` equal and above 518 (the count at I13), `other=0`; sanitised to `$E/I14-scan.txt`. Else D88.
9. CM(14). The hand-off message (not the log) carries `git log --reverse --format='%h %s' --grep='^U-071 S2-' $START..HEAD`
   and `git rev-parse HEAD`.

#### I14b — the complete pass (step 0 of the earlier text; ruling 136, Amendments A6 and A9; AC-17 (b), (f), (h))

On the clean tree of the I14-fix commit (Amendment A10; it is made first), after 4.R.
**Ruling 138:** the complete pass is started only when the orchestrator's brief for that session says so in words. A session
whose brief does not name it never runs a Gradle command with `--refresh-dependencies`, whatever the guards print; it ends
before this step (D114).
a. Quote the brief's sentence in the story's log, on a line of its own: `- wpf-brief <today, UTC, YYYY-MM-DD> "<sentence>"`.
   Then `wpfgo` → `quiet-ok …` and `wpf=yes` (last contact `2026-12-23T03:08:35Z`, so **not before 2026-12-23T15:08:35Z**).
   Anything else (`quiet-NOT-YET`, `quiet-NO-TIME`, `quiet-FUTURE`, `wpf=no`): cancel the brief line with
   `printf '\n- wpf-void %s\n' "$(date -u +%Y-%m-%dT%H:%M:%SZ)" >> "$W/implementation-log.md"` and stop; the session ends (D114).
   Step c checks the same again in the command itself; if it refuses there, the same line is written.
b. `git show HEAD:gradle/verification-metadata.xml > $WORK/vm-I14-old.xml`; `cold_meta.py` with `$START`'s file as the older one
   (`git show $START:gradle/verification-metadata.xml > $WORK/vm-start.xml`), into `$E/I14-cold-meta.txt` under a line `before`. Expected: the two
   `MISSING` lines of `I12-cold-meta.txt`, `components=993`, `missing=2`, `new-components=185 unread-new=0`.
c. VMP step 1; **WPF**; `net`; the expected result is WP's (`exit=1`, only `:app:lintDebug`). `$E/I14-final-writer.txt`. This one pass runs, from `clean`, the
   tasks of both Gradle commands of the CI workflow (`test`, `lint`, `jacocoTestReport`, `assembleRelease`, `:app:jacocoTestCoverageVerification`), so no further run
   is needed for them. `lintnew` on its report, as at I12, judged by D113.
d. VMP step 3 into `$E/I14-final-vm-proof.txt` and `$E/I14-final-vm-added.txt`, and
   `python -I -X utf8 $TL/final_check.py added $WORK/vm-I14-old.xml gradle/verification-metadata.xml`, appended to the proof file. **Expected exactly:**
   `added entries: 2`, `added components: 2`, `group com.google.guava: 2` (`guava-parent` 33.6.0-jre, brought by I4, and 33.7.2-jre, brought by I7, each its `.pom`),
   `proof-exit=0`, numstat `10	0`, `components=995 artifacts=1816 trust=3 also-trust=0`, two lines `KNOWN-GAP`, `final-added-exit=0`.
   **Other results:** (1) further `.pom` or `.module` entries (`ATTRIBUTE` lines): allowed, go to e; the pass sees more than `cold_meta.py`. (2) **A zero,
   or one gap left: stop (D119).** Both files are known to be missing, so the pass did not read what a cold cache reads; ruling 152 does not
   cover it. (3) A `.jar`, `.aar`, `.klib` or `.exe` entry, a changed checksum or a lost entry: stop (D119, D103).
e. **Attribution:** every added entry in the log with the increment whose component brought it, "found by the final pass".
   The component that names the file is in the `before` lines and in the `I<k>-cold-meta.txt` files; the increment is the
   one whose `I<k>-vm-added.txt` lists that component. An entry that no increment explains is reported before the commit.
f. `cold_meta.py` again, appended under a line `after` → `missing=0` (row D112).
g. **ENF(14)** → `$E/I14-final-enforced.txt`, `exit=0`; then the full gate **G(14b)** with the final file (AC-17 (f)), EV-T with the prefix `I14b`:
   `exit=0`, 881 tests, 0 failures, 2 skipped; case list and totals equal I14's; `bound-exit=0`; `cov-diff` against I14 with exit 0. No EV-B: only the verification file changed.
   `sha256sum app/build/outputs/apk/debug/app-debug.apk` beside I14's value from `I14-apk.txt`, recorded, into `$E/I14b-checks.txt`.
h. **Compiler warnings:** the `kwarn` line of CMX with k = 14 on `$WORK/logs/I14-final-writer.log` against `I12-writer.log` → `$E/I14-kotlin-warnings.txt`, `kwarn-exit=0`, no
   `NEW-WARNING`; and `grep -c 'coroutineContext' $E/I14-kotlin-warnings.txt` → `0`, believed only beside `kotlin-warnings=` above 0 (31 at I12; O-52, D61).
i. Step 4's end proof again on the final file → `$E/I14b-vm-proof.txt`, `$E/I14b-vm-added.txt`; step 7's command again → `$E/I14b-final-checks.txt`, now with **16** subjects, in (iv) eight test files, in (v) two commit ids (A11.4), and in (vii) the four
   lines of A10.4 instead of none;
   step 8's scan again → `$E/I14b-scan.txt`. Log entry; CM(14b).

**If the pass is refused, cut off or not allowed (D110, D114): the session ends and no second pass is made.** `rs gradle/verification-metadata.xml`; the log
keeps `wpf-started`, `wpf-ended` and `last-contact`. I14 and I14-fix are committed and complete by then. **Finished without the pass:** AC-16, AC-18 to AC-24 and IC-1 to IC-3, on
this machine's warm cache, and AC-17 except one point. **Open:** AC-17 (b) as the A6 note reads it (the one complete pass), and with it the proof for a cold
cache (R25): the two `.pom` files stay missing, and a build on a cold cache stops at them. The story then closes only as D114 says. If the orchestrator closes
it without the pass, h has no log and is left out with the ruling quoted: the sources and tool versions are I12's, whose 31 warnings stand (O-51).

### 4.M Mutation protocol and table (I5 step 5; write-ahead; restore proven by hash)

`$E/mutation-log.md` header: the title; "Protocol: U-071 plan 4.M, the U-067 plan I6 form (write-ahead entry with clock
time, one Edit, one targeted run, restore by copying the pristine file, hash, diff-hash and porcelain check, `restored`
line). Repository-relative paths."; `START`; `BW_BLOB` and `RW_BLOB` = `git hash-object $BW $RW` at I5 step 5 (equal to
`git rev-parse HEAD:$BW HEAD:$RW` unless a Risk 9 edit is in the tree; then `git hash-object -w` stores them);
`PROD_DIFF` = `git diff HEAD -- app/src/main k9mail-vendored | git hash-object --stdin` (the empty-input blob
`e69de29bb2d1d6434b8b29ae775ad8c2e48c5391` when no forced edit exists); the NEW3 case list at I5 from `I5-cases.txt`,
split into **U-067's 31 originals** (the names of U-067's mutation log and test table) and **later cases** (added by
U-074, ten expected; I0 step 13). Recovery note: "If a session is lost while an entry says `APPLYING` and has no `restored`
line, nothing else runs until the file's `git hash-object` has been compared with `BW_BLOB` or `RW_BLOB` and, if it
differs, the file has been restored from `$WORK/pristine/`; if that copy is lost, `git cat-file --filters --path=<path> <BW_BLOB|RW_BLOB> > <path>`
(writes the working-tree CRLF form). `git checkout` is never used."

**Clean check** (before and after each entry): `git hash-object $BW $RW` equal to `BW_BLOB`, `RW_BLOB`;
`git diff HEAD -- app/src/main k9mail-vendored | git hash-object --stdin` equal to `PROD_DIFF`;
`git status --porcelain -- app/src/main` empty (or exactly the forced-edit files).

**Each entry, one at a time:** (1) clean check; `cp $BW $RW "$WORK/pristine/"` once; (2) write-ahead `### <id> APPLYING <timestamp>`
with file, hash before, edit, class set, expected; (3) one Edit (Read the lines first; copy `old_string` from the Read);
(4) TR(`<id>`, the three NEW3 classes), then `python -I -X utf8 $T/sanitize.py $WORK/logs/<id>.log $M/<id>-run.txt --grep '<G>'`,
`python -I -X utf8 $T/junit_cases.py $R BackupWorkerLoopCancellationTest RestoreWorkerIntegrationTest RestoreWorkerCheckpointTest > $WORK/logs/<id>-cases.log`
→ sanitised `$M/<id>-cases.txt`, and `grep -o 'message="[^"]*"' $R/TEST-*.xml > $WORK/logs/<id>-msg.log` → sanitised
`$M/<id>-message.txt`; (5) `cp "$WORK/pristine/<file>" <path>` at once, whatever the result; (6) clean check, then
append the list lines `- run_exit: …`, `- cases: …`, `- failed: …`, `- passed: …`, `- expected: matches | does not match`,
`- verdict: …` and `- restored: <timestamp> hash-ok diff-hash-ok porcelain-ok` (the U-067 log's form; 4.R counts the
`### M-… APPLYING` headings against the `- restored:` lines). No gate, review or commit runs while an entry lacks `restored`.
A mutation run is made again (after a lost session, or under ruling 118: class-level failures with only the Robolectric
lock-file message, once, as its own entry) only through `again $WORK/logs/<id>.log` (4.0, A6 correction).

| Id | File | Exact edit (`old_string` → `new_string`) | Must fail (U-067's originals) | Must pass |
|----|------|------------------------------------------|-------------------------------|-----------|
| M-1a | `$BW` | `                currentCoroutineContext().ensureActive()` → `                coroutineContext.ensureActive()` (old binding) | `backupCursors_cancelledAfterSecondAppend_stopsAtNextPass` ("expected 2 but was 4") | the other 30 originals |
| M-1b | `$BW` | same `old_string` → `                if (false) currentCoroutineContext().ensureActive()` | the same test | the other 30 |
| M-2a | `$RW` | the three lines `                    currentCoroutineContext().ensureActive()` / (blank) / `                    val item = msgs[currentRestoredItem]` → the same with `coroutineContext.ensureActive()` | `doWork_imapRestore_cancelledDuringSecondImport_stopsAtNextPass` ("expected 2 but was 4") | the other 30 |
| M-2b | `$RW` | the same three lines → the same with `if (false) currentCoroutineContext().ensureActive()` | the same test | the other 30 |
| M-3a | `$RW` | the three lines with `                    val values = items[currentRestoredItem]` → with `coroutineContext.ensureActive()` | `executeRestoreWithValues_cancelledAfterThirdInsert_stopsAtNextPass` ("expected 3 but was 5") and `executeRestoreWithValues_cancelledBeforeFirstPass_insertsNothing` ("expected 0 but was 5") | the other 29 |
| M-3b | `$RW` | the same three lines → with `if (false) currentCoroutineContext().ensureActive()` | the same two | the other 29 |

Later cases (U-074's ten, I0 step 13) in the three classes: each outcome recorded; a failure is expected and accepted only
under a mutation of the loop the case drives (`backupCursors_*` ↔ M-1x, `doWork_imapRestore_*` ↔ M-2x,
`executeRestoreWithValues_*` ↔ M-3x); any other failure is row D64. Order M-1a, M-1b, M-2a, M-2b, M-3a, M-3b; six runs;
a summary table at the end (id, site, failing of the originals, later cases failing, verdict). "Failing the same named
tests as in U-067's `mutation-log.md`" (AC-10 (d)) means: exactly the named originals fail and the other originals pass.

### 4.9 Commits (exact file lists and subjects)

Shorthands (bash brace expansion gives explicit paths; `$W` = `sdlc/artifacts/build/sprints/sprint-025/U-071`):
- **STD(k)** = `$W/evidence/I<k>-{gates.txt,warnings.txt,junit-totals.txt,cases.txt,jacoco-packages.txt,jacoco-inventory.json,jacoco-classes.txt,coverage.txt,ksp-files.txt,merged-debug.xml,merged-release.xml,manifest-debug.txt,manifest-release.txt,kept-names.txt,kept-names-all.txt,configuration.txt,configuration-norm.txt,seeds-core.txt,usage-core.txt,r8.txt,services.txt,backup-descriptor.txt,apk-entries-debug.txt,apk-entries-release.txt,apk.txt,javap.txt,compare.txt,checks.txt}` (28 files; `services.txt` added by Amendment A1)
- **VM(k)** = `$W/evidence/I<k>-{writer.txt,vm-proof.txt,vm-added.txt,enforced.txt}` (4 files); from I4 on also `$W/evidence/I<k>-cold-meta.txt` (5 files, Amendment A6); from I6 on also `$W/evidence/I<k>-kotlin-warnings.txt` (6 files, Amendment A7)
- **I0SET** = `$W/evidence/I0-{start.txt,oldtext.txt,greps.txt,vm-counts.txt,gradle-version.txt,gates.txt,warnings.txt,junit-totals.txt,cases.txt,jacoco-packages.txt,jacoco-inventory.json,jacoco-classes.txt,coverage.txt,ksp-files.txt,merged-debug.xml,merged-release.xml,manifest-debug.txt,manifest-release.txt,kept-names.txt,kept-names-all.txt,configuration.txt,configuration-norm.txt,seeds-core.txt,usage-core.txt,r8.txt,services.txt,backup-descriptor.txt,apk-entries-debug.txt,apk-entries-release.txt,apk.txt,javap.txt,d7.txt,lint.txt,lint-ids.txt,lint-baseline-count.txt,deps-releaseRuntime.txt,deps-releaseRuntime-tree.txt,deps-debugUnitTestRuntime.txt,android-all.txt,probe.txt}` (40 files; `services.txt` added by Amendment A1)
- **TOOLS** = `$W/evidence/tools/{oldtext_check.py,gradlew_block.py,vm_proof.py,deps_resolved.py,cov_floors.py,jacoco_class_lines.py,scan.py,r8_check.py,dist_proof.py,U071ProviderProbeTest.java.txt}` (10 files; `dist_proof.py` added by Amendment A4)
- **LOG** = `$W/implementation-log.md`

| Commit | Subject | Files |
|--------|---------|-------|
| I1 | `U-071 S2-I1: Gradle wrapper 9.9.2 (Windows launcher block re-applied)` | `gradle/wrapper/gradle-wrapper.properties`; `gradle/wrapper/gradle-wrapper.jar`; `gradlew` (staged only if changed: expected unchanged, CM step 4 records it, row D99); `gradlew.bat`; LOG; `$W/evidence/compatibility-record.md`; TOOLS (10); I0SET (40); STD(1) (28); `$W/evidence/I1-{wrapper-run1.txt,gradle-version-run1.txt,wrapper-run2.txt,gradle-version.txt,wrapper.txt,dist-proof.txt}`; the first attempt's `$W/evidence/{I0-probe-attempt1.txt,I1-wrapper-run1-attempt1.txt,I1-gradle-version-run1-attempt1.txt}` (Amendment A4). 93 files listed, 92 staged if `gradlew` is unchanged; plus `gradle/verification-metadata.xml` and VM(1) only if row D25 fired |
| I2 | `U-071 S2-I2: KSP 2.3.14` | `build.gradle`; `gradle/verification-metadata.xml`; LOG; STD(2); VM(2); `$W/evidence/I2-uptodate.txt` — **no commit** under row D54 |
| I3 | `U-071 S2-I3: Android Gradle Plugin 9.5.2` | `build.gradle`; `gradle/verification-metadata.xml`; LOG; STD(3) (28); VM(3) (4); `$W/evidence/I3-{lint.txt,lint-ids.txt}`; Amendment A5: `$W/evidence/tools/r8_check.py`, `$W/evidence/I3-{seeds-listed.txt,unit-test-manifest.txt,compare-attempt1.txt}` (41 files); plus `$W/evidence/I2-moved.txt` under D54; plus `app/build.gradle` under D55 or D56 |
| I4 | `U-071 S2-I4: Hilt 2.60.1 (plugin, runtime, compiler, testing)` | `build.gradle`; `app/build.gradle`; `gradle/verification-metadata.xml`; `$W/evidence/tools/cold_meta.py` (Amendment A6); LOG; STD(4); VM(4); `$W/evidence/I4-{kotlinc.txt,kotlinc-summary.txt,deps-releaseRuntime.txt,deps-releaseRuntime-tree.txt}` |
| I5 | `U-071 S2-I5: Kotlin 2.4.21 (plugin and stdlib)` (under D54: `U-071 S2-I5: Kotlin 2.4.21 and KSP 2.3.14 (KSP moved from I2)`) | `build.gradle`; `app/build.gradle`; `gradle/verification-metadata.xml`; LOG; STD(5); VM(5); `$W/evidence/I5-{kotlinc.txt,kotlinc-summary.txt,deps-releaseRuntime.txt,deps-releaseRuntime-tree.txt,uptodate.txt}`; `$W/evidence/mutation-log.md`; `$W/evidence/mutations/{M-1a,M-1b,M-2a,M-2b,M-3a,M-3b}-{run,cases,message}.txt` (18 files); plus the four Risk 9 files under D58 |
| I6 | `U-071 S2-I6: androidx.hilt 1.4.0` | `app/build.gradle`; `gradle/verification-metadata.xml`; `$W/evidence/tools/inv_check.py` (Amendment A7); LOG; STD(6); VM(6); `$W/evidence/I6-{deps-releaseRuntime.txt,deps-releaseRuntime-tree.txt}` |
| I7a | `U-071 S2-I7a: TLS tests independent of the provider's old protocol versions` | Amendment A8.5: the six test files; LOG; eleven `I7a-` evidence files; `$W/evidence/tls-injection-log.md` (19 files) |
| I7 | `U-071 S2-I7: Robolectric 4.18.1` | `app/build.gradle`; `gradle/verification-metadata.xml`; LOG; STD(7); VM(7); `$W/evidence/I7-{d7.txt,monitor.txt,deps-releaseRuntime.txt,deps-debugUnitTestRuntime.txt,android-all.txt,probe.txt}`; Amendment A8: `$W/evidence/I7-{writer,vm-proof,vm-added,cold-meta,probe}-attempt1.txt`, `$W/evidence/tls-injection-log.md`, `$W/evidence/I7-{T-1,T-2,T-3,T-4}-cases.txt` |
| I8 | `U-071 S2-I8: Mockito 5.24.0` | `app/build.gradle`; `gradle/verification-metadata.xml`; LOG; STD(8); VM(8) |
| I9 | `U-071 S2-I9: Truth 1.4.5` | `app/build.gradle`; `gradle/verification-metadata.xml`; LOG; STD(9); VM(9) |
| I10 | `U-071 S2-I10: GreenMail 2.1.15` | `app/build.gradle`; `gradle/verification-metadata.xml`; LOG; STD(10); VM(10) |
| I11 | `U-071 S2-I11: auto-service 1.1.1` | `app/build.gradle`; `gradle/verification-metadata.xml`; LOG; STD(11); VM(11) |
| I12 | `U-071 S2-I12: JaCoCo 0.8.16` | `app/build.gradle`; `gradle/verification-metadata.xml`; LOG; STD(12); VM(12); `$W/evidence/I12-{lint.txt,lint-ids.txt}` |
| I13 | `U-071 S2-I13: CI workflow on checkout v7, setup-java v6, cache v6` | `.github/workflows/ci.yml`; LOG; `$W/evidence/I13-{checks.txt,ci-parity.txt,ci-coverage.txt,warnings.txt,lint-ids.txt,yaml.txt}` |
| I14 | `U-071 S2-I14: version comments and code-location for the new toolchain` | `build.gradle`; `app/build.gradle`; `sdlc/artifacts/engagement/code-location.md`; LOG; `$W/evidence/compatibility-record.md`; STD(14); `$W/evidence/I14-{gradle-version.txt,deps-releaseRuntime.txt,deps-releaseRuntime-tree.txt,deps-debugUnitTestRuntime.txt,vm-proof.txt,vm-added.txt,sweep.txt,final-checks.txt,scan.txt}`; `$W/evidence/tools/final_check.py` (Amendment A9) (43 files) |
| I14-fix | `U-071 S2-I14 fix: coverage notes and test comments state what is true on the new toolchain` | Amendment A11: `app/build.gradle`; the six test files of A11.1; LOG; `$W/evidence/tools/comments_only.py`; `$W/evidence/I14-fix-{checks.txt,extracts.txt,gates.txt,warnings.txt,junit-totals.txt,cases.txt,jacoco-packages.txt,jacoco-inventory.json,jacoco-classes.txt,coverage.txt}` (19 files) |
| I14b | `U-071 S2-I14b: complete dependency verification pass` | Amendment A9: `gradle/verification-metadata.xml`; LOG; `$W/evidence/I14-{final-writer.txt,final-vm-proof.txt,final-vm-added.txt,final-enforced.txt,cold-meta.txt,kotlin-warnings.txt}`; `$W/evidence/I14b-{gates.txt,warnings.txt,junit-totals.txt,cases.txt,jacoco-packages.txt,jacoco-inventory.json,jacoco-classes.txt,coverage.txt,checks.txt,vm-proof.txt,vm-added.txt,final-checks.txt,scan.txt}` (21 files) |
| fix | `U-071 S2-I<k> fix: <what>` | only the files the fix touches, plus LOG and its evidence (row D91) |

**Writers** (plan-review B-1: every listed file has a step that writes it; checked entry by entry in iteration 2):
- STD: `gates`, `warnings`, `junit-totals`, `cases`, `jacoco-packages`, `jacoco-inventory`, `jacoco-classes`, `coverage`
  by EV-T; `ksp-files`, `merged-*`, `manifest-*`, `kept-names`, `kept-names-all`, `configuration`, `configuration-norm`,
  `seeds-core`, `usage-core`, `r8`, `services` (Amendment A1: `r8_check.py services`, the line after the `I<k>-r8.txt`
  block), `backup-descriptor`, `apk-entries-*`, `apk`, `javap` by EV-B; `compare` by CMP;
  `checks` by CK (plus the increment's appended lines). VM: `writer` (VMP 2), `vm-proof`, `vm-added` (VMP 3),
  `cold-meta` (VMP 4a, from I4 on), `enforced` (VMP 5), `kotlin-warnings` (CMX, from I6 on; for I14 in I14b). I14's `final-*` and `cold-meta`: I14b. `I14b-*`: I14b steps g (EV-T, `checks`) and i.
- I0SET: `start` (I0 1), `oldtext` (I0 3), `greps` (I0 4, plus the merged-manifest line of I0 6), `vm-counts` (I0 5),
  `gradle-version`, EV-T/EV-B files and `d7` (I0 6), `lint`, `lint-ids`, `lint-baseline-count` (I0 7), the three
  `deps-*` (I0 8), `android-all` (I0 9), `probe` (I0 10). TOOLS: I0 2. `compatibility-record.md`, LOG: I0 11 (and every
  increment's log entry).
- I1: the three `-attempt1` files (session A's first part, renamed at the resumption, 4.R); `wrapper-run1` (step 2), `gradle-version-run1`, `dist-proof` (4), `wrapper-run2` (5), `gradle-version` (7), `wrapper` (8).
  I2/I5 `uptodate`: UTD. I2 `moved`: I2 step 3 (D54 only). I3, I12 `lint`, `lint-ids`: their L step. I4, I5 `kotlinc`,
  `kotlinc-summary`: KC step; `deps-*`: DEP step. I5 `mutation-log.md` and `mutations/*`: 4.M. I6 `deps-*`: step 2.
  I7: `d7` (2), `deps-*` (5), `monitor` (6), `android-all` (7), `probe` (8). I13: `checks` (2), `ci-parity`,
  `warnings`, `lint-ids` (3), `ci-coverage` (4), `yaml` (5). I14: STD by steps 1-2, `gradle-version` (2), `deps-*` (3),
  `vm-proof`, `vm-added` (4), `sweep` (5), `final-checks` (7), `scan` (8); `compatibility-record.md` (8).
A listed file that is unchanged against HEAD drops out of the staged comparison and is recorded (CM step 4).
The story file, the sprint plan, `plan.md`, the plan-gate reports, `compiled-pipeline.json`, `$SUPP` and the
checkout's other orchestrator files are never staged by the developer. `.claude/CLAUDE.md` is never edited by the
developer (8, item H-3).

## 5. Tests and Counts

- **Added, deleted, changed:** no test case. I7a (Amendment A8) edits five test files and adds one helper without a case. The probe is copied in and deleted three times (I0 twice, Amendment A4; I7 once) and never committed (4.P). The count at
  every commit equals `C0`; the end count is taken with `--untracked` before the I14 commit, and with the last commit
  in the hand-off (AC-19; REQ-015 AC-13 as amended by CR-016 Amendment 1).
- **Foreign tests:** tests added by U-069, U-070, U-075, U-074 and U-079 (U-080 adds none) land before `<start>` and are inside `C0` (their commit ids
  and counts are recorded under SC-9); a test added by any other commit after `<start>` is listed with its commit id and
  not counted (I14 step 7 (i) and (iii)). None is expected.
- **Totals:** from the build's own JUnit XML (`junit_totals.py`; JUnit XML is on since U-068 I1); after every increment
  equal to I0's (tests, failures 0, errors 0, skipped equal to the start and not above 2); the Gradle total equals `C0`
  (row D48).
- **Case list:** the full `junit_cases.py` list equals I0's at every increment (row D49): no case renamed, lost or
  newly skipped by a toolchain change.
- **Mutation runs:** six at I5 (4.M), each a targeted run of the three NEW3 classes.

## 6. Decision Table

| Row | Situation | Decision |
|-----|-----------|----------|
| D1 | `$SUPP` missing, or lacking an item for any of Q-1 to Q-9 at I0 step 1 (an item in the supplement's ruled form — exact table values and checksums, stated facts for prose — counts; a missing full quotation is not a reason to stop) | Stop before I0 step 3 (no Gradle run); report the missing items. Q-13 to Q-17 missing at I3: not a stop by itself; an I3 difference only they could explain then stops (D44) |
| D2 | A story of SC-1/SC-9 (U-067, U-068, U-069, U-070), U-075 (the BUG-029 fix), U-080, U-074 or U-079 is not `done`, or `c12a2788` is not an ancestor | Stop (SC-1, SC-9; U-074 and the BUG-029 fix edit the files I5 mutates) |
| D3 | An SC-2 check fails (minSdk, merged manifest, `junitXml`, the receiver test, the grep, or a commit other than `6739a619` on the verification file since `$U068_START`, or `vm-since-base-exit` not `0`) | Stop (SC-2; ruling 80) |
| D4 | CR-015 or CR-016 not `implemented` | Stop (SC-3) |
| D5 | Build-file drift since PLAN_HEAD other than `2 2 app/build.gradle` at `:579`/`:586` and `34 0 gradle/verification-metadata.xml` (`6739a619`), a code-location hunk other than `:28`, or an `app/src/main` file changed since PLAN_HEAD that none of U-069, U-070, U-075, U-074 and U-079 names | Stop and report: an edit text or anchor of section 3 or 4.M may have moved; the SA re-derives |
| D6 | `oldtext_check.py` reports `MISMATCH` ("old text not found exactly once"; for example the BUG-029 fix moved or reworded mutation anchor M-1 in `BackupWorker.kt`) | Stop and report with the failing ids; no edit is attempted, and the developer never adapts an anchor: the SA writes a re-anchoring amendment from the start-state text |
| D7 | Porcelain on the story's paths not empty at I0, or a build is in progress (`gstate` shows `build` or `busy`; an idle daemon or a Kotlin daemon alone is recorded, not a stop: ruling 96) | Stop; wait or ask the orchestrator (SC-5). `unknown`: ask before any Gradle run. `jps-failed`: D52 |
| D8 | `C0` cannot be computed, or `@Ignore` lines differ from the two known | Record; stop if a new `@Ignore` appeared (not this story's) |
| D9 | G(0) fails | Stop: the start is not green (not this story's to fix) |
| D10 | Lint at I0 exits 0, or its rule IDs differ from U-068 I6's | Record (lint is recorded, not gated, D17) |
| D11 | Verification counts differ from 808/1468/3/0 | Record; if `vm-since-base-exit` is not `0`, stop (D3) |
| D12 | The probe does not compile or run at I0 (it fired in session A; Amendment A4 corrects the text and repeats the run once) | If the repeated run fails too: record "probe unavailable", delete it (4.P step 5), continue; at I7 the probe is not run and AC-12 (d) rests on the exact-list tests and their failure messages |
| D13 | A supplied item no longer says what the research says | Record it in the supplement's form (table value, checksum or stated fact, with address and date); if a constraint row no longer holds (for example AGP 9.5's minimum Gradle above 9.9.2), stop before I1 (D1a rule 3 / D3) |
| D14 | The supplement reports a newer non-pre-release for a row | Patch: substitute the version token (2.1), re-check that component's constraint rows, record; minor or major: stop before I1 for an SA amendment |
| D15 | W1 exits non-zero | Stop; `rs gradle/wrapper/gradle-wrapper.properties gradle/wrapper/gradle-wrapper.jar gradlew gradlew.bat` → `rs-ok 4` (4.0, Amendment A4); report verbatim |
| D16 | The generated file after a wrapper run still contains the block (`grep -c 'LOCAL ADDITION' gradlew` is not `0`) | Unexpected generator behaviour: E1 is not applied; restore the wrapper files from HEAD (as D15); stop and report |
| D17 | `gradlew_block.py` reports `FAIL` | Stop; restore the wrapper files from HEAD (as D15); report which check failed (N2) |
| D18 | A 9.9.2 run prints "Verification of Gradle distribution failed", or `dist_proof.py` prints a `FAIL` or `STOP` line or `proof-exit` other than 0 (I1 step 4, Amendment A4) | Stop (INT-002): never edit the checksum, delete nothing in the Gradle user home, download nothing by hand; restore the wrapper files as D15; report the lines. A missing archive is normal and is not this row: the wrapper deletes it after unpacking |
| D19 | "Unable to establish loopback connection" after a block re-application | Stop: the block is not effective; report (Risk 8) |
| D20 | The distribution download fails (network) | Retry the VER once, through `again` (4.0, A6 correction); a second failure stops |
| D21 | W2 or any 9.9.2 run fails configuring the build (for example `updateDaemonJvm`) | Stop: a Gradle error outside F1 to F5; SA amendment |
| D22 | The jar SHA-256 is not Q-2 | Stop; do not commit; report |
| D23 | The properties diff has lines beyond `:3`/`:4` | Record each generated line; stop only if `distributionSha256Sum` or `validateDistributionUrl=true` is missing |
| D24 | `gradle/gradle-daemon-jvm.properties` changed | Stop; report (it must not change) |
| D25 | G(1) fails for a missing verification entry | VMP(1) (Scope Concern 3; additions-only conditions as written), then G(1) |
| D26 | G(1) fails otherwise | Stop; report verbatim |
| D27 | The writer pass shows a failed task other than `:app:lintDebug` | Classify by D34 to D37; nothing is committed |
| D28 | The proof shows a changed configuration block, a removed or altered entry, or `trust` ≠ 3 | Stop; restore the file from HEAD; never hand-edit; report (also when the change is only re-serialisation of the configuration block) |
| D29 | The proof shows 0 added entries at a dependency increment | Stop: check that the edit took effect; report |
| D30 | An added component outside the expected groups (a `.pom`- or `.module`-only addition is flagged too, as a metadata-only addition outside the increment: VMP step 4) | Flag in the log with its likely origin (D5 step 5); continue unless D31 applies |
| D31 | A resolved `releaseRuntimeClasspath` version of an S4-owned library changed (I4, I5, I6, I7, I14) | Stop: it would be an S4 change made silently (AC-17 (e)) |
| D32 | ENF fails for a missing entry after the writer pass | Stop: the pass did not cover a configuration; report; the pass is not repeated on a guess |
| D33 | A checksum mismatch on an unchanged artifact | Stop (INT-001: possible tampering); never re-written |
| D34 | A compile error or a javac `-Werror` warning in `:app` main code | Record verbatim; apply only the pre-specified forced edits (D55 to D58); any other call-site fix stops for an SA-supplied exact edit (SC-P4) |
| D35 | An error from KGP, KSP, the Hilt plugin or AGP | Identify the fallback (2.4); stop and report (ruling); resume only on the orchestrator's authorisation |
| D36 | An error outside D34, D35 and every other row | Stop; SA amendment |
| D37 | A test fails at a gate | Record the case and message verbatim; stop; never edit or skip a test (Scope Concern 4); TLS cases go to D72. At I7 the report names Robolectric 4.18.1's "content providers are now installed for lazily created applications" (supplement Q-8) as a candidate cause when an application-context test changes (plan-review O-11) |
| D38 | `jacocoTestCoverageVerification` fails or a package is `BELOW` | Stop; never edit a floor; report with `I<k>-coverage.txt` and the `jacoco-classes` diff; a coverage-restoring test is an SA amendment (AC-20 (c)) |
| D39 | Coverage changed but every package above its floor | **Amendment A5, ruling 131 (decision appendix, Record 37), as corrected on 2026-12-22:** `cov-diff` decides against `<p>`. A covered count that falls, a changed total, a class gone or new (except (3) below), and a covered line that turns uncovered (`LINE-LOST`, also when another line of the same class is gained and the count is equal) or is no longer counted (`LINE-GONE`): stop (D40). A covered count that rises with equal totals: not a stop; the log gets the classes, the lines and what is known of the cause, marked established or inferred. In `activity` falls that together make at most 10 lines are noise (2.6), whatever other classes gain; more is a stop. **Ruling 142 (Amendment A7):** if `activity`'s covered total is more than 10 below I0's (`inv_check.py bound` reads I0's figure from `I0-coverage.txt`: 198, so below 188), the increment stops until the orchestrator decides, however small the last step was. **Exceptions, each written into the log line by line:** (1) D60's one line in `worker`; (2) where 2.9 allows a changed total "explained by" the raised component (I3 to I6, I12), `TOTAL` and `LINE-GONE` entries so explained; (3) **ruling 140 (Amendment A7), I5 and I6 only:** new classes, if each is generated by the compiler (a name ending in `$$inlined$…` and numbers, its outer class in the previous report) and has no line counter, `app/src/main` is unchanged, the compiled Kotlin class set grew by exactly these and lost none, and `cov-diff` shows nothing else that stops. At I6 `inv_check.py inventory` decides; at I5 session C checked it by hand. A new class with a line counter or a new outer class, and a class gone, stay a stop. (2) matters most at I5: a new Kotlin compiler can stop emitting code for a line (U-060 saw that in the root package with Kotlin 2.3), only in `.kt` files. `LINE-LOST` and `FELL` stay a stop there too: the line still has code and no test runs it any more, which a moved line number does not explain by itself; the SA or orchestrator decides with the lines. A rise never changes a floor |
| D40 | Class inventory or a package's `t` changed outside what 2.9 allows | Stop and report. For new classes 2.9 allows at I5 and I6 what D39 (3) accepts, and nothing else (ruling 140). At I12 (AC-14): an inventory change stops (D79); a `t` change with an equal inventory is recorded with the per-class lines and Q-11, and stops only through D38 (R19) |
| D41 | A merged manifest differs from `<p>` as text (`merged-*(text)`, CRLF read as LF; a difference in bytes only is recorded: Amendment A5), a packaged manifest differs, or an invariant count is wrong | Stop and investigate; report (AC-21 (a)). If the invariant line is already not the expected one at I0 (for example the BUG-029 fix changed the `SystemForegroundService` entry before `<start>`), stop at I0: the SA re-derives the expected values from I0 before I1 |
| D42 | R8-1's four-prefix `kept-names.txt` differs from `<p>`; R8-2 `not-identity` above 0; R8-3 `seeds-core.txt` differs from `<p>`; an R8-4 rule `FAIL`; or a `kept-names-all.txt` difference outside the four prefixes not traced to the raised component's allowed section | Stop and report (AC-21 (b); contract-verification B-1); also when `manifest-classes-in-mapping` falls below `<p>`'s. **Ruling 58 (SC-P6):** a `seeds-core.txt vs <p>` difference at I4, I5 or I6 is accepted and recorded when (a) `r8_check.py seeds-diff` prints `MATCH` for every added or removed line — at I4 and I6 the Dagger/Hilt patterns of 2.10 R8-3 (on the simple class name; a class of `com.zegoggles.smssync.` also with its source under a generated root), at I5 only the Kotlin compiler-generated members; (b) each changed line is written into the log with the pattern it matched; (c) R8-1 (four prefixes and the traced rule for the others), R8-2 and R8-4 hold; (d) no line is `FORBIDDEN` (nothing under `com.google.crypto.tink.`, no worker-constructor line, Kotlin's synthetic constructor with `DefaultConstructorMarker` included). A removed (`-`) line of a generated class the raised component no longer generates shows its source through `<p>`'s KSP file list (`--prev-ksp`, plan-review O-21); a class of the Hilt component sources, which that list does not hold, stays `NOT-GENERATED` and stops (stricter than the ruling, accepted). Lines under `androidx.work.`, `androidx.core.app.`, `androidx.profileinstaller.` and `androidx.room.` are never accepted, nor non-`com.zegoggles.smssync.` lines at I5 (contract-verification O-16). Anything else stops. **At I3** a `seeds-core` difference is outside ruling 58: stop and report with the changed lines; the orchestrator decides (plan-review O-16). **I3 condition (Amendment A5; ruling 130, decision appendix, Record 37):** the difference is accepted and recorded when (a) `r8_check.py seeds-listed` exits 0: no line removed; every added line is an abstract method of a class that is a seed and keeps its name in both builds, is present in both mappings under the same short name and in both release dex files with the same flags and no code, and is not in an app or Tink class; (b) `configuration-norm vs I2` ends `ALL EQUAL`, so no rule changed; (c) R8-1 (both name lists), R8-2 and R8-4 hold; (d) each line is in the log with its short name and the rule that keeps its class (A5 table). Any other line stops |
| D43 | The normalised `configuration.txt` (R8-6) differs from `<p>` | **Ruling SC-P1 (Record 19 ruling 48):** accept and record when `kept-names.txt vs <p>` is `exit=0`, R8-2 to R8-4 hold, and every added or removed rule lies in the section 2.10 (R8-5) allows for this increment — `agp-default:proguard-android-optimize.txt` at I3, `lib:hilt-android/proguard.txt` or Dagger's `jar-rules:lib/META-INF/com.android.tools/r8/r8.pro` (changed or added, shown in the resolved `dagger-2.60.1.jar`) at I4, a `jar-rules:` section changed **or added** and shown inside the resolved `kotlin-stdlib-2.4.21.jar` at I5, `lib:hilt-work/proguard.txt` or a section changed or added from a resolved androidx.hilt 1.4.0 artifact at I6 (ruling 48 as restated for plan-review O-14: a section new or changed that comes from the raised component's jar is inside the ruling) — each rule and its source section and jar written into the log. Any other difference (another section, an `aapt` change, a section added or removed that the raised component's jar does not carry, a difference at I1, I2, I7 to I12 or I14) stops. The comparison against I0 then carries the accepted difference forward and is not a new stop |
| D44 | APK entry lists differ (or, at I3, any other CMP difference 2.9 allows only "explained by AGP") | Record; each entry explained by the increment's component (2.9) — at I3 by an entry of Q-13 to Q-17 named in the log, as 2.11 lays out (repackaging renames `META-INF/services/<obfuscated>` entries; D101). At I4 to I6 the same entries can be renamed again when the set of classes changes: explained if `services-pairs` (original names) is equal, a stop if not (A6 correction 2). An unexplained entry stops. Coverage is judged by D39 and D40, seeds by D42, manifests by D41 and R8 rules by D43, not by this row (Amendment A5) |
| D45 | `so` ≠ 0 | Stop |
| D46 | A class-file major other than 61, 61, 52 | Stop (AC-15); record the forcing error if any |
| D47 | The KSP list differs where 2.9 says "=" | Stop and report; at I4 each difference is explained or the story stops |
| D48 | JUnit totals differ from I0, or skipped rises | Stop and report (AC-19) |
| D49 | The case list differs from I0 | Stop and report (a renamed, lost or newly skipped case) |
| D50 | An error-class item in the warnings | Stop; warnings are debt only |
| D51 | `lintVitalRelease` fails `assembleRelease` on the new AGP | Stop: the fix would edit `lint.xml`, the baseline or source; SA amendment |
| D52 | "bash.exe not found", a vanished tool, or a process killed without a visible reason | Stop and report (endpoint security); no workaround, nothing restored from quarantine, no exclusion. The absence of `unzip` and `zipinfo` is ruled (ruling 100) and is not this stop |
| D53 | The harness moves a Gradle run to the background | 4.L: wait for its completion notice; never poll; start nothing else; read `exit=` from the log |
| D54 | At I2, a KSP-originated error that names the Kotlin version, KGP or Kotlin metadata | The pre-specified reorder (AC-7): no I2 commit; E2 moves into I5; recorded, not a fallback. Any other KSP error at I2 is F3 (D35) |
| D55 | At I3, a JaCoCo class root missing or empty after `clean` | `find app/build/intermediates -type d -path '*debug*' -name classes` and the like; update that one `jacocoClassRootPaths` line (3.2); guard unchanged; recorded as a forced change |
| D56 | At I3, AGP rejects the `*SdkVersion` DSL names | Apply the A13 edits for `:app` (3.2), values unchanged; if `:k9mail-vendored` is rejected too, stop (AC-23 forbids its edit) |
| D57 | `receiver` at or below 0.50 at I3 | Stop (AC-8 (d)); report |
| D58 | At I5, a Hilt or KSP error naming `@ApplicationContext` or a qualifier at one of the four Risk 9 sites | Apply the four `@param:` edits (3.2), record the error verbatim as a forced change, re-run from VMP step 1 |
| D59 | At I4, `hiltJavaCompileDebug`, the ASM transform or a Hilt test fails | Hilt-plugin origin → D35; otherwise D36 |
| D60 | `worker` below its configured floor (0.90 after U-069, ruling 47) | D38: stop, never lower the floor, report with the per-class lines. A drop of one covered line that stays within the floor (10/10 to 9/10, or 16/16 to 15/16) is recorded and explained from the per-class lines (a generated class now reporting lines, or a counting change); it is not a stop (L17: one spare line) |
| D61 | F-1 stop rule fails (a NEW3 case fails, `app/src/test` differs, or a `coroutineContext` warning in either worker) | Stop and report before the mutations |
| D62 | A mutation's must-fail test passes | Finding "AC-10 unmet for <id>"; finish the remaining entries; stop before CM(5) and report (I5 stays uncommitted, every mutation restored) |
| D63 | A mutant does not compile | Record "invalid"; restore; stop and report |
| D64 | An original that must pass fails, or a later case fails under a mutation of a loop other than the one I0 step 13's table assigns it (or a case the table marks "none" fails) | Restore; stop and report |
| D65 | At I5, a KGP/KSP error naming a Gradle or AGP API (F2), or Hilt/KSP rejecting Kotlin 2.4 metadata (F4) | D35 |
| D66 | At I6, `ic1_…` fails (androidx.hilt renamed a generated class or method) | Stop; the fix is an SA amendment, never a silent test edit (delegation item 5) |
| D67 | At I6, `WorkManagerSchedulerTest` or a worker test fails | Stop and report (a `HiltWorkerFactory` regression points here) |
| D68 | A14: `@LooperMode(LEGACY)` or `@ConscryptMode(OFF)` no longer compiles | Stop (a test edit would be needed); report; not F5 (not a JDK-flag case) |
| D69 | D7 scan has a hit | Apply E7.3 with exactly the named `--add-opens` (one per distinct `module/package`), re-run G(7) once; if the suite still cannot run on JDK 25, F5 (D35) |
| D70 | The isolation guards (`A1-G1`, `A1-G3`) fail | Stop and report (A14; U-063 deviation 14) |
| D71 | `robolectric.properties` differs | Stop (it is not edited by this story) |
| D72 | A TLS case fails, or U-066's exact-list tests fail | Record both lists (the probe's before/after and Truth's message); never loosen; stop and report so CR-014's applier check is re-confirmed (In-flight work). **After I7a (Amendment A8):** a TLS case that fails at I7 although I7a was green is new behaviour of the version, not one of the causes of A8.1; stop as before. A8.7 has the fall-back order |
| D73 | An `android-all` download fails | First look for a refusal, which Gradle's log may not show: `grep -lE 'code: ?(403\|429\|5[0-9][0-9])\|(403\|429\|5[0-9][0-9]) (for URL\|Too Many)\|Too Many Requests' $R/TEST-*.xml $WORK/logs/<name>.log`. A hit, or a cause that cannot be read, is D110, not a retry (Amendment A6). The first download can come in WP(7), which runs the tests: a failed test there is looked at with this search before D27 and D37. Otherwise: retry once, through `again` (4.0), not within the same minute (a repeat of the run that needed it), record; a second failure stops; never skip a test, never fetch by hand |
| D74 | Any failure caused by compileSdk 35 being too low (an AAR `minCompileSdk` above 35, a missing platform API), here or later | N-6: stop at that increment, record verbatim, report; U-072's S3-I0, S3-I1, S3-I2, S3-I4 run, then this increment re-runs in full from VMP step 1 |
| D75 | A runtime-classpath or test-classpath change at a test-only increment (I8 to I12) | Detector: VMP step 4's added groups (an `androidx.*` group other than the increment's expected closure is the signal) and I14's DEP reports. Release: D31; test: record, explain |
| D76 | At I8, ByteBuddy resolved at a version other than 1.17.7, or Q-9 says Java 25 is unsupported | Record; adapt E14.10's version; unsupported → stop and report |
| D77 | At I10, `BackupImapStoreDelegateIntegrationTest` fails | Stop and report |
| D78 | At I11, a test-compile error from the annotation processor | Stop and report |
| D79 | At I12, the inventory or class names differ from I11 | Stop and report (AC-14) |
| D80 | At I12, a package `BELOW` | D38 |
| D81 | At I12, "Unsupported class file major version" | Stop and report |
| D82 | The YAML parse fails or prints other values | Restore `ci.yml` from HEAD (`rs .github/workflows/ci.yml`) and re-apply E13; a second failure stops |
| D83 | Q-10 missing, or says `ubuntu-22.04` is retired | Missing: wait for it before I13. Retired: record; changing `runs-on` is not pre-specified, stop for an SA amendment |
| D84 | The parity run fails in a step other than lint | Stop and report |
| D85 | The coverage step of the parity run fails | D38 |
| D86 | The index is not clean before `git add` | Stop: someone else staged something |
| D87 | A listed file does not exist | Stop; find the step that did not write it |
| D88 | `scan.py` reports a hit | Fix the evidence (re-sanitise from the raw log); never commit a hit |
| D89 | A final check of I14 step 7 is not as expected | Stop and report (scoped: an orchestrator document commit is recorded, never a reason to stop) |
| D90 | The resume check (4.R) differs from the log | Stop and report, except the documented recoveries |
| D91 | A check fails after a commit because of an earlier, committed increment | A further commit `U-071 S2-I<k> fix: …` with only the fix's files; never amend, reset or rebase |
| D92 | `clean` or `rm -rf $R` fails with "Unable to delete file" or a file in use under `app/build` (a Windows lock, typically a Kotlin compile daemon of the previous KGP) | Record verbatim and the `jps` line; stop and report. Never kill a process, never delete by other means, never retry in a loop |
| D93 | A Gradle run is cut off (its log has no `exit=` line, or the harness reports it terminated rather than backgrounded) | 4.L: `net` on the cut-off log first (A6 correction): a refusal is D110, another fetch error or no log D111. Then stop and report; not repeated in the same session; a later session re-runs that step once from its start (a writer pass from VMP step 1), only through `again` (4.0); a second cut-off of the same step stops for the orchestrator. **A cut-off complete pass (I14 step 0) is D114**, with a `last-contact` line |
| D94 | I0 step 1 finds a cache turned on (`caches-on` or `gradle-opts-caches` above 0) | Record (no path printed); WP then also carries `--no-build-cache --no-configuration-cache`, recorded as the only change to the design's command (the forced refresh is on I14's complete pass alone, Amendment A6); the other runs carry them already. The forced refresh turns neither cache on or off and is on WP only (2.5). A log line "configuration cache cannot be reused due to --write-verification-metadata" (seen on 2026-12-22 with both caches off) is not a sign that a cache is on |
| D95 | A check can pass only with an edit to `AndroidManifest.xml`, `proguard-rules.pro` or a keep rule, or CK shows such a file changed | Stop; nothing edited. The SA reads "CNTR-005, Validation Rules" and the compatibility clauses after them (hint: `:158-165` in v1) and "CNTR-004, Breaking change policy" (hint: `:266` in v3; v4 will move it) and decides whether a change record and a contract version step are needed before any edit (AC-23; contract-verification O-2) |
| D96 | The probe at I7 differs from I0 (`tls_provider`, the provider list or versions, the default-enabled protocols or suites) while every TLS test passes | Classify each difference in the log (provider version change from Robolectric's Conscrypt, suite set change, or protocol change) with both lists; report it in the session hand-off; not a stop (the tests decide, D72); CR-014 Amendment 1's applier check is named for re-confirmation in the hand-off |
| D97 | A DEP run fails (for example on a configuration verification never covered) | Record verbatim; never write metadata for it; stop and report if it is `releaseRuntimeClasspath` or `debugUnitTestRuntimeClasspath` (both are resolved by the writer pass, so a failure there is D32) |
| D98 | `seeds.txt` or `usage.txt` is missing from the mapping folder | Record the listing; R8-3 cannot run: stop and report (the SA decides whether `-printseeds`/`-printusage` must be checked in the AGP version) |
| D99 | A listed file is unchanged against HEAD at CM (for example `gradlew` at I1) | Record "listed, unchanged, not staged" in the log; not a stop (CM step 4) |
| D100 | The `backup exclude=… sharedpref=… credentials=… pinned=…` line of CMP differs from `4 4 2 2` (contract-verification O-8) | Stop and report (CNTR-003, CNTR-002: the backup exclusions); nothing edited |
| D101 | At I3 an R8 difference that 2.11 classifies as explained by Q-13 (repackaging) or Q-14 (`-keepattributes` wildcard) | Record it with the item; not a stop. `ENTRY` lines of `I3-services.txt` are paired with `<p>`'s by original name (so too at I4 to I6, by D44). A difference 2.11 marks "a stop" — including `services-pairs vs <p>` or `vs I0` `exit=1` at any increment (Amendment A1) — or any R8-1 to R8-4 failure, stops (D42, D44); no `-dontrepackage` or keep rule is added |
| D102 | `net=FAULT` on any Gradle run: a timeout, a reset connection, an unknown host, and no sign of a refusal (Amendment A6; the row no longer covers a refusal) | One repeat of that run in the session, through `again` (4.0), not within the same minute (`date -u` before both; the log entry is written in between; no `sleep`, no loop). A writer pass repeats from VMP step 1. A second fault in the session, of any run, stops. **The complete pass of I14 is never repeated in a session.** Never commit a file from a faulty pass |
| D103 | `also-trust` above 0 after a writer pass | Stop (INT-001, as D33): the repository served other bytes for an artifact already on file. Restore the file from HEAD; report the component. How Gradle's writer records such a download is untested; the two checks together are meant to catch either behaviour: a nested `<also-trust>` by this count, a replaced value by "removed-or-altered entries" above 0 (D28) |
| D104 | A dependency already on file is downloaded again (the cache expires after about 30 idle days) and verification accepts it | Not a stop (ruling 81). A verification failure outside a writer pass is a stop: D32, a mismatch D33 (at I1 too), otherwise D36. The one exception is a *missing* entry at I1, which D25 handles by a writer pass |
| D105 | `attempt1-kept-exit` is not 0 at the resumption of session A (4.R) | Stop before any Gradle run: a record of the first attempt was changed or lost, and with it the only record of the download |
| D106 | `rs` prints anything but `rs-ok <n>` | Stop; report its line. No other restore command is tried |
| D107 | At the resumption of session B a kept I2 file (`mapping.txt`, `I2-classes.dex`) is missing or has another hash | Do not build one again. Report it: the orchestrator decides whether Amendment A5's own run on those files (self-test row 9, with their hashes) stands as the evidence for D42 |
| D108 | At the resumption of session B a line of the state check is `FAIL` | `build.gradle`, `verification`, `porcelain`, `index` or `committed-evidence`: stop and report; on the orchestrator's word `rs build.gradle gradle/verification-metadata.xml` and I3 from step 1. Only `evidence` or an `app/build` line: repeat G(3), EV-T(3), EV-B(3) (one Gradle run, through `again $WORK/logs/I3-gates.log`; not WP(3)), then go on; I3 step 1a then expects new I3 hashes |
| D109 | `cov-diff` prints `LINES-NOT-COMPARED`: a `jacoco.xml` copy of this or the previous increment is not in the work folder | Stop and report. The line comparison is part of ruling 131's check; the class counts alone do not replace it. **Before the increment's first edit** (`base <p>` prints `base-MISSING`, ruling 133): make the report again with one run of G's command on the still unchanged tree (4.R's check of the newest raw log comes first; if `I<p>-base.log` exists already, through `again`), log `$WORK/logs/I<p>-base.log`, without EV-T, EV-B or CMP; then `cp $JX $WORK/<p>-jacoco.xml` and `base <p>`. If only `activity` lines keep it from printing `base-ok` (2.6), `cov-diff $E/<p>-jacoco-classes.txt <the new class lines> $WORK/<p>-jacoco.xml $WORK/<p>-jacoco.xml` with exit 0 is enough and is logged; anything else stops. After an edit: stop, the orchestrator decides |
| D110 | `net=REFUSED` on **any** Gradle run (ruling 136) | The session ends. No second run of any kind. `rs` for the increment's build files and the verification file (I14 step 0: the verification file only); the log gets a `last-contact <time>` line (4.0), the host and the file name (`net-file` lines), the status text and the run. It holds for a cut-off run too, and in every later session. The orchestrator decides when to go on. Nothing is worked around (4.0) |
| D111 | `net=OTHER`: a fetch failed for another reason (for example a TLS error or a missing file); or `net=NO-LOG`: the raw log is missing or empty | Stop and report; not repeated |
| D112 | `cold_meta.py` prints `MISSING` or `UNREAD-NEW` | At I4 to I12: not a stop; recorded for the final pass (VMP step 4a). In I14 step 0 f: a `MISSING` line after the complete pass stops: the pass did not do what it is for. `cold-meta-exit=2`: stop, the inputs could not be read |
| D113 | Lint at an increment after I0 (ruling 134) | A changed set of lint rule ids, or a changed count per id, is recorded with the ids, the counts and what is known of the cause; not a stop. **Stop:** a lint exit code other than the expected one, a higher error total than I0's (33), a total that cannot be read, or a new id of severity error or fatal (`lint-new-id … Error`). Reported, not re-baselined, suppressed or fixed. "New" is measured against I0 and I3: `ObsoleteLintCustomCheck` was accepted at I3. Because the build sets `warningsAsErrors true`, every new id has severity Error, so in practice any new id stops |
| D114 | The complete pass cannot run or does not succeed: `wpfgo` does not print `wpf=yes`, or D93 (cut off), D102, D110 or D111 in I14 step 0 | Stop; `rs gradle/verification-metadata.xml`; a `last-contact` line. **Ruling 138:** the pass is started only when the orchestrator's brief for that session names it in words; a session whose brief does not name it never runs a Gradle command with `--refresh-dependencies`, whatever the guards print. No session repeats it on its own: a further attempt needs a new brief, its quoted `wpf-brief` line, a `wpf-ended` line for every earlier start, and `wpfgo`, with twelve hours counted from the latest recorded time (4.0, WPF). I1 to I13 stay committed. The story closes only after the pass has succeeded on a later day, or by the orchestrator's ruling with the gap stated from `I14-cold-meta.txt` (`before`) |
| D115 | `kwarn-exit=1` in CMX (Amendment A7, ruling 141) | `BLIND` (no compiler warning in the log) or `did not compile`: stop; the check proves nothing. Usual causes: the wrong log, or a writer pass run with `--warning-mode all`. If the log is the right one and the compiler really has no warning left, the orchestrator decides. A missing `<p>` log is D109. A `w:` line that names `coroutineContext` in a file of the F-1 rule is D61 at any increment |
| D116 | At I7a (Amendment A8) the gate or a TLS case is red on 4.15.1, a blob differs, or an app class's counter changes outside `activity`'s noise | `rs` the five test files, delete the helper; stop. The edit is wrong, not the version |
| D117 | An injection's failing set differs from A8.4 (`T-1-before` included), or a case fails by an error instead of an assertion | Restore first (4.M's form); stop; both sets into the log. A missing case means a test that does not bite |
| D118 | At I14 or I14b (Amendment A9) `final-inventory-exit=1`: a class that no ruling accepted, one that has a line counter now, one that is gone, or a changed line total | Stop and report. The comparison is against I0: only the 5 classes of ruling 140 and the 15 of ruling 154 may be listed in addition. D40's and D79's wording for I5, I6 and I12 is not used at I14 |
| D119 | At I14b (Amendment A9) `final-added-exit=1`: one of the two known gaps is not closed (a pass that adds nothing included), a code artifact was added, a checksum changed or an entry is gone | Stop; the verification file is not committed; report both lists. No second pass (D114). Ruling 152 accepted a zero for I11 only |

## 7. Session Plan

Twelve developer sessions, or thirteen if I14-fix and I14b are apart (A in two parts, B in three, D in two; Amendments A4 to A6 and A8 to A10), each ending at a clean hand-over state: every increment it touched committed, nothing
half-edited, no mutation or probe in place, `gradle/verification-metadata.xml` equal to HEAD, no build in progress, and the
log's last line naming the next step ("Next: I<k> step 1"). Each session after the first starts with 4.R.

| Session | Increments | Gradle runs (planned) | Compute estimate | Why the boundary is here |
|---------|------------|-----------------------|------------------|--------------------------|
| A, first part (done) | I0, I1 to step 4 | 8 run | done | Stopped on D18, 2026-12-23 |
| A, resumed (Amendment A4) | the probe of I0, I1, I2 | 10 + 1 resume VER | about 1 h | Baseline and the two changes AGP 9.5 needs first; ends on a Gradle 9.9.2 + KSP 2.3.14 tree |
| B, first part (done) | I3 to CMP(3) | 4 run (WP, ENF, G, resume VER) | done | Stopped on D41 to D44, 2026-12-23 |
| B2, resumed (Amendment A5; done) | rest of I3; I4 stopped | 4 run (resume VER, L, two failed WP) | done | Stopped on D102, now D110: 429 from Maven Central, 2026-12-23 |
| B3 (Amendment A6) | I4 | 6 + 1 resume VER | about 30 min | Hilt alone: it was already seen to compile and package |
| C (done; `b825ef9f`) | I5 | 15 run (13 + 1 planned) | done | Kotlin plus six mutations: the session must not end with an `APPLYING` entry |
| D (done; `80b55ec5`) | I6; I7 stopped | 8 run (resume VER, five for I6, WP(7), the probe) | done | Stopped on D72, 2026-12-23 |
| D2 (done; `b5bfe97d`, `fb0ab950`) | I7a, I7 | 14 run | done | The test change, the raise and their injections belong together; after the plan-review gate |
| E (done; `e4fe1917` to `9c5eb2db`) | I8, I9, I10, I11 | 13 run | done | Four low-risk bumps of the same shape |
| F (done; `98ccb6cb`, `93413222`) | I12, I13 | 7 run (VER, four, two) | done | JaCoCo last among build changes, then CI |
| G (done; `d39a5592`) | I14 | 5 run (VER twice, G, DEP twice) | done | The documents and gates first, committed |
| H (Amendments A9 to A11) | I14-fix, I14b | 4 + 1 (G for the fix; WPF, ENF, G; resume VER) | about 30 min; I14b not before 2026-12-23T15:08:35Z and only if the brief names it | The complete pass last; I14-fix stands without it |

**State after session G (Amendments A10, A11): 96 runs made, 5 to come: 101** expected over twelve sessions; 102 over thirteen if I14-fix and I14b are made in two. A11 replaces the short run of I14-fix by a full gate; the number stays.
**State after session F (Amendment A9): 91 runs made** (57 up to session D, then 14, 13 and 7), **8 to come** (I14 5 with the resume VER, I14b 3): **99** expected,
one VER more (100) if I14b is a session of its own. That is two more than the 97 of Amendment A8: the resume VER of a session it had not
foreseen, and the second full gate, because I14 and I14b are two commits. **State after session D (Amendment A8): 57 runs made** (49 up to I5, 8 in session D), **40 to come** (D2 14, E 13, F 13): **97** expected, over ten
sessions. **State after I5 (Amendment A7):** A7 adds no run. Session C made 15 runs, one more than planned (a mutation run repeated under
ruling 118), so the expected total is now **87**; sessions D, E and F keep their 12, 13 and 13. **Totals as planned (Amendment A6):** 78 Gradle runs in the increments plus one VER at each of eight resumptions = **86**, over nine
sessions; 27 are done, 59 are to come. A6 adds five: the two failed passes of I4, the resumption, and WPF and ENF(14). **Runs
that still carry a forced refresh: one** (I14 step 0); four were made (I2, I3, I4 twice). **Before that (Amendment A5):** 74 Gradle runs in the increments plus one VER at each of seven resumptions = **81**, over eight
sessions; one G more if D108 asks for it. A5 adds only the resumption of session B. **Before that (Amendment A4):** 74 Gradle runs in the increments plus one VER at each of six resumptions = **80**, over seven
sessions. A4 adds four runs to the earlier 71 + 5 = 76: the probe, W1 and the VER of I1 step 4 are repeated, and session A
is resumed. `dist_proof.py` is not a Gradle run (it takes a few seconds). Measured in session A: G 166 s, so a G run may well
end in the foreground; the estimates below are upper values and no step depends on them (iteration 1: 63 and 6). Amendment A3 adds a flag to WP, not a run: the counts stand. Estimates: G about 9 to 11 min (with `clean`), WP 13 to 18 min (13 min 36 s without the refresh on 2026-12-22; a dry run took 1 min 48 s with it and 1 min 4 s without; more at I1 to I3, where much is fetched), ENF 2 to 3, UTD 1 to 2, L 3,
KC 2, DEP 1 to 2 per configuration, TR 2 to 3, VER under 1 (the first 9.9.2 one downloads the distribution). **WP and
most G runs, and the first G on Gradle 9.9.2 with cold caches, exceed the 600000 ms foreground limit and are expected to
be moved to the background (4.L, D53); a run cut off instead is D93.** A stop (any "stop" row) ends the session at once
with the working changes either restored (fallbacks) or left as the row says, and the log says which. A session may
end earlier at any increment boundary.

## 8. Items for the Orchestrator (hand-over)

1. **H-1:** Q-1 to Q-12 are supplied (`$SUPP`, commit `c9b3954d`). **New, before I3:** Q-13 to Q-17, the
   "Behavior changes" and changed-default entries of the AGP 9.1 to 9.5 release notes (2.3); Q-18 (Gradle 9.6 to 9.9
   upgrade-guide entries) is optional.
2. **H-2, rulings:** SC-P1 to SC-P5 are ruled (Record 19, rulings 48 to 51) and carried (D43, 2.10, 9.2); SC-P6 is ruled by ruling 58 and
   carried (D42, 2.9, 2.10 R8-3, `r8_check.py seeds-diff`). **Decisions the orchestrator may still be asked for:** a
   `seeds-core` difference at I3 (the new R8 with AGP 9.5.2; outside ruling 58, plan-review O-16); a `seeds-core` line
   at I4 to I6 that `seeds-diff` does not accept; an R8 difference at I3 that 2.11 does not explain. No new scope
   concern is raised: no `-dontrepackage` or keep rule is needed in advance (2.11).
3. **H-3, `.claude/CLAUDE.md`** (Engine Librarian; the developer does not edit it). No gate text changes, so AC-16 (d)
   needs no edit. Optional, if I1 confirms the two-run behaviour (L5): in the "Local Build & Device Notes" bullet
   "Build JDK", replace "`gradlew` carries a hand-maintained Windows `JAVA_TOOL_OPTIONS` block; re-apply it after any
   `./gradlew wrapper` regeneration." with "`gradlew` carries a hand-maintained Windows `JAVA_TOOL_OPTIONS` block;
   re-apply it after every `./gradlew wrapper` run (a version upgrade runs the task twice, on the old and then on the
   new Gradle, and each run drops the block)."
4. **H-4, fallbacks:** if one fires, the developer stops; the orchestrator records the product-owner flag (F2, F4 with
   their Part B consequence, verbatim from 2.4) and authorises resumption with the inputs 2.3 names.
5. **H-5, devices:** IC-4 and IC-5 are the orchestrator's (10.1, 10.2; Record 20, ruling 57); IC-6 is recorded "not
   reached (not run: the product owner decided not to open a pull request yet)" (Record 26); `Pixel_4_2` stays unstarted (PO-H). The
   Android 17 virtual device of Record 26 belongs to the target-level story, not to this one.
6. **H-6, for U-072 (S3):** the AGP 9.5.2 lint rule-ID table of I12 and I13 is S3-I0's "before"; `robolectric.properties`'
   comment (S3-I3); `ci.yml` lines move by one from `:21` on after I13 (the comment gains a line); Build Tools stays
   36.0.0; the N-6 move did not happen (D74 never fired). **CI (Amendment A9, corrected by Amendment A11: R-1, R-12, SR-3 to SR-5), word for word:**
   "Hosted CI has not run on the new toolchain, and its first run is expected to fail for two reasons, one after the other.
   **(1) Dependency verification.** The verification file holds `aapt2` 9.5.2 for Windows only (`aapt2-9.5.2-16666295-windows.jar`, `gradle/verification-metadata.xml:1347-1354`). The runner is `ubuntu-22.04`
   and needs `aapt2-9.5.2-16666295-linux.jar`, so the build stops there. The complete pass I14b runs on Windows and cannot add it. Until I14b, the two `guava-parent` files are missing as well.
   **(2) `lint`,** once (1) is solved: the workflow's first command, `./gradlew test lint jacocoTestReport assembleRelease`, fails with the same 33 errors as here (18 more are
   filtered by the baseline) and, having no `--continue`, stops before the rest of it and before the coverage step. U-072 refreshes the lint baseline (its AC-6). Both reasons
   are older than U-071; until both are solved, a red run says nothing about the toolchain.
   **What the owner's item for the first hosted run must do:** add the entry for the Linux file, by the owner's rule of 2026-12-22 (Record 26): its checksum is compared with the value Google's repository
   publishes for it, then added, additions only, in a commit of its own. **Not** by switching verification off, **not** by trusting the group, and **not** by writing or regenerating the verification file in CI. A new Android plugin version needs a new entry each time.
   **Also unproven until a hosted run:** `org.gradle.jvmargs` in `gradle.properties:20`, which names a Windows-only selector class, with the full Android build on Linux; the three new action majors (checkout v7, setup-java v6, cache v6); the
   `sdkmanager` step.
   **To decide in the same item (security review):** the actions are pinned by major tag, which their publisher can move: pin them by commit id (SR-3); the workflow sets no `permissions`: add `permissions: contents: read` (SR-3); the
   cache keys leave out `gradle/verification-metadata.xml`, and the cache holds the unpacked Gradle distribution: add the file to the key (SR-4).
   After the lint refresh, run both commands once from a clean tree without `--continue`. The rule ids to start from: `I13-lint-ids.txt`; against the start of U-071 `ObsoleteLintCustomCheck` went from 0 to 1 and `UseKtx` from 2 to 1."
   **Owner, proposed:** the item that opens the first pull request (PO-B); not U-072, whose criteria name neither the entry nor the workflow's rights.
7. **H-7, for U-073 (S4):** `I14-deps-releaseRuntime.txt` is S4's baseline; the `worker` floor (0.90) leaves one spare
   line (L17); the Mockito JEP 451 warning is debt (H-15); the test-classpath versions Robolectric 4.18.1 pulls (I7); U-069's
   recommendation to re-run its mutations at S4-W; the F-1 rule at S4-C and S4-W.
8. **H-8, follow-ups outside this story:** `DEVELOPMENT.md:25-30` and `:49` still describe `org.gradle.java.home` and
   "pins JDK 17" (stale since U-060); `DefaultTrustedSocketFactoryJdkProviderTest.java:60` names Robolectric 4.15.1
   (left, Scope Concern 4); `code-location.md` "Key Dependencies" lists libraries removed long ago (otto,
   firebase-jobdispatcher, the JitPack k-9 coordinate); pinning the GitHub actions by commit SHA (design security
   section, a recommendation); for the next contract amendment, CNTR-003 `:260` ("minSdk 21 platform") and CNTR-005
   `:65` (a stale manifest line citation), neither edited here (contract-verification O-5); a later story that turns
   signature verification on or moves the versions into a catalog (2.5).
9. **H-9:** deleted in iteration 2 (ruling 47 settled the `worker` floor at 0.90).
10. **H-10, IC-1/IC-2 reading recorded:** AC-6 (f)/IC-2 "no `org.gradle.java.home` anywhere in the repository" is read
    as "not set in any properties, Gradle, wrapper or CI file" because the phrase appears in prose (L22) (SC-P5).
11. **H-11: settled** (SC-P7 and SC-P8 ruled on 2026-12-22; nothing is asked). Follow-up for a later refresh story: the
    newer versions SC-P7 lists, unchecked. For the story's Implementation Notes: rulings 80 and 84 as SC-P8 reads them,
    so that QA does not read SC-2 as failed (contract-verification O-18). Idle Gradle daemons are stopped before each
    session (ruling 96).
12. **H-12, for the code review and QA (from I4):** the generated component's form changed (R27): behaviour and scoping are the
    same, tests pass, start-up effect not measured. The likely cause is known since the code review and not yet
    confirmed by a build: H-17, a bug with its own story. In Hilt's plugin 2.60.1 the project property `dagger.hilt.fastInit` is read
    with `toBoolean()`, so the value `enabled`, which its own message proposes, would switch the option *off*; `true` is on.
13. **H-13, for U-072 and U-073 (Amendment A7):** since Kotlin 2.4.21 a run with `--warning-mode all` prints no `w:` line, and at most 15
    warnings of a kind in another form. Read compiler warnings from a run without the flag (the writer pass, or KC), and believe a
    count of 0, the F-1 rule's included, only if the same log shows at least one compiler warning.
14. **H-14, a device check offered to U-073 or the library swap (Amendment A8, ruling 148; reworded by Amendment A11, SR-2; not part of this story).** "On an
    **Android 11 (API 30)** virtual device, create a socket with each of the app's two factories (default and pinned), in both shapes (implicit TLS and
    STARTTLS), and read `getEnabledProtocols()`. Expected on all four: exactly TLS 1.2 and TLS 1.3. **Control, on the same device and in the same run:** a socket of
    the platform's default factory lists TLS 1.0 and 1.1 as well; if it does not, the check shows nothing and is not counted. Why Android 11: it is the
    oldest version the owner's phones run, and its platform provider still switches the two on, so there the app's hardening is what keeps them off. Why not a
    refused handshake alone: a TLS 1.1 server is refused with the floor removed too, because the allowed cipher list has no suite for TLS 1.1 (A8.1, item 5).
    **Optional second check, end to end:** a server that really speaks TLS 1.1 refuses to connect with the app's factory, while a client with the platform's
    defaults completes TLS 1.1 with it. It shows the whole refusal, not the floor by itself. Conscrypt 2.8.0 and the test server's `startSelecting` cannot be that server.
    **It needs:** a small test that runs on the device (the repository has none today) and a new virtual device; no account, no message, no server for the first check."
    **The system image is already installed** (seen on 2026-12-23: `android-30`, both `google_apis` and `google_apis_playstore`, x86), so no download is needed. The only virtual device
    that uses it is `Pixel_4_2`, which stays unstarted (PO-H): make a new one.
15. **H-15, Mockito attaches its agent to the running JVM (JEP 451; Amendment A9). Proposed owner: U-073, which H-7 already names; to be ruled (A9-R2).** "The unit tests
    print 'Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK.' in four JUnit
    XML files of a full run, on Mockito 5.18.0 as on 5.24.0. Nothing fails on JDK 25. Before the build moves to a JDK that forbids it, the test JVM needs
    the Mockito agent at its start: a `-javaagent` argument for the unit-test task that points to the resolved `mockito-core` jar. This edits
    `app/build.gradle`, which this story's criteria do not allow. It is done when a search of all `TEST-*.xml` files finds the text no more, and
    the same search still finds it in a report that has it." (That Mockito documents this form is recalled, not looked up.)
16. **H-16, documents and comments that are out of date (Amendment A10; for the orchestrator to raise; nothing of it is edited in this story):**

    | Place | What is wrong | Carried by a story? |
    |-------|---------------|---------------------|
    | `DEVELOPMENT.md:5-17` | "JDK 17 (Required)", AGP 8.x. The build needs JDK 25 (`gradle/gradle-daemon-jvm.properties`) and AGP 9.5.2 | no |
    | `DEVELOPMENT.md:19-54` | How to install JDK 17 and to pin it by `org.gradle.java.home`. Nothing in the repository sets that property, and the criteria file takes precedence over it | no |
    | `DEVELOPMENT.md:56` | compileSdk 29 | **U-072**, AC-7 (f), this one line only |
    | `DEVELOPMENT.md:57`, `:60-63` | targetSdk 29 (it is 35); installs platform 29 and Build Tools 29.0.2 (36.0.0 and the compile level are needed) | no; U-072 leaves `:57` on purpose, and its AC-12 forbids the rest |
    | `DEVELOPMENT.md:86-89` | The upgrade history ends at AGP 8.7.3 and Gradle 8.14.1 | no |
    | `code-location.md:35-37`, "Key Dependencies" | otto, firebase-jobdispatcher and the JitPack k-9 library: none is in the build | no |
    | `code-location.md:82` | "`:app:lintDebug` fails": true today, untrue after U-072 | **U-072** (ruling 159) |
    | `systems.md:53` (Amendment A11) | names the JitPack k-9 library `com.github.jberkel.k-9:k9mail-library`; the code is vendored in `k9mail-vendored/` | no |
    | no document | How dependency verification works, how to add a dependency (the writer pass without `--refresh-dependencies`, the additions-only check), and why a forced refresh is rare (rate limit) | no |
    | `app/build.gradle`, comments untrue before this story | `:271-276` name `SmsBackupService` and `SmsRestoreService`, which no longer exist; `:498` "excluded classes (BackupWorker) also live here" | no |
    | the same file (Amendment A11; line numbers of HEAD `abddef52`; I14-fix moves those after `:478` by one) | `:73-75` `MmsReceiver` and `SmsReceiver` "are removed by MU-005": both still exist; `:298-299` "three gated packages": there are 18 rules; `:321-323`: as `:271-276`, in part; `:494` "only a single provider line is covered": 3 of 29 now, 2 at the start | no |
    | comments in ten places of `app/src` (Amendment A11, correction 1; listed in A11.9) | "Robolectric 4.12", "4.12.x", "4.12.2": it is 4.18.1, and was 4.15.1 before. When they are corrected, test whether the behaviour they describe still holds, not only the number | no |
    | `EventModuleSingleInstanceTest.kt:111` (the same) | "Hilt's kapt-generated code": KSP since U-057 | no |

    U-073 carries none of these. U-068's ruling 20 left the stale lines "for a follow-up"; no such bug or story was found. **Proposal:** one small documents item for all rows but
    the two that name U-072, after U-072, so that its levels are final.
17. **H-17, Hilt lost its `fastInit` form (Amendment A11, R-2). Owner: a bug with its own story, raised by the orchestrator.** "Since Hilt 2.60.1 (commit `98611c40`) the app's generated component is not in the
    `fastInit` form, in debug and release. **Established:** plugin 2.59.2 writes `-Adagger.fastInit=enabled` into `hiltJavaCompile<Variant>` itself; 2.60.1 only copies the option from the variant's list when that task is
    configured, and registers the task before it adds the option (`I14-fix-extracts.txt`; `HiltGradlePlugin.kt:107-108`, `:335-339`). **Inferred:** `tasks.withType(JavaCompile) { … }` at `app/build.gradle:190` configures the
    task at registration, too early. **Likely fix:** `.configureEach` in that line. **Done when:** `SwitchingProvider` is back in the generated component of both variants (18 at I3); `-Werror` and `-Xlint:unchecked` still reach the app's own Java
    compile tasks; no new javac warning; the R8 comparison of the release build is made and explained; the start time is measured before and after with cold starts. If the form does not come back, the inference was wrong: stop and look again. **A trap (O-65):** do not try `-Pdagger.hilt.fastInit=enabled`, the form the
    plugin's own message gives. 2.60.1 counts only `true` as on, so that value switches the option **off**; leave the property unset, or write `-Pdagger.hilt.fastInit=true`."
18. **H-18, Gradle 10 (Amendment A11, R-7). Proposed owner: the story that raises Gradle to 10, or U-073 if it edits these files anyway.** Eight assignments of the form `name value` stop working in Gradle 10 and need `name = value`:
    `build.gradle:35`; `app/build.gradle:20`, `:44`, `:55`, `:67`, `:68`; `k9mail-vendored/build.gradle` `namespace` and `abortOnError`. No other deprecation in the final gate breaks the build scripts there. Done when a gate with `--warning-mode all` prints none of the eight.
19. **H-19, an unused dependency (Amendment A11, R-8). Proposed owner: U-073.** `auto-service` is a test annotation processor (`app/build.gradle:166`), and `@AutoService` is in no source file. Remove the line; its entries in the
    verification file may stay. Done when the full gate passes with the same case list.
20. **H-20, failure injections on the new TLS provider (Amendment A11, SR-7). Owner: U-073, or the library swap if it comes first.** "Repeat one failure injection each for trust, host name, pin and expiry on the TLS provider of
    Robolectric 4.18.1 (Conscrypt 2.8.0). They were last made in U-063 to U-065, on Conscrypt 2.5.2; U-071 repeated only those for protocols and cipher suites. Each must turn the tests red that the earlier mutation logs name." The tests are
    unedited and pass, so the risk is small.
21. **H-21, the checksum comparison (Amendment A11, SR-1). Owner: the orchestrator, after I14b, before the story closes.** A11.7.

## 9. Contracts, Scope Concerns, Risks, Out of Scope

### 9.1 Contracts (approved; read, not edited)

- **CNTR-MODERNIZATION-001** (TLS socket factories): touched by I7 in the test provider only; production TLS code is
  not edited; U-066's exact-list tests must pass unchanged (row D72); no revision needed. The contract itself says
  nothing about providers or Robolectric; the binding statement is CR-014 Amendment 1 (the allow-list filtered from the
  platform's default-enabled suites), whose applier check D96 names for re-confirmation.
- **CNTR-MODERNIZATION-004** (scheduler, v3) and **-005** (the `BACKUP` broadcast, frozen): the `HiltWorkerFactory`
  path is guarded at every gate from I4 on by `ic1_…` and the KSP list, and at I6 by D66 and D67; the persisted worker
  names by R8-1, R8-2 and R8-4 (a), (b), (c) (2.10); the `BackupBroadcastReceiver` manifest entry by the invariants at
  every increment (2.9); a forced manifest or keep-rule edit is D95, which cites "CNTR-004, Breaking change policy"
  and "CNTR-005, Validation Rules" by heading (line numbers only as hints; v4 of CNTR-004 will move them); no revision.
- **CNTR-MODERNIZATION-002** (pinned-certificate enrolment): the `pinned_certs.xml` backup exclusion is checked in the
  packaged backup descriptor at every increment (D100); no revision.
- **CNTR-MODERNIZATION-003** (secret store): Tink's protobuf field rule and the Tink seeds are guarded by R8-4 (d) and
  R8-3; the backup exclusions of `credentials.xml` (and `pinned_certs.xml`, CNTR-002) by the packaged backup descriptor
  at every increment; its runtime libraries are S4's and stay at today's resolved versions (D31); no revision.
- **CNTR-MODERNIZATION-006**: considered, no obligation a toolchain raise reaches (it names the event and state-flow
  surface only); its runtime libraries are S4's and stay at today's resolved versions (D31); not listed in
  `contracts_verified` (contract-verification O-9).
- No new boundary is introduced, so no new contract is needed (contract gate satisfied).

### 9.2 Scope Concerns of this plan

| Id | Concern | Status and what the plan does |
|----|---------|-------------------------------|
| SC-P1 | AC-8 (c) and AC-21 (b) require `configuration.txt` equal; AGP 9.5's default file and the raised libraries' consumer rules will probably change it at I3 to I6 (P2) | **Ruled (Record 19 ruling 48):** accepted and recorded when the kept-name set equals the previous increment's and every changed rule comes from the raised component's own shipped rules, each source named; any other difference stops. Carried by D43 and 2.10 (R8-5's allowed-section table), with R8-2 to R8-4 as conditions |
| SC-P2 | The throwaway provider probe (D7 item 5, AC-12 (c)) | **Ruled:** allowed as planned (4.P) |
| SC-P3 | The KSP list from I5 on equals I4's | **Ruled:** as stated (2.9) |
| SC-P4 | Only the pre-specified forced edits; any other forced production fix stops for an SA-supplied exact edit | **Ruled:** as stated (D34) |
| SC-P5 | "No `org.gradle.java.home` anywhere" = not set in any properties, Gradle, wrapper or CI file | **Ruled:** as stated (I0 step 4, I1 step 8, I14 step 5) |
| SC-P6 | R8-3 made any `seeds-core` difference a hard stop; Hilt 2.60.1 (I4), Kotlin 2.4 (I5) and androidx.hilt 1.4.0 (I6) regenerate code | **Ruled (ruling 58):** accepted and recorded at I4 and I6 for the Dagger/Hilt patterns and at I5 for the Kotlin compiler-generated members only, each changed line listed with its pattern, R8-1, R8-2, R8-4 holding, no Tink and no worker-constructor line changing (synthetic constructor included); anything else and any difference at I3 stops. Carried by D42, 2.9, 2.10 R8-3 and `r8_check.py seeds-diff` |
| SC-P7 (Amendment A3) | The targets were resolved on the planning date, 2026-11-21. The local Gradle cache, filled by other projects, now lists newer versions: Gradle 9.9.3, AGP 9.5.3, Kotlin 2.5.0, KSP 2.3.16, Hilt 2.61, Mockito 5.25.0. Read from folder names only; whether they are stable, and their constraints, were not checked | **Ruled (orchestrator, 2026-12-22):** the targets stay as resolved on the planning date. REQ-MODERNIZATION-015, the story's AC-2 and design D1a all say "on the planning date" (confirmed by contract verification). The newer versions are an unchecked follow-up for a later refresh story (H-11) |
| SC-P8 (Amendment A3) | Two sentences of the story are overtaken: SC-2 wants no change to the verification file since U-068's start, and AC-17 (b) quotes the writer command without `--refresh-dependencies` | **Ruled (orchestrator, 2026-12-22): confirmed as read.** The one maintenance commit `6739a619` belongs to no story (ruling 80), and a complete writer pass uses the forced refresh (ruling 84). SC-2's purpose (U-068 changed nothing there) still holds |

### 9.3 Risks (likelihood / impact)

| # | Risk | L / I | Mitigation | Detection |
|---|------|-------|------------|-----------|
| R1 | The set fails outside the vendors' ranges (G1 to G6) | Medium / High (effort) | One component per increment; F1 to F5; stop-and-report | Gates, warnings, KSP list (D35) |
| R2 | A `configuration.txt` section outside R8-5's allowed table changes (for example a `jar-rules:` section at I3 because AGP extracts library rules differently) | Medium / Medium (delay) | Ruling SC-P1 applied per normalised section (2.10); a change outside the table stops for a decision | CMP (D43) |
| R3 | `worker` loses two lines against a floor with one spare line | Low / Medium | Per-class lines at every increment; one line is absorbed and recorded; stop, never lower | `cov_floors.py` (D60, D38) |
| R4 | Robolectric 4.18.1's Conscrypt changes the TLS results | Medium / Medium | Probe before/after; tests never loosened | D72 |
| R5 | The writer hides an unexpected artifact | Low / High (supply chain) | Pristine restore, one pass, semantic proof, group review | VMP (D28 to D30) |
| R6 | The Windows block is lost | Certain if forgotten / High | E1 after each wrapper run; the check tool; VER at once | D17, D19 |
| R7 | Kotlin 2.4 turns the four warnings into a Hilt qualifier error (Risk 9) | Low / Medium | Pre-specified `@param:` edits | D58 |
| R8 | Cancellation detection weakens under Kotlin 2.4 | Low / Medium | F-1 rule; six mutations | D61 to D64 |
| R9 | A javac `-Werror` warning from the new toolchain | Medium / Low | Recorded; SA-supplied exact fix | D34 |
| R10 | `lintVitalRelease` fatal on AGP 9.5's lint | Low / Medium | Stop for an SA amendment | D51 |
| R11 | An endpoint-security kill mid-step (mutation, writer pass, wrapper) | Medium / Medium | Write-ahead lines, 4.R recoveries, single-path restores | D52, D90 |
| R12 | The story outlasts one session's context | High / Medium | Six sessions with clean boundaries (7) | 4.R |
| R13 | A download fails (distribution, plugins, `android-all`) | Low / Low | One retry; never a hand download | D20, D73 |
| R14 | The N-6 move pauses the story | Low / Medium | Pre-specified; U-072 must be ready | D74 |
| R15 | Hilt 2.60.1 or androidx.hilt 1.4.0 raises an S4-owned resolved version | Low / Medium | DEP at I4, I6 | D31 |
| R16 | The supplement is late or incomplete | Medium / Low (delay) | Required before I0 step 3 | D1 |
| R17 | AGP 9.5's unit-test manifest shifts `receiver` coverage | Low / Medium | 10 spare lines after U-068 | D57 |
| R18 | Mockito's dynamic agent is refused | Low (JDK 25 warns only) / Medium | Recorded as debt | I8 |
| R19 | JaCoCo 0.8.16's Kotlin filters change a package's `t` at I12 with the inventory equal | Medium / Low (delay) | Per-class lines against I11; Q-11's change history (no filter change listed); a stop only through `BELOW` | D40, D38 |
| R20 | A `seeds-core` difference stops the story: at I3 from the new R8 (outside ruling 58), or at I4 to I6 in a line `seeds-diff` does not accept | Low to Medium / Medium (delay) | Ruling 58 accepts generated-code lines at I4 to I6; Tink and the worker constructors stay hard stops; at I3 the orchestrator decides with the changed lines | D42 |
| R22 | An I3 difference from repackaging (Q-13) is misread as a lost keep, or a real lost keep is waved as repackaging | Low / High | 2.11 separates the two by check: identity lines, seeds and the closure are unaffected by repackaging, so any change there is a stop; only obfuscated names, mapping lines and `META-INF/services/<obfuscated>` entries are explained | D42, D101 |
| R21 | A Gradle run is cut off at the tool limit instead of being backgrounded | Low / Medium | 4.L: the log's `exit=` line decides; one re-run in a later session | D93 |
| R23 | The forced refresh brings in something unrelated: a version range of a transitive dependency resolves higher, or an artifact on file is served with other bytes (Amendment A3) | Low / High (supply chain) | Group review, `also-trust=0`, resolved-version comparisons; G and CMP run after the refresh, so a changed library shows there | D30, D31, D103 |
| R24 | From I3 on the unit tests run with the app's own receivers in Robolectric's manifest (Amendment A5): a test could pass or fail because a manifest receiver answers a broadcast | Low / Medium | Neither the app nor its tests send a broadcast (`sends-exit=1`); equal case list and results; only two constructor lines newly run | I3 step 1a, D39, D37 |
| R25 | **Known and accepted (ruling 136), also for QA:** until I14's complete pass is committed, a build of an intermediate commit (I4 to I13) on a *cold* cache may fail dependency verification for a `.pom` or `.module` file not yet listed. On this machine's warm cache each commit builds with verification on (ENF, G) | Medium / Low | Nothing is published from intermediate commits, and no pull request is open; each increment's `cold-meta` file names the gaps it can see; the complete pass closes them | VMP step 4a, I14 step 0, D112, D114 |
| R28 | On Oracle's JDK, a unit test that asks for a `Cipher` while Conscrypt 2.8.0 is first in the provider list can fail like the 33 of A8.1 | Low / Medium | No other test or source does so today (`git grep`: only the fixture, changed by I7a) | `JarVerifier` in the stack; D72, D37 |
| R27 | Since I4 Hilt's generated component is no longer in the `fastInit` form, in the release **and** the debug build alike (`SwitchingProvider` 18 times at I3, none at I4 and I5; 722 to 614 lines; scoping equal, 8 `DoubleCheck` calls): the app may do slightly more work at start | Observed / not measured, expected small | No criterion, requirement or design asks for the form, so nothing is changed here; the KSP check compares file names only and cannot see it. Likely cause named by the code review, not confirmed by a build: the eager `tasks.withType(JavaCompile)` in `app/build.gradle:190` (A11.6) | IC-4 records the start time (10.1 step 6); H-12 for the reviews; H-17, a bug with its own story |
| R26 | A repository refuses requests again, or the story cannot close on the planned day because of it | Medium / Low (delay) | One refreshed pass in place of nine; two workers for it; twelve quiet hours before it; the session ends at the first refusal | `net`, D110, D114 |

### 9.4 Out of scope

S1 (done), S3 (except N-6), S4 (every runtime library, including JUnit's status record), S5, BUG-021 and BUG-023,
`k9mail-vendored/`, the JDK, overriding undeclared transitive versions, replacing `security-crypto`, pinning actions by
SHA, running Mockito as `-javaagent`, fixing the pre-existing lint errors, publishing and rollout.

## 10. Device and CI Criteria (for the orchestrator; the developer runs none of this)

### 10.1 IC-4 — launch smoke on `Pixel_9_Pro` (S2-I15; authorised 2026-11-20, "Start it for me")

After the developer's last commit (I14b; **I14-fix if the complete pass is still open**, O-60), with the debug APK of the last gate
(`app/build/outputs/apk/debug/app-debug.apk`; its SHA-256 is in `I14b-checks.txt`, or in `I14-fix-checks.txt` if the pass is open, and is compared before the installation. The launch check notes the last commit's id and the hash,
and that the hash is expected to equal I14's (`I14-apk.txt`): the commits after I14 change comments and the verification file only. Another hash is no stop by itself, but is reported before the installation. The release APK is not compared: its hash changes with every commit; if the orchestrator is unsure, it runs `./gradlew :app:assembleDebug` itself, in a shell without
`MSYS_NO_PATHCONV`). Text evidence only, sanitised, into `$E/IC4-launch.txt` (the orchestrator commits it).
1. `emulator -list-avds` lists `Pixel_9_Pro`; start only that AVD if no device is running. `Pixel_10_Pro` is never
   started, listed for use or touched.
2. `adb devices` → the serial; `adb -s <serial> emu avd name` → first line `Pixel_9_Pro`, else stop;
   `adb -s <serial> shell getprop ro.build.version.sdk` → `36`.
3. Read-only pre-check: `adb -s <serial> shell run-as com.zegoggles.smssync cat shared_prefs/com.zegoggles.smssync_preferences.xml | grep -c 'name="third_party_integration" value="true"'`
   → `0` (integration off, so no backup can start). `1` or an unreadable file: stop and ask the owner (changing the
   setting is PO-3).
4. `adb -s <serial> shell dumpsys package com.zegoggles.smssync | grep -E 'versionCode|versionName'` (1602 expected);
   device time `adb -s <serial> shell date +'%m-%d %H:%M:%S.000'` as `T`.
5. `adb -s <serial> install -r app/build/outputs/apk/debug/app-debug.apk` → `Success`. `INSTALL_FAILED_UPDATE_INCOMPATIBLE`
   or any failure: stop (never uninstall, never `pm clear`).
6. `adb -s <serial> shell am start -W -n com.zegoggles.smssync/.activity.MainActivity` → `Status: ok`;
   `adb -s <serial> shell pidof com.zegoggles.smssync` → a process id. **Recorded figure, not a criterion** (R27): the
   `LaunchState` and `TotalTime` lines (time to the first frame, in ms), and, if a build from before this story is installed, the
   same two lines from the same command run once before step 5. Only two `COLD` starts are compared; one pair of figures shows a
   gross change at most, and the first start after an installation is slower by itself. The figure is a debug build's; the debug
   component changed form exactly as the release one did (R27), so the change is in it, but it says nothing about the release
   build's own start time.
7. `adb -s <serial> logcat -d -v threadtime -T "<T>"` into the work folder; counts of `FATAL EXCEPTION`, Hilt
   initialisation errors (`Hilt`, `dagger`), `IllegalArgumentException`, `SecurityException`,
   `ForegroundServiceStartNotAllowedException` on lines of the app's process id → all `0`.
8. No preference is changed, nothing is tapped; `adb -s <serial> emu kill`. `MSYS_NO_PATHCONV=1` only in this adb
   shell, never for Gradle.
What it proves: the new toolchain's build installs over the configured app, starts and initialises Hilt on Android 16.
What it does not prove (not claimed): that a backup or restore completes, scheduling, any level near the floor.

### 10.2 IC-5 — backup and restore on `Pixel_9_Pro`, and the API 24 device (orchestrator; Record 20, ruling 57)

The product owner allowed on 2026-11-21 (Record 20): on `Pixel_9_Pro` a restore with the default-SMS-role hand-over,
toggling an app setting and restoring it, and backups that write the other mail folders; an Android 7.0 (API 24) image
and one new virtual device created by the orchestrator with the SDK's own tool. Still the owner's: the account password
(Record 14 row 3), the emulators' system settings (row 4), `Pixel_10_Pro` (row 2), `Pixel_4_2` (PO-H). If a rollback
would need the app's data cleared, the orchestrator stops and tells the owner first. Text evidence only, sanitised, into
`$E/IC5-devices.txt` (no account name, no host name, no message body; counts and status lines).

**On `Pixel_9_Pro`** (after IC-4, same build, same identity checks 10.1 steps 1-2, `MSYS_NO_PATHCONV=1` only for adb):
1. Record the app's current settings that the run will touch (read-only: `run-as … cat shared_prefs/com.zegoggles.smssync_preferences.xml`,
   the keys only, values of `third_party_integration` and the backup-type keys); device time `T`.
   **Throughout steps 2 to 4** (plan-review O-18): the app stays in the foreground on `MainActivity` until each
   worker's result line (no Home, no app switch, no screen-off); `third_party_integration` stays off and no setting
   that schedules a backup (the regular schedule, the incoming-SMS backup) is toggled, so no backup starts in the
   background, the case BUG-029 describes (`setForeground` refused for a background start on Android 12 and later).
2. **Manual backup:** start it from the screen of `MainActivity` (the orchestrator's usual UI method); wait for the end of the run in
   `adb logcat` (the `BackupWorker` result line); record the worker result (success, items backed up as a count), and
   `FATAL EXCEPTION`, Hilt/`dagger` initialisation errors, `IllegalArgumentException`, `SecurityException`,
   `ForegroundServiceStartNotAllowedException` on the app's process id → `0`. A run that was stopped is recognised by
   WorkManager's `I WM-WorkerWrapper: Work [ id=…] was cancelled` line and no `Worker result` line for that start; a missing
   `run cancelled` line of the app is not conclusive (U-074's hand-over item 4).
3. **Manual restore:** start it from the screen of `MainActivity`; accept the default-SMS-role request when the system shows it;
   record the `RestoreWorker` result line and the same error counts → `0`; after the restore, hand the default-SMS role
   back to the app that held it before (the system dialog the app opens), and record which app holds it at the end
   (equal to before).
4. Any setting toggled for the run (only a backup data-type setting, never one that schedules a backup) is set back to
   the value of step 1 and re-read (equal). Nothing is uninstalled,
   nothing cleared; `adb -s <serial> emu kill`.

**On the API 24 device** (only if the orchestrator has created it by then, DV-3): identity check by `emu avd name` and
`getprop ro.build.version.sdk` → `24`; `adb -s <serial> install` of the same debug APK; first-run permission prompts
recorded before anything else; `am start -W`, `pidof`, the logcat counts as 10.1 step 7. A backup and a restore there
need a configured account, which only the owner can enter: without it the API 24 check is **launch only**, and the log
says so. If the device does not exist yet, IC-5's API 24 part is recorded "not run: device not yet created" with the
same statement of what stands instead (the SDK 24 unit tests on Robolectric 4.18.1, the manifests' minSdk 24).

What IC-5 proves: a backup and a restore complete on the new toolchain's build on Android 16, and (if run) the app
installs and starts at the floor. What it does not prove unless the owner configures the API 24 device: a backup and
restore at API 24. REQ-015 AC-17 is met in full only with both.

### 10.3 IC-6 — not reached, not run (product owner's decision of 2026-12-22: no pull request yet)

- **IC-6:** "not reached (not run: the product owner decided not to open a pull request yet)" (Record 26, PO-B; design PO-4; asked
  again only if the owner raises it). Stands instead: the YAML parses (I13
  step 5) and the local parity run reached every step (I13 steps 3, 4). **How far that goes (Amendment A9):** the parity runs were mostly up to date (159 of
  173 tasks, and all 56), so they show that the tasks exist and are reached. The tasks last ran from a clean tree in WP(12), and run so again
  in I14b's pass, with `--continue`, which the workflow does not have. Not proven: that the Linux runner builds, that
  the new action majors run, that `sdkmanager` works there. REQ-015 AC-18 is **not met** until run. Nothing claims CI
  has run.

## 11. Constraints for the Developer (binding)

1. Run Gradle in the foreground with the tool timeout at 600000 ms on every call, never with `MSYS_NO_PATHCONV=1`, never
   while another build is in progress (`gstate`, 4.0; an idle daemon is not one, ruling 96).
2. If the tool moves a run to the background by itself, wait for its completion notice; never poll; start nothing else;
   read the result from the log's `exit=` line (4.L). A run cut off without `exit=` is D93: stop. Process checks use
   `gstate`; never kill a process or stop a daemon (D92).
3. No background or detached shells, no `&`, no `sleep` or polling loops, no helper agents for shell work, no heredocs
   for editing (Write and Edit tools only); keep shell activity modest (no loop that starts hundreds of processes).
4. Never call `diff` or `cmp`, although both are on the machine again; `unzip` and `zipinfo` are not (ruling 100): read
   archives with `r8_check.py zip-list` and `zip-read`. Compare with `git -c core.autocrlf=false diff --no-index` (`--quiet`, `--numstat`, `--stat`)
   or `sha256sum`. On "bash.exe … not found", a vanished tool or a process killed without a visible reason: stop and
   report; restore nothing from quarantine, add no exclusion, work around nothing.
5. Raw logs, copies, pristine files and commit messages stay in the work folder outside the repository; only filtered
   evidence (via `sanitize.py`) enters `$W`; every evidence file passes `scan.py` before `git add`.
6. Timestamps from `date -u`, never typed. No e-mail address, host name, user name or user-profile path in any
   repository file.
7. **Commits:** one local commit per increment by CM with the subject and explicit list of 4.9, on
   `sdlc/modernization-plan`; never `git add -A`, `.`, `-u`, `git commit -a`; never push, amend, rebase, reset, revert or
   force-push; a failure after a commit is a further fix commit (D91). The orchestrator pushes after the reviews.
8. Edit only what section 3 lists (and the pre-specified forced edits under their rows); `gradlew.bat` and every
   generated wrapper file are the generator's; no edit to `gradle/gradle-daemon-jvm.properties`, `settings.gradle`,
   `gradle.properties`, `k9mail-vendored/`, `app/lint.xml`, `app/lint-baseline.xml`, `app/proguard-rules.pro`,
   `app/src/main/AndroidManifest.xml`, any file under `app/src/test` (the probe is copied in and deleted, never edited
   in place or committed; **exceptions by blob:** I7a's six files, Amendment A8, and the six files with comment-only edits of I14-fix, A11.1), `.claude/CLAUDE.md`.
9. Verification stays on: no `<trust>` entry, no `verify-metadata` change, no hand-edited checksum, no wholesale
   regeneration, no hand-deleted entry; only VMP writes the file.
10. No `@Ignore` or `Assume`; no assertion loosened; no JaCoCo `minimum`, `limit`, `value`, `includes` or `excludes`
    changed; no floor lowered; `-Werror` never removed; no `-Xlint:-…` suppression.
11. Nothing downloaded by hand from anywhere; the build's own downloads from its configured repositories, the wrapper's
    distribution download and Robolectric's resolver are the normal path. A re-download that verification accepts is
    not a stop (ruling 81, D104); a verification failure is; new entries come only from this plan's writer passes.
12. No device, emulator or adb command (section 10 is the orchestrator's). `Pixel_10_Pro` is never touched.
13. Do not touch the other work in the checkout: `sdlc/.skill-*`; other stories' folders and files; `sdlc/artifacts/stories/**`;
    the decision appendix; any design, requirement, contract or change record; the story file, this plan and the gate
    reports. The orchestrator may commit documents while you run; changes outside this story's paths are recorded if
    noticed and are never a reason to stop.
14. A fallback trigger, a "stop" row or anything the plan does not cover: stop, record verbatim, report. Never decide a
    scope question yourself.

## 12. Quality Attribute Coverage (ISO/IEC 25010)

| Attribute | How this story serves it |
|-----------|--------------------------|
| Functional suitability | No production behaviour changes (no `app/src/main` edit expected); correctness is guarded by the unchanged suite, the case list equal at every increment, the F-1 rule and six mutations (I5), U-066's exact-list tests (I7) and the manifest invariants of CNTR-005 and BUG-016 (2.9) |
| Performance efficiency | Runtime: none expected (R8 input and kept names compared at every increment). Build: 101 Gradle runs expected, resume checks included, over twelve sessions (section 7), the long ones backgrounded by the harness (4.L); Robolectric 4.18.1 may fetch new `android-all` jars; the verification file grows by an expected several hundred entries; test sandboxes stay at SDK 29 (D6), so no new per-fork memory for a higher level |
| Compatibility | Co-existence with the toolchain the later stories and the Thunderbird libraries need (AGP 9.5 for compileSdk 37, Kotlin 2.4 for Part B); interoperability of Gradle/AGP/KGP outside the vendors' joint ranges is recorded as G1 to G6 with detectors; the debug build installs over the configured app (IC-4) |
| Usability | Not applicable to this story's scope (no UI or user-facing text changes) |
| Reliability | Recoverability: one commit per increment, revert newest-first (D19), the wrapper block restored with a reverted wrapper commit; fault tolerance of the process: write-ahead lines, single-path restores, the resume protocol; maturity: gates and fitness checks at every step |
| Security | Supply chain: verification enforced with an additions-only semantic proof and a group review per increment; wrapper distribution pinned by SHA-256 and the jar compared with its published hash; Gradle 9.9.2's dependency-verification fix; actions move to current majors (SHA pinning recommended, H-8); `android-all` jars recorded with SHA-512 against their checksum files; no secret touched; evidence hygiene by `sanitize.py` and `scan.py` |
| Maintainability | Analysability: one version per commit, a compatibility record that tells a future upgrade an expected warning from a defect, stale comments corrected (I14); modifiability: unblocks S3, S4 and Part B; testability: the probe and the per-class coverage records |
| Portability | JDK 25 kept; the Windows `gradlew` block preserved and proven; the CI Linux runner checked by Q-10 and the parity run (IC-6 not claimed); bytecode targets 17 and 8 unchanged |

## 13. Artifacts Consulted

| Artifact | Path | Purpose |
|----------|------|---------|
| U-071 story | `sdlc/artifacts/build/sprints/sprint-025/U-071-build-toolchain-and-test-tooling-latest-stable.md` | Read in full: SC-1 to SC-9, AC-1 to AC-24, IC-1 to IC-6, targets, Affected Code, Technical Context, Scope Concerns, rulings |
| DES-MODERNIZATION-014 | `sdlc/artifacts/design/modernization/DES-MODERNIZATION-014-toolchain-runtime-libraries-platform-level-design.md` | Assumption Ledger `:228-256`; D1 and D1a `:351-460`; D2 S1/S2 and N-6 `:532-596`; D3 `:701-793`; D5 to D10 `:882-1140`; D16 to D19 `:1543-1692`; cross-cutting, quality, integration `:1694-1786`; risks, open items, trade-offs `:2027-2132` |
| REQ-MODERNIZATION-015 | `sdlc/artifacts/requirements/modernization/REQ-MODERNIZATION-015-toolchain-and-test-tooling-latest-stable-minsdk-23.md` | Read in full (AC-13 as amended) |
| CR-015, CR-016 | `sdlc/artifacts/build/change-records/CR-015-*.md`, `CR-016-*.md` | Status (both `implemented`); CR-016 Amendment 1 `:537-588` |
| Research | `sdlc/artifacts/build/research/2026-11-21-latest-stable-versions.md` | Read in full: versions, C1 to C21, §3.2, §6 |
| REQ type standard | `sdlc/artifacts/requirements/` | None with `type: standard` (as U-068 found; no new file since) |
| U-068 plan, review, log, evidence | `sdlc/artifacts/build/sprints/sprint-024/U-068/{plan.md,plan-review.md,implementation-log.md}`, `evidence/I5-*`, `evidence/tools/*` | Model; blockers to avoid; measured figures (L14); invariant values; tools |
| U-069 plan | `sdlc/artifacts/build/sprints/sprint-024/U-069/plan.md` (`:40`, `:61`, `:944-966`, `:785-811`, `:1505-1526`) | Rule 15 edits, `ic1_…`, the worker floor |
| U-070 plan, U-074 story | `sdlc/artifacts/build/sprints/sprint-024/U-070/plan.md` (searched); `sdlc/artifacts/build/sprints/sprint-025/U-074-cancelled-run-is-not-reported-as-a-failure.md` (AC-2, AC-3, AC-11, AC-16, Affected Code) | Overlap with NEW3 and the build files |
| U-067 plan, mutation log | `sdlc/artifacts/build/sprints/sprint-023/U-067/plan.md` (`:296-316`, `:753-972`), `evidence/mutation-log.md`, `evidence/I7-kotlinc.txt` | Mutation texts, expected sets, KC form, warnings |
| U-060 plan, log, retro, evidence | `sdlc/artifacts/build/sprints/sprint-017/U-060/plan.md` (`:59`, `:637-746`), `implementation-log.md`, `sprint-017/retro.md`, `evidence/{after-ksp-files.txt,after-deps-releaseRuntime.txt,c2-configuration-diff.txt}` | Wrapper, block, writer, proof script, KSP and classpath methods |
| U-063 tools and story | `sdlc/artifacts/build/sprints/sprint-020/U-063/evidence/tools/*` (five read), `U-063-tls-socket-factory-characterisation-tests.md` (IC-11) | Tools; the probe form |
| Build files (committed blobs) | `build.gradle`, `app/build.gradle`, `gradle/wrapper/gradle-wrapper.properties`, `gradlew` (`:80-160`), `.github/workflows/ci.yml`, `gradle.properties`, `gradle/gradle-daemon-jvm.properties`, `settings.gradle`, `k9mail-vendored/build.gradle` (searched), `metadata/build.gradle`, `app/src/test/resources/robolectric.properties`, `gradle/verification-metadata.xml` (header, counts) | Read via `git show` at `c8e98a7f`/HEAD (L1) |
| Sources | `service/BackupWorker.kt`, `RestoreWorker.kt` (check lines), the four Risk 9 files (the lines), `DefaultTrustedSocketFactoryJdkProviderTest.java` (`:140-200`), TLS test names (searched) | Mutation anchors, Risk 9, TLS guards |
| Documents | `sdlc/artifacts/engagement/code-location.md` (full), `.claude/CLAUDE.md:31` | I14 edits; H-3 |
| Local caches | the Gradle module cache and wrapper distributions (listings); cached `monitor-1.8.0.aar`, `mockito-core-5.24.0.pom`, `hilt-android-2.60.1.pom`, `hilt-work-1.2.0.module` | L12, L13 (no path recorded) |
| Iteration 2: gate reports | `sdlc/artifacts/build/sprints/sprint-025/U-071/{plan-review.md,contract-verification.md,expert-depth-check.md}` | Read in full (the depth check's criteria 3 and 8 in full, the rest by section) |
| Iteration 2: supplement | `sdlc/artifacts/build/research/2026-11-21-u071-quote-supplement.md` | Read in full: Q-1 to Q-12 and the ruling on AC-3's form |
| Iteration 2: rulings | story Implementation Notes (Record 17, Record 19 rulings 48 to 51, ruling 47); decision appendix Record 20 and ruling 57 (`sdlc/artifacts/build/feasibility/U-062/thunderbird-mail-libraries-feasibility-analysis.md:2459-2495`) | SC-P1 to SC-P5, the `worker` floor, the devices |
| Iteration 2: U-069 plan iteration 3 | `sdlc/artifacts/build/sprints/sprint-024/U-069/plan.md` (`:124`, `:1038-1056`, `:1572`) | Rule 15 texts after Amendment A4 (floor 0.90, 10/10) |
| Iteration 2: R8 and resource evidence | U-068 `evidence/I0-configuration.txt`, `I5-configuration.txt` (headers, the hilt-work, hilt-android, work-runtime, protobuf, aapt and AGP-default sections), `I5-manifest-*.txt`; the current `app/build/outputs/mapping/release/` listing, `seeds.txt`, `usage.txt` (formats), the two APKs via `aapt2 dump resources` and `dump xmltree`; `app/src/main/res/xml/backup_descriptor.xml` and `app/proguard-rules.pro` at HEAD | L26, L27, `r8_check.py` |
| Amendment A3: rulings and research | decision appendix Records 24 to 30 (`sdlc/artifacts/build/feasibility/U-062/thunderbird-mail-libraries-feasibility-analysis.md:2557-2692`); `sdlc/artifacts/build/research/2026-12-22-dependency-verification-gap.md`; DES-MODERNIZATION-014 D5 (`:890-936`) | Rulings 80, 81, 84, 96 to 100, 104; the writer pass |
| Amendment A3: predecessor plans | `sdlc/artifacts/build/sprints/sprint-024/U-075/plan.md` (2.7, 3.1 to 3.3, 5.3), `sprint-024/U-080/plan.md` (3, 4.9, I0), `sprint-025/U-074/plan.md` (2.8, 3, 5, I6, 10), `sprint-025/U-079/plan.md` (2, 5.2, I0, 9) | Start text, counts, later cases |
| Amendment A3: committed state | HEAD `9e9c700e`: `git show` of the build files, the verification file, the four Risk 9 files; blobs `3f2f0c76…`, `9be01b15…` | Counts, drift, anchors |
| Amendment A4 | `sdlc/artifacts/build/sprints/sprint-025/U-071/implementation-log.md` and `evidence/{I0-probe,I1-wrapper-run1,I1-gradle-version-run1}.txt`; story AC-6, AC-12, AC-17; `gradle/wrapper/gradle-wrapper.jar` at HEAD (`Install`, `WrapperExecutor`); `platforms/android-35/android.jar` (`Provider`, `SSLContext`, `SSLParameters`, `SSLSocket`); decision Record 32 (ruling 116) | The four points of A4 |
| Knowledge | plugin cache `knowledge/standards/expert-exceeding-depth.md`, `truth-and-accuracy.md` (preloaded), `templates/build-artifacts/build-plan.md` | Quality bar, template |

## 14. Criterion-to-Step Map

| Criterion | Step | Evidence |
|-----------|------|----------|
| SC-1 to SC-9 | I0 step 1 | `I0-start.txt`, log |
| AC-1 (a)-(l) | I0 steps 1-10 | `I0-*` (gates, `gradle-version`, count, totals, coverage and inventory, manifests, kept names and configuration, KSP list, lint and baseline count, apk (`so`), javap, deps, vm-counts) |
| AC-2 | 2.1; I0 step 11 | log (D1a table); `$SUPP` |
| AC-3, AC-4 | 2.2; I0 step 11; I14 step 8 | `compatibility-record.md` |
| AC-5 | 2.4; rows D35, D54 | log; `I<k>-warnings.txt` ("not triggered") |
| AC-6 | I1 | `I1-*`, `gradlew_block.py` output |
| AC-7 | I2 | `I2-*` (or `I2-moved.txt`) |
| AC-8 | I3 | `I3-*` |
| AC-9 | I4 | `I4-*` |
| AC-10 | I5, 4.M | `I5-*`, `mutation-log.md`, `mutations/*` |
| AC-11 | I6 | `I6-*` |
| AC-12 | I7a, I7 (Amendment A8), 4.P | `I7a-*`, `I7-*`, `tls-injection-log.md`, `I0-probe.txt`, `I0-android-all.txt` |
| AC-13 | I8 to I11 | `I8-*` … `I11-*` |
| AC-14 | I12 | `I12-*` |
| AC-15, IC-3 | I13 | `I13-*` |
| AC-16 | I14 steps 1, 5 | `I14-checks.txt`, `I14-sweep.txt` |
| AC-17 | VMP at I2-I12 (I1 under D25); I4-I7, I14 DEP; I14 step 4; I14b | `I<k>-{writer,vm-proof,vm-added,enforced}.txt`, `I<k>-deps-*`, `I14-vm-proof.txt`, `I14-final-*`, `I14-cold-meta.txt`, `I14b-vm-proof.txt` |
| AC-18 | every G; L at I0, I3, I12 | `I<k>-gates.txt`, `-warnings.txt`, `-kotlin-warnings.txt` (from I6 on), lint files, `gradle-version` files |
| AC-19 | I0 step 1; every EV-T; I14 step 6 | `I0-start.txt`, `I<k>-junit-totals.txt`, `-cases.txt`, log |
| AC-20 | every EV-T, CMP; I14 step 2 c | `I<k>-coverage.txt`, `-jacoco-*`, `I14-checks.txt` (final inventory), `I14-final-checks.txt` (vii) |
| AC-21 | every EV-B, CMP | `I<k>-compare.txt` |
| AC-22 | I14 steps 5, 7 | `I14-sweep.txt`, `I14-final-checks.txt` |
| AC-23 | every CK; I14 step 7 | `I<k>-checks.txt`, `I14-final-checks.txt` |
| AC-24 | CM(1)-CM(14), with I7a and I14b | `I14-final-checks.txt` (ii), hand-off |
| IC-1 | I14 step 3 | `I14-deps-*` |
| IC-2 | I1 steps 7-8; I14 steps 2, 5 | `I1-wrapper.txt`, `I1/I14-gradle-version.txt`, `I14-sweep.txt` |
| IC-4 | 10.1 (orchestrator) | `IC4-launch.txt` |
| IC-5 | 10.2 (orchestrator; Record 20) | `IC5-devices.txt` |
| IC-6 | 10.3 | log ("not reached (not run: the product owner decided not to open a pull request yet)") |
| Contract-bearing R8 clauses (CNTR-003, -004, -005; DES-008) | EV-B, CMP, 2.10 at every increment | `I<k>-r8.txt`, `-configuration-norm.txt`, `-seeds-core.txt`, `-kept-names-all.txt`, `-backup-descriptor.txt`, `-compare.txt` |

## Verdict

**PASS (iteration 3 with Amendments A1 to A6; D42's I3 condition and D39 are ruled: rulings 130 and 131, decision appendix, Record 37).** The story can be built as written, after U-068, U-069, U-070,
U-075, U-080, U-074 and U-079. The supplement supplies Q-1 to Q-17 in the ruled form (Q-18 optional, not fetched); 2.11 states what Q-13 and
Q-14 change at I3 and which differences are recorded or stop. Ruling 58 is carried with a checker mode that lists every
changed seeds line with its pattern (D42, 2.10). Every fact the plan relies on was read in this
session from committed blobs, the research and its supplement, the design, the earlier stories' plans, logs and
evidence, the current build outputs (read-only), or the local caches (L1 to L27); every fact that needs Gradle, AGP,
Kotlin, KSP, Hilt, Robolectric, JaCoCo, R8, lint or a device is a `needs_check` with its step and decision rows (N1 to
N22; D1 to D114), and the plausible-only claims (P2 to P6) carry no step. Every finding of the three gates is taken up
(Iteration 2 and Iteration 3 tables; one depth-check could-item, dropping ENF, declined with the design's reason).
Iteration 3 read no build output under `app/build` (another agent's Gradle run was live); the release-dex worker-name
count is therefore not verified and is record-only. The plan:
- re-resolves the nineteen rows on the planning date (no row moved) and resolves the supplement's two facts under D1a:
  AGP stays 9.5.2 with F1 9.5.1; Kotlin 2.4.21's documented maxima are gap G2, F2's reason (2.1);
- compares the release build at six levels (R8-1 to R8-6) so that ruling SC-P1 can be applied section by section while
  the contract-bearing rules, members and manifest classes stay hard stops (2.10);
- keeps the design's order, the two pre-specified moves, F1 to F5 under the stricter stop-and-report ruling, and one
  local commit per increment with explicit, derivable file lists checked to exist and to equal the staged set;
- gives every edit as exact text, simulated on the start-state blobs with every expected line and hunk count derived
  (L11), and re-checked at I0 with a stop row;
- regenerates the wrapper twice so the jar is 9.9.2's own, and proves the Windows block byte for byte with a tool;
- applies D5 at every dependency increment with the U-060 proof as arbiter, never `diff`;
- re-runs U-067's six mutations at I5 under a write-ahead protocol that tolerates U-070's and U-074's later tests;
- states coverage margins from measured values, including the `worker` package's one spare line at floor 0.90;
- plans twelve sessions with clean boundaries, a resume check against this story's newest commit, and a procedure for
  runs longer than the tool limit.
SC-P1 to SC-P8 are ruled and carried. No scope concern is open; the orchestrator may be asked for a decision only on a
`seeds-core` difference at I3 or an R8 difference at I3 that 2.11 does not explain.

## Phase Completion Report
---
story_id: "U-071"
phase: "planning"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-071/plan.md"
story_status: "in-progress"
current_build_phase: "planning"
errors: []
notes: "Amendment A11 (2026-12-23, after the reviews; ruling 160): I14-fix also corrects eleven test comments in six files, runs the full gate and has 19 files (correction 1: B-15, O-62 to O-66; searches in A11.9); H-6, H-12, H-14, H-16 and R27 corrected, H-17 to H-21 new; the checksum comparison prepared for the orchestrator (A11.7); 17 commits and 101 runs unchanged. Amendment A10 (2026-12-23, before I14b; ruling 158): four coverage notes of app/build.gradle corrected by comments only, in a commit of their own (I14-fix, 4 files); 17 commits, 101 Gradle runs expected, twelve sessions; H-16 lists the outdated documents. Amendment A9 (2026-12-23, before I14): I14 checked step by step against the committed evidence; the documents and gates come first (I14), the complete pass last (I14b); one new tool, final_check.py (blob 868d904b); 91 Gradle runs made, 99 expected; two points to rule (A9-R1, A9-R2). Amendment A8 (2026-12-22, ruling 148) is in force after its plan-review re-check: I7 stopped at D72 because Conscrypt 2.8.0 refuses the MD5 self-test of Oracle's JDK and no longer supports TLS 1.0 and 1.1; the TLS tests are repaired in commit I7a on Robolectric 4.15.1, then I7 is repeated, with six failure injections; 97 Gradle runs, ten sessions. Amendment A7 (2026-12-22, during implementation; rulings 140 to 142): compiler-generated classes, compiler warnings read from the writer pass, and the bound for `activity`, all decided by the new inv_check.py (blob 522ea48b) in CMX from I6 on; no Gradle run added (86 planned, 87 with one repeat at I5). A6 correction 3: plan-review B-14, O-46, O-48 and O-49 taken. A6 correction 2 (2026-12-22): plan-review B-13, O-44 and O-45 taken; the complete pass records its start and end in the story's log and needs a quoted brief line of the day (ruling 138); I4's findings added (R27, H-12, the start time at IC-4, renamed service entries, the limit for `activity`); no tool file changed. A6 correction (2026-12-22): plan-review B-11 and B-12 and O-41 to O-43 taken; every repeat of a Gradle run passes `again`, the complete pass has its own one-shot guard `wpfgo`, `quiet12` accepts only a full UTC time; no tool file changed. Amendment A6 (2026-12-22, during implementation; ruling 136): writer passes of I4 to I12 without a forced refresh, one complete refreshed pass in I14 step 0 after twelve quiet hours; a refusal by a repository ends the session (D110); cold_meta.py (new, blob dce2a406) names missing metadata entries offline at each increment; one work folder (ruling 133); lint rule ids by ruling 134 (D113); I4 is repeated in session B3; 86 Gradle runs, nine sessions, one refreshed run to come. Amendment A5 (2026-12-22, during implementation): I3's four stops analysed; r8_check.py reads AGP 9.5's headers (28 of 28 sections equal) and gains same-text, cov-diff and seeds-listed (blob e51fd0a2); D42's I3 condition and D39's coverage rule are adopted (rulings 130 and 131, Record 37); A5 correction: plan-review B-10 and O-34 to O-38 taken; session B resumes at CMP(3) without repeating WP and G; 81 Gradle runs, eight sessions. Amendment A4 (2026-12-22, during implementation): I1 step 4 and D18 decide on dist_proof.py (the wrapper jar's own check, run offline) instead of a hash of an archive the wrapper deletes; the first attempt's three files are kept by name and hash; every restore of a build file goes through rs; the probe compiles and is repeated on the start state; 80 Gradle runs, seven sessions. Amendment A3 (2026-12-22): unzip replaced by r8_check.py zip-list and zip-read (ruling 100); writer passes use --refresh-dependencies (ruling 84) with an also-trust=0 check; verification baseline 808/1468/3/0; accepted re-downloads (ruling 81) and idle daemons (ruling 96) are not stops; start state updated for U-075, U-080, U-074 and U-079, all anchors match once on the predicted text; IC-6 not run by the owner's decision; self-test in the A3 section. A3 correction (2026-12-22): plan-review B-9 fixed (tool outputs removed before each use in 2.10, EV-B, EV-T and I7 step 6), O-26 to O-29 and contract-verification O-17, O-19, O-21 taken, r8_check.py blob stated; SC-P7 and SC-P8 ruled, none open. Amendment A2 (ruling 65): B-8 fixed (r8_check.py section writes LF; the jar side keeps tr -d '\\r'); B-8 reproduced with the A1 tool (exit=1) and fixed with the A2 tool (exit=0) on U-068's committed configuration against the cached dagger-2.59.2.jar; every A1/A2 command self-tested end to end in Git Bash (13 cases) and every other Python-vs-shell comparison listed with its line endings (no further false stop found; one fresh-checkout note recorded). Amendment A1 (ruling 64): plan-review B-7 fixed with contract-verification O-13 (r8_check.py services; I<k>-services.txt at every increment; PAIR lines in original names equal at I0, <p> and I3, a difference stops); plan-review O-21 to O-24 and contract-verification O-14 to O-16 and the :1638 note taken up, none declined; tools re-tested in scratch on synthetic APKs, mappings and seeds inputs and on U-068's committed configuration; no build output read. Iteration 3: plan-review B-6 (ruling 58) and O-12 to O-18, contract-verification O-6 to O-12, the depth check's should-items and four of its five could-items taken up (Iteration 3 table); dropping ENF declined (design D5 step 6 binds it). r8_check.py gains seeds-diff and closure counts, re-tested on U-068's committed configuration evidence and synthetic seeds inputs in scratch. Q-13 to Q-17 carried (2.11: repackaging and the -keepattributes wildcard at I3; no -dontrepackage or keep rule). BUG-029 fix story placed before this story at I0. No new quote item needed (Q-18 optional). 71 Gradle runs in the increments plus 5 resume checks (76), six sessions, unchanged. No Gradle, build, test, device or network step was run in planning; no build output was read in iteration 3."
---
