#!/bin/sh
# Kompilasi dan jalankan GameVault (Linux/macOS). Jalankan dari folder utama proyek.
set -e
mkdir -p out
javac -d out $(find src -name "*.java")
java -cp out Main
