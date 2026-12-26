package com.zegoggles.smssync.service.exception;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.zegoggles.smssync.R;
import com.zegoggles.smssync.mail.DataType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * U-088: what the screen's error state carries when a backup started there has ended because the mail
 * server refused a message: the refused kinds, in the worker's order, and the server's filtered text for
 * the first of them, or null. The status row makes its own sentence of the two; every other reader of
 * the state gets the general error text. The exception's message is fixed words: it names no kind and
 * holds nothing the server said.
 */
public class RefusedBackupException extends Exception implements LocalizableException {
    public final @NonNull List<DataType> kinds;
    public final @Nullable String serverText;

    public RefusedBackupException(@NonNull List<DataType> kinds, @Nullable String serverText) {
        super("The mail server refused a message");
        this.kinds = Collections.unmodifiableList(new ArrayList<DataType>(kinds));
        this.serverText = serverText;
    }

    @Override
    public int errorResourceId() {
        return R.string.status_unknown_error;
    }
}
