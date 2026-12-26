package com.zegoggles.smssync.activity;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.drawable.Drawable;
import android.os.Parcel;
import android.os.Parcelable;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.preference.Preference;
import androidx.preference.PreferenceViewHolder;

// U-020: import com.squareup.otto.Subscribe removed (AC-15)
import com.zegoggles.smssync.App;
import com.zegoggles.smssync.R;
import com.zegoggles.smssync.activity.events.PerformAction;
import com.zegoggles.smssync.mail.DataType;
import com.zegoggles.smssync.preferences.AuthPreferences;
import com.zegoggles.smssync.preferences.Preferences;
// U-020: CancelEvent, SmsBackupService.isServiceWorking(), SmsRestoreService.isServiceIdle() removed
import com.zegoggles.smssync.service.exception.EncryptionDegradedException;
import com.zegoggles.smssync.service.exception.RefusedBackupException;
import com.zegoggles.smssync.service.state.BackupState;
import com.zegoggles.smssync.service.state.RestoreState;
import com.zegoggles.smssync.service.state.SmsSyncState;
import com.zegoggles.smssync.service.state.State;
import com.zegoggles.smssync.service.state.SyncEvent;
import com.zegoggles.smssync.utils.Drawables;

import java.text.DateFormat;
import java.util.Date;
import java.util.List;

import static com.zegoggles.smssync.App.LOCAL_LOGV;
import static com.zegoggles.smssync.App.TAG;
import static com.zegoggles.smssync.service.state.SyncEvent.Cancel.Origin.USER;
import static com.zegoggles.smssync.activity.events.PerformAction.Actions.Backup;
import static com.zegoggles.smssync.activity.events.PerformAction.Actions.Restore;

public class StatusPreference extends Preference implements View.OnClickListener {
    /** Discriminator for the status icon — maps to one of the four static drawables. */
    enum IconKind {
        IDLE, DONE, ERROR, SYNCING
    }

    private Button backupButton;
    private Button restoreButton;

    private ImageView statusIcon;

    private TextView statusLabel;
    private TextView syncDetailsLabel;

    private ProgressBar progressBar;
    private final Preferences preferences;

    private final int idleColor, doneColor, errorColor, syncingColor;
    private final Drawable idle, done, error, syncing;

    private static final int doneDrawable = R.drawable.ic_done;
    private static final int idleDrawable = doneDrawable;
    private static final int errorDrawable = R.drawable.ic_syncing_problem;
    private static final int syncingDrawable = R.drawable.ic_syncing;

    // Tracking fields for serialisable view state (updated whenever color/icon change).
    // Package-private visibility to allow direct access from same-package unit tests.
    int currentStatusColor;
    IconKind currentIconKind = IconKind.IDLE;

    // Snapshot stored by onRestoreInstanceState; consumed (and cleared) in onBindViewHolder.
    // Package-private visibility to allow verification from same-package unit tests.
    SavedState restoredState = null;

    // U-020: coroutine scope for state/event Flow collection; cancelled in onDetached (AC-15).
    private kotlinx.coroutines.CoroutineScope collectionScope = null;

    @SuppressWarnings("unused")
    public StatusPreference(Context context) {
        this(context, null);
    }

    @SuppressWarnings("WeakerAccess")
    public StatusPreference(Context context, AttributeSet attrs) {
        this(context, attrs, 0, 0);
    }

    @SuppressWarnings("WeakerAccess")
    public StatusPreference(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        preferences = new Preferences(context);
        TypedArray a = context.getTheme().obtainStyledAttributes(
                attrs,
                R.styleable.StatusPreference,
                defStyleAttr,
                defStyleRes);
        idleColor = a.getColor(R.styleable.StatusPreference_statusIdle, 0);
        doneColor = a.getColor(R.styleable.StatusPreference_statusDone, 0);
        errorColor = a.getColor(R.styleable.StatusPreference_statusError, 0);
        syncingColor = a.getColor(R.styleable.StatusPreference_statusSyncing, 0);
        a.recycle();

        idle = Drawables.getTinted(context.getResources(), idleDrawable, idleColor);
        done = Drawables.getTinted(context.getResources(), doneDrawable, doneColor);
        error = Drawables.getTinted(context.getResources(), errorDrawable, errorColor);
        syncing = Drawables.getTinted(context.getResources(),syncingDrawable, syncingColor);

        // Initialise tracking fields to the default (idle) state.
        currentStatusColor = idleColor;
        currentIconKind = IconKind.IDLE;
    }

    @Override
    public void onDetached() {
        super.onDetached();
        // U-020: App.unregister(this) removed (AC-15). Cancel the collection scope.
        if (collectionScope != null) {
            StatusPreferenceFlowHelper.cancelScope(collectionScope);
            collectionScope = null;
        }
    }

    @Override
    public void onClick(View which) {
        if (which == backupButton) {
            onBackup();
        } else if (which == restoreButton) {
            onRestore();
        }
    }

    @Override
    public void onBindViewHolder(PreferenceViewHolder holder) {
        super.onBindViewHolder(holder);

        backupButton = (Button) holder.findViewById(R.id.sync_button);
        backupButton.setOnClickListener(this);

        restoreButton = (Button) holder.findViewById(R.id.restore_button);
        restoreButton.setOnClickListener(this);

        statusIcon = (ImageView) holder.findViewById(R.id.status_icon);
        statusLabel = (TextView) holder.findViewById(R.id.status_label);
        View syncDetails = holder.findViewById(R.id.details_sync);
        syncDetailsLabel = syncDetails.findViewById(R.id.details_sync_label);
        progressBar = syncDetails.findViewById(R.id.details_sync_progress);

        if (restoredState != null) {
            // A configuration change (e.g. rotation) occurred while a backup/restore was shown.
            // Apply the snapshot instead of calling idle() so the row repaints to the
            // pre-rotation state without a visible flash.
            applyRestoredState(restoredState);
            restoredState = null;
        } else {
            idle();
        }

        // U-020: App.register(this) replaced by Flow collection (AC-15).
        if (collectionScope != null) {
            StatusPreferenceFlowHelper.cancelScope(collectionScope);
        }
        collectionScope = StatusPreferenceFlowHelper.startCollection(App.syncStateRepository(), this);
    }

    @Override
    public Parcelable onSaveInstanceState() {
        final Parcelable superState = super.onSaveInstanceState();
        final SavedState s = new SavedState(superState);
        s.statusText    = statusLabel     == null ? null : statusLabel.getText();
        s.statusColor   = currentStatusColor;
        s.detailsText   = syncDetailsLabel == null ? null : syncDetailsLabel.getText();
        s.progress      = progressBar     == null ? 0    : progressBar.getProgress();
        s.max           = progressBar     == null ? 0    : progressBar.getMax();
        s.indeterminate = progressBar     != null && progressBar.isIndeterminate();
        s.iconKind      = currentIconKind.ordinal();
        return s;
    }

    @Override
    public void onRestoreInstanceState(Parcelable state) {
        if (state == null || !state.getClass().equals(SavedState.class)) {
            super.onRestoreInstanceState(state);
            return;
        }
        final SavedState s = (SavedState) state;
        super.onRestoreInstanceState(s.getSuperState());
        // Cache the snapshot; re-apply in onBindViewHolder once views are bound.
        this.restoredState = s;
    }

    // U-020: @Subscribe removed — called by StatusPreferenceFlowHelper (AC-15).
    void restoreStateChanged(final RestoreState newState) {
        if (App.LOCAL_LOGV) Log.v(TAG, "restoreStateChanged:" + newState);

        stateChanged(newState);
        switch (newState.state) {
            case RESTORE:
                backupButton.setEnabled(false);
                restoreButton.setText(R.string.ui_restore_button_label_restoring);
                statusLabel.setText(R.string.status_restore);
                syncDetailsLabel.setText(newState.getNotificationLabel(getContext().getResources()));
                progressBar.setIndeterminate(false);
                progressBar.setProgress(newState.currentRestoredCount);
                progressBar.setMax(newState.itemsToRestore);
                break;
            case FINISHED_RESTORE:
                finishedRestore(newState);
                break;

            case CANCELED_RESTORE:
                statusLabel.setText(R.string.status_canceled);
                syncDetailsLabel.setText(getString(R.string.status_restore_canceled_details,
                        newState.currentRestoredCount,
                        newState.itemsToRestore));
                break;
            case UPDATING_THREADS:
                progressBar.setIndeterminate(true);
                syncDetailsLabel.setText(R.string.status_updating_threads);
                break;

        }
    }

    // U-020: @Subscribe removed — called by StatusPreferenceFlowHelper (AC-15).
    void backupStateChanged(final BackupState newState) {
        if (App.LOCAL_LOGV) Log.v(TAG, "backupStateChanged:"+newState);
        // U-054 (SE-002): ERROR states must always surface — do not suppress them even when
        // the backup type is a background type (REGULAR, INCOMING, etc.). Background-type
        // progress/completion updates are suppressed in the UI (they would be confusing noise),
        // but an ERROR, including the ENCRYPTION_DEGRADED launch warning, must always render.
        if (newState.backupType.isBackground() && newState.state != SmsSyncState.ERROR) return;

        stateChanged(newState);

        switch (newState.state) {
            case FINISHED_BACKUP:
                finishedBackup(newState);
                break;
            case WAITING_BACKUP:
                // U-086: the button cancels the waiting backup. LOGIN and CALC leave both buttons as
                // they are, so for as long as the row stays bound this holds until the end of the run.
                restoreButton.setEnabled(false);
                backupButton.setText(R.string.ui_sync_button_label_syncing);
                break;
            case BACKUP:
                restoreButton.setEnabled(false);
                backupButton.setText(R.string.ui_sync_button_label_syncing);
                statusLabel.setText(R.string.status_backup);
                syncDetailsLabel.setText(newState.getNotificationLabel(getContext().getResources()));
                progressBar.setIndeterminate(false);
                progressBar.setProgress(newState.currentSyncedItems);
                progressBar.setMax(newState.itemsToSync);
                break;
            case CANCELED_BACKUP:
                statusLabel.setText(R.string.status_canceled);
                syncDetailsLabel.setText(getString(R.string.status_canceled_details,
                        newState.currentSyncedItems,
                        newState.itemsToSync));
                break;
        }
    }

    // U-020: @Subscribe removed — called by StatusPreferenceFlowHelper (AC-15).
    void onMissingPermissions(SyncEvent.MissingPermissions event) {
        displayMissingPermissions(event.getPermissions());
    }

    private void onBackup() {
        // U-020: SmsBackupService.isServiceWorking() replaced by repository state check (AC-8b)
        boolean backupRunning = App.syncStateRepository() != null
            && App.syncStateRepository().getState().getValue().isRunning()
            && App.syncStateRepository().getState().getValue() instanceof BackupState;
        if (!backupRunning) {
            if (LOCAL_LOGV) Log.v(TAG, "user requested sync");
            // U-020: App.post(new PerformAction(...)) replaced by tryEmitEvent (AC-15c)
            if (App.syncStateRepository() != null) {
                boolean emitted = App.syncStateRepository().tryEmitEvent(
                    new SyncEvent.PerformActionRequested(Backup, preferences.confirmAction()));
                if (!emitted) Log.w(TAG, "onBackup: tryEmitEvent(PerformAction) returned false");
            }
        } else {
            if (LOCAL_LOGV) Log.v(TAG, "user requested cancel");
            // Sync button will be restored on next status update.
            backupButton.setText(R.string.ui_sync_button_label_canceling);
            backupButton.setEnabled(false);
            // U-020: App.post(new CancelEvent()) replaced by tryEmitEvent(Cancel(USER)) (AC-15c)
            if (App.syncStateRepository() != null) {
                boolean emitted = App.syncStateRepository().tryEmitEvent(
                    new SyncEvent.Cancel(USER));
                if (!emitted) Log.w(TAG, "onBackup cancel: tryEmitEvent(Cancel) returned false");
            }
        }
    }

    private void onRestore() {
        if (LOCAL_LOGV) Log.v(TAG, "restore");
        // U-020: SmsRestoreService.isServiceIdle() replaced by repository state check (AC-9b)
        boolean restoreRunning = App.syncStateRepository() != null
            && App.syncStateRepository().getState().getValue().isRunning()
            && App.syncStateRepository().getState().getValue() instanceof RestoreState;
        if (!restoreRunning) {
            // U-020: App.post(new PerformAction(...)) replaced by tryEmitEvent (AC-15c)
            if (App.syncStateRepository() != null) {
                boolean emitted = App.syncStateRepository().tryEmitEvent(
                    new SyncEvent.PerformActionRequested(Restore, preferences.confirmAction()));
                if (!emitted) Log.w(TAG, "onRestore: tryEmitEvent(PerformAction) returned false");
            }
        } else {
            restoreButton.setText(R.string.ui_sync_button_label_canceling);
            restoreButton.setEnabled(false);
            // U-020: App.post(new CancelEvent()) replaced by tryEmitEvent(Cancel(USER)) (AC-15c)
            if (App.syncStateRepository() != null) {
                boolean emitted = App.syncStateRepository().tryEmitEvent(
                    new SyncEvent.Cancel(USER));
                if (!emitted) Log.w(TAG, "onRestore cancel: tryEmitEvent(Cancel) returned false");
            }
        }
    }

    private void onAuthFailed() {
        statusLabel.setText(R.string.status_auth_failure);

        if (new AuthPreferences(getContext()).useXOAuth()) {
            syncDetailsLabel.setText(R.string.status_auth_failure_details_xoauth);
        } else {
            syncDetailsLabel.setText(R.string.status_auth_failure_details_plain);
        }
    }

    private void displayMissingPermissions(List<AppPermission> appPermissions) {
        statusLabel.setText(R.string.status_permission_problem);
        syncDetailsLabel.setText(AppPermission.formatMissingPermissionDetails(getContext().getResources(), appPermissions));
    }

    private void calc() {
        statusLabel.setText(R.string.status_working);
        syncDetailsLabel.setText(R.string.status_calc_details);
        progressBar.setIndeterminate(true);
    }

    private void finishedBackup(BackupState state) {
        int backedUpCount = state.currentSyncedItems;
        String text = null;
        if (backedUpCount == preferences.getMaxItemsPerSync()) {
            text = getString(R.string.status_backup_done_details_max_per_sync, backedUpCount);
        } else if (backedUpCount > 0) {
            text = getQuantityString(R.plurals.status_backup_done_details, backedUpCount, backedUpCount);
        } else if (backedUpCount == 0) {
            text = getString(R.string.status_backup_done_details_noitems);
        }
        syncDetailsLabel.setText(text);
        statusLabel.setText(R.string.status_done);
        currentStatusColor = doneColor;
        statusLabel.setTextColor(doneColor);
        currentIconKind = IconKind.DONE;
        statusIcon.setImageDrawable(done);
    }

    private void finishedRestore(RestoreState newState) {
        currentStatusColor = doneColor;
        statusLabel.setTextColor(doneColor);
        statusLabel.setText(R.string.status_done);
        currentIconKind = IconKind.DONE;
        statusIcon.setImageDrawable(done);
        syncDetailsLabel.setText(getQuantityString(
                R.plurals.status_restore_done_details,
                newState.actualRestoredCount,
                newState.actualRestoredCount,
                newState.duplicateCount));
    }

    private void idle() {
        syncDetailsLabel.setText(getLastSyncText(preferences.getDataTypePreferences().getMostRecentSyncedDate()));
        statusLabel.setText(R.string.status_idle);
        currentStatusColor = idleColor;
        statusLabel.setTextColor(idleColor);
        currentIconKind = IconKind.IDLE;
        statusIcon.setImageDrawable(idle);
    }

    private String getLastSyncText(final long lastSync) {
        return getString(R.string.status_idle_details,
                lastSync < 0 ? getString(R.string.status_idle_details_never) :
                        DateFormat.getDateTimeInstance().format(new Date(lastSync)));
    }

    private void stateChanged(State state) {
        setViewAttributes(state.state);
        switch (state.state) {
            case INITIAL:
                idle();
                break;
            case LOGIN:
                statusLabel.setText(R.string.status_working);
                syncDetailsLabel.setText(R.string.status_login_details);
                progressBar.setIndeterminate(true);
                break;
            case CALC:
                calc();
                break;
            case WAITING_BACKUP:
                statusLabel.setText(R.string.status_working);
                syncDetailsLabel.setText(R.string.status_waiting_backup_details);
                progressBar.setIndeterminate(true);
                break;
            case ERROR:
                if (state.isAuthException()) {
                    onAuthFailed();
                } else if (state.isPermissionException()) {
                    displayMissingPermissions(AppPermission.from(state.getMissingPermissions()));
                } else if (state.exception instanceof EncryptionDegradedException) {
                    // U-054 (SE-002): Show the distinct degraded-encryption headline and detail.
                    // EncryptionDegradedException implements LocalizableException, so
                    // state.getErrorMessage() returns status_encryption_degraded_details.
                    final String detailMessage = state.getErrorMessage(getContext().getResources());
                    statusLabel.setText(R.string.status_encryption_degraded);
                    syncDetailsLabel.setText(detailMessage == null
                            ? getString(R.string.status_encryption_degraded_details)
                            : detailMessage);
                } else if (state.exception instanceof RefusedBackupException) {
                    // U-088: a backup the mail server refused. The headline is the one of every error.
                    statusLabel.setText(R.string.status_unknown_error);
                    syncDetailsLabel.setText(refusedDetails((RefusedBackupException) state.exception));
                } else {
                    final String errorMessage = state.getErrorMessage(getContext().getResources());
                    statusLabel.setText(R.string.status_unknown_error);
                    syncDetailsLabel.setText(getString(R.string.status_unknown_error_details,
                            errorMessage == null ? "N/A" : errorMessage));
                }
                break;
        }
    }

    /**
     * U-088: the details of a refused backup. The kinds in brackets are the names the app has for them. The
     * server's text is a format argument, never a format string, and is set as plain text.
     */
    private String refusedDetails(RefusedBackupException refused) {
        final StringBuilder kinds = new StringBuilder();
        for (DataType kind : refused.kinds) {
            if (kinds.length() > 0) kinds.append(", ");
            kinds.append(getString(kind.resId));
        }
        return refused.serverText == null
                ? getString(R.string.status_refused_details_no_reason, kinds)
                : getString(R.string.status_refused_details, kinds, refused.serverText);
    }

    private void setViewAttributes(final SmsSyncState state) {
        switch (state) {
            case LOGIN:
            case CALC:
            case WAITING_BACKUP:
            case BACKUP:
            case RESTORE:
                currentStatusColor = syncingColor;
                statusLabel.setTextColor(syncingColor);
                currentIconKind = IconKind.SYNCING;
                statusIcon.setImageDrawable(syncing);
                break;
            case ERROR:
                progressBar.setProgress(0);
                progressBar.setIndeterminate(false);
                currentStatusColor = errorColor;
                statusLabel.setTextColor(errorColor);
                currentIconKind = IconKind.ERROR;
                statusIcon.setImageDrawable(error);
                setButtonsToDefault();
                break;
            default:
                progressBar.setProgress(0);
                progressBar.setIndeterminate(false);
                currentStatusColor = idleColor;
                statusLabel.setTextColor(idleColor);
                currentIconKind = IconKind.IDLE;
                statusIcon.setImageDrawable(idle);
                setButtonsToDefault();
                break;
        }
    }

    /** Apply a previously-saved state snapshot to the (now-bound) views. */
    private void applyRestoredState(SavedState s) {
        if (s.statusText != null) {
            statusLabel.setText(s.statusText);
        }
        currentStatusColor = s.statusColor;
        statusLabel.setTextColor(s.statusColor);
        if (s.detailsText != null) {
            syncDetailsLabel.setText(s.detailsText);
        }
        progressBar.setIndeterminate(s.indeterminate);
        progressBar.setMax(s.max);
        progressBar.setProgress(s.progress);
        final IconKind kind = IconKind.values()[s.iconKind];
        currentIconKind = kind;
        switch (kind) {
            case DONE:    statusIcon.setImageDrawable(done);    break;
            case ERROR:   statusIcon.setImageDrawable(error);   break;
            case SYNCING: statusIcon.setImageDrawable(syncing); break;
            default:      statusIcon.setImageDrawable(idle);    break;
        }
    }

    private void setButtonsToDefault() {
        restoreButton.setEnabled(true);
        restoreButton.setText(R.string.ui_restore_button_label_idle);
        backupButton.setEnabled(true);
        backupButton.setText(R.string.ui_sync_button_label_idle);
    }

    private String getString(int resourceId, Object... formatArgs) {
        return getContext().getResources().getString(resourceId, formatArgs);
    }

    private String getQuantityString(int resourceId, int quantity, Object... formatArgs) {
        return getContext().getResources().getQuantityString(resourceId, quantity, formatArgs);
    }

    // -----------------------------------------------------------------------
    // Instance-state save/restore
    // -----------------------------------------------------------------------

    /**
     * Carries the transient view state of {@link StatusPreference} across
     * configuration changes (e.g. screen rotation).  Implements the standard
     * {@link Preference.BaseSavedState} pattern.
     */
    static final class SavedState extends Preference.BaseSavedState {

        CharSequence statusText;
        int          statusColor;
        CharSequence detailsText;
        int          progress;
        int          max;
        boolean      indeterminate;
        /** Ordinal of {@link IconKind}. */
        int          iconKind;

        SavedState(Parcelable superState) {
            super(superState);
        }

        private SavedState(Parcel source) {
            super(source);
            statusText    = source.readString();
            statusColor   = source.readInt();
            detailsText   = source.readString();
            progress      = source.readInt();
            max           = source.readInt();
            indeterminate = source.readInt() != 0;
            iconKind      = source.readInt();
        }

        @Override
        public void writeToParcel(Parcel dest, int flags) {
            super.writeToParcel(dest, flags);
            dest.writeString(statusText   == null ? null : statusText.toString());
            dest.writeInt(statusColor);
            dest.writeString(detailsText  == null ? null : detailsText.toString());
            dest.writeInt(progress);
            dest.writeInt(max);
            dest.writeInt(indeterminate ? 1 : 0);
            dest.writeInt(iconKind);
        }

        public static final Parcelable.Creator<SavedState> CREATOR =
                new Parcelable.Creator<SavedState>() {
                    @Override
                    public SavedState createFromParcel(Parcel source) {
                        return new SavedState(source);
                    }

                    @Override
                    public SavedState[] newArray(int size) {
                        return new SavedState[size];
                    }
                };
    }
}
