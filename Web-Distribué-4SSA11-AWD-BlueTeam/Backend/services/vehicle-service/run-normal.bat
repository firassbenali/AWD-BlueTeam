@echo off
title Vehicle Service - NORMAL (MySQL)
set "JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot"
set "PATH=%JAVA_HOME%\bin;%PATH%"
echo.
echo NORMAL mode - start XAMPP MySQL first.
echo Swagger: http://localhost:8083/swagger-ui.html
echo Close: press CTRL+C in this window.
echo.
call mvn -f "%~dp0pom.xml" spring-boot:run
pause
