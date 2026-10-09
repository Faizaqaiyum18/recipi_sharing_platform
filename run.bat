@echo off
title Online Recipe Sharing Platform
echo ========================================================
echo     Online Recipe Sharing Platform - College Project
echo ========================================================
echo.
echo Starting application...
echo URL: http://localhost:8080
echo.
echo Demo Logins:
echo   Admin: admin@recipe.com / admin123
echo   User:  rahul@example.com / password123
echo.
echo Press Ctrl+C in this window to stop the application.
echo ========================================================
echo.

if exist "target\recipe-sharing-platform-1.0.0.jar" (
    java -jar "target\recipe-sharing-platform-1.0.0.jar"
) else (
    echo Building and running using Maven...
    ..\apache-maven-3.9.6\bin\mvn.cmd spring-boot:run
)

pause
