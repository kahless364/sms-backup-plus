---
artifact_type: plan
story_id: "U-078"
gate_id: "planning"
checkpoint: "planning"
verdict: "PASS"
agent: "Solution Architect"
timestamp: "2026-12-23T00:13:14Z"
iteration: 1
amendment: "A2"
base_commit: "30e47603"   # PLAN_HEAD. The start commit is read at I0
contracts_verified:
  - CNTR-MODERNIZATION-004   # v4, approved; not contradicted, not edited
risks_identified: 6
---

# Implementation Plan: U-078 — The "Incoming schedule" Help Text and the README Tell the Truth about the Delay (BUG-025)

**The change in one sentence.** One English string and one README answer get the owner's wording, and the 24 translations
of that string are deleted, so that every language shows the corrected English text for it. No code, no test, no build file.

**Planning state.** Everything was read with `git show HEAD:<path>` and `git grep … HEAD` at `aaefb4e8`. Amendment
A1 was written at `818ebb06` (story U-080), which changes two test files under `app/` and not `README.md`, a resource or
production code (`git diff --name-only aaefb4e8 818ebb06 -- app README.md`). Amendment A2 was written at
`30e47603`, which adds documents only (`git diff --name-only 818ebb06 30e47603 -- app README.md` prints nothing). The working tree
under `app/` and `app/build` was not read. Nothing was built with Gradle. Line numbers are HEAD's; the tool finds every
place by its text.

## Amendment A2 (after the plan gates; 2026-12-23)

Gates on iteration 1 with A1: plan-review FAIL (B-1), contract-verification FAIL (B-1), expert-depth-check PASS with
recommendations. Ruling 114 (Record 32) settles the wording. The changes are worked into the sections; the text there governs.

| Finding | Change, and where |
|---------|-------------------|
| Contract B-1, ruling 114: the 15-minute limit is untrue for the 30-minute and 1-hour schedules | One README sentence added: 3.2; tool text in 3.5; README end blob `e8204ff7c109`, numstat `12	4`, hunk `@@ -308,4 +308,12 @@`; claim rows (b), (b2) and (g) in 5.1, tried against all four delays; two more sources in I0 step 3; S1 to S3, S8, S9, S11, S15 again |
| Plan-review B-1: device step 5 can pass on a stale dump | Device step 5 rewritten: a new file name per run, and a chain that stops at the first failure. Same class: step 3 (new log name, exit code decides whether "nothing ran" may be written), step 2 (hash and install tied together), step 6 (deletes both). S17, S18 |
| Same class, local commands | Each step's tool output goes to a new or truncated log with its own exit line; the JUnit folder is deleted before a gate; `apk` reads the files of the gate just run (its log must end in `exit=0`). No further case found |
| Plan-review O-1: a write error can leave some files edited | D-3, tool header, I1 pass condition, "Commit and recovery" |
| O-2; "no code formats it" is wrong | L2 and "Escaping": read in the library's bytecode; the tool refuses `%`; S19 |
| O-3: an untracked 25th locale folder passes `start` | I0 step 2: the `git status` line catches it (D1) |
| O-4: lint may print no "filtered" line | I2 step 3: exit 0 decides; a missing line is recorded |
| O-5: `only-modified-exit=1` also when `git status` fails | I2 step 4: `git status` gets its own exit line |
| O-6: fixed `build-tools/36.0.0` | I2 step 2: note, row D8 |
| O-7: `$ADB`, `$SER` undefined | Device check, step 1, as in U-075's plan, section 9 |
| Depth R-1: several preferred languages | 2.1 |
| Depth R-2: 23 languages, not 24 | 2.1, section 12; "Observations outside this story" in section 8. "24" stays where files are counted |
| Depth R-3, R-4 | 2.1; section 11 |
| Depth R-5: see the fallback by setting only this app's language | **Declined** by the orchestrator's ruling: the per-app language is a device setting outside the app's own state, and the emulator's settings are the product owner's. Section 11: "not run" |
| Contract O-1, O-2 | Rulings 112 and 114 are cited as Record 32; `contracts_verified` names CNTR-MODERNIZATION-004 |

Unchanged: the help text, all 25 `strings.xml` blobs, 24 deletions, 4 Gradle runs, 0 tests.

## Amendment A1 (rulings on SC-1 to SC-3, before the gates; 2026-12-22)

Orchestrator's ruling 112 (Record 32). The changes are worked into the sections; the text there governs.

| Ruling | Change, and where |
|--------|-------------------|
| SC-1: the README's last sentence becomes `With "Require Wifi" on, a scheduled backup also waits for a Wi-Fi connection.` (the word "scheduled" added; the story carries it as a dated correction under AC-2) | 3.2; the tool in 3.5 (new tool blob, README end blob then `7c78cd4b982a`, replaced by A2); 5.1 (f); the pattern for the regular backup in I0 step 3; D4; S1 to S3, S8, S9, S11, S15 run again |
| SC-1: is it true for every scheduled backup? **Yes, for all three paths** | 5.1 (f): incoming, regular and boot, at HEAD and in U-076's planned code |
| SC-2: no change of the text | Section 11 states that opening the app does not end the 15-minute wait; the device check records what runs when the app is opened (step 3) |
| SC-3: accepted | Device check, last paragraph: are the last words visible at the default text size |
| Start state: HEAD is `818ebb06` | Front matter; I0 step 2; D1. The count there is 845, as before U-080 |

Unchanged: the help text, the 24 deletions, all 25 `strings.xml` blobs, numstat and hunks, 4 Gradle runs, 0 tests.

## 1. Binding Inputs

| Input | What it binds |
|-------|---------------|
| Story `sdlc/artifacts/build/sprints/sprint-025/U-078-incoming-backup-delay-text-corrected.md` | AC-1 to AC-10; **the exact wording: the string in AC-1, the README paragraphs in AC-2 with the corrections of rulings 112 and 114 under it (Record 32)** |
| Decision appendix, Record 26 (row PO-M) | The owner chose "Proposed wording (Recommended)": "Story U-078 is built with the wording it proposes; the 24 translated copies are removed". This closes the story's own note SC-1 (wording not yet approved). The record does not repeat the wording; it points at the story |
| Decision appendix, Record 20 and ruling 54 | "Only correct the text"; translations are removed; BUG-025 closes with this story |
| BUG-025 AC-4 (Option S), AC-5, AC-11 | State the limit; no text may claim a delay the measurement does not show; the gate |
| REQ-MODERNIZATION-015 AC-13 (as amended by CR-016) | The count rule, quoted in 5.2 |
| Rulings 73, 81, 96, 100, 104, 107, 112, 114 | Self-test; accepted downloads are no stop; an idle daemon is no build; no `unzip`; section 1b; no device check during a Gradle run; the two README corrections |

## 1a. Assumption Ledger

| # | Fact | Status and source |
|---|------|-------------------|
| L1 | The string is defined in 25 files (default and 24 `values-*`), once each, and used once, by `preferences.xml:198` (`android:summary`). 26 lines in all. No Java or Kotlin file names it | verified: `git grep -n ui_auto_backup_incoming_schedule_desc HEAD -- app` |
| L2 | It is a plain string: no format argument, no plural. No code of the app reads it. **The library formats it:** `ListPreference.getSummary()` passes a summary set in XML through `String.format(summary, entry)` and shows the result when it differs (bytecode of the cached `preference-1.1.0.aar`, read with `javap`). So a `%` in the text would be a format marker and could crash the screen; the text has none, and the tool refuses one. `AutoBackupSettings.java:26-32` sets a summary only for the old-scheduler preference. `MainSettings.java:127-155` builds the main screen's line from this preference's **title and entry**, not from its summary | verified: read |
| L3 | `README.md`, `app/src/main/res` and the lint files are the same at HEAD as at the story's base `74b31759`, except for U-070's README additions (10 added lines, 1 removed, all above the FAQ answer) | verified: `git diff --stat 74b31759 HEAD -- README.md app/src/main/res app/lint.xml app/lint-baseline.xml app/build.gradle` |
| L4 | Git stores all 26 files with LF; the working tree has CRLF (`core.autocrlf=true`, no `.gitattributes`). `values-zh-rTW/strings.xml` starts with a byte-order mark; no other of the 26 does. All end with a newline | verified: byte counts, `git ls-files --eol` |
| L5 | `app/lint.xml` sets `MissingTranslation` to `ignore`. `ExtraTranslation` is not configured, so it is active; it reports a translation **without** a default string. The default stays, so it has nothing to report | verified: file; the rule's meaning is recalled |
| L6 | `app/lint-baseline.xml` (26 issues) has no entry in any `strings.xml` and none that names the string. So no entry can become stale today | verified: search. U-072 rewrites the baseline; re-read at I0 |
| L7 | The gate does not run the full lint. `assembleRelease` runs `lintVitalRelease` (fatal rules only). The story's AC-8 asks for `:app:lintDebug` as well | verified: story; `lintVital` recalled |
| L8 | `:app:lintDebug` fails today (33 errors in U-068's last run, about 2 minutes). U-071 expects it to stay red; U-072 AC-6 makes it exit 0 by refreshing the baseline; U-077 AC-12 needs exit 0 | verified: U-068 `evidence/I6-lint.txt`; U-071 plan, step L(k); the two stories |
| L9 | The summary's `TextView` allows **10 lines** (`preference_material.xml`, `android:maxLines="10"`; the project's `PreferenceThemeOverlay` uses that layout) | verified in the cached `preference-1.1.0.aar` (`app/build.gradle:135`); that the overlay picks the material layout is recalled |
| L10 | `aapt2.exe` is in the SDK's `build-tools/36.0.0`; `sdk_dir.py` of U-068 finds the SDK | verified: run |
| L11 | No approved requirement, design or contract bounds how soon an incoming SMS is backed up, or says anything about this help text | verified: search over `sdlc/artifacts/requirements` and `sdlc/artifacts/design`; CR-017, Scope Concern 9 |

### Predicted start state: what the earlier stories do to this story's files

| Story | `values*/strings.xml` | `README.md` | `preferences.xml`, tests on the text | Lint baseline |
|-------|----------------------|-------------|---------------------------------------|---------------|
| U-080, U-074, U-079 (plans or story read for these paths) | no edit | no edit | no edit | no edit |
| U-071 (plan) | no edit (I0 checks `app/src/main` unchanged) | no edit | no edit | listed under "must not change" |
| U-072 (story, AC-12 file list; no plan yet) | none listed, but AC-3 and AC-6 (c) allow a fix at a site lint names | not listed | none listed | **rewritten** at compileSdk 37 |
| U-076 (plan) | no edit | no edit (QA reads it) | no edit | no edit |
| U-077 (story, AC-7) | `app/src/main/res` must show an empty diff | no edit; AC-5 only searches it | no edit | only deleted entries allowed |

So all 26 old texts are expected to survive, and all 26 start blobs are predicted. U-072 is the one uncertainty: the tool
separates a moved text (stop) from a change elsewhere in the same file (noted, no stop).

### Is the owner's wording true against the device evidence?

`sdlc/artifacts/build/sprints/sprint-024/U-075/evidence/AC12-emulator.txt`, 2026-12-22:

| Observed | Wording | Agrees |
|----------|---------|--------|
| The trigger fired at 17:04:46 and next at 17:20:44, about 16 minutes later | "at most about once every 15 minutes" | yes ("about") |
| SMS at 17:06:22, app on screen: trigger 14 min 22 s later. SMS at 17:11:07, app off screen: trigger 9 min 37 s later, backup at 17:21:45 after the 60-second delay | "up to about 15 minutes later than this" | yes |
| After a cold boot, app never opened: jobs held for the whole 15-minute window, bucket NEVER | "or longer, for example if you rarely open the app" | yes; no upper bound is claimed |
| Held jobs ran within a second of opening the app (records of 2026-11-21) | "Open the app to let a held backup run" | yes, for a **held** backup; see SC-2 |

The 641 seconds in the evidence run from Home to the backup's start. The "fourteen minutes" in this plan's brief is the wait
of the **earlier** SMS (17:06:22), not of the one sent at 17:11:07. Neither reading contradicts the text. One README
sentence was not true for every kind of backup; ruling 112 corrected it (SC-1).

## 1b. Patterns, Anti-Patterns and Sources

Recalled as commonly given; the sources were not opened for this plan, except where a file is named.

**Patterns**
- **Default resource with locale fallback** (Android documentation, "Provide alternative resources"). A string a locale
  lacks is taken from `values/`. The platform does this per string, so the translated title stays. The project has the
  precedent: DES-MODERNIZATION-002 (`:565`) lets new strings fall back to the default until they are translated.
- **All locales in one commit** (DES-MODERNIZATION-013, I4, `:107`). Locale files are changed together, by name.
- **Check the built artifact, not only the source.** The APK's resource table is read, because the packaged table is what
  the phone uses.

**Anti-patterns avoided**
- **One fact in many copies** (against "Don't Repeat Yourself", Hunt and Thomas, *The Pragmatic Programmer*). The false
  promise was in 26 places; 24 of them cannot be checked by the owner.
- **Change-detector test** (Google Testing Blog, 2015). A unit test that repeats the sentence fails only when somebody
  changes the sentence on purpose. See 2.2.
- **Machine-translated caveats nobody can review.** Rejected by ruling 54.

## 2. Design

### 2.1 Decisions

| # | Decision | Alternatives not chosen |
|---|----------|-------------------------|
| D-1 | Delete the 24 translations (AC-4: "none of the 24 translated `strings.xml` files defines the string") | *Translate the new text*: nobody can check 24 caveats. *Keep the old ones*: leaves the false promise. *A new string name, the old one deleted*: the same result with an edit to `preferences.xml`, which AC-7 forbids. *`translatable="false"`*: lint would then report any translation added later, and the story wants to allow one |
| D-2 | One checked tool makes all 26 edits as bytes | *26 edits by hand*: 26 chances to touch a line ending or the byte-order mark. *`sed`*: would not refuse a wrong start text |
| D-3 | `apply` writes only when all 26 old texts are found. This covers wrong texts, **not write errors**: if writing fails (a read-only file, a full disk), the files before it are already edited. Then the exit code is not 0, no `RESULT` line is printed, `end` reports mismatches, and the restore command is the remedy | *File by file*: leaves a half-edited tree |
| D-4 | The APKs of the final gate are read with `aapt2 dump resources` | *`strings` on the APK*: cannot tell which language a text belongs to |

**Several preferred languages.** On Android 7 and later the platform may take a text from another language in the user's list
before the default (recalled). After this change no `values-*` folder holds the string, so the default is the only candidate
for every list. This is a reason to delete all 24 and keep none.

**How many languages.** 24 folders, 23 languages: `values-gr` is not the code for Greek (`el`), so a Greek phone does not
select it and already shows the app in English (recalled).

**Checked at HEAD and without effect here:** no right-to-left folder, no `supportsRtl`, no pseudo-locales, no resource or
locale filter, no per-app language list (from the depth report).

**Effect for a non-English phone.** The setting's title stays translated and the text under it is English. It names the
button "Backup" in English, while the button itself is translated. Accepted by the owner (Record 26) for a private app.

**Escaping.** In an Android string resource an apostrophe or a double quote must be escaped with a backslash (or the text
quoted), `@` or `?` at the start is a reference, `%` is a format marker for
`ListPreference` (L2), and `&` and `<` are XML. The new value holds
none of them, no line break and no double space, so it needs no escaping. The tool checks this; `aapt2` compiled it and gave
back the same 225 characters (S6). The README's quotes and apostrophe are Markdown and need nothing.

**Where it is shown.** Main screen → "Auto backup settings" (enabled only while "Auto backup" is on) → under "Incoming
schedule". The choice dialog does not show it. At normal text size 225 characters are an estimated 5 to 6 lines, below the
limit of 10 (L9); see R3 for very large text.

### 2.2 No unit test

No test asserts the old text or the string's name (`git grep`, exit 1), and AC-9 wants an unchanged count. A Robolectric
test could show that the id resolves and that the text says "15 minutes" in, for example, German. The compiler (`aapt2`
links `@string/…`), the tool's `end` mode and the reading of both APKs already show that, for all 25 configurations. Neither
a test nor these checks can show that a person understands the text.

## 3. Exact Changes

### 3.1 The default string (1 line)

`app/src/main/res/values/strings.xml:170`, old:
```xml
  <string name="ui_auto_backup_incoming_schedule_desc">When to backup incoming SMS (after arrival)</string>
```
new:
```xml
  <string name="ui_auto_backup_incoming_schedule_desc">Wait after an SMS arrives before backing up. The backup can start up to about 15 minutes later than this, or longer, for example if you rarely open the app. Open the app to let a held backup run, or tap Backup to back up now.</string>
```
Hunk `@@ -170 +170 @@`, numstat `1	1`.

### 3.2 The README answer

`README.md:307-311`, under `#### <a id="faq-backup-schedule">`, old:
```text
Incoming backup schedule is used for incoming messages. 3 minutes here means
that any incoming SMS will trigger a backup after 3 minutes. It is a full
backup (including any sent messages). You should set the incoming schedule to a
low value if you want to make sure that incoming SMS show up in
Gmail shortly after arrival.
```
new:
```text
Incoming backup schedule is used for incoming messages. 3 minutes here means
that SMS Backup+ waits about 3 minutes after an incoming SMS before it starts a
backup. It is a full backup (including any sent messages). Set the incoming
schedule to a low value if you want new messages backed up soon after they
arrive.

The backup does not always start on time. SMS Backup+ notices new messages at
most about once every 15 minutes, so a backup can start up to about 15 minutes
later than the incoming schedule. With a schedule of 30 minutes or 1 hour, a
further message noticed during the wait starts the wait again. If you rarely
open SMS Backup+, Android can hold the app's background work for longer.
Opening the app lets a held backup run; tap Backup to back up at once. With
"Require Wifi" on, a scheduled backup also waits for a Wi-Fi connection.
```
Hunk `@@ -308,4 +308,12 @@`, numstat `12	4`. The words and the split into two paragraphs are
AC-2's with the corrections of rulings 112 and 114 (compared by script, S8).

### 3.3 The translations (24 deleted lines)

In each file the whole line `<string name="ui_auto_backup_incoming_schedule_desc">…</string>` goes; numstat `0	1`. The
translated title one line above stays.

`app/src/main/res/values-*/strings.xml`, line at HEAD: ca 128, cs 113, da 126, de 130, es 114, fr 132, gl 150, gr 126,
hu 133, it 125, ko 152, nb-rNO 127, nl 154, pl 87, pt-rPT 90, ru 125, sk 84, sq 93, sr 132, sv 151, tr 151, uk 95,
zh-rCN 151, zh-rTW 151. These are all 24 `values-*` folders of the app; each carries the string once.

### 3.4 Other places that were searched

AC-3's two searches at HEAD give exactly the story's list, with the README lines moved by U-070: `CHANGES:21`,
`README.md:308`, `:309`, `:311`, `strings.xml:144`, `:169`, `:170`; the second search finds only call types, the
table of contents and the answer itself. There is no `docs/` folder and no `res/raw`. `about.html:15`, the store texts under
`metadata/` and `strings.xml:160` ("Whether to automatically backup new SMS or not.") promise no time. After the edits the
first search finds `CHANGES:21`, `README.md:315` (the new text) and `strings.xml:144`, `:169`.

### 3.5 The tool: `$TL/u078_text.py` (blob `84e23b34dd3ed21d2a1789a214847ac888460722`)

Write it with the Write tool, exactly as below, with a final newline. `BLOBS` holds the predicted start and end blob of each
file (LF form, first 12 digits). A blob that differs while the texts match prints `NOTE` and is not a mismatch.

```python
"""U-078: check, apply and verify the text edits; read the string out of an APK.
usage, from the repository root (python -I -X utf8 u078_text.py ...):
  start | apply | end <start commit> | apk <aapt2> <apk> | ui <dump.xml>
start: the old texts are there (reads the working tree, writes nothing). apply: the same check, then all
26 edits, or none on a mismatch (a write error can leave some files written; end shows it). end: the result against the start commit.
ui: the two texts in a uiautomator dump; prints nothing else of the dump. Exit 0 only with mismatches=0.
Line endings: files are edited as bytes; each keeps LF or CRLF, a byte-order mark and its final newline."""
import glob, hashlib, re, subprocess, sys
import xml.etree.ElementTree as ET

NAME = 'ui_auto_backup_incoming_schedule_desc'
LABEL = 'ui_auto_backup_incoming_schedule_label'
RES = 'app/src/main/res/'
DEF = RES + 'values/strings.xml'
OLD = 'When to backup incoming SMS (after arrival)'
NEW = ('Wait after an SMS arrives before backing up. The backup can start up to about 15 minutes later than this, '
       'or longer, for example if you rarely open the app. Open the app to let a held backup run, or tap Backup '
       'to back up now.')
R_OLD = '''Incoming backup schedule is used for incoming messages. 3 minutes here means
that any incoming SMS will trigger a backup after 3 minutes. It is a full
backup (including any sent messages). You should set the incoming schedule to a
low value if you want to make sure that incoming SMS show up in
Gmail shortly after arrival.
'''
R_NEW = '''Incoming backup schedule is used for incoming messages. 3 minutes here means
that SMS Backup+ waits about 3 minutes after an incoming SMS before it starts a
backup. It is a full backup (including any sent messages). Set the incoming
schedule to a low value if you want new messages backed up soon after they
arrive.

The backup does not always start on time. SMS Backup+ notices new messages at
most about once every 15 minutes, so a backup can start up to about 15 minutes
later than the incoming schedule. With a schedule of 30 minutes or 1 hour, a
further message noticed during the wait starts the wait again. If you rarely
open SMS Backup+, Android can hold the app's background work for longer.
Opening the app lets a held backup run; tap Backup to back up at once. With
"Require Wifi" on, a scheduled backup also waits for a Wi-Fi connection.
'''
HEAD_LINE = '#### <a id="faq-backup-schedule">'
# path: (start blob, end blob), both of the LF form Git stores, first 12 digits
BLOBS = {
    'README.md': ('bb5d76e77b0f', 'e8204ff7c109'),
    'app/src/main/res/values/strings.xml': ('b1f4204bfec0', '47781ae9b442'),
    'app/src/main/res/values-ca/strings.xml': ('af014bb505ef', 'fec394af9dc1'),
    'app/src/main/res/values-cs/strings.xml': ('eb75e408f1e8', '56310731e470'),
    'app/src/main/res/values-da/strings.xml': ('d9904e1b27e8', 'e02ad0bc02de'),
    'app/src/main/res/values-de/strings.xml': ('ca2fede43ce6', '7fdc81dd5972'),
    'app/src/main/res/values-es/strings.xml': ('24c1d9b53a16', '39e14355afa9'),
    'app/src/main/res/values-fr/strings.xml': ('1aa6fc7d49ec', '14a5c890151c'),
    'app/src/main/res/values-gl/strings.xml': ('d84ccd8774c0', 'b09d51d3e640'),
    'app/src/main/res/values-gr/strings.xml': ('f3acf869e71c', '9dd9f2e485c1'),
    'app/src/main/res/values-hu/strings.xml': ('8ae966a1315f', '7c4bb05d2733'),
    'app/src/main/res/values-it/strings.xml': ('62d162974240', '9852db71f8c8'),
    'app/src/main/res/values-ko/strings.xml': ('2cee6e0156df', '05372d986d3a'),
    'app/src/main/res/values-nb-rNO/strings.xml': ('38d9d3a28250', 'f90531aaa153'),
    'app/src/main/res/values-nl/strings.xml': ('d61a67a6c769', 'da307f5617ee'),
    'app/src/main/res/values-pl/strings.xml': ('7942603bde3e', 'ecc2239a3420'),
    'app/src/main/res/values-pt-rPT/strings.xml': ('8191c4f11b4c', '72fc34ba5829'),
    'app/src/main/res/values-ru/strings.xml': ('4361fe4feead', 'ccfc1192efa0'),
    'app/src/main/res/values-sk/strings.xml': ('2d6a046a3c7b', '02ca9b99ed4a'),
    'app/src/main/res/values-sq/strings.xml': ('4eb5546f9a1c', '092533b63a41'),
    'app/src/main/res/values-sr/strings.xml': ('feaf4f47391b', '3041f413281e'),
    'app/src/main/res/values-sv/strings.xml': ('bc6c8552ada5', '49e5bfb1eed0'),
    'app/src/main/res/values-tr/strings.xml': ('79fbaea9df01', '05579ed32d86'),
    'app/src/main/res/values-uk/strings.xml': ('80b33dc5d3c3', '563899d96680'),
    'app/src/main/res/values-zh-rCN/strings.xml': ('7562acb33406', '513290f65cab'),
    'app/src/main/res/values-zh-rTW/strings.xml': ('504b011e0988', '65b6a137b4b4'),
}
LOCALES = [p for p in BLOBS if p.startswith(RES + 'values-')]
bad = []

def check(ok, what):
    if not ok:
        bad.append(what)
        print('MISMATCH', what)

def read(path):
    """(text with LF, line ending). A mixed file is a mismatch."""
    raw = open(path, 'rb').read()
    crlf, lf = raw.count(b'\r\n'), raw.count(b'\n')
    check(crlf in (0, lf), f'{path}: mixed line endings ({crlf} of {lf})')
    return raw.decode('utf-8').replace('\r\n', '\n'), '\r\n' if crlf else '\n'

def blob(text):
    b = text.encode('utf-8')
    return hashlib.sha1(b'blob %d\0' % len(b) + b).hexdigest()[:12]

def strings(text):
    return [(e.get('name'), ET.tostring(e, encoding='unicode').strip()) for e in ET.fromstring(text.encode('utf-8'))]

def edited(path, text):
    """The text after the edit, or None when the old text is not there exactly once."""
    if path == 'README.md':
        at = text.find(HEAD_LINE)
        ok = text.count(R_OLD) == 1 and text.count(HEAD_LINE) == 1 and text[text.index('\n', at):].startswith('\n\n' + R_OLD)
        return text.replace(R_OLD, R_NEW) if ok else None
    line = re.compile(r'^[ \t]*<string name="' + NAME + r'">([^<\n]*)</string>\n', re.M)
    m = line.findall(text)
    if len(m) != 1 or text.count(NAME) != 1:
        return None
    if path == DEF:
        return text.replace('>' + OLD + '</string>', '>' + NEW + '</string>') if m[0] == OLD else None
    return line.sub('', text)

def locales_found():
    out = subprocess.run(['git', 'ls-files', '--', RES], capture_output=True, check=True).stdout.decode()
    return sorted(p for p in out.splitlines() if re.match(re.escape(RES) + r'values-[^/]+/strings\.xml$', p))

def start(write):
    check(locales_found() == sorted(LOCALES), 'the set of values-*/strings.xml files')
    todo = []
    for path, (b0, _) in BLOBS.items():
        text, eol = read(path)
        new = edited(path, text)
        check(new is not None, f'{path}: old text not found exactly once')
        if blob(text) != b0:
            print('NOTE', path, 'start blob', blob(text), 'planned', b0)
        todo.append((path, new, eol))
    print('files', len(BLOBS), 'locales', len(LOCALES))
    if write and not bad:
        for path, new, eol in todo:
            open(path, 'wb').write(new.replace('\n', eol).encode('utf-8'))
        print('edited', len(todo))

def end(commit):
    used = subprocess.run(['git', 'grep', '-hoE', r'@string/[A-Za-z0-9_]+|(android\.)?R\.string\.[A-Za-z0-9_]+', '--',
                           'app/src/main'], capture_output=True, check=True).stdout.decode()
    used = {re.split(r'[/.]', u)[-1] for u in used.splitlines() if not u.startswith('android.')}
    default = {n for f in glob.glob(RES + 'values/*.xml') for n in re.findall(r'<string name="([^"]+)"', read(f)[0])}
    names = {}
    for path, (_, b1) in BLOBS.items():
        text, _ = read(path)
        old = subprocess.run(['git', 'show', f'{commit}:{path}'], capture_output=True, check=True).stdout.decode('utf-8')
        check(edited(path, old) == text, f'{path}: not exactly the planned edit of {commit[:12]}')
        if blob(text) != b1:
            print('NOTE', path, 'end blob', blob(text), 'planned', b1)
        if path == 'README.md':
            continue
        before, after = strings(old), strings(text)
        names[path] = [n for n, _ in after]
        check([s for s in before if s[0] != NAME] == [s for s in after if s[0] != NAME], f'{path}: another string changed')
        check(names[path].count(NAME) == (1 if path == DEF else 0), f'{path}: definitions of the string')
        check(names[path].count(LABEL) == 1, f'{path}: the label')
        if path == DEF:
            value = next(e for e in ET.fromstring(text.encode('utf-8')) if e.get('name') == NAME).text
            check(value == NEW, 'the value of the default string')
            check(not re.search(r'''['"\\%&<\n]|^[@?\s]|\s$|  ''', value), 'the value needs escaping')
    missing = sorted(used - default)
    check(not missing, f'string ids used but not in the default folder: {missing}')
    print('files', len(BLOBS), 'used ids', len(used), 'missing', len(missing))

def apk(aapt2, path):
    p = subprocess.run([aapt2, 'dump', 'resources', path], capture_output=True)
    check(p.returncode == 0, f'aapt2 exit {p.returncode}')
    lines = p.stdout.decode('utf-8', 'replace').replace('\r\n', '\n').split('\n')
    for name in (NAME, LABEL):
        at = [i for i, l in enumerate(lines) if re.match(r'\s+resource 0x[0-9a-f]+ string/' + name + r'\b', l)]
        check(len(at) == 1, f'string/{name}: {len(at)} entries')
        values = []
        for l in lines[at[0] + 1:] if at else []:
            m = re.match(r'\s+\(([^)]*)\) "(.*)"$', l)
            if not m:
                break
            values.append(m.groups())
        print(name, 'configurations', len(values), [c or 'default' for c, _ in values])
        if name == NAME:
            check(values == [('', NEW)], 'the packaged string is the new text, in the default configuration only')
        else:
            check(len(values) == 1 + len(LOCALES), 'the label is packaged in the default and every locale')

def ui(path):
    nodes = list(ET.parse(path).getroot().iter('node'))
    for text in ('Incoming schedule', NEW):
        hits = [n.get('bounds') for n in nodes if n.get('text') == text]
        check(len(hits) == 1, f'{len(hits)} nodes with the text: {text}')
        print('bounds', hits, 'text', text)

mode = sys.argv[1]
{'start': lambda: start(False), 'apply': lambda: start(True), 'end': lambda: end(sys.argv[2]),
 'apk': lambda: apk(sys.argv[2], sys.argv[3]), 'ui': lambda: ui(sys.argv[2])}[mode]()
print(f'RESULT mode={mode} mismatches={len(bad)}')
sys.exit(1 if bad else 0)
```

## 4. Steps

### 4.0 Conventions

```bash
unset MSYS_NO_PATHCONV          # from the repository root, in every call; shell state does not persist
W=sdlc/artifacts/build/sprints/sprint-025/U-078; E=$W/evidence; TL=$E/tools
T=sdlc/artifacts/build/sprints/sprint-020/U-063/evidence/tools          # read-only: sanitize.py, junit_totals.py
T68=sdlc/artifacts/build/sprints/sprint-024/U-068/evidence/tools        # read-only: sdk_dir.py
R=app/build/test-results/testDebugUnitTest; RESD=app/src/main/res; MS=app/src/main/java/com/zegoggles/smssync
DA=app/build/outputs/apk/debug/app-debug.apk; RA=app/build/outputs/apk/release/app-release-unsigned.apk
X="python -I -X utf8 $TL/u078_text.py"
WORK=<a u078-work folder in the developer's own session scratch folder>  # raw logs; never named in a repository file
START=<the commit recorded in I0>
```

- **GATE(name)**: `rm -rf $R; ./gradlew --console=plain :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification :app:assembleRelease :app:jacocoTestReport > $WORK/logs/<name>.log 2>&1; echo "exit=$?" >> $WORK/logs/<name>.log`
  About 4 to 10 minutes.
- **LINT(name)**: `./gradlew --console=plain :app:lintDebug > $WORK/logs/<name>.log 2>&1; echo "exit=$?" >> $WORK/logs/<name>.log`
  About 2 to 4 minutes (U-068's runs). AC-8 asks for it; the gate does not include it.
- One Gradle at a time, in the foreground, tool timeout 600000 ms. If the harness moves a run to the background, wait for
  its notice and start nothing else. A log whose last line is not `exit=<n>` is a cut-off run (row D8).
- **SAN(in, out)**: `python -I -X utf8 $T/sanitize.py <in> <out>`; for Gradle logs add
  `--grep '^(BUILD |FAILURE|Lint found|> Task :app:(assemble|test|jacoco|lint)|exit=)|tests completed|FAILED$|baseline|^e: |error:'`.

### I0 — Old-text check and baseline

1. `mkdir -p $WORK/logs $TL`; write the tool; `git hash-object $TL/u078_text.py` equals its blob (row D3).
2. Into `$WORK/logs/I0-start.log`, then SAN to `$E/I0-start.txt`:
   ```bash
   date -u +%Y-%m-%dT%H:%M:%SZ; git rev-parse HEAD; git merge-base --is-ancestor 30e47603 HEAD; echo "plan-head-ancestor-exit=$?"
   grep -m1 '^status' sdlc/artifacts/build/sprints/sprint-025/U-07{1,2,4,6,7,9}-*.md
   git log --oneline 30e47603..HEAD -- README.md $RESD app/lint.xml; echo "text-commits-end"
   git status --porcelain --untracked-files=all -- app README.md k9mail-vendored build.gradle settings.gradle gradle; echo "porcelain-end status-exit=$?"
   $X start; echo "text-exit=$?"
   git grep -n -i -E "trigger a backup|after arrival|shortly after|incoming schedule" HEAD -- . ':!sdlc' ':!.sdlc' ':!app/src/main/res/values-*'; echo "search1-end"
   git grep -n -i "incoming" HEAD -- README.md DEVELOPMENT.md BUGS.md metadata; echo "search2-end"
   git grep -n -E "ui_auto_backup_incoming_schedule|after arrival|When to backup incoming" HEAD -- app/src/test app/src/androidTest; echo "test-hits-exit=$?"
   grep -n 'MissingTranslation' app/lint.xml; grep -c -E 'strings\.xml|incoming_schedule' app/lint-baseline.xml
   git grep -h "@Test" HEAD -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"
   ./gradlew --status
   ```
   Expected: `plan-head-ancestor-exit=0`; six times `status: done`; nothing before `text-commits-end` and before
   `porcelain-end status-exit=0` (this line also catches an untracked locale folder, which `start` cannot see); `RESULT mode=start mismatches=0`, `text-exit=0`, no `NOTE`; the hits of 3.4; `test-hits-exit=1`; the
   `ignore` line; `0` (U-072 may change it, row D6); the count, recorded as `C0` with the commit id (no expected value: 845 at `30e47603`, changed by
   stories before this one); no daemon `BUSY`. Record `START=$(git rev-parse HEAD)`. **Any `MISMATCH` stops the story**
   (row D2). Rows D1 to D3, D6.
3. The claim check (AC-5), into `$WORK/logs/I0-claims.log`, SAN to `$E/I0-claims.txt`:
   ```bash
   git grep -n -F -e '.setInitialDelay(timeoutSecs.toLong(), TimeUnit.SECONDS)' -e 'PERIODIC_MIN_INTERVAL_SECS = TimeUnit.MINUTES.toSeconds(15)' -e 'addContentUriTrigger(Consts.SMS_PROVIDER, true)' -e 'networkConstraints(BackupType.INCOMING)' -e 'networkConstraints(BackupType.REGULAR)' -e 'if (preferences.isWifiOnly) NetworkType.UNMETERED' -e 'override fun scheduleManual(' -e '.enqueueUniqueWork(BackupType.INCOMING.name, ExistingWorkPolicy.REPLACE, request)' -e '.setConstraints(Constraints.NONE)' HEAD -- $MS/scheduler/WorkManagerScheduler.kt
   git grep -n -F -e 'scheduler.scheduleIncoming()' HEAD -- $MS/worker/BackupTriggerWorker.kt
   git grep -n -F -e 'scheduler.scheduleManual(backupType)' HEAD -- $MS/activity/MainViewModel.kt
   git grep -n -F -e 'INCOMING_TIMEOUT_SECONDS = 60;' HEAD -- $MS/preferences/Defaults.java
   git show HEAD:app/src/main/res/values/arrays.xml | sed -n '/name="auto_backup_incoming_schedule_values"/,/<\/string-array>/p'
   git grep -n -E -e 'name="(ui_sync_button_label_idle|ui_wifi_only_label)"' HEAD -- app/src/main/res/values/strings.xml
   ```
   Expected: every pattern has a hit (24 lines at `30e47603`, 7 of them the array 60, 180, 1800, 3600, -1; `Constraints.NONE` three times,
   `networkConstraints(BackupType.REGULAR)` twice: regular and boot; U-076 adds hits of the latter). Read the surrounding
   function for each and fill the table of 5.1 with `START`'s lines. Row D4.
4. GATE(`I0-gate`), SAN to `$E/I0-gate.txt`; `python -I -X utf8 $T/junit_totals.py $R > $E/I0-junit-totals.txt`. Expected
   `exit=0`, `failures=0 errors=0`; `tests=T0`, `skipped=S0`, `S0` at most 2. Row D5.
5. LINT(`I0-lint`), SAN to `$E/I0-lint.txt`. Expected `exit=0`. Row D5.
6. Start `$W/implementation-log.md` with `START`, `C0`, `T0`, `S0`, and the claim table.

### I1 — The 26 edits

```bash
$X apply; echo "apply-exit=$?"
$X end $START; echo "end-exit=$?"
git diff --numstat $START -- README.md $RESD
git diff -U0 $START -- README.md $RESD/values/strings.xml
```
Into `$WORK/logs/I1-edits.log`, SAN to `$E/I1-edits.txt`. Expected: `edited 26`; both `mismatches=0`, both exits 0, no
`NOTE`; `missing 0`; numstat of section 3 (24 times `0	1`, `1	1`, `12	4`); two hunks. **The step passes only with `apply-exit=0`, `end-exit=0` and
both `RESULT` lines.** Git's warning "CRLF will be replaced"
or "LF will be replaced" is not an error. Row D3.

`end` proves for each file: the result is the start commit's text with exactly the planned edit; the XML parses; every other
string is equal and in the same order; the string is defined once in the default file and nowhere else; its value is AC-1's;
the title is still there; and every string id used in `app/src/main` is defined in the default folder.

### I2 — Gate, lint, APKs, final checks

1. GATE(`I2-gate`), SAN to `$E/I2-gate.txt`; `junit_totals.py` into `$E/I2-junit-totals.txt`. Expected `exit=0`,
   `tests=T0`, no failure or error, skipped not above `S0`. Row D5.
2. The packaged text, into `$WORK/logs/I2-apk.log`, SAN to `$E/I2-apk.txt`:
   ```bash
   AAPT2="$(python -I -X utf8 $T68/sdk_dir.py)/build-tools/36.0.0/aapt2"
   for a in $DA $RA; do sha256sum $a; $X apk "$AAPT2" $a; echo "apk-exit=$?"; done
   ```
   Expected for both: the help text in 1 configuration (`default`), the title in 25, `mismatches=0`, `apk-exit=0`. This
   shows the new text in the default resources and the 24 translations gone from the APK. Read the APKs only when `I2-gate.log`
   ends in `exit=0`. Rows D7; D8 if `build-tools/36.0.0` is gone.
3. LINT(`I2-lint`), SAN to `$E/I2-lint.txt`. Expected `exit=0`: with
   `warningsAsErrors true` that is the condition. For the record: the number "filtered by baseline" and any "listed in the
   baseline file but not found" line, compared with I0. If lint prints no such line, write that; it is not a stop. Row D5.
4. Final checks, into `$WORK/logs/I2-final.log`, SAN to `$E/I2-final-checks.txt`:
   ```bash
   $X end $START; echo "end-exit=$?"
   git diff --name-only $START -- ':!sdlc' | wc -l
   git status --porcelain --untracked-files=all -- app README.md build.gradle settings.gradle gradle k9mail-vendored > $WORK/logs/I2-status.txt; echo "status-exit=$?"
   wc -l < $WORK/logs/I2-status.txt; grep -v '^ M ' $WORK/logs/I2-status.txt; echo "only-modified-exit=$?"
   git diff --stat $START -- $MS app/src/main/AndroidManifest.xml app/build.gradle app/lint-baseline.xml app/lint.xml $RESD/xml $RESD/values/arrays.xml app/src/test gradle build.gradle settings.gradle; echo "must-not-change-end"
   git grep -n "ui_auto_backup_incoming_schedule_desc" -- $RESD
   git grep -n -i -E "trigger a backup|after arrival|shortly after|incoming schedule" -- . ':!sdlc' ':!.sdlc' ':!app/src/main/res/values-*'
   git log --oneline $START..HEAD -- app README.md build.gradle settings.gradle gradle; echo "code-commits-end"
   git grep --untracked -h "@Test" -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"
   ```
   Expected: `end-exit=0`; `26`; `status-exit=0`, `26`, `only-modified-exit=1`; nothing before `must-not-change-end`; two lines
   (`values/strings.xml:170`, `xml/preferences.xml:198`); the four hits of 3.4; nothing before `code-commits-end`; `C0`. Row D6.
5. Finish the implementation log: counts, claim table, the two search outputs, "no test added, changed or deleted".
6. Hygiene scan, last: `grep -rnE '[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+\.[A-Za-z]{2,}|Users[/\\]|AppData' $W/implementation-log.md $E; echo "scan-exit=$?"` → `scan-exit=1`.

**Gradle runs: 4** (gate and lint, each at the start and at the end), plus `./gradlew --status`.

### Commit and recovery

The developer commits nothing. Files for the orchestrator's commit: `README.md`, `app/src/main/res/values/strings.xml`, the
24 locale files; `$W/implementation-log.md`; `$TL/u078_text.py`; `$E/I0-{start,claims,gate,junit-totals,lint}.txt`,
`$E/I1-edits.txt`, `$E/I2-{gate,junit-totals,apk,lint,final-checks}.txt`.

If a run is interrupted, or `apply` ends without a `RESULT` line, `end $START` says whether the edits are whole. If they are not (a killed write),
and `git status` lists only this story's 26 files:
`git restore --source=$START --staged --worktree -- README.md app/src/main/res`, then I1 again. Reverting the commit undoes
the story; nothing is stored on a phone.

**After the commit** (`END`):
```bash
git diff --name-only $START $END -- ':!sdlc' | wc -l                                   # 26
git diff --numstat $START $END -- 'app/src/main/res/values-*' | grep -c $'^0\t1\t'     # 24
git grep -n "ui_auto_backup_incoming_schedule_desc" $END -- app/src/main/res           # 2 lines
git grep -h "@Test" $END -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"   # C0
```

### Device check for the orchestrator (AC-10)

AVD `Pixel_9_Pro` only; `Pixel_10_Pro` is never started or touched; no Gradle run at the same time (ruling 107); no system
setting is changed; the app is never uninstalled; no SMS is sent. `OW` is a folder outside the repository.

1. Set the tools and find the device by its AVD name (as U-075's plan, section 9). Shell state does not persist: each later
   call repeats the first line and `SER=<serial>`; `X` is from 4.0.
   ```bash
   ADB="$(python -I -X utf8 $T68/sdk_dir.py)/platform-tools/adb"
   "$ADB" devices | grep -E '^emulator-[0-9]+[[:space:]]+device$' | cut -f1 | while read -r s; do echo "$s $("$ADB" -s "$s" emu avd name < /dev/null | head -1 | tr -d '\r')"; done
   ```
   `SER` is the one serial named `Pixel_9_Pro`. None, or two: send nothing, ask the owner. After the name query nothing is sent
   to a serial named `Pixel_10_Pro`; if it is running, tell the owner. Then `"$ADB" -s $SER shell getprop ro.build.version.sdk`
   prints `36`, and `"$ADB" -s $SER shell getprop persist.sys.locale` is recorded (it may be empty).
2. Install, only if the file is the one that was checked (`<debug sha>`: the `app-debug.apk` line of `$E/I2-apk.txt`):
   ```bash
   [ "$(sha256sum $DA | cut -d' ' -f1)" = "<debug sha>" ] && "$ADB" -s $SER install -r $DA; echo "install-exit=$?"
   "$ADB" -s $SER shell dumpsys package com.zegoggles.smssync | grep lastUpdateTime
   ```
   `Success`, `install-exit=0` and an update time of now. Otherwise record "not run" and stop: an older build may be installed.
3. Before opening the app: `"$ADB" -s $SER shell am get-standby-bucket com.zegoggles.smssync` and
   `"$ADB" -s $SER shell "date '+%m-%d %H:%M:%S.000'" | tr -d '\r'`; type the printed time as `D1` below. Open the app and wait 30 seconds. Then, for the record
   only (it decides nothing; ruling on SC-2):
   ```bash
   D1='<MM-DD HH:MM:SS.000>'; L="$OW/u078-log-$(date +%s)-$$.txt"
   "$ADB" -s $SER logcat -d -v threadtime -T "$D1" > "$L"; echo "logcat-exit=$? lines=$(wc -l < "$L")"
   grep -oE '^[0-9-]+ [0-9:.]+|(BackupWorker\.doWork: starting backup, type=[A-Z_]+|BackupTriggerWorker\.doWork: content-URI trigger fired)' "$L" | grep -B1 -E '^Backup' | grep -v '^--$'
   ```
   Record the bucket and the lines (time and event only), or "nothing ran" (only with `logcat-exit=0` and lines
   above 0; otherwise "not read"). Nothing may be held at this point: installing over
   the app makes it cancel and re-register its jobs. The raw log stays in `$OW` until step 6.
4. In the app open its settings, then "Auto backup settings". If that entry is disabled, "Auto backup" is off: switch it
   on, and back off afterwards (an app setting; allowed by Record 20). Take the dump **only on this screen**: the server
   settings screen can show the mail address.
5. ```bash
   UI="u078-ui-$(date +%s)-$$.xml"
   MSYS_NO_PATHCONV=1 "$ADB" -s $SER shell uiautomator dump "/sdcard/$UI" \
     && MSYS_NO_PATHCONV=1 "$ADB" -s $SER shell test -s "/sdcard/$UI" \
     && MSYS_NO_PATHCONV=1 "$ADB" -s $SER exec-out cat "/sdcard/$UI" > "$OW/$UI" \
     && $X ui "$OW/$UI"; echo "ui-exit=$?"
   MSYS_NO_PATHCONV=1 "$ADB" -s $SER shell rm -f "/sdcard/$UI"; echo "device-rm-exit=$?"
   ```
   Run as one block. The name is new in each run, so a file left by an earlier run cannot be read; the chain stops at a failed
   dump, a missing or empty file, or a failed read.
   Pass: a line `RESULT mode=ui mismatches=0` **and** `ui-exit=0`. The tool prints only the two texts and their bounds. On a phone in another language the
   title is translated and its line is a mismatch; the help text must still match.
6. Record the output, the bucket and lines of step 3, locale, build type, Android level and date as text in `$E/AC10-emulator.txt`; delete the local files:
   `rm -f "$OW"/u078-ui-*.xml "$OW"/u078-log-*.txt`. If `device-rm-exit` was not 0, the dump is still on the emulator: repeat the `rm`.

What it does not show: a dump holds the full text of a view even if the end is cut off on screen. The person at the
emulator therefore also looks whether the last words, "to back up now.", are visible at the default text size, and records
yes or no, with the size as read by `"$ADB" -s $SER shell settings get system font_scale` (`1.0` or `null` is the default; read
only, never set). "No" goes to the orchestrator; it does not fail AC-10.

## 5. Claims and Counts

### 5.1 Claim table (AC-5), as read at `30e47603`; the developer re-reads it at `START`

| Claim | Source | True |
|-------|--------|------|
| (a) Waits N minutes after an SMS | `WorkManagerScheduler.kt:148`, called by `BackupTriggerWorker.kt:68`; entries `arrays.xml:92-106`; default `Defaults.java:15` | yes |
| (b) Notices new messages at most about once every 15 minutes, so a backup can start up to about 15 minutes later than the schedule | `WorkManagerScheduler.kt:116`, `:225`, `:232-236`; BUG-025 Fact 3; the device times above | yes for one message at each of the four delays; for 30 minutes and 1 hour only together with (b2) |
| (b2) "With a schedule of 30 minutes or 1 hour, a further message noticed during the wait starts the wait again." | Each trigger run calls `scheduleIncoming()` (`BackupTriggerWorker.kt:68`), which enqueues the one name `INCOMING` with `ExistingWorkPolicy.REPLACE` and the full `setInitialDelay` (`WorkManagerScheduler.kt:145-153`); CNTR-MODERNIZATION-004 INV-1 and INV-4 require it. Delays offered: 60, 180, 1800, 3600 seconds, and -1 (`arrays.xml:100-106`) | yes, for both. With a 1-hour schedule, messages noticed at 0:00 and 0:50 give a backup at 1:50. With 1 or 3 minutes the wait is over before the next trigger can fire. Read from the code, not observed |
| (c) Android can hold the work for longer | The two records of 2026-11-21; the boot step of 2026-12-22 | yes; no bound is known |
| (d) Opening the app lets a held backup run | Record 07:42:50; observation, run 2 | yes, for held work |
| (e) "Backup" backs up at once | `strings.xml:11`; `MainViewModel.kt:143`; `WorkManagerScheduler.kt:351`: no constraint, no delay | yes |
| (f) With "Require Wifi" on, a **scheduled** backup also waits for Wi-Fi | `WorkManagerScheduler.kt`: `networkConstraints` (`:463-471`) requires `UNMETERED` when `isWifiOnly`. Used by the incoming backup (`:146`), the regular backup (`:187`) and the boot backup (`:274`). In U-076's plan every regular and boot request keeps `networkConstraints(BackupType.REGULAR)`. Label `strings.xml:172` | yes, for all three. Not covered, and not claimed: the button (`:351`) and another app's broadcast (`:310`), both `Constraints.NONE`. "Unmetered" is Android's test: a Wi-Fi marked as metered does not count; the app's own label simplifies in the same way |
| (g) Not claimed | Regular schedule as a fallback, a notification, an exemption; that 1 or 3 minutes can start again: a backup Android still holds, or that waits for Wi-Fi, is replaced by the next trigger and then waits its 1 or 3 minutes again | correct, none is in the text; the last case adds at most the short delay to a wait the text already describes |

### 5.2 Count rule

REQ-MODERNIZATION-015 AC-13, as amended by CR-016: "At its start the story records the unit-test count given by the
authoritative count command … with the id of the commit it was taken at (`HEAD` when the story starts, before its first
change). At the end of the story the same command, run with the story's last commit in place of `HEAD`, gives a count equal
to that start count, plus the tests added, minus only the tests deleted under AC-7; each added and each deleted test is
listed by name." And: "no more than 2 skipped tests". Before the commit the count is taken over the working tree
(`git grep --untracked`), and the log says so. Here: **0 added, 0 changed, 0 deleted; `C0` at both ends.**

## 6. Criterion-to-Step Map

| Criterion | Met by |
|-----------|--------|
| AC-1 | 3.1; I1 (`end`: value, one line) |
| AC-2 | 3.2; I1 (one hunk) |
| AC-3 | I0 step 2; I2 step 4; 3.4 |
| AC-4 | 3.3; I1; I2 steps 2 and 4 |
| AC-5 | I0 step 3; 5.1 |
| AC-6 | (a) `end` shows every other README line is unchanged, U-070's additions included; (b) the two new texts say nothing about staying on screen or a notification |
| AC-7 | I2 step 4 |
| AC-8 | I0 steps 4 and 5; I2 steps 1 and 3 |
| AC-9 | I0 step 2; I2 step 4 |
| AC-10 | Device check, orchestrator |
| Integration | `preferences.xml:198` is the only integration point and is not edited; `end`, the gate and the APKs show it resolves |

## 7. Decision Table

| Row | Observation | What the developer does |
|-----|-------------|-------------------------|
| D1 | One of the six stories is not `done`, HEAD does not descend from `30e47603`, or an uncommitted change is listed before `porcelain-end` | Stop and report. Never stash or restore someone else's change |
| D2 | `MISMATCH` in `start` | Stop and report the output. The planner writes a re-anchoring amendment. The developer adapts no text |
| D3 | `NOTE` only, or a commit before `text-commits-end` | Not a stop. Record it; that file's blobs, line numbers and hunk headers are then not predicted, everything else applies. A tool blob, numstat or `end` that differs: stop and report |
| D4 | A claim pattern has no hit, or its code no longer does what the table says | Look for the moved code. If the claim still holds, record the new line. If it does not, **stop**: the wording is the owner's. That includes a scheduled path that no longer uses `networkConstraints` |
| D5 | A gate or lint fails at I0 | Stop and report; nothing has been edited. At I2: stop and report. No baseline entry, lint rule, floor or test is changed. A total that differs from `T0` is a stop |
| D6 | The baseline count is not `0`: record the entries; matching goes by rule, file and message, so only one that names this string is a stop. A new hit in the two searches; a hit in the tests; a final check that differs | A new text that promises a time, or a test hit: stop (a test edit is outside "text only"). A hit that promises nothing is recorded with the reason |
| D7 | `apk` reports a mismatch | Stop and report. Expected causes: an old APK (compare its time with the gate's log), or a release build that shortens resource names, which none does today |
| D8 | A log without `exit=`, a killed process, a missing tool | Stop and report. No rerun on a guess |
| D9 | Gradle downloads a dependency | Not a stop if verification accepts it; a verification failure always is (ruling 81) |

## 8. Contracts, Standards, Risks, Scope Concerns

**Contracts.** No component boundary is crossed; `integration_contracts: []` is right. CNTR-MODERNIZATION-004 (approved, v4)
INV-1 requires the replacement that ruling 114's sentence describes. INV-4 states the requested delay and no latency bound; it stays true and is not edited. **Standards.** No approved
requirement has `type: standard`. **Security.** No data, permission or log line is touched.

| # | Risk | Likelihood / impact | Mitigation |
|---|------|---------------------|------------|
| R1 | U-072 changes a `strings.xml` or leaves lint red | Low / low | `start` separates the two cases; D3, D5 |
| R2 | A byte-order mark or line ending is lost | Low / low | Edits as bytes; `end` compares the whole text; blobs |
| R3 | With very large system text the summary needs more than 10 lines and its end is cut | Low / low | SC-3 |
| R4 | A later translation brings the old promise back | Very low / low | None built; a private app without a translation service |
| R5 | A later story changes the trigger, and the text is wrong again | Medium / low | BUG-025 keeps the alternative on file; 5.1 lists the code each claim rests on |
| R6 | The incremental build packages old translations | Very low / medium | I2 step 2 reads both APKs |

**Observations outside this story** (for the orchestrator)
- `app/src/main/res/values-gr` is not selected by a phone set to Greek (`el`), so none of its texts is ever shown there. Older
  than this work. The folder is not renamed here; a low-severity finding of its own.

**Scope concerns** (all ruled: ruling 112, Record 32)

| # | Concern | Ruling |
|---|---------|--------|
| SC-1 | The README's last sentence, as first written ("a backup also waits"), followed "tap Backup to back up at once" and was not true for the button, which has no network constraint and may use mobile data | "a scheduled backup"; the broadcast stays BUG-032's question Q-1 |
| SC-2 | "Open the app to let a held backup run" could be read as ending the 15-minute wait too. It does not: on 2026-12-22 an SMS arrived with the app on screen and no trigger fired within two minutes | No change: "held" means work Android holds for a rarely opened app; the sentence before gives the period. See section 11 |
| SC-3 | The text is about five times as long as the old one; the view shows at most 10 lines | Accepted; the device check notes whether the end is visible |

## 9. Constraints for the Developer

One session. Edits in `app/` and `README.md` only through `$X apply`. No external `diff` or `cmp`; no `unzip` or `zipinfo`;
`ls` is an alias (`command ls -1`). No adb or device. No commit, stash, reset or checkout (the one restore is in "Commit and
recovery"). No change to a test, a build file, the lint files, the verification file or a floor. No e-mail address, host
name, user name or profile path in a repository file. Safe stopping points, never while Gradle runs: after I0, after I1.

## 10. Self-Test of the Plan's Commands (ruling 73)

Run in Git Bash in a scratch folder outside the repository: a small Git repository with HEAD's `app/src/main`, `app/src/test`,
README and other documents, `core.autocrlf=true`, files checked out with CRLF as in the real tree. The tool was extracted
from this file for S1. For Amendment A1, S1 to S3, S8, S9, S11 and S15 were run again with the corrected sentence, and S16
was added. S4 to S7, S10, S12 to S14 are of iteration 1: the tool's code and the `strings.xml` texts did not change.
For Amendment A2, S1 to S3, S8, S9, S11, S15 and S16 were run again and S17 to S20 were added.

| # | Command as it stands in the plan | Input | Expected | Observed |
|---|----------------------------------|-------|----------|----------|
| S1 | `git hash-object` of the tool taken from 3.5 | this file | the blob of 3.5 | equal |
| S2 | `$X start` | HEAD's files | 26 files, 24 locales, `mismatches=0`, exit 0, no `NOTE` | as expected |
| S3 | `$X apply`, `$X end $START` | the same | `edited 26`; `mismatches=0` twice; `missing 0` of 227 used ids | as expected |
| S4 | `apply` or `start` on wrong input | edited tree again; another default text; one LF line in a CRLF file; a 25th locale folder; an unrelated string changed | 26 mismatches and no write; 1 and no write; 1; 1; only a `NOTE`, exit 0 | as expected |
| S5 | `apply` and `end` on files with LF; `end` after another string was changed | - | `mismatches=0`, still LF; 2 mismatches, exit 1 | as expected |
| S6 | `aapt2 compile` of the 25 edited `strings.xml` and three other `values/` files, `aapt2 link` against `android-36`, before and after the edits | scratch copies | all compile, both link; the dumps differ in this string only | 28 of 28, link 0 and 0; dump numstat `1	25` |
| S7 | `$X apk "$AAPT2" <apk>` | the linked file after, before, and a missing file | exit 0 with 1 and 25 configurations; exit 1; exit 1 | as expected |
| S8 | (A2) The new texts against the story: AC-1; AC-2's blockquote with both corrections (rulings 112 and 114), and the second paragraph "as built" quoted in the second correction | the story file | AC-1 equal byte for byte; AC-2 equal in words and paragraphs, both ways; without the second correction, or without either, not equal | as expected; 225 characters; 2 paragraphs |
| S9 | The `git diff` commands of I1 and the commit forms | scratch repository before and after a commit | numstat 24 × `0	1`, `1	1`, `12	4`; one hunk each; 26; 24; no forbidden path | as expected |
| S10 | `$X ui <dump>` | constructed dumps: right; without the texts, with another text in it | exit 0; exit 1, the other text not printed | as expected |
| S11 | The searches of I0 step 2, the claim check of step 3, the `@Test` count | the repository's `HEAD` | the hits of 3.4; test hits none; 24 lines; a number | as expected; 845 |
| S12 | `sdk_dir.py`, `aapt2 version` | - | the SDK folder; a version | aapt2 2.20 |
| S13 | The restore command, then `start` | an edited tree | `mismatches=0` | as expected |
| S14 | The hygiene scan | a clean folder; a folder with a profile path | exit 1; a line and exit 0 | as expected |
| S15 | I0 step 2 and I2 step 4 as whole blocks, without `./gradlew --status` | scratch repository | the stated results | as expected (`the count is 845 at both ends`) |
| S16 | (A1) The two `grep` filters of device step 3 | constructed log lines: a trigger, a backup start, a line with an address | time and event of the first two; nothing of the third | as expected |
| S17 | (A2) Device step 5 and the `rm` of step 6, with a stand-in for `adb` | a good dump; a dump that fails with exit 1, and one that prints an error with exit 0, each with older files `u078-ui.xml` and `u078-ui-<n>.xml` of an interrupted run on the device; an empty dump; a failed `cat`; a failed `rm`, then a failed dump | first `ui-exit=0`; all others not 0 and no `RESULT … mismatches=0`; local files gone after step 6 | as expected |
| S18 | (A2) Device steps 1, 2 and 3 with the stand-in | two AVDs running; right and wrong APK hash, a failed install; a log, and a failing `logcat` | two names listed and nothing else sent to `Pixel_10_Pro`; install only with the right hash, else exit not 0; the events, then `logcat-exit` not 0 with `lines=0` | as expected |
| S19 | (A2) `$X end` on a default text with a `%` | the edited tree, one character added | mismatches, among them "the value needs escaping" | as expected |
| S20 | (A2) `apply` with the 20th locale file read-only, then `end`, then the restore command, `start`, `apply` | scratch repository | no `RESULT` line, exit 1, 20 files changed; `end` reports mismatches; after the restore `mismatches=0` twice | as expected |

## 11. Not Verified, and Limits of the Text

- **Opening the app does not end the 15-minute wait.** It lets work run that Android holds for a rarely opened app. A new SMS
  still waits for the trigger's next period, also with the app on screen (SMS of 17:06:22 on 2026-12-22: 14 min 22 s).
- **The restart of the wait** (5.1, b2) is read from the code and the contract, not observed on a device.
- **The fallback on the emulator in another language: not run.** Setting only this app's language would show it, but that is a
  device setting outside the app's own state, and those are the product owner's to change (orchestrator's ruling).
- A screen reader set to another language may read the English paragraph with that language's voice. Accepted with the
  fallback; the app has one user.
- Every Gradle command. That lint is green at `START` depends on U-072, which has no plan yet.
- The tool's `apk` mode on a real APK of this app: it was run on a linked resource file. That the release APK keeps the
  string's name rests on U-071 L27 (names of `xml` resources are kept) and on resource shrinking being off.
- The fallback on a phone set to another language: platform behaviour, recalled. AC-10 runs in the emulator's language.
- The number of lines on screen; the device commands (no device was used; the filter of step 3 ran on constructed lines); a
  physical phone.
- How long Android holds the work of an app that is not opened. The text claims no figure.

## 12. Quality Attribute Coverage (ISO/IEC 25010)

| Characteristic | Finding |
|----------------|---------|
| Functional Suitability | The text describes what the app was measured to do; each claim has a source (5.1) |
| Performance Efficiency | Not applicable: 24 strings fewer in the APK |
| Compatibility | The preference's key, values and default are unchanged; nothing on a phone is migrated |
| Usability | The owner learns why a backup is late and what to do. Costs: a longer text, and English in the 23 languages whose folder a phone can select |
| Reliability | No behaviour changes; the limit itself stays (owner's decision) |
| Security | Not affected |
| Maintainability | The fact is kept in 2 places instead of 26 |
| Portability | Resource fallback is the same on every supported level (minSdk 24), recalled |

## 13. Artifacts Consulted

| Artifact | Path | Purpose |
|----------|------|---------|
| Story U-078 | `sdlc/artifacts/build/sprints/sprint-025/U-078-incoming-backup-delay-text-corrected.md` | In full |
| BUG-025 | `sdlc/artifacts/stories/BUG-025-incoming-sms-backup-delayed-by-trigger-period-and-job-quota.md` | Description (facts 1 to 7, what the texts promise), owner's decision, criteria, Suggested Approach on the text; the rest by search |
| BUG-029, BUG-032 | `sdlc/artifacts/stories/` | BUG-029: Description (the chain and the table of runs), its result from Record 31; BUG-032: item 1, by search |
| Decision appendix | `sdlc/artifacts/build/feasibility/U-062/thunderbird-mail-libraries-feasibility-analysis.md` | Records 24 to 31 in full; Records 14 and 20 and ruling 54 in part |
| Device evidence | `sdlc/artifacts/build/sprints/sprint-024/U-075/evidence/AC12-emulator.txt` | In full |
| Measurement records | `sdlc/artifacts/build/research/2026-11-21-incoming-backup-delay-measurement.md`, `2026-11-21-background-backup-and-boot-observation.md` | The cited findings |
| Earlier stories | `sdlc/artifacts/build/sprints/sprint-025/`: plans of U-071, U-074, U-076, U-079 (searched for the files of this story; U-079 also for the form); stories U-072 and U-077 (criteria and file lists) | Predicted start state. U-077 has no plan yet |
| CR-016, REQ-MODERNIZATION-015 | `sdlc/artifacts/build/change-records/`, `sdlc/artifacts/requirements/modernization/` | AC-13 in full |
| Other approved REQ, DES, CNTR | `sdlc/artifacts/requirements/modernization/`, `sdlc/artifacts/design/` | Status and a search for this text, translations and latency; DES-MODERNIZATION-002 `:565`, -013 `:107`; CNTR-MODERNIZATION-004 INV-4 |
| Source at HEAD | `app/src/main/res/values*/strings.xml`, `values/arrays.xml`, `xml/preferences.xml`, `scheduler/WorkManagerScheduler.kt`, `worker/BackupTriggerWorker.kt`, `activity/MainViewModel.kt`, `activity/fragments/AutoBackupSettings.java`, `MainSettings.java`, `README.md`, `CHANGES`, `metadata/`, `about.html` | The parts cited |
| Build and lint files at HEAD | `app/build.gradle`, `app/lint.xml`, `app/lint-baseline.xml` | L5 to L7 |
| Library | `androidx.preference` 1.1.0 (cached AAR), layout `preference_material.xml` | L9 |

## Verdict

**PASS.** The owner's wording is approved and agrees with the measurements. All 26 old texts are found, the edits were
applied to copies and compiled, and every criterion has a step. Amendments A1 and A2 apply
rulings 112 and 114 and answer both blockers; no concern is open.

## Phase Completion Report
---
story_id: "U-078"
phase: "planning"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-078/plan.md"
story_status: "in-progress"
current_build_phase: "planning"
errors: []
notes: "26 text edits by one checked tool, no test change, 4 Gradle runs, one device step for the orchestrator. Amendment A1: ruling 112. Amendment A2: ruling 114 (one README sentence added), device step 5 cannot read a stale dump, all gate findings answered. Nothing was run with Gradle."
---
