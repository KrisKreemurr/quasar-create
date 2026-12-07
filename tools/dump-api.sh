#!/usr/bin/env bash
# Dumps every class signature (javap -p) of the 26.3 game jar + NeoForge into api/*.txt.gz
set -u
mkdir -p api
GAME=$(ls build/moddev/artifacts/minecraft-patched-*.jar 2>/dev/null | grep -v sources | head -1)
NEO=$(find ~/.gradle -name "neoforge-*-universal.jar" 2>/dev/null | grep 26.3 | head -1)
CP=$(find build/tmp/createMinecraftArtifacts -name "*.properties" -exec cut -d= -f2- {} \; 2>/dev/null | tr '\n' ':')
echo "game=$GAME neo=$NEO"
for J in "$GAME" "$NEO"; do
  [ -f "$J" ] || continue
  name=$(basename "$J" .jar)
  unzip -Z1 "$J" | grep -E "\.class$" | grep -vE '\$[0-9]+\.class$|package-info|module-info' | sed 's#\.class$##; s#/#.#g' > /tmp/classes.txt
  wc -l /tmp/classes.txt
  split -l 400 /tmp/classes.txt /tmp/chunk_
  : > "api/$name.txt"
  for c in /tmp/chunk_*; do javap -p -cp "$J:$GAME:$CP" $(cat "$c") >> "api/$name.txt" 2>/dev/null; done
  rm -f /tmp/chunk_*
  gzip -9 -f "api/$name.txt"
done
ls -la api
