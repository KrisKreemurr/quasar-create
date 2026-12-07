#!/usr/bin/env bash
# Checks each mixin injection in .quasar/atcheck.txt against the real 26.3 bytecode:
#   "<target class> <method> <owner/Class.member|-> <req|opt> <mixin file>"
# Prints ATCHECK lines for methods that no longer exist or no longer contain the injected call/field.
set -u
JAR=$(find build/moddev ~/.gradle -name "*.jar" 2>/dev/null | grep -E "minecraft-patched|neoforge-.*-merged|client-extra" | grep -v sources | head -1)
NEO=$(find ~/.gradle -name "neoforge-*-universal.jar" 2>/dev/null | head -1)
echo "ATCHECK jar: $JAR"
[ -f .quasar/atcheck.txt ] && [ -n "$JAR" ] || exit 0
W=$(mktemp -d)
cut -d' ' -f1 .quasar/atcheck.txt | sort -u | while read c; do javap -c -p -cp "$JAR:$NEO" "$c" > "$W/$c.txt" 2>/dev/null || echo "ATCHECK NOCLASS $c"; done
while read cls meth tgt req file; do
  f="$W/$cls.txt"; [ -s "$f" ] || continue
  body=$(awk -v m="$meth" -v c="$cls" '
    /^  [^ ]/ {
      hdr=$0; inm=0
      if (m=="<clinit>") inm = (hdr ~ /^  static \{\};/)
      else if (m=="<init>") inm = (index(hdr, c "(") > 0)
      else inm = (index(hdr, " " m "(") > 0)
      next }
    inm { print }' "$f")
  if [ -z "$body" ]; then echo "ATCHECK NOMETHOD $req $file $cls.$meth"; continue; fi
  [ "$tgt" = "-" ] && continue
  o=${tgt%.*}; n=${tgt##*.}
  echo "$body" | grep -qE "// (Method|InterfaceMethod|Field) (${o}\.)?\"?${n}\"?:" || { echo "ATCHECK NOCALL $req $file $cls.$meth -> $tgt"; echo "$body" | grep -oE "// (Method|InterfaceMethod|Field) [^ ]*\.\"?${n}\"?:[^ ]*" | sort -u | sed "s/^/ATCHECK   seen: /"; echo "$body" | grep -oE "// (Method|InterfaceMethod) [^ ]+" | sed -E "s#.*/##" | sort -u | tr "\n" " " | sed "s/^/ATCHECK   calls: /"; echo; }
done < .quasar/atcheck.txt
