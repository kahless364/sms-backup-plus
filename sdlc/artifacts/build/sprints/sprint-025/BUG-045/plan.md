---
artifact_type: plan   # the value every other plan of this sprint and the framework's template carry
story_id: "BUG-045"
gate_id: "planning"
checkpoint: "planning"
verdict: "PASS"
agent: "Solution Architect"
timestamp: "2026-12-24T20:09:26Z"
iteration: 1
amendment: "A2"   # after the code review, 2026-12-24 (A1: after the plan gates)
base_commit: "8e7edc69"   # HEAD at planning; the code is as at 4f1d4fae
contracts_verified:
  - CNTR-MODERNIZATION-004
  - CNTR-MODERNIZATION-006
risks_identified: 5
---

# Implementation Plan: BUG-045 — A Finished Backup Says What It Backed Up

**The change:** in `activity/MainViewModel.kt` the two "succeeded" branches read their counts from `workInfo.outputData` instead of passing literal zeros: the backup's, and **the restore's, which is wrong in the same way** (AC-7). No other production file changes.
**The tests:** one new file with 9 tests (1049 becomes **1058**). Five fail first, four are guards. No existing test changes.
**The work:** one developer session, 12 Gradle runs (gate, red run, whole suite, 8 injections, gate): **done.** Then one short session for Amendment A2, 3 runs: **15 in all.** The developer commits nothing and decides nothing: what is not expected is a row of section 6.

Short names: `VM` = `app/src/main/java/com/zegoggles/smssync/activity/MainViewModel.kt`; "row" = the bound `StatusPreference`.

## Amendment A2 (after the code review, 2026-12-24; one short session before the commit)

The build ended as planned and both reviews passed. This amendment changes the test file's wait, sentences of the log and figures of this plan. **No production line changes: `VM` stays at `b70e0d004e177af6b3167c934e5537b9e0150324`.** Session 2 is step I5; the sections below are corrected in place. **I0 to I4 are done and are not run again;** they ran with A1's forms of the test and the tool (blobs in the last table), while F-1 and T-1 now show the new ones. Everything asked for is taken; nothing is declined.

| Finding | Taken | Place |
|---------|-------|-------|
| Code review S-1: the 10 s limit is tight on a slow machine | Yes: three times `TURN_LIMIT_MS`, 30 s; `TURN_LIMIT_MS` itself stays | F-1; 4; I5 |
| C-1: a wait that runs out says nothing | Yes: `waitForTheEnd` asserts that the run has ended | F-1; 4; D3, D13 |
| S-2: the range of `activity` | Yes: **390 to 420 of 1023**; the 30 lines are right | I4; D9; 10; the tool's `cover end` |
| S-3: a backup's count is that of its last attempt | Yes, with the retry and the renewed login | 2; 10 |
| C-2: figures that no evidence file holds | Yes: the log says so, and session 2 saves what it states | 5.0; I5 |
| O-1, O-2 | One line each, the orchestrator's to carry | 10 |
| O-3, O-4 (observations) | Nothing was asked | - |
| Security review | Nothing for this plan; its SR-1 (a refused `APPEND` counted as backed up) becomes a bug record of its own | 10 |

**The recorded results stand for the changed test file.** Read from the test's code: each of the nine tests passes `waitForTheEnd` exactly once (eight through `afterBackup` or `afterRestore`, the held one directly) and reads its text after it. The new assertion stands between the wait and that reading and asks only whether the state is a finished one. So it can fail only where the text read next is not that of a finished state. All recorded texts are:

| Run | Tests that failed, and the state each had read | The new assertion |
|-----|-----------------------------------------------|-------------------|
| Red | the four backup tests `FINISHED_BACKUP`, `restoreOfTwoSms_…` `FINISHED_RESTORE` | true in all five |
| M-1, M-2 | the same four, `FINISHED_BACKUP` | true |
| M-3; M-4 | `…TwoDifferentCounts…`; `backupResultWithoutData_…`: `FINISHED_BACKUP` | true |
| M-5, M-6; M-7 | `restoreOfTwoSms_…`; `restoreResultWithoutCounts_…`: `FINISHED_RESTORE` | true |
| M-8 | `failedBackup_…`: `ERROR`, which counts as finished | true |

The tests that passed had read a finished state too, by their expected texts. So every failing set and every text is as before. A longer limit changes nothing for a run that ends within the old one.

**Therefore run again:** the class alone (the changed file, with its times), **M-1** (the defect itself; it shows on the changed file that a wrong count still reaches the comparison), and the end gate. **Not again:** the red run, which for the backup is M-1's code; M-5, because the restore tests wait through the same function; the other injections, by the table above.

| Item | Before | Now |
|------|--------|-----|
| `FinishedRunScreenTest.kt` | `aaccd8d4…` | `058d5e90d46e5d6e30f244afd651e673aeead9fd` |
| `bug045.py` (new: `retest`, `times`, the range in `cover end`; the injections are unchanged) | `ad2b1dde…` | `3c1a164d44c56b0418b73e2db296d0e1f74a893d` |
| Tests; injections | 9, 1058; 8 | unchanged; M-1 once more, as `M-1-a2` |
| Gradle runs; sessions | 12; 1 | **15; 2** |

## Amendment A1 (after the plan gates, 2026-12-24; before the build)

Plan review, contract verification and depth check: PASS, no blocker, no "must". **Ruling 188** accepts SC-1 to SC-5 as recommended and the restore's correction inside this work item. Everything asked for is taken; nothing is declined. **The production change and `VM`'s end blob `b70e0d004e177af6b3167c934e5537b9e0150324` (numstat `12 4`) are unchanged.** The sections below are corrected in place.

| Finding | Taken | Place |
|---------|-------|-------|
| Plan review F-1: the figures of `activity` at I0 | Yes: 285 to 295 of 1016, if every line of `VM` missed beyond the 295 state is one of the ten ruled ones. `bug cover start` prints and judges it | I0; D1, D2 |
| F-2; depth check S-4: one figure although lines vary | Yes: `bug cover end` lists both files; 30 named lines, their range (390 to 420 of 1023, corrected in A2), noise inside the set | I4; D9; 10 |
| F-3: hold a backup at "1 of 2" | **Yes, a ninth test.** It can be made deterministic, by reading (section 4). It takes 14 lines out of the variation | F-1; 4; I4 |
| F-4: injection M-8 | Yes. Its text has two lines, which Truth prints in another form; the tool knows both forms | T-1; 4 |
| F-5: the quote for a cancelled restore | Yes | SC-2 |
| F-6; depth check C-3: no end line in the log; the mark | Yes, one row. The reports say 60 s and 20 s; the longer one is taken | 7 |
| F-7: `MainActivity.java:311-314` | Yes | 2 |
| F-8: ruling 188 | Yes | 9 |
| F-9, F-10 (observations) | Nothing was asked | - |
| Depth check S-1: a second tap | Yes, both replacements as worded | 1; R5 |
| S-2, S-3, C-1, C-4: the limits | Yes, as worded | 2; 9; 10 |
| S-5: a wrong number of duplicates is not detected | Yes, as worded | 4; I4; 9 |
| C-2: what `WaitingBackupScreenTest` asserts | Yes | 4 |
| Contract verification R-2: a line for U-073 | Yes | 10 |
| R-1, R-3; the note of C-4 on BUG-040 | The orchestrator's; one line | 10 |

| Item | Before | Now |
|------|--------|-----|
| `FinishedRunScreenTest.kt` | `4d9aeda4…` | `aaccd8d405c20d1fe622b42e4722df31fcf1f314` |
| `bug045.py` | `9e7dfdff…` | `ad2b1ddecd55cb1e3d6e5b23fa7e08c865332227` |
| M-8, injected blob (M-1 to M-7 unchanged) | - | `9b23c2a791b95f8ddbb6c0a1a0533f7a24517fe3` |
| Tests: new, in all; failing first, guards | 8, 1057; 4, 4 | **9, 1058; 5, 4** |
| Injections; Gradle runs | 7; 11 | **8; 12** |

## 1. What Is So Today (read at `8e7edc69`)

| # | Fact | Where |
|---|------|-------|
| L1 | Start blobs: `VM` `73d7ecba4fe976b250bdef001080525dc40fabd9`, `StatusPreference.java` `c3e0693c…`, `BackupWorker.kt` `d01ac664…`, `RestoreWorker.kt` `f5b9c5e5…` | `git hash-object` |
| L2 | The finished backup is built with `0, 0`; the finished restore with `0, 0, 0, 0` | `VM:248`, `:289` |
| L3 | A run that uploads returns `PROGRESS_KEY_BACKED_UP`, `PROGRESS_KEY_ITEMS_TO_SYNC` and the state. A run with nothing to do, also after a renewed login, and a Skip return both counts as 0 | `BackupWorker.kt:427-431`; `:314`, `:532`, `:268` |
| L4 | Two successes carry **no data**: an automatic run that ends because auto backup is off, at its start or when its turn comes. Only `INCOMING` and `REGULAR` get there | `BackupWorker.kt:134`, `:188`, `:168-173` |
| L5 | A restore returns `PROGRESS_KEY_CURRENT_ITEM`, `PROGRESS_KEY_ITEMS_TO_RESTORE`, **`PROGRESS_KEY_RESTORED_COUNT`** and the state; with both restore types off only the state | `RestoreWorker.kt:336-341`; `:165` |
| L6 | `finishedBackup`: count equal to the configured limit: the limit text; above 0: the plural; 0: "no items". "No limit" is stored as -1 | `StatusPreference.java:344-353`; `arrays.xml`, `max_items_per_sync_values` |
| L7 | `finishedRestore` shows "Successfully restored N items (M dups)." from `actualRestoredCount` and `duplicateCount` | `StatusPreference.java:362-373`; `strings.xml:40-43` |
| L8 | The row ignores every state of a background type (`INCOMING`, `REGULAR`, `BROADCAST_INTENT`) unless it is an error | `StatusPreference.java:234` |

**Since when.** `b5333a20` (story U-031, 2026-06-04) replaced `BackupTask`, which passed its real counts, by a mapping in the service that passed zeros; U-049 (`4b966da2`) copied it into `VM`. **Why no test saw it:** no test let an observed run succeed; the last coverage report shows `VM:248` and the whole restore mapping as never executed.

**WorkManager 2.9.1** (byte code of the build's own `work-runtime` in the Gradle cache). *Read:* a one-time success stores the state `SUCCEEDED` and the output data in one transaction, and the run's progress is deleted when it ends (`WorkerWrapper.setSucceededAndResolve`, `onWorkFinished`): so the counts are in `outputData` and **not** in `progress`. A periodic success goes to `resetPeriodicAndResolve`: back to `ENQUEUED`, no output stored. `Data.getInt(key, default)` returns the default for a missing key or another type and does not throw. *Inferred from the byte code:* after a second tap WorkManager cannot deliver the last run's count (the row keeps its old text until the first new state: R5). `REPLACE` deletes the old entry on WorkManager's serial executor, and the observing flow queries on a dispatcher over the same executor, after it.

## 2. AC-7: Every Place That Builds or Shows a Finished State

`git grep` over `app/src/main` for `FINISHED_BACKUP`, `FINISHED_RESTORE`, `STATE_FINISHED`, `outputData`, `emitState(`, `getWorkInfo`, `getNotificationLabel`, `.notify(`: scope verified by search.

**Observed work names:** `MANUAL` and `SKIP` (`startBackup`, called with these two only: `MainActivity.java:410`, `:543`, `:557`) and `RESTORE`. **No automatic type and no broadcast backup is observed.**

| Place | Counts passed today | Right? |
|-------|--------------------|--------|
| `mapWorkInfoToBackupState`, succeeded | 0, 0 | **Wrong. Corrected (E-2)** |
| … failed; cancelled | 0, 0 | Failed: right, the text shows no count. Cancelled: not a finished state; its text shows counts, see SC-2. Both unchanged (AC-5) |
| … running, with `mapBackupProgressState` | from `progress` | Right. `STATE_FINISHED` would map to `FINISHED_BACKUP` with the counts of the same progress, but the worker never publishes it as progress: it stands only in the result (`:430`) |
| `mapWorkInfoToRestoreState`, succeeded | 0, 0, 0, 0 | **Wrong in the same way:** after every restore "Successfully restored 0 items (0 dups)." **Corrected (E-4)**; `RestoreWorker.kt` already returns the counts and stays unchanged. The number of duplicates it does not return: stays 0 (SC-1) |
| … failed; cancelled; running | 0 …; 0 …; from `progress` | As for the backup. `STATE_FINISHED` is never published as progress here either |
| `StatusPreference.finishedBackup`, `finishedRestore` | show what the state carries | Right |
| `MainActivity.java:311-314` | reads none | Right: it uses the finished restore only to give back the default SMS app (`isFinished()`). Unaffected |
| Notifications | none | The only ones are the workers' foreground notifications, "Backing up" and "Restoring", without a count. `getNotificationLabel` is used by the row alone |
| Comments "Mirrors `SmsBackupService.…`", "Mirrors `SmsRestoreService.…`" | - | Untrue: both classes were deleted in `4b966da2`. Corrected (E-1, E-3) |

**What the owner sees after an automatic backup:** nothing, neither before nor after this change, also when the run ended because auto backup is off. The type is not observed, and the row would drop it (L8). A regular backup, being periodic, would not even show as succeeded. If the screen still says "Done" with a count, that is the last backup or restore started there.

### Limits that stay (existing behaviour, stated, not changed)

- **The limit text goes by the number alone.** A backup that uploaded exactly as many items as the limit says "Maximum of N items per backup reached…", also when nothing more was waiting. Conversely the limit counts rows before conversion. Rows that give no message (no address, a person outside the chosen contact group, a call type that is switched off) use up places, so a run cut at the limit can upload far fewer, or none, and then says "Successfully backed up N items." or "There were no items to backup." without the hint. The limit is read when the text is made.
- **A backup's count is that of its last attempt.** `BackupWorker.kt:377` starts it at 0 on each pass. After a lost connection and a retry (`:323-326`), and after a login renewed part-way (`:520-532`, also within one attempt), the items uploaded earlier are missing. Example: 40 of 100 uploaded, the connection lost, the run retried: the screen says 60.
- **The restore's number is what the last attempt inserted.** A restore that lost its connection still ends as a success (BUG-036), and one that starts from a leftover checkpoint leaves messages out (BUG-040, item 2): the number is then true, but "Successfully restored" is not the whole truth. On Android 10 and later the app is ended about a second after a restore that gives the SMS role back (BUG-040, item 1), so the text may hardly be seen.
- **If the activity is destroyed before the run ends, the observer goes with it:** the finished state and its count never reach the screen, and the stored state stays "running" while the process lives (read; BUG-040 says so for the restore, and the backup has the same code).
- **AC-4 is a safety default.** A `MANUAL` run never ends without data (L3, L4), and starting one deletes the older entry. Without data: 0, "There were no items to backup.", nothing throws.

## 3. Exact Changes

`T-1` holds the edits, checks blobs before and after each, and injects and restores the faults. It keeps each file's line ends (`VM` is CRLF in the working tree, LF in Git).

| Edit | Old text (each found once) | New text |
|------|----------------------------|----------|
| E-1 | ` * Mirrors SmsBackupService.mapWorkInfoToBackupState().` | that the counts of a finished run are in the worker's result |
| E-2 | `BackupState(SmsSyncState.FINISHED_BACKUP, 0, 0, backupType, null, null)` | the block below |
| E-3 | ` * Mirrors SmsRestoreService.mapWorkInfoToRestoreState().` | the same for the restore, and that duplicates are not reported |
| E-4 | `RestoreState(SmsSyncState.FINISHED_RESTORE, 0, 0, 0, 0, null, null)` | the block below |

```kotlin
BackupState(SmsSyncState.FINISHED_BACKUP,
    workInfo.outputData.getInt(BackupWorker.PROGRESS_KEY_BACKED_UP, 0),
    workInfo.outputData.getInt(BackupWorker.PROGRESS_KEY_ITEMS_TO_SYNC, 0),
    backupType, null, null)

RestoreState(SmsSyncState.FINISHED_RESTORE,
    workInfo.outputData.getInt(RestoreWorker.PROGRESS_KEY_CURRENT_ITEM, 0),
    workInfo.outputData.getInt(RestoreWorker.PROGRESS_KEY_ITEMS_TO_RESTORE, 0),
    workInfo.outputData.getInt(RestoreWorker.PROGRESS_KEY_RESTORED_COUNT, 0),
    0, null, null)
```

**`VM`: end blob `b70e0d004e177af6b3167c934e5537b9e0150324`, numstat `12 4`.** Alternative not taken: handing the restore's text to a later story. AC-7 allows only "corrected or shown to be right", and the correction needs nothing outside this function.

#### F-1 `app/src/test/java/com/zegoggles/smssync/activity/FinishedRunScreenTest.kt`

Blob `058d5e90d46e5d6e30f244afd651e673aeead9fd`.

```kotlin
package com.zegoggles.smssync.activity

import android.content.ContentValues
import android.content.Context
import android.os.Looper
import android.util.Log
import android.view.ContextThemeWrapper
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import androidx.preference.PreferenceManager
import androidx.preference.PreferenceViewHolder
import androidx.work.Configuration
import androidx.work.ListenableWorker
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.testing.WorkManagerTestInitHelper
import androidx.work.workDataOf
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.App
import com.zegoggles.smssync.R
import com.zegoggles.smssync.contacts.ContactAccessor
import com.zegoggles.smssync.di.MailTransportFactory
import com.zegoggles.smssync.mail.DataType
import com.zegoggles.smssync.preferences.AuthPreferences
import com.zegoggles.smssync.preferences.Preferences
import com.zegoggles.smssync.preferences.SecretStore
import com.zegoggles.smssync.scheduler.WorkManagerScheduler
import com.zegoggles.smssync.service.BackupType
import com.zegoggles.smssync.service.BackupWorker
import com.zegoggles.smssync.service.Gate
import com.zegoggles.smssync.service.InMemoryCheckpointStore
import com.zegoggles.smssync.service.LateSmsHarness
import com.zegoggles.smssync.service.RecordingTransport
import com.zegoggles.smssync.service.RestoreInsertInterceptor
import com.zegoggles.smssync.service.RestoreWorker
import com.zegoggles.smssync.service.SmsFixture
import com.zegoggles.smssync.service.TURN_LIMIT_MS
import com.zegoggles.smssync.service.WorkerEngineFactory
import com.zegoggles.smssync.service.state.BackupState
import com.zegoggles.smssync.service.state.RestoreState
import com.zegoggles.smssync.service.state.SyncStateRepository
import java.util.concurrent.Executors
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * BUG-045: what the main screen says when a backup or a restore started there has ended. Each test goes
 * from MainViewModel through the scheduler and WorkManager's test library to the real status row. The
 * worker is the real one, or, where a test needs a certain result, a stand-in that returns it.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class FinishedRunScreenTest {

    private lateinit var context: Context
    private lateinit var harness: LateSmsHarness
    private lateinit var repository: SyncStateRepository
    private lateinit var row: StatusPreference
    private lateinit var view: View

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        context = RuntimeEnvironment.application
        harness = LateSmsHarness(context)
        repository = App.syncStateRepository()
        repository.emitState(BackupState())
        val themed = ContextThemeWrapper(context, R.style.SMSBackupPlusTheme_Light)
        view = LayoutInflater.from(themed).inflate(R.layout.status, FrameLayout(themed), false)
        row = StatusPreference(themed)
        row.onBindViewHolder(PreferenceViewHolder.createInstanceForTests(view))
        idle()
    }

    @After
    fun tearDown() {
        row.onDetached()
        WorkManager.getInstance(context).cancelAllWork()
    }

    /** AC-1, as on the owner's phone: one new SMS, the real worker. */
    @Test
    fun backupOfOneSms_saysOneItem() {
        harness.sms.add(SmsFixture.D, PHONE, "one")
        assertThat(afterBackup(realBackup())).isEqualTo("FINISHED_BACKUP 1 of 1: Done, ${backedUp(1)}")
    }

    /** AC-1, IC-1: each count comes from its own key. */
    @Test
    fun backupResultWithTwoDifferentCounts_showsTheItemsBackedUp() {
        val result = ListenableWorker.Result.success(workDataOf(
            BackupWorker.PROGRESS_KEY_BACKED_UP to 3, BackupWorker.PROGRESS_KEY_ITEMS_TO_SYNC to 5))
        assertThat(afterBackup(ending(result))).isEqualTo("FINISHED_BACKUP 3 of 5: Done, ${backedUp(3)}")
    }

    /**
     * AC-5 and AC-1: two SMS, the real worker, held in its second upload until the screen has shown the
     * first. Both texts are read before anything is asserted, so a failure leaves no backup behind.
     */
    @Test
    fun backupOfTwoSms_showsOneOfTwo_thenTwoItems() {
        for (n in 0L..1L) harness.sms.add(SmsFixture.D + n * 1000, PHONE, "sms $n")
        val gate = Gate()
        val transport = RecordingTransport().apply { beforeAppend = { if (count("appendMessages") == 2) gate.pass() } }
        val during = try {
            viewModel(realBackup(transport)).startBackup(BackupType.MANUAL)
            waitUntil { shownBackup().startsWith("BACKUP 1 of 2:") }
            shownBackup()
        } finally {
            gate.open()
        }
        waitForTheEnd()
        assertThat(during).isEqualTo("BACKUP 1 of 2: ${context.getString(R.string.status_backup)}, " +
            "${context.getString(R.string.status_backup_details, 1, 2)} (${context.getString(DataType.SMS.resId)})")
        assertThat(shownBackup()).isEqualTo("FINISHED_BACKUP 2 of 2: Done, ${backedUp(2)}")
    }

    /** AC-2: nothing on the phone to back up, the real worker. */
    @Test
    fun backupOfNothing_saysNoItems() {
        assertThat(afterBackup(realBackup())).isEqualTo("FINISHED_BACKUP 0 of 0: Done, $noItems")
    }

    /** AC-3: a limit of two and three new SMS, the real worker. */
    @Test
    fun backupThatStopsAtTheLimit_saysSo() {
        for (n in 0L..2L) harness.sms.add(SmsFixture.D + n * 1000, PHONE, "sms $n")
        harness.setMaxItemsPerSync(2)
        assertThat(afterBackup(realBackup())).isEqualTo(
            "FINISHED_BACKUP 2 of 2: Done, ${context.getString(R.string.status_backup_done_details_max_per_sync, 2)}")
    }

    /** AC-4: a success without any data. */
    @Test
    fun backupResultWithoutData_saysNoItems() {
        assertThat(afterBackup(ending(ListenableWorker.Result.success()))).isEqualTo("FINISHED_BACKUP 0 of 0: Done, $noItems")
    }

    /** AC-5: a failed backup is shown as before, whatever its data holds (a MailException is shown as "Error"). */
    @Test
    fun failedBackup_isStillAnError() {
        val result = ListenableWorker.Result.failure(workDataOf(BackupWorker.PROGRESS_KEY_BACKED_UP to 3))
        assertThat(afterBackup(ending(result))).isEqualTo("ERROR 0 of 0: ${context.getString(R.string.status_unknown_error)}, " +
            context.getString(R.string.status_unknown_error_details, context.getString(R.string.status_unknown_error)))
    }

    /**
     * AC-7: three SMS on the server, one of them already on the phone, the real worker. The number of
     * duplicates is taken as the state has it: RestoreWorker does not report it, so it is 0 today.
     */
    @Test
    fun restoreOfTwoSms_saysTwoItems() {
        harness.sms.add(SmsFixture.D, PHONE, "sms 0")
        val transport = RecordingTransport().apply { restoreItems = (0L..2L).map { n -> ContentValues().apply {
            put("date", SmsFixture.D + n * 1000); put("address", PHONE); put("body", "sms $n"); put("type", SmsFixture.INBOX); put("read", 1)
        } } }
        assertThat(afterRestore(realRestore(transport))).isEqualTo("FINISHED_RESTORE 2 of 3: Done, ${restored(2)}")
    }

    /** AC-7: with both kinds of restore switched off the real worker's result has no counts. */
    @Test
    fun restoreResultWithoutCounts_saysZeroItems() {
        PreferenceManager.getDefaultSharedPreferences(context).edit()
            .putBoolean("restore_sms", false).putBoolean("restore_calllog", false).commit()
        assertThat(afterRestore(realRestore(RecordingTransport()))).isEqualTo("FINISHED_RESTORE 0 of 0: Done, ${restored(0)}")
    }

    // ---- Helpers ------------------------------------------------------------------------------------

    private val noItems get() = context.getString(R.string.status_backup_done_details_noitems)

    private fun backedUp(n: Int) = context.resources.getQuantityString(R.plurals.status_backup_done_details, n, n)

    private fun restored(n: Int) = context.resources.getQuantityString(R.plurals.status_restore_done_details, n, n,
        (repository.state.value as RestoreState).duplicateCount)

    /** The state the screen was given, its counts, and the two lines of the row, after a backup started on the screen. */
    private fun afterBackup(worker: (Context, WorkerParameters) -> ListenableWorker): String {
        viewModel(worker).startBackup(BackupType.MANUAL)
        waitForTheEnd()
        return shownBackup()
    }

    private fun shownBackup(): String {
        val state = repository.state.value as BackupState
        return "${state.state} ${state.currentSyncedItems} of ${state.itemsToSync}: ${lines()}"
    }

    private fun afterRestore(worker: (Context, WorkerParameters) -> ListenableWorker): String {
        viewModel(worker).startRestore()
        waitForTheEnd()
        val state = repository.state.value as RestoreState
        return "${state.state} ${state.actualRestoredCount} of ${state.itemsToRestore}: ${lines()}"
    }

    private fun lines() = listOf(R.id.status_label, R.id.details_sync_label)
        .joinToString(", ") { view.findViewById<TextView>(it).text }

    private fun idle() = shadowOf(Looper.getMainLooper()).idle()

    /** A run that does not end in time fails here, by name. */
    private fun waitForTheEnd() {
        waitUntil { repository.state.value.isFinished }
        assertWithMessage("the run has ended within the limit; state: " + repository.state.value)
            .that(repository.state.value.isFinished).isTrue()
    }

    /**
     * Runs the main thread's tasks until [reached], for three times TURN_LIMIT_MS at most: the first test
     * of a process also loads the worker's classes in here. It says nothing when the time runs out; what
     * follows judges.
     */
    private fun waitUntil(reached: () -> Boolean) {
        val end = System.nanoTime() + 3 * TURN_LIMIT_MS * 1_000_000
        idle()
        while (!reached() && System.nanoTime() < end) {
            Thread.sleep(10)
            idle()
        }
    }

    /** The view model over the real scheduler and the test library's WorkManager, whose only worker is [worker]. */
    private fun viewModel(worker: (Context, WorkerParameters) -> ListenableWorker): MainViewModel {
        val factory = object : WorkerFactory() {
            override fun createWorker(appContext: Context, workerClassName: String, workerParameters: WorkerParameters) =
                worker(appContext, workerParameters)
        }
        val config = Configuration.Builder()
            .setMinimumLoggingLevel(Log.DEBUG)
            .setExecutor(Executors.newSingleThreadExecutor())
            .setWorkerFactory(factory)
            .build()
        WorkManagerTestInitHelper.initializeTestWorkManager(context, config)
        val secretStore = Mockito.mock(SecretStore::class.java)
        return MainViewModel(context, repository, WorkManagerScheduler(context, Preferences(context), secretStore), secretStore)
    }

    private fun ending(result: ListenableWorker.Result) = { appContext: Context, params: WorkerParameters ->
        object : Worker(appContext, params) {
            override fun doWork() = result
        }
    }

    private fun realBackup(transport: RecordingTransport = RecordingTransport()) = { appContext: Context, params: WorkerParameters ->
        val prefs = Preferences(appContext)
        val authPrefs = AuthPreferences(appContext)
        BackupWorker(appContext, params, prefs, authPrefs, MailTransportFactory { transport },
            ContactAccessor(), WorkerEngineFactory(appContext, prefs, authPrefs))
    }

    private fun realRestore(transport: RecordingTransport) = { appContext: Context, params: WorkerParameters ->
        val prefs = Preferences(appContext)
        val authPrefs = AuthPreferences(appContext)
        RestoreWorker(appContext, params, prefs, authPrefs, MailTransportFactory { transport }, InMemoryCheckpointStore(),
            RestoreInsertInterceptor.NoOp, ContactAccessor(), WorkerEngineFactory(appContext, prefs, authPrefs))
    }

    private companion object {
        const val PHONE = "+15550450001"
    }
}
```

#### T-1 `sdlc/artifacts/build/sprints/sprint-025/BUG-045/evidence/tools/bug045.py`

Blob `3c1a164d44c56b0418b73e2db296d0e1f74a893d`.

```python
"""BUG-045: the fix, the injections and the verdict on a run. From the repository root:
  python -I -X utf8 bug045.py state start|fixed      blobs of the two files, nothing written
  python -I -X utf8 bug045.py fix <WORK>             E-1 to E-4, then the pristine copy
  python -I -X utf8 bug045.py inject <WORK> <id>     one fault, only on the fixed file
  python -I -X utf8 bug045.py restore <WORK>         the pristine copy back
  python -I -X utf8 bug045.py judge RED|FIXED|<id> <test-results-dir>
  python -I -X utf8 bug045.py cover start|end <jacocoTestReport.xml>
  python -I -X utf8 bug045.py retest                 (A2) the test file's edit, T-A2
  python -I -X utf8 bug045.py times <test-results-dir>
Texts are compared with LF; a file keeps the line ends it has. A blob is what Git would store."""
import glob, hashlib, os, sys
import xml.etree.ElementTree as ET

VM = 'app/src/main/java/com/zegoggles/smssync/activity/MainViewModel.kt'
TEST = 'app/src/test/java/com/zegoggles/smssync/activity/FinishedRunScreenTest.kt'
CLASS = 'com.zegoggles.smssync.activity.FinishedRunScreenTest'
START, FIXED, TESTBLOB = '73d7ecba4fe976b250bdef001080525dc40fabd9', 'b70e0d004e177af6b3167c934e5537b9e0150324', '058d5e90d46e5d6e30f244afd651e673aeead9fd'

B_OLD = '''                BackupState(SmsSyncState.FINISHED_BACKUP, 0, 0, backupType, null, null)
'''
B_NEW = '''                BackupState(SmsSyncState.FINISHED_BACKUP,
                    workInfo.outputData.getInt(BackupWorker.PROGRESS_KEY_BACKED_UP, 0),
                    workInfo.outputData.getInt(BackupWorker.PROGRESS_KEY_ITEMS_TO_SYNC, 0),
                    backupType, null, null)
'''
F_OLD = '''                BackupState(SmsSyncState.ERROR, 0, 0, backupType, null,
                    MailException("BackupWorker failed"))
'''
R_OLD = '''                RestoreState(SmsSyncState.FINISHED_RESTORE, 0, 0, 0, 0, null, null)
'''
R_NEW = '''                RestoreState(SmsSyncState.FINISHED_RESTORE,
                    workInfo.outputData.getInt(RestoreWorker.PROGRESS_KEY_CURRENT_ITEM, 0),
                    workInfo.outputData.getInt(RestoreWorker.PROGRESS_KEY_ITEMS_TO_RESTORE, 0),
                    workInfo.outputData.getInt(RestoreWorker.PROGRESS_KEY_RESTORED_COUNT, 0),
                    0, null, null)
'''
TEST_A1 = 'aaccd8d405c20d1fe622b42e4722df31fcf1f314'
RETEST = [
    ('''import com.google.common.truth.Truth.assertThat
''', '''import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
'''),
    ('''    private fun waitForTheEnd() = waitUntil { repository.state.value.isFinished }

    /** Runs the main thread's tasks until [reached], for TURN_LIMIT_MS at most; the assertion then judges. */
''', '''    /** A run that does not end in time fails here, by name. */
    private fun waitForTheEnd() {
        waitUntil { repository.state.value.isFinished }
        assertWithMessage("the run has ended within the limit; state: " + repository.state.value)
            .that(repository.state.value.isFinished).isTrue()
    }

    /**
     * Runs the main thread's tasks until [reached], for three times TURN_LIMIT_MS at most: the first test
     * of a process also loads the worker's classes in here. It says nothing when the time runs out; what
     * follows judges.
     */
'''),
    ('''        val end = System.nanoTime() + TURN_LIMIT_MS * 1_000_000
''', '''        val end = System.nanoTime() + 3 * TURN_LIMIT_MS * 1_000_000
'''),
]
EDITS = [
    ('''     * Mirrors SmsBackupService.mapWorkInfoToBackupState().
''', '''     * BUG-045: the counts of a finished run are in the worker's result (none there: 0), not in its progress.
'''),
    (B_OLD, B_NEW),
    ('''     * Mirrors SmsRestoreService.mapWorkInfoToRestoreState().
''', '''     * BUG-045: as for a backup, the counts of a finished run are in the worker's result. RestoreWorker
     * does not report duplicates, so their number stays 0.
'''),
    (R_OLD, R_NEW),
]
FAULTS = {
    'M-1': (B_NEW, B_OLD),
    'M-2': (B_NEW, B_NEW.replace('outputData', 'progress')),
    'M-3': (B_NEW, B_NEW.replace('BACKED_UP', '#').replace('ITEMS_TO_SYNC', 'BACKED_UP').replace('#', 'ITEMS_TO_SYNC')),
    'M-4': (B_NEW, B_NEW.replace('BACKED_UP, 0', 'BACKED_UP, -1')),
    'M-5': (R_NEW, R_OLD),
    'M-6': (R_NEW, R_NEW.replace('RESTORED_COUNT', 'CURRENT_ITEM')),
    'M-7': (R_NEW, R_NEW.replace('RESTORED_COUNT, 0', 'RESTORED_COUNT, -2')),
    'M-8': (F_OLD, F_OLD.replace('ERROR, 0', 'ERROR, workInfo.outputData.getInt(BackupWorker.PROGRESS_KEY_BACKED_UP, 0)')),
}
INJECTED = {
    'M-1': '923212e0e4d1fa7548d15da052825f3d8254975a', 'M-2': 'd9ab8d1f01b08f074a46b45896ab3d11cc6b26ae',
    'M-3': '4424c58a7ef9c84eb69fe5a495d3fa76c7b1105d', 'M-4': '3277ecb24642483d7a20c213192330de9deca54d',
    'M-5': '3af51735bb30830ab2d13032097efbddf3ab0430', 'M-6': 'f0464839cd9f9802873cdc089627ba8a67cbbf41',
    'M-7': '0dee370ef3d4e62ef13e7393d896bdf40cc2f815', 'M-8': '9b23c2a791b95f8ddbb6c0a1a0533f7a24517fe3',
}
ONE, TWO, LIMIT = 'backupOfOneSms_saysOneItem', 'backupResultWithTwoDifferentCounts_showsTheItemsBackedUp', 'backupThatStopsAtTheLimit_saysSo'
PAIR, FAILED = 'backupOfTwoSms_showsOneOfTwo_thenTwoItems', 'failedBackup_isStillAnError'
NODATA, REST, RESTNO = 'backupResultWithoutData_saysNoItems', 'restoreOfTwoSms_saysTwoItems', 'restoreResultWithoutCounts_saysZeroItems'
ALL = {ONE, TWO, PAIR, LIMIT, NODATA, REST, RESTNO, FAILED, 'backupOfNothing_saysNoItems'}
NONE = 'FINISHED_BACKUP 0 of 0: Done, There were no items to backup.'
ZERO = 'FINISHED_RESTORE 0 of 0: Done, Successfully restored 0 items (0 dups).'
BACKUPS = {ONE: NONE, TWO: NONE, PAIR: NONE, LIMIT: NONE}
# run -> the tests that must fail, each with what it must have seen instead; every other test must pass
WANT = {
    'RED': {**BACKUPS, REST: ZERO}, 'FIXED': {}, 'M-1': BACKUPS, 'M-2': BACKUPS,
    'M-3': {TWO: 'FINISHED_BACKUP 5 of 3: Done, Successfully backed up 5 items.'},
    'M-4': {NODATA: 'FINISHED_BACKUP -1 of 0: Done, Maximum of -1 items per backup reached. Restart backup to continue.'},
    'M-5': {REST: ZERO},
    'M-6': {REST: 'FINISHED_RESTORE 3 of 3: Done, Successfully restored 3 items (0 dups).'},
    'M-7': {RESTNO: 'FINISHED_RESTORE -2 of 0: Done, Successfully restored -2 items (0 dups).'},
    'M-8': {FAILED: 'ERROR 3 of 0: Error, Error during backup/restore:\nError'},
}


def lines(text):
    pairs = [x.partition('-') for x in text.split()]
    return {n for a, _, b in pairs for n in range(int(a), int(b or a) + 1)}


# Lines of package activity that no test covers. START: the state with 295 of 1016; TEN: the ten ruled lines (BUG-039, item 4).
START_MISSED = lines('149-151 176-177 179-180 182-185 187-189 191 214 223-231 233-235 237-239 248 250-251 262 273-278 287 289 '
                     '291-292 294 296-302 304 309-315 332-334')
TEN = lines('203-206 209 213 246 255-256 266')
# After the change, by reading: lines never covered, and lines covered or not by timing (30 in all).
END = {
    'MainViewModel.kt': (lines('149-151 187-189 214 238 279-281 299-300 302 321-323'), lines('259 269 276-277 304-310 312 317-320')),
    'StatusPreference.java': (lines('130-131 155-156 163 214-218 220-221 268-269 277 279-283 299 301-304 306-310 312-313 315-316 318 321 '
                                    '324 326-327 329 331 334-336 394-395 411 413 418-423 468-469 471-474 476-485 487 560'),
                              lines('201-208 339-342 402-403')),
}
SURE = lines('248-251 293-297')   # the two finished branches


def read(path):
    return open(path, 'rb').read()


def blob(data):
    data = data.replace(b'\r\n', b'\n')
    return hashlib.sha1(b'blob %d\0' % len(data) + data).hexdigest()


def must(path, wanted):
    found = blob(read(path)) if os.path.exists(path) else 'absent'
    print('ok ' if found == wanted else 'BAD', found, path)
    if found != wanted:
        sys.exit(1)


def swap(pairs, path=VM):
    data = read(path)
    crlf = b'\r\n' in data
    text = data.decode('utf-8').replace('\r\n', '\n')
    for old, new in pairs:
        if text.count(old) != 1:
            sys.exit(f'BAD old text found {text.count(old)} times, nothing written:\n{old}')
        text = text.replace(old, new)
    open(path, 'wb').write((text.replace('\n', '\r\n') if crlf else text).encode('utf-8'))


def cover(when, report):
    package = next(p for p in ET.parse(report).getroot().iter('package') if p.get('name') == 'com/zegoggles/smssync/activity')
    count = next(c for c in package.findall('counter') if c.get('type') == 'LINE')
    covered = int(count.get('covered'))
    print(f"activity {covered}/{covered + int(count.get('missed'))}" + (' (range by the plan: 390 to 420 of 1023)' if when == 'end' else ''))
    missed = {s.get('name'): {int(n.get('nr')) for n in s.iter('line') if n.get('ci') == '0'} for s in package.iter('sourcefile')}
    for name, (never, timing) in END.items():
        print(name, 'missed:', *sorted(missed[name]))
        if when == 'end':
            print('  of the timing set:', *sorted(missed[name] & timing), '| not named by the plan:', *sorted(missed[name] - never - timing))
    if when == 'start':
        more = missed['MainViewModel.kt'] - START_MISSED
        print('MainViewModel.kt beyond the 295 state:', *sorted(more))
        bad = more - TEN
    else:
        bad = missed['MainViewModel.kt'] & SURE
    print('RESULT cover', when, 'OK' if not bad else f'NOT OK {sorted(bad)}')
    sys.exit(1 if bad else 0)


def seen_text(text):
    """How Truth prints the value a test has seen: a text of several lines stands indented below its label."""
    return 'but was:\n    ' + text.replace('\n', '\n    ') if '\n' in text else 'but was : ' + text


def judge(run, results):
    want, bad, seen = WANT[run], 0, set()
    files = glob.glob(os.path.join(results, f'TEST-{CLASS}.xml'))
    for case in (ET.parse(files[0]).getroot().iter('testcase') if files else ()):
        name = case.get('name')
        seen.add(name)
        fault = case.find('failure') if case.find('failure') is not None else case.find('error')
        text = '' if fault is None else (fault.get('message') or '') + (fault.text or '')
        good = (fault is None) if name not in want else seen_text(want[name]) in text
        bad += not good
        print('ok ' if good else 'BAD', 'passed' if fault is None else 'failed', name)
        if fault is not None:
            print('      ' + '\n      '.join(text.split('\n\tat ')[0].strip().splitlines()[:8]))
    if seen != ALL:
        bad += 1
        print('BAD cases missing or unknown:', sorted(seen ^ ALL))
    print(f'RESULT run={run} cases={len(seen)} expected-failures={len(want)}', 'matches' if not bad else 'DOES NOT MATCH')
    sys.exit(1 if bad else 0)


def times(results):
    suite = ET.parse(os.path.join(results, f'TEST-{CLASS}.xml')).getroot()
    print(f"class {suite.get('time')} s, {suite.get('tests')} tests")
    for case in suite.iter('testcase'):
        print(f"  {case.get('time')} s {case.get('name')}")


cmd = sys.argv[1]
if cmd == 'judge':
    judge(sys.argv[2], sys.argv[3])
elif cmd == 'cover':
    cover(sys.argv[2], sys.argv[3])
elif cmd == 'times':
    times(sys.argv[2])
elif cmd == 'retest':
    must(VM, FIXED)
    must(TEST, TEST_A1)
    swap(RETEST, TEST)
    must(TEST, TESTBLOB)
elif cmd == 'state':
    must(TEST, TESTBLOB)
    must(VM, {'start': START, 'fixed': FIXED}[sys.argv[2]])
else:
    copy = os.path.join(sys.argv[2], 'MainViewModel.kt.fixed')
    if cmd == 'fix':
        must(VM, START)
        swap(EDITS)
        must(VM, FIXED)
        open(copy, 'wb').write(read(VM))
    elif cmd == 'inject':
        must(VM, FIXED)
        must(copy, FIXED)
        swap([FAULTS[sys.argv[3]]])
        must(VM, INJECTED[sys.argv[3]])
    elif cmd == 'restore':
        must(copy, FIXED)
        open(VM, 'wb').write(read(copy))
        must(VM, FIXED)
    else:
        sys.exit('unknown command')
```

## 4. Tests

**The way in.** Not by reflection into the private mapping, but as `WaitingBackupScreenTest` does: `MainViewModel.startBackup` / `startRestore`, the real `WorkManagerScheduler`, WorkManager's test library, the view model's observer, the app's repository, the bound row. Six tests run the **real worker** over the existing fixtures. Three use a stand-in worker that returns a fixed result: two different counts, no data, a failure with a count in its data; a real `MANUAL` run does not produce these on demand. Expected texts come from the resources.

**Is it deterministic?** By reading, yes: a test waits until the state is a finished one (30 s at most, A2) and asserts only then; a run that has not ended by then fails by name; the end state is the last thing the observer publishes, and intermediate states are not asserted, with one exception. The way up to a cancelled `MANUAL` run is proved by `WaitingBackupScreenTest`; **an observed success has never run in this project's tests, so the red run is its first trial** (row D3). Cost: nine small Robolectric tests; no sleep decides a result. **If every run hangs,** the class has ten waits (the held test has two) of 30 s: five minutes, and the start. The gate of the held test waits 120 s, so it does not give up first.

**The held backup** (`backupOfTwoSms_…`). `RecordingTransport.beforeAppend` lets the first upload pass and holds the second at a `Gate`. Before the second upload the worker has published "BACKUP, 1 of 2" and waited until that was stored, so while it stands at the gate this is the last word, and merged updates cannot swallow it. Why the held thread blocks nobody (read in the byte code): the worker runs on a thread of the coroutines' default pool, not inside WorkManager's serial executor, which others use to deliver the state. The gate is opened in `finally`, and both texts are asserted only after the end, so also a failing test leaves no backup and no turn behind. `TurnBench` is not used and not needed: this backup is WorkManager's, and no second one waits.

Each test compares one text: state, the two counts, headline and details.

| Test | Criterion | Worker | Today |
|------|-----------|--------|-------|
| `backupOfOneSms_saysOneItem` | AC-1 | real | **Fails:** expected `FINISHED_BACKUP 1 of 1: Done, Successfully backed up 1 item.`, but was `FINISHED_BACKUP 0 of 0: Done, There were no items to backup.` |
| `backupResultWithTwoDifferentCounts_showsTheItemsBackedUp` | AC-1, IC-1 | stand-in: 3 and 5 | **Fails:** expected `… 3 of 5: Done, Successfully backed up 3 items.`, but was as above |
| `backupOfTwoSms_showsOneOfTwo_thenTwoItems` | AC-5 (running), AC-1 | real, held | Its first half is a guard: "BACKUP 1 of 2: Backing up, Backed up 1/2 items… (SMS)" is right today. **Fails in its second half:** expected `… 2 of 2: Done, Successfully backed up 2 items.`, but was as above |
| `backupThatStopsAtTheLimit_saysSo` | AC-3 | real, limit 2, three SMS | **Fails:** expected `… 2 of 2: Done, Maximum of 2 items per backup reached. Restart backup to continue.`, but was as above |
| `restoreOfTwoSms_saysTwoItems` | AC-7 | real, three SMS on the server, one already on the phone | **Fails:** expected `FINISHED_RESTORE 2 of 3: Done, Successfully restored 2 items (0 dups).`, but was `FINISHED_RESTORE 0 of 0: Done, Successfully restored 0 items (0 dups).` |
| `backupOfNothing_saysNoItems` | AC-2 | real | Guard: a real zero looks the same before and after. No injection fails it |
| `backupResultWithoutData_saysNoItems` | AC-4 | stand-in, no data | Guard of the default; fails under M-4 |
| `failedBackup_isStillAnError` | AC-5 | stand-in, a failure whose data holds a count | Guard: the branch is not touched; fails under M-8 |
| `restoreResultWithoutCounts_saysZeroItems` | AC-7 | real, both restore types off | Guard of the default; fails under M-7 |

The restore test takes the number of duplicates from the state, so it does not fix today's 0 as right (SC-1). AC-5's other half: `WaitingBackupScreenTest` asserts the waiting state in full, and of the cancelled one the state and headline (it leaves the details line out on purpose). The first half of the held test has no injection of its own. Only read, in the diff: the restore's failed, cancelled and running branches.

**Existing tests the change could turn red** (search in `app/src/test` for finished states, "no items", `startBackup`, `startRestore`, `outputData`; there is no `androidTest`): none. `WaitingBackupScreenTest` ends in "Canceled"; `EncryptionDegradedGateTest` asserts only that no encryption error appears; `StatusPreferenceTest`, `BackupStateCoverageTest`, `RestoreStateTest`, `StateTest` build states themselves; the worker tests read the workers' results, which stay. All are right as they stand.

### Injections (one at a time, on the fixed file; each run is the new class only)

| Id | Fault | Must fail | and must have seen |
|----|-------|-----------|--------------------|
| M-1 | The backup's literal `0, 0` back (the defect) | the four backup tests that fail first | "0 of 0 … no items" |
| M-2 | The backup's counts from `workInfo.progress` | the same four | the same: progress is deleted at the end |
| M-3 | The backup's two keys swapped | `…TwoDifferentCounts…` | `5 of 3`, "5 items". With the real worker both counts are equal |
| M-4 | Default -1 for the items backed up | `backupResultWithoutData…` | `-1 of 0`, "Maximum of -1 items per backup reached…" |
| M-5 | The restore's literal zeros back | `restoreOfTwoSms…` | "0 of 0 … 0 items" |
| M-6 | The restored number from `PROGRESS_KEY_CURRENT_ITEM` | `restoreOfTwoSms…` | `3 of 3`, "3 items" |
| M-7 | Default -2 for the restored number | `restoreResultWithoutCounts…` | `-2 of 0`, "-2 items" |
| M-8 | The first `0` of the backup's failed branch read from `outputData` | `failedBackup_isStillAnError` | `ERROR 3 of 0: …` instead of `ERROR 0 of 0: …` |

Not detected, and harmless: the restore's current and total number swapped. Both are equal at the end of a run that started at its beginning, and no text of a finished restore shows them.

Not detected, and visible: a wrong number of duplicates. The restore tests take it from the state, so that today's 0 is not fixed as right; that it is the literal 0 is read in the diff. The record for SC-1 must bring a test with a fixed number.

## 5. Steps

### 5.0 This block opens every shell call (from the repository root)

```bash
unset MSYS_NO_PATHCONV
W=sdlc/artifacts/build/sprints/sprint-025/BUG-045; E=$W/evidence; TL=$E/tools
T=sdlc/artifacts/build/sprints/sprint-020/U-063/evidence/tools      # read-only: sanitize.py, junit_totals.py, jacoco_pkgs.py
R=app/build/test-results/testDebugUnitTest; JX=app/build/reports/jacoco/jacocoTestReport/jacocoTestReport.xml
WORK="<the work folder the brief names>"; L=$WORK/logs              # raw logs, pristine copy; never named in a repository file
bug() { python -I -X utf8 $TL/bug045.py "$@"; }
san() { rm -f "$2"; python -I -X utf8 $T/sanitize.py "$@"; echo "san-exit=$?"; }
ref() { if grep -nE 'HTTP[^ ]* (403|429)|status code (403|429)|Too Many Requests|Could not (GET|HEAD)|[Rr]ate.?limit' "$L/$1.log"; then echo "refusal=YES: row D7"; else echo "refusal=none"; fi; }
# A2: judge and gate also save Gradle's own time, the refusal check and the per-test times; the evidence of session 1 was made without that.
gate() { rm -rf app/build/test-results/testDebugUnitTest app/build/reports/jacoco/jacocoTestReport/jacocoTestReport.xml
  ./gradlew --console=plain :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification :app:jacocoTestReport > "$L/$1.log" 2>&1; echo "exit=$?" >> "$L/$1.log"; tail -n 1 "$L/$1.log"; ref "$1"
  python -I -X utf8 $T/junit_totals.py $R | tee $E/$1-totals.txt; python -I -X utf8 $T/jacoco_pkgs.py $JX > $E/$1-coverage.txt; grep -E 'smssync\.(activity|preferences|service) ' $E/$1-coverage.txt; }
tests() { local n=$1; shift; rm -rf app/build/test-results/testDebugUnitTest
  ./gradlew --console=plain :app:testDebugUnitTest "$@" > "$L/$n.log" 2>&1; echo "exit=$?" >> "$L/$n.log"; tail -n 1 "$L/$n.log"; ref "$n"; }
judge() { { grep -E '^BUILD |^exit=' "$L/$2.log"; ref "$2"; bug judge "$1" $R; echo "judge-exit=$?"; bug times $R; } > "$L/$2-cases.log" 2>&1; san "$L/$2-cases.log" "$E/$2.txt"; cat "$E/$2.txt"; }
lines() { bug cover "$1" $JX > "$E/$2-lines.txt" 2>&1; echo "cover-exit=$?" >> "$E/$2-lines.txt"; cat "$E/$2-lines.txt"; }
ONLY="--tests com.zegoggles.smssync.activity.FinishedRunScreenTest"
```

- One Gradle run at a time, in the foreground, tool timeout 600000 ms, never with `MSYS_NO_PATHCONV` set. If the harness moves it to the background, wait for the notice. **Never `--refresh-dependencies` or `--write-verification-metadata`.** A repository's refusal ends the session.
- **Never the programs `diff` or `cmp`**; `git diff` and `git diff --no-index` are fine. No `unzip`/`zipinfo` (Python `zipfile`); `javap` only by a JDK's full path; `command ls -1`; Python writes CRLF in text mode.
- No commit, `git stash`, `reset`, `checkout` or `restore`. No process is stopped that this session did not start. No user-profile path, user name, host name or e-mail address in a repository file.
- The framework's hooks change the bug record's front matter, its row in `sprint-plan.md` and `sdlc/.skill-context.json`. Not the developer's; never edited back.

### I0 — Start (run 1)

```bash
mkdir -p "$L" $TL
python -I -X utf8 -c "
import re, sys
t = open(sys.argv[1], encoding='utf-8', newline='').read().replace('\r\n', '\n')
for p, b in re.findall(r'^#### [FT]-1 \x60([^\x60]+)\x60\n.*?^\x60{3}\w+\n(.*?)^\x60{3}$', t, re.S | re.M):
    p = p if p.startswith('sdlc') else sys.argv[2] + '/FinishedRunScreenTest.kt'
    open(p, 'wb').write(b.encode()); print(p.split('/')[-1])
" $W/plan.md "$WORK"
{ git rev-parse HEAD; git status --porcelain --untracked-files=all -- app k9mail-vendored build.gradle settings.gradle gradle; echo "porcelain-end"
git hash-object app/src/main/java/com/zegoggles/smssync/activity/{MainViewModel.kt,StatusPreference.java} app/src/main/java/com/zegoggles/smssync/service/{BackupWorker,RestoreWorker}.kt
git hash-object --no-filters "$WORK/FinishedRunScreenTest.kt" $TL/bug045.py
git grep -h "@Test" HEAD -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"; ./gradlew --status; } > "$L/I0-start.log" 2>&1; san "$L/I0-start.log" $E/I0-start.txt; cat $E/I0-start.txt
gate I0; lines start I0
```

Expected: two file names; HEAD, noted as `START`; nothing before `porcelain-end`; the four blobs of L1; `058d5e90d46e5d6e30f244afd651e673aeead9fd`, `3c1a164d44c56b0418b73e2db296d0e1f74a893d`; `1049`; no daemon `BUSY`. Gate: `exit=0`, `refusal=none`, `files=106 tests=1049 failures=0 errors=0 skipped=2`; `activity` **285 to 295 of 1016** (295 or 294 so far), `preferences` 481 or 476 of 574, `service` 1474 of 1645. `lines`: `RESULT cover start OK`, `cover-exit=0`: every line of `MainViewModel.kt` missed beyond the 295 state is one of the ten ruled ones (`:203-206`, `:209`, `:213`, `:246`, `:255`, `:256`, `:266`). (The test file waits in `WORK`, so that the baseline gate runs without it.) **Begin the implementation log now.**

### I1 — Red (run 2)

```bash
cp "$WORK/FinishedRunScreenTest.kt" app/src/test/java/com/zegoggles/smssync/activity/FinishedRunScreenTest.kt
bug state start; tests I1-red $ONLY; judge RED I1-red
```

Expected: two `ok`; `exit=1`; nine cases, five failed with the texts of section 4, `RESULT run=RED cases=9 expected-failures=5 matches`, `judge-exit=0`.

### I2 — The fix, and the whole suite before any injection (run 3)

```bash
bug fix "$WORK"; bug state fixed; git diff --numstat -- app; tests I2-suite; judge FIXED I2-suite; python -I -X utf8 $T/junit_totals.py $R
```

Expected: only `ok`; `12 4` for `VM` and no other line; `exit=0`; `RESULT run=FIXED … matches`; **`files=107 tests=1058 failures=0 errors=0 skipped=2`**.

### I3 — Injections (runs 4 to 11), each in one call of its own, `M-1` to `M-8`

```bash
I=M-1; bug inject "$WORK" $I && { tests $I $ONLY; bug restore "$WORK"; judge $I $I; }
```

Expected each time: `ok` lines only (the injected state is checked by its blob, the restored one too), `exit=1`, `RESULT run=M-n … matches`, `judge-exit=0`. After an interrupted call the first command is `bug restore "$WORK"`.

### I4 — End (run 12)

```bash
bug state fixed; gate I4; lines end I4
mkdir -p "$WORK/apk"; cp app/build/outputs/apk/debug/*.apk "$WORK/apk/end-app-debug.apk"; sha256sum < "$WORK/apk/end-app-debug.apk"
{ bug state fixed; git status --porcelain --untracked-files=all -- app k9mail-vendored build.gradle settings.gradle gradle; git diff --numstat -- app
git grep --untracked -h "@Test" -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"; git grep -nE "Sms(Backup|Restore)Service\.map" -- app/src/main; echo "mirrors-end"; } > "$L/I4-final.log" 2>&1; san "$L/I4-final.log" $E/I4-final.txt; cat $E/I4-final.txt
```

Expected: `exit=0`, `refusal=none`, `files=107 tests=1058 failures=0 errors=0 skipped=2`; ` M` for `VM` and `??` for the new test, nothing else; `12 4`; `1058`; nothing before `mirrors-end`.

**Coverage of package `activity`.** The total grows by 7 lines, to **1023** (line tables of both versions compared). **Judged:** `RESULT cover end OK`: none of the nine lines of the two finished branches (`VM:248-251`, `:293-297`) is missed; and the figure is above 295. **Expected: 390 to 420** (A2; `StatusPreferenceFlowHelper.kt:34` is certain in every run and was missing in A1's count. Seen in session 1: 418, with `:269` and `:312` missed). The width is these 30 lines, covered or not by timing because WorkManager's updates are merged:

| File, new line numbers | Lines | What |
|------------------------|-------|------|
| `MainViewModel.kt` | 259, 269, 276, 277 | a backup that runs without progress yet, one that is only enqueued, "login", "calculating" |
| | 304-310, 312, 317-320 | the same for a restore, and "Restoring" |
| `StatusPreference.java` | 201-208 | the row's "Restoring" |
| | 339-342, 402, 403 | the row's "calculating" |

A difference inside this set is noise and never a stop, here, in QA's own run or later. The held test makes the running backup certain (`VM` 260 to 265 and 278 among them, the row's "Backing up", `:249-256`). The restore could be held in the same way (`RestoreInsertInterceptor`), which would leave few of the 30; it was not asked for. The tool also prints missed lines the plan names in neither list, and a figure outside the range can only come from those: written in the log, no stop, because the lists are read and not measured. Of the ten ruled lines (BUG-039, item 4) eight should be covered in every run; `:256` and `:266`, now `:259` and `:269`, stay in the set. `preferences` and `service` as at I0 or above, `preferences` again by its own five lines. No floor (0.10, about 103 lines) and no build file changes.

**The implementation log** (`$W/implementation-log.md`) says: `START`, blobs, totals, coverage, the hash of the saved APK, Gradle runs, rows that fired; per criterion what is shown by a test that was **seen failing** (AC-1, AC-3, the restore; AC-4, the restore's default and the failed backup through M-4, M-7 and M-8), what rests on a **guard** (AC-2, the running backup's display), and what is only **read** (the restore's failed, cancelled and running branches, **the number of duplicates**, the AC-7 table, periodic work, the second tap); AC-6 "not run by the developer". Last:

```bash
grep -rnE '[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+\.[A-Za-z]{2,}|Users[/\\]|AppData' $W/implementation-log.md $E --include='*.txt'; echo "scan-exit=$?"     # 1 = nothing found
```

**Files for the orchestrator's commit:** `VM`; the new test; `$W/implementation-log.md`; `$E/tools/bug045.py`; `$E/I0-{start,totals,coverage,lines}.txt`, `I1-red`, `I2-suite`, `M-1` to `M-8`, `I4-{totals,coverage,lines,final}.txt`.

### I5 — Session 2, Amendment A2 (runs 13 to 15)

The block of 5.0 opens every call, with the work folder of session 1. `VM` is not edited except by the one injection, which is restored.

1. **Start checks, then the tool of this plan and the edit** (no Gradle run):
```bash
{ git rev-parse HEAD; git hash-object $W/plan.md; git hash-object --no-filters $TL/bug045.py
git status --porcelain --untracked-files=all -- app k9mail-vendored build.gradle settings.gradle gradle; echo "porcelain-end"
bug state fixed; echo "state-exit=$?"; [ -s "$WORK/MainViewModel.kt.fixed" ] && echo "pristine-copy=yes"; ./gradlew --status; } > "$L/I5-start.log" 2>&1; cat "$L/I5-start.log"
```
   Expected: HEAD (`a569a1e4…`, or later commits of documents only); the plan's blob as the brief names it; `ad2b1ddecd55cb1e3d6e5b23fa7e08c865332227`; ` M` for `VM` and `??` for the test, nothing else; two `ok` (`aaccd8d4…`, `b70e0d004e177af6b3167c934e5537b9e0150324`: so no fault is applied); `state-exit=0`; `pristine-copy=yes`; no daemon `BUSY`. Row D14.
```bash
python -I -X utf8 -c "
import re, sys
t = open(sys.argv[1], encoding='utf-8', newline='').read().replace('\r\n', '\n')
p, b = re.search(r'^#### T-1 \x60([^\x60]+)\x60\n.*?^\x60{3}\w+\n(.*?)^\x60{3}$', t, re.S | re.M).groups()
open(p, 'wb').write(b.encode()); print(p.split('/')[-1])
" $W/plan.md
{ git hash-object --no-filters $TL/bug045.py; bug retest; echo "retest-exit=$?"; bug state fixed; } >> "$L/I5-start.log" 2>&1
san "$L/I5-start.log" $E/I5-start.txt; tail -n 8 $E/I5-start.txt
```
   Expected: `bug045.py`; `3c1a164d44c56b0418b73e2db296d0e1f74a893d`; `ok` for `VM`, for the test's old blob and for its new one, `058d5e90d46e5d6e30f244afd651e673aeead9fd`; `retest-exit=0`; two `ok`.
2. **The class alone** (run 13): `tests I5-class $ONLY; judge FIXED I5-class`. Expected: `BUILD SUCCESSFUL in …`, `exit=0`, `refusal=none`, `RESULT run=FIXED cases=9 expected-failures=0 matches`, `judge-exit=0`, then the time of the class and of each test. The times are reported, not judged.
3. **The spot check** (run 14), in one call: `I=M-1; bug inject "$WORK" $I && { tests $I-a2 $ONLY; bug restore "$WORK"; judge $I $I-a2; }`. Expected: `ok` lines only; `exit=1`; the four backup tests failed, each with "0 of 0 … no items"; `RESULT run=M-1 cases=9 expected-failures=4 matches`. The entry is `M-1-a2.txt`; session 1's `M-1.txt` stays.
4. **The end gate** (run 15) and the final checks:
```bash
bug state fixed; gate I5-gate; judge FIXED I5-gate; lines end I5-gate
cp app/build/outputs/apk/debug/*.apk "$WORK/apk/end-app-debug.apk"
{ sha256sum < "$WORK/apk/end-app-debug.apk"; bug state fixed; git status --porcelain --untracked-files=all -- app k9mail-vendored build.gradle settings.gradle gradle; git diff --numstat -- app
git grep --untracked -h "@Test" -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"; } > "$L/I5-final.log" 2>&1; san "$L/I5-final.log" $E/I5-final.txt; cat $E/I5-final.txt
```
   Expected: `exit=0`, `refusal=none`, `files=107 tests=1058 failures=0 errors=0 skipped=2`; `RESULT run=FIXED … matches`; `cover end OK`, `activity` 390 to 420 of 1023; two `ok`; ` M` for `VM`, `??` for the test; `12 4`; `1058`. Rows D2, D9, D13. The saved APK replaces session 1's; its hash is in `I5-final.txt`. The production code is the same, but another build may have another hash.
5. **The log** (`$W/implementation-log.md`): a section "Session 2 (Amendment A2)" with the start checks, the edit and its two blobs, the three runs with their evidence files, the per-test times, and one sentence: "The new assertion has not been seen failing; that the results of session 1 stand for the changed file is read from the test's code (plan, Amendment A2)." In the summary table: the plan's new blob, the test's and the tool's new blobs, the new APK hash, "15 (12 and 3)" Gradle runs. The front matter as it then is. **Sentences corrected, old to new:**

| Place | Old | New |
|-------|-----|-----|
| "Regression Results", table | `(range by the plan: 389 to 419)` | `(range: 390 to 420)` |
| "Regression Results", last bullet, whole | "**The upper end of the range is probably 420, not 419.** …" to "… not compared line by line." | "**The range is 390 to 420 of 1023;** the plan said 389 to 419 until its Amendment A2. The 30 named lines are right. The one further line is `StatusPreferenceFlowHelper.kt:34` (a restore's state handed to the row). It is certain in every run, because two tests read the row's text after a restore, so it raises both ends. Inferred here in session 1, confirmed by reading in the code review (S-2)." |
| "Notes", third bullet | "The upper end of the coverage range: see Regression Results. For later work items: 420." | "The coverage range for later work items: 390 to 420 of 1023; the 30 named lines; `StatusPreferenceFlowHelper.kt:34` is certain. See Regression Results." |
| "Test Results", below the first table | - | "Gradle's times in this section, and `refusal=none` after each run, were in session 1 read from the console and the result files, not saved." |
| "Waits", first paragraph, at the end | - | "The limit was 10 s in session 1 and is 30 s since session 2; a wait that runs out now fails by name." |
| "Waits", second paragraph | "How much of it lies inside the test's own 10 s limit was not measured." | "How much of it lies inside the test's wait was not measured; the code review infers about 3 s at most for the end gate (S-1). The 11.4 s, the 5.9 s and the start times of the processes were read from the console and the result files, not saved; the 10.4 s was confirmed by the code review." |
| "What Is Shown", below the table | - | "A backup's count is that of its last attempt: items uploaded before a retry or before a renewed login are not in it (plan, section 2; `BackupWorker.kt:377`)." |

   Then the scan of I4. **Files for the commit, besides those of I4:** `I5-{start,class,gate,gate-totals,gate-coverage,gate-lines,final}.txt`, `M-1-a2.txt`.

## 6. Decision Table (no row is a repair)

| Row | Observation | What the developer does |
|-----|-------------|-------------------------|
| D1 | At I0 another blob, another count, an uncommitted change under the checked paths, a daemon `BUSY` | Stop and report. The figure of `activity` is judged by D2, not here |
| D2 | A gate or the suite fails; another total; a figure at I0 other than those named, or `cover start NOT OK` | Except in D5: stop and report. **No stop:** `activity` between 285 and 295 of 1016 when `cover start` says OK. A failing **existing** test is a stop, never an edit |
| D3 | The red run does not match: a red test passes, a guard fails, another text | Except in D5: **stop and report** the case and its text; nothing is adjusted. A state that is not finished meant in session 1 that the run did not end in time; since A2 that is D13 |
| D4 | An injection does not match | It is restored already (check with `bug state fixed`). Stop and report; no repeat |
| D5 | The only extra failures are class-level ones with no test case run and "Couldn't create lock file … `.robolectric-download-lock`" | Not conclusive: infrastructure. The same step **once** more, its files named with `-r2`. A second occurrence is a stop |
| D6 | The tool prints `BAD`, or `restore` fails | Stop and report. Nothing else runs; never by Git |
| D7 | `refusal=YES`, or a dependency's verification fails | The session ends at once |
| D8 | A log without `exit=`, or a run that reaches the 600000 ms | With a fault injected first `bug restore "$WORK"`, once `./gradlew --status` shows no `BUSY` daemon. Then stop and report |
| D9 | `cover end NOT OK`, or `activity` not above 295 at I4 or I5 | Stop and report. **No stop:** any difference inside the 30 named lines; other missed lines, or a figure outside 390 to 420: into the log with the lines |
| D10 | `sanitize.py` refuses, or the scan finds a line | Leave the file out, stop and report the line numbers |
| D11 | The brief names no work folder | Ask; start nothing |
| D13 | (A2) A failure text "the run has ended within the limit; state: …", "expected to be true" | The run did not end within 30 s; the text names the state it stood in. `judge` prints `BAD` for it in every run, also under M-1, because the planned text is missing. Stop and report the test and the state. No repeat, no longer limit |
| D14 | (A2) At I5 a start blob differs, a fault is still applied, or the work folder has no pristine copy | Stop and report; nothing is edited or repaired |
| D12 | A test passes in one run and fails in another on the same code | Stop and report: a finding, also if a repeat would pass |

## 7. Device Step, AC-6 (orchestrator only, after the reviews)

**Today it is "not run":** `Pixel_9_Pro` has too little free storage to install a build (Record 80: 5 % free, about 322 MB, the install refused). Freeing storage is the owner's. **Only if** `"$ADB" -s $SER shell df /data` (with `MSYS_NO_PATHCONV=1`) shows at least 1 GB available (this plan's own cautious figure) does the step begin; otherwise the record is that output and "not run: storage".

Only `Pixel_9_Pro`, never `Pixel_10_Pro`. No system setting, no uninstall, no clearing of app data. `OW` is a new empty folder outside the repository. The shell block, `ui` and `tap` are those of `U-083/plan.md`, section 9a.

1. Copy `apk/end-app-debug.apk` from the work folder to `OW`; its hash is the log's. `"$ADB" -s $SER install -r "$OW/end-app-debug.apk"; "$ADB" -s $SER shell sync; "$ADB" -s $SER shell sleep 10` → `Success`.
2. Open the app, `tap "Backup"`, wait until `ui text "Done"` finds one node: nothing is left to back up. A confirmation dialog: "not run: confirmation is on".
3. One SMS and the backup, then the reading:
   ```text
   D3=$(dt); echo "D3=$D3"; mark MARK-3; "$ADB" -s $SER emu sms send 5550100 "BUG-045 test"; "$ADB" -s $SER shell sleep 4; tap "Backup"; "$ADB" -s $SER shell sleep 20
   for l in "Done" "Successfully backed up 1 item." "There were no items to backup."; do echo "$l: $(ui text "$l")"; done
   log three "$D3" MARK-3; n three one 'BackupWorker: backup complete, backedUp=1([^0-9]|$)'; n three uploads 'BackupWorker: backup complete, backedUp='; n three nothing 'BackupWorker: nothing to backup'
   ```
   As in U-083's section 9a a log reading counts only with `mark=1` (else "not conclusive: the log is not complete"), and `crash` above 0 is a fail. `ui text` prints two numbers for exactly one node, `found=0` for none.

| Seen | Outcome |
|------|---------|
| "Done" once, "Successfully backed up 1 item." once, "no items" absent, log `backedUp=1` | **Observed:** AC-6 is met |
| Log `backedUp=1` for the manual run, but not that text | **Fail**, a finding |
| "No items" and the log says that an automatic backup took the SMS; or `backedUp` above 1 | Not conclusive; once more with one further SMS, then "not run" |
| No `backup complete` or `nothing to backup` line since `D3` (the tap did not register, or the run has not ended; the screen then still shows step 2's text or "Working") | Read the screen and the log once more after 60 s; then not conclusive, recorded as "not run" |

4. `rm -f "$OW/ui.xml" "$OW/ui.txt"` and the raw log after the extract is written; before any shutdown `sync` and `sleep 10`. **Record:** `$E/device-check.txt`, through `sanitize.py`: date, device, SDK level, APK hash, the counts of the labels, the fixed log lines, the outcome. Nothing else of the screen or the log goes in.

## 8. Risks

| # | Risk | Answer |
|---|------|--------|
| R1 | The first observed success in Robolectric behaves otherwise than read | The red run shows it before the fix; D3 |
| R2 | Some lines of `activity` depend on timing | 30, named in I4; the judgement rests on nine certain lines, and the gate's floor is far away |
| R3 | "Successfully restored N items (0 dups)." is read as "no duplicates" | As before; SC-1 |
| R4 | The limit text at exactly the limit surprises | Existing rule of the text, stated; the owner has no limit |
| R5 | A tap directly after a finished run shows the old count | WorkManager cannot deliver the last run's result (inferred, section 1). The row itself keeps the last text, count included, until the new run reports its first progress or its end; before this change it kept "no items" in the same way. Accepted |

## 9. Scope Concerns (decided by ruling 188, 2026-12-24: all as recommended)

The orchestrator raises one low bug record for SC-1, SC-2 and SC-5 at the close; they go to the later screen story (PO-P). SC-3 is settled, SC-4 is not part of this work item. The restore's correction inside this work item is accepted.

| # | Concern | Recommendation |
|---|---------|----------------|
| SC-1 | The restore's "(M dups)" is always 0, also when rows already on the phone were passed over. `RestoreWorker` does not return the number, and it cannot be derived safely: after a resumed restore the current item counts rows of earlier attempts. It needs a new key in the worker's result. Section 2 has the limits of the restored number itself (BUG-036, BUG-040) | Not here (IC-1's spirit, and `RestoreWorker` unchanged). A small bug record, best built with the later screen story (PO-P). It must bring a test with a fixed number of duplicates |
| SC-2 | A **cancelled** backup always says "0/0 items successfully backed up.", a cancelled restore "0/0 items successfully restored.", also when items were uploaded or restored: the same kind of literal | AC-5 says unchanged. Hand it to the PO-P story |
| SC-3 | "An automatic backup finishing while the screen is open" (the record's "Not verified") | Settled by reading: such a backup is not observed; nothing is shown. PO-P changes that |
| SC-4 | BUG-032, item 4: a failed automatic backup is shown nowhere; a manual backup that could not read the SMS still says "no items" | Not this work item. After it, "no items" means "nothing was uploaded", no longer "a backup finished" |
| SC-5 | After a Skip the row says "Done" and "There were no items to backup." | True, since nothing was uploaded, but poorly worded. Leave it; PO-P may take it |

## 10. Hand-Overs

- **U-085 (next):** `VM` is now `b70e0d004e177af6b3167c934e5537b9e0150324`; `BackupWorker.kt` and its result are unchanged, so its start blobs hold. The suite starts at 1058 tests. `activity` of 1023 lines; the covered figure varies between runs by up to 30 lines, those named in I4 (range 390 to 420), so U-085 judges it against the range or by the named lines (`bug045.py cover end` lists them) and never stops on a difference from I4's figure. Whatever U-085 changes in how many rows a run takes shows in the text at once, because the count is now real. If it adds a way out with success for a `MANUAL` run, it must return both counts; without data the screen says "no items".
- **The later story on what the screen shows (PO-P; Record 80):** SC-1, SC-2, SC-5; an automatic run can end in success **without data** because auto backup was off (that is not "no items"); a regular backup is periodic and never shows as `SUCCEEDED` nor keeps its output, so its count needs another way (its progress, or a stored value); the row drops all background types (`StatusPreference.java:234`).
- **QA's own run of this work item:** the same range, 390 to 420 of 1023, and the same 30 lines. A difference from I4's figure inside the named set is noise and never a stop.
- **BUG-039, item 4:** eight of the ten lines should be covered in every run; the timing-dependent set of the package is now the 30 lines named in I4, range 390 to 420 of 1023 (`StatusPreferenceFlowHelper.kt:34` is certain and not in the set), and a difference inside it is noise and never a stop.
- **U-073 (raises WorkManager):** that a finished one-time run keeps its output data and not its progress, and that state and output arrive together, was read at WorkManager 2.9.1. `FinishedRunScreenTest` is the test that would move.
- **Neighbours of the restore's number:** BUG-036 (a restore that loses its connection still ends as a success) and BUG-040 (the app is ended when the SMS role is given back; a leftover checkpoint leaves messages out).
- **The orchestrator carries, from the reviews after the build:** (S-3) into the note of BUG-045's record, where ruling 188 names only the restore, and into the low bug record of ruling 188: a backup's count covers only its last attempt, after a retry and after a renewed login. (O-1) Into BUG-036 or BUG-040: if the app loses the default-SMS role during a restore, a rejected insert could be counted as one restored item (`RestoreWorker.kt:461-463`; general knowledge, not verified). (O-2) Into the low bug record: the limit is read when the text is made, so a limit set later to exactly the last count turns "Successfully backed up N items." into the limit text (`StatusPreference.java:347`). The security review's SR-1 is a bug record of its own.
- **The orchestrator carries, from the plan gates:** that BUG-040 names only the restore although an observer lost with its activity concerns the backup too (C-4); the contract reviewer's R-1 (a sentence in CNTR-MODERNIZATION-004 on what a success carries) and R-3 (two older untrue sentences) for a later change record and documentation pass.

## 11. Criteria, Contracts, Quality

| Criterion | Where |
|-----------|-------|
| AC-1, AC-3, IC-1 | E-2; the four backup tests that fail first; M-1 to M-3 |
| AC-2 | `backupOfNothing_…` (guard) |
| AC-4 | E-2's default; `backupResultWithoutData_…`; M-4 |
| AC-5 | `failedBackup_…` with M-8; the first half of `backupOfTwoSms_…`; `WaitingBackupScreenTest`; the diff; the whole suite, no test edited, no floor changed |
| AC-6 | Section 7 |
| AC-7 | Section 2; E-1, E-3, E-4; the two restore tests; M-5 to M-7 |

**Contracts** (the record lists none; two touch the ground). CNTR-MODERNIZATION-006, approved: the state types and their fields stay as they are; the fields now carry true values. The mapping of `WAITING_BACKUP` is not touched. CNTR-MODERNIZATION-004 v6, approved: no scheduling, no work name, no result of the worker changes. No new boundary. No approved requirement or design prescribes the finished text or its count (searched); REQ-MODERNIZATION-007 AC-5, no regression of the status during the migration, is served; no requirement of `type: standard` exists.

**Quality Attribute Coverage (ISO/IEC 25010)**

| Characteristic | Finding |
|----------------|---------|
| Functional Suitability | The status says what was uploaded or restored; the limit hint appears for the first time since U-031 |
| Performance Efficiency | Not applicable: reads of a map already in memory |
| Compatibility | No stored data, key or name changes; missing keys give 0 |
| Usability | The heart of the change: "no items" now differs from "N items". Remaining wrong counts: SC-1, SC-2 |
| Reliability | `Data.getInt` does not throw; no new way to fail |
| Security | Counts only; no message content reaches the screen or a log |
| Maintainability | Two untrue comments corrected; the path to success is tested for the first time |
| Portability | Not applicable: common API at every supported level |

## 12. What Was Tried, and What Is Not Verified

**Done outside the repository, in the planner's scratch folder; no Gradle, no test, no device, no network:** the new test, the fixed `VM` and its eight injected forms compiled with Kotlin 2.4.21 against the build's class files, WorkManager and its test library 2.9.1: no error. The tool run on copies with CRLF files: fix, second fix (refused), each injection, a second injection on top (refused), each restore; all blobs as in the text. The failure texts printed by Truth 1.4.5 itself, put into result files of Gradle's form: `judge` accepts each run's own set and refuses each different one, and an empty folder. `cover start` accepts the last report in the checkout (294: beyond the 295 state only `:266`), and `cover end` refuses that same old report. All shell blocks of section 5 taken from this text and run in a clone, with a stand-in for `gradlew` that writes the expected results and without the block's `rm -rf` lines: every figure as stated, except the coverage, which the stand-in cannot give. This tests the tool and the commands, not the behaviour of the tests.

**For A2:** the changed test compiled in the same way; the new assertion's text printed by Truth; I5 replayed in a new clone with the working tree's two files, the log and the evidence, the same stand-in, without the `rm -rf` lines: every blob, set and total as stated. That the recorded results stand is read from the test's code and the evidence files.

**Verified by session 1:** the tests on Robolectric, all failing sets and texts, the 30 lines as far as one run can show. **Not verified:** the lower end of the range (by reading); of session 2: the changed test has been compiled, not run, and no wait has been seen running out; the order of enqueue and query (inferred); anything on a device.

## 13. Artifacts Consulted

| Artifact | Path | Purpose |
|----------|------|---------|
| BUG-045 | `sdlc/artifacts/build/sprints/sprint-025/BUG-045-finished-backup-always-shows-no-items-to-backup.md` | The specification |
| Sprint plan; decision appendix, Records 80 and 81 | `sdlc/artifacts/build/sprints/sprint-025/sprint-plan.md`; `sdlc/artifacts/build/feasibility/U-062/thunderbird-mail-libraries-feasibility-analysis.md` | Order, PO-P, PO-Q, the device's storage |
| The three gate reports of this plan | `sdlc/artifacts/build/sprints/sprint-025/BUG-045/` | Amendment A1 |
| `review-code.md`, `review-security.md`, `implementation-log.md`, `evidence/` (parts) | `sdlc/artifacts/build/sprints/sprint-025/BUG-045/` | Amendment A2 |
| BUG-032 (item 4), BUG-039 (items 3, 4); BUG-036, BUG-040 (item titles) | `sdlc/artifacts/stories/` | Neighbouring findings; coverage flicker |
| CNTR-MODERNIZATION-006; CNTR-MODERNIZATION-004 (searched) | `sdlc/artifacts/design/contracts/` | State types; one backup at a time |
| Approved requirements and designs (searched for the finished states and texts, not read in full) | `sdlc/artifacts/requirements/`, `sdlc/artifacts/design/` | No rule on the count |
| U-086 plan, log and evidence (parts); U-083 and U-087 plans (parts) | `sdlc/artifacts/build/sprints/sprint-025/` | Conventions, coverage, device helpers |
| `MainViewModel.kt`, `StatusPreference.java`, `StatusPreferenceFlowHelper.kt`, `MainActivity.java` (part) | `app/src/main/java/com/zegoggles/smssync/activity/` | The defect, the text, the way between |
| `BackupWorker.kt`, `RestoreWorker.kt`, `BackupItemsFetcher.java` (parts), `BulkFetcher.java`, `WorkerForeground.kt`, `WorkManagerCancelCollector.kt` | `app/src/main/java/com/zegoggles/smssync/service/` | Results and counts |
| `BackupState.java`, `RestoreState.java`, `State.java`, `SmsSyncState.java`, `FlowSyncStateRepository.kt` (part) | `app/src/main/java/com/zegoggles/smssync/service/state/` | The states |
| `WorkManagerScheduler.kt` (parts); `strings.xml`, `arrays.xml` (parts) | `app/src/main/java/com/zegoggles/smssync/scheduler/`; `app/src/main/res/values/` | Work names; texts, limits |
| `WaitingBackupScreenTest.kt`, `MainViewModelTest.kt`; `LateVisibleSmsFixtures.kt`, `BackupTurnFixtures.kt`, `RestoreWorkerIntegrationTest.kt`, `LateVisibleSmsSkipResetRestoreTest.kt`, `LateVisibleSmsBackupTest.kt` (parts) | `app/src/test/java/com/zegoggles/smssync/` | The way into the mapping; fixtures |
| History: `b5333a20^`, `4b966da2^` (`BackupTask`, `RestoreTask`, both services) | Git | Since when |
| WorkManager 2.9.1 and its test library | Gradle cache, byte code | Section 1 |

## Verdict

**PASS.** The defect and its twin in the restore are read in the code, both are cured inside one function each with data the workers already return, every criterion has a test, a stated reading or the device step, and every state the developer passes through is checked by its blob.

## Phase Completion Report
---
story_id: "BUG-045"
phase: "planning"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/BUG-045/plan.md"
story_status: "in-progress"
current_build_phase: "planning"
errors: []
notes: "Amendment A2 after the code review. No production line changes. The test's wait is 30 s and fails by name; the range of package activity is 390 to 420 of 1023. One developer session, 3 Gradle runs (15 in all); still 9 new tests, 1058 in all. The changed test has been compiled, not run."
---
