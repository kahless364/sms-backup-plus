package com.zegoggles.smssync.service;

import android.annotation.SuppressLint;
import android.content.ContentResolver;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.database.sqlite.SQLiteException;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import android.util.Log;
import com.zegoggles.smssync.contacts.ContactGroupIds;
import com.zegoggles.smssync.mail.DataType;
import com.zegoggles.smssync.preferences.DataTypePreferences;
import com.zegoggles.smssync.preferences.SmsBackupWindow;
import javax.inject.Inject;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import static com.zegoggles.smssync.App.LOCAL_LOGV;
import static com.zegoggles.smssync.App.TAG;

public class BackupItemsFetcher {
    private final ContentResolver resolver;
    private final BackupQueryBuilder queryBuilder;

    /**
     * U-023: @Inject constructor — ContentResolver and BackupQueryBuilder are provided
     * via EngineModule and BackupQueryBuilder's own @Inject constructor respectively.
     * Tests continue to call this constructor directly.
     */
    @Inject
    BackupItemsFetcher(@NonNull ContentResolver resolver,
                       @NonNull BackupQueryBuilder queryBuilder) {
        if (resolver == null) throw new IllegalArgumentException("resolver cannot be null");
        if (queryBuilder == null) throw new IllegalArgumentException("queryBuilder cannot be null");

        this.queryBuilder = queryBuilder;
        this.resolver = resolver;
    }

    public @NonNull Cursor getItemsForDataType(DataType dataType, ContactGroupIds group, int max) {
        if (LOCAL_LOGV) Log.v(TAG, "getItemsForDataType(type=" + dataType + ", max=" + max + ")");
        if (dataType == DataType.SMS) {
            // U-070: null when the builder is a test mock (BackupItemsFetcherTest): no look-back.
            final DataTypePreferences preferences = queryBuilder.getDataTypePreferences();
            if (preferences != null) {
                final long watermark = preferences.getMaxSyncedDate(DataType.SMS);
                if (watermark > 0) {
                    return getSmsItemsWithLookBack(preferences, watermark, group, max);
                }
            }
        }
        return performQuery(queryBuilder.buildQueryForDataType(dataType, group, max));
    }

    /**
     * U-070 (REQ-MODERNIZATION-020, BUG-021): the SMS rows of a run once a watermark exists.
     * Rows within W below the watermark that the record does not hold (late-visible SMS) come
     * first, in date order, and count against the per-run limit; rows already in the record are
     * not counted. The forward query (unchanged text) takes the remaining budget; its LIMIT is
     * widened only by the record entries above the watermark (normally none), whose rows are
     * dropped. The record is read a second time after both queries have returned, and the rows
     * are filtered against that read: a restore writes a row's entry before it inserts the row,
     * so a row a concurrent restore inserted is never mistaken for a late one (plan 2.4).
     * With nothing late and nothing dropped, the forward cursor is returned as it is.
     */
    private @NonNull Cursor getSmsItemsWithLookBack(@NonNull DataTypePreferences preferences, long watermark,
                                                    @Nullable ContactGroupIds group, int max) {
        boolean lookBack = true;
        if (!preferences.hasSmsBackupRecordMarker()) {
            // Upgrade (REQ-MODERNIZATION-020 AC-18): a watermark from the version before U-070 and no
            // record. Every SMS visible now within W below the watermark is treated as backed up
            // (today's outcome for it); an SMS that becomes visible later is backed up.
            try {
                final Set<String> seed = entriesOf(queryOrFail(queryBuilder.buildSmsSeedQuery(watermark), "seed query"));
                // U-082: false when an overlapping backup has seeded in the meantime; its record is used.
                if (preferences.seedSmsBackupRecordUnlessMarked(seed)) {
                    Log.i(TAG, String.format(Locale.ENGLISH,
                            "BackupItemsFetcher: look-back seeded %d SMS already on the phone (upgrade)", seed.size()));
                }
            } catch (QueryFailedException e) {
                // U-082: a failed query is not "no SMS". No marker is written and this run does not
                // look back; the next run seeds. Rows a restore recorded are still filtered below.
                Log.w(TAG, "BackupItemsFetcher: this backup does not look back, " + e.getMessage());
                lookBack = false;
            }
        }
        // First read: only to size the forward query's LIMIT.
        final Set<String> before = preferences.getSmsBackupRecord();

        final Cursor window;
        try {
            window = lookBack ? queryOrFail(queryBuilder.buildSmsWindowQuery(group, watermark), "window query") : emptyCursor();
        } catch (QueryFailedException e) {
            // U-082: newer SMS would raise the watermark past a late one nobody has looked for, so
            // this run takes no SMS at all and the next one catches up.
            Log.w(TAG, "BackupItemsFetcher: SMS are left to the next backup, " + e.getMessage());
            return emptyCursor();
        }
        Cursor forward = null;
        final int remaining;
        try {
            int lateBefore = 0;
            for (int i = 0; window.moveToPosition(i); i++) {
                if (!isRecorded(before, SmsBackupWindow.entryOf(window))) lateBefore++;
            }
            // Late rows count against the per-run limit; rows already in the record do not.
            remaining = max > 0 ? max - Math.min(lateBefore, max) : max;
            if (max <= 0 || remaining > 0) {
                forward = performQuery(queryBuilder.buildQueryForDataType(DataType.SMS, group,
                        max > 0 ? remaining + SmsBackupWindow.countAbove(before, watermark) : max));
            }

            // Second read, after both queries have returned (REQ-MODERNIZATION-020 AC-16 with a restore
            // running at the same time): every restored row these queries returned is in this read.
            final Set<String> record = preferences.getSmsBackupRecord();
            return selectRows(record, watermark, max, remaining, window, forward);
        } catch (RuntimeException e) {
            // U-082: until the rows are handed over, nobody else can close these cursors.
            window.close();
            if (forward != null) forward.close();
            throw e;
        }
    }

    /** The rows of both queries that the record does not hold. If it throws, the caller closes both cursors. */
    private static @NonNull Cursor selectRows(@NonNull Set<String> record, long watermark, int max, int remaining,
                                              @NonNull Cursor window, @Nullable Cursor forward) {
        final List<Integer> late = new ArrayList<Integer>();
        int alreadyBackedUp = 0;
        for (int i = 0; window.moveToPosition(i); i++) {
            if (isRecorded(record, SmsBackupWindow.entryOf(window))) {
                alreadyBackedUp++;
            } else if (max <= 0 || late.size() < max) {
                late.add(i);
            }
        }
        if (!late.isEmpty()) {
            Log.i(TAG, String.format(Locale.ENGLISH,
                    "BackupItemsFetcher: look-back selected %d late SMS, skipped %d already backed up",
                    late.size(), alreadyBackedUp));
        }

        final List<Integer> accepted = new ArrayList<Integer>();
        if (forward != null) {
            final int entriesAbove = SmsBackupWindow.countAbove(record, watermark);
            // U-082: without an entry above the watermark no forward row can be recorded, so the rows
            // are only counted here; moving through them would read the whole backlog once for nothing.
            for (int i = 0; entriesAbove > 0 ? forward.moveToPosition(i) : i < forward.getCount(); i++) {
                if (entriesAbove > 0 && isRecorded(record, SmsBackupWindow.entryOf(forward))) continue;
                if (max > 0 && accepted.size() >= remaining) break;
                accepted.add(i);
            }
        }

        if (late.isEmpty() && forward != null && accepted.size() == forward.getCount()) {
            window.close();
            forward.moveToPosition(-1);
            return forward;
        }
        return LateVisibleSmsCursor.of(window, late, forward, accepted);
    }

    /**
     * U-070 (REQ-MODERNIZATION-020 AC-13, AC-14): Skip for SMS. The newest visible non-draft SMS
     * date becomes the SMS watermark, set outright as before, and every SMS visible now within W
     * below it is recorded as backed up, in one commit with the marker. An SMS the provider does
     * not return now (hidden from the app) is not recorded, so it is backed up when it becomes
     * visible within W. Connects to no server.
     *
     * <p>U-082: when a query fails, or the newest date is not a number, nothing is written.
     *
     * @return the number of SMS recorded
     * @throws SecurityException if app does not hold necessary permissions
     * @throws IllegalStateException if the phone's SMS cannot be read; the message carries no provider text
     */
    public int skipSms(@NonNull DataTypePreferences preferences) {
        final long newest;
        final Set<String> seed;
        try {
            newest = newestSmsDate();
            seed = newest > 0
                    ? entriesOf(queryOrFail(queryBuilder.buildSmsSeedQuery(newest), "seed query"))
                    : new HashSet<String>();
        } catch (QueryFailedException e) {
            Log.w(TAG, "BackupItemsFetcher: Skip not done, nothing is changed, " + e.getMessage());
            // Without the cause: the worker logs this exception, and a provider's message may quote a row.
            throw new IllegalStateException("Skip not done, " + e.getMessage());
        }
        preferences.setSmsWatermarkAndSeed(newest, seed);
        Log.i(TAG, String.format(Locale.ENGLISH,
                "BackupItemsFetcher: look-back seeded %d SMS already on the phone (skip)", seed.size()));
        return seed.size();
    }

    /** Skip's newest SMS date; -1 only when the phone has no SMS (getMostRecentTimestamp also answers -1 for a failure). */
    private long newestSmsDate() throws QueryFailedException {
        final Cursor cursor = queryOrFail(queryBuilder.buildMostRecentQueryForDataType(DataType.SMS), "newest-date query");
        try {
            if (!cursor.moveToFirst()) return DataType.Defaults.MAX_SYNCED_DATE;
            return cursor.getLong(0);
        } catch (SQLiteException e) { // BUG-031 item 9: a binary date cannot be read as a number
            throw new QueryFailedException("newest-date query", e);
        } finally {
            cursor.close();
        }
    }

    /** Reads the record entries of the rows and closes the cursor. */
    private static @NonNull Set<String> entriesOf(@NonNull Cursor cursor) {
        final Set<String> entries = new HashSet<String>();
        try {
            while (cursor.moveToNext()) {
                final String entry = SmsBackupWindow.entryOf(cursor);
                if (entry != null) entries.add(entry);
            }
        } finally {
            cursor.close();
        }
        return entries;
    }

    private static boolean isRecorded(@NonNull Set<String> record, @Nullable String entry) {
        return entry != null && record.contains(entry);
    }

    /**
     * Gets the most recent timestamp for given datatype.
     * @param dataType the data type
     * @return timestamp
     * @throws SecurityException if app does not hold necessary permissions
     */
    public long getMostRecentTimestamp(DataType dataType) {
        return getMostRecentTimestampForQuery(queryBuilder.buildMostRecentQueryForDataType(dataType));
    }

    private long getMostRecentTimestampForQuery(BackupQueryBuilder.Query query) {
        Cursor cursor = performQuery(query);
        try {
            if (cursor.moveToFirst()) {
                return cursor.getLong(0);
            } else {
                return DataType.Defaults.MAX_SYNCED_DATE;
            }
        } finally {
            cursor.close();
        }
    }

    /**
     * U-082: a query got no answer. The message names the query and the class of the exception,
     * never the exception's own text. Checked, so that every caller states what a failure means.
     */
    private static final class QueryFailedException extends Exception {
        QueryFailedException(@NonNull String query, @Nullable RuntimeException cause) {
            super("the " + query + " failed (" + (cause == null ? "no cursor" : cause.getClass().getSimpleName()) + ")", cause);
        }
    }

    /** For callers to whom "failed" and "nothing found" are the same: forward SMS, MMS, call log. */
    private @NonNull Cursor performQuery(@Nullable BackupQueryBuilder.Query query) {
        if (query == null) return emptyCursor();
        try {
            return queryOrFail(query, "query");
        } catch (QueryFailedException e) {
            if (e.getCause() != null) Log.w(TAG, "error querying DB", e.getCause());
            return emptyCursor();
        }
    }

    /** U-082: for callers that store or act on the answer; {@code name} is for the log. */
    @SuppressLint("Recycle")
    private @NonNull Cursor queryOrFail(@NonNull BackupQueryBuilder.Query query, @NonNull String name)
            throws QueryFailedException {
        final Cursor cursor;
        try {
            cursor = resolver.query(
                    query.uri,
                    query.projection,
                    query.selection,
                    query.selectionArgs,
                    query.sortOrder
            );
        } catch (SQLiteException | NullPointerException e) {
            throw new QueryFailedException(name, e);
        }
        if (cursor == null) throw new QueryFailedException(name, null);
        return cursor;
    }

    static Cursor emptyCursor() {
        return new MatrixCursor(new String[]{});
    }
}
