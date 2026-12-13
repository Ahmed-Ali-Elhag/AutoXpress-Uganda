@echo off
title AutoXpress Uganda Limited - Operations Server
cd /d "%~dp0"

echo ============================================================
echo   AutoXpress Uganda Limited (Kisenyi, Kampala)
echo   Ready4IT Capstone Project - Spring Boot Server
echo ============================================================
echo.
echo [1/2] Make sure MySQL is running in XAMPP (Port 3306).
echo       Note: Apache is NOT required to run Spring Boot!
echo [2/2] Starting Spring Boot on http://localhost:8080 ...
echo.

call ".\mvnw.cmd" spring-boot:run
pause
