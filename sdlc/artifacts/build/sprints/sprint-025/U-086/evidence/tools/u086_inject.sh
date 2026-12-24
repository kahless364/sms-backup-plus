#!/usr/bin/env bash
# U-086: one failure injection, start to end. From the repository root, one id per call:
#   WORK=<work folder> bash sdlc/artifacts/build/sprints/sprint-025/U-086/evidence/tools/u086_inject.sh <id> [r2|a2|a2r2]
# Order: clean check, write-ahead entry, edit, one Gradle run, restore at once, proof, comparison, verdict.
# "r2" after the id: the one repeat the decision table allows, as its own entry <id>-r2.
# "a2" after the id: the run again that Amendment A2 plans, as <id>-a2; "a2r2" its one repeat.
# "restore" as the only argument puts the fixed files back (after an interrupted call) and proves it.
set -u
unset MSYS_NO_PATHCONV
id=${1:?id or restore}; run=$id${2:+-$2}; : "${WORK:?}"
U=sdlc/artifacts/build/sprints/sprint-025/U-086/evidence
LOG=$U/mutation-log.md; TOOL=$U/tools/u086.py; LIMIT=$U/tools/u086_limit.init.gradle
SAN=sdlc/artifacts/build/sprints/sprint-020/U-063/evidence/tools/sanitize.py
R=app/build/test-results/testDebugUnitTest
S=app/src/main/java/com/zegoggles/smssync
FILES="$S/activity/StatusPreference.java $S/preferences/DataTypePreferences.java $S/service/BackupItemsFetcher.java $S/service/BackupTurn.kt $S/service/BackupWorker.kt $S/service/RestoreWorker.kt $S/service/state/State.java"
STATUS=" M $S/activity/MainViewModel.kt
 M $S/activity/StatusPreference.java
 M $S/service/BackupWorker.kt
 M $S/service/state/SmsSyncState.java
 M $S/service/state/State.java
 M app/src/main/res/values/strings.xml
?? $S/service/BackupTurn.kt"
now() { date -u +%Y-%m-%dT%H:%M:%SZ; }
stop() { echo "STOP $run: $*"; exit 1; }
clean() { sha256sum -c --quiet "$WORK/pristine.sha256" && [ "$(git status --porcelain --untracked-files=all -- app/src/main)" = "$STATUS" ]; }
restore() {
  for f in $FILES; do cp "$WORK/pristine/${f##*/}" "$f" || return 1; done
  clean || return 1
  echo "- restored: $(now) sha-exit=0, porcelain as before" >> "$LOG"
}
refused() { grep -nE 'HTTP[^ ]* (403|429)|status code (403|429)|Too Many Requests|Could not (GET|HEAD)|[Rr]ate.?limit' "$1"; }
[ -f "$TOOL" ] && [ -f "$LIMIT" ] && [ -f "$LOG" ] && [ -f "$WORK/pristine.sha256" ] || stop "not the repository root, or no log or pristine copies (step I4)"
applied=$(grep -c '^### .* APPLYING ' "$LOG"); restored=$(grep -c '^- restored: ' "$LOG")
if [ "$id" = restore ]; then
  [ "$applied" -eq $((restored + 1)) ] || stop "no open entry ($applied applied, $restored restored)"
  restore || stop "RESTORE FAILED: recovery note of the log"
  echo "restored"; exit 0
fi
case ${2:-} in ''|r2|a2|a2r2) ;; *) stop "the second argument can only be r2, a2 or a2r2" ;; esac
expected=$(python -I -X utf8 "$TOOL" expect "$id" 2>/dev/null) && tests=$(python -I -X utf8 "$TOOL" classes "$id" | tr -d '\r') || stop "unknown id; nothing done"
[ "$applied" -eq "$restored" ] || stop "an entry is open ($applied applied, $restored restored)"
! grep -q "^### $run APPLYING " "$LOG" || stop "$run has an entry already; nothing done"
clean || stop "not clean before the injection; nothing done"
{ echo; echo "### $run APPLYING $(now)"; echo "- $expected"; } | tr -d '\r' >> "$LOG" || stop "the log cannot be written; nothing done"
if python -I -X utf8 "$TOOL" inject "$id" > "$WORK/logs/$run-edit.log" 2>&1; then
  rm -rf app/build/test-results/testDebugUnitTest
  # shellcheck disable=SC2086
  ./gradlew --console=plain -I "$LIMIT" :app:testDebugUnitTest $tests > "$WORK/logs/$run.log" 2>&1; g=$?
  echo "exit=$g" >> "$WORK/logs/$run.log"
else
  g=none
fi
restore || stop "RESTORE FAILED: recovery note of the log; nothing else runs"
cat "$WORK/logs/$run-edit.log"
echo "- edit: $(tr -d '\r' < "$WORK/logs/$run-edit.log" | sed 's/$/;/' | tr '\n' ' ')Gradle exit=$g" >> "$LOG"
v="not conclusive"; reason="the failing set, a reason or Gradle's exit code does not match"
if [ "$g" = none ]; then
  reason="the edit was refused or gave another blob"
elif refused "$WORK/logs/$run.log"; then
  reason="refusal=YES, a repository refused: row D12, the session ends"
elif grep -q 'Timeout has been exceeded' "$WORK/logs/$run.log"; then
  reason="the six-minute limit ended the test task: row D17"
else
  python -I -X utf8 "$TOOL" check "$id" "$R" > "$WORK/logs/$run-cases.log" 2>&1
  last=$(tail -n 1 "$WORK/logs/$run-cases.log" | tr -d '\r')
  echo "- $last" >> "$LOG"; echo "$last"
  mkdir -p "$U/mutations"
  if ! python -I -X utf8 "$SAN" "$WORK/logs/$run-cases.log" "$U/mutations/$run.txt"; then reason="sanitize refused: row D14"
  else
    case "$g $last" in
      "1 RESULT "*" matches") v=detected ;;
      "1 RESULT "*" SURVIVED"|"0 RESULT "*" SURVIVED") v=survived; reason="the run is sound and a test that should have failed passed: row D10a" ;;
    esac
  fi
fi
echo "- verdict: $v" >> "$LOG"; echo "verdict: $v"
[ "$v" = detected ] || stop "$reason"
