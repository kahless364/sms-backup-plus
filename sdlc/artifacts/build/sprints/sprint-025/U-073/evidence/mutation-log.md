### M-1a APPLYING 2026-12-27T02:20:13Z
- file: app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt; blob before: 1e210b04a27696862efbe773d723b06958df57c2
- blob with the fault: 0d374f0400d19ebb6e756ac37ac25d5b4fb05c1a; expected to fail: BackupWorkerLoopCancellationTest#backupCursors_cancelledAfterSecondAppend_stopsAtNextPass
- restored: 2026-12-27T02:21:07Z blob 1e210b04a27696862efbe773d723b06958df57c2 ok
- M-1a: SET BackupWorkerCancelledRunTest=7/7 BackupWorkerLoopCancellationTest=1/2 CancelBeforeUploadTest=1/1 RestoreWorkerCheckpointTest=20/20 RestoreWorkerIntegrationTest=19/19 RestoreWorkerRetryCapTest=8/8
- M-1a: RESULT M-1a cases=57 failed=1 skipped=0 matches
- M-1a: git diff -- app/src/main has 0 lines
### M-1b APPLYING 2026-12-27T02:21:14Z
- file: app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt; blob before: 1e210b04a27696862efbe773d723b06958df57c2
- blob with the fault: b6b8303e973fdeb753d8abcdccfff323fff1074e; expected to fail: BackupWorkerLoopCancellationTest#backupCursors_cancelledAfterSecondAppend_stopsAtNextPass
- restored: 2026-12-27T02:22:01Z blob 1e210b04a27696862efbe773d723b06958df57c2 ok
- M-1b: SET BackupWorkerCancelledRunTest=7/7 BackupWorkerLoopCancellationTest=1/2 CancelBeforeUploadTest=1/1 RestoreWorkerCheckpointTest=20/20 RestoreWorkerIntegrationTest=19/19 RestoreWorkerRetryCapTest=8/8
- M-1b: RESULT M-1b cases=57 failed=1 skipped=0 matches
- M-1b: git diff -- app/src/main has 0 lines
### M-2a APPLYING 2026-12-27T02:22:04Z
- file: app/src/main/java/com/zegoggles/smssync/service/RestoreWorker.kt; blob before: b5b89f3789c4f2fb08d4bf072045d66cb4dc213e
- blob with the fault: 1becc8e0bab0df3e7d62efc6df95b908d1afbb64; expected to fail: RestoreWorkerIntegrationTest#doWork_imapRestore_cancelledDuringSecondImport_stopsAtNextPass; RestoreWorkerIntegrationTest#doWork_imapRestore_cancelledDuringSecondImport_endsCancelledWithoutErrorLine; RestoreWorkerRetryCapTest#cancelledRun_atAttempt4_endsCancelled
- restored: 2026-12-27T02:22:59Z blob b5b89f3789c4f2fb08d4bf072045d66cb4dc213e ok
- M-2a: SET BackupWorkerCancelledRunTest=7/7 BackupWorkerLoopCancellationTest=2/2 CancelBeforeUploadTest=1/1 RestoreWorkerCheckpointTest=20/20 RestoreWorkerIntegrationTest=17/19 RestoreWorkerRetryCapTest=7/8
- M-2a: RESULT M-2a cases=57 failed=3 skipped=0 matches
- M-2a: git diff -- app/src/main has 0 lines
### M-2b APPLYING 2026-12-27T02:23:04Z
- file: app/src/main/java/com/zegoggles/smssync/service/RestoreWorker.kt; blob before: b5b89f3789c4f2fb08d4bf072045d66cb4dc213e
- blob with the fault: a3c20edab511d964d8a399aa08db9ee8612256ff; expected to fail: RestoreWorkerIntegrationTest#doWork_imapRestore_cancelledDuringSecondImport_stopsAtNextPass; RestoreWorkerIntegrationTest#doWork_imapRestore_cancelledDuringSecondImport_endsCancelledWithoutErrorLine; RestoreWorkerRetryCapTest#cancelledRun_atAttempt4_endsCancelled
- restored: 2026-12-27T02:23:50Z blob b5b89f3789c4f2fb08d4bf072045d66cb4dc213e ok
- M-2b: SET BackupWorkerCancelledRunTest=7/7 BackupWorkerLoopCancellationTest=2/2 CancelBeforeUploadTest=1/1 RestoreWorkerCheckpointTest=20/20 RestoreWorkerIntegrationTest=17/19 RestoreWorkerRetryCapTest=7/8
- M-2b: RESULT M-2b cases=57 failed=3 skipped=0 matches
- M-2b: git diff -- app/src/main has 0 lines
### M-3a APPLYING 2026-12-27T02:23:54Z
- file: app/src/main/java/com/zegoggles/smssync/service/RestoreWorker.kt; blob before: b5b89f3789c4f2fb08d4bf072045d66cb4dc213e
- blob with the fault: 851dadb9a2138560e9188a7915c1fb394d7dbf89; expected to fail: RestoreWorkerCheckpointTest#executeRestoreWithValues_cancelledAfterThirdInsert_stopsAtNextPass; RestoreWorkerCheckpointTest#executeRestoreWithValues_cancelledBeforeFirstPass_insertsNothing; RestoreWorkerCheckpointTest#executeRestoreWithValues_cancelledAfterThirdInsert_endsCancelledWithoutErrorLine
- restored: 2026-12-27T02:24:46Z blob b5b89f3789c4f2fb08d4bf072045d66cb4dc213e ok
- M-3a: SET BackupWorkerCancelledRunTest=7/7 BackupWorkerLoopCancellationTest=2/2 CancelBeforeUploadTest=1/1 RestoreWorkerCheckpointTest=17/20 RestoreWorkerIntegrationTest=19/19 RestoreWorkerRetryCapTest=8/8
- M-3a: RESULT M-3a cases=57 failed=3 skipped=0 matches
- M-3a: git diff -- app/src/main has 0 lines
### M-3b APPLYING 2026-12-27T02:24:50Z
- file: app/src/main/java/com/zegoggles/smssync/service/RestoreWorker.kt; blob before: b5b89f3789c4f2fb08d4bf072045d66cb4dc213e
- blob with the fault: cf00b8f02478cf4c6feca0df191d8f5c4abaa186; expected to fail: RestoreWorkerCheckpointTest#executeRestoreWithValues_cancelledAfterThirdInsert_stopsAtNextPass; RestoreWorkerCheckpointTest#executeRestoreWithValues_cancelledBeforeFirstPass_insertsNothing; RestoreWorkerCheckpointTest#executeRestoreWithValues_cancelledAfterThirdInsert_endsCancelledWithoutErrorLine
- restored: 2026-12-27T02:25:36Z blob b5b89f3789c4f2fb08d4bf072045d66cb4dc213e ok
- M-3b: SET BackupWorkerCancelledRunTest=7/7 BackupWorkerLoopCancellationTest=2/2 CancelBeforeUploadTest=1/1 RestoreWorkerCheckpointTest=17/20 RestoreWorkerIntegrationTest=19/19 RestoreWorkerRetryCapTest=8/8
- M-3b: RESULT M-3b cases=57 failed=3 skipped=0 matches
- M-3b: git diff -- app/src/main has 0 lines
