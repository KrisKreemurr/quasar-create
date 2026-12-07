#!/usr/bin/env bash
# Port helper: prints the real 26.3 API for classes/patterns listed in .quasar/probe.txt.
#   class:<fully.qualified.Name>   -> javap -p (all members, signatures)
#   find:<regex>                   -> class names in the game jar matching the regex
#   grep:<Class>:<regex>           -> only members of <Class> matching regex
set -u
JAR=$(find build/moddev . -path ./Flywheel -prune -o \( -name "neoforge-*-merged.jar" -o -name "minecraft-patched*.jar" -o -name "*client-extra*" \) -print 2>/dev/null | grep -v sources | head -1)
if [ -z "$JAR" ]; then
  JAR=$(find ~/.gradle build -name "*.jar" 2>/dev/null | grep -iE "neoforge.*26\.3.*(merged|patched)|minecraft.*26\.3" | grep -v sources | head -1)
fi
echo "PROBE jar: $JAR"
[ -f .quasar/probe.txt ] || exit 0
[ -n "$JAR" ] || { echo "PROBE: no game jar found"; find build -maxdepth 3 -name "*.jar" | head -20; exit 0; }
CP=$(find build/tmp/createMinecraftArtifacts -name "*.properties" -exec cut -d= -f2- {} \; 2>/dev/null | tr '\n' ':')
while IFS= read -r line; do
  [ -z "$line" ] && continue
  case "$line" in
    class:*) c=${line#class:}; echo "=== PROBE $c"; javap -p -cp "$JAR:$CP" "$c" 2>&1 | head -200 ;;
    find:*)  r=${line#find:}; echo "=== PROBE find $r"; unzip -Z1 "$JAR" | grep -E "\.class$" | grep -E "$r" | head -40 ;;
    list:*)  r=${line#list:}; echo "=== PROBE list $r"; unzip -Z1 "$JAR" | grep -E "\.class$" | grep -E "$r" | grep -v '\$[0-9]' | sed 's/^/CLS /' ;;
    body:*)  rest=${line#body:}; c=${rest%%:*}; m=${rest#*:}; echo "=== PROBE body $c.$m"; javap -c -p -cp "$JAR:$CP" "$c" 2>&1 | awk -v m="$m" '/^  [^ ]/{inm=index($0," " m "(")>0; if(inm)print; next} inm{print}' | grep -E "^  [^ ]|invoke|getfield|putfield|getstatic" | head -120 ;;
    file:*)  f=${line#file:}; echo "=== PROBE file $f"; unzip -p "$JAR" "$f" 2>&1 | head -80 ;;
    grepdata:*) r=${line#grepdata:}; echo "=== PROBE grepdata $r"; d=$(mktemp -d); (cd $d && unzip -q -o "$OLDPWD/$JAR" "data/*" 2>/dev/null; grep -rlE "$r" data | head -15) ;;
    grep:*)  rest=${line#grep:}; c=${rest%%:*}; r=${rest#*:}; echo "=== PROBE $c ~ $r"; javap -p -cp "$JAR:$CP" "$c" 2>&1 | grep -iE "$r" | head -60 ;;
  esac
done < .quasar/probe.txt
