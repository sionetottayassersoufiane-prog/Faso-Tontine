@echo off
cd /d "%~dp0"
set FASOTONTINE_TEST_DB_URL=jdbc:postgresql://localhost:5432/fasotontine_test
set FASOTONTINE_TEST_DB_USER=fasotontine
set FASOTONTINE_TEST_DB_PASSWORD=fasotontine
call mvn -B clean verify
