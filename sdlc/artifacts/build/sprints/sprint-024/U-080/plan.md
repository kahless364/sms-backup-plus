---
artifact_type: plan
story_id: "U-080"
gate_id: "planning"
checkpoint: "planning"
verdict: "PASS"
agent: "Solution Architect"
timestamp: "2026-12-22T22:36:26Z"
iteration: 1
amendment: "A1, 2026-12-22T22:48:07Z (text and evidence commands; no pinned blob changed)"
base_commit: "e1123ecbfecf18938e65326791f67ba5fd8ff336"   # documents only since U-070; app/ last changed by 9d33d826; the start commit is read at I0
contracts_verified: []
risks_identified: 7
---

# Implementation Plan: U-080 — Run the 200-Backup Record-Size Test on In-Memory Preferences (Test Code Only)

Story: `sdlc/artifacts/build/sprints/sprint-024/U-080-record-size-test-runs-on-in-memory-preferences.md` (binding).
Form: U-075's plan, scaled down.

**Planning state.** Code facts are read with `git show HEAD:<path>` at `e1123ecb`; `git diff --stat 9d33d826 HEAD -- app`
is empty. U-075 is still being built, so nothing under the working tree's `app/` or `app/build` was used for this plan
(one line-ending query on a single test file was made by mistake; it told LF and changed nothing). No Gradle, build,
device or network was run.

**Size.** Two test files change (`+4 -4` lines, and one 47-line file becomes 58 lines). No production, build, fixture or
document of record changes. No test is added or removed. **Six Gradle runs**, one developer session, no commit by the
developer.

## Amendment A1 (after the plan gates of iteration 1)

Reports: `plan-review.md` (PASS), `contract-verification.md` (PASS), `expert-depth-check.md` (FAIL on form, warning severity).
The two Kotlin files, the two tools, E1 and both injections are unchanged, blobs included.

| Finding | Change, and where |
|---------|-------------------|
| Depth 1, 2, 4 (ruling 104) | New paragraph "Patterns, smells and sources" in section 2. One correction to the report's text: only the messages inside the loop name the backup |
| Depth 8: JVM start-up inside the 60 s | "How the 60 s is judged" in 4.0; the start-up bound in I1 step 4 (`I1-time.txt`, no extra Gradle run); row D6; R3; 4.9 |
| Depth could 1: assert that no older entry remains | **Declined.** AC-3 asks for counts and lengths; B22 and W3 assert the dates and fail if pruning keeps the wrong entries; both run in every gate. It would change a blob that three reviews recomputed |
| Depth could 2: what the measurement does not split | Added to 3.3 |
| Depth could 3: two more alternatives | Added to the table in section 2 |
| Plan-review O-1 | `case_time.py` is no longer piped to `tee`; its exit code is printed as `case-exit=` (I0, I1, I2, I4) |
| Plan-review O-2 | I1 step 6: the projection is probably too low, and is recorded only |
| Plan-review O-3 | I4 step 4: the log describes the scan in words |
| Plan-review O-4 | L4 says which line reference will move |
| Plan-review O-5 | New procedure RST in 4.0 (copies taken in I0 step 2), used by rows D4 to D7. D5 and D7 are included because they leave the same edits behind |
| Contract O-1 | No change: reading the record back in a new process was not tested before and is out of scope |
| Contract O-2 | Ruling 100 is cited in Record 30 (sections 0 and 12) |
| Ruling 73 | Rows 14.19 to 14.22 |

## 0. Binding Inputs

| Source | What binds this plan |
|--------|----------------------|
| Story AC-1 to AC-9 and its stop conditions | As written |
| REQ-MODERNIZATION-020 AC-23 (`:306-311`) | 200 backups of 50 SMS, in date order, each group more than W after the one before; size after the 200th no larger than after the 2nd. Unchanged |
| REQ-MODERNIZATION-015 AC-13 | No failing test, no higher skipped count |
| Record 18 | No step calls the external `diff` or `cmp`; modest shell activity; a vanished tool or killed process is a stop |
| Rulings 81, 96 | A dependency download that verification accepts is not a stop, a verification failure always is; an idle Gradle daemon is not a build in progress |
| Ruling 97 | The story runs after U-075 closes and before U-074 starts |
| Ruling 100 (Record 30) | `unzip` is absent from this machine because Git was replaced; archives are read with Python's `zipfile`. This story opens no archive |
| Ruling 104 (Record 30) | The plan names its patterns, anti-patterns and sources (section 2) |

## 1. Assumption Ledger

Paths: `$TS` = `app/src/test/java/com/zegoggles/smssync`, `$S` = `app/src/main/java/com/zegoggles/smssync`.

| # | Claim | Status | Evidence |
|---|-------|--------|----------|
| L1 | `backup(transport, skip, sharedPreferences, engine)` gives the worker `Preferences(appContext, sharedPreferences)` when one is passed | verified | `LateVisibleSmsFixtures.kt:430-431`, `:436` |
| L2 | `h.dataTypePreferences` is built on `Preferences(context)`, the real default file: the trap | verified | `LateVisibleSmsFixtures.kt:401-402`; `Preferences.java:65-68` |
| L3 | `Preferences(Context, SharedPreferences)` is public; `getDataTypePreferences()` returns one object that reads through to the given preferences on every call and caches nothing | verified | `Preferences.java:70-74`, `:115`; `DataTypePreferences.java:28-31`, `:89-91` |
| L4 | In a backup, the worker, its `BackupQueryBuilder` and its `MessageConverter` all use that injected object, so the record, the watermark, the marker and the reference id land in it | verified | `BackupWorker.kt` `fetchAndBackupItems`, `appendBatchAndUpdateWatermark` (`:438` at HEAD; it moves when U-075 closes, and no step uses the number); `WorkerEngineFactory.kt` `createMessageConverter`; `MessageConverter.java:80-84` |
| L5 | The upload write commits once per SMS | verified | `DataTypePreferences.java:111-129` |
| L6 | `InMemorySharedPreferences` occurs in one file only; `SmsBackupRecordSizeTest` is named by no other source file. Scope verified via grep | verified | `git grep -l` at HEAD: `LateVisibleSmsOverlapAndGuardsTest.kt` (`:188`, `:302`) and `SmsBackupRecordSizeTest.kt` |
| L7 | The record holds exactly 50 entries and 1,549 characters after every backup (50 x 30 + 49 commas) | verified (run in scratch) | The real `SmsBackupWindow`, `DataTypePreferences` and `DataType` compiled against small stubs, driven with the test's dates: one distinct value, `50/1549`, over 200 backups |
| L8 | Both injections give 100 entries after backup 2; M-L13 (b) still gives `50/1549` every time | verified (run in scratch) | Same driver with each mutated file |
| L9 | **The clock is real.** Robolectric 4.15.1 redirects `System.nanoTime` and `System.currentTimeMillis` (`AndroidInterceptors$SystemTimeInterceptor`, to `ShadowSystem`) only inside classes it instruments. `InstrumentationConfiguration.shouldInstrument` needs an instrumented package or class, and refuses a class with `@RunWith`. `AndroidConfigurer` lists `dalvik.`, `libcore.`, `android.`, `com.android.internal.`, `org.apache.http.`, `org.ccil.cowan.tagsoup.`, `org.kxml2.`; not `com.zegoggles.`. Extra packages can come only from configuration, and the project's `robolectric.properties` sets only `sdk` | verified | `javap -c -p` on `sandbox-4.15.1.jar`; `app/src/test/resources/robolectric.properties` |
| L10 | U-075 changes none of the files this story reads or edits: its file list (plan 4.9, read again after its Amendment A1) is `BackupWorker.kt`, `RestoreWorker.kt`, `WorkerForeground.kt` and two new test files; its plan 3.6 leaves U-070's fixtures and every existing test alone | verified (plan text) | I0 step 2 proves it at the real start commit |
| L11 | Tests run in up to 4 forks and write JUnit XML; no build cache is configured in the project | verified | root `build.gradle` `allprojects`; `gradle.properties` |
| L12 | Before: 281.3 s (U-070 QA), 327.7 s (U-070 I4) | verified | U-070 `qa-results.md:57`; `evidence/I4-new-times.txt` |
| N1 | The file writes are the main cost | needs_check | I1; row D4 |
| N2 | The changed test takes 60 s or less | needs_check | I2 and I4; row D6 |
| N3 | The new texts compile on the real test classpath (in scratch they compile against stubs, 14.3) | needs_check | I1, I2; row D5 |

## 2. Design

One `InMemorySharedPreferences` is created per test, passed to all 200 backups, and read directly for both figures.

- **What still runs:** the real worker, fetcher, converter and `DataTypePreferences`/`SmsBackupWindow` code, 10,000 commits
  included. Only the storage below `SharedPreferences` is replaced.
- **What the test no longer covers:** the file write itself. It stays covered by the U-070 worker tests that use the real
  file (AC-9 names two).
- **Reading the right object:** read through `h.dataTypePreferences` the record would look empty and any "no larger than"
  would pass. "Exactly 50" after every backup catches that, and the class comment says so.
- **Stricter:** 50 entries after each of the 200 backups; from the 3rd on, count and length against the 2nd.

| Alternative | Why not |
|-------------|---------|
| Fewer backups or messages | Changes AC-23's figures; needs a change record |
| Calling `DataTypePreferences` directly | AC-2 requires the real worker |
| Gradle fork settings | Excluded by the story; hides the cost, does not remove it |
| Moving the double into `LateVisibleSmsFixtures.kt` | Later stories' plans anchor on that file; it must stay byte-identical |
| Making the harness in-memory by default | Changes every U-070 test and drops their cover of the real file |
| A temporary folder on a RAM disk | Needs set-up on each machine; it does not travel with the repository |
| One worker shared by all backups | No longer 200 separate backups, as AC-23 words it |

**Patterns, smells and sources** (chapters recalled, not re-read).
- **Fake Object** (Meszaros, *xUnit Test Patterns*, ch. 11 and 23): `InMemorySharedPreferences` is a working, lighter
  implementation, not a stub or a mock, so the production code's reads and commits keep their meaning. It enters by
  constructor injection, at a seam production already has (`Preferences(Context, SharedPreferences)`).
- **Decorator** (Gamma and others, *Design Patterns*, ch. 4): `TimedSharedPreferences`, temporary. Its editor returns itself, or
  chained calls would leave the decorator.
- **Mutation analysis** (DeMillo, Lipton and Sayward, 1978): M-L13a and M-U80 show that the faster test still detects the fault.
- **Smell removed: Slow Tests** (Meszaros, ch. 16), caused by a slow component this test does not need, the preferences file.
- **Anti-patterns avoided:** a test that passes on nothing (reading the wrong store; "exactly 50" prevents it); **Assertion
  Roulette** (Meszaros, ch. 16; every message inside the loop names the backup); optimising before measuring (I1 precedes I2).
- **None in production code:** it does not change, so no architectural pattern applies.

## 3. Exact Changes

### 3.1 E1: `$TS/service/LateVisibleSmsOverlapAndGuardsTest.kt` (one Edit; `+4 -4`)

Old text (once at HEAD, `:298-302`):
```kotlin
 * U-070: SharedPreferences held in memory, for the lock test. As in the platform's class, each read
 * and each commit() is atomic and visible to every thread; a read followed by a commit is not.
 * Listeners are never called.
 */
private class InMemorySharedPreferences : SharedPreferences {
```
New text:
```kotlin
 * U-070: SharedPreferences held in memory, for the lock test and, since U-080, for the record-size
 * test (SmsBackupRecordSizeTest). As in the platform's class, each read and each commit() is atomic
 * and visible to every thread; a read followed by a commit is not. Listeners are never called.
 */
internal class InMemorySharedPreferences : SharedPreferences {
```
Blob before `47035739fc0878cc19be70a29f5fdc1d2975a4e5`, after `f8daee05a6c810675079bd6b21ce031eea6d758d`.

### 3.2 E2: `$TS/service/SmsBackupRecordSizeTest.kt` (whole file, Write tool)

Blob before `41b8141b9dc7ea3915652e3d45223171d0392e3c`, after `29fc6f0b0e293f9aad90c71d98f6dd15f84b260c` (58 lines). The test's name is unchanged.

FILE: SmsBackupRecordSizeTest.kt
```kotlin
package com.zegoggles.smssync.service

import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.preferences.Preferences
import com.zegoggles.smssync.preferences.SmsBackupWindow
import com.zegoggles.smssync.service.SmsFixture.HOUR
import com.zegoggles.smssync.service.SmsFixture.W_MS
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * U-070 AC-20 (REQ AC-23): the record is bounded by the window, not by the age of the install.
 *
 * U-080: the worker's preferences are held in memory, so its 10,000 commits write no file. The
 * record must be read from that same object: [LateSmsHarness.dataTypePreferences] reads the real
 * file, where the record of these backups is not. Other U-070 tests cover the real file.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class SmsBackupRecordSizeTest {

    /**
     * 200 backups of 50 SMS each, in date order, each group more than W after the one before. Each
     * backup's first upload moves every earlier entry out of the window, so 50 entries remain.
     */
    @Test
    fun ac20_twoHundredBackupsOfFifty_recordAfterThe200thNoLargerThanAfterThe2nd() {
        @Suppress("DEPRECATION")
        val h = LateSmsHarness(RuntimeEnvironment.application)
        val memory = InMemorySharedPreferences()
        val stored = Preferences(h.context, memory).dataTypePreferences
        val transport = RecordingTransport()
        val t0 = 1_700_000_000_000L
        var countAfter2 = -1
        var lengthAfter2 = -1
        for (run in 1..200) {
            val groupStart = t0 + (run - 1) * (W_MS + HOUR)
            for (i in 0 until 50) {
                h.sms.add(groupStart + i * 1000L, "+1555${run.toString().padStart(3, '0')}${i.toString().padStart(4, '0')}", "run $run message $i")
            }
            h.backup(transport, sharedPreferences = memory)
            val count = stored.getSmsBackupRecord().size
            val length = memory.getString(SmsBackupWindow.RECORD_KEY, "")!!.length
            assertWithMessage("record entries after backup $run").that(count).isEqualTo(50)
            if (run == 2) { countAfter2 = count; lengthAfter2 = length }
            if (run > 2) {
                assertWithMessage("record entries after backup $run, limit: after backup 2").that(count).isAtMost(countAfter2)
                assertWithMessage("record length after backup $run, limit: after backup 2").that(length).isAtMost(lengthAfter2)
            }
        }
        assertThat(transport.appended).hasSize(200 * 50)
        assertThat(transport.appended.map { it.smsId }).containsNoDuplicates()
    }
}
```

### 3.3 Temporary measurement class (I1 only; never staged, never committed)

`$TS/service/TemporaryRecordWriteCostTest.kt`, blob `e437f4afc66fde28ff50aa204cbf051dce043f32` (117 lines).

- **How `commit()` is timed:** a wrapper around each `SharedPreferences`, passed to the worker by the harness parameter. Its
  editor returns itself from every `put`, so chained calls stay inside it (run in scratch: 14.4). No production change.
- **What it does not split:** sync, rename, XML writing and the security scanner are all inside `commit()`. The in-memory store
  removes all of them, so the decision does not need the split.
- **Order:** warm-up of 5 backups a side, then real 10, memory 10, memory 10, real 10, so steady drift falls on both sides.
- **How the plan knows the clock is real:** L9 from the bytecode, and in the run itself: the test fails unless `nanoTime`
  advanced by more than 100 ms and agrees with `java.time.Instant` (a JDK class Robolectric does not load itself) within
  100 ms plus 10 %. A frozen or simulated clock therefore cannot produce a figure that is used.

FILE: TemporaryRecordWriteCostTest.kt
```kotlin
package com.zegoggles.smssync.service

import android.content.SharedPreferences
import androidx.preference.PreferenceManager
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.service.SmsFixture.D
import com.zegoggles.smssync.service.SmsFixture.HOUR
import com.zegoggles.smssync.service.SmsFixture.W_MS
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.time.Duration
import java.time.Instant

/** U-080 AC-6: TEMPORARY measurement. Deleted before the test is changed; never committed. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class TemporaryRecordWriteCostTest {

    private class Side(val name: String, val prefs: TimedSharedPreferences) {
        val transport = RecordingTransport()
        var backups = 0
        var totalNs = 0L

        fun reset() { backups = 0; totalNs = 0L; prefs.commits = 0; prefs.applies = 0; prefs.commitNs = 0L; transport.appended.clear() }
    }

    @Test
    fun measure_twentyBackupsOnTheRealFile_andTwentyInMemory() {
        @Suppress("DEPRECATION")
        val h = LateSmsHarness(RuntimeEnvironment.application)
        val real = Side("real", TimedSharedPreferences(PreferenceManager.getDefaultSharedPreferences(h.context)))
        val memory = Side("memory", TimedSharedPreferences(InMemorySharedPreferences()))
        var group = 0

        fun backups(side: Side, n: Int) {
            h.sms.rows.clear()
            repeat(n) {
                val groupStart = D + group * (W_MS + HOUR)
                for (i in 0 until 50) h.sms.add(groupStart + i * 1000L, "+1555${1_000_000 + group * 50 + i}", "group $group message $i")
                group++
                val start = System.nanoTime()
                h.backup(side.transport, sharedPreferences = side.prefs)
                side.totalNs += System.nanoTime() - start
                side.backups++
            }
        }

        // Warm-up: class loading, the JIT, and each side's first-backup writes. Not counted.
        backups(real, 5)
        backups(memory, 5)
        real.reset()
        memory.reset()

        // Real, memory, memory, real: a steady drift of the machine falls on both sides alike.
        val wallStart = Instant.now()
        val nanoStart = System.nanoTime()
        backups(real, 10)
        backups(memory, 10)
        backups(memory, 10)
        backups(real, 10)
        val nanoMs = (System.nanoTime() - nanoStart) / 1_000_000
        val wallMs = Duration.between(wallStart, Instant.now()).toMillis()

        for (side in listOf(real, memory)) {
            val total = side.totalNs / 1_000_000
            val commit = side.prefs.commitNs / 1_000_000
            println("U080-MEASURE side=${side.name} backups=${side.backups} appended=${side.transport.appended.size} commits=${side.prefs.commits} " +
                "applies=${side.prefs.applies} total_ms=$total commit_ms=$commit commit_percent=${100 * side.prefs.commitNs / maxOf(1L, side.totalNs)}")
        }
        println("U080-MEASURE clocks nano_ms=$nanoMs wall_ms=$wallMs")
        val confirmed = 2 * real.prefs.commitNs >= real.totalNs && 2 * memory.totalNs <= real.totalNs
        println("U080-MEASURE cause=${if (confirmed) "confirmed" else "NOT-confirmed"} memory_200_backups_ms=${memory.totalNs / 100_000}")

        for (side in listOf(real, memory)) {
            assertWithMessage("${side.name}: appended").that(side.transport.appended).hasSize(20 * 50)
            assertWithMessage("${side.name}: commits, at least one per SMS").that(side.prefs.commits).isAtLeast(20 * 50)
        }
        assertWithMessage("System.nanoTime runs (ms)").that(nanoMs).isGreaterThan(100L)
        assertWithMessage("System.nanoTime against the wall clock, difference in ms").that(Math.abs(nanoMs - wallMs)).isAtMost(100L + wallMs / 10)
    }
}

/**
 * Adds up the time spent in commit(). Every put returns this editor: with plain delegation it
 * would return the real one, and the chained commit() would not be seen.
 */
private class TimedSharedPreferences(private val delegate: SharedPreferences) : SharedPreferences by delegate {
    var commits = 0
    var applies = 0
    var commitNs = 0L

    override fun edit(): SharedPreferences.Editor = TimedEditor(delegate.edit())

    private inner class TimedEditor(private val editor: SharedPreferences.Editor) : SharedPreferences.Editor {
        override fun putString(key: String?, value: String?): SharedPreferences.Editor { editor.putString(key, value); return this }
        override fun putStringSet(key: String?, values: MutableSet<String>?): SharedPreferences.Editor { editor.putStringSet(key, values); return this }
        override fun putInt(key: String?, value: Int): SharedPreferences.Editor { editor.putInt(key, value); return this }
        override fun putLong(key: String?, value: Long): SharedPreferences.Editor { editor.putLong(key, value); return this }
        override fun putFloat(key: String?, value: Float): SharedPreferences.Editor { editor.putFloat(key, value); return this }
        override fun putBoolean(key: String?, value: Boolean): SharedPreferences.Editor { editor.putBoolean(key, value); return this }
        override fun remove(key: String?): SharedPreferences.Editor { editor.remove(key); return this }
        override fun clear(): SharedPreferences.Editor { editor.clear(); return this }
        override fun apply() { applies++; editor.apply() }
        override fun commit(): Boolean {
            val start = System.nanoTime()
            try {
                return editor.commit()
            } finally {
                commitNs += System.nanoTime() - start
                commits++
            }
        }
    }
}
```

### 3.4 Helper tools (I0, Write tool, into `$E/tools/`)

`anchor_check.py`, blob `df3acec36a6fb37f1aaccdc7e52d4c2abf795f86`:

FILE: anchor_check.py
```python
"""U-080: count each old text of the plan in the working tree (CRLF read as LF).
usage (from the repository root): python -I -X utf8 anchor_check.py
Exit 0 only if every text occurs the expected number of times."""
import sys
A = 'app/src/%s/java/com/zegoggles/smssync/'
OV = A % 'test' + 'service/LateVisibleSmsOverlapAndGuardsTest.kt'
FX = A % 'test' + 'service/LateVisibleSmsFixtures.kt'
SW = A % 'main' + 'preferences/SmsBackupWindow.java'
DT = A % 'main' + 'preferences/DataTypePreferences.java'
CHECKS = [
    ('E1', OV, """ * U-070: SharedPreferences held in memory, for the lock test. As in the platform's class, each read
 * and each commit() is atomic and visible to every thread; a read followed by a commit is not.
 * Listeners are never called.
 */
private class InMemorySharedPreferences : SharedPreferences {
""", 1),
    ('harness', FX, "    fun backup(transport: MailTransport, skip: Boolean = false, sharedPreferences: SharedPreferences? = null,\n", 1),
    ('harness-use', FX, "if (sharedPreferences != null) Preferences(appContext, sharedPreferences) else Preferences(appContext)\n", 1),
    ('M-L13a', SW, "        if (watermark <= 0) return;\n", 1),
    ('M-U80', DT, """            SmsBackupWindow.prune(record, watermark);
            final SharedPreferences.Editor editor = sharedPreferences.edit()
                .putLong(dataType.maxSyncedPreference, watermark);
""", 1),
    ('prune-line', DT, "            SmsBackupWindow.prune(record, watermark);\n", 2),
]
bad = 0
for name, path, text, want in CHECKS:
    try:
        got = open(path, 'rb').read().decode('utf-8').replace('\r\n', '\n').count(text)
    except OSError:
        got = 'unreadable'
    bad += got != want
    print(f'{name} expected={want} found={got} {path}')
print(f'RESULT checks={len(CHECKS)} mismatches={bad}')
sys.exit(1 if bad else 0)
```

`case_time.py`, blob `4299dfaf34565faa405dcf93eab3e650020940a1`:

FILE: case_time.py
```python
"""U-080: print a test class's case and suite times from its JUnit XML and judge a limit.
usage: python -I -X utf8 case_time.py <results-dir> <fqcn> [limit-seconds]
Exit 0 only if the class has cases, every case passed, and (with a limit) every case time is within it.
Prints no host name."""
import os, sys
import xml.etree.ElementTree as ET
path = os.path.join(sys.argv[1], 'TEST-' + sys.argv[2] + '.xml')
limit = float(sys.argv[3]) if len(sys.argv) > 3 else None
if not os.path.isfile(path):
    print('result=no-xml')
    sys.exit(1)
root = ET.parse(path).getroot()
cases, ok = 0, True
for tc in root.iter('testcase'):
    cases += 1
    seconds = float(tc.get('time').replace(',', ''))
    passed = all(tc.find(tag) is None for tag in ('failure', 'error', 'skipped'))
    over = limit is not None and seconds > limit
    ok = ok and passed and not over
    print(f"case={tc.get('name')} time={seconds} {'pass' if passed else 'NOT-PASSED'}{' OVER-LIMIT' if over else ''}")
print(f"suite={sys.argv[2]} time={root.get('time')} timestamp={root.get('timestamp')} cases={cases}")
ok = ok and cases > 0
print('result=' + ('ok' if ok else 'STOP'))
sys.exit(0 if ok else 1)
```

### 3.5 Not changed

Every file under `app/src/main`, every build file and coverage floor, `LateVisibleSmsFixtures.kt`
(`e00ce4bb75d20e9b36d0c8c0b8abc03e668b91b0`), every other test. **Coverage:** no effect expected; the same production lines
run, and no floor is touched.

## 4. Implementation Steps

### 4.0 Conventions

```bash
unset MSYS_NO_PATHCONV        # never set for Gradle
W=sdlc/artifacts/build/sprints/sprint-024/U-080; E=$W/evidence; TL=$E/tools
T=sdlc/artifacts/build/sprints/sprint-020/U-063/evidence/tools      # read-only: sanitize.py, junit_totals.py, junit_cases.py
R=app/build/test-results/testDebugUnitTest
S=app/src/main/java/com/zegoggles/smssync; TS=app/src/test/java/com/zegoggles/smssync
OV=$TS/service/LateVisibleSmsOverlapAndGuardsTest.kt; SZ=$TS/service/SmsBackupRecordSizeTest.kt
FX=$TS/service/LateVisibleSmsFixtures.kt; TMP=$TS/service/TemporaryRecordWriteCostTest.kt
SW=$S/preferences/SmsBackupWindow.java; DT=$S/preferences/DataTypePreferences.java
SIZE=com.zegoggles.smssync.service.SmsBackupRecordSizeTest
WORK=<a u080-work folder in the developer's own scratch folder>     # raw logs and pristine copies
START=<the commit recorded in I0>
```
Shell state does not persist: each call sets what it uses.

**Gradle.** One run at a time, foreground, tool timeout 600000 ms, always in this form:
- **GATE(k):** `rm -rf $R; ./gradlew --console=plain :app:assembleDebug :app:testDebugUnitTest --rerun :app:jacocoTestCoverageVerification :app:assembleRelease :app:jacocoTestReport > $WORK/logs/<k>-gate.log 2>&1; echo "exit=$?" >> $WORK/logs/<k>-gate.log`
- **TR(name, classes):** `rm -rf $R; ./gradlew --console=plain :app:testDebugUnitTest --rerun --tests "<fqcn>" [--tests "<fqcn>" ...] > $WORK/logs/<name>.log 2>&1; echo "exit=$?" >> $WORK/logs/<name>.log`

`--rerun` is the test task's own option; it makes the tests run, and leaves the story's gate tasks as they are. A full
gate can pass the 10-minute limit and be moved to the background: wait for the completion notice, never poll, start nothing
else. A log whose last line is not `exit=<n>` is a cut-off run (row D3).

**EV(k)** after each gate:
```bash
python -I -X utf8 $T/sanitize.py $WORK/logs/<k>-gate.log $E/<k>-gate.txt --grep '^(BUILD |FAILURE|> Task :app:(assemble|test|jacoco)|exit=)|FAILED|^e: '
python -I -X utf8 $T/junit_totals.py $R > $E/<k>-totals.txt; cat $E/<k>-totals.txt
grep -cE '^> Task :app:testDebugUnitTest (UP-TO-DATE|FROM-CACHE|SKIPPED|NO-SOURCE)' $WORK/logs/<k>-gate.log
```
The last command must print `0`; the gate's duration is the `BUILD SUCCESSFUL in ...` line of `<k>-gate.txt`.

**How the 60 s is judged.** By the test case's own `time` in the JUnit XML (the `case=` line of `case_time.py`), as AC-7 says.
- That time can include Robolectric's start-up when the case is the first of its JVM. The class has one case, so in I2 it
  probably does. U-070 recorded 31.2 s for a small first case (`evidence/I4-new-times.txt`), part of it perhaps Mockito, so the room for
  the 200 backups may be nearer 30 s.
- **No wrong pass is possible:** start-up only adds time, so a case time of 60 s or less means the backups took less.
- **Over 60 s is always the story's stop,** start-up or not. The developer subtracts nothing to pass; row D6 says what to
  report so that the orchestrator can see which of the two took the time.

**RST: return the two test files to the start state** (rows D4 to D7; evidence under `$E` stays):
```bash
rm -f $TMP; cp $WORK/pristine/$(basename $OV) $OV; cp $WORK/pristine/$(basename $SZ) $SZ
sha256sum -c $WORK/pristine/test-files.sha256; echo "restore-exit=$?"
for f in $OV $SZ; do echo "$(git hash-object $f) $(git rev-parse $START:$f)"; done
git status --porcelain --untracked-files=all -- app; echo "porcelain-end"
```
Expected: two `OK` lines, `restore-exit=0`; the two hashes of each line equal; nothing before `porcelain-end`. Record it in the
implementation log. If a pristine copy is lost: `git cat-file --filters --path=<path> $START:<path> > <path>`, then the same checks. U-074 can then
start on a clean `app/`; the new texts are not lost, they are in this plan.

### I0 — Start state and baseline (Gradle run 1)

1. Create `$WORK/logs`, `$WORK/pristine`, `$TL`. Write the two tools (3.4) and check their blobs with
   `git hash-object --no-filters $TL/anchor_check.py $TL/case_time.py`.
2. Into `$WORK/logs/I0-start.log`, sanitised to `$E/I0-start.txt`:
   ```bash
   date -u +%Y-%m-%dT%H:%M:%SZ; git rev-parse HEAD
   grep -n '^status' sdlc/artifacts/build/sprints/sprint-024/U-075-*.md
   git status --porcelain --untracked-files=all -- app build.gradle settings.gradle gradle gradle.properties; echo "porcelain-end"
   for f in $OV $SZ $FX $SW $DT; do echo "$(git rev-parse HEAD:$f) $(git hash-object $f) $f"; done
   python -I -X utf8 $TL/anchor_check.py; echo "anchor-exit=$?"
   git grep -h "@Test" HEAD -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"
   ```
   Expected: U-075 `status: done`; nothing before `porcelain-end`; both hashes of each line equal, and in order `47035739…`,
   `41b8141b…`, `e00ce4bb…`, `c48dcc5b0d386c5d803e3a7a2f1bb30077032f6a`, `38de99619791a23222c6db1b26f6e49a6a8ae2bb`;
   `RESULT checks=6 mismatches=0`, `anchor-exit=0`; the count `C0` recorded (expected 845 = 827 + U-075's 18; another number
   is recorded with its commit, not a stop). Record `START`. Then keep the start copies for RST:
   `cp $OV $SZ $WORK/pristine/; sha256sum $OV $SZ > $WORK/pristine/test-files.sha256`. **Rows:** D1, D2.
3. GATE(`I0`), EV(`I0`), then
   `python -I -X utf8 $TL/case_time.py $R $SIZE > $E/I0-time.txt; echo "case-exit=$?"; cat $E/I0-time.txt`. Expected `exit=0`, `case-exit=0`,
   `failures=0 errors=0`, `result=ok`. Record tests `T0`, skipped `S0`, the case time and the gate's duration. **Row:** D3.

### I1 — Measure the cause (Gradle run 2)

1. Edit E1 (3.1); `git hash-object $OV` gives the "after" blob.
2. Write `$TMP` (3.3); `git hash-object $TMP` gives its blob.
3. TR(`I1-measure`, `com.zegoggles.smssync.service.TemporaryRecordWriteCostTest`). Expected `exit=0`.
4. `grep -hoE 'U080-MEASURE [^]<]*' $R/TEST-com.zegoggles.smssync.service.TemporaryRecordWriteCostTest.xml > $WORK/logs/I1-measure.txt; python -I -X utf8 $T/sanitize.py $WORK/logs/I1-measure.txt $E/I1-measure.txt; cat $E/I1-measure.txt; grep -c . $E/I1-measure.txt`
   Expected: 4 lines, two `side=` lines with `backups=20 appended=1000 commits=1000` (more commits are recorded, not a stop).
   Then the start-up bound, before the next run deletes the XML:
   `python -I -X utf8 $TL/case_time.py $R com.zegoggles.smssync.service.TemporaryRecordWriteCostTest > $E/I1-time.txt; echo "case-exit=$?"; cat $E/I1-time.txt`
   Expected `case-exit=0`. **Case time minus `nano_ms`** (of the `clocks` line, in seconds) is start-up and warm-up together: an
   upper bound for the start-up. Record it beside `memory_200_backups_ms`.
5. `rm $TMP; git status --porcelain --untracked-files=all -- app; git grep -l --untracked TemporaryRecordWriteCost -- app; echo "temporary-grep-exit=$?"`
   Expected: one line ` M $OV`, then `temporary-grep-exit=1`. Do this whatever the measurement says.
6. **Decision.** `cause=confirmed` means both: at least half of the real side's time is inside `commit()`, and the memory
   side takes at most half the real side's time. Then go on to I2. Otherwise **stop and report** (row D4). The projected
   time of 200 backups in memory (`memory_200_backups_ms`) is recorded only. It is probably too low: here the provider never holds
   more than 500 rows, in the test it grows to 10,000, and start-up is not in it. AC-7 is judged on the test itself.

### I2 — Change the test (Gradle run 3)

1. Write `$SZ` (3.2); `git hash-object $SZ` gives the "after" blob.
2. TR(`I2-changed`, `$SIZE`, `com.zegoggles.smssync.service.LateVisibleSmsOverlapAndGuardsTest`): the changed test and the other user of the
   double. Then `python -I -X utf8 $T/junit_cases.py $R > $E/I2-cases.txt; tail -1 $E/I2-cases.txt; python -I -X utf8 $TL/case_time.py $R $SIZE 60 > $E/I2-time.txt; echo "case-exit=$?"; cat $E/I2-time.txt`
   Expected: `exit=0`, `case-exit=0`; `files=2 cases=7 pass=7 fail=0 error=0 skip=0`; `result=ok`. `OVER-LIMIT` is the story's stop (row D6).

### I3 — Two failure injections (Gradle runs 4 and 5)

**Log.** `$E/mutation-log.md`, header: "Protocol: U-080 plan I3. Repository-relative paths. Production files are unchanged
by this story, so the clean state is `git status --porcelain -- app/src/main` empty and the blobs of `START`. If a session
is lost while an entry says APPLYING without a `restored` line, restore that file first: from the pristine copy, or with
`git cat-file --filters --path=<path> <blob> > <path>`; then check `git hash-object`. Never `git checkout` or `git restore`."
Before the first entry: `cp $SW $DT $WORK/pristine/; sha256sum $SW $DT` (recorded in the header).

**Each entry:** (1) clean check; (2) write `### <id> APPLYING <date -u>` with the file, its blob, the edit, the classes and the
expected failing set; (3) one Edit; `git diff --numstat -- app/src/main` shows the one file; (4) TR(`<id>`, the three
classes); (5) restore at once, whatever the result: `cp $WORK/pristine/<file> <path>`; (6) `git hash-object <path>` equals
the START blob, `sha256sum` equals the recorded one, `git status --porcelain -- app/src/main` prints nothing; (7) evidence,
then append the failed set, `expected: matches | does not match`, and `restored: <date -u> hash-ok porcelain-ok`:
```bash
python -I -X utf8 $T/junit_cases.py $R > $E/<id>-cases.txt; grep -E ' (FAIL|ERROR)|^files=' $E/<id>-cases.txt
grep -ohE 'message="[^"]*"' $R/TEST-*.xml > $WORK/logs/<id>-msg.txt; python -I -X utf8 $T/sanitize.py $WORK/logs/<id>-msg.txt $E/<id>-messages.txt
grep -cE 'record entries after backup 2[^0-9].*100' $E/<id>-messages.txt
```
The last command prints `1`: this test failed at backup 2 with 100 entries.

**Class list, both runs (33 cases):** `$SIZE` (1), `com.zegoggles.smssync.service.LateVisibleSmsBackupTest` (26),
`com.zegoggles.smssync.preferences.SmsBackupWindowTest` (6). `LateVisibleSmsOverlapAndGuardsTest` is **left out**. Under M-L13a its
`overlap_restoreRaisesTheWatermarkAndPrunesInsideABackup_noRowLost_atMostOneDuplicate` would fail too (it asserts at
`:161-162` that the restore's prune ran). U-070's recorded set for M-L13 (a) predates that class, so leaving it out keeps
the comparison exact.

| Id | File | Exact edit | Complete failing set (all other cases pass) |
|----|------|------------|----------------------------------------------|
| M-L13a (AC-4) | `$SW` | `        if (watermark <= 0) return;` becomes `        if (true) return;` (once, `:167`) | **4:** Z1, B22, W3, W6. Equals U-070's recorded set (its `mutation-log.md:200-207`) |
| M-U80 (AC-5) | `$DT` | the old text below becomes its last two lines (the prune line is deleted) | **2:** Z1, B22 |

M-U80's old text (once; the prune line alone occurs twice, `:121` and `:175`, and `:175` is followed by other lines):
```java
            SmsBackupWindow.prune(record, watermark);
            final SharedPreferences.Editor editor = sharedPreferences.edit()
                .putLong(dataType.maxSyncedPreference, watermark);
```

- **Z1** = this story's test. **B22** = `ac20_pruning_entryWMinus1msBelowKeptAndSuppresses_entryExactlyWBelowRemoved`: its first backup uploads a
  row exactly W below, which only the upload write's prune removes.
- **W3** = `record_roundTrips_prunesAtOrBelowWatermarkMinusW_countsEntriesAbove`: calls `prune` directly, so it passes under M-U80.
- **W6** = `recordRestoredSms_recordsOnlyRowsTheWindowCanReach`: uses the restore write's own prune (`:198`), so it passes under M-U80.
- **No other case of the three classes** puts an entry at or below its watermark minus W through the upload write. The other
  `SmsBackupWindowTest` cases that call it have a watermark below W or a single entry at the watermark.
- **M-L13 (b) is not run.** Pruning 1 ms too wide is expected **not** to fail this test: the groups are more than W apart,
  so no entry is on the boundary (L8). B22, W3 and W6 catch it. Not a defect.

Expected blobs while applied: M-L13a `5b2aca90587b2c1abb38ee48d8a714c168979938`, M-U80 `3aa75935d3cf3967e7ef47b313081689287314e6`. **Row:** D7.

### I4 — Final gate and final checks (Gradle run 6)

1. Clean check of I3, and `grep -cE '^### [^ ]+ APPLYING ' $E/mutation-log.md` equals `grep -cE '^(- )?restored: ' $E/mutation-log.md` (2 and 2).
2. GATE(`I4`), EV(`I4`), then `python -I -X utf8 $TL/case_time.py $R $SIZE 60 > $E/I4-time.txt; echo "case-exit=$?"; cat $E/I4-time.txt`. Expected `exit=0`, `case-exit=0`; tests `T0`,
   failures 0, errors 0, skipped not above `S0`; `result=ok`. Record the case time and the gate's duration beside I0's.
   Rows D3, D6.
3. Into `$WORK/logs/I4-final.log`, sanitised to `$E/I4-final.txt`:
   ```bash
   git rev-parse HEAD; git log --oneline $START..HEAD -- app build.gradle settings.gradle gradle gradle.properties; echo "log-end"
   git status --porcelain --untracked-files=all -- app build.gradle settings.gradle gradle gradle.properties
   git diff --stat $START -- . ':!sdlc'
   git hash-object $OV $SZ $FX $SW $DT
   git grep -h --untracked "@Test" -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"
   git grep -n --untracked "InMemorySharedPreferences" -- app
   git grep -l --untracked TemporaryRecordWriteCost -- app; echo "temporary-grep-exit=$?"
   ```
   Expected: nothing before `log-end`; exactly ` M $OV` and ` M $SZ`; the stat lists those two files; the two "after"
   blobs, then `$FX`, `$SW`, `$DT` with their START blobs; the count `C0`; three lines naming the double (`$OV:188`,
   `$OV:302`, `$SZ:34`); `temporary-grep-exit=1`. **Row:** D8.
4. Write `$W/implementation-log.md` with a block for the story's Implementation Notes: `START`, `C0`, `T0`/`S0`, the four
   measurement lines, the start-up bound, the case time and gate duration before and after, both failing sets. Describe the
   hygiene scan of step 5 in words; do not copy its command into the log or the evidence, or the scan finds its own pattern.
5. Hygiene, last: `grep -rnE '[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+\.[A-Za-z]{2,}|Users[/\\]|AppData' $W/implementation-log.md $E; echo "scan-exit=$?"` prints only
   `scan-exit=1`.

### 4.9 Files for the orchestrator's commit

Code: `$OV`, `$SZ`. Workspace, under `$W`: `plan.md`, `implementation-log.md`, and `evidence/` with `tools/{anchor_check.py,case_time.py}`,
`I0-{start,gate,totals,time}.txt`, `I1-{measure,time}.txt`, `I2-{cases,time}.txt`, `mutation-log.md`,
`{M-L13a,M-U80}-{cases,messages}.txt`, `I4-{gate,totals,time,final}.txt`.

### 4.10 One session; safe stopping points

After I0; after I1 step 5 (temporary class gone, E1 in place); after I2; between the two injections (entry `restored`);
before I4. On resuming: HEAD is still `START`, `git status --porcelain --untracked-files=all -- app` shows what that point
leaves, no entry is open. Never stop during a Gradle run or with an injection applied.

## 5. Test Strategy

One existing test is changed and made stricter; the count stays `C0`. Its power is shown by the two injections, both
failing at backup 2. The double's other user, the record-lock test, runs unedited in I2 and I4.

## 6. Criterion-to-Step Map

| AC | Step |
|----|------|
| AC-1 | 3.1, 3.2; I4 step 3 (blobs) |
| AC-2, AC-3 | 3.2; I2; I3 (the message names the backup) |
| AC-4, AC-5 | I3, M-L13a and M-U80 |
| AC-6 | I1; I4 step 3 (class absent); hand-over item 1 (history) |
| AC-7 | I0 step 3, I2 step 2, I4 step 2 |
| AC-8 | I4 step 3 |
| AC-9 | I0 steps 2 and 3, I4 steps 2 and 3 |

## 7. Decision Table

| Row | If | Then |
|-----|----|------|
| D1 | U-075 is not `done`, or `app/` or a build file has uncommitted changes | Stop before any edit |
| D2 | A blob differs or an anchor does not match at the start | Stop; the planner amends the anchors |
| D3 | A log has no `exit=` line; the test task did not run; or a gate fails | Cut-off run: stop and report. Baseline failing: stop. Final gate failing: record the failing tests, stop. A dependency verification failure is always a stop; an accepted download is not |
| D4 | `cause=NOT-confirmed`, or the measurement fails (a clock or commit assertion included) | Do I1 step 5 (delete the class), then RST. Stop and report the figures; `I1-measure.txt` and `I1-time.txt` stay |
| D5 | A new text does not compile | Record the compiler's lines, RST, stop and report; no improvised fix |
| D6 | A case time over 60 s, in I2 or I4 | The story's stop condition. Record the case time, the start-up bound and `memory_200_backups_ms` from I1, and whether the case ran alone (I2) or in the full gate (I4). RST. Report before anything else is tried |
| D7 | A failing set differs, or this test does not fail at backup 2 | Restore the production file first and record. If its START blob does not come back, stop at once. Otherwise RST, then stop and report |
| D8 | A final check differs | Stop and report; no clean-up by `git checkout` |
| D9 | A tool disappears or a process is killed without a visible reason | Stop and report; no workaround |

## 8. Contracts, Risks, Scope Concerns

**Contracts.** None: no component boundary is crossed. REQ-MODERNIZATION-020 AC-23 stays met as worded.

| # | Risk | Mitigation |
|---|------|------------|
| R1 | The test reads the wrong object and passes on an empty record | "Exactly 50" after every backup; both injections |
| R2 | The writes are not the main cost | Measured first; D4 |
| R3 | Still over 60 s: the provider double's rows grow to 10,000, and the 60 s include Robolectric's start-up when this test is the first of its JVM (up to about 31 s in U-070) | The start-up bound of I1; D6 |
| R4 | A fake clock makes the measurement worthless | L9; the in-run comparison of two clocks |
| R5 | An injection is left in place | Write-ahead log, pristine copy, blob and porcelain checks, I4 step 1 |
| R6 | The temporary class survives | Deleted and checked in I1; checked again in I4; the count check would show it |
| R7 | The double differs from the platform's preferences | It is U-070's reviewed class, its body unchanged; real-file tests remain |

**Scope concerns.** SC-1 (placement differs from ruling 94) is settled by ruling 97. No new one.

## 9. Items for the Orchestrator

1. After the reviews, commit the 4.9 list with explicit paths, between stories. Then run with the commit as `<end>`:
   `git diff --name-only <start>..<end> -- . ':!sdlc'` and `git log --format= --name-only <start>..<end> -- app` (the two test files each),
   and the `@Test` count at `<end>` (`C0`).
2. Copy the Implementation Notes block into the story.
3. U-074's plan names the start count with this story in mind; U-080 leaves the count unchanged.

## 10. Constraints for the Developer

1. Gradle as in 4.0 only; one run at a time; no `&`, no polling, no `sleep` loops, no second Gradle.
2. Never the external `diff` or `cmp`; use `git diff`, `git diff --no-index`, `git hash-object` or `sha256sum`.
3. Edit and Write tools for every file change; the restore by `cp` is the only exception. Production files change only
   under I3, one at a time.
4. Commit, stage, stash or push nothing. No dependency, build, floor, fixture or verification-metadata change.
5. Raw logs and pristine copies stay in the work folder. The JUnit XML carries the host name: never copy one into evidence.
6. No e-mail address, host name, user name or profile path in any repository file.

## 11. Quality Attribute Coverage (ISO/IEC 25010)

| Characteristic | Finding |
|----------------|---------|
| Functional Suitability | The same bound at the same scale, with stricter assertions |
| Performance Efficiency | The purpose: 60 s or less in place of about 5 minutes. A full gate gains less, because classes run in 4 forks |
| Reliability | Deterministic: fixed dates, one thread, no clock in the test |
| Maintainability | One shared double, both users named in its comment; failure messages name the backup |
| Compatibility, Usability, Security, Portability | Not applicable: no production code changes |

## 12. Artifacts Consulted

| Artifact | Path | Purpose |
|----------|------|---------|
| U-080 story | see top | In full |
| REQ-MODERNIZATION-020 (approved) | `sdlc/artifacts/requirements/modernization/REQ-MODERNIZATION-020-backup-completeness-for-late-visible-messages.md` | AC-22 to AC-24 |
| REQ-MODERNIZATION-015 (approved) | `sdlc/artifacts/requirements/modernization/REQ-MODERNIZATION-015-toolchain-and-test-tooling-latest-stable-minsdk-23.md` | AC-13 only |
| Decision appendix | `sdlc/artifacts/build/feasibility/U-062/thunderbird-mail-libraries-feasibility-analysis.md` | Records 18, 26, 29; Record 30, rulings 100 and 104 |
| U-075 plan | `sdlc/artifacts/build/sprints/sprint-024/U-075/plan.md` | Form; 3.6, 4.0, 4.8, 4.9 (again after Amendment A1), 14 |
| U-070 evidence | `sdlc/artifacts/build/sprints/sprint-024/U-070/evidence/mutation-log.md`, `mutations/M-L13a-*.txt`, `I4-new-times.txt`; `qa-results.md` | Recorded sets; times |
| Tests at HEAD | `$SZ`, `$OV`, `$FX`, `$TS/service/LateVisibleSmsBackupTest.kt`, `$TS/preferences/SmsBackupWindowTest.kt` | In full |
| Production at HEAD | `$SW`, `$DT`, `$S/service/WorkerEngineFactory.kt` in full; `$S/service/BackupWorker.kt` (`:150-460`), `$S/preferences/Preferences.java`, `$S/mail/MessageConverter.java`, `$S/mail/DataType.java` in part | What the injected object reaches |
| Build files at HEAD | `app/build.gradle` (part), `build.gradle`, `gradle.properties`, `robolectric.properties` | Forks, reports, floors, SDK pin |
| Robolectric 4.15.1 | cached `sandbox` and `robolectric` jars (`javap`) | L9 |

No other approved requirement or design of the domain was read: the story lists no design, and no production behaviour changes.

## 13. Not Verified

How much of the 60 s is start-up, and whether this test is the first of its JVM (measured as a bound in I1).

The real compile (N3), that the writes are the main cost (N1), the 60 s limit (N2), and that Gradle's XML holds the
test's standard output and escapes messages as assumed (constructed input in section 14; if the four lines are missing
although the test passed, that is row D4).

## 14. Self-Test of the Plan's Commands (ruling 73)

Run in a scratch folder outside the repository. "Scratch repository" is a new Git repository holding the five files of
I0 step 2 as `git show HEAD:` gives them, committed as its start. Embedded files are the copies extracted from this
plan. `\|` stands for `|`.

| # | Command as it stands in the plan | Input | Expected | Observed |
|---|----------------------------------|-------|----------|----------|
| 14.1 | `git hash-object` of the first fenced block after each `FILE:` marker (LF) | this file | `29fc6f0b…`, `e437f4af…`, `df3acec3…`, `4299dfaf…` | As expected |
| 14.2 | E1, M-L13a and M-U80 with the plan's texts; `git hash-object`; `git diff --numstat -- app/src/main` | HEAD's files; the two Java files also with CRLF | each old text once; `f8daee05…`, `5b2aca90…`, `3aa75935…`; `1 1` and `0 1` | As expected |
| 14.3 | Compile of both Kotlin files and the edited double, Kotlin 2.3.21, real Truth, JUnit, Robolectric and preference jars, `android-35` | stubs for the harness, provider double, transport, `SmsFixture` and the three preference classes | exit 0 | exit 0 |
| 14.4 | The timing wrapper over the double: chained `put`s then `commit()`, a `remove` commit, one `apply()` | driver in scratch | 2 commits, 1 apply, time above 0, value stored | As expected |
| 14.5 | The record over 200 x 50 upload writes: unchanged, M-L13a, M-U80, M-L13 (b) | real `SmsBackupWindow`, `DataTypePreferences`, `DataType`; stubs for `R`, `ContextCompat` and annotations | `50/1549` always; 100 at backup 2 (twice); `50/1549` always | As expected |
| 14.6 | I0 step 2: the hash loop, `anchor_check.py`, the `@Test` count | scratch repository | equal hashes; `mismatches=0`, exit 0; a number | As expected (7 in these files) |
| 14.7 | `anchor_check.py` after E1 | scratch repository | `mismatches=1`, so it can fail | As expected |
| 14.8 | I1 step 5: `rm $TMP; git status …; git grep -l --untracked …` | with and without the class | found before; after: ` M $OV`, `temporary-grep-exit=1` | As expected |
| 14.9 | I3 restore by `cp`, `sha256sum`, `git status --porcelain -- app/src/main`; recovery by `git cat-file --filters` | scratch repository, CRLF files | START blob, same sum, empty; recovered file has the same sum | As expected |
| 14.10 | I4 step 3 | scratch repository after both edits | two ` M` lines; five blobs; unchanged count; three lines naming the double | As expected. The draft said four lines; corrected |
| 14.11 | Hand-over item 1's three commands | the same, committed | two files, two files, unchanged count | As expected |
| 14.12 | `case_time.py $R $SIZE 60` | constructed XML: 281.3 s, 12.5 s, a failed case, no file | `OVER-LIMIT` exit 1; `ok` exit 0; `NOT-PASSED` exit 1; `no-xml` exit 1 | As expected; no host name printed |
| 14.13 | I3's message extraction and `grep -cE 'record entries after backup 2[^0-9].*100'` | constructed failure for backup 2, and for backup 20 | `1`; `0` | As expected. U-075's real extracted messages use the same `&#10;` escape |
| 14.14 | `junit_cases.py $R` with the `(FAIL\|ERROR)\|^files=` filter; `junit_totals.py $R` | constructed XML | the failing case and totals | As expected |
| 14.15 | I1 step 4's extraction | constructed standard output with CRLF and a noise line; an empty file | 4 lines; count `0` when empty | As expected |
| 14.16 | EV's filter and the "test task ran" check | constructed gate log with CRLF; an `UP-TO-DATE` line | 4 lines kept, `0`; `1` | As expected |
| 14.17 | The two entry counts of I4 step 1 | constructed log with one open entry and the header's text | `2` and `1` (unequal) | As expected |
| 14.18 | The hygiene scan | clean files; a file with a profile path and an address | `scan-exit=1`; found | As expected; this plan matches only on the scan command itself |
| 14.19 | (A1) `case_time.py $R <fqcn> > <file>; echo "case-exit=$?"; cat <file>` | constructed XML: the temporary class without a limit; 281.3 s with limit 60; the old `\| tee` form | `case-exit=0`, `ok`; `case-exit=1`, `STOP`; 0 with `tee` | As expected: the old form did hide the exit code |
| 14.20 | (A1) I0's copies, then RST with both edits and the temporary class in place | new scratch repository, one CRLF and one LF file | before: two ` M`, one `??`, the check fails; after: two `OK`, `restore-exit=0`, equal hashes, empty status | As expected |
| 14.21 | (A1) RST's recovery with `git cat-file --filters` | the CRLF file, damaged | the recorded sum again | As expected |
| 14.22 | (A1) The hygiene scan on a log that quotes its command, and on one that describes it | two constructed logs | found; not found | As expected |

Not testable here: the Gradle runs and the real XML and log files they write.

## Verdict

**PASS.** The change is two test files with exact texts and blobs. The record's behaviour was run in scratch with the real
record code: 50 entries and 1,549 characters after every backup, 100 entries at backup 2 under either injection. The
cause is measured before the change, on a clock shown to be real, and every stop condition of the story has a row.

## Phase Completion Report
---
story_id: "U-080"
phase: "planning"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-024/U-080/plan.md"
story_status: "in-progress"
current_build_phase: "planning"
errors: []
notes: "Amendment A1: text and evidence commands only, no pinned blob changed. Two test files; six Gradle runs; one session. Not verified: real compile, cause of the cost, the 60 s limit."
---
