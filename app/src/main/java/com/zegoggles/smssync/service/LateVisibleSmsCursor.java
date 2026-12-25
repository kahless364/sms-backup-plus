package com.zegoggles.smssync.service;

import android.database.AbstractCursor;
import android.database.Cursor;
import android.database.MergeCursor;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;

/**
 * U-070 (REQ-MODERNIZATION-020): the SMS rows of one backup run as one cursor: the accepted
 * rows of the look-back (window) query first, then the accepted rows of the forward query,
 * each group in the order the fetch has chosen: normally the provider's date order; beside a
 * raise of the watermark the forward group has two parts. Only positions are mapped; every value
 * is read from the provider's own cursor (through a MergeCursor), so a row converts exactly as
 * it does when it comes from the forward query alone. AbstractCursor, not CursorWrapper:
 * Robolectric replaces CursorWrapper with a shadow, so a CursorWrapper subclass would be tested
 * against a different implementation than the one that runs on the phone.
 */
final class LateVisibleSmsCursor extends AbstractCursor {
    private final Cursor rows;
    private final int[] positions;

    private LateVisibleSmsCursor(@NonNull Cursor rows, @NonNull int[] positions) {
        this.rows = rows;
        this.positions = positions;
    }

    static @NonNull Cursor of(@NonNull Cursor window, @NonNull List<Integer> windowRows,
                              @Nullable Cursor forward, @NonNull List<Integer> forwardRows) {
        final Cursor tail = forward != null ? forward : BackupItemsFetcher.emptyCursor();
        final int offset = window.getCount();
        final int[] positions = new int[windowRows.size() + forwardRows.size()];
        int i = 0;
        for (int row : windowRows) positions[i++] = row;
        for (int row : forwardRows) positions[i++] = offset + row;
        return new LateVisibleSmsCursor(new MergeCursor(new Cursor[]{window, tail}), positions);
    }

    @Override public int getCount() { return positions.length; }

    @Override public boolean onMove(int oldPosition, int newPosition) {
        return rows.moveToPosition(positions[newPosition]);
    }

    @Override public String[] getColumnNames() { return rows.getColumnNames(); }
    @Override public String getString(int column) { return rows.getString(column); }
    @Override public short getShort(int column) { return rows.getShort(column); }
    @Override public int getInt(int column) { return rows.getInt(column); }
    @Override public long getLong(int column) { return rows.getLong(column); }
    @Override public float getFloat(int column) { return rows.getFloat(column); }
    @Override public double getDouble(int column) { return rows.getDouble(column); }
    @Override public boolean isNull(int column) { return rows.isNull(column); }
    @Override public int getType(int column) { return rows.getType(column); }
    @Override public byte[] getBlob(int column) { return rows.getBlob(column); }

    @Override public void close() {
        super.close();
        rows.close();
    }
}
