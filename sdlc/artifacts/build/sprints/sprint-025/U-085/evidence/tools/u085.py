"""U-085: the edits, the injections and the verdict on a run. From the repository root, always python -B -I -X utf8:
  u085.py state start|red|part1|fixed            blobs of every file this story touches or relies on; writes nothing
  u085.py files <plan>                           writes the five new test files (only where none exists)
  u085.py apply <plan> 0|1|2                     the edits of that part, only on files in the state before it
  u085.py copies <WORK>                          pristine copies of the fixed files
  u085.py inject <WORK> <id> [<mark>]            writes the APPLYING entry into mutation-log.md, then one fault, only on the fixed files
  u085.py restore <WORK>                         the pristine copies back, and the entry's "restored" line
  u085.py verdict <id> <evidence file>           the entry's failing tests and its verdict, from the judge's output
  u085.py classes <run>                          the --tests arguments of a run
  u085.py judge RED|PART1|SUITE|<id> <test-results-dir> <Gradle's log>
  u085.py totals <test-results-dir>              the sums and one line for each class
Every old text is looked for before anything is written. Texts are compared with LF; a file keeps the line
ends it has. A blob is what Git would store."""
import datetime, glob, hashlib, os, re, subprocess, sys
import xml.etree.ElementTree as ET

M, T = 'app/src/main/java/com/zegoggles/smssync/', 'app/src/test/java/com/zegoggles/smssync/service/'
P = 'com.zegoggles.smssync.service.'
MUTATIONS = 'sdlc/artifacts/build/sprints/sprint-025/U-085/evidence/mutation-log.md'
# name in the edits -> (path, blob at the start, after part 0, after part 1, after part 2)
FILES = {
    'Fetcher': (M + 'service/BackupItemsFetcher.java',
        'a48a5138f3e26e44398e86c53e6480af7fbf8372', 'a48a5138f3e26e44398e86c53e6480af7fbf8372',
        'b42f4cd35e194628c1ea9ca8a880f5f401a49d94', 'e8e8585eb355dd40b767cd14ccbc59b6f63173c5'),
    'Prefs': (M + 'preferences/DataTypePreferences.java',
        '4c62b6bca1bfde464480518b0ce38ad82790df3c', '4c62b6bca1bfde464480518b0ce38ad82790df3c',
        '9be136c0c556821557ad4840eaebd0c50c51271b', '4547002f2df19af6a8ab1ee5d69872e46feeb99e'),
    'BW': (M + 'service/BackupWorker.kt',
        'd01ac664b88b0eee86022141b7987d602d714a28', 'd01ac664b88b0eee86022141b7987d602d714a28',
        'd01ac664b88b0eee86022141b7987d602d714a28', '2d479c4dfea36440e6fa84eff57e4faa7d973400'),
    'RW': (M + 'service/RestoreWorker.kt',
        'f5b9c5e5c2a7f12dc30c51dba15560a86c653d09', 'f5b9c5e5c2a7f12dc30c51dba15560a86c653d09',
        'f5b9c5e5c2a7f12dc30c51dba15560a86c653d09', 'b5b89f3789c4f2fb08d4bf072045d66cb4dc213e'),
    'Late': (M + 'service/LateVisibleSmsCursor.java',
        'f8e920a6f76251ee70e5b35f19e018646b667ecb', 'f8e920a6f76251ee70e5b35f19e018646b667ecb',
        'f8e920a6f76251ee70e5b35f19e018646b667ecb', '5b4af203828db7b59e7cddb5a92a10298395525d'),
    'Harness': (T + 'LateVisibleSmsFixtures.kt',
        'e00ce4bb75d20e9b36d0c8c0b8abc03e668b91b0', '6b0d64cd7e4ff4b670fad8a9edec6ca8337c4202',
        '6b0d64cd7e4ff4b670fad8a9edec6ca8337c4202', '6b0d64cd7e4ff4b670fad8a9edec6ca8337c4202'),
    'Overlap': (T + 'LateVisibleSmsOverlapAndGuardsTest.kt',
        '1ccf5ed053ad423137c37b0ec79db1b85028e417', '9874c71d98f17acc61870620c0e4c182b20716c8',
        '9874c71d98f17acc61870620c0e4c182b20716c8', '9874c71d98f17acc61870620c0e4c182b20716c8'),
    'BackupIT': (T + 'BackupWorkerIntegrationTest.kt',
        '2572525b3fc857d792a8cf8c6d1ad3a8042e4fd5', '2572525b3fc857d792a8cf8c6d1ad3a8042e4fd5',
        '2572525b3fc857d792a8cf8c6d1ad3a8042e4fd5', '1775252fb3752309533e94a7eb52b8dca22ae602'),
    'RestoreIT': (T + 'RestoreWorkerIntegrationTest.kt',
        '6d210473059a66f8909b6a3500c831c5b8507a9b', '6d210473059a66f8909b6a3500c831c5b8507a9b',
        '6d210473059a66f8909b6a3500c831c5b8507a9b', '5309c92cd8e615ac9b88f4f383e69ee1abc1aabb'),
}
SAME = {   # not touched by any part; the injections M-H12 and M-H22 edit the first two
    M + 'mail/MessageConverter.java': '0458602b33f1ff87195db24a2852bd9a969fb110',
    M + 'service/BackupTurn.kt': '0e892529f97c43bb685e2ce7cbae4dd2377151d4',
    M + 'service/BulkFetcher.java': '4ab8cc23f215816ea5fdf24b57f560fc0eee23ab',
    M + 'service/BackupQueryBuilder.java': '682c78fa651ff79f48e03acdfc6366d11a08dc58',
    M + 'service/BackupCursors.java': '2f467770ce18e4e91075f8a00135aa7aa6b1859e',
    M + 'preferences/SmsBackupWindow.java': '5b2679bfc4ee671d630a796b3e8ee6bbc5e0d6ea',
    M + 'preferences/Preferences.java': '3f71b4b9c48e03c7ce97647f48557268d09bbde1',
    T + 'BackupTurnFixtures.kt': 'b46ffae48715df1666ee3fa08cd7a73bafe5aa18',
    T + 'SmsProviderFaults.kt': '81bc44588cce30dc3fe4b0ac58f65f65324d132c',
    T + 'SmsProviderFaultsTest.kt': '279b0258ca455247bfe0f142a60abb6d34aa7749',
    T + 'SmsRecordOverlapTest.kt': '0441b8f47735d0323819d5504be2720f80e2e7dc',
    T + 'UpgradeSeedLockTest.kt': 'f2307dc25be64cb8f7b52a55ca1e6d5c4cb671b0',
    T + 'SmsBinaryColumnFixtures.kt': 'a9c0c6285883d30a8ae4c8f24753bf7dea496225',
    T + 'WorkerLogs.kt': 'cfe7f9334f148ae34557ab8b8ca6b14c562fc836',
}
NEW = {
    T + 'ShortReadTestFixtures.kt': '51661f0736541122e2079044fbf4e5e083580d75',
    T + 'SmsShortReadTest.kt': '5f9f08d437fa86edf8469f288d330b26ba82d9e6',
    T + 'SmsFirstRunTest.kt': 'cff0ae157adc9a595aeeee232fed4aa67166c2f7',
    T + 'SmsSelectionGapsTest.kt': 'df9e371843db2b82bb60b090c77cd11587628bdb',
    T + 'SmsBinaryConverterTest.kt': '32be322a5859d712073e86a1e61dae57e06b41b0',
}
STATE = {'start': 0, 'red': 1, 'part1': 2, 'fixed': 3}

# id -> (name in FILES or the two of main(), old, new), in the order of the runs
EARLY = '            failIfEndedEarly(cursor, read, "seed query");\n'
NEWEST = '                failIfEndedEarly(cursor, 0, "newest-date query");\n'
CAUGHT = 'catch (SQLiteException | IllegalStateException e)'
AGAIN = ('                lookBack = preferences.hasSmsBackupRecordMarker()\n'
         '                        && preferences.getMaxSyncedDate(DataType.SMS) <= watermark;\n')
WARN = '                if (!lookBack) Log.w(TAG, "BackupItemsFetcher: this backup does not look back, " + e.getMessage());\n'
FORWARD = 'return performQuery(queryBuilder.buildQueryForDataType(DataType.SMS, group, max));\n'
COUNT = '                if (!isRecorded(record, SmsBackupWindow.entryOf(rows)) && ++counted > max) break;\n'
LEFT = '        } catch (QueryFailedException e) {\n            return leftToTheNextBackup(e);\n'
CLOSE = '        window.close();\n        if (forward != null) forward.close();\n'
MARK = '''        synchronized (SMS_RECORD_LOCK) {
            for (DataType type : DataType.values()) {
                if (sharedPreferences.contains(type.maxSyncedPreference)) return false;
            }
'''
SKIPS = '''        synchronized (SMS_RECORD_LOCK) {
            final Set<String> record = getSmsBackupRecord();
            record.addAll(entries);
            tellSelectionsAndPrune(record, watermark);
'''
END = '''            synchronized (SMS_RECORD_LOCK) {
                SMS_SELECTIONS.remove(this);
'''
FORGET = '''            if (stored <= 0 && watermark > 0) {
                record.removeIf(entry -> SmsBackupWindow.dateOf(entry) >= watermark);
            }
'''
TOLD = '''            tellSelectionsAndPrune(record, watermark);
            final SharedPreferences.Editor editor = sharedPreferences.edit()
                .putLong(dataType.maxSyncedPreference, watermark);
'''
SEED = 'entriesOf(queryOrFail(queryBuilder.buildSmsSeedQuery(newest), "seed query"))'
FAULTS = {
    'M-H1': ('Fetcher', EARLY, ''),
    'M-H2': ('Fetcher', EARLY, EARLY.replace('read,', 'entries.size(),')),
    'M-H3': ('Fetcher', NEWEST, ''),
    'M-H4': ('Fetcher', '            failIfEndedEarly(window, read, "window query");\n        ' + '    // Late rows', '            // Late rows'),
    'M-H5': ('Fetcher', '        failIfEndedEarly(window, read, "window query");\n        if (!late', '        if (!late'),
    'M-H6': ('Fetcher', CAUGHT, 'catch (IllegalStateException e)'),
    'M-H7': ('Fetcher', CAUGHT, 'catch (SQLiteException e)'),
    'M-H8': ('Fetcher', AGAIN, '                lookBack = false;\n'),
    'M-H9': ('Fetcher', 'queryBuilder.buildQueryForDataType(DataType.SMS, group, -1)', 'queryBuilder.buildQueryForDataType(DataType.SMS, group, max)'),
    'M-H10': ('Fetcher', COUNT, '                if (isRecorded(record, SmsBackupWindow.entryOf(rows))) continue;\n                if (++counted > max) break;\n'),
    'M-H11': ('Prefs', MARK, MARK.replace('        synchronized (SMS_RECORD_LOCK) {\n', '', 1).replace('\n            }\n', '\n            }\n        synchronized (SMS_RECORD_LOCK) {\n')),
    'M-H12': ('Conv', 'value = "[BLOB]";', 'value = "[binary]";'),
    'M-H13': ('Fetcher', 'catch (SQLiteException | NullPointerException e)', 'catch (RuntimeException e)'),
    'M-H14': ('Fetcher', CAUGHT, 'catch (RuntimeException e)'),
    'M-H15': ('Fetcher', COUNT, ''),
    'M-H16': ('Fetcher', AGAIN, '                lookBack = preferences.hasSmsBackupRecordMarker();\n'),
    'M-H17': ('Prefs', MARK, MARK.replace('DataType type : DataType.values()', 'DataType type : new DataType[] { DataType.SMS }')),
    'M-H18': ('Prefs', SKIPS, SKIPS.replace('synchronized (SMS_RECORD_LOCK) ', '')),
    'M-H19': ('Prefs', END, END.replace('synchronized (SMS_RECORD_LOCK) ', '')),
    'M-H20': ('Fetcher', 'forward != null && raised == watermark && accepted', 'forward != null && accepted'),
    'M-H21': ('Fetcher', 'first + SmsBackupWindow.countAbove(stored, watermark) : first;', 'first : first;'),
    'M-H22': ('Turn', '            mutex.unlock()\n', '            if (waited) mutex.unlock()\n'),
    'M-H23': ('Fetcher', '            rows.close();\n            throw e;\n', '            throw e;\n'),
    'M-H24': ('Fetcher', AGAIN, '                lookBack = preferences.getMaxSyncedDate(DataType.SMS) <= watermark;\n'),
    'M-H25': ('Prefs', FORGET, ''),
    'M-H26': ('Prefs', FORGET, FORGET.replace('>= watermark', '> watermark')),
    'M-H27': ('Prefs', FORGET, FORGET.replace('stored <= 0 && ', '')),
    'M-H28': ('Prefs', FORGET, '            if (stored <= 0 && watermark > 0) {\n                record.clear();\n            }\n'),
    'M-H29': ('Prefs', TOLD, FORGET + TOLD),
    'M-F1': ('Fetcher', AGAIN, '                preferences.seedSmsBackupRecord(new HashSet<String>());\n'),
    'M-F2': ('Fetcher', SEED, 'entriesOf(performQuery(queryBuilder.buildSmsSeedQuery(newest)))'),
    'M-F4': ('Fetcher', NEWEST + '                return DataType.Defaults.MAX_SYNCED_DATE;\n', '                throw new QueryFailedException("newest-date query", null);\n'),
    'M-F5': ('Fetcher', LEFT, '        } catch (QueryFailedException e) {\n            ' + FORWARD),
    'M-F8': ('Fetcher', CLOSE, '        if (forward != null) forward.close();\n'),
    'M-F9': ('Fetcher', CLOSE, '        window.close();\n'),
    'M-F12': ('Fetcher', AGAIN + WARN, '                ' + FORWARD),
    'M-G3': ('Fetcher', '            final Set<String> record = run.entries();\n', '            final Set<String> record = preferences.getSmsBackupRecord();\n'),
    'M-G17': ('Fetcher', 'if (!isRecorded(stored, entry)) lateStored++;', 'if (!isRecorded(before, entry)) lateStored++;'),
    'M-G19': ('Fetcher', CLOSE, '        if (forward != null) {\n            window.close();\n            forward.close();\n        }\n'),
}

INJECTED = {
    'M-H1': '48f605685407bdc44d4171d5693388187b815b65', 'M-H2': '61353016abd64955360e4e9e3e8510c8b6405f55',
    'M-H3': '5d853830e1c1941426d0dc0239c5ddb6068bcfc9', 'M-H4': 'a1042fc202090b9def45d45b381bc08e56749bb6',
    'M-H5': '6ae19fc13f4decf2f64fd1622376ca695d07ce2f', 'M-H6': '23e277597d53d104874a1bbc2030f4c3570020e9',
    'M-H7': 'adb6ac44b406d247e89500fcf9e695001dbc8b88', 'M-H8': '131605f3886267b27ad41e798b69715a890c1e95',
    'M-H9': 'a6ab0a3ef8def0eadf380e898e6bb17ac550510f', 'M-H10': '9bf6e82de0edad39f847987a33e4c74959bb9472',
    'M-H11': '53454a7a7555f60b66dd30d5788dffc252dd13da', 'M-H12': 'e68fece97c7fc3c0c20dcad012593f8c4b2d3387',
    'M-H13': 'd03cb4502f715da911b4cb56fc0991580316e4c5', 'M-H14': '2798f70df30ac2f2f5efe1b413a5bcfe90f1aadd',
    'M-H15': '016f612e6829129f7dbc80c1e79b62137b275d8f', 'M-H16': 'b7c5a7f42a023f9c56bfe0be09649e5d9db989d9',
    'M-H17': '34c1784fdb5130dbaa194fb30fc2c89d782f48a3', 'M-H18': 'ee6e4af96174bbbfef5c27bb4e2dc5e58ac52296',
    'M-H19': '21dd91ec1a5697ebf38df8e10140fdcc6cdcf970', 'M-H20': '01ac3152777cf1550e6ae6a5c021d3890825b845',
    'M-H21': '55bb053a6d2f99b9faf288513dfffdcdfe122bf7', 'M-H22': '4130e5df29e05d7b9e88074346219baca56c50b6',
    'M-H23': 'b8ef410490c56d1bd6efe3291d19879213a93bc0', 'M-H24': 'ab6d8f3fd5a56baf13fb9cedd4e476179d364e6e',
    'M-H25': '4fdb14a81a2f1cfbe0fb06a363c0bb5dc4e4faf0', 'M-H26': 'e88af48e2571de897a0adc596dabadd9110eb9bd',
    'M-H27': 'fe026eb288fe189ee3702e014daa8718212fb8d8', 'M-H28': 'eece14000c0cc33999803dc52f81aa6cc4b9e882',
    'M-H29': 'b3f9615d0dc3c5e0fb3c0b96a3595766fd48cda4', 'M-F1': 'e234088532946cdb55ca8a992d69b35713da47c9',
    'M-F2': '456ce59bd31ea9711e9d1fdcf7456cbdb61b0388', 'M-F4': '3475ed52ad5e396aedb61fd904dbe0e8a3d2e18f',
    'M-F5': '64225f072b2a40160a8f387cef6715f506f54ee5', 'M-F8': '34c14051f36b8351f8bcca316f696e66f1f7da67',
    'M-F9': '84b84fd58362f442ca34a941a3f432906699991f', 'M-F12': '5584131b28dc683bd46506008113d5f2f32b6cd9',
    'M-G3': '78b26f36a1f84ed5b1baf809170b249fcc7358f4', 'M-G17': 'b8aec7f0c31693d785aaea576fc6a5bcfa500c6c',
    'M-G19': '5bc7fb6a74d88992880b6367343cc298e44e8ba3',
}

# the classes of every run but the whole suite, with their number of tests
CLASSES = {'SmsShortReadTest': 14, 'SmsFirstRunTest': 13, 'SmsSelectionGapsTest': 4, 'SmsBinaryConverterTest': 2, 'SmsProviderFaultsTest': 17,
           'SmsRecordOverlapTest': 22, 'UpgradeSeedLockTest': 1, 'LateVisibleSmsOverlapAndGuardsTest': 6}
ONE = ('LateVisibleSmsOverlapAndGuardsTest', 'equalDatesSplitByTheLimit_bothUploadedAcrossTwoRuns_neitherTwice')   # the only test of M-H22
NARROW = ('M-H27', 'M-H29')   # these faults hit every backup: only SmsFirstRunTest is run, whose set says what they show
SUITE = (112, 1106, 2)   # result files, tests, skipped tests: 108 + 4, 1073 + 33, 2

S1, KEYLESS, S2, N2 = 'shortSeed_upgrade', 'seedRowWithoutKey_isNotAShortRead', 'shortSeed_skip', 'shortNewest_skip'
W1, W2 = 'shortWindow_firstPass', 'shortWindow_secondPass'
UM, UC, KM, KC = 'seedReadError_upgrade_move', 'seedReadError_upgrade_cell', 'seedReadError_skip_move', 'seedReadError_skip_cell'
BACK, LATER = 'failedSeed_markerWrittenMeanwhile_looksBack', 'failedSeed_skipMeanwhileSetsALaterDate_olderSmsNotUploaded'
FIRSTPASS, PERMISSION = 'windowReadError_firstPass_failsTheFetch_cursorClosed', 'missingPermission_isNotAFailedRead'
L1, L2, L3 = 'firstRun_limitOne_rejectedRowFirst_laterSmsUploaded', 'firstRun_limitOne_twoRejectedRows_laterSmsUploaded', 'firstRun_limitTwo_recordedRowsDoNotCount_theOthersDo'
AGAINTRIED, UNREADABLE = 'firstRun_rejectedRowIsTriedAgain', 'firstRun_rowNotReadable_cursorClosed'
MARKER, OTHERMARK = 'firstRunMarker_overlappingRestore', 'firstRunMarker_notBesideAnotherWatermark'
BEHIND, STOPPED = 'groupWidened_recordedSmsBehindTheStop_uploaded', 'groupWidened_uploadStopsAfterTheFirstSms_theOthersUploaded'
ORDINARY, ABOVE = 'firstRun_withoutALimit_everySmsOnce_rejectedOnesStayRecorded', 'laterUpload_recordedSmsAboveIt_notLookedAtAgain'
CUTOFF, BESIDE = 'cutOffRestore_restoredSmsUploadedOnceMoreAtMost', 'restoreBesideTheFirstUpload_onlyTheSmsInFlightUploadedOnceMore'
NODROP, PLACE = 'raise_nothingDropped_smsAboveItStillFirst', 'raise_rowRecordedBefore_keepsItsPlaceInTheCount'
SKIPLOCK, ENDLOCK = 'skipsWrite_waitsForAWriteInProgress', 'endOfAChoice_waitsForAWriteInProgress'
U1, U2 = 'failedSeed_upgrade_noCursor', 'failedSeed_upgrade_exception'
THROWS = 'forwardQueryThrows_windowCursorClosed'
CALLED = ('expected to be empty', '[checkSettings')   # Truth pads "but was" when it also prints "value of:" (Amendment A4)
SEEDING, UPLOADS = 'uploads beside the incomplete seeding', 'uploads of the backups'
OPEN, ASWINDOW, ASFORWARD = 'cursors left open', 'window cursor closed', 'forward cursor closed'
ENDED, SKIPPED, WARNED = ('end of the backup', 'ListenableWorker.Result.Failure'), ('end of the Skip', 'ListenableWorker.Result.Success'), 'Skip warnings'
RESET, NEXT = 'uploads of the backup with the Reset', 'uploads of this backup and the next'
FIRST = {L1: UPLOADS, L2: UPLOADS, L3: UPLOADS}
WIDENED = {BEHIND: ('uploads of four backups after the group was widened', 'missing (1): 5'), STOPPED: ('uploads after the stop', 'missing (2): 2, 3')}
PART2 = {**FIRST, **WIDENED, UNREADABLE: 'nothing was thrown', MARKER: ('watermark after both', 'but was : -1')}
# run -> the tests that must fail, each with the text (or all of the texts) its failure must hold; every other test must pass
WANT = {
    'RED': {S1: (SEEDING, 'unexpected (3)'), S2: SKIPPED, N2: SKIPPED, W1: ('uploads beside the incomplete window', 'unexpected (1)'),
            W2: ('uploads beside the incomplete window', 'unexpected (1)'), UM: ENDED, UC: ENDED, KM: WARNED, KC: WARNED,
            BACK: ('rows of this fetch', 'missing (1)'), **PART2},
    'PART1': PART2, 'SUITE': {},
    'M-H1': {S1: (SEEDING, 'unexpected (3)'), S2: SKIPPED},
    'M-H2': {KEYLESS: 'marker after a complete seeding'},
    'M-H3': {N2: SKIPPED},
    'M-H4': {W1: 'SMS queries'},
    'M-H5': {W2: ('uploads beside the incomplete window', 'unexpected (1)')},
    'M-H6': {UM: ENDED, KM: WARNED},
    'M-H7': {UC: ENDED, KC: WARNED},
    'M-H8': {BACK: ('rows of this fetch', 'missing (1)')},
    'M-H9': FIRST,
    'M-H10': {AGAINTRIED: 'uploads after the group was widened', BEHIND: 'uploads of four backups after the group was widened'},
    'M-H11': {MARKER: ('watermark after both', 'but was : -1')},
    'M-H12': {'converter_realBinaryBody': 'the converted body', 'converter_realBinaryAddress': 'the converted address'},
    'M-H13': {PERMISSION: "reason at Skip's newest-date query", THROWS: 'nothing was thrown', 'selectionEndsWithTheFetch_alsoWhenItFails': 'nothing was thrown'},
    'M-H14': {PERMISSION: "reason at a row of Skip's seed query"},
    'M-H15': {L2: UPLOADS, L3: UPLOADS, UNREADABLE: 'nothing was thrown'},
    'M-H16': {LATER: 'rows of this fetch'},
    'M-H17': {MARKER: 'the restore began at the check', OTHERMARK: 'an SMS watermark'},
    'M-H18': {SKIPLOCK: ("Skip's write beside a restore's", 'has ended')},
    'M-H19': {ENDLOCK: ("the end of a choice beside a restore's write", 'has ended')},
    'M-H20': {NODROP: 'uploads before the stop'},
    'M-H21': {PLACE: 'uploads of the backup with the raise'},
    'M-H22': {ONE[1]: 'the backup has not ended within 60000 ms'},
    'M-H23': {UNREADABLE: 'cursor closed'},
    'M-H24': {S1: (SEEDING, 'unexpected (5)'), UM: (SEEDING, 'unexpected (5)'), UC: (SEEDING, 'unexpected (5)'), U1: 'unexpected (2)', U2: 'unexpected (2)'},
    'M-H25': WIDENED,
    'M-H26': {STOPPED: ('uploads after the stop', 'missing (1): 2')},
    'M-H27': {STOPPED: CALLED, ABOVE: 'transport calls of a further backup', BESIDE: 'uploads of restored SMS'},
    'M-H28': {L1: 'transport calls of a further backup', L2: 'transport calls of a further backup', L3: UPLOADS, ORDINARY: 'transport calls of a further backup'},
    'M-H29': {L1: 'transport calls of a further backup', L2: 'transport calls of a further backup', L3: UPLOADS, AGAINTRIED: CALLED,
              BEHIND: 'uploads of four backups after the group was widened', STOPPED: 'uploads after the stop', ABOVE: 'expected to be empty',
              ORDINARY: 'transport calls of a further backup', CUTOFF: "uploads of the phone's own SMS", BESIDE: 'uploads of restored SMS'},
    'M-F1': {S1: (SEEDING, 'unexpected (5)'), UM: (SEEDING, 'unexpected (5)'), UC: (SEEDING, 'unexpected (5)'), LATER: 'rows of this fetch',
             U1: 'unexpected (2)', U2: 'unexpected (2)'},
    'M-F2': {'failedSeed_skip_noCursor': 'instance of', 'failedSeed_skip_exception': 'instance of'},
    'M-F4': {N2: WARNED, 'emptyPhone_skip': 'instance of'},
    'M-F5': {'failedWindow_nothingPassedOver_noCursor': 'unexpected (1)', 'failedWindow_nothingPassedOver_exception': 'unexpected (1)'},
    'M-F8': {W1: OPEN, W2: OPEN, FIRSTPASS: ASWINDOW, 'lateException_window': ASWINDOW, 'lateException_forward': ASWINDOW, THROWS: ASWINDOW},
    'M-F9': {W2: OPEN, 'lateException_window': ASFORWARD, 'lateException_forward': ASFORWARD},
    'M-F12': {S1: 'warnings', UM: 'warnings', UC: 'warnings', BACK: 'rows of this fetch',
              'failedSeed_upgrade_restoredSmsAboveTheWatermark_notUploaded': 'unexpected (1)'},
    'M-G3': {'everyWayIntoTheRecord_isHeard': 'recorded meanwhile', 'otherBackupsUploadAndPrune_newSmsUploaded': 'uploads after the other backups',
             'resetBetweenTheQueries': RESET, 'resetBetweenWatermarkAndRecord': RESET, 'resetDuringTheForwardQuery': RESET,
             'restorePrunes_betweenWatermarkAndRecord_lateSmsUploaded': NEXT, 'restorePrunes_duringForwardQuery_lateSmsUploaded': NEXT,
             'restorePrunes_duringWindowQuery_lateSmsUploaded': NEXT, 'restoredRowPrunedAtOnce_newSmsUploaded': 'uploads of the new SMS',
             'twoBackupsChooseAtOnce_bothHear': 'uploads of restored SMS',
             'upgradeSeeding_restorePrunesDuringTheSeedQuery_nothingUploaded': 'uploads after the upgrade',
             'overlap_restoreRaisesTheWatermarkAndPrunesInsideABackup_everyRowUploadedOnce': ('uploads of all runs', 'unexpected (1)')},
    'M-G17': {'raiseDuringTheSeedQuery_olderSmsIsNotPassedOver': 'uploads of four backups'},
    'M-G19': {W1: OPEN, FIRSTPASS: ASWINDOW, THROWS: ASWINDOW},
}


def read(path):
    with open(path, 'rb') as f:
        return f.read()


def write(path, data):
    with open(path, 'wb') as f:
        f.write(data)


def text(path):
    return read(path).decode('utf-8').replace('\r\n', '\n')


def blob(data):
    data = data.replace(b'\r\n', b'\n')
    return hashlib.sha1(b'blob %d\0' % len(data) + data).hexdigest()


def must(wanted):
    bad = 0
    for path, want in wanted.items():
        found = blob(read(path)) if os.path.exists(path) else 'absent'
        bad += found != want
        print('ok ' if found == want else 'BAD', found, path if path.startswith('app/') else os.path.basename(path))
    if bad:
        sys.exit(1)


def blobs(n):
    """The files of the state n: 0 start, 1 red, 2 part 1, 3 fixed."""
    return {**{path: b[n] for path, *b in FILES.values()}, **SAME, **{path: b if n else 'absent' for path, b in NEW.items()}}


def swap(edits):
    texts, crlf = {}, {}
    for path, old, new in edits:
        if path not in texts:
            crlf[path], texts[path] = b'\r\n' in read(path), text(path)
        if texts[path].count(old) != 1:
            sys.exit(f'BAD old text found {texts[path].count(old)} times in {path}, nothing written:\n{old}')
        texts[path] = texts[path].replace(old, new)
    for path, t in texts.items():
        write(path, (t.replace('\n', '\r\n') if crlf[path] else t).encode('utf-8'))


def files(plan):
    found = re.findall(r'^#### F-\d `([^`]+)`\n.*?^```kotlin\n(.*?)^```$', text(plan), re.S | re.M)
    if {p: blob(t.encode()) for p, t in found} != NEW or any(os.path.exists(p) for p in NEW):
        sys.exit('BAD the plan does not hold exactly the five files, or one exists already; nothing written')
    for path, t in found:
        write(path, t.encode('utf-8'))
        print('ok  written', path)


def apply(plan, part):
    found = re.findall(r'^#### E-\d+ (\w+) part (\d)\n+old:\n```\w+\n(.*?)^```\nnew:\n```\w+\n(.*?)^```$', text(plan), re.S | re.M)
    if len(found) != 37:
        sys.exit(f'BAD the plan holds {len(found)} edits, not 37; nothing written')
    must(blobs(part) if part else {**blobs(0), **NEW})
    swap([(FILES[name][0], old, new) for name, p, old, new in found if int(p) == part])
    must(blobs(part + 1))


def note(line):
    with open(MUTATIONS, 'a', encoding='utf-8', newline='\n') as f:
        f.write(line + '\n')


def now():
    return datetime.datetime.now(datetime.timezone.utc).strftime('%Y-%m-%dT%H:%M:%SZ')


def verdict(name, evidence):
    t = text(evidence)
    failing = re.findall(r'^(?:ok |BAD) failed \S+ s \S+ (\S+)$', t, re.M)
    result = re.findall(r'^RESULT .*$', t, re.M)
    note('- failed: ' + (', '.join(sorted(failing)) or 'none'))
    note('- ' + (result[-1] if result else 'RESULT none'))
    note('- verdict: ' + ('detected' if result and result[-1].endswith(' matches') else 'NOT AS PLANNED: row D4') + '\n')


def cases(path):
    for case in ET.parse(path).getroot().iter('testcase'):
        fault = next((e for e in (case.find('failure'), case.find('error')) if e is not None), None)
        yield case.get('name'), case.get('time'), case.find('skipped') is not None, \
            None if fault is None else (fault.get('message') or fault.text or 'no text')


def judge(run, results, log):
    want, bad, seen, skipped = WANT[run], 0, 0, 0
    own = {ONE[0]: 1} if run == 'M-H22' else {'SmsFirstRunTest': CLASSES['SmsFirstRunTest']} if run in NARROW else CLASSES
    found = {os.path.basename(p)[5:-4]: p for p in glob.glob(os.path.join(results, 'TEST-*.xml'))}
    failed = set()
    for cls, path in sorted(found.items()):
        mine = cls.startswith(P) and cls[len(P):] in own
        rows = list(cases(path))
        seen += len(rows)
        skipped += sum(r[2] for r in rows)
        if mine and len(rows) != own[cls[len(P):]] or not mine and run != 'SUITE':
            bad += 1
            print('BAD unexpected class or number of tests:', cls, len(rows))
        for name, seconds, skip, fault in rows:
            texts = want.get(name) if mine else None
            texts = (texts,) if isinstance(texts, str) else texts
            good = (fault is None) == (texts is None) and not (mine and skip) and all(t in fault for t in texts or ())
            bad += not good
            if fault is not None:
                failed.add(name)
            if mine or not good:
                print('ok ' if good else 'BAD', 'passed' if fault is None else 'failed', f'{seconds} s', cls[len(P):] if mine else cls, name)
            if fault is not None:
                print('      ' + '\n      '.join(fault.split('\n\tat ')[0].strip().splitlines()[:12]))
    for name in sorted(set(want) - failed):
        bad += 1
        print('BAD expected to fail, did not:', name)
    for cls in own:
        if P + cls not in found:
            bad += 1
            print('BAD no result file:', cls)
    end = [x for x in read(log).decode('utf-8', 'replace').splitlines() if x.startswith('exit=')]
    if len(end) != 1 or (end[0] == 'exit=0') != (not want):
        bad += 1
        print('BAD Gradle ended with', end or 'no exit line')
    if run == 'SUITE' and (len(found), seen, skipped) != SUITE:
        bad += 1
        print('BAD the suite has', (len(found), seen, skipped), 'not', SUITE)
    print(f'RESULT run={run} cases={seen} failed={len(failed)} expected-failures={len(want)}', 'matches' if not bad else 'DOES NOT MATCH')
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


def main():
    cmd, a = sys.argv[1], sys.argv[2:]
    paths = {**{name: f[0] for name, f in FILES.items()}, 'Conv': M + 'mail/MessageConverter.java', 'Turn': M + 'service/BackupTurn.kt'}
    pristine = {p: b for p, b in blobs(3).items() if p.startswith(M)}
    if cmd == 'state':
        must(blobs(STATE[a[0]]))
    elif cmd == 'files':
        must(blobs(0))
        files(a[0])
    elif cmd == 'apply':
        apply(a[0], int(a[1]))
    elif cmd == 'classes':
        print(f'--tests {P}{".".join(ONE)}' if a[0] == 'M-H22' else ' '.join(f'--tests {P}{c}' for c in (['SmsFirstRunTest'] if a[0] in NARROW else CLASSES)))
    elif cmd == 'judge':
        judge(*a)
    elif cmd == 'totals':
        totals(a[0])
    elif cmd == 'verdict':
        verdict(*a)
    elif cmd in ('copies', 'inject', 'restore'):
        copy = {p: os.path.join(a[0], 'fixed-' + os.path.basename(p)) for p in pristine}
        saved = {copy[p]: b for p, b in pristine.items()}
        if cmd == 'copies':
            must(blobs(3))
            for p in pristine:
                write(copy[p], read(p))
            must(saved)
        elif cmd == 'inject':
            must(blobs(3))
            must(saved)
            name, old, new = FAULTS[a[1]]
            note(f'### {a[1]} APPLYING {now()}' + (f' ({a[2]})' if len(a) > 2 else ''))
            note(f'- file: {paths[name]}, blob before {blob(read(paths[name]))}, blob expected {INJECTED[a[1]]}')
            note(f'- expected failing set ({len(WANT[a[1]])}): ' + ', '.join(sorted(WANT[a[1]])))
            swap([(paths[name], old, new)])
            must({**blobs(3), paths[name]: INJECTED[a[1]]})
            print('APPLIED', a[1], paths[name])
        else:
            must(saved)
            for p in pristine:
                if read(p) != read(copy[p]):
                    write(p, read(copy[p]))
            must(blobs(3))
            status = subprocess.run(['git', 'status', '--porcelain', '--', 'app/src/main'], capture_output=True, text=True).stdout.split('\n')[:-1]
            changed = {p for p, b in blobs(3).items() if p.startswith(M) and b != blobs(0)[p]}
            if {s[3:] for s in status} != changed:
                sys.exit(f'BAD git status under app/src/main: {status}')
            note(f'- restored: {now()}, every blob is the fixed one, git status names the {len(changed)} changed files and no other')
            print('RESTORED')
    else:
        sys.exit(__doc__)


main()
