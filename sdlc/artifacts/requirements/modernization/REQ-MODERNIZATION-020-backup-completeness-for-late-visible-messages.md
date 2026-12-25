---
status: approved
type: functional
artifact_type: requirement
related_requirements:
  - REQ-MODERNIZATION-017
  - REQ-MODERNIZATION-019
related_stories: []
related_design_docs:
  - DES-MODERNIZATION-014
traces_to:
  - EPIC-MODERNIZATION-006
change_records:
  - CR-016
  - CR-019
  - CR-020
  - CR-022
id: REQ-MODERNIZATION-020
title: Back up every SMS that is visible to the app exactly once, including a message that becomes visible after newer messages were backed up
domain: modernization
epic: EPIC-MODERNIZATION-006
priority: high
notes: |
  Correctness requirement under EPIC-MODERNIZATION-006. It is not one of the epic's five
  dependency-currency requirements. REQ-MODERNIZATION-017 (platform level 37) depends on it at
  targetSdk 37, unless the platform measurement owned by DES-MODERNIZATION-014 step S5-I1 shows the
  app picking the message up after release with a passing positive control (see Notes).
  Behaviour only: the mechanism belongs to the plan of the fix story for BUG-021, which is the
  defect record this requirement serves.
  Created under BUG-021 decision DP-4, whose recommended default applies because the product owner
  has not ruled otherwise (BUG-021, "Decision points for the product owner"; confirmed as Record 14
  row 10). The sequencing (fix first, then targetSdk 37, if the measurement confirms the gap) is
  Record 13 row 4. Both records are in the "Product owner decision" appendix of
  sdlc/artifacts/build/feasibility/U-062/thunderbird-mail-libraries-feasibility-analysis.md.
  Priority is high: see Rationale.
updated_at: '2026-11-21T08:43:13.366Z'
---

# REQ-MODERNIZATION-020: Back up every SMS that is visible to the app exactly once, including a message that becomes visible after newer messages were backed up

## Description

The SMS backup must upload every SMS message that is visible to the app in the SMS provider at
the time of a backup, or becomes visible to the app later, to the mail server exactly once. This
includes a message that becomes visible after newer messages have already been backed up, so that
its date is at or below the date the backup has already reached. "Late" has a stated bound: the
guarantee holds for a message whose date is less than W below the SMS watermark when the message
becomes visible. W is 6 hours (21,600,000 ms). A message that becomes visible later than that is not
guaranteed to be backed up (AC-3, AC-5).

The fix must not cause a message to be stored on the mail server twice, and must not change how
Skip, Reset, restore, the first run, MMS and the call log behave, except as AC-14 (a message hidden
at Skip time), AC-16 (no restored message uploaded after an interrupted restore) and AC-17 (a first
run with a per-run limit, once the record holds an entry) state. Where a
trade-off cannot be avoided, a duplicate is preferred to a lost message. This requirement accepts two
duplicates only, both bounded: the one that an interruption after a confirmed append can cause
(AC-10), and the one after Android's own app backup when the platform changed a row (AC-19).

> **Note (2026-12-24): overlapping operations (rulings 89, 119, 139, 146, 149, 150, 153, 155, 162, 175, 176, 199 and 201; the product owner's decisions PO-Z and PO-AA).** Besides the two duplicates named above, this is accepted, once per SMS and run: a restored SMS when a first restore on a phone without a watermark was cut off before it raised the watermark (ruling 89), or was at work while a first backup chose its SMS or stored its first upload (rulings 176 and 202; a first backup does not leave out an SMS that the record holds, and its first upload makes the record forget what is dated at or above it). AC-15 describes a Reset while no backup is running; a backup that is running may still store a watermark afterwards; the next backup then does not upload every SMS again, and an SMS that only such a full upload would have caught can be missed (ruling 149; it stays so by the product owner's decision PO-AA). In AC-21, rows above the watermark that are already recorded, and further rows the provider returns while such an entry is known to the run, are not counted: with a per-run limit the app reads on after the limit is filled, but only to the next SMS that is not recorded or, beside a raise, until the rows it puts first have been looked for as well. No row dated W or more below the watermark is requested. When a restore or a Skip raises the watermark while a backup is choosing its SMS (another backup cannot: backups wait for one another, story U-086), and before that backup asks for its newer SMS, the late-visible SMS are uploaded first, then those above the raise that a run before story U-084 would have taken (without a per-run limit, all of them), then the others, oldest first. AC-6's date order holds within each of these groups and not between them, nor, with a per-run limit, between that run and the next. An SMS that has to wait, for a place of the per-run limit or because the upload stops, can be left without a backup if a restore, another backup or that run itself puts the watermark six hours or more above it before the next backup; to that extent AC-9 and AC-11 do not hold beside such a raise (ruling 162). No SMS is ever recorded as backed up because of it. In a very narrow order an SMS can also be missed (ruling 175): in the instant of a restore's raise a backup stores a much later date, and an SMS dated between the two becomes visible only afterwards; the watermark stays at the later date, and an SMS six hours or more below it is out of the look-back's reach. Not covered here: a result of several pages whose rows change during the upload, so that one SMS is uploaded again or skipped (BUG-047). Three outcomes of a restore on a phone that has never backed up are accepted, with the advice to back up before a restore. After such a restore the next backup counts the phone's own SMS of the six hours below the watermark that the restore has set as backed up (the product owner's decision PO-Z); older ones are out of the look-back's reach. And a first restore can raise the watermark between a first backup's first reading of it and the building of that backup's query: the query then asks only for SMS dated above the raised watermark, and this and later backups pass over the phone's own SMS dated at or below it (accepted with the same advice as PO-Z, and not to start a restore beside a first backup: ruling 199). The raise can also come after that query and before the first upload is stored. SMS dated at or below the raised date that this first backup then leaves waiting, at its limit or because its upload stops, are not taken by later backups, also when they are less than six hours below that date: the next backup counts those as backed up (accepted with the same advice: ruling 201).

Terms used below (they are the vocabulary of this requirement; the code calls the first one
`max_synced_date`):

- **Watermark**: the one stored number per data type that records how far the backup has got: the
  date of the newest message the backup has confirmed. This requirement concerns the SMS watermark.
- **Visible to the app**: returned to the app by a query of the SMS provider run by the app itself.
  A row that exists in the provider but is withheld from the app is not visible to it.
- **Late-visible message**: an SMS that becomes visible to the app when its date is at or below the
  SMS watermark.
- **Bookkeeping**: whatever the app keeps locally, besides the watermark, to know what it has
  already backed up. This requirement does not say what it is.
- **Backed up**: appended to the mail server's SMS folder and confirmed by the server.

## Context

### Why it is needed

No requirement states what the SMS backup must include. The only related text is the constraint in
REQ-MODERNIZATION-017 (and the same sentence in sibling requirements and in the epic) that backup
results are identical for the user before and after a change. That sentence compares two versions;
it does not say that every message is backed up. The gap was found by design DES-MODERNIZATION-014
(decision D14) and is recorded as BUG-021. This requirement is the rule that BUG-021's fix
implements and that the targetSdk 37 story cites. This requirement changes no acceptance criterion or constraint of REQ-MODERNIZATION-017; REQ-MODERNIZATION-017 carries a sequencing note that points here (CR-016).

### What the code does today (verified by reading it on 2026-11-21, at commit `b9fd172f`)

| # | Fact | Source |
|---|------|--------|
| 1 | The SMS query is `date > ? AND type <> ?`, with the stored SMS watermark as the first argument and the draft type as the second, plus a contact-group clause when the user chose a group. It is sorted by `date` with an optional `LIMIT`. There is no look-back. | `app/src/main/java/com/zegoggles/smssync/service/BackupQueryBuilder.java:103-116`, `:60-63`, `:149-163` |
| 2 | A test pins that exact selection text, its arguments and the sort order. A fix that changes the selection must change this test on purpose. | `app/src/test/java/com/zegoggles/smssync/service/BackupQueryBuilderTest.java:38-40`, `:51-53` |
| 3 | After each batch the backup appends to the server and then sets the watermark to the value the transport returns, with no comparison to the stored value. The value is the largest `X-smssync-date` header of the batch, and for SMS that header is the provider's `date` column. So a batch made only of older rows would lower the watermark. | `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt:416-422`; `app/src/main/java/com/zegoggles/smssync/mail/ConversionResult.java:19-32`; `app/src/main/java/com/zegoggles/smssync/mail/HeaderGenerator.java:67` |
| 4 | Nothing records which provider rows were uploaded. The watermark is the only record. | the readers and writers listed in facts 1, 3 and 5 to 10 are all there are (search for `MaxSyncedDate` and `clearLastSyncData` over `app/src/main`) |
| 5 | Skip does not connect to the server. For each data type it sets the watermark to the date of the newest visible non-draft row. | `BackupWorker.kt:198-218`; `BackupQueryBuilder.java:84-90`; README lines 82-87 and 245-247 |
| 6 | The first run: the app is in its first run until any watermark key exists. When the first run finds nothing, it writes the sentinel -1 to the SMS and MMS watermarks. The first-backup dialog (Backup or Skip) is shown from the main screen. | `app/src/main/java/com/zegoggles/smssync/preferences/Preferences.java:220-227`; `BackupWorker.kt:254-263`; `app/src/main/java/com/zegoggles/smssync/mail/DataType.java:87`; `app/src/main/java/com/zegoggles/smssync/activity/MainActivity.java:396-397` |
| 7 | Restore raises the SMS watermark to the date of each row it inserts, only when that date is higher, after the insert. It never lowers it. | `app/src/main/java/com/zegoggles/smssync/service/RestoreWorker.kt:461-468` |
| 8 | Removing the account and resetting the settings both clear the watermarks of all three data types, and nothing else that records what was backed up. (Reset also forgets the saved default SMS app, and account removal also clears the sign-in tokens and turns auto backup off; neither concerns this requirement.) README says that after Reset all messages on the phone are backed up on the next run. | `app/src/main/java/com/zegoggles/smssync/activity/fragments/MainSettings.java:80-83`, `:92-96`; `app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java:79-85`; `Preferences.java:254-259`; README lines 272-275 |
| 9 | The stored watermark is shown to the user as "last sync" and is also read by Restore. MMS is stored in seconds and returned in milliseconds; SMS and call log are stored as returned. | `DataTypePreferences.java:56-77`; `app/src/main/java/com/zegoggles/smssync/activity/fragments/AdvancedSettings.java:230`; `app/src/main/java/com/zegoggles/smssync/activity/StatusPreference.java:370`; `BackupQueryBuilder.java:118-123` |
| 10 | MMS and call log use the same query shape (`date > ?`) with their own watermarks, and their own tests. | `BackupQueryBuilder.java:118-147`; `BackupQueryBuilderTest.java:56-87` |
| 11 | The per-run item limit is shared across the data types: the rows one type returns reduce what the next type may return. | `app/src/main/java/com/zegoggles/smssync/service/BulkFetcher.java:19-36` |
| 12 | When auto backup is on, a content trigger over the SMS provider starts a backup when the provider changes, through the debounce of CNTR-MODERNIZATION-004 INV-4 (WorkManager, API 24 and above). It exists only when auto backup is on and the incoming-message timeout is above zero. | `app/src/main/java/com/zegoggles/smssync/scheduler/WorkManagerScheduler.kt:233`; `app/src/main/java/com/zegoggles/smssync/App.java:376-383` |
| 13 | The e-mail identity of a backed-up SMS is derived from the row's date, its address and a type value (the message type), so a row uploaded twice carries the same identity. `X-smssync-backup-time` is set to the time of each run, so it differs between uploads of the same row. The app does not rely on the server removing duplicates; whether the mail server does so is not established in any artifact. | `HeaderGenerator.java:50`, `:53`, `:108-128`; `app/src/main/java/com/zegoggles/smssync/mail/MessageGenerator.java:95`, `:118` |
| 14 | Android's own app backup is on, and its descriptor excludes only the sign-in file and the pinned-certificate file. The default preferences file, which holds the watermarks, is therefore copied to a new phone. | `app/src/main/AndroidManifest.xml:95-96`; `app/src/main/res/xml/backup_descriptor.xml:4-7` |

README line 101 concerns Restore skipping messages already on the phone. It is not about Skip.

### What the platform does (quoted from the research; nothing is added)

Source: `sdlc/artifacts/build/research/2026-11-21-latest-stable-versions.md`.

- Section 4.5, "Behaviour changes, apps targeting API 37 (Android 17)", row "OTP protection for
  standard SMS messages", anchor `#sms-otp-protection`, source
  https://developer.android.com/about/versions/17/behavior-changes-17 (page last updated
  2026-11-11): for most apps targeting 37, an SMS containing a one-time code "do not become
  available until three hours after receipt"; `SMS_RECEIVED_ACTION` is withheld and "SMS provider
  database queries are filtered" during the delay. The default SMS app is exempt.
- Section 4.6, "Behaviour changes, all apps on Android 17", row "SMS OTP protection", anchor
  `#sms-otp-all-apps`, source https://developer.android.com/about/versions/17/behavior-changes-all
  (page last updated 2026-11-09): the three-hour delay now also covers WebOTP-format messages for
  apps that are not the intended recipient, for all target levels; the broadcast is withheld and
  provider queries are filtered. The default SMS app is exempt.

What the research does not say, and this requirement therefore does not assume: whether a released
message keeps its receipt-time date; whether anything triggers a backup at release; which apps are
"most apps"; what makes a message "contain a one-time code" or be "WebOTP-format"; whether the app
can be "the intended recipient". The platform measurement named in Notes exists to answer the first
two.

### What follows

On a phone in normal use with auto backup on, an incoming message triggers a backup within minutes
(fact 12). So a message withheld for three hours, with its original date, is very likely to be
passed by the watermark before it is released. Today's query would then never return it, and nothing
reports it as missing. The logic defect holds for any row that becomes visible late with an old date,
whatever the cause; Android 17 is the one cause known today. The platform reach, by build:

| Build | Affected message |
|-------|------------------|
| Today's build (targetSdk 35) on an Android 17 device | WebOTP-format message only (section 4.6) |
| Today's build on Android 16 or older | None; the research lists no such rule below Android 17 |
| After targetSdk is raised to 37 | WebOTP-format message and standard SMS containing a one-time code (sections 4.5 and 4.6) |

Which of the owner's devices run Android 17 is not known. The app is private, for its owner's own
use, and the mail server is Gmail.

### Existing requirements read before writing

REQ-MODERNIZATION-017 (Constraints: "Behavior preserved") and the same sentence in
REQ-MODERNIZATION-014, REQ-MODERNIZATION-015 and the epic: related, not contradicted. They compare
before and after; this requirement states the absolute rule. A search of the approved requirements
for "watermark" and "max synced" found no match, so nothing duplicates this. No standard-type
requirement constrains the content of the backup. REQ-MODERNIZATION-019 (mail library replacement)
is related because it replaces the transport that the backup appends through (see Constraints).

## Requirements

### Completeness of the SMS backup

> **Note (2026-12-24): a query that gets no answer (rulings 92 and 132; story U-082).** A backup whose look-back query got no answer from the phone, or one that ended early (next note), takes no SMS, leaves the SMS watermark, backs up MMS and the call log and ends without an error. In AC-1 ("the first backup that completes without error after it became visible uploads it"), AC-4 and AC-14 "the first backup" is the first one whose SMS queries were answered. In AC-18 "the first backup after the upgrade" is the first one whose seeding query was answered. The backup whose seeding failed may already have raised the watermark. So an SMS that becomes visible before the backup that seeds, and is dated at or below the watermark of that backup, counts as backed up and can be missed, also when its date is above the old watermark; this is accepted. A Skip that cannot read the phone's SMS fails and changes nothing.

> **Note (CR-022, at the close of story U-085; rulings 197 and 198): a read of the phone's SMS that ends
> early.** A read ends early when the phone announced more rows than the app could then read, because the
> phone's message store stopped answering in between. An answer that fits one page arrives whole, so this
> is to be expected only with a very long answer. Such a read is not taken for a complete one: in the note
> above, and where it explains AC-1, AC-4, AC-14 and AC-18, "answered" means answered to the last
> announced row.
>
> - **Look-back:** the backup takes no SMS, as if there had been no answer, and ends without an error. A
>   row that cannot be read (an error, not an early end) fails the whole backup, as before.
> - **Seeding after an upgrade:** rows that end early, or cannot be read because of an `SQLiteException` or
>   an `IllegalStateException`, count as not answered. The record is not marked as complete, this backup
>   uploads the SMS above the watermark and does not look back, and the next one seeds. If a Skip has
>   marked the record meanwhile and has set no later date than the watermark this backup works from, the
>   backup looks back all the same.
> - **Skip:** it fails and changes nothing.
> - **SMS above the watermark, and a first run:** not checked. An SMS that was not read is dated no
>   earlier than those that were, so it waits for the next backup, in a first run too. If a restore raises
>   the watermark above it meanwhile, the next backup takes it only if it is less than six hours below the
>   raised date (ruling 162), and in a first run, or in a backup whose seeding failed, only if the record
>   is marked as complete by then (rulings 201 and 203): in a first run that is so if its first upload
>   was stored before the raise; a backup whose seeding failed does not mark it.
>
> A row that is deleted or added while an answer is being read is not noticed this way (BUG-047).

#### Acceptance Criteria

- [ ] AC-1: Given an SMS with date D0 becomes visible to the app, where D1 is the SMS watermark when
  it becomes visible, D0 is at or below D1, and D1 minus D0 is less than W, then the first backup
  that completes without error after it became visible uploads it. If more late-visible SMS are
  waiting than the per-run item limit allows, the rest are uploaded by the following backups and
  none is lost because of the limit. This holds unless a restore raised the SMS watermark to W or
  more above D0 before that backup (AC-5), and except for an SMS that became visible between an
  upgrade from the version before the fix and the first backup after that upgrade, which AC-18
  governs. It does not matter how long after becoming visible that backup runs, and it does not
  matter that backups ran in between before it became visible.
  Evidence: a unit test with a provider double that evaluates the query it is given: message B (date
  2000) is backed up, the watermark is 2000, message A (date 1000) is then added, and the next backup
  uploads A; and a unit test with a per-run limit of N and N + 1 late-visible SMS, which asserts that
  N are uploaded by the first backup and the last one by the second.
- [ ] AC-2: A late-visible message is subject to the same selection rules as any other SMS. A draft
  is never uploaded. When the user has chosen a contact group, a late-visible message is uploaded
  only if the same rules that apply to a message arriving in order would upload it. Evidence: a unit
  test with one late draft and one late message outside the chosen group; neither is uploaded.
- [ ] AC-3: W is 6 hours (21,600,000 ms), stated once as a named value with its derivation (see
  Rationale). Evidence: reading the value and its comment in the code.
- [ ] AC-4: A message that becomes visible with its date W minus 1 ms below the watermark is uploaded
  by the first backup that completes without error after it became visible. Evidence: a boundary unit
  test.
- [ ] AC-5: A message that becomes visible with its date W or more below the watermark, or whose date
  a restore has put W or more below the watermark before the next backup (AC-1), is not guaranteed to
  be backed up, and no test requires it to be uploaded. The limit is written for the
  owner in `README.md`, after the Reset answer (`README.md:274-275`), in these words or plainer ones
  that keep every fact: "SMS Backup+ backs up a message that Android shows it late, for example a
  message containing a one-time code that Android 17 holds back for three hours, provided Android
  shows it within 6 hours of the message's date. A message shown later than that may not be backed
  up. A Reset backs up every message on the phone again." Evidence: reading the README.
- [ ] AC-6: An SMS that becomes visible with a date above the watermark is uploaded as it is today,
  by the next backup, in ascending `date` order and with the same per-run item limit semantics.
  Evidence: the existing backup tests pass without edits, and a unit test with in-order rows.

### No message stored twice

"The same message" is judged by the mechanism, but the test must be able to tell: the same provider
row presented to the backup more than once, identified in the test by the row it came from and, in
the mail transport double, by the identity headers of each appended message.

#### Acceptance Criteria

- [ ] AC-7: Over at least three consecutive backups, none of them interrupted, on a provider that
  keeps the same rows and receives a late-visible row between runs, no provider row is appended more
  than once. At least one row that was uploaded in an earlier run and is dated within W below the
  watermark is part of the scenario. Evidence: a unit test that records every append and asserts that
  no row, and no message identity header, occurs twice across all runs.
- [ ] AC-8: A row whose type changes between two backups (for example from outbox to sent), with its
  date unchanged and within W below the watermark, is not appended a second time as a result of the
  fix. Evidence: a unit test.
- [ ] AC-9: When a backup is interrupted, or the append fails, before the server confirms the
  append, neither the watermark nor the bookkeeping has changed for that batch, and the next backup
  appends the batch. No message is lost (the confirmed-append rule of BUG-010 still holds). Evidence:
  a unit test, and `BackupWorkerWatermarkTest` passing.
- [ ] AC-10: When a backup is interrupted after the server confirms the append and before the
  watermark and bookkeeping are saved, the next backup may append that batch again. This duplicate is
  accepted, because a duplicate is preferred to a loss. It is limited to the messages of the one
  append call that was in flight, which is the same exposure as today, and a further backup after
  that appends none of them. Evidence: a unit test that interrupts at that point and asserts all
  three statements.
- [ ] AC-11: No sequence of interruptions leaves a message treated as backed up when the server has
  not confirmed it. Evidence: a unit test that interrupts at each point between "append requested"
  and "state saved" and asserts that every message the server did not confirm is appended by a later
  backup.

### The watermark

#### Acceptance Criteria

- [ ] AC-12: A backup never moves the SMS watermark backwards, and the "last sync" dates shown to the
  user (`AdvancedSettings.java:230`, `StatusPreference.java:370`) are still read from the stored
  watermarks, so uploading a late-visible SMS older than the SMS watermark does not change them. Evidence: a unit
  test that uploads a batch made only of a late-visible, older row and asserts the stored watermark
  afterwards is equal to or higher than before, and `git diff` showing the two display lines
  unchanged.

### Skip, Reset, restore, first run, upgrade and Android's own backup

> **Note (CR-022, at the close of story U-085): the sentinel -1 of AC-17 and a restore.** A first run that
> finds nothing writes -1 only while no data type has a watermark. Check and write are one step under the
> record's lock, so -1 no longer replaces an SMS watermark that a restore stores at the same time. Before,
> it could, and the next backup then uploaded the restored SMS.

> **Note (2026-12-24): a first run with a per-run limit, and the first upload (rulings 89, 176, 197,
> 198, 200 and 202; the product owner's decision PO-AB; story U-085; CR-022).** "The record" is the bookkeeping: an
> entry for each SMS that was uploaded, rejected or restored, or that a Skip or an upgrade counted as
> backed up.
>
> - **Entries before the first upload.** Two things write them. A backup does, for each SMS it examined and
>   *rejected*: no address, or outside the chosen contact group. With a group these are above all *sent*
>   SMS; the query leaves out received SMS from others, so they get no entry. And a restore does, for each
>   SMS it is about to insert. While there is no watermark, an inserted SMS has such an entry only if the
>   restore was cut off before it raised the watermark, or is just at that point: one SMS for each such
>   restore.
> - **When the limit works differently.** There is no SMS watermark above 0 (none yet, or only the sentinel
>   -1), a per-run limit is set, and the record holds at least one entry.
> - **What that run does.** Its SMS query carries no `LIMIT`. The run goes through the SMS in date order
>   from the oldest, takes every one the record holds and at most as many others as the limit, and stops at
>   the next other one; what lies behind that place waits. An SMS the record holds is tried again and takes
>   no place of the limit among SMS. Any other SMS takes one, also if it is then rejected.
> - **What the first upload does, with a limit or without.** When a backup stores the first SMS watermark
>   above 0, the record forgets every entry dated at or above it, except that of the uploaded SMS itself. Entries
>   dated before it stay, except those dated six hours or more below it, which are removed in the same write
>   (AC-23) and which no query reaches again. The same run has just looked at the SMS of the entries that
>   stay and rejected them.
> - **What follows.** An SMS that was rejected before the first upload, and no longer is because the contact
>   group was widened before the backup that makes it began, is uploaded once: by that backup or by the ones
>   after it, also if that backup stops at its limit or its upload fails after some SMS. No Reset is needed.
> - **Why.** Before, rejected SMS filled the limit in every run. With at least as many of them as the
>   limit, dated before all others, no SMS was ever uploaded (BUG-031, item 12). And an entry that stayed
>   above the first watermark kept an SMS out for good that no backup had uploaded.
> - **What stays.** Without a per-run limit, or while the record holds no entry, the first run selects its
>   SMS as the version before the fix did. A first run does not leave out an SMS because the record holds
>   it. Once a watermark is stored, later runs pass over an SMS the record holds.
> - **Price, accepted.** The one SMS of such a restore can be uploaded once more (rulings 89, 176 and 202;
>   the note on overlapping operations). An SMS that is still rejected and lies behind the place where the run
>   of the first upload ended, or has the date of that upload, is looked at once more, and takes a place of
>   the limit in one later run.
> - **Accepted limits.** (1) A run can upload more SMS than the limit: those the record holds and that
>   are no longer rejected, or that come from a restore. (2) The SMS the record holds still count against
>   what the limit leaves for MMS and the call log. A phone with at least as many rejected SMS as the limit
>   and no other SMS backs up neither, as before (ruling 198). (3) Every run converts the SMS the record
>   holds again, and nothing is removed from the record while there is no watermark. The time of a run
>   therefore grows with their number, and faster than in proportion; with very many, Android can stop an
>   automatic backup before it reaches a new SMS. (4) An SMS that is rejected once there is a watermark, or
>   by the run that makes the first upload, is not tried again after the group is widened, as since story
>   U-070. (5) If a *restore* and not an upload writes the first watermark, an SMS that was rejected before
>   and is dated above it keeps its entry and is passed over, also after the group is widened (ruling 200).

#### Acceptance Criteria

- [ ] AC-13: Skip, messages visible at Skip time: Skip connects to no server and uploads nothing.
  Every SMS visible to the app at the time of Skip is treated as backed up until a Reset or an
  account removal: no later backup uploads it, whatever its date relative to the watermark.
  Evidence: a unit test that skips over a provider with rows dated W or more below the new watermark
  and rows dated within W below it, runs a backup, and asserts nothing is uploaded.
- [ ] AC-14: Skip, message hidden at Skip time: an SMS that exists in the provider but is not visible
  to the app at Skip time, and becomes visible later with its date less than W below the watermark,
  is uploaded by the first backup after it became visible. This is the product decision for BUG-021
  DP-3 (Record 14 row 10): Skip means "do not send what I can see now"; the app cannot know about a
  hidden row, and a backed-up extra message costs less than a lost one. The README's description of
  Skip (`README.md:82-87`) says so. Evidence: a unit test that adds the row after Skip, and reading
  the README.
- [ ] AC-15: Reset and account removal: after either, the app is in its first run
  (`Preferences.isFirstBackup()` is true) and nothing left from earlier backups suppresses any SMS.
  If the user then chooses Backup, every SMS visible to the app is uploaded once by the backups that
  follow (more than one backup when the maximum items per sync is smaller than the number of SMS),
  and a further backup uploads none of them again. If the user chooses Skip, AC-13 applies.
  Evidence: a unit test that runs backups, adds a late-visible row, resets, backs up until nothing is
  left, backs up again, and asserts the upload counts.
- [ ] AC-16: Restore: after a restore, a later backup does not upload any SMS that the restore
  inserted (exception: on a phone without an SMS watermark, the restored SMS that the note on overlapping
  operations names, once more; rulings 89, 176 and 202), and does not skip a late-visible SMS that AC-1
  requires to be uploaded. The restore's own
  check for messages already on the phone, and its watermark update, are unchanged. This is stricter
  than today on purpose: the watermark is raised after each insert (`RestoreWorker.kt:461-468`), so
  an interruption between the two can leave an inserted row above it, which today's next backup would
  upload, and uploading a message that came from the server is a duplicate the fix must not add.
  Evidence: a unit test that restores rows dated within W below the watermark and asserts the next
  backup uploads none of them; a second unit test that adds a late-visible row, restores a row dated 2
  hours above it, and asserts the next backup uploads the late row.
- [ ] AC-17: First run after installation, no watermark: without a per-run limit, and with one as long
  as the record holds no entry, behaviour is identical to the version before the fix. Every
  visible SMS is selected, subject to the maximum items per sync, and uploaded once; when the first
  run finds nothing, the sentinel -1 is written to the SMS and MMS watermarks as today
  (`BackupWorker.kt:257-261`); the app stays in its first run until a watermark exists. With a per-run
  limit, once the record holds an entry, a run selects in date order every SMS the record holds and at
  most as many others as the limit, and stops at the next other one. When a backup stores the first SMS
  watermark above 0, with a limit or without, the record forgets every entry dated at or above it, except that of
  the uploaded SMS. So an SMS that was rejected before that upload, and no longer is because the contact
  group was widened before the backup that makes it began, is uploaded once, by that backup or by the ones
  after it (the note "a first run with a per-run limit" above, with its price and limits). Evidence: the existing first-run tests pass
  without edits; and unit tests: (a) limit 1, and one, then two, rejected SMS dated before a normal one:
  the second, then the third, backup uploads the normal one; (b) limit 2, two rejected SMS in the record
  and three later normal ones: one backup uploads two of these, the next one the third; (c) limit 2 and a
  contact group: two sent SMS outside the group are in the record, three received ones are dated between
  them and an SMS without an address after them; after the group is set to everybody the next backups
  upload each of the five once, and one more backup uploads nothing; (d) no limit, three sent SMS outside
  the group in the record, two of them with the same date: after the group is set to everybody an upload
  stops after the first, and the next backup uploads the other two. As a guard, on a phone whose only SMS
  was rejected because of the contact group, the next backup after the group is set to everybody uploads
  it.
- [ ] AC-18: First run after upgrading from the current version, with a stored watermark and no
  bookkeeping: the first backup after the upgrade uploads no SMS that is visible at its start with a
  date at or below the watermark, and uploads every SMS dated above the watermark as before. An SMS
  released between the upgrade and that first backup, with a date at or below the watermark, is
  therefore not uploaded; that is today's outcome. An SMS that becomes visible after that first backup
  is uploaded as in AC-1. Messages that the earlier version lost stay lost (Out of scope). Evidence:
  a unit test that starts from a stored watermark and an empty bookkeeping, with rows both below and
  above the watermark inside W, and asserts exactly which rows are uploaded.
- [ ] AC-19: After Android restores the app's data onto another phone (fact 14), the first backup
  there uploads no SMS dated at or below the restored watermark that the old phone had backed up,
  unless the platform changed the row's date, address or text. In that case a duplicate is accepted,
  never a loss, and no test requires a duplicate. Evidence: a unit test that copies to a fresh store
  exactly the files that `backup_descriptor.xml` lets Android copy, over a provider holding the same
  rows with new row ids, runs a backup, and asserts nothing is uploaded; and a second unit test in
  which the new phone also holds an SMS dated within W below the restored watermark that the old
  phone never backed up, asserting that this SMS is uploaded.

### MMS and call log

#### Acceptance Criteria

- [ ] AC-20: MMS and call log are unchanged: their queries, watermarks (including MMS seconds and
  milliseconds handling) and tests. Evidence: the `BackupQueryBuilderTest` cases for MMS and call log
  (`:56-87`) pass without edits, and `git diff` shows no change to their query code.

### Cost

#### Acceptance Criteria

- [ ] AC-21: Once there is a watermark, the extra SMS rows that a backup examines beyond today's are
  limited to rows dated within W below the watermark at the start of the run. A first run examines
  extra rows only with a per-run limit and an entry in the record (AC-17): those after the place where
  the `LIMIT` would have ended, up to the SMS at which the run stops. Evidence: a unit test with a
  provider double that records which rows it returned, asserting that no row dated W or more below the
  watermark at the start of the run is returned to the backup; for the first run, the unit test (b) of
  AC-17, and reading the loop that selects, which ends at the first SMS beyond the limit that the
  record does not hold.
- [ ] AC-22: A late-visible SMS that a run uploads counts against the per-run item limit like any
  other row (BUG-021 AC-7). An SMS already backed up, examined again only because its date is within W
  below the watermark, is not counted against the limit and is not uploaded. Evidence: a unit test
  with limit N, at least N SMS already backed up and dated within W below the watermark, one
  late-visible SMS and N SMS dated above the watermark; the run uploads N items, the late-visible SMS
  among them, and the next run uploads the rest.
- [ ] AC-23: The local storage the fix adds does not grow with the age of the installation. Once there is
  an SMS watermark, its size is bounded by the number of SMS dated less than W below the watermark or
  above it (above it: SMS that were rejected or that a restore recorded). While there is none, nothing is
  removed, and it is bounded by the number of SMS that were rejected or that a restore recorded; when a
  backup stores the first watermark, the entries dated at or above it, except that of the uploaded SMS, and
  those dated W or more below it go. The fix story states the largest size it expects, with its reasoning. Keeping the size bounded never causes an SMS dated
  within W below the watermark to be appended twice or lost. Evidence: a unit test that runs 200
  backups of 50 SMS each, in date order, each group dated more than W after the one before, and
  asserts that the size after the 200th backup is no larger than after the 2nd.

### Platforms that never produce late-visible messages

#### Acceptance Criteria

- [ ] AC-24: When no row ever becomes visible below the watermark, a sequence of backups uploads the
  same messages, in the same order, with the same headers apart from `X-smssync-backup-time` and, if the version code changes,
  `X-smssync-version`, to the
  same folder, and leaves the same watermark after each run, as the code before the fix does. An
  exception is a first run with a per-run limit once the record holds an entry: it selects as AC-17
  states, so a phone whose oldest SMS are rejected ones, at least as many as the limit, uploads its
  other SMS, which the code before the fix never did. Another, since stories U-070 and U-084: a rejected
  SMS above the watermark that the record holds is not tried again and takes no place of the limit.
  Evidence for the first exception: the unit tests (a) and (b) of AC-17. Evidence for the rest:
  `BackupWorkerWatermarkTest` and `BackupWorkerIntegrationTest` pass without edits to their statements (so the
  signature of `appendBatchAndUpdateWatermark`, `BackupWorker.kt:404`, is frozen), and a unit test
  compares the uploads of an in-order sequence.

### Device check of the fixed build

#### Acceptance Criteria

- [ ] AC-25: Device check of the fixed build (BUG-021 AC-12), run by the orchestrator or QA as
  DES-MODERNIZATION-014 D14 "After the fix" describes, for each case whose S5-I1 outcome was "gap
  confirmed" or "gap not ruled out". The first manual backup after release logs `backup complete,
  backedUp=1` (`BackupWorker.kt:369`), and the next two manual backups log `nothing to backup` or
  `backedUp=0`. For a case whose outcome was "measured not affected", "inconclusive" or "not run", the
  record states that outcome and the check is recorded as not reached. Evidence: text only (log lines
  and command output); a step not reached is recorded as not reached, never as passed.

## Rationale

**Why a requirement.** The product's one job is to back up the owner's messages. A message that is
silently and permanently missing is the worst failure it has, and no requirement said that
completeness was the rule. The comparison "identical before and after" in REQ-MODERNIZATION-017
cannot be met at targetSdk 37 if the gap is real, because the behaviour is no longer identical
(design DES-MODERNIZATION-014, D14). Putting the rule in its own requirement, rather than in a
change record against REQ-MODERNIZATION-017, keeps a lasting product promise out of a requirement
that is closed once level 37 has landed. That is the Solution Architect's advice on BUG-021 and the
decision of Record 14 row 10.

**Why a bound.** The only known cause of late rows is the platform's three-hour delay. A complete
record of every row ever uploaded would grow with the age of the installation (BUG-021, DP-1). A
bound keeps the cost fixed. What lies beyond the bound is stated as not guaranteed, and the owner is
told (AC-5).

**Why W is 6 hours.** The platform's delay is three hours after receipt (research sections 4.5 and
4.6). A margin is added for release-time jitter and for differences between the clock that dates a
message and the clock that releases it. Neither is measured. The margin chosen is another three
hours, equal to the delay itself, so W = 3 h + 3 h = 6 h = 21,600,000 ms. This is the value the bug
recommends (AC-2 of BUG-021). It is measured against the watermark and not against the time the
backup runs, and that is why the backup itself may run arbitrarily late. Only a backup or a restore
moves the watermark up after the first run (Skip runs only in the first run). A backup cannot move it
past the release time before it has seen the released message, because messages carry receipt-time
dates and none is later than the clock. A restore can, because it raises the watermark to the dates
of the messages it inserts. That case is not guaranteed (AC-1, AC-5). A row dated in the future (set
by a sender, or by a clock error) can also push the watermark past the clock and shorten the
effective window; large skew was not examined, and the margin covers small skew only. Run A of the
platform measurement (DES-MODERNIZATION-014 D14, S5-I1) records whether the message is visible to
the app by T0 + 3 h 10 min. When Run A ends in `nothing to backup`, Run T checks every 30 minutes
from T0 + 3 h 10 min up to T0 + 6 h and records when the message first appears. That is the only
evidence of the delay's length: to 30 minutes, on one emulator, in one run, and nothing beyond 6
hours. Jitter is not measured. If a delay longer than 3 hours is observed, or the message is not
visible by T0 + 6 h, W is revisited by a change record and must be at least the observed delay plus a
margin.

**Why a duplicate is preferred to a loss.** A duplicate in the mail folder is visible and can be
removed. A lost message is not noticed. This is BUG-021's decision DP-5 and Record 14 row 10. It
governs only the cases that cannot be made to meet both rules: the interruption after a confirmed
append (AC-10), and a row that the platform changed between two phones (AC-19). AC-7, AC-8, AC-16,
AC-19 (for every row the platform did not change) and AC-23 forbid
any duplicate that the fix itself introduces, because the mail server's append operation is not
idempotent and the app cannot undo it.

**Why Android's own backup is in scope.** Android copies the preferences file that holds the
watermark to a new phone (fact 14). The new phone's provider then holds the same messages under
different row ids, and a fix that recognised messages by row id, or that kept its own record outside
that file, would upload them all again on the new phone. AC-19 states the outcome and leaves the
mechanism to the story.

**Why priority is high.** What is lost is a text message, silently, on the app's main path; that
weighs towards high. BUG-021 is rated medium severity (narrow reach: only the messages the platform
withholds; an Android 17 device is needed; unmeasured platform behaviour; a private app with one
user; a Reset recovers everything at the cost of re-uploading all). The priority is high because the
sequencing of Record 13 row 4 puts this fix before `targetSdkVersion 37`, so the platform level
requirement and everything that depends on it wait for this one, and because today's build is
already exposed to the WebOTP-format case on Android 17.

## Constraints

- No dependence on the mail library that REQ-MODERNIZATION-019 Part B replaces. The behaviour is
  reached through the existing `MailTransport` port only; a server-side search would need a library
  call that the port does not have, and is not assumed.
- No change to the `MailTransport` port contract (CNTR-MODERNIZATION-007) unless a change record says
  so first.
- No new permission in the manifest. This is intended: the fix reads the same providers the app reads
  today and adds nothing the app is not already allowed to do.
- Do not rely on the mail server removing duplicates by `Message-ID`. Whether it does is not
  established.
- The device steps are run by the orchestrator or QA, never by a subagent with a background shell.
  The emulator named `Pixel_10_Pro` is never started or touched. Only the owner handles the account
  password. The emulator clock is never changed.
- Build on JDK 25, dependency verification stays enforced, and no per-package JaCoCo line floor is
  lowered. `./gradlew :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification`
  exits 0 with 0 failures and with no more skipped tests than before the change. The authoritative
  test count is taken with the `git grep` command in the project's CLAUDE.md before and after, and
  any difference is explained in the story.
- The public `com.zegoggles.smssync.BACKUP` broadcast contract (CNTR-MODERNIZATION-005) is unchanged.
- Behaviour preserved: apart from the late-visible messages this requirement adds, backup and restore
  results are identical for the user before and after (the Skip outcome of AC-14, the restore
  outcome of AC-16 and, with a per-run limit, the first run of AC-17 differ on purpose, for the
  reasons given there and in the note on that first run).

## Out of scope

- Recovering messages that were already skipped before the fix. The upgrade keeps today's outcome for
  them (AC-18). A one-off check of the phone against the server is a separate decision for the
  owner.
- MMS and call-log late rows (BUG-021, DP-2: SMS only; Record 14 row 10). The research names
  "standard SMS messages" only. Any real late-row case for MMS or call log would be added by a
  recorded decision, as new numbered criteria.
- Messages that other apps insert with old dates, and a second device or profile that syncs old rows
  into the provider. These are not designed for, measured or tested. The criteria are written on what
  the app can observe, so a row from such a source that lies within W of the watermark is caught as
  well, but no claim is made for any source other than the platform's one-time-code delay. (Android's
  own app backup to another phone is a different case and is in scope: AC-19.)
- Messages that become visible W or more after their date (AC-5).
- Any change to what "Skip" or "Reset" means to the user beyond AC-14 and the README sentences in
  AC-5 and AC-14.
- Publishing and release decisions (epic Out of Scope).

## Verification Method

Unit level (no emulator, no account, no network): AC-1, AC-2, AC-4, AC-6 to AC-19 and AC-21 to
AC-24, using a provider double that evaluates the query and a recording stub of the mail transport.
Documentation: AC-3, AC-5 and AC-14 (the README part) by reading the code comment and the README.
Static: for AC-21 the end of the first run's loop, by reading the code; AC-12 (display lines), AC-20 and
the constraints by `git diff` (no change under
`k9mail-vendored`, no new manifest permission, no change to the MMS or call-log query code, no new
call into the mail library other than the existing port). Device: AC-25 on the S5-I1 emulator, with
text evidence; a step not reached is recorded as not reached, never as passed. The regression test
that fails on the code before the fix and passes after is owned by BUG-021 AC-9 (see Notes).

## Notes

**Relation to EPIC-MODERNIZATION-006.** The epic's five requirements are dependency-currency
requirements: toolchain and minSdk 24, runtime libraries, platform level 37 (REQ-MODERNIZATION-017),
donation removal (REQ-MODERNIZATION-018) and mail library replacement (REQ-MODERNIZATION-019). This
requirement is none of them. It is a correctness requirement that the epic's platform-level
requirement depends on at targetSdk 37. REQ-MODERNIZATION-017 AC-3 requires every behaviour change at
level 37 to be dispositioned, and AC-5 requires every change dispositioned "applicable and fixed" to
land with the level raise or earlier. DES-MODERNIZATION-014 row 37-5 disposes of the one-time-code
change as fixed by this requirement's fix before the raise
(`sdlc/artifacts/design/modernization/DES-MODERNIZATION-014-toolchain-runtime-libraries-platform-level-design.md`,
D13 table, row 37-5).
It is linked under the epic by its `epic` field and is cited by the story that raises targetSdk to
37. The epic's text had no line for a requirement of this kind. Since 2026-11-21 (CR-016) the epic's
Related Requirements and Sequencing carry one.

**Dependencies and sequencing.**

- Before the targetSdk 37 change of REQ-MODERNIZATION-017 (Record 13 row 4). compileSdk 37 does not
  wait for it. The platform measurement may run early with today's build, because it needs no code.
- BUG-021 is the defect record. Its fix story implements this requirement and plans the mechanism.
  BUG-021's acceptance criteria and this requirement overlap; where they differ, this requirement
  states what the product promises and BUG-021's criteria state the fix's own checks. One difference
  is deliberate: AC-22 says what BUG-021 AC-7 says about the limit, and adds that already-backed-up
  window rows are not counted.
- BUG-022 (the worker cancellation checks) and the runtime-library work (WorkManager and coroutines)
  touch the same file, `BackupWorker.kt`, and the loop around `BackupWorker.kt:330-331`. They must
  not be changed in parallel with this fix; one after the other. Record 14 row 11 schedules BUG-022
  after story U-066 and before the toolchain story. The Solution Architect advised BUG-022 first,
  then this fix, then the runtime-library story. That order belongs to the plans.
- REQ-MODERNIZATION-019 Part B replaces the mail transport underneath. This requirement does not
  depend on library behaviour (Constraints), so the order of the two does not matter to it.

**Platform measurement (not a criterion).** What Android 17 does is measured by
DES-MODERNIZATION-014 S5-I1, which owns the single procedure (counting control, positive control,
preconditions, repeated checks). Its outcome decides sequencing only. If it shows the app picking the
message up after release, with a passing positive control, the targetSdk 37 change of
REQ-MODERNIZATION-017 does not wait for this requirement. For any other outcome, or if it is not run,
it waits (the "inconclusive means wait" rule is in the outcomes table under DES-MODERNIZATION-014 D14 "Stop rule"). Every
criterion here stays in force whatever the outcome, because the rule is a completeness guarantee for
any late-visible message and costs little. If the platform turns out not to produce late-visible
messages, BUG-021's severity falls to low (BUG-021, Technical Context) and this requirement's
priority falls to medium. The other sources of late rows are listed in Out of scope.

**Regression test.** The unit-level reproduction that fails on the code before the fix and passes
after, and is not ignored, is BUG-021 AC-9 (with its Steps to Reproduce (a) and Verification Step 1,
which require the failing run on the commit before the fix). It is kept there and not repeated here.
AC-1 states the scenario it must reproduce.

**Not known and not assumed.** Whether Gmail removes duplicates on append; which owner devices run
Android 17; what text the platform treats as a one-time code; whether the emulator's delay matches a
device's. Each is recorded, none is relied on.

**Facts not verified here.** Whether IMAP append is idempotent is taken from the protocol and from
BUG-021 (AC-3); it is not tested against the server.

Traceability: `sdlc/artifacts/stories/BUG-021-delayed-otp-sms-skipped-by-backup-watermark.md`;
`sdlc/artifacts/design/modernization/DES-MODERNIZATION-014-toolchain-runtime-libraries-platform-level-design.md`
(D14, rows 37-5 and 17-2, measurement S5-I1);
`sdlc/artifacts/build/research/2026-11-21-latest-stable-versions.md` (sections 4.5 and 4.6);
`sdlc/artifacts/requirements/modernization/EPIC-MODERNIZATION-006-dependency-currency-latest-stable.md`;
`sdlc/artifacts/requirements/modernization/REQ-MODERNIZATION-017-platform-level-current-stable-api.md`.

Amended 2026-11-21 by CR-016: cross-references only (Context sentence on REQ-MODERNIZATION-017; the epic sentence in Notes). No acceptance criterion, constraint or priority is changed.

Amended 2026-12-24 by CR-019: two dated notes, on overlapping operations (Description) and on a query that gets no answer ("Completeness of the SMS backup"), after stories U-082 and U-084. They say how some criteria are read and name accepted cases in which some do not hold; the text of no acceptance criterion, constraint or priority is changed.

Amended by CR-020 at the close of story U-086: in the note on overlapping operations, the cases of two backups at the same time are gone, because backups wait for one another. A backup that follows can still pass an SMS that has to wait, and that sentence stays. The text of no acceptance criterion, constraint or priority is changed.

Amended 2026-12-24 by CR-022, before story U-085 was built (rulings 197 to 200 and 202; the product owner's decision PO-AB): the first run with a per-run limit changes once the record holds an entry, and the first upload makes the record forget the entries dated at or above it. Changed are AC-17, AC-21, AC-24, one constraint, one sentence of the Description, one clause of the note on overlapping operations and one sentence of the Verification Method; AC-16 names the exception that this note already accepted, and AC-23 states the record's bound also for the time before the first watermark; a note on the first run is new. No number and no priority is changed. U-085 brought the code there. At its close the notes on overlapping operations and on a query that gets no answer were corrected, and two notes were added, on a read of the phone's SMS that ends early and on the sentinel -1 beside a restore; these change the text of no acceptance criterion, constraint or priority.
