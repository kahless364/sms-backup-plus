package com.zegoggles.smssync.mail.transport

import java.io.BufferedInputStream
import java.io.DataInputStream
import java.io.IOException
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicInteger
import kotlin.concurrent.thread

/**
 * BUG-051: a small IMAP server on the loopback address, for the real mail library to talk to. It accepts
 * every login and has every folder; what it answers to an APPEND is scripted, one script for each APPEND in
 * the order of their arrival. Without a script it stores the message and answers [ACCEPTED].
 *
 * A script is a list of steps: a line to send, in which [TAG] stands for the command's tag; a line that
 * begins with "+" also reads the message's text; [CLOSE] closes the connection; [pause] waits (BUG-049).
 * Every SELECT is answered with [selectReply] (U-088).
 *
 * Messages are named by their X-smssync-date header. Everything recorded is recorded before the answer goes
 * out, so a test may read it when the library's call has returned. A connection that stays silent for
 * [SILENCE_MS] is closed, so a client that waits for an answer gets an I/O error instead of waiting on.
 */
internal class ScriptedImapServer : AutoCloseable {
    private val listener = ServerSocket(0, 5, InetAddress.getByName("127.0.0.1"))
    private val sockets = CopyOnWriteArrayList<Socket>()
    private val scripts = ConcurrentLinkedQueue<List<String>>()

    val uri = "imap://PLAIN:user:pass@127.0.0.1:${listener.localPort}"

    /** Each command without its tag, after the number of its connection, for example "1 NOOP". */
    val commands = CopyOnWriteArrayList<String>()
    /** The messages whose text has arrived. */
    val received = CopyOnWriteArrayList<Long>()
    /** The messages the server has answered with a final OK. */
    val stored = CopyOnWriteArrayList<Long>()
    /** BUG-049: the connections accepted so far, and how many of them have ended, from either side. */
    val accepted: Int get() = sockets.size
    val ended = AtomicInteger()
    /** U-088: the messages whose text has arrived, each as its kind and its date, for example "MMS 1700000120". */
    val receivedAs = CopyOnWriteArrayList<String>()
    /** U-088: the messages the server has answered with a final OK, in the same form. */
    val storedAs = CopyOnWriteArrayList<String>()

    /** The final reply to every UID SEARCH, without its tag. */
    @Volatile
    var searchReply = "OK done"

    /** U-088: the final reply to every SELECT, without its tag. */
    @Volatile
    var selectReply = "OK done"

    init {
        thread(isDaemon = true, name = "bug051-imap-accept") {
            try {
                while (true) {
                    val socket = listener.accept()
                    sockets.add(socket)
                    val number = sockets.size
                    thread(isDaemon = true, name = "bug051-imap-$number") { serve(socket, number) }
                }
            } catch (closed: IOException) {
                // close() ends the listener
            }
        }
    }

    /** The script for the next APPEND that has none yet. */
    fun onAppend(vararg steps: String) {
        scripts.add(steps.toList())
    }

    fun commandsNamed(name: String) = commands.filter { it.substringAfter(' ').startsWith(name) }

    override fun close() {
        listener.close()
        sockets.forEach { it.close() }
    }

    private fun serve(socket: Socket, number: Int) = try {
        socket.use {
            it.soTimeout = SILENCE_MS
            Conversation(it, number).run()
        }
    } catch (gone: IOException) {
        // the client has gone, or was silent for too long
    } finally {
        ended.incrementAndGet()
    }

    private inner class Conversation(socket: Socket, private val number: Int) {
        private val input = DataInputStream(BufferedInputStream(socket.getInputStream()))
        private val output = socket.getOutputStream()

        fun run() {
            send("* OK [CAPABILITY IMAP4rev1] ready")
            while (true) {
                val (tag, command) = readLine().split(" ", limit = 2)
                commands.add("$number $command")
                when (command.substringBefore(' ')) {
                    "LIST" -> send("* LIST (\\Noselect) \"/\" \"\"")
                    "SELECT" -> {
                        send("* 0 EXISTS")
                        send("$tag $selectReply")
                        continue
                    }
                    "UID" -> {
                        send("* SEARCH 7")
                        send("$tag $searchReply")
                        continue
                    }
                    "APPEND" -> {
                        if (!append(tag, command)) return
                        continue
                    }
                }
                send("$tag OK done")
            }
        }

        /** False when the script has closed the connection. */
        private fun append(tag: String, command: String): Boolean {
            val size = command.substringAfterLast('{').removeSuffix("}").toInt()
            var message: Long? = null
            var named: String? = null
            for (step in scripts.poll() ?: ACCEPTED) {
                if (step == CLOSE) return false
                if (step.startsWith(PAUSE)) {
                    Thread.sleep(step.removePrefix(PAUSE).toLong())
                    continue
                }
                if (step.startsWith("$TAG OK")) {
                    stored.add(message ?: NO_TEXT)
                    storedAs.add(named ?: "?")
                }
                send(step.replace(TAG, tag))
                if (step.startsWith("+")) {
                    val text = ByteArray(size + 2).also { input.readFully(it) }.toString(Charsets.ISO_8859_1)
                    message = DATE.find(text)?.groupValues?.get(1)?.toLong() ?: NO_TEXT
                    received.add(message)
                    named = (KIND.find(text)?.groupValues?.get(1) ?: "?") + " " + message
                    receivedAs.add(named)
                }
            }
            return true
        }

        private fun send(line: String) {
            output.write((line + "\r\n").toByteArray(Charsets.ISO_8859_1))
            output.flush()
        }

        private fun readLine(): String {
            val line = StringBuilder()
            while (true) {
                val c = input.readByte().toInt().toChar()
                if (c == '\n') return line.toString().removeSuffix("\r")
                line.append(c)
            }
        }
    }

    companion object {
        const val TAG = "<tag>"
        const val GO_AHEAD = "+ go ahead"
        const val CLOSE = "<close>"
        /** BUG-049: a step that waits for [ms] before the next one. */
        fun pause(ms: Long) = "$PAUSE$ms"
        private const val PAUSE = "<pause>"
        val ACCEPTED = listOf(GO_AHEAD, "$TAG OK [APPENDUID 1 7] stored")
        private const val SILENCE_MS = 30_000
        /** A message without the date header, or an OK without a text. */
        private const val NO_TEXT = -1L
        private val DATE = Regex("X-smssync-date: ([0-9]+)")
        private val KIND = Regex("X-smssync-datatype: ([A-Z]+)")
    }
}
