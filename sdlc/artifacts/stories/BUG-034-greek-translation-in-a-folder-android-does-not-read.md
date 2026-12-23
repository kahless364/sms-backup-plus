---
type: bug
status: ready
artifact_type: bug
severity: low
priority: medium
complexity: medium
parallel_eligible: true
iteration: 1
requirements: []
design_docs: []
integration_contracts: []
dependencies: []
related_items:
  - U-078
  - BUG-025
platforms: []
tags:
  - localisation
  - resources
  - greek
id: BUG-034
title: The Greek translation is in a resource folder Android does not read as Greek, so phones set to Greek show the English text
domain: build
origin: code-review
updated_at: '2026-12-23T00:40:11.416Z'
---

# BUG-034: The Greek translation is in a resource folder Android does not read as Greek, so phones set to Greek show the English text

## Description

The app's Greek texts (184 strings at commit `d0791f9e`) are in `app/src/main/res/values-gr/strings.xml`. Android selects resources by language code, and the code for Greek is `el`; `gr` is not a language code Android uses for Greek. A phone set to Greek therefore finds no matching folder and shows the default English texts. The folder has had this name since before this engagement (its history before 2026 shows commits of 2019 and earlier).

Found by the depth-check gate of story U-078's plan (2026-12-22) while counting the languages that lose one translated string: 24 locale folders, 23 languages that Android can select. Verified by the orchestrator: the folder exists, its texts are Greek, and there is no `values-el` folder. That Android does not map `gr` to Greek is recalled platform behaviour, not tested on a device.

## Steps to Reproduce

1. Set a device's language to Greek.
2. Open the app.
3. Observe: English texts.

## Expected Behavior

A phone set to Greek shows the Greek texts the app ships.

## Actual Behavior

English texts.

## Evidence

- `git ls-tree --name-only d0791f9e app/src/main/res/` lists `values-gr` and no `values-el`.
- `sdlc/artifacts/build/sprints/sprint-025/U-078/expert-depth-check.md`, recommendation R-2.

## Acceptance Criteria

- [ ] AC-1: the Greek texts are in `values-el`; `values-gr` no longer exists; the file's content is unchanged by the move (same blob).
- [ ] AC-2: lint passes with the same result as before, or every changed finding is listed and explained (texts that were never shown may now be checked against the default file: missing or extra entries, format arguments).
- [ ] AC-3: the build's gates pass; no test changes.

### Integration Criteria (if fix modifies component boundaries)

- [ ] IC-1: not applicable.

## Impact Analysis

A folder rename. The texts have not been shown for years, so they were also not maintained with care: strings removed or changed since may be stale in this file, and a per-cent sign or apostrophe that never mattered will matter once the folder is read. Story U-078 deletes one string's line from this file before any rename.

## Suggested Approach

Advisory. `git mv` the folder, run lint and the resource compile, read the lint findings for the file, and compare its string names and format arguments with the default file by script. This is a private build for one user; if nobody needs Greek, the alternative is to delete the folder and say so.

## Affected Code

| File | Current Behavior | Change |
|------|-----------------|--------|
| `app/src/main/res/values-gr/strings.xml` | Never selected | Move to `values-el`, or delete |

## Existing Behavior to Preserve

- Every other language as today.

## Verification Steps

Written with the story that takes this bug.

## Root Cause Analysis

A wrong folder name, older than this engagement.

## Technical Context

- 24 locale folders at `d0791f9e`: ca, cs, da, de, es, fr, gl, gr, hu, it, ko, nb-rNO, nl, pl, pt-rPT, ru, sk, sq, sr, sv, tr, uk, zh-rCN, zh-rTW.

## Supporting Documentation

- Story U-078 and its plan (`sdlc/artifacts/build/sprints/sprint-025/U-078/plan.md`, "observations outside this story").

## Implementation Notes
<!-- Added by agents during build -->

## Review Findings
<!-- Summarized from workspace artifacts -->

## Notes

- Severity low: the app is a private, unpublished build for one user, who has not asked for Greek.
- **Question for the product owner, when convenient:** move the folder so that Greek works, or delete it? Recommended: move it; the change is one folder name.
