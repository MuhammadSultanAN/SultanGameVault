@echo off
REM Kompilasi dan jalankan GameVault (Windows). Jalankan dari folder utama proyek.
if not exist out mkdir out
dir /s /b src\*.java > sources.txt
javac -d out @sources.txt
if errorlevel 1 (
    del sources.txt
    exit /b 1
)
del sources.txt
java -cp out Main
