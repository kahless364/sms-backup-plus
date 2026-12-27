# U-073: the plan's commands as functions. At the head of every call, from the repository root:
#   export WORK=<the work folder the brief names>; . sdlc/artifacts/build/sprints/sprint-025/U-073/evidence/tools/s73.sh
unset MSYS_NO_PATHCONV
SP=sdlc/artifacts/build/sprints; W=$SP/sprint-025/U-073; E=${E73:-$W/evidence}; TT=$W/evidence/tools; LOG=$W/implementation-log.md; ML=$E/mutation-log.md
T=$SP/sprint-020/U-063/evidence/tools; T68=$SP/sprint-024/U-068/evidence/tools; T71=$SP/sprint-025/U-071/evidence/tools
R=app/build/test-results/testDebugUnitTest; JX=app/build/reports/jacoco/jacocoTestReport/jacocoTestReport.xml; LR=app/build/reports/lint-results-debug.xml
MD=app/build/intermediates/merged_manifests; MAP=app/build/outputs/mapping/release; VM=gradle/verification-metadata.xml
APKD=app/build/outputs/apk/debug/app-debug.apk; APKR=app/build/outputs/apk/release/app-release-unsigned.apk
CODE="app k9mail-vendored metadata build.gradle settings.gradle gradle gradle.properties gradlew gradlew.bat"
CONFS="releaseRuntimeClasspath debugRuntimeClasspath debugUnitTestRuntimeClasspath"
[ -f settings.gradle ] && [ -d "$SP" ] || { echo "s73=STOP not at the repository root"; return 1; }
[ -n "$WORK" ] || { echo "s73=STOP WORK is not set"; return 1; }
L=$WORK/logs; mkdir -p "$L" "$WORK/keep" "$WORK/out" "$E/mutations" || return 1
py() { python -B -I -X utf8 "$@"; }
u() { py "${U73:-$TT/u073.py}" "$@"; }
SDK="$(py $T68/sdk_dir.py | tr -d '\r')"; AAPT2="$SDK/build-tools/36.0.0/aapt2"; JDKBIN="$(command ls -d "/c/Program Files/Java/"jdk-25* | tail -n 1)/bin"
OFF="--console=plain --offline --no-build-cache --no-configuration-cache -Pandroid.builder.sdkDownload=false"        # every run but the writer pass and the lint run
ON="--console=plain --no-configuration-cache -Pandroid.builder.sdkDownload=false"                                      # the Android plugin never fetches an SDK package
TEST=":app:testDebugUnitTest --rerun"
GATES="clean :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestReport :app:jacocoTestCoverageVerification :app:assembleRelease"
san() { : > "$2"; py $T/sanitize.py "$@" || echo "san=STOP $2"; }                  # an empty file is a failed record
net() { local f="$L/$1.log"; if grep -qiE '(status code|response code:?|HTTP/[0-9.]+):? *(403|429)([^0-9]|$)|too many requests|retry-after' "$f"; then echo "net=REFUSED: row D1"
  elif grep -qE '(Connect|Read|Connection|connect) timed out|Connection reset|UnknownHostException|Could not (GET|HEAD)' "$f"; then echo "net=FAULT: row D2"; else echo "net=ok"; fi; }
busy() { "$JDKBIN/jps.exe" -l 2>/dev/null | tr -d '\r' | grep 'GradleWrapperMain' | sed 's/^[0-9]* //' | sort | uniq -c; ./gradlew --status 2>/dev/null | grep -E ' BUSY '; echo "busy-end"; }
passed() { [ "$(tail -n 1 "$L/$1.log")" = "exit=0" ]; }

# run <name> <Gradle arguments>: one Gradle run in the foreground; a log is never overwritten
run() { local n=$1 b; shift; RAN=no; [ -e "$L/$n.log" ] && { echo "run=STOP $n.log exists: use the Repeat command"; return 1; }
  case "$*" in *refresh-dependencies*|*dependency-verification*) echo "run=STOP not allowed in this story"; return 1 ;; esac
  case "$*" in *write-verification-metadata*) case "$n" in *-writer) ;; *) echo "run=STOP writer mode"; return 1 ;; esac ;; esac
  case "$*" in *warning-mode*) case "$n" in *-wm) ;; *) echo "run=STOP --warning-mode hides the compiler's warnings: only wm has it"; return 1 ;; esac ;; esac
  b=$(busy); [ "$b" = busy-end ] || { echo "$b"; echo "run=STOP Gradle is in use"; return 1; }
  case "$*" in *testDebugUnitTest*) rm -rf app/build/test-results/testDebugUnitTest ;; esac; RAN=yes; echo "$n started $(date -u +%H:%M:%S)"
  ./gradlew "$@" > "$L/$n.log" 2>&1; echo "exit=$?" >> "$L/$n.log"; echo "$n ended $(date -u +%H:%M:%S)"
  grep -E '^BUILD |^exit=|tests completed' "$L/$n.log"; net "$n"; case "$*" in *--offline*) grep -qE 'Dependency verification failed|No cached version|Could not resolve' "$L/$n.log" && echo "deps=FAILED: row D1a" ;; esac; if grep -lq 'robolectric-download-lock' "$L/$n.log" $R/*.xml 2>/dev/null; then echo "lock=YES: row D3"; fi; passed "$n"; }      # true only after exit=0

# --- the dependency-changing increments ---
# writer <increment> [<run prefix>]: the file is HEAD's again, then ONE writer pass
writer() { local k=$1 n=${2:-$1}; git -c core.autocrlf=true restore --source=HEAD --worktree -- $VM; [ -z "$(git status --porcelain -- $VM)" ] || { echo "writer=STOP $VM is not HEAD's"; return 1; }
  cp $VM "$WORK/$k-vm-old.xml"; run $n-writer $ON --write-verification-metadata sha256 --continue clean help test lint jacocoTestReport assembleRelease :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification
  [ $RAN = yes ] && [ -s $LR ] && cp $LR "$WORK/$k-lint.xml"; [ $RAN = yes ] && echo "$n-writer" > "$WORK/$k-lint-run"; }
proof() { local k=$1; { echo "components before $(grep -c '<component ' "$WORK/$k-vm-old.xml") after $(grep -c '<component ' $VM)"; py $T71/vm_proof.py "$WORK/$k-vm-old.xml" $VM $E/$k-vm-added.txt; echo "vm-proof-exit=$?"; echo "also-trust=$(grep -c 'also-trust' $VM)"
  u comps $k "$WORK/$k-vm-old.xml" $E/$k-vm-added.txt; py $T71/cold_meta.py $VM "$HOME/.gradle/caches/modules-2/files-2.1" "$WORK/$k-vm-old.xml"; echo "cold-meta-exit=$?"; } > "$WORK/out/$k-proof" 2>&1; san "$WORK/out/$k-proof" $E/$k-vm-proof.txt; cat $E/$k-vm-proof.txt; }
# pub <increment>: each added checksum against the one the repository publishes; no Gradle, no artifact; a second call asks only for what is missing
pub() { u published "$WORK/$1-vm-old.xml" $VM $E/$1-published.txt > "$WORK/out/$1-pub" 2>&1; cat "$WORK/out/$1-pub"; }
# lintev <increment>: ids and counts of its last lint result, and what is new against the baseline run I0
lintev() { local k=$1 log; log="$L/$(cat "$WORK/$k-lint-run").log"; { py $T68/lint_ids.py "$WORK/$k-lint.xml"; echo "baseline-entries $(grep -c '^ *<issue *$' app/lint-baseline.xml)"; grep -hE 'Lint found|listed in the baseline file' "$log" | sort -u; u lint "$WORK/I0-lint.xml" "$WORK/$k-lint.xml"; } > "$WORK/out/$k-lint" 2>&1
  san "$WORK/out/$k-lint" $E/$k-lint.txt; cat $E/$k-lint.txt; }
# lint <increment> [<run prefix>]
lint() { run ${2:-$1}-lint $ON :app:lintDebug; [ $RAN = yes ] || return 1; [ -s $LR ] && cp $LR "$WORK/$1-lint.xml"; echo "${2:-$1}-lint" > "$WORK/$1-lint-run"; lintev $1; }

# state73: the build files and the verification file a record was made on
state73() { echo "state $(git hash-object app/build.gradle k9mail-vendored/build.gradle $VM | cut -c1-12 | paste -sd' ')"; }
# wm <increment> <previous increment or -> [<run prefix>]: Gradle's own warnings, and at a raise AC-14 (f)'s enforced :app:assembleDebug; nothing about the compilers is read from it
wm() { local k=$1 p=${2:?} n=${3:-$1} f; f=$E/$k-gradle-warnings.txt; run $n-wm $OFF --warning-mode all clean :app:assembleDebug || return 1; state73 > "$WORK/out/$k-wm"
  u wm "$L/$n-wm.log" "$WORK/out/$k-wm" $([ "$p" = - ] || echo "$E/$p-gradle-warnings.txt") | tee "$WORK/out/$k-wm-screen"; { cat "$WORK/out/$k-wm"; grep -E '^(NEW|GONE|gradle-warnings|STOP|wm-exit)' "$WORK/out/$k-wm-screen"; echo "run $n-wm $(tail -n 1 "$L/$n-wm.log")"; } > "$WORK/out/$k-wm-all"; san "$WORK/out/$k-wm-all" $f; }

# gates <increment> [<run prefix>]: one run with every gate, then a short report for each of the three classpaths
gates() { local k=$1 n=${2:-$1} c; run $n-gates $OFF $GATES || return 1; echo "$n" > "$WORK/$k-gates-name"
  for c in $CONFS; do run $n-$c $OFF :app:dependencies --configuration $c || { echo "gates=STOP the report $c did not pass"; return 1; }; done; }

# --- the records of the last gates run: rec <increment> <previous increment or -> ---
rec() { local k=${1:?} p=${2:?} m n a f c q; [ "$p" = - ] && p=; m=$(cat "$WORK/$k-gates-name"); n=$m-gates; passed $n || { echo "rec=STOP the run $n did not pass"; return 1; }
  san "$L/$n.log" $E/$k-gates.txt --grep '^(BUILD |FAILURE|> Task :app:(assemble|testDebug|jacoco|minify)|exit=)|tests completed|FAILED$'
  { py $T/junit_totals.py $R; echo "count $(git grep --untracked -h '@Test' -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c '@Test')"; echo "ignore $(git grep --untracked -hE '^\s*@Ignore(\s|\(|$)' -- app/src/test | wc -l)"; u ac23 $R; } > $E/$k-cases.txt
  cp $JX "$WORK/$k-jacoco.xml"; { py $T71/cov_floors.py app/build.gradle $JX; echo "floors-exit=$?"; } > $E/$k-coverage.txt; py $T71/jacoco_class_lines.py $JX > $E/$k-classes.txt; py $T68/jacoco_inventory.py $JX $E/$k-inventory.json > /dev/null
  q=; [ -n "$p" ] && q="$L/$(cat "$WORK/$p-run").log"
  { u ctx "$L/$n.log"; py $T71/inv_check.py kwarn "$L/$n.log" ${q:+"$q"}; grep -nE '^warning: |\.java:[0-9]+: warning: ' "$L/$n.log" | cut -d: -f2- | sed 's/^/JAVAC /'; } > "$WORK/out/$k-warn" 2>&1; san "$WORK/out/$k-warn" $E/$k-warnings.txt
  for a in debug release; do c=Debug; f=$APKD; [ $a = release ] && { c=Release; f=$APKR; }; cp $MD/$a/process${c}Manifest/AndroidManifest.xml $E/$k-merged-$a.xml; "$AAPT2" dump xmltree --file AndroidManifest.xml $f > $E/$k-packaged-$a.txt; "$AAPT2" dump resources $f > "$WORK/$k-res-$a.txt"
    echo "$a $(py $T71/r8_check.py zip-list $f $E/$k-entries-$a.txt | tr -d '\r') so=$(grep -c '\.so$' $E/$k-entries-$a.txt) sha256=$(sha256sum $f | cut -d' ' -f1)"; done > $E/$k-apk.txt
  { "$JDKBIN/javap" -v -cp app/build/intermediates/javac/debug/compileDebugJavaWithJavac/classes com.zegoggles.smssync.App | grep 'major'; "$JDKBIN/javap" -v -cp app/build/intermediates/built_in_kotlinc/debug/compileDebugKotlin/classes com.zegoggles.smssync.service.BackupWorker | grep 'major'
    "$JDKBIN/javap" -v -cp k9mail-vendored/build/intermediates/javac/debug/compileDebugJavaWithJavac/classes com.fsck.k9.mail.Address | grep 'major'; } | tr -d ' \r' | paste -sd' ' >> $E/$k-apk.txt
  echo "SwitchingProvider $(for a in debug release; do grep -c SwitchingProvider app/build/generated/hilt/component_sources/$a/com/zegoggles/smssync/DaggerApp_HiltComponents_SingletonC.java; done | paste -sd' ')" >> $E/$k-apk.txt
  grep -oE '^([A-Za-z0-9_.$]+) -> \1:' $MAP/mapping.txt | sed 's/ -> .*//' | LC_ALL=C sort > $E/$k-kept-names.txt; cp $MAP/mapping.txt "$WORK/$k-mapping.txt"
  san $MAP/configuration.txt "$WORK/out/$k-conf"; py $T71/r8_check.py normalize "$WORK/out/$k-conf" "$WORK/out/$k-conf2" > /dev/null
  sed -E 's#^=== lib:(lifecycle[a-z-]*|savedstate|room-runtime)-android/#=== lib:\1/#' "$WORK/out/$k-conf2" > $E/$k-configuration.txt      # the -android part is compared with the library it was
  for c in $CONFS; do py $T71/deps_resolved.py "$L/$m-$c.log" $c $E/$k-$c.txt "$WORK/out/$k-$c-tree.txt" | sed "s/^/$c /"; done >> $E/$k-apk.txt
  inv $k >> $E/$k-apk.txt; state73 >> $E/$k-apk.txt; echo "$n" > "$WORK/$k-run"; [ -n "$p" ] && cmp73 $k $p
  head -n 3 $E/$k-cases.txt; echo "components $(grep -c '<component ' $VM)"; grep -E '^STOP|exit=' $E/$k-cases.txt; tail -n 2 $E/$k-coverage.txt; cat $E/$k-apk.txt; grep -E '^(ctx|TASK|STOP|NEW-W|GONE-W|kotlin-w|JAVAC)' $E/$k-warnings.txt
  for f in gates.txt cases.txt coverage.txt classes.txt inventory.json warnings.txt merged-debug.xml merged-release.xml packaged-debug.txt packaged-release.txt entries-debug.txt entries-release.txt apk.txt kept-names.txt configuration.txt $(printf '%s.txt ' $CONFS); do [ -s "$E/$k-$f" ] || echo "rec=STOP empty record $k-$f"; done; seen $k && echo "rec=done $k" || echo "rec=STOP the check of the compiler's warnings: row D5a, or D5 if ctx-exit=1"; }
seen() { grep -qx 'ctx-exit=0' $E/$1-warnings.txt && grep -qx 'kwarn-exit=0' $E/$1-warnings.txt; }
inv() { local k=$1 a F G S='androidx.work.impl.foreground.SystemForegroundService"' B='com.zegoggles.smssync.receiver.BackupBroadcastReceiver"'; for a in debug release; do F=$E/$k-packaged-$a.txt; G=$E/$k-merged-$a.xml
  echo "INV $a fgs=$(grep -A4 "=\"$S" $F | grep -c 'foregroundServiceType(0x01010599)=0x00000001')/$(grep -A6 "$S" $G | grep -c 'foregroundServiceType="dataSync"') init=$(grep -c InitializationProvider $F)/$(grep -c 'InitializationProvider"' $G) bbr=$(grep -A2 "=\"$B" $F | grep -c 'exported(0x01010010)=true')/$(grep -A5 "=\"$B" $F | grep -c '"com.zegoggles.smssync.BACKUP"') min=$(grep -c 'android:minSdkVersion="24"' $G) target=$(grep -c 'android:targetSdkVersion="35"' $G)"; done; }
# cmp73 <increment> <previous>: against the previous one each difference is judged by the forecast of section 3 (W0 is the raise, W only a comment); against I0 it is listed
cmp73() { local k=$1 p=$2 q a c f w; for q in $p I0; do w="$WORK/out/$k-cmp-$q"; f=$k; case $k in W0) f=W ;; W) f=none ;; esac; [ $q = $p ] || f=-
  { echo "#### $k against $q"
  for a in debug release; do echo "== merged manifest $a"; u manifest $E/$q-merged-$a.xml $E/$k-merged-$a.xml $f; echo "== packaged manifest $a"; u packaged $E/$q-packaged-$a.txt $E/$k-packaged-$a.txt "$WORK/$q-res-$a.txt" "$WORK/$k-res-$a.txt" $f; echo "== APK entries $a"; u entries $a $E/$q-entries-$a.txt $E/$k-entries-$a.txt $f; done
  for c in $CONFS; do echo "== $c"; u coords $E/$q-$c.txt $E/$k-$c.txt $f $(case $c in *UnitTest*) echo test ;; esac); done
  echo "== R8 kept names"; u kept $E/$q-kept-names.txt $E/$k-kept-names.txt $f; echo "== R8 configuration"; u rules $E/$q-configuration.txt $E/$k-configuration.txt $f
  echo "== mapping of the app and the mail library"; u names "$WORK/$q-mapping.txt" "$WORK/$k-mapping.txt"
  echo "== coverage"; py $T71/r8_check.py cov-diff $E/$q-classes.txt $E/$k-classes.txt "$WORK/$q-jacoco.xml" "$WORK/$k-jacoco.xml"; echo "cov-diff-exit=$?"; } > "$w" 2>&1; u verdict "$w" > "$w-v"; { echo; cat "$w-v"; } >> "$w"; [ $q = I0 ] && break; done
  { cat "$WORK/out/$k-cmp-$p"; [ $p = I0 ] || cat "$WORK/out/$k-cmp-I0"; } > "$WORK/out/$k-cmp"; san "$WORK/out/$k-cmp" $E/$k-compare.txt; cat "$WORK/out/$k-cmp-$p"; [ $p = I0 ] || { echo "against I0:"; grep -E '^VERDICT|broke' "$WORK/out/$k-cmp-I0-v"; }; }

# --- faults: write-ahead, one run, judge, restore, in one call: inj <id> [<name>] ---
inj() { local i=$1 n=${2:-$1}; u inject $i "$WORK/keep" $ML || { ls "$WORK/keep" | sed 's/^/NOT RESTORED /'; return 1; }
  run $n $OFF $TEST $(u classes $i); [ $RAN = yes ] && { grep -E '^BUILD |^exit=' "$L/$n.log"; u judge $i $R "$L/$n.log"; } > "$WORK/out/$n-judge" 2>&1; u restore $i "$WORK/keep" $ML
  if [ $RAN = yes ]; then san "$WORK/out/$n-judge" $E/mutations/$n.txt; { grep -E '^(RESULT|SET)' $E/mutations/$n.txt | sed "s/^/- $n: /"; echo "- $n: git diff -- app/src/main has $(git diff -- app/src/main | wc -l | tr -d ' ') lines"; } | tee -a $ML
  else echo "- $n: no run; the fault was taken out again" | tee -a $ML; echo "inj=STOP no run"; fi; git status --porcelain -- app/src/main; ls "$WORK/keep" | sed 's/^/NOT RESTORED /'; }

# --- the commit: commit73 <increment> "<message>" <files outside the story's folder>; explicit paths only ---
commit73() { local k=$1 m=$2 own; shift 2; git diff --cached --quiet || { echo "commit=STOP the index is not clean"; return 1; }
  [ -z "$(ls "$WORK/keep")" ] || { echo "commit=STOP a fault is not restored"; return 1; }
  [ "$(git status --porcelain --untracked-files=all -- $CODE | cut -c4- | LC_ALL=C sort)" = "$(printf '%s\n' "$@" | LC_ALL=C sort)" ] || { echo "commit=STOP not exactly the named files have changed:"; git status --porcelain --untracked-files=all -- $CODE; return 1; }
  own=$(git ls-files --others --modified --exclude-standard -- $E $LOG); py $T71/scan.py $own > "$WORK/out/$k-scan" 2>&1 || { cat "$WORK/out/$k-scan"; echo "commit=STOP scan"; return 1; }
  seen $k || { echo "commit=STOP the check of the compiler's warnings: row D5a, or D5 if ctx-exit=1"; return 1; }
  grep -qx "$(state73)" $E/$k-apk.txt && grep -qx "$(state73)" $E/$k-gradle-warnings.txt && grep -qx 'wm-exit=0' $E/$k-gradle-warnings.txt || { echo "commit=STOP the records of gates or wm are missing or of another state of the build files"; return 1; }
  case " $* " in *" $VM "*) grep -qx 'vm-proof-exit=0' $E/$k-vm-proof.txt && grep -qx 'also-trust=0' $E/$k-vm-proof.txt || { echo "commit=STOP the additions-only proof: row D6"; return 1; } ;; esac
  case " $* " in *" $VM "*) git show HEAD:$VM > "$WORK/out/$k-vm-head.xml"; u complete "$WORK/out/$k-vm-head.xml" $VM $E/$k-published.txt && [ "$(tail -n 1 "$WORK/out/$k-pub" 2>/dev/null)" = published-exit=0 ] || { echo "commit=STOP the comparison of the checksums: row D15"; return 1; } ;; esac
  git add -- "$@" $own 2>/dev/null; git diff --cached --name-only > "$WORK/out/$k-staged"; printf '%s\n' "$@" | grep -vxFf "$WORK/out/$k-staged" && { echo "commit=STOP not staged"; return 1; }
  git commit -q -m "U-073 $k: $m" -m "Co-Authored-By: Claude Opus 5.6 <noreply$(printf '\100')anthropic.com>"; git log -1 --format='%H %s'; git show --stat --format= HEAD -- $CODE; git status --porcelain -- $CODE; echo "commit=done $k"; }
tools73() { local b f n=0; while read -r b f; do [ "$(git hash-object "$f" 2>/dev/null)" = "$b" ] || { echo "tool-DIFFERS $f"; n=1; }; done <<LIST
c0d7be473761541285d9f4d07b66507d99aeedd1 $T/sanitize.py
f00abbea237465b2014fba23c989b5134aa66045 $T/junit_totals.py
932ae9786c6ecfec0bac2de3a7dee27376f88680 $T68/sdk_dir.py
b595090d10fcf8f237e452e2d4d813257472855a $T68/lint_ids.py
fc90292c488b1c4fd8492ad802f59fdfa17e900d $T68/jacoco_inventory.py
e51fd0a265e60b93a008665d045081c5573361cd $T71/r8_check.py
522ea48bfc0a0d8cdf9f4b6edbbc95ce39345cc4 $T71/inv_check.py
6c8679cd79ce3129161da11e2aa15702236caa32 $T71/jacoco_class_lines.py
7af8647c9bef62c1d6d5975c658a601d8aa77ee5 $T71/cov_floors.py
4af9b32aa1c860a9d9706a2c3b6e8ed5eef05278 $T71/vm_proof.py
dce2a40667c577acb946ed98022de04cd7acf554 $T71/cold_meta.py
aa71a23d3aaa5d52e0d381cf7913666d93d31e25 $T71/deps_resolved.py
e505d41313a5ef252a9ff004be4dc6d11abdf10c $T71/scan.py
LIST
  [ $n = 0 ] && echo "tools=ok"; }
# resume73 <last finished increment>: the check that opens a session
resume73() { git log --format='%h %s' --grep='^U-073 ' -n 10 | cat; git status --porcelain --untracked-files=all -- $CODE; echo "porcelain-end"; git diff --cached --name-only; echo "index-end"; ls "$WORK/keep"; echo "keep-end"; u state $(case $1 in W) echo W-comment ;; *) echo $1 ;; esac) | grep -E 'BAD|exit'; tools73
  for f in jacoco.xml mapping.txt res-debug.txt res-release.txt run; do [ -s "$WORK/$1-$f" ] && [ -s "$WORK/I0-$f" ] && echo "work $f ok" || echo "work $f MISSING: row D14"; done
  py $T71/jacoco_class_lines.py "$WORK/$1-jacoco.xml" > "$WORK/out/resume-classes" 2>/dev/null; [ "$(tr -d '\r' < "$WORK/out/resume-classes" | sha256sum)" = "$(tr -d '\r' < $E/$1-classes.txt | sha256sum)" ] && echo "work jacoco.xml gives the committed record ok" || echo "work jacoco.xml DIFFERS from the committed record: row D14"; busy; }
