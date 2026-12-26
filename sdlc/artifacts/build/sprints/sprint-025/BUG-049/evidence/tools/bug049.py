"""BUG-049: the test side, the fix, the injections and the verdict on a run. From the repository root:
  python -B -I -X utf8 bug049.py state start|tests|fixed    blobs of all files, nothing written
  python -B -I -X utf8 bug049.py tests <plan.md>            F-1 written from the plan, S-1 to S-6 (the scripted server)
  python -B -I -X utf8 bug049.py fix <WORK>                 E-1 to E-21 (E-4 in two places), then the pristine copies
  python -B -I -X utf8 bug049.py inject <WORK> <id>         one fault, only on the fixed files
  python -B -I -X utf8 bug049.py restore <WORK>             the pristine copies back
  python -B -I -X utf8 bug049.py classes <run>              the --tests arguments of a run
  python -B -I -X utf8 bug049.py judge <run> <test-results-dir> <Gradle's log>
  python -B -I -X utf8 bug049.py totals <test-results-dir>  the sums and one line for each class
  python -B -I -X utf8 bug049.py cover <jacoco.xml>         the missed lines of the changed files, with their text
  python -B -I -X utf8 bug049.py newmissed <cover of I0> <cover of the end>
Texts are compared with LF; a file keeps the line ends it has. A blob is what Git would store."""
import glob, hashlib, os, re, sys
import xml.etree.ElementTree as ET

IMAP = 'k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/'
CONN, STORE, NOTICE = IMAP + 'ImapConnection.java', IMAP + 'ImapStore.java', 'k9mail-vendored/NOTICE'
MAIN = 'app/src/main/java/com/zegoggles/smssync/'
ADAPTER, PORT = MAIN + 'mail/transport/K9MailTransport.java', MAIN + 'mail/transport/MailTransport.java'
BW, WC, TURN = MAIN + 'service/BackupWorker.kt', MAIN + 'service/WorkerCancellation.kt', MAIN + 'service/BackupTurn.kt'
TESTS = 'app/src/test/java/com/zegoggles/smssync/mail/transport/'
SERVER, NEW = TESTS + 'ScriptedImapServer.kt', TESTS + 'HungConnectionTest.kt'
HUNG = 'com.zegoggles.smssync.mail.transport.HungConnectionTest'
REFUSED = 'com.zegoggles.smssync.mail.transport.RefusedAppendTest'
WAIT = 'com.zegoggles.smssync.service.BackupsWaitTest'
BLOBS = {
    'start': {CONN: 'cca3f642444a7a219e0a4c41e2cb097ff42a48b6', STORE: 'f20d94a9b9e0dd142dbbe68370c662c75cf4b7b4',
              NOTICE: 'c2cf4a7271ebcc6516c562b2417eee3029900b1b', ADAPTER: '761edcd89de154d5de34f9e77a87ffe05643244c',
              PORT: '5f439147e0ccdd7598a088c75baa41a9dd57b26f', BW: '2d479c4dfea36440e6fa84eff57e4faa7d973400',
              WC: '76b4224989d70c8710c09d61784c713d9eead4c3', TURN: '0e892529f97c43bb685e2ce7cbae4dd2377151d4',
              SERVER: 'e2593edac2d216b06472bd68dd78cc8e06c8df7b', NEW: 'absent'},
    'tests': {SERVER: 'ba850354f2deb38f308c9c8d7528fef418175005', NEW: 'f91e8969d51fa4d1fa02a4610c33a0e367aff8f9'},
    'fixed': {CONN: '30f38e37f1327385835f1805537cd2b50414e865', STORE: 'd2b326c4a42e373ce93edfd77e2a0186044d07d8', NOTICE: '84940f3873423457dea2b5a03baf210424ceae41', ADAPTER: 'b13fe7a7b1ef45779f4906d170fd5152ae03a941', PORT: '6234feb262155bf7e2da61605609058e5457bcae', BW: 'e0f4b4fafd5f44c11405839e43571ca33f04bad2', WC: '0c10fc2105e1b3b431ba0b158c16c1d7ac9bf727'},
}
BLOBS['tests'] = {**BLOBS['start'], **BLOBS['tests']}
BLOBS['fixed'] = {**BLOBS['tests'], **BLOBS['fixed']}
FIXED = BLOBS['fixed']

# ---- the test side: the scripted server gets a pause, and counts its connections ---------------------------
S_EDITS = [
    (SERVER, '''begins with "+" also reads the message's text; [CLOSE] closes the connection.
''', '''begins with "+" also reads the message's text; [CLOSE] closes the connection; [pause] waits (BUG-049).
'''),
    (SERVER, '''import java.util.concurrent.CopyOnWriteArrayList
''', '''import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicInteger
'''),
    (SERVER, '''    val stored = CopyOnWriteArrayList<Long>()
''', '''    val stored = CopyOnWriteArrayList<Long>()
    /** BUG-049: the connections accepted so far, and how many of them have ended, from either side. */
    val accepted: Int get() = sockets.size
    val ended = AtomicInteger()
'''),
    (SERVER, '''    } catch (ended: IOException) {
        // the client has gone, or was silent for too long
    }
''', '''    } catch (gone: IOException) {
        // the client has gone, or was silent for too long
    } finally {
        ended.incrementAndGet()
    }
'''),
    (SERVER, '''                if (step == CLOSE) return false
''', '''                if (step == CLOSE) return false
                if (step.startsWith(PAUSE)) {
                    Thread.sleep(step.removePrefix(PAUSE).toLong())
                    continue
                }
'''),
    (SERVER, '''        const val CLOSE = "<close>"
''', '''        const val CLOSE = "<close>"
        /** BUG-049: a step that waits for [ms] before the next one. */
        fun pause(ms: Long) = "$PAUSE$ms"
        private const val PAUSE = "<pause>"
'''),
]

# ---- the fix ----------------------------------------------------------------------------------------------
HANDLER = '''        if (cause != null) Thread({ closeUnlessTheWorkEnds(transport, workEnded) }, "transport-close").apply { isDaemon = true }.start()
'''
AT_END = '''        workEnded.countDown()
        cancelWatch.complete()
        closeQuietly(transport)
'''
GRACE = '''    if (!workEnded.await(CANCEL_GRACE_MS, TimeUnit.MILLISECONDS)) closeQuietly(transport)
'''
HELPER = '''
/** BUG-049: how long the work of a cancelled run gets to end by itself before its transport is closed. */
internal const val CANCEL_GRACE_MS = 2_000L

/**
 * BUG-049: [work] is what a backup run does with [transport]. The transport is closed when the
 * work has ended, however it ended, and when the job running the caller is cancelled meanwhile
 * (CNTR-MODERNIZATION-007, Rule 7; CNTR-MODERNIZATION-004, Rule 9).
 *
 * At a cancel the work first gets [CANCEL_GRACE_MS] to end by itself: an upload whose reply
 * comes in that time is recorded as before, and the run stops at its next check. Then the
 * transport is closed. That ends a call of [work] that waits in a read or a TLS handshake on
 * one of the transport's connections, or in a write on an unencrypted one: the call fails with
 * a MailException, and the catch that receives it asks [rethrowIfCancelled].
 *
 * The close of an encrypted connection writes a closing alert first. While that cannot be
 * written, the close waits and ends nothing on that connection (Rule 7, known gap 1): while
 * the work is blocked in a write on it, when the run keeps its turn until that write ends by
 * itself; or while its send buffer is full, when a read of the work ends by its own limit of
 * 120 s. What follows then depends on the kind of TLS socket. With the engine kind, as far as
 * it was run, the run ends and gives its turn back, and the closing thread and its socket stay
 * until the operating system gives the connection up: one of each for every such cancel. With
 * a TLS whose second close waits behind the first, the run stays in its own close of the
 * connection and keeps its turn. What the socket over the file descriptor does (Android 7 to
 * 10) is not known.
 *
 * A cancel reaches this on the thread that cancels (for a worker, a thread of WorkManager's),
 * which must not wait. So the grace and the close after a cancel run on a thread of their own.
 * The close at the end runs on the caller's thread. A cancel that comes when the work has ended
 * closes nothing itself. [work] runs in the caller's own coroutine: no scope is opened around
 * it, so [rethrowIfCancelled] inside it asks the run's own job.
 */
internal suspend fun <T> closingTransport(transport: MailTransport, work: suspend () -> T): T {
    val workEnded = CountDownLatch(1)
    val cancelWatch = Job(currentCoroutineContext().job)
    cancelWatch.invokeOnCompletion { cause ->
''' + HANDLER + '''    }
    try {
        return work()
    } finally {
''' + AT_END + '''    }
}

/** On the closing thread: the grace, then the close. Once the work has ended nothing is closed here: its finally does that. */
private fun closeUnlessTheWorkEnds(transport: MailTransport, workEnded: CountDownLatch) {
''' + GRACE + '''}

/** The port's close() does not throw. An implementation that does must not end the app or replace the run's result. */
private fun closeQuietly(transport: MailTransport) {
    runCatching { transport.close() }.onFailure { Log.w(BackupWorker.TAG, "closing the mail transport failed", it) }
}
'''
RETHROW_1 = '''            rethrowIfCancelled(e, TAG, "BackupWorker.fetchAndBackupItems")
'''
RETHROW_2 = '''                    rethrowIfCancelled(ignored, TAG, "BackupWorker.handleAuthError")   // BUG-049, as in fetchAndBackupItems
'''
AGAIN = 'backupCursors(retryCursors, retryConfig, preferences, converter, calendarSyncer, retryItemsToSync)\n'
SECOND = '''                        closingTransport(newTransport) {
                            ''' + AGAIN + '''                        }
'''
ADAPTER_CLOSE = '''    public void close() {
        store.abortConnections();
    }
'''
OPEN_HEAD = '''        // BUG-049 (see NOTICE): an aborted connection is never opened, and it never answers with the unchecked
        // "open() called after close()" below: its caller gets an I/O error, however often it asks.
        failIfAborted();
'''
AFTER_CONNECT = '''            socket = connect();
            failIfAborted();
'''
ABORT_BODY = '''        aborted = true;
        IOUtils.closeQuietly(socket);
'''
LATE = '            if (answerTimeout > 0 && System.nanoTime() - answerDeadline > 0) {\n'
WRITE_1 = '''            out.write(oneByte);
            restartAnswerClock();
'''
WRITE_N = '''            out.write(buffer, offset, length);
            restartAnswerClock();
'''
CONN_NEW = '''    /**
     * BUG-049 (see NOTICE): closes this connection's socket, from any thread, and nothing else. A thread that
     * waits on it in a read or a TLS handshake, or in a write on an unencrypted connection, gets an I/O error
     * and does the rest, as after any other one. The close of an encrypted connection first writes a closing
     * alert. While that cannot be written, this call does not return and ends nothing: while a thread is
     * blocked in a write on the connection, or while its send buffer is full. In the second case a thread
     * that waits in a read is not released either: its read ends by the read limit. A connect in flight is
     * not interrupted: the connection fails as soon as it is connected.
     */
    void abort() {
''' + ABORT_BODY + '''    }

    private void failIfAborted() throws IOException {
        if (aborted) {
            throw new IOException("The connection was closed by the app");
        }
    }

    /**
     * BUG-049 (see NOTICE): how long after the last byte sent a read of the server's answer may still begin, in
     * milliseconds; 0 or below: no limit.
     */
    void setAnswerTimeout(int millis) {
        answerTimeout = millis;
    }

    private void restartAnswerClock() {
        answerDeadline = System.nanoTime() + answerTimeout * 1000000L;
    }

    /**
     * BUG-049 (see NOTICE): no read begins after the time for the server's answer is up. A read that has begun
     * is not cut off.
     */
    private class AnswerInput extends FilterInputStream {
        AnswerInput(InputStream in) {
            super(in);
        }

        @Override
        public int read() throws IOException {
            failIfLate();
            return in.read();
        }

        @Override
        public int read(byte[] buffer, int offset, int length) throws IOException {
            failIfLate();
            return in.read(buffer, offset, length);
        }

        /** By way of the reads above: the stream's own skip would read from the socket without being asked. */
        @Override
        public long skip(long count) throws IOException {
            byte[] buffer = new byte[BUFFER_SIZE];
            long skipped = 0;
            while (skipped < count) {
                int read = read(buffer, 0, (int) Math.min(buffer.length, count - skipped));
                if (read < 0) {
                    break;
                }
                skipped += read;
            }
            return skipped;
        }

        private void failIfLate() throws IOException {
''' + LATE + '''                throw new SocketTimeoutException("No end of the server's answer within " + answerTimeout + " ms");
            }
        }
    }

    /** BUG-049 (see NOTICE): the time for the server's answer begins anew with everything that is sent. */
    private class AnswerClock extends FilterOutputStream {
        AnswerClock(OutputStream out) {
            super(out);
        }

        @Override
        public void write(int oneByte) throws IOException {
''' + WRITE_1 + '''        }

        @Override
        public void write(byte[] buffer, int offset, int length) throws IOException {
''' + WRITE_N + '''        }
    }

'''
HAND_LIMIT = '''        connection.setAnswerTimeout(answerTimeout);
'''
HAND_FLAG = '''        if (aborted) {
            connection.abort();
        }
'''
ABORT_ALL = '''        for (ImapConnection connection : made) {
            try {
                connection.abort();
            } catch (RuntimeException e) {
                Log.w(LOG_TAG, "BUG-049: the close of a connection has thrown; the others are closed all the same", e);
            }
        }
'''
STORE_NEW = '''    ImapConnection createImapConnection() {
        ImapConnection connection =
                new ImapConnection(new StoreImapSettings(), mTrustedSocketFactory, connectivityManager);
''' + HAND_LIMIT + '''        synchronized (madeConnections) {
            madeConnections.add(connection);
        }
''' + HAND_FLAG + '''        return connection;
    }

    /**
     * BUG-049 (see NOTICE): ends this store's use of the network, from any thread. Every connection the store
     * has made is closed, pooled or in use, one after the other, also if the close of one throws; one that is
     * made or connected later fails when it is opened. A thread that waits on one of them in a read or a TLS
     * handshake, or in a write on an unencrypted connection, gets an I/O error. While the closing alert of an
     * encrypted connection cannot be written (a write is blocked on it, or its send buffer is full), this
     * call waits there and ends nothing on that connection (ImapConnection.abort).
     */
    public void abortConnections() {
        aborted = true;
        List<ImapConnection> made;
        synchronized (madeConnections) {
            made = new ArrayList<ImapConnection>(madeConnections);
        }
''' + ABORT_ALL + '''    }

    /** BUG-049 (see NOTICE): for the connections made from now on, in milliseconds; 0 or below: no limit. */
    public void setAnswerTimeout(int millis) {
        answerTimeout = millis;
    }
'''
E_EDITS = [
    # E-1 to E-6: ImapConnection
    (CONN, '''import java.io.BufferedOutputStream;
import java.io.IOException;
''', '''import java.io.BufferedOutputStream;
import java.io.FilterInputStream;
import java.io.FilterOutputStream;
import java.io.IOException;
'''),
    (CONN, '''    private Socket socket;
''', '''    private volatile Socket socket;   // BUG-049 (see NOTICE): abort() reads it from another thread
'''),
    (CONN, '''    private boolean open = false;

''', '''    private boolean open = false;
    // BUG-049 (see NOTICE): set by abort(); and the limit for the server's answer (no read begins after it)
    private volatile boolean aborted = false;
    private int answerTimeout = 0;
    private long answerDeadline;

'''),
    (CONN, '''    public void open() throws IOException, MessagingException {
        if (open) {
''', '''    public void open() throws IOException, MessagingException {
''' + OPEN_HEAD + '''        if (open) {
'''),
    (CONN, '''            socket = connect();
''', AFTER_CONNECT),
    (CONN, '''        inputStream = new PeekableInputStream(new BufferedInputStream(input, BUFFER_SIZE));
        responseParser = new ImapResponseParser(inputStream);
        outputStream = new BufferedOutputStream(output, BUFFER_SIZE);
''', '''        restartAnswerClock();
        inputStream = new PeekableInputStream(new BufferedInputStream(new AnswerInput(input), BUFFER_SIZE));
        responseParser = new ImapResponseParser(inputStream);
        outputStream = new BufferedOutputStream(new AnswerClock(output), BUFFER_SIZE);
'''),
    (CONN, '''    private static class ConnectableAddress implements''', CONN_NEW + '''    private static class ConnectableAddress implements'''),
    # E-7 to E-10: ImapStore
    (STORE, '''import java.util.Collection;
import java.util.EnumSet;
''', '''import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
'''),
    (STORE, '''import java.util.Set;

''', '''import java.util.Set;
import java.util.WeakHashMap;

'''),
    (STORE, '''    private FolderNameCodec folderNameCodec;
''', '''    private FolderNameCodec folderNameCodec;

    /**
     * BUG-049 (see NOTICE): no read of a server's answer begins later than this after the last byte sent to it,
     * in milliseconds. It is no total for a command: a read that has begun is not cut off.
     */
    public static final int ANSWER_TIMEOUT = 300000;

    // BUG-049 (see NOTICE): the connections this store has made and that somebody still holds, pooled or in use
    private final Set<ImapConnection> madeConnections =
            Collections.newSetFromMap(new WeakHashMap<ImapConnection, Boolean>());
    private volatile boolean aborted = false;
    private volatile int answerTimeout = ANSWER_TIMEOUT;
'''),
    (STORE, '''    ImapConnection createImapConnection() {
        return new ImapConnection(new StoreImapSettings(), mTrustedSocketFactory, connectivityManager);
    }
''', STORE_NEW),
    # E-11: NOTICE (IC-1)
    (NOTICE, '''Changes made since then, by SMS Backup+ (behavior changes unless noted):

''', '''Changes made since then, by SMS Backup+ (behavior changes unless noted):

  BUG-049  ImapStore.abortConnections, ImapConnection.abort: added, so that the app
           can close every connection of a store from another thread, pooled or in
           use; none can be opened afterwards, and one whose connect is in flight
           fails as soon as it is connected. A thread that waits on such a
           connection in a read or a TLS handshake, or in a write on an unencrypted
           connection, gets an I/O error. The close of an encrypted connection first
           writes a closing alert: while a write is blocked on the connection, or
           its send buffer is full, the closing call waits and ends nothing on it.
           An aborted connection's open() throws an IOException, never the unchecked
           "open() called after close()". The connection's socket field is volatile
           for it.
           ImapStore.ANSWER_TIMEOUT, ImapStore.setAnswerTimeout, ImapConnection: no
           read of a server's answer begins later than 300 s after the last byte
           sent to it (SocketTimeoutException). A read that has begun is not cut
           off, and every byte sent starts the 300 s anew: it is no total for a
           command. A skip on the stream is done by way of its reads, so that it
           is asked as well. Before, only each single read from the socket had a limit
           (120 s of silence). The IDLE code of ImapFolderPusher, which the app does
           not use, waits longer than that for the server and would be cut off.
'''),
    # E-12, E-13: the adapter and the port
    (ADAPTER, '''    public void closeFolders() {
        store.closeFolders();
    }
''', '''    public void closeFolders() {
        store.closeFolders();
    }

    /**
     * BUG-049: closes every connection of the k-9 store, pooled or in use, from any thread, and lets it open
     * none afterwards. The rule: CNTR-MODERNIZATION-007, Rule 7.
     */
    @Override
''' + ADAPTER_CLOSE),
    (PORT, '''    void closeFolders();
''', '''    void closeFolders();

    /**
     * Ends this transport's use of the network (BUG-049; CNTR-MODERNIZATION-007, Rule 7). May be called from
     * any thread and more than once, and does <strong>not</strong> throw. Every connection the transport has
     * made is closed, pooled or in use, and none is opened afterwards: every later operation that needs the
     * server fails, with a {@link MailException} or, for {@link #importMessageBody}, with its report of a
     * failure. {@link #closeFolders()} may still be called.
     *
     * <p>A call of another thread that waits in a read or in a TLS handshake on one of these connections, or
     * in a write on an unencrypted one, ends in the same way. <strong>The close of an encrypted connection
     * first writes a closing alert. While that cannot be written, this call does not return and ends nothing
     * on that connection:</strong> while a thread is blocked in a write on it, or while its send buffer is
     * full; a read that waits behind a full send buffer then ends by its own limit of 120 s (Rule 7, known
     * gap 1). A connect in flight, a host-name lookup and the adapter's pause after it has created a folder
     * end by themselves first (known gaps 2 to 4). A caller that must not wait calls this from a thread of
     * its own.
     *
     * <p>The worker closes each transport a backup run has used: when the run's work has ended, and when the
     * run is cancelled, after a grace of 2 s in which the work may end by itself. A restore does not close
     * its transport. The default does nothing: for an implementation that makes no connection. One that makes
     * connections must override it.
     */
    default void close() {
    }
'''),
    # E-14 to E-17: the worker's helper
    (WC, '''import android.util.Log
''', '''import android.util.Log
import com.zegoggles.smssync.mail.transport.MailTransport
'''),
    (WC, '''import kotlinx.coroutines.CancellationException
''', '''import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
'''),
    (WC, '''import kotlinx.coroutines.isActive
''', '''import kotlinx.coroutines.isActive
import kotlinx.coroutines.job
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
'''),
    (WC, '''    if (e is CancellationException) throw e
    context.ensureActive()
}
''', '''    if (e is CancellationException) throw e
    context.ensureActive()
}
''' + HELPER),
    # E-18 to E-21: the worker
    (BW, '''        return executeBackup(config, preferences, authPreferences, applicationContext)
''', '''        // BUG-049: the transport is closed when the run's work has ended, and after a short grace when the run is
        // cancelled (closingTransport says which waiting calls that ends; CNTR-MODERNIZATION-007, Rule 7).
        return closingTransport(transport) { executeBackup(config, preferences, authPreferences, applicationContext) }
'''),
    (BW, '''            // U-026: MailException replaces k-9 MessagingException
            Log.w(TAG, "BackupWorker: MailException — retrying", e)
''', '''            // U-026: MailException replaces k-9 MessagingException
            // BUG-049: a cancelled run ends as a cancellation here too; closing its transport causes such an exception.
''' + RETHROW_1 + '''            Log.w(TAG, "BackupWorker: MailException — retrying", e)
'''),
    (BW, '''                        ''' + AGAIN, '''                        // BUG-049: the second transport is closed like the first.
''' + SECOND),
    (BW, '''                    // U-026: MailException replaces MessagingException
                    Log.w(TAG, "BackupWorker: MailException during token refresh", ignored)
''', '''                    // U-026: MailException replaces MessagingException
''' + RETHROW_2 + '''                    Log.w(TAG, "BackupWorker: MailException during token refresh", ignored)
'''),
]

# ---- the injections: id -> [(file, old, new), ...] ---------------------------------------------------------
BACK = '        try {\n            return work(waited)\n        } finally {\n            mutex.unlock()\n        }\n'
UPLOAD = '        val confirmedMaxDate: Long = transport.appendMessages(folder, result)\n'
INJ = {
    'M-1': [(WC, HANDLER, HANDLER.replace('cause != null', 'cause == null'))],
    'M-2': [(WC, AT_END, '        workEnded.countDown()\n        cancelWatch.complete()\n')],
    'M-3': [(BW, RETHROW_1, '')],
    'M-4': [(BW, RETHROW_2, '')],
    'M-5': [(BW, SECOND, '                        ' + AGAIN)],
    'M-6': [(ADAPTER, ADAPTER_CLOSE, '    public void close() {\n    }\n')],
    'M-7': [(STORE, ABORT_ALL, '')],
    'M-8': [(STORE, HAND_FLAG, '')],
    'M-9': [(CONN, OPEN_HEAD, ''), (CONN, AFTER_CONNECT, '            socket = connect();\n')],
    'M-10': [(CONN, ABORT_BODY, '        aborted = true;\n')],
    'M-11': [(CONN, LATE, LATE.replace('answerTimeout > 0', 'answerTimeout < 0'))],
    'M-12': [(CONN, WRITE_1, '            out.write(oneByte);\n'), (CONN, WRITE_N, '            out.write(buffer, offset, length);\n')],
    'M-13': [(STORE, HAND_LIMIT, '')],
    'M-14': [(WC, GRACE, '    closeQuietly(transport)\n')],
    'M-15': [(CONN, OPEN_HEAD, '')],
    'M-16': [(WC, AT_END, '        cancelWatch.complete()\n        closeQuietly(transport)\n')],
    # run again: U-086's M-6 and M-13 (the turn), BUG-051's M-5 (the caller's duty of Rule 6), word for word
    'R-86-6': [(TURN, BACK, '        return work(waited).also { mutex.unlock() }\n')],
    'R-86-13': [(BW, AGAIN, 'BackupTurn.take({}) { ' + AGAIN[:-1] + ' }\n')],
    'R-51-5': [(BW, UPLOAD, '        dataTypePreferences.setMaxSyncedDateAfterAppend(type, result.maxDate, result.mapList)\n' + UPLOAD)],
}
INJECTED = {
    'M-1': 'e38cd20b1693d776f1d8f393a19d273db0838b67', 'M-2': 'd1ecd5abf3780da5b290ac36614670810d8a1c5d', 'M-3': '2f17607e6430eb760933bb980e3f03ae0fadf91c', 'M-4': '73ec189e1a4dea90cb36d66ee69095ba8310143e',
    'M-5': '34b4d7b03086aceaa899e6f0d66a78b29819941f', 'M-6': '9047f5831f4406ac0da39a4340b2c63fc8e44066', 'M-7': 'd68d8384ccffb7374c99319b7b6d173b1c0a65d0', 'M-8': 'c8041c8ad5af67acc0fa4971cf7f22e94893301e',
    'M-9': 'ce2c28582a4d1403d9353228e7827e4356988885', 'M-10': '6860008186dfa313bdf86a97e5b9eeb5560f4b60', 'M-11': '793e86648e1af38a4ce82d37cc33b4adc7c49e76', 'M-12': '57deb3f05b63d9fcfd5d306a5a087a824306300d',
    'M-13': '228528ee79e61dbb3a19b6b609cecc29e624eefa', 'M-14': '005150228f59b3255bb7338392a7030944e070bf', 'M-15': '4b07c75d5e7b9ba6843b7e5a17053cff8a6fed62', 'M-16': '382802c26dbacf3d6ba9adef34f5b9197e8611fa',
    'R-86-6': 'ab5bc6de20824dd15f08524a46e7dad5991c664b', 'R-86-13': 'b0bf5d9e5952312ba8db28c0488a2d7cc11470cf', 'R-51-5': 'c09049c07ca5cd3b047c40f5c07987fc59394408',
}

# ---- the tests, and what each run must show ----------------------------------------------------------------
CANCEL = 'cancelledWhileItWaitsForTheServer_endsCancelled_andTheNextBackupIsServed'
IN_TIME = 'cancelledDuringAnUploadTheServerConfirmsInTime_theMessageCounts_andIsNotUploadedAgain'
SECOND_TRY = 'cancelledInTheSecondAttemptAfterARefusedLogin_theSecondTransportIsClosedToo'
SECOND_FAILS = 'secondAttemptFailsWhileTheRunIsNotCancelled_keepsItsMapping_andItsTransportIsClosedOnTheRunsThread'
END, END_REFUSED = 'afterABackup_noConnectionOfTheRunIsLeftOpen', 'afterARefusedBackup_noConnectionOfTheRunIsLeftOpen'
CLOSED = 'closedTransport_makesNoNewConnection_andItsCallsFailAtOnce'
AFTER_CLOSE = 'afterClose_everyLaterOperationFailsWithAMailException_alsoOnAFolderThatWasOpen'
TRICKLE = 'serverThatNeverEndsItsAnswer_theUploadFailsAtTheLimit_andTheNextBackupTakesTheSms'
SLOW = 'answerThatComesInTime_isNotCutOff_thoughTheUploadTakesLongerThanTheLimit'
CASES = {
    HUNG: {CANCEL, IN_TIME, SECOND_TRY, SECOND_FAILS, END, END_REFUSED, CLOSED, AFTER_CLOSE, TRICKLE, SLOW},
    REFUSED: 15,   # the other classes: the number of their tests
    WAIT: 30,
}
STILL = ('end of the cancelled backup', 'still runs')
OPEN = ('connections of the run after its end', '2 of 3 still open')
OWN_LIMIT = ('what ended the upload of the second transport', "the fixture's own limit")
NOT_CLOSED = ('checkSettings() after close()', 'returned normally')
STILL_UPLOADS = ('the first upload after close()', 'returned normally')
NO_LIMIT = ('why the upload ended', 'the connection ended first')
AFTER_REFRESH = ('end of the backup that was cancelled in its second attempt', 'failure(auth_error_after_refresh)')
NEVER_CLOSED = ('closes of the second transport', 'closed 0 time(s)')
# run -> class -> the tests that must fail, each with the texts its failure must hold ('' = any); every other test must pass
WANT = {
    'RED': {HUNG: {CANCEL: STILL, SECOND_TRY: AFTER_REFRESH, SECOND_FAILS: NEVER_CLOSED, END: OPEN, END_REFUSED: OPEN, CLOSED: NOT_CLOSED,
                   AFTER_CLOSE: STILL_UPLOADS, TRICKLE: NO_LIMIT}},
    'FIXED': {HUNG: {}},
    'M-1': {HUNG: {CANCEL: STILL, SECOND_TRY: OWN_LIMIT}},
    'M-2': {HUNG: {END: OPEN, END_REFUSED: OPEN, SECOND_FAILS: NEVER_CLOSED}},
    'M-3': {HUNG: {CANCEL: ('end of the cancelled backup', 'retry')}},
    'M-4': {HUNG: {SECOND_TRY: AFTER_REFRESH}},
    'M-5': {HUNG: {SECOND_TRY: OWN_LIMIT, SECOND_FAILS: NEVER_CLOSED}},
    'M-6': {HUNG: {CANCEL: STILL, END: OPEN, END_REFUSED: OPEN, CLOSED: NOT_CLOSED, AFTER_CLOSE: STILL_UPLOADS}},
    'M-7': {HUNG: {CANCEL: STILL, END: OPEN, END_REFUSED: OPEN, AFTER_CLOSE: STILL_UPLOADS}},
    'M-8': {HUNG: {CLOSED: NOT_CLOSED, AFTER_CLOSE: STILL_UPLOADS}},
    'M-9': {HUNG: {CLOSED: NOT_CLOSED, AFTER_CLOSE: STILL_UPLOADS}},
    'M-10': {HUNG: {CANCEL: STILL, END: OPEN, END_REFUSED: OPEN}},
    'M-11': {HUNG: {TRICKLE: NO_LIMIT}},
    'M-12': {HUNG: {SLOW: ('the backup against the slow server', 'retry; watermark none; 0 recorded')}},
    'M-13': {HUNG: {TRICKLE: NO_LIMIT}},
    'M-14': {HUNG: {IN_TIME: ('what the backup left that was cancelled during its upload', 'watermark none; 0 recorded')}},
    'M-15': {HUNG: {AFTER_CLOSE: ('the second upload after close()', 'IllegalStateException'),
                    CLOSED: ('connections the server has accepted since the close', '1 new')}},
    'M-16': {HUNG: {IN_TIME: ('closes after a work that ended inside the grace', '1 by the closing thread')}},
    'R-86-6': {WAIT: {'turnIsGivenBack_afterSuccess_nothing_retry_failure': '', 'turnIsGivenBack_afterACancelDuringAnUpload': '',
                      'cancelledInsideAnUpload_theReplacementWaitsUntilItHasReturned': ''},
               HUNG: {CANCEL: ('end of the next backup', 'no result'), IN_TIME: ('end of the backup after the cancelled upload', 'no result'),
                      SECOND_TRY: ('the turn was still taken after the test',)}},
    'R-86-13': {WAIT: {'refusedLogin_theRunDoesNotWaitForItself_andGivesTheTurnBack': '', 'refusedLogin_theSecondAttemptIsInsideTheTurn': ''},
                HUNG: {SECOND_TRY: ('fixture: the upload of the second transport was not reached',),
                       SECOND_FAILS: ('end of the backup whose second attempt failed', 'no result')}},
    'R-51-5': {REFUSED: {'refusedSms_leavesNoTrace_andTheNextBackupTakesIt': '', 'secondOfThreeSmsRefused_theFirstCounts_theOthersWaitForTheNextBackup': '',
                         'searchRefusedAfterTheOk_theUploadFails_andIsRepeated': '', 'malformedReply_failsTheBackupAtOnce_andLeavesNoTrace': ''},
               HUNG: {CANCEL: ('what the cancelled backup left', 'watermark D+0; 1 recorded'),
                      END_REFUSED: ('the refused backup', 'retry; watermark D+0; 1 recorded'),
                      TRICKLE: ('the backup against the server that never ends its answer', 'retry; watermark D+0; 1 recorded')}},
}
# the files whose missed lines 'cover' lists: (package in the report, source folder)
COVERED = [('com/zegoggles/smssync/service', BW), ('com/zegoggles/smssync/service', WC),
           ('com/zegoggles/smssync/mail/transport', ADAPTER), ('com/zegoggles/smssync/mail/transport', PORT),
           ('com/zegoggles/smssync/mail/transport', SERVER)]


def read(path):
    with open(path, 'rb') as f:
        return f.read()


def write(path, data):
    with open(path, 'wb') as f:
        f.write(data)


def blob(data):
    data = data.replace(b'\r\n', b'\n')
    return hashlib.sha1(b'blob %d\0' % len(data) + data).hexdigest()


def must(wanted):
    bad = 0
    for path, want in wanted.items():
        found = blob(read(path)) if os.path.exists(path) else 'absent'
        bad += found != want
        print('ok ' if found == want else 'BAD', found, path if path.startswith(('app/', 'k9mail-vendored/')) else os.path.basename(path))
    if bad:
        sys.exit(1)


def swap(edits):
    """All old texts are looked for before anything is written."""
    texts, crlf = {}, {}
    for path, old, new in edits:
        if path not in texts:
            data = read(path)
            crlf[path] = b'\r\n' in data
            texts[path] = data.decode('utf-8').replace('\r\n', '\n')
        if texts[path].count(old) != 1:
            sys.exit(f'BAD old text found {texts[path].count(old)} times in {path}, nothing written:\n{old}')
        texts[path] = texts[path].replace(old, new)
    for path, text in texts.items():
        write(path, (text.replace('\n', '\r\n') if crlf[path] else text).encode('utf-8'))


def judge(run, results, log):
    bad, cases, expected = 0, 0, 0
    for cls, want in WANT[run].items():
        files = glob.glob(os.path.join(results, f'TEST-{cls}.xml'))
        suite = ET.parse(files[0]).getroot() if files else ET.Element('none')
        seen = set()
        for case in suite.iter('testcase'):
            name = case.get('name')
            seen.add(name)
            fault = case.find('failure') if case.find('failure') is not None else case.find('error')
            text = '' if fault is None else ((fault.get('message') or '') + '\n' + (fault.text or '')).split('\n\tat ')[0]
            texts = want.get(name)
            texts = (texts,) if isinstance(texts, str) else texts
            good = (fault is None and case.find('skipped') is None) if texts is None else fault is not None and all(t in text for t in texts)
            bad += not good
            print('ok ' if good else 'BAD', 'passed' if fault is None else 'failed', case.get('time') + ' s', name)
            if fault is not None:
                print('      ' + '\n      '.join(text.strip().splitlines()[:6]))
        known = CASES[cls]
        if (seen != known) if isinstance(known, set) else (len(seen) != known) or not set(want) <= seen:
            bad += 1
            print(f'BAD cases of {cls}: {len(seen)} seen;', sorted(seen ^ known) if isinstance(known, set) else f'{known} expected, or an expected one is missing')
        cases, expected = cases + len(seen), expected + len(want)
        print(f"class {cls.split('.')[-1]} time {suite.get('time')} s")
    end = [x for x in read(log).decode('utf-8', 'replace').splitlines() if x.startswith('exit=')]
    if len(end) != 1 or (end[0] == 'exit=0') != (expected == 0):
        bad += 1
        print('BAD Gradle ended with', end or 'no exit line')
    print(f'RESULT run={run} cases={cases} expected-failures={expected}', 'matches' if not bad else 'DOES NOT MATCH')
    sys.exit(1 if bad else 0)


def totals(results):
    sums, lines = [0, 0, 0, 0], []
    for path in sorted(glob.glob(os.path.join(results, 'TEST-*.xml'))):
        suite = ET.parse(path).getroot()
        counts = [int(suite.get(k, 0)) for k in ('tests', 'failures', 'errors', 'skipped')]
        sums = [a + b for a, b in zip(sums, counts)]
        lines.append(f"  {suite.get('name')} tests={counts[0]} failures={counts[1]} errors={counts[2]} skipped={counts[3]} {suite.get('time')} s")
    print(f'files={len(lines)} tests={sums[0]} failures={sums[1]} errors={sums[2]} skipped={sums[3]}', *lines, sep='\n')
    sys.exit(0 if lines else 1)


def cover(report):
    """For each changed file: its lines in the report, and each missed line with its text (not its number, which moves)."""
    packages = {p.get('name'): p for p in ET.parse(report).getroot().iter('package')}
    for package, path in COVERED:
        name = os.path.basename(path)
        source = [s for s in packages[package].iter('sourcefile') if s.get('name') == name] if package in packages else []
        if not source:
            print(f'FILE {name} not in the report')
            continue
        text = read(path).decode('utf-8').replace('\r\n', '\n').split('\n')
        lines = list(source[0].iter('line'))
        missed = [text[int(x.get('nr')) - 1].strip() for x in lines if x.get('ci') == '0']
        print(f'FILE {name} lines={len(lines)} missed={len(missed)}')
        for m in missed:
            print(f'MISSED {name} | {m}')


def newmissed(before, after):
    def missed(path):
        found = {}
        for line in read(path).decode('utf-8').replace('\r\n', '\n').split('\n'):
            if line.startswith('MISSED '):
                found[line] = found.get(line, 0) + 1
        return found
    old, new = missed(before), missed(after)
    more = [(line, n - old.get(line, 0)) for line, n in sorted(new.items()) if n > old.get(line, 0)]
    for line, n in more:
        print(f'NEW x{n} {line}')
    print('RESULT newmissed', 'none' if not more else f'{len(more)} texts: NOT OK')
    sys.exit(1 if more else 0)


def main():
    cmd = sys.argv[1]
    if cmd == 'judge':
        judge(sys.argv[2], sys.argv[3], sys.argv[4])
    elif cmd == 'totals':
        totals(sys.argv[2])
    elif cmd == 'cover':
        cover(sys.argv[2])
    elif cmd == 'newmissed':
        newmissed(sys.argv[2], sys.argv[3])
    elif cmd == 'classes':
        print(' '.join('--tests ' + cls for cls in WANT[sys.argv[2]]))
    elif cmd == 'state':
        must(BLOBS[sys.argv[2]])
    elif cmd == 'tests':
        must(BLOBS['start'])
        plan = read(sys.argv[2]).decode('utf-8').replace('\r\n', '\n')
        found = re.search(r'^#### F-1 .*?^\x60{3}kotlin\n(.*?)^\x60{3}$', plan, re.S | re.M)
        write(NEW, found.group(1).encode('utf-8'))
        swap(S_EDITS)
        must(BLOBS['tests'])
    else:
        copies = {path: os.path.join(sys.argv[2], 'fixed-' + os.path.basename(path)) for path in FIXED if path != NEW}
        saved = {copies[path]: FIXED[path] for path in copies}
        if cmd == 'fix':
            must(BLOBS['tests'])
            swap(E_EDITS)
            must(FIXED)
            for path, copy in copies.items():
                write(copy, read(path))
            must(saved)
        elif cmd == 'inject':
            must(FIXED)
            must(saved)
            faults = INJ[sys.argv[3]]
            swap(faults)
            must({**FIXED, faults[0][0]: INJECTED[sys.argv[3]]})
            print('APPLIED', sys.argv[3])
        elif cmd == 'restore':
            must(saved)
            for path, copy in copies.items():
                if read(path) != read(copy):
                    write(path, read(copy))
            must(FIXED)
            print('RESTORED')
        else:
            sys.exit('unknown command')


main()
