#!/usr/bin/env bash
# Braucht nur ein JDK (kein Minecraft).
set -euo pipefail
cd "$(dirname "$0")/.."
out=$(mktemp -d)
javac -encoding UTF-8 -d "$out" common/src/main/java/dev/ticksync/MacroSequence.java tests/SequenceTest.java
java -cp "$out" SequenceTest
