"""U-073: the edits, the faults and the checks of this story. usage (from the repository root): python -I -X utf8 -B u073.py <mode> ...
  edit <R|A|P|C|L0|L|W|W-comment>   the edits of one increment, all or none; a second call says "is there already"
  state <start|R|A|P|C|L0|L|W|W-comment>  the build files, the manifest and the main sources are those of that increment's end
  tests <plan.md> <L0|W>            writes the new test file of that increment from the plan; a second call as with edit
  inject <id> <pristine folder> <log>   keeps a copy, writes APPLYING into the log, makes the one edit of fault <id>
  restore <id> <pristine folder> <log>  puts the copy back, compares the blob with that before the fault, writes 'restored'
  judge <id> <results folder> <raw log> the failed tests of that run are exactly the expected ones, each with its message
  suite <results folder>            whole suite: totals, and every failed test by name
  classes <id>                      the --tests arguments for fault <id> (or for the set INTERNALS), and nothing else
  ac23 <results folder>             one line for each class that rests on library internals, from the JUnit XML
Comparisons; <K> is the increment whose forecast (plan, section 3) judges each line, - for none:
  coords <old> <new> <K> [test]     resolved coordinates: MOVED, ADDED, GONE
  comps <K> <old verification file> <added components>   what the writer pass has added, against the forecast
  manifest <old.xml> <new.xml> <K>  merged manifests element by element (comments do not count)
  packaged <old dump> <new dump> <old resources> <new resources> <K>   aapt2 dumps; resource numbers are read as names
  entries <debug|release> <old list> <new list> <K>      APK entries
  kept <old names> <new names> <K>  names that R8 keeps, each one judged
  rules <old configuration> <new configuration> <K>      sections of the R8 configuration, each changed line judged; comments only counted
  names <old mapping> <new mapping> classes of the app and of the mail library: gone, new, kept name lost or gained; renamed ones counted
  verdict <compare file>            counts NOT-FORECAST and STOP lines of a comparison, and the parts that broke or are missing
  lint <old report.xml> <new report.xml>   lint findings NEW and GONE, by id and message
  ctx <raw gate log>                no Kotlin warning names coroutineContext in the two workers (exit 1 if one does, 2 if the log is blind)
  wm <raw log of a run with --warning-mode all> <record> [<previous record>]   Gradle's and the plugins' deprecations, counted; NEW and GONE; blind if there is none
  published <old file> <new file> <report>   every checksum added, against the one the repository publishes; one request a second; the report ends with COMPLETE only if all were compared
  complete <HEAD's file> <new file> <report>   the report is whole, belongs to the new file as it is now, and has no bad line
  aar <group/artifact/version>      the providers, services, receivers and permissions of an AAR's own manifest, from the local cache
  db <folder>                       WorkManager's database, copied off the device: one line for each named entry, then SUMMARY"""
import collections, glob, hashlib, json, os, re, shutil, sys, time, zipfile
import xml.etree.ElementTree as ET
sys.stdout.reconfigure(newline='\n')                                # no carriage return: the shell reads these lines
M, T = 'app/src/main/java/com/zegoggles/smssync/', 'app/src/test/java/com/zegoggles/smssync/'
GR, VG, MF = 'app/build.gradle', 'k9mail-vendored/build.gradle', 'app/src/main/AndroidManifest.xml'
VM = T + 'activity/MainViewModelTest.kt'
BW, RW, FH, WS = M + 'service/BackupWorker.kt', M + 'service/RestoreWorker.kt', M + 'activity/MainActivityFlowHelper.kt', M + 'scheduler/WorkManagerScheduler.kt'
KX, LC, WK = "'org.jetbrains.kotlinx:kotlinx-coroutines-", "'androidx.lifecycle:lifecycle-", "'androidx.work:work-"
EDITS = {
    'R': [(GR, "    implementation 'androidx.core:core-role:1.0.0-beta01'\n", "    implementation 'androidx.core:core-role:1.1.0'\n")],
    'A': [(GR, "    implementation 'androidx.annotation:annotation:1.1.0'\n", "    implementation 'androidx.annotation:annotation:1.11.0'\n"),
          (VG, "    api 'androidx.annotation:annotation:1.7.1'\n", "    api 'androidx.annotation:annotation:1.11.0'\n")],
    'P': [(GR, "    implementation 'androidx.preference:preference:1.1.0'\n", "    implementation 'androidx.preference:preference:1.2.1'\n")],
    'C': [(GR, f"    {c} {KX}{n}:1.7.3'\n", f"    {c} {KX}{n}:1.11.0'\n") for c, n in (('implementation', 'core'), ('implementation', 'android'), ('testImplementation', 'test'))],
    'L0': [(VM, 'import androidx.lifecycle.viewModelScope\n',
                   'import androidx.lifecycle.ViewModel\nimport androidx.lifecycle.ViewModelProvider\nimport androidx.lifecycle.ViewModelStore\nimport androidx.lifecycle.viewModelScope\n'),
              (VM, '''        // Simulate ViewModel destruction. ViewModel.clear() is the package-private method
        // that ViewModelStore calls to tear down each ViewModel; it calls onCleared() and
        // cancels the viewModelScope. Call via reflection to avoid access restrictions.
        val clearMethod = androidx.lifecycle.ViewModel::class.java.getDeclaredMethod("clear")
        clearMethod.isAccessible = true
        clearMethod.invoke(viewModel)

''',
                   '''        // End the ViewModel as its activity does: the store that holds it is cleared. That calls onCleared()
        // and cancels the viewModelScope. (U-073: until Lifecycle 2.6.2 this test called ViewModel.clear() by
        // reflection; the method has another name in Lifecycle 2.11.1. The store and the provider are public.)
        val store = ViewModelStore()
        val held = ViewModelProvider(store, object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = viewModel as T
        })[MainViewModel::class.java]
        assertThat(held).isSameInstanceAs(viewModel)
        store.clear()

''')],
    'L': [(GR, f"    implementation {LC}{n}-ktx:2.6.2'\n", f"    implementation {LC}{n}-ktx:2.11.1'\n") for n in ('runtime', 'viewmodel')],
    'W': [(GR, f"    implementation {WK}runtime-ktx:2.9.1'\n", f"    implementation {WK}runtime-ktx:2.12.0'\n"), (GR, f"    testImplementation {WK}testing:2.9.1'\n", f"    testImplementation {WK}testing:2.12.0'\n"),
          (GR, '    // WorkManagerScheduler (work-runtime-ktx:2.9.1 below) is now the sole scheduler.\n', '    // WorkManagerScheduler (work-runtime-ktx:2.12.0 below) is now the sole scheduler.\n'),
          (GR, '    // 2.9.1 is compatible with compileSdk 35 + minSdk 24 (AGP/SDK uplift from U-003; minSdk 24 from U-068).\n',
               '    // 2.12.0 is compatible with compileSdk 37 + minSdk 24 (its AAR asks for compileSdk 35 or newer and minSdk 24; minSdk 24 from U-068, compileSdk 37 from U-072).\n')],
    'W-comment': [(MF, '            Verified: work-runtime-ktx:2.9.1 uses InitializationProvider (not the older\n', '            Verified: work-runtime-ktx:2.12.0 uses InitializationProvider (not the older\n')],
}
ORDER = ['R', 'A', 'P', 'C', 'L0', 'L', 'W', 'W-comment']
BLOBS = {}   # filled below: file -> blob at the start and after each increment that changes it
ASK, OLD, OFF = 'currentCoroutineContext().ensureActive()', 'coroutineContext.ensureActive()', 'if (false) currentCoroutineContext().ensureActive()'
S1 = '            while (cursors.hasNext()) {\n                %s\n'
S2 = '                    %s\n\n                    val item = msgs[currentRestoredItem]\n'
S3 = '                    %s\n\n                    val values = items[currentRestoredItem]\n'
EV = '            activity.repeatOnLifecycle(Lifecycle.State.%s) {\n                viewModel.events.collect { event ->\n'
WAIT = '        val waiting = infos.filter { it.state == WorkInfo.State.ENQUEUED || it.state == WorkInfo.State.BLOCKED }\n'
FAULTS = {'M-VM': (VM, '        store.clear()\n', '        // store.clear()\n'),
          'M-1a': (BW, S1 % ASK, S1 % OLD), 'M-1b': (BW, S1 % ASK, S1 % OFF), 'M-2a': (RW, S2 % ASK, S2 % OLD), 'M-2b': (RW, S2 % ASK, S2 % OFF),
          'M-3a': (RW, S3 % ASK, S3 % OLD), 'M-3b': (RW, S3 % ASK, S3 % OFF), 'M-L0': (FH, EV % 'STARTED', EV % 'CREATED'),
          'M-A31': (WS, WAIT, '        val waiting = infos.filter { it.state == WorkInfo.State.RUNNING }\n')}
LOOP, IMAP, CHK, CAP = 'BackupWorkerLoopCancellationTest', 'RestoreWorkerIntegrationTest', 'RestoreWorkerCheckpointTest', 'RestoreWorkerRetryCapTest'
ORD, STOP = 'AutoBackupOffOrderTest', 'MainActivityFlowCollectionStopTest'
F1 = {f'{LOOP}#backupCursors_cancelledAfterSecondAppend_stopsAtNextPass': r'expected: 2\s+but was\s*: 3'}
F2 = {f'{IMAP}#doWork_imapRestore_cancelledDuringSecondImport_stopsAtNextPass': r'expected: 2\s+but was\s*: 4',
      f'{IMAP}#doWork_imapRestore_cancelledDuringSecondImport_endsCancelledWithoutErrorLine': r'doWork\(\) ends by throwing a CancellationException[\s\S]*but was\s*: null',
      f'{CAP}#cancelledRun_atAttempt4_endsCancelled': r'end of the run at attempt 4\s+expected: cancelled\s+but was\s*: success'}
F3 = {f'{CHK}#executeRestoreWithValues_cancelledAfterThirdInsert_stopsAtNextPass': r'expected: 3\s+but was\s*: 5',
      f'{CHK}#executeRestoreWithValues_cancelledBeforeFirstPass_insertsNothing': r'expected: 0\s+but was\s*: 5',
      f'{CHK}#executeRestoreWithValues_cancelledAfterThirdInsert_endsCancelledWithoutErrorLine': r'ends by throwing a CancellationException[\s\S]*but was\s*: null'}
EXPECT = {'M-1a': F1, 'M-1b': F1, 'M-2a': F2, 'M-2b': F2, 'M-3a': F3, 'M-3b': F3,
          'M-L0': {f'{STOP}#events_reachTheScreenOnlyWhileItIsStarted': r'\(2\) events that reached the screen until after it was stopped'},
          'M-VM': {'MainViewModelTest#onCleared cancels viewModelScope preventing observer leak (BUG-005)': r'expected to be false'},
          'M-A31': {f'{ORD}#startBetweenTheReadingAndTheCancel_isStopped': r'the entry after its cancel[\s\S]*RUNNING, worker stopped: false',
                    f'{ORD}#startBeforeTheReading_isLeft_andFinishes': r'the entry that ran before the reading[\s\S]*CANCELLED, worker stopped: true',
                    f'{ORD}#cancelBeforeTheStart_theWorkerNeverRuns': r'the entry whose cancel came first[\s\S]*RUNNING'}}
P = 'com.zegoggles.smssync.'
CANC = [P + 'service.' + c for c in (LOOP, 'BackupWorkerCancelledRunTest', 'CancelBeforeUploadTest', IMAP, CHK, CAP)]
SETS = {'M-VM': [P + 'activity.MainViewModelTest'], 'M-L0': [P + 'activity.' + STOP], 'M-A31': [P + 'service.' + ORD]}
INTERNALS = [('U-067, U-074', [P + 'service.' + c for c in (LOOP, IMAP, CHK, 'BackupWorkerCancelledRunTest', 'WorkManagerCancelCollectorTest')]),
             ('U-069', [P + 'worker.BackupTriggerWorkerTest']), ('U-014, U-068', [P + 'service.WorkManagerSchedulerTest']),
             ('U-075', [P + 'service.BackupWorkerForegroundTest', P + 'service.RestoreWorkerForegroundTest']), ('U-076', [P + 'service.WorkManagerSchedulerRegularBootTest']),
             ('U-081', [P + 'service.BackupWorkerRetryCapTest', P + 'service.' + CAP]),
             ('U-083', [P + 'service.AutoBackupOffSwitchTest', P + 'service.AutoBackupOffRunTest', P + 'AppSettingsEventTest', P + 'service.RegularRegistrationTest', P + 'service.' + ORD]),
             ('U-086', [P + 'service.BackupsWaitTest', P + 'activity.WaitingBackupScreenTest']), ('BUG-045', [P + 'activity.FinishedRunScreenTest']),
             ('BUG-049, BUG-057', [P + 'mail.transport.HungConnectionTest', P + 'service.CancelBeforeUploadTest']),
             ('U-088', [P + 'mail.transport.RefusedKindsTest', P + 'mail.transport.RefusalTextTest', P + 'service.RefusedBackupResultTest', P + 'activity.RefusedBackupScreenTest']),
             ('U-089', [P + 'service.BackupFailureCountTest', P + 'service.BackupFailureNotificationTest', P + 'FailureNoticeSwitchOffTest']),
             ('BUG-005', [P + 'activity.MainViewModelTest']), ('U-073', [P + 'activity.' + STOP, P + 'service.RecordedWorkStateTest'])]
LATE = {P + 'activity.' + STOP, P + 'service.RecordedWorkStateTest'}   # not there before L0 and W
# --- the forecast of section 3. MOVES: "<group> <old>><new> <artifacts>", '!' = on the unit-test classpath only
MOVES = {
    'R': 'androidx.core 1.0.0-beta01>1.1.0 core-role',
    'A': 'androidx.annotation 1.8.1>1.11.0 annotation annotation-jvm',
    'P': 'androidx.activity ->1.5.1 activity-ktx; androidx.collection ->1.4.2 collection-ktx; androidx.customview 1.0.0>1.1.0 customview; androidx.fragment ->1.3.6 fragment-ktx; androidx.lifecycle ->2.6.2 lifecycle-livedata-core-ktx; androidx.preference 1.1.0>1.2.1 preference; androidx.savedstate ->1.2.1 savedstate-ktx; androidx.slidingpanelayout 1.0.0>1.2.0 slidingpanelayout; androidx.transition ->1.4.1 transition; androidx.window ->1.0.0 window',
    'C': 'org.jetbrains.kotlin 2.4.21>- kotlin-stdlib-common; org.jetbrains.kotlin 1.8.20>1.8.0 kotlin-stdlib-jdk7 kotlin-stdlib-jdk8; org.jetbrains.kotlinx 1.7.3>1.11.0 kotlinx-coroutines-android kotlinx-coroutines-bom kotlinx-coroutines-core kotlinx-coroutines-core-jvm !kotlinx-coroutines-test !kotlinx-coroutines-test-jvm',
    'L': 'androidx.annotation 1.3.1>1.4.0 annotation-experimental; androidx.collection 1.4.2>1.5.0 collection collection-jvm collection-ktx; androidx.core 1.9.0>1.13.1 core core-ktx; androidx.core ->1.0.0 core-viewtree; androidx.lifecycle 2.6.2>2.11.1 lifecycle-common lifecycle-livedata lifecycle-livedata-core lifecycle-livedata-core-ktx lifecycle-runtime lifecycle-runtime-ktx lifecycle-service lifecycle-viewmodel lifecycle-viewmodel-ktx lifecycle-viewmodel-savedstate; androidx.lifecycle ->2.11.1 lifecycle-common-jvm lifecycle-runtime-android lifecycle-runtime-ktx-android lifecycle-viewmodel-android lifecycle-viewmodel-savedstate-android; androidx.profileinstaller 1.3.0>1.4.0 profileinstaller; androidx.savedstate 1.2.1>1.4.0 savedstate savedstate-ktx; androidx.savedstate ->1.4.0 savedstate-android; org.jetbrains.kotlinx ->1.7.3 kotlinx-serialization-bom kotlinx-serialization-core kotlinx-serialization-core-jvm',
    'W': 'androidx.annotation 1.4.0>1.4.1 annotation-experimental; androidx.concurrent ->1.1.0 concurrent-futures-ktx; androidx.room 2.5.0>2.7.0 room-common room-runtime; androidx.room ->2.7.0 room-common-jvm room-runtime-android; androidx.room 2.5.0>- room-ktx; androidx.sqlite 2.3.0>2.5.0 sqlite sqlite-framework; androidx.sqlite ->2.5.0 sqlite-android sqlite-framework-android; androidx.tracing 1.0.0>1.2.0 tracing; androidx.tracing ->1.2.0 tracing-ktx; androidx.work 2.9.1>2.12.0 work-runtime work-runtime-ktx !work-testing; org.jetbrains.kotlin 1.8.0>- kotlin-stdlib-jdk7 kotlin-stdlib-jdk8',
}
EXTRA = {'P': ['androidx.collection:collection-ktx:1.1.0'], 'W': ['androidx.core:core:1.12.0']}       # on a compile classpath only
SYS = r'androidx\.work\.impl\.background\.systemalarm\.'
MANI = {'P': [r'^ADDED .*/uses-library\[androidx\.window\.(extensions|sidecar)\] .*required.: .false.', r"^\+ .*uses-library .*androidx\.window\.(extensions|sidecar).*"],
        'W': [r'^GONE .*(service|receiver)\[' + SYS + r'(SystemAlarmService|ConstraintProxyUpdateReceiver|ConstraintProxy\$\w+Proxy)\]', r'^GONE .*\[' + SYS + r'RescheduleReceiver\]/intent-filter/action\[android\.intent\.action\.(TIME_SET|TIMEZONE_CHANGED)\]$',
              r'^- .*' + SYS + r'(SystemAlarmService|ConstraintProxyUpdateReceiver|ConstraintProxy\$\w+Proxy|UpdateProxies)', r'^- receiver/intent-filter \{\}$',
              r'^- .*intent-filter/action .*(TIME_SET|TIMEZONE_CHANGED|ACTION_POWER_(DIS)?CONNECTED|BATTERY_(LOW|OKAY)|DEVICE_STORAGE_(LOW|OK)|CONNECTIVITY_CHANGE)']}
MARK, LIC = 'META-INF/androidx.%s.version', 'META-INF/androidx/%s/LICENSE.txt'
ENTRY = {'A': (['LIC annotation/annotation'], []), 'P': (['activity_activity-ktx', 'fragment_fragment-ktx', 'lifecycle_lifecycle-livedata-core-ktx', 'savedstate_savedstate-ktx', 'transition_transition', 'window_window'], []),
         'L': (['core_core-viewtree', 'LIC lifecycle/lifecycle-common', 'LIC collection/collection', 'LIC collection/collection-ktx'] + ['res/drawable/ic_call_' + n + '.xml' for n in ('answer', 'answer_low', 'answer_video', 'answer_video_low', 'decline', 'decline_low')]
               + ['res/drawable-hdpi-v4/notification_oversize_large_icon_bg.png', 'res/layout/ime_base_split_test_activity.xml', 'res/layout/ime_secondary_split_test_activity.xml'], []),
         'W': (['tracing_tracing-ktx', 'LIC room/room-common'], ['room_room-ktx'])}
# names R8 no longer keeps: a pattern, and how many; and what must keep its name (Android or a library starts it by name)
KEPT = {'L': (r'androidx\.(activity|fragment|lifecycle|savedstate)\.|dagger\.hilt\.android\.internal\.managers\.ViewComponentManager\$FragmentContextWrapper', 30),
        'W': (r'androidx\.work\.(impl\.background\.systemalarm\.(SystemAlarmService|ConstraintProxy)|ArrayCreatingInputMerger$|impl\.workers\.CombineContinuationsWorker$)', 9)}
BYNAME = r'com\.(zegoggles|fsck)\.|androidx\.work\.impl\.(background\.systemjob|foreground|diagnostics|utils\.ForceStop|background\.systemalarm\.RescheduleReceiver)|androidx\.room\.MultiInstance|androidx\.core\.app\.CoreComponentFactory|androidx\.profileinstaller\.'
ELEMENTS = {'P': 2, 'W': -21}                                      # elements of the manifest, more or fewer
BADRULE = r'\+ (-dont(shrink|obfuscate|optimize)\b|-keep\S* class \*{1,2}( *\{.*)?$)|[-+] .*(com\.(zegoggles|fsck)\.|' + BYNAME + ')'      # new or lost
RULES = {   # the changed lines of each section; '- ' gone, '+ ' new
    'A': {
        'jar-rules:lib/META-INF/proguard/androidx-annotations.pro': [
            '- -keepclassmembers,allowobfuscation class * {', '+ -keepclassmembers,allowobfuscation,allowshrinking class * {', '+ @androidx.annotation.DoNotInline <fields>;'],
    },
    'P': {
        'lib:window/proguard.txt': [
            '+ -if class androidx.window.layout.SidecarCompat {', '+ public setExtensionCallback(androidx.window.layout.ExtensionInterfaceCompat$ExtensionCallbackInterface);', '+ }', '+ }',
            '+ -keep class androidx.window.layout.SidecarCompat$TranslatingCallback,', '+ androidx.window.layout.SidecarCompat$DistinctSidecarElementCallback {',
            '+ public onDeviceStateChanged(androidx.window.sidecar.SidecarDeviceState);',
            '+ public onWindowLayoutChanged(android.os.IBinder, androidx.window.sidecar.SidecarWindowLayoutInfo);'],
        'lib:transition/proguard.txt': [
            '+ -keepclassmembers class androidx.transition.ChangeBounds$* extends android.animation.AnimatorListenerAdapter {', '+ androidx.transition.ChangeBounds$ViewBounds mViewBounds;',
            '+ }'],
    },
    'C': {
        'jar-rules:lib/META-INF/com.android.tools/r8/coroutines.pro': [
            '+ }', '+ }', '+ -keepclassmembers class kotlinx.coroutines.flow.ReadonlySharedFlow {', '+ kotlinx.coroutines.Job job;', '+ kotlinx.coroutines.Job job;',
            '+ -keepclassmembers class kotlinx.coroutines.flow.ReadonlyStateFlow {'],
    },
    'L': {
        'lib:lifecycle-runtime/proguard.txt': [
            '- -keep !interface * implements androidx.lifecycle.LifecycleObserver {', '+ -keepclasseswithmembers,allowobfuscation public class androidx.lifecycle.ReportFragment {',
            '+ public <init>();'],
        'jar-rules:lib/META-INF/com.android.tools/r8/kotlinx-serialization-common.pro': [
            '+ -if @kotlinx.serialization.Serializable class **', '+ -keepclassmembers class <1> {', '+ -keepclassmembers class <1> {', '+ static <1>$Companion Companion;', '+ }', '+ }',
            '+ }', '+ }', '+ }', '+ }', '+ -if @kotlinx.serialization.Serializable class ** {', '+ -if @kotlinx.serialization.Serializable class ** {', '+ static **$* *;',
            '+ -keepclassmembers class <2>$<3> {', '+ kotlinx.serialization.KSerializer serializer(...);', '+ kotlinx.serialization.KSerializer serializer(...);',
            '+ public static ** INSTANCE;', '+ public static <1> INSTANCE;', '+ -keepattributes RuntimeVisibleAnnotations,AnnotationDefault', '+ -dontnote kotlinx.serialization.**',
            '+ -dontwarn kotlinx.serialization.internal.ClassValueReferences', '+ -keepclassmembers public class **$$serializer {', '+ private ** descriptor;'],
        'jar-rules:lib/META-INF/com.android.tools/r8/kotlinx-serialization-r8.pro': [
            '+ -if @kotlinx.serialization.Serializable class **', '+ -keep, allowshrinking, allowoptimization, allowobfuscation, allowaccessmodification class <1>'],
    },
    'W': {
        'lib:work-runtime/proguard.txt': [
            '- -keep class * extends androidx.work.Worker', '- -keep class * extends androidx.work.InputMerger', '- -keep public class * extends androidx.work.ListenableWorker {',
            '+ -keepnames class * extends androidx.work.ListenableWorker', '+ -keepclassmembers public class * extends androidx.work.ListenableWorker {',
            '+ -keepnames class * extends androidx.work.InputMerger', '+ -keepclassmembers class * extends androidx.work.InputMerger { void <init>(); }'],
        'lib:room-runtime/proguard.txt': [
            '- -keep class * extends androidx.room.RoomDatabase', '+ -keep class * extends androidx.room.RoomDatabase { void <init>(); }', '+ -dontwarn androidx.lifecycle.LiveData'],
        'lib:tracing/proguard.txt': [
            '+ -keepclassmembernames,allowobfuscation,allowshrinking class androidx.tracing.TraceApi* {', '+ <methods>;', '+ }'],
        'aapt:aapt_rules.txt': [
            '- -keep class androidx.work.impl.background.systemalarm.ConstraintProxy$BatteryChargingProxy { <init>(); }',
            '- -keep class androidx.work.impl.background.systemalarm.ConstraintProxy$BatteryNotLowProxy { <init>(); }',
            '- -keep class androidx.work.impl.background.systemalarm.ConstraintProxy$NetworkStateProxy { <init>(); }',
            '- -keep class androidx.work.impl.background.systemalarm.ConstraintProxy$StorageNotLowProxy { <init>(); }',
            '- -keep class androidx.work.impl.background.systemalarm.ConstraintProxyUpdateReceiver { <init>(); }',
            '- -keep class androidx.work.impl.background.systemalarm.SystemAlarmService { <init>(); }'],
    },
}
bad = []
def moves(k):                                                      # coordinate -> (old, new, on the test classpath only)
    d = {}
    for part in filter(None, MOVES.get(k, '').split('; ')):
        g, v, *names = part.split(' '); o, n = v.split('>')
        for a in names: d[g + ':' + a.lstrip('!')] = (o or '-', n, a[0] == '!')
    return d
def tell(k, line, ok, stop=False): print(line + ('' if k == '-' else '  [as forecast]' if ok else '  [STOP]' if stop else '  [NOT-FORECAST]'))

def read(p):
    b = open(p, 'rb').read(); return b.decode('utf-8').replace('\r\n', '\n'), b'\r\n' in b
def write(p, text, crlf): os.makedirs(os.path.dirname(p) or '.', exist_ok=True); open(p, 'wb').write((text.replace('\n', '\r\n') if crlf else text).encode('utf-8'))
def blob(p): d = read(p)[0].encode('utf-8'); return hashlib.sha1(b'blob %d\x00' % len(d) + d).hexdigest()
def swap(p, old, new):
    text, crlf = read(p); n = text.count(old)
    if n != 1: bad.append(f'{p}: the old text occurs {n} times'); return False
    write(p, text.replace(old, new), crlf); return True
def cases(folder):
    out = {}
    for f in sorted(glob.glob(folder + '/TEST-*.xml')):
        for c in ET.parse(f).getroot().iter('testcase'):
            x = next((e for e in (c.find('failure'), c.find('error')) if e is not None), None)
            out[(c.get('classname'), c.get('name'))] = ('skip', '') if c.find('skipped') is not None else ('pass', '') if x is None else ('fail', (x.get('message') or '') + '\n' + (x.text or ''))
    return out
def short(k): return k[0].split('.')[-1] + '#' + k[1]
def say(line, log): print(line); open(log, 'a', encoding='utf-8', newline='\n').write(line + '\n')
def stamp(): return time.strftime('%Y-%m-%dT%H:%M:%SZ', time.gmtime())
def check(step):
    for p, rows in BLOBS.items():
        want = [b for s, b in rows if s == 'start' or step != 'start' and ORDER.index(s) <= ORDER.index(step)][-1]
        print('ok ' if blob(p) == want else 'BAD', blob(p), p)
        if blob(p) != want: bad.append(p + ' is not in the state ' + step)

BLOBS.update({
    GR: [('start', '82cc027eb313c39f774b33c440972c0ef26ecd74'), ('R', '7d1f4fe000691ffc4565b381dba21f3dbea61c4d'), ('A', 'c7578e974f981235301774d8f901d9dea86ab89f'), ('P', 'b5fd7d71bb7c504c3a9a75f69c3ecf1de218709d'),
         ('C', '4b59370fa205dd57bb9a65397f8e8dd0c4059ac5'), ('L', '60cbfbfd4e9916bb842813dc1af299d86bc53dbc'), ('W', '990bc839e25688303dfd5e0bfbfd999cd97a1a66')],
    VG: [('start', '6eaf1978ea09590eb0908023165e348cb8d41fab'), ('A', 'bbe105fd1d713bba8688f1edf844f4e310860fd2')],
    MF: [('start', 'c1f18f623687594ded974bed3f499c321c42389b'), ('W-comment', '20ca42466b83c3b31a2511d944218c76b8f320e8')],
    VM: [('start', 'e678679b790df7124d35f56609158c5b2dd8a2ef'), ('L0', '9e641fd55340929d11064ebe0d0ea1538ca44d52')],
    BW: [('start', '1e210b04a27696862efbe773d723b06958df57c2')], RW: [('start', 'b5b89f3789c4f2fb08d4bf072045d66cb4dc213e')],
    FH: [('start', 'e1c812f49a0c8a32a30edd9e1b3b3a42b952c74f')], WS: [('start', '352de240704597caf7ea55f7667bda053d0708e8')],
})
if len(sys.argv) < 2 or sys.argv[1] in ('-h', '--help'): sys.exit(__doc__)
mode, a = sys.argv[1], sys.argv[2:]
if mode == 'edit':
    todo = EDITS[a[0]]
    if all(blob(p) == dict(BLOBS[p])[a[0]] for p, _, _ in todo): [print('is there already', blob(p), p) for p in dict.fromkeys(p for p, _, _ in todo)]
    elif all(read(p)[0].count(o) == 1 for p, o, _ in todo):        # all or nothing
        for p, o, n in todo: swap(p, o, n)
        for p in dict.fromkeys(p for p, _, _ in todo): print('edited', blob(p), p)
    else: bad.append('an old text does not occur exactly once; nothing was written')
elif mode == 'state': check(a[0])
elif mode == 'tests':
    plan = read(a[0])[0]
    for step, name, path in (('L0', 'F-1', T + 'activity/' + STOP + '.kt'), ('W', 'F-2', T + 'service/RecordedWorkStateTest.kt')):
        if step != a[1]: continue
        m = re.search(r'^#### ' + name + r' .*?^`{3}kotlin\n(.*?)^`{3}$', plan, re.S | re.M)
        if os.path.exists(path): print('is there already', blob(path), path) if read(path)[0] == m[1] else bad.append(path + ' is there with another text')
        else: write(path, m[1], False); print('written', blob(path), path)
elif mode in ('inject', 'restore'):
    i, keep, log = a; p, old, new = FAULTS[i]; copy = os.path.join(keep, i + '-' + os.path.basename(p))
    if mode == 'inject':
        if os.path.exists(copy): bad.append('a copy of ' + i + ' is there: restore first')
        elif read(p)[0].count(old) != 1: bad.append(f'{i}: the old text does not occur exactly once; nothing was changed')
        else:
            os.makedirs(keep, exist_ok=True); shutil.copyfile(p, copy); say(f'### {i} APPLYING {stamp()}\n- file: {p}; blob before: {blob(p)}', log)
            swap(p, old, new); say(f'- blob with the fault: {blob(p)}; expected to fail: {"; ".join(EXPECT[i])}', log); print('APPLIED', i)
    elif not os.path.exists(copy): bad.append('no copy of ' + i)
    else:
        want = blob(copy); shutil.copyfile(copy, p); ok = blob(p) == want and open(p, 'rb').read() == open(copy, 'rb').read()
        say(f'- restored: {stamp()} blob {blob(p)} {"ok" if ok else "DIFFERS"}', log); os.remove(copy) if ok else bad.append('the restored file differs')
elif mode in ('judge', 'suite'):
    c = cases(a[1] if mode == 'judge' else a[0]); failed = {short(k): v[1] for k, v in c.items() if v[0] == 'fail'}
    want = EXPECT[a[0]] if mode == 'judge' else {}
    if not c: bad.append('no test result: not conclusive')
    if mode == 'judge' and re.search(r'^e: |\.java:\d+: error: ', open(a[2], encoding='utf-8', errors='replace').read(), re.M): bad.append('the fault did not compile: not conclusive')
    for n in sorted(set(want) | set(failed)):
        v = 'NOT-EXPECTED' if n not in want else 'PASSED' if n not in failed else 'as-expected' if re.search(want[n], failed[n]) else 'OTHER-MESSAGE'
        print(v, n, ' '.join(failed.get(n, '').split())[:260])
        if v != 'as-expected': bad.append(v + ' ' + n)
    if mode == 'judge': print('SET', ' '.join(f"{k.split('.')[-1]}={sum(v[0] == 'pass' for x, v in c.items() if x[0] == k)}/{sum(x[0] == k for x in c)}" for k in sorted({x[0] for x in c})))
    n = collections.Counter(v[0] for v in c.values()); print(f"RESULT {a[0] if mode == 'judge' else 'suite'} cases={len(c)} failed={n['fail']} skipped={n['skip']} {'NOT CONCLUSIVE' if not c or 'the fault did not compile: not conclusive' in bad else 'matches' if not bad else 'DOES NOT MATCH'}")
elif mode == 'classes':
    print(' '.join('--tests ' + c for c in (SETS.get(a[0]) or ([c for _, cs in INTERNALS for c in cs] if a[0] == 'INTERNALS' else CANC)))); sys.exit(0)
elif mode == 'ac23':
    c = cases(a[0])
    for who, names in INTERNALS:
        for n in names:
            v = collections.Counter(x[0] for k, x in c.items() if k[0] == n); total = sum(v.values())
            print(f"{who}: {n[len(P):]} tests={total} failed={v['fail']} skipped={v['skip']}")
            if v['fail'] or (not total and n not in LATE): bad.append(n + (' has failures' if v['fail'] else ' has no result: not conclusive'))
elif mode == 'coords':
    def table(p):
        d = collections.defaultdict(set)
        for l in read(p)[0].split('\n'):
            if l.count(':') == 2: g, n, v = l.split(':'); d[g + ':' + n].add(v)
        return d
    x, y = table(a[0]), table(a[1]); test = a[3:] == ['test']; f = {k: v for k, v in moves(a[2]).items() if test or not v[2]}; seen = set()
    if not x or not y: bad.append('an input is empty')
    for k in sorted(set(x) | set(y)):
        if x.get(k) != y.get(k):
            o, n = ('/'.join(sorted(s.get(k, ()))) or '-' for s in (x, y)); w = f.get(k); seen.add(k)
            tell(a[2], ' '.join(('ADDED' if k not in x else 'GONE' if k not in y else 'MOVED', k, o, '->', n)), w is not None and w[1] == n and (test or w[0] == o))
    for k in sorted(set(f) - seen): print('FORECAST-NOT-SEEN', k, *f[k][:2], '  [NOT-FORECAST]')
    print(f'coordinates {len(x)} -> {len(y)}')
elif mode == 'comps':
    N = '{https://schema.gradle.org/dependency-verification}'; k = a[0]
    old = {(c.get('group'), c.get('name'), c.get('version')) for c in ET.parse(a[1]).getroot().iter(N + 'component')}; new = {tuple(l.split(':')) for l in read(a[2])[0].split('\n') if l}
    want = {tuple(c.split(':')) + (v[1],) for c, v in moves(k).items() if v[1] != '-'} | {tuple(e.split(':')) for e in EXTRA.get(k, [])}; want = {w for w in want if w not in old}
    fam = {w[:2] for w in want} | {(w[0],) for w in want}
    for c in sorted(new - want): print('OTHER', ':'.join(c), '(a version of a raised library)' if c[:2] in fam else '(a BOM or parent)' if re.search(r'-(bom|parent)$|^oss-parent$', c[1]) else '(same group as a raised library)' if c[:1] in fam else '(FOREIGN)')
    for c in sorted(want - new): print('FORECAST-NOT-SEEN', ':'.join(c))
    print(f'added {len(new)}, forecast {len(want)}, both {len(new & want)}')
elif mode == 'manifest':
    N = '{http://schemas.android.com/apk/res/android}'
    def rows(p):
        out = collections.defaultdict(list)
        def walk(e, path):
            here = path + '/' + e.tag + (f"[{e.get(N + 'name')}]" if e.get(N + 'name') else ''); out[here].append(tuple(sorted((k.replace(N, ''), v) for k, v in e.attrib.items())))
            for s in e: walk(s, here)
        walk(ET.parse(p).getroot(), ''); return out
    x, y = rows(a[0]), rows(a[1])
    for k in sorted(set(x) | set(y)):
        l = 'GONE ' + k if k not in y else f'ADDED {k} {dict(y[k][0])}' if k not in x else f'CHANGED {k} {sorted(set(x[k][0]) ^ set(y[k][0]))}' if sorted(x[k]) != sorted(y[k]) else ''
        if l: tell(a[2], l, any(re.search(p, l) for p in MANI.get(a[2], [])), True)
    n, m = (sum(map(len, s.values())) for s in (x, y)); tell(a[2], f'elements {n} -> {m}', m - n == ELEMENTS.get(a[2], 0))
elif mode == 'packaged':
    def rows(p):                                                   # one row for each element: its path of tags, its name, its attributes
        out, path = [], []
        for l in read(p)[0].split('\n'):
            m = re.match(r'( *)E: (\S+)', l); n = re.match(r' *A: (\S+?)(?:\(0x[0-9a-f]+\))?=(.*)', l)
            if m: path = [q for q in path if q[0] < len(m[1])] + [(len(m[1]), m[2])]; out.append(['/'.join(q[1] for q in path[-2:]), {}])
            elif n and out: out[-1][1][n[1].split(':')[-1].split('/')[-1]] = re.sub(r' \(Raw.*', '', n[2])
        return collections.Counter(f"{k} {json.dumps(v, sort_keys=True)}" for k, v in out)
    def ids(p): return dict(re.findall(r'^\s*resource (0x[0-9a-f]{8}) (\S+)', read(p)[0], re.M))
    def named(c, i): return collections.Counter(re.sub(r'@(0x7f[0-9a-f]{6})', lambda m: '@' + i.get(m[1], m[1]), k) for k in c.elements())
    x, y = rows(a[0]), rows(a[1]); i, j = ids(a[2]), ids(a[3])
    if not x or not y or not i or not j: bad.append('an input is empty')
    raw = sum((x - y).values()); x, y = named(x, i), named(y, j); print(f'rows that differ {raw} by number, {sum((x - y).values())} by name')
    for s, c in (('-', x - y), ('+', y - x)):
        for k in sorted(c.elements()): tell(a[4], s + ' ' + k, any(re.search(p, s + ' ' + k) for p in MANI.get(a[4], [])), True)
    n, m = sum(x.values()), sum(y.values()); tell(a[4], f'elements {n} -> {m}', m - n == ELEMENTS.get(a[4], 0))
elif mode == 'entries':
    x, y = (set(filter(None, read(p)[0].split('\n'))) for p in a[1:3]); k = a[3]
    plus, minus = ({LIC % e[4:] if e.startswith('LIC ') else e if e.startswith('res/') else MARK % e for e in s} for s in ENTRY.get(k, ((), ())))
    if not x or not y: bad.append('an input is empty')
    n = lambda s: sum(e.startswith('res/') for e in s)
    hashed = a[0] == 'release'                                     # there the names under res/ are shortened: only their number says something
    for s, d, f in (('-', x - y, minus), ('+', y - x, plus)):
        for e in sorted(d):
            if hashed and e.startswith('res/'): continue
            kind = 'service file, its name is R8\'s' if hashed and re.match(r'META-INF/services/[\w-]{1,3}$', e) else 'number of dex files' if re.match(r'classes\d*\.dex$', e) else ''
            tell(k, f'{s} {e}' + (f' ({kind})' if kind else ''), e in f or bool(kind), not re.match(r'res/|META-INF/[^/]+\.version$|META-INF/.*LICENSE\.txt$|META-INF/services/', e))
    for e in sorted((plus - y) | (minus & y)):
        if not (hashed and e.startswith('res/')): print('forecast, not seen:', e)
    if hashed and n(x) != n(y): tell(k, f'res/ files {n(x)} -> {n(y)}', n(y) - n(x) == n(plus))
    print(f'entries {len(x)} -> {len(y)}, res/ {n(x)} -> {n(y)}')
elif mode == 'kept':
    x, y = (set(filter(None, read(p)[0].split('\n'))) for p in a[:2]); pat, num = KEPT.get(a[2], (None, 0))
    if not x or not y: bad.append('an input is empty')
    for e in sorted(x - y): tell(a[2], '- ' + e, bool(pat and re.match(pat, e)) and not re.match(BYNAME, e), bool(re.match(BYNAME, e)))
    for e in sorted(y - x): tell(a[2], '+ ' + e, False)
    tell(a[2], f'kept names {len(x)} -> {len(y)}: {len(y - x)} new, {len(x - y)} gone, forecast 0 and {num}', (len(y - x), len(x - y)) == (0, num))
elif mode == 'rules':
    def secs(p):
        d, cur = collections.defaultdict(list), None
        for l in read(p)[0].split('\n'):
            if l.startswith('=== '): cur = l[4:]; d[cur]
            elif cur is not None and l.strip(): d[cur].append(l.strip())
        return d
    x, y = secs(a[0]), secs(a[1]); want = RULES.get(a[2], {})
    if not x or not y: bad.append('an input is empty')
    for s in sorted(set(x) | set(y) | set(want)):
        o, n = collections.Counter(x.get(s, [])), collections.Counter(y.get(s, [])); f = collections.Counter(want.get(s, []))
        d = ['- ' + l for l in (o - n).elements()] + ['+ ' + l for l in (n - o).elements()]; notes = [l for l in d if l[2] == '#']; d = [l for l in d if l[2] != '#']
        if (s in x) == (s in y) and not d and not notes and not f: continue
        print('NEW' if s not in x else 'GONE' if s not in y else 'CHANGED' if d else 'comments' if notes else 'same', s, f'({len(notes)} comment lines)' if notes else '')
        if (s in x) != (s in y): tell(a[2], '  section ' + ('new' if s in y else 'gone'), s in want and s in y)
        for l in d: ok = f[l] > 0; f[l] -= ok; tell(a[2], '  ' + l, ok, bool(re.match(BADRULE, l)))
        if a[2] != '-':
            for l in sorted((+f).elements()): print('FORECAST-NOT-SEEN', s, l, '  [NOT-FORECAST]')
elif mode == 'verdict':
    t = read(a[0])[0].split('\n'); s = [l for l in t if l.endswith('[STOP]')]; n = [l for l in t if l.endswith('[NOT-FORECAST]')]
    b = [l for l in t if l.startswith(('Traceback', 'STOP ')) or re.match(r'(?!cov-diff)[a-z]+-exit=(?!0$)', l)]; parts = sum(bool(re.match(r'(manifest|packaged|entries|coords|kept|rules|names)-exit=0$', l)) for l in t)
    print(f"VERDICT as-forecast={sum(l.endswith('[as forecast]') for l in t)} not-forecast={len(n)} stop={len(s)} broken={len(b)} parts={parts}/12"); [print(' ', l) for l in s + n + b]
    if b or parts != 12: bad.append('a comparison broke or is missing: row D11')
elif mode == 'lint':
    def rows(p): return collections.Counter((i.get('id'), i.get('severity'), ' '.join(i.get('message').split())) for i in ET.parse(p).getroot().iter('issue') if not i.get('id').startswith('LintBaseline'))
    x, y = rows(a[0]), rows(a[1])
    for k in sorted((y - x).elements()): print('NEW', *k)
    for k in sorted((x - y).elements()): print('GONE', *k)
    print(f'findings {sum(x.values())} -> {sum(y.values())}')
elif mode == 'names':
    def table(p): return dict(re.findall(r'^((?:com\.zegoggles\.smssync|com\.fsck\.k9)\.[^ ]+) -> ([^ ]+):$', read(p)[0], re.M))
    x, y = table(a[0]), table(a[1]); moved = 0
    if not x or not y: bad.append('an input is empty')
    for k in sorted(set(x) | set(y)):
        if k not in y: print('GONE', k, ' [STOP]')
        elif k not in x: print('NEW', k, ' [STOP]')
        elif x[k] != y[k]:
            if x[k] == k or y[k] == k: print('KEPT-NAME-LOST' if x[k] == k else 'KEPT-NAME-GAINED', k, y[k], ' [STOP]' if x[k] == k else '')
            else: moved += 1
    print(f'classes {len(x)} -> {len(y)}; another short name: {moved}')
elif mode == 'ctx':
    w = [l for l in open(a[0], encoding='utf-8', errors='replace') if l.startswith('w: ')]; hit = [l for l in w if 'coroutineContext' in l and re.search(r'(Backup|Restore)Worker\.kt', l)]
    print(f'kotlin-warnings={len(w)} coroutineContext-in-the-workers={len(hit)}')
    if not w: print('ctx=BLIND'); sys.exit(2)
    if hit: bad.append('a Kotlin warning names coroutineContext in a worker')
elif mode == 'wm':
    pat = r'(has|have) been deprecated|scheduled to be removed|is (now )?deprecated and|has deprecated support|no longer supported|Deprecated Gradle features'
    def norm(l): return re.sub(r'\s+', ' ', re.sub(r"[A-Za-z]:[\\/][^\s'\"]*[\\/]", '', re.sub(r' Consult the upgrading guide.*', '', l))).strip()
    c = collections.Counter(norm(l) for l in open(a[0], encoding='utf-8', errors='replace') if re.search(pat, l) and not l.startswith('    '))   # four blanks: the text of a compiler's warning
    c.update('Problem: ' + norm(l) for l in open(a[0], encoding='utf-8', errors='replace') if l.startswith('Problem found: ') and 'Kotlin compiler' not in l)
    rows = [f'{n} {l}' for l, n in sorted(c.items())]; n = sum(v for l, v in c.items() if 'Properties should be assigned using' in l)
    head = [l for l in read(a[1])[0].split('\n') if l.startswith('state ')] if os.path.exists(a[1]) else []
    write(a[1], '\n'.join(head + rows) + '\n', False); print(f'gradle-warnings={sum(c.values())} kinds={len(c)} assignments={n}')
    if len(a) > 2:
        old = {l for l in read(a[2])[0].split('\n') if re.match(r'\d+ ', l)}
        if not old: bad.append('the previous record is empty')
        for l in sorted(set(rows) - old): print('NEW', l)
        for l in sorted(old - set(rows)): print('GONE', l)
    if not n: bad.append('BLIND: not one of the known deprecations of the build files: this log is not one of a run with --warning-mode all')
elif mode in ('published', 'complete'):
    import urllib.request, urllib.error
    report = [l for l in read(a[2])[0].split('\n') if l] if os.path.exists(a[2]) else []; last = report[-1] if report else ''; rows = [l for l in report if not l.startswith('COMPLETE')]
    if mode == 'published' and report: write(a[2], '\n'.join(rows) + '\n', False)      # from here on the report is unfinished, whatever happens
    N = '{https://schema.gradle.org/dependency-verification}'; HOME = os.path.join(os.path.expanduser('~'), '.gradle/caches/modules-2/files-2.1')
    HOST = {'google': 'https://dl.google.com/dl/android/maven2/', 'central': 'https://repo.maven.apache.org/maven2/'}
    def table(p): return {(c.get('group'), c.get('name'), c.get('version'), f.get('name')): {h.get('value') for h in f.iter(N + 'sha256')} for c in ET.parse(p).getroot().iter(N + 'component') for f in c.findall(N + 'artifact')}
    x, y = table(a[0]), table(a[1]); todo = [k for k in sorted(y) if y[k] != x.get(k)]
    if mode == 'complete':
        need = sorted((f'{g}:{n}:{v}', f, '/'.join(sorted(y[g, n, v, f]))) for g, n, v, f in todo); have = sorted(tuple(l.split('\t')[:3]) for l in rows); res = collections.Counter(l.split('\t')[-1] for l in rows)
        if not report: bad.append('there is no report, or it is empty')
        elif not last.startswith('COMPLETE\t'): bad.append('the report has no last line COMPLETE: the comparison was cut off, or did not end well')
        elif last.split('\t')[1] != 'vm=' + blob(a[1]): bad.append('the report was made for another state of the file')
        if not need: bad.append('nothing was added')
        if need != have: bad.append(f'added files without a line {len(set(need) - set(have))}, lines without an added file {len(set(have) - set(need))}')
        if set(res) - {'equal', 'not-published'}: bad.append('results that hold a commit back: ' + ', '.join(sorted(set(res) - {'equal', 'not-published'})))
        if not res['equal']: bad.append('no file was equal: nothing was compared')
        print(f"compared {len(rows)} of {len(need)}, equal {res['equal']}"); [print('not published, listed:', *l.split('\t')[:2]) for l in rows if l.endswith('\tnot-published')]
        print('complete-exit=%d' % bool(bad)); [print('STOP', b) for b in bad]; sys.exit(bool(bad))
    done = {tuple(l.split('\t')[:3]): l for l in rows if l.endswith('\tequal')}   # a second call asks only for the rest
    out, shut = [], set()
    def ask(host, path):
        time.sleep(1)
        try:
            r = urllib.request.urlopen(urllib.request.Request(HOST[host] + path, headers={'User-Agent': 'checksum-check'}), timeout=60).read(400).decode('ascii', 'replace').split()[0].lower()
            if re.fullmatch('[0-9a-f]{%d}' % {'sha1': 40, 'sha256': 64, 'sha512': 128}[path.rsplit('.', 1)[1]], r): return r
            print('FAULT the answer is no checksum', host, path); return False
        except urllib.error.HTTPError as e:
            if e.code in (403, 429): shut.add(host); print('REFUSED', host, e.code)
            elif e.code != 404: print('FAULT HTTP', e.code, host, path); return False
        except (OSError, IndexError) as e: print('FAULT', type(e).__name__, host, path); return False
        return None
    def cached(g, n, v, f, want):                                  # the file in the local cache whose SHA-256 is the entry
        for p in glob.glob(os.path.join(HOME, g, n, v, '*', '*')):
            b = open(p, 'rb').read()
            if hashlib.sha256(b).hexdigest() in want: return b
    def url(g, n, v, f):                                           # a module file can publish a file under another path
        for p in glob.glob(os.path.join(HOME, g, n, v, '*', n + '-' + v + '.module')):
            for var in json.load(open(p, encoding='utf-8'))['variants']:
                for e in var.get('files', []):
                    if e['name'] == f: return e['url']
        return f if f.startswith(n + '-' + v) or f.endswith(('.pom', '.module')) else n + '-' + v + os.path.splitext(f)[1]
    for k in todo:
        g, n, v, f = k; c = f'{g}:{n}:{v}'
        s = '/'.join(sorted(y[k])); old = done.get((c, f, s))
        if old: out.append(old); continue
        order = ['google', 'central'] if re.match(r'androidx\.|com\.android\.|com\.google\.(android|testing\.platform)', g) else ['central', 'google']; res = None
        for host in order:
            if host in shut: res = ('-', '-', 'not-asked'); continue
            path = os.path.normpath('/'.join((g.replace('.', '/'), n, v, url(g, n, v, f)))).replace('\\', '/')
            for kind in ('sha256', 'sha512', 'sha1'):
                p = ask(host, path + '.' + kind)
                if host in shut or p is False: res = ('-', '-', 'not-asked'); break
                if p:
                    if kind == 'sha256': ok = p in y[k]
                    else: b = cached(g, n, v, f, y[k]); ok = None if b is None else hashlib.new(kind, b).hexdigest() == p
                    res = (host, kind, 'equal' if ok else 'no-cached-file' if ok is None else 'DIFFERENT'); break
            if res and res[2] != 'not-asked': break
        out.append('\t'.join((c, f, s) + (res or ('-', '-', 'not-published'))))
        write(a[2], '\n'.join(out) + '\n', False)                  # after each file: an interrupted call loses nothing
    write(a[2], '\n'.join(out) + '\n', False); q = collections.Counter(l.split('\t')[-1] for l in out)
    print('PUBLISHED files=%d ' % len(todo) + ' '.join(f'{w}={q[w]}' for w in ('equal', 'DIFFERENT', 'not-published', 'no-cached-file', 'not-asked')))
    for l in out:
        if not l.endswith('\tequal'): print(' ', l)
    if q['DIFFERENT']: bad.append('a checksum is not the published one')
    if q['not-asked']: bad.append('not every file was compared: a host has refused, or a request failed')
    if not todo: bad.append('nothing was added')
    elif not q['equal']: bad.append('no file was equal: nothing was compared')
    if q['no-cached-file']: bad.append('a file could not be compared: the local cache does not hold it')
    if not bad: write(a[2], '\n'.join(out + ['\t'.join(('COMPLETE', 'vm=' + blob(a[1]), f'files={len(out)}'))]) + '\n', False)
elif mode == 'aar':
    g, n, v = a[0].split('/'); f = glob.glob(os.path.join(os.path.expanduser('~'), '.gradle/caches/modules-2/files-2.1', g, n, v, '*', '*.aar'))
    if len(f) != 1: sys.exit(f'aar=STOP {len(f)} files')
    z = zipfile.ZipFile(f[0]); print(os.path.basename(f[0]), 'sha256', hashlib.sha256(open(f[0], 'rb').read()).hexdigest())
    for e in ET.fromstring(z.read('AndroidManifest.xml')).iter():
        if e.tag in ('provider', 'service', 'receiver', 'uses-permission', 'uses-library', 'meta-data', 'uses-sdk'): print(e.tag, {k.split('}')[-1]: w for k, w in e.attrib.items() if 'tools' not in k})
elif mode == 'db':
    import sqlite3
    st = {0: 'ENQUEUED', 1: 'RUNNING', 2: 'SUCCEEDED', 3: 'FAILED', 4: 'BLOCKED', 5: 'CANCELLED'}
    try:
        con = sqlite3.connect(os.path.join(a[0], 'androidx.work.workdb')); v, n = con.execute('PRAGMA user_version').fetchone()[0], 0
        for r in con.execute('SELECT n.name, substr(s.id,1,8), s.state, s.interval_duration, s.period_count, s.generation, s.run_attempt_count, s.last_enqueue_time, s.stop_reason, s.worker_class_name FROM workname n JOIN workspec s ON s.id = n.work_spec_id ORDER BY s.last_enqueue_time'):
            n += 1; print(f"ENTRY name={r[0]} id8={r[1]} state={st.get(r[2], r[2])} periodic={'yes' if r[3] else 'no'} period_count={r[4]} generation={r[5]} run_attempts={r[6]} last_enqueue_ms={r[7]} stop_reason={r[8]} worker={r[9].split('.')[-1]}")
        con.close(); print(f'SUMMARY user_version={v} entries={n}')
    except sqlite3.Error as e: bad.append('database not readable: ' + type(e).__name__)
else: sys.exit(__doc__)
for b in bad: print('STOP', b)
print(f'{mode}-exit={1 if bad else 0}'); sys.exit(1 if bad else 0)
