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
        if (!preferences.hasSmsBackupRecordMarker()) {
            // Upgrade (REQ-MODERNIZATION-020 AC-18): a watermark from the version before U-070 and no
            // record. Every SMS visible now within W below the watermark is treated as backed up
            // (today's outcome for it); an SMS that becomes visible later is backed up.
            final Set<String> seed = queryEntries(queryBuilder.buildSmsSeedQuery(watermark));
            preferences.seedSmsBackupRecord(seed);
            Log.i(TAG, String.format(Locale.ENGLISH,
                    "BackupItemsFetcher: look-back seeded %d SMS already on the phone (upgrade)", seed.size()));
        }
        // First read: only to size the forward query's LIMIT.
        final Set<String> before = preferences.getSmsBackupRecord();

        final Cursor window = performQuery(queryBuilder.buildSmsWindowQuery(group, watermark));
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
        } catch (RuntimeException e) {
            window.close();
            throw e;
        }

        // Second read, after both queries have returned (REQ-MODERNIZATION-020 AC-16 with a restore
        // running at the same time): every restored row these queries returned is in this read.
        final Set<String> record = preferences.getSmsBackupRecord();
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
            for (int i = 0; forward.moveToPosition(i); i++) {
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
     * @return the number of SMS recorded
     * @throws SecurityException if app does not hold necessary permissions
     */
    public int skipSms(@NonNull DataTypePreferences preferences) {
        final long newest = getMostRecentTimestamp(DataType.SMS);
        final Set<String> seed = newest > 0
                ? queryEntries(queryBuilder.buildSmsSeedQuery(newest))
                : new HashSet<String>();
        preferences.setSmsWatermarkAndSeed(newest, seed);
        Log.i(TAG, String.format(Locale.ENGLISH,
                "BackupItemsFetcher: look-back seeded %d SMS already on the phone (skip)", seed.size()));
        return seed.size();
    }

    private @NonNull Set<String> queryEntries(@Nullable BackupQueryBuilder.Query query) {
        final Set<String> entries = new HashSet<String>();
        final Cursor cursor = performQuery(query);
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

    @SuppressLint("Recycle")
    private @NonNull Cursor performQuery(@Nullable BackupQueryBuilder.Query query) {
        if (query == null) return emptyCursor();
        try {
            final Cursor cursor = resolver.query(
                    query.uri,
                    query.projection,
                    query.selection,
                    query.selectionArgs,
                    query.sortOrder
            );
            return cursor == null ? emptyCursor() : cursor;
        } catch (SQLiteException e) {
            Log.w(TAG, "error querying DB", e);
            return emptyCursor();
        } catch (NullPointerException e) {
            Log.w(TAG, "error querying DB", e);
            return emptyCursor();
        }
    }

    static Cursor emptyCursor() {
        return new MatrixCursor(new String[]{});
    }
}
