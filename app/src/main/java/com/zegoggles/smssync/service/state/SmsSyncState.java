package com.zegoggles.smssync.service.state;

public enum SmsSyncState {
    INITIAL,
    CALC,
    LOGIN,
    BACKUP,
    RESTORE,
    ERROR,
    CANCELED_BACKUP,
    CANCELED_RESTORE,
    FINISHED_BACKUP,
    FINISHED_RESTORE,
    UPDATING_THREADS,
    /** U-086: a backup started on the screen waits until another backup has ended; counts as running. */
    WAITING_BACKUP
}
