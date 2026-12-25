---
artifact_type: qa-results
story_id: "BUG-051"
verdict: "PASS"
agent: "QA Analyst"
timestamp: "2026-12-25T00:51:12Z"
ac_total: 9      # AC-1 to AC-7, IC-1, IC-2
ac_passed: 8     # AC-5 is not counted as passed: its second half is not met here, by decision
ac_failed: 0
tests_run: 1073
tests_passed: 1071   # 2 skipped, as at the start
---

# QA Validation: BUG-051

## Verdict: PASS

Eight of the nine criteria are met. **AC-5 is met in its first half only.** Its second half is **not met here: decided by the product owner; built by the follow-up work item** (Record 88: PO-U, PO-V, PO-W). It is counted neither as passed nor as failed. My own gate run is green. The log claims nothing about a criterion that its evidence does not carry. Six corrections to texts are asked; none touches a criterion.

**State validated:** the working tree on `5729b5f0`. The four changed files, the two new tests and the unchanged `BackupWorker.kt` had the blobs of `I4-final.txt` before and after my gate. `plan.md` is `0a638e00…`, `tools/bug051.py` is `5c9da90b…`.

Short names: `Folder`, `Parser`, `Conn` = `ImapFolder.java`, `ImapResponseParser.java`, `ImapConnection.java` in `k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/`; `Adapter`, `Port` = `K9MailTransport.java`, `MailTransport.java` in `app/src/main/java/com/zegoggles/smssync/mail/transport/`; `BW` = `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt`; `Test`, `Server` = `RefusedAppendTest.kt`, `ScriptedImapServer.kt` in `app/src/test/java/com/zegoggles/smssync/mail/transport/`. "Read" means that no test shows it.

## Acceptance Criteria Results

Every test named is in class `RefusedAppendTest` and passed in my own run.

| Criterion | Status | Evidence: test or reading, and what it asserts | Evidence file |
|---|---|---|---|
| **AC-1** tagged `NO` | PASS | Code: `Folder:1197-1200`. `noAfterTheText_…` (`Test:60`): a plain `MailException` whose cause is `NegativeImapResponseException` with the server's words, on the real `ImapFolder`. `refusedSms_…` (`Test:163`), real worker: retry, no watermark, 0 recorded, nothing on the server; the next backup takes the SMS and counts 1. The count inside the refused run is read: `BW:405` stands behind the throw at `BW:475`, and a retry result carries no count | `I1-red.txt` (both failed on the old code, the second with "success, 1 backed up"); `M-1`, `M-4`, `M-5` |
| **AC-2** `BAD`; early `NO` | PASS | `badAfterTheText_…` (`Test:68`) and `noInsteadOfTheGoAhead_…` (`Test:75`): the same exception. An early `NO` also goes through the real worker in `secondOfThreeSmsRefused_…` (`Test:183`). For `BAD` the worker's side follows from the same exception type (read). See "AC-2 and finding S-1" | `I1-red.txt`; `M-1`, `M-2`, `M-9` |
| **AC-3** `OK` with and without `APPENDUID` | PASS | Guards. `okWithAppendUid_…` (`Test:128`): date returned, no search. `okWithoutAppendUid_…` (`Test:136`): date returned, exactly one search by message id | Passed in `I1-red.txt` and after the fix; seen failing in `M-8`, `M-7` |
| **AC-4** a later message refused | PASS | `secondOfThreeSmsRefused_…` (`Test:179`), real worker: after the refusal the watermark and the record hold the first SMS only, two `APPEND`s were sent, and the next backup takes exactly the other two. `severalMessagesInOneCall_…` (`Test:116`): the call fails as a whole. One message for each call, confirmed by reading: `MessageConverter.convertMessages` adds at most one message for the cursor's row (`MessageConverter.java:140-149`), and the loop makes one call for it (`BW:382-398`) | `I1-red.txt` ("3 backed up", watermark D+2, server [0, 2]); `M-1`, `M-5` |
| **AC-5**, first half: stated | met (read) | Plan, section 2; checked below | none, read |
| **AC-5**, second half | **not met here: decided by the product owner; built by the follow-up work item** | A message refused every time makes each later backup of what is behind it fail. An automatic backup says nothing; a manual one gives no reason | Record 88 |
| **AC-6** "confirmed" is true | PASS | My own search over `app/src/main` and the vendored module. `Adapter:189-195`, `:203`, `Port:71`, `BW:344-353`, `:396`, `:439-448`, `:467-483`, `:674` and `DataTypePreferences.java:175-189` are true after the fix. The other hits speak of inserts by the restore, of dialogs or of other things. The module has no such statement about an upload | read |
| **AC-7** other hand-made reads | PASS | The plan's section 6 lists every place my own search for `readResponse` found. Four rows checked, see below | read |
| **IC-1** smallest change, listed | PASS | `git diff --numstat`: `6 0` for `Folder`, in one place, with the test of `Parser:119-123`. Listed in `k9mail-vendored/NOTICE:27-30`; the older entries agree with the module's six commits after the capture | `I4-final.txt` |
| **IC-2** the rule in javadoc and contract | PASS | `Port:71-86` against Rule 6: no contradiction (table below). The contract is at version 3 through CR-021 | read |

**How AC-5 is counted:** once, in `ac_total`. It is not in `ac_passed` and not in `ac_failed`, as BUG-045's device criterion was counted.

### AC-2 and finding S-1 of the code review

S-1 is right: `Test:78` cannot fail. `Server:113-116` fills `received` only after a step that begins with "+", and this script has none. **AC-2 is still shown.** It asks that the upload throws and nothing moves. The throw is asserted at `Test:77`, and the test failed on the old code. Moreover:
- `secondOfThreeSmsRefused_…` shows the unmoved watermark and record for an early `NO`.
- `afterARefusal_…` (`Test:100`) shows that connection 1 still works after an early `NO`. If the text had been sent, the server would read it as commands, fail at the blank line and close, and the third upload would not go through on connection 1. This is an indirect sign, by reading.

That the text is not sent follows from the code: it is written only at a continuation request (`Folder:1187-1193`).

### AC-5, first half, checked against the code

- **Result:** `BW:323-326` gives a retry for attempts 0 to 3 (30, 60, 120, 240 s) and then a failure (`WorkerRetry.kt`, limit 300 s in `WorkManagerScheduler.kt:119`). After a renewed login it is a failure at once (`BW:534-537`).
- **Manual backup:** a waiting retry maps to no state (`MainViewModel.kt`, `else -> null`), so the row keeps its text. The end is "Error" with "Error during backup/restore: Error" (`MailException.errorResourceId`, `strings.xml:47`, `:50`), without the server's reason.
- **Automatic backup:** nothing is shown. The screen follows only the backups it starts itself (`MainViewModel.kt`, `startBackup`; `MainActivity.java`), and the worker reports a failure only in its result and the device log.

### AC-7, rows checked

| Place | Code | Result |
|---|---|---|
| `fetch`, `Folder:734` | The loop ends at any tagged reply and nothing tests it. The app uses it in `Adapter.importMessageBody`; a message that stays empty becomes a failed import, and `RestoreWorker.kt:522-525` skips it | Row true. Not right, handed to BUG-036 |
| `fetchPart`, `Folder:821` | Same form; no caller in `app/src/main` | Row true |
| `readContinuationResponse`, `Conn:744-760` | Its own tag throws `MessagingException`, a foreign tag is skipped | Row true |
| Greeting, `Conn:243` | Read without a status test; it has no tag | Row true |

## Requirement Traceability

| Referenced document | Scope there | Implemented | Gap |
|---|---|---|---|
| REQ-MODERNIZATION-020, AC-9 and AC-11 (through Rule 6) | No SMS is passed over because its upload failed | A refusal now throws, so nothing behind `BW:475` runs | None for a refusal |
| DES-MODERNIZATION-009 | The port's signature: returns `long`, also throws `RequiresLoginException` | `Port:87-88` | None |
| CNTR-MODERNIZATION-007 v3, Rule 6 | Confirmed append | See the next table | Only the limits and gaps that Rule 6 states |

## Behavioral Contract Verification

### Rule 6, three sentences in depth

1. **"Returns only after the server has stored every message; only `OK` counts."** `Folder:1194` leaves the loop at the first tagged reply and `:1197` tests it before the uid handling, whose `continue` (`:1221`) therefore cannot skip the test. It runs for each message of the list. Tests: the seven refusal tests at the port, and `untaggedLines…` for the place. True, with the stated limit that the tag is not compared.
2. **The caller's duty: "only after a normal return … from the returned date and no other".** `BW:475` assigns the date and `:483` uses it; record and watermark are one commit (`DataTypePreferences.java:182-204`); the count follows at `:405`. If the worker wrote before the call, **four tests fail** (`M-5.txt`): `refusedSms_…`, `secondOfThreeSmsRefused_…`, `searchRefused…` and `malformedReply_…`, each with one record and a watermark for a message whose call had thrown. "And no other date" is only read, and the log says so.
3. **"Messages of earlier calls stay stored …; the count of a run that throws is not carried into the next attempt."** `secondOfThreeSmsRefused_…` asserts watermark D+0 and one record after the refusal, then "success, 2 backed up", not 3. The counter is a local variable of each run (`BW:376-377`).

### Port javadoc against Rule 6

| Point | Javadoc (`Port:71-86`) | Rule 6 | Result |
|---|---|---|---|
| When it returns | After every message is stored; throws otherwise, also at a refusal | The same | PASS |
| Unit of the date | SMS and calls: milliseconds; MMS: seconds | The same. Code: the phone's own column (`HeaderGenerator.java:67`, `:78`, `:86`); the stored MMS date is multiplied by 1000 when read (`DataTypePreferences.java:67-74`) | PASS |
| Caller | Only after a normal return, only from the returned date | The same | PASS |
| Second upload | A call can throw although a message is stored | Accepted limit | PASS |
| Limits and gaps | Points to Rule 6 | Malformed reply: unchecked exception | PASS; the pointer covers it |

## Integration Path Verification

| Component | Entry point | Path | Result |
|---|---|---|---|
| The status test, `Folder:1197` | Every backup | `BackupWorker.doWork`, `backupCursors` (`BW:398`), `appendBatchAndUpdateWatermark` (`BW:475`), `Adapter:202`, `Folder.appendMessages`. `Adapter:202` is the only production caller in the app. The four worker tests walk this path | PASS |
| `ScriptedImapServer` | Tests only | `Test:46` | PASS |

No Capabilities Inventory applies: nothing is replaced.

## Fail-First

`I1-red.txt` was run on the old `ImapFolder.java` (`40dea070…`). Nine tests failed, six passed. Seven failures say "no exception was thrown; appendMessages returned D+…". The two with the worker report success with the refused SMS missing on the server. None is a set-up or socket error, and the longest test took 2.89 s.

## Injections

All nine files hold the fixed blobs before, the injected blob, `APPLIED`, the restored blobs, `RESTORED`, `exit=1`, and a failing set that equals the planned one. The set and the messages agree with the log's table.

**Checked in depth**, each rebuilt by a script of my own on copies outside the repository. All three blobs equal the logged ones:

| Id | Fault rebuilt | Blob | Why exactly these tests fail |
|---|---|---|---|
| M-3 | The test also inside the loop, after `Folder:1185` | `1ce8cc76…` | `* 1 EXISTS` and `* BYE` have no `OK` at position 0 and now throw: `untaggedLines…` and `connectionClosed…`. Every other script has no such line, or fails earlier (`malformedReply_…`) |
| M-5 | Watermark and record written before `BW:475` | `9d5730fc…` | Only the four tests with the worker can see it |
| M-9 | `response.size() > 1 &&` at `Folder:1197` | `3c492bb9…` | Only the bare `NO` in `afterARefusal_…` has a reply of one element; it then passes as stored |

I did not run them again: one Gradle run was allowed.

## My Gate Run

One run: the plan's block and step I4, without the tool's writes into `evidence/`. No daemon was running before it.

| Item | Result |
|---|---|
| Gradle | `BUILD SUCCESSFUL in 1m 56s`, `exit=0`; no refusal by a repository; the test task was executed, `assembleDebug` was up to date |
| Tests (JUnit XML) | 108 files, **1073 tests, 0 failures, 0 errors, 2 skipped** |
| `@Test` in the sources | 1073 |
| Floors | met |
| `activity` | 419 of 1023 (inside 390 to 420; `cover end OK`) |
| `mail` | 600 of 746 |
| `mail.transport` | 314 of 357 |
| `preferences` | 481 of 574 |
| `service` | 1474 of 1645 |
| Debug APK, sha256 | `91361f27…`, the same as the log's and the device record's |

**Times of `RefusedAppendTest`, in seconds; class 2.491.** The loopback socket worked; no test came near a bound.

| Test | Time | Test | Time |
|---|---|---|---|
| `noAfterTheText_…` | 0.110 | `okWithoutAppendUid_…` | 0.108 |
| `badAfterTheText_…` | 0.118 | `untaggedLinesBeforeTheOk_…` | 0.105 |
| `noInsteadOfTheGoAhead_…` | 0.115 | `connectionClosedBeforeTheReply_…` | 0.106 |
| `refusalThatNamesALogin_…` | 0.115 | `refusedSms_…` | 0.469 |
| `refusalUnderAnotherTag_…` | 0.102 | `secondOfThreeSmsRefused_…` | 0.389 |
| `afterARefusal_…` | 0.090 | `searchRefusedAfterTheOk_…` | 0.215 |
| `severalMessagesInOneCall_…` | 0.134 | `malformedReply_…` | 0.204 |
| `okWithAppendUid_…` | 0.099 | | |

**Ruling 193: the explanation holds.** My own report shows `ScriptedImapServer.kt` with 70 of 70 lines, production alone 244 of 287 (85.0 %), and the same 18 files with 837 lines that exist only among the tests. The compiled helper lies in the class folder the tasks read as `asm`, and its name does not match `**/*Test*.*` (`app/build.gradle`, `jacocoFileFilter`). The floor of 70 % is met with and without it.

## Scope

- Under `app` and `k9mail-vendored`: the four changed files and the two new tests, nothing else. `BW` is unchanged; no build file is changed.
- Nothing is changed under `sdlc/artifacts/design` or `sdlc/artifacts/requirements`; the last commit there is CR-021's `40b1b8ed`.
- The other changes are the orchestrator's records and the framework's files.

## CR-021's Close-Out Conditions

| Condition | Result |
|---|---|
| (1) The fix is in | **Met.** AC-1 to AC-4 pass in the end gate and in mine. `I4-final.txt` holds the one line, and my own `git grep -nF` on the working tree prints the same: `ImapFolder.java:1197`, between the loop's end (`:1194`) and the `APPENDUID` comment (`:1203`). To be repeated on the commit |
| (2) The known gap on a message refused every time is still right | **Met.** Nothing is passed over, now or by the follow-up (PO-U is option (i), with (iii) and (v) to come). The gap's text is true of the code: types go in the order SMS, MMS, calls (`DataType.java:16-18`, `BulkFetcher.java:25`), and the throw ends the run |
| (3) The contract is unchanged since `apply` | **Met.** `be5fc5dc7218de4476edbc26a23cd3d8fdba2ae9` |

**Words of that gap which the follow-up will make untrue:** "and all MMS and call-log entries" (after a refused SMS), "and all call-log entries" (after a refused MMS), and "The product owner has not decided otherwise". The last one is already dated: the owner has confirmed the rule and ordered the change by kind. "Each backup tries it again" and "the SMS after it" stay true. The follow-up should also reread "Not promised here: what the owner is shown about the server's reason".

## The Device Record

`device-check.txt` claims what it shows: one ordinary upload with the end gate's APK said "Successfully backed up 1 item.". It says plainly that neither the defect nor a refusal was shown. That the provider answered with a final `OK` is an inference, but a sound one: without it the build would have thrown. One phrase looks ahead, see correction 5.

## The Implementation Log Against the Evidence

- Totals, coverage, the 45 test times (compared by script), the injection table, blobs and the APK's hash agree with the evidence files.
- The stop at D9, ruling 193 and the plan's error are told as they were. AC-5's second half is worded as not met.
- **Runtime claims:** two, each with a design, a command and raw output, and each seen failing under an injection. No escape hatch is used, so there is no UNVERIFIED claim from one.
- **Private data:** my search over the whole folder, log and tools included, for e-mail addresses, profile paths, the user name and the host name finds only the plan's own search pattern (`plan.md:1127`). There is no `__pycache__`.

## Edge Cases Tested

- A refusal without a text, an `ok` in small letters, a refusal under another tag, untagged warnings, a closed connection with and without `BYE`: tested, passed.
- A search refused after the `OK`: the upload fails and is repeated; an accepted limit, tested.
- A malformed reply: failure at once, nothing recorded; a known gap, tested.
- An `OK` under another tag, or instead of the go-ahead: counts as stored; an accepted limit, read.

## Issues Found

No blocker.

**Corrections asked** (texts only):

1. **Log, list "Only read, not tested here":** add the three entries the code review names: the text is not sent after an early refusal; the count during the refused run; `NO [TRYCREATE]` cured by the retry. The table above that list says for AC-1 that "record and count do not move": for the count, only the next run's figure is tested.
2. **The same list, a fourth entry:** the worker's side of a `BAD` (no test sends one through the worker).
3. **Log, AC-5 and Phase Completion Report:** "deferred to the product owner" is overtaken. Now: decided in Record 88, built by the follow-up work item.
4. **`Test:78` and the end of that test's name:** as the code review's S-1 says, with the follow-up work item.
5. **`device-check.txt`, last paragraph:** "the committed end build is the same code" is not yet true, since nothing is committed. Confirm it by the blobs after the commit, or word it so.
6. **BUG-039, item 10:** "nested classes of test files where the pattern does not match them" should read "separate top-level classes declared in a test file" (for example `RestoreWorkerCheckpointTest.kt:693`, `AutoBackupOffSwitchTest.kt:382`). The code review's C-3 is right.

**Not verified, and why:**

- What a real mail server sends when it refuses: no such server is available.
- The screen during the retries and the retry delays: read only.
- The injections' test results: from the evidence files; only the three faults were rebuilt, not run.
- The older findings of the security review (SR-2 to SR-5): not examined; they lie outside this change.

## Phase Completion Report
---
story_id: "BUG-051"
phase: "validation"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/BUG-051/qa-results.md"
ac_total: 9
ac_passed: 8
ac_failed: 0
tests_run: 1073
tests_passed: 1071
errors: []
notes: "AC-5: first half met by reading; second half not met here, decided by the product owner (Record 88), built by the follow-up work item; counted neither as passed nor as failed. Gate green, 2 skipped. CR-021's three close-out conditions met. Six corrections to texts asked."
---
