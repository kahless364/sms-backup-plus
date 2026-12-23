#!/usr/bin/env python3
"""U-076 edit and injection tool (plan sections 3.1 to 3.3 and 4.8).

Usage (from the repository root, ROOT = .):
  python -I -X utf8 u076_edits.py ROOT start      every edit's old text occurs exactly once in its file
  python -I -X utf8 u076_edits.py ROOT apply      start check, then apply every edit; each file keeps its line endings
  python -I -X utf8 u076_edits.py ROOT fixed      every new text occurs exactly once; no old text is left
  python -I -X utf8 u076_edits.py ROOT mutants    every injection's old text occurs exactly once in the fixed scheduler
  python -I -X utf8 u076_edits.py ROOT mutate ID  apply one injection (M-1 to M-9) to the fixed scheduler
  python -I -X utf8 u076_edits.py ROOT hunks DIFF  AC-15: every hunk of a `git diff -U0 <start>` file lies in an allowed
                                                 place (old line ranges at Start), and every changed line of the
                                                 port is a comment line (ROOT is not read)
Texts are compared with line endings normalised to LF. One line per check, then a RESULT line.
Exit 0 = every check passed; 1 = a mismatch (nothing written); 2 = usage, a missing file or mixed line endings.
"""
import hashlib
import os
import sys

WMS = "app/src/main/java/com/zegoggles/smssync/scheduler/WorkManagerScheduler.kt"
BS = "app/src/main/java/com/zegoggles/smssync/scheduler/BackupScheduler.java"

W1_OLD = """ * - **INV-1 single-flight**: [ExistingWorkPolicy.REPLACE] for one-off work;
 *   [ExistingPeriodicWorkPolicy.UPDATE] for periodic. Source: `setReplaceCurrent(true)` on
 *   every job in `BackupJobs.java:188`.
"""
W1_NEW = """ * - **INV-1 single-flight**: [ExistingWorkPolicy.REPLACE] for one-off work;
 *   [ExistingPeriodicWorkPolicy.UPDATE] for periodic work (REGULAR, CONTENT_TRIGGER). REGULAR
 *   falls back to [ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE] only when its UPDATE fails
 *   (a one-time entry left under REGULAR by an earlier build). One work kind per unique name:
 *   the boot path registers the REGULAR periodic work and never enqueues a one-off under
 *   REGULAR (CNTR-MODERNIZATION-004 v4). Source: `setReplaceCurrent(true)` on every job in
 *   `BackupJobs.java:188`.
"""

W2_OLD = """ * **Unique work names**: [BackupType.name] for regular/incoming/immediate, plus
 * [CONTENT_TRIGGER_UNIQUE_NAME] for the content-trigger periodic work. Names must be
 * stable across app restarts because WorkManager persists work by unique name.
"""
W2_NEW = """ * **Unique work names**: [BackupType.name] for regular/incoming/immediate/manual/skip, plus
 * [CONTENT_TRIGGER_UNIQUE_NAME] for the content-trigger periodic work. The boot path has no
 * unique name of its own: it registers the REGULAR periodic work (no BOOT name is used).
 * Names must be stable across app restarts because WorkManager persists work by unique name.
"""

W3_OLD = """        /**
         * Minimum interval for PeriodicWorkRequest is 15 minutes per WorkManager API.
         * This fallback is used when getRegularTimeoutSecs() returns a value below 15 minutes.
         */
"""
W3_NEW = """        /**
         * Minimum interval for PeriodicWorkRequest is 15 minutes per WorkManager API.
         * A positive getRegularTimeoutSecs() below 15 minutes is raised to it. A non-positive
         * value means "Never" and registers nothing (CNTR-MODERNIZATION-004 v4, Rule 4a).
         */
"""

W4_OLD = """    /**
     * Schedules a recurring backup.
     * INV-1: UPDATE on stable unique name; INV-2: UNMETERED or CONNECTED; INV-3: EXPONENTIAL/30s.
     * Interval = [Preferences.getRegularTimeoutSecs] seconds (minimum 15 minutes per WM API).
     * Returns null if autoBackupEnabled is false.
     *
     * U-054 (SE-002): returns null without enqueuing any work when
     * [SecretStore.isEncryptionDegraded] returns true. A degraded device must not enqueue
     * automatic backup work that would fail when credentials cannot be decrypted.
     */
    override fun scheduleRegular(): ScheduledJob? {
        if (secretStore.isEncryptionDegraded()) {
            Log.w(TAG, "WorkManagerScheduler.scheduleRegular: blocked — encryption degraded, credentials in plaintext")
            return null
        }
        if (!preferences.isAutoBackupEnabled) {
            Log.d(TAG, "WorkManagerScheduler.scheduleRegular: skipped (autoBackup disabled)")
            return null
        }

        val intervalSecs = maxOf(preferences.regularTimeoutSecs.toLong(), PERIODIC_MIN_INTERVAL_SECS)

        val request = PeriodicWorkRequest.Builder(
            BackupWorker::class.java,
            intervalSecs,
            TimeUnit.SECONDS
        )
            .setConstraints(networkConstraints(BackupType.REGULAR))
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, BACKOFF_INITIAL_SECS, TimeUnit.SECONDS)
            .addTag(BackupType.REGULAR.name)
            .build()

        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(
                BackupType.REGULAR.name,
                ExistingPeriodicWorkPolicy.UPDATE,
                request
            )

        Log.d(TAG, "WorkManagerScheduler.scheduleRegular: enqueued REGULAR with " +
                "interval=${intervalSecs}s, network=${constraintDescription(BackupType.REGULAR)}")
        return ScheduledJob(BackupType.REGULAR.name, "WorkManagerScheduler:REGULAR @ ${intervalSecs}s")
    }
"""
W4_NEW = """    /**
     * Registers the recurring regular backup (unique name and tag REGULAR, a periodic BackupWorker).
     * INV-1: [ExistingPeriodicWorkPolicy.UPDATE] on the stable unique name; only when that UPDATE
     * fails (a one-time entry under REGULAR left by an earlier build) is the same request
     * re-registered with [ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE].
     * INV-2: UNMETERED or CONNECTED; INV-3: EXPONENTIAL/30s.
     * Interval = [Preferences.getRegularTimeoutSecs] seconds; a positive value below 15 minutes is
     * raised to 15 minutes (the WorkManager minimum). A non-positive value ("Never" is -1; 0 too)
     * registers nothing, cancels REGULAR and returns null (CNTR-MODERNIZATION-004 v4, Rule 4a;
     * the legacy `inSeconds > 0` rule, BackupJobs.java:132).
     * Returns null if autoBackupEnabled is false (nothing is cancelled then).
     *
     * U-054 (SE-002): returns null without enqueuing any work when
     * [SecretStore.isEncryptionDegraded] returns true. A degraded device must not enqueue
     * automatic backup work that would fail when credentials cannot be decrypted.
     */
    override fun scheduleRegular(): ScheduledJob? {
        if (secretStore.isEncryptionDegraded()) {
            Log.w(TAG, "WorkManagerScheduler.scheduleRegular: blocked — encryption degraded, credentials in plaintext")
            return null
        }
        if (!preferences.isAutoBackupEnabled) {
            Log.d(TAG, "WorkManagerScheduler.scheduleRegular: skipped (autoBackup disabled)")
            return null
        }
        return registerRegular("scheduleRegular", 0L)
    }
"""

W5_OLD = """    /**
     * Schedules (or cancels) jobs on device boot.
     * If !isAutoBackupEnabled: cancels all; returns null.
     * Otherwise: schedules regular backup with BOOT_BACKUP_DELAY (60s) initial delay.
     * Source: BackupJobs.java:86-97; BOOT_BACKUP_DELAY = 60 (line 56).
     *
     * U-054 (SE-002): returns null without enqueuing any work when
     * [SecretStore.isEncryptionDegraded] returns true. A degraded device must not enqueue
     * automatic backup work that would fail when credentials cannot be decrypted.
     */
    override fun scheduleBootup(): ScheduledJob? {
        if (secretStore.isEncryptionDegraded()) {
            Log.w(TAG, "WorkManagerScheduler.scheduleBootup: blocked — encryption degraded, credentials in plaintext")
            return null
        }
        if (!preferences.isAutoBackupEnabled) {
            Log.d(TAG, "WorkManagerScheduler.scheduleBootup: autoBackup disabled, cancelling all")
            cancelAll()
            return null
        }

        val request = OneTimeWorkRequest.Builder(BackupWorker::class.java)
            .setConstraints(networkConstraints(BackupType.REGULAR))
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, BACKOFF_INITIAL_SECS, TimeUnit.SECONDS)
            .setInitialDelay(BOOT_BACKUP_DELAY_SECS, TimeUnit.SECONDS)
            .addTag(BackupType.REGULAR.name)
            .build()

        WorkManager.getInstance(context)
            .enqueueUniqueWork(BackupType.REGULAR.name, ExistingWorkPolicy.REPLACE, request)

        Log.d(TAG, "WorkManagerScheduler.scheduleBootup: enqueued bootup REGULAR with " +
                "${BOOT_BACKUP_DELAY_SECS}s delay")
        return ScheduledJob(BackupType.REGULAR.name, "WorkManagerScheduler:bootup @ ${BOOT_BACKUP_DELAY_SECS}s")
    }
"""
W5_NEW = """    /**
     * Keeps the regular backup registered on device boot (CNTR-MODERNIZATION-004 v4, Rule 4).
     * If !isAutoBackupEnabled: cancels all; returns null.
     * Otherwise registers the regular periodic backup exactly as [scheduleRegular] does (the same
     * REGULAR request, UPDATE, the CANCEL_AND_REENQUEUE fallback, the same "Never" rule), with
     * BOOT_BACKUP_DELAY (60s) as the first-run delay of a new registration. UPDATE keeps an
     * existing registration (its id; its schedule once it has run) and does not cancel a running
     * regular backup. It never enqueues a one-time REGULAR work and starts no separate boot
     * backup. "Never" (a non-positive interval) registers nothing, cancels REGULAR and returns
     * null.
     * Source: BackupJobs.java:86-97, both branches: the old-scheduler branch restarted the
     * recurring regular job 60s after boot, the default branch kept the persisted job;
     * BOOT_BACKUP_DELAY = 60 (line 56).
     *
     * U-054 (SE-002): returns null without enqueuing any work when
     * [SecretStore.isEncryptionDegraded] returns true. A degraded device must not enqueue
     * automatic backup work that would fail when credentials cannot be decrypted.
     */
    override fun scheduleBootup(): ScheduledJob? {
        if (secretStore.isEncryptionDegraded()) {
            Log.w(TAG, "WorkManagerScheduler.scheduleBootup: blocked — encryption degraded, credentials in plaintext")
            return null
        }
        if (!preferences.isAutoBackupEnabled) {
            Log.d(TAG, "WorkManagerScheduler.scheduleBootup: autoBackup disabled, cancelling all")
            cancelAll()
            return null
        }
        return registerRegular("scheduleBootup", BOOT_BACKUP_DELAY_SECS)
    }

    /**
     * The one registration path of the regular backup, shared by [scheduleRegular] (no delay) and
     * [scheduleBootup] ([BOOT_BACKUP_DELAY_SECS]); the caller's gates (encryption degraded, auto
     * backup) have run before. A non-positive interval ("Never") registers nothing, cancels
     * REGULAR and returns null (Rule 4a). Otherwise it builds the periodic REGULAR request and
     * enqueues it with UPDATE without waiting for the result: [onRegularUpdateResult] reads the
     * result when it completes, so the caller's thread (the boot receiver's main thread) never
     * blocks.
     */
    private fun registerRegular(caller: String, initialDelaySecs: Long): ScheduledJob? {
        val regularSecs = preferences.regularTimeoutSecs
        if (regularSecs <= 0) {
            Log.d(TAG, "WorkManagerScheduler.$caller: skipped (regular schedule is Never, " +
                    "regularTimeoutSecs=$regularSecs); cancelling REGULAR")
            cancelRegular()
            return null
        }

        val intervalSecs = maxOf(regularSecs.toLong(), PERIODIC_MIN_INTERVAL_SECS)

        val builder = PeriodicWorkRequest.Builder(
            BackupWorker::class.java,
            intervalSecs,
            TimeUnit.SECONDS
        )
            .setConstraints(networkConstraints(BackupType.REGULAR))
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, BACKOFF_INITIAL_SECS, TimeUnit.SECONDS)
            .addTag(BackupType.REGULAR.name)
        if (initialDelaySecs > 0) {
            builder.setInitialDelay(initialDelaySecs, TimeUnit.SECONDS)
        }
        val request = builder.build()

        val result = WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(
                BackupType.REGULAR.name,
                ExistingPeriodicWorkPolicy.UPDATE,
                request
            )
            .result

        Log.d(TAG, "WorkManagerScheduler.$caller: registered REGULAR (UPDATE) with " +
                "interval=${intervalSecs}s, firstRunDelay=${initialDelaySecs}s, " +
                "network=${constraintDescription(BackupType.REGULAR)}")
        result.addListener({ onRegularUpdateResult(caller, result, request) }, Executor { it.run() })
        return ScheduledJob(BackupType.REGULAR.name, "WorkManagerScheduler:REGULAR @ ${intervalSecs}s")
    }

    /**
     * Listener on the result of the REGULAR UPDATE. It runs on the thread that completes the
     * result, or at once when the result is already complete; the result is complete when it
     * runs, so get() does not block. On success it does nothing. On failure (the expected cause:
     * a one-time entry under REGULAR left by an earlier build, whose work type UPDATE may not
     * change) it reads the three gates again. If they still allow the registration, it logs one
     * warning and re-registers the same request with CANCEL_AND_REENQUEUE, which deletes every
     * entry under REGULAR and inserts the periodic one; otherwise it logs that it did not. The result
     * of that second enqueue is only logged ([logFailedReRegistration]), so there is no loop.
     */
    private fun onRegularUpdateResult(caller: String, result: Future<*>, request: PeriodicWorkRequest) {
        val failure = failureOf(result) ?: return
        val degraded = secretStore.isEncryptionDegraded()
        val autoBackup = preferences.isAutoBackupEnabled
        val regularSecs = preferences.regularTimeoutSecs
        if (degraded || !autoBackup || regularSecs <= 0) {
            Log.w(TAG, "WorkManagerScheduler.$caller: UPDATE failed on REGULAR " +
                    "(${failure.javaClass.simpleName}); not re-registered, a gate closed " +
                    "(degraded=$degraded, autoBackup=$autoBackup, regularTimeoutSecs=$regularSecs)")
            return
        }
        Log.w(TAG, "WorkManagerScheduler.$caller: UPDATE failed on REGULAR " +
                "(${failure.javaClass.simpleName}: ${failure.message}); re-registering with CANCEL_AND_REENQUEUE")
        val retry = WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(
                BackupType.REGULAR.name,
                ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE,
                request
            )
            .result
        retry.addListener({ logFailedReRegistration(caller, retry) }, Executor { it.run() })
    }

    /**
     * Listener on the result of the fallback's own enqueue: it only logs. WorkManager 2.9.1 writes no
     * line when that enqueue fails (it only fails the operation), and the regular backup may then be
     * gone until the next boot or settings event. The line names the failure's class, not its text.
     */
    private fun logFailedReRegistration(caller: String, result: Future<*>) {
        val failure = failureOf(result) ?: return
        Log.w(TAG, "WorkManagerScheduler.$caller: re-registration of REGULAR failed " +
                "(${failure.javaClass.simpleName}); the regular backup may not be registered")
    }

    /** The failure of a completed operation result, or null when it succeeded. Never waits. */
    private fun failureOf(result: Future<*>): Throwable? = try {
        result.get()
        null
    } catch (e: ExecutionException) {
        e.cause ?: e
    } catch (e: Exception) {
        e
    }
"""

W6_OLD = """import java.util.concurrent.TimeUnit
import javax.inject.Inject
"""
W6_NEW = """import java.util.concurrent.ExecutionException
import java.util.concurrent.Executor
import java.util.concurrent.Future
import java.util.concurrent.TimeUnit
import javax.inject.Inject
"""

B1_OLD = """ * <strong>Contract: CNTR-MODERNIZATION-004 v2</strong> — all ten operations below,
"""
B1_NEW = """ * <strong>Contract: CNTR-MODERNIZATION-004 v4</strong> — all ten operations below,
"""

B2_OLD = """    /**
     * Schedules a recurring automatic backup.
     * <p>
     * Network constraint per {@code isWifiOnly()}; exponential backoff (30 s initial,
     * 300 s cap); REPLACE/UPDATE on a stable unique name. Returns {@code null} if
     * auto-backup is disabled.
     *
     * @return the enqueued job, or {@code null} if not scheduled
     */
"""
B2_NEW = """    /**
     * Schedules a recurring automatic backup.
     * <p>
     * Network constraint per {@code isWifiOnly()}; exponential backoff (30 s initial,
     * 300 s cap); UPDATE on a stable unique name, re-registered (cancel and re-enqueue) only
     * when that update fails. Interval = {@code getRegularTimeoutSecs()}; a positive value
     * below 15 minutes is raised to 15 minutes. A non-positive value ("Never") registers
     * nothing, cancels an existing regular backup and returns {@code null}
     * (CNTR-MODERNIZATION-004 v4, Rule 4a). Returns {@code null} if auto-backup is disabled.
     *
     * @return the enqueued job, or {@code null} if not scheduled ("Never", auto-backup
     *         disabled, or encryption degraded)
     */
"""

B3_OLD = """     * Schedules a recurring content-URI observer over the SMS provider (and the
     * call-log URI when {@code isCallLogBackupAfterCallEnabled()}).
"""
B3_NEW = """     * Schedules a recurring content-URI observer over the SMS provider (and the
     * call-log URI when call-log backup is enabled and
     * {@code isCallLogBackupAfterCallEnabled()}).
"""

B4_OLD = """    /**
     * Schedules (or cancels) jobs on device boot.
     * <p>
     * If {@code !isAutoBackupEnabled()}: calls {@link #cancelAll()} and returns
     * {@code null}. Otherwise schedules a regular backup with the 60-second boot delay.
     *
     * @return the enqueued job, or {@code null}
     */
"""
B4_NEW = """    /**
     * Keeps the regular backup registered on device boot.
     * <p>
     * If {@code !isAutoBackupEnabled()}: calls {@link #cancelAll()} and returns
     * {@code null}. Otherwise registers the regular recurring backup exactly as
     * {@link #scheduleRegular()} does, with the 60-second boot delay as the first-run delay of
     * a new registration. An existing registration is kept (its schedule once it has run), and
     * a running regular backup is not cancelled. It never schedules a one-off regular backup and
     * starts no separate boot backup. A regular schedule of "Never" (a non-positive interval)
     * registers nothing, cancels an existing regular backup and returns {@code null}
     * (CNTR-MODERNIZATION-004 v4, Rule 4). Legacy source: {@code BackupJobs.java:86-97}, both
     * branches.
     *
     * @return the registered job, or {@code null} ("Never", auto-backup disabled, or
     *         encryption degraded)
     */
"""

EDITS = [
    ("W1", WMS, W1_OLD, W1_NEW), ("W2", WMS, W2_OLD, W2_NEW), ("W3", WMS, W3_OLD, W3_NEW),
    ("W4", WMS, W4_OLD, W4_NEW), ("W5", WMS, W5_OLD, W5_NEW), ("W6", WMS, W6_OLD, W6_NEW),
    ("B1", BS, B1_OLD, B1_NEW), ("B2", BS, B2_OLD, B2_NEW), ("B3", BS, B3_OLD, B3_NEW),
    ("B4", BS, B4_OLD, B4_NEW),
]

M1_NEW = """        val request = OneTimeWorkRequest.Builder(BackupWorker::class.java)
            .setConstraints(networkConstraints(BackupType.REGULAR))
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, BACKOFF_INITIAL_SECS, TimeUnit.SECONDS)
            .setInitialDelay(BOOT_BACKUP_DELAY_SECS, TimeUnit.SECONDS)
            .addTag(BackupType.REGULAR.name)
            .build()

        WorkManager.getInstance(context)
            .enqueueUniqueWork(BackupType.REGULAR.name, ExistingWorkPolicy.REPLACE, request)

        Log.d(TAG, "WorkManagerScheduler.scheduleBootup: enqueued bootup REGULAR with " +
                "${BOOT_BACKUP_DELAY_SECS}s delay")
        return ScheduledJob(BackupType.REGULAR.name, "WorkManagerScheduler:bootup @ ${BOOT_BACKUP_DELAY_SECS}s")
"""
BOOT_CALL = """        return registerRegular("scheduleBootup", BOOT_BACKUP_DELAY_SECS)
"""
NEVER_BLOCK = """        if (regularSecs <= 0) {
            Log.d(TAG, "WorkManagerScheduler.$caller: skipped (regular schedule is Never, " +
                    "regularTimeoutSecs=$regularSecs); cancelling REGULAR")
            cancelRegular()
            return null
        }
"""
MUTATIONS = [
    ("M-1", BOOT_CALL, M1_NEW),
    ("M-2", """        result.addListener({ onRegularUpdateResult(caller, result, request) }, Executor { it.run() })
""", """        // M-2: the failed UPDATE is ignored again (no fallback listener)
"""),
    ("M-3", """                ExistingPeriodicWorkPolicy.UPDATE,
                request
            )
            .result
""", """                if (initialDelaySecs > 0) ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE else ExistingPeriodicWorkPolicy.UPDATE,
                request
            )
            .result
"""),
    ("M-4", NEVER_BLOCK, """        // M-4: no "Never" early return
"""),
    ("M-5", """        if (regularSecs <= 0) {
            Log.d(""", """        if (regularSecs < 0) {
            Log.d("""),
    ("M-6", """            cancelRegular()
            return null
        }

        val intervalSecs""", """            return null
        }

        val intervalSecs"""),
    ("M-7", """        if (degraded || !autoBackup || regularSecs <= 0) {
""", """        if (false) {
"""),
    ("M-8", BOOT_CALL, """        return registerRegular("scheduleBootup", 0L)
"""),
    ("M-9", """        retry.addListener({ logFailedReRegistration(caller, retry) }, Executor { it.run() })
""", """        // M-9: a failed fallback is ignored (its result is not read)
"""),
]


ALLOWED = {
    WMS: [(18, 32), (40, 42), (67, 69), (112, 115), (160, 202), (252, 286)],
    BS: [(36, 36), (58, 68), (70, 72), (83, 92)],
}


def hunks(diff_path):
    with open(diff_path, "rb") as f:
        lines = f.read().decode("utf-8").replace("\r\n", "\n").split("\n")
    bad, count, rel = 0, 0, None
    for line in lines:
        if line.startswith("diff --git "):
            rel = line.split(" b/", 1)[1] if " b/" in line else None
            if rel not in ALLOWED:
                print("OUTSIDE-FILE %s" % rel)
                bad += 1
            continue
        if line.startswith("@@ ") and rel in ALLOWED:
            old = line.split(" ")[1][1:]
            start, n = (old.split(",") + ["1"])[:2]
            start, n = int(start), int(n)
            lo, hi = (start, start + n - 1) if n else (start, start)
            ok = any((r0 <= lo and hi <= r1) if n else (r0 - 1 <= lo <= r1) for r0, r1 in ALLOWED[rel])
            count += 1
            print("%s %s old=%d,%d" % ("ok" if ok else "OUTSIDE", rel.rsplit("/", 1)[1], start, n))
            bad += 0 if ok else 1
            continue
        if rel == BS and line[:1] in "+-" and not line.startswith(("+++", "---")):
            body = line[1:].strip()
            if not (body.startswith("*") or body.startswith("/**")):
                print("NOT-A-COMMENT %s" % line[:100])
                bad += 1
    print("RESULT mode=hunks hunks=%d mismatches=%d" % (count, bad))
    return 0 if bad == 0 and count > 0 else 1


def load(root, rel):
    path = os.path.join(root, rel)
    if not os.path.isfile(path):
        print("missing " + rel)
        sys.exit(2)
    with open(path, "rb") as f:
        text = f.read().decode("utf-8")
    crlf = text.count("\r\n")
    if crlf and crlf != text.count("\n"):
        print("mixed-line-endings " + rel)
        sys.exit(2)
    return text.replace("\r\n", "\n"), crlf > 0


def save(root, rel, text, crlf):
    data = (text.replace("\n", "\r\n") if crlf else text).encode("utf-8")
    with open(os.path.join(root, rel), "wb") as f:
        f.write(data)
    print("wrote %s sha256=%s lines=%d eol=%s" % (rel, hashlib.sha256(data).hexdigest(), text.count("\n"),
                                                  "crlf" if crlf else "lf"))


def check(root, mode):
    files = {}
    bad = 0
    for eid, rel, old, new in EDITS:
        if rel not in files:
            files[rel] = load(root, rel)
        text = files[rel][0]
        if mode == "start":
            n = text.count(old)
            ok = n == 1
            print("%s %s old=%d" % ("ok" if ok else "MISMATCH", eid, n))
        else:
            n_new = text.count(new)
            n_old = 0 if old in new else text.count(old)
            ok = n_new == 1 and n_old == 0
            print("%s %s new=%d old=%d" % ("ok" if ok else "MISMATCH", eid, n_new, n_old))
        bad += 0 if ok else 1
    return files, bad


def main(argv):
    if len(argv) < 3:
        print(__doc__)
        return 2
    root, mode = argv[1], argv[2]
    if mode == "hunks":
        if len(argv) < 4 or not os.path.isfile(argv[3]):
            print("missing diff file")
            return 2
        return hunks(argv[3])
    if mode in ("start", "fixed"):
        _, bad = check(root, mode)
        print("RESULT mode=%s mismatches=%d" % (mode, bad))
        return 0 if bad == 0 else 1
    if mode == "apply":
        files, bad = check(root, "start")
        if bad:
            print("RESULT mode=apply mismatches=%d written=0" % bad)
            return 1
        for eid, rel, old, new in EDITS:
            text, crlf = files[rel]
            files[rel] = (text.replace(old, new, 1), crlf)
        for rel in (WMS, BS):
            save(root, rel, files[rel][0], files[rel][1])
        print("RESULT mode=apply mismatches=0 written=2")
        return 0
    if mode in ("mutants", "mutate"):
        text, crlf = load(root, WMS)
        wanted = argv[3] if mode == "mutate" and len(argv) > 3 else None
        if mode == "mutate" and wanted not in [m[0] for m in MUTATIONS]:
            print("unknown injection id")
            return 2
        bad = 0
        for mid, old, new in MUTATIONS:
            if wanted and mid != wanted:
                continue
            n = text.count(old)
            ok = n == 1
            print("%s %s old=%d" % ("ok" if ok else "MISMATCH", mid, n))
            bad += 0 if ok else 1
            if mode == "mutate" and ok:
                save(root, WMS, text.replace(old, new, 1), crlf)
        print("RESULT mode=%s mismatches=%d" % (mode if not wanted else "mutate " + wanted, bad))
        return 0 if bad == 0 else 1
    print(__doc__)
    return 2


if __name__ == "__main__":
    sys.exit(main(sys.argv))
