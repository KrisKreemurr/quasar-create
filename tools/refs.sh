#!/usr/bin/env bash
# Lists every field/method reference our jar (and its jar-in-jar libraries) makes into Minecraft/NeoForge,
# so they can be checked against the real 26.3 API (catches NoSuchFieldError/NoSuchMethodError before launch).
set -u
J=$(ls build/libs/create-26.3-*.jar | grep -v compat | head -1)
W=$(mktemp -d); mkdir -p "$W/main"; (cd "$W/main" && unzip -q -o "$OLDPWD/$J")
for n in "$W"/main/META-INF/jarjar/*.jar; do d="$W/$(basename "$n" .jar)"; mkdir -p "$d"; (cd "$d" && unzip -q -o "$n"); done
find "$W" -name "*.class" > "$W/classes.txt"
split -l 300 "$W/classes.txt" "$W/chunk_"
for c in "$W"/chunk_*; do javap -c -p $(cat "$c") 2>/dev/null; done \
  | grep -oE "// (Field|Method|InterfaceMethod) (net/minecraft|com/mojang|net/neoforged)[^ ]+" \
  | sed 's#^// ##' | sort -u > refs.txt
wc -l refs.txt
sed 's/^/REF /' refs.txt
