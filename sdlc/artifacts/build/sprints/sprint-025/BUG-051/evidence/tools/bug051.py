"""BUG-051: the fix, the injections and the verdict on a run. From the repository root:
  python -B -I -X utf8 bug051.py state start|fixed      blobs of all files, nothing written
  python -B -I -X utf8 bug051.py fix <WORK>             E-1 to E-4, then the pristine copies
  python -B -I -X utf8 bug051.py inject <WORK> <id>     one fault, only on the fixed files
  python -B -I -X utf8 bug051.py restore <WORK>         the pristine copies back
  python -B -I -X utf8 bug051.py judge RED|FIXED|<id> <test-results-dir> <Gradle's log>
  python -B -I -X utf8 bug051.py totals <test-results-dir>   the sums and one line for each class
Texts are compared with LF; a file keeps the line ends it has. A blob is what Git would store."""
import glob, hashlib, os, sys
import xml.etree.ElementTree as ET

IMAP = 'k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/ImapFolder.java'
NOTICE = 'k9mail-vendored/NOTICE'
ADAPTER = 'app/src/main/java/com/zegoggles/smssync/mail/transport/K9MailTransport.java'
PORT = 'app/src/main/java/com/zegoggles/smssync/mail/transport/MailTransport.java'
WORKER = 'app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt'
TESTS = 'app/src/test/java/com/zegoggles/smssync/mail/transport/'
CLASS = 'com.zegoggles.smssync.mail.transport.RefusedAppendTest'
START = {
    IMAP: '40dea070ab9cb35afb7ba0ba2bd3c61f6f303a17', NOTICE: 'c902122e6ea9a8dd76066252935b2d23c5034749',
    ADAPTER: '1c13c3513bc76f15a6b4cbc653004565a5eb219b', PORT: '3611bf701b1bcec1b569fdb976d6d93c86b6a39f',
    WORKER: 'd01ac664b88b0eee86022141b7987d602d714a28',
}
FIXED = {
    IMAP: '3424c53b3cf9dfe4beb60ca108103e7b4fb044b0', NOTICE: 'c2cf4a7271ebcc6516c562b2417eee3029900b1b',
    ADAPTER: '761edcd89de154d5de34f9e77a87ffe05643244c', PORT: '5f439147e0ccdd7598a088c75baa41a9dd57b26f',
    WORKER: 'd01ac664b88b0eee86022141b7987d602d714a28',   # unchanged by the fix
}
NEWTESTS = {
    TESTS + 'ScriptedImapServer.kt': 'e2593edac2d216b06472bd68dd78cc8e06c8df7b',
    TESTS + 'RefusedAppendTest.kt': '9e5b38d0fd08c300d1580236f1a58b9a14618111',
}

LOOP_END = '''                } while (response.getTag() == null);

'''
AFTER = '''                if (response.size() > 1) {
                    /*
                     * If the server supports UIDPLUS'''
CHECK = '''                // BUG-051 (see NOTICE): only a final OK says that the message is stored.
                if (response.size() < 1 || !ImapResponseParser.equalsIgnoreCase(response.get(0), Responses.OK)) {
                    throw new NegativeImapResponseException("Command: " + command + "; response: " + response,
                            AlertResponse.getAlertText(response));
                }

'''
IN_LOOP = '''                    handleUntaggedResponse(response);

                    if (response.isContinuationRequested()) {
                        EOLConvertingOutputStream'''
APPEND_CALL = '''            folder.folder.appendMessages(messages);
            // Return the confirmed max date.'''
SWALLOW = '''            try {
                folder.folder.appendMessages(messages);
            } catch (MessagingException e) {
                if (!e.getClass().getSimpleName().startsWith("Negative")) throw e;
            }
            // Return the confirmed max date.'''
UPLOAD = '''        val confirmedMaxDate: Long = transport.appendMessages(folder, result)
'''
EDITS = [
    # E-1: the fix
    (IMAP, LOOP_END + AFTER, LOOP_END + CHECK + AFTER),
    # E-2: IC-1
    (NOTICE, '''No other source modifications were made.
''', '''No other source modifications were made at the capture (U-027).

Changes made since then, by SMS Backup+ (behavior changes unless noted):

  BUG-051  ImapFolder.appendMessages: a final (tagged) reply to APPEND that is not
           OK throws NegativeImapResponseException, as the commands read through
           readStatusResponse do. Before, a message the server refused passed for a
           stored one.
  BUG-013  ImapStore.closePooledConnections: added, so that the app can force a
           fresh login after creating a folder.
  BUG-012, BUG-015, U-065, U-066
           DefaultTrustedSocketFactory: server name indication, TLS 1.2 floor,
           allow-list of cipher suites.
  U-058    mime4j 0.8.x and commons-io adaptation, removal of the
           org.apache.http.legacy library: listed in build.gradle.
'''),
    # E-3: the adapter's javadoc
    (ADAPTER, '''     * {@code result.getMaxDate()} independently. If the k-9 layer throws (or the append
     * silently fails and we detect it), this method throws and never returns a date.
     */
''', '''     * {@code result.getMaxDate()} independently. The confirmation is the server's final OK to each
     * message; on any other final reply the k-9 layer throws (BUG-051), and so does this method.
     * The rule, the date's unit (MMS: seconds) and the limits: CNTR-MODERNIZATION-007 v3, Rule 6.
     */
'''),
    # E-4: the port's javadoc
    (PORT, '''     * <p><b>Confirmed-append contract (BUG-010 fix):</b> Returns the maximum message date among
     * the messages that were confirmed appended (i.e. the value of
     * {@link ConversionResult#getMaxDate()} at the point the append completed successfully).
     * Callers MUST use this return value — not any separately-computed date — as the date to
     * which the watermark may advance for this batch; the SMS watermark never moves down (U-070).
     * If the append fails, this method throws and never returns a date, so the caller's watermark
     * is never updated ("watermark only advances on confirmed append", compiler-enforced).
     *
     * @param folder the folder handle returned by {@link #openFolder}
     * @param result the converter result whose messages should be appended
     * @return the maximum message date (epoch ms) among the confirmed-appended messages;
     *         equals {@code result.getMaxDate()} if all messages were appended successfully.
     *         Never returns a wall-clock "now" value — always a message-derived date.
     * @throws MailException on any IMAP failure (append never confirmed; caller must not advance watermark)
''', '''     * <p><b>Confirmed append (CNTR-MODERNIZATION-007 v3, Rule 6; BUG-010, BUG-051):</b> returns only
     * after the server has stored every message in {@code result}, and throws otherwise, also when the
     * server refuses a message. Callers MUST advance the watermark for this batch only after a normal
     * return and only from the returned date; the SMS watermark never moves down (U-070). A call can
     * throw although the server has stored a message, and a later backup can then upload it again.
     * Rule 6 has the details, the accepted limits and the known gaps.
     *
     * @param folder the folder handle returned by {@link #openFolder}
     * @param result the converter result whose messages should be appended
     * @return the highest message date of the call, {@link ConversionResult#getMaxDate()}, in the unit of
     *         the phone's own record (SMS and call log: milliseconds; MMS: seconds). Never a wall-clock
     *         "now" value.
     * @throws MailException on any IMAP failure, a refusal by the server included; the caller must not
     *         advance the watermark
'''),
]
FAULTS = {
    'M-1': (IMAP, CHECK, ''),
    'M-2': (IMAP, 'response.size() < 1 || !ImapResponseParser.equalsIgnoreCase(response.get(0), Responses.OK)',
            'response.size() < 1 || ImapResponseParser.equalsIgnoreCase(response.get(0), Responses.NO)'),
    'M-3': (IMAP, IN_LOOP, IN_LOOP.replace('''                    if (response.isC''', '''                    if (!response.isContinuationRequested()
                            && !ImapResponseParser.equalsIgnoreCase(response.get(0), Responses.OK)) {
                        throw new NegativeImapResponseException("Command: " + command + "; response: " + response, null);
                    }

                    if (response.isC''')),
    'M-4': (ADAPTER, APPEND_CALL, SWALLOW),
    'M-5': (WORKER, UPLOAD, '''        dataTypePreferences.setMaxSyncedDateAfterAppend(type, result.maxDate, result.mapList)
''' + UPLOAD),
    'M-6': (IMAP, '''                    throw new NegativeImapResponseException("Command: " + command + "; response: " + response,
                            AlertResponse''', '''                    connection.close();
                    throw new NegativeImapResponseException("Command: " + command + "; response: " + response,
                            AlertResponse'''),
    'M-7': (IMAP, 'if (response.size() < 1 || !ImapResponseParser.equalsIgnoreCase(response.get(0), Responses.OK)) {',
            'if (!response.isList(1) || !ImapResponseParser.equalsIgnoreCase(response.get(0), Responses.OK)) {'),
    'M-8': (IMAP, '!ImapResponseParser.equalsIgnoreCase(response.get(0), Responses.OK)', '!Responses.OK.equals(response.get(0))'),
    'M-9': (IMAP, 'response.size() < 1 || !ImapResponseParser', 'response.size() > 1 && !ImapResponseParser'),
}
INJECTED = {
    'M-1': '40dea070ab9cb35afb7ba0ba2bd3c61f6f303a17', 'M-2': '6211c4764ffb1fd41c4392844ccba37a67d81b0c',
    'M-3': '1ce8cc762a0aece227d15f9b80504805cb74ed46', 'M-4': '8f2373ff74d7699f2ecd6478e5db59efac92d10a',
    'M-5': '9d5730fcc55a744224c46c80e82cc2801379f56a', 'M-6': 'ecc39e950b648db9310390ddbc853bee8f5a3bdb',
    'M-7': 'dfe4966a2f0b04878600e1b036b517b82a45beca', 'M-8': '5e355c0f989f4cb51f739858690f43c2b42885ad',
    'M-9': '3c492bb904d31d84594012d09cd0e3419452cd1d',
}

NO, BAD, EARLY = 'noAfterTheText_isAFailedUpload', 'badAfterTheText_isAFailedUpload', 'noInsteadOfTheGoAhead_isAFailedUpload_andTheTextIsNotSent'
LOGIN, OTHER = 'refusalThatNamesALogin_isStillAMailException', 'refusalUnderAnotherTag_isAFailedUpload'
NEXT, MANY = 'afterARefusal_theNextUploadUsesTheSameConnection', 'severalMessagesInOneCall_theSecondRefused_theCallFails'
UID, NOUID = 'okWithAppendUid_isStored_withoutASearch', 'okWithoutAppendUid_isStored_andTheMessageIsLookedUp'
UNTAGGED, CLOSED = 'untaggedLinesBeforeTheOk_decideNothing', 'connectionClosedBeforeTheReply_isAnIoError'
ONE, THREE = 'refusedSms_leavesNoTrace_andTheNextBackupTakesIt', 'secondOfThreeSmsRefused_theFirstCounts_theOthersWaitForTheNextBackup'
SEARCH, MALFORMED = 'searchRefusedAfterTheOk_theUploadFails_andIsRepeated', 'malformedReply_failsTheBackupAtOnce_andLeavesNoTrace'
ALL = {NO, BAD, EARLY, LOGIN, OTHER, NEXT, MANY, UID, NOUID, UNTAGGED, CLOSED, ONE, THREE, SEARCH, MALFORMED}
NONE = 'no exception was thrown; appendMessages returned D+'
PASSED = {
    **{name: NONE + '0' for name in (NO, BAD, EARLY, LOGIN, OTHER, NEXT)}, MANY: NONE + '2',
    ONE: 'success, 1 backed up; watermark D+0; 1 recorded; on the server []',
    THREE: 'success, 3 backed up; watermark D+2; 3 recorded; on the server [0, 2]',
}
# run -> the tests that must fail, each with a text its failure must hold; every other test must pass
WANT = {
    'RED': PASSED, 'FIXED': {}, 'M-1': PASSED,
    'M-2': {BAD: NONE + '0'},
    'M-3': {UNTAGGED: 'NegativeImapResponseException: Command: APPEND', CLOSED: 'BYE, Shutting down'},
    'M-4': {**PASSED, SEARCH: 'success, 1 backed up; watermark D+0; 1 recorded; on the server [0]'},
    'M-5': {ONE: 'retry; watermark D+0; 1 recorded; on the server []', THREE: 'retry; watermark D+1; 2 recorded; on the server [0]',
            SEARCH: 'retry; watermark D+0; 1 recorded; on the server [0]', MALFORMED: 'failure; watermark D+0; 1 recorded; on the server []'},
    'M-6': {NEXT: 'open() called after close()'},
    'M-7': {NOUID: 'NegativeImapResponseException: Command: APPEND', SEARCH: 'but was : 0'},
    'M-8': {UID: 'NegativeImapResponseException: Command: APPEND'},
    'M-9': {NEXT: NONE + '0'},
}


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
    want, bad, seen = WANT[run], 0, set()
    files = glob.glob(os.path.join(results, f'TEST-{CLASS}.xml'))
    suite = ET.parse(files[0]).getroot() if files else ET.Element('none')
    for case in suite.iter('testcase'):
        name = case.get('name')
        seen.add(name)
        fault = case.find('failure') if case.find('failure') is not None else case.find('error')
        text = '' if fault is None else (fault.get('message') or '') + '\n' + (fault.text or '')
        good = (fault is None and case.find('skipped') is None) if name not in want else want[name] in text
        bad += not good
        print('ok ' if good else 'BAD', 'passed' if fault is None else 'failed', case.get('time') + ' s', name)
        if fault is not None:
            print('      ' + '\n      '.join(text.split('\n\tat ')[0].strip().splitlines()[:6]))
    end = [x for x in read(log).decode('utf-8', 'replace').splitlines() if x.startswith('exit=')]
    if len(end) != 1 or (end[0] == 'exit=0') != (not want):
        bad += 1
        print('BAD Gradle ended with', end or 'no exit line')
    if seen != ALL:
        bad += 1
        print('BAD cases missing or unknown:', sorted(seen ^ ALL))
    print(f"class time {suite.get('time')} s")
    print(f'RESULT run={run} cases={len(seen)} expected-failures={len(want)}', 'matches' if not bad else 'DOES NOT MATCH')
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


cmd = sys.argv[1]
if cmd == 'judge':
    judge(sys.argv[2], sys.argv[3], sys.argv[4])
elif cmd == 'totals':
    totals(sys.argv[2])
elif cmd == 'state':
    must({**NEWTESTS, **{'start': START, 'fixed': FIXED}[sys.argv[2]]})
else:
    copies = {path: os.path.join(sys.argv[2], 'fixed-' + os.path.basename(path)) for path in FIXED}
    saved = {copies[path]: FIXED[path] for path in FIXED}
    if cmd == 'fix':
        must(START)
        swap(EDITS)
        must(FIXED)
        for path, copy in copies.items():
            write(copy, read(path))
        must(saved)
    elif cmd == 'inject':
        must(FIXED)
        must(saved)
        fault = FAULTS[sys.argv[3]]
        swap([fault])
        must({**FIXED, fault[0]: INJECTED[sys.argv[3]]})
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
