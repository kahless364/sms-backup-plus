---
artifact_type: plan
story_id: "U-077"
gate_id: "planning"
checkpoint: "planning"
verdict: "PASS"
agent: "Solution Architect"
timestamp: "2026-12-23T00:20:46Z"
iteration: 1
amendment: "A1"
base_commit: "818ebb06"   # PLAN_HEAD. The start commit is read at I0: the commit that closes U-076
contracts_verified:
  - CNTR-MODERNIZATION-004
risks_identified: 9
---

# Implementation Plan: U-077 — The SMS-Received Receiver Is Removed; the Content Trigger Is the One Incoming Path (CR-017, Contract v4)

Story: `sdlc/artifacts/build/sprints/sprint-025/U-077-sms-received-receiver-removed.md` (binding: AC-1 to AC-12, IC-1 to
IC-3). Form: U-079's plan.

**Amendment A1** answers the plan gates; its table is at the end of the front part. The text below already contains every change.

**The change in one sentence.** Two files are deleted and five small edits are made in three files, all in one commit;
no permission, no other component and no behaviour changes.

**Size.** 2 deletions, 5 edits, 4 tests fewer, no test added, 1 check tool, 1 injection on the tree, 14 in memory,
**5 Gradle runs**, one developer session. The developer commits nothing.

**Planning state.** Code was read with `git show HEAD:<path>` at `aaefb4e8`; U-080 was committed meanwhile (`818ebb06`) and
touches none of the files below. The working tree under `app/` and `app/build` were not read. Nothing was run with Gradle or on a device.
Line numbers are those of `818ebb06`; every place is located by its text.

## Amendment A1 (to iteration 1, 2026-12-23, after the plan gates)

Plan review FAIL (B-1), contract verification PASS (O-1 to O-7), depth check PASS with recommendations (R-1 to R-5). The removal, the edits, their
blobs, the injections, the counts and the coverage are unchanged. The check tool changed in one mode (`log`). SC-1 to SC-7 are accepted (ruling 113).

| Finding | Change, and where |
|---------|-------------------|
| **B-1** step 4 could report `RESULT clean` after a crash | Section 10 step 4: the running process is recorded before the SMS, and the ids of steps 3 and 4 and of the dump go to both tools. T22, T23 |
| B-1, the same defect class, whole section 10 | (a) The tool also counts a crash by the app's **process name**, whatever ids it is given (`crash-by-name`). (b) The dumps of steps 4 and 5 begin at `G`, taken before step 3's dump, so no time between the steps is unread (before: a crash on the Home key was in no dump). (c) A marker line in the log shows that a dump reaches back to its start; without it the dump does not count. (d) Step 5 reads the log once more. (e) The result is read from the trigger's own time `TT`, so an older waiting backup is not taken for this one. (f) Step 6 counts only after the device was seen to go away. (g) `OW` is a new, empty folder; every file is written with `>` |
| Plan review O-1 | Step 6 in three calls, each at most 450 s of waiting |
| O-2, O-4 | Section 10, "Shell": values are typed out in each call; U-075's text on other devices |
| O-3 | Row D10: "lint does not guard this" only if the lint report exists; otherwise D9 |
| O-5 | L11: read for lint 32.5.3 (by the plan review) |
| O-6 | Nothing to change: U-076 does not edit `BootReceiver`, and this plan never said so; 18/32 stands |
| O-7 | I1 step 1: the `rm` comes first |
| O-8 | Nothing to change |
| Contract O-1 | 8.1 names the content-trigger example |
| Contract O-2 | 8.1, X-2: read the block before deleting it |
| Contract O-3 | Section 9, "For the v5 record": the six sentences, located; SC-7 points there |
| Contract O-4 | Section 10 steps 1 and 5 record the version lines |
| Contract O-5 | Section 9: AC-1's command as worded, and AC-7's list, on the commit |
| Contract O-6, O-7 | The orchestrator's: the notes of 2026-12-22 in the story (ruling 113). SC-1, SC-3 and SC-4 cite them; SC-2 takes the report's better ground |
| Depth R-1 | 2.4: Android 7.0, 8.0 and 9 read in the bytecode; L4, L5, 8.4 |
| Depth R-2 | 2.4, last paragraph |
| Depth R-3, R-5 | One line each: 4.7 and 2.2 |
| Depth R-4 | Taken in a simpler form: up to **three** waits of 450 s, without looking for an earlier trigger. The rule becomes one sentence |

New blob: `u077_check.py` `ff8c6fdd591ca2b31495cd1fc441de2173318029` (was `cee09be2…`). Nothing is declined.

## 0. Binding Inputs

| Source | What binds this plan |
|--------|----------------------|
| Story U-077 | As written; section 8.3 names the points where this plan reads it in a particular way |
| CR-017 | "What the story that removes the SMS-received receiver must cite", items 1 to 6, with Amendment 1 (C-30, D-27: the merged-manifest check); rulings 3 (`RECEIVE_SMS` stays), 4 (coverage computed first, floor not lowered), 7 and 8 (other false statements go elsewhere); Part 4 (not a break) |
| CNTR-MODERNIZATION-004 v4 (`approved`) | Consumers row `:44`; INV-4 note `:283`; K-2 `:293`. Built against, not edited |
| DES-MODERNIZATION-005 | `:323` (what the story deletes, what stays, the static check), `:381` (the test is not INV-4 evidence) |
| BUG-023 | The two causes of non-delivery; PO-3 |
| Decision appendix | Record 20 with ruling 56 (the owner: "Remove it (Recommended)"); 18 (no `diff`, `cmp`); 14 and 20 (device); rulings 73, 75, 81, 96, 100, 104, 107, 109 |
| REQ-MODERNIZATION-015 AC-13, as amended by CR-016 | The count rule (section 5) |
| U-076's plan, section 10 item 5 | `BackupScheduler.java:32-33` is left for this story; `:36` and U-076's javadoc blocks are not touched here |

No requirement has `type: standard`.

## 1. Assumption Ledger

| # | Assumption | State |
|---|------------|-------|
| L1 | Outside `sdlc/`, the class or its broadcast is named in exactly 17 lines of 5 files (section 2.3) | Verified: `git grep` over the whole tree at `818ebb06` (scope verified via grep). Again at I0 |
| L2 | The stories before this one leave these files as section 3 says | Read in their plans; U-072 has no plan. Checked at I0 (row D2) |
| L3 | `BackupScheduler.java` at the start has blob `bbb2945f…` | Verified in scratch: U-076's own tool, taken from its plan, applied to HEAD's file |
| L4 | Android refuses `setComponentEnabledSetting` for a component the manifest does not declare: `IllegalArgumentException` "Component class … does not exist in …" when `targetSdkVersion` is 16 or more | **Read** in the bytecode of `PackageManagerService` of Android 7.0, 8.0, 9 (`setEnabledSetting`) and 16 (`setEnabledSettings`), with the comparison to 16; the message is also in 10, 13, 14 and 15. Source: the platform images Robolectric caches on this machine |
| L5 | What Android does with the stored enabled state of a removed component: section 2.4 | **Read** for Android 7.0, 8.0, 9, 10, 13, 14, 15, 16 in the same images; 7.1, 8.1, 11 and 12 **not read**; the emulator's own build is observed by IC-3 |
| L6 | Unit tests cannot see L4: since AGP 9 the unit-test manifest declares none of the app's components, and `App.onCreate` still passes | Read (`app/build.gradle`, comment of Rule 11; tests green today) |
| L7 | Coverage after the deletion is 18/32 = 56.25 % | Computed (section 2.5); measured at I0 and I3 |
| L8 | Merged manifests are at `app/build/intermediates/merged_manifests/debug/processDebugManifest/AndroidManifest.xml` and `…/release/processReleaseManifest/…` | From U-068's evidence recipe and U-071's plan (4.L, EV-B), both AGP 9. A moved path: row D8 |
| L9 | `:app:lintDebug` exits 0 at the start | Not verified: today it fails with 33 errors (U-068 I6); U-072 AC-6 makes it green. I0; row D6 |
| L10 | U-072's refreshed lint baseline has no entry that names the receiver | Not verified: that baseline does not exist yet. Today's 26 entries have none. I0, row D7 |
| L11 | Lint reports a manifest entry without a class as `MissingClass` | Read by the plan review for lint 32.5.3 (severity `ERROR`, not off by default). The version after U-071 is not read; J-1 shows it. No criterion depends on it (row D10) |
| L12 | Gradle runs a task again when its output file was removed | Recalled (documented up-to-date rule). A missing file would show as exit 2 of the tool |

## 2. Design

### 2.1 What is removed

| Item | Why |
|------|-----|
| `receiver/SmsBroadcastReceiver.java` | Never delivered since U-001 (2026-06-02): `exported="false"`, and `RECEIVE_SMS` is never requested at run time (BUG-023) |
| Its `<receiver>` element | Registers the class above |
| Its import and toggle in `App` | L4: without the manifest entry the toggle would end the app at every start |
| `SmsBroadcastReceiverTest.java` (4 tests) | Tests only the deleted class |
| Its name in one `App` comment and one port javadoc sentence | They would name a class that does not exist |

**The manifest entry and the toggle belong together.** If the entry goes and the call stays, `App.onCreate` throws at every
start (L4), and no unit test shows it (L6). Here the compiler prevents it, because the class goes too. This is also why the
change is one commit and is never split, and why IC-3 step 3 starts the app.

### 2.2 What stays, and why

| Item | Reason |
|------|--------|
| `RECEIVE_SMS` (`AndroidManifest.xml:17`) | `compat/SmsReceiver` needs it for `SMS_DELIVER` while the app is the default SMS app during a restore (CR-017 ruling 3; platform rule recalled). No lint check is known to flag an unused permission (recalled; the lint run at I3 shows it), and a store's SMS policy does not apply: the app is not published |
| `compat.SmsReceiver` and its element | Receives messages that arrive during a restore. `SmsDefaultRoleHelper.kt:109` and `:131` enable and disable it, so by L4 a restore would fail without the element. The SMS role also requires it (recalled) |
| `compat.MmsReceiver`, `RECEIVE_MMS` | The same role; not in ruling 56 |
| Content trigger, `BackupTriggerWorker`, `scheduleIncoming()` | The one incoming path (INV-4). It also sees sent messages and calls, which the receiver never did |
| `BootReceiver` and its toggle | Keeps the regular backup registered after a restart (U-076). It works although it is not exported, because the system server sends its broadcast (BUG-023) |
| `BackupBroadcastReceiver`, `PackageReplacedReceiver` | Frozen contract CNTR-MODERNIZATION-005; re-registration after an update |
| `setBroadcastReceiversEnabled` as a method with one statement | The story excludes a rename; its two callers stay unchanged |

### 2.3 Every reference outside `sdlc/`

`git grep -n -E "SmsBroadcastReceiver|SMS_RECEIVED" HEAD -- . ':!sdlc'`: 17 lines.

| File | Lines | What happens |
|------|-------|--------------|
| `app/src/main/AndroidManifest.xml` | `:132`, `:137` | E-1 |
| `App.java` | `:46`, `:255`, `:359` | E-2, E-3, E-4 |
| `scheduler/BackupScheduler.java` | `:32` | E-5 |
| `receiver/SmsBroadcastReceiver.java` | `:44`, `:45`, `:51` | Deleted |
| `receiver/SmsBroadcastReceiverTest.java` | `:19`, `:25`, `:30`, `:47`, `:54`, `:61`, `:68`, `:76` | Deleted |

No hit in `README.md`, `DEVELOPMENT.md`, `BUGS.md`, `CHANGES`, `metadata/`, `.github/`, `app/proguard-rules.pro`, `app/lint.xml`,
`app/lint-baseline.xml` or a resource; there is no `docs/` folder. The class uses no resource. In `sdlc/`, the contract, the
designs and the requirements keep their sentences (AC-11); evidence of earlier stories is history.

### 2.4 The stored enabled state after an update (AC-10)

Every start of an earlier build stored an explicit state for the receiver (`App.java:367-370`), so an updated phone holds a
record for a component that is gone.

| Android | What happens to the record | Label |
|---------|---------------------------|-------|
| 15, 16 | Dropped at the update. When a package is replaced, `InstallPackageHelper.commitPackageSettings` calls `PackageSetting.restoreComponentSettings` for each user. It removes every name from the enabled and disabled lists that the new package does not declare | read (bytecode, AOSP images of Robolectric) |
| 10, 13, 14 | No such method exists. The name stays in the package's lists until the app is uninstalled or a later update runs on 15 or newer | read: absence of the method. The conclusion is derived |
| 7.0, 8.0, 9 | The same. The lists are touched only by the methods that set, copy, read and write them, and no class has a method that drops undeclared names. The refusal of L4 is there too | read, as above |
| 7.1, 8.1, 11, 12 | Expected as their neighbours | not read |

**A left-over name is harmless** (derived): the lists only modify components the package declares; nothing starts a component from
them. **Nothing is cleaned up, and nothing can be:** the only call that could reset the record throws for an undeclared
component (L4). Expected in IC-3 on Android 16: the name is in `enabledComponents:` before and absent after. If it is still
there, that is recorded and is not a failure (AC-10).
Going back to an older APK is safe: its manifest enables the receiver, and its `App` stores the state again.

**New phone, restore, other apps.** `allowBackup` is true, and `backup_descriptor.xml` leaves out only `credentials.xml` and `pinned_certs.xml`, so
settings can move to a new phone. The component state is the package manager's, not one of the app's files, and does not move with them (recalled).
A restored or transferred installation therefore starts without a record for the receiver, and `App` then stores one for `BootReceiver` only. No other
app can hold a working explicit intent to the receiver: it was not exported and required `BROADCAST_SMS`. The app itself builds no intent or
`PendingIntent` for it (2.3).

### 2.5 Coverage of the `receiver` package (AC-8)

The last report gives 39/58 (U-075, `I6-jacoco-packages.txt`). The per-class totals come from the line tables of the four
classes, compiled in scratch: 26 + 10 + 11 + 11 = 58, equal to the report. The covered lines were read from the tests and U-068's
line report, and they add up to 39.

| Class | Covered / total |
|-------|-----------------|
| `SmsBroadcastReceiver` | 21/26 |
| `BackupBroadcastReceiver` | 10/11 |
| `BootReceiver` | 8/10 |
| `PackageReplacedReceiver` | 0/11 |

After the deletion: (39 − 21) / (58 − 26) = **18/32 = 56.25 %**, above 0.50 with two lines to spare. **No test is added (A = 0)**
and `app/build.gradle` is not edited. I0 repeats the calculation from the start's report before the first edit.

`App` is not in the measured classes: the root package has 29 lines in all, fewer than `App.java` alone. So its figure does
not change.

## 2a. Patterns, Anti-Patterns and Sources

Chapters are recalled as commonly given; the books were not opened for this plan.

**Patterns applied**
- **Remove Dead Code** (Fowler, *Refactoring*, 2nd ed., ch. 8). Version control keeps the class; nothing is commented out.
- **Ports and Adapters** (Cockburn). Only a caller of the port goes, so the port and its adapter do not change.
- **Chesterton's fence**: each neighbour that looks unused is checked before it is touched (2.2). `RECEIVE_SMS` looks unused
  in the code and is needed.
- **Negative control** (the idea behind Meszaros' *Saboteur*, *xUnit Test Patterns*, ch. 23). A check for absence passes
  when it reads the wrong file. Each check here is first seen to fail on the old state, and also asserts something that must be present.

**Deliberately not applied**
- **Parallel Change** (expand, migrate, contract; Sato, on Fowler's site). It protects callers during a transition. The
  receiver has no caller and is never delivered, and a half-removed state is dangerous here (2.1).
- **Least privilege** (Saltzer and Schroeder, 1975) speaks for dropping the permission. Ruled out, because a restore needs it.

**Anti-patterns avoided**
- **Lava Flow** (Brown et al., *AntiPatterns*, ch. 5): dead code that stays because nobody is sure. This is the state being ended.
- **Shotgun cleanup** (scope creep in a removal): the stale comment lines next to the edits stay (8.3).

## 3. Exact Changes

`$S` = `app/src/main/java/com/zegoggles/smssync`.

| File | Changed by an earlier story of the sprint? | Start blob (predicted) | Blob after |
|------|---------------------------------------------|------------------------|------------|
| `app/src/main/AndroidManifest.xml` | No: U-074, U-079, U-071 and U-076 forbid or do not list it; U-072 lists it as not touched | `4d7576f65807fd4773452a24689bc241e60e9225` | `c1f18f623687594ded974bed3f499c321c42389b` |
| `$S/App.java` | No (U-076 requires an empty diff). U-072 may edit any site that a new compiler or lint error names | `0d761d17ba2a44d9f76b6cc414fe0de7c249fbcc` | `474f54a6d800c2e814934df3ae3c74e28551c2f6` |
| `$S/scheduler/BackupScheduler.java` | **Yes, U-076:** `:36` and three javadoc blocks below it. `:32-33` survive unchanged at the same lines | `bbb2945f5680ff5cb62c26b649907053cc46913a` | `c804cb4701f9f645036d4d76f0258a7f30cdf861` |
| `$S/receiver/SmsBroadcastReceiver.java` | No | `b67a8dce742d4ecbfd6f6a1752a3b653804bd4c5` | deleted |
| `SmsBroadcastReceiverTest.java` | No | `9015ee141d6cb0625449a572c0d62bddcda99307` | deleted |

If a start blob differs while the text check passes, the blob after is "recorded at the step" (row D3).

**E-1**, `AndroidManifest.xml`. Delete these eight lines and the blank line after them. Old:
```xml
        <receiver android:name=".receiver.SmsBroadcastReceiver"
                  android:enabled="true"
                  android:exported="false"
                  android:permission="android.permission.BROADCAST_SMS">
            <intent-filter>
                <action android:name="android.provider.Telephony.SMS_RECEIVED"/>
            </intent-filter>
        </receiver>

        <receiver android:name=".receiver.BootReceiver"
```
New:
```xml
        <receiver android:name=".receiver.BootReceiver"
```

**E-2**, `App.java`. Old:
```java
import com.zegoggles.smssync.receiver.BootReceiver;
import com.zegoggles.smssync.receiver.SmsBroadcastReceiver;
```
New:
```java
import com.zegoggles.smssync.receiver.BootReceiver;
```

**E-3**, `App.java`. Old:
```java
        // U-017: SmsBroadcastReceiver / BootReceiver enable/disable logic simplified:
```
New:
```java
        // U-017: BootReceiver enable/disable logic simplified:
```

**E-4**, `App.java`. Old:
```java
        enableOrDisableComponent(enabled, SmsBroadcastReceiver.class);
        enableOrDisableComponent(enabled, BootReceiver.class);
```
New:
```java
        enableOrDisableComponent(enabled, BootReceiver.class);
```

**E-5**, `BackupScheduler.java`. Old:
```java
 * All call sites (BackupBroadcastReceiver, BootReceiver, SmsBroadcastReceiver,
```
New:
```java
 * All call sites (BackupBroadcastReceiver, BootReceiver,
```

**Deletions:** `rm app/src/main/java/com/zegoggles/smssync/receiver/SmsBroadcastReceiver.java app/src/test/java/com/zegoggles/smssync/receiver/SmsBroadcastReceiverTest.java`

Numstat: `0 9` manifest, `1 3` `App.java`, `1 1` port, `0 111` class, `0 78` test. The repository holds LF, the working copies are CRLF
(`core.autocrlf=true`); `git hash-object <path>` gives the LF blob either way.

### 3.1 The check tool: `$TL/u077_check.py` (blob `ff8c6fdd591ca2b31495cd1fc441de2173318029`; Write tool, exactly as below, final newline)

It writes no file and prints no message content, address or path of the machine.

```python
"""U-077 checks. Run from the repository root: python -I -X utf8 u077_check.py <mode> ...
  text start|fixed              every anchor of the plan and every mention of the receiver, in the working tree
  inject                        on the fixed tree, in memory: each slip of plan table 4.7 is found by the text check
  merged start|fixed <xml>...   merged manifests (AGP output)
  mergedinject <xml>            on a fixed merged manifest, in memory: each slip is found by the merged check
  packaged start|fixed <txt>... aapt2 'dump xmltree' text of the packaged manifests
  apk start|fixed <apk>...      the receiver's class name in the dex files
  floor start|fixed <xml>       JaCoCo report: line ratio of the receiver package against 0.50
  baseline <xml>                entries of the lint baseline that name the receiver
  pkg before|after <txt>        'dumpsys package com.zegoggles.smssync' (device check)
  log <txt> <pid,pid,...> [after 'MM-DD HH:MM:SS.mmm']   'logcat -v threadtime': the lines of these processes, and any crash of the app (device check)
Exit 0 only when everything matches; 1 on a mismatch; 2 on wrong use or an unreadable file.
No file is ever written. Line endings are normalised before comparing."""
import os
import re
import sys
import xml.etree.ElementTree as ET
import zipfile

J, T = 'app/src/main/java/com/zegoggles/smssync/', 'app/src/test/java/com/zegoggles/smssync/'
MAN, APP, PORT = 'app/src/main/AndroidManifest.xml', J + 'App.java', J + 'scheduler/BackupScheduler.java'
CLS, TST = J + 'receiver/SmsBroadcastReceiver.java', T + 'receiver/SmsBroadcastReceiverTest.java'
NAME, ACTION = 'SmsBroadcastReceiver', 'SMS_RECEIVED'
ELEMENT = '''        <receiver android:name=".receiver.SmsBroadcastReceiver"
                  android:enabled="true"
                  android:exported="false"
                  android:permission="android.permission.BROADCAST_SMS">
            <intent-filter>
                <action android:name="android.provider.Telephony.SMS_RECEIVED"/>
            </intent-filter>
        </receiver>

'''
BOOT = '''        <receiver android:name=".receiver.BootReceiver"
                  android:enabled="true"
                  android:exported="false">
            <intent-filter>
                <action android:name="android.intent.action.BOOT_COMPLETED"/>
            </intent-filter>
        </receiver>
'''
DELIVER = '''        <receiver android:name=".compat.SmsReceiver"
                android:exported="true"
                android:permission="android.permission.BROADCAST_SMS">
            <intent-filter>
                <action android:name="android.provider.Telephony.SMS_DELIVER" />
            </intent-filter>
        </receiver>
'''
PERMISSION = '    <uses-permission android:name="android.permission.RECEIVE_SMS"/>\n'
IMPORT = 'import com.zegoggles.smssync.receiver.SmsBroadcastReceiver;\n'
TOGGLE = '        enableOrDisableComponent(enabled, SmsBroadcastReceiver.class);\n'
HEAD, KEPT = '    private void setBroadcastReceiversEnabled(boolean enabled) {\n', '        enableOrDisableComponent(enabled, BootReceiver.class);\n    }\n'
COMMENT = '        // U-017: %sBootReceiver enable/disable logic simplified:\n'
SITES = ' * All call sites (BackupBroadcastReceiver, BootReceiver,%s\n * SmsBackupService, App) are routed through this port.\n'
# (name, file, text, count at start, count after the change)
ANCHORS = [
    ('E1-element', MAN, ELEMENT + BOOT, 1, 0),
    ('K-permission', MAN, PERMISSION, 1, 1),
    ('K-deliver-receiver', MAN, DELIVER, 1, 1),
    ('K-boot-receiver', MAN, '-->\n\n' + BOOT, 0, 1),
    ('N-receivers', MAN, '<receiver ', 6, 5),
    ('N-permissions', MAN, '<uses-permission ', 20, 20),
    ('E2-import', APP, IMPORT, 1, 0),
    ('E3-comment-old', APP, COMMENT % 'SmsBroadcastReceiver / ', 1, 0),
    ('E3-comment-new', APP, COMMENT % '', 0, 1),
    ('E4-toggle', APP, HEAD + TOGGLE + KEPT, 1, 0),
    ('K-boot-toggle', APP, HEAD + KEPT, 0, 1),
    ('N-toggles', APP, 'enableOrDisableComponent(enabled, ', 2, 1),
    ('K-callers', APP, 'setBroadcastReceiversEnabled(preferences.isAutoBackupEnabled());\n', 2, 2),
    ('E5-sites-old', PORT, SITES % ' SmsBroadcastReceiver,', 1, 0),
    ('E5-sites-new', PORT, SITES % '', 0, 1),
]
# lines that mention the receiver or its broadcast, per file, at start (none after the change)
MENTIONS = {MAN: 2, APP: 3, PORT: 1, CLS: 3, TST: 8}
MENTION = re.compile(NAME + '|' + ACTION)


def read(path):
    with open(path, encoding='utf-8', newline='') as f:
        return f.read().replace('\r\n', '\n')


def tree():
    """The files searched for mentions; the lint baseline has its own mode."""
    out = {}
    paths = ['README.md', 'app/build.gradle', 'app/proguard-rules.pro', 'app/lint.xml']
    for folder, _, names in os.walk('app/src'):
        paths += [os.path.join(folder, n).replace('\\', '/') for n in names]
    for p in paths:
        try:
            out[p] = read(p)
        except UnicodeDecodeError:
            pass   # an image
    return out


def text(mode, files, out=print):
    fixed, bad = mode == 'fixed', []

    def row(name, found, want, where):
        out(f"{'ok ' if found == want else 'BAD'} {name} found={found} expected={want} {where}")
        if found != want:
            bad.append(name)
    for name, path, needle, *counts in ANCHORS:
        row(name, files.get(path, '').count(needle), counts[fixed], path)
    row('D1-class', CLS in files, not fixed, CLS)
    row('D2-test', TST in files, not fixed, TST)
    found = {p: n for p, t in files.items() if (n := sum(1 for line in t.split('\n') if MENTION.search(line)))}
    want = {} if fixed else MENTIONS
    for p in sorted(set(found) | set(want)):
        row('MENTION', found.get(p, 0), want.get(p, 0), p)
    out(f'RESULT mode={mode} files={len(files)} mismatches={len(bad)}')
    return set(bad)


def inject():
    files, ok = tree(), True
    if text('fixed', files, lambda s: None):
        print('RESULT inject: the tree is not the fixed one')
        return False

    def edit(path, old, new):
        assert files[path].count(old) == 1, (path, old)
        return {**files, path: files[path].replace(old, new)}
    slips = [
        ('S-1 manifest entry back', edit(MAN, BOOT, ELEMENT + BOOT), {'K-boot-receiver', 'E1-element', 'N-receivers', 'MENTION'}),
        ('S-2 toggle left behind', edit(APP, HEAD, HEAD + TOGGLE), {'E4-toggle', 'K-boot-toggle', 'N-toggles', 'MENTION'}),
        ('S-3 import left behind', edit(APP, 'import com.zegoggles.smssync.scheduler.BackupScheduler;\n',
                                       IMPORT + 'import com.zegoggles.smssync.scheduler.BackupScheduler;\n'), {'E2-import', 'MENTION'}),
        ('S-4 class left behind', {**files, CLS: 'public class SmsBroadcastReceiver {}\n'}, {'D1-class', 'MENTION'}),
        ('S-5 test left behind', {**files, TST: 'public class SmsBroadcastReceiverTest {}\n'}, {'D2-test', 'MENTION'}),
        ('S-6 permission removed', edit(MAN, PERMISSION, ''), {'K-permission', 'N-permissions'}),
        ('S-7 default-SMS receiver removed', edit(MAN, DELIVER, ''), {'K-deliver-receiver', 'N-receivers'}),
        ('S-8 boot toggle removed too', edit(APP, HEAD + KEPT, HEAD + '    }\n'), {'K-boot-toggle', 'N-toggles'}),
        ('S-9 boot receiver removed instead', edit(MAN, BOOT, ''), {'K-boot-receiver', 'N-receivers'}),
        ('S-10 name left in the javadoc', edit(PORT, SITES % '', SITES % ' SmsBroadcastReceiver,'), {'E5-sites-old', 'E5-sites-new', 'MENTION'}),
    ]
    for name, changed, want in slips:
        got = text('fixed', changed, lambda s: None)
        ok &= got == want
        print(f"{'ok ' if got == want else 'BAD'} {name}: found by {', '.join(sorted(got)) or 'nothing'}")
    print(f"RESULT inject slips={len(slips)} {'all found as expected' if ok else 'DOES NOT MATCH'}")
    return ok


A = '{http://schemas.android.com/apk/res/android}'
R = 'com.zegoggles.smssync.'
KEEP = {   # receiver: (action, exported, permission)
    R + 'receiver.BootReceiver': ('android.intent.action.BOOT_COMPLETED', 'false', None),
    R + 'receiver.PackageReplacedReceiver': ('android.intent.action.MY_PACKAGE_REPLACED', 'false', None),
    R + 'receiver.BackupBroadcastReceiver': (R + 'BACKUP', 'true', None),
    R + 'compat.SmsReceiver': ('android.provider.Telephony.SMS_DELIVER', 'true', 'android.permission.BROADCAST_SMS'),
    R + 'compat.MmsReceiver': ('android.provider.Telephony.WAP_PUSH_DELIVER', 'true', 'android.permission.BROADCAST_WAP_PUSH'),
}


def merged(mode, xml, label, out=print):
    n, bad = 0 if mode == 'fixed' else 1, []

    def row(name, found, want):
        out(f"{'ok ' if found == want else 'BAD'} {label} {name} found={found} expected={want}")
        if found != want:
            bad.append(name)
    root = ET.fromstring(xml)
    lines = xml.split('\n')
    row('lines-with-the-class', sum(NAME in x for x in lines), n)
    row('lines-with-SMS_RECEIVED', sum('android.provider.Telephony.' + ACTION in x for x in lines), n)
    row('RECEIVE_SMS', sum(p.get(A + 'name') == 'android.permission.RECEIVE_SMS' for p in root.iter('uses-permission')), 1)
    receivers = {}
    for r in root.iter('receiver'):
        receivers.setdefault(r.get(A + 'name'), []).append(r)
    own = [k for k in receivers if k.startswith(R)]
    row('receivers-of-the-app', len(own), len(KEEP) + n)
    for k, want in KEEP.items():
        got = [(','.join(a.get(A + 'name') for a in r.iter('action')), r.get(A + 'exported'), r.get(A + 'permission')) for r in receivers.get(k, [])]
        row(k[len(R):], got, [want])
    out(f'RESULT mode={mode} {label} mismatches={len(bad)}')
    return set(bad)


def mergedinject(path):
    xml, ok = read(path), True
    if merged('fixed', xml, 'x', lambda s: None):
        print('RESULT mergedinject: not a fixed manifest')
        return False
    entry = f'<receiver android:name="{R}receiver.{NAME}"><intent-filter><action android:name="android.provider.Telephony.{ACTION}"/></intent-filter></receiver>'
    slips = [
        ('S-1 manifest entry back', xml.replace('</application>', entry + '\n</application>'), {'lines-with-the-class', 'lines-with-SMS_RECEIVED', 'receivers-of-the-app'}),
        ('S-6 permission removed', re.sub(r'<uses-permission android:name="android\.permission\.RECEIVE_SMS" ?/>', '', xml), {'RECEIVE_SMS'}),
        ('S-7 default-SMS action changed', xml.replace('Telephony.SMS_DELIVER"', 'Telephony.SMS_OTHER"'), {'compat.SmsReceiver'}),
        ('S-9 boot receiver renamed', xml.replace(R + 'receiver.BootReceiver"', R + 'receiver.OtherReceiver"'), {'receiver.BootReceiver'}),
    ]
    for name, changed, want in slips:
        got = merged('fixed', changed, 'x', lambda s: None)
        ok &= got == want
        print(f"{'ok ' if got == want else 'BAD'} {name}: found by {', '.join(sorted(got)) or 'nothing'}")
    print(f"RESULT mergedinject slips={len(slips)} {'all found as expected' if ok else 'DOES NOT MATCH'}")
    return ok


def packaged(mode, path):
    n, ok, lines = 0 if mode == 'fixed' else 1, True, read(path).split('\n')
    names = [m.group(1) for x in lines if (m := re.search(r':name\(0x01010003\)="([^"]+)"', x))]
    checks = [(NAME, sum(NAME in x for x in lines), n), (ACTION, names.count('android.provider.Telephony.' + ACTION), n),
              ('RECEIVE_SMS', names.count('android.permission.RECEIVE_SMS'), 1),
              ('SMS_DELIVER', names.count('android.provider.Telephony.SMS_DELIVER'), 1)] + [(k[len(R):], names.count(k), 1) for k in KEEP]
    for name, found, want in checks:
        ok &= found == want
        print(f"{'ok ' if found == want else 'BAD'} {os.path.basename(path)} {name} found={found} expected={want}")
    return ok


def apk(mode, path):
    z = zipfile.ZipFile(path)
    dex = [z.read(i) for i in z.namelist() if re.fullmatch(r'classes\d*\.dex', i)]
    has = lambda c: any(f'L{R.replace(".", "/")}{c};'.encode() in d for d in dex)
    gone, boot = has('receiver/' + NAME), has('receiver/BootReceiver')
    ok = gone == (mode == 'start') and boot
    print(f"{'ok ' if ok else 'BAD'} {os.path.basename(path)} dex={len(dex)} {NAME}={gone} expected={mode == 'start'} BootReceiver={boot} expected=True")
    return ok


def floor(mode, path):
    p = next((p for p in ET.parse(path).getroot().iter('package') if p.get('name') == 'com/zegoggles/smssync/receiver'), None)

    def line(el):
        c = next((c for c in el.findall('counter') if c.get('type') == 'LINE'), None)
        return (int(c.get('covered')), int(c.get('covered')) + int(c.get('missed'))) if c is not None else (0, 0)
    rows = {c.get('name').rsplit('/', 1)[1]: line(c) for c in p.findall('class')}
    for name, (cov, tot) in sorted(rows.items()):
        print(f'CLASS {name} {cov}/{tot}')
    (cov, tot), (c1, t1) = line(p), rows.get(NAME, (0, 0))
    print(f'PACKAGE receiver {cov}/{tot} = {cov / tot:.4f}')
    if mode == 'start':
        print(f'EXPECTED after the deletion ({cov} - {c1}) / ({tot} - {t1}) = {cov - c1}/{tot - t1} = {(cov - c1) / (tot - t1):.4f}')
    cov, tot = cov - c1, tot - t1
    ok = 2 * cov >= tot and (NAME in rows) == (mode == 'start')
    print(f"RESULT mode={mode} floor=0.50 {'met' if 2 * cov >= tot else 'NOT MET'} spare-lines={cov - (tot + 1) // 2} class-present={NAME in rows}")
    return ok


def baseline(path):
    root = ET.parse(path).getroot()
    hits = [i for i in root.iter('issue') if NAME in ' '.join(list(i.attrib.values()) + [l.get('file') or '' for l in i.iter('location')])]
    for i in hits:
        print(f"ENTRY {i.get('id')} {[l.get('file') for l in i.iter('location')]}")
    print(f'RESULT entries={sum(1 for _ in root.iter("issue"))} naming-the-receiver={len(hits)}')
    return not hits


def pkg(mode, path):
    lines, section, listing, resolver, state = read(path).split('\n'), '', None, {}, {'enabled': set(), 'disabled': set()}
    grants, known = [], False
    for x in lines:
        if x and not x[0].isspace():
            section = x
        known |= 'Package [com.zegoggles.smssync]' in x
        indent = len(x) - len(x.lstrip())
        if m := re.fullmatch(r'\s+(enabled|disabled)Components:\s*', x):
            listing = (m.group(1), indent)
            continue
        if listing and x.strip() and indent > listing[1]:
            state[listing[0]].add(x.strip())
            continue
        listing = None
        if section.startswith('Receiver Resolver Table'):
            for c in ('receiver.' + NAME, 'receiver.BootReceiver', 'compat.SmsReceiver'):
                if f'com.zegoggles.smssync/.{c} ' in x + ' ' or f'com.zegoggles.smssync/{R}{c} ' in x + ' ':
                    resolver[c] = resolver.get(c, 0) + 1
        if m := re.search(r'android\.permission\.RECEIVE_SMS: granted=(\w+)', x):
            grants.append(m.group(1))
    print(f"package-found={known} resolver={resolver}")
    print(f"persisted-state {NAME}: enabled-list={R + 'receiver.' + NAME in state['enabled']} disabled-list={R + 'receiver.' + NAME in state['disabled']}")
    print(f"persisted-state BootReceiver: enabled-list={R + 'receiver.BootReceiver' in state['enabled']} disabled-list={R + 'receiver.BootReceiver' in state['disabled']}")
    print(f'RECEIVE_SMS granted={grants}')
    ok = known and resolver.get('receiver.BootReceiver', 0) > 0 and (resolver.get('receiver.' + NAME, 0) > 0) == (mode == 'before')
    print(f"RESULT mode={mode} {'as expected' if ok else 'DOES NOT MATCH'}")
    return ok


def log(path, pids, after=''):
    pids, form = {p for p in pids.split(',') if p.isdigit()}, re.compile(r'^(\d\d-\d\d \d\d:\d\d:\d\d\.\d{3})\s+(\d+)\s+\d+\s+[VDIWEF]\s+(.*?)\s*: (.*)$')
    hits = [m for x in read(path).split('\n') if (m := form.match(x)) and m.group(1) >= after]
    rows = [(m.group(3), m.group(4)) for m in hits if m.group(2) in pids]
    app = [t for tag, t in rows if tag == 'SMSBackup+']
    every = [t for _, t in rows]
    bad = {
        # by the process name Android writes under FATAL EXCEPTION, whatever ids were passed
        'crash-by-name': sum(re.match(r'Process: com\.zegoggles\.smssync, PID: \d+', m.group(4)) is not None for m in hits),
        'fatal': sum('FATAL EXCEPTION' in t for t in every),
        'unable-to-instantiate': sum('Unable to instantiate receiver' in t for t in every),
        'class-not-found': sum(NAME in t and ('ClassNotFoundException' in t or 'ComponentInfo' in t) for t in every),
        'component-does-not-exist': sum('Component class' in t and 'does not exist' in t for t in every),
        'toggle-of-the-receiver': sum(t.startswith('enableOrDisableComponent(') and NAME in t for t in app),
    }
    seen = {
        'toggle-boot': sum(re.fullmatch(r'enableOrDisableComponent\((true|false), BootReceiver\)', t) is not None for t in app),
        'bootup': app.count('bootup'),
        'trigger': sum(t.startswith('BackupTriggerWorker.doWork: content-URI trigger fired') for t in app),
        'enqueued-incoming': sum(t.startswith('WorkManagerScheduler.scheduleIncoming: enqueued INCOMING') for t in app),
    }
    print(f'app-lines={len(app)} ' + ' '.join(f'{k}={v}' for k, v in {**bad, **seen}.items()))
    ok = bool(app) and not any(bad.values())
    print(f"RESULT {'clean' if ok else 'NOT CLEAN' if app else 'no line of the app: the log or the process ids are wrong'}")
    return ok


def main(a):
    state = {'start', 'fixed'}
    if len(a) == 2 and a[0] == 'text' and a[1] in state:
        return not text(a[1], tree())
    if a == ['inject']:
        return inject()
    if len(a) == 2 and a[0] == 'mergedinject':
        return mergedinject(a[1])
    if len(a) == 2 and a[0] == 'baseline':
        return baseline(a[1])
    if len(a) == 3 and a[0] == 'floor' and a[1] in state:
        return floor(a[1], a[2])
    if len(a) == 3 and a[0] == 'pkg' and a[1] in ('before', 'after'):
        return pkg(a[1], a[2])
    if len(a) in (3, 4) and a[0] == 'log':
        return log(*a[1:])
    if len(a) >= 3 and a[0] in ('merged', 'packaged', 'apk') and a[1] in state:
        run = {'merged': lambda p: not merged(a[1], read(p), os.path.basename(p)), 'packaged': lambda p: packaged(a[1], p), 'apk': lambda p: apk(a[1], p)}[a[0]]
        return all([run(p) for p in a[2:]])
    print(__doc__)
    return None


if __name__ == '__main__':
    try:
        result = main(sys.argv[1:])
    except (OSError, ET.ParseError, zipfile.BadZipFile, AttributeError, ZeroDivisionError) as e:
        print(f'UNREADABLE {type(e).__name__}')
        result = None
    sys.exit(2 if result is None else 0 if result else 1)
```

## 4. Steps

### 4.0 Conventions

```bash
unset MSYS_NO_PATHCONV          # from the repository root, in every call
W=sdlc/artifacts/build/sprints/sprint-025/U-077; E=$W/evidence; TL=$E/tools
T=sdlc/artifacts/build/sprints/sprint-020/U-063/evidence/tools          # read-only: sanitize.py, junit_totals.py, jacoco_pkgs.py
T68=sdlc/artifacts/build/sprints/sprint-024/U-068/evidence/tools        # read-only: sdk_dir.py, lint_ids.py
S=app/src/main/java/com/zegoggles/smssync; MAN=app/src/main/AndroidManifest.xml; APP=$S/App.java; PORT=$S/scheduler/BackupScheduler.java
CLS=$S/receiver/SmsBroadcastReceiver.java; TST=app/src/test/java/com/zegoggles/smssync/receiver/SmsBroadcastReceiverTest.java
R=app/build/test-results/testDebugUnitTest; JX=app/build/reports/jacoco/jacocoTestReport/jacocoTestReport.xml; LX=app/build/reports/lint-results-debug.xml
MMD=app/build/intermediates/merged_manifests/debug/processDebugManifest/AndroidManifest.xml
MMR=app/build/intermediates/merged_manifests/release/processReleaseManifest/AndroidManifest.xml
DAPK=app/build/outputs/apk/debug/app-debug.apk; RAPK=app/build/outputs/apk/release/app-release-unsigned.apk
CK="python -I -X utf8 $TL/u077_check.py"; PLAN_HEAD=818ebb0661bce82605a56fd41f71bd84b9fff456
WORK=<a u077-work folder in your own session scratch folder>  # raw logs, copies; never named in a repository file
START=<the commit recorded in I0>
```
Shell state does not persist; each call sets what it needs.

- **OLD** (before each gate; its own call, with literal paths, because a removal through a variable is unsafe when the variable is empty):
  `rm -rf app/build/test-results/testDebugUnitTest; rm -f app/build/reports/jacoco/jacocoTestReport/jacocoTestReport.xml app/build/intermediates/merged_manifests/debug/processDebugManifest/AndroidManifest.xml app/build/intermediates/merged_manifests/release/processReleaseManifest/AndroidManifest.xml app/build/outputs/apk/debug/app-debug.apk app/build/outputs/apk/release/app-release-unsigned.apk`
- **GATE(name)** (I0 and I3), after OLD:
  `./gradlew --console=plain :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification :app:assembleRelease :app:jacocoTestReport > $WORK/logs/<name>.log 2>&1; echo "exit=$?" >> $WORK/logs/<name>.log`
- **LINT(name)** (I0 and I3):
  `rm -f app/build/reports/lint-results-debug.xml`, then
  `./gradlew --console=plain :app:lintDebug > $WORK/logs/<name>.log 2>&1; echo "exit=$?" >> $WORK/logs/<name>.log`
- U-071's plan changes versions only: these tasks and this gate line stay. Tool timeout 600000 ms, foreground, one Gradle at
  a time. If the harness moves a run to the background, wait for its notice, never poll, start nothing else. A log whose
  last line is not `exit=<n>` is a cut-off run (row D9).
- **SAN(in, out)**: `python -I -X utf8 $T/sanitize.py <in> <out>`; for gate logs add
  `--grep '^(BUILD |FAILURE|> Task :app:(assemble|test|jacoco|lintVital|compile)|exit=)|tests completed|FAILED$|^e: |error:'`;
  for lint logs `--grep '^(BUILD |FAILURE|exit=)|Lint found|listed in the baseline file|First failure'`.
  It must print `written <n> lines`. After `REFUSED` it wrote nothing: an existing output file is then an old one (row D13).
- **EV(k, state)** after a gate; state is `start` at I0 and `fixed` at I3. Every file is written with `>`,
  which empties it first, so a tool that fails leaves nothing old to be read:
```bash
AAPT2="$(python -I -X utf8 $T68/sdk_dir.py)/build-tools/36.0.0/aapt2"
python -I -X utf8 $T/junit_totals.py $R > $E/I<k>-junit-totals.txt; echo "totals-exit=$?"
python -I -X utf8 $T/jacoco_pkgs.py $JX > $E/I<k>-jacoco-packages.txt; echo "packages-exit=$?"
$CK floor <state> $JX > $E/I<k>-floor.txt; echo "floor-exit=$?"
cat $MMD > $E/I<k>-merged-debug.xml; cat $MMR > $E/I<k>-merged-release.xml
"$AAPT2" dump xmltree --file AndroidManifest.xml $DAPK > $E/I<k>-packaged-debug.txt; echo "aapt2-debug-exit=$?"
"$AAPT2" dump xmltree --file AndroidManifest.xml $RAPK > $E/I<k>-packaged-release.txt; echo "aapt2-release-exit=$?"
{ $CK merged <state> $E/I<k>-merged-debug.xml $E/I<k>-merged-release.xml; echo "merged-exit=$?"
  $CK packaged <state> $E/I<k>-packaged-debug.txt $E/I<k>-packaged-release.txt; echo "packaged-exit=$?"
  $CK apk <state> $DAPK $RAPK; echo "apk-exit=$?"
  for v in debug release; do echo "$v class=$(grep -c SmsBroadcastReceiver $E/I<k>-merged-$v.xml) action=$(grep -c 'android\.provider\.Telephony\.SMS_RECEIVED' $E/I<k>-merged-$v.xml) permission=$(grep -c '<uses-permission android:name="android.permission.RECEIVE_SMS"' $E/I<k>-merged-$v.xml)"; done
} > $E/I<k>-manifests.txt; grep -E '^RESULT|^BAD|exit=|class=' $E/I<k>-manifests.txt
```
- Timestamps: `date -u +%Y-%m-%dT%H:%M:%SZ` at that moment.

### I0 — Start state and baseline (no tracked file changes)

1. Create `$WORK/logs`, `$WORK/pristine`, `$TL`. Write the tool; `git hash-object $TL/u077_check.py` equals its blob (row D4).
2. Into `$WORK/logs/I0-start.log`, then SAN to `$E/I0-start.txt`:
```bash
date -u +%Y-%m-%dT%H:%M:%SZ; git rev-parse HEAD; git merge-base --is-ancestor $PLAN_HEAD HEAD; echo "plan-head-ancestor-exit=$?"
git log --oneline $PLAN_HEAD..HEAD -- app build.gradle settings.gradle gradle gradle.properties k9mail-vendored
grep -n '^status' sdlc/artifacts/build/sprints/sprint-024/U-080-*.md sdlc/artifacts/build/sprints/sprint-025/U-0{74,79,71,72,76}-*.md
git status --porcelain --untracked-files=all -- app k9mail-vendored build.gradle settings.gradle gradle gradle.properties gradlew gradlew.bat; echo "porcelain-end"
git rev-parse HEAD:$MAN HEAD:$APP HEAD:$PORT HEAD:$CLS HEAD:$TST
$CK text start; echo "text-start-exit=$?"
$CK text fixed > $WORK/logs/I0-text-fixed.txt; echo "text-fixed-exit=$?"; tail -n 1 $WORK/logs/I0-text-fixed.txt
$CK baseline app/lint-baseline.xml; echo "baseline-exit=$?"
git grep -n -E "SmsBroadcastReceiver|SMS_RECEIVED" HEAD -- . ':!sdlc'; echo "references-end"
git grep -n -E "registerReceiver|ComponentName" HEAD -- app/src/main/java; echo "registrations-end"
git grep -n "scheduleIncoming()" HEAD -- app/src/main; echo "incoming-end"
git grep -c "<receiver" HEAD -- $MAN; git grep -c "uses-permission" HEAD -- $MAN
git grep -h "@Test" HEAD -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"
git show HEAD:$TST | grep -c "@Test"
grep -n -A6 -F "smssync.receiver*" app/build.gradle
./gradlew --status
```
   Expected: ancestor 0; the six stories `done`; nothing before `porcelain-end`; the five start blobs of section 3;
   **`text-start-exit=0`, `RESULT mode=start … mismatches=0`**; the failing-first reading of the source check:
   `text-fixed-exit=1`, `mismatches=18`; `naming-the-receiver=0`, `baseline-exit=0`; 17 reference lines; six registration
   lines, all `ComponentName` (`App.java` 2, `compat/SmsReceiver.java` 3, the class's unused import 1), none
   `registerReceiver` (another number is accounted for line by line); `scheduleIncoming()` in the port, the adapter, the class, and `BackupTriggerWorker.kt` (one call, two comments);
   `6`; `20`; the count, recorded as `C0` with the commit id; `4` (= R); `minimum = 0.50`; no daemon `BUSY` (`IDLE` is
   normal). Record `START=$(git rev-parse HEAD)`. Rows D1 to D3, D5, D7.
3. GATE(`I0-gate`); SAN to `$E/I0-gate.txt`; EV(0, `start`). Expected `exit=0`; `failures=0 errors=0`; `tests=T0`, `skipped=S0`, `S0`
   at most 2; every exit of EV 0; per variant `class=1 action=1 permission=1`.
   **AC-8, before the first edit:** `I0-floor.txt` says `EXPECTED after the deletion … = 18/32 = 0.5625` and `RESULT … met spare-lines=2`.
   Copied into the log. Rows D5, D8.
4. **Failing first for the build output:** `$CK merged fixed $E/I0-merged-debug.xml $E/I0-merged-release.xml > $E/I0-merged-fixed.txt; echo "exit=$?"`
   → `exit=1`, three `BAD` lines per variant (the class, the action, the number of receivers).
5. `cp $DAPK $WORK/start-app-debug.apk; sha256sum $WORK/start-app-debug.apk | cut -c1-64` → `START_APK_SHA` (for IC-3 step 1).
6. LINT(`I0-lint`); SAN to `$E/I0-lint.txt`; `python -I -X utf8 $T68/lint_ids.py $LX > $WORK/logs/I0-lint-ids.txt`, SAN to
   `$E/I0-lint-ids.txt`. Expected `exit=0` (row D6).
7. Start `$W/implementation-log.md`: `START`, `C0`, R = 4, `T0`, `S0`, the AC-8 calculation, the AC-10 statement (2.4), `START_APK_SHA`.

### I1 — The removal

1. First the `rm` line of section 3 (literal paths). If the session refuses it, nothing has been edited: stop and report; the orchestrator decides, and
   no other tool is used to get around it. Then E-1 to E-5 with the Edit tool. No Gradle in between: the tree does not compile until all are done.
2. Into `$WORK/logs/I1-checks.log`, SAN to `$E/I1-checks.txt`:
```bash
$CK text fixed; echo "text-exit=$?"
$CK inject; echo "inject-exit=$?"
git hash-object $MAN $APP $PORT
git diff --no-renames --numstat $START -- app
git diff -U0 $START -- $MAN $APP $PORT | grep -E '^(@@|[-+][^-+])'
git status --porcelain --untracked-files=all -- app
```
   Expected: `mismatches=0`, `text-exit=0`; ten slips "found", `inject-exit=0`; the three blobs after; the numstat of section 3; one hunk in the
   manifest, three in `App.java`, one in the port; three ` M` and two ` D` lines. Row D4.
3. Only under row D7: the baseline entries.
4. `cp $MAN $WORK/pristine/AndroidManifest.xml; sha256sum $MAN > $WORK/pristine.sha256; HW=$(git hash-object -w $MAN); echo "HW=$HW"`.

### I2 — Injection J-1: the manifest entry comes back without its class

This shows what guards the repository after the story: lint, which CI runs, not only this story's tool.
Write into `$E/mutation-log.md` **before** the edit: `### J-1 APPLYING <time>`, `HW`, the SHA-256, and the recovery note:
"No `restored` line below: nothing else runs until `cp $WORK/pristine/AndroidManifest.xml $MAN`, or, if that copy is lost,
`git cat-file --filters --path=$MAN <HW> > $MAN`. Never `git checkout` or `git restore`: they would bring the receiver back."

1. Edit `$MAN`: E-1 backwards (old and new exchanged). `git hash-object $MAN` equals the **start** blob.
2. `rm -f app/build/intermediates/merged_manifests/debug/processDebugManifest/AndroidManifest.xml app/build/reports/lint-results-debug.xml`, then:
   ```bash
   ./gradlew --console=plain --continue :app:processDebugManifest :app:lintDebug > $WORK/logs/J-1.log 2>&1; echo "exit=$?" >> $WORK/logs/J-1.log
   tail -n 1 $WORK/logs/J-1.log
   cat $MMD > $WORK/J-1-merged-debug.xml; $CK merged fixed $WORK/J-1-merged-debug.xml > $WORK/logs/J-1-merged.txt; echo "merged-exit=$?"
   grep -A3 'id="MissingClass"' $LX > $WORK/logs/J-1-lint.txt; grep -c SmsBroadcastReceiver $WORK/logs/J-1-lint.txt
   ```
   Expected: `exit=1` (lint); `merged-exit=1` with the three `BAD` lines of I0 step 4; a `MissingClass` issue that names the receiver (`1` or more).
3. Restore at once, whatever the result: `cp $WORK/pristine/AndroidManifest.xml $MAN; sha256sum -c --quiet $WORK/pristine.sha256; echo "sha-exit=$?"; $CK text fixed | tail -n 1`
   → `sha-exit=0`, `mismatches=0`. Then the line `restored: <time> sha-exit=0` and the results in the mutation log; SAN the two small files to
   `$E/J-1-merged.txt` and `$E/J-1-lint.txt`. Row D10.

### I3 — End

1. `grep -c '^### J-1 APPLYING' $E/mutation-log.md` and `grep -c '^restored: ' $E/mutation-log.md` → `1`, `1`.
2. GATE(`I3-gate`); SAN to `$E/I3-gate.txt`; EV(3, `fixed`). Expected `exit=0`; `tests=T0 − 4`, 0 failures, skipped not above `S0`; every
   exit of EV 0; `I3-floor.txt`: `PACKAGE receiver 18/32`, `met`, `class-present=False`; per variant `class=0 action=0 permission=1`.
   `$CK mergedinject $E/I3-merged-debug.xml >> $E/I3-manifests.txt; echo "exit=$?"` → `0`, four slips found. Rows D5, D8.
3. `git -c core.autocrlf=false diff --no-index --numstat -- $E/I0-merged-debug.xml $E/I3-merged-debug.xml`, and the same for release → `0 9` each:
   the merged manifests lose the element and nothing else. Row D8.
4. LINT(`I3-lint`), evidence as at I0 (`I3-…`). Expected `exit=0` and the "listed in the baseline file but not found" number of I0, if
   I0 had one. Row D7.
5. Final checks into `$WORK/logs/I3-final.log`, SAN to `$E/I3-final-checks.txt`:
```bash
$CK text fixed; echo "text-exit=$?"
sha256sum -c --quiet $WORK/pristine.sha256; echo "sha-exit=$?"
git hash-object $MAN $APP $PORT
git status --porcelain --untracked-files=all -- app build.gradle settings.gradle gradle gradle.properties k9mail-vendored; echo "porcelain-end"
command ls -1 $S/receiver
git diff --no-renames --diff-filter=D --name-only $START -- app
git diff --name-only $START -- app/src/main; echo "main-end"
git diff --name-only $START -- app/src/test; echo "test-end"
git diff --stat $START -- $S/compat $S/receiver/BootReceiver.java $S/receiver/BackupBroadcastReceiver.java $S/receiver/PackageReplacedReceiver.java $S/scheduler/WorkManagerScheduler.kt $S/worker $S/activity/SmsDefaultRoleHelper.kt app/src/main/res app/proguard-rules.pro app/lint.xml app/build.gradle gradle settings.gradle build.gradle k9mail-vendored; echo "must-be-empty-end"
git diff --numstat $START -- app/lint-baseline.xml; echo "baseline-end"
git diff --name-only $START -- sdlc/artifacts/design sdlc/artifacts/requirements sdlc/artifacts/build/change-records; echo "documents-end"
git log --oneline $START..HEAD -- app k9mail-vendored build.gradle settings.gradle gradle; echo "commits-end"
git grep --untracked -n -E "SmsBroadcastReceiver|SMS_RECEIVED" -- app README.md; echo "references-exit=$?"
git grep --untracked -n -E "registerReceiver|ComponentName" -- app/src/main/java; echo "registrations-end"
git grep --untracked -n "scheduleIncoming()" -- app/src/main; echo "incoming-end"
git grep --untracked -h "@Test" -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"
sha256sum $DAPK | cut -c1-64
```
   Expected: `mismatches=0`; `sha-exit=0`; the blobs after; three ` M`, two ` D`; three receiver files; the two deleted paths; four main paths; one test
   path; nothing before `must-be-empty-end`, `baseline-end` (or only deletions, row D7), `documents-end` and `commits-end`; `references-exit=1`; five `ComponentName`
   lines (`App.java` 2, `compat/SmsReceiver.java` 3); `scheduleIncoming()` as at I0 without the class; `C0 − 4`; `END_APK_SHA`. Row D8.
6. Finish the log: the count record of section 5; AC-10; J-1; the two APK hashes and where the start APK is ("the developer's session scratch folder").
7. Hygiene scan, last: `grep -rnE '[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+\.[A-Za-z]{2,}|Users[/\\]|AppData' $W/implementation-log.md $E; echo "scan-exit=$?"` → `scan-exit=1`.

### 4.7 What finds which slip

| Slip | Found by |
|------|----------|
| S-1 The manifest entry comes back or is left | `text`, `merged`, `packaged`; **for good: lint `MissingClass`** while the class is gone (J-1) |
| S-2, S-3 The toggle or import is left | `text`; **for good: the compiler**, since the class is gone. If the class is back too: `text`, AC-1 |
| S-4, S-5 The class or its test is left | `text`, `apk`, AC-1 |
| S-6 `RECEIVE_SMS` removed | `text`, `merged`, `packaged` |
| S-7 The default-SMS receiver removed or changed | `text`, `merged`, `packaged` |
| S-8 The toggle of `BootReceiver` removed too | `text`; IC-3 step 3 (its log line) |
| S-9 The wrong element removed | `text`, `merged`, `packaged` |
| S-10 The name left in the javadoc | `text` |

After the change two classes are passed to `setComponentEnabledSetting`: `BootReceiver` and `compat.SmsReceiver`. `merged` and `packaged` require both,
so no toggle names an undeclared component.

`inject` applies all ten to the source texts in memory, `mergedinject` four to the merged manifest. No file is changed.

## 5. Tests and Counts

REQ-MODERNIZATION-015 AC-13, as amended by CR-016: "At the end of the story the same command, run with the story's last commit in
place of `HEAD`, gives a count equal to that start count, plus the tests added, minus only the tests deleted under AC-7; each added
and each deleted test is listed by name." "AC-7" there is that requirement's own minSdk clean-up. CR-016 decision D-1 states the general
rule: "the count at the start of the story, plus tests added, minus deleted tests, each named". AC-13 binds the stories of its own requirement; this
story comes from CR-017 and is bound by its own AC-12, which is the general rule (SC-2).

**Record for the implementation log** (class `com.zegoggles.smssync.receiver.SmsBroadcastReceiverTest`):

| Deleted test | Reason |
|--------------|--------|
| `shouldScheduleIncomingBackupAfterIncomingMessage` | Its subject is deleted (story AC-6; CR-017 item 2; ruling 56). It is no longer INV-4 evidence (DES-MODERNIZATION-005 `:381`); `BackupTriggerWorkerTest` covers the call to `scheduleIncoming()` |
| `shouldNotScheduleIfAutoBackupIsDisabled` | Subject deleted. The rule lives in `scheduleIncoming()` and is tested with the scheduler |
| `shouldNotScheduleIfLoginInformationIsNotSet` | Subject deleted. The condition existed only in the receiver; the trigger path never had it (BUG-023, PO-2: keep as is) |
| `shouldNotScheduleIfFirstBackupHasNotBeenRun` | The same |

Start count `C0`: recorded at I0. End: `C0 − 4 + 0`. Gradle total: `T0 − 4`.
Information only: 845 at `818ebb06`, U-074 +19, U-079 +17, U-071 and U-072 +0, U-076 +32 gives 913 at the start and 909 at the end.

Kept unedited and green in both gates: `BootReceiverTest`, `BackupBroadcastReceiverTest`, `SmsReceiverTest`, `BackupTriggerWorkerTest`, `WorkManagerSchedulerTest`
(`inv4_*`), U-076's test class, `AppTest`, `ExceptionCoverageTest`.

**Gradle runs: 5.** Gate and lint at I0, J-1, gate and lint at I3; plus `./gradlew --status`.

## 6. Criterion-to-Step Map

| Criterion | Met by |
|-----------|--------|
| AC-1 | I1; I3 step 5; section 9 on the commit |
| AC-2 | E-1; I1 step 2 (hunk, numstat, `N-receivers`, `N-permissions`); section 9 |
| AC-3 | E-2 to E-4; I1 step 2 (`1 3`; `K-boot-toggle`, `K-callers`) |
| AC-4 | E-5; I1 step 2 (`1 1`) |
| AC-5 | I3 step 5 (`references-exit=1`) |
| AC-6 | I3 step 5 (`test-end`); section 5 |
| AC-7 | I3 step 5 (`main-end`, `must-be-empty-end`) |
| AC-8 | 2.5; I0 step 3; I3 step 2 |
| AC-9 | EV(0), EV(3); I0 step 4; I3 step 3 |
| AC-10 | 2.4; IC-3 steps 1 and 5 |
| AC-11 | 8.1; I3 step 5 (`documents-end`, `incoming-end`) |
| AC-12 | I0 and I3 gates and lint; section 5 |
| IC-1 | I0 step 2, I3 step 5 (`registrations-end`) |
| IC-2 | I3 step 5 (`incoming-end`); IC-3 step 4 |
| IC-3 | Section 10 (orchestrator) |

## 7. Decision Table

| Row | Observation | What the developer does |
|-----|-------------|-------------------------|
| D1 | A story before this one is not `done`; HEAD is not a descendant of `818ebb06`; an uncommitted change under the checked paths | Stop and report. Never stash or restore someone else's change |
| D2 | `text start` reports a mismatch (also a new mention of the class), or the Edit tool does not find an old text exactly once | **Stop** and report the tool's output: the planner writes a re-anchoring amendment. Nothing is adapted |
| D3 | A start blob differs although `text start` passes | Record it with the commit that changed the file, and continue. The blob after is then recorded, not predicted; text, numstat and hunks still apply. J-1's blob is the recorded start blob |
| D4 | The tool's blob, or a check of I1 step 2, differs | Correct the file until it matches this plan. If the plan's text is the cause, stop |
| D5 | A gate fails; a failure or error; `S0` above 2; other totals; `floor` says `NOT MET` at I0 or I3 | Stop and report the figures. No floor, exclusion or test is changed. If I0's expected ratio is below 0.50, the planner adds the tests AC-8 asks for, as an amendment with their text |
| D6 | LINT at I0 does not exit 0 | Stop and report: U-072's result is not there, and AC-12 cannot be met |
| D7 | `baseline` finds an entry that names the receiver, or I3's lint lists more unmatched entries than I0's | An entry whose `location` is the deleted class or test: delete the whole `<issue>` block with the Edit tool in I1 step 3 (AC-12 allows deletions only), list it, and check that `baseline` then exits 0. Any other case: stop; the planner amends with U-068's scratch procedure |
| D8 | A manifest, APK or final check does not match; a merged manifest is not at L8's path; the merged difference is not `0 9` | Stop and report. For another path: give the path as found |
| D9 | A log without `exit=`; a killed process; a missing tool | If J-1 is open, restore it first. Then stop and report. No rerun on a guess |
| D10 | J-1: lint exits 0, or no `MissingClass` names the receiver | Restore first. If `lint-results-debug.xml` does not exist, lint did not finish: row D9. If it exists, record "lint does not guard this" and continue: the criteria rest on the `merged` check. If `merged-exit` is 0: **stop**, the check proves nothing |
| D11 | Gradle downloads a dependency | Not a stop if verification accepts it. A verification failure is always a stop (ruling 81) |
| D12 | A code or build commit after `START` | Stop and report |
| D13 | The scan finds a line, or `sanitize.py` prints `REFUSED` | Take the named lines out of a copy of the raw file, run `sanitize.py` on the copy, note it in the log, and scan again |

## 8. Contracts, Risks, Scope Concerns

### 8.1 Contract and design (AC-11)

`CNTR-MODERNIZATION-004` is `approved` at v4. The removal carries out K-2 and changes no port signature. INV-4 is met by the content trigger alone.
The story crosses no new boundary. `CNTR-MODERNIZATION-005` (the `BACKUP` broadcast) is unchanged, and the `merged` check asserts its receiver, export value and action.
True against the code at the end, and not edited: contract `:44`, `:283` and the content-trigger example (C-19; its last lines `:437-438`: "There is no second incoming path (v4)"); DES-MODERNIZATION-005 `:323`, `:381`; DES-MODERNIZATION-014 `:55-59`, `:1339`, `:1423`.

**Close-out edit X-2 (orchestrator).** Its condition is met when the story closes: the story's commit exists, section 9's commands on that
commit give the stated output, and the reviews and QA have passed. K-2's sentence ("are still in the code") is false on the branch from the commit on; the reviews confirm it.
The device check does not decide it, but it belongs to the close. K-1 is gone by then (X-1, U-076), so K-2 is the last item and **the whole
"Code not yet at v4" blockquote goes**, as CR-017 says under its close-out table. **Before deleting it, the orchestrator reads it:** K-1 must be gone,
and nothing may have been added, for example by the v5 record. Otherwise only the K-2 line is deleted.

### 8.2 Risks

| # | Risk | Likelihood / impact | Mitigation |
|---|------|---------------------|------------|
| R1 | Half of the removal lands (entry gone, toggle left): the app stops at every start | Very low / high | One commit; the compiler; `text`; IC-3 step 3 |
| R2 | The wrong receiver or the permission is removed; a restore would lose incoming SMS | Very low / high | Anchors on whole elements; `merged` and `packaged` assert the five remaining receivers and the permission |
| R3 | A check passes because it reads an old or wrong file | Low / medium | Gradle's outputs are removed before each run, evidence is written with `>`; every check also asserts something present; it is seen to fail first |
| R4 | U-072 edits `App.java` or adds baseline entries for the class | Low / low | D2, D3, D7 |
| R5 | The coverage of the package changes with AGP 9.5.2 or JaCoCo 0.8.16 | Low / medium | Measured at I0 before the first edit; two spare lines; D5 |
| R6 | Two spare lines are little for later stories | Medium / low | Recorded; a test for `PackageReplacedReceiver` (0/11) would be the cheapest gain. Not this story's (AC-6) |
| R7 | A left-over state record on Android 14 or older | Certain / none | 2.4 |
| R8 | In IC-3 the trigger or the backup is held by the system (BUG-025) | Medium / none | Up to three waits of 450 s; "not conclusive", never a pass |
| R9 | Someone later wants immediate backups through the broadcast and restores the class as it was | Low / low | The contract, BUG-023 and this plan say why it did not work: it would need `exported="true"` and a permission prompt |

### 8.3 Scope concerns

All accepted (ruling 113). "Notes" are the orchestrator's notes of 2026-12-22 (ruling 113) in the story.

| # | Concern | Ruling |
|---|---------|--------------------|
| SC-1 | IC-3 step 4 calls the step "not conclusive" if no trigger line appears within **five minutes**. The trigger fires at most once per fifteen minutes (BUG-025), and U-075's check needed more than nine. This plan waits up to three times 450 s with one SMS (two in iteration 1; the third covers a trigger that ran just before the SMS) | Accepted; notes |
| SC-2 | REQ-MODERNIZATION-015 AC-13 allows only deletions "under AC-7" of that requirement. It does not govern this story, whose own AC-12 is CR-016's general rule | Accepted |
| SC-3 | The story's IC-1 says `ComponentName` appears only in `App` and in the deleted class. `compat/SmsReceiver.java` (`:5`, `:94`, `:101`) uses it too, for itself | Accepted; notes. No change |
| SC-4 | AC-8 says the root package loses one covered line of `App.java`. `App` is not measured (2.5), so nothing changes there | Accepted; notes |
| SC-5 | No unit test fails if the entry comes back; AC-6 forbids one, and the unit-test manifest has no components (L6). The lasting guards are lint (J-1) and the compiler | Accepted; no test |
| SC-6 | After E-5 the port javadoc still names `SmsBackupService`, which does not exist, and still omits `BackupTriggerWorker`, the one caller of `scheduleIncoming()`. The `App` comment "Receivers remain enabled …" is still not true for `BootReceiver`; the comment of coverage Rule 11 still says 29/58 (39/58 since U-068, 18/32 after this story) | Accepted: left; one line each in the housekeeping of ruling 87 |
| SC-7 | After X-2 the contract's INV-4 note (`:283`) still says "until then the class is in the code … (see "Code not yet at v4")", which then points at nothing | Accepted: goes with the v5 record, like the six sentences in section 9 |

### 8.4 Not verified

- Every Gradle result: the gates, lint, J-1, the merged and packaged manifests after the change, the measured coverage.
- The start state after U-074, U-079, U-071, U-072 and U-076, which are not built; for U-072 there is not even a plan.
- Android 7.1, 8.1, 11 and 12 in section 2.4; how a phone maker's own build treats the record; that component state is not part of a backup (recalled).
- That `SMS_DELIVER` needs `RECEIVE_SMS`, and what the SMS role requires (recalled; U-073's device check reads the grant during a restore).
- The layout of `dumpsys package` on the emulator: the two list headings were read in the platform's bytecode; the resolver section is recalled.
- That the emulator's log keeps the crash lines and the marker for the whole of step 4. If not, the step is "not conclusive".

## 9. Files, Session, Hand-over

**Files for the orchestrator's commit** (one commit, by explicit path; the developer commits nothing):
- Code (5): `$MAN`, `$APP`, `$PORT`, and the deletions `$CLS`, `$TST`; `app/lint-baseline.xml` only under row D7.
- `$W/implementation-log.md`; `$TL/u077_check.py`; `$E/I0-{start,gate,junit-totals,jacoco-packages,floor,manifests,merged-fixed,lint,lint-ids}.txt`;
  `$E/I0-merged-{debug,release}.xml`; `$E/I0-packaged-{debug,release}.txt`; `$E/I1-checks.txt`; `$E/mutation-log.md`; `$E/J-1-{merged,lint}.txt`;
  `$E/I3-{gate,junit-totals,jacoco-packages,floor,manifests,lint,lint-ids,final-checks}.txt`; `$E/I3-merged-{debug,release}.xml`; `$E/I3-packaged-{debug,release}.txt`.

No copy of the deleted class or test goes into the evidence: Git would report the deletion as a rename, and AC-1's command would miss it.
Not part of the commit: the story file, sprint plan, other workspaces, `compiled-pipeline.json`, `sdlc/.skill-context.json`.

**After the commit** (`END` = that commit; orchestrator or QA):
```bash
git ls-tree --name-only $END $S/receiver/                                  # three lines
git diff --no-renames --diff-filter=D --name-only $START..$END             # the class and its test
git diff --diff-filter=D --name-only $START..$END                          # the same two (AC-1 as worded; one missing: a copy lies in the evidence)
git diff --numstat $START..$END -- $MAN $APP $PORT                         # 0 9, 1 3, 1 1
git diff --name-only $START..$END -- app/src/main                          # four paths
git diff --stat $START..$END -- $S/compat $S/receiver/BootReceiver.java $S/receiver/BackupBroadcastReceiver.java $S/receiver/PackageReplacedReceiver.java $S/scheduler/WorkManagerScheduler.kt $S/worker $S/activity/SmsDefaultRoleHelper.kt app/src/main/res app/proguard-rules.pro app/lint.xml gradle settings.gradle build.gradle k9mail-vendored; echo "ac7-end"     # nothing before ac7-end
git grep -c "<receiver" $END -- $MAN; git grep -c "uses-permission" $END -- $MAN    # 5, 20
git grep -n -E "SmsBroadcastReceiver|SMS_RECEIVED" $END -- app README.md; echo "exit=$?"     # exit=1
git diff --name-only $START..$END -- sdlc/artifacts/design sdlc/artifacts/requirements sdlc/artifacts/build/change-records     # nothing
git grep -h "@Test" $END -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"     # C0 - 4
```

**One session.** Safe stopping points, never while Gradle runs: after I0; after I1 step 4; after I2 (with its `restored` line). On resuming:
`git log --oneline $START..HEAD -- app` is empty, `$CK text fixed` is clean, no `APPLYING` line is open.

**For later stories.** Every "nine self-mapped classes" list copied from U-071's EV-B (its `receiver.SmsBroadcastReceiver` entry) has eight after this story: for U-073's
planner. U-078 shares no file with this story.

**For the v5 record** (ruling 87; orchestrator). After this story and X-2 these sentences are overtaken. None contradicts the code:

| Place (line at `30e47603`) | Now | Becomes |
|----------------------------|-----|---------|
| CNTR-MODERNIZATION-004 `:283` (SC-7) | "until then the class is in the code but is not an incoming path in fact (see "Code not yet at v4")" | dropped |
| CNTR-MODERNIZATION-004 `:461`, last sentence | "The code follows in two stories; see "Code not yet at v4" and the Changelog, v4." | "The code followed in stories U-076 and U-077; see the Changelog, v4." |
| DES-MODERNIZATION-005 `:517` | "until then see the contract's "Code not yet at v4"" | "both are done (U-076, U-077)" |
| DES-MODERNIZATION-014 `:56`, `:1339`, `:1423` | "is to be removed by its own story" | "was removed by story U-077" |
| REQ-MODERNIZATION-005 `:90` | "is to be removed by its own story (ruling 56)" | "was removed by story U-077 (ruling 56)" |

**Constraints for the developer.** Gradle in the foreground, never two at once, never with `MSYS_NO_PATHCONV` set; no adb or device; no external `diff` or `cmp`, no `unzip`
or `zipinfo`; an idle daemon is not a build in progress; source edits only with the Edit tool (the two `rm` and the restore of J-1 apart); no commit, stash, reset or
checkout; no change to a test, a build file, the verification file or a floor; no e-mail address, host name, user name or profile path in a repository file; stop and report when
a tool disappears or a process is killed.

## 10. IC-3 — Device Check (orchestrator only)

**Conditions.** Only the AVD `Pixel_9_Pro` (`Pixel_10_Pro` is never started or touched). Nothing but the app's own state changes: `install -r`, opening and leaving the
app, one test SMS, one restart. No setting, permission or standby-bucket change; no uninstall, no data cleared; only the owner enters a password. No screenshot; the
steps need no UI dump. Not while Gradle runs. Raw files stay in `OW`, outside the repository. An unobserved result is never a pass.

**Shell.** Shell state does not persist: every call sets these again, and `SER`, `OW`, `D1`, `G`, `H` and `TT` are typed out as the values recorded.
`OW` is a **new, empty** folder for this run. Every file is written with `>`.
```bash
T=sdlc/artifacts/build/sprints/sprint-020/U-063/evidence/tools; T75=sdlc/artifacts/build/sprints/sprint-024/U-075/evidence/tools
CK="python -I -X utf8 sdlc/artifacts/build/sprints/sprint-025/U-077/evidence/tools/u077_check.py"
SDK="$(python -I -X utf8 sdlc/artifacts/build/sprints/sprint-024/U-068/evidence/tools/sdk_dir.py)"; ADB="$SDK/platform-tools/adb"
dt() { "$ADB" -s $SER shell "date '+%m-%d %H:%M:%S.000'" | tr -d '\r'; }
mark() { "$ADB" -s $SER shell log -t U077 "$1"; }
pids() { { grep -oE 'Start proc [0-9]+:com\.zegoggles\.smssync/' "$1" | grep -oE '[0-9]+'; "$ADB" -s $SER shell pidof com.zegoggles.smssync | tr -d '\r' | tr ' ' '\n'; } | grep -E '^[0-9]+$' | sort -u | paste -sd,; }
```
No command below has a device path, so `MSYS_NO_PATHCONV` is not needed. Each call is a foreground call with timeout 600000 ms, and its waits add up to at most 540 s.
**Device:** `"$ADB" devices | grep -E '^emulator-[0-9]+[[:space:]]+device$' | cut -f1 | while read -r s; do echo "$s $("$ADB" -s "$s" emu avd name | head -1 | tr -d '\r')"; done`.
`SER` is the one serial named `Pixel_9_Pro`. None: ask the owner to start it. A line `Pixel_10_Pro`: never send anything more to that serial. A physical device, or two serials with
the wanted name: send nothing, ask the owner. `"$ADB" -s $SER shell getprop ro.build.version.sdk` → `36`. Copy the end APK (and the start APK) into `OW` and compare the SHA-256 with the hand-off.

**When a log dump counts.** `mark` writes one harmless line into the device's log at the start of the period. The dump counts only if `grep -c` finds that line (`1`): the log then
reaches back to it. `0`: "not conclusive: the log is not complete", never a pass. A crash is found in two ways: by the process ids, and by the app's name (`crash-by-name`),
which needs no id. `RESULT NOT CLEAN` is a **fail** in every step, before any other reading.

1. **Before.**
   ```bash
   "$ADB" -s $SER shell dumpsys package com.zegoggles.smssync > "$OW/before.txt"; $CK pkg before "$OW/before.txt"; echo "exit=$?"
   grep -m3 -E 'versionCode=|versionName=|lastUpdateTime=' "$OW/before.txt"
   ```
   Expected `exit=0`: the receiver is in the resolver table. Its stored state, the `RECEIVE_SMS` grant and the installed version are recorded. If the installed build has no receiver:
   install the start APK with `install -r`, open the app once, and repeat. If that is not possible: "upgrade part not conclusive: no build with the receiver installed".
2. **Upgrade.**
   ```bash
   D1=$(dt); echo "D1=$D1"; mark MARK-A; "$ADB" -s $SER install -r "$OW/end-app-debug.apk"
   ```
   → `Success`. Anything else: stop, "not run".
3. **Start.**
   ```bash
   timeout 120 "$ADB" -s $SER logcat -T "$D1" -m 1 -e 'enableOrDisableComponent\((true|false), BootReceiver\)' > /dev/null; echo "exit=$?"
   "$ADB" -s $SER shell am start -W -n com.zegoggles.smssync/.activity.MainActivity; "$ADB" -s $SER shell sleep 5
   "$ADB" -s $SER shell dumpsys activity activities | grep -E "topResumedActivity|mResumedActivity"
   G=$(dt); echo "G=$G"; mark MARK-B
   "$ADB" -s $SER logcat -d -v threadtime -T "$D1" > "$OW/start.txt"; grep -c 'U077 *: MARK-A' "$OW/start.txt"
   pids "$OW/start.txt" > "$OW/pid-start.txt"; cat "$OW/pid-start.txt"; $CK log "$OW/start.txt" "$(cat "$OW/pid-start.txt")" "$D1"; echo "exit=$?"
   ```
   **Pass:** `Status: ok`; `MainActivity` on top; `1`; `RESULT clean`; `toggle-boot` at least 1. `component-does-not-exist` above 0 is R1: **fail**, stop.
   `G` is taken before the dump: steps 4 and 5 read the log from there, so nothing between the steps is left out.
4. **Incoming SMS, off screen.** Call 1:
   ```bash
   "$ADB" -s $SER shell input keyevent KEYCODE_HOME; "$ADB" -s $SER shell sleep 2
   "$ADB" -s $SER shell pidof com.zegoggles.smssync | tr -d '\r' | tr ' ' ',' > "$OW/pid-before.txt"; grep -cE '^[0-9]' "$OW/pid-before.txt"
   ```
   → `1`. With `0` the app is not running: no SMS is sent; run call 4 without its first and last line (a crash on leaving the app shows there), record, and start again at step 3, once. Call 2:
   ```bash
   H=$(dt); echo "H=$H"; "$ADB" -s $SER emu sms send 5550100 "U-077 test"
   ```
   Call 3, the wait for the trigger:
   ```bash
   timeout 450 "$ADB" -s $SER logcat -T "$H" -m 1 -e 'BackupTriggerWorker\.doWork: content-URI trigger fired' > "$OW/trigger.txt"; echo "exit=$?"
   TT=$(grep -oE '^[0-9]{2}-[0-9]{2} [0-9:]{8}\.[0-9]{3}' "$OW/trigger.txt" | head -1); echo "TT=$TT"
   ```
   On `exit=124` call 3 again, at most three times in all, always from the same `$H`. **No second SMS.** Call 4:
   ```bash
   timeout 300 "$ADB" -s $SER logcat -T "$TT" -m 1 -e 'Worker result [A-Z]+ for Work .*INCOMING' > "$OW/result.txt"; echo "exit=$?"
   "$ADB" -s $SER logcat -d -v threadtime -T "$G" > "$OW/incoming.txt"; grep -c 'U077 *: MARK-B' "$OW/incoming.txt"
   P="$(cat "$OW/pid-start.txt"),$(cat "$OW/pid-before.txt"),$(pids "$OW/incoming.txt")"; echo "P=$P"
   $CK log "$OW/incoming.txt" "$P" "$G"; echo "exit=$?"
   python -I -X utf8 $T75/ac12_run.py "$OW/incoming.txt" INCOMING --pids "$P" --after "$TT"
   ```
   **Pass:** `1`; `RESULT clean`; `trigger` and `enqueued-incoming` at least 1; and in the run line `result=SUCCESS`, `backedUp` at least 1, `unrecoverable=0`.
   **Not conclusive:** no trigger after the third wait (then call 4 without its first line and with `$H` in place of `$TT`, so that a crash is still found), or no start. Then `"$ADB" -s $SER shell dumpsys jobscheduler > "$OW/jobs.txt"`
   and record the app's job lines (`WITHIN_QUOTA` unsatisfied: BUG-025). The same for WorkManager's line `Work [ id=… INCOMING … ] was cancelled` without a result (stopped by the system).
   **Fail:** `NOT CLEAN`, or `result=FAILURE`.
5. **After.**
   ```bash
   "$ADB" -s $SER shell dumpsys package com.zegoggles.smssync > "$OW/after.txt"; $CK pkg after "$OW/after.txt"; echo "exit=$?"
   grep -m3 -E 'versionCode=|versionName=|lastUpdateTime=' "$OW/after.txt"
   "$ADB" -s $SER logcat -d -v threadtime -T "$G" > "$OW/last.txt"; grep -c 'U077 *: MARK-B' "$OW/last.txt"
   $CK log "$OW/last.txt" "$(cat "$OW/pid-start.txt"),$(cat "$OW/pid-before.txt"),$(pids "$OW/last.txt")" "$G"; echo "exit=$?"
   ```
   → `exit=0`: the receiver is not in the resolver table, `BootReceiver` is. `lastUpdateTime` is later than in step 1 (the new build is what was read). Record both `persisted-state` lines; expected for the
   receiver: `False`, `False` (2.4). `True` is recorded and is not a failure. The log: `1`, `RESULT clean`, `exit=0`.
6. **Restart.** Three calls, because the waits together are longer than one call allows. Call 1:
   ```bash
   "$ADB" -s $SER reboot; timeout 60 "$ADB" -s $SER wait-for-disconnect; echo "gone-exit=$?"
   ```
   → `gone-exit=0`. Otherwise the restart was not seen, and the log could still be the old one: "not run: restart not seen". Call 2, once more on `exit=124` (it asks for a state, so nothing is missed in between):
   ```bash
   timeout 450 "$ADB" -s $SER wait-for-device shell 'while [ "$(getprop sys.boot_completed)" != "1" ]; do sleep 2; done'; echo "exit=$?"
   ```
   A second `124`: "not run: no boot". Call 3:
   ```bash
   timeout 120 "$ADB" -s $SER logcat -m 1 -e 'WorkManagerScheduler\.scheduleBootup' > /dev/null; echo "exit=$?"
   "$ADB" -s $SER shell am start -W -n com.zegoggles.smssync/.activity.MainActivity; "$ADB" -s $SER shell sleep 5
   "$ADB" -s $SER logcat -d -v threadtime > "$OW/reboot.txt"; $CK log "$OW/reboot.txt" "$(pids "$OW/reboot.txt")"; echo "exit=$?"
   ```
   **Pass:** `Status: ok`; `RESULT clean`; `bootup` and `toggle-boot` at least 1 (auto backup is on). `toggle-boot` is the app's first own line after its start, so it also shows that the dump reaches back far enough.
   That jobs are held after a restart until the app is opened is known and is not judged here.

**Record.** `$E/IC3-emulator.txt`, written in `OW` and copied through `sanitize.py`: UTC time, AVD, SDK level, both APK hashes, each step's times, tool output and outcome. The log
extract `$E/IC3-log.txt` (steps 3 to 6) through `sanitize.py … --grep 'SMSBackup\+|WM-WorkerWrapper'`, from the app's process lines only. Raw dumps stay in `OW`.

**What it does not prove:** a release build on a device, Android 11 to 15, the owner's phones, a restore while an SMS arrives (U-073).

## 11. Self-Test of the Plan's Commands (ruling 73)

Run in Git Bash on this machine, in the planner's scratch folder outside the repository. **Tree:** a small Git repository with files from
`git archive HEAD`, `core.autocrlf=true`, CRLF working copies; U-076's two edits applied with that plan's own tool (blob `e1ef1740…`). **Commands:** a
script took every block and the tool out of this plan's text. **Simulated:** `./gradlew` and `adb` are small stand-ins that copy prepared outputs.
For Amendment A1, T1, T13, T14 and T19 were run again; `text fixed`, `inject`, `merged`, `mergedinject`, `packaged`,
`apk`, `floor`, `baseline` and `pkg` with the new tool; and T22 to T29 were added. The blocks of section 4 are unchanged (compared by hash) and were not run again as a whole.
Real inputs: U-068's committed merged manifests, U-075's debug APK and its committed device logs, the SDK's `aapt2`.

| # | Command (as in the plan) | Input | Expected | Observed |
|---|--------------------------|-------|----------|----------|
| T1 | `git hash-object` of the embedded tool | this file | the blob of 3.1 | equal |
| T2 | I0 step 2, whole block | predicted start tree | the values stated there | as stated: five blobs, `mismatches=0`, then `18`; 17 references; 6 registrations; `6`, `20`, `845`, `4` |
| T3 | E-1 to E-5, taken from section 3 | the same tree | each old text once; three blobs, numstat, hunks | as stated |
| T4 | I1 step 2, whole block | the changed tree | `mismatches=0`; ten slips found; two ` D`, three ` M` | as stated |
| T5 | `text start` on the changed tree; `text fixed` with a new mention added to `App.java` | the same | exit 1; exit 1 | `mismatches=18`; `BAD MENTION`, 1 |
| T6 | `merged`, `packaged` | real merged manifests and `aapt2` text of U-068, both variants, with and without the element | exit 0 for the right state, 1 for the other | as expected, eight cases |
| T7 | `mergedinject` | a fixed manifest; an old one | four slips found; refused | exit 0; exit 1 |
| T8 | `apk`; `aapt2 dump xmltree` with `packaged start` | U-075's real APK (23 dex files); the same with the class name replaced; a missing file | 0 or 1 by state; 2 | as expected |
| T9 | GATE, LINT, EV(0), EV(3), both `git diff --no-index` lines | simulated Gradle | every exit 0; `0 9` twice; `18/32` | as stated |
| T10 | I0 step 4 | the old merged manifests | exit 1, three `BAD` per variant | as stated |
| T11 | I2: the edit backwards, the block, the restore; the recovery command | simulated lint report | the start blob; `exit=1`, `merged-exit=1`, `1`; then `sha-exit=0` | as stated; recovery `sha-exit=0` |
| T12 | I3 step 5, whole block; the hygiene scan | the changed tree | the values stated there | as stated; count 841 = 845 − 4 (the scratch tree has none of the other stories' tests) |
| T13 | Section 9, "After the commit" | a commit in the scratch repository | the comments in the block | as stated |
| T14 | AC-1's command when a copy of the class lies in the evidence | the same | with `--no-renames` two lines | **without it one line**: hence the rule in section 9, and why section 9 now runs both forms (A1: both give two lines on a commit without a copy; `ac7-end` with nothing before it) |
| T15 | `floor` | constructed reports: start, end, class still present, too little coverage | 0, 0, 1, 1 | as expected; `39/58`, `18/32` |
| T16 | `baseline` | HEAD's lint baseline; a constructed one with an entry for the class | 0; 1 | 26 entries, none; found |
| T17 | `pkg before`, `pkg after` | constructed dumps: before, after, after with a left-over record, no package | 0 only for the right state; the left-over record is no failure | as expected, six cases |
| T18 | `log` | constructed logs (clean, old toggle, crash with L4's message, wrong process id, time limit; iteration 1); **U-075's real log of an old build** | clean 0, others 1; the old toggle is found | as expected. In the real boot log: `toggle-of-the-receiver=1`, `toggle-boot=1`, `bootup=1` |
| T19 | `ac12_run.py … INCOMING` | U-075's real log | `result=SUCCESS`, `backedUp=1` | as expected |
| T20 | Section 10: `dt`, `pids`, the device selection, the blocks of iteration 1 | simulated `adb` with CRLF output | clean values, no syntax error | as expected; replaced by T22 to T29 for the blocks as they stand now |
| T21 | Class line totals (2.5) | the four classes compiled with `javac` against the API 36 jar and stubs | 58 in all | 26, 10, 11, 11 |
| T22 | (A1) Section 10 steps 2 to 5, all blocks in order, **the reviewer's case**: process 1111 runs before `H`, writes `FATAL EXCEPTION`, process 2222 does the backup | constructed log | step 4 `NOT CLEAN`, although the run line says `SUCCESS` | `P=1111,1111,2222`, `fatal=1`, `crash-by-name=1`, **`RESULT NOT CLEAN`, exit 1**, in steps 4 and 5. The tool of iteration 1 with id 2222: `RESULT clean` |
| T23 | (A1) The two protections, each alone | the same log with id 2222 only; the log without the `Process:` line, with the plan's ids | `NOT CLEAN` each | `crash-by-name=1`; `fatal=1`: both `NOT CLEAN` |
| T24 | (A1) The same blocks: a crash on the Home key, between step 3 and the SMS | constructed log | `NOT CLEAN` in step 4 | as expected |
| T25 | (A1) The same blocks: a clean run; a run with an older waiting backup before the SMS; a crash of another app | constructed logs | `clean`; the run line shows the later run (`17:21:45`, `backedUp=1`); `clean` | as expected |
| T26 | (A1) A log whose start has been overwritten | constructed log without the marker | the marker count is `0` in steps 3 and 4 | `0`, although `RESULT clean`: not counted |
| T27 | (A1) Step 4 call 3 repeated: the trigger at the third wait; never. Then the two side branches of call 4 | stand-in that gives 124 twice, or always | `124`, `124`, `0` with `TT`; `124` three times, `TT` empty; the branches still read the log | as expected |
| T28 | (A1) Step 6 in three calls; the boot wait repeated; `gone-exit=124` | stand-in | `0`; `124`, then `0`; `clean`, `bootup=1`, `toggle-boot=1` | as expected; `gone-exit=124` when the device does not go away |
| T29 | (A1) `log` with the new tool; step 1 | U-075's real logs of an old build; a constructed dump | the old toggle is still found; the version line | as expected |

The stand-in does not follow the clock: in T22 and T24 step 3 already sees the later lines. Only the readings of steps 4 and 5 are evidence there.

**Not run:**
- The three `rm` lines (4.0 OLD and LINT, I2, section 3). The planning session's safety check refused an earlier form that removed files through variables. The lines were
  then rewritten with literal paths and the evidence step without any removal, and they were not tried again. In the self-test the two deleted files were moved away instead.
- Every real Gradle, lint and `adb` command. The `dumpsys package` form is constructed (8.4).

## 12. Quality Attribute Coverage (ISO/IEC 25010)

| Characteristic | Finding |
|----------------|---------|
| Functional Suitability | No function is lost: the receiver was never delivered. Incoming, sent and call-log changes reach the backup through the trigger |
| Performance Efficiency | One system call fewer at each start and settings event; no measurable effect |
| Compatibility | The public `BACKUP` broadcast and the default-SMS components are unchanged and asserted in the merged manifests. Update and downgrade: 2.4 |
| Usability | Nothing visible changes; no new permission prompt |
| Reliability | The one new hazard, a toggle for an undeclared component, is closed by the compiler, the one-commit rule and IC-3 (R1) |
| Security | One component fewer. `RECEIVE_SMS` stays declared, with its reason; no permission is added |
| Maintainability | Code and contract agree: one incoming path. Coverage stays above its floor; the lasting guard is lint |
| Portability | Same on every supported level; the stored state record differs by Android version and is harmless (2.4) |

## 13. Artifacts Consulted

| Artifact | Path | Purpose |
|----------|------|---------|
| Story U-077 | `sdlc/artifacts/build/sprints/sprint-025/U-077-sms-received-receiver-removed.md` | In full |
| Gate reports on iteration 1 | `sdlc/artifacts/build/sprints/sprint-025/U-077/plan-review.md`, `contract-verification.md`, `expert-depth-check.md` | In full; Amendment A1 |
| CR-017 | `sdlc/artifacts/build/change-records/CR-017-cntr-004-scheduler-never-boot-example-and-receiver.md` | In full |
| CR-016 | `sdlc/artifacts/build/change-records/CR-016-requirements-wording-overtaken-before-des-014-stories.md` | Decisions D-1, D-2; the edits to AC-13 |
| CNTR-MODERNIZATION-004 v4 | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md` | Consumers, unique names, INV-4 note, versioning, K-list |
| CNTR-MODERNIZATION-006 | `sdlc/artifacts/design/contracts/` | `:44` only (not edited) |
| DES-MODERNIZATION-005, -014 | `sdlc/artifacts/design/modernization/` | Every passage that names the receiver, INV-4 |
| REQ-MODERNIZATION-015, -005, -001 | `sdlc/artifacts/requirements/modernization/` | AC-13; the CR-017 notes |
| Other approved REQ, DES, CNTR | the same folders | Status and `type`, and a search for the receiver and its broadcast; not read in full |
| BUG-023 | `sdlc/artifacts/stories/BUG-023-content-trigger-backup-skips-scheduling-checks.md` | The severity section, PO-3, "Not verified" |
| Decision appendix | `sdlc/artifacts/build/feasibility/U-062/thunderbird-mail-libraries-feasibility-analysis.md` | Records 14, 18, 20, 23 to 31 |
| Plans U-079, U-076, U-071, U-074 | `sdlc/artifacts/build/sprints/sprint-025/` | U-079 in full; U-076 sections 0, 3.1, 3.4 (its tool, run), 4, 8 to 11; U-071 A3, 4.0, 4.L, 5, rows D55 to D58; U-074 file list, 5.2; each searched for this story's files |
| Story U-072 | `sdlc/artifacts/build/sprints/sprint-025/U-072-compilesdk-37.md` | Files, lint result |
| U-075 plan section 9 and AC-12 evidence | `sdlc/artifacts/build/sprints/sprint-024/U-075/` | Device procedure, tools, facts |
| U-068 evidence | `sdlc/artifacts/build/sprints/sprint-024/U-068/evidence/` | Merged and packaged manifests, lint, line coverage |
| Production code at HEAD | `receiver/*.java` (all four), `App.java`, `scheduler/BackupScheduler.java`, `AndroidManifest.xml`, `app/build.gradle`, `app/proguard-rules.pro` (full); `compat/SmsReceiver.java`, `activity/SmsDefaultRoleHelper.kt`, `worker/BackupTriggerWorker.kt`, `scheduler/WorkManagerScheduler.kt` (parts) | Sections 2 and 3 |
| Tests at HEAD | `receiver/*Test.java` (all three), `AppTest.java` (full) | 2.5, section 5 |
| Android platform classes 7.0, 8.0, 9, 10, 13, 14, 15, 16 | Robolectric's cached `android-all-instrumented` images: `PackageManagerService`, `InstallPackageHelper`, `PackageSetting`, `PackageSettingBase`, `Settings` (bytecode) | L4, 2.4 |
| Android 36.1 SDK source | `com/android/internal/os/RuntimeInit.java:87-90` | The "Process: …, PID: …" line of a crash |

## Verdict

**PASS.** The story can be built as planned. The removal is small and its texts are pinned against the predicted start state; the coverage floor holds without new tests (18/32, computed from
the last report); the stored enabled state was read in the platform's code and needs no clean-up; every criterion has a step, and every check is seen to fail before it is relied on.
Amendment A1 closes the plan review's blocker and the same defect elsewhere in the device check.
Open until the build: the start state after five unbuilt stories (I0 stops on any difference) and all Gradle results.

## Phase Completion Report
---
story_id: "U-077"
phase: "planning"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-077/plan.md"
story_status: "in-progress"
current_build_phase: "planning"
errors: []
notes: "2 deletions, 5 edits in 3 files, 4 tests fewer, none added, 1 check tool, 1 injection on the tree, 5 Gradle runs, one session. Amendment A1 after the plan gates; SC-1 to SC-7 accepted (ruling 113)."
---
