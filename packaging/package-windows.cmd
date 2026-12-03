@echo off
setlocal

set "PROJECT_ROOT=%~dp0.."
pushd "%PROJECT_ROOT%"

where jpackage >nul 2>nul
if errorlevel 1 (
    echo jpackage was not found. Install a JDK 21 distribution and retry.
    goto failed
)

:new_build
set "BUILD_ROOT=%TEMP%\MediQu-package-%RANDOM%-%RANDOM%"
if exist "%BUILD_ROOT%" goto new_build
mkdir "%BUILD_ROOT%"
if errorlevel 1 goto failed

copy /Y "pom.xml" "%BUILD_ROOT%\" >nul
if errorlevel 1 goto failed
xcopy "src" "%BUILD_ROOT%\src" /E /I /Y >nul
if errorlevel 1 goto failed

set "PACKAGE_INPUT=%BUILD_ROOT%\target\jpackage-input"
set "STAGING_OUTPUT=%BUILD_ROOT%\target\jpackage"
set "PACKAGE_OUTPUT=%PROJECT_ROOT%\target\jpackage"
set "PACKAGE_TYPE=app-image"
if /I "%~1"=="msi" set "PACKAGE_TYPE=msi"

pushd "%BUILD_ROOT%"
call mvn --batch-mode clean package ^
    org.apache.maven.plugins:maven-dependency-plugin:3.8.1:copy-dependencies ^
    "-DincludeScope=runtime" ^
    "-DoutputDirectory=%PACKAGE_INPUT%"
if errorlevel 1 goto failed_build

copy /Y "target\infirmary-queuing-system-1.0-SNAPSHOT.jar" "%PACKAGE_INPUT%\" >nul
if errorlevel 1 goto failed_build

if /I "%PACKAGE_TYPE%"=="msi" (
    jpackage ^
        --type msi ^
        --name MediQu ^
        --app-version 1.0.0 ^
        --vendor MediQu ^
        --description "Infirmary appointment and queuing system" ^
        --icon "%PROJECT_ROOT%\packaging\MediQu.ico" ^
        --input "%PACKAGE_INPUT%" ^
        --main-jar infirmary-queuing-system-1.0-SNAPSHOT.jar ^
        --main-class com.infirmary.Main ^
        --dest "%STAGING_OUTPUT%" ^
        --win-per-user-install ^
        --win-shortcut ^
        --win-menu ^
        --win-menu-group MediQu ^
        --win-dir-chooser
) else (
    jpackage ^
        --type app-image ^
        --name MediQu ^
        --app-version 1.0.0 ^
        --vendor MediQu ^
        --description "Infirmary appointment and queuing system" ^
        --icon "%PROJECT_ROOT%\packaging\MediQu.ico" ^
        --input "%PACKAGE_INPUT%" ^
        --main-jar infirmary-queuing-system-1.0-SNAPSHOT.jar ^
        --main-class com.infirmary.Main ^
        --dest "%STAGING_OUTPUT%"
)
if errorlevel 1 goto failed_build
popd

if not exist "%PACKAGE_OUTPUT%" mkdir "%PACKAGE_OUTPUT%"
if errorlevel 1 goto failed

if /I "%PACKAGE_TYPE%"=="msi" (
    copy /Y "%STAGING_OUTPUT%\MediQu-1.0.0.msi" "%PACKAGE_OUTPUT%\" >nul
) else (
    powershell -NoProfile -Command "Compress-Archive -Path '%STAGING_OUTPUT%\MediQu' -DestinationPath '%PACKAGE_OUTPUT%\MediQu-portable.zip' -Force"
)
if errorlevel 1 goto failed

if /I "%PACKAGE_TYPE%"=="msi" (
    echo Installer created: "%PACKAGE_OUTPUT%\MediQu-1.0.0.msi"
) else (
    echo Portable application created: "%PACKAGE_OUTPUT%\MediQu-portable.zip"
)

rmdir /S /Q "%BUILD_ROOT%"
popd
exit /b 0

:failed_build
popd
:failed
echo Packaging failed. Review the error above.
if defined BUILD_ROOT if exist "%BUILD_ROOT%" rmdir /S /Q "%BUILD_ROOT%"
popd
exit /b 1
