@echo off
REM One command: build, test, run.
cd /d "%~dp0"
call mvn -q -B clean verify || exit /b 1
java -jar target\catalogue-d15t1.jar
