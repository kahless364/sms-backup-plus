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
import java.util.Collections;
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
                // U-084: one consistent reading; a run that looks back works from this watermark
                // throughout, and until its rows are chosen it hears of every entry written meanwhile.
                try (DataTypePreferences.SmsSelection run = preferences.beginSmsSelection()) {
                    if (run.watermark > 0) {
                        return getSmsItemsWithLookBack(preferences, run, group, max);
                    }
                }
                // Without a watermark the record is not consulted (BUG-031, item 5). A restore on a new
                // phone that was cut off between its first insert and the raise of the watermark can
                // therefore cause one duplicate. Kept for two reasons. Rows dropped after the query's
                // LIMIT could leave a phone with a per-run limit with nothing to upload in every run.
                // And the record also holds rows the converter rejected: a first run would no longer try
                // them, and could end without an upload.
            }
        }
        return performQuery(queryBuilder.buildQueryForDataType(dataType, group, max));
    }

    /**
     * U-070 (REQ-MODERNIZATION-020, BUG-021): the SMS rows of a run once a watermark exists.
     * Rows within W below the watermark that the record does not hold (late-visible SMS) come
     * first, in date order, and count against the per-run limit; rows already in the record are
     * not counted. The forward query (unchanged text) takes the remaining budget. While the record
     * holds an entry above the watermark (normally none) it has no LIMIT, because several rows can
     * share that entry and all of them are dropped; the limit is then applied to the rows that are left.
     *
     * <p>U-084: a restore, a Reset or another backup may run at the same time. The rows are compared
     * with the record of the start of the run and with every entry written since ({@link
     * DataTypePreferences.SmsSelection}). So no row that was backed up before the run looks late when
     * its entry is pruned or cleared meanwhile, and no row that a restore has inserted meanwhile looks
     * new, because the restore writes a row's entry before it inserts the row.
     * With nothing late and nothing dropped, the forward cursor is returned as it is.
     */
    private @NonNull Cursor getSmsItemsWithLookBack(@NonNull DataTypePreferences preferences,
                                                    @NonNull DataTypePreferences.SmsSelection run,
                                                    @Nullable ContactGroupIds group, int max) {
        final long watermark = run.watermark;
        boolean lookBack = true;
        if (!run.marked) {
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
        // The record as it is stored now: what a run before U-084 went by. Read before the look, so that the
        // look knows every entry it has.
        final Set<String> stored = preferences.getSmsBackupRecord();
        // First look, to count the late rows (after an upgrade with this run's seed or another backup's).
        final Set<String> before = run.entries();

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
        // U-084: the stored watermark just before the forward query, when somebody has raised it meanwhile.
        long raised = watermark;
        final int remaining;
        try {
            int lateBefore = 0;
            int lateStored = 0;
            for (int i = 0; window.moveToPosition(i); i++) {
                final String entry = SmsBackupWindow.entryOf(window);
                if (!isRecorded(before, entry)) lateBefore++;
                if (!isRecorded(stored, entry)) lateStored++;
            }
            // Late rows count against the per-run limit; rows already in the record do not.
            remaining = max > 0 ? max - Math.min(lateBefore, max) : max;
            if (max <= 0 || remaining > 0) {
                // U-084 (BUG-031, item 10): recorded rows above the watermark are returned by the query and
                // would fill a LIMIT. How many there are is not known, so then there is none. Looked up
                // again here, because a restore may have written such entries since the run began.
                raised = Math.max(watermark, preferences.getMaxSyncedDate(DataType.SMS));
                final boolean recordedAbove = SmsBackupWindow.countAbove(run.entries(), watermark) > 0;
                forward = performQuery(queryBuilder.getQueryForSMS(group, watermark, recordedAbove ? -1 : remaining));
            }

            // Last look, after both queries have returned (REQ-MODERNIZATION-020 AC-16 with a restore
            // running at the same time): every restored row these queries returned is known by now. A row
            // is late here only if it was counted as late above, because the known entries only grow: so
            // forward rows are taken only when all late ones are.
            final Set<String> record = run.entries();
            final int first = max > 0 ? max - Math.min(lateStored, max) : Integer.MAX_VALUE;
            final int asked = max > 0 && first > 0 ? first + SmsBackupWindow.countAbove(stored, watermark) : first;
            return selectRows(record, watermark, raised, max, remaining, first, asked, window, forward);
        } catch (RuntimeException e) {
            // U-082: until the rows are handed over, nobody else can close these cursors.
            window.close();
            if (forward != null) forward.close();
            throw e;
        }
    }

    /**
     * U-084: the forward rows, in the order of upload, of a run during which a restore or another backup
     * has raised the watermark. If it is raised further, a later run looks only at SMS less than W below
     * it, so it matters which ones wait, for a place of the per-run limit or because the upload stops.
     * First come the rows a run before U-084 would have taken: at most {@code first} of the {@code asked}
     * first rows above the raise. Then the oldest of the others, as long as there are places.
     *
     * @return at most {@code places} positions of rows the record does not hold; date order holds within
     *         each of the two groups only
     */
    private static @NonNull List<Integer> chooseBesideARaise(@NonNull Set<String> record, long raised, int places,
                                                             int first, int asked, @NonNull Cursor forward) {
        final List<Integer> chosen = new ArrayList<Integer>();
        final List<Integer> others = new ArrayList<Integer>();
        int above = 0;
        for (int i = 0; (above < asked || chosen.size() + others.size() < places) && forward.moveToPosition(i); i++) {
            final String entry = SmsBackupWindow.entryOf(forward);
            if (entry == null || SmsBackupWindow.countAbove(Collections.singleton(entry), raised) > 0) above++;
            if (isRecorded(record, entry)) continue;
            (above > 0 && above <= asked && chosen.size() < first ? chosen : others).add(i);
        }
        for (int i = 0; i < others.size() && chosen.size() < places; i++) chosen.add(others.get(i));
        return chosen;
    }

    /** The rows of both queries that the record does not hold. If it throws, the caller closes both cursors. */
    private static @NonNull Cursor selectRows(@NonNull Set<String> record, long watermark, long raised, int max,
                                              int remaining, int first, int asked,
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
        if (forward != null && raised > watermark) {
            accepted.addAll(chooseBesideARaise(record, raised, max > 0 ? remaining : Integer.MAX_VALUE, first, asked, forward));
        } else if (forward != null) {
            final int entriesAbove = SmsBackupWindow.countAbove(record, watermark);
            // U-082: without an entry above the watermark no forward row can be recorded, so the rows
            // are only counted here; moving through them would read the whole backlog once for nothing.
            for (int i = 0; entriesAbove > 0 ? forward.moveToPosition(i) : i < forward.getCount(); i++) {
                if (entriesAbove > 0 && isRecorded(record, SmsBackupWindow.entryOf(forward))) continue;
                if (max > 0 && accepted.size() >= remaining) break;
                accepted.add(i);
            }
        }

        if (late.isEmpty() && forward != null && raised == watermark && accepted.size() == forward.getCount()) {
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
