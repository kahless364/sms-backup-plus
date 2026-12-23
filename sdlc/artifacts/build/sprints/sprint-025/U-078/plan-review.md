---
artifact_type: gate-result
story_id: "U-078"
gate: plan-review
gate_id: "plan-review"
checkpoint: plan-gate
verdict: PASS
iteration: 1
amendment: "A2"
agent: "Solution Architect (separate instance, plan-review)"
timestamp: "2026-12-23T00:16:36Z"
artifact_reviewed: "sdlc/artifacts/build/sprints/sprint-025/U-078/plan.md"
artifact_blob: "141169fcdc25815756bb104b86d45542495179ee"
base_commit: "30e47603"
blockers: 0
observations: 1
superseded_iterations:
  - iteration: 1
    amendment: "A1"
    verdict: FAIL
    timestamp: "2026-12-23T00:10:00Z"
    artifact_blob: "ae7c1253f4e6070998e648b11383546e869c0aba"
    base_commit: "818ebb0661bce82605a56fd41f71bd84b9fff456"
    blockers: 1
    observations: 7
---

# Gate Report: gate-result — U-078

## Gate: plan-review @ plan-gate

Verdict: **PASS** (iteration 1 with Amendment A2, delta re-check; no open blocker, 1 new observation)

## Amendment A2 — Summary

**B-1 is resolved.** Device step 5 no longer passes on a stale dump, and the second README correction is applied exactly as the story has it. I found nothing that A2 broke. `app/` and `README.md` are the same at `30e47603` as at `818ebb06`.

## Amendment A2 — Checks

**1. B-1, device step 5.** I took the block from the plan's text and ran it with my stand-in for `adb`. Older files `u078-ui.xml` and `u078-ui-<n>.xml`, both with the right texts, were on the "device" in every case.

| Case | Result |
|------|--------|
| Good dump | `mismatches=0`, `ui-exit=0` |
| Dump fails with exit 1 | `ui-exit=1`, no `RESULT` line |
| Dump prints an error with exit 0 | `ui-exit=1`, no `RESULT` line |
| Empty dump | `ui-exit=1`, no `RESULT` line |
| Read fails with exit 1 | `ui-exit=1`, no `RESULT` line |
| Read prints an error with exit 0 | parse error, `ui-exit=1` |
| `rm` fails after a good dump, then two failing dumps | `device-rm-exit=1`, then `ui-exit=1` twice |

Step 6's `rm` removes the local dumps and logs.

**2. The same defect class elsewhere.**
- **Step 2:** the right hash installs. A wrong hash installs nothing and gives `install-exit=1`; so does a failed install.
- **Step 1:** it lists both running emulators by name, and only the name query goes to `Pixel_10_Pro`.
- **Step 3:** the log has a new name per run, and "nothing ran" needs `logcat-exit=0` and lines above 0. Read, not run.
- **Developer steps:** raw logs are truncated by each run, the JUnit folder is deleted before each gate, and the APKs are read only after a gate that ended in `exit=0`.
- I found one weak remainder, O-8 below. It is not a false pass.

**3. The second correction (ruling 114).**
- **Tool:** the extracted blob is `84e23b34dd3ed21d2a1789a214847ac888460722`, as stated. Against the version I reviewed before, only one header line, the README text and the README end blob differ.
- **Run on HEAD's files:** `start`, `apply` and `end` give `mismatches=0` with exit 0 and no `NOTE`. The README blob is `e8204ff7c109ce7d374112a80ff542e04832de9a`. Numstat is `12	4`, `1	1` and 24 times `0	1`; the hunks are as planned.
- **Text:** the second paragraph equals the story's "as built" paragraph and also the blockquote with both corrections; without the second correction it does not. Section 3.2 and the tool hold the same text.
- **Truth:** each trigger run calls `scheduleIncoming()`, which enqueues with `ExistingWorkPolicy.REPLACE` and the full delay. So the sentence is true for 30 minutes and 1 hour. This is read from the code, not observed.

**4. The earlier observations.**

| # | Status |
|---|--------|
| O-1 | Resolved. With the 20th locale file read-only: exit 1, no `RESULT` line, 20 files changed, `end` 12 mismatches; after the restore, `start` and `apply` give 0. I1 now needs both exits 0 and both `RESULT` lines |
| O-2 | Resolved. L2 names the library's `String.format`. With a `%` added to the text, `end` gives 3 mismatches, one of them "the value needs escaping", and exit 1 |
| O-3 to O-6 | Resolved as described in A2's table |
| O-7 | Resolved. `$ADB` and `$SER` are set in device step 1 |

**5. What A2 could have broken.** The claim check of I0 step 3 gives 24 lines, as stated. After the edits the first search gives the four hits of 3.4, with `README.md:315` still right. Numstat, hunk and blobs agree between 3.2, 3.5, I1 and section 10. Self-test rows run again: S1, S2, S3, S8, S17, S19 and S20 in full; S18 for device steps 1 and 2; the claim check of S11.

## Amendment A2 — Observation (does not block)

**O-8: SAN keeps an older evidence file when it refuses.** `sanitize.py` exits 1 without writing if personal data remains, so on a repeated step an older `$E/<name>.txt` would stay. The step's result is read from the raw log, and a stale hash in `I2-apk.txt` can only stop the install, so no false pass follows. For the developer: check that SAN prints `written … lines` each time.

## Amendment A2 — Not checked

As in the first record: no Gradle, lint, test, emulator or phone. How the real `adb` and `uiautomator` report failures is recalled; the stand-in covers failures with exit 0 and with exit 1. I did not run the `apk` mode, `aapt2` or the whole blocks of S15 again, because their code and the `strings.xml` texts did not change. The declined check of the fallback in another language stays "not run", by the orchestrator's ruling.

All scratch scripts of this re-check ran in my scratch folder, behind a guard against the repository (ruling 116). This report is the only repository file I wrote.

---

# First record: iteration 1 with Amendment A1 (superseded; kept as written)

Verdict: **FAIL** (1 blocker, 7 observations)

## Summary

The developer's part of the plan is correct: I ran the edits, texts, blobs and searches, and they give the stated results. The one blocker is in the orchestrator's device check. **Step 5 can pass on a dump that an earlier, interrupted run left on the emulator.** The case is narrow, but ruling 73 makes a possible false pass a blocker. The fix is a few words in one code block; the tool, the texts and the developer's steps need no change.

## Blocker

### B-1: device step 5 passes on a stale dump

**Where.** "Device check for the orchestrator", step 5 (plan `:542-547`).

**What happens.** The step writes to the fixed name `/sdcard/u078-ui.xml` and does not remove an older file first. It deletes only the local copy before reading. Nothing checks whether `uiautomator dump` succeeded. The sequence is:
1. In an earlier run the dump works, but the final `shell rm` does not run or fails (connection lost, step interrupted).
2. In a later run `uiautomator dump` fails, for example with "could not get idle state".
3. `exec-out cat` returns the old file, and `ui` reports `mismatches=0`, `ui-exit=0`.

AC-10 would then be recorded as seen for a screen, and possibly an APK, that was not looked at.

**Reproduced** with a stand-in for `adb` that keeps its files in a scratch folder, and the plan's commands as written:

| Case | Result |
|------|--------|
| Clean device, dump works | `mismatches=0`, `ui-exit=0` |
| Clean device, dump fails | parse error, `ui-exit=1` (correct) |
| Earlier run whose `rm` failed, then a run whose dump fails | **`mismatches=0`, `ui-exit=0`** |

**Fix.** Use a new file name for each run, so that no old file can be read:

```bash
UI="u078-ui-$(date +%s).xml"
MSYS_NO_PATHCONV=1 "$ADB" -s $SER shell uiautomator dump "/sdcard/$UI"
MSYS_NO_PATHCONV=1 "$ADB" -s $SER exec-out cat "/sdcard/$UI" > "$OW/$UI"
MSYS_NO_PATHCONV=1 "$ADB" -s $SER shell rm "/sdcard/$UI"
$X ui "$OW/$UI"; echo "ui-exit=$?"
```

Run as one block. I ran this form with the same stand-in: after a run whose `rm` failed, a failing dump gives `ui-exit=1`. Step 6 must then delete `$OW/$UI`. An `rm -f` on the device before the dump also helps, but only if its exit code is checked.

## Observations (none blocks)

| # | Where | Finding |
|---|-------|---------|
| O-1 | 3.5, D-3, "or none on a mismatch" | This holds for mismatches, not for write errors. With the 20th locale file read-only, `apply` stopped with `PermissionError`, exit 1 and no `RESULT` line, and **20 files were already written**. It cannot pass unnoticed: `end` gave 12 mismatches and a second `apply` refused. The restore command in "Commit and recovery" put the tree back once the file was writable. That section speaks of an "interrupted" run; add "or `apply` ends without a `RESULT` line" |
| O-2 | L2, "No code formats it" | Not quite right. `ListPreference` in `androidx.preference` 1.1.0 passes its summary through `String.format` with the current entry (recalled; its class file does reference that method). The new text has no `%`, and the tool refuses one, so the result is right. The ledger should name this as the reason `%` matters |
| O-3 | `start`, locale check | `git ls-files` sees tracked files only. An untracked 25th folder gave `mismatches=0`; a tracked one (`values-b+sr+Latn`) was refused. The `git status` line in the same I0 block catches the untracked case (row D1) |
| O-4 | I2 step 3 | The step compares the "filtered by baseline" count. If lint prints no such line on a successful or up-to-date run, there is nothing to compare. Exit 0 with `warningsAsErrors true` is the real condition; say that a missing line is recorded, not a stop |
| O-5 | I2 step 4, `git status … \| grep -v '^ M '` | `only-modified-exit=1` would also appear if `git status` itself failed. The `26` and `end-exit=0` beside it make a false pass implausible |
| O-6 | I2 step 2 | `build-tools/36.0.0` is fixed in the path. If U-072 leads to its removal the step fails visibly (row D8) |
| O-7 | Device check | `$ADB` and `$SER` are used but not defined in 4.0. The orchestrator must set them before step 1 |

## What I checked

**1. The tool.** Extracted blob `7aa9ff6fc923614b8b5e29383c696dacb0843e77`, equal to the plan's; read completely. I ran it in a scratch repository with HEAD's files, LF in Git and CRLF in the working tree, as in the real one.

| Input | Result |
|-------|--------|
| HEAD: `start`, `apply`, `end` | `mismatches=0` three times, `edited 26`, 227 used ids, `missing 0`, no `NOTE` |
| Already edited | 26 mismatches, exit 1, nothing written |
| 20th locale file does not match | 1 mismatch, exit 1, no other file written |
| Another default text | 1 mismatch, exit 1, no other file written |
| One LF line in a CRLF file | 1 mismatch, exit 1 |
| 20th locale file missing | `FileNotFoundError`, exit 1, nothing written (all files are read before the first write) |
| Unrelated string changed | `apply`: `NOTE`, exit 0. `end`: 2 mismatches, exit 1 |

All 25 edited `strings.xml` files parse. The deleted line is a complete one-line element in all 24, outside any comment or CDATA block. CRLF, the final newline and the byte-order mark of `values-zh-rTW` are kept.

**2. The texts.** The help text equals AC-1 byte for byte (225 characters). The README paragraphs equal AC-2 with ruling 112's sentence, and differ without it. The README blob is `7c78cd4b982a77cd43a2e2c7448a25e200f1afe8`, as predicted. The text needs no Android escaping: `aapt2` compiled it and returned it unchanged.

**3. Completeness.**
- **Uses of the string:** `git grep` finds 25 definitions and one use, `preferences.xml:198`. There is no `R.string` use and no `getIdentifier` call in `app/src/main`.
- **Locale folders:** there are 24 `values-*` folders with one `strings.xml` each, and no 25th.
- **Other texts:** the AC-3 searches give the plan's list before and after the edits. No other text promises a time.
- **Claims:** the claim check gives 16 lines. `networkConstraints` covers the incoming, regular and boot backups; the button has none. So "a scheduled backup" is true.

**4. Lint.** `MissingTranslation` is `ignore` in `app/lint.xml`. The baseline has 26 entries, none in a `strings.xml` or naming this string, so the deletions cannot make one stale. `ExtraTranslation` reports a translation without a default, and the default stays (recalled). An unused baseline entry is reported as "listed in the baseline file but not found"; U-068's log shows 8 of them beside 33 real errors. That such a line alone does not fail the build is recalled. The before and after comparison depends on what U-072 leaves only through I0: a red lint there stops the story before any edit (row D5).

**5. APK check and device commands.** `sdk_dir.py` and `build-tools/36.0.0/aapt2` exist (2.20). Every command with a device path carries `MSYS_NO_PATHCONV=1`. The device check names only `Pixel_9_Pro`, changes only the app's own setting, and keeps dump and log outside the repository. The log filter in step 3 truncates its file on each run and decides nothing.

**6. Start state.** The old-text check reports each text mismatch and stops. The count is recorded, not a condition (845 today). No step calls `diff`, `cmp`, `unzip` or `zipinfo`. Both Gradle forms write their own `exit=` line, and 4.0 unsets `MSYS_NO_PATHCONV` and allows one run at a time.

**7. Self-test rows run again:** S1, S2, S3, S4, S7, S8, S13 and S16 in full; S6 with the 25 `strings.xml` files only (all compile, both links succeed, dump numstat `1	25`); S9 before a commit; S11. All agree with the plan. Of S10 I ran the matching dump and an unreadable one.

## What I did not check

- Any Gradle command, lint run, test, emulator or phone. `adb` behaviour was imitated by a script.
- The `apk` mode on a real APK of this app; I used linked resource files.
- Files under `app/` in the working tree, because another story's QA was running. I read committed text only.
- The state U-071, U-072, U-074, U-076, U-077 and U-079 will leave; none is done yet.
- The device timings and research records behind the claims in 5.1 (b) to (d), and the 10-line limit of the summary view.
- The fallback to English on a phone set to another language.

## To pass

Apply the fix of B-1 as an amendment. The re-check can be limited to that code block and step 6. O-1, O-2 and O-7 are worth taking in the same edit.
