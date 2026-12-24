#!/usr/bin/env bash
# U-084: one failure injection, start to end. From the repository root, one id per call:
#   WORK=<work folder> bash sdlc/artifacts/build/sprints/sprint-025/U-084/evidence/tools/u084_inject.sh <id> [r2]
# Order: clean check, write-ahead entry, edit, one Gradle run, restore at once, proof, comparison, verdict.
# "r2" after the id: the one repeat the decision table allows, as its own entry <id>-r2.
# "restore" as the only argument puts the fixed files back (after an interrupted call) and proves it.
set -u
unset MSYS_NO_PATHCONV
id=${1:?id or restore}; run=$id${2:+-$2}; : "${WORK:?}"
U=sdlc/artifacts/build/sprints/sprint-025/U-084/evidence
LOG=$U/mutation-log.md; TOOL=$U/tools/u084.py
SAN=sdlc/artifacts/build/sprints/sprint-020/U-063/evidence/tools/sanitize.py
R=app/build/test-results/testDebugUnitTest
S=app/src/main/java/com/zegoggles/smssync
FILES="$S/mail/MessageConverter.java $S/mail/transport/K9MailTransport.java $S/preferences/DataTypePreferences.java $S/service/BackupItemsFetcher.java $S/service/BackupQueryBuilder.java $S/service/BackupWorker.kt $S/service/RestoreWorker.kt"
now() { date -u +%Y-%m-%dT%H:%M:%SZ; }
stop() { echo "STOP $run: $*"; exit 1; }
# shellcheck disable=SC2086
clean() { sha256sum -c --quiet "$WORK/pristine.sha256" && [ "$(git status --porcelain -- app/src/main)" = "$(printf ' M %s\n' $FILES)" ]; }
restore() {
  for f in $FILES; do cp "$WORK/pristine/${f##*/}" "$f" || return 1; done
  clean || return 1
  echo "- restored: $(now) sha-exit=0, porcelain as before" >> "$LOG"
}
refused() { grep -nE 'HTTP[^ ]* (403|429)|status code (403|429)|Too Many Requests|Could not (GET|HEAD)|[Rr]ate.?limit' "$1"; }
[ -f "$TOOL" ] && [ -f "$LOG" ] && [ -f "$WORK/pristine.sha256" ] || stop "not the repository root, or no log or pristine copies (step I4)"
applied=$(grep -c '^### .* APPLYING ' "$LOG"); restored=$(grep -c '^- restored: ' "$LOG")
if [ "$id" = restore ]; then
  [ "$applied" -eq $((restored + 1)) ] || stop "no open entry ($applied applied, $restored restored)"
  restore || stop "RESTORE FAILED: recovery note of the log"
  echo "restored"; exit 0
fi
case ${2:-} in ''|r2) ;; *) stop "the second argument can only be r2" ;; esac
expected=$(python -I -X utf8 "$TOOL" expect "$id" 2>/dev/null) && tests=$(python -I -X utf8 "$TOOL" classes "$id" | tr -d '\r') || stop "unknown id; nothing done"
[ "$applied" -eq "$restored" ] || stop "an entry is open ($applied applied, $restored restored)"
! grep -q "^### $run APPLYING " "$LOG" || stop "$run has an entry already; nothing done"
clean || stop "not clean before the injection; nothing done"
{ echo; echo "### $run APPLYING $(now)"; echo "- $expected"; } | tr -d '\r' >> "$LOG" || stop "the log cannot be written; nothing done"
if python -I -X utf8 "$TOOL" inject "$id" > "$WORK/logs/$run-edit.log" 2>&1; then
  rm -rf app/build/test-results/testDebugUnitTest
  # shellcheck disable=SC2086
  ./gradlew --console=plain :app:testDebugUnitTest $tests > "$WORK/logs/$run.log" 2>&1; g=$?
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
