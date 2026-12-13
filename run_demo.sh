#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
command -v javac >/dev/null 2>&1 || { echo "Ошибка: установите JDK 15 или новее (javac не найден)."; exit 1; }
command -v java >/dev/null 2>&1 || { echo "Ошибка: java не найден в PATH."; exit 1; }
mkdir -p out
echo "Сборка проекта..."
javac --release 15 -encoding UTF-8 -d out src/*.java
echo "Сжатие примера..."
java -Dfile.encoding=UTF-8 -cp out Main compress examples/raw_input.txt examples/compressed.txt examples/stats_output.txt
echo "Распаковка примера..."
java -Dfile.encoding=UTF-8 -cp out Main decompress examples/compressed.txt examples/restored.txt
echo "Проверка совпадения..."
cmp -s examples/raw_input.txt examples/restored.txt
echo "Успех: исходный и восстановленный файлы совпадают."
