# U-072: the plan's commands as functions. In every call, from the repository root:
#   export WORK=<the story's work folder>; . sdlc/artifacts/build/sprints/sprint-025/U-072/evidence/tools/s72.sh
unset MSYS_NO_PATHCONV
SP=sdlc/artifacts/build/sprints; W=$SP/sprint-025/U-072; E=$W/evidence; TT=$E/tools; LOG=$W/implementation-log.md
TL=$SP/sprint-025/U-071/evidence/tools; T=$SP/sprint-020/U-063/evidence/tools; T68=$SP/sprint-024/U-068/evidence/tools
R=app/build/test-results/testDebugUnitTest; JX=app/build/reports/jacoco/jacocoTestReport/jacocoTestReport.xml
MD=app/build/intermediates/merged_manifests; MAP=app/build/outputs/mapping/release; LR=app/build/reports/lint-results-debug.xml
APKD=app/build/outputs/apk/debug/app-debug.apk; APKR=app/build/outputs/apk/release/app-release-unsigned.apk
NC='--no-build-cache --no-configuration-cache -Pandroid.builder.sdkDownload=false'   # the last one: AGP must never fetch an SDK package
PY='python -I -X utf8'
SRC='app k9mail-vendored metadata gradle gradlew gradlew.bat build.gradle settings.gradle gradle.properties'
BUILD="$SRC .github sdlc/artifacts/engagement/code-location.md DEVELOPMENT.md"
GA='^(BUILD |FAILURE|> Task :app:|exit=)|tests completed|FAILED$'
WR='^w: |^e: |[Ww]arning|WARNING|[Dd]eprecat|scheduled to be removed|will fail with an error|is not supported|error:'
LF='^(BUILD |FAILURE|exit=)|Lint found|listed in the baseline file|First failure|Wrote .*report'
[ -f settings.gradle ] && [ -d "$SP" ] || { echo "s72=STOP not at the repository root"; return 1; }
[ -n "$WORK" ] || { echo "s72=STOP WORK is not set"; return 1; }
SDK="$($PY $T68/sdk_dir.py | tr -d '\r')"; AAPT2="$SDK/build-tools/36.0.0/aapt2"
JDKBIN="$(command ls -d "/c/Program Files/Java/"jdk-25* | tail -n 1)/bin"
START=$(sed -n 's/^- START=\([0-9a-f]\{40\}\)$/\1/p' "$LOG" 2>/dev/null | head -n 1)

outside() { # <folder>: absolute, and neither it nor a parent is a repository
  local d r; d=$(cygpath -u "$1"); r=$(cygpath -u "$(git rev-parse --show-toplevel)")
  case "$d" in /?*) ;; *) echo "outside=no not absolute"; return 1 ;; esac
  case "$d/" in "$r"/*) echo "outside=no inside the repository"; return 1 ;; esac
  while [ "$d" != "$(dirname "$d")" ]; do [ -e "$d/.git" ] && { echo "outside=no a parent is a repository"; return 1; }; d=$(dirname "$d"); done; echo "outside=ok"; }
outside "$WORK" > /dev/null || { echo "s72=STOP WORK is inside a repository or not absolute"; return 1; }
mkdir -p "$WORK/logs" "$WORK/out" || { echo "s72=STOP WORK cannot be used"; return 1; }

# --- from the U-071 plan, 4.0 (gstate, rs, net, again, keeplog, base), shortened to this story ---
gstate() { local o f s pid cls; o=$("$JDKBIN/jps.exe" -l 2>/dev/null) || { echo "jps-failed stop"; return 1; }
  printf '%s\n' "$o" | tr -d '\r' | grep -iE 'gradle|KotlinCompileDaemon' | while read -r pid cls; do
    case "$cls" in
      *KotlinCompileDaemon) echo "kotlin-daemon recorded" ;;
      *GradleDaemon) f=$(command ls -t "$HOME"/.gradle/daemon/*/daemon-$pid.out.log 2>/dev/null | head -n 1)
        s=$(grep -oE 'Marking the daemon as (idle|busy)' "$f" 2>/dev/null | tail -n 1 | grep -oE 'idle|busy'); echo "gradle-daemon ${s:-unknown}" ;;
      *) echo "gradle-client-or-worker build" ;;
    esac; done; echo "gstate-end"; }
rs() { local f c p; git diff --cached --quiet -- "$@" || { echo "rs-refused: staged changes"; return 1; }
  for f in "$@"; do
    case "$f" in app/build.gradle|sdlc/artifacts/engagement/code-location.md) c=false ;; *) c=true ;; esac
    git -c core.autocrlf=$c restore --source=HEAD --staged --worktree -- "$f" || return 1
    [ "$(git hash-object "$f")" = "$(git rev-parse "HEAD:$f")" ] || { echo "rs-hash-differs $f"; return 1; }
  done; p=$(git status --porcelain -- "$@"); [ -z "$p" ] || { echo "$p"; return 1; }; echo "rs-ok $#"; }
net() { r=NO-LOG; [ -s "$1" ] || { echo "net=NO-LOG"; return 1; }; r=ok
  if grep -qiE '(status code|response code:?|HTTP/[0-9.]+):? *(401|403|429|5[0-9][0-9])([^0-9]|$)|too many requests|retry-after|(^|[^a-z])rate[ -]?limit(s|ed|ing|ations?|[ -]?(exceeded|reached)|[a-z]*(exception|error)|er +(rejected|denied|refused))?([^a-z]|$)|quota exceeded' "$1"; then r=REFUSED
  elif grep -qE '(Connect|Read|Connection|connect) timed out|Connection reset|UnknownHostException|No such host' "$1"; then r=FAULT
  elif grep -qE 'Could not (GET|HEAD|download|get resource)' "$1"; then r=OTHER; fi
  echo "net=$r $(tail -n 1 "$1" | grep '^exit=' || echo no-exit-line)"
  grep -E 'Could not (GET|HEAD|get resource)' "$1" | grep -oE "https?://[^' ]+" | sed -E 's#^https?://([^/]+)/.*/([^/]+)$#net-file \1 \2#' | LC_ALL=C sort -u
  [ $r = ok ]; }
again() { net "$1"; case $r in ok|FAULT) echo "again=yes" ;; *) echo "again=no $r"; return 1 ;; esac; }
keeplog() { local n=1; [ -s "$1" ] || { echo "keep=no missing or empty"; return 1; }; while [ -e "${1%.log}-attempt$n.log" ]; do n=$((n + 1)); done; mv -- "$1" "${1%.log}-attempt$n.log" && echo "keep=ok attempt$n"; }
lastrun() { local f; f=$(command ls -t "$WORK/logs" | head -n 1); [ -n "$f" ] && echo "$WORK/logs/$f"; }   # logs/ holds raw Gradle logs only
base72() { if [ -s "$WORK/$1-jacoco.xml" ] && [ "$($PY $TL/jacoco_class_lines.py "$WORK/$1-jacoco.xml" | tr -d '\r' | sha256sum)" = "$(tr -d '\r' < $E/$1-jacoco-classes.txt | sha256sum)" ]; then echo "base-ok $1"; else echo "base-MISSING $1"; return 1; fi; }

# --- every Gradle run ---
grun() { # <log name> <Gradle arguments>; GDIR: folder to run in (the copy), default the repository
  local n=$1 L g p d=${GDIR:-.}; shift; L=$WORK/logs/$n.log
  [ -e "$L" ] && { echo "grun=STOP this log exists: again and keeplog first"; return 1; }
  case " $* " in *refresh-dependencies*|*dependency-verification*|*" -F"*) echo "grun=STOP no refresh, no weaker verification (rulings 136, 138)"; return 1 ;;
    *write-verification-metadata*|*" -M"*) case "$n" in *-writer) ;; *) echo "grun=STOP writer mode"; return 1 ;; esac ;; esac
  p=$(lastrun); if [ -n "$p" ]; then net "$p" > /dev/null; case $r in ok|FAULT) ;; *) [ "$GO_AFTER" = "$(basename "$p")" ] || { echo "grun=STOP the last run ended with net=$r"; return 1; } ;; esac; fi   # GO_AFTER: only on the orchestrator's quoted decision
  [ -e "$WORK/out/PROBE-REFUSED" ] && [ "$GO_AFTER" != probe ] && { echo "grun=STOP the probe's download was refused; GO_AFTER=probe only on the orchestrator's quoted decision"; return 1; }
  g=$(gstate); printf '%s\n' "$g"; printf '%s\n' "$g" | grep -qE 'build$|busy|unknown|jps-failed' && { echo "grun=STOP a build is in progress or unknown"; return 1; }
  echo "started $(date -u +%Y-%m-%dT%H:%M:%SZ) $n"
  ( cd "$d" && ./gradlew --console=plain $NC "$@" ) > "$L" 2>&1; echo "exit=$?" >> "$L"
  echo "ended $(date -u +%Y-%m-%dT%H:%M:%SZ) $n"; net "$L"; }
gate() { git rev-parse HEAD > "$WORK/out/${1:?}-head"; grun "$1-gates" clean :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestReport :app:jacocoTestCoverageVerification :app:assembleRelease; }

# --- evidence ---
fresh() { local k=${1:?} f; shift; for f in "$@"; do rm -f -- "${E:?}/${k:?}-${f:?}"; done; }   # a failed tool must leave no file of an earlier attempt
ev_t() { local k=${1:?} b=$WORK/logs/I0-gates.log; fresh $k gates.txt cases.txt jacoco-inventory.json junit-totals.txt jacoco-packages.txt jacoco-classes.txt coverage.txt kotlin-warnings.txt javac.txt
  $PY $T/sanitize.py "$WORK/logs/$k-gates.log" $E/$k-gates.txt --grep "$GA"
  $PY $T/junit_totals.py $R > $E/$k-junit-totals.txt; cat $E/$k-junit-totals.txt
  $PY $T/junit_cases.py $R > "$WORK/out/$k-cases.raw"; $PY $T/sanitize.py "$WORK/out/$k-cases.raw" $E/$k-cases.txt
  cp $JX "$WORK/$k-jacoco.xml"; $PY $T/jacoco_pkgs.py $JX > $E/$k-jacoco-packages.txt
  $PY $T68/jacoco_inventory.py $JX $E/$k-jacoco-inventory.json; $PY $TL/jacoco_class_lines.py $JX > $E/$k-jacoco-classes.txt
  $PY $TL/cov_floors.py app/build.gradle $JX > $E/$k-coverage.txt; echo "cov-floors-exit=$?"
  [ $k = I0 ] && b=; $PY $TL/inv_check.py kwarn "$WORK/logs/$k-gates.log" ${b:+"$b"} > "$WORK/out/$k-kwarn.raw"; $PY $T/sanitize.py "$WORK/out/$k-kwarn.raw" $E/$k-kotlin-warnings.txt; tail -n 2 $E/$k-kotlin-warnings.txt
  $PY $TT/check72.py javac "$WORK/logs/$k-gates.log" ${b:+"$b"} > "$WORK/out/$k-javac.raw"; $PY $T/sanitize.py "$WORK/out/$k-javac.raw" $E/$k-javac.txt; tail -n 1 $E/$k-javac.txt
  { git grep --untracked -h "@Test" -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"; git grep -nE '^\s*@Ignore(\s|\(|$)' -- app/src/test; } > "$WORK/out/$k-count.txt"; head -n 1 "$WORK/out/$k-count.txt"; }
ev_apk() { local k=${1:?}; cp $APKD "$WORK/$k-debug.apk"; cp $APKR "$WORK/$k-release.apk"; $PY $TT/check72.py crc $APKD $E/$k-apk-crc-debug.txt; $PY $TT/check72.py crc $APKR $E/$k-apk-crc-release.txt; }
ev_b() { local k=${1:?} a f p
  fresh $k merged-debug.xml merged-release.xml configuration.txt configuration-norm.txt seeds-core.txt usage-core.txt services.txt apk-entries-debug.txt apk-entries-release.txt; ev_apk $k
  find app/build/generated/ksp -type f | sed 's#.*/generated/ksp/##' | LC_ALL=C sort > $E/$k-ksp-files.txt
  cp $MD/debug/processDebugManifest/AndroidManifest.xml $E/$k-merged-debug.xml; cp $MD/release/processReleaseManifest/AndroidManifest.xml $E/$k-merged-release.xml
  "$AAPT2" dump xmltree --file AndroidManifest.xml $APKD > $E/$k-manifest-debug.txt; "$AAPT2" dump xmltree --file AndroidManifest.xml $APKR > $E/$k-manifest-release.txt
  grep -oE '^([A-Za-z0-9_.$]+) -> \1:' $MAP/mapping.txt | sed 's/ -> .*//' | LC_ALL=C sort > $E/$k-kept-names-all.txt
  grep -E '^(com\.zegoggles\.smssync|com\.fsck\.k9|com\.google\.crypto\.tink|androidx\.work)\.' $E/$k-kept-names-all.txt > $E/$k-kept-names.txt
  $PY $T/sanitize.py $MAP/configuration.txt $E/$k-configuration.txt; $PY $TL/r8_check.py normalize $E/$k-configuration.txt $E/$k-configuration-norm.txt
  $PY $TL/r8_check.py core $MAP/seeds.txt $E/$k-seeds-core.txt; $PY $TL/r8_check.py core $MAP/usage.txt $E/$k-usage-core.txt
  $PY $TL/r8_check.py services $APKR $MAP/mapping.txt $E/$k-services.txt; cp $MAP/mapping.txt "$WORK/$k-mapping.txt"
  { for a in debug release; do f=$APKD; [ $a = release ] && f=$APKR; echo "$a $($PY $TL/r8_check.py zip-list $f $E/$k-apk-entries-$a.txt | tr -d '\r') size=$(stat -c %s $f) sha256=$(sha256sum $f | cut -d' ' -f1)"; done
    echo "mapping-lines=$(wc -l < $MAP/mapping.txt) kept-names=$(wc -l < $E/$k-kept-names.txt)"; } > $E/$k-apk.txt; cat $E/$k-apk.txt
  { command ls -1 $MAP; $PY $TL/r8_check.py rules $E/$k-configuration-norm.txt app/proguard-rules.pro; echo "rules-exit=$?"
    $PY $TL/r8_check.py closure $E/$k-manifest-release.txt $MAP/mapping.txt; echo "closure-exit=$?"; grep -E '^# (compiler|compiler_version|min_api):' $MAP/mapping.txt; } > $E/$k-r8.txt; grep -E 'exit=|^# min_api' $E/$k-r8.txt
  { for a in debug release; do f=$APKD; [ $a = release ] && f=$APKR; p=$("$AAPT2" dump resources $f | grep -A1 'xml/backup_descriptor$' | grep -o '(file) [^ ]*' | cut -d' ' -f2)
      echo "== $a"; "$AAPT2" dump xmltree --file "$p" $f | sed 's/^ *//'; done; } > $E/$k-backup-descriptor.txt; echo "backup-exclude=$(grep -c 'E: exclude' $E/$k-backup-descriptor.txt)"; }

# --- comparisons; every line with "exit=" must say 0 ---
eqf() { local x="${2##*/} vs ${1##*/}" q; [ -s "$1" ] && [ -s "$2" ] || { echo "$x exit=missing"; return 1; }; git -c core.autocrlf=false diff --no-index --quiet -- "$1" "$2"; q=$?; echo "$x exit=$q"; return $q; }
cmp_t() { local k=${1:?} p; for p in I0 $2; do sed 's/^files=[0-9]* //' $E/$p-junit-totals.txt > "$WORK/out/t-$p"; sed 's/^files=[0-9]* //' $E/$k-junit-totals.txt > "$WORK/out/t-$k"; eqf "$WORK/out/t-$p" "$WORK/out/t-$k"; eqf $E/$p-cases.txt $E/$k-cases.txt; done
  eqf "$WORK/out/I0-count.txt" "$WORK/out/$k-count.txt"
  echo "coverage vs I0:"; $PY $TL/r8_check.py cov-diff $E/I0-jacoco-classes.txt $E/$k-jacoco-classes.txt "$WORK/I0-jacoco.xml" "$WORK/$k-jacoco.xml"; echo "cov-diff exit=$?"
  $PY $TL/inv_check.py bound $SP/sprint-025/U-071/evidence/I0-coverage.txt $E/$k-coverage.txt; echo "bound exit=$?"
  echo "classes I0 $(wc -l < $E/I0-jacoco-classes.txt) $k $(wc -l < $E/$k-jacoco-classes.txt)"
  for p in $2; do git -c core.autocrlf=false diff --no-index -U0 -- $E/$p-coverage.txt $E/$k-coverage.txt | grep -E '^[-+]com' | sed "s/^/vs-$p /"; done; }
vcs() { $PY $TT/check72.py vcs "$WORK/$2-release.apk" "$WORK/$1-release.apk" "$(cat "$WORK/out/$2-head")" "$(cat "$WORK/out/$1-head")"; echo "vcs exit=$?"; }   # the one entry that holds the commit id
cmp_b() { local k=${1:?} p=I0 a f; for f in kept-names.txt kept-names-all.txt seeds-core.txt usage-core.txt apk-entries-debug.txt apk-entries-release.txt ksp-files.txt services.txt backup-descriptor.txt; do eqf $E/$p-$f $E/$k-$f; done
  for a in debug release; do $PY $TL/r8_check.py same-text $E/$p-merged-$a.xml $E/$k-merged-$a.xml; echo "merged-$a exit=$?"
    $PY $TT/check72.py manifest $E/$p-manifest-$a.txt $E/$k-manifest-$a.txt; echo "packaged-$a exit=$?"
    $PY $TT/check72.py crcdiff $E/$p-apk-crc-$a.txt $E/$k-apk-crc-$a.txt AndroidManifest.xml META-INF/version-control-info.textproto; echo "content-$a exit=$?"; done; vcs $k $p
  $PY $TL/r8_check.py compare $E/$p-configuration-norm.txt $E/$k-configuration-norm.txt | grep -v '^EQUAL'; echo "configuration-norm exit=${PIPESTATUS[0]}"
  grep -v '^#' "$WORK/$p-mapping.txt" > "$WORK/out/m-$p"; grep -v '^#' "$WORK/$k-mapping.txt" > "$WORK/out/m-$k"; eqf "$WORK/out/m-$p" "$WORK/out/m-$k"
  grep -hE '^(rules|closure)-exit=' $E/$k-r8.txt | sed 's/-exit=/ exit=/'; echo "so $(grep -o 'so=[0-9]*' $E/$k-apk.txt | paste -sd' ')"; }
cmp_a() { local k=${1:?} p=${2:?} a; for a in debug release; do $PY $TT/check72.py crcdiff $E/$p-apk-crc-$a.txt $E/$k-apk-crc-$a.txt META-INF/version-control-info.textproto; echo "content-$a vs $p exit=$?"; done; vcs $k $p; }
dexwhy() { local a k=${1:?}; mkdir -p "$WORK/out/dex"; for a in debug release; do echo "== $a: references"   # row D8; no Gradle
    $PY $TT/check72.py refs "$WORK/I0-$a.apk" "$WORK/out/refs-I0-$a" > /dev/null; $PY $TT/check72.py refs "$WORK/$k-$a.apk" "$WORK/out/refs-$k-$a" > /dev/null
    git -c core.autocrlf=false diff --no-index -U0 -- "$WORK/out/refs-I0-$a" "$WORK/out/refs-$k-$a" | grep -E '^[-+](class|field|method) '; echo "== $a: instructions"
    $PY $TT/check72.py code "$WORK/I0-$a.apk" "$WORK/$k-$a.apk" "$SDK/build-tools/36.0.0/dexdump" "$WORK/out/dex"; done; }
invariants() { local k=${1:?} a F M; for a in debug release; do F=$E/$k-manifest-$a.txt; M=$E/$k-merged-$a.xml
  echo "$k $a fgs=$(grep -A4 'android:name(0x01010003)="androidx.work.impl.foreground.SystemForegroundService"' $F | grep -c 'foregroundServiceType(0x01010599)=0x00000001') init=$(grep -c InitializationProvider $F) bbr-exported=$(grep -A2 'android:name(0x01010003)="com.zegoggles.smssync.receiver.BackupBroadcastReceiver"' $F | grep -c 'exported(0x01010010)=true') bbr-action=$(grep -A5 'android:name(0x01010003)="com.zegoggles.smssync.receiver.BackupBroadcastReceiver"' $F | grep -c '"com.zegoggles.smssync.BACKUP"') merged-fgs=$(grep -A6 'androidx.work.impl.foreground.SystemForegroundService"' $M | grep -c 'foregroundServiceType="dataSync"') merged-init=$(grep -c InitializationProvider $M) merged-bbr=$(grep -A6 'com.zegoggles.smssync.receiver.BackupBroadcastReceiver"' $M | grep -cE 'exported="true"|"com.zegoggles.smssync.BACKUP"') merged-min=$(grep -c 'android:minSdkVersion="24"' $M) merged-target=$(grep -c 'android:targetSdkVersion="35"' $M)"; done; }
greps() { grep -nE "compileSdkVersion|targetSdkVersion|minSdkVersion|versionCode" app/build.gradle; grep -n 'compileSdkVersion' k9mail-vendored/build.gradle; grep -n 'Werror' app/build.gradle | tail -n 1; grep -cE "buildToolsVersion|sdkDownload" app/build.gradle build.gradle; }
sdkls() { local d; for d in platforms build-tools system-images; do echo "== $d"; command ls -1 "$SDK/$d"; done; grep -E '^(Pkg.Revision|AndroidVersion.ApiLevel)=' "$SDK/platforms/android-37.0/source.properties" | tr -d '\r'; echo "android.jar $(sha256sum "$SDK/platforms/android-37.0/android.jar" | cut -d' ' -f1)"; }
lint_ev() { local k=${1:?} log="$WORK/logs/${2:?}.log"; fresh $k lint.txt lint-ids.txt; $PY $T/sanitize.py "$log" $E/$k-lint.txt --grep "$LF"; $PY $T68/lint_ids.py $LR > "$WORK/out/$k-lint-ids.raw"; $PY $T/sanitize.py "$WORK/out/$k-lint-ids.raw" $E/$k-lint-ids.txt; cat $E/$k-lint-ids.txt; echo "baseline-entries=$(grep -c '^ *<issue *$' app/lint-baseline.xml)"; }

lintcmp() { local a; for a in "$1" "$2"; do awk '$1 ~ /^[0-9]+$/{print $2, $1}' $E/$a-lint-ids.txt | LC_ALL=C sort > "$WORK/out/$a-ids"; [ -s "$WORK/out/$a-ids" ] || { echo "lintcmp=STOP no ids in $a"; return 1; }; done
  LC_ALL=C join -a1 -a2 -e0 -o 0,1.2,2.2 "$WORK/out/$1-ids" "$WORK/out/$2-ids" | awk -v a="$1" -v b="$2" '{print ($2==$3 ? "same" : $2==0 ? "NEW" : $3==0 ? "GONE" : "COUNT"), $1, a "=" $2, b "=" $3}'; }
wm_ev() { local k=${1:?} n; $PY $T/sanitize.py "$WORK/logs/$k-wm.log" $E/$k-warnings-all.txt --grep "$WR"
  sed -E 's/[0-9]{8,}/N/g' $E/$k-warnings-all.txt | LC_ALL=C sort -u > "$WORK/out/wm-$k"; n=$(grep -c "Properties should be assigned using" "$WORK/out/wm-$k"); echo "gradle-warnings=$n"; [ "$n" -gt 0 ] || echo "wm=BLIND"
  [ $k = I0 ] || { LC_ALL=C comm -13 "$WORK/out/wm-I0" "$WORK/out/wm-$k" | sed 's/^/NEW /'; LC_ALL=C comm -23 "$WORK/out/wm-I0" "$WORK/out/wm-$k" | sed 's/^/GONE /'; }; }

# --- the scratch copy (ruling 116, Record 17) ---
mkcopy() { # <name> <commit>: a new folder $WORK/copy-<name> with that commit's build files, no .git, no build output
  local D=$WORK/copy-${1:?} n m; outside "$D" || return 1; [ -e "$D" ] && { echo "copy=STOP it exists"; return 1; }
  mkdir "$D" && git -c core.autocrlf=false archive --format=tar "${2:?}" -- $SRC | tar -x -f - -C "$(cygpath -u "$D")" || { echo "copy=STOP archive"; return 1; }
  n=$(find "$D" -type f | wc -l); m=$(git ls-tree -r --name-only "$2" -- $SRC | wc -l); cp local.properties "$D/"
  echo "copy files=$n tracked=$m git=$(find "$D" -name .git | wc -l) outputs=$(find "$D" -type d \( -name build -o -name .gradle \) | wc -l) gradlew-cr=$(tr -cd '\r' < "$D/gradlew" | wc -c)"
  [ "$n" = "$m" ]; }
rmcopy() { case "${1:?}" in *[!a-z0-9]*) echo "rmcopy=STOP name"; return 1 ;; esac; outside "${WORK:?}/copy-${1:?}" || return 1
  rm -rf -- "${WORK:?}/copy-${1:?}"; [ -e "$WORK/copy-$1" ] && { echo "rmcopy=STOP still there"; return 1; }; echo "rmcopy=ok $1"; }
tstate() { # fingerprint of the checkout: HEAD, refs, index, tracked build files, ignored folders, the built outputs
  local f; echo "head $(git rev-parse HEAD)"; echo "refs $(git for-each-ref | sha256sum | cut -c1-16)"; echo "index $(git ls-files -s | sha256sum | cut -c1-16)"; echo "files $(git ls-files -z -- $BUILD | xargs -0 -n 200 sha256sum | sha256sum | cut -c1-16)"
  echo "porcelain [$(git status --porcelain --untracked-files=all -- $BUILD)]"; echo "ignored $(git status --porcelain --ignored -- . | grep '^!!' | sha256sum | cut -c1-16)"
  echo "elsewhere [$(git status --porcelain --untracked-files=all -- . ':!sdlc')]"; echo "gradlew-files $(find . \( -path ./.git -o -path ./app/build \) -prune -o -name gradlew -print | LC_ALL=C sort | tr '\n' ' ')"
  echo "outputs $(find app/build k9mail-vendored/build metadata/build -type f -printf '%p %s %T@\n' 2>/dev/null | LC_ALL=C sort | sha256sum | cut -c1-16)"
  for f in $APKD $JX; do [ -e $f ] && echo "$(basename $f) $(sha256sum $f | cut -c1-16) $(stat -c %Y $f)"; done; }

probe_setup() { # in copy-probe: level 37, one download host (Maven Central under the name Gradle uses), Robolectric's log on, the probe test
  local C="$WORK/copy-probe/app" g; g="$C/build.gradle"; sed -i 's/^sdk=29$/sdk=37/' "$C/src/test/resources/robolectric.properties"
  sed -i "s#^            includeAndroidResources = true\$#&\n            all { systemProperty 'robolectric.dependency.repo.url', 'https://repo.maven.apache.org/maven2'; systemProperty 'robolectric.logging.enabled', 'true' }#" "$g"
  cp $TL/U071ProviderProbeTest.java.txt "$C/src/test/java/com/zegoggles/smssync/mail/ssl/U071ProviderProbeTest.java"
  echo "level [$(grep '^sdk=' "$C/src/test/resources/robolectric.properties" | tr -d '\r')] one-host=$(grep -c "repo.url', 'https://repo.maven.apache.org/maven2'" "$g") probe-test=$(grep -c 'sdk_int' "$C/src/test/java/com/zegoggles/smssync/mail/ssl/U071ProviderProbeTest.java")"; }
probe_flag() { sed -i "s#^            all { systemProperty.*#&\n            all { jvmArgs '--add-opens=java.base/jdk.internal.access=ALL-UNNAMED' }#" "$WORK/copy-probe/app/build.gradle"; echo "flag=$(grep -c 'all { jvmArgs' "$WORK/copy-probe/app/build.gradle")"; }
probe_ev() { # <run name>: the results of that run in the copy; the test reports, not Gradle's log, hold Robolectric's messages
  local n=${1:?} D="$WORK/copy-probe/$R" C p x; C="$WORK/out/$n-cases.raw"
  ls "$D"/TEST-*.xml > /dev/null 2>&1 || { echo "run=$n no test report"; return 1; }
  echo "run=$n $($PY $T/junit_totals.py "$D" | tr -d '\r')"; $PY $T/junit_cases.py "$D" > "$C"
  x=$(grep -lE 'code: ?(403|429|5[0-9][0-9])|(403|429|5[0-9][0-9]) (for URL|Too Many)|Too Many Requests' "$D"/TEST-*.xml | wc -l); [ "$x" = 0 ] || date -u +%Y-%m-%dT%H:%M:%SZ > "$WORK/out/PROBE-REFUSED"
  echo "refusal-files=$x second-host-files=$(grep -lF 'maven-central.storage-download.googleapis.com' "$D"/TEST-*.xml | wc -l) lock-files=$(grep -lE "Couldn't create lock file|robolectric-download-lock" "$D"/TEST-*.xml | wc -l) out-of-memory-files=$(grep -lF OutOfMemoryError "$D"/TEST-*.xml | wc -l)"
  for p in 'jdk.internal.access' 'InaccessibleObjectException' 'IllegalAccessError' 'does not "opens"' 'does not "exports"' 'does not &quot;opens&quot;' 'does not &quot;exports&quot;'; do echo "pattern [$p] files=$(grep -lF -- "$p" "$D"/TEST-*.xml | wc -l)"; done
  $PY $TT/check72.py levels $E/I0-cases.txt "$C" app/src/test/java
  echo "failure types:"; grep -E ' (FAIL|ERROR)( |$)' "$C" | sed -E 's/.* (FAIL|ERROR) ?//' | LC_ALL=C sort | uniq -c | sort -rn; }
probe_rec() { # run | not-run <refused|timeout|level> : writes both evidence files whatever happened, from the parts out/probe-part-*
  local f="$WORK/out/I3-probe.raw"; case "$1" in run) echo "result=run" > "$f" ;;
    not-run) case "$2" in refused|timeout|level) echo "result=not-run reason=$2 recorded $(date -u +%Y-%m-%dT%H:%M:%SZ): nothing is known about the tests at SDK 37" > "$f" ;; *) echo "probe_rec=STOP reason"; return 1 ;; esac ;; *) echo "probe_rec=STOP result"; return 1 ;; esac
  [ "$1" = run ] && ! [ -s "$WORK/out/I3-probe2-cases.raw" ] && { echo "probe_rec=STOP no cases of the full run"; return 1; }
  cat "$WORK"/out/probe-part-* >> "$f" 2>/dev/null; [ "$1" = run ] && cat "$WORK/out/I3-probe2-cases.raw" > "$WORK/out/I3-pc.raw" || echo "result=not-run: no case ran at SDK 37" > "$WORK/out/I3-pc.raw"
  $PY $T/sanitize.py "$f" $E/I3-probe.txt && $PY $T/sanitize.py "$WORK/out/I3-pc.raw" $E/I3-probe-cases.txt && head -n 1 $E/I3-probe.txt; }

# --- commits ---
files72() { local k=${1:?} f t='gates.txt cases.txt jacoco-inventory.json junit-totals.txt jacoco-packages.txt jacoco-classes.txt coverage.txt kotlin-warnings.txt javac.txt apk-crc-debug.txt apk-crc-release.txt'
  local b='merged-debug.xml merged-release.xml manifest-debug.txt manifest-release.txt kept-names.txt kept-names-all.txt configuration.txt configuration-norm.txt seeds-core.txt usage-core.txt services.txt apk-entries-debug.txt apk-entries-release.txt ksp-files.txt apk.txt r8.txt backup-descriptor.txt'
  { echo $LOG; case $k in
    I1) echo app/build.gradle; for f in s72.sh check72.py; do echo $TT/$f; done; for f in start.txt sdk.txt version.txt warnings-all.txt lint.txt lint-ids.txt $t $b; do echo $E/I0-$f; done
        for f in $t $b compare.txt checks.txt warnings-all.txt inject.txt; do echo $E/I1-$f; done ;;
    I2) echo app/lint-baseline.xml; for f in $t compare.txt checks.txt pre-lint.txt pre-lint-ids.txt findings.txt baseline-account.txt update.txt lint.txt lint-ids.txt; do echo $E/I2-$f; done ;;
    I3) printf '%s\n' app/src/test/resources/robolectric.properties sdlc/artifacts/engagement/code-location.md DEVELOPMENT.md; for f in $t compare.txt checks.txt probe.txt probe-cases.txt; do echo $E/I3-$f; done ;;
    I4) echo .github/workflows/ci.yml; for f in $t compare.txt checks.txt yaml.txt ci-parity.txt ci-coverage.txt lint-ids.txt; do echo $E/I4-$f; done ;; esac; } | LC_ALL=C sort; }
stage72() { local k=${1:?} l e s n f; l="$WORK/out/$k-list"; e="$WORK/out/$k-expected"; s="$WORK/out/$k-staged"; git diff --cached --quiet || { echo "stage=STOP the index is not clean"; return 1; }
  files72 $k > "$l"; n=0; while read -r f; do [ -s "$f" ] || { echo "missing or empty $f"; n=1; }; done < "$l"; [ $n = 0 ] || { echo "stage=STOP files are missing"; return 1; }
  { grep "^$W/" "$l"; [ $k = I2 ] && echo app/lint-baseline.xml; } | xargs -n 100 $PY $TL/scan.py > "$WORK/out/$k-scan"; n=$?; [ $n = 0 ] && [ -s "$WORK/out/$k-scan" ] || { grep -v '^OK' "$WORK/out/$k-scan"; echo "stage=STOP scan"; return 1; }
  git status --porcelain --untracked-files=all -- $(cat "$l") | cut -c4- | LC_ALL=C sort > "$e"; LC_ALL=C comm -23 "$l" "$e" | sed 's/^/unchanged /'
  git add -- $(cat "$l") 2> /dev/null || { echo "stage=STOP git add"; return 1; }; git diff --cached --name-only | LC_ALL=C sort > "$s"
  [ -s "$s" ] && [ "$(cat "$s")" = "$(cat "$e")" ] || { echo "stage=STOP staged set differs"; return 1; }; echo "stage=ok listed=$(wc -l < "$l") staged=$(wc -l < "$s")"; }

# --- tools and resume ---
tools72() { local n=0 b f; while read -r b f; do [ "$(git hash-object "$f" 2>/dev/null)" = "$b" ] || { echo "tool-DIFFERS $f"; n=1; }; done <<LIST
c0d7be473761541285d9f4d07b66507d99aeedd1 $T/sanitize.py
f00abbea237465b2014fba23c989b5134aa66045 $T/junit_totals.py
e8bc12d93d8e3f87dd129b0a1d6a7a46914d6c4d $T/junit_cases.py
3cafc89d0ed9e0b57736471a444f0c6f674f60b9 $T/jacoco_pkgs.py
932ae9786c6ecfec0bac2de3a7dee27376f88680 $T68/sdk_dir.py
fc90292c488b1c4fd8492ad802f59fdfa17e900d $T68/jacoco_inventory.py
b595090d10fcf8f237e452e2d4d813257472855a $T68/lint_ids.py
e51fd0a265e60b93a008665d045081c5573361cd $TL/r8_check.py
522ea48bfc0a0d8cdf9f4b6edbbc95ce39345cc4 $TL/inv_check.py
6c8679cd79ce3129161da11e2aa15702236caa32 $TL/jacoco_class_lines.py
7af8647c9bef62c1d6d5975c658a601d8aa77ee5 $TL/cov_floors.py
4af9b32aa1c860a9d9706a2c3b6e8ed5eef05278 $TL/vm_proof.py
e505d41313a5ef252a9ff004be4dc6d11abdf10c $TL/scan.py
8e1c628f0ce9f0b0ed10c53ecb30d7e2a23824c4 $TL/U071ProviderProbeTest.java.txt
LIST
  [ $n = 0 ] && echo "tools=ok"; }
resume72() { local l; echo "head $(git rev-parse HEAD) start $START"; git log --format='%h %s' --grep='^U-072 S3-' $START..HEAD
  l=$(git log --format=%H --grep='^U-072 S3-' $START..HEAD | head -n 1); l=${l:-$START}; git log --format='%h %s' $l..HEAD -- $BUILD $LOG $E; echo "foreign-end"
  git status --porcelain --untracked-files=all -- $BUILD; echo "porcelain-end"; git diff --cached --quiet; echo "index exit=$?"; echo "gradlew-files $(find . \( -path ./.git -o -path ./app/build \) -prune -o -name gradlew -print | LC_ALL=C sort | tr '\n' ' ')"
  command ls -1d "$WORK"/copy-* 2>/dev/null; echo "copies-end"; tools72; l=$(lastrun); [ -n "$l" ] && net "$l"; gstate; tail -n 1 $LOG; }
