@echo off
cd /d "%~dp0"
call mvn -B -q clean verify || exit /b 1
java -jar target\delivery-d20t1.jar
