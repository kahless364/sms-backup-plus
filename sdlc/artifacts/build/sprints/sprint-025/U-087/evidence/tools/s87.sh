# U-087: the plan's commands as functions. In every call, from the repository root:
#   export WORK=<the story's work folder>; . sdlc/artifacts/build/sprints/sprint-025/U-087/evidence/tools/s87.sh
# U-072's s72.sh is sourced as it is (grun, gate, net, again, keeplog, ev_t, ev_b, cmp_t, eqf, vcs, mkcopy, rmcopy, tstate, rs); then the evidence goes to this story's folder.
. sdlc/artifacts/build/sprints/sprint-025/U-072/evidence/tools/s72.sh || return 1
W=$SP/sprint-025/U-087; E=$W/evidence; LOG=$W/implementation-log.md; T87=$E/tools; mkdir -p "$E"
START=$(sed -n 's/^- START=\([0-9a-f]\{40\}\)$/\1/p' "$LOG" 2>/dev/null | head -n 1)
BG=app/build.gradle; BG0=c017a4d9b47745f1377db91ea7f61d831743c639; BG1=82cc027eb313c39f774b33c440972c0ef26ecd74
GEN=app/build/generated; CF=com/zegoggles/smssync/DaggerApp_HiltComponents_SingletonC.java; GC=$GEN/hilt/component_sources
FIVE=':app:hiltJavaCompileDebug :app:hiltJavaCompileRelease :app:compileDebugJavaWithJavac :app:compileReleaseJavaWithJavac :app:compileDebugUnitTestJavaWithJavac'
DEXD="$SDK/build-tools/36.0.0/dexdump"; [ -x "$DEXD" ] || DEXD="$DEXD.exe"
c87() { $PY $T87/u087_check.py "$@"; }
san() { [ -s "$1" ] || { echo "san exit=no-input"; return 1; }; rm -f -- "${2:?}"; $PY $T/sanitize.py "$1" "$2" > /dev/null; echo "san $(basename "$2") exit=$?"; }
read87() { # <k> before|switch|after: the reading; one Gradle run
  local k=${1:?} s=${2:?}; [ -e "$WORK/logs/$k-args.log" ] && { echo "read87=STOP log exists"; return 1; }; cp $T87/u087-read.init.gradle.txt "$WORK/u087-read.init.gradle" || return 1
  sha256sum app/build/generated/hilt/component_sources/*/$CF > "$WORK/out/$k-comp-before"
  grun "$k-args" --init-script "$(cygpath -m "$WORK/u087-read.init.gradle")" $FIVE || { echo "read87=STOP no usable run, nothing is judged"; return 1; }
  c87 args "$WORK/logs/$k-args.log" "$WORK/out/$k-args.raw" "$s" > "$WORK/out/$k-args-check.raw"; san "$WORK/out/$k-args.raw" $E/$k-args.txt; san "$WORK/out/$k-args-check.raw" $E/$k-args-check.txt; cat $E/$k-args-check.txt
  sha256sum app/build/generated/hilt/component_sources/*/$CF > "$WORK/out/$k-comp-after"; [ "$s" = switch ] || eqf "$WORK/out/$k-comp-before" "$WORK/out/$k-comp-after"; }
ev87() { # <k> before|after: everything that is saved of one gate
  local k=${1:?} s=${2:?} v b=; mkdir -p "$WORK/$k"; ev_t $k; ev_b $k; cp $MAP/usage.txt "$WORK/$k-usage.txt"; cp $MAP/seeds.txt "$WORK/$k-seeds.txt"
  for v in debug release; do cp $GC/$v/$CF "$WORK/$k-component-$v.java"; done; [ "$k" = I0 ] || b="$WORK/I0-component-debug.java"
  c87 comp "$WORK/$k-component-debug.java" "$WORK/$k-component-release.java" "$s" ${b:+"$b"} > $E/$k-component.txt; cat $E/$k-component.txt
  grep -nE 'class SwitchingProvider|DoubleCheck\.provider' "$WORK/$k-component-debug.java" | tr -d '\r' > $E/$k-component-lines.txt
  c87 form "$WORK/$k-debug.apk" "$WORK/$k-release.apk" "$WORK/$k-mapping.txt" "$DEXD" "$WORK/out/dex" "$s" > $E/$k-form.txt; cat $E/$k-form.txt
  $PY $TL/inv_check.py bound $SP/sprint-025/U-071/evidence/I0-coverage.txt $E/$k-coverage.txt | tail -n 1; }
gate87() { # <k> before|after: the gate, and its evidence only if this very run ended well
  [ -e "$WORK/logs/${1:?}-gates.log" ] && { echo "gate87=STOP log exists"; return 1; }
  gate "$1" || { echo "gate87=STOP no usable run"; return 1; }; [ "$(tail -n 1 "$WORK/logs/$1-gates.log")" = exit=0 ] || { echo "gate87=STOP the gate failed"; return 1; }; ev87 "$1" "${2:?}"; }
cmp87() { # I2 against I0; every line with "exit=" must say 0
  local k=I2 a f x; cmp_t $k "" > "$WORK/out/cmp-t"; sed -n '/^coverage vs I0:/,/^cov-diff exit=/p' "$WORK/out/cmp-t" | grep -v '^cov-diff exit=' > $E/$k-cov-diff.txt; grep -E '^(t-I2|I2-cases|I2-count|bound exit|classes I0)' "$WORK/out/cmp-t"
  c87 cov $E/$k-cov-diff.txt $E/I0-jacoco-packages.txt $E/$k-jacoco-packages.txt; echo "coverage-ruled exit=$?"
  c87 argdiff $E/I0-args.txt $E/$k-args.txt; echo "arguments exit=$?"
  grep -hE '^(NEW-WARNING|NEW-NOTE|GONE)' $E/$k-kotlin-warnings.txt $E/$k-javac.txt; for f in kotlin-warnings javac; do for a in I0 $k; do x=$(tail -n 1 $E/$a-$f.txt | grep -oE '[01]$'); echo "$a $f exit=${x:-missing}"; done; done
  echo "new-warnings exit=$(cat $E/$k-kotlin-warnings.txt $E/$k-javac.txt | grep -cE '^(NEW-WARNING|NEW-NOTE)')"
  for f in kept-names.txt kept-names-all.txt seeds-core.txt ksp-files.txt backup-descriptor.txt manifest-debug.txt manifest-release.txt; do eqf $E/I0-$f $E/$k-$f; done; for a in I0 $k; do LC_ALL=C sort "$WORK/$a-seeds.txt" > "$WORK/out/seeds-$a"; done; eqf "$WORK/out/seeds-I0" "$WORK/out/seeds-$k"
  for a in debug release; do $PY $TL/r8_check.py same-text $E/I0-merged-$a.xml $E/$k-merged-$a.xml; echo "merged-$a exit=$?"; done
  $PY $TL/r8_check.py compare $E/I0-configuration-norm.txt $E/$k-configuration-norm.txt | grep -v '^EQUAL'; echo "configuration-norm exit=${PIPESTATUS[0]}"; grep -hE '^(rules|closure)-exit=' $E/$k-r8.txt | sed 's/-exit=/ exit=/'
  for a in I0 $k; do grep '^PAIR ' $E/$a-services.txt > "$WORK/out/pairs-$a"; done; eqf "$WORK/out/pairs-I0" "$WORK/out/pairs-$k"
  c87 r8 "$WORK/I0-mapping.txt" "$WORK/$k-mapping.txt" "$WORK/I0-usage.txt" "$WORK/$k-usage.txt" $GEN; echo "mapping-and-usage exit=$?"
  c87 apk "$WORK/I0-debug.apk" "$WORK/$k-debug.apk"; echo "apk-debug exit=$?"; c87 apk "$WORK/I0-release.apk" "$WORK/$k-release.apk" "$WORK/I0-mapping.txt" "$WORK/$k-mapping.txt"; echo "apk-release exit=$?"; vcs $k I0
  c87 dex "$WORK/I0-debug.apk" "$WORK/$k-debug.apk" "$DEXD" "$WORK/out/dex" $GEN; echo "dex-debug exit=$?"
  c87 dex "$WORK/I0-release.apk" "$WORK/$k-release.apk" "$DEXD" "$WORK/out/dex" $GEN "$WORK/I0-mapping.txt" "$WORK/$k-mapping.txt"; echo "dex-release exit=$?"
  for a in I0 $k; do grep -E '^WORKER ' $E/$a-form.txt > "$WORK/out/workers-$a"; done; eqf "$WORK/out/workers-I0" "$WORK/out/workers-$k"
  c87 wire "$WORK/I0-component-debug.java" "$WORK/$k-component-debug.java" "$WORK/I0-component-release.java" "$WORK/$k-component-release.java" "$WORK/out/wiring.raw" ${I3REF:+"$I3REF"}; echo "wiring exit=$?"; san "$WORK/out/wiring.raw" $E/$k-wiring.txt | sed 's/ exit=/ written=/'
  tail -n 1 $E/$k-component.txt | sed 's/-exit=/ exit=/'; tail -n 1 $E/$k-form.txt | sed 's/-exit=/ exit=/'; }
i3form() { # AC-3: against U-071's record of I3 (lines 2 to 14 of its extracts); prints the differing lines
  sed -n '4,14p' $SP/sprint-025/U-071/evidence/I14-fix-extracts.txt | tr -d '\r' > "$WORK/out/i3-lines"; grep -m1 '^debug ' $E/I2-component.txt | sed 's/ sha256=.*//'; echo "I3 lines=722 SwitchingProvider=18 DoubleCheck.provider=8"
  git -c core.autocrlf=false diff --no-index -U0 -- "$WORK/out/i3-lines" $E/I2-component-lines.txt | grep -E '^[-+][0-9]'; grep -q '^debug lines=722 SwitchingProvider=18 DoubleCheck.provider=8 ' $E/I2-component.txt && eqf "$WORK/out/i3-lines" $E/I2-component-lines.txt || echo "i3form exit=1"
  if [ -n "$I3REF" ] && [ -s "$I3REF" ]; then echo "full file of I3 sha256=$(sha256sum < "$I3REF" | cut -c1-64), line by line:"; git -c core.autocrlf=false diff --no-index -U0 -- "$I3REF" "$WORK/I2-component-debug.java" | grep -E '^[-+@]' | grep -vE '^(---|\+\+\+) '; echo "full-file-end"; else echo "full file of I3: not available"; fi; }
edit87() { # the one edit of section 3; refuses another start text
  $PY - "$BG" <<'PYEOF'
import sys
p = sys.argv[1]; t = open(p, 'rb').read()
old = b"tasks.withType(JavaCompile) {\n"
new = b"""// U-087: this block has to stay lazy (configureEach). Written as withType(JavaCompile) { ... } it configures every Java compile
// task the moment the task is registered. Hilt's own tasks (hiltJavaCompile<Variant>) then copy the annotation processor options
// of their variant before Hilt's plugin has added its own, and lose -Adagger.fastInit=enabled (Hilt 2.60.1; BUG-037). The
// generated component then has no SwitchingProvider and creates its factories when the app starts. No test or gate notices that:
// after a raise of Hilt or of the Android Gradle plugin, count the lines with "SwitchingProvider" (0 = lost again) in
// app/build/generated/hilt/component_sources/<variant>/com/zegoggles/smssync/DaggerApp_HiltComponents_SingletonC.java
tasks.withType(JavaCompile).configureEach {
"""
if t.count(old) != 1 or b'\r' in t: sys.exit('edit87=STOP the old line is not there exactly once, or the file has CR')
open(p, 'wb').write(t.replace(old, new)); print('edit87=ok')
PYEOF
  [ "$(git hash-object --no-filters $BG)" = "$BG1" ] && echo "blob=after" || { echo "blob=STOP"; return 1; }; }
inject87() { # AC-4 (b): one unchecked call in a scratch copy of the changed tree; one Gradle run, which has to fail
  [ -e "$WORK/logs/I3-inject.log" ] && { echo "inject87=STOP log exists"; return 1; }
  local g L="$WORK/logs/I3-inject.log" F="$WORK/copy-inject/app/src/main/java/com/zegoggles/smssync/U087Inject.java"
  tstate > "$WORK/out/ts-a"; mkcopy inject HEAD || return 1; cp $BG "$WORK/copy-inject/$BG"; echo "copy-blob $(git hash-object --no-filters "$WORK/copy-inject/$BG")"
  printf 'package com.zegoggles.smssync;\n/** U-087 throwaway, only in the scratch copy. */\nfinal class U087Inject { static void f() { java.util.List l = new java.util.ArrayList(); l.add("x"); } }\n' > "$F"
  GDIR="$WORK/copy-inject" grun I3-inject :app:compileDebugJavaWithJavac; g=$?
  [ $g = 0 ] || { rmcopy inject; echo "inject87=STOP no usable run, nothing is judged"; return 1; }
  { echo "unchecked=$(grep -cE '^[^ ].*U087Inject\.java:3: warning: \[unchecked\]' "$L") werror=$(grep -cE '^error: warnings found and -Werror specified' "$L") task-failed=$(grep -cE '^> Task :app:compileDebugJavaWithJavac FAILED' "$L")"
    grep -E '^[^ ].*U087Inject\.java:3: |^error: |^> Task :app:compileDebugJavaWithJavac|^BUILD |^exit=' "$L" | sed -E 's#^\S*[/\\]copy-inject[/\\]##'; } > "$WORK/out/I3-inject.raw"
  rmcopy inject; tstate > "$WORK/out/ts-b"; eqf "$WORK/out/ts-a" "$WORK/out/ts-b" >> "$WORK/out/I3-inject.raw"; san "$WORK/out/I3-inject.raw" $E/I3-inject.txt; cat $E/I3-inject.txt; }
state87() { local b; b=$(git hash-object --no-filters $BG); case $b in $BG0) echo "build.gradle=start" ;; $BG1) echo "build.gradle=changed" ;; *) echo "build.gradle=UNKNOWN $b" ;; esac
  git diff --numstat "${START:-HEAD}" -- $SRC .github; echo "numstat-end"; git status --porcelain --untracked-files=all -- $SRC .github; echo "porcelain-end"; git log --oneline "${START:-HEAD}..HEAD" -- $SRC .github; echo "commits-end"
  tools72; for b in u087_check.py s87.sh u087-read.init.gradle.txt; do echo "$(git hash-object --no-filters $T87/$b) $b"; done; command ls -1d "$WORK"/copy-* 2>/dev/null; echo "copies-end"; b=$(lastrun); [ -n "$b" ] && net "$b"; gstate; }
