#!/usr/bin/env bash
# U-082: one failure injection, start to end. From the repository root, one id per call:
#   WORK=<work folder> bash sdlc/artifacts/build/sprints/sprint-025/U-082/evidence/tools/u082_inject.sh <id> [r2]
# Order: clean check, write-ahead entry, edit, one Gradle run, restore at once, proof, comparison, verdict.
# "r2" after the id: the one repeat the decision table allows, as its own entry <id>-r2.
# "restore" as the only argument puts the fixed files back (after an interrupted call) and proves it.
set -u
unset MSYS_NO_PATHCONV
id=${1:?id or restore}; run=$id${2:+-$2}; : "${WORK:?}"
U=sdlc/artifacts/build/sprints/sprint-025/U-082/evidence
LOG=$U/mutation-log.md; TOOL=$U/tools/u082.py
SAN=sdlc/artifacts/build/sprints/sprint-020/U-063/evidence/tools/sanitize.py
R=app/build/test-results/testDebugUnitTest
FE=app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java
PR=app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java
P=com.zegoggles.smssync
now() { date -u +%Y-%m-%dT%H:%M:%SZ; }
stop() { echo "STOP $run: $*"; exit 1; }
clean() { sha256sum -c --quiet "$WORK/pristine.sha256" && [ "$(git status --porcelain -- app/src/main)" = " M $PR"$'\n'" M $FE" ]; }
restore() {
  cp "$WORK/pristine/BackupItemsFetcher.java" "$FE" && cp "$WORK/pristine/DataTypePreferences.java" "$PR" && clean || return 1
  echo "- restored: $(now) sha-exit=0, porcelain as before" >> "$LOG"
}
refused() { grep -nE 'HTTP[^ ]* (403|429)|status code (403|429)|Too Many Requests|Could not (GET|HEAD)|[Rr]ate.?limit' "$1"; }
entries() { echo "$(grep -c '^### .* APPLYING ' "$LOG") $(grep -c '^- restored: ' "$LOG")"; }
[ -f "$LOG" ] && [ -f "$WORK/pristine.sha256" ] || stop "no log or no pristine copies (step I4)"
read -r applied restored <<< "$(entries)"
if [ "$id" = restore ]; then
  [ "$applied" -eq $((restored + 1)) ] || stop "no open entry ($applied applied, $restored restored)"
  restore || stop "RESTORE FAILED: recovery note of the log"
  echo "restored"; exit 0
fi
case ${2:-} in ''|r2) ;; *) stop "the second argument can only be r2" ;; esac
case $id in
  M-F*) mode=cases; T="--tests $P.service.SmsProviderFaultsTest --tests $P.service.UpgradeSeedLockTest" ;;
  M-L*) mode=recorded; T="--tests $P.service.LateVisibleSmsRegressionTest --tests $P.service.LateVisibleSmsBackupTest --tests $P.service.LateVisibleSmsSkipResetRestoreTest --tests $P.service.BackupQueryBuilderWindowTest --tests $P.preferences.SmsBackupWindowTest" ;;
  *) stop "unknown id" ;;
esac
[ "$applied" -eq "$restored" ] || stop "an entry is open ($applied applied, $restored restored)"
! grep -q "^### $run APPLYING " "$LOG" || stop "$run has an entry already; nothing done"
clean || stop "not clean before the injection; nothing done"
expected=$(python -I -X utf8 "$TOOL" expect "$id") || stop "no expected set; nothing done"
{ echo; echo "### $run APPLYING $(now)"; echo "- $expected"; } >> "$LOG"
if python -I -X utf8 "$TOOL" inject "$id" > "$WORK/logs/$run-edit.log" 2>&1; then
  rm -rf app/build/test-results/testDebugUnitTest
  # shellcheck disable=SC2086
  ./gradlew --console=plain :app:testDebugUnitTest $T > "$WORK/logs/$run.log" 2>&1; g=$?
  echo "exit=$g" >> "$WORK/logs/$run.log"
else
  g=none
fi
restore || stop "RESTORE FAILED: recovery note of the log; nothing else runs"
cat "$WORK/logs/$run-edit.log"
echo "- edit: $(tail -n 1 "$WORK/logs/$run-edit.log" | tr -d '\r'); Gradle exit=$g" >> "$LOG"
v="not conclusive"; reason="the failing set or a reason does not match"
if [ "$g" = none ]; then
  reason="the edit was refused or gave another blob"
elif refused "$WORK/logs/$run.log"; then
  reason="refusal=YES, a repository refused: row D12, the session ends"
else
  python -I -X utf8 "$TOOL" "$mode" "$id" "$R" > "$WORK/logs/$run-cases.log" 2>&1
  last=$(tail -n 1 "$WORK/logs/$run-cases.log" | tr -d '\r')
  echo "- $last" >> "$LOG"; echo "$last"
  mkdir -p "$U/mutations"
  if ! python -I -X utf8 "$SAN" "$WORK/logs/$run-cases.log" "$U/mutations/$run.txt"; then reason="sanitize refused: row D14"
  else
    case "$g $last" in
      "1 RESULT "*" matches") v=detected ;;
      *" SURVIVED") v=survived; reason="the run is sound and a test that should have failed passed: row D10a" ;;
    esac
  fi
fi
echo "- verdict: $v" >> "$LOG"; echo "verdict: $v"
[ "$v" = detected ] || stop "$reason"
