#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
command -v javac >/dev/null 2>&1 || { echo "Ошибка: установите JDK 15 или новее (javac не найден)."; exit 1; }
command -v java >/dev/null 2>&1 || { echo "Ошибка: java не найден в PATH."; exit 1; }
mkdir -p out
echo "Сборка проекта..."
javac --release 15 -encoding UTF-8 -d out src/*.java
echo "Запуск тестов..."
java -Dfile.encoding=UTF-8 -cp out Main test
