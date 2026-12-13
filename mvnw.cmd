@REM Licensed to the Apache Software Foundation (ASF) under one
@REM or more contributor license agreements.
@REM Lightweight Apache Maven Wrapper (only-script) for Windows
@echo off
setlocal

set "WRAPPER_PROPS=%~dp0.mvn\wrapper\maven-wrapper.properties"
if not exist "%WRAPPER_PROPS%" (
    echo ERROR: Cannot find %WRAPPER_PROPS%
    exit /b 1
)

for /f "usebackq tokens=1,* delims==" %%A in ("%WRAPPER_PROPS%") do (
    if "%%A"=="distributionUrl" set "DIST_URL=%%B"
)

if "%DIST_URL%"=="" (
    echo ERROR: distributionUrl not set in %WRAPPER_PROPS%
    exit /b 1
)

set "M2_HOME=%USERPROFILE%\.m2\wrapper\dists\apache-maven-3.9.9"
set "MVN_CMD=%M2_HOME%\apache-maven-3.9.9\bin\mvn.cmd"

if not exist "%MVN_CMD%" (
    echo Downloading Apache Maven 3.9.9 from %DIST_URL% ...
    powershell -NoProfile -ExecutionPolicy Bypass -Command ^
        "$ErrorActionPreference='Stop'; " ^
        "$dest='%M2_HOME%'; New-Item -ItemType Directory -Force -Path $dest | Out-Null; " ^
        "$zip=Join-Path $dest 'maven.zip'; " ^
        "Invoke-WebRequest -Uri '%DIST_URL%' -OutFile $zip -UseBasicParsing; " ^
        "Expand-Archive -Path $zip -DestinationPath $dest -Force; " ^
        "Remove-Item $zip -Force"
    if errorlevel 1 (
        echo ERROR: Failed to download Apache Maven.
        exit /b 1
    )
)

if "%JAVA_HOME%"=="" (
    if exist "C:\Program Files\Java\jdk-26" set "JAVA_HOME=C:\Program Files\Java\jdk-26"
)

call "%MVN_CMD%" %*
exit /b %ERRORLEVEL%
