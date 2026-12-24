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
     * restore, a Reset, Skip or another backup's upload falls between the three values. Only the
     * first-run marker of -1 (BackupWorker, nothing to back up) is written without it.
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
     * then queried the phone. If an overlapping backup has written the marker since, nothing is
     * written: an SMS that became visible in between would be recorded although nobody uploaded it.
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

    public long getMostRecentSyncedDate() {
        return Math.max(Math.max(
            getMaxSyncedDate(DataType.SMS),
            getMaxSyncedDate(DataType.CALLLOG)),
            getMaxSyncedDate(DataType.MMS));
    }

    public void clearLastSyncData() {
        synchronized (SMS_RECORD_LOCK) {
            SharedPreferences.Editor editor = sharedPreferences.edit();
            for (DataType type : DataType.values()) {
                editor.remove(type.maxSyncedPreference);
            }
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
