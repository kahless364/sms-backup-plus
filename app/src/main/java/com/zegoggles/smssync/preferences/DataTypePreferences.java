package com.zegoggles.smssync.preferences;

import android.content.ContentValues;
import android.content.SharedPreferences;
import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.zegoggles.smssync.mail.DataType;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.zegoggles.smssync.mail.DataType.Defaults.MAX_SYNCED_DATE;
import static com.zegoggles.smssync.mail.DataType.MMS;

public class DataTypePreferences implements SharedPreferences.OnSharedPreferenceChangeListener {
    public interface DataTypeListener {
        void onChanged(DataType dataType, DataTypePreferences preferences);
    }

    private DataTypeListener listener;
    private final SharedPreferences sharedPreferences;

    DataTypePreferences(SharedPreferences sharedPreferences) {
        this.sharedPreferences = sharedPreferences;
        sharedPreferences.registerOnSharedPreferenceChangeListener(this);
    }

    public boolean isBackupEnabled(DataType dataType) {
        return sharedPreferences.getBoolean(dataType.backupEnabledPreference, dataType.backupEnabledByDefault);
    }

    public void setBackupEnabled(boolean enabled, DataType dataType) {
        sharedPreferences
            .edit()
            .putBoolean(dataType.backupEnabledPreference, enabled)
            .apply();
    }

    public boolean isRestoreEnabled(DataType dataType) {
        return dataType.restoreEnabledPreference != null &&
            sharedPreferences.getBoolean(dataType.restoreEnabledPreference, dataType.restoreEnabledByDefault);
    }

    public EnumSet<DataType> enabled() {
        List<DataType> enabledTypes = new ArrayList<DataType>();
        for (DataType t : DataType.values()) {
            if (isBackupEnabled(t)) {
                enabledTypes.add(t);
            }
        }
        return enabledTypes.isEmpty() ? EnumSet.noneOf(DataType.class) : EnumSet.copyOf(enabledTypes);
    }

    public String getFolder(DataType dataType) {
        return sharedPreferences.getString(dataType.folderPreference, dataType.defaultFolder);
    }

    /**
     * @return returns the last synced date in milliseconds (epoch)
     */
    public long getMaxSyncedDate(DataType dataType) {
        final long maxSynced = sharedPreferences.getLong(dataType.maxSyncedPreference, MAX_SYNCED_DATE);
        if (dataType == MMS && maxSynced > 0) {
            return maxSynced * 1000L;
        } else {
            return maxSynced;
        }
    }

    public boolean setMaxSyncedDate(DataType dataType, long max) {
        return sharedPreferences.edit().putLong(dataType.maxSyncedPreference, max).commit();
    }

    // -------------------------------------------------------------------------
    // U-070 (REQ-MODERNIZATION-020, BUG-021): the SMS look-back record, kept beside the SMS
    // watermark in this preferences file (SmsBackupWindow). Each write is one commit() that
    // carries every key it changes; SMS_RECORD_LOCK serialises the read-modify-write across
    // the DataTypePreferences instances of one process (each Preferences creates its own).
    // -------------------------------------------------------------------------

    private static final Object SMS_RECORD_LOCK = new Object();

    /** @return the SMS record's entries (date:digest), oldest first, as a new mutable set */
    public @NonNull Set<String> getSmsBackupRecord() {
        return SmsBackupWindow.parse(sharedPreferences.getString(SmsBackupWindow.RECORD_KEY, null));
    }

    /** @return true when the record covers the window below the SMS watermark (SmsBackupWindow.MARKER_KEY) */
    public boolean hasSmsBackupRecordMarker() {
        return sharedPreferences.contains(SmsBackupWindow.MARKER_KEY);
    }

    /** U-084: the backups that are choosing their SMS at this moment. Guarded by SMS_RECORD_LOCK. */
    private static final List<SmsSelection> SMS_SELECTIONS = new ArrayList<SmsSelection>();

    /**
     * U-084 (BUG-031, items 4 and 8): what a backup knows while it chooses its SMS. The watermark and
     * the marker are those of the start. The entries are the record of the start and every entry that
     * anybody has written since, also one that was pruned again at once: each of them stands for an
     * SMS that needs no upload by this run. Close it when the rows are chosen.
     */
    public static final class SmsSelection implements AutoCloseable {
        /** In milliseconds; 0 or below when there is none. */
        public final long watermark;
        /** {@link #hasSmsBackupRecordMarker()} */
        public final boolean marked;
        private final Set<String> entries;

        private SmsSelection(long watermark, boolean marked, @NonNull Set<String> entries) {
            this.watermark = watermark;
            this.marked = marked;
            this.entries = entries;
        }

        /** @return the entries known by now, as a copy: other threads may add to the original */
        public @NonNull Set<String> entries() {
            synchronized (SMS_RECORD_LOCK) {
                return new HashSet<String>(entries);
            }
        }

        @Override public void close() {
            synchronized (SMS_RECORD_LOCK) {
                SMS_SELECTIONS.remove(this);
            }
        }
    }

    /**
     * U-084: begins the selection of a backup. Read under the record's lock, so that no write of a
     * restore, a Reset or a Skip falls between the three values.
     */
    public @NonNull SmsSelection beginSmsSelection() {
        synchronized (SMS_RECORD_LOCK) {
            final SmsSelection selection =
                new SmsSelection(storedSmsWatermark(), hasSmsBackupRecordMarker(), getSmsBackupRecord());
            SMS_SELECTIONS.add(selection);
            return selection;
        }
    }

    /**
     * U-084: every write that adds entries comes through here, holding the lock: the running
     * selections are told before the entries no window can reach any more are pruned.
     */
    private static void tellSelectionsAndPrune(@NonNull Set<String> record, long watermark) {
        for (SmsSelection selection : SMS_SELECTIONS) {
            selection.entries.addAll(record);
        }
        SmsBackupWindow.prune(record, watermark);
    }

    /**
     * U-084 (BUG-031, item 4): the restore's raise of the SMS watermark after an insert. It is
     * compared and written under the record's lock, so a higher watermark that a backup commits at
     * the same time is never replaced by a lower one.
     *
     * @return true when {@code date} was higher than the stored watermark and has been stored
     */
    public boolean raiseSmsWatermark(long date) {
        synchronized (SMS_RECORD_LOCK) {
            return date > storedSmsWatermark()
                && sharedPreferences.edit().putLong(DataType.SMS.maxSyncedPreference, date).commit();
        }
    }

    /**
     * The write after a confirmed append (BUG-010 order: open the folder, append, then this).
     * MMS and call log: exactly {@link #setMaxSyncedDate}. SMS, in one commit: the watermark
     * becomes max(stored, confirmed), so it never moves down (REQ-MODERNIZATION-020 AC-12); the
     * appended rows join the record; entries no window can reach any more are pruned; and the
     * marker is written only if the stored watermark was not above 0 or the marker is already
     * there, so this write can never hide the need for the upgrade seeding.
     *
     * <p>U-085: the first watermark also makes the record forget the rows dated at or above it. Before
     * it the record holds only rows that no backup has uploaded: rejected ones, which a first run tries
     * again, and one that a restore was inserting when it was cut off. Kept, they would be passed over
     * from now on, also those this first run has not reached. A rejected row that stays rejected is
     * recorded again when a backup looks at it; the restored one may be uploaded once more.
     */
    public boolean setMaxSyncedDateAfterAppend(DataType dataType, long confirmedMaxDate,
                                               @Nullable List<Map<String, String>> appendedRows) {
        if (dataType != DataType.SMS) {
            return setMaxSyncedDate(dataType, confirmedMaxDate);
        }
        synchronized (SMS_RECORD_LOCK) {
            final long stored = sharedPreferences.getLong(dataType.maxSyncedPreference, MAX_SYNCED_DATE);
            final long watermark = Math.max(stored, confirmedMaxDate);
            final Set<String> record = getSmsBackupRecord();
            if (stored <= 0 && watermark > 0) {
                record.removeIf(entry -> SmsBackupWindow.dateOf(entry) >= watermark);
            }
            if (appendedRows != null) {
                for (Map<String, String> row : appendedRows) {
                    final String entry = SmsBackupWindow.entryOf(row);
                    if (entry != null) record.add(entry);
                }
            }
            tellSelectionsAndPrune(record, watermark);
            final SharedPreferences.Editor editor = sharedPreferences.edit()
                .putLong(dataType.maxSyncedPreference, watermark);
            putSmsRecord(editor, record);
            if (stored <= 0 || hasSmsBackupRecordMarker()) {
                editor.putInt(SmsBackupWindow.MARKER_KEY, SmsBackupWindow.RECORD_VERSION);
            }
            return editor.commit();
        }
    }

    /**
     * AC-21: records an SMS row that a backup examined and did not upload (the converter returned
     * nothing for it), so the look-back does not select it again. The watermark is not written.
     */
    public boolean recordExaminedSms(@NonNull Cursor row) {
        final String entry = SmsBackupWindow.entryOf(row);
        if (entry == null) return false;
        synchronized (SMS_RECORD_LOCK) {
            final Set<String> record = getSmsBackupRecord();
            record.add(entry);
            tellSelectionsAndPrune(record, storedSmsWatermark());
            final SharedPreferences.Editor editor = sharedPreferences.edit();
            putSmsRecord(editor, record);
            return editor.commit();
        }
    }

    /**
     * Upgrade (REQ-MODERNIZATION-020 AC-18): the entries of the SMS visible now within W below
     * the stored watermark join the record (with any a restore wrote) and the marker is written,
     * in one commit. The watermark is not written.
     */
    public boolean seedSmsBackupRecord(@NonNull Collection<String> entries) {
        synchronized (SMS_RECORD_LOCK) {
            final Set<String> record = getSmsBackupRecord();
            record.addAll(entries);
            tellSelectionsAndPrune(record, storedSmsWatermark());
            final SharedPreferences.Editor editor = sharedPreferences.edit()
                .putInt(SmsBackupWindow.MARKER_KEY, SmsBackupWindow.RECORD_VERSION);
            putSmsRecord(editor, record);
            return editor.commit();
        }
    }

    /**
     * U-082 (BUG-031, item 2 d): {@link #seedSmsBackupRecord} for a backup that found no marker and
     * then queried the phone. If a Skip beside it has written the marker since, nothing is written:
     * an SMS that became visible in between would be recorded although nobody uploaded it.
     * The check and the write are under one hold of the lock, which this thread may take again.
     *
     * @return true when the entries and the marker were written
     */
    public boolean seedSmsBackupRecordUnlessMarked(@NonNull Collection<String> entries) {
        synchronized (SMS_RECORD_LOCK) {
            return !hasSmsBackupRecordMarker() && seedSmsBackupRecord(entries);
        }
    }

    /**
     * Skip (REQ-MODERNIZATION-020 AC-13): the SMS watermark is set outright, as Skip always did,
     * and the entries of the SMS visible now within W below it join the record, with the marker,
     * in one commit.
     */
    public boolean setSmsWatermarkAndSeed(long watermark, @NonNull Collection<String> entries) {
        synchronized (SMS_RECORD_LOCK) {
            final Set<String> record = getSmsBackupRecord();
            record.addAll(entries);
            tellSelectionsAndPrune(record, watermark);
            final SharedPreferences.Editor editor = sharedPreferences.edit()
                .putLong(DataType.SMS.maxSyncedPreference, watermark)
                .putInt(SmsBackupWindow.MARKER_KEY, SmsBackupWindow.RECORD_VERSION);
            putSmsRecord(editor, record);
            return editor.commit();
        }
    }

    /**
     * Restore (REQ-MODERNIZATION-020 AC-16): the write-ahead entry of an SMS about to be
     * inserted, made before the insert so that no interruption can leave a restored row
     * unrecorded. Pruned against the stored watermark, so an entry the current window cannot
     * reach is not kept. Writes neither the watermark (the restore raises it after the insert,
     * as before) nor the marker.
     */
    public boolean recordRestoredSms(@NonNull ContentValues values) {
        final String entry = SmsBackupWindow.entryOf(values);
        if (entry == null) return false;
        synchronized (SMS_RECORD_LOCK) {
            final long stored = storedSmsWatermark();
            final Set<String> record = getSmsBackupRecord();
            record.add(entry);
            tellSelectionsAndPrune(record, stored);
            final SharedPreferences.Editor editor = sharedPreferences.edit();
            putSmsRecord(editor, record);
            return editor.commit();
        }
    }

    private long storedSmsWatermark() {
        return sharedPreferences.getLong(DataType.SMS.maxSyncedPreference, MAX_SYNCED_DATE);
    }

    private static void putSmsRecord(SharedPreferences.Editor editor, Set<String> record) {
        final String serialised = SmsBackupWindow.serialise(record);
        if (serialised == null) {
            editor.remove(SmsBackupWindow.RECORD_KEY);
        } else {
            editor.putString(SmsBackupWindow.RECORD_KEY, serialised);
        }
    }

    // -------------------------------------------------------------------------
    // U-088: the marks. A kind of message is marked from the moment the mail server refuses one of its
    // messages until a pass of a backup that ended without another failure has gone through the kind
    // (it queried the kind and met no refusal in it), or until Reset or the removal of the account
    // forgets it. One key for each kind, in this preferences file; each write is one commit(). A mark
    // says that the kind was refused and nothing else: not which message, and nothing the server said.
    // No mark keeps a kind out of a backup.
    // -------------------------------------------------------------------------

    private static final String REFUSED_KEY_PREFIX = "backup_refused_";

    private static String refusedKey(DataType dataType) {
        return REFUSED_KEY_PREFIX + dataType.name();
    }

    /** @return the kinds that are marked as refused, as a new set */
    public @NonNull Set<DataType> getRefused() {
        final EnumSet<DataType> refused = EnumSet.noneOf(DataType.class);
        for (DataType type : DataType.values()) {
            if (sharedPreferences.getBoolean(refusedKey(type), false)) refused.add(type);
        }
        return refused;
    }

    /** Marks a kind: the mail server has refused a message of it. */
    public boolean markRefused(@NonNull DataType dataType) {
        synchronized (SMS_RECORD_LOCK) {
            return sharedPreferences.edit().putBoolean(refusedKey(dataType), true).commit();
        }
    }

    /** Removes the marks of these kinds: a pass that ended without another failure has gone through them. Writes nothing when none of them is marked. */
    public void clearRefused(@NonNull Set<DataType> dataTypes) {
        synchronized (SMS_RECORD_LOCK) {
            SharedPreferences.Editor editor = null;
            for (DataType type : dataTypes) {
                if (!sharedPreferences.contains(refusedKey(type))) continue;
                if (editor == null) editor = sharedPreferences.edit();
                editor.remove(refusedKey(type));
            }
            if (editor != null) editor.commit();
        }
    }

    // -------------------------------------------------------------------------
    // U-089: what BackupFailureNotice keeps in this preferences file. A stretch of failed automatic
    // backups has two keys: its time, which BackupFailureNotice stores at a failure, and a note that
    // its notification has been posted. setFailureNotified writes the note only if the time is
    // stored, and each of the three functions that remove the time removes the note in the same
    // write. Each kind has one more key: a time that BackupFailureNotice stores for the kinds an
    // attempt went through. The times are longs, in milliseconds as the worker's clock gives them.
    // The functions below store and forget; BackupFailureNotice decides.
    // -------------------------------------------------------------------------

    /** What a getter of a time answers when none is stored. */
    public static final long NO_TIME = -1L;

    private static final String FAILING_SINCE_KEY = "auto_backup_failing_since";
    private static final String FAILURE_NOTIFIED_KEY = "auto_backup_failure_notified";
    private static final String GONE_THROUGH_AT_KEY_PREFIX = "backup_gone_through_at_";

    private static String goneThroughAtKey(DataType dataType) {
        return GONE_THROUGH_AT_KEY_PREFIX + dataType.name();
    }

    /** @return the stored time of the stretch ({@link #setFailingSince}), or {@link #NO_TIME} */
    public long getFailingSince() {
        return sharedPreferences.getLong(FAILING_SINCE_KEY, NO_TIME);
    }

    /** Stores the stretch's time, with a commit(). The note is left as it is. */
    public boolean setFailingSince(long time) {
        return sharedPreferences.edit().putLong(FAILING_SINCE_KEY, time).commit();
    }

    /** @return whether the note is stored ({@link #setFailureNotified}) */
    public boolean isFailureNotified() {
        return sharedPreferences.getBoolean(FAILURE_NOTIFIED_KEY, false);
    }

    /**
     * Notes, with a commit(), that the stored stretch has had its notification. The look for the stretch
     * and the write are one step under the record's lock, which {@link #clearLastSyncData} holds too.
     *
     * @return true when the note was written; false when no stretch is stored (nothing is written then)
     *         or when the commit failed
     */
    public boolean setFailureNotified() {
        synchronized (SMS_RECORD_LOCK) {
            return sharedPreferences.contains(FAILING_SINCE_KEY)
                && sharedPreferences.edit().putBoolean(FAILURE_NOTIFIED_KEY, true).commit();
        }
    }

    private boolean hasFailureStretch() {
        return sharedPreferences.contains(FAILING_SINCE_KEY) || sharedPreferences.contains(FAILURE_NOTIFIED_KEY);
    }

    /** Forgets the stretch and its note in one commit(). Writes nothing when neither is stored. */
    public void clearFailureStretch() {
        if (hasFailureStretch()) {
            sharedPreferences.edit().remove(FAILING_SINCE_KEY).remove(FAILURE_NOTIFIED_KEY).commit();
        }
    }

    /**
     * The same with apply(), for the main thread: both are gone for this process at once, and the file is
     * written later. A process that ends before that write keeps both in the file.
     */
    public void clearFailureStretchLater() {
        if (hasFailureStretch()) {
            sharedPreferences.edit().remove(FAILING_SINCE_KEY).remove(FAILURE_NOTIFIED_KEY).apply();
        }
    }

    /** @return the time that {@link #setGoneThroughAt} stored for {@code dataType}, or {@link #NO_TIME} */
    public long getGoneThroughAt(@NonNull DataType dataType) {
        return sharedPreferences.getLong(goneThroughAtKey(dataType), NO_TIME);
    }

    /** Stores {@code time} for each of these kinds in one commit(). Writes nothing for an empty set. */
    public void setGoneThroughAt(@NonNull Set<DataType> dataTypes, long time) {
        if (dataTypes.isEmpty()) return;
        final SharedPreferences.Editor editor = sharedPreferences.edit();
        for (DataType type : dataTypes) {
            editor.putLong(goneThroughAtKey(type), time);
        }
        editor.commit();
    }

    public long getMostRecentSyncedDate() {
        return Math.max(Math.max(
            getMaxSyncedDate(DataType.SMS),
            getMaxSyncedDate(DataType.CALLLOG)),
            getMaxSyncedDate(DataType.MMS));
    }

    /**
     * U-085: the first-run marker. A backup that has found nothing on a phone without any watermark sets
     * those of SMS and MMS to -1, so that it is no longer the first one. The check and the write are one
     * step under the record's lock: a date that a restore stores at the same time is never replaced.
     *
     * @return true when the marker has been written; false when some data type already had a watermark
     */
    public boolean markFirstRunDone() {
        synchronized (SMS_RECORD_LOCK) {
            for (DataType type : DataType.values()) {
                if (sharedPreferences.contains(type.maxSyncedPreference)) return false;
            }
            return sharedPreferences.edit()
                .putLong(DataType.SMS.maxSyncedPreference, MAX_SYNCED_DATE)
                .putLong(MMS.maxSyncedPreference, MAX_SYNCED_DATE)
                .commit();
        }
    }

    public void clearLastSyncData() {
        synchronized (SMS_RECORD_LOCK) {
            SharedPreferences.Editor editor = sharedPreferences.edit();
            for (DataType type : DataType.values()) {
                editor.remove(type.maxSyncedPreference);
                editor.remove(refusedKey(type));   // U-088: Reset and account removal forget the marks too
                editor.remove(goneThroughAtKey(type));   // U-089: and the time that setGoneThroughAt stored for the kind
            }
            // U-089: and the stretch of failed automatic backups with its note. No notification is removed here.
            editor.remove(FAILING_SINCE_KEY);
            editor.remove(FAILURE_NOTIFIED_KEY);
            // U-070: Reset and account removal also forget the SMS look-back record and its
            // marker (REQ-MODERNIZATION-020 AC-15), so nothing from earlier backups suppresses an SMS.
            editor.remove(SmsBackupWindow.RECORD_KEY);
            editor.remove(SmsBackupWindow.MARKER_KEY);
            editor.commit();
        }
    }

    public void registerDataTypeListener(DataTypeListener listener) {
        this.listener = listener;
        if (listener != null) {
            for (DataType type : DataType.values()) {
                listener.onChanged(type, this);
            }
        }
    }

    @Override
    public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {
        if (listener == null) return;
        for (DataType type : DataType.values()) {
            if (type.backupEnabledPreference.equals(key)) {
                listener.onChanged(type, this);
            }
        }
    }
}
