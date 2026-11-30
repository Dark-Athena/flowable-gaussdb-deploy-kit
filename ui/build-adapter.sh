#!/usr/bin/env bash
set -euo pipefail
# Build ui/adapter.jar from ui/src against an exploded flowable-ui.war.
# Run from the kit root: bash ui/build-adapter.sh
UI_HOME=${UI_HOME:-./flowable-ui}
OUT=${OUT:-./ui/out}
rm -rf "$OUT"
mkdir -p "$OUT"
javac -encoding UTF-8 -nowarn -cp "$UI_HOME/WEB-INF/lib/*" -d "$OUT" ui/src/com/example/flowablegauss/*.java
cp -r ui/resources/META-INF "$OUT/"
jar cf ui/adapter.jar -C "$OUT" .
echo "built ui/adapter.jar"