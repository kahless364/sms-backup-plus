"""U-086 tool. From the repository root, always: python -I -X utf8 u086.py <command> ...
  apply <plan.md> 0|1|2        part 0: the test files F-2 to F-4 and E-13 to E-18; part 1: F-1 and E-1 to E-4;
                               part 2: E-5 to E-12. All or none; a part only on the state before it
  renew <plan.md>              Amendment A2: write F-2, F-3 and F-4 of the plan over their A1 forms; all or none
  text <plan.md> start|red|part1|a1|fixed   blobs, and every old text (before) or new text (after) exactly once;
                               a1: the end of sessions 1 and 2, that is "fixed" with the A1 forms of F-2 to F-4
  inject <id>                  apply one injection and compare the blobs; refuses unless the files are the fixed ones
  expect <id>                  print the expected failing set
  classes <run>                print the --tests arguments of RED or of an injection run
  check <run> <results>        failing set and reasons of RED, PART1, SUITE or an injection; every other class that ran
                               must have no failure; PART1 and SUITE: also the totals of the whole suite
  next                         counts of the mutation log, and the next run without the verdict "detected" (a re-run of A2 as "<id> a2")
Exit 0 only when everything matches. Files keep their line endings. A failure is judged by the test's name and the
message, never by the exception's class. SURVIVED: the run is sound, but a test that should have failed passed;
DOES NOT MATCH: anything else, so the run shows nothing."""
import hashlib, os, re, sys
import xml.etree.ElementTree as ET

S, T = 'app/src/main/java/com/zegoggles/smssync/', 'app/src/test/java/com/zegoggles/smssync/'
P = 'com.zegoggles.smssync.'
MUTATIONS = 'sdlc/artifacts/build/sprints/sprint-025/U-086/evidence/mutation-log.md'
BW, TURN, RW = S + 'service/BackupWorker.kt', S + 'service/BackupTurn.kt', S + 'service/RestoreWorker.kt'
STATE_, ROW = S + 'service/state/State.java', S + 'activity/StatusPreference.java'
FE, PR = S + 'service/BackupItemsFetcher.java', S + 'preferences/DataTypePreferences.java'
FILES = {  # name in the edits -> (path, part, blob at the start, blob after its part)
    'OverlapT': (T + 'service/LateVisibleSmsOverlapAndGuardsTest.kt', 0, 'f8daee05a6c810675079bd6b21ce031eea6d758d', '1ccf5ed053ad423137c37b0ec79db1b85028e417'),
    'FaultsT': (T + 'service/SmsProviderFaultsTest.kt', 0, '26b6707e2655d20225a06d69d5a4e0165f3804ce', '279b0258ca455247bfe0f142a60abb6d34aa7749'),
    'RecordT': (T + 'service/SmsRecordOverlapTest.kt', 0, '9e40da701107f74b67330b289f2b4c557b7a35dc', '0441b8f47735d0323819d5504be2720f80e2e7dc'),
    'BW': (BW, 1, '30479589add1695a439adfcf3de5407beefe9b6f', 'd01ac664b88b0eee86022141b7987d602d714a28'),
    'Enum': (S + 'service/state/SmsSyncState.java', 2, '0c9a5d7c6a2c3c09c224932026e0b252b3101d0f', 'cdcfc087b4eb1311e1e58633e50da096ff63ea08'),
    'State': (STATE_, 2, '8b6c57c1990996d0204f88c035e41457f4604df9', 'cd0668da3d335d32b9b221999165bf310540f836'),
    'VM': (S + 'activity/MainViewModel.kt', 2, 'a574059c1b399f4c100e0489822bb078a3cfd47e', '73d7ecba4fe976b250bdef001080525dc40fabd9'),
    'Row': (ROW, 2, 'e2ab698e5ed5fde4481a961a639de1ceac013b29', 'c3e0693c7f9bd8bc6450eb89ca8763f6efe91850'),
    'Strings': ('app/src/main/res/values/strings.xml', 2, '47781ae9b442a8015eeb33277f135559e62e1f4c', 'a480bb22d8613ac328d5b4e75b36e02ae243d752'),
    'Readme': ('README.md', 2, 'e8204ff7c109ce7d374112a80ff542e04832de9a', '8e1e2e1c3693995b63ba24781968c667c9a51917'),
}
NEW = {  # new file -> (part, blob)
    TURN: (1, '0e892529f97c43bb685e2ce7cbae4dd2377151d4'),
    T + 'service/BackupTurnFixtures.kt': (0, 'b46ffae48715df1666ee3fa08cd7a73bafe5aa18'),
    T + 'service/BackupsWaitTest.kt': (0, 'f1c0d1a6ab2476a8d0b3b3e675c404b525f48ea8'),
    T + 'activity/WaitingBackupScreenTest.kt': (0, '9e1f99000ecbdbdae18ee3b42af4bb1b4c8ba30c'),
}
A1 = {  # the forms of F-2 to F-4 that sessions 1 and 2 ran with
    T + 'service/BackupTurnFixtures.kt': 'd3217d9941bb28a656105646127ffab8c72265b8',
    T + 'service/BackupsWaitTest.kt': '97603d061c7026ac12f192b5e0a2ccf00dff2f63',
    T + 'activity/WaitingBackupScreenTest.kt': '23b5cf2760747a9dc6d997c79ecef65e33adc7c1',
}
KEPT = {  # not edited by this story: what it relies on, and what an injection changes
    RW: 'f5b9c5e5c2a7f12dc30c51dba15560a86c653d09', FE: 'a48a5138f3e26e44398e86c53e6480af7fbf8372',
    PR: '4c62b6bca1bfde464480518b0ce38ad82790df3c',
    T + 'service/LateVisibleSmsFixtures.kt': 'e00ce4bb75d20e9b36d0c8c0b8abc03e668b91b0',
    T + 'service/RetryCapFixtures.kt': 'd4650cb79c309de49f1077a4ae1dd150ad376e84',
    T + 'service/WorkerLogs.kt': 'cfe7f9334f148ae34557ab8b8ca6b14c562fc836',
    T + 'service/SmsProviderFaults.kt': '81bc44588cce30dc3fe4b0ac58f65f65324d132c',
    T + 'service/SmsBinaryColumnFixtures.kt': 'a9c0c6285883d30a8ae4c8f24753bf7dea496225',
}
EDITS = [f'E-{i}' for i in range(1, 19)]
STATE = {'start': -1, 'red': 0, 'part1': 1, 'a1': 2, 'fixed': 2}

BRANCH = '            if (backupType == BackupType.SKIP) {\n                backUp(backupType)\n'
TAKE = '                BackupTurn.take(ifBusy = { announceWait(backupType) }) { waited -> backUpAtItsTurn(backupType, waited) }\n'
OPEN = '        return try {\n            if (backupType == BackupType.SKIP) {\n'
UPLOAD = 'backupCursors(cursors, config, preferences, converter, calendarSyncer, itemsToSync)\n'
AGAIN = 'backupCursors(retryCursors, retryConfig, preferences, converter, calendarSyncer, retryItemsToSync)\n'
LOCK, TRY = '            mutex.lock()\n', '        val waited = !mutex.tryLock()\n'
BACK = '        try {\n            return work(waited)\n        } finally {\n            mutex.unlock()\n        }\n'
LATER = '        if (waited && endsBecauseAutoBackupIsOff(backupType)) return Result.success()\n'
FIRST = '        if (endsBecauseAutoBackupIsOff(backupType)) return Result.success()\n\n        val runAttempt'
PUBLISH = '        if (backupType == BackupType.MANUAL) setProgressAsync(workDataOf(PROGRESS_KEY_STATE to STATE_WAITING))\n'
ANNOUNCE = '    private fun announceWait(backupType: BackupType) {\n'
RULE = '        if (!automatic || preferences.isAutoBackupEnabled) return false\n'
CAST = '            @Suppress("UNCHECKED_CAST") return androidx.work.ListenableWorker.Result.%s() as T\n'
RESTORE = '            executeRestore(config, preferences, converter, tokenRefresher, ctx, authPreferences)\n'
STOPLABEL = '                restoreButton.setEnabled(false);\n                backupButton.setText(R.string.ui_sync_button_label_syncing);\n                break;\n            case BACKUP:\n'
OUTSIDE = '''    /** Injection M-7: the wait stands outside the try. */
    private suspend fun caught(work: suspend () -> Result): Result = try {
        work()
    } catch (e: MailException) {
        retryOrGiveUp(TAG, "BackupWorker")
    } catch (e: Exception) {
        rethrowIfCancelled(e, TAG, "BackupWorker", logCancel = true)
        Log.e(TAG, "BackupWorker: unrecoverable error", e)
        Result.failure(workDataOf(KEY_FAILURE_REASON to (e.message ?: "unknown")))
    }

'''
ENTRIES = '            final Set<String> record = run.entries();\n'
TELL = '        for (SmsSelection selection : SMS_SELECTIONS) {\n            selection.entries.addAll(record);\n        }\n'
PRUNE = '        SmsBackupWindow.prune(record, watermark);\n'
# id -> [(file, old, new), ...] in the order of the runs. M-1 to M-15 are the story's, M-16 to M-25 this plan's;
# M-F6 is U-082's and the M-G are U-084's: those the rewritten tests detect, word for word.
INJ = {
    'M-1': [(BW, BRANCH, BRANCH.replace('backupType == BackupType.SKIP', 'true'))],
    'M-3': [(TURN, TRY, '        val mutex = Mutex()\n' + TRY)],
    'M-2': [(BW, BRANCH, BRANCH.replace('backupType == BackupType.SKIP', 'true')),
            (BW, UPLOAD, 'BackupTurn.take({ announceWait(config.backupType) }) { ' + UPLOAD[:-1] + ' }\n')],
    'M-6': [(TURN, BACK, '        return work(waited).also { mutex.unlock() }\n')],
    'M-13': [(BW, AGAIN, 'BackupTurn.take({}) { ' + AGAIN[:-1] + ' }\n')],
    'M-7': [(BW, OPEN, '        if (backupType != BackupType.SKIP) return BackupTurn.take({ announceWait(backupType) }) { waited -> caught { backUpAtItsTurn(backupType, waited) } }\n' + OPEN),
            (BW, '    /** Rule 4b: true, with one line', OUTSIDE + '    /** Rule 4b: true, with one line')],
    'M-8': [(BW, LATER, '')],
    'M-9': [(BW, LATER, LATER.replace('endsBecauseAutoBackupIsOff(backupType)', '!preferences.isAutoBackupEnabled')
             .replace('return Result.success()', '{\n            Log.i(TAG, "BackupWorker: skipped, auto backup is off (type=$backupType)")\n            return Result.success()\n        }'))],
    'M-10': [(BW, PUBLISH, '')],
    'M-11': [(BW, OPEN, '        setProgressAsync(workDataOf(PROGRESS_KEY_STATE to STATE_WAITING))\n' + OPEN)],
    'M-12': [(RW, RESTORE, '            BackupTurn.take({}) { ' + RESTORE.strip() + ' }\n')],
    'M-15': [(BW, BRANCH, BRANCH.replace('backupType == BackupType.SKIP', 'false'))],
    'M-14': [(BW, TAKE, '                var before = false\n                if (backupType != BackupType.MANUAL) BackupTurn.take({ announceWait(backupType) }) { before = it }\n'
              + TAKE.replace('waited)', 'waited || before)').replace('ifBusy = { announceWait(backupType) }', 'ifBusy = { if (!before) announceWait(backupType) }'))],
    'M-4': [(TURN, LOCK, CAST % 'success')],
    'M-5': [(TURN, LOCK, CAST % 'retry')],
    'M-16': [(BW, '(waited || runAttemptCount > 0)', 'waited')],
    'M-17': [(TURN, 'ifBusy: () -> Unit', 'ifBusy: suspend () -> Unit'), (BW, ANNOUNCE, ANNOUNCE.replace('private fun', 'private suspend fun')),
             (BW, PUBLISH, PUBLISH.replace('setProgressAsync', 'setProgress'))],
    'M-18': [(BW, FIRST, '        val runAttempt')],
    'M-19': [(BW, RULE, '        val seconds = if (backupType == BackupType.INCOMING) preferences.incomingTimeoutSecs else preferences.regularTimeoutSecs\n'
              '        if (!automatic || preferences.isAutoBackupEnabled && seconds > 0) return false\n')],
    'M-20': [(ROW, STOPLABEL, '                break;\n            case BACKUP:\n')],
    'M-21': [(STATE_, '            SmsSyncState.UPDATING_THREADS,\n            SmsSyncState.WAITING_BACKUP).contains(state);\n',
              '            SmsSyncState.UPDATING_THREADS).contains(state);\n')],
    'M-22': [(BW, ANNOUNCE, '''    private var offSeen = false
    private val watcher = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> if (!preferences.isAutoBackupEnabled) offSeen = true }

''' + ANNOUNCE + '        androidx.preference.PreferenceManager.getDefaultSharedPreferences(applicationContext).registerOnSharedPreferenceChangeListener(watcher)\n'),
             (BW, LATER, LATER + '        if (waited && offSeen && (backupType == BackupType.INCOMING || backupType == BackupType.REGULAR)) return Result.success()\n')],
    'M-23': [(TURN, 'ifBusy: () -> Unit, work', 'ifBusy: () -> Unit, endsAtItsTurn: () -> T? = { null }, work'),
             (TURN, LOCK, LOCK + '            endsAtItsTurn()?.let { return it }\n'),
             (BW, LATER, ''),
             (BW, TAKE, TAKE.replace(') { waited', ', endsAtItsTurn = { if (endsBecauseAutoBackupIsOff(backupType)) Result.success() else null }) { waited'))],
    'M-24': [(ROW, '            case WAITING_BACKUP:\n            case BACKUP:\n', '            case BACKUP:\n')],
    'M-25': [(TURN, '            mutex.unlock()\n', '            if (!waited) mutex.unlock()\n')],
    'M-F6': [(PR, 'return !hasSmsBackupRecordMarker() && seedSmsBackupRecord(entries);', 'return seedSmsBackupRecord(entries);')],
    'M-G11': [(FE, 'SmsBackupWindow.countAbove(run.entries(), watermark) > 0', 'SmsBackupWindow.countAbove(before, watermark) > 0')],
    'M-G12': [(PR, TELL + PRUNE, PRUNE + TELL)],
    'M-G14': [(PR, '                SMS_SELECTIONS.remove(this);\n', '                SMS_SELECTIONS.clear();\n')],
    'M-G3': [(FE, ENTRIES, '            final Set<String> record = preferences.getSmsBackupRecord();\n')],
    'M-G4': [(FE, ENTRIES, '            final Set<String> record = before;\n')],
    'M-G7': [(FE, 'queryBuilder.getQueryForSMS(group, watermark, recordedAbove ? -1 : remaining)',
              'queryBuilder.getQueryForSMS(group, watermark, max > 0 ? remaining + SmsBackupWindow.countAbove(before, watermark) : max)')],
}
RERUN_A2 = ('M-6', 'M-13')   # run again with the A2 forms of the tests
INJ_BLOBS = {
    'M-1': ('54fcf6def5ff',), 'M-3': ('d2188cc2a7f1',), 'M-2': ('b8d26e463ea5',), 'M-6': ('ab5bc6de2082',), 'M-13': ('a68f44bad0a7',),
    'M-7': ('fdda9065067a',), 'M-8': ('a02f0bbc6396',), 'M-9': ('7af1ba986948',), 'M-10': ('bbc35207a426',), 'M-11': ('a4367aacc5ca',),
    'M-12': ('2a840ade65de',), 'M-15': ('03f34ee58b52',), 'M-14': ('d806618a5219',), 'M-4': ('17fa63dda4f4',), 'M-5': ('6b382eacbfff',),
    'M-16': ('ebf7941a8011',), 'M-17': ('5c66476e1ebf', '14e8a11804b8'), 'M-18': ('25da8cbb05d6',), 'M-19': ('e36a11bde85d',),
    'M-20': ('5d6cc5db3d52',), 'M-21': ('8b6c57c19909',), 'M-22': ('4b2b7f893928',), 'M-23': ('7ef11c723c93', 'c2e78f8bbeed'),
    'M-24': ('0d701f1f4533',), 'M-25': ('08bd480771e8',), 'M-F6': ('7b179897963c',), 'M-G11': ('f627baacc3e1',), 'M-G12': ('a018bcf5cf27',),
    'M-G14': ('6459f013cdd0',), 'M-G3': ('3643b97a79dd',), 'M-G4': ('876611a88cf9',), 'M-G7': ('0523b050bbf1',),
}

WAIT, SCREEN = P + 'service.BackupsWaitTest', P + 'activity.WaitingBackupScreenTest'
OVERLAP, FAULTS, RECORD = (P + 'service.' + c for c in ('LateVisibleSmsOverlapAndGuardsTest', 'SmsProviderFaultsTest', 'SmsRecordOverlapTest'))
SIZE = {WAIT: 30, SCREEN: 2, OVERLAP: 6, FAULTS: 17, RECORD: 22}
SUITE = (1049, 2)   # tests and skipped tests of the whole suite: 1017 + 32
ONE, TWO, THREE = 'regularBusy_incomingWaits', 'incomingBusy_broadcastWaits', 'regularBusy_manualWaits'
BEFORE, DURING = 'smsBeforeTheWait_uploadedByTheSecondBackup', 'smsDuringTheWait_uploadedByTheWaitingBackup'
T1, ORDER = 'limitOne_secondBeginsBeforeTheFirstHasStored_nothingPassedOver', 'waitingBackups_workInOrderOfArrival'
PLACE, BACKED = 'manualWhoseWaitIsNotStoredYet_keepsItsPlace', 'turnIsGivenBack_afterSuccess_nothing_retry_failure'
AFTERCANCEL, REFUSED = 'turnIsGivenBack_afterACancelDuringAnUpload', 'refusedLogin_theRunDoesNotWaitForItself_andGivesTheTurnBack'
CANCEL, SERVED = 'waitingBackup_cancelled_endsAtOnce_theNextOneIsServed', 'waitingBackup_cancelledAsItsTurnComes_theNextOneIsServed'
REPLACED = 'cancelledInsideAnUpload_theReplacementWaitsUntilItHasReturned'
OFFIN, OFFREG = 'switchedOffDuringTheWait_incomingEndsAtItsTurn', 'switchedOffDuringTheWait_regularEndsAtItsTurn'
OFFMAN, OFFSTART = 'switchedOffDuringTheWait_broadcastAndManualBackUp', 'autoBackupOff_startBesideABusyBackup_endsWithoutWaiting'
NEVERIN, NEVERREG = 'autoBackupOn_incomingScheduleNever_backsUp', 'autoBackupOn_regularScheduleNever_backsUp'
FOUR, SHOWN = 'waitAtAttemptsFourAndTen_eachRunReturnsItsOwnResult', 'manualThatWaits_foregroundOnce_waitPublished_replacedBeforeTheLogin'
INSIDE, ONAGAIN = 'refusedLogin_theSecondAttemptIsInsideTheTurn', 'switchedOffAndOnAgainDuringTheWait_theRunWorks'
NOWAIT, STALE = 'manualThatDoesNotWait_neverPublishesTheWait', 'manualStartedAgain_replacesAnOldWaitingState'
REST1, REST2, SKIP1, SKIP2 = 'restoreBesideABusyBackup_ends', 'backupBesideAHeldRestore_ends', 'skipBesideABusyBackup_ends', 'backupBesideAHeldSkip_ends'
ROWTEST, WHOLEWAY = 'row_whileABackupWaits_thenAtItsLogin_thenStopped', 'manualBackupThatWaits_isShown_andStoppedFromTheScreen'
TWOPLACES = 'overlap_secondBackupInsideTheFirst_noRowLost_atMostTwice_thirdRunUploadsNothing'
WAITERS = (ONE, TWO, THREE, DURING, ORDER, PLACE, CANCEL, SERVED, REPLACED, OFFIN, OFFREG, OFFMAN, FOUR, SHOWN,
           INSIDE, ONAGAIN)   # they use arriveAndWait
BUSY, STATES, UPLOADS = 'backup beside a busy one', 'states of a second start', 'uploads of three backups'
SCREENSTATE = 'state of the screen while the backup waits'
# what the message of a failure must contain, so that a test does not fail for another reason:
# a text; a tuple: all of them; a list: one of them (where the moment decides which assertion is met first)
ICON, TAKEN = 'icon and moving bar while the backup waits', 'the turn was still taken after the test'
ATITSTURN = ('end of a backup after one that ended at its turn', 'no result')
ANYSCREEN = [SCREENSTATE, ICON, 'the row while the backup waits', 'state of the screen after the button', '"run cancelled" lines', 'transports the manual backup created']
ENDED = {WAIT: {**dict.fromkeys(WAITERS, (BUSY, 'has ended')), T1: UPLOADS, STALE: STATES}, SCREEN: {WHOLEWAY: SCREENSTATE}}
def beside(end, before, t1):
    return {WAIT: {**dict.fromkeys(WAITERS, (BUSY, 'has ended: ' + end)), BEFORE: before, T1: t1}, SCREEN: {WHOLEWAY: ANYSCREEN}}
WHY = {
    'RED': {WAIT: ENDED[WAIT], OVERLAP: {TWOPLACES: ('the second backup while the first is held', 'has ended: success')},
            SCREEN: {ROWTEST: 'states of the screen', WHOLEWAY: (SCREENSTATE, 'FINISHED_BACKUP')}},
    'PART1': {SCREEN: {ROWTEST: 'states of the screen', WHOLEWAY: SCREENSTATE}},
    'SUITE': {},
    'M-1': {**ENDED, OVERLAP: {TWOPLACES: 'the second backup while the first is held'}},
    'M-3': {WAIT: {k: v for k, v in ENDED[WAIT].items() if k != STALE}, SCREEN: {WHOLEWAY: SCREENSTATE}},
    'M-2': {WAIT: {**dict.fromkeys(WAITERS, 'provider queries before its turn'), INSIDE: (BUSY, 'has ended: success'), T1: UPLOADS, STALE: STATES}, SCREEN: {WHOLEWAY: 'transports the manual backup created'}},
    'M-6': {WAIT: {BACKED: 'end of a backup after an unexpected exception', AFTERCANCEL: 'end of a backup after a cancelled one', REPLACED: 'end of the replacement'}},
    'M-13': {WAIT: {REFUSED: ('end of a backup with a refused login', 'no result'), INSIDE: 'fixture: the run has not reached the gate'}},
    'M-7': {WAIT: dict.fromkeys((CANCEL, SERVED), '"run cancelled" lines'), SCREEN: {WHOLEWAY: '"run cancelled" lines'}},
    'M-8': {WAIT: dict.fromkeys((OFFIN, OFFREG), 'provider queries at its turn')},
    'M-9': {WAIT: {OFFMAN: 'uploads, one by each'}},
    'M-10': {WAIT: {THREE: 'states published while it waits', SHOWN: 'what it did before its turn'}, SCREEN: {WHOLEWAY: SCREENSTATE}},
    'M-11': {WAIT: {**dict.fromkeys((ONE, TWO, THREE), 'states published while it waits'), SHOWN: 'what it did before its turn', NOWAIT: 'what it did', STALE: STATES}},
    'M-12': {WAIT: {REST1: ('end of the restore while the backup is held', 'no result'), REST2: ('end of the backup while the restore is held', 'no result')}},
    'M-15': {WAIT: {SKIP1: ('end of the Skip while the backup is held', 'no result'), SKIP2: ('end of the backup while the Skip is held', 'no result')}},
    'M-14': {WAIT: {ORDER: 'order of work', OFFMAN: 'uploads, one by each'}},
    'M-4': beside('success', 'uploads of the second backup', UPLOADS),
    'M-5': beside('retry', 'end of the second backup', 'end of the second backup'),
    'M-16': {WAIT: {STALE: STATES}},
    'M-17': {WAIT: {PLACE: ('end of the MANUAL backup', 'no result')}},
    'M-18': {WAIT: {OFFSTART: ('a INCOMING backup that starts with auto backup off', 'waits')}},
    'M-19': {WAIT: dict.fromkeys((NEVERIN, NEVERREG), 'uploads with the schedule at Never')},
    'M-22': {WAIT: {ONAGAIN: 'uploads with auto backup on again'}},
    'M-23': {WAIT: dict.fromkeys((OFFIN, OFFREG), ATITSTURN)},
    'M-24': {SCREEN: dict.fromkeys((ROWTEST, WHOLEWAY), ICON)},
    'M-25': {WAIT: {**dict.fromkeys((ONE, TWO, THREE, BEFORE, DURING, INSIDE, ONAGAIN, CANCEL, SERVED, REPLACED, SHOWN), TAKEN),
                    **dict.fromkeys((OFFIN, OFFREG), ATITSTURN), T1: ('end of the third backup', 'no result'), ORDER: ('end of the REGULAR backup', 'no result'),
                    PLACE: ('end of the INCOMING backup', 'no result'), OFFMAN: ('end of the MANUAL backup', 'no result'), FOUR: ('end of the backup that works', 'no result')},
             OVERLAP: {TWOPLACES: ('end of the third backup', 'no result')}},
    'M-20': {SCREEN: dict.fromkeys((ROWTEST, WHOLEWAY), 'the row while the backup waits')},
    'M-21': {SCREEN: {ROWTEST: 'counts as running', WHOLEWAY: 'state of the screen after the button'}},
    'M-F6': {FAULTS: {'overlappingUpgradeSeeding_lateSmsUploaded': 'missing (1)'}},
}
THIS_AND_NEXT, NEWSMS = 'uploads of this backup and the next', 'uploads of the new SMS'
G = {'resetBetweenTheQueries': 'uploads of the backup with the Reset', 'resetDuringTheForwardQuery': 'uploads of the backup with the Reset',
     'resetBetweenWatermarkAndRecord': 'uploads of the backup with the Reset', 'restorePrunes_duringForwardQuery_lateSmsUploaded': THIS_AND_NEXT,
     'restorePrunes_duringWindowQuery_lateSmsUploaded': THIS_AND_NEXT, 'restorePrunes_betweenWatermarkAndRecord_lateSmsUploaded': THIS_AND_NEXT,
     'upgradeSeeding_restorePrunesDuringTheSeedQuery_nothingUploaded': 'uploads after the upgrade', 'restoredRowPrunedAtOnce_newSmsUploaded': NEWSMS,
     'otherBackupsUploadAndPrune_newSmsUploaded': 'uploads after the other backups', 'everyWayIntoTheRecord_isHeard': 'recorded meanwhile',
     'twoBackupsChooseAtOnce_bothHear': 'uploads of restored SMS', 'restoredRowsAboveTheWatermark_duringWindowQuery_newSmsUploaded': NEWSMS,
     'recordedRowAboveARaise_olderSmsIsNotPassedOver': 'uploads of four backups', 'limitOne_twoRowsShareARecordedKey_laterSmsUploaded': 'uploads of four backups',
     'raiseDuringWindowQuery_smsAboveItFirst_thenTheOldest': UPLOADS}
RS2, RS3, RS1, FWD, WIN, READ, SEED, PRUNED, OTHERS, EVERY, HEAR, FILL, STANDS, SHARED, FIRSTUP = G   # U-084's names for them, in this order
for i, names in {'M-G3': (RS1, RS2, RS3, FWD, WIN, READ, SEED, PRUNED, OTHERS, EVERY, HEAR), 'M-G4': (FWD, WIN, READ, EVERY, HEAR, FILL, STANDS),
                 'M-G7': (SHARED, FILL, PRUNED, OTHERS, FIRSTUP), 'M-G11': (FILL, PRUNED, OTHERS, FIRSTUP), 'M-G12': (SEED, EVERY, HEAR), 'M-G14': (OTHERS, HEAR)}.items():
    WHY[i] = {RECORD: {n: G[n] for n in names}}


def ran(run):
    """The story's classes that a run holds."""
    if run in ('RED', 'PART1', 'SUITE'):
        return list(SIZE)
    if run == 'M-F6':
        return [FAULTS]
    return [RECORD] if run.startswith('M-G') else [WAIT, SCREEN] + ([OVERLAP] if run in ('M-1', 'M-25') else [])


def load(path):
    """-> (text with LF, True if the file has CRLF); a missing file ends the tool."""
    if not os.path.isfile(path):
        sys.exit(f'BAD no such file: {path}; nothing written')
    raw = open(path, 'rb').read()
    crlf = b'\r\n' in raw
    if crlf and raw.count(b'\n') != raw.count(b'\r\n'):
        sys.exit(f'BAD mixed line endings: {path}; nothing written')
    return raw.decode('utf-8').replace('\r\n', '\n'), crlf


def blob(text):
    b = text.encode('utf-8')
    return hashlib.sha1(b'blob %d\0' % len(b) + b).hexdigest()


def write(results):
    """Writes (path, text, crlf, expected blob) only if every blob is the expected one."""
    ok = all(blob(t).startswith(want) for _, t, _, want in results)
    for path, t, crlf, want in results:
        if ok:
            with open(path, 'wb') as f:
                f.write((t.replace('\n', '\r\n') if crlf else t).encode('utf-8'))
        print(f"{'ok ' if blob(t).startswith(want) else 'BAD'} {blob(t)} {'' if ok else 'NOT WRITTEN '}{path}")
    return ok


def swap(path, pairs):
    t, crlf = load(path)
    for name, old, new in pairs:
        if t.count(old) != 1:
            sys.exit(f'BAD {name}: old text found {t.count(old)} times in {path}; nothing written')
        t = t.replace(old, new)
    return t, crlf


def edits(plan):
    found = re.findall(r'^#### (E-\d+) (\w+) part (\d)[^\n]*\n+old:\n```\w+\n(.*?)^```\nnew:\n```\w+\n(.*?)^```$', load(plan)[0], re.S | re.M)
    if [e[0] for e in found] != EDITS or any(e[1] not in FILES or FILES[e[1]][1] != int(e[2]) for e in found):
        sys.exit('BAD the plan does not hold exactly E-1 to E-18; nothing written')
    return found


def new_files(plan):
    found = dict(re.findall(r'^#### F-\d `([^`]+)`[^\n]*\n+```kotlin\n(.*?)^```$', load(plan)[0], re.S | re.M))
    if set(found) != set(NEW):
        sys.exit('BAD the plan does not hold exactly F-1 to F-4; nothing written')
    return found


def apply(plan, part):
    part, found, texts, done = int(part), edits(plan), new_files(plan), []
    for path, p, start, end in FILES.values():
        want = end if p < part else start
        if not blob(load(path)[0]).startswith(want):
            sys.exit(f'BAD {path} is not in the state before part {part}; nothing written')
    for path, (p, want) in NEW.items():
        if os.path.exists(path) != (p < part) or p < part and blob(load(path)[0]) != want:
            sys.exit(f'BAD {path} is not in the state before part {part}; nothing written')
        if p == part:
            done.append((path, texts[path], False, want))
    for name, (path, p, start, end) in FILES.items():
        if p == part:
            done.append((path, *swap(path, [(i, old, new) for i, f, _, old, new in found if f == name]), end))
    return write(done)


def renew(plan):
    texts = new_files(plan)
    for path, want in A1.items():
        if blob(load(path)[0]) != want:
            sys.exit(f'BAD {path} is not its A1 form; nothing written')
    return write([(path, texts[path], load(path)[1], NEW[path][1]) for path in A1])


def text(plan, mode):
    bad = 0

    def say(fine, line):
        nonlocal bad
        bad += not fine
        print(('ok  ' if fine else 'BAD ') + line)
    new_files(plan)
    for path, part, start, end in FILES.values():
        want, got = end if STATE[mode] >= part else start, blob(load(path)[0])
        say(got == want, f'blob={got} expected={want} {path}')
    for path, (part, want) in NEW.items():
        want = A1.get(path, want) if mode == 'a1' else want
        want, got = want if STATE[mode] >= part else 'absent', blob(load(path)[0]) if os.path.isfile(path) else 'absent'
        say(got == want, f'blob={got} expected={want} {path}')
    for i, name, part, old, new in edits(plan):
        after = STATE[mode] >= int(part)
        n = load(FILES[name][0])[0].count(new if after else old)
        say(n == 1, f"{i} {'new' if after else 'old'} text found={n} {FILES[name][0]}")
    if mode in ('a1', 'fixed'):
        for i, pairs in INJ.items():
            for path, old, _ in pairs:
                n = load(path)[0].count(old)
                say(n == 1, f'{i} old text found={n} {path}')
    for path, want in KEPT.items():
        got = blob(load(path)[0])
        say(got == want, f'blob={got} expected={want} {path}')
    print(f'RESULT mode={mode} mismatches={bad}')
    return bad == 0


def fixed_blob(path):
    return KEPT.get(path) or (NEW[path][1] if path in NEW else next(f[3] for f in FILES.values() if f[0] == path))


def inject(name):
    paths = list(dict.fromkeys(p for p, _, _ in INJ[name]))
    for path in paths:
        if blob(load(path)[0]) != fixed_blob(path):
            sys.exit(f'BAD {path} is not the fixed file; nothing written')
    return write([(path, *swap(path, [(name, old, new) for p, old, new in INJ[name] if p == path]), INJ_BLOBS[name][i])
                  for i, path in enumerate(paths)])


def expect(run):
    want = sorted(f"{c.rsplit('.', 1)[1]}#{n}" for c, names in WHY[run].items() for n in names)
    print(f'expected failing set ({len(want)}): ' + ', '.join(want))
    return True


def classes(run):
    print(' '.join(f'--tests {c}' for c in ran(run)))
    return True


def says(message, why):
    return all(w in message for w in why) if isinstance(why, tuple) else any(w in message for w in why) if isinstance(why, list) else why in message


def failing(results, names):
    """-> ({failed case: message}, {class: number of cases}, disturbances, number of skipped tests)"""
    failed, count, odd, skips = {}, {}, set(), 0
    for cls in names:
        path = os.path.join(results, f'TEST-{cls}.xml')
        if not os.path.isfile(path):
            odd.add(f'no result file: {cls}')
            continue
        for tc in ET.parse(path).getroot().iter('testcase'):
            key = f"{cls}#{tc.get('name')}"
            count[cls] = count.get(cls, 0) + 1
            skips += tc.find('skipped') is not None
            el = next((e for e in (tc.find('failure'), tc.find('error')) if e is not None), None)
            if el is not None:
                failed[key] = ' / '.join((el.get('message') or '').split('\n'))
                print(f"FAIL {key} [{el.get('type')}] {failed[key][:400]}")
    return failed, count, odd, skips


def check(run, results):
    own, want = ran(run), {f'{c}#{n}': why for c, names in WHY[run].items() for n, why in names.items()}
    failed, count, odd, skipped = failing(results, own)
    odd |= {f'{c}: {count.get(c, 0)} tests, not {SIZE[c]}' for c in own if count.get(c, 0) != SIZE[c]} | ({'a skipped test in a class of the story'} if skipped else set())
    # every other class that ran: none may have a failing test
    rest = sorted({f[5:-4] for f in os.listdir(results) if re.fullmatch(r'TEST-.*\.xml', f)} - set(own)) if os.path.isdir(results) else []
    failed2, count2, odd2, skips = failing(results, rest)
    others = sum(count2.values())
    print(f"{'BAD' if failed2 else 'ok '} other classes={len(rest)} tests={others} failed={len(failed2)} skipped={skips}")
    odd |= odd2 | {f'failed in another class: {k}' for k in failed2}
    total = sum(count.values()) + others
    if run in ('PART1', 'SUITE') and (total, skips) != SUITE:
        odd.add(f'the whole suite has {total} tests, {skips} skipped, not {SUITE[0]} and {SUITE[1]}')
    passed = set(want) - set(failed)
    other = (('disturbed', odd), ('failed, not expected', set(failed) - set(want)),
             ('failed for another reason', {k for k, m in failed.items() if k in want and not says(m, want[k])}))
    for label, names in other + (('expected to fail, passed', passed),):
        for n in sorted(names):
            print(f'BAD {label}: {n}')
    sound = not any(names for _, names in other)
    end = 'matches' if sound and not passed else 'SURVIVED' if sound and run in INJ else 'DOES NOT MATCH'
    print(f'RESULT run={run} cases={sum(count.values())} failed={len(failed)} expected={len(want)} {end}')
    return end == 'matches'


def following():
    log = load(MUTATIONS)[0]
    verdict = {}
    for part in re.split(r'^### ', log, flags=re.M)[1:]:
        found = re.search(r'^- verdict: (detected|survived|not conclusive)', part, re.M)
        verdict[part.split(' APPLYING ')[0]] = found.group(1) if found else 'none'
    count = lambda v: sum(x == v for x in verdict.values())
    print(f"applied={len(verdict)} restored={len(re.findall('^- restored: ', log, re.M))} detected={count('detected')} "
          f"survived={count('survived')} not-conclusive={count('not conclusive')} no-verdict={count('none')}")
    due = [i for i in INJ if 'detected' not in (verdict.get(i), verdict.get(i + '-r2'))]
    due += [i + ' a2' for i in RERUN_A2 if 'detected' not in (verdict.get(i + '-a2'), verdict.get(i + '-a2r2'))]
    print(f"next={due[0] if due else 'none: go to the end gate'}")
    return True


if __name__ == '__main__':
    a = sys.argv[1:]
    usage = {'apply': lambda: len(a) == 3 and a[2] in ('0', '1', '2'), 'text': lambda: len(a) == 3 and a[2] in STATE,
             'renew': lambda: len(a) == 2, 'inject': lambda: len(a) == 2 and a[1] in INJ, 'expect': lambda: len(a) == 2 and a[1] in WHY,
             'classes': lambda: len(a) == 2 and a[1] in WHY, 'check': lambda: len(a) == 3 and a[1] in WHY, 'next': lambda: len(a) == 1}
    if not a or a[0] not in usage or not usage[a[0]]():
        sys.exit(__doc__)
    sys.exit(0 if {'next': following}.get(a[0], globals().get(a[0]))(*a[1:]) else 1)
