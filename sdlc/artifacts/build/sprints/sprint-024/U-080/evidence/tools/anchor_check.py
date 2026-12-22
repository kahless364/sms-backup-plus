"""U-080: count each old text of the plan in the working tree (CRLF read as LF).
usage (from the repository root): python -I -X utf8 anchor_check.py
Exit 0 only if every text occurs the expected number of times."""
import sys
A = 'app/src/%s/java/com/zegoggles/smssync/'
OV = A % 'test' + 'service/LateVisibleSmsOverlapAndGuardsTest.kt'
FX = A % 'test' + 'service/LateVisibleSmsFixtures.kt'
SW = A % 'main' + 'preferences/SmsBackupWindow.java'
DT = A % 'main' + 'preferences/DataTypePreferences.java'
CHECKS = [
    ('E1', OV, """ * U-070: SharedPreferences held in memory, for the lock test. As in the platform's class, each read
 * and each commit() is atomic and visible to every thread; a read followed by a commit is not.
 * Listeners are never called.
 */
private class InMemorySharedPreferences : SharedPreferences {
""", 1),
    ('harness', FX, "    fun backup(transport: MailTransport, skip: Boolean = false, sharedPreferences: SharedPreferences? = null,\n", 1),
    ('harness-use', FX, "if (sharedPreferences != null) Preferences(appContext, sharedPreferences) else Preferences(appContext)\n", 1),
    ('M-L13a', SW, "        if (watermark <= 0) return;\n", 1),
    ('M-U80', DT, """            SmsBackupWindow.prune(record, watermark);
            final SharedPreferences.Editor editor = sharedPreferences.edit()
                .putLong(dataType.maxSyncedPreference, watermark);
""", 1),
    ('prune-line', DT, "            SmsBackupWindow.prune(record, watermark);\n", 2),
]
bad = 0
for name, path, text, want in CHECKS:
    try:
        got = open(path, 'rb').read().decode('utf-8').replace('\r\n', '\n').count(text)
    except OSError:
        got = 'unreadable'
    bad += got != want
    print(f'{name} expected={want} found={got} {path}')
print(f'RESULT checks={len(CHECKS)} mismatches={bad}')
sys.exit(1 if bad else 0)
