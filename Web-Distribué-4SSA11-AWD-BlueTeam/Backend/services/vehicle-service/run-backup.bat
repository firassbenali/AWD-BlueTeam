@echo off
title Vehicle Service - BACKUP (H2)
set "JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot"
set "PATH=%JAVA_HOME%\bin;%PATH%"
echo.
echo BACKUP mode - H2 memory DB. No XAMPP needed.
echo Swagger: http://localhost:8083/swagger-ui.html
echo Data disappears when app closes.
echo Close: press CTRL+C in this window.
echo.
call mvn -f "%~dp0pom.xml" spring-boot:run "-Dspring-boot.run.profiles=h2"
pause
