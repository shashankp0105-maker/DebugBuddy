#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")"
rm -rf build/classes
mkdir -p build/classes
javac --release 17 -encoding UTF-8 -d build/classes src/debugbuddy/*.java
jar --create --file DebugBuddy.jar --main-class debugbuddy.Main -C build/classes .
echo 'Built DebugBuddy.jar. Run ./start.sh.'
