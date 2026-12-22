@echo off
REM One command: build, test, run.   Usage: run.bat 
cd /d "%~dp0"
call mvn -q -B clean verify || exit /b 1
java -jar target\catalogue-d14t2.jar
