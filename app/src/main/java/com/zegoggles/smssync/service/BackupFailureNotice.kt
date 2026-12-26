/*
 * Copyright (c) 2026 SMS Backup+
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.zegoggles.smssync.service

import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.zegoggles.smssync.App
import com.zegoggles.smssync.R
import com.zegoggles.smssync.activity.MainActivity
import com.zegoggles.smssync.preferences.DataTypePreferences
import com.zegoggles.smssync.preferences.Preferences
import java.text.DateFormat
import java.util.Date

/**
 * U-089 (CNTR-MODERNIZATION-004 v9, Error Handling, "One notification after a day of failed automatic backups").
 *
 * BackupWorker hands in each attempt that has a result while its job is active ([attemptEnded]). An attempt of an
 * automatic backup (INCOMING or REGULAR) that began its work and is not complete is a failure, if auto backup is
 * on when it is handed in. If no stretch is stored, the failure begins one: its time is stored. If the failure
 * will not be retried, the stretch began 24 hours ago or earlier and no note says that the notification was
 * posted, the notification is posted, if the app may post, and that is then noted. An attempt that is complete,
 * of any type of backup, ends the stretch: the time and the note are removed, and so is the notification.
 * [autoBackupSwitchedOff] forgets the stretch and removes the notification too.
 * DataTypePreferences.clearLastSyncData forgets the stretch and removes no notification.
 *
 * What an attempt was is read from BackupWorker's own record of it. "Complete" is [BackupAttempt.successful]: the
 * attempt did a backup, and its last pass ended without a refusal and without another failure. A Skip and a run
 * that ended because auto backup is off did no backup and count for nothing. A failed MANUAL or BROADCAST_INTENT
 * backup counts for nothing either: BackupType.isBackground() is true for BROADCAST_INTENT and is not asked here.
 *
 * BackupWorker calls [attemptEnded] outside the turn of BackupTurn, so two attempts can end at the same time,
 * and App calls [autoBackupSwitchedOff] on the main thread. Both read the stored stretch and then write it, and
 * both do so under [LOCK].
 */
class BackupFailureNotice(private val context: Context, private val preferences: Preferences) {

    /**
     * BackupWorker.doWork calls this when it has its result, and only while the run's job is active; that check
     * stands there. [attempt] is the worker's record of the attempt, [willBeRetried] says that the result is a
     * retry, [now] is the worker's clock in milliseconds. A RuntimeException thrown in here is logged as one
     * warning and goes no further, so doWork returns the result it had; an Error is not caught. (A
     * SecurityException of the post has a catch of its own in [failed].)
     */
    internal fun attemptEnded(type: BackupType, attempt: BackupAttempt, willBeRetried: Boolean, now: Long) {
        try {
            synchronized(LOCK) { count(type, attempt, willBeRetried, now) }
        } catch (e: RuntimeException) {
            Log.w(BackupWorker.TAG, "BackupWorker: the count of failed automatic backups, or its notification, failed", e)
        }
    }

    /**
     * Forgets the stretch and removes the notification; the kinds' times stay. The stretch is gone for this
     * process at once, and the settings file is written later (an apply(): App calls this on the main thread).
     * A process that ends before that write keeps the old stretch, and its note if it had one, in the file
     * (CNTR-MODERNIZATION-004 v9, limit (11) of the bullet named above).
     */
    fun autoBackupSwitchedOff() {
        synchronized(LOCK) {
            preferences.dataTypePreferences.clearFailureStretchLater()
            NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
        }
    }

    private fun count(type: BackupType, attempt: BackupAttempt, willBeRetried: Boolean, now: Long) {
        val store = preferences.dataTypePreferences
        // An attempt that is complete, and one that will not be retried and failed on nothing but refusals, date
        // the kinds they went through. An attempt that did no backup went through none.
        if (!attempt.failedOtherwise && !willBeRetried) store.setGoneThroughAt(attempt.goneThrough, now)
        val automatic = type == BackupType.INCOMING || type == BackupType.REGULAR
        if (attempt.successful) {
            completed(store)
        } else if (attempt.didBackup && automatic && preferences.isAutoBackupEnabled) {
            failed(store, gaveUp = !willBeRetried, now = now)
        }
    }

    /**
     * A complete backup: the stored time and the note are removed in one write, and the notification is removed,
     * whether a stretch was stored or not (DataTypePreferences.clearLastSyncData can leave one shown without a stretch).
     */
    private fun completed(store: DataTypePreferences) {
        if (store.failingSince != DataTypePreferences.NO_TIME) {
            Log.i(BackupWorker.TAG, "BackupWorker: a backup is complete; the count of failed automatic backups ends")
        }
        store.clearFailureStretch()
        NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
    }

    /**
     * A failure: an attempt of an automatic backup that began its work and is not complete, while auto backup is on.
     * [gaveUp]: it will not be retried.
     */
    private fun failed(store: DataTypePreferences, gaveUp: Boolean, now: Long) {
        var since = store.failingSince
        if (since == DataTypePreferences.NO_TIME || since > now) {
            // No stretch is stored: this failure begins one. Or the stored time lies in the future (for instance
            // because the phone's clock was set back behind the first failure): it becomes the current time, the
            // day begins anew, and the note of a posted notification stays as it is.
            since = now
            store.setFailingSince(now)
            Log.i(BackupWorker.TAG, "BackupWorker: an automatic backup failed; the day after which the owner is told begins now")
        }
        if (!gaveUp || now - since < DAY_MS || store.isFailureNotified) return
        val manager = NotificationManagerCompat.from(context)
        if (!mayPost(manager)) {
            Log.w(BackupWorker.TAG, "BackupWorker: automatic backups have failed for a day, but the app may not post notifications")
            return
        }
        try {
            manager.notify(NOTIFICATION_ID, notification(now))
        } catch (e: SecurityException) {
            // notify threw a SecurityException after mayPost had said yes. Nothing is noted, so the next automatic
            // attempt that gives up asks again.
            Log.w(BackupWorker.TAG, "BackupWorker: automatic backups have failed for a day, but the notification was refused", e)
            return
        }
        store.setFailureNotified()
        Log.i(BackupWorker.TAG, "BackupWorker: automatic backups have failed for a day; the owner is told by a notification")
    }

    /**
     * Asks the platform two things: whether the app's notifications are enabled, and whether the app's channel has
     * another importance than "none". A channel that the platform does not know counts as not blocked; before
     * Android 8 it knows none.
     */
    private fun mayPost(manager: NotificationManagerCompat): Boolean =
        manager.areNotificationsEnabled() &&
            manager.getNotificationChannelCompat(App.CHANNEL_ID)?.importance != NotificationManagerCompat.IMPORTANCE_NONE

    /**
     * The notification: the fixed title; the text of [text], also as the big text; a content intent for
     * MainActivity, immutable, without an action and without extras; auto-cancel; private visibility, with a
     * public version that has the title and the icon alone; "alert once"; and [now] as its time.
     */
    private fun notification(now: Long): Notification {
        val title = context.getString(R.string.notification_auto_backup_failing_title)
        val text = text()
        val opensTheApp = PendingIntent.getActivity(
            context, 0, Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val titleAlone = NotificationCompat.Builder(context, App.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .build()
        return NotificationCompat.Builder(context, App.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(opensTheApp)
            .setAutoCancel(true)
            .setOnlyAlertOnce(true)
            .setWhen(now)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setPublicVersion(titleAlone)
            .build()
    }

    /**
     * The kinds that are enabled now, in the order of DataType, each with its stored time
     * (DataTypePreferences.getGoneThroughAt; the default locale's medium date and short time) or "not known"; then
     * what the owner can do. With no kind enabled, only the latter. It is made of the kinds' names, those times and
     * three fixed texts, and of nothing else.
     */
    private fun text(): String {
        val store = preferences.dataTypePreferences
        val whatToDo = context.getString(R.string.notification_auto_backup_failing_action)
        val kinds = store.enabled()
        if (kinds.isEmpty()) return whatToDo
        val format = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
        val times = kinds.joinToString(", ") { kind ->
            val at = store.getGoneThroughAt(kind)
            val time = if (at == DataTypePreferences.NO_TIME) {
                context.getString(R.string.notification_auto_backup_failing_not_known)
            } else {
                format.format(Date(at))
            }
            context.getString(kind.resId) + " " + time
        }
        return context.getString(R.string.notification_auto_backup_failing_last, times) + " " + whatToDo
    }

    companion object {
        /** The notification's id. 1 is the backup's progress notification, 2 the restore's. */
        const val NOTIFICATION_ID = 3

        private const val DAY_MS = 24 * 60 * 60 * 1000L

        /** One for the process: every BackupFailureNotice reads and writes the same stored stretch. */
        private val LOCK = Any()
    }
}
