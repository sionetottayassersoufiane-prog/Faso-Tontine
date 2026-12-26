@echo off
cd /d "%~dp0"
call mvn -B clean package -DskipTests
if errorlevel 1 exit /b 1
java -jar target\fasotontine.jar
