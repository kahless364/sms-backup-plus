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

import kotlinx.coroutines.sync.Mutex

/**
 * U-086 (CNTR-MODERNIZATION-004 v6, Rule 9): the one lock of the process that keeps two backups
 * apart. An object and not an injected dependency, so that every worker uses the same one, however
 * WorkManager or a test has created it.
 *
 * BackupWorker.doWork takes it, once, around the work of an INCOMING, REGULAR, BROADCAST_INTENT or
 * MANUAL run. SKIP and RestoreWorker do not take it. It cannot be taken twice by the same run: the
 * second time would wait for the first for ever.
 *
 * A run that waits is suspended and blocks no thread. Turns come in order of arrival (kotlinx
 * Mutex is fair, and a newcomer cannot overtake one that waits). A run that is cancelled while it
 * waits leaves the line; if it had just been given the turn, the turn goes to the next one. A run
 * that is cancelled during its work keeps the turn until it has really ended. The lock lives in
 * memory only: it ends with the process.
 */
internal object BackupTurn {
    private val mutex = Mutex()

    /**
     * Runs [work] as the only backup of the process and returns its result; the turn is given back
     * however [work] ends. If another backup is busy, [ifBusy] is called first and then this waits.
     * [work] is told whether that was so. [ifBusy] does not suspend, so the caller gets into the line
     * at once; two runs that arrive in the same instant may do so in either order.
     */
    suspend fun <T> take(ifBusy: () -> Unit, work: suspend (waited: Boolean) -> T): T {
        val waited = !mutex.tryLock()
        if (waited) {
            ifBusy()
            mutex.lock()
        }
        try {
            return work(waited)
        } finally {
            mutex.unlock()
        }
    }
}
