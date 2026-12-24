"""U-083: the plan's edits, injections and checks. From the repository root:
  python -I -X utf8 u083_tool.py text start|red|noset|end    every blob and every relied-on text, against the plan
  python -I -X utf8 u083_tool.py files PLAN                  write the new test files N-1 to N-4
  python -I -X utf8 u083_tool.py files PLAN N-5              write the probe of step I6 (N-5)
  python -I -X utf8 u083_tool.py apply PLAN E-1 [E-2 ...]    apply edits; checks all old texts first, then writes
  python -I -X utf8 u083_tool.py mutate PLAN M-A1            apply one injection to a file that has its end blob
  python -I -X utf8 u083_tool.py cases RUN RESULTS           the failing set of one run against plan table 4.8
States: start = before the story; red = start plus the new files; noset = everything but E-10; end = everything.
Exit 0 only when everything matches; on a mismatch nothing is written. A missing file is a mismatch. Files keep
their line endings; blobs are those of the LF form, as Git stores them."""
import hashlib, os, re, sys
import xml.etree.ElementTree as ET

S, T = 'app/src/main/java/com/zegoggles/smssync/', 'app/src/test/java/com/zegoggles/smssync/'
FILES = {'$APP': S + 'App.java', '$BS': S + 'scheduler/BackupScheduler.java', '$WMS': S + 'scheduler/WorkManagerScheduler.kt',
         '$BW': S + 'service/BackupWorker.kt', '$FGT': T + 'service/BackupWorkerForegroundTest.kt',
         '$SWT': T + 'service/AutoBackupOffSwitchTest.kt', '$RNT': T + 'service/AutoBackupOffRunTest.kt', '$APT': T + 'AppSettingsEventTest.java',
         '$RGT': T + 'service/RegularRegistrationTest.kt', '$RBT': T + 'service/WorkManagerSchedulerRegularBootTest.kt',
         '$ORT': T + 'service/AutoBackupOffOrderTest.kt'}
PROBE = '5ef3549f5878322473bed6df1ed2a2b574ed0fda'   # $ORT, step I6; the end state is right with it and without it
RBT = 'd37fa56ca079a4d7a1a2acc84741d12453211208'   # U-076's tests, never edited; M-A21 to M-A24 run them
START = {'$RBT': RBT,
         '$APP': '474f54a6d800c2e814934df3ae3c74e28551c2f6',
         '$BS': 'c804cb4701f9f645036d4d76f0258a7f30cdf861',
         '$WMS': 'bc397dda565d19272bb8b651b9103a384bfb32be',
         '$BW': 'e59f4e6dd3293c6f49102c95d4c6c0ef01f201a7',
         '$FGT': '4eddf9226a10d3b311334e430eea5a08dbdb0fe0'}
END = {'$RBT': RBT,
         '$APP': 'fdad0ea2dabab19d5a464815c9ece6dad90110ef',
         '$BS': 'fc0f2472d4b521d6e399370d7f4d357f820da5bf',
         '$WMS': '352de240704597caf7ea55f7667bda053d0708e8',
         '$BW': 'ced4ea5341d4608f2ab945f770ec76e10c553c28',
         '$FGT': '020e764b10cc4bdfbb4a0550b4ede8a2a76757c4',
         '$SWT': '3300853fb596a73a2f4dfa81d2322f2f4a37a5c9',
         '$RNT': '8068b9b3d8ae379ad277924b77b3325c4d2c4761',
         '$APT': 'f0326b2310adfb6d0d41d7c1f4c555c359be0405',
         '$RGT': '3b6e8ad1452809b56531ccc79b7193c98b175430'}
NEWFILES = ('$SWT', '$RNT', '$APT', '$RGT')
RED = dict({k: END[k] for k in NEWFILES}, **{'$SWT': '048e5edc0f8f4769d8b8f37002dea23f2735fbee'})   # N-1 as written, before E-9
MUT = {'M-A1': '1dc50e1c74d93e1558fe523d8d5010d85699570b',
         'M-A2': '3f1bfe442009eaf514b7fc71fcb9135a44d4c349',
         'M-A3': 'e02b072bd225eee54cf17b74a0d185f908b6feab',
         'M-A4': '9b42eb293ed6e2b2c4c48fc639dde687f105139f',
         'M-A5': 'f392335ebe07f6f36b0e50e52358257f90cf4ce0',
         'M-A6': 'eb3d33ac07d174337cdea942a3e5a01a3d9a8353',
         'M-A7': '8bddf818cc19499f1270c92d62bcd63a362254da',
         'M-A8': '40debb01ee6b279d9771d23a8b5b663860fb226d',
         'M-A9': '0923538e181ebbfb41011edbb21d2fda6e3479c7',
         'M-A10': 'd5fb7386a42d4a6cb247035fd86256340ed1575a',
         'M-A11': '74753fa3b428d8509f8e9df9c7db3982f19a64bc',
         'M-A12': '891be0bb788e48717ce3bd80830f2e4ee0574f27',
         'M-A13': 'e5ebdd5764a181cbfd4f03af4e7ceeea8ce5ef3a',
         'M-A14': '047f09ebefe90214be23711a6c9fc147230ec000',
         'M-A15': '41906a36e5769cdf543c0dd762b66145b486d834',
         'M-A16': 'dbc6f49fcb58a849c0df7d918e7e9a5873018809',
         'M-A17': 'cabab6c22a080fcedc7b25b25f778051b188ae4e',
         'M-A18': '918c7fb10403bb38af365100fdcfd03793ecd75e',
         'M-A19': '00e32d46ba502d10530818034f2fda9af81185e5',
         'M-A20': '661a3edf6fdc3b499301f91a42cf121ad8d2af77',
         'M-A21': '80f67edd75c908caa25b6ed9c5ce6c7614f7d253',
         'M-A22': '61f645073f95bdbd1ac7ab51dd605e091e43143c',
         'M-A23': 'a66477d1ceb8ef1f3e7f2d8d48c9553861fdc0c5',
         'M-A24': '6e2f07ccdc2b7dd28e661484767efe89d241288d',
         'M-A25': 'a590a00c25fc126a9c629dff0f84835cf7681031',
         'M-A26': '3f985fae9679aadaa2e385ab6f81dc4e1ccdc56d',
         'M-A27': '6bd863877b236c5ef3064fc59060ed41a13c1c1e',
         'M-A28': '2b46faee2e294cd1fe197c3880b26f9c46d70a7c',
         'M-A29': '6944a1dadf25c57b8aeb36a72be73f4dff5d9406',
         'M-A30': 'e0e49c0a91186f904a2924d8479f15e8914dfd49',
         'M-A31': '203d1706c59e41073d4ede1940954193bdb10f9f'}
# texts of files this story does not change: (file, text)
RELY = [
    (T + 'service/LateVisibleSmsFixtures.kt', 'internal class LateSmsHarness(val context: Context) {\n'),
    (T + 'service/LateVisibleSmsFixtures.kt', '    var onCheckSettings: (() -> Unit)? = null\n    var onOpenFolder: (() -> Unit)? = null\n    var beforeAppend: (() -> Unit)? = null\n'),
    (S + 'service/WorkerRetry.kt', 'internal fun ListenableWorker.retryOrGiveUp(tag: String, site: String): ListenableWorker.Result {\n'),
    (S + 'service/RestoreWorker.kt', '        const val RESTORE_WORK_NAME = "RESTORE"\n'),
    (S + 'preferences/Preferences.java', '        ENABLE_AUTO_BACKUP("enable_auto_sync"),\n'),
    (S + 'preferences/Preferences.java', '        INCOMING_TIMEOUT_SECONDS("auto_backup_incoming_schedule"),\n'),
    (S + 'FlowCollectHelper.kt', '        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)\n'),
    ('app/build.gradle', "    implementation 'androidx.work:work-runtime-ktx:2.9.1'\n"),
    ('app/build.gradle', "    testImplementation 'androidx.work:work-testing:2.9.1'\n"),
]

P = 'com.zegoggles.smssync.'
W, R, A = 'service.AutoBackupOffSwitchTest.', 'service.AutoBackupOffRunTest.', 'AppSettingsEventTest.'
F, C = 'service.BackupWorkerForegroundTest.', 'service.BackupWorkerRetryCapTest.'
G, B = 'service.RegularRegistrationTest.', 'service.WorkManagerSchedulerRegularBootTest.'
W1, W2 = W + 'switchOff_waitingIncoming_inItsDelay_cancelled', W + 'switchOff_waitingIncoming_afterRetry_cancelled'
W3, W4 = W + 'switchOff_regularAndContentTrigger_cancelled', W + 'switchOff_oneTimeRegularOfAnEarlierBuild_cancelled'
W5, W6 = W + 'switchOff_runningRegular_finishes', W + 'switchOff_runningIncoming_finishes'
W7, W8 = W + 'switchOff_blockedIncoming_cancelled_theRunningOneFinishes', W + 'switchOff_thenOnAgain_oneRegistrationEach'
W9, W10 = W + 'switchOff_waitingBroadcastBackup_untouched', W + 'switchOff_waitingManualSkipRestore_untouched'
W11 = W + 'switchOff_stateUnreadable_warnsAndCancelsNothingByState'
R1, R2 = (R + f'autoBackupOff_starting{x}_endsAtOnce' for x in ('Incoming', 'Regular'))
R3, R4 = (R + f'switchedOffDuringFailing{x}_retries_nextStartEndsAtOnce' for x in ('Incoming', 'Regular'))
R5, R6 = (R + f'switchedOffDuring{x}_theRunFinishes' for x in ('Incoming', 'Regular'))
R7, R8 = R + 'autoBackupOff_startingBroadcastBackup_backsUp', R + 'autoBackupOff_startingManualBackup_backsUp'
R9, R10 = R + 'autoBackupOff_startingRunWithoutTypeTag_backsUp', R + 'autoBackupOff_startingSkip_setsTheWatermark'
R11, R12 = (R + f'autoBackupOn_starting{x}_backsUp' for x in ('Incoming', 'Regular'))
A1, A2 = A + 'settingsEvent_autoBackupOff_cancelsOnlyWhatWaits', A + 'settingsEvent_autoBackupOn_cancelsAllAndSchedulesAgain'
W12, W13 = W + 'switchOff_stateStillOpen_callerDoesNotWait', W + 'switchOff_encryptionDegraded_waitingIncoming_cancelled'
R19, R20 = R + 'autoBackupOff_broadcastAtHighAttempts_backsUp', R + 'autoBackupOff_skipAtHighAttempts_setsTheWatermark'
G9 = G + 'boot_beforeTheFirstRun_keepsTheEntry_firstRunAfter60s'
O = 'service.AutoBackupOffOrderTest.'
O1, O2 = O + 'startBetweenTheReadingAndTheCancel_isStopped', O + 'startBeforeTheReading_isLeft_andFinishes'
O3 = O + 'cancelBeforeTheStart_theWorkerNeverRuns'
ORD = {O1, O2, O3}
R13, R14 = (R + f'autoBackupOff_{x}AtHighAttempts_endsAtOnce' for x in ('incoming', 'regular'))
R15, R16 = (R + f'autoBackupOn_{x}AtHighAttempts_backsUp' for x in ('incoming', 'regular'))
R17, R18 = R + 'autoBackupOff_manualAtHighAttempts_backsUp', R + 'autoBackupOn_manualAtAnyAttempt_backsUp'
A3, A4 = A + 'settingsEvent_autoBackupOn_incomingDelayZero_noContentTrigger', A + 'settingsEvent_autoBackupOn_regularNever_isLeftToTheScheduler'
G1, G2, G3 = G + 'boot_whileRegularIsRunning_leavesItRunning', G + 'regular_nothingRegistered_firstRunHasNoDelay', G + 'regular_overOneTimeSeed_firstRunHasNoDelay'
G4, G5, G6 = (G + f'boot_overOneTimeSeed_{x}_firstRunAfter60s' for x in ('enqueued', 'cancelled', 'succeeded'))
G7, G8 = G + 'boot_updateStillOpen_callerDoesNotWait', G + 'fallback_enqueueStillOpen_callerDoesNotWait'
NEW = {W1, W2, W3, W4, W5, W6, W7, W8, W9, W10, W11, W12, W13, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, R16, R17, R18,
       R19, R20, A1, A2, A3, A4, G1, G2, G3, G4, G5, G6, G7, G8, G9}
T1, T31 = B + 'boot_afterRegisteredRegular_keepsSamePeriodicEntry', B + 'boot_afterRegularHasRun_keepsTheSchedule'   # U-076's numbers
T24, T25 = B + 'regular_belowMinimum_raisedTo900s', B + 'regular_offeredValues_useOwnInterval'
T26, T27 = B + 'never_incomingPathUnchanged', B + 'boot_degraded_afterRegistered_leavesItUnchanged'
T28, T29 = B + 'boot_degraded_never_cancelsNothing', B + 'boot_leavesContentTriggerUnchanged'
T30 = B + 'boot_autoBackupOff_cancelsAll'
BOOT = {T1, T24, T25, T26, T27, T28, T29, T30, T31}
F6, F7 = F + 'automaticTypes_doNotRequestForeground', F + 'automaticTypes_foregroundRefused_runAsToday'
CAP = {C + n for n in ('start_afterManyAttempts_backsUp_attempt4', 'start_afterManyAttempts_backsUp_attempt10',
                       'start_afterManyAttempts_backsUp_attempt64', 'ownRetry_beyondCap_fails_p1_attempt64',
                       'ownRetry_beyondCap_fails_p2_attempt4', 'ownRetry_beyondCap_fails_p2_attempt64',
                       'stoppedRun_thenAttempt4_continuesAboveTheWatermark', 'cancelledRun_atAttempt4_endsCancelled')}
SETS = {
    'RED': {W1, W2, W5, W7, W11, W12, W13, R1, R2, R3, R4, R13, R14, A1}, 'NOSET': {F6, F7}, 'GREEN': set(),
    'M-A1': {W1, W2, W7, W11, W13}, 'M-A2': {W3, W4, W11}, 'M-A3': {W3, W11, W12}, 'M-A4': {W5, W6, W7}, 'M-A5': {W9, W10, W11},
    'M-A6': {A1}, 'M-A7': {A2, A3, A4}, 'M-A8': {R1, R2, R3, R4, R13, R14}, 'M-A9': {R2, R4, R14},
    'M-A10': {R1, R2, R7, R8, R9, R10, R13, R14, R17, R19, R20}, 'M-A11': {R1, R2, R3, R4, R13, R14},
    'M-A12': {R3, R4, R5, R6, R11, R12, R15, R16}, 'M-A13': {W7}, 'M-A14': {W7, W12}, 'M-A15': {W11},
    'M-A16': CAP | {R15, R16, R17, R18, R19, R20}, 'M-A17': {F6, F7}, 'M-A18': {R15, R16, R19}, 'M-A19': {R13, R14}, 'M-A20': {A3},
    'M-A21': {G1, G9, T1, T29, T31}, 'M-A22': {T27, T28, T30}, 'M-A23': {T24, T25}, 'M-A24': {T26},
    'M-A25': {G2, G3}, 'M-A26': {G4, G5, G6}, 'M-A27': {G7, G8}, 'M-A28': {G8}, 'M-A29': {W12}, 'M-A30': {W12},
    'PROBE': set(), 'M-A31': ORD,
}
THREE = [W[:-1], R[:-1], A[:-1]]
FOUR = THREE + [G[:-1]]
CLASSES = {'RED': FOUR, 'NOSET': FOUR + [F[:-1]], 'GREEN': FOUR + [F[:-1], C[:-1], B[:-1]], 'M-A16': [C[:-1], R[:-1]], 'M-A17': [F[:-1]]}   # others: THREE
CLASSES.update({f'M-A{i}': FOUR + ([B[:-1]] if i < 25 else []) for i in range(21, 29)})
CLASSES.update({'PROBE': [O[:-1]], 'M-A31': [O[:-1]]})
AFTER, MANUAL = r'Result of a start with auto backup off', r'SMS a manual backup uploads afterwards'
AT4, OPEN = r'Result at attempt 4', r'scheduleBootup\(\) while its UPDATE is open.*still waiting'
UNREAD, DELAY = r'warnings about the unreadable state', r'first-run delay in ms'
S1C, S2C, S7B = r'in its delay.*CANCELLED.*ENQUEUED', r'after its retry.*CANCELLED.*ENQUEUED', r'state of the blocked entry.*BLOCKED'
S13C, KEPT = r'encryption degraded.*CANCELLED.*ENQUEUED', r'an in-place UPDATE keeps it'
# U-081's eight tests under M-A16: the first assertion each one missed when that story ran the same fault as its M-R13
CAPWHY = {n: r'starting entries' if n.endswith('_p1_attempt64') else r'checkSettings calls' if '_p2_' in n else r'end of the run at attempt \d+.*backoff_cap_exceeded' for n in CAP}
# what the failure message must say, for every expected failure
WHY = {'RED': {W1: S1C, W2: S2C, W5: r'the running REGULAR entry.*CANCELLED, worker stopped: true', W7: S7B, W11: UNREAD,
               W12: r'cancels while the state is open.*cancelUniqueWork REGULAR', W13: S13C,
               R1: AFTER, R2: AFTER, R3: AFTER, R4: AFTER, R13: AFTER, R14: AFTER, A1: r'calls to the scheduler.*cancelAll'},
       'NOSET': {F6: r'INCOMING: transport factory create\(\) calls', F7: r'INCOMING: Result'},
       'M-A1': {W1: S1C, W2: S2C, W7: S7B, W11: UNREAD, W13: S13C},
       'M-A2': {W3: r'unfinished entries under REGULAR', W4: r'state of the one-time REGULAR entry', W11: UNREAD},
       'M-A3': {W3: r'unfinished entries under CONTENT_TRIGGER', W11: r'\bcancels / ', W12: r'cancels while the state is open'},
       'M-A4': {W5: r'the running REGULAR entry.*CANCELLED', W6: r'the running INCOMING entry.*CANCELLED', W7: r'the running entry of the same name'},
       'M-A5': {W9: r'entries under BROADCAST_INTENT', W10: r'entries under MANUAL', W11: UNREAD},
       'M-A6': {A1: r'calls to the scheduler.*cancelAll'},
       'M-A7': {k: r'calls to the scheduler.*cancelWaitingAutomatic' for k in (A2, A3, A4)},
       'M-A8': {k: AFTER for k in (R1, R2, R3, R4, R13, R14)}, 'M-A9': {k: AFTER for k in (R2, R4, R14)},
       'M-A10': {R1: MANUAL, R2: MANUAL, R13: MANUAL, R14: MANUAL, R7: r'uploaded SMS', R8: r'uploaded SMS', R9: r'uploaded SMS',
                 R10: r'SMS watermark at attempt 0', R17: r'uploaded SMS at attempt 4', R19: r'uploaded SMS at attempt 4', R20: r'SMS watermark at attempt 4'},
       'M-A11': {k: AFTER for k in (R1, R2, R3, R4, R13, R14)},
       'M-A12': {R3: r'Result of the run in progress', R4: r'Result of the run in progress', R5: r'uploaded SMS', R6: r'uploaded SMS',
                 R11: r'uploaded SMS', R12: r'uploaded SMS', R15: r'uploaded SMS at attempt 4', R16: r'uploaded SMS at attempt 4'},
       'M-A13': {W7: S7B}, 'M-A14': {W7: r'the running entry of the same name', W12: r'cancels once the state is there'}, 'M-A15': {W11: UNREAD},
       'M-A16': dict({k: AT4 for k in (R15, R16, R17, R18, R19, R20)}, **CAPWHY), 'M-A17': {F6: r'INCOMING: foreground requests', F7: r'INCOMING: refusal warnings'},
       'M-A18': {R15: AT4, R16: AT4, R19: AT4}, 'M-A19': {R13: AFTER, R14: AFTER}, 'M-A20': {A3: r'incoming delay 0.*scheduleContentTrigger'},
       'M-A21': {G1: r'the running REGULAR entry', G9: KEPT, T1: KEPT, T31: KEPT, T29: r'CONTENT_TRIGGER state'},
       'M-A22': {T27: r'scheduleBootup\(\) while degraded', T28: r'state.*ENQUEUED.*CANCELLED', T30: r'scheduleBootup\(\) with auto backup off'},
       'M-A23': {T24: r'regularTimeoutSecs=60: repeatIntervalMillis', T25: r'regularTimeoutSecs=1800: repeatIntervalMillis'},
       'M-A24': {T26: r'scheduleIncoming\(\)'}, 'M-A25': {G2: DELAY, G3: DELAY}, 'M-A26': {G4: DELAY, G5: DELAY, G6: DELAY},
       'M-A27': {G7: OPEN, G8: OPEN}, 'M-A28': {G8: r'the listener on the failed UPDATE.*still waiting'},
       'M-A29': {W12: r'the switch-off while the state is open.*still waiting'},
       'M-A30': {W12: r'the listener while its cancels are open.*still waiting'},
       'M-A31': {O1: r'the entry after its cancel.*RUNNING, worker stopped: false', O2: r'the entry that ran before the reading.*CANCELLED, worker stopped: true',
                 O3: r'the entry whose cancel came first.*RUNNING'}}


def read(path):
    with open(path, encoding='utf-8', newline='') as f:
        raw = f.read()
    return raw.replace('\r\n', '\n'), '\r\n' in raw


def blob(text):
    data = text.encode('utf-8')
    return hashlib.sha1(b'blob %d\x00' % len(data) + data).hexdigest()


def write(path, text, crlf):
    with open(path, 'w', encoding='utf-8', newline='') as f:
        f.write(text.replace('\n', '\r\n') if crlf else text)


def is_blob(path, want):
    if not os.path.isfile(path):
        print(f'BAD MISSING {path}')
        return False
    got = blob(read(path)[0])
    print(f"{'ok ' if got == want else 'BAD'} {got} {path}" + ('' if got == want else f' expected {want}'))
    return got == want


def text_state(state):
    want = {k: START[k] for k in START} if state in ('start', 'red') else dict(END)
    if state == 'red':
        want.update(RED)
    if state == 'noset':
        want['$FGT'] = START['$FGT']
    bad = sum(not is_blob(FILES[k], v) for k, v in want.items())
    for k in NEWFILES:
        if state == 'start' and os.path.exists(FILES[k]):
            bad += 1
            print(f'BAD exists already: {FILES[k]}')
    for path, needle in RELY:
        n = read(path)[0].count(needle) if os.path.isfile(path) else -1
        bad += n != 1
        print(f"{'ok ' if n == 1 else 'BAD'} found={n} expected=1 {path}: {needle.strip().splitlines()[0]}")
    probe = os.path.exists(FILES['$ORT'])   # step I6: the probe belongs to the end state, or is absent
    if probe:
        bad += not is_blob(FILES['$ORT'], PROBE) or state != 'end'
    print(f"RESULT text {state} mismatches={bad} probe={'yes' if probe else 'no'}")
    return bad == 0


def block(plan, key, count):
    """The file key and the first `count` fenced texts of the plan entry that starts '**key**, `$FILE`'."""
    heads = re.findall(r'^\*\*' + re.escape(key) + r'\*\*, `(\$\w+)`(.*)$', plan, re.M)
    if len(heads) != 1:
        raise SystemExit(f'BAD plan entry {key}: found {len(heads)} times')
    start = re.search(r'^\*\*' + re.escape(key) + r'\*\*, `', plan, re.M).start()
    after = re.search(r'^(\*\*[NEM]-\w+\*\*, `|#)', plan[start + 1:], re.M)
    part = plan[start:start + 1 + after.start()] if after and count == 2 else plan[start:]
    texts = re.findall(r'^```\w+\n(.*?)^```$', part, re.S | re.M)
    if count == 2 and len(texts) == 1 and re.search(r'^new: nothing$', part, re.M):
        texts.append('')
    if len(texts) < count:
        raise SystemExit(f'BAD plan entry {key}: {len(texts)} texts')
    return FILES[heads[0][0]], texts[:count]


def files(plan, keys):
    todo = [(k, *block(plan, k, 1)) for k in keys]
    there = [path for _, path, _ in todo if os.path.exists(path)]
    if there:
        print(f'BAD exists already, nothing written: {there}')
        return False
    ok = True
    for _, path, (text,) in todo:
        write(path, text, False)
        ok &= is_blob(path, dict(RED, **{'$ORT': PROBE})[next(k for k in FILES if FILES[k] == path)])
    return ok


def edit(plan, keys):
    now, bad = {}, 0
    for key in keys:
        path, (old, new) = block(plan, key, 2)
        if path not in now:
            if not os.path.isfile(path):
                print(f'BAD {key} MISSING {path}')
                bad += 1
                continue
            now[path] = read(path)
        text, crlf = now[path]
        n = text.count(old)
        print(f"{'ok ' if n == 1 else 'BAD'} {key} old text found={n} expected=1 {path}")
        bad += n != 1
        now[path] = (text.replace(old, new), crlf)
    if bad:
        print(f'RESULT mismatches={bad}, nothing written')
        return False
    for path, (text, crlf) in now.items():
        write(path, text, crlf)
        print(f'wrote {blob(text)} {path}')
    return True


def mutate(plan, key):
    path = block(plan, key, 2)[0]
    if not is_blob(path, END[next(k for k in FILES if FILES[k] == path)]) or not edit(plan, [key]):
        return False
    return is_blob(path, MUT[key])


def cases(run, results):
    classes, failed, seen, bad = CLASSES.get(run, THREE), set(), set(), []
    for c in classes:
        path = os.path.join(results, f'TEST-{P}{c}.xml')
        if not os.path.isfile(path):
            bad.append(f'class did not run: {c}')
            continue
        for tc in ET.parse(path).getroot().iter('testcase'):
            name = f"{c}.{tc.get('name')}"
            seen.add(name)
            el = next((e for e in (tc.find('failure'), tc.find('error'), tc.find('skipped')) if e is not None), None)
            if el is None:
                continue
            if el.tag == 'skipped':
                bad.append(f'skipped: {name}')
                continue
            failed.add(name)
            message = ' / '.join((el.get('message') or '').split('\n'))[:400]
            print(f"FAIL {name} [{el.get('type')}] {message}")
            want = WHY.get(run, {}).get(name)
            if want and not re.search(want, message):
                bad.append(f'failed for another reason: {name}')
    due = {n for n in NEW | {F6, F7} | CAP | BOOT | ORD if n.rsplit('.', 1)[0] in classes}
    bad += [f'not run: {n}' for n in sorted(due - seen)]
    bad += [f'unknown test in a new class: {n}' for n in sorted(seen - NEW - ORD) if n.startswith((W, R, A, G, O))]
    bad += [f'expected to fail, passed: {n}' for n in sorted(SETS[run] - failed)]
    bad += [f'failed, not expected: {n}' for n in sorted(failed - SETS[run])]
    for b in bad:
        print('BAD ' + b)
    survived = run in MUT and bad and all(b.startswith('expected to fail, passed') for b in bad)   # the run is sound, the fault was not seen
    print(f"RESULT run={run} cases={len(seen)} failed={len(failed)} expected={len(SETS[run])} "
          f"{'SURVIVED' if survived else 'DOES NOT MATCH' if bad else 'matches'}")
    return not bad


if __name__ == '__main__':
    a = sys.argv[1:]
    ok = None
    if len(a) == 2 and a[0] == 'text' and a[1] in ('start', 'red', 'noset', 'end'):
        ok = text_state(a[1])
    elif len(a) == 2 and a[0] == 'files':
        ok = files(read(a[1])[0], ('N-1', 'N-2', 'N-3', 'N-4'))
    elif len(a) == 3 and a[0] == 'files' and a[2] == 'N-5':
        ok = files(read(a[1])[0], ('N-5',))
    elif len(a) > 2 and a[0] == 'apply':
        ok = edit(read(a[1])[0], a[2:])
    elif len(a) == 3 and a[0] == 'mutate' and a[2] in MUT:
        ok = mutate(read(a[1])[0], a[2])
    elif len(a) == 3 and a[0] == 'cases' and a[1] in SETS:
        ok = cases(a[1], a[2])
    sys.exit(__doc__ if ok is None else 0 if ok else 1)
