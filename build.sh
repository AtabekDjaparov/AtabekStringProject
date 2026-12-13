#!/usr/bin/env sh
set -eu
mkdir -p out
javac --release 15 -encoding UTF-8 -d out src/*.java
echo "Сборка завершена. Запустите: java -cp out Main help"
