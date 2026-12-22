---
artifact_type: plan
story_id: "U-079"
gate_id: "planning"
checkpoint: "planning"
verdict: "PASS"
agent: "Solution Architect"
timestamp: "2026-12-22T22:43:00Z"
iteration: 1
amendment: "A1"
base_commit: "9f59dd16"   # PLAN_HEAD; its app/ equals 806b0f99 (after U-070 and its follow-up tests). The start commit is read at I0
contracts_verified: []
risks_identified: 7
---

# Implementation Plan: U-079 — A Binary Value in the Address or Body of an SMS Row No Longer Stops Every Backup (BUG-031, item 1)

Story: `sdlc/artifacts/build/sprints/sprint-025/U-079-binary-value-in-an-sms-row-no-longer-stops-backups.md` (binding).
Rulings: decision appendix Records 18, 26 (81), 28 (92, 94), 29 (96 to 99). Form: U-075's plan, scaled down.

**The fix in one sentence.** The reader inside `SmsBackupWindow.entryOf(Cursor)` catches `SQLiteException` and returns
`[BLOB]`, as the converter does, so the key made from the phone's row equals the key stored after the upload.

**Planning state.** All code was read with `git show HEAD:<path>` at `9f59dd16` (`git diff --stat 806b0f99 HEAD -- app`
is empty). The working tree under `app/` and `app/build` was not read. Nothing was built or run with Gradle.
Line numbers are HEAD's; the developer locates every place by its text. Amendment A1 was written at `4e2fde75`, which
differs from `9f59dd16` in documents only (`git diff --stat 9f59dd16 4e2fde75 -- app` is empty).

## Amendment A1 (to iteration 1, 2026-12-22, after the plan gates)

Gates on iteration 1: plan-review PASS, contract-verification PASS, expert-depth-check FAIL (warning, form only). The fix,
its blob and the seven injections did not change. The changes below are already worked into the sections; the text there
governs. SC-1 to SC-3 are accepted (Record 30, ruling 103).

| Finding | Change, and where |
|---------|-------------------|
| Depth, criteria 1, 2, 4; ruling 104: no pattern, anti-pattern or source named | New section 1a, the report's text with small additions; marked as recalled |
| Depth, criterion 3; contract O-1: R6 is half the case and gives no alternative | R6 replaced: exact condition, both columns, the per-run limit, the rejected `getBlob` key, and what the acceptance rests on (section 8) |
| Depth, criterion 8; contract O-2; plan-review O-4: the date column | "The date column" (section 1) corrected: Skip reads the date with `getLong` and fails; BUG-031 item 9. Section 8 says "binary address or body". SQLite's ordering, which the gates recalled, was checked on desktop SQLite (S17) |
| Depth, criterion 8: oversized row; recovery; vendor providers | P-1, last bullet; "Recovery of a stuck phone" (section 1) and section 11; "Not tested" in section 10 |
| Plan-review O-1, O-2: an MMS problem shows only in the green run | D6 and D7, R2, I1 and I5 step 4 (the log must not say the red run settles R2) |
| Plan-review O-3: the Edit tool after a `cp` restore | 4.8 step (3) and row D2 |
| Contract O-3: at most 2 skipped tests | I0 step 3, I5 step 2, row D5 |
| Depth, could 1 (ruled: take): a real BLOB | New test `p1_realBlobInADatabase_…`; P-1 says what it proves and does not prove; row D14. F2 and F3 changed |
| Depth, could 4 (ruled: take): `getLong` in the fixture's comment | F1, comment of `UnreadableCellCursor`; no code change |
| Depth, could 2: a per-run limit of 1 | **Declined.** The limit adds no reader and no new way to a key: both loops over the window (`BackupItemsFetcher.java:91`, `:110`) call the reader that `ac1` and `ac3d` test, and the limit's own counting is covered by U-070 (`ac2a`, `ac2b`, `ac21`). No injection would be caught by this test alone. A wrong key is caught by eight end-to-end tests under M-B2 |
| Depth, could 3: address and body both binary | **Declined.** The reader is called once per column and keeps no state between the calls, so a row with both is the two tested cases one after the other. The collision it adds is stated in R6 |
| Ruling 100: `unzip`, `zipinfo` | No line of this plan calls them, or the external `diff` or `cmp`; section 9 says so to the developer |

Totals after A1: **17 tests** (13 red, 4 guards; were 16, 12, 4), 7 injections, 11 Gradle runs (unchanged). New blobs:
F1, F2, F3 (section 3). Changed failing sets: M-B1 13, M-B2 10, M-B4 10; the others are as before.

## 1. What Was Established

| # | Fact | Source |
|---|------|--------|
| L1 | `Window:107-115` reads date, address and body with `row.isNull(index) ? null : row.getString(index)`, unguarded. `Window` = `preferences/SmsBackupWindow.java`, blob `c48dcc5b…` | read |
| L2 | The converter's guard covers **every** column: `catch (SQLiteException ignored)` then `value = "[BLOB]";` (`mail/MessageConverter.java:230`, `:233`). `git grep 'BLOB\]' HEAD -- app` finds only that line | read |
| L3 | Call paths into the reader (IC-1), all through `entryOf(Cursor)`: `service/BackupItemsFetcher.java:91` and `:110` (window rows of a later run), `:126` (forward rows, only while the record holds an entry above the watermark), `:166` (upgrade seeding from `:77`, Skip from `:153`), and `preferences/DataTypePreferences.java:137` (a rejected row, from `service/BackupWorker.kt:367`). Not through it: `DataTypePreferences.java:117` (the converted row's map, which already holds `[BLOB]`) and `:192` (a restore's `ContentValues`, which come from a mail message) | `git grep`, scope verified |
| L4 | The failure path: the exception matches none of `BackupWorker.kt:272-285`, reaches `:168-170` and becomes `Result.failure` with the exception's message under `KEY_FAILURE_REASON`. U-074's `rethrowIfCancelled` in that catch does not change this for a run that was not cancelled | read; U-074 plan 2.1 |
| L5 | U-075 (4.9), U-074 (4.9) and U-080 (its AC-8) list no edit to `SmsBackupWindow.java`, `DataTypePreferences.java`, `BackupItemsFetcher.java`, `MessageConverter.java` or `LateVisibleSmsFixtures.kt`. U-080 edits only `SmsBackupRecordSizeTest.kt` and `LateVisibleSmsOverlapAndGuardsTest.kt` | read in their file lists |
| L6 | JaCoCo floor of `com.zegoggles.smssync.preferences*`: 0.65 (`app/build.gradle:511-519`); last measured 446/545, 81.8 % (U-070, `I9-gates-jacoco.txt`). The fix adds two executable lines (the `catch` and its `return`), both covered by the red tests: about 448/547 | read; line tables of both versions compared in scratch |

### P-1: does Android throw, and what? Yes: `SQLiteException`

- The provider's cursor reaches the app as an `AbstractWindowedCursor` (`BulkCursorToCursorAdaptor` extends it); its
  `getString` calls `CursorWindow.getString`, whose documentation says for `FIELD_TYPE_BLOB`: "a `SQLiteException` is
  thrown". Read in the SDK sources of API 34 and 36.1 (`AbstractWindowedCursor.java:52-55`, `CursorWindow.java:453-454`
  and `:488-489`). The throw itself is native code, which the SDK sources do not contain: not read.
- **Proved in the test environment by `p1_realBlobInADatabase_…` (A1).** It stores a byte array in a TEXT column of an
  in-memory table and reads it through the platform's own `SQLiteCursor` and `CursorWindow`: type BLOB, not null,
  `SQLiteException` from `getString`, and from the fixed reader the key of a row with `[BLOB]`.
  - *What runs:* Robolectric 4.15.1's SQLite in its default mode, `NATIVE` (`SQLiteModeConfigurer`, read; the project sets
    no other). Its Windows library is in the cached jar, so nothing is downloaded (S18). The library holds the message
    "Unable to convert BLOB to string"; the legacy mode's shadow would throw the same type with "Getting string when
    column is blob". The message in `I1-red.txt` shows which mode ran.
  - *What it does not prove:* the behaviour of a phone, of a cursor that crosses a process boundary, of an API level
    other than 29, or of a vendor's SMS provider. That this test behaves as derived is itself not run yet (row D14).
- So the type the converter has caught since 2013 is right, and the story's stop condition for P-1 is not met. No phone
  with such a row was observed.
- The provider double of the other tests returns a `MatrixCursor`, whose `getString` is `value.toString()`: it never throws.
  Hence the new fixture.
- The guard surrounds only the read of one cell. Moving the cursor (`moveToPosition`, `moveToNext`) stays outside it in
  the callers, so a database error while a window is filled is not absorbed. Subclasses of `SQLiteException` thrown by
  the read are absorbed, as in the converter. So a row too big for a cursor window does not become `[BLOB]`, and such rows
  do not share a key: the error comes from the move (`BulkCursorToCursorAdaptor.onMove` asks the provider for a window),
  in the fetch and in the converter's loop alike. It still ends the run, as before this story.

### P-2: `getType()` instead of the `catch`? No; the `catch` is confirmed

- `getType` is right on the phone's cursor (the window's own type) and is passed on by `MergeCursor` and by
  `LateVisibleSmsCursor` (`:54`; `getString` `:47` and `isNull` `:53` likewise). But `AbstractCursor.getType` answers
  `FIELD_TYPE_STRING` unless a cursor overrides it (`AbstractCursor.java:118-123`), and `MatrixCursor` reports a byte array
  as BLOB while its `getString` returns a text.
- The key is right only if this reader and the converter decide alike **for every cursor**. The converter decides by the
  exception, so the reader must too.
- `isNull` is false for a binary value (`AbstractWindowedCursor.java:94-97`: type equals NULL), so `Window:112` reaches
  `getString`.

### P-3: is a row with a binary address uploaded today? Yes

Read, step by step: the address becomes `[BLOB]` (L2); it is not empty (`mail/MessageGenerator.java:86`); the contact
lookup URL-encodes it (`mail/PersonLookup.java:52`) and finds nobody, which gives an unknown person with number `[BLOB]`
(`:77`); without a contact group everybody is included (`MessageGenerator.java:309`); the sender address becomes
`"[BLOB]"@unknown.email`, quoted by the mime4j encoder (`mail/PersonRecord.java:83-86`; the encoder was run on this input
in scratch) and is not parsed again (`:48`). The header `X-smssync-address` is `[BLOB]`. With a contact group the person
has id 0, is in no group, and the row is rejected; a received row is already excluded by the query, a sent one is not
(`service/BackupQueryBuilder.java:159-163`). **The guard test AC-4 (address) is therefore expected to pass at
`<start>`.** If it fails, row D6: stop.

### The date column

**The key** reads it through the same reader. A binary date becomes `[BLOB]`, which is not a number, and `Window:85-89`
returns null: no key, not recorded. Nothing further is needed for the key (AC-6). Two older effects of a binary date stay,
both out of scope:
- the row is uploaded again by every backup (BUG-031, "Observations outside this bug");
- **Skip fails.** `BackupItemsFetcher.java:193` reads the newest date with `getLong(0)`, which is documented to throw
  `SQLiteException` for a BLOB, too, and is not guarded. SQLite sorts a BLOB above every number (S17), so such a row is
  the newest. Older than U-070; item 9 of BUG-031.

### Recovery of a stuck phone (derived from the code)

No reset is needed in any state:

| State of the binary row | Next run with the fix |
|-------------------------|-----------------------|
| Uploaded, entry stored, inside the window | The key equals the stored entry; not uploaded again |
| Upgrade: the seeding threw before the marker was written | The seeding succeeds; the row counts as backed up |
| Rejected by the converter, with or without a watermark | Recorded as examined; the rows after it are uploaded |
| Above the watermark while the record holds an entry above it | Not in the record; uploaded once |
| Any of these with a per-run limit | A recorded row does not use up the limit (`BackupItemsFetcher.java:91-94`) |

## 1a. Patterns, Anti-Patterns and Sources

Chapters and items are recalled as commonly given; the books were not opened for this plan.

**Patterns**
- **Idempotent Receiver** (Hohpe and Woolf, *Enterprise Integration Patterns*, ch. 10). The look-back record is a list of
  keys already handled. It works only if the key made before the upload equals the key stored after it. That is why the
  reader must return the converter's text, and not merely avoid the exception.
- **Decorator** (Gamma et al., *Design Patterns*, ch. 4). `BinaryCellProvider` wraps `ProviderDouble` and adds only the
  failing cells. Subclassing is not possible, because the class is final.
- **Test Stub, variation Saboteur** (Meszaros, *xUnit Test Patterns*, ch. 23). `UnreadableCellCursor` injects the exception
  at the cell. `p1` checks the stub's behaviour against a real database cursor.

**Anti-patterns**
- **Duplicated Code** (Fowler, *Refactoring*, ch. 3). This is the cause of the defect: a second reader of the same columns
  was written without the first one's guard. The fix leaves a small duplicate, the literal `[BLOB]` in two classes. A
  shared constant would remove it, but AC-13 allows no edit to the converter. The comment at the `catch`, M-B7 and SC-3
  cover the gap.
- **Ignored exception** (Bloch, *Effective Java*, Item 77). The `catch` is limited to one type around one cell and returns
  a defined value. `ac7` and M-B5 show that nothing wider is absorbed.

## 2. The Fix (one file, two edits)

`app/src/main/java/com/zegoggles/smssync/preferences/SmsBackupWindow.java`. Each old text occurs exactly once.

**E-1**, old:
```java
import android.database.Cursor;
import android.provider.Telephony;
```
new:
```java
import android.database.Cursor;
import android.database.sqlite.SQLiteException;
import android.provider.Telephony;
```

**E-2**, old:
```java
                final int index = row.getColumnIndex(column);
                return index < 0 || row.isNull(index) ? null : row.getString(index);
```
new:
```java
                final int index = row.getColumnIndex(column);
                try {
                    return index < 0 || row.isNull(index) ? null : row.getString(index);
                } catch (SQLiteException e) {
                    // U-079: a binary (BLOB) value cannot be read as text. This must be the text
                    // MessageConverter.getMessageMap puts in the converted row: the key stored after
                    // the upload is made from that row, and only an equal key stops a second upload.
                    return "[BLOB]";
                }
```

Result: blob `5b2679bfc4ee671d630a796b3e8ee6bbc5e0d6ea` from start blob `c48dcc5b0d386c5d803e3a7a2f1bb30077032f6a`; numstat `9	1`; hunks
`@@ -4,0 +5 @@` and `@@ -112 +113,8 @@`. No log line, no preference key, no signature change. For a cell that does not throw,
the expression is the old one, so keys of normal rows do not change (pinned by `ac5a`).

**Line endings.** The repository holds LF for every file; `core.autocrlf` is true. In the working tree
`SmsBackupWindow.java` and `LateVisibleSmsFixtures.kt` are LF, the other production files named here are CRLF
(`git ls-files --eol`). New files are written with LF. Git's warning "LF will be replaced by CRLF" is expected. Blobs from
`git hash-object <path>` are of the LF form either way.

## 3. New Files (Write tool, text exactly as below, final newline)

`$TS` = `app/src/test/java/com/zegoggles/smssync/service`; `$TL` = the story's `evidence/tools`.

### 3.1 File F1: `$TS/SmsBinaryColumnFixtures.kt` (blob `a9c0c6285883d30a8ae4c8f24753bf7dea496225`)

How it works: `BinaryCellProvider` wraps the harness's `ProviderDouble` and is registered over it for `sms`. It finds the
row of each cursor position by `ProviderQuery.returnedIds`, so it also works for the seed query, which returns no `_id`.
`MmsWithAddressAndText` answers the two extra queries of an MMS (`mail/MmsSupport.java:93`, `:157`). The call log needs
nothing new. The recording transport is U-070's.

```kotlin
package com.zegoggles.smssync.service

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.database.sqlite.SQLiteException
import android.net.Uri

/**
 * U-079: a MatrixCursor that throws when a marked cell is read as text, as Android's CursorWindow
 * does for a binary (BLOB) value (a plain MatrixCursor would turn a byte array into a text). For a
 * marked cell isNull is false and getType is FIELD_TYPE_BLOB. [failures] is keyed by position and
 * column index and makes the exception to throw.
 *
 * Not modelled: a numeric read of a marked cell. On Android getLong throws for a BLOB too; here it
 * returns the stored value, so this cursor cannot show what a binary date does to Skip's newest-date query.
 */
internal class UnreadableCellCursor(
    columns: Array<String>,
    private val failures: Map<Pair<Int, Int>, () -> RuntimeException>
) : MatrixCursor(columns) {

    private fun failure(column: Int) = failures[position to column]

    override fun getString(column: Int): String? {
        failure(column)?.let { throw it() }
        return super.getString(column)
    }

    override fun isNull(column: Int): Boolean = failure(column) == null && super.isNull(column)

    override fun getType(column: Int): Int =
        if (failure(column) != null) Cursor.FIELD_TYPE_BLOB else super.getType(column)
}

/** U-079: the exception Android throws for a BLOB read as text; the message says it is the fixture's. */
internal fun blobReadAsText() = SQLiteException("fixture: BLOB read as text")

/** U-079: one SMS row (date, address, body), positioned on it; the columns in [failures] throw when read as text. */
internal fun smsRow(date: Any?, address: Any?, body: Any?,
                    failures: Map<String, () -> RuntimeException> = emptyMap()): Cursor {
    val columns = arrayOf("date", "address", "body")
    return UnreadableCellCursor(columns, failures.mapKeys { 0 to columns.indexOf(it.key) }).apply {
        addRow(arrayOf(date, address, body))
        moveToFirst()
    }
}

/**
 * U-079: the SMS authority of a [ProviderDouble], with cells that hold a binary value. Every call
 * goes to [rows], which selects, sorts and records as before; the result is copied into an
 * [UnreadableCellCursor], so whatever reads it (the fetch, the record, the converter, the merged
 * look-back cursor) meets the exception at the cell itself.
 *
 * Not modelled: the paging of a real cursor window, and SQLite's own ordering of a binary date
 * (a BLOB sorts above every number); [rows] compares and sorts by the row's stored date.
 */
internal class BinaryCellProvider(private val rows: ProviderDouble) : ContentProvider() {
    private val binary = mutableSetOf<Pair<Long, String>>()

    fun makeBinary(id: Long, column: String) {
        binary.add(id to column)
    }

    override fun onCreate() = true
    override fun getType(uri: Uri): String? = rows.getType(uri)
    override fun insert(uri: Uri, values: ContentValues?): Uri? = rows.insert(uri, values)
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?) =
        rows.update(uri, values, selection, selectionArgs)
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?) =
        rows.delete(uri, selection, selectionArgs)

    override fun query(uri: Uri, projection: Array<out String>?, selection: String?,
                       selectionArgs: Array<out String>?, sortOrder: String?): Cursor? {
        val source = rows.query(uri, projection, selection, selectionArgs, sortOrder) ?: return null
        val ids = rows.queries.last().returnedIds
        val columns = source.columnNames
        val failures = mutableMapOf<Pair<Int, Int>, () -> RuntimeException>()
        ids.forEachIndexed { position, id ->
            columns.forEachIndexed { column, name ->
                if (id to name in binary) failures[position to column] = ::blobReadAsText
            }
        }
        val copy = UnreadableCellCursor(columns, failures)
        while (source.moveToNext()) {
            copy.addRow(Array<Any?>(columns.size) { column ->
                when (source.getType(column)) {
                    Cursor.FIELD_TYPE_NULL -> null
                    Cursor.FIELD_TYPE_INTEGER -> source.getLong(column)
                    else -> source.getString(column)
                }
            })
        }
        source.close()
        return copy
    }
}

/**
 * U-079: the MMS authority of a [ProviderDouble], which has no addresses and parts: this one also
 * answers the two queries the converter sends for a message (content://mms/ID/addr and
 * content://mms/ID/part). Every message has one recipient, [recipient], and one text part.
 */
internal class MmsWithAddressAndText(private val rows: ProviderDouble, private val recipient: String) : ContentProvider() {
    override fun onCreate() = true
    override fun getType(uri: Uri): String? = rows.getType(uri)
    override fun insert(uri: Uri, values: ContentValues?): Uri? = rows.insert(uri, values)
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?) =
        rows.update(uri, values, selection, selectionArgs)
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?) =
        rows.delete(uri, selection, selectionArgs)

    override fun query(uri: Uri, projection: Array<out String>?, selection: String?,
                       selectionArgs: Array<out String>?, sortOrder: String?): Cursor? =
        when (uri.pathSegments.drop(1)) {
            listOf("addr") -> MatrixCursor(arrayOf("address", "type")).apply {
                addRow(arrayOf<Any?>(recipient, PDU_TO))
                addRow(arrayOf<Any?>("insert-address-token", PDU_FROM))
            }
            listOf("part") -> MatrixCursor(arrayOf("_id", "ct", "cl", "text")).apply {
                addRow(arrayOf<Any?>(1L, "text/plain", null, "text of the MMS"))
            }
            else -> rows.query(uri, projection, selection, selectionArgs, sortOrder)
        }

    private companion object {
        const val PDU_FROM = 137
        const val PDU_TO = 151
    }
}
```

### 3.2 File F2: `$TS/SmsBinaryColumnTest.kt` (blob `df8de29494084c704277d3b04e1dc00729a604c4`, 17 tests)

```kotlin
package com.zegoggles.smssync.service

import android.content.ContentValues
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import android.provider.CallLog
import androidx.preference.PreferenceManager
import androidx.work.ListenableWorker
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.mail.DataType
import com.zegoggles.smssync.preferences.SmsBackupWindow
import com.zegoggles.smssync.service.SmsFixture.D
import com.zegoggles.smssync.service.SmsFixture.HOUR
import com.zegoggles.smssync.service.SmsFixture.SENT
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * U-079 (BUG-031, item 1): an SMS whose address or body is a binary value does not stop a backup;
 * it is uploaded once, with "[BLOB]" in place of the value. Driven through BackupWorker.doWork,
 * except the key tests (AC-5 to AC-7, P-1), which call SmsBackupWindow.entryOf(Cursor).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class SmsBinaryColumnTest {

    private lateinit var h: LateSmsHarness
    private lateinit var binarySms: BinaryCellProvider
    private lateinit var mms: ProviderDouble
    private lateinit var calls: ProviderDouble

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        h = LateSmsHarness(RuntimeEnvironment.application)
        binarySms = BinaryCellProvider(h.sms)
        registerProvider(h.context, "sms", binarySms)
    }

    private fun enableMmsAndCallLog() {
        mms = h.registerMms()
        registerProvider(h.context, "mms", MmsWithAddressAndText(mms, FRIEND))
        calls = h.registerCallLog()
        h.dataTypePreferences.setBackupEnabled(true, DataType.CALLLOG)
    }

    /** One backup (or Skip), which must succeed; on failure the message is the worker's failure reason. */
    private fun backup(skip: Boolean = false): RecordingTransport {
        val transport = RecordingTransport()
        val result = h.backup(transport, skip = skip)
        val reason = (result as? ListenableWorker.Result.Failure)?.outputData?.getString(BackupWorker.KEY_FAILURE_REASON)
        assertWithMessage("failure reason").that(reason).isNull()
        assertThat(result).isInstanceOf(ListenableWorker.Result.Success::class.java)
        return transport
    }

    private fun typeOf(m: AppendedMessage) = Regex("X-smssync-datatype=([A-Z]+)").find(m.canonical)!!.groupValues[1]

    /** What a backup uploaded, in order, as "TYPE id". */
    private fun uploads(t: RecordingTransport) = t.appended.map { "${typeOf(it)} ${it.smsId}" }

    /** Date, address and body of the SMS a backup uploaded. */
    private fun smsTexts(t: RecordingTransport) = t.appended.filter { typeOf(it) == "SMS" }.map { it.triple }

    /** Adds an SMS whose [column] ("address" or "body") holds a binary value. */
    private fun addBinary(date: Long, column: String): Long {
        val id = if (column == "address") h.sms.add(date, STORED, "text beside a binary address")
                 else h.sms.add(date, "+15550100002", STORED)
        binarySms.makeBinary(id, column)
        return id
    }

    /** The upload of a row made by [addBinary]. */
    private fun binaryText(date: Long, column: String) =
        if (column == "address") "$date|[BLOB]|text beside a binary address" else "$date|+15550100002|[BLOB]"

    private fun establishWatermarkAtD() {
        val id = h.sms.add(D, FRIEND, "watermark row", person = FRIEND_RAW_ID)
        assertThat(uploads(backup())).containsExactly("SMS $id")
        assertThat(h.watermark()).isEqualTo(D)
        assertThat(h.dataTypePreferences.hasSmsBackupRecordMarker()).isTrue()
    }

    // ---- AC-1: the fetch of a later run --------------------------------------------------------

    private fun laterRuns(column: String) {
        enableMmsAndCallLog()
        val before = h.sms.add(D, FRIEND, "normal before")
        val binary = addBinary(D + MINUTE, column)
        val after = h.sms.add(D + 2 * MINUTE, FRIEND, "normal after")
        val first = backup()
        assertThat(uploads(first)).containsExactly("SMS $before", "SMS $binary", "SMS $after").inOrder()

        val new = h.sms.add(D + 3 * MINUTE, FRIEND, "new")
        val newMms = mms.add(D / 1000 + 240, null, null, type = SENT)
        val newCall = calls.add(D + 5 * MINUTE, FRIEND, null, type = CallLog.Calls.INCOMING_TYPE)
        val second = backup()
        assertThat(uploads(second)).containsExactly("SMS $new", "MMS $newMms", "CALLLOG $newCall").inOrder()
        assertWithMessage("transport calls of a backup with nothing new").that(backup().calls).isEmpty()

        assertThat(smsTexts(first) + smsTexts(second)).containsExactly(
            "$D|$FRIEND|normal before", binaryText(D + MINUTE, column),
            "${D + 2 * MINUTE}|$FRIEND|normal after", "${D + 3 * MINUTE}|$FRIEND|new").inOrder()
    }

    /** AC-1, body. */
    @Test
    fun ac1_binaryBody_laterBackupsSucceed_rowUploadedOnce() = laterRuns("body")

    /** AC-1, address. */
    @Test
    fun ac1_binaryAddress_laterBackupsSucceed_rowUploadedOnce() = laterRuns("address")

    // ---- AC-2: the recording of a row the converter rejects --------------------------------------

    /**
     * Body: the address is empty, so the converter rejects the row. Address: a sent row, which the
     * query lets through whatever the contact group is, and "[BLOB]" is not in the group.
     */
    private fun rejectedRow(column: String, watermarkStored: Boolean) {
        if (column == "address") {
            val contacts = h.registerContacts()
            contacts.contacts[FRIEND] = 7L to FRIEND_RAW_ID
            contacts.groups[5L] = mutableListOf(FRIEND)
            PreferenceManager.getDefaultSharedPreferences(h.context).edit().putString("backup_contact_group", "5").commit()
        }
        enableMmsAndCallLog()
        if (watermarkStored) establishWatermarkAtD()

        val date = D + MINUTE
        val rejected = if (column == "address") h.sms.add(date, STORED, "sent text", type = SENT)
                       else h.sms.add(date, "", STORED)
        binarySms.makeBinary(rejected, column)
        val normal = h.sms.add(D + 2 * MINUTE, FRIEND, "normal", person = FRIEND_RAW_ID)
        val waitingMms = mms.add(D / 1000 + 180, null, null, type = SENT)
        val waitingCall = calls.add(D + 4 * MINUTE, FRIEND, null, type = CallLog.Calls.INCOMING_TYPE)

        assertThat(uploads(backup())).containsExactly("SMS $normal", "MMS $waitingMms", "CALLLOG $waitingCall").inOrder()
        assertThat(h.dataTypePreferences.getSmsBackupRecord()).contains(
            if (column == "address") SmsBackupWindow.entryOf(date.toString(), "[BLOB]", "sent text")
            else SmsBackupWindow.entryOf(date.toString(), "", "[BLOB]"))
        assertWithMessage("transport calls of the next backup").that(backup().calls).isEmpty()
    }

    /** AC-2, body, no watermark stored. */
    @Test
    fun ac2_binaryBody_rejectedRow_firstRun_recordedAndTheRestUploaded() = rejectedRow("body", watermarkStored = false)

    /** AC-2, body, with a watermark and the marker. */
    @Test
    fun ac2_binaryBody_rejectedRow_laterRun_recordedAndTheRestUploaded() = rejectedRow("body", watermarkStored = true)

    /** AC-2, address, no watermark stored. */
    @Test
    fun ac2_binaryAddress_rejectedRow_firstRun_recordedAndTheRestUploaded() = rejectedRow("address", watermarkStored = false)

    /** AC-2, address, with a watermark and the marker. */
    @Test
    fun ac2_binaryAddress_rejectedRow_laterRun_recordedAndTheRestUploaded() = rejectedRow("address", watermarkStored = true)

    // ---- AC-3: the other ways into the key ---------------------------------------------------------

    /** AC-3 (a): a watermark from the version before U-070 and no marker: both rows count as backed up. */
    @Test
    fun ac3a_upgradeSeeding_binaryRowsNotUploaded_newSmsUploaded() {
        h.dataTypePreferences.setMaxSyncedDate(DataType.SMS, D)
        addBinary(D - 2 * HOUR, "body")
        addBinary(D - HOUR, "address")
        val new = h.sms.add(D + MINUTE, FRIEND, "new")
        assertThat(uploads(backup())).containsExactly("SMS $new")
        assertThat(backup().calls).isEmpty()
    }

    /** AC-3 (b): Skip records both rows; only an SMS that arrives later is uploaded. */
    @Test
    fun ac3b_skip_binaryRowsNotUploaded_laterSmsUploaded() {
        addBinary(D - 2 * HOUR, "body")
        addBinary(D - HOUR, "address")
        h.sms.add(D, FRIEND, "newest at Skip")
        assertThat(backup(skip = true).calls).isEmpty()
        assertThat(h.watermark()).isEqualTo(D)
        val later = h.sms.add(D + MINUTE, FRIEND, "after Skip")
        assertThat(uploads(backup())).containsExactly("SMS $later")
    }

    /** AC-3 (c): the record holds an entry above the watermark (a rejected normal row), so the new rows are looked up in it. */
    @Test
    fun ac3c_entryAboveTheWatermark_binaryRowsUploadedOnce() {
        establishWatermarkAtD()
        h.sms.add(D + 1000, "", "no address")
        assertThat(backup().appended).isEmpty()
        assertThat(h.watermark()).isEqualTo(D)
        val rows = listOf(addBinary(D + 2000, "body"), addBinary(D + 3000, "address"))
        assertThat(uploads(backup())).containsExactlyElementsIn(rows.map { "SMS $it" }).inOrder()
        assertThat(uploads(backup())).isEmpty()
    }

    /** AC-3 (d): rows that become visible late are read through the merged look-back cursor. */
    @Test
    fun ac3d_binaryRowsVisibleLate_uploadedOnce() {
        val rows = listOf(addBinary(D - 2 * HOUR, "body"), addBinary(D - HOUR, "address"))
        rows.forEach { h.sms.hide(it) }
        establishWatermarkAtD()
        rows.forEach { h.sms.release(it) }
        val run = backup()
        assertThat(uploads(run)).containsExactlyElementsIn(rows.map { "SMS $it" }).inOrder()
        assertThat(smsTexts(run)).containsExactly(binaryText(D - 2 * HOUR, "body"), binaryText(D - HOUR, "address")).inOrder()
        assertThat(uploads(backup())).isEmpty()
    }

    // ---- AC-4: the first run (guard) -----------------------------------------------------------

    private fun firstRun(column: String) {
        h.sms.add(D, FRIEND, "normal before")
        addBinary(D + MINUTE, column)
        h.sms.add(D + 2 * MINUTE, FRIEND, "normal after")
        assertThat(smsTexts(backup())).containsExactly(
            "$D|$FRIEND|normal before", binaryText(D + MINUTE, column), "${D + 2 * MINUTE}|$FRIEND|normal after").inOrder()
    }

    /** AC-4, body. */
    @Test
    fun ac4_firstRun_binaryBody_uploadedWithTheBlobText() = firstRun("body")

    /** AC-4, address. */
    @Test
    fun ac4_firstRun_binaryAddress_uploadedWithTheBlobText() = firstRun("address")

    // ---- AC-5 to AC-7: the key --------------------------------------------------------------------

    /** AC-5 (a): the keys of normal rows, as SmsBackupWindowTest pins them for the text form. */
    @Test
    fun ac5a_normalRows_keysUnchanged() {
        assertThat(SmsBackupWindow.entryOf(smsRow(D, "+15550100001", "hello"))).isEqualTo("1700000000000:d6a72b9c218f03eb")
        assertThat(SmsBackupWindow.entryOf(smsRow(D, null, null))).isEqualTo("1700000000000:3706ccdcb316cbe4")
    }

    /** AC-5 (b): the key of a binary row, and the same key from the row the converter stores after the upload. */
    @Test
    fun ac5b_binaryCells_sameKeyAsTheConvertedRow() {
        val binaryBody = SmsBackupWindow.entryOf(smsRow(D, "+15550100001", STORED, mapOf("body" to ::blobReadAsText)))
        assertThat(binaryBody).isEqualTo("1700000000000:34fff912efb1ceac")
        assertThat(binaryBody).isEqualTo(SmsBackupWindow.entryOf(
            mapOf("date" to D.toString(), "address" to "+15550100001", "body" to "[BLOB]")))

        val binaryAddress = SmsBackupWindow.entryOf(smsRow(D, STORED, "hello", mapOf("address" to ::blobReadAsText)))
        assertThat(binaryAddress).isEqualTo("1700000000000:405f39e6f69b5545")
        assertThat(binaryAddress).isEqualTo(SmsBackupWindow.entryOf(
            mapOf("date" to D.toString(), "address" to "[BLOB]", "body" to "hello")))
    }

    /** AC-6: a binary date gives no key and no exception. */
    @Test
    fun ac6_binaryDate_noKey() {
        assertThat(SmsBackupWindow.entryOf(smsRow(D, "+15550100001", "hello", mapOf("date" to ::blobReadAsText)))).isNull()
    }

    /** AC-7: only SQLiteException is absorbed, as in the converter. */
    @Test
    fun ac7_anotherException_isNotAbsorbed() {
        val row = smsRow(D, "+15550100001", "hello", mapOf("body" to { IllegalStateException("fixture: row not readable") }))
        assertThrows(IllegalStateException::class.java) { SmsBackupWindow.entryOf(row) }
    }

    // ---- P-1: a real BLOB ----------------------------------------------------------------------------

    /**
     * P-1: a BLOB in a TEXT column of an in-memory SQLite table, read through the platform's own
     * SQLiteCursor and CursorWindow: it behaves as [UnreadableCellCursor] does (type BLOB, not null,
     * SQLiteException from getString), and the key is the one of a row with the text "[BLOB]".
     * The database is Robolectric's; no phone and no vendor's SMS provider is involved.
     */
    @Test
    fun p1_realBlobInADatabase_throwsTheCaughtType_andGivesTheBlobKey() {
        SQLiteDatabase.create(null).use { db ->
            db.execSQL("CREATE TABLE sms (date INTEGER, address TEXT, body TEXT)")
            db.insertOrThrow("sms", null, ContentValues().apply {
                put("date", D); put("address", "+15550100001"); put("body", byteArrayOf(1, 2, 3))
            })
            db.query("sms", arrayOf("date", "address", "body"), null, null, null, null, null).use { row ->
                assertThat(row.moveToFirst()).isTrue()
                assertThat(row.getType(2)).isEqualTo(Cursor.FIELD_TYPE_BLOB)
                assertThat(row.isNull(2)).isFalse()
                assertThrows(SQLiteException::class.java) { row.getString(2) }
                assertThat(SmsBackupWindow.entryOf(row)).isEqualTo("1700000000000:34fff912efb1ceac")
            }
        }
    }

    private companion object {
        const val MINUTE = 60_000L
        const val FRIEND = "+15550200001"
        const val FRIEND_RAW_ID = 70L
        /** The double's value of a binary cell; it must never reach an upload or a key. */
        const val STORED = "value of the binary cell"
    }
}
```

### 3.3 File F3: `$TL/u079_check.py` (blob `e204e6f2d3c9ad43f3e4c9d7dc0aeb4557977ee2`)

Two checks: `text` counts every anchor (this plan's, the fixture names it uses, and the three lines of AC-12); `cases`
compares a run's failing set with table 4.8 and, for the red run and M-B1, M-B3 and M-B4, checks that every failure is
the `SQLiteException`: the fixture's own, or for `p1` the database's, thrown out of `entryOf`.

```python
"""U-079 checks. From the repository root:
  python -I -X utf8 u079_check.py text start|fixed      every anchor of the plan, counted in the working tree
  python -I -X utf8 u079_check.py cases <id> <results>  failing set of SmsBinaryColumnTest against plan table 4.8
Exit 0 only when everything matches. Line endings are normalised before counting."""
import os, sys
import xml.etree.ElementTree as ET

S = 'app/src/main/java/com/zegoggles/smssync/'
T = 'app/src/test/java/com/zegoggles/smssync/service/'
W, MC, BW = S + 'preferences/SmsBackupWindow.java', S + 'mail/MessageConverter.java', S + 'service/BackupWorker.kt'
PR, FE, FX = S + 'preferences/DataTypePreferences.java', S + 'service/BackupItemsFetcher.java', T + 'LateVisibleSmsFixtures.kt'
READ = 'return index < 0 || row.isNull(index) ? null : row.getString(index);\n'
# (name, file, text, count at start, count after the fix); a text ending in \n and starting a line is a whole line
ANCHORS = [
    ('E1-old', W, 'import android.database.Cursor;\nimport android.provider.Telephony;\n', 1, 0),
    ('E1-new', W, 'import android.database.sqlite.SQLiteException;\n', 0, 1),
    ('E2-old', W, '                final int index = row.getColumnIndex(column);\n                ' + READ, 1, 0),
    ('E2-new', W, '                try {\n                    ' + READ, 0, 1),
    ('M-B1..4', W, '                    return "[BLOB]";\n', 0, 1),
    ('M-B5', W, '                } catch (SQLiteException e) {\n', 0, 1),
    ('M-B6', W, '                    ' + READ, 0, 1),
    ('M-B7', MC, '                value = "[BLOB]";\n', 1, 1),
    ('CONV-catch', MC, '            } catch (SQLiteException ignored) {\n', 1, 1),
    ('KEY-window', FE, 'SmsBackupWindow.entryOf(window)', 2, 2),
    ('KEY-forward', FE, 'SmsBackupWindow.entryOf(forward)', 1, 1),
    ('KEY-seed', FE, 'SmsBackupWindow.entryOf(cursor)', 1, 1),
    ('KEY-prefs', PR, 'SmsBackupWindow.entryOf(row)', 2, 2),
    ('KEY-restore', PR, 'SmsBackupWindow.entryOf(values)', 1, 1),
    ('M-L11', BW, '\n        val confirmedMaxDate: Long = transport.appendMessages(folder, result)\n', 1, 1),
    ('M-L20', BW, '\n                    if (cursor.type == DataType.SMS) {\n', 1, 1),
    ('M-L22', BW, '\n                if (type == DataType.SMS) {\n', 1, 1),
    ('BW-reason', BW, 'const val KEY_FAILURE_REASON = "failure_reason"', 1, 1),
    ('FX-double', FX, 'internal class ProviderDouble(private val kind: DataType) : ContentProvider() {\n', 1, 1),
    ('FX-ids', FX, '    val returnedIds: List<Long>,\n', 1, 1),
    ('FX-message', FX, '    val triple: String get() = "$date|$address|$body"\n', 1, 1),
    ('FX-register', FX, 'internal fun registerProvider(context: Context, authority: String, provider: ContentProvider) {\n', 1, 1),
    ('FX-harness', FX, 'internal class LateSmsHarness(val context: Context) {\n', 1, 1),
    ('FX-backup', FX, '    fun backup(transport: MailTransport, skip: Boolean = false,', 1, 1),
    ('FX-contacts', FX, '    val groups = mutableMapOf<Long, MutableList<String>>()\n', 1, 1),
]

A1 = {'ac1_binaryBody_laterBackupsSucceed_rowUploadedOnce', 'ac1_binaryAddress_laterBackupsSucceed_rowUploadedOnce'}
A2B = {'ac2_binaryBody_rejectedRow_firstRun_recordedAndTheRestUploaded', 'ac2_binaryBody_rejectedRow_laterRun_recordedAndTheRestUploaded'}
A2A = {'ac2_binaryAddress_rejectedRow_firstRun_recordedAndTheRestUploaded', 'ac2_binaryAddress_rejectedRow_laterRun_recordedAndTheRestUploaded'}
SEEDS = {'ac3a_upgradeSeeding_binaryRowsNotUploaded_newSmsUploaded', 'ac3b_skip_binaryRowsNotUploaded_laterSmsUploaded'}
TWICE = {'ac3c_entryAboveTheWatermark_binaryRowsUploadedOnce', 'ac3d_binaryRowsVisibleLate_uploadedOnce'}
A4 = {'ac4_firstRun_binaryBody_uploadedWithTheBlobText', 'ac4_firstRun_binaryAddress_uploadedWithTheBlobText'}
K5A, K5B = {'ac5a_normalRows_keysUnchanged'}, {'ac5b_binaryCells_sameKeyAsTheConvertedRow'}
K6, K7 = {'ac6_binaryDate_noKey'}, {'ac7_anotherException_isNotAbsorbed'}
REAL = {'p1_realBlobInADatabase_throwsTheCaughtType_andGivesTheBlobKey'}
ALL = A1 | A2B | A2A | SEEDS | TWICE | A4 | K5A | K5B | K6 | K7 | REAL
RED = A1 | A2B | A2A | SEEDS | TWICE | K5B | K6 | REAL
body = lambda names: {n for n in names if 'binaryBody' in n}
SETS = {
    'RED': RED, 'GREEN': set(), 'M-B1': RED,
    'M-B2': A1 | A2B | A2A | TWICE | K5B | REAL,
    'M-B3': (A1 - body(A1)) | A2A | SEEDS | TWICE | K5B | K6,
    'M-B4': body(A1) | A2B | SEEDS | TWICE | K5B | K6 | REAL,
    'M-B5': K7, 'M-B6': K5A, 'M-B7': A1 | TWICE | A4,
}
REASON = 'fixture: BLOB read as text'   # every failure of these runs must be the SQLiteException: the fixture's,
REAL_REASON = 'android.database.sqlite.SQLiteException: '   # or, thrown out of entryOf in REAL, the database's own
REASON_RUNS = {'RED', 'M-B1', 'M-B3', 'M-B4'}


def text(mode):
    bad = 0
    for name, path, needle, *counts in ANCHORS:
        with open(path, encoding='utf-8', newline='') as f:
            found = f.read().replace('\r\n', '\n').count(needle)
        want = counts[mode == 'fixed']
        bad += found != want
        print(f"{'ok ' if found == want else 'BAD'} {name} found={found} expected={want} {path}")
    for p in (T + 'SmsBinaryColumnFixtures.kt', T + 'SmsBinaryColumnTest.kt'):
        there, want = os.path.exists(p), mode == 'fixed'
        bad += there != want
        print(f"{'ok ' if there == want else 'BAD'} exists={there} expected={want} {p}")
    print(f'RESULT mode={mode} mismatches={bad}')
    return bad == 0


def cases(run, results):
    failed, seen, wrong = set(), set(), []
    root = ET.parse(os.path.join(results, 'TEST-com.zegoggles.smssync.service.SmsBinaryColumnTest.xml')).getroot()
    for tc in root.iter('testcase'):
        name = tc.get('name')
        seen.add(name)
        el = next((e for e in (tc.find('failure'), tc.find('error'), tc.find('skipped')) if e is not None), None)
        if el is not None:
            failed.add(name)
            message = ' / '.join((el.get('message') or '').split('\n'))[:200]
            if run in REASON_RUNS and not (message.startswith(REAL_REASON) if name in REAL else REASON in message):
                wrong.append(name)
            print(f"FAIL {name} [{el.get('type')}] {message}")
    ok = seen == ALL and failed == SETS[run] and not wrong
    for label, names in (('not run', ALL - seen), ('unknown', seen - ALL), ('expected to fail, passed', SETS[run] - failed),
                         ('failed, not expected', failed - SETS[run]), ('failed for another reason', wrong)):
        for n in sorted(names):
            print(f'BAD {label}: {n}')
    print(f"RESULT run={run} cases={len(seen)} failed={len(failed)} expected={len(SETS[run])} {'matches' if ok else 'DOES NOT MATCH'}")
    return ok


if __name__ == '__main__':
    a = sys.argv[1:]
    if len(a) == 2 and a[0] == 'text' and a[1] in ('start', 'fixed'):
        sys.exit(0 if text(a[1]) else 1)
    if len(a) == 3 and a[0] == 'cases' and a[1] in SETS:
        sys.exit(0 if cases(a[1], a[2]) else 1)
    sys.exit(__doc__)
```

## 4. Steps

### 4.0 Conventions

```bash
unset MSYS_NO_PATHCONV          # from the repository root, in every call
W=sdlc/artifacts/build/sprints/sprint-025/U-079; E=$W/evidence; M=$E/mutations; TL=$E/tools
T=sdlc/artifacts/build/sprints/sprint-020/U-063/evidence/tools          # read-only: sanitize.py, junit_totals.py, jacoco_pkgs.py
U69T=sdlc/artifacts/build/sprints/sprint-024/U-069/evidence/tools       # read-only: jacoco_classes.py
R=app/build/test-results/testDebugUnitTest; JX=app/build/reports/jacoco/jacocoTestReport/jacocoTestReport.xml
MS=app/src/main/java/com/zegoggles/smssync; TS=app/src/test/java/com/zegoggles/smssync/service
WIN=$MS/preferences/SmsBackupWindow.java; MC=$MS/mail/MessageConverter.java; BW=$MS/service/BackupWorker.kt
P=com.zegoggles.smssync.service; NEW="--tests $P.SmsBinaryColumnTest"
REG="--tests $P.LateVisibleSmsRegressionTest --tests $P.LateVisibleSmsBackupTest --tests $P.LateVisibleSmsSkipResetRestoreTest --tests $P.LateVisibleSmsOverlapAndGuardsTest --tests $P.BackupQueryBuilderWindowTest --tests $P.SmsBackupRecordSizeTest --tests com.zegoggles.smssync.preferences.SmsBackupWindowTest"
WORK=<a u079-work folder in the developer's own session scratch folder>  # raw logs, pristine copies; never named in a repository file
START=<the commit recorded in I0>
```
Shell state does not persist; each call sets what it needs.

- **GATE(name)** (only I0 and I5):
  `rm -rf $R; ./gradlew --console=plain :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification :app:assembleRelease :app:jacocoTestReport > $WORK/logs/<name>.log 2>&1; echo "exit=$?" >> $WORK/logs/<name>.log`
  Expected 5 to 6 minutes after U-080, possibly more. Tool timeout 600000 ms. The harness may move it to the background:
  wait for the completion notice, never poll, start nothing else, then read the log. A log whose last line is not
  `exit=<n>` is a cut-off run (row D9).
- **TR(name, classes)** (all other runs):
  `rm -rf $R; ./gradlew --console=plain :app:testDebugUnitTest $NEW > $WORK/logs/<name>.log 2>&1; echo "exit=$?" >> $WORK/logs/<name>.log`
  (`$NEW $REG` where stated; both unquoted).
- **SAN(in, out)**: `python -I -X utf8 $T/sanitize.py <in> <out>`; for gate logs add
  `--grep '^(BUILD |FAILURE|> Task :app:(assemble|test|jacoco|lintVital|compile)|exit=)|tests completed|FAILED$|^e: |error:'`.
- Timestamps: `date -u +%Y-%m-%dT%H:%M:%SZ` at that moment.

### I0 — Start state and baseline

1. Create `$WORK/logs`, `$WORK/pristine`, `$M`, `$TL`. Write F3; `git hash-object $TL/u079_check.py` equals its blob (row D4).
2. Into `$WORK/logs/I0-start.log`, then SAN to `$E/I0-start.txt`:
   ```bash
   date -u +%Y-%m-%dT%H:%M:%SZ; git rev-parse HEAD; git merge-base --is-ancestor 9f59dd16 HEAD; echo "plan-head-ancestor-exit=$?"
   git log --oneline 9f59dd16..HEAD -- app gradle build.gradle settings.gradle k9mail-vendored
   grep -n '^status' sdlc/artifacts/build/sprints/sprint-025/U-074-*.md sdlc/artifacts/build/sprints/sprint-024/U-080-*.md
   git status --porcelain --untracked-files=all -- app k9mail-vendored build.gradle settings.gradle gradle; echo "porcelain-end"
   python -I -X utf8 $TL/u079_check.py text start; echo "text-exit=$?"
   git rev-parse HEAD:$WIN HEAD:$MC HEAD:$BW; git ls-files --eol $WIN $MC
   git grep -n "SmsBackupWindow.entryOf(" HEAD -- app/src/main
   git grep -h "@Test" HEAD -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"
   for l in '        val confirmedMaxDate: Long = transport.appendMessages(folder, result)' '                    if (cursor.type == DataType.SMS) {' '                if (type == DataType.SMS) {'; do git show HEAD:$BW | grep -c -x -F -- "$l"; done
   ./gradlew --status
   ```
   Expected: `plan-head-ancestor-exit=0`; both stories `done`; nothing before `porcelain-end`; `RESULT mode=start
   mismatches=0`, `text-exit=0`; `$WIN` `c48dcc5b…`, `$MC` `b5c6a75b…`, `$BW` whatever U-074 left (recorded); seven
   `entryOf` lines as in L3; the count recorded as `C0` with the commit id (no expected value); `1`, `1`, `1` (AC-12); no
   daemon `BUSY` (an `IDLE` one is normal, ruling 96). Record `START=$(git rev-parse HEAD)`. Rows D1 to D3.
3. GATE(`I0-gate`). SAN to `$E/I0-gate.txt`;
   `python -I -X utf8 $T/junit_totals.py $R > $E/I0-junit-totals.txt; python -I -X utf8 $T/jacoco_pkgs.py $JX > $E/I0-jacoco-packages.txt`.
   Expected `exit=0`, `failures=0 errors=0`; `tests=T0`, `skipped=S0` and the `com.zegoggles.smssync.preferences` line
   recorded. `S0` must be 2 or less (REQ-MODERNIZATION-015 AC-13). Row D5.
4. Start `$W/implementation-log.md` with `START`, `C0`, `T0`, `S0` and the coverage line.

### I1 — Tests first

Write F1 and F2. `git hash-object $TS/SmsBinaryColumnFixtures.kt $TS/SmsBinaryColumnTest.kt` equals the two blobs (D4);
`git status --porcelain --untracked-files=all -- app` lists exactly these two as `??`. TR(`I1-red`, `$NEW`), expected
`exit=1`. Then:
```bash
python -I -X utf8 $TL/u079_check.py cases RED $R > $WORK/logs/I1-cases.log; echo "cases-exit=$?" >> $WORK/logs/I1-cases.log
```
SAN to `$E/I1-red.txt`. Expected `RESULT run=RED cases=17 failed=13 expected=13 matches`, `cases-exit=0`: 13 red, 4
guards passing (5.1). Row D6; for `p1`, row D14. No MMS is converted in this run: `ac1` and `ac2` fail before that point,
so a clean red run does **not** settle risk R2, and the log must not say it does. No production file has been edited.

### I2 — The fix and the green run

1. E-1 and E-2 with the Edit tool. Into `$WORK/logs/I2-checks.log`, SAN to `$E/I2-checks.txt`:
   ```bash
   python -I -X utf8 $TL/u079_check.py text fixed; echo "text-exit=$?"
   git hash-object $WIN; git diff --numstat HEAD -- app/src/main; git diff -U0 HEAD -- $WIN | grep '^@@'
   git status --porcelain --untracked-files=all -- app
   ```
   Expected: `mismatches=0`; the blob, numstat and hunks of section 2; ` M $WIN` and the two `??` lines. Row D4.
2. TR(`I2-green`, `$NEW $REG`), expected `exit=0`. `u079_check.py cases GREEN $R` (into `$E/I2-green.txt` like above):
   `failed=0 … matches`; `python -I -X utf8 $T/junit_totals.py $R >> $E/I2-green.txt`: `files=8 tests=73 failures=0
   errors=0 skipped=0` (17 new, U-070's 50, the six follow-up tests). The first MMS conversion happens here (R2). Row D7.

### I3 — Pristine copies

```bash
cp $WIN $MC $WORK/pristine/; sha256sum $WIN $MC > $WORK/pristine.sha256; cat $WORK/pristine.sha256; HW=$(git hash-object -w $WIN); echo "HW=$HW"
```
The two hashes and `HW` go into the header of `$E/mutation-log.md`.

### I4 — Seven failure injections (4.8), in table order

### I5 — End

1. Clean check (4.8), and `grep -cE '^### [^ ]+ APPLYING ' $E/mutation-log.md` equals `grep -cE '^(- )?restored: ' $E/mutation-log.md` (7 and 7). Row D8.
2. GATE(`I5-gate`), evidence as at I0 (`I5-…`), plus
   `python -I -X utf8 $U69T/jacoco_classes.py $JX com/zegoggles/smssync/preferences | grep SmsBackupWindow > $E/I5-window-classes.txt`.
   Expected `exit=0`; `tests=T0 + 17`; failures 0; skipped not above `S0`, so not above 2; the `preferences` ratio not below I0's; the
   class `SmsBackupWindow$3` with `missed=0`. Row D5.
3. Final checks into `$WORK/logs/I5-final.log`, SAN to `$E/I5-final-checks.txt`:
   ```bash
   python -I -X utf8 $TL/u079_check.py text fixed; echo "text-exit=$?"
   sha256sum -c --quiet $WORK/pristine.sha256; echo "sha-exit=$?"
   git hash-object $WIN $TS/SmsBinaryColumnFixtures.kt $TS/SmsBinaryColumnTest.kt
   git status --porcelain --untracked-files=all -- app
   git diff --name-only $START -- app/src/main
   git diff --quiet $START -- app/src/test; echo "tests-unchanged-exit=$?"
   git diff $START -- app/src/main | grep -E '^\+.*(Log\.|_KEY)'; echo "new-log-exit=$?"
   git diff --name-only $START -- build.gradle app/build.gradle k9mail-vendored settings.gradle gradle sdlc/artifacts/design sdlc/artifacts/requirements
   git log --oneline $START..HEAD -- app k9mail-vendored build.gradle settings.gradle gradle
   git diff --quiet $START -- $BW; echo "worker-unchanged-exit=$?"
   git grep --untracked -h "@Test" -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"
   git grep -n "SmsBackupWindow.entryOf(" -- app/src/main
   ```
   Expected: `mismatches=0`; `sha-exit=0`; the three blobs; ` M $WIN` and two `??`; only `$WIN`;
   `tests-unchanged-exit=0`; `new-log-exit=1`; no build, design or requirement file; no code commit;
   `worker-unchanged-exit=0` (so the three counts of I0 still hold; the tool counts them again, AC-12); `C0 + 17`; the seven
   lines of I0. These are the working-tree forms; section 9 gives the forms on the commit. Row D8.
4. Finish the implementation log: the 17 tests with their red or guard label; the counts; P-1 to P-3 (section 1); AC-16's
   line "not run: not reachable without another app"; the red output for the story's notes, with
   `p1`'s message (P-1). R2 is reported as settled by the green run, not by the red run.
5. Hygiene scan, last: `grep -rnE '[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+\.[A-Za-z]{2,}|Users[/\\]|AppData' $W/implementation-log.md $E; echo "scan-exit=$?"` → `scan-exit=1`.

### 4.8 Injection protocol and table

Header of `$E/mutation-log.md`: the protocol in one paragraph, `START`, the two hashes, `HW`, and the recovery note: "If an
entry says `APPLYING` and has no `restored` line, nothing else runs until its file is restored with `cp` from the pristine
copy; if that copy is lost, `git cat-file blob <HW> > $WIN` (`git cat-file --filters --path=$WIN <HW> > $WIN` if I0 showed
`w/crlf`), or `git cat-file --filters HEAD:$MC > $MC`. Never `git checkout` or `git restore`: they would remove the fix."

**Clean check:** `sha256sum -c --quiet $WORK/pristine.sha256` exits 0 without a line, and
`git status --porcelain -- app/src/main` prints exactly ` M $WIN`.

**Each entry:** (1) clean check; (2) write `### <id> APPLYING <time>` with file, its `sha256sum`, the edit and the expected
failing set; (3) one Edit (after a `cp` restore the Edit tool may ask for the file to be read again: read it and repeat the
same edit), then `git hash-object <file>` equals the table's blob (this proves the edit is the planned one);
(4) TR(`<id>`, `$NEW`), then `u079_check.py cases <id> $R` into `$WORK/logs/<id>-cases.log`; (5) restore at once with
`cp $WORK/pristine/<file name> <path>`, whatever the result; (6) clean check, then the line `restored: <time> sha-exit=0`,
the run's `exit=` value, the RESULT line and the verdict; SAN the cases log to `$M/<id>.txt`. No injection is present at a
gate, a review or a commit.

In the table `B` is the line `                    return "[BLOB]";` (20 spaces) of `$WIN`. Every old text occurs once.

| Id | File | Old text → new text | Blob while applied | Failing set (exact; all others pass) |
|----|------|---------------------|--------------------|--------------------------------------|
| M-B1 | `$WIN` | `B` → `                    throw e;` | `1d60f319…` | 13: the red tests |
| M-B2 | `$WIN` | `B` → `                    return null;` | `fd64e924…` | 10: `ac1` ×2, `ac2` ×4, `ac3c`, `ac3d`, `ac5b`, `p1` |
| M-B3 | `$WIN` | `B` → `                    if (!"body".equals(column)) throw e;` + newline + `B` | `7b19f23e…` | 9: `ac1_binaryAddress`, `ac2_binaryAddress` ×2, `ac3a` to `ac3d`, `ac5b`, `ac6` |
| M-B4 | `$WIN` | `B` → `                    if (!"address".equals(column)) throw e;` + newline + `B` | `296c4d86…` | 10: `ac1_binaryBody`, `ac2_binaryBody` ×2, `ac3a` to `ac3d`, `ac5b`, `ac6`, `p1` |
| M-B5 | `$WIN` | `                } catch (SQLiteException e) {` → `                } catch (RuntimeException e) {` | `1df3536d…` | 1: `ac7` |
| M-B6 | `$WIN` | `                    return index < 0 \|\| row.isNull(index) ? null : row.getString(index);` → `                    return index < 0 ? null : row.isNull(index) ? "[BLOB]" : row.getString(index);` | `27e994be…` | 1: `ac5a` |
| M-B7 | `$MC` | `                value = "[BLOB]";` → `                value = "[BINARY]";` | `a2acb8f9…` | 6: `ac1` ×2, `ac3c`, `ac3d`, `ac4` ×2 |

(`\|` is `|` escaped for Markdown.) Why, where it is not obvious:
- **M-B2** leaves `ac3a`, `ac3b` and `ac6` passing: rows that are only seeded get the same wrong key at the seeding and at
  the look-up, and a null date gives no key either. The `ac2` tests fail at the assertion on the record's entry.
- **M-B7** leaves `ac2`, `ac3a` and `ac3b` passing: no binary row is uploaded there.
- **M-B3** leaves `p1` passing: its binary value is in the body.
- Every one of the 17 tests fails under at least one injection: the red ones under M-B1, `ac7` under M-B5, `ac5a` under
  M-B6, `ac4` ×2 under M-B7 (AC-10).

## 5. Tests

### 5.1 The 17 tests

| Test (short) | Criterion | At `<start>` | Where it throws at `<start>` |
|--------------|-----------|--------------|------------------------------|
| `ac1_binaryBody`, `ac1_binaryAddress` | AC-1 | red | second run, `BackupItemsFetcher.java:91` |
| `ac2_binaryBody` first and later run, `ac2_binaryAddress` first and later run | AC-2 | red | `DataTypePreferences.java:137` |
| `ac3a_upgradeSeeding` | AC-3 (a) | red | `:166` from `:77` |
| `ac3b_skip` | AC-3 (b) | red | `:166` from `:153` |
| `ac3c_entryAboveTheWatermark` | AC-3 (c) | red | `:126` |
| `ac3d_binaryRowsVisibleLate` | AC-3 (d) | red | `:91` |
| `ac4_firstRun_binaryBody`, `ac4_firstRun_binaryAddress` | AC-4 | guard | none: no key without a watermark (`:51-57`) |
| `ac5a_normalRows` | AC-5 (a) | guard | - |
| `ac5b_binaryCells` | AC-5 (b) | red | the exception leaves `entryOf` |
| `ac6_binaryDate` | AC-6 | red | the same |
| `ac7_anotherException` | AC-7 | guard | - |
| `p1_realBlobInADatabase` | P-1 (added by A1) | red | its last assertion: the database's exception leaves `entryOf`; the assertions before it pass |

13 red, 4 guards. The labels agree with the story's for every criterion; `p1` is additional.

**The pinned keys** cannot be pinned wrongly by the developer: they are constants of F2, whose blob is checked. They were
computed for this plan without the app's code, as the first 16 hex digits of SHA-256 over the UTF-16 big-endian form of
`<date>|<length>|<address>|<length>|<body>`. The script gave `d6a72b9c218f03eb` and `3706ccdcb316cbe4` (the values
`SmsBackupWindowTest.kt:47-48` already pins), and `34fff912efb1ceac` and `405f39e6f69b5545` for the two binary cases, which
are the story's values.

### 5.2 Counts (REQ-MODERNIZATION-015 AC-13 as amended by CR-016)

`C0` and `T0` at `<start>`; `C0 + 17` and `T0 + 17` at the end. At most 2 skipped tests. No test is changed, deleted or ignored.

### 5.3 Gradle runs: 11

Two full gates (I0, I5) and nine targeted runs (red, green, seven injections), plus `./gradlew --status`.

## 6. Criterion-to-Step Map

| Criterion | Met by |
|-----------|--------|
| AC-1 to AC-4 | The `ac1` to `ac4` tests: I1 red or guard, I2 green |
| AC-5 to AC-7 | `ac5a`, `ac5b`, `ac6`, `ac7` |
| AC-8 | F1 (3.1) |
| AC-9 | I1: `I1-red.txt` with the reason check |
| AC-10 | I4, table 4.8, `mutation-log.md` |
| AC-11 | I2 step 2 (`$REG`); I5 step 3 (`tests-unchanged-exit`) |
| AC-12 | I0 step 2; I5 step 3; section 9 |
| AC-13, IC-1 | I2 step 1; I5 step 3 |
| AC-14, AC-15 | I0, I5 |
| AC-16 | I5 step 4 |
| IC-2 | Section 2; `:app:assembleDebug` |
| P-1 to P-4 | Section 1; P-1 also by `p1`; P-4 by `u079_check.py text start` |

**Device: none.** The story records "not run: not reachable without another app" (AC-16).

## 7. Decision Table

| Row | Observation | What the developer does |
|-----|-------------|-------------------------|
| D1 | U-074 or U-080 not `done`; HEAD not a descendant of `9f59dd16`; an uncommitted change under the checked paths | Stop and report. Never stash or restore someone else's change |
| D2 | `text start` reports a mismatch, or the Edit tool does not find an old text exactly once | Stop and report with the tool output: the planner writes a re-anchoring amendment. The developer never adapts an anchor or a test. Not this row: the Edit tool asking for a file to be read again after a `cp` restore |
| D3 | A daemon is `BUSY`; or `$WIN`'s or `$MC`'s start blob differs although the text check passes | `BUSY`: start nothing and report. Another blob: record it; the blobs of section 2 and 4.8 for that file are then not predicted, the text, numstat and hunk checks still apply |
| D4 | A written file's blob, or a check of I2 step 1, differs | Correct the file until it matches this plan. If the plan's text is the cause, stop and report |
| D5 | A gate fails, failures above 0, `S0` above 2, a count other than `T0 + 17`, more skipped tests than `S0`, or lower `preferences` coverage at the end | Stop and report. No floor is lowered |
| D6 | The red run does not match | A red test passes, a guard fails, or another reason: stop and report. For `ac4_firstRun_binaryAddress` the statement that such a row was backed up before U-070 would be wrong (story P-3). A compile error: stop and report the message. |
| D7 | The green run fails | Stop and report. Never change an assertion. A failure only around MMS (`MMS 1` missing) can first show here: the fixture needs an amendment by the planner; the fix stays in place |
| D8 | A clean check, a hash, the porcelain or a final check differs | Stop; restore by the recovery note; a gate that ran on that tree is void; report |
| D9 | A log without `exit=`; a killed process; a missing tool | Inside an injection first restore and do the clean check. Then stop and report. No rerun on a guess, no workaround |
| D10 | An injection's failing set does not match, or it does not compile | Restore first. Then stop and report with the output |
| D11 | Gradle downloads a dependency | Not a stop if its verification accepts it. A verification failure is always a stop (ruling 81) |
| D12 | A code or build commit after `START` | Stop and report |
| D13 | The scan finds a line | Fix the file through `sanitize.py` and scan again |
| D14 | `p1` does not behave as derived | In the red run: (a) it cannot open the database (`UnsatisfiedLinkError`, a missing library, a download): stop and report; the planner takes the test out, and P-1 rests on the sources again. (b) `getType` or `isNull` differs, `getString` does not throw or throws another type: stop and report at once; this is the story's stop condition for P-1. In all cases no fix is written and the test is not changed. A failure in the green run is row D7 |

## 8. Contracts, Standards, Risks, Scope Concerns

**Contracts and design.** The story crosses no component boundary: no port, preference key, stored format or signature
changes, so no contract applies (`integration_contracts: []` is right). A search of the approved designs and contracts for
the look-back record finds only DES-MODERNIZATION-014 (measurement D14), which this story does not touch.
**REQ-MODERNIZATION-020** AC-7 (nothing twice), AC-13 (Skip) and AC-18 (upgrade) are kept and now also hold for a row
with a binary address or body (`ac1`, `ac3a`, `ac3b`), except for the collision of R6. A binary date is not covered. **REQ-MODERNIZATION-015** AC-13 with CR-016: 5.2. No requirement has `type: standard`.

| # | Risk | Likelihood / impact | Mitigation |
|---|------|---------------------|------------|
| R1 | The text drifts from the converter's | Low / high (an upload every run) | Comment at the `catch`; M-B7 shows `ac1`, `ac3c` and `ac3d` detect it |
| R2 | The app's unit tests have never converted a whole MMS; F1's MMS does it for the first time, in the green run | Medium / low | Path read (`MessageGenerator.java:122-188`, `MmsSupport.java:91-186`); D7 stops. A clean red run says nothing about it |
| R3 | F1 or F2 does not compile on the real classpath | Low / low | Compiled in scratch against the real Android, WorkManager, Robolectric and Truth classes; the app's own classes were stubs |
| R4 | A phone's cursor throws another type | Very low / medium | P-1; the converter would fail on it too |
| R5 | A failing set is derived wrongly | Low / low | Derived twice (section 10); D10 stops |
| R6 | Two different SMS with the same millisecond share one key when their address and body are equal after each binary value is replaced by `[BLOB]`: same address and both bodies binary, or same body and both addresses binary, or both cells binary in both. If one is recorded before the other is first looked up, the other is **not uploaded**. That happens when the other becomes visible late, when the per-run limit leaves it for the next run, or while the record holds an entry above the watermark. When both are new in one unlimited run, both normally are uploaded | Very rare / one SMS lost to the backup | Accepted: see "The shared key" below |
| R7 | `p1` depends on Robolectric's own SQLite library | Low / low | WorkManager's test database already uses SQLite in the U-070 tests (recalled, not read); D14 |

**The shared key (R6).** Alternative rejected: a length or digest from `getBlob` in the key. The entry stored after the
upload is made from the converter's map, which holds only `[BLOB]` (`DataTypePreferences.java:117`). A richer key would
never match it, so the row would be uploaded on every run. Changing both sides means editing the converter, which AC-13
forbids, and a phone that is already stuck would not recognise its stored entry. **REQ-MODERNIZATION-020 does not list this
loss.** It rests on the story's "Accepted limitation", which extends U-070's accepted case (same millisecond, address and
text). The story names the binary body; the orchestrator adds the binary address.

**Scope concerns** (all three accepted: Record 30, ruling 103)

| # | Concern | Recommended ruling |
|---|---------|--------------------|
| SC-1 | M-B1 is applied as `throw e;` inside the `catch`, not by deleting the `catch`. The behaviour is the same and the edit is one line | Accept |
| SC-2 | The `ac2` tests also assert the exact entry in the record, which is stricter than AC-2. M-B2 fails six tests beyond the two criteria the story names as its minimum | Accept |
| SC-3 | The comment at `MessageConverter.java:231-232` does not say that another class depends on the text. AC-13 allows no edit there | Leave it; the second BUG-031 story may add the cross-reference |

## 9. Files, Session, Hand-over

**Files for the orchestrator's commit** (the developer commits nothing):
- Code (3): `$WIN`, `$TS/SmsBinaryColumnFixtures.kt`, `$TS/SmsBinaryColumnTest.kt`.
- `$W/implementation-log.md`; `$E/tools/u079_check.py`; `$E/I0-{start,gate,junit-totals,jacoco-packages}.txt`;
  `$E/I1-red.txt`; `$E/I2-{checks,green}.txt`; `$E/mutation-log.md`; `$M/M-B1.txt` to `$M/M-B7.txt`;
  `$E/I5-{gate,junit-totals,jacoco-packages,window-classes,final-checks}.txt`.

Not part of it: the story file, sprint plan, other workspaces, `compiled-pipeline.json`, `sdlc/.skill-context.json`.

**After the commit** (`END` = that commit; orchestrator or QA):
```bash
git diff --name-status $START $END -- app/src/test        # two lines, both A
git diff --name-only $START $END -- app/src/main          # only SmsBackupWindow.java
git grep -h "@Test" $END -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"     # C0 + 17
for l in '        val confirmedMaxDate: Long = transport.appendMessages(folder, result)' '                    if (cursor.type == DataType.SMS) {' '                if (type == DataType.SMS) {'; do git show $END:$BW | grep -c -x -F -- "$l"; done   # 1 1 1
```

**One session.** Safe stopping points, never while Gradle runs: after I0; after I1 (red evidence, no production edit); after
I3; between two injections (the last entry has its `restored` line); before I5. On resuming: `git log --oneline $START..HEAD
-- app` is empty, the porcelain is as the step left it, the clean check passes (rebuild the pristine copies from `HW` and
`HEAD:$MC` and compare with the recorded hashes), no `APPLYING` entry is open.

**Constraints for the developer.** Gradle in the foreground with the full timeout, never two at once; no adb or device; no
external `diff` or `cmp`, although both are on the machine again; no `unzip` or `zipinfo`, which are not (ruling 100; no
step needs an archive); an idle Gradle daemon is not a build in progress (ruling 96); edits only with Write and Edit (restores with `cp`); no commit, stash, reset or checkout; no
change to an existing test, a build file, the verification file or a floor; no `@Ignore`; no e-mail address, host name,
user name or profile path in a repository file; stop and report when a tool disappears or a process is killed.

## 10. Self-Test of the Plan's Commands (ruling 73)

Run in the planner's scratch folder, outside the repository, on files from `git show HEAD:` in a small Git repository with
`core.autocrlf=true` and the same line endings as the real working tree. F1 to F3 were extracted from this file. For
Amendment A1, S1 to S8, S15 and S16 were run again on the amended file, and S17 and S18 were added.

| # | Command as it stands in the plan | Input | Expected | Observed |
|---|----------------------------------|-------|----------|----------|
| S1 | `git hash-object` of F1, F2, F3 (first fenced block after each heading) | this file | the three blobs of section 3 | equal, all three |
| S2 | E-1, E-2 | `SmsBackupWindow.java` at HEAD | each old text once; blob `5b2679bf…`; numstat `9	1`; the two hunks | as expected |
| S3 | `u079_check.py text start`, `text fixed` | HEAD's files; the fixed tree; `text start` on the fixed tree | `mismatches=0` exit 0, twice; exit 1 | as expected |
| S4 | Table 4.8, each row read from this file, applied alone and restored with `cp`; `sha256sum -c --quiet` after each | the fixed tree (`$MC` with CRLF) | old text once; the listed blob; restore exit 0 | as expected, seven times. M-B1 to M-B6 compile; M-B7 changes only a string and was not compiled |
| S5 | Failing sets, second derivation: a model of fetch, converter, record, pruning, seeding and Skip runs the 17 tests' steps under each injection and on the unfixed reader | the sets in F3 | equal; every test hit | (A1) red run 13, fixed 0, M-B1 to M-B7: 13, 10, 9, 10, 1, 1, 6; all equal; 17 of 17 hit |
| S6 | `u079_check.py cases <id> <results>` | constructed XML: right set; wrong reason; `p1` failing with an assertion that only names `SQLiteException`; one extra failure; no failure for RED; one test missing; no file | exit 0; then exit 1 six times | as expected (A1) |
| S7 | The AC-12 loop with `grep -c -x -F` | HEAD's `BackupWorker.kt`; a line with the wrong indentation | `1` `1` `1`; `0` | as expected |
| S8 | The final checks of I5 step 3 and the commands of section 9 | scratch repository before and after a commit | as stated in the plan; count 6 → 23 with one existing test file | as expected; Git prints its LF/CRLF warning |
| S9 | Recovery: `git cat-file blob <HW> > $WIN`, `git cat-file --filters --path=$WIN <HW> > $WIN` (on a CRLF copy), `git cat-file --filters HEAD:$MC > $MC` | both files deleted, or `$MC` damaged | `sha256sum -c` fails while damaged, exits 0 afterwards | as expected |
| S10 | The `APPLYING` and `restored:` counts | a log with one open entry and both words in prose | 3 and 2 | 3 and 2 |
| S11 | SAN with the gate filter; SAN on a `cases` log with its `cases-exit=` line | constructed logs, one line with CRLF | the 4 relevant of 5 lines; the exit line last | as expected |
| S12 | The hygiene scan | a clean folder; a folder with a profile path | exit 1; a line and exit 0 | as expected |
| S13 | `$NEW $REG` unquoted | `printf '[%s]'` with short names | separate arguments | as expected |
| S14 | `jacoco_classes.py … \| grep SmsBackupWindow` | constructed report | the class line | as expected |
| S15 | Compile of the fix (`javac`, target 17) and of F1 and F2 (Kotlin 2.3.21) | real: Android 36, WorkManager 2.9.1, Preference 1.1.0, Robolectric 4.15.1, Truth 1.4.4, JUnit 4.13.2, the fixed `SmsBackupWindow`; copied from HEAD: the provider doubles and `AppendedMessage`; stubs: harness, transport, `DataType`, `BackupWorker`'s constant, `registerProvider` | no error | no error (A1: repeated on the changed F1 and F2) |
| S16 | The key vectors, by a script that does not use the app's code | the four rows of `ac5a`, `ac5b`; `p1` uses the third | the four constants in F2 | equal |
| S17 | (A1) SQLite's treatment of a BLOB, by Python's `sqlite3` (SQLite 3.50.4, not Android's) | table with an INTEGER date and a TEXT body; one BLOB date; one BLOB body | the BLOB date is first in `ORDER BY date DESC LIMIT 1`, passes `date > ?` and fails `date <= ?`; the BLOB body stays a BLOB | as expected |
| S18 | (A1) What `p1` needs offline, read with `javap` and Python's `zipfile` | the cached Robolectric 4.15.1 jars | SQLite mode default; the Windows library; the exception class and message | default `NATIVE`; the library is in the cached jar and holds `Unable to convert BLOB to string` and `android/database/sqlite/SQLiteException` |

**Not tested:** every Gradle command (including `--status`); the tests' behaviour on Robolectric; `jacoco_classes.py` on the
new report (its class name `SmsBackupWindow$3` comes from the scratch compile); whether `p1` opens its database here; the
cursor of a vendor's SMS provider.

## 11. Quality Attribute Coverage (ISO/IEC 25010)

| Characteristic | Finding |
|----------------|---------|
| Functional Suitability | One damaged row no longer stops SMS, MMS and calls; it is uploaded once. All five cursor paths are tested |
| Performance Efficiency | No added query, commit or allocation on the normal path; an exception only per binary cell |
| Compatibility | The stored record's format and all existing keys are unchanged. A phone that is already stuck recovers at its next run without a reset, in each of the five states listed in section 1 |
| Usability | No visible change; the row reads `[BLOB]` in the mailbox, as before U-070 |
| Reliability | Fault tolerance for exactly one exception type at one cell; every other read failure still ends the run (`ac7`) |
| Security | No log line, no message content in an exception; the record still holds only a date and a digest |
| Maintainability | One reader for all paths (IC-1); the dependency on the converter's text is stated at the `catch` and tested end to end |
| Portability | `SQLiteException` and the documented behaviour are the same in the API 34 and 36.1 sources; older levels not read |

## 12. Artifacts Consulted

| Artifact | Path | Purpose |
|----------|------|---------|
| Story U-079 | `sdlc/artifacts/build/sprints/sprint-025/U-079-binary-value-in-an-sms-row-no-longer-stops-backups.md` | In full |
| BUG-031 | `sdlc/artifacts/stories/BUG-031-late-visible-sms-robustness-findings-of-the-u-070-reviews.md` | In full; item 1 applies |
| Decision appendix | `sdlc/artifacts/build/feasibility/U-062/thunderbird-mail-libraries-feasibility-analysis.md` | Records 18, 26 to 30 |
| Gate reports on iteration 1 | `sdlc/artifacts/build/sprints/sprint-025/U-079/plan-review.md`, `contract-verification.md`, `expert-depth-check.md` | Amendment A1 (the depth report in full; the observations of the other two) |
| U-075 plan | `sdlc/artifacts/build/sprints/sprint-024/U-075/plan.md` | Form; sections 4 to 8, 11 to 14; file list 4.9 |
| U-074 plan | `sdlc/artifacts/build/sprints/sprint-025/U-074/plan.md` | File list 4.9, I0, I8, rows M-L11, M-L20, M-L22 |
| U-080 story | `sdlc/artifacts/build/sprints/sprint-024/U-080-record-size-test-runs-on-in-memory-preferences.md` | AC-6 to AC-9 (its files) |
| REQ-MODERNIZATION-020, -015 | `sdlc/artifacts/requirements/modernization/` | The cited criteria, by search; not in full |
| Other approved REQ, DES, CNTR | `sdlc/artifacts/requirements/modernization/`, `sdlc/artifacts/design/` | Status and a search for the look-back record and the `[BLOB]` text only |
| Production code at HEAD | `preferences/SmsBackupWindow.java`, `preferences/DataTypePreferences.java`, `mail/MessageConverter.java`, `mail/MessageGenerator.java`, `mail/MmsSupport.java`, `mail/PersonLookup.java`, `mail/PersonRecord.java`, `mail/HeaderGenerator.java`, `mail/ConversionResult.java`, `mail/DataType.java`, `service/BackupItemsFetcher.java`, `service/BulkFetcher.java`, `service/BackupCursors.java`, `service/LateVisibleSmsCursor.java`, `service/BackupQueryBuilder.java`, `contacts/ContactAccessor.java`, `contacts/ContactGroupIds.java` (full); `service/BackupWorker.kt` (`:120-560`) | Paths of section 1 |
| Vendored mail library at HEAD | `Address.java`, `MimeMessageHelper.java`, `MimeBodyPart.java`, `MimeMultipart.java` (parts) | P-3, R2 |
| Tests at HEAD | `LateVisibleSmsFixtures.kt`, `LateVisibleSmsOverlapAndGuardsTest.kt`, `SmsBackupWindowTest.kt` (full); `LateVisibleSmsBackupTest.kt`, `LateVisibleSmsSkipResetRestoreTest.kt` (parts) | Fixtures and patterns |
| Build file at HEAD | `app/build.gradle` | Floors, versions |
| SDK sources, API 34 and 36.1 | `AbstractWindowedCursor.java`, `CursorWindow.java`; API 36.1 also `MatrixCursor.java`, `MergeCursor.java`, `AbstractCursor.java`, `BulkCursorToCursorAdaptor.java` | P-1, P-2 |
| Robolectric 4.15.1 (cached) | `ShadowLegacyCursorWindow`, `ShadowContentResolver`, `SQLiteModeConfigurer`, `SQLiteShadowPicker` (bytecode); the native runtime's Windows library (text search) | P-1; a later registration of an authority replaces the earlier one |

## Verdict

**PASS.** P-1 to P-3 are answered from sources; the fix is one `catch` that every cursor path passes through (L3); the
red and guard labels, and the failing sets of the seven injections, follow from the code and were derived in two ways; all
16 criteria and both integration criteria have a step. Amendment A1 answers every gate finding; two optional tests are
declined with reasons. Open until the build: the tests have not been run (rows D6, D7, D14).

## Phase Completion Report
---
story_id: "U-079"
phase: "planning"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-079/plan.md"
story_status: "in-progress"
current_build_phase: "planning"
errors: []
notes: "One production file (one catch, one import), one fixture file, 17 tests (13 red, 4 guards), 7 injections, 11 Gradle runs, one session. Amendment A1 after the plan gates; SC-1 to SC-3 accepted (ruling 103). Nothing was run with Gradle."
---
