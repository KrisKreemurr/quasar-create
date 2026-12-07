#!/usr/bin/env bash
# Lists every field/method reference our jar (and its jar-in-jar libraries) makes into Minecraft/NeoForge,
# as "REF <component> <class> <kind> <ref>", so they can be checked against the real 26.3 API.
set -u
J=$(ls build/libs/create-26.3-*.jar | grep -v compat | head -1)
W=$(mktemp -d); mkdir -p "$W/main"; (cd "$W/main" && unzip -q -o "$OLDPWD/$J")
for n in "$W"/main/META-INF/jarjar/*.jar; do d="$W/$(basename "$n" .jar | cut -c1-20)"; mkdir -p "$d"; (cd "$d" && unzip -q -o "$n"); done
for comp in "$W"/*/; do
  cname=$(basename "$comp")
  find "$comp" -name "*.class" > "$W/classes.txt"
  split -l 300 "$W/classes.txt" "$W/chunk_"
  for c in "$W"/chunk_*; do javap -c -p $(cat "$c") 2>/dev/null; done | awk -v comp="$cname" '
    /^(public |protected |private |abstract |final |static |sealed )*(class|interface|enum|record) /{ for(i=1;i<=NF;i++) if($i ~ /^(class|interface|enum|record)$/){cls=$(i+1); break} }
    match($0, /\/\/ (Field|Method|InterfaceMethod) (net\/minecraft|com\/mojang\/blaze3d|com\/mojang\/math|net\/neoforged\/neoforge)[^ ]+/) { print "REF " comp " " cls " " substr($0, RSTART+3, RLENGTH-3) }' | sort -u
  rm -f "$W"/chunk_*
done
