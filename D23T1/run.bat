@echo off
cd /d "%~dp0"
call mvn -B -q clean verify || exit /b 1
java -jar target\attendance-d23t1.jar
