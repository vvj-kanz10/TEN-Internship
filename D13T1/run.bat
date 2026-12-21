@echo off
REM One command: build, test, run.   Usage: run.bat [--count N]
cd /d "%~dp0"
call mvn -q -B clean verify || exit /b 1
java -jar target\catalogue-d13t1.jar %*
