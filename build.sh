#!/bin/sh
# Builds minilang.jar (Java 17, no external dependencies).
set -e
rm -rf out
javac --release 17 -d out $(find src -name '*.java')
jar --create --file minilang.jar --main-class minilang.Main -C out .
echo "built minilang.jar"
