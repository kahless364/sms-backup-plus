package com.zegoggles.smssync.preferences;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteException;
import android.provider.Telephony;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Comparator;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * U-070 (REQ-MODERNIZATION-020, BUG-021): the SMS look-back bound W and the local record of
 * the SMS rows a backup has uploaded or examined within W below the SMS watermark.
 *
 * <p>The record is one string preference ({@link #RECORD_KEY}) in the default preferences
 * file, next to the watermark {@code max_synced_date}, so that Android's own app backup copies
 * both together (backup_descriptor.xml excludes only credentials.xml and pinned_certs.xml).
 * Entries are {@code <date>:<digest>}, comma-separated: the row's date in epoch milliseconds
 * and the first 16 hex characters of SHA-256 over the length-prefixed date, address and body,
 * hashed as their raw UTF-16 code units (two bytes per char, big-endian), so that no two
 * different texts, malformed ones included, give the same input. The record holds no address
 * and no text. The key leaves out the row type (an
 * outbox row that becomes sent must not be uploaded again) and the provider _id (a restore
 * and a move to another phone give rows new ids).
 */
public final class SmsBackupWindow {
    /**
     * W, the SMS look-back bound (REQ-MODERNIZATION-020 AC-3): 6 hours.
     *
     * <p>Derivation: Android 17 holds back an SMS containing a one-time code for three hours
     * after receipt (research 2026-11-21, sections 4.5 and 4.6); a margin of three more hours
     * covers release-time jitter and differences between the clock that dates a message and
     * the clock that releases it. Neither is measured. 3 h + 3 h = 6 h.
     *
     * <p>W is measured against the SMS watermark, not against the time the backup runs: a
     * backup cannot move the watermark past a withheld message's release time before it has
     * seen the message (messages carry receipt-time dates, none later than the clock), so a
     * backup that runs late still reaches it. The only evidence of the delay's length is run T
     * of the platform measurement S5-I1 (DES-MODERNIZATION-014, D14); a longer delay revisits W
     * by change record. Every user of W reads this constant: the window and seed queries
     * (BackupQueryBuilder) and the record's pruning, which the upload, Skip, upgrade and
     * restore writes all apply.
     */
    public static final long LOOK_BACK_MS = 21_600_000L;

    /** Preference key of the record. */
    public static final String RECORD_KEY = "sms_backup_record";
    /**
     * Preference key of the record's format version. Its presence means the record covers the
     * window below the watermark: the first backup's upload commit, Skip and the upgrade
     * seeding write it; a restore never does; a Reset removes it.
     */
    public static final String MARKER_KEY = "sms_backup_record_version";
    static final int RECORD_VERSION = 1;

    private static final int DIGEST_HEX_CHARS = 16;
    private static final char[] HEX = "0123456789abcdef".toCharArray();

    /** Orders entries by date, then by text, so the stored record is deterministic. */
    private static final Comparator<String> BY_DATE = new Comparator<String>() {
        @Override
        public int compare(String a, String b) {
            final int byDate = Long.compare(dateOf(a), dateOf(b));
            return byDate != 0 ? byDate : a.compareTo(b);
        }
    };

    private interface Row {
        @Nullable String get(String column);
    }

    private SmsBackupWindow() {
    }

    /** @return the record entry of an SMS, or null when its date is missing or not a number */
    public static @Nullable String entryOf(@Nullable String date, @Nullable String address, @Nullable String body) {
        if (date == null) return null;
        final long millis;
        try {
            millis = Long.parseLong(date.trim());
        } catch (NumberFormatException e) {
            return null;
        }
        final String a = address == null ? "" : address;
        final String b = body == null ? "" : body;
        return millis + ":" + digest(millis + "|" + a.length() + "|" + a + "|" + b.length() + "|" + b);
    }

    /** @return the entry of a converted row's column map (ConversionResult.getMapList), or null */
    public static @Nullable String entryOf(@Nullable final Map<String, String> row) {
        if (row == null) return null;
        return entryOfRow(new Row() {
            @Override
            public String get(String column) {
                return row.get(column);
            }
        });
    }

    /** @return the entry of the cursor's current row, or null */
    public static @Nullable String entryOf(@NonNull final Cursor row) {
        return entryOfRow(new Row() {
            @Override
            public String get(String column) {
                final int index = row.getColumnIndex(column);
                try {
                    return index < 0 || row.isNull(index) ? null : row.getString(index);
                } catch (SQLiteException e) {
                    // U-079: a binary (BLOB) value cannot be read as text. This must be the text
                    // MessageConverter.getMessageMap puts in the converted row: the key stored after
                    // the upload is made from that row, and only an equal key stops a second upload.
                    return "[BLOB]";
                }
            }
        });
    }

    /** @return the entry of an SMS about to be restored, or null */
    public static @Nullable String entryOf(@NonNull final ContentValues values) {
        return entryOfRow(new Row() {
            @Override
            public String get(String column) {
                return values.getAsString(column);
            }
        });
    }

    /** @return the number of entries dated above {@code watermark} */
    public static int countAbove(@NonNull Set<String> record, long watermark) {
        int n = 0;
        for (String entry : record) {
            if (dateOf(entry) > watermark) n++;
        }
        return n;
    }

    private static @Nullable String entryOfRow(Row row) {
        return entryOf(row.get(Telephony.TextBasedSmsColumns.DATE),
                row.get(Telephony.TextBasedSmsColumns.ADDRESS),
                row.get(Telephony.TextBasedSmsColumns.BODY));
    }

    static @NonNull Set<String> parse(@Nullable String serialised) {
        final Set<String> record = new TreeSet<String>(BY_DATE);
        if (serialised == null) return record;
        for (String entry : serialised.split(",")) {
            if (isEntry(entry)) record.add(entry);
        }
        return record;
    }

    static @Nullable String serialise(@NonNull Set<String> record) {
        if (record.isEmpty()) return null;
        final StringBuilder sb = new StringBuilder();
        for (String entry : record) {
            if (sb.length() > 0) sb.append(',');
            sb.append(entry);
        }
        return sb.toString();
    }

    /**
     * Removes every entry dated at or below {@code watermark - W}: no window below this
     * watermark, or a higher one, reaches it again. Nothing is removed while there is no
     * watermark (0 or below).
     */
    static void prune(@NonNull Set<String> record, long watermark) {
        if (watermark <= 0) return;
        final long bound = watermark - LOOK_BACK_MS;
        for (Iterator<String> it = record.iterator(); it.hasNext(); ) {
            if (dateOf(it.next()) <= bound) it.remove();
        }
    }

    static long dateOf(@NonNull String entry) {
        return Long.parseLong(entry.substring(0, entry.indexOf(':')));
    }

    private static boolean isEntry(String text) {
        final int colon = text.indexOf(':');
        if (colon <= 0 || text.length() - colon - 1 != DIGEST_HEX_CHARS) return false;
        try {
            Long.parseLong(text.substring(0, colon));
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * SHA-256 of the canonical text's UTF-16 code units, two bytes per char, big-endian. This is
     * total and one-to-one over Java strings, unpaired surrogates included; a charset encoder
     * (UTF-8, or the platform's UTF-16) would replace a malformed char, so two different bodies
     * could hash alike (plan 2.5).
     */
    private static String digest(String canonical) {
        try {
            final MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
            final byte[] units = new byte[canonical.length() * 2];
            for (int i = 0; i < canonical.length(); i++) {
                final char c = canonical.charAt(i);
                units[2 * i] = (byte) (c >> 8);
                units[2 * i + 1] = (byte) c;
            }
            final byte[] hash = sha256.digest(units);
            final char[] out = new char[DIGEST_HEX_CHARS];
            for (int i = 0; i < DIGEST_HEX_CHARS / 2; i++) {
                out[2 * i] = HEX[(hash[i] >> 4) & 0xF];
                out[2 * i + 1] = HEX[hash[i] & 0xF];
            }
            return new String(out);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }
}
