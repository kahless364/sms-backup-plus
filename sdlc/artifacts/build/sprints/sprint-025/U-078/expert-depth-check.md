---
artifact_type: gate-result
gate: expert-depth-check
gate_id: "expert-depth-check"
checkpoint: plan-gate
pipeline: story-build
story_id: "U-078"
verdict: PASS with recommendations
severity: warning
iteration: 1
agent: "Solution Architect (separate instance)"
reviewer_mode: separate_instance
timestamp: "2026-12-23T00:18:00Z"
artifact_reviewed: "sdlc/artifacts/build/sprints/sprint-025/U-078/plan.md (iteration 1 with Amendment A2, blob 141169fcdc25815756bb104b86d45542495179ee)"
recommendations_count: 2
earlier_records:
  - "2026-12-23T00:10:00Z: PASS with recommendations (5), on Amendment A1, blob ae7c1253f4e6070998e648b11383546e869c0aba"
---

# Gate Report: expert-depth-check — U-078

## Re-check of Amendment A2 (2026-12-23)

Verdict: **PASS with recommendations** (2 could). Nothing is missing for the eight criteria.

| Earlier point | Now |
|---------------|-----|
| R-1, several preferred languages | Done (2.1) |
| R-2, 23 languages | Done (2.1, section 12); `values-gr` is listed as an observation outside this story |
| R-3, checks without effect | Done (2.1) |
| R-4, screen readers | Done (section 11) |
| R-5, this app's language only | Declined by ruling and recorded as "not run" (section 11). Accepted: the APK's resource table shows that no translation is left |
| Criterion 8, the lapse in claim (b) | Closed. The claim is tried against the delays offered, and the limit of the evidence is stated |

**`String.format` in `ListPreference.getSummary()`.** A good addition to criterion 6: it corrects the plan's earlier "no code
formats it" from the library's bytecode and gives the reason for refusing `%`. The new text has no `%`, and the tool's `end`
mode refuses one. I did not read the bytecode again; the statement agrees with what I recall of the library.

**Recommendations**

- **R-6 (could).** Claim row (g) names only Wi-Fi. With "Require Wifi" off a backup also waits while there is no connection.
  Replace "or that waits for Wi-Fi" with "or that waits for a network connection", and "adds at most the short delay" with
  "adds at most the short delay once the backup could run".
- **R-7 (could).** Device step 3 says "Nothing may be held at this point: installing over the app makes it cancel and
  re-register its jobs". That holds for the regular backup and the trigger. `cancelAll()` does not cancel `INCOMING`, and in
  the record of 2026-12-22 a left-over incoming backup ran when the app was opened after the install. Proposed: "Perhaps
  nothing is held: installing over the app cancels and re-registers the regular backup and the trigger, but not a waiting
  incoming backup." The step decides nothing, so the check is not affected.

**Not verified in this re-check:** the device commands and their stand-in tests, Gradle, device, network.

---

*First record, on Amendment A1, unchanged:*

Verdict: **PASS with recommendations** (2 should, 3 could). The untrue README bound is a blocker of the other gate
(`contract-verification.md`, B-1) and is not counted again here.

## 1. The eight criteria

| # | Criterion | Finding |
|---|-----------|---------|
| 1 | Pattern grounding | Met. Section 1b names default resource with locale fallback, all locales in one commit, and checking the built artifact, each tied to a step |
| 2 | Anti-pattern recognition | Met. One fact in many copies, change-detector test, machine-translated caveats; each explains a decision |
| 3 | Trade-off articulation | Met. D-1 to D-4 name the alternatives and why they lose; the cost (English under a translated title) is stated |
| 4 | Citation depth | Met for this size. Sources are named and marked as recalled; project precedents carry line numbers, and both were confirmed |
| 5 | Quality attributes | Met. All eight are considered. Usability misses screen readers (R-4); "24 languages" is one too many (R-2) |
| 6 | Tooling evidence | Met. Blobs, numstat, `aapt2` compile and link, packaged resource table, 16 self-tests. This gate repeated `start`, `apply` and `end` with the same results |
| 7 | Sequencing rigour | Met. Start state predicted story by story; all-or-nothing edit; recovery; stop table |
| 8 | Anti-slop check | Met, with one lapse: claim (b) was accepted without trying it against the four delay settings (B-1) |

## 2. What an Android localisation expert would raise

| Subject | At `HEAD` | In the plan |
|---------|-----------|-------------|
| Several preferred languages (Android 7 and later) | The platform may choose another listed language before the default. Here it cannot matter: after the change no `values-*` folder has the string, so only the default is left. Keeping even one translation would bring the question back | Missing: R-1 |
| Greek | The folder is `values-gr`; the language code for Greek is `el`. Phones set to Greek do not select it and already show English. An existing defect, outside this story | Missing: R-2 |
| Right-to-left | No right-to-left folder, and the manifest does not set `supportsRtl`; such phones already show the app in English | Missing, no effect: R-3 |
| Pseudo-locales, resource filters, per-app language | None: no `pseudoLocales`, `resConfigs`, `localeFilters`, `locales_config.xml` or `setApplicationLocales` | Missing, no effect: R-3 |
| Translated title over an English text; English button name | Accepted by the owner | Stated (2.1) |
| Translators or a translation service | None configured; `CHANGES` shows past contributions by pull request | Stated (R4). Deleting beats keeping: a stale translation is a false promise nobody can check, and Android has no "outdated" marker a user would see |
| Long text, large font | Limit of 10 lines, estimated 5 to 6 | Stated (L9, R3); looked at in the device check |
| Screen readers | An English paragraph read by a non-English voice may be hard to understand | Missing: R-4 |

## 3. Recommendations

**R-1 (should).** Add to section 2.1, after "Effect for a non-English phone":

> **Several preferred languages.** On Android 7 and later the platform may take a text from another language in the user's
> list before the default (recalled). After this change no `values-*` folder holds the string, so the default is the only
> candidate for every list. This is a reason to delete all 24 and keep none.

**R-2 (should).** Correct the count of affected languages. In section 12, Usability, replace "English in 24 languages"
with:

> English in the 23 languages whose folder a phone can select. `values-gr` is not the code for Greek (`el`), so phones set
> to Greek already show English; renaming the folder is outside this story.

The orchestrator may record the folder name as a low-severity finding of its own.

**R-3 (could).** Add one line to section 2.1:

> Checked at HEAD and without effect here: no right-to-left folder, no `supportsRtl`, no pseudo-locales, no resource or
> locale filter, no per-app language list.

**R-4 (could).** Add to section 11:

> A screen reader set to another language may read the English paragraph with that language's voice. Accepted with the
> fallback; the app has one user.

**R-5 (could).** Section 11 leaves the fallback on a phone in another language unverified. On Android 13 and later it can be
seen without changing the system language, by setting this app's language only (command recalled, not tested):
`"$ADB" -s $SER shell cmd locale set-app-locales com.zegoggles.smssync --locales de`, then the dump of step 5, then the
same command with an empty list. Expected: a German title over the English text. It needs a ruling that a per-app language
is not a "system setting" under AC-10. The resource table of the APK (I2 step 2) is enough without it.

## 4. Proportion and honesty

- **Four Gradle runs** are much for a text change, but AC-8 requires the gate and the lint before and after. The two runs at
  the end are needed, because deleting resources can break linking or lint. The two at the start separate an inherited
  failure from this story's. The plan adds none of its own.
- **The tool** is long for 26 lines. It is justified by 24 files in several scripts, CRLF in the working tree and one
  byte-order mark, and it also produces the evidence.
- **No unit test** is right; the reason in 2.2 holds.
- **Honesty:** section 11 is open about Gradle, the real APK, the fallback, the line count and how long Android holds work.
  Recalled facts are marked.

## 5. Not verified

Platform behaviour (language list, `supportsRtl`, screen readers, the per-app language command) is recalled, not read.
The line estimate and `aapt2` results were not repeated. No Gradle, device or network.
