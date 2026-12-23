---
artifact_type: gate-result
gate: contract-verification
gate_id: "contract-verification"
checkpoint: plan-gate
story_id: "U-078"
verdict: PASS
severity: blocking
iteration: 1
agent: "Solution Architect (separate instance)"
timestamp: "2026-12-23T00:18:00Z"
artifact_reviewed: "sdlc/artifacts/build/sprints/sprint-025/U-078/plan.md (iteration 1 with Amendment A2, blob 141169fcdc25815756bb104b86d45542495179ee)"
base_commit: "30e47603"
blockers_count: 0
earlier_records:
  - "2026-12-23T00:10:00Z: FAIL, 1 blocker (B-1), on Amendment A1, blob ae7c1253f4e6070998e648b11383546e869c0aba, at 818ebb06"
contracts_checked:
  - CNTR-MODERNIZATION-004 (v4, approved)
---

# Gate Report: contract-verification — U-078

## Re-check of Amendment A2 (2026-12-23)

Verdict: **PASS**. B-1 is closed and no blocker is open. One explanatory sentence in the story's second correction is not
quite true; the orchestrator corrects it (point c). The README text does not change.

**(a) The texts are equal: yes.** Compared by script: plan 3.2 equals the tool's text; its first paragraph equals AC-2's, and
its second equals the paragraph "as built" in the story's second correction, word for word. AC-1's string is unchanged (225
characters). The edits, computed in memory on `HEAD`'s files, give the planned start and end blobs for all 26 files, one
README hunk `@@ -308,4 +308,12 @@` and numstat `12 4`. The tool's blob is the plan's (`84e23b34...`); apart from the README
text, its end blob and one header line, the tool is the one checked before. No file under `app/` and not `README.md`
changed between `818ebb06` and `30e47603`.

**(b) The paragraph is true for every setting: yes.**

| Setting | Finding |
|---------|---------|
| 1 minute, 3 minutes | The delay is over before the next trigger period ends, so the bound of about 15 minutes holds; longer holds are covered by the sentences on Android and on Wi-Fi. See (c) |
| 30 minutes, 1 hour | A trigger can fire while the backup still waits and replaces it (`WorkManagerScheduler.kt:145-153`, INV-1). The new sentence says so and gives no upper bound |
| Never | No content trigger is registered (`App.rescheduleJobs()`) and `scheduleIncoming()` returns `null`, so there is no incoming backup to be late. Nothing in the paragraph claims one |

U-076 leaves `scheduleIncoming`, the trigger and `networkConstraints` alone, and U-077 removes a receiver that gets no
broadcast, so this holds after both.

**(c) The planner is right; the story's note is not.** During the delay itself a restart cannot happen with 1 or 3 minutes.
Afterwards it can: a backup whose delay is over but which Android still holds, or which waits for a network, is still
pending. The trigger has no network constraint, so it can fire then, and `REPLACE` starts the 1 or 3 minutes again.

- **How much it adds:** at most the 1 or 3 minutes, counted from the moment the backup could otherwise have run, provided
  that condition (quota or network) lasts that long. The next trigger is about 15 minutes away, so it does not repeat within
  that time.
- **The README stays true.** Its sentence speaks of "during the wait" and does not say that other settings never restart. The
  hold and the wait for Wi-Fi, to which this adds, are described in the same paragraph.
- **The story's sentence to correct:** "With the 1-minute and 3-minute settings this cannot happen, because new messages are
  noticed at most about once every 15 minutes." Proposed:

  > With the 1-minute and 3-minute settings the wait is over before new messages can be noticed again. Only a backup that is
  > then still held by Android, or still waiting for a network connection, can be replaced; that adds at most about 1 or 3
  > minutes once it could run, and the README already describes such longer waits.

- Row (g) of the claim table is right in substance. It names only Wi-Fi; with "Require Wifi" off the same happens while there
  is no connection at all. This is a matter of wording, not a blocker.

**(d) AC-5 (b) now shows its claim: yes.** Row (b) states that the bound holds for one message at each delay and, for the two
long delays, only together with row (b2). Row (b2) cites the trigger's call, the replacement with the full delay, INV-1 and
INV-4, and the delays offered. I0 step 3 looks for the replacement call and prints the five values; row D4 stops the
developer if the code no longer does what the table says. Section 11 says openly that the restart was read, not observed.

**Earlier observations.** O-2 is done (`contracts_verified`). O-1 is still open: the plan cites rulings 112 and 114 as Record
32, but the decision appendix in the working tree has no Record 32 yet. It must be written before the build.

**Not verified in this re-check:** Gradle, tests, device, network, and the device commands with the stand-in (S17, S18).

---

*First record, on Amendment A1, unchanged:*

Verdict: **FAIL**, with one blocker (B-1): one README sentence is not true for two of the four incoming delays. The
wording comes from the story, not from the planner, so the orchestrator must rule on it, as with ruling 112. The rest of
the plan conforms: every criterion has a step, no contract is contradicted, and the edit tool works.

## 1. Blocker

**B-1. The README's 15-minute bound is wrong when the incoming schedule is 30 minutes or 1 hour (AC-5 (b)).**

Sentence (plan 3.2, story AC-2): "SMS Backup+ notices new messages at most about once every 15 minutes, so a backup can
start up to about 15 minutes later than the incoming schedule."

- Each trigger run calls `scheduleIncoming()` (`BackupTriggerWorker.kt:68`). That enqueues `INCOMING` with
  `ExistingWorkPolicy.REPLACE` and the full delay (`WorkManagerScheduler.kt:145-153`), so a pending backup is dropped and
  the wait starts again. The contract requires this (INV-1, INV-4).
- The trigger can fire every 15 minutes. With a delay of 1 or 3 minutes the backup has started before the next trigger.
  With 30 minutes or 1 hour (`arrays.xml:92-108`) it is still pending.
- Example, 1 hour: message A is noticed at 0:00, message B at 0:50. The backup starts at 1:50, 50 minutes later than the
  schedule for A. While messages keep coming there is no upper bound from this path. A regular backup may take A earlier,
  but the text rightly does not promise that.
- BUG-025 knows the effect ("A conversation in which messages come faster than one per delay postpones the backup until a
  pause of one delay", Suggested Approach, ruling 1, item 7) and says the 15-minute period hides it. It hides it only for
  delays shorter than the period.
- The story (AC-5 (g)) and the plan (5.1 (g)) leave the restart out on purpose, but do not notice that this makes (b)
  untrue for the longer delays. Plan 5.1 marks (b) "yes" without testing it against the four delays.

This was read from the code and the contract; it was not observed on a device. The owner's setting was 1 minute in the
record of 2026-11-21, where the sentence is true. AC-5 is about the text, and the README speaks to every setting.

**Proposed change** (one sentence added after "... later than the incoming schedule."):

> With a schedule of 30 minutes or 1 hour, a further message noticed during the wait starts the wait again.

If accepted: a dated correction under AC-2 and in AC-5 (b) and (g); plan 3.2, `R_NEW`, the README end blob, the tool blob,
the README numstat and hunk, claim rows 5.1 (b) and (g); self-tests S1 to S3, S8, S9 and S15 again. The owner is told, as
with ruling 112. The other way out is a recorded ruling that accepts the sentence as it is, with that reason.

The help text (AC-1) needs no change: "or longer, for example if you rarely open the app" leaves the bound open.

## 2. Truth of the new texts

Checked against `HEAD` (`818ebb06`), CNTR-MODERNIZATION-004 v4 and the device record of 2026-12-22, and against U-076 and
U-077 as they will be built.

| Statement | Finding |
|-----------|---------|
| Help: "Wait after an SMS arrives before backing up" | True. `setInitialDelay(incomingTimeoutSecs)`, `:148`. The wait starts when the message is noticed; the next sentence covers that |
| Help: "up to about 15 minutes later than this, or longer, for example ..." | True. Period of 15 minutes (`:116`, `:232-236`); triggers at 17:04:46 and 17:20:44; open-ended |
| Help and README: opening the app lets a held backup run | True for held work (record of 2026-11-21, 07:42:50). It does not end the 15-minute period; the plan says so (section 11), and "held" is a fair word for it |
| Help and README: tap Backup to back up now / at once | True. `scheduleManual`: `Constraints.NONE`, no delay |
| README: "waits about 3 minutes after an incoming SMS before it starts a backup" | True together with the paragraph after it |
| README: "notices new messages at most about once every 15 minutes" | True. The first message after a registration is noticed at once, which "at most" allows |
| README: "so a backup can start up to about 15 minutes later than the incoming schedule" | **Not true for 30 minutes and 1 hour: B-1** |
| README: "If you rarely open SMS Backup+, Android can hold ... for longer" | True. After the cold boot the jobs were held for the whole window, bucket NEVER; no figure is claimed |
| README: "With "Require Wifi" on, a scheduled backup also waits for a Wi-Fi connection" | True for the incoming (`:146`), regular (`:187`) and boot (`:274`) requests. Manual and broadcast runs have no constraint and are not claimed |

**After U-076:** its `registerRegular` keeps `networkConstraints(REGULAR)` for both paths, and it leaves
`scheduleIncoming`, `scheduleContentTrigger` and `networkConstraints` alone (its section 3.5). No sentence changes truth.
**After U-077:** the trigger is the one incoming path. The receiver gets no broadcast today, so nothing changes in fact.
B-1 exists before and after both.

**The 641 seconds** run from Home to the backup's start; from the SMS (17:11:07) it was 638 seconds. The plan reads the
figure correctly.

## 3. Criteria

| Criterion | Step and evidence | Result |
|-----------|-------------------|--------|
| AC-1 | 3.1; I1 `end` (exact value, one line) | Covered |
| AC-2 (as corrected) | 3.2; I1 `end`, one hunk | Covered; the wording is subject to B-1 |
| AC-3 | I0 step 2, I2 step 4 (both searches) | Covered |
| AC-4 | 3.3; I1 numstat; I2 steps 2 and 4 | Covered; `end` compares each whole file, so line endings and encoding are included |
| AC-5 | I0 step 3; table 5.1 | **Step present, but row (b) does not show the claim: B-1.** Row D4 would rightly stop the developer |
| AC-6 | `end` (rest of the README unchanged); reading | Covered |
| AC-7 | I2 step 4: 26 files, only modified, must-not-change list | Covered |
| AC-8 | I0 steps 4 and 5; I2 steps 1 and 3 | Covered; a green lint at the start depends on U-072, and D5 stops if it is not |
| AC-9 | Count at both ends; test search | Covered; 845 confirmed at `818ebb06` |
| AC-10 | Device check, orchestrator | Covered, including the locale, build type, level and date |
| Integration | `preferences.xml:198` resolves (`end`, gate, APKs) | Covered; "not applicable" is right |
| BUG-025 AC-4 (Option S), AC-5, AC-11 | Text; 5.1; gate | AC-4 and AC-11 covered; AC-5 subject to B-1 |

## 4. Contracts, design and requirements

- **CNTR-MODERNIZATION-004 v4 (approved):** not contradicted and not edited. It fixes the 15-minute period and the delay
  (unique-name table, INV-4, Rule 5) and gives no bound on how soon a message is backed up. `integration_contracts: []`
  is right: no component boundary changes.
- **Localisation:** the requirement and design folders and the contracts were searched for "translation", "locale" and
  "localis"/"localiz". **No requirement or contract obliges the app to keep or complete translations.** Three texts touch the
  subject, and none is contradicted: DES-MODERNIZATION-002 `:565` lets strings fall back to the default locale;
  DES-MODERNIZATION-013 I4 changes all locale files in one commit; REQ-MODERNIZATION-018 AC-1 removed strings from every locale.
  Other hits mean exception translation or `LocalizableException`.
- **Type "standard":** no requirement has it.
- **What must stay:** titles, other strings, arrays, `preferences.xml`, `CHANGES`, the other README answers and the lint
  files are untouched.

## 5. Check of the tool

The tool was extracted from the plan and run on a copy of `HEAD`'s files outside the repository.

- Blob `7aa9ff6f...`, equal to the plan's.
- `start`, `apply` and `end`: `mismatches=0`, no `NOTE`, `missing 0` of 227.
- Numstat 24 times `0 1`, `1 1`, `11 4`; README hunk `@@ -308,4 +308,11 @@`.
- The tool's texts equal the story's AC-1 (225 characters) and AC-2 with ruling 112's word.

## 6. Observations (not blockers)

- **O-1.** Ruling 112 is cited in the story and the plan but has no row in the decision appendix yet (the last is 111). For
  the orchestrator's next record.
- **O-2.** `contracts_verified: []` in the plan's front matter understates the work: 5.1 and section 8 rest on
  CNTR-MODERNIZATION-004 v4. Name it there when the plan is amended.

## 7. Not verified

No Gradle run, test, device or network. Not checked: `aapt2` steps, the tool's `apk` and `ui` modes, the lint state after
U-072, the restart of the wait on a device (B-1 is read from code), and the WorkManager library sources (BUG-025's reading
is relied on).
