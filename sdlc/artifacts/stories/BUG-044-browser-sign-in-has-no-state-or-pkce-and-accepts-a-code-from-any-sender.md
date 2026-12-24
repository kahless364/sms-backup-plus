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
  - U-077
  - U-020
  - BUG-035
  - BUG-041
  - BUG-042
platforms: []
tags: []
id: BUG-044
title: The browser sign-in to Google sends no state value and no PKCE challenge, and its redirect screen accepts an authorisation code from any sender
domain: build
origin: code-review
updated_at: '2026-12-23T20:52:25.964Z'
---

# BUG-044: The browser sign-in to Google sends no state value and no PKCE challenge, and its redirect screen accepts an authorisation code from any sender

## Description

From the security review of story U-077, finding SR-3. The review read code; this record read it again. **Nothing was run.** "Read" means read in the code or in the platform source (levels 34 and 36.1), "inferred" means derived from it, "recalled" means general knowledge without a source at hand. `…` stands for `app/src/main/java/com/zegoggles/smssync`. Lines are those of the working tree on `8dd46174` with U-077's change; the manifest is U-077's version.

The owner signs in with a user name and an app password and does not use this path.

### The flow today (read)

| Step | What the code does | Place |
|------|--------------------|-------|
| 1. Start | Advanced settings, "Legacy settings", switch "Connect" ("Connect your Gmail account (unsupported).") | `res/xml/preferences.xml:300-316`; `…/activity/fragments/AdvancedSettings.java:97-122` |
| 2. Phone account first | The app looks for Google accounts on the phone. The browser is offered if it finds none, if the permission is refused, or after an error with the chosen account | `…/activity/auth/AccountManagerAuthActivity.java:85-108`; `…/activity/MainActivity.java:268-270`, `:353-359`, `:490-493` |
| 3. Authorisation address | `https://accounts.google.com/o/oauth2/auth` with `scope` (full mailbox, e-mail address, `openid`), `client_id`, `response_type=code`, `redirect_uri`. **No `state`, no `code_challenge`**; the constant `STATE` (`:83`) is unused | `…/auth/OAuth2Client.java:164-171` |
| 4. Return | `com.zegoggles.smssync:/oauth2redirect` opens `RedirectReceiverActivity`: `exported="true"`, action `VIEW`, categories `DEFAULT` and `BROWSABLE`. The filter names a path but no host, so the platform compares the scheme only | `AndroidManifest.xml:100-112`; platform `IntentFilter.matchData` |
| 5. Check | **Only the scheme.** Then `code` and `error` are passed on as an event | `…/activity/auth/RedirectReceiverActivity.java:31-47` |
| 6. Exchange | The code goes to `https://www.googleapis.com/oauth2/v3/token` with the client id and redirect address, without a `code_verifier` | `OAuth2Client.java:173-191`, `:229-238`; `MainActivity.java:255-258` |
| 7. Storage | Both tokens in the encrypted credentials store, the account name in the ordinary settings. An earlier Google sign-in is overwritten without a question | `MainActivity.java:332-334`; `…/preferences/AuthPreferences.java:165-176` |

**Client secret:** none in the code or resources, and none is sent. The client id is in `res/values/keys.xml:3`; it is a public identifier.

**An existing password set-up is not touched (read).** The sign-in does not change the setting "Authentication" (`server_authentication`, default: password). Backups use the Google tokens only if the user has set it to "XOAuth2 (Gmail)" (`AuthPreferences.java:247-266`, `:296-298`).

### Can the path be reached?

- **Yes, up to the browser (read).** The switch is enabled and behind no flag; only the texts say "unsupported".
- **In full screen it probably cannot be completed (inferred).** The sign-in screen listens only while it is started (`OAuth2WebAuthFlowHelper.kt:26-31`), and the event is not kept for later (`FlowSyncStateRepository.kt:39-43`). Behind a full-screen browser the screen is stopped, so the genuine code is lost; on return the screen cancels itself (`OAuth2WebAuthActivity.java:33-38`). The user sees "Could not obtain access token". In split screen, with the sign-in screen still visible, the code should arrive.
- **Since story U-020 (`ffae43c5`).** Before it, the screen listened until it was destroyed.
- **Not knowable offline:** whether Google still accepts this client id, this redirect form and these scopes.

### Two attacks

**What both need:** a code for the attacker's own account. The attacker can open the app's authorisation address (everything in it is public), sign in and keep the code instead of following the redirect. It works once and for a short time (recalled).

**A. A code sent while no sign-in is in progress.** Any app, or a link the owner taps, can open the redirect screen. **Gain: nothing (inferred).** No screen is listening and the event is dropped. The app may come to the front for a moment.

**B. A code sent during the owner's own sign-in.**

- **Window:** the sign-in screen must be started. That is the moment before the browser covers it, or the whole time in split screen.
- **Sender:** another app that may open a screen at that moment (recent Android versions restrict this from the background, recalled), or a page or link in the browser.
- **Result:** the app exchanges the attacker's code and stores the attacker's tokens. It cannot notice, because it sent no `state` to compare.

**When the owner's SMS would reach the attacker's mailbox:** only if **all** of these hold:

1. The forged code arrives in the window of attack B.
2. Google accepts the code, and the app can read the account's address; without it the sign-in does not count (`AuthPreferences.java:160-163`).
3. "Authentication" is set to "XOAuth2 (Gmail)", before or later.
4. Google accepts the token for saving mail. The project's notes say it has not since 2019 (`sdlc/artifacts/engagement/endpoints.md:17-19`; not re-checked).

**With the owner's set-up condition 3 is not met: backups keep going to the owner's mailbox.** If all held, manual and automatic backups would go to the attacker's account.

**What the user would see:** "Requesting access…", then "Connected as" with the attacker's address in the advanced settings. No question and no warning.

### Also read

- **A malformed redirect can end the app (inferred).** An address without a slash, such as `com.zegoggles.smssync:x`, matches the filter. `getQueryParameter` throws `UnsupportedOperationException` for such an address (platform `Uri.java`), and `RedirectReceiverActivity.java:33` does not catch it. A tapped link would be enough; a running backup would be interrupted.
- **A linked Google account cannot be removed in the settings.** The "Disconnect" dialog exists (`…/activity/Dialogs.java:212-229`), but nothing opens it since U-020; the switch always starts a new sign-in (`MainActivity.java:343-352`). So a wrongly linked account stays.

### What the rules ask of an installed app

All recalled; no source could be opened. Check before use.

| Rule | Source | Today |
|------|--------|-------|
| PKCE for public clients, method `S256` | RFC 7636; RFC 8252; RFC 9700 | Missing |
| A `state` value, checked on return | RFC 6749, 10.12; RFC 8252 | Missing |
| Redirect by a claimed `https` address, a private-use scheme from a domain name in reverse order, or loopback | RFC 8252, section 7 (an earlier draft is cited in `OAuth2Client.java:33-43`) | Private-use scheme with the package name |
| Google: custom schemes no longer offered to new Android clients, loopback blocked for them, its own sign-in library recommended | Google's documentation | Unknown for this client id |

`state` is what stops a forged code. PKCE mainly stops another app that claims the same scheme from using a **stolen** code.

## Steps to Reproduce

Derived from the code. **Not run.** Use a test installation.

1. In split screen, start the browser sign-in and leave the sign-in screen visible.
2. Send a made-up code: `adb shell am start -a android.intent.action.VIEW -d "com.zegoggles.smssync:/oauth2redirect?code=made-up"`
3. Observe: the app shows "Requesting access…" and tries to exchange the code it never asked for. Google should refuse it, and "Authorisation failure" appears.

Without step 1 nothing should happen (attack A).

## Expected Behavior

The app uses a code only if it belongs to a sign-in the app itself started and that is still open. Anything else is ignored and changes nothing.

## Actual Behavior

While the sign-in screen is started, the app exchanges any code from any sender.

## Evidence

- `sdlc/artifacts/build/sprints/sprint-025/U-077/review-security.md`, SR-3 (uncommitted when this was written), and the code named above.
- The review of June 2026 called the redirect acceptable because codes are single-use and short-lived (`sdlc/artifacts/build/reviews/consolidated-2026-06/security-review.md:132`). That answers theft of a code, not a forged one.
- `app/build.gradle:69-72` switches off a lint check for this flow and defers it to "a dedicated auth story".

**Tests (read):** `OAuth2ClientTest` checks the client id, scopes, response type and redirect address. It does not check for `state` or PKCE, nor the content of the token request; its two network tests also pass if no exception is thrown. **No test covers `RedirectReceiverActivity`, `OAuth2WebAuthActivity` or `OAuth2CallbackTask`**; the coverage floor of `activity.auth` is 0 (`app/build.gradle:430-438`).

## Acceptance Criteria

**Which group applies is the product owner's decision Q-1.** AC-1 and AC-2 always apply.

- [ ] AC-1: with a stored user name and password, sign-in data, "Authentication" and the connection address are the same before and after the change; the existing tests for them pass unchanged.
- [ ] AC-2: a redirect with a made-up code, sent while no sign-in is in progress, causes no token request and changes no stored value; a test proves it.

**If the path is removed or switched off**

- [ ] AC-3: the merged manifest has no component that accepts the scheme `com.zegoggles.smssync`, and no code opens the authorisation address.
- [ ] AC-4: no setting offers the browser sign-in; stored Google tokens are treated as decided in Q-2.

**If the path is repaired**

- [ ] AC-5: each sign-in sends a new random `state`; a return with a missing, wrong or already used `state` causes no token request and changes no stored value. A test for each case fails on today's code.
- [ ] AC-6: each sign-in sends a new `code_challenge` with method `S256`, and the token request carries the matching `code_verifier`; a test checks both requests.
- [ ] AC-7: a genuine return is accepted when the sign-in screen was stopped behind the browser, and when Android ended the app's process meanwhile; tests prove both.
- [ ] AC-8: a redirect address without a slash, without parameters or with an `error` does not end the app; a test covers each.
- [ ] AC-9: the redirect form is one that Google's documentation allows for this client on the day of the change; the story cites it.

## Impact Analysis

- **User:** none for the owner's set-up. Attack B needs a sign-in the owner does not make.
- **Severity stays low:** the outcome would be serious, but it needs a narrow window, a changed setting and a Google service that is said to refuse such tokens. **It would no longer be low if a working Google sign-in were built on this code.**
- **Layers:** settings screen, sign-in screens, `OAuth2Client`, manifest.

## Suggested Approach

Advisory; nothing is decided. Removing the path closes the attacks, the malformed-address fault and the broken return at once. A repair touches code that a current Google sign-in would probably replace.

## Affected Code

| File | Current Behavior | Change |
|------|-----------------|--------|
| `…/auth/OAuth2Client.java:164-171`, `:229-238` | No `state`, no PKCE | Add both, or remove |
| `…/activity/auth/RedirectReceiverActivity.java:31-47` | Checks the scheme only | Check `state` and form, or remove |
| `…/activity/auth/OAuth2WebAuthActivity.java`, `OAuth2WebAuthFlowHelper.kt` | Loses the code when stopped | Receive it reliably, or remove |
| `AndroidManifest.xml:94-112`; `res/xml/preferences.xml:300-316` | Exported redirect screen; "Legacy settings" | According to Q-1 |

## Existing Behavior to Preserve

- Sign-in with user name and password, for Gmail and for other servers.
- Stored credentials: the password in every case; Google tokens until Q-2 is decided.
- Tokens stay in the encrypted store, and no log line holds a code or token.

## Verification Steps

1. AC-1, AC-2 and AC-5 to AC-8: unit tests with a replaced token endpoint; no Google account needed.
2. AC-3: read the merged release manifest. AC-4: open the advanced settings.
3. AC-9: read Google's documentation online.

## Root Cause Analysis

The flow never tied the answer to the request. The lost code is a side effect of U-020, which bound listening to the screen being visible.

## Technical Context

- An event that is kept and replayed would repair AC-7 but widen the window for forged codes. It must not come without AC-5.

## Supporting Documentation

- EPIC-MODERNIZATION-006, line 72: Google sign-in is a later product goal, out of scope there. REQ-MODERNIZATION-019, items 6 and 10, and the U-062 feasibility analysis, section Q10.b, call it separable from the mail library. **No requirement or design for it exists.**
- DES-MODERNIZATION-011 and CNTR-MODERNIZATION-008 cover only the scopes and the lookup of the account's address.
- BUG-035, item 1: another exported screen that trusts its sender. BUG-042: stored credentials on a device transfer.

## Implementation Notes
<!-- Added by agents during build -->

## Review Findings
<!-- Summarized from workspace artifacts -->

## Notes

### Questions for the product owner

- **Q-1:** should the browser sign-in be removed (or switched off) until a current Google sign-in is built, or repaired now? Your answer "lets just keep an app password for now" (U-062 analysis, line 2191) was recorded as not retiring the XOAuth2 mode.
- **Q-2:** if it is removed, does that include the sign-in through a Google account on the phone and the choice "XOAuth2 (Gmail)"? And should Google tokens already stored be deleted?

### Scope concerns for the orchestrator

1. The missing way to disconnect an account and the lost code are faults from U-020, not part of SR-3. If this record waits for the Google story, decide whether they wait too.
2. BUG-042 speaks of removing the account. By this reading no screen offers that today.
3. `endpoints.md:5` and `:53` say the client id is not in the repository; it is.

### Where the record could go (proposal, not decided)

- **A small story of its own**, if the path is removed or switched off.
- **With the future story on current Google sign-in**, if it is replaced. The path then stays as it is until that story.
- With BUG-041's story only if the change is limited to the settings: both touch `AdvancedSettings.java`, otherwise they share nothing.

### Not verified

- Everything marked inferred: both attacks, the length of the window, the lost code, the split-screen case, the malformed address.
- Everything on Google's side: the client id, the redirect form, the scopes, whether a foreign code is accepted, whether mail can be saved with such a token.
- The rules table, and Android's limits on opening screens from the background.
- Platform levels other than 34 and 36.1; the app runs from level 24.
- Whether Google tokens are stored on the owner's phone, and how "Authentication" is set there; the owner's statement is taken as given.
